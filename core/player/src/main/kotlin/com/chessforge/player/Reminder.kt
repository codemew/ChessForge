package com.chessforge.player

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** How often the player wants to be reminded of playing. */
enum class ReminderMode(
    /** How many days to wait before each reminder, one that has been ignored after the other. After the last there is silence. */
    internal val waits: List<Int>,
) {
    OFF(emptyList()),
    NOW_AND_THEN(listOf(2, 4, 7, 14)),
    DAILY(listOf(1, 1, 1, 3, 3, 7, 14)),
}

/** When on a day. [time] is null where it follows from when the player usually plays. */
enum class ReminderTime(val time: LocalTime?) {
    USUAL(null),
    MORNING(LocalTime.of(9, 0)),
    NOON(LocalTime.of(12, 30)),
    AFTERNOON(LocalTime.of(17, 0)),
    EVENING(LocalTime.of(19, 30)),
}

/**
 * When to remind the player next, or null for never. There is no reminder on a day on which the app has been open, never two on one
 * day, and the longer nobody comes, the fewer there are, until they stop altogether. Opening the app begins it all anew.
 *
 * @param seen when the app was last open.
 * @param last the latest reminder since then, and [ignored] how many there have been.
 */
fun nextReminder(mode: ReminderMode, time: LocalTime, seen: LocalDateTime, last: LocalDateTime?, ignored: Int, now: LocalDateTime): LocalDateTime? {
    val wait = mode.waits.getOrNull(ignored) ?: return null
    val planned = (last ?: seen).toLocalDate().plusDays(wait.toLong()).atTime(time)
    if (planned >= now) return planned
    // The phone was off, or something has kept it waiting. Tonight is no time for what was meant for this morning.
    return now.toLocalDate().atTime(time).let { if (it >= now) it else it.plusDays(1) }
}

/** Whether nothing comes after the reminder with this number, so that it can say so. */
fun isLastReminder(mode: ReminderMode, ignored: Int): Boolean = ignored >= mode.waits.lastIndex

/** Whether a reminder [planned] for some time may still come [now]. Android lets it wait for as long as the phone sleeps. */
fun isStillTimely(planned: LocalDateTime, now: LocalDateTime): Boolean = now >= planned.minusMinutes(1) && now < planned.plusHours(2)

/**
 * A quarter of an hour before the time of day at which somebody usually plays, and neither early nor late in any case.
 *
 * @param played when they have played, in any order.
 */
fun usualTime(played: List<LocalDateTime>): LocalTime {
    // Several games in a row are one occasion.
    val occasions = played.sortedDescending().distinctBy { it.toLocalDate() }.take(OCCASIONS)
    if (occasions.size < ENOUGH) return OTHERWISE
    // Around the clock, where 23:00 and 1:00 are close together.
    val angles = occasions.map { it.toLocalTime().toSecondOfDay() * 2 * PI / DAY }
    val (x, y) = angles.sumOf(::cos) / angles.size to angles.sumOf(::sin) / angles.size
    if (hypot(x, y) < HABIT) return OTHERWISE
    val second = (atan2(y, x) / (2 * PI) * DAY).roundToInt().mod(DAY)
    val minutes = (second / 60 - 15).mod(DAY / 60) / 5 * 5
    val time = LocalTime.of(minutes / 60, minutes % 60)
    // Whoever plays at midnight is reminded in the evening, and not in the morning.
    return if (time < EARLIEST && time > LocalTime.of(4, 0)) EARLIEST else if (time > LATEST || time < EARLIEST) LATEST else time
}

/** On how many days in a row up to [last] somebody has played. */
fun daysInARow(days: Set<LocalDate>, last: LocalDate): Int = generateSequence(last) { it.minusDays(1) }.takeWhile { it in days }.count()

private const val DAY = 24 * 60 * 60
private const val OCCASIONS = 20
private const val ENOUGH = 4

/** From 0 for any time of the day to 1 for always the same. */
private const val HABIT = 0.4
private val OTHERWISE: LocalTime = LocalTime.of(18, 0)
private val EARLIEST: LocalTime = LocalTime.of(8, 0)
private val LATEST: LocalTime = LocalTime.of(20, 30)
