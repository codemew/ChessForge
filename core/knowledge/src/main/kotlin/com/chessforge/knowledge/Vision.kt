package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import kotlin.random.Random

/** What the player can see while a task is being done. */
sealed interface Sight {
    data object Open : Sight

    /** Nothing. The position is told in words. */
    data object Blind : Sight

    /** The position before [moves], which are only told. Moves made during the task are not shown either. */
    data class Still(val position: Position, val moves: List<Move>) : Sight
}

/** A task and how it is seen. */
class VisionTask(val step: Step.Task, val sight: Sight)

/** Makes up tasks for seeing the board without looking at it. */
object Vision {

    /** Where can this piece go? Told in words, with more pieces in the way at a higher [level]. */
    fun squares(level: Int, random: Random): VisionTask {
        val types = if (level < 2) listOf(PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK, PieceType.KING) else listOf(PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK, PieceType.QUEEN)
        return VisionTask(Reach.make(types.random(random), random, others = level.coerceIn(0, SQUARES)), Sight.Blind)
    }

    /**
     * Some moves of a well-known opening are told, and then one piece has to be found. At a higher [level] the moves are
     * more, and the piece has moved more than once or been taken into account by others.
     */
    fun following(level: Int, names: OpeningNames, random: Random): VisionTask {
        val length = FOLLOWING_START + 2 * level.coerceIn(0, FOLLOWING)
        while (true) {
            val line = names.all.filter { it.moves.size >= length }.random(random).moves.take(length)
            val end = line.fold(Position.START, Position::play)
            // Pieces that have not moved are where they always are.
            val moved = end.pieces.filter { (square, piece) -> piece.type != PieceType.PAWN && Position.START.pieceAt(square) != piece }.entries
            val (_, piece) = moved.randomOrNull(random) ?: continue
            val squares = end.pieces.filterValues { it == piece }.keys
            return VisionTask(whereIs(piece, end, squares), Sight.Still(Position.START, line))
        }
    }

    private fun whereIs(piece: Piece, position: Position, squares: Set<Square>) =
        Step.Touch("following:${position.fen.substringBefore(' ')}:${piece.fenLetter}", position, Side.WHITE, "", null, squares, null, Look.WhereIs(piece))

    /** Highest levels. */
    const val SQUARES = 6
    const val FOLLOWING = 8
    private const val FOLLOWING_START = 4
}
