package com.chessforge.game

import com.chessforge.chess.Side
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.Score
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.UciEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/**
 * Plays neighbouring [ComputerLevel]s against each other to check that each one is stronger than the last.
 *
 * Run with `./gradlew :core:game:levelLadder` after changing any level, or name the pairs of interest:
 * `--args="60 3-4 4-5"`. It is a measurement rather than a test because its results are statistical.
 */
fun main(args: Array<String>) = runBlocking {
    val budget = (args.getOrNull(0)?.toInt() ?: 60).seconds
    val executable = checkNotNull(System.getProperty("chessforge.stockfish"))
    // Level 10 is the unrestricted engine, limited only by time; matching it would measure this machine.
    val pairs = args.drop(1)
        .map { pair -> pair.split('-').map { ComputerLevel.entries[it.toInt() - 1] }.let { (a, b) -> a to b } }
        .ifEmpty { ComputerLevel.entries.dropLast(1).zipWithNext() }
    val points = pairs.map { DoubleArray(1) }
    val games = pairs.map { AtomicInteger() }
    val next = AtomicInteger()
    val deadline = TimeSource.Monotonic.markNow() + budget

    coroutineScope {
        repeat((Runtime.getRuntime().availableProcessors() - 1).coerceAtLeast(1)) {
            launch(Dispatchers.Default) {
                val engine = UciEngine(ProcessLauncher(executable))
                while (deadline.hasNotPassedNow()) {
                    val number = next.getAndIncrement()
                    val pair = number % pairs.size
                    val (weaker, stronger) = pairs[pair]
                    val strongerSide = if (number / pairs.size % 2 == 0) Side.WHITE else Side.BLACK
                    val winner = playGame(engine, Random(number / pairs.size / 2)) { if (it == strongerSide) stronger else weaker }
                    synchronized(points) {
                        points[pair][0] += when (winner) { null -> 0.5; strongerSide -> 1.0; else -> 0.0 }
                    }
                    games[pair].incrementAndGet()
                }
                engine.release()
            }
        }
    }
    pairs.forEachIndexed { index, (weaker, stronger) ->
        val count = games[index].get()
        println("level %2d scored %5.1f / %d (%.0f%%) against level %d".format(
            stronger.number, points[index][0], count, 100 * points[index][0] / count, weaker.number))
    }
}

private suspend fun playGame(engine: UciEngine, random: Random, levelOf: (Side) -> ComputerLevel): Side? {
    val opponent = StockfishOpponent(engine, random)
    var game = Game.new()
    while (!game.isOver && game.plies.size < 200) {
        // Shared, slightly random openings keep the deterministic levels from repeating one game.
        val level = if (game.plies.size < 6) ComputerLevel.LEVEL_4 else levelOf(game.sideToMove)
        game = when (val decision = opponent.decide(game, GameMode.VersusComputer(Side.WHITE, level, takebacksAllowed = false))) {
            is ComputerDecision.Play -> game.play(decision.move)
            ComputerDecision.ClaimDraw -> game.claimDraw()
            ComputerDecision.Resign -> game.resign(game.sideToMove)
        }
    }
    if (game.isOver) return game.result?.winner
    // Unfinished games are decided by the full-strength engine when one side is clearly winning.
    val score = engine.search(SearchRequest(game.start, game.moves, SearchLimits(depth = 12))).lines.first().score
    return when {
        score > Score.Centipawns(250) -> game.sideToMove
        score < Score.Centipawns(-250) -> game.sideToMove.opposite
        else -> null
    }
}
