package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineException
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import com.chessforge.game.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** How long to look. Node counts give the same depth on every device; the time only bounds slow ones. */
enum class Effort(internal val limits: SearchLimits, internal val lines: Int) {
    /** While the player waits. */
    LIVE(SearchLimits(nodes = 250_000, moveTimeMillis = 2_000), lines = 3),

    /** One of many positions in a finished game. */
    REVIEW(SearchLimits(nodes = 300_000, moveTimeMillis = 2_500), lines = 2),

    /** Only whether something is threatened. */
    THREAT(SearchLimits(nodes = 80_000, moveTimeMillis = 800), lines = 1),
}

/**
 * Asks the engine at full strength and turns its answers into something that can be taught.
 *
 * @param isSparing whether the device has little power left or has become hot, so that long searches are not worth it.
 */
class Analyst(private val engine: ChessEngine, private val isSparing: () -> Boolean = { false }) {

    private data class Key(val fen: String, val effort: Effort)

    private val cache = object : LinkedHashMap<Key, Evaluated>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: Map.Entry<Key, Evaluated>) = size > CACHE_SIZE
    }

    /** @param moves lead from [start] to the position, so that the engine sees repetitions. */
    suspend fun evaluate(start: Position, moves: List<Move>, effort: Effort): Evaluated {
        val position = withContext(Dispatchers.Default) { moves.fold(start, Position::play) }
        if (position.terminalState != null) return Evaluated.of(position, emptyList())
        val key = Key(position.fen, effort)
        synchronized(cache) { cache[key] }?.let { return it }
        val result = engine.search(SearchRequest(start, moves, effort.limits, effort.lines))
        val lines = result.lines.sortedByDescending { it.score }
        if (lines.isEmpty()) throw EngineException("The engine evaluated no moves in ${position.fen}")
        return Evaluated.of(position, lines).also { synchronized(cache) { cache[key] = it } }
    }

    /** What the side not to move is threatening, or null. */
    suspend fun threat(position: Position): Threat? {
        val passed = position.passed()?.takeIf { it.terminalState == null } ?: return null
        val evaluated = evaluate(passed, emptyList(), Effort.THREAT)
        return withContext(Dispatchers.Default) {
            val line = Line(passed, evaluated.lines.first().moves)
            val mateIn = (evaluated.score as? Score.Mate)?.moves?.takeIf { it > 0 }
            if (mateIn != null || line.haul.points > 0) Threat(line, mateIn) else null
        }
    }

    /** Judges the move that led to the position after [ply] moves. */
    suspend fun review(game: Game, ply: Int, effort: Effort): MoveReview {
        val played = game.plies[ply - 1]
        val before = evaluate(game.start, game.moves.take(ply - 1), effort)
        val after = evaluate(game.start, game.moves.take(ply), effort)
        return withContext(Dispatchers.Default) {
            MoveReview.of(ply, played.move, before, after, game.captureBefore(ply)).also { it.cause }
        }
    }

    /**
     * Evaluates every position of [game] in turn.
     *
     * @param known evaluations of the first positions, if some are already there.
     * @param onProgress receives everything evaluated so far.
     */
    suspend fun evaluateAll(game: Game, known: List<Evaluated> = emptyList(), onProgress: suspend (List<Evaluated>) -> Unit) {
        val done = known.toMutableList()
        for (ply in done.size..game.plies.size) {
            done += evaluate(game.start, game.moves.take(ply), Effort.REVIEW)
            onProgress(done.toList())
        }
    }

    /**
     * Looks at a position for as long as somebody wants to know, and tells more each time it has looked deeper. Ends by
     * itself when more time would hardly change anything.
     *
     * @param onFound receives the best [lines], the best one first.
     */
    suspend fun ponder(start: Position, moves: List<Move>, lines: Int = 3, onFound: suspend (List<EngineLine>) -> Unit) {
        val position = withContext(Dispatchers.Default) { moves.fold(start, Position::play) }
        if (position.terminalState != null) return onFound(emptyList())
        for ((index, limits) in PONDERING.withIndex()) {
            // The last steps take most of the time, and seldom change the answer.
            if (index >= SPARING_STEPS && isSparing()) return
            val found = engine.search(SearchRequest(start, moves, limits, lines)).lines.sortedByDescending { it.score }
            if (found.isNotEmpty()) onFound(found)
            // A forced mate does not get any better.
            if ((found.firstOrNull()?.score as? Score.Mate)?.moves?.let { it in 1..3 } == true) return
        }
    }

    /** Everything there is to say about the move to be played now. */
    suspend fun advise(game: Game): Advice {
        val evaluated = evaluate(game.start, game.moves, Effort.LIVE)
        val threat = threat(game.position)
        return withContext(Dispatchers.Default) { Advice(evaluated, game.captureBefore(game.plies.size + 1), threat) }
    }

    private companion object {
        const val CACHE_SIZE = 256
        const val SPARING_STEPS = 2

        val PONDERING = listOf(
            SearchLimits(nodes = 200_000, moveTimeMillis = 1_000),
            SearchLimits(nodes = 1_000_000, moveTimeMillis = 3_000),
            SearchLimits(nodes = 4_000_000, moveTimeMillis = 8_000),
            SearchLimits(nodes = 12_000_000, moveTimeMillis = 20_000),
        )
    }
}

/** What the move before number [ply] captured, if anything. */
fun Game.captureBefore(ply: Int): Capture? =
    plies.getOrNull(ply - 2)?.let { last -> last.before.captured(last.move)?.let { Capture(last.move.to, it) } }
