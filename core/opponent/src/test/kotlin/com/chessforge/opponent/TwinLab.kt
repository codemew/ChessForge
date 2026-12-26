package com.chessforge.opponent

import com.chessforge.analysis.Phase
import com.chessforge.analysis.WinChance
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.UciEngine
import com.chessforge.game.ComputerDecision
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.StockfishOpponent
import java.io.File
import java.util.Base64
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking

/** One side of a real game: `kind|player|rating|side|SAN`. */
internal class Sample(val kind: String, val player: Int, val rating: Int, val side: Side, val game: Game)

internal fun readSamples(file: File): List<Sample> = file.readLines().map { row ->
    val (kind, player, rating, side, text) = row.split('|')
    val game = text.split(' ').fold(Game.new()) { game, san -> if (game.isOver) game else San.parse(game.position, san.trimEnd('?', '!'))?.let(game::play) ?: game }
    Sample(kind, player.toInt(), rating.toInt(), if (side == "w") Side.WHITE else Side.BLACK, game)
}

/**
 * Teaches Twins from the games of real people and measures how well they do. Where the games come from, and what came out,
 * is in `docs/PLAYER_MODEL.md`.
 *
 * Steps: `look` has the engine look through all games, `learn` makes `usual.tsv` from the rated ones, `check` shows how
 * the Twins get better with every game, and `strength` whether they err as much as their players.
 */
fun main(args: Array<String>) = runBlocking {
    val (step, games, looks) = args
    val samples = readSamples(File(games))
    val file = File(looks)
    when (step) {
        "look" -> look(samples, file)
        "learn" -> learn(study(samples, file), File(args[3]))
        "check" -> check(study(samples, file))
        "strength" -> strength(study(samples, file))
    }
}

/** A game in numbers. */
internal class Studied(val sample: Sample, val decisions: List<Pair<Choice, Lesson>>)

private fun study(samples: List<Sample>, looks: File): List<Studied> {
    val rows = looks.readLines()
    val begun = System.currentTimeMillis()
    return samples.indices.toList().parallelStream().map { number ->
        val sample = samples[number]
        Studied(sample, sample.game.choices(sample.side, Base64.getDecoder().decode(rows[number]))!!.map { (_, choice) -> choice to Lesson(choice) })
    }.toList().also { println("${it.size} games, ${it.sumOf { game -> game.decisions.size }} decisions read in ${(System.currentTimeMillis() - begun) / 1000} s") }
}

/** Works out what the usual player goes by from the rated games, and how much people differ from the blitz players. Writes `usual.tsv`. */
private fun learn(games: List<Studied>, out: File) {
    val size = Cue.entries.size
    val rated = games.filter { it.sample.kind == "rated" }
    val none = DoubleArray(size)
    val evidence = rated.flatMap { game ->
        val strength = (game.sample.rating - 1500) / 400.0
        game.decisions.map { (_, lesson) -> Evidence(lesson, none, doubleArrayOf(1.0, strength, if (lesson.phase == Phase.OPENING) 1.0 else 0.0, if (lesson.phase == Phase.ENDGAME) 1.0 else 0.0)) }
    }
    val (usual, doubt) = likeliest(evidence, DoubleArray(size * 4) { if (it < size) 4.0 else 1.0 })
    println("usual learned from ${rated.size} games and ${evidence.size} decisions")
    fun weights(rating: Int, phase: Phase) = DoubleArray(size) { usual[it] + (rating - 1500) / 400.0 * usual[size + it] + if (phase == Phase.OPENING) usual[2 * size + it] else if (phase == Phase.ENDGAME) usual[3 * size + it] else 0.0 }
    // How far people stray: guess, see how far they seem to, and guess again.
    val people = games.filter { it.sample.kind == "blitz" }.groupBy { it.sample.player }.values.map { own ->
        val rating = own.map { it.sample.rating }.average().toInt()
        own.flatMap { game -> game.decisions.map { (_, lesson) -> Evidence(lesson, weights(rating, lesson.phase), doubleArrayOf(1.0)) } }
    }
    var spread = DoubleArray(size) { 0.1 }
    repeat(12) {
        val found = people.map { likeliest(it, spread) }
        spread = DoubleArray(size) { k -> found.sumOf { (leanings, doubt) -> leanings[k] * leanings[k] + doubt[k] }.div(people.size).coerceAtLeast(1e-3) }
    }
    out.writeText(
        "# How people usually choose, see Usual.kt. Made by TwinLab from ${rated.size} rated games; the last column from ${people.size} people with ${people.sumOf { it.size }} moves.\n" +
            "# cue\tat 1500\tper 400 points\tin the opening\tin the endgame\tdifference between people\n" +
            Cue.entries.joinToString("\n") { cue -> val k = cue.ordinal; listOf<Any>(cue.name, usual[k], usual[size + k], usual[2 * size + k], usual[3 * size + k], sqrt(spread[k])).joinToString("\t") { if (it is Double) "%.3f".format(Locale.ROOT, it) else "$it" } } + "\n",
    )
    for (cue in Cue.entries) println("%-26s give or take %.2f".format(cue.name, sqrt(doubt[cue.ordinal])))
}

private class Score(val likelihood: Double, val first: Double, val same: Double, val loss: Double)

/** How good the chances are for what was then played. By [draw] of them, a move is chosen. */
private fun score(games: List<Studied>, draw: (DoubleArray) -> DoubleArray = { it }, chances: (Choice, Lesson) -> DoubleArray): Score {
    val all = games.flatMap { it.decisions }.map { (choice, lesson) -> chances(choice, lesson) to lesson }
    return Score(
        all.map { (chances, lesson) -> ln(chances[lesson.chosen].coerceAtLeast(1e-9)) }.average(),
        all.count { (chances, lesson) -> chances[lesson.chosen] >= chances.max() }.toDouble() / all.size,
        all.map { (chances, lesson) -> draw(chances)[lesson.chosen] }.average(),
        all.map { (chances, lesson) -> draw(chances).let { drawn -> drawn.indices.sumOf { drawn[it] * lesson.cues[it][Cue.LOSS_DEEPER.ordinal] } } }.average(),
    )
}

/** Lets a Twin learn from the games before the last six of every player, and compares it with these six. */
private fun check(games: List<Studied>) {
    for (kind in listOf("rapid", "blitz")) {
        val people = games.filter { it.sample.kind == kind }.groupBy { it.sample.player }.values.toList()
        for (size in listOf(1, 2, 3, 5, 7, 10, 15, 20, 30, 39)) {
            val rows = people.filter { it.size >= size + 6 }.parallelStream().map { own ->
                val test = own.takeLast(6)
                val twin = Twin.learnFrom(own.dropLast(6).takeLast(size).map { it.decisions })
                val usual = Phase.entries.associateWith { Usual.weights(twin.rating, it) }
                val plain = score(test) { _, lesson -> chances(lesson.cues, usual.getValue(lesson.phase)) }
                val real = test.flatMap { it.decisions }.map { (_, lesson) -> lesson.cues[lesson.chosen][Cue.LOSS_DEEPER.ordinal] }.average()
                listOf(twin.moves.toDouble(), abs(twin.rating - own.last().sample.rating).toDouble()) +
                    listOf(plain, score(test, twin::draw, twin::chances)).flatMap { listOf(it.likelihood, it.first, it.same, it.loss) } + listOf(real, twin.agreement, twin.encode().size / 1000.0)
            }.toList()
            if (rows.isEmpty()) continue
            fun mean(column: Int) = rows.map { it[column] }.average()
            println(
                "%s %2d games (%4.0f moves), %2d players, rating off by %3.0f | usual: ll %.3f first %.3f same %.3f loss %.4f | twin: ll %.3f first %.3f same %.3f loss %.4f | own loss %.4f, said %.3f, better than usual for %.0f%%, %.0f KB".format(
                    kind, size, mean(0), rows.size, mean(1), mean(2), mean(3), mean(4), mean(5), mean(6), mean(7), mean(8), mean(9), mean(10), mean(11), 100.0 * rows.count { it[6] > it[2] } / rows.size, mean(12),
                ),
            )
        }
    }
}

/** Has the engine look at every decision, which takes most of the time. */
private suspend fun look(samples: List<Sample>, out: File) = coroutineScope {
    val next = AtomicInteger()
    val found = arrayOfNulls<String>(samples.size)
    val begun = System.currentTimeMillis()
    List(4) {
        async(Dispatchers.IO) {
            val engine = UciEngine(ProcessLauncher(System.getProperty("chessforge.stockfish")!!))
            while (true) {
                val index = next.getAndIncrement()
                val sample = samples.getOrNull(index) ?: break
                found[index] = Base64.getEncoder().encodeToString(Look.encode(engine.lookThrough(sample.game, sample.side)))
                if (index % 100 == 0) println("$index games, ${(System.currentTimeMillis() - begun) / 1000} s")
            }
            engine.release()
        }
    }.awaitAll()
    out.writeText(found.joinToString("\n"))
    println("done")
}

/** Whether a Twin errs as much as its player when the engine looks properly, and whether it knows its player from others. */
private suspend fun strength(games: List<Studied>) = coroutineScope {
    val people = games.filter { it.sample.kind == "rapid" }.groupBy { it.sample.player }.values.toList()
    val twins = people.parallelStream().map { own -> Twin.learnFrom(own.dropLast(6).map { it.decisions }) }.toList()
    // Which Twin finds the last six games of a player the likeliest: their own, or that of one of the ten others nearest in strength?
    val places = people.indices.toList().parallelStream().map { index ->
        val near = twins.indices.filter { it != index }.sortedBy { abs(twins[it].rating - twins[index].rating) }.take(10)
        val test = people[index].takeLast(6)
        val own = score(test, chances = twins[index]::chances).likelihood
        near.count { score(test, chances = twins[it]::chances).likelihood > own }
    }.toList()
    println("own Twin fits best for ${places.count { it == 0 }} of ${places.size} players among 11, on average ${"%.1f".format(places.average())} of 10 others fit better")

    class Row(val rating: Int, val own: Double, val twin: Double, val level: Double, val sameTwin: Boolean, val sameLevel: Boolean)
    val tasks = people.indices.flatMap { index -> people[index].takeLast(6).flatMap { game -> game.decisions.map { Triple(index, game, it) } } }.shuffled(Random(1))
    val next = AtomicInteger()
    val until = System.currentTimeMillis() + 110_000
    val rows = List(4) { worker ->
        async(Dispatchers.IO) {
            val engine = UciEngine(ProcessLauncher(System.getProperty("chessforge.stockfish")!!))
            val random = Random(worker)
            val found = mutableListOf<Row>()
            while (System.currentTimeMillis() < until) {
                val (index, game, decision) = tasks.getOrNull(next.getAndIncrement()) ?: break
                val (choice, lesson) = decision
                val rating = game.sample.rating
                val level = when {
                    rating < 1000 -> ComputerLevel.LEVEL_3
                    rating < 1300 -> ComputerLevel.LEVEL_4
                    rating < 1525 -> ComputerLevel.LEVEL_5
                    rating < 1775 -> ComputerLevel.LEVEL_6
                    rating < 2050 -> ComputerLevel.LEVEL_7
                    else -> ComputerLevel.LEVEL_8
                }
                suspend fun chance(position: Position): Double =
                    if (position.legalMoves.isEmpty()) (if (position.isCheck) 0.0 else 0.5)
                    else WinChance.of(engine.search(SearchRequest(position, emptyList(), SearchLimits(depth = 12))).lines.first().score)
                val before = chance(choice.position)
                suspend fun loss(move: Move) = (before - (1 - chance(choice.position.play(move)))).coerceAtLeast(0.0)
                val chances = twins[index].draw(twins[index].chances(choice, lesson))
                var rest = random.nextDouble()
                val twin = choice.moves[chances.indices.firstOrNull { rest -= chances[it]; rest <= 0 } ?: 0]
                val own = choice.moves[choice.chosen]
                val mode = GameMode.VersusComputer(choice.position.sideToMove.opposite, level, takebacksAllowed = false)
                val other = (StockfishOpponent(engine, random).decide(Game.new(choice.position), mode) as ComputerDecision.Play).move
                found += Row(rating, loss(own), loss(twin), loss(other), twin == own, other == own)
            }
            engine.release()
            found
        }
    }.awaitAll().flatten()
    for ((name, part) in listOf("all" to rows, "below 1300" to rows.filter { it.rating < 1300 }, "1300 to 1700" to rows.filter { it.rating in 1300..<1700 }, "above" to rows.filter { it.rating >= 1700 })) {
        fun share(limit: Double, of: (Row) -> Double) = 100.0 * part.count { of(it) >= limit } / part.size
        println("%-13s %4d decisions | loss own %.4f twin %.4f level %.4f | mistakes own %.1f%% twin %.1f%% level %.1f%% | blunders own %.1f%% twin %.1f%% level %.1f%% | same move twin %.1f%% level %.1f%%".format(
            name, part.size, part.map { it.own }.average(), part.map { it.twin }.average(), part.map { it.level }.average(),
            share(0.10) { it.own }, share(0.10) { it.twin }, share(0.10) { it.level }, share(0.15) { it.own }, share(0.15) { it.twin }, share(0.15) { it.level },
            100.0 * part.count { it.sameTwin } / part.size, 100.0 * part.count { it.sameLevel } / part.size,
        ))
    }
}
