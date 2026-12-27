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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Plays the app's sounds as loud as games and music are, beside whatever else is playing, and not at all while the phone is
 * silent or only vibrates.
 *
 * To be used from the main thread.
 *
 * @param allows what the player wants to hear.
 */
class SoundPlayer(private val context: Context, private val scope: CoroutineScope, private val allows: (Sound) -> Boolean) : Sounds {

    private val main = Handler(Looper.getMainLooper())

    // Starting a sound can take longer than a frame, and two at a time would arrive in any order.
    private val stage = Dispatchers.Default.limitedParallelism(1)

    internal val pool by lazy {
        SoundPool.Builder()
            .setMaxStreams(MOST_AT_ONCE)
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .build()
    }
    private val files = mutableMapOf<Sound, Int>()
    private var due: Sound? = null
    private var played = 0

    /** Reads the sounds, so that the first one does not come late. */
    fun prepare() {
        scope.launch(stage) { Sound.entries.forEach(::read) }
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

    private fun read(sound: Sound): Int = files.getOrPut(sound) { pool.load(context, sound.file, 1) }

    private companion object {
        const val MOST_AT_ONCE = 5
        val PITCHES = floatArrayOf(1f, 1.03f, 0.975f, 1.015f, 0.96f)
    }
}

private val Sound.isWood: Boolean get() = this in Sound.LIFT..Sound.CAPTURE && this != Sound.IMPOSSIBLE && this != Sound.TICK

private val Context.isHushed: Boolean get() = getSystemService<AudioManager>()?.ringerMode != AudioManager.RINGER_MODE_NORMAL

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
