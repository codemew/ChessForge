package com.chessforge.play

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chessforge.board.Chessboard
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.lossMillis
import com.chessforge.chess.Side
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeBackground
import com.chessforge.design.Heard
import com.chessforge.design.TileButton
import com.chessforge.design.isCalm
import com.chessforge.design.rememberHeard
import com.chessforge.game.GameMode
import com.chessforge.sound.LocalSounds
import com.chessforge.sound.LocalTalking
import com.chessforge.sound.Sound
import com.chessforge.sound.SoundOnce
import com.chessforge.study.AngleSheet
import com.chessforge.study.ButtonRow
import com.chessforge.study.CardContent
import com.chessforge.study.CardSpace
import com.chessforge.study.CoachCard
import com.chessforge.study.GameLayout
import com.chessforge.study.GameMetrics
import com.chessforge.study.Hinge
import com.chessforge.study.SoundOfCard
import com.chessforge.study.canTiltBoard
import com.chessforge.study.chooseGameLayout
import com.chessforge.study.leastCardHeight
import kotlinx.coroutines.delay
import com.chessforge.board.R as BoardR
import com.chessforge.design.R as DesignR
import com.chessforge.study.R as StudyR

/** Time for the last move to be seen before the board turns to the next player. */
private const val TURN_DELAY_MILLIS = 550L

/** Time for the last move to be seen before the result is celebrated. */
private const val RESULT_DELAY_MILLIS = 1_100L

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
    val chosen = LocalBoardStyle.current
    val style = remember(chosen, ui.session.record.id, ui.isFaceToFace) {
        // A board that leans towards one player would lean away from the other.
        chosen.forGame(ui.session.record.id).copy(isTilted = chosen.isTilted && !ui.isFaceToFace)
    }
    var asking by rememberSaveable { mutableStateOf<Question?>(null) }
    val isCalm = isCalm()
    // How long it takes until what the computer has taken is gone. Nobody comments on it, or on the end of the game, before that.
    val loss = remember(ui.lastReply, ui.showsLosses, style) { ui.lastReply?.takeIf { ui.showsLosses && !isCalm }?.let { style.lossMillis(it.before, it.move) } ?: 0 }
    var resultShown by rememberResultShown(ui, loss)
    // Kept here, because every layout has its own card and unfolding the phone is nothing to talk about.
    val heard = rememberHeard()
    val isResultShown = resultShown && ui.game.isOver && ui.review == null
    if (ui.game.plies.isEmpty() && !ui.game.isOver) SoundOnce("${ui.session.record.id} begins", Sound.START)
    CompositionLocalProvider(LocalBoardStyle provides style) {
        ForgeBackground(
            modifier
                .fillMaxSize()
                // People think for longer than a screen stays on by itself.
                .then(if (ui.game.isOver && ui.review?.isWorking != true) Modifier else Modifier.keepScreenOn())
                .onPreviewKeyEvent { handleShortcut(it, ui, actions) }
                .focusRequester(focus)
                .focusTarget(),
        ) {
            // What lies behind the result cannot be seen, so it is not read out either.
            val covered = if (isResultShown) Modifier.clearAndSetSemantics {} else Modifier
            BoxWithConstraints(covered.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
                val left = insets.calculateLeftPadding(LocalLayoutDirection.current)
                val top = insets.calculateTopPadding()
                val localHinge = hinge?.let {
                    val shift = if (it.isVertical) left else top
                    it.copy(start = it.start - shift, end = it.end - shift)
                }
                val orientation = settledOrientation(ui)
                val parts = GameParts(ui, actions, orientation, heard, loss) { asking = it }
                when (val layout = chooseGameLayout(maxWidth, maxHeight, localHinge, style.aspect)) {
                    is GameLayout.Stacked -> parts.Stacked(layout)
                    is GameLayout.SideBySide -> parts.SideBySide(layout)
                    is GameLayout.Book -> parts.Book(layout)
                    is GameLayout.Tabletop -> parts.Tabletop(layout)
                    is GameLayout.Scrolling -> parts.Scrolling(layout)
                }
            }
            AnimatedVisibility(isResultShown, enter = fadeIn(), exit = fadeOut()) {
                GameOver(ui, actions, onLook = { resultShown = false }, onDescribe = { asking = Question.DETAILS })
            }
        }
        Questions(ui, actions, asking) { asking = null }
    }
}

/** Whether the result is being shown. A game that ends while someone is looking is celebrated once; one opened later shows its board at once. */
@Composable
private fun rememberResultShown(ui: GameUiState, loss: Long): MutableState<Boolean> {
    var isTold by rememberSaveable { mutableStateOf(ui.game.isOver) }
    val shown = rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(ui.game.isOver) {
        if (!ui.game.isOver) isTold = false
        if (isTold || !ui.game.isOver) return@LaunchedEffect
        delay(RESULT_DELAY_MILLIS + loss)
        isTold = true
        shown.value = true
    }
    return shown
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

/** The parts of the screen, put together differently by each layout. */
private class GameParts(val ui: GameUiState, val actions: GameActions, val orientation: Side, val heard: Heard, val loss: Long, val onAsk: (Question) -> Unit) {

    @Composable
    fun Board(width: Dp) = Chessboard(
        position = ui.position,
        orientation = orientation,
        modifier = Modifier.size(width, width * LocalBoardStyle.current.aspect),
        style = LocalBoardStyle.current,
        lastMove = ui.lastMove,
        marks = currentMarks(ui),
        interactive = ui.boardIsPlayable,
        upsideDownSide = orientation.opposite.takeIf { ui.isFaceToFace },
        seen = if (ui.isBlindfold) emptyMap() else null,
        showsLosses = ui.showsLosses,
        onMove = actions::play,
    )

    @Composable
    fun Far(modifier: Modifier = Modifier, compact: Boolean = false) =
        PlayerRow(ui, orientation.opposite, if (ui.isFaceToFace) modifier.rotate(180f) else modifier, compact)

    @Composable
    fun Near(modifier: Modifier = Modifier, compact: Boolean = false) = PlayerRow(ui, orientation, modifier, compact)

    /** Between two people the board is all there is, until the game is over or someone looks back. */
    val showsMoves = ui.mode !is GameMode.TwoPlayers || ui.game.isOver || ui.isLookingBack

    @Composable
    fun Buttons() = ButtonRow(gameButtons(ui, actions, onAsk))

    @Composable
    fun card(): CardContent? = (notice(ui) ?: coachContent(ui, actions, onAsk)).also { SoundOfCard(it, heard, after = loss) }

    @Composable
    fun Stacked(layout: GameLayout.Stacked) {
        val card = card()
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            GameHeader(ui, actions, onAsk)
            // Without a teacher below, the board moves to the middle.
            if (!showsMoves) Spacer(Modifier.weight(1f))
            Far(Modifier.width(layout.board))
            Board(layout.board)
            Near(Modifier.width(layout.board))
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), Alignment.TopCenter) {
                val both = card != null && maxHeight >= GameMetrics.MoveRow + leastCardHeight(card, minOf(maxWidth, 640.dp) - 24.dp)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (showsMoves && (both || card == null)) MoveRow(ui, actions, Modifier.padding(horizontal = 4.dp))
                    if (card != null) CardSpace(card, Modifier.weight(1f, fill = false).widthIn(max = 640.dp).padding(horizontal = 12.dp))
                }
            }
            Buttons()
        }
    }

    /** Everything but the board, in one column beside it. */
    @Composable
    fun Panel(modifier: Modifier = Modifier, players: Boolean = true) {
        val card = card()
        BoxWithConstraints(modifier.fillMaxHeight()) {
            val isLow = maxHeight < GameMetrics.LowPanel
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                GameHeader(ui, actions, onAsk)
                if (players && isLow) {
                    Row {
                        Far(Modifier.weight(1f), compact = true)
                        Near(Modifier.weight(1f), compact = true)
                    }
                } else if (players) {
                    Far()
                }
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                    val room = maxHeight
                    val least = if (card == null) 0.dp else leastCardHeight(card, maxWidth)
                    val sheet = GameMetrics.MinScoreSheet + GameMetrics.MoveRow
                    val both = room >= least + sheet + 8.dp
                    Column(Modifier.fillMaxSize(), Arrangement.spacedBy(8.dp)) {
                        if (showsMoves && (card == null || both)) {
                            if (room >= sheet) {
                                ScoreSheet(ui, actions::view, Modifier.fillMaxWidth().weight(1f))
                                BrowseControls(ui, actions, Modifier.fillMaxWidth())
                            } else {
                                MoveRow(ui, actions)
                            }
                        }
                        if (card != null) CardSpace(card, Modifier.heightIn(max = if (both) maxOf(least, room * if (card.isAside) 0.3f else 0.55f) else room))
                    }
                }
                if (players && !isLow) Near()
                Buttons()
            }
        }
    }

    @Composable
    fun SideBySide(layout: GameLayout.SideBySide) = Row(
        Modifier.fillMaxSize().padding(GameMetrics.Gutter),
        Arrangement.spacedBy(GameMetrics.Gutter, Alignment.CenterHorizontally),
        Alignment.CenterVertically,
    ) {
        Board(layout.board)
        Panel(Modifier.width(layout.panel))
    }

    @Composable
    fun Book(layout: GameLayout.Book) = Row(Modifier.fillMaxSize()) {
        Column(Modifier.width(layout.hinge.start).fillMaxHeight(), Arrangement.Center, Alignment.CenterHorizontally) {
            Far(Modifier.width(layout.board))
            Board(layout.board)
            Near(Modifier.width(layout.board))
        }
        Spacer(Modifier.width(layout.hinge.end - layout.hinge.start))
        Panel(Modifier.weight(1f).padding(horizontal = 6.dp), players = false)
    }

    @Composable
    fun Tabletop(layout: GameLayout.Tabletop) = Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(layout.hinge.start), Alignment.Center) { Board(layout.board) }
        Spacer(Modifier.height(layout.hinge.end - layout.hinge.start))
        Panel(Modifier.weight(1f).padding(horizontal = 6.dp))
    }

    @Composable
    fun Scrolling(layout: GameLayout.Scrolling) = Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        GameHeader(ui, actions, onAsk)
        Far()
        Board(layout.board)
        Near()
        card()?.let { CoachCard(it, Modifier.padding(horizontal = 8.dp).heightIn(max = if (it.isAside) 110.dp else 420.dp)) }
        if (showsMoves) MoveRow(ui, actions)
        Buttons()
    }
}

/** Every move at once, for windows that show them on one line. */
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

/** What the player has to confirm, since it ends the game, or to choose. */
internal enum class Question { RESIGN, DRAW, COACHING, DETAILS, FINISH }

/** The less frequent actions. */
@Composable
internal fun GameMenu(ui: GameUiState, actions: GameActions, onAsk: (Question) -> Unit, offerView: Boolean) {
    var open by remember { mutableStateOf(false) }
    var showMoves by rememberSaveable { mutableStateOf(false) }
    var showAngle by rememberSaveable { mutableStateOf(false) }
    val ongoing = !ui.game.isOver
    val sounds = LocalSounds.current

    Box {
        TileButton(DesignR.drawable.ic_more_vert, stringResource(R.string.play_more), { open = true })
        DropdownMenu(open, onDismissRequest = { open = false }, shape = MaterialTheme.shapes.medium) {
            @Composable
            fun item(icon: Int, label: Int, enabled: Boolean = true, onClick: () -> Unit) = DropdownMenuItem(
                text = { Text(stringResource(label)) },
                leadingIcon = { Icon(painterResource(icon), contentDescription = null) },
                enabled = enabled,
                onClick = { open = false; onClick() },
            )
            if (offerView && !ui.isFaceToFace) {
                item(DesignR.drawable.ic_board, if (LocalBoardStyle.current.isTilted) StudyR.string.study_view_flat else StudyR.string.study_view_table, onClick = actions::changeView)
            }
            if (canTiltBoard()) item(DesignR.drawable.ic_board, BoardR.string.board_angle) { showAngle = true }
            item(DesignR.drawable.ic_swap_vert, R.string.play_flip, onClick = actions::flipBoard)
            if (ongoing) item(if (ui.isBlindfold) DesignR.drawable.ic_board else DesignR.drawable.ic_close, if (ui.isBlindfold) R.string.play_show_pieces else R.string.play_hide_pieces, onClick = actions::changeBlindfold)
            if (ui.hasCoach) LocalTalking.current?.let { talking ->
                item(DesignR.drawable.ic_speech, if (talking.isOn) R.string.play_hoot_hoots else R.string.play_hoot_talks) {
                    sounds.hush()
                    talking.change(!talking.isOn)
                }
            }
            if (ui.canChooseCoaching) item(DesignR.drawable.ic_lightbulb, R.string.play_teacher) { onAsk(Question.COACHING) }
            if (ui.game.plies.isNotEmpty()) item(DesignR.drawable.ic_history, R.string.play_show_moves) { showMoves = true }
            if (ongoing) {
                if (ui.allowsTakebacks) {
                    item(DesignR.drawable.ic_undo, R.string.play_undo, ui.canUndo, actions::undo)
                    item(DesignR.drawable.ic_redo, R.string.play_redo, ui.canRedo, actions::redo)
                }
                if (ui.mode is GameMode.TwoPlayers) item(DesignR.drawable.ic_handshake, R.string.play_agree_draw) { onAsk(Question.DRAW) }
                if (ui.mode is GameMode.VersusComputer) item(DesignR.drawable.ic_handshake, R.string.play_offer_draw, ui.session.canOfferDraw) { onAsk(Question.DRAW) }
                if (!ui.isRecording) item(DesignR.drawable.ic_flag, R.string.play_resign) { onAsk(Question.RESIGN) }
            } else {
                if (ui.canReview && ui.review == null) item(DesignR.drawable.ic_lightbulb, R.string.play_review, onClick = actions::review)
                if (ui.canPlayAgain) item(DesignR.drawable.ic_play_arrow, R.string.play_play_again, onClick = actions::playAgain)
            }
            if ((ui.mode as? GameMode.Imported)?.isRecorded == true) item(DesignR.drawable.ic_history, R.string.play_details) { onAsk(Question.DETAILS) }
            if (ui.canExplore) item(DesignR.drawable.ic_board, R.string.play_what_if, onClick = actions::explore)
            if (ui.canExplore) item(DesignR.drawable.ic_board, R.string.play_set_up, onClick = actions::setUp)
            if (ui.canWrite) item(DesignR.drawable.ic_history, R.string.play_write, onClick = actions::write)
            if (ui.game.plies.isNotEmpty()) item(DesignR.drawable.ic_share, R.string.play_share, onClick = actions::share)
        }
    }
    if (showMoves) MovesSheet(ui, actions, onDismiss = { showMoves = false })
    if (showAngle) AngleSheet(onDismiss = { showAngle = false })
}

private val GameUiState.allowsTakebacks: Boolean
    get() = when (val mode = mode) {
        is GameMode.VersusComputer -> mode.takebacksAllowed
        is GameMode.TwoPlayers -> mode.timeControl == null
        is GameMode.Imported -> mode.isRecorded
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Questions(ui: GameUiState, actions: GameActions, question: Question?, onDone: () -> Unit) {
    val mode = ui.mode
    when (question.takeIf { it == Question.DETAILS || it == Question.FINISH || !ui.game.isOver }) {
        null -> Unit
        Question.RESIGN -> Confirmation(
            Art.FLAG,
            title = stringResource(R.string.play_resign_title),
            body = if (mode is GameMode.VersusComputer) {
                stringResource(R.string.play_resign_computer, playerName(mode, mode.humanSide.opposite))
            } else {
                stringResource(R.string.play_resign_local, playerName(mode, ui.game.sideToMove))
            },
            confirm = stringResource(R.string.play_resign),
            onConfirm = actions::resign,
            onDismiss = onDone,
        )
        Question.DRAW -> Confirmation(
            Art.HANDSHAKE,
            title = stringResource(if (mode is GameMode.VersusComputer) R.string.play_offer_title else R.string.play_draw_title),
            body = if (mode is GameMode.VersusComputer) stringResource(R.string.play_offer_body, stringResource(mode.label)) else stringResource(R.string.play_draw_body),
            confirm = stringResource(if (mode is GameMode.VersusComputer) R.string.play_offer else R.string.play_agree),
            onConfirm = if (mode is GameMode.VersusComputer) actions::offerDraw else actions::agreeDraw,
            onDismiss = onDone,
        )
        Question.DETAILS, Question.FINISH -> DetailsSheet(ui, isFinishing = question == Question.FINISH, actions::describe, onDone)
        Question.COACHING -> ModalBottomSheet(onDone) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp).verticalScroll(rememberScrollState()).navigationBarsPadding(), Arrangement.spacedBy(14.dp)) {
                Text(stringResource(R.string.play_coaching_title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                CoachingChoice((mode as GameMode.VersusComputer).coaching) {
                    onDone()
                    actions.setCoaching(it)
                }
            }
        }
    }
}

@Composable
private fun Confirmation(art: Art, title: String, body: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { ArtImage(art, 44.dp) },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = { Text(body) },
        confirmButton = { TextButton({ onDismiss(); onConfirm() }) { Text(confirm) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.play_keep_playing)) } },
    )
}
