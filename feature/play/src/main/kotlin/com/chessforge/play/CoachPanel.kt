package com.chessforge.play

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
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
import com.chessforge.design.Meaning
import com.chessforge.game.Coaching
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

/** The teacher's card, or null while the teacher has nothing to say. */
@Composable
internal fun coachContent(ui: GameUiState, actions: GameActions): CardContent? {
    val remark = currentRemark(ui)
    val review = ui.review
    if (review != null) return reviewContent(ui, review, remark, actions)
    return when (val coach = ui.coach) {
        is CoachState.Hint -> CardContent(
            checkNotNull(remark),
            actions = when (coach.step) {
                1 -> listOf(stringResource(R.string.play_coach_where) to actions::askCoach)
                2 -> listOf(stringResource(R.string.play_coach_move) to actions::askCoach)
                else -> emptyList()
            },
            onClose = actions::dismissCoach,
        )
        is CoachState.Warning -> CardContent(
            checkNotNull(remark),
            listOfNotNull(reminder(ui, coach)),
            when (coach.step) {
                1 -> listOf(stringResource(R.string.play_coach_why) to actions::askCoach)
                2 -> listOf(stringResource(R.string.play_coach_better) to actions::askCoach)
                else -> emptyList()
            },
        )
        CoachState.Failed -> CardContent(
            stringResource(R.string.play_coach_failed),
            stringResource(R.string.play_coach_failed_detail),
            actions = listOf(stringResource(R.string.play_try_again) to actions::askCoach),
            onClose = actions::dismissCoach,
        )
        CoachState.Thinking -> CardContent(stringResource(R.string.play_coach_thinking), onClose = actions::dismissCoach, progress = 0 to 0)
        CoachState.Silent -> greeting(ui)
    }
}

/** What to expect of the teacher, said once at the start. */
@Composable
private fun greeting(ui: GameUiState): CardContent? {
    val mode = ui.mode as? GameMode.VersusComputer ?: return null
    if (ui.game.plies.size > 1 || ui.game.isOver) return null
    val text = when (mode.coaching) {
        Coaching.OFF -> return null
        Coaching.HINTS -> R.string.play_greeting_hints
        Coaching.MISTAKES -> R.string.play_greeting_mistakes
        Coaching.EVERYTHING -> R.string.play_greeting_everything
    }
    return CardContent(stringResource(R.string.play_teacher), stringResource(text))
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
    val again = stringResource(R.string.play_try_again) to actions::review
    return when {
        variation != null -> CardContent(
            stringResource(R.string.play_review_variation),
            stringResource(R.string.play_review_variation_detail),
            remark?.paragraphs.orEmpty(),
            Meaning.GOOD,
            onClose = actions::dismissCoach,
        )
        review.overview -> {
            val side = (ui.mode as GameMode.VersusComputer).humanSide
            CardContent(
                stringResource(if (progress != null) R.string.play_review_working else R.string.play_review_title),
                overviewText(review, side),
                actions = listOfNotNull(again.takeIf { review.failed }),
                onClose = actions::dismissCoach,
                progress = progress,
                rows = review.found.turningPoints(side).take(MAX_TURNING_POINTS).sortedBy { it.ply }.map { turningPoint(it, ui, actions) },
            )
        }
        remark != null -> {
            val judged = checkNotNull(review.found.of(ui.shownPly))
            val hasBetter = judged.cause != null && judged.better.moves.size > 1
            CardContent(
                remark,
                actions = listOfNotNull((stringResource(R.string.play_review_play) to { actions.showVariation(true) }).takeIf { hasBetter }),
                onClose = actions::dismissCoach,
                progress = progress,
            )
        }
        else -> CardContent(
            stringResource(if (ui.shownPly == 0) R.string.play_review_start else R.string.play_review_not_yet),
            actions = listOfNotNull(again.takeIf { review.failed }),
            onClose = actions::dismissCoach,
            progress = progress,
        )
    }
}

/** Three are remembered, ten are not. */
private const val MAX_TURNING_POINTS = 3

@Composable
private fun overviewText(review: ReviewUi, side: Side): String {
    if (review.failed) return stringResource(R.string.play_review_failed)
    val found: GameReview = review.found
    if (!found.isComplete) return stringResource(R.string.play_review_working_detail)
    val counts = Quality.entries.associateWith { found.count(side, it) }
    val sound = counts.getValue(Quality.BEST) + counts.getValue(Quality.GOOD)
    val all = counts.values.sum()
    return pluralStringResource(R.plurals.play_review_sound, all, sound, all) + " " +
        stringResource(if (found.turningPoints(side).isEmpty()) R.string.play_review_clean else R.string.play_review_turning_points)
}

@Composable
private fun turningPoint(point: MoveReview, ui: GameUiState, actions: GameActions): CardRow {
    val number = moveNumber(point.ply, ui.game.start.sideToMove, ui.game.start.fullmoveNumber)
    val san = LocalMoveNotation.current.write(ui.game.plies[point.ply - 1].san)
    return CardRow("$number $san${point.quality.glyph}", stringResource(checkNotNull(point.cause).label)) { actions.view(point.ply) }
}
