package com.chessforge.lab

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Advice
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Effort
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.captureBefore
import com.chessforge.chess.Branch
import com.chessforge.chess.ENGINE_MARK
import com.chessforge.chess.Fen
import com.chessforge.chess.IllegalMoveException
import com.chessforge.chess.Move
import com.chessforge.chess.MoveTree
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.coach.Phrasebook
import com.chessforge.data.GameRepository
import com.chessforge.data.NotebookRepository
import com.chessforge.data.RepertoireLine
import com.chessforge.engine.EngineException
import com.chessforge.engine.EngineLine
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.knowledge.Continuation
import com.chessforge.knowledge.NamedOpening
import com.chessforge.knowledge.NamedVariation
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.knowledge.OpeningNames
import com.chessforge.knowledge.OpeningTree
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Trap
import com.chessforge.knowledge.Traps
import com.chessforge.knowledge.Variations
import com.chessforge.player.OwnOpenings
import com.chessforge.player.Tally
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the laboratory is opened with. */
sealed interface LabSource {
    /** The usual starting position, or any other, with some moves already made. */
    data class Setup(val fen: String? = null, val moves: List<Move> = emptyList()) : LabSource

    /** One of the player's games, after [ply] moves. The game itself is never changed. */
    data class Played(val gameId: String, val ply: Int) : LabSource
    data class Saved(val noteId: String) : LabSource
}

/** Whoever opens the laboratory on [ENGINE] has asked Stockfish. */
enum class LabPanel { MOVES, ENGINE, OPENING }

/** What Stockfish says while it is asked. */
@Immutable
data class EngineUi(
    val isOn: Boolean = false,
    val isWorking: Boolean = false,
    val hasFailed: Boolean = false,
    /** The best moves here, the best one first. */
    val lines: List<EngineLine> = emptyList(),
    /** What there is to say about the best of them. */
    val best: Advice? = null,
    /** The player's own ideas here, judged. */
    val ideas: List<MoveReview> = emptyList(),
    /** The move that led here, judged, if it was the player's own idea. */
    val last: MoveReview? = null,
)

/** What is known about the opening on the board. */
@Immutable
data class OpeningUi(
    /** The name of this position, or of the last one before it that has one. */
    val name: NamedOpening?,
    val isNamed: Boolean,
    val guide: OpeningGuide?,
    /** Why the last move is played. */
    val why: String?,
    val traps: List<Trap>,
    val continuations: List<Continuation>,
    /** What was played here in the player's own games. */
    val own: Map<Move, Tally>,
    /** The sides for which this very line is kept. */
    val kept: List<RepertoireLine>,
    /** The variation that begins with the last move. */
    val entered: NamedVariation? = null,
)

@Immutable
data class LabUi(
    val tree: MoveTree,
    /** Where in the tree the player is. */
    val path: List<Move> = emptyList(),
    /** The moves of the real game, if there is one. */
    val game: List<Move> = emptyList(),
    /** The players of the game, or the name it was saved under. */
    val name: String? = null,
    val mode: GameMode? = null,
    val orientation: Side = Side.WHITE,
    val panel: LabPanel = LabPanel.MOVES,
    val engine: EngineUi = EngineUi(),
    /** Null while it is being looked up, and where games do not begin like this. */
    val opening: OpeningUi? = null,
    val noteId: String? = null,
    val isSaved: Boolean = true,
    /** Keeps Professor Hoot from repeating himself. */
    val phrases: Phrasebook = Phrasebook(0),
) {
    val position: Position by lazy(LazyThreadSafetyMode.PUBLICATION) { tree.position(path) }
    val lastMove: Move? get() = path.lastOrNull()
    val branch: Branch? get() = tree.at(path)
    val next: List<Branch> get() = tree.next(path)

    /** How many moves have been made since the real game was left; 0 while still in it. */
    val departure: Int get() = path.size - path.zip(game).takeWhile { (a, b) -> a == b }.size
    val isInGame: Boolean get() = game.isNotEmpty() && departure == 0

    /** Whether the last move was put there by Stockfish. */
    val isEngineMove: Boolean get() = !isInGame && ENGINE_MARK in branch?.marks.orEmpty()
}

/**
 * A board to try things on. Whatever happens here, no game is changed by it: a game's moves are copied into a tree, and
 * variations grow beside them.
 */
class LabViewModel(
    private val source: LabSource,
    private val games: GameRepository,
    private val notebook: NotebookRepository,
    private val analyst: Analyst,
    private val openings: suspend () -> Pair<Openings, Traps>,
    startPanel: LabPanel = LabPanel.MOVES,
    /** Knows the famous variations. */
    private val variations: () -> Variations? = { null },
) : ViewModel() {

    private val mutableState = MutableStateFlow<LabUi?>(null)

    /** Null until what was asked for has been read. */
    val state: StateFlow<LabUi?> = mutableState.asStateFlow()

    private var known: Triple<Openings, Traps, OpeningTree>? = null
    private var own: OwnOpenings? = null
    private var kept: List<RepertoireLine> = emptyList()
    private var gameId: String? = null
    private var thinking: Job? = null
    private var reading: Job? = null
    private var visible = false

    init {
        viewModelScope.launch {
            mutableState.value = open().copy(panel = startPanel, engine = EngineUi(isOn = startPanel == LabPanel.ENGINE), phrases = Phrasebook(Random.nextInt()))
            moved()
        }
        viewModelScope.launch {
            val (openings, traps) = openings()
            known = withContext(Dispatchers.Default) { Triple(openings, traps, OpeningTree(OpeningNames.instance)) }
            own = withContext(Dispatchers.Default) { OwnOpenings(Side.entries.flatMap { side -> games.beginnings(side, OwnOpenings.PLIES).map { side to it } }) }
            lookUp()
        }
        viewModelScope.launch {
            notebook.repertoire.collect {
                kept = it
                lookUp()
            }
        }
    }

    private suspend fun open(): LabUi = when (source) {
        is LabSource.Setup -> {
            val start = source.fen?.let(Fen::parseOrNull) ?: Position.START
            LabUi(MoveTree.of(start, source.moves), source.moves, orientation = if (source.moves.isEmpty()) start.sideToMove else Side.WHITE)
        }
        is LabSource.Played -> {
            val record = games.load(source.gameId)
            gameId = record?.id
            val moves = record?.game?.moves.orEmpty()
            LabUi(
                MoveTree.of(record?.game?.start ?: Position.START, moves), moves.take(source.ply), moves,
                mode = record?.mode, orientation = record?.mode?.ownSide ?: Side.WHITE,
            )
        }
        is LabSource.Saved -> {
            val note = notebook.find(source.noteId)
            // The game may have been deleted since. Then its moves are moves like any others.
            val record = note?.gameId?.let { games.load(it) }
            gameId = record?.id
            LabUi(note?.tree ?: MoveTree(Position.START), emptyList(), record?.game?.moves.orEmpty(), note?.name, record?.mode, noteId = note?.id, orientation = record?.mode?.ownSide ?: Side.WHITE)
        }
    }

    // --- Moving about ---

    fun play(move: Move) = add(listOf(move), mark = null)

    /** Puts the first [count] moves of one of Stockfish's lines on the board, marked as its idea. */
    fun follow(line: EngineLine, count: Int = 1) = add(line.moves.take(count), ENGINE_MARK)

    /** Puts what Stockfish prefers on the board, in place of the move that was judged. */
    fun showBetter(review: MoveReview) {
        val ui = state.value ?: return
        if (ui.path.size >= review.ply - 1) add(review.better.moves.take(1), ENGINE_MARK, ui.path.take(review.ply - 1))
    }

    private fun add(moves: List<Move>, mark: Int?, after: List<Move>? = null) {
        val ui = state.value ?: return
        var tree = ui.tree
        var path = after ?: ui.path
        try {
            for (move in moves) {
                tree = tree.add(path, move, mark)
                path = path + move
            }
        } catch (_: IllegalMoveException) {
            // The board has moved on since the line was found.
            return
        }
        change(ui.copy(tree = tree, path = path, isSaved = ui.isSaved && tree === ui.tree))
    }

    fun goTo(path: List<Move>) {
        val ui = state.value ?: return
        if (path == ui.path || path.isNotEmpty() && ui.tree.at(path) == null) return
        change(ui.copy(path = path))
    }

    fun back() = state.value?.let { goTo(it.path.dropLast(1)) } ?: Unit

    /** On along the main line from here. */
    fun forward() = state.value?.let { ui -> ui.next.firstOrNull()?.let { goTo(ui.path + it.move) } } ?: Unit

    /** To the place where the real game was left. */
    fun returnToGame() = state.value?.let { goTo(it.path.take(it.path.size - it.departure)) } ?: Unit

    private fun change(ui: LabUi) {
        mutableState.value = ui.copy(opening = null, engine = ui.engine.copy(lines = emptyList(), best = null, ideas = emptyList(), last = null, isWorking = false))
        moved()
    }

    private fun moved() {
        lookUp()
        think()
    }

    fun show(panel: LabPanel) {
        mutableState.update { it?.copy(panel = panel) }
    }

    fun flip() {
        mutableState.update { it?.copy(orientation = it.orientation.opposite) }
    }

    // --- Tending the tree ---

    /** Takes away the last move and everything that follows it. Moves of the real game stay. */
    fun remove() {
        val ui = state.value ?: return
        if (ui.path.isEmpty() || ui.isInGame) return
        change(ui.copy(tree = ui.tree.remove(ui.path), path = ui.path.dropLast(1), isSaved = false))
    }

    fun promote() {
        val ui = state.value ?: return
        mutableState.value = ui.copy(tree = ui.tree.promote(ui.path), isSaved = false)
    }

    fun comment(words: String) {
        val ui = state.value ?: return
        mutableState.value = ui.copy(tree = ui.tree.comment(ui.path, words.trim()), isSaved = false)
    }

    fun save(name: String) {
        val ui = state.value ?: return
        val id = ui.noteId ?: UUID.randomUUID().toString()
        notebook.save(id, name, ui.tree, gameId)
        mutableState.value = ui.copy(noteId = id, name = name, isSaved = true)
    }

    // --- Stockfish ---

    fun ask(isWanted: Boolean) {
        mutableState.update { it?.copy(engine = EngineUi(isOn = isWanted)) }
        think()
    }

    /** Only while it is asked, and only while somebody is watching. */
    private fun think() {
        thinking?.cancel()
        val ui = state.value ?: return
        if (!ui.engine.isOn || !visible) return
        // What is said about one position never changes another.
        fun update(change: (EngineUi) -> EngineUi) = mutableState.update { now -> if (now?.path == ui.path) now.copy(engine = change(now.engine)) else now }
        update { it.copy(isWorking = true, hasFailed = false) }
        thinking = viewModelScope.launch {
            try {
                var isFirst = true
                analyst.ponder(ui.tree.start, ui.path) { lines ->
                    val best = withContext(Dispatchers.Default) { lines.takeIf { it.isNotEmpty() }?.let { adviceOn(ui, it) } }
                    update { it.copy(lines = lines, best = best) }
                    // The player's own ideas come before a deeper look at the engine's.
                    if (isFirst) {
                        judgeLast(ui)?.let { last -> update { it.copy(last = last) } }
                        judge(ui) { ideas -> update { it.copy(ideas = ideas) } }
                    }
                    isFirst = false
                }
            } catch (_: EngineException) {
                update { it.copy(hasFailed = true) }
            }
            update { it.copy(isWorking = false) }
        }
    }

    private fun adviceOn(ui: LabUi, lines: List<EngineLine>) =
        Advice(Evaluated.of(ui.position, lines), gameAt(ui)?.captureBefore(ui.path.size + 1), threat = null).also { it.line.ideas }

    /** The game as far as the board shows it. Null if it is over, or would have ended before by the rules. */
    private fun gameAt(ui: LabUi): Game? = try {
        ui.path.fold(Game.new(ui.tree.start)) { game, move -> game.play(move) }.takeIf { !it.isOver }
    } catch (_: IllegalMoveException) {
        null
    }

    /** The move that led here. What was played in the game, or suggested by Stockfish itself, needs no judge. */
    private suspend fun judgeLast(ui: LabUi): MoveReview? {
        if (ui.path.isEmpty() || ui.isInGame || ui.isEngineMove) return null
        return analyst.review(gameAt(ui) ?: return null, ui.path.size, Effort.LIVE)
    }

    private suspend fun judge(ui: LabUi, onFound: (List<MoveReview>) -> Unit) {
        val ideas = ui.next.filter { ENGINE_MARK !in it.marks }.take(IDEAS)
        val game = gameAt(ui) ?: return
        val judged = mutableListOf<MoveReview>()
        for (idea in ideas) {
            judged += analyst.review(game.play(idea.move), ui.path.size + 1, Effort.LIVE)
            onFound(judged.sortedBy { it.cost })
        }
    }

    // --- Openings ---

    private fun lookUp() {
        reading?.cancel()
        val ui = state.value ?: return
        val (openings, traps, tree) = known ?: return
        if (ui.tree.start != Position.START) return
        reading = viewModelScope.launch {
            val found = withContext(Dispatchers.Default) { describe(ui, openings, traps, tree) }
            mutableState.update { now -> if (now?.path == ui.path) now.copy(opening = found) else now }
        }
    }

    private fun describe(ui: LabUi, openings: Openings, traps: Traps, tree: OpeningTree): OpeningUi {
        val names = ui.path.indices.map { openings.nameOf(ui.tree.position(ui.path.take(it + 1))) }
        val named = names.indices.reversed().firstNotNullOfOrNull { index -> names[index]?.let { it to index + 1 } }
        val name = named?.first
        return OpeningUi(
            name,
            isNamed = named?.second == ui.path.size,
            guide = name?.let(openings::guideFor),
            why = openings.why(ui.path),
            traps = traps.at(ui.position).map { it.trap }.distinct(),
            continuations = tree.next(ui.path),
            own = own?.at(ui.position).orEmpty(),
            kept = kept.filter { it.moves == ui.path },
            entered = variations()?.enteredWith(names),
        )
    }

    /** Keeps the line up to here for [side], or lets go of it. */
    fun keep(side: Side) {
        val ui = state.value ?: return
        val known = ui.opening?.kept?.firstOrNull { it.side == side }
        if (known != null) notebook.drop(known) else notebook.keep(side, ui.path, ui.opening?.name?.name ?: return)
    }

    /** The engine works only while someone is watching. */
    fun setVisible(isVisible: Boolean) {
        visible = isVisible
        if (isVisible) think() else thinking?.cancel()
    }

    private companion object {
        /** More ideas than this about one position are hard to tell apart anyway. */
        const val IDEAS = 5
    }
}
