package com.chessforge.progress

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.chess.Fen
import com.chessforge.data.EntryKind
import com.chessforge.data.JournalEntry
import com.chessforge.data.JournalRepository
import com.chessforge.knowledge.JournalTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Which entries are shown. */
@Immutable
data class JournalFilter(val kind: EntryKind? = null, val theme: String? = null)

@Immutable
data class JournalUi(
    /** Those that fit the filter, latest first. */
    val entries: List<JournalEntry>,
    val total: Int,
    /** Kinds that there are entries of. */
    val kinds: List<EntryKind>,
    /** What comes up more than once, with the number of entries, most often first. */
    val themes: List<Pair<JournalTheme, Int>>,
    val filter: JournalFilter,
) {
    val theme: JournalTheme? get() = themes.firstOrNull { it.first.id == filter.theme }?.first
}

class JournalViewModel(journal: JournalRepository, load: () -> List<JournalTheme>) : ViewModel() {

    private val filter = MutableStateFlow(JournalFilter())

    /** Null until the journal has been read. */
    val state: StateFlow<JournalUi?> = combine(journal.entries, filter, flow { emit(load()) }) { entries, filter, themes ->
        val counted = themes.map { theme -> theme to entries.count { theme.isIn(it.text) } }.filter { it.second >= 2 }.sortedByDescending { it.second }.take(MOST_THEMES)
        val theme = counted.firstOrNull { it.first.id == filter.theme }?.first
        JournalUi(
            entries.filter { (filter.kind == null || it.kind == filter.kind) && theme?.isIn(it.text) != false },
            entries.size,
            EntryKind.entries.filter { kind -> entries.any { it.kind == kind } },
            counted,
            filter,
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Null shows every kind. */
    fun show(kind: EntryKind?) = filter.update { it.copy(kind = kind) }

    /** Shows the entries about [theme], or all of them again. */
    fun show(theme: JournalTheme) = filter.update { it.copy(theme = theme.id.takeIf { id -> id != it.theme }) }

    private companion object {
        const val MOST_THEMES = 4
    }
}

/**
 * One entry, being written. It is kept as soon as the page is left, in whatever way, so that nothing written is ever lost.
 *
 * @param blank what the entry is if there is none with this id yet.
 */
class EntryViewModel(private val blank: JournalEntry, private val journal: JournalRepository) : ViewModel() {

    private val mutableState = MutableStateFlow<JournalEntry?>(null)

    /** Null until it has been looked up. */
    val state: StateFlow<JournalEntry?> = mutableState.asStateFlow()
    private var saved: JournalEntry = blank

    init {
        viewModelScope.launch {
            journal.find(blank.id)?.let { saved = it }
            mutableState.value = saved
        }
    }

    fun write(text: String) = mutableState.update { it?.copy(text = text.take(MOST_LETTERS)) }
    fun choose(kind: EntryKind) = mutableState.update { it?.copy(kind = kind) }

    fun save() {
        val entry = state.value ?: return
        // Emptying the page by accident must not take away what was there. Deleting has a button of its own.
        if (entry == saved || entry.text.isBlank()) return
        saved = entry
        journal.save(entry)
    }

    fun delete() {
        journal.delete(blank.id)
        mutableState.value = null
    }

    override fun onCleared() = save()

    companion object {
        /** Ten pages. */
        const val MOST_LETTERS = 20_000

        fun blank(id: String, kind: EntryKind?, nowMillis: Long, fen: String?, gameId: String?, ply: Int?) =
            JournalEntry(id, kind ?: EntryKind.OBSERVATION, "", nowMillis, fen?.let(Fen::parseOrNull), gameId, ply)
    }
}
