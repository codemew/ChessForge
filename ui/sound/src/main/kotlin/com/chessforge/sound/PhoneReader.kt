package com.chessforge.sound

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.io.File
import java.io.IOException
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Reads words aloud in an ordinary voice. */
internal interface Reader {
    /** Wakes the reader up, which can take seconds. Returns false if the phone has no voice for him. */
    suspend fun prepare(): Boolean

    /**
     * @param rate how fast, compared with the usual.
     * @return null if that did not work out this time.
     */
    suspend fun read(words: String, rate: Float): Recording?
}

/**
 * The voice that the phone itself has, Google's or Samsung's for example. Only voices that work without the internet are used, so what
 * Hoot says about a game never leaves the phone.
 */
internal class PhoneReader(private val context: Context) : Reader {
    private val turn = Mutex()
    private val numbers = AtomicInteger()
    private val waiting = mutableMapOf<String, CompletableDeferred<Boolean>>()
    private var speech: TextToSpeech? = null

    override suspend fun prepare(): Boolean = turn.withLock { withTimeoutOrNull(WAKING_MILLIS) { speech() } != null }

    override suspend fun read(words: String, rate: Float): Recording? = turn.withLock {
        val speech = speech ?: return@withLock null
        withTimeoutOrNull(READING_MILLIS) {
            val name = "words ${numbers.incrementAndGet()}"
            val file = File(context.cacheDir, "hoot.wav")
            val done = CompletableDeferred<Boolean>()
            synchronized(waiting) { waiting[name] = done }
            try {
                speech.setSpeechRate(rate)
                if (speech.synthesizeToFile(words, Bundle(), file, name) != TextToSpeech.SUCCESS || !done.await()) return@withTimeoutOrNull null
                withContext(Dispatchers.IO) { wav(file.readBytes()) }
            } catch (_: IOException) {
                null
            } finally {
                synchronized(waiting) { waiting -= name }
                file.delete()
            }
        }
    }

    /** Asked anew each time as long as there is none, since the player may have installed a voice meanwhile. */
    private suspend fun speech(): TextToSpeech? {
        speech?.let { return it }
        val isThere = CompletableDeferred<Boolean>()
        val made = withContext(Dispatchers.Main) { TextToSpeech(context) { isThere.complete(it == TextToSpeech.SUCCESS) } }
        val voice = if (isThere.await()) best(runCatching { made.voices }.getOrNull().orEmpty()) else null
        if (voice == null || made.setVoice(voice) != TextToSpeech.SUCCESS) {
            made.shutdown()
            return null
        }
        made.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(name: String) = Unit
            override fun onDone(name: String) = tell(name, true)
            override fun onError(name: String, errorCode: Int) = tell(name, false)
            override fun onStop(name: String, interrupted: Boolean) = tell(name, false)

            @Deprecated("Older versions of Android only call this one.")
            override fun onError(name: String) = tell(name, false)
        })
        return made.also { speech = it }
    }

    private fun tell(name: String, isDone: Boolean) {
        synchronized(waiting) { waiting[name] }?.complete(isDone)
    }

    internal companion object {
        private const val WAKING_MILLIS = 20_000L
        private const val READING_MILLIS = 8_000L

        /** British if possible, a man's if it is known which are, and the best of those. */
        fun best(voices: Collection<Voice>): Voice? = voices
            .filter { it.locale.language == Locale.ENGLISH.language && !it.isNetworkConnectionRequired && TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features.orEmpty() }
            .maxWithOrNull(compareBy({ it.locale.country == Locale.UK.country }, { voice -> MEN.any { it in voice.name } }, { it.quality }, { it.name }))

        /** How Google's voices of men are called. */
        private val MEN = listOf("-rjs-", "-gbb-", "-gbd-", "-iom-", "-iol-", "-tpd-", "-male")

        /** Reads a WAV file of 16 bits. */
        fun wav(bytes: ByteArray): Recording? {
            fun number(at: Int, size: Int) = (0 until size).sumOf { (bytes[at + it].toInt() and 0xFF) shl (8 * it) }
            fun name(at: Int) = String(bytes, at, 4, Charsets.US_ASCII)
            if (bytes.size < 44 || name(0) != "RIFF") return null
            var (channels, rate, bits) = Triple(1, 0, 0)
            var at = 12
            while (at + 8 <= bytes.size) {
                // Some engines write the size only when they are done, or never.
                val size = number(at + 4, 4).let { if (it < 0 || it > bytes.size - at - 8) bytes.size - at - 8 else it }
                when (name(at)) {
                    "fmt " -> {
                        channels = number(at + 10, 2)
                        rate = number(at + 12, 4)
                        bits = number(at + 22, 2)
                    }
                    "data" -> {
                        if (bits != 16 || rate !in 8_000..48_000 || channels !in 1..2) return null
                        val width = channels * 2
                        return Recording(FloatArray(size / width) { number(at + 8 + it * width, 2).toShort() / 32768f }, rate)
                    }
                }
                at += 8 + size + size % 2
            }
            return null
        }
    }
}
