# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 399 files · ~352,698 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6653 nodes · 21674 edges · 396 communities (156 shown, 240 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1135 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b1804a84`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Square
- GamePanels.kt
- EngineLine
- Side
- Move
- Lesson
- Position
- UciEngine
- NoActions
- AppTest
- AppContainer.kt
- Art
- Cause
- Measure
- Components.kt
- Chessboard.kt
- PgnGame
- Step
- Outcome
- Quiet
- StudyViewModel.kt
- StudyViewModelTest.kt
- ProgressActions
- ChessForgeApp.kt
- Count
- sounds.py
- getvalue
- ChessboardTest.kt
- Expressions.kt
- CoachCard.kt
- SettingsScreen.kt
- EndgameViewModel.kt
- OpeningGuide
- LabActions
- CoachPanel.kt
- MoveReview
- Cue
- BoardMarks
- Sound
- Updater
- ReviewRepository
- StudyActions
- JournalEntry
- Benchmarks.kt
- ReviewStorageTest.kt
- .runTest
- GameViewModel
- Reading.kt
- Storage
- OpeningsViewModel.kt
- AppTest.kt
- Screens
- TableArtist.kt
- .new
- ScreensTest.kt
- PlayWindowsTest.kt
- Coach
- GameRecord
- Appearance.kt
- Take
- GameScreen
- Piece
- GameSession
- .parse
- Chessboard
- StudyWindowsTest.kt
- Deed
- planToday
- EntryKind
- CoachTest
- ReviewDao
- LabViewModel
- GameUiState
- PracticeViewModel.kt
- UpdaterTest
- MoveSoundTest.kt
- TrainActions
- HootArtist
- WindowsTest
- EndgameActions
- Settings.kt
- GameEntity.kt
- .read
- PracticeScreen
- Rig
- Call
- RemindersTest.kt
- SoundsInAppTest.kt
- PracticeViewModelTest
- UpdatesTest.kt
- HomeScreen
- TiltedView
- Judge
- RemindersInAppTest.kt
- Installer.kt
- Strategy
- BoardInput
- CoachWriterTest
- Mood
- Panels.kt
- .parse
- UciEngineTest
- Reminders.kt
- Charts.kt
- PracticeEntities.kt
- GameSoundsTest.kt
- Trait
- .ui
- NewGameScreen.kt
- RetoldTest.kt
- Trap
- Updates.kt
- MainActivity.kt
- MoveTree
- Lists.kt
- PlayerModelTest
- Note
- GameDrop.kt
- README.md
- TeachingRepository.kt
- steps
- .parse
- .read
- LabViewModelTest
- ReleaseTest
- checks.yml
- NamedOpening
- solve
- knowledge.yml
- release.yml
- SoundPlayerTest
- BackupFiles.kt
- Coaching
- PiecePainter.kt
- TwinState
- UciMessage
- BoardArtist
- ChessForgeApplication.kt
- sample_people.py
- StyledCharacterTest
- HootAliveTest.kt
- ReviewTest
- BoardColors
- EndReason
- ReminderMode
- LabWindowsTest
- tests
- WithSounds
- TestGames
- MistakesActions
- Twin
- StudySoundsTest.kt
- OwnMarks.kt
- Phrasebook
- Challenge
- StudyKind
- BoardPalette
- TalkWriterTest
- NewGameTest.kt
- SoundPlayer.kt
- ComputerLevel
- Style
- Measuring.kt
- reactionTo
- GameText.kt
- RecordTest
- Version
- steps
- BoardPaletteTest
- UpdateJob.kt
- BoardFactsTest
- TwinStorageTest
- Leanings.kt
- ChessForge: assessment and plan
- Opponent
- steps
- ColorThemesTest
- .leave
- OpeningsActions
- Question
- Haul
- .line
- .layout
- Ambush
- Updater.kt
- Portrait.kt
- .lapse
- .load
- OpeningsTest
- Stage
- .game
- .`pictures of the boards`
- StorytellerTest
- SoundPlayer
- .draw
- ForgeColors.kt
- StrategyTest
- .parseUci
- .load
- Played
- Milestone
- VoiceTest
- PerftTest
- .tasks
- .traits
- The player model
- ReminderJob.kt
- .of
- WarmUpTest
- AppColors
- TrapsTest
- LabPanel
- ReminderSettings
- ChessForge
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- JournalThemesTest
- Situation
- .weights
- Experience
- Kind
- ReminderTime
- .game
- UpdateActions
- PrivacyTest.kt
- .`entries are kept, changed and deleted by nobody but the player`
- Persona
- LabSource
- Arrival
- Temper
- Goal
- Reason
- Question
- SideChoice
- LabDialog
- murmur
- row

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

## Communities (396 total, 240 thin omitted)

### Community 0 - "Square"
Cohesion: 0.04
Nodes (72): Advice, Alternative, Threat, captureBefore(), between(), beyond(), checks(), discovery() (+64 more)

### Community 1 - "GamePanels.kt"
Cohesion: 0.08
Nodes (14): LicencesScreen(), buttons(), cardContent(), EndgameScreen(), goalText(), forge(), ForgeBackground(), ButtonRow() (+6 more)

### Community 2 - "EngineLine"
Cohesion: 0.05
Nodes (29): BundledEngineTest, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength (+21 more)

### Community 3 - "Side"
Cohesion: 0.04
Nodes (28): Random, Phase, ENDGAME, MIDDLEGAME, OPENING, Standing, CastlingRights, Fen (+20 more)

### Community 4 - "Move"
Cohesion: 0.04
Nodes (30): Analyst, Key, Effort, LIVE, REVIEW, THREAT, IllegalMoveException, Move (+22 more)

### Community 5 - "Lesson"
Cohesion: 0.05
Nodes (53): AcademyActions, Academy, Course, Lesson, Level, ADVANCED, BEGINNER, DEVELOPING (+45 more)

### Community 6 - "Position"
Cohesion: 0.06
Nodes (20): Witness, captured(), Exchange, material(), findLapse(), Lapse, LapseFinder, Structure (+12 more)

### Community 7 - "UciEngine"
Cohesion: 0.05
Nodes (26): TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine (+18 more)

### Community 8 - "NoActions"
Cohesion: 0.03
Nodes (3): GameActions, AmbushCardTest, NoActions

### Community 10 - "AppContainer.kt"
Cohesion: 0.05
Nodes (21): GameRepository, GameSummary, beatenStyles(), startLevel(), daysInARow(), LibraryState, Loading, Ready (+13 more)

### Community 11 - "Art"
Cohesion: 0.03
Nodes (61): draggable(), GameCard(), LibraryScreen(), outcomeArt(), Fallen(), GameOver(), Numbers(), resultArt() (+53 more)

### Community 12 - "Cause"
Cohesion: 0.05
Nodes (41): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+33 more)

### Community 13 - "Measure"
Cohesion: 0.04
Nodes (53): CountRow, Baseline, Estimate, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS (+45 more)

### Community 14 - "Components.kt"
Cohesion: 0.06
Nodes (31): EditorScreen(), Palette(), PaletteTile(), Next(), reason(), Strength(), Welcome(), EntryCard() (+23 more)

### Community 15 - "Chessboard.kt"
Cohesion: 0.04
Nodes (6): Gaze, Hoot(), isTested(), towards(), style(), call()

### Community 16 - "PgnGame"
Cohesion: 0.05
Nodes (10): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine, FetchNetwork (+2 more)

### Community 17 - "Step"
Cohesion: 0.06
Nodes (43): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+35 more)

### Community 18 - "Outcome"
Cohesion: 0.07
Nodes (17): PracticeRepository, StorageQueue, LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, StudyStorageTest (+9 more)

### Community 19 - "Quiet"
Cohesion: 0.08
Nodes (32): RecordActions, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), EvidenceScreen(), ExampleCard() (+24 more)

### Community 20 - "StudyViewModel.kt"
Cohesion: 0.07
Nodes (35): Problems, Sight, Blind, Open, Advice, LessHelp, LookAhead, LookTwice (+27 more)

### Community 21 - "StudyViewModelTest.kt"
Cohesion: 0.08
Nodes (4): TeachingStorageTest, setUp(), StudyViewModelTest, tearDown()

### Community 22 - "ProgressActions"
Cohesion: 0.07
Nodes (24): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+16 more)

### Community 23 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 24 - "Count"
Cohesion: 0.09
Nodes (15): Rating, Count, change(), depth(), LookBack, Span, MONTH, WEEK (+7 more)

### Community 25 - "sounds.py"
Cohesion: 0.06
Nodes (35): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+27 more)

### Community 28 - "Expressions.kt"
Cohesion: 0.08
Nodes (12): isHeard(), opening(), overviewActs(), resultActs(), reviewActs(), toOwnMove(), toTheirMove(), whileWaiting() (+4 more)

### Community 29 - "CoachCard.kt"
Cohesion: 0.08
Nodes (15): Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText(), Aside() (+7 more)

### Community 30 - "SettingsScreen.kt"
Cohesion: 0.12
Nodes (27): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+19 more)

### Community 31 - "EndgameViewModel.kt"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 32 - "OpeningGuide"
Cohesion: 0.10
Nodes (20): Memory, Fresh, Teacher, Thought, Advise, LessonMove, LessonOver, Moment (+12 more)

### Community 33 - "LabActions"
Cohesion: 0.07
Nodes (6): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), NoActions

### Community 34 - "CoachPanel.kt"
Cohesion: 0.09
Nodes (34): CoachState, Failed, Silent, Thinking, Warning, Quality, BEST, BLUNDER (+26 more)

### Community 36 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 37 - "BoardMarks"
Cohesion: 0.10
Nodes (16): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark, Puns (+8 more)

### Community 38 - "Sound"
Cohesion: 0.05
Nodes (36): Motion, Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+28 more)

### Community 39 - "Updater"
Cohesion: 0.13
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 40 - "ReviewRepository"
Cohesion: 0.11
Nodes (12): GameReview, ExampleRow, decodeLines(), encodeLines(), Example, movesText(), readable(), ReviewRepository (+4 more)

### Community 41 - "StudyActions"
Cohesion: 0.08
Nodes (9): buttons(), helpLabel(), marks(), StudyActions, StudyHeader(), studyName(), StudyScreen(), StudyUi (+1 more)

### Community 42 - "JournalEntry"
Cohesion: 0.12
Nodes (6): JournalDao, JournalEntity, JournalEntry, JournalRepository, RatingEntity, EntryViewModel

### Community 43 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 45 - ".runTest"
Cohesion: 0.23
Nodes (5): ComputerOpponent, ComputerOpponent, GameSessionTest, Negotiator, SlowOpponent

### Community 46 - "GameViewModel"
Cohesion: 0.08
Nodes (7): GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 47 - "Reading.kt"
Cohesion: 0.11
Nodes (23): WinChance, isMated(), isMating(), choices(), decisionsOf(), Look, Observation, advanced() (+15 more)

### Community 48 - "Storage"
Cohesion: 0.09
Nodes (3): ChessForgeDatabase, GameDao, Storage

### Community 49 - "OpeningsViewModel.kt"
Cohesion: 0.13
Nodes (8): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 51 - "Screens"
Cohesion: 0.12
Nodes (16): AppContainer, Past, actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+8 more)

### Community 53 - ".new"
Cohesion: 0.17
Nodes (13): beginning(), `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`() (+5 more)

### Community 54 - "ScreensTest.kt"
Cohesion: 0.08
Nodes (5): ScreensTest, ThemeMode, DARK, LIGHT, SYSTEM

### Community 55 - "PlayWindowsTest.kt"
Cohesion: 0.13
Nodes (6): PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 56 - "Coach"
Cohesion: 0.12
Nodes (4): Coach, Log, Hint, Talk

### Community 58 - "Appearance.kt"
Cohesion: 0.07
Nodes (33): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+25 more)

### Community 59 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 60 - "GameScreen"
Cohesion: 0.18
Nodes (11): GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout, Book, Scrolling (+3 more)

### Community 61 - "Piece"
Cohesion: 0.08
Nodes (19): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+11 more)

### Community 62 - "GameSession"
Cohesion: 0.13
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 64 - "Chessboard"
Cohesion: 0.12
Nodes (11): rememberBoardArtist(), BoardStyle, BoardDiagram(), Chessboard(), pieceName(), PromotionPicker(), rememberMotion(), SquareNode() (+3 more)

### Community 65 - "StudyWindowsTest.kt"
Cohesion: 0.12
Nodes (3): ProfileTest, StudyWindowsTest, TaskTextTest

### Community 66 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 67 - "planToday"
Cohesion: 0.14
Nodes (19): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+11 more)

### Community 68 - "EntryKind"
Cohesion: 0.09
Nodes (12): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+4 more)

### Community 69 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 71 - "LabViewModel"
Cohesion: 0.13
Nodes (4): EngineUi, LabUi, LabViewModel, OpeningUi

### Community 72 - "GameUiState"
Cohesion: 0.18
Nodes (23): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), GameHeader(), MoveCell() (+15 more)

### Community 73 - "PracticeViewModel.kt"
Cohesion: 0.15
Nodes (13): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+5 more)

### Community 76 - "TrainActions"
Cohesion: 0.13
Nodes (10): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+2 more)

### Community 77 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 78 - "WindowsTest"
Cohesion: 0.12
Nodes (3): EndgameWindowsTest, Window, WindowsTest

### Community 79 - "EndgameActions"
Cohesion: 0.11
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 80 - "Settings.kt"
Cohesion: 0.10
Nodes (7): SettingsRepository, Keys, SoundMode, ALL, GAME, OFF, SettingsViewModel

### Community 81 - "GameEntity.kt"
Cohesion: 0.14
Nodes (15): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+7 more)

### Community 82 - ".read"
Cohesion: 0.15
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 83 - "PracticeScreen"
Cohesion: 0.13
Nodes (10): hintActs(), buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark() (+2 more)

### Community 85 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 90 - "HomeScreen"
Cohesion: 0.17
Nodes (13): NewTwoPlayerGameRoute, PracticeRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+5 more)

### Community 91 - "TiltedView"
Cohesion: 0.18
Nodes (4): BoardView, FlatView, TiltedView, boardView()

### Community 92 - "Judge"
Cohesion: 0.13
Nodes (3): EndgamesTest, Judge, RepertoireTest

### Community 94 - "Installer.kt"
Cohesion: 0.11
Nodes (7): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver

### Community 95 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 98 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 99 - "Panels.kt"
Cohesion: 0.18
Nodes (15): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin (+7 more)

### Community 100 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 101 - "UciEngineTest"
Cohesion: 0.21
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 102 - "Reminders.kt"
Cohesion: 0.15
Nodes (4): played(), usualTime(), Reminders, playTune()

### Community 103 - "Charts.kt"
Cohesion: 0.13
Nodes (9): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+1 more)

### Community 104 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 106 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 108 - "NewGameScreen.kt"
Cohesion: 0.23
Nodes (16): item(), Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice() (+8 more)

### Community 109 - "RetoldTest.kt"
Cohesion: 0.17
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 110 - "Trap"
Cohesion: 0.17
Nodes (8): endsInMate(), trapCourse(), trapLesson(), trapSteps(), readTraps(), Trap, Traps, TrapStage

### Community 111 - "Updates.kt"
Cohesion: 0.14
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 113 - "MoveTree"
Cohesion: 0.17
Nodes (3): MoveTree, Pgn, Branch

### Community 114 - "Lists.kt"
Cohesion: 0.19
Nodes (15): PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), TwinCard(), twinDetail(), AmbushesScreen() (+7 more)

### Community 116 - "Note"
Cohesion: 0.14
Nodes (5): EditorRoute, NotesActions, Note, NotebookTest, NotesActions

### Community 117 - "GameDrop.kt"
Cohesion: 0.15
Nodes (7): GameDrop(), mayBeGames(), toIntent(), colors(), ColorThemeSample(), Tint, turned()

### Community 118 - "README.md"
Cohesion: 0.12
Nodes (14): ChessForge, The knowledge base must always fit the code, Working here, Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built) (+6 more)

### Community 119 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 120 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 124 - "ReleaseTest"
Cohesion: 0.18
Nodes (4): objects(), readReleases(), textOrNull(), ReleaseTest

### Community 125 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 126 - "NamedOpening"
Cohesion: 0.22
Nodes (8): NamedOpening, NamedVariation, Variations, Famous, OwnOpenings, Tally, Lore, Noticed

### Community 127 - "solve"
Cohesion: 0.29
Nodes (18): StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`() (+10 more)

### Community 128 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 129 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 131 - "BackupFiles.kt"
Cohesion: 0.12
Nodes (6): rememberSaveEverything(), BackupContents, BackupException, Problem, NEWER, UNREADABLE

### Community 132 - "Coaching"
Cohesion: 0.14
Nodes (13): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, TwoPlayers, VersusComputer (+5 more)

### Community 133 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 135 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 137 - "ChessForgeApplication.kt"
Cohesion: 0.18
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 138 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 142 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 143 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 144 - "ReminderMode"
Cohesion: 0.21
Nodes (8): isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, ReminderTest

### Community 146 - "tests"
Cohesion: 0.12
Nodes (17): folders, key, part, task, jobs, map, tests, name (+9 more)

### Community 147 - "WithSounds"
Cohesion: 0.19
Nodes (4): Press, Sounds, WithSounds(), SoundsTest

### Community 153 - "Phrasebook"
Cohesion: 0.24
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 154 - "Challenge"
Cohesion: 0.38
Nodes (3): Challenge, nextChallenge(), ChallengeTest

### Community 155 - "StudyKind"
Cohesion: 0.13
Nodes (15): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+7 more)

### Community 156 - "BoardPalette"
Cohesion: 0.18
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 160 - "ComputerLevel"
Cohesion: 0.14
Nodes (13): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+5 more)

### Community 161 - "Style"
Cohesion: 0.14
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 162 - "Measuring.kt"
Cohesion: 0.27
Nodes (11): check(), decisions(), decode(), encode(), lapses(), main(), RatedGame, report() (+3 more)

### Community 163 - "reactionTo"
Cohesion: 0.30
Nodes (3): Company(), reactionTo(), CompanyTest

### Community 164 - "GameText.kt"
Cohesion: 0.30
Nodes (12): drawOffer(), notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+4 more)

### Community 166 - "Version"
Cohesion: 0.19
Nodes (8): Version, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED, FakeInstaller

### Community 167 - "steps"
Cohesion: 0.18
Nodes (14): FOLDERS, TASK, steps, env, if, name, run, uses (+6 more)

### Community 172 - "Leanings.kt"
Cohesion: 0.40
Nodes (9): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+1 more)

### Community 173 - "ChessForge: assessment and plan"
Cohesion: 0.15
Nodes (13): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design (+5 more)

### Community 174 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 175 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 179 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 180 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 184 - "Ambush"
Cohesion: 0.25
Nodes (3): Ambush, Ambushes, Entry

### Community 185 - "Updater.kt"
Cohesion: 0.18
Nodes (4): UpdateMode, AUTOMATIC, OFF, TELL

### Community 190 - "Stage"
Cohesion: 0.18
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 200 - "Played"
Cohesion: 0.42
Nodes (3): suggestLevel(), Played, LevelTest

### Community 201 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 206 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 210 - "AppColors"
Cohesion: 0.25
Nodes (8): AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET, WALNUT

### Community 214 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 215 - "ReminderSettings"
Cohesion: 0.48
Nodes (4): rememberAsking(), ReminderQuestion(), ReminderSettings(), write()

### Community 216 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 218 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 219 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 221 - "Situation"
Cohesion: 0.33
Nodes (6): Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 222 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 223 - "Experience"
Cohesion: 0.33
Nodes (5): Experience, NEW, OFTEN, RULES, SOMETIMES

### Community 224 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, LEARN, PLAY, PRACTISE, REVISE, SOLVE

### Community 225 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 232 - "LabSource"
Cohesion: 0.40
Nodes (4): LabSource, Played, Saved, Setup

### Community 233 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 234 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 236 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 237 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 238 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 239 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 240 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **663 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+658 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1390 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **240 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Position` connect `Position` to `Square`, `GamePanels.kt`, `EngineLine`, `Side`, `Move`, `UciEngine`, `AppContainer.kt`, `Components.kt`, `Chessboard.kt`, `PgnGame`, `Step`, `Outcome`, `Quiet`, `StudyViewModel.kt`, `StudyViewModelTest.kt`, `ChessForgeApp.kt`, `getvalue`, `ChessboardTest.kt`, `SettingsScreen.kt`, `OpeningGuide`, `CoachPanel.kt`, `MoveReview`, `StudyActions`, `JournalEntry`, `ReviewStorageTest.kt`, `Reading.kt`, `.new`, `ScreensTest.kt`, `GameRecord`, `Piece`, `Chessboard`, `CoachTest`, `LabViewModel`, `GameUiState`, `PracticeViewModel.kt`, `MoveSoundTest.kt`, `GameEntity.kt`, `Judge`, `BoardInput`, `CoachWriterTest`, `Panels.kt`, `.parse`, `RetoldTest.kt`, `Trap`, `MoveTree`, `.parse`, `NamedOpening`, `StyledCharacterTest`, `ReviewTest`, `LabWindowsTest`, `TestGames`, `Ambush`, `.lapse`, `TrapsTest`?**
  _High betweenness centrality (0.113) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _663 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Square` be split into smaller, more focused modules?**
  _Cohesion score 0.04279365079365079 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `Square`, `GamePanels.kt`, `EngineLine`, `Move`, `Position`, `UciEngine`, `AppTest`, `AppContainer.kt`, `Art`, `Chessboard.kt`, `PgnGame`, `Step`, `Quiet`, `StudyViewModel.kt`, `StudyViewModelTest.kt`, `ChessForgeApp.kt`, `getvalue`, `ChessboardTest.kt`, `Expressions.kt`, `SettingsScreen.kt`, `OpeningGuide`, `LabActions`, `CoachPanel.kt`, `MoveReview`, `BoardMarks`, `ReviewRepository`, `ReviewStorageTest.kt`, `.runTest`, `Reading.kt`, `Storage`, `OpeningsViewModel.kt`, `AppTest.kt`, `TableArtist.kt`, `.new`, `ScreensTest.kt`, `PlayWindowsTest.kt`, `Coach`, `GameScreen`, `Piece`, `GameSession`, `Chessboard`, `CoachTest`, `LabViewModel`, `GameUiState`, `PracticeViewModel.kt`, `MoveSoundTest.kt`, `GameEntity.kt`, `PracticeViewModelTest`, `TiltedView`, `RemindersInAppTest.kt`, `Panels.kt`, `GameSoundsTest.kt`, `.ui`, `NewGameScreen.kt`, `Trap`, `.read`, `LabViewModelTest`, `NamedOpening`, `Coaching`, `BoardArtist`, `EndReason`, `Measuring.kt`, `GameText.kt`, `Ambush`, `StrategyTest`, `SideChoice`?**
  _High betweenness centrality (0.102) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07623617219778756 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `Square`, `GamePanels.kt`, `EngineLine`, `Side`, `Position`, `UciEngine`, `NoActions`, `AppContainer.kt`, `Chessboard.kt`, `PgnGame`, `Step`, `Quiet`, `StudyViewModel.kt`, `StudyViewModelTest.kt`, `ChessForgeApp.kt`, `getvalue`, `ChessboardTest.kt`, `EndgameViewModel.kt`, `OpeningGuide`, `LabActions`, `CoachPanel.kt`, `MoveReview`, `BoardMarks`, `ReviewRepository`, `StudyActions`, `ReviewStorageTest.kt`, `GameViewModel`, `Reading.kt`, `OpeningsViewModel.kt`, `AppTest.kt`, `.new`, `Coach`, `Piece`, `GameSession`, `Chessboard`, `StudyWindowsTest.kt`, `LabViewModel`, `GameUiState`, `PracticeViewModel.kt`, `MoveSoundTest.kt`, `WindowsTest`, `EndgameActions`, `GameEntity.kt`, `PracticeScreen`, `Judge`, `BoardInput`, `Panels.kt`, `Trap`, `MoveTree`, `.parse`, `NamedOpening`, `StyledCharacterTest`, `LabWindowsTest`, `TestGames`, `Twin`, `OwnMarks.kt`, `Measuring.kt`, `reactionTo`, `OpeningsActions`, `Ambush`, `.lapse`, `Stage`, `.parseUci`, `LabSource`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.04649859943977591 - nodes in this community are weakly interconnected._