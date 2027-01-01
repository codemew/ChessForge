package com.chessforge.play

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.chessforge.analysis.CoachState
import com.chessforge.chess.Side
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.ComputerStatus
import com.chessforge.game.EndReason
import com.chessforge.game.GameMode
import com.chessforge.game.GameResult
import com.chessforge.game.Style
import com.chessforge.game.TimeControl

@Composable
fun gameTitle(mode: GameMode): String = when (mode) {
    is GameMode.VersusComputer ->
        if (mode.style == Style.TWIN) stringResource(mode.label) else stringResource(R.string.play_title_computer, stringResource(mode.label), mode.level.number)
    is GameMode.TwoPlayers -> stringResource(R.string.play_title_two_players, playerName(mode, Side.WHITE), playerName(mode, Side.BLACK))
    is GameMode.Imported -> mode.title?.ifBlank { null }
        ?: if (mode.isRecorded && mode.whiteName.isBlank() && mode.blackName.isBlank()) stringResource(R.string.play_record_untitled) else playersOf(mode)
}

/** Who played against whom, in a game from elsewhere. */
@Composable
fun playersOf(mode: GameMode.Imported): String = stringResource(R.string.play_title_imported, playerName(mode, Side.WHITE), playerName(mode, Side.BLACK))

/** What kind of game it is, in two or three words. */
@Composable
fun gameKind(mode: GameMode): String = when (mode) {
    is GameMode.VersusComputer -> {
        val kind = stringResource(if (mode.takebacksAllowed) R.string.play_kind_training else R.string.play_kind_serious)
        if (mode.style == Style.TWIN) kind else stringResource(R.string.play_kind_style, kind, stringResource(mode.style.label))
    }
    is GameMode.TwoPlayers -> mode.timeControl?.let { timeText(it) } ?: stringResource(R.string.play_kind_two_players)
    is GameMode.Imported -> stringResource(if (mode.isRecorded) R.string.play_kind_recorded else R.string.play_kind_imported)
}

@Composable
internal fun timeText(time: TimeControl): String {
    val minutes = pluralStringResource(R.plurals.play_minutes, time.minutes, time.minutes)
    return if (time.increment == 0) minutes else stringResource(R.string.play_minutes_and_seconds, minutes, time.increment)
}

@Composable
fun playerName(mode: GameMode, side: Side): String = when (mode) {
    is GameMode.VersusComputer ->
        if (side == mode.humanSide) stringResource(R.string.play_you) else stringResource(mode.label)
    is GameMode.TwoPlayers -> (if (side == Side.WHITE) mode.whiteName else mode.blackName).let { if (it == side.unnamed) sideName(side) else it }
    is GameMode.Imported -> (if (side == Side.WHITE) mode.whiteName else mode.blackName).ifBlank { if (side == mode.side) stringResource(R.string.play_you) else sideName(side) }
}

/**
 * What a player is called in the storage who has not given a name. It is the word that other programs expect in a PGN file, and the
 * page says it in the language of the moment.
 */
internal val Side.unnamed: String get() = if (this == Side.WHITE) "White" else "Black"

@Composable
internal fun sideName(side: Side): String =
    stringResource(if (side == Side.WHITE) R.string.play_white else R.string.play_black)

/** One line saying what is happening now. */
@Composable
internal fun statusText(ui: GameUiState): String {
    val game = ui.game
    if (ui.review?.variation != null) return stringResource(R.string.play_review_variation)
    val opponent = (ui.mode as? GameMode.VersusComputer)?.let { stringResource(it.label) }.orEmpty()
    if (ui.coach is CoachState.Warning) return stringResource(R.string.play_status_waiting, opponent)
    if (ui.isLookingBack) {
        return if (ui.shownPly == 0) {
            stringResource(R.string.play_status_viewing_start)
        } else {
            stringResource(R.string.play_status_viewing, moveNumber(ui.shownPly, game.start.sideToMove, game.start.fullmoveNumber))
        }
    }
    game.result?.let { return outcomeText(ui.mode, it) }
    val toMove = game.sideToMove
    val check = game.position.isCheck
    return when (val mode = ui.mode) {
        is GameMode.VersusComputer -> when {
            ui.session.computer == ComputerStatus.FAILED -> stringResource(R.string.play_status_engine_stopped)
            toMove != mode.humanSide -> stringResource(R.string.play_status_thinking, opponent)
            check -> stringResource(R.string.play_status_your_move_check)
            else -> stringResource(R.string.play_status_your_move)
        }
        else -> {
            val name = if (mode is GameMode.Imported) sideName(toMove) else playerName(mode, toMove)
            stringResource(if (check) R.string.play_status_to_move_check else R.string.play_status_to_move, name)
        }
    }
}

/** Who won, by name. How it happened is left to [resultText]. */
@Composable
private fun outcomeText(mode: GameMode, result: GameResult): String = when (val winner = result.winner) {
    null -> stringResource(if (result.isDraw) R.string.play_status_draw else R.string.play_status_breaks_off)
    mode.ownSide -> stringResource(R.string.play_status_you_won)
    else -> stringResource(R.string.play_status_player_won, playerName(mode, winner))
}

/** "12. " style position in the game, for example `12…` after Black's twelfth move. */
internal fun moveNumber(ply: Int, firstSide: Side, firstNumber: Int): String {
    val offset = ply - 1 + if (firstSide == Side.WHITE) 0 else 1
    return "${firstNumber + offset / 2}${if (offset % 2 == 0) "." else "…"}"
}

@Composable
fun resultText(result: GameResult): String {
    if (!result.isTold) return stringResource(
        when (result.winner) {
            Side.WHITE -> R.string.play_result_white_only
            Side.BLACK -> R.string.play_result_black_only
            null -> if (result.isDraw) R.string.play_status_draw else R.string.play_status_breaks_off
        },
    )
    if (result.winner == null && result.reason == EndReason.TIME) return stringResource(R.string.play_result_draw_on_time)
    val reason = stringResource(result.reason.label)
    val winner = result.winner ?: return stringResource(R.string.play_result_draw, reason)
    return stringResource(if (winner == Side.WHITE) R.string.play_result_white else R.string.play_result_black, reason)
}

@get:StringRes
private val EndReason.label: Int
    get() = when (this) {
        EndReason.CHECKMATE -> R.string.play_reason_checkmate
        EndReason.RESIGNATION -> R.string.play_reason_resignation
        EndReason.STALEMATE -> R.string.play_reason_stalemate
        EndReason.INSUFFICIENT_MATERIAL -> R.string.play_reason_material
        EndReason.THREEFOLD_REPETITION -> R.string.play_reason_threefold
        EndReason.FIVEFOLD_REPETITION -> R.string.play_reason_fivefold
        EndReason.FIFTY_MOVES -> R.string.play_reason_fifty
        EndReason.SEVENTY_FIVE_MOVES -> R.string.play_reason_seventy_five
        EndReason.AGREEMENT -> R.string.play_reason_agreement
        EndReason.TIME -> R.string.play_reason_time
        EndReason.NOT_TOLD, EndReason.UNFINISHED -> error("There is no reason to tell")
    }

@Composable
internal fun coachingText(coaching: Coaching): String = stringResource(
    when (coaching) {
        Coaching.OFF -> R.string.play_coaching_off
        Coaching.HINTS -> R.string.play_coaching_hints
        Coaching.MISTAKES -> R.string.play_coaching_mistakes
        Coaching.LIVELY -> R.string.play_coaching_lively
        Coaching.EVERYTHING -> R.string.play_coaching_everything
    },
)

/** What to expect from a level. A rating appears only where Stockfish itself provides one. */
@Composable
internal fun levelDescription(level: ComputerLevel): String =
    level.engineElo?.let { stringResource(R.string.play_level_rated, it) } ?: stringResource(
        when (level) {
            ComputerLevel.LEVEL_1 -> R.string.play_level_1
            ComputerLevel.LEVEL_2 -> R.string.play_level_2
            ComputerLevel.LEVEL_3 -> R.string.play_level_3
            ComputerLevel.LEVEL_4 -> R.string.play_level_4
            else -> R.string.play_level_full
        },
    )
