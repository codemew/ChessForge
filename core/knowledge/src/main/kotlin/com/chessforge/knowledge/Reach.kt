package com.chessforge.knowledge

import com.chessforge.chess.Fen
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import kotlin.random.Random

/** Makes up positions in which to touch every square one piece can go to. No collection has these. */
object Reach {
    internal const val PREFIX = "reach:"

    /** @param drill such as `reach:knight`. */
    internal fun make(drill: String, random: Random): Step.Touch = make(PieceType.valueOf(drill.removePrefix(PREFIX).uppercase()), random)

    /** @param others how many other pieces stand in the way or can be taken. */
    fun make(type: PieceType, random: Random, others: Int = 5): Step.Touch {
        while (true) {
            val board = arrayOfNulls<Piece>(64)
            val free = (0 until 64).shuffled(random).toMutableList()
            fun put(piece: Piece, allowed: (Square) -> Boolean = { true }): Square {
                val index = free.first { allowed(Square(it)) }
                free -= index
                board[index] = piece
                return Square(index)
            }
            val notAtTheEdge = { square: Square -> square.rank in 1..6 }
            val from = put(Piece.of(Side.WHITE, type)) { type != PieceType.PAWN || notAtTheEdge(it) }
            if (type != PieceType.KING) put(Piece.of(Side.WHITE, PieceType.KING))
            put(Piece.of(Side.BLACK, PieceType.KING))
            repeat(others) {
                put(Piece.of(if (it % 2 == 0) Side.WHITE else Side.BLACK, if (it < 3) PieceType.PAWN else OTHERS.random(random)), notAtTheEdge)
            }
            val position = Fen.parseOrNull(fen(board)) ?: continue
            val squares = position.legalMovesFrom(from).map { it.to }.toSet()
            // With hardly any squares there is nothing to think about, and a pin or a check would be another lesson.
            val isPlain = !position.isCheck && position.attacks(from).none { it !in squares && position.pieceAt(it)?.side != Side.WHITE && type != PieceType.PAWN && type != PieceType.KING }
            if (isPlain && squares.size >= if (type == PieceType.PAWN) 1 else 3) {
                val name = "$PREFIX${type.name.lowercase()}:${position.fen.substringBefore(' ')}"
                return Step.Touch(name, position, Side.WHITE, "", from, squares, null)
            }
        }
    }

    private val OTHERS = listOf(PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK)

    private fun fen(board: Array<Piece?>): String = (7 downTo 0).joinToString("/", postfix = " w - - 0 1") { rank ->
        buildString {
            var gap = 0
            for (file in 0..7) {
                val piece = board[rank * 8 + file]
                if (piece == null) {
                    gap++
                } else {
                    if (gap > 0) append(gap)
                    gap = 0
                    append(piece.fenLetter)
                }
            }
            if (gap > 0) append(gap)
        }
    }
}
