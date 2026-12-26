package com.chessforge.play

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chessforge.analysis.CoachState
import com.chessforge.board.BoardMarks
import com.chessforge.board.Chessboard
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Move
import com.chessforge.coach.Remark
import com.chessforge.coach.rememberCoachWriter
import com.chessforge.design.ForgeIconButton
import com.chessforge.design.PrimaryButton
import com.chessforge.player.Outcome
import com.chessforge.design.R as DesignR

interface PracticeActions {
    fun play(move: Move)
    fun hint()
    fun tryAgain()
    fun next()

    /** Opens the game the position comes from, at the mistake. */
    fun openGame(gameId: String, ply: Int)
    fun leave()
}

/** One of the player's own mistakes on the board, laid out like a game so that nothing has to be learned anew. */
@Composable
fun PracticeScreen(state: PracticeState, actions: PracticeActions, modifier: Modifier = Modifier, hinge: Hinge? = null) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
            when (state) {
                PracticeState.Loading -> Unit
                is PracticeState.Finished -> Finished(state.outcomes, actions)
                is PracticeState.Ready -> {
                    val left = insets.calculateLeftPadding(LocalLayoutDirection.current)
                    val top = insets.calculateTopPadding()
                    val shift = if (hinge?.isVertical == true) left else top
                    val layout = chooseGameLayout(maxWidth, maxHeight, hinge?.copy(start = hinge.start - shift, end = hinge.end - shift))
                    Exercise(state.ui, actions, layout, Modifier.keepScreenOn())
                }
            }
        }
    }
}

@Composable
private fun Exercise(ui: PracticeUi, actions: PracticeActions, layout: GameLayout, modifier: Modifier) {
    val remark = remark(ui)
    val card = cardContent(ui, remark, actions)
    val board: @Composable () -> Unit = {
        Chessboard(
            position = ui.position,
            orientation = ui.side,
            modifier = Modifier.size(layout.board),
            style = LocalBoardStyle.current,
            lastMove = ui.lastMove,
            marks = remark?.marks ?: BoardMarks.None,
            interactive = ui.isPlayable,
            onMove = actions::play,
        )
    }
    val panel: @Composable (Modifier) -> Unit = { room ->
        Column(room) {
            PracticeTitle(ui, actions)
            CardSpace(card, Modifier.fillMaxWidth().weight(1f).padding(top = 4.dp))
        }
    }
    when (layout) {
        is GameLayout.Stacked -> Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            PracticeTitle(ui, actions)
            board()
            CardSpace(card, Modifier.widthIn(max = 640.dp).fillMaxWidth().weight(1f).padding(12.dp))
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
        is GameLayout.SideBySide -> BesideBoard(modifier, layout.panel, board, panel)
        is GameLayout.ThreePane -> BesideBoard(modifier, layout.panel, board, panel)
        is GameLayout.Scrolling -> Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            PracticeTitle(ui, actions)
            board()
            CoachCard(card, Modifier.padding(8.dp).heightIn(max = 420.dp))
        }
    }
}

@Composable
private fun BesideBoard(modifier: Modifier, width: Dp, board: @Composable () -> Unit, panel: @Composable (Modifier) -> Unit) = Row(
    modifier.fillMaxSize().padding(GameMetrics.Gutter),
    Arrangement.spacedBy(GameMetrics.Gutter, Alignment.CenterHorizontally),
    Alignment.CenterVertically,
) {
    board()
    panel(Modifier.width(width).fillMaxHeight())
}

@Composable
private fun PracticeTitle(ui: PracticeUi, actions: PracticeActions) {
    Row(Modifier.fillMaxWidth().height(GameMetrics.TitleBar), verticalAlignment = Alignment.CenterVertically) {
        ForgeIconButton(DesignR.drawable.ic_arrow_back, stringResource(R.string.play_leave), actions::leave)
        Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
            Text(
                stringResource(R.string.play_practice_number, ui.number, ui.total),
                Modifier.testTag("status"),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                gameTitle(ui.example.record.mode),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** What the coach says and points at, or null while the player is alone with the position. */
@Composable
private fun remark(ui: PracticeUi): Remark? {
    val writer = rememberCoachWriter()
    return remember(writer, ui.step) {
        when (val step = ui.step) {
            is PracticeStep.Hint -> writer.hint(step.advice, step.step)
            is PracticeStep.NotYet -> writer.warning(step.review, 2)
            is PracticeStep.Solved -> writer.review(step.review)
            else -> null
        }
    }
}

@Composable
private fun cardContent(ui: PracticeUi, remark: Remark?, actions: PracticeActions): CardContent {
    val hint = stringResource(R.string.play_hint) to actions::hint
    val again = stringResource(R.string.play_try_again) to actions::tryAgain
    val done = listOf(
        stringResource(R.string.play_practice_next) to actions::next,
        stringResource(R.string.play_practice_open) to { actions.openGame(ui.exercise.gameId, ui.exercise.ply) },
    )
    return when (val step = ui.step) {
        PracticeStep.Finding -> CardContent(
            stringResource(R.string.play_practice_title),
            listOfNotNull(
                stringResource(R.string.play_practice_task, sideName(ui.side), ui.position.fullmoveNumber),
                pluralStringResource(R.plurals.play_practice_times, ui.exercise.times, ui.exercise.times).takeIf { ui.exercise.times > 1 },
            ),
            listOf(hint),
        )
        is PracticeStep.Working -> CardContent(
            stringResource(if (step.tried == null) R.string.play_coach_thinking else R.string.play_practice_checking),
            emptyList(),
            emptyList(),
            progress = 0 to 0,
        )
        is PracticeStep.Hint -> CardContent(
            checkNotNull(remark).title,
            remark.paragraphs,
            when (step.step) {
                1 -> listOf(stringResource(R.string.play_coach_where) to actions::hint)
                2 -> listOf(stringResource(R.string.play_coach_move) to actions::hint)
                else -> done
            },
        )
        is PracticeStep.NotYet -> CardContent(
            stringResource(R.string.play_practice_not_yet),
            checkNotNull(remark).paragraphs,
            listOf(again, hint),
        )
        is PracticeStep.Solved -> CardContent(
            checkNotNull(remark).title,
            remark.paragraphs + stringResource(R.string.play_practice_before) + rememberCoachWriter().review(ui.example.review).let {
                listOf(it.title) + it.paragraphs.take(1)
            },
            done,
        )
        is PracticeStep.Failed -> CardContent(
            stringResource(R.string.play_status_engine_stopped),
            listOf(stringResource(R.string.play_practice_failed)),
            listOf(again),
        )
    }
}

@Composable
private fun Finished(outcomes: List<Outcome>, actions: PracticeActions) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Text(
            stringResource(if (outcomes.isEmpty()) R.string.play_practice_nothing else R.string.play_practice_done),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        val alone = outcomes.count { it == Outcome.ALONE }
        val lines = if (outcomes.isEmpty()) {
            listOf(stringResource(R.string.play_practice_nothing_detail))
        } else {
            listOf(pluralStringResource(R.plurals.play_practice_result, outcomes.size, alone, outcomes.size), stringResource(R.string.play_practice_returns))
        }
        for (line in lines) {
            Text(line, Modifier.widthIn(max = 480.dp).padding(top = 12.dp), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
        PrimaryButton(stringResource(R.string.play_practice_leave), actions::leave, Modifier.padding(top = 28.dp))
    }
}
