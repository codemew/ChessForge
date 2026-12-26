package com.chessforge.opponent

import com.chessforge.analysis.WinChance
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import com.chessforge.game.Game
import java.nio.ByteBuffer

/**
 * What the engine makes of every legal move of a position: about what a person sees at a glance, and what they find by
 * looking a little deeper. In the order of [Position.choices].
 */
class Look private constructor(private val scores: ShortArray) {
    val size: Int get() = scores.size / 2

    /** The chance to win after a move, from 0 to 1. */
    fun atAGlance(index: Int): Double = chance(scores[index])
    fun deeper(index: Int): Double = chance(scores[size + index])

    private fun chance(score: Short): Double =
        WinChance.of(if (score > MOST) Score.Mate(1) else if (score < -MOST) Score.Mate(-1) else Score.Centipawns(score.toInt()))

    companion object {
        private const val GLANCE = 1
        private const val DEEPER = 4

        /** More than this many centipawns make no difference to the chance to win. A mate is kept as one more. */
        private const val MOST = 1_000

        /** @param moves how the position came about, so that repetitions are seen. */
        suspend fun at(engine: ChessEngine, start: Position, moves: List<Move>, position: Position): Look {
            val choices = position.choices
            suspend fun search(depth: Int) = engine.search(SearchRequest(start, moves, SearchLimits(depth = depth), SearchRequest.MAX_LINES)).lines
            return Look(ShortArray(choices.size * 2).also { scores ->
                scores.fill(choices, search(GLANCE), 0)
                scores.fill(choices, search(DEEPER), choices.size)
            })
        }

        private fun ShortArray.fill(choices: List<Move>, lines: List<EngineLine>, offset: Int) {
            val found = lines.associate { it.move to it.score }
            choices.forEachIndexed { index, move -> this[offset + index] = found[move]?.brief ?: (-MOST - 1).toShort() }
        }

        private val Score.brief: Short
            get() = when (this) {
                is Score.Centipawns -> value.coerceIn(-MOST, MOST)
                is Score.Mate -> if (moves > 0) MOST + 1 else -MOST - 1
            }.toShort()

        /** Two bytes for each score, one look after the other. */
        fun encode(looks: List<Look>): ByteArray =
            ByteBuffer.allocate(looks.sumOf { it.scores.size } * 2).also { bytes -> for (look in looks) look.scores.forEach(bytes::putShort) }.array()

        /** Null if there is not exactly one look for each of [sizes], the number of legal moves every time. */
        fun decode(bytes: ByteArray, sizes: List<Int>): List<Look>? {
            if (bytes.size != sizes.sum() * 4) return null
            val buffer = ByteBuffer.wrap(bytes)
            return sizes.map { size -> Look(ShortArray(size * 2) { buffer.getShort() }) }
        }
    }
}

/** The legal moves in an order that never changes, as [Look]s are kept for years. */
internal val Position.choices: List<Move> get() = legalMoves.sortedBy { it.uci }

/**
 * One decision.
 *
 * @property last what the other side has just played, and [own] what this side played before that.
 * @property chosen the place of the move in [moves], or -1 while nothing has been chosen.
 */
class Choice(val position: Position, val look: Look, val last: Move?, val own: Move?, val chosen: Int) {
    val moves: List<Move> = position.choices

    /** The same decision, had [move] been chosen. Null if that is not possible here. */
    fun but(move: Move): Choice? = moves.indexOf(move).takeIf { it >= 0 }?.let { Choice(position, look, last, own, it) }
}

/** The plies at which [side] had more than one move to choose from. */
fun Game.decisionsOf(side: Side): List<Int> = plies.indices.filter { plies[it].before.sideToMove == side && plies[it].before.legalMoves.size > 1 }

/** What [side] had to choose from in this game. One [Look] for each of [decisionsOf]. */
suspend fun ChessEngine.lookThrough(game: Game, side: Side): List<Look> {
    val moves = game.moves
    return game.decisionsOf(side).map { ply -> Look.at(this, game.start, moves.take(ply), game.plies[ply].before) }
}

/** The decisions of [side], or null if the [looks] belong to another game. */
fun Game.choices(side: Side, looks: ByteArray): List<Pair<Int, Choice>>? {
    val decisions = decisionsOf(side)
    val decoded = Look.decode(looks, decisions.map { plies[it].before.legalMoves.size }) ?: return null
    return decisions.zip(decoded) { ply, look ->
        val before = plies[ply].before
        ply to Choice(before, look, plies.getOrNull(ply - 1)?.move, plies.getOrNull(ply - 2)?.move, before.choices.indexOf(plies[ply].move))
    }
}
