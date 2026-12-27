package com.chessforge.board

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.design.ChessForgeTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config

/** Films the scenes, to be looked at. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = "w420dp-h420dp-hdpi")
class CaptureFrames(name: String, private val isTilted: Boolean) {

    private val show = CaptureShow.entries.find { it.name == name }

    @get:Rule val compose = createComposeRule()

    @Test
    fun film() {
        val folder = File("build/films/${show ?: "TODAY"}-${if (isTilted) "3D" else "2D"}").apply { deleteRecursively(); mkdirs() }
        var position by mutableStateOf(Position.START)
        var last by mutableStateOf<Move?>(null)
        var take by mutableIntStateOf(0)
        compose.setContent {
            ChessForgeTheme {
                CompositionLocalProvider(LocalCaptureShow provides show) {
                    Box(Modifier.testTag("film").background(Color(0xFFE6E4FA)).padding(8.dp)) {
                        key(take) { Chessboard(position, Side.WHITE, Modifier.size(400.dp, 400.dp), BoardStyle(isTilted = isTilted), last) }
                    }
                }
            }
        }
        var frame = 0
        fun shoot(count: Int) = repeat(count) {
            compose.waitForIdle()
            File(folder, "%04d.png".format(frame++)).outputStream().use { compose.onNodeWithTag("film").captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
            compose.mainClock.advanceTimeBy(STEP)
        }
        for (line in LINES) {
            val moves = line.split(' ')
            val before = moves.dropLast(1).fold(Position.START to null as Move?) { (now, _), san -> San.parse(now, san)!!.let { now.play(it) to it } }
            take++
            position = before.first
            last = before.second
            compose.mainClock.autoAdvance = true
            compose.waitForIdle()
            compose.mainClock.autoAdvance = false
            shoot(12)
            last = San.parse(position, moves.last())
            position = position.play(last!!)
            shoot(48 + 20)
        }
    }

    companion object {
        /** Two pictures of the test's clock, so 31.25 of these a second. */
        const val STEP = 32L

        /** A queen taken by a knight, a bishop by a rook-like queen from afar, and a knight by a pawn next to it. */
        val LINES = listOf("e4 e5 Qh5 Nc6 Qxe5+ Nxe5", "e4 e5 Nf3 d6 Bc4 Bg4 O-O Nf6 h3 h5 hxg4 hxg4 Nxe5 dxe5 Bd5 Qxd5")

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun films() = (listOf("TODAY") + CaptureShow.entries.map { it.name }).flatMap { show -> listOf(arrayOf<Any>(show, true), arrayOf<Any>(show, false)) }
    }
}
