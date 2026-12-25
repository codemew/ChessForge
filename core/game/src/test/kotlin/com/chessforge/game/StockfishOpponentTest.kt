package com.chessforge.game

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineLine
import com.chessforge.engine.EngineStrength
import com.chessforge.engine.Score
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.SearchResult
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.runBlocking
import org.junit.Test
import kotlin.random.Random

class StockfishOpponentTest {

    private class FixedEngine(private val lines: List<EngineLine>) : ChessEngine {
        var request: SearchRequest? = null
        override suspend fun name() = "fixed"
        override suspend fun release() = Unit
        override suspend fun search(request: SearchRequest) = SearchResult(lines.first().move, lines).also { this.request = request }
    }

    private fun line(uci: String, centipawns: Int) = EngineLine(Score.Centipawns(centipawns), 1, listOf(Move.parseUci(uci)))

    private val lines = listOf(line("e2e4", 40), line("d2d4", 30), line("a2a3", -60), line("f2f3", -400), line("g2g4", -2_000))

    private fun frequencies(level: ComputerLevel): Map<String, Int> {
        val play = level.play as ComputerLevel.Play.Sampled
        val random = Random(1)
        return List(4_000) { StockfishOpponent.sample(lines, play, random).move.uci }.groupingBy { it }.eachCount()
    }

    @Test
    fun `weak levels prefer better moves but do not insist on them`() {
        val counts = frequencies(ComputerLevel.LEVEL_1)
        assertThat(counts.getValue("e2e4")).isGreaterThan(counts.getValue("a2a3"))
        assertThat(counts.getValue("a2a3")).isGreaterThan(counts.getValue("f2f3"))
        assertThat(counts).doesNotContainKey("g2g4")
    }

    @Test
    fun `higher sampled levels err less`() {
        fun errors(level: ComputerLevel) = frequencies(level).filterKeys { it !in setOf("e2e4", "d2d4") }.values.sum()
        val errors = listOf(ComputerLevel.LEVEL_1, ComputerLevel.LEVEL_2, ComputerLevel.LEVEL_3, ComputerLevel.LEVEL_4).map(::errors)
        assertThat(errors).isInStrictOrder(Comparator.reverseOrder<Int>())
    }

    @Test
    fun `strong levels use Stockfish's own limiter`() = runBlocking {
        val engine = FixedEngine(lines)
        StockfishOpponent(engine).decide(Game.new(), ComputerLevel.LEVEL_7)
        assertThat(engine.request!!.strength).isEqualTo(EngineStrength.Limited(1900))
        assertThat(ComputerLevel.LEVEL_7.engineElo).isEqualTo(1900)
        assertThat(ComputerLevel.LEVEL_1.engineElo).isNull()
        assertThat(ComputerLevel.LEVEL_10.engineElo).isNull()
    }

    @Test
    fun `claims an available draw only when not better`() = runBlocking {
        val drawn = Game.new(Fen.parse("4k3/8/8/8/8/8/8/R3K3 b - - 100 80"))
        fun decide(score: Int) = runBlocking {
            StockfishOpponent(FixedEngine(listOf(line("e8e7", score)))).decide(drawn, ComputerLevel.LEVEL_10)
        }
        assertThat(decide(-500)).isEqualTo(ComputerDecision.ClaimDraw)
        assertThat(decide(500)).isEqualTo(ComputerDecision.Play(Move.parseUci("e8e7")))
    }
}
