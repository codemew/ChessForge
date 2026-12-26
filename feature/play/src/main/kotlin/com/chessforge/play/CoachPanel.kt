package com.chessforge.play

import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.board.BoardMarks
import com.chessforge.board.LocalMoveNotation
import com.chessforge.board.write
import com.chessforge.chess.Side
import com.chessforge.coach.Remark
import com.chessforge.coach.glyph
import com.chessforge.coach.label
import com.chessforge.coach.rememberCoachWriter
import com.chessforge.game.GameMode

/** What the coach says about the position on the board, or null when it says nothing about it. */
@Composable
private fun currentRemark(ui: GameUiState): Remark? {
    val writer = rememberCoachWriter()
    val review = ui.review
    val judged = review?.takeIf { !it.overview }?.found?.of(ui.shownPly)
    return remember(writer, ui.coach, judged) {
        val coach = ui.coach
        when {
            judged != null -> writer.review(judged)
            coach is CoachState.Hint -> writer.hint(coach.advice, coach.step)
            coach is CoachState.Warning -> writer.warning(coach.review, coach.step)
            else -> null
        }
    }
}

/** What to point at on the board. Nothing while an earlier position or another line is shown. */
@Composable
internal fun currentMarks(ui: GameUiState): BoardMarks {
    val remark = currentRemark(ui)
    val fits = if (ui.review != null) ui.review.variation == null else !ui.isLookingBack
    return remark?.marks?.takeIf { fits } ?: BoardMarks.None
}

@Composable
private fun cardContent(ui: GameUiState, actions: GameActions): CardContent {
    val remark = currentRemark(ui)
    val review = ui.review
    if (review != null) return reviewContent(ui, review, remark, actions)
    return when (val coach = ui.coach) {
        is CoachState.Hint -> CardContent(
            checkNotNull(remark).title,
            remark.paragraphs,
            when (coach.step) {
                1 -> listOf(stringResource(R.string.play_coach_where) to actions::askCoach)
                2 -> listOf(stringResource(R.string.play_coach_move) to actions::askCoach)
                else -> emptyList()
            },
            actions::dismissCoach,
        )
        is CoachState.Warning -> CardContent(
            checkNotNull(remark).title,
            remark.paragraphs + listOfNotNull(reminder(ui, coach)),
            listOfNotNull(
                stringResource(R.string.play_undo) to actions::undo,
                when (coach.step) {
                    1 -> stringResource(R.string.play_coach_why) to actions::askCoach
                    2 -> stringResource(R.string.play_coach_better) to actions::askCoach
                    else -> null
                },
                stringResource(R.string.play_coach_play_on) to actions::dismissCoach,
            ),
            onClose = null,
        )
        CoachState.Failed -> CardContent(
            stringResource(R.string.play_coach_failed),
            listOf(stringResource(R.string.play_coach_failed_detail)),
            listOf(stringResource(R.string.play_try_again) to actions::askCoach),
            actions::dismissCoach,
        )
        CoachState.Thinking, CoachState.Silent ->
            CardContent(stringResource(R.string.play_coach_thinking), emptyList(), emptyList(), actions::dismissCoach, 0 to 0)
    }
}

/** Said once the player knows what went wrong; before that it would give away where to look. */
@Composable
private fun reminder(ui: GameUiState, warning: CoachState.Warning): String? {
    val games = ui.knownMistakes[warning.review.cause]?.takeIf { warning.step == 2 } ?: return null
    return pluralStringResource(R.plurals.play_coach_again, games, games)
}

@Composable
private fun reviewContent(ui: GameUiState, review: ReviewUi, remark: Remark?, actions: GameActions): CardContent {
    val variation = review.variation
    val total = ui.game.plies.size
    val progress = (review.found.moves.size to total).takeIf { review.isWorking }
    val overview = stringResource(R.string.play_review_overview) to actions::showOverview
    val again = stringResource(R.string.play_try_again) to actions::review
    return when {
        variation != null -> CardContent(
            stringResource(R.string.play_review_variation),
            listOf(stringResource(R.string.play_review_variation_detail)) + remark?.paragraphs.orEmpty(),
            listOf(stringResource(R.string.play_return_live) to { actions.showVariation(false) }),
            actions::dismissCoach,
        )
        review.overview -> {
            val side = (ui.mode as GameMode.VersusComputer).humanSide
            CardContent(
                stringResource(if (progress != null) R.string.play_review_working else R.string.play_review_title),
                overviewText(review, side),
                listOfNotNull(again.takeIf { review.failed }, stringResource(R.string.play_play_again) to actions::playAgain),
                actions::dismissCoach,
                progress,
                review.found.turningPoints(side).take(MAX_TURNING_POINTS).sortedBy { it.ply }.map { turningPoint(it, ui, actions) },
            )
        }
        remark != null -> {
            val judged = checkNotNull(review.found.of(ui.shownPly))
            val hasBetter = judged.cause != null && judged.better.moves.size > 1
            CardContent(
                remark.title,
                remark.paragraphs,
                listOfNotNull((stringResource(R.string.play_review_play) to { actions.showVariation(true) }).takeIf { hasBetter }, overview),
                actions::dismissCoach,
                progress,
            )
        }
        else -> CardContent(
            stringResource(if (ui.shownPly == 0) R.string.play_review_start else R.string.play_review_not_yet),
            emptyList(),
            listOfNotNull(again.takeIf { review.failed }, overview),
            actions::dismissCoach,
            progress,
        )
    }
}

/** Three are remembered, ten are not. */
private const val MAX_TURNING_POINTS = 3

@Composable
private fun overviewText(review: ReviewUi, side: Side): List<String> {
    if (review.failed) return listOf(stringResource(R.string.play_review_failed))
    val found: GameReview = review.found
    if (!found.isComplete) return listOf(stringResource(R.string.play_review_working_detail))
    val counts = Quality.entries.associateWith { found.count(side, it) }
    val sound = counts.getValue(Quality.BEST) + counts.getValue(Quality.GOOD)
    val all = counts.values.sum()
    return listOfNotNull(
        pluralStringResource(R.plurals.play_review_sound, all, sound, all),
        stringResource(
            if (found.turningPoints(side).isEmpty()) R.string.play_review_clean else R.string.play_review_turning_points,
        ),
    )
}

@Composable
private fun turningPoint(point: MoveReview, ui: GameUiState, actions: GameActions): CardRow {
    val number = moveNumber(point.ply, ui.game.start.sideToMove, ui.game.start.fullmoveNumber)
    val san = LocalMoveNotation.current.write(ui.game.plies[point.ply - 1].san)
    return CardRow("$number $san${point.quality.glyph}", stringResource(checkNotNull(point.cause).label)) { actions.view(point.ply) }
}

/** The coach takes the place of [otherwise] while it speaks, or shares it, see [CardSpace]. */
@Composable
internal fun CoachOr(
    ui: GameUiState,
    actions: GameActions,
    modifier: Modifier = Modifier,
    both: Boolean = true,
    otherwise: @Composable (Modifier) -> Unit,
) {
    if (ui.coachSpeaks) CardSpace(cardContent(ui, actions), modifier, otherwise.takeIf { both }) else otherwise(modifier)
}

/** For windows that scroll, where the card can be as tall as it needs to be. */
@Composable
internal fun CoachInline(ui: GameUiState, actions: GameActions, modifier: Modifier = Modifier) {
    if (ui.coachSpeaks) CoachCard(cardContent(ui, actions), modifier.heightIn(max = 420.dp))
}
