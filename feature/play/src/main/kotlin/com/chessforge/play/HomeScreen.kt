package com.chessforge.play

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.chessforge.board.BoardDiagram
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.data.GameSummary
import com.chessforge.design.PrimaryButton
import com.chessforge.game.GameMode
import com.chessforge.design.R as DesignR

/** The board you left, and the two ways to start a new one. */
@Composable
fun HomeScreen(
    state: HomeState,
    onContinue: (String) -> Unit,
    onPlayComputer: () -> Unit,
    onTwoPlayers: () -> Unit,
    onPractise: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state !is HomeState.Ready) return
    BoxWithConstraints(modifier.fillMaxSize()) {
        val padding = if (maxWidth < 600.dp) 20.dp else 32.dp
        val sideways = maxWidth >= 600.dp && maxWidth > maxHeight
        val boardSize = if (sideways) {
            min(maxHeight - padding * 2, maxWidth * 0.5f)
        } else {
            // Leaves the new-game choices in view below the board on every ordinary phone.
            min(maxWidth - padding * 2, min(maxHeight * 0.46f, 560.dp))
        }
        if (sideways) {
            Row(
                Modifier.fillMaxSize().padding(padding),
                Arrangement.spacedBy(48.dp, Alignment.CenterHorizontally),
                Alignment.CenterVertically,
            ) {
                CurrentBoard(state.unfinished, boardSize, onContinue)
                Column(Modifier.widthIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    Heading(state.unfinished, onContinue)
                    Spacer(Modifier.height(36.dp))
                    NewGameChoices(onPlayComputer, onTwoPlayers)
                    Practice(state.exercises, onPractise)
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 560.dp)) {
                    Box(Modifier.align(Alignment.CenterHorizontally)) { CurrentBoard(state.unfinished, boardSize, onContinue) }
                    Spacer(Modifier.height(20.dp))
                    Heading(state.unfinished, onContinue)
                    Spacer(Modifier.height(28.dp))
                    NewGameChoices(onPlayComputer, onTwoPlayers)
                    Practice(state.exercises, onPractise)
                }
            }
        }
    }
}

@Composable
private fun CurrentBoard(game: GameSummary?, size: Dp, onContinue: (String) -> Unit) {
    val orientation = (game?.mode as? GameMode.VersusComputer)?.humanSide ?: Side.WHITE
    val description = game?.let { stringResource(R.string.play_home_board, gameTitle(it.mode)) }
    val board: @Composable () -> Unit = {
        BoardDiagram(game?.position ?: Position.START, orientation, description, Modifier.size(size), LocalBoardStyle.current)
    }
    if (game == null) {
        Box(Modifier.size(size)) { board() }
    } else {
        Surface({ onContinue(game.id) }, Modifier.size(size), shape = MaterialTheme.shapes.extraSmall) { board() }
    }
}

@Composable
private fun Heading(game: GameSummary?, onContinue: (String) -> Unit) {
    if (game == null) {
        Text(stringResource(R.string.play_home_title), Modifier.semantics { heading() }, style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.play_home_first),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(gameTitle(game.mode), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
            Text(
                pluralStringResource(R.plurals.play_home_moves, (game.plyCount + 1) / 2, (game.plyCount + 1) / 2),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PrimaryButton(stringResource(R.string.play_home_continue), { onContinue(game.id) })
    }
}

@Composable
private fun NewGameChoices(onPlayComputer: () -> Unit, onTwoPlayers: () -> Unit) {
    Text(stringResource(R.string.play_home_new), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(10.dp))
    Choice(DesignR.drawable.ic_smart_toy, stringResource(R.string.play_home_computer), stringResource(R.string.play_home_computer_detail), onPlayComputer)
    Spacer(Modifier.height(10.dp))
    Choice(DesignR.drawable.ic_group, stringResource(R.string.play_home_two), stringResource(R.string.play_home_two_detail), onTwoPlayers)
}

/** Only offered when there is something to do. */
@Composable
private fun Practice(exercises: Int, onPractise: () -> Unit) {
    if (exercises == 0) return
    Spacer(Modifier.height(10.dp))
    Choice(
        DesignR.drawable.ic_target,
        stringResource(R.string.play_home_practice),
        pluralStringResource(R.plurals.play_home_practice_detail, exercises, exercises),
        onPractise,
    )
}

@Composable
private fun Choice(@DrawableRes icon: Int, title: String, detail: String, onClick: () -> Unit) {
    Surface(
        onClick,
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
