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

    @Test
    fun `what is wrong with pieces on a board is told apart`() {
        fun board(vararg pieces: Pair<String, Piece>) = pieces.associate { (at, piece) -> Square.parse(at) to piece }
        val kings = board("e1" to Piece.WHITE_KING, "e8" to Piece.BLACK_KING)
        val pawns = "abcdefgh".associate { Square.parse("${it}2") to Piece.WHITE_PAWN }
        assertThat(Fen.faultOf(kings, Side.WHITE)).isNull()
        assertThat(Fen.faultOf(emptyMap(), Side.WHITE)).isEqualTo(Fen.Fault.KINGS)
        assertThat(Fen.faultOf(kings + board("a3" to Piece.WHITE_KING), Side.WHITE)).isEqualTo(Fen.Fault.KINGS)
        assertThat(Fen.faultOf(kings + board("a1" to Piece.BLACK_PAWN), Side.WHITE)).isEqualTo(Fen.Fault.PAWN_ON_LAST_RANK)
        val check = kings + board("e4" to Piece.BLACK_ROOK)
        assertThat(Fen.faultOf(check, Side.BLACK)).isEqualTo(Fen.Fault.KING_LEFT_IN_CHECK)
        assertThat(Fen.faultOf(check, Side.WHITE)).isNull()

        // Eight pawns and two queens are one too many, seven and two are not.
        assertThat(Fen.faultOf(kings + pawns + board("d1" to Piece.WHITE_QUEEN), Side.WHITE)).isNull()
        val twoQueens = kings + pawns + board("d1" to Piece.WHITE_QUEEN, "d4" to Piece.WHITE_QUEEN)
        assertThat(Fen.faultOf(twoQueens, Side.WHITE)).isEqualTo(Fen.Fault.TOO_MANY)
        assertThat(Fen.compose(twoQueens, Side.WHITE)).isNull()
        assertThat(Fen.faultOf(twoQueens - Square.parse("h2"), Side.WHITE)).isNull()
        assertThat(Fen.faultOf(kings + pawns + board("a3" to Piece.WHITE_PAWN), Side.WHITE)).isEqualTo(Fen.Fault.TOO_MANY)
        // Black's pieces do not use up White's pawns.
        assertThat(Fen.faultOf(kings + pawns + board("a7" to Piece.BLACK_QUEEN, "b7" to Piece.BLACK_QUEEN), Side.WHITE)).isNull()
    }

    @Test
    fun `castling is allowed from home unless it has been lost`() {
        val pieces = Position.START.pieces.filterValues { it.type == PieceType.KING || it.type == PieceType.ROOK }
        fun rights(lost: CastlingRights, without: String? = null) = Fen.compose(pieces.filterKeys { it.toString() != without }, Side.WHITE, lost)!!.castlingRights.toString()
        assertThat(rights(CastlingRights.NONE)).isEqualTo("KQkq")
        assertThat(rights(CastlingRights.of(Side.WHITE))).isEqualTo("kq")
        assertThat(rights(CastlingRights.NONE.with(Side.BLACK, kingSide = true))).isEqualTo("KQq")
        assertThat(rights(CastlingRights.ALL)).isEqualTo("-")
        // Nothing comes back where a rook is missing.
        assertThat(rights(CastlingRights.NONE, without = "h1")).isEqualTo("Qkq")
        assertThat(Fen.homes(pieces.filterKeys { it.toString() != "e8" })).isEqualTo(CastlingRights.of(Side.WHITE))
        // A king that has moved and come back.
        val back = listOf("e1e2", "a8b8", "e2e1", "b8a8").map(Move::parseUci).fold(Fen.compose(pieces, Side.WHITE)!!, Position::play)
        assertThat((Fen.homes(back.pieces) - back.castlingRights).toString()).isEqualTo("KQq")
        assertThat(Fen.compose(back.pieces, back.sideToMove, Fen.homes(back.pieces) - back.castlingRights)!!.castlingRights).isEqualTo(back.castlingRights)
    }
}
