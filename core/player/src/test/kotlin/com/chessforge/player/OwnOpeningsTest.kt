package com.chessforge.player

import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.game.Game
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OwnOpeningsTest {

    private fun game(moves: String) = moves.split(' ').fold(Game.new()) { game, san -> game.play(San.parse(game.position, san)!!) }

    /** White's games, each with how often it was played. */
    private fun known(vararg games: Pair<String, Int>) =
        OwnOpenings(games.flatMap { (moves, times) -> List(times) { Side.WHITE to game(moves).resign(Side.BLACK) } })

    @Test
    fun `leaving one's habit is news with the move that leaves it`() {
        val own = known("e4 e5 Nf3 Nc6 Bb5" to 5)
        assertThat(own.noveltyIn(game("e4 e5 Nf3 Nc6 Bb5"), Side.WHITE)).isNull()
        assertThat(own.noveltyIn(game("e4 e5 Nf3 Nc6 Bc4"), Side.WHITE)).isEqualTo(5)
        assertThat(own.noveltyIn(game("d4 d5 c4"), Side.WHITE)).isEqualTo(1)
        assertThat(own.noveltyIn(game("e4 c5 Nf3 d6"), Side.WHITE)).isEqualTo(2)
    }

    @Test
    fun `without a habit there is nothing to leave`() {
        assertThat(OwnOpenings(emptyList()).noveltyIn(game("e4 e5"), Side.WHITE)).isNull()
        assertThat(known("e4 e5" to 2).noveltyIn(game("d4 d5"), Side.WHITE)).isNull()
        // Whoever plays now this, now that is not surprised by a third move of their own.
        assertThat(known("e4 e5" to 3, "d4 d5" to 3).noveltyIn(game("c4 e5"), Side.WHITE)).isNull()
        // A move that has been met before is not new, however rare.
        assertThat(known("e4 e5" to 9, "e4 c5" to 1).noveltyIn(game("e4 c5"), Side.WHITE)).isNull()
    }
}
