package com.chessforge.board

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import com.chessforge.design.ChessForgeTheme
import com.chessforge.sound.Sound
import com.chessforge.sound.WithSounds
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The small board that shows how a piece is taken. */
@RunWith(RobolectricTestRunner::class)
class CapturePreviewTest {

    @get:Rule val compose = createComposeRule()

    private val heard = mutableListOf<Sound>()
    private var captures by mutableStateOf(CaptureStyle.AUTOMATIC)
    private val board get() = compose.onNodeWithContentDescription("Show on the board how a piece is taken")

    private fun show() {
        compose.setContent {
            ChessForgeTheme { WithSounds({ heard += it }) { CapturePreview(BoardStyle(captures = captures), Modifier.width(240.dp)) } }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    /** What is heard in the next [millis]. */
    private fun pass(millis: Long): List<Sound> {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(millis)
        compose.waitForIdle()
        return heard.toList().also { heard.clear() }
    }

    @Test
    fun `nothing moves by itself, and whatever is chosen is shown once, also the first one again`() {
        show()
        assertThat(pass(4_000)).isEmpty()
        captures = CaptureStyle.ARROW
        assertThat(pass(4_000)).containsExactly(Sound.MARK, Sound.CAPTURE).inOrder()
        assertThat(pass(4_000)).isEmpty()
        captures = CaptureStyle.AUTOMATIC
        // Five examples, one for each scene.
        assertThat(pass(15_000).count { it == Sound.CAPTURE }).isEqualTo(5)
        captures = CaptureStyle.QUICK
        assertThat(pass(4_000)).containsExactly(Sound.CAPTURE)
    }

    @Test
    fun `a tap shows it again, from the beginning`() {
        fun picture() = board.captureToImage().toPixelMap().buffer.contentHashCode()
        captures = CaptureStyle.DUEL
        show()
        val beginning = picture()
        // Without a finger: a button that has been tapped stays a little darker here, which is not what this is about.
        fun tap() = board.performSemanticsAction(SemanticsActions.OnClick)
        tap()
        assertThat(pass(4_000)).contains(Sound.CAPTURE)
        assertThat(picture()).isNotEqualTo(beginning)
        tap()
        assertThat(pass(32)).doesNotContain(Sound.CAPTURE)
        assertThat(picture()).isEqualTo(beginning)
        assertThat(pass(4_000)).contains(Sound.CAPTURE)
    }
}
