package com.chessforge.play

import com.chessforge.analysis.Phase
import com.chessforge.analysis.Quality
import com.chessforge.analysis.material
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.coach.R
import com.chessforge.design.Mood
import com.chessforge.game.Ply
import com.chessforge.study.Reaction
import com.chessforge.study.react

/** Something that shows only in the course of a game, and not in a single move. The rarest first. */
internal enum class Milestone(val reaction: Reaction) {
    /** The player had less material for a while, and no longer has. */
    COMEBACK(react(R.array.hoot_comeback, Mood.CELEBRATING, Mood.PROUD)),

    /** Many good moves in a row. */
    STREAK(react(R.array.hoot_streak, Mood.DELIGHTED, Mood.PROUD)),

    /** The best move right after a mistake. */
    RECOVERED(react(R.array.hoot_recovered, Mood.RELIEVED, Mood.PLEASED)),

    /** The last knight or bishop has left home. */
    ALL_OUT(react(R.array.hoot_all_out, Mood.PLEASED, Mood.PROUD)),
    ENDGAME(react(R.array.hoot_endgame, Mood.THINKING, Mood.SPEAKING)),

    /** The same piece for the third time in a row. */
    FLYER(react(R.array.hoot_flyer, Mood.SKEPTICAL, Mood.LAUGHING)),
}

/**
 * What has been reached with the last of [plies].
 *
 * @param side the player's.
 * @param verdicts how good the player's moves were, by their number. Empty if nobody has watched.
 */
internal fun milestoneAt(plies: List<Ply>, side: Side, verdicts: Map<Int, Quality>): Milestone? {
    val last = plies.lastOrNull() ?: return null
    val isEndgame = Phase.of(last.after) == Phase.ENDGAME && plies.none { Phase.of(it.before) == Phase.ENDGAME }
    if (last.before.sideToMove != side) return Milestone.ENDGAME.takeIf { isEndgame }
    // The player's own moves, the latest first.
    val own = plies.indices.reversed().filter { plies[it].before.sideToMove == side }
    fun quality(back: Int): Quality? = own.getOrNull(back)?.let { verdicts[it + 1] }
    fun lead(back: Int): Int = own.getOrNull(back)?.let { plies[it].after.run { material(side) - material(side.opposite) } } ?: 0
    val soundInARow = own.indices.takeWhile { back -> quality(back).let { it != null && it <= Quality.GOOD } }.size
    return when {
        lead(0) >= 0 && lead(1) <= -2 && lead(2) <= -2 -> Milestone.COMEBACK
        soundInARow in LONG -> Milestone.STREAK
        quality(0) == Quality.BEST && quality(1).let { it != null && it >= Quality.MISTAKE } -> Milestone.RECOVERED
        last.after.minorsAtHome(side) == 0 && last.before.minorsAtHome(side) == 1 && last.after.minors(side) >= 3 -> Milestone.ALL_OUT
        isEndgame -> Milestone.ENDGAME
        isThirdInARow(plies, own) -> Milestone.FLYER
        else -> null
    }
}

private fun isThirdInARow(plies: List<Ply>, own: List<Int>): Boolean {
    fun follows(back: Int): Boolean {
        val later = own.getOrNull(back)?.let(plies::get)?.move ?: return false
        return own.getOrNull(back + 1)?.let(plies::get)?.move?.to == later.from
    }
    val type = plies.last().before.run { pieceAt(plies.last().move.from)?.type }
    // Kings and pawns walk like that in every endgame.
    return type != PieceType.KING && type != PieceType.PAWN && Phase.of(plies.last().before) != Phase.ENDGAME && follows(0) && follows(1) && !follows(2)
}

private fun Position.minors(side: Side) = pieces.count { it.value.side == side && (it.value.type == PieceType.KNIGHT || it.value.type == PieceType.BISHOP) }
private fun Position.minorsAtHome(side: Side) =
    pieces.count { (square, piece) -> piece.side == side && (piece.type == PieceType.KNIGHT || piece.type == PieceType.BISHOP) && square.rank == if (side == Side.WHITE) 0 else 7 }

/** So many good moves in a row are worth a word. Praise at every turn would soon be worth nothing. */
private val LONG = setOf(6, 12, 24, 48)
