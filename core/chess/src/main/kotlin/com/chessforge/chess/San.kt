package com.chessforge.chess

/** Standard Algebraic Notation, for example `Nbd7`, `exd6`, `O-O-O`, `e8=Q#`. */
object San {

    /** @throws IllegalMoveException if [move] is not legal in [position]. */
    fun format(position: Position, move: Move): String {
        val after = position.play(move)
        val suffix = when {
            !after.isCheck -> ""
            after.legalMoves.isEmpty() -> "#"
            else -> "+"
        }
        return body(position, move) + suffix
    }

    private fun body(position: Position, move: Move): String {
        if (position.isCastling(move)) return if (move.to.file > move.from.file) "O-O" else "O-O-O"

        val piece = checkNotNull(position.pieceAt(move.from))
        val capture = if (position.isCapture(move)) "x" else ""
        if (piece.type == PieceType.PAWN) {
            val origin = if (capture.isEmpty()) "" else move.from.fileLetter.toString()
            val promotion = move.promotion?.let { "=${it.letter}" } ?: ""
            return "$origin$capture${move.to}$promotion"
        }
        return "${piece.type.letter}${disambiguation(position, move, piece)}$capture${move.to}"
    }

    /** The shortest origin hint that singles out [move] among legal moves of the same kind of piece. */
    private fun disambiguation(position: Position, move: Move, piece: Piece): String {
        val rivals = position.legalMoves
            .filter { it.to == move.to && it.from != move.from && position.pieceAt(it.from) == piece }
            .map { it.from }
        return when {
            rivals.isEmpty() -> ""
            rivals.none { it.file == move.from.file } -> move.from.fileLetter.toString()
            rivals.none { it.rank == move.from.rank } -> move.from.rankDigit.toString()
            else -> move.from.toString()
        }
    }

    /**
     * Resolves [text] to the one legal move it describes, or null if it describes none or several.
     * Check marks, annotation glyphs and zero-style castling (`0-0`) are accepted.
     */
    fun parse(position: Position, text: String): Move? {
        val san = text.trim().trimEnd('+', '#', '!', '?')
        val castling = san.replace('0', 'O')
        if (castling == "O-O" || castling == "O-O-O") {
            val kingSide = castling == "O-O"
            return position.legalMoves.firstOrNull { position.isCastling(it) && (it.to.file > it.from.file) == kingSide }
        }
        val match = PATTERN.matchEntire(san) ?: return null
        val (pieceText, fileText, rankText, targetText, promotionText) = match.destructured
        val type = if (pieceText.isEmpty()) PieceType.PAWN else PieceType.fromLetter(pieceText[0])
        val target = Square.parse(targetText)
        val promotion = promotionText.lastOrNull()?.let(PieceType::fromLetter)
        return position.legalMoves.singleOrNull {
            it.to == target &&
                it.promotion == promotion &&
                position.pieceAt(it.from)?.type == type &&
                !position.isCastling(it) &&
                (fileText.isEmpty() || it.from.fileLetter == fileText[0]) &&
                (rankText.isEmpty() || it.from.rankDigit == rankText[0])
        }
    }

    private val PATTERN = Regex("([KQRBN]?)([a-h]?)([1-8]?)x?([a-h][1-8])(=?[QRBN])?")
}
