package com.chessforge.game

import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.engine.EngineException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.ComparableTimeMark
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

enum class ComputerStatus { IDLE, THINKING, FAILED }

data class SessionState(val record: GameRecord, val computer: ComputerStatus = ComputerStatus.IDLE) {
    val game: Game get() = record.game
    val mode: GameMode get() = record.mode

    private val humanSide: Side? get() = (mode as? GameMode.VersusComputer)?.humanSide

    /** Whether a person may move right now. */
    val acceptsMoves: Boolean get() = !game.isOver && (humanSide == null || game.sideToMove == humanSide)

    val canUndo: Boolean
        get() = game.canUndo && when (val mode = mode) {
            is GameMode.TwoPlayers -> true
            is GameMode.VersusComputer -> mode.takebacksAllowed && game.plies.any { it.before.sideToMove == mode.humanSide }
        }

    val canRedo: Boolean get() = game.canRedo
}

fun interface GameStore {
    /** Queues [record] for storage and returns at once. Later calls for the same id win. */
    fun save(record: GameRecord)
}

/**
 * Runs one game: applies players' decisions, asks the computer for its moves and saves after every change.
 *
 * All functions must be called from the single thread that [scope] dispatches to.
 *
 * @param opponent must be null for a two-player game. Such a session has no engine to ask, so it cannot
 *   leak advice to either player.
 */
class GameSession(
    initial: GameRecord,
    private val opponent: ComputerOpponent?,
    private val store: GameStore,
    private val scope: CoroutineScope,
    private val wallClock: () -> Long,
    private val timeSource: TimeSource.WithComparableMarks = TimeSource.Monotonic,
    /** Shortest pause before a computer move, so that it can be followed by eye. */
    private val minimumReply: Duration = 600.milliseconds,
) {
    private val mutableState = MutableStateFlow(SessionState(initial))
    val state: StateFlow<SessionState> = mutableState.asStateFlow()

    private var search: Job? = null
    private var active = false
    private var turnStarted: ComparableTimeMark = timeSource.markNow()
    private var thinkTimeBeforePause = Duration.ZERO

    init {
        require((initial.mode is GameMode.VersusComputer) == (opponent != null)) {
            "A computer opponent belongs to computer games, and only to them"
        }
    }

    /** Starts or continues play. Until this is called the computer does not think. */
    fun resume() {
        if (active) return
        active = true
        turnStarted = timeSource.markNow()
        askComputer()
    }

    /** Stops the computer and the think-time measurement while nobody is looking at the board. */
    fun pause() {
        if (!active) return
        active = false
        thinkTimeBeforePause += turnStarted.elapsedNow()
        stopComputer()
    }

    /** Plays a person's move. Returns false, changing nothing, if it is not their turn or not legal. */
    fun play(move: Move): Boolean {
        val current = state.value
        if (!current.acceptsMoves || !current.game.position.isLegal(move)) return false
        val thinkTime = thinkTimeBeforePause + if (active) turnStarted.elapsedNow() else Duration.ZERO
        update(current.game.play(move, thinkTime.inWholeMilliseconds))
        return true
    }

    /** Takes back one move, or in a computer game everything since the player's previous decision. */
    fun undo() {
        val current = state.value
        if (!current.canUndo) return
        var game = current.game
        do {
            val undoneSide = game.plies.last().before.sideToMove
            game = game.undo()
        } while (undoneSide == computerSide)
        update(game)
    }

    fun redo() {
        if (!state.value.canRedo) return
        var game = state.value.game.redo()
        while (game.canRedo && game.sideToMove == computerSide) game = game.redo()
        update(game)
    }

    fun resign(side: Side) {
        val game = state.value.game
        if (!game.isOver && side != computerSide) update(game.resign(side))
    }

    /** Both players agreed. Not available against the computer. */
    fun agreeDraw() {
        val game = state.value.game
        if (!game.isOver && computerSide == null) update(game.agreeDraw())
    }

    fun claimDraw() {
        val current = state.value
        if (current.acceptsMoves && current.game.claimableDraw != null) update(current.game.claimDraw())
    }

    /** Asks the computer again after [ComputerStatus.FAILED]. */
    fun retryComputer() = askComputer()

    private val computerSide: Side? get() = (state.value.mode as? GameMode.VersusComputer)?.humanSide?.opposite

    private fun update(game: Game) {
        stopComputer()
        val record = state.value.record.copy(game = game, updatedAtMillis = wallClock())
        mutableState.value = SessionState(record)
        turnStarted = timeSource.markNow()
        thinkTimeBeforePause = Duration.ZERO
        store.save(record)
        askComputer()
    }

    private fun stopComputer() {
        search?.cancel()
        search = null
        mutableState.value = state.value.copy(computer = ComputerStatus.IDLE)
    }

    private fun askComputer() {
        val mode = state.value.mode as? GameMode.VersusComputer ?: return
        val opponent = opponent ?: return
        val game = state.value.game
        if (!active || game.isOver || game.sideToMove == mode.humanSide || search?.isActive == true) return

        mutableState.value = state.value.copy(computer = ComputerStatus.THINKING)
        search = scope.launch {
            val started = timeSource.markNow()
            val decision = try {
                opponent.decide(game, mode.level)
            } catch (_: EngineException) {
                search = null
                mutableState.value = state.value.copy(computer = ComputerStatus.FAILED)
                return@launch
            }
            delay(minimumReply - started.elapsedNow())
            // Any change to the game cancels this job, so the position is still the one that was searched.
            search = null
            update(
                when (decision) {
                    is ComputerDecision.Play -> game.play(decision.move)
                    ComputerDecision.ClaimDraw -> game.claimDraw()
                },
            )
        }
    }
}
