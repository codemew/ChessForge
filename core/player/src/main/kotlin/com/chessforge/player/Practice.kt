package com.chessforge.player

import com.chessforge.analysis.Cause
import java.time.Instant
import java.time.ZoneId
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

/** How an exercise went. */
enum class Outcome {
    /** A good move at the first try, without help. */
    ALONE,

    /** Found in the end, after a hint or another try. */
    WITH_HELP,

    /** The answer had to be shown. */
    SHOWN,
}

/** What the player has shown they can do with one exercise. */
enum class Mastery {
    NEW, LEARNING,

    /** Still solved alone after a week. */
    RELIABLE,

    /** Still solved alone after a month. */
    MASTERED,
}

/**
 * Where an exercise stands. It comes back after a day, three days, a week, a month and then every three
 * months: long enough to be nearly forgotten, which is when remembering teaches most.
 *
 * @property stage how many times in a row it was solved alone at its due time.
 */
data class Progress(val stage: Int, val dueAtMillis: Long) {

    val mastery: Mastery
        get() = when {
            stage >= 5 -> Mastery.MASTERED
            stage == 4 -> Mastery.RELIABLE
            else -> Mastery.LEARNING
        }

    companion object {
        private val WAITS = listOf(1, 3, 7, 30, 90).map { it.days }
        private val AGAIN = 10.minutes

        /** @param before null the first time. */
        fun after(before: Progress?, outcome: Outcome, nowMillis: Long): Progress {
            val stage = before?.stage ?: 0
            // Solving it again early, with the answer still fresh, proves nothing new.
            val isEarly = before != null && nowMillis < before.dueAtMillis
            return when (outcome) {
                Outcome.ALONE ->
                    if (isEarly) before else Progress(stage + 1, nowMillis + WAITS[stage.coerceAtMost(WAITS.lastIndex)].inWholeMilliseconds)
                Outcome.WITH_HELP -> Progress((stage - 1).coerceAtLeast(0), nowMillis + WAITS.first().inWholeMilliseconds)
                Outcome.SHOWN -> Progress(0, nowMillis + AGAIN.inWholeMilliseconds)
            }
        }
    }
}

/** One of the player's own mistakes, to be done better, or another decision that mattered. */
data class Exercise(
    val gameId: String,
    /** The mistake was move number [ply] of the game. */
    val ply: Int,
    /** Null for a good move. */
    val cause: Cause?,
    val cost: Double,
    /** The same position from two games is one exercise. */
    val position: String,
    val playedAtMillis: Long,
    /** Null until it has been tried. */
    val progress: Progress?,
    /** In how many games this position went wrong. */
    val times: Int = 1,
) {
    val mastery: Mastery get() = progress?.mastery ?: Mastery.NEW
}

/**
 * The exercises for now: those due first, then new ones. Among the new ones the [focus] leads, then positions that
 * went wrong in several games, then the costliest mistakes.
 *
 * @param attempts all so far; new exercises already begun since [dayStartMillis] use up today's share.
 */
fun queue(exercises: List<Exercise>, attempts: List<Attempt>, focus: Cause?, nowMillis: Long, dayStartMillis: Long): List<Exercise> {
    val distinct = exercises.groupBy { it.position }.values.map { same ->
        (same.firstOrNull { it.progress != null } ?: same.maxBy { it.playedAtMillis }).copy(times = same.distinctBy { it.gameId }.size)
    }
    val (fresh, begun) = distinct.partition { it.progress == null }
    val due = begun.filter { it.progress!!.dueAtMillis <= nowMillis }.sortedBy { it.progress!!.dueAtMillis }
    val begunToday = attempts.groupBy { it.gameId to it.ply }.values.count { all -> all.minOf { it.atMillis } >= dayStartMillis }
    val order = compareByDescending<Exercise> { it.cause == focus }.thenByDescending { it.times }.thenByDescending { it.cost }
    return due + fresh.sortedWith(order).take((NEW_PER_DAY - begunToday).coerceAtLeast(0))
}

/** More new material than this and the reviews pile up. */
const val NEW_PER_DAY = 5

/** Midnight in the player's own time zone. */
fun startOfDay(nowMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Long =
    Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate().atStartOfDay(zone).toInstant().toEpochMilli()

/** One time an exercise was done. */
data class Attempt(val gameId: String, val ply: Int, val atMillis: Long, val outcome: Outcome)

/** How much of what was solved once is still there after a week or more. */
fun retention(attempts: List<Attempt>): Count {
    val later = attempts.groupBy { it.gameId to it.ply }.values.flatMap { same ->
        same.sortedBy { it.atMillis }.zipWithNext()
            .filter { (before, next) -> before.outcome != Outcome.SHOWN && next.atMillis - before.atMillis >= 6.days.inWholeMilliseconds }
            .map { (_, next) -> next.outcome == Outcome.ALONE }
    }
    return Count(later.size, later.count { it })
}
