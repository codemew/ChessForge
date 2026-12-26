package com.chessforge.library

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.chess.PgnGame
import com.chessforge.chess.PgnReader
import com.chessforge.chess.Side
import com.chessforge.data.GameRepository
import com.chessforge.game.toRecord
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class ImportState(
    val isReading: Boolean = false,
    /** Null until something has been read. Empty if there was no game in it. */
    val games: List<PgnGame>? = null,
    /** Players who could be the one holding the device, the likeliest first. */
    val names: List<String> = emptyList(),
    /** Which of [names] it is, or null for none of them. */
    val self: String? = null,
)

/** Reads games in PGN and, once the player has said who they are in them, adds them to the others. */
class ImportViewModel(private val repository: GameRepository, private val clock: () -> Long) : ViewModel() {

    private val mutableState = MutableStateFlow(ImportState())
    val state: StateFlow<ImportState> = mutableState.asStateFlow()

    /** @param load gets the text; null if it could not be read. */
    fun read(load: suspend () -> String?) {
        mutableState.value = ImportState(isReading = true)
        viewModelScope.launch {
            val text = load().orEmpty()
            val games = withContext(Dispatchers.Default) { PgnReader.read(text).filter { it.moves.isNotEmpty() } }
            val names = names(games)
            // Somebody who plays in all of many games has exported their own.
            val self = names.firstOrNull()?.takeIf { name -> games.size > 2 && games.all { sideOf(it, name) != null } }
            mutableState.value = ImportState(games = games, names = names, self = self)
        }
    }

    private fun names(games: List<PgnGame>): List<String> {
        val counts = games.flatMap { listOfNotNull(it.tag("White"), it.tag("Black")) }.groupingBy { it }.eachCount()
        val least = if (games.size == 1) 1 else 2
        return counts.filterValues { it >= least }.entries.sortedByDescending { it.value }.take(NAMES).map { it.key }
    }

    fun choose(name: String?) = mutableState.update { it.copy(self = name) }

    /** Saves everything that was read. Returns the ids. */
    fun import(): List<String> {
        val current = state.value
        val now = clock()
        val records = current.games.orEmpty().map { game -> game.toRecord(current.self?.let { sideOf(game, it) }, playedAt(game) ?: now) }
        records.forEach(repository::save)
        return records.map { it.id }.distinct()
    }

    private fun sideOf(game: PgnGame, name: String): Side? = when (name) {
        game.tag("White") -> Side.WHITE
        game.tag("Black") -> Side.BLACK
        else -> null
    }

    /** At noon of the day in the file; a time is rarely given, and never says where. */
    private fun playedAt(game: PgnGame): Long? = listOf("UTCDate", "Date").firstNotNullOfOrNull { tag ->
        try {
            game.tag(tag)?.let { LocalDate.parse(it, DATE).atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() }
        } catch (_: DateTimeParseException) {
            // "1912.??.??" and the like
            null
        }
    }

    private companion object {
        const val NAMES = 4
        val DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("uuuu.MM.dd")
    }
}
