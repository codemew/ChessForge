package com.chessforge.coach

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.analysis.Advice
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Strategy
import com.chessforge.analysis.Thought
import com.chessforge.analysis.Tip
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.board.MoveNotation
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.Meaning
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Traps
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TalkWriterTest {

    private val resources = ApplicationProvider.getApplicationContext<Context>().resources
    private val writer = CoachWriter(resources, MoveNotation.LETTERS, Detail.STANDARD)
    private val openings = Openings.load()
    private val traps = Traps.load()

    private fun talk(back: Thought? = null, ahead: Thought? = null, seed: Int = 7) = TalkWriter(resources, writer, Side.WHITE, seed).talk(CoachState.Talk(back, ahead))
    private fun line(score: Int, moves: String) = EngineLine(Score.Centipawns(score), 18, moves.split(' ').map(Move::parseUci))

    // White to move; Nc7+ forks king and rook.
    private val fork = Fen.parse("r3k3/ppp2ppp/8/3N4/8/8/PPP2PPP/4K3 w q - 0 1")
    private val before = Evaluated.of(fork, listOf(line(500, "d5c7 e8d7 c7a8 h7h6"), line(120, "e1e2 e8d7")))
    private val forkAdvice = Advice(before, null, null)

    private fun review(move: String, answer: EngineLine): MoveReview {
        val played = Move.parseUci(move)
        return MoveReview.of(9, played, before, Evaluated.of(fork.play(played), listOf(answer)), null)
    }

    @Test
    fun `every piece of advice has a title, a text and a joke, all short`() {
        for (strategy in Strategy.entries) {
            val words = resources.getStringArray(strategy.words).toList()
            assertWithMessage("$strategy").that(words.size).isAtLeast(3)
            assertWithMessage("$strategy").that(words[0].length).isAtMost(40)
            assertWithMessage("$strategy").that(words[1].length).isAtMost(170)
            val remark = talk(ahead = Thought.Advise(Tip(strategy, listOf(Square.parse("e4")))))
            assertThat(remark.short).isEqualTo(words[1])
            assertThat(remark.marks.rings.keys).containsExactly(Square.parse("e4"))
        }
    }

    @Test
    fun `there are many jokes and none is told twice in a row`() {
        val lists = R.array::class.java.fields.filter { it.name.startsWith("coach_pun_") }.map { it.getInt(null) }
        val all = lists.flatMap { resources.getStringArray(it).toList() }
        assertThat(all.size).isAtLeast(150)
        assertThat(all).containsNoDuplicates()
        for (joke in all) assertWithMessage(joke).that(joke.length).isAtMost(80)
        val puns = Puns(resources)
        for (list in lists) for (seed in listOf(-13, 0, 5, Int.MAX_VALUE - 1)) assertThat(puns.pick(list, seed)).isNotEqualTo(puns.pick(list, seed + 1))
    }

    @Test
    fun `what the player should find is not given away`() {
        for (thought in listOf(Thought.Moment(forkAdvice), Thought.Nudge(forkAdvice), Thought.TrapSprung(traps.all.first(), forkAdvice))) {
            val remark = talk(ahead = thought)
            assertThat(remark.marks.arrows).isEmpty()
            assertThat(remark.marks.rings).isEmpty()
            assertThat(remark.toString()).doesNotContain("Nxc7")
        }
        // The board does not even say whose chance it is.
        assertThat(talk(ahead = Thought.Moment(forkAdvice)).short).contains("yours and theirs")
    }

    @Test
    fun `a good find is praised by what it does`() {
        val remark = talk(back = Thought.WellPlayed(review("d5c7", line(-500, "e8d7 c7a8 h7h6"))))
        assertThat(remark.short).isEqualTo("Nxc7+ was not easy to find. It wins a rook and 1 pawn.")
        assertThat(resources.getStringArray(R.array.coach_pun_fork).toList()).contains(remark.pun)
    }

    @Test
    fun `a slip says what kind it was, and the better move only when asked`() {
        val slip = review("e1e2", line(-120, "e8d7 d5c7"))
        val closed = talk(back = Thought.Slip(slip))
        assertThat(closed.toString()).doesNotContain("Nxc7")
        val open = talk(back = Thought.Slip(slip, isOpen = true))
        assertThat(open.short).startsWith("Better was Nxc7+.")
    }

    @Test
    fun `the last move and the next one fit on one card`() {
        val both = talk(Thought.Opening(openings.nameOf(openings.find("italian")!!.positionAt(5))!!, openings.find("italian")), Thought.Nudge(forkAdvice))
        assertThat(both.title).isEqualTo("Italian Game")
        assertThat(both.next).isEqualTo("There is something here for you. Which checks and captures do you have?")
        assertThat(both.pun).isEqualTo(openings.find("italian")!!.pun)
    }

    @Test
    fun `lessons show the move the first time and ask for it the second time`() {
        for (guide in openings.guides) {
            for (index in guide.moves.indices) {
                val shown = Thought.LessonMove(guide, index, if (index == 0) null else "It fights for the centre.", openings.why(guide.moves.take(index + 1)), isRecall = false, isOpen = false)
                assertThat(talk(ahead = shown).marks.arrows).containsExactly(guide.moves[index], Mark.GOOD)
                val asked = talk(ahead = shown.copy(isRecall = true))
                assertThat(asked.marks.arrows).isEmpty()
                assertThat(talk(ahead = shown.copy(isRecall = true, isOpen = true)).marks.arrows).hasSize(1)
            }
            assertThat(talk(back = Thought.LessonOver(guide, isComplete = true)).meaning).isEqualTo(Meaning.LEARNED)
            assertThat(talk(ahead = Thought.Offer(guide)).title).contains(guide.name)
        }
    }

    @Test
    fun `a trap is explained only when asked`() {
        for (trap in traps.all) {
            assertThat(talk(ahead = Thought.TrapIdea(trap)).marks.arrows).isEmpty()
            val open = talk(ahead = Thought.TrapIdea(trap, isOpen = true))
            assertThat(open.marks.arrows).containsExactly(trap.moves[trap.slip - 1], Mark.GOOD)
            assertThat(open.short).contains(trap.tells)
            if (trap.risk != null) assertThat(open.more).contains(trap.risk)
        }
    }

    @Test
    fun `the name of a trap is told with the reason, not with the first look`() {
        val fallen = review("e1e2", line(700, "e8d7 d5c7"))
        val trap = traps.all.first()
        assertThat(writer.warning(fallen, 1, trap).toString()).doesNotContain(trap.name)
        assertThat(writer.warning(fallen, 2, trap).short).contains(trap.name)
    }
}
