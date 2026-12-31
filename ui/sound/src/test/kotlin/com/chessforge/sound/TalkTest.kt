package com.chessforge.sound

import android.content.Context
import android.media.AudioManager
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.view.accessibility.AccessibilityManager
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration
import java.util.Collections
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowSystemClock

/** Professor Hoot with words, on a phone whose voice and loudspeaker belong to the test. */
@RunWith(RobolectricTestRunner::class)
class TalkTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val phone = context.getSystemService(AudioManager::class.java)
    private val job = Job()
    private var speaks = true
    private var throat: Throat? = Throat.HOOTING
    private var pace = 1f
    private val player = SoundPlayer(context, CoroutineScope(job), Random(3), { speaks }, { throat }, { pace }) { true }

    /** What the phone was asked to read, and how fast. */
    private val read = Collections.synchronizedList(mutableListOf<Pair<String, Float>>())
    private var hasVoice = true
    private var canRead = true
    private var readingMillis = 0L

    /** What has been heard to its end, or was broken off. */
    private val ended = Collections.synchronizedList(mutableListOf<String>())
    private var playing: CompletableDeferred<Unit>? = null

    @Before
    fun lendVoice() {
        phone.ringerMode = AudioManager.RINGER_MODE_NORMAL
        player.mouth = Mouth(
            reader = object : Reader {
                override suspend fun prepare() = hasVoice
                override suspend fun read(words: String, rate: Float): Recording? {
                    read += words to rate
                    delay(readingMillis)
                    return if (canRead) Recording(FloatArray(8_000) { 0.3f * sin(2 * PI.toFloat() * 120 * it / 16_000) }, 16_000) else null
                }
            },
            loudspeaker = {
                val end = CompletableDeferred<Unit>().also { playing = it }
                try {
                    end.await()
                    ended += "heard"
                } finally {
                    playing = null
                    if (!end.isCompleted) ended += "broken off"
                }
            },
        )
    }

    @After
    fun tidyUp() = job.cancel()

    private fun waitFor(what: String, isSo: () -> Boolean) {
        repeat(1_000) {
            shadowOf(Looper.getMainLooper()).idleFor(20, TimeUnit.MILLISECONDS)
            if (isSo()) return
            Thread.sleep(5)
        }
        throw AssertionError("No $what")
    }

    private fun hearSentence() {
        waitFor("sentence") { playing != null }
        assertThat(player.isTalking).isTrue()
        playing!!.complete(Unit)
        waitFor("end of the sentence") { playing?.isCompleted != true }
    }

    private fun hooted(call: Call): Int {
        for (file in call.files) try { shadowOf(player.voices).notifyResourceLoaded(file, true) } catch (_: IllegalArgumentException) {}
        shadowOf(Looper.getMainLooper()).idle()
        Thread.sleep(50)
        return call.files.sumOf { shadowOf(player.voices).getResourcePlaybacks(it).size }
    }

    @Test
    fun `he hoots, says his words sentence by sentence, and laughs at the end`() {
        assertThat(player.say("Oh dear! Nxf7+ wins a rook. What a fork.", before = Call.WORRIED, after = Call.LAUGHING)).isTrue()
        assertThat(player.isTalking).isFalse()
        waitFor("hoot") { hooted(Call.WORRIED) == 1 }
        repeat(3) { hearSentence() }
        waitFor("laugh") { hooted(Call.LAUGHING) == 1 }
        assertThat(player.isTalking).isFalse()
        assertThat(read.map { it.first }).containsExactly("Oh dear!", "knight takes F7, check wins a rook.", "What a fork.").inOrder()
        assertThat(ended).containsExactly("heard", "heard", "heard")
    }

    @Test
    fun `whoever goes on does not have to listen to the rest`() {
        player.say("One. Two. Three. Four. Five.", after = Call.LAUGHING)
        hearSentence()
        waitFor("second sentence") { playing != null }
        player.hush()
        waitFor("silence") { !player.isTalking }
        assertThat(ended).containsExactly("heard", "broken off")
        // Nothing was read in advance that nobody will hear, but for the next two.
        assertThat(read.size).isAtMost(4)
        assertThat(hooted(Call.LAUGHING)).isEqualTo(0)

        // What is new is said instead of the old.
        player.say("Six.")
        waitFor("sentence") { playing != null }
        player.say("Seven.")
        waitFor("end of the old one") { ended.count { it == "broken off" } == 2 }
        hearSentence()
        assertThat(read.last().first).isEqualTo("Seven.")
        player.say("Eight.")
        waitFor("sentence") { playing != null }
        player.call(Call.SHOCKED)
        waitFor("end of the words") { ended.count { it == "broken off" } == 3 }
        waitFor("hoot") { hooted(Call.SHOCKED) == 1 }
    }

    @Test
    fun `without a voice on the phone he hoots, and tries again when there may be one`() {
        hasVoice = false
        assertThat(player.canTalk).isTrue()
        assertThat(player.say("Hello.")).isTrue()
        waitFor("answer") { !player.canTalk }
        waitFor("hoot") { hooted(Call.SAYING) == 1 }
        assertThat(player.isTalking).isFalse()
        // Now it is known, and whoever asks sees to the hooting.
        assertThat(player.say("Hello.")).isFalse()
        hasVoice = true
        shadowOf(Looper.getMainLooper()).idleFor(61, TimeUnit.SECONDS)
        assertThat(player.say("Hello.")).isTrue()
        hearSentence()
        waitFor("news") { player.canTalk }
    }

    /** A phone may be busy. That is no reason to say that it has no voice. */
    @Test
    fun `what would come too late is not said, and he hoots instead`() {
        canRead = false
        assertThat(player.say("Hello.")).isTrue()
        waitFor("hoot") { hooted(Call.SAYING) == 1 }
        assertThat(player.canTalk).isTrue()
        canRead = true
        readingMillis = 300
        player.say("Good evening.")
        // While the phone reads, time goes by on its clock.
        shadowOf(Looper.getMainLooper()).idle()
        ShadowSystemClock.advanceBy(Duration.ofSeconds(6))
        waitFor("hoot") { hooted(Call.SAYING) == 2 }
        assertThat(ended).isEmpty()
        assertThat(player.canTalk).isTrue()
        assertThat(player.isTalking).isFalse()
    }

    @Test
    fun `he does not talk where he may only hoot, on a silent phone, or while the screen is read out`() {
        fun isQuiet() = assertThat(player.say("Hello.")).isFalse()
        throat = null
        isQuiet()
        throat = Throat.TINY
        speaks = false
        isQuiet()
        speaks = true
        phone.ringerMode = AudioManager.RINGER_MODE_SILENT
        isQuiet()
        phone.ringerMode = AudioManager.RINGER_MODE_NORMAL
        val reader = shadowOf(context.getSystemService(AccessibilityManager::class.java))
        reader.setTouchExplorationEnabled(true)
        isQuiet()
        reader.setTouchExplorationEnabled(false)
        assertThat(read).isEmpty()
        assertThat(player.say("  ")).isFalse()
        assertThat(player.say("Hello.")).isTrue()
    }

    @Test
    fun `he talks as fast as the player likes`() {
        for (wanted in listOf(1f, 1.2f, 0.85f)) {
            pace = wanted
            player.say("Hello.")
            hearSentence()
            assertThat(read.last().second).isWithin(0.001f).of(Throat.HOOTING.readingRate * wanted)
        }
    }

    @Test
    fun `only a voice that needs no internet is asked, British and a man's if there is one`() {
        fun voice(name: String, locale: Locale, quality: Int = Voice.QUALITY_NORMAL, online: Boolean = false, isThere: Boolean = true) =
            Voice(name, locale, quality, Voice.LATENCY_NORMAL, online, if (isThere) emptySet() else setOf(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED))

        val american = voice("en-us-x-iom-local", Locale.US, Voice.QUALITY_VERY_HIGH)
        val woman = voice("en-gb-x-fis-local", Locale.UK, Voice.QUALITY_VERY_HIGH)
        val man = voice("en-gb-x-rjs-local", Locale.UK)
        val online = voice("en-gb-x-rjs-network", Locale.UK, Voice.QUALITY_VERY_HIGH, online = true)
        val absent = voice("en-gb-x-gbd-local", Locale.UK, Voice.QUALITY_VERY_HIGH, isThere = false)
        val german = voice("de-de-x-deb-local", Locale.GERMANY, Voice.QUALITY_VERY_HIGH)
        assertThat(PhoneReader.best(listOf(german, american, online, woman, man, absent))).isEqualTo(man)
        assertThat(PhoneReader.best(listOf(american, woman))).isEqualTo(woman)
        assertThat(PhoneReader.best(listOf(german, american))).isEqualTo(american)
        assertThat(PhoneReader.best(listOf(german, online, absent))).isNull()
    }

    @Test
    fun `what the phone writes down is understood, and anything else is not mistaken for a voice`() {
        fun file(rate: Int = 24_000, channels: Int = 1, bits: Int = 16, size: Int? = null, extra: Boolean = false): ByteArray {
            val data = ByteBuffer.allocate(200).order(ByteOrder.LITTLE_ENDIAN)
            data.put("RIFF".toByteArray()).putInt(0).put("WAVE".toByteArray())
            if (extra) data.put("LIST".toByteArray()).putInt(3).put(byteArrayOf(1, 2, 3, 0))
            data.put("fmt ".toByteArray()).putInt(16).putShort(1).putShort(channels.toShort()).putInt(rate).putInt(rate * channels * bits / 8).putShort((channels * bits / 8).toShort()).putShort(bits.toShort())
            data.put("data".toByteArray()).putInt(size ?: (4 * channels)).also { repeat(channels) { data.putShort(16_384) }; repeat(channels) { data.putShort(-8_192) } }
            return data.array().copyOf(data.position())
        }
        for (extra in listOf(false, true)) for (channels in 1..2) {
            // Some engines do not know the size when they write it.
            for (size in listOf(null, -1, 0x7FFFFFFF)) {
                val recording = checkNotNull(PhoneReader.wav(file(channels = channels, size = size, extra = extra)))
                assertWithMessage("$channels $size $extra").that(recording.samples.toList()).containsExactly(0.5f, -0.25f).inOrder()
                assertThat(recording.rate).isEqualTo(24_000)
            }
        }
        for (other in listOf(ByteArray(0), ByteArray(100), file(bits = 8), file(rate = 1), file(channels = 3))) assertThat(PhoneReader.wav(other)).isNull()
    }
}
