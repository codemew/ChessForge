package com.chessforge.learn

import androidx.annotation.StringRes
import com.chessforge.player.Ability

@get:StringRes
val Ability.label: Int
    get() = when (this) {
        Ability.OPENINGS -> R.string.learn_ability_openings
        Ability.TACTICS -> R.string.learn_ability_tactics
        Ability.POSITION -> R.string.learn_ability_position
        Ability.CALCULATION -> R.string.learn_ability_calculation
        Ability.DEFENCE -> R.string.learn_ability_defence
        Ability.ENDGAMES -> R.string.learn_ability_endgames
        Ability.PAWNS -> R.string.learn_ability_pawns
        Ability.PLANNING -> R.string.learn_ability_planning
        Ability.PATTERNS -> R.string.learn_ability_patterns
        Ability.VISION -> R.string.learn_ability_vision
        Ability.TIME -> R.string.learn_ability_time
        Ability.DECISIONS -> R.string.learn_ability_decisions
    }

/** What it consists of. */
@get:StringRes
val Ability.detail: Int
    get() = when (this) {
        Ability.OPENINGS -> R.string.learn_ability_openings_detail
        Ability.TACTICS -> R.string.learn_ability_tactics_detail
        Ability.POSITION -> R.string.learn_ability_position_detail
        Ability.CALCULATION -> R.string.learn_ability_calculation_detail
        Ability.DEFENCE -> R.string.learn_ability_defence_detail
        Ability.ENDGAMES -> R.string.learn_ability_endgames_detail
        Ability.PAWNS -> R.string.learn_ability_pawns_detail
        Ability.PLANNING -> R.string.learn_ability_planning_detail
        Ability.PATTERNS -> R.string.learn_ability_patterns_detail
        Ability.VISION -> R.string.learn_ability_vision_detail
        Ability.TIME -> R.string.learn_ability_time_detail
        Ability.DECISIONS -> R.string.learn_ability_decisions_detail
    }
