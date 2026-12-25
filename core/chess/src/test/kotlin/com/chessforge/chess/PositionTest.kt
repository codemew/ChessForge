package com.chessforge.chess

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class PositionTest {

    private fun position(fen: String) = Fen.parse(fen)
    private fun move(uci: String) = Move.parseUci(uci)
    private fun Position.play(vararg moves: String) = moves.fold(this) { p, m -> p.play(move(m)) }
    private fun Position.allows(uci: String) = isLegal(move(uci))

    // --- Castling ---

    @Test
    fun `both sides may castle both ways when nothing interferes`() {
        val white = position("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        assertThat(white.allows("e1g1")).isTrue()
        assertThat(white.allows("e1c1")).isTrue()
        val black = position("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1")
        assertThat(black.allows("e8g8")).isTrue()
        assertThat(black.allows("e8c8")).isTrue()
    }

    @Test
    fun `castling moves the rook as well`() {
        val start = position("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        assertThat(start.play("e1g1").fen).isEqualTo("r3k2r/8/8/8/8/8/8/R4RK1 b kq - 1 1")
        assertThat(start.play("e1c1").fen).isEqualTo("r3k2r/8/8/8/8/8/8/2KR3R b kq - 1 1")
    }

    @Test
    fun `cannot castle out of, through or into check`() {
        assertThat(position("4k3/4r3/8/8/8/8/8/R3K2R w KQ - 0 1").allows("e1g1")).isFalse()
        assertThat(position("4k3/5r2/8/8/8/8/8/R3K2R w KQ - 0 1").allows("e1g1")).isFalse()
        assertThat(position("4k3/6r1/8/8/8/8/8/R3K2R w KQ - 0 1").allows("e1g1")).isFalse()
        // The rook on f7 only guards the king side.
        assertThat(position("4k3/5r2/8/8/8/8/8/R3K2R w KQ - 0 1").allows("e1c1")).isTrue()
    }

    @Test
    fun `queenside castling ignores an attack on the b-file but not an obstruction`() {
        assertThat(position("1r2k3/8/8/8/8/8/8/R3K3 w Q - 0 1").allows("e1c1")).isTrue()
        assertThat(position("4k3/8/8/8/8/8/8/RN2K3 w Q - 0 1").allows("e1c1")).isFalse()
    }

    @Test
    fun `moving the king or a rook gives up the right for good`() {
        val start = position("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        assertThat(start.play("e1e2", "a8b8", "e2e1", "b8a8").castlingRights.toString()).isEqualTo("k")
        assertThat(start.play("h1h2", "h8h7").castlingRights.toString()).isEqualTo("Qq")
    }

    @Test
    fun `capturing a rook on its corner removes the right`() {
        val start = position("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        assertThat(start.play("h1h8").castlingRights.toString()).isEqualTo("Qq")
    }

    // --- En passant ---

    @Test
    fun `en passant is available for exactly one move and removes the passed pawn`() {
        val pushed = position("4k3/3p4/8/4P3/8/8/8/4K3 b - - 0 1").play("d7d5")
        assertThat(pushed.enPassantSquare).isEqualTo(Square.parse("d6"))
        assertThat(pushed.play("e5d6").fen).isEqualTo("4k3/8/3P4/8/8/8/8/4K3 b - - 0 2")

        val delayed = pushed.play("e1e2", "e8e7")
        assertThat(delayed.allows("e5d6")).isFalse()
    }

    @Test
    fun `en passant that would expose the king along the rank is illegal`() {
        // Both pawns leave the fifth rank at once, opening the rook's line to the king.
        val pinned = position("4k3/8/8/K2pP2r/8/8/8/8 w - d6 0 2")
        assertThat(pinned.allows("e5d6")).isFalse()
        assertThat(pinned.enPassantSquare).isNull()
        assertThat(pinned.fen).isEqualTo("4k3/8/8/K2pP2r/8/8/8/8 w - - 0 2")
    }

    @Test
    fun `en passant may capture the pawn that is giving check`() {
        val check = position("8/8/8/2k5/3Pp3/8/8/4K3 b - d3 0 1")
        assertThat(check.isCheck).isTrue()
        assertThat(check.allows("e4d3")).isTrue()
    }

    // --- Promotion ---

    @Test
    fun `a pawn reaching the last rank must promote, to any of four pieces`() {
        val start = position("3rk3/4P3/8/8/8/8/8/4K3 w - - 0 1")
        assertThat(start.legalMovesFrom(Square.parse("e7")).map { it.uci })
            .containsExactly("e7d8q", "e7d8r", "e7d8b", "e7d8n")
        assertThat(start.needsPromotion(Square.parse("e7"), Square.parse("d8"))).isTrue()
        assertThat(start.allows("e7d8")).isFalse()
        assertThat(start.play("e7d8n").pieceAt(Square.parse("d8"))).isEqualTo(Piece.WHITE_KNIGHT)
    }

    // --- Check, mate and stalemate ---

    @Test
    fun `fool's mate is checkmate for Black`() {
        val mate = Position.START.play("f2f3", "e7e5", "g2g4", "d8h4")
        assertThat(mate.isCheck).isTrue()
        assertThat(mate.legalMoves).isEmpty()
        assertThat(mate.terminalState).isEqualTo(TerminalState.Checkmate(Side.BLACK))
    }

    @Test
    fun `a smothered king is mated by a knight`() {
        assertThat(position("6rk/5Npp/8/8/8/8/8/6K1 b - - 0 1").terminalState)
            .isEqualTo(TerminalState.Checkmate(Side.WHITE))
    }

    @Test
    fun `no legal move without check is stalemate`() {
        assertThat(position("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1").terminalState).isEqualTo(TerminalState.Stalemate)
    }

    @Test
    fun `a pinned piece may only move along the pin`() {
        val pinned = position("4k3/8/8/8/4r3/8/4R3/4K3 w - - 0 1")
        assertThat(pinned.legalMovesFrom(Square.parse("e2")).map { it.to.toString() }).containsExactly("e3", "e4")
    }

    @Test
    fun `double check can only be answered by a king move`() {
        val double = position("4k3/8/8/8/8/5n2/4r3/R3K3 w - - 0 1")
        assertThat(double.isCheck).isTrue()
        assertThat(double.legalMoves.map { it.from }.toSet()).containsExactly(Square.parse("e1"))
    }

    // --- Insufficient material ---

    @Test
    fun `dead positions are recognised`() {
        listOf(
            "4k3/8/8/8/8/8/8/4K3 w - - 0 1",
            "4k3/8/8/8/8/8/8/4KN2 w - - 0 1",
            "4k3/8/8/8/8/8/8/4KB2 w - - 0 1",
            // c8 and f1 are both light squares.
            "2b1k3/8/8/8/8/8/8/4KB2 w - - 0 1",
        ).forEach { assertThat(position(it).terminalState).isEqualTo(TerminalState.InsufficientMaterial) }
    }

    @Test
    fun `positions where mate is still possible are not dead`() {
        listOf(
            "4k3/8/8/8/8/8/4P3/4K3 w - - 0 1",
            "4k3/8/8/8/8/8/8/3NKN2 w - - 0 1",
            "4k1n1/8/8/8/8/8/8/4KN2 w - - 0 1",
            "4k3/8/8/8/8/8/8/2B1KB2 w - - 0 1",
            "4kb2/8/8/8/8/8/8/4KB2 w - - 0 1",
        ).forEach { assertThat(position(it).terminalState).isNull() }
    }

    // --- Playing moves ---

    @Test
    fun `an illegal move is rejected and the position is untouched`() {
        assertThrows(IllegalMoveException::class.java) { Position.START.play("e2e5") }
        assertThrows(IllegalMoveException::class.java) { Position.START.play("e7e5") }
        assertThat(Position.START.fen).isEqualTo(Fen.START)
    }

    @Test
    fun `clocks follow captures, pawn moves and Black's replies`() {
        val afterKnights = Position.START.play("g1f3", "g8f6")
        assertThat(afterKnights.halfmoveClock).isEqualTo(2)
        assertThat(afterKnights.fullmoveNumber).isEqualTo(2)
        assertThat(afterKnights.play("e2e4").halfmoveClock).isEqualTo(0)
        assertThat(afterKnights.play("f3e5", "d7d6", "e5f7").halfmoveClock).isEqualTo(0)
    }

    @Test
    fun `repetition identity depends on castling rights but not on clocks`() {
        val start = position("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val kingsWalked = start.play("e1e2", "e8e7", "e2e1", "e7e8")
        assertThat(kingsWalked.repetitionKey).isNotEqualTo(start.repetitionKey)
        val again = kingsWalked.play("e1e2", "e8e7", "e2e1", "e7e8")
        assertThat(again.repetitionKey).isEqualTo(kingsWalked.repetitionKey)
        assertThat(again).isNotEqualTo(kingsWalked)
    }

    @Test
    fun `attackers do not look through other pieces`() {
        val position = Fen.parse("4r1k1/8/8/4n3/8/3B1N2/8/4R1K1 w - - 0 1")
        assertThat(position.attackers(Square.parse("e5"), Side.WHITE)).containsExactly(Square.parse("e1"), Square.parse("f3"))
        assertThat(position.attackers(Square.parse("e5"), Side.BLACK)).containsExactly(Square.parse("e8"))
        assertThat(position.attackers(Square.parse("e1"), Side.BLACK)).isEmpty()
    }

    @Test
    fun `attacks list what a piece hits and what it guards`() {
        val position = Fen.parse("4k3/8/8/3p4/4P3/8/8/R3K3 w Q - 0 1")
        assertThat(position.attacks(Square.parse("e4")).map { it.toString() }).containsExactly("d5", "f5")
        val rook = position.attacks(Square.parse("a1")).map { it.toString() }
        assertThat(rook).containsExactly("a2", "a3", "a4", "a5", "a6", "a7", "a8", "b1", "c1", "d1", "e1")
        assertThat(position.attacks(Square.parse("h4"))).isEmpty()
    }

    @Test
    fun `attacks and attackers agree everywhere`() {
        for (fen in listOf(Fen.START, "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1")) {
            val position = Fen.parse(fen)
            for (target in (0..63).map(::Square)) for (side in Side.entries) {
                val expected = position.pieces.filterValues { it.side == side }.keys.filter { target in position.attacks(it) }
                assertThat(position.attackers(target, side)).containsExactlyElementsIn(expected)
                assertThat(position.isAttacked(target, side)).isEqualTo(expected.isNotEmpty())
            }
        }
    }

    @Test
    fun `passing hands over the move and forgets en passant`() {
        val position = Fen.parse("rnbqkbnr/ppp1pppp/8/8/3pP3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 3")
        val passed = checkNotNull(position.passed())
        assertThat(passed.sideToMove).isEqualTo(Side.WHITE)
        assertThat(passed.pieces).isEqualTo(position.pieces)
        assertThat(checkNotNull(passed.passed()).legalMoves.map { it.uci }).doesNotContain("d4e3")
        assertThat(Fen.parse("4k3/8/8/8/8/8/8/4RK2 b - - 0 1").passed()).isNull()
    }
}
