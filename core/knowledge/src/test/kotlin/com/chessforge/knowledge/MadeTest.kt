package com.chessforge.knowledge

import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.random.Random
import org.junit.Test

class MadeTest {

    private fun tasks(kind: String, count: Int = 150) = Random(11).let { random -> List(count) { Made.make("made:$kind", random) } }

    @Test
    fun `there is always another one`() {
        for (kind in listOf("squares", "notation", "stalemate", "castling", "asleep", "centre", "chased")) {
            val ids = tasks(kind).map { it.id }.toSet()
            assertWithMessage(kind).that(ids.size).isAtLeast(100)
        }
    }

    @Test
    fun `a written move leads from one touched square to the other, and nothing else is written like it`() {
        val written = tasks("notation").map { task ->
            val move = (task.look as Look.Written).move
            val san = San.format(task.position, move)
            assertWithMessage(san).that(task.squares).containsExactly(move.from, move.to)
            assertWithMessage(san).that(task.position.legalMoves.filter { San.format(task.position, it) == san }).containsExactly(move)
            san
        }
        // Everything the lesson has explained comes up.
        assertThat(written.any { 'x' in it }).isTrue()
        assertThat(written.any { '+' in it }).isTrue()
        assertThat(written).contains("O-O")
        assertThat(written.any { Regex("[NRQB][a-h1-8]x?[a-h][1-8].?").matches(it) }).isTrue()
    }

    @Test
    fun `the queen gives stalemate on exactly these squares`() {
        for (task in tasks("stalemate")) {
            val queen = task.position.pieces.entries.single { it.value.fenLetter == 'Q' }.key
            for (move in task.position.legalMovesFrom(queen)) {
                val after = task.position.play(move)
                assertWithMessage("${task.position.fen} $move").that(move.to in task.squares).isEqualTo(after.legalMoves.isEmpty() && !after.isCheck)
            }
        }
    }

    @Test
    fun `castling is possible to either side, to one, or not at all`() {
        val tasks = tasks("castling")
        assertThat(tasks.map { task -> task.squares.map { "$it" }.sorted().joinToString() }.toSet()).containsExactly("", "c1", "g1", "c1, g1")
        // One way free is what makes people think.
        assertThat(tasks.count { it.squares.size == 1 }).isAtLeast(tasks.size / 2)
    }

    @Test
    fun `openings show who sleeps, who looks at the middle and who is chased`() {
        for (task in tasks("asleep")) {
            val side = (task.look as Look.Asleep).side
            assertThat(task.squares.size).isIn(1..3)
            for (square in task.squares) assertThat(square.rank).isEqualTo(if (side == Side.WHITE) 0 else 7)
        }
        for (task in tasks("centre")) for (square in listOf("d4", "d5", "e4", "e5").map(com.chessforge.chess.Square::parse)) {
            val side = (task.look as Look.Centre).side
            assertThat(square in task.squares).isEqualTo(task.position.attackers(square, side).isNotEmpty())
        }
        for (task in tasks("chased")) {
            val (before, move) = task.look as Look.Chased
            assertThat(before.play(move).fen).isEqualTo(task.position.fen)
            for (square in task.squares) assertThat(task.position.attackers(square, before.sideToMove)).contains(move.to)
        }
    }
}
