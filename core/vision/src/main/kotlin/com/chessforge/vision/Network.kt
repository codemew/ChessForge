package com.chessforge.vision

import java.io.DataInputStream
import java.io.InputStream
import kotlin.math.exp

/**
 * A small neural network, in plain Kotlin. It can only do what tools/reader.py writes down for it: the steps of a MobileNetV3
 * (https://arxiv.org/abs/1905.02244) one after the other. With that the app needs no library, and tests run the same code as a phone.
 */
internal class Network private constructor(val width: Int, val height: Int, private val steps: List<Step>) {

    /** Numbers of a picture with many layers: [data] holds one layer after the other. */
    private class Layers(val count: Int, val width: Int, val height: Int, val data: FloatArray) {
        val size get() = width * height
    }

    private sealed interface Step {
        fun run(input: Layers): Layers
    }

    /** What the network thinks of a picture of [width] x [height]: red, then green, then blue, each from 0 to 1. The chances add up to 1. */
    fun judge(picture: FloatArray): FloatArray {
        require(picture.size == 3 * width * height)
        val size = width * height
        var now = Layers(3, width, height, FloatArray(picture.size) { (picture[it] - MEAN[it / size]) / SPREAD[it / size] })
        val kept = ArrayDeque<Layers>()
        for (step in steps) when (step) {
            Keep -> kept.addLast(Layers(now.count, now.width, now.height, now.data.copyOf()))
            Add -> kept.removeLast().let { before -> for (i in now.data.indices) now.data[i] += before.data[i] }
            else -> now = step.run(now)
        }
        val most = now.data.max()
        val raised = FloatArray(now.data.size) { exp(now.data[it] - most) }
        val sum = raised.sum()
        return FloatArray(raised.size) { raised[it] / sum }
    }

    private data object Keep : Step {
        override fun run(input: Layers) = input
    }

    private data object Add : Step {
        override fun run(input: Layers) = input
    }

    /** What is left of every layer is its mean. */
    private data object Mean : Step {
        override fun run(input: Layers) = Layers(input.count, 1, 1, means(input))
    }

    /** Every pixel from those around it, in all layers or only in its own. */
    private class Filter(val inputs: Int, val outputs: Int, val side: Int, val stride: Int, val isOwnLayerOnly: Boolean, val bend: Int, val weights: FloatArray, val bias: FloatArray) : Step {
        override fun run(input: Layers): Layers {
            check(input.count == inputs)
            val out = if (side == 1) blend(input) else slide(input)
            bend(out.data, bend)
            return out
        }

        /** Four layers at once, since fetching and storing takes longer than adding. */
        private fun blend(input: Layers): Layers {
            val size = input.size
            val from = input.data
            val to = FloatArray(outputs * size)
            for (o in 0 until outputs) {
                val at = o * size
                java.util.Arrays.fill(to, at, at + size, bias[o])
                var i = 0
                while (i + 4 <= inputs) {
                    val w0 = weights[o * inputs + i]
                    val w1 = weights[o * inputs + i + 1]
                    val w2 = weights[o * inputs + i + 2]
                    val w3 = weights[o * inputs + i + 3]
                    val a = i * size
                    val b = a + size
                    val c = b + size
                    val d = c + size
                    for (p in 0 until size) to[at + p] += w0 * from[a + p] + w1 * from[b + p] + w2 * from[c + p] + w3 * from[d + p]
                    i += 4
                }
                while (i < inputs) {
                    val w = weights[o * inputs + i]
                    val a = i * size
                    for (p in 0 until size) to[at + p] += w * from[a + p]
                    i++
                }
            }
            return Layers(outputs, input.width, input.height, to)
        }

        private fun slide(input: Layers): Layers {
            val w = (input.width + stride - 1) / stride
            val h = (input.height + stride - 1) / stride
            val to = FloatArray(outputs * w * h)
            val reach = side / 2
            for (o in 0 until outputs) {
                val at = o * w * h
                java.util.Arrays.fill(to, at, at + w * h, bias[o])
                for (i in if (isOwnLayerOnly) o..o else 0 until inputs) {
                    val own = (if (isOwnLayerOnly) o else o * inputs + i) * side * side
                    for (ky in 0 until side) for (kx in 0 until side) {
                        val weight = weights[own + ky * side + kx]
                        for (y in 0 until h) {
                            val sy = y * stride + ky - reach
                            if (sy < 0 || sy >= input.height) continue
                            val row = i * input.size + sy * input.width + kx - reach
                            val first = if (kx < reach) (reach - kx + stride - 1) / stride else 0
                            val last = (input.width - 1 - (kx - reach)) / stride
                            var x = first
                            val end = minOf(w - 1, last)
                            while (x <= end) {
                                to[at + y * w + x] += weight * input.data[row + x * stride]
                                x++
                            }
                        }
                    }
                }
            }
            return Layers(outputs, w, h, to)
        }
    }

    /** Lets what the whole picture looks like decide how much each layer counts. */
    private class Weigh(val down: Filter, val up: Filter) : Step {
        override fun run(input: Layers): Layers {
            val shares = up.run(down.run(Layers(input.count, 1, 1, means(input)))).data
            for (c in 0 until input.count) for (p in c * input.size until (c + 1) * input.size) input.data[p] *= shares[c]
            return input
        }
    }

    companion object {
        private val MEAN = floatArrayOf(0.485f, 0.456f, 0.406f)
        private val SPREAD = floatArrayOf(0.229f, 0.224f, 0.225f)
        private const val MAGIC = 0x43464e31 // "CFN1"

        private fun means(input: Layers) = FloatArray(input.count) { c ->
            var sum = 0f
            for (p in c * input.size until (c + 1) * input.size) sum += input.data[p]
            sum / input.size
        }

        private fun bend(data: FloatArray, kind: Int) {
            when (kind) {
                1 -> for (i in data.indices) if (data[i] < 0) data[i] = 0f
                2 -> for (i in data.indices) data[i] *= ((data[i] + 3) / 6).coerceIn(0f, 1f)
                3 -> for (i in data.indices) data[i] = ((data[i] + 3) / 6).coerceIn(0f, 1f)
            }
        }

        fun read(source: InputStream): Network = DataInputStream(source.buffered()).use { input ->
            check(input.readInt() == MAGIC) { "Not a network" }
            val width = input.readUnsignedShort()
            val height = input.readUnsignedShort()
            Network(width, height, List(input.readUnsignedShort()) { input.step() })
        }

        private fun DataInputStream.step(): Step = when (val kind = readUnsignedByte()) {
            1 -> filter()
            2 -> Weigh(filter(), filter())
            3 -> Keep
            4 -> Add
            5 -> Mean
            else -> error("No step $kind")
        }

        /** Weights are bytes with one scale for all that lead to the same layer: a quarter of the size, and no difference that could be measured. */
        private fun DataInputStream.filter(): Filter {
            val inputs = readUnsignedShort()
            val outputs = readUnsignedShort()
            val side = readUnsignedByte()
            val stride = readUnsignedByte()
            val own = readBoolean()
            val bend = readUnsignedByte()
            val each = side * side * if (own) 1 else inputs
            val scales = FloatArray(outputs) { readFloat() }
            val bias = FloatArray(outputs) { readFloat() }
            val bytes = ByteArray(outputs * each).also(::readFully)
            return Filter(inputs, outputs, side, stride, own, bend, FloatArray(bytes.size) { bytes[it] * scales[it / each] }, bias)
        }
    }
}
