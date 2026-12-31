package com.chessforge.sound

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

/** Turns words into Professor Hoot's voice, sentence by sentence, so that he can begin before all of it is ready. */
internal class Mouth(private val reader: Reader, private val loudspeaker: Loudspeaker) {

    /**
     * Returns when he has finished.
     *
     * @param pace how fast he talks, compared with his usual way.
     * @param onBegin called just before he is heard.
     * @return false if there is nobody who could read the words, so that nothing was heard.
     */
    suspend fun say(words: String, throat: Throat, pace: Float, onBegin: suspend () -> Unit): Boolean {
        var hasBegun = false
        flow {
            for (sentence in SENTENCES.split(words)) emit(reader.read(sentence, throat.readingRate * pace)?.let { withContext(Dispatchers.Default) { throat.say(it) } } ?: break)
        }.buffer(1).collect { recording ->
            if (hasBegun) delay((BREATH_MILLIS / pace).toLong()) else onBegin()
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
