package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.chess.TerminalState
import kotlin.math.abs

/**
 * A tactical pattern found on the board, with the squares that prove it.
 *
 * Each is reported only when the line carries it out: a fork counts when a forked piece is then taken, not
 * when two pieces merely happen to be attacked. [ply] is the index in the line of the move that does it.
 */
sealed interface Idea {
    val ply: Int

    /** A piece that can simply be taken. [undefended] when nothing can take back at all. */
    data class LoosePiece(override val ply: Int, val square: Square, val type: PieceType, val undefended: Boolean) : Idea

    data class Fork(override val ply: Int, val by: Square, val targets: List<Square>) : Idea

    /** The piece on [pinned] cannot leave the line without giving up what stands [behind] it. */
    data class Pin(override val ply: Int, val by: Square, val pinned: Square, val behind: Square) : Idea

    /** The piece on [pinned] seems to guard [guarded], but may not take back there. */
    data class PinnedDefender(override val ply: Int, val by: Square, val pinned: Square, val guarded: Square) : Idea

    data class Skewer(override val ply: Int, val by: Square, val front: Square, val behind: Square) : Idea

    /** Moving a piece away from [opened] lets the one on [by] attack [target]. */
    data class Discovery(override val ply: Int, val opened: Square, val by: Square, val target: Square) : Idea

    data class DoubleCheck(override val ply: Int, val king: Square) : Idea

    /** Taking the piece on [defender] leaves [target] without enough protection. */
    data class RemovedDefender(override val ply: Int, val defender: Square, val target: Square) : Idea

    data class TrappedPiece(override val ply: Int, val square: Square) : Idea

    data class Promotion(override val ply: Int, val square: Square) : Idea

    /** Mate on the first or last rank by a rook or queen, with the king shut in by its own pieces. */
    data class BackRankMate(override val ply: Int, val king: Square) : Idea

    /** Mate by a knight, with every escape square taken by the king's own pieces. */
    data class SmotheredMate(override val ply: Int, val king: Square) : Idea
}

internal fun findIdeas(line: Line): List<Idea> {
    if (line.endsInMate) return matePatterns(line) + checks(line)
    if (line.haul.points <= 0) return emptyList()
    val found = mutableListOf<Idea>()
    val loose = loosePiece(line)
    // If the piece taken at once is the whole gain, nothing cleverer is going on.
    val isEverything = loose != null && loose.type.points >= line.haul.points
    if (isEverything) found += loose
    for (ply in 0 until line.length step 2) {
        checks(line, ply)?.let(found::add)
        fork(line, ply)?.let(found::add)
        skewer(line, ply)?.let(found::add)
        discovery(line, ply)?.let(found::add)
        pinnedDefender(line, ply)?.let(found::add)
        pin(line, ply)?.let(found::add)
        removedDefender(line, ply)?.let(found::add)
        trappedPiece(line, ply)?.let(found::add)
        promotion(line, ply)?.let(found::add)
    }
    // A pawn picked up on the way is not worth a word next to the real point.
    if (loose != null && !isEverything && (found.isEmpty() || loose.type != PieceType.PAWN)) found += loose
    return found
}

private fun loosePiece(line: Line): Idea.LoosePiece? {
    val move = line.moves.first()
    val type = line.start.captured(move) ?: return null
    // Taking back after an equal trade is not finding a loose piece.
    val before = line.previous?.takeIf { it.square == move.to }?.taken?.points ?: 0
    if (Exchange.gain(line.start, move) <= before) return null
    return Idea.LoosePiece(0, move.to, type, line.positions[1].legalMoves.none { it.to == move.to })
}

private fun fork(line: Line, ply: Int): Idea.Fork? {
    val after = line.positions[ply + 1]
    val by = line.moves[ply].to
    val forker = after.pieceAt(by) ?: return null
    val targets = after.attacks(by).filter { target ->
        val piece = after.pieceAt(target)
        piece != null && piece.side != forker.side &&
            (piece.type == PieceType.KING || piece.type.points > forker.type.points || after.attackers(target, piece.side).isEmpty())
    }
    if (targets.size < 2 || targets.all { after.pieceAt(it)?.type == PieceType.PAWN }) return null
    val harvest = nextCaptureBy(line, ply, by)?.to ?: return null
    return if (harvest in targets) Idea.Fork(ply, by, targets.sortedByDescending { after.worth(it) }) else null
}

/** The king counts most: its danger cannot be ignored. */
private fun Position.worth(square: Square): Int = pieceAt(square)?.type?.let { if (it == PieceType.KING) 100 else it.points } ?: 0

/** The next capture by the piece on [from], if it stays there until then. Looks two of its side's moves ahead. */
private fun nextCaptureBy(line: Line, ply: Int, from: Square): Move? {
    for (index in ply + 1..minOf(ply + 4, line.moves.lastIndex)) {
        val move = line.moves[index]
        if ((index - ply) % 2 == 1) {
            if (move.to == from) return null
        } else if (move.from == from) {
            return move.takeIf { line.positions[index].isCapture(it) }
        }
    }
    return null
}

/** The heavier piece steps aside and the one behind it falls. */
private fun skewer(line: Line, ply: Int): Idea.Skewer? {
    val by = line.moves[ply].to
    val dodge = line.moves.getOrNull(ply + 1) ?: return null
    val capture = line.moves.getOrNull(ply + 2)?.takeIf { it.from == by && line.positions[ply + 2].isCapture(it) } ?: return null
    val after = line.positions[ply + 1]
    if (after.pieceAt(by)?.isSlider != true || dodge.from !in between(by, capture.to).orEmpty()) return null
    val front = after.pieceAt(dodge.from) ?: return null
    val behind = after.pieceAt(capture.to)?.takeIf { it.side == front.side } ?: return null
    if (dodge.to == capture.to || after.worth(dodge.from) <= behind.type.points) return null
    return Idea.Skewer(ply, by, dodge.from, capture.to)
}

private fun discovery(line: Line, ply: Int): Idea.Discovery? {
    val move = line.moves[ply]
    val capture = line.moves.getOrNull(ply + 2)?.takeIf { it.from != move.to && line.positions[ply + 2].isCapture(it) } ?: return null
    val after = line.positions[ply + 1]
    if (after.pieceAt(capture.from)?.isSlider != true || after.pieceAt(capture.to)?.side != line.side.opposite) return null
    if (move.from !in between(capture.from, capture.to).orEmpty() || capture.to !in after.attacks(capture.from)) return null
    return Idea.Discovery(ply, move.from, capture.from, capture.to)
}

/** A check from a piece that has not moved, or from two pieces at once. */
private fun checks(line: Line, ply: Int): Idea? {
    val after = line.positions[ply + 1]
    if (!after.isCheck) return null
    val king = after.kingSquare(after.sideToMove)
    val checkers = after.attackers(king, line.side)
    val move = line.moves[ply]
    if (line.positions[ply].isCastling(move)) return null
    return when {
        checkers.size > 1 -> Idea.DoubleCheck(ply, king)
        checkers.single() != move.to -> Idea.Discovery(ply, move.from, checkers.single(), king)
        else -> null
    }
}

private fun checks(line: Line): List<Idea> = (0..line.moves.lastIndex step 2).mapNotNull { checks(line, it) }

/** A pinned piece is attacked and falls because it cannot step out of the line. */
private fun pin(line: Line, ply: Int): Idea.Pin? {
    val after = line.positions[ply + 1]
    val reply = line.moves.getOrNull(ply + 1) ?: return null
    val capture = line.moves.getOrNull(ply + 2)?.takeIf { line.positions[ply + 2].isCapture(it) } ?: return null
    val pinned = after.pieceAt(capture.to) ?: return null
    if (reply.to == capture.to || pinned.side != after.sideToMove || pinned.type == PieceType.PAWN) return null
    val threatened = after.passed() ?: return null
    if (Exchange.gain(threatened, capture.to) <= 0) return null
    val (by, behind) = after.pinOf(capture.to) ?: return null
    return Idea.Pin(ply, by, capture.to, behind)
}

private fun pinnedDefender(line: Line, ply: Int): Idea.PinnedDefender? {
    val move = line.moves[ply]
    if (line.positions[ply].captured(move) == null) return null
    val after = line.positions[ply + 1]
    if (after.isCheck && after.attackers(after.kingSquare(after.sideToMove), line.side).size > 1) return null
    for (defender in after.attackers(move.to, after.sideToMove)) {
        if (after.pieceAt(defender)?.type == PieceType.KING) continue
        val (by, behind) = after.pinOf(defender) ?: continue
        val mayTake = after.legalMoves.any { it.from == defender && it.to == move.to }
        if (!mayTake && after.pieceAt(behind)?.type == PieceType.KING) return Idea.PinnedDefender(ply, by, defender, move.to)
    }
    return null
}

private fun removedDefender(line: Line, ply: Int): Idea.RemovedDefender? {
    val move = line.moves[ply]
    val before = line.positions[ply]
    if (before.captured(move) == null || before.pieceAt(move.to) == null) return null
    val reply = line.moves.getOrNull(ply + 1) ?: return null
    val capture = line.moves.getOrNull(ply + 2)?.takeIf { it.to != move.to } ?: return null
    if (reply.from == capture.to || reply.to == capture.to) return null
    val target = before.pieceAt(capture.to)?.takeIf { it.side != line.side && it.type != PieceType.KING } ?: return null
    if (capture.to !in before.attacks(move.to) || target.type == PieceType.PAWN) return null
    val then = line.positions[ply + 2]
    if (Exchange.gain(before, capture.to) >= Exchange.gain(then, capture.to)) return null
    return Idea.RemovedDefender(ply, move.to, capture.to)
}

/** Attacked, and lost wherever it goes. */
private fun trappedPiece(line: Line, ply: Int): Idea.TrappedPiece? {
    val after = line.positions[ply + 1]
    if (after.isCheck) return null
    val capture = line.moves.getOrNull(ply + 2)?.takeIf { line.positions[ply + 2].isCapture(it) } ?: return null
    val reply = line.moves[ply + 1]
    val square = if (reply.to == capture.to) reply.from else capture.to
    val piece = after.pieceAt(square)?.takeIf { it.side == after.sideToMove } ?: return null
    if (piece.type == PieceType.PAWN || piece.type == PieceType.KING) return null
    val stays = after.passed() ?: return null
    if (after.pinOf(square) != null) return null
    if (Exchange.gain(stays, square) <= 0) return null
    val escapes = after.legalMovesFrom(square).any { move ->
        val taken = after.captured(move)?.points ?: 0
        Exchange.gain(after.play(move), move.to) <= taken
    }
    return if (escapes) null else Idea.TrappedPiece(ply, square)
}

private fun promotion(line: Line, ply: Int): Idea.Promotion? =
    line.moves[ply].takeIf { it.promotion != null }?.let { Idea.Promotion(ply, it.to) }

private fun matePatterns(line: Line): List<Idea> {
    val end = line.positions.last()
    val winner = (end.terminalState as TerminalState.Checkmate).winner
    if (winner != line.side) return emptyList()
    val king = end.kingSquare(winner.opposite)
    val checker = end.attackers(king, winner).singleOrNull() ?: return emptyList()
    val type = end.pieceAt(checker)?.type
    val around = end.attacks(king)
    val homeRank = if (winner == Side.WHITE) 7 else 0
    val ply = line.moves.lastIndex
    return when {
        type == PieceType.KNIGHT && around.all { end.pieceAt(it)?.side == winner.opposite } ->
            listOf(Idea.SmotheredMate(ply, king))
        (type == PieceType.ROOK || type == PieceType.QUEEN) && king.rank == homeRank && checker.rank == homeRank &&
            around.all { it.rank == homeRank || end.pieceAt(it)?.side == winner.opposite && !end.isAttacked(it, winner) } -> listOf(Idea.BackRankMate(ply, king))
        else -> emptyList()
    }
}

private val Piece.isSlider: Boolean
    get() = type == PieceType.BISHOP || type == PieceType.ROOK || type == PieceType.QUEEN

/** The enemy piece pinning [square], and what it is pinned to: the king, or something worth more. */
internal fun Position.pinOf(square: Square): Pair<Square, Square>? {
    val pinned = pieceAt(square) ?: return null
    for (by in attackers(square, pinned.side.opposite)) {
        val pinner = pieceAt(by)?.takeIf { it.isSlider } ?: continue
        val behind = beyond(by, square) ?: continue
        val prize = pieceAt(behind)?.takeIf { it.side == pinned.side } ?: continue
        val matters = prize.type == PieceType.KING || prize.type.points > pinned.type.points &&
            (prize.type.points > pinner.type.points || attackers(behind, prize.side).isEmpty())
        if (matters) return by to behind
    }
    return null
}

/** The first occupied square past [front], looking from [from]. */
private fun Position.beyond(from: Square, front: Square): Square? {
    val file = (front.file - from.file).coerceIn(-1, 1)
    val rank = (front.rank - from.rank).coerceIn(-1, 1)
    return generateSequence(1) { it + 1 }
        .map { front.file + file * it to front.rank + rank * it }
        .takeWhile { (f, r) -> f in 0..7 && r in 0..7 }
        .map { (f, r) -> Square.of(f, r) }
        .firstOrNull { pieceAt(it) != null }
}

/** Squares strictly between two on the same rank, file or diagonal; null when they are not aligned. */
private fun between(a: Square, b: Square): List<Square>? {
    val files = b.file - a.file
    val ranks = b.rank - a.rank
    if (a == b || files != 0 && ranks != 0 && abs(files) != abs(ranks)) return null
    val steps = maxOf(abs(files), abs(ranks))
    return (1 until steps).map { Square.of(a.file + files / steps * it, a.rank + ranks / steps * it) }
}
