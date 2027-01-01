package com.chessforge.data

import android.database.SQLException
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.chessforge.chess.Move
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineException
import com.chessforge.game.GameRecord
import com.chessforge.opponent.Choice
import com.chessforge.opponent.Look
import com.chessforge.opponent.Twin
import com.chessforge.opponent.choices
import com.chessforge.opponent.lookThrough
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.transformLatest

/** What the player had to choose from in a finished game, see [Look]. It takes the engine to find out, so it is kept. */
@Entity(
    tableName = "looks",
    foreignKeys = [ForeignKey(GameEntity::class, ["id"], ["game_id"], onDelete = ForeignKey.CASCADE)],
)
internal class LooksEntity(
    @PrimaryKey @ColumnInfo(name = "game_id") val gameId: String,
    /** The moves that were looked at. If the game has moved on since, they no longer count. */
    val moves: String,
    @ColumnInfo(typeAffinity = ColumnInfo.BLOB) val scores: ByteArray,
    /** Moves the player found without help. */
    val own: Int,
)

/** What the Twin has learned. Always the same row, and made anew whenever the games have changed. */
@Entity(tableName = "twin")
internal class TwinEntity(
    @PrimaryKey val id: Int,
    /** The games it was learned from, see [TwinRepository]. */
    @ColumnInfo(name = "made_of") val madeOf: String,
    @ColumnInfo(typeAffinity = ColumnInfo.BLOB) val knowledge: ByteArray,
)

internal data class SeenRow(val gameId: String, val own: Int?)

/** The player's latest finished games. Those they left after a move or two say nothing. */
private const val LATEST = "FROM games g LEFT JOIN looks l ON l.game_id = g.id AND l.moves = g.moves " +
    "WHERE g.is_over AND g.human_side IS NOT NULL AND g.ply_count >= 10 ORDER BY g.started_at DESC, g.id LIMIT :games"

@Dao
internal interface TwinDao {
    /** [SeenRow.own] is null for games nobody has looked through as they stand. */
    @Query("SELECT g.id AS gameId, l.own AS own $LATEST")
    fun observeSeen(games: Int): Flow<List<SeenRow>>

    @Query("SELECT * FROM looks WHERE game_id = :gameId")
    suspend fun looks(gameId: String): LooksEntity?

    @Upsert
    suspend fun put(looks: LooksEntity)

    @Query("SELECT * FROM twin")
    suspend fun twin(): TwinEntity?

    @Upsert
    suspend fun put(twin: TwinEntity)

    @Query("DELETE FROM looks WHERE game_id = :gameId")
    suspend fun clearLooks(gameId: String)

    @Query("DELETE FROM looks")
    suspend fun clearLooks()

    @Query("DELETE FROM twin")
    suspend fun clearTwin()

    @Transaction
    suspend fun clear() {
        clearLooks()
        clearTwin()
    }
}

/**
 * How far the Twin has got in learning to play like the player.
 *
 * @property games finished games it knows, and [moves] the player has found in them without help.
 * @property waiting games it has not looked through yet.
 * @property twin null until it is ready, and for the moment it takes to learn from a new game.
 */
data class TwinState(val games: Int, val moves: Int, val waiting: Int, val twin: Twin? = null) {
    /** Whether it knows enough to be played against. */
    val isReady: Boolean get() = games >= Twin.GAMES_NEEDED && moves >= Twin.MOVES_NEEDED

    /** From 0 to 1. */
    val progress: Float get() = minOf(games.toFloat() / Twin.GAMES_NEEDED, moves.toFloat() / Twin.MOVES_NEEDED, 1f)

    companion object {
        val NONE = TwinState(0, 0, 0)
    }
}

/** Teaches the Twin from the player's latest games, and remembers what it has learned. */
@OptIn(ExperimentalCoroutinesApi::class)
class TwinRepository internal constructor(
    private val dao: TwinDao,
    private val games: GameDao,
    private val reviews: ReviewDao,
    private val queue: StorageQueue,
) {
    val state: Flow<TwinState> = dao.observeSeen(Twin.GAMES).distinctUntilChanged().transformLatest { rows ->
        val seen = rows.filter { it.own != null }
        val state = TwinState(seen.count { it.own!! > 0 }, seen.sumOf { it.own!! }, rows.size - seen.size)
        emit(state)
        if (!state.isReady) return@transformLatest
        // While more games are being looked through, learning after each of them would be for nothing.
        if (state.waiting > 0) delay(PATIENCE)
        emit(state.copy(twin = learned(seen.map { it.gameId })))
    }.flowOn(Dispatchers.Default)

    /** The Twin to play against now, null until it is ready. It may not have learned from the very latest game yet, but nobody has to wait. */
    suspend fun current(): Twin? {
        if (!state.first().isReady) return null
        val known = queue.read { dao.twin() }?.takeIf { it.madeOf.startsWith(HEAD) }?.let { Twin.decode(it.knowledge) }
        return known ?: state.first { !it.isReady || it.twin != null }.twin
    }

    /** Looks through finished games for as long as this is not cancelled, the latest first. */
    suspend fun study(engine: ChessEngine) {
        val given = mutableSetOf<String>()
        try {
            dao.observeSeen(Twin.GAMES).conflate().collect { rows ->
                for (row in rows) {
                    if (row.own != null || !given.add(row.gameId)) continue
                    val record = queue.read { games.readable(row.gameId) } ?: continue
                    save(record, engine.lookThrough(record.game, record.mode.ownSide ?: continue))
                }
            }
        } catch (_: EngineException) {
            // It is tried again the next time.
        }
    }

    private suspend fun save(record: GameRecord, looks: List<Look>) = queue.read {
        val scores = Look.encode(looks)
        try {
            dao.put(LooksEntity(record.id, record.game.movesText(), scores, own = ownChoices(record, scores).size))
        } catch (_: SQLException) {
            // The game has been deleted, or the device is full. Then it is looked at another time.
        }
    }

    private suspend fun learned(gameIds: List<String>): Twin {
        val madeOf = HEAD + gameIds.joinToString(" ")
        queue.read { dao.twin() }?.takeIf { it.madeOf == madeOf }?.let { row -> Twin.decode(row.knowledge)?.let { return it } }
        val choices = queue.read {
            gameIds.asReversed().mapNotNull { id ->
                val record = games.readable(id) ?: return@mapNotNull null
                dao.looks(id)?.takeIf { it.moves == record.game.movesText() }?.let { ownChoices(record, it.scores) }
            }
        }
        val twin = Twin.learn(choices)
        queue.write {
            try {
                dao.put(TwinEntity(0, madeOf, twin.encode()))
            } catch (_: SQLException) {
                // It can learn the same again.
            }
        }
        return twin
    }

    /** What the player chose without help. Where the coach stopped a mistake, that was their choice and not what they played instead. */
    private suspend fun ownChoices(record: GameRecord, scores: ByteArray): List<Choice> {
        val side = record.mode.ownSide ?: return emptyList()
        val warnings = reviews.warnings(record.id)
        val helped = reviews.helped(record.id)
        return record.game.choices(side, scores).orEmpty().mapNotNull { (ply, choice) ->
            val warning = warnings.firstOrNull { it.ply == ply + 1 && it.position == choice.position.fen }
            when {
                warning != null -> if (warning.isKnown) choice.but(Move.parseUci(warning.move)) else null
                ply + 1 in helped -> null
                else -> choice
            }
        }
    }

    private companion object {
        const val PATIENCE = 5_000L
        const val HEAD = "${Twin.VERSION} "
    }
}
