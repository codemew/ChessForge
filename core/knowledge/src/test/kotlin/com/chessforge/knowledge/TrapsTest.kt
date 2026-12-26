package com.chessforge.knowledge

import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.google.common.truth.Truth.assertThat
import org.junit.ClassRule
import org.junit.Test

class TrapsTest {

    @Test
    fun `a game is recognised once a trap is being set`() {
        fun stages(moves: String) = traps.at(readMoves(moves).fold(Position.START, Position::play)).map { Triple(it.trap.id, it.isSet, it.isSprung) }
        assertThat(stages("e4 e5")).isEmpty()
        assertThat(stages("e4 e5 Bc4 Nc6")).containsExactly(Triple("scholars-mate", false, false))
        assertThat(stages("e4 e5 Bc4 Nc6 Qh5")).containsExactly(Triple("scholars-mate", true, false))
        assertThat(stages("e4 e5 Bc4 Nc6 Qh5 Nf6")).containsExactly(Triple("scholars-mate", false, true))
        assertThat(stages("e4 e5 Bc4 Nc6 Qh5 g6")).isEmpty()
    }

    /**
     * The marked move is a real mistake, the line that follows punishes it as well as anything could, and a price is named
     * exactly where setting the trap costs something.
     */
    @Test
    fun `Stockfish agrees with every trap`() {
        val problems = mutableListOf<String>()
        for (trap in traps.all) {
            // Everything from the point of view of the side that sets the trap.
            val before = -judge.score(trap.positions[trap.slip])
            val after = judge.score(trap.positions[trap.slip + 1])
            val end = judge.score(trap.positions.last()).let { if (trap.positions.last().sideToMove == trap.by) it else -it }
            val price = (trap.slip - 1 downTo 0 step 2).minOf { -judge.score(trap.positions[it + 1], nodes = 60_000) }
            if (after - before < 80 || after < 70) problems += "$trap: the mistake costs only $before to $after"
            if (end < minOf(after, 600) - 150) problems += "$trap: the line ends at $end after $after"
            if (if (trap.risk == null) price < -90 else price > -20) problems += "$trap: worth $price at its worst, risk ${trap.risk}"
            for (index in trap.slip + 1..trap.moves.lastIndex step 2) {
                val best = judge.score(trap.positions[index])
                val played = -judge.score(trap.positions[index + 1])
                if (played < minOf(best, 600) - 130) problems += "$trap: ${San.format(trap.positions[index], trap.moves[index])} gives $played instead of $best"
            }
        }
        assertThat(problems).isEmpty()
    }

    @Test
    fun `texts are short enough for a card`() {
        for (trap in traps.all) for (text in listOfNotNull(trap.tells, trap.avoid, trap.risk, trap.pun)) assertThat(text.length).isAtMost(180)
    }

    companion object {
        @ClassRule @JvmField
        val judge = Judge(nodes = 300_000)
        private val traps = Traps.load()
    }
}
