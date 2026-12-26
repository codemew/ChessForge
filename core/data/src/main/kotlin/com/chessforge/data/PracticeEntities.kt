package com.chessforge.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.chessforge.analysis.Cause
import com.chessforge.player.Outcome
import kotlinx.coroutines.flow.Flow

/** When an exercise comes back. The exercise is the player's own mistake at this place in the game. */
@Entity(
    tableName = "practice",
    primaryKeys = ["game_id", "ply"],
    foreignKeys = [ForeignKey(GameEntity::class, ["id"], ["game_id"], onDelete = ForeignKey.CASCADE)],
)
internal data class PracticeEntity(
    @ColumnInfo(name = "game_id") val gameId: String,
    val ply: Int,
    val stage: Int,
    @ColumnInfo(name = "due_at") val dueAt: Long,
)

@Entity(
    tableName = "attempts",
    foreignKeys = [ForeignKey(GameEntity::class, ["id"], ["game_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("game_id", "ply")],
)
internal data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "game_id") val gameId: String,
    val ply: Int,
    @ColumnInfo(name = "at") val atMillis: Long,
    val outcome: Outcome,
)

internal data class ExerciseRow(
    val gameId: String,
    val ply: Int,
    val cause: Cause,
    val cost: Double,
    val position: String,
    val playedAt: Long,
    val stage: Int?,
    val dueAt: Long?,
)

@Dao
internal interface PracticeDao {

    @Query(
        """
        SELECT f.game_id AS gameId, f.ply, f.cause, f.cost, f.position, g.started_at AS playedAt, p.stage, p.due_at AS dueAt
        FROM findings f
        JOIN games g ON g.id = f.game_id
        JOIN reviews r ON r.game_id = f.game_id AND r.moves = g.moves
        LEFT JOIN practice p ON p.game_id = f.game_id AND p.ply = f.ply
        WHERE f.quality IN ('MISTAKE', 'BLUNDER') AND f.cause IS NOT NULL
        ORDER BY g.started_at, f.ply
        """,
    )
    fun observeExercises(): Flow<List<ExerciseRow>>

    @Query("SELECT * FROM practice WHERE game_id = :gameId AND ply = :ply")
    suspend fun find(gameId: String, ply: Int): PracticeEntity?

    @Upsert
    suspend fun put(practice: PracticeEntity)

    @Insert
    suspend fun add(attempt: AttemptEntity)

    @Query("SELECT * FROM attempts ORDER BY at, id")
    fun observeAttempts(): Flow<List<AttemptEntity>>

    @Query("DELETE FROM practice")
    suspend fun clearPractice()

    @Query("DELETE FROM attempts")
    suspend fun clearAttempts()

    @Transaction
    suspend fun clear() {
        clearPractice()
        clearAttempts()
    }
}
