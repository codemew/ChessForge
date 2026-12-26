package com.chessforge.opponent

import com.chessforge.knowledge.Ambushes
import com.chessforge.knowledge.Ambush
import com.chessforge.analysis.Phase
import com.chessforge.chess.Fen
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.UciEngine
import com.chessforge.game.ComputerDecision
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.StockfishOpponent
import com.chessforge.game.Style
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Repertoire
import com.chessforge.knowledge.Traps
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.random.Random
import kotlinx.coroutines.runBlocking
import org.junit.AfterClass
import org.junit.Test

class StyledCharacterTest {

    private fun game(vararg moves: String, start: Position = Position.START) = moves.fold(Game.new(start)) { game, san -> game.play(checkNotNull(San.parse(game.position, san))) }
    private fun mode(style: Style, level: ComputerLevel = ComputerLevel.LEVEL_6, opening: String? = null) =
        GameMode.VersusComputer(Side.WHITE, level, takebacksAllowed = true, style = style, opening = opening)

    private fun character(seed: Int = 1, twin: Twin? = null) = StyledCharacter(engine, { library }, { twin }, Random(seed))
    private fun Game.write(move: com.chessforge.chess.Move?) = move?.let { San.format(position, it) }

    @Test
    fun `every style is known to the repertoire, and the other way round`() {
        assertThat(library.repertoire.lines.flatMap { it.styles }.toSet()).containsExactlyElementsIn(Style.all.map { it.key })
    }

    @Test
    fun `openings suit the style`() = runBlocking<Unit> {
        suspend fun answers(style: Style, vararg moves: String) = (1..30).map { game(*moves).let { game -> game.write(character(it).remember(game, mode(style))) } }.toSet()
        assertThat(answers(Style.GAMBITEER, "e4", "e5")).containsAtLeast("f4", "d4")
        assertThat(answers(Style.DEFENDER, "e4")).contains("e6")
        assertThat(answers(Style.DEFENDER, "e4")).doesNotContain("c5")
        assertThat(answers(Style.TRAPPER, "e4", "e5", "Nf3", "Nc6", "Bc4")).contains("Nd4")
    }

    @Test
    fun `a beginner soon stops playing from memory`() = runBlocking<Unit> {
        val game = game("e4", "e5", "Nf3", "Nc6")
        assertThat(character().remember(game, mode(Style.UNIVERSAL, ComputerLevel.LEVEL_1))).isNull()
        assertThat(character().remember(game, mode(Style.UNIVERSAL, ComputerLevel.LEVEL_5))).isNotNull()
        val other = game("e4", start = Fen.parse("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1"))
        assertThat(character().remember(other, mode(Style.UNIVERSAL))).isNull()
    }

    @Test
    fun `an ambush is sprung by heart at every level, and forgotten once the player goes another way`() = runBlocking<Unit> {
        val entry = Ambushes.load().choose("fork", 1000, emptyMap())
        val ambush = entry.ambush
        val mode = GameMode.VersusComputer(entry.side, ComputerLevel.LEVEL_1, takebacksAllowed = true, style = Style.HUNTER, opening = ambush.asOpening())
        val start = Game.new(entry.position)
        assertThat(character().remember(start.play(ambush.line.first()), mode)).isEqualTo(ambush.line[1])
        val other = entry.position.legalMoves.first { it != ambush.line.first() }
        assertThat(character().remember(start.play(other), mode)).isNull()

        // A trap from the opening book is headed for from the first move on.
        val trap = Ambush.of(Traps.load().all.first { it.by == Side.WHITE })
        var game = Game.new()
        for (move in trap.line) {
            if (game.sideToMove == Side.WHITE) assertThat(character().remember(game, mode.copy(humanSide = Side.BLACK, opening = trap.asOpening()))).isEqualTo(move)
            game = game.play(move)
        }
    }

    @Test
    fun `the opening that was asked for is played by whoever has the move, until the player leaves it`() = runBlocking<Unit> {
        val guide = library.openings.find("evans")!!
        var game = Game.new()
        for (move in guide.moves) {
            assertThat(character().remember(game, mode(Style.SQUEEZER, ComputerLevel.LEVEL_1, guide.id))).isEqualTo(move)
            game = game.play(move)
        }
        // From another order of moves, too.
        val swapped = game("Nf3", "Nc6", "e4", "e5")
        assertThat(swapped.write(character().remember(swapped, mode(Style.SQUEEZER, opening = guide.id)))).isEqualTo("Bc4")
        // Any other line will do as well.
        val line = game("e4", "e5", "Ke2").moves
        assertThat(game("e4", "e5").let { it.write(character().remember(it, mode(Style.UNIVERSAL, opening = openingOf(line)))) }).isEqualTo("Ke2")
        val left = game("d4")
        assertThat(left.write(character().remember(left, mode(Style.DEFENDER, opening = guide.id)))).isNotNull()
    }

    @Test
    fun `the Twin plays the player's openings with their habits, and is weaker where they are`() = runBlocking<Unit> {
        val mine = game("e4", "c5")
        val twin = Twin(Persona(Trait.EARLY_QUEEN to 1.5), mapOf(Phase.ENDGAME to -2), mapOf(mine.position.repetitionKey to listOf(San.parse(mine.position, "f4")!!)))
        val character = character(twin = twin)
        assertThat(mine.write(character.remember(mine, mode(Style.TWIN)))).isEqualTo("f4")
        assertThat(character.remember(game("d4", "d5"), mode(Style.TWIN))).isNull()

        val lines = engine.search(com.chessforge.engine.SearchRequest(Position.START, game("e4", "e5").moves, com.chessforge.engine.SearchLimits(depth = 3), 30)).lines
        val liked = lines.zip(character.appeal(game("e4", "e5"), mode(Style.TWIN), lines)).filter { it.second > 0 }.map { game("e4", "e5").write(it.first.move) }
        assertThat(liked).containsExactly("Qh5", "Qg4", "Qf3", "Qe2")

        val endgame = game(start = Fen.parse("4k3/4p3/8/8/8/8/4P3/4K3 w - - 0 1"))
        assertThat(character.levelIn(endgame, mode(Style.TWIN))).isEqualTo(ComputerLevel.LEVEL_4)
        assertThat(character.levelIn(game(), mode(Style.TWIN))).isEqualTo(ComputerLevel.LEVEL_6)
        assertThat(character().levelIn(endgame, mode(Style.TWIN))).isEqualTo(ComputerLevel.LEVEL_6)
    }

    @Test
    fun `bait is what looks good and is not`() = runBlocking<Unit> {
        val bait = Bait(engine)
        // Taking the queen on d1 allows mate; retreating the bishop does not.
        val legal = game("e4", "e5", "Nf3", "d6", "Bc4", "Bg4", "Nc3", "g6")
        fun line(san: String) = com.chessforge.engine.EngineLine(com.chessforge.engine.Score.Centipawns(0), 1, listOf(San.parse(legal.position, san)!!))
        val trap = bait.after(legal, line("Nxe5"))
        val quiet = bait.after(legal, line("d3"))
        assertThat(trap).isGreaterThan(quiet + 0.2)
    }

    /** Whatever its style, an opponent plays legal moves from the first to the last. */
    @Test
    fun `every style plays a game`() = runBlocking<Unit> {
        for (style in Style.all) {
            val opponent = StockfishOpponent(engine, Random(7), character(7))
            var game = Game.new()
            while (!game.isOver && game.plies.size < 50) {
                when (val decision = opponent.decide(game, mode(style, ComputerLevel.LEVEL_3))) {
                    is ComputerDecision.Play -> game = game.play(decision.move)
                    ComputerDecision.ClaimDraw -> break
                }
            }
            assertWithMessage("$style").that(game.plies.size).isAtLeast(10)
        }
    }

    companion object {
        private val engine = UciEngine(ProcessLauncher(System.getProperty("chessforge.stockfish")!!))
        private val library by lazy { Library(Repertoire.load(), Openings.load(), Traps.load()) }

        @AfterClass @JvmStatic
        fun release() = runBlocking { engine.release() }
    }
}
