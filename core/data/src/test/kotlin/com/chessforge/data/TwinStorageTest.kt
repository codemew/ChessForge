package com.chessforge.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.MoveReview
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineException
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.SearchResult
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.Seating
import com.chessforge.opponent.Twin
import com.google.common.truth.Truth.assertThat
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TwinStorageTest {

    /** Finds every move as good as any other. */
    private class Indifferent(var isBroken: Boolean = false) : ChessEngine {
        val looked = mutableListOf<List<Move>>()
        override suspend fun name() = "Indifferent"
        override suspend fun release() = Unit
        override suspend fun search(request: SearchRequest): SearchResult {
            if (isBroken) throw EngineException("broken")
            looked += request.moves
            val lines = request.moves.fold(request.start, Position::play).legalMoves.map { EngineLine(Score.Centipawns(0), 1, listOf(it)) }
            return SearchResult(lines.first().move, lines)
        }
    }

    private val database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), ChessForgeDatabase::class.java).build()
    private val engine = Indifferent()
    private val mode = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true)

    private fun TestScope.storage() = Storage(database, backgroundScope)

    /** A finished game of random moves. */
    private fun game(seed: Int, plies: Int = 60): Game {
        val random = Random(seed)
        var game = Game.new()
        while (game.plies.size < plies && !game.isOver) game = game.play(game.position.legalMoves.random(random))
        return if (game.isOver) game else game.resign(Side.WHITE)
    }

    private fun Storage.save(number: Int, mode: GameMode = this@TwinStorageTest.mode, game: Game = game(number)) =
        games.save(GameRecord("$number", mode, game, number.toLong(), number.toLong()))

    private suspend fun Storage.await(condition: (TwinState) -> Boolean) = twin.state.first(condition)

    @Test
    fun `the Twin is ready once it has seen enough games, and not before`() = runTest {
        val storage = storage()
        backgroundScope.launch { storage.twin.study(engine) }
        assertThat(storage.twin.state.first()).isEqualTo(TwinState.NONE)
        assertThat(storage.twin.current()).isNull()
        for (number in 1..<Twin.GAMES_NEEDED) storage.save(number)
        val almost = storage.await { it.games == Twin.GAMES_NEEDED - 1 && it.waiting == 0 }
        assertThat(almost.isReady).isFalse()
        assertThat(almost.progress).isLessThan(1f)
        assertThat(storage.twin.current()).isNull()

        var number = Twin.GAMES_NEEDED
        while (!storage.await { it.waiting == 0 }.isReady) storage.save(number++)
        val twin = checkNotNull(storage.twin.current())
        val state = storage.await { it.twin != null }
        assertThat(twin.games).isEqualTo(state.games)
        assertThat(twin.moves).isEqualTo(state.moves)
        assertThat(state.moves).isAtLeast(Twin.MOVES_NEEDED)
    }

    @Test
    fun `what it has learned is kept, and learned anew after another game`() = runTest {
        val storage = storage()
        backgroundScope.launch { storage.twin.study(engine) }
        val enough = Twin.MOVES_NEEDED / 20 + Twin.GAMES_NEEDED
        for (number in 1..enough) storage.save(number)
        storage.await { it.twin != null }
        storage.games.loadAll()
        val kept = checkNotNull(database.twin().twin())
        storage.await { it.twin != null }
        assertThat(database.twin().twin()!!.madeOf).isEqualTo(kept.madeOf)
        storage.save(enough + 1)
        // Whoever wants to play right now meets the Twin as it was.
        assertThat(storage.twin.current()!!.games).isIn(listOf(enough, enough + 1))
        assertThat(storage.await { it.games == enough + 1 && it.twin != null }.twin!!.games).isEqualTo(enough + 1)
        storage.games.loadAll()
        assertThat(database.twin().twin()!!.madeOf).isNotEqualTo(kept.madeOf)
        storage.reviews.forgetPlayer()
        storage.games.loadAll()
        assertThat(database.twin().twin()).isNull()
    }

    @Test
    fun `only the player's own finished games count`() = runTest {
        val storage = storage()
        storage.save(1, GameMode.TwoPlayers("Ann", "Ben", Seating.FIXED))
        storage.save(2, GameMode.Imported("Ann", "Ben", side = null))
        storage.save(3, game = game(3).upTo(20))
        storage.save(4, game = game(4, plies = 4))
        storage.save(5, GameMode.Imported("Me", "Ben", Side.WHITE))
        storage.games.loadAll()
        assertThat(storage.twin.state.first()).isEqualTo(TwinState(games = 0, moves = 0, waiting = 1))
    }

    @Test
    fun `moves after help do not count, and a mistake that was stopped does`() = runTest {
        val storage = storage()
        val game = game(1)
        storage.save(1, game = game)
        storage.reviews.noteHint("1", 3, 2)
        // The fifth move was another one at first, which the coach stopped with a hint on top.
        val before = game.plies[4].before
        val stopped = before.legalMoves.first { it != game.plies[4].move }
        fun even(position: Position) = Evaluated.of(position, position.legalMoves.map { EngineLine(Score.Centipawns(0), 1, listOf(it)) })
        storage.reviews.noteWarning("1", MoveReview.of(5, stopped, even(before), even(before.play(stopped)), null))
        storage.reviews.noteHint("1", 5, 3)
        backgroundScope.launch { storage.twin.study(engine) }
        val state = storage.await { it.waiting == 0 && it.games == 1 }
        assertThat(state.moves).isEqualTo(game.plies.count { it.before.sideToMove == Side.WHITE && it.before.legalMoves.size > 1 } - 1)
        // Once for each of the two depths, and only where the player had a choice.
        assertThat(engine.looked.map { it.size }.distinct().all { it % 2 == 0 }).isTrue()
        assertThat(engine.looked).hasSize((state.moves + 1) * 2)
    }

    @Test
    fun `without an engine it waits`() = runTest {
        val storage = storage()
        storage.save(1)
        engine.isBroken = true
        storage.twin.study(engine)
        assertThat(storage.twin.state.first().waiting).isEqualTo(1)
    }
}
