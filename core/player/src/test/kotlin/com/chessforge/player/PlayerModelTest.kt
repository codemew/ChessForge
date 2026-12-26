package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.analysis.Quality
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.opponent.Trait
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.exp
import kotlin.math.ln
import kotlin.random.Random
import kotlin.random.asJavaRandom
import org.junit.Test

/** Invents players whose strengths and weaknesses are known, and asks whether the model finds them. */
class PlayerModelTest {

    /** About what a real game offers. */
    private val occasions = mapOf(
        Measure.OVERALL to 25, Measure.OPENING to 9, Measure.TACTICS to 2, Measure.DEFENCE to 7, Measure.FORESIGHT to 15, Measure.ENDGAME to 5,
        Measure.EARLY_QUEEN to 1, Measure.KING_IN_CENTRE to 1, Measure.EDGE_PAWNS to 6, Measure.KING_SHIELD to 3, Measure.TRADES to 3,
        Measure.HASTY_CHECK to 10, Measure.LETS_WIN_SLIP to 1, Measure.SECOND_MISTAKE to 3, Measure.QUICK_MISTAKE to 5,
        Measure.SHARP_CHOICE to 1, Measure.EARLY_ATTACK to 4, Measure.RETREAT to 2, Measure.IN_OPEN to 2, Measure.IN_CLOSED to 1, Measure.KINGS_APART to 1,
        Measure.WITHOUT_QUEENS to 2, Measure.GETS_OPEN to 1, Measure.GETS_CLOSED to 1, Measure.GETS_KINGS_APART to 1, Measure.GETS_WITHOUT_QUEENS to 1,
    )

    /** @param odds how much more often than usual something happens to this player, possibly changing from game to game. */
    private fun games(rating: Int, count: Int, random: Random, odds: (Measure, Int) -> Double = { _, _ -> 1.0 }): List<GameCounts> = List(count) { game ->
        GameCounts("$game", occasions.mapValues { (measure, chances) ->
            val usual = Baseline.norm(measure).rate(rating.toDouble())
            // Real games are uneven: a bad day, a sharp opening.
            val logOdds = ln(usual / (1 - usual)) + ln(odds(measure, game)) + 0.3 * random.asJavaRandom().nextGaussian()
            Count(chances, List(chances) { random.nextDouble() < 1 / (1 + exp(-logOdds)) }.count { it })
        })
    }

    private fun moves(games: List<GameCounts>) =
        games.flatMap { game -> List(25) { JudgedMove(game.gameId, it * 2 + 1, Quality.GOOD, null, 0.01, 0) } }

    private fun model(games: List<GameCounts>, moves: List<JudgedMove> = moves(games)) = PlayerModel(games, moves)

    /** How often [holds] in 200 invented players. */
    private fun share(rating: Int, count: Int, odds: (Measure, Int) -> Double = { _, _ -> 1.0 }, holds: (PlayerModel) -> Boolean): Double =
        (1..200).count { holds(model(games(rating, count, Random(it), odds))) } / 200.0

    @Test
    fun `strength is found within the stated range`() {
        for (rating in listOf(900, 1300, 1700, 2100)) {
            val hits = share(rating, 20) { rating.toDouble() in it.overall.estimate!!.low..it.overall.estimate.high }
            assertWithMessage("at $rating").that(hits).isAtLeast(0.7)
        }
    }

    @Test
    fun `more games narrow the range`() {
        fun width(count: Int) = model(games(1500, count, Random(1))).overall.estimate!!.let { it.high - it.low }
        assertThat(width(40)).isLessThan(width(5) * 0.6)
    }

    @Test
    fun `a planted weakness is found and nothing else is blamed`() {
        for (weak in listOf(Measure.OPENING, Measure.DEFENCE, Measure.FORESIGHT)) {
            val odds = { measure: Measure, _: Int -> if (measure == weak) 2.5 else 1.0 }
            assertWithMessage("$weak").that(share(1500, 30, odds) { it.weakest?.measure == weak }).isAtLeast(0.8)
            assertWithMessage("another than $weak").that(share(1500, 30, odds) { it.weakest != null && it.weakest.measure != weak }).isAtMost(0.05)
        }
    }

    @Test
    fun `a planted strength is found`() {
        val found = share(1300, 40, { measure, _ -> if (measure == Measure.DEFENCE) 0.3 else 1.0 }) { it.strongest?.measure == Measure.DEFENCE }
        assertThat(found).isAtLeast(0.8)
    }

    @Test
    fun `planted habits are found`() {
        for ((habit, planted) in listOf(Measure.EARLY_QUEEN to 8.0, Measure.TRADES to 4.0, Measure.KING_SHIELD to 5.0, Measure.QUICK_MISTAKE to 4.0)) {
            val found = share(1500, 40, { measure, _ -> if (measure == habit) planted else 1.0 }) { model -> model.habits.any { it.measure == habit && it.isMore } }
            assertWithMessage("$habit").that(found).isAtLeast(0.8)
        }
    }

    @Test
    fun `the Twin takes over openings, habits and weak phases`() {
        fun play(vararg moves: String) = moves.fold(Game.new()) { game, san -> game.play(San.parse(game.position, san)!!) }
        val games = listOf(Side.WHITE to play("e4", "e5", "f4"), Side.WHITE to play("e4", "c5"), Side.BLACK to play("d4", "f5"))
        val odds = { measure: Measure, _: Int -> when (measure) { Measure.TRADES -> 6.0; Measure.ENDGAME -> 8.0; else -> 1.0 } }
        val twin = model(games(1500, 40, Random(3), odds)).twin(games)!!
        assertThat(twin.persona[Trait.TRADE]).isGreaterThan(0.6)
        assertThat(twin.persona[Trait.EDGE_PAWN]).isWithin(0.6).of(0.0)
        assertThat(twin.remember(Position.START, Random(1))).isEqualTo(Move.parseUci("e2e4"))
        assertThat(twin.remember(play("d4").position, Random(1))).isEqualTo(Move.parseUci("f7f5"))
        assertThat(twin.remember(play("e4").position, Random(1))).isNull()
        val endgame = Fen.parse("4k3/4p3/8/8/8/8/4P3/4K3 w - - 0 1")
        assertThat(twin.levelIn(endgame, ComputerLevel.LEVEL_5)).isLessThan(ComputerLevel.LEVEL_5)
        assertThat(model(games(1500, 1, Random(1))).twin(games)).isNull()
    }

    @Test
    fun `character shows in what somebody does more than others`() {
        fun characters(measure: Measure, odds: Double) = share(1500, 40, { each, _ -> if (each == measure) odds else 1.0 }) { model ->
            model.character?.first == when (measure) {
                Measure.TRADES -> if (odds > 1) Character.TRADER else Character.KEEPER
                Measure.EARLY_ATTACK -> Character.SPRINTER
                else -> Character.GUARDIAN
            }
        }
        assertThat(characters(Measure.TRADES, 3.5)).isAtLeast(0.8)
        assertThat(characters(Measure.TRADES, 0.2)).isAtLeast(0.7)
        assertThat(characters(Measure.EARLY_ATTACK, 5.0)).isAtLeast(0.8)
        assertThat(characters(Measure.RETREAT, 5.0)).isAtLeast(0.7)
    }

    @Test
    fun `thin ice is found, and so is a kind of position that comes up more than usual`() {
        assertThat(share(1500, 40, { measure, _ -> if (measure == Measure.IN_OPEN) 4.0 else 1.0 }) { it.thinIce?.measure == Measure.IN_OPEN }).isAtLeast(0.7)
        assertThat(share(1500, 40, { measure, _ -> if (measure == Measure.GETS_CLOSED) 15.0 else 1.0 }) { model -> model.tastes.any { it.measure == Measure.GETS_CLOSED && it.isMore } }).isAtLeast(0.8)
    }

    @Test
    fun `a bad habit that is gone is called corrected, and a taste is not`() {
        fun corrected(measure: Measure) = share(1500, 40, { each, game -> if (each == measure && game < 30) 5.0 else if (each == measure) 0.3 else 1.0 }) { measure in it.corrected }
        assertThat(corrected(Measure.HASTY_CHECK)).isAtLeast(0.6)
        assertThat(corrected(Measure.TRADES)).isEqualTo(0.0)
        // Somebody who still does it has corrected nothing.
        assertThat(share(1500, 40, { each, _ -> if (each == Measure.HASTY_CHECK) 5.0 else 1.0 }) { Measure.HASTY_CHECK in it.corrected }).isAtMost(0.02)
    }

    @Test
    fun `an ordinary player is rarely told anything special`() {
        for (rating in listOf(900, 1500, 2100)) {
            assertWithMessage("kind of position at $rating").that(share(rating, 40) { it.homeGround != null || it.thinIce != null }).isAtMost(0.1)
            assertWithMessage("taste at $rating").that(share(rating, 40) { it.tastes.isNotEmpty() }).isAtMost(0.1)
            assertWithMessage("correction at $rating").that(share(rating, 40) { it.corrected.isNotEmpty() }).isAtMost(0.02)
            assertWithMessage("habit at $rating").that(share(rating, 40) { it.habits.isNotEmpty() }).isAtMost(0.1)
            assertWithMessage("skill at $rating").that(share(rating, 40) { it.weakest != null || it.strongest != null }).isAtMost(0.1)
            assertWithMessage("trend at $rating").that(share(rating, 40) { model -> model.skills.any { it.trend != null } }).isAtMost(0.15)
        }
    }

    @Test
    fun `improvement shows once it is clear`() {
        val improving = { measure: Measure, game: Int -> if (measure == Measure.OPENING && game >= 30) 0.25 else 1.0 }
        assertThat(share(1300, 40, improving) { model -> model.skills.first { it.measure == Measure.OPENING }.trend == Trend.BETTER }).isAtLeast(0.7)
    }

    @Test
    fun `too few moves say nothing`() {
        val one = model(games(1500, 1, Random(1)))
        assertThat(one.isMeaningful).isFalse()
        assertThat(one.decisionsNeeded).isEqualTo(5)
        assertThat(one.overall.estimate).isNull()
        assertThat(one.skills.mapNotNull { it.estimate }).isEmpty()
        assertThat(one.level).isNull()
        assertThat(one.habits).isEmpty()
        assertThat(model(emptyList()).focus).isNull()
    }

    @Test
    fun `only the latest games count`() {
        val early = games(700, 40, Random(1)).map { it.copy(gameId = "early ${it.gameId}") }
        val late = games(2000, PlayerModel.WINDOW, Random(2))
        assertThat(model(early + late).overall).isEqualTo(model(late).overall)
        assertThat(model(early + late).decisions).isEqualTo(model(late).decisions)
    }

    // --- Mistakes ---

    private fun mistake(game: Int, ply: Int, cause: Cause, cost: Double = 0.3, help: Int = 0) =
        JudgedMove("$game", ply, Quality.BLUNDER, cause, cost, help)

    @Test
    fun `mistakes that keep coming back are ordered by what they cost`() {
        val games = games(1500, 12, Random(1))
        val mistakes = (0..4).map { mistake(it, 60, Cause.LEFT_LOOSE, cost = 0.15) } +
            (0..3).map { mistake(it, 62, Cause.OVERLOOKED_THREAT, cost = 0.5) } +
            // Often, but in two games only; and once after a hint.
            List(6) { mistake(it % 2, 64 + 2 * it, Cause.MISSED_TACTIC) } + mistake(5, 66, Cause.OVERLOOKED_THREAT, help = 2)
        val model = model(games, moves(games) + mistakes)
        assertThat(model.weaknesses.map { it.cause }).containsExactly(Cause.OVERLOOKED_THREAT, Cause.LEFT_LOOSE).inOrder()
        assertThat(model.weaknesses.first().times).isEqualTo(4)
        assertThat(model.focus).isEqualTo(Cause.OVERLOOKED_THREAT)
        assertThat(model.helpedMoves).isEqualTo(1)
    }

    @Test
    fun `the focus moves on once a mistake is under control`() {
        val games = games(1500, 40, Random(1))
        val mistakes = (0..29).flatMap { game -> List(3) { mistake(game, 60 + it * 2, Cause.OVERLOOKED_THREAT, cost = 0.4) } } +
            (0..39).map { mistake(it, 80, Cause.LEFT_LOOSE) }
        val model = model(games, moves(games) + mistakes)
        assertThat(model.weaknesses.first().cause).isEqualTo(Cause.OVERLOOKED_THREAT)
        assertThat(model.weaknesses.first().trend).isEqualTo(Trend.BETTER)
        assertThat(model.focus).isEqualTo(Cause.LEFT_LOOSE)
    }
}
