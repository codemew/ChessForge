package com.chessforge.analysis

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Square
import com.chessforge.knowledge.Look
import com.chessforge.knowledge.OpeningNames
import com.chessforge.knowledge.Problem
import com.chessforge.knowledge.Sight
import com.chessforge.knowledge.Vision
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.random.Random
import org.junit.Test

class WarmUpTest {

    private fun squares(vararg names: String) = names.map(Square::parse).toSet()

    @Test
    fun `asks for checks, for what is unprotected, and for what hangs`() {
        // White's rook hangs to the bishop; Black's knight is unprotected; the queen can give check on two squares.
        val position = Fen.parse("6k1/5ppp/8/3n4/8/5b2/8/3RQ1K1 w - - 0 1")
        val questions = WarmUp.questions(Problem("x", position, null, listOf(Move.parseUci("e1e8"))), 3).associate { it.look to it.squares }
        assertThat(questions[Look.Checks]).isEqualTo(squares("e8"))
        assertThat(questions[Look.Unprotected]).isEqualTo(squares("d5", "f3") - position.attackers(Square.parse("d5"), com.chessforge.chess.Side.BLACK).let { if (it.isEmpty()) emptySet() else squares("d5") })
        assertThat(questions[Look.Loose]).isEqualTo(squares("d1"))
    }

    @Test
    fun `moves that are only told lead to where the piece is`() {
        for (seed in 1..60) {
            val task = Vision.following(seed % 9, OpeningNames.instance, Random(seed))
            val sight = task.sight as Sight.Still
            val step = task.step as com.chessforge.knowledge.Step.Touch
            val piece = (step.look as Look.WhereIs).piece
            val end = sight.moves.fold(sight.position) { position, move -> position.play(move) }
            assertThat(end).isEqualTo(step.position)
            assertWithMessage("$seed").that(step.squares).isNotEmpty()
            assertThat(step.squares).isEqualTo(end.pieces.filterValues { it == piece }.keys)
            assertThat(sight.moves).hasSize(4 + 2 * (seed % 9).coerceAtMost(8))
        }
    }

    @Test
    fun `boards that are told in words grow with the level`() {
        fun size(level: Int) = (1..20).map { Vision.squares(level, Random(it)).step.position.pieces.size }.average()
        assertThat(size(0)).isLessThan(size(3))
        assertThat(size(3)).isLessThan(size(6))
    }
}
