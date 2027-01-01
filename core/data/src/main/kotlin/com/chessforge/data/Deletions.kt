package com.chessforge.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Query

/** What can be deleted one by one, and has to stay deleted when another device still has it. */
internal enum class Kind { GAME, NOTE, LINE, ENTRY, RATING, PLAYER }

/**
 * That something was deleted, or came back after that ([isGone] is false then). The latest word counts.
 *
 * @property id what identifies it on every device. Empty for [Kind.PLAYER]: everything that was known about the player.
 */
@Entity(tableName = "deletions", primaryKeys = ["kind", "id"])
internal data class DeletionEntity(
    val kind: Kind,
    val id: String,
    @ColumnInfo(name = "at") val atMillis: Long,
    @ColumnInfo(name = "is_gone") val isGone: Boolean,
)

@Dao
internal interface DeletionDao {
    @Query("INSERT OR REPLACE INTO deletions VALUES (:kind, :id, :at, 1)")
    suspend fun note(kind: Kind, id: String, at: Long)

    /** Whoever saves something again wants it back, on every device. */
    @Query("UPDATE deletions SET is_gone = 0, `at` = :at WHERE kind = :kind AND id = :id AND is_gone")
    suspend fun revive(kind: Kind, id: String, at: Long)
}
