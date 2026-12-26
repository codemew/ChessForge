package com.chessforge.game

import com.chessforge.chess.PgnReader
import com.chessforge.chess.Side
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ImportTest {

    private fun import(text: String, side: Side? = null) = PgnReader.read(text).single().toRecord(side, playedAtMillis = 5)

    @Test
    fun `an imported game is over, whatever its record says about the end`() {
        val won = import("[White \"Ann\"]\n[Black \"Ben\"]\n\n1. e4 e5 2. Nf3 1-0", Side.BLACK)
        assertThat(won.mode).isEqualTo(GameMode.Imported("Ann", "Ben", Side.BLACK))
        assertThat(won.game.result).isEqualTo(GameResult(Side.WHITE, EndReason.NOT_TOLD))
        assertThat(won.game.result!!.isTold).isFalse()
        assertThat(import("1. e4 e5 1/2-1/2").game.result!!.isDraw).isTrue()
        val open = import("1. e4 e5 *").game.result!!
        assertThat(open.isDraw).isFalse()
        assertThat(open.score).isEqualTo("*")
        // What the board says counts for more than what the file says.
        assertThat(import("1. f3 e5 2. g4 Qh4# 1-0").game.result).isEqualTo(GameResult(Side.BLACK, EndReason.CHECKMATE))
    }

    @Test
    fun `the same game is the same game, whoever the player is`() {
        val text = "[White \"Ann\"]\n[Black \"Ben\"]\n[Date \"2020.01.02\"]\n\n1. e4 e5 2. Nf3 1-0"
        assertThat(import(text).id).isEqualTo(import(text, Side.WHITE).id)
        assertThat(import(text).id).isNotEqualTo(import(text.replace("Nf3", "f4")).id)
        assertThat(import(text).id).isNotEqualTo(import(text.replace("2020", "2021")).id)
    }

    @Test
    fun `it can be written again`() {
        val record = import("[White \"Ann\"]\n[Black \"Ben\"]\n\n1. e4 e5 2. Nf3 1-0")
        val pgn = record.toPgn("2020.01.02")
        assertThat(pgn).contains("[White \"Ann\"]")
        assertThat(pgn).doesNotContain("Termination")
        assertThat(PgnReader.read(pgn).single().moves).isEqualTo(record.game.moves)
    }

    @Test
    fun `nobody plays on in it`() {
        val state = SessionState(import("1. e4 e5 *"))
        assertThat(state.acceptsMoves).isFalse()
        assertThat(state.canUndo).isFalse()
    }
}
