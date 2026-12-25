package com.chessforge.app

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.toSize
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.data.AppColors
import com.chessforge.data.ThemeMode
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.Seating
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

/** Visits every screen outside the game itself in windows from a folded phone to a large tablet. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(application = TestApplication::class)
class ScreensTest(private val name: String, private val qualifiers: String, private val theme: ThemeMode, private val colors: AppColors) {

    @get:Rule(order = 0)
    val display = object : ExternalResource() {
        override fun before() = RuntimeEnvironment.setQualifiers(qualifiers)
    }

    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    private fun waitForText(text: String) =
        compose.waitUntil("“$text”", 20_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun openTab(name: String) = compose.onNode(hasText(name) and isSelectable()).performClick()

    @Test
    fun `every screen fits`() {
        val container = (compose.activity.application as ChessForgeApplication).container
        runBlocking { container.settings.update { it.copy(themeMode = theme, appColors = colors) } }
        waitForText("Set up a game to begin.")
        check("home, first time")

        val opera = "e4 e5 Nf3 d6 d4 Bg4 dxe5 Bxf3 Qxf3 dxe5 Bc4 Nf6 Qb3 Qe7 Nc3 c6 Bg5 b5"
        val computer = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true)
        container.games.save(GameRecord("a", GameMode.TwoPlayers("Ann", "Ben", Seating.FIXED), game("f3 e5 g4 Qh4#"), DAY, DAY))
        container.games.save(GameRecord("b", GameMode.VersusComputer(Side.BLACK, ComputerLevel.LEVEL_7, false), game("d4 d5 c4 e6 Nc3 Nf6").resign(Side.BLACK), DAY, DAY * 2))
        container.games.save(GameRecord("c", computer, game(opera), DAY, DAY * 3))
        waitForText("Continue")
        check("home")

        openTab("Games")
        waitForText("Black wins by checkmate")
        check("games")

        openTab("Settings")
        waitForText("Colour theme")
        check("settings")
        compose.onNodeWithText("Tournament").performScrollTo().performClick()
        check("settings, boards")
        compose.onNodeWithText("Your own").performScrollTo().performClick()
        waitForText("Light squares")
        check("settings, own colours")
        compose.onNodeWithText("Open-source licences").performScrollTo().performClick()
        compose.waitForIdle()
        check("licences")
        compose.onNodeWithContentDescription("Back").performClick()

        openTab("Play")
        waitForText("Play Stockfish")
        compose.onNodeWithText("Play Stockfish").performScrollTo().performClick()
        waitForText("Start game")
        check("new computer game")
        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("Two players")
        compose.onNodeWithText("Two players").performScrollTo().performClick()
        waitForText("White player")
        check("new two-player game")
    }

    private fun game(moves: String): Game =
        moves.split(' ').fold(Game.new()) { game, san -> game.play(checkNotNull(San.parse(game.position, san)) { san }) }

    /** These screens may scroll up and down, but nothing may leave the window sideways or be too small to touch. */
    private fun check(screen: String) {
        compose.waitForIdle()
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val least = 47.9f * compose.density.density
        for (control in compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()) {
            val bounds = Rect(control.positionInRoot, control.size.toSize())
            val where = "$name, $screen: ${control.label()} at $bounds"
            assertWithMessage("$where is inside the width").that(bounds.left >= 0 && bounds.right <= root.right).isTrue()
            // One that is scrolled partly out of view has no full touch area to measure.
            if (control.boundsInRoot == bounds) {
                assertWithMessage("$where is large enough to touch")
                    .that(minOf(control.touchBoundsInRoot.width, control.touchBoundsInRoot.height)).isAtLeast(least)
            }
        }
        val file = File("build/screenshots/$screen - $name.png")
        file.parentFile!!.mkdirs()
        file.outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun SemanticsNode.label() =
        (config.getOrNull(SemanticsProperties.ContentDescription) ?: config.getOrNull(SemanticsProperties.Text)?.map { it.text }).toString()

    companion object {
        private const val DAY = 86_400_000L * 20_000

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = listOf(
            arrayOf<Any>("phone", "w360dp-h780dp-port-xhdpi", ThemeMode.DARK, AppColors.VERDIGRIS),
            arrayOf<Any>("phone landscape", "w780dp-h360dp-land-xhdpi", ThemeMode.LIGHT, AppColors.INK),
            arrayOf<Any>("fold open", "w884dp-h796dp-land-mdpi", ThemeMode.DARK, AppColors.PLUM),
            arrayOf<Any>("tablet portrait", "w800dp-h1280dp-port-mdpi", ThemeMode.LIGHT, AppColors.WALNUT),
            arrayOf<Any>("tablet landscape", "w1280dp-h800dp-land-mdpi", ThemeMode.DARK, AppColors.MOSS),
            arrayOf<Any>("split screen", "w320dp-h500dp-port-xhdpi", ThemeMode.LIGHT, AppColors.MONOCHROME),
        )
    }
}
