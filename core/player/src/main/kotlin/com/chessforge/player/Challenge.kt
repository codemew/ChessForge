package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Style

/** Who to play next, and why. */
data class Challenge(val level: ComputerLevel, val style: Style, val reason: Reason) {
    enum class Reason {
        /** The next style in order, from the plainest to the trickiest. */
        NEXT,

        /** This style asks for exactly what the player finds hard. */
        WEAKNESS,

        /** All styles of the level below have been beaten. */
        STRONGER,
    }
}

/** The style that punishes a mistake of this kind most reliably. */
private val Cause.punisher: Style
    get() = when (this) {
        Cause.LEFT_LOOSE -> Style.MATERIALIST
        Cause.ALLOWED_MATE, Cause.OVERLOOKED_THREAT -> Style.ATTACKER
        Cause.ALLOWED_TACTIC -> Style.HUNTER
        // Whoever misses chances needs an opponent who offers some.
        Cause.MISSED_MATE, Cause.MISSED_TACTIC -> Style.GAMBITEER
        Cause.OPENING_CHOICE -> Style.INITIATIVE
        Cause.MIDDLEGAME_CHOICE -> Style.POSITIONAL
        Cause.ENDGAME_CHOICE -> Style.ENDGAME
    }

/** The styles the player has won against at [level] or above. */
fun beatenStyles(games: List<Played>, level: ComputerLevel): Set<Style> =
    games.filter { it.style != Style.TWIN && it.level >= level && it.score == 1.0 }.mapTo(mutableSetOf()) { it.style }

/**
 * Leads through all styles at a level that makes for even games. Styles not yet beaten come first; one that keeps
 * winning is left for later.
 *
 * @param games finished ones, oldest first.
 * @param start the level to begin with, see [startLevel].
 */
fun nextChallenge(games: List<Played>, focus: Cause?, start: ComputerLevel = ComputerLevel.LEVEL_2): Challenge {
    // The Twin is as strong as the player, whatever level its games are kept under.
    val others = games.filter { it.style != Style.TWIN }
    val level = suggestLevel(others, start)
    val known = others.filter { it.level >= level }
    val open = Style.all - beatenStyles(others, level)
    if (open.isEmpty()) {
        val next = ComputerLevel.entries.getOrNull(level.ordinal + 1)
        return if (next == null) Challenge(level, Style.UNIVERSAL, Challenge.Reason.NEXT) else Challenge(next, Style.UNIVERSAL, Challenge.Reason.STRONGER)
    }
    val stuck = open.filter { style -> known.filter { it.style == style }.takeLast(2).let { last -> last.size == 2 && last.all { it.score == 0.0 } } }
    val punisher = focus?.punisher?.takeIf { it in open - stuck.toSet() }
    // Nobody should meet the hardest opponent for them before having won anything.
    if (punisher != null && open.size < Style.all.size) return Challenge(level, punisher, Challenge.Reason.WEAKNESS)
    return Challenge(level, (open - stuck.toSet()).firstOrNull() ?: stuck.first(), Challenge.Reason.NEXT)
}
