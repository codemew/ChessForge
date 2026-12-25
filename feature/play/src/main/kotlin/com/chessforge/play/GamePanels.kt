package com.chessforge.play

import androidx.annotation.PluralsRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.LocalMoveNotation
import com.chessforge.board.piecePainter
import com.chessforge.board.write
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.coach.glyph
import com.chessforge.coach.label
import com.chessforge.design.ForgeIconButton
import com.chessforge.game.ComputerStatus
import com.chessforge.game.DrawClaim
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import kotlinx.coroutines.flow.collectLatest
import com.chessforge.design.R as DesignR

/** Leaves the game and says what is happening in it. */
@Composable
internal fun TitleBar(ui: GameUiState, actions: GameActions, modifier: Modifier = Modifier, menu: Boolean = true) {
    Row(modifier.height(GameMetrics.TitleBar), verticalAlignment = Alignment.CenterVertically) {
        ForgeIconButton(DesignR.drawable.ic_arrow_back, stringResource(R.string.play_leave), actions::leave)
        Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
            Text(
                statusText(ui),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("status"),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                gameTitle(ui.mode),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // While going over the game, the arrows and the overview lead everywhere.
        if (ui.isLookingBack && ui.review == null) {
            TextButton({ actions.view(ui.game.plies.size) }, Modifier.defaultMinSize(minHeight = 48.dp)) { Text(stringResource(R.string.play_return_live), maxLines = 1) }
        }
        if (menu) GameMenu(ui, actions)
    }
}

/** Who plays [side], what they have captured, and whether it is their turn. */
@Composable
internal fun PlayerStrip(ui: GameUiState, side: Side, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val toMove = ui.position.sideToMove == side && !(ui.game.isOver && !ui.isLookingBack)
    val toMoveText = stringResource(R.string.play_to_move)
    Row(
        modifier.height(GameMetrics.PlayerStrip).fillMaxWidth().padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The disc is the player's colour; the ring around it means it is their turn.
        Box(
            Modifier
                .size(24.dp)
                .border(2.dp, if (toMove) colors.primary else Color.Transparent, CircleShape)
                .padding(4.dp)
                .background(if (side == Side.WHITE) Color.White else Color.Black, CircleShape)
                .border(1.dp, colors.outline, CircleShape)
                .semantics { contentDescription = if (toMove) toMoveText else "" },
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                playerName(ui.mode, side),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (toMove) FontWeight.Bold else FontWeight.Medium,
                color = if (toMove) colors.onSurface else colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Captured(ui, side)
        }
        if (ui.isComputerThinking && (ui.mode as? GameMode.VersusComputer)?.humanSide == side.opposite) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
        }
    }
}

/** Captured pieces only. No material count: in a two-player game that would already be advice. */
@Composable
private fun Captured(ui: GameUiState, side: Side) {
    val pieces = remember(ui.game, ui.shownPly, side) { ui.capturedBy(side) }
    if (pieces.isEmpty()) return
    val style = LocalBoardStyle.current
    val summary = pieces.groupingBy { it.type }.eachCount().map { (type, count) -> pluralStringResource(type.plural, count, count) }
    val description = stringResource(R.string.play_captured, summary.joinToString())
    Row(
        Modifier
            .semantics { contentDescription = description }
            // On the board's own colour, the one background both sides' pieces are drawn to stand out from.
            .background(style.palette.dark, MaterialTheme.shapes.extraSmall)
            .padding(horizontal = 2.dp),
    ) {
        pieces.forEachIndexed { index, piece ->
            // Overlap equal pieces so that a full set still fits on a narrow phone.
            val overlap = index > 0 && pieces[index - 1] == piece
            Box(Modifier.width(if (overlap) 7.dp else 16.dp).height(18.dp), contentAlignment = Alignment.CenterEnd) {
                Image(piecePainter(piece), contentDescription = null, Modifier.requiredSize(18.dp))
            }
        }
    }
}

@get:PluralsRes
private val PieceType.plural: Int
    get() = when (this) {
        PieceType.PAWN -> R.plurals.play_pawns
        PieceType.KNIGHT -> R.plurals.play_knights
        PieceType.BISHOP -> R.plurals.play_bishops
        PieceType.ROOK -> R.plurals.play_rooks
        PieceType.QUEEN, PieceType.KING -> R.plurals.play_queens
    }

/** What the player should know or decide right now, or null when there is nothing. */
internal data class NoticeContent(val text: String, val action: String?, val onAction: () -> Unit, val isProblem: Boolean = false)

@Composable
internal fun notice(ui: GameUiState, actions: GameActions): NoticeContent? {
    val game = ui.game
    val result = game.result
    return when {
        ui.review != null -> null
        result != null && ui.canReview -> NoticeContent(resultText(result), stringResource(R.string.play_review), actions::review)
        result != null -> NoticeContent(resultText(result), stringResource(R.string.play_play_again), actions::playAgain)
        ui.session.computer == ComputerStatus.FAILED ->
            NoticeContent(stringResource(R.string.play_notice_engine), stringResource(R.string.play_try_again), actions::retryComputer, true)
        ui.saveFailed -> NoticeContent(stringResource(R.string.play_notice_save), null, {}, true)
        ui.coachSpeaks -> null
        game.claimableDraw != null && ui.session.acceptsMoves -> NoticeContent(
            stringResource(
                if (game.claimableDraw == DrawClaim.THREEFOLD_REPETITION) R.string.play_notice_threefold else R.string.play_notice_fifty,
            ),
            stringResource(R.string.play_claim_draw),
            actions::claimDraw,
        )
        else -> null
    }
}

@Composable
internal fun Notice(content: NoticeContent, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier.fillMaxWidth().testTag("notice"),
        shape = MaterialTheme.shapes.medium,
        color = if (content.isProblem) colors.errorContainer else colors.primaryContainer,
        contentColor = if (content.isProblem) colors.onErrorContainer else colors.onPrimaryContainer,
    ) {
        Row(Modifier.padding(start = 14.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(content.text, Modifier.weight(1f).padding(vertical = 8.dp), style = MaterialTheme.typography.bodyMedium)
            if (content.action != null) {
                TextButton(content.onAction, Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Text(content.action, color = if (content.isProblem) colors.onErrorContainer else colors.onPrimaryContainer)
                }
            }
        }
    }
}

private data class ScoreRow(val number: Int, val white: Int?, val black: Int?)

/** Pairs plies into numbered rows. Values are ply numbers: 1 is the first move played. */
private fun scoreRows(game: Game): List<ScoreRow> {
    val offset = if (game.start.sideToMove == Side.WHITE) 0 else 1
    return (1..game.plies.size).groupBy { (it - 1 + offset) / 2 }.map { (row, plies) ->
        ScoreRow(
            number = game.start.fullmoveNumber + row,
            white = plies.firstOrNull { (it - 1 + offset) % 2 == 0 },
            black = plies.firstOrNull { (it - 1 + offset) % 2 == 1 },
        )
    }
}

/**
 * The full score sheet. Tapping a move shows the position after it. In the little room that large text and
 * a notice can leave on a phone held sideways, nothing is better than a sliver of one move.
 */
@Composable
internal fun ScoreSheet(ui: GameUiState, onView: (Int) -> Unit, modifier: Modifier = Modifier) {
    val rows = remember(ui.game) { scoreRows(ui.game) }
    val list = rememberLazyListState()
    LaunchedEffect(ui.shownPly, rows.size) {
        val row = rows.indexOfFirst { it.white == ui.shownPly || it.black == ui.shownPly }
        if (row < 0) return@LaunchedEffect
        // Keeps the shown move fully in view with one row after it, also when the window changes size.
        snapshotFlow { list.layoutInfo.viewportSize.height }.collectLatest { height ->
            val rowHeight = list.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: return@collectLatest
            list.animateScrollToItem(row, -(height - rowHeight * 2).coerceAtLeast(0))
        }
    }
    BoxWithConstraints(modifier, propagateMinConstraints = true) {
        if (maxHeight < GameMetrics.ScoreSheetVanishes) return@BoxWithConstraints
        Surface(Modifier.testTag("score sheet"), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Moves(ui, rows, list, onView)
        }
    }
}

@Composable
private fun Moves(ui: GameUiState, rows: List<ScoreRow>, list: LazyListState, onView: (Int) -> Unit) {
    if (rows.isEmpty()) {
        Box(Modifier.padding(16.dp), contentAlignment = Alignment.TopStart) {
            Text(
                stringResource(R.string.play_no_moves),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        LazyColumn(Modifier.padding(horizontal = 6.dp, vertical = 4.dp), list) {
            items(rows, key = { it.number }) { row ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${row.number}.",
                        Modifier.width(40.dp).padding(start = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    MoveCell(ui, row.white, onView, Modifier.weight(1f))
                    MoveCell(ui, row.black, onView, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MoveCell(ui: GameUiState, ply: Int?, onView: (Int) -> Unit, modifier: Modifier = Modifier) {
    if (ply == null) {
        Spacer(modifier)
        return
    }
    val current = ply == ui.shownPly && ui.review?.overview != true
    val colors = MaterialTheme.colorScheme
    Box(
        modifier
            .defaultMinSize(minHeight = 48.dp)
            .padding(vertical = 3.dp, horizontal = 2.dp)
            .clip(MaterialTheme.shapes.small)
            .background(if (current) colors.tertiaryContainer else Color.Transparent)
            .clickable { onView(ply) }
            .semantics { selected = current }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        val quality = ui.review?.found?.of(ply)?.quality
        val spoken = quality?.takeIf { it.glyph.isNotEmpty() }?.let { "${ui.game.plies[ply - 1].san}, ${stringResource(it.label)}" }
        Text(
            LocalMoveNotation.current.write(ui.game.plies[ply - 1].san) + quality?.glyph.orEmpty(),
            Modifier.semantics { if (spoken != null) contentDescription = spoken },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
            color = if (current) colors.onTertiaryContainer else colors.onSurface,
            maxLines = 1,
        )
    }
}

/** The moves on one line, for windows without room for the score sheet. */
@Composable
internal fun MoveStrip(ui: GameUiState, onView: (Int) -> Unit, onExpand: () -> Unit, modifier: Modifier = Modifier) {
    val game = ui.game
    val list = rememberLazyListState()
    LaunchedEffect(ui.shownPly) { if (ui.shownPly > 0) list.animateScrollToItem((ui.shownPly - 2).coerceAtLeast(0)) }
    Row(
        modifier.height(GameMetrics.MoveStrip).fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (game.plies.isEmpty()) {
            Text(
                stringResource(R.string.play_no_moves),
                Modifier.weight(1f).padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            return@Row
        }
        LazyRow(Modifier.weight(1f).fillMaxHeight(), list, verticalAlignment = Alignment.CenterVertically) {
            itemsIndexed(game.plies) { index, ply ->
                val number = index + 1
                val showNumber = ply.before.sideToMove == Side.WHITE || index == 0
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showNumber) {
                        Text(
                            moveNumber(number, game.start.sideToMove, game.start.fullmoveNumber),
                            Modifier.padding(start = 10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    MoveCell(ui, number, onView, Modifier.defaultMinSize(minWidth = 48.dp))
                }
            }
        }
        ForgeIconButton(DesignR.drawable.ic_history, stringResource(R.string.play_show_moves), onExpand)
    }
}

/** Looks back and forth through the game. */
@Composable
internal fun BrowseControls(ui: GameUiState, actions: GameActions, modifier: Modifier = Modifier, ends: Boolean = true) {
    val last = ui.cursorEnd
    Row(modifier, Arrangement.SpaceEvenly, Alignment.CenterVertically) {
        if (ends) {
            ForgeIconButton(DesignR.drawable.ic_first_page, stringResource(R.string.play_first), { actions.browse(0) }, enabled = ui.cursor > 0)
        }
        ForgeIconButton(
            DesignR.drawable.ic_chevron_left,
            stringResource(R.string.play_previous),
            { actions.browse(ui.cursor - 1) },
            enabled = ui.cursor > 0,
        )
        ForgeIconButton(
            DesignR.drawable.ic_chevron_right,
            stringResource(R.string.play_next),
            { actions.browse(ui.cursor + 1) },
            enabled = ui.cursor < last,
        )
        if (ends) {
            ForgeIconButton(DesignR.drawable.ic_last_page, stringResource(R.string.play_last), { actions.browse(last) }, enabled = ui.cursor < last)
        }
    }
}

/** Changes the game or the board. Taking back is absent, not greyed out, in games that do not allow it. */
@Composable
internal fun PlayControls(ui: GameUiState, actions: GameActions, modifier: Modifier = Modifier) {
    Row(modifier, Arrangement.SpaceEvenly, Alignment.CenterVertically) {
        if (ui.hasCoach) {
            ForgeIconButton(DesignR.drawable.ic_lightbulb, stringResource(R.string.play_hint), actions::askCoach, enabled = ui.canAskCoach)
        }
        if (ui.allowsTakebacks) {
            ForgeIconButton(DesignR.drawable.ic_undo, stringResource(R.string.play_undo), actions::undo, enabled = ui.canUndo)
            ForgeIconButton(DesignR.drawable.ic_redo, stringResource(R.string.play_redo), actions::redo, enabled = ui.canRedo)
        }
        ForgeIconButton(DesignR.drawable.ic_swap_vert, stringResource(R.string.play_flip), actions::flipBoard)
    }
}

private val GameUiState.allowsTakebacks: Boolean get() = (mode as? GameMode.VersusComputer)?.takebacksAllowed ?: true

internal fun playControlCount(ui: GameUiState): Int = 1 + (if (ui.allowsTakebacks) 2 else 0) + if (ui.hasCoach) 1 else 0

/** What was agreed when this game was set up. */
@Composable
internal fun GameFacts(ui: GameUiState, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(6.dp)) {
            Text(gameTitle(ui.mode), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            val color = MaterialTheme.colorScheme.onSurfaceVariant
            val style = MaterialTheme.typography.bodyMedium
            when (val mode = ui.mode) {
                is GameMode.VersusComputer -> {
                    Text(levelDescription(mode.level), style = style, color = color)
                    if (ui.hasCoach) Text(coachingText(mode.coaching), style = style, color = color)
                    Text(
                        stringResource(if (mode.takebacksAllowed) R.string.play_info_takebacks_on else R.string.play_info_takebacks_off),
                        style = style,
                        color = color,
                    )
                }
                is GameMode.TwoPlayers -> Text(stringResource(R.string.play_info_local), style = style, color = color)
            }
        }
    }
}
