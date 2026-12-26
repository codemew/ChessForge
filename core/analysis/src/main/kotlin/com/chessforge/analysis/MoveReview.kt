package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.TerminalState
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score

/** A position with the engine's verdict on it. */
class Evaluated(
    val position: Position,
    /** For the side to move. */
    val score: Score,
    /** Best first; empty when the game is over here. */
    val lines: List<EngineLine>,
) {
    companion object {
        /** Scores a finished game by its rules and any other position by its best line. */
        fun of(position: Position, lines: List<EngineLine>): Evaluated = when (position.terminalState) {
            is TerminalState.Checkmate -> Evaluated(position, Score.Mate(0), emptyList())
            TerminalState.Stalemate, TerminalState.InsufficientMaterial -> Evaluated(position, Score.Centipawns(0), emptyList())
            null -> Evaluated(position, lines.first().score, lines)
        }
    }
}

/** Why a move went wrong, as far as the board can prove it. */
enum class Cause {
    ALLOWED_MATE,
    MISSED_MATE,

    /** A piece was left where it can simply be taken. */
    LEFT_LOOSE,

    /** The threat was on the board before the move and the move did nothing about it. */
    OVERLOOKED_THREAT,

    /** The move itself made a tactic possible. */
    ALLOWED_TACTIC,

    /** There was something to win. */
    MISSED_TACTIC,

    /** No material changes hands: development, structure, king safety, the plan. */
    OPENING_CHOICE,
    MIDDLEGAME_CHOICE,
    ENDGAME_CHOICE,
}

/** What one move did, compared with the best one. Everything is seen from the side that moved. */
class MoveReview private constructor(
    /** 1 for the first move of the game. */
    val ply: Int,
    val move: Move,
    val before: Evaluated,
    val after: Evaluated,
    val previous: Capture?,
) {
    val position: Position get() = before.position

    /** The engine's choice and how it would go on. */
    val better: Line by lazy(LazyThreadSafetyMode.PUBLICATION) { Line(position, before.lines.first().moves, previous) }

    /** The move that was played and the best answer to it. */
    val played: Line by lazy(LazyThreadSafetyMode.PUBLICATION) {
        Line(position, listOf(move) + after.lines.firstOrNull()?.moves.orEmpty(), previous)
    }

    /** The best answer, seen from the other side: how the move is punished. */
    val reply: Line by lazy(LazyThreadSafetyMode.PUBLICATION) {
        Line(after.position, after.lines.firstOrNull()?.moves.orEmpty(), position.captured(move)?.let { Capture(move.to, it) })
    }

    val betterScore: Score get() = before.score

    /** Seen from before the move, like [betterScore], so that a move that mates is a mate in one. */
    val playedScore: Score = when (val score = after.score) {
        is Score.Mate -> if (score.moves > 0) Score.Mate(-score.moves) else Score.Mate(1 - score.moves)
        is Score.Centipawns -> score.reversed
    }

    private val isBest = move == before.lines.first().move || after.position.terminalState is TerminalState.Checkmate

    /** Chance to win given away, from 0 to 1. */
    val cost: Double =
        if (isBest) 0.0 else (WinChance.of(betterScore) - WinChance.of(playedScore)).coerceAtLeast(0.0)

    /** There was nothing to choose. */
    val isForced: Boolean get() = position.legalMoves.size == 1

    val quality: Quality = if (isBest || isForced) Quality.BEST else Quality.of(cost)

    val phase: Phase get() = Phase.of(position)

    /** Null unless the move was at least an inaccuracy. */
    val cause: Cause? by lazy(LazyThreadSafetyMode.PUBLICATION) { if (quality < Quality.INACCURACY) null else findCause() }

    /** What the move was careless about, for a mistake that loses nothing at once. Null as well if the board does not plainly show it. */
    val lapse: Lapse? by lazy(LazyThreadSafetyMode.PUBLICATION) { if (cause in QUIET) findLapse(this) else null }

    /** The move began a sequence of forcing moves, and it ends badly: something was counted wrongly. */
    val isMiscounted: Boolean
        get() = (cause == Cause.ALLOWED_TACTIC || cause == Cause.LEFT_LOOSE) && (position.isCapture(move) || after.position.isCheck) && played.length >= 2

    private fun findCause(): Cause {
        val lost = played.haul.points
        val possible = better.haul.points
        return when {
            isMated(playedScore) && !isMated(betterScore) -> Cause.ALLOWED_MATE
            isMating(betterScore) && !isMating(playedScore) -> Cause.MISSED_MATE
            lost < possible && lost < 0 -> when {
                threatWasThere() -> Cause.OVERLOOKED_THREAT
                reply.ideas.firstOrNull().let { it is Idea.LoosePiece && it.ply == 0 } -> Cause.LEFT_LOOSE
                else -> Cause.ALLOWED_TACTIC
            }
            possible > 0 && lost < possible -> Cause.MISSED_TACTIC
            else -> when (phase) {
                Phase.OPENING -> Cause.OPENING_CHOICE
                Phase.MIDDLEGAME -> Cause.MIDDLEGAME_CHOICE
                Phase.ENDGAME -> Cause.ENDGAME_CHOICE
            }
        }
    }

    /** Whether the punishing line would have worked just as well had the player not moved at all. */
    private fun threatWasThere(): Boolean {
        val passed = position.passed() ?: return false
        val needed = reply.moves.take(reply.length)
        if (needed.isEmpty()) return false
        var current = passed
        for (next in needed) {
            if (!current.isLegal(next)) return false
            current = current.play(next)
        }
        return Line(passed, needed).haul.points >= -played.haul.points
    }

    companion object {
        private val QUIET = setOf(Cause.OPENING_CHOICE, Cause.MIDDLEGAME_CHOICE, Cause.ENDGAME_CHOICE)

        /** @throws IllegalArgumentException if the game was already over before the move. */
        fun of(ply: Int, move: Move, before: Evaluated, after: Evaluated, previous: Capture?): MoveReview {
            require(before.lines.isNotEmpty()) { "No move can be judged in ${before.position}" }
            return MoveReview(ply, move, before, after, previous)
        }
    }
}

fun isMating(score: Score) = score is Score.Mate && score.moves > 0
fun isMated(score: Score) = score is Score.Mate && score.moves <= 0
