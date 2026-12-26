package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side

/** A well-known way to go wrong in the opening. */
class Trap internal constructor(block: Block) {
    val id: String = block.id
    val name: String = block["name"]

    /** Who sets it. */
    val by: Side = block.side("by")
    val moves: List<Move> by lazy(LazyThreadSafetyMode.PUBLICATION) { readMoves(block["line"]) }

    /** The place in [moves] of the mistake that falls for it. */
    val slip: Int = block["line"].split(' ').indexOfFirst { it.endsWith("?") }

    /** How it works. */
    val tells: String = block["tells"]
    val avoid: String = block["avoid"]

    /** What setting it costs if the other side knows it. Null if it costs nothing. */
    val risk: String? = block.find("risk")
    val pun: String = block["pun"]

    /** Positions of this kind are good for practising it; see [Problems]. */
    val themes: List<String> = block["themes"].split(' ')

    init {
        check(slip >= 0 && (slip % 2 == 0) == (by == Side.BLACK)) { "In $id the mistake is not marked, or made by the wrong side" }
    }

    /** All positions from the start to the end of the line. */
    val positions: List<Position> by lazy(LazyThreadSafetyMode.PUBLICATION) { moves.runningFold(Position.START, Position::play) }

    override fun toString() = name
}

/** Where a game stands in a trap's line: [next] is the place in its moves of the move to come. */
class TrapStage(val trap: Trap, val next: Int) {
    /** The other side is about to choose, and may fall for it. */
    val isSet: Boolean get() = next == trap.slip

    /** It has just worked. */
    val isSprung: Boolean get() = next == trap.slip + 1
}

class Traps internal constructor(lines: Sequence<String>) {
    val all: List<Trap> = readTraps(lines)

    private val stages: Map<Long, List<TrapStage>> = all.flatMap { trap ->
        // The first moves are shared by half of all games and say nothing yet.
        (trap.slip - 1..trap.moves.lastIndex).map { positionKey(trap.positions[it]) to TrapStage(trap, it) }
    }.groupBy({ it.first }, { it.second })

    fun find(id: String): Trap? = all.firstOrNull { it.id == id }

    /** The traps whose line goes through this position, from the move that sets them up on. */
    fun at(position: Position): List<TrapStage> = stages[positionKey(position)].orEmpty()

    companion object {
        fun load(language: String = "en"): Traps = Traps(readFile("traps.txt", language))

        /** Only what the traps are called and about. Their moves are played through when somebody asks. */
        internal fun read(language: String): List<Trap> = readTraps(readFile("traps.txt", language))
    }
}

private fun readTraps(lines: Sequence<String>): List<Trap> = readBlocks(lines, setOf("trap")).map(::Trap)
