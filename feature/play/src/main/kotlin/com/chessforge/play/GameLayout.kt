package com.chessforge.play

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min

/** A fold that divides the window, measured from the window's left edge ([isVertical]) or top edge. */
data class Hinge(val isVertical: Boolean, val start: Dp, val end: Dp)

/** Where the parts of the game screen go. [board] is always the width of the largest board that fits. */
sealed interface GameLayout {
    val board: Dp

    /** One column: opponent, board, you, moves, teacher, buttons. */
    data class Stacked(override val board: Dp) : GameLayout

    /** Board on the left, everything else beside it. */
    data class SideBySide(override val board: Dp, val panel: Dp) : GameLayout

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
    val Header = 56.dp
    val PlayerRow = 56.dp
    val Buttons = 68.dp
    val MoveRow = 48.dp
    val MinScoreSheet = 150.dp

    /** Too little to read even one full move in. */
    val ScoreSheetVanishes = 72.dp

    val MinPanel = 240.dp
    val MaxPanel = 420.dp

    /** Lower panels put both players side by side. */
    val LowPanel = 460.dp

    /** A smaller board is hard to touch accurately. */
    val MinBoard = 220.dp

    val StackedChrome = Header + PlayerRow * 2 + Buttons
}

/**
 * Picks the arrangement that gives the board the most space in a content area of [width] by [height].
 *
 * There are no device classes here. Tablets, foldables, phones, split screen and free-form windows all get
 * their layout from the same comparison, so a size nobody planned for still gets a sensible one.
 *
 * @param aspect height of the board for its width; a board that leans back is lower than it is wide.
 */
fun chooseGameLayout(width: Dp, height: Dp, hinge: Hinge? = null, aspect: Float = 1f): GameLayout = with(GameMetrics) {
    if (hinge != null) {
        if (hinge.isVertical) {
            val board = min(hinge.start - Gutter * 2, (height - PlayerRow * 2 - Gutter) / aspect)
            if (board >= MinBoard && width - hinge.end >= MinPanel) return GameLayout.Book(board, hinge)
        } else {
            val board = min(width - Gutter * 2, (hinge.start - Gutter) / aspect)
            if (board >= MinBoard && height - hinge.end >= StackedChrome) return GameLayout.Tabletop(board, hinge)
        }
    }

    // The teacher gets a place of its own wherever that does not make the board of a small phone smaller.
    val teacher = ((height - 600.dp) / 2).coerceIn(0.dp, 160.dp)
    val stacked = min(width, (height - StackedChrome - MoveRow - teacher) / aspect)
    val panel = (width * 0.34f).coerceIn(MinPanel, MaxPanel)
    val beside = min((height - Gutter * 2) / aspect, width - panel - Gutter * 3)
    when {
        max(stacked, beside) < MinBoard -> GameLayout.Scrolling(max(min(width, height / aspect), 0.dp))
        stacked >= beside -> GameLayout.Stacked(stacked)
        else -> GameLayout.SideBySide(beside, min(width - beside - Gutter * 3, MaxPanel))
    }
}
