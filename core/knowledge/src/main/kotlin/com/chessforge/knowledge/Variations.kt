package com.chessforge.knowledge

/** A branch of an opening that a game has just entered. [remark] is null for one that is not famous enough to have one. */
data class NamedVariation(val name: String, val remark: String?)

/** Notices when a game enters a variation with a name of its own, and knows something to say about the famous ones. */
class Variations internal constructor(lines: Sequence<String>, private val words: OpeningWords) {

    /** @property title what it is called in the language of the remark, or null for the name in the books. */
    private class Famous(val name: String, val remark: String, val title: String?) {
        fun includes(opening: NamedOpening) = opening.name == name || opening.name.startsWith("$name,") || opening.name.startsWith("$name:")
    }

    /** The longest names first, as they say the most. */
    private val famous: List<Famous> = lines.filter { it.isNotBlank() && !it.startsWith("#") }
        .map { line -> line.split(" | ").let { Famous(it[0], it[1], it.getOrNull(2)) } }
        .sortedByDescending { it.name.length }.toList()

    internal val names: List<String> get() = famous.map { it.name }

    /**
     * The variation that begins with the last move, or null. Famous ones are noticed whenever they come up, and of all the
     * others only the first of a game, or he would never stop.
     *
     * @param names what the books call the position after each move of the game so far, or null where it has no name.
     */
    fun enteredWith(names: List<NamedOpening?>): NamedVariation? {
        val now = names.lastOrNull() ?: return null
        val before = names.dropLast(1)
        val known = find(now)
        if (known != null) {
            return if (before.any { it != null && find(it) == known }) null else NamedVariation(known.title ?: known.name.substringAfter(": "), known.remark)
        }
        val label = now.label ?: return null
        if (names.size <= OBVIOUS || before.withIndex().any { (index, name) -> index >= OBVIOUS && name != null && name.label != null }) return null
        return NamedVariation(words.say(label), remark = null)
    }

    private fun find(opening: NamedOpening): Famous? = famous.firstOrNull { it.includes(opening) }

    /** "Classical Variation" for "Italian Game: Classical Variation, Greco Gambit". Null where it would not make a sentence. */
    private val NamedOpening.label: String?
        get() = name.substringAfter(": ", "").substringBefore(',').takeIf { label -> ENDINGS.any(label::endsWith) }?.replace('\'', '’')

    companion object {
        /** In moves of both sides. Until then a name says nothing that cannot be seen. */
        private const val OBVIOUS = 4
        private val ENDINGS = listOf(" Variation", " Gambit", " Defence", " Attack", " System", " Countergambit", " Counterattack")

        /** Takes a moment on a slow phone, so call this off the main thread. */
        fun load(language: String = "en"): Variations = Variations(readFile("variations.txt", language), OpeningWords.of(language))
    }
}
