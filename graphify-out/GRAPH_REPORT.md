# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 356 files · ~320,465 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 106 file(s) not represented in the graph (top: .xml 88, .ttf 5, .tsv 4)

## Summary
- 5819 nodes · 19114 edges · 334 communities (135 shown, 199 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 977 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a82bf8e8`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- EngineLine
- StudyViewModelTest.kt
- GamePanels.kt
- Game
- ComputerLevel
- AppTest
- Charts.kt
- ProgressScreen.kt
- Position
- Chessboard.kt
- PracticeViewModelTest
- NotebookRepository
- Components.kt
- NoActions
- Coaching
- .parse
- Step
- Chessboard
- Lesson
- StudyViewModel.kt
- GameViewModel
- ChessForgeApp.kt
- Measure
- JournalScreen.kt
- ReviewRepository
- Reading.kt
- LabActions
- StudyActions
- ProgressViewModel.kt
- getvalue
- Art
- Piece
- .search
- Progress
- Square
- assertthat
- Updater
- Style
- .describe
- Cue
- PieceType
- Coach
- Strategy
- Cause
- ChessForgeDatabase
- ChessForgeTheme
- LibraryScreen.kt
- Line
- CoachWriter
- Studied
- .parse
- GameUiState
- StudyRepository
- Screens
- PlayWindowsTest.kt
- Settings.kt
- PositionTest
- CoachTest
- ReviewStorageTest
- UpdaterTest
- Expressions.kt
- JournalRepository
- .read
- TrainScreen.kt
- MainActivity.kt
- Installer.kt
- StudyKind
- ScreensTest
- .runTest
- BoardInput
- GameActions
- Version
- HomeScreen
- Updates.kt
- .parse
- Appearance.kt
- .load
- Rig
- .leave
- TeachingRepository.kt
- CoachWriterTest
- EndgameActions
- HomeViewModel.kt
- .new
- PracticeEntities.kt
- Trait
- EntryKind
- PlayerModelTest
- ProgressActions
- Settings
- Mood
- GameScreen
- Benchmarks.kt
- CoachWriter.kt
- PersistenceTest.kt
- LabViewModelTest
- Remark
- Storyteller.kt
- UciMessage
- Count
- EnginePanel
- EndgameViewModelTest
- knowledge.yml
- PiecePainter.kt
- HootAliveTest.kt
- .parseUci
- WindowsTest
- BackupFiles.kt
- Journey.kt
- sample_people.py
- Meaning
- ReviewTest
- BoardColors
- TwinState
- EndReason
- Judge
- UpdateUi.kt
- steps
- HootArtist
- ChessForgeApplication
- findTips
- .ui
- RetoldTest.kt
- OwnMarks.kt
- .`a backup brings everything to another device`
- Measuring.kt
- ChessForge: assessment and plan
- BoardPalette
- TalkWriterTest
- Ground
- TestGames
- UpdateJob.kt
- StyledCharacterTest
- Endgame
- EndgameViewModel
- BoardMarks
- abs
- BoardPaletteTest.kt
- BoardFactsTest
- TwinStorageTest
- Level
- ProfileTest
- GameText.kt
- Opponent
- steps
- ColorThemesTest
- OpeningsActions
- UpdatesTest
- README.md
- Estimate
- GameLayout
- PuzzleScore.kt
- .standing
- .line
- GameEntity.kt
- OpeningsTest
- EndgameWindowsTest.kt
- release.yml
- .layout
- ColorThemes.kt
- .lapse
- StudyWindowsTest.kt
- .load
- Mood.kt
- JournalTheme
- JournalEntry
- .write
- MoveTreeTest
- PerftTest
- .traits
- Roadmap
- EndgameStage
- Quality
- TimeControl
- .tasks
- TrapsTest
- Ambushes
- Character
- TaskTextTest.kt
- version
- ChessForge
- DragAndDropTarget
- hooks/knowledge.sh
- RepertoireTest
- Kind
- UpdateActions
- PrivacyTest.kt
- PieceStyle
- Persona
- Kind
- Arrival
- Question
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
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt
- `4. Screens and navigation` --references--> `TiltedView`  [INFERRED]
  docs/ASSESSMENT.md → ui/board/src/main/kotlin/com/chessforge/board/BoardView.kt
- `Prepared: language-model text` --references--> `Findings`  [INFERRED]
  docs/ASSESSMENT.md → ui/coach/src/main/kotlin/com/chessforge/coach/Storyteller.kt

## Import Cycles
- None detected.

## Communities (334 total, 199 thin omitted)

### Community 0 - "Move"
Cohesion: 0.04
Nodes (31): Move, MoveTree, Branch, RepertoireLine, Ambush, NamedOpening, OpeningNames, positionKey() (+23 more)

### Community 1 - "EngineLine"
Cohesion: 0.04
Nodes (30): BundledEngineTest, WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine (+22 more)

### Community 2 - "StudyViewModelTest.kt"
Cohesion: 0.04
Nodes (14): BackupContents, Storage, JournalTest, NotebookTest, StudyStorageTest, TeachingStorageTest, Outcome, ALONE (+6 more)

### Community 3 - "GamePanels.kt"
Cohesion: 0.08
Nodes (12): EditorScreen(), Palette(), PaletteTile(), BoardTouch, rememberCoachWriter(), ButtonRow(), GameButton, ViewButton() (+4 more)

### Community 4 - "Game"
Cohesion: 0.04
Nodes (26): Past, Analyst, Key, Effort, LIVE, REVIEW, THREAT, GameReview (+18 more)

### Community 5 - "ComputerLevel"
Cohesion: 0.05
Nodes (46): Random, TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings (+38 more)

### Community 6 - "AppTest"
Cohesion: 0.07
Nodes (4): GameFiles, AppTest, BuildHostEngine, FetchNetwork

### Community 7 - "Charts.kt"
Cohesion: 0.04
Nodes (16): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+8 more)

### Community 8 - "ProgressScreen.kt"
Cohesion: 0.08
Nodes (45): RecordActions, Rating, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+37 more)

### Community 9 - "Position"
Cohesion: 0.06
Nodes (17): captured(), Exchange, material(), Structure, CastlingRights, IllegalMoveException, Side, BLACK (+9 more)

### Community 10 - "Chessboard.kt"
Cohesion: 0.04
Nodes (14): Hoot(), isTested(), towards(), rememberSpeech(), Speech, SpokenText(), Aside(), asideSize() (+6 more)

### Community 11 - "PracticeViewModelTest"
Cohesion: 0.06
Nodes (21): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+13 more)

### Community 12 - "NotebookRepository"
Cohesion: 0.05
Nodes (13): PgnGame, PgnReader, Node, Reader, PgnReaderTest, Note, NotebookDao, NotebookRepository (+5 more)

### Community 13 - "Components.kt"
Cohesion: 0.07
Nodes (39): PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), Fallen(), GameOver(), Numbers() (+31 more)

### Community 15 - "Coaching"
Cohesion: 0.06
Nodes (37): Advice, Alternative, Threat, captureBefore(), Warning, Memory, Fresh, Teacher (+29 more)

### Community 16 - ".parse"
Cohesion: 0.07
Nodes (27): Phase, ENDGAME, MIDDLEGAME, OPENING, main(), Habits, Situation, EXCHANGE (+19 more)

### Community 17 - "Step"
Cohesion: 0.05
Nodes (46): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+38 more)

### Community 18 - "Chessboard"
Cohesion: 0.08
Nodes (12): BoardArtist, rememberBoardArtist(), BoardGeometry, BoardView, FlatView, TiltedView, BoardDiagram(), boardView() (+4 more)

### Community 19 - "Lesson"
Cohesion: 0.07
Nodes (37): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+29 more)

### Community 20 - "StudyViewModel.kt"
Cohesion: 0.07
Nodes (31): Problems, depth(), startOfDay(), Try, accuracy(), calibration(), Confidence, CERTAIN (+23 more)

### Community 21 - "GameViewModel"
Cohesion: 0.06
Nodes (15): ComputerStatus, FAILED, IDLE, THINKING, GameSession, GameStore, SessionState, Turn (+7 more)

### Community 22 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 23 - "Measure"
Cohesion: 0.06
Nodes (38): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+30 more)

### Community 24 - "JournalScreen.kt"
Cohesion: 0.09
Nodes (20): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), EvidenceScreen(), ExampleCard(), Pattern() (+12 more)

### Community 25 - "ReviewRepository"
Cohesion: 0.09
Nodes (12): FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity, ReviewRepository (+4 more)

### Community 26 - "Reading.kt"
Cohesion: 0.08
Nodes (29): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isEvenTrade() (+21 more)

### Community 27 - "LabActions"
Cohesion: 0.06
Nodes (10): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), LabPanel, ENGINE, MOVES (+2 more)

### Community 28 - "StudyActions"
Cohesion: 0.08
Nodes (25): buttons(), helpLabel(), StudyActions, StudyHeader(), studyName(), StudyScreen(), StudyState, Loading (+17 more)

### Community 29 - "ProgressViewModel.kt"
Cohesion: 0.08
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 30 - "getvalue"
Cohesion: 0.10
Nodes (5): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest

### Community 31 - "Art"
Cohesion: 0.04
Nodes (48): resultArt(), View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS (+40 more)

### Community 32 - "Piece"
Cohesion: 0.06
Nodes (28): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+20 more)

### Community 33 - ".search"
Cohesion: 0.10
Nodes (5): StockfishIntegrationTest, UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 34 - "Progress"
Cohesion: 0.11
Nodes (15): PracticeRepository, Attempt, Exercise, Mastery, LEARNING, MASTERED, NEW, RELIABLE (+7 more)

### Community 36 - "Square"
Cohesion: 0.12
Nodes (6): findLapse(), Lapse, LapseFinder, TipFinder, WarmUp, Square

### Community 37 - "assertthat"
Cohesion: 0.09
Nodes (5): Fen, San, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`()

### Community 38 - "Updater"
Cohesion: 0.10
Nodes (17): Release, ReleaseFeed, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED (+9 more)

### Community 39 - "Style"
Cohesion: 0.10
Nodes (26): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+18 more)

### Community 40 - ".describe"
Cohesion: 0.10
Nodes (9): change(), Diary, LookBack, Span, MONTH, WEEK, Stretch, retention() (+1 more)

### Community 41 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 42 - "PieceType"
Cohesion: 0.09
Nodes (32): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+24 more)

### Community 43 - "Coach"
Cohesion: 0.11
Nodes (4): Coach, Log, Hint, Talk

### Community 44 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 45 - "Cause"
Cohesion: 0.08
Nodes (17): MistakesActions, Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE (+9 more)

### Community 46 - "ChessForgeDatabase"
Cohesion: 0.09
Nodes (4): ChessForgeDatabase, GameDao, GameRepository, played()

### Community 47 - "ChessForgeTheme"
Cohesion: 0.20
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 48 - "LibraryScreen.kt"
Cohesion: 0.11
Nodes (13): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), draggable() (+5 more)

### Community 49 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 51 - "Studied"
Cohesion: 0.12
Nodes (15): JournalThemesTest, afterExamination(), afterLesson(), dueLessons(), nextLesson(), overall(), Studied, StudyTest (+7 more)

### Community 52 - ".parse"
Cohesion: 0.10
Nodes (3): BoardGalleryTest, WarmUpTest, TiltedBoardTest

### Community 53 - "GameUiState"
Cohesion: 0.17
Nodes (26): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+18 more)

### Community 54 - "StudyRepository"
Cohesion: 0.15
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 55 - "Screens"
Cohesion: 0.15
Nodes (15): AppContainer, actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination(), GameDestination() (+7 more)

### Community 56 - "PlayWindowsTest.kt"
Cohesion: 0.13
Nodes (6): PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 57 - "Settings.kt"
Cohesion: 0.09
Nodes (7): SettingsRepository, Keys, UpdateMode, AUTOMATIC, OFF, TELL, SettingsViewModel

### Community 59 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 62 - "Expressions.kt"
Cohesion: 0.09
Nodes (9): Ply, hintActs(), isCastling(), overviewActs(), plain(), Reaction, reviewActs(), toOwnMove() (+1 more)

### Community 63 - "JournalRepository"
Cohesion: 0.16
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 64 - ".read"
Cohesion: 0.12
Nodes (6): ExampleRow, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 65 - "TrainScreen.kt"
Cohesion: 0.16
Nodes (9): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+1 more)

### Community 66 - "MainActivity.kt"
Cohesion: 0.10
Nodes (6): MainActivity, ThemeMode, DARK, LIGHT, SYSTEM, Gaze

### Community 67 - "Installer.kt"
Cohesion: 0.10
Nodes (8): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdaterOwner

### Community 68 - "StudyKind"
Cohesion: 0.08
Nodes (26): marks(), Result, Stage, AlmostRight, Checking, Predicting, Reading, Sure (+18 more)

### Community 69 - "ScreensTest"
Cohesion: 0.09
Nodes (10): TestApplication, ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+2 more)

### Community 72 - "GameActions"
Cohesion: 0.16
Nodes (20): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), MoveCell(), MoveRow() (+12 more)

### Community 73 - "Version"
Cohesion: 0.13
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 74 - "HomeScreen"
Cohesion: 0.18
Nodes (13): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+5 more)

### Community 75 - "Updates.kt"
Cohesion: 0.12
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 76 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 77 - "Appearance.kt"
Cohesion: 0.09
Nodes (25): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+17 more)

### Community 80 - ".leave"
Cohesion: 0.12
Nodes (5): EditorRoute, EntryActions, NotesActions, NotesActions, EntryActions

### Community 82 - "TeachingRepository.kt"
Cohesion: 0.16
Nodes (5): StorageQueue, TeachingRepository, Stored, TopicDao, TopicEntity

### Community 84 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 85 - "HomeViewModel.kt"
Cohesion: 0.14
Nodes (8): GameSummary, LibraryState, Loading, Ready, LibraryViewModel, Ready, HomeViewModel, Score

### Community 86 - ".new"
Cohesion: 0.27
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 87 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 88 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 89 - "EntryKind"
Cohesion: 0.16
Nodes (11): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, EntryViewModel (+3 more)

### Community 92 - "Settings"
Cohesion: 0.23
Nodes (15): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+7 more)

### Community 93 - "Mood"
Cohesion: 0.10
Nodes (21): resultActs(), Mood, ALERT, ASLEEP, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+13 more)

### Community 94 - "GameScreen"
Cohesion: 0.31
Nodes (6): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 95 - "Benchmarks.kt"
Cohesion: 0.15
Nodes (4): Benchmarks, Numbers, On real devices, Things to try

### Community 96 - "CoachWriter.kt"
Cohesion: 0.10
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 97 - "PersistenceTest.kt"
Cohesion: 0.18
Nodes (10): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), PersistenceTest, played(), repository(), `summaries list the latest game first without replaying it`() (+2 more)

### Community 99 - "Remark"
Cohesion: 0.27
Nodes (3): Remark, Puns, TalkWriter

### Community 100 - "Storyteller.kt"
Cohesion: 0.18
Nodes (8): claims(), Findings, isFaithful(), retold(), Storyteller, tell(), StorytellerTest, Storyteller

### Community 101 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 102 - "Count"
Cohesion: 0.24
Nodes (11): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+3 more)

### Community 103 - "EnginePanel"
Cohesion: 0.19
Nodes (16): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+8 more)

### Community 105 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 106 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 108 - ".parseUci"
Cohesion: 0.32
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 110 - "BackupFiles.kt"
Cohesion: 0.13
Nodes (5): rememberSaveEverything(), BackupException, Problem, NEWER, UNREADABLE

### Community 111 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 112 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 113 - "Meaning"
Cohesion: 0.18
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 115 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 117 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 119 - "UpdateUi.kt"
Cohesion: 0.23
Nodes (6): permissionScreen(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateSettings()

### Community 120 - "steps"
Cohesion: 0.12
Nodes (17): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+9 more)

### Community 122 - "ChessForgeApplication"
Cohesion: 0.17
Nodes (3): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication

### Community 123 - "findTips"
Cohesion: 0.23
Nodes (6): findTips(), StrategyTest, SideChoice, BLACK, RANDOM, WHITE

### Community 128 - "Measuring.kt"
Cohesion: 0.27
Nodes (12): check(), decisions(), decode(), encode(), fit(), lapses(), main(), RatedGame (+4 more)

### Community 129 - "ChessForge: assessment and plan"
Cohesion: 0.13
Nodes (15): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 6. AI coaching architecture, 7. Player data model, 8. Responsive design (+7 more)

### Community 130 - "BoardPalette"
Cohesion: 0.18
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 132 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 136 - "Endgame"
Cohesion: 0.21
Nodes (10): Endgame, Goal, DRAW, MATE, QUEEN, buttons(), cardContent(), EndgameScreen() (+2 more)

### Community 138 - "BoardMarks"
Cohesion: 0.19
Nodes (6): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN

### Community 139 - "abs"
Cohesion: 0.21
Nodes (5): Answer, Right, Solved, Wrong, Problem

### Community 143 - "Level"
Cohesion: 0.15
Nodes (12): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, toDetail(), Detail (+4 more)

### Community 145 - "GameText.kt"
Cohesion: 0.33
Nodes (11): notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName(), resultText() (+3 more)

### Community 146 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 147 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 151 - "README.md"
Cohesion: 0.24
Nodes (5): ChessForge, The knowledge base must always fit the code, Working here, Third-party notices, What Stockfish's licence means for ChessForge

### Community 153 - "GameLayout"
Cohesion: 0.36
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 154 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 155 - ".standing"
Cohesion: 0.21
Nodes (7): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 157 - "GameEntity.kt"
Cohesion: 0.30
Nodes (7): GameEntity, mode(), result(), toEntity(), toRecord(), toSummary(), words()

### Community 160 - "release.yml"
Cohesion: 0.20
Nodes (7): concurrency, defaults, run, name, permissions, contents, shell

### Community 162 - "ColorThemes.kt"
Cohesion: 0.33
Nodes (5): colors(), ColorThemeSample(), forge(), Tint, turned()

### Community 166 - "Mood.kt"
Cohesion: 0.29
Nodes (4): aim(), fading(), hop(), wave()

### Community 173 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 174 - "EndgameStage"
Cohesion: 0.25
Nodes (9): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+1 more)

### Community 175 - "Quality"
Cohesion: 0.25
Nodes (6): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE

### Community 176 - "TimeControl"
Cohesion: 0.29
Nodes (6): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS, TimeControl

### Community 182 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 184 - "version"
Cohesion: 0.29
Nodes (7): version, on, workflow_dispatch, description, required, type, inputs

### Community 185 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 187 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 189 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, LEARN, PLAY, PRACTISE, REVISE, SOLVE

### Community 193 - "PieceStyle"
Cohesion: 0.40
Nodes (5): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON

### Community 195 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 196 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 197 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 200 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **542 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+537 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1161 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **199 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `EngineLine`, `StudyViewModelTest.kt`, `GamePanels.kt`, `Game`, `ComputerLevel`, `Position`, `Chessboard.kt`, `PracticeViewModelTest`, `NotebookRepository`, `Components.kt`, `NoActions`, `Coaching`, `.parse`, `Step`, `Chessboard`, `StudyViewModel.kt`, `GameViewModel`, `ChessForgeApp.kt`, `JournalScreen.kt`, `Reading.kt`, `LabActions`, `StudyActions`, `getvalue`, `Piece`, `.search`, `AppTest.kt`, `Square`, `assertthat`, `PieceType`, `Coach`, `Line`, `CoachWriter`, `GameUiState`, `Expressions.kt`, `StudyKind`, `BoardInput`, `GameActions`, `ChessboardTest.kt`, `EndgameActions`, `.new`, `CoachWriter.kt`, `PersistenceTest.kt`, `EnginePanel`, `.parseUci`, `Judge`, `findTips`, `OwnMarks.kt`, `Measuring.kt`, `Endgame`, `EndgameViewModel`, `BoardMarks`, `abs`, `OpeningsActions`, `PuzzleScore.kt`, `GameEntity.kt`, `EndgameWindowsTest.kt`, `.lapse`, `StudyWindowsTest.kt`, `.write`, `MoveTreeTest`?**
  _High betweenness centrality (0.120) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _542 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.038748137108792845 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Position` to `Move`, `EngineLine`, `StudyViewModelTest.kt`, `GamePanels.kt`, `Game`, `ComputerLevel`, `AppTest`, `Charts.kt`, `Chessboard.kt`, `PracticeViewModelTest`, `NotebookRepository`, `Components.kt`, `Coaching`, `Step`, `Chessboard`, `StudyViewModel.kt`, `GameViewModel`, `ChessForgeApp.kt`, `JournalScreen.kt`, `Reading.kt`, `LabActions`, `getvalue`, `Piece`, `AppTest.kt`, `Square`, `assertthat`, `PieceType`, `Coach`, `ChessForgeTheme`, `LibraryScreen.kt`, `Line`, `CoachWriter`, `.parse`, `GameUiState`, `PlayWindowsTest.kt`, `CoachTest`, `Expressions.kt`, `.runTest`, `BoardInput`, `GameActions`, `.parse`, `ChessboardTest.kt`, `.new`, `Mood`, `GameScreen`, `CoachWriter.kt`, `PersistenceTest.kt`, `LabViewModelTest`, `Remark`, `EndReason`, `findTips`, `.ui`, `Measuring.kt`, `Endgame`, `BoardMarks`, `abs`, `GameText.kt`, `Estimate`, `.standing`, `GameEntity.kt`, `OpeningsTest`, `Quality`, `TimeControl`, `Ambushes`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.043937276820369506 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `Move`, `EngineLine`, `StudyViewModelTest.kt`, `GamePanels.kt`, `Game`, `ComputerLevel`, `Chessboard.kt`, `PracticeViewModelTest`, `NotebookRepository`, `Coaching`, `.parse`, `Step`, `Chessboard`, `StudyViewModel.kt`, `ChessForgeApp.kt`, `JournalScreen.kt`, `getvalue`, `Piece`, `.search`, `Progress`, `AppTest.kt`, `Square`, `assertthat`, `PieceType`, `ChessForgeDatabase`, `ChessForgeTheme`, `Line`, `CoachWriter`, `GameUiState`, `CoachTest`, `Expressions.kt`, `JournalRepository`, `StudyKind`, `BoardInput`, `GameActions`, `.parse`, `ChessboardTest.kt`, `CoachWriterTest`, `HomeViewModel.kt`, `.new`, `CoachWriter.kt`, `Storyteller.kt`, `UciMessage`, `EnginePanel`, `ReviewTest`, `Judge`, `findTips`, `TestGames`, `StyledCharacterTest`, `Endgame`, `abs`, `OpeningsTest`, `.lapse`, `JournalEntry`, `.write`, `TrapsTest`, `Ambushes`?**
  _High betweenness centrality (0.093) - this node is a cross-community bridge._
- **Should `StudyViewModelTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.04145429833503228 - nodes in this community are weakly interconnected._