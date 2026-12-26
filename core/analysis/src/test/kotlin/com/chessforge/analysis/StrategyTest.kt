package com.chessforge.analysis

import com.chessforge.chess.Fen
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class StrategyTest {

    private fun tips(fen: String, side: Side = Side.WHITE) = findTips(Fen.parse(fen), side).associate { tip -> tip.strategy to tip.squares.map { "$it" } }

    private fun after(moves: String, side: Side) = game(moves).let { game -> findTips(game.position, side, game.moves).map { it.strategy } }

    @Test
    fun `there is nothing to say at the start`() {
        assertThat(findTips(Position.START, Side.WHITE)).isEmpty()
        assertThat(after("e4 e5 Nf3 Nc6 Bc4 Bc5", Side.WHITE)).isEmpty()
    }

    @Test
    fun `habits of the opening`() {
        assertThat(after("e4 e5 Qh5 Nc6", Side.WHITE)).contains(Strategy.EARLY_QUEEN)
        assertThat(after("e4 e5 Nf3 Nc6 Bc4 Nf6 Ng5 d5", Side.WHITE)).contains(Strategy.SAME_PIECE_AGAIN)
        val slow = after("a3 e5 h3 d5 a4 Nf6 h4 Nc6 b3 Bc5", Side.WHITE)
        assertThat(slow).containsAtLeast(Strategy.CASTLE, Strategy.BRING_OUT_PIECES, Strategy.MORE_CENTRE)
        assertThat(after("a3 e5 h3 d5 a4 Nf6 h4 Nc6 b3 Bc5", Side.BLACK)).containsNoneOf(Strategy.BRING_OUT_PIECES, Strategy.MORE_CENTRE)
    }

    @Test
    fun `safety of the king`() {
        val shutIn = "3r2k1/5ppp/8/8/8/8/5PPP/3Q2K1 w - - 0 30"
        assertThat(tips(shutIn)[Strategy.BACK_RANK]).containsExactly("g1", "f2", "g2", "h2")
        assertThat(tips("3r2k1/5ppp/8/8/8/7P/5PP1/3Q2K1 w - - 0 30")).doesNotContainKey(Strategy.BACK_RANK)
        val walked = "r1bq1rk1/ppp2ppp/2n2n2/3pp3/3PP3/2N2N2/PPP1BPPP/R1BQ1K1R w - - 0 9"
        assertThat(tips(walked)[Strategy.KING_IN_THE_MIDDLE]).containsExactly("f1")
        val apart = "2kr3r/ppp2ppp/2nqbn2/3p4/3P4/2NQBN2/PPP2PPP/R4RK1 w - - 0 12"
        assertThat(tips(apart)[Strategy.RACE]).containsExactly("g1", "c8")
    }

    @Test
    fun `squares and lines for the pieces`() {
        // No black pawn can chase a knight from d5, and c3 is one jump away.
        val outpost = "r2q1rk1/pp3ppp/3p1b2/4p3/4P3/2N5/PPP2PPP/R2Q1RK1 w - - 0 15"
        assertThat(tips(outpost)[Strategy.OUTPOST]).containsExactly("d5")
        assertThat(tips("r2q1rk1/pp3ppp/2pp1b2/4p3/4P3/2N5/PPP2PPP/R2Q1RK1 w - - 0 15")).doesNotContainKey(Strategy.OUTPOST)
        val file = "r4rk1/pp2qppp/2p2n2/4p3/4P3/2P2N2/PP2QPPP/R4RK1 w - - 0 15"
        assertThat(tips(file)[Strategy.OPEN_FILE]).containsExactly("f1", "d1")
        assertThat(tips("r4rk1/pp2qppp/2p2n2/4p3/4P3/2P2N2/PP2QPPP/R2R2K1 w - - 0 15")).doesNotContainKey(Strategy.OPEN_FILE)
        assertThat(tips("6k1/pR3ppp/8/8/8/8/P4PPP/6K1 w - - 0 30")[Strategy.SEVENTH_RANK]).containsExactly("b7")
        assertThat(tips("r1bqk2r/ppp2ppp/2np1n2/2b1p1B1/2B1P3/N2P1N2/PPP2PPP/R2QK2R w KQkq - 0 7")[Strategy.KNIGHT_ON_THE_RIM]).containsExactly("a3")
        assertThat(tips("r1bqk2r/ppp2ppp/2np1n2/2b1p1B1/2B1P3/N2P1N2/PPP2PPP/R2QK2R b KQkq - 0 7", Side.BLACK)[Strategy.PINNED]).containsExactly("f6")
    }

    @Test
    fun `pawns decide where to play`() {
        val locked = "r1bq1rk1/pp1nbppp/2n1p3/2ppP3/3P4/2P1BN2/PP1NBPPP/R2Q1RK1 w - - 0 12"
        assertThat(tips(locked)[Strategy.PAWNS_POINT]).containsExactly("d4", "e5").inOrder()
        val passed = "6k1/5ppp/8/3P4/8/8/p4PPP/6K1 w - - 0 40"
        assertThat(tips(passed)).containsAtLeast(Strategy.PUSH_THE_PASSED_PAWN, listOf("d5"), Strategy.STOP_THE_PASSED_PAWN, listOf("a2"))
        val isolated = "r2q1rk1/pp3ppp/2n2n2/3p4/8/2N1PN2/PP3PPP/R2Q1RK1 w - - 0 14"
        assertThat(tips(isolated)[Strategy.WEAK_PAWN]).containsExactly("d5")
    }

    @Test
    fun `what the balance of forces asks for`() {
        val ahead = "r4rk1/pp3ppp/2p2n2/4p3/4P3/2P2N2/PP2QPPP/R4RK1 w - - 0 20"
        assertThat(tips(ahead)).containsKey(Strategy.TRADE_WHEN_AHEAD)
        assertThat(tips(ahead, Side.BLACK)).containsKey(Strategy.KEEP_PIECES_WHEN_BEHIND)
        assertThat(tips("8/5kpp/8/3b4/3B4/8/6PP/6K1 w - - 0 40")).containsAtLeast(Strategy.OPPOSITE_BISHOPS, listOf("d4", "d5"), Strategy.KING_JOINS_IN, listOf("g1"))
    }
}
