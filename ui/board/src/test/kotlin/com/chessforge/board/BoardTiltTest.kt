package com.chessforge.board

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.design.ChessForgeTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The player tilts the board on the table. */
@RunWith(RobolectricTestRunner::class)
class BoardTiltTest {

    @get:Rule val compose = createComposeRule()

    private var kept by mutableStateOf(57)
    private val saved = mutableListOf<Int>()
    private val tilt = BoardTilt { saved += it }
    private val played = mutableListOf<Move>()
    private var isTilted by mutableStateOf(true)
    private val board get() = compose.onNodeWithTag("board")

    private fun show() {
        tilt.keeps(kept)
        compose.setContent {
            ChessForgeTheme {
                CompositionLocalProvider(LocalBoardTilt provides tilt, LocalBoardStyle provides BoardStyle(isTilted = isTilted, angle = kept.toFloat())) {
                    Column {
                        Chessboard(Position.START, Side.WHITE, Modifier.size(320.dp), LocalBoardStyle.current, interactive = true) { played += it }
                        AngleSlider()
                    }
                }
            }
        }
    }

    /** How high the board is for its width. */
    private fun shape(): Float = board.getUnclippedBoundsInRoot().run { height / width }

    private fun center(name: String): Offset {
        val corner = board.fetchSemanticsNode().boundsInRoot.topLeft
        return compose.onNodeWithTag("square:$name", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center - corner
    }

    /** Puts one finger on [one] and the other on [other], and moves them in five steps by [oneWay] and [otherWay] dp. */
    private fun drag(one: String, other: String, oneWay: Float, otherWay: Float, lift: Boolean = true) {
        val (first, second) = center(one) to center(other)
        board.performTouchInput {
            down(0, first)
            down(1, second)
            for (step in 1..5) {
                updatePointerTo(0, first + Offset(0f, oneWay * density * step / 5))
                updatePointerTo(1, second + Offset(0f, otherWay * density * step / 5))
                move()
            }
            if (lift) {
                up(0)
                up(1)
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `two fingers going up lower the eye at once, and the angle is kept when they let go`() {
        show()
        val before = shape()
        drag("c4", "f4", -60f, -60f, lift = false)
        assertThat(tilt.trial).isWithin(1.5f).of(47f)
        assertThat(shape()).isLessThan(before - 0.05f)
        assertThat(saved).isEmpty()
        board.performTouchInput { up(0); up(1) }
        compose.waitForIdle()
        assertThat(saved.single()).isIn(46..48)
        // Until it has been kept, the board stays as it was let go.
        val chosen = shape()
        kept = saved.single()
        compose.runOnIdle { tilt.keeps(kept) }
        assertThat(tilt.trial).isNull()
        assertThat(shape()).isWithin(0.02f).of(chosen)
        assertThat(played).isEmpty()
    }

    @Test
    fun `it goes no further than there are pictures of the pieces`() {
        show()
        drag("c6", "f6", -400f, -400f)
        drag("c6", "f6", 400f, 400f)
        assertThat(saved).containsExactly(40, 75).inOrder()
    }

    @Test
    fun `a piece under one of the fingers stays where it is and is not selected`() {
        show()
        drag("e2", "c4", -80f, -80f)
        assertThat(saved).hasSize(1)
        assertThat(played).isEmpty()
        // A touch on e4 would otherwise play the pawn there.
        board.performTouchInput { click(center("e4")) }
        compose.waitForIdle()
        assertThat(played).isEmpty()
    }

    @Test
    fun `a second finger that rests or goes another way does not tilt the board, nor disturb a move`() {
        show()
        val way = (center("e4").y - center("e2").y) / compose.density.density
        drag("e2", "a5", way, 0f)
        assertThat(played.map { it.uci }).containsExactly("e2e4")
        drag("c4", "f4", 50f, -50f)
        assertThat(tilt.trial).isNull()
        assertThat(saved).isEmpty()
    }

    @Test
    fun `a flat board is not tilted`() {
        isTilted = false
        show()
        drag("c4", "f4", -60f, -60f)
        assertThat(tilt.trial).isNull()
        assertThat(saved).isEmpty()
    }

    @Test
    fun `the slider says where the eye is, and does the same`() {
        show()
        val slider = compose.onNodeWithContentDescription("Angle of view")
        assertThat(slider.fetchSemanticsNode().config[SemanticsProperties.StateDescription]).isEqualTo("57 degrees")
        val before = shape()
        slider.performSemanticsAction(SemanticsActions.SetProgress) { it(70f) }
        compose.waitForIdle()
        assertThat(shape()).isGreaterThan(before)
        assertThat(saved).containsExactly(70)
        assertThat(slider.fetchSemanticsNode().config[SemanticsProperties.StateDescription]).isEqualTo("70 degrees")
    }

    @Test
    fun `the slider stays under the finger to the end, however slowly the board follows`() {
        show()
        val slider = compose.onNodeWithContentDescription("Angle of view")
        val width = slider.fetchSemanticsNode().size.width
        // At every step the board is drawn anew.
        slider.performTouchInput { down(Offset(width * 0.1f, centerY)) }
        for (step in 1..16) {
            slider.performTouchInput { moveTo(Offset(width * (0.1f + 0.05f * step), centerY)) }
            compose.waitForIdle()
        }
        slider.performTouchInput { up() }
        compose.waitForIdle()
        assertThat(saved.single()).isIn(70..73)
        // And all at once, as on a slow phone.
        kept = saved.single()
        compose.runOnIdle { tilt.keeps(kept) }
        slider.performTouchInput { swipe(Offset(width * 0.9f, centerY), Offset(width * 0.3f, centerY), 1_500) }
        compose.waitForIdle()
        assertThat(saved.last()).isIn(49..52)
        assertThat(saved).hasSize(2)
    }

    @Test
    fun `an angle that comes to the same leaves nothing behind`() {
        show()
        compose.runOnIdle {
            tilt.change(57.2f)
            tilt.finish()
        }
        assertThat(tilt.trial).isNull()
        assertThat(saved).isEmpty()
    }
}
