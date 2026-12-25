package com.chessforge.app

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.window.layout.FoldingFeature
import androidx.window.testing.layout.FoldingFeature
import androidx.window.testing.layout.TestWindowLayoutInfo
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import com.chessforge.data.AppColors
import com.chessforge.data.BoardColors
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.UciEngine
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream

/** The app as shipped, except that Stockfish is the copy compiled for this machine. */
class TestApplication : ChessForgeApplication() {
    override fun createEngine(): ChessEngine = UciEngine(ProcessLauncher(System.getProperty("chessforge.stockfish")!!))
}

/** Uses the whole app the way a player does, with real storage and the real engine. */
@RunWith(AndroidJUnit4::class)
@Config(application = TestApplication::class, qualifiers = "w800dp-h1280dp-port-mdpi")
class AppTest {

    @get:Rule(order = 0) val folds = WindowLayoutInfoPublisherRule()

    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    private val container get() = (compose.activity.application as ChessForgeApplication).container

    @After
    fun stopEngine() = runBlocking { container.engine.release() }

    private fun waitFor(description: String, condition: () -> Boolean) =
        try {
            compose.waitUntil(20_000) { condition() }
        } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
            throw AssertionError("Timed out waiting for $description", e)
        }

    private fun waitForText(text: String): SemanticsNodeInteraction {
        waitFor("“$text”") { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }
        return compose.onNodeWithText(text)
    }

    private fun square(name: String) = compose.onNodeWithTag("square:$name", useUnmergedTree = true)

    private fun move(from: String, to: String) {
        square(from).performSemanticsAction(SemanticsActions.OnClick)
        square(to).performSemanticsAction(SemanticsActions.OnClick)
    }

    private fun openTab(name: String) = compose.onNode(hasText(name) and isSelectable()).performClick()

    private fun startTwoPlayerGame() {
        waitForText("Two players").performClick()
        waitForText("Start game").performClick()
        waitForText("White to move")
    }

    private fun savedGames() = runBlocking { container.games.loadAll() }

    @Test
    fun `Stockfish answers a move and a take-back returns to the player's turn`() {
        waitForText("Play Stockfish").performClick()
        waitForText("Start game").performClick()
        waitForText("Your move")
        move("e2", "e4")
        waitFor("Stockfish's move") { savedGames().single().game.plies.size == 2 }
        waitForText("Your move")

        compose.onNodeWithContentDescription("Take back").performClick()
        waitFor("the take-back") { savedGames().single().game.plies.isEmpty() }
        square("e2").assertContentDescriptionEquals("e2, white pawn")
        compose.onNodeWithContentDescription("Replay").performClick()
        waitFor("the replay") { savedGames().single().game.plies.size == 2 }
    }

    @Test
    fun `a restarted activity shows the same game`() {
        startTwoPlayerGame()
        move("d2", "d4")
        waitForText("Black to move")
        compose.activityRule.scenario.recreate()
        waitForText("Black to move")
        square("d4").assertContentDescriptionEquals("d4, white pawn")
    }

    @Test
    fun `folding the device halfway keeps the game and moves the board off the fold`() {
        startTwoPlayerGame()
        move("d2", "d4")
        waitForText("Black to move")
        val fold = FoldingFeature(
            activity = compose.activity,
            center = 640,
            size = 20,
            state = FoldingFeature.State.HALF_OPENED,
            orientation = FoldingFeature.Orientation.HORIZONTAL,
        )
        folds.overrideWindowLayoutInfo(TestWindowLayoutInfo(listOf(fold)))
        waitFor("the board to move") { compose.onNodeWithTag("board").fetchSemanticsNode().boundsInRoot.bottom <= 630f }
        square("d4").assertContentDescriptionEquals("d4, white pawn")
    }

    @Test
    fun `two people play without any help and the game is kept`() {
        startTwoPlayerGame()
        for ((from, to) in listOf("f2" to "f3", "e7" to "e5", "g2" to "g4", "d8" to "h4")) move(from, to)
        waitForText("Black won").assertIsDisplayed()
        for (help in listOf("Hint", "Evaluation", "Best", "Stockfish")) {
            compose.onAllNodes(hasText(help, substring = true) or hasContentDescription(help, substring = true)).assertCountEquals(0)
        }

        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("New game")
        openTab("Games")
        waitForText("Black wins by checkmate").assertIsDisplayed()

        compose.onNodeWithContentDescription("Game actions").performClick()
        waitForText("Share (PGN)").performClick()
        waitFor("the share sheet") { shadowOf(compose.activity).peekNextStartedActivity() != null }
        val send = shadowOf(compose.activity).nextStartedActivity.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        assertThat(send.getStringExtra(Intent.EXTRA_TEXT)).contains("1. f3 e5 2. g4 Qh4# 0-1")
    }

    @Test
    fun `a deleted game can be brought back until the message goes away`() {
        startTwoPlayerGame()
        move("d2", "d4")
        waitForText("Black to move")
        compose.onNodeWithContentDescription("Back").performClick()
        openTab("Games")

        waitForText("Unfinished")
        compose.onNodeWithContentDescription("Game actions").performClick()
        waitForText("Delete").performClick()
        waitFor("the game to disappear") { compose.onAllNodes(hasText("Unfinished")).fetchSemanticsNodes().isEmpty() }
        waitForText("Undo").performClick()
        waitForText("Unfinished").performClick()
        waitForText("Black to move")
    }

    @Test
    fun `leaving the list makes a deletion final`() {
        startTwoPlayerGame()
        move("d2", "d4")
        waitForText("Black to move")
        compose.onNodeWithContentDescription("Back").performClick()
        openTab("Games")
        waitForText("Unfinished")
        compose.onNodeWithContentDescription("Game actions").performClick()
        waitForText("Delete").performClick()
        waitForText("Undo")
        openTab("Play")
        waitFor("the game to be deleted") { savedGames().isEmpty() }
        waitForText("Set up a game to begin.")
    }

    @Test
    fun `a game without a move is not kept`() {
        startTwoPlayerGame()
        assertThat(savedGames()).hasSize(1)
        compose.onNodeWithContentDescription("Back").performClick()
        waitFor("the empty game to be removed") { savedGames().isEmpty() }
    }

    @Test
    fun `settings apply at once and are remembered`() {
        openTab("Settings")
        waitForText("Ink").performScrollTo().performClick()
        waitForText("Slate").performScrollTo().performClick()
        waitForText("Largest").performScrollTo().performClick()
        waitFor("the settings to be stored") {
            val stored = runBlocking { container.settings.settings.first() }
            stored.appColors == AppColors.INK && stored.boardColors == BoardColors.SLATE && stored.textScale == 1.3f
        }
    }

    @Test
    fun `every game can be exported to one file`() {
        startTwoPlayerGame()
        move("d2", "d4")
        waitForText("Black to move")
        val destination = Uri.parse("content://documents/chessforge-games.pgn")
        val written = ByteArrayOutputStream()
        shadowOf(compose.activity.contentResolver).registerOutputStream(destination, written)
        val count = runBlocking { GameFiles(compose.activity, container.games).export(destination) }
        assertThat(count).isEqualTo(1)
        assertThat(written.toString()).contains("1. d4 *")
    }
}
