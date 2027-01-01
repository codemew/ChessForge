package com.chessforge.game

import com.chessforge.chess.IllegalMoveException
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.chess.TerminalState

/** A move that has been played, with everything needed to show or revisit it. */
data class Ply(
    val move: Move,
    val san: String,
    val before: Position,
    val after: Position,
    /** How long the player considered the move, or null when it was not measured. */
    val thinkTimeMillis: Long? = null,
)

/**
 * One game of chess: the single source of truth for the current position, the moves that led to it and
 * whether it is over.
 *
 * Values are immutable. Every change produces a new [Game], so the board, move list, engine and storage
 * can never observe different positions.
 */
class Game private constructor(
    val start: Position,
    val plies: List<Ply>,
    /** Moves taken back and still available to [redo], next one first. */
    val undone: List<Ply>,
    /** An ending chosen by a player, as opposed to one that follows from the position. */
    private val declared: GameResult?,
) {
    val position: Position get() = plies.lastOrNull()?.after ?: start

    val sideToMove: Side get() = position.sideToMove

    val moves: List<Move> get() = plies.map { it.move }

    /** How often the current position has occurred, including now. */
    val repetitions: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val key = position.repetitionKey
        // Nothing before the last capture or pawn move can match.
        val reachable = plies.takeLast(position.halfmoveClock)
        reachable.count { it.before.repetitionKey == key } + 1
    }

    /** Null while the game is in progress. */
    val result: GameResult? by lazy(LazyThreadSafetyMode.PUBLICATION) { declared ?: automaticResult() }

    val isOver: Boolean get() = result != null

    /**
     * The draw a player may claim right now. The rules let the player on move claim, and also the player
     * about to create the position; both amount to offering the claim while the position is on the board.
     */
    val claimableDraw: DrawClaim?
        get() = when {
            isOver -> null
            repetitions >= 3 -> DrawClaim.THREEFOLD_REPETITION
            position.halfmoveClock >= 100 -> DrawClaim.FIFTY_MOVES
            else -> null
        }

    val canUndo: Boolean get() = plies.isNotEmpty() && declared == null
    val canRedo: Boolean get() = undone.isNotEmpty() && declared == null

    /** The game as it stood after [ply] moves. */
    fun upTo(ply: Int): Game = Game(start, plies.take(ply), emptyList(), null)

    /** The position after the first [ply] moves; `positionAt(0)` is the start. */
    fun positionAt(ply: Int): Position = if (ply == 0) start else plies[ply - 1].after

    /**
     * Plays [move]. Any moves that had been taken back are discarded.
     *
     * @throws IllegalMoveException if the move is illegal or the game is over.
     */
    fun play(move: Move, thinkTimeMillis: Long? = null): Game {
        if (isOver || !position.isLegal(move)) throw IllegalMoveException(move, position)
        val before = position
        return Game(start, plies + Ply(move, San.format(before, move), before, before.play(move), thinkTimeMillis), emptyList(), null)
    }

    /** Takes back the last move. Undoing past a checkmate resumes the game. */
    fun undo(): Game {
        check(canUndo) { "Nothing to undo" }
        return Game(start, plies.dropLast(1), listOf(plies.last()) + undone, null)
    }

    fun redo(): Game {
        check(canRedo) { "Nothing to redo" }
        return Game(start, plies + undone.first(), undone.drop(1), null)
    }

    fun resign(side: Side): Game = end(GameResult(side.opposite, EndReason.RESIGNATION))

    fun agreeDraw(): Game = end(GameResult(null, EndReason.AGREEMENT))

    fun claimDraw(): Game {
        val claim = checkNotNull(claimableDraw) { "No draw can be claimed" }
        return end(GameResult(null, claim.reason))
    }

    /** The same moves, with what somebody says about how they ended. What the board says counts more. */
    internal fun concluded(ending: GameResult?): Game = if (automaticResult() != null || ending == declared) this else Game(start, plies, if (ending == null) undone else emptyList(), ending)

    internal fun end(ending: GameResult): Game {
        check(!isOver) { "The game is already over" }
        return Game(start, plies, emptyList(), ending)
    }

    private fun automaticResult(): GameResult? = when (val terminal = position.terminalState) {
        is TerminalState.Checkmate -> GameResult(terminal.winner, EndReason.CHECKMATE)
        TerminalState.Stalemate -> GameResult(null, EndReason.STALEMATE)
        TerminalState.InsufficientMaterial -> GameResult(null, EndReason.INSUFFICIENT_MATERIAL)
        null -> when {
            repetitions >= 5 -> GameResult(null, EndReason.FIVEFOLD_REPETITION)
            position.halfmoveClock >= 150 -> GameResult(null, EndReason.SEVENTY_FIVE_MOVES)
            else -> null
        }
    }

    override fun equals(other: Any?): Boolean =
        other is Game && start == other.start && plies == other.plies && undone == other.undone && declared == other.declared

    override fun hashCode(): Int = 31 * plies.hashCode() + start.hashCode()

    override fun toString(): String = "Game(${plies.joinToString(" ") { it.san }}, result=$result)"

    companion object {
        fun new(start: Position = Position.START): Game = Game(start, emptyList(), emptyList(), null)

        /**
         * Rebuilds a stored game by replaying it, so that a corrupted record is rejected rather than shown.
         *
         * @param thinkTimes one entry for each of [moves], then one for each of [undone].
         * @throws IllegalArgumentException if the record is inconsistent.
         */
        fun restore(
            start: Position,
            moves: List<Move>,
            thinkTimes: List<Long?>,
            undone: List<Move>,
            result: GameResult?,
        ): Game {
            require(thinkTimes.size == moves.size + undone.size) { "Think times do not match the moves" }
            fun Game.replay(next: List<Move>, times: List<Long?>) =
                next.zip(times).fold(this) { game, (move, time) -> game.play(move, time) }
            val played = new(start).replay(moves, thinkTimes)
            val ahead = played.replay(undone, thinkTimes.drop(moves.size)).plies.drop(moves.size)
            val declared = result?.takeIf { played.result == null }
            require(result == null || declared != null || played.result == result) { "Stored result $result contradicts the moves" }
            return Game(start, played.plies, if (declared == null) ahead else emptyList(), declared)
        }
    }
}
