package com.chessforge.app

import android.content.Intent
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.data.Settings
import com.chessforge.update.Installer
import com.chessforge.update.Release
import com.chessforge.update.ReleaseFeed
import com.chessforge.update.UpdateProblem
import com.chessforge.update.Version
import com.google.common.truth.Truth.assertThat
import java.io.File
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkInfo

/** As if version 0.9.0 had just been published, and Android had never been told that the app may install it. */
class UpdatingApplication : ChessForgeApplication() {
    val installed = CompletableFuture<ByteArray>()

    @Suppress("DEPRECATION") // Robolectric's way to say that there is Wi-Fi.
    override fun onCreate() {
        val wifi = ShadowNetworkInfo.newInstance(NetworkInfo.DetailedState.CONNECTED, ConnectivityManager.TYPE_WIFI, 0, true, NetworkInfo.State.CONNECTED)
        shadowOf(getSystemService(ConnectivityManager::class.java)).setActiveNetworkInfo(wifi)
        super.onCreate()
    }

    private val feed = object : ReleaseFeed {
        override suspend fun releases() = listOf(Release(Version(0, 9, 0), "https://example.org/v0.9.0", "https://example.org/a.apk", 3, null))
        override suspend fun download(release: Release, target: File, onProgress: (Float) -> Unit) = target.writeBytes(byteArrayOf(1, 2, 3))
    }

    private val installer = object : Installer {
        override val isQuiet = true
        override val isAllowed = false
        override suspend fun check(file: File, installed: Version): UpdateProblem? = null
        override suspend fun install(file: File) {
            installed.complete(file.readBytes())
        }
    }

    override fun createUpdates() = Updates(feed, installer, Version(0, 3, 0))
}

/** The update as the player meets it. */
@RunWith(AndroidJUnit4::class)
@Config(application = UpdatingApplication::class, qualifiers = "w411dp-h914dp-port-mdpi")
class UpdatesTest {

    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private val app get() = ApplicationProvider.getApplicationContext<UpdatingApplication>()

    /** Settings outlive a test. */
    @After
    fun forgetSettings() = runBlocking { app.container.settings.update { Settings() } }

    private fun waitForText(text: String) =
        compose.waitUntil("“$text”", 20_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun button(name: String) = compose.onNode(hasText(name) and hasClickAction()).performScrollTo()

    private fun picture(name: String, what: SemanticsMatcher = isRoot()) {
        compose.waitForIdle()
        val file = File("build/screenshots/$name - phone.jpg")
        file.parentFile!!.mkdirs()
        file.outputStream().use { compose.onNode(what).captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 92, it) }
    }

    private fun openSettings() {
        compose.onNode(hasText("You") and isSelectable()).performClick()
        compose.waitUntil(60_000) { compose.onAllNodes(hasTestTag("progress")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("progress").performScrollToIndex(0)
        compose.onNodeWithText("Settings").performClick()
    }

    @Test
    fun `whoever opens the app is asked about an update, and a yes installs it`() {
        waitForText("You have 0.3.0. Shall it be installed now? The app closes for a moment, and your games stay.")
        picture("home, update question", isDialog())
        dialogButton("Install now").performClick()
        assertThat(app.installed.get(20, TimeUnit.SECONDS)).isEqualTo(byteArrayOf(1, 2, 3))
    }

    @Test
    fun `whoever says later finds the update on the first page, with the permission it needs`() {
        sayLater()
        picture("home, update")
        button("Allow it").performClick()
        val screen: Intent = shadowOf(app).nextStartedActivity
        assertThat(screen.action).isEqualTo(ACTION_MANAGE_UNKNOWN_APP_SOURCES)
        assertThat(screen.data.toString()).isEqualTo("package:${app.packageName}")
        // Another page and back is no reason to ask again.
        compose.onNode(hasText("Learn") and isSelectable()).performClick()
        compose.onNode(hasText("Play") and isSelectable()).performClick()
        compose.waitForIdle()
        compose.onNode(isDialog()).assertDoesNotExist()

        button("Install now").performClick()
        assertThat(app.installed.get(20, TimeUnit.SECONDS)).isEqualTo(byteArrayOf(1, 2, 3))
    }

    private fun dialogButton(name: String) = compose.onNode(hasText(name) and hasClickAction() and hasAnyAncestor(isDialog()))

    private fun sayLater() {
        waitForText("You have 0.3.0. Shall it be installed now? The app closes for a moment, and your games stay.")
        dialogButton("Later").performClick()
        compose.waitUntil("the question to go", 20_000) { compose.onAllNodes(isDialog()).fetchSemanticsNodes().isEmpty() }
        waitForText("ChessForge 0.9.0 is ready")
    }

    @Test
    fun `the settings say how updates come`() {
        sayLater()
        openSettings()
        waitForText("Colour theme")
        button("Install now")
        picture("settings, updates")
        button("Never look").performClick()
        waitForText("The app never goes online.")
    }
}
