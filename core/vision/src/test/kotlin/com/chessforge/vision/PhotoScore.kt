package com.chessforge.vision

import com.chessforge.chess.Piece
import com.chessforge.chess.Square
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.hypot
import kotlin.math.max
import kotlin.time.measureTimedValue
import kotlinx.coroutines.runBlocking

/**
 * Measures how well photos are read, with the same code as on a phone.
 *
 * Takes a table with a photo in each row: its path, which pieces stand there as in a FEN, and, if known, where the corners of a1, h1, h8
 * and a8 are, as x,y in pixels. Photos that may not be passed on can be measured that way without being in the repository.
 */
fun main(args: Array<String>) {
    val rows = File(args[0]).readLines().filter { it.isNotBlank() }.map { it.split('\t') }
    val reader = if (args.getOrNull(1) == "boards") null else PhotoReader.load()
    val results = rows.map { score(it, reader) }
    for ((row, result) in rows.zip(results)) if (args.contains("show") || result.wrong.size > 3 || !result.isBoardFound) println("${File(row[0]).name}: $result")
    println("${results.size} photos")
    println("  board found: ${percent(results.count { it.isBoardFound }, results.size)}; off by ${two(results.mapNotNull { it.offBy }.filter { it < 0.5 }.average())} squares on average; ${two(results.map { it.seconds }.average())} s each, ${two(results.maxOf { it.seconds })} s at most")
    if (reader == null) return
    val read = results.filter { it.isBoardFound }
    println("  squares right: ${percent(read.sumOf { 64 - it.wrong.size }, read.size * 64)}, wrong on each board: ${two(read.map { it.wrong.size }.average())}")
    println("  boards without a mistake: ${percent(read.count { it.wrong.isEmpty() }, read.size)}, with at most three: ${percent(read.count { it.wrong.size <= 3 }, read.size)}")
    println("  seen from the right side: ${percent(read.count { it.isTurnRight }, read.size)}")
    println("  mistakes among the squares marked as unsure: ${percent(read.sumOf { it.marked }, read.sumOf { it.wrong.size }.coerceAtLeast(1))}, squares marked on each board: ${two(read.map { it.unsure }.average())}")
}

private fun two(number: Double) = "%.2f".format(number)

private fun percent(part: Int, whole: Int) = "%.1f%% ($part of $whole)".format(100.0 * part / whole)

internal class Scored(val isBoardFound: Boolean, val offBy: Double?, val wrong: List<String>, val isTurnRight: Boolean, val marked: Int, val unsure: Int, val seconds: Double) {
    override fun toString() = if (!isBoardFound) "board not found" + (offBy?.let { ", off by %.1f squares".format(it) } ?: "") else "${wrong.size} wrong $wrong${if (isTurnRight) "" else ", taken for the other way round"}, %.2f s".format(seconds)
}

private fun score(row: List<String>, reader: PhotoReader?): Scored {
    val photo = photo(ImageIO.read(File(row[0])))
    val wanted = placed(row[1])
    val known = row.getOrNull(2)?.split(' ')?.map { spot -> spot.split(',').let { Spot(it[0].toDouble(), it[1].toDouble()) } }
    val (board, time) = measureTimedValue { BoardFinder.find(photo) }
    val seconds = time.inWholeMilliseconds / 1000.0
    if (board == null) return Scored(false, null, emptyList(), false, 0, 0, seconds)
    val offBy = known?.let { corners ->
        val size = (0..3).sumOf { corners[it].to(corners[(it + 1) % 4]) } / 32
        listOf(board.corners, board.corners.reversed()).flatMap { around -> (0..3).map { turn -> (0..3).maxOf { around[(it + turn) % 4].to(corners[it]) } } }.min() / size
    }
    if (offBy != null && offBy > 0.5) return Scored(false, offBy, emptyList(), false, 0, 0, seconds)
    if (reader == null) return Scored(true, offBy, emptyList(), true, 0, 0, seconds)
    val (reading, more) = measureTimedValue { runBlocking { reader.read(photo, board.corners)!! } }
    // Whoever turns the board round with one touch has made no mistake in reading it, so that is counted by itself.
    val best = (0..3).map { it to reading.arranged(it) }.minBy { (_, it) -> differences(it.pieces, wanted).size }
    val wrong = differences(best.second.pieces, wanted)
    return Scored(true, offBy, wrong.map { "$it ${best.second.pieces[it]?.fenLetter ?: '-'} not ${wanted[it]?.fenLetter ?: '-'}" }, reading.likelyTurn == best.first, wrong.count { it in best.second.unsure }, best.second.unsure.size, seconds + more.inWholeMilliseconds / 1000.0)
}

private fun differences(a: Map<Square, Piece>, b: Map<Square, Piece>) = Square.all.filter { a[it] != b[it] }

private fun Spot.to(other: Spot) = hypot(x - other.x, y - other.y)

/** The pieces of the first field of a FEN. */
internal fun placed(field: String): Map<Square, Piece> = buildMap {
    for ((row, rank) in field.split('/').withIndex()) {
        var file = 0
        for (letter in rank) if (letter.isDigit()) file += letter.digitToInt() else put(Square((7 - row) * 8 + file++), Piece.entries.single { it.fenLetter == letter })
    }
}

/** As the app takes it in: at most 1,600 pixels on the longer side. */
internal fun photo(image: BufferedImage): Photo {
    val scale = (1_600.0 / max(image.width, image.height)).coerceAtMost(1.0)
    val w = (image.width * scale).toInt()
    val h = (image.height * scale).toInt()
    check(scale == 1.0) { "Photos for this have to be made small beforehand, as the corners are given in their pixels" }
    return Photo(w, h, image.getRGB(0, 0, w, h, null, 0, w))
}
