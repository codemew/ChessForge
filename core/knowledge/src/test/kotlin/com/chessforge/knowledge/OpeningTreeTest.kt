package com.chessforge.knowledge

import com.chessforge.chess.Position
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OpeningTreeTest {

    private val tree = OpeningTree(OpeningNames.instance)

    @Test
    fun `the usual moves come first, with their names`() {
        assertThat(tree.next(emptyList()).take(2).map { it.move.uci }).containsExactly("e2e4", "d2d4").inOrder()
        val sicilian = tree.next(readMoves("e4")).first { it.move.uci == "c7c5" }
        assertThat(sicilian.opening!!.name).isEqualTo("Sicilian Defence")
        assertThat(sicilian.lines).isGreaterThan(300)
        assertThat(tree.next(readMoves("e4 e5 Ke2 Ke7 Ke1 Ke8"))).isEmpty()
    }

    @Test
    fun `a transposition finds its way back`() {
        val usual = tree.next(readMoves("d4 Nf6 c4 e6"))
        assertThat(tree.next(readMoves("c4 e6 d4 Nf6")).map { it.move }).containsAnyIn(usual.map { it.move })
    }

    @Test
    fun `openings are found by name, code and moves`() {
        assertThat(tree.search("najdorf").first().name).isEqualTo("Sicilian Defence: Najdorf Variation")
        assertThat(tree.search("grunfeld").first().name).contains("Grünfeld")
        assertThat(tree.search("kings gambit").first().name).startsWith("King")
        assertThat(tree.search("B90").map { it.eco }.toSet()).containsExactly("B90")
        assertThat(tree.search("1. e4 c5 2. Nf3").all { it.name.startsWith("Sicilian") }).isTrue()
        assertThat(tree.search("e4 c5").first().name).isEqualTo("Sicilian Defence")
        assertThat(tree.search("")).isEmpty()
        assertThat(tree.search("no such thing")).isEmpty()
    }

    @Test
    fun `a name says only what is new`() {
        fun name(moves: String) = OpeningNames.instance.at(readMoves(moves).fold(Position.START, Position::play))!!
        val italian = name("e4 e5 Nf3 Nc6 Bc4")
        val knights = name("e4 e5 Nf3 Nc6 Bc4 Nf6")
        assertThat(italian.after(null)).isEqualTo("Italian Game")
        assertThat(italian.after(italian)).isNull()
        assertThat(knights.after(italian)).isEqualTo("Two Knights Defence")
        assertThat(name("e4 e5 Nf3 Nc6 Bc4 Nf6 d3").after(knights)).isEqualTo("Modern Bishop's Opening")
        assertThat(name("e4 e5 Nf3 Nc6 Bc4 Bc5").after(knights)).isEqualTo("Giuoco Piano")
        assertThat(name("e4 c5").after(italian)).isEqualTo("Sicilian Defence")
    }
}
