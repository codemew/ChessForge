package com.chessforge.play

import androidx.annotation.ArrayRes
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.analysis.Thought
import com.chessforge.chess.Side
import com.chessforge.design.Mood
import com.chessforge.design.Mood.ALERT
import com.chessforge.design.Mood.ASLEEP
import com.chessforge.design.Mood.CELEBRATING
import com.chessforge.design.Mood.COMFORTING
import com.chessforge.design.Mood.CURIOUS
import com.chessforge.design.Mood.DELIGHTED
import com.chessforge.design.Mood.PLEASED
import com.chessforge.design.Mood.POINTING
import com.chessforge.design.Mood.PROUD
import com.chessforge.design.Mood.SAD
import com.chessforge.design.Mood.SHOCKED
import com.chessforge.design.Mood.SNEAKY
import com.chessforge.design.Mood.SPEAKING
import com.chessforge.design.Mood.THINKING
import com.chessforge.design.Mood.WATCHING
import com.chessforge.design.Mood.WAVING
import com.chessforge.design.Mood.WINCING
import com.chessforge.design.Mood.WORRIED
import com.chessforge.game.Coaching
import com.chessforge.game.GameMode
import com.chessforge.game.Ply
import com.chessforge.coach.R as CoachR

/** What Professor Hoot feels, one after the other, and a list to pick his words from. */
internal data class Reaction(val acts: List<Mood>, @ArrayRes val words: Int? = null)

/**
 * How he follows a game while he has nothing to teach. There is something for every turn, but it only ever comes from what
 * everybody can see on the board, and from what he thinks of a move of the player that is over. That there is something
 * to find must not be read from his face, unless he says it.
 */
internal fun reactionTo(ui: GameUiState): Reaction? {
    val mode = ui.mode as? GameMode.VersusComputer ?: return null
    if (ui.game.isOver) return null
    if (mode.coaching == Coaching.OFF) return Reaction(listOf(ASLEEP)).takeIf { ui.canChooseCoaching }
    if (ui.isLookingBack) return Reaction(listOf(THINKING), CoachR.array.coach_quip_looking_back)
    if (ui.game.undone.isNotEmpty()) return Reaction(listOf(CURIOUS, WATCHING), CoachR.array.coach_quip_again)
    val last = ui.game.plies.lastOrNull() ?: return Reaction(listOf(WAVING, WATCHING), CoachR.array.coach_quip_their_move)
    val seen = if (last.before.sideToMove == mode.humanSide) toOwnMove(ui, last, mode.coaching) else toTheirMove(ui, last)
    // Somebody who only wants to ask is not talked to at every move.
    return if (mode.coaching == Coaching.HINTS && seen.words in ORDINARY) seen.copy(words = CoachR.array.coach_quip_on_call) else seen
}

private val ORDINARY = setOf(CoachR.array.coach_quip_their_move, CoachR.array.coach_quip_your_move, CoachR.array.coach_quip_fast, CoachR.array.coach_quip_slow)

private fun toOwnMove(ui: GameUiState, last: Ply, coaching: Coaching): Reaction {
    val move = last.move
    val judged = ui.judged?.takeIf { it.ply == ui.game.plies.size && it.move == move }?.quality
    val time = last.thinkTimeMillis
    // What happened on the board can be seen at once, and what he thinks of it a moment later.
    val event = when {
        move.promotion != null -> Reaction(listOf(CELEBRATING, PROUD), CoachR.array.coach_quip_you_promote)
        ui.game.position.isCheck -> Reaction(listOf(ALERT, WATCHING), CoachR.array.coach_quip_you_check)
        isCastling(last) -> Reaction(listOf(SPEAKING, WATCHING), CoachR.array.coach_quip_you_castle)
        last.before.isCapture(move) -> Reaction(listOf(CURIOUS, WATCHING), CoachR.array.coach_quip_you_capture)
        else -> null
    }
    return when {
        judged != null && judged >= Quality.MISTAKE -> Reaction(listOf(WORRIED, WATCHING), CoachR.array.coach_quip_stood_by_it)
        judged == Quality.INACCURACY -> if (coaching >= Coaching.LIVELY) Reaction(listOf(WINCING, CURIOUS), CoachR.array.coach_quip_not_quite) else event ?: plain(ui)
        time != null && time > SLOW_MILLIS -> Reaction(listOf(if (judged != null) PROUD else THINKING, WATCHING), CoachR.array.coach_quip_slow)
        judged != null -> Reaction(listOf(if (judged == Quality.BEST && event != null) DELIGHTED else PLEASED, WATCHING), event?.words ?: CoachR.array.coach_quip_well_done)
        event != null -> event
        time != null && time < FAST_MILLIS && ui.game.plies.size > OPENING_PLIES -> Reaction(listOf(SHOCKED, WATCHING), CoachR.array.coach_quip_fast)
        else -> plain(ui)
    }
}

private fun plain(ui: GameUiState) = Reaction(listOf(if (ui.game.plies.size % 4 < 2) SPEAKING else CURIOUS, THINKING), CoachR.array.coach_quip_your_move)

private fun toTheirMove(ui: GameUiState, last: Ply): Reaction {
    val move = last.move
    val answered = ui.game.plies.getOrNull(ui.game.plies.size - 2)
    return when {
        ui.game.position.isCheck -> Reaction(listOf(SHOCKED, WORRIED), CoachR.array.coach_quip_they_check)
        move.promotion != null -> Reaction(listOf(SHOCKED, COMFORTING), CoachR.array.coach_quip_they_promote)
        // Taking back is no surprise.
        last.before.isCapture(move) && answered != null && answered.move.to == move.to && answered.before.isCapture(answered.move) ->
            Reaction(listOf(ALERT, WATCHING), CoachR.array.coach_quip_trade)
        last.before.isCapture(move) -> Reaction(listOf(WINCING, CURIOUS), CoachR.array.coach_quip_they_capture)
        isCastling(last) -> Reaction(listOf(CURIOUS, WATCHING), CoachR.array.coach_quip_they_castle)
        else -> Reaction(CALM[(ui.punSeed + ui.game.plies.size / 2).mod(CALM.size)], CoachR.array.coach_quip_their_move)
    }
}

/** For moves about which there is nothing to say. */
private val CALM = listOf(listOf(CURIOUS, WATCHING), listOf(SPEAKING, WATCHING), listOf(THINKING, WATCHING), listOf(SPEAKING, CURIOUS))

private fun isCastling(ply: Ply) = ply.before.isCastling(ply.move)

private const val SLOW_MILLIS = 60_000L
private const val FAST_MILLIS = 1_200L

/** Nobody has to think long about the first moves. */
private const val OPENING_PLIES = 14

/** What he feels about something he says. Null for what its meaning already tells. */
internal val CoachState.acts: List<Mood>?
    get() = when (this) {
        CoachState.Silent -> null
        CoachState.Thinking -> listOf(THINKING)
        CoachState.Failed -> listOf(SAD)
        is CoachState.Hint -> hintActs(step)
        is CoachState.Warning -> when (step) {
            1 -> if (trap != null) listOf(SNEAKY, WORRIED) else if (review.quality == Quality.BLUNDER) listOf(SHOCKED, WORRIED) else listOf(WORRIED)
            2 -> listOf(POINTING)
            else -> listOf(COMFORTING, POINTING)
        }
        is CoachState.Talk -> (back?.acts.orEmpty() + ahead?.acts.orEmpty()).ifEmpty { null }
    }

internal fun hintActs(step: Int): List<Mood> = when (step) {
    1 -> listOf(CURIOUS)
    2 -> listOf(POINTING)
    else -> listOf(SPEAKING, POINTING)
}

private val Thought.acts: List<Mood>
    get() = when (this) {
        is Thought.Opening -> listOf(PLEASED, WATCHING)
        is Thought.OnYourOwn -> listOf(WAVING, WATCHING)
        is Thought.WellPlayed -> listOf(DELIGHTED, PROUD)
        is Thought.Slip -> if (isOpen) listOf(POINTING) else listOf(WINCING, COMFORTING)
        is Thought.Sound -> listOf(PLEASED)
        is Thought.TrapAvoided -> listOf(DELIGHTED, PROUD)
        is Thought.TrapIdea -> if (isOpen) listOf(SNEAKY, POINTING) else listOf(SNEAKY)
        is Thought.TrapNear -> listOf(ALERT, WORRIED)
        is Thought.TrapSprung -> listOf(CELEBRATING, SNEAKY)
        is Thought.Moment -> listOf(ALERT, CURIOUS)
        is Thought.BeenHere -> listOf(SHOCKED, THINKING)
        is Thought.Nudge -> listOf(CURIOUS)
        is Thought.Advise -> listOf(SPEAKING, WATCHING)
        is Thought.Offer -> listOf(WAVING, CURIOUS)
        is Thought.LessonMove -> if (isRecall && !isOpen) listOf(CURIOUS, THINKING) else listOf(POINTING)
        is Thought.LessonOver -> if (isComplete) listOf(CELEBRATING, PROUD) else listOf(CURIOUS, WATCHING)
    }

/** How he takes a move when the game is gone over again, where nothing has to be kept back. */
internal fun reviewActs(judged: MoveReview, side: Side?): List<Mood> {
    // Somebody else's mistake was a chance.
    if (side != null && judged.position.sideToMove != side) return if (judged.quality >= Quality.MISTAKE) listOf(SNEAKY, POINTING) else listOf(WATCHING)
    return when (judged.quality) {
        Quality.BEST -> listOf(PLEASED, WATCHING)
        Quality.GOOD -> listOf(WATCHING)
        Quality.INACCURACY -> listOf(CURIOUS)
        Quality.MISTAKE -> listOf(WINCING, COMFORTING)
        Quality.BLUNDER -> listOf(SHOCKED, COMFORTING)
    }
}

internal fun overviewActs(found: GameReview, isWorking: Boolean, isClean: Boolean): List<Mood> = when {
    isWorking || !found.isComplete -> listOf(THINKING)
    isClean -> listOf(CELEBRATING, PROUD)
    else -> listOf(SPEAKING, POINTING)
}

/** The end of the game, for a player with a teacher. */
internal fun resultActs(winner: Side?, human: Side): List<Mood> = when (winner) {
    null -> listOf(PLEASED, SPEAKING)
    human -> listOf(CELEBRATING)
    else -> listOf(SAD, COMFORTING)
}

/** How he looks at each amount of talking that can be chosen. */
internal val Coaching.acts: List<Mood>
    get() = when (this) {
        Coaching.OFF -> listOf(ASLEEP)
        Coaching.HINTS -> listOf(WATCHING)
        Coaching.MISTAKES -> listOf(ALERT, WATCHING)
        Coaching.LIVELY -> listOf(PLEASED, SPEAKING)
        Coaching.EVERYTHING -> listOf(DELIGHTED, SPEAKING)
    }
