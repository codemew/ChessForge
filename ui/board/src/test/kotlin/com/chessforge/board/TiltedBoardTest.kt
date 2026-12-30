package com.chessforge.board

import android.content.Context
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
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.ChessForgeTheme
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import kotlin.math.abs
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
class TiltedBoardTest {

    @get:Rule val compose = createComposeRule()

    private val view = TiltedView.fitting(900, 900, Side.WHITE)

    /** The usual one, the ends, and some between the angles that the pieces were rendered from. */
    private val angles = listOf(40f, 43f, 48.5f, 57f, 60f, 66f, 75f)

    private fun seenFrom(angle: Float) = TiltedView.fitting(900, 900, Side.WHITE, angle)

    @Test
    fun `every square is found where it is drawn, from any angle`() {
        for (angle in angles) for (square in Square.all) {
            val view = seenFrom(angle)
            assertWithMessage("$square from $angle").that(view.squareAt(view.center(square))).isEqualTo(square)
            val point = view.flat.center(square) + Offset(9f, -7f)
            val back = view.toBoard(view.toScreen(point))
            assertThat((back - point).getDistance()).isLessThan(0.05f)
            assertThat((view.matrix.map(point) - view.toScreen(point)).getDistance()).isLessThan(0.05f)
        }
    }

    @Test
    fun `the whole board and the tallest piece at the back are in the picture, from any angle`() {
        for (angle in angles) {
            val view = seenFrom(angle)
            val board = view.flat.boardSize.toFloat()
            for (corner in listOf(Offset(-view.frame, board + view.frame), Offset(board + view.frame, board + view.frame), Offset(-view.frame, -view.frame))) {
                val point = view.toScreen(corner)
                assertThat(point.x).isAtLeast(0f)
                assertThat(point.x).isAtMost(view.size.width.toFloat())
                assertWithMessage("far edge from $angle").that(point.y).isAtLeast(0f)
                assertThat(point.y + view.thickness).isAtMost(view.size.height.toFloat())
            }
            val king = Square.parse("e8")
            val height = PieceType.KING.tallness(view.eye) * view.flat.squareSize * view.scaleAt(view.flat.center(king).y) * TableArtist.PIECE_SIZE
            assertWithMessage("king from $angle").that(view.center(king).y - height).isAtLeast(0f)
            assertThat(view.size.height.toFloat() / view.size.width).isWithin(0.01f).of(TiltedView.aspect(angle))
        }
    }

    @Test
    fun `the lower the eye, the lower the board and the taller the pieces, and usually all is as it always was`() {
        assertThat(TiltedView.aspect(BoardStyle.USUAL_ANGLE)).isWithin(0.005f).of(0.835f)
        assertThat(CarvedPieces.eye(BoardStyle.USUAL_ANGLE)).isEqualTo(38f)
        assertThat(angles.map(TiltedView::aspect)).isInStrictOrder()
        // Never as high as a flat board, which every page has room for.
        assertThat(TiltedView.aspect(BoardStyle.Angles.endInclusive)).isLessThan(1f)
        for (type in PieceType.entries) assertThat(angles.map { -type.tallness(CarvedPieces.eye(it)) }).isInStrictOrder()
    }

    /** Where a finger finds a piece is calculated, and has to be where the piece is in its picture. */
    @Test
    fun `the pieces are as tall in their pictures as they are taken to be`() {
        val resources = ApplicationProvider.getApplicationContext<Context>().resources
        for (angle in 40..75) assertThat(abs(CarvedPieces.get(resources, CarvedPieces.view(PieceMaterial.IVORY, CarvedPieces.eye(angle.toFloat()), 40f)).eye - CarvedPieces.eye(angle.toFloat()))).isAtMost(3.6f)
        for (material in PieceMaterial.entries) for (number in 0..6) {
            val set = CarvedPieces.get(resources, CarvedView(material, number))
            val pixels = set.sheet.toPixelMap()
            val (width, height) = set.cell
            for (piece in Piece.entries) {
                val corner = set.corner(piece)
                val rows = (0 until height).filter { y -> (0 until width).any { x -> pixels[corner.x + x, corner.y + y].alpha > 0.5f } }
                val tall = (CarvedPieces.foot.y * height - rows.first()) / width
                assertWithMessage("$piece of $material from ${set.eye}").that(tall).isWithin(0.04f).of(piece.type.tallness(set.eye))
                // Small versions of the sheet mix neighbouring pixels, and no piece may get anything of another.
                assertWithMessage("$piece of $material from ${set.eye} is all in its picture").that(rows.first() >= 8 && rows.last() < height - 8).isTrue()
            }
        }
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

    @Test
    @Config(qualifiers = "w1500dp-h1300dp-land-mdpi")
    fun `pictures from every angle`() {
        val position = Fen.parse("r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4")
        compose.setContent {
            ChessForgeTheme(darkTheme = false) {
                Column(Modifier.background(Color(0xFFEDF0FB))) {
                    for (row in angles.chunked(3)) Row { for (angle in row) Chessboard(position, Side.WHITE, Modifier.size(500.dp, 430.dp), BoardStyle(BoardPalette.Varied[1], isTilted = true, angle = angle)) }
                }
            }
        }
        picture("angles")
    }

    private fun picture(name: String) {
        val file = File("build/screenshots/$name.jpg").apply { parentFile!!.mkdirs() }
        file.outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 92, it) }
    }
}
