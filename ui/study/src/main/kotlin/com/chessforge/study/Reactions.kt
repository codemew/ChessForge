package com.chessforge.study

import android.content.res.Resources
import androidx.annotation.ArrayRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import com.chessforge.analysis.Deed
import com.chessforge.analysis.Quality
import com.chessforge.coach.Phrasebook
import com.chessforge.coach.R
import com.chessforge.design.Mood
import com.chessforge.design.Mood.ALERT
import com.chessforge.design.Mood.BREATHLESS
import com.chessforge.design.Mood.CELEBRATING
import com.chessforge.design.Mood.COMFORTING
import com.chessforge.design.Mood.CURIOUS
import com.chessforge.design.Mood.DELIGHTED
import com.chessforge.design.Mood.GLEEFUL
import com.chessforge.design.Mood.LAUGHING
import com.chessforge.design.Mood.PLEASED
import com.chessforge.design.Mood.PROUD
import com.chessforge.design.Mood.RELIEVED
import com.chessforge.design.Mood.SAD
import com.chessforge.design.Mood.SHOCKED
import com.chessforge.design.Mood.SKEPTICAL
import com.chessforge.design.Mood.SPEAKING
import com.chessforge.design.Mood.THINKING
import com.chessforge.design.Mood.WATCHING
import com.chessforge.design.Mood.WAVING
import com.chessforge.design.Mood.WINCING
import com.chessforge.design.Mood.WORRIED
import com.chessforge.study.R as StudyR

/**
 * What Professor Hoot feels, one after the other, and a list to pick his words from.
 *
 * @property name goes into the words where they have room for one, and [exactly] is said instead of anything from the list.
 */
data class Reaction(val acts: List<Mood>, @ArrayRes val words: Int, val name: String? = null, val exactly: String? = null)

/** How he takes a move of this kind by the player, as long as nothing is known against it. His words do not say whether it was good. */
val Deed.own: Reaction
    get() = when (this) {
        Deed.UNDERPROMOTION -> react(R.array.hoot_own_underpromotion, SHOCKED, LAUGHING)
        Deed.PROMOTION -> react(R.array.hoot_own_promotion, CELEBRATING, PROUD)
        Deed.DOUBLE_CHECK -> react(R.array.hoot_own_double_check, SHOCKED, GLEEFUL)
        Deed.EN_PASSANT -> react(R.array.hoot_own_en_passant, LAUGHING, WATCHING)
        Deed.CASTLING -> react(R.array.hoot_own_castling, SPEAKING, WATCHING)
        Deed.OFFER -> react(R.array.hoot_own_offer, BREATHLESS, DELIGHTED)
        Deed.FORK -> react(R.array.hoot_own_fork, GLEEFUL, WATCHING)
        Deed.CHECK -> react(R.array.hoot_own_check, ALERT, WATCHING)
        Deed.QUEENS_OFF -> react(R.array.hoot_own_queens_off, WAVING, WATCHING)
        Deed.RECAPTURE -> react(R.array.hoot_own_recapture, SPEAKING, WATCHING)
        Deed.SNATCH -> react(R.array.hoot_own_snatch, GLEEFUL, CURIOUS)
        Deed.TRADE -> react(R.array.hoot_own_trade, CURIOUS, WATCHING)
        Deed.CAPTURE -> react(R.array.hoot_own_capture, CURIOUS, WATCHING)
        Deed.ALMOST_A_QUEEN -> react(R.array.hoot_own_almost_a_queen, BREATHLESS, WATCHING)
        Deed.OUT_OF_CHECK -> react(R.array.hoot_own_out_of_check, RELIEVED, WATCHING)
        Deed.ESCAPE -> react(R.array.hoot_own_escape, RELIEVED, WATCHING)
        Deed.ATTACK -> react(R.array.hoot_own_attack, GLEEFUL, THINKING)
        Deed.SEVENTH_RANK -> react(R.array.hoot_own_seventh_rank, PROUD, WATCHING)
        Deed.OUTPOST -> react(R.array.hoot_own_outpost, PROUD, WATCHING)
        Deed.KING_JOINS_IN -> react(R.array.hoot_own_king_joins_in, WAVING, WATCHING)
        Deed.KING_WALK -> react(R.array.hoot_own_king_walk, SKEPTICAL, WATCHING)
        Deed.EARLY_QUEEN -> react(R.array.hoot_own_early_queen, SKEPTICAL, WATCHING)
        Deed.FIANCHETTO -> react(R.array.hoot_own_fianchetto, SPEAKING, PLEASED)
        Deed.DEVELOPMENT -> react(R.array.hoot_own_development, WAVING, WATCHING)
        Deed.KNIGHT_ON_THE_RIM -> react(R.array.hoot_own_knight_on_the_rim, SKEPTICAL, CURIOUS)
        Deed.PAWN_MARCH -> react(R.array.hoot_own_pawn_march, CURIOUS, WATCHING)
        Deed.CENTRE -> react(R.array.hoot_own_centre, SPEAKING, WATCHING)
        Deed.OPEN_FILE -> react(R.array.hoot_own_open_file, PLEASED, WATCHING)
        Deed.SAME_PIECE -> react(R.array.hoot_own_same_piece, SKEPTICAL, WATCHING)
        Deed.RETREAT -> react(R.array.hoot_own_retreat, CURIOUS, THINKING)
    }

/** How he takes such a move by the other side. Null where a word about it would be a hint: then he behaves as after any other move. */
val Deed.theirs: Reaction?
    get() = when (this) {
        Deed.UNDERPROMOTION -> react(R.array.hoot_their_underpromotion, SHOCKED, CURIOUS)
        Deed.PROMOTION -> react(R.array.hoot_their_promotion, SHOCKED, COMFORTING)
        Deed.DOUBLE_CHECK -> react(R.array.hoot_their_double_check, SHOCKED, WORRIED)
        Deed.EN_PASSANT -> react(R.array.hoot_their_en_passant, WINCING, LAUGHING)
        Deed.CASTLING -> react(R.array.hoot_their_castling, CURIOUS, WATCHING)
        Deed.CHECK -> react(R.array.hoot_their_check, ALERT, WORRIED)
        Deed.QUEENS_OFF -> react(R.array.hoot_their_queens_off, WAVING, WATCHING)
        Deed.RECAPTURE -> react(R.array.hoot_their_recapture, ALERT, WATCHING)
        Deed.SNATCH, Deed.TRADE, Deed.CAPTURE -> react(R.array.hoot_their_capture, WINCING, CURIOUS)
        Deed.ALMOST_A_QUEEN -> react(R.array.hoot_their_almost_a_queen, BREATHLESS, WORRIED)
        Deed.OUT_OF_CHECK -> react(R.array.hoot_their_out_of_check, CURIOUS, WATCHING)
        Deed.KING_JOINS_IN -> react(R.array.hoot_their_king_joins_in, CURIOUS, WATCHING)
        Deed.KING_WALK -> react(R.array.hoot_their_king_walk, SKEPTICAL, CURIOUS)
        Deed.FIANCHETTO -> react(R.array.hoot_their_fianchetto, SPEAKING, WATCHING)
        Deed.DEVELOPMENT -> react(R.array.hoot_their_development, SPEAKING, CURIOUS)
        Deed.PAWN_MARCH -> react(R.array.hoot_their_pawn_march, CURIOUS, THINKING)
        Deed.CENTRE -> react(R.array.hoot_their_centre, SPEAKING, WATCHING)
        Deed.SAME_PIECE -> react(R.array.hoot_their_same_piece, SKEPTICAL, WATCHING)
        Deed.RETREAT -> react(R.array.hoot_their_retreat, CURIOUS, THINKING)
        // That something hangs, is attacked or has just got away is for the player to see.
        Deed.OFFER, Deed.FORK, Deed.ATTACK, Deed.ESCAPE, Deed.SEVENTH_RANK, Deed.OUTPOST, Deed.EARLY_QUEEN, Deed.KNIGHT_ON_THE_RIM, Deed.OPEN_FILE -> null
    }

/** Moves he is proud of when they are the best there is. A fork is rarer, and he cannot hide his delight. */
private val PROUD_OF = setOf(Deed.CHECK, Deed.SNATCH, Deed.ATTACK, Deed.ESCAPE, Deed.OUTPOST, Deed.SEVENTH_RANK)

/** How he takes a move of the player that has been judged. [deed] is null where nothing was special about it. */
fun reactionTo(deed: Deed?, quality: Quality): Reaction = when {
    quality >= Quality.MISTAKE -> when (deed?.temper) {
        Temper.BOLD -> react(R.array.hoot_stand_bold, BREATHLESS, WORRIED)
        Temper.GREEDY -> react(R.array.hoot_stand_greedy, WORRIED, SKEPTICAL)
        Temper.CAREFUL -> react(R.array.hoot_stand_careful, SAD, COMFORTING)
        else -> react(R.array.hoot_stand, WORRIED, WATCHING)
    }
    quality == Quality.INACCURACY -> when (deed?.temper) {
        Temper.BOLD -> react(R.array.hoot_unsure_bold, WINCING, PLEASED)
        Temper.GREEDY -> react(R.array.hoot_unsure_greedy, SKEPTICAL, CURIOUS)
        Temper.CAREFUL -> react(R.array.hoot_unsure_careful, CURIOUS, SPEAKING)
        Temper.BUILDING -> react(R.array.hoot_unsure_building, SKEPTICAL, SPEAKING)
        null -> react(R.array.hoot_unsure, WINCING, CURIOUS)
    }
    deed == null -> react(R.array.hoot_well_done, PLEASED, WATCHING)
    quality == Quality.BEST && deed == Deed.FORK -> deed.own.copy(acts = listOf(GLEEFUL, DELIGHTED))
    quality == Quality.BEST && deed in PROUD_OF -> deed.own.copy(acts = listOf(deed.own.acts.first(), PROUD))
    else -> deed.own
}

/** What drives somebody who makes such a move. */
private enum class Temper { BOLD, GREEDY, CAREFUL, BUILDING }

private val Deed.temper: Temper?
    get() = when (this) {
        Deed.OFFER, Deed.FORK, Deed.CHECK, Deed.DOUBLE_CHECK, Deed.ATTACK, Deed.PAWN_MARCH, Deed.KING_WALK, Deed.EARLY_QUEEN, Deed.PROMOTION, Deed.UNDERPROMOTION, Deed.ALMOST_A_QUEEN -> Temper.BOLD
        Deed.SNATCH, Deed.CAPTURE, Deed.TRADE, Deed.RECAPTURE, Deed.EN_PASSANT, Deed.QUEENS_OFF -> Temper.GREEDY
        Deed.ESCAPE, Deed.OUT_OF_CHECK, Deed.RETREAT, Deed.CASTLING -> Temper.CAREFUL
        Deed.CENTRE, Deed.DEVELOPMENT, Deed.FIANCHETTO, Deed.OPEN_FILE, Deed.OUTPOST, Deed.SEVENTH_RANK, Deed.KING_JOINS_IN -> Temper.BUILDING
        Deed.SAME_PIECE, Deed.KNIGHT_ON_THE_RIM -> null
    }

/** His words for a reaction, which stay the same as long as the [turn] does. */
fun Phrasebook.say(resources: Resources, reaction: Reaction, turn: Int): String =
    reaction.exactly ?: pick(resources, reaction.words, turn).let { if (reaction.name == null) it else it.format(reaction.name) }

/**
 * What he does while he has nothing to teach. Whoever taps him gets a joke instead. The [turn] is the number of moves, or whatever else
 * stands for the moment. If it [isHeard], he does not only show it; at his own jokes he always laughs aloud.
 */
@Composable
fun asideContent(reaction: Reaction, phrases: Phrasebook, turn: Int, beat: Any? = null, isHeard: Boolean = true): CardContent {
    val resources = LocalResources.current
    var jokes by rememberSaveable(turn) { mutableIntStateOf(0) }
    return CardContent(
        // A joke is no move, so it gets a number no move is likely to have.
        if (jokes > 0) phrases.pick(resources, R.array.hoot_joke, turn = -100 * turn - jokes) else phrases.say(resources, reaction, turn),
        acts = if (jokes > 0) listOf(LAUGHING, WATCHING) else reaction.acts,
        tag = "aside",
        beat = Triple(turn, jokes, beat),
        isAside = true,
        isHeard = isHeard || jokes > 0,
        onPoke = stringResource(StudyR.string.study_joke) to { jokes++ },
    )
}

/** The words with these faces. */
fun react(@ArrayRes words: Int, vararg acts: Mood) = Reaction(acts.toList(), words)
