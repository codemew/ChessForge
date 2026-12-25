package com.chessforge.board

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.click
import androidx.compose.ui.test.dragAndDrop
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.ChessForgeTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Plays on the real composable with each kind of input. */
@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
class ChessboardTest {

    @get:Rule val compose = createComposeRule()

    private var position by mutableStateOf(Position.START)
    private val played = mutableListOf<String>()

    private fun show(start: Position = Position.START, orientation: Side = Side.WHITE, interactive: Boolean = true) {
        position = start
        compose.setContent {
            ChessForgeTheme {
                Chessboard(position, orientation, Modifier.size(320.dp), interactive = interactive) { move: Move ->
                    played += move.uci
                    position = position.play(move)
                }
            }
        }
    }

    private fun board() = compose.onNodeWithTag("board")
    private fun square(name: String) = compose.onNodeWithTag("square:$name", useUnmergedTree = true)

    private fun center(name: String, size: Int, orientation: Side = Side.WHITE): Offset {
        val geometry = BoardGeometry(size / 8, orientation)
        return geometry.topLeft(Square.parse(name)) + Offset(geometry.squareSize / 2f, geometry.squareSize / 2f)
    }

    private fun tap(name: String, orientation: Side = Side.WHITE) = board().performTouchInput { click(center(name, width, orientation)) }

    @Test
    fun `tap to select shows legal moves and tap to move plays`() {
        show()
        tap("g1")
        square("g1").assertIsSelected()
        square("f3").assert(hasStateDescription("legal move"))
        tap("f3")
        assertThat(played).containsExactly("g1f3")
        square("f3").assertContentDescriptionEquals("f3, white knight")
    }

    @Test
    fun `dragging plays the move under the finger`() {
        show()
        board().performTouchInput {
            down(center("e2", width))
            moveTo(center("e3", width))
            moveTo(center("e4", width))
            up()
        }
        assertThat(played).containsExactly("e2e4")
    }

    @Test
    fun `dragging off the board or to an illegal square plays nothing`() {
        show()
        board().performTouchInput {
            down(center("e2", width)); moveTo(Offset(-60f, -60f)); up()
        }
        board().performTouchInput {
            down(center("e2", width)); moveTo(center("e5", width)); up()
        }
        assertThat(played).isEmpty()
        square("e2").assertIsSelected()
    }

    @Test
    fun `a mouse can click and drag`() {
        show()
        board().performMouseInput { click(center("e2", width)); click(center("e4", width)) }
        board().performMouseInput { dragAndDrop(center("e7", width), center("e5", width)) }
        assertThat(played).containsExactly("e2e4", "e7e5").inOrder()
    }

    @Test
    fun `the keyboard can play a move`() {
        show()
        board().requestFocus()
        // The cursor starts on e4.
        board().performKeyInput {
            pressKey(Key.DirectionDown); pressKey(Key.DirectionDown)
            pressKey(Key.Enter)
            pressKey(Key.DirectionUp); pressKey(Key.DirectionUp)
            pressKey(Key.Spacebar)
        }
        assertThat(played).containsExactly("e2e4")
    }

    @Test
    fun `screen readers can play through the squares`() {
        show()
        square("b1").assertContentDescriptionEquals("b1, white knight")
        square("b1").performSemanticsAction(SemanticsActions.OnClick)
        square("c3").performSemanticsAction(SemanticsActions.OnClick)
        assertThat(played).containsExactly("b1c3")
    }

    @Test
    fun `the board plays the same when turned around`() {
        show(Position.START.play(Move.parseUci("e2e4")), Side.BLACK)
        tap("e7", Side.BLACK)
        tap("e5", Side.BLACK)
        assertThat(played).containsExactly("e7e5")
    }

    @Test
    fun `promotion asks for a piece`() {
        show(Fen.parse("4k3/P7/8/8/8/8/8/4K3 w - - 0 1"))
        tap("a7")
        tap("a8")
        assertThat(played).isEmpty()
        compose.onNodeWithTag("promote:ROOK").performClick()
        assertThat(played).containsExactly("a7a8r")
    }

    @Test
    fun `a piece that is pointed out is also heard to be selected`() {
        compose.setContent {
            ChessForgeTheme {
                val marks = BoardMarks(rings = mapOf(Square.parse("e2") to BoardMarks.Mark.FOCUS))
                Chessboard(Position.START, Side.WHITE, Modifier.size(320.dp), marks = marks, interactive = true)
            }
        }
        square("e2").assert(hasStateDescription("pointed out"))
        tap("e2")
        square("e2").assert(hasStateDescription("selected, pointed out"))
        square("e4").assert(hasStateDescription("legal move"))
    }

    @Test
    fun `what is pointed out is drawn and can be heard`() {
        var marks by mutableStateOf(BoardMarks.None)
        compose.setContent {
            ChessForgeTheme { Chessboard(Position.START, Side.WHITE, Modifier.size(320.dp), marks = marks) {} }
        }
        fun pixels() = board().captureToImage().toPixelMap().let { image -> { x: Float, y: Float -> image[(image.width * x).toInt(), (image.height * y).toInt()] } }
        val plain = pixels()
        marks = BoardMarks(
            rings = mapOf(Square.parse("e2") to BoardMarks.Mark.FOCUS),
            arrows = mapOf(Move.parseUci("d2d4") to BoardMarks.Mark.GOOD),
        )
        compose.waitForIdle()
        square("e2").assert(hasStateDescription("pointed out"))
        val marked = pixels()
        // The middle of d3, which the arrow crosses, and the middle of c3, which it does not.
        assertThat(marked(3.5f / 8, 5.5f / 8)).isNotEqualTo(plain(3.5f / 8, 5.5f / 8))
        assertThat(marked(2.5f / 8, 5.5f / 8)).isEqualTo(plain(2.5f / 8, 5.5f / 8))
    }

    @Test
    fun `a board that is not interactive cannot be played on`() {
        show(interactive = false)
        tap("e2")
        tap("e4")
        assertThat(played).isEmpty()
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.assert(matcher: androidx.compose.ui.test.SemanticsMatcher) =
        also { assertThat(matcher.matches(it.fetchSemanticsNode())).isTrue() }
}
