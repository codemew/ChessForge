package com.chessforge.knowledge

import java.util.concurrent.ConcurrentHashMap

/**
 * Says the names of openings in another language, word by word. The names of the books are what the app keeps, compares and
 * exports. Only what somebody reads goes through here.
 */
class OpeningWords private constructor(private val words: Map<String, String>) {

    /** Words that are not known, such as moves and names somebody has thought up, stay as they are. */
    fun say(name: String): String = if (words.isEmpty()) name else WORD.replace(name) { word -> words[word.value.replace('’', '\'')] ?: word.value }

    internal val known: Set<String> get() = words.keys

    companion object {
        private val WORD = Regex("[^ :,()/#-]+")
        private val read = ConcurrentHashMap<String, OpeningWords>()

        /** Read once and kept. For a language without a list the names stay those of the books, which are English. */
        fun of(language: String): OpeningWords = read.getOrPut(language) {
            val lines = OpeningWords::class.java.getResourceAsStream("/knowledge/$language/names.txt")?.bufferedReader()?.readLines().orEmpty()
            OpeningWords(lines.filter { it.isNotEmpty() && !it.startsWith("#") }.associate { it.substringBefore(' ') to it.substringAfter(' ') })
        }
    }
}
