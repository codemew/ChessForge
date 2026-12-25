package com.chessforge.play

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.chessforge.analysis.CoachState
import com.chessforge.chess.Side
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.ComputerStatus
import com.chessforge.game.EndReason
import com.chessforge.game.GameMode
import com.chessforge.game.GameResult

@Composable
fun gameTitle(mode: GameMode): String = when (mode) {
    is GameMode.VersusComputer -> stringResource(R.string.play_title_computer, mode.level.number)
    is GameMode.TwoPlayers -> stringResource(R.string.play_title_two_players, mode.whiteName, mode.blackName)
}

@Composable
fun playerName(mode: GameMode, side: Side): String = when (mode) {
    is GameMode.VersusComputer ->
        if (side == mode.humanSide) stringResource(R.string.play_you) else stringResource(R.string.play_computer_name, mode.level.number)
    is GameMode.TwoPlayers -> if (side == Side.WHITE) mode.whiteName else mode.blackName
}

@Composable
internal fun sideName(side: Side): String =
    stringResource(if (side == Side.WHITE) R.string.play_white else R.string.play_black)

/** One line saying what is happening now. */
@Composable
internal fun statusText(ui: GameUiState): String {
    val game = ui.game
    if (ui.review?.variation != null) return stringResource(R.string.play_review_variation)
    if (ui.coach is CoachState.Warning) return stringResource(R.string.play_status_waiting)
    if (ui.isLookingBack) {
        return if (ui.shownPly == 0) {
            stringResource(R.string.play_status_viewing_start)
        } else {
            stringResource(R.string.play_status_viewing, moveNumber(ui.shownPly, game.start.sideToMove, game.start.fullmoveNumber))
        }
    }
    game.result?.let { return outcomeText(ui.mode, it.winner) }
    val toMove = game.sideToMove
    val check = game.position.isCheck
    return when (val mode = ui.mode) {
        is GameMode.VersusComputer -> when {
            ui.session.computer == ComputerStatus.FAILED -> stringResource(R.string.play_status_engine_stopped)
            toMove != mode.humanSide -> stringResource(R.string.play_status_thinking)
            check -> stringResource(R.string.play_status_your_move_check)
            else -> stringResource(R.string.play_status_your_move)
        }
        is GameMode.TwoPlayers -> {
            val name = if (toMove == Side.WHITE) mode.whiteName else mode.blackName
            stringResource(if (check) R.string.play_status_to_move_check else R.string.play_status_to_move, name)
        }
    }
}

/** Who won, by name. How it happened is left to [resultText]. */
@Composable
private fun outcomeText(mode: GameMode, winner: Side?): String = when {
    winner == null -> stringResource(R.string.play_status_draw)
    mode is GameMode.TwoPlayers -> stringResource(R.string.play_status_player_won, if (winner == Side.WHITE) mode.whiteName else mode.blackName)
    mode is GameMode.VersusComputer && winner == mode.humanSide -> stringResource(R.string.play_status_you_won)
    else -> stringResource(R.string.play_status_computer_won)
}

/** "12. " style position in the game, for example `12…` after Black's twelfth move. */
internal fun moveNumber(ply: Int, firstSide: Side, firstNumber: Int): String {
    val offset = ply - 1 + if (firstSide == Side.WHITE) 0 else 1
    return "${firstNumber + offset / 2}${if (offset % 2 == 0) "." else "…"}"
}

@Composable
fun resultText(result: GameResult): String {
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
    }

@Composable
internal fun coachingText(coaching: Coaching): String = stringResource(
    when (coaching) {
        Coaching.OFF -> R.string.play_coaching_off
        Coaching.HINTS -> R.string.play_coaching_hints
        Coaching.MISTAKES -> R.string.play_coaching_mistakes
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
