package com.chessforge.progress

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.data.GameRepository
import com.chessforge.data.GameSummary
import com.chessforge.data.PracticeRepository
import com.chessforge.data.ReviewRepository
import com.chessforge.data.SettingsRepository
import com.chessforge.data.StudyRepository
import com.chessforge.data.played
import com.chessforge.engine.EngineException
import com.chessforge.game.GameMode
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Lesson
import com.chessforge.player.Attempt
import com.chessforge.player.Count
import com.chessforge.player.Exercise
import com.chessforge.player.Mastery
import com.chessforge.player.PlayerModel
import com.chessforge.player.Studied
import com.chessforge.player.Task
import com.chessforge.player.Today
import com.chessforge.player.dueLessons
import com.chessforge.player.newLesson
import com.chessforge.player.nextChallenge
import com.chessforge.player.planToday
import com.chessforge.player.queue
import com.chessforge.player.retention
import com.chessforge.player.startOfDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class ProgressState(
    val player: PlayerModel,
    val plan: List<Task>,
    /** What the plan is made for. */
    val minutes: Int,
    val practice: PracticeRecord,
    /** The lesson that has waited longest to be revised. */
    val due: Lesson?,
    val unreviewed: Int,
    val work: Work,
)

/** What practising has led to so far. */
@Immutable
data class PracticeRecord(
    /** Positions that are due or new today. */
    val waiting: Int,
    val mastery: Map<Mastery, Int>,
    /** Solved alone, of all that came back after a week or more. */
    val kept: Count,
)

/** Reviewing the games that have not been reviewed yet. */
sealed interface Work {
    data object None : Work

    /** [done] is the part of the current game that is finished, from 0 to 1. */
    data class Running(val game: Int, val games: Int, val done: Float) : Work
    data object Failed : Work
}

class ProgressViewModel(
    private val games: GameRepository,
    private val reviews: ReviewRepository,
    practice: PracticeRepository,
    study: StudyRepository,
    load: suspend () -> Academy,
    private val settings: SettingsRepository,
    private val analyst: Analyst,
    private val clock: () -> Long,
) : ViewModel() {

    private val work = MutableStateFlow<Work>(Work.None)
    private var job: Job? = null

    /** Whether the player has asked for the reviews and not stopped them, even before the first one has begun. */
    private var isWanted = false

    /** What has been found out about the game being reviewed, so that a pause costs nothing. */
    private var current: Pair<String, List<Evaluated>>? = null

    /** Games already dealt with, including any that cannot be read. */
    private val handled = mutableSetOf<String>()

    private val practised = combine(practice.exercises, practice.attempts, ::Pair)
    private val studied = combine(flow<Academy?> { emit(null); emit(load()) }, study.lessons, ::Pair)
    private val minutes = settings.settings.map { it.dailyMinutes }.distinctUntilChanged()

    /** Null until the first look at the database. */
    val state: StateFlow<ProgressState?> =
        combine(reviews.player, practised, games.summaries, studied, minutes) { player, (exercises, attempts), summaries, (academy, lessons), minutes ->
            describe(player, exercises, attempts, summaries, academy, lessons, minutes)
        }.flowOn(Dispatchers.Default).combine(reviews.unreviewed) { state, unreviewed -> state.copy(unreviewed = unreviewed.size) }
            .combine(work) { state, work -> state.copy(work = work) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun describe(
        player: PlayerModel,
        exercises: List<Exercise>,
        attempts: List<Attempt>,
        summaries: List<GameSummary>,
        academy: Academy?,
        lessons: Map<String, Studied>,
        minutes: Int,
    ): ProgressState {
        val now = clock()
        val dayStart = startOfDay(now)
        val waiting = queue(exercises, attempts, player.focus, now, dayStart).size
        val today = Today(
            exercises = attempts.filter { it.atMillis >= dayStart }.distinctBy { it.gameId to it.ply }.size,
            games = summaries.count { it.mode is GameMode.VersusComputer && it.result != null && it.updatedAtMillis >= dayStart },
            revisions = lessons.values.count { (it.revisedAtMillis ?: 0) >= dayStart },
            lessons = lessons.values.count { (it.learnedAtMillis ?: 0) >= dayStart },
        )
        val due = academy?.let { dueLessons(it, lessons, now) }.orEmpty()
        val next = academy?.let { newLesson(it, lessons, player.focus, player.strength) }
        return ProgressState(
            player,
            planToday(minutes, waiting, due.size, next, player.focus, nextChallenge(summaries.played(), player.focus), today),
            minutes,
            PracticeRecord(waiting, exercises.filter { it.progress != null }.groupingBy { it.mastery }.eachCount(), retention(attempts)),
            due.firstOrNull(),
            unreviewed = 0,
            Work.None,
        )
    }

    fun setMinutes(minutes: Int) {
        viewModelScope.launch { settings.update { it.copy(dailyMinutes = minutes) } }
    }

    fun reviewAll() {
        if (job?.isActive == true) return
        isWanted = true
        job = viewModelScope.launch {
            try {
                while (true) {
                    val waiting = reviews.unreviewed.first().filter { it !in handled }
                    // One that was begun comes first, whatever was played since.
                    val next = waiting.firstOrNull { it == current?.first } ?: waiting.firstOrNull() ?: break
                    review(next, position = handled.size + 1, total = handled.size + waiting.size)
                    handled += next
                }
                finish()
            } catch (_: EngineException) {
                isWanted = false
                work.value = Work.Failed
            }
        }
    }

    private suspend fun review(id: String, position: Int, total: Int) {
        val record = try {
            games.load(id)
        } catch (_: IllegalArgumentException) {
            null
        } ?: return
        val known = current?.takeIf { it.first == id }?.second.orEmpty()
        val positions = record.game.plies.size + 1
        work.value = Work.Running(position, total, known.size.toFloat() / positions)
        analyst.evaluateAll(record.game, known) { evaluations ->
            current = id to evaluations
            work.update { Work.Running(position, total, evaluations.size.toFloat() / positions) }
        }
        val evaluations = current?.takeIf { it.first == id }?.second ?: known
        reviews.save(record, withContext(Dispatchers.Default) { GameReview(record.game, evaluations) })
        current = null
    }

    fun stop() {
        job?.cancel()
        finish()
    }

    private fun finish() {
        isWanted = false
        handled.clear()
        work.value = Work.None
    }

    /** The engine only works while someone is watching, and takes up where it left off. */
    fun setVisible(isVisible: Boolean) {
        if (isVisible) {
            if (isWanted) reviewAll()
        } else {
            job?.cancel()
        }
    }
}
