package com.chessforge.library

import android.content.ClipData
import android.text.format.DateUtils
import android.view.View
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardDiagram
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Side
import com.chessforge.data.GameSummary
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeCard
import com.chessforge.design.ForgeIconButton
import com.chessforge.design.PageTitle
import com.chessforge.design.Quiet
import com.chessforge.design.SecondaryButton
import com.chessforge.game.GameMode
import com.chessforge.play.art
import com.chessforge.play.gameTitle
import com.chessforge.play.playersOf
import com.chessforge.play.resultText
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounding
import kotlinx.coroutines.launch
import com.chessforge.design.R as DesignR
import com.chessforge.play.R as PlayR

/** Every game played on this device, latest first. */
@Composable
fun LibraryScreen(
    state: LibraryState,
    onOpen: (String) -> Unit,
    onShare: (String) -> Unit,
    onDelete: (String) -> Unit,
    onUndoDelete: () -> Unit,
    onDeleteSettled: () -> Unit,
    onImport: () -> Unit,
    onRecord: () -> Unit,
    /** A game as PGN, to be dragged into another window; null if it is gone. */
    textOf: suspend (String) -> String?,
    modifier: Modifier = Modifier,
) {
    if (state !is LibraryState.Ready) return
    val snackbar = remember { SnackbarHostState() }
    val deleted = stringResource(R.string.library_deleted)
    val undo = stringResource(R.string.library_undo)
    LaunchedEffect(state.deletedId) {
        if (state.deletedId == null) return@LaunchedEffect
        val answer = snackbar.showSnackbar(deleted, undo, duration = SnackbarDuration.Long)
        if (answer == SnackbarResult.ActionPerformed) onUndoDelete() else onDeleteSettled()
    }
    // The offer to undo ends with this screen; the game must not linger on the others.
    val settle by rememberUpdatedState(onDeleteSettled)
    DisposableEffect(Unit) { onDispose { settle() } }
    Box(modifier.fillMaxSize()) {
        LazyVerticalGrid(
            GridCells.Adaptive(minSize = 320.dp),
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(Modifier.padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    PageTitle(stringResource(R.string.library_kind), stringResource(R.string.library_title), Modifier.weight(1f))
                    SecondaryButton(stringResource(R.string.library_import), onImport, art = Art.BOX)
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                ActionCard(Art.SCROLL, null, stringResource(PlayR.string.play_record), stringResource(PlayR.string.play_record_detail), onRecord)
            }
            if (state.games.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(Modifier.padding(vertical = 48.dp), Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally) {
                        ArtImage(Art.BOX, 72.dp)
                        Text(stringResource(R.string.library_empty), Modifier.widthIn(max = 360.dp), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                    }
                }
            }
            items(state.games, key = { it.id }) { game ->
                GameCard(game, { onOpen(game.id) }, { onShare(game.id) }, { onDelete(game.id) }, Modifier.animateItem().draggable(game, textOf))
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

/** Pressed for a moment, the game can be carried to another window. */
@Composable
private fun Modifier.draggable(game: GameSummary, textOf: suspend (String) -> String?): Modifier {
    val scope = rememberCoroutineScope()
    val title = gameTitle(game.mode)
    val text = remember(game.id) { arrayOf<String?>(null) }
    return pointerInput(game.id) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            // Android wants the text at once when the drag begins, so it is fetched while the finger is still resting.
            scope.launch { text[0] = textOf(game.id) }
        }
    }.dragAndDropSource { _ ->
        text[0]?.let { DragAndDropTransferData(ClipData.newPlainText(title, it), localState = DRAGGED_GAME, flags = View.DRAG_FLAG_GLOBAL) }
    }
}

/** Tells the app that a game comes from its own list, and has no need to be imported. */
const val DRAGGED_GAME = "game of this app"

@Composable
private fun GameCard(game: GameSummary, onOpen: () -> Unit, onShare: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    ForgeCard(modifier.fillMaxWidth(), onOpen) {
        Row(Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            val orientation = game.mode.ownSide ?: Side.WHITE
            BoardDiagram(game.position, orientation, null, Modifier.size(96.dp), LocalBoardStyle.current.forGame(game.id).copy(showCoordinates = false))
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(gameTitle(game.mode), style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                (game.mode as? GameMode.Imported)?.takeIf { !it.title.isNullOrBlank() }?.let { Quiet(playersOf(it)) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    ArtImage(outcomeArt(game), 18.dp)
                    Text(game.result?.let { resultText(it) } ?: stringResource(R.string.library_unfinished), style = MaterialTheme.typography.bodyMedium)
                }
                val moves = (game.plyCount + 1) / 2
                val played = DateUtils.formatDateTime(LocalContext.current, game.playedAtMillis, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH)
                Quiet(pluralStringResource(R.plurals.library_details, moves, moves, played), style = MaterialTheme.typography.bodySmall)
            }
            CardMenu(onShare, onDelete)
        }
    }
}

private fun outcomeArt(game: GameSummary): Art {
    val result = game.result ?: return Art.HOURGLASS
    val mode = game.mode
    return when {
        result.isDraw -> Art.HANDSHAKE
        result.winner == null -> Art.SCROLL
        mode is GameMode.VersusComputer && result.winner != mode.humanSide -> mode.art
        mode.ownSide != null && result.winner != mode.ownSide -> Art.FLAG
        else -> Art.TROPHY
    }
}

@Composable
private fun CardMenu(onShare: () -> Unit, onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        ForgeIconButton(DesignR.drawable.ic_more_vert, stringResource(R.string.library_more), { open = true })
        DropdownMenu(open, { open = false }, shape = MaterialTheme.shapes.medium) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.library_share)) },
                leadingIcon = { Icon(painterResource(DesignR.drawable.ic_share), contentDescription = null) },
                onClick = { open = false; onShare() },
            )
            Sounding(Sound.REMOVE) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.library_delete)) },
                    leadingIcon = { Icon(painterResource(DesignR.drawable.ic_delete), contentDescription = null) },
                    onClick = { open = false; onDelete() },
                )
            }
        }
    }
}
