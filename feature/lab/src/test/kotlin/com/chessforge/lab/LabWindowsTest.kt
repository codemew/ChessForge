package com.chessforge.lab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chessforge.analysis.Advice
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.MoveReview
import com.chessforge.chess.ENGINE_MARK
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.MoveTree
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.game.GameMode
import com.chessforge.knowledge.OpeningNames
import com.chessforge.knowledge.OpeningTree
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Trap
import com.chessforge.knowledge.Traps
import com.chessforge.player.Tally
import com.chessforge.testing.Window
import com.chessforge.testing.Windows
import com.chessforge.testing.WindowsTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** The laboratory with each of its panels, and the board on which positions are set up, in every window. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class LabWindowsTest(window: Window) : WindowsTest(window) {

    override fun isLight(situation: String) = "opening" in situation || "set up" in situation
    override fun isPictured(situation: String) = !situation.endsWith("text") && !situation.endsWith("board")

    @Test
    fun `every panel fits`() {
        val pages = pages(window.language)
        var ui by mutableStateOf(pages.values.first())
        visit(pages, { ui = it }) { LabScreen(ui, NoActions, hinge = window.hinge) }
    }

    @Test
    fun `setting up a position fits`() {
        var start by mutableStateOf(Position.START)
        val check = Fen.parse("4k2r/8/8/8/4r3/8/8/R3K2R w KQk - 0 1")
        visit(mapOf("laboratory, set up" to Position.START, "laboratory, set up in check" to check), { start = it }) { EditorScreen(start, "", PhotoUi.None, NoPhotos, { _, _ -> }, {}, {}, {}, {}, {}, hinge = window.hinge) }
    }

    private object NoActions : LabActions {
        override fun write() = Unit
        override fun play(move: Move) = Unit
        override fun follow(line: EngineLine) = Unit
        override fun showBetter(review: MoveReview) = Unit
        override fun goTo(path: List<Move>) = Unit
        override fun back() = Unit
        override fun forward() = Unit
        override fun returnToGame() = Unit
        override fun show(panel: LabPanel) = Unit
        override fun flip() = Unit
        override fun remove() = Unit
        override fun promote() = Unit
        override fun comment(words: String) = Unit
        override fun save(name: String) = Unit
        override fun ask(isWanted: Boolean) = Unit
        override fun keep(side: Side) = Unit
        override fun learn(trap: Trap) = Unit
        override fun spar() = Unit
        override fun setUp() = Unit
        override fun playOn() = Unit
        override fun share() = Unit
        override fun changeView() = Unit
        override fun leave() = Unit
    }

    companion object {
        private const val COMMENT = "Calmer. Both sides finish their development."
        private const val WHITE = "Greco"
        private const val BLACK = "Somebody"

        private fun moves(text: String, start: Position = Position.START): List<Move> {
            var position = start
            return text.split(' ').map { san -> San.parse(position, san)!!.also { position = position.play(it) } }
        }

        private val game = moves("e4 e5 Nf3 Nc6 Bc4 Bc5 c3 Nf6 d4 exd4 cxd4 Bb4+ Nc3 Nxe4 O-O Bxc3 d5 Bf6 Re1 Ne7")
        private val own = game.take(8) + moves("d3 d6", game.take(8).fold(Position.START, Position::play))
        private val tree = MoveTree.of(Position.START, game)
            .let { tree -> own.indices.fold(tree) { grown, index -> grown.add(own.take(index), own[index]) } }
            .add(game.take(13), Move.parseUci("b4c3"), ENGINE_MARK).comment(own, COMMENT)

        private fun ui(path: List<Move>, panel: LabPanel) = LabUi(tree, path, game, mode = GameMode.Imported(WHITE, BLACK, null), panel = panel)

        private fun engine(): LabUi {
            val ui = ui(game.take(8), LabPanel.ENGINE)
            val line = moves("d3 d6 O-O O-O Re1 a6", ui.position)
            val lines = listOf(EngineLine(Score.Centipawns(35), 18, line), EngineLine(Score.Centipawns(20), 18, moves("d4 exd4", ui.position)), EngineLine(Score.Centipawns(-4), 18, moves("O-O", ui.position)))
            val before = Evaluated.of(ui.position, lines)
            return ui.copy(engine = EngineUi(isOn = true, isWorking = true, lines = lines, best = Advice(before, null, null), ideas = listOf(review(before, "d3 d6", 35), review(before, "d4 exd4", 20), review(before, "b4 Bxb4 cxb4 Nxb4", -160))))
        }

        private fun review(before: Evaluated, line: String, score: Int): MoveReview {
            val moves = moves(line, before.position)
            return MoveReview.of(9, moves.first(), before, Evaluated.of(before.position.play(moves.first()), listOf(EngineLine(Score.Centipawns(-score), 18, moves.drop(1)))), null)
        }

        /** Right after an idea was played. */
        private fun compared(): LabUi {
            val asked = engine()
            val idea = asked.engine.ideas.last()
            val path = game.take(8) + idea.move
            val ui = asked.copy(tree = tree.add(game.take(8), idea.move), path = path)
            val answer = idea.after
            return ui.copy(engine = EngineUi(isOn = true, lines = answer.lines, best = Advice(answer, null, null), last = idea))
        }

        private fun opening(language: String): LabUi {
            val ui = ui(game.take(5), LabPanel.OPENING)
            val openings = Openings.load(language)
            val name = openings.nameOf(ui.position)!!
            val known = OpeningTree(OpeningNames.instance).next(ui.path)
            return ui.copy(
                opening = OpeningUi(name, true, openings.guideFor(name), openings.why(ui.path), listOf(Traps.load(language).find("shilling")!!), known, mapOf(known.first().move to Tally(3, 1, 2)), emptyList()),
            )
        }

        private fun pages(language: String) = mapOf(
            "laboratory, moves" to ui(own, LabPanel.MOVES),
            "laboratory, empty" to LabUi(MoveTree(Position.START)),
            "laboratory, engine" to engine(),
            "laboratory, side by side" to compared(),
            "laboratory, not asked" to ui(game, LabPanel.ENGINE),
            "laboratory, opening" to opening(language),
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}
