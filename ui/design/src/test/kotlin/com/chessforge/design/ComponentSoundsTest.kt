package com.chessforge.design

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.chessforge.sound.Sound
import com.chessforge.sound.WithSounds
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ComponentSoundsTest {

    @get:Rule val compose = createComposeRule()

    private val heard = mutableListOf<Sound>()

    private fun hear(act: () -> Unit): List<Sound> {
        heard.clear()
        act()
        compose.waitForIdle()
        return heard.toList()
    }

    private fun press(text: String) = hear { compose.onNodeWithText(text).performClick() }

    @Test
    fun `what can be done sounds like what it does`() {
        compose.setContent {
            ChessForgeTheme {
                WithSounds({ heard += it }) {
                    Column {
                        ScreenHeader("Lesson", "Forks", onBack = {}, backLabel = "Leave") {}
                        PrimaryButton("Play", {})
                        SecondaryButton("Look", {})
                        Pill("Today", false, {})
                        ChoiceTile("Every day", false, {})
                        ForgeCard(onClick = {}) { Text("Next lesson") }
                        // A card that leads nowhere does not change how the buttons on it sound.
                        ForgeCard { PillButton("Explore", {}) }
                        ListRow(null, "Italian Game", "e4 e5", null) {}
                    }
                }
            }
        }
        assertThat(hear { compose.onNodeWithContentDescription("Leave").performClick() }).containsExactly(Sound.BACK)
        assertThat(press("Play")).containsExactly(Sound.GO)
        assertThat(press("Look")).containsExactly(Sound.TAP)
        assertThat(press("Today")).containsExactly(Sound.CHOOSE)
        assertThat(press("Every day")).containsExactly(Sound.CHOOSE)
        assertThat(press("Next lesson")).containsExactly(Sound.PAGE)
        assertThat(press("Explore")).containsExactly(Sound.TAP)
        assertThat(press("Italian Game")).containsExactly(Sound.PAGE)
    }

    @Test
    fun `the sliding switch clicks once, whether it is tapped or pulled`() {
        var isTilted by mutableStateOf(false)
        compose.setContent { ChessForgeTheme { WithSounds({ heard += it }) { SlideSwitch("2D", "3D", isTilted, { isTilted = it }, "Board view", "") } } }
        val switch: SemanticsNodeInteraction = compose.onNodeWithContentDescription("Board view")
        assertThat(hear { switch.performClick() }).containsExactly(Sound.ON)
        assertThat(hear { switch.performClick() }).containsExactly(Sound.OFF)
        assertThat(hear { switch.performTouchInput { swipeRight() } }).containsExactly(Sound.ON)
        assertThat(hear { switch.performTouchInput { swipeLeft() } }).containsExactly(Sound.OFF)
        // Pulled against the wall nothing changes.
        assertThat(hear { switch.performTouchInput { swipeLeft() } }).isEmpty()
    }
}
