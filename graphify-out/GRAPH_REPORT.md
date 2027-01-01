# Graph Report - ChessForge (2027-01-01)

## Corpus Check
- 440 files · ~392,207 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 114 file(s) not represented in the graph (top: .xml 95, .tsv 5, .ttf 5)

## Summary
- 7498 nodes · 24487 edges · 437 communities (169 shown, 268 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1277 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f0b3c931`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- ComputerLevel
- EngineLine
- Square
- Side
- Position
- Components.kt
- Cause
- GameActions
- PracticeViewModelTest
- AppContainer.kt
- getvalue
- Art
- Lesson
- AppTest
- StudyRepository
- LabViewModel.kt
- Quiet
- Openings
- PgnGame
- AppTest.kt
- ChessForgeApp.kt
- Move
- .describe
- Chessboard.kt
- LabActions
- ProgressActions
- Step
- sounds.py
- Measure
- BoardStyle
- JournalEntry
- BackupTest.kt
- Sound
- Screens
- Expressions.kt
- ChessboardTest.kt
- LibraryScreen.kt
- OpeningGuide
- Delight.kt
- Trap
- SparringViewModel
- Piece
- Game
- Cue
- pieces.py
- CoachWriter
- SettingsScreen.kt
- OpeningsViewModel.kt
- BoardDrawing.kt
- Deed
- Chessboard
- Coach
- Try
- Updater
- TwinRepository.kt
- GameViewModel
- RetoldTest.kt
- GameUiState
- TiltedView
- PlayWindowsTest.kt
- .name
- .runTest
- GameRecord
- EndgameScreen.kt
- Take
- MainActivity.kt
- GameScreen
- Installer.kt
- TalkTest.kt
- PiecePainter.kt
- ReviewRepository
- UpdaterTest
- ChessForgeTheme
- HomeActions
- GameSession
- PositionTest
- TrainActions
- SoundsInAppTest.kt
- .search
- CoachTest
- Call
- GameSoundsTest.kt
- ReminderMode
- GameReview
- PieceShadowsTest.kt
- StudyViewModelTest.kt
- HootArtist
- BoardTiltTest.kt
- BoardMarks
- ReminderUi.kt
- answers.py
- Trait
- Mood
- Rig
- .leave
- EnglishTest.kt
- ChessForgeDatabase.kt
- Settings.kt
- ChessForgeDatabase
- RecordViewModel
- Measuring.kt
- MoveReview
- BoardInput
- Phrasebook
- StudyActions
- boards.py
- Capture
- UpdatesTest.kt
- RemindersTest.kt
- ChessForgeApplication.kt
- Strategy
- .new
- Version
- WithSounds
- CoachWriterTest
- EndgameActions
- Updates.kt
- RemindersInAppTest.kt
- PlayerModelTest
- Theme.kt
- PracticeEntities.kt
- BoardColors
- .ui
- SparringViewModelTest
- BoardSurface.kt
- UciEngine
- TeachingRepository.kt
- StudyWindowsTest.kt
- SoundPlayer
- steps
- JournalTheme
- .parse
- ExpressionsTest
- SparringActions
- MistakesScreen
- TeacherTest
- Throat.kt
- sample_people.py
- PieceContrastTest.kt
- .compose
- LabViewModelTest
- steps
- .parseUci
- Twin
- .read
- Aloud
- Random
- UpdateJob.kt
- ProcessLauncher
- Count
- PhoneReader
- knowledge.yml
- release.yml
- SoundPlayerTest
- Benchmarks.kt
- BoardSurfaceTest.kt
- HootAliveTest.kt
- TipFinder
- StockfishIntegrationTest
- UciMessage
- .play
- SparringUi
- Journey.kt
- StyledCharacterTest
- .of
- ReviewTest
- EndReason
- StudySoundsTest.kt
- Composable
- CaptureSceneTest
- checks.yml
- VoiceTest
- WindowsTest
- SoundPlayer.kt
- .`a backup brings everything to another device`
- TwinCardTest.kt
- Reminders
- TiltedBoardTest
- TwinLab.kt
- Meaning
- .load
- LookBackTest
- StudyKind
- GameText.kt
- OwnMarks.kt
- ThroatTest
- Coaching
- README.md
- BoardFactsTest
- .parse
- TwinStorageTest
- Leanings.kt
- EditorScreenTest.kt
- steps
- CapturePreviewTest.kt
- ColorThemesTest
- OpeningsActions
- Reminders.kt
- PuzzleScore.kt
- CarvedStyle
- PersistenceTest.kt
- EndgameWindowsTest.kt
- BoardTexture
- .layout
- GameEntity.kt
- Example
- OpeningsTest
- Level
- ChessForge: assessment and plan
- .game
- Portrait.kt
- .lapse
- StrategyTest
- .load
- Look
- Roadmap
- SparringWindowsTest
- PerftTest
- Problems
- .traits
- The player model
- TestGames
- ColorTheme
- ForgeColors.kt
- Quality
- WarmUpTest
- CaptureAnimation
- .tasks
- TrapsTest
- StudyScreen
- include
- ChessForge
- NotebookTest.kt
- TeachingStorageTest.kt
- Character
- material
- hooks/knowledge.sh
- Degree
- CoachDetail
- Seating
- .weights
- UpdateActions
- PrivacyTest.kt
- HootStyle
- PieceStyle
- Kind
- Arrival
- Question
- SideChoice
- Reader
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 336 edges
2. `Position` - 304 edges
3. `Side` - 290 edges
4. `Square` - 192 edges
5. `Game` - 169 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 100 edges
8. `MoveReview` - 95 edges
9. `Art` - 93 edges
10. `EngineLine` - 91 edges

## Surprising Connections (you probably didn't know these)
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Repeating the measurement` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `The idea` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt
- `Prepared: language-model text` --references--> `Findings`  [INFERRED]
  docs/ASSESSMENT.md → ui/coach/src/main/kotlin/com/chessforge/coach/Storyteller.kt

## Import Cycles
- None detected.

## Communities (437 total, 268 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.08
Nodes (11): Company(), line(), write(), rememberCoachWriter(), Puns, forge(), AngleSheet(), canTiltBoard() (+3 more)

### Community 1 - "ComputerLevel"
Cohesion: 0.03
Nodes (63): GameSummary, TwinState, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4 (+55 more)

### Community 2 - "EngineLine"
Cohesion: 0.06
Nodes (30): BundledEngineTest, Analyst, Key, Effort, LIVE, REVIEW, THREAT, ChessEngine (+22 more)

### Community 3 - "Square"
Cohesion: 0.05
Nodes (83): Advice, Alternative, Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK (+75 more)

### Community 4 - "Side"
Cohesion: 0.04
Nodes (24): Standing, CastlingRights, Fen, Fault, KING_LEFT_IN_CHECK, KINGS, PAWN_ON_LAST_RANK, TOO_MANY (+16 more)

### Community 5 - "Position"
Cohesion: 0.05
Nodes (26): Witness, Phase, ENDGAME, MIDDLEGAME, OPENING, captured(), Exchange, material() (+18 more)

### Community 6 - "Components.kt"
Cohesion: 0.06
Nodes (45): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), item(), Strength(), Welcome() (+37 more)

### Community 7 - "Cause"
Cohesion: 0.04
Nodes (48): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+40 more)

### Community 8 - "GameActions"
Cohesion: 0.03
Nodes (9): GameActions, BrowseControls(), MoveRow(), StepBack(), StepForward(), handleShortcut(), MovesSheet(), GameActions (+1 more)

### Community 9 - "PracticeViewModelTest"
Cohesion: 0.05
Nodes (21): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+13 more)

### Community 10 - "AppContainer.kt"
Cohesion: 0.06
Nodes (15): GameRepository, played(), PracticeRepository, Storage, StorageQueue, startOfDay(), Topic, LibraryState (+7 more)

### Community 11 - "getvalue"
Cohesion: 0.05
Nodes (16): GameDrop(), mayBeGames(), toIntent(), BoardGalleryTest, ThemeGalleryTest, Bar, column(), curve() (+8 more)

### Community 12 - "Art"
Cohesion: 0.04
Nodes (66): Fallen(), GameOver(), Numbers(), pun(), resultArt(), View, FRIENDS, OPPONENTS (+58 more)

### Community 13 - "Lesson"
Cohesion: 0.05
Nodes (45): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+37 more)

### Community 15 - "StudyRepository"
Cohesion: 0.05
Nodes (18): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, EndgameStage, Answering, Failed (+10 more)

### Community 16 - "LabViewModel.kt"
Cohesion: 0.05
Nodes (17): captureBefore(), RepertoireLine, reactionTo(), EngineUi, LabPanel, ENGINE, MOVES, OPENING (+9 more)

### Community 17 - "Quiet"
Cohesion: 0.07
Nodes (35): RecordActions, Rating, TwinCard(), twinDetail(), EvidenceScreen(), ExampleCard(), Pattern(), Reviewing() (+27 more)

### Community 18 - "Openings"
Cohesion: 0.06
Nodes (18): readMoves(), NamedOpening, OpeningNames, Openings, Continuation, OpeningTree, OpeningWords, NamedVariation (+10 more)

### Community 19 - "PgnGame"
Cohesion: 0.05
Nodes (10): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine, FetchNetwork (+2 more)

### Community 20 - "AppTest.kt"
Cohesion: 0.04
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 21 - "ChessForgeApp.kt"
Cohesion: 0.04
Nodes (32): rememberSaveEverything(), AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute (+24 more)

### Community 22 - "Move"
Cohesion: 0.05
Nodes (33): IllegalMoveException, Move, MoveTree, Branch, Ambush, Crossing, positionKey(), Repertoire (+25 more)

### Community 23 - ".describe"
Cohesion: 0.06
Nodes (30): change(), Diary, LookBack, Stretch, Done, Drill, drill(), ENDGAMES (+22 more)

### Community 24 - "Chessboard.kt"
Cohesion: 0.04
Nodes (7): Finished(), AngleSlider(), CapturePreview(), Shown, Gaze, Hoot(), towards()

### Community 25 - "LabActions"
Cohesion: 0.05
Nodes (15): LabActions, color(), ContinuationRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin, ENGINE (+7 more)

### Community 26 - "ProgressActions"
Cohesion: 0.07
Nodes (28): EvidenceRoute, ProgressActions, Span, MONTH, WEEK, CharacterCard(), tasteNumbers(), Abilities() (+20 more)

### Community 27 - "Step"
Cohesion: 0.06
Nodes (36): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+28 more)

### Community 28 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 29 - "Measure"
Cohesion: 0.07
Nodes (36): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+28 more)

### Community 30 - "BoardStyle"
Cohesion: 0.06
Nodes (42): Notation, FIGURINES, LETTERS, palette(), toBoardStyle(), toCaptureStyle(), toDetail(), toMaterial() (+34 more)

### Community 31 - "JournalEntry"
Cohesion: 0.08
Nodes (16): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalDao (+8 more)

### Community 32 - "BackupTest.kt"
Cohesion: 0.05
Nodes (6): BackupContents, BackupException, Problem, NEWER, UNREADABLE, JournalTest

### Community 33 - "Sound"
Cohesion: 0.05
Nodes (40): clockSound(), Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+32 more)

### Community 34 - "Screens"
Cohesion: 0.09
Nodes (18): AppContainer, Past, actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+10 more)

### Community 35 - "Expressions.kt"
Cohesion: 0.08
Nodes (13): opening(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction, reactionTo(), say() (+5 more)

### Community 37 - "LibraryScreen.kt"
Cohesion: 0.08
Nodes (18): AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), draggable(), GameCard() (+10 more)

### Community 38 - "OpeningGuide"
Cohesion: 0.10
Nodes (20): Memory, Fresh, Teacher, Thought, Advise, LessonMove, LessonOver, Moment (+12 more)

### Community 39 - "Delight.kt"
Cohesion: 0.08
Nodes (15): Confetti(), isCalm(), Paper, Stars(), isTested(), rememberSpeech(), Speech, SpokenText() (+7 more)

### Community 40 - "Trap"
Cohesion: 0.09
Nodes (20): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+12 more)

### Community 41 - "SparringViewModel"
Cohesion: 0.11
Nodes (13): AnswerBook, Answers, BookMove, Counter, Question, SparringStage, Asking, Found (+5 more)

### Community 42 - "Piece"
Cohesion: 0.07
Nodes (24): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+16 more)

### Community 43 - "Game"
Cohesion: 0.10
Nodes (11): ComputerDecision, ClaimDraw, Play, Resign, Game, GameMode, Imported, Character (+3 more)

### Community 44 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 45 - "pieces.py"
Cohesion: 0.08
Nodes (23): bishop(), box(), closed(), cut(), encoded(), foot(), king(), knight() (+15 more)

### Community 47 - "SettingsScreen.kt"
Cohesion: 0.15
Nodes (29): Settings, SoundMode, ALL, GAME, OFF, Angle(), Boards(), BoardSection() (+21 more)

### Community 48 - "OpeningsViewModel.kt"
Cohesion: 0.11
Nodes (7): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, KeptLine, OpeningsUi, OpeningsViewModel

### Community 49 - "BoardDrawing.kt"
Cohesion: 0.08
Nodes (9): checkGlow(), colorOf(), contrastTo(), coordinates(), ground(), outline(), piece(), squares() (+1 more)

### Community 50 - "Deed"
Cohesion: 0.06
Nodes (32): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+24 more)

### Community 51 - "Chessboard"
Cohesion: 0.12
Nodes (13): arrows(), rings(), target(), BoardDiagram(), boardView(), Chessboard(), pieceName(), PromotionPicker() (+5 more)

### Community 52 - "Coach"
Cohesion: 0.10
Nodes (5): Coach, ComputerOpponent, Log, Hint, Talk

### Community 53 - "Try"
Cohesion: 0.10
Nodes (22): depth(), Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY, GUESSING (+14 more)

### Community 54 - "Updater"
Cohesion: 0.13
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 55 - "TwinRepository.kt"
Cohesion: 0.12
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 56 - "GameViewModel"
Cohesion: 0.08
Nodes (7): GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 57 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 58 - "GameUiState"
Cohesion: 0.15
Nodes (29): CoachState, Failed, Silent, Thinking, Warning, ambushContent(), aside(), coachContent() (+21 more)

### Community 59 - "TiltedView"
Cohesion: 0.13
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 60 - "PlayWindowsTest.kt"
Cohesion: 0.14
Nodes (8): TimeControl, PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 61 - ".name"
Cohesion: 0.08
Nodes (9): PonderTest, Counting, Indifferent, Counter, FakeEngine, FakeEngine, MateEngine, FakeEngine (+1 more)

### Community 62 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 63 - "GameRecord"
Cohesion: 0.17
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 64 - "EndgameScreen.kt"
Cohesion: 0.12
Nodes (21): Castling(), EditorScreen(), explanation(), Palette(), PaletteTile(), LabHeader(), LabMenu(), LabScreen() (+13 more)

### Community 65 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 66 - "MainActivity.kt"
Cohesion: 0.09
Nodes (4): DragAndDropTarget, MainActivity, toMoveNotation(), Talking

### Community 67 - "GameScreen"
Cohesion: 0.18
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 68 - "Installer.kt"
Cohesion: 0.08
Nodes (13): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+5 more)

### Community 70 - "PiecePainter.kt"
Cohesion: 0.14
Nodes (7): CarvedPieces, CarvedSet, CarvedView, MaterialSample(), PieceDrawings, piecePainter(), rememberCarvedPieces()

### Community 71 - "ReviewRepository"
Cohesion: 0.15
Nodes (5): ReviewDao, ReviewRepository, GameDecisions, Verdict, JudgedMove

### Community 74 - "HomeActions"
Cohesion: 0.14
Nodes (14): EditorRoute, NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+6 more)

### Community 75 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 77 - "TrainActions"
Cohesion: 0.12
Nodes (9): TrainActions, InTheHead(), percent(), Themes(), Thinking(), TrainActions, TrainScreen(), ThemeUi (+1 more)

### Community 79 - ".search"
Cohesion: 0.16
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 80 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 81 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 83 - "ReminderMode"
Cohesion: 0.12
Nodes (16): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+8 more)

### Community 84 - "GameReview"
Cohesion: 0.11
Nodes (10): GameReview, decodeLines(), movesText(), readable(), toEntity(), overviewActs(), Work, Failed (+2 more)

### Community 85 - "PieceShadowsTest.kt"
Cohesion: 0.13
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 86 - "StudyViewModelTest.kt"
Cohesion: 0.19
Nodes (21): StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`() (+13 more)

### Community 87 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 88 - "BoardTiltTest.kt"
Cohesion: 0.16
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 89 - "BoardMarks"
Cohesion: 0.16
Nodes (8): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark, TalkWriter

### Community 90 - "ReminderUi.kt"
Cohesion: 0.11
Nodes (10): EnginePanel(), EngineRow(), Future(), SideBySide(), TwoBoards(), playTune(), rememberAsking(), ReminderQuestion() (+2 more)

### Community 91 - "answers.py"
Cohesion: 0.11
Nodes (11): chance(), Engine, key(), lines(), main(), work(), write(), number() (+3 more)

### Community 92 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 93 - "Mood"
Cohesion: 0.07
Nodes (28): hintActs(), resultActs(), reviewActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING (+20 more)

### Community 95 - ".leave"
Cohesion: 0.12
Nodes (6): EntryActions, LabRoute, NotesActions, Note, NotesActions, EntryActions

### Community 98 - "Settings.kt"
Cohesion: 0.10
Nodes (7): SettingsRepository, Keys, TalkingPace, QUICK, SLOW, USUAL, SettingsViewModel

### Community 99 - "ChessForgeDatabase"
Cohesion: 0.16
Nodes (8): ChessForgeDatabase, GameEntity, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity

### Community 100 - "RecordViewModel"
Cohesion: 0.12
Nodes (3): RecordViewModel, Everything, RecordTest

### Community 101 - "Measuring.kt"
Cohesion: 0.14
Nodes (14): Estimate, Norm, check(), decisions(), decode(), encode(), fit(), lapses() (+6 more)

### Community 102 - "MoveReview"
Cohesion: 0.18
Nodes (19): WinChance, isMated(), isMating(), MoveReview, Observation, advanced(), Decision, earlyQueen() (+11 more)

### Community 104 - "Phrasebook"
Cohesion: 0.11
Nodes (14): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+6 more)

### Community 106 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 107 - "Capture"
Cohesion: 0.21
Nodes (12): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+4 more)

### Community 110 - "ChessForgeApplication.kt"
Cohesion: 0.12
Nodes (9): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner (+1 more)

### Community 111 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 112 - ".new"
Cohesion: 0.24
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 113 - "Version"
Cohesion: 0.15
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 114 - "WithSounds"
Cohesion: 0.13
Nodes (4): ComponentSoundsTest, Sounds, WithSounds(), SoundsTest

### Community 116 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 117 - "Updates.kt"
Cohesion: 0.13
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 120 - "Theme.kt"
Cohesion: 0.11
Nodes (5): Working here, Language, spokenOpening(), digits(), style()

### Community 121 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 122 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 125 - "BoardSurface.kt"
Cohesion: 0.15
Nodes (5): 4. Screens and navigation, BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 126 - "UciEngine"
Cohesion: 0.15
Nodes (6): UciEngine, main(), Judge, main(), Tally, review()

### Community 127 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 128 - "StudyWindowsTest.kt"
Cohesion: 0.12
Nodes (3): StudyWindowsTest, TaskTextTest, Window

### Community 129 - "SoundPlayer"
Cohesion: 0.15
Nodes (8): 3. Technology and dependencies, Mouth, SoundPlayer, Throat, EXCITED, HOOTING, TINY, WOBBLY

### Community 130 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 131 - "JournalTheme"
Cohesion: 0.11
Nodes (3): JournalActions, JournalTheme, JournalThemesTest

### Community 135 - "MistakesScreen"
Cohesion: 0.16
Nodes (5): PracticeRoute, MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 136 - "TeacherTest"
Cohesion: 0.17
Nodes (3): TeacherTest, Memory, EngineSettings

### Community 137 - "Throat.kt"
Cohesion: 0.23
Nodes (7): evened(), hooting(), Melody, periods(), Recording, say(), smoothed()

### Community 138 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 139 - "PieceContrastTest.kt"
Cohesion: 0.19
Nodes (3): BoardPaletteTest, PieceContrastTest, Edge

### Community 142 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 143 - ".parseUci"
Cohesion: 0.29
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 144 - "Twin"
Cohesion: 0.19
Nodes (3): Habits, Choice, Twin

### Community 149 - "ProcessLauncher"
Cohesion: 0.18
Nodes (5): EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, BundledStockfish

### Community 150 - "Count"
Cohesion: 0.24
Nodes (11): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+3 more)

### Community 151 - "PhoneReader"
Cohesion: 0.16
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 152 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 153 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 158 - "TipFinder"
Cohesion: 0.27
Nodes (3): findTips(), Tip, TipFinder

### Community 160 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 162 - "SparringUi"
Cohesion: 0.18
Nodes (7): SparringRow, SparringsUi, SparringsViewModel, Choice, Known, Reply, SparringUi

### Community 163 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 167 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 169 - "Composable"
Cohesion: 0.24
Nodes (13): Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), MoveCell(), Moves(), PlayerName() (+5 more)

### Community 171 - "checks.yml"
Cohesion: 0.12
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 179 - "TwinLab.kt"
Cohesion: 0.34
Nodes (11): check(), learn(), look(), main(), readSamples(), Sample, Score, score() (+3 more)

### Community 180 - "Meaning"
Cohesion: 0.16
Nodes (12): PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), Meaning, CAREFUL, GOOD (+4 more)

### Community 183 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 184 - "GameText.kt"
Cohesion: 0.32
Nodes (12): drawOffer(), notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+4 more)

### Community 187 - "Coaching"
Cohesion: 0.19
Nodes (7): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, VersusComputer

### Community 188 - "README.md"
Cohesion: 0.22
Nodes (6): ChessForge, The knowledge base must always fit the code, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 192 - "Leanings.kt"
Cohesion: 0.40
Nodes (9): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+1 more)

### Community 194 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 199 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 200 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 201 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 203 - "BoardTexture"
Cohesion: 0.17
Nodes (12): BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE, MARBLE (+4 more)

### Community 205 - "GameEntity.kt"
Cohesion: 0.31
Nodes (8): beginning(), mode(), result(), timeControl(), toEntity(), toRecord(), toSummary(), words()

### Community 208 - "Level"
Cohesion: 0.22
Nodes (8): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, habit(), MeasureText

### Community 209 - "ChessForge: assessment and plan"
Cohesion: 0.18
Nodes (11): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+3 more)

### Community 215 - "Look"
Cohesion: 0.29
Nodes (3): choices(), decisionsOf(), Look

### Community 216 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 221 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 223 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 225 - "Quality"
Cohesion: 0.25
Nodes (6): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE

### Community 227 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 230 - "StudyScreen"
Cohesion: 0.39
Nodes (6): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen()

### Community 231 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 232 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 236 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 237 - "material"
Cohesion: 0.43
Nodes (6): glass(), material(), between(), math_of(), node(), steps()

### Community 238 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 239 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 240 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 241 - "Seating"
Cohesion: 0.33
Nodes (5): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS

### Community 242 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 246 - "HootStyle"
Cohesion: 0.40
Nodes (5): HootStyle, EXCITED, HOOTING, TINY, WOBBLY

### Community 247 - "PieceStyle"
Cohesion: 0.40
Nodes (5): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON

### Community 248 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 249 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 250 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 251 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 253 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **739 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+734 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1554 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **268 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Position` connect `Position` to `GamePanels.kt`, `ComputerLevel`, `EngineLine`, `Square`, `Side`, `Components.kt`, `Cause`, `PracticeViewModelTest`, `AppContainer.kt`, `getvalue`, `Art`, `LabViewModel.kt`, `Openings`, `PgnGame`, `AppTest.kt`, `ChessForgeApp.kt`, `Move`, `Chessboard.kt`, `Step`, `BoardStyle`, `JournalEntry`, `BackupTest.kt`, `Screens`, `ChessboardTest.kt`, `OpeningGuide`, `Trap`, `SparringViewModel`, `Piece`, `Game`, `CoachWriter`, `SettingsScreen.kt`, `Chessboard`, `RetoldTest.kt`, `GameUiState`, `EndgameScreen.kt`, `ChessForgeTheme`, `.search`, `CoachTest`, `StudyViewModelTest.kt`, `BoardTiltTest.kt`, `ChessForgeDatabase.kt`, `MoveReview`, `BoardInput`, `.new`, `CoachWriterTest`, `StudyWindowsTest.kt`, `.parse`, `.compose`, `Twin`, `TipFinder`, `StockfishIntegrationTest`, `SparringUi`, `StyledCharacterTest`, `.of`, `ReviewTest`, `TwinLab.kt`, `.load`, `EditorScreenTest.kt`, `GameEntity.kt`, `TestGames`, `TrapsTest`, `NotebookTest.kt`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _739 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08012698412698413 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `ComputerLevel`, `EngineLine`, `Square`, `Side`, `Position`, `Components.kt`, `GameActions`, `PracticeViewModelTest`, `AppContainer.kt`, `getvalue`, `Art`, `StudyRepository`, `LabViewModel.kt`, `Openings`, `PgnGame`, `AppTest.kt`, `ChessForgeApp.kt`, `Chessboard.kt`, `LabActions`, `Step`, `BoardStyle`, `BackupTest.kt`, `ChessboardTest.kt`, `OpeningGuide`, `Trap`, `SparringViewModel`, `Piece`, `Game`, `CoachWriter`, `OpeningsViewModel.kt`, `Chessboard`, `Coach`, `TwinRepository.kt`, `GameViewModel`, `GameUiState`, `.name`, `EndgameScreen.kt`, `GameSession`, `.search`, `GameReview`, `StudyViewModelTest.kt`, `BoardTiltTest.kt`, `BoardMarks`, `ReminderUi.kt`, `Measuring.kt`, `MoveReview`, `BoardInput`, `StudyActions`, `.new`, `EndgameActions`, `SparringViewModelTest`, `StudyWindowsTest.kt`, `SparringActions`, `.compose`, `.parseUci`, `Twin`, `TipFinder`, `.play`, `SparringUi`, `TwinLab.kt`, `OwnMarks.kt`, `OpeningsActions`, `PuzzleScore.kt`, `PersistenceTest.kt`, `EndgameWindowsTest.kt`, `GameEntity.kt`, `NotebookTest.kt`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Should `ComputerLevel` be split into smaller, more focused modules?**
  _Cohesion score 0.034043169636389974 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `GamePanels.kt`, `EngineLine`, `Square`, `Position`, `Components.kt`, `PracticeViewModelTest`, `AppContainer.kt`, `getvalue`, `Art`, `AppTest`, `LabViewModel.kt`, `Openings`, `PgnGame`, `AppTest.kt`, `ChessForgeApp.kt`, `Move`, `Chessboard.kt`, `LabActions`, `Step`, `BoardStyle`, `BackupTest.kt`, `Screens`, `Expressions.kt`, `ChessboardTest.kt`, `LibraryScreen.kt`, `OpeningGuide`, `Trap`, `SparringViewModel`, `Piece`, `Game`, `CoachWriter`, `SettingsScreen.kt`, `OpeningsViewModel.kt`, `BoardDrawing.kt`, `Chessboard`, `Coach`, `GameUiState`, `TiltedView`, `PlayWindowsTest.kt`, `.runTest`, `EndgameScreen.kt`, `GameScreen`, `PiecePainter.kt`, `ChessForgeTheme`, `GameSession`, `CoachTest`, `GameSoundsTest.kt`, `GameReview`, `PieceShadowsTest.kt`, `BoardTiltTest.kt`, `BoardMarks`, `ReminderUi.kt`, `Mood`, `ChessForgeDatabase.kt`, `ChessForgeDatabase`, `Measuring.kt`, `MoveReview`, `.new`, `RemindersInAppTest.kt`, `SparringViewModelTest`, `UciEngine`, `StudyWindowsTest.kt`, `ExpressionsTest`, `TeacherTest`, `.compose`, `LabViewModelTest`, `.read`, `TipFinder`, `SparringUi`, `EndReason`, `Composable`, `TwinLab.kt`, `GameText.kt`, `Coaching`, `PersistenceTest.kt`, `GameEntity.kt`, `StrategyTest`, `Look`, `Quality`, `NotebookTest.kt`, `TeachingStorageTest.kt`, `Seating`, `SideChoice`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.058020989505247374 - nodes in this community are weakly interconnected._