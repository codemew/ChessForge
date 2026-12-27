package com.chessforge.train

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.chessforge.board.BoardMarks
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.board.Chessboard
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Move
import com.chessforge.coach.Puns
import com.chessforge.design.Art
import com.chessforge.design.Meaning
import com.chessforge.design.Mood
import com.chessforge.design.ScreenHeader
import com.chessforge.design.Stars
import com.chessforge.knowledge.Endgame
import com.chessforge.player.Outcome
import com.chessforge.sound.Sound
import com.chessforge.study.CardContent
import com.chessforge.study.GameButton
import com.chessforge.study.GameMetrics
import com.chessforge.study.Hinge
import com.chessforge.study.StudyPage
import com.chessforge.study.ViewSwitch
import com.chessforge.coach.R as CoachR

interface EndgameActions {
    fun play(move: Move)
    fun help()
    fun tryAgain()
    fun startOver()

    /** The next endgame, or back to the list after the last one. */
    fun next()
    fun changeView()
    fun leave()
}

/** An endgame to be played out, laid out like a game. */
@Composable
fun EndgameScreen(ui: EndgameUi, actions: EndgameActions, modifier: Modifier = Modifier, hinge: Hinge? = null) {
    val help = (ui.stage as? EndgameStage.Thinking)?.help ?: 0
    val best = ui.best
    val marks = when {
        best == null -> BoardMarks.None
        help == 2 -> BoardMarks(mapOf(best.from to Mark.FOCUS))
        help == 3 -> BoardMarks(arrows = mapOf(best to Mark.GOOD))
        else -> BoardMarks.None
    }
    StudyPage(
        ui.endgame.id,
        {
            ScreenHeader(
                stringResource(if (ui.endgame.goal == Endgame.Goal.DRAW) R.string.train_endgame_draw else R.string.train_endgame_win),
                ui.endgame.name,
                Modifier.height(GameMetrics.Header),
                onBack = actions::leave,
                backLabel = stringResource(R.string.train_leave),
                titleModifier = Modifier.testTag("status"),
            ) { ViewSwitch(actions::changeView) }
        },
        cardContent(ui),
        buttons(ui, actions),
        modifier,
        hinge,
    ) { place ->
        Box(place) {
            Chessboard(
                position = ui.game.position,
                orientation = ui.endgame.side,
                modifier = Modifier.matchParentSize(),
                style = LocalBoardStyle.current,
                lastMove = ui.game.plies.lastOrNull()?.move,
                marks = marks,
                interactive = ui.isPlayable,
                showsLosses = true,
                onMove = actions::play,
            )
            if (ui.stage is EndgameStage.Reached) Stars(Modifier.matchParentSize())
        }
    }
}

@Composable
private fun buttons(ui: EndgameUi, actions: EndgameActions): List<GameButton> {
    val over = GameButton(stringResource(R.string.train_start_over), Art.BACK, isEnabled = ui.game.plies.isNotEmpty(), onClick = actions::startOver)
    return when (val stage = ui.stage) {
        is EndgameStage.Slipped, EndgameStage.Failed -> listOf(over, GameButton(stringResource(R.string.train_try_again), Art.BACK, isMain = true, onClick = actions::tryAgain))
        is EndgameStage.Reached -> listOf(over, GameButton(stringResource(R.string.train_next), Art.CROWN, isMain = true, onClick = actions::next))
        else -> {
            val label = when ((stage as? EndgameStage.Thinking)?.help) {
                1 -> R.string.train_which_piece
                2, 3 -> R.string.train_which_move
                else -> R.string.train_hint
            }
            listOf(over, GameButton(stringResource(label), Art.BULB, isEnabled = stage is EndgameStage.Thinking && stage.help < 3, onClick = actions::help))
        }
    }
}

@Composable
internal fun goalText(goal: Endgame.Goal): String = stringResource(
    when (goal) {
        Endgame.Goal.MATE -> R.string.train_goal_mate
        Endgame.Goal.QUEEN -> R.string.train_goal_queen
        Endgame.Goal.DRAW -> R.string.train_goal_draw
    },
)

@Composable
private fun cardContent(ui: EndgameUi): CardContent {
    val goal = goalText(ui.endgame.goal)
    return when (val stage = ui.stage) {
        is EndgameStage.Thinking -> CardContent(
            if (ui.moves == 0) stringResource(R.string.train_your_turn) else pluralStringResource(R.plurals.train_moves, ui.moves, ui.moves),
            goal,
            next = if (stage.help > 0) ui.endgame.how else null,
            sound = Sound.HINT.takeIf { stage.help > 0 },
            acts = if (stage.help > 0) listOf(Mood.POINTING) else listOf(Mood.CURIOUS, Mood.WATCHING),
            beat = ui.moves,
        )
        EndgameStage.Answering -> CardContent(stringResource(R.string.train_answering), goal, progress = 0 to 0, acts = listOf(Mood.THINKING))
        is EndgameStage.Slipped -> CardContent(
            stringResource(R.string.train_slipped),
            stringResource(
                when (stage.reason) {
                    EndgameStage.Reason.THROWN_AWAY -> if (ui.endgame.goal == Endgame.Goal.DRAW) R.string.train_slip_draw else R.string.train_slip_win
                    EndgameStage.Reason.STALEMATE -> R.string.train_slip_stalemate
                    EndgameStage.Reason.NO_PROGRESS -> R.string.train_slip_progress
                },
            ),
            listOf(ui.endgame.how),
            Meaning.MISTAKE,
            acts = listOf(Mood.SHOCKED, Mood.COMFORTING),
        )
        is EndgameStage.Reached -> CardContent(
            stringResource(if (stage.outcome == Outcome.ALONE) R.string.train_reached else R.string.train_reached_helped),
            stringResource(if (ui.endgame.goal == Endgame.Goal.DRAW) R.string.train_reached_draw else R.string.train_reached_win),
            listOf(ui.endgame.how),
            Meaning.LEARNED,
            acts = listOf(Mood.CELEBRATING, Mood.PROUD),
            pun = Puns(LocalResources.current).pick(CoachR.array.coach_pun_learned, ui.endgame.id.hashCode()),
        )
        EndgameStage.Failed -> CardContent(stringResource(R.string.train_failed), stringResource(R.string.train_failed_detail), meaning = Meaning.MISTAKE, art = Art.WARNING)
    }
}
