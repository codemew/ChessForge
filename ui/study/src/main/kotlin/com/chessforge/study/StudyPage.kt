package com.chessforge.study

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.chessforge.board.LocalBoardStyle
import com.chessforge.design.ForgeBackground

/**
 * A page for one position at a time: board, card and buttons, arranged like a game so that nothing has to be learned
 * anew.
 *
 * @param boardId things with the same id get the same board; see `BoardStyle.forGame`.
 * @param header as high as [GameMetrics.Header].
 * @param below something small under the board, such as the moves so far.
 * @param board fills the space it is given.
 */
@Composable
fun StudyPage(
    boardId: String,
    header: @Composable () -> Unit,
    card: CardContent,
    buttons: List<GameButton>,
    modifier: Modifier = Modifier,
    hinge: Hinge? = null,
    below: (@Composable () -> Unit)? = null,
    board: @Composable (Modifier) -> Unit,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    ForgeBackground(modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
            val left = insets.calculateLeftPadding(LocalLayoutDirection.current)
            val top = insets.calculateTopPadding()
            val shift = if (hinge?.isVertical == true) left else top
            val style = LocalBoardStyle.current.forGame(boardId)
            val layout = chooseGameLayout(maxWidth, maxHeight, hinge?.copy(start = hinge.start - shift, end = hinge.end - shift), style.aspect)
            CompositionLocalProvider(LocalBoardStyle provides style) {
                Arranged(layout, header, card, buttons, Modifier.keepScreenOn(), below) {
                    board(Modifier.size(layout.board, layout.board * style.aspect))
                }
            }
        }
    }
}

@Composable
private fun Arranged(
    layout: GameLayout,
    header: @Composable () -> Unit,
    card: CardContent,
    buttons: List<GameButton>,
    modifier: Modifier,
    below: (@Composable () -> Unit)?,
    board: @Composable () -> Unit,
) {
    val panel: @Composable (Modifier) -> Unit = { room ->
        Column(room, horizontalAlignment = Alignment.CenterHorizontally) {
            header()
            below?.invoke()
            CardSpace(card, Modifier.fillMaxWidth().weight(1f).padding(vertical = 8.dp))
            ButtonRow(buttons)
        }
    }
    when (layout) {
        is GameLayout.Stacked -> Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            header()
            board()
            below?.invoke()
            CardSpace(card, Modifier.widthIn(max = 640.dp).fillMaxWidth().weight(1f).padding(12.dp))
            ButtonRow(buttons)
        }
        is GameLayout.Tabletop -> Column(modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().height(layout.hinge.start), Alignment.Center) { board() }
            Spacer(Modifier.height(layout.hinge.end - layout.hinge.start))
            panel(Modifier.weight(1f).padding(horizontal = GameMetrics.Gutter))
        }
        is GameLayout.Book -> Row(modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(layout.hinge.start), Alignment.Center) { board() }
            Spacer(Modifier.width(layout.hinge.end - layout.hinge.start))
            panel(Modifier.weight(1f).fillMaxHeight().padding(horizontal = GameMetrics.Gutter))
        }
        is GameLayout.SideBySide -> Row(
            modifier.fillMaxSize().padding(GameMetrics.Gutter),
            Arrangement.spacedBy(GameMetrics.Gutter, Alignment.CenterHorizontally),
            Alignment.CenterVertically,
        ) {
            board()
            panel(Modifier.width(layout.panel).fillMaxHeight())
        }
        is GameLayout.Scrolling -> Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            header()
            board()
            below?.invoke()
            CoachCard(card, Modifier.padding(8.dp).heightIn(max = 420.dp))
            ButtonRow(buttons)
        }
    }
}
