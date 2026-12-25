package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.engine.EngineException
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerOpponent
import com.chessforge.game.Game
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** What the coach is saying. Each has steps that reveal more, and the player decides whether to go on. */
sealed interface CoachState {
    data object Silent : CoachState

    /** Working out a hint the player asked for. */
    data object Thinking : CoachState

    /** [step] 1 asks a question, 2 shows where to look, 3 explains the best move. */
    data class Hint(val advice: Advice, val step: Int = 1) : CoachState

    /** [step] 1 asks the player to look again, 2 shows what the move allows, 3 explains the better move. */
    data class Warning(val review: MoveReview, val step: Int = 1) : CoachState

    data object Failed : CoachState

    companion object {
        const val LAST_STEP = 3
    }
}

/**
 * Sits beside one game against the computer. Silence is the default: it answers when asked, and interrupts
 * only for the kind of mistake the player chose to hear about.
 *
 * Call it from the thread [scope] dispatches to.
 */
class Coach(
    private val analyst: Analyst,
    private val coaching: Coaching,
    private val side: Side,
    private val scope: CoroutineScope,
    private val log: Log,
) {
    /** Remembers what the coach had to say, so that a player's own finds can be told from guided ones. */
    interface Log {
        /** The player saw [step] of a hint before making move number [ply]. */
        fun hinted(ply: Int, step: Int)

        /** The player was stopped at a mistake. */
        fun warned(review: MoveReview)
    }

    private val mutableState = MutableStateFlow<CoachState>(CoachState.Silent)
    val state: StateFlow<CoachState> = mutableState.asStateFlow()

    private var game: Game? = null
    private var preparation: Job? = null
    private var question: Job? = null
    private var decision: CompletableDeferred<Unit>? = null

    /** Moves the player has already decided to stand by. */
    private var settled: List<Move>? = null

    /** Tells the coach what is on the board. Prepares quietly while the player thinks. */
    fun watch(current: Game) {
        if (current == game) return
        game = current
        question?.cancel()
        if (state.value !is CoachState.Warning) mutableState.value = CoachState.Silent
        prepare()
    }

    /** Call when the player comes back to the board. */
    fun resume() = prepare()

    /** Stops all thinking while nobody is watching. */
    fun pause() {
        preparation?.cancel()
        question?.cancel()
        if (state.value == CoachState.Thinking) mutableState.value = CoachState.Silent
    }

    private fun prepare() {
        val current = game?.takeIf(::isPlayersTurn)
        // Once the player has moved, judging the move needs exactly what is still being worked out.
        if (current == null && coaching >= Coaching.MISTAKES && game?.isOver == false) return
        preparation?.cancel()
        if (current == null) return
        preparation = scope.launch {
            try {
                analyst.evaluate(current.start, current.moves, Effort.LIVE)
            } catch (_: EngineException) {
                // Reported if the player asks.
            }
        }
    }

    private fun isPlayersTurn(game: Game) = coaching != Coaching.OFF && !game.isOver && game.sideToMove == side

    /** Asks for a hint, or for the next step of what is being shown. */
    fun ask() {
        when (val current = state.value) {
            is CoachState.Hint -> if (current.step < CoachState.LAST_STEP) show(current.copy(step = current.step + 1))
            is CoachState.Warning -> if (current.step < CoachState.LAST_STEP) mutableState.value = current.copy(step = current.step + 1)
            CoachState.Thinking -> Unit
            CoachState.Silent, CoachState.Failed -> startHint()
        }
    }

    private fun startHint() {
        val current = game?.takeIf(::isPlayersTurn) ?: return
        mutableState.value = CoachState.Thinking
        question = scope.launch {
            try {
                show(CoachState.Hint(analyst.advise(current)))
            } catch (_: EngineException) {
                mutableState.value = CoachState.Failed
            }
        }
    }

    private fun show(hint: CoachState.Hint) {
        mutableState.value = hint
        log.hinted((game?.plies?.size ?: 0) + 1, hint.step)
    }

    /** Ends what the coach is saying. After a warning, this means playing on. */
    fun dismiss() {
        question?.cancel()
        mutableState.value = CoachState.Silent
        decision?.complete(Unit)
    }

    /** [opponent], made to wait when the player has just made a mistake worth a second look. */
    fun beside(opponent: ComputerOpponent) = ComputerOpponent { game, level ->
        if (coaching >= Coaching.MISTAKES) giveSecondThought(game)
        opponent.decide(game, level)
    }

    private suspend fun giveSecondThought(game: Game) {
        val last = game.plies.lastOrNull()?.takeIf { it.before.sideToMove == side } ?: return
        if (game.moves == settled || last.before.legalMoves.size == 1) return
        preparation?.join()
        val review = try {
            analyst.review(game, game.plies.size, Effort.LIVE)
        } catch (_: EngineException) {
            return // The computer will ask the same engine next and report the failure.
        }
        if (review.quality < if (coaching == Coaching.EVERYTHING) Quality.INACCURACY else Quality.MISTAKE) return
        val decided = CompletableDeferred<Unit>()
        decision = decided
        mutableState.value = CoachState.Warning(review)
        log.warned(review)
        try {
            decided.await()
            settled = game.moves
        } finally {
            // Also reached when the move is taken back, which cancels the computer's turn.
            decision = null
            if (state.value is CoachState.Warning) mutableState.value = CoachState.Silent
        }
    }
}
