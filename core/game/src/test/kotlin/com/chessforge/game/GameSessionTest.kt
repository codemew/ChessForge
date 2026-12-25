package com.chessforge.game

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.engine.EngineException
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class GameSessionTest {

    private val saved = mutableListOf<GameRecord>()

    /** Plays the first legal move after two seconds, noting every position it was asked about. */
    private class SlowOpponent : ComputerOpponent {
        val asked = mutableListOf<String>()
        val answered = mutableListOf<String>()
        var failures = 0

        override suspend fun decide(game: Game, level: ComputerLevel): ComputerDecision {
            asked += game.position.fen
            delay(2.seconds)
            if (failures > 0) {
                failures--
                throw EngineException("crashed")
            }
            answered += game.position.fen
            return ComputerDecision.Play(game.position.legalMoves.first())
        }
    }

    private fun TestScope.session(
        mode: GameMode,
        opponent: ComputerOpponent?,
        game: Game = Game.new(),
    ) = GameSession(
        initial = GameRecord("id", mode, game, 0, 0),
        opponent = opponent,
        store = { saved += it },
        scope = backgroundScope,
        wallClock = { testScheduler.currentTime },
        timeSource = testScheduler.timeSource,
    )

    private fun computerGame(human: Side = Side.WHITE, takebacks: Boolean = true) =
        GameMode.VersusComputer(human, ComputerLevel.LEVEL_1, takebacks)

    private val twoPlayers = GameMode.TwoPlayers("Ann", "Ben", Seating.FIXED)
    private fun GameSession.play(uci: String) = play(Move.parseUci(uci))

    @Test
    fun `the computer answers and the player moves again`() = runTest {
        val opponent = SlowOpponent()
        val session = session(computerGame(), opponent)
        session.resume()

        assertThat(session.play("e2e4")).isTrue()
        testScheduler.runCurrent()
        assertThat(session.state.value.computer).isEqualTo(ComputerStatus.THINKING)
        assertThat(session.play("d2d4")).isFalse()

        advanceTimeBy(3.seconds)
        assertThat(session.state.value.game.plies).hasSize(2)
        assertThat(session.state.value.acceptsMoves).isTrue()
        assertThat(saved.last()).isEqualTo(session.state.value.record)
    }

    @Test
    fun `the computer opens when the player has Black`() = runTest {
        val session = session(computerGame(Side.BLACK), SlowOpponent())
        assertThat(session.state.value.acceptsMoves).isFalse()
        session.resume()
        advanceTimeBy(3.seconds)
        assertThat(session.state.value.game.plies).hasSize(1)
        // Only the computer has moved, so there is no decision of the player's to take back.
        assertThat(session.state.value.canUndo).isFalse()
    }

    @Test
    fun `taking back while the computer thinks discards its answer`() = runTest {
        val opponent = SlowOpponent()
        val session = session(computerGame(), opponent)
        session.resume()
        session.play("e2e4")
        advanceTimeBy(1.seconds)

        session.undo()
        advanceTimeBy(10.seconds)
        assertThat(session.state.value.game.position).isEqualTo(Position.START)
        assertThat(session.state.value.computer).isEqualTo(ComputerStatus.IDLE)
        assertThat(opponent.answered).isEmpty()

        session.redo()
        advanceTimeBy(3.seconds)
        assertThat(session.state.value.game.plies).hasSize(2)
    }

    @Test
    fun `undo and redo step over the computer's reply`() = runTest {
        val session = session(computerGame(), SlowOpponent())
        session.resume()
        session.play("e2e4")
        advanceTimeBy(3.seconds)
        session.play("d2d4")
        advanceTimeBy(3.seconds)
        val full = session.state.value.game

        session.undo()
        assertThat(session.state.value.game.plies).hasSize(2)
        assertThat(session.state.value.acceptsMoves).isTrue()
        session.redo()
        assertThat(session.state.value.game.position).isEqualTo(full.position)
        advanceTimeBy(5.seconds)
        assertThat(session.state.value.game.plies).hasSize(4)
    }

    @Test
    fun `serious games do not allow takebacks`() = runTest {
        val session = session(computerGame(takebacks = false), SlowOpponent())
        session.resume()
        session.play("e2e4")
        advanceTimeBy(3.seconds)
        assertThat(session.state.value.canUndo).isFalse()
        session.undo()
        assertThat(session.state.value.game.plies).hasSize(2)
    }

    @Test
    fun `an engine failure is shown and can be retried`() = runTest {
        val opponent = SlowOpponent().apply { failures = 1 }
        val session = session(computerGame(), opponent)
        session.resume()
        session.play("e2e4")
        advanceTimeBy(3.seconds)
        assertThat(session.state.value.computer).isEqualTo(ComputerStatus.FAILED)
        assertThat(session.state.value.game.plies).hasSize(1)

        session.retryComputer()
        advanceTimeBy(3.seconds)
        assertThat(session.state.value.game.plies).hasSize(2)
    }

    @Test
    fun `pausing stops the search and resuming repeats it`() = runTest {
        val opponent = SlowOpponent()
        val session = session(computerGame(), opponent)
        session.resume()
        session.play("e2e4")
        advanceTimeBy(1.seconds)
        session.pause()
        advanceTimeBy(60.seconds)
        assertThat(session.state.value.game.plies).hasSize(1)

        session.resume()
        advanceTimeBy(3.seconds)
        assertThat(session.state.value.game.plies).hasSize(2)
        assertThat(opponent.asked).hasSize(2)
    }

    @Test
    fun `think time leaves out the time spent away`() = runTest {
        val session = session(twoPlayers, null)
        session.resume()
        advanceTimeBy(4.seconds)
        session.pause()
        advanceTimeBy(500.seconds)
        session.resume()
        advanceTimeBy(3.seconds)
        session.play("e2e4")
        assertThat(session.state.value.game.plies.single().thinkTimeMillis).isEqualTo(7_000)
    }

    @Test
    fun `two players alternate and undo one move at a time`() = runTest {
        val session = session(twoPlayers, null)
        session.resume()
        session.play("e2e4")
        session.play("e7e5")
        advanceUntilIdle()
        assertThat(session.state.value.game.plies).hasSize(2)
        session.undo()
        assertThat(session.state.value.game.sideToMove).isEqualTo(Side.BLACK)
    }

    @Test
    fun `a two-player session cannot be given an engine`() = runTest {
        assertThrows(IllegalArgumentException::class.java) { session(twoPlayers, SlowOpponent()) }
        assertThrows(IllegalArgumentException::class.java) { session(computerGame(), null) }
    }

    @Test
    fun `endings respect the mode`() = runTest {
        val versus = session(computerGame(), SlowOpponent())
        versus.agreeDraw()
        versus.resign(Side.BLACK) // The computer does not resign on request.
        versus.claimDraw()
        assertThat(versus.state.value.game.isOver).isFalse()
        versus.resign(Side.WHITE)
        assertThat(versus.state.value.game.result).isEqualTo(GameResult(Side.BLACK, EndReason.RESIGNATION))

        val local = session(twoPlayers, null)
        local.agreeDraw()
        assertThat(local.state.value.game.result).isEqualTo(GameResult(null, EndReason.AGREEMENT))
    }

    @Test
    fun `no search starts once the game is over`() = runTest {
        val opponent = SlowOpponent()
        val session = session(computerGame(), opponent, Game.new(Fen.parse("6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1")))
        session.resume()
        session.play("a1a8")
        advanceTimeBy(5.seconds)
        assertThat(session.state.value.game.result).isEqualTo(GameResult(Side.WHITE, EndReason.CHECKMATE))
        assertThat(opponent.asked).isEmpty()
    }

    @Test
    fun `PGN names the players and the level`() {
        val game = Game.new().play("e2e4").resign(Side.WHITE)
        val pgn = GameRecord("id", computerGame(), game, 0, 0).toPgn("2026.12.25")
        assertThat(pgn).contains("[White \"Player\"]")
        assertThat(pgn).contains("[Black \"Stockfish (level 1)\"]")
        assertThat(pgn).contains("[Termination \"resignation\"]")
        assertThat(pgn).endsWith("1. e4 0-1\n")
    }
}
