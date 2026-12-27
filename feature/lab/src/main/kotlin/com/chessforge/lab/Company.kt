package com.chessforge.lab

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.chessforge.analysis.Deed
import com.chessforge.analysis.Quality
import com.chessforge.chess.TerminalState
import com.chessforge.chess.ENGINE_MARK
import com.chessforge.design.Mood
import com.chessforge.game.GameMode
import com.chessforge.study.CardSpace
import com.chessforge.study.Reaction
import com.chessforge.study.asideContent
import com.chessforge.study.own
import com.chessforge.study.react
import com.chessforge.coach.R as CoachR

/** Professor Hoot looks on while somebody tries things out. Not where two people have played: they do without him everywhere. */
@Composable
internal fun Company(ui: LabUi, height: Dp) {
    if (ui.mode is GameMode.TwoPlayers) return
    val reaction = remember(ui) { reactionTo(ui) }
    CardSpace(asideContent(reaction, ui.phrases, turn = ui.path.hashCode(), beat = ui.engine.last?.quality), Modifier.fillMaxWidth().height(height))
}

/**
 * What he makes of the last move on the board. Whether it is good he only says once Stockfish has been asked, and as long as it
 * has not, he does not mention anything the player may have overlooked.
 */
internal fun reactionTo(ui: LabUi): Reaction {
    val last = ui.path.lastOrNull() ?: return react(CoachR.array.hoot_lab_start, Mood.WAVING, Mood.CURIOUS)
    val end = ui.position.terminalState
    if (end != null) return react(CoachR.array.hoot_lab_over, if (end is TerminalState.Checkmate) Mood.DELIGHTED else Mood.SPEAKING, Mood.WATCHING)
    if (ui.isInGame) return react(CoachR.array.hoot_lab_in_game, Mood.THINKING)
    if (ui.isEngineMove) return react(CoachR.array.hoot_lab_engine_move, Mood.CURIOUS, Mood.THINKING)
    val engine = ui.engine
    engine.last?.let { return it.quality.verdict }
    if (engine.isOn && engine.isWorking && !engine.hasFailed) return react(CoachR.array.hoot_lab_asking, Mood.THINKING)
    val entered = ui.opening?.entered
    if (entered != null) return react(CoachR.array.hoot_variation, Mood.PLEASED, Mood.WATCHING).copy(name = entered.name, exactly = entered.remark)
    val before = ui.path.dropLast(1)
    // Other moves of the player's own from the same place.
    val hasOthers = ui.tree.next(before).any { it.move != last && ENGINE_MARK !in it.marks && before + it.move != ui.game.take(ui.path.size) }
    return when {
        hasOthers -> react(CoachR.array.hoot_lab_more_ideas, Mood.PLEASED, Mood.CURIOUS)
        ui.game.isNotEmpty() && ui.departure == 1 -> react(CoachR.array.hoot_lab_first, Mood.CURIOUS, Mood.WATCHING)
        ui.departure >= FAR && ui.departure % FAR == 0 -> react(CoachR.array.hoot_lab_deep, Mood.THINKING, Mood.WATCHING)
        else -> Deed.of(ui.tree.start, ui.path).firstOrNull { !it.isTelling }?.own ?: react(CoachR.array.hoot_your_move, Mood.SPEAKING, Mood.THINKING)
    }
}

private val Quality.verdict: Reaction
    get() = when (this) {
        Quality.BEST -> react(CoachR.array.hoot_lab_holds, Mood.PLEASED, Mood.PROUD)
        Quality.GOOD -> react(CoachR.array.hoot_lab_holds, Mood.PLEASED, Mood.WATCHING)
        Quality.INACCURACY -> react(CoachR.array.hoot_lab_close, Mood.CURIOUS, Mood.WATCHING)
        Quality.MISTAKE, Quality.BLUNDER -> react(CoachR.array.hoot_lab_fails, Mood.SKEPTICAL, Mood.CURIOUS)
    }

/** So many moves of both sides are hard to see in one's head. */
private const val FAR = 10
