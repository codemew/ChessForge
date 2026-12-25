package com.chessforge.settings

import androidx.compose.ui.graphics.Color
import com.chessforge.board.BoardPalette
import com.chessforge.board.BoardStyle
import com.chessforge.board.MoveNotation
import com.chessforge.board.PieceSet
import com.chessforge.data.BoardColors
import com.chessforge.data.Notation
import com.chessforge.data.PieceStyle
import com.chessforge.data.Settings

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
    BoardColors.SLATE -> BoardPalette.Slate
    BoardColors.SAGE -> BoardPalette.Sage
    BoardColors.HIGH_CONTRAST -> BoardPalette.HighContrast
    BoardColors.CUSTOM -> BoardPalette(Color(customLightSquare), Color(customDarkSquare))
}

internal fun PieceStyle.toPieceSet(): PieceSet = when (this) {
    PieceStyle.STAUNTON -> PieceSet.STAUNTON
    PieceStyle.CLASSIC -> PieceSet.CLASSIC
    PieceStyle.PRINT -> PieceSet.PRINT
    PieceStyle.SOFT -> PieceSet.SOFT
}
