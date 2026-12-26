package com.chessforge.opponent

import com.chessforge.analysis.Phase
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.game.ComputerLevel
import kotlin.random.Random

/**
 * Somebody's way of playing, taken from their own games: the openings they choose, the habits they have, and how much
 * better or worse they are in one phase than in another.
 */
class Twin(
    val persona: Persona,
    /** Levels above or below the usual one. */
    private val offsets: Map<Phase, Int>,
    /** What was played in the opening, by position; see [Position.repetitionKey]. */
    private val memory: Map<String, List<Move>>,
) {
    /** The more often a move was played, the likelier it is played again. */
    fun remember(position: Position, random: Random): Move? = memory[position.repetitionKey]?.randomOrNull(random)

    fun levelIn(position: Position, usual: ComputerLevel): ComputerLevel {
        val levels = ComputerLevel.entries
        return levels[(usual.ordinal + (offsets[Phase.of(position)] ?: 0)).coerceIn(levels.indices)]
    }
}
