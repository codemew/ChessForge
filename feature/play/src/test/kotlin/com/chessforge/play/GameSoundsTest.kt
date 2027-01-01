package com.chessforge.play

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chessforge.analysis.CoachState
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.design.ChessForgeTheme
import com.chessforge.game.Coaching
import com.chessforge.game.GameMode
import com.chessforge.sound.Call
import com.chessforge.sound.LocalTalking
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounds
import com.chessforge.sound.Talking
import com.chessforge.sound.WithSounds
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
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
    private val said = mutableListOf<Call>()
    private val sounds = object : Sounds {
        override fun play(sound: Sound) { heard += sound }
        override fun call(call: Call) { said += call }
        override fun say(words: String, before: Call?, after: Call?): Boolean = talks.also { if (it) spoken += words }
        override fun hush() { hushed++ }
    }
    private var talks by mutableStateOf(false)
    private var isHeard by mutableStateOf(true)
    private val spoken = mutableListOf<String>()
    private var hushed = 0
    private var ui by mutableStateOf(TestGames.ui())

    private fun show(first: GameUiState) {
        ui = first
        compose.setContent {
            val talking = if (isHeard) Talking(talks) { talks = it } else null
            CompositionLocalProvider(LocalTalking provides talking) { ChessForgeTheme { WithSounds(sounds) { GameScreen(ui, NoActions()) } } }
        }
        pass()
    }

    private fun pass() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2000)
    }

    private fun next(state: GameUiState): List<Sound> {
        heard.clear()
        said.clear()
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
    fun `he says what is on his card, and how the game has ended, but nothing where he is not wanted`() {
        talks = true
        val warned = TestGames.warning(1)
        show(warned.copy(coach = CoachState.Silent))
        spoken.clear()
        next(warned)
        val words = spoken.single()
        compose.onAllNodes(hasText(words.substringBefore('.').substringBefore('?').substringBefore('!'), substring = true)).fetchSemanticsNodes().let { assertThat(it).isNotEmpty() }
        // Only after the fanfare.
        next(warned.copy(coach = CoachState.Silent))
        next(TestGames.ui(moves.resign(Side.BLACK), warned.mode))
        pass()
        assertThat(spoken.last()).startsWith("You won")
        // Two people have no professor, whatever happens.
        spoken.clear()
        next(TestGames.ui(moves, TestGames.local()))
        next(TestGames.ui(moves.resign(Side.WHITE), TestGames.local()))
        assertThat(spoken).isEmpty()
    }

    @Test
    fun `the menu of a game switches between his words and his hoots, where there is a professor to be heard`() {
        talks = true
        val coached = TestGames.warning(1).copy(coach = CoachState.Silent)
        show(coached)
        fun menu() = compose.onNodeWithContentDescription("More actions").performClick()
        menu()
        hushed = 0
        compose.onNodeWithText("Let Hoot only hoot").performClick()
        assertThat(talks).isFalse()
        // Also in the middle of a sentence.
        assertThat(hushed).isEqualTo(1)
        menu()
        compose.onNodeWithText("Let Hoot talk").performClick()
        assertThat(talks).isTrue()
        for (quiet in listOf<() -> Unit>({ ui = TestGames.ui(moves, TestGames.local()) }, { ui = coached; isHeard = false })) {
            quiet()
            compose.waitForIdle()
            menu()
            compose.onNodeWithText("Turn the board").assertExists()
            compose.onNodeWithText("Let Hoot only hoot").assertDoesNotExist()
            compose.onNodeWithText("Let Hoot talk").assertDoesNotExist()
            compose.onNodeWithText("Turn the board").performClick()
        }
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

    /** What Hoot says about the last of these moves, when White is the player's side. */
    private fun saidAbout(san: String, coaching: Coaching): List<Call> {
        val mode = TestGames.computer.copy(coaching = coaching)
        val game = TestGames.game(san)
        next(TestGames.ui(game.run { upTo(plies.size - 1) }, mode))
        next(TestGames.ui(game, mode))
        return said.toList()
    }

    @Test
    fun `at the usual level he has a call for every move of the player's own, and for the other side's only if it moves him`() {
        show(TestGames.ui(moves))
        val quiet = "e4 e5 Nf3 Nc6 Bc4 Bc5"
        val capture = "e4 e5 Nf3 Nc6 Nxe5 Nxe5"
        for (coaching in listOf(Coaching.LIVELY, Coaching.EVERYTHING)) assertWithMessage("$coaching").that(saidAbout("e4 e5 Nf3 Nc6 Bc4", coaching)).hasSize(1)
        assertThat(saidAbout(quiet, Coaching.LIVELY)).isEmpty()
        assertThat(saidAbout(quiet, Coaching.EVERYTHING)).hasSize(1)
        assertThat(saidAbout(capture, Coaching.LIVELY)).isNotEmpty()
        assertThat(saidAbout(capture, Coaching.MISTAKES)).isNotEmpty()
        assertThat(saidAbout(quiet, Coaching.MISTAKES)).isEmpty()
        // Whoever only wants to ask, or has sent him to sleep, is left alone.
        for (coaching in listOf(Coaching.HINTS, Coaching.OFF)) assertWithMessage("$coaching").that(saidAbout(capture, coaching)).isEmpty()
    }

    @Test
    fun `he is not heard where he is not seen`() {
        show(TestGames.ui(moves, TestGames.local()))
        next(TestGames.ui(TestGames.game("e4 e5 Nf3 Nc6 Nxe5"), TestGames.local()))
        assertThat(said).isEmpty()
        next(TestGames.ui(moves, TestGames.timed))
        next(TestGames.ui(TestGames.game("e4 e5 Nf3 Nc6 Nxe5"), TestGames.timed))
        assertThat(said).isEmpty()
    }

    @Test
    fun `he greets, explains what is to be explained, and is glad or sorry at the end`() {
        val mode = TestGames.computer.copy(coaching = Coaching.LIVELY)
        show(TestGames.ui(mode = mode))
        assertThat(said).containsExactly(Call.WAVING)
        // The card has a pun, but nobody laughs aloud at a blunder.
        next(TestGames.warning(1))
        compose.mainClock.advanceTimeBy(6000)
        assertThat(said).containsExactly(Call.SHOCKED, Call.WORRIED).inOrder()
        next(TestGames.warning(2))
        assertThat(said).isNotEmpty()
        next(TestGames.hint(1))
        assertThat(said).contains(Call.CURIOUS)

        next(TestGames.ui(moves, mode))
        next(TestGames.ui(moves.resign(Side.BLACK), mode))
        compose.mainClock.advanceTimeBy(3000)
        assertThat(said).contains(Call.CELEBRATING)
        next(TestGames.ui(moves, mode))
        next(TestGames.ui(moves.resign(Side.WHITE), mode))
        compose.mainClock.advanceTimeBy(4000)
        assertThat(said).containsAtLeast(Call.SAD, Call.COMFORTING).inOrder()
    }

    /** What has been heard and said [millis] after White's knight has been taken on e5. */
    private fun afterTheLoss(mode: GameMode, millis: Long): Pair<List<Sound>, List<Call>> {
        val game = TestGames.game("e4 e5 Nf3 Nc6 Nxe5 Nxe5")
        next(TestGames.ui(game.run { upTo(plies.size - 1) }, mode))
        heard.clear()
        said.clear()
        ui = TestGames.ui(game, mode)
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(millis)
        return (heard.toList() to said.toList()).also { pass() }
    }

    @Test
    fun `Hoot says ouch when the piece is gone and not before, and with a clock nothing takes longer`() {
        val lively = TestGames.computer.copy(coaching = Coaching.LIVELY)
        show(TestGames.ui(moves, lively))
        compose.mainClock.autoAdvance = false
        // A knight leaps, and lands after 0.85 seconds.
        val (early, tooSoon) = afterTheLoss(lively, 780)
        assertThat(early).doesNotContain(Sound.CAPTURE)
        assertThat(tooSoon).isEmpty()
        val (later, ouch) = afterTheLoss(lively, 1_500)
        assertThat(later).contains(Sound.CAPTURE)
        assertThat(ouch).isNotEmpty()
        assertThat(afterTheLoss(TestGames.timed, 400).first).containsExactly(Sound.CAPTURE)
    }

    @Test
    fun `the end of a game waits until the last piece has been taken`() {
        // Black mates by taking on f2.
        val before = TestGames.game("e4 e5 Nc3 Bc5 Nd5 Qf6 b3")
        val mate = before.play(San.parse(before.position, "Qxf2#")!!)
        assertThat(mate.isOver).isTrue()
        show(TestGames.ui(before))
        compose.mainClock.autoAdvance = false
        fun isTold(millis: Long): Boolean {
            compose.waitForIdle()
            compose.mainClock.advanceTimeBy(millis)
            compose.waitForIdle()
            return compose.onAllNodes(hasTestTag("result")).fetchSemanticsNodes().isNotEmpty()
        }
        ui = TestGames.ui(mate)
        assertThat(isTold(1_400)).isFalse()
        assertThat(isTold(1_200)).isTrue()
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

    @Test
    fun `a clock is drawn once a second, and only in a hurry more often`() {
        var left = 125.3.seconds
        var drawn = 0
        val shown = mutableListOf(clockText(left))
        while (left > 21.seconds) {
            left -= untilItChanges(left).milliseconds
            shown += clockText(left)
            drawn++
        }
        assertThat(drawn).isAtMost(106)
        // Not one second is left out.
        assertThat(shown.distinct()).hasSize(shown.size)
        assertThat(untilItChanges(15.seconds)).isEqualTo(100)
    }
}
