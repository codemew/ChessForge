package com.chessforge.coach

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Test

class StorytellerTest {

    private val original = listOf("It wins a rook and 1 pawn. The knight on c7 attacks the king on e8 and the rook on a8 at once.", "Play could go on 1. Nxc7+ Kd7 2. Nxa8 h6.")
    private fun teller(answer: suspend () -> String?) = object : Storyteller {
        override suspend fun retell(findings: Findings) = answer()
    }
    private fun heard(answer: suspend () -> String?) = runBlocking { teller(answer).tell(Findings("8/8/8/8/8/8/8/8 w - - 0 1", original)) }

    @Test
    fun `the same in other words is welcome`() {
        val words = "Your knight hops to c7 and attacks king and rook together. After Nxc7+ Kd7 you pick up the rook on a8, and you have won a rook and 1 pawn."
        assertThat(heard { " $words\n" }).isEqualTo(words)
    }

    @Test
    fun `whatever was not found is turned down`() {
        val inventions = mapOf(
            "another move" to "Play Nxc7+ and after Kd7 even Qd8 is possible.",
            "another square" to "The knight attacks the rook on h8.",
            "a tactic" to "The knight on c7 attacks the king and pins the rook on a8.",
            "a mate" to "Nxc7+ is mate.",
            "a number" to "It wins a rook and 2 pawns.",
            "an evaluation" to "The knight on c7 attacks the rook. That is +5.3.",
            "another piece" to "The knight on c7 attacks the queen.",
            "a verdict" to "The knight on c7 attacks the rook, and Black is worse.",
            "a link" to "The knight on c7 attacks the rook, see https://example.com",
            "too many words" to "The knight on c7 attacks the rook. ".repeat(20),
            "nothing" to "  ",
        )
        for ((what, words) in inventions) assertWithMessage(what).that(heard { words }).isNull()
    }

    @Test
    fun `whoever fails or takes too long is not waited for`() {
        assertThat(heard { null }).isNull()
        assertThat(heard { throw IOException("offline") }).isNull()
        assertThat(heard { delay(60_000); "The knight attacks the rook." }).isNull()
    }

    @Test
    fun `everything the coach says himself passes his own check`() {
        for (sentence in original) assertThat(isFaithful(sentence, original)).isTrue()
    }
}
