package com.chessforge.game

import com.chessforge.chess.Move
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineException
import com.chessforge.engine.EngineLine
import com.chessforge.engine.EngineStrength
import com.chessforge.engine.Score
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import kotlin.math.abs
import kotlin.math.exp
import kotlin.random.Random

sealed interface ComputerDecision {
    data class Play(val move: Move) : ComputerDecision
    data object ClaimDraw : ComputerDecision
}

fun interface ComputerOpponent {
    /** @throws EngineException if the engine fails. */
    suspend fun decide(game: Game, mode: GameMode.VersusComputer): ComputerDecision
}

/** Stockfish, held back to a level. The level settles how good a move is, [character] which of the equally good ones it is. */
class StockfishOpponent(
    private val engine: ChessEngine,
    private val random: Random = Random.Default,
    private val character: Character = Character.None,
) : ComputerOpponent {

    override suspend fun decide(game: Game, mode: GameMode.VersusComputer): ComputerDecision {
        character.remember(game, mode)?.takeIf(game.position::isLegal)?.let { return ComputerDecision.Play(it) }
        character.decide(game, mode)?.let { return it }
        val (move, best) = when (val play = mode.level.play) {
            is ComputerLevel.Play.Engine -> strong(game, mode, play)
            is ComputerLevel.Play.Sampled -> weak(game, mode, play)
        }
        // Take the draw unless the engine thinks it is winning.
        if (game.claimableDraw != null && best != null && best <= Score.Centipawns(0)) return ComputerDecision.ClaimDraw
        return ComputerDecision.Play(move)
    }

    private suspend fun weak(game: Game, mode: GameMode.VersusComputer, play: ComputerLevel.Play.Sampled): Pair<Move, Score?> {
        val lines = engine.search(SearchRequest(game.start, game.moves, SearchLimits(depth = play.depth), SearchRequest.MAX_LINES)).lines
        if (lines.isEmpty()) throw EngineException("The engine evaluated no moves")
        val own = sample(lines, play, random).move
        if (mode.style == Style.UNIVERSAL) return own to lines.first().score
        return choose(lines, own, play.tolerance) { character.appeal(game, mode, it) } to lines.first().score
    }

    private suspend fun strong(game: Game, mode: GameMode.VersusComputer, play: ComputerLevel.Play.Engine): Pair<Move, Score?> {
        val hasTaste = mode.style != Style.UNIVERSAL && game.position.legalMoves.size > 1
        val isFull = play.strength == EngineStrength.Full
        // At full strength the best of several lines is what the engine would play. Below it, Stockfish picks its own mistakes.
        val own = if (hasTaste && isFull) null else engine.search(SearchRequest(game.start, game.moves, play.limits, strength = play.strength))
        if (!hasTaste) return own!!.bestMove to own.lines.firstOrNull()?.score
        val lines = engine.search(SearchRequest(game.start, game.moves, play.limits, CHOICES)).lines
        if (lines.isEmpty()) throw EngineException("The engine evaluated no moves")
        val best = lines.first().score
        return choose(lines, own?.bestMove ?: lines.first().move, play.tolerance) { character.appeal(game, mode, it) } to best
    }

    internal companion object {
        private const val MATE_VALUE = 3_000

        /** Moves the character may choose from at the stronger levels. */
        private const val CHOICES = 10

        /** Beyond this the game is decided, and finishing it properly matters more than style. */
        private const val DECIDED = 900

        /** What a centipawn weighs against taste. Above 1, so that a style does not give something away on every move. */
        private const val PRICE = 1.4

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

        /**
         * The move the character likes best among those about as good as [own], the one the level settled on. A mistake
         * the level makes stays a mistake of about that size, so the character changes the kind of play and not the strength.
         */
        suspend fun choose(lines: List<EngineLine>, own: Move, tolerance: Int, appeal: suspend (List<EngineLine>) -> List<Double>): Move {
            val best = lines.first().score.centipawns()
            val chosen = lines.firstOrNull { it.move == own } ?: return own
            if (abs(best) >= DECIDED) return own
            fun distance(line: EngineLine) = abs(line.score.centipawns() - chosen.score.centipawns())
            val candidates = lines.filter { distance(it) <= tolerance }
            if (candidates.size == 1) return own
            return candidates.zip(appeal(candidates)).maxBy { (line, liking) -> liking * tolerance - PRICE * distance(line) }.first.move
        }

        private fun Score.centipawns(): Int = when (this) {
            is Score.Centipawns -> value.coerceIn(-MATE_VALUE, MATE_VALUE)
            is Score.Mate -> if (moves > 0) MATE_VALUE else -MATE_VALUE
        }
    }
}
