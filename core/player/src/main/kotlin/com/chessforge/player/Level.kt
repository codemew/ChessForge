package com.chessforge.player

import com.chessforge.game.ComputerLevel

/** How well somebody says they play. Asked once, and only used until there are results. */
enum class Experience {
    /** Never played before. */
    NEW,

    /** Knows how the pieces move. */
    RULES,
    SOMETIMES,

    /** A lot, or in a club. */
    OFTEN,
}

/**
 * Whom to play first. What games from elsewhere show counts more than what the player says.
 *
 * @param strength on the scale of Lichess, see [PlayerModel.strength]. Levels of Stockfish make fewer blunders than people of the
 *   rating they are named after, so the level is a little below it. Losing the first game is no good start anyway.
 */
fun startLevel(experience: Experience?, strength: Int?): ComputerLevel = when {
    strength != null -> when {
        strength < 1_000 -> ComputerLevel.LEVEL_3
        strength < 1_300 -> ComputerLevel.LEVEL_4
        strength < 1_600 -> ComputerLevel.LEVEL_5
        strength < 1_900 -> ComputerLevel.LEVEL_6
        strength < 2_200 -> ComputerLevel.LEVEL_7
        else -> ComputerLevel.LEVEL_8
    }
    else -> when (experience) {
        Experience.NEW -> ComputerLevel.LEVEL_1
        Experience.RULES, null -> ComputerLevel.LEVEL_2
        Experience.SOMETIMES -> ComputerLevel.LEVEL_4
        Experience.OFTEN -> ComputerLevel.LEVEL_5
    }
}

/**
 * The level that makes for even games. As long as the player has only won, or only lost, nobody knows where that is, so
 * every game counts: one level after the first, and two after each that follows. From then on it goes one up after winning nearly
 * everything at a level, and one down after losing it all.
 *
 * @param games finished ones, oldest first.
 * @param start where to begin, see [startLevel].
 */
fun suggestLevel(games: List<Played>, start: ComputerLevel = ComputerLevel.LEVEL_2): ComputerLevel {
    val current = games.lastOrNull()?.level ?: return start
    val latest = games.takeLastWhile { it.level == current }.takeLast(4)
    val score = latest.sumOf { it.score } / latest.size
    val leap = if (games.size == 1) 1 else 2
    val step = when {
        games.all { it.score == 1.0 } -> leap
        games.all { it.score == 0.0 } -> -leap
        latest.size < 3 -> 0
        score >= 0.8 -> 1
        score <= 0.2 -> -1
        else -> 0
    }
    return ComputerLevel.entries[(current.ordinal + step).coerceIn(ComputerLevel.entries.indices)]
}
