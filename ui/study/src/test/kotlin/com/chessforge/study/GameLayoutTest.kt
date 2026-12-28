package com.chessforge.study

import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class GameLayoutTest {

    /** The height of a board leaning back for its width. */
    private val leaning = 0.835f

    private fun layout(width: Int, height: Int, hinge: Hinge? = null, aspect: Float = 1f) = chooseGameLayout(width.dp, height.dp, hinge, aspect)

    @Test
    fun `phones held upright stack and give the board the full width`() {
        for (aspect in listOf(1f, leaning)) {
            assertThat(layout(411, 866, aspect = aspect)).isEqualTo(GameLayout.Stacked(411.dp))
            assertThat(layout(360, 740, aspect = aspect)).isEqualTo(GameLayout.Stacked(360.dp))
        }
        assertThat(layout(360, 592)).isInstanceOf(GameLayout.Stacked::class.java)
    }

    @Test
    fun `wide windows put the board on the left and the rest beside it`() {
        for ((width, height) in listOf(914 to 387, 1280 to 776, 1600 to 876)) for (aspect in listOf(1f, leaning)) {
            assertThat(layout(width, height, aspect = aspect)).isInstanceOf(GameLayout.SideBySide::class.java)
        }
    }

    @Test
    fun `4 to 3 tablets and unfolded devices keep one panel beside a large board`() {
        assertThat(layout(1024, 744)).isInstanceOf(GameLayout.SideBySide::class.java)
        val unfolded = layout(832, 710) as GameLayout.SideBySide
        assertThat(unfolded.board).isAtLeast(500.dp)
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
        // Tilted as far as it goes either way, the board on the table is between 0.67 and 0.95 times as high as it is wide.
        for (aspect in listOf(1f, 0.95f, leaning, 0.67f)) for (width in 200..2_000 step 13) for (height in 200..2_000 step 17) {
            val layout = layout(width, height, aspect = aspect)
            val message = assertWithMessage("$width x $height gives $layout")
            message.that(layout.board).isAtMost(width.dp)
            message.that(layout.board * aspect).isAtMost(height.dp + 0.01.dp)
            when (layout) {
                is GameLayout.SideBySide -> {
                    message.that(layout.panel).isAtLeast(GameMetrics.MinPanel)
                    message.that(layout.board + layout.panel + GameMetrics.Gutter * 3).isAtMost(width.dp + 0.01.dp)
                }
                is GameLayout.Stacked -> message.that(layout.board * aspect + GameMetrics.StackedChrome + GameMetrics.MoveRow).isAtMost(height.dp + 0.01.dp)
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
