package com.chessforge.play

import com.chessforge.analysis.CoachState
import com.chessforge.analysis.Deed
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
import com.chessforge.design.Mood.YAWNING
import com.chessforge.game.Coaching
import com.chessforge.game.GameMode
import com.chessforge.study.Reaction
import com.chessforge.study.own
import com.chessforge.study.react
import com.chessforge.study.reactionTo
import com.chessforge.study.theirs
import com.chessforge.coach.R as CoachR

/**
 * How he follows a game while he has nothing to teach. There is something for every turn, but it only ever comes from what
 * everybody can see on the board, and from what he thinks of a move of the player that is over. That there is something
 * to find must not be read from his face, unless he says it.
 */
internal fun reactionTo(ui: GameUiState): Reaction? {
    val mode = ui.mode as? GameMode.VersusComputer ?: return null
    if (ui.game.isOver) return null
    if (mode.coaching == Coaching.OFF) return react(CoachR.array.hoot_on_call, ASLEEP).takeIf { ui.canChooseCoaching }
    if (ui.isLookingBack) return react(CoachR.array.hoot_looking_back, THINKING)
    if (ui.game.undone.isNotEmpty()) return react(CoachR.array.hoot_again, CURIOUS, WATCHING)
    val last = ui.game.plies.lastOrNull() ?: return react(CoachR.array.hoot_their_move, WAVING, WATCHING)
    val seen = if (last.before.sideToMove == mode.humanSide) toOwnMove(ui, mode) else toTheirMove(ui, mode)
    // Somebody who only wants to ask is not talked to at every move.
    return if (mode.coaching == Coaching.HINTS && seen.words !in LOUD) seen.copy(words = CoachR.array.hoot_on_call, exactly = null) else seen
}

/** What nobody could keep quiet about. */
private val LOUD = listOf(Deed.PROMOTION, Deed.UNDERPROMOTION, Deed.DOUBLE_CHECK, Deed.CHECK, Deed.EN_PASSANT, Deed.CASTLING, Deed.QUEENS_OFF, Deed.CAPTURE, Deed.TRADE, Deed.SNATCH, Deed.RECAPTURE)
    .flatMap { listOfNotNull(it.own.words, it.theirs?.words) }.toSet()

/** Moves that come before anything else there is to say. */
private val GRAND = setOf(Deed.PROMOTION, Deed.UNDERPROMOTION, Deed.DOUBLE_CHECK, Deed.EN_PASSANT, Deed.OFFER)

private fun toOwnMove(ui: GameUiState, mode: GameMode.VersusComputer): Reaction {
    val plies = ui.game.plies
    val last = plies.last()
    val quality = ui.judged?.takeIf { it.ply == plies.size && it.move == last.move }?.quality
    // Who only wants to be stopped at mistakes is not told about small slips, and not praised for them either.
    val isAtFault = quality != null && quality > if (mode.coaching >= Coaching.LIVELY) Quality.GOOD else Quality.INACCURACY
    val isSound = quality != null && quality <= Quality.GOOD
    // Before he can say more about it, he keeps to himself what the player may not have noticed.
    val deed = Deed.of(plies).firstOrNull { !it.isTelling || isSound || isAtFault }
    val time = last.thinkTimeMillis
    return when {
        isAtFault -> reactionTo(deed, quality)
        deed != null && deed in GRAND -> deed.own
        else -> opening(ui, isOwn = true)
            ?: milestoneAt(plies, mode.humanSide, ui.verdicts)?.reaction
            ?: react(CoachR.array.hoot_slow, THINKING, if (isSound) PROUD else WATCHING).takeIf { time != null && time > SLOW_MILLIS }
            ?: (if (isSound) reactionTo(deed, quality) else deed?.own)
            ?: react(CoachR.array.hoot_fast, SHOCKED, WATCHING).takeIf { time != null && time < FAST_MILLIS && plies.size > OPENING_PLIES }
            ?: react(CoachR.array.hoot_your_move, if (plies.size % 4 < 2) SPEAKING else CURIOUS, THINKING)
    }
}

private fun toTheirMove(ui: GameUiState, mode: GameMode.VersusComputer): Reaction {
    val plies = ui.game.plies
    val deed = Deed.of(plies).firstNotNullOfOrNull { deed -> deed.theirs?.let { deed to it } }
    if (deed != null && (deed.first in GRAND || deed.first == Deed.CHECK)) return deed.second
    return opening(ui, isOwn = false)
        ?: milestoneAt(plies, mode.humanSide, ui.verdicts)?.reaction
        ?: deed?.second
        ?: react(CoachR.array.hoot_their_move, *CALM[(ui.punSeed + plies.size / 2).mod(CALM.size)].toTypedArray())
}

/** A variation with a name, or a way the player has not gone before. */
private fun opening(ui: GameUiState, isOwn: Boolean): Reaction? {
    val noticed = ui.noticed.takeIf { it.plies == ui.game.plies.size } ?: return null
    val entered = noticed.entered
    return when {
        entered != null -> react(CoachR.array.hoot_variation, if (entered.remark == null) SPEAKING else DELIGHTED, WATCHING).copy(name = entered.name, exactly = entered.remark)
        noticed.isNew -> react(if (isOwn) CoachR.array.hoot_new_from_you else CoachR.array.hoot_new_from_them, if (isOwn) DELIGHTED else CURIOUS, if (isOwn) WATCHING else THINKING)
        else -> null
    }
}

/**
 * Whether he is heard with a word in passing, and not only seen. At the usual level he has a call for every move of the player's own; about
 * the other side's he only makes himself heard when he cannot help it, or the game would be all owl.
 */
internal fun isHeard(ui: GameUiState, reaction: Reaction, isAboutMove: Boolean): Boolean {
    val mode = ui.mode as? GameMode.VersusComputer ?: return false
    val isOwn = isAboutMove && !ui.isLookingBack && ui.game.plies.lastOrNull()?.before?.sideToMove == mode.humanSide
    return when (mode.coaching) {
        Coaching.OFF, Coaching.HINTS -> false
        Coaching.MISTAKES -> reaction.acts.first().isStrong
        Coaching.LIVELY -> isOwn || reaction.acts.first().isStrong
        Coaching.EVERYTHING -> true
    }
}

/** What he does while the player thinks, [steps] being how long already. Null as long as it is no time to speak of. */
internal fun whileWaiting(ui: GameUiState, steps: Int): Reaction? = when {
    steps == 0 || !ui.boardIsPlayable || !ui.hasCoach || (ui.mode as? GameMode.VersusComputer)?.coaching == Coaching.HINTS -> null
    steps == 1 -> react(CoachR.array.hoot_waiting, SPEAKING, WATCHING)
    else -> react(CoachR.array.hoot_waiting_long, YAWNING, WATCHING)
}

/** After so many seconds of thinking he says something kind, and after so many he can no longer hold back a yawn. */
internal val PATIENCE_SECONDS = listOf(60, 240)

/** For moves about which there is nothing to say. */
private val CALM = listOf(listOf(CURIOUS, WATCHING), listOf(SPEAKING, WATCHING), listOf(THINKING, WATCHING), listOf(SPEAKING, CURIOUS))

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

/** The better line, move by move. It is all in the open here, so he can feel for whoever makes it. */
internal fun variationActs(variation: Variation): List<Mood> {
    val deeds = Deed.of(variation.line.positions.first(), variation.line.moves.take(variation.shown))
    return when {
        variation.shown == 1 -> listOf(POINTING, deeds.firstOrNull()?.own?.acts?.first() ?: SPEAKING)
        variation.shown % 2 == 1 -> deeds.firstOrNull()?.own?.acts ?: listOf(SPEAKING, WATCHING)
        else -> deeds.firstNotNullOfOrNull { it.theirs }?.acts ?: listOf(CURIOUS, WATCHING)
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
