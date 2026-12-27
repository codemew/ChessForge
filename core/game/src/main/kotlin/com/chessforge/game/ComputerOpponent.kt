package com.chessforge.game

import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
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
    data object Resign : ComputerDecision
}

fun interface ComputerOpponent {
    /** @throws EngineException if the engine fails. */
    suspend fun decide(game: Game, mode: GameMode.VersusComputer): ComputerDecision

    /**
     * Whether to agree to the draw that the player, who is to move, has offered.
     *
     * @throws EngineException if the engine fails.
     */
    suspend fun acceptsDraw(game: Game, mode: GameMode.VersusComputer): Boolean = false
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
        if (best != null && isHopeless(game, mode, best)) return ComputerDecision.Resign
        // Take the draw unless the engine thinks it is winning.
        if (game.claimableDraw != null && best != null && best <= Score.Centipawns(0)) return ComputerDecision.ClaimDraw
        return ComputerDecision.Play(move)
    }

    /** Every level judges the offer equally well, as it is easier to see who stands better than to find the moves. */
    override suspend fun acceptsDraw(game: Game, mode: GameMode.VersusComputer): Boolean {
        val lines = engine.search(SearchRequest(game.start, game.moves, SearchLimits(depth = 12, moveTimeMillis = 1_500))).lines
        // Seen from the player, who is to move.
        val theirs = lines.firstOrNull()?.score ?: throw EngineException("The engine evaluated no moves")
        return when {
            theirs >= Score.Centipawns(BETTER) -> true
            theirs < Score.Centipawns(-EVEN) -> false
            // While there is still much to play for, it plays on.
            else -> game.plies.size >= LATE || game.position.pieces.values.count { it.type != PieceType.PAWN && it.type != PieceType.KING } <= FEW
        }
    }

    /**
     * Whether a good player would have given up some time ago. Weaker levels never do: to win a won game has to be learned, and
     * for that somebody has to play on.
     */
    private fun isHopeless(game: Game, mode: GameMode.VersusComputer, best: Score): Boolean {
        if (mode.level < RESIGNS_FROM || game.start != Position.START || best > Score.Centipawns(-HOPELESS)) return false
        val side = mode.humanSide.opposite
        // It has been a queen or more behind for three moves, so nothing is about to be taken back.
        val latest = (1..5 step 2).map { back -> game.plies.getOrNull(game.plies.size - back)?.after ?: return false }
        return latest.all { position -> position.pieces.values.sumOf { if (it.side == side) it.type.worth else -it.type.worth } <= -QUEEN }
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

        /** In centipawns: from here on the player stands better, and up to here the game is even. */
        private const val BETTER = 100
        private const val EVEN = 40

        /** After thirty moves, or with so few pieces left, an even game may well end as a draw. */
        private const val LATE = 60
        private const val FEW = 4
        private const val HOPELESS = 1_000
        private const val QUEEN = 9
        private val RESIGNS_FROM = ComputerLevel.LEVEL_6

        private val PieceType.worth: Int
            get() = when (this) {
                PieceType.PAWN -> 1
                PieceType.KNIGHT, PieceType.BISHOP -> 3
                PieceType.ROOK -> 5
                PieceType.QUEEN -> 9
                PieceType.KING -> 0
            }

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
