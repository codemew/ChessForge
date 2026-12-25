package com.chessforge.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** A hue in OKLCH degrees. [strength] multiplies how colourful the base colour is. */
internal class Tint(val hue: Double, val strength: Double = 1.0)

/**
 * Colour themes for the interface. Each works in light and dark and leaves the board alone.
 *
 * Only [VERDIGRIS] is drawn by hand. The others turn its hues and keep its lightness, and lightness is what
 * makes text readable, so every theme is as legible as the first. `ColorThemesTest` holds them to that.
 */
enum class ColorTheme(
    /** What can be acted on. */
    internal val accent: Tint?,
    /** Backgrounds, text and lines. */
    internal val neutral: Tint?,
    /** Where you are in a game. Kept well apart from [accent]. */
    internal val marker: Tint?,
) {
    VERDIGRIS(null, null, null),
    INK(Tint(255.0, 1.35), Tint(262.0, 1.8), null),
    WALNUT(Tint(50.0, 1.15), Tint(66.0, 2.0), Tint(118.0)),
    MOSS(Tint(135.0, 1.2), Tint(125.0, 1.5), Tint(62.0)),
    PLUM(Tint(345.0, 1.3), Tint(325.0, 1.7), null),

    /** Black, white and one marker colour. True black in the dark, which rests an OLED screen. */
    MONOCHROME(Tint(0.0, 0.0), Tint(0.0, 0.0), null),
}

/** Background, accent and marker of [theme], in the light or dark now in use. */
@Composable
fun ColorThemeSample(theme: ColorTheme, modifier: Modifier = Modifier) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val colors = remember(theme, dark) { theme.colors(dark) }
    Row(
        modifier
            .background(colors.surfaceContainerHighest, MaterialTheme.shapes.extraSmall)
            .border(1.dp, colors.outline, MaterialTheme.shapes.extraSmall)
            .padding(6.dp),
        Arrangement.spacedBy(4.dp),
    ) {
        Box(Modifier.size(14.dp).background(colors.primary, CircleShape))
        Box(Modifier.size(14.dp).background(colors.tertiary, CircleShape))
    }
}

internal fun ColorTheme.colors(dark: Boolean): ColorScheme {
    val turned = (if (dark) DarkColors else LightColors).turned(this)
    if (this != ColorTheme.MONOCHROME) return turned
    // Without a hue, only lightness can say "press me": the accent goes to the far end of the scale.
    return if (dark) {
        turned.copy(
            primary = Color(0xFFF2F2F2),
            onPrimary = Color(0xFF141414),
            background = Color.Black,
            surface = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF101010),
            surfaceContainer = Color(0xFF171717),
            surfaceContainerHigh = Color(0xFF212121),
            surfaceContainerHighest = Color(0xFF2C2C2C),
        )
    } else {
        turned.copy(primary = Color(0xFF1C1C1C), background = Color.White, surface = Color.White)
    }
}

private fun ColorScheme.turned(theme: ColorTheme): ColorScheme = copy(
    primary = primary.turned(theme.accent),
    onPrimary = onPrimary.turned(theme.accent),
    primaryContainer = primaryContainer.turned(theme.accent),
    onPrimaryContainer = onPrimaryContainer.turned(theme.accent),
    inversePrimary = inversePrimary.turned(theme.accent),
    tertiary = tertiary.turned(theme.marker),
    onTertiary = onTertiary.turned(theme.marker),
    tertiaryContainer = tertiaryContainer.turned(theme.marker),
    onTertiaryContainer = onTertiaryContainer.turned(theme.marker),
    secondary = secondary.turned(theme.neutral),
    onSecondary = onSecondary.turned(theme.neutral),
    secondaryContainer = secondaryContainer.turned(theme.neutral),
    onSecondaryContainer = onSecondaryContainer.turned(theme.neutral),
    background = background.turned(theme.neutral),
    onBackground = onBackground.turned(theme.neutral),
    surface = surface.turned(theme.neutral),
    onSurface = onSurface.turned(theme.neutral),
    onSurfaceVariant = onSurfaceVariant.turned(theme.neutral),
    outline = outline.turned(theme.neutral),
    outlineVariant = outlineVariant.turned(theme.neutral),
    inverseSurface = inverseSurface.turned(theme.neutral),
    inverseOnSurface = inverseOnSurface.turned(theme.neutral),
    surfaceContainerLowest = surfaceContainerLowest.turned(theme.neutral),
    surfaceContainerLow = surfaceContainerLow.turned(theme.neutral),
    surfaceContainer = surfaceContainer.turned(theme.neutral),
    surfaceContainerHigh = surfaceContainerHigh.turned(theme.neutral),
    surfaceContainerHighest = surfaceContainerHighest.turned(theme.neutral),
)

/** The same lightness in Oklab, whose lightness matches what the eye sees, with another hue. */
private fun Color.turned(tint: Tint?): Color {
    if (tint == null) return this
    val lab = convert(ColorSpaces.Oklab)
    val chroma = hypot(lab.green, lab.blue) * tint.strength
    val angle = Math.toRadians(tint.hue)
    return Color(lab.red, (chroma * cos(angle)).toFloat(), (chroma * sin(angle)).toFloat(), alpha, ColorSpaces.Oklab)
        .convert(ColorSpaces.Srgb)
}
