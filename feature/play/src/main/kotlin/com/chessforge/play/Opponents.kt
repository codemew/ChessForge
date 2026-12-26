package com.chessforge.play

import androidx.annotation.StringRes
import com.chessforge.design.Art
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Style

/**
 * The ten levels as someone to play against. All of them are Stockfish, held back to their level.
 *
 * @property nature how they play unless they are asked for something else.
 */
enum class Opponent(val level: ComputerLevel, val nature: Style, val art: Art, @StringRes val label: Int, @StringRes internal val greeting: Int) {
    PIP(ComputerLevel.LEVEL_1, Style.MATERIALIST, Art.CHICK, R.string.play_name_pip, R.string.play_greeting_pip),
    CLOVER(ComputerLevel.LEVEL_2, Style.UNIVERSAL, Art.RABBIT, R.string.play_name_clover, R.string.play_greeting_clover),
    BRAMBLE(ComputerLevel.LEVEL_3, Style.DEFENDER, Art.HEDGEHOG, R.string.play_name_bramble, R.string.play_greeting_bramble),
    MISO(ComputerLevel.LEVEL_4, Style.HUNTER, Art.CAT, R.string.play_name_miso, R.string.play_greeting_miso),
    REYNARD(ComputerLevel.LEVEL_5, Style.TRAPPER, Art.FOX, R.string.play_name_reynard, R.string.play_greeting_reynard),
    ASH(ComputerLevel.LEVEL_6, Style.ATTACKER, Art.WOLF, R.string.play_name_ash, R.string.play_greeting_ash),
    TALON(ComputerLevel.LEVEL_7, Style.POSITIONAL, Art.EAGLE, R.string.play_name_talon, R.string.play_greeting_talon),
    SABER(ComputerLevel.LEVEL_8, Style.INITIATIVE, Art.TIGER, R.string.play_name_saber, R.string.play_greeting_saber),
    SAGE(ComputerLevel.LEVEL_9, Style.SQUEEZER, Art.DRAGON, R.string.play_name_sage, R.string.play_greeting_sage),
    STOCKFISH(ComputerLevel.LEVEL_10, Style.UNIVERSAL, Art.FISH, R.string.play_name_stockfish, R.string.play_greeting_stockfish),
}

val ComputerLevel.opponent: Opponent get() = Opponent.entries[ordinal]
