package com.chessforge.board

import android.content.Context
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Fen
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class PieceShadowsTest {

    @get:Rule val compose = createComposeRule()

    /** How dark the patch is at a point, given in squares from the middle of the foot. */
    private fun Patch.at(x: Float, y: Float): Float {
        val pixels = picture.toPixelMap()
        val (across, down) = (foot.x + x) / size.width to (foot.y + y) / size.height
        return if (across !in 0f..<1f || down !in 0f..<1f) 0f else pixels[(across * pixels.width).toInt(), (down * pixels.height).toInt()].alpha
    }

    @Test
    fun `a shadow falls to the right, is darkest at the foot, and reaches further from a taller piece`() {
        fun reach(type: PieceType) = (0..107).last { PieceShadows.under(type).at(it / 100f, 0f) > 0.05f }
        for (type in PieceType.entries) {
            val shadow = PieceShadows.under(type)
            assertWithMessage("$type, under its foot").that(shadow.at(0f, 0f)).isGreaterThan(0.7f)
            assertWithMessage("$type, to the left").that(shadow.at(-0.48f, 0f)).isLessThan(0.1f)
            assertWithMessage("$type, to the right").that(shadow.at(0.48f, 0f)).isGreaterThan(0.15f)
            // It hangs together, from the foot to the head.
            val along = (0..reach(type)).map { shadow.at(it / 100f, 0f) }
            assertWithMessage("$type, on its way").that(along.zipWithNext().all { (near, far) -> far <= near + 0.06f }).isTrue()
        }
        assertThat(listOf(PieceType.PAWN, PieceType.ROOK, PieceType.BISHOP, PieceType.KING).map(::reach)).isInStrictOrder()
    }

    @Test
    fun `no shadow ends at the edge of its picture`() {
        for (patch in PieceType.entries.flatMap { listOf(PieceShadows.under(it), PieceShadows.below(it)) } + PieceShadows.ring) {
            val pixels = patch.picture.toPixelMap()
            val (right, bottom) = pixels.width - 1 to pixels.height - 1
            val edge = (0..right).flatMap { listOf(it to 0, it to bottom) } + (0..bottom).flatMap { listOf(0 to it, right to it) }
            for ((x, y) in edge) assertThat(pixels[x, y].alpha).isAtMost(0.02f)
        }
    }

    /** A piece that seems to float is what this is all about. */
    @Test
    @Config(qualifiers = "w900dp-h900dp-mdpi")
    fun `the board is darker close to a foot than further away, on every board and from any angle`() {
        val square = Square.parse("d4")
        for ((palette, angle) in listOf(BoardPalette.Boxwood to 57f, BoardPalette.Tournament to 40f, BoardPalette.Ocean to 75f, BoardPalette.Midnight to 57f)) {
            val view = TiltedView.fitting(800, 800, Side.WHITE, angle)
            // Read in advance. The board would still show the pieces of the angle before while it reads those of this one.
            CarvedPieces.get(ApplicationProvider.getApplicationContext<Context>().resources, CarvedPieces.view(PieceMaterial.IVORY, view.eye, view.flat.squareSize * TableArtist.PIECE_SIZE))
            val corner = Offset((800 - view.size.width) / 2f, (800 - view.size.height) / 2f)
            fun light(pixels: PixelMap, away: Offset): Float {
                val point = corner + view.toScreen(view.flat.center(square) + away * view.flat.squareSize.toFloat())
                return pixels[point.x.toInt(), point.y.toInt()].luminance()
            }
            val (empty, stood) = listOf("4k3/8/8/8/8/8/8/4K3 w - - 0 1", "4k3/8/8/8/3P4/8/8/4K3 w - - 0 1").map { fen -> picture(BoardStyle(palette, isTilted = true, angle = angle), fen) }
            fun lost(away: Offset) = 1 - light(stood, away) / light(empty, away)
            val near = lost(Offset(0f, 0.36f))
            assertWithMessage("in front of the foot on $palette from $angle").that(near).isGreaterThan(0.1f)
            assertWithMessage("in the shadow").that(lost(Offset(0.42f, 0.05f))).isGreaterThan(near)
            assertWithMessage("two squares away").that(lost(Offset(1.5f, 0f))).isWithin(0.01f).of(0f)
        }
    }

    private var shown by mutableStateOf<Pair<BoardStyle, String>?>(null)

    private fun picture(style: BoardStyle, fen: String): PixelMap {
        if (shown == null) {
            shown = style to fen
            compose.setContent { shown?.let { (style, fen) -> BoardDiagram(Fen.parse(fen), Side.WHITE, null, Modifier.size(800.dp), style) } }
        }
        shown = style to fen
        return compose.onRoot().captureToImage().toPixelMap()
    }
}
