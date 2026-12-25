package com.chessforge.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import com.chessforge.stockfish.BundledStockfish
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith

/** Only a device can show that the packaged program is extracted, allowed to run and answers. */
@RunWith(AndroidJUnit4::class)
class BundledEngineTest {

    @Test
    fun packagedStockfishFindsMateInOne() = runBlocking {
        val engine = BundledStockfish.create(InstrumentationRegistry.getInstrumentation().targetContext)
        try {
            assertThat(engine.name()).startsWith("Stockfish 19")
            // Fool's mate: 1. f3 e5 2. g4, and Black mates with Qh4.
            val moves = listOf("f2f3", "e7e5", "g2g4").map(Move::parseUci)
            val result = engine.search(SearchRequest(Position.START, moves, limits = SearchLimits(depth = 6)))
            assertThat(result.bestMove.uci).isEqualTo("d8h4")
        } finally {
            engine.release()
        }
    }
}
