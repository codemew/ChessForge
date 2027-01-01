package com.chessforge.data

import android.content.Context
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

/**
 * Everything kept in the app's database.
 *
 * @param scope must outlive every screen, or the last moves of a game could be lost.
 */
class Storage internal constructor(private val database: ChessForgeDatabase, scope: CoroutineScope, private val clock: () -> Long = System::currentTimeMillis) {

    constructor(context: Context, scope: CoroutineScope, clock: () -> Long = System::currentTimeMillis) : this(ChessForgeDatabase.open(context), scope, clock)

    private val queue = StorageQueue(scope)
    val games = GameRepository(database.games(), database.deletions(), queue, clock)
    val reviews = ReviewRepository(database.reviews(), database.games(), database.practice(), database.topics(), database.study(), database.twin(), database.deletions(), queue, clock)
    val twin = TwinRepository(database.twin(), database.games(), database.reviews(), queue)
    val practice = PracticeRepository(database.practice(), queue)
    val teaching = TeachingRepository(database.topics(), queue, clock)
    val study = StudyRepository(database.study(), queue, clock)
    val notebook = NotebookRepository(database.notebook(), database.deletions(), queue, clock)
    val journal = JournalRepository(database.journal(), database.deletions(), queue, clock)

    /** Everything of the above, and the [settings], as one file. */
    fun backups(context: Context, settings: SettingsRepository) = Backups(context, database, queue, settings, clock)
}

/** Runs reads and writes one after the other, in the order they were requested. */
internal class StorageQueue(scope: CoroutineScope) {
    private val tasks = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    init {
        scope.launch { for (task in tasks) task() }
    }

    fun write(task: suspend () -> Unit) {
        tasks.trySend(task)
    }

    suspend fun <T> read(task: suspend () -> T): T {
        val result = CompletableDeferred<Result<T>>()
        tasks.trySend { result.complete(runCatching { task() }) }
        return result.await().getOrThrow()
    }
}
