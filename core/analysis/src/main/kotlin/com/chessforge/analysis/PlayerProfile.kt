package com.chessforge.analysis

/**
 * One of the player's own moves from a reviewed game. Where the coach stopped a mistake, this is the mistake
 * and not the move it was replaced with.
 */
data class ReviewedMove(
    val gameId: String,
    val ply: Int,
    val quality: Quality,
    val cause: Cause?,
    val phase: Phase,
    /** Chance to win given away, from 0 to 1. */
    val cost: Double,
    /** The furthest step of help seen before the move; 0 when it was found alone. */
    val help: Int,
)

/**
 * What can be said about a player from their reviewed games. Only counts and averages, each with the number
 * of moves behind it, and nothing at all from too few.
 */
class PlayerProfile(moves: List<ReviewedMove>) {

    /** Moves the player found alone. A move made after a hint says more about the hint. */
    private val own = moves.filter { it.help == 0 }

    val games: Int = moves.distinctBy { it.gameId }.size
    val moves: Int = moves.size
    val helpedMoves: Int = moves.size - own.size

    val isMeaningful: Boolean get() = own.size >= MIN_MOVES
    val movesStillNeeded: Int get() = (MIN_MOVES - own.size).coerceAtLeast(0)

    /** Share of the player's own moves that were the best or nearly so. */
    val soundShare: Double = own.shareOf { it.quality <= Quality.GOOD }

    data class Habit(val cause: Cause, val times: Int, val games: Int)

    /** Kinds of mistake that keep coming back, most frequent first. One occurrence is not a habit. */
    val habits: List<Habit> = own.filter { it.cause != null }.groupBy { it.cause!! }
        .map { (cause, all) -> Habit(cause, all.size, all.distinctBy { it.gameId }.size) }
        .filter { it.games >= MIN_GAMES }
        .sortedWith(compareByDescending<Habit> { it.times }.thenBy { it.cause })

    data class PhaseRecord(val phase: Phase, val moves: Int, val soundShare: Double, val averageCost: Double)

    /** Only phases with enough moves to judge. */
    val phases: List<PhaseRecord> = Phase.entries.mapNotNull { phase ->
        val inPhase = own.filter { it.phase == phase }
        if (inPhase.size < MIN_MOVES) return@mapNotNull null
        PhaseRecord(phase, inPhase.size, inPhase.shareOf { it.quality <= Quality.GOOD }, inPhase.sumOf { it.cost } / inPhase.size)
    }

    /** The phase that costs most, if it clearly stands out from the best one. */
    val weakestPhase: PhaseRecord? = phases.maxByOrNull { it.averageCost }
        ?.takeIf { weakest -> phases.size > 1 && weakest.averageCost >= phases.minOf { it.averageCost } * 1.5 }

    companion object {
        const val MIN_MOVES = 30
        const val MIN_GAMES = 2

        private fun List<ReviewedMove>.shareOf(predicate: (ReviewedMove) -> Boolean) = if (isEmpty()) 0.0 else count(predicate).toDouble() / size
    }
}
