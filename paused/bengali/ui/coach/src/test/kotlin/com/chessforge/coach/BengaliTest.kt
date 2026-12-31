package com.chessforge.coach

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Thought
import com.chessforge.board.MoveNotation
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.knowledge.OpeningNames
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.util.Locale
import org.junit.Test
import org.junit.runner.RunWith

/** The coach and Hoot in Bengali. */
@RunWith(AndroidJUnit4::class)
class BengaliTest {

    private val english = resources("en-GB")
    private val bengali = resources("bn-BD")

    private fun resources(tag: String): Resources = ApplicationProvider.getApplicationContext<Context>().run {
        createConfigurationContext(Configuration(resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }).resources
    }

    @Test
    fun `whatever is said by chance is as varied as in English, short, and fills in the same things`() {
        for (list in R.array::class.java.fields) {
            val (before, after) = listOf(english, bengali).map { it.getStringArray(list.getInt(null)).toList() }
            assertWithMessage(list.name).that(after).hasSize(before.size)
            assertWithMessage(list.name).that(after).containsNoDuplicates()
            for ((one, other) in before.zip(after)) {
                fun places(text: String) = PLACE.findAll(text).map { it.value }.sorted().toList()
                assertWithMessage("%s", other).that(places(other)).isEqualTo(places(one))
                assertWithMessage("%s", other).that(other.replace("Stockfish", "")).doesNotContainMatch("[A-Za-z]{4,}")
                if (!list.name.startsWith("hoot_")) continue
                // Signs above, below and beside a letter take no room of their own. More does not fit in large letters on a small phone.
                assertWithMessage("%s", other).that(other.replace(Regex("\\p{M}"), "").length).isAtMost(36)
                assertWithMessage("%s", other).that(other.last()).isIn(listOf('।', '!', '?', '…'))
            }
        }
    }

    @Test
    fun `an explanation keeps squares and moves as they are, and writes other numbers in Bengali`() {
        // The queen goes where a knight takes her.
        val position = Fen.parse("r1bqkbnr/pppp1p1p/2n3p1/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 0 4")
        val move = Move.parseUci("h5e5")
        fun line(value: Int, moves: String) = EngineLine(Score.Centipawns(value), 18, moves.split(' ').map(Move::parseUci))
        val review = MoveReview.of(7, move, Evaluated.of(position, listOf(line(20, "h5f3 g8f6"))), Evaluated.of(position.play(move), listOf(line(900, "c6e5 c4b3"))), null)
        for (detail in Detail.entries) for (step in 1..3) {
            val text = CoachWriter(bengali, MoveNotation.LETTERS, detail).warning(review, step).run { paragraphs + title }.joinToString("\n")
            assertWithMessage("$detail $step").that(text).doesNotContainMatch("[A-Za-z]{4,}|%|\\b[A-H][1-8]\\b")
            if (step == 2) assertThat(text).contains("e5-এর মন্ত্রী")
        }
    }

    @Test
    fun `an opening is announced by its Bengali name`() {
        val named = OpeningNames.instance.all.first { it.name == "Sicilian Defence: Najdorf Variation" }
        fun title(resources: Resources) = TalkWriter(resources, CoachWriter(resources, MoveNotation.LETTERS, Detail.STANDARD), Side.WHITE, 1)
            .talk(CoachState.Talk(Thought.Opening(named, null), null)).title
        assertThat(title(english)).isEqualTo("Sicilian Defence: Najdorf Variation")
        assertThat(title(bengali)).isEqualTo("সিসিলিয়ান ডিফেন্স: নাইডর্ফ ভ্যারিয়েশন")
    }

    private companion object {
        val PLACE = Regex("%(?:\\d+\\$)?[sd]")
    }
}
