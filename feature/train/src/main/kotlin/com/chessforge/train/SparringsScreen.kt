package com.chessforge.train

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.data.StudyRepository
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ListRow
import com.chessforge.design.SectionCard
import com.chessforge.design.SlideSwitch
import com.chessforge.knowledge.AnswerBook
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Question
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

/** One opening to go through with Professor Hoot; [guide] is null for all of them together. */
@Immutable
data class SparringRow(
    val guide: OpeningGuide?,
    /** What is on the board when the two of them begin. */
    val moves: List<Move>,
    /** Null until it has been counted. */
    val known: Known? = null,
)

@Immutable
data class SparringsUi(val side: Side, val all: SparringRow, val rows: List<SparringRow>)

class SparringsViewModel(study: StudyRepository, private val books: suspend () -> Pair<AnswerBook, Openings>) : ViewModel() {

    private val side = MutableStateFlow(Side.WHITE)

    /** The openings first, and what there is to know about each of them a moment later. */
    private val openings: Flow<Map<SparringRow, Map<Side, Set<Question>>>> = flow {
        val (book, words) = books()
        val rows = listOf(SparringRow(null, emptyList())) + words.guides.map { SparringRow(it, words.beginning(it)) }
        emit(rows.associateWith { emptyMap() })
        emit(rows.associateWith { row -> row.moves.fold(Position.START, Position::play).let { position -> Side.entries.associateWith { book.questions(position, it) } } })
    }

    /** Null until the openings have been read. */
    val state: StateFlow<SparringsUi?> = combine(side, openings, study.lessons) { side, openings, studied ->
        val rows = openings.map { (row, questions) -> row.copy(known = questions[side]?.known(studied)) }
        SparringsUi(side, rows.first(), rows.drop(1))
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun choose(side: Side) {
        this.side.value = side
    }
}

/** Every opening to be gone through with Professor Hoot, from either side of the board. */
@Composable
fun SparringsScreen(ui: SparringsUi?, onChoose: (Side) -> Unit, onOpen: (SparringRow, Side) -> Unit, onLeave: () -> Unit, modifier: Modifier = Modifier) =
    ListPage(stringResource(R.string.train_sparring), stringResource(R.string.train_sparring_about), onLeave, modifier) {
        if (ui == null) return@ListPage
        item(key = "side") {
            val (white, black) = stringResource(R.string.train_sparring_white) to stringResource(R.string.train_sparring_black)
            Box(Modifier.fillMaxWidth(), Alignment.Center) {
                SlideSwitch(white, black, ui.side == Side.BLACK, { onChoose(if (it) Side.BLACK else Side.WHITE) }, stringResource(R.string.train_sparring_side), if (ui.side == Side.WHITE) white else black, half = 124.dp)
            }
        }
        item(key = "all") {
            ActionCard(
                Art.OWL, stringResource(R.string.train_sparring_all),
                stringResource(if (ui.side == Side.WHITE) R.string.train_sparring_all_white else R.string.train_sparring_all_black),
                ui.all.known.orSpace(), { onOpen(ui.all, ui.side) },
            )
        }
        for ((isOwn, rows) in ui.rows.groupBy { it.guide?.side == ui.side }.toSortedMap(reverseOrder())) item(key = isOwn) {
            SectionCard(stringResource(if (isOwn) R.string.train_sparring_own else R.string.train_sparring_met), art = if (isOwn) Art.COMPASS else Art.SHIELD) {
                Column { for (row in rows) row.guide?.let { guide -> ListRow(null, guide.name, guide.idea, row.known.orSpace(), onClick = { onOpen(row, ui.side) }) } }
            }
        }
    }

/** Until it has been counted there is room for it, or everything would move away from under the finger. */
@Composable
private fun Known?.orSpace(): String = if (this == null) "\u00a0" else knownText(this)

@Composable
internal fun knownText(known: Known): String = pluralStringResource(R.plurals.train_sparring_known, known.all, known.seen, known.all, known.known)
