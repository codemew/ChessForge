package com.chessforge.sound

import android.content.Context
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.job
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
    private val player = SoundPlayer(context, scope) { allows(it) }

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
        fun samples(sound: Sound): List<Float> {
            val bytes = context.resources.openRawResource(sound.file).readBytes()
            val data = ByteBuffer.wrap(bytes, WAVE_HEADER, bytes.size - WAVE_HEADER).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
            return List(data.remaining()) { data[it] / 32_768f }
        }
        val peaks = Sound.entries.associateWith { sound ->
            val samples = samples(sound)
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

    private companion object {
        const val WAVE_HEADER = 44
    }
}
