package com.chessforge.play

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Cause
import com.chessforge.analysis.Coach
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Teacher
import com.chessforge.chess.Move
import com.chessforge.coach.Phrasebook
import com.chessforge.data.GameRepository
import com.chessforge.data.JournalRepository
import com.chessforge.data.ReviewRepository
import com.chessforge.engine.EngineException
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerOpponent
import com.chessforge.game.Game
import com.chessforge.game.GameDetails
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.GameSession
import com.chessforge.knowledge.Ambush
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.knowledge.OpeningNames
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface GameScreenState {
    data object Loading : GameScreenState

    /** The game was deleted or its record is damaged. */
    data object Unavailable : GameScreenState
    data class Ready(val ui: GameUiState) : GameScreenState
}

/**
 * Outlives rotation, folding and resizing, so none of them can interrupt a game or a computer's turn.
 *
 * @param reviewAt opens a finished game with its review at this move number.
 */
class GameViewModel(
    gameId: String,
    private val games: GameRepository,
    private val reviews: ReviewRepository,
    private val opponent: ComputerOpponent,
    private val analyst: Analyst,
    private val clock: () -> Long,
    /** What the coach can talk about in this game. */
    private val teacherFor: suspend (GameRecord) -> Teacher?,
    /** The level the player wants from now on, also in other games. */
    private val onCoaching: (Coaching) -> Unit,
    private val journal: JournalRepository,
    /** The player has fallen for an ambush, or walked past it, after thinking for some time. */
    private val onAmbush: (Ambush, hasFallen: Boolean, millis: Long) -> Unit = { _, _, _ -> },
    private val reviewAt: Int? = null,
    /** What there is to notice about the opening of this game, if anything. */
    private val loreFor: suspend (GameRecord) -> Lore? = { null },
) : ViewModel() {

    private data class Viewing(val ply: Int? = null, val flipped: Boolean = false, val blindfold: Boolean = false)

    private val mutableState = MutableStateFlow<GameScreenState>(GameScreenState.Loading)
    val state: StateFlow<GameScreenState> = mutableState.asStateFlow()

    private val viewing = MutableStateFlow(Viewing())
    private val reviewing = MutableStateFlow<ReviewUi?>(null)
    private var session: GameSession? = null
    private var coach: Coach? = null
    private var reviewJob: Job? = null
    private var visible = false

    /** How many moves are on the board. */
    val shownPly: Int get() = (state.value as? GameScreenState.Ready)?.ui?.shownPly ?: 0

    /** The game as it stands, for sharing. */
    val record: GameRecord? get() = session?.state?.value?.record

    init {
        viewModelScope.launch {
            val record = try {
                games.load(gameId)
            } catch (_: IllegalArgumentException) {
                null
            }
            if (record == null) mutableState.value = GameScreenState.Unavailable else run(record)
        }
    }

    private suspend fun run(record: GameRecord) {
        // A two-player game gets neither an opponent nor a coach, so nothing in it can ask the engine.
        val mode = record.mode as? GameMode.VersusComputer
        val teacher = teacherFor(record)
        // A serious game has no coach. Any other may be given one at any time.
        val coach = mode?.takeIf { it.takebacksAllowed }?.let {
            Coach(analyst, it.coaching, it.humanSide, viewModelScope, CoachLog(record.id), teacher, it.lesson)
        }
        val session = GameSession(
            initial = record,
            opponent = if (mode == null) null else coach?.beside(opponent) ?: opponent,
            store = games,
            scope = viewModelScope,
            wallClock = clock,
        )
        this.coach = coach
        this.session = session
        if (visible) session.resume()
        if (reviewAt != null) {
            review()
            view(reviewAt)
        }
        val coachState = coach?.state ?: MutableStateFlow(CoachState.Silent)
        viewModelScope.launch {
            session.state.collect { current ->
                if (visible) coach?.watch(current.game)
                // Whatever was found out no longer fits a game that has moved on.
                if (reviewing.value?.let { it.found.game != current.game } == true) closeReview()
            }
        }
        Ambush.of(mode?.opening)?.let { ambush ->
            viewModelScope.launch {
                // Only the first try tells something, and a game that is opened again has had it.
                if (record.game.plies.size > ambush.slip || record.game.undone.isNotEmpty()) return@launch
                val game = session.state.map { it.game }.first { ambush.hasSprung(it.moves) || ambush.isAvoided(it.moves) }
                onAmbush(ambush, ambush.hasSprung(game.moves), game.plies[ambush.slip].thinkTimeMillis ?: 0)
            }
        }
        // Only a coach that speaks during the game needs to know what went wrong before.
        val known = if (coach == null) flowOf(emptyMap<Cause, Int>() to null) else reviews.player.map { player -> player.weaknesses.associate { it.cause to it.games } to player.focus }
        val phrases = Phrasebook(record.id.hashCode())
        combine(session.state, viewing, games.saveFailed, coachState, reviewing) { state, viewing, saveFailed, advice, review ->
            val ply = viewing.ply?.takeIf { it < state.game.plies.size }
            GameUiState(state, ply, viewing.flipped, saveFailed, viewing.blindfold, advice, review)
        }.combine(known) { ui, (mistakes, aim) -> ui.copy(knownMistakes = mistakes, aim = aim) }
            .combine((coach?.judged ?: MutableStateFlow(null)).withThoseBefore()) { ui, (judged, before) -> ui.copy(judged = judged, judgements = before, phrases = phrases) }
            .combine(notices(record, session.state.map { it.game })) { ui, noticed -> ui.copy(noticed = noticed) }
            .combine(session.state.map { it.game }.distinctUntilChanged().map { game -> teacher?.takeIf { game.isOver }?.fallenFor(game) }) { ui, trap ->
                ui.copy(trap = trap)
            }
            .combine(journal.entries.map { entries -> entries.filter { it.gameId == record.id && it.ply != null }.map { it.ply!! to it.text } }.distinctUntilChanged()) { ui, written ->
                GameScreenState.Ready(ui.copy(written = written))
            }
            .collect { mutableState.value = it }
    }

    /** What was judged last, and everything before it. */
    private fun Flow<MoveReview?>.withThoseBefore(): Flow<Pair<MoveReview?, Map<Int, MoveReview>>> =
        runningFold<MoveReview?, Pair<MoveReview?, Map<Int, MoveReview>>>(null to emptyMap()) { (_, known), review -> review to if (review == null) known else known + (review.ply to review) }

    /** What is remarkable about the opening after every move. Found out aside, as nobody should wait for it. */
    private fun notices(record: GameRecord, games: Flow<Game>): Flow<Noticed> {
        val side = (record.mode as? GameMode.VersusComputer)?.humanSide ?: return flowOf(Noticed.NOTHING)
        return flow {
            val lore = loreFor(record)
            if (lore != null) emitAll(games.distinctUntilChanged().map { lore.about(it, side) })
        }.flowOn(Dispatchers.Default).onStart { emit(Noticed.NOTHING) }
    }

    private inner class CoachLog(private val gameId: String) : Coach.Log {
        override fun hinted(ply: Int, step: Int) = reviews.noteHint(gameId, ply, step)
        override fun warned(review: MoveReview) = reviews.noteWarning(gameId, review)
        override fun chose(lesson: OpeningGuide) {
            coach?.let { session?.coach(it.coaching, lesson.id) }
        }
    }

    /** Call when the screen becomes visible or hidden. The computer only thinks while someone is watching. */
    fun setVisible(isVisible: Boolean) {
        visible = isVisible
        if (isVisible) {
            session?.let { session ->
                coach?.watch(session.state.value.game)
                coach?.resume()
                session.resume()
            }
            if (reviewing.value?.found?.isComplete == false) continueReview()
        } else {
            session?.pause()
            coach?.pause()
            reviewJob?.cancel()
        }
    }

    fun play(move: Move) = act { play(move) }
    fun undo() = act { undo() }
    fun redo() = act { redo() }
    fun agreeDraw() = act { agreeDraw() }
    fun offerDraw() = act { offerDraw() }

    /** What the player says about a game they have written down. */
    fun describe(details: GameDetails) {
        val side = record?.mode?.ownSide
        act { describe(details) }
        if (side != details.side) record?.let { reviews.readAgain(it.id) }
    }
    fun claimDraw() = act { claimDraw() }
    fun retryComputer() = act { retryComputer() }

    /** The person playing the computer resigns; between two people, whoever is to move does. */
    fun resign() = act {
        val mode = state.value.mode
        resign(if (mode is GameMode.VersusComputer) mode.humanSide else state.value.game.sideToMove)
    }

    /** The player goes to try things out, or to ask Stockfish. The move that follows is not theirs alone. */
    fun lookUp() {
        val ui = (state.value as? GameScreenState.Ready)?.ui ?: return
        val side = (ui.mode as? GameMode.VersusComputer)?.humanSide ?: return
        if (ui.game.isOver) return
        val next = ui.game.plies.size + 1
        reviews.noteHint(record?.id ?: return, if (ui.game.position.sideToMove == side) next else next + 1, LOOKED_UP)
    }

    fun flipBoard() = viewing.update { it.copy(flipped = !it.flipped) }
    fun changeBlindfold() = viewing.update { it.copy(blindfold = !it.blindfold) }

    fun view(ply: Int) {
        viewing.update { it.copy(ply = ply.coerceAtLeast(0)) }
        reviewing.update { it?.copy(overview = false, variation = null) }
    }

    fun browse(index: Int) {
        val variation = reviewing.value?.variation ?: return view(index)
        reviewing.update { it?.copy(variation = variation.copy(shown = index.coerceIn(0, variation.line.moves.size))) }
    }

    fun askCoach() {
        viewing.update { it.copy(ply = null) }
        coach?.ask()
    }

    fun revealTalk() = coach?.reveal() ?: Unit
    fun acceptLesson() = coach?.accept() ?: Unit

    fun setCoaching(coaching: Coaching) {
        val mode = record?.mode as? GameMode.VersusComputer ?: return
        session?.coach(coaching, mode.lesson)
        coach?.coaching = coaching
        onCoaching(coaching)
    }

    fun dismissCoach() = if (reviewing.value != null) closeReview() else coach?.dismiss() ?: Unit

    // --- Going over a finished game ---

    fun review() {
        val record = record?.takeIf { it.mode.isReviewable && it.game.isOver } ?: return
        if (reviewing.value?.found?.isComplete == true) return
        viewing.update { it.copy(ply = null) }
        reviewing.value = ReviewUi(reviewing.value?.found ?: GameReview(record.game, emptyList()))
        continueReview()
        viewModelScope.launch {
            val opening = withContext(Dispatchers.Default) { openingOf(record.game) }
            reviewing.update { it?.copy(opening = opening) }
        }
    }

    /** The last named position, however the game came to it. */
    private fun openingOf(game: Game): Pair<String, Int>? = (minOf(game.plies.size, LONGEST_OPENING) downTo 1).firstNotNullOfOrNull { ply ->
        OpeningNames.instance.at(game.positionAt(ply))?.let { it.name to ply }
    }

    private fun continueReview() {
        val record = record ?: return
        reviewJob?.cancel()
        reviewJob = viewModelScope.launch {
            val stored = reviews.load(record)
            if (stored != null) {
                show(stored)
                return@launch
            }
            try {
                analyst.evaluateAll(record.game, reviewing.value?.found?.evaluations.orEmpty()) { evaluations ->
                    // Finding the reasons takes a moment too, so do it here rather than while drawing.
                    show(withContext(Dispatchers.Default) { GameReview(record.game, evaluations).also { it.moves.lastOrNull()?.cause } })
                }
                reviewing.value?.found?.takeIf { it.isComplete }?.let { reviews.save(record, it) }
            } catch (_: EngineException) {
                reviewing.update { it?.copy(failed = true) }
            }
        }
    }

    private fun show(found: GameReview) = reviewing.update { it?.copy(found = found, failed = false) }

    private fun closeReview() {
        reviewJob?.cancel()
        reviewing.value = null
    }

    fun showOverview() {
        viewing.update { it.copy(ply = null) }
        reviewing.update { it?.copy(overview = true, variation = null) }
    }

    fun showVariation(show: Boolean) {
        val shownPly = (state.value as? GameScreenState.Ready)?.ui?.shownPly ?: return
        reviewing.update { review ->
            val better = review?.found?.of(shownPly)?.better
            review?.copy(variation = if (show && better != null) Variation(better, from = shownPly - 1, shown = 1) else null)
        }
    }

    private companion object {
        /** In moves of both sides. No opening has a name for longer. */
        const val LONGEST_OPENING = 40

        /** As much help as a hint that shows the move. */
        const val LOOKED_UP = 3
    }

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
