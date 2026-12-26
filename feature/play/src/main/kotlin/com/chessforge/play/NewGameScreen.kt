package com.chessforge.play

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.chessforge.chess.Side
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ChoiceTile
import com.chessforge.design.ForgeBackground
import com.chessforge.design.ForgeCard
import com.chessforge.design.Overline
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.design.forge
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.GameMode
import com.chessforge.game.Seating
import com.chessforge.game.TimeControl

/** Null [side] lets chance decide when the game starts. */
private enum class SideChoice(val side: Side?) { WHITE(Side.WHITE), RANDOM(null), BLACK(Side.BLACK) }

/**
 * @param suggested the level to begin with, or null while there are no results to go by.
 * @param chosen the opponent that was picked before coming here.
 * @param usual how much the coach said in the last game.
 */
@Composable
fun NewComputerGameScreen(
    suggested: ComputerLevel?,
    onStart: (GameMode) -> Unit,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
    chosen: ComputerLevel? = null,
    usual: Coaching = Coaching.LIVELY,
) {
    var level by rememberSaveable { mutableStateOf(chosen ?: suggested ?: ComputerLevel.LEVEL_2) }
    var side by rememberSaveable { mutableStateOf(SideChoice.WHITE) }
    var takebacks by rememberSaveable { mutableStateOf(true) }
    var coaching by rememberSaveable { mutableStateOf(usual) }
    val opponent = level.opponent

    SetupPage(
        stringResource(R.string.play_setup_opponent),
        stringResource(R.string.play_setup_play, stringResource(opponent.label)),
        opponent.art,
        onLeave,
        modifier,
        onStart = {
            onStart(GameMode.VersusComputer(side.side ?: Side.entries.random(), level, takebacks, if (takebacks) coaching else Coaching.OFF))
        },
    ) {
        OpponentPicker(opponent, suggested) { level = it.level }
        Section(stringResource(R.string.play_setup_side)) {
            Choices(SideChoice.entries, side, { side = it }) {
                when (it.side) {
                    Side.WHITE -> stringResource(R.string.play_white)
                    Side.BLACK -> stringResource(R.string.play_black)
                    null -> stringResource(R.string.play_setup_random)
                }
            }
        }
        ForgeCard(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().toggleable(takebacks, role = Role.Switch) { takebacks = it }.padding(14.dp),
                Arrangement.spacedBy(14.dp),
                Alignment.CenterVertically,
            ) {
                ArtImage(Art.BACK, 34.dp)
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.play_setup_takebacks), style = MaterialTheme.typography.titleSmall)
                    Quiet(stringResource(R.string.play_setup_takebacks_detail))
                }
                Switch(takebacks, onCheckedChange = null)
            }
        }
        // A serious game has no coach, so there is nothing to choose.
        if (takebacks) Section(stringResource(R.string.play_teacher)) {
            CoachingChoice(coaching) { coaching = it }
        }
    }
}

/** How much the teacher says, from nothing to something for every move. */
@Composable
internal fun CoachingChoice(coaching: Coaching, onChange: (Coaching) -> Unit) {
    Column(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
        for (option in Coaching.entries) ChoiceTile(coachingText(option), option == coaching, { onChange(option) }, Modifier.fillMaxWidth())
    }
}

/** Everyone there is to play against, and the one chosen in large. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpponentPicker(opponent: Opponent, suggested: ComputerLevel?, onChange: (Opponent) -> Unit) {
    ForgeCard(Modifier.fillMaxWidth(), background = MaterialTheme.forge.spotlight) {
        Row(
            Modifier.padding(16.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            Arrangement.spacedBy(16.dp),
            Alignment.CenterVertically,
        ) {
            ArtImage(opponent.art, 84.dp)
            Column(Modifier.weight(1f)) {
                Overline(stringResource(R.string.play_setup_level_value, opponent.level.number))
                Text(stringResource(opponent.label), style = MaterialTheme.typography.headlineMedium)
                Quiet(levelDescription(opponent.level))
                if (opponent.level == suggested) {
                    Text(stringResource(R.string.play_setup_suggested), Modifier.padding(top = 4.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
    FlowRow(
        Modifier.fillMaxWidth().selectableGroup(),
        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = Opponent.entries.size / 2,
    ) {
        for (each in Opponent.entries) {
            val selected = each == opponent
            val shape = MaterialTheme.shapes.medium
            val description = stringResource(R.string.play_title_computer, stringResource(each.label), each.level.number)
            Box(
                Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.forge.card)
                    .border(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.forge.cardEdge, shape)
                    .selectable(selected, role = Role.RadioButton) { onChange(each) }
                    .semantics { contentDescription = description }
                    .padding(vertical = 9.dp),
                Alignment.Center,
            ) { ArtImage(each.art, 38.dp) }
        }
    }
}

@Composable
fun NewTwoPlayerGameScreen(onStart: (GameMode) -> Unit, onLeave: () -> Unit, modifier: Modifier = Modifier, chosen: TimeControl? = null) {
    val defaultWhite = stringResource(R.string.play_white)
    val defaultBlack = stringResource(R.string.play_black)
    var white by rememberSaveable { mutableStateOf("") }
    var black by rememberSaveable { mutableStateOf("") }
    var seating by rememberSaveable { mutableStateOf(Seating.FIXED) }
    // The place in the list, as that can be kept while the screen is away; the first is a game without clocks.
    val times = listOf(null) + TimeControl.CHOICES
    var time by rememberSaveable { mutableIntStateOf(times.indexOf(chosen).coerceAtLeast(0)) }

    SetupPage(stringResource(R.string.play_home_two), stringResource(R.string.play_setup_start), Art.SWORDS, onLeave, modifier, onStart = {
        onStart(GameMode.TwoPlayers(white.trim().ifEmpty { defaultWhite }, black.trim().ifEmpty { defaultBlack }, seating, times[time]))
    }) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NameField(white, stringResource(R.string.play_setup_white_name), defaultWhite, ImeAction.Next) { white = it }
            NameField(black, stringResource(R.string.play_setup_black_name), defaultBlack, ImeAction.Done) { black = it }
        }
        Section(stringResource(R.string.play_setup_clock)) {
            Choices(times.indices.toList(), time, { time = it }) { index -> times[index]?.let { timeText(it) } ?: stringResource(R.string.play_setup_no_clock) }
        }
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
    val card = MaterialTheme.forge.card
    OutlinedTextField(
        value,
        { onChange(it.take(MAX_NAME_LENGTH)) },
        Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = card, unfocusedContainerColor = card),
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
        Text(title, Modifier.padding(start = 4.dp, bottom = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

/** A single reading-width column whose start button stays in view while the options scroll. */
@Composable
private fun SetupPage(
    title: String,
    start: String,
    art: Art,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
    onStart: () -> Unit,
    options: @Composable () -> Unit,
) {
    ForgeBackground(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            ScreenHeader(stringResource(R.string.play_home_new), title, Modifier.widthIn(max = 640.dp), onLeave, stringResource(R.string.play_leave)) {
                // As wide as the way back, so that the title is in the middle.
                Box(Modifier.size(48.dp))
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Column(Modifier.widthIn(max = 600.dp).padding(horizontal = 16.dp, vertical = 12.dp), Arrangement.spacedBy(18.dp)) { options() }
            }
            PrimaryButton(start, onStart, Modifier.widthIn(max = 600.dp).padding(horizontal = 16.dp, vertical = 10.dp).fillMaxWidth(), art = art)
        }
    }
}
