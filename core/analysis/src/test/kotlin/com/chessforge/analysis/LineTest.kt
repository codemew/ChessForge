package com.chessforge.analysis

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Square
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LineTest {

    private fun line(fen: String, moves: String, previous: Capture? = null) = Line(Fen.parse(fen), moves.split(' ').map(Move::parseUci), previous)

    @Test
    fun `an equal trade wins nothing`() {
        val trade = line("r1bqkbnr/1ppp1ppp/p1n5/1B2p3/4P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 0 4", "b5c6 d7c6")
        assertThat(trade.haul).isEqualTo(Haul.NOTHING)
        assertThat(trade.ideas).isEmpty()
    }

    @Test
    fun `taking back after a trade wins nothing either`() {
        val back = line("r1bqkbnr/1ppp1ppp/p1B5/4p3/4P3/5N2/PPPP1PPP/RNBQK2R b KQkq - 0 4", "d7c6", Capture(Square.parse("c6"), PieceType.KNIGHT))
        assertThat(back.haul).isEqualTo(Haul.NOTHING)
    }

    @Test
    fun `an exchange still open at the end of the line is counted out`() {
        // The queen takes a defended pawn, and the line stops before she is taken.
        val greedy = line("4k3/8/2p5/3p4/8/8/3Q4/4K3 w - - 0 1", "d2d5")
        assertThat(greedy.haul.points).isEqualTo(-8)
        assertThat(greedy.haul.what).isEqualTo(Haul.What.PieceForPawns(PieceType.QUEEN, 1))
    }

    @Test
    fun `a rook for a knight is the exchange`() {
        val whole = line("3r2k1/5ppp/8/4N3/8/8/5PPP/6K1 w - - 0 1", "e5c6 h7h6 c6d8")
        assertThat(whole.haul).isEqualTo(Haul(5, Haul.What.Piece(PieceType.ROOK)))
        val forKnight = line("3r2k1/4bppp/8/4N3/8/8/5PPP/6K1 w - - 0 1", "e5c6 h7h6 c6d8 e7d8")
        assertThat(forKnight.haul).isEqualTo(Haul(2, Haul.What.Exchange))
    }

    @Test
    fun `material that comes back was never won`() {
        val temporary = line("4k3/pp3ppp/8/3p4/3P4/5N2/PP2qPPP/3QK3 w - - 0 1", "d1e2 e8d7 e2b5 d7d6")
        assertThat(temporary.haul.points).isEqualTo(9)
        val returned = line("4k3/8/2p5/3p4/8/8/8/3QK3 w - - 0 1", "d1d5 c6d5")
        assertThat(returned.haul.points).isEqualTo(-8)
    }

    @Test
    fun `a royal fork is named with its victims`() {
        val fork = line("r3k3/ppp2ppp/8/3N4/8/8/PPP2PPP/4K3 w q - 0 1", "d5c7 e8d7 c7a8")
        val idea = fork.ideas.first() as Idea.Fork
        assertThat(idea.by).isEqualTo(Square.parse("c7"))
        assertThat(idea.targets).containsExactly(Square.parse("e8"), Square.parse("a8")).inOrder()
    }

    @Test
    fun `a fork that is not carried out is not claimed`() {
        // The knight is simply taken.
        val refuted = line("r2qk3/ppp2ppp/8/3N4/8/8/PPP2PPP/4K3 w q - 0 1", "d5c7 d8c7")
        assertThat(refuted.ideas).isEmpty()
    }

    @Test
    fun `a pinned piece cannot take back`() {
        // The pawn on f7 seems to guard g6, but the bishop on c4 looks through it at the king.
        val pinned = line("6k1/5p2/6n1/8/2B3Q1/8/8/6K1 w - - 0 1", "g4g6 g8f8")
        assertThat(pinned.haul).isEqualTo(Haul(3, Haul.What.Piece(PieceType.KNIGHT)))
        assertThat(pinned.ideas).contains(
            Idea.PinnedDefender(0, by = Square.parse("c4"), pinned = Square.parse("f7"), guarded = Square.parse("g6")),
        )
    }

    @Test
    fun `back rank and smothered mates are recognised`() {
        val backRank = line("6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1", "a1a8")
        assertThat(backRank.ideas).containsExactly(Idea.BackRankMate(0, Square.parse("g8")))
        val smothered = line("6rk/6pp/8/4N3/8/8/8/6K1 w - - 0 1", "e5f7")
        assertThat(smothered.ideas).containsExactly(Idea.SmotheredMate(0, Square.parse("h8")))
    }
}
