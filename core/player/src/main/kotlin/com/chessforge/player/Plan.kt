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

    /** Play a game, with one thing in mind. */
    data class Play(val challenge: Challenge, val focus: Cause?, override val minutes: Int, override val isDone: Boolean) : Task
}

/** What has already been done today. */
data class Today(val exercises: Int = 0, val games: Int = 0, val revisions: Int = 0, val lessons: Int = 0)

/**
 * Fills [minutes] with what helps most now: lessons that are about to be forgotten, own mistakes that are due, about one
 * a minute, both together for at most half of the time, then something new, then a game. Short sessions leave the game
 * out rather than rushing it, and the lesson before the game.
 *
 * @param waiting exercises that are due or new.
 * @param due lessons to revise.
 * @param next what to learn; null if nothing new is left.
 */
fun planToday(minutes: Int, waiting: Int, due: Int, next: NextLesson?, focus: Cause?, challenge: Challenge, today: Today): List<Task> {
    val old = (minutes / 2).coerceAtLeast(MIN_EXERCISES)
    val revisions = (due + today.revisions).coerceAtMost((old / REVISION_MINUTES).coerceAtLeast(1))
    val exercises = (waiting + today.exercises).coerceAtMost((old - revisions * REVISION_MINUTES).coerceAtLeast(0))
    var left = minutes - exercises - revisions * REVISION_MINUTES
    return buildList {
        if (revisions > 0) add(Task.Revise(revisions, revisions * REVISION_MINUTES, isDone = due == 0 || today.revisions >= revisions))
        if (exercises > 0) add(Task.Practise(exercises, focus, exercises, isDone = waiting == 0 || today.exercises >= exercises))
        if ((next != null || today.lessons > 0) && left >= LESSON_MINUTES + MIN_GAME_MINUTES) {
            add(Task.Learn(next, LESSON_MINUTES, isDone = today.lessons > 0))
            left -= LESSON_MINUTES
        }
        // Without games there is nothing to learn from, so the first one comes before any limit.
        if (left >= MIN_GAME_MINUTES || isEmpty()) add(Task.Play(challenge, focus, left.coerceAtLeast(MIN_GAME_MINUTES), isDone = today.games > 0))
    }
}

/** A few questions about one lesson. */
const val REVISION_MINUTES = 3
const val LESSON_MINUTES = 10
private const val MIN_EXERCISES = 3
private const val MIN_GAME_MINUTES = 10

/** The score of a finished game against the computer: 1 for a win, 0.5 for a draw. */
data class Played(val level: ComputerLevel, val score: Double, val style: Style = Style.UNIVERSAL)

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
