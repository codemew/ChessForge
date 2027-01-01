package com.chessforge.lab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Fen
import com.chessforge.chess.Position
import com.chessforge.design.ChessForgeTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp-port-mdpi")
class EditorScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private var asked: Position? = null
    private var kept: Position? = null
    private var saved by mutableStateOf("")

    private fun show(fen: String) = compose.setContent { ChessForgeTheme { EditorScreen(Fen.parse(fen), saved, { position, name -> kept = position; saved = name }, {}, { asked = it }, {}, {}, {}) } }
    private fun ask(): String = compose.onNode(hasText("Ask Stockfish") and hasClickAction()).performClick().let { asked!!.fen }
    private fun touch(text: String) = compose.onNodeWithText(text).performScrollTo().performClick()

    @Test
    fun `each side can be kept from castling, and Stockfish is asked without it`() {
        show("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        assertThat(ask()).isEqualTo("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        touch("White may castle")
        assertThat(ask()).isEqualTo("r3k2r/8/8/8/8/8/8/R3K2R w kq - 0 1")
        touch("Black may castle")
        assertThat(ask()).isEqualTo("r3k2r/8/8/8/8/8/8/R3K2R w - - 0 1")
        touch("White may castle")
        assertThat(ask()).isEqualTo("r3k2r/8/8/8/8/8/8/R3K2R w KQ - 0 1")
        touch("Usual position")
        assertThat(ask()).isEqualTo(Position.START.fen)
    }

    @Test
    fun `what the game has decided stays, for each wing`() {
        show("r3k2r/8/8/8/8/8/8/R3K2R b Kq - 0 1")
        assertThat(ask()).isEqualTo("r3k2r/8/8/8/8/8/8/R3K2R b Kq - 0 1")
    }

    @Test
    fun `a king in check is told that it cannot castle now, and there is no switch without king and rook at home`() {
        show("4k3/8/8/8/4r3/8/8/R3K2R w KQ - 0 1")
        compose.onNodeWithText("White is in check. It has to get out of it, and cannot castle on this move.").assertIsDisplayed()
        compose.onNodeWithText("Black may castle").assertDoesNotExist()
        // Where castling is lost anyway, check has nothing to do with it.
        touch("White may castle")
        compose.onNodeWithText("White is in check.", substring = true).assertDoesNotExist()
    }

    @Test
    fun `a position is saved with a name, which can be kept or changed`() {
        show("4k3/8/8/8/8/8/4P3/4K3 b - - 0 1")
        touch("Save with a name")
        compose.onNode(hasSetTextAction()).performTextReplacement("  King and pawn ")
        compose.onNodeWithText("OK").performClick()
        assertThat(saved).isEqualTo("King and pawn")
        assertThat(kept!!.fen).isEqualTo("4k3/8/8/8/8/8/4P3/4K3 b - - 0 1")
        compose.onNodeWithText("Saved as “King and pawn”").assertExists()
    }
}
