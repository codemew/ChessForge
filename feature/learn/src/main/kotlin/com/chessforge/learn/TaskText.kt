package com.chessforge.learn

import android.content.res.Resources
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.knowledge.Step
import com.chessforge.coach.R as CoachR

/** Words for tasks that nobody has written any for: those from the collection and those that are made up. */
internal fun Resources.taskWords(step: Step.Task): String = when {
    step.words.isNotEmpty() -> step.words
    step is Step.Touch -> getString(checkNotNull(step.from?.let(step.position::pieceAt)).type.touch)
    else -> getString(if (step.view == Side.WHITE) R.string.learn_find_white else R.string.learn_find_black)
}

@get:StringRes
private val PieceType.touch: Int
    get() = when (this) {
        PieceType.PAWN -> R.string.learn_touch_pawn
        PieceType.KNIGHT -> R.string.learn_touch_knight
        PieceType.BISHOP -> R.string.learn_touch_bishop
        PieceType.ROOK -> R.string.learn_touch_rook
        PieceType.QUEEN -> R.string.learn_touch_queen
        PieceType.KING -> R.string.learn_touch_king
    }

/** Points out what kind of idea to look for, without saying where. */
internal fun Resources.hint(step: Step.Find): String {
    step.hint?.let { return it }
    val themes = step.problem.themes
    if (themes.any { it.startsWith("mateIn") }) return step.problem.length.let { getQuantityString(R.plurals.learn_hint_mate, it, it) }
    return getString(HINTS.firstOrNull { it.first in themes }?.second ?: R.string.learn_hint_usual)
}

/** The most telling theme first, since most problems have several. */
private val HINTS: List<Pair<String, Int>> = listOf(
    "enPassant" to R.string.learn_hint_en_passant,
    "backRankMate" to R.string.learn_hint_back_rank,
    "fork" to R.string.learn_hint_fork,
    "pin" to R.string.learn_hint_pin,
    "skewer" to R.string.learn_hint_skewer,
    "doubleCheck" to R.string.learn_hint_double_check,
    "discoveredAttack" to R.string.learn_hint_discovery,
    "discoveredCheck" to R.string.learn_hint_discovery,
    "trappedPiece" to R.string.learn_hint_trapped,
    "capturingDefender" to R.string.learn_hint_defender,
    "deflection" to R.string.learn_hint_defender,
    "attraction" to R.string.learn_hint_lure,
    "interference" to R.string.learn_hint_defender,
    "hangingPiece" to R.string.learn_hint_hanging,
    "intermezzo" to R.string.learn_hint_between,
    "clearance" to R.string.learn_hint_clearance,
    "xRayAttack" to R.string.learn_hint_discovery,
    "zugzwang" to R.string.learn_hint_zugzwang,
    "attackingF2F7" to R.string.learn_hint_f7,
    "defensiveMove" to R.string.learn_hint_defence,
    "quietMove" to R.string.learn_hint_quiet,
    "promotion" to R.string.learn_hint_promotion,
    "underPromotion" to R.string.learn_hint_promotion,
    "advancedPawn" to R.string.learn_hint_promotion,
    "sacrifice" to R.string.learn_hint_sacrifice,
    "kingsideAttack" to R.string.learn_hint_king,
    "queensideAttack" to R.string.learn_hint_king,
    "exposedKing" to R.string.learn_hint_king,
    "pawnEndgame" to R.string.learn_hint_pawn_endgame,
    "rookEndgame" to R.string.learn_hint_endgame,
    "queenEndgame" to R.string.learn_hint_endgame,
    "queenRookEndgame" to R.string.learn_hint_endgame,
    "bishopEndgame" to R.string.learn_hint_endgame,
    "knightEndgame" to R.string.learn_hint_endgame,
)

/** A joke that fits what has just been found. */
@get:ArrayRes
internal val Step.Task.puns: Int
    get() {
        val themes = (this as? Step.Find)?.problem?.themes.orEmpty()
        return PUNS.firstOrNull { it.first in themes }?.second ?: CoachR.array.coach_pun_praise
    }

private val PUNS: List<Pair<String, Int>> = listOf(
    "backRankMate" to CoachR.array.coach_pun_back_rank,
    "smotheredMate" to CoachR.array.coach_pun_smothered,
    "fork" to CoachR.array.coach_pun_fork,
    "pin" to CoachR.array.coach_pun_pin,
    "skewer" to CoachR.array.coach_pun_skewer,
    "discoveredAttack" to CoachR.array.coach_pun_discovery,
    "doubleCheck" to CoachR.array.coach_pun_discovery,
    "trappedPiece" to CoachR.array.coach_pun_trapped,
    "capturingDefender" to CoachR.array.coach_pun_removed,
    "promotion" to CoachR.array.coach_pun_promotion,
)
