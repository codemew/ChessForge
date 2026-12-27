package com.chessforge.board

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.ChessForgeTheme
import com.chessforge.sound.Sound
import com.chessforge.sound.WithSounds
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.abs
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** What it looks and sounds like when the other side takes a piece. */
@RunWith(RobolectricTestRunner::class)
class CaptureSceneTest {

    @get:Rule val compose = createComposeRule()

    private val geometry = BoardGeometry(40, Side.WHITE)

    private fun capture(before: Position, move: Move) =
        Capture(before.pieceAt(move.from)!!, move.from, move.to, before.pieceAt(move.to)!!, move.to, geometry)

    @Test
    fun `every scene begins with both pieces in their places and ends with one of them on the other's`() {
        for (show in CaptureShow.entries) for ((before, move) in LOSSES) {
            val capture = capture(before, move)
            fun actor(seconds: Float, isAttacker: Boolean) = capture.at(seconds, show).actors.single { (it.piece == capture.attacker) == isAttacker }
            val what = assertWithMessage("$show ${move.uci}")
            what.that((actor(0f, true).at - geometry.center(move.from)).getDistance()).isLessThan(0.5f)
            what.that((actor(0f, false).at - geometry.center(move.to)).getDistance()).isLessThan(0.5f)
            what.that(actor(0f, false).alpha).isEqualTo(1f)
            what.that((actor(CAPTURE_SECONDS, true).at - geometry.center(move.to)).getDistance()).isLessThan(0.5f)
            what.that(actor(CAPTURE_SECONDS, true).run { listOf(lift, turn, scale - 1) }.maxOf { abs(it) }).isLessThan(0.01f)
            what.that(actor(CAPTURE_SECONDS, false).alpha).isEqualTo(0f)
            // Whoever looks up half a second late still sees everything there is to see.
            what.that(actor(0.4f, false).alpha).isEqualTo(1f)
            what.that(actor(show.landsAt - 0.05f, false).alpha).isEqualTo(1f)
            val end = capture.at(CAPTURE_SECONDS, show)
            what.that(end.dim).isEqualTo(0f)
            what.that(end.sparks + end.circles.filter { it.color.alpha > 0 } + listOfNotNull(end.arrow)).isEmpty()
            what.that(end.lights.values.maxOfOrNull { it.alpha } ?: 0f).isEqualTo(0f)
        }
    }

    @Test
    fun `left to itself the board picks a scene that fits, and uses all of them`() {
        fun picked(attacker: PieceType, from: String, to: String, victim: PieceType) = CaptureStyle.AUTOMATIC.showFor(attacker, Square.parse(from), Square.parse(to), victim)
        assertThat(picked(PieceType.PAWN, "d5", "e4", PieceType.QUEEN)).isEqualTo(CaptureShow.CARRIED_OFF)
        assertThat(picked(PieceType.BISHOP, "b7", "h1", PieceType.ROOK)).isEqualTo(CaptureShow.CARRIED_OFF)
        assertThat(picked(PieceType.KNIGHT, "f6", "e4", PieceType.PAWN)).isEqualTo(CaptureShow.LEAP)
        assertThat(picked(PieceType.PAWN, "d5", "e4", PieceType.KNIGHT)).isEqualTo(CaptureShow.DUEL)
        assertThat(picked(PieceType.BISHOP, "f8", "b4", PieceType.PAWN)).isEqualTo(CaptureShow.ARROW)
        assertThat(picked(PieceType.QUEEN, "d8", "d5", PieceType.PAWN)).isEqualTo(CaptureShow.SPOTLIGHT)
        // The examples in the settings show every one of them.
        assertThat(LOSSES.map { (before, move) -> picked(before.pieceAt(move.from)!!.type, "${move.from}", "${move.to}", before.pieceAt(move.to)!!.type) }).containsExactlyElementsIn(CaptureShow.entries)
        for ((before, move) in LOSSES) assertWithMessage(move.uci).that(before.isLegal(move)).isTrue()
        for (style in CaptureStyle.entries - CaptureStyle.AUTOMATIC - CaptureStyle.QUICK) {
            assertThat(style.showFor(PieceType.PAWN, Square.parse("d5"), Square.parse("e4"), PieceType.PAWN)!!.name).isEqualTo(style.name)
        }
    }

    private val heard = mutableListOf<Sound>()
    private var position by mutableStateOf(Position.START)
    private var last by mutableStateOf<Move?>(null)
    private var style by mutableStateOf(BoardStyle())
    private var near by mutableStateOf(Side.WHITE)
    private val played = mutableListOf<Move>()

    private fun show(moves: String) {
        put(moves)
        compose.setContent {
            ChessForgeTheme {
                WithSounds({ heard += it }) { Chessboard(position, near, Modifier.size(320.dp), style, last, interactive = true, showsLosses = true) { played += it } }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    private fun put(moves: String) {
        position = moves.split(' ').fold(Position.START) { now, san -> now.play(San.parse(now, san)!!) }
    }

    private fun play(san: String) {
        last = San.parse(position, san)
        position = position.play(last!!)
    }

    private fun pass(millis: Long) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(millis)
    }

    private fun news(): List<Sound> = heard.toList().also { heard.clear() }

    /** How long it takes until the board stops moving, in steps of a tenth of a second. */
    private fun stillAfter(): Int {
        fun look() = compose.onNodeWithTag("board").captureToImage().toPixelMap().run { buffer.contentHashCode() }
        val pictures = List(20) { pass(100); look() }
        return pictures.indexOfFirst { it == pictures.last() }
    }

    @Test
    fun `the other side's captures take their time, the player's own and everything else do not`() {
        show("e4 e5 Qh5 Nc6 Qxe5+")
        play("Nxe5")
        assertThat(stillAfter()).isIn(12..16)
        put("e4 d5")
        pass(1000)
        play("exd5")
        assertThat(stillAfter()).isLessThan(4)
        play("Nf6")
        assertThat(stillAfter()).isLessThan(4)
        // The same capture seen from the other side is the player's own.
        near = Side.BLACK
        put("e4 e5 Qh5 Nc6 Qxe5+")
        pass(1000)
        play("Nxe5")
        assertThat(stillAfter()).isLessThan(4)
        near = Side.WHITE
        put("e4 e5 Qh5 Nc6 Qxe5+")
        style = BoardStyle(captures = CaptureStyle.QUICK)
        pass(1000)
        play("Nxe5")
        assertThat(stillAfter()).isLessThan(4)
    }

    @Test
    fun `each scene has its sounds, and the piece is heard when it is taken`() {
        show("e4 e5 Qh5 Nc6 Qxe5+")
        fun soundsOf(show: CaptureShow): Pair<List<Sound>, List<Sound>> {
            put("e4 e5 Qh5 Nc6 Qxe5+")
            style = BoardStyle(captures = CaptureStyle.valueOf(show.name))
            pass(1000)
            news()
            play("Nxe5")
            pass((show.landsAt * 1000).toLong() - 60)
            val before = news()
            pass(1000)
            return before to news()
        }
        assertThat(soundsOf(CaptureShow.SPOTLIGHT)).isEqualTo(listOf(Sound.OFF) to listOf(Sound.CAPTURE, Sound.ON))
        assertThat(soundsOf(CaptureShow.LEAP)).isEqualTo(listOf(Sound.LIFT, Sound.LIFT) to listOf(Sound.CAPTURE))
        assertThat(soundsOf(CaptureShow.ARROW)).isEqualTo(listOf(Sound.MARK) to listOf(Sound.CAPTURE))
        assertThat(soundsOf(CaptureShow.DUEL)).isEqualTo(listOf(Sound.LIFT, Sound.LIFT) to listOf(Sound.CAPTURE))
        assertThat(soundsOf(CaptureShow.CARRIED_OFF)).isEqualTo(listOf(Sound.LIFT) to listOf(Sound.CAPTURE, Sound.UNDO))
    }

    @Test
    fun `whoever touches the board goes on at once, and still hears what has been taken`() {
        show("e4 e5 Qh5 Nc6 Qxe5+")
        play("Nxe5")
        pass(300)
        news()
        val board = compose.onNodeWithTag("board")
        fun center(name: String): Offset = compose.onNodeWithTag("square:$name", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center - board.fetchSemanticsNode().boundsInRoot.topLeft
        val (d2, d4) = center("d2") to center("d4")
        board.performTouchInput { click(d2) }
        pass(50)
        assertThat(news()).containsExactly(Sound.LIFT, Sound.CAPTURE)
        board.performTouchInput { click(d4) }
        pass(50)
        assertThat(played.map { it.uci }).containsExactly("d2d4")
    }

    @Test
    fun `the board says how long a loss takes, so that nobody speaks too early`() {
        val (before, move) = LOSSES.first()
        assertThat(BoardStyle().lossMillis(before, move)).isEqualTo(740)
        assertThat(BoardStyle(captures = CaptureStyle.QUICK).lossMillis(before, move)).isEqualTo(0)
        assertThat(BoardStyle(animateMoves = false).lossMillis(before, move)).isEqualTo(0)
        assertThat(BoardStyle().lossMillis(before, before.legalMoves.first { !before.isCapture(it) })).isEqualTo(0)
    }
}
