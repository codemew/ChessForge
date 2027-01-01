package com.chessforge.data

import android.database.SQLException
import com.chessforge.analysis.Cause
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.MoveReview
import com.chessforge.chess.Move
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.game.Game
import com.chessforge.game.GameRecord
import com.chessforge.player.Count
import com.chessforge.player.Decision
import com.chessforge.player.Exercise
import com.chessforge.player.GameCounts
import com.chessforge.player.GameDecisions
import com.chessforge.player.JudgedMove
import com.chessforge.player.Measure
import com.chessforge.player.PlayerModel
import com.chessforge.player.READING_VERSION
import com.chessforge.player.Verdict
import com.chessforge.player.readGame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/** A move from one of the player's games that shows something about them. */
data class Example(val record: GameRecord, val review: MoveReview)

/**
 * Keeps what the engine found in finished games and where the coach helped, and what follows from it about the
 * player. Nothing here is lost for good if it cannot be written: a game can always be reviewed again.
 */
class ReviewRepository internal constructor(
    private val dao: ReviewDao,
    private val games: GameDao,
    private val practice: PracticeDao,
    private val topics: TopicDao,
    private val study: StudyDao,
    private val twin: TwinDao,
    private val deletions: DeletionDao,
    private val queue: StorageQueue,
    private val clock: () -> Long,
) {

    /** The player's own moves from the latest reviewed games, oldest first. */
    val moves: Flow<List<JudgedMove>> = dao.observeMoves(PlayerModel.WINDOW).distinctUntilChanged()

    /** What the player's games say about them. */
    val player: Flow<PlayerModel> = combine(dao.observeCounts(PlayerModel.WINDOW).distinctUntilChanged(), moves) { counts, moves ->
        val games = counts.groupBy { it.gameId }
            .map { (id, rows) -> GameCounts(id, rows.associate { it.measure to Count(it.occasions, it.hits) }) }
        PlayerModel(games, moves)
    }.flowOn(Dispatchers.Default)

    /** How the player's moves in every reviewed game were judged, oldest first. */
    val verdicts: Flow<List<Verdict>> = dao.observeVerdicts().distinctUntilChanged()
    val decisions: Flow<List<GameDecisions>> = dao.observeDecisions().distinctUntilChanged()

    /** Moves the coach has stopped, and how many of them were taken back for another. */
    val heeded: Flow<Count> = dao.observeStopped().distinctUntilChanged().map { rows ->
        // A game that ended there or was left says nothing.
        val decided = rows.mapNotNull { row -> row.moves.split(' ').getOrNull(row.ply - 1)?.let { it != row.move } }
        Count(decided.size, decided.count { it })
    }

    /** The player's finished games that have not been reviewed as they stand, latest first. */
    val unreviewed: Flow<List<String>> = dao.observeUnreviewed().distinctUntilChanged()

    fun noteHint(gameId: String, ply: Int, step: Int) = write { dao.addHint(gameId, ply, step) }

    fun noteWarning(gameId: String, review: MoveReview) = write {
        dao.addWarning(WarningEntity(gameId, review.ply, review.position.fen, review.move.uci, encodeLines(review.after.lines)))
    }

    /** @throws IllegalArgumentException if the review is incomplete or of a game that is nobody's to look at. */
    fun save(record: GameRecord, review: GameReview) {
        require(review.isComplete && record.mode.isReviewable)
        write { store(record, review, review.evaluations.joinToString("\n") { encodeLines(it.lines) }) }
    }

    private suspend fun store(record: GameRecord, review: GameReview, evaluations: String) {
        val warnings = dao.warnings(record.id)
        val decisions = decisions(record, review, warnings)
        val unknown = warnings.filterNot { it.isKnown }.map { it.ply }
        dao.put(
            ReviewEntity(record.id, record.game.movesText(), evaluations, READING_VERSION),
            // Without a finding the observations of that move do not count either.
            decisions.filterNot { it.review.ply in unknown }.map { it.toEntity(record.id) },
            readGame(decisions).map { ObservationEntity(record.id, it.ply, it.measure, it.happened) },
        )
    }

    /** The player's moves, or none in a game of others. Where the coach stopped a mistake, that is the decision and not what was played instead. */
    private fun decisions(record: GameRecord, review: GameReview, warnings: List<WarningEntity>): List<Decision> {
        val side = record.mode.ownSide ?: return emptyList()
        return review.moves.filter { it.position.sideToMove == side }.map { played ->
            val warning = warnings.firstOrNull { it.isKnown && it.ply == played.ply && it.position == played.position.fen }
                ?: return@map Decision(played, record.game.plies[played.ply - 1].thinkTimeMillis)
            val move = Move.parseUci(warning.move)
            val after = Evaluated.of(played.position.play(move), decodeLines(warning.reply))
            Decision(MoveReview.of(played.ply, move, played.before, after, played.previous), thinkTimeMillis = null, wasStopped = true)
        }
    }

    /** Null if the game has not been reviewed as it stands. */
    suspend fun load(record: GameRecord): GameReview? = queue.read { find(record) }

    private suspend fun find(record: GameRecord): GameReview? {
        val game = record.game
        val stored = dao.find(record.id)?.takeIf { it.moves == game.movesText() } ?: return null
        val positions = stored.evaluations.split('\n')
        if (positions.size != game.plies.size + 1) return null
        return GameReview(game, positions.mapIndexed { ply, lines -> Evaluated.of(game.positionAt(ply), decodeLines(lines)) })
    }

    /** The player's decision at move number [ply], or null if the game or its review is gone. */
    suspend fun example(gameId: String, ply: Int): Example? = queue.read { findExample(gameId, ply) }

    private suspend fun findExample(gameId: String, ply: Int): Example? {
        val record = games.readable(gameId) ?: return null
        val review = find(record) ?: return null
        val own = decisions(record, review, dao.warnings(gameId)).firstOrNull { it.review.ply == ply }?.review
        return (own ?: review.of(ply))?.let { Example(record, it) }
    }

    /** The decisions of one reviewed game that mattered, in order. Empty if it has not been reviewed as it stands. */
    suspend fun criticalMoments(gameId: String): List<Exercise> = queue.read {
        val record = games.readable(gameId) ?: return@read emptyList()
        find(record)?.criticalMoments(record.mode.ownSide).orEmpty()
            .map { Exercise(gameId, it.ply, it.cause, it.cost, it.position.fen, record.startedAtMillis, progress = null) }
    }

    /** Moves behind a statement of the player model, latest game first. */
    suspend fun examples(measure: Measure, happened: Boolean, limit: Int): List<Example> = queue.read { dao.examples(measure, happened, PlayerModel.WINDOW, limit).load() }

    suspend fun examples(cause: Cause, limit: Int): List<Example> = queue.read { dao.examples(cause, PlayerModel.WINDOW, limit).load() }

    private suspend fun List<ExampleRow>.load(): List<Example> = mapNotNull { findExample(it.gameId, it.ply) }

    /** Reads stored games again if that is done differently now than when they were reviewed. Needs no engine. */
    fun refresh() = write {
        for (id in dao.outdated(READING_VERSION)) {
            val record = games.readable(id) ?: continue
            val review = find(record) ?: continue
            store(record, review, checkNotNull(dao.find(id)).evaluations)
        }
    }

    /** Reads a stored game again after somebody has said that the other side was theirs. Needs no engine. */
    fun readAgain(gameId: String) = write {
        twin.clearLooks(gameId)
        val record = games.readable(gameId) ?: return@write
        val review = find(record) ?: return@write
        store(record, review, checkNotNull(dao.find(gameId)).evaluations)
    }

    /** Forgets everything about the player but the games themselves. */
    fun forgetPlayer() {
        val now = clock()
        write {
            deletions.note(Kind.PLAYER, "", now)
            practice.clear()
            topics.clear()
            study.clear()
            twin.clear()
            dao.clear()
        }
    }

    private fun write(change: suspend () -> Unit) = queue.write {
        try {
            change()
        } catch (_: SQLException) {
            // Losing a note about the game must not stop the game from being saved next.
        }
    }
}

internal suspend fun GameDao.readable(id: String): GameRecord? = try {
    find(id)?.toRecord()
} catch (_: IllegalArgumentException) {
    null
}

internal fun Game.movesText() = moves.joinToString(" ")

private fun Decision.toEntity(gameId: String) =
    FindingEntity(gameId, review.ply, review.position.repetitionKey, review.quality, review.cause, review.cost, wasStopped)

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
