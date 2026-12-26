package com.chessforge.play

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.data.GameRepository
import com.chessforge.data.GameSummary
import com.chessforge.data.PracticeRepository
import com.chessforge.player.queue
import com.chessforge.player.startOfDay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** The home screen's one question: is there a game to continue? */
sealed interface HomeState {
    data object Loading : HomeState

    /** [exercises] is how many positions are waiting to be practised. */
    data class Ready(val unfinished: GameSummary?, val exercises: Int = 0) : HomeState
}

class HomeViewModel(games: GameRepository, practice: PracticeRepository, private val clock: () -> Long) : ViewModel() {

    val state: StateFlow<HomeState> = combine(games.summaries, practice.exercises, practice.attempts) { summaries, exercises, attempts ->
        val now = clock()
        HomeState.Ready(
            summaries.firstOrNull { it.result == null && it.plyCount > 0 },
            queue(exercises, attempts, focus = null, now, startOfDay(now)).size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState.Loading)
}
