package com.chessforge.board

import androidx.compose.ui.geometry.Offset
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BoardLogicTest {

    private fun sq(name: String) = Square.parse(name)
    private fun Position.play(vararg moves: String) = moves.fold(this) { p, m -> p.play(Move.parseUci(m)) }
    private fun travels(before: Position, after: Position) =
        BoardChange.between(before, after).travels.map { "${it.from}${it.to}" }

    @Test
    fun `geometry maps corners for both orientations`() {
        val white = BoardGeometry(100, Side.WHITE)
        assertThat(white.squareAt(Offset(10f, 790f))).isEqualTo(sq("a1"))
        assertThat(white.squareAt(Offset(790f, 10f))).isEqualTo(sq("h8"))
        val black = BoardGeometry(100, Side.BLACK)
        assertThat(black.squareAt(Offset(10f, 790f))).isEqualTo(sq("h8"))
        for (geometry in listOf(white, black)) for (square in Square.all) {
            assertThat(geometry.squareAt(geometry.topLeft(square) + Offset(50f, 50f))).isEqualTo(square)
        }
        assertThat(white.squareAt(Offset(-1f, 10f))).isNull()
        assertThat(white.squareAt(Offset(800f, 10f))).isNull()
    }

    @Test
    fun `a move, its undo, castling and en passant animate the right pieces`() {
        val e4 = Position.START.play("e2e4")
        assertThat(travels(Position.START, e4)).containsExactly("e2e4")
        assertThat(travels(e4, Position.START)).containsExactly("e4e2")

        val castle = Fen.parse("4k3/8/8/8/8/8/8/4K2R w K - 0 1")
        assertThat(travels(castle, castle.play("e1g1"))).containsExactly("e1g1", "h1f1")

        val passant = Fen.parse("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1")
        val change = BoardChange.between(passant, passant.play("e5d6"))
        assertThat(change.travels.single().to).isEqualTo(sq("d6"))
        assertThat(change.vanished).containsExactly(sq("d5"), Piece.BLACK_PAWN)
    }

    @Test
    fun `a distant jump is not animated`() {
        val far = Position.START.play("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6")
        assertThat(BoardChange.between(Position.START, far)).isEqualTo(BoardChange.None)
    }

    @Test
    fun `tapping selects, changes selection, moves and deselects`() {
        val input = BoardInput(Position.START, enabled = true)
        assertThat(input.tap(sq("e2"))).isNull()
        assertThat(input.targets).containsExactly(sq("e3"), sq("e4"))
        input.tap(sq("g1"))
        assertThat(input.selected).isEqualTo(sq("g1"))
        assertThat(input.tap(sq("f3"))).isEqualTo(Move.parseUci("g1f3"))
        assertThat(input.selected).isNull()

        input.tap(sq("e2"))
        assertThat(input.tap(sq("e5"))).isNull()
        assertThat(input.selected).isNull()
        input.tap(sq("e7"))
        assertThat(input.selected).isNull()
    }

    @Test
    fun `a failed drop keeps the piece selected`() {
        val input = BoardInput(Position.START, enabled = true)
        input.pickUp(sq("e2"))
        assertThat(input.drop(sq("e6"))).isNull()
        assertThat(input.drop(null)).isNull()
        assertThat(input.selected).isEqualTo(sq("e2"))
        assertThat(input.drop(sq("e4"))).isEqualTo(Move.parseUci("e2e4"))
    }

    @Test
    fun `promotion waits for a choice and can be cancelled`() {
        val input = BoardInput(Fen.parse("4k3/P7/8/8/8/8/8/4K3 w - - 0 1"), enabled = true)
        input.tap(sq("a7"))
        assertThat(input.tap(sq("a8"))).isNull()
        assertThat(input.promotion).isNotNull()
        assertThat(input.promote(PieceType.KNIGHT)).isEqualTo(Move.parseUci("a7a8n"))
        assertThat(input.promotion).isNull()

        input.pickUp(sq("a7"))
        input.drop(sq("a8"))
        input.cancel()
        assertThat(input.promotion).isNull()
        assertThat(input.promote(PieceType.QUEEN)).isNull()
    }

    @Test
    fun `a disabled board ignores everything`() {
        val input = BoardInput(Position.START, enabled = false)
        input.pickUp(sq("e2"))
        assertThat(input.tap(sq("e2"))).isNull()
        assertThat(input.selected).isNull()
    }
}
