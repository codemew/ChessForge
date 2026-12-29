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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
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
import com.chessforge.coach.spokenOpening
import com.chessforge.data.TwinState
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ChoiceTile
import com.chessforge.design.ForgeBackground
import com.chessforge.design.ForgeCard
import com.chessforge.design.Heard
import com.chessforge.design.Hoot
import com.chessforge.design.HootsVoice
import com.chessforge.design.Overline
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.design.forge
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.GameMode
import com.chessforge.game.Seating
import com.chessforge.game.Style
import com.chessforge.game.TimeControl
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.player.Challenge
import com.chessforge.player.Experience
import com.chessforge.player.startLevel
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounding
import com.chessforge.sound.Switching

/** Null [side] lets chance decide when the game starts. */
private enum class SideChoice(val side: Side?) { WHITE(Side.WHITE), RANDOM(null), BLACK(Side.BLACK) }

/**
 * @param suggested who to begin with, or null while there are no results to go by.
 * @param chosen the opponent that was picked before coming here, and [chosenStyle] their style unless it is their own.
 * @param usual how much the coach said in the last game.
 * @param openings to pick one from; empty while they are being read.
 * @param line another line to play along, chosen before coming here, and its name.
 * @param beaten the styles the player has won against, by level.
 * @param twin what is known about the way the player plays. Only once that is enough can the Twin be chosen.
 * @param start whom to begin with while nobody is [suggested].
 * @param experience how well the player has said they play.
 * @param onExperience what to do with the answer to that; null where the question is not worth asking.
 */
@Composable
fun NewComputerGameScreen(
    suggested: Challenge?,
    onStart: (GameMode) -> Unit,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
    chosen: ComputerLevel? = null,
    chosenStyle: Style? = null,
    usual: Coaching = Coaching.LIVELY,
    openings: List<OpeningGuide> = emptyList(),
    line: Pair<String, String>? = null,
    twin: TwinState = TwinState.NONE,
    beaten: Map<ComputerLevel, Set<Style>> = emptyMap(),
    start: ComputerLevel = ComputerLevel.LEVEL_2,
    experience: Experience? = null,
    onExperience: ((Experience) -> Unit)? = null,
) {
    var level by rememberSaveable { mutableStateOf(chosen ?: suggested?.level ?: start) }
    // Null for whatever is the opponent's own nature.
    var wanted by rememberSaveable { mutableStateOf(chosenStyle ?: suggested?.style?.takeIf { chosen == null }) }
    var opening by rememberSaveable { mutableStateOf(line?.first) }
    var side by rememberSaveable { mutableStateOf(SideChoice.WHITE) }
    var takebacks by rememberSaveable { mutableStateOf(true) }
    var time by rememberSaveable { mutableIntStateOf(0) }
    val clock = TIMES[time]
    val isTraining = takebacks && clock == null
    var coaching by rememberSaveable { mutableStateOf(usual) }
    val opponent = level.opponent
    val style = wanted ?: opponent.nature
    val mode = GameMode.VersusComputer(side.side ?: Side.WHITE, level, isTraining, if (isTraining) coaching else Coaching.OFF, style = style, opening = opening, timeControl = clock)

    SetupPage(
        stringResource(R.string.play_setup_opponent),
        stringResource(R.string.play_setup_play, stringResource(mode.label)),
        mode.art,
        onLeave,
        modifier,
        onStart = { onStart(mode.copy(humanSide = side.side ?: Side.entries.random())) },
    ) {
        if (onExperience != null && suggested == null && chosen == null) Section(stringResource(R.string.play_experience)) {
            Column(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
                for (option in Experience.entries) ChoiceTile(stringResource(option.label), option == experience, { onExperience(option); level = startLevel(option, strength = null) }, Modifier.fillMaxWidth())
                Quiet(stringResource(R.string.play_experience_detail), Modifier.padding(horizontal = 4.dp))
            }
        }
        OpponentPicker(mode, suggested, twin) {
            level = it.level
            // The Twin is as strong as the player, whatever level is chosen for others.
            if (wanted == Style.TWIN) wanted = null
        }
        Section(stringResource(R.string.play_setup_style)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val done = beaten[level].orEmpty()
                Choices(if (twin.isReady) Style.entries else Style.all, style, { wanted = it }, isDone = { it in done }) { stringResource(it.label) }
                Quiet(stringResource(style.about), Modifier.padding(horizontal = 4.dp).semantics { liveRegion = LiveRegionMode.Polite })
            }
        }
        Section(stringResource(R.string.play_setup_side)) {
            Choices(SideChoice.entries, side, { side = it }) {
                when (it.side) {
                    Side.WHITE -> stringResource(R.string.play_white)
                    Side.BLACK -> stringResource(R.string.play_black)
                    null -> stringResource(R.string.play_setup_random)
                }
            }
        }
        if (openings.isNotEmpty()) Section(stringResource(R.string.play_setup_opening)) { OpeningChoice(openings, opening, line?.second?.takeIf { opening == line.first }) { opening = it } }
        Section(stringResource(R.string.play_setup_clock)) { ClockChoice(time) { time = it } }
        ForgeCard(Modifier.fillMaxWidth()) {
            Switching(isTraining) {
                Row(
                    // With a clock there is nothing to choose: time that has been spent cannot be given back.
                    Modifier.fillMaxWidth().toggleable(isTraining, enabled = clock == null, role = Role.Switch) { takebacks = it }.padding(14.dp),
                    Arrangement.spacedBy(14.dp),
                    Alignment.CenterVertically,
                ) {
                    ArtImage(Art.BACK, 34.dp)
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.play_setup_takebacks), style = MaterialTheme.typography.titleSmall)
                        Quiet(stringResource(if (clock == null) R.string.play_setup_takebacks_detail else R.string.play_setup_takebacks_clock))
                    }
                    Switch(isTraining, onCheckedChange = null, enabled = clock == null)
                }
            }
        }
        // A serious game has no coach, so there is nothing to choose.
        if (isTraining) Section(stringResource(R.string.play_teacher)) {
            CoachingChoice(coaching) { coaching = it }
        }
    }
}

private val Experience.label: Int
    get() = when (this) {
        Experience.NEW -> R.string.play_experience_new
        Experience.RULES -> R.string.play_experience_rules
        Experience.SOMETIMES -> R.string.play_experience_sometimes
        Experience.OFTEN -> R.string.play_experience_often
    }

/** How much the teacher says, from nothing to something for every move. */
@Composable
internal fun CoachingChoice(coaching: Coaching, onChange: (Coaching) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).selectableGroup(), Arrangement.spacedBy(8.dp)) {
            for (option in Coaching.entries) ChoiceTile(coachingText(option), option == coaching, { onChange(option) }, Modifier.fillMaxWidth())
        }
        // Whoever turns the dial hears what it does.
        HootsVoice(coaching.name, coaching.acts, letters = 40, isBrief = true, wait = 200, heard = remember { Heard(coaching.name.hashCode()) })
        Hoot(coaching.acts, 96.dp)
    }
}

/** Everyone there is to play against, and the one chosen in large. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpponentPicker(mode: GameMode.VersusComputer, suggested: Challenge?, twin: TwinState, onChange: (Opponent) -> Unit) {
    val isTwin = mode.style == Style.TWIN
    val opponent = mode.level.opponent.takeUnless { isTwin }
    ForgeCard(Modifier.fillMaxWidth(), background = MaterialTheme.forge.spotlight) {
        Row(
            Modifier.padding(16.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            Arrangement.spacedBy(16.dp),
            Alignment.CenterVertically,
        ) {
            ArtImage(mode.art, 84.dp)
            Column(Modifier.weight(1f)) {
                Overline(if (isTwin) stringResource(R.string.play_twin_level) else stringResource(R.string.play_setup_style_value, mode.level.number, stringResource(mode.style.label)))
                Text(stringResource(mode.label), style = MaterialTheme.typography.headlineMedium)
                Quiet(if (isTwin) twinDetail(twin) else levelDescription(mode.level))
                if (mode.level == suggested?.level && mode.style == suggested.style) {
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
            Sounding(Sound.CHOOSE) {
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
}

/** An opening to practise, whichever side chooses it. */
@Composable
private fun OpeningChoice(openings: List<OpeningGuide>, chosen: String?, lineName: String?, onChange: (String?) -> Unit) {
    var isOpen by rememberSaveable { mutableStateOf(false) }
    ActionCard(
        Art.BOOKS,
        null,
        lineName?.let { spokenOpening(it) } ?: openings.firstOrNull { it.id == chosen }?.name ?: stringResource(R.string.play_setup_opening_any),
        stringResource(R.string.play_setup_opening_detail),
        { isOpen = true },
    )
    if (!isOpen) return
    fun choose(id: String?) {
        onChange(id)
        isOpen = false
    }
    AlertDialog(
        onDismissRequest = { isOpen = false },
        confirmButton = { TextButton({ isOpen = false }) { Text(stringResource(R.string.play_setup_opening_close)) } },
        title = { Text(stringResource(R.string.play_setup_opening)) },
        text = {
            LazyColumn(Modifier.selectableGroup().testTag("openings"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { ChoiceTile(stringResource(R.string.play_setup_opening_any), chosen == null, { choose(null) }, Modifier.fillMaxWidth()) }
                for (side in Side.entries) {
                    item(side) {
                        Overline(stringResource(if (side == Side.WHITE) R.string.play_setup_opening_white else R.string.play_setup_opening_black), Modifier.padding(top = 8.dp).semantics { heading() })
                    }
                    items(openings.filter { it.side == side }, { it.id }) { ChoiceTile(it.name, it.id == chosen, { choose(it.id) }, Modifier.fillMaxWidth()) }
                }
            }
        },
    )
}

@Composable
fun NewTwoPlayerGameScreen(onStart: (GameMode) -> Unit, onLeave: () -> Unit, modifier: Modifier = Modifier, chosen: TimeControl? = null) {
    val defaultWhite = stringResource(R.string.play_white)
    val defaultBlack = stringResource(R.string.play_black)
    var white by rememberSaveable { mutableStateOf("") }
    var black by rememberSaveable { mutableStateOf("") }
    var seating by rememberSaveable { mutableStateOf(Seating.FIXED) }
    var time by rememberSaveable { mutableIntStateOf(TIMES.indexOf(chosen).coerceAtLeast(0)) }

    SetupPage(stringResource(R.string.play_home_two), stringResource(R.string.play_setup_start), Art.SWORDS, onLeave, modifier, onStart = {
        onStart(GameMode.TwoPlayers(white.trim().ifEmpty { Side.WHITE.unnamed }, black.trim().ifEmpty { Side.BLACK.unnamed }, seating, TIMES[time]))
    }) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            NameField(white, stringResource(R.string.play_setup_white_name), defaultWhite, ImeAction.Next) { white = it }
            NameField(black, stringResource(R.string.play_setup_black_name), defaultBlack, ImeAction.Done) { black = it }
        }
        Section(stringResource(R.string.play_setup_clock)) { ClockChoice(time) { time = it } }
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

/** The first is a game without clocks. Choices are kept by their place here, as that survives while the screen is away. */
private val TIMES: List<TimeControl?> = listOf(null) + TimeControl.CHOICES

@Composable
private fun ClockChoice(time: Int, onChange: (Int) -> Unit) =
    Choices(TIMES.indices.toList(), time, onChange) { index -> TIMES[index]?.let { timeText(it) } ?: stringResource(R.string.play_setup_no_clock) }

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
private fun <T> Choices(options: List<T>, selected: T, onSelect: (T) -> Unit, isDone: (T) -> Boolean = { false }, label: @Composable (T) -> String) {
    FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        val done = stringResource(R.string.play_setup_beaten)
        for (option in options) ChoiceTile(
            label(option), option == selected, { onSelect(option) },
            leading = if (isDone(option)) ({ ArtImage(Art.CHECK, 18.dp, Modifier.semantics { contentDescription = done }) }) else null,
        )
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
