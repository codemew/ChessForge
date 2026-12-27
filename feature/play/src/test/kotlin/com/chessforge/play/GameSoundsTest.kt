package com.chessforge.play

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.chessforge.analysis.CoachState
import com.chessforge.chess.Side
import com.chessforge.design.ChessForgeTheme
import com.chessforge.sound.Sound
import com.chessforge.sound.WithSounds
import com.google.common.truth.Truth.assertThat
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h900dp-mdpi")
class GameSoundsTest {

    @get:Rule val compose = createComposeRule()

    private val heard = mutableListOf<Sound>()
    private var ui by mutableStateOf(TestGames.ui())

    private fun show(first: GameUiState) {
        ui = first
        compose.setContent { ChessForgeTheme { WithSounds({ heard += it }) { GameScreen(ui, NoActions()) } } }
        pass()
    }

    private fun pass() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2000)
    }

    private fun next(state: GameUiState): List<Sound> {
        heard.clear()
        ui = state
        pass()
        return heard.toList()
    }

    private val moves = TestGames.game("e4 e5 Nf3 Nc6")

    @Test
    fun `a new game is announced`() {
        show(TestGames.ui())
        assertThat(heard).containsExactly(Sound.START)
    }

    @Test
    fun `a game that is taken up again starts in silence`() {
        show(TestGames.ui(moves))
        assertThat(heard).isEmpty()
    }

    @Test
    fun `whoever wins hears it, and so does whoever loses`() {
        show(TestGames.ui(moves))
        assertThat(next(TestGames.ui(moves.resign(Side.BLACK)))).containsExactly(Sound.WON)
        next(TestGames.ui(moves))
        assertThat(next(TestGames.ui(moves.resign(Side.WHITE)))).containsExactly(Sound.LOST)
        next(TestGames.ui(moves))
        assertThat(next(TestGames.ui(moves.agreeDraw()))).containsExactly(Sound.DRAWN)
        // Between two people somebody has won, whoever it was.
        next(TestGames.ui(moves, TestGames.local()))
        assertThat(next(TestGames.ui(moves.resign(Side.WHITE), TestGames.local()))).containsExactly(Sound.WON)
    }

    @Test
    fun `mate is heard on the board before it is celebrated`() {
        val before = TestGames.opera.run { upTo(plies.size - 1) }
        show(TestGames.ui(before))
        assertThat(next(TestGames.ui(TestGames.opera))).containsExactly(Sound.MATE, Sound.WON).inOrder()
    }

    @Test
    fun `the coach is heard once for what he has to say, however much more he tells`() {
        val warned = TestGames.warning(1)
        show(warned.copy(coach = CoachState.Silent))
        heard.clear()
        // Hm? How bad it is, the player is to find out.
        assertThat(next(warned)).containsExactly(Sound.CAREFUL)
        assertThat(next(TestGames.warning(2))).isEmpty()
        assertThat(next(TestGames.warning(3))).isEmpty()

        next(TestGames.hint(1).copy(coach = CoachState.Silent))
        assertThat(next(TestGames.hint(1))).containsExactly(Sound.HINT)
    }

    @Test
    fun `whoever leafs through a game hears the pieces, and where it went wrong`() {
        show(TestGames.review(at = 17))
        heard.clear()
        // 9…b5 was a mistake, and 10. Nxb5 is not remarked upon.
        assertThat(next(TestGames.review(at = 18))).containsExactly(Sound.MOVE, Sound.WRONG).inOrder()
        assertThat(next(TestGames.review(at = 19))).containsExactly(Sound.CAPTURE)
        assertThat(next(TestGames.review(at = 18))).containsExactly(Sound.UNDO, Sound.WRONG).inOrder()
    }

    @Test
    fun `a clock warns once and counts the last seconds`() {
        val moments = (30_000 downTo 0 step 100).map { it.milliseconds }
        val said = moments.zipWithNext { before, now -> clockSound(before, now) }.filterNotNull()
        assertThat(said.first()).isEqualTo(Sound.HURRY)
        assertThat(said.count { it == Sound.HURRY }).isEqualTo(1)
        assertThat(said.count { it == Sound.TICK }).isEqualTo(10)
        // An increment that lifts the clock over the line again earns another warning, and a jump over several seconds one tick.
        assertThat(clockSound(21.seconds, 19.seconds)).isEqualTo(Sound.HURRY)
        assertThat(clockSound(9.seconds, 6.seconds)).isEqualTo(Sound.TICK)
        assertThat(clockSound(25.seconds, 24.seconds)).isNull()
    }
}
