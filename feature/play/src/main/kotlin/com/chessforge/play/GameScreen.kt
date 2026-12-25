package com.chessforge.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chessforge.board.Chessboard
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Side
import com.chessforge.design.ForgeIconButton
import com.chessforge.game.GameMode
import kotlinx.coroutines.delay
import com.chessforge.design.R as DesignR

/** Time for the last move to be seen before the board turns to the next player. */
private const val TURN_DELAY_MILLIS = 550L

/**
 * The game, laid out for whatever space there is. Holds no game state of its own, so changing the size,
 * orientation or fold only moves things around.
 *
 * @param hinge a fold dividing the window, in window coordinates.
 */
@Composable
fun GameScreen(ui: GameUiState, actions: GameActions, modifier: Modifier = Modifier, hinge: Hinge? = null) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    // Keyboard shortcuts work from the start, before anything on the screen has been touched.
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Surface(
        modifier
            .fillMaxSize()
            // People think for longer than a screen stays on by itself.
            .then(if (ui.game.isOver && ui.review?.isWorking != true) Modifier else Modifier.keepScreenOn())
            .onPreviewKeyEvent { handleShortcut(it, ui, actions) }
            .focusRequester(focus)
            .focusTarget(),
        color = MaterialTheme.colorScheme.background,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
            val left = insets.calculateLeftPadding(LocalLayoutDirection.current)
            val top = insets.calculateTopPadding()
            val localHinge = hinge?.let {
                val shift = if (it.isVertical) left else top
                it.copy(start = it.start - shift, end = it.end - shift)
            }
            val orientation = settledOrientation(ui)
            when (val layout = chooseGameLayout(maxWidth, maxHeight, localHinge)) {
                is GameLayout.Stacked -> Stacked(ui, actions, layout, orientation, maxWidth)
                is GameLayout.SideBySide -> SideBySide(ui, actions, layout, orientation)
                is GameLayout.ThreePane -> ThreePane(ui, actions, layout, orientation)
                is GameLayout.Book -> Book(ui, actions, layout, orientation)
                is GameLayout.Tabletop -> Tabletop(ui, actions, layout, orientation)
                is GameLayout.Scrolling -> Scrolling(ui, actions, layout, orientation)
            }
        }
    }
}

/** Ctrl+Z and Ctrl+Y as everywhere else, Page Up and Page Down to browse, F to turn the board, H for a hint. */
private fun handleShortcut(event: KeyEvent, ui: GameUiState, actions: GameActions): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    val redo = event.key == Key.Y || (event.key == Key.Z && event.isShiftPressed)
    when {
        event.isCtrlPressed && redo -> if (ui.canRedo) actions.redo()
        event.isCtrlPressed && event.key == Key.Z -> if (ui.canUndo) actions.undo()
        event.isCtrlPressed -> return false
        event.key == Key.PageUp -> if (ui.cursor > 0) actions.browse(ui.cursor - 1)
        event.key == Key.PageDown -> if (ui.cursor < ui.cursorEnd) actions.browse(ui.cursor + 1)
        event.key == Key.MoveHome -> actions.browse(0)
        event.key == Key.MoveEnd -> actions.browse(ui.cursorEnd)
        event.key == Key.H -> if (ui.canAskCoach) actions.askCoach()
        event.key == Key.F -> actions.flipBoard()
        else -> return false
    }
    return true
}

/** Follows [GameUiState.orientation], but after a move waits until the move has been seen. */
@Composable
private fun settledOrientation(ui: GameUiState): Side {
    var settled by remember(ui.flipped, ui.mode) { mutableStateOf(ui.orientation) }
    LaunchedEffect(ui.orientation) {
        if (settled != ui.orientation) {
            delay(TURN_DELAY_MILLIS)
            settled = ui.orientation
        }
    }
    return settled
}

@Composable
private fun GameBoard(ui: GameUiState, actions: GameActions, orientation: Side, size: Dp) {
    Chessboard(
        position = ui.position,
        orientation = orientation,
        modifier = Modifier.size(size),
        style = LocalBoardStyle.current,
        lastMove = ui.lastMove,
        marks = currentMarks(ui),
        interactive = ui.boardIsPlayable,
        upsideDownSide = orientation.opposite.takeIf { ui.isFaceToFace },
        onMove = actions::play,
    )
}

@Composable
private fun FarPlayer(ui: GameUiState, orientation: Side, modifier: Modifier = Modifier) =
    PlayerStrip(ui, orientation.opposite, if (ui.isFaceToFace) modifier.rotate(180f) else modifier)

@Composable
private fun NearPlayer(ui: GameUiState, orientation: Side, modifier: Modifier = Modifier) = PlayerStrip(ui, orientation, modifier)

@Composable
private fun Stacked(ui: GameUiState, actions: GameActions, layout: GameLayout.Stacked, orientation: Side, width: Dp) {
    val notice = notice(ui, actions)
    var showMoves by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        TitleBar(ui, actions, Modifier.fillMaxWidth())
        FarPlayer(ui, orientation, Modifier.width(layout.board))
        GameBoard(ui, actions, orientation, layout.board)
        NearPlayer(ui, orientation, Modifier.width(layout.board))
        if (layout.scoreSheet) {
            val sheet = Modifier.weight(1f).padding(horizontal = GameMetrics.Gutter)
            if (width >= GameMetrics.MinPanel * 2 + GameMetrics.Gutter * 3) {
                Row(sheet, Arrangement.spacedBy(GameMetrics.Gutter)) {
                    ScoreSheet(ui, actions::view, Modifier.weight(1f).fillMaxHeight())
                    CoachOr(ui, actions, Modifier.weight(1f), both = false) { modifier ->
                        Column(modifier, Arrangement.spacedBy(GameMetrics.Gutter)) {
                            if (notice != null) Notice(notice)
                            GameFacts(ui)
                        }
                    }
                }
            } else {
                Column(sheet, Arrangement.spacedBy(8.dp)) {
                    if (notice != null) Notice(notice)
                    CoachOr(ui, actions, Modifier.fillMaxWidth().weight(1f)) { ScoreSheet(ui, actions::view, it) }
                }
            }
        } else {
            CoachOr(ui, actions, Modifier.fillMaxWidth().weight(1f).padding(horizontal = 8.dp, vertical = 4.dp), both = false) { modifier ->
                Spacer(modifier)
            }
            if (!ui.coachSpeaks) {
                if (notice != null) {
                    Notice(notice, Modifier.padding(horizontal = 8.dp))
                } else {
                    MoveStrip(ui, actions::view, onExpand = { showMoves = true })
                }
            }
        }
        Row(Modifier.fillMaxWidth().height(GameMetrics.ControlBar), verticalAlignment = Alignment.CenterVertically) {
            PlayControls(ui, actions, Modifier.weight(playControlCount(ui).toFloat()))
            BrowseControls(ui, actions, Modifier.weight(2f), ends = false)
        }
    }
    if (showMoves) MovesSheet(ui, actions, onDismiss = { showMoves = false })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MovesSheet(ui: GameUiState, actions: GameActions, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismiss) {
        Column(Modifier.padding(horizontal = 16.dp).navigationBarsPadding()) {
            Text(stringResource(R.string.play_moves), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            ScoreSheet(ui, actions::view, Modifier.padding(vertical = 12.dp).fillMaxWidth().heightIn(max = 420.dp))
            BrowseControls(ui, actions, Modifier.fillMaxWidth())
        }
    }
}

/** Title, players, moves and controls in one column beside the board. */
@Composable
private fun SidePanel(ui: GameUiState, actions: GameActions, orientation: Side, modifier: Modifier = Modifier, players: Boolean = true) {
    BoxWithConstraints(modifier.fillMaxHeight()) {
        // In a low window the coach needs the space more than the names do.
        val showPlayers = players && !(ui.coachSpeaks && maxHeight < GameMetrics.MinThreePaneHeight)
        Column(Modifier.fillMaxSize()) {
            TitleBar(ui, actions)
            if (showPlayers) FarPlayer(ui, orientation)
            notice(ui, actions)?.let { Notice(it, Modifier.padding(bottom = 8.dp)) }
            CoachOr(ui, actions, Modifier.fillMaxWidth().weight(1f)) { ScoreSheet(ui, actions::view, it) }
            if (showPlayers) NearPlayer(ui, orientation)
            Controls(ui, actions)
        }
    }
}

/** Both control rows, side by side when there is room and one above the other when there is not. */
@Composable
private fun Controls(ui: GameUiState, actions: GameActions, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth >= 48.dp * (playControlCount(ui) + 4)) {
            Row(Modifier.fillMaxWidth().height(GameMetrics.ControlBar), verticalAlignment = Alignment.CenterVertically) {
                PlayControls(ui, actions, Modifier.weight(playControlCount(ui).toFloat()))
                BrowseControls(ui, actions, Modifier.weight(4f))
            }
        } else {
            Column(Modifier.fillMaxWidth()) {
                BrowseControls(ui, actions, Modifier.fillMaxWidth())
                PlayControls(ui, actions, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SideBySide(ui: GameUiState, actions: GameActions, layout: GameLayout.SideBySide, orientation: Side) {
    Row(
        Modifier.fillMaxSize().padding(GameMetrics.Gutter),
        Arrangement.spacedBy(GameMetrics.Gutter, Alignment.CenterHorizontally),
        Alignment.CenterVertically,
    ) {
        GameBoard(ui, actions, orientation, layout.board)
        SidePanel(ui, actions, orientation, Modifier.width(layout.panel))
    }
}

@Composable
private fun ThreePane(ui: GameUiState, actions: GameActions, layout: GameLayout.ThreePane, orientation: Side) {
    Row(
        Modifier.fillMaxSize().padding(GameMetrics.Gutter),
        Arrangement.spacedBy(GameMetrics.Gutter, Alignment.CenterHorizontally),
        Alignment.CenterVertically,
    ) {
        Column(Modifier.width(layout.panel).fillMaxHeight()) {
            TitleBar(ui, actions, menu = false)
            FarPlayer(ui, orientation)
            CoachOr(ui, actions, Modifier.fillMaxWidth().weight(1f).padding(vertical = 8.dp), both = false) { modifier ->
                Column(modifier, Arrangement.spacedBy(GameMetrics.Gutter, Alignment.CenterVertically)) {
                    notice(ui, actions)?.let { Notice(it) }
                    GameFacts(ui)
                }
            }
            NearPlayer(ui, orientation)
        }
        GameBoard(ui, actions, orientation, layout.board)
        Column(Modifier.width(layout.panel).fillMaxHeight()) {
            Row(Modifier.height(GameMetrics.TitleBar), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.play_moves),
                    Modifier.weight(1f).padding(start = 12.dp).semantics { heading() },
                    style = MaterialTheme.typography.titleMedium,
                )
                GameMenu(ui, actions)
            }
            ScoreSheet(ui, actions::view, Modifier.fillMaxWidth().weight(1f))
            Controls(ui, actions, Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun Book(ui: GameUiState, actions: GameActions, layout: GameLayout.Book, orientation: Side) {
    Row(Modifier.fillMaxSize()) {
        Column(
            Modifier.width(layout.hinge.start).fillMaxHeight(),
            Arrangement.Center,
            Alignment.CenterHorizontally,
        ) {
            FarPlayer(ui, orientation, Modifier.width(layout.board))
            GameBoard(ui, actions, orientation, layout.board)
            NearPlayer(ui, orientation, Modifier.width(layout.board))
        }
        Spacer(Modifier.width(layout.hinge.end - layout.hinge.start))
        SidePanel(ui, actions, orientation, Modifier.weight(1f).padding(horizontal = GameMetrics.Gutter), players = false)
    }
}

@Composable
private fun Tabletop(ui: GameUiState, actions: GameActions, layout: GameLayout.Tabletop, orientation: Side) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(layout.hinge.start), Alignment.Center) { GameBoard(ui, actions, orientation, layout.board) }
        Spacer(Modifier.height(layout.hinge.end - layout.hinge.start))
        SidePanel(ui, actions, orientation, Modifier.weight(1f).padding(horizontal = GameMetrics.Gutter))
    }
}

@Composable
private fun Scrolling(ui: GameUiState, actions: GameActions, layout: GameLayout.Scrolling, orientation: Side) {
    var showMoves by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        TitleBar(ui, actions, Modifier.fillMaxWidth())
        FarPlayer(ui, orientation)
        GameBoard(ui, actions, orientation, layout.board)
        NearPlayer(ui, orientation)
        notice(ui, actions)?.let { Notice(it, Modifier.padding(horizontal = 8.dp)) }
        CoachInline(ui, actions, Modifier.padding(horizontal = 8.dp))
        MoveStrip(ui, actions::view, onExpand = { showMoves = true })
        Controls(ui, actions)
    }
    if (showMoves) MovesSheet(ui, actions, onDismiss = { showMoves = false })
}

private enum class Question { RESIGN, DRAW }

/** The less frequent actions, and the questions asked before the final ones. */
@Composable
internal fun GameMenu(ui: GameUiState, actions: GameActions) {
    var open by remember { mutableStateOf(false) }
    var question by rememberSaveable { mutableStateOf<Question?>(null) }
    val ongoing = !ui.game.isOver

    Box {
        ForgeIconButton(DesignR.drawable.ic_more_vert, stringResource(R.string.play_more), { open = true })
        DropdownMenu(open, onDismissRequest = { open = false }) {
            @Composable
            fun item(icon: Int, label: Int, onClick: () -> Unit) = DropdownMenuItem(
                text = { Text(stringResource(label)) },
                leadingIcon = { Icon(painterResource(icon), contentDescription = null) },
                onClick = { open = false; onClick() },
            )
            if (ongoing) {
                if (ui.mode is GameMode.TwoPlayers) item(DesignR.drawable.ic_handshake, R.string.play_agree_draw) { question = Question.DRAW }
                item(DesignR.drawable.ic_flag, R.string.play_resign) { question = Question.RESIGN }
            } else {
                if (ui.canReview && ui.review == null) item(DesignR.drawable.ic_lightbulb, R.string.play_review, actions::review)
                item(DesignR.drawable.ic_play_arrow, R.string.play_play_again, actions::playAgain)
            }
            if (ui.game.plies.isNotEmpty()) item(DesignR.drawable.ic_share, R.string.play_share, actions::share)
        }
    }

    when (question.takeIf { ongoing }) {
        null -> Unit
        Question.RESIGN -> Confirmation(
            title = stringResource(R.string.play_resign_title),
            body = if (ui.mode is GameMode.VersusComputer) {
                stringResource(R.string.play_resign_computer)
            } else {
                stringResource(R.string.play_resign_local, playerName(ui.mode, ui.game.sideToMove))
            },
            confirm = stringResource(R.string.play_resign),
            onConfirm = actions::resign,
            onDismiss = { question = null },
        )
        Question.DRAW -> Confirmation(
            title = stringResource(R.string.play_draw_title),
            body = stringResource(R.string.play_draw_body),
            confirm = stringResource(R.string.play_agree),
            onConfirm = actions::agreeDraw,
            onDismiss = { question = null },
        )
    }
}

@Composable
private fun Confirmation(title: String, body: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = { TextButton({ onDismiss(); onConfirm() }) { Text(confirm) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.play_keep_playing)) } },
    )
}
