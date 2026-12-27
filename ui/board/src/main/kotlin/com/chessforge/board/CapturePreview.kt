package com.chessforge.board

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import kotlinx.coroutines.delay

/** Black takes something of White's, in a different way each time: every one leads to another scene if that is chosen automatically. */
internal val LOSSES: List<Pair<Position, Move>> = listOf(
    // A knight takes the queen, another a pawn, a pawn its neighbour, a bishop a pawn from afar, and a queen a pawn not so far away.
    "r1bqkbnr/pppp1ppp/2n5/4Q3/4P3/8/PPPP1PPP/RNB1KBNR b KQkq - 0 3" to "c6e5",
    "rnbqkb1r/pppppppp/5n2/8/4P3/P7/1PPP1PPP/RNBQKBNR b KQkq - 0 2" to "f6e4",
    "rnbqkbnr/ppp1pppp/8/3p4/4P3/P7/1PPP1PPP/RNBQKBNR b KQkq - 0 2" to "d5e4",
    "rnbqkbnr/pppp1ppp/4p3/8/1P6/P7/2PPPPPP/RNBQKBNR b KQkq - 0 2" to "f8b4",
    "rnbqkbnr/ppp1pppp/8/3P4/8/8/PPPP1PPP/RNBQKBNR b KQkq - 0 2" to "d8d5",
).map { (fen, move) -> Fen.parse(fen) to Move.parseUci(move) }

/** Shows how the other side takes a piece on a board in this [style], as soon as another way is chosen, and whenever it is tapped. */
@Composable
fun CapturePreview(style: BoardStyle, modifier: Modifier = Modifier) {
    val captures = style.captures
    val examples = if (captures == CaptureStyle.AUTOMATIC) LOSSES else LOSSES.take(1)
    var taps by remember { mutableIntStateOf(0) }
    val wanted = captures to taps
    // Nothing moves before the player wants to see something.
    val isNew = remember { arrayOf(true) }
    var shown by remember { mutableStateOf(Shown(wanted)) }
    LaunchedEffect(wanted) {
        if (isNew[0]) {
            isNew[0] = false
            return@LaunchedEffect
        }
        for (example in examples.indices) {
            shown = Shown(wanted, example)
            delay(LOOK_MILLIS)
            shown = Shown(wanted, example, isTaken = true)
            delay(SHOW_MILLIS)
        }
    }
    // What was last shown does not count any more as soon as something else is wanted.
    val now = shown.takeIf { it.wanted == wanted } ?: Shown(wanted)
    val label = stringResource(R.string.board_capture_preview)
    Box(
        modifier.aspectRatio(1 / style.aspect).clearAndSetSemantics {
            contentDescription = label
            role = Role.Button
            onClick { taps++; true }
        },
    ) {
        val (before, move) = examples[now.example]
        // A new board for each example: the pieces need not find their way back.
        key(wanted, now.example) {
            Chessboard(if (now.isTaken) before.play(move) else before, Side.WHITE, Modifier.fillMaxSize(), style, move.takeIf { now.isTaken }, showsLosses = true)
        }
        Box(Modifier.matchParentSize().clickable(onClickLabel = label) { taps++ })
    }
}

/** @property wanted the way to take pieces, and how often the board has been tapped. */
private data class Shown(val wanted: Pair<CaptureStyle, Int>, val example: Int = 0, val isTaken: Boolean = false)

/** Time to look at the board before something happens, and to watch it. */
private const val LOOK_MILLIS = 500L
private const val SHOW_MILLIS = 2_100L
