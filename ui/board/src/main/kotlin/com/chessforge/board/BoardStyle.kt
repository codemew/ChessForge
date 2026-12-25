package com.chessforge.board

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.chessforge.chess.Piece

/** Colours of the board itself. They do not change with the app's light or dark theme. */
@Immutable
data class BoardPalette(
    val light: Color,
    val dark: Color,
    /** Tint over the two squares of the last move. */
    val lastMove: Color = Color(0x73C9B02F),
    /** Tint under the piece picked up. */
    val selected: Color = Color(0x994F9E87),
    /** Dots and rings on squares the selected piece can reach. */
    val target: Color = Color(0x59122B24),
    val check: Color = Color(0xFFD23B26),
) {
    companion object {
        val Boxwood = BoardPalette(Color(0xFFE8D3AE), Color(0xFFA9784F))
        val Slate = BoardPalette(Color(0xFFDDE3E7), Color(0xFF7F95A5))
        val Sage = BoardPalette(Color(0xFFE6E9DA), Color(0xFF7D9A7B))

        /** Near-black on white, for low vision and bright sunlight. */
        val HighContrast = BoardPalette(
            light = Color(0xFFFFFFFF),
            dark = Color(0xFF5E6B73),
            lastMove = Color(0x99FFC400),
            selected = Color(0xCC00A37A),
            target = Color(0xB3000000),
        )
    }
}

@Immutable
enum class PieceSet(private val drawables: IntArray) {
    STAUNTON(
        intArrayOf(
            R.drawable.piece_staunton_white_pawn, R.drawable.piece_staunton_white_knight,
            R.drawable.piece_staunton_white_bishop, R.drawable.piece_staunton_white_rook,
            R.drawable.piece_staunton_white_queen, R.drawable.piece_staunton_white_king,
            R.drawable.piece_staunton_black_pawn, R.drawable.piece_staunton_black_knight,
            R.drawable.piece_staunton_black_bishop, R.drawable.piece_staunton_black_rook,
            R.drawable.piece_staunton_black_queen, R.drawable.piece_staunton_black_king,
        ),
    ),
    CLASSIC(
        intArrayOf(
            R.drawable.piece_classic_white_pawn, R.drawable.piece_classic_white_knight,
            R.drawable.piece_classic_white_bishop, R.drawable.piece_classic_white_rook,
            R.drawable.piece_classic_white_queen, R.drawable.piece_classic_white_king,
            R.drawable.piece_classic_black_pawn, R.drawable.piece_classic_black_knight,
            R.drawable.piece_classic_black_bishop, R.drawable.piece_classic_black_rook,
            R.drawable.piece_classic_black_queen, R.drawable.piece_classic_black_king,
        ),
    ),
    PRINT(
        intArrayOf(
            R.drawable.piece_print_white_pawn, R.drawable.piece_print_white_knight,
            R.drawable.piece_print_white_bishop, R.drawable.piece_print_white_rook,
            R.drawable.piece_print_white_queen, R.drawable.piece_print_white_king,
            R.drawable.piece_print_black_pawn, R.drawable.piece_print_black_knight,
            R.drawable.piece_print_black_bishop, R.drawable.piece_print_black_rook,
            R.drawable.piece_print_black_queen, R.drawable.piece_print_black_king,
        ),
    ),
    SOFT(
        intArrayOf(
            R.drawable.piece_soft_white_pawn, R.drawable.piece_soft_white_knight,
            R.drawable.piece_soft_white_bishop, R.drawable.piece_soft_white_rook,
            R.drawable.piece_soft_white_queen, R.drawable.piece_soft_white_king,
            R.drawable.piece_soft_black_pawn, R.drawable.piece_soft_black_knight,
            R.drawable.piece_soft_black_bishop, R.drawable.piece_soft_black_rook,
            R.drawable.piece_soft_black_queen, R.drawable.piece_soft_black_king,
        ),
    );

    @DrawableRes
    internal fun drawable(piece: Piece): Int = drawables[piece.ordinal]
}

@Immutable
data class BoardStyle(
    val palette: BoardPalette = BoardPalette.Boxwood,
    val pieces: PieceSet = PieceSet.STAUNTON,
    val showCoordinates: Boolean = true,
    val showLegalMoves: Boolean = true,
    val animateMoves: Boolean = true,
    val hapticFeedback: Boolean = true,
)

/** How moves are written: with piece letters, or with figurines that need no translation. */
enum class MoveNotation { LETTERS, FIGURINES }

/** The player's board appearance, provided once at the root of the app. */
val LocalBoardStyle = staticCompositionLocalOf { BoardStyle() }

val LocalMoveNotation = staticCompositionLocalOf { MoveNotation.LETTERS }

/** Writes [san] in this notation. */
fun MoveNotation.write(san: String): String = when (this) {
    MoveNotation.LETTERS -> san
    MoveNotation.FIGURINES -> buildString {
        for (char in san) append(FIGURINES[char] ?: char)
    }
}

// Castling is spelled with the letter O, so no other capital in SAN collides with a piece letter.
private val FIGURINES = mapOf('K' to '♔', 'Q' to '♕', 'R' to '♖', 'B' to '♗', 'N' to '♘')
