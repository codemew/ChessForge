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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.Quality
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.LocalMoveNotation
import com.chessforge.board.piecePainter
import com.chessforge.board.write
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.coach.glyph
import com.chessforge.coach.label
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeCard
import com.chessforge.design.ForgeIconButton
import com.chessforge.design.Meaning
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.design.SpeechBubble
import com.chessforge.design.digits
import com.chessforge.design.forge
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerStatus
import com.chessforge.game.DrawClaim
import com.chessforge.game.DrawOffer
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.Style
import com.chessforge.sound.LocalSounds
import com.chessforge.sound.Sound
import com.chessforge.study.CardContent
import com.chessforge.study.GameButton
import com.chessforge.study.GameMetrics
import com.chessforge.study.ViewSwitch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import com.chessforge.design.R as DesignR

/** The way out, what is happening, and the view of the board. */
@Composable
internal fun GameHeader(ui: GameUiState, actions: GameActions, onAsk: (Question) -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // On a narrow panel the words need the room, and the menu has the same switch.
        val showView = maxWidth >= 330.dp && !ui.isFaceToFace
        ScreenHeader(
            overline = gameKind(ui.mode).takeIf { maxWidth >= 300.dp },
            title = statusText(ui),
            Modifier.height(GameMetrics.Header),
            onBack = actions::leave,
            backLabel = stringResource(R.string.play_leave),
            titleModifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("status"),
        ) {
            if (showView) ViewSwitch(actions::changeView)
            GameMenu(ui, actions, onAsk, offerView = !showView)
        }
    }
}

/** Who plays [side], what they have captured, and whether it is their turn. [compact] leaves out what can be missed. */
@Composable
internal fun PlayerRow(ui: GameUiState, side: Side, modifier: Modifier = Modifier, compact: Boolean = false) {
    val mode = ui.mode
    val toMove = ui.position.sideToMove == side && !(ui.game.isOver && !ui.isLookingBack)
    if (mode !is GameMode.VersusComputer) {
        FriendCard(ui, mode, side, toMove, modifier, compact)
        return
    }
    val opponent = mode.takeIf { side != mode.humanSide }
    Row(modifier.height(GameMetrics.PlayerRow).fillMaxWidth().padding(horizontal = 12.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
        if (opponent != null) ArtImage(opponent.art, if (compact) 30.dp else 40.dp) else SideDisc(side, toMove, null, 26.dp)
        Column(Modifier.weight(1f)) {
            PlayerName(playerName(mode, side), toMove)
            val captured = remember(ui.game, ui.shownPly, side) { ui.capturedBy(side) }
            when {
                compact -> Unit
                captured.isNotEmpty() -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Captured(ui, side)
                    val lead = ui.lead(side)
                    if (lead > 0) Text("+${digits(lead)}", color = MaterialTheme.forge.good.strong, style = MaterialTheme.typography.labelMedium)
                }
                opponent != null -> Text(
                    if (mode.style == Style.TWIN) stringResource(R.string.play_twin_level) else stringResource(R.string.play_setup_style_value, mode.level.number, stringResource(mode.style.label)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        // Beside a clock there would be no room left for the name.
        if (opponent != null && !compact && mode.timeControl == null && ui.game.plies.size < 2 && !ui.game.isOver) {
            SpeechBubble(stringResource(opponent.greeting), Modifier.widthIn(max = 220.dp))
        }
        if (mode.timeControl != null) ClockFace(ui, side)
    }
}

@Composable
private fun PlayerName(name: String, toMove: Boolean, modifier: Modifier = Modifier) = Text(
    name,
    modifier,
    color = if (toMove) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
    style = MaterialTheme.typography.titleMedium,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
)

/** The colour someone plays. A ring around it means that it is their turn. */
@Composable
private fun SideDisc(side: Side, toMove: Boolean, letter: String?, size: Dp) {
    val toMoveText = stringResource(R.string.play_to_move)
    val isWhite = side == Side.WHITE
    Box(
        Modifier
            .size(size)
            .border(2.dp, if (toMove) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape)
            .padding(4.dp)
            .background(if (isWhite) Color(0xFFF3E3C6) else Color(0xFF3B2A22), CircleShape)
            .border(1.dp, if (isWhite) Color(0xFFB8A078) else Color(0xFF8C7568), CircleShape)
            .semantics { contentDescription = if (toMove) toMoveText else "" },
        Alignment.Center,
    ) {
        if (letter != null) Text(letter, color = if (isWhite) Color(0xFF3B2A22) else Color(0xFFF3E3C6), style = MaterialTheme.typography.labelLarge)
    }
}

/** A friend across the table: name, clock and captured pieces, and nothing that could be advice. */
@Composable
private fun FriendCard(ui: GameUiState, mode: GameMode, side: Side, toMove: Boolean, modifier: Modifier, compact: Boolean) {
    val name = playerName(mode, side)
    val hasClock = ui.session.timeControl != null
    Box(modifier.height(GameMetrics.PlayerRow).fillMaxWidth().padding(horizontal = if (compact) 2.dp else 8.dp, vertical = 3.dp)) {
        val background = if (toMove) MaterialTheme.forge.spotlight else null
        ForgeCard(Modifier.fillMaxWidth().fillMaxHeight(), background = background, shape = MaterialTheme.shapes.small) {
            Row(Modifier.fillMaxHeight().padding(start = 8.dp, end = 12.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                if (!compact || !hasClock) SideDisc(side, toMove, name.take(1).uppercase(), 38.dp)
                Column(Modifier.weight(1f)) {
                    PlayerName(name, toMove)
                    if (!compact) Captured(ui, side)
                }
                if (hasClock) ClockFace(ui, side)
            }
        }
    }
}

/** The last seconds are shown in tenths and in the colour for a mistake. */
private val Hurry: Duration = 20.seconds
private val LastSeconds: Duration = 10.seconds

@Composable
private fun ClockFace(ui: GameUiState, side: Side) {
    val session = ui.session
    var left by remember(session) { mutableStateOf(session.timeLeft(side) ?: Duration.ZERO) }
    val sounds = LocalSounds.current
    val isOwn = (ui.mode as? GameMode.VersusComputer)?.let { it.humanSide == side } ?: true
    if (session.runningClock == side) {
        LaunchedEffect(session) {
            while (left > Duration.ZERO) {
                delay(untilItChanges(left))
                val before = left
                left = session.timeLeft(side) ?: Duration.ZERO
                // Nobody has to hurry because of the computer's clock.
                if (isOwn) clockSound(before, left)?.let(sounds::play)
            }
        }
    }
    val spoken = stringResource(R.string.play_clock, left.inWholeMinutes, left.inWholeSeconds % 60)
    Text(
        clockText(left),
        Modifier.testTag("clock:$side").semantics { contentDescription = spoken },
        color = if (left < Hurry) MaterialTheme.forge.mistake.strong else MaterialTheme.colorScheme.onSurface,
        // Digits of one width, so that the clock does not tremble.
        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
        maxLines = 1,
    )
}

/** For how long a clock with [left] on it shows the same. To draw it ten times a second is only worth it when tenths are shown. */
internal fun untilItChanges(left: Duration): Long = if (left < Hurry + 1.seconds) 100 else left.inWholeMilliseconds % 1000 + 1

/** What a clock says while it runs from [before] to [now]: a warning when time gets short, and every one of the last seconds. */
internal fun clockSound(before: Duration, now: Duration): Sound? = when {
    before >= Hurry && now < Hurry -> Sound.HURRY
    now < LastSeconds && before.inWholeSeconds != now.inWholeSeconds -> Sound.TICK
    else -> null
}

internal fun clockText(left: Duration): String {
    // Rounded up, so that a clock with time on it never shows none.
    val tenths = (left.inWholeMilliseconds + 99) / 100
    if (left < Hurry) return "%d.%d".format(tenths / 10, tenths % 10)
    val seconds = (tenths + 9) / 10
    return if (seconds >= 3600) "%d:%02d:%02d".format(seconds / 3600, seconds / 60 % 60, seconds % 60) else "%d:%02d".format(seconds / 60, seconds % 60)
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
            .padding(horizontal = 3.dp),
    ) {
        pieces.forEachIndexed { index, piece ->
            // Overlap equal pieces so that a full set still fits on a narrow phone.
            val overlap = index > 0 && pieces[index - 1] == piece
            Box(Modifier.width(if (overlap) 6.dp else 15.dp).height(17.dp), contentAlignment = Alignment.CenterEnd) {
                Image(piecePainter(piece), contentDescription = null, Modifier.requiredSize(17.dp))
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

/** What the player should know or decide right now, or null when there is nothing. Always said, whether or not there is a teacher. */
@Composable
internal fun notice(ui: GameUiState): CardContent? {
    val game = ui.game
    val result = game.result
    return when {
        ui.review != null -> null
        result != null -> CardContent(
            statusText(ui.copy(viewedPly = null)),
            resultText(result),
            art = if (ui.hasCoach) null else if (result.winner == null) Art.HANDSHAKE else Art.TROPHY,
            tag = "notice",
            acts = (ui.mode as? GameMode.VersusComputer)?.let { resultActs(result.winner, it.humanSide) },
        )
        ui.isRecording && game.plies.isEmpty() -> CardContent(stringResource(R.string.play_record_begin), stringResource(R.string.play_record_begin_detail), art = Art.SCROLL, tag = "notice")
        ui.session.computer == ComputerStatus.FAILED ->
            CardContent(statusText(ui), stringResource(R.string.play_notice_engine), meaning = Meaning.MISTAKE, art = Art.WARNING, tag = "notice")
        ui.saveFailed -> CardContent(stringResource(R.string.play_notice_save_title), stringResource(R.string.play_notice_save), meaning = Meaning.MISTAKE, art = Art.WARNING, tag = "notice")
        ui.session.offer?.plies == game.plies.size && ui.mode is GameMode.VersusComputer -> drawOffer(ui.mode as GameMode.VersusComputer, ui.session.offer!!)
        ui.coachSpeaks -> null
        game.claimableDraw != null && ui.session.acceptsMoves -> CardContent(
            stringResource(R.string.play_claim_draw),
            stringResource(if (game.claimableDraw == DrawClaim.THREEFOLD_REPETITION) R.string.play_notice_threefold else R.string.play_notice_fifty),
            meaning = Meaning.CAREFUL,
            art = Art.HANDSHAKE,
            tag = "notice",
        )
        else -> null
    }
}

/** What has become of the draw the player has offered. */
@Composable
private fun drawOffer(mode: GameMode.VersusComputer, offer: DrawOffer): CardContent {
    val opponent = stringResource(mode.label)
    return if (offer.isDeclined) {
        CardContent(stringResource(R.string.play_offer_declined, opponent), stringResource(R.string.play_offer_declined_detail), art = mode.art, tag = "notice")
    } else {
        CardContent(stringResource(R.string.play_offer_asked, opponent), art = mode.art, tag = "notice", progress = 0 to 0)
    }
}

/** What is most likely wanted now. Two at most; everything else is in the menu. */
@Composable
internal fun gameButtons(ui: GameUiState, actions: GameActions, onAsk: (Question) -> Unit): List<GameButton> {
    @Composable
    fun button(label: Int, art: Art?, isMain: Boolean = false, isEnabled: Boolean = true, onClick: () -> Unit) =
        GameButton(stringResource(label), art, isMain, isEnabled, onClick)

    val review = ui.review
    val computer = ui.mode as? GameMode.VersusComputer
    val undo = button(R.string.play_undo, Art.BACK, isEnabled = ui.canUndo, onClick = actions::undo)
    val resign = button(R.string.play_resign, Art.FLAG) { onAsk(Question.RESIGN) }
    return when {
        review != null -> when {
            review.variation != null -> listOf(button(R.string.play_return_live, Art.BACK, true) { actions.showVariation(false) })
            review.overview -> {
                val canDecide = review.found.isComplete && review.found.criticalMoments(ui.mode.ownSide).isNotEmpty()
                listOfNotNull(
                    button(R.string.play_decide_again, Art.TARGET, true, onClick = actions::decideAgain).takeIf { canDecide },
                    button(R.string.play_play_again, Art.SWORDS, !canDecide, onClick = actions::playAgain).takeIf { ui.canPlayAgain },
                )
            }
            else -> listOf(button(R.string.play_review_overview, Art.SCROLL, onClick = actions::showOverview))
        }
        ui.game.isOver -> listOfNotNull(
            button(R.string.play_review, Art.LENS, true, onClick = actions::review).takeIf { ui.canReview },
            button(R.string.play_play_again, Art.SWORDS, !ui.canReview, onClick = actions::playAgain).takeIf { ui.canPlayAgain },
        )
        ui.session.computer == ComputerStatus.FAILED -> listOf(button(R.string.play_try_again, Art.BACK, true, onClick = actions::retryComputer))
        ui.isLookingBack -> listOf(button(R.string.play_return_live, Art.BACK, true) { actions.view(ui.game.plies.size) })
        ui.coach is CoachState.Warning -> listOf(
            button(R.string.play_undo, Art.BACK, true, onClick = actions::undo),
            button(R.string.play_coach_play_on, null, onClick = actions::dismissCoach),
        )
        ui.game.claimableDraw != null && ui.session.acceptsMoves -> listOf(button(R.string.play_claim_draw, Art.HANDSHAKE, true, onClick = actions::claimDraw))
        ui.isRecording -> listOf(undo, button(R.string.play_finish, Art.SCROLL, isMain = true, isEnabled = ui.game.plies.isNotEmpty()) { onAsk(Question.FINISH) })
        computer == null -> listOf(
            button(R.string.play_draw, Art.HANDSHAKE) { onAsk(Question.DRAW) },
            if (ui.session.timeControl == null) undo else resign,
        )
        !computer.takebacksAllowed -> listOf(button(R.string.play_offer_draw, Art.HANDSHAKE, isEnabled = ui.session.canOfferDraw) { onAsk(Question.DRAW) }, resign)
        computer.coaching == Coaching.OFF -> listOf(undo)
        else -> listOf(button(R.string.play_hint, Art.BULB, isEnabled = ui.canAskCoach, onClick = actions::askCoach), undo)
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
        ForgeCard(Modifier.testTag("score sheet")) { Moves(ui, rows, list, onView) }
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
    val quality = ui.review?.found?.of(ply)?.quality
    val spoken = quality?.takeIf { it.glyph.isNotEmpty() }?.let { "${ui.game.plies[ply - 1].san}, ${stringResource(it.label)}" }
    Box(
        modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable { onView(ply) }
            .semantics { selected = current }
            .padding(vertical = 5.dp, horizontal = 2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            LocalMoveNotation.current.write(ui.game.plies[ply - 1].san) + quality?.glyph.orEmpty(),
            Modifier
                .semantics { if (spoken != null) contentDescription = spoken }
                .clip(MaterialTheme.shapes.extraSmall)
                .background(if (current) colors.primaryContainer else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (current) FontWeight.Bold else FontWeight.SemiBold,
            color = when {
                current -> colors.onPrimaryContainer
                quality == Quality.INACCURACY -> MaterialTheme.forge.careful.strong
                quality == Quality.MISTAKE || quality == Quality.BLUNDER -> MaterialTheme.forge.mistake.strong
                else -> colors.onSurface
            },
            maxLines = 1,
        )
    }
}

/** The moves on one line, with a way to step through them. */
@Composable
internal fun MoveRow(ui: GameUiState, actions: GameActions, modifier: Modifier = Modifier) {
    val game = ui.game
    val list = rememberLazyListState()
    LaunchedEffect(ui.shownPly) { if (ui.shownPly > 0) list.animateScrollToItem((ui.shownPly - 2).coerceAtLeast(0)) }
    Row(modifier.height(GameMetrics.MoveRow).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        StepBack(ui, actions)
        if (game.plies.isEmpty()) {
            Quiet(stringResource(R.string.play_no_moves), Modifier.weight(1f), maxLines = 1)
        } else {
            LazyRow(Modifier.weight(1f).fillMaxHeight(), list, verticalAlignment = Alignment.CenterVertically) {
                itemsIndexed(game.plies) { index, ply ->
                    val number = index + 1
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (ply.before.sideToMove == Side.WHITE || index == 0) {
                            Quiet(moveNumber(number, game.start.sideToMove, game.start.fullmoveNumber), Modifier.padding(start = 8.dp))
                        }
                        MoveCell(ui, number, actions::view, Modifier.defaultMinSize(minWidth = 48.dp))
                    }
                }
            }
        }
        StepForward(ui, actions)
    }
}

@Composable
private fun StepBack(ui: GameUiState, actions: GameActions) = ForgeIconButton(
    DesignR.drawable.ic_chevron_left,
    stringResource(R.string.play_previous),
    { actions.browse(ui.cursor - 1) },
    enabled = ui.cursor > 0,
)

@Composable
private fun StepForward(ui: GameUiState, actions: GameActions) = ForgeIconButton(
    DesignR.drawable.ic_chevron_right,
    stringResource(R.string.play_next),
    { actions.browse(ui.cursor + 1) },
    enabled = ui.cursor < ui.cursorEnd,
)

/** Looks back and forth through the game, below a score sheet. */
@Composable
internal fun BrowseControls(ui: GameUiState, actions: GameActions, modifier: Modifier = Modifier) {
    val last = ui.cursorEnd
    Row(modifier.height(GameMetrics.MoveRow), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
        ForgeIconButton(DesignR.drawable.ic_first_page, stringResource(R.string.play_first), { actions.browse(0) }, enabled = ui.cursor > 0)
        StepBack(ui, actions)
        StepForward(ui, actions)
        ForgeIconButton(DesignR.drawable.ic_last_page, stringResource(R.string.play_last), { actions.browse(last) }, enabled = ui.cursor < last)
    }
}
