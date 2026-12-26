package com.chessforge.learn

import android.content.res.Resources
import androidx.annotation.ArrayRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import com.chessforge.board.MoveNotation
import com.chessforge.board.write
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.knowledge.Look
import com.chessforge.knowledge.Step
import com.chessforge.coach.R as CoachR

/** Words for tasks that nobody has written any for: those from the collection and those that are made up. */
internal fun Resources.taskWords(step: Step.Task, notation: MoveNotation = MoveNotation.LETTERS): String = when {
    step.words.isNotEmpty() -> step.words
    step is Step.Touch && step.look != null -> when (val look = checkNotNull(step.look)) {
        Look.Checks -> getString(R.string.learn_look_checks)
        Look.Unprotected -> getString(R.string.learn_look_unprotected)
        is Look.WhereIs -> getString(R.string.learn_look_where, getString(look.piece.label))
        Look.Loose -> getString(R.string.learn_look_loose)
        Look.Forcing -> getString(R.string.learn_look_forcing)
        is Look.Exchange -> getString(R.string.learn_look_exchange, "${look.square}")
        Look.Weak -> getString(R.string.learn_look_weak)
        Look.Idle -> getString(R.string.learn_look_idle)
        is Look.Names -> getString(R.string.learn_look_names, look.squares.joinToString())
        // Written with letters and not with pictures, since reading them is what is asked for.
        is Look.Written -> getString(R.string.learn_look_written, San.format(step.position, look.move))
        Look.Stalemate -> getString(R.string.learn_look_stalemate)
        Look.Castling -> getString(R.string.learn_look_castling)
        is Look.Asleep -> getString(if (look.side == Side.WHITE) R.string.learn_look_asleep_white else R.string.learn_look_asleep_black)
        is Look.Centre -> getString(if (look.side == Side.WHITE) R.string.learn_look_centre_white else R.string.learn_look_centre_black)
        is Look.Chased -> getString(R.string.learn_look_chased, notation.write(San.format(look.before, look.move)))
    }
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

/** Where all the pieces stand, and which one comes next; the first part only until it has been heard. */
internal fun Resources.placeWords(step: Step.Place, placed: Int, hearsAgain: Boolean): String {
    val question = step.pieces.getOrNull(placed)?.let { getString(R.string.learn_place_next, getString(it.label)) }.orEmpty()
    val isTold = placed == 0 || !step.isHeardOnce || hearsAgain
    return if (isTold) "${pieces(step.position, Side.WHITE)} ${pieces(step.position, Side.BLACK)} $question" else question
}

/** The same for somebody who does not see the pieces: where they all are, and what to do. */
internal fun Resources.blindWords(step: Step.Task): String {
    val from = (step as? Step.Touch)?.from
    val task = when {
        from != null -> getString(R.string.learn_blind_touch, getString(checkNotNull(step.position.pieceAt(from)).label), "$from")
        else -> getString(if (step.view == Side.WHITE) R.string.learn_blind_white else R.string.learn_blind_black)
    }
    return "${pieces(step.position, Side.WHITE)} ${pieces(step.position, Side.BLACK)} $task"
}

/** "White: king g1, rooks a1, f1, pawns f2, g2, h2." */
private fun Resources.pieces(position: Position, side: Side): String {
    val own = position.pieces.filterValues { it.side == side }
    val groups = PieceType.entries.sortedByDescending { it.ordinal }.mapNotNull { type ->
        val squares = own.filterValues { it.type == type }.keys.sorted()
        if (squares.isEmpty()) null else getQuantityString(type.men, squares.size, squares.joinToString())
    }
    return getString(if (side == Side.WHITE) R.string.learn_side_white else R.string.learn_side_black, groups.joinToString())
}

@get:PluralsRes
private val PieceType.men: Int
    get() = when (this) {
        PieceType.PAWN -> R.plurals.learn_men_pawn
        PieceType.KNIGHT -> R.plurals.learn_men_knight
        PieceType.BISHOP -> R.plurals.learn_men_bishop
        PieceType.ROOK -> R.plurals.learn_men_rook
        PieceType.QUEEN -> R.plurals.learn_men_queen
        PieceType.KING -> R.plurals.learn_men_king
    }

@get:StringRes
private val Piece.label: Int
    get() = when (this) {
        Piece.WHITE_PAWN -> R.string.learn_man_white_pawn
        Piece.WHITE_KNIGHT -> R.string.learn_man_white_knight
        Piece.WHITE_BISHOP -> R.string.learn_man_white_bishop
        Piece.WHITE_ROOK -> R.string.learn_man_white_rook
        Piece.WHITE_QUEEN -> R.string.learn_man_white_queen
        Piece.WHITE_KING -> R.string.learn_man_white_king
        Piece.BLACK_PAWN -> R.string.learn_man_black_pawn
        Piece.BLACK_KNIGHT -> R.string.learn_man_black_knight
        Piece.BLACK_BISHOP -> R.string.learn_man_black_bishop
        Piece.BLACK_ROOK -> R.string.learn_man_black_rook
        Piece.BLACK_QUEEN -> R.string.learn_man_black_queen
        Piece.BLACK_KING -> R.string.learn_man_black_king
    }

/** "1. e4 e5 2. Nf3", counted from [start] on. */
internal fun MoveNotation.line(start: Position, moves: List<Move>): String {
    var position = start
    val offset = if (start.sideToMove == Side.WHITE) 0 else 1
    return moves.withIndex().joinToString(" ") { (index, move) ->
        val san = write(San.format(position, move))
        position = position.play(move)
        val number = (index + offset) / 2 + 1
        when {
            (index + offset) % 2 == 0 -> "$number.\u00a0$san"
            index == 0 -> "1…\u00a0$san"
            else -> san
        }
    }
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
