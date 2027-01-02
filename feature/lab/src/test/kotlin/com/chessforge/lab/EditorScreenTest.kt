package com.chessforge.lab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Fen
import com.chessforge.chess.Position
import com.chessforge.chess.Square
import com.chessforge.design.ChessForgeTheme
import com.chessforge.vision.Arrangement
import com.chessforge.vision.Spot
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
    private var photo by mutableStateOf<PhotoUi>(PhotoUi.None)
    private var saved by mutableStateOf("")
    private var shown: List<Spot> = emptyList()
    private val photos = object : PhotoActions by NoPhotos {
        override fun setCorners(corners: List<Spot>) {
            shown = corners
        }
    }

    private fun show(fen: String) = compose.setContent { ChessForgeTheme { EditorScreen(Fen.parse(fen), saved, photo, photos, { position, name -> kept = position; saved = name }, {}, { asked = it }, {}, {}, {}) } }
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

    private fun seen(number: Int, field: String, vararg unsure: String) = PhotoUi.Seen(
        ImageBitmap(40, 30), listOf(Spot(0.1, 0.9), Spot(0.1, 0.1), Spot(0.9, 0.1), Spot(0.9, 0.9)),
        Arrangement(Fen.parse("$field w - - 0 1").pieces, unsure.mapTo(mutableSetOf(), Square::parse)), number,
    )

    private fun square(name: String) = compose.onNodeWithTag("square:$name", useUnmergedTree = true)
    private fun touchSquare(name: String) = square(name).performSemanticsAction(SemanticsActions.OnClick)

    @Test
    fun `a photo arranges the pieces, and the player puts right what it got wrong`() {
        show(Position.START.fen)
        photo = PhotoUi.Working(null)
        compose.onNodeWithText("Looking at the photo …").assertIsDisplayed()
        photo = seen(1, "4k3/8/8/8/3B4/8/4P3/4K3", "d4")
        compose.onNodeWithText("4 pieces found").assertIsDisplayed()
        compose.onNodeWithText("I’m not sure about the marked square. Touch it to see it in the photo.").assertIsDisplayed()
        square("d4").assertContentDescriptionEquals("d4, white bishop")

        // The bishop was a pawn.
        touchSquare("d4")
        compose.onNodeWithText("What stands on d4?").assertIsDisplayed()
        compose.onNode(hasContentDescription("white pawn") and hasAnyAncestor(hasTestTag("square sheet"))).performScrollTo().performClick()
        compose.onNodeWithTag("square sheet").assertDoesNotExist()
        compose.onNodeWithText("Compare it with the photo: touch a square to see it there.").assertExists()
        assertThat(ask()).isEqualTo("4k3/8/8/8/3P4/8/4P3/4K3 w - - 0 1")

        // And the other pawn stands one further.
        touch("Move")
        touchSquare("e2")
        touchSquare("e3")
        assertThat(ask()).isEqualTo("4k3/8/8/8/3P4/4P3/8/4K3 w - - 0 1")
        // A touch on nothing moves nothing.
        touchSquare("a5")
        touchSquare("a6")
        assertThat(ask()).isEqualTo("4k3/8/8/8/3P4/4P3/8/4K3 w - - 0 1")

        // The app goes on showing the same photo, but what has been put right stays.
        photo = PhotoUi.Working(null)
        photo = seen(1, "4k3/8/8/8/3B4/8/4P3/4K3", "d4")
        compose.waitForIdle()
        assertThat(ask()).isEqualTo("4k3/8/8/8/3P4/4P3/8/4K3 w - - 0 1")
        // Another photo begins anew.
        photo = seen(2, "4k3/8/8/8/8/8/8/R3K3")
        compose.waitForIdle()
        assertThat(ask()).isEqualTo("4k3/8/8/8/8/8/8/R3K3 w Q - 0 1")
    }

    @Test
    fun `pieces that were taken for the other way round are turned`() {
        show(Position.START.fen)
        photo = seen(1, "3K4/3P4/8/8/8/8/8/3k4", "d7")
        touch("Turn the pieces round")
        assertThat(ask()).isEqualTo("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1")
    }

    @Test
    fun `without a board in the photo the player can show its corners`() {
        show(Position.START.fen)
        photo = seen(1, "4k3/8/8/8/8/8/8/4K3").copy(found = null)
        compose.onNodeWithText("No board found. Show me its corners, or take the photo from a little higher up.").assertIsDisplayed()
        // What was on the board stays there.
        assertThat(ask()).isEqualTo(Position.START.fen)
        touch("Corners of the board")
        compose.onNodeWithContentDescription("Corner 1 of 4").assertExists()
        compose.onNodeWithText("Read the board").performClick()
        compose.waitForIdle()
        assertThat(shown).hasSize(4)
    }
}
