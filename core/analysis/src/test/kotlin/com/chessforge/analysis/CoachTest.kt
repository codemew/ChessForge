package com.chessforge.analysis

import com.chessforge.chess.San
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
import com.chessforge.game.GameMode
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Traps
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Test

class CoachTest {

    private fun versus(level: ComputerLevel) = GameMode.VersusComputer(Side.WHITE, level, takebacksAllowed = true)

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
        val lessons = mutableListOf<String>()
        override fun warned(review: MoveReview) { warnings += review.ply }
        override fun chose(lesson: OpeningGuide) { lessons += lesson.id }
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
    fun `a good move is met with silence`() = coached(FakeEngine(), Coaching.MISTAKES) { coach, log ->
        assertThat(coach.beside(opponent).decide(game("e4"), versus(ComputerLevel.LEVEL_1))).isEqualTo(ComputerDecision.Play(reply))
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
        assertThat(log.warnings).isEmpty()
    }

    @Test
    fun `the computer waits until the player stands by a mistake`() = coached(blunderEngine, Coaching.MISTAKES) { coach, log ->
        val answer = async { coach.beside(opponent).decide(afterBlunder, versus(ComputerLevel.LEVEL_1)) }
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
        assertThat(coach.beside(opponent).decide(afterBlunder, versus(ComputerLevel.LEVEL_1))).isEqualTo(ComputerDecision.Play(reply))
    }

    @Test
    fun `taking the move back ends the warning`() = coached(blunderEngine, Coaching.MISTAKES) { coach, _ ->
        val answer = async { coach.beside(opponent).decide(afterBlunder, versus(ComputerLevel.LEVEL_1)) }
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
            coach.beside(opponent).decide(game("e4"), versus(ComputerLevel.LEVEL_1))
            // Once for the position before the move and once for the one after it.
            assertThat(engine.searches).isEqualTo(2)
        }
    }

    @Test
    fun `with hints only the coach never interrupts`() = coached(blunderEngine, Coaching.HINTS) { coach, _ ->
        assertThat(coach.beside(opponent).decide(afterBlunder, versus(ComputerLevel.LEVEL_1))).isEqualTo(ComputerDecision.Play(reply))
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
    }

    @Test
    fun `with coaching off the engine is not even asked`() {
        val engine = FakeEngine()
        coached(engine, Coaching.OFF) { coach, _ ->
            coach.watch(Game.new())
            coach.ask()
            coach.beside(opponent).decide(afterBlunder, versus(ComputerLevel.LEVEL_1))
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
    fun `whoever asks at nearly every move is encouraged to try alone`() = coached(FakeEngine(), Coaching.HINTS) { coach, _ ->
        var current = Game.new()
        for ((white, black) in listOf("e4" to "e5", "Nf3" to "Nc6", "Bc4" to "Bc5", "d3" to "d6")) {
            coach.watch(current)
            coach.ask()
            val hint = coach.state.first { it is CoachState.Hint } as CoachState.Hint
            assertThat(hint.isHabit).isEqualTo(current.plies.size >= 4)
            for (san in listOf(white, black)) current = current.play(checkNotNull(San.parse(current.position, san)))
        }
        // One hint now and then is what hints are for.
        for ((white, black) in listOf("Nc3" to "Nf6", "h3" to "h6", "a3" to "a6")) for (san in listOf(white, black)) current = current.play(checkNotNull(San.parse(current.position, san)))
        coach.watch(current)
        coach.ask()
        assertThat((coach.state.first { it is CoachState.Hint } as CoachState.Hint).isHabit).isFalse()
        coach.pause()
    }

    @Test
    fun `the coach remembers a position in which it went wrong before`() {
        val known = game("e4 e5 Nf3 Nc6").position
        val memory = object : Memory by Memory.Fresh() {
            override val gamesSinceOffer = 0
            override suspend fun mistakeIn(position: Position) = (Move.parseUci("f3e5") to 2).takeIf { position.repetitionKey == known.repetitionKey }
        }
        taught(Coaching.LIVELY, memory = memory) { coach, log ->
            // By another order of moves.
            coach.watch(game("Nf3 Nc6 e4 e5"))
            val thought = coach.talk { it.ahead is Thought.BeenHere }.ahead as Thought.BeenHere
            assertThat(thought.then.uci).isEqualTo("f3e5")
            assertThat(thought.times).isEqualTo(2)
            // To be told is a help.
            assertThat(log.hints).contains(5 to 1)
            coach.ask()
            assertThat((coach.state.value as CoachState.Hint).step).isEqualTo(1)
            coach.pause()
        }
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

    // --- With a teacher who likes to talk ---

    private val openings = Openings.load()
    private val traps = Traps.load()

    private fun taught(coaching: Coaching, side: Side = Side.WHITE, memory: Memory = Memory.Fresh(), test: suspend CoroutineScope.(Coach, Log) -> Unit) = runBlocking {
        withTimeout(10_000) {
            val log = Log()
            test(Coach(Analyst(FakeEngine()), coaching, side, this, log, Teacher(openings, traps, side, ComputerLevel.LEVEL_2, memory)), log)
        }
    }

    private suspend fun Coach.talk(until: (CoachState.Talk) -> Boolean) = state.first { it is CoachState.Talk && until(it) } as CoachState.Talk

    @Test
    fun `an opening is taught move by move while the computer plays along`() {
        val memory = Memory.Fresh()
        taught(Coaching.LIVELY, memory = memory) { coach, log ->
            var game = Game.new()
            coach.watch(game)
            val guide = (coach.talk { it.ahead is Thought.Offer }.ahead as Thought.Offer).guide
            assertThat(log.hints).isEmpty()
            coach.accept()
            assertThat(log.lessons).containsExactly(guide.id)
            for (move in guide.moves) {
                if (game.sideToMove == Side.WHITE) {
                    val shown = coach.talk { it.ahead is Thought.LessonMove }.ahead as Thought.LessonMove
                    assertThat(shown.move).isEqualTo(move)
                    // What was shown is not the player's own idea.
                    assertThat(log.hints).contains(game.plies.size + 1 to CoachState.LAST_STEP)
                    game = game.play(move)
                } else {
                    assertThat(coach.beside(opponent).decide(game, versus(ComputerLevel.LEVEL_2))).isEqualTo(ComputerDecision.Play(move))
                    game = game.play(move)
                }
                coach.watch(game)
            }
            val over = coach.talk { it.back is Thought.LessonOver }.back as Thought.LessonOver
            assertThat(over.isComplete).isTrue()
            assertThat(memory.times(Memory.lesson(guide))).isEqualTo(1)
            coach.pause()
        }
    }

    @Test
    fun `leaving the line ends the lesson without a word of blame`() = taught(Coaching.LIVELY) { coach, _ ->
        coach.watch(Game.new())
        coach.accept()
        coach.watch(game("a3"))
        assertThat((coach.talk { it.back != null }.back as Thought.LessonOver).isComplete).isFalse()
        assertThat(coach.beside(opponent).decide(game("a3"), versus(ComputerLevel.LEVEL_2))).isEqualTo(ComputerDecision.Play(reply))
        coach.watch(game("a3 e5"))
        assertThat((coach.state.value as CoachState.Talk).back).isInstanceOf(Thought.LessonOver::class.java)
        coach.watch(game("a3 e5 b3"))
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
        coach.pause()
    }

    @Test
    fun `the computer opens the game only after the offer has been answered`() = taught(Coaching.LIVELY, Side.BLACK) { coach, _ ->
        val first = async { coach.beside(opponent).decide(Game.new(), versus(ComputerLevel.LEVEL_2)) }
        coach.talk { it.ahead is Thought.Offer }
        assertThat(first.isCompleted).isFalse()
        coach.dismiss()
        assertThat(first.await()).isEqualTo(ComputerDecision.Play(reply))
    }

    @Test
    fun `the level can be changed in the middle of a game`() = taught(Coaching.MISTAKES) { coach, log ->
        val now = game("a3 a6")
        coach.watch(now)
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
        coach.coaching = Coaching.EVERYTHING
        val nudge = coach.talk { it.ahead != null }.ahead as Thought.Nudge
        // A question that fits any quiet position is no help worth noting.
        assertThat(nudge.advice.isTense).isFalse()
        assertThat(log.hints).isEmpty()
        coach.ask()
        assertThat((coach.state.value as CoachState.Hint).step).isEqualTo(2)
        coach.coaching = Coaching.OFF
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
        coach.ask()
        assertThat(coach.state.value).isEqualTo(CoachState.Silent)
    }

    @Test
    fun `at the highest level every move gets a word, which stays until the next one`() = taught(Coaching.EVERYTHING) { coach, _ ->
        val played = game("a3 a6 e4")
        coach.watch(game("a3 a6"))
        coach.talk { it.ahead != null }
        coach.watch(played)
        coach.beside(opponent).decide(played, versus(ComputerLevel.LEVEL_2))
        val word = coach.talk { it.back != null }.back
        assertThat(word).isInstanceOf(Thought.Sound::class.java)
        coach.watch(played.play(Move.parseUci("b7b6")))
        val both = coach.talk { it.ahead != null }
        assertThat(both.back).isEqualTo(word)
        coach.pause()
    }
}
