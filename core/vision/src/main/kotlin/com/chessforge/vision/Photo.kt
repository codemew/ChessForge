package com.chessforge.vision

import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.roundToInt

/** A picture whose [pixels] are red, green and blue in the lower 24 bits, row by row. */
class Photo(val width: Int, val height: Int, val pixels: IntArray) {
    init {
        require(width > 0 && height > 0 && pixels.size == width * height) { "$width x $height is not ${pixels.size}" }
    }

    /** One colour after the other, from 0 to 1. */
    internal val planes: Array<Plane> by lazy {
        Array(3) { color -> Plane(width, height, FloatArray(pixels.size) { ((pixels[it] shr (16 - 8 * color)) and 0xff) / 255f }) }
    }
}

/** A point of a picture, in pixels from its upper left corner. */
data class Spot(val x: Double, val y: Double)

/** Numbers in rows, such as how bright each pixel is. */
internal class Plane(val width: Int, val height: Int, val values: FloatArray) {

    /** Between four pixels. What is outside is taken from the edge. */
    fun at(x: Double, y: Double): Float {
        val cx = x.coerceIn(0.0, width - 1.001)
        val cy = y.coerceIn(0.0, height - 1.001)
        val i = cx.toInt()
        val j = cy.toInt()
        val a = (cx - i).toFloat()
        val b = (cy - j).toFloat()
        val p = j * width + i
        // A picture one pixel wide has no neighbour to the right.
        val right = if (i + 1 < width) 1 else 0
        val below = if (j + 1 < height) width else 0
        return (values[p] * (1 - a) + values[p + right] * a) * (1 - b) + (values[p + below] * (1 - a) + values[p + below + right] * a) * b
    }

    /** Smaller by [factor], with every pixel the mean of those it stands for, so that fine patterns do not flicker. */
    fun shrunk(factor: Double): Plane {
        if (factor >= 1) return this
        val w = (width * factor).roundToInt().coerceAtLeast(1)
        val h = (height * factor).roundToInt().coerceAtLeast(1)
        val rows = along(values, width, height, w)
        // The same once more across, by turning it twice.
        return Plane(w, h, turned(along(turned(rows, w, height), height, w, h), h, w))
    }

    fun blurred(sigma: Double): Plane {
        val reach = ceil(sigma * 4).toInt()
        val weights = FloatArray(2 * reach + 1) { kotlin.math.exp(-(it - reach) * (it - reach) / (2 * sigma * sigma)).toFloat() }
        val sum = weights.sum()
        for (i in weights.indices) weights[i] /= sum
        fun rows(from: FloatArray, w: Int, h: Int) = FloatArray(from.size).also { to ->
            for (y in 0 until h) for (x in 0 until w) {
                var total = 0f
                for (k in -reach..reach) total += weights[k + reach] * from[y * w + mirrored(x + k, w)]
                to[y * w + x] = total
            }
        }
        return Plane(width, height, turned(rows(turned(rows(values, width, height), width, height), height, width), height, width))
    }

    private companion object {
        fun mirrored(i: Int, size: Int): Int {
            if (size == 1) return 0
            var k = if (i < 0) -i else i
            if (k >= size) k = 2 * size - 2 - k
            return k.coerceIn(0, size - 1)
        }

        fun turned(from: FloatArray, w: Int, h: Int) = FloatArray(from.size).also { to ->
            for (y in 0 until h) for (x in 0 until w) to[x * h + y] = from[y * w + x]
        }

        fun along(from: FloatArray, w: Int, h: Int, short: Int): FloatArray {
            val to = FloatArray(short * h)
            val size = w.toDouble() / short
            for (x in 0 until short) {
                val begin = x * size
                val end = min(begin + size, w.toDouble())
                val first = begin.toInt()
                val last = (ceil(end) - 1).toInt().coerceIn(first, w - 1)
                for (k in first..last) {
                    val share = ((min(end, k + 1.0) - maxOf(begin, k.toDouble())) / (end - begin)).toFloat()
                    for (y in 0 until h) to[y * short + x] += from[y * w + k] * share
                }
            }
            return to
        }
    }
}
