package com.chessforge.play

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.data.GameRepository
import com.chessforge.data.ReviewRepository
import com.chessforge.data.TwinState
import com.chessforge.data.played
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Style
import com.chessforge.player.Challenge
import com.chessforge.player.beatenStyles
import com.chessforge.player.nextChallenge
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** What is known before a new game. [challenge] is null while there are no results to go by. */
@Immutable
data class NewGameState(
    val challenge: Challenge?,
    val twin: TwinState = TwinState.NONE,
    /** The styles beaten at each level or above. */
    val beaten: Map<ComputerLevel, Set<Style>> = emptyMap(),
)

class NewGameViewModel(games: GameRepository, reviews: ReviewRepository, twin: Flow<TwinState>) : ViewModel() {

    /** Null until everything has been read. */
    val state: StateFlow<NewGameState?> = combine(games.summaries, reviews.player, twin) { summaries, player, twin ->
        val played = summaries.played()
        NewGameState(if (played.isEmpty()) null else nextChallenge(played, player.focus), twin, ComputerLevel.entries.associateWith { beatenStyles(played, it) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
