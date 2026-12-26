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
}

/** How a finished game ended. [winner] is null for a draw. */
data class GameResult(val winner: Side?, val reason: EndReason) {
    /** The PGN result token. */
    val score: String
        get() = when (winner) {
            Side.WHITE -> "1-0"
            Side.BLACK -> "0-1"
            null -> "1/2-1/2"
        }
}

/** Draws that exist only once a player asks for them (FIDE 9.2 and 9.3). */
enum class DrawClaim(internal val reason: EndReason) {
    THREEFOLD_REPETITION(EndReason.THREEFOLD_REPETITION),
    FIFTY_MOVES(EndReason.FIFTY_MOVES),
}
