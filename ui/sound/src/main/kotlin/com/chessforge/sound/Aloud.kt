package com.chessforge.sound

import android.content.res.Resources

/**
 * Says in words what is written in the signs of chess, as a voice would read "Nxd5+" letter by letter. "Nxd5+" becomes "knight takes D5,
 * check", and "O-O" becomes "castles kingside".
 */
internal class Aloud(private val resources: Resources) {

    fun of(text: String): String {
        var said = NUMBERED.replace(text, " ")
        said = CASTLES.replace(said) { it.groupValues.let { (_, long, sign) -> signed(resources.getString(if (long.isEmpty()) R.string.voice_castles_short else R.string.voice_castles_long), sign) } }
        said = MOVE.replace(said) { move(it.groupValues) }
        said = MATE.replace(said) { resources.getString(R.string.voice_mate_in, it.groupValues[1].toInt()) }
        said = RESULT.replace(said) { resources.getString(if (it.value == "1-0") R.string.voice_white_won else if (it.value == "0-1") R.string.voice_black_won else R.string.voice_drawn) }
        said = VALUE.replace(said) { resources.getString(if (it.groupValues[1] == "+") R.string.voice_plus else R.string.voice_minus, it.groupValues[2]) }
        return SPACES.replace(said, " ").trim()
    }

    private fun move(parts: List<String>): String {
        val (_, piece, file, rank, takes, square, promoted, sign) = parts
        val to = square.uppercase()
        val from = (file + rank).uppercase()
        val whole = when {
            piece.isEmpty() && takes.isEmpty() -> to
            // A pawn is called by its file.
            piece.isEmpty() -> resources.getString(R.string.voice_takes, from, to)
            else -> resources.getString(if (takes.isEmpty()) R.string.voice_moves else R.string.voice_takes, if (from.isEmpty()) name(piece) else "${name(piece)} $from", to)
        }
        return signed(if (promoted.isEmpty()) whole else "$whole, ${name(promoted)}", sign)
    }

    private fun signed(move: String, sign: String) = when {
        '#' in sign -> resources.getString(R.string.voice_checkmate, move)
        '+' in sign -> resources.getString(R.string.voice_check, move)
        else -> move
    }

    private fun name(piece: String): String = resources.getStringArray(R.array.voice_pieces)[("KQRBN".indexOf(piece).takeIf { it >= 0 } ?: "♔♕♖♗♘♚♛♜♝♞".indexOf(piece)) % 5]

    private operator fun <T> List<T>.component6(): T = get(5)
    private operator fun <T> List<T>.component7(): T = get(6)
    private operator fun <T> List<T>.component8(): T = get(7)

    private companion object {
        const val PIECES = "KQRBN♔♕♖♗♘♚♛♜♝♞"

        /** What stands before a move to count it: nobody says that. */
        val NUMBERED = Regex("""(?<![\w.])\d{1,3}(?:\.{1,3}|…)[\s\u00A0]*(?=[$PIECES]?[a-h]?[1-8]?x?[a-h][1-8]|O-O)""")
        val CASTLES = Regex("""\bO-O(-O)?\b([+#]?)[!?]*""")
        val MOVE = Regex("""(?<![A-Za-z0-9])([$PIECES])?([a-h])?([1-8])?(x)?([a-h][1-8])(?:=?([$PIECES])(?![A-Za-z]))?([+#])?[!?]*(?![A-Za-z0-9])""")
        val MATE = Regex("""#[−-]?(\d+)""")
        val RESULT = Regex("""\b1-0\b|\b0-1\b|½-½|\b1/2-1/2\b""")
        val VALUE = Regex("""(?<![\w.])([+−-])(\d+\.\d+)""")
        val SPACES = Regex("""[\s\u00A0]+""")
    }
}
