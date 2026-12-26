package com.chessforge.play

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardPalette
import com.chessforge.board.BoardStyle
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Side
import com.chessforge.coach.Detail
import com.chessforge.coach.LocalCoachDetail
import com.chessforge.design.ChessForgeTheme
import com.chessforge.game.ComputerStatus
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.Seating
import com.chessforge.game.TimeControl
import com.chessforge.play.TestGames.back
import com.chessforge.study.GameLayout
import com.chessforge.study.Hinge
import com.chessforge.study.chooseGameLayout
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Lays out the real game screen in every window ChessForge promises to support and checks what the eye
 * would: the whole board is visible, nothing overlaps, nothing is cut off and everything can be touched.
 * Screenshots go to `build/screenshots` for review.
 */
abstract class WindowsTest(private val window: Window) {

    class Window(val name: String, val width: Int, val height: Int, val dpi: String = "mdpi", val hinge: Hinge? = null) {
        override fun toString() = name
    }

    @get:Rule(order = 0)
    val display = object : ExternalResource() {
        override fun before() {
            val shape = if (window.width > window.height) "land" else "port"
            RuntimeEnvironment.setQualifiers("w${window.width}dp-h${window.height}dp-$shape-${window.dpi}")
        }
    }

    @get:Rule(order = 1)
    val compose = createComposeRule()

    private var darkTheme by mutableStateOf(true)
    private var textScale by mutableStateOf(1f)
    private var isTilted by mutableStateOf(true)

    protected fun visit(situations: Map<String, GameUiState>) {
        var ui by mutableStateOf(situations.values.first())
        visit(situations, { ui = it }) { GameScreen(ui, NoActions(), hinge = window.hinge) }
    }

    protected fun practise(situations: Map<String, PracticeUi>) {
        var ui by mutableStateOf(situations.values.first())
        visit(situations, { ui = it }) { PracticeScreen(PracticeState.Ready(ui), NoPracticeActions, hinge = window.hinge) }
    }

    /** Plays the last moves of a game and waits for what is said about the result. */
    protected fun end(name: String, mode: GameMode, before: Game, after: Game) {
        var ui by mutableStateOf(TestGames.ui(before, mode))
        compose.setContent {
            CompositionLocalProvider(LocalBoardStyle provides BoardStyle(isTilted = true, varied = BoardPalette.Varied)) {
                ChessForgeTheme(darkTheme = name != "won") { GameScreen(ui, NoActions(), hinge = window.hinge) }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        ui = TestGames.ui(after, mode)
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

    private var shown by mutableStateOf("")

    private fun <T> visit(situations: Map<String, T>, show: (T) -> Unit, screen: @Composable () -> Unit) {
        compose.setContent {
            // The longest texts, in the largest size, have to fit as well.
            CompositionLocalProvider(
                LocalCoachDetail provides if (textScale == 1f) Detail.STANDARD else Detail.EXPERT,
                LocalBoardStyle provides BoardStyle(isTilted = isTilted, varied = BoardPalette.Varied),
            ) {
                // Each situation is a game that was just opened.
                ChessForgeTheme(darkTheme, textScale) { key(shown) { screen() } }
            }
        }
        for ((name, situation) in situations) {
            shown = name
            show(situation)
            darkTheme = name != "middlegame" && !name.startsWith("hint") && !name.startsWith("review")
            textScale = 1f
            isTilted = true
            compose.waitForIdle()
            verify(name)
            if (name in setOf("start", "middlegame", "finished", "face to face", "two players", "hint 1", "hint 2", "hint 3", "warning 2", "review", "review of a mistake", "practice", "practice, solved") || name.startsWith("talk") || name == "greeting") screenshot(name)
            // The largest text size in Settings on top of a large system size.
            textScale = 1.5f
            compose.waitForIdle()
            verify("$name with large text")
            // The flat board is higher and leaves less room for the rest.
            isTilted = false
            compose.waitForIdle()
            verify("$name on a flat board")
            if (name in setOf("middlegame", "review of a mistake")) screenshot("$name on a flat board")
            if (name in setOf("engine failed", "hint 3", "warning 1")) screenshot("$name with large text")
        }
    }

    private fun verify(situation: String) {
        val where = "${window.name}, $situation"
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val board = compose.onNodeWithTag("board").fetchSemanticsNode()
        val boardBounds = board.unclippedBounds()
        val style = BoardStyle(isTilted = isTilted && situation.let { !it.startsWith("face to face") })
        val scrolls = chooseGameLayout(window.width.dp, window.height.dp, window.hinge, style.aspect) is GameLayout.Scrolling

        assertWithMessage("$where: board keeps its shape").that(boardBounds.height).isWithin(1.5f).of(boardBounds.width * style.aspect)
        assertWithMessage("$where: board leads").that(boardBounds.width).isAtLeast(minOf(root.width, root.height) * 0.45f)
        if (!scrolls) assertWithMessage("$where: board inside window").that(root.contains(boardBounds)).isTrue()

        val density = compose.density.density
        val controls = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()
            .filterNot { it.tag().startsWith("square:") }
            // What is in a list may be scrolled partly out of view; the list itself is checked below.
            .filterNot { it.isInsideList(scrolls) }
        assertWithMessage("$where: controls exist").that(controls.size).isAtLeast(3)
        for (control in controls) {
            val bounds = control.unclippedBounds()
            val label = "$where: ${control.label()} at $bounds"
            if (scrolls) {
                assertWithMessage("$label is inside the width").that(bounds.left >= 0 && bounds.right <= root.right).isTrue()
            } else {
                assertWithMessage("$label is inside the window").that(root.contains(bounds)).isTrue()
            }
            // Touch bounds end where the window does, so a control scrolled out of view is judged by its own size.
            val touch = if (scrolls) bounds else control.touchBoundsInRoot
            assertWithMessage("$label is large enough to touch").that(touch.minSide()).isAtLeast(47.9f * density)
            assertWithMessage("$label is clear of the board").that(bounds.overlapsBy(boardBounds)).isFalse()
        }
        for ((index, one) in controls.withIndex()) for (other in controls.drop(index + 1)) {
            assertWithMessage("$where: ${one.label()} and ${other.label()} overlap")
                .that(one.unclippedBounds().overlapsBy(other.unclippedBounds())).isFalse()
        }
        for (card in compose.onAllNodes(hasTestTag("coach") or hasTestTag("notice")).fetchSemanticsNodes()) {
            if (!scrolls) assertWithMessage("$where: the coach is inside the window").that(root.contains(card.unclippedBounds())).isTrue()
            assertWithMessage("$where: the coach is clear of the board").that(card.unclippedBounds().overlapsBy(boardBounds)).isFalse()
        }
        for (sheet in compose.onAllNodesWithTag("score sheet").fetchSemanticsNodes()) {
            assertWithMessage("$where: score sheet is usable").that(sheet.size.height).isAtLeast((72 * density).toInt())
            assertWithMessage("$where: score sheet inside window").that(root.contains(sheet.unclippedBounds())).isTrue()
        }
        window.hinge?.let { hinge ->
            val fold = if (hinge.isVertical) {
                Rect(hinge.start.value * density, 0f, hinge.end.value * density, root.bottom)
            } else {
                Rect(0f, hinge.start.value * density, root.right, hinge.end.value * density)
            }
            assertWithMessage("$where: board off the fold").that(boardBounds.overlapsBy(fold)).isFalse()
            for (control in controls) {
                assertWithMessage("$where: ${control.label()} off the fold").that(control.unclippedBounds().overlapsBy(fold)).isFalse()
            }
        }
    }

    private fun screenshot(situation: String) {
        val file = File("build/screenshots/${window.name} - $situation.jpg")
        file.parentFile!!.mkdirs()
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { image.compress(Bitmap.CompressFormat.JPEG, 92, it) }
    }

    private fun SemanticsNode.unclippedBounds() = Rect(positionInRoot.x, positionInRoot.y, positionInRoot.x + size.width, positionInRoot.y + size.height)
    private fun SemanticsNode.tag() = config.getOrNull(SemanticsProperties.TestTag).orEmpty()
    private fun SemanticsNode.isInsideList(windowScrolls: Boolean) = generateSequence(parent) { it.parent }.any {
        it.config.getOrNull(SemanticsActions.ScrollToIndex) != null || (!windowScrolls && it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null)
    }
    private fun SemanticsNode.label() =
        (config.getOrNull(SemanticsProperties.ContentDescription) ?: config.getOrNull(SemanticsProperties.Text)?.map { it.text }).toString()
    private fun Rect.minSide() = minOf(width, height)
    private fun Rect.contains(other: Rect) =
        other.left >= left - 0.5f && other.top >= top - 0.5f && other.right <= right + 0.5f && other.bottom <= bottom + 0.5f
    private fun Rect.overlapsBy(other: Rect, tolerance: Float = 1f) =
        minOf(right, other.right) - maxOf(left, other.left) > tolerance && minOf(bottom, other.bottom) - maxOf(top, other.top) > tolerance
}

/** Every window that ChessForge promises to support. */
private val Windows = listOf(
    // The pixel sizes named in the specification, at one pixel per dp.
    WindowsTest.Window("800x1280", 800, 1280),
    WindowsTest.Window("1280x800", 1280, 800),
    WindowsTest.Window("900x1600", 900, 1600),
    WindowsTest.Window("1600x900", 1600, 900),
    // The same panels at the densities such devices really use.
    WindowsTest.Window("800x1280 at tvdpi", 601, 962, "tvdpi"),
    WindowsTest.Window("1600x900 at xhdpi", 800, 450, "xhdpi"),
    WindowsTest.Window("1080x2340 phone", 411, 891, "420dpi"),
    WindowsTest.Window("1080x2340 phone landscape", 891, 411, "420dpi"),
    WindowsTest.Window("1440x3200 ultra", 411, 914, "560dpi"),
    WindowsTest.Window("small phone", 360, 640, "xhdpi"),
    // Tablets with other proportions.
    WindowsTest.Window("4 to 3 landscape", 1024, 768),
    WindowsTest.Window("4 to 3 portrait", 768, 1024),
    WindowsTest.Window("Galaxy Tab Ultra landscape", 1480, 924),
    WindowsTest.Window("18 to 9 tablet landscape", 1200, 600),
    // Foldables: closed, open, and half open both ways.
    WindowsTest.Window("fold closed", 411, 960, "420dpi"),
    WindowsTest.Window("fold open", 832, 750, "420dpi"),
    WindowsTest.Window("fold open rotated", 750, 832, "420dpi"),
    WindowsTest.Window("fold book", 832, 750, "420dpi", Hinge(isVertical = true, 410.dp, 422.dp)),
    WindowsTest.Window("fold tabletop", 750, 832, "420dpi", Hinge(isVertical = false, 410.dp, 422.dp)),
    // Split screen and free-form windows.
    WindowsTest.Window("tablet split narrow", 420, 800),
    WindowsTest.Window("tablet split half", 634, 800),
    WindowsTest.Window("phone split", 411, 440, "420dpi"),
    WindowsTest.Window("tiny window", 320, 320),
)

// Several classes rather than several tests, and named so that Gradle deals them out evenly: they run side by side.

@RunWith(ParameterizedRobolectricTestRunner::class)
class WindowsGameTest(window: Window) : WindowsTest(window) {
    private val situations = mapOf(
        "start" to TestGames.ui(),
        "middlegame" to TestGames.ui(TestGames.opera.back(10), status = ComputerStatus.THINKING),
        "looking back" to TestGames.ui(TestGames.opera, viewedPly = 20),
        "finished" to TestGames.ui(TestGames.opera),
        "engine failed" to TestGames.ui(TestGames.opera.back(2), status = ComputerStatus.FAILED),
        "face to face" to TestGames.ui(TestGames.opera.back(5), TestGames.local(Seating.FACE_TO_FACE)),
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
class WindowsCoachTest(window: Window) : WindowsTest(window) {
    private val coached = mapOf(
        "hint 1" to TestGames.hint(1),
        "hint 2" to TestGames.hint(2),
        "hint 3" to TestGames.hint(3),
        "coach thinking" to TestGames.coachThinking,
        "warning 1" to TestGames.warning(1),
        "warning 2" to TestGames.warning(2),
        "warning 3" to TestGames.warning(3),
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
class WindowsTalkTest(window: Window) : WindowsTest(window) {
    @Test
    fun `whatever the teacher says finds room in every window`() = visit(TestGames.talk)

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
class WindowsPracticeTest(window: Window) : WindowsTest(window) {
    @Test
    fun `a position to practise finds room in every window`() = practise(TestGames.practice)

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
class WindowsReviewTest(window: Window) : WindowsTest(window) {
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
class WindowsResultTest(window: Window) : WindowsTest(window) {
    private val opera = TestGames.opera

    @Test
    fun `a win fits`() = end("won", TestGames.computer, opera.back(1), opera)

    @Test
    fun `a loss fits`() = end("lost", TestGames.computer.copy(humanSide = Side.BLACK), opera.back(1), opera)

    @Test
    fun `a draw between friends fits`() = opera.back(9).let { end("draw", TestGames.local(), it, it.agreeDraw()) }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}
