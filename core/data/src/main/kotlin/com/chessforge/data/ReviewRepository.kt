package com.chessforge.data

import android.database.SQLException
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.ReviewedMove
import com.chessforge.chess.Move
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Keeps what the engine found in finished games and where the coach helped. Nothing here is lost for good if
 * it cannot be written: a game can always be reviewed again.
 */
class ReviewRepository internal constructor(private val dao: ReviewDao, private val queue: StorageQueue) {

    /** The player's own moves from all reviewed games, oldest first. */
    val moves: Flow<List<ReviewedMove>> = dao.observeMoves().distinctUntilChanged()

    /** Finished games against the computer that have not been reviewed as they stand, latest first. */
    val unreviewed: Flow<List<String>> = dao.observeUnreviewed().distinctUntilChanged()

    fun noteHint(gameId: String, ply: Int, step: Int) = write { dao.addHint(gameId, ply, step) }

    fun noteWarning(gameId: String, review: MoveReview) = write { dao.addFindings(listOf(review.toEntity(gameId, warned = true))) }

    /** @throws IllegalArgumentException if the review is incomplete or of a two-player game. */
    fun save(record: GameRecord, review: GameReview) {
        val mode = record.mode
        require(review.isComplete && mode is GameMode.VersusComputer)
        write {
            dao.put(
                ReviewEntity(record.id, record.game.movesText(), review.evaluations.joinToString("\n") { encodeLines(it.lines) }),
                review.moves.filter { it.position.sideToMove == mode.humanSide }.map { it.toEntity(record.id, warned = false) },
            )
        }
    }

    /** Null if the game has not been reviewed as it stands. */
    suspend fun load(record: GameRecord): GameReview? = queue.read {
        val game = record.game
        val stored = dao.find(record.id)?.takeIf { it.moves == game.movesText() } ?: return@read null
        val positions = stored.evaluations.split('\n')
        if (positions.size != game.plies.size + 1) return@read null
        GameReview(game, positions.mapIndexed { ply, lines -> Evaluated.of(game.positionAt(ply), decodeLines(lines)) })
    }

    private fun write(change: suspend () -> Unit) = queue.write {
        try {
            change()
        } catch (_: SQLException) {
            // Losing a note about the game must not stop the game from being saved next.
        }
    }
}

private fun Game.movesText() = moves.joinToString(" ")

private fun MoveReview.toEntity(gameId: String, warned: Boolean) = FindingEntity(gameId, ply, quality, cause, phase, cost, warned)

/** Enough of a variation to explain it; engines go on much longer. */
private const val STORED_MOVES = 18

/** `cp 31 14 e2e4 e7e5|cp 24 14 d2d4`: kind and value of the score, depth, then the moves. */
internal fun encodeLines(lines: List<EngineLine>): String = lines.joinToString("|") { line ->
    val score = when (val score = line.score) {
        is Score.Centipawns -> "cp ${score.value}"
        is Score.Mate -> "mate ${score.moves}"
    }
    "$score ${line.depth} ${line.moves.take(STORED_MOVES).joinToString(" ") { it.uci }}"
}

internal fun decodeLines(text: String): List<EngineLine> = text.split('|').filter { it.isNotEmpty() }.map { line ->
    val words = line.split(' ')
    val value = words[1].toInt()
    EngineLine(if (words[0] == "mate") Score.Mate(value) else Score.Centipawns(value), words[2].toInt(), words.drop(3).map(Move::parseUci))
}
