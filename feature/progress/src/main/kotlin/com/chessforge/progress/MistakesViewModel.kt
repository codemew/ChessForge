package com.chessforge.progress

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Cause
import com.chessforge.data.Example
import com.chessforge.data.PracticeRepository
import com.chessforge.data.ReviewRepository
import com.chessforge.player.Attempt
import com.chessforge.player.Count
import com.chessforge.player.Exercise
import com.chessforge.player.Mastery
import com.chessforge.player.Outcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

/** One of the player's mistakes, and what has become of it. */
@Immutable
data class Entry(
    val exercise: Exercise,
    /** Times it was done again, and how many of them without help. */
    val tries: Count,
)

/** [shown] of all mistakes, the latest first. Null stands for any. */
@Immutable
data class MistakesUi(
    val mastery: Mastery?,
    val cause: Cause?,
    val shown: List<Entry>,
    /** How many there are of each, whatever else is chosen. */
    val masteries: Map<Mastery, Int>,
    val causes: Map<Cause, Int>,
)

/** Every serious mistake the player has made in a reviewed game. */
class MistakesViewModel(practice: PracticeRepository, private val reviews: ReviewRepository) : ViewModel() {

    private val choice = MutableStateFlow<Pair<Mastery?, Cause?>>(null to null)

    val state: StateFlow<MistakesUi?> = combine(practice.exercises, practice.attempts, choice) { exercises, attempts, (mastery, cause) ->
        val entries = entries(exercises, attempts)
        MistakesUi(
            mastery, cause,
            entries.filter { (mastery == null || it.exercise.mastery == mastery) && (cause == null || it.exercise.cause == cause) },
            entries.groupingBy { it.exercise.mastery }.eachCount(),
            entries.groupingBy { it.exercise.cause!! }.eachCount(),
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun choose(mastery: Mastery?) { choice.value = choice.value.copy(first = mastery) }
    fun choose(cause: Cause?) { choice.value = choice.value.copy(second = cause) }

    /** What was played and what would have been better. Read when it is looked at, since there can be hundreds. */
    suspend fun example(entry: Entry): Example? = reviews.example(entry.exercise.gameId, entry.exercise.ply)

    internal companion object {
        /** The same position from several games is one mistake, made several times. */
        fun entries(exercises: List<Exercise>, attempts: List<Attempt>): List<Entry> {
            val tries = attempts.groupBy { it.gameId to it.ply }
            return exercises.filter { it.cause != null }.groupBy { it.position }.values.map { same ->
                val own = same.flatMap { tries[it.gameId to it.ply].orEmpty() }
                val latest = same.maxBy { it.playedAtMillis }
                Entry(
                    latest.copy(times = same.distinctBy { it.gameId }.size, progress = same.firstNotNullOfOrNull { it.progress }),
                    Count(own.size, own.count { it.outcome == Outcome.ALONE }),
                )
            }.sortedByDescending { it.exercise.playedAtMillis }
        }
    }
}
