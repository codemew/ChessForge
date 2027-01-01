package com.chessforge.lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.analysis.MoveReview
import com.chessforge.board.BoardMarks
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.board.Chessboard
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.coach.spokenOpening
import com.chessforge.design.Art
import com.chessforge.design.ForgeBackground
import com.chessforge.design.Pill
import com.chessforge.design.ScreenHeader
import com.chessforge.design.TileButton
import com.chessforge.engine.EngineLine
import com.chessforge.knowledge.Trap
import com.chessforge.play.gameTitle
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounding
import com.chessforge.study.AngleSheet
import com.chessforge.study.GameButton
import com.chessforge.study.GameMetrics
import com.chessforge.study.Hinge
import com.chessforge.study.StudyPage
import com.chessforge.study.ViewSwitch
import com.chessforge.study.canTiltBoard
import com.chessforge.board.R as BoardR
import com.chessforge.design.R as DesignR
import com.chessforge.study.R as StudyR

interface LabActions {
    fun play(move: Move)
    fun follow(line: EngineLine)

    /** Shows what Stockfish would have played instead. */
    fun showBetter(review: MoveReview)
    fun goTo(path: List<Move>)
    fun back()
    fun forward()
    fun returnToGame()
    fun show(panel: LabPanel)
    fun flip()
    fun remove()
    fun promote()
    fun comment(words: String)
    fun save(name: String)
    fun ask(isWanted: Boolean)
    fun keep(side: Side)
    fun learn(trap: Trap)

    /** Goes through the opening with Professor Hoot, from here on. */
    fun spar()

    /** Opens the page on which pieces can be put anywhere, beginning with what is on the board. */
    fun setUp()

    /** Starts a game against the computer from here. */
    fun playOn()
    fun share()

    /** Opens the journal for the position on the board. */
    fun write()

    /** From the board on a table to the flat one, or back. */
    fun changeView()
    fun leave()
}

/** A board to try things on: what if? The real game, one's own ideas and Stockfish's are kept apart by their colours. */
@Composable
fun LabScreen(state: LabUi?, actions: LabActions, modifier: Modifier = Modifier, hinge: Hinge? = null, hasTeacher: Boolean = true) {
    if (state == null) return ForgeBackground(modifier.fillMaxSize()) {}
    val keys = Modifier.onPreviewKeyEvent { event ->
        val isDown = event.type == KeyEventType.KeyDown
        when {
            isDown && event.key == Key.PageUp -> true.also { actions.back() }
            isDown && event.key == Key.PageDown -> true.also { actions.forward() }
            else -> false
        }
    }
    StudyPage(
        state.name ?: "lab",
        { LabHeader(state, actions) },
        listOf(
            GameButton(stringResource(R.string.lab_back), Art.BACK, isEnabled = state.path.isNotEmpty(), onClick = actions::back),
            GameButton(stringResource(R.string.lab_forward), Art.PAWN, isMain = true, isEnabled = state.next.isNotEmpty(), onClick = actions::forward),
        ),
        { room -> Panels(state, actions, hasTeacher, room) },
        modifier.then(keys),
        hinge,
    ) { place ->
        val best = state.engine.lines.firstOrNull()?.move?.takeIf { state.panel == LabPanel.ENGINE && state.position.isLegal(it) }
        Chessboard(
            position = state.position,
            orientation = state.orientation,
            modifier = place,
            style = LocalBoardStyle.current,
            lastMove = state.lastMove,
            marks = if (best == null) BoardMarks.None else BoardMarks(arrows = mapOf(best to Mark.GOOD)),
            interactive = true,
            onMove = actions::play,
        )
    }
}

@Composable
private fun LabHeader(ui: LabUi, actions: LabActions) {
    var dialog by rememberSaveable { mutableStateOf<LabDialog?>(null) }
    BoxWithConstraints {
        ScreenHeader(
            when {
                ui.isInGame -> stringResource(R.string.lab_in_game)
                ui.game.isNotEmpty() -> pluralStringResource(R.plurals.lab_departed, ui.departure, ui.departure)
                else -> stringResource(R.string.lab_kind)
            },
            title(ui),
            Modifier.height(GameMetrics.Header),
            onBack = actions::leave,
            backLabel = stringResource(R.string.lab_leave),
            titleModifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("status"),
        ) {
            // On a narrow panel the words need the room, and the menu has the same switch.
            val showView = this@BoxWithConstraints.maxWidth >= 330.dp
            if (showView) ViewSwitch(actions::changeView)
            LabMenu(ui, actions, offerView = !showView) { dialog = it }
        }
    }
    when (dialog) {
        null -> Unit
        LabDialog.SAVE -> WordsDialog(stringResource(R.string.lab_save), title(ui), stringResource(R.string.lab_save_name), { dialog = null }) { actions.save(it.ifBlank { return@WordsDialog }) }
        LabDialog.COMMENT -> WordsDialog(
            stringResource(R.string.lab_comment), if (ui.path.isEmpty()) ui.tree.introduction else ui.branch?.comment.orEmpty(), stringResource(R.string.lab_comment_label), { dialog = null }, actions::comment,
        )
    }
}

private enum class LabDialog { SAVE, COMMENT }

@Composable
private fun title(ui: LabUi): String = ui.name ?: ui.mode?.let { gameTitle(it) } ?: ui.opening?.name?.let { spokenOpening(it.name) } ?: stringResource(R.string.lab_title)

@Composable
private fun LabMenu(ui: LabUi, actions: LabActions, offerView: Boolean, onDialog: (LabDialog) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var showAngle by rememberSaveable { mutableStateOf(false) }
    Box {
        TileButton(DesignR.drawable.ic_more_vert, stringResource(R.string.lab_more), { open = true })
        DropdownMenu(open, { open = false }, shape = MaterialTheme.shapes.medium) {
            @Composable
            fun item(icon: Int, label: Int, enabled: Boolean = true, onClick: () -> Unit) = DropdownMenuItem(
                text = { Text(stringResource(label)) },
                leadingIcon = { Icon(painterResource(icon), contentDescription = null) },
                enabled = enabled,
                onClick = { open = false; onClick() },
            )
            if (offerView) item(DesignR.drawable.ic_board, if (LocalBoardStyle.current.isTilted) StudyR.string.study_view_flat else StudyR.string.study_view_table, onClick = actions::changeView)
            if (canTiltBoard()) item(DesignR.drawable.ic_board, BoardR.string.board_angle) { showAngle = true }
            item(DesignR.drawable.ic_history, R.string.lab_save, ui.tree.branches.isNotEmpty()) { onDialog(LabDialog.SAVE) }
            item(DesignR.drawable.ic_lightbulb, R.string.lab_comment) { onDialog(LabDialog.COMMENT) }
            item(DesignR.drawable.ic_history, R.string.lab_write, onClick = actions::write)
            item(DesignR.drawable.ic_first_page, R.string.lab_promote, !ui.isInGame && ui.path.isNotEmpty(), actions::promote)
            Sounding(Sound.REMOVE) { item(DesignR.drawable.ic_delete, R.string.lab_remove, !ui.isInGame && ui.path.isNotEmpty(), actions::remove) }
            item(DesignR.drawable.ic_swap_vert, R.string.lab_flip, onClick = actions::flip)
            item(DesignR.drawable.ic_board, R.string.lab_set_up, onClick = actions::setUp)
            item(DesignR.drawable.ic_play_arrow, R.string.lab_play_on, ui.position.terminalState == null, actions::playOn)
            item(DesignR.drawable.ic_share, R.string.lab_share, ui.tree.branches.isNotEmpty(), actions::share)
        }
    }
    if (showAngle) AngleSheet(onDismiss = { showAngle = false })
}

/** Asks for a line of text. */
@Composable
internal fun WordsDialog(title: String, before: String, label: String, onDone: () -> Unit, onWords: (String) -> Unit) {
    var words by rememberSaveable { mutableStateOf(before) }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(title) },
        text = { OutlinedTextField(words, { words = it.take(MOST_WORDS) }, Modifier.fillMaxWidth(), label = { Text(label) }, shape = MaterialTheme.shapes.small) },
        confirmButton = { TextButton({ onWords(words); onDone() }) { Text(stringResource(R.string.lab_ok)) } },
        dismissButton = { TextButton(onDone) { Text(stringResource(R.string.lab_cancel)) } },
    )
}

private const val MOST_WORDS = 500

@Composable
private fun Panels(ui: LabUi, actions: LabActions, hasTeacher: Boolean, modifier: Modifier) = BoxWithConstraints(modifier) {
    val height = maxHeight
    Column(Modifier.fillMaxSize(), Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().selectableGroup(), Arrangement.spacedBy(8.dp)) {
            for ((panel, label) in PANELS) Pill(stringResource(label), panel == ui.panel, { actions.show(panel) }, Modifier.weight(1f))
        }
        // The opening is explained in words of its own, and the moves need their room more than he does.
        // On a phone two boards side by side need it as well.
        val isCrowded = ui.panel == LabPanel.OPENING || ui.panel == LabPanel.ENGINE && ui.engine.isOn && height < 460.dp
        if (hasTeacher && !isCrowded && height >= 300.dp) Company(ui, if (height >= 360.dp) 96.dp else 72.dp)
        val room = Modifier.fillMaxWidth().weight(1f)
        when (ui.panel) {
            LabPanel.MOVES -> MovesPanel(ui, actions, room)
            LabPanel.ENGINE -> EnginePanel(ui, actions, room)
            LabPanel.OPENING -> OpeningPanel(ui, actions, room)
        }
    }
}

private val PANELS = listOf(LabPanel.MOVES to R.string.lab_moves, LabPanel.ENGINE to R.string.lab_engine, LabPanel.OPENING to R.string.lab_opening)
