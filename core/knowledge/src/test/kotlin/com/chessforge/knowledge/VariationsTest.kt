package com.chessforge.knowledge

import com.chessforge.chess.Position
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class VariationsTest {

    private val variations = Variations.load()
    private val books = OpeningNames.instance

    /** What is noticed after each of these moves. */
    private fun notices(moves: String): List<NamedVariation?> {
        val names = readMoves(moves).scan(Position.START, Position::play).drop(1).map(books::at)
        return names.indices.map { variations.enteredWith(names.take(it + 1)) }
    }

    @Test
    fun `every famous variation is in the books, and comes up in a game`() {
        for (name in variations.names) {
            val line = books.all.filter { it.name == name || it.name.startsWith("$name,") || it.name.startsWith("$name:") }.minByOrNull { it.moves.size }
            assertWithMessage(name).that(line).isNotNull()
            val names = line!!.moves.scan(Position.START, Position::play).drop(1).map(books::at)
            assertWithMessage(name).that(names.indices.mapNotNull { variations.enteredWith(names.take(it + 1))?.remark }).isNotEmpty()
        }
    }

    @Test
    fun `the Najdorf is announced with the move that makes it one, and only once`() {
        val found = notices("e4 c5 Nf3 d6 d4 cxd4 Nxd4 Nf6 Nc3 a6 Be2 e5 Nb3 Be7")
        assertThat(found[9]!!.name).isEqualTo("Najdorf Variation")
        assertThat(found.count { it?.name == "Najdorf Variation" }).isEqualTo(1)
    }

    @Test
    fun `of the less famous ones only the first is named`() {
        for (line in books.all.sortedByDescending { it.moves.size }.take(400)) {
            val names = line.moves.scan(Position.START, Position::play).drop(1).map(books::at)
            val plain = names.indices.mapNotNull { variations.enteredWith(names.take(it + 1)) }.filter { it.remark == null }
            assertWithMessage("${line.name}: $plain").that(plain.size).isAtMost(1)
        }
    }

    @Test
    fun `nothing is said about moves without a name`() {
        assertThat(notices("a3 h6 Ra2 Rh7").filterNotNull()).isEmpty()
        assertThat(variations.enteredWith(emptyList())).isNull()
        assertThat(variations.enteredWith(listOf(null, null))).isNull()
    }

    @Test
    fun `his remarks are short and end properly`() {
        for (name in variations.names) {
            val remark = variations.enteredWith(listOf(books.all.first { it.name == name || it.name.startsWith("$name,") || it.name.startsWith("$name:") }))!!.remark!!
            assertWithMessage(remark).that(remark.length).isAtMost(70)
            assertWithMessage(remark).that(remark.last()).isIn(listOf('.', '!'))
            assertWithMessage(remark).that(remark).doesNotContain("'")
        }
    }
}
