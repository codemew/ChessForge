package com.chessforge.chess

import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/**
 * Counts every legal line to a fixed depth and compares it with the published node counts
 * (https://www.chessprogramming.org/Perft_Results). Any error in movement, castling, en passant,
 * promotion, pins or check evasion changes these totals.
 */
@RunWith(Parameterized::class)
class PerftTest(
    private val name: String,
    private val fen: String,
    private val expected: List<Long>,
) {
    @Test
    fun `node counts match the reference`() {
        val position = Fen.parse(fen)
        expected.forEachIndexed { index, nodes ->
            assertWithMessage("$name at depth ${index + 1}").that(perft(position, index + 1)).isEqualTo(nodes)
        }
    }

    private fun perft(position: Position, depth: Int): Long =
        if (depth == 1) position.legalMoves.size.toLong()
        else position.legalMoves.sumOf { perft(position.play(it), depth - 1) }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun positions() = listOf(
            arrayOf("start position", Fen.START, listOf(20L, 400L, 8_902L, 197_281L)),
            arrayOf(
                "Kiwipete",
                "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1",
                listOf(48L, 2_039L, 97_862L),
            ),
            arrayOf(
                "rook endgame with en passant pins",
                "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1",
                listOf(14L, 191L, 2_812L, 43_238L, 674_624L),
            ),
            arrayOf(
                "promotions and castling through attack",
                "r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1",
                listOf(6L, 264L, 9_467L, 422_333L),
            ),
            arrayOf(
                "promotion with discovered check",
                "rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8",
                listOf(44L, 1_486L, 62_379L),
            ),
            arrayOf(
                "symmetrical middlegame",
                "r4rk1/1pp1qppp/p1np1n2/2b1p1B1/2B1P1b1/P1NP1N2/1PP1QPPP/R4RK1 w - - 0 10",
                listOf(46L, 2_079L, 89_890L),
            ),
        )
    }
}
