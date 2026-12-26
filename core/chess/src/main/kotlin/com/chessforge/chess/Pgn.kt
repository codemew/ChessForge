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

        return head(tags, start) + wrap(tokens) + "\n"
    }

    /**
     * Writes a tree of variations with its comments and marks.
     *
     * @throws IllegalMoveException if a move in it is not legal.
     */
    fun write(tags: List<Pair<String, String>>, tree: MoveTree, result: String = "*"): String {
        val tokens = mutableListOf<String>()
        if (tree.introduction.isNotBlank()) tokens += comment(tree.introduction)
        write(tree.start, tree.branches, tokens)
        tokens += result
        return head(tags, tree.start) + wrap(tokens) + "\n"
    }

    /** The main line in a loop, and only variations one inside the other, so that a long game is no deeper than a short one. */
    private fun write(start: Position, branches: List<Branch>, tokens: MutableList<String>) {
        var position = start
        var level = branches
        // After a comment or a variation the number of the move is said again.
        var isInterrupted = true
        while (level.isNotEmpty()) {
            val main = level.first()
            write(position, main, isInterrupted, tokens)
            isInterrupted = main.comment.isNotBlank()
            for (other in level.drop(1)) {
                val variation = mutableListOf<String>()
                write(position, other, isInterrupted = true, variation)
                write(position.play(other.move), other.next, variation)
                variation[0] = "(" + variation[0]
                variation[variation.lastIndex] = variation.last() + ")"
                tokens += variation
                isInterrupted = true
            }
            position = position.play(main.move)
            level = main.next
        }
    }

    private fun write(position: Position, branch: Branch, isInterrupted: Boolean, tokens: MutableList<String>) {
        when {
            position.sideToMove == Side.WHITE -> tokens += "${position.fullmoveNumber}."
            isInterrupted -> tokens += "${position.fullmoveNumber}..."
        }
        tokens += San.format(position, branch.move)
        for (mark in branch.marks) tokens += "$$mark"
        if (branch.comment.isNotBlank()) tokens += comment(branch.comment)
    }

    /** A closing brace inside would end it too early. */
    private fun comment(words: String) = "{" + words.replace('{', '(').replace('}', ')').replace(Regex("\\s+"), " ").trim() + "}"

    private fun head(tags: List<Pair<String, String>>, start: Position): String = buildString {
        val setup = if (start == Position.START) emptyList() else listOf("SetUp" to "1", "FEN" to start.fen)
        for ((name, value) in tags + setup) {
            append('[').append(name).append(" \"")
            append(value.replace("\\", "\\\\").replace("\"", "\\\"").replace(Regex("\\s+"), " "))
            append("\"]\n")
        }
        append('\n')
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
