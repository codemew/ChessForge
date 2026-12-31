package com.chessforge.design

import android.animation.ValueAnimator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.chessforge.design.Mood.CELEBRATING
import com.chessforge.design.Mood.COMFORTING
import com.chessforge.design.Mood.CURIOUS
import com.chessforge.design.Mood.LAUGHING
import com.chessforge.design.Mood.PLEASED
import com.chessforge.design.Mood.SHOCKED
import com.chessforge.design.Mood.SPEAKING
import com.chessforge.design.Mood.THINKING
import com.chessforge.design.Mood.WATCHING
import com.chessforge.design.Mood.WINCING
import com.chessforge.sound.Call
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounds
import com.chessforge.sound.WithSounds
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@RunWith(RobolectricTestRunner::class)
class VoiceTest {

    @get:Rule val compose = createComposeRule()

    private val said = mutableListOf<Call?>()
    private val sounds = object : Sounds {
        override fun play(sound: Sound) = Unit
        override fun call(call: Call) { said += call }
        override fun hush() { said += null }
        override fun say(words: String, before: Call?, after: Call?): Boolean {
            if (talks) spoken += Triple(before, words, after)
            return talks
        }
    }
    private var talks = false
    private val spoken = mutableListOf<Triple<Call?, String, Call?>>()
    private var words: String? = null
    private var occasion by mutableStateOf<String?>("one")
    private var acts by mutableStateOf(listOf(WINCING, COMFORTING))
    private var isBrief by mutableStateOf(false)
    private var isHere by mutableStateOf(true)

    private fun show() = compose.setContent { WithSounds(sounds) { if (isHere) HootsVoice(occasion, acts, isBrief = isBrief) { words } } }

    private fun pass(millis: Long) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(millis)
    }

    @Test
    fun `there is a call for every mood but the one in which he only watches`() {
        assertThat(Mood.entries.filter { it.call(0) == null }).containsExactly(WATCHING)
        // No two moods share one, and none was composed for nothing.
        val used = Mood.entries.mapNotNull { it.call(0) } + listOf(70, 200).map { SPEAKING.call(it) }
        assertThat(used).containsExactlyElementsIn(Call.entries)
        for ((letters, call) in listOf(10 to Call.SAYING, 100 to Call.TELLING, 300 to Call.EXPLAINING)) assertWithMessage("$letters").that(SPEAKING.call(letters)).isEqualTo(call)
    }

    @Test
    fun `he is heard when his face changes, and only once about the same thing`() {
        show()
        pass(400)
        assertThat(said).isEmpty()
        pass(200)
        assertThat(said).containsExactly(Call.WINCING)
        // His face changes 1.7 seconds after it began to wince.
        pass(900)
        assertThat(said).hasSize(1)
        pass(300)
        assertThat(said).containsExactly(Call.WINCING, Call.COMFORTING).inOrder()
        acts = listOf(CURIOUS)
        pass(10_000)
        assertThat(said).hasSize(2)
        occasion = "two"
        pass(600)
        assertThat(said.last()).isEqualTo(Call.CURIOUS)
    }

    @Test
    fun `he says what he feels by the time he opens his beak`() {
        acts = listOf(CURIOUS, THINKING)
        show()
        pass(200)
        acts = listOf(SHOCKED, THINKING)
        pass(400)
        assertThat(said).containsExactly(Call.SHOCKED)
    }

    @Test
    fun `in passing only strong feelings get a second call`() {
        isBrief = true
        show()
        pass(5_000)
        assertThat(said).containsExactly(Call.WINCING)
        acts = listOf(CURIOUS, CELEBRATING)
        occasion = "two"
        pass(5_000)
        assertThat(said).containsExactly(Call.WINCING, Call.CURIOUS, Call.CELEBRATING).inOrder()
    }

    @Test
    fun `he stops when he is left, has nothing to say about nothing, and does not begin again when the phone is turned`() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { WithSounds(sounds) { if (isHere) HootsVoice(occasion, acts) } }
        pass(5_000)
        said.clear()
        restoration.emulateSavedInstanceStateRestore()
        pass(5_000)
        assertThat(said.filterNotNull()).isEmpty()
        occasion = null
        pass(5_000)
        assertThat(said.filterNotNull()).isEmpty()
        // After a silence even the same thing is news.
        occasion = "one"
        pass(600)
        assertThat(said.filterNotNull()).containsExactly(Call.WINCING)
        said.clear()
        isHere = false
        pass(100)
        assertThat(said).containsExactly(null)
    }

    @Test
    fun `without animations he keeps to his first expression, and so does his voice`() {
        ReflectionHelpers.callStaticMethod<Unit>(ValueAnimator::class.java, "setDurationScale", ClassParameter.from(Float::class.javaPrimitiveType, 0f))
        try {
            show()
            pass(5_000)
            assertThat(said).containsExactly(Call.WINCING)
        } finally {
            ReflectionHelpers.callStaticMethod<Unit>(ValueAnimator::class.java, "setDurationScale", ClassParameter.from(Float::class.javaPrimitiveType, 1f))
        }
    }

    @Test
    fun `he feels before he talks, laughs when he has told a joke, and does neither without need`() {
        talks = true
        words = "Oh dear."
        show()
        pass(5_000)
        // What he feels later on is only to be seen, or he would talk over himself.
        assertThat(spoken).containsExactly(Triple(Call.WINCING, "Oh dear.", null))
        assertThat(said.filterNotNull()).isEmpty()
        words = "A pun."
        acts = listOf(PLEASED, LAUGHING, WATCHING)
        occasion = "two"
        pass(5_000)
        assertThat(spoken.last()).isEqualTo(Triple(Call.PLEASED, "A pun.", Call.LAUGHING))
        words = "The bishop looks at f7."
        acts = listOf(SPEAKING, WATCHING)
        occasion = "three"
        pass(5_000)
        assertThat(spoken.last()).isEqualTo(Triple(null, "The bishop looks at f7.", null))
        // Without words he hoots as ever.
        words = null
        acts = listOf(CURIOUS)
        occasion = "four"
        pass(5_000)
        assertThat(spoken).hasSize(3)
        assertThat(said.filterNotNull()).containsExactly(Call.CURIOUS)
    }

    @Test
    fun `where he may not talk, or cannot, he hoots`() {
        words = "Oh dear."
        show()
        pass(5_000)
        assertThat(said.filterNotNull()).containsExactly(Call.WINCING, Call.COMFORTING).inOrder()
    }

    @Test
    fun `every part of what he says is a sentence`() {
        assertThat(sentences("The Italian Game", null, "Which move?", " ", "Look at f7")).isEqualTo("The Italian Game. Which move? Look at f7.")
        assertThat(sentences(null)).isEmpty()
    }
}
