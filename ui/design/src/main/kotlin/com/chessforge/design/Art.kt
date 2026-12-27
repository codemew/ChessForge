package com.chessforge.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp

/** The little pictures of the app: its teacher, its opponents and its signs. Fluent Emoji by Microsoft; the pawns are our own. */
enum class Art(@DrawableRes internal val picture: Int?) {
    /** Professor Hoot, who is never just a picture. */
    OWL(null),
    CHICK(R.drawable.art_chick),
    RABBIT(R.drawable.art_rabbit),
    HEDGEHOG(R.drawable.art_hedgehog),
    CAT(R.drawable.art_cat),
    FOX(R.drawable.art_fox),
    WOLF(R.drawable.art_wolf),
    EAGLE(R.drawable.art_eagle),
    TIGER(R.drawable.art_tiger),
    DRAGON(R.drawable.art_dragon),
    FISH(R.drawable.art_fish),
    PARROT(R.drawable.art_parrot),
    TROPHY(R.drawable.art_trophy),
    BULB(R.drawable.art_bulb),
    PUZZLE(R.drawable.art_puzzle),
    STAR(R.drawable.art_star),
    SWORDS(R.drawable.art_swords),
    COMPASS(R.drawable.art_compass),
    HANDSHAKE(R.drawable.art_handshake),
    FLAG(R.drawable.art_flag),
    CHART(R.drawable.art_chart),
    PAWN(R.drawable.art_pawn),
    CROWN(R.drawable.art_crown),
    GEAR(R.drawable.art_gear),
    BOOKS(R.drawable.art_books),
    STOPWATCH(R.drawable.art_stopwatch),
    TARGET(R.drawable.art_target),
    LENS(R.drawable.art_lens),
    SEEDLING(R.drawable.art_seedling),
    BRAIN(R.drawable.art_brain),
    WARNING(R.drawable.art_warning),
    PEOPLE(R.drawable.art_people),
    CALENDAR(R.drawable.art_calendar),
    PALETTE(R.drawable.art_palette),
    CHECK(R.drawable.art_check),
    HOURGLASS(R.drawable.art_hourglass),
    BACK(R.drawable.art_back),
    DIE(R.drawable.art_die),
    SCROLL(R.drawable.art_scroll),
    BOX(R.drawable.art_box),
    SHIELD(R.drawable.art_shield),
    TABLET(R.drawable.art_tablet),
    TRUMPET(R.drawable.art_trumpet),
}

/** Decoration beside words that say the same, so it is silent for a screen reader. */
@Composable
fun ArtImage(art: Art, size: Dp, modifier: Modifier = Modifier, alpha: Float = 1f) {
    if (art.picture == null) Hoot(Watching, size, modifier.alpha(alpha)) else Image(painterResource(art.picture), contentDescription = null, modifier.size(size), alpha = alpha)
}

private val Watching = listOf(Mood.WATCHING)
