package com.chessforge.train

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chessforge.chess.Move
import com.chessforge.game.Game
import com.chessforge.knowledge.Endgame
import com.chessforge.player.Outcome
import com.chessforge.testing.Window
import com.chessforge.testing.Windows
import com.chessforge.testing.WindowsTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

@RunWith(ParameterizedRobolectricTestRunner::class)
class EndgameWindowsTest(window: Window) : WindowsTest(window) {

    override fun isLight(situation: String) = "slipped" in situation
    override fun isPictured(situation: String) = !situation.endsWith("text") && !situation.endsWith("board")

    @Test
    fun `every stage of an endgame fits`() {
        val situations = situations(window.language)
        var ui by mutableStateOf(situations.values.first())
        visit(situations, { ui = it }) { EndgameScreen(ui, NoActions, hinge = window.hinge) }
    }

    private object NoActions : EndgameActions {
        override fun play(move: Move) = Unit
        override fun help() = Unit
        override fun tryAgain() = Unit
        override fun startOver() = Unit
        override fun next() = Unit
        override fun changeView() = Unit
        override fun leave() = Unit
    }

    companion object {
        private fun situations(language: String): Map<String, EndgameUi> {
            val lucena = Endgame.all(language).first { it.id == "lucena" }
            val game = Game.new(lucena.position)
            return mapOf(
                "endgame, hint" to EndgameUi(lucena, game, EndgameStage.Thinking(3), best = Move.parseUci("f1d1")),
                "endgame, slipped" to EndgameUi(lucena, game.play(Move.parseUci("f1f8")), EndgameStage.Slipped(EndgameStage.Reason.THROWN_AWAY)),
                "endgame, reached" to EndgameUi(lucena, game.play(Move.parseUci("f1d1")), EndgameStage.Reached(Outcome.ALONE)),
            )
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}
