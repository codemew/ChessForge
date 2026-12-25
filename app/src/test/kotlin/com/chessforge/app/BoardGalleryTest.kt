package com.chessforge.app

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardMarks
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.board.Chessboard
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.data.BoardColors
import com.chessforge.data.Settings
import com.chessforge.design.ChessForgeTheme
import com.chessforge.settings.toBoardStyle
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Draws every board with a last move, a chosen piece, its targets, a check and marks, for someone to look at. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1400dp-h1130dp-land-mdpi")
class BoardGalleryTest {

    @get:Rule val compose = createComposeRule()

    @OptIn(ExperimentalLayoutApi::class)
    @Test
    fun `every board can be drawn`() {
        val position = Fen.parse("r1b1k2r/pp1p1ppp/2n1p3/8/1b1NP2q/2N5/PPP2PPP/R1BQKB1R w KQkq - 0 1")
        compose.setContent {
            ChessForgeTheme(darkTheme = true) {
                FlowRow(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(12.dp),
                    Arrangement.spacedBy(14.dp),
                    Arrangement.spacedBy(8.dp),
                ) {
                    for (board in BoardColors.entries - BoardColors.CUSTOM) Column {
                        Text(board.name, color = MaterialTheme.colorScheme.onBackground)
                        Chessboard(
                            position,
                            Side.WHITE,
                            Modifier.size(330.dp),
                            Settings(boardColors = board).toBoardStyle(),
                            lastMove = Move.parseUci("d8h4"),
                            marks = BoardMarks(
                                rings = mapOf(Square.parse("c3") to Mark.DANGER, Square.parse("e4") to Mark.FOCUS, Square.parse("c6") to Mark.GOOD),
                                arrows = mapOf(Move.parseUci("b4c3") to Mark.DANGER, Move.parseUci("f1b5") to Mark.GOOD),
                            ),
                            interactive = true,
                        )
                    }
                }
            }
        }
        // The knight on d4.
        for (index in 0 until compose.onAllNodesWithTag("board").fetchSemanticsNodes().size) {
            compose.onAllNodesWithTag("board")[index].performTouchInput { click(percentOffset(3.5f / 8, 4.5f / 8)) }
        }
        compose.waitForIdle()
        compose.onAllNodes(hasContentDescription("d4, white knight") and isSelected())
            .assertCountEquals(BoardColors.entries.size - 1)
        val file = File("build/screenshots/boards.png")
        file.parentFile!!.mkdirs()
        file.outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
