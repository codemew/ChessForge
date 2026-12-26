package com.chessforge.play

import androidx.annotation.StringRes
import com.chessforge.design.Art
import com.chessforge.game.GameMode
import com.chessforge.game.Style

@get:StringRes
val Style.label: Int
    get() = when (this) {
        Style.UNIVERSAL -> R.string.play_style_universal
        Style.MATERIALIST -> R.string.play_style_materialist
        Style.ATTACKER -> R.string.play_style_attacker
        Style.DEFENDER -> R.string.play_style_defender
        Style.HUNTER -> R.string.play_style_hunter
        Style.INITIATIVE -> R.string.play_style_initiative
        Style.GAMBITEER -> R.string.play_style_gambiteer
        Style.TRAPPER -> R.string.play_style_trapper
        Style.ENDGAME -> R.string.play_style_endgame
        Style.POSITIONAL -> R.string.play_style_positional
        Style.COUNTERATTACKER -> R.string.play_style_counterattacker
        Style.SQUEEZER -> R.string.play_style_squeezer
        Style.TWIN -> R.string.play_style_twin
    }

/** What it does, and what helps against it. */
@get:StringRes
internal val Style.about: Int
    get() = when (this) {
        Style.UNIVERSAL -> R.string.play_style_universal_detail
        Style.MATERIALIST -> R.string.play_style_materialist_detail
        Style.ATTACKER -> R.string.play_style_attacker_detail
        Style.DEFENDER -> R.string.play_style_defender_detail
        Style.HUNTER -> R.string.play_style_hunter_detail
        Style.INITIATIVE -> R.string.play_style_initiative_detail
        Style.GAMBITEER -> R.string.play_style_gambiteer_detail
        Style.TRAPPER -> R.string.play_style_trapper_detail
        Style.ENDGAME -> R.string.play_style_endgame_detail
        Style.POSITIONAL -> R.string.play_style_positional_detail
        Style.COUNTERATTACKER -> R.string.play_style_counterattacker_detail
        Style.SQUEEZER -> R.string.play_style_squeezer_detail
        Style.TWIN -> R.string.play_style_twin_detail
    }

/** The Twin is the same creature at every level. */
val GameMode.VersusComputer.art: Art get() = if (style == Style.TWIN) Art.PARROT else level.opponent.art

@get:StringRes
val GameMode.VersusComputer.label: Int get() = if (style == Style.TWIN) R.string.play_name_twin else level.opponent.label

@get:StringRes
internal val GameMode.VersusComputer.greeting: Int get() = if (style == Style.TWIN) R.string.play_greeting_twin else level.opponent.greeting
