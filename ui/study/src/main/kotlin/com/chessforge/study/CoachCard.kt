package com.chessforge.study

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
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
import com.chessforge.design.Heard
import com.chessforge.design.Hoot
import com.chessforge.design.HootsVoice
import com.chessforge.design.Meaning
import com.chessforge.design.Mood
import com.chessforge.design.PillButton
import com.chessforge.design.ProgressLine
import com.chessforge.design.Quiet
import com.chessforge.design.Speech
import com.chessforge.design.SpokenText
import com.chessforge.design.forge
import com.chessforge.design.isCalm
import com.chessforge.design.rememberHeard
import com.chessforge.design.rememberSpeech
import com.chessforge.design.sentences
import com.chessforge.sound.LocalSounds
import com.chessforge.sound.Sound
import com.chessforge.sound.SoundOf
import com.chessforge.sound.Sounding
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
    /** Somebody or something else than Professor Hoot, who says everything that has no other sender. */
    val art: Art? = null,
    /** What is heard when it appears. */
    val sound: Sound? = if (art == null) meaning.sound else null,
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
    /** What he feels while he says it, one after the other. */
    acts: List<Mood>? = null,
    /** Differs where the same is said on another occasion. */
    val beat: Any? = null,
    /** Only a word in passing, which nobody has to read. [title] is all there is to it. */
    val isAside: Boolean = false,
    /** Whether the professor is heard as well as seen. */
    val isHeard: Boolean = true,
    /** What happens when somebody taps the professor, and what that is called. */
    val onPoke: Pair<String, () -> Unit>? = null,
) {
    /** A joke is laughed at, once. */
    val acts: List<Mood> = (acts ?: meaning.acts).let { if (pun == null || Mood.LAUGHING in it) it else listOf(it.first(), Mood.LAUGHING) + it.last() }

    /**
     * What the professor says aloud, sentence by sentence, or null if this is not worth words.
     *
     * @param known the title of the card before. In a lesson many have the same, and nobody wants to hear it again.
     */
    fun aloud(known: String?): String? {
        if (isAside) return title
        if (text.isEmpty()) return null
        return sentences(title.takeIf { it != known }, text, next, pun)
    }

    constructor(
        remark: Remark,
        extra: List<String> = emptyList(),
        actions: List<Pair<String, () -> Unit>> = emptyList(),
        onClose: (() -> Unit)? = null,
        progress: Pair<Int, Int>? = null,
        acts: List<Mood>? = null,
        sound: Sound? = remark.meaning.sound,
        beat: Any? = null,
    ) : this(remark.title, remark.short, remark.more + extra, remark.meaning, sound = sound, beat = beat, actions = actions, onClose = onClose, progress = progress, next = remark.next, pun = remark.pun, acts = acts)
}

/** How he feels about what he says, unless there is something more fitting. */
val Meaning.acts: List<Mood>
    get() = when (this) {
        Meaning.PLAIN -> listOf(Mood.SPEAKING, Mood.WATCHING)
        Meaning.GOOD -> listOf(Mood.PLEASED, Mood.WATCHING)
        Meaning.CAREFUL -> listOf(Mood.CURIOUS, Mood.WATCHING)
        Meaning.MISTAKE -> listOf(Mood.WINCING, Mood.COMFORTING)
        Meaning.TRAP -> listOf(Mood.SNEAKY, Mood.CURIOUS)
        Meaning.LEARNED -> listOf(Mood.DELIGHTED, Mood.PROUD)
    }

private val Meaning.sound: Sound?
    get() = when (this) {
        Meaning.PLAIN -> null
        Meaning.GOOD -> Sound.RIGHT
        Meaning.CAREFUL -> Sound.CAREFUL
        Meaning.MISTAKE -> Sound.WRONG
        Meaning.TRAP -> Sound.TRAP
        Meaning.LEARNED -> Sound.LEARNED
    }

/** By then the piece that was moved is on the board and has been heard. */
private const val AFTER_THE_MOVE = 350L

/** When the professor begins: after the sound of the card, or at once if somebody has tapped him. */
private const val AFTER_THE_SOUND = 950L
private const val ON_HIS_OWN = 500L
private const val WHEN_TAPPED = 150L

/**
 * Lets a new [card] be heard, first its sound and then the professor. Telling more about the same thing is nothing new for the sound, but
 * he has something to explain again. A word in passing he says only once for each move, even if he then finds a better one.
 *
 * To be called where the cards change and not where one is shown, or none would be new.
 *
 * @param after milliseconds that the board still needs to show what the card is about.
 */
@Composable
fun SoundOfCard(card: CardContent?, heard: Heard = rememberHeard(), after: Long = 0) {
    SoundOf(card?.beat to card?.sound, card?.sound, AFTER_THE_MOVE + after)
    val said = card?.takeIf { it.isHeard && it.art == null }
    val title = remember { arrayOfNulls<String>(1) }
    HootsVoice(
        occasion = said?.let { if (it.isAside) listOf(it.beat) else listOf(it.title, it.text, it.next, it.beat) },
        acts = said?.acts.orEmpty(),
        letters = if (said?.isAside == true) said.title.length else said?.text?.length ?: 0,
        isBrief = said?.isAside == true,
        isSerious = said?.sound == Sound.WRONG || said?.sound == Sound.CAREFUL,
        wait = if (said?.acts?.first() == Mood.LAUGHING) WHEN_TAPPED else after + if (said?.sound != null) AFTER_THE_SOUND else ON_HIS_OWN,
        heard = heard,
        words = { said?.aloud(title[0]).also { title[0] = said?.title } },
    )
}

/** How many things there are to press at the bottom of the card. */
private val CardContent.buttons: Int get() = actions.size + if (more.isEmpty()) 0 else 1

class CardRow(val title: String, val detail: String, val onClick: () -> Unit)

/** An answer. [verdict] is null as long as nobody knows whether it is right; without [onClick] it can no longer be chosen. */
class CardChoice(val words: String, val verdict: Boolean? = null, val onClick: (() -> Unit)? = null)

/** How large he is on a card of [width]: large enough to read his face, and no larger than the words allow. */
private fun hootSize(width: Dp, height: Dp = 0.dp): Dp = (width * if (height > 250.dp) 0.31f else 0.25f).coerceIn(58.dp, 128.dp)

/** Without much to say he takes what room there is. Who needs large letters needs the room for them more than for him. */
private fun asideSize(width: Dp, height: Dp, fontScale: Float): Dp = minOf(width * 0.36f / fontScale.coerceIn(1f, 2f), height - 14.dp, 136.dp)

/** A little jump at every new thing he says, so that nobody misses it. */
@Composable
private fun Modifier.popping(occasion: Any): Modifier {
    if (isCalm()) return this
    val pop = remember(occasion) { Animatable(0f) }
    LaunchedEffect(pop) { pop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 500f)) }
    return graphicsLayer {
        val rest = 1f - pop.value
        scaleX = 1f - 0.025f * rest
        scaleY = 1f - 0.05f * rest
        translationY = 7.dp.toPx() * rest
    }
}

@Composable
fun CoachCard(content: CardContent, modifier: Modifier = Modifier) = BoxWithConstraints(modifier) {
    val hoot by animateDpAsState(if (content.isAside) asideSize(maxWidth, maxHeight, LocalDensity.current.fontScale) else minOf(hootSize(maxWidth, maxHeight), maxHeight - 10.dp), label = "hoot")
    val speech = rememberSpeech(if (content.isAside) content.title else content.text)
    ForgeCard(Modifier.fillMaxWidth().then(if (content.isAside) Modifier else Modifier.popping(content.title)).testTag(content.tag), meaning = content.meaning) {
        // He stays the same on every card, so that one mood can flow into the next.
        Column {
            Row(Modifier.weight(1f, fill = false).padding(start = 8.dp), verticalAlignment = if (content.isAside) Alignment.CenterVertically else Alignment.Top) {
                val art = content.art
                if (art != null) ArtImage(art, 38.dp, Modifier.padding(start = 4.dp, top = 10.dp)) else Professor(content, hoot, speech)
                if (content.isAside) Aside(content, speech) else Said(content, speech)
            }
        }
    }
}

@Composable
private fun Professor(content: CardContent, size: Dp, speech: Speech) {
    val sounds = LocalSounds.current
    val poke = content.onPoke
    Hoot(
        content.acts,
        size,
        Modifier
            .padding(top = 6.dp, bottom = 2.dp)
            .then(if (poke == null) Modifier else Modifier.clip(MaterialTheme.shapes.medium).clickable(onClickLabel = poke.first, role = Role.Button, onClick = poke.second).semantics { contentDescription = poke.first }),
        beat = listOf(content.title, content.text, content.beat),
        isTalking = { !speech.isOver || sounds.isTalking },
    )
}

@Composable
private fun RowScope.Aside(content: CardContent, speech: Speech) =
    SpokenText(content.title, speech, MaterialTheme.typography.titleMedium, Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 6.dp).testTag("aside words"), smallest = 10.sp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RowScope.Said(content: CardContent, speech: Speech) {
    var open by rememberSaveable(content.title, content.text) { mutableStateOf(false) }
    Column(Modifier.weight(1f)) {
        Column {
            Row(Modifier.weight(1f, fill = false)) {
                // Another card starts at its top again.
                key(content.title) {
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 10.dp, top = 12.dp, bottom = 8.dp),
                        Arrangement.spacedBy(4.dp),
                    ) {
                        Words(content, open, speech)
                    }
                }
                val close = content.onClose
                if (close != null) ForgeIconButton(DesignR.drawable.ic_close, stringResource(R.string.study_close), close) else Spacer(Modifier.width(12.dp))
            }
            // Stays in view, however long the text above is.
            val offersMore = content.more.isNotEmpty() && !open
            if (offersMore || content.actions.isNotEmpty()) {
                FlowRow(Modifier.padding(start = 10.dp, end = 8.dp, bottom = 4.dp), Arrangement.spacedBy(8.dp)) {
                    for ((label, onClick) in content.actions) PillButton(label, onClick)
                    if (offersMore) PillButton(stringResource(R.string.study_more), { open = true })
                }
            }
        }
    }
}

@Composable
private fun Words(content: CardContent, open: Boolean, speech: Speech) {
    Text(
        content.title,
        Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.titleSmall,
    )
    content.progress?.let { (done, total) ->
        val bar = Modifier.fillMaxWidth().padding(vertical = 5.dp)
        if (total == 0) LinearProgressIndicator(bar) else ProgressLine(done.toFloat() / total, bar)
    }
    if (content.text.isNotEmpty()) SpokenText(content.text, speech, MaterialTheme.typography.bodyMedium)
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
    Sounding(Sound.CHOOSE) {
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
    if (content.isAside) return LEAST_ASIDE
    val density = LocalDensity.current
    val rows = if (content.buttons > 1 && width - hootSize(width) < 330.dp * density.fontScale) 2 else minOf(content.buttons, 1)
    return 28.dp + 52.dp * rows + with(density) { 64.sp.toDp() }
}

/** Smaller than this he cannot be recognised. */
private val LEAST_ASIDE = 52.dp

/** The card if there is room for it. Otherwise it is announced on one line and opens over the lower part of the window. */
@Composable
fun CardSpace(content: CardContent, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        if (maxHeight >= leastCardHeight(content, maxWidth)) CoachCard(content, Modifier.heightIn(max = maxHeight)) else if (!content.isAside) AnnouncedCard(content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnnouncedCard(content: CardContent) {
    var open by rememberSaveable { mutableStateOf(false) }
    ForgeCard(Modifier.fillMaxWidth().testTag(content.tag), meaning = content.meaning, shape = MaterialTheme.shapes.small) {
        Row(Modifier.padding(start = 10.dp, end = 6.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            if (content.art != null) ArtImage(content.art, 24.dp) else Hoot(content.acts, 40.dp, beat = content.title)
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
