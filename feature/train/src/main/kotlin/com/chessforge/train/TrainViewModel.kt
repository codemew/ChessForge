package com.chessforge.train

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.data.NotebookRepository
import com.chessforge.data.PracticeRepository
import com.chessforge.data.ReviewRepository
import com.chessforge.data.SettingsRepository
import com.chessforge.data.StudyRepository
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Problems
import com.chessforge.knowledge.Vision
import com.chessforge.learn.StudyKind
import com.chessforge.learn.THEME_GROUPS
import com.chessforge.player.Count
import com.chessforge.player.Judgement
import com.chessforge.player.Outcome
import com.chessforge.player.Topic
import com.chessforge.player.Try
import com.chessforge.player.accuracy
import com.chessforge.player.judgement
import com.chessforge.player.puzzleStrength
import com.chessforge.player.queue
import com.chessforge.player.startOfDay
import com.chessforge.player.trainingLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What puzzles can be about, how many there are, and how the latest ones went. */
@Immutable
data class ThemeUi(val theme: String, val size: Int, val accuracy: Count?)

@Immutable
data class TrainUi(
    /** The rating of puzzles of which the player solves half. */
    val strength: Int,
    val solved: Int,
    /** Own mistakes waiting to be practised. */
    val mistakes: Int,
    /** Lines of the repertoire that are new or about to be forgotten. */
    val lines: Int,
    /** By training: how far it has come, from 0. */
    val levels: Map<StudyKind, Int>,
    val foreseen: Count?,
    val asksConfidence: Boolean,
    val judgement: Judgement?,
    /** By the title of their group. */
    val themes: List<Pair<Int, List<ThemeUi>>>,
)

class TrainViewModel(
    load: suspend () -> Academy,
    study: StudyRepository,
    reviews: ReviewRepository,
    practice: PracticeRepository,
    notebook: NotebookRepository,
    private val settings: SettingsRepository,
    private val clock: () -> Long,
) : ViewModel() {

    /** Null until everything has been read. */
    val state: StateFlow<TrainUi?> = combine(
        flow { emit(load().problems) },
        study.tries,
        reviews.player,
        combine(practice.exercises, practice.attempts, ::Pair),
        settings.settings.map { it.askConfidence },
    ) { problems, tries, player, (exercises, attempts), asksConfidence ->
        val now = clock()
        describe(problems, tries, player.strength, queue(exercises, attempts, player.focus, now, startOfDay(now)).size, asksConfidence)
    }.combine(combine(notebook.repertoire, study.lessons, ::Pair)) { state, (lines, lessons) ->
        val now = clock()
        state.copy(lines = lines.count { line -> lessons[line.lesson].let { it?.isLearned != true || it.isDue(now) } })
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun describe(problems: Problems, tries: List<Try>, playing: Int?, mistakes: Int, asksConfidence: Boolean): TrainUi {
        val themesOf = problems.entries.associate { it.id to it.themes }
        val tried = tries.filter { it.task in themesOf }
        val sizes = problems.entries.flatMap { it.themes }.groupingBy { it }.eachCount()
        return TrainUi(
            strength = puzzleStrength(tries, problems::ratingOf, playing),
            solved = tried.filter { it.outcome == Outcome.ALONE }.distinctBy { it.task }.size,
            mistakes = mistakes,
            lines = 0,
            levels = mapOf(
                StudyKind.THINKING to trainingLevel(tries, Topic.THINKING, 6),
                StudyKind.SQUARES to trainingLevel(tries, Topic.SQUARES, Vision.SQUARES),
                StudyKind.FOLLOWING to trainingLevel(tries, Topic.FOLLOWING, Vision.FOLLOWING),
                StudyKind.STILL to trainingLevel(tries, Topic.STILL, 6),
                StudyKind.PLACING to trainingLevel(tries, Topic.PLACING, 6),
                StudyKind.BLINDFOLD to trainingLevel(tries, Topic.BLINDFOLD, 6),
            ),
            foreseen = accuracy(tries) { it.topic == Topic.PREDICTION },
            asksConfidence = asksConfidence,
            judgement = judgement(tries),
            themes = THEME_GROUPS.map { (title, themes) ->
                title to themes.map { theme -> ThemeUi(theme, sizes[theme] ?: 0, accuracy(tried, last = 20) { theme in themesOf.getValue(it.task) }) }
            },
        )
    }

    fun askConfidence(isWanted: Boolean) {
        viewModelScope.launch { settings.update { it.copy(askConfidence = isWanted) } }
    }
}
