package com.chessforge.data

import android.database.SQLException
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import com.chessforge.chess.Fen
import com.chessforge.chess.Position
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** What an entry of the journal is. */
enum class EntryKind { PLAN, CANDIDATES, IDEA, MISTAKE, LESSON, OBSERVATION }

/**
 * An entry of the player's journal. It keeps the position itself, so that it still makes sense when the game it was
 * written in has been deleted.
 */
@Entity(tableName = "journal")
internal data class JournalEntity(
    @PrimaryKey val id: String,
    val kind: EntryKind,
    val text: String,
    @ColumnInfo(name = "game_id") val gameId: String?,
    /** After how many moves of the game. */
    val ply: Int?,
    val position: String?,
    @ColumnInfo(name = "written_at") val writtenAt: Long,
    /** When it was last saved, by which the later of two versions is known. 0 in entries from before there were two. */
    @ColumnInfo(name = "changed_at", defaultValue = "0") val changedAt: Long = 0,
)

/** A rating from somewhere else that the player has told the app. */
@Entity(tableName = "ratings")
internal data class RatingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: String,
    val value: Int,
    @ColumnInfo(name = "at") val atMillis: Long,
)

@Dao
internal interface JournalDao {
    @Query("SELECT * FROM journal ORDER BY written_at DESC, id")
    fun observeEntries(): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journal WHERE id = :id")
    suspend fun find(id: String): JournalEntity?

    @Upsert
    suspend fun put(entry: JournalEntity)

    @Query("DELETE FROM journal WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM ratings ORDER BY at, id")
    fun observeRatings(): Flow<List<RatingEntity>>

    @Insert
    suspend fun add(rating: RatingEntity)

    @Query("DELETE FROM ratings WHERE id = :id")
    suspend fun deleteRating(id: Long)
}

data class JournalEntry(
    val id: String,
    val kind: EntryKind,
    val text: String,
    val writtenAtMillis: Long,
    val position: Position? = null,
    val gameId: String? = null,
    val ply: Int? = null,
)

data class Rating(val id: Long, val source: String, val value: Int, val atMillis: Long)

/**
 * What the player writes for themselves, and what others say about their strength. It stays on their own devices: nothing
 * reads it but the journal's own pages, the review of the game it was written in, and a backup the player asks for.
 */
class JournalRepository internal constructor(private val dao: JournalDao, private val deletions: DeletionDao, private val queue: StorageQueue, private val clock: () -> Long) {

    /** Latest first. */
    val entries: Flow<List<JournalEntry>> = dao.observeEntries().distinctUntilChanged().map { entries -> entries.map { it.toEntry() } }

    /** Oldest first. */
    val ratings: Flow<List<Rating>> = dao.observeRatings().distinctUntilChanged().map { ratings -> ratings.map { Rating(it.id, it.source, it.value, it.atMillis) } }

    suspend fun find(id: String): JournalEntry? = queue.read { dao.find(id)?.toEntry() }

    fun save(entry: JournalEntry) {
        val now = clock()
        write {
            dao.put(JournalEntity(entry.id, entry.kind, entry.text, entry.gameId, entry.ply, entry.position?.fen, entry.writtenAtMillis, changedAt = now))
            deletions.revive(Kind.ENTRY, entry.id, now)
        }
    }

    fun delete(id: String) {
        val now = clock()
        write {
            deletions.note(Kind.ENTRY, id, now)
            dao.delete(id)
        }
    }

    fun rate(source: String, value: Int) {
        val now = clock()
        write { dao.add(RatingEntity(source = source, value = value, atMillis = now)) }
    }

    fun delete(rating: Rating) {
        val now = clock()
        write {
            deletions.note(Kind.RATING, Merge.ratingKey(rating.source, rating.value.toLong(), rating.atMillis), now)
            dao.deleteRating(rating.id)
        }
    }

    private fun JournalEntity.toEntry() = JournalEntry(id, kind, text, writtenAt, position?.let(Fen::parseOrNull), gameId, ply)

    private fun write(change: suspend () -> Unit) = queue.write {
        try {
            change()
        } catch (_: SQLException) {
            // The device is full.
        }
    }
}
