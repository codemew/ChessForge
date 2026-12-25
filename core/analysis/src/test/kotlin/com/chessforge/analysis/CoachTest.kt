package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineException
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.SearchResult
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerDecision
import com.chessforge.game.ComputerLevel
import com.chessforge.game.ComputerOpponent
import com.chessforge.game.Game
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Test

class CoachTest {

    /** Thinks everything is equal, except positions named in [scores] (for the side to move). */
    private class FakeEngine(private val scores: Map<String, Int> = emptyMap()) : ChessEngine {
        var broken = false
        var searches = 0
        override suspend fun name() = "Fake"
        override suspend fun release() = Unit
        override suspend fun search(request: SearchRequest): SearchResult {
            searches++
            if (broken) throw EngineException("broken")
            val position = request.moves.fold(request.start, Position::play)
            val score = scores[request.moves.joinToString(" ")] ?: 0
            val lines = position.legalMoves.take(request.lines).mapIndexed { i, move -> EngineLine(Score.Centipawns(score - i * 20), 10, listOf(move)) }
            return SearchResult(lines.first().move, lines)
        }
    }

    private class Log : Coach.Log {
        val hints = mutableListOf<Pair<Int, Int>>()
        val warnings = mutableListOf<Int>()
        override fun hinted(ply: Int, step: Int) { hints += ply to step }
        override fun warned(review: MoveReview) { warnings += review.ply }
    }

    private val reply = Move.parseUci("e7e5")
    private val opponent = ComputerOpponent { _, _ -> ComputerDecision.Play(reply) }
    private val afterBlunder = game("g4")
    private val blunderEngine = FakeEngine(mapOf("g2g4" to 500))

    private fun coached(engine: ChessEngine, coaching: Coaching, test: suspend CoroutineScope.(Coach, Log) -> Unit) =
        runBlocking {
            withTimeout(10_000) {
                val log = Log()
                test(Coach(Analyst(engine), coaching, Side.WHITE, this, log), log)
            }
        }

    @Test
    fun `a good move is met with silence`() = coached(FakeEngine(), Coaching.EVERYTHING) { coach, log ->
        assertThat(coach.beside(opponent).decide(game("e4"), ComputerLevel.LEVEL_1)).isEqualTo(ComputerDecision.Play(reply))
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
        assertThat(log.warnings).isEmpty()
    }

    @Test
    fun `the computer waits until the player stands by a mistake`() = coached(blunderEngine, Coaching.MISTAKES) { coach, log ->
        val answer = async { coach.beside(opponent).decide(afterBlunder, ComputerLevel.LEVEL_1) }
        val warning = coach.state.first { it is CoachState.Warning } as CoachState.Warning
        assertThat(warning.step).isEqualTo(1)
        assertThat(warning.review.quality).isEqualTo(Quality.BLUNDER)
        assertThat(answer.isCompleted).isFalse()

        coach.ask()
        assertThat((coach.state.value as CoachState.Warning).step).isEqualTo(2)
        assertThat(log.warnings).containsExactly(1)
        assertThat(log.hints).isEmpty()

        coach.dismiss()
        assertThat(answer.await()).isEqualTo(ComputerDecision.Play(reply))
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
        // Coming back to the game must not bring the same warning up again.
        assertThat(coach.beside(opponent).decide(afterBlunder, ComputerLevel.LEVEL_1)).isEqualTo(ComputerDecision.Play(reply))
    }

    @Test
    fun `taking the move back ends the warning`() = coached(blunderEngine, Coaching.MISTAKES) { coach, _ ->
        val answer = async { coach.beside(opponent).decide(afterBlunder, ComputerLevel.LEVEL_1) }
        coach.state.first { it is CoachState.Warning }
        answer.cancel()
        coach.state.first { it == CoachState.Silent }
        coach.watch(afterBlunder.undo())
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
        coach.pause()
    }

    @Test
    fun `a quick move does not make the engine start over`() {
        val engine = FakeEngine()
        coached(engine, Coaching.MISTAKES) { coach, _ ->
            coach.watch(Game.new())
            coach.watch(game("e4"))
            coach.beside(opponent).decide(game("e4"), ComputerLevel.LEVEL_1)
            // Once for the position before the move and once for the one after it.
            assertThat(engine.searches).isEqualTo(2)
        }
    }

    @Test
    fun `with hints only the coach never interrupts`() = coached(blunderEngine, Coaching.HINTS) { coach, _ ->
        assertThat(coach.beside(opponent).decide(afterBlunder, ComputerLevel.LEVEL_1)).isEqualTo(ComputerDecision.Play(reply))
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
    }

    @Test
    fun `with coaching off the engine is not even asked`() {
        val engine = FakeEngine()
        coached(engine, Coaching.OFF) { coach, _ ->
            coach.watch(Game.new())
            coach.ask()
            coach.beside(opponent).decide(afterBlunder, ComputerLevel.LEVEL_1)
            assertThat(coach.state.value).isEqualTo(CoachState.Silent)
            assertThat(engine.searches).isEqualTo(0)
        }
    }

    @Test
    fun `hints open one step at a time and close with the next move`() = coached(FakeEngine(), Coaching.HINTS) { coach, log ->
        coach.watch(Game.new())
        coach.ask()
        assertThat(coach.state.value).isEqualTo(CoachState.Thinking)
        val hint = coach.state.first { it is CoachState.Hint } as CoachState.Hint
        assertThat(hint.step).isEqualTo(1)
        repeat(4) { coach.ask() }
        assertThat((coach.state.value as CoachState.Hint).step).isEqualTo(3)
        assertThat(log.hints).containsExactly(1 to 1, 1 to 2, 1 to 3).inOrder()

        coach.watch(game("e4"))
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
        coach.pause()
    }

    @Test
    fun `an engine failure is admitted and can be tried again`() {
        val engine = FakeEngine().apply { broken = true }
        coached(engine, Coaching.HINTS) { coach, _ ->
            coach.watch(Game.new())
            coach.ask()
            coach.state.first { it == CoachState.Failed }
            engine.broken = false
            coach.ask()
            coach.state.first { it is CoachState.Hint }
            coach.pause()
        }
    }
}
