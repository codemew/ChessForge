package com.chessforge.progress

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardDiagram
import com.chessforge.board.BoardMarks
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.board.LocalBoardStyle
import com.chessforge.coach.label
import com.chessforge.coach.remedy
import com.chessforge.coach.rememberCoachWriter
import com.chessforge.data.Example
import com.chessforge.design.ForgeBackground
import com.chessforge.design.ForgeCard
import com.chessforge.design.Quiet
import com.chessforge.design.TileButton
import com.chessforge.play.gameTitle
import com.chessforge.design.R as DesignR

/** The moves a statement is based on. Each opens its game at that place. */
@Composable
fun EvidenceScreen(claim: Claim, examples: List<Example>?, onOpen: (String, Int) -> Unit, onLeave: () -> Unit, modifier: Modifier = Modifier) {
    val (title, detail) = when (claim) {
        is Claim.Mistake -> claim.cause.label to claim.cause.remedy
        is Claim.Counted -> claim.measure.text.let { (if (claim.happened) it.more else it.less) to it.detail }
    }
    ForgeBackground(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                TileButton(DesignR.drawable.ic_chevron_left, stringResource(R.string.progress_back), onLeave)
            }
            LazyVerticalGrid(
                GridCells.Adaptive(minSize = 340.dp),
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(Modifier.padding(bottom = 8.dp), Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
                        Text(stringResource(detail), style = MaterialTheme.typography.bodyLarge)
                        if (examples != null) {
                            Quiet(stringResource(if (examples.isEmpty()) R.string.progress_evidence_none else R.string.progress_evidence))
                        }
                    }
                }
                items(examples.orEmpty(), key = { "${it.record.id} ${it.review.ply}" }) { ExampleCard(it, onOpen) }
            }
        }
    }
}

@Composable
internal fun ExampleCard(example: Example, onOpen: (String, Int) -> Unit, more: @Composable ColumnScope.() -> Unit = {}) {
    val review = example.review
    val record = example.record
    val writer = rememberCoachWriter()
    val remark = remember(writer, review) { writer.review(review) }
    val played = DateUtils.formatDateTime(LocalContext.current, record.startedAtMillis, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH)
    ForgeCard(Modifier.fillMaxWidth(), { onOpen(record.id, review.ply) }, meaning = remark.meaning) {
        Row(Modifier.padding(12.dp), Arrangement.spacedBy(14.dp)) {
            BoardDiagram(
                review.position,
                review.position.sideToMove,
                null,
                Modifier.size(132.dp),
                LocalBoardStyle.current.forGame(record.id).copy(showCoordinates = false),
                BoardMarks(arrows = mapOf(review.move to if (review.cause == null) Mark.GOOD else Mark.DANGER)),
            )
            Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                Text(remark.title, style = MaterialTheme.typography.titleSmall)
                Text(remark.short, style = MaterialTheme.typography.bodyMedium)
                val stopped = record.game.plies.getOrNull(review.ply - 1)?.move != review.move
                Quiet(
                    stringResource(if (stopped) R.string.progress_example_stopped else R.string.progress_example, gameTitle(record.mode), review.position.fullmoveNumber, played),
                    style = MaterialTheme.typography.bodySmall,
                )
                more()
            }
        }
    }
}
