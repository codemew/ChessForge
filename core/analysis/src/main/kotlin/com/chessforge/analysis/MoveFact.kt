package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square

/** Something a move plainly does, read off the board. Used to explain moves that win nothing by force. */
sealed interface MoveFact {
    data class Castles(val kingSide: Boolean) : MoveFact
    data class TakesBack(val type: PieceType, val square: Square) : MoveFact
    data class Takes(val type: PieceType, val square: Square) : MoveFact
    data object GivesCheck : MoveFact

    /** Moves a piece away that was about to be lost. */
    data class Rescues(val type: PieceType, val from: Square) : MoveFact

    /** Protects a piece that was about to be lost. */
    data class Protects(val type: PieceType, val square: Square) : MoveFact

    /** Newly attacks a piece that is worth more or has no protection. */
    data class Attacks(val type: PieceType, val square: Square) : MoveFact
    data class Develops(val type: PieceType) : MoveFact
    data object TakesCentre : MoveFact
    data class OpenFile(val file: Char) : MoveFact

    /** Advances a pawn that no other pawn can stop. */
    data class PushesPassedPawn(val square: Square) : MoveFact
    data object ActivatesKing : MoveFact

    companion object {
        /** In the order a teacher would mention them. */
        fun of(position: Position, move: Move, previous: Capture? = null): List<MoveFact> = buildList {
            val side = position.sideToMove
            val piece = checkNotNull(position.pieceAt(move.from))
            val after = position.play(move)
            if (position.isCastling(move)) add(Castles(kingSide = move.to.file > move.from.file))
            position.captured(move)?.let { add(if (previous?.square == move.to) TakesBack(it, move.to) else Takes(it, move.to)) }
            if (after.isCheck) add(GivesCheck)

            val inDanger = position.passed()?.let(Exchange::looseSquares).orEmpty()
            val stillInDanger = Exchange.looseSquares(after)
            if (move.from in inDanger && move.to !in stillInDanger) add(Rescues(piece.type, move.from))
            for (square in inDanger) {
                if (square != move.from && square !in stillInDanger) add(Protects(position.pieceAt(square)!!.type, square))
            }
            for (target in after.attacks(move.to)) {
                val prey = after.pieceAt(target)?.takeIf { it.side != side && it.type != PieceType.KING } ?: continue
                if (target in position.attacks(move.from) || prey.type == PieceType.PAWN) continue
                val moved = after.pieceAt(move.to)!!.type
                if (move.to in stillInDanger) continue
                if (prey.type.points > moved.points || after.attackers(target, prey.side).isEmpty()) add(Attacks(prey.type, target))
            }
            val home = if (side == Side.WHITE) 0 else 7
            val isMinor = piece.type == PieceType.KNIGHT || piece.type == PieceType.BISHOP
            if (isMinor && move.from.rank == home && move.to.rank != home && Phase.of(position) == Phase.OPENING) add(Develops(piece.type))
            if (piece.type == PieceType.PAWN && move.to.file in 3..4 && move.to.rank in 3..4) add(TakesCentre)
            if (piece.type == PieceType.ROOK && move.from.file != move.to.file && !position.isCapture(move) && after.isOpenFile(move.to.file)) {
                add(OpenFile(move.to.fileLetter))
            }
            if (piece.type == PieceType.PAWN && after.isPassedPawn(move.to)) add(PushesPassedPawn(move.to))
            if (piece.type == PieceType.KING && !position.isCastling(move) && !position.isCheck && Phase.of(position) == Phase.ENDGAME) {
                if (move.to.distanceToCentre < move.from.distanceToCentre) add(ActivatesKing)
            }
        }
    }
}

private val Square.distanceToCentre: Int get() = maxOf(maxOf(3 - file, file - 4), maxOf(3 - rank, rank - 4))

private fun Position.isOpenFile(file: Int): Boolean = pieces.none { (square, piece) -> square.file == file && piece.type == PieceType.PAWN }

internal fun Position.isPassedPawn(square: Square): Boolean {
    val pawn = pieceAt(square)?.takeIf { it.type == PieceType.PAWN } ?: return false
    return pieces.none { (other, piece) ->
        val inFront = if (pawn.side == Side.WHITE) other.rank > square.rank else other.rank < square.rank
        val files = if (piece.side == pawn.side) square.file..square.file else square.file - 1..square.file + 1
        piece.type == PieceType.PAWN && inFront && other.file in files
    }
}

/** Lasting features of a pawn structure, for players who already see the tactics. */
data class Structure(
    val passed: List<Square>,
    val isolated: List<Square>,
    /** Files holding more than one pawn of this side. */
    val doubledFiles: List<Char>,
    val bishopPair: Boolean,
) {
    companion object {
        fun of(position: Position, side: Side): Structure {
            val mine = position.pieces.filterValues { it.side == side }
            val pawns = mine.filterValues { it.type == PieceType.PAWN }.keys
            return Structure(
                passed = pawns.filter(position::isPassedPawn),
                isolated = pawns.filter { pawn -> pawns.none { it.file == pawn.file - 1 || it.file == pawn.file + 1 } },
                doubledFiles = pawns.groupBy { it.fileLetter }.filterValues { it.size > 1 }.keys.sorted(),
                bishopPair = mine.filterValues { it.type == PieceType.BISHOP }.keys.map { it.isLight }.toSet().size == 2,
            )
        }
    }
}
