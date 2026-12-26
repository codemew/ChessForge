package com.chessforge.train

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.analysis.Analyst
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.data.Storage
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineException
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.SearchResult
import com.chessforge.knowledge.Endgame
import com.chessforge.player.Outcome
import com.google.common.truth.Truth.assertThat
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class EndgameViewModelTest {

    /** Knows nothing but what [verdict] says about White's chances, and answers with the first legal move or [answer]. */
    private class FakeEngine : ChessEngine {
        var verdict = 600
        var answer: Move? = null
        var isBroken = false
        override suspend fun name() = "Fake"
        override suspend fun release() = Unit
        override suspend fun search(request: SearchRequest): SearchResult {
            if (isBroken) throw EngineException("Broken")
            val position = request.moves.fold(request.start, Position::play)
            val score = if (position.sideToMove == Side.WHITE) verdict else -verdict
            val move = answer?.takeIf(position::isLegal) ?: position.legalMoves.first()
            return SearchResult(move, listOf(EngineLine(Score.Centipawns(score), 3, listOf(move))))
        }
    }

    private val engine = FakeEngine()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val storage = Storage(ApplicationProvider.getApplicationContext<Context>(), scope) { 1_000 }
    private val main = UnconfinedTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(main)

    @After
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    private fun open(id: String) = EndgameViewModel(Endgame.all().first { it.id == id }, storage.study, Analyst(engine)).also { it.setVisible(true) }

    private suspend fun EndgameViewModel.await(isThere: (EndgameUi) -> Boolean): EndgameUi = withTimeoutOrNull(5.seconds) {
        while (!isThere(state.value)) {
            main.scheduler.advanceUntilIdle()
            delay(2)
        }
        state.value
    } ?: error("Still ${state.value.stage}, ${state.value.game}")

    private fun EndgameViewModel.play(san: String) = play(San.parse(state.value.game.position, san)!!)
    private suspend fun EndgameViewModel.turn() = await { it.stage is EndgameStage.Thinking }

    /** Plays [moves] for White, with the answers after the slashes. Without an answer the game is over. */
    private suspend fun EndgameViewModel.playAll(vararg moves: String) {
        for (pair in moves) {
            turn()
            engine.answer = pair.substringAfter('/', "").takeIf { it.isNotEmpty() }?.let(Move::parseUci)
            play(pair.substringBefore('/'))
            await { it.stage != EndgameStage.Answering }
        }
    }

    @Test
    fun `mate is reached, and noted as learned`() = runBlocking<Unit> {
        val endgame = open("two-rooks")
        endgame.playAll("Ra4/d5e5", "Rh5+/e5e6", "Ra6+/e6e7", "Rh7+/e7e8")
        assertThat(endgame.state.value.moves).isEqualTo(4)
        endgame.playAll("Ra8#")
        assertThat(endgame.state.value.stage).isEqualTo(EndgameStage.Reached(Outcome.ALONE))
        storage.study.seenAt()
        assertThat(storage.study.lessons.first().getValue("endgame:two-rooks").isLearned).isTrue()
    }

    @Test
    fun `a move that gives the win away is taken back, and counts as help`() = runBlocking<Unit> {
        val endgame = open("pawn-front")
        engine.verdict = 0
        endgame.play("e3")
        assertThat((endgame.await { it.stage is EndgameStage.Slipped }.stage as EndgameStage.Slipped).reason).isEqualTo(EndgameStage.Reason.THROWN_AWAY)
        // Nothing more can be played before going back.
        endgame.play(Move.parseUci("e8d8"))
        assertThat(endgame.state.value.game.plies).hasSize(1)
        endgame.tryAgain()
        assertThat(endgame.state.value.game.plies).isEmpty()

        engine.verdict = 700
        // The other king goes for a walk instead of defending.
        endgame.playAll("Kd5/e8d8", "e4/d8c8", "e5/c8b8", "e6/b8a8", "e7/a8b8", "e8=Q+")
        assertThat(endgame.state.value.stage).isEqualTo(EndgameStage.Reached(Outcome.WITH_HELP))
    }

    @Test
    fun `stalemate is explained as what it is`() = runBlocking<Unit> {
        val endgame = open("queen")
        // The king walks into the corner, and the queen comes one step too close.
        endgame.playAll("Qd7/e5f4", "Kd1/f4g3", "Kc1/g3h2", "Qf7/h2h1", "Qf2")
        assertThat(endgame.state.value.stage).isEqualTo(EndgameStage.Slipped(EndgameStage.Reason.STALEMATE))
        endgame.tryAgain()
        assertThat(endgame.state.value.game.plies).hasSize(8)
    }

    @Test
    fun `holding out long enough is a draw, and losing the thread is not`() = runBlocking<Unit> {
        val endgame = open("philidor")
        engine.verdict = 20
        endgame.play("Ra6")
        endgame.turn()
        engine.verdict = 500
        endgame.play(endgame.state.value.game.position.legalMoves.first())
        assertThat((endgame.await { it.stage is EndgameStage.Slipped }.stage as EndgameStage.Slipped).reason).isEqualTo(EndgameStage.Reason.THROWN_AWAY)
        endgame.startOver()
        assertThat(endgame.state.value.game.plies).isEmpty()

        engine.verdict = 20
        var side = 0
        while (endgame.await { it.stage is EndgameStage.Thinking || it.stage is EndgameStage.Reached }.stage is EndgameStage.Thinking) {
            val position = endgame.state.value.game.position
            endgame.play(position.legalMoves.filter { !position.isCapture(it) }.let { it[side++ % it.size] })
        }
        assertThat((endgame.state.value.stage as EndgameStage.Reached).outcome).isEqualTo(Outcome.ALONE)
    }

    @Test
    fun `help comes in three steps, and an engine that stops can be asked again`() = runBlocking<Unit> {
        val endgame = open("rook")
        endgame.help()
        assertThat(endgame.state.value.stage).isEqualTo(EndgameStage.Thinking(1))
        assertThat(endgame.state.value.best).isNull()
        endgame.help()
        assertThat(endgame.await { it.best != null }.stage).isEqualTo(EndgameStage.Thinking(2))
        endgame.help()
        endgame.await { it.stage == EndgameStage.Thinking(3) }
        endgame.help()
        assertThat(endgame.state.value.stage).isEqualTo(EndgameStage.Thinking(3))

        engine.isBroken = true
        endgame.play("Ra4")
        endgame.await { it.stage == EndgameStage.Failed }
        engine.isBroken = false
        endgame.tryAgain()
        assertThat(endgame.turn().game.plies).hasSize(2)
    }
}
