package com.chessforge.learn

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.analysis.Analyst
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.data.Storage
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineException
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.SearchResult
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Step
import com.chessforge.player.Confidence
import com.chessforge.player.Outcome
import com.chessforge.player.Progress
import com.chessforge.player.Topic
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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
class StudyViewModelTest {

    /** Finds every move equally good, except for those in [bad]. */
    private class FakeEngine : ChessEngine {
        var isBroken = false
        val bad = mutableSetOf<Move>()

        override suspend fun name() = "Fake"
        override suspend fun release() = Unit
        override suspend fun search(request: SearchRequest): SearchResult {
            if (isBroken) throw EngineException("Broken")
            val position = request.moves.fold(request.start, Position::play)
            val score = if (request.moves.lastOrNull() in bad) 900 else 0
            val lines = position.legalMoves.map { EngineLine(Score.Centipawns(if (it in bad) -900 else score), 2, listOf(it)) }
                .sortedByDescending { it.score }.take(request.lines)
            return SearchResult(lines.first().move, lines)
        }
    }

    private val engine = FakeEngine()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var now = 1_000.days.inWholeMilliseconds
    private val storage = Storage(ApplicationProvider.getApplicationContext<Context>(), scope) { now }
    private val main = UnconfinedTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(main)

    @After
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    private fun open(kind: StudyKind, id: String) = StudyViewModel(kind, id, { academy }, storage.study, Analyst(engine), { now })

    private suspend fun <T> StudyViewModel.await(find: (StudyState) -> T?): T {
        main.scheduler.advanceUntilIdle()
        return withTimeoutOrNull(5.seconds) {
            // Whatever the storage or the engine brings may set pieces in motion.
            while (true) {
                find(state.value)?.let { return@withTimeoutOrNull it }
                kotlinx.coroutines.delay(2)
                main.scheduler.advanceUntilIdle()
            }
            @Suppress("UNREACHABLE_CODE") error("Never")
        } ?: error("Still ${(state.value as? StudyState.Ready)?.ui?.let { "${it.step.position.fen} ${it.stage}" } ?: state.value}")
    }

    private suspend fun StudyViewModel.ui() = await { (it as? StudyState.Ready)?.ui }
    private suspend fun StudyViewModel.page(number: Int) = await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.number == number && it.stage != Stage.Watching } }
    private suspend inline fun <reified T : Stage> StudyViewModel.stage(): T = await { (it as? StudyState.Ready)?.ui?.stage as? T }
    private suspend fun StudyViewModel.finished() = await { it as? StudyState.Finished }

    /** Does whatever the page wants, without a mistake. */
    private suspend fun StudyViewModel.solve() {
        val ui = ui()
        when (val step = ui.step) {
            is Step.Show -> while ((ui().stage as Stage.Reading).let { it.isMoving || it.told < step.moves.size }) next()
            is Step.Find -> while (ui().stage !is Stage.Done) {
                val before = await { state -> (state as StudyState.Ready).ui.takeIf { it.stage is Stage.Thinking } }
                play(step.problem.line[before.played])
                main.scheduler.advanceUntilIdle()
            }
            is Step.Avoid -> {
                await { state -> (state as StudyState.Ready).ui.takeIf { it.isPlayable } }
                play(step.position.legalMoves.first { it != step.slip })
                stage<Stage.Done>()
            }
            is Step.Touch -> if (step.squares.isEmpty()) none() else step.squares.forEach(::touch)
            is Step.Place -> while (ui().stage is Stage.Thinking) touch(step.next(ui().touched).first())
            is Step.Ask -> answer(0)
        }
    }

    private suspend fun StudyViewModel.solveAll(): StudyState.Finished {
        val total = ui().total
        for (number in 1..total) {
            page(number)
            solve()
            next()
        }
        return finished()
    }

    @Test
    fun `every lesson can be gone through from the first page to the last`() = runBlocking<Unit> {
        for (lesson in academy.lessons) {
            val study = open(StudyKind.LESSON, lesson.id)
            assertWithMessage("$lesson").that(study.ui().total).isAtLeast(lesson.steps.size)
            val end = study.solveAll()
            assertWithMessage("$lesson").that(end.outcomes.toSet()).containsExactly(Outcome.ALONE)
            assertThat(end.outcomes.size).isAtLeast(lesson.tasks.size)
        }
        storage.study.seenAt()
        val studied = storage.study.lessons.first()
        assertThat(studied.keys).containsExactlyElementsIn(academy.lessons.map { it.id })
        assertThat(studied.values.all { it.isLearned && it.step == 0 }).isTrue()
    }

    @Test
    fun `a lesson goes on where it was left, and going back changes nothing`() = runBlocking<Unit> {
        val first = open(StudyKind.LESSON, "forks")
        for (number in 1..4) {
            first.page(number)
            first.solve()
            first.next()
        }
        first.page(5)
        first.back()
        assertThat(first.ui().number).isEqualTo(4)
        storage.study.seenAt()

        val again = open(StudyKind.LESSON, "forks")
        assertThat(again.ui().number).isEqualTo(4)
        val tasks = academy.find("forks")!!.steps.take(3).count { it is Step.Task }
        // What was done before counts.
        for (number in 4..again.ui().total) {
            again.page(number)
            again.solve()
            again.next()
        }
        assertThat(again.finished().outcomes.size).isAtLeast(tasks + 1)
    }

    @Test
    fun `a wrong move is explained, a good one only turned down, and only the former counts`() = runBlocking<Unit> {
        // The engine looks ahead as soon as a page opens, so what it thinks has to be settled before.
        val (problem, second) = academy.revision(academy.find("forks")!!, 0, emptyMap(), now.hashCode()).map { (it as? Step.Find)?.problem }.filterNotNull()
        val good = problem.position.legalMoves.first { it != problem.line.first() }
        val wrong = second.position.legalMoves.first { it != second.line.first() && it != good }
        engine.bad += wrong
        val study = open(StudyKind.REVISION, "forks")
        val task = study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable } }
        assertThat((task.step as Step.Find).id).isEqualTo(problem.id)

        study.play(good)
        assertThat(study.stage<Stage.AlmostRight>().move).isEqualTo(good)
        assertThat(study.ui().position).isEqualTo(problem.position.play(good))
        study.tryAgain()
        study.solve()
        assertThat(study.stage<Stage.Done>().outcome).isEqualTo(Outcome.ALONE)

        study.next()
        study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable && it.number == 2 } }
        study.play(wrong)
        assertThat(study.stage<Stage.NotYet>().review!!.move).isEqualTo(wrong)
        study.tryAgain()
        study.solve()
        assertThat(study.stage<Stage.Done>().outcome).isEqualTo(Outcome.WITH_HELP)
    }

    @Test
    fun `the lesson goes on without the engine`() = runBlocking<Unit> {
        engine.isBroken = true
        val study = open(StudyKind.REVISION, "forks")
        val task = study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable } }
        val problem = (task.step as Step.Find).problem
        study.play(problem.position.legalMoves.first { it != problem.line.first() })
        assertThat(study.stage<Stage.NotYet>().review).isNull()
        study.tryAgain()
        study.solve()
        study.stage<Stage.Done>()
    }

    @Test
    fun `help comes step by step and ends with the solution`() = runBlocking<Unit> {
        val study = open(StudyKind.REVISION, "forks")
        study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable } }
        study.help()
        assertThat(study.stage<Stage.Thinking>().help).isEqualTo(1)
        study.help()
        assertThat(study.stage<Stage.Thinking>().help).isEqualTo(2)
        study.help()
        assertThat(study.stage<Stage.Done>().outcome).isEqualTo(Outcome.SHOWN)
        val end = study.ui()
        assertThat(end.played).isEqualTo((end.step as Step.Find).problem.line.size)
    }

    @Test
    fun `falling for a trap shows how it works, and any sound move walks past it`() = runBlocking<Unit> {
        val step = academy.find("trap-shilling")!!.steps.first() as Step.Avoid
        val study = open(StudyKind.LESSON, "trap-shilling")
        study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable } }
        assertThat(study.ui().lastMove).isEqualTo(step.lead)
        engine.bad += step.slip
        study.play(step.slip)
        assertThat(study.stage<Stage.NotYet>().move).isEqualTo(step.slip)
        study.tryAgain()
        study.solve()
        assertThat(study.stage<Stage.Done>().outcome).isEqualTo(Outcome.WITH_HELP)

        // Without the engine, too.
        engine.isBroken = true
        val again = open(StudyKind.REVISION, "trap-shilling")
        while (again.ui().step !is Step.Avoid) {
            val number = again.ui().number
            again.solve()
            again.next()
            again.page(number + 1)
        }
        again.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable } }
        again.play(step.slip)
        again.stage<Stage.NotYet>()
        again.tryAgain()
        again.solve()
        again.stage<Stage.Done>()
    }

    @Test
    fun `squares and answers can be wrong as well`() = runBlocking<Unit> {
        val study = open(StudyKind.REVISION, "knight")
        val outcomes = mutableListOf<Outcome>()
        for (number in 1..study.ui().total) {
            val ui = study.page(number)
            when (val step = ui.step) {
                is Step.Touch -> {
                    val none = com.chessforge.chess.Square.all.first { it !in step.squares && it != step.from }
                    study.touch(none)
                    assertThat(study.ui().missed).isEqualTo(none)
                    study.touch(checkNotNull(step.from))
                    step.squares.forEach(study::touch)
                }
                is Step.Ask -> {
                    study.answer(1)
                    study.answer(1)
                    assertThat(study.ui().ruledOut).containsExactly(1)
                    study.answer(0)
                }
                else -> study.solve()
            }
            outcomes += study.stage<Stage.Done>().outcome
            study.next()
        }
        assertThat(outcomes).contains(Outcome.WITH_HELP)
        assertThat(study.finished().outcomes).isEqualTo(outcomes)
    }

    @Test
    fun `a revision settles when the lesson comes back`() = runBlocking<Unit> {
        storage.study.finish("forks", listOf(Outcome.ALONE))
        now += 1.days.inWholeMilliseconds
        open(StudyKind.REVISION, "forks").solveAll()
        storage.study.seenAt()
        assertThat(storage.study.lessons.first().getValue("forks").progress).isEqualTo(Progress(2, now + 3.days.inWholeMilliseconds))
    }

    @Test
    fun `an examination gives no help and no second try, and spares the player what they know`() = runBlocking<Unit> {
        val course = academy.courses.first { it.id == "tactics" }
        val study = open(StudyKind.EXAMINATION, "tactics")
        val first = study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.stage is Stage.Thinking } }
        study.help()
        assertThat(study.stage<Stage.Done>().outcome).isEqualTo(Outcome.SHOWN)
        // Nothing shows what would have been right.
        assertThat(study.ui().played).isEqualTo(first.played)
        study.next()
        for (number in 2..first.total) {
            study.page(number)
            study.solve()
            study.next()
        }
        val end = study.finished()
        assertThat(end.results.map { it.lesson }.toSet()).containsExactlyElementsIn(course.lessons)
        storage.study.seenAt()
        // One mistake among so many is no reason to fail.
        assertThat(end.isPassed).isTrue()
        assertThat(storage.study.lessons.first().keys).containsExactlyElementsIn(course.lessons.map { it.id } - first.lesson!!.id + course.examination)
    }

    @Test
    fun `an examination that went badly is not passed`() = runBlocking<Unit> {
        val course = academy.courses.first { it.id == "opening" }
        val study = open(StudyKind.EXAMINATION, "opening")
        val total = study.await { state -> (state as? StudyState.Ready)?.ui }.total
        for (number in 1..total) {
            study.page(number)
            if (number * 2 > total) study.solve() else study.help()
            study.next()
        }
        assertThat(study.finished().isPassed).isFalse()
        storage.study.seenAt()
        assertThat(storage.study.lessons.first().keys).doesNotContain(course.examination)
    }

    @Test
    fun `a revision that is made up can be done, whatever it asks`() = runBlocking<Unit> {
        for (id in listOf("board", "notation", "stalemate", "castling", "centre", "development", "tempo")) {
            val study = open(StudyKind.REVISION, id)
            assertThat(study.solveAll().outcomes).isNotEmpty()
        }
    }

    @Test
    fun `puzzles about a theme are as hard as they should be, and move the strength`() = runBlocking<Unit> {
        val study = open(StudyKind.PUZZLES, "fork")
        assertThat(study.ui().total).isEqualTo(10)
        assertThat(study.ui().name).isEqualTo("fork")
        val first = study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable } }
        val problem = (first.step as Step.Find).problem
        assertThat(problem.themes).contains("fork")
        assertThat(problem.rating).isIn(com.google.common.collect.Range.closed(180, 1180))
        val end = study.solveAll()
        assertThat(end.results.single().lesson).isNull()
        assertThat(end.strength!!.first).isGreaterThan(end.strength.second + 50)
        storage.study.seenAt()
        assertThat(storage.study.tries.first().map { it.topic }.toSet()).containsExactly(Topic.PUZZLES)
        // The next ones are others.
        val again = open(StudyKind.PUZZLES, "fork")
        assertThat((again.ui().step as Step.Find).id).isNotIn(storage.study.tries.first().map { it.task })
    }

    @Test
    fun `whoever wants to is asked how sure they are, once for each puzzle and before anything is told`() = runBlocking<Unit> {
        val task = open(StudyKind.PUZZLES, "").await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable } }
        val problem = (task.step as Step.Find).problem
        val wrong = problem.position.legalMoves.first { it != problem.line.first() && !problem.position.play(it).let { after -> after.isCheck && after.legalMoves.isEmpty() } }
        engine.bad += wrong
        // The same puzzles again, now that the engine knows what it will think of them.
        val study = StudyViewModel(StudyKind.PUZZLES, "", { academy }, storage.study, Analyst(engine), { now }, asksConfidence = { true })
        study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable } }
        study.play(wrong)
        assertThat(study.ui().stage).isEqualTo(Stage.Sure(wrong))
        study.sure(Confidence.CERTAIN)
        study.stage<Stage.NotYet>()
        study.tryAgain()
        study.play(problem.line.first())
        assertThat(study.ui().stage).isNotInstanceOf(Stage.Sure::class.java)
        study.solve()
        study.stage<Stage.Done>()
        storage.study.seenAt()
        assertThat(storage.study.tries.first().single().confidence).isEqualTo(Confidence.CERTAIN)
        assertThat(storage.study.tries.first().single().outcome).isEqualTo(Outcome.WITH_HELP)
    }

    @Test
    fun `looking ahead means saying what the other side will do`() = runBlocking<Unit> {
        val study = open(StudyKind.CALCULATION, "")
        val total = study.ui().total
        var asked = 0
        for (number in 1..total) {
            study.page(number)
            var ui = study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable } }
            val line = (ui.step as Step.Find).problem.line
            while (ui.stage !is Stage.Done) {
                when (ui.stage) {
                    is Stage.Thinking -> study.play(line[ui.played])
                    Stage.Predicting -> {
                        val real = line[ui.played]
                        val others = ui.position.legalMoves - real
                        when (asked++) {
                            // Another move that is just as good counts, a worse one does not, and nobody has to guess.
                            0 -> study.play(others.firstOrNull() ?: real)
                            1 -> study.play(others.firstOrNull()?.also { engine.bad += it } ?: real)
                            2 -> study.help()
                            else -> study.play(real)
                        }
                    }
                    is Stage.Predicted -> study.next()
                    else -> Unit
                }
                ui = study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.stage != Stage.Watching && it.stage !is Stage.Checking } }
            }
            assertThat(ui.stage.outcome).isEqualTo(Outcome.ALONE)
            study.next()
        }
        val end = study.finished()
        assertThat(end.outcomes).hasSize(total)
        assertThat(end.predictions.occasions).isEqualTo(asked)
        assertThat(end.predictions.hits).isAtLeast(asked - 2)
        storage.study.seenAt()
        assertThat(storage.study.tries.first().count { it.topic == Topic.PREDICTION }).isEqualTo(asked)
    }

    @Test
    fun `the questions come before the move, and there may be nothing to find`() = runBlocking<Unit> {
        val study = open(StudyKind.THINKING, "")
        val total = study.ui().total
        for (number in 1..total) {
            val ui = study.page(number)
            val step = ui.step
            if (step is Step.Touch) {
                assertThat(step.look).isNotNull()
                if (step.squares.isEmpty()) {
                    study.none()
                } else {
                    study.none()
                    assertThat(study.ui().missedAll).isTrue()
                    step.squares.forEach(study::touch)
                }
                study.stage<Stage.Done>()
            } else {
                study.solve()
            }
            study.next()
        }
        assertThat(study.finished().outcomes).hasSize(total)
        assertThat(total).isGreaterThan(5)
    }

    @Test
    fun `in the head nothing shows until the player asks for it, or is done`() = runBlocking<Unit> {
        for (kind in listOf(StudyKind.SQUARES, StudyKind.FOLLOWING, StudyKind.STILL, StudyKind.BLINDFOLD)) {
            val study = open(kind, "")
            val total = study.ui().total
            assertWithMessage("$kind").that(total).isEqualTo(6)
            for (number in 1..total) {
                val ui = study.page(number)
                assertWithMessage("$kind").that(ui.isUnseen).isTrue()
                val real = ui.position.pieces
                assertWithMessage("$kind").that(ui.seen == real && kind != StudyKind.STILL).isFalse()
                if (number == 2) {
                    study.help()
                    assertWithMessage("$kind").that(study.ui().seen).isNull()
                }
                study.solve()
                val done = study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.stage is Stage.Done } }
                assertWithMessage("$kind").that(done.seen).isNull()
                assertWithMessage("$kind").that((done.stage as Stage.Done).outcome).isEqualTo(if (number == 2) Outcome.WITH_HELP else Outcome.ALONE)
                study.next()
            }
            assertThat(study.finished().outcomes).hasSize(total)
        }
    }

    @Test
    fun `a position is set up from words, piece by piece`() = runBlocking<Unit> {
        val study = open(StudyKind.PLACING, "")
        val total = study.ui().total
        assertThat(total).isEqualTo(6)
        for (number in 1..total) {
            val step = study.page(number).step as Step.Place
            assertThat(study.ui().seen).isEmpty()
            // The first try of the second position goes wrong.
            if (number == 2) {
                val empty = com.chessforge.chess.Square.all.first { step.position.pieceAt(it) == null }
                study.touch(empty)
                assertThat(study.ui().missed).isEqualTo(empty)
                assertThat(study.ui().seen).isEmpty()
            }
            while (study.ui().stage !is Stage.Done) {
                val placed = study.ui().touched
                study.touch(step.next(placed).first())
                assertThat(study.ui().touched).hasSize(placed.size + 1)
            }
            val done = study.ui()
            assertThat(done.touched).isEqualTo(step.position.pieces.keys)
            assertThat((done.stage as Stage.Done).outcome).isEqualTo(if (number == 2) Outcome.WITH_HELP else Outcome.ALONE)
            study.next()
        }
        assertThat(study.finished().outcomes).hasSize(total)
    }

    private companion object {
        val academy by lazy { Academy.load() }
    }
}
