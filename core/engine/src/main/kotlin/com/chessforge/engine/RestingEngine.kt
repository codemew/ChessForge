package com.chessforge.engine

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

/**
 * An engine that does nothing at all while the app is put away. Whoever asks in the meantime, or was being answered, simply waits:
 * the search begins again once the app is back. So no page can forget to stop, and keep the processor busy in somebody's pocket.
 */
class RestingEngine(private val engine: ChessEngine) : ChessEngine {
    private val isAwake = MutableStateFlow(true)

    /** Stops whatever is being searched, and frees the engine's memory. */
    suspend fun rest() {
        isAwake.value = false
        engine.release()
    }

    fun wake() {
        isAwake.value = true
    }

    override suspend fun name(): String = engine.name()

    override suspend fun search(request: SearchRequest): SearchResult {
        while (true) {
            isAwake.first { it }
            val result = supervisorScope {
                val work = async { engine.search(request) }
                val watch = launch {
                    isAwake.first { !it }
                    work.cancel()
                }
                try {
                    work.await()
                } catch (_: CancellationException) {
                    // Either nobody wants to know any more, or the app was put away.
                    currentCoroutineContext().ensureActive()
                    null
                } finally {
                    watch.cancel()
                }
            }
            if (result != null) return result
        }
    }

    override suspend fun release() = engine.release()
}
