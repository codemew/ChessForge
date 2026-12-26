package com.chessforge.play

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.chessforge.coach.Findings
import com.chessforge.coach.LocalStoryteller
import com.chessforge.coach.Storyteller
import com.chessforge.design.ChessForgeTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What would happen if somebody else found the words. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h900dp-mdpi")
class RetoldTest {

    @get:Rule val compose = createComposeRule()

    private var asked: Findings? = null
    private fun show(answer: (Findings) -> String?) {
        val teller = object : Storyteller {
            override suspend fun retell(findings: Findings): String? = answer(findings).also { asked = findings }
        }
        compose.setContent { CompositionLocalProvider(LocalStoryteller provides teller) { ChessForgeTheme { GameScreen(TestGames.warning(2), NoActions()) } } }
        compose.waitUntil { asked != null }
        compose.waitForIdle()
    }

    @Test
    fun `better words replace the coach's own`() {
        val own = "Look again at the queen on e5: Nxe5 takes it, and nothing protects it."
        show { own }
        compose.onNodeWithText(own).assertExists()
        // Nothing about the player goes out, only what there is to say.
        assertThat(asked!!.sentences.joinToString()).contains("e5")
    }

    @Test
    fun `an invention never reaches the player`() {
        show { "Play Qh5 and you mate in 2." }
        assertThat(compose.onAllNodes(hasText("mate in 2", substring = true)).fetchSemanticsNodes()).isEmpty()
        compose.onNodeWithText("Nxe5", substring = true).assertExists()
    }
}
