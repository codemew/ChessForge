package com.chessforge.play

import com.chessforge.analysis.Advice
import com.chessforge.analysis.Cause
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.Ground
import com.chessforge.analysis.Line
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Strategy
import com.chessforge.analysis.Thought
import com.chessforge.analysis.Threat
import com.chessforge.analysis.Tip
import com.chessforge.analysis.captureBefore
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.data.Example
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.ComputerStatus
import com.chessforge.game.Game
import com.chessforge.game.GameDetails
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.Seating
import com.chessforge.game.SessionState
import com.chessforge.game.TimeControl
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Trap
import com.chessforge.knowledge.Traps
import com.chessforge.player.Exercise

/** Builds real games from move text, so that tests can only show legal positions. */
internal object TestGames {
    fun game(san: String): Game = san.split(' ').filter { it.isNotEmpty() && !it.endsWith('.') }
        .fold(Game.new()) { game, text -> game.play(checkNotNull(San.parse(game.position, text)) { "$text in ${game.position}" }) }

    /** Morphy against the Duke of Brunswick and Count Isouard, Paris 1858. */
    val opera = game(
        "1. e4 e5 2. Nf3 d6 3. d4 Bg4 4. dxe5 Bxf3 5. Qxf3 dxe5 6. Bc4 Nf6 7. Qb3 Qe7 8. Nc3 c6 9. Bg5 b5 " +
            "10. Nxb5 cxb5 11. Bxb5+ Nbd7 12. O-O-O Rd8 13. Rxd7 Rxd7 14. Rd1 Qe6 15. Bxd7+ Nxd7 16. Qb8+ Nxb8 17. Rd8#",
    )

    val computer = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true)
    val timed = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_5, takebacksAllowed = false, timeControl = TimeControl(15, 10))
    fun local(seating: Seating = Seating.FIXED, time: TimeControl? = null) = GameMode.TwoPlayers("Ann", "Ben", seating, time)

    fun ui(
        game: Game = Game.new(),
        mode: GameMode = computer,
        status: ComputerStatus = ComputerStatus.IDLE,
        viewedPly: Int? = null,
    ) = GameUiState(SessionState(GameRecord("test", mode, game, 0, 0), status), viewedPly)

    // --- With the coach. The lines are written by hand, so that no engine is needed to draw a screen. ---

    private val coached = computer.copy(coaching = Coaching.MISTAKES)

    private fun line(position: Position, centipawns: Int, san: String): EngineLine {
        var current = position
        val moves = san.split(' ').map { text ->
            checkNotNull(San.parse(current, text)) { "$text in $current" }.also { current = current.play(it) }
        }
        return EngineLine(Score.Centipawns(centipawns), 20, moves)
    }

    private fun evaluated(position: Position, vararg lines: EngineLine) = Evaluated.of(position, lines.toList())

    /** Move 9 of the opera game, with Black's knight on f6 and White about to develop the last piece. */
    fun hint(step: Int): GameUiState {
        val game = opera.back(opera.plies.size - 16)
        val position = game.position
        val advice = Advice(
            evaluated(
                position,
                line(position, 190, "Bg5 b5 Nxb5 cxb5 Bxb5+ Nbd7 O-O-O Rd8 Rxd7 Rxd7 Rd1 Qe6 Bxd7+ Nxd7"),
                line(position, 170, "O-O Nbd7 a4 Qc5 Be3 Qb4"),
                line(position, 60, "Qxb7 Qxb7 Ba6 Qc7 Be3 Bb4"),
            ),
            game.captureBefore(17),
            position.passed()!!.let { Threat(Line(it, line(it, 100, "Nxe4 Nxe4 Qb4+ Nc3 Qxc4 Qxc4").moves), null) },
        )
        return ui(game, coached).copy(coach = CoachState.Hint(advice, step))
    }

    private val talks = mutableMapOf<String, Map<String, GameUiState>>()

    /** Everything the teacher may say in [language] without being asked, in the longest and the shortest words there are. */
    fun talk(language: String): Map<String, GameUiState> = talks.getOrPut(language) {
        val openings = Openings.load(language)
        val traps = Traps.load(language)
        val lively = computer.copy(coaching = Coaching.LIVELY)
        fun saying(game: Game, back: Thought? = null, ahead: Thought? = null, status: ComputerStatus = ComputerStatus.IDLE) =
            ui(game, lively, status).copy(coach = CoachState.Talk(back, ahead))
        val italian = openings.find("italian")!!
        val nudge = Thought.Nudge((hint(1).coach as CoachState.Hint).advice)
        val middle = opera.back(opera.plies.size - 16)
        val shilling = traps.find("shilling")!!
        val slip = (warning(1).coach as CoachState.Warning).review
        mapOf(
            "greeting" to ui(Game.new(), lively),
            "talk, offer" to saying(Game.new(), ahead = Thought.Offer(italian)),
            "talk, lesson" to saying(
                game("e4 e5 Nf3 Nc6"),
                ahead = Thought.LessonMove(italian, 4, openings.why(italian.moves.take(4)), openings.why(italian.moves.take(5)), isRecall = false, isOpen = false),
            ),
            "talk, lesson recalled" to saying(game("e4 e5 Nf3 Nc6"), ahead = Thought.LessonMove(italian, 4, null, null, isRecall = true, isOpen = false)),
            "talk, lesson over" to saying(game("e4 e5"), back = Thought.LessonOver(italian, isComplete = true)),
            "talk, opening" to saying(game("e4 e5 Nf3 Nc6 Bc4"), back = Thought.Opening(openings.nameOf(italian.positionAt(5))!!, italian), status = ComputerStatus.THINKING),
            "talk, both" to saying(middle, back = Thought.Opening(openings.nameOf(italian.positionAt(5))!!, italian), ahead = nudge),
            "talk, moment" to saying(middle, ahead = Thought.Moment(nudge.advice)),
            "talk, slip" to saying(game("1. e4 e5 2. Qh5 Nc6 3. Bc4 g6 4. Qxe5+"), back = Thought.Slip(slip), status = ComputerStatus.THINKING),
            "talk, trap" to saying(game("e4 e5 Nf3 Nc6 Bc4"), ahead = Thought.TrapIdea(shilling, isOpen = true)),
            "talk, tip" to saying(middle, ahead = Thought.Advise(Tip(Strategy.CASTLE, listOf(Square.parse("e1"))))),
        )
    }

    val coachThinking get() = hint(1).copy(coach = CoachState.Thinking)

    /** White has just put the queen where a knight takes her. */
    fun warning(step: Int): GameUiState {
        val game = game("1. e4 e5 2. Qh5 Nc6 3. Bc4 g6 4. Qxe5+")
        val before = game.plies.last().before
        val review = MoveReview.of(
            7,
            game.moves.last(),
            evaluated(before, line(before, 20, "Qf3 Nf6 Ne2 Bg7 Nbc3 d6 h3 Na5")),
            evaluated(game.position, line(game.position, 950, "Nxe5 Bb3 Bg7 Nf3 Nxf3+ gxf3 d6")),
            game.captureBefore(7),
        )
        return ui(game, coached, ComputerStatus.THINKING).copy(coach = CoachState.Warning(review, step))
    }

    /** The opera game as Black saw it, judged up to [plies] moves. */
    fun review(plies: Int = opera.plies.size, at: Int? = null, through: Boolean = false): GameUiState {
        val better = mapOf(5 to (-40 to "exd4 Qxd4 Nc6 Qd3 Nf6 Nc3"), 17 to (-190 to "Na6 Bxf6 gxf6 Bxa6 bxa6 Qa4"), 25 to (-600 to "Qb4 Bxf6 Qxb3 axb3 gxf6"))
        val scores = listOf(20, 20, 30, 40, 40, 40, 120, 120, 130, 130, 160, 160, 170, 170, 180, 180, 190, 190, 450, 450, 480, 480, 500, 520, 600, 600)
        val evaluations = (0..plies).map { ply ->
            val position = opera.positionAt(ply)
            val white = scores.getOrElse(ply) { 900 }
            val actual = opera.plies.drop(ply).take(8).joinToString(" ") { it.san }
            when (val choice = better[ply]) {
                null -> evaluated(position, *listOfNotNull(actual.ifEmpty { null }?.let { line(position, if (ply % 2 == 0) white else -white, it) }).toTypedArray())
                else -> evaluated(position, line(position, choice.first, choice.second))
            }
        }
        val found = GameReview(opera, evaluations)
        val variation = if (through && at != null) Variation(found.of(at)!!.better, at - 1, 3) else null
        return ui(opera, coached.copy(humanSide = Side.BLACK), viewedPly = at).copy(review = ReviewUi(found, overview = at == null, variation = variation))
    }

    // --- Practice: Black's ninth move in the opera game, 9…b5, and White's just before it. ---

    private fun practise(ply: Int, step: PracticeStep, times: Int = 1): PracticeUi {
        val shown = review()
        val example = Example(shown.session.record, shown.review!!.found.of(ply)!!)
        val exercise = Exercise("test", ply, Cause.OPENING_CHOICE, 0.2, example.review.position.repetitionKey, 0, null, times)
        return PracticeUi(2, 5, exercise, example, step = step)
    }

    private fun shownHint(step: Int) = practise(17, PracticeStep.Hint((hint(1).coach as CoachState.Hint).advice, step))

    /** Black finds 9…Na6 instead. */
    private fun solution(mistake: MoveReview): MoveReview {
        val best = mistake.better.moves.first()
        val after = mistake.position.play(best)
        return MoveReview.of(18, best, mistake.before, evaluated(after, line(after, 190, "Bxf6 gxf6 Bxa6 bxa6 Qa4")), mistake.previous)
    }

    val practice: Map<String, PracticeUi> by lazy {
        val mistake = practise(18, PracticeStep.Finding).example.review
        mapOf(
            "practice" to practise(18, PracticeStep.Finding, times = 3),
            "practice, checking" to practise(18, PracticeStep.Working(mistake.move)),
            "practice, hint 1" to shownHint(1),
            "practice, hint 2" to shownHint(2),
            "practice, hint 3" to shownHint(3),
            "practice, not yet" to practise(18, PracticeStep.NotYet(mistake)),
            "practice, solved" to practise(18, PracticeStep.Solved(solution(mistake))),
            "practice, engine failed" to practise(18, PracticeStep.Failed(mistake.move)),
        )
    }

    fun Game.back(plies: Int): Game = (1..plies).fold(this) { game, _ -> game.undo() }
}

internal object NoPracticeActions : PracticeActions {
    override fun play(move: Move) = Unit
    override fun hint() = Unit
    override fun tryAgain() = Unit
    override fun next() = Unit
    override fun openGame(gameId: String, ply: Int) = Unit
    override fun similar(theme: String) = Unit
    override fun changeView() = Unit
    override fun leave() = Unit
}

internal open class NoActions : GameActions {
    override fun write() = Unit
    override fun practise(theme: String) = Unit
    override fun learn(trap: Trap) = Unit
    override fun changeBlindfold() = Unit
    override fun decideAgain() = Unit
    override fun explore() = Unit
    override fun setUp() = Unit
    override fun learnAbout(cause: Cause, ground: Ground?) = Unit
    override fun revealTalk() = Unit
    override fun acceptLesson() = Unit
    override fun setCoaching(coaching: Coaching) = Unit
    override fun play(move: Move) = Unit
    override fun undo() = Unit
    override fun redo() = Unit
    override fun flipBoard() = Unit
    override fun changeView() = Unit
    override fun view(ply: Int) = Unit
    override fun browse(index: Int) = Unit
    override fun askCoach() = Unit
    override fun dismissCoach() = Unit
    override fun review() = Unit
    override fun showOverview() = Unit
    override fun showVariation(show: Boolean) = Unit
    override fun resign() = Unit
    override fun agreeDraw() = Unit
    override fun describe(details: GameDetails) = Unit
    override fun offerDraw() = Unit
    override fun claimDraw() = Unit
    override fun retryComputer() = Unit
    override fun playAgain() = Unit
    override fun share() = Unit
    override fun leave() = Unit
}
