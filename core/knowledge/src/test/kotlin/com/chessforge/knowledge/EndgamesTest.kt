package com.chessforge.knowledge

import com.chessforge.chess.Position
import com.chessforge.chess.TerminalState
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.util.concurrent.ConcurrentLinkedQueue
import org.junit.Test

class EndgamesTest {

    private val endgames = Endgame.all()

    @Test
    fun `there are enough of both kinds, and each says how it is done`() {
        assertThat(endgames.size).isAtLeast(16)
        assertThat(endgames.count { it.goal == Endgame.Goal.DRAW }).isAtLeast(4)
        assertThat(endgames.map { it.id }).containsNoDuplicates()
        for (endgame in endgames) assertWithMessage("$endgame").that(endgame.how.length).isAtMost(200)
    }

    /** Stockfish plays both sides: what is asked of the player can be done, and not by accident. */
    @Test
    fun `every goal can be reached against the best defence`() {
        val waiting = ConcurrentLinkedQueue(endgames)
        val wrong = ConcurrentLinkedQueue<String>()
        Judge.crowd { quick, thorough ->
            while (true) {
                val endgame = waiting.poll() ?: break
                val start = thorough.score(endgame.position)
                if (endgame.goal == Endgame.Goal.DRAW && start !in -120..60) wrong += "$endgame is no draw: $start"
                if (endgame.goal != Endgame.Goal.DRAW && start < 180) wrong += "$endgame is not won: $start"
                if (!reaches(endgame, quick) && !reaches(endgame, thorough)) wrong += "$endgame: the goal was not reached"
            }
        }
        assertThat(waiting).isEmpty()
        assertWithMessage(wrong.joinToString("\n")).that(wrong.size).isEqualTo(0)
    }

    private fun reaches(endgame: Endgame, judge: Judge): Boolean {
        var position: Position = endgame.position
        val seen = mutableMapOf<String, Int>()
        repeat(120) {
            when (val end = position.terminalState) {
                is TerminalState.Checkmate -> return endgame.goal != Endgame.Goal.DRAW && end.winner == endgame.side
                null -> Unit
                else -> return endgame.goal == Endgame.Goal.DRAW
            }
            if (seen.merge(position.repetitionKey, 1, Int::plus) == 3) return endgame.goal == Endgame.Goal.DRAW
            val move = judge.best(position)
            if (endgame.goal == Endgame.Goal.QUEEN && move.promotion != null && position.sideToMove == endgame.side) return true
            position = position.play(move)
        }
        // Forty moves without losing are as good as a draw.
        return endgame.goal == Endgame.Goal.DRAW && judge.score(position) in -120..120
    }
}
