package com.chessforge.sync

import android.content.Context
import android.content.ContextWrapper
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.data.EntryKind
import com.chessforge.data.JournalEntry
import com.chessforge.data.SettingsRepository
import com.chessforge.data.Storage
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

/** Two devices with real storage, which talk to each other through real connections. Only how they find each other is arranged. */
@RunWith(AndroidJUnit4::class)
class LocalSyncTest {

    @get:Rule val folder = TemporaryFolder()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val now = AtomicLong(1_000_000)
    private val devices = mutableListOf<Phone>()
    private val mode = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true)

    private inner class Phone(val name: String) {
        private val home = folder.newFolder(name + devices.size)
        private val context = object : ContextWrapper(ApplicationProvider.getApplicationContext<Context>()) {
            override fun getApplicationContext(): Context = this
            override fun getDatabasePath(name: String) = File(name).takeIf { it.isAbsolute } ?: File(home, name)
            override fun getCacheDir(): File = File(home, "cache").apply { mkdirs() }
        }
        val storage = Storage(context, scope) { now.incrementAndGet() }
        val backups = storage.backups(context, SettingsRepository(context))
        val port = ServerSocket(0).use { it.localPort }

        /** Where the other one is, once they are in the same Wi-Fi. */
        val neighbour = MutableStateFlow<Address?>(null)
        var merged = 0
        val sync = LocalSync(
            SyncStore(PreferenceDataStoreFactory.create(scope = scope) { File(home, "sync.preferences_pb") }), backups, { _, _ -> flow { emitAll(neighbour.filterNotNull()) } },
            { name }, scope, now::get, { true }, usualPort = port, patience = 200.milliseconds, onMerged = { merged++ },
        )
        val state get() = sync.state.value

        init {
            devices += this
        }

        fun play(id: String, vararg moves: String) = storage.games.save(GameRecord(id, mode, moves.fold(Game.new()) { game, uci -> game.play(Move.parseUci(uci)) }, now.get(), now.incrementAndGet()))
        suspend fun games() = storage.games.loadAll().associate { it.id to it.game.plies.size }

        fun enter(username: String) {
            assertThat(sync.choose(username)).isTrue()
            sync.setVisible(true)
        }
    }

    @After
    fun stop() {
        devices.forEach { it.sync.setVisible(false) }
        scope.cancel()
    }

    private suspend fun waitFor(what: String, condition: suspend () -> Boolean) {
        withTimeoutOrNull(30_000) { while (!condition()) delay(20) } ?: throw AssertionError("Timed out waiting for $what; ${devices.map { it.state }}")
    }

    private fun meet(a: Phone, b: Phone) {
        a.neighbour.value = Address("127.0.0.1", b.port)
        b.neighbour.value = Address("127.0.0.1", a.port)
    }

    private suspend fun becomePartners(a: Phone, b: Phone) {
        waitFor("each other") { a.state.strangers.isNotEmpty() && b.state.strangers.isNotEmpty() }
        a.sync.pair(a.state.strangers.single().id)
        waitFor("the code") { a.state.pairing != null && b.state.pairing != null }
        assertThat(a.state.pairing!!.code).isEqualTo(b.state.pairing!!.code)
        assertThat(a.state.pairing!!.name).isEqualTo(b.name)
        a.sync.confirm(true)
        b.sync.confirm(true)
    }

    private suspend fun waitUntilAlike(a: Phone, b: Phone) = waitFor("both to be alike") { a.backups.fingerprint() == b.backups.fingerprint() }

    @Test
    fun `two devices with the same username are confirmed once, and then share everything by themselves`() = runBlocking {
        val (phone, tablet) = Phone("Phone") to Phone("Tablet")
        phone.play("on the phone", "e2e4")
        tablet.play("on the tablet", "d2d4", "d7d5")
        tablet.storage.journal.save(JournalEntry("j", EntryKind.PLAN, "Castle", 20))
        phone.enter("Ann")
        tablet.enter("ann")
        meet(phone, tablet)
        becomePartners(phone, tablet)
        waitUntilAlike(phone, tablet)
        for (each in listOf(phone, tablet)) {
            assertThat(each.games()).containsExactly("on the phone", 1, "on the tablet", 2)
            waitFor("the page to say so") { each.state.partners.single().run { status == PartnerStatus.NEAR && syncedAtMillis != null && !last!!.isNothing } }
            assertThat(each.merged).isEqualTo(1)
            assertThat(each.state.strangers).isEmpty()
        }

        // The app is left, played with and opened again. Nobody is asked anything.
        phone.sync.setVisible(false)
        tablet.play("on the tablet", "d2d4", "d7d5", "c2c4")
        now.addAndGet(10 * 60_000)
        phone.sync.setVisible(true)
        waitFor("the newer game") { phone.games()["on the tablet"] == 3 }
        waitUntilAlike(phone, tablet)
        assertThat(phone.state.pairing).isNull()
    }

    @Test
    fun `another username is not even noticed, and a code that is refused shares nothing`() = runBlocking {
        val (phone, tablet) = Phone("Phone") to Phone("Tablet")
        phone.play("private", "e2e4")
        phone.enter("Ann")
        tablet.enter("Ben")
        meet(phone, tablet)
        tablet.sync.search("127.0.0.1")
        assertThat(tablet.state.problem).isEqualTo(SearchProblem.NO_PLACE)
        delay(500)
        assertThat(phone.state.strangers + tablet.state.strangers).isEmpty()

        tablet.sync.choose("Ann")
        waitFor("the phone") { tablet.state.strangers.isNotEmpty() }
        tablet.sync.pair(tablet.state.strangers.single().id)
        waitFor("the code") { phone.state.pairing != null && tablet.state.pairing != null }
        tablet.sync.confirm(true)
        phone.sync.confirm(false)
        waitFor("the refusal") { tablet.state.problem == SearchProblem.NOT_CONFIRMED && phone.state.pairing == null }
        assertThat(phone.state.partners + tablet.state.partners).isEmpty()
        assertThat(tablet.games()).isEmpty()
        // And it is not asked again at once.
        tablet.sync.pair(tablet.state.strangers.single().id)
        delay(500)
        assertThat(phone.state.pairing).isNull()
    }

    @Test
    fun `a game that is open does not change underneath, but what is here is still shared`() = runBlocking {
        val (phone, tablet) = Phone("Phone") to Phone("Tablet")
        phone.play("open", "e2e4")
        tablet.play("other", "d2d4")
        phone.enter("Ann")
        tablet.enter("Ann")
        val open = phone.sync.hold()
        meet(phone, tablet)
        becomePartners(phone, tablet)
        waitFor("the tablet") { tablet.games().size == 2 }
        assertThat(phone.games()).containsExactly("open", 1)
        open.close()
        waitFor("the phone") { phone.games().size == 2 }
        waitUntilAlike(phone, tablet)
    }

    @Test
    fun `whoever has been forgotten is told so, and can be connected again`() = runBlocking {
        val (phone, tablet) = Phone("Phone") to Phone("Tablet")
        phone.enter("Ann")
        tablet.enter("Ann")
        meet(phone, tablet)
        becomePartners(phone, tablet)
        waitUntilAlike(phone, tablet)
        waitFor("rest") { phone.state.partners.single().run { status == PartnerStatus.NEAR && syncedAtMillis != null } }
        phone.sync.forget(phone.state.partners.single().id)
        waitFor("the phone to forget") { phone.state.partners.isEmpty() }
        tablet.play("secret", "e2e4")
        tablet.sync.syncNow(tablet.state.partners.single().id)
        waitFor("the tablet to know") { tablet.state.partners.single().status == PartnerStatus.FORGOTTEN }
        assertThat(phone.games()).isEmpty()
        tablet.sync.forget(tablet.state.partners.single().id)
        waitFor("the tablet to forget") { tablet.state.partners.isEmpty() }
        for (each in listOf(phone, tablet)) each.sync.setVisible(true)
        becomePartners(tablet, phone)
        waitFor("the game") { phone.games().size == 1 }
    }

    @Test
    fun `both calling at once still end up alike, time after time`() = runBlocking {
        val (phone, tablet) = Phone("Phone") to Phone("Tablet")
        phone.enter("Ann")
        tablet.enter("Ann")
        meet(phone, tablet)
        becomePartners(phone, tablet)
        waitFor("both") { phone.state.partners.isNotEmpty() && tablet.state.partners.isNotEmpty() }
        repeat(5) { round ->
            phone.play("phone $round", "e2e4")
            tablet.play("tablet $round", "d2d4")
            phone.sync.syncNow(phone.state.partners.single().id)
            tablet.sync.syncNow(tablet.state.partners.single().id)
            waitFor("round $round") { phone.games().size == 2 * (round + 1) && tablet.games().size == 2 * (round + 1) }
        }
        assertWithMessage("nobody is left waiting").that(phone.state.pairing).isNull()
    }

    @Test
    fun `it is enough if one of the two can find the other, as through a VPN`() = runBlocking {
        val (phone, tablet) = Phone("Phone") to Phone("Tablet")
        phone.play("g", "e2e4")
        phone.enter("Ann")
        tablet.enter("Ann")
        phone.neighbour.value = Address("127.0.0.1", tablet.port)
        becomePartners(tablet, phone)
        waitFor("the game") { tablet.games().size == 1 }
    }
}
