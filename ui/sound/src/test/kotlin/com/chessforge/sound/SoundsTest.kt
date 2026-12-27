package com.chessforge.sound

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SoundsTest {

    @get:Rule val compose = createComposeRule()

    private val heard = mutableListOf<Sound>()
    private val sounds = Sounds { heard += it }

    private fun press(text: String): List<Sound> {
        heard.clear()
        compose.onNodeWithText(text).performClick()
        compose.waitForIdle()
        return heard.toList()
    }

    @Test
    fun `whatever is pressed can be heard, also in a dialogue, and may have a sound of its own`() {
        compose.setContent {
            WithSounds(sounds) {
                Column {
                    Text("plain", Modifier.clickable {})
                    Sounding(Sound.REMOVE) { Text("away", Modifier.clickable {}) }
                    Sounding(null) { Text("nothing special", Modifier.clickable {}) }
                    Text("off duty", Modifier.clickable(enabled = false) {})
                }
                AlertDialog({}, { TextButton({}) { Text("yes") } }, title = { Text("Sure?") })
            }
        }
        assertThat(press("yes")).containsExactly(Sound.TAP)
        assertThat(press("plain")).containsExactly(Sound.TAP)
        assertThat(press("away")).containsExactly(Sound.REMOVE)
        assertThat(press("nothing special")).containsExactly(Sound.TAP)
        assertThat(press("off duty")).isEmpty()
    }

    @Test
    fun `a switch sounds different on its way back`() {
        var isOn by mutableStateOf(false)
        compose.setContent { WithSounds(sounds) { Switching(isOn) { Text("switch", Modifier.toggleable(isOn) { isOn = it }) } } }
        assertThat(press("switch")).containsExactly(Sound.ON)
        assertThat(press("switch")).containsExactly(Sound.OFF)
    }

    @Test
    fun `only what is new is heard, and nothing that has changed again meanwhile`() {
        var occasion by mutableStateOf("there from the start")
        compose.setContent { WithSounds(sounds) { SoundOf(occasion, if (occasion == "quiet") null else Sound.RIGHT, wait = 300) } }
        compose.mainClock.advanceTimeBy(1000)
        assertThat(heard).isEmpty()
        occasion = "new"
        compose.waitForIdle()
        assertThat(heard).isEmpty()
        compose.mainClock.advanceTimeBy(400)
        assertThat(heard).containsExactly(Sound.RIGHT)
        occasion = "short"
        compose.waitForIdle()
        occasion = "quiet"
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1000)
        assertThat(heard).containsExactly(Sound.RIGHT)
    }

    @Test
    fun `turning the phone does not play the end of a game again`() {
        val restoration = StateRestorationTester(compose)
        var game by mutableStateOf("one")
        restoration.setContent { WithSounds(sounds) { SoundOnce(game, Sound.WON) } }
        compose.waitForIdle()
        assertThat(heard).containsExactly(Sound.WON)
        restoration.emulateSavedInstanceStateRestore()
        compose.waitForIdle()
        assertThat(heard).containsExactly(Sound.WON)
        game = "two"
        compose.waitForIdle()
        assertThat(heard).containsExactly(Sound.WON, Sound.WON)
    }
}
