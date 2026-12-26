package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Style

/** One thing to do today, with the reason in its own data so that the plan can always explain itself. */
sealed interface Task {
    val minutes: Int
    val isDone: Boolean

    /** Go back to own mistakes. */
    data class Practise(val exercises: Int, val focus: Cause?, override val minutes: Int, override val isDone: Boolean) : Task

    /** Remember lessons before they are forgotten. */
    data class Revise(val lessons: Int, override val minutes: Int, override val isDone: Boolean) : Task

    /** Learn something new. */
    data class Learn(val next: NextLesson?, override val minutes: Int, override val isDone: Boolean) : Task

    /** A few minutes of one kind of training. */
    data class Train(val drill: Drill, override val minutes: Int, override val isDone: Boolean) : Task

    /** Play a game, with one thing in mind. */
    data class Play(val challenge: Challenge, val focus: Cause?, override val minutes: Int, override val isDone: Boolean) : Task
}

/** What a short training can be about. */
enum class Drill { PUZZLES, OPENINGS, ENDGAMES, THINKING }

/** What is there to be gone back to: exercises that are due or new, and lessons, openings and endgames about to be forgotten. */
data class Waiting(val exercises: Int = 0, val lessons: Int = 0, val lines: Int = 0, val endgames: Int = 0)

/** What has already been done today. */
data class Today(val exercises: Int = 0, val games: Int = 0, val revisions: Int = 0, val lessons: Int = 0, val drills: Map<Drill, Int> = emptyMap())

/**
 * Fills [minutes] with what helps most now: lessons that are about to be forgotten, own mistakes that are due, about one
 * a minute, both together for at most half of the time, then something new, then a short training, then a game. Short
 * sessions leave the game out rather than rushing it, and the lesson and the training before the game.
 *
 * @param next what to learn; null if nothing new is left.
 * @param weakest the skill that lags behind in games, if one does. It decides what the training is about.
 * @param behind the ability that lags behind in games and tasks together. It knows more, so it comes first.
 */
fun planToday(minutes: Int, waiting: Waiting, next: NextLesson?, focus: Cause?, challenge: Challenge, today: Today, weakest: Measure? = null, behind: Ability? = null): List<Task> {
    val old = (minutes / 2).coerceAtLeast(MIN_EXERCISES)
    val revisions = (waiting.lessons + today.revisions).coerceAtMost((old / REVISION_MINUTES).coerceAtLeast(1))
    val exercises = (waiting.exercises + today.exercises).coerceAtMost((old - revisions * REVISION_MINUTES).coerceAtLeast(0))
    var left = minutes - exercises - revisions * REVISION_MINUTES
    return buildList {
        if (revisions > 0) add(Task.Revise(revisions, revisions * REVISION_MINUTES, isDone = waiting.lessons == 0 || today.revisions >= revisions))
        if (exercises > 0) add(Task.Practise(exercises, focus, exercises, isDone = waiting.exercises == 0 || today.exercises >= exercises))
        if ((next != null || today.lessons > 0) && left >= LESSON_MINUTES + MIN_GAME_MINUTES) {
            add(Task.Learn(next, LESSON_MINUTES, isDone = today.lessons > 0))
            left -= LESSON_MINUTES
        }
        if (left >= DRILL_MINUTES + MIN_GAME_MINUTES + SPARE_MINUTES) {
            // One that has been begun today stays the one for today.
            val drill = today.drills.entries.firstOrNull { it.value > 0 }?.key ?: drill(waiting, weakest, behind)
            add(Task.Train(drill, DRILL_MINUTES, isDone = (today.drills[drill] ?: 0) >= if (drill == Drill.PUZZLES) DRILL_MINUTES else 1))
            left -= DRILL_MINUTES
        }
        // Without games there is nothing to learn from, so the first one comes before any limit.
        if (left >= MIN_GAME_MINUTES || isEmpty()) add(Task.Play(challenge, focus, left.coerceAtLeast(MIN_GAME_MINUTES), isDone = today.games > 0))
    }
}

/** What is about to be forgotten comes before what is weak, and puzzles are never wrong. */
private fun drill(waiting: Waiting, weakest: Measure?, behind: Ability?): Drill = when {
    waiting.lines > 0 -> Drill.OPENINGS
    waiting.endgames > 0 -> Drill.ENDGAMES
    behind == Ability.ENDGAMES -> Drill.ENDGAMES
    behind == Ability.DEFENCE || behind == Ability.CALCULATION || behind == Ability.TIME -> Drill.THINKING
    behind == Ability.TACTICS || behind == Ability.PATTERNS -> Drill.PUZZLES
    weakest == Measure.ENDGAME -> Drill.ENDGAMES
    weakest == Measure.DEFENCE || weakest == Measure.FORESIGHT -> Drill.THINKING
    else -> Drill.PUZZLES
}

/** What a week or a month should hold, and how much of it there has been. */
data class Goal(val kind: Kind, val amount: Int, val done: Int) {
    enum class Kind { REVISE, PRACTISE, LEARN, SOLVE, PLAY }

    val isReached: Boolean get() = done >= amount
}

/** What was done in a week or a month. */
data class Done(val revisions: Int = 0, val exercises: Int = 0, val lessons: Int = 0, val puzzles: Int = 0, val games: Int = 0)

/**
 * Goals for a week or a month. They come from what will be due by its end and from the time the player has. Not every
 * day is counted, since nobody trains every day.
 *
 * Goals grow and shrink with the player: what is forgotten comes back sooner and takes the place of new lessons, and
 * what is remembered makes room for them.
 *
 * @param waiting what is due now or will be before the end.
 * @param unlearned lessons that are left.
 * @param kept see [Diary.kept].
 */
fun planAhead(span: Span, minutes: Int, waiting: Waiting, unlearned: Int, kept: Count, done: Done): List<Goal> {
    val time = minutes * if (span == Span.WEEK) DAYS_A_WEEK else DAYS_A_MONTH
    val revisions = (waiting.lessons + done.revisions).coerceAtMost((time / 4 / REVISION_MINUTES).coerceAtLeast(1))
    val exercises = (waiting.exercises + done.exercises).coerceAtMost(time / 4)
    // Too much new on top of what does not stay yet would only be forgotten too.
    val isForgetting = kept.occasions >= 10 && kept.share < 0.6
    val lessons = (time / (if (isForgetting) 10 else 5) / LESSON_MINUTES).coerceAtLeast(1).coerceAtMost(unlearned + done.lessons)
    val puzzles = time / 20 * 3
    val games = ((time - revisions * REVISION_MINUTES - exercises - lessons * LESSON_MINUTES - puzzles) / GAME_MINUTES).coerceAtLeast(1)
    return listOf(
        Goal(Goal.Kind.REVISE, revisions, done.revisions), Goal(Goal.Kind.PRACTISE, exercises, done.exercises), Goal(Goal.Kind.LEARN, lessons, done.lessons),
        Goal(Goal.Kind.SOLVE, puzzles, done.puzzles), Goal(Goal.Kind.PLAY, games, done.games),
    ).filter { it.amount > 0 }
}

private const val DAYS_A_WEEK = 5
private const val DAYS_A_MONTH = 20

/** What a game usually takes, with a look back at it. */
private const val GAME_MINUTES = 15

/** A few questions about one lesson. */
const val REVISION_MINUTES = 3
const val LESSON_MINUTES = 10
const val DRILL_MINUTES = 5
private const val MIN_EXERCISES = 3

/** A game that has just enough time gets it all. */
private const val SPARE_MINUTES = 5
private const val MIN_GAME_MINUTES = 10

/** The score of a finished game against the computer: 1 for a win, 0.5 for a draw. */
data class Played(val level: ComputerLevel, val score: Double, val style: Style = Style.UNIVERSAL, val atMillis: Long = 0)

/** The level that makes for even games: one up after winning nearly everything at it, one down after losing it all. */
fun suggestLevel(games: List<Played>): ComputerLevel {
    val current = games.lastOrNull()?.level ?: return ComputerLevel.LEVEL_2
    val latest = games.takeLastWhile { it.level == current }.takeLast(4)
    val score = latest.sumOf { it.score } / latest.size
    val step = when {
        latest.size < 3 -> 0
        score >= 0.8 -> 1
        score <= 0.2 -> -1
        else -> 0
    }
    return ComputerLevel.entries[(current.ordinal + step).coerceIn(ComputerLevel.entries.indices)]
}
