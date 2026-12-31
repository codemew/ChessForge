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
import com.chessforge.sound.Call
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounds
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
    private val said = mutableListOf<Call>()
    private val sounds = object : Sounds {
        override fun play(sound: Sound) { heard += sound }
        override fun call(call: Call) { said += call }
        override fun say(words: String, before: Call?, after: Call?): Boolean = talks.also { if (it) spoken += words }
    }
    private var talks = false
    private val spoken = mutableListOf<String>()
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
        said.clear()
        state = StudyState.Ready(after)
        pass()
        return heard.toList()
    }

    private fun show() = compose.setContent { ChessForgeTheme { WithSounds(sounds) { StudyScreen(state, NoStudyActions) } } }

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
    fun `he murmurs while he teaches, longer when there is more to say, and shares joy and pain`() {
        show()
        val shown = page("forks", Stage.Reading()) { it is Step.Show }
        val find = page("forks") { it is Step.Find }
        between(find, shown)
        assertThat(said.first()).isAnyOf(Call.SAYING, Call.TELLING, Call.EXPLAINING)
        val letters = (shown.step as Step.Show).words.length
        assertThat(said.first()).isEqualTo(if (letters < 60) Call.SAYING else if (letters < 125) Call.TELLING else Call.EXPLAINING)
        between(find, find.copy(stage = Stage.NotYet(find.position.legalMoves.first(), null)))
        assertThat(said).containsExactly(Call.WINCING)
        between(find, find.copy(stage = Stage.Done(Outcome.ALONE)))
        assertThat(said.first()).isAnyOf(Call.DELIGHTED, Call.CELEBRATING)
        between(find, find.copy(stage = Stage.Thinking(1)))
        assertThat(said).containsExactly(Call.POINTING)
    }

    @Test
    fun `he reads a lesson aloud, and says the same title only once`() {
        talks = true
        show()
        val steps = checkNotNull(academy.find("italian-game")).steps
        val find = page("italian-game") { it is Step.Find }
        val words = checkNotNull(find.step.words.takeIf { it.isNotEmpty() })
        between(page("forks") { it is Step.Ask }, find)
        assertThat(spoken.last()).endsWith(words)
        assertThat(spoken.last().length).isGreaterThan(words.length)
        val another = page("italian-game") { it is Step.Find && it != find.step && it.words.isNotEmpty() }
        assertThat(steps).contains(another.step)
        between(find, another)
        assertThat(spoken.last()).isEqualTo(another.step.words)
        // He was heard with words, and does not hoot besides.
        assertThat(said).isEmpty()
    }

    @Test
    fun `an examination does not let on whether an answer was right`() {
        show()
        val task = page("lucena", kind = StudyKind.EXAMINATION) { it is Step.Find && !it.isGuided }
        for (outcome in Outcome.entries) {
            assertThat(between(task, task.copy(stage = Stage.Done(outcome)))).containsExactly(Sound.MARK)
            // Nor does the professor.
            assertThat(said + spoken).isEmpty()
        }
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
