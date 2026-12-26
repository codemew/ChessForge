package com.chessforge.data

import android.database.SQLException
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import com.chessforge.analysis.Memory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Something the coach has told the player: an opening, a trap, a piece of advice. */
@Entity(tableName = "topics")
internal data class TopicEntity(
    @PrimaryKey val topic: String,
    val times: Int,
    @ColumnInfo(name = "last_at") val lastAt: Long,
)

@Dao
internal interface TopicDao {
    @Query("SELECT * FROM topics")
    suspend fun all(): List<TopicEntity>

    @Query("SELECT * FROM topics")
    fun observe(): Flow<List<TopicEntity>>

    @Query("INSERT INTO topics VALUES (:topic, 1, :at) ON CONFLICT DO UPDATE SET times = times + 1, last_at = :at")
    suspend fun add(topic: String, at: Long)

    @Query("SELECT COUNT(*) FROM games WHERE human_side IS NOT NULL AND started_at > :at AND id != :except")
    suspend fun gamesSince(at: Long, except: String): Int

    @Query("DELETE FROM topics")
    suspend fun clear()
}

/** Remembers what the coach has already told the player, so that it has something new to say in the next game. */
class TeachingRepository internal constructor(private val dao: TopicDao, private val queue: StorageQueue, private val clock: () -> Long) {

    /** How often each topic has come up. */
    val topics: Flow<Map<String, Int>> = dao.observe().distinctUntilChanged().map { topics -> topics.associate { it.topic to it.times } }

    /** The coach's memory for the game with this id. */
    suspend fun memoryFor(gameId: String): Memory = queue.read {
        val topics = dao.all()
        val lastOffer = topics.firstOrNull { it.topic == Memory.OFFER }?.lastAt
        Stored(topics.associate { it.topic to it.times }.toMutableMap(), if (lastOffer == null) Int.MAX_VALUE else dao.gamesSince(lastOffer, gameId))
    }

    fun note(topic: String) {
        val now = clock()
        queue.write {
            try {
                dao.add(topic, now)
            } catch (_: SQLException) {
                // The worst that can happen is hearing something twice.
            }
        }
    }

    private inner class Stored(private val times: MutableMap<String, Int>, override val gamesSinceOffer: Int) : Memory {
        override fun times(topic: String) = times[topic] ?: 0
        override fun note(topic: String) {
            times[topic] = times(topic) + 1
            this@TeachingRepository.note(topic)
        }
    }
}
