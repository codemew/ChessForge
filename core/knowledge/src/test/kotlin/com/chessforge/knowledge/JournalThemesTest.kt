package com.chessforge.knowledge

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class JournalThemesTest {

    private val themes = JournalTheme.all()
    private fun of(text: String) = themes.filter { it.isIn(text) }.map { it.id }

    @Test
    fun `themes are recognised by the beginnings of words, not by letters inside of them`() {
        assertThat(of("I hurried again and left a rook hanging.")).containsExactly("time", "loose")
        assertThat(of("Didn’t see the THREAT on g2")).containsExactly("threats")
        assertThat(of("Castled late, my king was open")).containsExactly("king")
        assertThat(of("Was winning, then threw it away")).containsExactly("winning")
        // "opinion", "spin" and "sending" are no pins and no endings.
        assertThat(of("In my opinion the knight went for a spin, sending the bishop home")).isEmpty()
        assertThat(of("")).isEmpty()
    }

    @Test
    fun `each theme has advice, and its lesson exists`() {
        val academy = Academy.load()
        assertThat(themes.map { it.id }).containsNoDuplicates()
        for (theme in themes) {
            assertWithMessage("$theme").that(theme.advice.length).isIn(20..160)
            theme.lesson?.let { assertWithMessage("$theme").that(academy.find(it)).isNotNull() }
        }
    }
}
