package com.chessforge.chess

/** A move and what can follow it. The first of [next] is the main line, the others are variations. */
data class Branch(
    val move: Move,
    val next: List<Branch> = emptyList(),
    val comment: String = "",
    /** Numeric Annotation Glyphs, such as 1 for a good move and 4 for a blunder. */
    val marks: List<Int> = emptyList(),
)

/** What could not be read: a move, or the starting position if [moveNumber] is null. */
data class PgnProblem(val moveNumber: Int?, val text: String)

/** One game as it stands in a PGN file. */
class PgnGame(
    val tags: Map<String, String>,
    val start: Position,
    /** What can be played at the start; the first is the main line. */
    val branches: List<Branch>,
    /** Said before the first move. */
    val introduction: String,
    /** `1-0`, `0-1`, `1/2-1/2` or `*`. */
    val result: String,
    /** The first thing that could not be read, or null. Everything before it is kept. */
    val problem: PgnProblem?,
) {
    val moves: List<Move> get() = generateSequence(branches.firstOrNull()) { it.next.firstOrNull() }.map { it.move }.toList()

    fun tag(name: String): String? = tags[name]?.takeIf { it.isNotBlank() && it != "?" }
}

/**
 * Reads games in Portable Game Notation the way programs really write them: with comments, clock times, glyphs, nested
 * variations, and a mistake here and there. A game that breaks off is kept up to there, and the next one is read as usual.
 */
object PgnReader {

    /** @param limit games beyond this are left out. */
    fun read(text: String, limit: Int = 2_000): List<PgnGame> {
        val games = mutableListOf<PgnGame>()
        val reader = Reader(text.removePrefix("\uFEFF"))
        while (games.size < limit) games += reader.game() ?: break
        return games
    }

    /** A place in the tree while it is still growing. */
    private class Node(val move: Move?, val parent: Node?, val position: Position) {
        val next = mutableListOf<Node>()
        val marks = mutableListOf<Int>()
        val comment = StringBuilder()

        fun say(words: String) {
            val said = words.replace(COMMAND, "").replace(SPACE, " ").trim()
            if (said.isEmpty()) return
            if (comment.isNotEmpty()) comment.append(' ')
            comment.append(said)
        }

        /** From the leaves up, so that a long game cannot exhaust the stack. */
        fun branches(): List<Branch> {
            val order = mutableListOf(this)
            var index = 0
            while (index < order.size) order += order[index++].next
            val done = HashMap<Node, Branch>()
            for (node in order.asReversed()) {
                if (node.move != null) done[node] = Branch(node.move, node.next.map(done::getValue), node.comment.toString(), node.marks.toList())
            }
            return next.map(done::getValue)
        }
    }

    private class Reader(private val text: String) {
        private var at = 0

        /** The next game, or null at the end of the text. */
        fun game(): PgnGame? {
            val tags = linkedMapOf<String, String>()
            skipSpace()
            while (peek() == '[') {
                tag()?.let { (name, value) -> if (name !in tags) tags[name] = value }
                skipSpace()
            }
            if (at >= text.length && tags.isEmpty()) return null
            val fen = tags["FEN"]
            val start = if (fen == null) Position.START else Fen.parseOrNull(fen)?.takeUnless { Fen.hasTooMany(it.pieces.values) }
            val root = Node(null, null, start ?: Position.START)
            var problem = if (start == null) PgnProblem(null, fen.orEmpty()) else null
            var result = tags["Result"]?.takeIf { it in RESULTS } ?: "*"
            var node = root
            // Where to go on after a variation, and whether it is still being read.
            val waiting = ArrayDeque<Node>()
            var isBroken = start == null
            var brokenAt = 0
            while (true) {
                skipSpace()
                val char = peek() ?: break
                when {
                    // The next game, although this one has no result.
                    char == '[' -> break
                    char == '{' -> until('}').let { if (!isBroken) node.say(it) }
                    char == ';' -> until('\n').let { if (!isBroken) node.say(it) }
                    char == '(' -> {
                        at++
                        waiting.addLast(node)
                        // What follows takes the place of the last move.
                        node = node.parent ?: node
                    }
                    char == ')' -> {
                        at++
                        if (waiting.isNotEmpty()) {
                            if (isBroken && waiting.size <= brokenAt) isBroken = false
                            node = waiting.removeLast()
                        }
                    }
                    else -> {
                        val word = word()
                        when {
                            word in RESULTS -> {
                                if (waiting.isEmpty()) {
                                    result = word
                                    return finish(tags, root, result, problem)
                                }
                            }
                            isBroken -> Unit
                            word.startsWith("$") -> word.drop(1).toIntOrNull()?.let(node.marks::add)
                            else -> for (san in moves(word)) {
                                val move = San.parse(node.position, san)
                                if (move == null) {
                                    if (waiting.isEmpty()) problem = PgnProblem(node.position.fullmoveNumber, san)
                                    isBroken = true
                                    brokenAt = waiting.size
                                    break
                                }
                                val known = node.next.firstOrNull { it.move == move }
                                node = known ?: Node(move, node, node.position.play(move)).also(node.next::add)
                                GLYPHS[san.takeLastWhile { it == '!' || it == '?' }]?.let(node.marks::add)
                            }
                        }
                    }
                }
            }
            return finish(tags, root, result, problem)
        }

        private fun finish(tags: Map<String, String>, root: Node, result: String, problem: PgnProblem?) =
            PgnGame(tags, root.position, root.branches(), root.comment.toString(), result, problem)

        /** A word without its move number: "12.Nf3" and "12..." and "e4". */
        private fun moves(word: String): List<String> {
            val rest = word.replace(NUMBER, "")
            return if (rest.isEmpty() || rest == "e.p." || rest == "ep") emptyList() else listOf(rest)
        }

        private fun peek(): Char? = text.getOrNull(at)

        private fun skipSpace() {
            while (at < text.length) {
                // A line that starts with a percent sign is for the program that wrote it.
                if (text[at] == '%' && (at == 0 || text[at - 1] == '\n')) {
                    while (at < text.length && text[at] != '\n') at++
                } else if (text[at].isWhitespace() || text[at] == '\u200B') {
                    at++
                } else {
                    return
                }
            }
        }

        private fun until(end: Char): String {
            val stop = text.indexOf(end, ++at).let { if (it < 0) text.length else it }
            return text.substring(at, stop).also { at = (stop + 1).coerceAtMost(text.length) }
        }

        private fun word(): String {
            val from = at
            while (at < text.length && !text[at].isWhitespace() && text[at] !in "{}();[]") at++
            // A stray closing bracket would otherwise stop everything.
            if (at == from) at++
            return text.substring(from, at)
        }

        private fun tag(): Pair<String, String>? {
            val end = text.indexOf('\n', at).let { if (it < 0) text.length else it }
            val match = TAG.matchAt(text, at)
            at = match?.range?.last?.plus(1) ?: end
            val (name, value) = match?.destructured ?: return null
            return name to value.replace("\\\"", "\"").replace("\\\\", "\\").trim()
        }
    }

    private val RESULTS = setOf("1-0", "0-1", "1/2-1/2", "*")
    private val TAG = Regex("""\[\s*(\w+)\s+"((?:[^"\\\n]|\\.)*)"\s*]""")
    private val NUMBER = Regex("""^\d+(\.+|$)|^\.+""")
    private val COMMAND = Regex("""\[%[^]]*]""")
    private val SPACE = Regex("""\s+""")
    private val GLYPHS = mapOf("!" to 1, "?" to 2, "!!" to 3, "??" to 4, "!?" to 5, "?!" to 6)
}
