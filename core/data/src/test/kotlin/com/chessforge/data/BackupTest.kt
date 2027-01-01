package com.chessforge.data

import android.content.Context
import android.database.Cursor
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Move
import com.chessforge.chess.MoveTree
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.player.Confidence
import com.chessforge.player.Exercise
import com.chessforge.player.Outcome
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupTest {

    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val mode = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true, Coaching.LIVELY)
    private fun game(vararg moves: String) = moves.fold(Game.new()) { game, uci -> game.play(Move.parseUci(uci), 1_500) }

    private inner class Device(scope: TestScope, name: String) {
        val database = ChessForgeDatabase.configure(Room.databaseBuilder(context, ChessForgeDatabase::class.java, folder.root.resolve("$name.db").path))
        val storage = Storage(database, scope.backgroundScope) { 77 }
        val settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = scope.backgroundScope) { folder.root.resolve("$name.preferences_pb") })
        val backups = storage.backups(context, settings)

        suspend fun save() = ByteArrayOutputStream().also { backups.save(it) }.toByteArray()

        /** Every row of every table, as text. */
        suspend fun everything(): Map<String, List<String>> = withContext(Dispatchers.IO) {
            storage.games.loadAll()
            val source = database.openHelper.readableDatabase
            val tables = source.query("SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'room%' AND name != 'android_metadata'")
                .use { rows -> buildList { while (rows.moveToNext()) add(rows.getString(0)) } }
            tables.associateWith { table ->
                source.query("SELECT * FROM `$table`").use { rows ->
                    buildList { while (rows.moveToNext()) add((0 until rows.columnCount).joinToString("|") { "${rows.getColumnName(it)}=${if (rows.getType(it) == Cursor.FIELD_TYPE_BLOB) rows.getBlob(it).contentToString() else rows.getString(it)}" }) }.sorted()
                }
            }
        }
    }

    private fun Device.fill() {
        storage.games.save(GameRecord("a", mode, game("e2e4", "e7e5", "g1f3").undo(), 10, 20))
        storage.games.save(GameRecord("b", mode, game("f2f3", "e7e5", "g2g4", "d8h4"), 30, 40))
        storage.reviews.noteHint("b", 1, 2)
        storage.practice.note(Exercise("b", 3, null, 0.4, Position.START.fen, 30, null), Outcome.WITH_HELP, 50)
        storage.teaching.note("opening:italian")
        storage.study.note("fork:1", "fork", Outcome.ALONE, 9_000, Confidence.CERTAIN)
        storage.study.finish("fork", listOf(Outcome.ALONE))
        storage.study.reach("pin", 3)
        storage.notebook.save("n", "An idea", MoveTree.of(Position.START, listOf(Move.parseUci("d2d4"))), "a")
        storage.notebook.keep(Side.WHITE, listOf(Move.parseUci("e2e4")), "King’s pawn")
        storage.journal.save(JournalEntry("j", EntryKind.PLAN, "Castle, then look again.\n„Ruhe“ ♘", 60, Position.START, "a", 2))
        storage.journal.rate("Club", 1450)
        storage.journal.delete("another")
    }

    @Test
    fun `a backup brings everything to another device`() = runTest {
        val old = Device(this, "old").apply { fill() }
        old.storage.games.loadAll()
        old.database.twin().put(LooksEntity("b", "f2f3 e7e5 g2g4 d8h4", byteArrayOf(0, -1, 127, -128), own = 2))
        old.database.twin().put(TwinEntity(0, "b", byteArrayOf(5, 0, -7)))
        old.settings.update { it.copy(themeMode = ThemeMode.DARK, textScale = 1.15f, dailyMinutes = 45, askConfidence = true) }
        val everything = old.everything()
        for ((table, rows) in everything) if (table !in setOf("reviews", "findings", "observations", "warnings")) assertWithMessage(table).that(rows).isNotEmpty()

        val new = Device(this, "new")
        new.storage.games.save(GameRecord("other", mode, game("d2d4"), 1, 1))
        new.storage.journal.save(JournalEntry("gone", EntryKind.IDEA, "Something else", 1))
        new.backups.open(ByteArrayInputStream(old.save())).use { opened ->
            assertThat(opened.contents).isEqualTo(BackupContents(77, games = 2, lessons = 1, entries = 1))
            // Nothing has happened yet.
            assertThat(new.storage.games.load("other")).isNotNull()
            opened.restore()
        }
        assertThat(new.everything()).isEqualTo(everything)
        assertThat(new.settings.settings.first()).isEqualTo(old.settings.settings.first())
        assertThat(new.storage.journal.entries.first().single().text).contains("♘")
        // Life goes on.
        new.storage.games.save(GameRecord("c", mode, game("d2d4"), 1, 1))
        assertThat(new.storage.games.loadAll()).hasSize(3)
    }

    private fun changed(zip: ByteArray, change: (String, ByteArray) -> ByteArray?): ByteArray = ByteArrayOutputStream().also { out ->
        ZipOutputStream(out).use { target ->
            ZipInputStream(ByteArrayInputStream(zip)).use { source ->
                for (entry in generateSequence(source::getNextEntry)) {
                    val bytes = change(entry.name, source.readBytes()) ?: continue
                    target.putNextEntry(ZipEntry(entry.name))
                    target.write(bytes)
                }
            }
        }
    }.toByteArray()

    @Test
    fun `a file that is no backup, or a damaged one, changes nothing`() = runTest {
        val device = Device(this, "device").apply { fill() }
        val before = device.everything()
        val good = device.save()
        suspend fun problem(bytes: ByteArray) = try {
            device.backups.open(ByteArrayInputStream(bytes)).close()
            null
        } catch (problem: BackupException) {
            problem.problem
        }
        assertThat(problem(good)).isNull()
        val unreadable = BackupException.Problem.UNREADABLE
        assertThat(problem("1. e4 e5".toByteArray())).isEqualTo(unreadable)
        assertThat(problem(byteArrayOf())).isEqualTo(unreadable)
        assertThat(problem(good.copyOf(good.size / 2))).isEqualTo(unreadable)
        for (missing in listOf("about.json", "chessforge.db")) assertThat(problem(changed(good) { name, bytes -> bytes.takeIf { name != missing } })).isEqualTo(unreadable)
        fun database(change: (ByteArray) -> ByteArray) = changed(good) { name, bytes -> if (name == "chessforge.db") change(bytes) else bytes }
        assertThat(problem(database { it.copyOf(it.size / 3) })).isEqualTo(unreadable)
        assertThat(problem(database { bytes -> bytes.also { it.fill(0x55, 5_000, it.size) } })).isEqualTo(unreadable)
        // A kind of entry that this version does not know, where nothing says it is newer.
        assertThat(problem(database { String(it, Charsets.ISO_8859_1).replace("PLAN", "PLOT").toByteArray(Charsets.ISO_8859_1) })).isEqualTo(unreadable)
        assertThat(problem(database { bytes -> bytes.also { it[63] = 99 } })).isEqualTo(BackupException.Problem.NEWER)
        // Names in the file lead nowhere.
        assertThat(problem(changed(good) { name, bytes -> if (name == "settings.txt") null else bytes })).isNull()
        assertThat(device.everything()).isEqualTo(before)
        assertThat(context.cacheDir.list()?.filter { it.startsWith("backup") }.orEmpty()).isEmpty()
    }

    @Test
    fun `settings that make no sense are left alone`() = runTest {
        val device = Device(this, "device")
        device.settings.restore("word theme_mode DARK\nword text_scale big\nnumber text_scale 1.3\nnonsense\nwhole daily_minutes many\nword unknown thing")
        assertThat(device.settings.settings.first()).isEqualTo(Settings(themeMode = ThemeMode.DARK, textScale = 1.3f))
        device.settings.restore("word daily_minutes 20\nword theme_mode LIGHT")
        assertThat(device.settings.settings.first().themeMode).isEqualTo(ThemeMode.DARK)
    }
}
