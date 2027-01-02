package com.chessforge.vision

import kotlin.math.abs

/** How a flat thing, such as a board, appears in a picture that was taken at an angle. */
internal class Projection(private val m: DoubleArray) {

    fun map(x: Double, y: Double): Spot {
        val w = m[6] * x + m[7] * y + m[8]
        return Spot((m[0] * x + m[1] * y + m[2]) / w, (m[3] * x + m[4] * y + m[5]) / w)
    }

    operator fun get(row: Int, column: Int): Double = m[row * 3 + column]

    /** The same after moving by whole squares first. */
    fun movedBy(dx: Int, dy: Int): Projection = Projection(
        DoubleArray(9) { i ->
            val row = i / 3
            if (i % 3 < 2) m[i] else m[row * 3] * dx + m[row * 3 + 1] * dy + m[row * 3 + 2]
        },
    )

    companion object {
        /** The projection that takes each of [from] as near as possible to its partner in [to], or null if they say too little. */
        fun fit(from: List<Spot>, to: List<Spot>): Projection? {
            require(from.size == to.size)
            if (from.size < 4) return null
            // Numbers of about the same size, or the small ones would be lost.
            val a = Frame.around(from)
            val b = Frame.around(to)
            val sums = Array(8) { DoubleArray(9) }
            for (i in from.indices) {
                val (x, y) = a.inside(from[i])
                val (u, v) = b.inside(to[i])
                add(sums, doubleArrayOf(x, y, 1.0, 0.0, 0.0, 0.0, -u * x, -u * y, u))
                add(sums, doubleArrayOf(0.0, 0.0, 0.0, x, y, 1.0, -v * x, -v * y, v))
            }
            val h = solved(sums) ?: return null
            val n = doubleArrayOf(h[0], h[1], h[2], h[3], h[4], h[5], h[6], h[7], 1.0)
            return Projection(times(times(b.out(), n), a.into()))
        }

        private fun add(sums: Array<DoubleArray>, row: DoubleArray) {
            for (i in 0 until 8) if (row[i] != 0.0) for (j in 0..8) sums[i][j] += row[i] * row[j]
        }

        /** Gauss, with the largest number of a column first. */
        private fun solved(m: Array<DoubleArray>): DoubleArray? {
            val n = m.size
            for (c in 0 until n) {
                val best = (c until n).maxBy { abs(m[it][c]) }
                if (abs(m[best][c]) < 1e-10) return null
                val row = m[best]
                m[best] = m[c]
                m[c] = row
                for (r in 0 until n) if (r != c) {
                    val share = m[r][c] / row[c]
                    if (share != 0.0) for (k in c..n) m[r][k] -= share * row[k]
                }
            }
            return DoubleArray(n) { m[it][n] / m[it][it] }
        }

        private fun times(a: DoubleArray, b: DoubleArray) = DoubleArray(9) { i -> (0 until 3).sumOf { k -> a[i / 3 * 3 + k] * b[k * 3 + i % 3] } }
    }

    private class Frame(val x: Double, val y: Double, val size: Double) {
        fun inside(spot: Spot) = Spot((spot.x - x) / size, (spot.y - y) / size)
        fun into() = doubleArrayOf(1 / size, 0.0, -x / size, 0.0, 1 / size, -y / size, 0.0, 0.0, 1.0)
        fun out() = doubleArrayOf(size, 0.0, x, 0.0, size, y, 0.0, 0.0, 1.0)

        companion object {
            fun around(spots: List<Spot>): Frame {
                val x = spots.sumOf { it.x } / spots.size
                val y = spots.sumOf { it.y } / spots.size
                val size = spots.sumOf { abs(it.x - x) + abs(it.y - y) } / spots.size
                return Frame(x, y, size.coerceAtLeast(1e-9))
            }
        }
    }
}
