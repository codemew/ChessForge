package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square

/** The usual teaching values, in pawns. The king has none, since it is never captured. */
val PieceType.points: Int
    get() = when (this) {
        PieceType.PAWN -> 1
        PieceType.KNIGHT, PieceType.BISHOP -> 3
        PieceType.ROOK -> 5
        PieceType.QUEEN -> 9
        PieceType.KING -> 0
    }

fun Position.material(side: Side): Int = pieces.values.sumOf { if (it.side == side) it.type.points else 0 }

/** What [move] takes, or null. */
internal fun Position.captured(move: Move): PieceType? =
    if (isCapture(move)) pieceAt(move.to)?.type ?: PieceType.PAWN else null

/**
 * Counts out captures on a single square. Uses only legal moves, so a pinned piece neither captures nor
 * defends.
 */
internal object Exchange {

    /** Points the side to move wins by capturing on [square], when both sides capture there only while it pays. */
    fun gain(position: Position, square: Square): Int =
        cheapest(position, square)?.let { gain(position, it) }?.coerceAtLeast(0) ?: 0

    /** The captures behind [gain], in order: who takes and what. */
    fun captures(position: Position, square: Square): List<Pair<Side, PieceType>> {
        val capture = cheapest(position, square)?.takeIf { gain(position, it) > 0 } ?: return emptyList()
        return listOf(position.sideToMove to position.captured(capture)!!) + captures(position.play(capture), square)
    }

    private fun cheapest(position: Position, square: Square): Move? = position.legalMoves
        .filter { it.to == square && position.isCapture(it) }
        .minWithOrNull(compareBy({ order(position, it) }, { -(it.promotion?.points ?: 0) }))

    /** Points won or, if negative, lost by making [capture] and letting the other side answer on that square. */
    fun gain(position: Position, capture: Move): Int {
        val taken = position.captured(capture)?.points ?: 0
        val promoted = capture.promotion?.let { it.points - 1 } ?: 0
        return taken + promoted - gain(position.play(capture), capture.to)
    }

    /** Pieces of the side not to move that can be captured at a profit right now. */
    fun looseSquares(position: Position): List<Square> = position.pieces
        .filter { (_, piece) -> piece.side != position.sideToMove && piece.type != PieceType.KING }
        .keys.filter { gain(position, it) > 0 }

    /** The cheapest piece captures first; the king last. */
    private fun order(position: Position, move: Move): Int =
        position.pieceAt(move.from)!!.type.let { if (it == PieceType.KING) 100 else it.points }
}
