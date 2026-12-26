package com.chessforge.player

import com.chessforge.game.ComputerLevel
import com.chessforge.game.Style
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class PlanTest {

    private val challenge = Challenge(ComputerLevel.LEVEL_3, Style.UNIVERSAL, Challenge.Reason.entries.first())
    private fun drill(minutes: Int, waiting: Waiting = Waiting(), today: Today = Today(), weakest: Measure? = null) =
        planToday(minutes, waiting, null, null, challenge, today, weakest).filterIsInstance<Task.Train>().singleOrNull()

    @Test
    fun `a short training joins when there is time for a game as well`() {
        assertThat(drill(10)).isNull()
        assertThat(drill(20)).isEqualTo(Task.Train(Drill.PUZZLES, 5, isDone = false))
        for (minutes in listOf(10, 20, 30, 45, 60)) for (waiting in listOf(Waiting(), Waiting(5, 2), Waiting(30, 9, 3, 1))) {
            val plan = planToday(minutes, waiting, null, null, challenge, Today())
            assertWithMessage("$minutes $waiting").that(plan.sumOf { it.minutes }).isAtMost(minutes)
            if (plan.any { it is Task.Train }) assertThat(plan.any { it is Task.Play }).isTrue()
        }
    }

    @Test
    fun `the training is about what is being forgotten, then about what is weak`() {
        assertThat(drill(30, Waiting(lines = 2, endgames = 1), weakest = Measure.DEFENCE)!!.drill).isEqualTo(Drill.OPENINGS)
        assertThat(drill(30, Waiting(endgames = 1), weakest = Measure.DEFENCE)!!.drill).isEqualTo(Drill.ENDGAMES)
        assertThat(drill(30, weakest = Measure.DEFENCE)!!.drill).isEqualTo(Drill.THINKING)
        assertThat(drill(30, weakest = Measure.TACTICS)!!.drill).isEqualTo(Drill.PUZZLES)
        // What was begun this morning is not changed at noon.
        assertThat(drill(30, Waiting(lines = 2), Today(drills = mapOf(Drill.PUZZLES to 5)))).isEqualTo(Task.Train(Drill.PUZZLES, 5, isDone = true))
        assertThat(drill(30, today = Today(drills = mapOf(Drill.PUZZLES to 2)))!!.isDone).isFalse()
    }

    private fun goals(span: Span = Span.WEEK, minutes: Int = 20, waiting: Waiting = Waiting(), unlearned: Int = 50, kept: Count = Count.NONE, done: Done = Done()) =
        planAhead(span, minutes, waiting, unlearned, kept, done).associateBy { it.kind }

    @Test
    fun `goals fit the time and stay where they are while they are carried out`() {
        val week = goals(waiting = Waiting(exercises = 12, lessons = 3))
        assertThat(week.mapValues { it.value.amount }).containsExactly(
            Goal.Kind.REVISE, 3, Goal.Kind.PRACTISE, 12, Goal.Kind.LEARN, 2, Goal.Kind.SOLVE, 15, Goal.Kind.PLAY, 2,
        )
        val later = goals(waiting = Waiting(exercises = 5, lessons = 1), unlearned = 49, done = Done(2, 7, 1, 20, 1))
        assertThat(later.mapValues { it.value.amount }).isEqualTo(week.mapValues { it.value.amount })
        assertThat(later.getValue(Goal.Kind.SOLVE).isReached).isTrue()
        assertThat(later.getValue(Goal.Kind.PLAY).isReached).isFalse()

        val month = goals(Span.MONTH, waiting = Waiting(exercises = 40, lessons = 12))
        for ((kind, goal) in month) assertWithMessage("$kind").that(goal.amount).isGreaterThan(week.getValue(kind).amount)
        assertThat(goals(minutes = 45).getValue(Goal.Kind.PLAY).amount).isGreaterThan(goals(minutes = 10).getValue(Goal.Kind.PLAY).amount)
    }

    @Test
    fun `whoever forgets gets less that is new, and whoever has learned everything nothing`() {
        val waiting = Waiting(lessons = 3)
        assertThat(goals(Span.MONTH, waiting = waiting, kept = Count(20, 8)).getValue(Goal.Kind.LEARN).amount)
            .isLessThan(goals(Span.MONTH, waiting = waiting, kept = Count(20, 18)).getValue(Goal.Kind.LEARN).amount)
        assertThat(goals(unlearned = 0)).doesNotContainKey(Goal.Kind.LEARN)
        assertThat(goals()).doesNotContainKey(Goal.Kind.REVISE)
    }
}
