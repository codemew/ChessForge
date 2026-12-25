package com.chessforge.analysis

import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.engine.Score
import kotlin.math.abs
import kotlin.math.exp

/**
 * Turns engine scores into the chance to win, which is what a mistake costs. Losing a pawn matters in an
 * equal position and hardly at all when a queen ahead.
 *
 * The curve is the one Lichess fitted to its players' games.
 */
object WinChance {
    private const val SLOPE = 0.00368208
    private const val LIMIT = 1_000

    /** From 0 (lost) to 1 (won), for the side the score belongs to. */
    fun of(score: Score): Double = when (score) {
        is Score.Mate -> if (score.moves > 0) 1.0 else 0.0
        is Score.Centipawns -> 1 / (1 + exp(-SLOPE * score.value.coerceIn(-LIMIT, LIMIT)))
    }
}

/** The same evaluation seen from the other side of the board. */
val Score.reversed: Score
    get() = when (this) {
        is Score.Centipawns -> Score.Centipawns(-value)
        is Score.Mate -> Score.Mate(-moves)
    }

/** How good a move was, by what it cost. The thresholds are the ones Lichess uses. */
enum class Quality {
    BEST, GOOD, INACCURACY, MISTAKE, BLUNDER;

    companion object {
        /** @param cost chance to win given away, from 0 to 1. */
        fun of(cost: Double): Quality = when {
            cost >= 0.15 -> BLUNDER
            cost >= 0.10 -> MISTAKE
            cost >= 0.05 -> INACCURACY
            else -> GOOD
        }
    }
}

/** An evaluation in words, the way a teacher would say it. */
data class Standing(val leader: Side?, val degree: Degree) {
    enum class Degree { EVEN, SLIGHT, CLEAR, WINNING, MATING }

    companion object {
        /** @param side the side [score] belongs to. */
        fun of(score: Score, side: Side): Standing = when (score) {
            is Score.Mate -> Standing(if (score.moves > 0) side else side.opposite, Degree.MATING)
            is Score.Centipawns -> {
                val degree = when (abs(score.value)) {
                    in 0..<40 -> Degree.EVEN
                    in 40..<120 -> Degree.SLIGHT
                    in 120..<300 -> Degree.CLEAR
                    else -> Degree.WINNING
                }
                Standing(if (degree == Degree.EVEN) null else if (score.value > 0) side else side.opposite, degree)
            }
        }
    }
}

/** Decided by what is left on the board and how long the game has run. */
enum class Phase {
    OPENING, MIDDLEGAME, ENDGAME;

    companion object {
        fun of(position: Position): Phase {
            val pieces = position.pieces.values.count {
                it.type != PieceType.PAWN && it.type != PieceType.KING
            }
            return when {
                pieces <= 6 -> ENDGAME
                position.fullmoveNumber <= 10 && pieces >= 11 -> OPENING
                else -> MIDDLEGAME
            }
        }
    }
}
