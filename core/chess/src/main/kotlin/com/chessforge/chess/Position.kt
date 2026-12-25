package com.chessforge.chess

/** Ways a position can end the game by itself, with no player decision involved. */
sealed interface TerminalState {
    data class Checkmate(val winner: Side) : TerminalState
    data object Stalemate : TerminalState
    data object InsufficientMaterial : TerminalState
}

/**
 * An immutable, always-valid chess position and the rules that apply to it.
 *
 * This is the only place in ChessForge that decides whether a move is legal. UI, engine integration
 * and persistence all go through [legalMoves] and [play].
 */
class Position internal constructor(
    private val board: ByteArray,
    val sideToMove: Side,
    val castlingRights: CastlingRights,
    /** Square passed over by the double pawn push just played, whether or not a capture is possible. */
    internal val passedSquare: Square?,
    /** Half-moves since the last capture or pawn move. */
    val halfmoveClock: Int,
    val fullmoveNumber: Int,
) {
    fun pieceAt(square: Square): Piece? = board[square.index].let { if (it == EMPTY) null else Piece.fromOrdinal(it.toInt()) }

    /** All occupied squares, from a1 to h8. */
    val pieces: Map<Square, Piece> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        buildMap { for (square in Square.all) pieceAt(square)?.let { put(square, it) } }
    }

    val isCheck: Boolean by lazy(LazyThreadSafetyMode.PUBLICATION) {
        isAttacked(board, kingIndex(board, sideToMove), sideToMove.opposite)
    }

    /** Every legal move, in a stable order. Empty only on checkmate or stalemate. */
    val legalMoves: List<Move> by lazy(LazyThreadSafetyMode.PUBLICATION) { generateLegalMoves() }

    /** En passant target square, present only when a capture there is actually legal. */
    val enPassantSquare: Square? by lazy(LazyThreadSafetyMode.PUBLICATION) {
        passedSquare?.takeIf { target -> legalMoves.any { it.to == target && isEnPassant(it) } }
    }

    val terminalState: TerminalState? by lazy(LazyThreadSafetyMode.PUBLICATION) {
        when {
            legalMoves.isEmpty() ->
                if (isCheck) TerminalState.Checkmate(sideToMove.opposite) else TerminalState.Stalemate
            hasInsufficientMaterial() -> TerminalState.InsufficientMaterial
            else -> null
        }
    }

    val fen: String by lazy(LazyThreadSafetyMode.PUBLICATION) { Fen.format(this) }

    /**
     * Identity used by the repetition rule (FIDE 9.2.3): same pieces, same side to move, same castling
     * rights and same en passant possibilities. Move counters are deliberately excluded.
     */
    val repetitionKey: String get() = fen.split(' ').take(4).joinToString(" ")

    fun legalMovesFrom(square: Square): List<Move> = legalMoves.filter { it.from == square }

    fun isLegal(move: Move): Boolean = move in legalMoves

    /** Whether [from] to [to] is legal once a promotion piece has been chosen. */
    fun needsPromotion(from: Square, to: Square): Boolean =
        legalMoves.any { it.from == from && it.to == to && it.promotion != null }

    fun isCapture(move: Move): Boolean = pieceAt(move.to) != null || isEnPassant(move)

    fun isEnPassant(move: Move): Boolean =
        move.to == passedSquare && pieceAt(move.from)?.type == PieceType.PAWN && move.from.file != move.to.file

    fun isCastling(move: Move): Boolean =
        pieceAt(move.from)?.type == PieceType.KING && kotlin.math.abs(move.from.file - move.to.file) == 2

    /** Whether any piece of [by] attacks [square], ignoring pins and whose turn it is. */
    fun isAttacked(square: Square, by: Side): Boolean = isAttacked(board, square.index, by)

    /** Where the pieces of [by] stand that attack [square], ignoring pins and whose turn it is. */
    fun attackers(square: Square, by: Side): List<Square> =
        pieces.filter { (from, piece) -> piece.side == by && square in attacks(from) }.keys.toList()

    /**
     * Squares the piece on [from] attacks, ignoring pins. Includes squares held by its own side, which it
     * defends. Empty when nothing stands there.
     */
    fun attacks(from: Square): List<Square> {
        val piece = pieceAt(from) ?: return emptyList()
        return when (piece.type) {
            PieceType.KNIGHT -> KNIGHT_TARGETS[from.index].map(::Square)
            PieceType.KING -> KING_TARGETS[from.index].map(::Square)
            PieceType.PAWN -> {
                val rank = from.rank + if (piece.side == Side.WHITE) 1 else -1
                listOf(from.file - 1, from.file + 1).filter { it in 0..7 && rank in 0..7 }.map { Square.of(it, rank) }
            }
            PieceType.BISHOP -> slides(from, DIAGONALS)
            PieceType.ROOK -> slides(from, ORTHOGONALS)
            PieceType.QUEEN -> slides(from, ALL_DIRECTIONS)
        }
    }

    private fun slides(from: Square, directions: IntArray): List<Square> = buildList {
        for (direction in directions) {
            for (to in RAYS[from.index][direction]) {
                add(Square(to))
                if (board[to] != EMPTY) break
            }
        }
    }

    /**
     * The position if the side to move could skip its turn, which shows what the other side is threatening.
     * Null in check, where the question makes no sense.
     */
    fun passed(): Position? =
        if (isCheck) null else Position(board, sideToMove.opposite, castlingRights, null, halfmoveClock, fullmoveNumber)

    fun kingSquare(side: Side): Square = Square(kingIndex(board, side))

    /** @throws IllegalMoveException if [move] is not legal here. */
    fun play(move: Move): Position {
        if (!isLegal(move)) throw IllegalMoveException(move, this)
        return playUnchecked(move)
    }

    private fun playUnchecked(move: Move): Position {
        val next = board.copyOf()
        applyTo(next, move)

        val moving = Piece.fromOrdinal(board[move.from.index].toInt())
        val isPawnMove = moving.type == PieceType.PAWN
        val doublePush = isPawnMove && kotlin.math.abs(move.from.rank - move.to.rank) == 2

        return Position(
            board = next,
            sideToMove = sideToMove.opposite,
            castlingRights = rightsAfter(move, moving),
            passedSquare = if (doublePush) Square((move.from.index + move.to.index) / 2) else null,
            halfmoveClock = if (isPawnMove || isCapture(move)) 0 else halfmoveClock + 1,
            fullmoveNumber = if (sideToMove == Side.BLACK) fullmoveNumber + 1 else fullmoveNumber,
        )
    }

    private fun rightsAfter(move: Move, moving: Piece): CastlingRights {
        var rights = castlingRights
        if (moving.type == PieceType.KING) rights = rights.without(moving.side)
        // A rook leaving, or being captured on, its home corner ends that side's castling.
        for (square in arrayOf(move.from, move.to)) {
            when (square.index) {
                H1 -> rights = rights.without(Side.WHITE, kingSide = true)
                A1 -> rights = rights.without(Side.WHITE, kingSide = false)
                H8 -> rights = rights.without(Side.BLACK, kingSide = true)
                A8 -> rights = rights.without(Side.BLACK, kingSide = false)
            }
        }
        return rights
    }

    /** Moves the pieces on [target], which must currently equal [board]. */
    private fun applyTo(target: ByteArray, move: Move) {
        val from = move.from.index
        val to = move.to.index
        val moving = Piece.fromOrdinal(target[from].toInt())

        if (isEnPassant(move)) {
            target[Square.of(move.to.file, move.from.rank).index] = EMPTY
        } else if (isCastling(move)) {
            val kingSide = to > from
            val rookFrom = if (kingSide) from + 3 else from - 4
            val rookTo = if (kingSide) from + 1 else from - 1
            target[rookTo] = target[rookFrom]
            target[rookFrom] = EMPTY
        }
        target[to] = move.promotion?.let { Piece.of(moving.side, it).ordinal.toByte() } ?: target[from]
        target[from] = EMPTY
    }

    private fun generateLegalMoves(): List<Move> {
        val moves = ArrayList<Move>(48)
        for (from in 0..63) {
            val code = board[from]
            if (code == EMPTY) continue
            val piece = Piece.fromOrdinal(code.toInt())
            if (piece.side != sideToMove) continue
            when (piece.type) {
                PieceType.PAWN -> addPawnMoves(from, moves)
                PieceType.KNIGHT -> addSteps(from, KNIGHT_TARGETS[from], moves)
                PieceType.KING -> {
                    addSteps(from, KING_TARGETS[from], moves)
                    addCastling(moves)
                }
                PieceType.BISHOP -> addSlides(from, DIAGONALS, moves)
                PieceType.ROOK -> addSlides(from, ORTHOGONALS, moves)
                PieceType.QUEEN -> addSlides(from, ALL_DIRECTIONS, moves)
            }
        }
        val scratch = ByteArray(64)
        return moves.filter { move ->
            board.copyInto(scratch)
            applyTo(scratch, move)
            !isAttacked(scratch, kingIndex(scratch, sideToMove), sideToMove.opposite)
        }
    }

    private fun addPawnMoves(from: Int, moves: MutableList<Move>) {
        val forward = if (sideToMove == Side.WHITE) 8 else -8
        val startRank = if (sideToMove == Side.WHITE) 1 else 6
        val file = from and 7

        val one = from + forward
        if (board[one] == EMPTY) {
            addPawnMove(from, one, moves)
            val two = one + forward
            if (from shr 3 == startRank && board[two] == EMPTY) moves += Move(Square(from), Square(two))
        }
        for (side in intArrayOf(-1, 1)) {
            if (file + side !in 0..7) continue
            val target = one + side
            val occupant = board[target]
            val capturesPiece = occupant != EMPTY && Piece.fromOrdinal(occupant.toInt()).side != sideToMove
            if (capturesPiece || target == passedSquare?.index) addPawnMove(from, target, moves)
        }
    }

    private fun addPawnMove(from: Int, to: Int, moves: MutableList<Move>) {
        val lastRank = if (sideToMove == Side.WHITE) 7 else 0
        if (to shr 3 == lastRank) {
            for (type in PieceType.promotions) moves += Move(Square(from), Square(to), type)
        } else {
            moves += Move(Square(from), Square(to))
        }
    }

    private fun addSteps(from: Int, targets: IntArray, moves: MutableList<Move>) {
        for (to in targets) if (canLandOn(to)) moves += Move(Square(from), Square(to))
    }

    private fun addSlides(from: Int, directions: IntArray, moves: MutableList<Move>) {
        for (direction in directions) {
            for (to in RAYS[from][direction]) {
                if (canLandOn(to)) moves += Move(Square(from), Square(to))
                if (board[to] != EMPTY) break
            }
        }
    }

    private fun canLandOn(target: Int): Boolean {
        val occupant = board[target]
        return occupant == EMPTY || Piece.fromOrdinal(occupant.toInt()).side != sideToMove
    }

    private fun addCastling(moves: MutableList<Move>) {
        val king = if (sideToMove == Side.WHITE) E1 else E8
        val enemy = sideToMove.opposite
        fun clear(vararg squares: Int) = squares.all { board[it] == EMPTY }
        fun safe(vararg squares: Int) = squares.none { isAttacked(board, it, enemy) }

        if (castlingRights.allows(sideToMove, kingSide = true) &&
            clear(king + 1, king + 2) && safe(king, king + 1, king + 2)
        ) {
            moves += Move(Square(king), Square(king + 2))
        }
        // The b-file square must be empty but may be attacked.
        if (castlingRights.allows(sideToMove, kingSide = false) &&
            clear(king - 1, king - 2, king - 3) && safe(king, king - 1, king - 2)
        ) {
            moves += Move(Square(king), Square(king - 2))
        }
    }

    /**
     * True when no sequence of legal moves can lead to checkmate because of the remaining material:
     * bare kings, a single minor piece, or only bishops that all travel on one colour.
     */
    private fun hasInsufficientMaterial(): Boolean {
        var knights = 0
        var lightBishops = 0
        var darkBishops = 0
        for (square in Square.all) {
            when (pieceAt(square)?.type) {
                null, PieceType.KING -> Unit
                PieceType.KNIGHT -> knights++
                PieceType.BISHOP -> if (square.isLight) lightBishops++ else darkBishops++
                else -> return false
            }
        }
        val bishops = lightBishops + darkBishops
        return when {
            knights + bishops <= 1 -> true
            knights > 0 -> false
            else -> lightBishops == 0 || darkBishops == 0
        }
    }

    override fun equals(other: Any?): Boolean =
        other is Position && fen == other.fen

    override fun hashCode(): Int = fen.hashCode()

    override fun toString(): String = fen

    companion object {
        internal const val EMPTY: Byte = -1

        private const val A1 = 0
        private const val E1 = 4
        private const val H1 = 7
        private const val A8 = 56
        private const val E8 = 60
        private const val H8 = 63

        private val FILE_STEP = intArrayOf(1, -1, 0, 0, 1, 1, -1, -1)
        private val RANK_STEP = intArrayOf(0, 0, 1, -1, 1, -1, 1, -1)
        private val ORTHOGONALS = intArrayOf(0, 1, 2, 3)
        private val DIAGONALS = intArrayOf(4, 5, 6, 7)
        private val ALL_DIRECTIONS = intArrayOf(0, 1, 2, 3, 4, 5, 6, 7)

        /** `RAYS[square][direction]`: squares met travelling from `square`, nearest first. */
        private val RAYS: Array<Array<IntArray>> = Array(64) { from ->
            Array(8) { direction ->
                generateSequence(1) { it + 1 }
                    .map { (from and 7) + FILE_STEP[direction] * it to (from shr 3) + RANK_STEP[direction] * it }
                    .takeWhile { (file, rank) -> file in 0..7 && rank in 0..7 }
                    .map { (file, rank) -> rank * 8 + file }
                    .toList().toIntArray()
            }
        }

        private val KING_TARGETS: Array<IntArray> = Array(64) { from ->
            RAYS[from].mapNotNull { it.firstOrNull() }.toIntArray()
        }

        private val KNIGHT_TARGETS: Array<IntArray> = Array(64) { from ->
            listOf(1 to 2, 2 to 1, 2 to -1, 1 to -2, -1 to -2, -2 to -1, -2 to 1, -1 to 2)
                .map { (df, dr) -> (from and 7) + df to (from shr 3) + dr }
                .filter { (file, rank) -> file in 0..7 && rank in 0..7 }
                .map { (file, rank) -> rank * 8 + file }
                .toIntArray()
        }

        /** Declared after the tables above because validating a position uses them. */
        val START: Position = Fen.parse(Fen.START)

        private fun kingIndex(board: ByteArray, side: Side): Int =
            board.indexOf(Piece.of(side, PieceType.KING).ordinal.toByte())

        private fun isAttacked(board: ByteArray, square: Int, by: Side): Boolean {
            val pawn = Piece.of(by, PieceType.PAWN).ordinal.toByte()
            val knight = Piece.of(by, PieceType.KNIGHT).ordinal.toByte()
            val bishop = Piece.of(by, PieceType.BISHOP).ordinal.toByte()
            val rook = Piece.of(by, PieceType.ROOK).ordinal.toByte()
            val queen = Piece.of(by, PieceType.QUEEN).ordinal.toByte()
            val king = Piece.of(by, PieceType.KING).ordinal.toByte()

            for (from in KNIGHT_TARGETS[square]) if (board[from] == knight) return true
            for (from in KING_TARGETS[square]) if (board[from] == king) return true

            // A white pawn attacks upwards, so it stands one rank below the square it attacks.
            val pawnRank = (square shr 3) + if (by == Side.WHITE) -1 else 1
            if (pawnRank in 0..7) {
                val file = square and 7
                if (file > 0 && board[pawnRank * 8 + file - 1] == pawn) return true
                if (file < 7 && board[pawnRank * 8 + file + 1] == pawn) return true
            }
            for (direction in ALL_DIRECTIONS) {
                val slider = if (direction < 4) rook else bishop
                for (from in RAYS[square][direction]) {
                    val occupant = board[from]
                    if (occupant == EMPTY) continue
                    if (occupant == slider || occupant == queen) return true
                    break
                }
            }
            return false
        }
    }
}
