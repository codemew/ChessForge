package com.chessforge.knowledge

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.TerminalState
import kotlin.math.abs

/** What came of a move played in a [Problem]. */
sealed interface Answer {
    data object Wrong : Answer

    /** Right so far. The other side answers with [reply], and there is more to find. */
    data class Right(val reply: Move) : Answer
    data object Solved : Answer
}

/** A position in which there is one thing to find. */
class Problem(
    val id: String,
    private val start: Position,
    /** The other side's move that made the position; null if there is nothing to show before it. */
    val lead: Move?,
    /** The player's move, the reply, the player's next move and so on. */
    val line: List<Move>,
    /** Other first moves that are just as right, after which nothing more is asked. */
    val also: Set<Move> = emptySet(),
    val themes: Set<String> = emptySet(),
    /** How hard it is: the rating at which half the players solve it. Null for positions made for a lesson. */
    val rating: Int? = null,
) {
    /** Before the [lead]. */
    val origin: Position get() = start
    val position: Position = lead?.let(start::play) ?: start
    val side: Side get() = position.sideToMove

    /** How many moves the player has to find. */
    val length: Int get() = (line.size + 1) / 2

    /** Where the pieces stand after the first [count] moves of the solution. */
    fun after(count: Int): Position = line.take(count).fold(position, Position::play)

    /** @param count moves of the solution on the board so far. */
    fun answer(count: Int, move: Move): Answer {
        val now = after(count)
        val isMate = now.isLegal(move) && now.play(move).terminalState is TerminalState.Checkmate
        return when {
            isMate || count == 0 && move in also -> Answer.Solved
            move != line[count] -> Answer.Wrong
            count + 1 >= line.size -> Answer.Solved
            else -> Answer.Right(line[count + 1])
        }
    }

    override fun toString() = "$id ${position.fen}"
}

/** Positions from real games with one solution each, from the collection of Lichess. */
class Problems internal constructor(lines: List<String>) {

    /** What is known about a problem without setting it up. */
    class Entry internal constructor(private val line: String) {
        private val fields get() = line.split('\t')
        val id: String = line.substringBefore('\t')
        val rating: Int = fields[1].toInt()
        val themes: Set<String> = fields[4].split(' ').filterTo(mutableSetOf()) { it.isNotEmpty() }

        /** How many moves the player has to find. */
        val length: Int get() = fields[3].count { it == ' ' }.let { (it + 1) / 2 }

        /** Pieces on the board, before the other side's last move. */
        val pieces: Int get() = fields[2].substringBefore(' ').count { it.isLetter() }

        fun open(): Problem {
            val (_, _, fen, moves) = fields
            val played = moves.split(' ').map(Move::parseUci)
            return Problem(id, Fen.parse(fen), played.first(), played.drop(1), themes = themes, rating = rating)
        }
    }

    val entries: List<Entry> = lines.filter { it.isNotEmpty() }.map(::Entry)
    private val byId = entries.associateBy { it.id }

    fun find(id: String): Problem? = byId[id]?.open()
    fun ratingOf(id: String): Int? = byId[id]?.rating
    fun themesOf(id: String): Set<String> = byId[id]?.themes.orEmpty()
    fun lengthOf(id: String): Int = byId[id]?.length ?: 0

    /**
     * Positions about any of [themes], or about anything if none is named, those not seen yet first and then those seen longest ago, near [rating].
     *
     * @param seenAt when each problem was last tried.
     * @param isMeant leaves out what does not suit for another reason.
     */
    fun choose(themes: Set<String>, rating: IntRange, target: Int, seenAt: Map<String, Long>, count: Int, isMeant: (Entry) -> Boolean = { true }): List<Problem> {
        val fitting = entries.filter { entry -> (themes.isEmpty() || entry.themes.any { it in themes }) && entry.rating in rating && isMeant(entry) }
        // Problems of nearly the same rating are equally good, so the order within a step of fifty is the file's.
        val order = compareBy<Entry> { seenAt[it.id] ?: 0L }.thenBy { abs(it.rating - target) / 50 }
        // Two themes should both come up, and not only the one with more problems.
        val shares = if (themes.isEmpty()) mutableListOf(fitting.sortedWith(order).iterator()) else themes.map { theme -> fitting.filter { theme in it.themes }.sortedWith(order).iterator() }.toMutableList()
        val chosen = linkedSetOf<Entry>()
        while (chosen.size < count && shares.isNotEmpty()) {
            val share = shares.removeAt(0)
            while (share.hasNext()) if (chosen.add(share.next())) break
            if (share.hasNext()) shares += share
        }
        return chosen.map { it.open() }
    }

    companion object {
        /** Takes a moment on a slow phone, so call this off the main thread. */
        fun load(): Problems = Problems(checkNotNull(Problems::class.java.getResourceAsStream("/knowledge/puzzles.tsv")).bufferedReader().readLines())
    }
}
