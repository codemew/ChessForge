# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 374 files · ~333,549 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 107 file(s) not represented in the graph (top: .xml 89, .ttf 5, .tsv 4)

## Summary
- 6113 nodes · 20053 edges · 353 communities (151 shown, 202 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1056 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `235fcd57`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Game
- AppTest.kt
- ProgressScreen.kt
- Move
- Square
- AppContainer.kt
- Quiet
- .parse
- Measure
- PracticeViewModel.kt
- MoveReview
- Cause
- NoActions
- Lesson
- Step
- assertthat
- ImportViewModel.kt
- ReviewRepository
- Count
- ChessForgeApp.kt
- Art
- Charts.kt
- ProgressActions
- Piece
- CoachCard.kt
- StudyActions
- AppTest
- ProgressViewModel.kt
- Storage
- Side
- Chessboard.kt
- LabActions
- JournalEntry
- Chessboard
- StudyViewModel.kt
- OpeningGuide
- GameFiles.kt
- Cue
- LabViewModel.kt
- Settings.kt
- SettingsScreen.kt
- Coach
- .describe
- Expressions.kt
- GameViewModel
- .parse
- CoachWriter
- Benchmarks.kt
- Strategy
- PlayWindowsTest.kt
- Advice
- .new
- RecordActions
- BoardStyle
- .runTest
- RetoldTest.kt
- Installer.kt
- TwinRepository.kt
- StudyRepository
- GameRecord
- Updater
- ChessForgeTheme
- Deed
- PositionTest
- UpdaterTest
- RecordViewModel
- CoachTest
- GameUiState
- HootArtist
- Screens
- .leave
- TrainActions
- Panels.kt
- .parseUci
- Rig
- ColorThemesTest
- GameSession
- NotebookRepository
- HomeScreen
- JournalRepository
- ScreensTest
- BoardArtist
- Mood
- Openings
- EndgameActions
- MainActivity.kt
- PracticeEntities.kt
- .ui
- .search
- TiltedView
- TeachingRepository.kt
- Trait
- CoachPanel.kt
- Version
- OwnOpenings
- .parse
- PlayerModelTest
- sample_people.py
- .load
- ChessForgeApplication.kt
- Updater.kt
- OpeningsViewModel.kt
- .read
- LabViewModelTest
- steps
- Remark
- README.md
- TeacherTest
- GameScreen
- EndgameViewModelTest
- knowledge.yml
- release.yml
- PiecePainter.kt
- UciEngine
- UciMessage
- steps
- WindowsTest
- MistakesScreen
- ProcessLauncher
- Meaning
- LibraryScreen.kt
- BoardColors
- EndReason
- Experience
- UpdateUi.kt
- StyledCharacterTest
- .`a backup brings everything to another device`
- TwinState
- StockfishIntegrationTest
- Company.kt
- OwnMarks.kt
- TalkWriterTest
- Trap
- Phrasebook
- EndgameViewModel
- Challenge
- BoardMarks
- PersistenceTest.kt
- Ground
- GameDrop.kt
- Updates.kt
- UpdateJob.kt
- ReviewTest
- ComputerLevel
- Style
- sharingstarted
- GameText.kt
- checks.yml
- TestGames
- Haul
- TwinStorageTest
- Studied
- ProfileTest
- Opponent
- steps
- Coaching
- OpeningsActions
- GameLayout
- PuzzleScore.kt
- Question
- main
- ChessForge: assessment and plan
- StudyWindowsTest.kt
- NewGameTest
- .layout
- Ambush
- findTips
- .load
- OpeningsTest
- .game
- EndgameWindowsTest.kt
- .`pictures of the boards`
- .draw
- UpdatesTest
- Milestone
- HomeViewModel.kt
- .continueReview
- PerftTest
- .tasks
- .traits
- The player model
- Roadmap
- EndgameStage
- .of
- TrapsTest
- EndgameScreen
- BundledEngineTest.kt
- Hinges.kt
- NewGameViewModel.kt
- Character
- TaskTextTest.kt
- include
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- UpdateActions
- PrivacyTest.kt
- JournalThemesTest
- Persona
- Arrival
- Temper
- ComputerStatus
- Goal
- Reason
- Question
- AmbushStage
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
- `Repeating the measurement` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `The idea` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt

## Import Cycles
- None detected.

## Communities (353 total, 202 thin omitted)

### Community 0 - "Game"
Cohesion: 0.04
Nodes (39): PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength, Full (+31 more)

### Community 1 - "AppTest.kt"
Cohesion: 0.03
Nodes (3): ThemeGalleryTest, ChartsTest, HootAliveTest

### Community 2 - "ProgressScreen.kt"
Cohesion: 0.07
Nodes (15): EditorScreen(), Palette(), PaletteTile(), item(), LicencesScreen(), BoardTouch, forge(), ForgeBackground() (+7 more)

### Community 3 - "Move"
Cohesion: 0.04
Nodes (33): captured(), Exchange, Structure, IllegalMoveException, Move, MoveTree, Branch, Position (+25 more)

### Community 4 - "Square"
Cohesion: 0.05
Nodes (60): Witness, findLapse(), Lapse, LapseFinder, between(), beyond(), checks(), discovery() (+52 more)

### Community 5 - "AppContainer.kt"
Cohesion: 0.04
Nodes (13): BackupException, Problem, NEWER, UNREADABLE, JournalTest, NotebookTest, StudyStorageTest, TeachingStorageTest (+5 more)

### Community 6 - "Quiet"
Cohesion: 0.07
Nodes (55): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Found(), ImportScreen(), problem() (+47 more)

### Community 7 - ".parse"
Cohesion: 0.06
Nodes (35): GroundTest, main(), Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION (+27 more)

### Community 8 - "Measure"
Cohesion: 0.04
Nodes (60): CountRow, Baseline, Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT (+52 more)

### Community 9 - "PracticeViewModel.kt"
Cohesion: 0.06
Nodes (22): buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState (+14 more)

### Community 10 - "MoveReview"
Cohesion: 0.06
Nodes (50): captureBefore(), Phase, ENDGAME, MIDDLEGAME, OPENING, Quality, BEST, BLUNDER (+42 more)

### Community 11 - "Cause"
Cohesion: 0.06
Nodes (38): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+30 more)

### Community 13 - "Lesson"
Cohesion: 0.06
Nodes (43): AcademyActions, Academy, Course, Lesson, readCourse(), endsInMate(), trapCourse(), trapLesson() (+35 more)

### Community 14 - "Step"
Cohesion: 0.05
Nodes (45): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+37 more)

### Community 15 - "assertthat"
Cohesion: 0.06
Nodes (7): Random, Fen, San, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`(), EndgamesTest

### Community 16 - "ImportViewModel.kt"
Cohesion: 0.05
Nodes (11): PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine (+3 more)

### Community 17 - "ReviewRepository"
Cohesion: 0.08
Nodes (16): ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+8 more)

### Community 18 - "Count"
Cohesion: 0.07
Nodes (33): Problems, Entry, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown (+25 more)

### Community 19 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (29): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+21 more)

### Community 20 - "Art"
Cohesion: 0.03
Nodes (48): resultArt(), View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS (+40 more)

### Community 21 - "Charts.kt"
Cohesion: 0.06
Nodes (11): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+3 more)

### Community 22 - "ProgressActions"
Cohesion: 0.08
Nodes (25): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+17 more)

### Community 23 - "Piece"
Cohesion: 0.07
Nodes (20): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+12 more)

### Community 24 - "CoachCard.kt"
Cohesion: 0.07
Nodes (17): Confetti(), isCalm(), Paper, ProgressLine(), Stars(), isTested(), rememberSpeech(), Speech (+9 more)

### Community 25 - "StudyActions"
Cohesion: 0.07
Nodes (26): buttons(), helpLabel(), marks(), StudyActions, StudyHeader(), studyName(), StudyScreen(), StudyState (+18 more)

### Community 27 - "ProgressViewModel.kt"
Cohesion: 0.08
Nodes (26): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+18 more)

### Community 28 - "Storage"
Cohesion: 0.07
Nodes (7): ChessForgeDatabase, GameDao, GameEntity, GameRepository, played(), Storage, StorageQueue

### Community 29 - "Side"
Cohesion: 0.07
Nodes (20): material(), CastlingRights, Side, BLACK, WHITE, TerminalState, Checkmate, InsufficientMaterial (+12 more)

### Community 31 - "LabActions"
Cohesion: 0.07
Nodes (6): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), NoActions

### Community 32 - "JournalEntry"
Cohesion: 0.07
Nodes (14): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+6 more)

### Community 33 - "Chessboard"
Cohesion: 0.08
Nodes (10): BoardDiagram(), boardView(), Chessboard(), pieceName(), PromotionPicker(), SquareNode(), SquareNodes(), rememberTableArtist() (+2 more)

### Community 34 - "StudyViewModel.kt"
Cohesion: 0.07
Nodes (30): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Sight, Blind (+22 more)

### Community 35 - "OpeningGuide"
Cohesion: 0.10
Nodes (19): Memory, Fresh, Teacher, Thought, Advise, LessonMove, LessonOver, Moment (+11 more)

### Community 37 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 38 - "LabViewModel.kt"
Cohesion: 0.09
Nodes (13): Tally, EngineUi, LabPanel, ENGINE, MOVES, OPENING, LabSource, Played (+5 more)

### Community 39 - "Settings.kt"
Cohesion: 0.06
Nodes (17): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+9 more)

### Community 40 - "SettingsScreen.kt"
Cohesion: 0.12
Nodes (23): Settings, ThemeMode, DARK, LIGHT, SYSTEM, BoardSection(), Cell(), Choices() (+15 more)

### Community 41 - "Coach"
Cohesion: 0.09
Nodes (10): Coach, ComputerOpponent, Log, CoachState, Failed, Hint, Silent, Talk (+2 more)

### Community 42 - ".describe"
Cohesion: 0.11
Nodes (9): change(), Diary, LookBack, Span, MONTH, WEEK, Stretch, LookBackTest (+1 more)

### Community 43 - "Expressions.kt"
Cohesion: 0.09
Nodes (11): hintActs(), opening(), overviewActs(), resultActs(), toOwnMove(), toTheirMove(), whileWaiting(), react() (+3 more)

### Community 44 - "GameViewModel"
Cohesion: 0.08
Nodes (7): GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 45 - ".parse"
Cohesion: 0.12
Nodes (3): BoardFactsTest, FenException, NotationTest

### Community 47 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 48 - "Strategy"
Cohesion: 0.07
Nodes (27): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+19 more)

### Community 49 - "PlayWindowsTest.kt"
Cohesion: 0.12
Nodes (13): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS, TimeControl, PlayWindowsTest, WindowsCoachTest (+5 more)

### Community 50 - "Advice"
Cohesion: 0.15
Nodes (5): Advice, Alternative, Threat, BeenHere, CoachWriterTest

### Community 51 - ".new"
Cohesion: 0.15
Nodes (13): beginning(), mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+5 more)

### Community 52 - "RecordActions"
Cohesion: 0.11
Nodes (15): RecordActions, Rating, Back(), Months(), more(), RatingDialog(), Ratings(), RecordActions (+7 more)

### Community 53 - "BoardStyle"
Cohesion: 0.09
Nodes (27): palette(), toBoardStyle(), toColorTheme(), toDetail(), toMoveNotation(), toPieceSet(), BoardPalette, BoardStyle (+19 more)

### Community 54 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 55 - "RetoldTest.kt"
Cohesion: 0.11
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 56 - "Installer.kt"
Cohesion: 0.09
Nodes (13): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+5 more)

### Community 57 - "TwinRepository.kt"
Cohesion: 0.14
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 58 - "StudyRepository"
Cohesion: 0.14
Nodes (9): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Confidence, CERTAIN, FAIRLY (+1 more)

### Community 59 - "GameRecord"
Cohesion: 0.18
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 60 - "Updater"
Cohesion: 0.15
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 62 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 65 - "RecordViewModel"
Cohesion: 0.10
Nodes (5): readBlocks(), diary(), RecordViewModel, Everything, RecordTest

### Community 66 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 67 - "GameUiState"
Cohesion: 0.18
Nodes (23): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), GameHeader(), MoveCell() (+15 more)

### Community 68 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 69 - "Screens"
Cohesion: 0.16
Nodes (15): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+7 more)

### Community 70 - ".leave"
Cohesion: 0.11
Nodes (7): EditorRoute, EntryActions, LabRoute, NotesActions, Note, NotesActions, EntryActions

### Community 71 - "TrainActions"
Cohesion: 0.13
Nodes (10): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+2 more)

### Community 72 - "Panels.kt"
Cohesion: 0.15
Nodes (20): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin (+12 more)

### Community 73 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 76 - "GameSession"
Cohesion: 0.17
Nodes (5): DrawOffer, GameSession, GameStore, SessionState, Turn

### Community 77 - "NotebookRepository"
Cohesion: 0.17
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 78 - "HomeScreen"
Cohesion: 0.18
Nodes (13): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+5 more)

### Community 79 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 80 - "ScreensTest"
Cohesion: 0.10
Nodes (9): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 81 - "BoardArtist"
Cohesion: 0.14
Nodes (3): arrow(), BoardArtist, BoardGeometry

### Community 82 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 83 - "Openings"
Cohesion: 0.18
Nodes (7): NamedOpening, OpeningNames, positionKey(), Openings, Continuation, OpeningTree, OpeningTreeTest

### Community 84 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 86 - "PracticeEntities.kt"
Cohesion: 0.17
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 88 - ".search"
Cohesion: 0.22
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 89 - "TiltedView"
Cohesion: 0.21
Nodes (3): BoardView, FlatView, TiltedView

### Community 90 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 91 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 92 - "CoachPanel.kt"
Cohesion: 0.23
Nodes (17): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+9 more)

### Community 93 - "Version"
Cohesion: 0.16
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 94 - "OwnOpenings"
Cohesion: 0.18
Nodes (7): NamedVariation, Variations, Famous, OwnOpenings, OwnOpeningsTest, Lore, Noticed

### Community 97 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 99 - "ChessForgeApplication.kt"
Cohesion: 0.16
Nodes (4): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdaterOwner

### Community 100 - "Updater.kt"
Cohesion: 0.12
Nodes (6): UpdateMode, AUTOMATIC, OFF, TELL, Surroundings, FakeDevice

### Community 101 - "OpeningsViewModel.kt"
Cohesion: 0.17
Nodes (5): RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel, EvidenceViewModel

### Community 104 - "steps"
Cohesion: 0.12
Nodes (20): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+12 more)

### Community 105 - "Remark"
Cohesion: 0.27
Nodes (3): Remark, Puns, TalkWriter

### Community 106 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Working here, Build, ChessForge, Knowledge base, Layout, Licences (+4 more)

### Community 108 - "GameScreen"
Cohesion: 0.36
Nodes (4): GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 110 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 111 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 112 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 113 - "UciEngine"
Cohesion: 0.20
Nodes (5): EngineSettings, UciEngine, main(), review(), BundledStockfish

### Community 114 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 115 - "steps"
Cohesion: 0.11
Nodes (18): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+10 more)

### Community 117 - "MistakesScreen"
Cohesion: 0.19
Nodes (5): PracticeRoute, MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 118 - "ProcessLauncher"
Cohesion: 0.19
Nodes (5): TestApplication, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport

### Community 119 - "Meaning"
Cohesion: 0.18
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 120 - "LibraryScreen.kt"
Cohesion: 0.23
Nodes (7): GameSummary, draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished()

### Community 121 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 122 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 123 - "Experience"
Cohesion: 0.21
Nodes (9): Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), suggestLevel(), Played (+1 more)

### Community 124 - "UpdateUi.kt"
Cohesion: 0.23
Nodes (6): permissionScreen(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateSettings()

### Community 126 - ".`a backup brings everything to another device`"
Cohesion: 0.25
Nodes (3): BackupContents, BackupTest, Device

### Community 129 - "Company.kt"
Cohesion: 0.27
Nodes (4): Company(), reactionTo(), CompanyTest, asideContent()

### Community 132 - "Trap"
Cohesion: 0.25
Nodes (5): TrapAvoided, readTraps(), Trap, Traps, TrapStage

### Community 133 - "Phrasebook"
Cohesion: 0.24
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 135 - "Challenge"
Cohesion: 0.38
Nodes (3): Challenge, nextChallenge(), ChallengeTest

### Community 136 - "BoardMarks"
Cohesion: 0.17
Nodes (6): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN

### Community 137 - "PersistenceTest.kt"
Cohesion: 0.30
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 138 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 139 - "GameDrop.kt"
Cohesion: 0.19
Nodes (3): GameDrop(), mayBeGames(), toIntent()

### Community 143 - "ComputerLevel"
Cohesion: 0.14
Nodes (13): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+5 more)

### Community 144 - "Style"
Cohesion: 0.14
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 145 - "sharingstarted"
Cohesion: 0.21
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 146 - "GameText.kt"
Cohesion: 0.30
Nodes (12): drawOffer(), notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+4 more)

### Community 147 - "checks.yml"
Cohesion: 0.14
Nodes (13): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+5 more)

### Community 149 - "Haul"
Cohesion: 0.23
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 151 - "Studied"
Cohesion: 0.31
Nodes (9): dueLessons(), Studied, AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage() (+1 more)

### Community 153 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 154 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 155 - "Coaching"
Cohesion: 0.21
Nodes (6): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF

### Community 157 - "GameLayout"
Cohesion: 0.36
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 158 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 159 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 160 - "main"
Cohesion: 0.21
Nodes (3): RepertoireTest, main(), Tally

### Community 161 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 165 - "Ambush"
Cohesion: 0.27
Nodes (3): Ambush, Ambushes, Entry

### Community 174 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 175 - "HomeViewModel.kt"
Cohesion: 0.29
Nodes (3): Ready, HomeViewModel, Score

### Community 176 - ".continueReview"
Cohesion: 0.22
Nodes (4): Work, Failed, None, Running

### Community 180 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 181 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 182 - "EndgameStage"
Cohesion: 0.25
Nodes (9): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+1 more)

### Community 187 - "EndgameScreen"
Cohesion: 0.43
Nodes (5): buttons(), cardContent(), EndgameScreen(), goalText(), EndgameUi

### Community 191 - "NewGameViewModel.kt"
Cohesion: 0.52
Nodes (3): beatenStyles(), NewGameState, NewGameViewModel

### Community 192 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 194 - "include"
Cohesion: 0.29
Nodes (7): folders, part, task, include, fail-fast, matrix, strategy

### Community 196 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 197 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 203 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 204 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 205 - "ComputerStatus"
Cohesion: 0.50
Nodes (4): ComputerStatus, FAILED, IDLE, THINKING

### Community 206 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 207 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 208 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 209 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 210 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 212 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **592 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+587 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1243 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **202 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `Game`, `AppTest.kt`, `ProgressScreen.kt`, `Move`, `Square`, `AppContainer.kt`, `Quiet`, `.parse`, `PracticeViewModel.kt`, `MoveReview`, `Step`, `assertthat`, `ImportViewModel.kt`, `ChessForgeApp.kt`, `Charts.kt`, `Piece`, `Storage`, `Chessboard.kt`, `LabActions`, `Chessboard`, `StudyViewModel.kt`, `OpeningGuide`, `GameFiles.kt`, `LabViewModel.kt`, `SettingsScreen.kt`, `Coach`, `Expressions.kt`, `.parse`, `CoachWriter`, `PlayWindowsTest.kt`, `.new`, `.runTest`, `ChessForgeTheme`, `CoachTest`, `GameUiState`, `Panels.kt`, `GameSession`, `NotebookRepository`, `BoardArtist`, `.ui`, `TiltedView`, `CoachPanel.kt`, `OwnOpenings`, `OpeningsViewModel.kt`, `.read`, `LabViewModelTest`, `Remark`, `TeacherTest`, `GameScreen`, `LibraryScreen.kt`, `EndReason`, `Trap`, `BoardMarks`, `PersistenceTest.kt`, `GameText.kt`, `main`, `Ambush`, `findTips`, `SideChoice`?**
  _High betweenness centrality (0.126) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _592 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.039272030651340994 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `Game`, `AppTest.kt`, `ProgressScreen.kt`, `Square`, `AppContainer.kt`, `Quiet`, `.parse`, `PracticeViewModel.kt`, `MoveReview`, `NoActions`, `Step`, `assertthat`, `ImportViewModel.kt`, `ChessForgeApp.kt`, `Piece`, `StudyActions`, `Side`, `Chessboard.kt`, `LabActions`, `Chessboard`, `StudyViewModel.kt`, `OpeningGuide`, `GameFiles.kt`, `LabViewModel.kt`, `Coach`, `GameViewModel`, `CoachWriter`, `Advice`, `.new`, `TwinRepository.kt`, `GameUiState`, `Panels.kt`, `.parseUci`, `GameSession`, `NotebookRepository`, `Openings`, `EndgameActions`, `OwnOpenings`, `.load`, `OpeningsViewModel.kt`, `Company.kt`, `OwnMarks.kt`, `Trap`, `EndgameViewModel`, `BoardMarks`, `PersistenceTest.kt`, `OpeningsActions`, `PuzzleScore.kt`, `StudyWindowsTest.kt`, `Ambush`, `findTips`, `EndgameWindowsTest.kt`, `EndgameScreen`, `BundledEngineTest.kt`?**
  _High betweenness centrality (0.104) - this node is a cross-community bridge._
- **Should `AppTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0317732932589094 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `Game`, `AppTest.kt`, `ProgressScreen.kt`, `Square`, `AppContainer.kt`, `.parse`, `PracticeViewModel.kt`, `MoveReview`, `Cause`, `Step`, `assertthat`, `ImportViewModel.kt`, `ChessForgeApp.kt`, `Piece`, `Storage`, `Side`, `Chessboard.kt`, `JournalEntry`, `Chessboard`, `StudyViewModel.kt`, `OpeningGuide`, `GameFiles.kt`, `LabViewModel.kt`, `SettingsScreen.kt`, `.parse`, `CoachWriter`, `Advice`, `.new`, `RetoldTest.kt`, `ChessForgeTheme`, `CoachTest`, `GameUiState`, `Panels.kt`, `JournalRepository`, `Openings`, `OwnOpenings`, `.load`, `LibraryScreen.kt`, `StyledCharacterTest`, `StockfishIntegrationTest`, `Trap`, `ReviewTest`, `TestGames`, `Ambush`, `findTips`, `TrapsTest`, `BundledEngineTest.kt`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Should `ProgressScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06993464052287582 - nodes in this community are weakly interconnected._