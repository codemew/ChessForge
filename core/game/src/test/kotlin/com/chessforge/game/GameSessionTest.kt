package com.chessforge.game

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.engine.EngineException
import com.google.common.truth.Truth.assertThat
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameSessionTest {

    private val saved = mutableListOf<GameRecord>()

    /** Plays the first legal move after two seconds, noting every position it was asked about. */
    private class SlowOpponent : ComputerOpponent {
        val asked = mutableListOf<String>()
        val answered = mutableListOf<String>()
        var failures = 0

        override suspend fun decide(game: Game, mode: GameMode.VersusComputer): ComputerDecision {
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

    private val blitz = twoPlayers.copy(timeControl = TimeControl(3, 2))

    @Test
    fun `the first move starts the clocks and every later one is paid for`() = runTest {
        val session = session(blitz, null)
        session.resume()
        advanceTimeBy(100.seconds)
        assertThat(session.state.value.timeLeft(Side.WHITE)).isEqualTo(180.seconds)

        session.play("e2e4")
        advanceTimeBy(10.seconds)
        assertThat(session.state.value.runningClock).isEqualTo(Side.BLACK)
        assertThat(session.state.value.timeLeft(Side.BLACK)).isEqualTo(170.seconds)
        session.play("e7e5")
        advanceTimeBy(5.seconds)
        assertThat(session.state.value.timeLeft(Side.BLACK)).isEqualTo(172.seconds)
        assertThat(session.state.value.timeLeft(Side.WHITE)).isEqualTo(175.seconds)
        assertThat(session.state.value.canUndo).isFalse()
    }

    @Test
    fun `leaving stops the clock without giving time back`() = runTest {
        val session = session(blitz, null)
        session.resume()
        session.play("e2e4")
        advanceTimeBy(30.seconds)
        session.pause()
        assertThat(saved.last().turnMillis).isEqualTo(30_000)
        advanceTimeBy(1_000.seconds)
        assertThat(session.state.value.timeLeft(Side.BLACK)).isEqualTo(150.seconds)

        val later = GameSession(saved.last(), null, { saved += it }, backgroundScope, { 0 }, testScheduler.timeSource)
        later.resume()
        advanceTimeBy(10.seconds)
        assertThat(later.state.value.timeLeft(Side.BLACK)).isEqualTo(140.seconds)
        later.play("e7e5")
        assertThat(later.state.value.game.plies.last().thinkTimeMillis).isEqualTo(40_000)
        assertThat(saved.last().turnMillis).isEqualTo(0)
    }

    @Test
    fun `whoever runs out of time loses`() = runTest {
        val session = session(blitz, null)
        session.resume()
        session.play("e2e4")
        advanceTimeBy(179.seconds)
        assertThat(session.state.value.game.isOver).isFalse()
        advanceTimeBy(2.seconds)
        assertThat(session.state.value.game.result).isEqualTo(GameResult(Side.WHITE, EndReason.TIME))
        assertThat(session.state.value.timeLeft(Side.BLACK)).isEqualTo(0.seconds)
        assertThat(saved.last().game.isOver).isTrue()
    }

    @Test
    fun `a lone king cannot win on time`() = runTest {
        val game = Game.new(Fen.parse("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1"))
        val session = session(blitz, null, game)
        session.resume()
        session.play("e2e4")
        session.play("e8e7")
        advanceTimeBy(200.seconds)
        assertThat(session.state.value.game.result).isEqualTo(GameResult(null, EndReason.TIME))
    }

    @Test
    fun `a game without clocks never runs out of time`() = runTest {
        val session = session(twoPlayers, null)
        session.resume()
        session.play("e2e4")
        advanceTimeBy(100_000.seconds)
        assertThat(session.state.value.game.isOver).isFalse()
        assertThat(session.state.value.timeLeft(Side.BLACK)).isNull()
    }

    private val rapid = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_5, takebacksAllowed = false, timeControl = TimeControl(3, 2))

    @Test
    fun `the computer has a clock too`() = runTest {
        val session = session(rapid, SlowOpponent())
        session.resume()
        session.play("e2e4")
        advanceTimeBy(1.seconds)
        assertThat(session.state.value.runningClock).isEqualTo(Side.BLACK)
        assertThat(session.state.value.timeLeft(Side.BLACK)).isEqualTo(179.seconds)
        advanceTimeBy(1.seconds)
        testScheduler.runCurrent()
        // Two seconds for the move, and two more to go on with.
        assertThat(session.state.value.timeLeft(Side.BLACK)).isEqualTo(180.seconds)
        advanceTimeBy(181.seconds)
        assertThat(session.state.value.game.result).isEqualTo(GameResult(Side.BLACK, EndReason.TIME))
        // Without a clock nobody measures the computer.
        val slow = session(computerGame(), SlowOpponent())
        slow.resume()
        slow.play("e2e4")
        advanceTimeBy(3.seconds)
        assertThat(slow.state.value.game.plies.last().thinkTimeMillis).isNull()
    }

    @Test
    fun `with a clock there are no take-backs`() {
        assertThrows(IllegalArgumentException::class.java) { rapid.copy(takebacksAllowed = true) }
    }

    /** Thinks for two seconds about every offer. */
    private class Negotiator(var agrees: Boolean, private val plays: ComputerOpponent = SlowOpponent()) : ComputerOpponent by plays {
        var fails = false
        var asked = 0
        override suspend fun acceptsDraw(game: Game, mode: GameMode.VersusComputer): Boolean {
            asked++
            delay(2.seconds)
            if (fails) throw EngineException("crashed")
            return agrees
        }
    }

    @Test
    fun `the computer thinks about an offer and agrees`() = runTest {
        val session = session(computerGame(), Negotiator(agrees = true))
        session.resume()
        assertThat(session.state.value.canOfferDraw).isFalse()
        session.play("e2e4")
        session.offerDraw()
        assertThat(session.state.value.offer).isNull()
        advanceTimeBy(3.seconds)
        session.offerDraw()
        assertThat(session.state.value.offer).isEqualTo(DrawOffer(2))
        assertThat(session.state.value.game.isOver).isFalse()
        advanceTimeBy(3.seconds)
        assertThat(session.state.value.game.result).isEqualTo(GameResult(null, EndReason.AGREEMENT))
    }

    @Test
    fun `after a no it is not asked again for five moves`() = runTest {
        val opponent = Negotiator(agrees = false)
        val session = session(computerGame(), opponent)
        session.resume()
        fun move() {
            session.play(session.state.value.game.position.legalMoves.first())
            advanceTimeBy(3.seconds)
        }
        move()
        session.offerDraw()
        advanceTimeBy(3.seconds)
        assertThat(session.state.value.offer).isEqualTo(DrawOffer(2, isDeclined = true))
        repeat(4) {
            assertThat(session.state.value.canOfferDraw).isFalse()
            session.offerDraw()
            move()
        }
        assertThat(opponent.asked).isEqualTo(1)
        move()
        assertThat(session.state.value.canOfferDraw).isTrue()
    }

    @Test
    fun `whoever moves on has taken the offer back`() = runTest {
        val opponent = Negotiator(agrees = true)
        val session = session(computerGame(), opponent)
        session.resume()
        session.play("e2e4")
        advanceTimeBy(3.seconds)
        session.offerDraw()
        session.play("d2d4")
        advanceTimeBy(10.seconds)
        assertThat(session.state.value.game.isOver).isFalse()
        assertThat(session.state.value.offer).isNull()
        // Nor does anybody answer while the player is away, or when the engine has stopped.
        session.offerDraw()
        session.pause()
        advanceTimeBy(10.seconds)
        assertThat(session.state.value.offer).isNull()
        session.resume()
        opponent.fails = true
        session.offerDraw()
        advanceTimeBy(3.seconds)
        assertThat(session.state.value.offer).isNull()
        assertThat(session.state.value.canOfferDraw).isTrue()
    }

    @Test
    fun `the computer may give up`() = runTest {
        val session = session(computerGame(), ComputerOpponent { _, _ -> ComputerDecision.Resign })
        session.resume()
        session.play("e2e4")
        advanceTimeBy(1.seconds)
        assertThat(session.state.value.game.result).isEqualTo(GameResult(Side.WHITE, EndReason.RESIGNATION))
    }

    @Test
    fun `a game that is written down keeps its moves, can be put right, and is described when it is over`() = runTest {
        val session = session(GameMode.Imported("", "", side = null, title = ""), opponent = null)
        session.resume()
        advanceTimeBy(5.seconds)
        for (uci in listOf("f2f3", "e7e5", "g2g4", "d8h4")) assertThat(session.play(uci)).isTrue()
        // When a move was written down says nothing about how long somebody thought.
        assertThat(session.state.value.game.plies.mapNotNull { it.thinkTimeMillis }).isEmpty()
        // That was mate by a slip of the finger.
        assertThat(session.state.value.game.isOver).isTrue()
        session.undo()
        assertThat(session.state.value.game.isOver).isFalse()
        session.play("b8c6")

        val details = GameDetails("Club evening", "", "Ben", Side.WHITE, playedAtMillis = 42, GameResult(Side.BLACK, EndReason.NOT_TOLD))
        session.describe(details)
        val record = saved.last()
        assertThat(record.mode).isEqualTo(GameMode.Imported("", "Ben", Side.WHITE, "Club evening"))
        assertThat(record.game.result).isEqualTo(details.result)
        assertThat(record.startedAtMillis).isEqualTo(42)
        assertThat(record.toPgn("2026.12.31", you = "Me")).contains("[Event \"Club evening\"]\n[Site \"?\"]\n[Date \"2026.12.31\"]\n[Round \"-\"]\n[White \"Me\"]\n[Black \"Ben\"]\n[Result \"0-1\"]")
        // Finished too early.
        session.describe(details.copy(result = null))
        assertThat(session.state.value.acceptsMoves).isTrue()
    }

    @Test
    fun `a game from a file is neither taken back nor described anew`() = runTest {
        val mate = listOf("f2f3", "e7e5", "g2g4", "d8h4").fold(Game.new()) { game, uci -> game.play(Move.parseUci(uci)) }
        val session = session(GameMode.Imported("Ann", "Ben", side = null), opponent = null, mate)
        assertThat(session.state.value.canUndo).isFalse()
        session.describe(GameDetails("Mine", "", "", Side.WHITE, 0, null))
        assertThat(saved).isEmpty()
    }
}
