package com.chessforge.coach

import android.content.res.Resources
import androidx.annotation.ArrayRes
import com.chessforge.analysis.Cause
import com.chessforge.analysis.Idea
import com.chessforge.analysis.MoveReview

/**
 * The teacher's jokes. Which one is told depends on a number that the caller derives from the game and the move, so that
 * a card keeps its joke while it is shown and the next one has another.
 */
class Puns(private val resources: Resources) {

    fun pick(@ArrayRes list: Int, seed: Int): String = resources.getStringArray(list).let { it[seed.mod(it.size)] }

    /** A joke about what [review] found wrong: about the tactic, if it has a name, and otherwise about the kind of mistake. */
    internal fun about(review: MoveReview, seed: Int): String? {
        val cause = review.cause ?: return null
        val idea = when (cause) {
            Cause.ALLOWED_TACTIC, Cause.OVERLOOKED_THREAT -> review.reply.ideas.firstOrNull()
            Cause.MISSED_TACTIC -> review.better.ideas.firstOrNull()
            else -> null
        }
        return pick(idea?.puns ?: cause.puns, seed + review.ply)
    }

    /** About a tactic the player has found. */
    internal fun about(idea: Idea?, seed: Int): String = pick(idea?.puns ?: R.array.coach_pun_praise, seed)
}

/** Null where the idea is too plain for a joke of its own. */
@get:ArrayRes
private val Idea.puns: Int?
    get() = when (this) {
        is Idea.LoosePiece -> null
        is Idea.Fork -> R.array.coach_pun_fork
        is Idea.Pin, is Idea.PinnedDefender -> R.array.coach_pun_pin
        is Idea.Skewer -> R.array.coach_pun_skewer
        is Idea.Discovery, is Idea.DoubleCheck -> R.array.coach_pun_discovery
        is Idea.RemovedDefender -> R.array.coach_pun_removed
        is Idea.TrappedPiece -> R.array.coach_pun_trapped
        is Idea.Promotion -> R.array.coach_pun_promotion
        is Idea.BackRankMate -> R.array.coach_pun_back_rank
        is Idea.SmotheredMate -> R.array.coach_pun_smothered
    }

@get:ArrayRes
private val Cause.puns: Int
    get() = when (this) {
        Cause.ALLOWED_MATE -> R.array.coach_pun_allowed_mate
        Cause.MISSED_MATE -> R.array.coach_pun_missed_mate
        Cause.LEFT_LOOSE -> R.array.coach_pun_loose
        Cause.OVERLOOKED_THREAT -> R.array.coach_pun_threat
        Cause.ALLOWED_TACTIC -> R.array.coach_pun_allowed_tactic
        Cause.MISSED_TACTIC -> R.array.coach_pun_missed_tactic
        Cause.OPENING_CHOICE -> R.array.coach_pun_opening
        Cause.MIDDLEGAME_CHOICE -> R.array.coach_pun_middlegame
        Cause.ENDGAME_CHOICE -> R.array.coach_pun_endgame
    }
