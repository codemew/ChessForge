package com.chessforge.progress

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.data.EntryKind
import com.chessforge.data.JournalEntry
import com.chessforge.data.Storage
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Endgame
import com.chessforge.knowledge.JournalTheme
import com.chessforge.player.Confidence
import com.chessforge.player.Count
import com.chessforge.player.Outcome
import com.chessforge.player.Span
import com.chessforge.player.Topic
import com.google.common.truth.Truth.assertThat
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class RecordTest {

    private var now = at(4, 11)
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val storage = Storage(ApplicationProvider.getApplicationContext<Context>(), scope) { now }

    @Before
    fun setUp() = Dispatchers.setMain(Dispatchers.Unconfined)

    @After
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    private fun at(month: Int, day: Int) = LocalDateTime.of(2026, month, day, 12, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
    private suspend fun <T : Any> Flow<T?>.await(isThere: (T) -> Boolean): T = withTimeout(30.seconds) { first { it != null && isThere(it) }!! }

    private fun won(id: String, millis: Long) = storage.games.save(
        GameRecord(id, GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_2, true), listOf("f2f3", "e7e5").fold(Game.new()) { game, uci -> game.play(Move.parseUci(uci)) }.resign(Side.BLACK), millis, millis),
    )

    @Test
    fun `one can go back to where it began, and no further than today`() = runBlocking<Unit> {
        now = at(2, 3)
        storage.study.note("puzzle", Topic.PUZZLES, Outcome.ALONE, 60_000)
        now = at(3, 31)
        storage.study.finish("forks", listOf(Outcome.ALONE))
        now = at(4, 1)
        storage.study.finish(Endgame.all().first().lesson, listOf(Outcome.ALONE))
        storage.study.finish("line:WHITE:e2e4", listOf(Outcome.ALONE))
        storage.notebook.keep(Side.WHITE, listOf(Move.parseUci("e2e4")), "King’s pawn")
        won("a", at(4, 2))
        // Saturday the 11th of April; the week began on Monday the 6th.
        now = at(4, 11)
        val record = RecordViewModel(
            storage.games, storage.reviews, storage.practice, storage.study, storage.notebook, storage.journal, { Academy.load() }, Endgame.all(), { now }, ZoneOffset.UTC, DayOfWeek.MONDAY,
        )
        storage.study.seenAt()
        val first = record.state.await { it.months.size == 3 && it.hasEarlier }
        assertThat(first.back.isEmpty).isTrue()
        assertThat(first.isNow).isTrue()
        record.later()
        record.earlier()
        val week = record.state.await { it.back.games == 1 }
        assertThat(week.isNow).isFalse()
        assertThat(week.learned).containsExactly("Forks", "Two rooks", "King’s pawn").inOrder()
        assertThat(week.back.days).isEqualTo(3)

        record.show(Span.MONTH)
        // The week had begun in March.
        val march = record.state.await { it.back.stretch.span == Span.MONTH }
        assertThat(march.back.stretch.from.monthValue).isEqualTo(3)
        assertThat(march.learned).containsExactly("Forks")
        record.earlier()
        val february = record.state.await { it.back.stretch.from.monthValue == 2 }
        assertThat(february.back.tasks).isEqualTo(Count(1, 1))
        assertThat(february.hasEarlier).isFalse()
        record.earlier()
        assertThat(record.state.value!!.back.stretch.from.monthValue).isEqualTo(2)
        assertThat(february.months.map { it.days }).containsExactly(1, 1, 2).inOrder()
        assertThat(february.knowledge.single { it.name == "Tactics" }.learned).isEqualTo(1)
    }

    @Test
    fun `ratings from elsewhere come and go`() = runBlocking<Unit> {
        val record = RecordViewModel(
            storage.games, storage.reviews, storage.practice, storage.study, storage.notebook, storage.journal, { Academy.load() }, Endgame.all(), { now }, ZoneOffset.UTC,
        )
        storage.study.note("a", Topic.PUZZLES, Outcome.SHOWN, 1, Confidence.CERTAIN)
        record.rate("Club", 1400)
        record.rate("Club", 1450)
        val ui = record.state.await { it.ratings.size == 2 && it.confidence.isNotEmpty() }
        assertThat(ui.ratings.map { it.value }).containsExactly(1450, 1400).inOrder()
        assertThat(ui.confidence).containsExactly(Confidence.CERTAIN, Count(1, 0))
        record.delete(ui.ratings.last())
        assertThat(record.state.await { it.ratings.size == 1 }.ratings.single().value).isEqualTo(1450)
    }

    @Test
    fun `what is written is kept when the page is left, and what was deleted stays away`() = runBlocking<Unit> {
        val journal = storage.journal
        fun open(id: String) = EntryViewModel(EntryViewModel.blank(id, EntryKind.PLAN, now, Position.START.fen, "game", 0), journal)
        val empty = open("empty")
        empty.state.await { true }
        empty.save()
        val page = open("a")
        assertThat(page.state.await { true }.position).isEqualTo(Position.START)
        page.write("Castle first")
        page.save()
        assertThat(journal.find("a")!!.text).isEqualTo("Castle first")
        assertThat(journal.find("empty")).isNull()

        now += 1_000
        val again = open("a")
        assertThat(again.state.await { true }.text).isEqualTo("Castle first")
        again.choose(EntryKind.IDEA)
        again.write("   ")
        again.save()
        assertThat(journal.find("a")!!.kind).isEqualTo(EntryKind.PLAN)
        again.write("Castle first, then push")
        again.save()
        assertThat(journal.find("a")).isEqualTo(JournalEntry("a", EntryKind.IDEA, "Castle first, then push", now - 1_000, Position.START, "game", 0))
        again.delete()
        again.save()
        assertThat(journal.find("a")).isNull()
    }

    @Test
    fun `the journal can be looked at by kind and by what it is about`() = runBlocking<Unit> {
        val texts = listOf(EntryKind.MISTAKE to "Hurried and lost a rook", EntryKind.LESSON to "Do not rush", EntryKind.PLAN to "Double the rooks", EntryKind.MISTAKE to "Missed a fork")
        texts.forEachIndexed { index, (kind, text) -> storage.journal.save(JournalEntry("$index", kind, text, index.toLong())) }
        val journal = JournalViewModel(storage.journal) { JournalTheme.all() }
        val all = journal.state.await { it.total == 4 }
        assertThat(all.entries.map { it.id }).containsExactly("3", "2", "1", "0").inOrder()
        assertThat(all.kinds).containsExactly(EntryKind.PLAN, EntryKind.MISTAKE, EntryKind.LESSON).inOrder()
        // Once is no pattern.
        val (theme, count) = all.themes.single()
        assertThat(theme.id to count).isEqualTo("time" to 2)
        journal.show(theme)
        assertThat(journal.state.await { it.theme != null }.entries.map { it.id }).containsExactly("1", "0").inOrder()
        journal.show(EntryKind.MISTAKE)
        assertThat(journal.state.await { it.filter.kind != null }.entries.map { it.id }).containsExactly("0")
        journal.show(theme)
        assertThat(journal.state.await { it.theme == null }.entries.map { it.id }).containsExactly("3", "0").inOrder()
    }
}
