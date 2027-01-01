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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardTouch
import com.chessforge.board.Chessboard
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.pieceName
import com.chessforge.board.piecePainter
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
import com.chessforge.study.GameButton
import com.chessforge.study.GameMetrics
import com.chessforge.study.Hinge
import com.chessforge.study.StudyPage
import com.chessforge.study.ViewSwitch

private val PiecesSaver = listSaver<Map<Square, Piece>, Int>(
    { pieces -> pieces.flatMap { (square, piece) -> listOf(square.index, piece.ordinal) } },
    { values -> values.chunked(2).associate { (square, piece) -> Square(square) to Piece.entries[piece] } },
)

/**
 * Puts pieces wherever they are wanted: choose one, then touch squares. Touching the same piece again takes it away.
 *
 * @param start what is on the board at first.
 * @param onAsk asks Stockfish about the position, while [onUse] only puts it on the laboratory's board.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(start: Position, onAsk: (Position) -> Unit, onUse: (Position) -> Unit, onChangeView: () -> Unit, onLeave: () -> Unit, modifier: Modifier = Modifier, hinge: Hinge? = null) {
    var pieces by rememberSaveable(stateSaver = PiecesSaver) { mutableStateOf(start.pieces) }
    var side by rememberSaveable { mutableStateOf(start.sideToMove) }
    // Null for the hand that takes pieces away.
    var chosen by rememberSaveable { mutableStateOf<Piece?>(Piece.WHITE_PAWN) }
    var orientation by rememberSaveable { mutableStateOf(Side.WHITE) }
    val position = Fen.compose(pieces, side)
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
                    Palette(chosen) { chosen = it }
                    Row(Modifier.widthIn(max = 420.dp).fillMaxWidth().selectableGroup(), Arrangement.spacedBy(8.dp)) {
                        Pill(stringResource(R.string.lab_white_moves), side == Side.WHITE, { side = Side.WHITE }, Modifier.weight(1f))
                        Pill(stringResource(R.string.lab_black_moves), side == Side.BLACK, { side = Side.BLACK }, Modifier.weight(1f))
                    }
                    Text(
                        if (isPlayable) stringResource(R.string.lab_playable) else Fen.faultOf(pieces, side)?.let { explanation(it, side) } ?: stringResource(R.string.lab_over),
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                        PillButton(stringResource(R.string.lab_clear), { pieces = emptyMap() })
                        PillButton(stringResource(R.string.lab_usual), { pieces = Position.START.pieces; side = Side.WHITE })
                        PillButton(stringResource(R.string.lab_turn), { orientation = orientation.opposite })
                    }
                    Quiet(stringResource(R.string.lab_castling))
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
            touch = BoardTouch(Square.all.toSet()) { square -> pieces = if (chosen == null || pieces[square] == chosen) pieces - square else pieces + (square to chosen!!) },
            seen = pieces,
        )
    }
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

/** All pieces to choose from, and the hand that takes them away. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Palette(chosen: Piece?, onChoose: (Piece?) -> Unit) = FlowRow(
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
    Pill(stringResource(R.string.lab_take_away), chosen == null, { onChoose(null) })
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
