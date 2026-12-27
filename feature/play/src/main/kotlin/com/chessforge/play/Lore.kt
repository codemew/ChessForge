package com.chessforge.play

import androidx.compose.runtime.Immutable
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.game.Game
import com.chessforge.knowledge.NamedOpening
import com.chessforge.knowledge.NamedVariation
import com.chessforge.knowledge.Variations
import com.chessforge.player.OwnOpenings

/** Something about the opening that somebody who knows the books, and the player, would notice after [plies] moves. */
@Immutable
data class Noticed(
    val plies: Int,
    /** The variation that has begun with the last move. */
    val entered: NamedVariation? = null,
    /** Whether the last move was the first one that is new to the player, see [OwnOpenings.noveltyIn]. */
    val isNew: Boolean = false,
) {
    companion object {
        val NOTHING = Noticed(plies = -1)
    }
}

/** What Professor Hoot knows about openings, and about those of this player with the colour they have. */
class Lore(private val nameOf: (Position) -> NamedOpening?, private val variations: Variations, private val own: OwnOpenings?) {

    fun about(game: Game, side: Side): Noticed {
        val plies = game.plies.size
        if (game.start != Position.START || plies == 0 || plies > LONGEST) return Noticed(plies)
        return Noticed(plies, variations.enteredWith(game.plies.map { nameOf(it.after) }), isNew = own?.noveltyIn(game, side) == plies)
    }

    private companion object {
        /** In moves of both sides. No opening has a name for longer. */
        const val LONGEST = 40
    }
}
