package com.chessforge.knowledge

/**
 * Something people keep writing about in their journals.
 *
 * It is recognised by its words, on the device and in a way that anyone can check. Nothing in it understands the text.
 */
class JournalTheme internal constructor(block: Block) {
    val id: String = block.id
    val name: String = block["name"]
    val advice: String = block["advice"]

    /** A lesson of the academy, or null. */
    val lesson: String? = block.find("helps")
    private val words = Regex(block["words"].split(',').joinToString("|", "\\b(?:", ")") { Regex.escape(it.trim()) }, RegexOption.IGNORE_CASE)

    fun isIn(text: String): Boolean = words.containsMatchIn(text.replace('’', '\''))
    override fun toString() = name

    companion object {
        fun all(language: String = "en"): List<JournalTheme> = readBlocks(readFile("journal.txt", language), setOf("theme")).map(::JournalTheme)
    }
}
