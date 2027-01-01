package com.chessforge.design

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chessforge.sound.LocalSounds
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounding
import com.chessforge.sound.Switching
import kotlin.math.roundToInt

/** The room everything stands in: a soft gradient behind the whole window. */
@Composable
fun ForgeBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        Box(modifier.background(MaterialTheme.forge.background), content = content)
    }
}

/** The gentle shadow under everything that lies on the background. */
@Composable
fun Modifier.softShadow(shape: Shape, color: Color = MaterialTheme.forge.shadow, height: Dp = 6.dp, strength: Float = 0.1f): Modifier =
    dropShadow(shape, Shadow(radius = height * 3, color = color.copy(alpha = strength), offset = DpOffset(0.dp, height)))

/** Gives way a little under the finger, lights up under a mouse or a pen, and has a ring around it while the keyboard is on it. */
@Composable
private fun Modifier.yielding(source: MutableInteractionSource, shape: Shape): Modifier {
    val pressed by source.collectIsPressedAsState()
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val scale = animateFloatAsState(if (pressed) 0.97f else 1f, label = "press")
    val ink = MaterialTheme.colorScheme.onSurface
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }.drawWithContent {
        drawContent()
        if (!hovered && !focused) return@drawWithContent
        val outline = shape.createOutline(size, layoutDirection, this)
        if (hovered) drawOutline(outline, ink, alpha = 0.06f)
        if (focused) drawOutline(outline, ink, style = Stroke(3.dp.toPx()))
    }
}

/** The one action a screen is about. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, art: Art? = null) {
    val forge = MaterialTheme.forge
    val shape = MaterialTheme.shapes.medium
    val source = remember { MutableInteractionSource() }
    Sounding(Sound.GO) {
        Row(
            modifier
                .yielding(source, shape)
                .then(if (enabled) Modifier.softShadow(shape, forge.actionEnd, 7.dp, 0.32f) else Modifier.alpha(0.5f))
                .clip(shape)
                .background(forge.action)
                .clickable(source, indication = null, enabled, role = Role.Button, onClick = onClick)
                .heightIn(min = 56.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            Alignment.CenterVertically,
        ) {
            if (art != null) ArtImage(art, 24.dp)
            ButtonText(text, forge.onAction)
        }
    }
}

/** Gets smaller only where the button has no room to grow. */
@Composable
private fun ButtonText(text: String, color: Color) {
    val style = MaterialTheme.typography.labelLarge
    Text(text, color = color, style = style, textAlign = TextAlign.Center, autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = style.fontSize, stepSize = 0.5.sp))
}

/** What else can be done. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    art: Art? = null,
    enabled: Boolean = true,
) {
    val forge = MaterialTheme.forge
    val shape = MaterialTheme.shapes.medium
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .yielding(source, shape)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(shape)
            .background(forge.card)
            .border(1.dp, forge.cardEdge, shape)
            .clickable(source, indication = null, enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        Alignment.CenterVertically,
    ) {
        if (art != null) ArtImage(art, 22.dp)
        if (icon != null) Icon(painterResource(icon), contentDescription = null, Modifier.size(20.dp), MaterialTheme.colorScheme.onSurface)
        ButtonText(text, MaterialTheme.colorScheme.onSurface)
    }
}

/** An icon with a spoken [label]. */
@Composable
fun ForgeIconButton(
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    IconButton(onClick, modifier.size(48.dp), enabled) {
        Icon(painterResource(icon), contentDescription = label)
    }
}

/** A small white tile for the things at the top of a screen. */
@Composable
fun TileButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable () -> Unit) {
    val forge = MaterialTheme.forge
    val shape = MaterialTheme.shapes.small
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(48.dp)
            .clickable(source, indication = null, enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        Alignment.Center,
    ) {
        Box(
            Modifier
                .size(44.dp)
                .yielding(source, shape)
                .alpha(if (enabled) 1f else 0.4f)
                .softShadow(shape, height = 2.dp)
                .background(forge.card, shape)
                .border(1.dp, forge.cardEdge, shape),
            Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface, content = content)
        }
    }
}

@Composable
fun TileButton(@DrawableRes icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) =
    TileButton(label, onClick, modifier, enabled) { Icon(painterResource(icon), contentDescription = null) }

/**
 * Two choices side by side, with a thumb on the one that is on. A tap anywhere slides it over, and so does a finger that pulls it.
 *
 * @param label what is chosen here, and [state] what is on now, for a screen reader.
 * @param half the room for each of the two.
 */
@Composable
fun SlideSwitch(first: String, second: String, isSecond: Boolean, onChange: (Boolean) -> Unit, label: String, state: String, modifier: Modifier = Modifier, half: Dp = 36.dp) {
    val forge = MaterialTheme.forge
    val shape = RoundedCornerShape(50)
    val rest = if (isSecond) 1f else 0f
    var pulled by remember(isSecond) { mutableStateOf<Float?>(null) }
    val slide = if (isCalm() || pulled != null) snap() else spring<Float>(dampingRatio = 0.75f, stiffness = 600f)
    val place = animateFloatAsState(pulled ?: rest, slide, label = "thumb")
    val showsSecond by remember { derivedStateOf { place.value > 0.5f } }
    val way = with(LocalDensity.current) { half.toPx() }
    val sounds = LocalSounds.current
    // The first one is on the left in every language, or the thumb would run away from the finger.
    Switching(isSecond) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier
                    .size(half * 2 + 6.dp, 48.dp)
                    .draggable(
                        rememberDraggableState { by -> pulled = ((pulled ?: rest) + by / way).coerceIn(0f, 1f) },
                        Orientation.Horizontal,
                        onDragStopped = {
                            val isThere = (pulled ?: rest) > 0.5f
                            pulled = null
                            if (isThere != isSecond) {
                                sounds.play(if (isThere) Sound.ON else Sound.OFF)
                                onChange(isThere)
                            }
                        },
                    )
                    .toggleable(isSecond, remember { MutableInteractionSource() }, indication = null, role = Role.Switch, onValueChange = onChange)
                    .semantics { contentDescription = label; stateDescription = state },
                Alignment.Center,
            ) {
                Box(
                    Modifier.fillMaxWidth().height(38.dp).softShadow(shape, height = 2.dp).background(forge.card, shape).border(1.dp, forge.cardEdge, shape).padding(3.dp),
                    Alignment.CenterStart,
                ) {
                    Box(Modifier.offset { IntOffset((way * place.value).roundToInt(), 0) }.width(half).fillMaxHeight().background(forge.action, shape))
                    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        for (isIt in listOf(false, true)) {
                            val color = if (isIt == showsSecond) forge.onAction else MaterialTheme.colorScheme.onSurfaceVariant
                            val style = MaterialTheme.typography.titleSmall
                            Text(
                                if (isIt) second else first, Modifier.weight(1f).padding(horizontal = 5.dp).clearAndSetSemantics {}, color,
                                style = style, textAlign = TextAlign.Center, maxLines = 1, autoSize = TextAutoSize.StepBased(10.sp, style.fontSize, 0.5.sp),
                            )
                        }
                    }
                }
            }
        }
    }
}


/** A sheet of paper on the background. [meaning] colours its left edge. */
@Composable
fun ForgeCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    meaning: Meaning = Meaning.PLAIN,
    background: Brush? = null,
    shape: Shape = MaterialTheme.shapes.large,
    content: @Composable BoxScope.() -> Unit,
) {
    val forge = MaterialTheme.forge
    val edge = forge.tone(meaning)?.strong
    val source = remember { MutableInteractionSource() }
    val touch = if (onClick == null) Modifier else Modifier.clickable(source, indication = null, onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
    val paper = background ?: SolidColor(forge.card)
    Sounding(if (onClick == null) null else Sound.PAGE) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Box(
                modifier
                    .then(if (onClick == null) Modifier else Modifier.yielding(source, shape))
                    .softShadow(shape, height = 3.dp, strength = 0.07f)
                    .clip(shape)
                    .then(touch)
                    .background(edge ?: forge.cardEdge)
                    .padding(start = if (edge == null) 1.dp else 4.dp, top = 1.dp, end = 1.dp, bottom = 1.dp)
                    .clip(shape)
                    .background(paper),
                content = content,
            )
        }
    }
}

/** Something to do or someone to play: a picture, what it is, and what to expect. */
@Composable
fun ActionCard(
    art: Art,
    overline: String?,
    title: String,
    detail: String?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {
        if (onClick != null) {
            Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null, Modifier.size(22.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        }
    },
) {
    ForgeCard(modifier.fillMaxWidth(), onClick) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 14.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            ArtImage(art, 44.dp)
            Column(Modifier.weight(1f), Arrangement.spacedBy(1.dp)) {
                val quiet = MaterialTheme.colorScheme.onSurfaceVariant
                if (overline != null) Text(overline, style = MaterialTheme.typography.labelMedium, color = quiet)
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (detail != null) Text(detail, style = MaterialTheme.typography.bodyMedium, color = quiet)
            }
            trailing()
        }
    }
}

/** A card about one subject. With [hoot], the professor has something to say about it, in these moods. */
@Composable
fun SectionCard(title: String?, modifier: Modifier = Modifier, art: Art? = null, background: Brush? = null, hoot: List<Mood>? = null, content: @Composable ColumnScope.() -> Unit) {
    ForgeCard(modifier.fillMaxWidth(), background = background) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(10.dp)) {
            if (title != null) Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (hoot != null) Hoot(hoot, 60.dp) else if (art != null) ArtImage(art, 28.dp)
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            }
            content()
        }
    }
}

/** A few words in small capitals that say what kind of thing follows. */
@Composable
fun Overline(words: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign: TextAlign? = null) = Text(
    words.uppercase(),
    // Some screen readers spell out capitals letter by letter.
    modifier.clearAndSetSemantics { text = AnnotatedString(words) },
    color,
    style = MaterialTheme.typography.labelSmall,
    textAlign = textAlign,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
    autoSize = TextAutoSize.StepBased(MaterialTheme.typography.labelSmall.fontSize * 0.85f, MaterialTheme.typography.labelSmall.fontSize, 0.25.sp),
)

/** What a page is, with the way back on the left and its few tools on the right. */
@Composable
fun ScreenHeader(
    overline: String?,
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backLabel: String = "",
    titleModifier: Modifier = Modifier,
    tools: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp),
        Arrangement.spacedBy(2.dp),
        Alignment.CenterVertically,
    ) {
        if (onBack != null) Sounding(Sound.BACK) { TileButton(R.drawable.ic_chevron_left, backLabel, onBack) }
        Column(Modifier.weight(1f).padding(horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (overline != null) Overline(overline, textAlign = TextAlign.Center)
            Text(
                title,
                titleModifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                // Rather a little smaller than cut off.
                autoSize = TextAutoSize.StepBased(MaterialTheme.typography.titleLarge.fontSize * 0.7f, MaterialTheme.typography.titleLarge.fontSize, 0.5.sp),
            )
        }
        tools()
    }
}

/** The large title of a page that is reached by a tab. */
@Composable
fun PageTitle(overline: String, title: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Overline(overline)
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
    }
}

/** One of a few views or choices in a row. The chosen one has the colour of the main button. */
@Composable
fun Pill(text: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier, art: Art? = null) {
    val forge = MaterialTheme.forge
    val shape = RoundedCornerShape(50)
    val source = remember { MutableInteractionSource() }
    Sounding(Sound.CHOOSE) {
        Box(
            modifier
                .selectable(selected, source, indication = null, role = Role.Tab, onClick = onSelect)
                .minimumInteractiveComponentSize()
                .yielding(source, shape),
            propagateMinConstraints = true,
        ) {
            Row(
                Modifier
                    .softShadow(shape, height = 2.dp)
                    .clip(shape)
                    .background(if (selected) forge.action else SolidColor(forge.card))
                    .border(1.dp, if (selected) Color.Transparent else forge.cardEdge, shape)
                    .heightIn(min = 42.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                Alignment.CenterVertically,
            ) {
                if (art != null) ArtImage(art, 20.dp)
                val style = MaterialTheme.typography.titleSmall
                val color = if (selected) forge.onAction else MaterialTheme.colorScheme.onSurface
                Text(text, color = color, style = style, maxLines = 1, autoSize = TextAutoSize.StepBased(10.sp, style.fontSize, 0.5.sp))
            }
        }
    }
}

/** One option of a small, always visible set. The selected one carries both colour and a border. */
@Composable
fun ChoiceTile(
    text: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val forge = MaterialTheme.forge
    Sounding(Sound.CHOOSE) {
        Surface(
            modifier = modifier.selectable(selected, role = Role.RadioButton, onClick = onSelect),
            shape = MaterialTheme.shapes.small,
            color = if (selected) colors.primaryContainer else forge.card,
            contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else forge.cardEdge),
        ) {
            Row(
                Modifier.defaultMinSize(minHeight = 48.dp).padding(horizontal = 14.dp, vertical = 8.dp),
                Arrangement.spacedBy(10.dp),
                Alignment.CenterVertically,
            ) {
                leading?.invoke()
                Text(text, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

/** What someone says, with the small corner towards them. */
@Composable
fun SpeechBubble(words: String, modifier: Modifier = Modifier, textModifier: Modifier = Modifier, maxLines: Int = 1) {
    val forge = MaterialTheme.forge
    val shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp)
    Text(
        words,
        modifier
            .softShadow(shape, height = 2.dp)
            .background(forge.card, shape)
            .border(1.dp, forge.cardEdge, shape)
            .padding(horizontal = 13.dp, vertical = 7.dp)
            .then(textModifier),
        MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

/** One of several things to choose from inside a card. [status] says how it stands with it. */
@Composable
fun ListRow(art: Art?, title: String, detail: String, status: String?, modifier: Modifier = Modifier, isFaded: Boolean = false, onClick: () -> Unit) {
    Sounding(Sound.PAGE) {
        Row(
            modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable(role = Role.Button, onClick = onClick).defaultMinSize(minHeight = 56.dp).padding(vertical = 8.dp),
            Arrangement.spacedBy(14.dp),
            Alignment.CenterVertically,
        ) {
            if (art != null) ArtImage(art, 32.dp, alpha = if (isFaded) 0.55f else 1f)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Quiet(detail)
                if (status != null) Text(status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/** A number that was reached, in few words. */
@Composable
fun Stat(art: Art, value: String, label: String, modifier: Modifier = Modifier) {
    Row(modifier.semantics(mergeDescendants = true) {}, Arrangement.spacedBy(5.dp), Alignment.CenterVertically) {
        ArtImage(art, 20.dp)
        Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Text in a quieter voice. */
@Composable
fun Quiet(words: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyMedium, maxLines: Int = Int.MAX_VALUE, textAlign: TextAlign? = null) =
    Text(words, modifier, MaterialTheme.colorScheme.onSurfaceVariant, style = style, maxLines = maxLines, overflow = TextOverflow.Ellipsis, textAlign = textAlign)

/** A small thing to press inside a card. */
@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val forge = MaterialTheme.forge
    val shape = RoundedCornerShape(50)
    val source = remember { MutableInteractionSource() }
    Box(modifier.clickable(source, indication = null, role = Role.Button, onClick = onClick).minimumInteractiveComponentSize().yielding(source, shape)) {
        Text(
            text,
            Modifier
                .softShadow(shape, height = 1.dp)
                .background(forge.card, shape)
                .border(1.dp, forge.cardEdge, shape)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}
