package com.chessforge.chess

enum class Side {
    WHITE,
    BLACK;

    val opposite: Side get() = if (this == WHITE) BLACK else WHITE
}

/** [letter] is the upper-case English letter used by FEN, SAN and UCI. */
enum class PieceType(val letter: Char) {
    PAWN('P'),
    KNIGHT('N'),
    BISHOP('B'),
    ROOK('R'),
    QUEEN('Q'),
    KING('K');

    companion object {
        /** Legal promotion targets, in the order players usually want them. */
        val promotions: List<PieceType> = listOf(QUEEN, ROOK, BISHOP, KNIGHT)

        fun fromLetter(letter: Char): PieceType? = entries.firstOrNull { it.letter == letter.uppercaseChar() }
    }
}

enum class Piece(val side: Side, val type: PieceType) {
    WHITE_PAWN(Side.WHITE, PieceType.PAWN),
    WHITE_KNIGHT(Side.WHITE, PieceType.KNIGHT),
    WHITE_BISHOP(Side.WHITE, PieceType.BISHOP),
    WHITE_ROOK(Side.WHITE, PieceType.ROOK),
    WHITE_QUEEN(Side.WHITE, PieceType.QUEEN),
    WHITE_KING(Side.WHITE, PieceType.KING),
    BLACK_PAWN(Side.BLACK, PieceType.PAWN),
    BLACK_KNIGHT(Side.BLACK, PieceType.KNIGHT),
    BLACK_BISHOP(Side.BLACK, PieceType.BISHOP),
    BLACK_ROOK(Side.BLACK, PieceType.ROOK),
    BLACK_QUEEN(Side.BLACK, PieceType.QUEEN),
    BLACK_KING(Side.BLACK, PieceType.KING);

    /** FEN letter: upper case for White, lower case for Black. */
    val fenLetter: Char get() = if (side == Side.WHITE) type.letter else type.letter.lowercaseChar()

    companion object {
        private val all = entries.toTypedArray()

        fun of(side: Side, type: PieceType): Piece = all[side.ordinal * 6 + type.ordinal]

        fun fromFenLetter(letter: Char): Piece? = all.firstOrNull { it.fenLetter == letter }

        internal fun fromOrdinal(ordinal: Int): Piece = all[ordinal]
    }
}
