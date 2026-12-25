package com.chessforge.settings

import androidx.compose.ui.graphics.Color
import com.chessforge.board.BoardPalette
import com.chessforge.board.BoardStyle
import com.chessforge.board.MoveNotation
import com.chessforge.board.PieceSet
import com.chessforge.coach.Detail
import com.chessforge.data.AppColors
import com.chessforge.data.BoardColors
import com.chessforge.data.CoachDetail
import com.chessforge.data.Notation
import com.chessforge.data.PieceStyle
import com.chessforge.data.Settings
import com.chessforge.design.ColorTheme

/** Turns stored preferences into what the board draws. */
fun Settings.toBoardStyle(): BoardStyle = BoardStyle(
    palette = palette(boardColors),
    pieces = pieceStyle.toPieceSet(),
    showCoordinates = showCoordinates,
    showLegalMoves = showLegalMoves,
    animateMoves = animateMoves,
    hapticFeedback = hapticFeedback,
)

fun Settings.toMoveNotation(): MoveNotation = when (notation) {
    Notation.LETTERS -> MoveNotation.LETTERS
    Notation.FIGURINES -> MoveNotation.FIGURINES
}

internal fun Settings.palette(colors: BoardColors): BoardPalette = when (colors) {
    BoardColors.BOXWOOD -> BoardPalette.Boxwood
    BoardColors.WALNUT -> BoardPalette.Walnut
    BoardColors.ROSEWOOD -> BoardPalette.Rosewood
    BoardColors.DUNE -> BoardPalette.Dune
    BoardColors.TOURNAMENT -> BoardPalette.Tournament
    BoardColors.SAGE -> BoardPalette.Sage
    BoardColors.OCEAN -> BoardPalette.Ocean
    BoardColors.SLATE -> BoardPalette.Slate
    BoardColors.HEATHER -> BoardPalette.Heather
    BoardColors.MARBLE -> BoardPalette.Marble
    BoardColors.MIDNIGHT -> BoardPalette.Midnight
    BoardColors.HIGH_CONTRAST -> BoardPalette.HighContrast
    BoardColors.CUSTOM -> BoardPalette(Color(customLightSquare), Color(customDarkSquare))
}

fun AppColors.toColorTheme(): ColorTheme = when (this) {
    AppColors.VERDIGRIS -> ColorTheme.VERDIGRIS
    AppColors.INK -> ColorTheme.INK
    AppColors.WALNUT -> ColorTheme.WALNUT
    AppColors.MOSS -> ColorTheme.MOSS
    AppColors.PLUM -> ColorTheme.PLUM
    AppColors.MONOCHROME -> ColorTheme.MONOCHROME
}

fun CoachDetail.toDetail(): Detail = when (this) {
    CoachDetail.SIMPLE -> Detail.SIMPLE
    CoachDetail.STANDARD -> Detail.STANDARD
    CoachDetail.ADVANCED -> Detail.ADVANCED
    CoachDetail.EXPERT -> Detail.EXPERT
}

internal fun PieceStyle.toPieceSet(): PieceSet = when (this) {
    PieceStyle.STAUNTON -> PieceSet.STAUNTON
    PieceStyle.CLASSIC -> PieceSet.CLASSIC
    PieceStyle.PRINT -> PieceSet.PRINT
    PieceStyle.SOFT -> PieceSet.SOFT
}
