package com.chessforge.data

import android.database.SQLException
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import com.chessforge.chess.Move
import com.chessforge.chess.MoveTree
import com.chessforge.chess.Pgn
import com.chessforge.chess.PgnReader
import com.chessforge.chess.Side
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Variations somebody wanted to keep, as PGN, so that nothing is lost if the app reads them differently one day. */
@Entity(tableName = "notes")
internal data class NoteEntity(
    @PrimaryKey val id: String,
    val name: String,
    val pgn: String,
    /** The game it came from, and after how many moves the variations begin; null for a position of its own. */
    @ColumnInfo(name = "game_id") val gameId: String?,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

/** A line the player wants to know by heart. */
@Entity(tableName = "repertoire", primaryKeys = ["side", "line"])
internal data class RepertoireEntity(
    val side: Side,
    /** Space-separated UCI moves from the start of the game. */
    val line: String,
    val name: String,
    @ColumnInfo(name = "added_at") val addedAt: Long,
)

@Dao
internal interface NotebookDao {
    @Query("SELECT * FROM notes ORDER BY updated_at DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun find(id: String): NoteEntity?

    @Upsert
    suspend fun put(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("SELECT * FROM repertoire ORDER BY added_at, line")
    fun observeRepertoire(): Flow<List<RepertoireEntity>>

    @Upsert
    suspend fun put(line: RepertoireEntity)

    @Query("DELETE FROM repertoire WHERE side = :side AND line = :line")
    suspend fun deleteLine(side: Side, line: String)
}

/** A saved tree of variations. */
data class Note(val id: String, val name: String, val tree: MoveTree, val gameId: String?, val updatedAtMillis: Long)

/** A line of the player's own repertoire. */
data class RepertoireLine(val side: Side, val moves: List<Move>, val name: String, val addedAtMillis: Long) {
    /** What it is called among everything that is learned and comes back; see [StudyRepository.lessons]. */
    val lesson: String get() = "line:$side:" + moves.joinToString(" ") { it.uci }
}

/** What the player has worked out and wants to keep: variations, and openings for either side. */
class NotebookRepository internal constructor(private val dao: NotebookDao, private val deletions: DeletionDao, private val queue: StorageQueue, private val clock: () -> Long) {

    /** Latest first. */
    val notes: Flow<List<Note>> = dao.observeNotes().distinctUntilChanged().map { notes -> notes.mapNotNull { it.toNote() } }

    /** Oldest first. */
    val repertoire: Flow<List<RepertoireLine>> = dao.observeRepertoire().distinctUntilChanged().map { lines ->
        lines.map { RepertoireLine(it.side, it.line.split(' ').map(Move::parseUci), it.name, it.addedAt) }
    }

    suspend fun find(id: String): Note? = queue.read { dao.find(id)?.toNote() }

    fun save(id: String, name: String, tree: MoveTree, gameId: String?) {
        val now = clock()
        write {
            dao.put(NoteEntity(id, name, Pgn.write(listOf("Event" to name), tree), gameId, now))
            deletions.revive(Kind.NOTE, id, now)
        }
    }

    fun delete(id: String) {
        val now = clock()
        write {
            deletions.note(Kind.NOTE, id, now)
            dao.deleteNote(id)
        }
    }

    fun keep(side: Side, moves: List<Move>, name: String) {
        val now = clock()
        val line = moves.joinToString(" ") { it.uci }
        write {
            dao.put(RepertoireEntity(side, line, name, now))
            deletions.revive(Kind.LINE, Merge.lineKey(side.name, line), now)
        }
    }

    fun drop(line: RepertoireLine) {
        val now = clock()
        val moves = line.moves.joinToString(" ") { it.uci }
        write {
            deletions.note(Kind.LINE, Merge.lineKey(line.side.name, moves), now)
            dao.deleteLine(line.side, moves)
        }
    }

    private fun NoteEntity.toNote(): Note? {
        val game = PgnReader.read(pgn).firstOrNull() ?: return null
        return Note(id, name, MoveTree(game.start, game.branches, game.introduction), gameId, updatedAt)
    }

    private fun write(change: suspend () -> Unit) = queue.write {
        try {
            change()
        } catch (_: SQLException) {
            // The device is full. The variations are still on the board.
        }
    }
}
