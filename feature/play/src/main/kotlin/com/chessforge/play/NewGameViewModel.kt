package com.chessforge.play

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.data.GameRepository
import com.chessforge.data.played
import com.chessforge.player.Played
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class NewGameViewModel(games: GameRepository) : ViewModel() {

    /** The results so far, from which a level can be suggested. Null until they have been read. */
    val results: StateFlow<List<Played>?> =
        games.summaries.map { it.played() }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
