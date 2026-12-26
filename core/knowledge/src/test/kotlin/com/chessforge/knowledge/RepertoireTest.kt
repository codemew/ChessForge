package com.chessforge.knowledge

import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.util.concurrent.ConcurrentLinkedQueue
import org.junit.Test

class RepertoireTest {

    private val repertoire = Repertoire.load()

    @Test
    fun `every style has something to play with either side`() {
        val styles = repertoire.lines.flatMap { it.styles }.toSet()
        for (style in styles) {
            assertWithMessage(style).that(repertoire.movesAt(Position.START, style)).isNotEmpty()
            for (first in listOf("e4", "d4")) {
                assertWithMessage("$style against $first").that(repertoire.movesAt(readMoves(first).fold(Position.START, Position::play), style)).isNotEmpty()
            }
        }
    }

    @Test
    fun `a line is found from any order of moves`() {
        val position = readMoves("Nf3 Nf6 c4 e6 d4").fold(Position.START, Position::play)
        assertThat(repertoire.movesAt(position, "positional").map { San.format(position, it) }).contains("b6")
    }

    /** Gambits and traps may cost something, but no line is simply bad. */
    @Test
    fun `Stockfish accepts every move the computer plays by heart`() {
        val moves = repertoire.lines.flatMap { line ->
            line.moves.scan(Position.START, Position::play).zip(line.moves).filter { (position, _) -> position.sideToMove == line.side }
                .map { (position, move) -> Triple(position.repetitionKey, position, move) to line.styles }
        }.distinctBy { (it, _) -> it.first to it.third }
        val waiting = ConcurrentLinkedQueue(moves)
        val wrong = ConcurrentLinkedQueue<String>()
        // Hundreds of positions: every core takes some of them, and only what looks wrong is looked at twice.
        Judge.crowd { quick, judge ->
            while (true) {
                val (place, styles) = waiting.poll() ?: break
                val (_, position, move) = place
                val limit = if ("trapper" in styles) 0.15 else 0.10
                fun cost(by: Judge) = by.moves(position, 1).values.first() - by.chanceAfter(position, move)
                if (cost(quick) > limit - 0.03 && cost(judge) > limit) wrong += "${San.format(position, move)} for $styles in ${position.fen}"
            }
        }
        assertThat(waiting).isEmpty()
        assertWithMessage(wrong.joinToString("\n")).that(wrong.size).isEqualTo(0)
    }

    @Test
    fun `both sides are covered`() {
        assertThat(repertoire.lines.map { it.side }.toSet()).containsExactlyElementsIn(Side.entries)
    }
}
