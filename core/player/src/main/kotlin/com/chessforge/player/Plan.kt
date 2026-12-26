package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.game.ComputerLevel

/** One thing to do today, with the reason in its own data so that the plan can always explain itself. */
sealed interface Task {
    val minutes: Int
    val isDone: Boolean

    /** Go back to own mistakes. */
    data class Practise(val exercises: Int, val focus: Cause?, override val minutes: Int, override val isDone: Boolean) : Task

    /** Play a game, with one thing in mind. */
    data class Play(val level: ComputerLevel, val focus: Cause?, override val minutes: Int, override val isDone: Boolean) : Task
}

/** What has already been done today. */
data class Today(val exercises: Int = 0, val games: Int = 0)

/**
 * Fills [minutes] with what helps most now: own mistakes that are due, about one a minute and for at most half of
 * the time, then a game. Short sessions leave the game out rather than rushing it.
 *
 * @param waiting exercises that are due or new.
 */
fun planToday(minutes: Int, waiting: Int, focus: Cause?, level: ComputerLevel, today: Today): List<Task> {
    val exercises = (waiting + today.exercises).coerceAtMost((minutes / 2).coerceAtLeast(MIN_EXERCISES))
    val left = minutes - exercises
    return buildList {
        if (exercises > 0) add(Task.Practise(exercises, focus, exercises, isDone = waiting == 0 || today.exercises >= exercises))
        // Without games there is nothing to learn from, so the first one comes before any limit.
        if (left >= MIN_GAME_MINUTES || isEmpty()) add(Task.Play(level, focus, left.coerceAtLeast(MIN_GAME_MINUTES), isDone = today.games > 0))
    }
}

private const val MIN_EXERCISES = 3
private const val MIN_GAME_MINUTES = 10

/** The score of a finished game against the computer: 1 for a win, 0.5 for a draw. */
data class Played(val level: ComputerLevel, val score: Double)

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
