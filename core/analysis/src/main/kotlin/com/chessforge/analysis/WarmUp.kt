package com.chessforge.analysis

import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.knowledge.Look
import com.chessforge.knowledge.Problem
import com.chessforge.knowledge.Step

/**
 * Questions to answer before looking for a move: what hangs, what is unprotected, where are the checks? Answering them on
 * every move is what keeps people from overlooking things, so this is practised until it needs no reminder.
 */
object WarmUp {

    /** At most [count] questions about [problem]'s position, the ones that say most about it. */
    fun questions(problem: Problem, count: Int): List<Step.Touch> {
        val position = problem.position
        val side = position.sideToMove
        val loose = position.passed()?.let(Exchange::looseSquares).orEmpty().toSet()
        val unprotected = position.pieces.filter { (square, piece) ->
            piece.side != side && piece.type != PieceType.KING && position.attackers(square, piece.side).isEmpty()
        }.keys
        val checks = position.legalMoves.filter { position.play(it).isCheck }.map { it.to }.toSet()
        val all = listOf(
            Look.Checks to checks.takeIf { !position.isCheck },
            Look.Unprotected to unprotected,
            // That nothing hangs is worth knowing too, but not worth asking about every time.
            Look.Loose to loose.takeIf { it.isNotEmpty() || problem.id.hashCode() % 3 == 0 },
        )
        return all.filter { (_, squares) -> squares != null && squares.size <= MOST }.take(count)
            .map { (look, squares) -> Step.Touch("${problem.id}:$look", position, side, "", null, squares!!, null, look) }
    }

    /** More squares than this are tedious to touch, and no question of seeing them. */
    private const val MOST = 5
}
