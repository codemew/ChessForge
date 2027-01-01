package com.chessforge.lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardDiagram
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.LocalMoveNotation
import com.chessforge.board.line
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.coach.spokenOpening
import com.chessforge.data.Note
import com.chessforge.data.RepertoireLine
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ForgeBackground
import com.chessforge.design.ForgeCard
import com.chessforge.design.ForgeIconButton
import com.chessforge.design.ListRow
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.design.SectionCard
import com.chessforge.design.forge
import com.chessforge.player.Mastery
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounding
import com.chessforge.design.R as DesignR

interface OpeningsActions {
    fun search(text: String)

    /** Puts the moves on the laboratory's board. */
    fun open(moves: List<Move>)

    /** Goes through the lines that are new or about to be forgotten. */
    fun practise()
    fun drop(line: RepertoireLine)
    fun leave()
}

/** The opening laboratory's front page: search, the own repertoire, and the openings Professor Hoot can explain. */
@Composable
fun OpeningsScreen(state: OpeningsUi?, actions: OpeningsActions, modifier: Modifier = Modifier) = Page(stringResource(R.string.lab_openings), actions::leave, modifier) {
    if (state == null) return@Page
    val notation = LocalMoveNotation.current
    LazyColumn(Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("openings"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(key = "search") {
            val card = MaterialTheme.forge.card
            OutlinedTextField(
                state.query, actions::search, Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.lab_search)) },
                supportingText = { Text(stringResource(R.string.lab_search_detail)) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = card, unfocusedContainerColor = card),
            )
        }
        val found = state.found
        if (found != null) {
            if (found.isEmpty()) item(key = "nothing") { Quiet(stringResource(R.string.lab_nothing), Modifier.padding(horizontal = 4.dp)) }
            items(found, key = { opening -> opening.moves.joinToString("") { it.uci } }) { opening ->
                ActionCard(
                    Art.BOOKS, opening.eco, spokenOpening(opening.name),
                    remember(opening, notation) { notation.line(Position.START, opening.moves) },
                    { actions.open(opening.moves) },
                )
            }
            return@LazyColumn
        }
        item(key = "repertoire") { Repertoire(state, actions) }
        for (side in Side.entries) item(key = side) {
            SectionCard(stringResource(if (side == Side.WHITE) R.string.lab_guides_white else R.string.lab_guides_black), art = if (side == Side.WHITE) Art.COMPASS else Art.SHIELD) {
                Column { for (guide in state.guides.filter { it.side == side }) ListRow(null, guide.name, guide.idea, null, onClick = { actions.open(guide.moves) }) }
            }
        }
    }
}

@Composable
private fun Repertoire(state: OpeningsUi, actions: OpeningsActions) = SectionCard(stringResource(R.string.lab_repertoire), art = Art.STAR) {
    val lines = Side.entries.flatMap { state.repertoire[it].orEmpty() }
    if (lines.isEmpty()) {
        Quiet(stringResource(R.string.lab_repertoire_empty))
        return@SectionCard
    }
    if (state.due > 0) PrimaryButton(pluralStringResource(R.plurals.lab_practise, state.due, state.due), actions::practise, Modifier.fillMaxWidth(), art = Art.PAWN)
    val notation = LocalMoveNotation.current
    Column {
        for (kept in lines) Row(verticalAlignment = Alignment.CenterVertically) {
            val name = spokenOpening(kept.line.name)
            val status = when {
                kept.studied?.isLearned != true -> stringResource(R.string.lab_line_new)
                kept.isDue -> stringResource(R.string.lab_line_due)
                kept.studied.mastery >= Mastery.RELIABLE -> stringResource(R.string.lab_line_kept)
                else -> stringResource(R.string.lab_line_learned)
            }
            ListRow(
                if (kept.line.side == Side.WHITE) Art.PAWN else Art.SHIELD,
                stringResource(if (kept.line.side == Side.WHITE) R.string.lab_line_white else R.string.lab_line_black, name),
                remember(kept.line, notation) { notation.line(Position.START, kept.line.moves) },
                status,
                Modifier.weight(1f),
                onClick = { actions.open(kept.line.moves) },
            )
            Sounding(Sound.REMOVE) { ForgeIconButton(DesignR.drawable.ic_delete, stringResource(R.string.lab_drop, name), { actions.drop(kept.line) }) }
        }
    }
}

interface NotesActions {
    fun begin()
    fun setUp()
    fun open(note: Note)

    /** Opens it and asks Stockfish at once. */
    fun ask(note: Note)

    /** Opens the page on which the pieces were put there. */
    fun change(note: Note)
    fun rename(note: Note, name: String)
    fun delete(note: Note)
    fun leave()
}

/** The laboratory's front page: an empty board, any position, and everything that has been saved. */
@Composable
fun NotesScreen(notes: List<Note>?, actions: NotesActions, modifier: Modifier = Modifier) = Page(stringResource(R.string.lab_title), actions::leave, modifier) {
    LazyColumn(Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("notes"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item(key = "begin") { ActionCard(Art.PAWN, null, stringResource(R.string.lab_begin), stringResource(R.string.lab_begin_detail), actions::begin) }
        item(key = "set up") { ActionCard(Art.COMPASS, null, stringResource(R.string.lab_set_up), stringResource(R.string.lab_set_up_detail), actions::setUp) }
        if (notes == null) return@LazyColumn
        if (notes.isEmpty()) item(key = "empty") { Quiet(stringResource(R.string.lab_notes_empty), Modifier.padding(horizontal = 4.dp)) }
        items(notes, key = { it.id }) { note ->
            SavedCard(note, actions)
        }
    }
}

/** A position somebody has set up, or variations they have tried, with the board they begin on. */
@Composable
private fun SavedCard(note: Note, actions: NotesActions) = ForgeCard(Modifier.fillMaxWidth(), { actions.open(note) }) {
    Row(Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        val notation = LocalMoveNotation.current
        val start = note.tree.start
        BoardDiagram(start, start.sideToMove, null, Modifier.size(84.dp), LocalBoardStyle.current.copy(showCoordinates = false))
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(note.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Quiet(stringResource(if (start.sideToMove == Side.WHITE) R.string.lab_white_moves else R.string.lab_black_moves))
            val line = remember(note, notation) { notation.line(start, note.tree.mainLine().take(12)) }
            if (line.isNotEmpty()) Quiet(line)
        }
        SavedMenu(note, actions)
    }
}

@Composable
private fun SavedMenu(note: Note, actions: NotesActions) {
    var isOpen by remember { mutableStateOf(false) }
    var isNaming by rememberSaveable { mutableStateOf(false) }
    Box {
        ForgeIconButton(DesignR.drawable.ic_more_vert, stringResource(R.string.lab_more_about, note.name), { isOpen = true })
        DropdownMenu(isOpen, { isOpen = false }, shape = MaterialTheme.shapes.medium) {
            @Composable
            fun item(icon: Int, label: Int, onClick: () -> Unit) =
                DropdownMenuItem({ Text(stringResource(label)) }, { isOpen = false; onClick() }, leadingIcon = { Icon(painterResource(icon), contentDescription = null) })
            item(DesignR.drawable.ic_lightbulb, R.string.lab_ask) { actions.ask(note) }
            // Moves would hang in the air if their board were changed.
            if (note.tree.branches.isEmpty()) item(DesignR.drawable.ic_board, R.string.lab_change) { actions.change(note) }
            item(DesignR.drawable.ic_history, R.string.lab_rename) { isNaming = true }
            Sounding(Sound.REMOVE) { item(DesignR.drawable.ic_delete, R.string.lab_delete) { actions.delete(note) } }
        }
    }
    if (isNaming) WordsDialog(stringResource(R.string.lab_rename), note.name, stringResource(R.string.lab_save_name), { isNaming = false }) { words ->
        words.trim().ifBlank { null }?.let { actions.rename(note, it) }
    }
}

@Composable
private fun Page(title: String, onLeave: () -> Unit, modifier: Modifier, content: @Composable () -> Unit) = ForgeBackground(modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenHeader(stringResource(R.string.lab_kind), title, Modifier.widthIn(max = 680.dp), onLeave, stringResource(R.string.lab_leave)) {
            // As wide as the way back, so that the title is in the middle.
            Box(Modifier.size(48.dp))
        }
        content()
    }
}
