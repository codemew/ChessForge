package com.chessforge.board

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MouseButton
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.ChessForgeTheme
import com.chessforge.sound.Sound
import com.chessforge.sound.WithSounds
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class MoveSoundTest {

    @get:Rule val compose = createComposeRule()

    private val heard = mutableListOf<Sound>()
    private var position by mutableStateOf(Position.START)
    private var last by mutableStateOf<Move?>(null)
    private var seen by mutableStateOf<Map<Square, Piece>?>(null)

    private fun after(vararg san: String, start: Position = Position.START) = san.fold(start) { now, text -> now.play(checkNotNull(San.parse(now, text)) { text }) }

    /** What the last of these moves sounds like to somebody who plays White. */
    private fun sound(vararg san: String, start: Position = Position.START, isSeen: Boolean = true): Sound? {
        val before = after(*san.dropLast(1).toTypedArray(), start = start)
        val move = San.parse(before, san.last())!!
        return soundOf(before, before.play(move), move, Side.WHITE, isSeen)
    }

    @Test
    fun `every kind of move has its own sound`() {
        assertThat(sound("e4")).isEqualTo(Sound.MOVE)
        assertThat(sound("e4", "e5")).isEqualTo(Sound.ANSWER)
        assertThat(sound("e4", "d5", "exd5")).isEqualTo(Sound.CAPTURE)
        assertThat(sound("e4", "a6", "e5", "d5", "exd6")).isEqualTo(Sound.CAPTURE)
        assertThat(sound("e4", "e5", "Nf3", "Nc6", "Bc4", "Bc5", "O-O")).isEqualTo(Sound.CASTLE)
        assertThat(sound("e4", "f5", "Qh5+")).isEqualTo(Sound.CHECK)
        assertThat(sound("f3", "e5", "g4", "Qh4#")).isEqualTo(Sound.MATE)
        assertThat(sound("a8=Q", start = Fen.parse("8/P6k/8/8/8/8/8/K7 w - - 0 1"))).isEqualTo(Sound.PROMOTE)
    }

    @Test
    fun `a board that is not seen gives nothing away`() {
        assertThat(sound("e4", "d5", "exd5", isSeen = false)).isEqualTo(Sound.MOVE)
        assertThat(sound("f3", "e5", "g4", "Qh4#", isSeen = false)).isEqualTo(Sound.ANSWER)
    }

    @Test
    fun `the way back, a new position and a piece that is put down sound different from a move`() {
        val castled = after("e4", "e5", "Nf3", "Nc6", "Bc4", "Bc5", "O-O")
        val two = after("e4", "e5", "Nf3", "Nc6", "Bc4")
        fun change(from: Position, to: Position, move: Move? = null) = soundOf(from, to, move, Side.WHITE)
        assertThat(change(castled, after("e4", "e5", "Nf3", "Nc6", "Bc4", "Bc5"))).isEqualTo(Sound.UNDO)
        assertThat(change(castled, two, Move.parseUci("f1c4"))).isEqualTo(Sound.UNDO)
        assertThat(change(castled, Position.START)).isEqualTo(Sound.SETUP)
        assertThat(change(Position.START, castled, Move.parseUci("e1g1"))).isEqualTo(Sound.SETUP)
        assertThat(change(Fen.parse("7k/8/8/8/8/8/8/K7 w - - 0 1"), Fen.parse("7k/8/8/3Q4/8/8/8/K7 w - - 0 1"))).isEqualTo(Sound.MOVE)
        assertThat(change(castled, castled)).isNull()
    }

    private fun show() = compose.setContent {
        ChessForgeTheme {
            WithSounds({ heard += it }) {
                Chessboard(position, Side.WHITE, Modifier.size(320.dp), BoardStyle(isTilted = false), last, interactive = true, seen = seen) { move ->
                    last = move
                    position = position.play(move)
                }
            }
        }
    }

    private fun board() = compose.onNodeWithTag("board")
    private fun center(name: String): Offset =
        compose.onNodeWithTag("square:$name", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center - board().fetchSemanticsNode().boundsInRoot.topLeft

    private fun tap(name: String) = center(name).let { point -> board().performTouchInput { click(point) } }
    private fun drag(from: String, to: String) = (center(from) to center(to)).let { (start, end) ->
        board().performTouchInput {
            down(start)
            moveTo(end)
            up()
        }
    }

    /** Lets time pass while the clock stands still otherwise. */
    private fun pass(millis: Long) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(millis)
    }

    private fun news(): List<Sound> = heard.toList().also { heard.clear() }

    @Test
    fun `a piece is heard when it arrives, and one that is dropped has arrived`() {
        show()
        compose.waitForIdle()
        assertThat(news()).isEmpty()
        compose.mainClock.autoAdvance = false
        tap("g1")
        tap("f3")
        pass(50)
        assertThat(news()).containsExactly(Sound.LIFT)
        pass(250)
        assertThat(news()).containsExactly(Sound.MOVE)
        compose.mainClock.autoAdvance = true

        // The far side answers, without a hand on the board.
        last = San.parse(position, "d5")
        position = position.play(last!!)
        compose.waitForIdle()
        assertThat(news()).containsExactly(Sound.ANSWER)

        compose.mainClock.autoAdvance = false
        drag("e2", "e4")
        pass(40)
        assertThat(news()).containsExactly(Sound.LIFT, Sound.MOVE).inOrder()
    }

    @Test
    fun `a piece cannot go everywhere, whether it is dropped there or sent by the keyboard`() {
        show()
        drag("e2", "e6")
        assertThat(news()).containsExactly(Sound.LIFT, Sound.IMPOSSIBLE).inOrder()
        board().requestFocus()
        fun press(keys: List<Key>) = board().performKeyInput { keys.forEach(::pressKey) }
        // The keyboard begins on e4, and the pawn is still chosen.
        press(listOf(Key.DirectionUp, Key.DirectionUp, Key.Enter))
        assertThat(news()).containsExactly(Sound.IMPOSSIBLE)
        press(List(4) { Key.DirectionDown } + Key.Enter)
        assertThat(news()).containsExactly(Sound.LIFT)
        // Putting it back where it was is no mistake.
        drag("e2", "e2")
        assertThat(news()).isEmpty()
        assertThat(position).isEqualTo(Position.START)
    }

    @Test
    fun `an arrow scratches like chalk, and nothing is heard of what happens on a hidden board but the wood`() {
        show()
        val (from, to) = center("d3") to center("d5")
        board().performMouseInput {
            moveTo(from)
            press(MouseButton.Secondary)
            moveTo(to)
            release(MouseButton.Secondary)
        }
        assertThat(news()).containsExactly(Sound.MARK)

        position = after("e4", "d5")
        compose.waitForIdle()
        seen = emptyMap()
        compose.waitForIdle()
        news()
        last = San.parse(position, "exd5")
        position = position.play(last!!)
        compose.waitForIdle()
        assertThat(news()).containsExactly(Sound.MOVE)
    }
}
