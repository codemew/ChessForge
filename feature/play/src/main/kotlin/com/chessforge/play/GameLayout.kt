package com.chessforge.play

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min

/** A fold that divides the window, measured from the window's left edge ([isVertical]) or top edge. */
data class Hinge(val isVertical: Boolean, val start: Dp, val end: Dp)

/** Where the parts of the game screen go. [board] is always the side of the largest board that fits. */
sealed interface GameLayout {
    val board: Dp

    /**
     * Board on top, everything else below.
     *
     * @property scoreSheet whether there is room for the full score sheet; otherwise moves run along a
     *   single line and the sheet opens on request.
     */
    data class Stacked(override val board: Dp, val scoreSheet: Boolean) : GameLayout

    /** Board beside one panel. */
    data class SideBySide(override val board: Dp, val panel: Dp) : GameLayout

    /** Board in the middle with a panel on either side. */
    data class ThreePane(override val board: Dp, val panel: Dp) : GameLayout

    /** Half-open like a book: board left of the fold, panel right of it. */
    data class Book(override val board: Dp, val hinge: Hinge) : GameLayout

    /** Half-open like a laptop: board above the fold, controls below it. */
    data class Tabletop(override val board: Dp, val hinge: Hinge) : GameLayout

    /** Too small for board and controls together: the board fills the window and the rest scrolls. */
    data class Scrolling(override val board: Dp) : GameLayout
}

/** Heights and widths that the layout reserves. The composables use the same values. */
internal object GameMetrics {
    val Gutter = 12.dp
    val TitleBar = 56.dp
    val PlayerStrip = 52.dp
    val ControlBar = 56.dp
    val MoveStrip = 48.dp
    val MinScoreSheet = 160.dp

    /** Too little to read even one full move in. */
    val ScoreSheetVanishes = 72.dp

    val MinPanel = 240.dp
    val MaxPanel = 400.dp

    /** Below this height side panels cannot hold their contents without crowding. */
    val MinThreePaneHeight = 560.dp

    /** A smaller board is hard to touch accurately. */
    val MinBoard = 220.dp

    val StackedChrome = TitleBar + PlayerStrip * 2 + ControlBar
}

/**
 * Picks the arrangement that gives the board the most space in a content area of [width] by [height].
 *
 * There are no device classes here. Tablets, foldables, phones, split screen and free-form windows all get
 * their layout from the same comparison, so a size nobody planned for still gets a sensible one.
 */
fun chooseGameLayout(width: Dp, height: Dp, hinge: Hinge? = null): GameLayout = with(GameMetrics) {
    if (hinge != null) {
        if (hinge.isVertical) {
            val board = min(hinge.start - Gutter * 2, height - PlayerStrip * 2 - Gutter)
            if (board >= MinBoard && width - hinge.end >= MinPanel) return GameLayout.Book(board, hinge)
        } else {
            val board = min(width - Gutter * 2, hinge.start - Gutter)
            if (board >= MinBoard && height - hinge.end >= StackedChrome) return GameLayout.Tabletop(board, hinge)
        }
    }

    val stacked = min(width, height - StackedChrome - MoveStrip)
    val beside = min(height - Gutter * 2, width - MinPanel - Gutter * 3)
    when {
        max(stacked, beside) < MinBoard -> GameLayout.Scrolling(max(min(width, height), 0.dp))
        stacked >= beside -> GameLayout.Stacked(stacked, scoreSheet = height - stacked - StackedChrome >= MinScoreSheet)
        else -> {
            val halfRemainder = (width - beside - Gutter * 4) / 2
            if (halfRemainder >= MinPanel && height >= MinThreePaneHeight) {
                GameLayout.ThreePane(beside, min(halfRemainder, MaxPanel))
            } else {
                GameLayout.SideBySide(beside, min(width - beside - Gutter * 3, MaxPanel))
            }
        }
    }
}
