package com.chessforge.play

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.chess.Move
import com.chessforge.data.GameRepository
import com.chessforge.game.ComputerOpponent
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.GameSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface GameScreenState {
    data object Loading : GameScreenState

    /** The game was deleted or its record is damaged. */
    data object Unavailable : GameScreenState
    data class Ready(val ui: GameUiState) : GameScreenState
}

/** Outlives rotation, folding and resizing, so none of them can interrupt a game or a computer's turn. */
class GameViewModel(
    gameId: String,
    private val games: GameRepository,
    private val opponent: ComputerOpponent,
    private val clock: () -> Long,
) : ViewModel() {

    private data class Viewing(val ply: Int? = null, val flipped: Boolean = false)

    private val mutableState = MutableStateFlow<GameScreenState>(GameScreenState.Loading)
    val state: StateFlow<GameScreenState> = mutableState.asStateFlow()

    private val viewing = MutableStateFlow(Viewing())
    private var session: GameSession? = null
    private var visible = false

    /** The game as it stands, for sharing. */
    val record: GameRecord? get() = session?.state?.value?.record

    init {
        viewModelScope.launch {
            val record = try {
                games.load(gameId)
            } catch (_: IllegalArgumentException) {
                null
            }
            if (record == null) {
                mutableState.value = GameScreenState.Unavailable
                return@launch
            }
            val session = GameSession(
                initial = record,
                opponent = opponent.takeIf { record.mode is GameMode.VersusComputer },
                store = games,
                scope = viewModelScope,
                wallClock = clock,
            )
            this@GameViewModel.session = session
            if (visible) session.resume()
            combine(session.state, viewing, games.saveFailed) { state, viewing, saveFailed ->
                val ply = viewing.ply?.takeIf { it < state.game.plies.size }
                GameScreenState.Ready(GameUiState(state, ply, viewing.flipped, saveFailed))
            }.collect { mutableState.value = it }
        }
    }

    /** Call when the screen becomes visible or hidden. The computer only thinks while someone is watching. */
    fun setVisible(isVisible: Boolean) {
        visible = isVisible
        if (isVisible) session?.resume() else session?.pause()
    }

    fun play(move: Move) = act { play(move) }
    fun undo() = act { undo() }
    fun redo() = act { redo() }
    fun agreeDraw() = act { agreeDraw() }
    fun claimDraw() = act { claimDraw() }
    fun retryComputer() = act { retryComputer() }

    /** The person playing the computer resigns; between two people, whoever is to move does. */
    fun resign() = act {
        val mode = state.value.mode
        resign(if (mode is GameMode.VersusComputer) mode.humanSide else state.value.game.sideToMove)
    }

    fun flipBoard() = viewing.update { it.copy(flipped = !it.flipped) }

    fun view(ply: Int) = viewing.update { it.copy(ply = ply.coerceAtLeast(0)) }

    /** A game nobody has moved in is not worth keeping. */
    override fun onCleared() {
        val record = record ?: return
        if (record.game.plies.isEmpty() && record.game.undone.isEmpty() && !record.game.isOver) games.delete(record.id)
    }

    private inline fun act(action: GameSession.() -> Unit) {
        val session = session ?: return
        viewing.update { it.copy(ply = null) }
        session.action()
    }
}
