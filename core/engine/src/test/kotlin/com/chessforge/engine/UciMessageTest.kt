package com.chessforge.engine

import com.chessforge.chess.Fen
import com.chessforge.chess.Position
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class UciMessageTest {

    @Test
    fun `reads depth, rank, score and variation from an info line`() {
        val line = "info depth 14 seldepth 17 multipv 2 score cp -27 nodes 43275 nps 437121 hashfull 14 tbhits 0 time 99 pv e2e4 c7c5"
        assertThat(UciMessage.parse(line))
            .isEqualTo(UciMessage.Info(14, 2, Score.Centipawns(-27), listOf("e2e4", "c7c5")))
    }

    @Test
    fun `reads mate scores`() {
        assertThat(UciMessage.parse("info depth 3 score mate -2 pv a1a2"))
            .isEqualTo(UciMessage.Info(3, 1, Score.Mate(-2), listOf("a1a2")))
    }

    @Test
    fun `ignores bounds, progress and free text`() {
        listOf(
            "info depth 20 score cp 31 lowerbound nodes 5 pv e2e4",
            "info depth 20 currmove e2e4 currmovenumber 1",
            "info string NNUE evaluation using nn-1a298aa575a0.nnue",
            "info string score cp 10 pv e2e4",
            "",
            "Stockfish 19 by the Stockfish developers",
        ).forEach { assertThat(UciMessage.parse(it)).isEqualTo(UciMessage.Other) }
    }

    @Test
    fun `a missing best move is reported as null`() {
        assertThat(UciMessage.parse("bestmove (none)")).isEqualTo(UciMessage.BestMove(null))
        assertThat(UciMessage.parse("bestmove e2e4 ponder e7e5")).isEqualTo(UciMessage.BestMove("e2e4"))
    }

    @Test
    fun `scores order from being mated soon to mating soon`() {
        val ordered = listOf(
            Score.Mate(0), Score.Mate(-1), Score.Mate(-5),
            Score.Centipawns(-9000), Score.Centipawns(0), Score.Centipawns(35),
            Score.Mate(12), Score.Mate(1),
        )
        assertThat(ordered.shuffled().sorted()).isEqualTo(ordered)
    }

    @Test
    fun `a variation is cut at its first illegal move`() {
        val moves = UciEngine.legalPrefix(Position.START, listOf("e2e4", "e7e5", "e4e5", "g8f6"))
        assertThat(moves.map { it.uci }).containsExactly("e2e4", "e7e5").inOrder()
        val castled = Fen.parse("4k3/8/8/8/8/8/8/4K2R w K - 0 1")
        assertThat(UciEngine.legalPrefix(castled, listOf("e1g1"))).hasSize(1)
    }
}
