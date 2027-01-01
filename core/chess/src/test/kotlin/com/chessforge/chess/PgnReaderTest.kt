package com.chessforge.chess

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class PgnReaderTest {

    private fun PgnGame.san(): String {
        var position = start
        return moves.joinToString(" ") { move -> San.format(position, move).also { position = position.play(move) } }
    }

    @Test
    fun `a game comes back as it was written`() {
        val moves = "e4 e5 Nf3 Nc6 Bb5 a6 Bxc6 dxc6 O-O".split(' ').scan(Position.START to null as Move?) { (position, _), san ->
            val move = San.parse(position, san)!!
            position.play(move) to move
        }.mapNotNull { it.second }
        val text = Pgn.write(listOf("White" to "Ann \"the \\ rook\"", "Black" to "Ben"), Position.START, moves, "1-0")
        val game = PgnReader.read(text).single()
        assertThat(game.moves).isEqualTo(moves)
        assertThat(game.tags["White"]).isEqualTo("Ann \"the \\ rook\"")
        assertThat(game.result).isEqualTo("1-0")
        assertThat(game.problem).isNull()
    }

    @Test
    fun `comments, clocks, glyphs and variations are told apart`() {
        val game = PgnReader.read(
            """
            [Event "Casual"]
            [Result "0-1"]

            {A short game.} 1. e4 {[%clk 0:05:00] Best by test. [%eval 0.3]} e5 2.Nf3! (2. f4 exf4 (2... d5 3. exd5) 3. Nf3 {King's
            Gambit}) 2... Nc6 $6 ; not a mistake at all
            % this line is for another program
            3.Bc4 Nd4?! 0-1
            """.trimIndent(),
        ).single()
        assertThat(game.san()).isEqualTo("e4 e5 Nf3 Nc6 Bc4 Nd4")
        assertThat(game.introduction).isEqualTo("A short game.")
        val first = game.branches.single()
        assertThat(first.comment).isEqualTo("Best by test.")
        val second = first.next.single()
        assertThat(second.next.map { it.move.uci }).containsExactly("g1f3", "f2f4").inOrder()
        assertThat(second.next.first().marks).containsExactly(1)
        val gambit = second.next.last()
        assertThat(gambit.next.map { it.move.uci }).containsExactly("e5f4", "d7d5").inOrder()
        assertThat(gambit.next.first().next.single().comment).isEqualTo("King's Gambit")
        assertThat(second.next.first().next.single().marks).containsExactly(6)
        assertThat(second.next.first().next.single().comment).isEqualTo("not a mistake at all")
        assertThat(game.result).isEqualTo("0-1")
    }

    @Test
    fun `many games are read one after the other, whatever is wrong with one of them`() {
        val games = PgnReader.read(
            """
            [White "A"]

            1. e4 e5 2. Ke3 Nc6 1-0

            [White "B"]
            1. d4 d5

            [White "C"]
            [FEN "4k3/8/8/8/8/8/4P3/4K3 w - - 0 1"]
            [SetUp "1"]
            1. e4 Kd7 1/2-1/2

            [White "D"]
            [FEN "nonsense"]
            1. e4 *

            1.c4 c5 (1... e5 2. Zz9 (2. g3) 2. Nc3) 2.Nc3 *
            """.trimIndent(),
        )
        assertThat(games.map { it.tags["White"] }).containsExactly("A", "B", "C", "D", null).inOrder()
        assertThat(games.map { it.san() }).containsExactly("e4 e5", "d4 d5", "e4 Kd7", "", "c4 c5 Nc3").inOrder()
        assertThat(games[0].problem).isEqualTo(PgnProblem(2, "Ke3"))
        assertThat(games[0].result).isEqualTo("1-0")
        assertThat(games[1].result).isEqualTo("*")
        assertThat(games[3].problem).isEqualTo(PgnProblem(null, "nonsense"))
        assertThat(games[4].problem).isNull()
    }

    @Test
    fun `odd spellings are understood`() {
        val game = PgnReader.read("\uFEFF1.e4 c5 2. e5 d5 3.exd6 e.p. Nc6 4. dxe7 Nf6 5. exd8=Q+ Kxd8 6. Bb5 a6 7. Nf3 axb5 8. 0-0").single()
        assertThat(game.san()).isEqualTo("e4 c5 e5 d5 exd6 Nc6 dxe7 Nf6 exd8=Q+ Kxd8 Bb5 a6 Nf3 axb5 O-O")
        assertThat(game.problem).isNull()
    }

    @Test
    fun `nothing is found where there is nothing, and rubbish ends`() {
        assertThat(PgnReader.read("")).isEmpty()
        assertThat(PgnReader.read("  \n ")).isEmpty()
        for (text in listOf("Hello, how are you?", ")))", "((((", "{", "[", "[Event", "}}}} 1. e4", "1. e4 (1. d4 (1. c4", "$ $ $5")) {
            val games = PgnReader.read(text)
            assertWithMessage(text).that(games.size).isAtMost(3)
        }
        assertThat(PgnReader.read("Hello there").flatMap { it.moves }).isEmpty()
    }

    @Test
    fun `a very long game does not exhaust anything`() {
        val shuffle = (1..1_500).joinToString(" ") { "$it. ${if (it % 2 == 1) "Nf3 Nf6" else "Ng1 Ng8"}" }
        val game = PgnReader.read("$shuffle *").single()
        assertThat(game.moves).hasSize(3_000)
    }

    @Test
    fun `a game with more pieces than there can be is not read`() {
        val game = PgnReader.read("[FEN \"4k3/8/8/8/8/P7/PPPPPPPP/4K3 w - - 0 1\"]\n\n1. e4 *").single()
        assertThat(game.problem).isNotNull()
        assertThat(game.san()).isEmpty()
    }
}
