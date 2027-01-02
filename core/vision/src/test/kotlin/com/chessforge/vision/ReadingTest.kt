package com.chessforge.vision

import com.chessforge.chess.Fen
import com.chessforge.chess.Piece
import com.chessforge.chess.Position
import com.chessforge.chess.Square
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class ReadingTest {

    private val photo = Photo(1, 1, IntArray(1))
    private val camera = Camera.of(listOf(Spot(0.0, 800.0), Spot(0.0, 0.0), Spot(800.0, 0.0), Spot(800.0, 800.0)), 800, 800)!!

    /** What would be seen if [pieces] stood there and a1 were the first corner. [others] says what a square could be as well, and how likely. */
    private fun reading(pieces: Map<Square, Piece>, others: Map<String, Pair<Piece?, Float>> = emptyMap()) = Reading(
        photo, camera,
        Array(64) { place ->
            // From a1 the first edge goes up to a8.
            val square = Square(place % 8 * 8 + place / 8)
            FloatArray(13) { 0.001f }.also { chances ->
                val (other, share) = others["$square"] ?: (null to 0f)
                chances[pieces[square]?.let { it.ordinal + 1 } ?: 0] = 0.98f - share
                if (share > 0) chances[other?.let { it.ordinal + 1 } ?: 0] = share
            }
        },
    )

    private fun pieces(field: String) = placed(field)

    @Test
    fun `the pieces stand where they are seen, whichever corner is that of a1`() {
        val start = reading(Position.START.pieces)
        assertThat(start.likelyTurn).isEqualTo(0)
        assertThat(start.arranged(0)).isEqualTo(Arrangement(Position.START.pieces, emptySet()))
        // Seen from the other side everything is across the board.
        assertThat(start.arranged(2).pieces).isEqualTo(Position.START.pieces.mapKeys { (square, _) -> Square(63 - square.index) })
        for (turn in 0..3) assertWithMessage("$turn").that(start.arranged(turn).pieces.size).isAtLeast(16)
    }

    @Test
    fun `White is taken to be where its pieces came from, also late in a game`() {
        for (field in listOf("8/5pk1/6p1/7p/7P/6P1/5PK1/8", "r1b2rk1/p2p1p1p/nppP2p1/3n1qN1/2N1QB2/2P3P1/PP2PPBP/R3K2R")) {
            assertWithMessage(field).that(reading(pieces(field)).likelyTurn).isEqualTo(0)
            assertWithMessage("$field from Black's side").that(reading(pieces(field).mapKeys { (square, _) -> Square(63 - square.index) }).likelyTurn).isEqualTo(2)
        }
    }

    @Test
    fun `what cannot be in a game is taken for the next most likely thing, and marked`() {
        // Two white kings, of which one is rather a queen.
        val kings = reading(pieces("4k3/8/8/8/3K4/8/8/4K3"), mapOf("d4" to (Piece.WHITE_QUEEN to 0.4f))).arranged(0)
        assertThat(Fen.compose(kings.pieces, com.chessforge.chess.Side.WHITE)?.fen).startsWith("4k3/8/8/8/3Q4/8/8/4K3 w")
        assertThat(kings.unsure).containsExactly(Square.parse("d4"))
        // No king at all, but something that might be one.
        val missing = reading(pieces("4k3/8/8/8/8/8/8/4Q3"), mapOf("e1" to (Piece.WHITE_KING to 0.3f))).arranged(0)
        assertThat(missing.pieces[Square.parse("e1")]).isEqualTo(Piece.WHITE_KING)
        // A pawn cannot stand on the last rank.
        val pawn = reading(pieces("P3k3/8/8/8/8/8/8/4K3"), mapOf("a8" to (Piece.WHITE_BISHOP to 0.1f))).arranged(0)
        assertThat(pawn.pieces[Square.parse("a8")]).isEqualTo(Piece.WHITE_BISHOP)
        // Nor are there nine.
        val nine = reading(pieces("4k3/pppppppp/p7/8/8/8/8/4K3"), mapOf("c7" to (Piece.BLACK_BISHOP to 0.3f))).arranged(0)
        assertThat(nine.pieces[Square.parse("c7")]).isEqualTo(Piece.BLACK_BISHOP)
        assertThat(nine.pieces.values.count { it == Piece.BLACK_PAWN }).isEqualTo(8)
    }

    @Test
    fun `a king that is nowhere to be seen is not invented`() {
        assertThat(reading(pieces("8/8/8/8/8/8/PPPPPPPP/4K3")).arranged(0).pieces.values).doesNotContain(Piece.BLACK_KING)
        assertThat(reading(emptyMap()).arranged(0).pieces).isEmpty()
    }
}
