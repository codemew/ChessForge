package com.chessforge.design

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import kotlin.math.sqrt

class ColorThemesTest {

    private fun forEach(check: (name: String, colors: ColorScheme) -> Unit) {
        for (theme in ColorTheme.entries) for (dark in listOf(false, true)) {
            check("$theme, ${if (dark) "dark" else "light"}", theme.colors(dark))
        }
    }

    @Test
    fun `text is readable in every theme`() = forEach { name, it ->
        val pairs = mapOf(
            "text" to (it.onSurface to it.surface),
            "text on the background" to (it.onBackground to it.background),
            "text on a raised card" to (it.onSurface to it.surfaceContainerHighest),
            "quiet text" to (it.onSurfaceVariant to it.surface),
            "quiet text on a card" to (it.onSurfaceVariant to it.surfaceContainer),
            "accent text" to (it.primary to it.surface),
            "accent text on a card" to (it.primary to it.surfaceContainer),
            "button" to (it.onPrimary to it.primary),
            "chosen tile" to (it.onPrimaryContainer to it.primaryContainer),
            "tab" to (it.onSecondaryContainer to it.secondaryContainer),
            "marked move" to (it.onTertiaryContainer to it.tertiaryContainer),
            "marker" to (it.tertiary to it.surface),
            "error" to (it.error to it.surface),
            "message" to (it.inverseOnSurface to it.inverseSurface),
            "action in a message" to (it.inversePrimary to it.inverseSurface),
        )
        for ((what, colors) in pairs) {
            assertWithMessage("$name: $what").that(contrast(colors.first, colors.second)).isAtLeast(4.5f)
        }
        // Lines and icons need less than text: WCAG 1.4.11.
        assertWithMessage("$name: outline").that(contrast(it.outline, it.surface)).isAtLeast(3f)
    }

    @Test
    fun `the marker never looks like the accent`() = forEach { name, it ->
        assertWithMessage(name).that(distance(it.primary, it.tertiary)).isAtLeast(0.08f)
    }

    @Test
    fun `themes can be told apart`() {
        for (dark in listOf(false, true)) {
            for (one in ColorTheme.entries) for (other in ColorTheme.entries) {
                if (one >= other) continue
                assertWithMessage("$one and $other, dark $dark")
                    .that(distance(one.colors(dark).primary, other.colors(dark).primary)).isAtLeast(0.04f)
            }
        }
    }

    @Test
    fun `the first theme is drawn exactly as designed`() {
        assertThat(ColorTheme.VIOLET.colors(dark = true).primary).isEqualTo(DarkColors.primary)
        assertThat(ColorTheme.VIOLET.colors(dark = false).surface).isEqualTo(LightColors.surface)
    }

    @Test
    fun `what lies on cards and on the main button is readable in every theme`() {
        for (theme in ColorTheme.entries) for (dark in listOf(false, true)) {
            val name = "$theme, ${if (dark) "dark" else "light"}"
            val scheme = theme.colors(dark)
            val forge = theme.forge(dark)
            for (background in listOf(forge.card, forge.backgroundTop, forge.backgroundBottom, forge.spotlightStart, forge.spotlightEnd)) {
                assertWithMessage("$name: text").that(contrast(scheme.onSurface, background)).isAtLeast(4.5f)
                assertWithMessage("$name: quiet text").that(contrast(scheme.onSurfaceVariant, background)).isAtLeast(4.5f)
            }
            for (end in listOf(forge.actionStart, forge.actionEnd)) {
                assertWithMessage("$name: main button").that(contrast(forge.onAction, end)).isAtLeast(4.5f)
            }
            for (meaning in Meaning.entries) {
                val tone = forge.tone(meaning) ?: continue
                assertWithMessage("$name: $meaning on a card").that(contrast(tone.strong, forge.card)).isAtLeast(4.5f)
                assertWithMessage("$name: $meaning on its own colour").that(contrast(tone.strong, tone.soft)).isAtLeast(4.5f)
            }
        }
    }

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }

    /** Distance in Oklab. About 0.02 is the least the eye notices side by side. */
    private fun distance(a: Color, b: Color): Float {
        val x = a.convert(ColorSpaces.Oklab)
        val y = b.convert(ColorSpaces.Oklab)
        return sqrt((x.red - y.red).squared() + (x.green - y.green).squared() + (x.blue - y.blue).squared())
    }

    private fun Float.squared() = this * this
}
