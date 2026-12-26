package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.analysis.Quality
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

/** The player's own moves of one game that were judged alike. */
data class Verdict(
    val gameId: String,
    val playedAtMillis: Long,
    val quality: Quality,
    val cause: Cause?,
    /** Made after a hint. */
    val isHelped: Boolean,
    val times: Int,
    /** Chance to win given away by all of them together. */
    val cost: Double,
)

/** How often a decision went wrong in one game, as [Measure.OVERALL] counts it. */
data class GameDecisions(val gameId: String, val playedAtMillis: Long, val occasions: Int, val hits: Int)

enum class Span { WEEK, MONTH }

/** One week or month of the calendar, in the player's own time zone. */
data class Stretch(val span: Span, val from: LocalDate, val zone: ZoneId) {
    val until: LocalDate get() = if (span == Span.WEEK) from.plusWeeks(1) else from.plusMonths(1)
    val fromMillis: Long = from.atStartOfDay(zone).toInstant().toEpochMilli()
    val untilMillis: Long = until.atStartOfDay(zone).toInstant().toEpochMilli()

    val before: Stretch get() = copy(from = if (span == Span.WEEK) from.minusWeeks(1) else from.minusMonths(1))
    val next: Stretch get() = copy(from = until)

    operator fun contains(millis: Long) = millis in fromMillis until untilMillis

    companion object {
        /** @param firstDay with which weeks begin where the player lives. */
        fun of(span: Span, millis: Long, zone: ZoneId = ZoneId.systemDefault(), firstDay: DayOfWeek = DayOfWeek.MONDAY): Stretch {
            val day = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
            return Stretch(span, if (span == Span.WEEK) day.with(TemporalAdjusters.previousOrSame(firstDay)) else day.withDayOfMonth(1), zone)
        }
    }
}

/** What happened in one [Stretch]. Everything in it is counted, and nothing is weighed or awarded. */
data class LookBack(
    val stretch: Stretch,
    /** Days on which something was played or trained. */
    val days: Int,
    val games: Int,
    val won: Int,
    val drawn: Int,
    /** Own moves without help in games that have been reviewed, and how many of them were sound. */
    val decisions: Count,
    /** Moves that were made after a hint. */
    val helped: Int,
    /** What went wrong, and how often. The costliest first. */
    val mistakes: List<Pair<Cause, Int>>,
    /** Tasks of every kind, and how many were done alone. */
    val tasks: Count,
    /** Time spent on tasks. Only counts while one is open. */
    val taskMillis: Long,
    /** Ids of lessons finished for the first time. */
    val learned: List<String>,
    val revised: Int,
) {
    val isEmpty: Boolean get() = days == 0

    /** Whether moves in games were sounder than in [before]; see [change]. */
    fun soundSince(before: LookBack): Int = change(before.decisions, decisions, Baseline.norm(Measure.OVERALL).clumping)

    /** Whether more tasks were done alone than in [before]. */
    fun tasksSince(before: LookBack): Int = change(before.tasks, tasks)
}

/** Everything the player has done, as far as the app has seen it. */
class Diary(
    val games: List<Played>,
    val verdicts: List<Verdict>,
    val decisions: List<GameDecisions>,
    val tries: List<Try>,
    val attempts: List<Attempt>,
    val lessons: Map<String, Studied>,
) {
    /** What was asked about something learned before, on a later day than it was learned. */
    private fun isRevision(it: Try, zone: ZoneId): Boolean = lessons[it.topic]?.learnedAtMillis?.let { learned -> learned < startOfDay(it.atMillis, zone) } ?: false

    fun lookBack(stretch: Stretch): LookBack {
        fun day(millis: Long) = Instant.ofEpochMilli(millis).atZone(stretch.zone).toLocalDate()
        val games = games.filter { it.atMillis in stretch }
        val verdicts = verdicts.filter { it.playedAtMillis in stretch }
        val own = verdicts.filterNot { it.isHelped }
        // What the other side will play is guessed beside a task and is not one of its own.
        val tries = tries.filter { it.atMillis in stretch && it.topic != Topic.PREDICTION }
        val attempts = attempts.filter { it.atMillis in stretch }
        val learned = lessons.filterValues { studied -> studied.learnedAtMillis?.let { it in stretch } ?: false }
        return LookBack(
            stretch,
            days = (games.map { it.atMillis } + tries.map { it.atMillis } + attempts.map { it.atMillis } + learned.values.map { it.learnedAtMillis!! }).distinctBy(::day).size,
            games = games.size,
            won = games.count { it.score == 1.0 },
            drawn = games.count { it.score == 0.5 },
            decisions = Count(own.sumOf { it.times }, own.filter { it.quality <= Quality.GOOD }.sumOf { it.times }),
            helped = verdicts.filter { it.isHelped }.sumOf { it.times },
            mistakes = own.filter { it.cause != null && it.quality >= Quality.MISTAKE }.groupBy { it.cause!! }.entries
                .sortedByDescending { (_, all) -> all.sumOf { it.cost } }.map { (cause, all) -> cause to all.sumOf { it.times } },
            tasks = Count(tries.size + attempts.size, tries.count { it.outcome == Outcome.ALONE } + attempts.count { it.outcome == Outcome.ALONE }),
            taskMillis = tries.sumOf { it.millis },
            learned = learned.entries.sortedBy { it.value.learnedAtMillis }.map { it.key },
            revised = tries.filter { isRevision(it, stretch.zone) }.distinctBy { it.topic to day(it.atMillis) }.size,
        )
    }

    /**
     * The same, counted for [planAhead].
     *
     * @param isLesson tells lessons of the academy from other things that are learned.
     */
    fun done(stretch: Stretch, isLesson: (String) -> Boolean): Done {
        val back = lookBack(stretch)
        return Done(
            back.revised,
            exercises = attempts.filter { it.atMillis in stretch }.distinctBy { it.gameId to it.ply }.size,
            lessons = back.learned.count(isLesson),
            puzzles = tries.filter { it.atMillis in stretch && it.topic == Topic.PUZZLES }.distinctBy { it.task }.size,
            games = back.games,
        )
    }

    /** When it all began, or null if nothing has been done yet. */
    val beginMillis: Long? = listOfNotNull(
        games.minOfOrNull { it.atMillis }, verdicts.minOfOrNull { it.playedAtMillis }, tries.minOfOrNull { it.atMillis }, attempts.minOfOrNull { it.atMillis },
        lessons.values.mapNotNull { it.learnedAtMillis }.minOrNull(),
    ).minOrNull()

    /**
     * How strong the player's games were at the end of [stretch], from the same number of games and in the same way as in
     * [PlayerModel]. Null if no game was reviewed in that time, or if there are too few to say.
     */
    fun strength(stretch: Stretch): Estimate? {
        val until = decisions.filter { it.playedAtMillis < stretch.untilMillis }.sortedBy { it.playedAtMillis }.takeLast(PlayerModel.WINDOW)
        if (until.none { it.playedAtMillis in stretch }) return null
        val count = until.fold(Count.NONE) { sum, game -> sum + Count(game.occasions, game.hits) }
        return if (count.occasions < PlayerModel.MIN_DECISIONS) null else Estimate.of(count, Baseline.norm(Measure.OVERALL))
    }

    /** How strong the player was at puzzles at the end of [stretch]. Null if fewer than ten new ones were tried in it. */
    fun puzzles(stretch: Stretch, ratingOf: (String) -> Int?): Int? {
        val until = tries.filter { it.atMillis < stretch.untilMillis }
        if (until.filter { it.atMillis in stretch && ratingOf(it.task) != null }.distinctBy { it.task }.size < MIN_PUZZLES) return null
        return puzzleStrength(until, ratingOf, start = null)
    }

    /** How much of what was learned or solved a week or more before was still there: questions, and how many were answered alone. */
    fun kept(): Count {
        val later = tries.filter { it.topic in lessons }.groupBy { it.topic }.values.flatMap { same ->
            sittings(same).zipWithNext().filter { (before, next) -> next.first().atMillis - before.last().atMillis >= WEEK }.flatMap { (_, next) -> next }
        }
        return retention(attempts) + Count(later.size, later.count { it.outcome == Outcome.ALONE })
    }

    /** Questions that were answered one after the other. */
    private fun sittings(tries: List<Try>): List<List<Try>> = tries.fold(mutableListOf<MutableList<Try>>()) { sittings, next ->
        val current = sittings.lastOrNull()
        if (current != null && next.atMillis - current.last().atMillis < PAUSE) current += next else sittings += mutableListOf(next)
        sittings
    }

    companion object {
        const val MIN_PUZZLES = 10

        /** Six days, since nobody comes back at the same hour. */
        private val WEEK = 6.days.inWholeMilliseconds
        private val PAUSE = 3.hours.inWholeMilliseconds
    }
}

/**
 * Whether a share has really changed, or only looks as if it had: two counts always differ a little.
 *
 * @param clumping see [Norm.clumping]; 1 for things that are independent of one another.
 * @return above 0 when the share has gone up, below 0 when it has gone down, 0 when nobody can tell.
 */
fun change(before: Count, now: Count, clumping: Double = 1.0): Int {
    if (before.occasions < 10 || now.occasions < 10) return 0
    val pooled = (before + now).share
    val deviation = sqrt(pooled * (1 - pooled) * clumping * (1.0 / before.occasions + 1.0 / now.occasions))
    if (deviation == 0.0) return 0
    val change = (now.share - before.share) / deviation
    return if (change >= 2) 1 else if (change <= -2) -1 else 0
}

/**
 * The longest solutions the player finds alone, in own moves, with what that is based on: at least [MIN_DEEP] tasks of
 * that length, of which more than half were solved.
 *
 * @param lengthOf how many own moves the solution of a task has, or null if it has none.
 */
fun depth(tries: List<Try>, lengthOf: (String) -> Int?): Pair<Int, Count>? = tries.groupBy { lengthOf(it.task) }
    .mapNotNull { (length, all) ->
        val first = all.distinctBy { it.task }.takeLast(30)
        if (length == null) null else length to Count(first.size, first.count { it.outcome == Outcome.ALONE })
    }
    .filter { (_, count) -> count.occasions >= MIN_DEEP && count.share > 0.5 }
    .maxByOrNull { it.first }

private const val MIN_DEEP = 5
