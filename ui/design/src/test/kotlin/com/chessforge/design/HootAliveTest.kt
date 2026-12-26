package com.chessforge.design

import android.animation.ValueAnimator
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.time.Duration
import java.util.concurrent.TimeUnit
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowChoreographer

/** Without the usual rule for tests, which holds endless animations still: here he has to move as he does on a phone. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h400dp-mdpi")
class HootAliveTest {

    private val activity = Robolectric.buildActivity(ComponentActivity::class.java)
    private var acts by mutableStateOf(listOf(Mood.WATCHING))

    private fun pass(millis: Long) = repeat((millis / 16).toInt()) { shadowOf(Looper.getMainLooper()).idleFor(16, TimeUnit.MILLISECONDS) }

    private fun picture(): Bitmap {
        val view = activity.get().window.decorView
        return Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
    }

    private fun show() {
        // One frame at a time, or an endless animation would never let go of the clock.
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
        val shown = activity.setup().get()
        shown.setContentView(ComposeView(shown).apply { setContent { ChessForgeTheme { Hoot(acts, 200.dp) } } })
        pass(200)
    }

    @Test
    fun `he moves in every mood`() {
        show()
        for (mood in Mood.entries) {
            acts = listOf(mood)
            pass(500)
            val before = picture()
            pass(400)
            assertWithMessage(mood.name).that(picture().sameAs(before)).isFalse()
        }
    }

    @Test
    fun `he keeps still where animations are switched off, and still changes his face`() {
        // What the switch in the settings of a phone comes down to.
        ValueAnimator::class.java.getMethod("setDurationScale", Float::class.javaPrimitiveType).invoke(null, 0f)
        assertThat(ValueAnimator.areAnimatorsEnabled()).isFalse()
        show()
        val before = picture()
        pass(600)
        assertThat(picture().sameAs(before)).isTrue()
        acts = listOf(Mood.SHOCKED)
        pass(100)
        assertThat(picture().sameAs(before)).isFalse()
    }
}
