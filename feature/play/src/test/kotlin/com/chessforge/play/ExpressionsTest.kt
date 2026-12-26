package com.chessforge.play

import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.chess.Side
import com.chessforge.coach.R as CoachR
import com.chessforge.design.Mood
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.game.Coaching
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class ExpressionsTest {

    private fun mode(coaching: Coaching, side: Side = Side.WHITE) = TestGames.computer.copy(coaching = coaching, humanSide = side)
    private fun after(plies: Int) = TestGames.opera.plies.take(plies).fold(Game.new()) { game, ply -> game.play(ply.move) }
    private fun reaction(moves: String, coaching: Coaching = Coaching.MISTAKES, side: Side = Side.WHITE) = reactionTo(TestGames.ui(TestGames.game(moves), mode(coaching, side)))!!

    /** The last move of [game], costing [cost] hundredths of a pawn. */
    private fun judged(game: Game, cost: Int): MoveReview {
        val evaluated = (0..game.plies.size).map { ply ->
            val position = game.positionAt(ply)
            val best = game.plies.getOrNull(ply)?.move?.takeIf { cost == 0 || ply < game.plies.size - 1 } ?: position.legalMoves.first { it != game.plies.getOrNull(ply)?.move }
            val mover = game.plies.last().before.sideToMove
            val white = if (ply == game.plies.size) -cost else 0
            Evaluated.of(position, listOf(EngineLine(Score.Centipawns(if (position.sideToMove == mover) white else -white), 12, listOf(best))))
        }
        return checkNotNull(GameReview(game, evaluated).of(game.plies.size))
    }

    @Test
    fun `he takes part in every turn of a game, whoever moves`() {
        for (side in Side.entries) for (coaching in Coaching.entries - Coaching.OFF) for (plies in 0 until TestGames.opera.plies.size) {
            val reaction = reactionTo(TestGames.ui(after(plies), mode(coaching, side)))
            assertWithMessage("$side, $coaching, after $plies moves").that(reaction?.words).isNotNull()
            assertThat(reaction!!.acts).isNotEmpty()
            assertThat(reaction.acts).doesNotContain(Mood.ASLEEP)
        }
    }

    @Test
    fun `a game shows more than a face or two`() {
        val moods = (0 until TestGames.opera.plies.size).flatMap { reactionTo(TestGames.ui(after(it), mode(Coaching.MISTAKES)))!!.acts }.toSet()
        assertThat(moods.size).isAtLeast(7)
    }

    @Test
    fun `what happens on the board is seen in his face`() {
        assertThat(reaction("e4 f6 d4 e5 Qh5", side = Side.WHITE).words).isEqualTo(CoachR.array.coach_quip_you_check)
        assertThat(reaction("e4 f6 d4 e5 Qh5", side = Side.BLACK)).isEqualTo(Reaction(listOf(Mood.SHOCKED, Mood.WORRIED), CoachR.array.coach_quip_they_check))
        assertThat(reaction("e4 d5 exd5", side = Side.WHITE).words).isEqualTo(CoachR.array.coach_quip_you_capture)
        assertThat(reaction("e4 d5 exd5", side = Side.BLACK).acts.first()).isEqualTo(Mood.WINCING)
        assertThat(reaction("e4 d5 exd5 Qxd5", side = Side.WHITE).words).isEqualTo(CoachR.array.coach_quip_trade)
        assertThat(reaction("e4 e5 Nf3 Nc6 Bc4 Bc5 O-O", side = Side.WHITE).words).isEqualTo(CoachR.array.coach_quip_you_castle)
        assertThat(reaction("e4 e5 Nf3 Nc6 Bc4 Bc5 O-O", side = Side.BLACK).words).isEqualTo(CoachR.array.coach_quip_they_castle)
    }

    @Test
    fun `he judges a move once it is over, if he has been asked to watch`() {
        val game = TestGames.game("e4 e5 Nf3 Nc6 a3")
        fun seen(coaching: Coaching, cost: Int) = judged(game, cost).let { it.quality to reactionTo(TestGames.ui(game, mode(coaching)).copy(judged = it))!! }

        val (best, pleased) = seen(Coaching.MISTAKES, 0)
        assertThat(best).isEqualTo(Quality.BEST)
        assertThat(pleased.acts.first()).isEqualTo(Mood.PLEASED)

        val (inaccuracy, hurt) = seen(Coaching.LIVELY, 60)
        assertThat(inaccuracy).isEqualTo(Quality.INACCURACY)
        assertThat(hurt.acts.first()).isEqualTo(Mood.WINCING)
        // Somebody who wants to hear only of mistakes is not told of anything smaller.
        assertThat(seen(Coaching.MISTAKES, 60).second.words).isEqualTo(CoachR.array.coach_quip_your_move)

        val (blunder, worried) = seen(Coaching.MISTAKES, 500)
        assertThat(blunder).isEqualTo(Quality.BLUNDER)
        assertThat(worried.words).isEqualTo(CoachR.array.coach_quip_stood_by_it)
    }

    /** The other side's mistake is a chance. To know that there is one is half the way to finding it. */
    @Test
    fun `his face never tells that there is something to find`() {
        val game = TestGames.game("e4 e5 Nf3 Nc6 a3 Qh4")
        for (coaching in Coaching.entries) {
            val plain = reactionTo(TestGames.ui(game, mode(coaching)))
            for (cost in listOf(0, 60, 500)) assertThat(reactionTo(TestGames.ui(game, mode(coaching)).copy(judged = judged(game, cost)))).isEqualTo(plain)
        }
        // Nor does an older judgement colour a newer move.
        val old = judged(TestGames.game("e4 e5 Nf3 Nc6 a3"), 500)
        assertThat(reactionTo(TestGames.ui(game, mode(Coaching.LIVELY)).copy(judged = old))).isEqualTo(reactionTo(TestGames.ui(game, mode(Coaching.LIVELY))))
    }

    @Test
    fun `who only wants to ask is not talked to at every move`() {
        val words = (1 until TestGames.opera.plies.size).mapNotNull { reactionTo(TestGames.ui(after(it), mode(Coaching.HINTS)))!!.words }
        assertThat(words).contains(CoachR.array.coach_quip_on_call)
        assertThat(words).containsNoneOf(CoachR.array.coach_quip_their_move, CoachR.array.coach_quip_your_move, CoachR.array.coach_quip_well_done)
    }

    @Test
    fun `he sleeps when he is told to, and is not there where he does not belong`() {
        assertThat(reactionTo(TestGames.ui(after(4), mode(Coaching.OFF)))).isEqualTo(Reaction(listOf(Mood.ASLEEP)))
        assertThat(reactionTo(TestGames.ui(after(4), TestGames.computer.copy(takebacksAllowed = false)))).isNull()
        assertThat(reactionTo(TestGames.ui(after(4), TestGames.local()))).isNull()
    }

    @Test
    fun `a taken back move, a look back and the result have their own faces`() {
        val back = TestGames.game("e4 e5 Nf3").undo()
        assertThat(reactionTo(TestGames.ui(back, mode(Coaching.MISTAKES)))?.words).isEqualTo(CoachR.array.coach_quip_again)
        assertThat(reactionTo(TestGames.ui(after(12), mode(Coaching.MISTAKES), viewedPly = 3))?.acts).containsExactly(Mood.THINKING)
        assertThat(resultActs(Side.WHITE, Side.WHITE)).contains(Mood.CELEBRATING)
        assertThat(resultActs(Side.BLACK, Side.WHITE)).contains(Mood.COMFORTING)
        assertThat(resultActs(Side.BLACK, Side.WHITE)).doesNotContain(Mood.CELEBRATING)
    }
}
