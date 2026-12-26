package com.chessforge.play

import androidx.annotation.StringRes
import com.chessforge.design.Art
import com.chessforge.game.ComputerLevel

/** The ten levels as someone to play against. All of them are Stockfish, held back to their level. */
enum class Opponent(val level: ComputerLevel, val art: Art, @StringRes val label: Int, @StringRes internal val greeting: Int) {
    PIP(ComputerLevel.LEVEL_1, Art.CHICK, R.string.play_name_pip, R.string.play_greeting_pip),
    CLOVER(ComputerLevel.LEVEL_2, Art.RABBIT, R.string.play_name_clover, R.string.play_greeting_clover),
    BRAMBLE(ComputerLevel.LEVEL_3, Art.HEDGEHOG, R.string.play_name_bramble, R.string.play_greeting_bramble),
    MISO(ComputerLevel.LEVEL_4, Art.CAT, R.string.play_name_miso, R.string.play_greeting_miso),
    REYNARD(ComputerLevel.LEVEL_5, Art.FOX, R.string.play_name_reynard, R.string.play_greeting_reynard),
    ASH(ComputerLevel.LEVEL_6, Art.WOLF, R.string.play_name_ash, R.string.play_greeting_ash),
    TALON(ComputerLevel.LEVEL_7, Art.EAGLE, R.string.play_name_talon, R.string.play_greeting_talon),
    SABER(ComputerLevel.LEVEL_8, Art.TIGER, R.string.play_name_saber, R.string.play_greeting_saber),
    SAGE(ComputerLevel.LEVEL_9, Art.DRAGON, R.string.play_name_sage, R.string.play_greeting_sage),
    STOCKFISH(ComputerLevel.LEVEL_10, Art.FISH, R.string.play_name_stockfish, R.string.play_greeting_stockfish),
}

val ComputerLevel.opponent: Opponent get() = Opponent.entries[ordinal]
