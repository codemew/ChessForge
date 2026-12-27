package com.chessforge.analysis

import com.chessforge.chess.Fen
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.game.Game
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class DeedTest {

    /** What the last of these moves is. */
    private fun deeds(moves: String, fen: String? = null): List<Deed> =
        Deed.of(moves.split(' ').fold(Game.new(fen?.let(Fen::parse) ?: Position.START)) { game, san -> game.play(checkNotNull(San.parse(game.position, san)) { san }) }.plies)

    @Test
    fun `every kind of move is told from the others`() {
        val examples = listOf(
            Triple(Deed.UNDERPROMOTION, "e8=N+", "8/2k1P3/8/8/8/8/8/4K3 w - - 0 1"),
            Triple(Deed.PROMOTION, "a8=Q", "8/P1k5/8/8/8/8/8/4K3 w - - 0 1"),
            Triple(Deed.DOUBLE_CHECK, "Nd6+", "4k3/8/8/8/4N3/8/8/4R1K1 w - - 0 1"),
            Triple(Deed.EN_PASSANT, "e4 a6 e5 d5 exd6", null),
            Triple(Deed.CASTLING, "e4 e5 Nf3 Nc6 Bc4 Bc5 O-O", null),
            Triple(Deed.OFFER, "e4 e5 Nf3 d6 Bc4 Bg4 Bxf7+", null),
            Triple(Deed.FORK, "Nc7", "r3q1k1/8/8/3N4/8/8/8/7K w - - 0 1"),
            Triple(Deed.CHECK, "e4 f6 d4 g5 Qh5", null),
            Triple(Deed.QUEENS_OFF, "e4 e5 d4 exd4 Qxd4 Qf6 Qxf6 Nxf6", null),
            Triple(Deed.RECAPTURE, "e4 d5 exd5 Qxd5", null),
            Triple(Deed.SNATCH, "e4 e5 Nf3 h6 Nxe5", null),
            Triple(Deed.TRADE, "e4 e5 Nf3 Nc6 Bb5 a6 Bxc6", null),
            Triple(Deed.CAPTURE, "e4 d5 exd5", null),
            Triple(Deed.ALMOST_A_QUEEN, "a7", "8/8/P1k5/8/8/8/8/4K3 w - - 0 1"),
            Triple(Deed.OUT_OF_CHECK, "e4 d6 d4 h6 Bb5+ c6", null),
            Triple(Deed.ESCAPE, "e4 e5 Bc4 Nf6 a3 d5 Ba2", null),
            Triple(Deed.ATTACK, "a3 Nc6 d4 a6 d5", null),
            Triple(Deed.SEVENTH_RANK, "Rd7", "6k1/5ppp/8/8/8/8/5PPP/3R2K1 w - - 0 1"),
            Triple(Deed.OUTPOST, "Nd5", "r4rk1/pp3ppp/3p4/4p3/4P3/2N5/PPP2PPP/R4RK1 w - - 0 1"),
            Triple(Deed.KING_JOINS_IN, "Kd2", "4k3/pp6/8/8/8/8/PP6/3K4 w - - 0 1"),
            Triple(Deed.KING_WALK, "e4 e5 Ke2", null),
            Triple(Deed.EARLY_QUEEN, "e4 e6 Qe2", null),
            Triple(Deed.FIANCHETTO, "g3 e5 Bg2", null),
            Triple(Deed.DEVELOPMENT, "Nf3", null),
            Triple(Deed.KNIGHT_ON_THE_RIM, "Nh3", null),
            Triple(Deed.PAWN_MARCH, "h4 e6 h5", null),
            Triple(Deed.CENTRE, "d4", null),
            Triple(Deed.OPEN_FILE, "Re1", "6k1/pp3ppp/8/8/8/8/PPP2PPP/R5K1 w - - 0 1"),
            Triple(Deed.SAME_PIECE, "Nf3 a6 Nd4", null),
            Triple(Deed.RETREAT, "Qd1", "6k1/pp3ppp/8/8/3Q4/8/PPP2PPP/6K1 w - - 0 1"),
        )
        for ((deed, moves, fen) in examples) assertWithMessage("$moves is ${deeds(moves, fen)}").that(deeds(moves, fen).firstOrNull()).isEqualTo(deed)
        assertThat(examples.map { it.first }).containsExactlyElementsIn(Deed.entries)
    }

    @Test
    fun `a move without anything special about it has no name`() {
        assertThat(deeds("e4 e5 a3")).isEmpty()
        assertThat(Deed.of(emptyList())).isEmpty()
    }

    @Test
    fun `what can be taken back is no offer`() {
        assertThat(deeds("e4 e5 Nf3 Nc6 Bb5 a6 Bxc6")).doesNotContain(Deed.OFFER)
        assertThat(deeds("e4 e5 Qh5 Nc6 Qxe5+")).contains(Deed.OFFER)
    }

    @Test
    fun `a line that is not a game is seen in the same way`() {
        val moves = "e4 e5 Nf3 Nc6 Bb5 a6 Bxc6 dxc6".split(' ').scan(Game.new()) { game, san -> game.play(San.parse(game.position, san)!!) }
        for (game in moves.drop(1)) assertThat(Deed.of(Position.START, game.moves)).isEqualTo(Deed.of(game.plies))
    }
}
