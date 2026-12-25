package com.chessforge.analysis

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.engine.Score
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BoardFactsTest {

    private fun square(name: String) = Square.parse(name)
    private fun facts(fen: String, move: String, previous: Capture? = null) = MoveFact.of(Fen.parse(fen), Move.parseUci(move), previous)

    @Test
    fun `captures are counted out to the end`() {
        // Taking with the knight and then the rook would win two pawns for a knight.
        val defended = Fen.parse("4k3/2p5/3p4/4p3/8/5N2/8/4R1K1 w - - 0 1")
        assertThat(Exchange.gain(defended, square("e5"))).isEqualTo(0)
        // Without the pawn on d6 nothing takes back.
        val open = Fen.parse("4k3/2p5/8/4p3/8/5N2/8/4R1K1 w - - 0 1")
        assertThat(Exchange.gain(open, square("e5"))).isEqualTo(1)
        // The queen may not take back, because the rooks stand behind the knight.
        val battery = Fen.parse("4r1k1/4q3/8/4p3/8/5N2/4R3/4R1K1 w - - 0 1")
        assertThat(Exchange.gain(battery, square("e5"))).isEqualTo(1)
    }

    @Test
    fun `a pinned piece defends nothing`() {
        // The knight on d7 guards e5 only if it may leave the file of its king.
        val pinned = Fen.parse("3k4/3n4/8/4p3/8/5N2/8/3R2K1 w - - 0 1")
        assertThat(Exchange.gain(pinned, square("e5"))).isEqualTo(1)
        val free = Fen.parse("4k3/3n4/8/4p3/8/5N2/8/3R2K1 w - - 0 1")
        assertThat(Exchange.gain(free, square("e5"))).isEqualTo(0)
    }

    @Test
    fun `loose pieces are those that cost something`() {
        val position = Fen.parse("r3k3/1p6/2n5/8/B7/8/8/4K1N1 b - - 0 1")
        assertThat(Exchange.looseSquares(position)).containsExactly(square("a4"))
    }

    @Test
    fun `facts say what a move does`() {
        assertThat(facts("r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 0 1", "e1g1"))
            .containsExactly(MoveFact.Castles(kingSide = true))
        assertThat(facts("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1", "g1f3")).containsExactly(MoveFact.Develops(PieceType.KNIGHT))
        assertThat(facts("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1", "e2e4")).containsExactly(MoveFact.TakesCentre)
        assertThat(facts("4k3/8/8/8/8/2n5/1P6/4K3 w - - 0 1", "b2c3", Capture(square("c3"), PieceType.KNIGHT)))
            .contains(MoveFact.TakesBack(PieceType.KNIGHT, square("c3")))
    }

    @Test
    fun `saving a piece is recognised, by moving it or by guarding it`() {
        // A black pawn attacks the bishop on a4.
        val attacked = "4k3/8/8/1p6/B7/8/8/4K3 w - - 0 1"
        assertThat(facts(attacked, "a4b3")).contains(MoveFact.Rescues(PieceType.BISHOP, square("a4")))
        // A black rook attacks the knight on d4; the pawn move covers it.
        assertThat(facts("3rk3/8/8/8/3N4/8/2P1P3/4K3 w - - 0 1", "e2e3")).contains(MoveFact.Protects(PieceType.KNIGHT, square("d4")))
    }

    @Test
    fun `an attack counts only if it cannot be shrugged off`() {
        assertThat(facts("3qk3/8/8/8/8/8/4N3/4K3 w - - 0 1", "e2c3")).isEmpty()
        assertThat(facts("4k3/8/8/3q4/8/8/4N3/4K3 w - - 0 1", "e2f4")).containsExactly(MoveFact.Attacks(PieceType.QUEEN, square("d5")))
    }

    @Test
    fun `pawn structure`() {
        val structure = Structure.of(Fen.parse("4k3/5ppp/8/P2P4/8/8/3P2P1/2B1KB2 w - - 0 1"), Side.WHITE)
        assertThat(structure.passed).containsExactly(square("a5"), square("d5"))
        assertThat(structure.isolated).containsExactly(square("a5"), square("d5"), square("d2"), square("g2"))
        assertThat(structure.doubledFiles).containsExactly('d')
        assertThat(structure.bishopPair).isTrue()
    }

    @Test
    fun `the cost of a move is measured in winning chances`() {
        assertThat(WinChance.of(Score.Centipawns(0))).isWithin(1e-9).of(0.5)
        assertThat(WinChance.of(Score.Centipawns(100))).isWithin(0.01).of(0.59)
        assertThat(WinChance.of(Score.Mate(3))).isEqualTo(1.0)
        assertThat(WinChance.of(Score.Mate(0))).isEqualTo(0.0)
        assertThat(Quality.of(0.049)).isEqualTo(Quality.GOOD)
        assertThat(Quality.of(0.05)).isEqualTo(Quality.INACCURACY)
        assertThat(Quality.of(0.15)).isEqualTo(Quality.BLUNDER)
    }

    @Test
    fun `standings name the leader`() {
        assertThat(Standing.of(Score.Centipawns(-200), Side.WHITE)).isEqualTo(Standing(Side.BLACK, Standing.Degree.CLEAR))
        assertThat(Standing.of(Score.Centipawns(20), Side.WHITE)).isEqualTo(Standing(null, Standing.Degree.EVEN))
        assertThat(Standing.of(Score.Mate(0), Side.WHITE)).isEqualTo(Standing(Side.BLACK, Standing.Degree.MATING))
    }
}
