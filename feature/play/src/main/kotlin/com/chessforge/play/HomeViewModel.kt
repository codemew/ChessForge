package com.chessforge.play

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.data.GameRepository
import com.chessforge.data.GameSummary
import com.chessforge.data.PracticeRepository
import com.chessforge.data.ReviewRepository
import com.chessforge.data.StudyRepository
import com.chessforge.data.TwinState
import com.chessforge.data.played
import com.chessforge.game.ComputerLevel
import com.chessforge.game.GameMode
import com.chessforge.game.Style
import com.chessforge.knowledge.Academy
import com.chessforge.player.Attempt
import com.chessforge.player.Challenge
import com.chessforge.player.Curriculum
import com.chessforge.player.Exercise
import com.chessforge.player.Experience
import com.chessforge.player.Mastery
import com.chessforge.player.NextLesson
import com.chessforge.player.Outcome
import com.chessforge.player.PlayerModel
import com.chessforge.player.beatenStyles
import com.chessforge.player.nextChallenge
import com.chessforge.player.nextLesson
import com.chessforge.player.profile
import com.chessforge.player.queue
import com.chessforge.player.startLevel
import com.chessforge.player.startOfDay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

sealed interface HomeState {
    data object Loading : HomeState

    @Immutable
    data class Ready(
        /** The game to continue, if there is one. */
        val unfinished: GameSummary?,
        /** Positions waiting to be practised. */
        val exercises: Int,
        val player: PlayerModel,
        /** Finished games, with or without the computer. */
        val games: Int,
        /** Exercises solved without help, and those that stayed solved for a month. */
        val solved: Int,
        val mastered: Int,
        val next: Challenge,
        /** Styles beaten at that level or above. */
        val beaten: Int,
        val scores: Map<ComputerLevel, Score>,
        /** Against the player's Twin; null before the first game. */
        val twinScore: Score?,
        /** Finished games nobody has gone over yet. */
        val unreviewed: Int,
        /** Null while the academy is being read, and once there is nothing left to learn. */
        val lesson: NextLesson? = null,
        /** What the player's Twin has learned so far. */
        val twin: TwinState = TwinState.NONE,
    ) : HomeState
}

/** Results against one opponent, from the player's side. */
data class Score(val won: Int, val drawn: Int, val lost: Int) {
    operator fun plus(other: Score) = Score(won + other.won, drawn + other.drawn, lost + other.lost)
}

private val GameSummary.isAgainstTwin: Boolean get() = (mode as? GameMode.VersusComputer)?.style == Style.TWIN

class HomeViewModel(
    games: GameRepository,
    practice: PracticeRepository,
    reviews: ReviewRepository,
    study: StudyRepository,
    /** Goes on learning for as long as somebody watches. */
    twin: Flow<TwinState>,
    load: suspend () -> Academy,
    /** How well the player says they play. */
    experience: Flow<Experience?>,
    private val clock: () -> Long,
) : ViewModel() {

    val state: StateFlow<HomeState> =
        combine(combine(games.summaries, experience, ::Pair), practice.exercises, practice.attempts, reviews.player, reviews.unreviewed) { (summaries, said), exercises, attempts, player, unreviewed ->
            describe(summaries, exercises, attempts, player, unreviewed.size, startLevel(said, player.strength))
        }.combine(
            // Nobody has to wait for the academy to start a game.
            combine(flow { emit(null); emit(load().let { it to Curriculum(it) }) }, study.lessons, study.tries, ::Triple),
        ) { state, (known, studied, tries) ->
            val (academy, curriculum) = known ?: return@combine state
            state.copy(lesson = nextLesson(academy, studied, state.player.focus, state.player.strength, clock(), profile(state.player, tries, studied, curriculum)))
        }.combine(twin.onStart { emit(TwinState.NONE) }) { state, twin -> state.copy(twin = twin) }
            .flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState.Loading)

    private fun describe(summaries: List<GameSummary>, exercises: List<Exercise>, attempts: List<Attempt>, player: PlayerModel, unreviewed: Int, start: ComputerLevel): HomeState.Ready {
        val now = clock()
        val played = summaries.played()
        val next = nextChallenge(played, player.focus, start)
        return HomeState.Ready(
            unfinished = summaries.firstOrNull { it.result == null && it.plyCount > 0 },
            exercises = queue(exercises, attempts, player.focus, now, startOfDay(now)).size,
            player = player,
            games = summaries.count { it.result != null },
            solved = attempts.filter { it.outcome == Outcome.ALONE }.distinctBy { it.gameId to it.ply }.size,
            mastered = exercises.count { it.mastery == Mastery.MASTERED },
            next = next,
            beaten = beatenStyles(played, next.level).size,
            scores = scores(summaries.filter { !it.isAgainstTwin }),
            twinScore = scores(summaries.filter { it.isAgainstTwin }).values.reduceOrNull(Score::plus),
            unreviewed = unreviewed,
        )
    }

    private fun scores(summaries: List<GameSummary>): Map<ComputerLevel, Score> {
        val finished = summaries.filter { it.result != null && it.mode is GameMode.VersusComputer }
        return finished.groupBy({ (it.mode as GameMode.VersusComputer).level }) { it.result?.winner to (it.mode as GameMode.VersusComputer).humanSide }
            .mapValues { (_, results) ->
                Score(
                    won = results.count { (winner, own) -> winner == own },
                    drawn = results.count { (winner, _) -> winner == null },
                    lost = results.count { (winner, own) -> winner == own.opposite },
                )
            }
    }
}
