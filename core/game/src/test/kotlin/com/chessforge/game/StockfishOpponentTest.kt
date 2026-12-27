package com.chessforge.game

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineLine
import com.chessforge.engine.EngineStrength
import com.chessforge.engine.Score
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.SearchResult
import com.google.common.truth.Truth.assertThat
import kotlin.random.Random
import kotlinx.coroutines.runBlocking
import org.junit.Test

class StockfishOpponentTest {

    private fun versus(level: ComputerLevel) = GameMode.VersusComputer(Side.WHITE, level, takebacksAllowed = true)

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
        StockfishOpponent(engine).decide(Game.new(), versus(ComputerLevel.LEVEL_7))
        assertThat(engine.request!!.strength).isEqualTo(EngineStrength.Limited(1900))
        assertThat(ComputerLevel.LEVEL_7.engineElo).isEqualTo(1900)
        assertThat(ComputerLevel.LEVEL_1.engineElo).isNull()
        assertThat(ComputerLevel.LEVEL_10.engineElo).isNull()
    }

    /** Likes a certain move, and remembers another for the first turn. */
    private class Fan(private val favourite: String, private val opening: String? = null) : Character {
        val asked = mutableListOf<List<String>>()
        override suspend fun remember(game: Game, mode: GameMode.VersusComputer) = opening?.let(Move::parseUci)
        override suspend fun appeal(game: Game, mode: GameMode.VersusComputer, lines: List<EngineLine>): List<Double> {
            asked += lines.map { it.move.uci }
            return lines.map { if (it.move.uci == favourite) 1.0 else 0.0 }
        }
    }

    private fun styled(level: ComputerLevel, style: Style = Style.ATTACKER) = versus(level).copy(style = style)

    @Test
    fun `a style decides between moves that are about as good, and only between them`() = runBlocking {
        val fan = Fan("d2d4")
        assertThat(StockfishOpponent(FixedEngine(lines), character = fan).decide(Game.new(), styled(ComputerLevel.LEVEL_7))).isEqualTo(ComputerDecision.Play(Move.parseUci("d2d4")))
        assertThat(fan.asked.single()).containsExactly("e2e4", "d2d4")
        // Too much worse, however attractive.
        assertThat(StockfishOpponent(FixedEngine(lines), character = Fan("a2a3")).decide(Game.new(), styled(ComputerLevel.LEVEL_7))).isEqualTo(ComputerDecision.Play(Move.parseUci("e2e4")))
    }

    @Test
    fun `a mistake of the level stays a mistake`() = runBlocking {
        val lines = listOf(line("e2e4", 40), line("d2d4", 30), line("f2f3", -400), line("g2g4", -420))
        assertThat(StockfishOpponent.choose(lines, Move.parseUci("f2f3"), 40) { each -> each.map { if (it.move.uci == "g2g4" || it.move.uci == "e2e4") 1.0 else 0.0 } }.uci).isEqualTo("g2g4")
    }

    @Test
    fun `a decided game is finished without style`() = runBlocking {
        val lines = listOf(line("e2e4", 1_200), line("d2d4", 1_190))
        assertThat(StockfishOpponent(FixedEngine(lines), character = Fan("d2d4")).decide(Game.new(), styled(ComputerLevel.LEVEL_8))).isEqualTo(ComputerDecision.Play(Move.parseUci("e2e4")))
    }

    @Test
    fun `what is known by heart needs no engine, unless it is not legal`() = runBlocking {
        val engine = FixedEngine(lines)
        assertThat(StockfishOpponent(engine, character = Fan("d2d4", opening = "g1f3")).decide(Game.new(), styled(ComputerLevel.LEVEL_7))).isEqualTo(ComputerDecision.Play(Move.parseUci("g1f3")))
        assertThat(engine.request).isNull()
        assertThat(StockfishOpponent(engine, character = Fan("d2d4", opening = "e7e5")).decide(Game.new(), styled(ComputerLevel.LEVEL_7))).isEqualTo(ComputerDecision.Play(Move.parseUci("d2d4")))
    }

    @Test
    fun `the plain style leaves everything to the level`() = runBlocking {
        val fan = Fan("d2d4")
        StockfishOpponent(FixedEngine(lines), character = fan).decide(Game.new(), styled(ComputerLevel.LEVEL_7, Style.UNIVERSAL))
        StockfishOpponent(FixedEngine(lines), character = fan).decide(Game.new(), styled(ComputerLevel.LEVEL_2, Style.UNIVERSAL))
        assertThat(fan.asked).isEmpty()
    }

    @Test
    fun `claims an available draw only when not better`() = runBlocking {
        val drawn = Game.new(Fen.parse("4k3/8/8/8/8/8/8/R3K3 b - - 100 80"))
        fun decide(score: Int) = runBlocking {
            StockfishOpponent(FixedEngine(listOf(line("e8e7", score)))).decide(drawn, versus(ComputerLevel.LEVEL_10))
        }
        assertThat(decide(-500)).isEqualTo(ComputerDecision.ClaimDraw)
        assertThat(decide(500)).isEqualTo(ComputerDecision.Play(Move.parseUci("e8e7")))
    }

    /** White has won the queen for nothing with the fourth move and then moves a rook to and fro. */
    private val hopeless = "e2e4 e7e5 g1f3 d8g5 f3g5 a7a6 h1g1 a6a5 g1h1 a5a4 h1g1".split(' ')
        .fold(Game.new()) { game, move -> game.play(Move.parseUci(move)) }

    @Test
    fun `strong levels resign what is lost, and weak ones let the player finish it`() = runBlocking<Unit> {
        fun decide(level: ComputerLevel, score: Int, game: Game = hopeless) = runBlocking {
            StockfishOpponent(FixedEngine(listOf(line("a4a3", score)))).decide(game, versus(level))
        }
        for (level in ComputerLevel.entries) {
            val isStrong = level >= ComputerLevel.LEVEL_6
            assertThat(decide(level, -1_200) == ComputerDecision.Resign).isEqualTo(isStrong)
            // As long as there is something to hope for, it plays on.
            assertThat(decide(level, -700)).isNotEqualTo(ComputerDecision.Resign)
        }
        // The queen has only just gone, and may be taken back.
        val just = hopeless.moves.take(5).fold(Game.new()) { game, move -> game.play(move) }
        assertThat(decide(ComputerLevel.LEVEL_10, -1_200, just)).isNotEqualTo(ComputerDecision.Resign)
        // A position somebody has set up to win it is there to be won.
        val exercise = listOf("a1a2", "e8e7", "a2a3", "e7e8", "a3a4", "e8e7", "a4a3").fold(Game.new(Fen.parse("4k3/8/8/8/8/8/8/QR2K3 w - - 0 1"))) { game, move -> game.play(Move.parseUci(move)) }
        assertThat(decide(ComputerLevel.LEVEL_10, -2_000, exercise)).isNotEqualTo(ComputerDecision.Resign)
    }

    @Test
    fun `a draw is agreed to by whoever stands worse, or when little is left to play for`() = runBlocking<Unit> {
        fun accepts(score: Int, game: Game) = runBlocking { StockfishOpponent(FixedEngine(listOf(line("e2e4", score)))).acceptsDraw(game, versus(ComputerLevel.LEVEL_4)) }
        val early = Game.new().play(Move.parseUci("e2e4")).play(Move.parseUci("e7e5"))
        val bare = Game.new(Fen.parse("4k3/pp3r2/8/8/8/8/PP3R2/4K3 w - - 0 30"))
        // The score is that of the player, who is to move.
        assertThat(accepts(150, early)).isTrue()
        assertThat(accepts(0, early)).isFalse()
        assertThat(accepts(-150, early)).isFalse()
        assertThat(accepts(150, bare)).isTrue()
        assertThat(accepts(0, bare)).isTrue()
        assertThat(accepts(-150, bare)).isFalse()
    }
}
