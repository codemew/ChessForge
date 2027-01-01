package com.chessforge.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chessforge.chess.Side
import com.chessforge.coach.Puns
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.Confetti
import com.chessforge.design.ForgeBackground
import com.chessforge.design.ForgeCard
import com.chessforge.design.Hoot
import com.chessforge.design.HootsVoice
import com.chessforge.design.Overline
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.SecondaryButton
import com.chessforge.design.SpeechBubble
import com.chessforge.design.digits
import com.chessforge.design.sentences
import com.chessforge.game.GameMode
import com.chessforge.game.GameResult
import com.chessforge.knowledge.Trap
import com.chessforge.learn.THEMES
import com.chessforge.sound.LocalSounds
import com.chessforge.sound.Sound
import com.chessforge.sound.SoundOnce
import com.chessforge.coach.R as PunR

/** The end of a game: who won, how, and what to do next. Everything on it is counted from the moves. */
@Composable
internal fun GameOver(ui: GameUiState, actions: GameActions, onLook: () -> Unit, onDescribe: () -> Unit) {
    val result = ui.game.result ?: return
    val mode = ui.mode
    // Between two people somebody always wins or shares.
    val isWon = result.winner != null && (mode.ownSide == null || result.winner == mode.ownSide)
    SoundOnce("${ui.session.record.id} is over", if (isWon) Sound.WON else if (result.winner == null) Sound.DRAWN else Sound.LOST)
    ForgeBackground(
        // Keeps touches from reaching the board behind.
        Modifier.fillMaxSize().testTag("result").pointerInput(Unit) {},
    ) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            Arrangement.Center,
            Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 480.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
                if (ui.hasCoach && mode is GameMode.VersusComputer) {
                    val acts = resultActs(result.winner, mode.humanSide)
                    // After the fanfare, or whatever there is instead.
                    val words = sentences(statusText(ui.copy(viewedPly = null)), pun(ui, isWon))
                    val sounds = LocalSounds.current
                    HootsVoice("${ui.session.record.id} is over", acts, letters = 40, wait = if (isWon) 1_900 else 1_400) { words }
                    Hoot(acts, 148.dp, isTalking = { sounds.isTalking })
                } else ArtImage(resultArt(mode, result), 104.dp)
                Text(
                    statusText(ui.copy(viewedPly = null)),
                    Modifier.semantics { heading(); liveRegion = LiveRegionMode.Assertive },
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center,
                )
                Quiet(resultText(result), style = MaterialTheme.typography.bodyLarge)
                if (ui.hasCoach) SpeechBubble(pun(ui, isWon), maxLines = 3)
                Numbers(ui)
                val trap = ui.trap
                val ambush = ui.ambush?.takeIf { it.hasSprung(ui.game.moves) && it.theme in THEMES }
                if (trap != null) Fallen(trap, actions) else if (ambush != null) ActionCard(
                    Art.WARNING, stringResource(R.string.play_ambush_sprung), stringResource(R.string.play_ambush_practise),
                    stringResource(R.string.play_ambush_sprung_theme, stringResource(THEMES.getValue(ambush.theme))), { actions.practise(ambush.theme) },
                )
                if (ui.canReview) PrimaryButton(stringResource(R.string.play_review), { onLook(); actions.review() }, Modifier.fillMaxWidth(), art = Art.LENS)
                val again = stringResource(R.string.play_play_again)
                if (!ui.canPlayAgain) {
                    SecondaryButton(stringResource(R.string.play_details), onDescribe, Modifier.fillMaxWidth(), art = Art.SCROLL)
                } else if (ui.canReview) {
                    SecondaryButton(again, actions::playAgain, Modifier.fillMaxWidth(), art = Art.SWORDS)
                } else {
                    PrimaryButton(again, actions::playAgain, Modifier.fillMaxWidth(), art = Art.SWORDS)
                }
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
                    SecondaryButton(stringResource(R.string.play_look_at_board), onLook, Modifier.weight(1f))
                    SecondaryButton(stringResource(R.string.play_go_home), actions::leave, Modifier.weight(1f))
                }
            }
        }
        if (isWon) Confetti(Modifier.matchParentSize())
    }
}

/** The teacher's last word. The serious part comes with the review. */
@Composable
private fun pun(ui: GameUiState, isWon: Boolean): String {
    val list = when {
        isWon -> PunR.array.coach_pun_win
        ui.game.result?.winner == null -> PunR.array.coach_pun_draw
        else -> PunR.array.coach_pun_loss
    }
    return Puns(LocalResources.current).pick(list, ui.punSeed)
}

/** Somebody who has just been caught is most willing to learn how it was done. */
@Composable
private fun Fallen(trap: Trap, actions: GameActions) = ActionCard(
    Art.WARNING,
    stringResource(R.string.play_trap_fell, trap.name),
    stringResource(R.string.play_trap_learn),
    trap.avoid,
    { actions.learn(trap) },
)

private fun resultArt(mode: GameMode, result: GameResult): Art = when {
    result.winner == null -> Art.HANDSHAKE
    mode is GameMode.VersusComputer && result.winner != mode.humanSide -> mode.art
    mode.ownSide != null && result.winner != mode.ownSide -> Art.FLAG
    else -> Art.TROPHY
}

/** What happened on the board, for both players. */
@Composable
private fun Numbers(ui: GameUiState) = ForgeCard(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(10.dp)) {
        val moves = (ui.game.plies.size + 1) / 2
        Overline(pluralStringResource(R.plurals.play_home_moves, moves, moves))
        Row {
            Box(Modifier.weight(2f))
            for ((art, label) in listOf(Art.SWORDS to R.string.play_captures, Art.WARNING to R.string.play_checks)) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    ArtImage(art, 22.dp)
                    Quiet(stringResource(label), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        for (side in Side.entries) {
            val own = ui.game.plies.filter { it.before.sideToMove == side }
            Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                Text(playerName(ui.mode, side), Modifier.weight(2f), style = MaterialTheme.typography.titleMedium, maxLines = 1)
                for (count in listOf(own.count { it.before.isCapture(it.move) }, own.count { it.after.isCheck })) {
                    Text(digits(count), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
