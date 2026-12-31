package com.chessforge.sound

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.withContext

/** Turns words into Professor Hoot's voice, sentence by sentence, so that he can begin before all of it is ready. */
internal class Mouth(private val reader: Reader, private val loudspeaker: Loudspeaker) {

    /** Returns false if the phone has no voice for him. */
    suspend fun prepare(): Boolean = reader.prepare()

    /**
     * Returns when he has finished.
     *
     * @param pace how fast he talks, compared with his usual way.
     * @param onBegin called just before he is heard. If it returns false, he keeps it to himself.
     * @return whether anything was heard.
     */
    suspend fun say(words: String, throat: Throat, pace: Float, onBegin: suspend () -> Boolean): Boolean {
        var hasBegun = false
        flow {
            for (sentence in SENTENCES.split(words)) emit(reader.read(sentence, throat.readingRate * pace)?.let { withContext(Dispatchers.Default) { throat.say(it) } } ?: break)
        }.buffer(1).takeWhile { hasBegun || onBegin() }.collect { recording ->
            if (hasBegun) delay((BREATH_MILLIS / pace).toLong())
            hasBegun = true
            loudspeaker.play(recording)
        }
        return hasBegun
    }

    private companion object {
        val SENTENCES = Regex("""(?<=[.!?…])\s+""")
        const val BREATH_MILLIS = 160
    }
}
