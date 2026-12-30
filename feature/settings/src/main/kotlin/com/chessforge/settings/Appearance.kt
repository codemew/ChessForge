package com.chessforge.settings

import androidx.compose.ui.graphics.Color
import com.chessforge.board.BoardPalette
import com.chessforge.board.BoardStyle
import com.chessforge.board.CaptureStyle
import com.chessforge.board.MoveNotation
import com.chessforge.board.PieceMaterial
import com.chessforge.board.PieceSet
import com.chessforge.coach.Detail
import com.chessforge.data.AppColors
import com.chessforge.data.BoardColors
import com.chessforge.data.CaptureAnimation
import com.chessforge.data.CarvedStyle
import com.chessforge.data.CoachDetail
import com.chessforge.data.Notation
import com.chessforge.data.PieceStyle
import com.chessforge.data.Settings
import com.chessforge.design.ColorTheme
import com.chessforge.player.Level

/** Turns stored preferences into what the board draws. */
fun Settings.toBoardStyle(): BoardStyle = BoardStyle(
    palette = palette(boardColors),
    pieces = pieceStyle.toPieceSet(),
    material = carvedStyle.toMaterial(),
    showCoordinates = showCoordinates,
    showLegalMoves = showLegalMoves,
    animateMoves = animateMoves,
    hapticFeedback = hapticFeedback,
    isTilted = tiltedBoard,
    angle = boardAngle.toFloat().coerceIn(BoardStyle.Angles),
    varied = if (boardColors == BoardColors.VARIED) BoardPalette.Varied else emptyList(),
    captures = captures.toCaptureStyle(),
)

private fun CaptureAnimation.toCaptureStyle(): CaptureStyle = when (this) {
    CaptureAnimation.AUTOMATIC -> CaptureStyle.AUTOMATIC
    CaptureAnimation.SPOTLIGHT -> CaptureStyle.SPOTLIGHT
    CaptureAnimation.LEAP -> CaptureStyle.LEAP
    CaptureAnimation.ARROW -> CaptureStyle.ARROW
    CaptureAnimation.DUEL -> CaptureStyle.DUEL
    CaptureAnimation.CARRIED_OFF -> CaptureStyle.CARRIED_OFF
    CaptureAnimation.QUICK -> CaptureStyle.QUICK
}

fun Settings.toMoveNotation(): MoveNotation = when (notation) {
    Notation.LETTERS -> MoveNotation.LETTERS
    Notation.FIGURINES -> MoveNotation.FIGURINES
}

internal fun Settings.palette(colors: BoardColors): BoardPalette = when (colors) {
    BoardColors.VARIED, BoardColors.BOXWOOD -> BoardPalette.Boxwood
    BoardColors.WALNUT -> BoardPalette.Walnut
    BoardColors.ROSEWOOD -> BoardPalette.Rosewood
    BoardColors.DUNE -> BoardPalette.Dune
    BoardColors.TOURNAMENT -> BoardPalette.Tournament
    BoardColors.SAGE -> BoardPalette.Sage
    BoardColors.OCEAN -> BoardPalette.Ocean
    BoardColors.ROYAL -> BoardPalette.Royal
    BoardColors.SLATE -> BoardPalette.Slate
    BoardColors.HEATHER -> BoardPalette.Heather
    BoardColors.CANDY -> BoardPalette.Candy
    BoardColors.MARBLE -> BoardPalette.Marble
    BoardColors.MIDNIGHT -> BoardPalette.Midnight
    BoardColors.HIGH_CONTRAST -> BoardPalette.HighContrast
    BoardColors.GRANITE -> BoardPalette.Granite
    BoardColors.JADE -> BoardPalette.Jade
    BoardColors.PORCELAIN -> BoardPalette.Porcelain
    BoardColors.SILVER -> BoardPalette.Silver
    BoardColors.GOLD -> BoardPalette.Gold
    BoardColors.GLASS -> BoardPalette.Glass
    BoardColors.FROST -> BoardPalette.Frost
    BoardColors.CUSTOM -> BoardPalette(Color(customLightSquare), Color(customDarkSquare))
}

fun AppColors.toColorTheme(): ColorTheme = when (this) {
    AppColors.VIOLET -> ColorTheme.VIOLET
    AppColors.VERDIGRIS -> ColorTheme.VERDIGRIS
    AppColors.INK -> ColorTheme.INK
    AppColors.WALNUT -> ColorTheme.WALNUT
    AppColors.MOSS -> ColorTheme.MOSS
    AppColors.PLUM -> ColorTheme.PLUM
    AppColors.MONOCHROME -> ColorTheme.MONOCHROME
}

/** @param strength how strong the player's games are, or null while that is not known. */
fun CoachDetail.toDetail(strength: Level?): Detail = when (this) {
    CoachDetail.AUTOMATIC -> when (strength) {
        Level.BEGINNER -> Detail.SIMPLE
        null, Level.DEVELOPING, Level.INTERMEDIATE -> Detail.STANDARD
        Level.ADVANCED -> Detail.ADVANCED
        Level.EXPERT -> Detail.EXPERT
    }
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

internal fun CarvedStyle.toMaterial(): PieceMaterial = when (this) {
    CarvedStyle.IVORY -> PieceMaterial.IVORY
    CarvedStyle.WOOD -> PieceMaterial.WOOD
    CarvedStyle.SILVER -> PieceMaterial.SILVER
    CarvedStyle.GOLD -> PieceMaterial.GOLD
    CarvedStyle.MARBLE -> PieceMaterial.MARBLE
    CarvedStyle.GRANITE -> PieceMaterial.GRANITE
    CarvedStyle.JADE -> PieceMaterial.JADE
    CarvedStyle.PORCELAIN -> PieceMaterial.PORCELAIN
    CarvedStyle.GLASS -> PieceMaterial.GLASS
    CarvedStyle.FROST -> PieceMaterial.FROST
    CarvedStyle.CLUB -> PieceMaterial.CLUB
}
