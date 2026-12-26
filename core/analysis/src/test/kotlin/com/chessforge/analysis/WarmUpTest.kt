package com.chessforge.analysis

import com.chessforge.chess.Fen
import com.chessforge.chess.Square
import com.chessforge.knowledge.Look
import com.chessforge.knowledge.OpeningNames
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
        val questions = WarmUp.answers(position, seed = 0).toMap()
        assertThat(questions[Look.Checks]).isEqualTo(squares("e8"))
        assertThat(questions[Look.Unprotected]).isEqualTo(squares("d5", "f3") - position.attackers(Square.parse("d5"), com.chessforge.chess.Side.BLACK).let { if (it.isEmpty()) emptySet() else squares("d5") })
        assertThat(questions[Look.Loose]).isEqualTo(squares("d1"))
    }

    @Test
    fun `the questions of a good thinker are answered by the rules`() {
        // The knight on c4 can be taken by the pawn; the pawns on d5 and e6 cannot leave; the bishop on c1 sees nothing.
        val position = Fen.parse("r2q1rk1/pp3ppp/2n1pn2/3p4/2N5/2P1PP2/PP3P1P/R1BQ1RK1 b - - 0 13")
        val answers = WarmUp.answers(position, seed = 1).toMap()
        assertThat(answers[Look.Forcing]).contains(Square.parse("d5"))
        assertThat(answers[Look.Unprotected]).contains(Square.parse("c4"))

        // Two attackers, one protector: the pawn is won, and the knight should take first, not the queen.
        val exchange = WarmUp.answers(Fen.parse("4k3/8/4p3/3p4/8/4N3/3R4/4K3 w - - 0 1"), seed = 1).toMap()
        assertThat(exchange[Look.Exchange(Square.parse("d5"))]).isEmpty()
        val won = WarmUp.answers(Fen.parse("4k3/8/2n5/3p4/8/2N5/8/3RK3 w - - 0 1"), seed = 1).toMap()
        assertThat(won.keys.filterIsInstance<Look.Exchange>()).isEmpty()

        // No pawn of White's will ever guard d3 or d4 again.
        val weak = WarmUp.answers(Fen.parse("r2qk2r/ppp2ppp/2n2n2/4p3/8/2N2N2/PP3PPP/R2QK2R w KQkq - 0 9"), seed = 1).toMap()[Look.Weak]!!
        assertThat(weak).containsAtLeastElementsIn(squares("d3", "d4"))
        assertThat(weak).doesNotContain(Square.parse("c3"))
    }

    @Test
    fun `all seven questions come round, and never the same ones for every problem`() {
        val problems = com.chessforge.knowledge.Problems.load().entries.filter { it.rating in 900..1500 }.take(300).map { it.open() }
        val asked = problems.flatMap { WarmUp.questions(it, 2) }
        val kinds = asked.map { it.look!!::class }.groupingBy { it }.eachCount()
        assertThat(kinds.keys).containsExactly(
            Look.Checks::class, Look.Forcing::class, Look.Loose::class, Look.Unprotected::class, Look.Exchange::class, Look.Weak::class, Look.Idle::class,
        )
        for ((kind, count) in kinds) assertWithMessage("$kind").that(count).isAtLeast(10)
        for (step in asked) {
            assertThat(step.squares.size).isAtMost(5)
            if (step.look?.isOpen == false) assertThat(step.squares).isNotEmpty()
        }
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
