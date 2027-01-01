package com.chessforge.engine

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.google.common.truth.Truth.assertThat
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RestingEngineTest {

    /** Thinks for ten seconds about everything. */
    private class Slow : ChessEngine {
        var begun = 0
        var finished = 0
        var released = 0
        override suspend fun name() = "Slow"
        override suspend fun search(request: SearchRequest): SearchResult {
            begun++
            delay(10.seconds)
            finished++
            return SearchResult(Move.parseUci("e2e4"), emptyList())
        }

        override suspend fun release() {
            released++
        }
    }

    private val request = SearchRequest(Position.START, emptyList(), SearchLimits(depth = 1))

    @Test
    fun `a search is stopped when the app is put away, and begun again when it is back`() = runTest {
        val slow = Slow()
        val engine = RestingEngine(slow)
        val answer = async { engine.search(request) }
        advanceTimeBy(5.seconds)
        engine.rest()
        assertThat(slow.released).isEqualTo(1)
        advanceTimeBy(3_600.seconds)
        // Nothing goes on, and nobody has been told that something is wrong.
        assertThat(slow.finished).isEqualTo(0)
        assertThat(slow.begun).isEqualTo(1)
        assertThat(answer.isActive).isTrue()
        engine.wake()
        assertThat(answer.await().bestMove).isEqualTo(Move.parseUci("e2e4"))
        assertThat(slow.begun).isEqualTo(2)
    }

    @Test
    fun `whoever asks while the app is away does not start the engine`() = runTest {
        val slow = Slow()
        val engine = RestingEngine(slow)
        engine.rest()
        val answer = async { engine.search(request) }
        advanceTimeBy(60.seconds)
        assertThat(slow.begun).isEqualTo(0)
        answer.cancel()
        runCurrent()
        engine.wake()
        advanceTimeBy(60.seconds)
        assertThat(slow.begun).isEqualTo(0)
    }

    @Test
    fun `whoever no longer wants to know stops the search, and a failure is passed on`() = runTest {
        val slow = Slow()
        val answer = async { RestingEngine(slow).search(request) }
        advanceTimeBy(1.seconds)
        answer.cancel()
        advanceTimeBy(60.seconds)
        assertThat(slow.finished).isEqualTo(0)
        val broken = object : ChessEngine by slow {
            override suspend fun search(request: SearchRequest): SearchResult = throw EngineException("broken")
        }
        assertThat(runCatching { RestingEngine(broken).search(request) }.exceptionOrNull()).isInstanceOf(EngineException::class.java)
    }
}
