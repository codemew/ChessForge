package com.chessforge.game

import com.chessforge.chess.Move
import com.chessforge.engine.EngineLine

/**
 * How a computer opponent likes to play, apart from how well. In the order in which a player can learn to deal with them.
 *
 * Stored by name.
 */
enum class Style {
    /** Plays what is best and has no preferences. */
    UNIVERSAL,

    /** Takes whatever can be taken. */
    MATERIALIST,

    /** Goes for the king. */
    ATTACKER,

    /** Keeps everything protected and waits. */
    DEFENDER,

    /** Looks for forks, pins and threats. */
    HUNTER,

    /** Keeps making threats, so that the other side can only react. */
    INITIATIVE,

    /** Gives pawns away for quick development. */
    GAMBITEER,

    /** Prefers moves after which the natural answer is a mistake. */
    TRAPPER,

    /** Trades everything off and wins with what is left. */
    ENDGAME,

    /** Puts pieces on good squares and keeps the pawns healthy. */
    POSITIONAL,

    /** Lets the other side come, then hits back. */
    COUNTERATTACKER,

    /** Takes away space and good moves, slowly. */
    SQUEEZER,

    /** Plays like the player's own games. */
    TWIN;

    companion object {
        /** All but the Twin, which needs a player to be a twin of. */
        val all: List<Style> = entries - TWIN
    }
}

/**
 * What sets an opponent apart from others of the same strength. It decides only between moves that the level considers
 * about equally good, so it can neither invent a move nor an evaluation.
 */
interface Character {
    /** A move played from memory, or null to think. */
    suspend fun remember(game: Game, mode: GameMode.VersusComputer): Move?

    /** What somebody does who goes by their own judgement, whatever the level. Null for everybody else. */
    suspend fun decide(game: Game, mode: GameMode.VersusComputer): ComputerDecision? = null

    /** How much it likes each of [lines]: 0 for not caring, about 1 for a move after its own heart. */
    suspend fun appeal(game: Game, mode: GameMode.VersusComputer, lines: List<EngineLine>): List<Double>

    /** Knows nothing and prefers nothing. */
    object None : Character {
        override suspend fun remember(game: Game, mode: GameMode.VersusComputer): Move? = null
        override suspend fun appeal(game: Game, mode: GameMode.VersusComputer, lines: List<EngineLine>) = lines.map { 0.0 }
    }
}
