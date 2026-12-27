package com.chessforge.progress

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.data.GameRepository
import com.chessforge.data.JournalRepository
import com.chessforge.data.NotebookRepository
import com.chessforge.data.PracticeRepository
import com.chessforge.data.Rating
import com.chessforge.data.RepertoireLine
import com.chessforge.data.ReviewRepository
import com.chessforge.data.SettingsRepository
import com.chessforge.data.StudyRepository
import com.chessforge.data.played
import com.chessforge.engine.EngineException
import com.chessforge.game.ComputerLevel
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Lesson
import com.chessforge.player.Advice
import com.chessforge.player.Attempt
import com.chessforge.player.Count
import com.chessforge.player.Curriculum
import com.chessforge.player.Diary
import com.chessforge.player.Drill
import com.chessforge.player.Exercise
import com.chessforge.player.Goal
import com.chessforge.player.LookBack
import com.chessforge.player.Mastery
import com.chessforge.player.NEW_PER_DAY
import com.chessforge.player.PlayerModel
import com.chessforge.player.Profile
import com.chessforge.player.Span
import com.chessforge.player.Stretch
import com.chessforge.player.Task
import com.chessforge.player.Today
import com.chessforge.player.Topic
import com.chessforge.player.Waiting
import com.chessforge.player.advise
import com.chessforge.player.dueLessons
import com.chessforge.player.newLesson
import com.chessforge.player.nextChallenge
import com.chessforge.player.planAhead
import com.chessforge.player.planToday
import com.chessforge.player.profile
import com.chessforge.player.queue
import com.chessforge.player.retention
import com.chessforge.player.startLevel
import com.chessforge.player.startOfDay
import java.time.temporal.WeekFields
import java.util.Locale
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
    val profile: Profile,
    val plan: List<Task>,
    /** What the plan is made for. */
    val minutes: Int,
    val practice: PracticeRecord,
    /** The lesson that has waited longest to be revised. */
    val due: Lesson?,
    val unreviewed: Int,
    val work: Work,
    /** What the current week and month should hold. */
    val goals: Map<Span, List<Goal>>,
    /** The course that is nearest to its end, and how many lessons are missing. */
    val course: Pair<String, Int>?,
    val advice: List<Advice>,
    val week: LookBack,
    /** Entries in the journal. */
    val written: Int,
    val rating: Rating?,
    /** Moves the coach has stopped, and how many of them were taken back. */
    val heeded: Count = Count.NONE,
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
    notebook: NotebookRepository,
    journal: JournalRepository,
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
    private val studied = combine(flow<Academy?> { emit(null); emit(load()) }, notebook.repertoire, ::Pair)
    private val wishes = settings.settings.map { it.dailyMinutes to it.experience }.distinctUntilChanged()
    private val own = combine(journal.entries, journal.ratings) { entries, ratings -> entries.size to ratings.lastOrNull() }

    /** Null until the first look at the database. */
    val state: StateFlow<ProgressState?> =
        combine(reviews.player, practised, diary(games, reviews, practice, study), studied, wishes) { player, (exercises, attempts), diary, (academy, lines), (minutes, experience) ->
            describe(player, exercises, attempts, diary, academy, lines, minutes, startLevel(experience, player.strength))
        }.flowOn(Dispatchers.Default).combine(own) { state, (written, rating) -> state.copy(written = written, rating = rating) }
            .combine(reviews.unreviewed) { state, unreviewed -> state.copy(unreviewed = unreviewed.size) }
            .combine(reviews.heeded) { state, heeded -> state.copy(heeded = heeded) }
            .combine(work) { state, work -> state.copy(work = work) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun describe(
        player: PlayerModel,
        exercises: List<Exercise>,
        attempts: List<Attempt>,
        diary: Diary,
        academy: Academy?,
        lines: List<RepertoireLine>,
        minutes: Int,
        start: ComputerLevel,
    ): ProgressState {
        val now = clock()
        val dayStart = startOfDay(now)
        val lessons = diary.lessons
        val ids = academy?.lessons.orEmpty().mapTo(mutableSetOf()) { it.id }
        val waiting = queue(exercises, attempts, player.focus, now, dayStart).size
        val due = academy?.let { dueLessons(it, lessons, now) }.orEmpty()
        val profile = profile(player, diary.tries, lessons, academy?.let(::curriculumOf))
        val next = academy?.let { newLesson(it, lessons, player.focus, player.strength, profile) }
        fun learned(isMeant: (String) -> Boolean) = lessons.count { (id, own) -> isMeant(id) && (own.learnedAtMillis ?: 0) >= dayStart }
        fun revised(isMeant: (String) -> Boolean) = lessons.count { (id, own) -> isMeant(id) && (own.revisedAtMillis ?: 0) >= dayStart }
        fun practised(prefix: String) = learned { it.startsWith(prefix) } + revised { it.startsWith(prefix) }
        val tasks = diary.tries.filter { it.atMillis >= dayStart }
        val today = Today(
            exercises = attempts.filter { it.atMillis >= dayStart }.distinctBy { it.gameId to it.ply }.size,
            games = diary.games.count { it.atMillis >= dayStart },
            revisions = revised { it in ids },
            lessons = learned { it in ids },
            drills = mapOf(
                Drill.PUZZLES to tasks.filter { it.topic == Topic.PUZZLES }.distinctBy { it.task }.size,
                Drill.THINKING to tasks.filter { it.topic == Topic.THINKING }.size,
                Drill.OPENINGS to practised(LINE),
                Drill.ENDGAMES to practised(ENDGAME),
            ),
        )
        val old = Waiting(
            waiting, due.size,
            lines = lines.count { line -> lessons[line.lesson].let { it?.isLearned != true || it.isDue(now) } },
            endgames = lessons.count { (id, own) -> id.startsWith(ENDGAME) && own.isDue(now) },
        )
        val kept = diary.kept()
        val goals = Span.entries.associateWith { span ->
            val stretch = Stretch.of(span, now, firstDay = WeekFields.of(Locale.getDefault()).firstDayOfWeek)
            val (fresh, begun) = exercises.distinctBy { it.position }.partition { it.progress == null }
            val coming = Waiting(
                exercises = begun.count { it.progress!!.dueAtMillis < stretch.untilMillis } +
                    fresh.size.coerceAtMost(NEW_PER_DAY * ((stretch.untilMillis - now) / DAY + 1).toInt()),
                lessons = academy?.let { dueLessons(it, lessons, stretch.untilMillis) }.orEmpty().size,
            )
            planAhead(span, minutes, coming, ids.count { lessons[it]?.isLearned != true }, kept, diary.done(stretch) { it in ids })
        }
        return ProgressState(
            player,
            profile,
            planToday(minutes, old, next, player.focus, nextChallenge(diary.games, player.focus, start), today, player.weakest?.measure, profile.behind),
            minutes,
            PracticeRecord(waiting, exercises.filter { it.progress != null }.groupingBy { it.mastery }.eachCount(), retention(attempts)),
            due.firstOrNull(),
            unreviewed = 0,
            Work.None,
            goals,
            course = academy?.courses.orEmpty().map { course -> course.name to course.lessons.count { lessons[it.id]?.isLearned != true } to course.lessons.size }
                .filter { (course, all) -> course.second in 1..<all }.minByOrNull { (course, _) -> course.second }?.first,
            advise(player, diary.tries, kept).take(MOST_ADVICE),
            diary.lookBack(Stretch.of(Span.WEEK, now, firstDay = WeekFields.of(Locale.getDefault()).firstDayOfWeek)),
            written = 0,
            rating = null,
        )
    }

    private var curriculum: Pair<Academy, Curriculum>? = null
    private fun curriculumOf(academy: Academy): Curriculum = curriculum?.takeIf { it.first === academy }?.second ?: Curriculum(academy).also { curriculum = academy to it }

    private companion object {
        /** How the storage calls lines of the repertoire, and endgames. */
        const val LINE = "line:"
        const val ENDGAME = "endgame:"

        /** More at a time would be none. */
        const val MOST_ADVICE = 3
        const val DAY = 24 * 3_600_000L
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
