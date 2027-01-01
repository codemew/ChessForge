package com.chessforge.sound

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalSoundEffect
import androidx.compose.ui.platform.SoundEffect
import kotlinx.coroutines.delay

/** Makes sounds, or not: that is up to the player's settings and to how the phone is set. Whoever asks does not need to care. */
fun interface Sounds {
    fun play(sound: Sound)

    /** Lets Professor Hoot say something. He never talks over himself: what he is saying ends there. */
    fun call(call: Call) = Unit

    /**
     * Lets him talk: a call [before], then the [words], and another call [after] them.
     *
     * @return false if he only hoots, which is then up to whoever asks.
     */
    fun say(words: String, before: Call? = null, after: Call? = null): Boolean = false

    /** He says no more. */
    fun hush() = Unit

    /** Whether he is saying words at the moment. */
    val isTalking: Boolean get() = false

    /** Whether the phone has a voice to talk with, as far as is known. */
    val canTalk: Boolean get() = true
}

/** Whether Professor Hoot talks or only hoots, and how a page changes that. */
class Talking(val isOn: Boolean, val change: (Boolean) -> Unit)

/** Null where he is not heard at all. */
val LocalTalking = compositionLocalOf<Talking?> { null }

/** Silent, unless there is somebody to play. */
val LocalSounds = staticCompositionLocalOf { Sounds {} }

/**
 * Lets [sounds] be heard in [content], and there everything that can be pressed says [Sound.TAP], also in dialogues and
 * menus. It takes the place of Android's own click.
 */
@Composable
fun WithSounds(sounds: Sounds, content: @Composable () -> Unit) = CompositionLocalProvider(LocalSounds provides sounds) { Sounding(Sound.TAP, content) }

/** Whatever can be pressed in [content] makes this [sound], or if it is null, the one it would have made anyway. */
@Composable
fun Sounding(sound: Sound?, content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalSoundEffect provides if (sound == null) LocalSoundEffect.current else Press(LocalSounds.current, sound), content = content)

/** A switch in [content] sounds different when it is turned on and when it is turned off. */
@Composable
fun Switching(isOn: Boolean, content: @Composable () -> Unit) = Sounding(if (isOn) Sound.OFF else Sound.ON, content)

private data class Press(val sounds: Sounds, val sound: Sound) : SoundEffect {
    override fun playClickSound() = sounds.play(sound)
}

/** Plays [sound] when [occasion] becomes another one, after [wait] milliseconds. What is already there when a page opens or the phone is turned stays silent. */
@Composable
fun SoundOf(occasion: Any?, sound: Sound?, wait: Long = 0) {
    val sounds = LocalSounds.current
    val known = remember { arrayOf(occasion) }
    LaunchedEffect(occasion) {
        if (known[0] == occasion) return@LaunchedEffect
        known[0] = occasion
        if (sound == null) return@LaunchedEffect
        delay(wait)
        sounds.play(sound)
    }
}

/** Plays [sound] as soon as this is on the screen, once for each [occasion], also if the phone is turned meanwhile. */
@Composable
fun SoundOnce(occasion: String, sound: Sound) {
    val sounds = LocalSounds.current
    var isHeard by rememberSaveable(occasion) { mutableStateOf(false) }
    LaunchedEffect(occasion) {
        if (!isHeard) sounds.play(sound)
        isHeard = true
    }
}
