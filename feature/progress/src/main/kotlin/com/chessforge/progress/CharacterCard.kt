package com.chessforge.progress

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.chessforge.design.Mood
import com.chessforge.design.Quiet
import com.chessforge.design.SectionCard
import com.chessforge.player.Character
import com.chessforge.player.Habit
import com.chessforge.player.Measure

/** What the player's chess is like: taste, home ground, thin ice, and what has been put right. Everything opens its moves. */
@Composable
internal fun CharacterCard(state: ProgressState, onShow: (Measure, Boolean) -> Unit) {
    val player = state.player
    val character = player.character
    SectionCard(stringResource(R.string.progress_character), hoot = listOf(if (character == null) Mood.CURIOUS else Mood.PLEASED, Mood.WATCHING)) {
        if (character == null) Quiet(stringResource(R.string.progress_character_none)) else {
            val (kind, habit) = character
            Text(stringResource(kind.label), style = MaterialTheme.typography.headlineSmall)
            Statement(stringResource(kind.detail), null, numbers(habit), habit.trend) { onShow(habit.measure, habit.isMore) }
        }
        player.homeGround?.let { skill ->
            Statement(stringResource(R.string.progress_home_ground, stringResource(skill.measure.text.name)), null, numbers(skill), skill.trend, onClick = null)
        }
        player.thinIce?.let { skill ->
            Statement(stringResource(R.string.progress_thin_ice, stringResource(skill.measure.text.name)), stringResource(skill.measure.text.detail), numbers(skill), skill.trend) { onShow(skill.measure, true) }
        }
        for (taste in player.tastes.take(MOST_TASTES)) {
            Statement(stringResource(if (taste.isMore) R.string.progress_taste_more else R.string.progress_taste_less, stringResource(taste.measure.text.name)), null, tasteNumbers(taste), taste.trend, onClick = null)
        }
        for (measure in player.corrected) Statement(stringResource(R.string.progress_corrected, stringResource(measure.text.more)), stringResource(R.string.progress_corrected_detail), "", null, onClick = null)
        val heeded = state.heeded
        if (heeded.occasions >= MIN_STOPPED) Quiet(pluralStringResource(R.plurals.progress_heeded, heeded.occasions, heeded.hits, heeded.occasions))
    }
}

@Composable
private fun tasteNumbers(taste: Habit): String =
    pluralStringResource(R.plurals.progress_taste_games, taste.count.occasions, taste.count.hits, taste.count.occasions) + " " +
        stringResource(R.string.progress_usual, taste.count.share.percent, taste.usual.percent)

private const val MOST_TASTES = 2
private const val MIN_STOPPED = 5

@get:StringRes
private val Character.label: Int
    get() = when (this) {
        Character.FIGHTER -> R.string.progress_character_fighter
        Character.TRADER -> R.string.progress_character_trader
        Character.KEEPER -> R.string.progress_character_keeper
        Character.GUARDIAN -> R.string.progress_character_guardian
        Character.SPRINTER -> R.string.progress_character_sprinter
        Character.PATIENT -> R.string.progress_character_patient
    }

@get:StringRes
private val Character.detail: Int
    get() = when (this) {
        Character.FIGHTER -> R.string.progress_character_fighter_detail
        Character.TRADER -> R.string.progress_character_trader_detail
        Character.KEEPER -> R.string.progress_character_keeper_detail
        Character.GUARDIAN -> R.string.progress_character_guardian_detail
        Character.SPRINTER -> R.string.progress_character_sprinter_detail
        Character.PATIENT -> R.string.progress_character_patient_detail
    }
