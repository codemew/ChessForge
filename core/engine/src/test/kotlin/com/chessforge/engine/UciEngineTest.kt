package com.chessforge.engine

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

/** Protocol and failure behaviour, driven by a scripted engine. */
@OptIn(ExperimentalCoroutinesApi::class)
class UciEngineTest {

    private class ScriptedEngine(private val onGo: ScriptedEngine.() -> Unit) : EngineTransport {
        val sent = mutableListOf<String>()
        override val output = Channel<String>(Channel.UNLIMITED)
        var closed = false

        fun say(vararg lines: String) = lines.forEach { output.trySend(it) }
        fun die() = output.close()

        override fun send(command: String) {
            if (closed) throw IOException("closed")
            sent += command
            when {
                command == "uci" -> say("id name Scripted 1", "uciok")
                command == "isready" -> say("readyok")
                command == "stop" -> say("bestmove a2a3")
                command.startsWith("go") -> onGo()
            }
        }

        override fun close() {
            closed = true
            output.close()
        }
    }

    private class Launcher(private vararg val engines: ScriptedEngine) : EngineLauncher {
        var launches = 0
        override fun launch() = engines[launches++]
    }

    private val limits = SearchLimits(depth = 1)
    private fun request(vararg moves: String) = SearchRequest(Position.START, moves.map(Move::parseUci), limits)

    private suspend fun failure(block: suspend () -> Unit): EngineException? =
        try { block(); null } catch (e: EngineException) { e }

    @Test
    fun `a slow machine gives the same answer as a fast one where time is ignored`() = runTest {
        suspend fun asked(settings: EngineSettings, limits: SearchLimits): String {
            val script = ScriptedEngine { say("info depth 1 multipv 1 score cp 20 pv e2e4", "bestmove e2e4") }
            UciEngine(Launcher(script), settings, StandardTestDispatcher(testScheduler)).search(SearchRequest(Position.START, emptyList(), limits))
            return script.sent.last { it.startsWith("go") }
        }
        val both = SearchLimits(nodes = 300_000, moveTimeMillis = 2_500)
        assertThat(asked(EngineSettings(), both)).isEqualTo("go nodes 300000 movetime 2500")
        assertThat(asked(EngineSettings(ignoresTime = true), both)).isEqualTo("go nodes 300000")
        // Without any other limit the search would never end.
        assertThat(asked(EngineSettings(ignoresTime = true), SearchLimits(moveTimeMillis = 50))).isEqualTo("go movetime 50")
    }

    @Test
    fun `sends the whole game and returns validated lines`() = runTest {
        val script = ScriptedEngine { say("info depth 5 multipv 1 score cp 20 pv g1f3 b8c6", "bestmove g1f3") }
        val engine = UciEngine(Launcher(script), dispatcher = StandardTestDispatcher(testScheduler))

        val result = engine.search(request("e2e4", "e7e5"))

        assertThat(script.sent).containsAtLeast("position startpos moves e2e4 e7e5", "go depth 1").inOrder()
        assertThat(result.bestMove.uci).isEqualTo("g1f3")
        assertThat(result.lines.single().score).isEqualTo(Score.Centipawns(20))
        assertThat(engine.name()).isEqualTo("Scripted 1")
    }

    @Test
    fun `an illegal best move is an error, never a result`() = runTest {
        val bad = ScriptedEngine { say("bestmove e2e5") }
        val engine = UciEngine(Launcher(bad), dispatcher = StandardTestDispatcher(testScheduler))
        assertThat(failure { engine.search(request()) }).hasMessageThat().contains("impossible move")
        assertThat(bad.closed).isTrue()
    }

    @Test
    fun `a crash fails the search and the next one starts a new engine`() = runTest {
        val launcher = Launcher(ScriptedEngine { die() }, ScriptedEngine { say("bestmove e2e4") })
        val engine = UciEngine(launcher, dispatcher = StandardTestDispatcher(testScheduler))
        assertThat(failure { engine.search(request()) }).isNotNull()
        assertThat(engine.search(request()).bestMove.uci).isEqualTo("e2e4")
        assertThat(launcher.launches).isEqualTo(2)
    }

    @Test
    fun `cancelling stops the search and its answer never reaches the next one`() = runTest {
        var searches = 0
        // The first search never answers by itself; "stop" makes it answer a2a3.
        val script = ScriptedEngine { if (++searches == 2) say("bestmove d2d4") }
        val engine = UciEngine(Launcher(script), dispatcher = StandardTestDispatcher(testScheduler))

        val abandoned = async { engine.search(request()) }
        runCurrent()
        abandoned.cancelAndJoin()

        assertThat(script.sent).contains("stop")
        assertThat(engine.search(request()).bestMove.uci).isEqualTo("d2d4")
    }

    @Test
    fun `a silent engine times out instead of hanging`() = runTest {
        val mute = object : EngineTransport {
            override val output = Channel<String>()
            override fun send(command: String) = Unit
            override fun close() = Unit
        }
        val engine = UciEngine({ mute }, dispatcher = StandardTestDispatcher(testScheduler))
        assertThat(failure { engine.name() }).hasMessageThat().contains("no answer to 'uci'")
    }

    @Test
    fun `a missing executable is reported as an engine failure`() = runBlocking {
        val engine = UciEngine(ProcessLauncher("/no/such/engine"))
        assertThat(failure { engine.name() }).isNotNull()
    }

    @Test
    fun `a new game clears engine memory but taking moves back does not`() = runTest {
        val script = ScriptedEngine { say("bestmove ${if (sent.last { it.startsWith("position") }.endsWith("e2e4")) "e7e5" else "a2a3"}") }
        val engine = UciEngine(Launcher(script), dispatcher = StandardTestDispatcher(testScheduler))
        engine.search(request("e2e4", "e7e5"))
        engine.search(request("e2e4"))
        assertThat(script.sent.count { it == "ucinewgame" }).isEqualTo(1)
        engine.search(request("d2d4", "d7d5"))
        assertThat(script.sent.count { it == "ucinewgame" }).isEqualTo(2)
    }
}
