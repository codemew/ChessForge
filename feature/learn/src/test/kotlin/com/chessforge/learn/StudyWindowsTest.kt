package com.chessforge.learn

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chessforge.chess.Move
import com.chessforge.chess.Square
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Lesson
import com.chessforge.knowledge.Sight
import com.chessforge.knowledge.Step
import com.chessforge.player.Confidence
import com.chessforge.player.Outcome
import com.chessforge.testing.Window
import com.chessforge.testing.Windows
import com.chessforge.testing.WindowsTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner

/** Every kind of page in a lesson, in every window. */
@RunWith(ParameterizedRobolectricTestRunner::class)
class StudyWindowsTest(window: Window) : WindowsTest(window) {

    override fun isLight(situation: String) = "question" in situation || "warning" in situation
    override fun isPictured(situation: String) = !situation.endsWith("text") && !situation.endsWith("board")

    @Test
    fun `every page of a lesson fits`() {
        var ui by mutableStateOf(pages.values.first())
        visit(pages, { ui = it }) { StudyScreen(StudyState.Ready(ui), NoActions, hinge = window.hinge) }
    }

    private object NoActions : StudyActions {
        override fun play(move: Move) = Unit
        override fun touch(square: Square) = Unit
        override fun answer(index: Int) = Unit
        override fun help() = Unit
        override fun tryAgain() = Unit
        override fun next() = Unit
        override fun back() = Unit
        override fun open(lesson: Lesson) = Unit
        override fun again() = Unit
        override fun none() = Unit
        override fun sure(confidence: Confidence) = Unit
        override fun changeView() = Unit
        override fun leave() = Unit
    }

    companion object {
        private val academy = Academy.load()

        private fun page(id: String, stage: Stage, kind: StudyKind = StudyKind.LESSON, change: (StudyUi) -> StudyUi = { it }, isWanted: (Step) -> Boolean): StudyUi {
            val lesson = checkNotNull(academy.find(id))
            val index = lesson.steps.indexOfFirst(isWanted)
            val step = lesson.steps[index]
            val answers = (step as? Step.Ask)?.answers?.indices?.toList().orEmpty()
            return change(StudyUi(kind, lesson.name, index + 1, lesson.steps.size, lesson, step, stage, answers = answers))
        }

        private val pages = mapOf(
            "lesson" to page("forks", Stage.Reading()) { it is Step.Show && it.moves.isNotEmpty() },
            "lesson, warning" to page("forks", Stage.Reading(told = 1)) { it is Step.Show && it.isWarning },
            "lesson, exercise" to page("forks", Stage.Thinking(1)) { it is Step.Find && it.isGuided },
            "lesson, almost" to page("lucena", Stage.AlmostRight(academy.find("lucena")!!.steps.firstNotNullOf { it as? Step.Find }.problem.line.first())) { it is Step.Find },
            "lesson, not yet" to page("forks", Stage.NotYet(academy.find("forks")!!.steps.firstNotNullOf { it as? Step.Find }.position.legalMoves.first(), null)) { it is Step.Find },
            "lesson, found" to page("forks", Stage.Done(Outcome.ALONE), change = { it.copy(played = (it.step as Step.Find).problem.line.size, number = 4) }) { it is Step.Find },
            "lesson, squares" to page("knight", Stage.Thinking(), change = { it.copy(touched = (it.step as Step.Touch).squares.take(3).toSet(), missed = Square.parse("a1")) }) { it is Step.Touch },
            "lesson, question" to page("forks", Stage.Thinking(), change = { it.copy(ruledOut = setOf(1)) }) { it is Step.Ask },
            "training, blindfold" to page("forks", Stage.Thinking(), StudyKind.BLINDFOLD, { it.copy(sight = Sight.Blind) }) { it is Step.Find },
            "training, still" to page("forks", Stage.Thinking(), StudyKind.STILL, { it.copy(sight = Sight.Still(it.step.position, emptyList()), played = 2) }) { it is Step.Find && it.problem.line.size > 2 },
            "training, placing" to page("forks", Stage.Thinking(), StudyKind.PLACING, { ui ->
                val place = Step.Place("p", ui.step.position, ui.step.view, isHeardOnce = false)
                ui.copy(lesson = null, step = place, touched = place.position.pieces.keys.take(4).toSet(), missed = Square.parse("a1"))
            }) { it is Step.Find },
            "training, how sure" to page("forks", Stage.Sure(Move.parseUci("f5e7")), StudyKind.PUZZLES, { it.copy(lesson = null, name = "fork") }) { it is Step.Find },
            "training, answer" to page("forks", Stage.Predicting, StudyKind.CALCULATION, { it.copy(played = 1) }) { it is Step.Find },
            "examination" to page("lucena", Stage.Thinking(), StudyKind.EXAMINATION) { it is Step.Find && !it.isGuided },
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun windows() = Windows
    }
}
