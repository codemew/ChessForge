package com.chessforge.progress

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.design.ChessForgeTheme
import com.chessforge.design.ForgeCard
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w400dp-h800dp-xhdpi")
class ChartsTest {

    @get:Rule val compose = createComposeRule()

    private val names = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    private fun bars(values: List<Int?>, from: List<Int?>? = null, unit: String = "") = names.mapIndexed { index, name ->
        val value = values[index]
        val low = from?.get(index)
        Bar("$name 2026", name, value?.toFloat(), low?.toFloat(), value?.let { if (low == null) "$it$unit" else "$low–$it" })
    }

    @Test
    fun `charts tell the month that is touched, and a screen reader all of them`() {
        compose.setContent {
            ChessForgeTheme(darkTheme = false) {
                ForgeCard {
                    Column(Modifier.width(400.dp).padding(16.dp), Arrangement.spacedBy(20.dp)) {
                        MonthChart("Strength", Form.RANGES, bars(listOf(1400, 1350, null, 1300, 1350, 1400, 1400, 1450, 1500, null, 1500, 1550), listOf(700, 850, null, 900, 950, 1000, 1050, 1100, 1200, null, 1250, 1300)), 200f)
                        MonthChart("Puzzles", Form.LINE, bars(listOf(810, 900, null, 1020, 1100, 1090, 1180, null, null, 1300, 1350, 1420)), 200f)
                        MonthChart("Sound", Form.LINE, bars(listOf(52, 55, 54, 61, 60, 66, 71, 70, 69, 74, 77, 76), unit = "%"), 20f, unit = "%", highest = 100f)
                        MonthChart("Days", Form.COLUMNS, bars(listOf(4, 9, 0, 14, 12, 20, 18, 3, 11, 15, 16, 8)), 5f)
                    }
                }
            }
        }
        compose.onNodeWithText("Dec  1420").assertExists()
        val chart = compose.onNode(hasContentDescription("Puzzles. Jan 2026: 810. Feb 2026: 900. Apr 2026: 1020", substring = true))
        chart.assertExists()
        // In the middle of April; the scale on the left is 40 dp wide.
        chart.performTouchInput { click(Offset(40.dp.toPx() + (width - 40.dp.toPx()) * 3.5f / 12, height * 0.6f)) }
        compose.onNodeWithText("Apr  1020").assertExists()
        // A month without a value keeps the latest.
        chart.performTouchInput { click(Offset(40.dp.toPx() + (width - 40.dp.toPx()) * 2.5f / 12, height * 0.6f)) }
        compose.onNodeWithText("Dec  1420").assertExists()
        File("build/screenshots").apply { mkdirs() }.resolve("charts.png").outputStream()
            .use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun `a chart without any value is not drawn`() {
        compose.setContent { ChessForgeTheme(darkTheme = true) { MonthChart("Puzzles", Form.LINE, bars(List(12) { null }), 200f) } }
        compose.onNodeWithText("Puzzles").assertDoesNotExist()
    }
}
