package com.chessforge.data

import android.content.Context
import android.database.SQLException
import com.chessforge.chess.Position
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.GameResult
import com.chessforge.game.GameStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** What a list needs to know about a game. */
data class GameSummary(
    val id: String,
    val mode: GameMode,
    val position: Position,
    val plyCount: Int,
    val result: GameResult?,
    val updatedAtMillis: Long,
)

/**
 * Stores games on the device.
 *
 * Reads and writes pass through one queue in the order they were requested, so opening a game always sees
 * its latest move, even if the screen that saved it has just closed.
 *
 * @param scope must outlive every screen, or the last moves of a game could be lost.
 */
class GameRepository internal constructor(
    private val dao: GameDao,
    scope: CoroutineScope,
) : GameStore {

    constructor(context: Context, scope: CoroutineScope) : this(ChessForgeDatabase.open(context).games(), scope)

    private val queue = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    init {
        scope.launch { for (task in queue) task() }
    }

    /** Most recently played first. */
    val summaries: Flow<List<GameSummary>> = dao.observeAll().map { games -> games.map { it.toSummary() } }

    private val mutableSaveFailed = MutableStateFlow(false)

    /** True while the latest change could not be written, typically because the device is full. */
    val saveFailed: StateFlow<Boolean> = mutableSaveFailed.asStateFlow()

    override fun save(record: GameRecord) = write { dao.upsert(record.toEntity()) }

    fun delete(id: String) = write { dao.delete(id) }

    /** Null if there is no such game. */
    suspend fun load(id: String): GameRecord? = inOrder { dao.find(id)?.toRecord() }

    /** Every stored game, oldest first. */
    suspend fun loadAll(): List<GameRecord> = inOrder { dao.all().map { it.toRecord() } }

    private fun write(change: suspend () -> Unit) {
        queue.trySend {
            mutableSaveFailed.value = try {
                change()
                false
            } catch (_: SQLException) {
                true
            }
        }
    }

    private suspend fun <T> inOrder(read: suspend () -> T): T {
        val result = CompletableDeferred<Result<T>>()
        queue.trySend { result.complete(runCatching { read() }) }
        return result.await().getOrThrow()
    }
}
