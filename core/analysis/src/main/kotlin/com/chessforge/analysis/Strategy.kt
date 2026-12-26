package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import kotlin.math.abs

/** Advice for quiet moments, the most pressing first. Each holds only where the board plainly shows it. */
enum class Strategy {
    /** Opponent's queen and rooks are on, and the king has no way off the back rank. */
    BACK_RANK,
    CASTLE,

    /** Castling is gone for good and the king stands in the middle. */
    KING_IN_THE_MIDDLE,
    STOP_THE_PASSED_PAWN,
    PUSH_THE_PASSED_PAWN,
    TRADE_WHEN_AHEAD,
    KEEP_PIECES_WHEN_BEHIND,
    KING_JOINS_IN,
    EARLY_QUEEN,
    BRING_OUT_PIECES,
    SAME_PIECE_AGAIN,

    /** A piece that cannot move without giving up the king or something bigger. */
    PINNED,

    /** The kings live on opposite wings. */
    RACE,
    OUTPOST,
    OPEN_FILE,
    SEVENTH_RANK,
    WEAK_PAWN,
    DOUBLED_PAWNS,
    BISHOP_PAIR,
    BAD_BISHOP,
    KNIGHT_ON_THE_RIM,

    /** The pawns in the middle are locked, so play belongs where they point. */
    PAWNS_POINT,
    OPPOSITE_BISHOPS,
    MORE_CENTRE,
}

/** A [Strategy] that fits the board now, and the squares that show why. */
data class Tip(val strategy: Strategy, val squares: List<Square>)

/**
 * What a teacher could say to [side] about this position in general.
 *
 * @param moves the game so far; some advice is about how the pieces got where they are.
 */
fun findTips(position: Position, side: Side, moves: List<Move> = emptyList()): List<Tip> = TipFinder(position, side, moves).find()

private class TipFinder(private val position: Position, private val side: Side, private val moves: List<Move>) {
    private val pieces = position.pieces
    private val phase = Phase.of(position)
    private val king = position.kingSquare(side)
    private val theirKing = position.kingSquare(side.opposite)
    private val home = if (side == Side.WHITE) 0 else 7
    private val forward = if (side == Side.WHITE) 1 else -1
    private val lead = position.material(side) - position.material(side.opposite)

    private fun mine(vararg types: PieceType) = pieces.filter { it.value.side == side && it.value.type in types }.keys.sorted()
    private fun theirs(vararg types: PieceType) = pieces.filter { it.value.side != side && it.value.type in types }.keys.sorted()

    /** 0 on the side's own first rank, 7 on the last. */
    private fun Square.advanced(by: Side) = if (by == Side.WHITE) rank else 7 - rank

    private val minorsAtHome = mine(PieceType.KNIGHT, PieceType.BISHOP).filter { it.rank == home }
    private val heavyTheirs = theirs(PieceType.QUEEN, PieceType.ROOK)
    private val canCastle = position.castlingRights.let { it.allows(side, kingSide = true) || it.allows(side, kingSide = false) }
    private val ownMoves = moves.filterIndexed { index, _ -> (moves.size - index) % 2 == if (position.sideToMove == side) 0 else 1 }

    fun find(): List<Tip> = buildList {
        for (strategy in Strategy.entries) squaresFor(strategy)?.let { add(Tip(strategy, it)) }
    }

    private fun squaresFor(strategy: Strategy): List<Square>? = when (strategy) {
        Strategy.BACK_RANK -> backRank()
        Strategy.CASTLE -> listOf(king).takeIf { canCastle && position.fullmoveNumber >= 6 && phase != Phase.ENDGAME }
        Strategy.KING_IN_THE_MIDDLE -> listOf(king).takeIf {
            !canCastle && king.file in 3..5 && king.advanced(side) <= 1 && phase != Phase.ENDGAME && theirs(PieceType.QUEEN).isNotEmpty() && position.fullmoveNumber >= 6
        }
        Strategy.STOP_THE_PASSED_PAWN -> theirs(PieceType.PAWN).filter { position.isPassedPawn(it) && it.advanced(side.opposite) >= 3 }.ifEmpty { null }
        Strategy.PUSH_THE_PASSED_PAWN -> mine(PieceType.PAWN).filter { position.isPassedPawn(it) && it.advanced(side) >= 3 }.ifEmpty { null }
        Strategy.TRADE_WHEN_AHEAD -> theirs(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT).takeIf { lead >= 3 && it.isNotEmpty() && phase != Phase.OPENING }
        Strategy.KEEP_PIECES_WHEN_BEHIND -> emptyList<Square>().takeIf { lead <= -3 && phase != Phase.OPENING && mine(PieceType.QUEEN, PieceType.ROOK).isNotEmpty() }
        Strategy.KING_JOINS_IN -> listOf(king).takeIf { phase == Phase.ENDGAME && king.advanced(side) <= 1 && theirs(PieceType.QUEEN).isEmpty() && mine(PieceType.PAWN).isNotEmpty() }
        Strategy.EARLY_QUEEN -> mine(PieceType.QUEEN).takeIf {
            phase == Phase.OPENING && position.fullmoveNumber <= 7 && minorsAtHome.size >= 3 && it.size == 1 && it.single() != Square.of(3, home)
        }
        Strategy.BRING_OUT_PIECES -> minorsAtHome.takeIf { phase == Phase.OPENING && position.fullmoveNumber >= 6 && it.size >= 2 }
        Strategy.SAME_PIECE_AGAIN -> samePieceAgain()
        Strategy.PINNED -> mine(PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK).filter { position.pinOf(it) != null }.ifEmpty { null }
        Strategy.RACE -> listOf(king, theirKing).takeIf {
            phase == Phase.MIDDLEGAME && abs(king.file - theirKing.file) >= 4 && king.advanced(side) == 0 && theirKing.advanced(side.opposite) == 0 &&
                king.file !in 3..4 && theirKing.file !in 3..4 && theirs(PieceType.QUEEN).isNotEmpty() && mine(PieceType.QUEEN).isNotEmpty()
        }
        Strategy.OUTPOST -> outposts().ifEmpty { null }
        Strategy.OPEN_FILE -> openFile()
        Strategy.SEVENTH_RANK -> mine(PieceType.ROOK).filter { it.advanced(side) == 6 }.ifEmpty { null }
        Strategy.WEAK_PAWN -> theirs(PieceType.PAWN).takeIf { phase != Phase.OPENING }?.filter { isIsolated(it) && it.file in 2..5 }?.ifEmpty { null }
        Strategy.DOUBLED_PAWNS -> theirs(PieceType.PAWN).takeIf { phase != Phase.OPENING }?.groupBy { it.file }?.values?.firstOrNull { it.size > 1 }
        Strategy.BISHOP_PAIR -> mine(PieceType.BISHOP).takeIf {
            phase != Phase.OPENING && Structure.of(position, side).bishopPair && !Structure.of(position, side.opposite).bishopPair
        }
        Strategy.BAD_BISHOP -> mine(PieceType.BISHOP).singleOrNull()?.let { bishop ->
            val blockers = mine(PieceType.PAWN).filter { it.isLight == bishop.isLight }
            (listOf(bishop) + blockers).takeIf { phase != Phase.OPENING && blockers.size >= 5 }
        }
        Strategy.KNIGHT_ON_THE_RIM -> mine(PieceType.KNIGHT).filter { (it.file == 0 || it.file == 7) && it.rank != home }.ifEmpty { null }
        Strategy.PAWNS_POINT -> lockedCentre()
        Strategy.OPPOSITE_BISHOPS -> oppositeBishops()
        Strategy.MORE_CENTRE -> emptyList<Square>().takeIf {
            phase == Phase.OPENING && position.fullmoveNumber in 4..9 && mine(PieceType.PAWN).none { it.file in 3..4 && it.advanced(side) in 3..4 }
        }
    }

    private fun backRank(): List<Square>? {
        if (phase == Phase.OPENING || king.rank != home || heavyTheirs.isEmpty()) return null
        val steps = position.attacks(king).filter { it.rank != home }
        val isShutIn = steps.isNotEmpty() && steps.all { pieces[it]?.side == side }
        val guards = mine(PieceType.ROOK, PieceType.QUEEN).count { it.rank == home }
        return if (isShutIn && guards <= 1) listOf(king) + steps else null
    }

    /** Moved for the second time or more while others still wait, without having been chased. */
    private fun samePieceAgain(): List<Square>? {
        if (phase != Phase.OPENING || minorsAtHome.size < 2 || position.fullmoveNumber > 9) return null
        val last = ownMoves.lastOrNull() ?: return null
        val type = pieces[last.to]?.takeIf { it.side == side }?.type ?: return null
        val hasMovedBefore = ownMoves.dropLast(1).any { it.to == last.from }
        return listOf(last.to).takeIf { hasMovedBefore && type != PieceType.PAWN && type != PieceType.KING }
    }

    private fun isIsolated(pawn: Square) =
        pieces.none { (square, piece) -> piece.type == PieceType.PAWN && piece.side == pieces[pawn]?.side && abs(square.file - pawn.file) == 1 }

    /** Squares in the other half that a pawn protects and no enemy pawn can ever attack, with a knight able to get there. */
    private fun outposts(): List<Square> {
        if (phase == Phase.OPENING) return emptyList()
        val pawns = theirs(PieceType.PAWN)
        val knights = mine(PieceType.KNIGHT)
        return mine(PieceType.PAWN).flatMap { position.attacks(it) }.distinct().filter { square ->
            square.advanced(side) in 4..5 && square.file in 1..6 &&
                pieces[square].let { it == null || it.side == side && it.type == PieceType.KNIGHT } &&
                pawns.none { abs(it.file - square.file) == 1 && (it.rank - square.rank) * forward > 0 } &&
                knights.any { it == square || square in position.attacks(it) }
        }
    }

    private fun openFile(): List<Square>? {
        val rooks = mine(PieceType.ROOK)
        if (phase == Phase.OPENING || rooks.isEmpty()) return null
        val open = (0..7).filter { file -> pieces.none { it.key.file == file && it.value.type == PieceType.PAWN } }
        // Once a rook stands on one, there is nothing left to say.
        if (open.isEmpty() || rooks.any { it.file in open }) return null
        val file = open.minBy { file -> rooks.minOf { abs(it.file - file) } }
        return listOf(rooks.minBy { abs(it.file - file) }, Square.of(file, home))
    }

    /** Two pawns of each side blocking each other in the middle. */
    private fun lockedCentre(): List<Square>? {
        if (phase == Phase.ENDGAME) return null
        val locked = mine(PieceType.PAWN).filter { pawn ->
            pawn.file in 2..5 && (pawn.rank + forward) in 0..7 && pieces[Square.of(pawn.file, pawn.rank + forward)].let { it?.type == PieceType.PAWN && it.side != side }
        }
        val spearhead = locked.maxByOrNull { it.advanced(side) } ?: return null
        val chain = locked.firstOrNull { abs(it.file - spearhead.file) == 1 && it.advanced(side) == spearhead.advanced(side) - 1 } ?: return null
        return listOf(chain, spearhead).takeIf { spearhead.advanced(side) == 4 }
    }

    private fun oppositeBishops(): List<Square>? {
        if (phase != Phase.ENDGAME) return null
        val others = pieces.filterValues { it.type != PieceType.KING && it.type != PieceType.PAWN }
        if (others.size != 2 || others.values.any { it.type != PieceType.BISHOP }) return null
        val (a, b) = others.keys.toList()
        return listOf(a, b).takeIf { pieces[a]?.side != pieces[b]?.side && a.isLight != b.isLight }
    }
}
