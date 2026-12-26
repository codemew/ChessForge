package com.chessforge.player

import com.chessforge.knowledge.Academy
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.pow
import kotlin.random.Random
import kotlin.time.Duration.Companion.days
import org.junit.Test

/** Invents players whose abilities are known, and asks whether the profile finds them. */
class ProfileTest {

    private val day = 1.days.inWholeMilliseconds
    private val nobody = PlayerModel(emptyList(), emptyList())

    /** Tries at puzzles about [theme] by somebody of [strength], on the scale of games. */
    private fun puzzles(theme: String, strength: Int, count: Int, random: Random, topic: String = Topic.PUZZLES, isLong: Boolean = false): List<Try> =
        academy.problems.entries.filter { theme in it.themes && (it.length >= 3) == isLong && it.rating - 200 in strength - 500..strength + 500 }.shuffled(random).take(count).map {
            val chance = 1 / (1 + 10.0.pow((it.rating - 200 - strength) / 400.0))
            Try(it.id, topic, 50 * day, if (random.nextDouble() < chance) Outcome.ALONE else Outcome.SHOWN, 10_000)
        }

    /** Games in which every measure of [ability] goes as usual for [strength]. */
    private fun games(strengths: Map<Ability, Int>, count: Int = 30, usual: Int = 1500): PlayerModel {
        val games = List(count) { game ->
            GameCounts("$game", Measure.entries.associateWith { measure ->
                val strength = strengths.entries.firstOrNull { measure in it.key.measures }?.value ?: usual
                val chances = if (measure.isOncePerGame) 1 else 10
                // As evenly spread as it can be, so that nothing hangs on chance.
                val rate = Baseline.norm(measure).rate(strength.toDouble()) * chances
                Count(chances, ((game + 1) * rate).toInt() - (game * rate).toInt())
            })
        }
        return PlayerModel(games, games.flatMap { game -> List(10) { JudgedMove(game.gameId, it * 2 + 1, com.chessforge.analysis.Quality.GOOD, null, 0.0, 0) } })
    }

    private fun profileOf(player: PlayerModel, tries: List<Try>, studied: Map<String, Studied> = emptyMap()) = profile(player, tries, studied, curriculum) { it / day }

    @Test
    fun `there are the twelve abilities that were asked for, and every one can be shown somehow`() {
        assertThat(Ability.entries).hasSize(12)
        for (ability in Ability.entries) assertWithMessage("$ability").that(ability.measures.isNotEmpty() || ability.hasTasks).isTrue()
        // Whatever is judged by tasks has some: puzzles or lessons.
        val byLesson = academy.lessons.mapNotNull(curriculum::abilityOf).toSet()
        val byPuzzle = academy.problems.entries.flatMap { curriculum.proofOf(Try(it.id, Topic.STILL, 0, Outcome.ALONE, 0))!!.abilities }.toSet()
        assertThat(byLesson + byPuzzle).containsExactlyElementsIn(Ability.entries.filter { it.hasTasks })
    }

    @Test
    fun `nothing is said without evidence`() {
        val empty = profileOf(nobody, emptyList())
        assertThat(empty.standings.mapNotNull { it.level }).isEmpty()
        assertThat(empty.behind).isNull()
        assertThat(empty[Ability.TACTICS].missing).containsExactly(Source.GAMES, Source.TASKS)
        val few = profileOf(nobody, puzzles("fork", 1500, MIN_TASKS - 1, Random(1)))
        assertThat(few[Ability.TACTICS].level).isNull()
        assertThat(few[Ability.TACTICS].tasks.occasions).isEqualTo(MIN_TASKS - 1)
    }

    @Test
    fun `strength in new tasks is found within the stated range`() {
        for (strength in listOf(900, 1300, 1700)) {
            val hits = (1..60).count { seed -> profileOf(nobody, puzzles("fork", strength, 40, Random(seed)))[Ability.TACTICS].estimate!!.let { strength.toDouble() in it.low..it.high } }
            assertWithMessage("at $strength").that(hits / 60.0).isAtLeast(0.7)
        }
    }

    @Test
    fun `somebody can be advanced in tactics and a beginner in endgames`() {
        // An endgame can hold a tactic as well, and whoever misses it has missed both.
        val endgames = puzzles("rookEndgame", 700, 200, Random(4)).filter { Ability.TACTICS !in curriculum.proofOf(it)!!.abilities }
        val tries = puzzles("fork", 2100, 60, Random(3)) + endgames
        val profile = profileOf(games(mapOf(Ability.TACTICS to 2100, Ability.ENDGAMES to 700)), tries)
        assertThat(profile[Ability.TACTICS].level).isAtLeast(Level.INTERMEDIATE)
        assertThat(profile[Ability.ENDGAMES].level).isEqualTo(Level.BEGINNER)
        assertThat(profile.behind).isEqualTo(Ability.ENDGAMES)
        // And the academy goes on with what is behind.
        val next = newLesson(academy, emptyMap(), focus = null, strength = 1500, profile) as NextLesson.CatchUp
        assertThat(next.ability).isEqualTo(Ability.ENDGAMES)
        assertThat(curriculum.abilityOf(next.lesson)).isEqualTo(Ability.ENDGAMES)
    }

    @Test
    fun `an even player has nothing behind`() {
        val profile = profileOf(games(emptyMap()), puzzles("fork", 1500, 50, Random(5)) + puzzles("rookEndgame", 1500, 50, Random(6)))
        assertThat(profile.behind).isNull()
    }

    @Test
    fun `what has only been shown in one place does not count as advanced`() {
        val strong = puzzles("fork", 2300, 60, Random(7))
        val onlyTasks = profileOf(nobody, strong)[Ability.TACTICS]
        assertThat(onlyTasks.estimate!!.low).isGreaterThan(Level.ADVANCED.from.toDouble())
        assertThat(onlyTasks.level).isEqualTo(Level.INTERMEDIATE)
        assertThat(onlyTasks.isHeldBack).isTrue()
        assertThat(onlyTasks.missing).containsExactly(Source.GAMES)
        val both = profileOf(games(mapOf(Ability.TACTICS to 2300), count = 40), strong)[Ability.TACTICS]
        assertThat(both.level).isAtLeast(Level.ADVANCED)
        assertThat(both.isHeldBack).isFalse()
    }

    @Test
    fun `knowing an answer by heart proves nothing`() {
        val hard = academy.problems.entries.filter { "fork" in it.themes }.maxBy { it.rating }
        val first = Try(hard.id, Topic.PUZZLES, day, Outcome.SHOWN, 1)
        val others = puzzles("fork", 1200, 15, Random(8)).filter { it.task != hard.id }
        val before = profileOf(nobody, others + first)[Ability.TACTICS]
        val after = profileOf(nobody, others + first + List(20) { first.copy(atMillis = (it + 2) * day, outcome = Outcome.ALONE) })[Ability.TACTICS]
        assertThat(after).isEqualTo(before)
    }

    @Test
    fun `right after a lesson everybody can do it, so only later days count`() {
        val lesson = academy.find("pawn-structure")!!
        fun tries(at: Long) = List(12) { Try("$at:$it", lesson.id, at, Outcome.ALONE, 1) }
        val learned = mapOf(lesson.id to Studied(9, Progress(1, 11 * day), learnedAtMillis = 10 * day))
        assertThat(profileOf(nobody, tries(10 * day), learned)[Ability.PAWNS].tasks).isEqualTo(Count.NONE)
        assertThat(profileOf(nobody, tries(12 * day), learned)[Ability.PAWNS].tasks).isEqualTo(Count(12, 12))
        // A lesson that is being learned at the moment proves nothing either, but an examination does.
        assertThat(profileOf(nobody, tries(12 * day), mapOf(lesson.id to Studied(3, null)))[Ability.PAWNS].tasks).isEqualTo(Count.NONE)
        assertThat(profileOf(nobody, tries(12 * day))[Ability.PAWNS].tasks).isEqualTo(Count(12, 12))
    }

    private companion object {
        val academy = Academy.load()
        val curriculum = Curriculum(academy)
    }
}
