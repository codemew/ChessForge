package com.chessforge.board

import com.chessforge.chess.Piece
import com.chessforge.chess.Position
import com.chessforge.chess.Square

internal data class Travel(val piece: Piece, val from: Square, val to: Square)

/** How the pieces of one position become those of another, for animation. */
internal data class BoardChange(
    val travels: List<Travel>,
    /** Pieces that disappear without going anywhere: captures, and pawns that promote. */
    val vanished: Map<Square, Piece>,
) {
    companion object {
        val None = BoardChange(emptyList(), emptyMap())

        /** Beyond this the change is a jump through the game, not a move, and is shown at once. */
        private const val MOST_TRAVELS = 4

        /**
         * Works for any two positions, so taking back, redoing and stepping through a game animate as
         * naturally as playing. Each piece that appears on a square is matched with the nearest identical
         * piece that left one.
         */
        fun between(before: Position, after: Position): BoardChange {
            val left = before.pieces.filter { (square, piece) -> after.pieceAt(square) != piece }.toMutableMap()
            val arrived = after.pieces.filter { (square, piece) -> before.pieceAt(square) != piece }
            val travels = arrived.mapNotNull { (to, piece) ->
                val from = left.filterValues { it == piece }.keys.minByOrNull { distance(it, to) } ?: return@mapNotNull null
                left -= from
                Travel(piece, from, to)
            }
            return if (travels.size > MOST_TRAVELS) None else BoardChange(travels, left)
        }

        private fun distance(a: Square, b: Square): Int {
            val files = a.file - b.file
            val ranks = a.rank - b.rank
            return files * files + ranks * ranks
        }
    }
}
