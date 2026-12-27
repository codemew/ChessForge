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
import com.chessforge.player.Experience
import com.chessforge.player.beatenStyles
import com.chessforge.player.nextChallenge
import com.chessforge.player.startLevel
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
    /** Whom to begin with as long as there is no [challenge]. */
    val start: ComputerLevel = ComputerLevel.LEVEL_2,
    /** Whether nothing at all is known about how well the player plays, so that it is worth asking. */
    val isStranger: Boolean = false,
    /** What they have said, if they have been asked before. */
    val experience: Experience? = null,
)

class NewGameViewModel(games: GameRepository, reviews: ReviewRepository, twin: Flow<TwinState>, experience: Flow<Experience?>) : ViewModel() {

    /** Null until everything has been read. */
    val state: StateFlow<NewGameState?> = combine(games.summaries, reviews.player, twin, experience) { summaries, player, twin, said ->
        val played = summaries.played()
        val start = startLevel(said, player.strength)
        NewGameState(
            if (played.isEmpty()) null else nextChallenge(played, player.focus, start), twin, ComputerLevel.entries.associateWith { beatenStyles(played, it) },
            start, isStranger = played.isEmpty() && player.strength == null, said,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
