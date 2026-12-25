package com.chessforge.play

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.chessforge.design.ChessForgeTheme
import com.chessforge.design.ColorTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Draws a finished game in every colour theme, light and dark, for someone to look at. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w900dp-h560dp-land-mdpi")
class ThemeGalleryTest {

    @get:Rule val compose = createComposeRule()

    private var theme by mutableStateOf(ColorTheme.VERDIGRIS)
    private var dark by mutableStateOf(false)

    @Test
    fun `every theme can be drawn`() {
        compose.setContent {
            ChessForgeTheme(dark, colors = theme) { GameScreen(TestGames.ui(TestGames.opera), NoActions()) }
        }
        for (colors in ColorTheme.entries) for (isDark in listOf(false, true)) {
            theme = colors
            dark = isDark
            compose.waitForIdle()
            val file = File("build/screenshots/theme ${colors.name} ${if (isDark) "dark" else "light"}.png")
            file.parentFile!!.mkdirs()
            val image = compose.onRoot().captureToImage().asAndroidBitmap()
            file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
