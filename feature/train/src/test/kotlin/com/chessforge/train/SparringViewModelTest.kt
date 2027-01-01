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
import com.chessforge.knowledge.AnswerBook
import com.chessforge.knowledge.Openings
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.random.Random
import kotlin.time.Duration.Companion.days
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
class SparringViewModelTest {

    /** Thinks that every move of the rook's pawns costs [price]. */
    private class FakeEngine : ChessEngine {
        var price = 400
        var isBroken = false
        override suspend fun name() = "Fake"
        override suspend fun release() = Unit
        override suspend fun search(request: SearchRequest): SearchResult {
            if (isBroken) throw EngineException("Broken")
            val position = request.moves.fold(request.start, Position::play)
            val gift = request.moves.lastOrNull()?.takeIf { it.to.fileLetter in "ah" }?.let { price } ?: 0
            val move = position.legalMoves.first { it.to.fileLetter !in "ah" }
            return SearchResult(move, listOf(EngineLine(Score.Centipawns(gift), 3, listOf(move))))
        }
    }

    private var now = 1_000L
    private val engine = FakeEngine()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val storage = Storage(ApplicationProvider.getApplicationContext<Context>(), scope) { now }
    private val main = UnconfinedTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(main)

    @After
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    /** Once everything is stored that was to be stored before. */
    private suspend fun stageOf(question: String): Int? {
        storage.study.seenAt()
        return storage.study.lessons.first()[question]?.progress?.stage
    }

    private fun moves(text: String): List<Move> {
        var position = Position.START
        return text.split(' ').filter { it.isNotEmpty() }.map { san -> San.parse(position, san)!!.also { position = position.play(it) } }
    }

    private fun open(beginning: String, side: Side) = SparringViewModel(moves(beginning), side, null, storage.study, Analyst(engine), Random(5), { now }, { books })

    private suspend fun SparringViewModel.await(what: String, isThere: (SparringUi) -> Boolean): SparringUi = withTimeoutOrNull(20.seconds) {
        while (!isThere(state.value)) {
            main.scheduler.advanceUntilIdle()
            delay(1)
        }
        state.value
    } ?: error("Still waiting for $what: ${state.value.stage}, ${state.value.game}")

    private fun SparringViewModel.play(san: String) = play(San.parse(state.value.position, san)!!)
    private suspend fun SparringViewModel.asked() = await("a question") { it.stage is SparringStage.Asking }
    private val SparringUi.asking get() = stage as SparringStage.Asking
    private fun SparringUi.san(move: Move) = San.format(position, move)

    @Test
    fun `new answers are shown with their counters, and Hoot goes on with one of them`() = runBlocking<Unit> {
        val sparring = open(ITALIAN, Side.BLACK)
        val first = sparring.asked()
        assertThat(first.asking).isEqualTo(SparringStage.Asking(isNew = true, isShown = true))
        assertThat(first.guide!!.id).isEqualTo("italian")
        assertThat(first.opening!!.name).isEqualTo("Italian Game")
        val knight = first.choices.single { first.san(it.answer.move) == "Nf6" }
        assertThat(knight.name).isEqualTo("Two Knights Defence")
        // The ones with a name come first, and one of all is the best.
        assertThat(first.choices.map { it.isKnown }).isInOrder(reverseOrder<Boolean>())
        assertThat(first.choices.count { it.isBest }).isEqualTo(1)
        assertThat(knight.why).contains("counter-attack")
        assertThat(knight.counters).isNotEmpty()
        assertThat(knight.behind.all).isGreaterThan(knight.behind.seen)
        assertThat(first.known.seen).isEqualTo(0)

        sparring.play("Nf6")
        val second = sparring.await("the next question") { it.stage is SparringStage.Asking && it.game.plies.size == 7 }
        assertThat(second.reply!!.move).isEqualTo(second.game.plies.last().move)
        // What he plays is in the books, and so are the others he might have played.
        assertThat(second.others.map { it.move }).contains(moves("$ITALIAN Nf6 Ng5").last().takeIf { it != second.reply.move } ?: moves("$ITALIAN Nf6 d3").last())
        sparring.await("what has been seen") { it.known.seen == 1 }

        // He takes his move back if somebody wants to see another one.
        val other = second.others.first().move
        sparring.replyWith(other)
        val changed = sparring.await("the other move") { it.reply?.move == other && it.stage is SparringStage.Asking }
        assertThat(changed.game.plies).hasSize(7)
        assertThat(changed.others.map { it.move }).contains(second.reply.move)
        sparring.back()
        assertThat(sparring.await("the first question again") { it.game.plies.size == 5 && it.stage is SparringStage.Asking }.asking.isNew).isFalse()
    }

    @Test
    fun `what has been seen is asked from memory, and comes back when it is due`() = runBlocking<Unit> {
        val question = books.first.questionAt(moves(ITALIAN).fold(Position.START, Position::play)).lesson
        val sparring = open(ITALIAN, Side.BLACK)
        sparring.asked()
        sparring.play("Bc5")
        sparring.await("the next question") { it.stage is SparringStage.Asking && it.game.plies.size == 7 }
        assertThat(stageOf(question)).isEqualTo(0)

        now += 2.days.inWholeMilliseconds
        sparring.again()
        val recall = sparring.await("the question once more") { it.stage is SparringStage.Asking && it.game.plies.size == 5 }
        assertThat(recall.asking).isEqualTo(SparringStage.Asking(isNew = false, isShown = false))
        sparring.play("Nf6")
        val found = sparring.await("the verdict") { it.stage is SparringStage.Found }
        assertThat(found.choices.size).isGreaterThan(1)
        sparring.await("what is known by heart") { it.known.known == 1 }
        assertThat(stageOf(question)).isEqualTo(1)
        // On with another answer that is as good.
        sparring.goOn(moves("$ITALIAN Bc5").last())
        val next = sparring.await("his answer") { it.stage is SparringStage.Asking && it.game.plies.size == 7 }
        assertThat(next.game.moves[5]).isEqualTo(moves("$ITALIAN Bc5").last())
    }

    @Test
    fun `being shown the answers proves nothing`() = runBlocking<Unit> {
        val question = books.first.questionAt(moves(ITALIAN).fold(Position.START, Position::play)).lesson
        val sparring = open(ITALIAN, Side.BLACK)
        sparring.asked()
        sparring.play("Bc5")
        sparring.await("the next question") { it.game.plies.size == 7 && it.stage is SparringStage.Asking }
        assertThat(stageOf(question)).isEqualTo(0)
        now += 2.days.inWholeMilliseconds
        sparring.again()
        sparring.await("the question once more") { it.stage is SparringStage.Asking && it.game.plies.size == 5 }
        sparring.show()
        assertThat(sparring.state.value.asking.isShown).isTrue()
        sparring.play("Bc5")
        sparring.await("the next question") { it.game.plies.size == 7 && it.stage is SparringStage.Asking }
        assertThat(stageOf(question)).isEqualTo(0)
    }

    @Test
    fun `a weak move from the books is met by its counter, and taken back`() = runBlocking<Unit> {
        val sparring = open(ITALIAN, Side.BLACK)
        sparring.asked()
        sparring.play("Nd4")
        val wrong = sparring.state.value
        val stage = wrong.stage as SparringStage.Wrong
        assertThat(stage.worth!!.centipawns!!).isLessThan(-50)
        assertThat(wrong.position.isLegal(stage.counter!!)).isTrue()
        sparring.tryAgain()
        // The answers are there again as they were.
        assertThat(sparring.state.value.asking.isShown).isTrue()
        assertThat(sparring.state.value.game.plies).hasSize(5)
    }

    @Test
    fun `Stockfish judges what no book knows`() = runBlocking<Unit> {
        val sparring = open(ITALIAN, Side.BLACK)
        sparring.asked()
        sparring.play("a5")
        val wrong = sparring.await("the verdict") { it.stage is SparringStage.Wrong }.stage as SparringStage.Wrong
        assertThat(wrong.review!!.move).isEqualTo(moves("$ITALIAN a5").last())
        assertThat(wrong.counter).isNotNull()
        sparring.tryAgain()
        engine.price = 0
        sparring.play("a5")
        // Cached evaluations would say the same as before, so another move of the same kind.
        sparring.await("the same verdict") { it.stage is SparringStage.Wrong }
        sparring.tryAgain()
        sparring.play("Rb8")
        assertThat((sparring.await("a good word") { it.stage is SparringStage.Over }.stage as SparringStage.Over).isOwnWay).isTrue()
        sparring.back()
        sparring.asked()
        engine.isBroken = true
        sparring.play("h5")
        assertThat((sparring.await("no verdict") { it.stage is SparringStage.Wrong }.stage as SparringStage.Wrong).review).isNull()
    }

    @Test
    fun `round after round, every counter has its turn and every question comes up`() = runBlocking<Unit> {
        val beginning = "e4 e5 Nf3 Nc6 Bc4 Bc5 b4"
        val sparring = open(beginning, Side.BLACK)
        val all = sparring.asked().known.all
        assertThat(all).isAtLeast(20)
        var rounds = 0
        while (sparring.state.value.known.seen < all) {
            // Every round has something new, as long as there is anything.
            val before = sparring.state.value.known.seen
            assertWithMessage("rounds for $all questions, $before seen").that(rounds++).isLessThan(all)
            while (true) {
                val ui = sparring.await("a question or the end") { it.stage is SparringStage.Asking || it.stage is SparringStage.Over }
                if (ui.stage is SparringStage.Over) break
                // Wherever there is most left to see.
                sparring.play(ui.choices.maxBy { it.behind.all - it.behind.seen }.answer.move)
                if (sparring.state.value.stage is SparringStage.Found) sparring.goOn()
            }
            assertThat(sparring.state.value.known.seen).isGreaterThan(before)
            sparring.again()
            sparring.asked()
        }
        assertThat(storage.study.seenAt()).isEmpty()
        assertThat(storage.study.lessons.first().keys).containsExactlyElementsIn(books.first.questions(moves(beginning).fold(Position.START, Position::play), Side.BLACK).map { it.lesson })
    }

    @Test
    fun `playing White he leaves the first move to the player, and as Black he begins`() = runBlocking<Unit> {
        val white = open("", Side.WHITE).asked()
        assertThat(white.game.plies).isEmpty()
        assertThat(white.choices.map { white.san(it.answer.move) }).containsAtLeast("e4", "d4", "Nf3")
        val black = open("", Side.BLACK).asked()
        assertThat(black.game.plies).hasSize(1)
        assertThat(black.reply!!.why).isNotEmpty()
    }

    private companion object {
        const val ITALIAN = "e4 e5 Nf3 Nc6 Bc4"
        val books by lazy { AnswerBook.load() to Openings.load() }
    }
}
