package com.chessforge.data

import android.database.SQLException
import com.chessforge.chess.Position
import com.chessforge.player.Attempt
import com.chessforge.player.Exercise
import com.chessforge.player.Outcome
import com.chessforge.player.Progress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** The player's own mistakes as exercises, when each comes back, and how it went every time. */
class PracticeRepository internal constructor(private val dao: PracticeDao, private val queue: StorageQueue) {

    /** Every mistake in a reviewed game, oldest first. */
    val exercises: Flow<List<Exercise>> = dao.observeExercises().distinctUntilChanged().map { rows ->
        rows.map { row ->
            val progress = if (row.stage != null && row.dueAt != null) Progress(row.stage, row.dueAt) else null
            Exercise(row.gameId, row.ply, row.cause, row.cost, row.position, row.playedAt, progress)
        }
    }

    /** The mistakes that were made in [position], however the games came to it. */
    suspend fun mistakesIn(position: Position): List<Exercise> = position.repetitionKey.let { key -> exercises.first().filter { it.position == key } }

    /** Oldest first. */
    val attempts: Flow<List<Attempt>> = dao.observeAttempts().distinctUntilChanged()
        .map { rows -> rows.map { Attempt(it.gameId, it.ply, it.atMillis, it.outcome) } }

    fun note(exercise: Exercise, outcome: Outcome, nowMillis: Long) = queue.write {
        try {
            val before = dao.find(exercise.gameId, exercise.ply)?.let { Progress(it.stage, it.dueAt) }
            val after = Progress.after(before, outcome, nowMillis)
            dao.add(AttemptEntity(gameId = exercise.gameId, ply = exercise.ply, atMillis = nowMillis, outcome = outcome))
            dao.put(PracticeEntity(exercise.gameId, exercise.ply, after.stage, after.dueAtMillis))
        } catch (_: SQLException) {
            // The exercise will simply come up again.
        }
    }
}
