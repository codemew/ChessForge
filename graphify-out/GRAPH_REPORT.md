# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 356 files · ~320,265 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 106 file(s) not represented in the graph (top: .xml 88, .ttf 5, .tsv 4)

## Summary
- 5815 nodes · 19072 edges · 321 communities (132 shown, 189 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 977 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b2483117`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- Move
- StudyViewModel.kt
- Position
- ComputerLevel
- Square
- NoActions
- RecordViewModel.kt
- PracticeViewModelTest
- EngineLine
- ProgressViewModel.kt
- Measure
- Components.kt
- Step
- GameScreen.kt
- ProgressScreen.kt
- Mood
- Outcome
- assertthat
- Chessboard.kt
- ChessForgeApp.kt
- Count
- Trap
- Twin
- RetoldTest.kt
- Side
- PracticeViewModel.kt
- Line
- StudyViewModelTest.kt
- Lesson
- AppTest
- LabActions
- BoardColors
- Piece
- Game
- Quiet
- GameUiState
- Art
- BoardGalleryTest.kt
- StudyKind
- CoachPanel.kt
- MoveReview
- Cue
- Settings.kt
- .describe
- TimeControl
- Coach
- Benchmarks.kt
- Installer.kt
- TwinRepository.kt
- BoardMarks
- Chessboard
- GameRecord
- StudyScreen.kt
- Updater.kt
- ReviewRepository
- StudyRepository
- ArtImage
- .parseUci
- PositionTest
- EndgameScreen
- Updater
- MainActivity.kt
- TableArtist.kt
- CoachTest
- HootArtist
- Screens
- GameEntity.kt
- Score
- Quality
- UpdaterTest
- ColorThemesTest
- .runTest
- LabViewModel
- WindowsTest
- Cause
- JournalEntry
- viewmodelscope
- GameSession
- HomeScreen
- NotebookRepository
- ReviewDao
- Rig
- GameDrop.kt
- ScreensTest
- Strategy
- JournalRepository
- .new
- BoardArtist
- CoachWriterTest
- Coaching
- PlayerModelTest
- TiltedView
- GameViewModel
- .parse
- Example
- GameFiles.kt
- LibraryScreen.kt
- BuildHostEngine
- Charts.kt
- Reading.kt
- PracticeEntities.kt
- Trait
- Version
- ChessForgeApplication.kt
- UciEngineTest
- JournalTheme
- Ambush
- Settings
- TeachingRepository.kt
- Measuring.kt
- EndgameViewModel.kt
- .read
- UpdateSettings
- HootAliveTest.kt
- README.md
- TeacherTest
- .layout
- .heading
- EndgameViewModelTest
- knowledge.yml
- release.yml
- ProcessLauncher
- PiecePainter.kt
- BoardDrawing.kt
- TwinState
- UciMessage
- Storage
- StyledCharacterTest
- EndReason
- steps
- GameViewModel.kt
- sample_people.py
- .`a backup brings everything to another device`
- StockfishIntegrationTest
- OwnMarks.kt
- TalkWriterTest
- Note
- OpeningsViewModel.kt
- UciEngine
- ImportViewModel.kt
- TwinLab.kt
- UpdateJob.kt
- ReviewTest
- .game
- BoardFactsTest
- .parse
- TwinStorageTest
- ProfileTest
- steps
- .leave
- UpdatesTest
- GameLayout
- Question
- EndgameWindowsTest.kt
- .write
- .read
- Judge
- OpeningsTest
- AmbushCardTest.kt
- OpeningsActions
- .lapse
- StrategyTest
- PerftTest
- `summaries list the latest game first without replaying it`
- .traits
- Roadmap
- EndgameStage
- TiltedBoardTest
- map
- WarmUpTest
- .import
- MadeTest
- TrapsTest
- The player model
- .all
- hooks/knowledge.sh
- Degree
- UpdateActions
- Persona
- Goal
- Question
- SideChoice
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 286 edges
2. `Position` - 260 edges
3. `Side` - 239 edges
4. `Square` - 172 edges
5. `Game` - 141 edges
6. `Art` - 90 edges
7. `Quiet()` - 86 edges
8. `EngineLine` - 85 edges
9. `GameMode` - 85 edges
10. `MoveReview` - 81 edges

## Surprising Connections (you probably didn't know these)
- `5. Chess engine integration` --references--> `Scene`  [INFERRED]
  docs/ASSESSMENT.md → core/opponent/src/main/kotlin/com/chessforge/opponent/Trait.kt
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Repeating the measurement` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `The idea` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt

## Import Cycles
- None detected.

## Communities (321 total, 189 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.10
Nodes (3): forge(), ActionCard(), GameMetrics

### Community 1 - "Move"
Cohesion: 0.04
Nodes (37): IllegalMoveException, Move, MoveTree, Branch, NotebookTest, Ply, readMoves(), NamedOpening (+29 more)

### Community 2 - "StudyViewModel.kt"
Cohesion: 0.05
Nodes (12): BackupException, Problem, NEWER, UNREADABLE, JournalTest, PersistenceTest, StudyStorageTest, TeachingStorageTest (+4 more)

### Community 3 - "Position"
Cohesion: 0.06
Nodes (11): Exchange, findLapse(), Lapse, LapseFinder, beyond(), Structure, WarmUp, Position (+3 more)

### Community 4 - "ComputerLevel"
Cohesion: 0.05
Nodes (54): GameSummary, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5 (+46 more)

### Community 5 - "Square"
Cohesion: 0.06
Nodes (31): isOpenFile(), isPassedPawn(), MoveFact, ActivatesKing, Attacks, Castles, Develops, GivesCheck (+23 more)

### Community 7 - "RecordViewModel.kt"
Cohesion: 0.05
Nodes (16): change(), depth(), Diary, LookBack, Span, MONTH, WEEK, Stretch (+8 more)

### Community 8 - "PracticeViewModelTest"
Cohesion: 0.05
Nodes (10): PonderTest, Counting, Indifferent, Counter, LabViewModelTest, FakeEngine, FakeEngine, PracticeViewModelTest (+2 more)

### Community 9 - "EngineLine"
Cohesion: 0.07
Nodes (25): BundledEngineTest, Analyst, Key, Effort, LIVE, REVIEW, THREAT, captured() (+17 more)

### Community 10 - "ProgressViewModel.kt"
Cohesion: 0.05
Nodes (37): improve(), Academy, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE (+29 more)

### Community 11 - "Measure"
Cohesion: 0.05
Nodes (50): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+42 more)

### Community 12 - "Components.kt"
Cohesion: 0.08
Nodes (32): PgnProblem, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Found(), ImportScreen() (+24 more)

### Community 13 - "Step"
Cohesion: 0.06
Nodes (35): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Step, Ask (+27 more)

### Community 14 - "GameScreen.kt"
Cohesion: 0.06
Nodes (15): Finished(), Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText() (+7 more)

### Community 15 - "ProgressScreen.kt"
Cohesion: 0.08
Nodes (28): EvidenceRoute, ProgressActions, Estimate, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead() (+20 more)

### Community 16 - "Mood"
Cohesion: 0.06
Nodes (31): hintActs(), isCastling(), plain(), Reaction, reactionTo(), resultActs(), reviewActs(), toOwnMove() (+23 more)

### Community 17 - "Outcome"
Cohesion: 0.07
Nodes (26): PracticeRepository, Attempt, Exercise, Mastery, LEARNING, MASTERED, NEW, RELIABLE (+18 more)

### Community 18 - "assertthat"
Cohesion: 0.06
Nodes (10): Phase, ENDGAME, MIDDLEGAME, OPENING, Fen, San, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`() (+2 more)

### Community 19 - "Chessboard.kt"
Cohesion: 0.04
Nodes (6): Motion, rememberMotion(), Hoot(), isTested(), towards(), style()

### Community 20 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 21 - "Count"
Cohesion: 0.07
Nodes (31): Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen (+23 more)

### Community 22 - "Trap"
Cohesion: 0.08
Nodes (25): Memory, Fresh, Teacher, Thought, BeenHere, LessonMove, LessonOver, Moment (+17 more)

### Community 23 - "Twin"
Cohesion: 0.08
Nodes (23): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Evidence (+15 more)

### Community 24 - "RetoldTest.kt"
Cohesion: 0.05
Nodes (28): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 6. AI coaching architecture, 7. Player data model (+20 more)

### Community 25 - "Side"
Cohesion: 0.05
Nodes (23): Standing, material(), CastlingRights, Side, BLACK, WHITE, TerminalState, Checkmate (+15 more)

### Community 26 - "PracticeViewModel.kt"
Cohesion: 0.07
Nodes (20): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+12 more)

### Community 27 - "Line"
Cohesion: 0.08
Nodes (45): between(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate, Discovery (+37 more)

### Community 28 - "StudyViewModelTest.kt"
Cohesion: 0.08
Nodes (23): StudyActions, StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await() (+15 more)

### Community 30 - "Lesson"
Cohesion: 0.09
Nodes (29): AcademyActions, Course, Lesson, dueLessons(), NextLesson, nextLesson(), CatchUp, Continue (+21 more)

### Community 32 - "LabActions"
Cohesion: 0.06
Nodes (10): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), LabPanel, ENGINE, MOVES (+2 more)

### Community 33 - "BoardColors"
Cohesion: 0.05
Nodes (43): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+35 more)

### Community 34 - "Piece"
Cohesion: 0.05
Nodes (36): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+28 more)

### Community 35 - "Game"
Cohesion: 0.08
Nodes (13): ComputerDecision, ClaimDraw, Play, Game, GameMode, Imported, VersusComputer, Character (+5 more)

### Community 36 - "Quiet"
Cohesion: 0.10
Nodes (22): RecordActions, Rating, Strength(), Back(), Compared(), KnowledgeCard(), Months(), more() (+14 more)

### Community 37 - "GameUiState"
Cohesion: 0.14
Nodes (27): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), GameHeader(), MoveCell() (+19 more)

### Community 38 - "Art"
Cohesion: 0.04
Nodes (47): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+39 more)

### Community 39 - "BoardGalleryTest.kt"
Cohesion: 0.07
Nodes (5): BoardGalleryTest, PrivacyTest, ThemeGalleryTest, Bar, ChartsTest

### Community 40 - "StudyKind"
Cohesion: 0.08
Nodes (25): TrainActions, StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON (+17 more)

### Community 41 - "CoachPanel.kt"
Cohesion: 0.10
Nodes (28): CoachState, Failed, Silent, Thinking, GameReview, ambushContent(), aside(), coachContent() (+20 more)

### Community 43 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 44 - "Settings.kt"
Cohesion: 0.06
Nodes (20): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+12 more)

### Community 45 - ".describe"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 46 - "TimeControl"
Cohesion: 0.09
Nodes (12): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS, TimeControl, PlayWindowsTest, WindowsGameTest (+4 more)

### Community 47 - "Coach"
Cohesion: 0.10
Nodes (5): Coach, Log, Hint, Talk, Warning

### Community 48 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 49 - "Installer.kt"
Cohesion: 0.08
Nodes (14): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+6 more)

### Community 50 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 51 - "BoardMarks"
Cohesion: 0.12
Nodes (15): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark, TalkWriter (+7 more)

### Community 52 - "Chessboard"
Cohesion: 0.21
Nodes (4): BoardStyle, Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 54 - "StudyScreen.kt"
Cohesion: 0.13
Nodes (18): EditorScreen(), Palette(), PaletteTile(), buttons(), helpLabel(), marks(), StudyHeader(), studyName() (+10 more)

### Community 55 - "Updater.kt"
Cohesion: 0.09
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 56 - "ReviewRepository"
Cohesion: 0.11
Nodes (8): decodeLines(), encodeLines(), movesText(), readable(), ReviewRepository, toEntity(), GameDecisions, CoachLog

### Community 57 - "StudyRepository"
Cohesion: 0.15
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 58 - "ArtImage"
Cohesion: 0.12
Nodes (19): Fallen(), GameOver(), Numbers(), resultArt(), SaidByHoot(), item(), Choices(), CoachingChoice() (+11 more)

### Community 59 - ".parseUci"
Cohesion: 0.18
Nodes (5): MoveTreeTest, StockfishOpponent, StockfishOpponentTest, Fan, FixedEngine

### Community 61 - "EndgameScreen"
Cohesion: 0.11
Nodes (7): EndgameActions, buttons(), cardContent(), EndgameActions, EndgameScreen(), goalText(), NoActions

### Community 62 - "Updater"
Cohesion: 0.16
Nodes (8): Release, ReleaseFeed, Updater, Available, Downloading, Failed, None, Ready

### Community 63 - "MainActivity.kt"
Cohesion: 0.10
Nodes (3): DragAndDropTarget, MainActivity, Gaze

### Community 64 - "TableArtist.kt"
Cohesion: 0.11
Nodes (4): BoardDiagram(), rememberTableArtist(), TableArtist, Standing

### Community 65 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 66 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 67 - "Screens"
Cohesion: 0.16
Nodes (16): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+8 more)

### Community 68 - "GameEntity.kt"
Cohesion: 0.12
Nodes (8): GameDao, GameEntity, mode(), result(), toEntity(), toRecord(), toSummary(), words()

### Community 69 - "Score"
Cohesion: 0.14
Nodes (10): Advice, Alternative, Threat, captureBefore(), Capture, Evaluated, Score, Centipawns (+2 more)

### Community 70 - "Quality"
Cohesion: 0.13
Nodes (14): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, FindingEntity, HintEntity (+6 more)

### Community 73 - ".runTest"
Cohesion: 0.30
Nodes (3): ComputerOpponent, GameSessionTest, SlowOpponent

### Community 74 - "LabViewModel"
Cohesion: 0.11
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 75 - "WindowsTest"
Cohesion: 0.12
Nodes (3): StudyWindowsTest, Window, WindowsTest

### Community 76 - "Cause"
Cohesion: 0.09
Nodes (21): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+13 more)

### Community 77 - "JournalEntry"
Cohesion: 0.13
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 78 - "viewmodelscope"
Cohesion: 0.11
Nodes (9): LibraryState, Loading, Ready, LibraryViewModel, Claim, Counted, Mistake, EvidenceViewModel (+1 more)

### Community 79 - "GameSession"
Cohesion: 0.15
Nodes (7): ComputerStatus, FAILED, IDLE, THINKING, GameSession, SessionState, Turn

### Community 80 - "HomeScreen"
Cohesion: 0.18
Nodes (13): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+5 more)

### Community 81 - "NotebookRepository"
Cohesion: 0.19
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 84 - "GameDrop.kt"
Cohesion: 0.12
Nodes (7): GameDrop(), mayBeGames(), toIntent(), colors(), ColorThemeSample(), Tint, turned()

### Community 85 - "ScreensTest"
Cohesion: 0.11
Nodes (9): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 87 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 88 - "JournalRepository"
Cohesion: 0.20
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 89 - ".new"
Cohesion: 0.24
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 90 - "BoardArtist"
Cohesion: 0.15
Nodes (3): arrow(), BoardArtist, BoardGeometry

### Community 92 - "Coaching"
Cohesion: 0.15
Nodes (17): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, notice(), coachingText() (+9 more)

### Community 94 - "TiltedView"
Cohesion: 0.18
Nodes (4): BoardView, FlatView, TiltedView, boardView()

### Community 95 - "GameViewModel"
Cohesion: 0.13
Nodes (6): GameScreenState, Loading, Ready, Unavailable, GameViewModel, Viewing

### Community 96 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 97 - "Example"
Cohesion: 0.16
Nodes (8): MistakesActions, Example, EvidenceScreen(), ExampleCard(), Pattern(), EntryCard(), MistakesActions, MistakesScreen()

### Community 99 - "LibraryScreen.kt"
Cohesion: 0.13
Nodes (6): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished()

### Community 101 - "Charts.kt"
Cohesion: 0.12
Nodes (8): column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart(), slotAt()

### Community 102 - "Reading.kt"
Cohesion: 0.20
Nodes (18): WinChance, isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing() (+10 more)

### Community 103 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 104 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 105 - "Version"
Cohesion: 0.16
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 106 - "ChessForgeApplication.kt"
Cohesion: 0.13
Nodes (8): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, UpdaterOwner

### Community 107 - "UciEngineTest"
Cohesion: 0.24
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 108 - "JournalTheme"
Cohesion: 0.11
Nodes (3): JournalActions, JournalTheme, JournalThemesTest

### Community 109 - "Ambush"
Cohesion: 0.15
Nodes (4): Ambush, Ambushes, Entry, AmbushTest

### Community 110 - "Settings"
Cohesion: 0.23
Nodes (15): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+7 more)

### Community 111 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 112 - "Measuring.kt"
Cohesion: 0.18
Nodes (12): Norm, check(), decisions(), decode(), fit(), lapses(), main(), RatedGame (+4 more)

### Community 113 - "EndgameViewModel.kt"
Cohesion: 0.22
Nodes (4): Endgame, Thinking, EndgameUi, EndgameViewModel

### Community 115 - "UpdateSettings"
Cohesion: 0.17
Nodes (13): UpdateState, Checking, Installing, Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED, permissionScreen() (+5 more)

### Community 117 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Working here, Build, ChessForge, Knowledge base, Layout, Licences (+4 more)

### Community 119 - ".layout"
Cohesion: 0.22
Nodes (5): pieceName(), PromotionPicker(), SquareNode(), SquareNodes(), GameLayoutTest

### Community 120 - ".heading"
Cohesion: 0.19
Nodes (15): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin (+7 more)

### Community 122 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 123 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 124 - "ProcessLauncher"
Cohesion: 0.18
Nodes (6): TestApplication, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, main()

### Community 125 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 128 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 131 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 132 - "steps"
Cohesion: 0.12
Nodes (17): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+9 more)

### Community 133 - "GameViewModel.kt"
Cohesion: 0.18
Nodes (3): GameRepository, played(), GameStore

### Community 134 - "sample_people.py"
Cohesion: 0.24
Nodes (5): games(), main(), main(), row(), seconds()

### Community 135 - ".`a backup brings everything to another device`"
Cohesion: 0.25
Nodes (3): BackupContents, BackupTest, Device

### Community 139 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 140 - "OpeningsViewModel.kt"
Cohesion: 0.24
Nodes (4): RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 141 - "UciEngine"
Cohesion: 0.23
Nodes (3): EngineSettings, UciEngine, BundledStockfish

### Community 142 - "ImportViewModel.kt"
Cohesion: 0.28
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 143 - "TwinLab.kt"
Cohesion: 0.32
Nodes (10): check(), look(), main(), readSamples(), Sample, Score, score(), strength() (+2 more)

### Community 146 - ".game"
Cohesion: 0.26
Nodes (3): PgnReader, Node, Reader

### Community 151 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 154 - "GameLayout"
Cohesion: 0.36
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 155 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 166 - "`summaries list the latest game first without replaying it`"
Cohesion: 0.39
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 168 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 169 - "EndgameStage"
Cohesion: 0.25
Nodes (9): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+1 more)

### Community 176 - "The player model"
Cohesion: 0.25
Nodes (8): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, What is counted, What is usual, What to keep in mind

### Community 179 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 180 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 184 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 185 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 186 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 187 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **542 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+537 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1159 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **189 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `GamePanels.kt`, `Move`, `StudyViewModel.kt`, `Position`, `Square`, `PracticeViewModelTest`, `EngineLine`, `Step`, `GameScreen.kt`, `Mood`, `assertthat`, `Chessboard.kt`, `ChessForgeApp.kt`, `Trap`, `PracticeViewModel.kt`, `Line`, `AppTest.kt`, `LabActions`, `Piece`, `Game`, `GameUiState`, `BoardGalleryTest.kt`, `CoachPanel.kt`, `MoveReview`, `Coach`, `BoardMarks`, `Chessboard`, `StudyScreen.kt`, `TableArtist.kt`, `CoachTest`, `GameEntity.kt`, `Score`, `Quality`, `.runTest`, `GameSession`, `NotebookRepository`, `ChessboardTest.kt`, `.new`, `BoardArtist`, `Coaching`, `TiltedView`, `LibraryScreen.kt`, `BuildHostEngine`, `Reading.kt`, `Ambush`, `Measuring.kt`, `EndgameViewModel.kt`, `.read`, `TeacherTest`, `.layout`, `BoardDrawing.kt`, `EndReason`, `OpeningsViewModel.kt`, `ImportViewModel.kt`, `TwinLab.kt`, `.write`, `StrategyTest`, `.import`, `SideChoice`?**
  _High betweenness centrality (0.132) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _542 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09972816853550799 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `StudyViewModel.kt`, `Position`, `Square`, `PracticeViewModelTest`, `EngineLine`, `ProgressViewModel.kt`, `Step`, `assertthat`, `Chessboard.kt`, `ChessForgeApp.kt`, `Trap`, `Twin`, `Side`, `PracticeViewModel.kt`, `Line`, `StudyViewModelTest.kt`, `AppTest.kt`, `LabActions`, `Piece`, `Game`, `GameUiState`, `BoardGalleryTest.kt`, `CoachPanel.kt`, `MoveReview`, `Coach`, `TwinRepository.kt`, `BoardMarks`, `Chessboard`, `StudyScreen.kt`, `ReviewRepository`, `.parseUci`, `EndgameScreen`, `GameEntity.kt`, `Score`, `LabViewModel`, `WindowsTest`, `GameSession`, `NotebookRepository`, `ChessboardTest.kt`, `.new`, `GameViewModel`, `Reading.kt`, `Ambush`, `Measuring.kt`, `EndgameViewModel.kt`, `.heading`, `GameViewModel.kt`, `OwnMarks.kt`, `OpeningsViewModel.kt`, `ImportViewModel.kt`, `TwinLab.kt`, `.game`, `EndgameWindowsTest.kt`, `.write`, `Judge`, `OpeningsActions`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.04170993423329872 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `GamePanels.kt`, `Move`, `StudyViewModel.kt`, `ComputerLevel`, `Square`, `EngineLine`, `ProgressViewModel.kt`, `Step`, `Outcome`, `assertthat`, `Chessboard.kt`, `ChessForgeApp.kt`, `Trap`, `RetoldTest.kt`, `Side`, `PracticeViewModel.kt`, `Line`, `StudyViewModelTest.kt`, `AppTest.kt`, `Piece`, `Game`, `GameUiState`, `CoachPanel.kt`, `MoveReview`, `Chessboard`, `GameRecord`, `StudyScreen.kt`, `TableArtist.kt`, `CoachTest`, `Screens`, `Score`, `JournalEntry`, `ChessboardTest.kt`, `JournalRepository`, `.new`, `CoachWriterTest`, `.parse`, `Ambush`, `EndgameViewModel.kt`, `StyledCharacterTest`, `GameViewModel.kt`, `StockfishIntegrationTest`, `ImportViewModel.kt`, `TwinLab.kt`, `ReviewTest`, `.game`, `.write`, `Judge`, `TrapsTest`?**
  _High betweenness centrality (0.093) - this node is a cross-community bridge._
- **Should `StudyViewModel.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.046900022878059944 - nodes in this community are weakly interconnected._