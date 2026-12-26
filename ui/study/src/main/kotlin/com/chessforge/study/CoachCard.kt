package com.chessforge.study

import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chessforge.coach.Remark
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeCard
import com.chessforge.design.ForgeIconButton
import com.chessforge.design.Meaning
import com.chessforge.design.PillButton
import com.chessforge.design.ProgressLine
import com.chessforge.design.Quiet
import com.chessforge.design.forge
import com.chessforge.study.CardContent
import com.chessforge.study.CardRow
import com.chessforge.study.CardSpace
import com.chessforge.study.CoachCard
import com.chessforge.study.leastCardHeight
import com.chessforge.design.R as DesignR

/** What a card says, whoever is speaking. */
class CardContent(
    val title: String,
    /** One or two plain sentences. */
    val text: String = "",
    /** The rest, for whoever wants to know. */
    val more: List<String> = emptyList(),
    val meaning: Meaning = Meaning.PLAIN,
    val art: Art = Art.OWL,
    /** Answers that would give too much away at once. The main buttons are at the bottom of the screen instead. */
    val actions: List<Pair<String, () -> Unit>> = emptyList(),
    val onClose: (() -> Unit)? = null,
    /** Steps done so far and in all, while something is being worked out; 0 in all when nobody knows. */
    val progress: Pair<Int, Int>? = null,
    val rows: List<CardRow> = emptyList(),
    /** Answers to choose from. */
    val choices: List<CardChoice> = emptyList(),
    /** What to think about before the next move, after [text] about the last one. */
    val next: String? = null,
    val pun: String? = null,
    /** What tests know the card by. */
    val tag: String = "coach",
) {
    constructor(remark: Remark, extra: List<String> = emptyList(), actions: List<Pair<String, () -> Unit>> = emptyList(), onClose: (() -> Unit)? = null, progress: Pair<Int, Int>? = null) :
        this(remark.title, remark.short, remark.more + extra, remark.meaning, actions = actions, onClose = onClose, progress = progress, next = remark.next, pun = remark.pun)
}

/** How many things there are to press at the bottom of the card. */
private val CardContent.buttons: Int get() = actions.size + if (more.isEmpty()) 0 else 1

class CardRow(val title: String, val detail: String, val onClick: () -> Unit)

/** An answer. [verdict] is null as long as nobody knows whether it is right; without [onClick] it can no longer be chosen. */
class CardChoice(val words: String, val verdict: Boolean? = null, val onClick: (() -> Unit)? = null)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoachCard(content: CardContent, modifier: Modifier = Modifier) {
    var open by rememberSaveable(content.title, content.text) { mutableStateOf(false) }
    ForgeCard(modifier.fillMaxWidth().testTag(content.tag), meaning = content.meaning) {
        Column {
            Row(Modifier.weight(1f, fill = false).padding(start = 12.dp)) {
                ArtImage(content.art, 38.dp, Modifier.padding(top = 10.dp))
                // Another card starts at its top again.
                key(content.title) {
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 12.dp, top = 12.dp, bottom = 8.dp),
                        Arrangement.spacedBy(4.dp),
                    ) {
                        Words(content, open)
                    }
                }
                val close = content.onClose
                if (close != null) ForgeIconButton(DesignR.drawable.ic_close, stringResource(R.string.study_close), close) else Spacer(Modifier.width(12.dp))
            }
            // Stays in view, however long the text above is.
            val offersMore = content.more.isNotEmpty() && !open
            if (offersMore || content.actions.isNotEmpty()) {
                FlowRow(Modifier.padding(start = 62.dp, end = 8.dp, bottom = 4.dp), Arrangement.spacedBy(8.dp)) {
                    for ((label, onClick) in content.actions) PillButton(label, onClick)
                    if (offersMore) PillButton(stringResource(R.string.study_more), { open = true })
                }
            }
        }
    }
}

@Composable
private fun Words(content: CardContent, open: Boolean) {
    Text(
        content.title,
        Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.titleSmall,
    )
    content.progress?.let { (done, total) ->
        val bar = Modifier.fillMaxWidth().padding(vertical = 5.dp)
        if (total == 0) LinearProgressIndicator(bar) else ProgressLine(done.toFloat() / total, bar)
    }
    if (content.text.isNotEmpty()) Text(content.text, style = MaterialTheme.typography.bodyMedium)
    if (content.next != null) Text(content.next, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.titleSmall)
    if (open) for (paragraph in content.more) Text(paragraph, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyMedium)
    if (content.pun != null) Quiet(content.pun, Modifier.padding(top = 2.dp).testTag("pun"), MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic))
    for (row in content.rows) CardLine(row)
    for (choice in content.choices) ChoiceLine(choice)
}

@Composable
private fun ChoiceLine(choice: CardChoice) {
    val forge = MaterialTheme.forge
    val tone = choice.verdict?.let { forge.tone(if (it) Meaning.GOOD else Meaning.MISTAKE) }
    val shape = MaterialTheme.shapes.small
    val verdict = choice.verdict?.let { stringResource(if (it) R.string.study_right else R.string.study_wrong) }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(shape)
            .border(if (tone == null) 1.dp else 2.dp, tone?.strong ?: MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(enabled = choice.onClick != null, role = Role.Button) { choice.onClick?.invoke() }
            .semantics { if (verdict != null) stateDescription = verdict }
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        Arrangement.spacedBy(10.dp),
        Alignment.CenterVertically,
    ) {
        Text(choice.words, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        if (choice.verdict == true) ArtImage(Art.CHECK, 20.dp)
    }
}

@Composable
private fun CardLine(row: CardRow) = Row(
    Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).clickable(onClick = row.onClick),
    Arrangement.spacedBy(12.dp),
    Alignment.CenterVertically,
) {
    Text(row.title, style = MaterialTheme.typography.titleSmall)
    Quiet(row.detail, Modifier.weight(1f))
}

/** Room for a title, two lines and the buttons at the current text size, in a card of [width]. */
@Composable
fun leastCardHeight(content: CardContent, width: Dp): Dp {
    val density = LocalDensity.current
    val rows = if (content.buttons > 1 && width < 370.dp * density.fontScale) 2 else minOf(content.buttons, 1)
    return 28.dp + 52.dp * rows + with(density) { 64.sp.toDp() }
}

/** The card if there is room for it. Otherwise it is announced on one line and opens over the lower part of the window. */
@Composable
fun CardSpace(content: CardContent, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        if (maxHeight >= leastCardHeight(content, maxWidth)) CoachCard(content, Modifier.heightIn(max = maxHeight)) else AnnouncedCard(content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnnouncedCard(content: CardContent) {
    var open by rememberSaveable { mutableStateOf(false) }
    ForgeCard(Modifier.fillMaxWidth().testTag(content.tag), meaning = content.meaning, shape = MaterialTheme.shapes.small) {
        Row(Modifier.padding(start = 10.dp, end = 6.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            ArtImage(content.art, 24.dp)
            Text(content.title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            PillButton(stringResource(R.string.study_open), { open = true })
        }
    }
    if (open) {
        // Closing the sheet keeps the hint, so that its marks can be seen on the whole board.
        ModalBottomSheet({ open = false }) {
            CoachCard(content, Modifier.navigationBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp))
        }
    }
}
