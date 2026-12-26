package com.chessforge.progress

import androidx.annotation.StringRes
import com.chessforge.player.Level
import com.chessforge.player.Measure

/** A measure in words: what it is about, and what doing it more or less than usual looks like. */
internal class MeasureText(
    @get:StringRes val name: Int,
    /** For skills what they consist of, for habits what to do about them. */
    @get:StringRes val detail: Int,
    /** How to say that it happens more often than usual, and less often. The same as [name] for skills. */
    @get:StringRes val more: Int = name,
    @get:StringRes val less: Int = name,
)

internal val Measure.text: MeasureText
    get() = when (this) {
        Measure.OVERALL -> MeasureText(R.string.progress_overall, R.string.progress_overall_detail)
        Measure.OPENING -> MeasureText(R.string.progress_skill_opening, R.string.progress_skill_opening_detail)
        Measure.TACTICS -> MeasureText(R.string.progress_skill_tactics, R.string.progress_skill_tactics_detail)
        Measure.DEFENCE -> MeasureText(R.string.progress_skill_defence, R.string.progress_skill_defence_detail)
        Measure.FORESIGHT -> MeasureText(R.string.progress_skill_foresight, R.string.progress_skill_foresight_detail)
        Measure.ENDGAME -> MeasureText(R.string.progress_skill_endgame, R.string.progress_skill_endgame_detail)
        Measure.EARLY_QUEEN -> habit(R.string.progress_habit_queen_more, R.string.progress_habit_queen_less, R.string.progress_habit_queen_advice)
        Measure.KING_IN_CENTRE -> habit(R.string.progress_habit_castle_more, R.string.progress_habit_castle_less, R.string.progress_habit_castle_advice)
        Measure.EDGE_PAWNS -> habit(R.string.progress_habit_edge_more, R.string.progress_habit_edge_less, R.string.progress_habit_edge_advice)
        Measure.KING_SHIELD -> habit(R.string.progress_habit_shield_more, R.string.progress_habit_shield_less, R.string.progress_habit_shield_advice)
        Measure.TRADES -> habit(R.string.progress_habit_trades_more, R.string.progress_habit_trades_less, R.string.progress_habit_trades_advice)
        Measure.HASTY_CHECK -> habit(R.string.progress_habit_check_more, R.string.progress_habit_check_less, R.string.progress_habit_check_advice)
        Measure.LETS_WIN_SLIP -> habit(R.string.progress_habit_slip_more, R.string.progress_habit_slip_less, R.string.progress_habit_slip_advice)
        Measure.SECOND_MISTAKE -> habit(R.string.progress_habit_second_more, R.string.progress_habit_second_less, R.string.progress_habit_second_advice)
        Measure.QUICK_MISTAKE -> habit(R.string.progress_habit_quick_more, R.string.progress_habit_quick_less, R.string.progress_habit_quick_advice)
        Measure.SHARP_CHOICE -> habit(R.string.progress_habit_sharp_more, R.string.progress_habit_sharp_less, R.string.progress_habit_sharp_advice)
        Measure.EARLY_ATTACK -> habit(R.string.progress_habit_attack_more, R.string.progress_habit_attack_less, R.string.progress_habit_attack_advice)
        Measure.RETREAT -> habit(R.string.progress_habit_retreat_more, R.string.progress_habit_retreat_less, R.string.progress_habit_retreat_advice)
        Measure.IN_OPEN -> MeasureText(R.string.progress_terrain_open, R.string.progress_terrain_open_detail)
        Measure.IN_CLOSED -> MeasureText(R.string.progress_terrain_closed, R.string.progress_terrain_closed_detail)
        Measure.KINGS_APART -> MeasureText(R.string.progress_terrain_apart, R.string.progress_terrain_apart_detail)
        Measure.WITHOUT_QUEENS -> MeasureText(R.string.progress_terrain_queenless, R.string.progress_terrain_queenless_detail)
        Measure.GETS_OPEN -> MeasureText(R.string.progress_terrain_open, R.string.progress_terrain_open_detail)
        Measure.GETS_CLOSED -> MeasureText(R.string.progress_terrain_closed, R.string.progress_terrain_closed_detail)
        Measure.GETS_KINGS_APART -> MeasureText(R.string.progress_terrain_apart, R.string.progress_terrain_apart_detail)
        Measure.GETS_WITHOUT_QUEENS -> MeasureText(R.string.progress_terrain_queenless, R.string.progress_terrain_queenless_detail)
    }

private fun habit(more: Int, less: Int, advice: Int) = MeasureText(more, advice, more, less)

@get:StringRes
internal val Level.label: Int
    get() = when (this) {
        Level.BEGINNER -> R.string.progress_level_beginner
        Level.DEVELOPING -> R.string.progress_level_developing
        Level.INTERMEDIATE -> R.string.progress_level_intermediate
        Level.ADVANCED -> R.string.progress_level_advanced
        Level.EXPERT -> R.string.progress_level_expert
    }
