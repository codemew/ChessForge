package com.chessforge.train

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.game.Game
import com.chessforge.knowledge.AnswerBook
import com.chessforge.knowledge.BookMove
import com.chessforge.knowledge.Openings
import com.chessforge.testing.Window
import com.chessforge.testing.Windows
import com.chessforge.testing.WindowsTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

@RunWith(ParameterizedRobolectricTestRunner::class)
class SparringWindowsTest(window: Window) : WindowsTest(window) {

    override fun isLight(situation: String) = "new" in situation || "over" in situation
    override fun isPictured(situation: String) = !situation.endsWith("text") && !situation.endsWith("board")

    @Test
    fun `every stage of an opening with Hoot fits`() {
        var ui by mutableStateOf(situations.values.first())
        visit(situations, { ui = it }) { SparringScreen(ui, NoActions, hinge = window.hinge) }
    }

    private object NoActions : SparringActions {
        override fun play(move: Move) = Unit
        override fun show() = Unit
        override fun goOn(instead: Move?) = Unit
        override fun tryAgain() = Unit
        override fun replyWith(move: Move) = Unit
        override fun back() = Unit
        override fun again() = Unit
        override fun explore() = Unit
        override fun playOn() = Unit
        override fun changeView() = Unit
        override fun leave() = Unit
    }

    companion object {
        private val book by lazy { AnswerBook.load() }
        private val openings by lazy { Openings.load() }

        private fun game(text: String) = text.split(' ').fold(Game.new()) { game, san -> game.play(San.parse(game.position, san)!!) }

        private fun ui(text: String, stage: SparringStage, before: Int = 0): SparringUi {
            val game = game(text)
            val asked = game.upTo(game.plies.size - before)
            val last = asked.plies.last()
            fun reply(move: Move, isGood: Boolean) = Reply(move, openings.nameOf(last.before.play(move))?.after(openings.nameOf(last.before)), openings.why(asked.moves.dropLast(1) + move), isGood)
            val choices = book.at(asked.position)?.good.orEmpty().map {
                val after = asked.position.play(it.move)
                Choice(
                    it, openings.nameOf(after)?.after(openings.nameOf(asked.position)), openings.why(asked.moves + it.move),
                    book.at(after)?.good.orEmpty().take(3).map { counter -> counter.move }, if (after in book) Known(3, 1, 40) else Known(0, 0, 0), after in book, isBest = it == book.at(asked.position)!!.good.first(),
                )
            }.sortedByDescending { it.isKnown }
            return SparringUi(
                Side.WHITE, game, beginning = 5, "Italian Game", openings.find("italian"), stage, choices, reply(last.move, isGood = true),
                book.counters(last.before).filter { it.answer.move != last.move }.map { reply(it.answer.move, it.isGood) }, Known(12, 5, 140), openings.nameOf(asked.position),
            )
        }

        private val situations by lazy {
            val two = "e4 e5 Nf3 Nc6 Bc4 Nf6"
            mapOf(
                "opening with Hoot, new" to ui(two, SparringStage.Asking(isNew = true, isShown = true)),
                "opening with Hoot, recall" to ui(two, SparringStage.Asking(isNew = false, isShown = false)),
                "opening with Hoot, found" to ui("$two Ng5", SparringStage.Found(game("$two Ng5").moves.last()), before = 1),
                "opening with Hoot, wrong" to ui("$two Nxe5", SparringStage.Wrong(game("$two Nxe5").moves.last(), BookMove(game("$two Nxe5").moves.last(), -230), game("$two Nxe5 Nxe5").moves.last(), null), before = 1),
                "opening with Hoot, over" to ui("$two Ng5 d5", SparringStage.Over(BookMove(game("$two Ng5 d5 exd5").moves.last(), 40))),
            )
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}
