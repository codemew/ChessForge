package com.chessforge.chess

/** Writes games in Portable Game Notation export format. */
object Pgn {
    private const val LINE_LENGTH = 80

    /**
     * @param tags tag pairs in the order they should appear. `SetUp` and `FEN` are added when the game
     *   does not begin from the standard position.
     * @param result `1-0`, `0-1`, `1/2-1/2` or `*`.
     * @throws IllegalMoveException if [moves] is not a legal sequence from [start].
     */
    fun write(tags: List<Pair<String, String>>, start: Position, moves: List<Move>, result: String): String {
        require(result in setOf("1-0", "0-1", "1/2-1/2", "*")) { "Not a PGN result: '$result'" }
        val setup = if (start == Position.START) emptyList() else listOf("SetUp" to "1", "FEN" to start.fen)

        val tokens = mutableListOf<String>()
        var position = start
        moves.forEachIndexed { index, move ->
            when {
                position.sideToMove == Side.WHITE -> tokens += "${position.fullmoveNumber}."
                index == 0 -> tokens += "${position.fullmoveNumber}..."
            }
            tokens += San.format(position, move)
            position = position.play(move)
        }
        tokens += result

        return buildString {
            for ((name, value) in tags + setup) {
                append('[').append(name).append(" \"")
                append(value.replace("\\", "\\\\").replace("\"", "\\\"").replace(Regex("\\s+"), " "))
                append("\"]\n")
            }
            append('\n')
            append(wrap(tokens))
            append('\n')
        }
    }

    private fun wrap(tokens: List<String>): String = buildString {
        var lineLength = 0
        for (token in tokens) {
            if (lineLength > 0 && lineLength + 1 + token.length > LINE_LENGTH) {
                append('\n')
                lineLength = 0
            } else if (lineLength > 0) {
                append(' ')
                lineLength++
            }
            append(token)
            lineLength += token.length
        }
    }
}
