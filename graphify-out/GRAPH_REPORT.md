# Graph Report - ChessForge (2026-12-30)

## Corpus Check
- 418 files · ~402,286 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 126 file(s) not represented in the graph (top: .xml 108, .ttf 5, .tsv 4)

## Summary
- 6968 nodes · 22742 edges · 427 communities (159 shown, 268 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1180 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8004ae59`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- Game
- EngineLine
- Move
- ChessForgeApp.kt
- Side
- GameActions
- Square
- Quiet
- Measure
- Lesson
- PracticeViewModelTest
- Chessboard.kt
- AppContainer.kt
- RecordViewModel.kt
- JournalEntry
- Coaching
- Art
- Reading.kt
- ComputerLevel
- Components.kt
- Charts.kt
- Cause
- HomeViewModel.kt
- ProgressViewModel.kt
- getvalue
- Style
- ProgressActions
- AppTest
- sounds.py
- SettingsScreen.kt
- LanguagesTest.kt
- CoachCard.kt
- EndgameViewModel
- MoveReview
- Cue
- Updater
- ScreensTest.kt
- Outcome
- ReviewRepository
- TiltedView
- Panels.kt
- Chessboard
- AppTest.kt
- Coach
- Sound
- Expressions.kt
- TwinRepository.kt
- Line
- GameUiState
- PlayWindowsTest.kt
- GameRecord
- .runTest
- Take
- GameScreen
- .new
- ReminderUi.kt
- Storage
- Strategy
- Count
- pieces.py
- Deed
- PositionTest
- Step
- ChessForgeTheme
- LabActions
- UpdaterTest
- CoachTest
- Look
- SoundsInAppTest.kt
- .parseUci
- GameEntity.kt
- PieceShadows.kt
- BackupTest.kt
- Trait
- Mood
- BoardMarks
- Rig
- Call
- GameSoundsTest.kt
- Version
- UpdatesTest.kt
- Reminders.kt
- ColorThemesTest
- CoachWriter.kt
- .parse
- Piece
- .ui
- StudyActions
- .load
- GameFiles.kt
- UciEngine
- PracticeRepository
- UpdateSettings
- GameViewModel
- Installer.kt
- BoardInput
- CoachWriterTest
- RemindersTest.kt
- EndgameActions
- PiecePainter.kt
- NotebookRepository
- ReviewDao
- UciEngineTest
- MainActivity.kt
- BuildHostEngine
- Academy.kt
- HootArtist
- steps
- RemindersInAppTest.kt
- .name
- ReviewEntities.kt
- TeachingRepository.kt
- steps
- Span
- .parse
- SettingsRepository
- GameSession
- LabViewModelTest
- checks.yml
- Settings.kt
- knowledge.yml
- release.yml
- ChessForgeApplication.kt
- Benchmarks.kt
- HootAliveTest.kt
- TeacherTest
- StockfishIntegrationTest
- UciMessage
- Twin
- ReminderMode
- Composable
- BoardTiltTest
- CaptureScene.kt
- MoveSoundTest
- WindowsTest
- OpeningsViewModel.kt
- Journey.kt
- sample_people.py
- StyledCharacterTest
- BoardColors
- GameText.kt
- EndgameScreen.kt
- StudySoundsTest.kt
- CaptureSceneTest
- SoundPlayerTest
- NewGameTest.kt
- Studied
- LabWindowsTest
- solve
- BoardDrawing.kt
- BoardChange
- TalkWriterTest
- Note
- .of
- MistakesActions
- Updates.kt
- DefaultLifecycleObserver
- Phrasebook
- SoundPlayer.kt
- Meaning
- .game
- ImportViewModel.kt
- TwinState
- .`a backup brings everything to another device`
- Studied
- RetoldTest.kt
- BoardStyle.kt
- .load
- .leave
- UpdateJob.kt
- ReviewTest
- StudyUi
- StudyKind
- OwnMarks.kt
- RecordActions
- README.md
- BoardFactsTest
- .parse
- TwinStorageTest
- Opponent
- EndgameWindowsTest.kt
- steps
- TiltedBoardTest
- SoundPlayer
- Haul
- EngineTransport.kt
- Leanings.kt
- ChessForge: assessment and plan
- LabScreen
- StudyWindowsTest.kt
- .layout
- findTips
- .lapse
- .read
- OpeningsTest
- reactionTo
- Stage
- .game
- Appearance.kt
- StorytellerTest
- OpeningsActions
- .draw
- Storyteller.kt
- Portrait.kt
- Roadmap
- VoiceTest
- Quality
- .write
- PerftTest
- Sight
- .traits
- ColorTheme
- .`an explanation keeps squares and moves as they are, and writes other numbers in Bengali`
- Translated
- .of
- WarmUpTest
- CaptureAnimation
- .import
- .tasks
- TrapsTest
- VariationsTest
- BoardTilt
- include
- ChessForge
- CaptureStyle
- NotebookTest.kt
- CoachLog
- TranslationTest.kt
- Level
- LabPanel
- TaskTextTest.kt
- Reaction
- Milestone
- Mood.kt
- DragAndDropTarget
- hooks/knowledge.sh
- CoachDetail
- OpeningTreeTest
- Situation
- ReminderTime
- .game
- PrivacyTest.kt
- .`entries are kept, changed and deleted by nobody but the player`
- RepertoireTest
- .parse
- Temper
- Goal
- Question
- GameScreenState
- SideChoice
- LabDialog
- murmur

## God Nodes (most connected - your core abstractions)
1. `Move` - 303 edges
2. `Position` - 283 edges
3. `Side` - 266 edges
4. `Square` - 185 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 92 edges
8. `Art` - 91 edges
9. `EngineLine` - 89 edges
10. `Sound` - 88 edges

## Surprising Connections (you probably didn't know these)
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Prepared: language-model text` --references--> `Findings`  [INFERRED]
  docs/ASSESSMENT.md → ui/coach/src/main/kotlin/com/chessforge/coach/Storyteller.kt
- `2. Application architecture` --references--> `AppContainer`  [INFERRED]
  docs/ASSESSMENT.md → app/src/main/kotlin/com/chessforge/app/AppContainer.kt
- `Languages` --references--> `AppContainer`  [INFERRED]
  docs/ASSESSMENT.md → app/src/main/kotlin/com/chessforge/app/AppContainer.kt
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt

## Import Cycles
- None detected.

## Communities (427 total, 268 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.06
Nodes (12): GameDrop(), mayBeGames(), toIntent(), item(), LicencesScreen(), forge(), ActionCard(), ForgeBackground() (+4 more)

### Community 1 - "Game"
Cohesion: 0.03
Nodes (39): Analyst, Key, Effort, LIVE, REVIEW, THREAT, ComputerOpponent, ComputerDecision (+31 more)

### Community 2 - "EngineLine"
Cohesion: 0.05
Nodes (25): Evaluated, PonderTest, Counting, StudyStorageTest, TeachingStorageTest, ChessEngine, EngineException, EngineLine (+17 more)

### Community 3 - "Move"
Cohesion: 0.05
Nodes (33): Witness, captured(), Exchange, material(), Structure, IllegalMoveException, Move, MoveTree (+25 more)

### Community 4 - "ChessForgeApp.kt"
Cohesion: 0.03
Nodes (48): AppContainer, Past, rememberSaveEverything(), actions(), UpdateActions, AmbushesRoute, BottomTabs(), ChessForgeApp() (+40 more)

### Community 5 - "Side"
Cohesion: 0.04
Nodes (15): Random, WinChance, CastlingRights, Fen, Side, BLACK, WHITE, San (+7 more)

### Community 6 - "GameActions"
Cohesion: 0.03
Nodes (8): GameActions, BrowseControls(), MoveRow(), StepBack(), StepForward(), MovesSheet(), GameActions, NoActions

### Community 7 - "Square"
Cohesion: 0.05
Nodes (36): captureBefore(), findLapse(), LapseFinder, beyond(), Capture, isOpenFile(), isPassedPawn(), MoveFact (+28 more)

### Community 8 - "Quiet"
Cohesion: 0.06
Nodes (49): TrainActions, Working here, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Strength() (+41 more)

### Community 9 - "Measure"
Cohesion: 0.04
Nodes (60): Baseline, Estimate, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+52 more)

### Community 10 - "Lesson"
Cohesion: 0.05
Nodes (46): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+38 more)

### Community 11 - "PracticeViewModelTest"
Cohesion: 0.06
Nodes (22): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+14 more)

### Community 12 - "Chessboard.kt"
Cohesion: 0.04
Nodes (10): Finished(), AngleSlider(), CapturePreview(), Shown, BoardTouch, Gaze, Hoot(), towards() (+2 more)

### Community 13 - "AppContainer.kt"
Cohesion: 0.05
Nodes (21): NamedOpening, positionKey(), OpeningTree, OpeningWords, NamedVariation, Variations, Famous, main() (+13 more)

### Community 14 - "RecordViewModel.kt"
Cohesion: 0.05
Nodes (32): Rating, Problems, change(), depth(), Diary, LookBack, Stretch, startOfDay() (+24 more)

### Community 15 - "JournalEntry"
Cohesion: 0.05
Nodes (19): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+11 more)

### Community 16 - "Coaching"
Cohesion: 0.06
Nodes (35): Advice, Alternative, Threat, Memory, Fresh, Teacher, Thought, Advise (+27 more)

### Community 17 - "Art"
Cohesion: 0.03
Nodes (59): draggable(), GameCard(), LibraryScreen(), outcomeArt(), Fallen(), GameOver(), Numbers(), resultArt() (+51 more)

### Community 18 - "Reading.kt"
Cohesion: 0.07
Nodes (29): isMated(), isMating(), Observation, GameCounts, advanced(), Decision, earlyQueen(), hasShieldedKing() (+21 more)

### Community 19 - "ComputerLevel"
Cohesion: 0.06
Nodes (28): BundledEngineTest, EngineStrength, Full, Limited, SearchLimits, ComputerLevel, LEVEL_1, LEVEL_10 (+20 more)

### Community 20 - "Components.kt"
Cohesion: 0.07
Nodes (28): Next(), reason(), Found(), ImportScreen(), problem(), WhoAreYou(), Welcome(), EntryCard() (+20 more)

### Community 21 - "Charts.kt"
Cohesion: 0.05
Nodes (17): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+9 more)

### Community 22 - "Cause"
Cohesion: 0.07
Nodes (36): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+28 more)

### Community 23 - "HomeViewModel.kt"
Cohesion: 0.06
Nodes (23): NewTwoPlayerGameRoute, HomeActions, GameRepository, GameSummary, LibraryState, Loading, Ready, LibraryViewModel (+15 more)

### Community 24 - "ProgressViewModel.kt"
Cohesion: 0.07
Nodes (31): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+23 more)

### Community 25 - "getvalue"
Cohesion: 0.10
Nodes (3): ThemeGalleryTest, ChartsTest, CapturePreviewTest

### Community 26 - "Style"
Cohesion: 0.07
Nodes (33): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+25 more)

### Community 27 - "ProgressActions"
Cohesion: 0.08
Nodes (23): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+15 more)

### Community 29 - "sounds.py"
Cohesion: 0.06
Nodes (36): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+28 more)

### Community 30 - "SettingsScreen.kt"
Cohesion: 0.12
Nodes (29): Settings, Angle(), BoardSection(), Captures(), Cell(), Choices(), CoachSection(), ForgetPlayer() (+21 more)

### Community 31 - "LanguagesTest.kt"
Cohesion: 0.09
Nodes (8): Languages, TestApplication, LanguagesTest, AppLanguage, BENGALI, ENGLISH, SYSTEM, firstDayOfWeek()

### Community 32 - "CoachCard.kt"
Cohesion: 0.08
Nodes (13): Company(), isTested(), rememberSpeech(), Speech, SpokenText(), Aside(), asideSize(), CardChoice (+5 more)

### Community 33 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 34 - "MoveReview"
Cohesion: 0.17
Nodes (3): Lapse, MoveReview, CoachWriter

### Community 35 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 36 - "Updater"
Cohesion: 0.10
Nodes (16): Release, ReleaseFeed, Surroundings, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY (+8 more)

### Community 37 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (14): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+6 more)

### Community 38 - "Outcome"
Cohesion: 0.11
Nodes (12): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+4 more)

### Community 39 - "ReviewRepository"
Cohesion: 0.10
Nodes (13): GameReview, ExampleRow, decodeLines(), encodeLines(), Example, movesText(), readable(), ReviewRepository (+5 more)

### Community 40 - "TiltedView"
Cohesion: 0.12
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 41 - "Panels.kt"
Cohesion: 0.10
Nodes (19): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+11 more)

### Community 42 - "Chessboard"
Cohesion: 0.11
Nodes (8): arrows(), rings(), BoardDiagram(), boardView(), Chessboard(), rememberTableArtist(), TableArtist, Standing

### Community 44 - "Coach"
Cohesion: 0.10
Nodes (9): Coach, Log, CoachState, Failed, Hint, Silent, Talk, Thinking (+1 more)

### Community 45 - "Sound"
Cohesion: 0.06
Nodes (35): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+27 more)

### Community 47 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 48 - "Line"
Cohesion: 0.15
Nodes (30): between(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate, Discovery (+22 more)

### Community 49 - "GameUiState"
Cohesion: 0.15
Nodes (28): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+20 more)

### Community 50 - "PlayWindowsTest.kt"
Cohesion: 0.14
Nodes (8): DrawOffer, PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 52 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 53 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 54 - "GameScreen"
Cohesion: 0.18
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 55 - ".new"
Cohesion: 0.18
Nodes (13): beginning(), `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`() (+5 more)

### Community 56 - "ReminderUi.kt"
Cohesion: 0.13
Nodes (16): Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice(), OpponentPicker() (+8 more)

### Community 57 - "Storage"
Cohesion: 0.11
Nodes (3): ChessForgeDatabase, GameDao, Storage

### Community 58 - "Strategy"
Cohesion: 0.07
Nodes (27): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+19 more)

### Community 59 - "Count"
Cohesion: 0.16
Nodes (12): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+4 more)

### Community 60 - "pieces.py"
Cohesion: 0.12
Nodes (15): bishop(), box(), closed(), cut(), foot(), king(), knight(), lathe() (+7 more)

### Community 61 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 63 - "Step"
Cohesion: 0.13
Nodes (12): Step, Made, Reach, blindWords(), hint(), pieces(), placeWords(), taskWords() (+4 more)

### Community 64 - "ChessForgeTheme"
Cohesion: 0.24
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 67 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 68 - "Look"
Cohesion: 0.07
Nodes (25): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+17 more)

### Community 70 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 71 - "GameEntity.kt"
Cohesion: 0.09
Nodes (24): mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary(), words() (+16 more)

### Community 72 - "PieceShadows.kt"
Cohesion: 0.12
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 74 - "BackupTest.kt"
Cohesion: 0.10
Nodes (9): Phase, ENDGAME, MIDDLEGAME, OPENING, BackupContents, BackupException, Problem, NEWER (+1 more)

### Community 75 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 76 - "Mood"
Cohesion: 0.07
Nodes (28): hintActs(), resultActs(), reviewActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING (+20 more)

### Community 77 - "BoardMarks"
Cohesion: 0.17
Nodes (8): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark, TalkWriter

### Community 79 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 81 - "Version"
Cohesion: 0.14
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 83 - "Reminders.kt"
Cohesion: 0.14
Nodes (3): played(), usualTime(), Reminders

### Community 85 - "CoachWriter.kt"
Cohesion: 0.08
Nodes (19): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+11 more)

### Community 86 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 87 - "Piece"
Cohesion: 0.10
Nodes (19): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+11 more)

### Community 90 - ".load"
Cohesion: 0.13
Nodes (3): Shelf, readFile(), RecordTest

### Community 92 - "UciEngine"
Cohesion: 0.16
Nodes (8): ProcessLauncher, EngineSettings, UciEngine, main(), main(), look(), review(), BundledStockfish

### Community 93 - "PracticeRepository"
Cohesion: 0.18
Nodes (5): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity, PracticeRepository

### Community 94 - "UpdateSettings"
Cohesion: 0.14
Nodes (18): UpdateMode, AUTOMATIC, OFF, TELL, UpdateState, Checking, Arrival, AFTER_PERMISSION (+10 more)

### Community 96 - "Installer.kt"
Cohesion: 0.11
Nodes (7): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver

### Community 100 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 101 - "PiecePainter.kt"
Cohesion: 0.14
Nodes (5): CarvedPieces, CarvedSet, PieceDrawings, piecePainter(), rememberCarvedPieces()

### Community 102 - "NotebookRepository"
Cohesion: 0.19
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 104 - "UciEngineTest"
Cohesion: 0.21
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 107 - "Academy.kt"
Cohesion: 0.19
Nodes (15): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+7 more)

### Community 108 - "HootArtist"
Cohesion: 0.17
Nodes (3): scale(), HootArtist, Pose

### Community 109 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 112 - "ReviewEntities.kt"
Cohesion: 0.20
Nodes (8): GameEntity, CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity

### Community 113 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 114 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 115 - "Span"
Cohesion: 0.24
Nodes (4): Span, MONTH, WEEK, LookBackTest

### Community 117 - "SettingsRepository"
Cohesion: 0.15
Nodes (3): SettingsRepository, Keys, SettingsViewModel

### Community 120 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 121 - "Settings.kt"
Cohesion: 0.11
Nodes (12): Notation, FIGURINES, LETTERS, PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON (+4 more)

### Community 122 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 123 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 124 - "ChessForgeApplication.kt"
Cohesion: 0.17
Nodes (4): ChessForgeApplication, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 129 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 130 - "Twin"
Cohesion: 0.23
Nodes (3): Habits, Choice, Twin

### Community 131 - "ReminderMode"
Cohesion: 0.19
Nodes (10): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+2 more)

### Community 132 - "Composable"
Cohesion: 0.22
Nodes (13): Captured(), ClockFace(), clockSound(), clockText(), FriendCard(), MoveCell(), Moves(), PlayerName() (+5 more)

### Community 134 - "CaptureScene.kt"
Cohesion: 0.40
Nodes (5): Actor, Capture, Scene, Circle, Spark

### Community 137 - "OpeningsViewModel.kt"
Cohesion: 0.21
Nodes (4): RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 138 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 139 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 141 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 142 - "GameText.kt"
Cohesion: 0.24
Nodes (15): ComputerStatus, FAILED, IDLE, THINKING, coachingText(), gameKind(), gameTitle(), levelDescription() (+7 more)

### Community 143 - "EndgameScreen.kt"
Cohesion: 0.26
Nodes (11): EditorScreen(), gameButtons(), buttons(), cardContent(), EndgameScreen(), goalText(), Puns, GameButton (+3 more)

### Community 148 - "Studied"
Cohesion: 0.21
Nodes (13): ratingOf(), chances(), normalise(), Usual, check(), learn(), main(), readSamples() (+5 more)

### Community 150 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 151 - "BoardDrawing.kt"
Cohesion: 0.18
Nodes (10): checkGlow(), colorOf(), contrastTo(), coordinates(), ground(), outline(), piece(), squares() (+2 more)

### Community 152 - "BoardChange"
Cohesion: 0.17
Nodes (10): BoardChange, Travel, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+2 more)

### Community 154 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 156 - "MistakesActions"
Cohesion: 0.19
Nodes (3): PracticeRoute, MistakesActions, MistakesActions

### Community 159 - "Phrasebook"
Cohesion: 0.24
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 161 - "Meaning"
Cohesion: 0.21
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 162 - ".game"
Cohesion: 0.26
Nodes (4): PgnProblem, PgnReader, Node, Reader

### Community 163 - "ImportViewModel.kt"
Cohesion: 0.28
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 166 - "Studied"
Cohesion: 0.25
Nodes (9): dueLessons(), Studied, AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage() (+1 more)

### Community 168 - "BoardStyle.kt"
Cohesion: 0.18
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 173 - "StudyUi"
Cohesion: 0.24
Nodes (11): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), StudyState, Finished (+3 more)

### Community 174 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 177 - "README.md"
Cohesion: 0.22
Nodes (6): ChessForge, The knowledge base must always fit the code, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 181 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 183 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 186 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 187 - "EngineTransport.kt"
Cohesion: 0.27
Nodes (3): EngineLauncher, EngineTransport, ProcessTransport

### Community 188 - "Leanings.kt"
Cohesion: 0.44
Nodes (8): Evidence, leanings(), Lesson, likeliest(), rootOf(), Slope, solve(), uncertainty()

### Community 189 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 5. Chess engine integration, 6. AI coaching architecture, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+4 more)

### Community 190 - "LabScreen"
Cohesion: 0.21
Nodes (4): LabHeader(), LabMenu(), LabScreen(), title()

### Community 199 - "Stage"
Cohesion: 0.18
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 201 - "Appearance.kt"
Cohesion: 0.25
Nodes (10): palette(), toBoardStyle(), toCaptureStyle(), toDetail(), toPieceSet(), Detail, ADVANCED, EXPERT (+2 more)

### Community 205 - "Storyteller.kt"
Cohesion: 0.38
Nodes (6): claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 207 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (built), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 209 - "Quality"
Cohesion: 0.22
Nodes (7): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, Verdict

### Community 212 - "Sight"
Cohesion: 0.33
Nodes (5): Sight, Blind, Open, Vision, VisionTask

### Community 214 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 219 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 225 - "BoardTilt"
Cohesion: 0.36
Nodes (4): 4. Screens and navigation, Languages, BoardTilt, tiltedByTwoFingers()

### Community 226 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 227 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 228 - "CaptureStyle"
Cohesion: 0.25
Nodes (8): CaptureStyle, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 232 - "TranslationTest.kt"
Cohesion: 0.57
Nodes (4): `a translated text names the same squares and moves, and none is left in English`(), lines(), parts(), `positions, moves and everything else that is no text are the same in every language`()

### Community 233 - "Level"
Cohesion: 0.29
Nodes (6): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE

### Community 234 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 236 - "Reaction"
Cohesion: 0.62
Nodes (7): opening(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction, reactionTo()

### Community 237 - "Milestone"
Cohesion: 0.29
Nodes (7): Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER, RECOVERED, STREAK

### Community 238 - "Mood.kt"
Cohesion: 0.48
Nodes (4): aim(), fading(), hop(), wave()

### Community 240 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 241 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 243 - "Situation"
Cohesion: 0.33
Nodes (6): Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 244 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 250 - ".parse"
Cohesion: 0.50
Nodes (3): lapses(), RatedGame, ReviewedGame

### Community 251 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 252 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 253 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 254 - "GameScreenState"
Cohesion: 0.50
Nodes (4): GameScreenState, Loading, Ready, Unavailable

### Community 255 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 256 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **685 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+680 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1448 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **268 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `GamePanels.kt`, `Game`, `EngineLine`, `ChessForgeApp.kt`, `Side`, `GameActions`, `Square`, `PracticeViewModelTest`, `Chessboard.kt`, `AppContainer.kt`, `Coaching`, `Reading.kt`, `ComputerLevel`, `getvalue`, `EndgameViewModel`, `MoveReview`, `ReviewRepository`, `Panels.kt`, `Chessboard`, `AppTest.kt`, `Coach`, `TwinRepository.kt`, `Line`, `GameUiState`, `.new`, `ReminderUi.kt`, `Step`, `LabActions`, `Look`, `.parseUci`, `GameEntity.kt`, `ChessboardTest.kt`, `BackupTest.kt`, `BoardMarks`, `CoachWriter.kt`, `StudyActions`, `GameViewModel`, `BoardInput`, `EndgameActions`, `NotebookRepository`, `Academy.kt`, `.parse`, `GameSession`, `Twin`, `CaptureScene.kt`, `OpeningsViewModel.kt`, `EndgameScreen.kt`, `LabWindowsTest`, `.of`, `.game`, `ImportViewModel.kt`, `StudyUi`, `OwnMarks.kt`, `EndgameWindowsTest.kt`, `StudyWindowsTest.kt`, `findTips`, `.lapse`, `reactionTo`, `Stage`, `OpeningsActions`, `.write`, `Sight`, `NotebookTest.kt`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _685 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06255103707333007 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `GamePanels.kt`, `Game`, `EngineLine`, `Move`, `ChessForgeApp.kt`, `Square`, `PracticeViewModelTest`, `Chessboard.kt`, `AppContainer.kt`, `Coaching`, `Reading.kt`, `ComputerLevel`, `getvalue`, `SettingsScreen.kt`, `MoveReview`, `ScreensTest.kt`, `ReviewRepository`, `TiltedView`, `Panels.kt`, `Chessboard`, `AppTest.kt`, `Coach`, `Expressions.kt`, `Line`, `GameUiState`, `PlayWindowsTest.kt`, `.runTest`, `GameScreen`, `.new`, `Storage`, `Step`, `ChessForgeTheme`, `LabActions`, `CoachTest`, `Look`, `GameEntity.kt`, `ChessboardTest.kt`, `BackupTest.kt`, `Mood`, `BoardMarks`, `GameSoundsTest.kt`, `CoachWriter.kt`, `.parse`, `Piece`, `.ui`, `GameFiles.kt`, `NotebookRepository`, `BuildHostEngine`, `Academy.kt`, `RemindersInAppTest.kt`, `ReviewEntities.kt`, `GameSession`, `LabViewModelTest`, `TeacherTest`, `Composable`, `CaptureScene.kt`, `OpeningsViewModel.kt`, `GameText.kt`, `Studied`, `BoardDrawing.kt`, `ImportViewModel.kt`, `findTips`, `Quality`, `Sight`, `.import`, `NotebookTest.kt`, `TranslationTest.kt`, `SideChoice`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.03420275590551181 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GamePanels.kt`, `Game`, `EngineLine`, `ChessForgeApp.kt`, `Side`, `Square`, `PracticeViewModelTest`, `Chessboard.kt`, `AppContainer.kt`, `JournalEntry`, `Coaching`, `ComputerLevel`, `HomeViewModel.kt`, `getvalue`, `SettingsScreen.kt`, `MoveReview`, `ScreensTest.kt`, `Outcome`, `Panels.kt`, `Chessboard`, `Line`, `GameUiState`, `GameRecord`, `.new`, `Step`, `ChessForgeTheme`, `CoachTest`, `Look`, `GameEntity.kt`, `ChessboardTest.kt`, `BackupTest.kt`, `CoachWriter.kt`, `.parse`, `Piece`, `PracticeRepository`, `BoardInput`, `CoachWriterTest`, `Academy.kt`, `.parse`, `StockfishIntegrationTest`, `Twin`, `CaptureScene.kt`, `MoveSoundTest`, `StyledCharacterTest`, `EndgameScreen.kt`, `LabWindowsTest`, `BoardChange`, `.of`, `.game`, `ImportViewModel.kt`, `ReviewTest`, `StudyUi`, `findTips`, `.lapse`, `Storyteller.kt`, `.write`, `Sight`, `TrapsTest`, `NotebookTest.kt`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.04945129386262024 - nodes in this community are weakly interconnected._