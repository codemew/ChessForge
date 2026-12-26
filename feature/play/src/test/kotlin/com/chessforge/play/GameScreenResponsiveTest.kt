package com.chessforge.play

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.chessforge.coach.Detail
import com.chessforge.coach.LocalCoachDetail
import com.chessforge.design.ChessForgeTheme
import com.chessforge.game.ComputerStatus
import com.chessforge.game.Seating
import com.chessforge.play.TestGames.back
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File

/**
 * Lays out the real game screen in every window ChessForge promises to support and checks what the eye
 * would: the whole board is visible, nothing overlaps, nothing is cut off and everything can be touched.
 * Screenshots go to `build/screenshots` for review.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
class GameScreenResponsiveTest(private val window: Window) {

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

    private var ui by mutableStateOf(TestGames.ui())
    private var darkTheme by mutableStateOf(true)
    private var textScale by mutableStateOf(1f)

    private val situations = mapOf(
        "start" to TestGames.ui(),
        "middlegame" to TestGames.ui(TestGames.opera.back(10), status = ComputerStatus.THINKING),
        "looking back" to TestGames.ui(TestGames.opera, viewedPly = 20),
        "finished" to TestGames.ui(TestGames.opera),
        "engine failed" to TestGames.ui(TestGames.opera.back(2), status = ComputerStatus.FAILED),
        "face to face" to TestGames.ui(TestGames.opera.back(5), TestGames.local(Seating.FACE_TO_FACE)),
    )

    private val coached = mapOf(
        "hint 1" to TestGames.hint(1),
        "hint 2" to TestGames.hint(2),
        "hint 3" to TestGames.hint(3),
        "coach thinking" to TestGames.coachThinking,
        "warning 1" to TestGames.warning(1),
        "warning 2" to TestGames.warning(2),
        "warning 3" to TestGames.warning(3),
        "review" to TestGames.review(),
        "review begun" to TestGames.review(plies = 9),
        "review of a mistake" to TestGames.review(at = 18),
        "review, better line" to TestGames.review(at = 18, through = true),
    )

    @Test
    fun `everything fits, nothing overlaps and the board leads`() = visit(situations)

    @Test
    fun `the coach finds room in every window`() = visit(coached)

    @Test
    fun `a position to practise finds room in every window`() {
        var practice by mutableStateOf(TestGames.practice.values.first())
        visit(TestGames.practice, { practice = it }) { PracticeScreen(PracticeState.Ready(practice), NoPracticeActions, hinge = window.hinge) }
    }

    private fun visit(situations: Map<String, GameUiState>) = visit(situations, { ui = it }) { GameScreen(ui, NoActions(), hinge = window.hinge) }

    private fun <T> visit(situations: Map<String, T>, show: (T) -> Unit, screen: @Composable () -> Unit) {
        compose.setContent {
            // The longest texts, in the largest size, have to fit as well.
            CompositionLocalProvider(LocalCoachDetail provides if (textScale == 1f) Detail.STANDARD else Detail.EXPERT) {
                ChessForgeTheme(darkTheme, textScale) { screen() }
            }
        }
        for ((name, situation) in situations) {
            show(situation)
            darkTheme = name != "middlegame" && !name.startsWith("hint") && !name.startsWith("review")
            textScale = 1f
            compose.waitForIdle()
            verify(name)
            if (name in setOf("middlegame", "finished", "face to face", "hint 2", "hint 3", "warning 2", "review", "review of a mistake", "practice", "practice, solved")) screenshot(name)
            // The largest text size in Settings on top of a large system size.
            textScale = 1.5f
            compose.waitForIdle()
            verify("$name with large text")
            if (name in setOf("engine failed", "hint 3", "warning 1")) screenshot("$name with large text")
        }
    }

    private fun verify(situation: String) {
        val where = "${window.name}, $situation"
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val board = compose.onNodeWithTag("board").fetchSemanticsNode()
        val boardBounds = board.unclippedBounds()
        val scrolls = chooseGameLayout(window.width.dp, window.height.dp, window.hinge) is GameLayout.Scrolling

        assertWithMessage("$where: board is square").that(boardBounds.width).isEqualTo(boardBounds.height)
        assertWithMessage("$where: board leads").that(boardBounds.width).isAtLeast(minOf(root.width, root.height) * 0.45f)
        if (!scrolls) assertWithMessage("$where: board inside window").that(root.contains(boardBounds)).isTrue()

        val density = compose.density.density
        val controls = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()
            .filterNot { it.tag().startsWith("square:") }
            // Rows of a list may be scrolled partly out of view; the list itself is checked below.
            .filterNot { it.isInsideList() }
        assertWithMessage("$where: controls exist").that(controls.size).isAtLeast(if (situation.startsWith("practice")) 1 else 4)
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
        for (card in compose.onAllNodesWithTag("coach").fetchSemanticsNodes()) {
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
        val file = File("build/screenshots/${window.name} - $situation.png")
        file.parentFile!!.mkdirs()
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun SemanticsNode.unclippedBounds() = Rect(positionInRoot.x, positionInRoot.y, positionInRoot.x + size.width, positionInRoot.y + size.height)
    private fun SemanticsNode.tag() = config.getOrNull(SemanticsProperties.TestTag).orEmpty()
    private fun SemanticsNode.isInsideList() =
        generateSequence(parent) { it.parent }.any { it.config.getOrNull(SemanticsActions.ScrollToIndex) != null }
    private fun SemanticsNode.label() =
        (config.getOrNull(SemanticsProperties.ContentDescription) ?: config.getOrNull(SemanticsProperties.Text)?.map { it.text }).toString()
    private fun Rect.minSide() = minOf(width, height)
    private fun Rect.contains(other: Rect) =
        other.left >= left - 0.5f && other.top >= top - 0.5f && other.right <= right + 0.5f && other.bottom <= bottom + 0.5f
    private fun Rect.overlapsBy(other: Rect, tolerance: Float = 1f) =
        minOf(right, other.right) - maxOf(left, other.left) > tolerance && minOf(bottom, other.bottom) - maxOf(top, other.top) > tolerance

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = listOf(
            // The pixel sizes named in the specification, at one pixel per dp.
            Window("800x1280", 800, 1280),
            Window("1280x800", 1280, 800),
            Window("900x1600", 900, 1600),
            Window("1600x900", 1600, 900),
            // The same panels at the densities such devices really use.
            Window("800x1280 at tvdpi", 601, 962, "tvdpi"),
            Window("1600x900 at xhdpi", 800, 450, "xhdpi"),
            Window("1080x2340 phone", 411, 891, "420dpi"),
            Window("1080x2340 phone landscape", 891, 411, "420dpi"),
            Window("1440x3200 ultra", 411, 914, "560dpi"),
            Window("small phone", 360, 640, "xhdpi"),
            // Tablets with other proportions.
            Window("4 to 3 landscape", 1024, 768),
            Window("4 to 3 portrait", 768, 1024),
            Window("Galaxy Tab Ultra landscape", 1480, 924),
            Window("18 to 9 tablet landscape", 1200, 600),
            // Foldables: closed, open, and half open both ways.
            Window("fold closed", 411, 960, "420dpi"),
            Window("fold open", 832, 750, "420dpi"),
            Window("fold open rotated", 750, 832, "420dpi"),
            Window("fold book", 832, 750, "420dpi", Hinge(isVertical = true, 410.dp, 422.dp)),
            Window("fold tabletop", 750, 832, "420dpi", Hinge(isVertical = false, 410.dp, 422.dp)),
            // Split screen and free-form windows.
            Window("tablet split narrow", 420, 800),
            Window("tablet split half", 634, 800),
            Window("phone split", 411, 440, "420dpi"),
            Window("tiny window", 320, 320),
        )
    }
}
