package com.chessforge.app

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.toSize
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.chess.MoveTree
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.data.AppColors
import com.chessforge.data.EntryKind
import com.chessforge.data.JournalEntry
import com.chessforge.data.ThemeMode
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.Seating
import com.chessforge.player.Confidence
import com.chessforge.player.Outcome
import com.chessforge.testing.untranslated
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Visits every screen outside the game itself in windows from a folded phone to a large tablet. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(application = TestApplication::class)
class ScreensTest(private val name: String, private val qualifiers: String, private val theme: ThemeMode, private val colors: AppColors) {

    @get:Rule(order = 0)
    val display = object : ExternalResource() {
        override fun before() = RuntimeEnvironment.setQualifiers(qualifiers)
    }

    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    private val translated by lazy { Translated(compose.activity) }
    private fun says(text: String, substring: Boolean = false) = translated.says(text, substring)
    private fun describes(text: String) = translated.describes(text)

    private fun waitForText(text: String) =
        compose.waitUntil("“$text”", 20_000) { compose.onAllNodes(says(text)).fetchSemanticsNodes().isNotEmpty() }

    private fun openTab(name: String) = compose.onNode(says(name) and isSelectable()).performClick()

    private fun openSettings() {
        compose.onNode(says("You") and isSelectable()).performClick()
        compose.waitUntil(60_000) { compose.onAllNodes(hasTestTag("progress")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("progress").performScrollToIndex(0)
        compose.onNode(says("Settings")).performClick()
    }

    @Test
    fun `every screen fits`() {
        val container = (compose.activity.application as ChessForgeApplication).container
        runBlocking { container.settings.update { it.copy(themeMode = theme, appColors = colors) } }
        waitForText("A good first opponent")
        check("home, first time")
        for (page in listOf("Opponents", "Friend", "Today")) {
            openTab(page)
            compose.waitForIdle()
            if (page != "Today") check("home, ${page.lowercase()}")
        }
        openTab("Learn")
        waitForText("Next lesson")
        check("academy, first time")
        openTab("Train")
        waitForText("Puzzle strength")
        check("training, first time")
        openTab("You")
        waitForText("Your plan")
        check("progress, first time")
        openTab("Play")

        val opera = "e4 e5 Nf3 d6 d4 Bg4 dxe5 Bxf3 Qxf3 dxe5 Bc4 Nf6 Qb3 Qe7 Nc3 c6 Bg5 b5"
        val computer = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true)
        container.games.save(GameRecord("a", GameMode.TwoPlayers("Ann", "Ben", Seating.FIXED), game("f3 e5 g4 Qh4#"), DAY, DAY))
        container.games.save(GameRecord("b", GameMode.VersusComputer(Side.BLACK, ComputerLevel.LEVEL_7, false), game("d4 d5 c4 e6 Nc3 Nf6").resign(Side.BLACK), DAY, DAY * 2))
        container.games.save(GameRecord("c", computer, game(opera), DAY, DAY * 3))
        waitForText("Continue")
        check("home")

        openTab("Games")
        // The latest game comes first; the others may be further down than a small window shows.
        waitForText("Unfinished")
        check("games")

        compose.onNode(says("Import games")).performClick()
        waitForText("Open a file")
        check("import")
        val names = listOf("Ann", "Somebody with rather a long name")
        container.received.value = Intent(Intent.ACTION_SEND).putExtra(
            Intent.EXTRA_TEXT,
            (1..8).joinToString("\n\n") {
                "[White \"${names[it % 2]}\"]\n[Black \"${names[1 - it % 2]}\"]\n[Date \"2024.05.0$it\"]\n\n1. e4 e5 2. ${if (it == 3) "Ke3" else "Nf3"} Nc6 1-0"
            },
        )
        waitForText("8 games found")
        check("import, found")
        compose.onNode(describes("Back")).performClick()

        openTab("Train")
        waitForText("Puzzle strength")
        check("training")
        compose.onNodeWithTag("training").performScrollToNode(says("Laboratory"))
        compose.onNode(says("Openings") and hasClickAction()).performScrollTo().performClick()
        container.notebook.keep(Side.WHITE, game("e4 e5 Nf3 Nc6 Bc4").moves, "Italian Game")
        container.notebook.keep(Side.BLACK, game("e4 c5 Nf3 d6 d4 cxd4 Nxd4 Nf6 Nc3 a6").moves, "Sicilian Defence: Najdorf Variation")
        waitForText("Go through 2 lines")
        check("openings")
        compose.onNode(says("Find an opening")).performTextInput("najdorf")
        waitForText("Sicilian Defence: Najdorf Variation")
        check("openings, found")
        compose.onNode(describes("Leave")).performClick()
        container.notebook.save("n", "A better plan for Black", MoveTree.of(Position.START, game("e4 c5 Nf3 d6").moves), gameId = null)
        compose.waitUntil(60_000) { compose.onAllNodes(hasTestTag("training")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("training").performScrollToNode(says("Laboratory"))
        compose.onNode(says("What if?") and hasClickAction()).performScrollTo().performClick()
        waitForText("An empty sheet")
        // Two ways to begin, and what has been saved.
        compose.waitUntil(60_000) { compose.onNodeWithTag("notes").fetchSemanticsNode().config[SemanticsProperties.CollectionInfo].rowCount == 3 }
        compose.onNodeWithTag("notes").performScrollToNode(says("A better plan for Black"))
        check("saved variations")
        compose.onNode(describes("Leave")).performClick()

        for ((row, picture) in listOf("Ambushes" to "ambushes", "Endgames" to "endgames", "Famous games" to "famous games")) {
            compose.waitUntil(60_000) { compose.onAllNodes(hasTestTag("training")).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("training").performScrollToNode(says("On the board"))
            compose.onNode(says(row) and hasClickAction()).performScrollTo().performClick()
            compose.waitUntil(60_000) { compose.onAllNodes(hasTestTag("list")).fetchSemanticsNodes().isNotEmpty() }
            check(picture)
            compose.onNode(describes("Leave")).performClick()
        }

        openTab("You")
        waitForText("Review it")
        check("progress, begun")
        // Four games with the same slip in the opening and the same oversight later on.
        val opera33 = "$opera Nxb5 cxb5 Bxb5+ Nbd7 O-O-O Rd8 Rxd7 Rxd7 Rd1 Qe6 Bxd7+ Nxd7 Qb8+ Nxb8 Rd8#"
        for (id in listOf("d", "e", "f", "g")) {
            val record = GameRecord(id, computer, game(opera33), DAY, DAY * 4)
            container.games.save(record)
            container.reviews.save(record, reviewed(record.game, slips = setOf(5, 23)))
        }
        waitForText("Practise 2 positions")
        check("progress")
        for ((heading, name) in listOf("How you play" to "strength", "What to work on" to "mistakes", "Your character" to "character", "Skills" to "skills", "Habits" to "habits")) {
            compose.onNode(hasScrollToNodeAction()).performScrollToNode(says(heading))
            check("progress, $name")
        }
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(says("Your mistakes"))
        compose.onNode(says("Your mistakes")).performClick()
        compose.waitUntil(60_000) { compose.onAllNodes(says("Do it better")).fetchSemanticsNodes().isNotEmpty() }
        check("mistakes")
        compose.onNode(describes("Back")).performClick()
        compose.waitUntil(60_000) { compose.onAllNodes(hasTestTag("progress")).fetchSemanticsNodes().isNotEmpty() }
        val mistake = "Losing ground in the opening"
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(says(mistake))
        compose.onNode(says(mistake)).performClick()
        waitForText("These moves are what this is based on, the latest first. Open one to see it in its game.")
        check("evidence")
        compose.onNode(describes("Back")).performClick()

        // Half a year of games, getting better, and something written.
        val now = System.currentTimeMillis()
        val day = 24 * 3_600_000L
        for (month in 0..6) for (number in 0..3) {
            val at = now - (6 - month) * 30 * day - number * day / 2
            val record = GameRecord("$month-$number", computer, game(opera33), at, at)
            container.games.save(record)
            container.reviews.save(record, reviewed(record.game, slips = (0..6 - month).map { 5 + 4 * it }.toSet()))
        }
        val journal = container.journal
        journal.save(JournalEntry("1", EntryKind.PLAN, "Put a knight on d5, then see what the bishop on f8 can still do.", now, game("e4 e5 Nf3 Nc6").position, "c", 4))
        journal.save(JournalEntry("2", EntryKind.MISTAKE, "Hurried again, and left the bishop hanging.", now - day))
        journal.save(JournalEntry("3", EntryKind.LESSON, "Look at the clock less. I only hurry when I look at it.", now - 2 * day))
        journal.rate("The club’s own rating list", 1450)
        container.study.note("tactics:1", "forks", Outcome.ALONE, 30_000, Confidence.CERTAIN)
        container.study.finish("forks", listOf(Outcome.ALONE))
        compose.onNodeWithTag("progress").performScrollToNode(says("Look back"))
        check("progress, way")
        for (span in listOf("Week", "Month")) {
            compose.onNodeWithTag("progress").performScrollToNode(says("Your plan"))
            openTab(span)
            compose.waitForIdle()
            check("progress, ${span.lowercase()}")
        }
        compose.onNodeWithTag("progress").performScrollToNode(says("Look back"))
        compose.onNode(says("Look back")).performClick()
        waitForText("This week")
        check("record")
        for ((heading, name) in listOf("Month by month" to "months", "What you can do alone" to "understanding", "How sure are you?" to "sure", "Ratings from elsewhere" to "ratings")) {
            compose.onNodeWithTag("record").performScrollToNode(says(heading))
            check("record, $name")
        }
        compose.onNode(says("Add a rating")).performScrollTo().performClick()
        waitForText("Where from")
        check("record, add a rating")
        compose.onNode(says("Cancel")).performClick()
        compose.onNode(describes("Back")).performClick()
        compose.waitUntil(60_000) { compose.onAllNodes(hasTestTag("progress")).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("progress").performScrollToNode(says("Journal"))
        compose.onNode(says("Journal")).performClick()
        waitForText("Only for you. It stays on this device.")
        check("journal")
        compose.onNodeWithTag("journal").performScrollToNode(says("Put a knight on d5", substring = true))
        compose.onNode(says("Put a knight on d5", substring = true)).performClick()
        waitForText("Try it out")
        check("journal, entry")
        compose.onNode(describes("Back")).performClick()
        waitForText("Journal")
        compose.onNode(describes("Back")).performClick()

        openTab("Play")
        waitForText("Practise your mistakes")
        check("home, with practice")
        compose.onNode(says("Practise your mistakes")).performScrollTo().performClick()
        waitForText("You went wrong here")
        check("practice")
        compose.onNode(describes("Back")).performClick()

        val study = container.study
        study.reach("board", 3)
        study.finish("board", listOf(Outcome.ALONE))
        study.finish("lines", listOf(Outcome.SHOWN))
        study.reach("knight", 4)
        openTab("Learn")
        waitForText("Go on")
        check("academy")
        val courses = compose.onNodeWithTag("courses")
        courses.performScrollToNode(says("Tactics"))
        compose.onNode(says("Tactics")).performClick()
        waitForText("Forks")

        check("academy, course")
        compose.onNode(says("Forks")).performScrollTo().performClick()
        waitForText("Have a look")
        check("lesson")
        compose.onNode(describes("Leave")).performClick()

        openSettings()
        waitForText("Colour theme")
        check("settings")
        compose.onNode(says("Tournament")).performScrollTo().performClick()
        check("settings, boards")
        compose.onNode(says("Club plastic")).performScrollTo().performClick()
        check("settings, carved pieces")
        compose.onNode(says("Your own")).performScrollTo().performClick()
        waitForText("Light squares")
        check("settings, own colours")
        compose.onNode(says("Expert")).performScrollTo().performClick()
        waitForText("Whole variations with numbers, also for the other moves.")
        check("settings, coach")
        compose.onNode(says("Open-source licences")).performScrollTo().performClick()
        compose.waitForIdle()
        check("licences")
        compose.onNode(describes("Back")).performClick()
        compose.waitForIdle()
        compose.onNode(describes("Back")).performClick()

        openTab("Play")
        waitForText("Play the computer")
        compose.onNode(says("Play the computer")).performScrollTo().performClick()
        waitForText("Choose an opponent")
        check("new computer game")
        compose.onNode(says("Whatever comes")).performScrollTo().performClick()
        waitForText("White chooses it")
        check("new computer game, openings")
        compose.onNodeWithTag("openings").performScrollToNode(says("Evans Gambit"))
        compose.onNode(says("Evans Gambit")).performClick()
        compose.waitForIdle()
        check("new computer game, opening chosen")
        compose.onNode(describes("Back")).performClick()
        waitForText("Play a friend")
        compose.onNode(says("Play a friend")).performScrollTo().performClick()
        waitForText("White player")
        check("new two-player game")
    }

    private fun game(moves: String): Game =
        moves.split(' ').fold(Game.new()) { game, san -> game.play(checkNotNull(San.parse(game.position, san)) { san }) }

    /** Made-up evaluations: every move is best, except that the moves in [slips] lose half the advantage. */
    private fun reviewed(game: Game, slips: Set<Int>): GameReview {
        var white = 400
        return GameReview(
            game,
            (0..game.plies.size).map { ply ->
                if (ply in slips) white -= 250
                val position = game.positionAt(ply)
                val best = game.plies.getOrNull(ply)?.move?.takeIf { ply + 1 !in slips } ?: position.legalMoves.firstOrNull()
                val score = Score.Centipawns(if (position.sideToMove == Side.WHITE) white else -white)
                Evaluated.of(position, listOfNotNull(best?.let { EngineLine(score, 12, listOf(it)) }))
            },
        )
    }

    /** These screens may scroll up and down, but nothing may leave the window sideways or be too small to touch. */
    private fun check(screen: String) {
        compose.waitForIdle()
        val least = 47.9f * compose.density.density
        for (control in compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()) {
            val bounds = Rect(control.positionInRoot, control.size.toSize())
            val root = generateSequence(control) { it.parent }.last().boundsInRoot
            val where = "$name, $screen: ${control.label()} at $bounds"
            // Without words a screen reader has nothing to say about it.
            assertWithMessage("$where has a name").that(control.hasName()).isTrue()
            assertWithMessage("$where is inside the width").that(bounds.left >= 0 && bounds.right <= root.right).isTrue()
            // One that is scrolled partly out of view has no full touch area to measure.
            if (control.boundsInRoot == bounds) {
                assertWithMessage("$where is large enough to touch")
                    .that(minOf(control.touchBoundsInRoot.width, control.touchBoundsInRoot.height)).isAtLeast(least)
            }
        }
        if (name.endsWith("Bengali") && screen != "licences") {
            assertWithMessage("$name, $screen: in English").that(untranslated(compose.onAllNodes(isRoot().not(), useUnmergedTree = true).fetchSemanticsNodes(), GIVEN)).isEmpty()
        }
        // Screen readers jump from heading to heading.
        assertWithMessage("$name, $screen: headings").that(compose.onAllNodes(isHeading()).fetchSemanticsNodes()).isNotEmpty()
        // A dialog has a root of its own.
        val dialogs = compose.onAllNodes(isDialog())
        val picture = if (dialogs.fetchSemanticsNodes().isEmpty()) compose.onRoot() else dialogs.onFirst()
        val file = File("build/screenshots/$screen - $name.jpg")
        file.parentFile!!.mkdirs()
        file.outputStream().use { picture.captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.JPEG, 92, it) }
    }

    private fun SemanticsNode.hasName(): Boolean =
        config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.isNotBlank() } || config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.isNotBlank() } ||
            SemanticsProperties.EditableText in config || config.getOrNull(SemanticsActions.OnClick)?.label != null

    private fun SemanticsNode.label() =
        (config.getOrNull(SemanticsProperties.ContentDescription) ?: config.getOrNull(SemanticsProperties.Text)?.map { it.text }).toString()

    companion object {
        private const val DAY = 86_400_000L * 20_000

        /** Written by the player, or by whoever wrote down a game. */
        private val GIVEN = listOf(
            "Somebody with rather a long name", "Ann", "Ben", "The club’s own rating list", "A better plan for Black", "najdorf",
            "Put a knight on d5, then see what the bishop on f8 can still do.", "Look at the clock less. I only hurry when I look at it.", "Hurried again, and left the bishop hanging.",
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = listOf(
            arrayOf<Any>("phone", "w360dp-h780dp-port-xhdpi", ThemeMode.DARK, AppColors.VIOLET),
            arrayOf<Any>("phone landscape", "w780dp-h360dp-land-xhdpi", ThemeMode.LIGHT, AppColors.INK),
            arrayOf<Any>("fold open", "w884dp-h796dp-land-mdpi", ThemeMode.DARK, AppColors.PLUM),
            arrayOf<Any>("tablet portrait", "w800dp-h1280dp-port-mdpi", ThemeMode.LIGHT, AppColors.VIOLET),
            arrayOf<Any>("tablet landscape", "w1280dp-h800dp-land-mdpi", ThemeMode.DARK, AppColors.VERDIGRIS),
            arrayOf<Any>("phone, in Bengali", "bn-rBD-w360dp-h780dp-port-xhdpi", ThemeMode.LIGHT, AppColors.VIOLET),
            arrayOf<Any>("tablet landscape, in Bengali", "bn-rIN-w1280dp-h800dp-land-mdpi", ThemeMode.DARK, AppColors.INK),
            arrayOf<Any>("split screen", "w320dp-h500dp-port-xhdpi", ThemeMode.LIGHT, AppColors.MONOCHROME),
        )
    }
}
