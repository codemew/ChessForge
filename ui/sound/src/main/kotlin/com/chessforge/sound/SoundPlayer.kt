package com.chessforge.sound

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Plays the app's sounds as loud as games and music are, beside whatever else is playing, and not at all while the phone is
 * silent or only vibrates.
 *
 * To be used from the main thread.
 *
 * @param random decides which of Professor Hoot's calls for a mood comes next.
 * @param allows what the player wants to hear.
 * @param speaks whether the player wants to hear Professor Hoot.
 * @param throat how he talks, or null if he only hoots.
 * @param pace how fast he talks, compared with his usual way.
 */
class SoundPlayer(
    private val context: Context,
    private val scope: CoroutineScope,
    private val random: Random,
    private val speaks: () -> Boolean,
    private val throat: () -> Throat? = { null },
    private val pace: () -> Float = { 1f },
    private val allows: (Sound) -> Boolean,
) : Sounds {

    private val main = Handler(Looper.getMainLooper())

    // Starting a sound can take longer than a frame, and two at a time would arrive in any order.
    private val stage = Dispatchers.Default.limitedParallelism(1)

    internal val pool by lazy { poolOf(MOST_AT_ONCE) }

    /** Hoot's own. A pool reads one file after the other, and he would have to wait for all the sounds before he can say hello. */
    internal val voices by lazy { poolOf(1).apply { setOnLoadCompleteListener { _, file, _ -> scope.launch(stage) { begin(file) } } } }

    // What has been read, by the number of the resource. Only to be used on the stage, like all that follows.
    private val sounds = mutableMapOf<Int, Int>()
    private val voiced = mutableMapOf<Int, Int>()
    private val ready = mutableSetOf<Int>()

    /** Whoever holds it decides what Hoot says. Fading out takes a moment, in which somebody else may want something else. */
    private val beak = Mutex()

    /** What he is about to say as soon as it has been read, and what he is saying. */
    private var next: Pair<Int, Float>? = null
    private var voice = 0

    private var due: Sound? = null
    private var played = 0

    /** The calls for each mood that have not had their turn yet. */
    private val calls = mutableMapOf<Call, List<Int>>()
    private val lastCalls = mutableMapOf<Call, Int>()

    /** Reads the sounds, so that the first one does not come late. Hoot's calls are read when they are wanted, as nobody hears all of them. */
    fun prepare() {
        scope.launch(stage) { Sound.entries.forEach(::read) }
        scope.launch(Dispatchers.Main) {
            // The first page comes first. By then it is also known whether he may talk.
            delay(WAKING_MILLIS)
            if (throat() != null && speaks()) mouth.prepare()
        }
    }

    override fun play(sound: Sound) {
        if (!allows(sound)) return
        val before = due
        // Whatever else is due by the time this has been dealt with belongs to the same moment.
        if (before == null) main.post(::playDue)
        if (before == null || sound > before) due = sound
    }

    private fun playDue() {
        val sound = due ?: return
        due = null
        if (context.isHushed) return
        // Two pieces of wood never sound quite the same.
        val pitch = if (sound.isWood) PITCHES[played++ % PITCHES.size] else 1f
        scope.launch(stage) { pool.play(read(sound), 1f, 1f, 1, 0, pitch) }
    }

    /** To be changed only by tests. */
    internal var mouth = Mouth(PhoneReader(context), PhoneLoudspeaker)

    private val aloud = Aloud(context.resources)

    /** While he is getting ready to talk, and while he does. */
    private var talk: Job? = null

    override var isTalking by mutableStateOf(false)
        private set

    override var canTalk by mutableStateOf(true)
        private set

    /** When it turned out that the phone has no voice, by the clock that never stops. Somebody may install one. */
    private var failedAt = 0L

    // Two voices at once are one too many.
    private val isHeard: Boolean get() = speaks() && !context.isHushed && !context.isReadAloud

    override fun say(words: String, before: Call?, after: Call?): Boolean {
        val throat = throat()
        if (words.isBlank() || throat == null || !isHeard) return false
        if (!canTalk && SystemClock.elapsedRealtime() - failedAt < TRY_AGAIN_MILLIS) return false
        hush()
        val hoot = before?.let(::hoot)
        val pace = pace()
        val asked = SystemClock.elapsedRealtime()
        talk = scope.launch(Dispatchers.Main) {
            try {
                canTalk = mouth.prepare()
                if (!canTalk) failedAt = SystemClock.elapsedRealtime()
                val hasTalked = canTalk && mouth.say(aloud.of(words), throat, pace) {
                    withContext(Dispatchers.Main) {
                        delay(asked + (hoot?.let(::lasting) ?: 0) - SystemClock.elapsedRealtime())
                        // Much later nobody knows any more what he is talking about.
                        isTalking = SystemClock.elapsedRealtime() - asked < LATEST_MILLIS
                        isTalking
                    }
                }
                // Without words he can still hoot, if he has not yet.
                (if (hasTalked) after else Call.SAYING.takeIf { before == null })?.let(::hoot)
            } finally {
                isTalking = false
            }
        }
        return true
    }

    /** Milliseconds that a call takes. All of them are of the same kind: 16,000 numbers of two bytes in a second. */
    private fun lasting(file: Int): Long = context.resources.openRawResourceFd(file).use { it.length } / 32

    override fun call(call: Call) {
        if (!isHeard) return
        talk?.cancel()
        hoot(call)
    }

    private fun hoot(call: Call): Int {
        val file = nextOf(call)
        val pitch = PITCHES[played++ % PITCHES.size]
        scope.launch(stage) {
            beak.withLock {
                fadeOut()
                val known = voiced.getOrPut(file) { voices.load(context, file, 1) }
                next = known to pitch
                if (known in ready) begin(known)
            }
        }
        return file
    }

    override fun hush() {
        talk?.cancel()
        scope.launch(stage) { beak.withLock { fadeOut() } }
    }

    /** All calls for a mood have their turn before one comes again, and never the same one twice in a row. */
    private fun nextOf(call: Call): Int {
        val left = calls[call].orEmpty().ifEmpty {
            val shuffled = call.files.toList().shuffled(random)
            if (shuffled.first() == lastCalls[call]) shuffled.drop(1) + shuffled.first() else shuffled
        }
        calls[call] = left.drop(1)
        return left.first().also { lastCalls[call] = it }
    }

    private fun begin(file: Int) {
        ready += file
        val (wanted, pitch) = next ?: return
        if (wanted != file) return
        next = null
        voice = voices.play(file, 1f, 1f, 1, 0, pitch)
    }

    /** Broken off at once it would crack. */
    private suspend fun fadeOut() {
        next = null
        if (voice == 0) return
        for (volume in FADING) {
            voices.setVolume(voice, volume, volume)
            delay(12)
        }
        voices.stop(voice)
        voice = 0
    }

    private fun read(sound: Sound): Int = sounds.getOrPut(sound.file) { pool.load(context, sound.file, 1) }

    private fun poolOf(streams: Int): SoundPool = SoundPool.Builder()
        .setMaxStreams(streams)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        .build()

    private companion object {
        const val MOST_AT_ONCE = 5
        const val TRY_AGAIN_MILLIS = 60_000L
        const val LATEST_MILLIS = 5_000L
        const val WAKING_MILLIS = 400L
        val PITCHES = floatArrayOf(1f, 1.03f, 0.975f, 1.015f, 0.96f)
    }
}

private val Sound.isWood: Boolean get() = this in Sound.LIFT..Sound.CAPTURE && this != Sound.IMPOSSIBLE && this != Sound.TICK

private val Context.isHushed: Boolean get() = getSystemService<AudioManager>()?.ringerMode != AudioManager.RINGER_MODE_NORMAL

/** Whether somebody listens to the screen instead of looking at it. */
private val Context.isReadAloud: Boolean get() = getSystemService<AccessibilityManager>()?.isTouchExplorationEnabled == true

/** Whether the phone is silent or only vibrates, so that the app is silent as well. */
@Composable
fun isPhoneHushed(): Boolean {
    val context = LocalContext.current
    var isHushed by remember { mutableStateOf(context.isHushed) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                isHushed = context.isHushed
            }
        }
        ContextCompat.registerReceiver(context, receiver, IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION), ContextCompat.RECEIVER_NOT_EXPORTED)
        isHushed = context.isHushed
        onDispose { context.unregisterReceiver(receiver) }
    }
    return isHushed
}
