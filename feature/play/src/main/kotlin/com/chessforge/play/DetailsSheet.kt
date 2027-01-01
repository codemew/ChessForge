package com.chessforge.play

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.chessforge.chess.Side
import com.chessforge.design.Art
import com.chessforge.design.Pill
import com.chessforge.design.PrimaryButton
import com.chessforge.design.SecondaryButton
import com.chessforge.game.EndReason
import com.chessforge.game.GameDetails
import com.chessforge.game.GameMode
import com.chessforge.game.GameResult
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

/** What can be said about the end of a game that nobody saw but its players. */
private enum class Ending(val label: Int, val result: GameResult?) {
    WHITE(R.string.play_details_white_won, GameResult(Side.WHITE, EndReason.NOT_TOLD)),
    DRAW(R.string.play_details_drawn, GameResult(null, EndReason.NOT_TOLD)),
    BLACK(R.string.play_details_black_won, GameResult(Side.BLACK, EndReason.NOT_TOLD)),
    NONE(R.string.play_details_no_result, GameResult(null, EndReason.UNFINISHED)),
    GOES_ON(R.string.play_details_going_on, null),
}

/** Asks what a game that was written down is to be called, when it was played, by whom, and, when it is being finished, how it ended. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun DetailsSheet(ui: GameUiState, isFinishing: Boolean, onSave: (GameDetails) -> Unit, onDone: () -> Unit) {
    val mode = ui.mode as? GameMode.Imported ?: return
    var title by rememberSaveable { mutableStateOf(mode.title.orEmpty()) }
    var side by rememberSaveable { mutableStateOf(mode.side) }
    // Nobody has said anything yet, so most likely it is the player's own.
    var isNobodys by rememberSaveable { mutableStateOf(mode.side == null && (mode.whiteName + mode.blackName).isNotBlank()) }
    var white by rememberSaveable { mutableStateOf(mode.whiteName) }
    var black by rememberSaveable { mutableStateOf(mode.blackName) }
    var playedAt by rememberSaveable { mutableLongStateOf(ui.session.record.startedAtMillis) }
    // What the board itself has decided needs nobody to tell it.
    val isDecided = ui.game.isOver && ui.game.canUndo
    var ending by rememberSaveable { mutableStateOf(if (isFinishing) null else Ending.entries.first { it.result?.score == ui.game.result?.score }) }
    var choosesDate by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(onDone, sheetState = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))) {
        Column(
            Modifier.testTag("details").padding(horizontal = 16.dp, vertical = 8.dp).verticalScroll(rememberScrollState()).navigationBarsPadding().imePadding(),
            Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.play_details), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            Words(title, { title = it }, stringResource(R.string.play_details_name), stringResource(R.string.play_details_example))
            Text(stringResource(R.string.play_details_side), style = MaterialTheme.typography.titleSmall)
            Row(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
                for (each in Side.entries) Pill(sideName(each), side == each, { side = each; isNobodys = false }, Modifier.weight(1f))
                Pill(stringResource(R.string.play_details_neither), isNobodys, { side = null; isNobodys = true }, Modifier.weight(1f))
            }
            if (isNobodys) {
                Words(white, { white = it }, stringResource(R.string.play_details_white))
                Words(black, { black = it }, stringResource(R.string.play_details_black))
            } else if (side != null) {
                val isWhite = side == Side.WHITE
                Words(if (isWhite) black else white, { if (isWhite) black = it else white = it }, stringResource(R.string.play_details_opponent))
            }
            val date = DateUtils.formatDateTime(LocalContext.current, playedAt, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_YEAR)
            SecondaryButton(stringResource(R.string.play_details_date, date), { choosesDate = true }, Modifier.fillMaxWidth())
            // While it goes on there is nothing to say about the end.
            if (!isDecided && (isFinishing || ui.game.isOver)) {
                Text(stringResource(R.string.play_details_result), style = MaterialTheme.typography.titleSmall)
                FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
                    for (each in Ending.entries) if (each != Ending.GOES_ON || !isFinishing) Pill(stringResource(each.label), ending == each, { ending = each })
                }
            }
            PrimaryButton(
                stringResource(R.string.play_details_save),
                {
                    // The player's own name is not asked for: everywhere else they are simply "you".
                    fun name(of: Side, written: String) = if (side == of) "" else written.trim()
                    onSave(GameDetails(title.trim(), name(Side.WHITE, white), name(Side.BLACK, black), side, playedAt, if (isDecided) null else ending?.result))
                    onDone()
                },
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                enabled = (side != null || isNobodys) && (isDecided || ending != null),
                art = Art.SCROLL,
            )
        }
    }
    if (choosesDate) DateDialog(playedAt, { playedAt = it }) { choosesDate = false }
}

@Composable
private fun Words(text: String, onChange: (String) -> Unit, label: String, example: String? = null) = OutlinedTextField(
    text, { onChange(it.take(MOST_LETTERS)) }, Modifier.fillMaxWidth(),
    label = { Text(label) }, placeholder = example?.let { { Text(it) } }, singleLine = true,
    shape = MaterialTheme.shapes.small, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
)

private const val MOST_LETTERS = 80

/** The calendar counts in days of Greenwich, the game was played on a day of the player's own. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(before: Long, onChoose: (Long) -> Unit, onDone: () -> Unit) {
    val zone = ZoneId.systemDefault()
    val state = rememberDatePickerState(Instant.ofEpochMilli(before).atZone(zone).toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    DatePickerDialog(
        onDone,
        confirmButton = {
            TextButton({
                state.selectedDateMillis?.let { onChoose(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().atTime(LocalTime.NOON).atZone(zone).toInstant().toEpochMilli()) }
                onDone()
            }) { Text(stringResource(R.string.play_details_date_ok)) }
        },
    ) { DatePicker(state) }
}
