package com.chessforge.sound

import android.content.Context
import android.media.AudioManager
import android.os.Looper
import android.view.accessibility.AccessibilityManager
import androidx.annotation.RawRes
import androidx.test.core.app.ApplicationProvider
import com.google.common.collect.Range
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class SoundPlayerTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val phone = context.getSystemService(AudioManager::class.java)
    private val scope = CoroutineScope(Job())
    private var allows: (Sound) -> Boolean = { true }
    private var speaks = true
    private val player = SoundPlayer(context, scope, Random(3), { speaks }) { allows(it) }

    @Before
    fun turnPhoneOn() {
        phone.ringerMode = AudioManager.RINGER_MODE_NORMAL
    }

    /** Lets a moment pass, and then says how often each sound has been heard so far. */
    private fun heard(): Map<Sound, Int> {
        shadowOf(Looper.getMainLooper()).idle()
        runBlocking { scope.coroutineContext.job.children.toList().joinAll() }
        return Sound.entries.associateWith { shadowOf(player.pool).getResourcePlaybacks(it.file).size }.filterValues { it > 0 }
    }

    @Test
    fun `of all that is due at the same moment only what says most is heard`() {
        player.play(Sound.BACK)
        player.play(Sound.GO)
        player.play(Sound.TAP)
        assertThat(heard()).containsExactly(Sound.GO, 1)
        // A moment later it is another matter.
        player.play(Sound.TAP)
        assertThat(heard()).containsExactly(Sound.GO, 1, Sound.TAP, 1)
    }

    @Test
    fun `a phone that is silent or only vibrates stays silent`() {
        for (mode in listOf(AudioManager.RINGER_MODE_SILENT, AudioManager.RINGER_MODE_VIBRATE)) {
            phone.ringerMode = mode
            player.play(Sound.WON)
            assertThat(heard()).isEmpty()
        }
        // What was not to be heard is not made up for later.
        phone.ringerMode = AudioManager.RINGER_MODE_NORMAL
        assertThat(heard()).isEmpty()
        player.play(Sound.MOVE)
        assertThat(heard()).containsExactly(Sound.MOVE, 1)
    }

    @Test
    fun `what the player does not want to hear does not drown out the rest`() {
        allows = Sound::isOfTheGame
        player.play(Sound.MOVE)
        player.play(Sound.RIGHT)
        assertThat(heard()).containsExactly(Sound.MOVE, 1)
    }

    @Test
    fun `two moves never sound quite the same, but a tune is always in tune`() {
        repeat(3) {
            player.play(Sound.MOVE)
            heard()
            player.play(Sound.RIGHT)
            heard()
        }
        fun pitches(sound: Sound) = shadowOf(player.pool).getResourcePlaybacks(sound.file).map { it.rate }
        assertThat(pitches(Sound.MOVE).toSet()).hasSize(3)
        assertThat(pitches(Sound.MOVE).all { it in 0.95f..1.05f }).isTrue()
        assertThat(pitches(Sound.RIGHT).toSet()).containsExactly(1f)
    }

    @Test
    fun `everything the game itself says is heard in games only`() {
        assertThat(Sound.entries.filter { it.isOfTheGame }).containsExactly(
            Sound.LIFT, Sound.IMPOSSIBLE, Sound.TICK, Sound.SETUP, Sound.UNDO, Sound.ANSWER, Sound.MOVE, Sound.CASTLE, Sound.CAPTURE, Sound.PROMOTE,
            Sound.CHECK, Sound.MATE, Sound.HURRY, Sound.START, Sound.DRAWN, Sound.LOST, Sound.WON,
        )
    }

    @Test
    fun `every sound has its own file, begins and ends in silence, and touching something is softer than moving a piece`() {
        assertThat(Sound.entries.map { it.file }.toSet()).hasSize(Sound.entries.size)
        val peaks = Sound.entries.associateWith { sound ->
            val samples = samples(sound.file)
            assertWithMessage("$sound begins").that(abs(samples.first())).isLessThan(0.002f)
            assertWithMessage("$sound ends").that(abs(samples.last())).isLessThan(0.002f)
            // Nobody wants to wait for a sound to be over.
            assertWithMessage("$sound, seconds").that(samples.size / 32_000f).isLessThan(if (sound < Sound.LIFT) 0.45f else 2.2f)
            samples.maxOf(::abs)
        }
        val touched = peaks.filterKeys { it < Sound.LIFT }.values.max()
        assertThat(touched).isLessThan(0.25f)
        for (sound in listOf(Sound.MOVE, Sound.ANSWER, Sound.CAPTURE, Sound.CASTLE)) assertThat(peaks.getValue(sound)).isGreaterThan(3 * touched)
        assertThat(peaks.values.max()).isAtMost(0.81f)
    }

    /** What Hoot has said since the last time, by the number of the file. Android reads a call when it is wanted for the first time. */
    private fun said(call: Call): List<Int> {
        moment()
        finishReading(call)
        return call.files.flatMap { file -> shadowOf(player.voices).getResourcePlaybacks(file).map { file } }.also { shadowOf(player.voices).clearPlayed() }
    }

    /** Robolectric does not say by itself that a file has been read, and complains about those that nobody has asked for. */
    private fun finishReading(call: Call) {
        for (file in call.files) try { shadowOf(player.voices).notifyResourceLoaded(file, true) } catch (_: IllegalArgumentException) {}
        moment()
    }

    private fun moment() {
        shadowOf(Looper.getMainLooper()).idle()
        runBlocking { scope.coroutineContext.job.children.toList().joinAll() }
    }

    @Test
    fun `every call for a mood has its turn before one comes again, and none comes twice in a row`() {
        val calls = List(3 * Call.LAUGHING.files.size) {
            player.call(Call.LAUGHING)
            said(Call.LAUGHING).single()
        }
        for (round in calls.chunked(Call.LAUGHING.files.size)) assertThat(round).containsExactlyElementsIn(Call.LAUGHING.files.toList())
        assertThat(calls.zipWithNext().none { (one, next) -> one == next }).isTrue()
    }

    @Test
    fun `he never talks over himself`() {
        player.call(Call.EXPLAINING)
        // He has something else to say before Android has even read the first.
        player.call(Call.SHOCKED)
        moment()
        finishReading(Call.EXPLAINING)
        assertThat(said(Call.EXPLAINING)).isEmpty()
        assertThat(said(Call.SHOCKED)).hasSize(1)
        // And whoever leaves the page does not hear the rest.
        player.call(Call.EXPLAINING)
        player.hush()
        assertThat(said(Call.EXPLAINING)).isEmpty()
    }

    @Test
    fun `he is silent if he is not wanted, on a silent phone, and while somebody has the screen read out`() {
        speaks = false
        player.call(Call.WAVING)
        speaks = true
        phone.ringerMode = AudioManager.RINGER_MODE_VIBRATE
        player.call(Call.WAVING)
        phone.ringerMode = AudioManager.RINGER_MODE_NORMAL
        val reader = shadowOf(context.getSystemService(AccessibilityManager::class.java))
        reader.setTouchExplorationEnabled(true)
        player.call(Call.WAVING)
        assertThat(said(Call.WAVING)).isEmpty()
        reader.setTouchExplorationEnabled(false)
        player.call(Call.WAVING)
        assertThat(said(Call.WAVING)).hasSize(1)
    }

    @Test
    fun `there are several calls for every mood, all of them softer than a move`() {
        assertThat(Call.entries.flatMap { it.files.toList() }.toSet()).hasSize(Call.entries.sumOf { it.files.size })
        for (call in Call.entries) {
            assertWithMessage("$call").that(call.files.size).isAtLeast(if (call == Call.ASLEEP) 2 else 3)
            for (file in call.files) {
                val samples = samples(file)
                assertWithMessage("$call begins").that(abs(samples.first())).isLessThan(0.002f)
                assertWithMessage("$call ends").that(abs(samples.last())).isLessThan(0.002f)
                assertWithMessage("$call, seconds").that(samples.size / 16_000f).isLessThan(2.6f)
                assertWithMessage("$call, loudness").that(samples.maxOf(::abs)).isIn(Range.closed(0.03f, 0.3f))
            }
        }
        // He explains for as long as there is something to explain.
        val seconds = listOf(Call.SAYING, Call.TELLING, Call.EXPLAINING).map { call -> call.files.map { samples(it).size / 16_000f } }
        assertThat(seconds[0].max()).isLessThan(seconds[1].min())
        assertThat(seconds[1].max()).isLessThan(seconds[2].min())
    }

    private fun samples(@RawRes file: Int): List<Float> {
        val bytes = context.resources.openRawResource(file).readBytes()
        val data = ByteBuffer.wrap(bytes, WAVE_HEADER, bytes.size - WAVE_HEADER).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        return List(data.remaining()) { data[it] / 32_768f }
    }

    private companion object {
        const val WAVE_HEADER = 44
    }
}
