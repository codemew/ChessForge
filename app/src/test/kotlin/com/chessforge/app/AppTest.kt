package com.chessforge.app

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.net.Uri
import android.os.Looper
import android.os.PowerManager
import android.view.DragEvent
import android.view.KeyboardShortcutGroup
import android.view.ViewGroup
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeRight
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.children
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.window.layout.FoldingFeature
import androidx.window.testing.layout.FoldingFeature
import androidx.window.testing.layout.TestWindowLayoutInfo
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import com.chessforge.analysis.Effort
import com.chessforge.chess.Move
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.data.AppColors
import com.chessforge.data.BatterySaving
import com.chessforge.data.BoardColors
import com.chessforge.data.CarvedStyle
import com.chessforge.data.EntryKind
import com.chessforge.data.JournalEntry
import com.chessforge.data.Settings
import com.chessforge.data.ThemeMode
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineSettings
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.UciEngine
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.EndReason
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.Style
import com.chessforge.game.TimeControl
import com.chessforge.knowledge.Ambush
import com.chessforge.knowledge.Openings
import com.chessforge.library.DRAGGED_GAME
import com.chessforge.opponent.Twin
import com.chessforge.player.Experience
import com.chessforge.player.Outcome
import com.chessforge.sync.LocalSync
import com.google.common.truth.Truth.assertThat
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowToast
import org.robolectric.util.ReflectionHelpers

/** The app as shipped, except that Stockfish is the copy compiled for this machine, and that nothing is left to luck. */
class TestApplication : ChessForgeApplication() {
    override fun createEngine(): ChessEngine = UciEngine(ProcessLauncher(System.getProperty("chessforge.stockfish")!!), EngineSettings(ignoresTime = true))

    /** Always lands in the middle, and there lies whatever happens more often than everything else together. */
    override fun createRandom(): Random = object : Random() {
        override fun nextBits(bitCount: Int): Int = if (bitCount == 0) 0 else 1 shl (bitCount - 1)
    }
}

/** Uses the whole app the way a player does, with real storage and the real engine. */
@RunWith(AndroidJUnit4::class)
@Config(application = TestApplication::class, qualifiers = "w800dp-h1280dp-port-mdpi")
class AppTest {

    @get:Rule(order = 0) val folds = WindowLayoutInfoPublisherRule()

    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    private val container get() = (compose.activity.application as ChessForgeApplication).container

    /** The settings outlive a test. */
    @After
    fun tidyUp() = runBlocking {
        container.settings.update { Settings() }
        container.engine.release()
    }

    private fun waitFor(description: String, condition: () -> Boolean) =
        try {
            compose.waitUntil(60_000) {
                // Robolectric's clock stands still otherwise, and with it the pause before a computer's move.
                shadowOf(Looper.getMainLooper()).idleFor(20, TimeUnit.MILLISECONDS)
                condition()
            }
        } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
            throw AssertionError("Timed out waiting for $description", e)
        }

    private fun waitForText(text: String, substring: Boolean = false): SemanticsNodeInteraction {
        waitFor("“$text”") { compose.onAllNodes(hasText(text, substring)).fetchSemanticsNodes().isNotEmpty() }
        return compose.onNodeWithText(text, substring)
    }

    private fun square(name: String) = compose.onNodeWithTag("square:$name", useUnmergedTree = true)

    private fun move(from: String, to: String) {
        square(from).performSemanticsAction(SemanticsActions.OnClick)
        square(to).performSemanticsAction(SemanticsActions.OnClick)
    }

    private fun openTab(name: String) = compose.onNode(hasText(name) and isSelectable()).performClick()

    private fun startTwoPlayerGame() {
        waitForText("Play a friend").performClick()
        waitForText("Start game").performClick()
        waitForText("White to move")
    }

    private fun button(name: String) = compose.onNode(hasText(name) and hasClickAction())

    private fun fromMenu(name: String) {
        compose.onNodeWithContentDescription("More actions").performClick()
        waitForText(name)
        button(name).performClick()
    }

    private fun savedGames() = runBlocking { container.games.loadAll() }

    private fun openSettings() {
        compose.onNode(hasText("You") and isSelectable()).performClick()
        compose.waitUntil(60_000) { compose.onAllNodes(hasTestTag("progress")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("progress").performScrollToIndex(0)
        compose.onNodeWithText("Settings").performClick()
    }

    @Test
    fun `Stockfish answers a move and a take-back returns to the player's turn`() {
        waitForText("Play the computer").performClick()
        waitForText("Play Clover").performClick()
        waitForText("Your move")
        move("e2", "e4")
        waitFor("Stockfish's move") { savedGames().single().game.plies.size == 2 }
        waitForText("Your move")

        button("Take back").performClick()
        waitFor("the take-back") { savedGames().single().game.plies.isEmpty() }
        square("e2").assertContentDescriptionEquals("e2, white pawn")
        fromMenu("Replay")
        waitFor("the replay") { savedGames().single().game.plies.size == 2 }
    }

    private val withCoach = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_1, takebacksAllowed = true, coaching = Coaching.MISTAKES)

    private fun save(id: String, moves: String, mode: GameMode = withCoach) {
        val game = moves.split(' ').fold(Game.new()) { game, san -> game.play(checkNotNull(San.parse(game.position, san)) { san }) }
        container.games.save(GameRecord(id, mode, game, 0, 0))
    }

    @Test
    fun `the coach gives a hint in three steps`() {
        save("hint", "e4 e5 Qh5 Nc6 Bc4 Nf6")
        waitForText("Continue").performClick()
        waitForText("Your move")
        button("Hint").performClick()
        waitForText("Show me where").performClick()
        waitForText("Show me the move").performClick()
        waitForText("Best: Qxf7#")
        move("h5", "f7")
        waitForText("You won")
        compose.onNodeWithTag("coach").assertDoesNotExist()
    }

    private fun touch(name: String) = square(name).fetchSemanticsNode().boundsInRoot.center.let { center ->
        compose.onRoot().performTouchInput { click(center) }
    }

    @Test
    fun `the first touch after a change on the board counts`() {
        save("touch", "e4 f6")
        waitForText("Continue").performClick()
        waitForText("Your move")
        touch("d1")
        touch("h5")
        waitFor("Stockfish to block the check") { savedGames().single().game.plies.size == 4 }
        waitForText("Your move")
        touch("h5")
        square("h5").assertIsSelected()
        button("Take back").performClick()
        waitForText("Your move")
        fromMenu("Replay")
        waitForText("Your move")
        touch("h5")
        square("h5").assertIsSelected()
    }

    @Test
    fun `a mistake can be taken back or played after a second look`() {
        save("mistake", "e4 e5 Qh5 Nc6 Bc4 g6")
        waitForText("Continue").performClick()
        waitForText("Your move")
        move("h5", "e5")
        waitForText("Have another look")
        waitForText("Pip is waiting")
        compose.onNode(hasText("Take back") and hasClickAction()).performClick()
        waitForText("Your move")
        square("h5").assertContentDescriptionEquals("h5, white queen")

        move("h5", "e5")
        waitForText("Have another look")
        waitForText("What’s wrong?").performClick()
        waitForText("What’s better?").performClick()
        waitForText("Play on").performClick()
        waitFor("Stockfish to take the queen or not") { savedGames().single().game.plies.size == 8 }
        compose.onNodeWithTag("coach").assertDoesNotExist()
    }

    @Test
    fun `the teacher shows an opening while the computer plays along, and can be told to be quiet`() {
        waitForText("Play the computer").performClick()
        waitForText("Play Clover").performClick()
        waitForText("Teach me").performClick()
        val lesson = checkNotNull((savedGames().single().mode as GameMode.VersusComputer).lesson)
        val guide = checkNotNull(Openings.load().find(lesson))
        for ((index, move) in guide.moves.withIndex().filter { it.index % 2 == 0 }) {
            waitForText("${guide.name}: play ${San.format(guide.positionAt(index), move)}")
            move("${move.from}", "${move.to}")
        }
        waitForText("You know the ${guide.name} now")
        assertThat(savedGames().single().game.moves.take(guide.moves.size)).isEqualTo(guide.moves)
        waitFor("the lesson to be remembered") { runBlocking { container.teaching.topics.first() }["lesson:$lesson"] == 1 }

        fromMenu("Professor Hoot")
        waitForText("Asleep: silent until the game is over").performClick()
        waitFor("silence") { compose.onAllNodesWithTag("coach").fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithText("Hint").assertDoesNotExist()
        waitFor("the choice to be kept") { runBlocking { container.settings.settings.first() }.coaching == Coaching.OFF }
        assertThat((savedGames().single().mode as GameMode.VersusComputer).coaching).isEqualTo(Coaching.OFF)
    }

    @Test
    fun `a finished game is gone over and counts towards progress`() {
        save("lost", "e4 e5 Bc4 Bc5 Nc3 Qh4 Nf3 Qxf2#")
        save("won", "e4 f6 d4 g5 Qh5#")
        openTab("Games")
        waitForText("Black wins by checkmate").performClick()
        waitForText("Review").performClick()
        waitForText("The game in short")
        waitFor("the turning points") { compose.onAllNodes(hasText("These moves mattered most:", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        waitForText("Allowing checkmate").performClick()
        waitForText("Nf3 is a serious mistake")
        waitForText("Play it through").performClick()
        waitForText("Use the arrows to step through it. Your game stays as it was.")
        val shown = compose.onAllNodes(isSelected()).fetchSemanticsNodes().size
        compose.onNodeWithContentDescription("Next move").performClick()
        assertThat(compose.onAllNodes(isSelected()).fetchSemanticsNodes().size).isEqualTo(shown)
        waitForText("Back to the game").performClick()
        waitForText("Nf3 is a serious mistake")
        waitForText("Overview").performClick()
        waitForText("The game in short")
        assertThat(savedGames().first { it.id == "lost" }.game.plies).hasSize(8)

        compose.onNodeWithContentDescription("Back").performClick()
        openTab("You")
        waitForText("After 26 more reviewed moves of your own, the coach can say something about your play.")
        waitForText("Review it").performClick()
        // Leaving the app in the middle only pauses the work.
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        waitForText("After 23 more reviewed moves of your own, the coach can say something about your play.")
        waitFor("nothing left to review") { compose.onAllNodes(hasText("Review it")).fetchSemanticsNodes().isEmpty() }
        waitFor("both reviews") { runBlocking { container.reviews.unreviewed.first().isEmpty() } }
    }

    @Test
    fun `a mistake from a game is practised until it is solved`() {
        save("lost", "e4 e5 Bc4 Bc5 Nc3 Qh4 Nf3 Qxf2#")
        openTab("You")
        waitForText("Review it").performClick()
        waitForText("Practise 1 position").performClick()
        waitForText("You went wrong here")
        waitForText("White is to move. Find something better than you played in your game.")
        // The same mistake again.
        move("g1", "f3")
        waitForText("Not yet")
        waitForText("Try again").performClick()
        waitForText("You went wrong here")
        move("d1", "e2")
        waitForText("Tell me more").performClick()
        waitForText("In your game it went like this: Nf3 is a serious mistake")
        val attempt = runBlocking { container.practice.attempts.first().single() }
        assertThat(attempt.outcome).isEqualTo(Outcome.WITH_HELP)

        // The game can be looked at, at the very move.
        waitForText("Open the game").performClick()
        waitForText("Overview")
        waitForText("Nf3 is a serious mistake")
        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("Next").performClick()
        waitForText("You solved 0 of 1 position on your own.")
        waitForText("Finish").performClick()
        waitForText("1 position in training")
        openTab("Play")
        waitForText("Play the computer")
        compose.onNodeWithText("Practise your mistakes").assertDoesNotExist()
    }

    @Test
    fun `every mistake has its place among the mistakes, and leads to a better move and to others like it`() {
        save("lost", "e4 e5 Bc4 Bc5 Nc3 Qh4 Nf3 Qxf2#")
        openTab("You")
        waitForText("Review it").performClick()
        waitForText("Practise 1 position")
        compose.onNodeWithTag("progress").performScrollToNode(hasText("Every serious one, and what has become of it."))
        tap("Your mistakes")
        waitForText("All · 1")
        compose.onNodeWithTag("mistakes").performScrollToNode(hasText("Do it better"))
        waitForText("More like this").performScrollTo().performClick()
        waitFor("a puzzle") { compose.onAllNodes(hasTestTag("status")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Leave").performClick()
        waitForText("Do it better").performScrollTo().performClick()
        waitForText("You went wrong here")
        compose.onNodeWithContentDescription("Back").performClick()
        // One that is not chosen is not shown.
        compose.onNodeWithTag("mistakes").performScrollToNode(hasText("New · 1"))
        waitForText("New · 1").performClick()
        compose.onNodeWithTag("mistakes").performScrollToNode(hasText("Do it better"))
    }

    @Test
    fun `what the coach knows can be erased`() {
        save("lost", "e4 e5 Bc4 Bc5 Nc3 Qh4 Nf3 Qxf2#")
        openTab("You")
        waitForText("Review it").performClick()
        waitForText("Practise 1 position")
        openSettings()
        waitForText("Forget what you know about me").performScrollTo().performClick()
        waitForText("Forget").performClick()
        waitFor("the review to be gone") { runBlocking { container.reviews.unreviewed.first() } == listOf("lost") }
        assertThat(savedGames()).hasSize(1)
        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("Review it")
    }

    @Test
    fun `a game can be played blindfold, and the pieces come back when asked for`() {
        startTwoPlayerGame()
        fromMenu("Play blindfold")
        compose.waitForIdle()
        compose.onNodeWithTag("square:e2").assertContentDescriptionEquals("e2, empty")
        move("e2", "e4")
        waitForText("Black to move")
        fromMenu("Show the pieces")
        compose.waitForIdle()
        compose.onNodeWithTag("square:e4").assertContentDescriptionEquals("e4, white pawn")
    }

    @Test
    fun `a game from another app is imported, reviewed and decided again`() {
        val pgn = "[White \"Ann\"]\n[Black \"Ben\"]\n[Date \"2020.02.03\"]\n\n1. e4 {Best by test} e5 2. Bc4 Nc6 3. Qh5 Nf6?? 4. Qxf7# 1-0"
        compose.activityRule.scenario.onActivity { it.startActivity(Intent(it, MainActivity::class.java).setAction(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, pgn)) }
        compose.activityRule.scenario.onActivity { container.received.value = shadowOf(it).nextStartedActivity }
        waitForText("1 game found")
        waitForText("Ben").performScrollTo().performClick()
        waitForText("Import 1 game").performClick()
        waitForText("Ann won")
        val record = savedGames().single()
        assertThat(record.mode).isEqualTo(GameMode.Imported("Ann", "Ben", Side.BLACK))
        assertThat(record.startedAtMillis).isLessThan(1_600_000_000_000)

        button("Review").performClick()
        waitForText("Decide again")
        compose.onNodeWithText("Play again").assertDoesNotExist()
        waitForText("Decide again").performClick()
        waitForText("What now?")
        // Something else than the knight move that lost.
        move("g7", "g6")
        waitForText("Next").performClick()
        waitForText("This time you found 1 of 1 by yourself.")
    }

    private fun tap(text: String) {
        waitForText(text)
        val nodes = compose.onAllNodes(hasText(text) and hasClickAction())
        nodes.onFirst().performScrollTo().performClick()
    }

    @Test
    fun `an opening is found, kept, and asked for by heart`() {
        openTab("Train")
        waitForText("Puzzle strength")
        compose.onNodeWithTag("training").performScrollToNode(hasText("Laboratory"))
        tap("Openings")
        waitForText("Find an opening").performTextInput("ponziani")
        tap("Ponziani Opening")
        waitForText("Keep for White").performClick()
        waitForText("Kept for White ✓")
        compose.onNodeWithContentDescription("Leave").performClick()
        waitForText("Find an opening")
        compose.onNodeWithText("ponziani").performTextClearance()
        tap("Go through 1 line")
        waitForText("You are White: Ponziani Opening. Play your line.")
        val line = runBlocking { container.notebook.repertoire.first() }.single()
        for (move in line.moves.filterIndexed { index, _ -> index % 2 == 0 }) {
            waitFor("White's turn for $move") { square("${move.from}").fetchSemanticsNode().config.contains(SemanticsActions.OnClick) }
            move("${move.from}", "${move.to}")
            waitFor("$move") { square("${move.to}").fetchSemanticsNode().config[SemanticsProperties.ContentDescription].first().contains("white") }
        }
        waitForText("Finish").performClick()
        waitForText("Well trained")
        assertThat(runBlocking { container.study.seenAt(); container.study.lessons.first() }.keys).containsExactly(line.lesson)
        tap("Back to training")
        waitForText("Learned")
    }

    @Test
    fun `what if - a game is explored with Stockfish, saved, and played on`() {
        save("lost", "e4 e5 Bc4 Bc5 Nc3 Qh4 Nf3 Qxf2#")
        openTab("Games")
        tap("Pip, level 1")
        waitForText("Pip won")
        fromMenu("What if?")
        waitForText("The game as it was played")
        waitForText("Back").performClick()
        waitForText("Back").performClick()
        // Instead of 4.Nf3, which lost.
        move("g2", "g3")
        waitForText("What if · 1 move from the game")
        waitForText("Back").performClick()
        compose.onNode(hasText("Stockfish") and isSelectable()).performClick()
        waitForText("Ask Stockfish").performClick()
        waitForText("Side by side")
        fromMenu("Save")
        waitForText("OK").performClick()
        waitFor("the note") { runBlocking { container.notebook.notes.first() }.isNotEmpty() }
        assertThat(savedGames().single().game.plies).hasSize(8)
        fromMenu("Play on against the computer")
        waitForText("Choose an opponent")
    }

    @Test
    fun `a position is set up and played from`() {
        openTab("Train")
        waitForText("Puzzle strength")
        compose.onNodeWithTag("training").performScrollToNode(hasText("Laboratory"))
        tap("What if?")
        waitForText("Set up a position").performClick()
        waitForText("Clear").performClick()
        for ((piece, at) in listOf("white king" to "e1", "black king" to "e8", "white pawn" to "e2", "black queen" to "a5")) {
            compose.onNode(hasContentDescription(piece) and isSelectable()).performClick()
            square(at).performSemanticsAction(SemanticsActions.OnClick)
        }
        // In check, so it has to be White's turn; without the queen it does not matter.
        waitForText("Black to move").performClick()
        waitForText("White is in check, so it has to be White’s move.")
        button("Ask Stockfish").assertIsNotEnabled()
        waitForText("White to move").performClick()
        waitForText("Try moves").performClick()
        waitForText("Moves")
        fromMenu("Play on against the computer")
        waitForText("Choose an opponent")
        waitForText("Play Clover").performClick()
        waitForText("You are in check")
        assertThat(savedGames().single().game.start.fen).startsWith("4k3/8/8/q7/8/8/4P3/4K3 w")
    }

    @Test
    fun `Stockfish is asked about a position that was set up, and a what if stands beside its answer`() {
        waitForText("Set up a position").performScrollTo().performClick()
        waitForText("Clear").performClick()
        for ((piece, at) in listOf("white king" to "g1", "black king" to "g8", "black pawn" to "f7", "black pawn" to "g7", "black pawn" to "h7", "white rook" to "e1", "white pawn" to "a2")) {
            compose.onNode(hasContentDescription(piece) and isSelectable()).performClick()
            square(at).performSemanticsAction(SemanticsActions.OnClick)
        }
        button("Ask Stockfish").performClick()
        waitForText("Best: Re8#")
        // What if the pawn goes first?
        move("a2", "a4")
        waitFor("the comparison") { compose.onAllNodes(hasTestTag("own")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Both one move on").performScrollTo().performClick()
        waitForText("After 2 moves")
        // Its move takes the place of the pawn's, and ends the game.
        compose.onNodeWithTag("better").performScrollTo().performClick()
        waitForText("The game would be over here.")
        // The way back leads to the pieces, to change something and ask again.
        compose.onNodeWithContentDescription("Leave").performClick()
        waitForText("Clear")
        square("e1").assertContentDescriptionEquals("e1, white rook")
    }

    @Test
    fun `a move made after asking Stockfish during a game does not count as the player's own`() {
        save("looked up", "e4 e5 Qh5 Nc6 Bc4 Nf6")
        waitForText("Continue").performClick()
        waitForText("Your move")
        fromMenu("Set up a position")
        waitForText("Ask Stockfish").performClick()
        waitForText("Best: Qxf7#")
        repeat(2) { compose.onNodeWithContentDescription("Leave").performClick(); compose.waitForIdle() }
        waitForText("Your move")
        move("h5", "f7")
        waitForText("You won")
        waitForText("Review").performClick()
        waitFor("the review") { runBlocking { container.reviews.player.first() }.helpedMoves == 1 }
    }

    @Test
    fun `castling can be switched off for a position, and a king that has moved in the game has lost it already`() {
        // White's king went for a walk and came back. Black has not moved king or rooks.
        save("walk", "e4 e5 Nf3 Nc6 Bc4 Nf6 Ke2 Bc5 Ke1 d6")
        waitForText("Continue").performClick()
        waitForText("Your move")
        fromMenu("Set up a position")
        val white = waitForText("White may castle").performScrollTo()
        white.assertIsOff()
        waitForText("Black may castle").performScrollTo().assertIsOn().performClick()
        compose.onNodeWithText("Black may castle").assertIsOff()
        button("Try moves").performClick()
        waitForText("Moves")
        // The king cannot go two squares: the board takes it for a touch on an empty square.
        move("e1", "g1")
        compose.waitForIdle()
        square("e1").assertContentDescriptionEquals("e1, white king")
        compose.onNodeWithContentDescription("Leave").performClick()
        // Somebody may know better.
        waitForText("White may castle").performScrollTo().performClick().assertIsOn()
        button("Try moves").performClick()
        waitForText("Moves")
        move("e1", "g1")
        waitFor("castling") { square("g1").fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single() == "g1, white king" }
        square("f1").assertContentDescriptionEquals("f1, white rook")
    }

    @Test
    fun `an opening is played with Professor Hoot, who shows the answers and then asks for them`() {
        waitForText("Openings and their counters").performScrollTo().performClick()
        waitForText("Every opening")
        compose.onNodeWithContentDescription("Your side").performClick()
        // The openings change places with the side.
        waitForText("He begins with whatever he likes, and you answer")
        compose.onNodeWithTag("list").performScrollToNode(hasText("Italian Game"))
        tap("Italian Game")
        waitForText("This is new.", substring = true)
        waitFor("the answers") { compose.onAllNodes(hasTestTag("answer:g8f6")).fetchSemanticsNodes().isNotEmpty() }
        move("g8", "f6")
        waitForText("I play 4", substring = true)
        // Back to where it was: now he wants to hear it.
        waitFor("his move") { compose.onAllNodes(hasText("Back") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        button("Back").performClick()
        waitForText("You have seen this.", substring = true)
        move("f8", "c5")
        waitForText("3…\u00a0Bc5 is right")
        waitForText("Go on").performClick()
        waitForText("I play 4", substring = true)
        // A move that is in no book is judged by Stockfish.
        move("e8", "f8")
        waitForText("Take it back").performClick()
        compose.onNodeWithContentDescription("Leave").performClick()
        compose.onNodeWithTag("list").performScrollToNode(hasText("Italian Game"))
        waitForText("1 of ", substring = true)
    }

    private fun startAmbush(name: String) {
        openTab("Train")
        waitForText("Puzzle strength")
        compose.onNodeWithTag("training").performScrollToNode(hasText("Ambushes"))
        tap("Ambushes")
        waitFor("the list") { compose.onAllNodes(hasTestTag("list")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("list").performScrollToNode(hasText(name))
        compose.onNodeWithText(name).performClick()
        waitForText("Something is lurking here")
    }

    @Test
    fun `an ambush is fallen for, explained and practised, and walked past the next time`() {
        runBlocking { container.settings.update { it.copy(coaching = Coaching.HINTS) } }
        startAmbush("Forks")
        val first = savedGames().single()
        val ambush = Ambush.of((first.mode as GameMode.VersusComputer).opening)!!
        val slip = ambush.line.first()
        move("${slip.from}", "${slip.to}")
        waitForText("That was the ambush")
        waitFor("the punishment") { savedGames().single().game.moves == ambush.line.take(2) }
        waitForText("Practise this").performClick()
        waitForText("Forks")
        compose.onNodeWithContentDescription("Leave").performClick()
        waitForText("That was the ambush")
        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("Walked past 0 of 1")

        // Another one, and this time with care.
        compose.onNodeWithText("Forks").performClick()
        waitForText("Something is lurking here")
        val second = savedGames().first { it.id != first.id }
        assertThat(second.mode).isNotEqualTo(first.mode)
        val position = second.game.position
        val good = runBlocking { container.analyst.evaluate(position, emptyList(), Effort.LIVE) }.lines.map { it.move }.first { it != Ambush.of((second.mode as GameMode.VersusComputer).opening)!!.line.first() && it.promotion == null }
        move("${good.from}", "${good.to}")
        waitForText("You walked past it")
        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("Walked past 1 of 2")
    }

    @Test
    fun `an ambush is explained even by a teacher with much to say`() {
        runBlocking { container.settings.update { it.copy(coaching = Coaching.EVERYTHING) } }
        startAmbush("Forks")
        val ambush = Ambush.of((savedGames().single().mode as GameMode.VersusComputer).opening)!!
        val slip = ambush.line.first()
        move("${slip.from}", "${slip.to}")
        // Stopped first, like at any other mistake.
        waitForText("Have another look")
        waitForText("Play on").performClick()
        waitForText("That was the ambush")
        waitFor("the punishment") { savedGames().single().game.moves == ambush.line.take(2) }
        compose.mainClock.advanceTimeBy(3_000)
        waitForText("Practise this")
    }

    @Test
    fun `an endgame is won against Stockfish, and comes back`() {
        openTab("Train")
        waitForText("Puzzle strength")
        compose.onNodeWithTag("training").performScrollToNode(hasText("On the board"))
        tap("Endgames")
        waitForText("Two rooks").performClick()
        waitForText("Give checkmate.")
        val endgame = container.endgames.first()
        var game = Game.new(endgame.position)
        // Somebody who knows how it is done.
        while (!game.isOver) {
            val move = runBlocking { container.analyst.evaluate(game.start, game.moves, Effort.LIVE) }.lines.first().move
            waitFor("the turn for $move") { square("${move.from}").fetchSemanticsNode().config.contains(SemanticsActions.OnClick) }
            move("${move.from}", "${move.to}")
            game = game.play(move)
            if (game.isOver) break
            // Two who ask at once can get two answers that are equally good. So the app asks first, and here its answer is read again.
            waitFor("the answer to $move") { compose.onAllNodes(hasText("Hint") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
            game = game.play(runBlocking { container.analyst.evaluate(game.start, game.moves, Effort.LIVE) }.lines.first().move)
        }
        waitForText("Well done!")
        waitFor("the record") { runBlocking { container.study.lessons.first() }[endgame.lesson]?.isLearned == true }
        waitForText("Next").performClick()
        waitForText("King and queen")
    }

    @Test
    fun `a famous game is guessed along`() {
        openTab("Train")
        waitForText("Puzzle strength")
        compose.onNodeWithTag("training").performScrollToNode(hasText("On the board"))
        tap("Famous games")
        compose.onNodeWithTag("list").performScrollToNode(hasText("Eleven Moves"))
        compose.onNodeWithText("Eleven Moves").performClick()
        waitForText("Have a look")
        // On through the opening, to the first question.
        waitFor("the first question") {
            val isAsked = compose.onAllNodes(hasText("Answer the check and get a piece out.")).fetchSemanticsNodes().isNotEmpty()
            if (!isAsked) compose.onAllNodes(hasText("Next") and hasClickAction() and isEnabled()).let { if (it.fetchSemanticsNodes().isNotEmpty()) it.onFirst().performClick() }
            isAsked
        }
        waitFor("White's turn") { square("c1").fetchSemanticsNode().config.contains(SemanticsActions.OnClick) }
        move("c1", "d2")
        waitForText("With a gain of time, as the queen has to move again.")
    }

    @Test
    fun `a plan written during a game is quoted in its review and waits in the journal`() {
        val mode = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_1, takebacksAllowed = false)
        val moves = listOf("e4", "e5", "Bc4", "Nc6", "Qh5", "Nf6")
        container.games.save(GameRecord("written", mode, moves.fold(Game.new()) { game, san -> game.play(San.parse(game.position, san)!!) }, 1, System.currentTimeMillis()))
        waitForText("Continue")
        compose.onNodeWithText("Continue").performScrollTo().performClick()
        waitFor("the board") { compose.onAllNodes(hasTestTag("board")).fetchSemanticsNodes().isNotEmpty() }
        fromMenu("Write in the journal")
        waitFor("the page") { compose.onAllNodes(hasTestTag("entry")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("entry").performTextInput("Queen and bishop, both at f7")
        button("Done").performScrollTo().performClick()

        waitFor("the game") { compose.onAllNodes(hasTestTag("square:h5"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        move("h5", "f7")
        waitForText("Review").performClick()
        waitForText("The game in short")
        for (way in listOf("Previous move", "Next move")) {
            compose.onNodeWithContentDescription(way).performClick()
            compose.waitForIdle()
        }
        waitForText("You wrote: “Queen and bishop, both at f7”")
        compose.onNodeWithContentDescription("Back").performClick()

        openTab("You")
        waitFor("the page") { compose.onAllNodes(hasTestTag("progress")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("progress").performScrollToNode(hasText("Journal"))
        waitForText("1 entry")
        tap("Journal")
        waitForText("Queen and bishop, both at f7").performClick()
        waitForText("Try it out")
        compose.onNodeWithTag("entry").performTextInput(" and nowhere else")
        // Leaving in whatever way keeps what was written.
        compose.onNodeWithContentDescription("Back").performClick()
        waitForText("nowhere else", substring = true).performClick()
        compose.onNodeWithContentDescription("Delete").performClick()
        waitForText("Delete this entry?")
        compose.onAllNodes(hasText("Delete") and hasClickAction()).onLast().performClick()
        waitForText("only for you", substring = true)
        waitFor("the empty journal") { runBlocking { container.journal.entries.first() }.isEmpty() }
    }

    @Test
    fun `a game dropped onto the window is imported, but not one of its own`() {
        waitForText("Play a friend")
        fun clip(text: String) = ClipData.newPlainText("game", text)
        val screen = compose.activity.window.decorView
        fun drag(action: Int, text: String, own: Any? = null): Boolean {
            val event = Shadow.newInstanceOf(DragEvent::class.java)
            for ((name, value) in listOf("mAction" to action, "mX" to 100f, "mY" to 100f, "mClipDescription" to clip(text).description, "mClipData" to clip(text), "mLocalState" to own)) {
                ReflectionHelpers.setField(event, name, value)
            }
            return compose.runOnUiThread { screen.dispatchDragEvent(event) }
        }
        val pgn = "[White \"Ann\"]\n[Black \"Ben\"]\n\n1. e4 e5 2. Nf3 1-0"
        drag(DragEvent.ACTION_DRAG_STARTED, pgn, own = DRAGGED_GAME)
        drag(DragEvent.ACTION_DROP, pgn, own = DRAGGED_GAME)
        drag(DragEvent.ACTION_DRAG_ENDED, pgn, own = DRAGGED_GAME)
        assertThat(container.received.value).isNull()
        drag(DragEvent.ACTION_DRAG_STARTED, pgn)
        drag(DragEvent.ACTION_DRAG_LOCATION, pgn)
        waitForText("Drop it here to import the games")
        drag(DragEvent.ACTION_DROP, pgn)
        drag(DragEvent.ACTION_DRAG_ENDED, pgn)
        waitForText("1 game found")
        assertThat(compose.onAllNodes(hasText("Drop it here to import the games")).fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun `a game can be started and played with the keyboard alone`() {
        waitForText("Play a friend")
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        // A window keeps the mode it was opened in.
        compose.activityRule.scenario.recreate()
        waitForText("Play a friend")
        fun press(key: Key) {
            compose.onRoot().performKeyInput { pressKey(key) }
            compose.waitForIdle()
        }

        /** Presses Tab until the control with this name has the keyboard. */
        fun goTo(name: String) {
            repeat(60) {
                val focused = compose.onAllNodes(isFocused()).fetchSemanticsNodes()
                if (focused.any { node -> node.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text == name } }) return
                press(Key.Tab)
            }
            throw AssertionError("The keyboard does not reach “$name”")
        }
        goTo("Play a friend")
        press(Key.Enter)
        waitForText("Start game")
        goTo("Start game")
        press(Key.Enter)
        waitForText("White to move")
        compose.onNodeWithTag("board").requestFocus()
        // From e4 down to e2, and back up again.
        for (key in listOf(Key.DirectionDown, Key.DirectionDown, Key.Enter, Key.DirectionUp, Key.DirectionUp, Key.Enter)) press(key)
        waitForText("Black to move")
        InstrumentationRegistry.getInstrumentation().setInTouchMode(true)
    }

    @Test
    fun `Android can list the keys`() {
        val groups = mutableListOf<KeyboardShortcutGroup>()
        compose.activity.onProvideKeyboardShortcuts(groups, null, 0)
        assertThat(groups.last().items.map { "${it.label}" }).containsAtLeast("Take back", "Ask for a hint", "Turn the board")
    }

    @Test
    fun `everything is saved to a file and comes back from it`() {
        val context = compose.activity
        val file = Uri.parse("content://files/backup.zip")
        val written = ByteArrayOutputStream()
        val game = GameRecord("kept", GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_1, true), Game.new().play(Move.parseUci("e2e4")), 1, 2)
        container.games.save(game)
        container.journal.save(JournalEntry("kept", EntryKind.IDEA, "A thought", 5))
        shadowOf(context.contentResolver).registerOutputStream(file, written)
        openSettings()
        button("Save everything").performScrollTo().performClick()
        val asked = shadowOf(context).nextStartedActivityForResult
        assertThat(asked.intent.action).isEqualTo(Intent.ACTION_CREATE_DOCUMENT)
        shadowOf(context).receiveResult(asked.intent, Activity.RESULT_OK, Intent().setData(file))
        waitFor("the file") { written.size() > 0 && runBlocking { container.games.loadAll() }.isNotEmpty() && ShadowToast.getTextOfLatestToast()?.startsWith("Saved: 1 game") == true }

        container.games.delete("kept")
        container.journal.delete("kept")
        shadowOf(context.contentResolver).registerInputStream(file, written.toByteArray().inputStream())
        button("Restore from a file").performScrollTo().performClick()
        val opening = shadowOf(context).nextStartedActivityForResult
        shadowOf(context).receiveResult(opening.intent, Activity.RESULT_OK, Intent().setData(file))
        waitForText("Add it, or replace everything?")
        assertThat(runBlocking { container.games.loadAll() }).isEmpty()
        button("Add to mine").performClick()
        waitFor("what was added") { ShadowToast.getTextOfLatestToast() == "Everything in it was here already." }
        // What was deleted stays deleted when it is added, but comes back when everything is replaced.
        assertThat(runBlocking { container.games.loadAll() }).isEmpty()

        shadowOf(context.contentResolver).registerInputStream(file, written.toByteArray().inputStream())
        button("Restore from a file").performScrollTo().performClick()
        val again = shadowOf(context).nextStartedActivityForResult
        shadowOf(context).receiveResult(again.intent, Activity.RESULT_OK, Intent().setData(file))
        waitForText("Add it, or replace everything?")
        button("Replace").performClick()
        waitFor("the game") { runBlocking { container.games.loadAll() }.singleOrNull() == game }
        waitFor("a new beginning") { context.isFinishing }
        assertThat(runBlocking { container.journal.entries.first() }.single().text).isEqualTo("A thought")
    }

    @Test
    fun `puzzles can be trained, and the strength is kept`() {
        compose.onNode(hasText("Train") and isSelectable()).performClick()
        waitForText("Solve ten puzzles").performClick()
        waitForText("Hint")
        repeat(10) { number ->
            // Hint, which piece, and the solution.
            for (help in listOf("Hint", "Which piece?", "Show me")) waitFor(help) {
                val button = compose.onAllNodes(hasText(help) and hasClickAction() and isEnabled())
                button.fetchSemanticsNodes().isNotEmpty().also { if (it) button.onFirst().performClick() }
            }
            val next = if (number == 9) "Finish" else "Next"
            waitFor(next) {
                val button = compose.onAllNodes(hasText(next) and hasClickAction() and isEnabled())
                button.fetchSemanticsNodes().isNotEmpty().also { if (it) button.onFirst().performClick() }
            }
        }
        waitForText("Well trained")
        waitForText("Back to training").performScrollTo().performClick()
        waitForText("Solve ten puzzles")
        val tries = runBlocking { container.study.tries.first() }
        assertThat(tries).hasSize(10)
        waitForText("400")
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
    fun `the icons at the top stay dark on a light page when a phone in dark colours is unfolded`() {
        runBlocking { container.settings.update { it.copy(themeMode = ThemeMode.LIGHT) } }
        val window = compose.activity.window
        val bars = WindowInsetsControllerCompat(window, window.decorView)
        waitFor("dark icons") { bars.isAppearanceLightStatusBars }
        compose.runOnIdle { RuntimeEnvironment.setQualifiers("+night") }
        compose.runOnIdle { window.decorView.dispatchConfigurationChanged(Configuration(compose.activity.resources.configuration).apply { uiMode = UI_MODE_NIGHT_YES }) }
        compose.waitForIdle()
        assertThat(bars.isAppearanceLightStatusBars).isTrue()
        assertThat(bars.isAppearanceLightNavigationBars).isTrue()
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
        waitFor("the result") { compose.onNode(hasText("Black won") and hasAnyAncestor(hasTestTag("result"))).isDisplayed() }
        assertThat(runBlocking { container.reviews.unreviewed.first() }).isEmpty()
        for (help in listOf("Hint", "Review", "Evaluation", "Best", "Stockfish")) {
            compose.onAllNodes(hasText(help, substring = true) or hasContentDescription(help, substring = true)).assertCountEquals(0)
        }

        button("Home").performClick()
        waitForText("Play the computer")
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
        waitForText("A good first opponent")
        compose.onNodeWithText("Continue").assertDoesNotExist()
    }

    @Test
    fun `an opponent can be picked on the first page`() {
        waitForText("Play the computer")
        compose.onNode(hasText("Opponents") and isSelectable()).performClick()
        waitForText("Talon").performScrollTo().performClick()
        waitForText("Play Talon").performClick()
        waitForText("Your move")
        val mode = savedGames().single().mode as GameMode.VersusComputer
        assertThat(mode.level).isEqualTo(ComputerLevel.LEVEL_7)
    }

    @Test
    fun `the Twin learns from the player's games and then plays their opening`() {
        val random = Random(4)
        val opening = listOf("b2b3" to 0, "c1b2" to 2, "e2e3" to 4)
        repeat(Twin.GAMES_NEEDED) { number ->
            var game = Game.new()
            while (game.plies.size < 56 && !game.isOver) {
                val wanted = opening.firstOrNull { it.second == game.plies.size }?.let { Move.parseUci(it.first) }?.takeIf(game.position::isLegal)
                game = game.play(wanted ?: game.position.legalMoves.random(random))
            }
            if (!game.isOver) game = game.agreeDraw()
            container.games.save(GameRecord("own$number", GameMode.Imported("Me", "Ben", Side.WHITE), game, number.toLong(), number.toLong()))
        }
        // It is on the first page until they have met.
        waitForText("At your level").performScrollTo()
        waitForText("Learned from ${Twin.GAMES_NEEDED} games", substring = true).performClick()
        waitForText("At your level")
        waitForText("Black").performScrollTo().performClick()
        waitForText("Play Your Twin").performClick()
        waitFor("the Twin's first move") { savedGames().any { (it.mode as? GameMode.VersusComputer)?.style == Style.TWIN && it.game.plies.size == 1 } }
        // The Twin varies as people do. After so few games it plays their only opening about five times in six.
        assertThat(savedGames().single { it.mode is GameMode.VersusComputer }.game.moves.single().uci).isEqualTo("b2b3")

        fromMenu("Resign")
        waitForText("Resign this game?")
        compose.onAllNodes(hasText("Resign") and hasClickAction()).onLast().performClick()
        waitFor("the end of the game") { savedGames().all { it.game.isOver } }
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNode(hasText("Opponents") and isSelectable()).performClick()
        waitForText("At your level · Won 0, drawn 0, lost 1")
    }

    @Test
    fun `a game against the computer can be played on the clock, and be offered as a draw`() {
        waitForText("Play the computer").performClick()
        // Nothing is known about the player yet, so they are asked, and get an opponent to match.
        tap("I play now and then")
        tap("5 minutes")
        waitForText("Play Miso").performClick()
        waitForText("Your move")
        move("e2", "e4")
        waitFor("the answer") { savedGames().single().game.plies.size == 2 }
        val record = savedGames().single()
        val mode = record.mode as GameMode.VersusComputer
        assertThat(mode.timeControl).isEqualTo(TimeControl(5))
        assertThat(mode.takebacksAllowed).isFalse()
        assertThat(record.game.plies.last().thinkTimeMillis).isGreaterThan(0)
        for (side in Side.entries) compose.onNodeWithTag("clock:$side").assertExists()

        waitForText("Your move")
        button("Offer a draw").performClick()
        waitForText("Offer a draw?")
        button("Offer").performClick()
        waitForText("Miso would rather play on.")
        move("d2", "d4")
        waitFor("the next answer") { savedGames().single().game.plies.size == 4 }
        assertThat(runBlocking { container.experience.first() }).isEqualTo(Experience.SOMETIMES)
    }

    @Test
    fun `the computer plays the style and the opening that were asked for`() {
        waitForText("Play the computer").performClick()
        waitForText("Gambler").performScrollTo().performClick()
        waitForText("Whatever comes").performScrollTo().performClick()
        waitForText("White chooses it")
        compose.onNodeWithTag("openings").performScrollToNode(hasText("Dutch Defence"))
        compose.onNodeWithText("Dutch Defence").performClick()
        waitForText("Play Clover").performClick()
        waitForText("Your move")
        move("d2", "d4")
        waitFor("the Dutch Defence") { savedGames().single().game.moves.getOrNull(1)?.uci == "f7f5" }
        val mode = savedGames().single().mode as GameMode.VersusComputer
        assertThat(mode.style).isEqualTo(Style.GAMBITEER)
        assertThat(mode.opening).isEqualTo("dutch")
        // Whoever has chosen an opening is not offered another.
        waitForText("Level 2 · Gambler")
    }

    @Test
    fun `friends can play with clocks and no way to take back moves`() {
        waitForText("Play the computer")
        compose.onNode(hasText("Friend") and isSelectable()).performClick()
        waitForText("3 minutes + 2 s").performScrollTo().performClick()
        waitForText("Start game").performClick()
        waitForText("White to move")
        move("d2", "d4")
        waitForText("Black to move")
        waitFor("White's clock to be set") { compose.onAllNodesWithTag("clock:WHITE").fetchSemanticsNodes().isNotEmpty() }
        assertThat((savedGames().single().mode as GameMode.TwoPlayers).timeControl).isEqualTo(TimeControl(3, 2))
        compose.onNode(hasText("Take back")).assertDoesNotExist()
        button("Draw").performClick()
        waitForText("Agree").performClick()
        waitFor("the draw") { savedGames().single().game.result?.reason == EndReason.AGREEMENT }
    }

    @Test
    fun `the board can be laid flat and set up again during a game`() {
        startTwoPlayerGame()
        val leaning = compose.onNodeWithTag("board").fetchSemanticsNode().size
        val view = compose.onNodeWithContentDescription("Board view").assertIsOn()
        view.performClick()
        waitFor("the flat board") { compose.onNodeWithTag("board").fetchSemanticsNode().size.let { it.width == it.height } }
        move("d2", "d4")
        waitForText("Black to move")
        assertThat(runBlocking { container.settings.settings.first() }.tiltedBoard).isFalse()
        // It can be pulled over, too.
        view.assertIsOff().performTouchInput { swipeRight() }
        waitFor("the table") { compose.onNodeWithTag("board").fetchSemanticsNode().size == leaning }
        square("d4").assertContentDescriptionEquals("d4, white pawn")
    }

    @Test
    fun `the board on the table can be tilted during a game, and stays that way`() {
        fun kept() = runBlocking { container.settings.settings.first() }.boardAngle
        fun shape() = compose.onNodeWithTag("board").fetchSemanticsNode().size.let { it.height.toFloat() / it.width }
        startTwoPlayerGame()
        val usual = shape()
        compose.onNodeWithContentDescription("More actions").performClick()
        waitForText("Angle of view").performClick()
        waitForText("Along the table")
        val slider = compose.onNodeWithContentDescription("Angle of view")
        fun drag(from: Float, to: Float) = slider.performTouchInput { swipe(Offset(width * from, centerY), Offset(width * to, centerY), 600) }
        // From 40 to 75 degrees, with 57 near the middle.
        drag(0.5f, 0.15f)
        waitFor("the angle to be kept") { kept() in 43..47 }
        waitFor("the board to follow") { shape() < usual - 0.05f }
        drag(0.15f, 0.85f)
        waitFor("the angle to be kept again") { kept() in 68..72 }
        waitFor("the board to follow the other way") { shape() > usual + 0.03f }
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
        openSettings()
        waitForText("Ink").performScrollTo().performClick()
        waitForText("Slate").performScrollTo().performClick()
        waitForText("Club plastic").performScrollTo().performClick()
        waitForText("Largest").performScrollTo().performClick()
        waitFor("the settings to be stored") {
            val stored = runBlocking { container.settings.settings.first() }
            stored.appColors == AppColors.INK && stored.boardColors == BoardColors.SLATE && stored.carvedStyle == CarvedStyle.CLUB && stored.textScale == 1.3f
        }
        fun angle() = runBlocking { container.settings.settings.first() }.boardAngle
        compose.onNodeWithContentDescription("Angle of view").performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(66f) }
        waitFor("the angle to be stored") { angle() == 66 }
        waitForText("Back to the usual angle").performScrollTo().performClick()
        waitFor("the usual angle") { angle() == 57 }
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

    @Test
    fun `a game on a real board is written down without any help, then named, dated and reviewed`() {
        waitForText("Friend").performScrollTo().performClick()
        waitForText("Record a game").performScrollTo().performClick()
        waitForText("Make every move here too")
        move("f2", "f3")
        move("e7", "e5")
        waitForText("White to move")
        compose.onNodeWithContentDescription("More actions").performClick()
        waitForText("Name, date and players")
        for (help in listOf("What if?", "Set up a position", "Review", "Resign")) compose.onNodeWithText(help).assertDoesNotExist()
        button("Turn the board").performClick()
        // Everything is kept at once, and goes on after a pause.
        waitFor("the moves") { savedGames().singleOrNull()?.game?.plies?.size == 2 }
        compose.onNodeWithContentDescription("Back").performClick()
        openTab("Play")
        waitForText("Today").performScrollTo().performClick()
        waitForText("Continue").performScrollTo().performClick()
        waitForText("White to move")
        move("g2", "g4")
        waitForText("Black to move")

        button("Finish").performClick()
        waitForText("Name of the game").performTextReplacement("Club evening")
        compose.onNode(hasText("White") and isSelectable()).performScrollTo().performClick()
        waitForText("Opponent’s name").performTextReplacement("Ben")
        button("Save").assertIsNotEnabled()
        compose.onNode(hasText("Black won") and isSelectable()).performScrollTo().performClick()
        button("Save").performScrollTo().performClick()
        waitForText("Ben won")
        val record = savedGames().single()
        assertThat(record.mode).isEqualTo(GameMode.Imported("", "Ben", Side.WHITE, "Club evening"))
        assertThat(record.game.moves).hasSize(3)
        waitForText("Review").performClick()
        waitFor("the review") { runBlocking { container.reviews.load(record) } != null }
        compose.onNodeWithContentDescription("Back").performClick()
        openTab("Games")
        waitForText("Club evening")
        waitForText("You – Ben")
    }

    @Test
    fun `a position is saved with a name, renamed, and found again with its pieces`() {
        waitForText("Set up a position").performScrollTo().performClick()
        waitForText("Clear").performClick()
        for ((piece, at) in listOf("white king" to "e1", "black king" to "e8", "white pawn" to "e2")) {
            compose.onNode(hasContentDescription(piece) and isSelectable()).performClick()
            square(at).performSemanticsAction(SemanticsActions.OnClick)
        }
        waitForText("Save with a name").performScrollTo().performClick()
        waitForText("Name").performTextReplacement("King and pawn")
        button("OK").performClick()
        waitForText("Saved as “King and pawn”")
        waitForText("Saved positions").performScrollTo().performClick()
        waitForText("King and pawn")
        compose.onNodeWithContentDescription("More about King and pawn").performClick()
        waitForText("Give it another name").performClick()
        waitForText("Name").performTextReplacement("Lesson with Ben")
        button("OK").performClick()
        waitForText("Lesson with Ben")
        compose.onNodeWithContentDescription("More about Lesson with Ben").performClick()
        waitForText("Change the pieces").performClick()
        waitForText("Saved as “Lesson with Ben”")
        square("e2").assertContentDescriptionEquals("e2, white pawn")
        assertThat(runBlocking { container.notebook.notes.first() }.single().tree.start.fen).startsWith("4k3/8/8/8/8/8/4P3/4K3 w")
    }

    @Test
    fun `whoever has updated from an earlier version keeps everything, and is asked once for a username`() {
        save("old", "e4 e5")
        // The app was there before.
        compose.onNodeWithTag("greeting").assertDoesNotExist()
        shadowOf(compose.activity.packageManager).getInternalMutablePackageInfo(compose.activity.packageName).apply { firstInstallTime = 1_000; lastUpdateTime = 2_000 }
        openTab("Games")
        openTab("Play")
        waitForText("New: your devices can share everything")
        button("Use this name").assertIsNotEnabled()
        compose.onNodeWithTag("username").performTextInput("Ann")
        button("Use this name").performClick()
        waitFor("the answer") { compose.onAllNodes(hasTestTag("greeting")).fetchSemanticsNodes().isEmpty() }
        assertThat(savedGames().single().id).isEqualTo("old")

        openSettings()
        waitForText("You are “Ann”").performScrollTo()
        // Android 17 wants to be asked first.
        waitForText("Android does not let the app talk to devices nearby.")
        shadowOf(compose.activity.application).grantPermissions(LocalSync.PERMISSION)
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED).moveToState(Lifecycle.State.RESUMED)
        waitForText("No other device yet.", substring = true)
        compose.onNodeWithTag("place").performScrollTo().performTextInput("8.8.8")
        button("Search there").performScrollTo().performClick()
        waitForText("That is no private network. It has to look like 192.168.1 or 10.8.0.5.")
        button("Turn it off").performScrollTo().performClick()
        waitFor("the end of it") { container.sync.state.value.run { username == null && hasAnswered == true } }
    }

    @Test
    fun `saving battery lets the screen turn off, and the phone's own battery saver can begin it`() {
        fun isKeptOn() = compose.activity.window.decorView.let { root -> generateSequence(listOf(root)) { views -> views.flatMap { (it as? ViewGroup)?.children?.toList().orEmpty() }.ifEmpty { null } }.flatten().any { it.keepScreenOn } }
        startTwoPlayerGame()
        assertThat(isKeptOn()).isTrue()
        assertThat(compose.activity.window.attributes.preferredRefreshRate).isEqualTo(0f)

        val power = compose.activity.getSystemService(PowerManager::class.java)
        shadowOf(power).setIsPowerSaveMode(true)
        compose.activity.application.sendBroadcast(Intent(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED))
        waitFor("the phone's battery saver") { container.saving.isOn.value && !isKeptOn() }
        assertThat(compose.activity.window.attributes.preferredRefreshRate).isEqualTo(60f)
        // The player has the last word.
        container.change { it.copy(batterySaving = BatterySaving.OFF) }
        waitFor("the player's wish") { !container.saving.isOn.value && isKeptOn() }
        shadowOf(power).setIsPowerSaveMode(false)
        container.change { it.copy(batterySaving = BatterySaving.ON) }
        waitFor("saving at all times") { !isKeptOn() }
    }
}
