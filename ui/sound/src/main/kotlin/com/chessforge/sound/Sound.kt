package com.chessforge.sound

import androidx.annotation.RawRes

/**
 * Every sound there is, composed by tools/sounds.py.
 *
 * Several may be due at the same moment: whoever presses a button that leads back hears one thing and not two. Then only
 * the one furthest down this list is heard, so what says more comes later.
 *
 * @property isOfTheGame whether it belongs to the board and the game on it, and not to the app around them.
 */
enum class Sound(@RawRes internal val file: Int, val isOfTheGame: Boolean = false) {
    /** Anything that can be touched and has no sound of its own. */
    TAP(R.raw.sound_tap),

    /** A card that leads to another page. */
    PAGE(R.raw.sound_page),
    BACK(R.raw.sound_back),
    TAB(R.raw.sound_tab),

    /** One of several. */
    CHOOSE(R.raw.sound_choose),
    ON(R.raw.sound_on),
    OFF(R.raw.sound_off),

    /** The one action a screen is about. */
    GO(R.raw.sound_go),
    REMOVE(R.raw.sound_remove),

    /** An arrow or a ring is drawn on the board, or something is noted. */
    MARK(R.raw.sound_mark),

    LIFT(R.raw.sound_lift, true),

    /** The piece cannot go there. */
    IMPOSSIBLE(R.raw.sound_impossible, true),
    TICK(R.raw.sound_tick, true),

    /** Another position is put on the board. */
    SETUP(R.raw.sound_setup, true),
    UNDO(R.raw.sound_undo, true),

    /** A move of the side that sits on the far side of the board. */
    ANSWER(R.raw.sound_answer, true),
    MOVE(R.raw.sound_move, true),
    CASTLE(R.raw.sound_castle, true),
    CAPTURE(R.raw.sound_capture, true),
    PROMOTE(R.raw.sound_promote, true),
    CHECK(R.raw.sound_check, true),
    MATE(R.raw.sound_mate, true),
    HURRY(R.raw.sound_hurry, true),

    HINT(R.raw.sound_hint),

    /** At one of Professor Hoot's jokes. */
    LAUGH(R.raw.sound_laugh),
    CAREFUL(R.raw.sound_careful),
    TRAP(R.raw.sound_trap),

    /** Not yet. */
    WRONG(R.raw.sound_wrong),
    RIGHT(R.raw.sound_right),

    /** A task is done. */
    LEARNED(R.raw.sound_learned),

    /** A whole lesson or training is. */
    FINISHED(R.raw.sound_finished),

    START(R.raw.sound_start, true),
    DRAWN(R.raw.sound_drawn, true),
    LOST(R.raw.sound_lost, true),
    WON(R.raw.sound_won, true),
}
