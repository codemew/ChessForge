package com.chessforge.sound

import androidx.annotation.RawRes

/** What Professor Hoot says without words, composed by tools/sounds.py: several calls for each of his moods, and three lengths of explaining. */
enum class Call(@RawRes internal vararg val files: Int) {
    /** Hello! */
    WAVING(R.raw.hoot_waving_1, R.raw.hoot_waving_2, R.raw.hoot_waving_3, R.raw.hoot_waving_4, R.raw.hoot_waving_5),

    /** Hm? */
    CURIOUS(R.raw.hoot_curious_1, R.raw.hoot_curious_2, R.raw.hoot_curious_3, R.raw.hoot_curious_4, R.raw.hoot_curious_5, R.raw.hoot_curious_6),
    THINKING(R.raw.hoot_thinking_1, R.raw.hoot_thinking_2, R.raw.hoot_thinking_3, R.raw.hoot_thinking_4),

    /** There! */
    POINTING(R.raw.hoot_pointing_1, R.raw.hoot_pointing_2, R.raw.hoot_pointing_3, R.raw.hoot_pointing_4, R.raw.hoot_pointing_5),
    PLEASED(R.raw.hoot_pleased_1, R.raw.hoot_pleased_2, R.raw.hoot_pleased_3, R.raw.hoot_pleased_4, R.raw.hoot_pleased_5, R.raw.hoot_pleased_6),
    DELIGHTED(R.raw.hoot_delighted_1, R.raw.hoot_delighted_2, R.raw.hoot_delighted_3, R.raw.hoot_delighted_4, R.raw.hoot_delighted_5),
    PROUD(R.raw.hoot_proud_1, R.raw.hoot_proud_2, R.raw.hoot_proud_3, R.raw.hoot_proud_4),
    LAUGHING(R.raw.hoot_laughing_1, R.raw.hoot_laughing_2, R.raw.hoot_laughing_3, R.raw.hoot_laughing_4, R.raw.hoot_laughing_5, R.raw.hoot_laughing_6),
    ALERT(R.raw.hoot_alert_1, R.raw.hoot_alert_2, R.raw.hoot_alert_3, R.raw.hoot_alert_4),
    SNEAKY(R.raw.hoot_sneaky_1, R.raw.hoot_sneaky_2, R.raw.hoot_sneaky_3, R.raw.hoot_sneaky_4),

    /** Oh dear. */
    WORRIED(R.raw.hoot_worried_1, R.raw.hoot_worried_2, R.raw.hoot_worried_3, R.raw.hoot_worried_4, R.raw.hoot_worried_5),

    /** Ooh! */
    WINCING(R.raw.hoot_wincing_1, R.raw.hoot_wincing_2, R.raw.hoot_wincing_3, R.raw.hoot_wincing_4, R.raw.hoot_wincing_5),
    SHOCKED(R.raw.hoot_shocked_1, R.raw.hoot_shocked_2, R.raw.hoot_shocked_3, R.raw.hoot_shocked_4, R.raw.hoot_shocked_5),
    SAD(R.raw.hoot_sad_1, R.raw.hoot_sad_2, R.raw.hoot_sad_3, R.raw.hoot_sad_4),

    /** There, there. */
    COMFORTING(R.raw.hoot_comforting_1, R.raw.hoot_comforting_2, R.raw.hoot_comforting_3, R.raw.hoot_comforting_4, R.raw.hoot_comforting_5),
    CELEBRATING(R.raw.hoot_celebrating_1, R.raw.hoot_celebrating_2, R.raw.hoot_celebrating_3, R.raw.hoot_celebrating_4, R.raw.hoot_celebrating_5),

    /** Really? */
    SKEPTICAL(R.raw.hoot_skeptical_1, R.raw.hoot_skeptical_2, R.raw.hoot_skeptical_3, R.raw.hoot_skeptical_4, R.raw.hoot_skeptical_5),
    BREATHLESS(R.raw.hoot_breathless_1, R.raw.hoot_breathless_2, R.raw.hoot_breathless_3),

    /** Phew. */
    RELIEVED(R.raw.hoot_relieved_1, R.raw.hoot_relieved_2, R.raw.hoot_relieved_3, R.raw.hoot_relieved_4),
    GLEEFUL(R.raw.hoot_gleeful_1, R.raw.hoot_gleeful_2, R.raw.hoot_gleeful_3, R.raw.hoot_gleeful_4, R.raw.hoot_gleeful_5),
    YAWNING(R.raw.hoot_yawning_1, R.raw.hoot_yawning_2, R.raw.hoot_yawning_3),
    ASLEEP(R.raw.hoot_asleep_1, R.raw.hoot_asleep_2),

    /** A few words. */
    SAYING(R.raw.hoot_saying_1, R.raw.hoot_saying_2, R.raw.hoot_saying_3, R.raw.hoot_saying_4, R.raw.hoot_saying_5),

    /** A sentence. */
    TELLING(R.raw.hoot_telling_1, R.raw.hoot_telling_2, R.raw.hoot_telling_3, R.raw.hoot_telling_4, R.raw.hoot_telling_5),

    /** Everything there is to know. */
    EXPLAINING(R.raw.hoot_explaining_1, R.raw.hoot_explaining_2, R.raw.hoot_explaining_3, R.raw.hoot_explaining_4, R.raw.hoot_explaining_5),
}
