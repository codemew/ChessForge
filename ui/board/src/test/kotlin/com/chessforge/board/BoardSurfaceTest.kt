package com.chessforge.board

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Square
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.hypot
import org.junit.Test
import org.junit.runner.RunWith

/** Boards of wood, stone, metal and glass. Everything that is known about their colours goes by the average ones in [BoardPalette]. */
@RunWith(AndroidJUnit4::class)
class BoardSurfaceTest {

    private val resources = ApplicationProvider.getApplicationContext<Context>().resources
    private val boards = AllBoards.values.filter { it.texture != null }

    private fun surface(texture: BoardTexture) = BoardSurface(Sheets.get(resources, texture.sheet, sample = 1))

    private fun BoardSurface.colors(from: IntOffset, size: IntSize): List<Color> {
        val pixels = sheet.toPixelMap(from.x, from.y, size.width, size.height)
        return (0 until size.height step 4).flatMap { y -> (0 until size.width step 4).map { x -> pixels[x, y] } }
    }

    private fun average(colors: List<Color>) = colors.map { it.convert(ColorSpaces.LinearSrgb) }.let { all ->
        Color(all.map { it.red }.average().toFloat(), all.map { it.green }.average().toFloat(), all.map { it.blue }.average().toFloat(), 1f, ColorSpaces.LinearSrgb)
    }

    private fun distance(one: Color, other: Color): Float {
        val a = one.convert(ColorSpaces.Oklab)
        val b = other.convert(ColorSpaces.Oklab)
        return hypot(hypot(a.red - b.red, a.green - b.green), a.blue - b.blue)
    }

    @Test
    fun `there is a board of every material`() {
        assertThat(boards.map { it.texture }).containsExactlyElementsIn(BoardTexture.entries)
    }

    @Test
    fun `a board has the colours it is said to have`() {
        for (palette in boards) {
            val surface = surface(checkNotNull(palette.texture))
            for ((name, squares, color) in listOf(
                Triple("light", Square.all.filter { it.isLight }, palette.light),
                Triple("dark", Square.all.filterNot { it.isLight }, palette.dark),
            )) {
                val seen = average(squares.flatMap { surface.colors(surface.corner(it), surface.cell) })
                assertWithMessage("$name squares of ${palette.texture}").that(distance(seen, color)).isAtMost(0.025f)
            }
            assertWithMessage("frame of ${palette.texture}").that(distance(average(surface.colors(surface.strip, surface.stripSize)), palette.frame)).isAtMost(0.025f)
        }
    }

    @Test
    fun `grain, veins and reflections never make a dark square look like a light one`() {
        for (texture in BoardTexture.entries) {
            val surface = surface(texture)
            val average = Square.all.associateWith { average(surface.colors(surface.corner(it), surface.cell)).luminance() }
            val (light, dark) = Square.all.partition { it.isLight }
            assertWithMessage("$texture").that(light.minOf(average::getValue) + 0.05f).isAtLeast(1.6f * (dark.maxOf(average::getValue) + 0.05f))
            val middle = (light.map(average::getValue).average() + dark.map(average::getValue).average()) / 2
            fun wrong(squares: List<Square>, isWrong: (Float) -> Boolean) = squares.flatMap { surface.colors(surface.corner(it), surface.cell) }.let { all -> all.count { isWrong(it.luminance()) }.toFloat() / all.size }
            assertWithMessage("dark spots on light squares of $texture").that(wrong(light) { it < middle }).isAtMost(0.03f)
            assertWithMessage("light spots on dark squares of $texture").that(wrong(dark) { it > middle }).isAtMost(0.03f)
        }
    }

    @Test
    fun `every square is cut from a place of its own`() {
        for (texture in BoardTexture.entries) {
            val surface = surface(texture)
            val corners = Square.all.map(surface::corner)
            assertThat(corners.toSet()).hasSize(64)
            assertThat(corners.maxOf { it.y } + surface.cell.height).isEqualTo(surface.strip.y)
            assertThat(surface.strip.y + surface.stripSize.height).isEqualTo(surface.sheet.height)
        }
    }

    @Test
    fun `pictures are read no larger than needed, and never smaller`() {
        for ((wanted, sample) in listOf(400f to 1, 320f to 1, 161f to 1, 160f to 2, 81f to 2, 80f to 4, 40f to 8, 10f to 8)) {
            assertWithMessage("$wanted pixels").that(Sheets.sample(320, wanted)).isEqualTo(sample)
        }
        for (sample in listOf(1, 2, 4, 8)) {
            val board = BoardSurface(Sheets.get(resources, BoardTexture.GRANITE.sheet, sample))
            assertThat(board.cell).isEqualTo(IntSize(160 / sample, 160 / sample))
            assertThat(board.strip.y + board.stripSize.height).isEqualTo(board.sheet.height)
            assertThat(CarvedPieces.get(resources, CarvedView(PieceMaterial.IVORY, 3, sample)).cell).isEqualTo(IntSize(320 / sample, 608 / sample))
        }
    }
}
