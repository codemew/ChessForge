package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side

/** A move in an opening, and what Stockfish found it to be worth for the side that plays it. */
data class BookMove(
    val move: Move,
    /** In hundredths of a pawn. Null if the move leads to a mate. */
    val centipawns: Int?,
    /** Moves until mate, negative if it is the other side that mates. */
    val mateIn: Int? = null,
    /** What Stockfish plays against it. Only known where no named opening goes on. */
    val reply: Move? = null,
)

/** What can be played in one position. */
class Answers(
    /** The moves of the books that give away less than 5% of the chance to win, and any other that gives away less than 2%. The best first. */
    val good: List<BookMove>,
    /** What the books play as well, although it costs more than that. */
    val others: List<BookMove>,
) {
    val all: List<BookMove> get() = good + others
}

/** A position in which one side has to find an answer. */
data class Question(val key: Long, val side: Side) {
    /** What it is called among everything that is learned and comes back. */
    val lesson: String get() = PREFIX + key.toULong().toString(16)

    companion object {
        const val PREFIX = "answer:"
    }
}

/** One of the moves with which the opponent may go on, and every question behind it. */
class Counter(val answer: BookMove, val isGood: Boolean, val questions: Set<Question>)

/**
 * Every position that the named openings go through, judged beforehand by Stockfish; see `tools/answers.py`. A position is
 * found however it came about.
 */
class AnswerBook internal constructor(lines: Sequence<String>) {

    /** Read only when somebody gets there: there are 8,000 of them, and a game goes through twenty. */
    private val rows: Map<Long, String> = HashMap<Long, String>(16_384).apply {
        for (line in lines) put(line.substringBefore('\t').toULong(16).toLong(), line.substringAfter('\t'))
    }

    val size: Int get() = rows.size

    operator fun contains(position: Position): Boolean = positionKey(position) in rows

    /** Null where no named opening has been, and where a game is over. */
    fun at(position: Position): Answers? = rows[positionKey(position)]?.let { row ->
        val (good, others) = row.split('\t', limit = 2) + ""
        Answers(read(good), read(others))
    }

    private fun read(moves: String): List<BookMove> = moves.split(' ').filter { it.isNotEmpty() }.map { each ->
        val (move, rest) = each.split('=', limit = 2)
        val worth = rest.substringBefore('/')
        val reply = rest.substringAfter('/', "").ifEmpty { null }?.let(Move::parseUci)
        if (worth.startsWith('#')) BookMove(Move.parseUci(move), null, worth.drop(1).toInt(), reply) else BookMove(Move.parseUci(move), worth.toInt(), reply = reply)
    }

    /** What the side to move is asked here. */
    fun questionAt(position: Position) = Question(positionKey(position), position.sideToMove)

    /** The moves from one position and where they lead, null if no opening goes there. The first [good] of them are good answers. */
    private class Crossing(val good: Int, val moves: List<Move>, val next: List<Long?>)

    private val crossings = HashMap<Long, Crossing>(16_384)
    private val behind = HashMap<Question, Set<Question>>()

    /** Playing the moves takes most of the time, so that is done once for each position. */
    private fun crossing(key: Long, position: Lazy<Position>): Crossing? = crossings[key] ?: at(position.value)?.let { answers ->
        val moves = answers.all.map { it.move }
        Crossing(answers.good.size, moves, moves.map { move -> positionKey(position.value.play(move)).takeIf { it in rows } }).also { crossings[key] = it }
    }

    /**
     * Every question for [side] that can come up from [position] on, if it gives good answers and the other side plays anything that
     * the books do. Takes a moment from the first move on, and is then remembered.
     */
    fun questions(position: Position, side: Side): Set<Question> = synchronized(crossings) {
        val start = positionKey(position)
        behind.getOrPut(Question(start, side)) {
            val found = LinkedHashSet<Question>()
            val seen = hashSetOf(start)
            val waiting = ArrayDeque(listOf(Triple(start, position.sideToMove, lazyOf(position))))
            while (waiting.isNotEmpty()) {
                val (key, turn, here) = waiting.removeFirst()
                val crossing = crossing(key, here) ?: continue
                val isAsked = turn == side
                if (isAsked) found += Question(key, side)
                for (index in 0..<if (isAsked) crossing.good else crossing.moves.size) {
                    val next = crossing.next[index] ?: continue
                    if (seen.add(next)) waiting += Triple(next, turn.opposite, lazy(LazyThreadSafetyMode.NONE) { here.value.play(crossing.moves[index]) })
                }
            }
            found
        }
    }

    /** What the side to move may play against the other one that the books know, with the most to learn first. */
    fun counters(position: Position): List<Counter> {
        val answers = at(position) ?: return emptyList()
        val good = answers.good.toSet()
        return answers.all.map { it to position.play(it.move) }.filter { (_, after) -> after in this }
            .map { (answer, after) -> Counter(answer, answer in good, questions(after, after.sideToMove)) }
            .sortedByDescending { it.questions.size }
    }

    companion object {
        /** Takes a moment on a slow phone, so call this off the main thread. */
        fun load(): AnswerBook = checkNotNull(AnswerBook::class.java.getResourceAsStream("/knowledge/answers.tsv")) { "The answers are missing" }
            .bufferedReader().useLines(::AnswerBook)
    }
}
