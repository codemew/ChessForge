package com.chessforge.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Where he is heard. */
internal fun interface Loudspeaker {
    /** Returns when all of it has been heard. If nobody wants to hear the rest, it fades away. */
    suspend fun play(recording: Recording)
}

internal object PhoneLoudspeaker : Loudspeaker {
    override suspend fun play(recording: Recording) = withContext(Dispatchers.IO) {
        val samples = ShortArray(recording.samples.size) { (recording.samples[it].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort() }
        val piece = recording.rate / 20
        val least = AudioTrack.getMinBufferSize(recording.rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(recording.rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setBufferSizeInBytes(maxOf(least, piece * 4))
            .build()
        try {
            track.play()
            for (from in samples.indices step piece) {
                ensureActive()
                if (track.write(samples, from, minOf(piece, samples.size - from)) < 0) return@withContext
            }
            // What has been written has not been heard yet.
            while (track.playbackHeadPosition in 1 until samples.size - 1 && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                val before = track.playbackHeadPosition
                delay(STEP_MILLIS)
                if (track.playbackHeadPosition == before) break
            }
        } finally {
            withContext(NonCancellable) {
                // Broken off at once it would crack.
                for (volume in FADING) {
                    track.setVolume(volume)
                    delay(12)
                }
            }
            track.release()
        }
    }

    private const val STEP_MILLIS = 40L
}

internal val FADING = floatArrayOf(0.6f, 0.3f, 0.1f)
