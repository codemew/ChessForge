package com.chessforge.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.MoveTree
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.player.Exercise
import com.chessforge.player.Outcome
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlin.random.Random
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MergeTest {

    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val mode = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true)
    private var now = 1_000L
    private fun game(vararg moves: String) = moves.fold(Game.new()) { game, uci -> game.play(Move.parseUci(uci)) }
    private fun record(id: String, at: Long, vararg moves: String) = GameRecord(id, mode, game(*moves), 10, at)
    private fun exercise(game: String, ply: Int = 1) = Exercise(game, ply, null, 0.4, Position.START.fen, 30, null)

    private inner class Device(scope: TestScope, name: String) {
        val database = ChessForgeDatabase.configure(Room.databaseBuilder(context, ChessForgeDatabase::class.java, folder.root.resolve("$name.db").path))
        val storage = Storage(database, scope.backgroundScope) { now }
        val settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = scope.backgroundScope) { folder.root.resolve("$name.preferences_pb") })
        val backups = storage.backups(context, settings)

        suspend fun file() = ByteArrayOutputStream().also { backups.save(it) }.toByteArray()
        suspend fun take(file: ByteArray) = backups.open(ByteArrayInputStream(file)).use { it.merge() }
        suspend fun games() = storage.games.loadAll().associate { it.id to it.game.plies.size }
        suspend fun entries() = storage.study.seenAt().let { storage.journal.entries.first() }
    }

    /** What two devices do when they meet: each takes what the other had. Afterwards they have nothing to tell each other. */
    private suspend fun meet(a: Device, b: Device) {
        val (ofA, ofB) = a.file() to b.file()
        a.take(ofB)
        b.take(ofA)
        assertThat(a.backups.fingerprint()).isEqualTo(b.backups.fingerprint())
        assertThat(a.take(b.file()).isNothing).isTrue()
    }

    @Test
    fun `both end up with everything, and the later version of what both have`() = runTest {
        val (phone, tablet) = Device(this, "phone") to Device(this, "tablet")
        phone.storage.games.save(record("both", 20, "e2e4"))
        tablet.storage.games.save(record("both", 30, "e2e4", "e7e5", "g1f3"))
        phone.storage.games.save(record("phone", 25, "d2d4"))
        tablet.storage.notebook.save("n", "Before the queen trade", MoveTree(Fen.parse("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1")), null)
        phone.storage.notebook.keep(Side.WHITE, listOf(Move.parseUci("e2e4")), "King’s pawn")
        phone.storage.journal.rate("Club", 1450)
        tablet.storage.study.finish("fork", listOf(Outcome.ALONE))
        phone.settings.update { it.copy(themeMode = ThemeMode.DARK) }

        meet(phone, tablet)
        for (each in listOf(phone, tablet)) {
            assertThat(each.games()).containsExactly("both", 3, "phone", 1)
            val note = each.storage.notebook.notes.first().single()
            assertThat(note.name).isEqualTo("Before the queen trade")
            assertThat(note.tree.start.fen).startsWith("4k3/8/8/8/8/8/4P3/4K3")
            assertThat(each.storage.notebook.repertoire.first()).hasSize(1)
            assertThat(each.storage.journal.ratings.first().single().value).isEqualTo(1450)
            assertThat(each.storage.study.lessons.first().getValue("fork").isLearned).isTrue()
        }
        // How it looks is every device's own business.
        assertThat(tablet.settings.settings.first().themeMode).isNotEqualTo(ThemeMode.DARK)
    }

    @Test
    fun `what was deleted stays deleted, unless somebody has gone on with it since`() = runTest {
        val (phone, tablet) = Device(this, "phone") to Device(this, "tablet")
        for (id in listOf("gone", "played on", "wanted back")) phone.storage.games.save(record(id, 20, "e2e4"))
        phone.storage.journal.save(JournalEntry("j", EntryKind.PLAN, "Castle", 20))
        phone.storage.journal.rate("Club", 1450)
        meet(phone, tablet)

        now = 5_000
        for (id in listOf("gone", "played on", "wanted back")) phone.storage.games.delete(id)
        phone.storage.journal.delete("j")
        phone.storage.games.loadAll()
        phone.storage.journal.delete(phone.storage.journal.ratings.first().single())
        tablet.storage.games.save(record("played on", 6_000, "e2e4", "e7e5"))
        meet(phone, tablet)
        assertThat(tablet.games()).containsExactly("played on", 2)
        assertThat(tablet.entries()).isEmpty()
        assertThat(tablet.storage.journal.ratings.first()).isEmpty()

        // Importing it again means that it is wanted, although it is as old as before.
        now = 7_000
        phone.storage.games.save(record("wanted back", 20, "e2e4"))
        meet(phone, tablet)
        assertThat(tablet.games().keys).containsExactly("played on", "wanted back")
    }

    @Test
    fun `an entry that was changed later counts, although it was begun at the same time`() = runTest {
        val (phone, tablet) = Device(this, "phone") to Device(this, "tablet")
        phone.storage.journal.save(JournalEntry("j", EntryKind.PLAN, "Castle", 20))
        meet(phone, tablet)
        now = 2_000
        tablet.storage.journal.save(tablet.entries().single().copy(text = "Castle, then look again"))
        meet(phone, tablet)
        assertThat(phone.entries().single().text).isEqualTo("Castle, then look again")
    }

    @Test
    fun `every attempt is kept, and whoever tried last knows when it comes back`() = runTest {
        val (phone, tablet) = Device(this, "phone") to Device(this, "tablet")
        phone.storage.games.save(record("g", 20, "e2e4", "e7e5", "g1f3"))
        meet(phone, tablet)
        phone.storage.practice.note(exercise("g"), Outcome.ALONE, 100)
        tablet.storage.practice.note(exercise("g"), Outcome.SHOWN, 200)
        meet(phone, tablet)
        phone.storage.games.loadAll()
        assertThat(phone.storage.practice.attempts.first().map { it.outcome }).containsExactly(Outcome.ALONE, Outcome.SHOWN).inOrder()
        assertThat(phone.database.practice().find("g", 1)!!.stage).isEqualTo(0)
    }

    @Test
    fun `whoever has themselves forgotten is forgotten on both, but keeps the games`() = runTest {
        val (phone, tablet) = Device(this, "phone") to Device(this, "tablet")
        phone.storage.games.save(record("g", 20, "e2e4"))
        phone.storage.study.finish("fork", listOf(Outcome.ALONE))
        meet(phone, tablet)
        now = 9_000
        tablet.storage.reviews.forgetPlayer()
        meet(phone, tablet)
        assertThat(phone.storage.study.lessons.first()).isEmpty()
        assertThat(phone.games()).hasSize(1)
    }

    @Test
    fun `a phone that was lost gets everything back from the other device`() = runTest {
        val (phone, tablet) = Device(this, "phone") to Device(this, "tablet")
        phone.storage.games.save(record("g", 20, "e2e4"))
        phone.storage.study.finish("fork", listOf(Outcome.ALONE))
        meet(phone, tablet)
        val new = Device(this, "new phone")
        val result = new.take(tablet.file())
        assertThat(result).isEqualTo(MergeResult(games = 1, positions = 0, entries = 0, lessons = 1))
        assertThat(new.backups.fingerprint()).isEqualTo(phone.backups.fingerprint())
    }

    @Test
    fun `whatever three devices do, in whatever order they meet, they agree in the end`() = runTest {
        repeat(12) { round ->
            val random = Random(round)
            val devices = List(3) { Device(this, "$round-$it") }
            now = 1_000
            repeat(60) {
                now += random.nextLong(1, 400)
                val device = devices.random(random)
                val id = "abc".random(random).toString()
                when (random.nextInt(9)) {
                    0, 1 -> device.storage.games.save(record(id, now, *arrayOf("e2e4", "e7e5", "g1f3").take(random.nextInt(4)).toTypedArray()))
                    2 -> device.storage.games.delete(id)
                    3 -> if (id in device.games()) device.storage.practice.note(exercise(id, random.nextInt(2)), Outcome.entries.random(random), now)
                    4 -> device.storage.study.finish(id, listOf(Outcome.entries.random(random)))
                    5 -> if (random.nextBoolean()) device.storage.journal.save(JournalEntry(id, EntryKind.PLAN, "$now", 20)) else device.storage.journal.delete(id)
                    6 -> { device.storage.teaching.note(id); if (id in device.games()) device.storage.reviews.noteHint(id, 1, random.nextInt(1, 4)) }
                    7 -> if (random.nextInt(4) == 0) device.storage.reviews.forgetPlayer()
                    else -> { val (a, b) = devices.shuffled(random); val file = a.file(); b.take(file) }
                }
                if (random.nextInt(25) == 0) now += 2.days.inWholeMilliseconds
            }
            for ((a, b) in listOf(0 to 1, 1 to 2, 0 to 1, 0 to 2)) { devices[a].take(devices[b].file()); devices[b].take(devices[a].file()) }
            assertWithMessage("round $round").that(devices.map { it.backups.fingerprint() }.toSet()).hasSize(1)
            for (device in devices) device.database.close()
        }
    }
}
