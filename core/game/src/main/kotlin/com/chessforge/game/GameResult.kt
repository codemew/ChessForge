package com.chessforge.game

import com.chessforge.chess.Side

enum class EndReason {
    CHECKMATE,
    RESIGNATION,
    STALEMATE,
    INSUFFICIENT_MATERIAL,
    THREEFOLD_REPETITION,
    FIVEFOLD_REPETITION,
    FIFTY_MOVES,
    SEVENTY_FIVE_MOVES,
    AGREEMENT,

    /** A player ran out of time. */
    TIME,

    /** Only the result was written down, not how it came about. */
    NOT_TOLD,

    /** The record breaks off here. */
    UNFINISHED,
}

/** How a finished game ended. [winner] is null for a draw. */
data class GameResult(val winner: Side?, val reason: EndReason) {
    val isDraw: Boolean get() = winner == null && reason != EndReason.UNFINISHED

    /** Whether it is known how the game ended. */
    val isTold: Boolean get() = reason != EndReason.NOT_TOLD && reason != EndReason.UNFINISHED

    /** The PGN result token. */
    val score: String
        get() = when (winner) {
            Side.WHITE -> "1-0"
            Side.BLACK -> "0-1"
            null -> if (reason == EndReason.UNFINISHED) "*" else "1/2-1/2"
        }
}

/** Draws that exist only once a player asks for them (FIDE 9.2 and 9.3). */
enum class DrawClaim(internal val reason: EndReason) {
    THREEFOLD_REPETITION(EndReason.THREEFOLD_REPETITION),
    FIFTY_MOVES(EndReason.FIFTY_MOVES),
}
