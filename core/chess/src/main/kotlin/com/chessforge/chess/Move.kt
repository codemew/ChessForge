package com.chessforge.chess

/**
 * A move as the pair of squares a piece travels between.
 *
 * Castling is written as the king's own two-square move (`e1g1`), matching UCI. A [Move] carries no
 * claim of legality: only [Position.legalMoves] and [Position.play] decide that.
 */
data class Move(val from: Square, val to: Square, val promotion: PieceType? = null) {

    init {
        require(promotion == null || promotion in PieceType.promotions) { "Cannot promote to $promotion" }
    }

    /** Long algebraic form used by the UCI protocol, for example `e2e4` or `e7e8q`. */
    val uci: String get() = "$from$to${promotion?.letter?.lowercaseChar() ?: ""}"

    override fun toString(): String = uci

    companion object {
        fun parseUci(text: String): Move =
            parseUciOrNull(text) ?: throw IllegalArgumentException("Not a UCI move: '$text'")

        fun parseUciOrNull(text: String): Move? {
            if (text.length !in 4..5) return null
            val from = Square.parseOrNull(text.substring(0, 2)) ?: return null
            val to = Square.parseOrNull(text.substring(2, 4)) ?: return null
            if (text.length == 4) return Move(from, to)
            val promotion = text[4].takeIf { it.isLowerCase() }?.let(PieceType::fromLetter)
            return if (promotion in PieceType.promotions) Move(from, to, promotion) else null
        }
    }
}

class IllegalMoveException(move: Move, position: Position) :
    IllegalArgumentException("Illegal move $move in position ${position.fen}")
