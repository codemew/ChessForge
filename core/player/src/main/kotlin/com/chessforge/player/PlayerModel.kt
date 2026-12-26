package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.analysis.Quality
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

/** One of the player's own moves in a reviewed game, as it was first made. */
data class JudgedMove(
    val gameId: String,
    val ply: Int,
    val quality: Quality,
    val cause: Cause?,
    /** Chance to win given away, from 0 to 1. */
    val cost: Double,
    /** The furthest step of help seen before the move; 0 when it was found alone. */
    val help: Int,
)

/** What was counted in one game. Moves made after a hint are not in it: they say more about the hint. */
data class GameCounts(val gameId: String, val counts: Map<Measure, Count>)

enum class Trend { BETTER, WORSE }

data class Skill(
    val measure: Measure,
    val count: Count,
    val games: Int,
    /** Null until there have been enough occasions. */
    val estimate: Estimate?,
    /** How often it goes wrong for people of the player's overall strength; null while that is not known. */
    val usual: Double?,
    val trend: Trend?,
)

/** Something the player does clearly more, or clearly less, than people of the same strength. */
data class Habit(val measure: Measure, val count: Count, val games: Int, val usual: Double, val trend: Trend?) {
    val isMore: Boolean get() = count.share > usual
}

/** What somebody's play is like, where it stands out from others of the same strength. It is a matter of taste and not of right and wrong. */
enum class Character {
    /** Takes the forcing move of two that are equally good. */
    FIGHTER,

    /** Trades whatever can be traded. */
    TRADER,

    /** Leaves the pieces on the board. */
    KEEPER,

    /** Prefers the quiet move, or a step back. */
    GUARDIAN,

    /** Is off before the others are ready. */
    SPRINTER,

    /** Brings everything out first. */
    PATIENT,
}

/** A kind of mistake that keeps coming back. */
data class Weakness(
    val cause: Cause,
    val times: Int,
    val games: Int,
    /** Its part in everything the player's mistakes have cost, from 0 to 1. */
    val shareOfCost: Double,
    val trend: Trend?,
)

/**
 * The Chess Twin: what the player's own games say about them. Everything here is counted, compared with what is
 * usual for people of that strength, and left out when it could as well be chance.
 *
 * It holds no state of its own. The same games always give the same model.
 *
 * @param games oldest first. Only the last [WINDOW] count, since people change.
 * @param moves from the same games.
 */
class PlayerModel internal constructor(games: List<GameCounts>, moves: List<JudgedMove>, private val norm: (Measure) -> Norm) {

    constructor(games: List<GameCounts>, moves: List<JudgedMove>) : this(games, moves, Baseline::norm)

    private val window = games.takeLast(WINDOW)
    private val earlier = window.dropLast(RECENT)
    private val recent = window.takeLast(RECENT)
    private val shown = window.mapTo(mutableSetOf()) { it.gameId }
    private val own = moves.filter { it.help == 0 && it.gameId in shown }

    val games: Int = window.size
    val helpedMoves: Int = moves.count { it.help > 0 && it.gameId in shown }

    /** Own decisions counted so far, and how many more it takes before anything is said. */
    val decisions: Int = own.size
    val decisionsNeeded: Int = (MIN_DECISIONS - own.size).coerceAtLeast(0)
    val isMeaningful: Boolean get() = decisionsNeeded == 0

    /** The least the player is likely to be worth, or null while that is anybody's guess. */
    val strength: Int? get() = overall.estimate?.takeIf { isMeaningful && it.isTelling }?.shown?.first

    /** Share of moves that were the best or nearly so. */
    val soundShare: Double = if (own.isEmpty()) 0.0 else own.count { it.quality <= Quality.GOOD }.toDouble() / own.size

    val overall: Skill = skill(Measure.OVERALL)

    /** How strong the player is, or null while the games do not say it clearly enough to act on. */
    val level: Level? get() = overall.estimate?.takeIf { it.isTelling }?.let { Level.of(it.rating) }

    val skills: List<Skill> = Measure.skills.map(::skill)

    /** How it stands with anything that is counted. */
    fun skillOf(measure: Measure): Skill = skills.firstOrNull { it.measure == measure } ?: skill(measure)

    /** The skills that go clearly better or worse than the player's overall strength would suggest. */
    val strongest: Skill? = skills.filter { surprise(it.measure, it.count) <= -OUTSTANDING }.minByOrNull { surprise(it.measure, it.count) }
    val weakest: Skill? = skills.filter { surprise(it.measure, it.count) >= OUTSTANDING }.maxByOrNull { surprise(it.measure, it.count) }

    /** Most unusual first. */
    val habits: List<Habit> = Measure.habits.mapNotNull(::habit).sortedByDescending { abs(surprise(it.measure, it.count)) }

    /** What the player leans to most, with the habit that shows it; null if nothing stands out. */
    val character: Pair<Character, Habit>? = habits.firstNotNullOfOrNull { habit -> characterOf(habit)?.let { it to habit } }

    /** What kinds of positions the player gets more or less often than others. */
    val tastes: List<Habit> = Measure.tastes.mapNotNull(::habit)

    /** The kinds of positions in which the player does clearly better, or worse, than in others. */
    val homeGround: Skill? = Measure.terrains.map(::skill).filter { surprise(it.measure, it.count) <= -OUTSTANDING }.minByOrNull { surprise(it.measure, it.count) }
    val thinIce: Skill? = Measure.terrains.map(::skill).filter { surprise(it.measure, it.count) >= OUTSTANDING }.maxByOrNull { surprise(it.measure, it.count) }

    /** Bad habits that stood out in the games before the latest ones, and no longer do. */
    val corrected: List<Measure> = Measure.habits.filter { it.isBad }.filter { measure ->
        val before = count(earlier, measure)
        val usual = usual(measure) ?: return@filter false
        before.share > usual && odds(before.share) / odds(usual) >= NOTABLE && surprise(measure, before) >= CERTAIN && trend(measure) == Trend.BETTER
    }

    /** Costliest first. */
    val weaknesses: List<Weakness> = weaknesses()

    /** The one thing to work on now. */
    val focus: Cause? get() = weaknesses.firstOrNull { it.trend != Trend.BETTER }?.cause ?: weaknesses.firstOrNull()?.cause

    /** What was counted in the games that are looked at. */
    fun count(measure: Measure): Count = count(window, measure)

    private fun count(games: List<GameCounts>, measure: Measure) = games.mapNotNull { it.counts[measure] }.fold(Count.NONE, Count::plus)
    private fun gamesWith(measure: Measure) = window.count { (it.counts[measure]?.hits ?: 0) > 0 }

    private fun skill(measure: Measure): Skill {
        val count = count(window, measure)
        val estimate = if (count.occasions >= MIN_OCCASIONS && isMeaningful) Estimate.of(count, norm(measure)) else null
        return Skill(measure, count, gamesWith(measure), estimate, if (measure == Measure.OVERALL) null else usual(measure), trend(measure))
    }

    private fun habit(measure: Measure): Habit? {
        val count = count(window, measure)
        val habit = Habit(measure, count, gamesWith(measure), usual(measure) ?: return null, trend(measure))
        val differsMuch = odds(count.share) / odds(habit.usual) !in 1 / NOTABLE..NOTABLE
        return habit.takeIf { differsMuch && abs(surprise(measure, count)) >= CERTAIN }
    }

    /**
     * How much more or less than others of the same strength the player does something: 0 for just as much, above 0 for
     * more. With few occasions it stays close to 0.
     */
    fun leaning(measure: Measure): Double {
        val count = count(window, measure)
        val usual = usual(measure) ?: return 0.0
        if (count.occasions == 0) return 0.0
        val weight = count.occasions / (count.occasions + if (measure.isOncePerGame) 8.0 else 25.0)
        return (ln(odds(count.share) / odds(usual)) * weight).coerceIn(-1.5, 1.5)
    }

    private fun characterOf(habit: Habit): Character? = when (habit.measure) {
        Measure.SHARP_CHOICE -> if (habit.isMore) Character.FIGHTER else Character.GUARDIAN
        Measure.RETREAT -> if (habit.isMore) Character.GUARDIAN else null
        Measure.TRADES -> if (habit.isMore) Character.TRADER else Character.KEEPER
        Measure.EARLY_ATTACK, Measure.EARLY_QUEEN -> if (habit.isMore) Character.SPRINTER else Character.PATIENT
        else -> null
    }

    private fun usual(measure: Measure): Double? = overall.estimate?.let { norm(measure).rate(it.rating) }

    /**
     * How far a count lies from what is usual for the player's overall strength, in standard deviations: negative
     * when it happens less often. 0 when there are too few occasions to say.
     */
    private fun surprise(measure: Measure, count: Count): Double {
        val strength = overall.estimate ?: return 0.0
        if (count.occasions < if (measure.isOncePerGame) MIN_GAMES else MIN_OCCASIONS) return 0.0
        val curve = norm(measure)
        val usual = curve.rate(strength.rating)
        val byChance = usual * (1 - usual) * curve.clumping / count.occasions
        val byStrength = (usual * (1 - usual) * curve.slope * strength.deviation / 400).pow(2)
        return (count.share - usual) / sqrt(byChance + byStrength)
    }

    private fun trend(measure: Measure): Trend? {
        val least = if (measure.isOncePerGame) MIN_RECENT_GAMES else MIN_OCCASIONS
        return trend(count(earlier, measure), count(recent, measure), least, norm(measure).clumping)
    }

    private fun trend(before: Count, now: Count, least: Int, clumping: Double): Trend? {
        if (before.occasions < least || now.occasions < least) return null
        val pooled = (before + now).share
        val deviation = sqrt(pooled * (1 - pooled) * clumping * (1.0 / before.occasions + 1.0 / now.occasions))
        if (deviation == 0.0) return null
        val change = (now.share - before.share) / deviation
        return when {
            change <= -LIKELY -> Trend.BETTER
            change >= LIKELY -> Trend.WORSE
            else -> null
        }
    }

    private fun weaknesses(): List<Weakness> {
        if (!isMeaningful) return emptyList()
        val total = own.sumOf { it.cost }
        val recentIds = recent.mapTo(mutableSetOf()) { it.gameId }
        val (now, before) = own.partition { it.gameId in recentIds }
        return own.filter { it.cause != null }.groupBy { it.cause!! }
            .map { (cause, all) ->
                val trend = trend(
                    Count(before.size, before.count { it.cause == cause }),
                    Count(now.size, now.count { it.cause == cause }),
                    MIN_DECISIONS,
                    norm(Measure.OVERALL).clumping,
                )
                Weakness(cause, all.size, all.distinctBy { it.gameId }.size, all.sumOf { it.cost } / total, trend)
            }
            .filter { it.games >= MIN_GAMES_FOR_WEAKNESS }
            .sortedWith(compareByDescending<Weakness> { it.shareOfCost }.thenBy { it.cause })
    }

    companion object {
        /** Games that count. */
        const val WINDOW = 40

        /** The latest games, compared with the ones before them to see a change. */
        const val RECENT = 10

        /** Below these nothing is said at all. */
        const val MIN_DECISIONS = 30
        const val MIN_OCCASIONS = 20
        const val MIN_GAMES = 10
        private const val MIN_RECENT_GAMES = 8

        /** Once is an accident, twice may be one too. */
        const val MIN_GAMES_FOR_WEAKNESS = 3

        /** Standard deviations before something is said. Many things are looked at, so chance has many tries. */
        private const val CERTAIN = 3.0
        private const val OUTSTANDING = 2.5
        private const val LIKELY = 2.5

        /** A certain but tiny difference is not worth mentioning. */
        private const val NOTABLE = 1.5

        private fun odds(share: Double) = share.coerceIn(0.005, 0.995).let { it / (1 - it) }
    }
}
