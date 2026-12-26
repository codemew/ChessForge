package com.chessforge.board

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.ChessForgeTheme
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File

@RunWith(AndroidJUnit4::class)
class TiltedBoardTest {

    @get:Rule val compose = createComposeRule()

    private val view = TiltedView.fitting(900, 900, Side.WHITE)

    @Test
    fun `every square is found where it is drawn`() {
        for (square in Square.all) {
            assertWithMessage("$square").that(view.squareAt(view.center(square))).isEqualTo(square)
            val point = view.flat.center(square) + Offset(9f, -7f)
            val back = view.toBoard(view.toScreen(point))
            assertThat((back - point).getDistance()).isLessThan(0.05f)
            assertThat((view.matrix.map(point) - view.toScreen(point)).getDistance()).isLessThan(0.05f)
        }
    }

    @Test
    fun `the whole board and the tallest piece at the back are in the picture`() {
        val board = view.flat.boardSize.toFloat()
        for (corner in listOf(Offset(-view.frame, board + view.frame), Offset(board + view.frame, board + view.frame), Offset(-view.frame, -view.frame))) {
            val point = view.toScreen(corner)
            assertThat(point.x).isAtLeast(0f)
            assertThat(point.x).isAtMost(view.size.width.toFloat())
            assertThat(point.y + view.thickness).isAtMost(view.size.height.toFloat())
        }
        val king = Square.parse("e8")
        val height = com.chessforge.chess.PieceType.KING.tallness * view.flat.squareSize * view.scaleAt(view.flat.center(king).y) * 1.04f
        assertThat(view.center(king).y - height).isAtLeast(0f)
        assertThat(view.size.height.toFloat() / view.size.width).isWithin(0.01f).of(TiltedView.ASPECT)
    }

    @Test
    fun `touching the head of a tall piece means that piece, unless the square behind it is wanted`() {
        val start = Position.START
        // The king's head is in front of the pawn's square, a king alone in front of an empty square is not mistaken.
        val alone = Fen.parse("4k3/8/8/8/8/8/8/4K3 w - - 0 1")
        val head = view.center(Square.parse("e1")) - Offset(0f, view.flat.squareSize * 1.15f)
        assertThat(view.squareAt(head)).isEqualTo(Square.parse("e2"))
        assertThat(view.pick(head, alone.pieces) { it == Square.parse("e1") }).isEqualTo(Square.parse("e1"))
        assertThat(view.pick(head, alone.pieces) { it == Square.parse("e2") }).isEqualTo(Square.parse("e2"))
        assertThat(view.pick(head, start.pieces) { start.pieceAt(it)?.side == Side.WHITE }).isEqualTo(Square.parse("e2"))
        assertThat(view.pick(Offset(2f, 2f), start.pieces) { true }).isNull()
    }

    @Test
    @Config(qualifiers = "w1500dp-h1300dp-land-mdpi")
    fun `pictures of the boards`() {
        val position = Fen.parse("r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4")
        var shown by mutableStateOf(position)
        val capture = Move.parseUci("h5f7")
        val marks = BoardMarks(mapOf(Square.parse("f7") to BoardMarks.Mark.FOCUS), mapOf(Move.parseUci("c4f7") to BoardMarks.Mark.GOOD))
        compose.setContent {
            ChessForgeTheme(darkTheme = false) {
                Column(Modifier.background(Color(0xFFEDF0FB))) {
                    for (row in (BoardPalette.Varied + BoardPalette.Midnight).chunked(3)) {
                        Row {
                            for (palette in row) {
                                val style = BoardStyle(palette, isTilted = true)
                                Chessboard(shown, Side.WHITE, Modifier.size(500.dp, 430.dp), style, Move.parseUci("g8f6"), if (palette == BoardPalette.Ocean) marks else BoardMarks.None, true)
                            }
                        }
                    }
                }
            }
        }
        picture("boards")
        compose.mainClock.autoAdvance = false
        shown = position.play(capture)
        repeat(17) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
        picture("boards, a capture on its way")
    }

    private fun picture(name: String) {
        val file = File("build/screenshots/$name.jpg").apply { parentFile!!.mkdirs() }
        file.outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 92, it) }
    }
}
