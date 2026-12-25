package com.chessforge.engine

import com.chessforge.chess.Move
import com.chessforge.chess.Position

/**
 * A chess engine that answers one search at a time.
 *
 * Every move an implementation returns has been replayed on the searched position with ChessForge's own
 * rules, so callers may trust that suggestions and variations are legal. Cancelling the calling coroutine
 * stops the search.
 */
interface ChessEngine {

    /** Name reported by the engine, for example `Stockfish 19`. Starts the engine if necessary. */
    suspend fun name(): String

    /**
     * @throws EngineException if the engine cannot be started, dies, or breaks protocol. The next call
     *   starts a fresh engine, so a failure is never permanent by itself.
     */
    suspend fun search(request: SearchRequest): SearchResult

    /** Frees the engine's process and memory. It restarts by itself on the next call. */
    suspend fun release()
}

class EngineException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * The position to search, given as a start plus the moves played so that the engine sees repetitions
 * exactly as the game does.
 */
data class SearchRequest(
    val start: Position,
    val moves: List<Move>,
    val limits: SearchLimits,
    /** Number of candidate moves to evaluate. */
    val lines: Int = 1,
    val strength: EngineStrength = EngineStrength.Full,
) {
    init {
        require(lines in 1..MAX_LINES) { "lines must be in 1..$MAX_LINES" }
    }

    companion object {
        const val MAX_LINES = 256
    }
}

/** At least one limit must be set; whichever is reached first ends the search. */
data class SearchLimits(val depth: Int? = null, val nodes: Long? = null, val moveTimeMillis: Long? = null) {
    init {
        require(depth != null || nodes != null || moveTimeMillis != null) { "A search needs a limit" }
        require((depth ?: 1) > 0 && (nodes ?: 1) > 0 && (moveTimeMillis ?: 1) > 0) { "Limits must be positive" }
    }
}

sealed interface EngineStrength {
    data object Full : EngineStrength

    /** Stockfish's own strength limiter, calibrated by its authors against the CCRL Blitz list. */
    data class Limited(val elo: Int) : EngineStrength {
        init {
            require(elo in ELO_RANGE) { "Elo must be in $ELO_RANGE" }
        }
    }

    companion object {
        val ELO_RANGE = 1320..3190
    }
}

/** An evaluation from the point of view of the side to move. */
sealed interface Score : Comparable<Score> {

    data class Centipawns(val value: Int) : Score

    /** Positive when the side to move delivers mate in [moves]; zero or negative when it is mated. */
    data class Mate(val moves: Int) : Score

    /** Orders scores from worst to best for the side to move; a quicker mate is better. */
    override fun compareTo(other: Score): Int = rank().compareTo(other.rank())

    private fun rank(): Int = when (this) {
        is Centipawns -> value.coerceIn(-MATE_RANK / 2, MATE_RANK / 2)
        is Mate -> if (moves > 0) MATE_RANK - moves else -MATE_RANK - moves
    }

    private companion object {
        const val MATE_RANK = 1_000_000
    }
}

/** One candidate continuation. [moves] is never empty and is legal from the searched position. */
data class EngineLine(val score: Score, val depth: Int, val moves: List<Move>) {
    val move: Move get() = moves.first()
}

data class SearchResult(
    val bestMove: Move,
    /** Best first. Contains fewer lines than requested when there are fewer legal moves. */
    val lines: List<EngineLine>,
)
