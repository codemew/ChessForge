package com.chessforge.game

import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.engine.EngineException
import kotlin.time.ComparableTimeMark
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ComputerStatus { IDLE, THINKING, FAILED }

/** Since when the player to move has been thinking, after [spent] in earlier stretches of the same turn. */
data class Turn(val since: ComparableTimeMark, val spent: Duration)

/** The player has offered the computer a draw after so many [plies]. It thinks about it until it [isDeclined]; to agree ends the game. */
data class DrawOffer(val plies: Int, val isDeclined: Boolean = false)

data class SessionState(
    val record: GameRecord,
    val computer: ComputerStatus = ComputerStatus.IDLE,
    /** The last one of this game. */
    val offer: DrawOffer? = null,
    /** Null while nobody is looking at the board. */
    val turn: Turn? = null,
) {
    val game: Game get() = record.game
    val mode: GameMode get() = record.mode

    private val humanSide: Side? get() = (mode as? GameMode.VersusComputer)?.humanSide

    /** Whether a person may move right now. */
    val acceptsMoves: Boolean get() = !game.isOver && (humanSide == null || game.sideToMove == humanSide)

    val canUndo: Boolean
        get() = game.canUndo && when (val mode = mode) {
            // Time that has been spent cannot be given back.
            is GameMode.TwoPlayers -> mode.timeControl == null
            // A slip of the finger has to be put right, even if it mated somebody.
            is GameMode.Imported -> mode.isRecorded
            is GameMode.VersusComputer -> mode.takebacksAllowed && game.plies.any { it.before.sideToMove == mode.humanSide }
        }

    val canRedo: Boolean get() = game.canRedo

    /** Whether the computer can be offered a draw. Whoever has just said no is not asked again at once. */
    val canOfferDraw: Boolean
        get() = humanSide != null && acceptsMoves && game.plies.isNotEmpty() && (offer == null || game.plies.size !in offer.plies until offer.plies + PATIENCE)

    val timeControl: TimeControl? get() = mode.timeControl

    /** Whose clock is running. The first move starts the clocks. */
    val runningClock: Side? get() = game.sideToMove.takeIf { timeControl != null && turn != null && !game.isOver && game.plies.isNotEmpty() }

    /** What [side] has left at this moment, or null in a game without clocks. */
    fun timeLeft(side: Side): Duration? {
        val left = timeControl?.left(game, side) ?: return null
        if (game.isOver && game.result?.reason == EndReason.TIME && side == game.sideToMove) return Duration.ZERO
        if (side != game.sideToMove || game.isOver || game.plies.isEmpty()) return left
        val spent = turn?.let { it.spent + it.since.elapsedNow() } ?: record.turnMillis.milliseconds
        return (left - spent).coerceAtLeast(Duration.ZERO)
    }

    private companion object {
        /** Five moves of each side. */
        const val PATIENCE = 10
    }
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
    private var answer: Job? = null
    private var flag: Job? = null
    private var active = false
    private var turnStarted: ComparableTimeMark = timeSource.markNow()
    private var thinkTimeBeforePause = initial.turnMillis.milliseconds

    init {
        require((initial.mode is GameMode.VersusComputer) == (opponent != null)) {
            "A computer opponent belongs to computer games, and only to them"
        }
    }

    /** Starts or continues play. Until this is called the computer does not think. */
    fun resume() {
        if (active) return
        active = true
        startTurn()
        askComputer()
    }

    /** Stops the computer and the think-time measurement while nobody is looking at the board. */
    fun pause() {
        if (!active) return
        active = false
        thinkTimeBeforePause += turnStarted.elapsedNow()
        flag?.cancel()
        stopComputer()
        val current = state.value
        val record = current.record.copy(turnMillis = if (current.game.isOver) 0 else thinkTimeBeforePause.inWholeMilliseconds)
        mutableState.value = current.copy(record = record, turn = null, offer = current.offer?.takeIf { it.isDeclined })
        // Leaving must not give a player their time back.
        if (current.runningClock != null) store.save(record)
    }

    /** Stops both clocks for as long as nobody is looking at the board, and drops the flag when time is up. */
    private fun startTurn() {
        turnStarted = timeSource.markNow()
        flag?.cancel()
        mutableState.value = state.value.copy(turn = if (active) Turn(turnStarted, thinkTimeBeforePause) else null)
        val side = state.value.runningClock ?: return
        flag = scope.launch {
            delay(checkNotNull(state.value.timeLeft(side)))
            // Any change to the game cancels this job.
            flag = null
            update(state.value.game.runOut(side))
        }
    }

    /** Plays a person's move. Returns false, changing nothing, if it is not their turn or not legal. */
    fun play(move: Move): Boolean {
        val current = state.value
        if (!current.acceptsMoves || !current.game.position.isLegal(move)) return false
        val thinkTime = thinkTimeBeforePause + if (active) turnStarted.elapsedNow() else Duration.ZERO
        // Whoever writes a game down sees when a move was written, not how long it was thought about.
        update(current.game.play(move, thinkTime.inWholeMilliseconds.takeIf { current.mode !is GameMode.Imported }))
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

    /** Asks the computer for a draw. It takes its time to think about it, and the player may move on instead. */
    fun offerDraw() {
        val current = state.value
        val mode = current.mode as? GameMode.VersusComputer ?: return
        val opponent = opponent ?: return
        if (!active || !current.canOfferDraw) return
        val offer = DrawOffer(current.game.plies.size)
        mutableState.value = current.copy(offer = offer)
        answer = scope.launch {
            val asked = timeSource.markNow()
            val accepts = try {
                opponent.acceptsDraw(current.game, mode)
            } catch (_: EngineException) {
                // Nobody has said no, so the player may ask again.
                mutableState.value = state.value.copy(offer = null)
                return@launch
            }
            delay(minimumReply - asked.elapsedNow())
            // Any change to the game cancels this job.
            answer = null
            if (accepts) update(current.game.agreeDraw()) else mutableState.value = state.value.copy(offer = offer.copy(isDeclined = true))
        }
    }

    fun claimDraw() {
        val current = state.value
        if (current.acceptsMoves && current.game.claimableDraw != null) update(current.game.claimDraw())
    }

    /** Changes how much the coach says from now on, or what it teaches. The game goes on as it is. */
    fun coach(coaching: Coaching, lesson: String?) {
        val current = state.value
        val mode = current.mode as? GameMode.VersusComputer ?: return
        if (!mode.takebacksAllowed || mode.coaching == coaching && mode.lesson == lesson) return
        val record = current.record.copy(mode = mode.copy(coaching = coaching, lesson = lesson))
        mutableState.value = current.copy(record = record)
        store.save(record)
    }

    /** Says whose game it was that has been written down, when it was played and how it ended. */
    fun describe(details: GameDetails) {
        val current = state.value
        val mode = (current.mode as? GameMode.Imported)?.takeIf { it.isRecorded } ?: return
        val record = current.record.copy(
            mode = mode.copy(whiteName = details.whiteName, blackName = details.blackName, side = details.side, title = details.title),
            game = current.game.concluded(details.result),
            startedAtMillis = details.playedAtMillis,
            updatedAtMillis = wallClock(),
        )
        mutableState.value = current.copy(record = record)
        store.save(record)
    }

    /** Asks the computer again after [ComputerStatus.FAILED]. */
    fun retryComputer() = askComputer()

    private val computerSide: Side? get() = (state.value.mode as? GameMode.VersusComputer)?.humanSide?.opposite

    private fun update(game: Game) {
        stopComputer()
        val offer = state.value.offer?.takeIf { it.isDeclined }
        val record = state.value.record.copy(game = game, updatedAtMillis = wallClock(), turnMillis = 0)
        thinkTimeBeforePause = Duration.ZERO
        mutableState.value = SessionState(record, offer = offer)
        startTurn()
        store.save(record)
        askComputer()
    }

    private fun stopComputer() {
        search?.cancel()
        search = null
        answer?.cancel()
        answer = null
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
                opponent.decide(game, mode)
            } catch (_: EngineException) {
                search = null
                mutableState.value = state.value.copy(computer = ComputerStatus.FAILED)
                return@launch
            }
            delay(minimumReply - started.elapsedNow())
            // Any change to the game cancels this job, so the position is still the one that was searched.
            search = null
            // Without clocks nobody wants to know how long it took.
            val spent = if (state.value.timeControl == null) null else (thinkTimeBeforePause + turnStarted.elapsedNow()).inWholeMilliseconds
            update(
                when (decision) {
                    is ComputerDecision.Play -> game.play(decision.move, spent)
                    ComputerDecision.ClaimDraw -> game.claimDraw()
                    ComputerDecision.Resign -> game.resign(mode.humanSide.opposite)
                },
            )
        }
    }
}
