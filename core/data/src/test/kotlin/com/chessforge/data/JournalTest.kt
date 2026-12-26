package com.chessforge.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Position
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
class JournalTest {

    @Test
    fun `entries are kept, changed and deleted by nobody but the player`() = runTest {
        val database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), ChessForgeDatabase::class.java).build()
        val storage = Storage(database, backgroundScope) { 5 }
        val journal = storage.journal
        val plan = JournalEntry("a", EntryKind.PLAN, "Put a knight on d5", 10, Position.START, "game", 0)
        val lesson = JournalEntry("b", EntryKind.LESSON, "Castle earlier", 20)
        storage.games.save(GameRecord("game", GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_1, true), Game.new(), 1, 1))
        journal.save(plan)
        journal.save(lesson)
        assertThat(journal.find("a")).isEqualTo(plan)
        assertThat(journal.entries.first()).containsExactly(lesson, plan).inOrder()

        // Neither losing the game nor starting anew as a player takes the player's own words away.
        storage.games.delete("game")
        storage.reviews.forgetPlayer()
        assertThat(journal.find("a")).isEqualTo(plan)

        journal.save(plan.copy(text = "Two knights", kind = EntryKind.IDEA))
        assertThat(journal.find("a")!!.text).isEqualTo("Two knights")
        journal.delete("a")
        assertThat(journal.find("a")).isNull()

        journal.rate("Club", 1400)
        journal.rate("Club", 1450)
        journal.find("a")
        val ratings = journal.ratings.first()
        assertThat(ratings.map { it.value }).containsExactly(1400, 1450).inOrder()
        assertThat(ratings.map { it.atMillis }.toSet()).containsExactly(5L)
        journal.delete(ratings.first())
        journal.find("a")
        assertThat(journal.ratings.first().map { it.value }).containsExactly(1450)
    }
}
