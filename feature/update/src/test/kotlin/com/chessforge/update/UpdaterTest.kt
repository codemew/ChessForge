package com.chessforge.update

import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.data.Settings
import com.chessforge.data.UpdateMode
import com.google.common.truth.Truth.assertThat
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.security.MessageDigest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

/** The updater against a server that answers like GitHub. Only Android's installer is played by the test. */
@RunWith(AndroidJUnit4::class)
class UpdaterTest {

    @get:Rule val folder = TemporaryFolder()

    private val apk = ByteArray(300_000) { (it * 31).toByte() }
    private val settings = MutableStateFlow(Settings())
    private val installer = FakeInstaller()
    private val device = FakeDevice()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var now = 1_000_000_000L

    private var offered = "0.4.0"
    private var digest: String? = "sha256:" + MessageDigest.getInstance("SHA-256").digest(apk).joinToString("") { "%02x".format(it) }

    /** After how many bytes the server hangs up. */
    private var breaksOffAt = Int.MAX_VALUE
    private val requests = mutableListOf<String>()

    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { exchange -> exchange.use(::answer) }
        start()
    }
    private val address = "http://127.0.0.1:${server.address.port}"

    @After
    fun stop() {
        scope.cancel()
        server.stop(0)
    }

    private fun answer(exchange: HttpExchange) {
        val range = exchange.requestHeaders.getFirst("Range")
        requests += exchange.requestURI.path + range?.let { " $it" }.orEmpty()
        assertThat(exchange.requestHeaders.getFirst("User-Agent")).isEqualTo("ChessForge")
        if (exchange.requestURI.path == "/repos/me/chess/releases") {
            val hash = digest?.let { "\"$it\"" }
            val body = """[
                {"tag_name":"v0.1.0","assets":[${file("0.1.0", hash)}]},
                {"tag_name":"v$offered","assets":[${file(offered, hash)}]},
                {"tag_name":"v0.2.0","assets":[${file("0.2.0", hash)}]}
            ]""".toByteArray()
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.write(body)
        } else {
            val from = range?.removePrefix("bytes=")?.removeSuffix("-")?.toInt() ?: 0
            exchange.sendResponseHeaders(if (from > 0) 206 else 200, (apk.size - from).toLong())
            val until = minOf(apk.size, breaksOffAt)
            if (until > from) exchange.responseBody.write(apk, from, until - from)
        }
    }

    private fun file(version: String, hash: String?) =
        """{"name":"ChessForge-$version-x86_64.apk","size":${apk.size},"digest":$hash,"browser_download_url":"$address/me/chess/releases/download/v$version/ChessForge-$version-x86_64.apk"}"""

    private fun updater() = Updater(
        GitHubReleases("me/chess", listOf("x86_64"), api = address, web = address),
        installer, folder.root, Version(0, 3, 0), settings, device, scope, { now },
    )

    private suspend inline fun <reified T : UpdateState> Updater.await(): T = withTimeout(20_000) { state.first { it is T } as T }

    @Test
    fun `an update is fetched, checked and installed while nobody is looking`() = runBlocking<Unit> {
        updater().checkQuietly()
        assertThat(installer.installed).isEqualTo(apk.toList())
        assertThat(requests).containsExactly("/repos/me/chess/releases", "/me/chess/releases/download/v0.4.0/ChessForge-0.4.0-x86_64.apk").inOrder()
    }

    @Test
    fun `while the app is used, the update waits until it has been put away`() = runBlocking<Unit> {
        device.isInUse = true
        val updater = updater()
        updater.checkQuietly()
        assertThat((updater.state.value as UpdateState.Ready).release.version).isEqualTo(Version(0, 4, 0))
        updater.installIfUnused()
        assertThat(installer.installed).isNull()

        device.isInUse = false
        updater.onLeave()
        withTimeout(5_000) { device.later.first { it } }
        updater.onReturn()
        assertThat(device.later.value).isFalse()
        updater.installIfUnused()
        assertThat(installer.installed).isNotNull()
    }

    @Test
    fun `an update fetched earlier is still there after a restart, and gone once it is installed`() = runBlocking<Unit> {
        device.isInUse = true
        updater().checkQuietly()
        requests.clear()
        val again = updater()
        again.start()
        again.await<UpdateState.Ready>()
        assertThat(requests).isEmpty()

        val after = Updater(GitHubReleases("me/chess", listOf("x86_64"), address, address), installer, folder.root, Version(0, 4, 0), settings, device, scope, { now })
        after.start()
        withTimeout(5_000) { while (File(folder.root, "update.apk").exists()) Thread.sleep(10) }
        assertThat(after.state.value).isEqualTo(UpdateState.None())
    }

    @Test
    fun `a download goes on where it broke off`() = runBlocking<Unit> {
        device.isInUse = true
        breaksOffAt = 100_000
        val updater = updater()
        updater.checkQuietly()
        assertThat(updater.state.value).isInstanceOf(UpdateState.Available::class.java)
        breaksOffAt = Int.MAX_VALUE
        updater.checkQuietly()
        assertThat(updater.state.value).isInstanceOf(UpdateState.Ready::class.java)
        assertThat(requests.last()).matches(".* bytes=[1-9][0-9]*-")
        updater.install()
        withTimeout(5_000) { while (installer.installed == null) Thread.sleep(10) }
        assertThat(installer.installed).isEqualTo(apk.toList())
    }

    @Test
    fun `a file that is not what was announced is thrown away`() = runBlocking<Unit> {
        digest = "sha256:" + "0".repeat(64)
        val updater = updater()
        updater.checkQuietly()
        assertThat((updater.state.value as UpdateState.Failed).problem).isEqualTo(UpdateProblem.DAMAGED)
        assertThat(installer.installed).isNull()
        assertThat(folder.root.list()!!.toList()).containsExactly("looked")
    }

    @Test
    fun `a version signed by someone else is refused, and not fetched every day`() = runBlocking<Unit> {
        installer.problem = UpdateProblem.OTHER_KEY
        val updater = updater()
        updater.checkQuietly()
        assertThat((updater.state.value as UpdateState.Failed).problem).isEqualTo(UpdateProblem.OTHER_KEY)
        requests.clear()
        updater.checkQuietly()
        assertThat(requests).containsExactly("/repos/me/chess/releases")
        assertThat(installer.installed).isNull()
    }

    @Test
    fun `with telling, nothing is fetched until the player says so`() = runBlocking<Unit> {
        settings.value = Settings(updates = UpdateMode.TELL)
        device.isInUse = true
        val updater = updater()
        updater.checkQuietly()
        assertThat(updater.state.value).isInstanceOf(UpdateState.Available::class.java)
        assertThat(requests).hasSize(1)
        updater.fetchAndInstall()
        updater.await<UpdateState.Installing>()
        withTimeout(5_000) { while (installer.installed == null) Thread.sleep(10) }
    }

    private suspend fun Updater.asks(): String? = question.first()?.let { "${it.version}" }

    @Test
    fun `every time the app is opened it looks for updates, but not twice in five minutes`() = runBlocking<Unit> {
        offered = "0.2.5"
        val updater = updater()
        updater.start()
        updater.await<UpdateState.None>()
        withTimeout(5_000) { while (requests.size < 1) Thread.sleep(10) }
        suspend fun open(minutesLater: Int): Int {
            now += minutesLater * 60_000L
            requests.clear()
            updater.onReturn()
            Thread.sleep(300)
            return requests.size
        }
        assertThat(open(minutesLater = 1)).isEqualTo(0)
        assertThat(open(minutesLater = 6)).isEqualTo(1)
        settings.value = Settings(updates = UpdateMode.OFF)
        assertThat(open(minutesLater = 60)).isEqualTo(0)
    }

    @Test
    fun `what has been fetched is asked about, and after an answer not again until the next day or the next version`() = runBlocking<Unit> {
        device.isInUse = true
        val updater = updater()
        assertThat(updater.asks()).isNull()
        updater.checkQuietly()
        assertThat(updater.asks()).isEqualTo("0.4.0")
        updater.noteAnswer()
        assertThat(updater.asks()).isNull()

        // The answer counts after a restart as well.
        withTimeout(5_000) { while (File(folder.root, "asked").lastModified() != now) Thread.sleep(10) }
        now += 60 * 60_000L
        val again = updater()
        again.start()
        again.await<UpdateState.Ready>()
        assertThat(again.asks()).isNull()
        now += 24 * 60 * 60_000L
        val tomorrow = updater()
        tomorrow.start()
        tomorrow.await<UpdateState.Ready>()
        assertThat(tomorrow.asks()).isEqualTo("0.4.0")
        tomorrow.noteAnswer()
        // It is still looking around after the start, and does one thing at a time.
        offered = "0.5.0"
        withTimeout(20_000) {
            while (tomorrow.asks() == null) {
                tomorrow.checkQuietly()
                delay(20)
            }
        }
        assertThat(tomorrow.asks()).isEqualTo("0.5.0")
    }

    @Test
    fun `nobody is asked about something that is on its way anyway, or who does not want to hear of updates`() = runBlocking<Unit> {
        device.isInUse = true
        breaksOffAt = 100_000
        val updater = updater()
        updater.checkQuietly()
        // Broken off, and it will be tried again without a word.
        assertThat(updater.state.value).isInstanceOf(UpdateState.Available::class.java)
        assertThat(updater.asks()).isNull()
        // Over mobile data it would stay where it is, so there the player decides, and also if they want to be told first.
        device.isMetered = true
        assertThat(updater.asks()).isEqualTo("0.4.0")
        device.isMetered = false
        settings.value = Settings(updates = UpdateMode.TELL)
        assertThat(updater.asks()).isEqualTo("0.4.0")
        settings.value = Settings(updates = UpdateMode.OFF)
        assertThat(updater.asks()).isNull()
    }

    @Test
    fun `mobile data is only used with permission`() = runBlocking<Unit> {
        device.isMetered = true
        val updater = updater()
        updater.checkQuietly()
        assertThat(updater.state.value).isInstanceOf(UpdateState.Available::class.java)
        settings.value = Settings(updatesOnMobileData = true)
        updater.checkQuietly()
        assertThat(installer.installed).isNotNull()
    }

    @Test
    fun `switched off, the app never goes online by itself`() = runBlocking<Unit> {
        settings.value = Settings(updates = UpdateMode.OFF)
        val updater = updater()
        updater.start()
        updater.checkQuietly()
        assertThat(requests).isEmpty()
    }

    @Test
    fun `a failure is only mentioned to someone who asked`() = runBlocking<Unit> {
        server.stop(0)
        val updater = updater()
        updater.checkQuietly()
        assertThat(updater.state.value).isEqualTo(UpdateState.None())
        updater.check()
        assertThat(updater.await<UpdateState.Failed>().problem).isEqualTo(UpdateProblem.OFFLINE)
    }

    @Test
    fun `the player can say no to Android and go on`() = runBlocking<Unit> {
        installer.isQuiet = false
        val updater = updater()
        updater.checkQuietly()
        assertThat(installer.installed).isNull()
        device.isInUse = true
        updater.install()
        updater.await<UpdateState.Installing>()
        updater.onAnswer(InstallAnswer.Confirm(Intent("confirm")))
        assertThat(device.shown?.action).isEqualTo("confirm")
        updater.onAnswer(InstallAnswer.Declined)
        assertThat(updater.state.value).isInstanceOf(UpdateState.Ready::class.java)
        updater.onAnswer(InstallAnswer.Failed)
        assertThat((updater.state.value as UpdateState.Failed).problem).isEqualTo(UpdateProblem.REFUSED)
    }

    @Test
    fun `without permission nothing is installed behind the player's back`() = runBlocking<Unit> {
        installer.isAllowed = false
        val updater = updater()
        updater.checkQuietly()
        assertThat(updater.state.value).isInstanceOf(UpdateState.Ready::class.java)
        assertThat(installer.installed).isNull()
        assertThat(updater.isAllowed.value).isFalse()

        installer.isAllowed = true
        updater.onFront()
        assertThat(updater.isAllowed.value).isTrue()
        updater.installIfUnused()
        assertThat(installer.installed).isNotNull()
    }

    @Test
    fun `a question of Android's that was swept away does not leave the update stuck`() = runBlocking<Unit> {
        val updater = updater()
        updater.checkQuietly()
        assertThat(updater.state.value).isInstanceOf(UpdateState.Installing::class.java)
        updater.onFront()
        updater.await<UpdateState.Ready>()
    }

    private class FakeInstaller : Installer {
        override var isQuiet = true
        override var isAllowed = true
        var problem: UpdateProblem? = null

        @Volatile var installed: List<Byte>? = null

        override suspend fun check(file: File, installed: Version) = problem

        override suspend fun install(file: File) {
            if (!file.exists()) throw IOException("Nothing to install")
            installed = file.readBytes().toList()
        }
    }

    private class FakeDevice : Surroundings {
        @Volatile override var isInUse = false
        override var isMetered = false
        var shown: Intent? = null
        val later = MutableStateFlow(false)

        override fun show(screen: Intent) {
            shown = screen
        }

        override fun installLater(isWanted: Boolean) {
            later.value = isWanted
        }
    }
}
