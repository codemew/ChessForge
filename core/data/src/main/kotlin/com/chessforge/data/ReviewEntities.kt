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
import com.chessforge.analysis.Quality
import com.chessforge.player.GameDecisions
import com.chessforge.player.JudgedMove
import com.chessforge.player.Measure
import com.chessforge.player.Verdict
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
    /** The [com.chessforge.player.READING_VERSION] that [FindingEntity] and [ObservationEntity] were made with. */
    @ColumnInfo(name = "read_as", defaultValue = "0") val readAs: Int,
)

/** A mistake the coach stopped, which may have been taken back since. Nothing else remembers it. */
@Entity(
    tableName = "warnings",
    primaryKeys = ["game_id", "ply", "position"],
    foreignKeys = [ForeignKey(GameEntity::class, ["id"], ["game_id"], onDelete = ForeignKey.CASCADE)],
)
internal data class WarningEntity(
    @ColumnInfo(name = "game_id") val gameId: String,
    val ply: Int,
    /** Where the move was made, since the game may have taken another path. */
    val position: String,
    val move: String,
    /** The engine's lines after the move, see [encodeLines]. */
    val reply: String,
) {
    /** Database version 2 only knew that there had been a warning. */
    val isKnown: Boolean get() = move.isNotEmpty()
}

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

/** The judgement of one of the player's own moves. Worked out from the review and the warnings. */
@Entity(
    tableName = "findings",
    primaryKeys = ["game_id", "ply"],
    foreignKeys = [ForeignKey(GameEntity::class, ["id"], ["game_id"], onDelete = ForeignKey.CASCADE)],
)
internal data class FindingEntity(
    @ColumnInfo(name = "game_id") val gameId: String,
    val ply: Int,
    /** The position the player faced, without move counters, so that it can be recognised in another game. */
    val position: String,
    val quality: Quality,
    val cause: Cause?,
    val cost: Double,
    /** The coach stopped the move, so any hint came after it. */
    val warned: Boolean,
)

/** An occasion for one of the player model's measures. Worked out from the review and the warnings. */
@Entity(
    tableName = "observations",
    primaryKeys = ["game_id", "ply", "measure"],
    foreignKeys = [ForeignKey(GameEntity::class, ["id"], ["game_id"], onDelete = ForeignKey.CASCADE)],
)
internal data class ObservationEntity(
    @ColumnInfo(name = "game_id") val gameId: String,
    val ply: Int,
    val measure: Measure,
    val happened: Boolean,
)

internal data class CountRow(val gameId: String, val measure: Measure, val occasions: Int, val hits: Int)

internal data class StoppedRow(val ply: Int, val move: String, val moves: String)

/** One of the player's own moves that shows something about them. */
internal data class ExampleRow(val gameId: String, val ply: Int, val cost: Double)

/** Only reviews that still match their game. */
private const val CURRENT = "JOIN games g ON g.id = f.game_id JOIN reviews r ON r.game_id = f.game_id AND r.moves = g.moves " +
    "LEFT JOIN hints h ON h.game_id = f.game_id AND h.ply = f.ply"
private const val LATEST = "SELECT a.id FROM games a JOIN reviews b ON b.game_id = a.id AND b.moves = a.moves WHERE a.human_side IS NOT NULL ORDER BY a.started_at DESC LIMIT :games"

/** After a warning came help too, but the mistake was the player's own. */
private const val HELP = "CASE WHEN f.warned THEN 0 ELSE COALESCE(h.step, 0) END"

@Dao
internal interface ReviewDao {

    @Query("SELECT * FROM reviews WHERE game_id = :gameId")
    suspend fun find(gameId: String): ReviewEntity?

    @Query("SELECT game_id FROM reviews WHERE read_as != :version")
    suspend fun outdated(version: Int): List<String>

    @Upsert
    suspend fun put(review: ReviewEntity)

    @Insert
    suspend fun addFindings(findings: List<FindingEntity>)

    @Insert
    suspend fun addObservations(observations: List<ObservationEntity>)

    @Query("DELETE FROM findings WHERE game_id = :gameId")
    suspend fun clearFindings(gameId: String)

    @Query("DELETE FROM observations WHERE game_id = :gameId")
    suspend fun clearObservations(gameId: String)

    @Transaction
    suspend fun put(review: ReviewEntity, findings: List<FindingEntity>, observations: List<ObservationEntity>) {
        put(review)
        clearFindings(review.gameId)
        clearObservations(review.gameId)
        addFindings(findings)
        addObservations(observations)
    }

    @Query("INSERT INTO hints VALUES (:gameId, :ply, :step) ON CONFLICT DO UPDATE SET step = MAX(step, :step)")
    suspend fun addHint(gameId: String, ply: Int, step: Int)

    /** Before which moves of the game the coach helped. */
    @Query("SELECT ply FROM hints WHERE game_id = :gameId AND step > 0")
    suspend fun helped(gameId: String): List<Int>

    /** The first mistake on a move is the telling one. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addWarning(warning: WarningEntity)

    /** Every move that was stopped, with the game as it went on. */
    @Query("SELECT w.ply, w.move, g.moves FROM warnings w JOIN games g ON g.id = w.game_id WHERE w.move != ''")
    fun observeStopped(): Flow<List<StoppedRow>>

    @Query("SELECT * FROM warnings WHERE game_id = :gameId")
    suspend fun warnings(gameId: String): List<WarningEntity>

    @Query(
        "SELECT f.game_id AS gameId, f.ply, f.quality, f.cause, f.cost, $HELP AS help FROM findings f $CURRENT " +
            "WHERE g.id IN ($LATEST) ORDER BY g.started_at, f.ply",
    )
    fun observeMoves(games: Int): Flow<List<JudgedMove>>

    @Query(
        "SELECT f.game_id AS gameId, o.measure, COUNT(*) AS occasions, SUM(o.happened) AS hits FROM observations o " +
            "JOIN findings f ON f.game_id = o.game_id AND f.ply = o.ply $CURRENT " +
            "WHERE $HELP = 0 AND g.id IN ($LATEST) GROUP BY f.game_id, o.measure ORDER BY g.started_at, f.game_id",
    )
    fun observeCounts(games: Int): Flow<List<CountRow>>

    /** All games, not only the latest, to look back at. */
    @Query(
        "SELECT f.game_id AS gameId, g.started_at AS playedAtMillis, f.quality, f.cause, $HELP > 0 AS isHelped, COUNT(*) AS times, SUM(f.cost) AS cost " +
            "FROM findings f $CURRENT GROUP BY f.game_id, f.quality, f.cause, isHelped ORDER BY g.started_at, f.game_id",
    )
    fun observeVerdicts(): Flow<List<Verdict>>

    @Query(
        "SELECT f.game_id AS gameId, g.started_at AS playedAtMillis, COUNT(*) AS occasions, SUM(o.happened) AS hits FROM observations o " +
            "JOIN findings f ON f.game_id = o.game_id AND f.ply = o.ply $CURRENT " +
            "WHERE $HELP = 0 AND o.measure = 'OVERALL' GROUP BY f.game_id ORDER BY g.started_at, f.game_id",
    )
    fun observeDecisions(): Flow<List<GameDecisions>>

    @Query(
        "SELECT f.game_id AS gameId, f.ply, f.cost FROM observations o JOIN findings f ON f.game_id = o.game_id AND f.ply = o.ply $CURRENT " +
            "WHERE o.measure = :measure AND o.happened = :happened AND $HELP = 0 AND g.id IN ($LATEST) " +
            "ORDER BY g.started_at DESC, f.cost DESC LIMIT :limit",
    )
    suspend fun examples(measure: Measure, happened: Boolean, games: Int, limit: Int): List<ExampleRow>

    @Query(
        "SELECT f.game_id AS gameId, f.ply, f.cost FROM findings f $CURRENT WHERE f.cause = :cause AND $HELP = 0 AND g.id IN ($LATEST) " +
            "ORDER BY g.started_at DESC, f.cost DESC LIMIT :limit",
    )
    suspend fun examples(cause: Cause, games: Int, limit: Int): List<ExampleRow>

    @Query(
        """
        SELECT g.id FROM games g LEFT JOIN reviews r ON r.game_id = g.id AND r.moves = g.moves
        WHERE g.is_over AND g.human_side IS NOT NULL AND g.ply_count > 1 AND r.game_id IS NULL
        ORDER BY g.updated_at DESC
        """,
    )
    fun observeUnreviewed(): Flow<List<String>>

    @Query("DELETE FROM reviews")
    suspend fun clearReviews()

    @Query("DELETE FROM findings")
    suspend fun clearFindings()

    @Query("DELETE FROM observations")
    suspend fun clearObservations()

    @Query("DELETE FROM warnings")
    suspend fun clearWarnings()

    @Query("DELETE FROM hints")
    suspend fun clearHints()

    @Transaction
    suspend fun clear() {
        clearReviews()
        clearFindings()
        clearObservations()
        clearWarnings()
        clearHints()
    }
}
