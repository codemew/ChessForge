package com.chessforge.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.chessforge.chess.Side
import com.chessforge.design.ChoiceTile
import com.chessforge.design.ForgeIconButton
import com.chessforge.design.PrimaryButton
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.GameMode
import com.chessforge.game.Seating
import kotlin.math.roundToInt
import com.chessforge.design.R as DesignR

/** Null [side] lets chance decide when the game starts. */
private enum class SideChoice(val side: Side?) { WHITE(Side.WHITE), RANDOM(null), BLACK(Side.BLACK) }

/** @param suggested the level to begin with, or null while there are no results to go by. */
@Composable
fun NewComputerGameScreen(suggested: ComputerLevel?, onStart: (GameMode) -> Unit, onLeave: () -> Unit, modifier: Modifier = Modifier) {
    var level by rememberSaveable { mutableStateOf(suggested ?: ComputerLevel.LEVEL_2) }
    var side by rememberSaveable { mutableStateOf(SideChoice.WHITE) }
    var takebacks by rememberSaveable { mutableStateOf(true) }
    var coaching by rememberSaveable { mutableStateOf(Coaching.MISTAKES) }

    SetupPage(stringResource(R.string.play_home_computer), onLeave, modifier, onStart = {
        onStart(GameMode.VersusComputer(side.side ?: Side.entries.random(), level, takebacks, if (takebacks) coaching else Coaching.OFF))
    }) {
        Section(stringResource(R.string.play_setup_level)) { LevelPicker(level, suggested) { level = it } }
        Section(stringResource(R.string.play_setup_side)) {
            Choices(SideChoice.entries, side, { side = it }) {
                when (it.side) {
                    Side.WHITE -> stringResource(R.string.play_white)
                    Side.BLACK -> stringResource(R.string.play_black)
                    null -> stringResource(R.string.play_setup_random)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().toggleable(takebacks, role = Role.Switch) { takebacks = it }.padding(vertical = 8.dp),
            Arrangement.spacedBy(16.dp),
            Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.play_setup_takebacks), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.play_setup_takebacks_detail),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(takebacks, onCheckedChange = null)
        }
        // A serious game has no coach, so there is nothing to choose.
        if (takebacks) Section(stringResource(R.string.play_setup_coach)) {
            Column(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
                for (option in Coaching.entries) ChoiceTile(coachingText(option), option == coaching, { coaching = option }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun LevelPicker(level: ComputerLevel, suggested: ComputerLevel?, onChange: (ComputerLevel) -> Unit) {
    val levels = ComputerLevel.entries
    val name = stringResource(R.string.play_setup_level_value, level.number)
    val label = stringResource(R.string.play_setup_level)
    Text(name, style = MaterialTheme.typography.headlineSmall)
    Text(levelDescription(level), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    val state = rememberSliderState(level.ordinal.toFloat(), levels.size - 2, 0f..levels.lastIndex.toFloat())
    state.value = level.ordinal.toFloat()
    Slider(
        state,
        onValueChange = { onChange(levels[it.roundToInt()]) },
        modifier = Modifier.semantics {
            contentDescription = label
            stateDescription = name
        },
    )
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        val color = MaterialTheme.colorScheme.onSurfaceVariant
        Text(stringResource(R.string.play_setup_easier), style = MaterialTheme.typography.labelMedium, color = color)
        Text(stringResource(R.string.play_setup_harder), style = MaterialTheme.typography.labelMedium, color = color)
    }
    if (level == suggested) Text(stringResource(R.string.play_setup_suggested), Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyMedium)
}

@Composable
fun NewTwoPlayerGameScreen(onStart: (GameMode) -> Unit, onLeave: () -> Unit, modifier: Modifier = Modifier) {
    val defaultWhite = stringResource(R.string.play_white)
    val defaultBlack = stringResource(R.string.play_black)
    var white by rememberSaveable { mutableStateOf("") }
    var black by rememberSaveable { mutableStateOf("") }
    var seating by rememberSaveable { mutableStateOf(Seating.FIXED) }

    SetupPage(stringResource(R.string.play_home_two), onLeave, modifier, onStart = {
        onStart(GameMode.TwoPlayers(white.trim().ifEmpty { defaultWhite }, black.trim().ifEmpty { defaultBlack }, seating))
    }) {
        NameField(white, stringResource(R.string.play_setup_white_name), defaultWhite, ImeAction.Next) { white = it }
        NameField(black, stringResource(R.string.play_setup_black_name), defaultBlack, ImeAction.Done) { black = it }
        Section(stringResource(R.string.play_setup_seating)) {
            Column(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
                for (option in Seating.entries) {
                    val text = stringResource(
                        when (option) {
                            Seating.FIXED -> R.string.play_setup_fixed
                            Seating.TURNS -> R.string.play_setup_turns
                            Seating.FACE_TO_FACE -> R.string.play_setup_face
                        },
                    )
                    ChoiceTile(text, option == seating, { seating = option }, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun NameField(value: String, label: String, placeholder: String, imeAction: ImeAction, onChange: (String) -> Unit) {
    OutlinedTextField(
        value,
        { onChange(it.take(MAX_NAME_LENGTH)) },
        Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.Words, imeAction = imeAction),
    )
}

private const val MAX_NAME_LENGTH = 40

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Choices(options: List<T>, selected: T, onSelect: (T) -> Unit, label: @Composable (T) -> String) {
    FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        for (option in options) ChoiceTile(label(option), option == selected, { onSelect(option) })
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, Modifier.padding(bottom = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleSmall)
        content()
    }
}

/** A single reading-width column whose start button stays in view while the options scroll. */
@Composable
private fun SetupPage(
    title: String,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
    onStart: () -> Unit,
    options: @Composable () -> Unit,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                ForgeIconButton(DesignR.drawable.ic_arrow_back, stringResource(R.string.play_leave), onLeave)
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Column(Modifier.widthIn(max = 560.dp).padding(horizontal = 24.dp)) {
                    Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(24.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) { options() }
                    Spacer(Modifier.height(24.dp))
                }
            }
            PrimaryButton(
                stringResource(R.string.play_setup_start),
                onStart,
                Modifier.widthIn(max = 560.dp).padding(horizontal = 24.dp, vertical = 12.dp).fillMaxWidth(),
            )
        }
    }
}
