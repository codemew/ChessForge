package com.chessforge.design

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

/** Professor Hoot in one of his moods, standing still, for places outside the app. [size] is in pixels. */
fun portrait(context: Context, mood: Mood, size: Int): Bitmap {
    val image = ImageBitmap(size, size)
    val density = Density(context)
    val rig = Rig(mood).apply { settle() }
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(image), Size(size.toFloat(), size.toFloat())) {
        with(HootArtist()) { draw(rig.pose, mood, rig.time, TextMeasurer(createFontFamilyResolver(context), LocaleList("en"), density, LayoutDirection.Ltr), Color(0xFF6C4DE6)) }
    }
    return image.asAndroidBitmap()
}
