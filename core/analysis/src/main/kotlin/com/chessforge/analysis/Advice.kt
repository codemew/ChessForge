package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Square
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score

/** What the other side would do if it could move now. */
class Threat(val line: Line, val mateIn: Int?)

/** The question that points a player at what matters, without giving it away. */
enum class Question {
    IN_CHECK, FIND_THE_WIN, KING_IN_DANGER, THREAT, TAKE_BACK, CASTLE, DEVELOP, CENTRE, KING_ACTIVITY, PAWNS, WORST_PIECE,
}

/** Another candidate move and what it leads to. */
class Alternative(val move: Move, val line: Line, val score: Score, val cost: Double)

/**
 * Everything the coach knows about the player's next move. A hint shows only part of it: first [question],
 * then [threat], [squares] and [candidates], and the move itself last.
 */
class Advice(val evaluated: Evaluated, val previous: Capture?, val threat: Threat?) {
    val position: Position get() = evaluated.position
    val best: EngineLine get() = evaluated.lines.first()
    val line: Line = Line(position, best.moves, previous)
    val facts: List<MoveFact> = MoveFact.of(position, best.move, previous)

    val mateIn: Int? = (best.score as? Score.Mate)?.moves?.takeIf { it > 0 }

    /** The player's pieces that can be taken at a profit. */
    val loose: List<Square> = position.passed()?.let(Exchange::looseSquares).orEmpty()

    val question: Question = when {
        position.isCheck -> Question.IN_CHECK
        mateIn != null || line.haul.points > 0 -> Question.FIND_THE_WIN
        threat?.mateIn != null -> Question.KING_IN_DANGER
        facts.any { it is MoveFact.TakesBack } -> Question.TAKE_BACK
        threat != null -> Question.THREAT
        facts.any { it is MoveFact.Castles } -> Question.CASTLE
        facts.any { it is MoveFact.Develops } -> Question.DEVELOP
        facts.any { it is MoveFact.TakesCentre } -> Question.CENTRE
        facts.any { it is MoveFact.ActivatesKing } -> Question.KING_ACTIVITY
        position.pieceAt(best.move.from)?.type == PieceType.PAWN -> Question.PAWNS
        else -> Question.WORST_PIECE
    }

    /** The other moves the engine looked at, best first. */
    val alternatives: List<Alternative> = evaluated.lines.drop(1).map {
        Alternative(it.move, Line(position, it.moves, previous), it.score, WinChance.of(best.score) - WinChance.of(it.score))
    }

    /** Pieces that have a good move, in board order so that the order says nothing. */
    val candidates: List<Square> =
        (listOf(best.move) + alternatives.filter { it.cost < CLOSE_ENOUGH }.map { it.move }).map { it.from }.distinct().sorted()

    /** Squares worth looking at: what is in danger, or what can be won. */
    val squares: List<Square> = when (question) {
        Question.FIND_THE_WIN -> line.ideas.firstOrNull()?.focus ?: listOf(position.kingSquare(position.sideToMove.opposite)).filter { mateIn != null }
        Question.KING_IN_DANGER -> listOf(position.kingSquare(position.sideToMove))
        Question.THREAT -> (threat?.line?.ideas?.firstOrNull()?.focus.orEmpty() + loose).distinct()
        Question.IN_CHECK -> position.attackers(position.kingSquare(position.sideToMove), position.sideToMove.opposite)
        Question.TAKE_BACK -> listOfNotNull(previous?.square)
        else -> emptyList()
    }.filter { position.pieceAt(it)?.type != null }

    /** Who attacks what can be taken, and who protects it. */
    val attackers: Set<Move> get() = loose.take(MOST_SHOWN).flatMapTo(linkedSetOf()) { square -> position.attackers(square, position.sideToMove.opposite).map { Move(it, square) } }
    val defenders: Set<Move> get() = loose.take(MOST_SHOWN).flatMapTo(linkedSetOf()) { square -> position.attackers(square, position.sideToMove).map { Move(it, square) } }

    private companion object {
        /** More arrows than this and nobody sees any. */
        const val MOST_SHOWN = 2
        const val CLOSE_ENOUGH = 0.03
    }
}

/** The pieces an idea is about, for showing on the board. */
val Idea.focus: List<Square>
    get() = when (this) {
        is Idea.LoosePiece -> listOf(square)
        is Idea.Fork -> targets
        is Idea.Pin -> listOf(pinned, behind)
        is Idea.PinnedDefender -> listOf(pinned, guarded)
        is Idea.Skewer -> listOf(front, behind)
        is Idea.Discovery -> listOf(target)
        is Idea.DoubleCheck -> listOf(king)
        is Idea.RemovedDefender -> listOf(defender, target)
        is Idea.TrappedPiece -> listOf(square)
        is Idea.Promotion -> listOf(square)
        is Idea.BackRankMate -> listOf(king)
        is Idea.SmotheredMate -> listOf(king)
    }
