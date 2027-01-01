package com.chessforge.data

import android.database.SQLException
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.GameResult
import com.chessforge.game.GameStore
import com.chessforge.player.Played
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

/** What a list needs to know about a game. */
data class GameSummary(
    val id: String,
    val mode: GameMode,
    val position: Position,
    val plyCount: Int,
    val result: GameResult?,
    val updatedAtMillis: Long,
    val startedAtMillis: Long = updatedAtMillis,
) {
    /** The day it belongs to: a game from elsewhere keeps its own, whenever it was written down. */
    val playedAtMillis: Long get() = if (mode is GameMode.Imported) startedAtMillis else updatedAtMillis
}

/** The results against the computer, oldest first. */
fun List<GameSummary>.played(): List<Played> = sortedBy { it.updatedAtMillis }.mapNotNull { game ->
    val mode = game.mode as? GameMode.VersusComputer ?: return@mapNotNull null
    val result = game.result ?: return@mapNotNull null
    Played(
        mode.level,
        score = when (result.winner) {
            null -> 0.5
            mode.humanSide -> 1.0
            else -> 0.0
        },
        style = mode.style,
        atMillis = game.updatedAtMillis,
    )
}

/**
 * Stores games on the device. Opening a game always sees its latest move, even if the screen that saved it
 * has just closed.
 */
class GameRepository internal constructor(
    private val dao: GameDao,
    private val deletions: DeletionDao,
    private val queue: StorageQueue,
    private val clock: () -> Long,
) : GameStore {

    /** Most recently played first. */
    val summaries: Flow<List<GameSummary>> = dao.observeAll().map { games -> games.map { it.toSummary() } }

    private val mutableSaveFailed = MutableStateFlow(false)

    /** True while the latest change could not be written, typically because the device is full. */
    val saveFailed: StateFlow<Boolean> = mutableSaveFailed.asStateFlow()

    override fun save(record: GameRecord) {
        val now = clock()
        write {
            dao.upsert(record.toEntity())
            deletions.revive(Kind.GAME, record.id, now)
        }
    }

    fun delete(id: String) {
        val now = clock()
        write {
            deletions.note(Kind.GAME, id, now)
            dao.delete(id)
        }
    }

    /** Null if there is no such game. */
    suspend fun load(id: String): GameRecord? = queue.read { dao.find(id)?.toRecord() }

    /** Every stored game, oldest first. */
    suspend fun loadAll(): List<GameRecord> = queue.read { dao.all().map { it.toRecord() } }

    /** How the player's finished games with [side] began: their first [plies] moves, with the result of the whole game. Much quicker than [loadAll]. */
    suspend fun beginnings(side: Side, plies: Int): List<Game> = queue.read { dao.finished(side, Position.START.fen).mapNotNull { it.beginning(plies) } }

    private fun write(change: suspend () -> Unit) = queue.write {
        mutableSaveFailed.value = try {
            change()
            false
        } catch (_: SQLException) {
            true
        }
    }
}
