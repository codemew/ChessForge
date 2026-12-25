package com.chessforge.play

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.data.GameRepository
import com.chessforge.data.GameSummary
import com.chessforge.game.GameMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** The home screen's one question: is there a game to continue? */
sealed interface HomeState {
    data object Loading : HomeState
    data class Ready(val unfinished: GameSummary?) : HomeState
}

class HomeViewModel(games: GameRepository, private val starter: GameStarter) : ViewModel() {

    val state: StateFlow<HomeState> = games.summaries
        .map { summaries -> HomeState.Ready(summaries.firstOrNull { it.result == null && it.plyCount > 0 }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState.Loading)

    fun start(mode: GameMode): String = starter.start(mode)
}
