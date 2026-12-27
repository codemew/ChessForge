# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 374 files · ~333,622 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 107 file(s) not represented in the graph (top: .xml 89, .ttf 5, .tsv 4)

## Summary
- 6119 nodes · 20055 edges · 368 communities (160 shown, 208 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1052 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b5d51c97`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- Chessboard.kt
- NewGameScreen.kt
- EngineLine
- StudyViewModel.kt
- LabViewModel.kt
- Step
- Art
- Position
- assertthat
- Cause
- NoActions
- Count
- AppContainer.kt
- JournalEntry
- Trap
- CoachWriter
- ProgressScreen.kt
- ChessForgeApp.kt
- Side
- Charts.kt
- Move
- AppTest
- NamedOpening
- UciEngine
- Game
- ProgressViewModel.kt
- Piece
- CoachTest
- Square
- Cue
- RecordScreen.kt
- Ambush
- TrainScreen.kt
- ScreensTest.kt
- PlayWindowsTest.kt
- Analyst
- .runTest
- Coach
- .describe
- LabActions
- Expressions.kt
- LibraryScreen.kt
- PieceType
- GameRecord
- UpdateUi.kt
- RetoldTest.kt
- Chessboard
- .new
- StudyActions
- Updater
- ChessForgeDatabase
- GameViewModel
- .parseUci
- UpdaterTest
- .format
- Measure
- Coaching
- TwinRepository.kt
- RecordViewModel
- PlayerModel
- GameScreen
- Deed
- PositionTest
- GameUiState
- GameEntity.kt
- CoachPanel.kt
- HootArtist
- WindowsTest
- Screens
- TiltedBoardTest.kt
- TableArtist.kt
- TipFinder
- StudyRepository
- BoardGalleryTest.kt
- SettingsScreen.kt
- .search
- ColorThemesTest
- PracticeUi
- Rig
- Measuring.kt
- GameSession
- BoardInput
- .ui
- PracticeViewModelTest
- BoardArtist
- .leave
- .parse
- NotebookRepository.kt
- EndgameActions
- HomeScreen
- MainActivity.kt
- Updates.kt
- Reading.kt
- Strategy
- PracticeEntities.kt
- CoachWriterTest
- Mood
- PlayerModelTest
- ReviewDao
- LabViewModel
- ChessForgeApplication.kt
- BuildHostEngine
- .read
- Trait
- ChessForge: assessment and plan
- steps
- TiltedView
- UpdatesTest.kt
- README.md
- sample_people.py
- ReviewEntities.kt
- TeachingRepository.kt
- StudyViewModelTest.kt
- ReleaseTest
- BackupTest.kt
- .parse
- LabViewModelTest
- Version
- ReviewRepository
- HootAliveTest.kt
- TeacherTest
- TwinState
- StudyKind
- EndgameViewModelTest
- knowledge.yml
- release.yml
- TestGames
- NewGameTest.kt
- PiecePainter.kt
- Benchmarks.kt
- Appearance.kt
- UciMessage
- Habits
- EndgameViewModel.kt
- steps
- SettingsRepository
- Journey.kt
- Settings.kt
- Installer.kt
- .of
- BoardColors
- MistakesActions
- GameFiles
- Random
- .`a backup brings everything to another device`
- StockfishIntegrationTest
- checks.yml
- OwnMarks.kt
- Phrasebook
- Look.kt
- GameReview
- .game
- Style
- Challenge
- BoardPalette
- Ground
- UpdateJob.kt
- ColorTheme
- Quality
- ComputerLevel
- NewGameViewModel.kt
- EnginePanel
- BoardFactsTest
- .parse
- PgnGame
- TwinStorageTest
- Leanings.kt
- Opponent
- steps
- PuzzleScore.kt
- Question
- .layout
- .lapse
- .read
- Played
- OpeningsTest
- Twin
- reactionTo
- StudyWindowsTest.kt
- AmbushCardTest.kt
- .write
- PerftTest
- .reached
- ForgeColors.kt
- .of
- .traits
- The player model
- Roadmap
- EndgameStage
- OpeningsActions
- WarmUpTest
- .import
- .tasks
- LabPanel
- include
- BundledEngineTest.kt
- JournalActions
- Hinges.kt
- TeachingStorageTest.kt
- LabUi
- passages
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- .read
- JournalTest.kt
- JournalThemesTest
- .weights
- Kind
- UpdateActions
- PieceStyle
- Persona
- Kind
- LabSource
- StudyViewModelTest
- Arrival
- Temper
- Reason
- Question
- MeasureText.kt
- boardView
- LabDialog
- StudyState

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
- `Repeating the measurement` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `The idea` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt

## Import Cycles
- None detected.

## Communities (368 total, 208 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.07
Nodes (16): item(), LicencesScreen(), buttons(), cardContent(), EndgameScreen(), goalText(), rememberCoachWriter(), Puns (+8 more)

### Community 1 - "Chessboard.kt"
Cohesion: 0.03
Nodes (27): Welcome(), BoardTouch, Confetti(), isCalm(), Paper, Stars(), Meaning, CAREFUL (+19 more)

### Community 2 - "NewGameScreen.kt"
Cohesion: 0.06
Nodes (44): EditorScreen(), Palette(), PaletteTile(), Found(), ImportScreen(), problem(), WhoAreYou(), Strength() (+36 more)

### Community 3 - "EngineLine"
Cohesion: 0.06
Nodes (22): captured(), PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength (+14 more)

### Community 4 - "StudyViewModel.kt"
Cohesion: 0.06
Nodes (45): AcademyActions, Academy, Course, Lesson, readCourse(), readBlocks(), trapCourse(), Ability (+37 more)

### Community 5 - "LabViewModel.kt"
Cohesion: 0.05
Nodes (20): GameRepository, GameSummary, NotebookRepository, RepertoireLine, StorageQueue, Continuation, EngineUi, OpeningUi (+12 more)

### Community 6 - "Step"
Cohesion: 0.05
Nodes (47): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+39 more)

### Community 7 - "Art"
Cohesion: 0.04
Nodes (63): Fallen(), GameOver(), Numbers(), resultArt(), SaidByHoot(), resultText(), View, FRIENDS (+55 more)

### Community 8 - "Position"
Cohesion: 0.07
Nodes (11): Witness, Exchange, findLapse(), Lapse, LapseFinder, Structure, WarmUp, Position (+3 more)

### Community 9 - "assertthat"
Cohesion: 0.07
Nodes (19): Advice, Alternative, Threat, Evaluated, MoveReview, Fen, San, Score (+11 more)

### Community 10 - "Cause"
Cohesion: 0.06
Nodes (35): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+27 more)

### Community 12 - "Count"
Cohesion: 0.07
Nodes (38): Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen (+30 more)

### Community 13 - "AppContainer.kt"
Cohesion: 0.06
Nodes (9): Storage, StudyStorageTest, Endgame, Goal, DRAW, MATE, QUEEN, TaskTextTest (+1 more)

### Community 14 - "JournalEntry"
Cohesion: 0.06
Nodes (18): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalDao (+10 more)

### Community 15 - "Trap"
Cohesion: 0.07
Nodes (26): Memory, Fresh, Teacher, Thought, Advise, BeenHere, LessonMove, LessonOver (+18 more)

### Community 16 - "CoachWriter"
Cohesion: 0.11
Nodes (5): Standing, BoardMarks, CoachWriter, Remark, TalkWriter

### Community 17 - "ProgressScreen.kt"
Cohesion: 0.08
Nodes (27): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+19 more)

### Community 18 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (29): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+21 more)

### Community 19 - "Side"
Cohesion: 0.06
Nodes (31): Phase, ENDGAME, MIDDLEGAME, OPENING, material(), CastlingRights, Side, BLACK (+23 more)

### Community 20 - "Charts.kt"
Cohesion: 0.05
Nodes (10): column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart(), slotAt() (+2 more)

### Community 21 - "Move"
Cohesion: 0.06
Nodes (16): Move, MoveTree, NotebookTest, lineOf(), LabWindowsTest, Stage, AlmostRight, Checking (+8 more)

### Community 24 - "NamedOpening"
Cohesion: 0.08
Nodes (14): NamedOpening, OpeningNames, positionKey(), OpeningTree, NamedVariation, Variations, Famous, OpeningTreeTest (+6 more)

### Community 25 - "UciEngine"
Cohesion: 0.09
Nodes (24): EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine, main(), playGame() (+16 more)

### Community 26 - "Game"
Cohesion: 0.08
Nodes (15): ComputerOpponent, ComputerDecision, ClaimDraw, Play, Resign, ComputerOpponent, Game, GameMode (+7 more)

### Community 27 - "ProgressViewModel.kt"
Cohesion: 0.09
Nodes (26): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+18 more)

### Community 28 - "Piece"
Cohesion: 0.06
Nodes (28): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+20 more)

### Community 29 - "CoachTest"
Cohesion: 0.12
Nodes (6): CoachTest, FakeEngine, Log, Memory, game(), ReviewTest

### Community 30 - "Square"
Cohesion: 0.14
Nodes (32): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+24 more)

### Community 31 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 32 - "RecordScreen.kt"
Cohesion: 0.11
Nodes (17): RecordActions, Back(), Compared(), KnowledgeCard(), Months(), more(), RatingDialog(), Ratings() (+9 more)

### Community 33 - "Ambush"
Cohesion: 0.09
Nodes (5): Ambush, Ambushes, Entry, AmbushTest, StyledCharacterTest

### Community 34 - "TrainScreen.kt"
Cohesion: 0.11
Nodes (16): TrainActions, item(), NotesScreen(), OpeningsActions, OpeningsScreen(), Page(), Repertoire(), InTheHead() (+8 more)

### Community 35 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (14): TestApplication, ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+6 more)

### Community 36 - "PlayWindowsTest.kt"
Cohesion: 0.10
Nodes (10): ComputerStatus, FAILED, IDLE, THINKING, PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest (+2 more)

### Community 37 - "Analyst"
Cohesion: 0.10
Nodes (19): Analyst, Key, Effort, LIVE, REVIEW, THREAT, PracticeRepository, PracticeState (+11 more)

### Community 38 - ".runTest"
Cohesion: 0.21
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 39 - "Coach"
Cohesion: 0.10
Nodes (9): Coach, Log, CoachState, Failed, Hint, Silent, Talk, Thinking (+1 more)

### Community 40 - ".describe"
Cohesion: 0.12
Nodes (9): change(), Diary, LookBack, Span, MONTH, WEEK, Stretch, startOfDay() (+1 more)

### Community 42 - "Expressions.kt"
Cohesion: 0.10
Nodes (9): hintActs(), opening(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction, reactionTo() (+1 more)

### Community 43 - "LibraryScreen.kt"
Cohesion: 0.10
Nodes (14): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), draggable() (+6 more)

### Community 44 - "PieceType"
Cohesion: 0.09
Nodes (32): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+24 more)

### Community 45 - "GameRecord"
Cohesion: 0.16
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 46 - "UpdateUi.kt"
Cohesion: 0.10
Nodes (9): GameDrop(), mayBeGames(), toIntent(), permissionScreen(), Update(), UpdateActions, UpdateNotice(), UpdateActions (+1 more)

### Community 47 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 48 - "Chessboard"
Cohesion: 0.21
Nodes (4): BoardStyle, Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 49 - ".new"
Cohesion: 0.18
Nodes (12): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`() (+4 more)

### Community 50 - "StudyActions"
Cohesion: 0.09
Nodes (7): buttons(), helpLabel(), StudyActions, StudyHeader(), studyName(), StudyScreen(), NoActions

### Community 51 - "Updater"
Cohesion: 0.14
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 52 - "ChessForgeDatabase"
Cohesion: 0.09
Nodes (3): ChessForgeDatabase, GameDao, GameEntity

### Community 53 - "GameViewModel"
Cohesion: 0.09
Nodes (7): GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 54 - ".parseUci"
Cohesion: 0.16
Nodes (5): MoveTreeTest, StockfishOpponent, StockfishOpponentTest, Fan, FixedEngine

### Community 56 - ".format"
Cohesion: 0.10
Nodes (4): IllegalMoveException, Avoid, Judge, TrapsTest

### Community 57 - "Measure"
Cohesion: 0.06
Nodes (31): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+23 more)

### Community 58 - "Coaching"
Cohesion: 0.10
Nodes (22): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, TwoPlayers, VersusComputer (+14 more)

### Community 59 - "TwinRepository.kt"
Cohesion: 0.14
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 60 - "RecordViewModel"
Cohesion: 0.10
Nodes (5): readFile(), diary(), RecordViewModel, Everything, RecordTest

### Community 61 - "PlayerModel"
Cohesion: 0.13
Nodes (15): Baseline, Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER (+7 more)

### Community 62 - "GameScreen"
Cohesion: 0.20
Nodes (11): GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout, Book, Scrolling (+3 more)

### Community 63 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 65 - "GameUiState"
Cohesion: 0.17
Nodes (25): resultActs(), BrowseControls(), Captured(), ClockFace(), clockText(), drawOffer(), FriendCard(), gameButtons() (+17 more)

### Community 66 - "GameEntity.kt"
Cohesion: 0.09
Nodes (25): beginning(), mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 67 - "CoachPanel.kt"
Cohesion: 0.16
Nodes (22): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+14 more)

### Community 68 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 69 - "WindowsTest"
Cohesion: 0.11
Nodes (3): EndgameWindowsTest, Window, WindowsTest

### Community 70 - "Screens"
Cohesion: 0.15
Nodes (14): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+6 more)

### Community 71 - "TiltedBoardTest.kt"
Cohesion: 0.11
Nodes (3): PrivacyTest, ThemeGalleryTest, TiltedBoardTest

### Community 72 - "TableArtist.kt"
Cohesion: 0.12
Nodes (4): BoardDiagram(), rememberTableArtist(), TableArtist, Standing

### Community 73 - "TipFinder"
Cohesion: 0.17
Nodes (4): findTips(), Tip, TipFinder, StrategyTest

### Community 74 - "StudyRepository"
Cohesion: 0.17
Nodes (4): LessonEntity, StudyDao, StudyRepository, TryEntity

### Community 75 - "BoardGalleryTest.kt"
Cohesion: 0.12
Nodes (3): BoardGalleryTest, Bar, ChartsTest

### Community 76 - "SettingsScreen.kt"
Cohesion: 0.20
Nodes (16): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+8 more)

### Community 77 - ".search"
Cohesion: 0.18
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 79 - "PracticeUi"
Cohesion: 0.13
Nodes (9): buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeUi (+1 more)

### Community 81 - "Measuring.kt"
Cohesion: 0.14
Nodes (15): Estimate, Norm, check(), decisions(), decode(), encode(), fit(), lapses() (+7 more)

### Community 82 - "GameSession"
Cohesion: 0.17
Nodes (5): DrawOffer, GameSession, GameStore, SessionState, Turn

### Community 84 - ".ui"
Cohesion: 0.29
Nodes (3): Seen, reactionTo(), ExpressionsTest

### Community 86 - "BoardArtist"
Cohesion: 0.14
Nodes (3): arrow(), BoardArtist, BoardGeometry

### Community 87 - ".leave"
Cohesion: 0.13
Nodes (7): EditorRoute, EntryActions, LabRoute, NotesActions, Note, NotesActions, EntryActions

### Community 88 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 89 - "NotebookRepository.kt"
Cohesion: 0.16
Nodes (3): NotebookDao, NoteEntity, RepertoireEntity

### Community 90 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 91 - "HomeScreen"
Cohesion: 0.18
Nodes (13): NewTwoPlayerGameRoute, PracticeRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+5 more)

### Community 92 - "MainActivity.kt"
Cohesion: 0.12
Nodes (3): MainActivity, handleShortcut(), Gaze

### Community 93 - "Updates.kt"
Cohesion: 0.12
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 94 - "Reading.kt"
Cohesion: 0.18
Nodes (20): WinChance, isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing() (+12 more)

### Community 95 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 96 - "PracticeEntities.kt"
Cohesion: 0.16
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 98 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 102 - "ChessForgeApplication.kt"
Cohesion: 0.13
Nodes (8): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, UpdaterOwner

### Community 104 - ".read"
Cohesion: 0.21
Nodes (3): captureBefore(), Capture, ReadingTest

### Community 105 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 106 - "ChessForge: assessment and plan"
Cohesion: 0.09
Nodes (23): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 6. AI coaching architecture, 7. Player data model (+15 more)

### Community 107 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 108 - "TiltedView"
Cohesion: 0.22
Nodes (3): BoardView, FlatView, TiltedView

### Community 110 - "README.md"
Cohesion: 0.12
Nodes (14): ChessForge, The knowledge base must always fit the code, Working here, On real devices, Things to try, Build, ChessForge, Knowledge base (+6 more)

### Community 111 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 112 - "ReviewEntities.kt"
Cohesion: 0.20
Nodes (7): FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity, toEntity()

### Community 113 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 114 - "StudyViewModelTest.kt"
Cohesion: 0.32
Nodes (17): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+9 more)

### Community 115 - "ReleaseTest"
Cohesion: 0.17
Nodes (4): objects(), readReleases(), textOrNull(), ReleaseTest

### Community 116 - "BackupTest.kt"
Cohesion: 0.14
Nodes (4): BackupException, Problem, NEWER, UNREADABLE

### Community 119 - "Version"
Cohesion: 0.14
Nodes (9): AndroidInstaller, Installer, Version, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY (+1 more)

### Community 120 - "ReviewRepository"
Cohesion: 0.18
Nodes (4): Example, ReviewRepository, GameDecisions, Verdict

### Community 124 - "StudyKind"
Cohesion: 0.11
Nodes (17): marks(), StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON (+9 more)

### Community 126 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 127 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 130 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 132 - "Appearance.kt"
Cohesion: 0.14
Nodes (15): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, palette(), toBoardStyle() (+7 more)

### Community 133 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 134 - "Habits"
Cohesion: 0.17
Nodes (7): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 135 - "EndgameViewModel.kt"
Cohesion: 0.25
Nodes (3): Thinking, EndgameUi, EndgameViewModel

### Community 136 - "steps"
Cohesion: 0.11
Nodes (18): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+10 more)

### Community 137 - "SettingsRepository"
Cohesion: 0.16
Nodes (3): SettingsRepository, Keys, SettingsViewModel

### Community 138 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 139 - "Settings.kt"
Cohesion: 0.12
Nodes (9): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+1 more)

### Community 140 - "Installer.kt"
Cohesion: 0.15
Nodes (5): InstallAnswer, Confirm, Declined, Failed, InstallReceiver

### Community 142 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 143 - "MistakesActions"
Cohesion: 0.17
Nodes (3): GameRoute, MistakesActions, MistakesActions

### Community 146 - ".`a backup brings everything to another device`"
Cohesion: 0.25
Nodes (3): BackupContents, BackupTest, Device

### Community 148 - "checks.yml"
Cohesion: 0.12
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 150 - "Phrasebook"
Cohesion: 0.24
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 151 - "Look.kt"
Cohesion: 0.22
Nodes (4): choices(), decisionsOf(), Look, lookThrough()

### Community 152 - "GameReview"
Cohesion: 0.22
Nodes (5): GameReview, decodeLines(), movesText(), readable(), overviewActs()

### Community 153 - ".game"
Cohesion: 0.26
Nodes (4): PgnProblem, PgnReader, Node, Reader

### Community 154 - "Style"
Cohesion: 0.13
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 155 - "Challenge"
Cohesion: 0.38
Nodes (3): Challenge, nextChallenge(), ChallengeTest

### Community 156 - "BoardPalette"
Cohesion: 0.18
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 157 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 159 - "ColorTheme"
Cohesion: 0.16
Nodes (12): toColorTheme(), colors(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+4 more)

### Community 160 - "Quality"
Cohesion: 0.18
Nodes (8): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, Company(), asideContent()

### Community 161 - "ComputerLevel"
Cohesion: 0.14
Nodes (13): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+5 more)

### Community 162 - "NewGameViewModel.kt"
Cohesion: 0.24
Nodes (9): beatenStyles(), Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), NewGameState (+1 more)

### Community 163 - "EnginePanel"
Cohesion: 0.29
Nodes (9): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+1 more)

### Community 166 - "PgnGame"
Cohesion: 0.28
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 168 - "Leanings.kt"
Cohesion: 0.40
Nodes (9): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+1 more)

### Community 169 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 170 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 171 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 172 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 176 - "Played"
Cohesion: 0.36
Nodes (4): played(), suggestLevel(), Played, LevelTest

### Community 188 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 189 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 190 - "EndgameStage"
Cohesion: 0.25
Nodes (9): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+1 more)

### Community 197 - "LabPanel"
Cohesion: 0.29
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 198 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 204 - "LabUi"
Cohesion: 0.57
Nodes (5): LabHeader(), LabMenu(), LabScreen(), title(), LabUi

### Community 205 - "passages"
Cohesion: 0.33
Nodes (7): Origin, ENGINE, GAME, OWN, Passage, passages(), Token

### Community 207 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 208 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 212 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 213 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, LEARN, PLAY, PRACTISE, REVISE, SOLVE

### Community 216 - "PieceStyle"
Cohesion: 0.40
Nodes (5): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON

### Community 218 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 219 - "LabSource"
Cohesion: 0.40
Nodes (4): LabSource, Played, Saved, Setup

### Community 221 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 222 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 223 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 224 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 227 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

### Community 228 - "StudyState"
Cohesion: 0.67
Nodes (3): StudyState, Loading, Ready

## Knowledge Gaps
- **592 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+587 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1248 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **208 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `GamePanels.kt`, `Chessboard.kt`, `NewGameScreen.kt`, `EngineLine`, `StudyViewModel.kt`, `LabViewModel.kt`, `Step`, `Position`, `assertthat`, `AppContainer.kt`, `Trap`, `CoachWriter`, `ChessForgeApp.kt`, `Side`, `AppTest.kt`, `NamedOpening`, `UciEngine`, `Game`, `Piece`, `Square`, `Ambush`, `Analyst`, `.runTest`, `Coach`, `PieceType`, `GameRecord`, `Chessboard`, `.new`, `StudyActions`, `GameViewModel`, `.parseUci`, `.format`, `TwinRepository.kt`, `GameUiState`, `GameEntity.kt`, `CoachPanel.kt`, `WindowsTest`, `Screens`, `TiltedBoardTest.kt`, `TipFinder`, `BoardGalleryTest.kt`, `.search`, `PracticeUi`, `Measuring.kt`, `GameSession`, `BoardInput`, `NotebookRepository.kt`, `EndgameActions`, `Reading.kt`, `LabViewModel`, `.read`, `StudyViewModelTest.kt`, `BackupTest.kt`, `.parse`, `ReviewRepository`, `StudyKind`, `Habits`, `EndgameViewModel.kt`, `OwnMarks.kt`, `Look.kt`, `.game`, `EnginePanel`, `PgnGame`, `PuzzleScore.kt`, `.lapse`, `Twin`, `reactionTo`, `StudyWindowsTest.kt`, `.write`, `.of`, `LabPanel`, `BundledEngineTest.kt`, `LabUi`, `passages`, `LabSource`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _592 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07320374015748031 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `GamePanels.kt`, `Chessboard.kt`, `NewGameScreen.kt`, `EngineLine`, `StudyViewModel.kt`, `LabViewModel.kt`, `Step`, `assertthat`, `AppContainer.kt`, `JournalEntry`, `Trap`, `CoachWriter`, `ChessForgeApp.kt`, `Side`, `Move`, `AppTest.kt`, `NamedOpening`, `UciEngine`, `Game`, `Piece`, `CoachTest`, `Square`, `Ambush`, `ScreensTest.kt`, `Analyst`, `.runTest`, `PieceType`, `RetoldTest.kt`, `Chessboard`, `.new`, `ChessForgeDatabase`, `.format`, `GameUiState`, `GameEntity.kt`, `CoachPanel.kt`, `Screens`, `TiltedBoardTest.kt`, `TableArtist.kt`, `TipFinder`, `SettingsScreen.kt`, `.search`, `PracticeUi`, `BoardInput`, `.parse`, `CoachWriterTest`, `StudyViewModelTest.kt`, `BackupTest.kt`, `.parse`, `StudyKind`, `TestGames`, `Habits`, `.of`, `StockfishIntegrationTest`, `Look.kt`, `.game`, `EnginePanel`, `PgnGame`, `.lapse`, `Twin`, `.write`, `PerftTest`, `.of`, `BundledEngineTest.kt`, `LabUi`, `JournalTest.kt`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **Should `Chessboard.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.03168498168498168 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `GamePanels.kt`, `Chessboard.kt`, `NewGameScreen.kt`, `EngineLine`, `StudyViewModel.kt`, `LabViewModel.kt`, `Step`, `Position`, `assertthat`, `AppContainer.kt`, `Trap`, `CoachWriter`, `ChessForgeApp.kt`, `Charts.kt`, `Move`, `AppTest.kt`, `NamedOpening`, `UciEngine`, `Game`, `Piece`, `CoachTest`, `Square`, `Ambush`, `ScreensTest.kt`, `PlayWindowsTest.kt`, `Analyst`, `.runTest`, `Coach`, `LabActions`, `Expressions.kt`, `LibraryScreen.kt`, `PieceType`, `GameRecord`, `Chessboard`, `.new`, `ChessForgeDatabase`, `.format`, `Coaching`, `GameScreen`, `GameUiState`, `GameEntity.kt`, `CoachPanel.kt`, `TiltedBoardTest.kt`, `TableArtist.kt`, `TipFinder`, `BoardGalleryTest.kt`, `SettingsScreen.kt`, `PracticeUi`, `Measuring.kt`, `GameSession`, `BoardInput`, `.ui`, `PracticeViewModelTest`, `BoardArtist`, `.parse`, `NotebookRepository.kt`, `Reading.kt`, `BuildHostEngine`, `.read`, `TiltedView`, `BackupTest.kt`, `LabViewModelTest`, `TeacherTest`, `Look.kt`, `GameReview`, `Quality`, `PgnGame`, `.import`, `TeachingStorageTest.kt`, `LabUi`, `JournalTest.kt`, `boardView`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Should `NewGameScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.057711950970377936 - nodes in this community are weakly interconnected._