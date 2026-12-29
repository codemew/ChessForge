package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side

/**
 * What the teacher knows is kept in plain text files, one folder per language, so that people who know chess but not
 * Kotlin can read and extend them. A block starts with its kind and id, and goes on with one "key value" per line.
 */
internal class Block(val kind: String, val id: String, private val fields: List<Pair<String, String>>) {
    operator fun get(key: String): String = find(key) ?: error("$kind $id has no \"$key\"")
    fun find(key: String): String? = fields.firstOrNull { it.first == key }?.second
    fun all(key: String): List<String> = fields.filter { it.first == key }.map { it.second }
    fun words(key: String): List<String> = find(key)?.split(' ').orEmpty()
    val keys: List<String> get() = fields.map { it.first }
    fun side(key: String): Side = Side.valueOf(this[key].uppercase())
}

/** @param kinds the words that start a new block. */
internal fun readBlocks(lines: Sequence<String>, kinds: Set<String>): List<Block> {
    val blocks = mutableListOf<Block>()
    var fields = mutableListOf<Pair<String, String>>()
    for (line in lines) {
        if (line.isBlank() || line.startsWith("#")) continue
        val key = line.substringBefore(' ')
        val value = line.substringAfter(' ', "").trim()
        if (key in kinds) {
            fields = mutableListOf()
            blocks += Block(key, value, fields)
        } else {
            fields += key to value
        }
    }
    return blocks
}

/** Everything is written in each of these. */
internal val LANGUAGES = listOf("en", "bn")

internal fun readFile(name: String, language: String): Sequence<String> {
    val stream = Block::class.java.getResourceAsStream("/knowledge/$language/$name") ?: Block::class.java.getResourceAsStream("/knowledge/en/$name")
    return checkNotNull(stream) { "$name is missing" }.bufferedReader().readLines().asSequence()
}

/** Moves in the usual notation, played from [start]. Marks such as "?" are allowed and ignored. */
internal fun readMoves(text: String, start: Position = Position.START): List<Move> {
    var position = start
    return text.split(' ').filter { it.isNotEmpty() }.map { san ->
        val move = checkNotNull(San.parse(position, san)) { "\"$san\" cannot be played in ${position.fen} ($text)" }
        position = position.play(move)
        move
    }
}
