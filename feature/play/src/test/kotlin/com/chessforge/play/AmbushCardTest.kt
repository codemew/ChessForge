package com.chessforge.play

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.Strategy
import com.chessforge.analysis.Thought
import com.chessforge.analysis.Tip
import com.chessforge.design.ChessForgeTheme
import com.chessforge.game.Coaching
import com.chessforge.game.Game
import com.chessforge.knowledge.Ambush
import com.chessforge.knowledge.Ambushes
import com.chessforge.knowledge.Traps
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h900dp-mdpi")
class AmbushCardTest {

    @get:Rule val compose = createComposeRule()

    private val entry = Ambushes.load().choose("fork", 1200, emptyMap())
    private val mode = TestGames.computer.copy(humanSide = entry.side, coaching = Coaching.LIVELY, opening = entry.ambush.asOpening())
    private fun after(moves: Int) = entry.ambush.line.take(moves).fold(Game.new(entry.position), Game::play)

    /** Something the teacher finds worth saying in nearly every game. */
    private val smallTalk = CoachState.Talk(null, Thought.Advise(Tip(Strategy.BAD_BISHOP, listOf(entry.position.kingSquare(entry.side)))))

    @Test
    fun `what was lurking comes before all small talk`() {
        compose.setContent { ChessForgeTheme { GameScreen(TestGames.ui(after(2), mode).copy(coach = smallTalk), NoActions()) } }
        compose.onNodeWithText("That was the ambush").assertExists()
        assertThat(compose.onAllNodes(hasText("A bishop behind bars")).fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun `afterwards the teacher may talk again`() {
        // Another way at the first move, and three moves on.
        val later = (1..4).fold(Game.new(entry.position)) { now, _ -> now.play(now.position.legalMoves.first { it != entry.ambush.line.first() }) }
        compose.setContent { ChessForgeTheme { GameScreen(TestGames.ui(later, mode).copy(coach = smallTalk), NoActions()) } }
        compose.onNodeWithText("A bishop behind bars").assertExists()
    }

    @Test
    fun `an opening trap is announced once, and told when it snaps shut or is walked past`() {
        val trap = Ambush.of(Traps.load().find("legals-mate")!!)
        val side = trap.line.take(trap.slip).fold(Game.new(), Game::play).sideToMove
        fun stage(moves: List<com.chessforge.chess.Move>) = TestGames.ui(moves.fold(Game.new(), Game::play), mode.copy(humanSide = side, opening = trap.asOpening())).ambushStage
        assertThat(stage(emptyList())).isEqualTo(AmbushStage.LURKING)
        assertThat(stage(trap.line.take(4))).isNull()
        assertThat(stage(trap.line.take(trap.slip + 1))).isEqualTo(AmbushStage.SPRUNG)
        val before = trap.line.take(trap.slip)
        val other = before.fold(Game.new(), Game::play).position.legalMoves.first { it != trap.line[trap.slip] }
        assertThat(stage(before + other)).isEqualTo(AmbushStage.AVOIDED)
        // Whoever has left the way before has not met the trap.
        assertThat(stage(listOf(com.chessforge.chess.Move.parseUci("a2a3")) + com.chessforge.chess.Move.parseUci("a7a6"))).isNull()
        // Nobody explains anything to somebody who has sent the teacher to sleep.
        assertThat(TestGames.ui(after(2), mode.copy(coaching = Coaching.OFF)).ambushStage).isNull()
    }
}
