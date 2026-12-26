package com.chessforge.knowledge

import com.chessforge.chess.San
import com.chessforge.chess.TerminalState
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.util.concurrent.ConcurrentLinkedQueue
import org.junit.Test

class AcademyTest {

    /** What the specification of the academy asks of every lesson. */
    /** What the specification asks of every lesson, without exceptions for those that happen to lack something. */
    @Test
    fun `every lesson explains, shows, lets the player try, warns, asks and comes back`() {
        assertThat(academy.courses).hasSize(9)
        for (course in academy.courses) assertWithMessage("$course").that(course.lessons.size).isAtLeast(5)
        for (lesson in academy.lessons) {
            val shown = lesson.steps.filterIsInstance<Step.Show>()
            assertWithMessage("$lesson shows moves").that(shown.any { it.moves.isNotEmpty() }).isTrue()
            assertWithMessage("$lesson warns of a mistake").that(shown.any { it.isWarning }).isTrue()
            // Where there are no moves to make yet, touching the squares is the exercise.
            assertWithMessage("$lesson has a guided exercise").that(lesson.steps.any { it is Step.Find && it.hint != null } || lesson.id == "board").isTrue()
            assertWithMessage("$lesson has an exercise of its own to do alone").that(lesson.steps.any { it is Step.Find && !it.isGuided || it is Step.Touch || it is Step.Avoid }).isTrue()
            assertWithMessage("$lesson asks a question").that(lesson.steps.any { it is Step.Ask }).isTrue()
            assertWithMessage("$lesson has something to come back to").that(lesson.drills).isNotEmpty()
            assertWithMessage("$lesson comes back").that(academy.revision(lesson, 1, emptyMap(), 1).size).isAtLeast(Academy.REVISION - 1)
        }
    }

    @Test
    fun `every revision has tasks the player has not seen`() {
        for (lesson in academy.lessons) {
            val seen = lesson.tasks.associate { it.id to 1L }.toMutableMap()
            for (round in 1..3) {
                val fresh = academy.revision(lesson, round, seen, seed = round).filter { it.id !in seen }
                assertWithMessage("$lesson, revision $round").that(fresh.size).isAtLeast(2)
                for (task in fresh) seen[task.id] = round + 1L
            }
        }
    }

    /** Module by module, what the specification names. */
    @Test
    fun `the curriculum leaves nothing out`() {
        val lessons = academy.lessons.map { it.id }
        assertThat(lessons).containsAtLeastElementsIn(
            (
                "knight king-and-pawn lines check checkmate stalemate castling special-pawns notation first-mates " +
                    "centre development king-safety tempo opening-mistakes initiative " +
                    "forks pins skewers discoveries combinations sacrifices lures overworked lines-open in-between mating-nets calculation " +
                    "pawn-structure outposts open-files bishops space coordination prophylaxis " +
                    "italian-game queens-gambit against-e4 against-d4 leaving-the-book structures traps " +
                    "plans candidates exchanges breaks king-attack worst-piece " +
                    "pawn-square opposition key-squares rooks minor-pieces lucena philidor zugzwang " +
                    "deep-calculation imbalances positional-sacrifice restraint defence decisions"
                ).split(' '),
        )
    }

    @Test
    fun `texts are short enough for a card`() {
        fun check(where: String, text: String?, limit: Int) {
            if (text != null) assertWithMessage("$where: $text").that(text.length).isAtMost(limit)
        }
        for (lesson in academy.lessons + academy.games.lessons) {
            check("$lesson", lesson.goal, 100)
            check("$lesson", lesson.pun, 110)
            for (step in lesson.steps) {
                check("$lesson", step.words, 210)
                if (step is Step.Show) for (told in step.moves) check("$lesson", told.words, 170)
                if (step is Step.Task) check("$lesson", step.praise, 150)
                if (step is Step.Find) check("$lesson", step.hint, 110)
                if (step is Step.Find) check("$lesson", step.other, 120)
                if (step is Step.Ask) for (answer in step.answers) check("$lesson", answer, 60)
            }
        }
    }

    @Test
    fun `every lesson and every task has a name of its own`() {
        val all = academy.lessons + academy.games.lessons
        assertThat(all.map { it.id } + all.flatMap { lesson -> lesson.tasks.map { it.id } }).containsNoDuplicates()
    }

    @Test
    fun `famous games are shown whole and leave the great moves to the player`() {
        assertThat(academy.games.lessons.size).isAtLeast(15)
        for (game in academy.games.lessons) {
            assertWithMessage("$game").that(game.tasks.size).isAtLeast(3)
            // Every page goes on where the last one ended, once the move that was asked for has been played.
            game.steps.zipWithNext { before, after ->
                if (before is Step.Show && before.moves.isNotEmpty() && after.position != before.position) {
                    val end = before.moves.fold(before.position) { position, told -> position.play(told.move) }
                    assertWithMessage("$game: ${after.words}").that(after.position == end || game.steps.last() == after).isTrue()
                }
                if (before is Step.Find && after is Step.Show) assertWithMessage("$game: ${after.words}").that(after.moves.first().move).isEqualTo(before.problem.line.first())
            }
        }
    }

    @Test
    fun `the openings named in lessons exist`() {
        val openings = Openings.load()
        for (lesson in academy.lessons) for (id in lesson.openings) assertWithMessage("$lesson: $id").that(openings.find(id)).isNotNull()
    }

    @Test
    fun `every kind of position that lessons ask for is in the collection`() {
        for (lesson in academy.lessons) for (theme in lesson.drills.filterNot(Made::isMade)) {
            assertWithMessage("$lesson: $theme").that(academy.problems.entries.count { theme in it.themes && it.rating in lesson.rating }).isAtLeast(4)
        }
    }

    /** Stockfish has the last word on what is called right, better or a mistake. */
    @Test
    fun `right moves are right, others are not, and mistakes are mistakes`() {
        val waiting = ConcurrentLinkedQueue((academy.lessons + academy.games.lessons).flatMap { lesson -> lesson.steps.mapIndexed { index, step -> "${lesson.id}:${index + 1}" to step } })
        val wrong = ConcurrentLinkedQueue<String>()
        Judge.crowd { quick, judge ->
            while (true) {
                val (name, step) = waiting.poll() ?: break
                // A quick look settles most of it; what looks wrong gets a long one.
                if (complaints(step, quick).isEmpty()) continue
                complaints(step, judge).mapTo(wrong) { "$name $it   [${step.position.fen}]" }
            }
        }
        assertThat(waiting).isEmpty()
        assertWithMessage(wrong.joinToString("\n", "\n", "\n")).that(wrong.size).isEqualTo(0)
    }

    private fun complaints(step: Step, judge: Judge): List<String> = buildList {
        when (step) {
            is Step.Show -> check(step, judge, ::add)
            is Step.Find -> check(step, judge, ::add)
            is Step.Avoid -> check(step, judge, ::add)
            else -> Unit
        }
    }

    private fun check(step: Step.Show, judge: Judge, complain: (String) -> Unit) {
        if (step.isWarning && step.moves.isNotEmpty() && step.moves.none { it.isMistake }) complain("warns of nothing")
        var position = step.position
        val victim = step.moves.indexOfFirst { it.isMistake }
        step.moves.forEachIndexed { index, told ->
            val (first, best) = judge.moves(position, 1).entries.first()
            val cost = if (told.move == first) 0.0 else best - judge.chanceAfter(position, told.move)
            val san = San.format(position, told.move)
            when {
                told.isMistake -> if (cost < 0.05) complain("$san is no mistake: %.2f".format(cost))
                // Whoever has just gone wrong may go on doing so.
                victim >= 0 && index > victim && (index - victim) % 2 == 0 -> Unit
                cost > 0.13 -> complain("$san costs %.2f, better ${San.format(position, judge.best(position))}".format(cost))
            }
            position = position.play(told.move)
        }
    }

    private fun check(step: Step.Find, judge: Judge, complain: (String) -> Unit) {
        val problem = step.problem
        for (index in problem.line.indices step 2) {
            val position = problem.after(index)
            val move = problem.line[index]
            if (problem.answer(index, move) == Answer.Wrong) complain("rejects its own solution")
            val moves = judge.moves(position, 6)
            val best = moves.values.first()
            val right = setOf(move) + if (index == 0) problem.also else emptySet()
            for (answer in right) {
                val cost = best - judge.chanceAfter(position, answer)
                if (cost > if (step.other == null) 0.06 else 0.09) complain("${San.format(position, answer)} costs %.2f, better ${San.format(position, moves.keys.first())}".format(cost))
            }
            // Whoever is asked for mate sees that another move is not mate, however strong it is.
            if (index > 0 || step.other != null || position.play(move).terminalState is TerminalState.Checkmate) continue
            val worst = right.minOf { judge.chanceAfter(position, it) }
            for ((other, chance) in moves) {
                if (other in right || problem.answer(index, other) != Answer.Wrong) continue
                if (chance > worst - 0.06) complain("${San.format(position, other)} is as good as ${San.format(position, move)}: %.2f and %.2f".format(chance, worst))
            }
        }
    }

    /** There is a way past the trap, and the trap is one. */
    private fun check(step: Step.Avoid, judge: Judge, complain: (String) -> Unit) {
        val moves = judge.moves(step.position, 6)
        val cost = moves.values.first() - judge.chanceAfter(step.position, step.slip)
        if (cost < 0.07) complain("${San.format(step.position, step.slip)} is harmless: %.2f".format(cost))
        if (moves.none { (move, chance) -> move != step.slip && chance > moves.values.first() - 0.05 }) complain("leaves no way out")
        if (!step.position.play(step.slip).isLegal(step.after.first())) complain("is not punished by ${step.after.first()}")
    }

    @Test
    fun `a trap comes back whenever its lesson is revised`() {
        val lesson = academy.find("trap-shilling")!!
        val seen = lesson.tasks.associate { it.id to 9L }
        assertThat(academy.revision(lesson, 1, seen, 4).map { it.id }).contains("trap-shilling:1")
    }

    @Test
    fun `positions to touch are made as asked`() {
        for (lesson in academy.lessons) for (step in academy.revision(lesson, 0, emptyMap(), 7)) {
            if (step is Step.Touch) {
                // Castling may be impossible, and finding that out is part of the task.
                if (step.look != Look.Castling) assertThat(step.squares).isNotEmpty()
                if (step.from != null) assertThat(step.squares).isEqualTo(step.position.legalMovesFrom(step.from).map { it.to }.toSet())
            }
        }
        assertThat(Reach.make("reach:knight", kotlin.random.Random(3)).position.pieces).hasSize(8)
    }

    @Test
    fun `revision prefers what has not been seen, and grows harder`() {
        val lesson = academy.find("forks")!!
        val first = academy.revision(lesson, 0, emptyMap(), 1).filterIsInstance<Step.Find>()
        val seen = first.associate { it.id to 5L }
        val second = academy.revision(lesson, 0, seen, 2).filterIsInstance<Step.Find>()
        assertThat(second.map { it.id }).containsNoneIn(first.map { it.id })
        fun ratings(stage: Int) = academy.revision(lesson, stage, emptyMap(), 1).filterIsInstance<Step.Find>().map { it.problem.rating!! }.average()
        assertThat(ratings(4)).isGreaterThan(ratings(0) + 500)
    }

    @Test
    fun `an examination covers every lesson of its course`() {
        for (course in academy.courses) {
            val tasks = academy.examination(course, emptyMap(), 1)
            assertWithMessage("$course").that(tasks.map { it.first }.toSet()).containsExactlyElementsIn(course.lessons)
            assertThat(tasks.map { it.second.id }).containsNoDuplicates()
        }
    }

    companion object {
        private val academy by lazy { Academy.load() }
    }
}
