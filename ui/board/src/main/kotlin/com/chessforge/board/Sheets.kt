package com.chessforge.board

import android.content.res.Resources
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap

/** Pictures that hold many small ones, read no larger than they are needed: that takes less memory, and thin lines stay whole. */
internal object Sheets {
    /** In bytes, enough for two of the largest: a board that is being tilted goes from one sheet to the next and back. */
    private const val KEPT = 32 shl 20

    private val decoded = object : LruCache<Pair<Int, Int>, ImageBitmap>(KEPT) {
        override fun sizeOf(key: Pair<Int, Int>, value: ImageBitmap): Int = value.asAndroidBitmap().allocationByteCount
    }

    /** By how much to shrink a sheet whose small pictures are [full] pixels wide, if they are drawn [wanted] pixels wide. */
    fun sample(full: Int, wanted: Float): Int = generateSequence(8) { it / 2 }.first { it == 1 || full / it >= wanted }

    /** The sheet [id], shrunk by [sample]. */
    @Synchronized
    fun get(resources: Resources, id: Int, sample: Int): ImageBitmap =
        decoded[id to sample] ?: decode(resources, id, sample).also { decoded.put(id to sample, it) }

    /** The same if it is there already, or null. */
    fun ready(id: Int, sample: Int): ImageBitmap? = decoded[id to sample]

    /** The same, without keeping it. */
    fun decode(resources: Resources, id: Int, sample: Int): ImageBitmap =
        BitmapFactory.decodeResource(resources, id, BitmapFactory.Options().apply { inScaled = false; inSampleSize = sample })
            // Smaller versions made in advance keep edges smooth in between.
            .apply { setHasMipMap(true) }.asImageBitmap()
}
