package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.game.Ply
import kotlin.math.abs

/**
 * What kind of move somebody has just made, as everybody can see it on the board. No engine has a part in this, and nothing
 * here says whether the move was good. The most striking kinds come first.
 *
 * @property isTelling whether naming it says more than the player may have noticed: that something can be won or lost.
 */
enum class Deed(val isTelling: Boolean = false) {
    UNDERPROMOTION,
    PROMOTION,
    DOUBLE_CHECK,
    EN_PASSANT,
    CASTLING,

    /** Leaves something where it can be taken at a profit: a sacrifice, or a slip. */
    OFFER(isTelling = true),

    /** Attacks two pieces at once, each of them worth it. */
    FORK(isTelling = true),
    CHECK,
    QUEENS_OFF,

    /** Takes back what has just been taken. */
    RECAPTURE,

    /** Takes something for nothing. */
    SNATCH,

    /** Takes a piece of the same worth. */
    TRADE,
    CAPTURE,

    /** A pawn is one step from the last rank. */
    ALMOST_A_QUEEN,
    OUT_OF_CHECK,

    /** Takes a piece away from where it could be won. */
    ESCAPE,

    /** Attacks something that is worth more or has no protection. */
    ATTACK(isTelling = true),
    SEVENTH_RANK,

    /** A knight settles in the other half, where no pawn can chase it away. */
    OUTPOST,
    KING_JOINS_IN,

    /** The king leaves home, or gives up castling, while there is still a fight on. */
    KING_WALK,
    EARLY_QUEEN,
    FIANCHETTO,
    DEVELOPMENT,
    KNIGHT_ON_THE_RIM,

    /** A pawn gets far into the other half. */
    PAWN_MARCH,
    CENTRE,
    OPEN_FILE,

    /** The piece that has moved last moves again. */
    SAME_PIECE,
    RETREAT;

    companion object {
        /** Everything that the last of [plies] is, the most striking first. Empty for a move with nothing special about it. */
        fun of(plies: List<Ply>): List<Deed> {
            val last = plies.lastOrNull() ?: return emptyList()
            return Witness(last.before, last.move, last.after, plies.getOrNull(plies.size - 2), plies.getOrNull(plies.size - 3)?.move).deeds()
        }

        /** The same for a line that is not a game. */
        fun of(start: Position, moves: List<Move>): List<Deed> {
            if (moves.isEmpty()) return emptyList()
            // Three moves are all that matters.
            val from = (moves.size - 3).coerceAtLeast(0)
            var position = moves.take(from).fold(start, Position::play)
            return of(moves.drop(from).map { move -> Ply(move, "", position, position.play(move)).also { position = it.after } })
        }
    }
}

private class Witness(private val before: Position, private val move: Move, private val after: Position, private val answered: Ply?, private val own: Move?) {
    private val side = before.sideToMove
    private val piece = checkNotNull(before.pieceAt(move.from)).type
    private val taken = before.captured(move)
    private val isCapture = before.isCapture(move)
    private val phase = Phase.of(before)
    private val from = move.from.advanced
    private val to = move.to.advanced

    /** What the other side could have won, had nothing been done about it. */
    private val inDanger by lazy { before.passed()?.let(Exchange::looseSquares).orEmpty() }

    /** What the other side can win now by taking the piece that has moved. */
    private val offered by lazy { Exchange.gain(after, move.to) }

    fun deeds(): List<Deed> = Deed.entries.filter(::fits)

    private fun fits(deed: Deed): Boolean = when (deed) {
        Deed.UNDERPROMOTION -> move.promotion != null && move.promotion != PieceType.QUEEN
        Deed.PROMOTION -> move.promotion == PieceType.QUEEN
        Deed.DOUBLE_CHECK -> after.isCheck && after.attackers(after.kingSquare(side.opposite), side).size > 1
        Deed.EN_PASSANT -> isCapture && piece == PieceType.PAWN && before.pieceAt(move.to) == null
        Deed.CASTLING -> before.isCastling(move)
        Deed.OFFER -> piece != PieceType.KING && offered - (taken?.points ?: 0) >= 2
        Deed.FORK -> piece != PieceType.KING && offered == 0 && targets().size >= 2
        Deed.CHECK -> after.isCheck
        Deed.QUEENS_OFF -> taken == PieceType.QUEEN && after.pieces.values.none { it.type == PieceType.QUEEN }
        Deed.RECAPTURE -> takesBack
        Deed.SNATCH -> isCapture && !takesBack && offered == 0
        Deed.TRADE -> isCapture && taken != PieceType.PAWN && taken?.points == piece.points
        Deed.CAPTURE -> isCapture
        Deed.ALMOST_A_QUEEN -> piece == PieceType.PAWN && to == 6
        Deed.OUT_OF_CHECK -> before.isCheck
        Deed.ESCAPE -> move.from in inDanger && offered == 0
        Deed.ATTACK -> piece != PieceType.KING && offered == 0 && targets().isNotEmpty()
        Deed.SEVENTH_RANK -> piece == PieceType.ROOK && to == 6 && from != 6
        Deed.OUTPOST -> piece == PieceType.KNIGHT && to in 4..5 && move.to.file in 1..6 && after.isSafeFromPawns(move.to)
        Deed.KING_JOINS_IN -> piece == PieceType.KING && phase == Phase.ENDGAME && move.to.fromCentre < move.from.fromCentre
        Deed.KING_WALK -> piece == PieceType.KING && phase != Phase.ENDGAME && (to > 0 || before.canCastle)
        Deed.EARLY_QUEEN -> piece == PieceType.QUEEN && phase == Phase.OPENING && before.minorsAtHome >= 3
        Deed.FIANCHETTO -> piece == PieceType.BISHOP && from == 0 && to == 1 && (move.to.file == 1 || move.to.file == 6)
        Deed.DEVELOPMENT -> isMinor && from == 0 && to > 0 && phase == Phase.OPENING && move.to.file in 1..6
        Deed.KNIGHT_ON_THE_RIM -> piece == PieceType.KNIGHT && (move.to.file == 0 || move.to.file == 7)
        Deed.PAWN_MARCH -> piece == PieceType.PAWN && to >= 4
        Deed.CENTRE -> piece == PieceType.PAWN && phase == Phase.OPENING && move.to.file in 3..4 && to == 3
        Deed.OPEN_FILE -> piece == PieceType.ROOK && move.from.file != move.to.file && after.pieces.none { it.key.file == move.to.file && it.value.type == PieceType.PAWN }
        Deed.SAME_PIECE -> own?.to == move.from
        Deed.RETREAT -> piece != PieceType.PAWN && piece != PieceType.KING && to < from
    }

    private val takesBack: Boolean get() = isCapture && answered != null && answered.move.to == move.to && answered.before.isCapture(answered.move)
    private val isMinor get() = piece == PieceType.KNIGHT || piece == PieceType.BISHOP

    /** Pieces the moved one attacks that are worth more than it, or that nobody protects. The king counts as well. */
    private fun targets(): List<Square> {
        val now = after.pieceAt(move.to)!!.type
        return after.attacks(move.to).filter { square ->
            val prey = after.pieceAt(square)?.takeIf { it.side != side && it.type != PieceType.PAWN } ?: return@filter false
            val isNew = before.pieceAt(move.from)?.type != now || square !in before.attacks(move.from)
            isNew && (prey.type == PieceType.KING || prey.type.points > now.points || after.attackers(square, prey.side).isEmpty())
        }
    }

    private fun Position.isSafeFromPawns(square: Square): Boolean = pieces.none { (other, piece) ->
        piece.type == PieceType.PAWN && piece.side != side && abs(other.file - square.file) == 1 && if (side == Side.WHITE) other.rank > square.rank else other.rank < square.rank
    }

    private val Position.minorsAtHome: Int
        get() = pieces.count { (square, piece) -> piece.side == side && (piece.type == PieceType.KNIGHT || piece.type == PieceType.BISHOP) && square.advanced == 0 }

    private val Position.canCastle: Boolean get() = castlingRights.allows(side, kingSide = true) || castlingRights.allows(side, kingSide = false)

    /** 0 on the first rank of whoever moves, 7 on the last. */
    private val Square.advanced: Int get() = if (side == Side.WHITE) rank else 7 - rank
    private val Square.fromCentre: Int get() = maxOf(maxOf(3 - file, file - 4), maxOf(3 - rank, rank - 4))
}
