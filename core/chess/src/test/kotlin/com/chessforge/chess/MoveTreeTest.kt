package com.chessforge.chess

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MoveTreeTest {

    private fun moves(text: String): List<Move> = text.split(' ').scan(Position.START to null as Move?) { (position, _), san ->
        San.parse(position, san)!!.let { position.play(it) to it }
    }.mapNotNull { it.second }

    private val game = MoveTree.of(Position.START, moves("e4 e5 Nf3 Nc6"))

    @Test
    fun `variations grow beside the main line`() {
        val e4 = moves("e4")
        val tree = game.add(e4, Move.parseUci("c7c5")).add(moves("e4 c5"), Move.parseUci("g1f3"), ENGINE_MARK)
        assertThat(tree.mainLine()).isEqualTo(moves("e4 e5 Nf3 Nc6"))
        assertThat(tree.next(e4).map { it.move.uci }).containsExactly("e7e5", "c7c5").inOrder()
        assertThat(tree.at(moves("e4 c5 Nf3"))!!.marks).containsExactly(ENGINE_MARK)
        assertThat(tree.at(moves("e4 c5 c3"))).isNull()
        // What is there already is not added again.
        assertThat(tree.add(e4, Move.parseUci("c7c5"))).isSameInstanceAs(tree)
        assertThat(game.next(e4)).hasSize(1)
    }

    @Test
    fun `a variation can become the main line, or go`() {
        val tree = game.add(moves("e4"), Move.parseUci("c7c5")).add(moves("e4 c5"), Move.parseUci("g1f3"))
        val promoted = tree.promote(moves("e4 c5"))
        assertThat(promoted.mainLine()).isEqualTo(moves("e4 c5 Nf3"))
        assertThat(promoted.next(moves("e4"))).hasSize(2)
        val pruned = promoted.remove(moves("e4 e5"))
        assertThat(pruned.next(moves("e4")).map { it.move.uci }).containsExactly("c7c5")
        assertThat(pruned.remove(moves("e4")).branches).isEmpty()
    }

    @Test
    fun `an impossible move is refused`() {
        val refused = runCatching { game.add(moves("e4"), Move.parseUci("e4e5")) }
        assertThat(refused.exceptionOrNull()).isInstanceOf(IllegalMoveException::class.java)
    }

    @Test
    fun `a tree survives being written and read`() {
        val tree = game.add(moves("e4"), Move.parseUci("c7c5")).add(moves("e4 c5"), Move.parseUci("g1f3")).add(moves("e4 c5"), Move.parseUci("b1c3"))
            .add(moves("e4 e5 Nf3"), Move.parseUci("d7d6"), ENGINE_MARK)
            .comment(moves("e4 c5 Nf3"), "open {or} closed?").comment(moves("e4"), "Best by test").comment(emptyList(), "What if?")
        val text = Pgn.write(listOf("Event" to "Test"), tree)
        val read = PgnReader.read(text).single()
        assertThat(read.problem).isNull()
        assertThat(MoveTree(read.start, read.branches, read.introduction)).isEqualTo(tree.comment(moves("e4 c5 Nf3"), "open (or) closed?"))
        assertThat(text.replace('\n', ' ')).contains("1. e4 {Best by test} 1... e5 (1... c5 2. Nf3 {open (or) closed?} (2. Nc3)) 2. Nf3 Nc6")
    }

    @Test
    fun `a position is put together from pieces, if it can be played`() {
        assertThat(Fen.compose(Position.START.pieces, Side.WHITE)).isEqualTo(Position.START)
        val kings = mapOf(Square.parse("e1") to Piece.WHITE_KING, Square.parse("e8") to Piece.BLACK_KING)
        assertThat(Fen.compose(kings, Side.BLACK)!!.sideToMove).isEqualTo(Side.BLACK)
        assertThat(Fen.compose(kings - Square.parse("e8"), Side.WHITE)).isNull()
        assertThat(Fen.compose(kings + (Square.parse("e2") to Piece.BLACK_ROOK), Side.BLACK)).isNull()
        assertThat(Fen.compose(kings + (Square.parse("a8") to Piece.WHITE_PAWN), Side.WHITE)).isNull()
        assertThat(Fen.compose(kings + (Square.parse("h1") to Piece.WHITE_ROOK), Side.WHITE)!!.castlingRights.allows(Side.WHITE, kingSide = true)).isTrue()
    }
}
