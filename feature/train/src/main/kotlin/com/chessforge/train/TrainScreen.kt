package com.chessforge.train

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeCard
import com.chessforge.design.ListRow
import com.chessforge.design.Mood
import com.chessforge.design.Overline
import com.chessforge.design.PageTitle
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.SectionCard
import com.chessforge.design.digits
import com.chessforge.design.forge
import com.chessforge.learn.StudyKind
import com.chessforge.learn.THEMES
import com.chessforge.learn.label
import com.chessforge.player.Judgement
import com.chessforge.sound.Switching
import kotlin.math.roundToInt

interface TrainActions {
    /** @param theme of the puzzles, or empty for all. */
    fun train(kind: StudyKind, theme: String = "")
    fun practise()
    fun askConfidence(isWanted: Boolean)
    fun openEndgames()
    fun openGames()
    fun openAmbushes()

    /** Openings with Professor Hoot on the other side. */
    fun openSparring()
    fun openLaboratory()
    fun openOpenings()
}

/** Everything that can be practised apart from games and lessons. */
@Composable
fun TrainScreen(state: TrainUi?, actions: TrainActions, modifier: Modifier = Modifier) {
    if (state == null) return
    BoxWithConstraints(modifier.fillMaxSize()) {
        val start: LazyListScope.() -> Unit = {
            item(key = "title") { PageTitle(stringResource(R.string.train_kind), stringResource(R.string.train_title)) }
            item(key = "puzzles") { Puzzles(state, actions) }
            if (state.mistakes > 0) item(key = "mistakes") {
                ActionCard(
                    Art.PUZZLE,
                    stringResource(R.string.train_mistakes_kind),
                    stringResource(R.string.train_mistakes),
                    pluralStringResource(R.plurals.train_mistakes_detail, state.mistakes, state.mistakes),
                    actions::practise,
                )
            }
            item(key = "sparring") {
                ActionCard(Art.OWL, stringResource(R.string.train_sparring_kind), stringResource(R.string.train_sparring), stringResource(R.string.train_sparring_detail), actions::openSparring)
            }
            item(key = "thinking") { Thinking(state, actions) }
            item(key = "head") { InTheHead(state, actions) }
            item(key = "masters") {
                SectionCard(stringResource(R.string.train_masters), art = Art.CROWN) {
                    Column {
                        ListRow(Art.WARNING, stringResource(R.string.train_ambushes), stringResource(R.string.train_ambushes_detail), null, onClick = actions::openAmbushes)
                        ListRow(Art.SHIELD, stringResource(R.string.train_endgames), stringResource(R.string.train_endgames_detail), null, onClick = actions::openEndgames)
                        ListRow(Art.TROPHY, stringResource(R.string.train_games), stringResource(R.string.train_games_detail), null, onClick = actions::openGames)
                    }
                }
            }
            item(key = "laboratory") {
                SectionCard(stringResource(R.string.train_laboratory), art = Art.LENS) {
                    Column {
                        ListRow(
                            Art.BOOKS, stringResource(R.string.train_openings), stringResource(R.string.train_openings_detail),
                            if (state.lines == 0) null else pluralStringResource(R.plurals.train_lines, state.lines, state.lines),
                            onClick = actions::openOpenings,
                        )
                        ListRow(Art.COMPASS, stringResource(R.string.train_what_if), stringResource(R.string.train_what_if_detail), null, onClick = actions::openLaboratory)
                    }
                }
            }
        }
        val themes: LazyListScope.() -> Unit = {
            for ((title, entries) in state.themes) item(key = title) { Themes(title, entries, actions) }
        }
        val gap = Arrangement.spacedBy(12.dp)
        if (maxWidth >= 720.dp) {
            Row(Modifier.fillMaxSize().padding(horizontal = 24.dp), Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally)) {
                LazyColumn(Modifier.widthIn(max = 460.dp).weight(1f).fillMaxHeight().testTag("training"), contentPadding = PaddingValues(vertical = 24.dp), verticalArrangement = gap) { start() }
                LazyColumn(Modifier.widthIn(max = 560.dp).weight(1.15f).fillMaxHeight().testTag("themes"), contentPadding = PaddingValues(vertical = 24.dp), verticalArrangement = gap) { themes() }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().testTag("training"), contentPadding = PaddingValues(16.dp), verticalArrangement = gap, horizontalAlignment = Alignment.CenterHorizontally) {
                start()
                themes()
            }
        }
    }
}

@Composable
private fun Puzzles(state: TrainUi, actions: TrainActions) = ForgeCard(Modifier.fillMaxWidth(), background = MaterialTheme.forge.spotlight) {
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ArtImage(Art.TARGET, 48.dp)
            Column {
                Overline(stringResource(R.string.train_strength))
                Text(digits(state.strength), style = MaterialTheme.typography.displaySmall)
            }
        }
        Quiet(if (state.solved == 0) stringResource(R.string.train_strength_new) else pluralStringResource(R.plurals.train_solved, state.solved, state.solved))
        PrimaryButton(stringResource(R.string.train_puzzles), { actions.train(StudyKind.PUZZLES) }, Modifier.fillMaxWidth(), art = Art.PUZZLE)
    }
}

@Composable
private fun Thinking(state: TrainUi, actions: TrainActions) = SectionCard(stringResource(R.string.train_thinking), art = Art.BRAIN) {
    Column {
        ListRow(Art.LENS, stringResource(StudyKind.THINKING.label), stringResource(R.string.train_thinking_detail), null, onClick = { actions.train(StudyKind.THINKING) })
        ListRow(
            Art.HOURGLASS,
            stringResource(StudyKind.CALCULATION.label),
            stringResource(R.string.train_calculation_detail),
            state.foreseen?.let { stringResource(R.string.train_foreseen, percent(it.share)) },
            onClick = { actions.train(StudyKind.CALCULATION) },
        )
        Switching(state.asksConfidence) {
            Row(
                Modifier.fillMaxWidth().toggleable(state.asksConfidence, role = Role.Switch, onValueChange = actions::askConfidence).padding(vertical = 8.dp),
                Arrangement.spacedBy(14.dp),
                Alignment.CenterVertically,
            ) {
                ArtImage(Art.DIE, 32.dp)
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.train_confidence), style = MaterialTheme.typography.titleSmall)
                    Quiet(
                        stringResource(
                            when (state.judgement) {
                                Judgement.OVERCONFIDENT -> R.string.train_overconfident
                                Judgement.HESITANT -> R.string.train_hesitant
                                Judgement.SOUND -> R.string.train_sound
                                null -> R.string.train_confidence_detail
                            },
                        ),
                    )
                }
                Switch(state.asksConfidence, onCheckedChange = null)
            }
        }
    }
}

@Composable
private fun InTheHead(state: TrainUi, actions: TrainActions) = SectionCard(stringResource(R.string.train_head), hoot = listOf(Mood.THINKING)) {
    Column {
        Quiet(stringResource(R.string.train_head_detail))
        for ((kind, detail) in HEAD) {
            val level = state.levels[kind] ?: 0
            ListRow(
                HEAD_ART.getValue(kind),
                stringResource(kind.label),
                stringResource(detail),
                if (level == 0) null else stringResource(R.string.train_level, level + 1),
                onClick = { actions.train(kind) },
            )
        }
    }
}

private val HEAD = listOf(
    StudyKind.SQUARES to R.string.train_squares_detail,
    StudyKind.FOLLOWING to R.string.train_following_detail,
    StudyKind.PLACING to R.string.train_placing_detail,
    StudyKind.STILL to R.string.train_still_detail,
    StudyKind.BLINDFOLD to R.string.train_blindfold_detail,
)

private val HEAD_ART = mapOf(StudyKind.SQUARES to Art.COMPASS, StudyKind.FOLLOWING to Art.SCROLL, StudyKind.STILL to Art.HOURGLASS, StudyKind.PLACING to Art.PAWN, StudyKind.BLINDFOLD to Art.SHIELD)

@Composable
private fun Themes(title: Int, themes: List<ThemeUi>, actions: TrainActions) = SectionCard(stringResource(title)) {
    Column {
        for (each in themes) ListRow(
            null,
            stringResource(THEMES.getValue(each.theme)),
            pluralStringResource(R.plurals.train_theme_size, each.size, each.size),
            each.accuracy?.let { stringResource(R.string.train_theme_share, percent(it.share)) },
            onClick = { actions.train(StudyKind.PUZZLES, each.theme) },
        )
    }
}

private fun percent(share: Double) = (share * 100).roundToInt()
