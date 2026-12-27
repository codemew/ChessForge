package com.chessforge.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp

/** How much of something has been said, from 0 to 1. */
class Speech internal constructor(internal val said: Animatable<Float, AnimationVector1D>) {
    /** Changes with every frame while he speaks, so read it only where that does no harm. */
    val isOver: Boolean get() = said.value >= 1f
}

/** Begins to say [words] whenever they change. Where animations are switched off, everything is said at once. */
@Composable
fun rememberSpeech(words: String): Speech {
    val isCalm = isCalm()
    val speech = remember(words) { Speech(Animatable(if (isCalm) 1f else 0f)) }
    LaunchedEffect(speech) {
        // Faster than anybody reads, so nobody has to wait for the end of a sentence.
        if (isCalm || isTested()) speech.said.snapTo(1f) else speech.said.animateTo(1f, tween((words.length * 13).coerceIn(250, 2400), easing = LinearEasing))
    }
    return speech
}

/**
 * Words that appear as they are spoken. They take their whole place from the start, and a screen reader knows them at once.
 *
 * @param smallest how small the letters may become where there is not enough room for the words.
 */
@Composable
fun SpokenText(words: String, speech: Speech, style: TextStyle, modifier: Modifier = Modifier, smallest: TextUnit = TextUnit.Unspecified) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        words,
        modifier.drawWithContent {
            val lines = layout
            val said = speech.said.value
            if (said >= 1f) drawContent() else if (lines != null) clipPath(lines.getPathForRange(0, (words.length * said).toInt().coerceAtMost(lines.layoutInput.text.length))) { this@drawWithContent.drawContent() }
        },
        // The lines have to come closer when the letters get smaller.
        style = if (smallest.isSpecified) style.copy(lineHeight = 1.3.em) else style,
        autoSize = if (smallest.isSpecified) TextAutoSize.StepBased(smallest, style.fontSize, 0.5.sp) else null,
        onTextLayout = { layout = it },
    )
}
