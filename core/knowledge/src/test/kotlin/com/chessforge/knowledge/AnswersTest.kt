package com.chessforge.knowledge

import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.exp
import kotlin.random.Random
import org.junit.ClassRule
import org.junit.Test

class AnswersTest {

    private fun position(moves: String) = readMoves(moves).fold(Position.START, Position::play)
    private fun chance(centipawns: Int) = 1 / (1 + exp(-0.00368208 * centipawns.coerceIn(-1000, 1000)))
    private fun chance(move: BookMove) = move.mateIn?.let { if (it > 0) 1.0 else 0.0 } ?: chance(move.centipawns!!)

    @Test
    fun `every position in the openings has its answers`() {
        var count = 0
        for (opening in OpeningNames.instance.all) {
            opening.moves.scan(Position.START, Position::play).forEachIndexed { ply, here ->
                val answers = book.at(here)
                if (here.terminalState != null) return@forEachIndexed assertThat(answers).isNull()
                assertWithMessage("$opening after $ply").that(answers?.good).isNotEmpty()
                val next = opening.moves.getOrNull(ply)
                if (next != null) assertWithMessage("$opening after $ply").that(answers!!.all.map { it.move }).contains(next)
                count++
            }
        }
        assertThat(count).isGreaterThan(30_000)
        assertThat(book.size).isGreaterThan(7_900)
    }

    @Test
    fun `what is called good costs less than a twentieth of the chance to win, and the rest more`() {
        for (here in all) {
            val answers = book.at(here)!!
            val best = chance(answers.good.first())
            for (move in answers.all) assertWithMessage(here.fen).that(here.isLegal(move.move)).isTrue()
            assertWithMessage(here.fen).that(answers.all.map { it.move }).containsNoDuplicates()
            assertWithMessage(here.fen).that(answers.good.map(::chance)).isInOrder(reverseOrder<Double>())
            for (move in answers.good) assertWithMessage("${here.fen} ${move.move}").that(best - chance(move)).isLessThan(if (here.play(move.move) in book) 0.05 else 0.02)
            for (move in answers.others) assertWithMessage("${here.fen} ${move.move}").that(best - chance(move)).isAtLeast(0.05)
            // The reply takes the place of a position that the book does not have.
            for (move in answers.all) {
                val after = here.play(move.move)
                if (move.reply != null) assertWithMessage("${here.fen} ${move.move}").that(after.isLegal(move.reply) && after !in book).isTrue()
            }
        }
    }

    @Test
    fun `Stockfish stands by its answers`() {
        val problems = mutableListOf<String>()
        for (here in all.shuffled(Random(7)).take(40)) {
            val answers = book.at(here)!!
            val now = judge.score(here)
            val kept = -judge.score(here.play(answers.good.first().move))
            if (chance(now) - chance(kept) > 0.07) problems += "${here.fen}: ${San.format(here, answers.good.first().move)} is worth $kept of $now"
        }
        assertThat(problems).isEmpty()
    }

    @Test
    fun `the counters are what the books play, the most important first`() {
        val italian = position("e4 e5 Nf3 Nc6 Bc4")
        val counters = book.counters(italian)
        assertThat(counters.take(2).map { San.format(italian, it.answer.move) }).containsExactly("Nf6", "Bc5")
        assertThat(counters.first().isGood).isTrue()
        // The Blackburne Shilling Gambit is played, and is not good.
        assertThat(counters.single { San.format(italian, it.answer.move) == "Nd4" }.isGood).isFalse()
        for (counter in counters) assertThat(counter.questions.first().side).isEqualTo(Side.WHITE)
        assertThat(book.counters(position("e4 e5 Ke2 Ke7"))).isEmpty()
    }

    @Test
    fun `the same questions wait behind a position however it came about`() {
        val direct = position("d4 d5 c4 e6 Nc3 Nf6")
        val detour = position("c4 e6 Nc3 Nf6 d4 d5")
        assertThat(book.questions(detour, Side.WHITE)).isEqualTo(book.questions(direct, Side.WHITE))
        val italian = book.questions(position("e4 e5 Nf3 Nc6 Bc4"), Side.WHITE)
        val everything = book.questions(Position.START, Side.WHITE)
        assertThat(italian.size).isGreaterThan(50)
        assertThat(everything.size).isGreaterThan(1_000)
        assertThat(everything).containsAtLeastElementsIn(italian)
        assertThat(everything.map { it.lesson }.toSet()).hasSize(everything.size)
    }

    @Test
    fun `every opening with a guide begins where it gets its name, with something to learn on both sides`() {
        val openings = Openings.load()
        for (guide in openings.guides) {
            val moves = openings.beginning(guide)
            val start = moves.fold(Position.START, Position::play)
            assertWithMessage("$guide").that(openings.nameOf(start)?.let(openings::guideFor)).isEqualTo(guide)
            for (side in Side.entries) assertWithMessage("$guide as $side").that(book.questions(start, side).size).isAtLeast(4)
        }
        assertThat(openings.beginning(openings.find("italian")!!)).isEqualTo(readMoves("e4 e5 Nf3 Nc6 Bc4"))
    }

    companion object {
        @ClassRule @JvmField
        val judge = Judge(nodes = 300_000)
        private val book = AnswerBook.load()
        private val all: List<Position> by lazy {
            OpeningNames.instance.all.flatMap { it.moves.scan(Position.START, Position::play) }.distinctBy { it.repetitionKey }.filter { it.terminalState == null }
        }
    }
}
