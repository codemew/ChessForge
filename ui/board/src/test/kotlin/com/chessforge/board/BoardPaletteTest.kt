package com.chessforge.board

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import kotlin.math.sqrt

/** Every board has to show the game: its squares, its highlights and the pieces on it. */
class BoardPaletteTest {

    private val palettes = with(BoardPalette) {
        mapOf(
            "boxwood" to Boxwood, "walnut" to Walnut, "rosewood" to Rosewood, "dune" to Dune, "tournament" to Tournament,
            "sage" to Sage, "ocean" to Ocean, "slate" to Slate, "heather" to Heather, "marble" to Marble,
            "midnight" to Midnight, "high contrast" to HighContrast, "royal" to Royal, "candy" to Candy,
        )
    }

    private fun forEach(check: (name: String, palette: BoardPalette) -> Unit) = palettes.forEach { (name, palette) -> check(name, palette) }

    @Test
    fun `light and dark squares differ`() = forEach { name, it ->
        assertWithMessage(name).that(distance(it.light, it.dark)).isAtLeast(0.18f)
    }

    @Test
    fun `highlights stand out from both squares and from each other`() = forEach { name, it ->
        for (square in listOf(it.light, it.dark)) {
            val lastMove = it.lastMove.compositeOver(square)
            val selected = it.selected.compositeOver(square)
            assertWithMessage("$name: last move").that(distance(lastMove, square)).isAtLeast(0.07f)
            assertWithMessage("$name: selected").that(distance(selected, square)).isAtLeast(0.08f)
            assertWithMessage("$name: selected or last move").that(distance(selected, lastMove)).isAtLeast(0.08f)
            assertWithMessage("$name: target").that(distance(it.target.compositeOver(square), square)).isAtLeast(0.1f)
            assertWithMessage("$name: check").that(distance(it.check, square)).isAtLeast(0.1f)
        }
    }

    @Test
    fun `dark pieces stay visible on dark squares`() = forEach { name, it ->
        val darkestPieceBody = Color(0xFF2B2F3A)
        assertWithMessage(name).that(contrast(darkestPieceBody, it.dark)).isAtLeast(2.3f)
    }

    @Test
    fun `coordinates can be read`() = forEach { name, it ->
        assertWithMessage("$name, light squares").that(contrast(it.labelOnLight, it.light)).isAtLeast(4.5f)
        assertWithMessage("$name, dark squares").that(contrast(it.labelOnDark, it.dark)).isAtLeast(2.7f)
    }

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }

    private fun distance(a: Color, b: Color): Float {
        val x = a.convert(ColorSpaces.Oklab)
        val y = b.convert(ColorSpaces.Oklab)
        val (l, m, n) = listOf(x.red - y.red, x.green - y.green, x.blue - y.blue)
        return sqrt(l * l + m * m + n * n)
    }
}
