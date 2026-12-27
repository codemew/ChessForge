package com.chessforge.app

import android.app.NotificationManager
import android.app.job.JobScheduler
import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Side
import com.chessforge.data.Settings
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.player.ReminderMode
import com.google.common.truth.Truth.assertThat
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Reminders as the player meets them, from the question on the first page to what Android is asked to do. */
@RunWith(AndroidJUnit4::class)
@Config(application = TestApplication::class, qualifiers = "w411dp-h914dp-port-xhdpi")
class RemindersInAppTest {

    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private val app get() = ApplicationProvider.getApplicationContext<TestApplication>()
    private val settings get() = runBlocking { app.container.settings.settings.first() }
    private val planned get() = app.getSystemService(JobScheduler::class.java).getPendingJob(3)

    @Before
    fun allow() = shadowOf(app.getSystemService(NotificationManager::class.java)).setNotificationsEnabled(true)

    /** Settings outlive a test. The last change may still need the main thread, so nothing may block it here. */
    @After
    fun forgetSettings() {
        app.container.change { Settings() }
        waitFor("the settings to be forgotten") { settings == Settings() }
    }

    /** Also gives the main thread its turn, and lets a little of its time pass: the app only counts as left after a moment. */
    private fun waitFor(what: String, isThere: () -> Boolean) = compose.waitUntil(what, 20_000) {
        shadowOf(Looper.getMainLooper()).idleFor(100, TimeUnit.MILLISECONDS)
        isThere()
    }

    private fun waitForText(text: String) =
        compose.waitUntil("“$text”", 20_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun button(name: String) = compose.onNode(hasText(name) and hasClickAction()).performScrollTo()

    private fun picture(name: String) {
        compose.waitForIdle()
        val file = File("build/screenshots/$name - phone.jpg")
        file.parentFile!!.mkdirs()
        file.outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 92, it) }
    }

    private fun finish(games: Int) = repeat(games) { number ->
        val mode = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_2, takebacksAllowed = true)
        app.container.games.save(GameRecord("game$number", mode, Game.new().run { play(position.legalMoves.first()) }.resign(Side.BLACK), 1, 2L + number))
    }

    @Test
    fun `after a few games the professor asks once, and Android is told when to wake him`() {
        finish(games = 2)
        waitForText("Today")
        compose.waitForIdle()
        compose.onNodeWithText("Shall I hoot now and then?").assertDoesNotExist()
        finish(games = 3)
        waitForText("Shall I hoot now and then?")
        picture("home, reminders")
        button("Yes, please").performClick()
        waitFor("the answer to be kept") { settings.hasAnsweredReminders }
        assertThat(settings.reminders).isEqualTo(ReminderMode.NOW_AND_THEN)
        waitFor("the question to go") { compose.onAllNodes(hasText("Shall I hoot now and then?")).fetchSemanticsNodes().isEmpty() }

        // Nothing is planned while the player is here.
        assertThat(planned).isNull()
        // Robolectric does not tell the app that it has been left.
        runBlocking { app.reminders.onLeave() }
        val hours = planned!!.minLatencyMillis / 3_600_000.0
        assertThat(hours).isGreaterThan(24.0)
        assertThat(hours).isLessThan(72.0)
        assertThat(planned!!.isPersisted).isTrue()
    }

    @Test
    fun `whoever says no is not asked again`() {
        finish(games = 3)
        waitForText("Shall I hoot now and then?")
        button("No, thanks").performClick()
        waitFor("the question to go") { compose.onAllNodes(hasText("Shall I hoot now and then?")).fetchSemanticsNodes().isEmpty() }
        assertThat(settings.reminders).isEqualTo(ReminderMode.OFF)
        assertThat(settings.hasAnsweredReminders).isTrue()
    }

    @Test
    fun `the settings say when he hoots, and let the tune be heard`() {
        compose.onNode(hasText("You") and isSelectable()).performClick()
        compose.waitUntil(60_000) { compose.onAllNodes(hasTestTag("progress")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("progress").performScrollToIndex(0)
        compose.onNodeWithText("Settings").performClick()
        waitForText("Reminders")
        button("None").assertIsSelected()
        button("Every day").performClick()
        waitForText("A pun on every day on which you have not been here yet.")
        waitForText("At about 6:00 PM.")
        button("Midday").performClick()
        waitForText("At about 12:30 PM.")
        button("Hear the tune").performClick()
        picture("settings, reminders")
        assertThat(settings.reminders).isEqualTo(ReminderMode.DAILY)
        waitFor("a plan") { planned != null }
        button("None").performClick()
        waitFor("no plan") { planned == null }
    }
}
