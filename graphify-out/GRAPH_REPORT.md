# Graph Report - ChessForge (2027-01-01)

## Corpus Check
- 439 files · ~391,205 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 114 file(s) not represented in the graph (top: .xml 95, .tsv 5, .ttf 5)

## Summary
- 7475 nodes · 24395 edges · 447 communities (161 shown, 286 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1274 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `74849484`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Game
- GamePanels.kt
- Side
- Components.kt
- AppContainer.kt
- EngineLine
- Move
- LabViewModel.kt
- ComputerLevel
- CoachWriter
- ProgressScreen.kt
- GameFiles.kt
- GameMode
- MoveReview
- Measure
- getvalue
- Lesson
- Chessboard.kt
- ProgressViewModel.kt
- ChessForgeApp.kt
- Sound
- Outcome
- Cause
- AppTest
- GameViewModel
- SparringViewModel.kt
- NoActions
- StudyViewModel.kt
- Expressions.kt
- ReviewRepository
- sounds.py
- PracticeViewModelTest
- Delight.kt
- GameUiState
- SettingsScreen.kt
- Chessboard
- pieces.py
- Art
- Reminders.kt
- Square
- EndgameViewModel
- .ui
- Settings.kt
- Cue
- planToday
- ScreensTest.kt
- JournalEntry
- Theme.kt
- BoardStyle.kt
- BoardDrawing.kt
- TiltedView
- Benchmarks.kt
- Screens
- Count
- TwinRepository.kt
- Installer.kt
- TrainScreen.kt
- Line
- LabActions
- Updater
- Take
- ChessForgeTheme
- MainActivity.kt
- PiecePainter.kt
- GameSessionTest
- AppTest.kt
- Storage
- Deed
- .runTest
- PositionTest
- LabViewModelTest
- RemindersTest.kt
- HomeActions
- SoundsInAppTest.kt
- LibraryScreen.kt
- Charts.kt
- CoachTest
- UciEngine
- UpdaterTest
- .leave
- Appearance.kt
- HootArtist
- SoundPlayerTest.kt
- UciEngineTest
- answers.py
- Twin
- StudyActions
- CaptureScene.kt
- Rig
- Call
- ReviewEntities.kt
- JournalRepository
- ReviewDao
- sqrt
- Mood
- UpdatesTest.kt
- EnglishTest.kt
- PlayerModelTest
- NotebookRepository
- UpdateSettings
- SoundPlayer
- boards.py
- ProgressActions
- RetoldTest.kt
- Strategy
- ExpressionsTest
- PracticeScreen
- SparringActions
- Version
- BoardInput
- CoachWriterTest
- TalkTest.kt
- EndgameActions
- GameActions
- ChessForgeApplication.kt
- Updates.kt
- StyledCharacterTest
- BoardColors
- BoardTiltTest
- PracticeEntities.kt
- Judge
- Trait
- SparringViewModelTest
- release.yml
- RemindersInAppTest.kt
- BoardSurface.kt
- Piece
- PhoneReader.kt
- .end
- NewGameTest.kt
- BuildHostEngine
- TeachingRepository.kt
- Academy.kt
- .load
- GameScreen
- checks.yml
- steps
- Phrasebook
- .parseUci
- .parse
- .read
- TableArtist
- README.md
- ColorThemes.kt
- Quality
- .compose
- .new
- Span
- knowledge.yml
- Reading.kt
- .parse
- UciMessage
- CaptureSceneTest
- MoveSoundTest
- Aloud
- WindowsTest
- TeacherTest
- Throat.kt
- sample_people.py
- HootAliveTest.kt
- .of
- StudySoundsTest.kt
- SparringsScreen.kt
- BoardSurfaceTest.kt
- ReleaseFeed.kt
- .`a backup brings everything to another device`
- .search
- EndReason
- Step
- solve
- TwinCardTest.kt
- TiltedBoardTest
- Storage.kt
- SoundPlayer.kt
- Look
- StudyUi
- Ground
- TwinLab.kt
- UpdateJob.kt
- BoardFactsTest
- ReviewTest
- StudyKind
- steps
- OwnMarks.kt
- ThroatTest
- .parse
- TwinStorageTest
- AnswersTest
- Leanings.kt
- ProfileTest
- EnginePanel
- steps
- ComponentSoundsTest.kt
- ColorThemesTest
- VoiceTest
- OpeningsActions
- GameLayout
- PuzzleScore.kt
- Question
- CarvedStyle
- .load
- EndgameWindowsTest.kt
- tests
- .layout
- .lapse
- SparringWindowsTest
- reactionTo
- Next
- StudyWindowsTest.kt
- AmbushCardTest.kt
- .game
- BoardPaletteTest.kt
- StorytellerTest
- Portrait.kt
- PieceContrastTest.kt
- StrategyTest
- PerftTest
- ChessForge: assessment and plan
- Roadmap
- MoveNotation
- EndgamesScreen
- .of
- .format
- Look
- .traits
- The player model
- Stage
- CapturePreviewTest
- WarmUpTest
- CaptureAnimation
- .tasks
- TrapsTest
- Hinges.kt
- LabPanel
- TaskTextTest.kt
- DragAndDropTarget
- hooks/knowledge.sh
- JournalThemesTest
- .weights
- .game
- UpdateActions
- PrivacyTest.kt
- Persona
- .all
- Goal
- .make
- Question
- SideChoice
- Reader
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 336 edges
2. `Position` - 302 edges
3. `Side` - 288 edges
4. `Square` - 191 edges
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

## Communities (447 total, 286 thin omitted)

### Community 0 - "Game"
Cohesion: 0.03
Nodes (50): Coach, ComputerOpponent, Log, CoachState, Failed, Hint, Silent, Talk (+42 more)

### Community 1 - "GamePanels.kt"
Cohesion: 0.07
Nodes (18): greeting(), clockText(), line(), write(), Puns, forge(), sentences(), AngleSheet() (+10 more)

### Community 2 - "Side"
Cohesion: 0.03
Nodes (40): Random, findTips(), Tip, Advise, CastlingRights, Fen, FenException, PieceType (+32 more)

### Community 3 - "Components.kt"
Cohesion: 0.05
Nodes (55): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Found(), ImportScreen(), problem() (+47 more)

### Community 4 - "AppContainer.kt"
Cohesion: 0.04
Nodes (18): Analyst, Phase, ENDGAME, MIDDLEGAME, OPENING, BackupException, Problem, NEWER (+10 more)

### Community 5 - "EngineLine"
Cohesion: 0.05
Nodes (28): BundledEngineTest, WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine (+20 more)

### Community 6 - "Move"
Cohesion: 0.05
Nodes (30): captured(), Exchange, material(), Structure, IllegalMoveException, Move, MoveTree, Position (+22 more)

### Community 7 - "LabViewModel.kt"
Cohesion: 0.04
Nodes (23): readMoves(), NamedOpening, OpeningNames, Continuation, OpeningTree, OpeningWords, NamedVariation, Variations (+15 more)

### Community 8 - "ComputerLevel"
Cohesion: 0.04
Nodes (56): TwinState, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5 (+48 more)

### Community 9 - "CoachWriter"
Cohesion: 0.06
Nodes (21): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING, Haul (+13 more)

### Community 10 - "ProgressScreen.kt"
Cohesion: 0.07
Nodes (41): RecordActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence(), Habits() (+33 more)

### Community 11 - "GameFiles.kt"
Cohesion: 0.05
Nodes (12): GameFiles, Pgn, Branch, PgnGame, PgnProblem, PgnReader, Node, Reader (+4 more)

### Community 12 - "GameMode"
Cohesion: 0.06
Nodes (55): captureBefore(), beginning(), mode(), PlayedMoves, result(), timeControl(), toRecord(), toSummary() (+47 more)

### Community 13 - "MoveReview"
Cohesion: 0.06
Nodes (34): Advice, Alternative, Threat, Key, Effort, LIVE, REVIEW, THREAT (+26 more)

### Community 14 - "Measure"
Cohesion: 0.05
Nodes (50): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+42 more)

### Community 15 - "getvalue"
Cohesion: 0.08
Nodes (6): GameDrop(), mayBeGames(), toIntent(), BoardGalleryTest, ThemeGalleryTest, ArrowsTest

### Community 16 - "Lesson"
Cohesion: 0.07
Nodes (37): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+29 more)

### Community 17 - "Chessboard.kt"
Cohesion: 0.04
Nodes (14): EditorScreen(), explanation(), Palette(), PaletteTile(), CapturePreview(), Shown, BoardTouch, boardView() (+6 more)

### Community 18 - "ProgressViewModel.kt"
Cohesion: 0.06
Nodes (20): GameRepository, GameSummary, played(), RepertoireLine, PracticeRepository, StorageQueue, KeptLine, OpeningsUi (+12 more)

### Community 19 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (32): AmbushesRoute, EditorRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute (+24 more)

### Community 20 - "Sound"
Cohesion: 0.05
Nodes (43): clockSound(), Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+35 more)

### Community 21 - "Outcome"
Cohesion: 0.08
Nodes (19): LessonEntity, StudyDao, StudyRepository, TryEntity, StudyStorageTest, Outcome, ALONE, SHOWN (+11 more)

### Community 22 - "Cause"
Cohesion: 0.07
Nodes (24): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+16 more)

### Community 24 - "GameViewModel"
Cohesion: 0.06
Nodes (9): GameSession, GameStore, GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog (+1 more)

### Community 25 - "SparringViewModel.kt"
Cohesion: 0.10
Nodes (20): AnswerBook, Crossing, Answers, BookMove, Counter, Question, positionKey(), Choice (+12 more)

### Community 27 - "StudyViewModel.kt"
Cohesion: 0.08
Nodes (30): Rating, Problems, depth(), Try, accuracy(), calibration(), Confidence, CERTAIN (+22 more)

### Community 28 - "Expressions.kt"
Cohesion: 0.07
Nodes (17): Company(), aside(), isHeard(), opening(), toOwnMove(), toTheirMove(), whileWaiting(), asideContent() (+9 more)

### Community 29 - "ReviewRepository"
Cohesion: 0.07
Nodes (19): MistakesActions, Example, ReviewRepository, JudgedMove, Mastery, LEARNING, MASTERED, NEW (+11 more)

### Community 30 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 31 - "PracticeViewModelTest"
Cohesion: 0.09
Nodes (14): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+6 more)

### Community 32 - "Delight.kt"
Cohesion: 0.07
Nodes (22): Confetti(), isCalm(), Paper, ProgressLine(), Stars(), isTested(), rememberSpeech(), Speech (+14 more)

### Community 33 - "GameUiState"
Cohesion: 0.08
Nodes (34): Ambush, Ambushes, Entry, openingLine(), overviewText(), reviewContent(), turningPoint(), overviewActs() (+26 more)

### Community 34 - "SettingsScreen.kt"
Cohesion: 0.11
Nodes (26): Settings, playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write(), Angle(), Boards() (+18 more)

### Community 35 - "Chessboard"
Cohesion: 0.07
Nodes (28): LabHeader(), LabMenu(), LabScreen(), title(), Future(), SideBySide(), TwoBoards(), Unfinished() (+20 more)

### Community 36 - "pieces.py"
Cohesion: 0.07
Nodes (29): bishop(), box(), closed(), cut(), encoded(), foot(), glass(), king() (+21 more)

### Community 37 - "Art"
Cohesion: 0.04
Nodes (48): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+40 more)

### Community 38 - "Reminders.kt"
Cohesion: 0.09
Nodes (11): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+3 more)

### Community 39 - "Square"
Cohesion: 0.11
Nodes (5): Witness, LapseFinder, TipFinder, WarmUp, Square

### Community 40 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 41 - ".ui"
Cohesion: 0.13
Nodes (3): GameSoundsTest, TestGames, Talking

### Community 42 - "Settings.kt"
Cohesion: 0.06
Nodes (18): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, HootStyle, EXCITED (+10 more)

### Community 43 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 44 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 45 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 46 - "JournalEntry"
Cohesion: 0.08
Nodes (14): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+6 more)

### Community 47 - "Theme.kt"
Cohesion: 0.07
Nodes (14): Working here, Language, spokenOpening(), ForgeColors, Meaning, CAREFUL, GOOD, LEARNED (+6 more)

### Community 48 - "BoardStyle.kt"
Cohesion: 0.06
Nodes (31): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+23 more)

### Community 49 - "BoardDrawing.kt"
Cohesion: 0.09
Nodes (9): checkGlow(), colorOf(), contrastTo(), coordinates(), outline(), piece(), squares(), target() (+1 more)

### Community 50 - "TiltedView"
Cohesion: 0.13
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 51 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 52 - "Screens"
Cohesion: 0.12
Nodes (16): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+8 more)

### Community 53 - "Count"
Cohesion: 0.10
Nodes (20): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+12 more)

### Community 54 - "TwinRepository.kt"
Cohesion: 0.12
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 55 - "Installer.kt"
Cohesion: 0.08
Nodes (15): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+7 more)

### Community 56 - "TrainScreen.kt"
Cohesion: 0.13
Nodes (11): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+3 more)

### Community 57 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 59 - "Updater"
Cohesion: 0.13
Nodes (8): Release, ReleaseFeed, Updater, Available, Failed, Installing, None, Ready

### Community 60 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 61 - "ChessForgeTheme"
Cohesion: 0.22
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 62 - "MainActivity.kt"
Cohesion: 0.08
Nodes (6): MainActivity, SoundMode, ALL, GAME, OFF, Gaze

### Community 63 - "PiecePainter.kt"
Cohesion: 0.13
Nodes (7): CarvedPieces, CarvedSet, CarvedView, MaterialSample(), PieceDrawings, piecePainter(), rememberCarvedPieces()

### Community 64 - "GameSessionTest"
Cohesion: 0.24
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 66 - "Storage"
Cohesion: 0.10
Nodes (3): ChessForgeDatabase, GameDao, Storage

### Community 67 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 71 - "RemindersTest.kt"
Cohesion: 0.14
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 72 - "HomeActions"
Cohesion: 0.15
Nodes (13): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Professor() (+5 more)

### Community 74 - "LibraryScreen.kt"
Cohesion: 0.10
Nodes (6): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), AngleSlider()

### Community 75 - "Charts.kt"
Cohesion: 0.10
Nodes (10): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+2 more)

### Community 76 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 77 - "UciEngine"
Cohesion: 0.11
Nodes (6): ProcessLauncher, UciEngine, main(), main(), review(), BundledStockfish

### Community 79 - ".leave"
Cohesion: 0.11
Nodes (6): EntryActions, LabRoute, NotesActions, Note, NotesActions, EntryActions

### Community 81 - "Appearance.kt"
Cohesion: 0.08
Nodes (28): Notation, FIGURINES, LETTERS, PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON (+20 more)

### Community 82 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 84 - "UciEngineTest"
Cohesion: 0.17
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 85 - "answers.py"
Cohesion: 0.11
Nodes (11): chance(), Engine, key(), lines(), main(), work(), write(), number() (+3 more)

### Community 86 - "Twin"
Cohesion: 0.13
Nodes (9): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Choice (+1 more)

### Community 88 - "CaptureScene.kt"
Cohesion: 0.20
Nodes (13): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+5 more)

### Community 90 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 91 - "ReviewEntities.kt"
Cohesion: 0.15
Nodes (10): GameEntity, toEntity(), FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity (+2 more)

### Community 92 - "JournalRepository"
Cohesion: 0.17
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 94 - "sqrt"
Cohesion: 0.12
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 95 - "Mood"
Cohesion: 0.07
Nodes (27): hintActs(), resultActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 99 - "NotebookRepository"
Cohesion: 0.19
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 100 - "UpdateSettings"
Cohesion: 0.13
Nodes (19): UpdateMode, AUTOMATIC, OFF, TELL, UpdateState, Checking, Downloading, Arrival (+11 more)

### Community 101 - "SoundPlayer"
Cohesion: 0.14
Nodes (9): 3. Technology and dependencies, Mouth, SoundPlayer, Sounds, Throat, EXCITED, HOOTING, TINY (+1 more)

### Community 102 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 103 - "ProgressActions"
Cohesion: 0.08
Nodes (3): EvidenceRoute, PracticeRoute, ProgressActions

### Community 104 - "RetoldTest.kt"
Cohesion: 0.15
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 105 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 106 - "ExpressionsTest"
Cohesion: 0.27
Nodes (3): Seen, reactionTo(), ExpressionsTest

### Community 107 - "PracticeScreen"
Cohesion: 0.15
Nodes (8): buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), NoPracticeActions

### Community 109 - "Version"
Cohesion: 0.15
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 113 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 114 - "GameActions"
Cohesion: 0.11
Nodes (10): ambushContent(), coachContent(), currentMarks(), currentRemark(), reminder(), talkActions(), gameButtons(), handleShortcut() (+2 more)

### Community 115 - "ChessForgeApplication.kt"
Cohesion: 0.13
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 116 - "Updates.kt"
Cohesion: 0.13
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 118 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 119 - "BoardTiltTest"
Cohesion: 0.20
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 120 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 121 - "Judge"
Cohesion: 0.15
Nodes (3): EndgamesTest, Judge, RepertoireTest

### Community 122 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 124 - "release.yml"
Cohesion: 0.09
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 126 - "BoardSurface.kt"
Cohesion: 0.16
Nodes (5): 4. Screens and navigation, BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 127 - "Piece"
Cohesion: 0.12
Nodes (16): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+8 more)

### Community 128 - "PhoneReader.kt"
Cohesion: 0.16
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 130 - "NewGameTest.kt"
Cohesion: 0.17
Nodes (6): Experience, NEW, OFTEN, RULES, SOMETIMES, NewGameTest

### Community 132 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 133 - "Academy.kt"
Cohesion: 0.20
Nodes (14): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+6 more)

### Community 135 - "GameScreen"
Cohesion: 0.31
Nodes (6): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 136 - "checks.yml"
Cohesion: 0.10
Nodes (20): concurrency, cancel-in-progress, group, defaults, run, jobs, map, name (+12 more)

### Community 137 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 138 - "Phrasebook"
Cohesion: 0.16
Nodes (6): 6. AI coaching architecture, Built, Prepared: language-model text, Phrasebook, Deck, PhrasebookTest

### Community 139 - ".parseUci"
Cohesion: 0.29
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 142 - "TableArtist"
Cohesion: 0.20
Nodes (4): ground(), rememberTableArtist(), TableArtist, Standing

### Community 143 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Build, ChessForge, Knowledge base, Languages, Layout, Licences (+4 more)

### Community 144 - "ColorThemes.kt"
Cohesion: 0.16
Nodes (13): toColorTheme(), colors(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+5 more)

### Community 145 - "Quality"
Cohesion: 0.14
Nodes (17): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, isThirdInARow(), Milestone (+9 more)

### Community 146 - ".compose"
Cohesion: 0.18
Nodes (6): Fault, KING_LEFT_IN_CHECK, KINGS, PAWN_ON_LAST_RANK, TOO_MANY, MoveTreeTest

### Community 148 - "Span"
Cohesion: 0.26
Nodes (4): Span, MONTH, WEEK, LookBackTest

### Community 149 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 150 - "Reading.kt"
Cohesion: 0.27
Nodes (15): Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing(), kingInCentre(), readGame() (+7 more)

### Community 152 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 157 - "TeacherTest"
Cohesion: 0.22
Nodes (3): TeacherTest, Memory, EngineSettings

### Community 158 - "Throat.kt"
Cohesion: 0.32
Nodes (7): evened(), hooting(), Melody, periods(), Recording, say(), smoothed()

### Community 159 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 161 - ".of"
Cohesion: 0.20
Nodes (15): isOpenFile(), isPassedPawn(), MoveFact, ActivatesKing, Attacks, Castles, Develops, GivesCheck (+7 more)

### Community 163 - "SparringsScreen.kt"
Cohesion: 0.24
Nodes (6): knownText(), orSpace(), SparringRow, SparringsScreen(), SparringsUi, SparringsViewModel

### Community 166 - ".`a backup brings everything to another device`"
Cohesion: 0.25
Nodes (3): BackupContents, BackupTest, Device

### Community 168 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 170 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 173 - "Storage.kt"
Cohesion: 0.20
Nodes (3): EngineLauncher, EngineTransport, ProcessTransport

### Community 175 - "Look"
Cohesion: 0.13
Nodes (15): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+7 more)

### Community 176 - "StudyUi"
Cohesion: 0.22
Nodes (10): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), StudyState, Loading (+2 more)

### Community 177 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 178 - "TwinLab.kt"
Cohesion: 0.34
Nodes (11): check(), learn(), look(), main(), readSamples(), Sample, Score, score() (+3 more)

### Community 182 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 183 - "steps"
Cohesion: 0.18
Nodes (14): FOLDERS, TASK, steps, env, if, name, run, uses (+6 more)

### Community 189 - "Leanings.kt"
Cohesion: 0.40
Nodes (9): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+1 more)

### Community 191 - "EnginePanel"
Cohesion: 0.29
Nodes (8): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Panel()

### Community 192 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 197 - "GameLayout"
Cohesion: 0.36
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 198 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 199 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 200 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 203 - "tests"
Cohesion: 0.17
Nodes (12): folders, key, part, task, tests, include, fail-fast, matrix (+4 more)

### Community 208 - "Next"
Cohesion: 0.36
Nodes (7): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status()

### Community 218 - "ChessForge: assessment and plan"
Cohesion: 0.20
Nodes (10): 10. Testing strategy, 1. Repository assessment, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup, Chess Twin (+2 more)

### Community 219 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 220 - "MoveNotation"
Cohesion: 0.22
Nodes (10): Origin, ENGINE, GAME, OWN, Passage, passages(), Token, MoveNotation (+2 more)

### Community 221 - "EndgamesScreen"
Cohesion: 0.36
Nodes (7): AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage(), status()

### Community 223 - ".format"
Cohesion: 0.31
Nodes (6): blindWords(), hint(), line(), pieces(), placeWords(), taskWords()

### Community 226 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 227 - "Stage"
Cohesion: 0.22
Nodes (9): Stage, AlmostRight, Checking, Done, Predicting, Reading, Sure, Thinking (+1 more)

### Community 230 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 235 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 238 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 240 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 247 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 249 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 250 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 259 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **739 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+734 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1552 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **286 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `Game`, `GamePanels.kt`, `Components.kt`, `AppContainer.kt`, `EngineLine`, `Move`, `LabViewModel.kt`, `CoachWriter`, `GameFiles.kt`, `GameMode`, `MoveReview`, `getvalue`, `Chessboard.kt`, `ProgressViewModel.kt`, `ChessForgeApp.kt`, `GameViewModel`, `SparringViewModel.kt`, `StudyViewModel.kt`, `Expressions.kt`, `PracticeViewModelTest`, `GameUiState`, `SettingsScreen.kt`, `Chessboard`, `Square`, `.ui`, `ScreensTest.kt`, `BoardStyle.kt`, `BoardDrawing.kt`, `TiltedView`, `Line`, `ChessForgeTheme`, `PiecePainter.kt`, `GameSessionTest`, `AppTest.kt`, `Storage`, `LabViewModelTest`, `LibraryScreen.kt`, `CoachTest`, `ChessboardTest.kt`, `CaptureScene.kt`, `ReviewEntities.kt`, `Mood`, `NotebookRepository`, `ExpressionsTest`, `RemindersInAppTest.kt`, `Piece`, `Academy.kt`, `GameScreen`, `.read`, `Quality`, `.compose`, `Reading.kt`, `TeacherTest`, `.of`, `SparringsScreen.kt`, `Step`, `TiltedBoardTest`, `Look`, `TwinLab.kt`, `StrategyTest`, `.format`, `Look`, `SideChoice`, `.keep`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _739 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.031699779249448126 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `Game`, `GamePanels.kt`, `Side`, `Components.kt`, `AppContainer.kt`, `EngineLine`, `LabViewModel.kt`, `CoachWriter`, `GameFiles.kt`, `GameMode`, `MoveReview`, `getvalue`, `Chessboard.kt`, `ProgressViewModel.kt`, `ChessForgeApp.kt`, `SparringViewModel.kt`, `StudyViewModel.kt`, `PracticeViewModelTest`, `GameUiState`, `SettingsScreen.kt`, `Chessboard`, `Square`, `.ui`, `ScreensTest.kt`, `JournalEntry`, `BoardStyle.kt`, `Line`, `ChessForgeTheme`, `CoachTest`, `ChessboardTest.kt`, `UciEngineTest`, `Twin`, `CaptureScene.kt`, `JournalRepository`, `RetoldTest.kt`, `BoardInput`, `CoachWriterTest`, `StyledCharacterTest`, `Judge`, `Piece`, `Academy.kt`, `.parse`, `Quality`, `.compose`, `.new`, `.parse`, `CaptureSceneTest`, `MoveSoundTest`, `.of`, `SparringsScreen.kt`, `.search`, `Step`, `StudyUi`, `TwinLab.kt`, `ReviewTest`, `AnswersTest`, `.lapse`, `PerftTest`, `.format`, `TrapsTest`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06824254881808839 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `Game`, `GamePanels.kt`, `Side`, `Components.kt`, `AppContainer.kt`, `EngineLine`, `LabViewModel.kt`, `CoachWriter`, `GameFiles.kt`, `GameMode`, `MoveReview`, `getvalue`, `Chessboard.kt`, `ProgressViewModel.kt`, `ChessForgeApp.kt`, `GameViewModel`, `SparringViewModel.kt`, `NoActions`, `StudyViewModel.kt`, `ReviewRepository`, `PracticeViewModelTest`, `GameUiState`, `Chessboard`, `Square`, `EndgameViewModel`, `BoardStyle.kt`, `TwinRepository.kt`, `Line`, `LabActions`, `AppTest.kt`, `ChessboardTest.kt`, `UciEngineTest`, `Twin`, `StudyActions`, `CaptureScene.kt`, `NotebookRepository`, `PracticeScreen`, `SparringActions`, `BoardInput`, `EndgameActions`, `Judge`, `SparringViewModelTest`, `Academy.kt`, `.parseUci`, `.parse`, `.compose`, `Reading.kt`, `CaptureSceneTest`, `.of`, `SparringsScreen.kt`, `Step`, `Look`, `StudyUi`, `TwinLab.kt`, `OwnMarks.kt`, `EnginePanel`, `OpeningsActions`, `PuzzleScore.kt`, `EndgameWindowsTest.kt`, `.lapse`, `reactionTo`, `StudyWindowsTest.kt`, `MoveNotation`, `.format`, `Stage`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `Side` be split into smaller, more focused modules?**
  _Cohesion score 0.034108527131782945 - nodes in this community are weakly interconnected._