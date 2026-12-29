package com.chessforge.testing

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
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardPalette
import com.chessforge.board.BoardStyle
import com.chessforge.board.LocalBoardStyle
import com.chessforge.coach.Detail
import com.chessforge.coach.LocalCoachDetail
import com.chessforge.design.ChessForgeTheme
import com.chessforge.study.GameLayout
import com.chessforge.study.Hinge
import com.chessforge.study.chooseGameLayout
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import org.junit.Rule
import org.junit.rules.ExternalResource
import org.robolectric.RuntimeEnvironment

/** A window of [width] by [height] dp, on a device that speaks [language]. */
class Window(val name: String, val width: Int, val height: Int, val dpi: String = "mdpi", val hinge: Hinge? = null, val language: String = "en") {
    override fun toString() = name
}

/**
 * Lays out the real game screen in every window ChessForge promises to support and checks what the eye
 * would: the whole board is visible, nothing overlaps, nothing is cut off and everything can be touched.
 * Screenshots go to `build/screenshots` for review.
 */
abstract class WindowsTest(protected val window: Window) {

    @get:Rule(order = 0)
    val display = object : ExternalResource() {
        override fun before() {
            val shape = if (window.width > window.height) "land" else "port"
            RuntimeEnvironment.setQualifiers("${window.language}-w${window.width}dp-h${window.height}dp-$shape-${window.dpi}")
        }
    }

    @get:Rule(order = 1)
    val compose = createComposeRule()

    protected var darkTheme by mutableStateOf(true)
    private var textScale by mutableStateOf(1f)
    protected var isTilted by mutableStateOf(true)
    private var angle by mutableStateOf(BoardStyle.USUAL_ANGLE)

    /** What this test puts on the page itself, and what is therefore in English everywhere. */
    protected open val given: Collection<String> = emptyList()

    /** Whether the situation is shown in light colours; dark ones are harder to get wrong unnoticed. */
    protected open fun isLight(situation: String) = false

    /** Whether the situation, with what has been added to its name, is worth a picture. */
    protected open fun isPictured(situation: String) = false

    private var shown by mutableStateOf("")

    /** Shows each of the [situations] in every size of text, on both boards, and checks it. */
    protected fun <T> visit(situations: Map<String, T>, show: (T) -> Unit, screen: @Composable () -> Unit) {
        compose.setContent {
            // The longest texts, in the largest size, have to fit as well.
            CompositionLocalProvider(
                LocalCoachDetail provides if (textScale == 1f) Detail.STANDARD else Detail.EXPERT,
                LocalBoardStyle provides BoardStyle(isTilted = isTilted, angle = angle, varied = BoardPalette.Varied),
            ) {
                // Each situation is a game that was just opened.
                ChessForgeTheme(darkTheme, textScale) { key(shown) { screen() } }
            }
        }
        for ((name, situation) in situations) {
            shown = name
            show(situation)
            darkTheme = !isLight(name)
            textScale = 1f
            isTilted = true
            check(name)
            // The largest text size in Settings on top of a large system size.
            textScale = 1.5f
            check("$name with large text")
            // Seen from low down, the board is at its lowest. From high up it is still lower than a flat one.
            angle = BoardStyle.Angles.start
            check("$name along the table")
            angle = BoardStyle.USUAL_ANGLE
            // The flat board is higher and leaves less room for the rest.
            isTilted = false
            check("$name on a flat board")
        }
    }

    private fun check(situation: String) {
        compose.waitForIdle()
        verify(situation)
        if (isPictured(situation)) screenshot(situation)
    }

    private fun verify(situation: String) {
        val where = "${window.name}, $situation"
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val board = compose.onNodeWithTag("board").fetchSemanticsNode()
        val boardBounds = board.unclippedBounds()
        val style = BoardStyle(isTilted = isTilted && situation.let { !it.startsWith("face to face") }, angle = angle)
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
        for (card in compose.onAllNodes(hasTestTag("coach") or hasTestTag("notice") or hasTestTag("aside")).fetchSemanticsNodes()) {
            if (!scrolls) assertWithMessage("$where: the coach is inside the window").that(root.contains(card.unclippedBounds())).isTrue()
            assertWithMessage("$where: the coach is clear of the board").that(card.unclippedBounds().overlapsBy(boardBounds)).isFalse()
        }
        for (words in compose.onAllNodesWithTag("aside words", useUnmergedTree = true).fetchSemanticsNodes()) {
            val card = compose.onNodeWithTag("aside", useUnmergedTree = true).fetchSemanticsNode().unclippedBounds()
            assertWithMessage("$where: what is said in passing, ${words.unclippedBounds()}, fits its card, $card").that(card.contains(words.unclippedBounds())).isTrue()
            val layouts = mutableListOf<TextLayoutResult>()
            words.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            for (layout in layouts) {
                assertWithMessage("$where: all of “${layout.layoutInput.text}” can be read, ${layout.lineCount} lines in ${layout.layoutInput.constraints}").that(layout.hasVisualOverflow).isFalse()
            }
        }
        if (window.language != "en") {
            assertWithMessage("$where: in English").that(untranslated(compose.onAllNodes(isRoot().not(), useUnmergedTree = true).fetchSemanticsNodes(), given)).isEmpty()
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

    protected fun screenshot(situation: String) {
        val file = File("build/screenshots/${window.name} - $situation.jpg")
        file.parentFile!!.mkdirs()
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        file.outputStream().use { image.compress(Bitmap.CompressFormat.JPEG, 92, it) }
    }

    protected fun SemanticsNode.unclippedBounds() = Rect(positionInRoot.x, positionInRoot.y, positionInRoot.x + size.width, positionInRoot.y + size.height)
    private fun SemanticsNode.tag() = config.getOrNull(SemanticsProperties.TestTag).orEmpty()
    /** In a window that scrolls as a whole, only what scrolls inside of that is a list. */
    private fun SemanticsNode.isInsideList(windowScrolls: Boolean): Boolean {
        val around = generateSequence(parent) { it.parent }.map { it.config }
        return around.any { it.getOrNull(SemanticsActions.ScrollToIndex) != null } ||
            around.count { it.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null } > if (windowScrolls) 1 else 0
    }
    protected fun SemanticsNode.label() =
        (config.getOrNull(SemanticsProperties.ContentDescription) ?: config.getOrNull(SemanticsProperties.Text)?.map { it.text }).toString()
    protected fun Rect.minSide() = minOf(width, height)
    private fun Rect.contains(other: Rect) =
        other.left >= left - 0.5f && other.top >= top - 0.5f && other.right <= right + 0.5f && other.bottom <= bottom + 0.5f
    private fun Rect.overlapsBy(other: Rect, tolerance: Float = 1f) =
        minOf(right, other.right) - maxOf(left, other.left) > tolerance && minOf(bottom, other.bottom) - maxOf(top, other.top) > tolerance
}

/** Every window that ChessForge promises to support, and some of them once more in Bengali. */
val Windows = listOf(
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
).let { all ->
    // Where there is least room, and one of each arrangement.
    val tight = listOf("small phone", "1080x2340 phone landscape", "1280x800", "fold book", "fold tabletop", "phone split", "tiny window")
    all + all.filter { it.name in tight }.map { Window("${it.name} in Bengali", it.width, it.height, it.dpi, it.hinge, "bn") }
}
