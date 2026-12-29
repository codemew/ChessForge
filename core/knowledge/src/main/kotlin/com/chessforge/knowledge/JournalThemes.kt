package com.chessforge.knowledge

/**
 * Something people keep writing about in their journals.
 *
 * It is recognised by its words, on the device and in a way that anyone can check. Nothing in it understands the text.
 *
 * @param words what it is recognised by, in every language: people do not write only in the one the app speaks.
 */
class JournalTheme internal constructor(block: Block, words: List<String>) {
    val id: String = block.id
    val name: String = block["name"]
    val advice: String = block["advice"]

    /** A lesson of the academy, or null. */
    val lesson: String? = block.find("helps")
    private val words = Regex(words.joinToString("|", BEGINNING, ")", transform = Regex::escape), RegexOption.IGNORE_CASE)

    fun isIn(text: String): Boolean = words.containsMatchIn(text.replace('’', '\''))
    override fun toString() = name

    companion object {
        /** Of a word, in any script. */
        private const val BEGINNING = "(?<![\\p{L}\\p{M}\\p{N}])(?:"

        fun all(language: String = "en"): List<JournalTheme> {
            val words = LANGUAGES.flatMap(::read).groupBy({ it.id }) { it["words"].split(", ") }
            return read(language).map { JournalTheme(it, words.getValue(it.id).flatten()) }
        }

        private fun read(language: String) = readBlocks(readFile("journal.txt", language), setOf("theme"))
    }
}
