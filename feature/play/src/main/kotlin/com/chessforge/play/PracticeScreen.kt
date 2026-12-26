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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardMarks
import com.chessforge.board.Chessboard
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Move
import com.chessforge.coach.Puns
import com.chessforge.coach.R as PunR
import com.chessforge.coach.Remark
import com.chessforge.coach.rememberCoachWriter
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeBackground
import com.chessforge.design.Meaning
import com.chessforge.design.PrimaryButton
import com.chessforge.design.ScreenHeader
import com.chessforge.design.Stars
import com.chessforge.player.Outcome

interface PracticeActions {
    fun play(move: Move)
    fun hint()
    fun tryAgain()
    fun next()

    /** Opens the game the position comes from, at the mistake. */
    fun openGame(gameId: String, ply: Int)

    /** From the board on a table to the flat one, or back. */
    fun changeView()
    fun leave()
}

/** One of the player's own mistakes on the board, laid out like a game so that nothing has to be learned anew. */
@Composable
fun PracticeScreen(state: PracticeState, actions: PracticeActions, modifier: Modifier = Modifier, hinge: Hinge? = null) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    ForgeBackground(modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
            when (state) {
                PracticeState.Loading -> Unit
                is PracticeState.Finished -> Finished(state.outcomes, actions)
                is PracticeState.Ready -> {
                    val left = insets.calculateLeftPadding(LocalLayoutDirection.current)
                    val top = insets.calculateTopPadding()
                    val shift = if (hinge?.isVertical == true) left else top
                    // The same board as in the game the position comes from.
                    val style = LocalBoardStyle.current.forGame(state.ui.exercise.gameId)
                    val layout = chooseGameLayout(maxWidth, maxHeight, hinge?.copy(start = hinge.start - shift, end = hinge.end - shift), style.aspect)
                    CompositionLocalProvider(LocalBoardStyle provides style) { Exercise(state.ui, actions, layout, Modifier.keepScreenOn()) }
                }
            }
        }
    }
}

@Composable
private fun Exercise(ui: PracticeUi, actions: PracticeActions, layout: GameLayout, modifier: Modifier) {
    val remark = remark(ui)
    val card = cardContent(ui, remark, actions)
    val buttons = buttons(ui, actions)
    val board: @Composable () -> Unit = {
        val style = LocalBoardStyle.current
        Box(Modifier.size(layout.board, layout.board * style.aspect)) {
            Chessboard(
                position = ui.position,
                orientation = ui.side,
                modifier = Modifier.fillMaxSize(),
                style = style,
                lastMove = ui.lastMove,
                marks = remark?.marks ?: BoardMarks.None,
                interactive = ui.isPlayable,
                onMove = actions::play,
            )
            if (ui.step is PracticeStep.Solved) key(ui.number) { Stars(Modifier.matchParentSize()) }
        }
    }
    val panel: @Composable (Modifier) -> Unit = { room ->
        Column(room, horizontalAlignment = Alignment.CenterHorizontally) {
            PracticeHeader(ui, actions)
            CardSpace(card, Modifier.fillMaxWidth().weight(1f).padding(vertical = 8.dp))
            ButtonRow(buttons)
        }
    }
    when (layout) {
        is GameLayout.Stacked -> Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            PracticeHeader(ui, actions)
            board()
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
            PracticeHeader(ui, actions)
            board()
            CoachCard(card, Modifier.padding(8.dp).heightIn(max = 420.dp))
            ButtonRow(buttons)
        }
    }
}

@Composable
private fun PracticeHeader(ui: PracticeUi, actions: PracticeActions) = ScreenHeader(
    stringResource(R.string.play_practice_kind),
    stringResource(R.string.play_practice_number, ui.number, ui.total),
    Modifier.height(GameMetrics.Header),
    onBack = actions::leave,
    backLabel = stringResource(R.string.play_leave),
    titleModifier = Modifier.testTag("status"),
) { ViewButton(actions::changeView) }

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
private fun buttons(ui: PracticeUi, actions: PracticeActions): List<GameButton> {
    val hint = GameButton(stringResource(R.string.play_hint), Art.BULB, isEnabled = ui.step !is PracticeStep.Working, onClick = actions::hint)
    val again = GameButton(stringResource(R.string.play_try_again), Art.BACK, isMain = true, onClick = actions::tryAgain)
    return when {
        ui.isDone -> listOf(
            GameButton(stringResource(R.string.play_practice_next), Art.PUZZLE, isMain = true, onClick = actions::next),
            GameButton(stringResource(R.string.play_practice_open), Art.SCROLL) { actions.openGame(ui.exercise.gameId, ui.exercise.ply) },
        )
        ui.step is PracticeStep.NotYet -> listOf(again, hint)
        ui.step is PracticeStep.Failed -> listOf(again)
        else -> listOf(hint)
    }
}

@Composable
private fun cardContent(ui: PracticeUi, remark: Remark?, actions: PracticeActions): CardContent = when (val step = ui.step) {
    PracticeStep.Finding -> CardContent(
        stringResource(R.string.play_practice_title),
        stringResource(R.string.play_practice_task, sideName(ui.side)),
        listOfNotNull(
            stringResource(R.string.play_practice_origin, gameTitle(ui.example.record.mode), ui.position.fullmoveNumber),
            pluralStringResource(R.plurals.play_practice_times, ui.exercise.times, ui.exercise.times).takeIf { ui.exercise.times > 1 },
        ),
    )
    is PracticeStep.Working ->
        CardContent(stringResource(if (step.tried == null) R.string.play_coach_thinking else R.string.play_practice_checking), progress = 0 to 0)
    is PracticeStep.Hint -> CardContent(
        checkNotNull(remark),
        actions = when (step.step) {
            1 -> listOf(stringResource(R.string.play_coach_where) to actions::hint)
            2 -> listOf(stringResource(R.string.play_coach_move) to actions::hint)
            else -> emptyList()
        },
    )
    is PracticeStep.NotYet -> CardContent(stringResource(R.string.play_practice_not_yet), checkNotNull(remark).short, remark.more, remark.meaning)
    is PracticeStep.Solved -> {
        val before = rememberCoachWriter().review(ui.example.review)
        CardContent(
            checkNotNull(remark).title,
            remark.short,
            remark.more + "${stringResource(R.string.play_practice_before)} ${before.title}" + before.paragraphs.take(1),
            Meaning.LEARNED,
            pun = Puns(LocalResources.current).pick(PunR.array.coach_pun_learned, ui.example.record.id.hashCode() + ui.exercise.ply),
        )
    }
    is PracticeStep.Failed ->
        CardContent(stringResource(R.string.play_status_engine_stopped), stringResource(R.string.play_practice_failed), meaning = Meaning.MISTAKE, art = Art.WARNING)
}

@Composable
private fun Finished(outcomes: List<Outcome>, actions: PracticeActions) {
    val alone = outcomes.count { it == Outcome.ALONE }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally) {
            Column(Modifier.widthIn(max = 460.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
                ArtImage(if (alone > 0) Art.STAR else Art.OWL, 96.dp)
                Text(
                    stringResource(if (outcomes.isEmpty()) R.string.play_practice_nothing else R.string.play_practice_done),
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                )
                val lines = if (outcomes.isEmpty()) {
                    listOf(stringResource(R.string.play_practice_nothing_detail))
                } else {
                    listOf(pluralStringResource(R.plurals.play_practice_result, outcomes.size, alone, outcomes.size), stringResource(R.string.play_practice_returns))
                }
                for (line in lines) Text(line, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                PrimaryButton(stringResource(R.string.play_practice_leave), actions::leave, Modifier.padding(top = 16.dp).fillMaxWidth())
            }
        }
        if (alone > 0) Stars(Modifier.matchParentSize())
    }
}
