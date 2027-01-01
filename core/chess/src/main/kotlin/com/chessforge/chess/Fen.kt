package com.chessforge.chess

class FenException(message: String) : IllegalArgumentException(message)

/** Forsyth-Edwards Notation for standard chess. */
object Fen {
    const val START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    /**
     * Parses and validates [text]. The clock fields may be omitted, as they are in most puzzle sources.
     *
     * @throws FenException if the text is malformed or describes a position that cannot be played.
     */
    fun parse(text: String): Position {
        val fields = text.trim().split(Regex("\\s+"))
        if (fields.size !in 4..6) fail("expected 4 to 6 fields, found ${fields.size}", text)

        val board = parseBoard(fields[0], text)
        val side = when (fields[1]) {
            "w" -> Side.WHITE
            "b" -> Side.BLACK
            else -> fail("side to move must be 'w' or 'b'", text)
        }
        val halfmove = fields.getOrNull(4)?.let { it.toIntOrNull()?.takeIf { n -> n >= 0 } ?: fail("bad halfmove clock", text) } ?: 0
        val fullmove = fields.getOrNull(5)?.let { it.toIntOrNull()?.takeIf { n -> n >= 0 } ?: fail("bad move number", text) } ?: 1

        val position = Position(
            board = board,
            sideToMove = side,
            castlingRights = parseCastling(fields[2], board, text),
            passedSquare = parseEnPassant(fields[3], side, board, text),
            halfmoveClock = halfmove,
            // Some tools write 0 for the first move; the standard starts at 1.
            fullmoveNumber = fullmove.coerceAtLeast(1),
        )
        if (position.isAttacked(position.kingSquare(side.opposite), side)) {
            fail("the side not to move is in check", text)
        }
        return position
    }

    fun parseOrNull(text: String): Position? = try {
        parse(text)
    } catch (_: FenException) {
        null
    }

    /** Why pieces that somebody has put on a board are no position of a game. */
    enum class Fault {
        /** Each side needs one king. */
        KINGS,
        PAWN_ON_LAST_RANK,

        /** More pieces than a game can bring about. Stockfish does not merely refuse them: it stops. */
        TOO_MANY,

        /** The side that has just moved is in check. */
        KING_LEFT_IN_CHECK,
    }

    /** What is wrong with these pieces, or null if they can be played. */
    fun faultOf(pieces: Map<Square, Piece>, sideToMove: Side): Fault? = when {
        Side.entries.any { side -> pieces.values.count { it == Piece.of(side, PieceType.KING) } != 1 } -> Fault.KINGS
        pieces.any { (square, piece) -> piece.type == PieceType.PAWN && square.rank in LAST_RANKS } -> Fault.PAWN_ON_LAST_RANK
        hasTooMany(pieces.values) -> Fault.TOO_MANY
        parseOrNull(write(pieces, sideToMove)) == null -> Fault.KING_LEFT_IN_CHECK
        else -> null
    }

    /** Every piece beyond those of the start has once been a pawn. */
    internal fun hasTooMany(pieces: Collection<Piece>): Boolean = Side.entries.any { side ->
        val own = pieces.filter { it.side == side }.groupingBy { it.type }.eachCount()
        val pawns = own[PieceType.PAWN] ?: 0
        val promoted = FULL_SET.entries.sumOf { (type, count) -> ((own[type] ?: 0) - count).coerceAtLeast(0) }
        pawns + promoted > PAWNS
    }

    /**
     * The position with exactly these pieces, or null if there is a [Fault].
     *
     * @param lost castling that is no longer allowed although king and rook are at [homes], because one of them has moved before.
     */
    fun compose(pieces: Map<Square, Piece>, sideToMove: Side, lost: CastlingRights = CastlingRights.NONE): Position? =
        if (faultOf(pieces, sideToMove) == null) parse(write(pieces, sideToMove, lost)) else null

    /** The castling for which king and rook stand where they began. Nobody can see on the board whether they have moved in between. */
    fun homes(pieces: Map<Square, Piece>): CastlingRights {
        var rights = CastlingRights.NONE
        for (side in Side.entries) {
            val rank = if (side == Side.WHITE) 1 else 8
            fun at(file: Char, type: PieceType) = pieces[Square.parse("$file$rank")] == Piece.of(side, type)
            if (!at('e', PieceType.KING)) continue
            if (at('h', PieceType.ROOK)) rights = rights.with(side, kingSide = true)
            if (at('a', PieceType.ROOK)) rights = rights.with(side, kingSide = false)
        }
        return rights
    }

    private fun write(pieces: Map<Square, Piece>, sideToMove: Side, lost: CastlingRights = CastlingRights.NONE): String {
        val castling = homes(pieces) - lost
        val board = (7 downTo 0).joinToString("/") { rank ->
            (0..7).joinToString("") { file -> pieces[Square.of(file, rank)]?.fenLetter?.toString() ?: "1" }.replace(Regex("1+")) { "${it.value.length}" }
        }
        return "$board ${if (sideToMove == Side.WHITE) "w" else "b"} $castling - 0 1"
    }

    internal fun format(position: Position): String = buildString {
        for (rank in 7 downTo 0) {
            var empty = 0
            for (file in 0..7) {
                val piece = position.pieceAt(Square.of(file, rank))
                if (piece == null) {
                    empty++
                } else {
                    if (empty > 0) append(empty)
                    empty = 0
                    append(piece.fenLetter)
                }
            }
            if (empty > 0) append(empty)
            if (rank > 0) append('/')
        }
        append(if (position.sideToMove == Side.WHITE) " w " else " b ")
        append(position.castlingRights)
        append(' ').append(position.enPassantSquare ?: "-")
        append(' ').append(position.halfmoveClock)
        append(' ').append(position.fullmoveNumber)
    }

    private fun parseBoard(field: String, text: String): ByteArray {
        val ranks = field.split('/')
        if (ranks.size != 8) fail("expected 8 ranks, found ${ranks.size}", text)
        val board = ByteArray(64) { Position.EMPTY }
        ranks.forEachIndexed { row, rankText ->
            val rank = 7 - row
            var file = 0
            for (char in rankText) {
                if (char in '1'..'8') {
                    file += char - '0'
                } else {
                    val piece = Piece.fromFenLetter(char) ?: fail("unknown piece '$char'", text)
                    if (file > 7) fail("rank ${rank + 1} is too long", text)
                    if (piece.type == PieceType.PAWN && (rank == 0 || rank == 7)) fail("pawn on rank ${rank + 1}", text)
                    board[rank * 8 + file] = piece.ordinal.toByte()
                    file++
                }
            }
            if (file != 8) fail("rank ${rank + 1} does not have 8 files", text)
        }
        for (side in Side.entries) {
            val kings = board.count { it == Piece.of(side, PieceType.KING).ordinal.toByte() }
            if (kings != 1) fail("$side must have exactly one king, found $kings", text)
        }
        return board
    }

    private fun parseCastling(field: String, board: ByteArray, text: String): CastlingRights {
        if (field == "-") return CastlingRights.NONE
        var rights = CastlingRights.NONE
        for (char in field) {
            val (side, kingSide) = when (char) {
                'K' -> Side.WHITE to true
                'Q' -> Side.WHITE to false
                'k' -> Side.BLACK to true
                'q' -> Side.BLACK to false
                else -> fail("bad castling field '$field'", text)
            }
            val home = if (side == Side.WHITE) 0 else 56
            val kingAtHome = board[home + 4] == Piece.of(side, PieceType.KING).ordinal.toByte()
            val rookAtHome = board[home + if (kingSide) 7 else 0] == Piece.of(side, PieceType.ROOK).ordinal.toByte()
            if (!kingAtHome || !rookAtHome) fail("castling right '$char' without king and rook at home", text)
            rights = rights.with(side, kingSide)
        }
        return rights
    }

    private fun parseEnPassant(field: String, side: Side, board: ByteArray, text: String): Square? {
        if (field == "-") return null
        val target = Square.parseOrNull(field) ?: fail("bad en passant square '$field'", text)
        val expectedRank = if (side == Side.WHITE) 5 else 2
        val forward = if (side == Side.WHITE) 8 else -8
        val pushedPawn = Piece.of(side.opposite, PieceType.PAWN).ordinal.toByte()
        val consistent = target.rank == expectedRank &&
            board[target.index] == Position.EMPTY &&
            board[target.index + forward] == Position.EMPTY &&
            board[target.index - forward] == pushedPawn
        if (!consistent) fail("en passant square '$field' does not follow a double pawn push", text)
        return target
    }

    private fun fail(reason: String, text: String): Nothing = throw FenException("Invalid FEN ($reason): '$text'")

    private const val PAWNS = 8
    private val LAST_RANKS = listOf(0, 7)
    private val FULL_SET = mapOf(PieceType.QUEEN to 1, PieceType.ROOK to 2, PieceType.BISHOP to 2, PieceType.KNIGHT to 2)
}
