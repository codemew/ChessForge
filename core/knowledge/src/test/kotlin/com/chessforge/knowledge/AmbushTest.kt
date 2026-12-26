package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.util.concurrent.ConcurrentLinkedQueue
import org.junit.Test

class AmbushTest {

    private val ambushes = Ambushes.load()

    @Test
    fun `there are enough for every theme, from easy to hard`() {
        assertThat(ambushes.entries.map { it.id }).containsNoDuplicates()
        assertThat(ambushes.entries.map { it.theme }.toSet()).containsExactlyElementsIn(ambushes.themes)
        for (theme in ambushes.themes) {
            val ratings = ambushes.entries.filter { it.theme == theme }.map { it.rating }
            assertWithMessage(theme).that(ratings.size).isAtLeast(10)
            assertWithMessage(theme).that(ratings.max() - ratings.min()).isAtLeast(400)
        }
    }

    @Test
    fun `an ambush survives being kept with its game`() {
        for (ambush in ambushes.entries.map { it.ambush } + Traps.load().all.map(Ambush::of)) assertThat(Ambush.of(ambush.asOpening())).isEqualTo(ambush)
        for (other in listOf(null, "italian", "line:e2e4", "ambush:", "ambush:a:fork:x:e2e4", "ambush:a:fork:0:e9e4")) assertThat(Ambush.of(other)).isNull()
    }

    @Test
    fun `falling for it, walking past and going elsewhere are told apart`() {
        val trap = Ambush.of(Traps.load().find("scholars-mate")!!)
        val line = trap.line
        assertThat(trap.hasSprung(line.take(trap.slip))).isFalse()
        assertThat(trap.isAvoided(line.take(trap.slip))).isFalse()
        assertThat(trap.hasSprung(line.take(trap.slip + 1))).isTrue()
        assertThat(trap.hasSprung(line)).isTrue()
        val other = Move.parseUci("a7a6")
        assertThat(trap.isAvoided(line.take(trap.slip) + other)).isTrue()
        // Whoever has left the line before has not met the trap at all.
        assertThat(trap.isAvoided(listOf(other) + line.drop(1))).isFalse()
    }

    @Test
    fun `the next one is new and fits`() {
        val first = ambushes.choose("fork", 1200, emptyMap())
        assertThat(first.rating).isIn(1000..1400)
        val second = ambushes.choose("fork", 1200, mapOf(Ambushes.taskOf(first.id) to 5L))
        assertThat(second.id).isNotEqualTo(first.id)
    }

    /** The natural move is really a mistake, it is punished as the line says, and there is more than one good way. */
    @Test
    fun `Stockfish agrees that something is lurking`() {
        val waiting = ConcurrentLinkedQueue(ambushes.entries)
        val wrong = ConcurrentLinkedQueue<String>()
        Judge.crowd { quick, thorough ->
            while (true) {
                val entry = waiting.poll() ?: break
                fun complaint(judge: Judge): String? {
                    val line = entry.ambush.line
                    val position = entry.position
                    if (!position.isLegal(line.first())) return "${entry.id}: ${line.first()} is not legal"
                    val moves = judge.moves(position, 4)
                    val best = moves.values.first()
                    val cost = best - judge.chanceAfter(position, line.first())
                    val good = moves.count { (move, chance) -> move != line.first() && chance > best - 0.08 }
                    val answered = position.play(line.first())
                    return when {
                        cost < 0.15 -> "${entry.id}: ${line.first()} costs only %.2f".format(cost)
                        good < 2 -> "${entry.id}: only $good good moves"
                        best < 0.35 -> "${entry.id}: lost anyway, %.2f".format(best)
                        judge.moves(answered, 1).values.first() - judge.chanceAfter(answered, line[1]) > 0.1 -> "${entry.id}: ${line[1]} does not punish it"
                        else -> null
                    }
                }
                if (complaint(quick) != null) complaint(thorough)?.let(wrong::add)
            }
        }
        assertThat(waiting).isEmpty()
        assertWithMessage(wrong.joinToString("\n")).that(wrong.size).isEqualTo(0)
    }
}
