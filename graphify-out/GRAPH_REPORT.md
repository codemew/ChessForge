# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 401 files · ~354,923 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6699 nodes · 21790 edges · 398 communities (148 shown, 250 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1135 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `16ec75c7`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- ChessForgeApp.kt
- UciEngine
- Lesson
- Count
- NoActions
- Charts.kt
- StudyViewModelTest.kt
- Move
- Quiet
- PracticeViewModel.kt
- Measure
- assertthat
- Position
- GameViewModel
- Coaching
- Outcome
- Art
- EngineLine
- Game
- Components.kt
- ProgressViewModel.kt
- getvalue
- CoachCard.kt
- Side
- ReviewRepository
- Style
- AppTest
- ProgressActions
- sounds.py
- AppContainer.kt
- ChessEngine
- Ambush
- Cause
- Storage
- Chessboard.kt
- LabUi
- Expressions.kt
- EndgameViewModel
- PieceType
- Coach
- Cue
- Reminders.kt
- NewGameScreen.kt
- TwinRepository.kt
- Square
- Updater
- SettingsScreen.kt
- Piece
- CoachWriter
- Benchmarks.kt
- Sound
- planToday
- BoardGeometry
- UpdateUi.kt
- .runTest
- Step
- BoardStyle
- Take
- RemindersTest.kt
- GameUiState
- GameRecord
- RecordViewModel
- Academy.kt
- Installer.kt
- UpdaterTest
- ChessForgeTheme
- ScreensTest
- Deed
- PositionTest
- StudyRepository
- CoachTest
- GameEntity.kt
- LabViewModel
- StudyKind
- .parseUci
- Fen
- TipFinder
- Look
- Rig
- Call
- SoundsInAppTest.kt
- BoardInput
- PracticeRepository
- SoundPlayer.kt
- UpdatesTest.kt
- HomeScreen
- ColorThemesTest
- NotebookRepository
- .new
- JournalRepository
- StudyActions
- Updates.kt
- RetoldTest.kt
- Reading.kt
- Strategy
- GameActions
- MoveSoundTest.kt
- CoachWriterTest
- Mood
- EndgameActions
- Panels.kt
- .ui
- Version
- Capture
- LibraryScreen.kt
- Chessboard
- BuildHostEngine
- EntryKind
- ReviewEntities.kt
- GameSoundsTest.kt
- Trait
- GameScreen
- steps
- GameFiles.kt
- MainActivity.kt
- RemindersInAppTest.kt
- .read
- TeachingRepository.kt
- PlayerModelTest
- NamedOpening
- ChessForgeApplication.kt
- README.md
- MoveReview
- steps
- LabViewModelTest
- checks.yml
- TestGames
- Phrasebook
- CoachWriter.kt
- UciMessage
- HootArtist
- knowledge.yml
- release.yml
- JournalEntry
- PiecePainter.kt
- NewGameTest.kt
- HootAliveTest.kt
- TeacherTest
- Twin
- .play
- sample_people.py
- Meaning
- .parse
- ImportViewModel.kt
- BoardColors
- SoundPlayer
- SoundPlayerTest
- WindowsTest
- LabWindowsTest
- StudySoundsTest.kt
- solve
- OwnMarks.kt
- TalkWriterTest
- OpeningsViewModel.kt
- TwinState
- .`a backup brings everything to another device`
- BoardMarks
- ReviewTest
- .game
- Measuring.kt
- reactionTo
- .end
- Hinge
- BoardFactsTest
- .parse
- PersistenceTest.kt
- TwinStorageTest
- Leanings.kt
- ProfileTest
- GameText.kt
- Opponent
- steps
- ComponentSoundsTest.kt
- .leave
- PlayWindowsTest.kt
- UpdateJob.kt
- OpeningsTest
- StudyWindowsTest.kt
- .layout
- Portrait.kt
- .read
- ChessForge: assessment and plan
- Stage
- EndgameWindowsTest.kt
- StorytellerTest
- WithSounds
- JournalActions
- OpeningsActions
- .draw
- GameReview
- .lapse
- Milestone
- AcademyScreen
- .reached
- Mood.kt
- VoiceTest
- JournalTheme
- PerftTest
- .tasks
- VariationsTest
- Situation
- .traits
- The player model
- ColorTheme
- TiltedBoardTest
- Quality
- WarmUpTest
- .import
- TrapsTest
- include
- LabPanel
- ChessForge
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- CoachDetail
- NotebookTest
- JournalThemesTest
- .weights
- .game
- PieceStyle
- Persona
- Temper
- Question
- LabDialog
- murmur
- row

## God Nodes (most connected - your core abstractions)
1. `Move` - 296 edges
2. `Position` - 277 edges
3. `Side` - 260 edges
4. `Square` - 182 edges
5. `Game` - 160 edges
6. `GameMode` - 99 edges
7. `Art` - 91 edges
8. `Quiet()` - 90 edges
9. `EngineLine` - 87 edges
10. `ComputerLevel` - 87 edges

## Surprising Connections (you probably didn't know these)
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt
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

## Communities (398 total, 250 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.06
Nodes (25): EditorScreen(), Palette(), PaletteTile(), drawOffer(), item(), Finished(), LicencesScreen(), buttons() (+17 more)

### Community 1 - "ChessForgeApp.kt"
Cohesion: 0.03
Nodes (52): AppContainer, Past, rememberSaveEverything(), actions(), UpdateActions, AmbushesRoute, BottomTabs(), ChessForgeApp() (+44 more)

### Community 2 - "UciEngine"
Cohesion: 0.05
Nodes (33): SearchLimits, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, UciEngine, StockfishIntegrationTest, UciEngineTest (+25 more)

### Community 3 - "Lesson"
Cohesion: 0.04
Nodes (57): AcademyActions, GameSummary, Academy, Course, Lesson, Level, ADVANCED, BEGINNER (+49 more)

### Community 4 - "Count"
Cohesion: 0.05
Nodes (44): Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen (+36 more)

### Community 5 - "NoActions"
Cohesion: 0.03
Nodes (3): GameActions, AmbushCardTest, NoActions

### Community 6 - "Charts.kt"
Cohesion: 0.04
Nodes (21): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+13 more)

### Community 7 - "StudyViewModelTest.kt"
Cohesion: 0.06
Nodes (16): BackupContents, BackupException, Problem, NEWER, UNREADABLE, JournalTest, StudyStorageTest, TeachingStorageTest (+8 more)

### Community 8 - "Move"
Cohesion: 0.05
Nodes (16): DeedTest, IllegalMoveException, Move, MoveTree, Pgn, Branch, positionKey(), Continuation (+8 more)

### Community 9 - "Quiet"
Cohesion: 0.06
Nodes (39): RecordActions, TrainActions, Rating, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire() (+31 more)

### Community 10 - "PracticeViewModel.kt"
Cohesion: 0.06
Nodes (22): hintActs(), buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState (+14 more)

### Community 11 - "Measure"
Cohesion: 0.04
Nodes (53): CountRow, Baseline, Estimate, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS (+45 more)

### Community 12 - "assertthat"
Cohesion: 0.05
Nodes (18): Random, San, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4 (+10 more)

### Community 13 - "Position"
Cohesion: 0.07
Nodes (9): Witness, Exchange, findLapse(), LapseFinder, Structure, WarmUp, Position, pressure() (+1 more)

### Community 14 - "GameViewModel"
Cohesion: 0.05
Nodes (15): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, SessionState, Turn (+7 more)

### Community 15 - "Coaching"
Cohesion: 0.07
Nodes (34): Warning, Memory, Fresh, Teacher, Thought, Advise, BeenHere, LessonMove (+26 more)

### Community 16 - "Outcome"
Cohesion: 0.07
Nodes (24): Today, Attempt, Exercise, Mastery, LEARNING, MASTERED, NEW, RELIABLE (+16 more)

### Community 17 - "Art"
Cohesion: 0.04
Nodes (57): Fallen(), GameOver(), Numbers(), resultArt(), SaidByHoot(), View, FRIENDS, OPPONENTS (+49 more)

### Community 18 - "EngineLine"
Cohesion: 0.08
Nodes (19): Threat, captureBefore(), WinChance, Evaluated, EngineException, EngineLine, EngineStrength, Full (+11 more)

### Community 19 - "Game"
Cohesion: 0.07
Nodes (21): ComputerOpponent, ComputerDecision, ClaimDraw, Play, Resign, ComputerOpponent, StockfishOpponent, Game (+13 more)

### Community 20 - "Components.kt"
Cohesion: 0.07
Nodes (23): Strength(), Welcome(), EntryCard(), EntryScreen(), JournalScreen(), Page(), Themes(), Reviewing() (+15 more)

### Community 21 - "ProgressViewModel.kt"
Cohesion: 0.05
Nodes (17): SettingsRepository, Keys, SoundMode, ALL, GAME, OFF, LibraryState, Loading (+9 more)

### Community 22 - "getvalue"
Cohesion: 0.07
Nodes (6): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest, CaptureFrames

### Community 23 - "CoachCard.kt"
Cohesion: 0.07
Nodes (21): Confetti(), isCalm(), Paper, ProgressLine(), rememberSpeech(), Speech, SpokenText(), call() (+13 more)

### Community 24 - "Side"
Cohesion: 0.06
Nodes (29): Phase, ENDGAME, MIDDLEGAME, OPENING, material(), CastlingRights, Side, BLACK (+21 more)

### Community 25 - "ReviewRepository"
Cohesion: 0.08
Nodes (12): ExampleRow, ReviewDao, decodeLines(), encodeLines(), Example, movesText(), readable(), ReviewRepository (+4 more)

### Community 26 - "Style"
Cohesion: 0.07
Nodes (33): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+25 more)

### Community 28 - "ProgressActions"
Cohesion: 0.08
Nodes (23): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+15 more)

### Community 29 - "sounds.py"
Cohesion: 0.06
Nodes (35): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+27 more)

### Community 31 - "ChessEngine"
Cohesion: 0.07
Nodes (13): BundledEngineTest, PonderTest, Counting, Indifferent, ChessEngine, EngineSettings, Counter, 2. Application architecture (+5 more)

### Community 32 - "Ambush"
Cohesion: 0.07
Nodes (7): Ambush, Ambushes, Entry, readFile(), AmbushTest, StyledCharacterTest, TaskTextTest

### Community 33 - "Cause"
Cohesion: 0.06
Nodes (28): MistakesActions, Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE (+20 more)

### Community 34 - "Storage"
Cohesion: 0.08
Nodes (6): ChessForgeDatabase, GameDao, GameRepository, Storage, StorageQueue, GameStore

### Community 35 - "Chessboard.kt"
Cohesion: 0.05
Nodes (4): Gaze, Hoot(), isTested(), towards()

### Community 36 - "LabUi"
Cohesion: 0.07
Nodes (7): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), LabUi, NoActions

### Community 37 - "Expressions.kt"
Cohesion: 0.09
Nodes (10): opening(), resultActs(), reviewActs(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction (+2 more)

### Community 38 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 39 - "PieceType"
Cohesion: 0.08
Nodes (33): captured(), Haul, What, Exchange, Mixed, Nothing, Pawns, Piece (+25 more)

### Community 40 - "Coach"
Cohesion: 0.10
Nodes (11): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Coach, Log (+3 more)

### Community 41 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 42 - "Reminders.kt"
Cohesion: 0.10
Nodes (13): played(), daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN (+5 more)

### Community 43 - "NewGameScreen.kt"
Cohesion: 0.11
Nodes (21): PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), Choices(), ClockChoice(), CoachingChoice() (+13 more)

### Community 44 - "TwinRepository.kt"
Cohesion: 0.10
Nodes (7): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository, choices(), decisionsOf()

### Community 45 - "Square"
Cohesion: 0.15
Nodes (32): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+24 more)

### Community 46 - "Updater"
Cohesion: 0.12
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 47 - "SettingsScreen.kt"
Cohesion: 0.15
Nodes (23): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+15 more)

### Community 48 - "Piece"
Cohesion: 0.08
Nodes (22): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+14 more)

### Community 49 - "CoachWriter"
Cohesion: 0.19
Nodes (4): Advice, Alternative, Standing, CoachWriter

### Community 51 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 52 - "Sound"
Cohesion: 0.06
Nodes (35): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+27 more)

### Community 53 - "planToday"
Cohesion: 0.10
Nodes (24): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+16 more)

### Community 54 - "BoardGeometry"
Cohesion: 0.14
Nodes (5): BoardGeometry, BoardView, FlatView, TiltedView, boardView()

### Community 55 - "UpdateUi.kt"
Cohesion: 0.11
Nodes (12): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED, permissionScreen(), reason(), Update(), UpdateActions (+4 more)

### Community 56 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 57 - "Step"
Cohesion: 0.12
Nodes (15): Step, Ask, Avoid, Place, Task, Touch, Made, line() (+7 more)

### Community 58 - "BoardStyle"
Cohesion: 0.09
Nodes (24): Notation, FIGURINES, LETTERS, palette(), toBoardStyle(), toDetail(), toMoveNotation(), toPieceSet() (+16 more)

### Community 59 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 60 - "RemindersTest.kt"
Cohesion: 0.12
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 61 - "GameUiState"
Cohesion: 0.15
Nodes (27): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+19 more)

### Community 63 - "RecordViewModel"
Cohesion: 0.13
Nodes (6): Span, MONTH, WEEK, LookBackTest, RecordViewModel, Everything

### Community 64 - "Academy.kt"
Cohesion: 0.12
Nodes (16): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+8 more)

### Community 65 - "Installer.kt"
Cohesion: 0.09
Nodes (13): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+5 more)

### Community 68 - "ScreensTest"
Cohesion: 0.08
Nodes (14): TestApplication, ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+6 more)

### Community 69 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 71 - "StudyRepository"
Cohesion: 0.16
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 72 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 73 - "GameEntity.kt"
Cohesion: 0.10
Nodes (25): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 74 - "LabViewModel"
Cohesion: 0.11
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 75 - "StudyKind"
Cohesion: 0.09
Nodes (26): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), Result, StudyKind (+18 more)

### Community 76 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 77 - "Fen"
Cohesion: 0.10
Nodes (7): PuzzleAgreementTest, Agreement, main(), Puzzle, score(), Fen, FenException

### Community 78 - "TipFinder"
Cohesion: 0.17
Nodes (4): findTips(), Tip, TipFinder, StrategyTest

### Community 79 - "Look"
Cohesion: 0.09
Nodes (22): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+14 more)

### Community 81 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 84 - "PracticeRepository"
Cohesion: 0.16
Nodes (5): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity, PracticeRepository

### Community 87 - "HomeScreen"
Cohesion: 0.17
Nodes (13): NewTwoPlayerGameRoute, PracticeRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+5 more)

### Community 89 - "NotebookRepository"
Cohesion: 0.18
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 90 - ".new"
Cohesion: 0.23
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 91 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 93 - "Updates.kt"
Cohesion: 0.13
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 94 - "RetoldTest.kt"
Cohesion: 0.15
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 95 - "Reading.kt"
Cohesion: 0.18
Nodes (19): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isEvenTrade() (+11 more)

### Community 96 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 97 - "GameActions"
Cohesion: 0.18
Nodes (21): BrowseControls(), Captured(), ClockFace(), clockSound(), clockText(), FriendCard(), gameButtons(), MoveCell() (+13 more)

### Community 100 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 101 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 102 - "Panels.kt"
Cohesion: 0.18
Nodes (16): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin (+8 more)

### Community 104 - "Version"
Cohesion: 0.16
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 105 - "Capture"
Cohesion: 0.25
Nodes (11): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+3 more)

### Community 106 - "LibraryScreen.kt"
Cohesion: 0.13
Nodes (6): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished()

### Community 107 - "Chessboard"
Cohesion: 0.17
Nodes (4): Chessboard(), rememberTableArtist(), TableArtist, Standing

### Community 109 - "EntryKind"
Cohesion: 0.15
Nodes (11): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, EntryViewModel (+3 more)

### Community 110 - "ReviewEntities.kt"
Cohesion: 0.19
Nodes (7): FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity, toEntity()

### Community 112 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 113 - "GameScreen"
Cohesion: 0.27
Nodes (6): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 114 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 119 - "TeachingRepository.kt"
Cohesion: 0.19
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 121 - "NamedOpening"
Cohesion: 0.20
Nodes (9): NamedOpening, NamedVariation, Variations, Famous, OwnOpenings, Tally, OpeningUi, Lore (+1 more)

### Community 122 - "ChessForgeApplication.kt"
Cohesion: 0.14
Nodes (9): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner (+1 more)

### Community 123 - "README.md"
Cohesion: 0.12
Nodes (14): ChessForge, The knowledge base must always fit the code, Working here, Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built) (+6 more)

### Community 124 - "MoveReview"
Cohesion: 0.27
Nodes (4): Lapse, MoveReview, Remark, TalkWriter

### Community 125 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 127 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 129 - "Phrasebook"
Cohesion: 0.18
Nodes (4): Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 131 - "CoachWriter.kt"
Cohesion: 0.11
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 132 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 134 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 135 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 137 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 141 - "Twin"
Cohesion: 0.23
Nodes (3): Habits, Choice, Twin

### Community 143 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 144 - "Meaning"
Cohesion: 0.18
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 146 - "ImportViewModel.kt"
Cohesion: 0.23
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 147 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 148 - "SoundPlayer"
Cohesion: 0.21
Nodes (3): SoundPlayer, Press, Sounds

### Community 153 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 156 - "OpeningsViewModel.kt"
Cohesion: 0.24
Nodes (4): RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 159 - "BoardMarks"
Cohesion: 0.18
Nodes (7): rings(), BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN

### Community 161 - ".game"
Cohesion: 0.26
Nodes (3): PgnReader, Node, Reader

### Community 162 - "Measuring.kt"
Cohesion: 0.27
Nodes (11): check(), decisions(), decode(), encode(), lapses(), main(), RatedGame, report() (+3 more)

### Community 163 - "reactionTo"
Cohesion: 0.30
Nodes (3): Company(), reactionTo(), CompanyTest

### Community 165 - "Hinge"
Cohesion: 0.37
Nodes (8): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop, Hinge

### Community 168 - "PersistenceTest.kt"
Cohesion: 0.35
Nodes (9): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`() (+1 more)

### Community 170 - "Leanings.kt"
Cohesion: 0.40
Nodes (9): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+1 more)

### Community 172 - "GameText.kt"
Cohesion: 0.33
Nodes (11): notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName(), resultText() (+3 more)

### Community 173 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 174 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 177 - "PlayWindowsTest.kt"
Cohesion: 0.39
Nodes (6): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsReviewTest, WindowsTalkTest

### Community 184 - "ChessForge: assessment and plan"
Cohesion: 0.18
Nodes (11): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+3 more)

### Community 185 - "Stage"
Cohesion: 0.18
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 194 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 195 - "AcademyScreen"
Cohesion: 0.40
Nodes (7): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status()

### Community 197 - "Mood.kt"
Cohesion: 0.36
Nodes (5): aim(), fading(), hop(), Pose, wave()

### Community 203 - "Situation"
Cohesion: 0.25
Nodes (6): Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 205 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 206 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 208 - "Quality"
Cohesion: 0.25
Nodes (6): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE

### Community 213 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 215 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 216 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 218 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 219 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 220 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 223 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 226 - "PieceStyle"
Cohesion: 0.40
Nodes (5): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON

### Community 228 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 229 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 230 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **668 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+663 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1412 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **250 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Position` connect `Position` to `GamePanels.kt`, `ChessForgeApp.kt`, `UciEngine`, `Lesson`, `Count`, `StudyViewModelTest.kt`, `Move`, `PracticeViewModel.kt`, `assertthat`, `Coaching`, `Outcome`, `EngineLine`, `Game`, `Components.kt`, `getvalue`, `Side`, `AppContainer.kt`, `ChessEngine`, `Ambush`, `Storage`, `Chessboard.kt`, `LabUi`, `PieceType`, `Coach`, `Square`, `SettingsScreen.kt`, `Piece`, `CoachWriter`, `AppTest.kt`, `Step`, `GameUiState`, `GameRecord`, `Academy.kt`, `ChessForgeTheme`, `CoachTest`, `GameEntity.kt`, `StudyKind`, `Fen`, `TipFinder`, `Look`, `BoardInput`, `PracticeRepository`, `.new`, `JournalRepository`, `RetoldTest.kt`, `Reading.kt`, `MoveSoundTest.kt`, `CoachWriterTest`, `Panels.kt`, `Chessboard`, `NamedOpening`, `MoveReview`, `TestGames`, `ChessboardTest.kt`, `CoachWriter.kt`, `UciMessage`, `JournalEntry`, `Twin`, `.parse`, `ImportViewModel.kt`, `ReviewTest`, `.game`, `OpeningsTest`, `Situation`, `TrapsTest`?**
  _High betweenness centrality (0.117) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _668 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06303555599330248 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `GamePanels.kt`, `ChessForgeApp.kt`, `UciEngine`, `Count`, `Charts.kt`, `StudyViewModelTest.kt`, `Move`, `PracticeViewModel.kt`, `assertthat`, `Position`, `GameViewModel`, `Coaching`, `EngineLine`, `Game`, `Components.kt`, `getvalue`, `AppContainer.kt`, `Ambush`, `Storage`, `Chessboard.kt`, `LabUi`, `Expressions.kt`, `PieceType`, `Coach`, `NewGameScreen.kt`, `TwinRepository.kt`, `Square`, `SettingsScreen.kt`, `Piece`, `CoachWriter`, `AppTest.kt`, `BoardGeometry`, `.runTest`, `Step`, `GameUiState`, `Academy.kt`, `ChessForgeTheme`, `CoachTest`, `GameEntity.kt`, `Fen`, `TipFinder`, `Look`, `BoardInput`, `NotebookRepository`, `.new`, `Reading.kt`, `GameActions`, `MoveSoundTest.kt`, `Panels.kt`, `.ui`, `Capture`, `LibraryScreen.kt`, `Chessboard`, `BuildHostEngine`, `GameSoundsTest.kt`, `GameScreen`, `GameFiles.kt`, `RemindersInAppTest.kt`, `.read`, `NamedOpening`, `MoveReview`, `LabViewModelTest`, `ChessboardTest.kt`, `CoachWriter.kt`, `TeacherTest`, `ImportViewModel.kt`, `OpeningsViewModel.kt`, `BoardMarks`, `Measuring.kt`, `PersistenceTest.kt`, `GameText.kt`, `PlayWindowsTest.kt`, `OpeningsTest`, `GameReview`, `Quality`, `.import`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Should `ChessForgeApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.03129657228017884 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `ChessForgeApp.kt`, `UciEngine`, `Count`, `StudyViewModelTest.kt`, `PracticeViewModel.kt`, `assertthat`, `Position`, `GameViewModel`, `Coaching`, `EngineLine`, `Game`, `getvalue`, `Side`, `ReviewRepository`, `AppContainer.kt`, `ChessEngine`, `Ambush`, `Chessboard.kt`, `LabUi`, `EndgameViewModel`, `PieceType`, `Coach`, `NewGameScreen.kt`, `TwinRepository.kt`, `Square`, `Piece`, `CoachWriter`, `AppTest.kt`, `Step`, `GameUiState`, `Academy.kt`, `GameEntity.kt`, `LabViewModel`, `StudyKind`, `.parseUci`, `Fen`, `TipFinder`, `Look`, `BoardInput`, `NotebookRepository`, `.new`, `StudyActions`, `Reading.kt`, `MoveSoundTest.kt`, `EndgameActions`, `Panels.kt`, `Chessboard`, `.read`, `NamedOpening`, `MoveReview`, `TestGames`, `ChessboardTest.kt`, `CoachWriter.kt`, `Twin`, `.play`, `ImportViewModel.kt`, `LabWindowsTest`, `OwnMarks.kt`, `OpeningsViewModel.kt`, `BoardMarks`, `.game`, `Measuring.kt`, `reactionTo`, `PersistenceTest.kt`, `StudyWindowsTest.kt`, `Stage`, `EndgameWindowsTest.kt`, `OpeningsActions`, `Situation`?**
  _High betweenness centrality (0.107) - this node is a cross-community bridge._
- **Should `UciEngine` be split into smaller, more focused modules?**
  _Cohesion score 0.04576659038901602 - nodes in this community are weakly interconnected._