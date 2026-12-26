package com.chessforge.player

import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.Ground
import com.chessforge.analysis.Quality
import com.chessforge.analysis.findLapse
import com.chessforge.chess.Move
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.engine.EngineLine
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.Score
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.UciEngine
import com.chessforge.game.Game
import java.io.File
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.stream.Collectors
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/** A rated game: `whiteRating blackRating result|SAN moves|seconds for each move`. */
internal class RatedGame(val white: Int, val black: Int, val game: Game) {
    companion object {
        fun parse(row: String): RatedGame {
            val (head, moves, seconds) = row.split('|')
            val (white, black) = head.split(' ')
            val game = moves.split(' ').zip(seconds.split(' ')).fold(Game.new()) { game, (san, spent) ->
                game.play(checkNotNull(San.parse(game.position, san)) { "$san in ${game.position}" }, spent.toLong() * 1_000)
            }
            return RatedGame(white.toInt(), black.toInt(), game)
        }
    }
}

private fun encode(line: EngineLine): String = when (val score = line.score) {
    is Score.Centipawns -> "c${score.value}"
    is Score.Mate -> "m${score.moves}"
} + " " + line.moves.take(18).joinToString(" ") { it.uci }

private fun decode(text: String): EngineLine {
    val words = text.split(' ')
    val value = words[0].drop(1).toInt()
    return EngineLine(if (words[0][0] == 'm') Score.Mate(value) else Score.Centipawns(value), 0, words.drop(1).map(Move::parseUci))
}

internal class ReviewedGame(val rated: RatedGame, val review: GameReview) {
    companion object {
        fun parse(row: String): ReviewedGame {
            val (game, lines) = row.split('\t')
            val rated = RatedGame.parse(game)
            val evaluations = lines.split(';').mapIndexed { ply, text ->
                Evaluated.of(rated.game.positionAt(ply), text.split(',').filter { it.isNotEmpty() }.map(::decode))
            }
            return ReviewedGame(rated, GameReview(rated.game, evaluations))
        }
    }
}

/** Fewer than the app uses for a review, so that hundreds of games can be measured. */
private val NODES = System.getProperty("nodes")?.toLong() ?: 60_000

/** Evaluates every position once and keeps the result, so that measures can be changed without the engine. */
private fun review(games: File, reviews: File) = runBlocking {
    val done = if (reviews.exists()) reviews.readLines().mapTo(mutableSetOf()) { it.substringBefore('\t') } else emptySet()
    val waiting = ConcurrentLinkedQueue(games.readLines().filter { it !in done })
    repeat(Runtime.getRuntime().availableProcessors()) {
        launch(Dispatchers.IO) {
            val engine = UciEngine(ProcessLauncher(System.getProperty("chessforge.stockfish")!!))
            while (true) {
                val row = waiting.poll() ?: break
                val game = RatedGame.parse(row).game
                val lines = (0..game.plies.size).map { ply ->
                    if (game.positionAt(ply).terminalState != null) return@map ""
                    engine.search(SearchRequest(game.start, game.moves.take(ply), SearchLimits(nodes = NODES), lines = 2))
                        .lines.sortedByDescending { it.score }.joinToString(",", transform = ::encode)
                }
                synchronized(reviews) { reviews.appendText("$row\t${lines.joinToString(";")}\n") }
            }
            engine.release()
        }
    }
}

/** What one player did in one game. */
internal class Sample(val rating: Int, val counts: Map<Measure, Count>)

internal fun decisions(review: GameReview, side: Side): List<Decision> = review.moves
    .filter { it.position.sideToMove == side }
    .map { Decision(it, review.game.plies[it.ply - 1].thinkTimeMillis) }

internal fun samples(reviews: File, rows: (Int) -> Boolean = { true }): List<Sample> = reviews.readLines().filterIndexed { at, _ -> rows(at) }.parallelStream().flatMap { row ->
    val reviewed = ReviewedGame.parse(row)
    Side.entries.map { side ->
        val counts = readGame(decisions(reviewed.review, side)).groupBy { it.measure }
            .mapValues { (_, all) -> Count(all.size, all.count { it.happened }) }
        Sample(if (side == Side.WHITE) reviewed.rated.white else reviewed.rated.black, counts)
    }.stream()
}.collect(Collectors.toList())

/** Logistic regression of one measure on the rating, by Newton's method. */
internal fun fit(samples: List<Pair<Int, Count>>): Norm {
    val all = samples.fold(Count.NONE) { sum, (_, count) -> sum + count }
    var a = ln((all.hits + 0.5) / (all.occasions - all.hits + 0.5))
    var b = 0.0
    repeat(30) {
        var ga = 0.0; var gb = 0.0; var haa = 0.0; var hab = 0.0; var hbb = 0.0
        for ((rating, count) in samples) {
            val x = (rating - 1500) / 400.0
            val p = Norm(a, b, 1.0).rate(rating.toDouble())
            val g = count.hits - count.occasions * p
            val w = count.occasions * p * (1 - p)
            ga += g; gb += g * x; haa += w; hab += w * x; hbb += w * x * x
        }
        val determinant = haa * hbb - hab * hab
        a += (hbb * ga - hab * gb) / determinant
        b += (haa * gb - hab * ga) / determinant
    }
    val norm = Norm(a, b, 1.0)
    val chiSquare = samples.sumOf { (rating, count) ->
        val p = norm.rate(rating.toDouble())
        (count.hits - count.occasions * p).pow(2) / (count.occasions * p * (1 - p))
    }
    return norm.copy(clumping = (chiSquare / (samples.size - 2)).coerceAtLeast(1.0))
}

/** Prints how often each measure happens by strength, and the curve that describes it. */
private fun report(reviews: File) {
    val samples = samples(reviews)
    val bands = samples.groupBy { it.rating / 200 * 200 }.toSortedMap()
    println("players    " + bands.entries.joinToString("") { "%8d".format(it.value.size) })
    println("rating from" + bands.keys.joinToString("") { "%8d".format(it) })
    for (measure in Measure.entries) {
        val norm = fit(samples.mapNotNull { sample -> sample.counts[measure]?.let { sample.rating to it } })
        val seen = bands.mapValues { (_, all) -> all.mapNotNull { it.counts[measure] }.fold(Count(0, 0), Count::plus) }
        println()
        println("%-16s".format(measure) + "Norm(%.2f, %.2f, %.2f)".format(norm.middle, norm.slope, norm.clumping))
        println("  occasions" + seen.values.joinToString("") { "%8d".format(it.occasions) })
        println("  happened " + seen.values.joinToString("") { "%7.1f%%".format(100.0 * it.hits / it.occasions.coerceAtLeast(1)) })
        println("  curve    " + bands.keys.joinToString("") { "%7.1f%%".format(100 * norm.rate(it + 100.0)) })
    }
}

/**
 * Asks whether the player model holds up on games it has not seen. The curves are fitted to every other game, then
 * to the rest. The remaining players of similar strength are put together, [GAMES] at a time, as if they were one: such a player is
 * average by construction, so the estimate should find their rating and nothing about them should stand out.
 */
private fun check(reviews: File) {
    val total = mutableMapOf<String, Count>()
    fun note(what: String, happened: Boolean) { total[what] = (total[what] ?: Count.NONE) + Count(1, if (happened) 1 else 0) }
    val misses = mutableListOf<Double>()
    val halves = List(2) { half -> samples(reviews) { it % 2 == half } }
    val curves = halves.map { half ->
        Measure.entries.associateWith { measure -> fit(half.mapNotNull { sample -> sample.counts[measure]?.let { sample.rating to it } }) }
    }
    repeat(400) { round ->
        val norms = curves[round % 2]
        val rating = 800 + Random(round).nextInt(1300)
        val games = halves[1 - round % 2].shuffled(Random(round)).filter { abs(it.rating - rating) <= 100 }.take(GAMES)
        if (games.size < GAMES) return@repeat
        val real = games.map { it.rating }.average()
        val model = PlayerModel(
            games.mapIndexed { at, sample -> GameCounts("$at", sample.counts) },
            games.flatMapIndexed { at, sample -> List(sample.counts[Measure.OVERALL]?.occasions ?: 0) { JudgedMove("$at", it, Quality.GOOD, null, 0.0, 0) } },
            norms::getValue,
        )
        val estimate = model.overall.estimate ?: return@repeat
        misses += abs(estimate.rating - real)
        note("true rating within the range", real in estimate.low..estimate.high)
        for (skill in model.skills) skill.estimate?.let { note("the same, by ${skill.measure}", real in it.low..it.high) }
        note("false strength or weakness", model.strongest != null || model.weakest != null)
        note("false habit", model.habits.isNotEmpty())
        note("false home ground or thin ice", model.homeGround != null || model.thinIce != null)
        note("false taste", model.tastes.isNotEmpty())
        note("false correction", model.corrected.isNotEmpty())
        note("false trend in a skill", model.skills.any { it.trend != null })
    }
    println("typical miss of the overall rating: %.0f points".format(misses.average()))
    for ((what, count) in total) println("%-40s %3.0f%% of %d".format(what, 100 * count.share, count.occasions))
}

private const val GAMES = 20

/** Whether the reasons given for quiet mistakes fit them better than other quiet moves, which would be told off for nothing. */
private fun lapses(reviews: File) {
    val moves = reviews.readLines().parallelStream().flatMap { row ->
        ReviewedGame.parse(row).review.moves.filter {
            !it.isForced && it.played.haul.points == 0 && it.better.haul.points == 0 && it.move != it.better.moves.first() && it.betterScore is Score.Centipawns && it.playedScore is Score.Centipawns
        }.map { (it.quality >= Quality.INACCURACY) to findLapse(it)?.ground }.stream()
    }.collect(Collectors.toList())
    val (mistakes, others) = moves.partition { it.first }
    fun share(all: List<Pair<Boolean, Ground?>>, isMeant: (Ground?) -> Boolean) = 100.0 * all.count { isMeant(it.second) } / all.size
    println("%d quiet mistakes, %.0f%% with a reason; %d other quiet moves, %.0f%%".format(mistakes.size, share(mistakes) { it != null }, others.size, share(others) { it != null }))
    for (ground in Ground.entries) {
        val (wrong, right) = share(mistakes) { it == ground } to share(others) { it == ground }
        println("%-18s %5.1f%% of mistakes %5.1f%% of others, %4.1f times as often".format(ground, wrong, right, wrong / right))
    }
}

fun main(args: Array<String>) {
    val (step, games, reviews) = args
    when (step) {
        "review" -> review(File(games), File(reviews))
        "report" -> report(File(reviews))
        "check" -> check(File(reviews))
        "lapses" -> lapses(File(reviews))
    }
}
