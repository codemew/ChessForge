package com.chessforge.train

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Side
import com.chessforge.design.ChessForgeTheme
import com.chessforge.knowledge.Openings
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w360dp-h800dp-port-mdpi")
class SparringsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val guides = Openings.load().guides

    private fun ui(known: Known?) = SparringsUi(Side.BLACK, SparringRow(null, emptyList(), known), guides.map { SparringRow(it, it.moves, known) })

    @Test
    fun `no opening moves away when what is known about them has been counted`() {
        var ui by mutableStateOf(ui(known = null))
        var opened: SparringRow? = null
        compose.setContent { ChessForgeTheme { SparringsScreen(ui, {}, { row, _ -> opened = row }, {}) } }
        compose.onNodeWithTag("list").performScrollToNode(hasText("Italian Game"))
        val before = compose.onNodeWithText("Italian Game").fetchSemanticsNode().boundsInRoot
        ui = ui(Known(3, 1, 140))
        compose.waitForIdle()
        val row = compose.onNodeWithText("Italian Game").assertIsDisplayed()
        assertThat(row.fetchSemanticsNode().boundsInRoot).isEqualTo(before)
        row.performClick()
        assertThat(opened?.guide?.name).isEqualTo("Italian Game")
    }
}
