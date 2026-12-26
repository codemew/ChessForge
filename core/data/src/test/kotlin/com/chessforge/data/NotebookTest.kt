package com.chessforge.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Move
import com.chessforge.chess.MoveTree
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotebookTest {

    private var now = 10L
    private fun moves(vararg uci: String) = uci.map(Move::parseUci)
    private val tree = MoveTree.of(Position.START, moves("e2e4", "e7e5")).add(moves("e2e4"), Move.parseUci("c7c5")).comment(moves("e2e4", "c7c5"), "Sharper")

    @Test
    fun `variations are kept, changed and thrown away`() = runTest {
        val database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), ChessForgeDatabase::class.java).build()
        val notebook = Storage(database, backgroundScope) { now }.notebook
        notebook.save("a", "First \"idea\"", tree, gameId = null)
        now = 20
        notebook.save("b", "Second", MoveTree(Position.START), gameId = "game")
        assertThat(notebook.find("a")).isEqualTo(Note("a", "First \"idea\"", tree, null, 10))
        assertThat(notebook.notes.first().map { it.id }).containsExactly("b", "a").inOrder()
        now = 30
        notebook.save("a", "Renamed", tree.remove(moves("e2e4", "c7c5")), gameId = null)
        assertThat(notebook.find("a")!!.name).isEqualTo("Renamed")
        assertThat(notebook.find("a")!!.tree.next(moves("e2e4"))).hasSize(1)
        notebook.delete("a")
        assertThat(notebook.find("a")).isNull()

        notebook.keep(Side.WHITE, moves("e2e4", "e7e5"), "King’s Pawn Game")
        notebook.keep(Side.WHITE, moves("e2e4", "e7e5"), "King’s Pawn Game")
        notebook.keep(Side.BLACK, moves("e2e4", "e7e5"), "King’s Pawn Game")
        assertThat(notebook.find("b")).isNotNull()
        val lines = notebook.repertoire.first()
        assertThat(lines.map { it.side }).containsExactly(Side.WHITE, Side.BLACK)
        assertThat(lines.map { it.lesson }.toSet()).hasSize(2)
        notebook.drop(lines.first())
        notebook.find("b")
        assertThat(notebook.repertoire.first()).containsExactly(lines.last())
    }
}
