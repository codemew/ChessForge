package com.chessforge.analysis

import com.chessforge.chess.Position
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.SearchResult
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class PonderTest {

    private class Counting(private val score: Score) : ChessEngine {
        val nodes = mutableListOf<Long>()
        override suspend fun name() = "Counting"
        override suspend fun release() = Unit
        override suspend fun search(request: SearchRequest): SearchResult {
            nodes += checkNotNull(request.limits.nodes)
            val move = request.start.legalMoves.first()
            return SearchResult(move, listOf(EngineLine(score, 10, listOf(move))))
        }
    }

    private suspend fun ponder(engine: Counting, isSparing: () -> Boolean = { false }): Int {
        var told = 0
        Analyst(engine, isSparing).ponder(Position.START, emptyList()) { told++ }
        return told
    }

    @Test
    fun `thinking goes deeper step by step, but not far when power is short`() = runTest {
        val engine = Counting(Score.Centipawns(20))
        assertThat(ponder(engine)).isEqualTo(4)
        assertThat(engine.nodes).isInStrictOrder()

        val sparing = Counting(Score.Centipawns(20))
        assertThat(ponder(sparing) { true }).isEqualTo(2)
        assertThat(sparing.nodes.sum()).isLessThan(engine.nodes.sum() / 10)

        // Running low in the middle of it counts as well.
        val fading = Counting(Score.Centipawns(20))
        assertThat(ponder(fading) { fading.nodes.size >= 3 }).isEqualTo(3)
        assertThat(ponder(Counting(Score.Mate(2)))).isEqualTo(1)
    }
}
