package com.chessforge.train

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Effort
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.WinChance
import com.chessforge.analysis.reversed
import com.chessforge.chess.Move
import com.chessforge.chess.TerminalState
import com.chessforge.data.StudyRepository
import com.chessforge.engine.EngineException
import com.chessforge.game.Game
import com.chessforge.knowledge.Endgame
import com.chessforge.player.Outcome
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Where the player is in an endgame. */
sealed interface EndgameStage {
    /** The player's turn. [help] 1 says how it is done, 2 shows the piece, 3 the move. */
    data class Thinking(val help: Int = 0) : EndgameStage

    /** Stockfish looks at the player's move and answers it. */
    data object Answering : EndgameStage

    /** The last move has thrown away what was to be reached. */
    data class Slipped(val reason: Reason) : EndgameStage

    data class Reached(val outcome: Outcome) : EndgameStage
    data object Failed : EndgameStage

    enum class Reason {
        /** The win is gone, or the draw is. */
        THROWN_AWAY,
        STALEMATE,

        /** The same position for the third time, or fifty moves without a capture or a pawn move. */
        NO_PROGRESS,
    }
}

@Immutable
data class EndgameUi(
    val endgame: Endgame,
    val game: Game,
    val stage: EndgameStage = EndgameStage.Thinking(),
    /** The best move, once it has been asked for. */
    val best: Move? = null,
) {
    /** Moves the player has made. */
    val moves: Int get() = (game.plies.size + 1) / 2
    val isPlayable: Boolean get() = stage is EndgameStage.Thinking
}

/** Plays an endgame out against Stockfish at full strength, and says at once when a move gives away what there was. */
class EndgameViewModel(
    endgame: Endgame,
    private val study: StudyRepository,
    private val analyst: Analyst,
) : ViewModel() {

    private val mutableState = MutableStateFlow(EndgameUi(endgame, Game.new(endgame.position)))
    val state: StateFlow<EndgameUi> = mutableState.asStateFlow()

    private var hadHelp = false
    private var isNoted = false
    private var work: Job? = null
    private val ui get() = state.value

    fun play(move: Move) {
        val before = ui
        if (!before.isPlayable || !before.game.position.isLegal(move)) return
        val game = before.game.play(move)
        show(before.copy(game = game, stage = EndgameStage.Answering, best = null))
        answer(before, game, isPromotion = move.promotion != null)
    }

    private fun answer(before: EndgameUi, game: Game, isPromotion: Boolean) {
        work?.cancel()
        work = viewModelScope.launch {
            try {
                val goal = before.endgame.goal
                val result = game.result
                when {
                    result != null && result.winner == before.endgame.side -> return@launch reached()
                    result != null && goal == Endgame.Goal.DRAW -> return@launch reached()
                    result != null -> return@launch slipped(if (game.position.terminalState == TerminalState.Stalemate) EndgameStage.Reason.STALEMATE else EndgameStage.Reason.NO_PROGRESS)
                }
                val after = analyst.evaluate(game.start, game.moves, Effort.LIVE)
                val chance = WinChance.of(after.score.reversed)
                when {
                    if (goal == Endgame.Goal.DRAW) chance < LOST else chance < WON -> return@launch slipped(EndgameStage.Reason.THROWN_AWAY)
                    goal == Endgame.Goal.QUEEN && isPromotion -> return@launch reached()
                    goal == Endgame.Goal.DRAW && (before.moves >= HOLD || game.claimableDraw != null) -> return@launch reached()
                }
                // A moment to follow the pieces by eye.
                delay(PAUSE_MILLIS)
                val answered = game.play(after.lines.first().move)
                when {
                    answered.result?.winner != null -> slipped(EndgameStage.Reason.THROWN_AWAY)
                    answered.isOver || answered.claimableDraw != null -> {
                        show(ui.copy(game = answered))
                        if (goal == Endgame.Goal.DRAW) reached() else slipped(EndgameStage.Reason.NO_PROGRESS)
                    }
                    else -> show(ui.copy(game = answered, stage = EndgameStage.Thinking()))
                }
            } catch (_: EngineException) {
                show(ui.copy(stage = EndgameStage.Failed))
            }
        }
    }

    private fun slipped(reason: EndgameStage.Reason) {
        hadHelp = true
        show(ui.copy(stage = EndgameStage.Slipped(reason)))
    }

    private fun reached() {
        val outcome = if (hadHelp) Outcome.WITH_HELP else Outcome.ALONE
        // Playing on after that is for pleasure.
        if (!isNoted) study.finish(ui.endgame.lesson, listOf(outcome))
        isNoted = true
        show(ui.copy(stage = EndgameStage.Reached(outcome)))
    }

    fun help() {
        val stage = ui.stage as? EndgameStage.Thinking ?: return
        if (stage.help >= 3) return
        hadHelp = true
        if (stage.help == 0) return show(ui.copy(stage = EndgameStage.Thinking(1)))
        val game = ui.game
        work?.cancel()
        work = viewModelScope.launch {
            try {
                val found: Evaluated = analyst.evaluate(game.start, game.moves, Effort.LIVE)
                if (ui.game === game) show(ui.copy(stage = EndgameStage.Thinking(stage.help + 1), best = found.lines.first().move))
            } catch (_: EngineException) {
                show(ui.copy(stage = EndgameStage.Failed))
            }
        }
    }

    /** Takes back the move that went wrong, or asks an engine that had stopped once more. */
    fun tryAgain() {
        val game = ui.game
        when (val stage = ui.stage) {
            is EndgameStage.Slipped -> {
                // After "no progress" Stockfish has moved as well.
                val steps = if (stage.reason == EndgameStage.Reason.NO_PROGRESS && game.sideToMove == ui.endgame.side) 2 else 1
                show(ui.copy(game = game.upTo((game.plies.size - steps).coerceAtLeast(0)), stage = EndgameStage.Thinking(), best = null))
            }
            EndgameStage.Failed ->
                if (game.sideToMove == ui.endgame.side) {
                    show(ui.copy(stage = EndgameStage.Thinking()))
                } else {
                    show(ui.copy(stage = EndgameStage.Answering))
                    answer(ui.copy(game = game.upTo(game.plies.size - 1)), game, isPromotion = game.plies.last().move.promotion != null)
                }
            else -> Unit
        }
    }

    fun startOver() {
        work?.cancel()
        hadHelp = false
        isNoted = false
        show(EndgameUi(ui.endgame, Game.new(ui.endgame.position)))
    }

    private fun show(ui: EndgameUi) {
        mutableState.value = ui
    }

    /** The engine works only while someone is watching. */
    fun setVisible(isVisible: Boolean) {
        val ui = ui
        if (!isVisible) {
            work?.cancel()
        } else if (ui.stage == EndgameStage.Answering) {
            answer(ui.copy(game = ui.game.upTo(ui.game.plies.size - 1)), ui.game, isPromotion = ui.game.plies.last().move.promotion != null)
        }
    }

    private companion object {
        /** Below this chance a win can no longer be called one. The hardest of them, bishop and knight, begins at about 0.7. */
        const val WON = 0.58
        const val LOST = 0.28

        /** Holding out for this many moves shows that somebody knows how. */
        const val HOLD = 20
        const val PAUSE_MILLIS = 500L
    }
}
