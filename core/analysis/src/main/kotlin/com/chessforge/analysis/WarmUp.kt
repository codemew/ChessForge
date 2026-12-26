package com.chessforge.analysis

import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.knowledge.Look
import com.chessforge.knowledge.Problem
import com.chessforge.knowledge.Step
import kotlin.math.abs

/**
 * Questions to answer before looking for a move: what hangs, what could be taken, how does an exchange end, which square is
 * weak, which piece does nothing? Answering them on every move is what keeps people from overlooking things, so this is
 * practised until it needs no reminder. What the other side will answer is asked in a training of its own.
 */
object WarmUp {

    /** At most [count] questions about [problem]'s position. Another problem gets other questions, so that all of them come round. */
    fun questions(problem: Problem, count: Int): List<Step.Touch> {
        val position = problem.position
        val all = answers(position, problem.id.hashCode()).filter { (_, squares) -> squares.size <= MOST }
        if (all.isEmpty()) return emptyList()
        val first = problem.id.hashCode().mod(all.size)
        return (all.drop(first) + all.take(first)).take(count).map { (look, squares) -> Step.Touch("${problem.id}:$look", position, position.sideToMove, "", null, squares, null, look) }
    }

    /** Every question that makes sense in [position], with its answer. */
    internal fun answers(position: Position, seed: Int): List<Pair<Look, Set<Square>>> {
        val side = position.sideToMove
        val own = position.pieces.filterValues { it.side == side }
        return buildList {
            if (!position.isCheck) add(Look.Checks to position.legalMoves.filter { position.play(it).isCheck }.map { it.to }.toSet())
            val forcing = position.legalMoves.filter { position.isCapture(it) || position.play(it).isCheck }.map { it.from }.toSet()
            if (forcing.isNotEmpty()) add(Look.Forcing to forcing)
            // That nothing hangs is worth knowing too, but not worth asking about every time.
            val loose = position.passed()?.let(Exchange::looseSquares).orEmpty().toSet()
            if (loose.isNotEmpty() || seed % 3 == 0) add(Look.Loose to loose)
            add(Look.Unprotected to position.pieces.filter { (square, piece) -> piece.side != side && piece.type != PieceType.KING && position.attackers(square, piece.side).isEmpty() }.keys)
            exchange(position)?.let(::add)
            if (Phase.of(position) != Phase.ENDGAME) weak(position, side).takeIf { it.isNotEmpty() }?.let { add(Look.Weak to it) }
            // A pawn or a king has no reason to see much.
            val seen = own.filterValues { it.type != PieceType.PAWN && it.type != PieceType.KING }.keys.associateWith { position.attacks(it).size }
            val least = seen.values.minOrNull()
            if (seen.size >= 3 && Phase.of(position) != Phase.OPENING) seen.filterValues { it == least }.keys.takeIf { it.size == 1 }?.let { add(Look.Idle to it) }
        }
    }

    /** A square on which both sides can take, and the piece to begin with. Whether it is worth it is counted to the end. */
    private fun exchange(position: Position): Pair<Look, Set<Square>>? {
        val side = position.sideToMove
        if (position.isCheck) return null
        val square = position.pieces.filter { (square, piece) -> piece.side != side && piece.type != PieceType.KING && position.attackers(square, piece.side).isNotEmpty() }.keys
            .filter { target -> position.legalMoves.count { it.to == target } >= 2 }.maxByOrNull { position.attackers(it, side).size + position.attackers(it, side.opposite).size } ?: return null
        val takes = position.legalMoves.filter { it.to == square && it.promotion == null }
        val best = takes.maxOfOrNull { Exchange.gain(position, it) } ?: return null
        val right = if (best <= 0) emptySet() else takes.filter { Exchange.gain(position, it) == best }.map { it.from }.toSet()
        return Look.Exchange(square) to right
    }

    private fun weak(position: Position, side: Side): Set<Square> {
        val pawns = position.pieces.filterValues { it.side == side && it.type == PieceType.PAWN }.keys
        val forward = if (side == Side.WHITE) 1 else -1
        return (2..5).flatMap { file -> (2..3).map { Square.of(file, if (side == Side.WHITE) it else 7 - it) } }
            .filterTo(mutableSetOf()) { square -> pawns.none { abs(it.file - square.file) == 1 && (square.rank - it.rank) * forward > 0 } }
    }

    /** More squares than this are tedious to touch, and no question of seeing them. */
    private const val MOST = 5
}
