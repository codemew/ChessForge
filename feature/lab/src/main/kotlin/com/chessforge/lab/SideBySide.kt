package com.chessforge.lab

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chessforge.analysis.Line
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.board.BoardDiagram
import com.chessforge.board.BoardMarks
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.LocalMoveNotation
import com.chessforge.board.line
import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.coach.rememberCoachWriter
import com.chessforge.design.ForgeIconButton
import com.chessforge.design.Overline
import com.chessforge.design.Pill
import com.chessforge.design.Quiet
import com.chessforge.design.forge
import com.chessforge.design.R as DesignR

/**
 * What if? A move that was tried beside the one Stockfish prefers, each on a board of its own. Both go on in step, as
 * Stockfish expects them to.
 *
 * @param ideas moves tried in one position, of which one is shown at a time.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SideBySide(ideas: List<MoveReview>, ui: LabUi, actions: LabActions) {
    val writer = rememberCoachWriter()
    val notation = LocalMoveNotation.current
    var chosen by rememberSaveable(ui.path.size) { mutableStateOf<String?>(null) }
    // Without a choice, one that has something to compare.
    val review = ideas.firstOrNull { it.move.uci == chosen } ?: ideas.firstOrNull { it.move != it.better.moves.first() } ?: ideas.first()
    val side = review.position.sideToMove
    val before = ui.path.take(review.ply - 1)

    if (ideas.size > 1) FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        for (idea in ideas) {
            val move = notation.line(idea.position, listOf(idea.move)) + "  " + writer.evaluation(idea.playedScore, side).second
            Pill(move, idea === review, { chosen = idea.move.uci })
        }
    }
    val remark = remember(writer, review) { writer.review(review) }
    Text(remark.title, Modifier.semantics { heading() }.testTag("verdict"), style = MaterialTheme.typography.titleMedium)
    // Two boards with the same move would only make one wonder where the difference is.
    if (review.better.moves.first() == review.move) Quiet(stringResource(R.string.lab_agree)) else TwoBoards(review, before, ui, actions)
    if (remark.short.isNotEmpty()) Text(remark.short, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun TwoBoards(review: MoveReview, before: List<Move>, ui: LabUi, actions: LabActions) {
    val writer = rememberCoachWriter()
    val side = review.position.sideToMove
    val most = minOf(PLIES, maxOf(review.played.moves.size, review.better.moves.size))
    var step by rememberSaveable(review.ply, review.move.uci) { mutableIntStateOf(1) }
    val shown = step.coerceAtMost(most)
    Row(Modifier.widthIn(max = 560.dp).fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        val isFromGame = before + review.move == ui.game.take(review.ply)
        Future(
            stringResource(if (isFromGame) R.string.lab_side_game else R.string.lab_side_own), MaterialTheme.colorScheme.primary,
            review.played, shown, writer.evaluation(review.playedScore, side).second, if (review.quality >= Quality.MISTAKE) Mark.DANGER else Mark.FOCUS, ui.orientation,
            Modifier.weight(1f).testTag("own"),
        ) { actions.goTo(before + review.move) }
        Future(
            stringResource(R.string.lab_engine), MaterialTheme.forge.good.strong,
            review.better, shown, writer.evaluation(review.betterScore, side).second, Mark.GOOD, ui.orientation,
            Modifier.weight(1f).testTag("better"),
        ) { actions.showBetter(review) }
    }
    Row(Modifier.widthIn(max = 560.dp).fillMaxWidth(), Arrangement.Center, Alignment.CenterVertically) {
        ForgeIconButton(DesignR.drawable.ic_chevron_left, stringResource(R.string.lab_step_back), { step = shown - 1 }, enabled = shown > 1)
        Quiet(pluralStringResource(R.plurals.lab_step, shown, shown), Modifier.widthIn(min = 110.dp), textAlign = TextAlign.Center)
        ForgeIconButton(DesignR.drawable.ic_chevron_right, stringResource(R.string.lab_step_on), { step = shown + 1 }, enabled = shown < most)
    }
}

/** One of the two: who wants it, what it is worth, the board after [step] moves of [line], and those moves. A touch puts it on the large board. */
@Composable
private fun Future(whose: String, color: Color, line: Line, step: Int, worth: String, mark: Mark, orientation: Side, modifier: Modifier, onClick: () -> Unit) {
    val notation = LocalMoveNotation.current
    val at = step.coerceAtMost(line.moves.size)
    val moves = remember(line, notation, at) { notation.line(line.start, line.moves.take(at)) }
    Column(
        modifier.clip(RoundedCornerShape(6.dp)).clickable(onClickLabel = stringResource(R.string.lab_put_on_board), role = Role.Button, onClick = onClick),
        Arrangement.spacedBy(4.dp),
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
            Overline(whose, Modifier.weight(1f), color)
            Text(worth, color = color, style = MaterialTheme.typography.titleMedium)
        }
        BoardDiagram(
            line.positions[at], orientation, stringResource(R.string.lab_board_after, whose, moves), Modifier.fillMaxWidth().aspectRatio(1f),
            LocalBoardStyle.current.copy(isTilted = false, showCoordinates = false), BoardMarks(arrows = mapOf(line.moves[at - 1] to if (at % 2 == 1) mark else Mark.FOCUS)),
        )
        Quiet(moves, style = MaterialTheme.typography.bodySmall)
    }
}
