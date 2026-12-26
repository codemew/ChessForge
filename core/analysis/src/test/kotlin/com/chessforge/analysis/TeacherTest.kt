package com.chessforge.analysis

import com.chessforge.chess.Side
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.UciEngine
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerDecision
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.StockfishOpponent
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Traps
import com.google.common.collect.Range
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.random.Random
import kotlinx.coroutines.runBlocking
import org.junit.AfterClass
import org.junit.Test

/** What the coach says by itself in real games, judged with the Stockfish the app ships. */
class TeacherTest {

    private fun teacher(side: Side = Side.WHITE, level: ComputerLevel = ComputerLevel.LEVEL_3, memory: Memory = Memory.Fresh()) =
        Teacher(openings, traps, side, level, memory)

    /** The thoughts of a whole game: after each of the player's moves, and before the next. */
    private fun Teacher.listen(moves: String, side: Side, coaching: Coaching): List<Thought?> = runBlocking {
        val whole = game(moves)
        buildList {
            for (ply in 0..whole.plies.size) {
                val now = whole.moves.take(ply).fold(Game.new(), Game::play)
                if (now.isOver) break
                if (now.sideToMove == side) add(lookAhead(now, analyst.advise(now), coaching))
                else if (ply > 0) add(lookBack(now, analyst.review(now, ply, Effort.LIVE), coaching))
            }
        }
    }

    @Test
    fun `openings are named once, and their plan comes when the known moves end`() {
        val italian = teacher().listen("e4 e5 Nf3 Nc6 Bc4 Bc5 c3 Nf6 d3 d6 O-O O-O Re1 a6 Nbd2 h6 Nf1 Be6", Side.WHITE, Coaching.LIVELY)
        val named = italian.filterIsInstance<Thought.Opening>()
        assertThat(named.map { it.guide?.id }).containsExactly("italian")
        assertThat(italian.filterIsInstance<Thought.OnYourOwn>().size).isAtMost(1)
    }

    @Test
    fun `a trap is hinted at, celebrated or passed by`() {
        val before = teacher(Side.BLACK).listen("e4 e5 Nf3 Nc6 Bc4", Side.BLACK, Coaching.LIVELY)
        assertThat((before.last() as Thought.TrapIdea).trap.id).isEqualTo("shilling")
        val sprung = teacher().listen("e4 e5 Bc4 Nc6 Qh5 Nf6", Side.WHITE, Coaching.LIVELY)
        assertThat((sprung.last() as Thought.TrapSprung).trap.id).isEqualTo("scholars-mate")
        val avoided = teacher(Side.BLACK).listen("e4 e5 Bc4 Nc6 Qh5 g6", Side.BLACK, Coaching.LIVELY)
        assertThat((avoided.last() as Thought.TrapAvoided).trap.id).isEqualTo("scholars-mate")
        val fallen = game("e4 e5 Nf3 Nc6 Bc4 Nd4 Nxe5")
        assertThat(teacher().trapIn(fallen)?.id).isEqualTo("shilling")
    }

    @Test
    fun `a hard move to find is praised, an easy one is not`() {
        // Morphy's opera game: the only way to win at once.
        val opera = "e4 e5 Nf3 d6 d4 Bg4 dxe5 Bxf3 Qxf3 dxe5 Bc4 Nf6 Qb3 Qe7 Nc3 c6 Bg5 b5 Nxb5 cxb5 Bxb5+ Nbd7 O-O-O Rd8 Rxd7 Rxd7 Rd1 Qe6 Bxd7+ Nxd7 Qb8+"
        val last = game(opera)
        runBlocking {
            assertThat(analyst.review(last, last.plies.size, Effort.LIVE).isFind).isTrue()
            val recapture = game(opera.substringBefore(" dxe5 Bc4"))
            assertThat(analyst.review(recapture, recapture.plies.size, Effort.LIVE).isFind).isFalse()
        }
    }

    @Test
    fun `an opening is offered now and then, and another one each time`() {
        val memory = object : Memory {
            val fresh = Memory.Fresh()
            override var gamesSinceOffer = Int.MAX_VALUE
            override fun times(topic: String) = fresh.times(topic)
            override fun note(topic: String) = fresh.note(topic)
        }
        val start = Game.new()
        val first = checkNotNull(teacher(Side.BLACK, memory = memory).offer(start, Coaching.LIVELY))
        assertThat(first.side).isEqualTo(Side.BLACK)
        assertThat(first.level).isEqualTo(1)
        assertThat(teacher(Side.BLACK, memory = memory).offer(start, Coaching.LIVELY)).isNotEqualTo(first)

        memory.gamesSinceOffer = 1
        assertThat(teacher(memory = memory).offer(start, Coaching.LIVELY)).isNull()
        assertThat(teacher(memory = memory).offer(start, Coaching.EVERYTHING)).isNotNull()
        for (quiet in listOf(Coaching.OFF, Coaching.HINTS, Coaching.MISTAKES)) assertThat(teacher().offer(start, quiet)).isNull()
    }

    @Test
    fun `a lesson explains its moves, and asks for them the second time`() {
        val memory = Memory.Fresh()
        val guide = checkNotNull(openings.find("scotch"))
        val first = checkNotNull(teacher(memory = memory).lessonMove(guide, game("e4 e5 Nf3 Nc6")))
        assertThat(first.move.uci).isEqualTo("d2d4")
        assertThat(first.why).isNotNull()
        assertThat(first.isRecall).isFalse()
        memory.note(Memory.lesson(guide))
        assertThat(teacher(memory = memory).lessonMove(guide, game("e4 e5 Nf3 Nc6"))!!.isRecall).isTrue()
        assertThat(teacher().lessonMove(guide, game("e4 c5"))).isNull()
        assertThat(teacher().isOnTrack(guide, game("e4 c5"))).isFalse()
    }

    /** Company, not a second player: these shares are what the levels promise. */
    @Test
    fun `how often the coach speaks fits the level`() = runBlocking {
        val shares = mutableMapOf<Coaching, Double>()
        val moments = mutableListOf<Int>()
        val games = (1..4).map { seed ->
            // Two weak players, as in many a real game.
            val opponent = StockfishOpponent(engine, Random(seed))
            var game = Game.new()
            while (!game.isOver && game.plies.size < 60) {
                val decision = opponent.decide(game, ComputerLevel.LEVEL_4)
                game = if (decision is ComputerDecision.Play) game.play(decision.move) else break
            }
            game
        }
        for (coaching in listOf(Coaching.LIVELY, Coaching.EVERYTHING)) {
            var spoken = 0
            var all = 0
            for (game in games) {
                val teacher = teacher()
                val thoughts = mutableListOf<Thought>()
                for (ply in 1..game.plies.size) {
                    val now = game.moves.take(ply).fold(Game.new(), Game::play)
                    if (now.isOver) break
                    val thought = if (ply % 2 == 0) {
                        teacher.lookAhead(now, analyst.advise(now), coaching)
                    } else {
                        analyst.review(now, ply, Effort.LIVE).takeIf { it.quality < Quality.MISTAKE }?.let { teacher.lookBack(now, it, coaching) }
                    }
                    if (thought != null) thoughts += thought
                }
                spoken += thoughts.size
                all += (game.plies.size + 1) / 2
                if (coaching == Coaching.LIVELY) moments += thoughts.count { it is Thought.Moment }
            }
            shares[coaching] = spoken.toDouble() / all
        }
        println("Words per move: $shares, moments per game: $moments")
        assertWithMessage("$shares").that(shares.getValue(Coaching.LIVELY)).isIn(Range.closed(0.15, 0.5))
        // One about most moves, and one before nearly every move.
        assertWithMessage("$shares").that(shares.getValue(Coaching.EVERYTHING)).isAtLeast(1.4)
        assertThat(moments.max()).isAtMost(2)
    }

    companion object {
        private val engine = UciEngine(ProcessLauncher(System.getProperty("chessforge.stockfish")!!))
        private val analyst = Analyst(engine)
        private val openings = Openings.load()
        private val traps = Traps.load()

        @AfterClass
        @JvmStatic
        fun stop() = runBlocking { engine.release() }
    }
}
