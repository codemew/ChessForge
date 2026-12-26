package com.chessforge.knowledge

import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.abs
import org.junit.ClassRule
import org.junit.Test

class OpeningsTest {

    private fun position(moves: String) = readMoves(moves).fold(Position.START, Position::play)

    @Test
    fun `positions are named however they come about`() {
        assertThat(OpeningNames.instance.all.size).isAtLeast(3_800)
        val direct = openings.nameOf(position("d4 d5 c4 e6 Nc3 Nf6"))
        assertThat(direct?.family).isEqualTo("Queen's Gambit Declined")
        assertThat(openings.nameOf(position("c4 e6 Nc3 Nf6 d4 d5"))).isEqualTo(direct)
        assertThat(openings.nameOf(position("e4 e5 Nf3 Nc6 Bc4"))?.name).isEqualTo("Italian Game")
        assertThat(openings.nameOf(Position.START)).isNull()
    }

    @Test
    fun `every name leads to the most specific guide`() {
        fun guide(moves: String) = openings.nameOf(position(moves))?.let(openings::guideFor)?.id
        assertThat(guide("e4 e5 Nf3 Nc6 Bc4")).isEqualTo("italian")
        assertThat(guide("e4 e5 Nf3 Nc6 Bc4 Nf6")).isEqualTo("two-knights")
        assertThat(guide("e4 e5 Nf3 Nc6 Bb5 Nf6")).isEqualTo("berlin")
        assertThat(guide("e4 e5 Nf3 Nc6 Bb5 a6")).isEqualTo("ruy-lopez")
        assertThat(guide("e4 c5")).isNull()
    }

    @Test
    fun `every guide is reached by its own line`() {
        for (guide in openings.guides) {
            val names = (1..guide.moves.size).mapNotNull { openings.nameOf(guide.positionAt(it)) }
            assertWithMessage("$guide among $names").that(names.mapNotNull(openings::guideFor)).contains(guide)
        }
    }

    /** The teacher speaks after the first moves of each opening, and no explanation is left over. */
    @Test
    fun `the moves that make an opening are explained`() {
        for (guide in openings.guides) {
            val silent = (1..minOf(5, guide.moves.size)).filter { openings.why(guide.moves.take(it)) == null }
            assertWithMessage("$guide, moves without a reason").that(silent.size).isAtMost(3)
            val own = guide.moves.indices.count { it % 2 == (if (guide.side == Side.WHITE) 0 else 1) && openings.why(guide.moves.take(it + 1)) != null }
            assertWithMessage("$guide, reasons for the side that chooses it").that(own).isAtLeast(2)
        }
        val used = openings.guides.flatMap { guide -> guide.moves.indices.map { guide.moves.take(it + 1) } }.toSet()
        assertWithMessage("reasons for moves that no line plays").that(openings.explained - used).isEmpty()
    }

    @Test
    fun `texts are short enough for a card`() {
        for (guide in openings.guides) {
            for (text in listOf(guide.idea, guide.watch, guide.plan(Side.WHITE), guide.plan(Side.BLACK), guide.pun)) {
                assertWithMessage("$guide: $text").that(text.length).isAtMost(200)
            }
        }
        for (side in Side.entries) for (level in 1..3) {
            assertWithMessage("openings for $side at level $level").that(openings.guides.count { it.side == side && it.level == level }).isAtLeast(3)
        }
    }

    @Test
    fun `Stockfish agrees that both sides can play these lines`() {
        val problems = mutableListOf<String>()
        for (guide in openings.guides) {
            val limit = if (guide.isGambit) 150 else 110
            for (count in guide.moves.size - 1..guide.moves.size) {
                val score = judge.score(guide.positionAt(count))
                if (abs(score) > limit) problems += "$guide after ${San.format(guide.positionAt(count - 1), guide.moves[count - 1])}: $score"
            }
        }
        assertThat(problems).isEmpty()
    }

    companion object {
        @ClassRule @JvmField
        val judge = Judge(nodes = 120_000)
        private val openings = Openings.load()
    }
}
