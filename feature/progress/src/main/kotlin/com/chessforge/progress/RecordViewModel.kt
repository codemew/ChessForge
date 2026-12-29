package com.chessforge.progress

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.data.GameRepository
import com.chessforge.data.JournalRepository
import com.chessforge.data.NotebookRepository
import com.chessforge.data.PracticeRepository
import com.chessforge.data.Rating
import com.chessforge.data.ReviewRepository
import com.chessforge.data.StudyRepository
import com.chessforge.data.played
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Endgame
import com.chessforge.knowledge.OpeningWords
import com.chessforge.player.Confidence
import com.chessforge.player.Count
import com.chessforge.player.Diary
import com.chessforge.player.Judgement
import com.chessforge.player.LookBack
import com.chessforge.player.Mastery
import com.chessforge.player.Outcome
import com.chessforge.player.Span
import com.chessforge.player.Stretch
import com.chessforge.player.Topic
import com.chessforge.player.calibration
import com.chessforge.player.depth
import com.chessforge.player.judgement
import java.time.DayOfWeek
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

/** One month in the charts. What was not measured in it is null. */
@Immutable
data class MonthPoint(
    val stretch: Stretch,
    /** The range the strength in games lies in, going by the latest games of that time. */
    val strength: IntRange?,
    val puzzles: Int?,
    /** Own moves in reviewed games, and those that were sound. */
    val sound: Count,
    val days: Int,
)

/** How much of a course has been learned, and how well it has stayed. */
@Immutable
data class Knowledge(val name: String, val lessons: Int, val learned: Int, /** Still there after a week or more. */ val kept: Int, val due: Int)

@Immutable
data class RecordUi(
    val back: LookBack,
    val before: LookBack,
    /** Whether there is anything earlier to look back at. */
    val hasEarlier: Boolean,
    /** Whether this is the week or month that is still going on. */
    val isNow: Boolean,
    /** What was learned in that time, by name. */
    val learned: List<String>,
    /** How often something was written in the journal. */
    val written: Int,
    /** Oldest first, and not before the player began. */
    val months: List<MonthPoint>,
    /** Everything ever tried without being told how, and what was solved alone. */
    val alone: Count,
    val kept: Count,
    val confidence: Map<Confidence, Count>,
    val judgement: Judgement?,
    /** Own moves in the longest solutions that are mostly found, and what that is based on. */
    val depth: Pair<Int, Count>?,
    val knowledge: List<Knowledge>,
    /** Latest first. */
    val ratings: List<Rating>,
)

/** Everything the player has done, from every part of the storage. */
internal fun diary(games: GameRepository, reviews: ReviewRepository, practice: PracticeRepository, study: StudyRepository): Flow<Diary> = combine(
    combine(games.summaries, reviews.verdicts, reviews.decisions, ::Triple), study.tries, practice.attempts, study.lessons,
) { (summaries, verdicts, decisions), tries, attempts, lessons -> Diary(summaries.played(), verdicts, decisions, tries, attempts, lessons) }

/** Looks back at weeks and months, and at the whole way. */
class RecordViewModel(
    games: GameRepository,
    reviews: ReviewRepository,
    practice: PracticeRepository,
    study: StudyRepository,
    notebook: NotebookRepository,
    private val journal: JournalRepository,
    load: suspend () -> Academy,
    private val endgames: List<Endgame>,
    private val clock: () -> Long,
    private val zone: ZoneId = ZoneId.systemDefault(),
    private val firstDay: DayOfWeek = firstDayOfWeek(),
    /** What the lines of the repertoire are called on the page. */
    private val words: OpeningWords = OpeningWords.of("en"),
) : ViewModel() {

    private val shown = MutableStateFlow(Stretch.of(Span.WEEK, clock(), zone, firstDay))

    private class Everything(val diary: Diary, val academy: Academy, val lines: Map<String, String>, val written: List<Long>, val ratings: List<Rating>)

    private val everything = combine(
        diary(games, reviews, practice, study), flow { emit(load()) }, notebook.repertoire, journal.entries, journal.ratings,
    ) { diary, academy, lines, entries, ratings -> Everything(diary, academy, lines.associate { it.lesson to it.name }, entries.map { it.writtenAtMillis }, ratings) }

    /** What does not change with the week that is looked at. */
    private val whole = everything.combine(flow { emit(clock()) }) { all, now -> all to describe(all, now) }

    /** Null until everything has been read. */
    val state: StateFlow<RecordUi?> = combine(whole, shown) { (all, whole), shown ->
        val back = all.diary.lookBack(shown)
        whole.copy(
            back = back,
            before = all.diary.lookBack(shown.before),
            hasEarlier = (all.diary.beginMillis ?: Long.MAX_VALUE) < shown.fromMillis,
            isNow = clock() in shown,
            learned = back.learned.mapNotNull { nameOf(it, all) },
            written = all.written.count { it in shown },
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun nameOf(id: String, all: Everything): String? = all.academy.find(id)?.name ?: all.lines[id]?.let(words::say) ?: endgames.firstOrNull { it.lesson == id }?.name

    private fun describe(all: Everything, now: Long): RecordUi {
        val diary = all.diary
        val month = Stretch.of(Span.MONTH, now, zone)
        val months = generateSequence(month) { it.before }.take(MONTHS).takeWhile { it.untilMillis > (diary.beginMillis ?: now) }.toList().asReversed()
        val lengths = all.academy.problems.entries.associate { it.id to it.length }
        val tasks = diary.tries.filter { it.topic != Topic.PREDICTION }
        val nothing = diary.lookBack(month)
        return RecordUi(
            back = nothing,
            before = nothing,
            hasEarlier = false,
            isNow = true,
            learned = emptyList(),
            written = 0,
            months = months.map { stretch ->
                val back = diary.lookBack(stretch)
                MonthPoint(stretch, diary.strength(stretch)?.shown, diary.puzzles(stretch, all.academy.problems::ratingOf), back.decisions, back.days)
            },
            alone = Count(tasks.size + diary.attempts.size, tasks.count { it.outcome == Outcome.ALONE } + diary.attempts.count { it.outcome == Outcome.ALONE }),
            kept = diary.kept(),
            confidence = calibration(diary.tries),
            judgement = judgement(diary.tries),
            depth = depth(diary.tries.filter { it.topic == Topic.PUZZLES || it.topic == Topic.CALCULATION }, lengths::get),
            knowledge = all.academy.courses.map { course ->
                val own = course.lessons.mapNotNull { diary.lessons[it.id] }.filter { it.isLearned }
                Knowledge(course.name, course.lessons.size, own.size, own.count { it.mastery >= Mastery.RELIABLE }, own.count { it.isDue(now) })
            },
            ratings = all.ratings.asReversed(),
        )
    }

    fun show(span: Span) {
        // The month in which the week was, and the other way round, as long as that is not in the future.
        val at = shown.value.fromMillis
        shown.value = Stretch.of(span, if (clock() in shown.value) clock() else at, zone, firstDay)
    }

    fun earlier() {
        if (state.value?.hasEarlier == true) shown.value = shown.value.before
    }

    fun later() {
        if (clock() !in shown.value) shown.value = shown.value.next
    }

    fun rate(source: String, value: Int) = journal.rate(source, value)
    fun delete(rating: Rating) = journal.delete(rating)

    private companion object {
        /** A year fits in a chart on a phone. */
        const val MONTHS = 12
    }
}
