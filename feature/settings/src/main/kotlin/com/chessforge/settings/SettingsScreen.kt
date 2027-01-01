package com.chessforge.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.board.AngleSlider
import com.chessforge.board.BoardDiagram
import com.chessforge.board.BoardPalette
import com.chessforge.board.BoardSample
import com.chessforge.board.BoardStyle
import com.chessforge.board.CapturePreview
import com.chessforge.board.MaterialSample
import com.chessforge.board.piecePainter
import com.chessforge.chess.Piece
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.data.AppColors
import com.chessforge.data.BatterySaving
import com.chessforge.data.BoardColors
import com.chessforge.data.CaptureAnimation
import com.chessforge.data.CarvedStyle
import com.chessforge.data.CoachDetail
import com.chessforge.data.HootStyle
import com.chessforge.data.Notation
import com.chessforge.data.PieceStyle
import com.chessforge.data.Settings
import com.chessforge.data.SoundMode
import com.chessforge.data.TalkingPace
import com.chessforge.data.ThemeMode
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ChoiceTile
import com.chessforge.design.ColorThemeSample
import com.chessforge.design.Heard
import com.chessforge.design.HootsVoice
import com.chessforge.design.LocalSaving
import com.chessforge.design.Mood
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.design.SecondaryButton
import com.chessforge.design.SectionCard
import com.chessforge.design.SlideSwitch
import com.chessforge.game.Coaching
import com.chessforge.sound.LocalSounds
import com.chessforge.sound.Sound
import com.chessforge.sound.SoundOf
import com.chessforge.sound.Sounding
import com.chessforge.sound.Switching
import com.chessforge.sound.isPhoneHushed
import com.chessforge.board.R as BoardR

private val LightSwatches = listOf(0xFFE8D3AE, 0xFFF3E9D2, 0xFFE6E9DA, 0xFFDDE3E7, 0xFFD9E8EE, 0xFFE9E3EE, 0xFFF0DCDC, 0xFFFFFFFF).map { it.toInt() }
private val DarkSwatches = listOf(
    0xFFA9784F, 0xFF7A5239, 0xFFCDAA7A, 0xFFA9685A, 0xFF7D9A7B, 0xFF4F7A6B,
    0xFF7F95A5, 0xFF5589AB, 0xFF5B6C8F, 0xFF9381AB, 0xFF8C5E6B, 0xFF5E6B73,
).map { it.toInt() }

/** Every choice takes effect at once and, where it can, shows itself instead of describing itself. */
@Composable
fun SettingsScreen(
    settings: Settings,
    version: String,
    onChange: ((Settings) -> Settings) -> Unit,
    onExportGames: () -> Unit,
    onSaveEverything: () -> Unit,
    onRestore: () -> Unit,
    onForgetPlayer: () -> Unit,
    onLicences: () -> Unit,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
    /** The part about the player's other devices. */
    devices: @Composable () -> Unit = {},
    /** The part about reminders. */
    reminders: @Composable () -> Unit = {},
    /** The part about updates, which is not about how the app looks or plays. */
    updates: @Composable () -> Unit = {},
) {
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenHeader(stringResource(R.string.settings_kind), stringResource(R.string.settings_title), Modifier.widthIn(max = 1200.dp), onLeave, stringResource(R.string.settings_back)) {
            // As wide as the way back, so that the title is in the middle.
            Box(Modifier.size(48.dp))
        }
        Choices(settings, version, onChange, onExportGames, onSaveEverything, onRestore, onForgetPlayer, onLicences, devices, reminders, updates)
    }
}

@Composable
private fun Choices(
    settings: Settings,
    version: String,
    onChange: ((Settings) -> Settings) -> Unit,
    onExportGames: () -> Unit,
    onSaveEverything: () -> Unit,
    onRestore: () -> Unit,
    onForgetPlayer: () -> Unit,
    onLicences: () -> Unit,
    devices: @Composable () -> Unit,
    reminders: @Composable () -> Unit,
    updates: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val showBoard = maxWidth >= 720.dp && maxHeight >= 440.dp
        Row(Modifier.fillMaxSize(), Arrangement.Center) {
            Column(
                Modifier.weight(1f, fill = false).widthIn(max = 600.dp).verticalScroll(rememberScrollState()).padding(16.dp),
                Arrangement.spacedBy(12.dp),
            ) {
                Look(settings, onChange)
                BoardSection(settings, showsAngle = !showBoard, onChange)
                SoundSection(settings, onChange)
                CoachSection(settings, onChange)
                reminders()
                Reading(settings, onChange)
                BatterySection(settings, onChange)
                devices()
                Section(R.string.settings_data, Art.BOX) {
                    Quiet(stringResource(R.string.settings_data_detail))
                    SecondaryButton(stringResource(R.string.settings_export), onExportGames)
                    Quiet(stringResource(R.string.settings_backup_detail))
                    SecondaryButton(stringResource(R.string.settings_backup), onSaveEverything)
                    SecondaryButton(stringResource(R.string.settings_restore), onRestore)
                    ForgetPlayer(onForgetPlayer)
                }
                updates()
                Section(R.string.settings_about, Art.SHIELD) {
                    Quiet(stringResource(R.string.settings_about_detail))
                    Quiet(stringResource(R.string.settings_version, version))
                    SecondaryButton(stringResource(R.string.settings_licences), onLicences)
                }
            }
            if (showBoard) {
                Box(Modifier.weight(1f).padding(32.dp), Alignment.Center) {
                    BoardDiagram(Position.START, Side.WHITE, null, Modifier.widthIn(max = 520.dp), settings.toBoardStyle())
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Options(options: List<T>, selected: T, onSelect: (T) -> Unit, label: (T) -> Int, leading: (@Composable (T) -> Unit)? = null) {
    FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        for (option in options) {
            ChoiceTile(
                stringResource(label(option)),
                option == selected,
                { onSelect(option) },
                leading = leading?.let { { it(option) } },
            )
        }
    }
}

@Composable
private fun Look(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) = Section(R.string.settings_look, Art.PALETTE) {
    Part(R.string.settings_theme)
    Options(ThemeMode.entries, settings.themeMode, { mode -> onChange { it.copy(themeMode = mode) } }, {
        when (it) {
            ThemeMode.SYSTEM -> R.string.settings_theme_system
            ThemeMode.LIGHT -> R.string.settings_theme_light
            ThemeMode.DARK -> R.string.settings_theme_dark
        }
    })
    Part(R.string.settings_colors)
    Options(AppColors.entries, settings.appColors, { colors -> onChange { it.copy(appColors = colors) } }, {
        when (it) {
            AppColors.VIOLET -> R.string.settings_colors_violet
            AppColors.VERDIGRIS -> R.string.settings_colors_verdigris
            AppColors.INK -> R.string.settings_colors_ink
            AppColors.WALNUT -> R.string.settings_colors_walnut
            AppColors.MOSS -> R.string.settings_colors_moss
            AppColors.PLUM -> R.string.settings_colors_plum
            AppColors.MONOCHROME -> R.string.settings_colors_monochrome
        }
    }) { ColorThemeSample(it.toColorTheme()) }
}

@Composable
private fun BoardSection(settings: Settings, showsAngle: Boolean, onChange: ((Settings) -> Settings) -> Unit) = Section(R.string.settings_board, Art.PAWN) {
    Options(listOf(true, false), settings.tiltedBoard, { tilted -> onChange { it.copy(tiltedBoard = tilted) } }, {
        if (it) R.string.settings_board_table else R.string.settings_board_flat
    })
    if (settings.tiltedBoard) Angle(settings, showsAngle, onChange)
    // One choice in two groups: a board is painted or made of something.
    val (made, painted) = BoardColors.entries.partition { it != BoardColors.VARIED && settings.palette(it).texture != null }
    Part(R.string.settings_board_materials)
    Boards(made, settings, onChange)
    Part(R.string.settings_board_colors)
    Boards(painted, settings, onChange)
    if (settings.boardColors == BoardColors.CUSTOM) {
        Swatches(R.string.settings_board_light_squares, LightSwatches, settings.customLightSquare) { color ->
            onChange { it.copy(customLightSquare = color) }
        }
        Swatches(R.string.settings_board_dark_squares, DarkSwatches, settings.customDarkSquare) { color ->
            onChange { it.copy(customDarkSquare = color) }
        }
    }
    Part(R.string.settings_carved)
    Options(CarvedStyle.entries, settings.carvedStyle, { style -> onChange { it.copy(carvedStyle = style) } }, {
        when (it) {
            CarvedStyle.IVORY -> R.string.settings_carved_ivory
            CarvedStyle.WOOD -> R.string.settings_carved_wood
            CarvedStyle.SILVER -> R.string.settings_silver
            CarvedStyle.GOLD -> R.string.settings_gold
            CarvedStyle.MARBLE -> R.string.settings_marble
            CarvedStyle.GRANITE -> R.string.settings_granite
            CarvedStyle.JADE -> R.string.settings_jade
            CarvedStyle.PORCELAIN -> R.string.settings_porcelain
            CarvedStyle.GLASS -> R.string.settings_glass
            CarvedStyle.FROST -> R.string.settings_frost
            CarvedStyle.CLUB -> R.string.settings_carved_club
        }
    }) { MaterialSample(it.toMaterial(), Modifier.height(48.dp)) }
    Part(R.string.settings_pieces)
    Options(PieceStyle.entries, settings.pieceStyle, { style -> onChange { it.copy(pieceStyle = style) } }, {
        when (it) {
            PieceStyle.STAUNTON -> R.string.settings_pieces_staunton
            PieceStyle.CLASSIC -> R.string.settings_pieces_classic
            PieceStyle.PRINT -> R.string.settings_pieces_print
            PieceStyle.SOFT -> R.string.settings_pieces_soft
        }
    }) { style ->
        // On the board's own colour, since that is where the pieces have to be legible.
        Box(Modifier.size(36.dp).background(settings.palette(settings.boardColors).dark, MaterialTheme.shapes.extraSmall)) {
            Image(piecePainter(Piece.WHITE_KNIGHT, style.toPieceSet()), contentDescription = null, Modifier.fillMaxSize())
        }
    }
    Column {
        Toggle(R.string.settings_legal_moves, settings.showLegalMoves) { on -> onChange { it.copy(showLegalMoves = on) } }
        Toggle(R.string.settings_coordinates, settings.showCoordinates) { on -> onChange { it.copy(showCoordinates = on) } }
        Toggle(R.string.settings_animate, settings.animateMoves) { on -> onChange { it.copy(animateMoves = on) } }
        Toggle(R.string.settings_haptics, settings.hapticFeedback) { on -> onChange { it.copy(hapticFeedback = on) } }
    }
    if (settings.animateMoves) Captures(settings, onChange)
}

@Composable
private fun Boards(boards: List<BoardColors>, settings: Settings, onChange: ((Settings) -> Settings) -> Unit) =
    Options(boards, settings.boardColors, { colors -> onChange { it.copy(boardColors = colors) } }, {
        when (it) {
            BoardColors.VARIED -> R.string.settings_board_varied
            BoardColors.BOXWOOD -> R.string.settings_board_boxwood
            BoardColors.WALNUT -> R.string.settings_board_walnut
            BoardColors.ROSEWOOD -> R.string.settings_board_rosewood
            BoardColors.DUNE -> R.string.settings_board_dune
            BoardColors.TOURNAMENT -> R.string.settings_board_tournament
            BoardColors.SAGE -> R.string.settings_board_sage
            BoardColors.OCEAN -> R.string.settings_board_ocean
            BoardColors.ROYAL -> R.string.settings_board_royal
            BoardColors.SLATE -> R.string.settings_board_slate
            BoardColors.HEATHER -> R.string.settings_board_heather
            BoardColors.CANDY -> R.string.settings_board_candy
            BoardColors.MARBLE -> R.string.settings_marble
            BoardColors.MIDNIGHT -> R.string.settings_board_midnight
            BoardColors.HIGH_CONTRAST -> R.string.settings_board_contrast
            BoardColors.GRANITE -> R.string.settings_granite
            BoardColors.JADE -> R.string.settings_jade
            BoardColors.PORCELAIN -> R.string.settings_porcelain
            BoardColors.SILVER -> R.string.settings_silver
            BoardColors.GOLD -> R.string.settings_gold
            BoardColors.GLASS -> R.string.settings_glass
            BoardColors.FROST -> R.string.settings_frost
            BoardColors.CUSTOM -> R.string.settings_board_custom
        }
    }) {
        if (it == BoardColors.VARIED) ArtImage(Art.DIE, 32.dp) else BoardSample(settings.palette(it), Modifier.size(32.dp).clip(MaterialTheme.shapes.extraSmall))
    }

/**
 * The angle that the board on the table is seen from.
 *
 * @param showsBoard whether there is no other board to be seen that follows.
 */
@Composable
private fun ColumnScope.Angle(settings: Settings, showsBoard: Boolean, onChange: ((Settings) -> Settings) -> Unit) {
    Part(BoardR.string.board_angle)
    AngleSlider()
    Quiet(stringResource(BoardR.string.board_angle_fingers))
    if (showsBoard) {
        // Room for the steepest view, or the slider would move away under the finger.
        val style = settings.toBoardStyle()
        val room = style.copy(angle = BoardStyle.Angles.endInclusive).aspect
        BoardDiagram(Position.START, Side.WHITE, null, Modifier.widthIn(max = 280.dp).fillMaxWidth().aspectRatio(1 / room).align(Alignment.CenterHorizontally), style.forGame("angle"))
    }
    if (settings.boardAngle != BoardStyle.USUAL_ANGLE.toInt()) {
        SecondaryButton(stringResource(R.string.settings_board_usual_angle), { onChange { it.copy(boardAngle = BoardStyle.USUAL_ANGLE.toInt()) } })
    }
}

/** What it looks like when the opponent takes a piece. The board shows it as soon as it is chosen. */
@Composable
private fun ColumnScope.Captures(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) {
    Part(R.string.settings_captures)
    Options(CaptureAnimation.entries, settings.captures, { captures -> onChange { it.copy(captures = captures) } }, {
        when (it) {
            CaptureAnimation.AUTOMATIC -> R.string.settings_captures_automatic
            CaptureAnimation.SPOTLIGHT -> R.string.settings_captures_spotlight
            CaptureAnimation.LEAP -> R.string.settings_captures_leap
            CaptureAnimation.ARROW -> R.string.settings_captures_arrow
            CaptureAnimation.DUEL -> R.string.settings_captures_duel
            CaptureAnimation.CARRIED_OFF -> R.string.settings_captures_carried_off
            CaptureAnimation.QUICK -> R.string.settings_captures_quick
        }
    })
    val detail = when (settings.captures) {
        CaptureAnimation.AUTOMATIC -> R.string.settings_captures_automatic_detail
        CaptureAnimation.SPOTLIGHT -> R.string.settings_captures_spotlight_detail
        CaptureAnimation.LEAP -> R.string.settings_captures_leap_detail
        CaptureAnimation.ARROW -> R.string.settings_captures_arrow_detail
        CaptureAnimation.DUEL -> R.string.settings_captures_duel_detail
        CaptureAnimation.CARRIED_OFF -> R.string.settings_captures_carried_off_detail
        CaptureAnimation.QUICK -> R.string.settings_captures_quick_detail
    }
    Quiet(stringResource(detail))
    CapturePreview(settings.toBoardStyle().forGame("captures"), Modifier.widthIn(max = 280.dp).align(Alignment.CenterHorizontally))
    if (settings.captures != CaptureAnimation.QUICK) Quiet(stringResource(R.string.settings_captures_clock))
}

/** Whether Professor Hoot is heard, with words or without, and in which voice. He says hello in the one that is chosen. */
@Composable
private fun HootSection(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) {
    val talks = settings.hootTalks
    Toggle(R.string.settings_sounds_hoot, settings.hootsVoice) { on -> onChange { it.copy(hootsVoice = on) } }
    if (settings.hootsVoice) {
        val (hoots, words) = stringResource(R.string.settings_hoot_hoots) to stringResource(R.string.settings_hoot_talks)
        SlideSwitch(hoots, words, talks, { on -> onChange { it.copy(hootTalks = on) } }, stringResource(R.string.settings_hoot_way), if (talks) words else hoots, half = 104.dp)
        if (talks) Voices(settings, onChange) else Quiet(stringResource(R.string.settings_hoot_hoots_detail))
    }
    val hello = stringResource(R.string.settings_hoot_hello)
    val occasion = listOf(settings.hootsVoice, talks, settings.hootStyle, settings.talkingPace)
    val heard = remember { Heard(occasion.hashCode()) }
    HootsVoice(occasion, if (settings.hootsVoice) listOf(Mood.WAVING) else emptyList(), wait = 300, heard = heard) { hello.takeIf { talks } }
}

@Composable
private fun Voices(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) {
    val sounds = LocalSounds.current
    if (sounds.canTalk) Quiet(stringResource(R.string.settings_hoot_talks_detail)) else {
        Quiet(stringResource(R.string.settings_hoot_no_voice))
        val context = LocalContext.current
        SecondaryButton(stringResource(R.string.settings_hoot_get_voice), { context.openVoices() })
    }
    Part(R.string.settings_hoot_style)
    Options(HootStyle.entries, settings.hootStyle, { style -> onChange { it.copy(hootStyle = style) } }, {
        when (it) {
            HootStyle.EXCITED -> R.string.settings_hoot_excited
            HootStyle.HOOTING -> R.string.settings_hoot_hooting
            HootStyle.TINY -> R.string.settings_hoot_tiny
            HootStyle.WOBBLY -> R.string.settings_hoot_wobbly
        }
    })
    Part(R.string.settings_hoot_pace)
    Options(TalkingPace.entries, settings.talkingPace, { pace -> onChange { it.copy(talkingPace = pace) } }, {
        when (it) {
            TalkingPace.SLOW -> R.string.settings_hoot_slow
            TalkingPace.USUAL -> R.string.settings_hoot_usual
            TalkingPace.QUICK -> R.string.settings_hoot_quick
        }
    })
}

/** Where Android keeps the voices of the phone. Not every phone has such a page. */
private fun Context.openVoices() {
    for (page in listOf("com.android.settings.TTS_SETTINGS", android.provider.Settings.ACTION_SETTINGS)) {
        try {
            return startActivity(Intent(page))
        } catch (_: ActivityNotFoundException) {
            continue
        }
    }
}

/** What is chosen is heard at once. */
@Composable
private fun SoundSection(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) = Section(R.string.settings_sounds, Art.TRUMPET) {
    val mode = settings.sounds
    FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        for (each in SoundMode.entries) ChoiceTile(
            stringResource(
                when (each) {
                    SoundMode.ALL -> R.string.settings_sounds_all
                    SoundMode.GAME -> R.string.settings_sounds_game
                    SoundMode.OFF -> R.string.settings_sounds_off
                },
            ),
            each == mode, { onChange { it.copy(sounds = each) } },
        )
    }
    val detail = when (mode) {
        SoundMode.ALL -> R.string.settings_sounds_all_detail
        SoundMode.GAME -> R.string.settings_sounds_game_detail
        SoundMode.OFF -> R.string.settings_sounds_off_detail
    }
    Quiet(stringResource(detail))
    if (mode == SoundMode.ALL) HootSection(settings, onChange)
    if (mode != SoundMode.OFF) Quiet(stringResource(if (isPhoneHushed()) R.string.settings_sounds_hushed else R.string.settings_sounds_volume))
    SoundOf(mode, if (mode == SoundMode.ALL) Sound.START else Sound.MOVE, wait = 300)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BatterySection(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) = Section(R.string.settings_battery, Art.HOURGLASS) {
    Options(BatterySaving.entries, settings.batterySaving, { chosen -> onChange { it.copy(batterySaving = chosen) } }, {
        when (it) {
            BatterySaving.WITH_PHONE -> R.string.settings_battery_phone
            BatterySaving.ON -> R.string.settings_battery_on
            BatterySaving.OFF -> R.string.settings_battery_off
        }
    })
    Quiet(stringResource(if (LocalSaving.current) R.string.settings_battery_saving else if (settings.batterySaving == BatterySaving.WITH_PHONE) R.string.settings_battery_waiting else R.string.settings_battery_never))
    Quiet(stringResource(R.string.settings_battery_detail))
}

@Composable
private fun Reading(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) = Section(R.string.settings_reading, Art.BOOKS) {
    val labels = listOf(
        R.string.settings_text_small,
        R.string.settings_text_normal,
        R.string.settings_text_large,
        R.string.settings_text_largest,
    )
    Part(R.string.settings_text_size)
    Options(Settings.TEXT_SCALES, settings.textScale, { scale -> onChange { it.copy(textScale = scale) } }, {
        labels[Settings.TEXT_SCALES.indexOf(it)]
    })
    Part(R.string.settings_notation)
    Options(Notation.entries, settings.notation, { notation -> onChange { it.copy(notation = notation) } }, {
        when (it) {
            Notation.LETTERS -> R.string.settings_notation_letters
            Notation.FIGURINES -> R.string.settings_notation_figurines
        }
    })
}

@Composable
private fun CoachSection(settings: Settings, onChange: ((Settings) -> Settings) -> Unit) {
    val acts = when (settings.coaching) {
        Coaching.OFF -> listOf(Mood.ASLEEP)
        Coaching.HINTS -> listOf(Mood.WATCHING)
        Coaching.MISTAKES -> listOf(Mood.ALERT, Mood.WATCHING)
        Coaching.LIVELY -> listOf(Mood.PLEASED, Mood.SPEAKING)
        Coaching.EVERYTHING -> listOf(Mood.DELIGHTED, Mood.SPEAKING)
    }
    SectionCard(stringResource(R.string.settings_coach), hoot = acts) {
        Part(R.string.settings_coach_talk)
        Options(Coaching.entries, settings.coaching, { coaching -> onChange { it.copy(coaching = coaching) } }, {
            when (it) {
                Coaching.OFF -> R.string.settings_coach_talk_off
                Coaching.HINTS -> R.string.settings_coach_talk_hints
                Coaching.MISTAKES -> R.string.settings_coach_talk_mistakes
                Coaching.LIVELY -> R.string.settings_coach_talk_lively
                Coaching.EVERYTHING -> R.string.settings_coach_talk_everything
            }
        })
        val talk = when (settings.coaching) {
            Coaching.OFF -> R.string.settings_coach_talk_off_detail
            Coaching.HINTS -> R.string.settings_coach_talk_hints_detail
            Coaching.MISTAKES -> R.string.settings_coach_talk_mistakes_detail
            Coaching.LIVELY -> R.string.settings_coach_talk_lively_detail
            Coaching.EVERYTHING -> R.string.settings_coach_talk_everything_detail
        }
        Quiet(stringResource(talk))
        Part(R.string.settings_coach_explains)
        Options(CoachDetail.entries, settings.coachDetail, { detail -> onChange { it.copy(coachDetail = detail) } }, {
            when (it) {
                CoachDetail.AUTOMATIC -> R.string.settings_coach_automatic
                CoachDetail.SIMPLE -> R.string.settings_coach_simple
                CoachDetail.STANDARD -> R.string.settings_coach_standard
                CoachDetail.ADVANCED -> R.string.settings_coach_advanced
                CoachDetail.EXPERT -> R.string.settings_coach_expert
            }
        })
        val example = when (settings.coachDetail) {
            CoachDetail.AUTOMATIC -> R.string.settings_coach_automatic_detail
            CoachDetail.SIMPLE -> R.string.settings_coach_simple_detail
            CoachDetail.STANDARD -> R.string.settings_coach_standard_detail
            CoachDetail.ADVANCED -> R.string.settings_coach_advanced_detail
            CoachDetail.EXPERT -> R.string.settings_coach_expert_detail
        }
        Quiet(stringResource(example))
    }
}

/** Asks first, since practice cannot be brought back. */
@Composable
private fun ForgetPlayer(onForget: () -> Unit) {
    var asking by rememberSaveable { mutableStateOf(false) }
    SecondaryButton(stringResource(R.string.settings_forget), { asking = true })
    if (asking) AlertDialog(
        onDismissRequest = { asking = false },
        title = { Text(stringResource(R.string.settings_forget_title)) },
        text = { Text(stringResource(R.string.settings_forget_detail)) },
        confirmButton = { Sounding(Sound.REMOVE) { TextButton({ asking = false; onForget() }) { Text(stringResource(R.string.settings_forget_confirm)) } } },
        dismissButton = { TextButton({ asking = false }) { Text(stringResource(R.string.settings_forget_keep)) } },
    )
}

@Composable
private fun Toggle(label: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Switching(checked) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 52.dp).toggleable(checked, role = Role.Switch, onValueChange = onChange),
            Arrangement.spacedBy(16.dp),
            Alignment.CenterVertically,
        ) {
            Text(stringResource(label), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Switch(checked, onCheckedChange = null)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Swatches(label: Int, colors: List<Int>, selected: Int, onSelect: (Int) -> Unit) {
    val name = stringResource(label)
    Text(name, style = MaterialTheme.typography.labelMedium)
    FlowRow(Modifier.selectableGroup()) {
        colors.forEachIndexed { index, color ->
            val description = stringResource(R.string.settings_swatch, name, index + 1)
            val isSelected = Color(color).toArgb() == Color(selected).toArgb()
            Sounding(Sound.CHOOSE) {
                Box(
                    Modifier
                        .size(48.dp)
                        .selectable(isSelected, role = Role.RadioButton) { onSelect(color) }
                        .semantics { contentDescription = description }
                        .padding(6.dp)
                        .border(3.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape)
                        .padding(5.dp)
                        .background(Color(color), CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                )
            }
        }
    }
}

@Composable
private fun Section(title: Int, art: Art, content: @Composable ColumnScope.() -> Unit) = SectionCard(stringResource(title), art = art, content = content)

@Composable
private fun Part(title: Int) =
    Text(stringResource(title), Modifier.padding(top = 6.dp).semantics { heading() }, style = MaterialTheme.typography.titleSmall)
