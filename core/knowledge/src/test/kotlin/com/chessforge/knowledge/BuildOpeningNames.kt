package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import java.io.File

/** Turns the public-domain lists of lichess-org/chess-openings into the table the app ships. See `openingNames` in the build file. */
fun main(args: Array<String>) {
    val (source, target) = args
    require(source.isNotEmpty()) { "Pass -Popenings=<folder with a.tsv to e.tsv>" }
    val rows = ('a'..'e').flatMap { File(source, "$it.tsv").readLines().drop(1) }.map { line ->
        val (eco, name, pgn) = line.split('\t')
        var position = Position.START
        val moves = pgn.split(' ').filter { !it.endsWith('.') }.map { san ->
            val move = checkNotNull(San.parse(position, san)) { "Cannot read $san in $line" }
            position = position.play(move)
            move
        }
        // The app writes British English.
        val local = name.replace("Defense", "Defence")
        listOf(eco, local, moves.joinToString(" ", transform = { it.uci }), positionKey(position).toULong().toString(16)).joinToString("\t")
    }
    File(target).writeText(rows.joinToString("\n", postfix = "\n"))
    println("${rows.size} openings")
}
