package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.analysis.Ground
import com.chessforge.analysis.Idea
import com.chessforge.analysis.MoveReview
import com.chessforge.engine.Score
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Lesson
import kotlin.time.Duration.Companion.days

/** Where the player stands with one lesson. */
data class Studied(
    /** Pages gone through so far, to go on from there. */
    val step: Int,
    /** When it comes back, and how well it has kept. Null until the lesson has been finished once. */
    val progress: Progress?,
    /** When it was first finished, and when it was last revised. */
    val learnedAtMillis: Long? = null,
    val revisedAtMillis: Long? = null,
) {
    val mastery: Mastery get() = progress?.mastery ?: if (step > 0) Mastery.LEARNING else Mastery.NEW
    val isLearned: Boolean get() = progress != null

    fun isDue(nowMillis: Long): Boolean = progress != null && progress.dueAtMillis <= nowMillis
}

/** One task of a lesson, a revision or a training, and how it went. */
data class Try(
    /** See `Step.Task.id` and `Problem.id`. */
    val task: String,
    /** What it was done for: the id of a lesson, or the name of a training. */
    val topic: String,
    val atMillis: Long,
    val outcome: Outcome,
    /** How long the player thought about it. */
    val millis: Long,
    /** Null if nobody asked. */
    val confidence: Confidence? = null,
)

/** Several tasks as one result: alone if at most one of four needed help, lost if fewer than half went well. */
fun overall(outcomes: List<Outcome>): Outcome {
    val alone = outcomes.count { it == Outcome.ALONE }
    return when {
        alone * 4 >= outcomes.size * 3 -> Outcome.ALONE
        alone * 2 >= outcomes.size -> Outcome.WITH_HELP
        else -> Outcome.SHOWN
    }
}

/** When a lesson comes back after its tasks went like this. Never before the next day: ten minutes later proves nothing about a lesson. */
fun afterLesson(before: Progress?, outcomes: List<Outcome>, nowMillis: Long): Progress {
    val outcome = overall(outcomes)
    val progress = Progress.after(before, outcome, nowMillis)
    return if (outcome == Outcome.SHOWN) progress.copy(dueAtMillis = nowMillis + 1.days.inWholeMilliseconds) else progress
}

/**
 * When a lesson comes back after an examination. What was right there without having been learned here counts as
 * learned, but a few tasks prove little, so it is asked about again in a week. What was wrong is due at once if it had
 * been learned, and otherwise stays to be learned.
 */
fun afterExamination(before: Progress?, outcomes: List<Outcome>, nowMillis: Long): Progress? = when {
    overall(outcomes) == Outcome.ALONE -> if (before == null) Progress(KNOWN, nowMillis + 7.days.inWholeMilliseconds) else Progress.after(before, Outcome.ALONE, nowMillis)
    before == null -> null
    else -> before.copy(dueAtMillis = minOf(before.dueAtMillis, nowMillis))
}

/** The stage of something that was known already. */
private const val KNOWN = 2

/** What to do next in the academy, and why. */
sealed interface NextLesson {
    val lesson: Lesson

    /** Learned some time ago, and about to be forgotten. */
    data class Revise(override val lesson: Lesson, val others: Int) : NextLesson

    data class Continue(override val lesson: Lesson, val step: Int) : NextLesson

    /** Helps against the mistake that costs the player most. */
    data class Helps(override val lesson: Lesson, val cause: Cause) : NextLesson

    /** For what is clearly behind everything else the player can do. */
    data class CatchUp(override val lesson: Lesson, val ability: Ability) : NextLesson

    /** The next one of the curriculum. */
    data class Learn(override val lesson: Lesson) : NextLesson
}

/** What was learned and is about to be forgotten, the longest overdue first. */
fun dueLessons(academy: Academy, studied: Map<String, Studied>, nowMillis: Long): List<Lesson> =
    academy.lessons.filter { studied[it.id]?.isDue(nowMillis) == true }.sortedBy { studied.getValue(it.id).progress!!.dueAtMillis }

/** What would help most in the academy now; null once everything has been learned and nothing is due. */
fun nextLesson(academy: Academy, studied: Map<String, Studied>, focus: Cause?, strength: Int?, nowMillis: Long, profile: Profile? = null): NextLesson? {
    val due = dueLessons(academy, studied, nowMillis)
    return if (due.isEmpty()) newLesson(academy, studied, focus, strength, profile) else NextLesson.Revise(due.first(), due.size - 1)
}

/**
 * What to learn next, or null if nothing new is left.
 *
 * @param studied by the id of the lesson.
 * @param strength the least the player is likely to be worth, if that is known. Lessons for weaker players are not
 *   offered then, though they can always be opened.
 * @param profile knows how strong the player is at what a single lesson is about, which counts more than [strength].
 */
fun newLesson(academy: Academy, studied: Map<String, Studied>, focus: Cause?, strength: Int?, profile: Profile? = null): NextLesson? {
    val open = academy.lessons.filter { studied[it.id]?.isLearned != true }
    open.firstOrNull { studied[it.id]?.mastery == Mastery.LEARNING }?.let { return NextLesson.Continue(it, studied.getValue(it.id).step) }
    fun strengthFor(lesson: Lesson) = profile?.strengthFor(lesson) ?: strength
    val fitting = open.filter { it.rating.last >= (strengthFor(it) ?: 0) }.ifEmpty { open }
    if (focus != null) {
        val helping = open.filter { focus.name in it.helps && it.rating.first <= (strengthFor(it) ?: BEGINNER) + REACH }
        // Whoever keeps making a beginner's mistake is helped by a lesson for beginners.
        (helping.firstOrNull { it in fitting } ?: helping.lastOrNull())?.let { return NextLesson.Helps(it, focus) }
    }
    profile?.behind?.let { ability ->
        fitting.firstOrNull { profile.abilityOf(it) == ability && it.rating.first <= (strengthFor(it) ?: BEGINNER) + REACH }?.let { return NextLesson.CatchUp(it, ability) }
    }
    return fitting.firstOrNull()?.let(NextLesson::Learn)
}

/** The next lesson about [ability], or null if all of them have been learned. */
fun lessonAbout(ability: Ability, academy: Academy, studied: Map<String, Studied>, profile: Profile): Lesson? =
    academy.lessons.filter { profile.abilityOf(it) == ability && studied[it.id]?.isLearned != true }.let { open ->
        open.firstOrNull { it.rating.last >= (profile.strengthFor(it) ?: 0) } ?: open.firstOrNull()
    }

/** The lesson about what a quiet mistake was careless about. */
val Ground.lesson: String
    get() = when (this) {
        Ground.CASTLING_LOST, Ground.KING_SHIELD, Ground.KING_UNDER_FIRE -> "king-safety"
        Ground.LONELY_PAWN, Ground.DOUBLED_PAWNS, Ground.THEIR_PASSED_PAWN -> "pawn-structure"
        Ground.WEAK_SQUARE -> "outposts"
        Ground.BISHOP_PAIR -> "bishops"
        Ground.DEVELOPMENT -> "development"
        Ground.PASSIVE_PIECES -> "worst-piece"
    }

/**
 * The theme of [com.chessforge.knowledge.Problems] that asks for the same thing in other positions; null for a quiet mistake,
 * which a lesson helps against.
 */
val MoveReview.theme: String?
    get() {
        val isMissed = cause == Cause.MISSED_TACTIC || cause == Cause.MISSED_MATE
        val mate = ((if (isMissed) betterScore else after.score) as? Score.Mate)?.moves
        val idea = (if (isMissed) better else reply).ideas.firstOrNull()
        return when {
            cause == null || cause in setOf(Cause.OPENING_CHOICE, Cause.MIDDLEGAME_CHOICE, Cause.ENDGAME_CHOICE) -> null
            idea is Idea.BackRankMate -> "backRankMate"
            idea is Idea.SmotheredMate -> "smotheredMate"
            mate != null -> "mateIn${mate.coerceIn(1, 4)}"
            idea == null -> if (cause == Cause.OVERLOOKED_THREAT) "defensiveMove" else null
            else -> when (idea) {
                is Idea.LoosePiece -> "hangingPiece"
                is Idea.Fork -> "fork"
                is Idea.Pin, is Idea.PinnedDefender -> "pin"
                is Idea.Skewer -> "skewer"
                is Idea.Discovery -> "discoveredAttack"
                is Idea.DoubleCheck -> "doubleCheck"
                is Idea.RemovedDefender -> "capturingDefender"
                is Idea.TrappedPiece -> "trappedPiece"
                is Idea.Promotion -> "promotion"
                is Idea.BackRankMate -> "backRankMate"
                is Idea.SmotheredMate -> "smotheredMate"
            }
        }
    }

/** What somebody is taken for whose strength is not known. */
private const val BEGINNER = 800

/** A lesson may be this much harder than what the player is used to. */
private const val REACH = 300
