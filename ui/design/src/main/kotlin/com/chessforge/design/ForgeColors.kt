package com.chessforge.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** A colour that says something, for edges, signs and text, and a [soft] one to lay under text. */
@Immutable
data class Tone(val strong: Color, val soft: Color)

/** What a colour says, wherever it appears. Purple is not among them: it marks what to press. */
enum class Meaning { PLAIN, GOOD, CAREFUL, MISTAKE, TRAP, LEARNED }

/** What Material's scheme has no place for: the background's gradient, cards, the main button and meanings. */
@Immutable
data class ForgeColors(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val card: Color,
    val cardEdge: Color,
    val shadow: Color,
    /** The one button a screen is about, and what is chosen. */
    val actionStart: Color,
    val actionEnd: Color,
    val onAction: Color,
    /** The card that is about the player. */
    val spotlightStart: Color,
    val spotlightEnd: Color,
    val good: Tone,
    val careful: Tone,
    val mistake: Tone,
    val trap: Tone,
    val learned: Tone,
) {
    val background: Brush get() = Brush.verticalGradient(listOf(backgroundTop, backgroundBottom))
    val action: Brush get() = Brush.linearGradient(listOf(actionStart, actionEnd))
    val spotlight: Brush get() = Brush.linearGradient(listOf(spotlightStart, spotlightEnd))

    fun tone(meaning: Meaning): Tone? = when (meaning) {
        Meaning.PLAIN -> null
        Meaning.GOOD -> good
        Meaning.CAREFUL -> careful
        Meaning.MISTAKE -> mistake
        Meaning.TRAP -> trap
        Meaning.LEARNED -> learned
    }
}

internal val LightForgeColors = ForgeColors(
    backgroundTop = Color(0xFFE2E7FA),
    backgroundBottom = Color(0xFFF1F3FD),
    card = Color(0xFFFCFDFF),
    cardEdge = Color(0xFFDBE1F3),
    shadow = Color(0xFF363C80),
    actionStart = Color(0xFF7F4FEA),
    actionEnd = Color(0xFF565CE4),
    onAction = Color.White,
    spotlightStart = Color(0xFFDFD5FC),
    spotlightEnd = Color(0xFFF6F3FE),
    good = Tone(Color(0xFF10793F), Color(0xFFDCF5E6)),
    careful = Tone(Color(0xFFA15500), Color(0xFFFFEFD3)),
    mistake = Tone(Color(0xFFC62A3C), Color(0xFFFFE2E5)),
    trap = Tone(Color(0xFFA61B9E), Color(0xFFFBE2F9)),
    learned = Tone(Color(0xFF875900), Color(0xFFFFEEBF)),
)

internal val DarkForgeColors = ForgeColors(
    backgroundTop = Color(0xFF1A2150),
    backgroundBottom = Color(0xFF0D1233),
    card = Color(0xFF1D2450),
    cardEdge = Color(0xFF303A70),
    shadow = Color(0xFF02040F),
    actionStart = Color(0xFF7F4FEA),
    actionEnd = Color(0xFF565CE4),
    onAction = Color.White,
    spotlightStart = Color(0xFF3B2F86),
    spotlightEnd = Color(0xFF222A5E),
    good = Tone(Color(0xFF63DB9B), Color(0xFF17442F)),
    careful = Tone(Color(0xFFFFC06B), Color(0xFF4B3719)),
    mistake = Tone(Color(0xFFFF9DA6), Color(0xFF532135)),
    trap = Tone(Color(0xFFF3A0EC), Color(0xFF4E2150)),
    learned = Tone(Color(0xFFF4CB63), Color(0xFF483A12)),
)

internal val LocalForgeColors = staticCompositionLocalOf { LightForgeColors }

val MaterialTheme.forge: ForgeColors
    @Composable @ReadOnlyComposable get() = LocalForgeColors.current
