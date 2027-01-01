package com.chessforge.board

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w400dp-h400dp-mdpi")
class ArrowsTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `a short arrow is seen on top of a long one, whichever was named first`() {
        val short = Move.parseUci("d2d3") to Mark.GOOD
        val long = Move.parseUci("d2d4") to Mark.FOCUS
        var arrows by mutableStateOf(mapOf(short, long))
        compose.setContent { BoardDiagram(Position.START, Side.WHITE, null, Modifier.size(400.dp), BoardStyle(isTilted = false, showCoordinates = false), BoardMarks(arrows = arrows)) }
        for (each in listOf(mapOf(short, long), mapOf(long, short))) {
            arrows = each
            compose.waitForIdle()
            val picture = compose.onRoot().captureToImage().toPixelMap()
            // Where the second rank meets the third, in the middle of the d-file.
            val color = picture[picture.width * 7 / 16, picture.height * 6 / 8 - 3]
            assertWithMessage("$each: $color").that(color.green).isGreaterThan(color.blue)
        }
    }
}
