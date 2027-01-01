package com.chessforge.play

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onRoot
import com.chessforge.analysis.Cause
import com.chessforge.board.BoardPalette
import com.chessforge.board.BoardStyle
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Side
import com.chessforge.design.ChessForgeTheme
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerStatus
import com.chessforge.game.DrawOffer
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.Seating
import com.chessforge.game.Style
import com.chessforge.game.TimeControl
import com.chessforge.knowledge.OpeningNames
import com.chessforge.knowledge.Trap
import com.chessforge.knowledge.Traps
import com.chessforge.knowledge.Variations
import com.chessforge.play.TestGames.back
import com.chessforge.testing.Window
import com.chessforge.testing.Windows
import com.chessforge.testing.WindowsTest
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** Games and exercises in every window. */
abstract class PlayWindowsTest(window: Window) : WindowsTest(window) {

    override fun isLight(situation: String) = situation == "middlegame" || situation.startsWith("hint") || situation.startsWith("review")

    override fun isPictured(situation: String) =
        situation in PICTURED || situation.startsWith("famous") || situation.startsWith("against") || situation.startsWith("draw") || situation.startsWith("talk") && !situation.endsWith("text") && !situation.endsWith("board")

    protected fun visit(situations: Map<String, GameUiState>) {
        var ui by mutableStateOf(situations.values.first())
        visit(situations, { ui = it }) { GameScreen(ui, NoActions(), hinge = window.hinge) }
    }

    protected fun practise(situations: Map<String, PracticeUi>) {
        var ui by mutableStateOf(situations.values.first())
        visit(situations, { ui = it }) { PracticeScreen(PracticeState.Ready(ui), NoPracticeActions, hinge = window.hinge) }
    }

    /** Plays the last moves of a game and waits for what is said about the result. */
    protected fun end(name: String, mode: GameMode, before: Game, after: Game, trap: Trap? = null) {
        var ui by mutableStateOf(TestGames.ui(before, mode))
        compose.setContent {
            CompositionLocalProvider(LocalBoardStyle provides BoardStyle(isTilted = true, varied = BoardPalette.Varied)) {
                ChessForgeTheme(darkTheme = name != "won") { GameScreen(ui, NoActions(), hinge = window.hinge) }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        ui = TestGames.ui(after, mode).copy(trap = trap)
        // The picture shows the last frame that was really drawn, so time passes in steps.
        repeat(12) {
            compose.mainClock.advanceTimeBy(200)
            compose.waitForIdle()
        }
        screenshot("result, $name")
        compose.mainClock.advanceTimeBy(5_000)
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val buttons = compose.onAllNodes(hasClickAction() and hasAnyAncestor(hasTestTag("result"))).fetchSemanticsNodes()
        assertWithMessage("${window.name}, $name: buttons").that(buttons.size).isAtLeast(3)
        for (button in buttons) {
            val bounds = button.unclippedBounds()
            assertWithMessage("${window.name}, $name: ${button.label()} at $bounds").that(bounds.left >= 0 && bounds.right <= root.right).isTrue()
            assertWithMessage("${window.name}, $name: ${button.label()} is large enough").that(bounds.minSide()).isAtLeast(47.9f * compose.density.density)
        }
    }

    private companion object {
        val PICTURED = setOf(
            "start", "middlegame", "finished", "face to face", "two players", "greeting",
            "hint 1", "hint 2", "hint 3", "warning 2", "review", "review of a mistake", "practice", "practice, solved",
            "their turn", "your turn", "asleep", "aim", "their turn with large text",
            "middlegame on a flat board", "review of a mistake on a flat board", "hint 3 with large text", "warning 1 with large text",
        )
    }
}

// Several classes rather than several tests, and named so that Gradle deals them out evenly: they run side by side.

@RunWith(ParameterizedRobolectricTestRunner::class)
class WindowsGameTest(window: Window) : PlayWindowsTest(window) {
    private val situations = mapOf(
        "start" to TestGames.ui(),
        "middlegame" to TestGames.ui(TestGames.opera.back(10), status = ComputerStatus.THINKING),
        "looking back" to TestGames.ui(TestGames.opera, viewedPly = 20),
        "finished" to TestGames.ui(TestGames.opera),
        "against the clock" to TestGames.ui(TestGames.opera.back(9), TestGames.timed),
        "against the clock, begun" to TestGames.ui(TestGames.game("e4"), TestGames.timed, ComputerStatus.THINKING),
        "draw declined" to TestGames.ui(TestGames.opera.back(7), TestGames.timed).let { ui -> ui.copy(session = ui.session.copy(offer = DrawOffer(ui.game.plies.size, isDeclined = true))) },
        "draw offered" to TestGames.ui(TestGames.opera.back(7), TestGames.computer).let { ui -> ui.copy(session = ui.session.copy(offer = DrawOffer(ui.game.plies.size))) },
        "engine failed" to TestGames.ui(TestGames.opera.back(2), status = ComputerStatus.FAILED),
        "face to face" to TestGames.ui(TestGames.opera.back(5), TestGames.local(Seating.FACE_TO_FACE)),
        "recording" to TestGames.ui(TestGames.opera.back(8), GameMode.Imported("", "", side = null, title = "")),
        "two players" to TestGames.ui(TestGames.opera.back(8), TestGames.local(time = TimeControl(10, 0))),
    )

    @Test
    fun `everything fits, nothing overlaps and the board leads`() = visit(situations)

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
class WindowsCoachTest(window: Window) : PlayWindowsTest(window) {
    /** The one that Hoot has most to say about. Signs above, below and beside a letter take no room of their own. */
    private val longest = Variations.load(window.language).run { OpeningNames.instance.all.mapNotNull { enteredWith(listOf(it)) } }
        .maxBy { it.remark.orEmpty().replace(Regex("\\p{M}"), "").length }
    private val coached = mapOf(
        "hint 1" to TestGames.hint(1),
        "hint 2" to TestGames.hint(2),
        "hint 3" to TestGames.hint(3),
        "coach thinking" to TestGames.coachThinking,
        "warning 1" to TestGames.warning(1),
        "warning 2" to TestGames.warning(2),
        "warning 3" to TestGames.warning(3),
        "their turn" to TestGames.ui(TestGames.game("e4 e5 Nf3 Nc6 Bc4 Bc5 O-O"), TestGames.computer.copy(coaching = Coaching.MISTAKES), ComputerStatus.THINKING),
        "your turn" to TestGames.ui(TestGames.game("e4 e5 Nf3 Nc6 Bc4 Bc5 O-O Nf6 d3 Bxf2 Rxf2 Ng4 h3 Nxf2"), TestGames.computer.copy(coaching = Coaching.LIVELY)),
        "famous variation" to TestGames.ui(TestGames.game("d4 f5 c4 Nf6 g3 e6 Bg2 Be7 Nf3 O-O O-O d5"), TestGames.computer.copy(coaching = Coaching.LIVELY))
            .copy(noticed = Noticed(12, longest)),
        "aim" to TestGames.ui(mode = TestGames.computer.copy(coaching = Coaching.LIVELY, style = Style.TRAPPER)).copy(aim = Cause.LEFT_LOOSE),
        "asleep" to TestGames.ui(TestGames.game("e4 e5 Nf3 Nc6")),
    )

    @Test
    fun `the coach finds room in every window`() = visit(coached)

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
class WindowsTalkTest(window: Window) : PlayWindowsTest(window) {
    @Test
    fun `whatever the teacher says finds room in every window`() = visit(TestGames.talk(window.language))

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
class WindowsPracticeTest(window: Window) : PlayWindowsTest(window) {
    @Test
    fun `a position to practise finds room in every window`() = practise(TestGames.practice)

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
class WindowsReviewTest(window: Window) : PlayWindowsTest(window) {
    private val reviews = mapOf(
        "review" to TestGames.review(),
        "review begun" to TestGames.review(plies = 9),
        "review of a mistake" to TestGames.review(at = 18),
        "review, better line" to TestGames.review(at = 18, through = true),
    )

    @Test
    fun `a review finds room in every window`() = visit(reviews)

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
class WindowsResultTest(window: Window) : PlayWindowsTest(window) {
    private val opera = TestGames.opera

    @Test
    fun `a win fits`() = end("won", TestGames.computer.copy(coaching = Coaching.LIVELY), opera.back(1), opera)

    @Test
    fun `a loss fits`() = end("lost", TestGames.computer.copy(humanSide = Side.BLACK), opera.back(1), opera)

    @Test
    fun `a lost game with a trap in it fits`() {
        val trap = Traps.load(window.language).find("legals-mate")!!
        val game = trap.moves.fold(Game.new(), Game::play)
        end("trapped", TestGames.computer.copy(humanSide = Side.BLACK, style = Style.TRAPPER, coaching = Coaching.LIVELY), game.back(1), game, trap)
    }

    @Test
    fun `a draw between friends fits`() = opera.back(9).let { end("draw", TestGames.local(), it, it.agreeDraw()) }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}
