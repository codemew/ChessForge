package com.chessforge.testing

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull

/**
 * What a page in another language still says in English or with the digits of English. Moves and evaluations are written the same in
 * every language, and so are some names.
 *
 * @param given what the test itself has put on the page, such as the names of players.
 */
fun untranslated(nodes: Iterable<SemanticsNode>, given: Collection<String> = emptyList()): List<String> = nodes.flatMap { node ->
    node.config.run {
        getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
            listOfNotNull(getOrNull(SemanticsProperties.StateDescription), getOrNull(SemanticsProperties.PaneTitle))
    }
}.distinct().filter { text -> LEFT.containsMatchIn(given.fold(text) { rest, own -> rest.replace(own, " ") }.replace(SAME, " ")) }

private val LEFT = Regex("[A-Za-z]{2,}|[0-9]")
private val SAME = Regex(
    // Moves with their numbers, squares, files, and lines without numbers.
    """(?<![A-Za-z])(?:\d+(?:\.|…)[\s\u00A0]*)?(?:O-O(?:-O)?|[KQRBN♔-♟]?[a-h]?[1-8]?x?[a-h][1-8](?:=?[QRBN♔-♟])?)[+#]?[!?]*(?![A-Za-z0-9])|\b\d+(?:\.|…)(?=\s|$)|""" +
        // Evaluations and results, dates in PGN files, versions.
        """[+−-]\d+\.\d|\b0\.0\b|#[−-]?\d+|\b(?:1-0|0-1|1/2-1/2)\b|\b\d{4}\.\d\d\.\d\d\b|\b\d+\.\d+\.\d+\b|""" +
        // Codes and names.
        """\b[A-E]\d\d\b|\b[23]D\b|\b(?:PGN|FEN|ChessForge|Stockfish|Lichess|GitHub|English|Android)\b""",
)
