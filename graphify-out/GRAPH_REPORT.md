# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 374 files · ~333,750 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 107 file(s) not represented in the graph (top: .xml 89, .ttf 5, .tsv 4)

## Summary
- 6127 nodes · 20069 edges · 362 communities (152 shown, 210 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1052 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4bb6d587`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Chessboard.kt
- GamePanels.kt
- MoveReview
- EngineLine
- Position
- StudyViewModelTest.kt
- Lesson
- GameActions
- Side
- .parse
- PracticeViewModelTest
- Game
- RecordViewModel.kt
- assertthat
- AppTest
- Measure
- Cause
- ChessForgeApp.kt
- Art
- ChessboardTest.kt
- LabActions
- Components.kt
- CoachTest
- Coaching
- ProgressActions
- PgnGame
- Move
- ProgressViewModel.kt
- EndgameViewModel
- AppContainer.kt
- Reading.kt
- LabViewModel.kt
- SettingsScreen.kt
- TrainViewModel.kt
- Expressions.kt
- getvalue
- TableArtist.kt
- ReviewRepository
- Cue
- JournalEntry
- Openings
- UciEngine
- Piece
- Square
- Step
- tests
- Look
- RecordActions
- ProgressScreen.kt
- GameRecord
- LibraryScreen.kt
- Outcome
- ScreensTest.kt
- BoardGeometry
- TwinRepository.kt
- .runTest
- GameResult
- Strategy
- Updater
- SectionCard
- GameRepository
- Screens
- NotebookRepository
- Count
- Deed
- Chessboard
- Coach
- PositionTest
- UpdaterTest
- GameViewModel
- PlayWindowsTest.kt
- StudyActions
- Rig
- Quiet
- ChessForgeDatabase
- GameSession
- Trap
- HomeScreen.kt
- GameDrop.kt
- ColorThemesTest
- .parse
- .new
- BoardInput
- JournalRepository
- AppTest.kt
- ReviewDao
- GameUiState
- RetoldTest.kt
- CoachWriterTest
- Mood
- EndgameActions
- ChessForgeApplication.kt
- MainActivity.kt
- PracticeEntities.kt
- .ui
- Judge
- UpdatesTest.kt
- TeachingRepository.kt
- UciEngineTest
- Trait
- GameScreen
- HootArtist
- Version
- MistakesActions
- PlayerModelTest
- Settings.kt
- BuildHostEngine
- README.md
- Company.kt
- LabViewModelTest
- checks.yml
- TeacherTest
- Appearance.kt
- TwinState
- UpdateProblem
- knowledge.yml
- release.yml
- Benchmarks.kt
- HootAliveTest.kt
- UciMessage
- LevelTest.kt
- steps
- WindowsTest
- Journey.kt
- Installer.kt
- sample_people.py
- StyledCharacterTest
- BoardColors
- EndReason
- NewGameScreen.kt
- Updater.kt
- .`a backup brings everything to another device`
- StockfishIntegrationTest
- Challenge
- solve
- Composable
- OwnMarks.kt
- BoardPalette
- Note
- NewGameTest.kt
- .parse
- Style
- GameText.kt
- .leave
- Ground
- Updates.kt
- UpdateJob.kt
- HomeViewModel.kt
- ComputerLevel
- Measuring.kt
- AcademyScreen.kt
- StudyKind
- .of
- TipFinder
- BoardFactsTest
- PersistenceTest.kt
- TwinStorageTest
- TestGames
- ProfileTest
- StudyScreen
- Opponent
- steps
- GameLayout
- PuzzleScore.kt
- combine
- Question
- CoachState
- Haul
- .line
- NewGameViewModel.kt
- ChessForge: assessment and plan
- Stage
- .layout
- .lapse
- OpeningsTest
- reactionTo
- MoveNotation
- StudyWindowsTest.kt
- .game
- EndgameWindowsTest.kt
- StorytellerTest
- OpeningsActions
- .draw
- Storage
- Milestone
- MoveTreeTest
- PerftTest
- .tasks
- .traits
- Roadmap
- ColorTheme
- .of
- WarmUpTest
- AppColors
- VariationsTest
- EndgamesScreen
- Hinges.kt
- Character
- TaskTextTest.kt
- Mood.kt
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- UpdateActions
- PrivacyTest.kt
- PieceStyle
- JournalThemesTest
- Persona
- Arrival
- Temper
- ComputerStatus
- Goal
- Reason
- AmbushStage
- CoachLog
- SideChoice
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 292 edges
2. `Position` - 271 edges
3. `Side` - 254 edges
4. `Square` - 176 edges
5. `Game` - 159 edges
6. `GameMode` - 98 edges
7. `Art` - 90 edges
8. `EngineLine` - 87 edges
9. `ComputerLevel` - 86 edges
10. `Quiet()` - 86 edges

## Surprising Connections (you probably didn't know these)
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt
- `5. Chess engine integration` --references--> `Scene`  [INFERRED]
  docs/ASSESSMENT.md → core/opponent/src/main/kotlin/com/chessforge/opponent/Trait.kt
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt
- `4. Screens and navigation` --references--> `TiltedView`  [INFERRED]
  docs/ASSESSMENT.md → ui/board/src/main/kotlin/com/chessforge/board/BoardView.kt

## Import Cycles
- None detected.

## Communities (362 total, 210 thin omitted)

### Community 0 - "Chessboard.kt"
Cohesion: 0.03
Nodes (22): Reviewing(), KnowledgeCard(), Confetti(), isCalm(), Paper, ProgressLine(), Stars(), Hoot() (+14 more)

### Community 1 - "GamePanels.kt"
Cohesion: 0.07
Nodes (21): EditorScreen(), Palette(), PaletteTile(), gameButtons(), item(), Question, COACHING, DRAW (+13 more)

### Community 2 - "MoveReview"
Cohesion: 0.06
Nodes (20): MoveReview, BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, CoachWriter (+12 more)

### Community 3 - "EngineLine"
Cohesion: 0.05
Nodes (29): BundledEngineTest, WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine (+21 more)

### Community 4 - "Position"
Cohesion: 0.05
Nodes (21): Witness, Exchange, findLapse(), Lapse, LapseFinder, Structure, WarmUp, Position (+13 more)

### Community 5 - "StudyViewModelTest.kt"
Cohesion: 0.05
Nodes (11): BackupException, Problem, NEWER, UNREADABLE, JournalTest, StudyStorageTest, TeachingStorageTest, Topic (+3 more)

### Community 6 - "Lesson"
Cohesion: 0.05
Nodes (52): AcademyActions, Academy, Course, Lesson, Level, ADVANCED, BEGINNER, DEVELOPING (+44 more)

### Community 7 - "GameActions"
Cohesion: 0.04
Nodes (8): GameActions, BrowseControls(), MoveRow(), StepBack(), StepForward(), MovesSheet(), GameActions, NoActions

### Community 8 - "Side"
Cohesion: 0.04
Nodes (47): captureBefore(), Phase, ENDGAME, MIDDLEGAME, OPENING, Quality, BEST, BLUNDER (+39 more)

### Community 9 - ".parse"
Cohesion: 0.06
Nodes (33): main(), Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY (+25 more)

### Community 10 - "PracticeViewModelTest"
Cohesion: 0.06
Nodes (22): buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState (+14 more)

### Community 11 - "Game"
Cohesion: 0.05
Nodes (25): ComputerDecision, ClaimDraw, Play, Resign, ComputerOpponent, StockfishOpponent, Game, GameMode (+17 more)

### Community 12 - "RecordViewModel.kt"
Cohesion: 0.06
Nodes (15): change(), depth(), Diary, LookBack, Span, MONTH, WEEK, Stretch (+7 more)

### Community 13 - "assertthat"
Cohesion: 0.07
Nodes (13): Random, Advice, Alternative, Threat, Evaluated, Fen, San, Score (+5 more)

### Community 15 - "Measure"
Cohesion: 0.05
Nodes (46): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+38 more)

### Community 16 - "Cause"
Cohesion: 0.07
Nodes (27): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+19 more)

### Community 17 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 18 - "Art"
Cohesion: 0.04
Nodes (54): Fallen(), GameOver(), Numbers(), resultArt(), SaidByHoot(), View, FRIENDS, OPPONENTS (+46 more)

### Community 19 - "ChessboardTest.kt"
Cohesion: 0.08
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 20 - "LabActions"
Cohesion: 0.05
Nodes (7): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), LabWindowsTest, NoActions

### Community 21 - "Components.kt"
Cohesion: 0.09
Nodes (22): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), EntryCard(), EntryScreen(), JournalActions (+14 more)

### Community 22 - "CoachTest"
Cohesion: 0.09
Nodes (8): findTips(), CoachTest, FakeEngine, Log, Memory, game(), ReviewTest, StrategyTest

### Community 23 - "Coaching"
Cohesion: 0.08
Nodes (26): Memory, Fresh, Teacher, Thought, BeenHere, LessonMove, LessonOver, Moment (+18 more)

### Community 24 - "ProgressActions"
Cohesion: 0.08
Nodes (29): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+21 more)

### Community 25 - "PgnGame"
Cohesion: 0.08
Nodes (10): Pgn, Branch, PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest (+2 more)

### Community 26 - "Move"
Cohesion: 0.07
Nodes (18): IllegalMoveException, Move, MoveTree, NotebookTest, Ambush, Entry, Answer, Right (+10 more)

### Community 27 - "ProgressViewModel.kt"
Cohesion: 0.08
Nodes (26): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+18 more)

### Community 28 - "EndgameViewModel"
Cohesion: 0.08
Nodes (17): buttons(), cardContent(), EndgameScreen(), goalText(), EndgameStage, Answering, Failed, Reached (+9 more)

### Community 29 - "AppContainer.kt"
Cohesion: 0.07
Nodes (10): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Endgame, begin() (+2 more)

### Community 30 - "Reading.kt"
Cohesion: 0.09
Nodes (27): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+19 more)

### Community 31 - "LabViewModel.kt"
Cohesion: 0.09
Nodes (13): Tally, EngineUi, LabPanel, ENGINE, MOVES, OPENING, LabSource, Played (+5 more)

### Community 32 - "SettingsScreen.kt"
Cohesion: 0.12
Nodes (22): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+14 more)

### Community 33 - "TrainViewModel.kt"
Cohesion: 0.09
Nodes (20): Problems, startOfDay(), Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY (+12 more)

### Community 34 - "Expressions.kt"
Cohesion: 0.09
Nodes (11): hintActs(), opening(), overviewActs(), reviewActs(), toOwnMove(), toTheirMove(), whileWaiting(), react() (+3 more)

### Community 36 - "TableArtist.kt"
Cohesion: 0.08
Nodes (4): arrow(), BoardArtist, rememberBoardArtist(), rememberTableArtist()

### Community 37 - "ReviewRepository"
Cohesion: 0.10
Nodes (12): GameReview, ExampleRow, decodeLines(), Example, movesText(), readable(), ReviewRepository, toEntity() (+4 more)

### Community 38 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 39 - "JournalEntry"
Cohesion: 0.08
Nodes (14): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+6 more)

### Community 40 - "Openings"
Cohesion: 0.11
Nodes (12): NamedOpening, OpeningNames, positionKey(), Openings, Continuation, OpeningTree, Variations, Famous (+4 more)

### Community 41 - "UciEngine"
Cohesion: 0.10
Nodes (12): EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine, main(), main() (+4 more)

### Community 42 - "Piece"
Cohesion: 0.07
Nodes (19): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+11 more)

### Community 43 - "Square"
Cohesion: 0.15
Nodes (32): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+24 more)

### Community 44 - "Step"
Cohesion: 0.10
Nodes (15): Step, Made, Reach, Sight, Blind, Open, Still, Vision (+7 more)

### Community 45 - "tests"
Cohesion: 0.06
Nodes (39): name, runs-on, steps, strategy, timeout-minutes, FOLDERS, TASK, folders (+31 more)

### Community 46 - "Look"
Cohesion: 0.08
Nodes (26): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+18 more)

### Community 47 - "RecordActions"
Cohesion: 0.11
Nodes (17): RecordActions, Rating, Back(), Compared(), Months(), more(), RatingDialog(), Ratings() (+9 more)

### Community 48 - "ProgressScreen.kt"
Cohesion: 0.07
Nodes (9): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+1 more)

### Community 49 - "GameRecord"
Cohesion: 0.15
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 50 - "LibraryScreen.kt"
Cohesion: 0.11
Nodes (11): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), EvidenceScreen(), ExampleCard(), Pattern() (+3 more)

### Community 51 - "Outcome"
Cohesion: 0.13
Nodes (11): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+3 more)

### Community 52 - "ScreensTest.kt"
Cohesion: 0.08
Nodes (5): ScreensTest, ThemeMode, DARK, LIGHT, SYSTEM

### Community 53 - "BoardGeometry"
Cohesion: 0.14
Nodes (4): BoardGeometry, BoardView, FlatView, TiltedView

### Community 54 - "TwinRepository.kt"
Cohesion: 0.12
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 55 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 56 - "GameResult"
Cohesion: 0.15
Nodes (12): beginning(), mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+4 more)

### Community 57 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 58 - "Updater"
Cohesion: 0.15
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 59 - "SectionCard"
Cohesion: 0.15
Nodes (12): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+4 more)

### Community 60 - "GameRepository"
Cohesion: 0.09
Nodes (3): GameDao, GameRepository, played()

### Community 61 - "Screens"
Cohesion: 0.15
Nodes (16): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+8 more)

### Community 62 - "NotebookRepository"
Cohesion: 0.15
Nodes (5): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine

### Community 63 - "Count"
Cohesion: 0.13
Nodes (14): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+6 more)

### Community 64 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 65 - "Chessboard"
Cohesion: 0.13
Nodes (10): BoardDiagram(), boardView(), Chessboard(), pieceName(), PromotionPicker(), rememberMotion(), SquareNode(), SquareNodes() (+2 more)

### Community 66 - "Coach"
Cohesion: 0.12
Nodes (5): Coach, ComputerOpponent, Log, Talk, Warning

### Community 69 - "GameViewModel"
Cohesion: 0.11
Nodes (6): GameScreenState, Loading, Ready, Unavailable, GameViewModel, Viewing

### Community 70 - "PlayWindowsTest.kt"
Cohesion: 0.16
Nodes (6): PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 73 - "Quiet"
Cohesion: 0.18
Nodes (17): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+9 more)

### Community 74 - "ChessForgeDatabase"
Cohesion: 0.16
Nodes (8): ChessForgeDatabase, GameEntity, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity

### Community 75 - "GameSession"
Cohesion: 0.17
Nodes (5): DrawOffer, GameSession, GameStore, SessionState, Turn

### Community 76 - "Trap"
Cohesion: 0.14
Nodes (11): readCourse(), readBlocks(), readFile(), endsInMate(), trapCourse(), trapLesson(), trapSteps(), readTraps() (+3 more)

### Community 77 - "HomeScreen.kt"
Cohesion: 0.21
Nodes (16): ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Strength(), Today(), Twin() (+8 more)

### Community 78 - "GameDrop.kt"
Cohesion: 0.11
Nodes (8): GameDrop(), mayBeGames(), toIntent(), colors(), ColorThemeSample(), forge(), Tint, turned()

### Community 80 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 81 - ".new"
Cohesion: 0.22
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 83 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 86 - "GameUiState"
Cohesion: 0.24
Nodes (19): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+11 more)

### Community 87 - "RetoldTest.kt"
Cohesion: 0.15
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 89 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 90 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 91 - "ChessForgeApplication.kt"
Cohesion: 0.12
Nodes (8): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, UpdaterOwner

### Community 93 - "PracticeEntities.kt"
Cohesion: 0.17
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 95 - "Judge"
Cohesion: 0.15
Nodes (3): EndgamesTest, Judge, TrapsTest

### Community 97 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 98 - "UciEngineTest"
Cohesion: 0.22
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 99 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 100 - "GameScreen"
Cohesion: 0.27
Nodes (7): GameHeader(), GameMenu(), GameParts, GameScreen(), handleShortcut(), rememberResultShown(), settledOrientation()

### Community 101 - "HootArtist"
Cohesion: 0.17
Nodes (3): scale(), HootArtist, Pose

### Community 102 - "Version"
Cohesion: 0.16
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 103 - "MistakesActions"
Cohesion: 0.12
Nodes (4): PracticeRoute, HomeActions, MistakesActions, MistakesActions

### Community 107 - "README.md"
Cohesion: 0.12
Nodes (14): ChessForge, The knowledge base must always fit the code, Working here, On real devices, Things to try, Build, ChessForge, Knowledge base (+6 more)

### Community 108 - "Company.kt"
Cohesion: 0.18
Nodes (5): Company(), Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 110 - "checks.yml"
Cohesion: 0.11
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 112 - "Appearance.kt"
Cohesion: 0.12
Nodes (18): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+10 more)

### Community 114 - "UpdateProblem"
Cohesion: 0.15
Nodes (9): AndroidInstaller, Installer, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED (+1 more)

### Community 115 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 116 - "release.yml"
Cohesion: 0.11
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 119 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 121 - "steps"
Cohesion: 0.11
Nodes (18): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+10 more)

### Community 123 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 124 - "Installer.kt"
Cohesion: 0.15
Nodes (5): InstallAnswer, Confirm, Declined, Failed, InstallReceiver

### Community 125 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 127 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 128 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 129 - "NewGameScreen.kt"
Cohesion: 0.37
Nodes (12): Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice(), OpponentPicker() (+4 more)

### Community 131 - ".`a backup brings everything to another device`"
Cohesion: 0.25
Nodes (3): BackupContents, BackupTest, Device

### Community 133 - "Challenge"
Cohesion: 0.36
Nodes (4): Challenge, nextChallenge(), Played, ChallengeTest

### Community 134 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 135 - "Composable"
Cohesion: 0.26
Nodes (12): Captured(), ClockFace(), clockText(), FriendCard(), MoveCell(), Moves(), PlayerName(), PlayerRow() (+4 more)

### Community 137 - "BoardPalette"
Cohesion: 0.17
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 138 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 141 - "Style"
Cohesion: 0.13
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 142 - "GameText.kt"
Cohesion: 0.27
Nodes (13): resultActs(), drawOffer(), notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText() (+5 more)

### Community 144 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 147 - "HomeViewModel.kt"
Cohesion: 0.25
Nodes (5): GameSummary, startLevel(), Ready, HomeViewModel, Score

### Community 148 - "ComputerLevel"
Cohesion: 0.14
Nodes (13): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+5 more)

### Community 149 - "Measuring.kt"
Cohesion: 0.27
Nodes (11): check(), decisions(), decode(), encode(), lapses(), main(), RatedGame, report() (+3 more)

### Community 150 - "AcademyScreen.kt"
Cohesion: 0.34
Nodes (7): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status()

### Community 151 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 155 - "PersistenceTest.kt"
Cohesion: 0.35
Nodes (9): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`() (+1 more)

### Community 157 - "TestGames"
Cohesion: 0.29
Nodes (4): NamedVariation, Noticed, WindowsCoachTest, TestGames

### Community 159 - "StudyScreen"
Cohesion: 0.26
Nodes (10): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), StudyState, Loading (+2 more)

### Community 160 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 161 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 162 - "GameLayout"
Cohesion: 0.36
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 163 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 164 - "combine"
Cohesion: 0.26
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 165 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 166 - "CoachState"
Cohesion: 0.24
Nodes (5): CoachState, Failed, Hint, Silent, Thinking

### Community 167 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 169 - "NewGameViewModel.kt"
Cohesion: 0.26
Nodes (8): beatenStyles(), Experience, NEW, OFTEN, RULES, SOMETIMES, NewGameState, NewGameViewModel

### Community 170 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 171 - "Stage"
Cohesion: 0.17
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 176 - "MoveNotation"
Cohesion: 0.20
Nodes (11): Origin, ENGINE, GAME, OWN, Passage, passages(), Token, toMoveNotation() (+3 more)

### Community 184 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 189 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 190 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 193 - "AppColors"
Cohesion: 0.25
Nodes (8): AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET, WALNUT

### Community 196 - "EndgamesScreen"
Cohesion: 0.46
Nodes (5): AmbushesScreen(), AmbushUi, EndgamesScreen(), GreatGamesScreen(), ListPage()

### Community 199 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 201 - "Mood.kt"
Cohesion: 0.48
Nodes (4): aim(), fading(), hop(), wave()

### Community 204 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 205 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 210 - "PieceStyle"
Cohesion: 0.40
Nodes (5): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON

### Community 213 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 214 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 216 - "ComputerStatus"
Cohesion: 0.50
Nodes (4): ComputerStatus, FAILED, IDLE, THINKING

### Community 217 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 218 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 219 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 221 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 222 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **592 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+587 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1252 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **210 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `Chessboard.kt`, `GamePanels.kt`, `MoveReview`, `EngineLine`, `Position`, `StudyViewModelTest.kt`, `.parse`, `PracticeViewModelTest`, `Game`, `assertthat`, `ChessForgeApp.kt`, `ChessboardTest.kt`, `LabActions`, `Components.kt`, `CoachTest`, `Coaching`, `PgnGame`, `Move`, `AppContainer.kt`, `Reading.kt`, `LabViewModel.kt`, `SettingsScreen.kt`, `Expressions.kt`, `getvalue`, `TableArtist.kt`, `ReviewRepository`, `Openings`, `UciEngine`, `Piece`, `Square`, `Step`, `Look`, `GameRecord`, `LibraryScreen.kt`, `ScreensTest.kt`, `BoardGeometry`, `.runTest`, `GameResult`, `GameRepository`, `NotebookRepository`, `Chessboard`, `Coach`, `PlayWindowsTest.kt`, `Quiet`, `ChessForgeDatabase`, `GameSession`, `Trap`, `HomeScreen.kt`, `.parse`, `AppTest.kt`, `GameUiState`, `.ui`, `GameScreen`, `LabViewModelTest`, `TeacherTest`, `EndReason`, `NewGameScreen.kt`, `Composable`, `GameText.kt`, `Measuring.kt`, `TipFinder`, `PersistenceTest.kt`, `SideChoice`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _592 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Chessboard.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.029177718832891247 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `Chessboard.kt`, `GamePanels.kt`, `MoveReview`, `EngineLine`, `Position`, `StudyViewModelTest.kt`, `GameActions`, `Side`, `.parse`, `PracticeViewModelTest`, `Game`, `assertthat`, `ChessForgeApp.kt`, `ChessboardTest.kt`, `LabActions`, `Components.kt`, `CoachTest`, `Coaching`, `PgnGame`, `EndgameViewModel`, `AppContainer.kt`, `Reading.kt`, `LabViewModel.kt`, `getvalue`, `ReviewRepository`, `Openings`, `Square`, `Step`, `Look`, `GameRecord`, `TwinRepository.kt`, `GameResult`, `NotebookRepository`, `Chessboard`, `Coach`, `GameViewModel`, `StudyActions`, `Quiet`, `GameSession`, `Trap`, `.new`, `BoardInput`, `AppTest.kt`, `GameUiState`, `EndgameActions`, `Judge`, `NewGameScreen.kt`, `OwnMarks.kt`, `Measuring.kt`, `TipFinder`, `PersistenceTest.kt`, `StudyScreen`, `PuzzleScore.kt`, `Stage`, `.lapse`, `reactionTo`, `MoveNotation`, `StudyWindowsTest.kt`, `EndgameWindowsTest.kt`, `OpeningsActions`, `MoveTreeTest`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06626686656671664 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `Chessboard.kt`, `GamePanels.kt`, `MoveReview`, `EngineLine`, `StudyViewModelTest.kt`, `Side`, `.parse`, `PracticeViewModelTest`, `Game`, `assertthat`, `Cause`, `ChessForgeApp.kt`, `ChessboardTest.kt`, `LabActions`, `Components.kt`, `CoachTest`, `Coaching`, `PgnGame`, `Move`, `AppContainer.kt`, `LabViewModel.kt`, `SettingsScreen.kt`, `getvalue`, `JournalEntry`, `Openings`, `Piece`, `Square`, `Step`, `Look`, `ScreensTest.kt`, `GameResult`, `GameRepository`, `Chessboard`, `Quiet`, `Trap`, `.parse`, `.new`, `BoardInput`, `JournalRepository`, `GameUiState`, `RetoldTest.kt`, `CoachWriterTest`, `Judge`, `StyledCharacterTest`, `StockfishIntegrationTest`, `HomeViewModel.kt`, `TipFinder`, `TestGames`, `StudyScreen`, `.lapse`?**
  _High betweenness centrality (0.107) - this node is a cross-community bridge._
- **Should `MoveReview` be split into smaller, more focused modules?**
  _Cohesion score 0.05822102425876011 - nodes in this community are weakly interconnected._