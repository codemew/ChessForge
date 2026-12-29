package com.chessforge.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chessforge.analysis.Cause
import com.chessforge.coach.label
import com.chessforge.data.Example
import com.chessforge.design.ForgeBackground
import com.chessforge.design.ForgeCard
import com.chessforge.design.Pill
import com.chessforge.design.PillButton
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.design.digits
import com.chessforge.player.Mastery
import com.chessforge.player.theme

interface MistakesActions {
    fun choose(mastery: Mastery?)
    fun choose(cause: Cause?)

    /** Opens the game at the mistake. */
    fun open(gameId: String, ply: Int)

    /** Sets the position up to be done better. */
    fun practise(gameId: String, ply: Int)

    /** Opens other positions about the same thing. */
    fun similar(theme: String)

    /** Opens a lesson that helps against it. */
    fun learn(example: Example)
    fun leave()
}

/** The player's own mistakes, each with what has become of it: the most personal book on chess there is. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MistakesScreen(ui: MistakesUi?, load: suspend (Entry) -> Example?, actions: MistakesActions, modifier: Modifier = Modifier) = ForgeBackground(modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        ScreenHeader(stringResource(R.string.progress_library_kind), stringResource(R.string.progress_library), onBack = actions::leave, backLabel = stringResource(R.string.progress_back))
        if (ui == null) return@Column
        LazyVerticalGrid(
            GridCells.Adaptive(minSize = 340.dp),
            Modifier.fillMaxSize().testTag("mistakes"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "choice", span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Quiet(stringResource(if (ui.causes.isEmpty()) R.string.progress_library_empty else R.string.progress_library_detail))
                    if (ui.causes.isNotEmpty()) {
                        FlowRow(Modifier.fillMaxWidth().selectableGroup(), Arrangement.spacedBy(8.dp)) {
                            Pill(stringResource(R.string.progress_library_all, ui.causes.values.sum()), ui.mastery == null, { actions.choose(null as Mastery?) })
                            for ((mastery, count) in ui.masteries.toSortedMap()) Pill("${stringResource(mastery.label)} · ${digits(count)}", ui.mastery == mastery, { actions.choose(mastery) })
                        }
                        FlowRow(Modifier.fillMaxWidth().selectableGroup(), Arrangement.spacedBy(8.dp)) {
                            for ((cause, count) in ui.causes.toList().sortedByDescending { it.second }) {
                                // A second tap takes the choice back.
                                Pill("${stringResource(cause.label)} · ${digits(count)}", ui.cause == cause, { actions.choose(cause.takeIf { ui.cause != cause }) })
                            }
                        }
                    }
                }
            }
            items(ui.shown, key = { "${it.exercise.gameId} ${it.exercise.ply}" }) { EntryCard(it, load, actions) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EntryCard(entry: Entry, load: suspend (Entry) -> Example?, actions: MistakesActions) {
    val example by produceState<Example?>(null, entry.exercise.gameId, entry.exercise.ply) { value = load(entry) }
    val shown = example
    // As high as it will be, so that nothing jumps while it is read.
    if (shown == null) {
        ForgeCard(Modifier.fillMaxWidth().height(230.dp)) {}
        return
    }
    ExampleCard(shown, { game, ply -> actions.open(game, ply) }) {
        val times = entry.exercise.times
        Quiet(
            listOfNotNull(
                stringResource(entry.exercise.mastery.label),
                pluralStringResource(R.plurals.progress_count_games, times, times).takeIf { times > 1 },
                entry.tries.takeIf { it.occasions > 0 }?.let { pluralStringResource(R.plurals.progress_library_tries, it.occasions, it.hits, it.occasions) },
            ).joinToString(" · "),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PillButton(stringResource(R.string.progress_library_practise), { actions.practise(entry.exercise.gameId, entry.exercise.ply) })
            val theme = shown.review.theme
            if (theme != null) PillButton(stringResource(R.string.progress_library_similar), { actions.similar(theme) }) else PillButton(stringResource(R.string.progress_library_lesson), { actions.learn(shown) })
        }
    }
}

private val Mastery.label: Int
    get() = when (this) {
        Mastery.NEW -> R.string.progress_library_new
        Mastery.LEARNING -> R.string.progress_library_learning
        Mastery.RELIABLE -> R.string.progress_library_reliable
        Mastery.MASTERED -> R.string.progress_library_mastered
    }
