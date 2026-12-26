package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.analysis.Quality
import com.chessforge.game.ComputerLevel
import com.google.common.truth.Truth.assertThat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.random.Random
import org.junit.Test

class LookBackTest {

    private val zone = ZoneId.of("Asia/Kolkata")
    private fun at(day: Int, hour: Int = 12, month: Int = 3) = LocalDateTime.of(2026, month, day, hour, 0).atZone(zone).toInstant().toEpochMilli()
    private fun week(millis: Long) = Stretch.of(Span.WEEK, millis, zone)

    private fun diary(
        games: List<Played> = emptyList(),
        verdicts: List<Verdict> = emptyList(),
        decisions: List<GameDecisions> = emptyList(),
        tries: List<Try> = emptyList(),
        attempts: List<Attempt> = emptyList(),
        lessons: Map<String, Studied> = emptyMap(),
    ) = Diary(games, verdicts, decisions, tries, attempts, lessons)

    private fun tried(task: String, millis: Long, outcome: Outcome = Outcome.ALONE, topic: String = Topic.PUZZLES) = Try(task, topic, millis, outcome, 20_000)

    @Test
    fun `weeks and months are those of the calendar where the player lives`() {
        // 4 March 2026 is a Wednesday.
        val week = week(at(4))
        assertThat(week.from).isEqualTo(LocalDate.of(2026, 3, 2))
        assertThat(at(2, hour = 0) in week).isTrue()
        assertThat(at(1, hour = 23) in week).isFalse()
        assertThat(at(1, hour = 23) in week.before).isTrue()
        assertThat(week.before.next).isEqualTo(week)
        assertThat(Stretch.of(Span.WEEK, at(4), zone, DayOfWeek.SUNDAY).from).isEqualTo(LocalDate.of(2026, 3, 1))

        val month = Stretch.of(Span.MONTH, at(31, hour = 23), zone)
        assertThat(month.from).isEqualTo(LocalDate.of(2026, 3, 1))
        assertThat(month.before.from).isEqualTo(LocalDate.of(2026, 2, 1))
        assertThat(at(1, month = 4, hour = 0) in month).isFalse()
    }

    @Test
    fun `a week holds what happened in it, and nothing else`() {
        val level = ComputerLevel.LEVEL_3
        val diary = diary(
            games = listOf(Played(level, 1.0, atMillis = at(2)), Played(level, 0.5, atMillis = at(3)), Played(level, 1.0, atMillis = at(9))),
            verdicts = listOf(
                Verdict("a", at(2), Quality.BEST, null, isHelped = false, 10, 0.0),
                Verdict("a", at(2), Quality.BEST, null, isHelped = true, 3, 0.0),
                Verdict("a", at(2), Quality.INACCURACY, Cause.LEFT_LOOSE, isHelped = false, 2, 0.1),
                Verdict("a", at(2), Quality.MISTAKE, Cause.MISSED_TACTIC, isHelped = false, 3, 0.4),
                Verdict("b", at(3), Quality.BLUNDER, Cause.LEFT_LOOSE, isHelped = false, 1, 0.6),
                Verdict("c", at(9), Quality.BLUNDER, Cause.LEFT_LOOSE, isHelped = false, 5, 3.0),
            ),
            tries = listOf(
                tried("p1", at(2, hour = 13)), tried("p2", at(2, hour = 13), Outcome.SHOWN),
                // A guess about the other side is nothing the player had to do.
                tried("p1", at(2, hour = 13), topic = Topic.PREDICTION),
                tried("fork:1", at(5), topic = "fork"), tried("fork:2", at(5), topic = "fork"), tried("pin:1", at(5), topic = "pin"),
            ),
            attempts = listOf(Attempt("a", 7, at(5), Outcome.WITH_HELP)),
            lessons = mapOf("fork" to Studied(0, Progress(1, 0), learnedAtMillis = at(1)), "pin" to Studied(0, Progress(1, 0), learnedAtMillis = at(5)), "skewer" to Studied(3, null)),
        )
        val week = diary.lookBack(week(at(4)))
        assertThat(week.days).isEqualTo(3)
        assertThat(listOf(week.games, week.won, week.drawn)).containsExactly(2, 1, 1).inOrder()
        assertThat(week.decisions).isEqualTo(Count(16, 10))
        assertThat(week.helped).isEqualTo(3)
        assertThat(week.mistakes).containsExactly(Cause.LEFT_LOOSE to 1, Cause.MISSED_TACTIC to 3).inOrder()
        assertThat(week.tasks).isEqualTo(Count(6, 4))
        assertThat(week.taskMillis).isEqualTo(100_000)
        assertThat(week.learned).containsExactly("pin")
        // The fork had been learned on another day, the pin that same day.
        assertThat(week.revised).isEqualTo(1)
        assertThat(diary.lookBack(week(at(20))).isEmpty).isTrue()
        assertThat(diary.beginMillis).isEqualTo(at(1))
        assertThat(diary().beginMillis).isNull()
    }

    @Test
    fun `what is kept counts from the first question after a week`() {
        val lessons = mapOf("fork" to Studied(0, Progress(1, 0), learnedAtMillis = at(1)))
        val diary = diary(
            tries = listOf(
                tried("1", at(1), topic = "fork"), tried("2", at(1, 13), topic = "fork"),
                // The next day proves nothing yet.
                tried("3", at(2), topic = "fork"),
                tried("4", at(9), topic = "fork"), tried("5", at(9, 13), Outcome.SHOWN, "fork"),
                tried("6", at(9)), tried("6", at(20)),
            ),
            attempts = listOf(Attempt("a", 7, at(1), Outcome.ALONE), Attempt("a", 7, at(8), Outcome.ALONE)),
            lessons = lessons,
        )
        assertThat(diary.kept()).isEqualTo(Count(3, 2))
    }

    @Test
    fun `strength is told for the months with games, once there are enough`() {
        val random = Random(4)
        val norm = Baseline.norm(Measure.OVERALL)
        fun game(day: Int, month: Int, rating: Double) = GameDecisions("$month-$day", at(day, month = month), 25, (1..25).count { random.nextDouble() < norm.rate(rating) })
        val decisions = listOf(game(3, 1, 900.0)) + (1..28).map { game(it, 2, 900.0) } + (1..28).flatMap { day -> List(2) { game(day, 5, 1900.0) } }
        val diary = diary(decisions = decisions)
        fun strength(month: Int) = diary.strength(Stretch.of(Span.MONTH, at(1, month = month), zone))
        assertThat(strength(1)).isNull()
        val before = strength(2)!!
        assertThat(strength(3)).isNull()
        val after = strength(5)!!
        assertThat(before.rating).isWithin(250.0).of(900.0)
        assertThat(after.rating).isWithin(300.0).of(1900.0)
    }

    @Test
    fun `strength at puzzles needs ten new ones in that month`() {
        val march = (1..12).map { tried("m$it", at(it), if (it % 2 == 0) Outcome.ALONE else Outcome.SHOWN) }
        val april = (1..12).map { tried("m$it", at(it, month = 4)) } + tried("new", at(20, month = 4))
        val diary = diary(tries = march + april)
        fun puzzles(month: Int) = diary.puzzles(Stretch.of(Span.MONTH, at(1, month = month), zone)) { 1000 }
        assertThat(puzzles(3)).isIn(700..1300)
        // The same ones again are no longer unknown.
        assertThat(diary(tries = march + april.dropLast(4)).puzzles(Stretch.of(Span.MONTH, at(1, month = 4), zone)) { if (it.startsWith("m")) null else 1000 }).isNull()
        assertThat(puzzles(5)).isNull()
    }

    @Test
    fun `a change is only one when chance does not explain it`() {
        assertThat(change(Count(100, 50), Count(100, 55))).isEqualTo(0)
        assertThat(change(Count(100, 50), Count(100, 80))).isEqualTo(1)
        assertThat(change(Count(100, 50), Count(100, 20))).isEqualTo(-1)
        assertThat(change(Count(5, 0), Count(100, 90))).isEqualTo(0)
        assertThat(change(Count(20, 20), Count(20, 20))).isEqualTo(0)
    }

    @Test
    fun `depth is the longest solution that is mostly found`() {
        fun solved(length: Int, alone: Int, all: Int) = (1..all).map { tried("$length-$it", it.toLong(), if (it <= alone) Outcome.ALONE else Outcome.SHOWN) }
        val length = { task: String -> task.substringBefore('-').toIntOrNull() }
        assertThat(depth(solved(1, 9, 10) + solved(2, 6, 10) + solved(3, 5, 10) + solved(4, 4, 4), length)).isEqualTo(2 to Count(10, 6))
        assertThat(depth(emptyList(), length)).isNull()
        assertThat(depth(listOf(tried("lesson", 1)), length)).isNull()
    }
}
