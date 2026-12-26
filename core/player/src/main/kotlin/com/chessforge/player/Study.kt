package com.chessforge.player

import com.chessforge.analysis.Cause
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

    /** The next one of the curriculum. */
    data class Learn(override val lesson: Lesson) : NextLesson
}

/** What was learned and is about to be forgotten, the longest overdue first. */
fun dueLessons(academy: Academy, studied: Map<String, Studied>, nowMillis: Long): List<Lesson> =
    academy.lessons.filter { studied[it.id]?.isDue(nowMillis) == true }.sortedBy { studied.getValue(it.id).progress!!.dueAtMillis }

/** What would help most in the academy now; null once everything has been learned and nothing is due. */
fun nextLesson(academy: Academy, studied: Map<String, Studied>, focus: Cause?, strength: Int?, nowMillis: Long): NextLesson? {
    val due = dueLessons(academy, studied, nowMillis)
    return if (due.isEmpty()) newLesson(academy, studied, focus, strength) else NextLesson.Revise(due.first(), due.size - 1)
}

/**
 * What to learn next, or null if nothing new is left.
 *
 * @param studied by the id of the lesson.
 * @param strength the least the player is likely to be worth, if that is known. Lessons for weaker players are not
 *   offered then, though they can always be opened.
 */
fun newLesson(academy: Academy, studied: Map<String, Studied>, focus: Cause?, strength: Int?): NextLesson? {
    val open = academy.lessons.filter { studied[it.id]?.isLearned != true }
    open.firstOrNull { studied[it.id]?.mastery == Mastery.LEARNING }?.let { return NextLesson.Continue(it, studied.getValue(it.id).step) }
    val fitting = open.filter { it.rating.last >= (strength ?: 0) }.ifEmpty { open }
    if (focus != null) {
        val helping = open.filter { focus.name in it.helps && it.rating.first <= (strength ?: BEGINNER) + REACH }
        // Whoever keeps making a beginner's mistake is helped by a lesson for beginners.
        (helping.firstOrNull { it in fitting } ?: helping.lastOrNull())?.let { return NextLesson.Helps(it, focus) }
    }
    return fitting.firstOrNull()?.let(NextLesson::Learn)
}

/** What somebody is taken for whose strength is not known. */
private const val BEGINNER = 800

/** A lesson may be this much harder than what the player is used to. */
private const val REACH = 300
