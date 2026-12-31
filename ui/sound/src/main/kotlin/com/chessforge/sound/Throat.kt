package com.chessforge.sound

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/** Something spoken: [samples] between -1 and 1, [rate] of them in a second. */
internal class Recording(val samples: FloatArray, val rate: Int) {
    val seconds: Float get() = samples.size.toFloat() / rate
}

/**
 * What kind of professor speaks. The phone's own voice is the raw material, and only its pitch and its melody are made anew.
 *
 * @property pitch of his voice, in hertz, whatever that of the phone's voice is.
 * @property swing how much further his voice rises and falls than that of the phone.
 * @property head how much smaller his head is, which makes all vowels brighter.
 * @property slowness how much more time he takes.
 * @property wobble how much his voice trembles.
 * @property hoot how loud he hoots along with his own words.
 */
enum class Throat(internal val pitch: Float, internal val swing: Float, internal val head: Float, internal val slowness: Float, internal val wobble: Float = 0f, internal val hoot: Float = 0f) {
    EXCITED(pitch = 290f, swing = 1.8f, head = 1.16f, slowness = 1.04f),
    HOOTING(pitch = 270f, swing = 1.6f, head = 1.13f, slowness = 1.08f, hoot = 0.3f),
    TINY(pitch = 330f, swing = 1.3f, head = 1.24f, slowness = 1.16f),
    WOBBLY(pitch = 255f, swing = 2f, head = 1.1f, slowness = 1.18f, wobble = 0.055f),
    ;

    /** How fast the phone has to speak, compared with its usual way. The smaller head will make it faster again. */
    internal val readingRate: Float get() = 1 / (slowness * head)
}

/** The height of a voice, every [HOP] of a second, and where there is any: a hiss has none. */
internal class Melody(val pitch: FloatArray, val isVoiced: BooleanArray) {
    val middle: Float = exp(pitch.indices.filter { isVoiced[it] }.map { ln(pitch[it]) }.sorted().let { if (it.isEmpty()) ln(150f) else it[it.size / 2] })

    private fun at(second: Float) = (second / HOP).toInt().coerceIn(0, pitch.lastIndex)
    fun pitchAt(second: Float) = pitch[at(second)]
    fun isVoicedAt(second: Float) = isVoiced[at(second)]

    companion object {
        const val HOP = 0.005f
        private const val WINDOW = 0.04f
        private const val LOWEST = 70f
        private const val HIGHEST = 500f

        /** Compares the voice with itself a little later: it repeats itself once in every period. */
        fun of(recording: Recording): Melody {
            // The lowest tones are enough to find the pitch, and quicker to look through.
            val step = max(1, recording.rate / 6000)
            val low = recording.samples.smoothed(step).smoothed(step).let { all -> FloatArray(all.size / step) { all[it * step] } }
            val rate = recording.rate.toFloat() / step
            val window = (WINDOW * rate).toInt()
            val lags = (rate / HIGHEST).toInt()..(rate / LOWEST).toInt()
            val count = max(1, (recording.seconds / HOP).toInt())
            val pitch = FloatArray(count)
            val voiced = BooleanArray(count)
            val likeness = FloatArray(lags.last + 2)
            for (index in 0 until count) {
                val from = (index * HOP * rate).toInt() - window / 2
                if (from < 0 || from + window + lags.last + 1 >= low.size) continue
                var own = 0f
                for (i in from until from + window) own += low[i] * low[i]
                if (own / window < QUIET) continue
                for (lag in lags.first - 1..lags.last + 1) {
                    var both = 0f
                    var later = 0f
                    for (i in from until from + window) {
                        both += low[i] * low[i + lag]
                        later += low[i + lag] * low[i + lag]
                    }
                    likeness[lag] = both / sqrt(own * later + 1e-9f)
                }
                val best = lags.maxOf { likeness[it] }
                if (best < 0.6f) continue
                // Two periods are as much alike as one. The first good one counts.
                val lag = lags.first { likeness[it] >= best * 0.92f && likeness[it] >= likeness[it - 1] && likeness[it] >= likeness[it + 1] || it == lags.last }
                val (before, here, after) = Triple(likeness[lag - 1], likeness[lag], likeness[lag + 1])
                val bend = before - 2 * here + after
                pitch[index] = rate / (lag + if (abs(bend) < 1e-6f) 0f else (0.5f * (before - after) / bend).coerceIn(-0.5f, 0.5f))
                voiced[index] = true
            }
            return Melody(steadied(pitch, voiced), voiced)
        }

        /** Single mistakes disappear, and where there is no voice the pitch leads from one side to the other. */
        private fun steadied(pitch: FloatArray, voiced: BooleanArray): FloatArray {
            val known = pitch.indices.filter { voiced[it] }
            if (known.isEmpty()) return FloatArray(pitch.size) { 150f }
            val sure = FloatArray(known.size) { place -> (max(0, place - 4)..min(known.lastIndex, place + 4)).map { pitch[known[it]] }.sorted().let { it[it.size / 2] } }
            var next = 0
            return FloatArray(pitch.size) { index ->
                while (next < known.lastIndex && known[next] < index) next++
                val (before, after) = max(0, next - 1) to next
                val share = if (known[after] == known[before]) 1f else ((index - known[before]).toFloat() / (known[after] - known[before])).coerceIn(0f, 1f)
                sure[before] + (sure[after] - sure[before]) * share
            }.smoothed(5)
        }

        private const val QUIET = 1e-5f
    }
}

/**
 * Makes a professor out of an ordinary voice.
 *
 * Every period of the voice is cut out and set down again, closer to the next one than before (PSOLA). So the pitch and the melody can
 * be anything while the vowels stay what they are. Then all of it is played a little faster, which makes the head smaller.
 */
internal fun Throat.say(words: Recording): Recording {
    val loudest = words.samples.maxOfOrNull(::abs) ?: 0f
    if (loudest < SILENT) return words
    // Some phones speak softly.
    val spoken = Recording(FloatArray(words.samples.size) { words.samples[it] / loudest }, words.rate)
    val melody = Melody.of(spoken)
    val rate = spoken.rate
    val source = spoken.samples
    val marks = periods(spoken, melody)
    if (marks.size < 3) return words
    val wanted = pitch / head
    val made = FloatArray(source.size + rate / 10)
    var mark = 0
    var at = marks.first().toFloat()
    while (at < source.size) {
        while (mark < marks.lastIndex && abs(marks[mark + 1] - at) <= abs(marks[mark] - at)) mark++
        val middle = marks[mark]
        val second = at / rate
        val isVoiced = melody.isVoicedAt(second)
        val period = (if (melody.isVoicedAt(middle.toFloat() / rate)) rate / melody.pitchAt(middle.toFloat() / rate) else rate * HISS).roundToInt()
        val step = if (isVoiced) {
            val trembling = 1 + wobble * sin(2 * PI.toFloat() * TREMBLES * second)
            rate / (wanted * (melody.pitchAt(second) / melody.middle).pow(swing) * trembling).coerceIn(90f, 620f)
        } else {
            rate * HISS
        }
        // Closer together they add up to more.
        val loudness = if (isVoiced) sqrt(step / period).coerceAtMost(1f) else 1f
        for (offset in -period..period) {
            val from = middle + offset
            val to = at.roundToInt() + offset
            if (from in source.indices && to in made.indices) made[to] += source[from] * loudness * (0.5f + 0.5f * cos(PI.toFloat() * offset / period))
        }
        at += step
    }
    val quick = Recording(made.stretched(head), rate)
    return Recording((if (hoot > 0) hooting(quick, hoot) else quick.samples).evened(), rate)
}

/** Where each period of the voice begins, at its loudest point, and regular places where there is no voice. */
private fun periods(spoken: Recording, melody: Melody): List<Int> {
    val samples = spoken.samples
    val marks = mutableListOf(0)
    var at = 0
    while (true) {
        val second = at.toFloat() / spoken.rate
        val isVoiced = melody.isVoicedAt(second)
        val period = (if (isVoiced) spoken.rate / melody.pitchAt(second) else spoken.rate * HISS).roundToInt()
        at += period
        if (at >= samples.size) return marks
        if (isVoiced) {
            var loudest = max(0, at - period / 4)
            for (place in loudest..min(samples.lastIndex, at + period / 4)) if (abs(samples[place]) > abs(samples[loudest])) loudest = place
            at = loudest
        }
        if (at <= marks.last()) at = marks.last() + period
        if (at >= samples.size) return marks
        marks += at
    }
}

/** A pure tone that goes along with the voice, as loud as that is. */
private fun hooting(voice: Recording, loudness: Float): FloatArray {
    val melody = Melody.of(voice)
    val loud = FloatArray(voice.samples.size) { voice.samples[it] * voice.samples[it] }.smoothed(voice.rate / 25)
    var turn = 0f
    var strength = 0f
    return FloatArray(voice.samples.size) {
        val second = it.toFloat() / voice.rate
        turn = (turn + melody.pitchAt(second) / voice.rate) % 1f
        strength += ((if (melody.isVoicedAt(second)) 1f else 0f) - strength) * 60f / voice.rate
        voice.samples[it] + loudness * 1.4f * sin(2 * PI.toFloat() * turn) * sqrt(max(0f, loud[it])) * strength
    }
}

/** Played [faster] times as fast. */
private fun FloatArray.stretched(faster: Float) = FloatArray((size / faster).toInt()) {
    val place = it * faster
    val left = place.toInt().coerceAtMost(lastIndex)
    this[left] + (this[min(left + 1, lastIndex)] - this[left]) * (place - left)
}

/** As loud as his calls, however loud the phone's voice is, and without a crack where it would be too loud. */
private fun FloatArray.evened(): FloatArray {
    var sum = 0f
    var count = 0
    for (sample in this) if (abs(sample) > 0.01f) {
        sum += sample * sample
        count++
    }
    if (count == 0) return this
    val gain = LOUDNESS / sqrt(sum / count)
    return FloatArray(size) { tanh(this[it] * gain) }
}

/** The average of [width] neighbours. */
internal fun FloatArray.smoothed(width: Int): FloatArray {
    if (width < 2 || isEmpty()) return this
    val half = width / 2
    var sum = 0f
    for (index in 0..min(half, lastIndex)) sum += this[index]
    return FloatArray(size) { index ->
        if (index > 0) {
            if (index + half <= lastIndex) sum += this[index + half]
            if (index - half - 1 >= 0) sum -= this[index - half - 1]
        }
        sum / (min(lastIndex, index + half) - max(0, index - half) + 1)
    }
}

/** Where there is no pitch, pieces of this many seconds are set down as they were. */
private const val HISS = 0.005f
private const val TREMBLES = 6f
private const val SILENT = 1e-3f
private const val LOUDNESS = 0.11f
