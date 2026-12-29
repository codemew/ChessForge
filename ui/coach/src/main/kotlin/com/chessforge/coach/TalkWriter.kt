package com.chessforge.coach

import android.content.res.Resources
import androidx.annotation.ArrayRes
import com.chessforge.analysis.Advice
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.Idea
import com.chessforge.analysis.MoveFact
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.analysis.Strategy
import com.chessforge.analysis.Thought
import com.chessforge.analysis.Tip
import com.chessforge.board.BoardMarks
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.chess.Side
import com.chessforge.design.Meaning
import com.chessforge.engine.Score
import com.chessforge.knowledge.OpeningWords

/**
 * Puts the thoughts the teacher volunteers into words: a title, one or two sentences, and a joke where nothing serious is
 * going on. [writer] provides what is said about moves.
 *
 * @param side the player's.
 * @param seed differs from game to game, so that the jokes do too.
 */
class TalkWriter(private val resources: Resources, private val writer: CoachWriter, private val side: Side, private val seed: Int) {

    private val puns = Puns(resources)

    fun talk(talk: CoachState.Talk): Remark {
        val back = talk.back?.let(::remark)
        val ahead = talk.ahead?.let(::remark) ?: return checkNotNull(back)
        if (back == null) return ahead
        // Two cards in one would be twice as long: the first sentence of each has to do.
        val first = back.groups.flatten()
        return Remark(
            back.title,
            listOf(first.take(1), first.drop(1), ahead.groups.flatten().drop(1)).filter { it.isNotEmpty() },
            ahead.marks,
            if (back.meaning == Meaning.PLAIN || back.meaning == Meaning.GOOD && ahead.meaning != Meaning.PLAIN) ahead.meaning else back.meaning,
            next = ahead.groups.flatten().first(),
            pun = back.pun ?: ahead.pun,
            glance = 1,
        )
    }

    private fun remark(thought: Thought): Remark = when (thought) {
        is Thought.Opening -> opening(thought)
        is Thought.OnYourOwn -> Remark(
            text(R.string.coach_own_title),
            listOf(listOf(text(R.string.coach_own, thought.guide.name), thought.guide.plan(side)), listOf(thought.guide.watch)),
            pun = thought.guide.pun,
        )
        is Thought.WellPlayed -> wellPlayed(thought.review)
        is Thought.Slip -> slip(thought.review, thought.isOpen)
        is Thought.Sound -> sound(thought.review)
        is Thought.TrapAvoided -> Remark(
            text(R.string.coach_trap_avoided_title),
            listOf(listOf(text(R.string.coach_trap_avoided, thought.trap.name)), listOf(thought.trap.tells)),
            meaning = Meaning.GOOD,
            pun = thought.trap.pun,
        )
        is Thought.TrapIdea -> trapIdea(thought)
        is Thought.TrapNear -> Remark(
            text(R.string.coach_trap_near_title),
            listOf(listOf(text(R.string.coach_trap_near, thought.trap.name)), listOf(thought.trap.tells), listOf(thought.trap.avoid)),
            meaning = Meaning.TRAP,
        )
        is Thought.TrapSprung -> Remark(
            text(R.string.coach_trap_sprung_title),
            listOf(listOf(text(R.string.coach_trap_sprung, thought.trap.name)), listOf(thought.trap.tells)),
            meaning = Meaning.GOOD,
            pun = thought.trap.pun,
        )
        is Thought.BeenHere -> Remark(
            text(R.string.coach_been_here_title),
            listOf(listOf(resources.getQuantityString(R.plurals.coach_been_here, thought.times, thought.times, writer.san(thought.advice.position, thought.then)))),
            BoardMarks(arrows = mapOf(thought.then to Mark.DANGER)),
            Meaning.CAREFUL,
        )
        is Thought.Moment -> Remark(
            text(R.string.coach_moment_title),
            listOf(listOf(text(R.string.coach_moment))),
            meaning = Meaning.CAREFUL,
            pun = puns.pick(R.array.coach_pun_moment, seed + ply(thought.advice)),
        )
        is Thought.Nudge -> writer.hint(thought.advice, 1)
        is Thought.Advise -> tip(thought.tip)
        is Thought.Offer -> Remark(
            text(R.string.coach_offer_title, thought.guide.name),
            listOf(listOf(thought.guide.idea, text(R.string.coach_offer))),
            pun = thought.guide.pun,
        )
        is Thought.LessonMove -> lessonMove(thought)
        is Thought.LessonOver -> if (thought.isComplete) {
            Remark(
                text(R.string.coach_lesson_done_title, thought.guide.name),
                listOf(listOf(text(R.string.coach_lesson_done), thought.guide.plan(side)), listOf(thought.guide.watch)),
                meaning = Meaning.LEARNED,
                pun = puns.pick(R.array.coach_pun_learned, seed),
            )
        } else {
            Remark(text(R.string.coach_lesson_left_title, thought.guide.name), listOf(listOf(text(R.string.coach_lesson_left))))
        }
    }

    private fun opening(thought: Thought.Opening): Remark {
        val guide = thought.guide
        val name = OpeningWords.of(resources.configuration.locales[0].language).say(thought.named.name)
        if (guide == null) {
            return Remark(name, listOf(listOf(text(R.string.coach_opening_known))), pun = puns.pick(R.array.coach_pun_book, seed))
        }
        return Remark(name, listOf(listOf(guide.idea, text(R.string.coach_opening_plan, guide.plan(side))), listOf(guide.watch)), pun = guide.pun, glance = 1)
    }

    private fun wellPlayed(review: MoveReview): Remark {
        val move = writer.san(review.position, review.move)
        val mate = (review.betterScore as? Score.Mate)?.moves?.takeIf { it > 0 }
        val facts = MoveFact.of(review.position, review.move, review.previous)
        val wins = mate != null || review.better.haul.points > 0
        return Remark(
            puns.pick(R.array.coach_find_titles, seed + review.ply),
            listOf(listOf(text(if (wins) R.string.coach_find else R.string.coach_find_only, move)) + writer.purpose(review.better, mate, facts, null)),
            meaning = Meaning.GOOD,
            pun = puns.about(review.better.ideas.firstOrNull()?.takeIf { wins && it !is Idea.LoosePiece }, seed + review.ply),
        )
    }

    private fun slip(review: MoveReview, isOpen: Boolean): Remark {
        val cause = checkNotNull(review.cause)
        val groups = if (isOpen) {
            listOf(listOf(text(R.string.coach_better, writer.san(review.position, review.better.moves.first()))) + writer.reasons(review), listOf(text(cause.remedy)))
        } else {
            listOf(writer.hintAt(review, cause).take(1), listOf(text(R.string.coach_slip_more)))
        }
        return Remark(text(R.string.coach_slip_title, writer.san(review.position, review.move)), groups, meaning = Meaning.CAREFUL, pun = puns.about(review, seed))
    }

    private fun sound(review: MoveReview): Remark {
        val move = writer.san(review.position, review.move)
        val mate = (review.playedScore as? Score.Mate)?.moves?.takeIf { it > 0 }
        val reasons = writer.purpose(review.played, mate, MoveFact.of(review.position, review.move, review.previous), null)
        return Remark(
            text(if (review.quality == Quality.BEST) R.string.coach_sound_best_title else R.string.coach_sound_title, move),
            listOf(reasons.ifEmpty { listOf(text(R.string.coach_sound)) }),
            meaning = Meaning.GOOD,
        )
    }

    private fun trapIdea(thought: Thought.TrapIdea): Remark {
        val trap = thought.trap
        val title = text(R.string.coach_trap_idea_title)
        if (!thought.isOpen) return Remark(title, listOf(listOf(text(R.string.coach_trap_idea, trap.name))), meaning = Meaning.TRAP, pun = trap.pun)
        val set = trap.slip - 1
        val play = text(R.string.coach_trap_play, writer.san(trap.positions[set], trap.moves[set]), writer.san(trap.positions[set + 1], trap.moves[set + 1]))
        return Remark(
            trap.name,
            listOf(listOf(play, trap.tells), listOfNotNull(trap.risk)).filter { it.isNotEmpty() },
            BoardMarks(arrows = mapOf(trap.moves[set] to Mark.GOOD)),
            Meaning.TRAP,
        )
    }

    private fun tip(tip: Tip): Remark {
        val words = resources.getStringArray(tip.strategy.words)
        val jokes = words.drop(2)
        val mark = if (tip.strategy in Worries) Mark.DANGER else Mark.FOCUS
        return Remark(words[0], listOf(listOf(words[1])), BoardMarks(tip.squares.associateWith { mark }), pun = jokes[seed.mod(jokes.size)])
    }

    private fun lessonMove(thought: Thought.LessonMove): Remark {
        val guide = thought.guide
        if (thought.isRecall && !thought.isOpen) {
            return Remark(text(R.string.coach_lesson_recall_title, guide.name), listOf(listOf(text(R.string.coach_lesson_recall))), meaning = Meaning.LEARNED)
        }
        val position = guide.positionAt(thought.index)
        val reply = thought.before?.let {
            text(R.string.coach_lesson_reply, writer.san(guide.positionAt(thought.index - 1), guide.moves[thought.index - 1]), it)
        }
        return Remark(
            text(R.string.coach_lesson_title, guide.name, writer.san(position, thought.move)),
            listOfNotNull(listOf(thought.why ?: text(R.string.coach_lesson_no_reason)), reply?.let(::listOf)),
            BoardMarks(arrows = mapOf(thought.move to Mark.GOOD)),
            Meaning.LEARNED,
            glance = 1,
        )
    }

    private fun ply(advice: Advice) = advice.position.fullmoveNumber

    private fun text(id: Int, vararg arguments: Any) = writer.text(id, *arguments)

    private companion object {
        /** Advice about something that may go wrong. */
        val Worries = setOf(
            Strategy.BACK_RANK, Strategy.KING_IN_THE_MIDDLE, Strategy.STOP_THE_PASSED_PAWN, Strategy.EARLY_QUEEN, Strategy.PINNED,
            Strategy.BAD_BISHOP, Strategy.KNIGHT_ON_THE_RIM,
        )
    }
}

/** A title, what to know, and at least one joke. */
@get:ArrayRes
internal val Strategy.words: Int
    get() = when (this) {
        Strategy.BACK_RANK -> R.array.coach_tip_back_rank
        Strategy.CASTLE -> R.array.coach_tip_castle
        Strategy.KING_IN_THE_MIDDLE -> R.array.coach_tip_king_in_the_middle
        Strategy.STOP_THE_PASSED_PAWN -> R.array.coach_tip_stop_the_passed_pawn
        Strategy.PUSH_THE_PASSED_PAWN -> R.array.coach_tip_push_the_passed_pawn
        Strategy.TRADE_WHEN_AHEAD -> R.array.coach_tip_trade_when_ahead
        Strategy.KEEP_PIECES_WHEN_BEHIND -> R.array.coach_tip_keep_pieces_when_behind
        Strategy.KING_JOINS_IN -> R.array.coach_tip_king_joins_in
        Strategy.EARLY_QUEEN -> R.array.coach_tip_early_queen
        Strategy.BRING_OUT_PIECES -> R.array.coach_tip_bring_out_pieces
        Strategy.SAME_PIECE_AGAIN -> R.array.coach_tip_same_piece_again
        Strategy.PINNED -> R.array.coach_tip_pinned
        Strategy.RACE -> R.array.coach_tip_race
        Strategy.OUTPOST -> R.array.coach_tip_outpost
        Strategy.OPEN_FILE -> R.array.coach_tip_open_file
        Strategy.SEVENTH_RANK -> R.array.coach_tip_seventh_rank
        Strategy.WEAK_PAWN -> R.array.coach_tip_weak_pawn
        Strategy.DOUBLED_PAWNS -> R.array.coach_tip_doubled_pawns
        Strategy.BISHOP_PAIR -> R.array.coach_tip_bishop_pair
        Strategy.BAD_BISHOP -> R.array.coach_tip_bad_bishop
        Strategy.KNIGHT_ON_THE_RIM -> R.array.coach_tip_knight_on_the_rim
        Strategy.PAWNS_POINT -> R.array.coach_tip_pawns_point
        Strategy.OPPOSITE_BISHOPS -> R.array.coach_tip_opposite_bishops
        Strategy.MORE_CENTRE -> R.array.coach_tip_more_centre
    }
