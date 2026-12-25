package com.chessforge.chess

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.random.Random

class NotationTest {

    private fun san(fen: String, uci: String) = San.format(Fen.parse(fen), Move.parseUci(uci))

    @Test
    fun `FEN round-trips`() {
        listOf(
            Fen.START,
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1",
            "rnbqkbnr/ppp1p1pp/8/3pPp2/8/8/PPPP1PPP/RNBQKBNR w KQkq f6 0 3",
            "8/8/8/8/8/8/8/K1k5 b - - 99 140",
        ).forEach { assertThat(Fen.parse(it).fen).isEqualTo(it) }
    }

    @Test
    fun `FEN without clocks is accepted`() {
        assertThat(Fen.parse("4k3/8/8/8/8/8/8/4K2R w K -").fen).isEqualTo("4k3/8/8/8/8/8/8/4K2R w K - 0 1")
    }

    @Test
    fun `malformed or impossible FEN is rejected`() {
        listOf(
            "",
            "not a fen",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP w KQkq - 0 1",
            "rnbqkbnr/pppppppp/9/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
            "rnbqkbnr/ppppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR x KQkq - 0 1",
            "8/8/8/8/8/8/8/4K3 w - - 0 1", // no black king
            "4k3/8/8/8/8/8/8/3KK3 w - - 0 1", // two white kings
            "P3k3/8/8/8/8/8/8/4K3 w - - 0 1", // pawn on the eighth rank
            "4k3/8/8/8/8/8/8/4K3 w K - 0 1", // castling right without a rook
            "4k3/8/8/8/8/8/8/4K3 w - e6 0 1", // en passant without a pawn
            "4k3/4R3/8/8/8/8/8/4K3 w - - 0 1", // Black is in check but White is to move
            "4k3/8/8/8/8/8/8/4K3 w - - -1 1",
        ).forEach { fen ->
            assertWithMessage(fen).that(Fen.parseOrNull(fen)).isNull()
        }
        assertThrows(FenException::class.java) { Fen.parse("not a fen") }
    }

    @Test
    fun `SAN covers captures, castling, promotion, check and mate`() {
        assertThat(san(Fen.START, "g1f3")).isEqualTo("Nf3")
        assertThat(san("4k3/3p4/8/4P3/8/8/8/4K3 w - - 0 1", "e5e6")).isEqualTo("e6")
        assertThat(san("4k3/8/3p4/4P3/8/8/8/4K3 w - - 0 1", "e5d6")).isEqualTo("exd6")
        assertThat(san("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1", "e5d6")).isEqualTo("exd6")
        assertThat(san("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1", "e1g1")).isEqualTo("O-O")
        assertThat(san("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1", "e1c1")).isEqualTo("O-O-O")
        assertThat(san("3r2k1/4P3/8/8/8/8/8/4K3 w - - 0 1", "e7d8q")).isEqualTo("exd8=Q+")
        assertThat(san("6k1/5ppp/8/8/8/8/8/R3K3 w - - 0 1", "a1a8")).isEqualTo("Ra8#")
    }

    @Test
    fun `SAN disambiguates by file, then rank, then both`() {
        assertThat(san("4k3/8/8/8/8/8/3K4/R6R w - - 0 1", "a1e1")).isEqualTo("Rae1+")
        assertThat(san("7k/8/8/R7/8/8/3K4/R7 w - - 0 1", "a1a3")).isEqualTo("R1a3")
        assertThat(san("6k1/8/8/8/4Q2Q/8/8/K6Q w - - 0 1", "h4e1")).isEqualTo("Qh4e1")
    }

    @Test
    fun `SAN does not disambiguate against a pinned piece`() {
        // The c3 knight is pinned by the bishop on b4, so Ne2 can only be the g1 knight.
        assertThat(san("4k3/8/8/8/1b6/2N5/8/4K1N1 w - - 0 1", "g1e2")).isEqualTo("Ne2")
    }

    @Test
    fun `lenient SAN input resolves to the same move`() {
        val castle = Fen.parse("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1")
        assertThat(San.parse(castle, "0-0")).isEqualTo(Move.parseUci("e1g1"))
        assertThat(San.parse(Position.START, "Nf3!?")).isEqualTo(Move.parseUci("g1f3"))
        assertThat(San.parse(Position.START, "Nf6")).isNull()
        assertThat(San.parse(Position.START, "nonsense")).isNull()
        // Ambiguous: both rooks reach e1.
        assertThat(San.parse(Fen.parse("4k3/8/8/8/8/8/3K4/R6R w - - 0 1"), "Re1")).isNull()
    }

    @Test
    fun `every legal move round-trips through SAN and UCI along random games`() {
        val random = Random(20261225)
        repeat(60) {
            var position = Position.START
            var plies = 0
            while (position.terminalState == null && plies++ < 120) {
                val sans = position.legalMoves.map { San.format(position, it) }
                assertThat(sans).containsNoDuplicates()
                position.legalMoves.zip(sans).forEach { (move, san) ->
                    assertWithMessage("$san in ${position.fen}").that(San.parse(position, san)).isEqualTo(move)
                    assertThat(Move.parseUci(move.uci)).isEqualTo(move)
                }
                position = position.play(position.legalMoves.random(random))
                assertThat(Fen.parse(position.fen).fen).isEqualTo(position.fen)
            }
        }
    }

    @Test
    fun `bad UCI text is rejected`() {
        listOf("", "e2", "e2e9", "e7e8k", "e7e8Q", "0000", "e2e4e5")
            .forEach { assertWithMessage(it).that(Move.parseUciOrNull(it)).isNull() }
    }

    @Test
    fun `PGN export writes tags, numbered moves and the result`() {
        val moves = listOf("f2f3", "e7e5", "g2g4", "d8h4").map(Move::parseUci)
        val pgn = Pgn.write(listOf("White" to "Ann \"A\"", "Black" to "Ben"), Position.START, moves, "0-1")
        assertThat(pgn).isEqualTo(
            """
            [White "Ann \"A\""]
            [Black "Ben"]

            1. f3 e5 2. g4 Qh4# 0-1

            """.trimIndent(),
        )
    }

    @Test
    fun `PGN export records a custom start with Black to move`() {
        val start = Fen.parse("4k3/8/8/8/8/8/4P3/4K3 b - - 0 30")
        val pgn = Pgn.write(emptyList(), start, listOf("e8e7", "e2e4").map(Move::parseUci), "*")
        assertThat(pgn).contains("[SetUp \"1\"]\n[FEN \"4k3/8/8/8/8/8/4P3/4K3 b - - 0 30\"]")
        assertThat(pgn).contains("30... Ke7 31. e4 *")
    }
}
