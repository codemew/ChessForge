package com.chessforge.play

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.chessforge.design.ChessForgeTheme
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.GameMode
import com.chessforge.game.Style
import com.chessforge.game.TimeControl
import com.chessforge.player.Challenge
import com.chessforge.player.Experience
import com.google.common.truth.Truth.assertThat
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1800dp-port-xhdpi")
class NewGameTest {

    @get:Rule val compose = createComposeRule()

    private var said: Experience? = null
    private var started: GameMode.VersusComputer? = null

    private fun show(suggested: Challenge? = null, start: ComputerLevel = ComputerLevel.LEVEL_2, asks: Boolean = true) = compose.setContent {
        ChessForgeTheme(darkTheme = true) {
            NewComputerGameScreen(suggested, { started = it as GameMode.VersusComputer }, {}, start = start, experience = said, onExperience = if (asks) ({ said = it }) else null)
        }
    }

    private fun tap(text: String) = compose.onNodeWithText(text).performScrollTo().performClick()
    private fun picture(name: String) {
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        File("build/screenshots/$name.jpg").apply { parentFile!!.mkdirs() }.outputStream().use { image.compress(Bitmap.CompressFormat.JPEG, 92, it) }
    }

    @Test
    fun `whoever says that they play a lot does not begin with the weakest`() {
        show()
        picture("new game, first time")
        compose.onNodeWithText("Play Clover").assertExists()
        tap("I play a lot, or in a club")
        assertThat(said).isEqualTo(Experience.OFTEN)
        compose.onNodeWithText("Play Reynard").performClick()
        assertThat(started!!.level).isEqualTo(ComputerLevel.LEVEL_5)
    }

    @Test
    fun `nobody is asked who has played before`() {
        show(Challenge(ComputerLevel.LEVEL_4, Style.UNIVERSAL, Challenge.Reason.NEXT))
        compose.onNodeWithText("How well do you play?").assertDoesNotExist()
        compose.onNodeWithText("Play Miso").assertExists()
    }

    @Test
    fun `with a clock there are neither take-backs nor a coach`() {
        show(asks = false)
        tap("15 minutes + 10 s")
        compose.onNode(isToggleable()).performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Professor Hoot").assertDoesNotExist()
        picture("new game, with a clock")
        compose.onNodeWithText("Play Clover").performClick()
        assertThat(started).isEqualTo(GameMode.VersusComputer(started!!.humanSide, ComputerLevel.LEVEL_2, takebacksAllowed = false, coaching = Coaching.OFF, style = started!!.style, timeControl = TimeControl(15, 10)))
        // Without one everything is as it was.
        tap("No clock")
        compose.onNodeWithText("Play Clover").performClick()
        assertThat(started!!.takebacksAllowed).isTrue()
        assertThat(started!!.coaching).isEqualTo(Coaching.LIVELY)
    }
}
