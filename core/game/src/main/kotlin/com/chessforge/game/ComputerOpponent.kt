package com.chessforge.game

import com.chessforge.chess.Move
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineException
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import kotlin.math.exp
import kotlin.random.Random

sealed interface ComputerDecision {
    data class Play(val move: Move) : ComputerDecision
    data object ClaimDraw : ComputerDecision
}

fun interface ComputerOpponent {
    /** @throws EngineException if the engine fails. */
    suspend fun decide(game: Game, level: ComputerLevel): ComputerDecision
}

class StockfishOpponent(
    private val engine: ChessEngine,
    private val random: Random = Random.Default,
) : ComputerOpponent {

    override suspend fun decide(game: Game, level: ComputerLevel): ComputerDecision {
        val (move, best) = when (val play = level.play) {
            is ComputerLevel.Play.Engine -> {
                val result = engine.search(SearchRequest(game.start, game.moves, play.limits, strength = play.strength))
                result.bestMove to result.lines.firstOrNull()?.score
            }
            is ComputerLevel.Play.Sampled -> {
                val lines = engine.search(
                    SearchRequest(game.start, game.moves, SearchLimits(depth = play.depth), SearchRequest.MAX_LINES),
                ).lines
                if (lines.isEmpty()) throw EngineException("The engine evaluated no moves")
                sample(lines, play, random).move to lines.first().score
            }
        }
        // Take the draw unless the engine thinks it is winning.
        if (game.claimableDraw != null && best != null && best <= Score.Centipawns(0)) return ComputerDecision.ClaimDraw
        return ComputerDecision.Play(move)
    }

    internal companion object {
        private const val MATE_VALUE = 3_000

        /** Boltzmann choice over how much each candidate loses against the best one. */
        fun sample(lines: List<EngineLine>, play: ComputerLevel.Play.Sampled, random: Random): EngineLine {
            val best = lines.maxOf { it.score.centipawns() }
            val candidates = lines
                .map { it to best - it.score.centipawns() }
                .filter { (_, loss) -> loss <= play.maxLoss }
            val weights = candidates.map { (_, loss) -> exp(-loss / play.temperature) }
            var remaining = random.nextDouble() * weights.sum()
            candidates.forEachIndexed { index, (line, _) ->
                remaining -= weights[index]
                if (remaining <= 0) return line
            }
            return candidates.last().first
        }

        private fun Score.centipawns(): Int = when (this) {
            is Score.Centipawns -> value.coerceIn(-MATE_VALUE, MATE_VALUE)
            is Score.Mate -> if (moves > 0) MATE_VALUE else -MATE_VALUE
        }
    }
}
