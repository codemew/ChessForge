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
import android.view.accessibility.AccessibilityManager
import androidx.annotation.RawRes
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Plays the app's sounds as loud as games and music are, beside whatever else is playing, and not at all while the phone is
 * silent or only vibrates.
 *
 * To be used from the main thread.
 *
 * @param random decides which of Professor Hoot's calls for a mood comes next.
 * @param allows what the player wants to hear.
 * @param speaks whether the player wants to hear Professor Hoot.
 */
class SoundPlayer(
    private val context: Context,
    private val scope: CoroutineScope,
    private val random: Random,
    private val speaks: () -> Boolean,
    private val allows: (Sound) -> Boolean,
) : Sounds {

    private val main = Handler(Looper.getMainLooper())

    // Starting a sound can take longer than a frame, and two at a time would arrive in any order.
    private val stage = Dispatchers.Default.limitedParallelism(1)

    internal val pool by lazy {
        SoundPool.Builder()
            .setMaxStreams(MOST_AT_ONCE)
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .build()
            .apply { setOnLoadCompleteListener { _, file, _ -> scope.launch(stage) { begin(file) } } }
    }

    // By the number of the resource. Only to be used on the stage, like all that follows.
    private val files = mutableMapOf<Int, Int>()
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
        scope.launch(stage) { Sound.entries.forEach { read(it.file) } }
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
        scope.launch(stage) { pool.play(read(sound.file), 1f, 1f, 1, 0, pitch) }
    }

    override fun call(call: Call) {
        // Two voices at once are one too many.
        if (!speaks() || context.isHushed || context.isReadAloud) return
        val file = nextOf(call)
        val pitch = PITCHES[played++ % PITCHES.size]
        scope.launch(stage) {
            beak.withLock {
                fadeOut()
                val sound = read(file)
                next = sound to pitch
                if (sound in ready) begin(sound)
            }
        }
    }

    override fun hush() {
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
        voice = pool.play(file, 1f, 1f, 1, 0, pitch)
    }

    /** Broken off at once it would crack. */
    private suspend fun fadeOut() {
        next = null
        if (voice == 0) return
        for (volume in FADING) {
            pool.setVolume(voice, volume, volume)
            delay(12)
        }
        pool.stop(voice)
        voice = 0
    }

    private fun read(@RawRes file: Int): Int = files.getOrPut(file) { pool.load(context, file, 1) }

    private companion object {
        const val MOST_AT_ONCE = 6
        val FADING = floatArrayOf(0.6f, 0.3f, 0.1f)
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
