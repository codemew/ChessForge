package com.chessforge.vision

import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import java.io.InputStream
import kotlin.math.ln
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/** Which pieces stand where, as far as a picture tells. [unsure] are the squares that are worth a second look. */
data class Arrangement(val pieces: Map<Square, Piece>, val unsure: Set<Square>)

/**
 * What a picture shows on each square of a board.
 *
 * It says nothing about who moves, and only guesses from which side the board is seen, see [likelyTurn].
 */
class Reading internal constructor(
    private val photo: Photo,
    private val camera: Camera,
    /** For the squares along the first edge of the board, row by row: the chances of being empty and of each piece. */
    private val chances: Array<FloatArray>,
) {
    /**
     * The pieces if the corner with the number [turn] is that of a1. What cannot be in a game is taken for the next most likely thing: two
     * kings, a pawn on the last rank, a ninth pawn.
     */
    fun arranged(turn: Int): Arrangement {
        val places = Array(64) { square -> chances[placeOf(square, turn)] }
        val found = IntArray(64) { square -> places[square].best { it.isPossibleOn(square) } }
        for (side in Side.entries) {
            settleKing(places, found, side)
            // Whoever has nine pawns has eight, and something that only looks like one.
            val pawn = Piece.of(side, PieceType.PAWN).ordinal + 1
            while (found.count { it == pawn } > PAWNS) {
                val (square, other) = found.indices.filter { found[it] == pawn }.map { it to places[it].best { kind -> kind != pawn && !kind.isKing && kind.isPossibleOn(it) } }.maxBy { (at, kind) -> gain(places[at], kind, pawn) }
                found[square] = other
            }
        }
        val pieces = found.indices.filter { found[it] != 0 }.associate { Square(it) to Piece.entries[found[it] - 1] }
        return Arrangement(pieces, found.indices.filter { places[it][found[it]] < SURE }.mapTo(mutableSetOf(), ::Square))
    }

    private fun settleKing(places: Array<FloatArray>, found: IntArray, side: Side) {
        val king = Piece.of(side, PieceType.KING).ordinal + 1
        fun otherwise(square: Int) = places[square].best { it != king && !it.isKing && it.isPossibleOn(square) }
        val kings = found.indices.filter { found[it] == king }
        if (kings.size > 1) {
            val true_ = kings.maxBy { gain(places[it], king, otherwise(it)) }
            for (square in kings) if (square != true_) found[square] = otherwise(square)
        } else if (kings.isEmpty()) {
            val likeliest = found.indices.filter { !found[it].isKing }.maxByOrNull { gain(places[it], king, found[it]) } ?: return
            // A king that is not in the picture is not invented.
            if (places[likeliest][king] > HARDLY) found[likeliest] = king
        }
    }

    /** From which side the board is most likely seen: White's pieces began on the first two ranks and Black's on the last. */
    val likelyTurn: Int by lazy {
        // The corners are those of dark squares in turn, and a1 is dark.
        listOf(0, 2).maxBy { turn -> arranged(turn).pieces.entries.sumOf { (square, piece) -> homeward(square, piece) } }
    }

    private fun homeward(square: Square, piece: Piece): Double {
        val rank = if (piece.side == Side.WHITE) square.rank else 7 - square.rank
        // A king seldom goes far, and a pawn never comes back.
        return (3.5 - rank) * when (piece.type) {
            PieceType.KING -> 3.0
            PieceType.PAWN -> 1.5
            else -> 1.0
        }
    }

    /** What the picture shows on [square], upright and [width] x 1.5 [width] large, for somebody who wants to see for themselves. */
    fun cutOut(square: Square, turn: Int, width: Int): Photo {
        val place = placeOf(square.index, turn)
        val height = width * 3 / 2
        val colors = FloatArray(3 * width * height)
        camera.cutter(place % 8, place / 8, width).cut(photo.planes.asList(), 1.0, width, height, colors, 0)
        val size = width * height
        return Photo(width, height, IntArray(size) { p -> (0..2).fold(0) { sum, color -> (sum shl 8) or (colors[p + color * size] * 255 + 0.5f).toInt().coerceIn(0, 255) } })
    }

    private companion object {
        const val PAWNS = 8
        const val SURE = 0.8f
        const val HARDLY = 0.01f
        val KINGS = setOf(Piece.WHITE_KING.ordinal + 1, Piece.BLACK_KING.ordinal + 1)
        val PAWN_KINDS = setOf(Piece.WHITE_PAWN.ordinal + 1, Piece.BLACK_PAWN.ordinal + 1)

        val Int.isKing get() = this in KINGS

        fun Int.isPossibleOn(square: Int) = this !in PAWN_KINDS || square / 8 in 1..6

        fun FloatArray.best(isAllowed: (Int) -> Boolean): Int = indices.filter(isAllowed).maxBy { this[it] }

        fun gain(chances: FloatArray, kind: Int, before: Int): Double = ln(chances[kind] + 1e-6) - ln(chances[before] + 1e-6)

        /**
         * Where a square of the board is among the places of the picture, when corner [turn] is that of a1. The corners go clockwise, so from
         * a1 they go to a8, h8 and h1.
         */
        fun placeOf(square: Int, turn: Int): Int {
            val file = square % 8
            val rank = square / 8
            val (along, across) = when (turn) {
                0 -> rank to file
                1 -> 7 - file to rank
                2 -> 7 - rank to 7 - file
                else -> file to 7 - rank
            }
            return across * 8 + along
        }
    }
}

/** Recognises the pieces on a board in a picture. Everything happens on the device. */
class PhotoReader internal constructor(private val network: Network) {

    constructor(network: InputStream) : this(Network.read(network))

    /** @param corners of the board, clockwise, beginning with that of a dark square. Null if they are no board. */
    suspend fun read(photo: Photo, corners: List<Spot>): Reading? = coroutineScope {
        require(corners.size == 4)
        val camera = Camera.of(corners, photo.width, photo.height) ?: return@coroutineScope null
        val sizes = listOf(1.0, 0.5, 0.25).associateWith { scale -> lazy { photo.planes.map { it.shrunk(scale) } } }
        val chances = (0 until 64).chunked(8).map { row ->
            async(Dispatchers.Default) {
                row.map { place ->
                    val cutter = camera.cutter(place % 8, place / 8, network.width)
                    val scale = if (cutter.step <= 1.6) 1.0 else if (cutter.step < 3.2) 0.5 else 0.25
                    val picture = FloatArray(3 * network.width * network.height)
                    cutter.cut(sizes.getValue(scale).value, scale, network.width, network.height, picture, 0)
                    network.judge(picture)
                }
            }
        }.awaitAll().flatten()
        Reading(photo, camera, chances.toTypedArray())
    }

    companion object {
        /** The one that ChessForge has learned. */
        fun load(): PhotoReader = PhotoReader(checkNotNull(PhotoReader::class.java.getResourceAsStream("/vision/pieces.net")) { "No network" })
    }
}
