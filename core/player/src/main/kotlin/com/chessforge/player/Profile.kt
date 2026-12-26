package com.chessforge.player

import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Course
import com.chessforge.knowledge.Lesson
import kotlin.math.ln
import kotlin.math.pow

/**
 * What playing chess is made of. Somebody can be far in one of these and a beginner in another, so each is judged on its
 * own and only by what belongs to it.
 *
 * @property measures what games say about it. Empty where games say nothing: quiet decisions go wrong as often at 2200 as
 *   at 800, see `docs/PLAYER_MODEL.md`.
 * @property hasTasks whether there are tasks that belong to it.
 */
enum class Ability(val measures: List<Measure>, val hasTasks: Boolean = true) {
    OPENINGS(listOf(Measure.OPENING)),
    TACTICS(listOf(Measure.TACTICS)),
    POSITION(emptyList()),
    CALCULATION(listOf(Measure.FORESIGHT)),
    DEFENCE(listOf(Measure.DEFENCE)),
    ENDGAMES(listOf(Measure.ENDGAME)),
    PAWNS(emptyList()),
    PLANNING(emptyList()),
    PATTERNS(emptyList()),
    VISION(emptyList()),
    TIME(listOf(Measure.QUICK_MISTAKE), hasTasks = false),
    DECISIONS(listOf(Measure.SECOND_MISTAKE, Measure.LETS_WIN_SLIP, Measure.HASTY_CHECK), hasTasks = false),
}

/** Where a proof comes from. */
enum class Source { GAMES, TASKS }

/** How far the player is with one [ability], and what that rests on. */
data class Standing(
    val ability: Ability,
    /** Null until there is enough to go by. */
    val estimate: Estimate?,
    /** What could go wrong in games, and how often it did. */
    val games: Count,
    /** Tasks that were new to the player, and how many were done alone. */
    val tasks: Count,
    /** Where more is needed before anything, or anything higher, is said. */
    val missing: Set<Source>,
) {
    /**
     * What has been shown, rather than what is likely: nine times out of ten the player is at least this strong. Above
     * [Level.INTERMEDIATE] it has to be shown wherever it can be, in games as well as with new tasks.
     */
    val level: Level? = estimate?.let { Level.of(it.low).coerceAtMost(if (missing.isEmpty()) Level.EXPERT else Level.INTERMEDIATE) }

    /** Whether more would be said if it had been shown everywhere. */
    val isHeldBack: Boolean get() = level != null && Level.of(estimate!!.low) > level
}

/** Everything the player has shown, ability by ability. */
class Profile(val standings: List<Standing>, private val curriculum: Curriculum? = null) {
    operator fun get(ability: Ability): Standing = standings[ability.ordinal]

    /** The ability that is clearly behind the others, or null if none is. It is the one to learn next. */
    val behind: Ability? = standings.filter { it.estimate != null }.takeIf { it.size >= 3 }?.let { known ->
        val middle = known.map { it.estimate!!.rating }.sorted()[known.size / 2]
        known.filter { it.estimate!!.high < middle - NOTABLE }.minByOrNull { it.estimate!!.rating }?.ability
    }

    /** The ability a lesson is for. */
    fun abilityOf(lesson: Lesson): Ability? = curriculum?.abilityOf(lesson)

    /** The least the player is likely to be worth at what [lesson] teaches; null while nobody knows. */
    fun strengthFor(lesson: Lesson): Int? = abilityOf(lesson)?.let { get(it).estimate }?.takeIf { it.isTelling }?.low?.toInt()

    private companion object {
        const val NOTABLE = 50
    }
}

/** What one task proves: how hard it is, on the scale of games, and which abilities it takes. */
data class Proof(val rating: Int, val abilities: Set<Ability>)

/** Knows which tasks and lessons belong to which ability. */
class Curriculum(private val academy: Academy) {
    private val home: Map<String, Ability> = academy.courses.flatMap { course -> course.lessons.map { it.id to abilityOf(course, it) } }
        .mapNotNull { (id, ability) -> ability?.let { id to it } }.toMap()

    /** What a lesson teaches, or null for the rules of the game and for stories. */
    fun abilityOf(lesson: Lesson): Ability? = home[lesson.id]

    /** What a try at a task says about the player, or null if it says nothing. */
    fun proofOf(each: Try): Proof? {
        val rating = academy.problems.ratingOf(each.task)?.minus(PUZZLE_SCALE)
        val lesson = home[each.topic]
        if (lesson != null) return Proof(rating ?: academy.find(each.topic)!!.rating.let { (it.first + it.last) / 2 }, setOf(lesson))
        if (rating == null) return null
        val about = academy.problems.themesOf(each.task)
        val length = academy.problems.lengthOf(each.task)
        return Proof(
            rating,
            buildSet {
                if (each.topic == Topic.STILL || each.topic == Topic.BLINDFOLD) add(Ability.VISION)
                if (about.any { it in TACTICS }) add(Ability.TACTICS)
                if (length <= 2 && about.any { it in PATTERNS }) add(Ability.PATTERNS)
                if (length >= 3) add(Ability.CALCULATION)
                if ("defensiveMove" in about) add(Ability.DEFENCE)
                if (about.any { it.endsWith("Endgame") }) add(Ability.ENDGAMES)
            },
        )
    }

    /** Famous games that show how [ability] looks when it is mastered. */
    fun gamesFor(ability: Ability): List<Lesson> = GAMES[ability].orEmpty().mapNotNull(academy::find)

    private fun abilityOf(course: Course, lesson: Lesson): Ability? = SINGLE[lesson.id] ?: BY_COURSE[course.id]

    private companion object {
        /**
         * Ratings for puzzles run higher than ratings for games. By how much differs from person to person; this is a round
         * number and not a measurement.
         */
        const val PUZZLE_SCALE = 200

        val BY_COURSE = mapOf(
            "opening" to Ability.OPENINGS, "repertoire" to Ability.OPENINGS, "traps" to Ability.OPENINGS,
            "tactics" to Ability.TACTICS, "position" to Ability.POSITION, "middlegame" to Ability.PLANNING, "endgame" to Ability.ENDGAMES,
            "advanced" to Ability.POSITION,
        )
        val SINGLE = mapOf(
            "pawn-structure" to Ability.PAWNS, "breaks" to Ability.PAWNS, "structures" to Ability.PAWNS,
            "calculation" to Ability.CALCULATION, "deep-calculation" to Ability.CALCULATION, "candidates" to Ability.CALCULATION,
            "defence" to Ability.DEFENCE, "exchanges" to Ability.POSITION, "decisions" to Ability.PLANNING, "mating-nets" to Ability.PATTERNS,
        )
        val GAMES = mapOf(
            Ability.OPENINGS to listOf("game-defence", "game-opera"), Ability.TACTICS to listOf("game-opera", "game-marshall", "game-immortal"),
            Ability.CALCULATION to listOf("game-rubinstein", "game-century"), Ability.DEFENCE to listOf("game-defence", "game-petrosian"),
            Ability.ENDGAMES to listOf("game-capablanca"), Ability.POSITION to listOf("game-zugzwang", "game-petrosian"), Ability.PAWNS to listOf("game-botvinnik"),
            Ability.PLANNING to listOf("game-botvinnik", "game-zugzwang"), Ability.PATTERNS to listOf("game-lasker", "game-reti", "game-edlasker"),
            Ability.DECISIONS to listOf("game-defence"),
        )
        val PATTERNS = setOf(
            "fork", "pin", "skewer", "discoveredAttack", "doubleCheck", "backRankMate", "smotheredMate", "operaMate", "anastasiaMate", "arabianMate", "hookMate", "dovetailMate", "bodenMate",
            "hangingPiece", "trappedPiece",
        )
        val TACTICS = PATTERNS + setOf("capturingDefender", "deflection", "attraction", "interference", "intermezzo", "clearance", "xRayAttack", "sacrifice", "mateIn1", "mateIn2", "mateIn3", "mateIn4")
    }
}

/**
 * Judges every ability by what was shown without help and without having seen the answer before.
 *
 * Only the first try at a task counts, and nothing that was done on the day its lesson was learned: right after an
 * explanation everybody can do it.
 */
fun profile(player: PlayerModel, tries: List<Try>, studied: Map<String, Studied>, curriculum: Curriculum?, dayOf: (Long) -> Long = ::startOfDay): Profile {
    val proofs = if (curriculum == null) emptyList() else tries.distinctBy { it.task }.filter { each ->
        val learned = studied[each.topic]?.learnedAtMillis
        // A lesson that was never learned here was shown to be known in an examination, or it is being learned right now.
        if (learned == null) (studied[each.topic]?.step ?: 0) == 0 else dayOf(each.atMillis) > dayOf(learned)
    }.mapNotNull { each -> curriculum.proofOf(each)?.let { it to each.outcome } }
    return Profile(Ability.entries.map { ability -> stand(ability, player, proofs.filter { (proof, _) -> ability in proof.abilities }.takeLast(LATEST)) }, curriculum)
}

private fun stand(ability: Ability, player: PlayerModel, proofs: List<Pair<Proof, Outcome>>): Standing {
    val counts = ability.measures.map { it to player.count(it) }
    val games = counts.fold(Count.NONE) { sum, (_, count) -> sum + count }
    val tasks = Count(proofs.size, proofs.count { (_, outcome) -> outcome == Outcome.ALONE })
    val missing = buildSet {
        if (ability.measures.isNotEmpty() && games.occasions < PlayerModel.MIN_OCCASIONS) add(Source.GAMES)
        if (ability.hasTasks && tasks.occasions < MIN_TASKS) add(Source.TASKS)
    }
    val isKnown = ability.measures.isNotEmpty() && Source.GAMES !in missing || ability.hasTasks && Source.TASKS !in missing
    val estimate = if (!isKnown) null else Estimate.of { rating ->
        counts.sumOf { (measure, count) -> Baseline.norm(measure).fit(count, rating) } + proofs.sumOf { (proof, outcome) -> fit(proof.rating, outcome, rating) }
    }
    return Standing(ability, estimate, games, tasks, missing)
}

/** How well somebody of [strength] fits the [outcome] of a task that half the players of its [rating] solve. */
private fun fit(rating: Int, outcome: Outcome, strength: Double): Double {
    val chance = 1 / (1 + 10.0.pow((rating - strength) / 400))
    val part = when (outcome) {
        Outcome.ALONE -> 1.0
        Outcome.WITH_HELP -> 0.3
        Outcome.SHOWN -> 0.0
    }
    return part * ln(chance) + (1 - part) * ln(1 - chance)
}

/** New tasks before they say something. */
const val MIN_TASKS = 10

/** People change, so only the latest count. */
private const val LATEST = 60
