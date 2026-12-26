package com.chessforge.play

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Advice
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.Effort
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.data.Example
import com.chessforge.data.PracticeRepository
import com.chessforge.data.ReviewRepository
import com.chessforge.engine.EngineException
import com.chessforge.game.Game
import com.chessforge.player.Exercise
import com.chessforge.player.Outcome
import com.chessforge.player.queue
import com.chessforge.player.startOfDay
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Where the player is with the position on the board. */
sealed interface PracticeStep {
    /** Thinking about it. */
    data object Finding : PracticeStep

    /** The engine is working out a hint, or whether [tried] is any good. */
    data class Working(val tried: Move?) : PracticeStep

    /** [step] as in [CoachState.Hint]; after the last one there is nothing left to find. */
    data class Hint(val advice: Advice, val step: Int) : PracticeStep
    data class NotYet(val review: MoveReview) : PracticeStep
    data class Solved(val review: MoveReview) : PracticeStep

    /** The engine stopped; [tried] can be asked about again. */
    data class Failed(val tried: Move?) : PracticeStep
}

/** One of the player's own mistakes, set up to be done better. */
@Immutable
data class PracticeUi(
    val number: Int,
    val total: Int,
    val exercise: Exercise,
    /** What was played in the game. */
    val example: Example,
    /** Whether this goes through the decisions of one game. */
    val isOneGame: Boolean = false,
    val step: PracticeStep = PracticeStep.Finding,
) {
    /** The game up to the mistake. */
    val game: Game get() = example.record.game.upTo(exercise.ply - 1)
    val side: Side get() = game.sideToMove

    val tried: Move?
        get() = when (step) {
            is PracticeStep.Working -> step.tried
            is PracticeStep.NotYet -> step.review.move
            is PracticeStep.Solved -> step.review.move
            is PracticeStep.Failed -> step.tried
            else -> null
        }
    val position: Position get() = tried?.let(example.review.position::play) ?: example.review.position
    val lastMove: Move? get() = tried ?: game.plies.lastOrNull()?.move
    val isPlayable: Boolean get() = step == PracticeStep.Finding || step is PracticeStep.Hint && step.step < CoachState.LAST_STEP
    val isDone: Boolean get() = step is PracticeStep.Solved || step is PracticeStep.Hint && step.step == CoachState.LAST_STEP
}

sealed interface PracticeState {
    data object Loading : PracticeState
    data class Ready(val ui: PracticeUi) : PracticeState

    /** Nothing is left for now. [outcomes] is empty if there was nothing to begin with. */
    data class Finished(val outcomes: List<Outcome>, val isOneGame: Boolean = false) : PracticeState
}

/**
 * Goes through the exercises that are due. The list is settled at the start, so a session has an end.
 *
 * @param gameId goes through the decisions that mattered in this game instead, in order.
 * @param ply only the mistake at this move of the game.
 */
class PracticeViewModel(
    private val practice: PracticeRepository,
    private val reviews: ReviewRepository,
    private val analyst: Analyst,
    private val clock: () -> Long,
    private val gameId: String? = null,
    private val ply: Int? = null,
) : ViewModel() {

    private val mutableState = MutableStateFlow<PracticeState>(PracticeState.Loading)
    val state: StateFlow<PracticeState> = mutableState.asStateFlow()

    /** One mistake is only itself, whatever game it comes from. */
    private val isOneGame = gameId != null && ply == null
    private var waiting = emptyList<Exercise>()
    private var total = 0
    private val outcomes = mutableListOf<Outcome>()
    private var work: Job? = null
    private var turning: Job? = null

    /** Whether the player has had help with this exercise, or a try that did not work. */
    private var hadHelp = false

    private val ui: PracticeUi? get() = (state.value as? PracticeState.Ready)?.ui

    init {
        viewModelScope.launch {
            waiting = if (ply != null) practice.exercises.first().filter { it.gameId == gameId && it.ply == ply } else if (gameId != null) reviews.criticalMoments(gameId) else queue(
                practice.exercises.first(),
                practice.attempts.first(),
                reviews.player.first().focus,
                clock(),
                startOfDay(clock()),
            ).take(SESSION)
            total = waiting.size
            advance()
        }
    }

    private suspend fun advance() {
        hadHelp = false
        while (waiting.isNotEmpty()) {
            val exercise = waiting.first()
            waiting = waiting.drop(1)
            // The game may have been deleted in the meantime.
            val example = reviews.example(exercise.gameId, exercise.ply) ?: continue
            mutableState.value = PracticeState.Ready(PracticeUi(total - waiting.size, total, exercise, example, isOneGame = isOneGame))
            prepare()
            return
        }
        mutableState.value = PracticeState.Finished(outcomes.toList(), isOneGame = isOneGame)
    }

    /** Looks at the position while the player does, so that the answer comes at once. */
    private fun prepare() {
        val game = ui?.takeIf { it.isPlayable && work?.isActive != true }?.game ?: return
        work = viewModelScope.launch {
            try {
                analyst.evaluate(game.start, game.moves, Effort.LIVE)
            } catch (_: EngineException) {
                // Reported when an answer is needed.
            }
        }
    }

    fun play(move: Move) {
        val ui = ui?.takeIf { it.isPlayable && it.example.review.position.isLegal(move) } ?: return
        judge(ui, move)
    }

    private fun judge(ui: PracticeUi, move: Move) = ask(ui, move) {
        val was = ui.example.review
        val review = when (move) {
            // Known already. Asking again could end differently, a hair's breadth from the line.
            was.move -> was
            else -> analyst.review(ui.game.play(move), ui.exercise.ply, Effort.LIVE)
        }
        if (review.quality <= Quality.GOOD || move == was.better.moves.first()) {
            finish(ui, if (hadHelp) Outcome.WITH_HELP else Outcome.ALONE)
            PracticeStep.Solved(review)
        } else {
            hadHelp = true
            PracticeStep.NotYet(review)
        }
    }

    fun hint() {
        val ui = ui ?: return
        val shown = ui.step as? PracticeStep.Hint
        when {
            shown == null -> ask(ui, null) {
                val advice = analyst.advise(ui.game)
                hadHelp = true
                PracticeStep.Hint(advice, 1)
            }
            shown.step < CoachState.LAST_STEP -> {
                val next = shown.copy(step = shown.step + 1)
                if (next.step == CoachState.LAST_STEP) finish(ui, Outcome.SHOWN)
                show(ui, next)
            }
        }
    }

    private fun ask(ui: PracticeUi, tried: Move?, answer: suspend () -> PracticeStep) {
        val before = work
        show(ui, PracticeStep.Working(tried))
        work = viewModelScope.launch {
            try {
                before?.join()
                show(ui, answer())
            } catch (_: EngineException) {
                show(ui, PracticeStep.Failed(tried))
            }
        }
    }

    private fun show(ui: PracticeUi, step: PracticeStep) {
        mutableState.value = PracticeState.Ready(ui.copy(step = step))
    }

    private fun finish(ui: PracticeUi, outcome: Outcome) {
        outcomes += outcome
        // Only mistakes of the player come back.
        if (ui.example.review.quality >= Quality.MISTAKE && ui.example.record.mode.ownSide != null) practice.note(ui.exercise, outcome, clock())
    }

    /** Back to the position, after a try that did not work or an engine that stopped. */
    fun tryAgain() {
        val ui = ui ?: return
        val failed = ui.step as? PracticeStep.Failed
        if (failed?.tried != null) judge(ui, failed.tried) else show(ui, PracticeStep.Finding)
    }

    fun next() {
        // A second touch while the next one loads would skip it.
        if (ui?.isDone == true && turning?.isActive != true) turning = viewModelScope.launch { advance() }
    }

    /** The engine only works while someone is watching. */
    fun setVisible(isVisible: Boolean) {
        if (isVisible) {
            prepare()
            return
        }
        work?.cancel()
        ui?.let { if (it.step is PracticeStep.Working) show(it, PracticeStep.Finding) }
    }

    private companion object {
        /** More in one sitting and attention goes before the exercises do. */
        const val SESSION = 10
    }
}
