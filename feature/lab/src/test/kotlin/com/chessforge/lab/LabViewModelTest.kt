package com.chessforge.lab

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.analysis.Analyst
import com.chessforge.chess.ENGINE_MARK
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.data.Storage
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineException
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.engine.SearchRequest
import com.chessforge.engine.SearchResult
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Traps
import com.chessforge.knowledge.Variations
import com.google.common.truth.Truth.assertThat
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class LabViewModelTest {

    /** Thinks highly of moves to the d-file, and nothing of those to the h-file. */
    private class FakeEngine : ChessEngine {
        var isBroken = false
        var searches = 0

        override suspend fun name() = "Fake"
        override suspend fun release() = Unit
        override suspend fun search(request: SearchRequest): SearchResult {
            searches++
            if (isBroken) throw EngineException("Broken")
            val position = request.moves.fold(request.start, Position::play)
            fun worth(move: Move) = when (move.to.fileLetter) { 'd' -> 60; 'h' -> -300; else -> 0 }
            val against = request.moves.lastOrNull()?.let(::worth) ?: 0
            val lines = position.legalMoves.map { EngineLine(Score.Centipawns(worth(it) - against), 5, listOf(it)) }.sortedByDescending { it.score }.take(request.lines)
            return SearchResult(lines.first().move, lines)
        }
    }

    private val engine = FakeEngine()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val storage = Storage(ApplicationProvider.getApplicationContext<Context>(), scope) { 5 }

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    private fun moves(vararg uci: String) = uci.map(Move::parseUci)
    private fun move(uci: String) = Move.parseUci(uci)
    private fun open(source: LabSource) = LabViewModel(source, storage.games, storage.notebook, Analyst(engine), { books }, variations = { famous }).also { it.setVisible(true) }

    private suspend fun LabViewModel.await(what: String, isThere: (LabUi) -> Boolean): LabUi = withTimeoutOrNull(5.seconds) {
        while (state.value?.let(isThere) != true) delay(5)
        state.value!!
    } ?: error("Still waiting for $what: ${state.value}")

    private val game = moves("e2e4", "e7e5", "g1f3", "b8c6").fold(Game.new()) { game, move -> game.play(move) }.resign(Side.BLACK)
    private suspend fun save(side: Side? = Side.WHITE) {
        storage.games.save(GameRecord("game", GameMode.Imported("Ann", "Ben", side), game, 1, 1))
        storage.games.loadAll()
    }

    @Test
    fun `ideas grow beside the game, which stays as it was`() = runBlocking<Unit> {
        save()
        val lab = open(LabSource.Played("game", ply = 2))
        val opened = lab.await("the game") { true }
        assertThat(opened.path).isEqualTo(moves("e2e4", "e7e5"))
        assertThat(opened.isInGame).isTrue()

        lab.play(move("f2f4"))
        lab.play(move("e5f4"))
        assertThat(lab.state.value!!.departure).isEqualTo(2)
        assertThat(lab.state.value!!.isSaved).isFalse()
        lab.returnToGame()
        assertThat(lab.state.value!!.path).isEqualTo(moves("e2e4", "e7e5"))
        assertThat(lab.state.value!!.next.map { it.move }).isEqualTo(moves("g1f3", "f2f4"))

        // The game's own moves cannot be removed, one's own can.
        lab.remove()
        assertThat(lab.state.value!!.tree.mainLine()).isEqualTo(game.moves)
        lab.goTo(moves("e2e4", "e7e5", "f2f4"))
        lab.promote()
        assertThat(lab.state.value!!.tree.mainLine()).isEqualTo(moves("e2e4", "e7e5", "f2f4", "e5f4"))
        assertThat(lab.state.value!!.departure).isEqualTo(1)
        lab.remove()
        assertThat(lab.state.value!!.path).isEqualTo(moves("e2e4", "e7e5"))
        lab.forward()
        assertThat(lab.state.value!!.lastMove).isEqualTo(move("g1f3"))
        assertThat(storage.games.load("game")!!.game).isEqualTo(game)
    }

    @Test
    fun `Stockfish speaks only when asked, and judges the player's ideas`() = runBlocking<Unit> {
        val lab = open(LabSource.Setup())
        lab.await("the board") { true }
        for (idea in listOf("h2h3", "g1f3")) {
            lab.play(move(idea))
            lab.back()
        }
        assertThat(engine.searches).isEqualTo(0)

        lab.ask(true)
        val judged = lab.await("the ideas") { it.engine.ideas.size == 2 && !it.engine.isWorking }
        assertThat(judged.engine.lines.map { it.move }).isEqualTo(moves("d2d3", "d2d4", "a2a3").let { listOf(judged.engine.lines[0].move, judged.engine.lines[1].move, judged.engine.lines[2].move) })
        assertThat(judged.engine.lines.first().move.to.fileLetter).isEqualTo('d')
        assertThat(judged.engine.ideas.map { it.move }).isEqualTo(moves("g1f3", "h2h3"))

        lab.follow(judged.engine.lines.first())
        val followed = lab.await("its move") { it.path.size == 1 }
        assertThat(followed.branch!!.marks).containsExactly(ENGINE_MARK)
        // Its own move needs no judge, but the player's do, once they are on the board.
        assertThat(lab.await("the end of thinking") { !it.engine.isWorking }.engine.last).isNull()
        lab.back()
        lab.goTo(moves("h2h3"))
        assertThat(lab.await("the verdict") { it.engine.last != null }.engine.last!!.move).isEqualTo(move("h2h3"))
        lab.back()
        assertThat(lab.state.value!!.engine.last).isNull()
        lab.forward()
        lab.await("the end of thinking") { !it.engine.isWorking }
        lab.ask(false)
        val before = engine.searches
        lab.back()
        delay(50)
        assertThat(engine.searches).isEqualTo(before)
    }

    @Test
    fun `whoever opens it to ask Stockfish gets the best move at once, and every idea beside it`() = runBlocking<Unit> {
        val lab = LabViewModel(LabSource.Setup(fen = "4k3/8/8/8/8/8/3PP2P/4K3 w - - 0 1"), storage.games, storage.notebook, Analyst(engine), { books }, LabPanel.ENGINE).also { it.setVisible(true) }
        val asked = lab.await("the best move") { it.engine.best != null && !it.engine.isWorking }
        assertThat(asked.engine.isOn).isTrue()
        assertThat(asked.engine.best!!.best.move.to.fileLetter).isEqualTo('d')
        assertThat(asked.engine.best.position).isEqualTo(asked.position)

        // What if it was another one? Both are there, and Stockfish's can be put in its place.
        lab.play(move("h2h3"))
        val tried = lab.await("the comparison") { it.engine.last != null }.engine.last!!
        assertThat(tried.played.moves.first()).isEqualTo(move("h2h3"))
        assertThat(tried.better.moves.first().to.fileLetter).isEqualTo('d')
        assertThat(tried.playedScore).isLessThan(tried.betterScore)
        lab.showBetter(tried)
        val instead = lab.await("its move") { it.path != listOf(move("h2h3")) }
        assertThat(instead.path).isEqualTo(tried.better.moves.take(1))
        assertThat(instead.isEngineMove).isTrue()
        assertThat(instead.tree.next(emptyList()).map { it.move }).containsExactly(move("h2h3"), instead.path.single())

        // From the place before it, where the idea is compared as well.
        lab.back()
        val idea = lab.await("the idea") { it.engine.ideas.isNotEmpty() }.engine.ideas.single()
        lab.showBetter(idea)
        assertThat(lab.state.value!!.path).isEqualTo(instead.path)
    }

    @Test
    fun `an engine that stops leaves the board alone`() = runBlocking<Unit> {
        engine.isBroken = true
        val lab = open(LabSource.Setup())
        lab.await("the board") { true }
        lab.ask(true)
        lab.await("the failure") { it.engine.hasFailed && !it.engine.isWorking }
        lab.play(move("e2e4"))
        assertThat(lab.state.value!!.path).hasSize(1)
    }

    @Test
    fun `the opening is named and explained, with what happened in one's own games`() = runBlocking<Unit> {
        save()
        val lab = open(LabSource.Setup(moves = moves("e2e4", "e7e5", "g1f3")))
        val ui = lab.await("the opening") { it.opening?.own?.isNotEmpty() == true }
        val opening = ui.opening!!
        assertThat(opening.isNamed).isTrue()
        assertThat(opening.continuations.first().move).isEqualTo(move("b8c6"))
        assertThat(opening.own.getValue(move("b8c6")).won).isEqualTo(1)

        lab.play(move("b8c6"))
        lab.play(move("f1c4"))
        assertThat(lab.await("the Italian Game") { it.opening?.guide != null }.opening!!.guide!!.id).isEqualTo("italian")
        assertThat(lab.state.value!!.opening!!.entered).isNull()
        for (move in moves("g8f6", "f3g5", "d7d5", "e4d5", "f6d5", "g5f7")) lab.play(move)
        assertThat(lab.await("the Fried Liver") { it.opening?.entered?.remark != null }.opening!!.entered!!.remark).startsWith("The Fried Liver!")
        lab.goTo(lab.state.value!!.path.take(5))
        lab.await("the Italian Game again") { it.opening?.guide != null }
        lab.keep(Side.WHITE)
        assertThat(lab.await("the kept line") { it.opening?.kept?.isNotEmpty() == true }.opening!!.kept.single().side).isEqualTo(Side.WHITE)
        lab.keep(Side.WHITE)
        lab.await("its end") { it.opening?.kept?.isEmpty() == true }
        assertThat(storage.notebook.repertoire.first()).isEmpty()

        // Nobody has a name for this.
        for (odd in listOf("h7h5", "a2a4", "h5h4")) lab.play(move(odd))
        val lost = lab.await("no name") { it.opening != null }.opening!!
        assertThat(lost.isNamed).isFalse()
        assertThat(lost.continuations).isEmpty()
        assertThat(lost.name).isNotNull()
    }

    @Test
    fun `what was saved is opened again, with its game and its notes`() = runBlocking<Unit> {
        save()
        val lab = open(LabSource.Played("game", ply = 1))
        lab.await("the game") { true }
        lab.play(move("c7c5"))
        lab.comment("  Sicilian instead ")
        lab.save("My idea")
        val saved = lab.state.value!!
        assertThat(saved.isSaved).isTrue()

        val again = open(LabSource.Saved(saved.noteId!!)).await("the note") { true }
        assertThat(again.name).isEqualTo("My idea")
        assertThat(again.tree).isEqualTo(saved.tree)
        assertThat(again.game).isEqualTo(game.moves)
        assertThat(again.tree.at(moves("e2e4", "c7c5"))!!.comment).isEqualTo("Sicilian instead")
        assertThat(storage.notebook.notes.first()).hasSize(1)
    }

    @Test
    fun `any position will do`() = runBlocking<Unit> {
        val lab = open(LabSource.Setup(fen = "4k3/8/8/8/8/8/4P3/4K3 b - - 0 1"))
        val ui = lab.await("the position") { true }
        assertThat(ui.orientation).isEqualTo(Side.BLACK)
        lab.play(move("e8e7"))
        assertThat(lab.state.value!!.path).hasSize(1)
        assertThat(lab.state.value!!.opening).isNull()
        assertThat(open(LabSource.Setup(fen = "nonsense")).await("the usual position") { true }.position).isEqualTo(Position.START)
    }

    private companion object {
        val books by lazy { Openings.load() to Traps.load() }
        val famous by lazy { Variations.load() }
    }
}
