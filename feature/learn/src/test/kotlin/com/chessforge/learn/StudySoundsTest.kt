package com.chessforge.learn

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.chessforge.chess.Square
import com.chessforge.design.ChessForgeTheme
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Step
import com.chessforge.player.Outcome
import com.chessforge.sound.Sound
import com.chessforge.sound.WithSounds
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h900dp-mdpi")
class StudySoundsTest {

    @get:Rule val compose = createComposeRule()

    private val heard = mutableListOf<Sound>()
    private var state by mutableStateOf<StudyState>(StudyState.Loading)

    private fun page(id: String, stage: Stage = Stage.Thinking(), kind: StudyKind = StudyKind.LESSON, isWanted: (Step) -> Boolean): StudyUi {
        val lesson = checkNotNull(academy.find(id))
        val index = lesson.steps.indexOfFirst(isWanted)
        val step = lesson.steps[index]
        return StudyUi(kind, lesson.name, index + 1, lesson.steps.size, lesson, step, stage, answers = (step as? Step.Ask)?.answers?.indices?.toList().orEmpty())
    }

    private fun pass() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1000)
    }

    /** What is heard on the way from [before] to [after]. */
    private fun between(before: StudyUi, after: StudyUi): List<Sound> {
        state = StudyState.Ready(before)
        pass()
        heard.clear()
        state = StudyState.Ready(after)
        pass()
        return heard.toList()
    }

    private fun show() = compose.setContent { ChessForgeTheme { WithSounds({ heard += it }) { StudyScreen(state, NoStudyActions) } } }

    @Test
    fun `a task is answered with a sound that fits`() {
        show()
        val find = page("forks") { it is Step.Find }
        assertThat(between(find, find.copy(stage = Stage.Thinking(1)))).containsExactly(Sound.HINT)
        assertThat(between(find, find.copy(stage = Stage.NotYet(find.position.legalMoves.first(), null)))).containsExactly(Sound.MOVE, Sound.CAREFUL).inOrder()
        assertThat(between(find, find.copy(stage = Stage.Done(Outcome.ALONE)))).containsExactly(Sound.LEARNED)
        assertThat(between(find, find.copy(stage = Stage.Done(Outcome.SHOWN)))).isEmpty()
    }

    @Test
    fun `squares and answers are right or wrong one by one`() {
        show()
        val touch = page("knight") { it is Step.Touch }
        val (first, second) = (touch.step as Step.Touch).squares.toList()
        val one = touch.copy(touched = setOf(first))
        assertThat(between(touch, one)).containsExactly(Sound.RIGHT)
        assertThat(between(one, one.copy(touched = setOf(first, second)))).containsExactly(Sound.RIGHT)
        assertThat(between(one, one.copy(missed = Square.parse("a1")))).containsExactly(Sound.WRONG)
        val ask = page("forks") { it is Step.Ask }
        assertThat(between(ask, ask.copy(ruledOut = setOf(1)))).containsExactly(Sound.WRONG)
        assertThat(between(ask.copy(ruledOut = setOf(1)), ask.copy(ruledOut = setOf(1, 2)))).containsExactly(Sound.WRONG)
    }

    @Test
    fun `an examination does not let on whether an answer was right`() {
        show()
        val task = page("lucena", kind = StudyKind.EXAMINATION) { it is Step.Find && !it.isGuided }
        for (outcome in Outcome.entries) assertThat(between(task, task.copy(stage = Stage.Done(outcome)))).containsExactly(Sound.MARK)
    }

    @Test
    fun `a lesson that is over has a tune, and what has faded is met kindly`() {
        show()
        val lesson = checkNotNull(academy.find("forks"))
        fun over(kind: StudyKind, outcome: Outcome): List<Sound> {
            heard.clear()
            state = StudyState.Finished(kind, lesson.name, listOf(Result(lesson, List(4) { outcome })))
            pass()
            return heard.toList().also {
                state = StudyState.Loading
                compose.waitForIdle()
            }
        }
        assertThat(over(StudyKind.LESSON, Outcome.ALONE)).containsExactly(Sound.FINISHED)
        assertThat(over(StudyKind.EXAMINATION, Outcome.ALONE)).containsExactly(Sound.FINISHED)
        assertThat(over(StudyKind.EXAMINATION, Outcome.SHOWN)).containsExactly(Sound.WRONG)
    }

    private companion object {
        val academy = Academy.load()
    }
}
