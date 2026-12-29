package com.chessforge.lab

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.chess.Side
import com.chessforge.data.NotebookRepository
import com.chessforge.data.RepertoireLine
import com.chessforge.data.StudyRepository
import com.chessforge.knowledge.NamedOpening
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.knowledge.OpeningNames
import com.chessforge.knowledge.OpeningTree
import com.chessforge.knowledge.OpeningWords
import com.chessforge.player.Studied
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

/** A line of the repertoire and how well it is known. */
@Immutable
data class KeptLine(val line: RepertoireLine, val studied: Studied?, val isDue: Boolean)

@Immutable
data class OpeningsUi(
    val query: String,
    /** Null while nothing is being looked for. */
    val found: List<NamedOpening>?,
    val repertoire: Map<Side, List<KeptLine>>,
    val guides: List<OpeningGuide>,
) {
    /** Lines to go through now: new ones, and those about to be forgotten. */
    val due: Int get() = repertoire.values.sumOf { lines -> lines.count { it.isDue } }
}

/**
 * All openings there are, those the player wants to know by heart, and a way to find one.
 *
 * @param words what the openings are called on the page.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OpeningsViewModel(
    private val notebook: NotebookRepository,
    study: StudyRepository,
    guides: suspend () -> List<OpeningGuide>,
    private val clock: () -> Long,
    private val words: OpeningWords,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val tree by lazy { OpeningTree(OpeningNames.instance, words) }
    private val found = query.mapLatest { text -> if (text.isBlank()) null else tree.search(text) }.flowOn(Dispatchers.Default)

    /** Null until everything has been read. */
    val state: StateFlow<OpeningsUi?> = combine(query, found, notebook.repertoire, study.lessons, flow { emit(guides()) }) { query, found, lines, lessons, guides ->
        val now = clock()
        OpeningsUi(
            query,
            found.takeIf { query.isNotBlank() },
            Side.entries.associateWith { side ->
                lines.filter { it.side == side }.map { line -> lessons[line.lesson].let { KeptLine(line, it, isDue = it?.isLearned != true || it.isDue(now)) } }
            },
            guides,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun search(text: String) {
        query.value = text.take(MOST)
    }

    fun drop(line: RepertoireLine) = notebook.drop(line)

    private companion object {
        const val MOST = 200
    }
}
