package com.chessforge.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chessforge.knowledge.Question
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.util.concurrent.atomic.AtomicInteger
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/** What is in a backup, to be shown before it replaces anything. */
data class BackupContents(val madeAtMillis: Long, val games: Int, val lessons: Int, val entries: Int)

/** Why a file could not be used. */
class BackupException(val problem: Problem, cause: Throwable? = null) : IOException(problem.name, cause) {
    enum class Problem {
        /** Something else, or damaged. */
        UNREADABLE,

        /** Made by a later version of the app. */
        NEWER,
    }
}

/**
 * Puts everything the app knows into one file, and takes it back out of one: games, what was learned from them, lessons,
 * openings, the journal and the settings.
 *
 * The file is a ZIP with a database in the app's own format, so that a backup from an earlier version is brought up to
 * date in the same way as the app itself. Such a file comes from outside. It is unpacked under names of our own, never
 * grows beyond [MOST_BYTES], and is read from beginning to end before anything is replaced.
 */
class Backups internal constructor(
    private val context: Context,
    private val database: ChessForgeDatabase,
    private val queue: StorageQueue,
    private val settings: SettingsRepository,
    private val clock: () -> Long,
) {
    private val files = AtomicInteger()

    /** A new one each time: while one backup is being looked at, another may be made for a device nearby. */
    private fun newFile(): File = File(context.cacheDir, "backup${files.incrementAndGet()}.db").also(::remove)

    /** What only backups of the same [schema] have in common. An older app cannot read what a newer one has written. */
    fun schema(): Int = database.openHelper.readableDatabase.version

    /** Writes everything to [destination]. */
    @Throws(IOException::class)
    suspend fun save(destination: OutputStream): BackupContents = withContext(Dispatchers.IO) {
        val copy = newFile()
        try {
            val contents = alone {
                open(copy).use { target ->
                    copyAll(database, target)
                    target.contents(clock())
                }
            }
            ZipOutputStream(destination).use { zip ->
                val about = JSONObject().put(MADE, contents.madeAtMillis).put(GAMES, contents.games).put(LESSONS, contents.lessons).put(ENTRIES, contents.entries)
                zip.add(ABOUT) { it.write("$about".toByteArray()) }
                zip.add(SETTINGS) { it.write(settings.write().toByteArray()) }
                zip.add(DATABASE) { out -> copy.inputStream().use { it.copyTo(out) } }
            }
            contents
        } catch (problem: SQLException) {
            throw IOException(problem)
        } finally {
            remove(copy)
        }
    }

    private inline fun ZipOutputStream.add(name: String, write: (OutputStream) -> Unit) {
        putNextEntry(ZipEntry(name))
        write(this)
        closeEntry()
    }

    /** A backup that has been unpacked and found to be in order. Has to be closed. */
    inner class Opened internal constructor(private val file: File, val contents: BackupContents, private val settingsText: String) : AutoCloseable {

        /** Replaces everything in the app by what is in the backup, or leaves everything as it is. */
        @Throws(IOException::class)
        suspend fun restore() = withContext(Dispatchers.IO) {
            try {
                alone { open(file).use { copyAll(it, database) } }
            } catch (problem: SQLException) {
                throw IOException(problem)
            }
            settings.restore(settingsText)
        }

        /** Adds what is in the backup to what is here; see [Merge]. Nothing is lost, and the settings stay. */
        @Throws(IOException::class)
        suspend fun merge(): MergeResult = withContext(Dispatchers.IO) {
            try {
                alone {
                    open(file).use { other ->
                        var result = MergeResult.NOTHING
                        database.runInTransaction { result = Merge(database.openHelper.writableDatabase, other.openHelper.readableDatabase).run() }
                        result
                    }
                }
            } catch (problem: SQLException) {
                throw IOException(problem)
            }
        }

        override fun close() = remove(file)
    }

    /** Unpacks a backup and looks through it, without changing anything. */
    @Throws(IOException::class)
    suspend fun open(source: InputStream): Opened = withContext(Dispatchers.IO) {
        val copy = newFile()
        try {
            var about: JSONObject? = null
            var settings = ""
            ZipInputStream(source).use { zip ->
                for (entry in generateSequence(zip::getNextEntry)) when (entry.name) {
                    ABOUT -> about = JSONObject(String(zip.readAtMost(MOST_TEXT)))
                    SETTINGS -> settings = String(zip.readAtMost(MOST_TEXT))
                    DATABASE -> copy.outputStream().use { zip.copyAtMost(MOST_BYTES, it) }
                }
            }
            val said = about ?: throw unreadable()
            if (versionOf(copy) > database.openHelper.readableDatabase.version) throw BackupException(BackupException.Problem.NEWER)
            val contents = open(copy).use { restored ->
                restored.readThrough()
                restored.contents(said.getLong(MADE))
            }
            // Android replaces a damaged database by an empty one without a word.
            if (contents.games != said.getInt(GAMES) || contents.lessons != said.getInt(LESSONS) || contents.entries != said.getInt(ENTRIES)) throw unreadable()
            Opened(copy, contents, settings)
        } catch (problem: Exception) {
            remove(copy)
            throw when (problem) {
                is IOException -> if (problem is BackupException) problem else unreadable(problem)
                is JSONException, is SQLException, is IllegalArgumentException, is IllegalStateException -> unreadable(problem)
                else -> problem
            }
        }
    }

    /** The same on two devices that have nothing to tell each other. */
    suspend fun fingerprint(): String = alone { Merge.fingerprint(database.openHelper.readableDatabase) }

    /** While nothing else is written, and away from the thread that draws. */
    private suspend fun <T> alone(task: suspend () -> T): T = queue.read { withContext(Dispatchers.IO) { task() } }

    private fun unreadable(cause: Exception? = null) = BackupException(BackupException.Problem.UNREADABLE, cause)

    private fun open(file: File): ChessForgeDatabase =
        ChessForgeDatabase.configure(Room.databaseBuilder(context, ChessForgeDatabase::class.java, file.path).setJournalMode(RoomDatabase.JournalMode.TRUNCATE))

    private fun remove(file: File) {
        SQLiteDatabase.deleteDatabase(file)
    }

    /** The version is kept in the head of every SQLite file, see https://www.sqlite.org/fileformat.html. */
    private fun versionOf(file: File): Int = RandomAccessFile(file, "r").use { it.seek(60); it.readInt() }

    /** Reads every row in the way the app will. Whatever does not make sense says so here, while nothing has happened yet. */
    private suspend fun ChessForgeDatabase.readThrough() {
        games().all().forEach { it.toSummary() }
        reviews().observeVerdicts().first()
        reviews().observeCounts(Int.MAX_VALUE).first()
        reviews().observeMoves(Int.MAX_VALUE).first()
        practice().observeExercises().first()
        practice().observeAttempts().first()
        topics().all()
        study().observeLessons().first()
        study().observeTries().first()
        notebook().observeNotes().first()
        notebook().observeRepertoire().first()
        journal().observeEntries().first()
        journal().observeRatings().first()
        twin().observeSeen(Int.MAX_VALUE).first()
    }

    private fun ChessForgeDatabase.contents(madeAt: Long): BackupContents {
        fun count(what: String) = openHelper.readableDatabase.query("SELECT COUNT(*) FROM $what").use { it.moveToFirst(); it.getInt(0) }
        return BackupContents(madeAt, count("games"), count("lessons WHERE learned_at IS NOT NULL AND lesson NOT LIKE '${Question.PREFIX}%'"), count("journal"))
    }

    /** Both have the same tables, because opening a database brings it up to date. */
    private fun copyAll(from: ChessForgeDatabase, to: ChessForgeDatabase) {
        val source = from.openHelper.readableDatabase
        val tables = database.openHelper.readableDatabase.tables()
        to.runInTransaction {
            val target = to.openHelper.writableDatabase
            // Games are what the other tables refer to, in whatever order they come.
            target.execSQL("PRAGMA defer_foreign_keys = TRUE")
            for (table in tables) target.execSQL("DELETE FROM `$table`")
            for (table in tables) source.query("SELECT * FROM `$table`").use { rows ->
                while (rows.moveToNext()) target.insert(table, SQLiteDatabase.CONFLICT_ABORT, rows.values())
            }
        }
    }

    private fun SupportSQLiteDatabase.tables(): List<String> =
        query("SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'room_%' AND name != 'android_metadata'")
            .use { rows -> buildList { while (rows.moveToNext()) add(rows.getString(0)) } }

    private fun Cursor.values() = ContentValues(columnCount).also { values ->
        for (column in 0 until columnCount) {
            val name = "`${getColumnName(column)}`"
            when (getType(column)) {
                Cursor.FIELD_TYPE_NULL -> values.putNull(name)
                Cursor.FIELD_TYPE_INTEGER -> values.put(name, getLong(column))
                Cursor.FIELD_TYPE_FLOAT -> values.put(name, getDouble(column))
                Cursor.FIELD_TYPE_BLOB -> values.put(name, getBlob(column))
                else -> values.put(name, getString(column))
            }
        }
    }

    private fun InputStream.readAtMost(most: Int): ByteArray = ByteArrayOutputStream().also { copyAtMost(most.toLong(), it) }.toByteArray()

    private fun InputStream.copyAtMost(most: Long, destination: OutputStream) {
        val chunk = ByteArray(64 * 1024)
        var left = most
        while (true) {
            val count = read(chunk)
            if (count < 0) return
            left -= count
            if (left < 0) throw unreadable()
            destination.write(chunk, 0, count)
        }
    }

    private companion object {
        const val ABOUT = "about.json"
        const val SETTINGS = "settings.txt"
        const val DATABASE = "chessforge.db"
        const val MADE = "made"
        const val GAMES = "games"
        const val LESSONS = "lessons"
        const val ENTRIES = "entries"

        /** Thousands of reviewed games take less than this. */
        const val MOST_BYTES = 300_000_000L
        const val MOST_TEXT = 100_000
    }
}

private inline fun <T> ChessForgeDatabase.use(block: (ChessForgeDatabase) -> T): T = try {
    block(this)
} finally {
    close()
}
