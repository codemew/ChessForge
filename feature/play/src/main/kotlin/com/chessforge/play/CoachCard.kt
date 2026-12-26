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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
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
import com.chessforge.coach.label
import com.chessforge.design.ForgeIconButton
import com.chessforge.design.R as DesignR

/** What a card says, whoever is speaking. */
internal class CardContent(
    val title: String,
    val paragraphs: List<String>,
    /** The first one is the one most often wanted. */
    val actions: List<Pair<String, () -> Unit>>,
    val onClose: (() -> Unit)? = null,
    /** Steps done so far and in all, while something is being worked out; 0 in all when nobody knows. */
    val progress: Pair<Int, Int>? = null,
    val rows: List<CardRow> = emptyList(),
)

internal class CardRow(val title: String, val detail: String, val onClick: () -> Unit)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CoachCard(content: CardContent, modifier: Modifier = Modifier) {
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
                items(content.rows) { CardLine(it) }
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

@Composable
private fun CardLine(row: CardRow) = Row(
    Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 48.dp)
        .clickable(onClick = row.onClick),
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(row.title, style = MaterialTheme.typography.titleSmall)
    Text(
        row.detail,
        Modifier.weight(1f).padding(start = 12.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Room for a title, two rows of buttons and a few lines of text at the current text size. */
@Composable
private fun leastCardHeight(): Dp = 110.dp + with(LocalDensity.current) { 90.sp.toDp() }

/**
 * Fits a card into the space there is. With room to spare [beside] stays above it, and with too little for the
 * card it is announced on one line and opens over the lower part of the window.
 */
@Composable
internal fun CardSpace(content: CardContent, modifier: Modifier = Modifier, beside: (@Composable (Modifier) -> Unit)? = null) {
    val least = leastCardHeight()
    BoxWithConstraints(modifier) {
        when {
            beside != null && maxHeight >= least + GameMetrics.MinScoreSheet + GameMetrics.Gutter ->
                Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(GameMetrics.Gutter)) {
                    beside(Modifier.fillMaxWidth().weight(1f))
                    CoachCard(content, Modifier.heightIn(max = maxOf(least, this@BoxWithConstraints.maxHeight * 0.6f)))
                }
            maxHeight >= least -> CoachCard(content, Modifier.heightIn(max = maxHeight))
            else -> AnnouncedCard(content)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnnouncedCard(content: CardContent) {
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
            CoachCard(content, Modifier.navigationBarsPadding().padding(horizontal = 12.dp))
        }
    }
}
