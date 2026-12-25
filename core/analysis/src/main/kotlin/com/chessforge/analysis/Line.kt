package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.chess.TerminalState

/** The capture that led to the first position of a [Line]. Taking back on the same square wins nothing. */
data class Capture(val square: Square, val taken: PieceType)

/**
 * A variation replayed through the rules, read from the point of view of the side that starts it.
 *
 * Everything said about it is counted on the board: which pieces come off, and whether it ends in mate.
 */
class Line(val start: Position, val moves: List<Move>, val previous: Capture? = null) {

    /** One more than [moves]: the position before each move, then the last one. */
    val positions: List<Position> = moves.runningFold(start, Position::play)

    val side: Side get() = start.sideToMove

    val endsInMate: Boolean get() = positions.last().terminalState is TerminalState.Checkmate

    /** What the line wins or loses, or [Haul.NOTHING] if that cannot be said with confidence. */
    val haul: Haul by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val soon = settledPly(NEAR)?.let(::haulAt) ?: return@lazy Haul.NOTHING
        val later = settledPly(FAR)?.let(::haulAt) ?: soon
        // Material that comes back a few moves later was never won.
        when {
            soon.points > 0 && later.points > 0 -> minOf(soon, later, compareBy { it.points })
            soon.points < 0 && later.points < 0 -> maxOf(soon, later, compareBy { it.points })
            else -> Haul.NOTHING
        }
    }

    /** The tactical ideas that make the line work, the most telling one first. */
    val ideas: List<Idea> by lazy(LazyThreadSafetyMode.PUBLICATION) { findIdeas(this) }

    /** How many moves belong to the action. The rest of an engine's line is only one way to go on. */
    val length: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        if (endsInMate) return@lazy moves.size
        val target = haul.points
        if (target == 0) return@lazy 0
        val last = settledPly(NEAR) ?: return@lazy 0
        (1..last).firstOrNull { ply -> (ply..last).all { haulAt(it).points >= target == target > 0 || haulAt(it).points <= target == target < 0 } } ?: last
    }

    private fun settledPly(limit: Int): Int? = (minOf(limit, moves.size) downTo 1).firstOrNull(::isSettled)

    /** Whether no capture is hanging in the air after [ply] moves. The end of the line is counted out instead. */
    private fun isSettled(ply: Int): Boolean {
        val next = moves.getOrNull(ply) ?: return true
        val position = positions[ply]
        return !position.isCheck && !position.isCapture(next) && next.promotion == null
    }

    /** The exchange still open where the line stops, so that a piece about to be retaken is not counted as won. */
    private val closing: List<Pair<Side, PieceType>> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        moves.lastOrNull()?.let { Exchange.captures(positions.last(), it.to) }.orEmpty()
    }

    private fun haulAt(ply: Int): Haul {
        val won = mutableListOf<PieceType>()
        val lost = mutableListOf<PieceType>()
        previous?.let { lost += it.taken }
        var promoted: PieceType? = null
        var bonus = 0
        for (index in 0 until ply) {
            val mine = index % 2 == 0
            positions[index].captured(moves[index])?.let { (if (mine) won else lost) += it }
            moves[index].promotion?.let {
                bonus += (it.points - 1) * if (mine) 1 else -1
                promoted = it
            }
        }
        if (ply == moves.size) for ((by, taken) in closing) (if (by == side) won else lost) += taken
        return Haul.of(won, lost, promoted, bonus)
    }

    private companion object {
        const val NEAR = 9
        const val FAR = 17
    }
}

/** Material won ([points] above zero) or lost, after equal trades have cancelled out. */
data class Haul(val points: Int, val what: What) {

    sealed interface What {
        data object Nothing : What
        data class Piece(val type: PieceType) : What
        data class PieceForPawns(val type: PieceType, val pawns: Int) : What
        data class PieceAndPawns(val type: PieceType, val pawns: Int) : What
        data class Pawns(val count: Int) : What

        /** A rook for a bishop or knight. */
        data object Exchange : What
        data class Promotion(val type: PieceType) : What

        /** A trade too mixed to name, worth [Haul.points] in pawns. */
        data object Mixed : What
    }

    companion object {
        val NOTHING = Haul(0, What.Nothing)

        internal fun of(won: List<PieceType>, lost: List<PieceType>, promoted: PieceType?, bonus: Int): Haul {
            val points = won.sumOf { it.points } - lost.sumOf { it.points } + bonus
            if (points == 0) return NOTHING
            val gained = won.toMutableList()
            val given = lost.toMutableList()
            for (type in won) if (given.remove(type)) gained.remove(type)
            for (type in gained.toList()) {
                val equal = given.firstOrNull { it.points == type.points } ?: continue
                given.remove(equal)
                gained.remove(type)
            }
            // Read a loss as the other side's gain.
            val (more, less) = if (points > 0) gained to given else given to gained
            val single = more.singleOrNull()
            val pieces = more.filter { it != PieceType.PAWN }
            val what = when {
                bonus != 0 -> if (more.isEmpty() && less.isEmpty() && promoted != null) What.Promotion(promoted) else What.Mixed
                less.isEmpty() && more.all { it == PieceType.PAWN } -> What.Pawns(more.size)
                less.isEmpty() && single != null -> What.Piece(single)
                less.isEmpty() && pieces.size == 1 -> What.PieceAndPawns(pieces.single(), more.size - 1)
                single == PieceType.ROOK && less.singleOrNull()?.points == 3 -> What.Exchange
                single != null && less.all { it == PieceType.PAWN } -> What.PieceForPawns(single, less.size)
                else -> What.Mixed
            }
            return Haul(points, what)
        }
    }
}
