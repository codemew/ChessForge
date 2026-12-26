package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side

/** Openings the computer knows by heart, sorted by who likes to play them. */
class Repertoire internal constructor(rows: Sequence<String>) {

    /** @property styles in lower case, as the computer's playing styles are called. */
    class Line(val side: Side, val styles: Set<String>, val moves: List<Move>)

    val lines: List<Line> = rows.filter { it.isNotBlank() && !it.startsWith("#") }.map { row ->
        val (who, moves) = row.split(": ", limit = 2)
        val words = who.split(' ')
        Line(Side.valueOf(words.first().uppercase()), words.drop(1).toSet(), readMoves(moves))
    }.toList()

    private class Entry(val side: Side, val styles: Set<String>, val move: Move)

    private val entries: Map<Long, List<Entry>> = lines.flatMap { line ->
        line.moves.scan(Position.START, Position::play).zip(line.moves)
            .filter { (position, _) -> position.sideToMove == line.side }
            .map { (position, move) -> positionKey(position) to Entry(line.side, line.styles, move) }
    }.groupBy({ it.first }, { it.second })

    /** What [style] plays here. A move that leads to several of its lines is listed for each of them. */
    fun movesAt(position: Position, style: String): List<Move> =
        entries[positionKey(position)].orEmpty().filter { it.side == position.sideToMove && style in it.styles }.map { it.move }

    companion object {
        /** Takes a moment on a slow phone, so call this off the main thread. */
        fun load(): Repertoire = checkNotNull(Repertoire::class.java.getResourceAsStream("/knowledge/repertoire.txt")) { "The repertoire is missing" }
            .bufferedReader().useLines(::Repertoire)
    }
}
