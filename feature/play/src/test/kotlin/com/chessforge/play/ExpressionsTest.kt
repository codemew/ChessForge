package com.chessforge.play

import com.chessforge.analysis.Deed
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.Line
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.chess.Side
import com.chessforge.design.Mood
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.game.Coaching
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.knowledge.OpeningNames
import com.chessforge.knowledge.Variations
import com.chessforge.player.OwnOpenings
import com.chessforge.study.Reaction
import com.chessforge.study.own
import com.chessforge.study.react
import com.chessforge.study.theirs
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import com.chessforge.coach.R as CoachR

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
            assertWithMessage("$side, $coaching, after $plies moves").that(reaction).isNotNull()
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
        assertThat(reaction("e4 f6 d4 e5 Qh5", side = Side.WHITE)).isEqualTo(Deed.CHECK.own)
        assertThat(reaction("e4 f6 d4 e5 Qh5", side = Side.BLACK)).isEqualTo(Deed.CHECK.theirs)
        assertThat(reaction("e4 d5 exd5", side = Side.WHITE)).isEqualTo(Deed.CAPTURE.own)
        assertThat(reaction("e4 d5 exd5", side = Side.BLACK).acts.first()).isEqualTo(Mood.WINCING)
        assertThat(reaction("e4 d5 exd5 Qxd5", side = Side.WHITE)).isEqualTo(Deed.RECAPTURE.theirs)
        assertThat(reaction("e4 e5 Nf3 Nc6 Bc4 Bc5 O-O", side = Side.WHITE)).isEqualTo(Deed.CASTLING.own)
        assertThat(reaction("e4 e5 Nf3 Nc6 Bc4 Bc5 O-O", side = Side.BLACK)).isEqualTo(Deed.CASTLING.theirs)
    }

    @Test
    fun `he judges a move once it is over, if he has been asked to watch`() {
        val game = TestGames.game("e4 e5 Nf3 Nc6 a3")
        fun seen(coaching: Coaching, cost: Int) = judged(game, cost).let { it.quality to reactionTo(TestGames.ui(game, mode(coaching)).copy(judged = it))!! }

        val (best, pleased) = seen(Coaching.MISTAKES, 0)
        assertThat(best).isEqualTo(Quality.BEST)
        assertThat(pleased.acts.first()).isEqualTo(Mood.PLEASED)
        assertThat(pleased.words).isEqualTo(CoachR.array.hoot_well_done)

        val (inaccuracy, hurt) = seen(Coaching.LIVELY, 60)
        assertThat(inaccuracy).isEqualTo(Quality.INACCURACY)
        assertThat(hurt.acts.first()).isEqualTo(Mood.WINCING)
        // Somebody who wants to hear only of mistakes is not told of anything smaller, but nor is it praised.
        assertThat(seen(Coaching.MISTAKES, 60).second.words).isEqualTo(CoachR.array.hoot_your_move)

        val (blunder, worried) = seen(Coaching.MISTAKES, 500)
        assertThat(blunder).isEqualTo(Quality.BLUNDER)
        assertThat(worried.words).isEqualTo(CoachR.array.hoot_stand)
    }

    @Test
    fun `the same kind of move looks different when it is a mistake`() {
        // An offer of a bishop: brave if it works, and brave but worrying if it does not.
        val game = TestGames.game("e4 e5 Nf3 d6 Bc4 Bg4 Bxf7+")
        fun seen(cost: Int) = reactionTo(TestGames.ui(game, mode(Coaching.LIVELY)).copy(judged = judged(game, cost)))!!
        assertThat(seen(0)).isEqualTo(Deed.OFFER.own)
        assertThat(seen(60).words).isEqualTo(CoachR.array.hoot_unsure_bold)
        assertThat(seen(500).words).isEqualTo(CoachR.array.hoot_stand_bold)
        assertThat(listOf(0, 60, 500).map { seen(it).acts }.toSet()).hasSize(3)
        // As long as nobody has judged it, it is only a check.
        assertThat(reactionTo(TestGames.ui(game, mode(Coaching.LIVELY)))).isEqualTo(Deed.CHECK.own)
    }

    /** What the player has not noticed must not be read from what he says before the move has been judged. */
    @Test
    fun `he does not tell what a move does before it has been judged`() {
        val telling = Deed.entries.filter { it.isTelling }.flatMap { listOfNotNull(it.own.words, it.theirs?.words) }
        for (deed in Deed.entries) if (deed.isTelling) assertWithMessage(deed.name).that(deed.theirs).isNull()
        for (coaching in Coaching.entries - Coaching.OFF) for (side in Side.entries) for (plies in 1 until TestGames.opera.plies.size) {
            assertThat(reactionTo(TestGames.ui(after(plies), mode(coaching, side)))!!.words).isNotIn(telling)
        }
    }

    @Test
    fun `a verdict on a sound move does not make him start all over again`() {
        for (plies in 1 until TestGames.opera.plies.size) {
            val game = after(plies)
            // With one legal move there is nothing better to compare it with.
            if (game.plies.last().before.legalMoves.size == 1) continue
            val side = game.plies.last().before.sideToMove
            val before = reactionTo(TestGames.ui(game, mode(Coaching.LIVELY, side)))!!
            val then = reactionTo(TestGames.ui(game, mode(Coaching.LIVELY, side)).copy(judged = judged(game, 30)))!!
            val deed = Deed.of(game.plies).firstOrNull() ?: continue
            if (!deed.isTelling) assertWithMessage("after $plies: $deed").that(then).isEqualTo(before)
        }
    }

    @Test
    fun `a famous variation is greeted by name`() {
        val game = TestGames.game("e4 c5 Nf3 d6 d4 cxd4 Nxd4 Nf6 Nc3 a6")
        val ui = TestGames.ui(game, mode(Coaching.LIVELY)).copy(noticed = lore().about(game, Side.WHITE))
        val seen = reactionTo(ui)!!
        assertThat(seen.exactly).startsWith("The Najdorf!")
        // Once the next move is there it is over.
        val on = game.play(game.position.legalMoves.first())
        assertThat(reactionTo(ui.copy(session = TestGames.ui(on, mode(Coaching.LIVELY)).session))!!.exactly).isNull()
        // Who only wants to ask is left in peace.
        assertThat(reactionTo(ui.copy(session = TestGames.ui(game, mode(Coaching.HINTS)).session))!!.exactly).isNull()
    }

    @Test
    fun `he notices when somebody leaves the usual way`() {
        val usual = List(5) { TestGames.game("e4 e5 Nf3 Nc6 Bb5").resign(Side.BLACK) }
        fun seen(moves: String): Reaction = TestGames.game(moves).let { game ->
            reactionTo(TestGames.ui(game, mode(Coaching.LIVELY)).copy(noticed = lore(usual).about(game, Side.WHITE)))!!
        }
        assertThat(seen("e4 e5 Nf3 Nc6 h3").words).isEqualTo(CoachR.array.hoot_new_from_you)
        assertThat(seen("e4 e5 Nf3 h6").words).isEqualTo(CoachR.array.hoot_new_from_them)
        assertThat(seen("e4 e5 Nf3 Nc6 Bb5").words).isNotIn(listOf(CoachR.array.hoot_new_from_you, CoachR.array.hoot_new_from_them))
        // It is news once, and not for the rest of the game.
        assertThat(seen("e4 e5 Nf3 h6 a3").words).isNotIn(listOf(CoachR.array.hoot_new_from_you, CoachR.array.hoot_new_from_them))
    }

    private fun lore(games: List<Game> = emptyList()) = Lore(OpeningNames.instance::at, Variations.load(), OwnOpenings(games.map { Side.WHITE to it }))

    @Test
    fun `he waits patiently, and in the end he yawns`() {
        val ui = TestGames.ui(after(4), mode(Coaching.LIVELY))
        assertThat(whileWaiting(ui, 0)).isNull()
        assertThat(whileWaiting(ui, 1)!!.words).isEqualTo(CoachR.array.hoot_waiting)
        assertThat(whileWaiting(ui, 2)!!.acts).contains(Mood.YAWNING)
        for (coaching in listOf(Coaching.OFF, Coaching.HINTS)) assertThat(whileWaiting(TestGames.ui(after(4), mode(coaching)), 2)).isNull()
        assertThat(whileWaiting(TestGames.ui(after(4), TestGames.local()), 2)).isNull()
    }

    @Test
    fun `in the better line he feels with every move`() {
        val line = Line(TestGames.opera.positionAt(18), TestGames.opera.moves.drop(18).take(6), null)
        val seen = (1..6).map { variationActs(Variation(line, 18, it)) }
        assertThat(seen.first().first()).isEqualTo(Mood.POINTING)
        assertThat(seen.toSet().size).isAtLeast(4)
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
        val words = (1 until TestGames.opera.plies.size).map { reactionTo(TestGames.ui(after(it), mode(Coaching.HINTS)))!!.words }
        assertThat(words).contains(CoachR.array.hoot_on_call)
        assertThat(words).containsNoneOf(CoachR.array.hoot_their_move, CoachR.array.hoot_your_move, CoachR.array.hoot_well_done, CoachR.array.hoot_own_development)
    }

    @Test
    fun `he sleeps when he is told to, and is not there where he does not belong`() {
        assertThat(reactionTo(TestGames.ui(after(4), mode(Coaching.OFF)))).isEqualTo(react(CoachR.array.hoot_on_call, Mood.ASLEEP))
        assertThat(reactionTo(TestGames.ui(after(4), TestGames.computer.copy(takebacksAllowed = false)))).isNull()
        assertThat(reactionTo(TestGames.ui(after(4), TestGames.local()))).isNull()
    }

    @Test
    fun `a taken back move, a look back and the result have their own faces`() {
        val back = TestGames.game("e4 e5 Nf3").undo()
        assertThat(reactionTo(TestGames.ui(back, mode(Coaching.MISTAKES)))?.words).isEqualTo(CoachR.array.hoot_again)
        assertThat(reactionTo(TestGames.ui(after(12), mode(Coaching.MISTAKES), viewedPly = 3))?.acts).containsExactly(Mood.THINKING)
        assertThat(resultActs(Side.WHITE, Side.WHITE)).contains(Mood.CELEBRATING)
        assertThat(resultActs(Side.BLACK, Side.WHITE)).contains(Mood.COMFORTING)
        assertThat(resultActs(Side.BLACK, Side.WHITE)).doesNotContain(Mood.CELEBRATING)
    }
}
