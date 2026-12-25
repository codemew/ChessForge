package com.chessforge.game

import com.chessforge.chess.Fen
import com.chessforge.chess.IllegalMoveException
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

internal fun Game.play(vararg moves: String): Game = moves.fold(this) { game, uci -> game.play(Move.parseUci(uci)) }

class GameTest {

    private fun from(fen: String) = Game.new(Fen.parse(fen))
    private val knightDance = arrayOf("g1f3", "g8f6", "f3g1", "f6g8")

    @Test
    fun `records moves with their notation`() {
        val game = Game.new().play("e2e4", "e7e5", "g1f3")
        assertThat(game.plies.map { it.san }).containsExactly("e4", "e5", "Nf3").inOrder()
        assertThat(game.positionAt(0)).isEqualTo(Position.START)
        assertThat(game.positionAt(3)).isEqualTo(game.position)
    }

    @Test
    fun `checkmate and stalemate end the game`() {
        val mate = Game.new().play("f2f3", "e7e5", "g2g4", "d8h4")
        assertThat(mate.result).isEqualTo(GameResult(Side.BLACK, EndReason.CHECKMATE))
        assertThat(mate.result!!.score).isEqualTo("0-1")
        assertThrows(IllegalMoveException::class.java) { mate.play("e2e3") }

        val stalemate = from("7k/8/6K1/8/8/8/8/5Q2 w - - 0 1").play("f1f7")
        assertThat(stalemate.result).isEqualTo(GameResult(null, EndReason.STALEMATE))
    }

    @Test
    fun `capturing the last mating material is a draw`() {
        val game = from("4k3/8/8/8/8/8/3r4/4K3 w - - 0 1").play("e1d2")
        assertThat(game.result).isEqualTo(GameResult(null, EndReason.INSUFFICIENT_MATERIAL))
    }

    @Test
    fun `threefold repetition may be claimed but does not end the game`() {
        val twice = Game.new().play(*knightDance)
        assertThat(twice.repetitions).isEqualTo(2)
        assertThat(twice.claimableDraw).isNull()

        val thrice = twice.play(*knightDance)
        assertThat(thrice.isOver).isFalse()
        assertThat(thrice.claimableDraw).isEqualTo(DrawClaim.THREEFOLD_REPETITION)
        assertThat(thrice.claimDraw().result).isEqualTo(GameResult(null, EndReason.THREEFOLD_REPETITION))
        assertThat(thrice.play("e2e4").claimableDraw).isNull()
    }

    @Test
    fun `fivefold repetition ends the game by itself`() {
        val game = (1..4).fold(Game.new()) { game, _ -> game.play(*knightDance) }
        assertThat(game.result).isEqualTo(GameResult(null, EndReason.FIVEFOLD_REPETITION))
    }

    @Test
    fun `losing the right to castle makes a different position`() {
        val start = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1"
        val shuffle = arrayOf("e1e2", "e8e7", "e2e1", "e7e8")
        // The first occurrence had castling rights, so only two of the three count.
        assertThat(from(start).play(*shuffle, *shuffle).repetitions).isEqualTo(2)
    }

    @Test
    fun `fifty moves may be claimed and seventy-five end the game`() {
        val claimable = from("4k3/8/8/8/8/8/8/R3K3 w - - 99 80").play("a1a2")
        assertThat(claimable.claimableDraw).isEqualTo(DrawClaim.FIFTY_MOVES)
        assertThat(claimable.isOver).isFalse()

        val finished = from("4k3/8/8/8/8/8/8/R3K3 w - - 149 110").play("a1a2")
        assertThat(finished.result).isEqualTo(GameResult(null, EndReason.SEVENTY_FIVE_MOVES))
    }

    @Test
    fun `checkmate on the seventy-fifth move still wins`() {
        val game = from("6k1/5ppp/8/8/8/8/8/R5K1 w - - 149 110").play("a1a8")
        assertThat(game.result).isEqualTo(GameResult(Side.WHITE, EndReason.CHECKMATE))
    }

    @Test
    fun `undo and redo walk through the same positions`() {
        val game = Game.new().play("e2e4", "e7e5", "g1f3")
        val back = game.undo().undo()
        assertThat(back.position).isEqualTo(Game.new().play("e2e4").position)
        assertThat(back.undone.map { it.san }).containsExactly("e5", "Nf3").inOrder()
        assertThat(back.redo().redo()).isEqualTo(game)
    }

    @Test
    fun `playing a move discards what was taken back`() {
        val game = Game.new().play("e2e4", "e7e5").undo().play("c7c5")
        assertThat(game.canRedo).isFalse()
        assertThat(game.plies.map { it.san }).containsExactly("e4", "c5").inOrder()
    }

    @Test
    fun `undo restores castling rights, en passant and clocks`() {
        val before = from("r3k2r/8/8/3pP3/8/8/8/R3K2R w KQkq d6 0 5")
        assertThat(before.play("e1g1").undo().position.fen).isEqualTo(before.position.fen)
        assertThat(before.play("e5d6").undo().position.fen).isEqualTo(before.position.fen)
    }

    @Test
    fun `checkmate can be taken back but resignation cannot`() {
        val mate = Game.new().play("f2f3", "e7e5", "g2g4", "d8h4")
        assertThat(mate.undo().isOver).isFalse()
        assertThat(Game.new().play("e2e4").resign(Side.BLACK).canUndo).isFalse()
    }

    @Test
    fun `a stored game is rebuilt exactly, including moves taken back`() {
        val game = Game.new().play(Move.parseUci("e2e4"), 1200).play("e7e5").play(Move.parseUci("g1f3"), 800).undo()
        val restored = Game.restore(game.start, game.moves, (game.plies + game.undone).map { it.thinkTimeMillis }, game.undone.map { it.move }, game.result)
        assertThat(restored).isEqualTo(game)

        val resigned = game.resign(Side.WHITE)
        assertThat(Game.restore(resigned.start, resigned.moves, listOf(1200, null), emptyList(), resigned.result)).isEqualTo(resigned)
    }

    @Test
    fun `an inconsistent stored game is rejected`() {
        val illegal = listOf(Move.parseUci("e2e5"))
        assertThrows(IllegalArgumentException::class.java) {
            Game.restore(Position.START, illegal, listOf(null), emptyList(), null)
        }
        val mate = listOf("f2f3", "e7e5", "g2g4", "d8h4").map(Move::parseUci)
        assertThrows(IllegalArgumentException::class.java) {
            Game.restore(Position.START, mate, List(4) { null }, emptyList(), GameResult(Side.WHITE, EndReason.CHECKMATE))
        }
    }
}
