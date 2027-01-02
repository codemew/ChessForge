package com.chessforge.vision

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.abs
import org.junit.Test

class NetworkTest {
    private val network = Network.read(checkNotNull(javaClass.getResourceAsStream("/vision/pieces.net")))

    /** The picture that tools/reader.py shows it as well. */
    private fun picture(): FloatArray {
        val w = network.width
        val h = network.height
        return FloatArray(3 * w * h) { p ->
            val x = p % w
            val y = p / w % h
            when (p / (w * h)) {
                0 -> (x * 7 + y * 3) % 50 / 50f
                1 -> x * y % 37 / 37f
                else -> (abs(x - w / 2f) + abs(y - h / 2f)) / (w / 2f + h / 2f)
            }
        }
    }

    @Test
    fun `it comes to the same answer as the program it was trained with`() {
        val wanted = checkNotNull(javaClass.getResourceAsStream("/vision/expected.txt")).bufferedReader().readText().trim().split(' ').map { it.toFloat() }
        val chances = network.judge(picture())
        assertThat(chances.sum()).isWithin(1e-3f).of(1f)
        // Weights are kept as bytes, so not to the last digit.
        for (k in wanted.indices) assertWithMessage("$k").that(chances[k]).isWithin(0.03f).of(wanted[k])
    }

    @Test
    fun `the same picture gets the same answer, and the picture is left as it was`() {
        val picture = picture()
        val before = picture.copyOf()
        assertThat(network.judge(picture)).isEqualTo(network.judge(picture))
        assertThat(picture).isEqualTo(before)
    }
}
