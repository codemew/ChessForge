package com.chessforge.data

import android.database.SQLException
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.chessforge.player.Confidence
import com.chessforge.player.Outcome
import com.chessforge.player.Progress
import com.chessforge.player.Studied
import com.chessforge.player.Try
import com.chessforge.player.afterExamination
import com.chessforge.player.afterLesson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** How far the player is with a lesson. The lessons themselves come with the app. */
@Entity(tableName = "lessons")
internal data class LessonEntity(
    @PrimaryKey val lesson: String,
    val step: Int,
    val stage: Int? = null,
    @ColumnInfo(name = "due_at") val dueAt: Long? = null,
    @ColumnInfo(name = "learned_at") val learnedAt: Long? = null,
    @ColumnInfo(name = "revised_at") val revisedAt: Long? = null,
) {
    val progress: Progress? get() = if (stage != null && dueAt != null) Progress(stage, dueAt) else null
}

@Entity(tableName = "tries", indices = [Index("task"), Index("topic")])
internal data class TryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val task: String,
    val topic: String,
    @ColumnInfo(name = "at") val atMillis: Long,
    val outcome: Outcome,
    val millis: Long,
    val confidence: Confidence? = null,
)

@Dao
internal interface StudyDao {
    @Query("SELECT * FROM lessons")
    fun observeLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE lesson = :lesson")
    suspend fun find(lesson: String): LessonEntity?

    @Upsert
    suspend fun put(lesson: LessonEntity)

    @Query("SELECT * FROM tries ORDER BY at, id")
    fun observeTries(): Flow<List<TryEntity>>

    @Query("SELECT task, MAX(at) AS at FROM tries GROUP BY task")
    suspend fun seen(): List<Seen>

    @Insert
    suspend fun add(entry: TryEntity)

    @Query("DELETE FROM lessons")
    suspend fun clearLessons()

    @Query("DELETE FROM tries")
    suspend fun clearTries()

    @Transaction
    suspend fun clear() {
        clearLessons()
        clearTries()
    }
}

internal data class Seen(val task: String, val at: Long)

/** What the player has learned in the academy and in training, and how every task went. */
class StudyRepository internal constructor(private val dao: StudyDao, private val queue: StorageQueue, private val clock: () -> Long) {

    /** By the id of the lesson. */
    val lessons: Flow<Map<String, Studied>> = dao.observeLessons().distinctUntilChanged()
        .map { rows -> rows.associate { it.lesson to Studied(it.step, it.progress, it.learnedAt, it.revisedAt) } }

    /** Oldest first. */
    val tries: Flow<List<Try>> = dao.observeTries().distinctUntilChanged()
        .map { rows -> rows.map { Try(it.task, it.topic, it.atMillis, it.outcome, it.millis, it.confidence) } }

    /** When each task was last tried, to choose others next time. */
    suspend fun seenAt(): Map<String, Long> = queue.read { dao.seen().associate { it.task to it.at } }

    fun note(task: String, topic: String, outcome: Outcome, millis: Long, confidence: Confidence? = null) {
        val now = clock()
        write { dao.add(TryEntity(task = task, topic = topic, atMillis = now, outcome = outcome, millis = millis, confidence = confidence)) }
    }

    /** The player has come to page [step] of [lesson]. */
    fun reach(lesson: String, step: Int) = write { dao.put((dao.find(lesson) ?: LessonEntity(lesson, 0)).copy(step = step)) }

    /** The player has done what belongs to [lesson], for the first time or once more. */
    fun finish(lesson: String, outcomes: List<Outcome>) = change(lesson) { before, now -> afterLesson(before, outcomes, now) }

    /** An examination had these tasks about [lesson]. */
    fun examine(lesson: String, outcomes: List<Outcome>) = change(lesson) { before, now -> afterExamination(before, outcomes, now) }

    private fun change(lesson: String, next: (Progress?, Long) -> Progress?) {
        val now = clock()
        write {
            val before = dao.find(lesson) ?: LessonEntity(lesson, 0)
            val after = next(before.progress, now) ?: return@write
            dao.put(
                before.copy(
                    // The next time it is opened, it begins at the beginning.
                    step = 0,
                    stage = after.stage,
                    dueAt = after.dueAtMillis,
                    learnedAt = before.learnedAt ?: now,
                    revisedAt = if (before.learnedAt == null) null else now,
                ),
            )
        }
    }

    private fun write(change: suspend () -> Unit) = queue.write {
        try {
            change()
        } catch (_: SQLException) {
            // The worst that can happen is learning something twice.
        }
    }
}
