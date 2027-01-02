package com.chessforge.vision

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Where the camera stood, worked out from how the board looks. With that it is also known where things are that stand on the board and how
 * high they reach. Every piece can then be cut out upright and equally large, wherever the picture was taken from.
 */
internal class Camera private constructor(private val board: Projection, private val up: DoubleArray, private val focal: Double, private val unit: Double) {

    /** Where the point ([x], [y]) of the board appears that is [z] squares above it, and how far away it is. */
    private fun see(x: Double, y: Double, z: Double): DoubleArray {
        val w = board[2, 0] * x + board[2, 1] * y + board[2, 2] + up[2] * z
        return doubleArrayOf((board[0, 0] * x + board[0, 1] * y + board[0, 2] + up[0] * z) / w, (board[1, 0] * x + board[1, 1] * y + board[1, 2] + up[1] * z) / w, w)
    }

    /** How to cut out whatever stands in the middle of a square, its foot always in the same place: for a picture of [width] x 1.5 [width]. */
    fun cutter(column: Int, row: Int, width: Int): Cutter {
        val foot = see(column + 0.5, row + 0.5, 0.0)
        val head = see(column + 0.5, row + 0.5, 0.6)
        val size = abs(focal * unit / foot[2])
        // Seen from right above, there is no upwards any more. Then it is that of the picture.
        var ux = (head[0] - foot[0]) / size
        var uy = (head[1] - foot[1]) / size - 0.06
        val length = hypot(ux, uy)
        ux /= length
        uy /= length
        val step = 2 * REACH * size / width
        return Cutter(
            step,
            right = Spot(-uy * step, ux * step),
            down = Spot(-ux * step, -uy * step),
            origin = Spot(foot[0] + (ux * ABOVE + uy * REACH) * size, foot[1] + (uy * ABOVE - ux * REACH) * size),
        )
    }

    companion object {
        /** In squares: how far a cut reaches to each side of the foot, and above it. What is left below makes it half as high again as wide. */
        private const val REACH = 0.78
        private const val ABOVE = 1.79

        /** @param corners around the board, which then are (0, 0), (8, 0), (8, 8) and (0, 8). */
        fun of(corners: List<Spot>, width: Int, height: Int): Camera? {
            val board = Projection.fit(listOf(Spot(0.0, 0.0), Spot(8.0, 0.0), Spot(8.0, 8.0), Spot(0.0, 8.0)), corners) ?: return null
            val cx = width / 2.0
            val cy = height / 2.0
            val large = max(width, height).toDouble()
            fun column(k: Int, focal: Double) = doubleArrayOf((board[0, k] - cx * board[2, k]) / focal, (board[1, k] - cy * board[2, k]) / focal, board[2, k])

            // The sides of a square are equally long and at right angles. That is only true for the lens it was taken with.
            var focal = 0.0
            var least = Double.MAX_VALUE
            for (k in 0 until TRIES) {
                val t = ln(SHORTEST) + (ln(LONGEST) - ln(SHORTEST)) * k / (TRIES - 1)
                val a = column(0, exp(t) * large)
                val b = column(1, exp(t) * large)
                val cost = (dot(a, b) / (norm(a) * norm(b))).let { it * it } + ln(norm(a) / norm(b)).let { it * it } + 0.002 * (t - ln(USUAL)).let { it * it }
                if (cost < least) {
                    least = cost
                    focal = exp(t) * large
                }
            }
            val a = column(0, focal)
            val b = column(1, focal)
            val unit = (norm(a) + norm(b)) / 2
            if (unit < 1e-12) return null
            var n = doubleArrayOf((a[1] * b[2] - a[2] * b[1]) / unit, (a[2] * b[0] - a[0] * b[2]) / unit, (a[0] * b[1] - a[1] * b[0]) / unit)
            // Upwards is towards the camera, wherever the corners were begun to be counted.
            val middle = DoubleArray(3) { a[it] * 4 + b[it] * 4 + column(2, focal)[it] }
            if (dot(n, middle) > 0) n = DoubleArray(3) { -n[it] }
            return Camera(board, doubleArrayOf(focal * n[0] + cx * n[2], focal * n[1] + cy * n[2], n[2]), focal, unit)
        }

        private const val TRIES = 60
        private const val SHORTEST = 0.45
        private const val LONGEST = 3.0

        /** Compared with the longer side of the picture, as most phones have it. */
        private const val USUAL = 0.8

        private fun dot(a: DoubleArray, b: DoubleArray) = a[0] * b[0] + a[1] * b[1] + a[2] * b[2]
        private fun norm(a: DoubleArray) = sqrt(dot(a, a))
    }
}

/** Takes a small upright picture out of a large one. Each pixel of it is [step] pixels wide there. */
internal class Cutter(val step: Double, private val right: Spot, private val down: Spot, private val origin: Spot) {

    /** From [planes] that have been made smaller by [scale], into [to] beginning at [offset]. */
    fun cut(planes: List<Plane>, scale: Double, width: Int, height: Int, to: FloatArray, offset: Int) {
        var p = offset
        for (plane in planes) for (y in 0 until height) for (x in 0 until width) {
            val px = origin.x + x * right.x + y * down.x
            val py = origin.y + x * right.y + y * down.y
            to[p++] = plane.at(px * scale, py * scale)
        }
    }
}
