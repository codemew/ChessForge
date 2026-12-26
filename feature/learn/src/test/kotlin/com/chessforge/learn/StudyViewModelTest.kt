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
import com.chessforge.player.Outcome
import com.chessforge.player.Progress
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
import kotlinx.coroutines.withTimeout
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

    private fun open(kind: StudyKind, id: String) = StudyViewModel(kind, id, { academy }, storage.study, Analyst(engine)) { now }

    private suspend fun <T> StudyViewModel.await(find: (StudyState) -> T?): T {
        main.scheduler.advanceUntilIdle()
        return withTimeout(5.seconds) {
            // Whatever the storage or the engine brings may set pieces in motion.
            while (true) {
                find(state.value)?.let { return@withTimeout it }
                kotlinx.coroutines.delay(2)
                main.scheduler.advanceUntilIdle()
            }
            @Suppress("UNREACHABLE_CODE") error("Never")
        }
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
            is Step.Touch -> step.squares.forEach(::touch)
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
        val study = open(StudyKind.REVISION, "forks")
        val task = study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable } }
        val problem = (task.step as Step.Find).problem
        val (good, bad) = problem.position.legalMoves.filter { it != problem.line.first() }
        engine.bad += bad

        study.play(good)
        assertThat(study.stage<Stage.AlmostRight>().move).isEqualTo(good)
        assertThat(study.ui().position).isEqualTo(problem.position.play(good))
        study.tryAgain()
        study.solve()
        assertThat(study.stage<Stage.Done>().outcome).isEqualTo(Outcome.ALONE)

        study.next()
        val next = study.await { state -> (state as? StudyState.Ready)?.ui?.takeIf { it.isPlayable && it.number == 2 } }
        val wrong = (next.step as Step.Find).problem.let { other -> other.position.legalMoves.first { it != other.line.first() } }
        engine.bad += wrong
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
        assertThat(storage.study.lessons.first().keys).containsExactlyElementsIn(course.lessons.map { it.id } - first.lesson.id)
    }

    private companion object {
        val academy by lazy { Academy.load() }
    }
}
