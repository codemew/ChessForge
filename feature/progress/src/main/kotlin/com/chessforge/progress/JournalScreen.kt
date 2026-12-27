package com.chessforge.progress

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardDiagram
import com.chessforge.board.BoardMarks
import com.chessforge.board.LocalBoardStyle
import com.chessforge.data.EntryKind
import com.chessforge.data.JournalEntry
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeBackground
import com.chessforge.design.ForgeCard
import com.chessforge.design.ForgeIconButton
import com.chessforge.design.Overline
import com.chessforge.design.Pill
import com.chessforge.design.PillButton
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.design.SectionCard
import com.chessforge.design.forge
import com.chessforge.knowledge.JournalTheme
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounding
import com.chessforge.design.R as DesignR

interface JournalActions {
    fun write()
    fun open(entry: JournalEntry)

    /** Null shows every kind. */
    fun show(kind: EntryKind?)
    fun show(theme: JournalTheme)

    /** Opens the lesson with this id. */
    fun learn(lesson: String)
    fun leave()
}

/** The journal: the player's own words, for nobody else. */
@Composable
fun JournalScreen(ui: JournalUi?, actions: JournalActions, modifier: Modifier = Modifier) = Page(stringResource(R.string.progress_journal), actions::leave, modifier) {
    if (ui == null) return@Page
    LazyColumn(Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("journal"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(key = "write") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Quiet(stringResource(if (ui.total == 0) R.string.progress_journal_empty else R.string.progress_journal_private))
                PrimaryButton(stringResource(R.string.progress_write), actions::write, Modifier.fillMaxWidth(), art = Art.SCROLL)
            }
        }
        if (ui.themes.isNotEmpty()) item(key = "themes") { Themes(ui, actions) }
        if (ui.kinds.size > 1) item(key = "kinds") {
            FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
                Pill(stringResource(R.string.progress_all), ui.filter.kind == null, { actions.show(kind = null) })
                for (kind in ui.kinds) Pill(stringResource(kind.label), ui.filter.kind == kind, { actions.show(kind) })
            }
        }
        items(ui.entries, key = { it.id }) { EntryCard(it) { actions.open(it) } }
    }
}

/** What the player keeps writing about. The entries are one touch away, so that everybody can see for themselves. */
@Composable
private fun Themes(ui: JournalUi, actions: JournalActions) = SectionCard(stringResource(R.string.progress_themes), art = Art.LENS) {
    FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
        for ((theme, count) in ui.themes) Pill(stringResource(R.string.progress_theme, theme.name, count), ui.theme == theme, { actions.show(theme) })
    }
    val theme = ui.theme
    Quiet(theme?.advice ?: stringResource(R.string.progress_themes_detail))
    theme?.lesson?.let { PillButton(stringResource(R.string.progress_theme_lesson), { actions.learn(it) }) }
}

@Composable
private fun EntryCard(entry: JournalEntry, onClick: () -> Unit) = ForgeCard(Modifier.fillMaxWidth(), onClick) {
    Row(Modifier.padding(14.dp), Arrangement.spacedBy(14.dp)) {
        val position = entry.position
        if (position == null) {
            ArtImage(entry.kind.art, 36.dp)
        } else {
            BoardDiagram(position, position.sideToMove, null, Modifier.size(96.dp), LocalBoardStyle.current.forGame(entry.gameId ?: entry.id).copy(showCoordinates = false), BoardMarks.None)
        }
        Column(Modifier.weight(1f), Arrangement.spacedBy(3.dp)) {
            val written = DateUtils.formatDateTime(LocalContext.current, entry.writtenAtMillis, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH)
            Overline(stringResource(R.string.progress_entry, stringResource(entry.kind.label), written))
            Text(entry.text, style = MaterialTheme.typography.bodyLarge, maxLines = 5, overflow = TextOverflow.Ellipsis)
        }
    }
}

interface EntryActions {
    fun write(text: String)
    fun choose(kind: EntryKind)
    fun delete()

    /** Puts the position on the laboratory's board. */
    fun explore()
    fun leave()
}

/** One entry of the journal, being written. */
@Composable
fun EntryScreen(entry: JournalEntry?, actions: EntryActions, modifier: Modifier = Modifier) {
    var asking by rememberSaveable { mutableStateOf(false) }
    Page(
        stringResource(R.string.progress_entry_title), actions::leave, modifier,
        trailing = { ForgeIconButton(DesignR.drawable.ic_delete, stringResource(R.string.progress_delete), { asking = true }) },
    ) {
        if (entry == null) return@Page
        Column(Modifier.widthIn(max = 640.dp).verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(14.dp)) {
            FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
                for (kind in EntryKind.entries) Pill(stringResource(kind.label), entry.kind == kind, { actions.choose(kind) }, art = kind.art)
            }
            val card = MaterialTheme.forge.card
            OutlinedTextField(
                entry.text, actions::write, Modifier.fillMaxWidth().heightIn(min = 160.dp).testTag("entry"),
                placeholder = { Text(stringResource(entry.kind.question)) },
                keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = card, unfocusedContainerColor = card),
            )
            entry.position?.let { position ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    BoardDiagram(position, position.sideToMove, null, Modifier.size(168.dp), LocalBoardStyle.current.forGame(entry.gameId ?: entry.id), BoardMarks.None)
                    PillButton(stringResource(R.string.progress_explore), actions::explore)
                }
            }
            PrimaryButton(stringResource(R.string.progress_entry_done), actions::leave, Modifier.fillMaxWidth())
        }
    }
    if (asking) AlertDialog(
        onDismissRequest = { asking = false },
        title = { Text(stringResource(R.string.progress_delete_title)) },
        text = { Text(stringResource(R.string.progress_delete_detail)) },
        confirmButton = { Sounding(Sound.REMOVE) { TextButton({ asking = false; actions.delete() }) { Text(stringResource(R.string.progress_delete)) } } },
        dismissButton = { TextButton({ asking = false }) { Text(stringResource(R.string.progress_keep)) } },
    )
}

internal val EntryKind.label: Int
    get() = when (this) {
        EntryKind.PLAN -> R.string.progress_kind_plan
        EntryKind.CANDIDATES -> R.string.progress_kind_candidates
        EntryKind.IDEA -> R.string.progress_kind_idea
        EntryKind.MISTAKE -> R.string.progress_kind_mistake
        EntryKind.LESSON -> R.string.progress_kind_lesson
        EntryKind.OBSERVATION -> R.string.progress_kind_observation
    }

private val EntryKind.question: Int
    get() = when (this) {
        EntryKind.PLAN -> R.string.progress_ask_plan
        EntryKind.CANDIDATES -> R.string.progress_ask_candidates
        EntryKind.IDEA -> R.string.progress_ask_idea
        EntryKind.MISTAKE -> R.string.progress_ask_mistake
        EntryKind.LESSON -> R.string.progress_ask_lesson
        EntryKind.OBSERVATION -> R.string.progress_ask_observation
    }

private val EntryKind.art: Art
    get() = when (this) {
        EntryKind.PLAN -> Art.COMPASS
        EntryKind.CANDIDATES -> Art.PAWN
        EntryKind.IDEA -> Art.BULB
        EntryKind.MISTAKE -> Art.WARNING
        EntryKind.LESSON -> Art.STAR
        EntryKind.OBSERVATION -> Art.LENS
    }

@Composable
internal fun Page(
    title: String,
    onLeave: () -> Unit,
    modifier: Modifier,
    width: Dp = 680.dp,
    trailing: @Composable () -> Unit = { Box(Modifier.size(48.dp)) },
    content: @Composable () -> Unit,
) =
    ForgeBackground(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            ScreenHeader(stringResource(R.string.progress_title), title, Modifier.widthIn(max = width), onLeave, stringResource(R.string.progress_back)) { trailing() }
            content()
        }
    }
