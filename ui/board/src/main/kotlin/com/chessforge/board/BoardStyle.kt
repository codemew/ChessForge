package com.chessforge.board

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import kotlin.math.PI
import kotlin.math.pow

/** In shadow a colour gets deeper, not greyer. */
private fun Float.shaded(): Float = pow(2f) * 0.92f

/** What a board is made of. The pictures come from `tools/boards.py`. */
@Immutable
enum class BoardTexture(@DrawableRes internal val sheet: Int) {
    BOXWOOD(R.drawable.board_boxwood),
    WALNUT(R.drawable.board_walnut),
    ROSEWOOD(R.drawable.board_rosewood),
    MARBLE(R.drawable.board_marble),
    GRANITE(R.drawable.board_granite),
    JADE(R.drawable.board_jade),
    PORCELAIN(R.drawable.board_porcelain),
    SILVER(R.drawable.board_silver),
    GOLD(R.drawable.board_gold),
    GLASS(R.drawable.board_glass),
    FROST(R.drawable.board_frost),
}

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
    /** The rim around the squares when the board is seen as a thing of its own. */
    val frame: Color = lerp(light, dark, 0.3f),
    /** What the board is made of, or null if it is painted. [light], [dark] and [frame] are its average colours then. */
    val texture: BoardTexture? = null,
) {
    /** The side of the board that faces the player. */
    val edge: Color = Color(frame.red.shaded(), frame.green.shaded(), frame.blue.shaded())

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

        val Boxwood = BoardPalette(Color(0xFFF1E1C1), Color(0xFFB7875B), lastMove = Color(0x8CD9BA2B), frame = Color(0xFFE6CD9D), texture = BoardTexture.BOXWOOD)
        val Walnut = BoardPalette(
            light = Color(0xFFE3CBA6),
            dark = Color(0xFF8F6246),
            lastMove = Color(0x80D9BA2B),
            target = Color(0x66122B24),
            texture = BoardTexture.WALNUT,
        )
        val Dune = BoardPalette(Color(0xFFF5EAD4), Color(0xFFCDAA7A), lastMove = Color(0xA6E3B505))
        val Rosewood = BoardPalette(Color(0xFFEDD7C9), Color(0xFFA9685A), texture = BoardTexture.ROSEWOOD)
        val Tournament = BoardPalette(Color(0xFFEDEBD3), Color(0xFF6A9460), selected = Blue, frame = Color(0xFF4F7A4B))
        val Sage = BoardPalette(Color(0xFFE6E9DA), Color(0xFF7D9A7B), selected = Blue)
        val Ocean =
            BoardPalette(Color(0xFFD9E8EE), Color(0xFF5589AB), lastMove = Amber, selected = Color(0xB32E9E57), frame = Color(0xFF3F7391))
        val Royal = BoardPalette(
            light = Color(0xFFA5B0EA),
            dark = Color(0xFF6270C4),
            lastMove = Amber,
            selected = Color(0xB32EA98A),
            target = Color(0x8010143C),
            frame = Color(0xFF3D45B4),
        )
        val Candy = BoardPalette(
            light = Color(0xFFFDEAF2),
            dark = Color(0xFFEE9DC0),
            lastMove = Amber,
            selected = Color(0xA64FA7A0),
            frame = Color(0xFFE27BAA),
        )
        val Slate = BoardPalette(Color(0xFFDDE3E7), Color(0xFF7F95A5), lastMove = Amber, selected = Green)
        val Heather = BoardPalette(Color(0xFFE9E3EE), Color(0xFF9381AB), lastMove = Amber, selected = Green)
        val Marble = BoardPalette(Color(0xFFEFEDE9), Color(0xFFA3A09B), selected = Color(0xB3489C83), texture = BoardTexture.MARBLE)
        val Granite = BoardPalette(
            light = Color(0xFFDAD8D4),
            dark = Color(0xFF84827F),
            lastMove = Amber,
            selected = Green,
            frame = Color(0xFFB2B0AC),
            texture = BoardTexture.GRANITE,
        )
        val Jade = BoardPalette(
            light = Color(0xFFDCEBDD),
            dark = Color(0xFF6A9F82),
            lastMove = Amber,
            selected = Blue,
            frame = Color(0xFF8FB89E),
            texture = BoardTexture.JADE,
        )
        val Porcelain = BoardPalette(
            light = Color(0xFFF3F5F9),
            dark = Color(0xFF6F8FC6),
            lastMove = Amber,
            selected = Color(0xB32E9E57),
            frame = Color(0xFFE4E9F2),
            texture = BoardTexture.PORCELAIN,
        )
        val Silver = BoardPalette(
            light = Color(0xFFE1E4E8),
            dark = Color(0xFF8E959F),
            lastMove = Amber,
            selected = Green,
            frame = Color(0xFFC3C8CE),
            texture = BoardTexture.SILVER,
        )

        /** Yellow says nothing on gold, so the last move is blue. */
        val Gold = BoardPalette(
            light = Color(0xFFF8E19A),
            dark = Color(0xFFC39330),
            lastMove = Blue,
            selected = Green,
            frame = Color(0xFFE2B94C),
            texture = BoardTexture.GOLD,
        )
        val Glass = BoardPalette(
            light = Color(0xFFDDF0EE),
            dark = Color(0xFF74A8AC),
            lastMove = Amber,
            selected = Color(0xB32E9E57),
            frame = Color(0xFFBFE0DD),
            texture = BoardTexture.GLASS,
        )
        val Frost = BoardPalette(
            light = Color(0xFFE8F0F6),
            dark = Color(0xFF8FA9C4),
            lastMove = Amber,
            selected = Green,
            frame = Color(0xFFCFDDE9),
            texture = BoardTexture.FROST,
        )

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

        /** From classic wood to candy pink, for a change of scene from game to game. */
        val Varied: List<BoardPalette> = listOf(Boxwood, Tournament, Ocean, Royal, Candy)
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

/**
 * What the carved pieces on the table are made of. Light and dark of each are far apart, and dark edges part both from every square.
 *
 * @property shadow how much light the pieces keep from the board, from 0 to 1.
 */
@Immutable
enum class PieceMaterial(internal val sheets: IntArray, internal val shadow: Float = 1f) {
    IVORY(
        intArrayOf(
            R.drawable.pieces_ivory_1, R.drawable.pieces_ivory_2, R.drawable.pieces_ivory_3, R.drawable.pieces_ivory_4,
            R.drawable.pieces_ivory_5, R.drawable.pieces_ivory_6, R.drawable.pieces_ivory_7,
        ),
    ),
    WOOD(
        intArrayOf(
            R.drawable.pieces_wood_1, R.drawable.pieces_wood_2, R.drawable.pieces_wood_3, R.drawable.pieces_wood_4,
            R.drawable.pieces_wood_5, R.drawable.pieces_wood_6, R.drawable.pieces_wood_7,
        ),
    ),
    SILVER(
        intArrayOf(
            R.drawable.pieces_silver_1, R.drawable.pieces_silver_2, R.drawable.pieces_silver_3, R.drawable.pieces_silver_4,
            R.drawable.pieces_silver_5, R.drawable.pieces_silver_6, R.drawable.pieces_silver_7,
        ),
    ),
    GOLD(
        intArrayOf(
            R.drawable.pieces_gold_1, R.drawable.pieces_gold_2, R.drawable.pieces_gold_3, R.drawable.pieces_gold_4,
            R.drawable.pieces_gold_5, R.drawable.pieces_gold_6, R.drawable.pieces_gold_7,
        ),
    ),
    MARBLE(
        intArrayOf(
            R.drawable.pieces_marble_1, R.drawable.pieces_marble_2, R.drawable.pieces_marble_3, R.drawable.pieces_marble_4,
            R.drawable.pieces_marble_5, R.drawable.pieces_marble_6, R.drawable.pieces_marble_7,
        ),
    ),
    GRANITE(
        intArrayOf(
            R.drawable.pieces_granite_1, R.drawable.pieces_granite_2, R.drawable.pieces_granite_3, R.drawable.pieces_granite_4,
            R.drawable.pieces_granite_5, R.drawable.pieces_granite_6, R.drawable.pieces_granite_7,
        ),
    ),
    JADE(
        intArrayOf(
            R.drawable.pieces_jade_1, R.drawable.pieces_jade_2, R.drawable.pieces_jade_3, R.drawable.pieces_jade_4,
            R.drawable.pieces_jade_5, R.drawable.pieces_jade_6, R.drawable.pieces_jade_7,
        ),
    ),
    PORCELAIN(
        intArrayOf(
            R.drawable.pieces_porcelain_1, R.drawable.pieces_porcelain_2, R.drawable.pieces_porcelain_3, R.drawable.pieces_porcelain_4,
            R.drawable.pieces_porcelain_5, R.drawable.pieces_porcelain_6, R.drawable.pieces_porcelain_7,
        ),
    ),
    GLASS(
        intArrayOf(
            R.drawable.pieces_glass_1, R.drawable.pieces_glass_2, R.drawable.pieces_glass_3, R.drawable.pieces_glass_4,
            R.drawable.pieces_glass_5, R.drawable.pieces_glass_6, R.drawable.pieces_glass_7,
        ),
        shadow = 0.45f,
    ),
    FROST(
        intArrayOf(
            R.drawable.pieces_frost_1, R.drawable.pieces_frost_2, R.drawable.pieces_frost_3, R.drawable.pieces_frost_4,
            R.drawable.pieces_frost_5, R.drawable.pieces_frost_6, R.drawable.pieces_frost_7,
        ),
        shadow = 0.65f,
    ),
    CLUB(
        intArrayOf(
            R.drawable.pieces_club_1, R.drawable.pieces_club_2, R.drawable.pieces_club_3, R.drawable.pieces_club_4,
            R.drawable.pieces_club_5, R.drawable.pieces_club_6, R.drawable.pieces_club_7,
        ),
    ),
}

/** @property varied boards to choose from, a different one for each game; empty to stay with [palette]. */
@Immutable
data class BoardStyle(
    val palette: BoardPalette = BoardPalette.Boxwood,
    /** The pieces on a flat board. */
    val pieces: PieceSet = PieceSet.STAUNTON,
    /** What the pieces on the table are made of. */
    val material: PieceMaterial = PieceMaterial.IVORY,
    val showCoordinates: Boolean = true,
    val showLegalMoves: Boolean = true,
    val animateMoves: Boolean = true,
    val hapticFeedback: Boolean = true,
    /** Whether the board lies on a table with carved pieces standing on it, or is seen flat from above. */
    val isTilted: Boolean = false,
    /** How far above the table the player's eye is, in degrees. */
    val angle: Float = USUAL_ANGLE,
    val varied: List<BoardPalette> = emptyList(),
    /** How a board shows what the other side takes, where it takes its time for that. */
    val captures: CaptureStyle = CaptureStyle.AUTOMATIC,
) {
    /** Height of the board for its width. */
    val aspect: Float get() = if (isTilted) TiltedView.aspect(angle) else 1f

    /** The same game always gets the same board. */
    fun forGame(id: String): BoardStyle =
        if (varied.isEmpty()) this else copy(palette = varied[id.hashCode().mod(varied.size)])

    companion object {
        /** From lower down pieces hide each other, and from further up the board might as well be flat. */
        val Angles = 40f..75f

        const val USUAL_ANGLE = 57f
    }
}

internal fun Float.toRadians(): Float = this * PI.toFloat() / 180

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

/** "12. Nf3 Nc6 13. d4", with the numbers of the game. */
fun MoveNotation.line(start: Position, moves: List<Move>): String {
    var position = start
    return moves.withIndex().joinToString(" ") { (index, move) ->
        val number = if (position.sideToMove == Side.WHITE) "${position.fullmoveNumber}.\u00a0" else if (index == 0) "${position.fullmoveNumber}…\u00a0" else ""
        (number + write(San.format(position, move))).also { position = position.play(move) }
    }
}
