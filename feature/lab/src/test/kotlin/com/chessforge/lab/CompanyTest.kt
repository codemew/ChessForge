package com.chessforge.lab

import com.chessforge.analysis.Deed
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.MoveReview
import com.chessforge.chess.ENGINE_MARK
import com.chessforge.chess.Move
import com.chessforge.chess.MoveTree
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.coach.R as CoachR
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.knowledge.NamedVariation
import com.chessforge.study.own
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class CompanyTest {

    private fun moves(text: String): List<Move> {
        var position = Position.START
        return text.split(' ').filter { it.isNotEmpty() }.map { san -> San.parse(position, san)!!.also { position = position.play(it) } }
    }

    private fun MoveTree.with(line: List<Move>, mark: Int? = null) = line.indices.fold(this) { tree, index -> tree.add(line.take(index), line[index], mark.takeIf { index == line.lastIndex }) }

    /** The board after [path], with [others] tried before. */
    private fun ui(path: String, game: String = "", others: List<String> = emptyList()): LabUi {
        val tree = (others + path).fold(MoveTree.of(Position.START, moves(game))) { tree, line -> tree.with(moves(line)) }
        return LabUi(tree, moves(path), moves(game))
    }

    /** What Stockfish thinks of the last move, costing [cost] hundredths of a pawn. */
    private fun LabUi.judged(cost: Int): LabUi {
        val before = tree.position(path.dropLast(1))
        val best = if (cost == 0) path.last() else before.legalMoves.first { it != path.last() }
        val review = MoveReview.of(
            path.size, path.last(), Evaluated.of(before, listOf(EngineLine(Score.Centipawns(0), 12, listOf(best)))),
            Evaluated.of(position, listOf(EngineLine(Score.Centipawns(cost), 12, listOf(position.legalMoves.first())))), null,
        )
        return copy(engine = engine.copy(isOn = true, last = review))
    }

    @Test
    fun `he has something to say wherever one goes`() {
        assertThat(reactionTo(ui("")).words).isEqualTo(CoachR.array.hoot_lab_start)
        assertThat(reactionTo(ui("e4", game = "e4 e5")).words).isEqualTo(CoachR.array.hoot_lab_in_game)
        assertThat(reactionTo(ui("e4 c5", game = "e4 e5")).words).isEqualTo(CoachR.array.hoot_lab_first)
        assertThat(reactionTo(ui("e4 c5 Nf3", game = "e4 e5"))).isEqualTo(Deed.DEVELOPMENT.own)
        assertThat(reactionTo(ui("e4 c5", game = "e4 e5", others = listOf("e4 e6"))).words).isEqualTo(CoachR.array.hoot_lab_more_ideas)
        assertThat(reactionTo(ui("f3 e5 g4 Qh4#")).words).isEqualTo(CoachR.array.hoot_lab_over)
        assertThat(reactionTo(ui("e4 e5 Nf3 Nc6 Bc4 Bc5 c3 Nf6 d3 d6")).words).isEqualTo(CoachR.array.hoot_lab_deep)
    }

    @Test
    fun `what Stockfish thinks is only told once it has been asked`() {
        val offer = ui("e4 e5 Nf3 d6 Bc4 Bg4 Bxf7+")
        assertThat(reactionTo(offer)).isEqualTo(Deed.CHECK.own)
        assertThat(reactionTo(offer.copy(engine = EngineUi(isOn = true, isWorking = true))).words).isEqualTo(CoachR.array.hoot_lab_asking)
        assertThat(reactionTo(offer.judged(0)).words).isEqualTo(CoachR.array.hoot_lab_holds)
        assertThat(reactionTo(offer.judged(60)).words).isEqualTo(CoachR.array.hoot_lab_close)
        assertThat(reactionTo(offer.judged(500)).words).isEqualTo(CoachR.array.hoot_lab_fails)
    }

    @Test
    fun `he never points out what a move does as long as nobody has asked`() {
        val telling = Deed.entries.filter { it.isTelling }.map { it.own.words }
        val game = moves("e4 e5 Nf3 d6 d4 Bg4 dxe5 Bxf3 Qxf3 dxe5 Bc4 Nf6 Qb3 Qe7 Nc3 c6 Bg5 b5 Nxb5 cxb5 Bxb5+ Nbd7")
        for (count in 1..game.size) {
            val ui = LabUi(MoveTree(Position.START).with(game.take(count)), game.take(count))
            assertWithMessage("after $count").that(reactionTo(ui).words).isNotIn(telling)
        }
    }

    @Test
    fun `Stockfish's own idea and a named variation are met as what they are`() {
        val line = moves("e4 e5 Nf3")
        val engines = LabUi(MoveTree(Position.START).with(line.take(2)).add(line.take(2), line[2], ENGINE_MARK), line)
        assertThat(reactionTo(engines).words).isEqualTo(CoachR.array.hoot_lab_engine_move)
        val named = ui("e4 c5").copy(opening = OpeningUi(null, false, null, null, emptyList(), emptyList(), emptyMap(), emptyList(), NamedVariation("Smith-Morra Gambit", "One pawn for a lot of fresh air.")))
        assertThat(reactionTo(named).exactly).isEqualTo("One pawn for a lot of fresh air.")
    }
}
