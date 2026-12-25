package com.chessforge.board

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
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
    /** Coordinates printed on the light squares. */
    val labelOnLight: Color = lerp(dark, Color.Black, 0.4f)

    /** Coordinates printed on the dark squares: pale, unless the square is too pale for that. */
    val labelOnDark: Color =
        lerp(light, Color.White, 0.6f).takeIf { it.luminance() + 0.05f >= 2.7f * (dark.luminance() + 0.05f) }
            ?: lerp(dark, Color.Black, 0.55f)

    companion object {
        // Highlights are tuned board by board: a tint that glows on boxwood disappears on green.
        private val Blue = Color(0xA63C7FC0)
        private val Green = Color(0xA63FA36B)
        private val Amber = Color(0x99E5B032)

        val Boxwood = BoardPalette(Color(0xFFE8D3AE), Color(0xFFA9784F))
        val Walnut = BoardPalette(
            light = Color(0xFFE3CBA6),
            dark = Color(0xFF8F6246),
            lastMove = Color(0x80D9BA2B),
            target = Color(0x66122B24),
        )
        val Dune = BoardPalette(Color(0xFFF5EAD4), Color(0xFFCDAA7A), lastMove = Color(0xA6E3B505))
        val Rosewood = BoardPalette(Color(0xFFEDD7C9), Color(0xFFA9685A))
        val Tournament = BoardPalette(Color(0xFFEDEBD3), Color(0xFF6A9460), selected = Blue)
        val Sage = BoardPalette(Color(0xFFE6E9DA), Color(0xFF7D9A7B), selected = Blue)
        val Ocean = BoardPalette(Color(0xFFD9E8EE), Color(0xFF5589AB), lastMove = Amber, selected = Color(0xB32E9E57))
        val Slate = BoardPalette(Color(0xFFDDE3E7), Color(0xFF7F95A5), lastMove = Amber, selected = Green)
        val Heather = BoardPalette(Color(0xFFE9E3EE), Color(0xFF9381AB), lastMove = Amber, selected = Green)
        val Marble = BoardPalette(Color(0xFFEFEDE9), Color(0xFFA3A09B), selected = Color(0xB3489C83))

        /** Dim squares for playing in the dark. */
        val Midnight = BoardPalette(
            light = Color(0xFFA3B0BC),
            dark = Color(0xFF63758A),
            lastMove = Amber,
            selected = Color(0xA62FA98A),
            target = Color(0x73101C28),
        )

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
