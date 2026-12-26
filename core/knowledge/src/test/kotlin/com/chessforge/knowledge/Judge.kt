package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.TerminalState
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.Score
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.UciEngine
import kotlin.math.exp
import kotlinx.coroutines.runBlocking
import org.junit.rules.ExternalResource

/** Stockfish, as shipped, checking what the texts claim. */
class Judge(private val nodes: Long) : ExternalResource() {
    private lateinit var engine: UciEngine

    override fun before() {
        engine = UciEngine(ProcessLauncher(System.getProperty("chessforge.stockfish")!!))
    }

    override fun after() = runBlocking { engine.release() }

    /** Centipawns for the side to move; a mate counts as 10,000. */
    fun score(position: Position, nodes: Long = this.nodes): Int = when (position.terminalState) {
        is TerminalState.Checkmate -> -MATE
        null -> runBlocking { engine.search(SearchRequest(position, emptyList(), SearchLimits(nodes = nodes))) }.lines.first().score.centipawns()
        else -> 0
    }

    fun best(position: Position): Move = runBlocking { engine.search(SearchRequest(position, emptyList(), SearchLimits(nodes = nodes))) }.bestMove

    /** The [count] best moves with the chance to win that each leaves, from 0 to 1. */
    fun moves(position: Position, count: Int): Map<Move, Double> =
        runBlocking { engine.search(SearchRequest(position, emptyList(), SearchLimits(nodes = nodes * 2), count)) }.lines.associate { it.move to chance(it.score.centipawns()) }

    /** The chance to win that [move] leaves. */
    fun chanceAfter(position: Position, move: Move): Double = 1 - chance(score(position.play(move)))

    private fun chance(centipawns: Int): Double = 1 / (1 + exp(-0.00368208 * centipawns.coerceIn(-1_000, 1_000)))

    private fun Score.centipawns(): Int = when (this) {
        is Score.Centipawns -> value
        is Score.Mate -> if (moves > 0) MATE else -MATE
    }

    companion object {
        const val MATE = 10_000
    }
}
