package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.chessforge.chess.Position

/** A move that openings go on with, and how many named lines lie behind it. */
data class Continuation(val move: Move, val lines: Int, val opening: NamedOpening?)

/**
 * The named openings as a tree to walk through, and a list to search.
 *
 * @param words how the names are said, as people look for an opening by the name they read.
 */
class OpeningTree(private val names: OpeningNames, private val words: OpeningWords = OpeningWords.of("en")) {

    /** By the moves so far: what follows, and in how many lines. The text is enough for that; setting up every position would take seconds. */
    private val next: Map<String, Map<String, Int>>
    private val byLine: Map<String, NamedOpening>

    init {
        val counts = HashMap<String, HashMap<String, Int>>(8192)
        for (opening in names.all) {
            var prefix = ""
            for (move in opening.moves) {
                counts.getOrPut(prefix) { HashMap(4) }.merge(move.uci, 1, Int::plus)
                prefix = if (prefix.isEmpty()) move.uci else "$prefix ${move.uci}"
            }
        }
        next = counts
        byLine = names.all.associateBy { opening -> opening.moves.joinToString(" ") }
    }

    /** Lines by the position they lead to, as far as enough others follow them. Only needed once a game takes another road. */
    private val byPosition: Map<Long, String> by lazy {
        val found = HashMap<Long, String>()
        val waiting = ArrayDeque(listOf("" to Position.START))
        while (waiting.isNotEmpty()) {
            val (line, position) = waiting.removeFirst()
            found.putIfAbsent(positionKey(position), line)
            for ((move, count) in next[line].orEmpty()) {
                if (count >= USUAL) waiting += (if (line.isEmpty()) move else "$line $move") to position.play(Move.parseUci(move))
            }
        }
        found
    }

    private fun lineOf(moves: List<Move>): String? {
        val line = key(moves)
        if (line in next) return line
        val position = moves.fold(Position.START, Position::play)
        return names.at(position)?.let { key(it.moves) }?.takeIf { it in next } ?: byPosition[positionKey(position)]
    }

    /** What the books go on with after [moves] from the start, the most usual first. Finds the line again after a transposition. */
    fun next(moves: List<Move>): List<Continuation> {
        val line = lineOf(moves) ?: return emptyList()
        return next[line].orEmpty().entries.sortedByDescending { it.value }.map { (move, count) ->
            Continuation(Move.parseUci(move), count, byLine[if (line.isEmpty()) move else "$line $move"])
        }
    }

    /**
     * Openings by [text]: part of a name, a code such as `B90`, or moves such as `e4 c5 Nf3`. The shortest lines first,
     * since they are what somebody means by a name.
     */
    fun search(text: String, limit: Int = 60): List<NamedOpening> {
        val wanted = text.trim()
        if (wanted.isEmpty()) return emptyList()
        val moves = movesOf(wanted)
        if (moves != null) {
            val prefix = key(moves)
            return names.all.filter { key(it.moves).let { line -> line == prefix || line.startsWith("$prefix ") } }.sortedBy { it.moves.size }.take(limit)
        }
        val parts = plain(wanted).split(' ').filter { it.isNotEmpty() }
        if (parts.isEmpty()) return emptyList()
        return searchable.filterValues { name -> parts.all { it in name } }.keys.sortedWith(compareBy({ it.moves.size }, { it.name })).take(limit)
    }

    /** Everything an opening can be found by. */
    private val searchable: Map<NamedOpening, String> by lazy {
        names.all.associateWith { opening -> plain("${opening.eco} ${opening.name}" + words.say(opening.name).let { if (it == opening.name) "" else " $it" }) }
    }

    private fun movesOf(text: String): List<Move>? = try {
        readMoves(text.replace(Regex("""\\d+\\.+"""), " ").trim().replace(Regex("\\s+"), " ")).takeIf { it.isNotEmpty() }
    } catch (_: IllegalStateException) {
        null
    }

    private fun key(moves: List<Move>) = moves.joinToString(" ") { it.uci }

    /** Without accents and apostrophes, so that nobody has to type them. */
    private fun plain(text: String) = java.text.Normalizer.normalize(text.lowercase(), java.text.Normalizer.Form.NFD).filter { it.isLetterOrDigit() || it == ' ' }

    private companion object {
        /** Lines through a position from which on it is worth finding by other roads. */
        const val USUAL = 4
    }
}
