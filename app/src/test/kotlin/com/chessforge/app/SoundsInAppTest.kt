package com.chessforge.app

import android.content.Intent
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.SoundPool
import android.os.Looper
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.data.CaptureAnimation
import com.chessforge.data.HootStyle
import com.chessforge.data.Settings
import com.chessforge.data.SoundMode
import com.chessforge.data.TalkingPace
import com.chessforge.sound.R
import com.google.common.truth.Truth.assertThat
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSoundPool
import org.robolectric.util.ReflectionHelpers

/** The sounds of the app as Android is asked to play them. */
@RunWith(AndroidJUnit4::class)
@Config(application = TestApplication::class, qualifiers = "w411dp-h914dp-port-xhdpi")
class SoundsInAppTest {

    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private val app get() = ApplicationProvider.getApplicationContext<TestApplication>()
    private val settings get() = runBlocking { app.container.settings.settings.first() }

    /** Looks at what has been played from where it is played, as the list grows there while the test runs. */
    private fun <T> played(pool: String = "pool", look: ShadowSoundPool.() -> T): T {
        val sounds = app.container.sounds
        val player = ReflectionHelpers.getField<Lazy<SoundPool>>(sounds, "$pool\$delegate").value
        return runBlocking(ReflectionHelpers.getField<CoroutineDispatcher>(sounds, "stage")) { shadowOf(player).look() }
    }

    @Before
    fun turnPhoneOn() {
        app.getSystemService(AudioManager::class.java).ringerMode = AudioManager.RINGER_MODE_NORMAL
    }

    /** Settings outlive a test. */
    @After
    fun forgetSettings() {
        app.container.change { Settings() }
        waitFor("the settings to be forgotten") { settings == Settings() }
    }

    private fun waitFor(what: String, isThere: () -> Boolean) = compose.waitUntil(what, 20_000) {
        shadowOf(Looper.getMainLooper()).idleFor(20, TimeUnit.MILLISECONDS)
        isThere()
    }

    private fun waitForText(text: String) = waitFor("“$text”") { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }
    private fun waitForSound(sound: Int) = waitFor(app.resources.getResourceEntryName(sound)) { played { wasResourcePlayed(sound) } }.also { played { clearPlayed() } }

    /** Lets the app's own time pass. To wait for it picture by picture would take a slow machine too long. */
    private fun pass(millis: Long) = compose.mainClock.advanceTimeBy(millis)

    private fun tab(name: String) = compose.onNode(hasText(name) and isSelectable()).performClick()
    private fun button(name: String) = compose.onNode(hasText(name) and hasClickAction()).performScrollTo()

    private fun picture(name: String) {
        compose.waitForIdle()
        val file = File("build/screenshots/$name - phone.jpg")
        file.parentFile!!.mkdirs()
        file.outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 92, it) }
    }

    private fun openSettings() {
        tab("You")
        waitFor("the page") { compose.onAllNodes(hasTestTag("progress")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("progress").performScrollToIndex(0)
        compose.onNodeWithText("Settings").performClick()
        waitForText("Only the game")
    }

    @Test
    fun `tabs, buttons and the way back sound different, also for whoever swipes back`() {
        waitForText("Today")
        waitFor("the settings to be known") { settings.sounds == SoundMode.ALL }
        tab("Learn")
        waitForSound(R.raw.sound_tab)
        openSettings()
        waitForSound(R.raw.sound_tap)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        waitForSound(R.raw.sound_back)
    }

    @Test
    fun `what is chosen in the settings is heard at once, or not at all`() {
        openSettings()
        button("Only the game").performClick()
        // A sample of what there will be to hear.
        waitForSound(R.raw.sound_move)
        assertThat(settings.sounds).isEqualTo(SoundMode.GAME)
        compose.onNodeWithText("The pieces, the clock, and how a game ends.").assertExists()
        compose.onNodeWithText("As loud as your phone plays music. While the phone is silent, so is the app.").assertExists()
        compose.onNodeWithText("As loud as your phone plays music. While the phone is silent, so is the app.").performScrollTo()
        picture("settings, sounds")

        button("Off").performClick()
        waitForText("You can still feel the moves, if the phone vibrates on them.")
        played { clearPlayed() }
        compose.mainClock.advanceTimeBy(1000)
        button("Only the game").performClick()
        waitForSound(R.raw.sound_move)
        assertThat(played { wasResourcePlayed(R.raw.sound_choose) }).isFalse()

        button("All").performClick()
        waitForSound(R.raw.sound_start)
        // He says hello as soon as he may.
        val voice = compose.onNode(hasText("Professor Hoot’s voice") and isToggleable()).performScrollTo()
        voice.assertIsOn().performClick()
        waitFor("him to be silent") { !settings.hootsVoice }
        voice.assertIsOff().performClick()
        waitFor("him again") { settings.hootsVoice }
        // Words or hoots, with one touch and back. The voice that was chosen stays.
        val words = compose.onNodeWithContentDescription("Hoots or words").performScrollTo()
        button("Tiny owl").performClick()
        waitFor("a tiny owl") { settings.hootStyle == HootStyle.TINY }
        words.performScrollTo().performClick()
        waitFor("no more words") { !settings.hootTalks }
        waitForText("He hoots what he feels. What he means is on his cards.")
        waitFor("him to say hello") { HELLO.any { file -> played("voices") { finishReading(file); wasResourcePlayed(file) } } }
        picture("settings, hoots")
        words.performClick()
        waitFor("words") { settings.hootTalks && settings.hootStyle == HootStyle.TINY }
        button("Quickly").performClick()
        waitFor("a quick one") { settings.talkingPace == TalkingPace.QUICK }
        // This phone has no voice to lend him, and he says so.
        waitForText("Voices on this phone")
        words.performScrollTo()
        picture("settings, voices")
        compose.onNodeWithContentDescription("Back").performClick()
        waitForSound(R.raw.sound_back)
    }

    @Test
    fun `how the opponent takes a piece is chosen in the settings, and seen and heard there at once`() {
        openSettings()
        val board = compose.onNodeWithContentDescription("Show on the board how a piece is taken")
        board.performScrollTo()
        picture("settings, captures")
        assertThat(settings.captures).isEqualTo(CaptureAnimation.AUTOMATIC)
        played { clearPlayed() }
        button("Arrow").performClick()
        waitForText("An arrow shows who takes whom. Then your piece bursts into sparks.")
        assertThat(settings.captures).isEqualTo(CaptureAnimation.ARROW)
        // Chalk for the arrow after half a second, and a second later the piece is taken.
        pass(800)
        waitForSound(R.raw.sound_mark)
        pass(1_000)
        waitForSound(R.raw.sound_capture)
        // Once more for whoever wants to see it again.
        board.performScrollTo().performClick()
        pass(1_800)
        waitForSound(R.raw.sound_capture)
        button("Quick").performClick()
        waitForText("As fast as any other move.")
        pass(1_200)
        waitForSound(R.raw.sound_capture)
        // Without moving pieces there is nothing to choose.
        compose.onNode(hasText("Animate moves") and isToggleable()).performScrollTo().performClick()
        waitFor("the choice to go") { compose.onAllNodes(hasText("When your opponent takes a piece")).fetchSemanticsNodes().isEmpty() }
    }

    @Test
    fun `the settings say why nothing is heard on a silent phone`() {
        openSettings()
        app.getSystemService(AudioManager::class.java).ringerMode = AudioManager.RINGER_MODE_VIBRATE
        app.sendBroadcast(Intent(AudioManager.RINGER_MODE_CHANGED_ACTION))
        waitForText("Your phone is silent or only vibrates, so the app is silent too.")
    }

    /** Robolectric does not say by itself that a file has been read, and complains about those that nobody has asked for. */
    private fun ShadowSoundPool.finishReading(file: Int) {
        try { notifyResourceLoaded(file, true) } catch (_: IllegalArgumentException) {}
    }

    private companion object {
        val HELLO = listOf(R.raw.hoot_waving_1, R.raw.hoot_waving_2, R.raw.hoot_waving_3, R.raw.hoot_waving_4, R.raw.hoot_waving_5)
    }
}
