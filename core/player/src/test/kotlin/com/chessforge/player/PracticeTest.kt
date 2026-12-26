package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Style
import com.google.common.truth.Truth.assertThat
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import org.junit.Test

class PracticeTest {

    private val day = 1.days.inWholeMilliseconds
    private val now = 1_000 * day

    @Test
    fun `what is solved alone comes back later each time`() {
        val steps = generateSequence(Progress.after(null, Outcome.ALONE, now)) { Progress.after(it, Outcome.ALONE, it.dueAtMillis) }.take(6).toList()
        val waits = (listOf(now) + steps.map { it.dueAtMillis }).zipWithNext { from, to -> (to - from) / day }
        assertThat(waits).containsExactly(1L, 3L, 7L, 30L, 90L, 90L).inOrder()
        assertThat(steps.last().mastery).isEqualTo(Mastery.MASTERED)
    }

    @Test
    fun `help slows it down, and an answer that was shown starts over`() {
        val known = Progress(stage = 3, dueAtMillis = now)
        assertThat(Progress.after(known, Outcome.WITH_HELP, now)).isEqualTo(Progress(2, now + day))
        assertThat(Progress.after(known, Outcome.SHOWN, now)).isEqualTo(Progress(0, now + 10.minutes.inWholeMilliseconds))
        assertThat(Progress.after(null, Outcome.WITH_HELP, now).stage).isEqualTo(0)
    }

    @Test
    fun `solving it again before it is due changes nothing, but failing does`() {
        val known = Progress(stage = 3, dueAtMillis = now + 5 * day)
        assertThat(Progress.after(known, Outcome.ALONE, now)).isEqualTo(known)
        assertThat(Progress.after(known, Outcome.SHOWN, now).stage).isEqualTo(0)
    }

    @Test
    fun `mastery follows the time something was remembered for`() {
        assertThat((1..5).map { Progress(it, 0).mastery })
            .containsExactly(Mastery.LEARNING, Mastery.LEARNING, Mastery.LEARNING, Mastery.RELIABLE, Mastery.MASTERED).inOrder()
    }

    private fun exercise(id: String, cause: Cause = Cause.LEFT_LOOSE, cost: Double = 0.2, position: String = id, due: Long? = null) =
        Exercise(id, 9, cause, cost, position, playedAtMillis = 0, progress = due?.let { Progress(1, it) })

    private fun ids(exercises: List<Exercise>) = exercises.map { it.gameId }

    @Test
    fun `what is due comes first, then new positions with the focus ahead`() {
        val exercises = listOf(
            exercise("cheap"),
            exercise("dear", cost = 0.6),
            exercise("focus", Cause.OVERLOOKED_THREAT),
            exercise("later", due = now + 1),
            exercise("due", due = now - 1),
            exercise("overdue", due = now - 9),
        )
        assertThat(ids(queue(exercises, emptyList(), Cause.OVERLOOKED_THREAT, now, now)))
            .containsExactly("overdue", "due", "focus", "dear", "cheap").inOrder()
    }

    @Test
    fun `the same position from several games is one exercise, and leads the others`() {
        val exercises = listOf(exercise("dear", cost = 0.6), exercise("a", position = "same"), exercise("b", position = "same"))
        val queue = queue(exercises, emptyList(), null, now, now)
        assertThat(queue.map { it.position }).containsExactly("same", "dear").inOrder()
        assertThat(queue.first().times).isEqualTo(2)
        // Once it has been practised, the other game does not bring it up again.
        val practised = exercises.dropLast(1) + exercise("b", position = "same", due = now + 9)
        assertThat(ids(queue(practised, emptyList(), null, now, now))).containsExactly("dear")
    }

    @Test
    fun `only a few new positions a day`() {
        val exercises = (1..20).map { exercise("$it") }
        assertThat(queue(exercises, emptyList(), null, now, now)).hasSize(NEW_PER_DAY)
        val begun = listOf(Attempt("x", 1, now + 5, Outcome.ALONE), Attempt("y", 1, now + 6, Outcome.SHOWN), Attempt("y", 1, now + 7, Outcome.ALONE))
        assertThat(queue(exercises, begun, null, now + 9, now)).hasSize(NEW_PER_DAY - 2)
        val reviewedToday = listOf(Attempt("x", 1, now - day, Outcome.ALONE), Attempt("x", 1, now + 5, Outcome.ALONE))
        assertThat(queue(exercises, reviewedToday, null, now + 9, now)).hasSize(NEW_PER_DAY)
    }

    @Test
    fun `retention looks at what was solved a week or more ago`() {
        val attempts = listOf(
            Attempt("a", 1, now, Outcome.ALONE), Attempt("a", 1, now + 3 * day, Outcome.SHOWN), Attempt("a", 1, now + 12 * day, Outcome.ALONE),
            Attempt("b", 1, now, Outcome.ALONE), Attempt("b", 1, now + 7 * day, Outcome.ALONE), Attempt("b", 1, now + 40 * day, Outcome.WITH_HELP),
        )
        assertThat(retention(attempts)).isEqualTo(Count(2, 1))
        assertThat(retention(emptyList())).isEqualTo(Count.NONE)
    }

    @Test
    fun `a day begins at midnight where the player is`() {
        val zone = ZoneId.of("Asia/Kolkata")
        val evening = ZonedDateTime.of(2026, 3, 5, 23, 59, 0, 0, zone)
        assertThat(startOfDay(evening.toInstant().toEpochMilli(), zone)).isEqualTo(evening.withHour(0).withMinute(0).toInstant().toEpochMilli())
    }

    // --- The plan ---

    private val challenge = Challenge(ComputerLevel.LEVEL_3, Style.UNIVERSAL, Challenge.Reason.NEXT)

    @Test
    fun `the plan fits the time there is`() {
        for (minutes in listOf(10, 20, 30, 45)) for (waiting in listOf(0, 2, 5, 30)) {
            val plan = planToday(minutes, Waiting(waiting, 0), null, Cause.LEFT_LOOSE, challenge, Today())
            assertThat(plan).isNotEmpty()
            assertThat(plan.sumOf { it.minutes }).isAtMost(minutes)
        }
        assertThat(planToday(20, Waiting(5, 0), null, null, challenge, Today()))
            .containsExactly(Task.Practise(5, null, 5, isDone = false), Task.Play(challenge, null, 15, isDone = false)).inOrder()
        // Ten minutes with something to practise are too short for a game as well.
        assertThat(planToday(10, Waiting(5, 0), null, null, challenge, Today()).single()).isInstanceOf(Task.Practise::class.java)
        assertThat(planToday(10, Waiting(0, 0), null, null, challenge, Today()).single()).isInstanceOf(Task.Play::class.java)
    }

    @Test
    fun `the plan stays the same while it is carried out`() {
        assertThat(planToday(20, Waiting(3, 0), null, null, challenge, Today(exercises = 2)).first()).isEqualTo(Task.Practise(5, null, 5, isDone = false))
        val done = planToday(20, Waiting(0, 0), null, null, challenge, Today(exercises = 5, games = 1))
        assertThat(done.map { it.isDone }).containsExactly(true, true)
    }

    private fun played(vararg scores: Double, level: ComputerLevel = ComputerLevel.LEVEL_3) = scores.map { Played(level, it) }

    @Test
    fun `the level follows the results`() {
        assertThat(suggestLevel(emptyList())).isEqualTo(ComputerLevel.LEVEL_2)
        assertThat(suggestLevel(played(1.0, 1.0))).isEqualTo(ComputerLevel.LEVEL_3)
        assertThat(suggestLevel(played(1.0, 1.0, 1.0))).isEqualTo(ComputerLevel.LEVEL_4)
        assertThat(suggestLevel(played(0.0, 0.0, 0.0))).isEqualTo(ComputerLevel.LEVEL_2)
        assertThat(suggestLevel(played(0.0, 0.0, 1.0, 0.5, 1.0, 0.0))).isEqualTo(ComputerLevel.LEVEL_3)
        assertThat(suggestLevel(played(1.0, 1.0, 1.0) + played(0.0, level = ComputerLevel.LEVEL_4))).isEqualTo(ComputerLevel.LEVEL_4)
        assertThat(suggestLevel(played(0.0, 0.0, 0.0, level = ComputerLevel.LEVEL_1))).isEqualTo(ComputerLevel.LEVEL_1)
    }
}
