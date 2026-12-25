package com.chessforge.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.chessforge.analysis.Cause
import com.chessforge.analysis.Phase
import com.chessforge.analysis.Quality
import com.chessforge.analysis.ReviewedMove
import kotlinx.coroutines.flow.Flow

/** The engine's evaluation of every position of a finished game. */
@Entity(
    tableName = "reviews",
    foreignKeys = [ForeignKey(GameEntity::class, ["id"], ["game_id"], onDelete = ForeignKey.CASCADE)],
)
internal data class ReviewEntity(
    @PrimaryKey @ColumnInfo(name = "game_id") val gameId: String,
    /** The moves that were reviewed. If the game has moved on since, the review no longer counts. */
    val moves: String,
    /** See [encodeLines]; one text line per position. */
    val evaluations: String,
)

/** The judgement of one of the player's own moves. */
@Entity(
    tableName = "findings",
    primaryKeys = ["game_id", "ply"],
    foreignKeys = [ForeignKey(GameEntity::class, ["id"], ["game_id"], onDelete = ForeignKey.CASCADE)],
)
internal data class FindingEntity(
    @ColumnInfo(name = "game_id") val gameId: String,
    val ply: Int,
    val quality: Quality,
    val cause: Cause?,
    val phase: Phase,
    val cost: Double,
    /** Made while playing, when the coach stopped the move. It may have been taken back since. */
    val warned: Boolean,
)

/** The furthest step of a hint seen before a move. */
@Entity(
    tableName = "hints",
    primaryKeys = ["game_id", "ply"],
    foreignKeys = [ForeignKey(GameEntity::class, ["id"], ["game_id"], onDelete = ForeignKey.CASCADE)],
)
internal data class HintEntity(
    @ColumnInfo(name = "game_id") val gameId: String,
    val ply: Int,
    val step: Int,
)

@Dao
internal interface ReviewDao {

    @Query("SELECT * FROM reviews WHERE game_id = :gameId")
    suspend fun find(gameId: String): ReviewEntity?

    @Upsert
    suspend fun put(review: ReviewEntity)

    /** The first mistake on a move is the telling one. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFindings(findings: List<FindingEntity>)

    @Query("DELETE FROM findings WHERE game_id = :gameId AND NOT warned")
    suspend fun clearFindings(gameId: String)

    @Transaction
    suspend fun put(review: ReviewEntity, findings: List<FindingEntity>) {
        put(review)
        clearFindings(review.gameId)
        addFindings(findings)
    }

    @Query("INSERT INTO hints VALUES (:gameId, :ply, :step) ON CONFLICT DO UPDATE SET step = MAX(step, :step)")
    suspend fun addHint(gameId: String, ply: Int, step: Int)

    /** Only from games whose review is up to date: warnings alone would show nothing but mistakes. */
    @Query(
        """
        SELECT f.game_id AS gameId, f.ply, f.quality, f.cause, f.phase, f.cost,
               CASE WHEN f.warned THEN 0 ELSE COALESCE(h.step, 0) END AS help
        FROM findings f
        JOIN games g ON g.id = f.game_id
        JOIN reviews r ON r.game_id = f.game_id AND r.moves = g.moves
        LEFT JOIN hints h ON h.game_id = f.game_id AND h.ply = f.ply
        ORDER BY g.started_at, f.ply
        """,
    )
    fun observeMoves(): Flow<List<ReviewedMove>>

    @Query(
        """
        SELECT g.id FROM games g LEFT JOIN reviews r ON r.game_id = g.id AND r.moves = g.moves
        WHERE g.is_over AND g.human_side IS NOT NULL AND g.ply_count > 1 AND r.game_id IS NULL
        ORDER BY g.updated_at DESC
        """,
    )
    fun observeUnreviewed(): Flow<List<String>>
}
