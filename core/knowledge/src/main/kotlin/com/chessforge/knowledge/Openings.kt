package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side

/** An opening the teacher can explain and play through. */
class OpeningGuide internal constructor(block: Block) {
    val id: String = block.id
    val name: String = block["name"]

    /** Who chooses this opening, and is therefore taught to play it. */
    val side: Side = block.side("side")

    /** 1 for a first opening, 3 for a sharp or subtle one. */
    val level: Int = block["level"].toInt()

    /** Whether it gives a pawn away on purpose. */
    val isGambit: Boolean = block.find("gambit") != null

    /** The main line, from the first move of the game. */
    val moves: List<Move> = readMoves(block["line"])
    val idea: String = block["idea"]
    val pun: String = block["pun"]

    /** What to look out for, whichever side you are on. */
    val watch: String = block["watch"]
    private val whitePlan = block["white"]
    private val blackPlan = block["black"]

    /** The beginning of its name in the books. */
    internal val bookName: String = (block.find("match") ?: name).replace("Defense", "Defence")

    fun plan(side: Side): String = if (side == Side.WHITE) whitePlan else blackPlan

    /** The position after the first [count] moves. */
    fun positionAt(count: Int): Position = moves.take(count).fold(Position.START, Position::play)

    override fun toString() = name
}

class Openings internal constructor(lines: Sequence<String>, private val names: OpeningNames) {

    private val blocks = lines.partition { it.startsWith("why ") }

    val guides: List<OpeningGuide> = readBlocks(blocks.second.asSequence(), setOf("opening")).map(::OpeningGuide)

    /** Why the last move of a line is played, by the line's moves. */
    private val reasons: Map<List<Move>, String> = blocks.first.associate { line ->
        val (moves, reason) = line.removePrefix("why ").split(": ", limit = 2)
        readMoves(moves) to reason
    }

    init {
        check(reasons.size == blocks.first.size) { "Some move is explained twice" }
    }

    internal val explained: Set<List<Move>> get() = reasons.keys

    /** Why the last of [moves] is played, if the teacher has something to say about it. */
    fun why(moves: List<Move>): String? = reasons[moves]

    fun find(id: String): OpeningGuide? = guides.firstOrNull { it.id == id }

    /** What the books call this position. */
    fun nameOf(position: Position): NamedOpening? = names.at(position)

    /** The guide for an opening by its name in the books: the most specific one there is. */
    fun guideFor(opening: NamedOpening): OpeningGuide? =
        guides.filter { opening.name == it.bookName || opening.name.startsWith("${it.bookName}:") || opening.name.startsWith("${it.bookName},") }
            .maxByOrNull { it.bookName.length }

    /** The moves of [guide] up to where it gets its name, and with it a game of its own. */
    fun beginning(guide: OpeningGuide): List<Move> {
        val count = (1..guide.moves.size).firstOrNull { count -> names.at(guide.positionAt(count))?.let(::guideFor) == guide }
        return guide.moves.take(count ?: guide.moves.size)
    }

    companion object {
        /** Takes a moment on a slow phone, so call this off the main thread. */
        fun load(language: String = "en"): Openings = Openings(readFile("openings.txt", language), OpeningNames.instance)
    }
}
