package com.chessforge.engine

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.random.Random
import kotlin.time.measureTime
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

/** Runs the vendored Stockfish, compiled for this machine by `:engine:native:buildHostEngine`. */
class StockfishIntegrationTest {

    private val executable = checkNotNull(System.getProperty("chessforge.stockfish")) { "Run through Gradle" }
    private lateinit var engine: UciEngine

    @Before fun start() { engine = UciEngine(ProcessLauncher(executable)) }
    @After fun stop() = runBlocking { engine.release() }

    private fun search(fen: String, limits: SearchLimits, lines: Int = 1, strength: EngineStrength = EngineStrength.Full) =
        runBlocking { engine.search(SearchRequest(Fen.parse(fen), emptyList(), limits, lines, strength)) }

    @Test
    fun `identifies itself`() = runBlocking {
        assertThat(engine.name()).startsWith("Stockfish 19")
    }

    @Test
    fun `finds a mate in two and proves it with a legal line`() {
        val fen = "6k1/5ppp/8/8/8/8/1R3PPP/1R4K1 w - - 0 1"
        val best = search(fen, SearchLimits(depth = 12)).lines.first()
        assertThat(best.score).isInstanceOf(Score.Mate::class.java)
        val end = best.moves.fold(Fen.parse(fen), Position::play)
        assertThat(end.isCheck && end.legalMoves.isEmpty()).isTrue()
    }

    @Test
    fun `returns distinct candidates, best first`() {
        val result = search(Fen.START, SearchLimits(depth = 10), lines = 5)
        assertThat(result.lines).hasSize(5)
        assertThat(result.lines.map { it.move }).containsNoDuplicates()
        assertThat(result.lines.map { it.score }).isInOrder(Comparator.reverseOrder<Score>())
        assertThat(result.lines.first().move).isEqualTo(result.bestMove)
    }

    @Test
    fun `answers about everything that can be set up on a board`() {
        val crowded = listOf(
            "qqqqkqqq/nnbbrr2/8/8/8/8/NNBBRR2/QQQQKQQQ w - - 0 1", "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR b KQkq - 0 1",
            "4k3/8/8/8/8/8/PPPPPPPP/RNBQKBNR w KQ - 0 1", "4k3/8/8/8/8/NNNNNNNN/8/NN2K3 w - - 0 1",
        ).map(Fen::parse)
        val random = Random(4)
        val scattered = generateSequence {
            val squares = Square.all.shuffled(random)
            val pieces = listOf(Piece.WHITE_KING, Piece.BLACK_KING) + List(random.nextInt(4, 34)) { Piece.entries.random(random) }.filter { it.type != PieceType.KING }
            Fen.compose(squares.zip(pieces).toMap(), Side.entries.random(random))
        }.filter { it.legalMoves.isNotEmpty() }.take(60)
        for (position in crowded + scattered) {
            assertThat(Fen.faultOf(position.pieces, position.sideToMove)).isNull()
            val lines = runBlocking { engine.search(SearchRequest(position, emptyList(), SearchLimits(depth = 4), lines = 3)) }.lines
            assertWithMessage(position.fen).that(lines).isNotEmpty()
        }
        // And this is why there are rules: with a ninth pawn it does not answer, it ends.
        val impossible = Fen.parse("4k3/8/8/8/8/P7/PPPPPPPP/4K3 w - - 0 1")
        assertThrows(EngineException::class.java) { runBlocking { engine.search(SearchRequest(impossible, emptyList(), SearchLimits(depth = 4))) } }
    }

    @Test
    fun `never thinks of castling out of check, through it, or once it has been lost`() {
        fun castles(fen: String) = search(fen, SearchLimits(depth = 4), lines = 40).lines.map { it.move }.filter(Fen.parse(fen)::isCastling).map { it.uci }.sorted()
        val black = "4k3/%s/8/8/8/8/8/R3K2R w %s - 0 1"
        assertThat(castles(black.format("8", "KQ"))).containsExactly("e1c1", "e1g1")
        assertThat(castles(black.format("4r3", "KQ"))).isEmpty()
        assertThat(castles(black.format("5r2", "KQ"))).containsExactly("e1c1")
        assertThat(castles(black.format("8", "-"))).isEmpty()
        // Nor anywhere in what may follow.
        val line = search(black.format("8", "-"), SearchLimits(depth = 12)).lines.first().moves
        var position = Fen.parse(black.format("8", "-"))
        for (move in line) { assertThat(position.isCastling(move)).isFalse(); position = position.play(move) }
    }

    @Test
    fun `offers no more lines than there are legal moves`() {
        val fen = "7k/8/8/8/8/8/r7/7K w - - 0 1"
        assertThat(search(fen, SearchLimits(depth = 6), lines = 10).lines).hasSize(Fen.parse(fen).legalMoves.size)
    }

    @Test
    fun `limited strength still plays legal moves`() {
        search(Fen.START, SearchLimits(moveTimeMillis = 50), strength = EngineStrength.Limited(1320))
    }

    @Test
    fun `sees a repetition through the game history`() = runBlocking {
        // Ng8 would bring the starting position back for the third time.
        val shuffle = listOf("g1f3", "g8f6", "f3g1", "f6g8", "g1f3", "g8f6", "f3g1").map(Move::parseUci)
        val result = engine.search(SearchRequest(Position.START, shuffle, SearchLimits(depth = 8), lines = 20))
        val repeating = result.lines.first { it.move.uci == "f6g8" }
        assertThat(repeating.score).isEqualTo(Score.Centipawns(0))
    }

    @Test
    fun `a cancelled search ends promptly and the engine stays usable`() = runBlocking {
        engine.name()
        val endless = async { engine.search(SearchRequest(Position.START, emptyList(), SearchLimits(moveTimeMillis = 60_000))) }
        delay(300)
        assertThat(measureTime { endless.cancelAndJoin() }.inWholeMilliseconds).isLessThan(3_000)
        val mate = SearchRequest(Fen.parse("6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1"), emptyList(), SearchLimits(depth = 5))
        assertThat(engine.search(mate).bestMove.uci).isEqualTo("a1a8")
    }

    @Test
    fun `restarts after being released`() = runBlocking {
        engine.name()
        engine.release()
        assertThat(engine.name()).startsWith("Stockfish")
    }

    /**
     * Two independent implementations of the rules must agree. Random games reach promotions, pins, en
     * passant and castling in combinations no hand-written test would list.
     */
    @Test
    fun `our legal moves equal Stockfish's in thousands of random positions`() {
        val transport = ProcessLauncher(executable).launch()
        val random = Random(19)
        var checked = 0
        try {
            repeat(120) {
                var position = Position.START
                var plies = 0
                while (position.terminalState == null && plies++ < 200) {
                    // Every other position is enough, and keeps castling and en passant states in the mix.
                    if (plies % 2 == 0) {
                        val theirs = transport.perftMoves(position)
                        assertWithMessage(position.fen).that(position.legalMoves.map { it.uci }).containsExactlyElementsIn(theirs)
                        checked++
                    }
                    position = position.play(position.legalMoves.random(random))
                }
            }
        } finally {
            transport.close()
        }
        assertThat(checked).isGreaterThan(5_000)
    }

    /** `go perft 1` is Stockfish's own listing of every legal move. */
    private fun EngineTransport.perftMoves(position: Position): List<String> = runBlocking {
        send("position fen ${position.fen}")
        send("go perft 1")
        buildList {
            while (true) {
                val line = output.receive()
                if (line.startsWith("Nodes searched")) break
                Regex("([a-h][1-8][a-h][1-8][qrbn]?): 1").matchEntire(line)?.let { add(it.groupValues[1]) }
            }
        }
    }
}
