package com.chessforge.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.chessforge.coach.Remark
import com.chessforge.coach.rememberCoachWriter
import com.chessforge.design.Art
import com.chessforge.design.ForgeBackground
import com.chessforge.design.Hoot
import com.chessforge.design.HootsVoice
import com.chessforge.design.Meaning
import com.chessforge.design.Mood
import com.chessforge.design.PrimaryButton
import com.chessforge.design.ScreenHeader
import com.chessforge.design.Stars
import com.chessforge.player.Outcome
import com.chessforge.player.theme
import com.chessforge.sound.LocalSounds
import com.chessforge.sound.Sound
import com.chessforge.sound.SoundOnce
import com.chessforge.study.CardContent
import com.chessforge.study.GameButton
import com.chessforge.study.GameMetrics
import com.chessforge.study.Hinge
import com.chessforge.study.StudyPage
import com.chessforge.study.ViewSwitch
import com.chessforge.coach.R as PunR

interface PracticeActions {
    fun play(move: Move)
    fun hint()
    fun tryAgain()
    fun next()

    /** Opens the game the position comes from, at the mistake. */
    fun openGame(gameId: String, ply: Int)

    /** Opens other positions about the same thing. */
    fun similar(theme: String)

    /** From the board on a table to the flat one, or back. */
    fun changeView()
    fun leave()
}

/** One of the player's own mistakes on the board, laid out like a game so that nothing has to be learned anew. */
@Composable
fun PracticeScreen(state: PracticeState, actions: PracticeActions, modifier: Modifier = Modifier, hinge: Hinge? = null) {
    when (state) {
        PracticeState.Loading -> ForgeBackground(modifier.fillMaxSize()) {}
        is PracticeState.Finished -> ForgeBackground(modifier.fillMaxSize()) { Finished(state, actions) }
        is PracticeState.Ready -> {
            val ui = state.ui
            val remark = remark(ui)
            // The same board as in the game the position comes from.
            StudyPage(ui.exercise.gameId, { PracticeHeader(ui, actions) }, cardContent(ui, remark, actions), buttons(ui, actions), modifier, hinge) { place ->
                Box(place) {
                    Chessboard(
                        position = ui.position,
                        orientation = ui.side,
                        modifier = Modifier.fillMaxSize(),
                        style = LocalBoardStyle.current,
                        lastMove = ui.lastMove,
                        marks = remark?.marks ?: BoardMarks.None,
                        interactive = ui.isPlayable,
                        onMove = actions::play,
                    )
                    if (ui.step is PracticeStep.Solved) key(ui.number) { Stars(Modifier.matchParentSize()) }
                }
            }
        }
    }
}

@Composable
private fun PracticeHeader(ui: PracticeUi, actions: PracticeActions) = ScreenHeader(
    stringResource(if (ui.isOneGame) R.string.play_decide_again else R.string.play_practice_kind),
    stringResource(R.string.play_practice_number, ui.number, ui.total),
    Modifier.height(GameMetrics.Header),
    onBack = actions::leave,
    backLabel = stringResource(R.string.play_leave),
    titleModifier = Modifier.testTag("status"),
) { ViewSwitch(actions::changeView) }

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
        stringResource(if (ui.isOneGame) R.string.play_decide_title else R.string.play_practice_title),
        stringResource(if (ui.isOneGame) R.string.play_decide_task else R.string.play_practice_task, sideName(ui.side)),
        listOfNotNull(
            stringResource(R.string.play_practice_origin, gameTitle(ui.example.record.mode), ui.position.fullmoveNumber),
            pluralStringResource(R.plurals.play_practice_times, ui.exercise.times, ui.exercise.times).takeIf { ui.exercise.times > 1 },
        ),
        acts = listOf(Mood.CURIOUS, Mood.WATCHING),
        beat = ui.exercise,
    )
    is PracticeStep.Working ->
        CardContent(stringResource(if (step.tried == null) R.string.play_coach_thinking else R.string.play_practice_checking), progress = 0 to 0, acts = listOf(Mood.THINKING))
    is PracticeStep.Hint -> CardContent(
        checkNotNull(remark),
        actions = when (step.step) {
            1 -> listOf(stringResource(R.string.play_coach_where) to actions::hint)
            2 -> listOf(stringResource(R.string.play_coach_move) to actions::hint)
            else -> emptyList()
        },
        acts = hintActs(step.step),
        sound = Sound.HINT,
    )
    is PracticeStep.NotYet -> CardContent(stringResource(R.string.play_practice_not_yet), checkNotNull(remark).short, remark.more, remark.meaning, acts = listOf(Mood.WINCING, Mood.COMFORTING), beat = step)
    is PracticeStep.Solved -> {
        val before = rememberCoachWriter().review(ui.example.review)
        CardContent(
            checkNotNull(remark).title,
            remark.short,
            remark.more + "${stringResource(R.string.play_practice_before)} ${before.title}" + before.paragraphs.take(1),
            Meaning.LEARNED,
            actions = listOfNotNull(ui.example.review.theme?.let { theme -> stringResource(R.string.play_similar) to { actions.similar(theme) } }),
            acts = listOf(Mood.CELEBRATING, Mood.PROUD),
            pun = Puns(LocalResources.current).pick(PunR.array.coach_pun_learned, ui.example.record.id.hashCode() + ui.exercise.ply),
        )
    }
    is PracticeStep.Failed ->
        CardContent(stringResource(R.string.play_status_engine_stopped), stringResource(R.string.play_practice_failed), meaning = Meaning.MISTAKE, art = Art.WARNING)
}

@Composable
private fun Finished(state: PracticeState.Finished, actions: PracticeActions) {
    val outcomes = state.outcomes
    val alone = outcomes.count { it == Outcome.ALONE }
    if (outcomes.isNotEmpty()) SoundOnce("finished", if (alone > 0) Sound.FINISHED else Sound.WRONG)
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally) {
            Column(Modifier.widthIn(max = 460.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
                val acts = if (alone > 0) listOf(Mood.CELEBRATING) else if (outcomes.isEmpty()) listOf(Mood.WAVING, Mood.WATCHING) else listOf(Mood.COMFORTING)
                val headline = stringResource(if (outcomes.isEmpty()) R.string.play_practice_nothing else R.string.play_practice_done)
                val sounds = LocalSounds.current
                HootsVoice("finished", acts, wait = if (outcomes.isEmpty()) 500 else 1_600) { headline }
                Hoot(acts, 148.dp, isTalking = { sounds.isTalking })
                Text(
                    headline,
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                )
                val lines = if (state.isOneGame) {
                    listOf(if (outcomes.isEmpty()) stringResource(R.string.play_decide_nothing) else pluralStringResource(R.plurals.play_decide_result, outcomes.size, alone, outcomes.size))
                } else if (outcomes.isEmpty()) {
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
