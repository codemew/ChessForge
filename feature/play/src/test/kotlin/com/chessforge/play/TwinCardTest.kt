package com.chessforge.play

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.chessforge.data.TwinState
import com.chessforge.design.ChessForgeTheme
import com.chessforge.game.ComputerLevel
import com.chessforge.game.GameMode
import com.chessforge.game.Style
import com.chessforge.opponent.Twin
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h900dp-mdpi")
class TwinCardTest {

    @get:Rule val compose = createComposeRule()

    private val ready = TwinState(Twin.GAMES_NEEDED, Twin.MOVES_NEEDED, waiting = 0)

    private fun card(state: TwinState, score: Score? = null) = compose.setContent { ChessForgeTheme { TwinCard(state, score) {} } }

    @Test
    fun `it says how many games are still missing`() {
        card(TwinState(games = 3, moves = 90, waiting = 0))
        compose.onNodeWithText("Knows 3 of ${Twin.GAMES_NEEDED} games.", substring = true).assertExists()
        compose.onNodeWithText("Watching how you play").assertExists()
    }

    @Test
    fun `short games are not enough`() {
        card(TwinState(games = Twin.GAMES_NEEDED + 5, moves = Twin.MOVES_NEEDED - 1, waiting = 2))
        compose.onNodeWithText("It needs 1 more move that you find without help.").assertExists()
        compose.onNodeWithText("Learning from your games").assertExists()
    }

    @Test
    fun `once it is ready it plays at the level of the player and no other`() {
        card(ready, Score(won = 2, drawn = 1, lost = 3))
        compose.onNodeWithText("At your level · ", substring = true).assertExists()
        compose.onNodeWithText("2", substring = true).assertExists()
    }

    private fun setup(twin: TwinState, style: Style?): () -> GameMode? {
        var started: GameMode? = null
        compose.setContent {
            ChessForgeTheme { NewComputerGameScreen(suggested = null, onStart = { started = it }, onLeave = {}, chosen = ComputerLevel.LEVEL_4, chosenStyle = style, twin = twin) }
        }
        return { started }
    }

    @Test
    fun `the Twin cannot be chosen before it is ready`() {
        setup(TwinState(games = 3, moves = 90, waiting = 0), style = null)
        assertThat(compose.onAllNodes(hasText("Your Twin")).fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun `choosing another opponent leaves the Twin`() {
        val started = setup(ready, Style.TWIN)
        compose.onNodeWithText("At your level").assertExists()
        assertThat(compose.onAllNodes(hasText("Level 4", substring = true)).fetchSemanticsNodes()).isEmpty()
        compose.onNodeWithContentDescription("level 7", substring = true, ignoreCase = true).performScrollTo().performClick()
        assertThat(compose.onAllNodes(hasText("At your level")).fetchSemanticsNodes()).isEmpty()
        compose.onNode(hasText("Play", substring = true) and androidx.compose.ui.test.hasClickAction() and !isSelectable()).performClick()
        val mode = started() as GameMode.VersusComputer
        assertThat(mode.level).isEqualTo(ComputerLevel.LEVEL_7)
        assertThat(mode.style).isNotEqualTo(Style.TWIN)
    }
}
