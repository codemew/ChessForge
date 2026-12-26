package com.chessforge.analysis

import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import kotlin.math.abs

/** What a quiet mistake was careless about. The most lasting harm comes first. */
enum class Ground {
    /** The right to castle is gone, and the king is still in the middle. */
    CASTLING_LOST,

    /** A pawn has left the king it was guarding. */
    KING_SHIELD,

    /** More of the other side's pieces come to bear on the king. */
    KING_UNDER_FIRE,
    LONELY_PAWN,
    DOUBLED_PAWNS,

    /** The other side gets a pawn that no pawn can stop. */
    THEIR_PASSED_PAWN,

    /** A square no pawn can guard any more, for the other side to settle on. */
    WEAK_SQUARE,
    BISHOP_PAIR,

    /** Time spent on something else while pieces wait at home. */
    DEVELOPMENT,

    /** The pieces end up seeing much less of the board, and the other side's more. */
    PASSIVE_PIECES,
}

/** Why a move was a mistake although it lost nothing at once, and the squares that show it. */
data class Lapse(val ground: Ground, val squares: List<Square>)

/**
 * Compares what the move and the better move did to the lasting things: king, pawns, squares, pieces. Null if the board
 * does not plainly show a difference; then nobody should pretend to know one.
 */
fun findLapse(review: MoveReview): Lapse? = LapseFinder(review).find()

private class LapseFinder(private val review: MoveReview) {
    private val before = review.position
    private val side = before.sideToMove
    private val move = review.move
    private val best = review.better.moves.first()
    private val after = before.play(move)
    private val piece = checkNotNull(before.pieceAt(move.from)).type
    private val phase = review.phase

    /** Where both lines have come to after the same number of moves. Not too far, or they are only guesses. */
    private val reach = minOf(review.played.moves.size, review.better.moves.size, SEEN)
    private val then = review.played.positions[reach]
    private val instead = review.better.positions[reach]
    private val good = MoveFact.of(before, best, review.previous)

    private val hasQueen = before.pieces.values.any { it.side != side && it.type == PieceType.QUEEN }
    private val king = before.kingSquare(side)
    private val home = if (side == Side.WHITE) 0 else 7

    fun find(): Lapse? = Ground.entries.firstNotNullOfOrNull { ground -> squaresFor(ground)?.let { Lapse(ground, it) } }

    private fun squaresFor(ground: Ground): List<Square>? = when (ground) {
        Ground.CASTLING_LOST -> listOf(after.kingSquare(side)).takeIf {
            hasQueen && canCastle(before) && !canCastle(after) && !before.isCastling(move) && (canCastle(before.play(best)) || before.isCastling(best))
        }
        Ground.KING_SHIELD -> listOf(move.to).takeIf {
            hasQueen && piece == PieceType.PAWN && king.rank == home && king.file !in 3..4 && abs(move.from.file - king.file) <= 1 && move.from.rank == homePawns && best.from != move.from
        }
        Ground.KING_UNDER_FIRE -> listOf(king).takeIf { hasQueen && phase != Phase.ENDGAME && fire(then) >= fire(instead) + MORE_FIRE && fire(then) > fire(before) }
        Ground.LONELY_PAWN -> gained { Structure.of(it, side).isolated }
        Ground.DOUBLED_PAWNS -> gained { position -> Structure.of(position, side).doubledFiles.flatMap { file -> pawns(position, side).filter { it.fileLetter == file } } }
        Ground.THEIR_PASSED_PAWN -> gained { Structure.of(it, side.opposite).passed }
        Ground.WEAK_SQUARE -> (holes(after) - holes(before).toSet() - holes(before.play(best)).toSet()).takeIf { piece == PieceType.PAWN && phase != Phase.ENDGAME && it.isNotEmpty() }
        Ground.BISHOP_PAIR -> listOf(move.to).takeIf {
            piece == PieceType.BISHOP && Structure.of(before, side).bishopPair && !Structure.of(then, side).bishopPair && Structure.of(instead, side).bishopPair
        }
        Ground.DEVELOPMENT -> before.pieces.filter { (square, piece) -> piece.side == side && square.rank == home && (piece.type == PieceType.KNIGHT || piece.type == PieceType.BISHOP) }.keys.sorted()
            .takeIf { phase == Phase.OPENING && it.size >= 2 && good.any { fact -> fact is MoveFact.Develops } && wastesTime() }
        Ground.PASSIVE_PIECES -> roaming(then).minByOrNull { then.attacks(it).size }?.let(::listOf).takeIf { activity(instead) - activity(then) >= MUCH_LESS }
    }?.ifEmpty { null }

    private val homePawns get() = if (side == Side.WHITE) 1 else 6
    private fun canCastle(position: Position) = position.castlingRights.let { it.allows(side, kingSide = true) || it.allows(side, kingSide = false) }
    private fun pawns(position: Position, of: Side) = position.pieces.filterValues { it.side == of && it.type == PieceType.PAWN }.keys

    /** What there is more of than before, and would not be after the better move. */
    private fun gained(count: (Position) -> List<Square>): List<Square>? {
        val now = count(then)
        return (now - count(before).toSet()).takeIf { now.size > count(before).size && now.size > count(instead).size && it.isNotEmpty() }
    }

    /** In the own half, attacked by the other side, and out of reach of every pawn for good. */
    private fun holes(position: Position): List<Square> {
        val own = pawns(position, side)
        val forward = if (side == Side.WHITE) 1 else -1
        return (2..5).flatMap { file -> (2..3).map { Square.of(file, if (side == Side.WHITE) it else 7 - it) } }.filter { square ->
            own.none { abs(it.file - square.file) == 1 && (square.rank - it.rank) * forward > 0 } && position.pieceAt(square)?.side != side &&
                position.attackers(square, side.opposite).isNotEmpty()
        }
    }

    /** How often the other side's pieces reach the squares around the king. */
    private fun fire(position: Position): Int {
        val king = position.kingSquare(side)
        return (position.attacks(king) + king).sumOf { square -> position.attackers(square, side.opposite).size }
    }

    private fun roaming(position: Position) = position.pieces.filter { (_, piece) -> piece.side == side && piece.type in ROAMING }.keys

    /** How many squares the pieces of this side reach, less those of the other side. */
    private fun activity(position: Position): Int =
        position.pieces.entries.filter { it.value.type in ROAMING }.sumOf { (square, piece) -> if (piece.side == side) position.attacks(square).size else -position.attacks(square).size }

    /** Neither brings out a piece nor does anything for the middle. */
    private fun wastesTime(): Boolean = when (piece) {
        PieceType.PAWN -> move.from.file !in 2..5
        PieceType.KNIGHT, PieceType.BISHOP -> move.from.rank != home
        else -> !before.isCastling(move)
    } && !before.isCapture(move) && !after.isCheck

    private companion object {
        const val SEEN = 6

        /** Squares reached by all pieces together, counted against the other side's. */
        const val MUCH_LESS = 16
        const val MORE_FIRE = 3
        val ROAMING = setOf(PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK, PieceType.QUEEN)
    }
}
