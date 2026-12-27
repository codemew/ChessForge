# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 396 files · ~346,005 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6554 nodes · 21354 edges · 389 communities (153 shown, 236 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1122 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f212c258`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- EngineLine
- Move
- CoachWriter
- GamePanels.kt
- Count
- ComputerLevel
- Square
- ProgressViewModel.kt
- Components.kt
- NoActions
- Lesson
- UciEngine
- Side
- LabViewModel.kt
- CoachCard.kt
- getvalue
- Chessboard.kt
- Step
- assertthat
- Art
- ChessForgeApp.kt
- Cause
- PracticeViewModelTest
- Sound
- Game
- ProgressActions
- AppTest
- sounds.py
- Academy.kt
- RetoldTest.kt
- OpeningGuide
- Reminders.kt
- planToday
- ScreensTest.kt
- PlayWindowsTest.kt
- TrainViewModel.kt
- Cue
- Expressions.kt
- HomeScreen.kt
- Screens
- Outcome
- Updater.kt
- GameRecord
- Trait
- .describe
- NewGameScreen.kt
- Coach
- Updater
- ProgressScreen.kt
- GameViewModel
- TrainScreen.kt
- TwinState
- .runTest
- ReviewRepository
- JournalEntry
- GameUiState
- RemindersTest.kt
- LibraryScreen.kt
- TwinRepository.kt
- NotebookRepository
- GameScreen
- GameSession
- Deed
- PositionTest
- UpdaterTest
- ChessForgeTheme
- EndgameViewModel
- Settings.kt
- SettingsScreen.kt
- GameEntity.kt
- LabViewModel
- BoardGeometry
- AppTest.kt
- JournalRepository
- CoachTest
- LabViewModelTest
- .ui
- Take
- Coaching
- StudyActions
- PracticeScreen
- Rig
- CoachPanel.kt
- Reading.kt
- .parse
- BoardInput
- Installer.kt
- GameFiles.kt
- TableArtist.kt
- Panels.kt
- StyledCharacterTest
- Strategy
- ReviewDao
- LabActions
- CoachWriterTest
- Mood
- EndgameActions
- BuildHostEngine
- Piece
- PracticeEntities.kt
- TeachingRepository.kt
- UciEngineTest
- .new
- HootArtist
- RemindersInAppTest.kt
- SoundsInAppTest.kt
- ChessForgeDatabase.kt
- Chessboard
- .name
- ReviewEntities.kt
- PlayerModelTest
- UpdatesTest.kt
- MistakesScreen
- MainActivity.kt
- Storage
- Version
- checks.yml
- steps
- ChessForgeApplication.kt
- Benchmarks.kt
- UpdateJob.kt
- .parseUci
- PgnGame
- .parse
- .read
- UpdateSettings
- SoundPlayer.kt
- SoundPlayerTest.kt
- README.md
- GameSoundsTest.kt
- EndgameViewModelTest
- PiecePainter.kt
- UciEngine.kt
- MoveTree
- UciMessage
- .play
- RecordTest
- WindowsTest
- Journey.kt
- sample_people.py
- HootAliveTest.kt
- ReviewTest
- BoardColors
- Habits
- StudySoundsTest.kt
- tests
- BoardDrawing.kt
- solve
- release.yml
- BoardArtist
- Phrasebook
- Note
- .`a backup brings everything to another device`
- BoardPalette
- .leave
- RecordActions
- ColorTheme
- BoardFactsTest
- StockfishIntegrationTest
- Leanings.kt
- StudyKind
- Appearance.kt
- steps
- knowledge.yml
- JournalTheme
- BoardPaletteTest
- .parse
- TwinStorageTest
- ProfileTest
- LabWindowsTest
- StudyScreen
- GameText.kt
- steps
- ColorThemesTest
- Question
- Haul
- PersistenceTest.kt
- .load
- ChessForge: assessment and plan
- StudyWindowsTest.kt
- EndgameWindowsTest.kt
- .`pictures of the boards`
- .layout
- Portrait.kt
- .lapse
- .read
- Twin
- OpeningsActions
- .draw
- StrategyTest
- PerftTest
- Milestone
- reactionTo
- .reached
- HomeActions
- Tab
- CastlingRights
- .write
- MoveTreeTest
- Look
- The player model
- Roadmap
- Stage
- .of
- WarmUpTest
- .import
- .tasks
- Studied
- CoachLog
- LabPanel
- version
- Mood.kt
- DragAndDropTarget
- hooks/knowledge.sh
- CoachDetail
- .weights
- .game
- LabHeader
- UpdateActions
- PrivacyTest.kt
- PieceStyle
- Temper
- Goal
- Question
- SideChoice
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 295 edges
2. `Position` - 276 edges
3. `Side` - 259 edges
4. `Square` - 179 edges
5. `Game` - 160 edges
6. `GameMode` - 99 edges
7. `Art` - 91 edges
8. `Quiet()` - 90 edges
9. `EngineLine` - 87 edges
10. `ComputerLevel` - 87 edges

## Surprising Connections (you probably didn't know these)
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt
- `5. Chess engine integration` --references--> `Scene`  [INFERRED]
  docs/ASSESSMENT.md → core/opponent/src/main/kotlin/com/chessforge/opponent/Trait.kt
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Repeating the measurement` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `The idea` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt

## Import Cycles
- None detected.

## Communities (389 total, 236 thin omitted)

### Community 0 - "EngineLine"
Cohesion: 0.04
Nodes (34): Analyst, Key, Effort, LIVE, REVIEW, THREAT, PonderTest, Counting (+26 more)

### Community 1 - "Move"
Cohesion: 0.04
Nodes (31): Advice, Alternative, Threat, Witness, captured(), Exchange, Structure, BeenHere (+23 more)

### Community 2 - "CoachWriter"
Cohesion: 0.05
Nodes (19): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING, BoardMarks (+11 more)

### Community 3 - "GamePanels.kt"
Cohesion: 0.09
Nodes (15): EditorScreen(), LabScreen(), item(), LicencesScreen(), BoardTouch, Puns, ForgeBackground(), ScreenHeader() (+7 more)

### Community 4 - "Count"
Cohesion: 0.04
Nodes (68): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+60 more)

### Community 5 - "ComputerLevel"
Cohesion: 0.04
Nodes (60): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+52 more)

### Community 6 - "Square"
Cohesion: 0.05
Nodes (63): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+55 more)

### Community 7 - "ProgressViewModel.kt"
Cohesion: 0.04
Nodes (30): GameRepository, GameSummary, played(), Mastery, LEARNING, MASTERED, NEW, RELIABLE (+22 more)

### Community 8 - "Components.kt"
Cohesion: 0.06
Nodes (48): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Found(), ImportScreen(), problem() (+40 more)

### Community 9 - "NoActions"
Cohesion: 0.03
Nodes (3): GameActions, AmbushCardTest, NoActions

### Community 10 - "Lesson"
Cohesion: 0.05
Nodes (48): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+40 more)

### Community 11 - "UciEngine"
Cohesion: 0.06
Nodes (23): BundledEngineTest, SearchLimits, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine (+15 more)

### Community 12 - "Side"
Cohesion: 0.06
Nodes (41): Phase, ENDGAME, MIDDLEGAME, OPENING, Quality, BEST, BLUNDER, GOOD (+33 more)

### Community 13 - "LabViewModel.kt"
Cohesion: 0.07
Nodes (24): captureBefore(), Warning, NamedOpening, OpeningNames, positionKey(), Openings, Continuation, OpeningTree (+16 more)

### Community 14 - "CoachCard.kt"
Cohesion: 0.06
Nodes (28): Company(), drawOffer(), ColorThemeSample(), forge(), Confetti(), isCalm(), Paper, Stars() (+20 more)

### Community 15 - "getvalue"
Cohesion: 0.07
Nodes (6): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest, ComponentSoundsTest

### Community 16 - "Chessboard.kt"
Cohesion: 0.04
Nodes (5): Gaze, Hoot(), isTested(), towards(), style()

### Community 17 - "Step"
Cohesion: 0.05
Nodes (33): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+25 more)

### Community 18 - "assertthat"
Cohesion: 0.07
Nodes (6): Random, Fen, San, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`()

### Community 19 - "Art"
Cohesion: 0.04
Nodes (55): Fallen(), GameOver(), Numbers(), resultArt(), SaidByHoot(), View, FRIENDS, OPPONENTS (+47 more)

### Community 20 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (23): rememberSaveEverything(), AmbushesRoute, EndgamesRoute, GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute, JournalRoute (+15 more)

### Community 21 - "Cause"
Cohesion: 0.07
Nodes (32): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+24 more)

### Community 22 - "PracticeViewModelTest"
Cohesion: 0.08
Nodes (15): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+7 more)

### Community 23 - "Sound"
Cohesion: 0.05
Nodes (43): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+35 more)

### Community 24 - "Game"
Cohesion: 0.07
Nodes (16): ComputerDecision, ClaimDraw, Play, Resign, Game, GameMode, Imported, VersusComputer (+8 more)

### Community 25 - "ProgressActions"
Cohesion: 0.08
Nodes (25): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+17 more)

### Community 27 - "sounds.py"
Cohesion: 0.06
Nodes (36): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+28 more)

### Community 28 - "Academy.kt"
Cohesion: 0.07
Nodes (22): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+14 more)

### Community 29 - "RetoldTest.kt"
Cohesion: 0.08
Nodes (12): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+4 more)

### Community 30 - "OpeningGuide"
Cohesion: 0.10
Nodes (20): Memory, Fresh, Teacher, Thought, Advise, LessonMove, LessonOver, Moment (+12 more)

### Community 31 - "Reminders.kt"
Cohesion: 0.09
Nodes (10): isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, usualTime() (+2 more)

### Community 32 - "planToday"
Cohesion: 0.09
Nodes (27): follow(), train(), Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES (+19 more)

### Community 33 - "ScreensTest.kt"
Cohesion: 0.06
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 34 - "PlayWindowsTest.kt"
Cohesion: 0.11
Nodes (13): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS, TimeControl, PlayWindowsTest, WindowsCoachTest (+5 more)

### Community 35 - "TrainViewModel.kt"
Cohesion: 0.10
Nodes (21): Problems, depth(), Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY (+13 more)

### Community 36 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 37 - "Expressions.kt"
Cohesion: 0.09
Nodes (10): opening(), overviewActs(), resultActs(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction (+2 more)

### Community 38 - "HomeScreen.kt"
Cohesion: 0.14
Nodes (26): AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), ChallengeCard(), Friends() (+18 more)

### Community 39 - "Screens"
Cohesion: 0.10
Nodes (17): AppContainer, Past, actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+9 more)

### Community 40 - "Outcome"
Cohesion: 0.12
Nodes (12): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+4 more)

### Community 41 - "Updater.kt"
Cohesion: 0.08
Nodes (8): Updates, Device, UpdateMode, AUTOMATIC, OFF, TELL, Surroundings, FakeDevice

### Community 42 - "GameRecord"
Cohesion: 0.14
Nodes (3): JournalTest, ReviewStorageTest, GameRecord

### Community 43 - "Trait"
Cohesion: 0.07
Nodes (25): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+17 more)

### Community 44 - ".describe"
Cohesion: 0.12
Nodes (9): change(), Diary, LookBack, Span, MONTH, WEEK, Stretch, startOfDay() (+1 more)

### Community 45 - "NewGameScreen.kt"
Cohesion: 0.13
Nodes (16): Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice(), OpponentPicker() (+8 more)

### Community 46 - "Coach"
Cohesion: 0.11
Nodes (5): Coach, ComputerOpponent, Log, Hint, Talk

### Community 47 - "Updater"
Cohesion: 0.13
Nodes (14): Release, ReleaseFeed, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED (+6 more)

### Community 48 - "ProgressScreen.kt"
Cohesion: 0.08
Nodes (9): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+1 more)

### Community 49 - "GameViewModel"
Cohesion: 0.09
Nodes (6): GameScreenState, Loading, Ready, Unavailable, GameViewModel, Viewing

### Community 50 - "TrainScreen.kt"
Cohesion: 0.12
Nodes (10): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+2 more)

### Community 51 - "TwinState"
Cohesion: 0.12
Nodes (3): TwinState, NewGameTest, TwinCardTest

### Community 52 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 53 - "ReviewRepository"
Cohesion: 0.12
Nodes (11): ExampleRow, decodeLines(), encodeLines(), Example, movesText(), readable(), ReviewRepository, GameDecisions (+3 more)

### Community 54 - "JournalEntry"
Cohesion: 0.09
Nodes (15): EntryRoute, JournalActions, write(), EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE (+7 more)

### Community 55 - "GameUiState"
Cohesion: 0.15
Nodes (27): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), GameHeader(), MoveCell() (+19 more)

### Community 56 - "RemindersTest.kt"
Cohesion: 0.12
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 57 - "LibraryScreen.kt"
Cohesion: 0.10
Nodes (8): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), EvidenceScreen(), ExampleCard(), Pattern()

### Community 58 - "TwinRepository.kt"
Cohesion: 0.14
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 59 - "NotebookRepository"
Cohesion: 0.15
Nodes (5): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine

### Community 61 - "GameScreen"
Cohesion: 0.20
Nodes (11): GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout, Book, Scrolling (+3 more)

### Community 62 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 63 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 66 - "ChessForgeTheme"
Cohesion: 0.24
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 67 - "EndgameViewModel"
Cohesion: 0.12
Nodes (16): buttons(), cardContent(), EndgameScreen(), goalText(), EndgameStage, Answering, Failed, Reached (+8 more)

### Community 68 - "Settings.kt"
Cohesion: 0.09
Nodes (10): Notation, FIGURINES, LETTERS, SettingsRepository, Keys, SoundMode, ALL, GAME (+2 more)

### Community 69 - "SettingsScreen.kt"
Cohesion: 0.19
Nodes (16): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+8 more)

### Community 70 - "GameEntity.kt"
Cohesion: 0.09
Nodes (25): beginning(), mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 71 - "LabViewModel"
Cohesion: 0.11
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 72 - "BoardGeometry"
Cohesion: 0.16
Nodes (4): BoardGeometry, BoardView, FlatView, TiltedView

### Community 74 - "JournalRepository"
Cohesion: 0.17
Nodes (5): JournalDao, JournalEntity, JournalRepository, Rating, RatingEntity

### Community 75 - "CoachTest"
Cohesion: 0.22
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 77 - ".ui"
Cohesion: 0.26
Nodes (3): reactionTo(), ExpressionsTest, TestGames

### Community 78 - "Take"
Cohesion: 0.10
Nodes (3): main(), reminder(), Take

### Community 79 - "Coaching"
Cohesion: 0.11
Nodes (8): TeacherTest, Memory, Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF

### Community 81 - "PracticeScreen"
Cohesion: 0.13
Nodes (10): hintActs(), buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark() (+2 more)

### Community 83 - "CoachPanel.kt"
Cohesion: 0.17
Nodes (21): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+13 more)

### Community 84 - "Reading.kt"
Cohesion: 0.17
Nodes (20): WinChance, isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing() (+12 more)

### Community 85 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 87 - "Installer.kt"
Cohesion: 0.11
Nodes (7): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver

### Community 89 - "TableArtist.kt"
Cohesion: 0.13
Nodes (3): rememberTableArtist(), TableArtist, Standing

### Community 90 - "Panels.kt"
Cohesion: 0.18
Nodes (17): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+9 more)

### Community 92 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 93 - "ReviewDao"
Cohesion: 0.17
Nodes (3): CountRow, ReviewDao, StoppedRow

### Community 96 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 97 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 99 - "Piece"
Cohesion: 0.11
Nodes (17): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+9 more)

### Community 100 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 101 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 102 - "UciEngineTest"
Cohesion: 0.22
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 103 - ".new"
Cohesion: 0.28
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 104 - "HootArtist"
Cohesion: 0.17
Nodes (3): scale(), HootArtist, Pose

### Community 108 - "Chessboard"
Cohesion: 0.16
Nodes (9): Palette(), PaletteTile(), BoardDiagram(), boardView(), Chessboard(), pieceName(), PromotionPicker(), SquareNode() (+1 more)

### Community 110 - "ReviewEntities.kt"
Cohesion: 0.22
Nodes (7): GameEntity, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, WarningEntity, toEntity()

### Community 113 - "MistakesScreen"
Cohesion: 0.15
Nodes (5): PracticeRoute, MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 115 - "Storage"
Cohesion: 0.15
Nodes (3): ChessForgeDatabase, Storage, StorageQueue

### Community 116 - "Version"
Cohesion: 0.17
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 117 - "checks.yml"
Cohesion: 0.11
Nodes (18): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+10 more)

### Community 118 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 119 - "ChessForgeApplication.kt"
Cohesion: 0.16
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 120 - "Benchmarks.kt"
Cohesion: 0.15
Nodes (4): Benchmarks, Numbers, On real devices, Things to try

### Community 122 - ".parseUci"
Cohesion: 0.29
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 123 - "PgnGame"
Cohesion: 0.20
Nodes (5): PgnGame, PgnProblem, PgnReader, Node, Reader

### Community 126 - "UpdateSettings"
Cohesion: 0.17
Nodes (13): UpdateState, Checking, Installing, Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED, permissionScreen() (+5 more)

### Community 127 - "SoundPlayer.kt"
Cohesion: 0.16
Nodes (3): isPhoneHushed(), BroadcastReceiver, SoundPlayer

### Community 129 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Working here, Build, ChessForge, Knowledge base, Layout, Licences (+4 more)

### Community 132 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 133 - "UciEngine.kt"
Cohesion: 0.13
Nodes (4): BackupException, Problem, NEWER, UNREADABLE

### Community 134 - "MoveTree"
Cohesion: 0.17
Nodes (3): MoveTree, Branch, NotebookTest

### Community 135 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 139 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 140 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 143 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 144 - "Habits"
Cohesion: 0.16
Nodes (7): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 145 - "StudySoundsTest.kt"
Cohesion: 0.26
Nodes (3): Result, Finished, StudySoundsTest

### Community 146 - "tests"
Cohesion: 0.12
Nodes (17): folders, key, part, task, jobs, map, tests, name (+9 more)

### Community 148 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 149 - "release.yml"
Cohesion: 0.14
Nodes (7): concurrency, defaults, run, name, permissions, contents, shell

### Community 151 - "Phrasebook"
Cohesion: 0.23
Nodes (4): Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 152 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 154 - "BoardPalette"
Cohesion: 0.18
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 157 - "ColorTheme"
Cohesion: 0.16
Nodes (12): toColorTheme(), colors(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+4 more)

### Community 160 - "Leanings.kt"
Cohesion: 0.36
Nodes (10): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+2 more)

### Community 161 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 162 - "Appearance.kt"
Cohesion: 0.19
Nodes (13): palette(), toBoardStyle(), toDetail(), toMoveNotation(), toPieceSet(), MoveNotation, FIGURINES, LETTERS (+5 more)

### Community 163 - "steps"
Cohesion: 0.18
Nodes (14): FOLDERS, TASK, steps, env, if, name, run, uses (+6 more)

### Community 164 - "knowledge.yml"
Cohesion: 0.14
Nodes (13): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+5 more)

### Community 171 - "StudyScreen"
Cohesion: 0.26
Nodes (10): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), StudyState, Loading (+2 more)

### Community 172 - "GameText.kt"
Cohesion: 0.33
Nodes (11): notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName(), resultText() (+3 more)

### Community 173 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 175 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 176 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 177 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 179 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 192 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 195 - "HomeActions"
Cohesion: 0.22
Nodes (3): improve(), NewComputerGameRoute, HomeActions

### Community 196 - "Tab"
Cohesion: 0.22
Nodes (7): open(), Tab, GAMES, LEARN, PLAY, TRAIN, YOU

### Community 201 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 202 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 203 - "Stage"
Cohesion: 0.22
Nodes (9): Stage, AlmostRight, Checking, Done, Predicting, Reading, Sure, Thinking (+1 more)

### Community 208 - "Studied"
Cohesion: 0.39
Nodes (8): check(), main(), readSamples(), Sample, Score, score(), Studied, study()

### Community 212 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 213 - "version"
Cohesion: 0.29
Nodes (7): version, on, workflow_dispatch, description, required, type, inputs

### Community 214 - "Mood.kt"
Cohesion: 0.48
Nodes (4): aim(), fading(), hop(), wave()

### Community 216 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 217 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 218 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 220 - "LabHeader"
Cohesion: 0.47
Nodes (3): LabHeader(), LabMenu(), title()

### Community 224 - "PieceStyle"
Cohesion: 0.40
Nodes (5): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON

### Community 225 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 226 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 227 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 228 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 229 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **639 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+634 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1360 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **236 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `EngineLine`, `Move`, `CoachWriter`, `GamePanels.kt`, `Square`, `ProgressViewModel.kt`, `UciEngine`, `LabViewModel.kt`, `getvalue`, `Chessboard.kt`, `Step`, `assertthat`, `ChessForgeApp.kt`, `PracticeViewModelTest`, `Game`, `Academy.kt`, `OpeningGuide`, `ScreensTest.kt`, `PlayWindowsTest.kt`, `Expressions.kt`, `HomeScreen.kt`, `NewGameScreen.kt`, `Coach`, `.runTest`, `GameUiState`, `LibraryScreen.kt`, `NotebookRepository`, `ChessboardTest.kt`, `GameScreen`, `GameSession`, `ChessForgeTheme`, `SettingsScreen.kt`, `GameEntity.kt`, `BoardGeometry`, `AppTest.kt`, `CoachTest`, `LabViewModelTest`, `.ui`, `Coaching`, `CoachPanel.kt`, `Reading.kt`, `.parse`, `GameFiles.kt`, `Panels.kt`, `LabActions`, `BuildHostEngine`, `Piece`, `.new`, `RemindersInAppTest.kt`, `ChessForgeDatabase.kt`, `Chessboard`, `ReviewEntities.kt`, `PgnGame`, `.read`, `GameSoundsTest.kt`, `UciEngine.kt`, `BoardDrawing.kt`, `BoardArtist`, `GameText.kt`, `PersistenceTest.kt`, `.`pictures of the boards``, `StrategyTest`, `CastlingRights`, `Look`, `.import`, `Studied`, `SideChoice`?**
  _High betweenness centrality (0.113) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _639 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.03718944099378882 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `EngineLine`, `CoachWriter`, `GamePanels.kt`, `Square`, `ProgressViewModel.kt`, `UciEngine`, `Side`, `LabViewModel.kt`, `getvalue`, `Chessboard.kt`, `Step`, `assertthat`, `ChessForgeApp.kt`, `Cause`, `PracticeViewModelTest`, `Game`, `Academy.kt`, `RetoldTest.kt`, `OpeningGuide`, `ScreensTest.kt`, `JournalEntry`, `GameUiState`, `ChessboardTest.kt`, `ChessForgeTheme`, `SettingsScreen.kt`, `GameEntity.kt`, `JournalRepository`, `CoachTest`, `Reading.kt`, `.parse`, `BoardInput`, `Panels.kt`, `StyledCharacterTest`, `CoachWriterTest`, `Piece`, `.new`, `Chessboard`, `PgnGame`, `.parse`, `UciEngine.kt`, `MoveTree`, `ReviewTest`, `StockfishIntegrationTest`, `StudyScreen`, `.lapse`, `Twin`, `PerftTest`, `CastlingRights`, `.write`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.04140643071940782 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `EngineLine`, `CoachWriter`, `GamePanels.kt`, `Square`, `UciEngine`, `Side`, `LabViewModel.kt`, `getvalue`, `Chessboard.kt`, `Step`, `assertthat`, `ChessForgeApp.kt`, `PracticeViewModelTest`, `Game`, `Academy.kt`, `OpeningGuide`, `NewGameScreen.kt`, `Coach`, `GameViewModel`, `ReviewRepository`, `GameUiState`, `TwinRepository.kt`, `NotebookRepository`, `ChessboardTest.kt`, `GameSession`, `EndgameViewModel`, `GameEntity.kt`, `LabViewModel`, `AppTest.kt`, `StudyActions`, `PracticeScreen`, `Reading.kt`, `BoardInput`, `Panels.kt`, `LabActions`, `EndgameActions`, `.new`, `Chessboard`, `.parseUci`, `PgnGame`, `.parse`, `UciEngine.kt`, `MoveTree`, `.play`, `Habits`, `StudyScreen`, `PersistenceTest.kt`, `StudyWindowsTest.kt`, `EndgameWindowsTest.kt`, `.lapse`, `Twin`, `OpeningsActions`, `reactionTo`, `.write`, `MoveTreeTest`, `Stage`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Should `CoachWriter` be split into smaller, more focused modules?**
  _Cohesion score 0.05232755691471288 - nodes in this community are weakly interconnected._