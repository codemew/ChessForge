package com.chessforge.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.analysis.Memory
import com.chessforge.chess.Side
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TeachingStorageTest {

    private val database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), ChessForgeDatabase::class.java).build()
    private val mode = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true)

    @Test
    fun `the coach remembers what it has said, until it is told to forget the player`() = runTest {
        var now = 100L
        val storage = Storage(database, backgroundScope) { now }
        fun play(id: String, at: Long) = storage.games.save(GameRecord(id, mode, Game.new(), at, at))

        play("a", 90)
        val first = storage.teaching.memoryFor("a")
        assertThat(first.gamesSinceOffer).isEqualTo(Int.MAX_VALUE)
        first.note(Memory.OFFER)
        first.note("trap:legal")
        first.note("trap:legal")
        assertThat(first.times("trap:legal")).isEqualTo(2)

        now = 200
        play("b", 150)
        play("c", 190)
        val later = storage.teaching.memoryFor("c")
        assertThat(later.times("trap:legal")).isEqualTo(2)
        // The game that is being played does not count.
        assertThat(later.gamesSinceOffer).isEqualTo(1)
        assertThat(storage.teaching.topics.first()).containsExactly(Memory.OFFER, 1, "trap:legal", 2)

        storage.reviews.forgetPlayer()
        assertThat(storage.teaching.memoryFor("c").times("trap:legal")).isEqualTo(0)
    }
}
