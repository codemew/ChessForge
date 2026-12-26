package com.chessforge.opponent

import com.chessforge.analysis.Phase
import com.chessforge.analysis.points
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.SearchResult
import com.chessforge.game.ComputerDecision
import com.chessforge.game.Game
import com.google.common.collect.Range
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.ln
import kotlin.random.Random
import kotlinx.coroutines.runBlocking
import org.junit.Test

class TwinTest {

    /** Only counts the pieces, which is quick and as good as anything to tell people apart by. */
    private object Counter : ChessEngine {
        override suspend fun name() = "Counter"
        override suspend fun release() = Unit
        override suspend fun search(request: SearchRequest): SearchResult {
            val position = request.moves.fold(request.start, Position::play)
            val lines = position.legalMoves.map { EngineLine(Score.Centipawns(value(position.play(it), position.sideToMove)), 1, listOf(it)) }.sortedByDescending { it.score }
            return SearchResult(lines.first().move, lines)
        }

        private fun value(position: Position, side: Side) = position.pieces.values.sumOf { (if (it.side == side) 100 else -100) * it.type.points }
    }

    private fun game(vararg moves: String) = moves.fold(Game.new()) { game, san -> game.play(San.parse(game.position, san)!!) }

    /** Games of somebody who goes by [weights], or plays [opening] first, against somebody who plays anything. */
    private fun play(weights: (Phase) -> DoubleArray, games: Int, seed: Int, opening: List<String> = emptyList()): List<List<Choice>> = runBlocking {
        val random = Random(seed)
        List(games) {
            var game = Game.new()
            while (!game.isOver && game.plies.size < 50) {
                val move = if (game.sideToMove == Side.BLACK) game.position.legalMoves.random(random) else {
                    val known = opening.getOrNull(game.plies.size / 2)?.let { San.parse(game.position, it) }
                    known ?: decide(game, weights(Phase.of(game.position)), random)
                }
                game = game.play(move)
            }
            game.choices(Side.WHITE, Look.encode(Counter.lookThrough(game, Side.WHITE)))!!.map { it.second }
        }
    }

    private suspend fun decide(game: Game, weights: DoubleArray, random: Random): Move {
        val moves = game.moves
        val choice = Choice(game.position, Look.at(Counter, game.start, moves, game.position), moves.lastOrNull(), moves.getOrNull(moves.size - 2), -1)
        var rest = random.nextDouble()
        return choice.moves[chances(Cue.of(choice), weights).indexOfFirst { rest -= it; rest <= 0 }.coerceAtLeast(0)]
    }

    private fun somebody(rating: Int, vararg tastes: Pair<Cue, Double>) = { phase: Phase -> Usual.weights(rating, phase).also { for ((cue, extra) in tastes) it[cue.ordinal] += extra } }

    /** How likely the Twin finds what was chosen, on average and as a logarithm. */
    private fun Twin.likelihood(games: List<List<Choice>>) = games.flatten().map { ln(chances(it)[it.chosen]) }.average()

    @Test
    fun `it knows its own player from others of the same strength`() {
        val tastes = listOf(
            arrayOf(Cue.TRADES to 2.0, Cue.QUEEN to 1.0),
            arrayOf(Cue.TRADES to -2.0, Cue.KNIGHT to 1.0),
            arrayOf(Cue.EDGE_PAWNS to 2.0, Cue.CHECKS to 2.0),
        )
        val people = tastes.mapIndexed { index, taste -> play(somebody(1500, *taste), 20, seed = index) }
        val twins = people.map { Twin.learn(it.dropLast(6)) }
        for ((index, games) in people.withIndex()) {
            val fits = twins.map { it.likelihood(games.takeLast(6)) }
            assertWithMessage("$index: $fits").that(fits.indices.maxBy(fits::get)).isEqualTo(index)
        }
    }

    @Test
    fun `it is as strong as its player`() {
        val ratings = listOf(900, 1500, 2100).map { Twin.learn(play(somebody(it), 12, seed = it)).rating }
        assertThat(ratings).isInStrictOrder()
        assertThat(ratings.first()).isLessThan(1300)
        assertThat(ratings.last()).isGreaterThan(1700)
    }

    @Test
    fun `it plays the player's opening, and answers as they do`() {
        val twin = Twin.learn(play(somebody(1500), 12, seed = 5, opening = listOf("b3", "Bb2", "e3")))
        val other = Twin.learn(play(somebody(1500), 12, seed = 6))
        fun Twin.chance(san: String, vararg before: String) = runBlocking {
            val game = game(*before)
            val moves = game.moves
            val choice = Choice(game.position, Look.at(Counter, game.start, moves, game.position), moves.lastOrNull(), moves.getOrNull(moves.size - 2), -1)
            chances(choice)[choice.moves.indexOf(San.parse(game.position, san))]
        }
        assertThat(twin.chance("b3")).isGreaterThan(0.8)
        assertThat(other.chance("b3")).isLessThan(0.2)
        // No game went like this, but the bishop always goes there.
        val before = arrayOf("b3", "h5", "h3", "h4")
        assertThat(twin.chance("Bb2", *before)).isGreaterThan(3 * other.chance("Bb2", *before))
    }

    @Test
    fun `what it has learned can be written down and read again`() {
        val games = play(somebody(1200, Cue.PAWN to 1.0), 11, seed = 3)
        val twin = Twin.learn(games)
        val again = Twin.decode(twin.encode())!!
        assertThat(listOf(again.rating, again.games, again.moves, again.agreement)).isEqualTo(listOf(twin.rating, 11, games.sumOf { it.size }, twin.agreement))
        for (choice in games.last()) assertThat(again.chances(choice)).isEqualTo(twin.chances(choice))
        assertThat(Twin.decode(twin.encode().copyOf(50))).isNull()
        assertThat(Twin.decode(byteArrayOf())).isNull()
    }

    @Test
    fun `it says how often it is right about games it has not seen`() {
        val games = play(somebody(1500), 20, seed = 8)
        val twin = Twin.learn(games)
        val before = Twin.learn(games.dropLast(4))
        assertThat(twin.agreement).isWithin(1e-9).of(games.takeLast(4).flatten().map { before.draw(before.chances(it))[it.chosen] }.average())
        assertThat(twin.agreement).isIn(Range.closed(0.1, 0.9))
    }

    @Test
    fun `it plays legal moves of its own, and takes a draw unless it stands better`() = runBlocking<Unit> {
        val twin = Twin.learn(play(somebody(1500), 3, seed = 1))
        val first = (1..40).map { twin.decide(Counter, Game.new(), Random(it)) as ComputerDecision.Play }
        assertThat(first.all { Position.START.isLegal(it.move) }).isTrue()
        assertThat(first.toSet().size).isGreaterThan(3)
        val shuffle = listOf("Nf3", "Nf6", "Ng1", "Ng8", "Nf3", "Nf6", "Ng1", "Ng8")
        assertThat(twin.decide(Counter, game(*shuffle.toTypedArray()), Random(1))).isEqualTo(ComputerDecision.ClaimDraw)
        val ahead = shuffle.fold(Game.new(Fen.parse("rnb1kbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"))) { game, san -> game.play(San.parse(game.position, san)!!) }
        assertThat(twin.decide(Counter, ahead, Random(1))).isInstanceOf(ComputerDecision.Play::class.java)
    }

    @Test
    fun `looks that belong to another game are not used`() = runBlocking<Unit> {
        val game = game("e4", "e5", "Nf3", "Nc6")
        val looks = Look.encode(Counter.lookThrough(game, Side.WHITE))
        assertThat(game.choices(Side.WHITE, looks)!!.map { (ply, choice) -> ply to choice.moves[choice.chosen].uci }).containsExactly(0 to "e2e4", 2 to "g1f3").inOrder()
        assertThat(game("d4", "e5").choices(Side.WHITE, looks)).isNull()
        assertThat(game.choices(Side.WHITE, byteArrayOf(1, 2, 3))).isNull()
    }

    @Test
    fun `the numbers that are found are the likeliest ones`() {
        val lessons = play(somebody(1500, Cue.TRADES to 1.5), 6, seed = 4).flatten().map(::Lesson)
        val evidence = lessons.map { Evidence(it, Usual.weights(1500, it.phase), doubleArrayOf(1.0)) }
        val (found, doubt) = likeliest(evidence, Usual.spread)
        fun value(leanings: DoubleArray) = lessons.sumOf { lesson ->
            ln(chances(lesson.cues, Usual.weights(1500, lesson.phase).also { for (k in it.indices) it[k] += leanings[k] })[lesson.chosen])
        } - leanings.indices.sumOf { leanings[it] * leanings[it] / Usual.spread[it] } / 2
        val best = value(found)
        for (k in found.indices) for (step in listOf(-0.05, 0.05)) assertThat(value(found.copyOf().also { it[k] += step })).isLessThan(best)
        for (k in found.indices) assertThat(doubt[k]).isIn(Range.openClosed(0.0, Usual.spread[k] + 1e-9))
    }

    @Test
    fun `learning from nothing does not run off`() {
        val lessons = play(somebody(2200, Cue.LOSS_AT_A_GLANCE to -20.0, Cue.GRABS to 4.0), 20, seed = 9).flatten().map(::Lesson)
        val nothing = DoubleArray(Cue.entries.size)
        val (found, _) = likeliest(lessons.map { Evidence(it, nothing, doubleArrayOf(1.0)) }, DoubleArray(nothing.size) { 4.0 })
        for ((cue, weight) in Cue.entries.zip(found.toList())) assertWithMessage("$cue").that(weight).isWithin(20.0).of(0.0)
        fun likelihood(weights: DoubleArray) = lessons.map { ln(chances(it.cues, weights)[it.chosen]) }.average()
        assertThat(likelihood(found)).isGreaterThan(likelihood(nothing) + 0.5)
    }
}
