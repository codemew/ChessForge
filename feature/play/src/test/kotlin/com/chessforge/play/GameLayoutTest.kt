package com.chessforge.play

import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class GameLayoutTest {

    private fun layout(width: Int, height: Int, hinge: Hinge? = null) = chooseGameLayout(width.dp, height.dp, hinge)

    @Test
    fun `phones held upright stack and give the board the full width`() {
        val tall = layout(411, 866) as GameLayout.Stacked
        assertThat(tall.board).isEqualTo(411.dp)
        assertThat(tall.scoreSheet).isTrue()
        val short = layout(360, 592) as GameLayout.Stacked
        assertThat(short.scoreSheet).isFalse()
    }

    @Test
    fun `phones held sideways get one panel, never two`() {
        assertThat(layout(914, 387)).isInstanceOf(GameLayout.SideBySide::class.java)
    }

    @Test
    fun `large landscape windows put the board in the middle`() {
        assertThat(layout(1280, 776)).isInstanceOf(GameLayout.ThreePane::class.java)
        assertThat(layout(1600, 876)).isInstanceOf(GameLayout.ThreePane::class.java)
    }

    @Test
    fun `4 to 3 tablets and unfolded devices keep one panel beside a large board`() {
        assertThat(layout(1024, 744)).isInstanceOf(GameLayout.SideBySide::class.java)
        val unfolded = layout(832, 710) as GameLayout.SideBySide
        assertThat(unfolded.board).isAtLeast(540.dp)
    }

    @Test
    fun `half-open postures keep everything off the fold`() {
        val book = layout(832, 710, Hinge(isVertical = true, 410.dp, 422.dp)) as GameLayout.Book
        assertThat(book.board).isAtMost(410.dp)
        val tabletop = layout(710, 832, Hinge(isVertical = false, 410.dp, 422.dp)) as GameLayout.Tabletop
        assertThat(tabletop.board).isAtMost(410.dp)
    }

    @Test
    fun `a fold with no room beside it is ignored`() {
        assertThat(layout(411, 866, Hinge(isVertical = true, 200.dp, 210.dp))).isInstanceOf(GameLayout.Stacked::class.java)
    }

    @Test
    fun `tiny windows scroll around a board that still fits`() {
        assertThat(layout(320, 320)).isEqualTo(GameLayout.Scrolling(320.dp))
    }

    /** Any size a window manager can produce must yield a board and panels that fit inside it. */
    @Test
    fun `every window size gets a layout that fits`() {
        for (width in 200..2_000 step 13) for (height in 200..2_000 step 17) {
            val layout = layout(width, height)
            val message = assertWithMessage("$width x $height gives $layout")
            message.that(layout.board).isAtMost(width.dp)
            message.that(layout.board).isAtMost(height.dp)
            when (layout) {
                is GameLayout.SideBySide -> {
                    message.that(layout.panel).isAtLeast(GameMetrics.MinPanel)
                    message.that(layout.board + layout.panel + GameMetrics.Gutter * 3).isAtMost(width.dp)
                }
                is GameLayout.ThreePane -> {
                    message.that(layout.panel).isAtLeast(GameMetrics.MinPanel)
                    message.that(layout.board + layout.panel * 2 + GameMetrics.Gutter * 4).isAtMost(width.dp)
                }
                is GameLayout.Stacked -> message.that(layout.board + GameMetrics.StackedChrome).isAtMost(height.dp)
                else -> Unit
            }
        }
    }

    @Test
    fun `growing a window never shrinks the board`() {
        for (height in listOf(400, 700, 900, 1_300)) {
            val boards = (300..2_000 step 5).map { layout(it, height) }.filter { it !is GameLayout.Scrolling }.map { it.board }
            assertThat(boards).isInOrder()
        }
    }
}
