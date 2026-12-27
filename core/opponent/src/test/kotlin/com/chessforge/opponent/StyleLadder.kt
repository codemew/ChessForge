package com.chessforge.opponent

import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.Score
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.UciEngine
import com.chessforge.game.ComputerDecision
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.StockfishOpponent
import com.chessforge.game.Style
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Repertoire
import com.chessforge.knowledge.Traps
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.sqrt
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Plays every style against the universal one at the same level, to see whether styles differ and strength does not.
 *
 * Run with `./gradlew :core:opponent:styleLadder -Pseconds=60 -Plevels=3,6 -Pstyles=attacker,endgame`. It is a measurement
 * rather than a test because its results are statistical.
 */
fun main(args: Array<String>) = runBlocking {
    val budget = (args.getOrNull(0)?.toIntOrNull() ?: 60).seconds
    val levels = args.getOrNull(1).orEmpty().ifEmpty { "3,6" }.split(',').map { ComputerLevel.entries[it.toInt() - 1] }
    val styles = args.getOrNull(2).orEmpty().ifEmpty { null }?.split(',')?.map { Style.valueOf(it.uppercase()) } ?: Style.all
    val pairs = levels.flatMap { level -> styles.map { level to it } }
    val tallies = pairs.map { Tally() }
    val next = AtomicInteger()
    val library = Library(Repertoire.load(), Openings.load(), Traps.load())
    val deadline = TimeSource.Monotonic.markNow() + budget
    coroutineScope {
        repeat(Runtime.getRuntime().availableProcessors()) {
            launch(Dispatchers.Default) {
                val engine = UciEngine(ProcessLauncher(checkNotNull(System.getProperty("chessforge.stockfish"))))
                while (deadline.hasNotPassedNow()) {
                    val number = next.getAndIncrement()
                    val (level, style) = pairs[number % pairs.size]
                    val round = number / pairs.size
                    val side = if (round % 2 == 0) Side.WHITE else Side.BLACK
                    val played = playGame(engine, library, Random(number), level) { if (it == side) style else Style.UNIVERSAL }
                    tallies[number % pairs.size].add(played, side)
                }
                engine.release()
            }
        }
    }
    println(Tally.HEAD)
    pairs.forEachIndexed { index, (level, style) -> println("%-18s".format("$level".removePrefix("LEVEL_") + " " + style.key) + tallies[index]) }
}

private class Finished(val game: Game, val winner: Side?)

private suspend fun playGame(engine: UciEngine, library: Library, random: Random, level: ComputerLevel, styleOf: (Side) -> Style): Finished {
    val opponent = StockfishOpponent(engine, random, StyledCharacter(engine, { library }, { null }, random))
    var game = Game.new()
    while (!game.isOver && game.plies.size < 160) {
        val mode = GameMode.VersusComputer(game.sideToMove.opposite, level, takebacksAllowed = false, style = styleOf(game.sideToMove))
        game = when (val decision = opponent.decide(game, mode)) {
            is ComputerDecision.Play -> game.play(decision.move)
            ComputerDecision.ClaimDraw -> game.claimDraw()
            ComputerDecision.Resign -> game.resign(game.sideToMove)
        }
    }
    if (game.isOver) return Finished(game, game.result?.winner)
    // Unfinished games are decided by the full-strength engine when one side is clearly winning.
    val score = engine.search(SearchRequest(game.start, game.moves, SearchLimits(depth = 10))).lines.first().score
    val winner = if (score > Score.Centipawns(250)) game.sideToMove else if (score < Score.Centipawns(-250)) game.sideToMove.opposite else null
    return Finished(game, winner)
}

/** What one style did in its games. */
private class Tally {
    private var games = 0
    private var points = 0.0
    private var moves = 0
    private var early = 0
    private val traits = mutableMapOf<Trait, Double>()
    private var plies = 0
    private var queensOff = 0
    private var pieces = 0

    @Synchronized
    fun add(played: Finished, side: Side) {
        games++
        points += when (played.winner) { null -> 0.5; side -> 1.0; else -> 0.0 }
        plies += played.game.plies.size
        val middle = played.game.positionAt(minOf(40, played.game.plies.size))
        if (middle.pieces.values.none { it.type == PieceType.QUEEN }) queensOff++
        pieces += middle.pieces.values.count { it.type != PieceType.PAWN && it.type != PieceType.KING }
        for (ply in played.game.plies.take(60)) {
            if (ply.before.sideToMove != side) continue
            moves++
            if (ply.before.fullmoveNumber <= 12) early++
            for ((trait, value) in Scene(ply.before).traits(ply.move)) traits[trait] = (traits[trait] ?: 0.0) + value
        }
    }

    override fun toString(): String {
        if (games == 0) return "no games"
        val share = points / games
        val shown = SHOWN.joinToString("") { "%7.2f".format(10 * (traits[it] ?: 0.0) / moves) }
        return "%4d %4.0f%% ±%2.0f %4d %4d%% %5.1f".format(games, 100 * share, 100 * sqrt(share * (1 - share) / games), plies / games / 2, 100 * queensOff / games, pieces.toDouble() / games) + shown
    }

    companion object {
        private val SHOWN = listOf(Trait.CHECK, Trait.TRADE, Trait.GRAB, Trait.SACRIFICE, Trait.ASSAULT, Trait.STORM, Trait.SAFETY, Trait.RESTRICTION, Trait.SPACE, Trait.THREAT, Trait.COUNTER, Trait.STRUCTURE, Trait.ACTIVITY)
        val HEAD = "level style        games score    len Qoff pieces" + SHOWN.joinToString("") { "%7s".format(it.name.take(6).lowercase()) } + "   (per 10 moves)"
    }
}
