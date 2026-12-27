package com.chessforge.player

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Test

class ReminderTest {

    private val six = LocalTime.of(18, 0)
    private val monday = LocalDate.of(2026, 3, 2)

    /** All reminders somebody gets who was last there on Monday and never comes back, as days since then. */
    private fun ignored(mode: ReminderMode, seen: LocalDateTime = monday.atTime(20, 0)): List<Int> {
        var last: LocalDateTime? = null
        var now = seen
        return generateSequence(0) { it + 1 }.map { count ->
            nextReminder(mode, six, seen, last, count, now)?.also {
                last = it
                now = it.plusMinutes(5)
            }
        }.takeWhile { it != null }.map { (it!!.toLocalDate().toEpochDay() - monday.toEpochDay()).toInt() }.toList()
    }

    @Test
    fun `whoever does not come is reminded less and less, and then left in peace`() {
        assertThat(ignored(ReminderMode.DAILY)).containsExactly(1, 2, 3, 6, 9, 16, 30).inOrder()
        assertThat(ignored(ReminderMode.NOW_AND_THEN)).containsExactly(2, 6, 13, 27).inOrder()
        assertThat(ignored(ReminderMode.OFF)).isEmpty()
        assertThat(isLastReminder(ReminderMode.DAILY, 5)).isFalse()
        assertThat(isLastReminder(ReminderMode.DAILY, 6)).isTrue()
    }

    @Test
    fun `there is no reminder on a day on which the player was there`() {
        for (mode in ReminderMode.entries - ReminderMode.OFF) for (hour in 0..23) {
            val seen = monday.atTime(hour, 10)
            val next = nextReminder(mode, six, seen, null, 0, seen)!!
            assertWithMessage("$mode, seen at $hour").that(next.toLocalDate()).isGreaterThan(monday)
            assertThat(next.toLocalTime()).isEqualTo(six)
        }
    }

    @Test
    fun `there are never two on one day, whatever the phone does`() {
        for (mode in ReminderMode.entries - ReminderMode.OFF) for (delay in listOf(0L, 90L, 60 * 7L, 60 * 30L, 60 * 100L)) {
            var last: LocalDateTime? = null
            var now = monday.atTime(20, 0)
            val days = mutableListOf<LocalDate>()
            for (count in 0..10) {
                val planned = nextReminder(mode, six, monday.atTime(20, 0), last, count, now) ?: break
                now = maxOf(planned, now).plusMinutes(delay)
                val shown = nextReminder(mode, six, monday.atTime(20, 0), last, count, now)!!.let { if (isStillTimely(planned, now)) now else it }
                now = shown
                last = shown
                days += shown.toLocalDate()
            }
            assertWithMessage("$mode, $delay minutes late").that(days).containsNoDuplicates()
        }
    }

    @Test
    fun `what comes hours too late waits for the next day`() {
        val planned = monday.atTime(9, 0)
        assertThat(isStillTimely(planned, planned.plusMinutes(70))).isTrue()
        assertThat(isStillTimely(planned, planned.plusHours(3))).isFalse()
        val next = nextReminder(ReminderMode.DAILY, LocalTime.of(9, 0), monday.minusDays(1).atTime(12, 0), null, 0, monday.atTime(23, 0))
        assertThat(next).isEqualTo(monday.plusDays(1).atTime(9, 0))
    }

    @Test
    fun `the usual time follows from when somebody plays`() {
        fun playing(vararg times: String) = usualTime(times.mapIndexed { index, time -> monday.minusDays(index.toLong()).atTime(LocalTime.parse(time)) })
        assertThat(playing("17:10", "17:00", "16:50", "17:00")).isEqualTo(LocalTime.of(16, 45))
        // Too few days, or no habit at all.
        assertThat(playing("12:00", "12:00", "12:00")).isEqualTo(six)
        assertThat(playing("03:00", "09:00", "15:00", "21:00")).isEqualTo(six)
        // Nobody is woken, and nobody is reminded at midnight.
        assertThat(playing("06:00", "06:10", "05:50", "06:00")).isEqualTo(LocalTime.of(8, 0))
        assertThat(playing("23:30", "00:30", "23:50", "00:10")).isEqualTo(LocalTime.of(20, 30))
        // Ten games on one evening are one occasion.
        assertThat(usualTime(List(10) { monday.atTime(12, it) })).isEqualTo(six)
    }

    @Test
    fun `days in a row end where one is missing`() {
        val days = setOf(monday, monday.minusDays(1), monday.minusDays(2), monday.minusDays(4))
        assertThat(daysInARow(days, monday)).isEqualTo(3)
        assertThat(daysInARow(days, monday.plusDays(1))).isEqualTo(0)
        assertThat(daysInARow(emptySet(), monday)).isEqualTo(0)
    }
}
