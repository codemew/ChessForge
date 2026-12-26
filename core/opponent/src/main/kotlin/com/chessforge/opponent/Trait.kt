package com.chessforge.opponent

import com.chessforge.analysis.Exchange
import com.chessforge.analysis.Phase
import com.chessforge.analysis.Structure
import com.chessforge.analysis.captured
import com.chessforge.analysis.points
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square

/** What a move is like, whatever it is worth. Read off the board, each from 0 for not at all to about 1; some can be negative. */
enum class Trait {
    CHECK,

    /** Exchanges a piece for one of the same worth, or offers to. */
    TRADE,

    /** Wins material by taking. */
    GRAB,

    /** Leaves something to be taken. */
    SACRIFICE,

    /** Turns more pieces on the enemy king. */
    ASSAULT,

    /** A pawn runs at the enemy king. */
    STORM,

    /** Takes attackers off the own king, or castles. */
    SAFETY,

    /** Leaves the other side fewer moves. */
    RESTRICTION,

    /** A pawn takes room in the other half. */
    SPACE,

    /** Attacks something that can be won next. */
    THREAT,

    /** Answers a threat with a threat. */
    COUNTER,

    /** Leaves a trade on the board instead of making it. */
    TENSION,
    DEVELOPMENT,

    /** Gives a piece more squares. */
    ACTIVITY,

    /** Keeps the own pawns together, or spoils the other side's. */
    STRUCTURE,

    /** The king walks towards the middle in the endgame. */
    ACTIVE_KING,
    PASSED_PAWN,
    CASTLING,

    /** The queen comes out before the small pieces. */
    EARLY_QUEEN,
    EDGE_PAWN,

    /** Moves a pawn from in front of the own king. */
    KING_SHIELD,

    /** The natural answers to it are mistakes. Only the engine can tell; see [Bait]. */
    BAIT,
}

/** Reads the traits of moves in [position], where the side to move is choosing. */
internal class Scene(private val position: Position, private val wanted: Set<Trait> = Trait.entries.toSet()) {
    private val side: Side = position.sideToMove
    private val enemy = side.opposite
    private val phase = Phase.of(position)
    private val passed = position.passed()
    private val enemyMoves = passed?.legalMoves?.size
    private val assault = pressure(position, enemy)
    private val danger = pressure(position, side)
    private val targets by lazy { Exchange.looseSquares(position).toSet() }

    /** Own pieces the other side could win now. */
    private val threatened by lazy { passed?.let(Exchange::looseSquares).orEmpty().toSet() }
    private val ownStructure = Structure.of(position, side)
    private val enemyStructure = Structure.of(position, enemy)
    private val evenTrades by lazy { position.legalMoves.filter(::isEvenTrade) }
    private val wantsThreats = Trait.THREAT in wanted || Trait.COUNTER in wanted

    fun traits(move: Move): Map<Trait, Double> = buildMap {
        val piece = checkNotNull(position.pieceAt(move.from))
        val after = position.play(move)
        val taken = position.captured(move)
        val won = if (taken == null || Trait.GRAB !in wanted) 0 else Exchange.gain(position, move)
        fun note(trait: Trait, value: Double) { if (value != 0.0 && trait in wanted) put(trait, value.coerceIn(-1.0, 1.0)) }
        fun note(trait: Trait, applies: Boolean) { if (applies && trait in wanted) put(trait, 1.0) }

        note(Trait.CHECK, after.isCheck)
        note(Trait.GRAB, won.coerceAtLeast(0) / 3.0)
        if (Trait.TRADE in wanted) note(Trait.TRADE, if (move in evenTrades) 0.4 + piece.type.points / 15.0 else if (offersTrade(after, move, piece)) 0.5 else 0.0)
        if (Trait.TENSION in wanted) note(Trait.TENSION, move !in evenTrades && evenTrades.isNotEmpty())

        if (Trait.SACRIFICE in wanted) {
            val offered = after.legalMoves.filter(after::isCapture).map { it.to }.distinct().maxOfOrNull { Exchange.gain(after, it) } ?: 0
            note(Trait.SACRIFICE, (offered - (taken?.points ?: 0)).coerceAtLeast(0) / 3.0)
        }

        note(Trait.ASSAULT, (pressure(after, enemy) - assault) / 4)
        note(Trait.SAFETY, if (position.isCastling(move)) 1.0 else (danger - pressure(after, side)) / 4)
        note(Trait.CASTLING, position.isCastling(move))
        if (enemyMoves != null && !after.isCheck) note(Trait.RESTRICTION, (enemyMoves - after.legalMoves.size) / 8.0)

        val threats = if (!wantsThreats) 0 else after.passed()?.let(Exchange::looseSquares)?.filter { it !in targets }?.sumOf { after.pieceAt(it)!!.type.points } ?: 0
        note(Trait.THREAT, if (after.isCheck) 0.4 else threats / 5.0)
        if (Trait.COUNTER in wanted) note(Trait.COUNTER, threatened.isNotEmpty() && move.from !in threatened && (threats > 0 || after.isCheck || taken != null))

        if (phase == Phase.OPENING) {
            note(Trait.DEVELOPMENT, piece.isSmall && move.from.rank == home && move.to.rank != home)
            note(Trait.EARLY_QUEEN, piece.type == PieceType.QUEEN && taken == null && smallAtHome() > 2)
            note(Trait.EDGE_PAWN, piece.type == PieceType.PAWN && taken == null && (move.from.file == 0 || move.from.file == 7))
        }
        if (piece.type != PieceType.KING && piece.type != PieceType.PAWN) {
            note(Trait.ACTIVITY, (after.attacks(move.to).size - position.attacks(move.from).size) / 7.0)
        }
        if (piece.type == PieceType.PAWN) pawn(move, after, ::note)
        if (piece.type == PieceType.PAWN || taken == PieceType.PAWN) {
            val own = Structure.of(after, side).faults - ownStructure.faults
            val theirs = Structure.of(after, enemy).faults - enemyStructure.faults
            note(Trait.STRUCTURE, (theirs - own) / 2.0)
        }
        if (piece.type == PieceType.KING && phase == Phase.ENDGAME) note(Trait.ACTIVE_KING, (move.from.toCentre - move.to.toCentre).toDouble())
    }

    private fun pawn(move: Move, after: Position, note: (Trait, Double) -> Unit) {
        val rank = move.to.advanced
        val theirs = position.kingSquare(enemy)
        val own = position.kingSquare(side)
        note(Trait.SPACE, if (rank < 3) 0.0 else (rank - 2) / 3.0 * if (move.to.file in 2..5) 1.0 else 0.6)
        val isAtKing = theirs.file !in 3..4 && move.to.file in theirs.file - 1..theirs.file + 1 && theirs.advanced >= 6
        if (isAtKing && rank >= 3) note(Trait.STORM, if (own.file / 4 == theirs.file / 4) 0.6 else 1.0)
        if (move.to in Structure.of(after, side).passed && phase != Phase.OPENING) note(Trait.PASSED_PAWN, rank / 6.0)
        val isShield = phase != Phase.ENDGAME && own.advanced == 0 && own.file !in 3..4 && move.from.advanced == 1 && move.from.file in own.file - 1..own.file + 1
        if (isShield) note(Trait.KING_SHIELD, 1.0)
    }

    private fun isEvenTrade(move: Move): Boolean {
        val taken = position.captured(move) ?: return false
        return taken != PieceType.PAWN && taken.worth == position.pieceAt(move.from)!!.type.worth && Exchange.gain(position, move) == 0
    }

    /** The piece has gone where one of the same worth can take it, and be taken back. */
    private fun offersTrade(after: Position, move: Move, piece: Piece): Boolean {
        if (piece.type == PieceType.PAWN || piece.type == PieceType.KING) return false
        val takers = after.legalMoves.filter { it.to == move.to }
        return takers.any { after.pieceAt(it.from)!!.type.worth == piece.type.worth } && Exchange.gain(after, move.to) == 0
    }

    private fun smallAtHome() = position.pieces.count { (square, piece) -> piece.side == side && piece.isSmall && square.rank == home }

    private val home = if (side == Side.WHITE) 0 else 7
    private val Square.advanced: Int get() = if (side == Side.WHITE) rank else 7 - rank
    private val Square.toCentre: Int get() = maxOf(maxOf(3 - file, file - 4), maxOf(3 - rank, rank - 4))
    private val Structure.faults: Int get() = isolated.size + doubledFiles.size
}

private val Piece.isSmall: Boolean get() = type == PieceType.KNIGHT || type == PieceType.BISHOP

/** Knight and bishop count as the same, and so do two rooks or two queens. */
private val PieceType.worth: Int get() = points

/** How much is aimed at the king of [side] and the squares around it. A queen counts most. */
internal fun pressure(position: Position, side: Side): Double {
    val king = position.kingSquare(side)
    val ring = position.attacks(king) + king
    return position.pieces.filter { it.value.side != side && it.value.type != PieceType.KING }.entries.sumOf { (square, piece) ->
        val aim = position.attacks(square).count { it in ring }.coerceAtMost(2)
        aim * when (piece.type) {
            PieceType.QUEEN -> 1.5
            PieceType.ROOK -> 1.2
            PieceType.PAWN -> 0.5
            else -> 1.0
        }
    }
}
