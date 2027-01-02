package com.chessforge.lab

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardMarks
import com.chessforge.board.BoardTouch
import com.chessforge.board.Chessboard
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.pieceName
import com.chessforge.board.piecePainter
import com.chessforge.chess.CastlingRights
import com.chessforge.chess.Fen
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.Art
import com.chessforge.design.ForgeCard
import com.chessforge.design.Pill
import com.chessforge.design.PillButton
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.design.forge
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounding
import com.chessforge.sound.Switching
import com.chessforge.study.GameButton
import com.chessforge.study.GameMetrics
import com.chessforge.study.Hinge
import com.chessforge.study.StudyPage
import com.chessforge.study.ViewSwitch
import com.chessforge.vision.Spot

private val PiecesSaver = listSaver<Map<Square, Piece>, Int>(
    { pieces -> pieces.flatMap { (square, piece) -> listOf(square.index, piece.ordinal) } },
    { values -> values.chunked(2).associate { (square, piece) -> Square(square) to Piece.entries[piece] } },
)

private val CastlingSaver = listSaver<CastlingRights, Boolean>(
    { rights -> Side.entries.flatMap { side -> listOf(rights.allows(side, kingSide = true), rights.allows(side, kingSide = false)) } },
    { values -> Side.entries.fold(CastlingRights.NONE) { rights, side -> listOf(true, false).fold(rights) { sum, kingSide -> if (values[side.ordinal * 2 + if (kingSide) 0 else 1]) sum.with(side, kingSide) else sum } } },
)

private val SquaresSaver = listSaver<Set<Square>, Int>({ squares -> squares.map { it.index } }, { it.mapTo(mutableSetOf(), ::Square) })

/** What a touch on the board does. */
internal sealed interface Tool {
    /** Shows what the photo shows there. */
    data object Look : Tool

    /** Takes a piece to where the next touch is. */
    data object Move : Tool
    data object Take : Tool
    data class Put(val piece: Piece) : Tool
}

private val ToolSaver = Saver<Tool, Int>(
    { tool ->
        when (tool) {
            Tool.Look -> -1
            Tool.Move -> -2
            Tool.Take -> -3
            is Tool.Put -> tool.piece.ordinal
        }
    },
    { number ->
        when (number) {
            -1 -> Tool.Look
            -2 -> Tool.Move
            -3 -> Tool.Take
            else -> Tool.Put(Piece.entries[number])
        }
    },
)

/** What can be done with a photo of a board. */
interface PhotoActions {
    fun open(address: String)

    /** Somebody has shown where the corners of the board are, from 0 to 1 on either side of the photo. */
    fun setCorners(corners: List<Spot>)
    suspend fun cutOut(square: Square, isTurned: Boolean): ImageBitmap?
}

/**
 * Puts pieces wherever they are wanted: choose one, then touch squares. Touching the same piece again takes it away. Or a [photo] of a real
 * board arranges them, and the player puts right what it got wrong.
 *
 * @param start what is on the board at first.
 * @param name what it was last saved as, or nothing.
 * @param onAsk asks Stockfish about the position, while [onUse] only puts it on the laboratory's board.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(
    start: Position,
    name: String,
    photo: PhotoUi,
    photoActions: PhotoActions,
    onSave: (Position, String) -> Unit,
    onShowSaved: () -> Unit,
    onAsk: (Position) -> Unit,
    onUse: (Position) -> Unit,
    onChangeView: () -> Unit,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
    hinge: Hinge? = null,
) {
    var pieces by rememberSaveable(stateSaver = PiecesSaver) { mutableStateOf(start.pieces) }
    var side by rememberSaveable { mutableStateOf(start.sideToMove) }
    var tool by rememberSaveable(stateSaver = ToolSaver) { mutableStateOf(Tool.Put(Piece.WHITE_PAWN)) }
    var unsure by rememberSaveable(stateSaver = SquaresSaver) { mutableStateOf(emptySet()) }
    // Where the piece stands that is to be moved, and the square that is being looked at.
    var held by remember { mutableStateOf<Square?>(null) }
    var looked by rememberSaveable(stateSaver = SquaresSaver) { mutableStateOf(emptySet()) }
    var isTurned by rememberSaveable { mutableStateOf(false) }
    var orientation by rememberSaveable { mutableStateOf(Side.WHITE) }
    // A game knows that a king or a rook has moved before, even if it is back at home.
    var lost by rememberSaveable(stateSaver = CastlingSaver) { mutableStateOf(Fen.homes(start.pieces) - start.castlingRights) }
    val seen = photo as? PhotoUi.Seen
    var taken by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(seen?.number) {
        val found = seen?.found
        // Only once, or it would undo what the player has put right since.
        if (found == null || seen.number == taken) return@LaunchedEffect
        taken = seen.number
        pieces = found.pieces
        unsure = found.unsure
        lost = CastlingRights.NONE
        orientation = Side.WHITE
        isTurned = false
        tool = Tool.Look
    }
    fun put(square: Square, piece: Piece?) {
        pieces = if (piece == null) pieces - square else pieces + (square to piece)
        unsure = unsure - square
    }
    fun touch(square: Square) {
        when (val now = tool) {
            Tool.Look -> looked = setOf(square)
            Tool.Take -> put(square, null)
            is Tool.Put -> put(square, now.piece.takeIf { pieces[square] != it })
            Tool.Move -> {
                val from = held
                val piece = pieces[from ?: square]
                held = if (from == null && piece != null) square else null
                if (from != null && from != square) {
                    put(from, null)
                    put(square, piece)
                }
            }
        }
    }
    looked.singleOrNull()?.let { square ->
        SquareSheet(square, pieces[square], { photoActions.cutOut(it, isTurned) }, { put(square, it); looked = emptySet() }) { looked = emptySet() }
    }
    val sources = rememberPhotoSources(photoActions::open)
    val position = Fen.compose(pieces, side, lost)
    var isNaming by rememberSaveable { mutableStateOf(false) }
    if (isNaming && position != null) WordsDialog(stringResource(R.string.lab_save_position), name, stringResource(R.string.lab_save_name), { isNaming = false }) { words ->
        words.trim().ifBlank { null }?.let { onSave(position, it) }
    }
    val isPlayable = position != null && position.legalMoves.isNotEmpty()
    StudyPage(
        "lab",
        {
            ScreenHeader(
                stringResource(R.string.lab_kind), stringResource(R.string.lab_set_up), Modifier.height(GameMetrics.Header),
                onBack = onLeave, backLabel = stringResource(R.string.lab_leave), titleModifier = Modifier.testTag("status"),
            ) { ViewSwitch(onChangeView) }
        },
        listOf(
            GameButton(stringResource(R.string.lab_use), Art.PAWN, isEnabled = isPlayable) { position?.let(onUse) },
            GameButton(stringResource(R.string.lab_ask), Art.FISH, isMain = true, isEnabled = isPlayable) { position?.let(onAsk) },
        ),
        { room ->
            ForgeCard(room) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp), Arrangement.spacedBy(10.dp), Alignment.CenterHorizontally) {
                    PhotoCard(
                        photo, pieces.size, unsure.size, sources,
                        onTurn = {
                            pieces = pieces.mapKeys { (square, _) -> square.acrossTheBoard }
                            unsure = unsure.mapTo(mutableSetOf()) { it.acrossTheBoard }
                            lost = CastlingRights.NONE
                            isTurned = !isTurned
                        },
                        onCorners = photoActions::setCorners,
                    )
                    Palette((tool as? Tool.Put)?.piece, { tool = Tool.Put(it); held = null }) {
                        if (seen?.found != null) Pill(stringResource(R.string.lab_photo_look), tool == Tool.Look, { tool = Tool.Look })
                        Pill(stringResource(R.string.lab_move), tool == Tool.Move, { tool = Tool.Move; held = null })
                        Pill(stringResource(R.string.lab_take_away), tool == Tool.Take, { tool = Tool.Take })
                    }
                    Row(Modifier.widthIn(max = 420.dp).fillMaxWidth().selectableGroup(), Arrangement.spacedBy(8.dp)) {
                        Pill(stringResource(R.string.lab_white_moves), side == Side.WHITE, { side = Side.WHITE }, Modifier.weight(1f))
                        Pill(stringResource(R.string.lab_black_moves), side == Side.BLACK, { side = Side.BLACK }, Modifier.weight(1f))
                    }
                    Text(
                        when {
                            !isPlayable -> Fen.faultOf(pieces, side)?.let { explanation(it, side) } ?: stringResource(R.string.lab_over)
                            position.isCheck && position.castlingRights.allows(side) -> stringResource(if (side == Side.WHITE) R.string.lab_castling_check_white else R.string.lab_castling_check_black)
                            tool == Tool.Move -> stringResource(R.string.lab_move_detail)
                            else -> stringResource(R.string.lab_playable)
                        },
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                        PillButton(stringResource(R.string.lab_clear), { pieces = emptyMap(); unsure = emptySet(); lost = CastlingRights.NONE })
                        PillButton(stringResource(R.string.lab_usual), { pieces = Position.START.pieces; unsure = emptySet(); side = Side.WHITE; lost = CastlingRights.NONE })
                        PillButton(stringResource(R.string.lab_turn), { orientation = orientation.opposite })
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                        if (position != null) PillButton(stringResource(R.string.lab_save_position), { isNaming = true })
                        PillButton(stringResource(R.string.lab_saved), onShowSaved)
                    }
                    if (name.isNotEmpty()) Quiet(stringResource(R.string.lab_saved_as, name), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    Castling(Fen.homes(pieces), lost) { lost = it }
                }
            }
        },
        modifier,
        hinge,
    ) { place ->
        Chessboard(
            position = Position.START,
            orientation = orientation,
            modifier = place,
            style = LocalBoardStyle.current,
            marks = BoardMarks(unsure.associateWith { BoardMarks.Mark.OWN } + listOfNotNull(held).associateWith { BoardMarks.Mark.FOCUS }),
            touch = BoardTouch(Square.all.toSet(), ::touch),
            seen = pieces,
        )
    }
}

/** Where a square is for somebody who sits on the other side. */
private val Square.acrossTheBoard get() = Square(Square.all.last().index - index)

/** Whether each side may still castle, which nobody can see on the board. Only where king and rook are at [homes]. */
@Composable
private fun Castling(homes: CastlingRights, lost: CastlingRights, onChange: (CastlingRights) -> Unit) {
    if (homes == CastlingRights.NONE) return
    val rights = homes - lost
    // Next to each other, or Black's would be out of sight on a phone.
    Row(Modifier.widthIn(max = 420.dp).fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
        for (side in Side.entries) if (homes.allows(side)) {
            val isAllowed = rights.allows(side)
            Switching(isAllowed) {
                Row(
                    Modifier
                        .weight(1f)
                        .toggleable(isAllowed, role = Role.Switch) { on -> onChange(if (on) lost - CastlingRights.of(side) else lost + CastlingRights.of(side)) }
                        .defaultMinSize(minHeight = 48.dp),
                    Arrangement.spacedBy(8.dp),
                    Alignment.CenterVertically,
                ) {
                    Text(stringResource(if (side == Side.WHITE) R.string.lab_castling_white else R.string.lab_castling_black), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    Switch(isAllowed, onCheckedChange = null)
                }
            }
        }
    }
    Quiet(stringResource(R.string.lab_castling))
}

/** What is missing before this can be played. */
@Composable
private fun explanation(fault: Fen.Fault, side: Side): String = stringResource(
    when (fault) {
        Fen.Fault.KINGS -> R.string.lab_fault_kings
        Fen.Fault.PAWN_ON_LAST_RANK -> R.string.lab_fault_pawns
        Fen.Fault.TOO_MANY -> R.string.lab_fault_many
        Fen.Fault.KING_LEFT_IN_CHECK -> if (side == Side.WHITE) R.string.lab_fault_check_black else R.string.lab_fault_check_white
    },
)

/** All pieces to choose from, and below them what else a hand can do. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Palette(chosen: Piece?, onChoose: (Piece) -> Unit, hands: @Composable () -> Unit) = FlowRow(
    Modifier.widthIn(max = 420.dp).selectableGroup(),
    Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
    Arrangement.spacedBy(5.dp),
    maxItemsInEachRow = 6,
) {
    for (side in Side.entries) {
        for (type in PieceType.entries.sortedByDescending { it.ordinal }) {
            val piece = Piece.of(side, type)
            PaletteTile(chosen == piece, pieceName(piece), { onChoose(piece) }) { Image(piecePainter(piece), null, Modifier.padding(5.dp)) }
        }
    }
    hands()
}

@Composable
private fun PaletteTile(isChosen: Boolean, name: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    val shape = MaterialTheme.shapes.small
    Sounding(Sound.CHOOSE) {
        Box(
            Modifier
                .size(48.dp)
                .clip(shape)
                // On the board's own colour, the one background both sides' pieces are drawn to stand out from.
                .background(LocalBoardStyle.current.palette.dark)
                .border(if (isChosen) 3.dp else 1.dp, if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.forge.cardEdge, shape)
                .selectable(isChosen, role = Role.RadioButton, onClick = onClick)
                .semantics { contentDescription = name },
            Alignment.Center,
        ) { content() }
    }
}
