package com.chessforge.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.data.GameRepository
import com.chessforge.data.GameSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

sealed interface LibraryState {
    data object Loading : LibraryState

    /** [deletedId] names a game that is hidden and will be deleted unless the player changes their mind. */
    data class Ready(val games: List<GameSummary>, val deletedId: String?) : LibraryState
}

class LibraryViewModel(private val games: GameRepository) : ViewModel() {

    private val pendingDelete = MutableStateFlow<String?>(null)

    val state: StateFlow<LibraryState> = combine(games.summaries, pendingDelete) { all, deleted ->
        LibraryState.Ready(all.filter { it.plyCount > 0 && it.id != deleted }, deleted)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryState.Loading)

    /** Hides the game at once; it is removed for good by [settleDelete], or when another one is deleted. */
    fun delete(id: String) {
        settleDelete()
        pendingDelete.value = id
    }

    fun undoDelete() = pendingDelete.update { null }

    fun settleDelete() {
        pendingDelete.value?.let(games::delete)
        pendingDelete.value = null
    }

    override fun onCleared() = settleDelete()
}
