package com.chessforge.design

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Whether battery is being saved: nothing moves that does not have to. */
val LocalSaving = staticCompositionLocalOf { false }

/** Whether nothing is to fly, because battery is being saved or the phone is set to do without animations. */
@Composable
fun isCalm(): Boolean {
    val isSaving = LocalSaving.current
    // Android's own battery saver switches animations off and on again too.
    return remember(isSaving) { isSaving || !ValueAnimator.areAnimatorsEnabled() }
}

/** People think for longer than a screen stays on by itself. But nothing takes as much battery as the screen does. */
@Composable
fun Modifier.staysOn(): Modifier = if (LocalSaving.current) this else keepScreenOn()

/** How far along something is. [done] runs from 0 to 1. */
@Composable
fun ProgressLine(done: Float, modifier: Modifier = Modifier) {
    val forge = MaterialTheme.forge
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val shown by animateFloatAsState(done.coerceIn(0f, 1f), tween(600), label = "progress")
    Canvas(modifier.fillMaxWidth().height(10.dp).progressSemantics(done.coerceIn(0f, 1f))) {
        val radius = CornerRadius(size.height / 2)
        drawRoundRect(track, cornerRadius = radius)
        // Never shorter than round, so that a beginning is still seen.
        val length = maxOf(size.height, size.width * shown)
        if (shown > 0) drawRoundRect(Brush.horizontalGradient(listOf(forge.actionEnd, forge.actionStart), endX = length), size = Size(length, size.height), cornerRadius = radius)
    }
}

private class Paper(val x: Float, val delay: Float, val speed: Float, val sway: Float, val spin: Float, val color: Color, val length: Float)

private val PaperColors = listOf(0xFF7F4FEA, 0xFFE5383B, 0xFF17A65B, 0xFFFFB703, 0xFF2F6BFF, 0xFFFB8500, 0xFFE254B4).map(::Color)

/** Paper rain for a win, once. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    if (isCalm()) return
    val fall = remember { Animatable(0f) }
    val papers = remember {
        val random = Random(20)
        List(90) {
            Paper(
                random.nextFloat(), random.nextFloat() * 0.45f, 0.8f + random.nextFloat() * 0.7f, random.nextFloat() * 6.28f,
                (random.nextFloat() - 0.5f) * 1400, PaperColors[it % PaperColors.size], 7 + random.nextFloat() * 6,
            )
        }
    }
    LaunchedEffect(Unit) { fall.animateTo(1f, tween(3_600, easing = LinearEasing)) }
    if (fall.value == 1f) return
    Canvas(modifier.fillMaxSize()) {
        for (paper in papers) {
            val time = (fall.value * 1.6f - paper.delay).coerceAtLeast(0f) * paper.speed
            if (time == 0f || time > 1.1f) continue
            val x = paper.x * size.width + sin(paper.sway + time * 9) * 14.dp.toPx()
            val center = Offset(x, time * size.height * 1.05f - 12.dp.toPx())
            val paperSize = Size(paper.length.dp.toPx(), paper.length.dp.toPx() * 0.55f)
            rotate(paper.spin * time, center) {
                drawRect(paper.color, center - Offset(paperSize.width / 2, paperSize.height / 2), paperSize, alpha = (1.1f - time).coerceIn(0f, 0.25f) * 4)
            }
        }
    }
}

/** A handful of stars flying up from the middle: something was learned. */
@Composable
fun Stars(modifier: Modifier = Modifier) {
    if (isCalm()) return
    val flight = remember { Animatable(0f) }
    val star = painterResource(R.drawable.art_star)
    LaunchedEffect(Unit) { flight.animateTo(1f, tween(1_100, easing = LinearEasing)) }
    if (flight.value == 1f) return
    Canvas(modifier.fillMaxSize()) {
        val time = flight.value
        val reach = size.minDimension * 0.46f * (1 - (1 - time) * (1 - time))
        repeat(STARS) { index ->
            val angle = (index + 0.5f) / STARS * 2 * PI.toFloat()
            val side = (if (index % 2 == 0) 30.dp else 20.dp).toPx() * (0.5f + time)
            val at = center + Offset(cos(angle) * reach, sin(angle) * reach + time * time * size.height * 0.08f)
            rotate(time * 140 * if (index % 2 == 0) 1 else -1, at) {
                translate(at.x - side / 2, at.y - side / 2) { with(star) { draw(Size(side, side), alpha = ((1 - time) * 2.4f).coerceAtMost(1f)) } }
            }
        }
    }
}

private const val STARS = 9
