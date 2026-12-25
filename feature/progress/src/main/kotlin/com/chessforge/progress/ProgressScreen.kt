package com.chessforge.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.analysis.PlayerProfile
import com.chessforge.coach.label
import com.chessforge.coach.remedy
import com.chessforge.design.PrimaryButton
import com.chessforge.design.SecondaryButton
import kotlin.math.roundToInt

/** A few things to work on at a time. A longer list only discourages. */
private const val MAX_HABITS = 3

/** What the reviewed games say about the player, in plain sentences with the numbers behind them. */
@Composable
fun ProgressScreen(state: ProgressState?, onReviewAll: () -> Unit, onStop: () -> Unit, modifier: Modifier = Modifier) {
    if (state == null) return
    val profile = state.profile
    val isWorking = state.work is Work.Running
    LazyVerticalStaggeredGrid(
        StaggeredGridCells.Adaptive(minSize = 340.dp),
        modifier.fillMaxSize().then(if (isWorking) Modifier.keepScreenOn() else Modifier),
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp,
    ) {
        item(span = StaggeredGridItemSpan.FullLine) {
            Text(
                stringResource(R.string.progress_title),
                Modifier.padding(vertical = 8.dp).semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
            )
        }
        if (state.unreviewed > 0 || isWorking) {
            item(key = "work", span = StaggeredGridItemSpan.FullLine) { Reviewing(state, onReviewAll, onStop) }
        }
        when {
            profile.isMeaningful -> {
                item(key = "moves") { Moves(profile) }
                item(key = "habits") { Habits(profile) }
                if (profile.phases.isNotEmpty()) item(key = "phases") { Phases(profile) }
            }
            profile.games > 0 -> item(key = "needed", span = StaggeredGridItemSpan.FullLine) {
                Detail(pluralStringResource(R.plurals.progress_needed, profile.movesStillNeeded, profile.movesStillNeeded))
            }
            state.unreviewed == 0 -> item(key = "empty", span = StaggeredGridItemSpan.FullLine) {
                Detail(stringResource(R.string.progress_empty))
            }
        }
    }
}

@Composable
private fun Reviewing(state: ProgressState, onReviewAll: () -> Unit, onStop: () -> Unit) = Card {
    when (val work = state.work) {
        is Work.Running -> {
            Text(
                stringResource(R.string.progress_reviewing, work.game, work.games),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.titleMedium,
            )
            LinearProgressIndicator({ work.done }, Modifier.fillMaxWidth().padding(vertical = 4.dp))
            Detail(stringResource(R.string.progress_reviewing_detail))
            SecondaryButton(stringResource(R.string.progress_stop), onStop)
        }
        Work.None -> {
            Text(pluralStringResource(R.plurals.progress_unreviewed, state.unreviewed, state.unreviewed), style = MaterialTheme.typography.bodyLarge)
            PrimaryButton(pluralStringResource(R.plurals.progress_review_all, state.unreviewed), onReviewAll)
        }
        Work.Failed -> {
            Text(stringResource(R.string.progress_failed), style = MaterialTheme.typography.bodyLarge)
            PrimaryButton(stringResource(R.string.progress_try_again), onReviewAll)
        }
    }
}

@Composable
private fun Moves(profile: PlayerProfile) = Card(R.string.progress_moves) {
    val own = profile.moves - profile.helpedMoves
    Text(stringResource(R.string.progress_sound, profile.soundShare.percent), style = MaterialTheme.typography.bodyLarge)
    Detail(
        stringResource(
            R.string.progress_counted,
            pluralStringResource(R.plurals.progress_count_moves, own, own),
            pluralStringResource(R.plurals.progress_count_games, profile.games, profile.games),
        ),
    )
    if (profile.helpedMoves > 0) Detail(pluralStringResource(R.plurals.progress_helped, profile.helpedMoves, profile.helpedMoves))
}

@Composable
private fun Habits(profile: PlayerProfile) = Card(R.string.progress_habits) {
    if (profile.habits.isEmpty()) Detail(stringResource(R.string.progress_no_habits))
    for (habit in profile.habits.take(MAX_HABITS)) {
        Column(Modifier.padding(top = 4.dp), Arrangement.spacedBy(2.dp)) {
            Text(stringResource(habit.cause.label), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(habit.cause.remedy), style = MaterialTheme.typography.bodyMedium)
            Detail(
                stringResource(
                    R.string.progress_habit_count,
                    pluralStringResource(R.plurals.progress_times, habit.times, habit.times),
                    pluralStringResource(R.plurals.progress_count_games, habit.games, habit.games),
                ),
            )
        }
    }
}

@Composable
private fun Phases(profile: PlayerProfile) = Card(R.string.progress_phases) {
    for (record in profile.phases) {
        Column(Modifier.padding(top = 4.dp), Arrangement.spacedBy(2.dp)) {
            Text(stringResource(record.phase.label), style = MaterialTheme.typography.titleSmall)
            Detail(
                stringResource(
                    R.string.progress_phase,
                    record.soundShare.percent,
                    pluralStringResource(R.plurals.progress_count_moves, record.moves, record.moves),
                ),
            )
            if (record.phase == profile.weakestPhase?.phase) {
                Text(stringResource(R.string.progress_weakest), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private val Double.percent: Int get() = (this * 100).roundToInt()

@Composable
private fun Detail(text: String) =
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
private fun Card(title: Int? = null, content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
            if (title != null) Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
