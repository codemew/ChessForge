package com.chessforge.play

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.chessforge.design.ForgeIconButton
import com.chessforge.game.GameMode
import com.chessforge.design.R as DesignR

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

/** Everything the card shows, whatever the coach is doing. */
private class CoachCardContent(
    val title: String,
    val paragraphs: List<String>,
    /** The first one is the one most often wanted. */
    val actions: List<Pair<String, () -> Unit>>,
    val onClose: (() -> Unit)?,
    /** Moves judged so far and in all, while a review is being worked out. */
    val progress: Pair<Int, Int>? = null,
    val turningPoints: List<MoveReview> = emptyList(),
)

@Composable
private fun cardContent(ui: GameUiState, actions: GameActions): CoachCardContent {
    val remark = currentRemark(ui)
    val review = ui.review
    if (review != null) return reviewContent(ui, review, remark, actions)
    return when (val coach = ui.coach) {
        is CoachState.Hint -> CoachCardContent(
            checkNotNull(remark).title,
            remark.paragraphs,
            when (coach.step) {
                1 -> listOf(stringResource(R.string.play_coach_where) to actions::askCoach)
                2 -> listOf(stringResource(R.string.play_coach_move) to actions::askCoach)
                else -> emptyList()
            },
            actions::dismissCoach,
        )
        is CoachState.Warning -> CoachCardContent(
            checkNotNull(remark).title,
            remark.paragraphs,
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
        CoachState.Failed -> CoachCardContent(
            stringResource(R.string.play_coach_failed),
            listOf(stringResource(R.string.play_coach_failed_detail)),
            listOf(stringResource(R.string.play_try_again) to actions::askCoach),
            actions::dismissCoach,
        )
        CoachState.Thinking, CoachState.Silent ->
            CoachCardContent(stringResource(R.string.play_coach_thinking), emptyList(), emptyList(), actions::dismissCoach, 0 to 0)
    }
}

@Composable
private fun reviewContent(ui: GameUiState, review: ReviewUi, remark: Remark?, actions: GameActions): CoachCardContent {
    val variation = review.variation
    val total = ui.game.plies.size
    val progress = (review.found.moves.size to total).takeIf { review.isWorking }
    val overview = stringResource(R.string.play_review_overview) to actions::showOverview
    val again = stringResource(R.string.play_try_again) to actions::review
    return when {
        variation != null -> CoachCardContent(
            stringResource(R.string.play_review_variation),
            listOf(stringResource(R.string.play_review_variation_detail)) + remark?.paragraphs.orEmpty(),
            listOf(stringResource(R.string.play_return_live) to { actions.showVariation(false) }),
            actions::dismissCoach,
        )
        review.overview -> {
            val side = (ui.mode as GameMode.VersusComputer).humanSide
            CoachCardContent(
                stringResource(if (progress != null) R.string.play_review_working else R.string.play_review_title),
                overviewText(review, side),
                listOfNotNull(again.takeIf { review.failed }, stringResource(R.string.play_play_again) to actions::playAgain),
                actions::dismissCoach,
                progress,
                review.found.turningPoints(side).take(MAX_TURNING_POINTS).sortedBy { it.ply },
            )
        }
        remark != null -> {
            val judged = checkNotNull(review.found.of(ui.shownPly))
            val hasBetter = judged.cause != null && judged.better.moves.size > 1
            CoachCardContent(
                remark.title,
                remark.paragraphs,
                listOfNotNull((stringResource(R.string.play_review_play) to { actions.showVariation(true) }).takeIf { hasBetter }, overview),
                actions::dismissCoach,
                progress,
            )
        }
        else -> CoachCardContent(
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CoachCard(content: CoachCardContent, ui: GameUiState, actions: GameActions, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth().testTag("coach"), shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    content.title,
                    Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 4.dp)
                        .semantics { heading(); liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.titleMedium,
                )
                content.onClose?.let { ForgeIconButton(DesignR.drawable.ic_close, stringResource(R.string.play_coach_close), it) }
            }
            content.progress?.let { (done, total) ->
                val bar = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                if (total == 0) LinearProgressIndicator(bar) else LinearProgressIndicator({ done.toFloat() / total }, bar)
            }
            LazyColumn(Modifier.weight(1f, fill = false).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(content.paragraphs) { Text(it, style = MaterialTheme.typography.bodyMedium) }
                turningPoints(content.turningPoints, ui, actions)
            }
            if (content.actions.isEmpty()) Spacer(Modifier.height(16.dp))
            FlowRow(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                content.actions.forEachIndexed { index, (label, onClick) ->
                    TextButton(onClick, Modifier.defaultMinSize(minHeight = 48.dp)) {
                        Text(label, fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }
    }
}

private fun LazyListScope.turningPoints(points: List<MoveReview>, ui: GameUiState, actions: GameActions) = items(points) { point ->
    val number = moveNumber(point.ply, ui.game.start.sideToMove, ui.game.start.fullmoveNumber)
    val san = LocalMoveNotation.current.write(ui.game.plies[point.ply - 1].san)
    Row(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable { actions.view(point.ply) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$number $san${point.quality.glyph}", style = MaterialTheme.typography.titleSmall)
        Text(
            stringResource(checkNotNull(point.cause).label),
            Modifier.weight(1f).padding(start = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Room for a title, two rows of buttons and a few lines of text at the current text size. */
@Composable
private fun leastCardHeight(): Dp = 110.dp + with(LocalDensity.current) { 90.sp.toDp() }

/**
 * The coach takes the place of [otherwise] while it speaks. With room to spare both are shown, and with too
 * little for the card it is announced on one line and opens over the lower part of the window.
 */
@Composable
internal fun CoachOr(
    ui: GameUiState,
    actions: GameActions,
    modifier: Modifier = Modifier,
    both: Boolean = true,
    otherwise: @Composable (Modifier) -> Unit,
) {
    if (!ui.coachSpeaks) return otherwise(modifier)
    val content = cardContent(ui, actions)
    val least = leastCardHeight()
    BoxWithConstraints(modifier) {
        when {
            both && maxHeight >= least + GameMetrics.MinScoreSheet + GameMetrics.Gutter ->
                Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(GameMetrics.Gutter)) {
                    otherwise(Modifier.fillMaxWidth().weight(1f))
                    CoachCard(content, ui, actions, Modifier.heightIn(max = maxOf(least, this@BoxWithConstraints.maxHeight * 0.6f)))
                }
            maxHeight >= least -> CoachCard(content, ui, actions, Modifier.heightIn(max = maxHeight))
            else -> CoachLine(content, ui, actions)
        }
    }
}

/** For windows that scroll, where the card can be as tall as it needs to be. */
@Composable
internal fun CoachInline(ui: GameUiState, actions: GameActions, modifier: Modifier = Modifier) {
    if (ui.coachSpeaks) CoachCard(cardContent(ui, actions), ui, actions, modifier.heightIn(max = 420.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CoachLine(content: CoachCardContent, ui: GameUiState, actions: GameActions) {
    var open by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth().testTag("coach"), shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh) {
        Row(Modifier.padding(start = 14.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(content.title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            TextButton({ open = true }, Modifier.defaultMinSize(minHeight = 48.dp)) { Text(stringResource(R.string.play_coach_open)) }
        }
    }
    if (open) {
        // Closing the sheet keeps the hint, so that its marks can be seen on the whole board.
        ModalBottomSheet({ open = false }) {
            CoachCard(content, ui, actions, Modifier.navigationBarsPadding().padding(horizontal = 12.dp))
        }
    }
}
