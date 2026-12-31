package com.chessforge.app

import android.app.LocaleManager
import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.data.AppLanguage
import com.google.common.truth.Truth.assertThat
import java.util.Locale
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Another language is chosen while the app is in use. */
@RunWith(AndroidJUnit4::class)
@Config(application = TestApplication::class, qualifiers = "en-rGB-w400dp-h880dp-port-xhdpi")
class LanguagesTest {

    /** As before Android 13, where the app has to see to everything itself. */
    @get:Rule(order = 0)
    val android = object : ExternalResource() {
        override fun before() {
            Languages.areKeptByAndroid = false
        }

        override fun after() {
            Languages.areKeptByAndroid = true
        }
    }

    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    private val application get() = compose.activity.application as ChessForgeApplication

    @After
    fun tidyUp() {
        if (!Languages.areKeptByAndroid) compose.runOnUiThread { Languages.choose(compose.activity, AppLanguage.SYSTEM) }
        runBlocking { application.container.engine.release() }
    }

    private fun waitForText(text: String) = compose.waitUntil("“$text”", 20_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun openTab(name: String) = compose.onNode(hasText(name) and isSelectable()).performClick()

    private fun openSettings() {
        openTab("You")
        waitForText("Your plan")
        compose.onNodeWithTag("progress").performScrollToIndex(0)
        compose.onNodeWithText("Settings").performClick()
        waitForText("Same as device")
    }

    @Test
    fun `the app speaks Bengali as soon as it is chosen, also in the lessons, and goes on where it was`() {
        openTab("Learn")
        waitForText("First steps")
        openSettings()
        compose.onNodeWithText("বাংলা").performScrollTo().performClick()

        // Still the settings, with the choice to be seen.
        waitForText("ডিভাইসের মতো")
        compose.onNodeWithText("বাংলা").assertIsSelected()
        assertThat(compose.onAllNodes(hasText("Same as device")).fetchSemanticsNodes()).isEmpty()
        compose.onNodeWithContentDescription("পেছনে").performClick()
        waitForText("তোমার পরিকল্পনা")
        openTab("শেখা")
        waitForText("প্রথম পদক্ষেপ")
        assertThat(compose.onAllNodes(hasText("First steps")).fetchSemanticsNodes()).isEmpty()

        // What is written outside of the pages, such as reminders, and what is written down for later.
        assertThat(application.getString(R.string.nav_learn)).isEqualTo("শেখা")
        assertThat(runBlocking { application.container.openings() }.map { it.name }).contains("ইতালিয়ান গেম")
        assertThat(application.container.openingWords.say("Italian Game")).isEqualTo("ইতালিয়ান গেম")

        // The choice outlives the window, and nothing of it is left when it is taken back.
        compose.activityRule.scenario.recreate()
        waitForText("প্রথম পদক্ষেপ")
        compose.runOnUiThread { Languages.choose(compose.activity, AppLanguage.ENGLISH) }
        waitForText("First steps")
        assertThat(application.getString(R.string.nav_learn)).isEqualTo("Learn")
        // The device is British, and so are dates in an English app.
        assertThat(Locale.getDefault()).isEqualTo(Locale.UK)
    }

    /** Whatever page is open, as Android's own settings can change the language at any time. */
    @Test
    fun `a game nobody has moved in is still there in the other language, and gone once it is left`() {
        // The bar is there at once, but the first page asks for the last games before it shows anything.
        waitForText("Play a friend")
        compose.onNodeWithText("Play a friend").performScrollTo().performClick()
        waitForText("Start game")
        compose.onNodeWithText("Start game").performClick()
        waitForText("White to move")
        compose.runOnUiThread { Languages.choose(compose.activity, AppLanguage.BENGALI) }
        waitForText("এবার চাল দেবে সাদা")
        assertThat(runBlocking { application.container.games.loadAll() }).hasSize(1)
        compose.onNodeWithContentDescription("পেছনে").performClick()
        waitForText("বন্ধুর সঙ্গে খেলো")
        assertThat(runBlocking { application.container.games.loadAll() }).isEmpty()
    }

    @Test
    fun `reminders are in the chosen language, also after the device has been turned`() {
        compose.runOnUiThread { Languages.choose(compose.activity, AppLanguage.BENGALI) }
        waitForText("শেখা")
        // Android gives the application the language of the device again, and tells it that something has changed.
        RuntimeEnvironment.setQualifiers("+land")
        assertThat(application.getString(R.string.nav_learn)).isEqualTo("Learn")
        compose.runOnUiThread { application.onConfigurationChanged(application.resources.configuration) }
        assertThat(application.getString(R.string.nav_learn)).isEqualTo("শেখা")
        assertThat(application.resources.configuration.orientation).isEqualTo(Configuration.ORIENTATION_LANDSCAPE)
    }

    @Test
    fun `from Android 13 on, Android is told and asked`() {
        Languages.areKeptByAndroid = true
        val manager = compose.activity.getSystemService(LocaleManager::class.java)
        assertThat(Languages.wanted(application)).isNull()
        assertThat(Languages.chosen(application)).isEqualTo(AppLanguage.SYSTEM)
        compose.runOnUiThread { Languages.choose(compose.activity, AppLanguage.BENGALI) }
        assertThat(manager.applicationLocales).isEqualTo(LocaleList.forLanguageTags("bn"))
        assertThat(Languages.chosen(application)).isEqualTo(AppLanguage.BENGALI)
        // Chosen in Android's own settings, with a country.
        manager.applicationLocales = LocaleList.forLanguageTags("bn-IN")
        assertThat(Languages.chosen(application)).isEqualTo(AppLanguage.BENGALI)
        compose.runOnUiThread { Languages.choose(compose.activity, AppLanguage.SYSTEM) }
        assertThat(manager.applicationLocales.isEmpty).isTrue()
    }
}
