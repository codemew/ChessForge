package com.chessforge.play

import com.chessforge.analysis.Quality
import com.chessforge.chess.Fen
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.game.Game
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class MilestonesTest {

    /** What is reached after each move of a game of White's, all of whose moves were judged as [quality] says. */
    private fun reached(game: Game, quality: (Int) -> Quality? = { null }): List<Milestone?> =
        (1..game.plies.size).map { count -> milestoneAt(game.plies.take(count), Side.WHITE, (1..count).mapNotNull { ply -> quality(ply)?.let { ply to it } }.toMap()) }

    private fun from(fen: String, moves: String) = moves.split(' ').fold(Game.new(Fen.parse(fen))) { game, san -> game.play(San.parse(game.position, san)!!) }

    @Test
    fun `good moves in a row are noticed, but not all the time`() {
        val game = TestGames.game("e4 e5 a3 a6 b3 b6 c3 c6 d3 d6 f3 f6 g3 g6 h3 h6 a4 a5 b4 b5 Ke2 Ke7 Ke1 Ke8 Nd2 Nd7 Nb1 Nb8 Nd2 Nd7 Nb1 Nb8 Nd2 Nd7 Kf2 Kf7")
        val seen = reached(game) { Quality.GOOD }
        fun streaks(seen: List<Milestone?>) = seen.withIndex().filter { it.value == Milestone.STREAK }.map { it.index / 2 + 1 }
        assertThat(streaks(seen)).containsExactly(6, 12)
        // After a slip the counting starts again.
        assertThat(streaks(reached(game) { if (it == 11) Quality.MISTAKE else Quality.GOOD })).containsExactly(12, 18)
        // Where nobody has watched there is nothing to count.
        assertThat(reached(game)).doesNotContain(Milestone.STREAK)
    }

    @Test
    fun `the best move after a mistake is a recovery`() {
        val game = TestGames.game("e4 e5 a3 a6 b3")
        assertThat(reached(game) { if (it == 3) Quality.MISTAKE else Quality.BEST }.last()).isEqualTo(Milestone.RECOVERED)
        // Whoever is not told about a slip is not told that it is over either.
        assertThat(reached(game) { if (it == 3) Quality.INACCURACY else Quality.BEST }.last()).isNull()
    }

    @Test
    fun `the last knight or bishop to leave home completes the team`() {
        val seen = reached(TestGames.game("e4 e5 Nf3 Nc6 Bc4 Bc5 d3 d6 Nc3 Nf6 Be3 Bg4 Rg1 a6"))
        assertThat(seen.indexOf(Milestone.ALL_OUT)).isEqualTo(10)
        assertThat(seen.count { it == Milestone.ALL_OUT }).isEqualTo(1)
    }

    @Test
    fun `who was behind and no longer is has come back`() {
        // Two pawns behind for two moves, and then the pawn takes the knight.
        val back = reached(from("4k2r/pp6/8/4n3/8/8/5PPP/3R2K1 w k - 0 1", "h3 Ke7 f4 Rh6 fxe5 Ke8 g4"))
        assertThat(back.withIndex().filter { it.value == Milestone.COMEBACK }.map { it.index }).containsExactly(4)
        // To take back at once is no comeback.
        val trade = reached(TestGames.game("e4 e5 Nf3 Nc6 Bb5 a6 Bxc6 dxc6 Nxe5"))
        assertThat(trade).doesNotContain(Milestone.COMEBACK)
    }

    @Test
    fun `the endgame is announced once`() {
        val seen = reached(from("r3k3/pp6/8/8/8/8/PP6/R3KQ1q w - - 0 1", "Qxh1 Ke7 Qe4+ Kd6 Qxb7 Rf8 Qxa7 Rf7 Qxf7 Kc6 Qf3+ Kd6"))
        assertWithMessage("$seen").that(seen.count { it == Milestone.ENDGAME }).isAtMost(1)
        val quiet = reached(from("r3k3/pp6/8/8/8/8/PP6/R3K3 w - - 0 1", "Kd2 Kd7 Kd3 Kd6"))
        assertThat(quiet).doesNotContain(Milestone.ENDGAME)
    }

    @Test
    fun `a piece that moves for the third time in a row is teased, once`() {
        val seen = reached(TestGames.game("Nf3 a6 Nd4 a5 Nb5 a4 Nd4 a3 Nf3 h6"))
        assertThat(seen.withIndex().filter { it.value == Milestone.FLYER }.map { it.index }).containsExactly(4)
    }
}
