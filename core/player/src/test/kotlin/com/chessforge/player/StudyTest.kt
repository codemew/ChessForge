package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Style
import com.chessforge.knowledge.Academy
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.time.Duration.Companion.days
import org.junit.Test

class StudyTest {

    private val now = 100.days.inWholeMilliseconds
    private fun learned(dueInDays: Int, stage: Int = 1) = Studied(9, Progress(stage, now + dueInDays.days.inWholeMilliseconds))

    @Test
    fun `a lesson is judged by most of its tasks`() {
        fun of(alone: Int, all: Int) = overall(List(all) { if (it < alone) Outcome.ALONE else Outcome.SHOWN })
        assertThat(of(4, 4)).isEqualTo(Outcome.ALONE)
        assertThat(of(3, 4)).isEqualTo(Outcome.ALONE)
        assertThat(of(2, 4)).isEqualTo(Outcome.WITH_HELP)
        assertThat(of(1, 4)).isEqualTo(Outcome.SHOWN)
        assertThat(of(0, 0)).isEqualTo(Outcome.ALONE)
    }

    @Test
    fun `a lesson comes back later each time, and never on the same day`() {
        val day = 1.days.inWholeMilliseconds
        val well = List(4) { Outcome.ALONE }
        val badly = List(4) { Outcome.SHOWN }
        val first = afterLesson(null, well, now)
        assertThat(first).isEqualTo(Progress(1, now + day))
        val second = afterLesson(first, well, now + day)
        assertThat(second).isEqualTo(Progress(2, now + 4 * day))
        assertThat(afterLesson(second, badly, now + 4 * day)).isEqualTo(Progress(0, now + 5 * day))
        assertThat(afterLesson(null, badly, now)).isEqualTo(Progress(0, now + day))
    }

    @Test
    fun `an examination spares the player what they know`() {
        val day = 1.days.inWholeMilliseconds
        val right = listOf(Outcome.ALONE)
        val wrong = listOf(Outcome.ALONE, Outcome.SHOWN)
        assertThat(afterExamination(null, right, now)).isEqualTo(Progress(2, now + 7 * day))
        assertThat(afterExamination(null, wrong, now)).isNull()
        val learned = Progress(3, now + 5 * day)
        assertThat(afterExamination(learned, right, now)).isEqualTo(learned)
        assertThat(afterExamination(learned, wrong, now)).isEqualTo(Progress(3, now))
        assertThat(afterExamination(Progress(3, now - day), right, now)).isEqualTo(Progress(4, now + 30 * day))
    }

    @Test
    fun `what is due comes first, then what was begun, then what helps most, then the curriculum`() {
        val first = academy.lessons.first()
        fun next(studied: Map<String, Studied>, focus: Cause? = null, strength: Int? = null) = nextLesson(academy, studied, focus, strength, now)

        assertThat(next(emptyMap())).isEqualTo(NextLesson.Learn(first))
        val helps = next(emptyMap(), Cause.LEFT_LOOSE) as NextLesson.Helps
        assertThat(helps.lesson.helps).contains(Cause.LEFT_LOOSE.name)
        val begun = mapOf("forks" to Studied(3, null))
        assertThat(next(begun, Cause.LEFT_LOOSE)).isEqualTo(NextLesson.Continue(academy.find("forks")!!, 3))
        val due = begun + mapOf("pins" to learned(-1), "skewers" to learned(-2), "values" to learned(3))
        assertThat(next(due)).isEqualTo(NextLesson.Revise(academy.find("skewers")!!, others = 1))
    }

    @Test
    fun `every kind of mistake has a lesson that helps against it`() {
        for (cause in Cause.entries) {
            for (strength in listOf(null, 700, 1200, 1700)) {
                val next = nextLesson(academy, emptyMap(), cause, strength, now)
                assertWithMessage("$cause at $strength").that(next).isInstanceOf(NextLesson.Helps::class.java)
            }
        }
    }

    @Test
    fun `strong players are not sent back to the first lesson, and in the end nothing is left`() {
        val next = nextLesson(academy, emptyMap(), null, 1700, now)!!
        assertThat(next.lesson.rating.last).isAtLeast(1700)
        val all = academy.lessons.associate { it.id to learned(5) }
        assertThat(nextLesson(academy, all, Cause.LEFT_LOOSE, 1700, now)).isNull()
        // Not even a very strong player is told that there is nothing to learn while there is.
        assertThat(nextLesson(academy, all - "values", null, 2500, now)).isEqualTo(NextLesson.Learn(academy.find("values")!!))
    }

    @Test
    fun `the plan makes room for revision and for something new`() {
        val level = Challenge(ComputerLevel.LEVEL_3, Style.UNIVERSAL, Challenge.Reason.NEXT)
        val next = NextLesson.Learn(academy.lessons.first())
        assertThat(planToday(30, Waiting(4, 2), next, null, level, Today())).containsExactly(
            Task.Revise(2, 6, isDone = false),
            Task.Practise(4, null, 4, isDone = false),
            Task.Learn(next, 10, isDone = false),
            Task.Play(level, null, 10, isDone = false),
        ).inOrder()
        // With little time, one thing is done properly.
        assertThat(planToday(15, Waiting(0, 0), next, null, level, Today()).single()).isInstanceOf(Task.Play::class.java)
        for (minutes in listOf(10, 15, 20, 30, 45, 60)) for (waiting in listOf(0, 3, 50)) for (due in listOf(0, 1, 9)) {
            val plan = planToday(minutes, Waiting(waiting, due), next, null, level, Today())
            assertWithMessage("$minutes, $waiting, $due").that(plan.sumOf { it.minutes }).isAtMost(minutes)
            assertThat(plan).isNotEmpty()
        }
        val done = planToday(30, Waiting(0, 0), null, null, level, Today(exercises = 4, games = 1, revisions = 2, lessons = 1))
        assertThat(done).hasSize(4)
        assertThat(done.all { it.isDone }).isTrue()
    }

    private companion object {
        val academy by lazy { Academy.load() }
    }
}
