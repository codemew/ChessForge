package com.chessforge.sound

import com.google.common.collect.Range
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import org.junit.Test

/** He borrows a voice of our own here: a hum with a row of clicks that ring as in a mouth, falling and rising around a middle pitch. */
class ThroatTest {

    private fun vowel(pitch: Float, rate: Int = 22_050, seconds: Float = 1f, ring: Float = 700f, fading: Float = 600f): Recording {
        val samples = FloatArray((rate * seconds).toInt())
        var at = 0f
        while (at < samples.size) {
            val period = rate / (pitch * (1 + 0.12f * sin(2 * PI.toFloat() * 2f * at / rate)))
            for (i in 0 until rate / 60) {
                val place = at.toInt() + i
                if (place >= samples.size) break
                samples[place] += 0.3f * exp(-i * fading / rate) * sin(2 * PI.toFloat() * ring * i / rate)
                if (i < period) samples[place] += 0.12f * sin(2 * PI.toFloat() * i / period)
            }
            at += period
        }
        return Recording(samples, rate)
    }

    private fun Recording.loudness(from: Float, until: Float) = samples.slice((from * rate).toInt() until (until * rate).toInt()).let { part -> sqrt(part.sumOf { (it * it).toDouble() } / part.size).toFloat() }

    /** How much of a tone there is in it. */
    private fun Recording.strengthOf(tone: Float): Float {
        var (re, im) = 0.0 to 0.0
        samples.forEachIndexed { i, sample ->
            re += sample * cos(2 * PI * tone * i / rate)
            im += sample * sin(2 * PI * tone * i / rate)
        }
        return sqrt(re * re + im * im).toFloat() / samples.size
    }

    /** Where the mouth rings loudest, whatever the pitch is. */
    private fun Recording.ring(): Float = (400..1200 step 10).maxBy { middle -> (-60..60 step 5).sumOf { strengthOf((middle + it).toFloat()).toDouble() } }.toFloat()

    @Test
    fun `the pitch of a voice is found, whether it is high or low and however finely it was recorded`() {
        for (rate in listOf(16_000, 22_050, 24_000, 44_100)) for (pitch in listOf(85f, 120f, 210f, 300f)) {
            assertWithMessage("$pitch Hz at $rate").that(Melody.of(vowel(pitch, rate)).middle).isWithin(pitch * 0.05f).of(pitch)
        }
    }

    @Test
    fun `he talks as high as he is meant to, whoever lends him a voice`() {
        for (throat in Throat.entries) for (pitch in listOf(100f, 200f)) {
            assertWithMessage("$throat from $pitch Hz").that(Melody.of(throat.say(vowel(pitch))).middle).isWithin(throat.pitch * 0.1f).of(throat.pitch)
        }
    }

    @Test
    fun `his voice rises and falls further than the one he got it from`() {
        fun range(recording: Recording) = Melody.of(recording).run { pitch.filterIndexed { index, _ -> isVoiced[index] }.sorted().let { it[it.size * 9 / 10] / it[it.size / 10] } }
        val before = range(vowel(120f))
        for (throat in Throat.entries) assertWithMessage("$throat").that(range(throat.say(vowel(120f)))).isGreaterThan(before * 1.04f)
    }

    /** Played faster alone, a voice this high would be a chipmunk's and hard to understand. */
    @Test
    fun `a vowel stays the same vowel, only brighter by as much as his head is smaller`() {
        // The longer it rings, the clearer it is where.
        val clear = vowel(120f, fading = 260f)
        val before = clear.ring()
        for (throat in Throat.entries) assertWithMessage("$throat").that(throat.say(clear).ring() / before).isWithin(0.17f).of(throat.head)
    }

    @Test
    fun `it takes as long as it should`() {
        for (throat in Throat.entries) assertWithMessage("$throat").that(throat.say(vowel(120f, seconds = 2f)).seconds).isWithin(0.12f).of(2f / throat.head)
    }

    /** One of the first samples was silent from its second sentence on: a rounding error under a root had spread through all of it. */
    @Test
    fun `he is heard from beginning to end, as loud as his calls, and never too loud`() {
        val quiet = Recording(FloatArray(6_000), 22_050)
        for (throat in Throat.entries) for (loudness in listOf(0.02f, 0.4f, 3f)) {
            val words = Recording(vowel(130f).samples.map { it * loudness }.toFloatArray() + quiet.samples + vowel(150f).samples.map { it * loudness }.toFloatArray(), 22_050)
            val said = throat.say(words)
            assertWithMessage("$throat").that(said.samples.all { it.isFinite() && abs(it) < 1f }).isTrue()
            val end = said.seconds
            for ((from, until) in listOf(0.1f to 0.7f, end - 0.7f to end - 0.15f)) assertWithMessage("$throat at $loudness from $from").that(said.loudness(from, until)).isIn(Range.closed(0.05f, 0.25f))
            assertWithMessage("$throat between the words").that(said.loudness(end / 2 - 0.05f, end / 2 + 0.05f)).isLessThan(0.02f)
        }
    }

    @Test
    fun `what is no voice is left as it is`() {
        val random = Random(1)
        val hiss = Recording(FloatArray(22_050) { random.nextFloat() * 0.2f - 0.1f }, 22_050)
        for (throat in Throat.entries) {
            for (nothing in listOf(FloatArray(0), FloatArray(10), FloatArray(30_000))) assertThat(throat.say(Recording(nothing, 22_050)).samples.all { abs(it) < 1e-3f }).isTrue()
            val said = throat.say(hiss)
            assertWithMessage("$throat").that(said.loudness(0.1f, 0.7f)).isIn(Range.closed(0.05f, 0.25f))
            assertThat(Melody.of(said).isVoiced.count { it }).isLessThan(40)
        }
    }

    /** Longer than anything on a card, on a machine that has other things to do. */
    @Test
    fun `he does not have to think for long`() {
        val words = vowel(120f, seconds = 10f)
        Throat.HOOTING.say(words)
        val began = System.nanoTime()
        Throat.HOOTING.say(words)
        val took = (System.nanoTime() - began) / 1e6
        assertThat(took).isLessThan(5_000.0)
    }
}
