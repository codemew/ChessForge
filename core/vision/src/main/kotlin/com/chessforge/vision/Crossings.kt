package com.chessforge.vision

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A place where four squares meet, two light and two dark.
 *
 * @property light in which direction it is light, from 0 to half a turn. At the next crossing that is where it is dark.
 * @property clarity from 0 to 1.
 */
internal class Crossing(val x: Double, val y: Double, val light: Double, val clarity: Double) {
    /** Whether light and dark are the other way round here, as they are at the next crossing of a board. */
    fun isOpposite(other: Crossing, least: Double): Boolean {
        val turn = 2 * (light - other.light)
        return abs(atan2(sin(turn), cos(turn))) > least
    }
}

/** Finds places where brightness has the shape of a saddle: it rises towards two opposite sides and falls towards the others. */
internal fun crossings(brightness: Plane, sigma: Double): List<Crossing> {
    val w = brightness.width
    val h = brightness.height
    if (w < 2 * EDGE + 3 || h < 2 * EDGE + 3) return emptyList()
    val smooth = brightness.blurred(sigma)
    val s = smooth.values
    val saddle = FloatArray(s.size)
    val scale = (sigma * sigma * sigma * sigma).toFloat()
    fun xx(p: Int) = s[p - 1] - 2 * s[p] + s[p + 1]
    fun yy(p: Int) = s[p - w] - 2 * s[p] + s[p + w]
    fun xy(p: Int) = (s[p + w + 1] - s[p + w - 1] - s[p - w + 1] + s[p - w - 1]) / 4
    for (y in EDGE until h - EDGE) for (x in EDGE until w - EDGE) {
        val p = y * w + x
        val both = xy(p)
        saddle[p] = (both * both - xx(p) * yy(p)) * scale
    }
    val tops = buildList {
        for (y in EDGE until h - EDGE) for (x in EDGE until w - EDGE) {
            val p = y * w + x
            if (saddle[p] > LEAST && isTop(saddle, p, w)) add(p)
        }
    }
    return tops.sortedByDescending { saddle[it] }.take(MOST).mapNotNull { p ->
        // To a fraction of a pixel: where brightness neither rises nor falls.
        val fx = (s[p + 1] - s[p - 1]) / 2
        val fy = (s[p + w] - s[p - w]) / 2
        val both = xy(p)
        val det = xx(p) * yy(p) - both * both
        val dx = -(yy(p) * fx - both * fy) / det
        val dy = -(xx(p) * fy - both * fx) / det
        if (abs(dx) < 1.5f && abs(dy) < 1.5f) crossingAt(smooth, p % w + dx.toDouble(), p / w + dy.toDouble()) else null
    }
}

private fun isTop(values: FloatArray, p: Int, w: Int): Boolean {
    for (dy in -3..3) for (dx in -3..3) if (values[p + dy * w + dx] > values[p]) return false
    return true
}

/** Goes round the place in a circle. It has to become light and dark twice, with opposite sides alike. */
private fun crossingAt(smooth: Plane, x: Double, y: Double): Crossing? {
    var clarity = 0.0
    var light = 0.0
    for (radius in RADII) {
        val round = DoubleArray(STEPS) { smooth.at(x + radius * COS[it], y + radius * SIN[it]).toDouble() }
        val mean = round.average()
        var re = 0.0
        var im = 0.0
        var all = 0.0
        for (k in 0 until STEPS) {
            val value = round[k] - mean
            re += value * COS[2 * k % STEPS]
            im -= value * SIN[2 * k % STEPS]
            all += value * value
        }
        val twice = hypot(re, im) / (STEPS / 2)
        val found = twice / (sqrt(all / STEPS * 2) + 1e-4) * min(1.0, twice / 0.04)
        if (found > clarity) {
            clarity = found
            light = -atan2(im, re) / 2
        }
    }
    return Crossing(x, y, light, clarity).takeIf { clarity > CLEAR }
}

private const val EDGE = 6
private const val LEAST = 2e-4f
private const val MOST = 900
private const val CLEAR = 0.62
private const val STEPS = 16
private val RADII = doubleArrayOf(5.0, 8.0)
private val COS = DoubleArray(STEPS) { cos(it * 2 * PI / STEPS) }
private val SIN = DoubleArray(STEPS) { sin(it * 2 * PI / STEPS) }
