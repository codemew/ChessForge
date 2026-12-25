package com.chessforge.library

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardDiagram
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Side
import com.chessforge.data.GameSummary
import com.chessforge.design.ForgeIconButton
import com.chessforge.game.GameMode
import com.chessforge.play.gameTitle
import com.chessforge.play.resultText
import com.chessforge.design.R as DesignR

/** Every game played on this device, latest first. */
@Composable
fun LibraryScreen(
    state: LibraryState,
    onOpen: (String) -> Unit,
    onShare: (String) -> Unit,
    onDelete: (String) -> Unit,
    onUndoDelete: () -> Unit,
    onDeleteSettled: () -> Unit,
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
            contentPadding = PaddingValues(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    stringResource(R.string.library_title),
                    Modifier.padding(vertical = 8.dp).semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
            if (state.games.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        stringResource(R.string.library_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(state.games, key = { it.id }) { game ->
                GameCard(game, { onOpen(game.id) }, { onShare(game.id) }, { onDelete(game.id) }, Modifier.animateItem())
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun GameCard(game: GameSummary, onOpen: () -> Unit, onShare: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onOpen, modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            val orientation = (game.mode as? GameMode.VersusComputer)?.humanSide ?: Side.WHITE
            BoardDiagram(game.position, orientation, null, Modifier.size(88.dp), LocalBoardStyle.current.copy(showCoordinates = false))
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(gameTitle(game.mode), style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    game.result?.let { resultText(it) } ?: stringResource(R.string.library_unfinished),
                    style = MaterialTheme.typography.bodyMedium,
                )
                val moves = (game.plyCount + 1) / 2
                val played = DateUtils.formatDateTime(LocalContext.current, game.updatedAtMillis, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH)
                Text(
                    pluralStringResource(R.plurals.library_details, moves, moves, played),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CardMenu(onShare, onDelete)
        }
    }
}

@Composable
private fun CardMenu(onShare: () -> Unit, onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        ForgeIconButton(DesignR.drawable.ic_more_vert, stringResource(R.string.library_more), { open = true })
        DropdownMenu(open, { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.library_share)) },
                leadingIcon = { Icon(painterResource(DesignR.drawable.ic_share), contentDescription = null) },
                onClick = { open = false; onShare() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.library_delete)) },
                leadingIcon = { Icon(painterResource(DesignR.drawable.ic_delete), contentDescription = null) },
                onClick = { open = false; onDelete() },
            )
        }
    }
}
