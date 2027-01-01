package com.chessforge.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chessforge.game.Coaching
import com.chessforge.player.Experience
import com.chessforge.player.ReminderMode
import com.chessforge.player.ReminderTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class UpdateMode {
    /** Downloaded and installed while nobody is using the app. */
    AUTOMATIC,

    /** Only mentioned. */
    TELL,

    /** The app never goes online. */
    OFF,
}

/** What is to be heard. */
enum class SoundMode {
    ALL,

    /** Only the pieces, the clock and how a game ends. */
    GAME,
    OFF,
}

/** What kind of professor Hoot is when he talks. */
enum class HootStyle { EXCITED, HOOTING, TINY, WOBBLY }

enum class TalkingPace { SLOW, USUAL, QUICK }

enum class AppColors { VIOLET, VERDIGRIS, INK, WALNUT, MOSS, PLUM, MONOCHROME }

enum class BoardColors {
    /** Another one of five for each game. */
    VARIED,
    BOXWOOD, WALNUT, ROSEWOOD, DUNE, TOURNAMENT, SAGE, OCEAN, ROYAL, SLATE, HEATHER, CANDY, MARBLE, MIDNIGHT, HIGH_CONTRAST,
    GRANITE, JADE, PORCELAIN, SILVER, GOLD, GLASS, FROST, CUSTOM
}

/** The pieces on the flat board. */
enum class PieceStyle { STAUNTON, CLASSIC, PRINT, SOFT }

/** What the pieces on the table are made of. */
enum class CarvedStyle { IVORY, WOOD, SILVER, GOLD, MARBLE, GRANITE, JADE, PORCELAIN, GLASS, FROST, CLUB }

/** How the board shows what the opponent takes. */
enum class CaptureAnimation {
    /** Whichever of the others fits best. */
    AUTOMATIC, SPOTLIGHT, LEAP, ARROW, DUEL, CARRIED_OFF,

    /** Like any other move. */
    QUICK,
}

enum class Notation { LETTERS, FIGURINES }

/** How much the coach's explanations take for granted. [AUTOMATIC] goes by how strong the player's games are. */
enum class CoachDetail { AUTOMATIC, SIMPLE, STANDARD, ADVANCED, EXPERT }

/** When the app does without what costs battery and is not needed to play. */
enum class BatterySaving { WITH_PHONE, ON, OFF }

data class Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appColors: AppColors = AppColors.VIOLET,
    /** Whether the board leans back like one on a table, with carved pieces, or is seen flat from above. */
    val tiltedBoard: Boolean = true,
    /** How far above the table the player's eye is if [tiltedBoard] is on, in degrees. */
    val boardAngle: Int = 57,
    val boardColors: BoardColors = BoardColors.VARIED,
    /** ARGB colours used by [BoardColors.CUSTOM]. */
    val customLightSquare: Int = 0xFFE8D3AE.toInt(),
    val customDarkSquare: Int = 0xFFA9784F.toInt(),
    val pieceStyle: PieceStyle = PieceStyle.STAUNTON,
    val carvedStyle: CarvedStyle = CarvedStyle.IVORY,
    val notation: Notation = Notation.LETTERS,
    val showCoordinates: Boolean = true,
    val showLegalMoves: Boolean = true,
    val animateMoves: Boolean = true,
    /** Only if [animateMoves] is on. */
    val captures: CaptureAnimation = CaptureAnimation.AUTOMATIC,
    val hapticFeedback: Boolean = true,
    val sounds: SoundMode = SoundMode.ALL,
    /** Whether Professor Hoot is heard, if [sounds] are. */
    val hootsVoice: Boolean = true,
    /** Whether he says words then, or only hoots. */
    val hootTalks: Boolean = true,
    val hootStyle: HootStyle = HootStyle.HOOTING,
    val talkingPace: TalkingPace = TalkingPace.USUAL,
    /** Multiplies the system font size. */
    val textScale: Float = 1f,
    val coachDetail: CoachDetail = CoachDetail.AUTOMATIC,
    /** How much the coach says in a new game. */
    val coaching: Coaching = Coaching.LIVELY,
    /** How well the player says they play; null until they have been asked. */
    val experience: Experience? = null,
    /** How long the player wants to spend on a day, for the plan. */
    val dailyMinutes: Int = 20,
    /** Whether training asks how sure the player is before it says what was right. */
    val askConfidence: Boolean = false,
    /** How often Professor Hoot may remind the player of playing, and when. */
    val reminders: ReminderMode = ReminderMode.OFF,
    val reminderTime: ReminderTime = ReminderTime.USUAL,
    /** Whether the player has been asked about that once, whatever they said. */
    val hasAnsweredReminders: Boolean = false,
    val batterySaving: BatterySaving = BatterySaving.WITH_PHONE,
    val updates: UpdateMode = UpdateMode.AUTOMATIC,
    val updatesOnMobileData: Boolean = false,
) {
    companion object {
        val TEXT_SCALES = listOf(0.85f, 1f, 1.15f, 1.3f)
        val DAILY_MINUTES = listOf(10, 20, 30, 45)
    }
}

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore("settings")

class SettingsRepository internal constructor(private val store: DataStore<Preferences>) {

    constructor(context: Context) : this(context.settingsStore)

    val settings: Flow<Settings> = store.data.map(::read).distinctUntilChanged()

    suspend fun update(change: (Settings) -> Settings) {
        store.edit { preferences ->
            val updated = change(read(preferences))
            preferences[Keys.themeMode] = updated.themeMode.name
            preferences[Keys.appColors] = updated.appColors.name
            preferences[Keys.tiltedBoard] = updated.tiltedBoard
            preferences[Keys.boardAngle] = updated.boardAngle
            preferences[Keys.boardColors] = updated.boardColors.name
            preferences[Keys.customLight] = updated.customLightSquare
            preferences[Keys.customDark] = updated.customDarkSquare
            preferences[Keys.pieceStyle] = updated.pieceStyle.name
            preferences[Keys.carvedStyle] = updated.carvedStyle.name
            preferences[Keys.notation] = updated.notation.name
            preferences[Keys.coordinates] = updated.showCoordinates
            preferences[Keys.legalMoves] = updated.showLegalMoves
            preferences[Keys.animate] = updated.animateMoves
            preferences[Keys.captures] = updated.captures.name
            preferences[Keys.haptics] = updated.hapticFeedback
            preferences[Keys.sounds] = updated.sounds.name
            preferences[Keys.hootsVoice] = updated.hootsVoice
            preferences[Keys.hootTalks] = updated.hootTalks
            preferences[Keys.hootStyle] = updated.hootStyle.name
            preferences[Keys.talkingPace] = updated.talkingPace.name
            preferences[Keys.textScale] = updated.textScale
            preferences[Keys.coachDetail] = updated.coachDetail.name
            preferences[Keys.coaching] = updated.coaching.name
            updated.experience.let { if (it == null) preferences -= Keys.experience else preferences[Keys.experience] = it.name }
            preferences[Keys.dailyMinutes] = updated.dailyMinutes
            preferences[Keys.askConfidence] = updated.askConfidence
            preferences[Keys.reminders] = updated.reminders.name
            preferences[Keys.reminderTime] = updated.reminderTime.name
            preferences[Keys.hasAnsweredReminders] = updated.hasAnsweredReminders
            preferences[Keys.batterySaving] = updated.batterySaving.name
            preferences[Keys.updates] = updated.updates.name
            preferences[Keys.updatesOnMobileData] = updated.updatesOnMobileData
        }
    }

    /** All settings as text, one in each line: its kind, its name and what it is set to. */
    internal suspend fun write(): String = store.data.first().asMap().entries.mapNotNull { (key, value) ->
        val kind = when (value) {
            is Boolean -> "yes/no"
            is Int -> "whole"
            is Float -> "number"
            is String -> "word"
            else -> return@mapNotNull null
        }
        "$kind ${key.name} $value"
    }.joinToString("\n")

    /** Takes over what [write] has written. What cannot be understood is left as it would be in a new app. */
    internal suspend fun restore(text: String) {
        val found = mutablePreferencesOf()
        for (line in text.lines()) {
            val (kind, name, value) = line.split(' ', limit = 3).takeIf { it.size == 3 } ?: continue
            when (kind) {
                "yes/no" -> found[booleanPreferencesKey(name)] = value.toBooleanStrictOrNull() ?: continue
                "whole" -> found[intPreferencesKey(name)] = value.toIntOrNull() ?: continue
                "number" -> found[floatPreferencesKey(name)] = value.toFloatOrNull() ?: continue
                "word" -> found[stringPreferencesKey(name)] = value
            }
        }
        val settings = try {
            read(found)
        } catch (_: ClassCastException) {
            return
        }
        update { settings }
    }

    private fun read(preferences: Preferences): Settings {
        val defaults = Settings()
        return Settings(
            themeMode = preferences.enum(Keys.themeMode, defaults.themeMode),
            appColors = preferences.enum(Keys.appColors, defaults.appColors),
            tiltedBoard = preferences[Keys.tiltedBoard] ?: defaults.tiltedBoard,
            boardAngle = preferences[Keys.boardAngle] ?: defaults.boardAngle,
            boardColors = preferences.enum(Keys.boardColors, defaults.boardColors),
            customLightSquare = preferences[Keys.customLight] ?: defaults.customLightSquare,
            customDarkSquare = preferences[Keys.customDark] ?: defaults.customDarkSquare,
            pieceStyle = preferences.enum(Keys.pieceStyle, defaults.pieceStyle),
            carvedStyle = preferences.enum(Keys.carvedStyle, defaults.carvedStyle),
            notation = preferences.enum(Keys.notation, defaults.notation),
            showCoordinates = preferences[Keys.coordinates] ?: defaults.showCoordinates,
            showLegalMoves = preferences[Keys.legalMoves] ?: defaults.showLegalMoves,
            animateMoves = preferences[Keys.animate] ?: defaults.animateMoves,
            captures = preferences.enum(Keys.captures, defaults.captures),
            hapticFeedback = preferences[Keys.haptics] ?: defaults.hapticFeedback,
            sounds = preferences.enum(Keys.sounds, defaults.sounds),
            hootsVoice = preferences[Keys.hootsVoice] ?: defaults.hootsVoice,
            hootTalks = preferences[Keys.hootTalks] ?: defaults.hootTalks,
            hootStyle = preferences.enum(Keys.hootStyle, defaults.hootStyle),
            talkingPace = preferences.enum(Keys.talkingPace, defaults.talkingPace),
            textScale = preferences[Keys.textScale] ?: defaults.textScale,
            coachDetail = preferences.enum(Keys.coachDetail, defaults.coachDetail),
            coaching = preferences.enum(Keys.coaching, defaults.coaching),
            experience = preferences[Keys.experience]?.let { name -> Experience.entries.firstOrNull { it.name == name } },
            dailyMinutes = preferences[Keys.dailyMinutes] ?: defaults.dailyMinutes,
            askConfidence = preferences[Keys.askConfidence] ?: defaults.askConfidence,
            reminders = preferences.enum(Keys.reminders, defaults.reminders),
            reminderTime = preferences.enum(Keys.reminderTime, defaults.reminderTime),
            hasAnsweredReminders = preferences[Keys.hasAnsweredReminders] ?: defaults.hasAnsweredReminders,
            batterySaving = preferences.enum(Keys.batterySaving, defaults.batterySaving),
            updates = preferences.enum(Keys.updates, defaults.updates),
            updatesOnMobileData = preferences[Keys.updatesOnMobileData] ?: defaults.updatesOnMobileData,
        )
    }

    /** Falls back to [default] if the stored name no longer exists, for example after a downgrade. */
    private inline fun <reified T : Enum<T>> Preferences.enum(key: Preferences.Key<String>, default: T): T =
        this[key]?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: default

    private object Keys {
        val themeMode = stringPreferencesKey("theme_mode")

        // Named anew with the redesign, so that everyone gets to see it once. Older choices are still on offer.
        val appColors = stringPreferencesKey("theme_colors")
        val tiltedBoard = booleanPreferencesKey("tilted_board")
        val boardAngle = intPreferencesKey("board_angle")
        val boardColors = stringPreferencesKey("board_theme")
        val customLight = intPreferencesKey("custom_light_square")
        val customDark = intPreferencesKey("custom_dark_square")
        val pieceStyle = stringPreferencesKey("piece_style")
        val carvedStyle = stringPreferencesKey("carved_style")
        val notation = stringPreferencesKey("notation")
        val coordinates = booleanPreferencesKey("show_coordinates")
        val legalMoves = booleanPreferencesKey("show_legal_moves")
        val animate = booleanPreferencesKey("animate_moves")
        val captures = stringPreferencesKey("captures")
        val haptics = booleanPreferencesKey("haptic_feedback")
        val sounds = stringPreferencesKey("sounds")
        val hootsVoice = booleanPreferencesKey("hoots_voice")
        val hootTalks = booleanPreferencesKey("hoot_talks")
        val hootStyle = stringPreferencesKey("hoot_style")
        val talkingPace = stringPreferencesKey("talking_pace")
        val textScale = floatPreferencesKey("text_scale")
        val coachDetail = stringPreferencesKey("coach_detail")
        val coaching = stringPreferencesKey("coaching")
        val experience = stringPreferencesKey("experience")
        val dailyMinutes = intPreferencesKey("daily_minutes")
        val askConfidence = booleanPreferencesKey("ask_confidence")
        val reminders = stringPreferencesKey("reminders")
        val reminderTime = stringPreferencesKey("reminder_time")
        val hasAnsweredReminders = booleanPreferencesKey("has_answered_reminders")
        val batterySaving = stringPreferencesKey("battery_saving")
        val updates = stringPreferencesKey("updates")
        val updatesOnMobileData = booleanPreferencesKey("updates_on_mobile_data")
    }
}
