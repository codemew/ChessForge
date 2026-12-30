package com.chessforge.board

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Piece
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith

/** Whatever the pieces are made of, one has to see at a glance what stands where. */
@RunWith(AndroidJUnit4::class)
class PieceContrastTest {

    private val resources = ApplicationProvider.getApplicationContext<Context>().resources

    /**
     * The first colours met from one side of a piece inwards: the darkest and the lightest of those that hide the square, and all of
     * those through which it shines.
     */
    private class Edge(colors: List<Color>) {
        private val opaque = colors.filter { it.alpha == 1f }.map { it.luminance() }
        private val extremes = if (opaque.isEmpty()) emptyList() else listOf(opaque.min(), opaque.max())
        private val glass = colors.filter { it.alpha < 1f }

        /** A step in brightness anywhere in it is what an eye takes for the outline. */
        fun isClearOn(square: Color, brightness: Float): Boolean =
            extremes.any { contrast(it, brightness) >= CLEAR } || glass.any { contrast(it.compositeOver(square).luminance(), brightness) >= CLEAR }
    }

    /** The edges of both sides in every row but those of the foot, which stands in its own shadow. */
    private fun outline(set: CarvedSet, piece: Piece): List<Edge> {
        val corner = set.corner(piece)
        val pixels = set.sheet.toPixelMap(corner.x, corner.y, set.cell.width, set.cell.height)
        val deep = (set.cell.width * 0.03f).toInt()
        return (0 until set.cell.height * 4 / 5).flatMap { y ->
            val solid = (0 until set.cell.width).map { x -> pixels[x, y] }.filter { it.alpha > 0.25f }
            if (solid.size < deep * 2) emptyList() else listOf(Edge(solid.take(deep)), Edge(solid.takeLast(deep)))
        }
    }

    /** The share of the outline that is clearly lighter or darker than the [square] it is seen against. */
    private fun List<Edge>.clearOn(square: Color): Float {
        val brightness = square.luminance()
        return count { it.isClearOn(square, brightness) }.toFloat() / size
    }

    @Test
    fun `the outline of every piece stands out from every square, whatever it is made of`() {
        for (material in PieceMaterial.entries) for (number in 0..6) {
            val set = CarvedPieces.get(resources, CarvedView(material, number))
            for (piece in Piece.entries) {
                val outline = outline(set, piece)
                for ((board, palette) in AllBoards) for ((name, square) in listOf("light" to palette.light, "dark" to palette.dark)) {
                    assertWithMessage("$piece of $material from ${set.eye} on a $name square of the $board board").that(outline.clearOn(square)).isAtLeast(MOST)
                }
            }
        }
    }

    /** Light and dark must be told apart by their brightness alone, also by those who see no colours. */
    @Test
    fun `white is much lighter than black, whatever they are made of`() {
        for (material in PieceMaterial.entries) {
            val set = CarvedPieces.get(resources, CarvedView(material, 3))
            for (board in AllBoards.values) for (square in listOf(board.light, board.dark)) {
                val (white, black) = listOf(Piece.WHITE_KING, Piece.BLACK_KING).map { piece ->
                    val corner = set.corner(piece)
                    val pixels = set.sheet.toPixelMap(corner.x, corner.y, set.cell.width, set.cell.height)
                    val seen = (0 until set.cell.height step 4).flatMap { y -> (0 until set.cell.width step 4).map { x -> pixels[x, y] } }.filter { it.alpha > 0.25f }
                    seen.map { it.compositeOver(square).luminance() }.sorted().let { it[it.size / 2] }
                }
                assertWithMessage("$material on $square").that(contrast(white, black)).isAtLeast(APART)
                assertWithMessage("$material on $square").that(white).isGreaterThan(black)
            }
        }
    }

    private companion object {
        fun contrast(one: Float, other: Float) = (maxOf(one, other) + 0.05f) / (minOf(one, other) + 0.05f)

        /** Contrast ratios as the guidelines for accessible pages count them. */
        const val CLEAR = 1.5f
        const val APART = 2.5f

        /** The rest are spots where a light mirrors itself, or where a thin edge lies across the row. */
        const val MOST = 0.95f
    }
}
