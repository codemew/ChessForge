package com.chessforge.play

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Effort
import com.chessforge.analysis.GameReview
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.data.Storage
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineException
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.SearchResult
import com.chessforge.game.ComputerLevel
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.player.Outcome
import com.google.common.truth.Truth.assertThat
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class PracticeViewModelTest {

    /** Knows about checkmate in one and in two, and finds everything else equal. */
    private class MateEngine : ChessEngine {
        var isBroken = false

        private fun mates(position: Position) = position.legalMoves.any { position.play(it).run { isCheck && legalMoves.isEmpty() } }

        override suspend fun name() = "Mate finder"
        override suspend fun release() = Unit
        override suspend fun search(request: SearchRequest): SearchResult {
            if (isBroken) throw EngineException("Broken")
            val position = request.moves.fold(request.start, Position::play)
            val lines = position.legalMoves.map { move ->
                val next = position.play(move)
                val score = when {
                    next.isCheck && next.legalMoves.isEmpty() -> Score.Mate(1)
                    mates(next) -> Score.Mate(-1)
                    else -> Score.Centipawns(0)
                }
                EngineLine(score, 2, listOf(move))
            }.sortedByDescending { it.score }.take(request.lines)
            return SearchResult(lines.first().move, lines)
        }
    }

    private val engine = MateEngine()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val storage = Storage(ApplicationProvider.getApplicationContext<Context>(), scope)
    private var now = 1_000.days.inWholeMilliseconds

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    /** Lost at once: 2.g4 as White, or 3…Nf6 as Black. */
    private suspend fun lose(id: String, moves: String, side: Side) = review(id, moves, GameMode.VersusComputer(side, ComputerLevel.LEVEL_2, false))

    private suspend fun review(id: String, moves: String, mode: GameMode) {
        val analyst = Analyst(MateEngine())
        val record = GameRecord(id, mode, TestGames.game(moves), now, now)
        storage.games.save(record)
        val evaluations = (0..record.game.plies.size).map { analyst.evaluate(record.game.start, record.game.moves.take(it), Effort.REVIEW) }
        storage.reviews.save(record, GameReview(record.game, evaluations))
    }

    private suspend fun loseAsWhite() = lose("white", "1. f3 e5 2. g4 Qh4#", Side.WHITE)
    private suspend fun loseAsBlack() = lose("black", "1. e4 e5 2. Bc4 Nc6 3. Qh5 Nf6 4. Qxf7#", Side.BLACK)

    private suspend fun practise(gameId: String? = null): PracticeViewModel {
        written()
        return PracticeViewModel(storage.practice, storage.reviews, Analyst(engine), { now }, gameId)
    }

    /** Waits for everything that was to be stored. */
    private suspend fun written() {
        storage.games.loadAll()
    }

    private suspend fun <T> PracticeViewModel.await(find: (PracticeState) -> T?): T = withTimeout(5.seconds) { state.map(find).first { it != null }!! }
    private suspend inline fun <reified T : PracticeStep> PracticeViewModel.step(): T = await { ((it as? PracticeState.Ready)?.ui?.step as? T) }
    private suspend fun PracticeViewModel.finished() = await { it as? PracticeState.Finished }.outcomes

    private val goodMove = Move.parseUci("e2e4")
    private val sameMistake = Move.parseUci("g2g4")

    @Test
    fun `solved alone, it comes back tomorrow`() = runBlocking<Unit> {
        loseAsWhite()
        val practice = practise()
        practice.step<PracticeStep.Finding>()
        practice.play(goodMove)
        assertThat(practice.step<PracticeStep.Solved>().review.move).isEqualTo(goodMove)
        practice.next()
        assertThat(practice.finished()).containsExactly(Outcome.ALONE)

        assertThat(practise().finished()).isEmpty()
        now += 1.days.inWholeMilliseconds
        practise().step<PracticeStep.Finding>()
        assertThat(storage.practice.exercises.first().single().progress!!.stage).isEqualTo(1)
    }

    @Test
    fun `a wrong try can be made good, but counts as help`() = runBlocking<Unit> {
        loseAsWhite()
        val practice = practise()
        practice.step<PracticeStep.Finding>()
        practice.play(sameMistake)
        practice.step<PracticeStep.NotYet>()
        // Nothing more can be played before going back.
        practice.play(goodMove)
        assertThat(practice.step<PracticeStep.NotYet>().review.move).isEqualTo(sameMistake)
        practice.tryAgain()
        practice.play(goodMove)
        practice.step<PracticeStep.Solved>()
        practice.next()
        assertThat(practice.finished()).containsExactly(Outcome.WITH_HELP)
    }

    @Test
    fun `the decisions of one game can be made again, and what was a mistake still comes back`() = runBlocking<Unit> {
        loseAsWhite()
        loseAsBlack()
        val practice = practise("white")
        practice.step<PracticeStep.Finding>()
        val ui = practice.await { (it as? PracticeState.Ready)?.ui }
        assertThat(ui.isOneGame).isTrue()
        assertThat(ui.total).isEqualTo(1)
        practice.play(goodMove)
        practice.step<PracticeStep.Solved>()
        practice.next()
        assertThat(practice.finished()).containsExactly(Outcome.ALONE)
        written()
        assertThat(storage.practice.attempts.first()).hasSize(1)
        assertThat(practise("nothing").finished()).isEmpty()
    }

    @Test
    fun `in a game of others both sides decide again, and nothing is held against the player`() = runBlocking<Unit> {
        review("others", "1. f3 e5 2. g4 Qh4#", GameMode.Imported("Ann", "Ben", side = null))
        written()
        assertThat(storage.practice.exercises.first()).isEmpty()
        assertThat(storage.reviews.moves.first()).isEmpty()
        val practice = practise("others")
        practice.step<PracticeStep.Finding>()
        practice.play(goodMove)
        practice.step<PracticeStep.Solved>()
        written()
        assertThat(storage.practice.attempts.first()).isEmpty()
    }

    @Test
    fun `the third hint is the answer`() = runBlocking<Unit> {
        loseAsWhite()
        val practice = practise()
        practice.step<PracticeStep.Finding>()
        practice.hint()
        assertThat(practice.step<PracticeStep.Hint>().step).isEqualTo(1)
        practice.next()
        practice.hint()
        practice.hint()
        assertThat(practice.step<PracticeStep.Hint>().step).isEqualTo(3)
        practice.play(goodMove)
        practice.next()
        assertThat(practice.finished()).containsExactly(Outcome.SHOWN)
        now += 11 * 60_000
        practise().step<PracticeStep.Finding>()
    }

    @Test
    fun `an engine that stops is not held against the player`() = runBlocking<Unit> {
        loseAsWhite()
        engine.isBroken = true
        val practice = practise()
        practice.step<PracticeStep.Finding>()
        practice.play(goodMove)
        assertThat(practice.step<PracticeStep.Failed>().tried).isEqualTo(goodMove)
        written()
        assertThat(storage.practice.attempts.first()).isEmpty()
        engine.isBroken = false
        practice.tryAgain()
        practice.step<PracticeStep.Solved>()
        practice.next()
        assertThat(practice.finished()).containsExactly(Outcome.ALONE)
    }

    @Test
    fun `touching Next twice skips nothing`() = runBlocking<Unit> {
        loseAsWhite()
        loseAsBlack()
        val practice = practise()
        for (number in 1..2) {
            val ui = practice.await { state -> (state as? PracticeState.Ready)?.ui?.takeIf { it.number == number } }
            assertThat(ui.total).isEqualTo(2)
            practice.play(if (ui.side == Side.WHITE) goodMove else Move.parseUci("g7g6"))
            practice.step<PracticeStep.Solved>()
            practice.next()
            practice.next()
        }
        assertThat(practice.finished()).containsExactly(Outcome.ALONE, Outcome.ALONE)
    }

    @Test
    fun `a deleted game is passed over`() = runBlocking<Unit> {
        loseAsWhite()
        loseAsBlack()
        storage.games.delete("white")
        val practice = practise()
        assertThat(practice.await { (it as? PracticeState.Ready)?.ui }.side).isEqualTo(Side.BLACK)
    }
}
