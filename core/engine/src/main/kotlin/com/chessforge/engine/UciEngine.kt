package com.chessforge.engine

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.TerminalState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * @property ignoresTime leaves out the time limit of a search that has another one as well. On a slow machine time would cut
 *   it short, and the answer would be another than elsewhere. For tests and measurements, where nobody waits for a move.
 */
data class EngineSettings(val threads: Int = 1, val hashMegabytes: Int = 32, val ignoresTime: Boolean = false)

/** [ChessEngine] for any engine that speaks UCI. Searches are queued and run one at a time. */
class UciEngine(
    private val launcher: EngineLauncher,
    private val settings: EngineSettings = EngineSettings(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ChessEngine {

    private val mutex = Mutex()
    private var session: Session? = null

    override suspend fun name(): String = exclusive { it.name }

    override suspend fun search(request: SearchRequest): SearchResult {
        val position = request.moves.fold(request.start, Position::play)
        require(position.terminalState !is TerminalState.Checkmate && position.terminalState != TerminalState.Stalemate) {
            "No legal moves to search in ${position.fen}"
        }
        return exclusive { it.search(request.copy(limits = fitting(request.limits)), position) }
    }

    private fun fitting(limits: SearchLimits): SearchLimits =
        if (settings.ignoresTime && (limits.depth != null || limits.nodes != null)) limits.copy(moveTimeMillis = null) else limits

    override suspend fun release() = withContext(NonCancellable + dispatcher) {
        mutex.withLock { discard() }
    }

    private suspend fun <T> exclusive(block: suspend (Session) -> T): T = withContext(dispatcher) {
        mutex.withLock {
            if (session?.isUsable == false) discard()
            try {
                block(session ?: start().also { session = it })
            } catch (e: IOException) {
                discard()
                throw EngineException("The engine is not running", e)
            } catch (e: ClosedReceiveChannelException) {
                discard()
                throw EngineException("The engine stopped unexpectedly", e)
            } catch (e: EngineException) {
                discard()
                throw e
            }
        }
    }

    private fun discard() {
        session?.transport?.close()
        session = null
    }

    private suspend fun start(): Session {
        val transport = launcher.launch()
        try {
            transport.send("uci")
            var name = "UCI engine"
            transport.await("answer to 'uci'", START_TIMEOUT) {
                if (it is UciMessage.Name) name = it.value
                it is UciMessage.UciOk
            }
            transport.send("setoption name Threads value ${settings.threads}")
            transport.send("setoption name Hash value ${settings.hashMegabytes}")
            transport.synchronise()
            return Session(name, transport)
        } catch (e: Throwable) {
            transport.close()
            throw e
        }
    }

    private class Session(val name: String, val transport: EngineTransport) {
        private var previous: SearchRequest? = null

        /** False once a cancelled search could not be stopped cleanly. */
        var isUsable = true
            private set

        suspend fun search(request: SearchRequest, position: Position): SearchResult {
            configure(request)
            transport.send(positionCommand(request))
            transport.send(goCommand(request.limits))

            val latest = sortedMapOf<Int, UciMessage.Info>()
            var answer: UciMessage.BestMove? = null
            val patience = (request.limits.moveTimeMillis?.milliseconds ?: LONGEST_SEARCH) + REPLY_TIMEOUT
            try {
                withTimeoutOrNull(patience) {
                    while (answer == null) {
                        when (val message = UciMessage.parse(transport.output.receive())) {
                            is UciMessage.Info -> latest[message.rank] = message
                            is UciMessage.BestMove -> answer = message
                            else -> Unit
                        }
                    }
                }
            } finally {
                // Cancelled or overdue: leave the engine idle so the next search does not read this output.
                if (answer == null) stop()
            }
            val bestMove = answer ?: throw EngineException("The engine did not finish its search")
            return interpret(position, bestMove.move, latest.values)
        }

        private suspend fun configure(request: SearchRequest) {
            val last = previous
            if (last == null || last.start != request.start || !isContinuation(last.moves, request.moves)) {
                transport.send("ucinewgame")
            }
            if (last?.lines != request.lines) transport.send("setoption name MultiPV value ${request.lines}")
            if (last?.strength != request.strength) {
                val strength = request.strength
                transport.send("setoption name UCI_LimitStrength value ${strength is EngineStrength.Limited}")
                if (strength is EngineStrength.Limited) transport.send("setoption name UCI_Elo value ${strength.elo}")
            }
            previous = request
            transport.synchronise()
        }

        /** Taking moves back is still the same game, and keeping the hash table makes it faster. */
        private fun isContinuation(before: List<Move>, now: List<Move>): Boolean {
            val shared = minOf(before.size, now.size)
            return before.subList(0, shared) == now.subList(0, shared)
        }

        private fun positionCommand(request: SearchRequest): String = buildString {
            append("position ")
            if (request.start == Position.START) append("startpos") else append("fen ").append(request.start.fen)
            if (request.moves.isNotEmpty()) request.moves.joinTo(this, separator = " ", prefix = " moves ") { it.uci }
        }

        private fun goCommand(limits: SearchLimits): String = buildString {
            append("go")
            limits.depth?.let { append(" depth ").append(it) }
            limits.nodes?.let { append(" nodes ").append(it) }
            limits.moveTimeMillis?.let { append(" movetime ").append(it) }
        }

        private suspend fun stop() = withContext(NonCancellable) {
            try {
                transport.send("stop")
                transport.await("end of a stopped search") { it is UciMessage.BestMove }
            } catch (_: Exception) {
                isUsable = false
            }
        }

        private fun interpret(position: Position, bestMove: String?, infos: Collection<UciMessage.Info>): SearchResult {
            val move = bestMove?.let(Move::parseUciOrNull)
            if (move == null || !position.isLegal(move)) {
                throw EngineException("Engine answered with an impossible move '$bestMove' in ${position.fen}")
            }
            val lines = infos.mapNotNull { info ->
                val moves = legalPrefix(position, info.variation)
                if (moves.isEmpty()) null else EngineLine(info.score, info.depth, moves)
            }
            return SearchResult(move, lines)
        }
    }

    internal companion object {
        private val REPLY_TIMEOUT = 20.seconds

        /** Starting reads a 100 MB network, which slow or busy storage can draw out. */
        private val START_TIMEOUT = 60.seconds
        private val LONGEST_SEARCH = 2.minutes

        /** Replays [variation], keeping only the part our own rules accept. */
        fun legalPrefix(position: Position, variation: List<String>): List<Move> = buildList {
            var current = position
            for (text in variation) {
                val move = Move.parseUciOrNull(text)?.takeIf(current::isLegal) ?: break
                add(move)
                current = current.play(move)
            }
        }

        private suspend fun EngineTransport.synchronise() {
            send("isready")
            await("answer to 'isready'") { it is UciMessage.ReadyOk }
        }

        private suspend fun EngineTransport.await(
            what: String,
            patience: Duration = REPLY_TIMEOUT,
            accept: (UciMessage) -> Boolean,
        ) {
            withTimeoutOrNull(patience) {
                while (true) {
                    if (accept(UciMessage.parse(output.receive()))) break
                }
                true
            } ?: throw EngineException("The engine gave no $what")
        }
    }
}
