package com.chessforge.coach

import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PhrasebookTest {

    private val resources = ApplicationProvider.getApplicationContext<android.content.Context>().resources

    @Test
    fun `nothing is said again before everything has been said`() {
        for (seed in 0 until 50) for (size in 1..15) {
            val book = Phrasebook(seed)
            val said = (0 until size * 3).map { turn -> book.place(7, size, turn) }
            for (round in said.chunked(size)) assertWithMessage("$seed, $size").that(round.toSet()).hasSize(size)
            if (size > 1) assertWithMessage("$seed, $size: $said").that(said.zipWithNext().none { (a, b) -> a == b }).isTrue()
        }
    }

    @Test
    fun `the same turn keeps its words, and another game has another order`() {
        val book = Phrasebook(1)
        val first = (0 until 10).map { book.place(3, 10, it) }
        assertThat((0 until 10).map { book.place(3, 10, it) }).isEqualTo(first)
        assertThat((2..9).map { seed -> (0 until 10).map { Phrasebook(seed).place(3, 10, 0) } }.toSet().size).isGreaterThan(3)
    }

    @Test
    fun `everything he says is short, and nothing is said twice on one occasion`() {
        val lists = R.array::class.java.fields.filter { it.name.startsWith("hoot_") }
        assertThat(lists.size).isAtLeast(80)
        for (list in lists) {
            val sentences = resources.getStringArray(list.getInt(null)).toList()
            assertWithMessage(list.name).that(sentences.size).isAtLeast(2)
            assertWithMessage(list.name).that(sentences).containsNoDuplicates()
            for (sentence in sentences) {
                assertWithMessage("%s", sentence).that(sentence.length).isAtMost(62)
                assertWithMessage("%s", sentence).that(sentence.last()).isIn(listOf('.', '!', '?'))
            }
        }
        assertThat(lists.sumOf { resources.getStringArray(it.getInt(null)).size }).isAtLeast(400)
    }
}
