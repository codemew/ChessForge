package com.chessforge.board

import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.dragAndDrop
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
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
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters

/** Plays on the real composable with each kind of input. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ChessboardTest(private val isTilted: Boolean) {

    @get:Rule val compose = createComposeRule()

    private var position by mutableStateOf(Position.START)
    private val played = mutableListOf<String>()

    private fun show(start: Position = Position.START, orientation: Side = Side.WHITE, interactive: Boolean = true) {
        position = start
        compose.setContent {
            ChessForgeTheme {
                Chessboard(position, orientation, Modifier.size(320.dp), BoardStyle(isTilted = isTilted), interactive = interactive) { move: Move ->
                    played += move.uci
                    position = position.play(move)
                }
            }
        }
    }

    private fun board() = compose.onNodeWithTag("board")
    private fun square(name: String) = compose.onNodeWithTag("square:$name", useUnmergedTree = true)

    /** The middle of a square, in the board's own coordinates. */
    private fun center(name: String): Offset =
        square(name).fetchSemanticsNode().boundsInRoot.center - board().fetchSemanticsNode().boundsInRoot.topLeft

    private fun tap(name: String) = center(name).let { point -> board().performTouchInput { click(point) } }

    private fun drag(from: String, way: List<Offset>) = center(from).let { start ->
        board().performTouchInput {
            down(start)
            way.forEach(::moveTo)
            up()
        }
    }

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
        drag("e2", listOf(center("e3"), center("e4")))
        assertThat(played).containsExactly("e2e4")
    }

    @Test
    fun `dragging off the board or to an illegal square plays nothing`() {
        show()
        drag("e2", listOf(Offset(-60f, -60f)))
        drag("e2", listOf(center("e5")))
        assertThat(played).isEmpty()
        square("e2").assertIsSelected()
    }

    @Test
    fun `a mouse can click and drag`() {
        show()
        val (e2, e4, e5, e7) = listOf("e2", "e4", "e5", "e7").map(::center)
        board().performMouseInput { click(e2); click(e4) }
        board().performMouseInput { dragAndDrop(e7, e5) }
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
        // The next move is made on the next position.
        square("e7").performSemanticsAction(SemanticsActions.OnClick)
        square("e5").performSemanticsAction(SemanticsActions.OnClick)
        assertThat(played).containsExactly("b1c3", "e7e5").inOrder()
    }

    @Test
    fun `a board can be played on without showing or telling where the pieces are`() {
        position = Position.START
        compose.setContent {
            ChessForgeTheme {
                Chessboard(position, Side.WHITE, Modifier.size(320.dp), BoardStyle(isTilted = isTilted), interactive = true, seen = emptyMap()) {
                    played += it.uci
                    position = position.play(it)
                }
            }
        }
        square("g1").assertContentDescriptionEquals("g1, empty")
        tap("g1")
        square("f3").assert(hasStateDescription("legal move").not())
        tap("f3")
        square("e7").performSemanticsAction(SemanticsActions.OnClick)
        square("e5").performSemanticsAction(SemanticsActions.OnClick)
        assertThat(played).containsExactly("g1f3", "e7e5").inOrder()
    }

    @Test
    fun `squares can be pointed at instead of playing, one position after the other`() {
        val touched = mutableListOf<String>()
        var meant by mutableStateOf(setOf(Square.parse("e4"), Square.parse("e8")))
        position = Position.START
        compose.setContent {
            ChessForgeTheme {
                Chessboard(
                    position, Side.WHITE, Modifier.size(320.dp), BoardStyle(isTilted = isTilted), interactive = true,
                    touch = BoardTouch(meant) { touched += "$it" },
                ) { played += it.uci }
            }
        }
        for (name in listOf("e2", "e4", "e8")) tap(name)
        square("a1").performSemanticsAction(SemanticsActions.OnClick)
        board().requestFocus()
        board().performKeyInput { pressKey(Key.Enter) }
        assertThat(touched).containsExactly("e2", "e4", "e8", "a1", "e4").inOrder()

        touched.clear()
        position = Fen.parse("4k3/8/8/8/8/8/8/4K3 w - - 0 1")
        meant = setOf(Square.parse("e1"))
        compose.waitForIdle()
        tap("e1")
        tap("d1")
        assertThat(touched).containsExactly("e1", "d1").inOrder()
        assertThat(played).isEmpty()
    }

    @Test
    fun `the board plays the same when turned around`() {
        show(Position.START.play(Move.parseUci("e2e4")), Side.BLACK)
        tap("e7")
        tap("e5")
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
                Chessboard(Position.START, Side.WHITE, Modifier.size(320.dp), BoardStyle(isTilted = isTilted), marks = marks, interactive = true)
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
            ChessForgeTheme { Chessboard(Position.START, Side.WHITE, Modifier.size(320.dp), BoardStyle(isTilted = isTilted), marks = marks) {} }
        }
        val plain = look()
        marks = BoardMarks(
            rings = mapOf(Square.parse("e2") to BoardMarks.Mark.FOCUS),
            arrows = mapOf(Move.parseUci("d2d4") to BoardMarks.Mark.GOOD),
        )
        compose.waitForIdle()
        square("e2").assert(hasStateDescription("pointed out"))
        val marked = look()
        // The arrow crosses d3 but not c3.
        assertThat(marked("d3")).isNotEqualTo(plain("d3"))
        assertThat(marked("c3")).isEqualTo(plain("c3"))
    }

    /** What the board looks like in the middle of a square, or a little beside it. */
    private fun look(): (String) -> Color {
        repeat(20) {
            val image = board().captureToImage().toPixelMap()
            val colors = { name: String -> center(name).let { image[it.x.toInt(), it.y.toInt()] } }
            // Once, on a slow machine, the picture showed nothing but the window behind the board. On a board a1 and h1 differ.
            if (listOf("a1", "h1", "c3", "d3").map(colors).distinct().size > 1) return colors
            Thread.sleep(100)
        }
        error("The board is not drawn\n" + diagnose())
    }

    private fun diagnose(): String = buildString {
        fun blank(): Boolean {
            val image = board().captureToImage().toPixelMap()
            return listOf("a1", "h1", "c3", "d3").map { name -> center(name).let { image[it.x.toInt(), it.y.toInt()] } }.distinct().size == 1
        }
        val view = (board().fetchSemanticsNode().root as androidx.compose.ui.platform.ViewRootForTest).view
        fun chain() = generateSequence<android.view.View>(view) { it.parent as? android.view.View }.joinToString(" < ") {
            "${it.javaClass.simpleName} ${it.width}x${it.height} a=${it.alpha} v=${it.visibility} dirty=${it.isDirty} hw=${it.isHardwareAccelerated} att=${it.isAttachedToWindow} lr=${it.isLayoutRequested}"
        }
        appendLine(chain())
        appendLine("bounds ${board().fetchSemanticsNode().boundsInRoot} a1 ${center("a1")} sdk ${android.os.Build.VERSION.SDK_INT}")
        val memory = Runtime.getRuntime()
        appendLine("heap used ${(memory.totalMemory() - memory.freeMemory()) shr 20} of ${memory.maxMemory() shr 20} MB, cores ${memory.availableProcessors()}, java ${System.getProperty("java.vendor")} ${System.getProperty("java.version")}")
        fun after(what: String, action: () -> Unit) { action(); appendLine("after $what: ${if (blank()) "blank" else "drawn"}") }
        after("nothing") {}
        after("a second of the clock") { compose.mainClock.advanceTimeBy(1_000) }
        after("invalidate") { compose.runOnUiThread { view.invalidate() } }
        after("a new layout") { compose.runOnUiThread { view.requestLayout() } }
        after("invalidating all") { compose.runOnUiThread { generateSequence<android.view.View>(view) { it.parent as? android.view.View }.forEach { it.invalidate() } } }
        after("gc") { System.gc(); Thread.sleep(300) }
        val bitmap = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(android.graphics.Canvas(bitmap)) }
        val seen = mutableMapOf<Int, Int>()
        for (x in 0 until bitmap.width step 7) for (y in 0 until bitmap.height step 7) seen.merge(bitmap.getPixel(x, y), 1, Int::plus)
        appendLine("drawn by hand: ${seen.entries.sortedByDescending { it.value }.take(5).joinToString { Integer.toHexString(it.key) + " " + it.value }}")
        val shot = board().captureToImage().toPixelMap()
        val colors = mutableMapOf<Int, Int>()
        for (x in 0 until shot.width step 7) for (y in 0 until shot.height step 7) colors.merge(shot.buffer[shot.bufferOffset + y * shot.stride + x], 1, Int::plus)
        appendLine("picture ${shot.width}x${shot.height}: ${colors.entries.sortedByDescending { it.value }.take(5).joinToString { Integer.toHexString(it.key) + " " + it.value }}")
    }

    @Test
    fun `a mouse held over a piece shows where it can go`() {
        show()
        val plain = look()
        val (e2, e5) = listOf("e2", "e5").map(::center)
        board().performMouseInput { moveTo(e2) }
        val hovered = look()
        // On the third rank a pawn may stand before the mark.
        assertThat(hovered("e4")).isNotEqualTo(plain("e4"))
        assertThat(hovered("d4")).isEqualTo(plain("d4"))
        square("e4").assert(!hasStateDescription("legal move"))
        // Somewhere else, and nothing is left of it.
        board().performMouseInput { moveTo(e5) }
        assertThat(look()("e4")).isEqualTo(plain("e4"))
        assertThat(played).isEmpty()
    }

    @Test
    fun `the right mouse button draws arrows and rings, which go with the next touch`() {
        show()
        val plain = look()
        val (d3, d5, e5) = listOf("d3", "d5", "e5").map(::center)
        fun draw(from: Offset, to: Offset) = board().performMouseInput {
            moveTo(from)
            press(MouseButton.Secondary)
            moveTo(to)
            release(MouseButton.Secondary)
        }
        draw(d3, d5)
        assertThat(played).isEmpty()
        val drawn = look()
        assertThat(drawn("d4")).isNotEqualTo(plain("d4"))
        assertThat(drawn("e4")).isEqualTo(plain("e4"))
        // The same once more takes it away, and nothing was picked up on the way.
        draw(d3, d5)
        board().performMouseInput { moveTo(e5) }
        assertThat(look()("d4")).isEqualTo(plain("d4"))
        draw(d3, d5)
        assertThat(look()("d4")).isNotEqualTo(plain("d4"))
        tap("e5")
        assertThat(look()("d4")).isEqualTo(plain("d4"))
        draw(center("e2"), center("e4"))
        assertThat(played).isEmpty()
        tap("e2")
        tap("e4")
        assertThat(played).containsExactly("e2e4")
    }

    @Test
    fun `a pen plays with its tip, shows moves from above and draws while its button is held`() {
        lateinit var screen: View
        position = Position.START
        compose.setContent {
            screen = LocalView.current
            ChessForgeTheme { Chessboard(position, Side.WHITE, Modifier.size(320.dp), BoardStyle(isTilted = isTilted), interactive = true) { move -> played += move.uci } }
        }
        val plain = look()
        val corner = board().fetchSemanticsNode().boundsInRoot.topLeft
        var time = 1_000L
        fun pen(action: Int, name: String, buttons: Int = 0) {
            val at = center(name) + corner
            time += 20
            val properties = arrayOf(MotionEvent.PointerProperties().apply { id = 0; toolType = MotionEvent.TOOL_TYPE_STYLUS })
            val place = arrayOf(MotionEvent.PointerCoords().apply { x = at.x; y = at.y; pressure = 1f; size = 1f })
            val event = MotionEvent.obtain(1_000, time, action, 1, properties, place, 0, buttons, 1f, 1f, 0, 0, InputDevice.SOURCE_STYLUS, 0)
            val isHovering = action in setOf(MotionEvent.ACTION_HOVER_ENTER, MotionEvent.ACTION_HOVER_MOVE, MotionEvent.ACTION_HOVER_EXIT)
            compose.runOnUiThread { if (isHovering) screen.dispatchGenericMotionEvent(event) else screen.dispatchTouchEvent(event) }
            compose.waitForIdle()
        }
        pen(MotionEvent.ACTION_HOVER_ENTER, "e2")
        pen(MotionEvent.ACTION_HOVER_MOVE, "e2")
        assertThat(look()("e4")).isNotEqualTo(plain("e4"))
        pen(MotionEvent.ACTION_HOVER_EXIT, "e2")

        pen(MotionEvent.ACTION_DOWN, "d3", MotionEvent.BUTTON_STYLUS_PRIMARY)
        pen(MotionEvent.ACTION_MOVE, "d5", MotionEvent.BUTTON_STYLUS_PRIMARY)
        pen(MotionEvent.ACTION_UP, "d5")
        assertThat(look()("d4")).isNotEqualTo(plain("d4"))

        pen(MotionEvent.ACTION_DOWN, "e2")
        pen(MotionEvent.ACTION_MOVE, "e3")
        pen(MotionEvent.ACTION_MOVE, "e4")
        pen(MotionEvent.ACTION_UP, "e4")
        assertThat(played).containsExactly("e2e4")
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

    companion object {
        @JvmStatic
        @Parameters(name = "tilted: {0}")
        fun views() = listOf(false, true)
    }
}
