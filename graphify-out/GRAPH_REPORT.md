# Graph Report - ChessForge (2027-01-01)

## Corpus Check
- 437 files · ~390,839 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 114 file(s) not represented in the graph (top: .xml 95, .tsv 5, .ttf 5)

## Summary
- 7457 nodes · 24327 edges · 442 communities (152 shown, 290 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1268 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b44617b4`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- AppContainer.kt
- GamePanels.kt
- Game
- ChessForgeApp.kt
- LabViewModel.kt
- Side
- Count
- Components.kt
- Cause
- MoveReview
- NoActions
- Quiet
- Step
- Chessboard.kt
- Art
- Measure
- Style
- NewGameScreen.kt
- PracticeViewModelTest
- Lesson
- AppTest
- ProgressViewModel.kt
- ImportViewModel.kt
- getvalue
- Reading.kt
- Charts.kt
- SettingsScreen.kt
- CoachCard.kt
- ProgressActions
- sounds.py
- pieces.py
- Expressions.kt
- BoardColors
- Cue
- EndgameViewModel
- PieceMaterial
- CoachWriter.kt
- ScreensTest.kt
- .new
- Updater
- BoardSurface.kt
- .ui
- ReviewRepository
- TiltedView
- GameScreen
- CoachWriter
- TableArtist.kt
- TwinRepository.kt
- .name
- .runTest
- GameRecord
- LabActions
- Take
- AppTest.kt
- Line
- UpdaterTest
- Chessboard
- MainActivity.kt
- GameSession
- Deed
- Strategy
- PositionTest
- Installer.kt
- BoardMarks
- GameActions
- HomeActions
- SoundsInAppTest.kt
- Settings.kt
- CoachTest
- StudyRepository
- JournalScreen.kt
- HootArtist
- Call
- SoundPlayerTest.kt
- SparringViewModel
- EnglishTest.kt
- Reminders.kt
- answers.py
- ReviewEntities.kt
- Trait
- PieceShadows.kt
- GameUiState
- Rig
- SoundPlayer
- MoveSoundTest.kt
- CaptureScene.kt
- UpdatesTest.kt
- GameRepository
- JournalRepository
- NotebookRepository
- UpdateSettings
- .load
- StudyViewModel.kt
- Twin
- Studied
- StudyActions
- boards.py
- BoardStyle.kt
- RemindersTest.kt
- RetoldTest.kt
- ReviewDao
- .search
- Version
- BoardInput
- CoachWriterTest
- Mood
- EndgameActions
- ChessForgeApplication.kt
- TalkTest.kt
- .parse
- JournalEntry
- .game
- GameViewModel
- SparringViewModelTest
- BoardTiltTest
- UciEngine
- RemindersInAppTest.kt
- PhoneReader.kt
- TeachingRepository.kt
- steps
- SparringActions
- .parse
- LabViewModelTest
- steps
- BookMove
- checks.yml
- BoardStyle
- Storage
- combine
- Coach
- knowledge.yml
- release.yml
- Benchmarks.kt
- SoundPlayer.kt
- StockfishIntegrationTest
- UciMessage
- Aloud
- WindowsTest
- Phrasebook
- NewGameTest.kt
- Journey.kt
- Throat.kt
- sample_people.py
- StyledCharacterTest
- HootAliveTest.kt
- ReviewTest
- TeacherTest
- EndReason
- Company.kt
- StudySoundsTest.kt
- Meaning
- .`a backup brings everything to another device`
- Reminders
- Judge
- solve
- TalkWriterTest
- OpeningsViewModel.kt
- Updates.kt
- TwinState
- Leanings.kt
- .load
- .leave
- Note
- UpdateJob.kt
- ColorTheme
- BoardPaletteTest.kt
- OpeningWords
- BoardFactsTest
- SettingsRepository
- StudyWindowsTest.kt
- readMoves
- StudyUi
- StudyKind
- OwnMarks.kt
- TiltedBoardTest
- ThroatTest
- TwinLab.kt
- README.md
- .parse
- TwinStorageTest
- AnswersTest
- ProfileTest
- EnginePanel
- GameText.kt
- Opponent
- .end
- EndgameWindowsTest.kt
- steps
- ColorThemesTest
- VoiceTest
- PlayWindowsTest.kt
- Question
- Haul
- CarvedStyle
- EngineTransport.kt
- .layout
- JournalTheme
- .draw
- Portrait.kt
- PuzzleScore.kt
- .run
- .lapse
- .parseUci
- OpeningsTest
- StorytellerTest
- JournalActions
- OpeningsActions
- .lookAhead
- StrategyTest
- PerftTest
- ChessForge: assessment and plan
- Milestone
- Roadmap
- .reached
- SparringWindowsTest
- .write
- .traits
- SparringUi
- CapturePreviewTest
- CoachState
- .of
- WarmUpTest
- CaptureAnimation
- TrapsTest
- include
- ChessForge
- Mark
- BundledEngineTest.kt
- CoachLog
- LabPanel
- passages
- TaskTextTest.kt
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- RepertoireTest
- JournalThemesTest
- ReminderTime
- .game
- PrivacyTest.kt
- .accept
- Usual.kt
- FakeDevice
- Temper
- Goal
- Question
- SideChoice
- Reader
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 335 edges
2. `Position` - 301 edges
3. `Side` - 286 edges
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
- `Prepared: language-model text` --references--> `Findings`  [INFERRED]
  docs/ASSESSMENT.md → ui/coach/src/main/kotlin/com/chessforge/coach/Storyteller.kt
- `2. Application architecture` --references--> `AppContainer`  [INFERRED]
  docs/ASSESSMENT.md → app/src/main/kotlin/com/chessforge/app/AppContainer.kt
- `Language` --references--> `Languages`  [INFERRED]
  docs/ASSESSMENT.md → app/src/main/kotlin/com/chessforge/app/Languages.kt
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt

## Import Cycles
- None detected.

## Communities (442 total, 290 thin omitted)

### Community 0 - "Move"
Cohesion: 0.03
Nodes (62): Witness, WinChance, captured(), Exchange, findLapse(), Lapse, LapseFinder, beyond() (+54 more)

### Community 1 - "AppContainer.kt"
Cohesion: 0.03
Nodes (20): BackupException, Problem, NEWER, UNREADABLE, JournalTest, NotebookTest, StudyStorageTest, TeachingStorageTest (+12 more)

### Community 2 - "GamePanels.kt"
Cohesion: 0.06
Nodes (28): LabHeader(), LabMenu(), LabScreen(), title(), item(), LicencesScreen(), buttons(), cardContent() (+20 more)

### Community 3 - "Game"
Cohesion: 0.03
Nodes (56): EngineLine, EngineStrength, Full, Limited, Score, Centipawns, Mate, SearchLimits (+48 more)

### Community 4 - "ChessForgeApp.kt"
Cohesion: 0.03
Nodes (54): AppContainer, Past, rememberSaveEverything(), actions(), UpdateActions, AmbushesRoute, BottomTabs(), ChessForgeApp() (+46 more)

### Community 5 - "LabViewModel.kt"
Cohesion: 0.04
Nodes (29): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Evaluated, MoveTree (+21 more)

### Community 6 - "Side"
Cohesion: 0.04
Nodes (30): Random, CastlingRights, Fen, Fault, KING_LEFT_IN_CHECK, KINGS, PAWN_ON_LAST_RANK, TOO_MANY (+22 more)

### Community 7 - "Count"
Cohesion: 0.05
Nodes (44): Problems, Entry, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown (+36 more)

### Community 8 - "Components.kt"
Cohesion: 0.05
Nodes (30): TrainActions, Next(), reason(), Welcome(), knownText(), SparringRow, SparringsScreen(), SparringsUi (+22 more)

### Community 9 - "Cause"
Cohesion: 0.05
Nodes (40): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+32 more)

### Community 10 - "MoveReview"
Cohesion: 0.05
Nodes (45): Advice, Alternative, Threat, captureBefore(), Capture, MoveReview, Memory, Fresh (+37 more)

### Community 12 - "Quiet"
Cohesion: 0.05
Nodes (45): RecordActions, Working here, Rating, Language, item(), NotesScreen(), OpeningsScreen(), Page() (+37 more)

### Community 13 - "Step"
Cohesion: 0.04
Nodes (51): WarmUp, Look, Asleep, Castling, Centre, Checks, Exchange, Forcing (+43 more)

### Community 14 - "Chessboard.kt"
Cohesion: 0.03
Nodes (14): Finished(), AngleSlider(), CapturePreview(), Shown, boardView(), pieceName(), PromotionPicker(), SquareNode() (+6 more)

### Community 15 - "Art"
Cohesion: 0.03
Nodes (62): GameSummary, draggable(), GameCard(), LibraryScreen(), outcomeArt(), Fallen(), GameOver(), Numbers() (+54 more)

### Community 16 - "Measure"
Cohesion: 0.04
Nodes (57): Baseline, Estimate, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+49 more)

### Community 17 - "Style"
Cohesion: 0.05
Nodes (36): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+28 more)

### Community 18 - "NewGameScreen.kt"
Cohesion: 0.05
Nodes (54): Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice(), OpponentPicker() (+46 more)

### Community 19 - "PracticeViewModelTest"
Cohesion: 0.06
Nodes (22): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+14 more)

### Community 20 - "Lesson"
Cohesion: 0.05
Nodes (47): AcademyActions, Course, Lesson, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT (+39 more)

### Community 22 - "ProgressViewModel.kt"
Cohesion: 0.05
Nodes (39): Academy, Diary, Span, MONTH, WEEK, Stretch, Done, Drill (+31 more)

### Community 23 - "ImportViewModel.kt"
Cohesion: 0.05
Nodes (11): PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine (+3 more)

### Community 24 - "getvalue"
Cohesion: 0.08
Nodes (6): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest, ComponentSoundsTest

### Community 25 - "Reading.kt"
Cohesion: 0.07
Nodes (29): isMated(), isMating(), Observation, GameCounts, advanced(), Decision, earlyQueen(), hasShieldedKing() (+21 more)

### Community 26 - "Charts.kt"
Cohesion: 0.05
Nodes (21): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+13 more)

### Community 27 - "SettingsScreen.kt"
Cohesion: 0.08
Nodes (27): Settings, playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write(), Angle(), Boards() (+19 more)

### Community 28 - "CoachCard.kt"
Cohesion: 0.07
Nodes (23): drawOffer(), Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText() (+15 more)

### Community 29 - "ProgressActions"
Cohesion: 0.08
Nodes (24): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+16 more)

### Community 30 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 31 - "pieces.py"
Cohesion: 0.07
Nodes (29): bishop(), box(), closed(), cut(), encoded(), foot(), glass(), king() (+21 more)

### Community 32 - "Expressions.kt"
Cohesion: 0.08
Nodes (12): hintActs(), isHeard(), opening(), overviewActs(), resultActs(), toOwnMove(), toTheirMove(), whileWaiting() (+4 more)

### Community 33 - "BoardColors"
Cohesion: 0.05
Nodes (43): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+35 more)

### Community 34 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 35 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 36 - "PieceMaterial"
Cohesion: 0.09
Nodes (20): PieceMaterial, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+12 more)

### Community 37 - "CoachWriter.kt"
Cohesion: 0.07
Nodes (22): Phase, ENDGAME, MIDDLEGAME, OPENING, Quality, BEST, BLUNDER, GOOD (+14 more)

### Community 38 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 39 - ".new"
Cohesion: 0.14
Nodes (20): beginning(), mode(), result(), timeControl(), toRecord(), toSummary(), words(), `a corrupted game fails to load without blocking the others`() (+12 more)

### Community 40 - "Updater"
Cohesion: 0.11
Nodes (9): Release, ReleaseFeed, Surroundings, Updater, Available, Downloading, Failed, None (+1 more)

### Community 41 - "BoardSurface.kt"
Cohesion: 0.11
Nodes (6): 4. Screens and navigation, BoardSample(), BoardSurface, rememberBoardSurface(), Sheets, BoardSurfaceTest

### Community 43 - "ReviewRepository"
Cohesion: 0.10
Nodes (14): ExampleRow, decodeLines(), encodeLines(), Example, movesText(), readable(), ReviewRepository, GameDecisions (+6 more)

### Community 44 - "TiltedView"
Cohesion: 0.13
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 45 - "GameScreen"
Cohesion: 0.16
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 47 - "TableArtist.kt"
Cohesion: 0.11
Nodes (3): rememberTableArtist(), TableArtist, Standing

### Community 48 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 49 - ".name"
Cohesion: 0.07
Nodes (8): PonderTest, Counting, Indifferent, Counter, FakeEngine, FakeEngine, FakeEngine, FakeEngine

### Community 50 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 53 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 55 - "Line"
Cohesion: 0.17
Nodes (30): between(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate, Discovery (+22 more)

### Community 57 - "Chessboard"
Cohesion: 0.24
Nodes (3): Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 58 - "MainActivity.kt"
Cohesion: 0.09
Nodes (6): MainActivity, SoundMode, ALL, GAME, OFF, Talking

### Community 59 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 60 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 61 - "Strategy"
Cohesion: 0.07
Nodes (26): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+18 more)

### Community 63 - "Installer.kt"
Cohesion: 0.09
Nodes (12): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, UpdateProblem, DAMAGED (+4 more)

### Community 64 - "BoardMarks"
Cohesion: 0.19
Nodes (4): rings(), BoardMarks, Remark, TalkWriter

### Community 65 - "GameActions"
Cohesion: 0.14
Nodes (21): BrowseControls(), Captured(), ClockFace(), clockSound(), clockText(), FriendCard(), gameButtons(), MoveCell() (+13 more)

### Community 66 - "HomeActions"
Cohesion: 0.15
Nodes (12): HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Professor(), Today() (+4 more)

### Community 68 - "Settings.kt"
Cohesion: 0.07
Nodes (23): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, HootStyle, EXCITED (+15 more)

### Community 69 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 70 - "StudyRepository"
Cohesion: 0.16
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 71 - "JournalScreen.kt"
Cohesion: 0.12
Nodes (15): EditorScreen(), explanation(), Palette(), PaletteTile(), Future(), SideBySide(), TwoBoards(), EntryCard() (+7 more)

### Community 72 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 73 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 75 - "SparringViewModel"
Cohesion: 0.15
Nodes (5): Counter, Question, known(), Asking, SparringViewModel

### Community 76 - "EnglishTest.kt"
Cohesion: 0.13
Nodes (3): Languages, EnglishTest, firstDayOfWeek()

### Community 77 - "Reminders.kt"
Cohesion: 0.13
Nodes (10): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+2 more)

### Community 78 - "answers.py"
Cohesion: 0.11
Nodes (11): chance(), Engine, key(), lines(), main(), work(), write(), number() (+3 more)

### Community 79 - "ReviewEntities.kt"
Cohesion: 0.15
Nodes (10): GameEntity, toEntity(), CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow (+2 more)

### Community 80 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 81 - "PieceShadows.kt"
Cohesion: 0.12
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 82 - "GameUiState"
Cohesion: 0.19
Nodes (22): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+14 more)

### Community 84 - "SoundPlayer"
Cohesion: 0.13
Nodes (10): 3. Technology and dependencies, Loudspeaker, PhoneLoudspeaker, Mouth, SoundPlayer, Throat, EXCITED, HOOTING (+2 more)

### Community 86 - "CaptureScene.kt"
Cohesion: 0.21
Nodes (12): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+4 more)

### Community 89 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 90 - "NotebookRepository"
Cohesion: 0.19
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 91 - "UpdateSettings"
Cohesion: 0.13
Nodes (19): UpdateMode, AUTOMATIC, OFF, TELL, UpdateState, Checking, Installing, Arrival (+11 more)

### Community 93 - "StudyViewModel.kt"
Cohesion: 0.10
Nodes (19): Sight, Blind, Open, Vision, VisionTask, begin(), Page, Result (+11 more)

### Community 94 - "Twin"
Cohesion: 0.14
Nodes (9): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Choice (+1 more)

### Community 95 - "Studied"
Cohesion: 0.16
Nodes (13): afterExamination(), afterLesson(), nextLesson(), overall(), Studied, StudyTest, AmbushesScreen(), AmbushUi (+5 more)

### Community 97 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 98 - "BoardStyle.kt"
Cohesion: 0.10
Nodes (19): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+11 more)

### Community 100 - "RetoldTest.kt"
Cohesion: 0.15
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 102 - ".search"
Cohesion: 0.21
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 103 - "Version"
Cohesion: 0.15
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 106 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 107 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 108 - "ChessForgeApplication.kt"
Cohesion: 0.13
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 111 - "JournalEntry"
Cohesion: 0.15
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 115 - "BoardTiltTest"
Cohesion: 0.20
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 116 - "UciEngine"
Cohesion: 0.17
Nodes (7): ProcessLauncher, UciEngine, main(), main(), look(), review(), BundledStockfish

### Community 118 - "PhoneReader.kt"
Cohesion: 0.15
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 119 - "TeachingRepository.kt"
Cohesion: 0.18
Nodes (5): StorageQueue, TeachingRepository, Stored, TopicDao, TopicEntity

### Community 120 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 124 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 126 - "BookMove"
Cohesion: 0.18
Nodes (11): AnswerBook, Crossing, Answers, BookMove, positionKey(), SparringStage, Found, Judging (+3 more)

### Community 127 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 130 - "combine"
Cohesion: 0.16
Nodes (5): LibraryState, Loading, Ready, LibraryViewModel, SettingsViewModel

### Community 132 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 133 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 135 - "SoundPlayer.kt"
Cohesion: 0.14
Nodes (3): InstallReceiver, isPhoneHushed(), BroadcastReceiver

### Community 137 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 140 - "Phrasebook"
Cohesion: 0.20
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 142 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 143 - "Throat.kt"
Cohesion: 0.32
Nodes (7): evened(), hooting(), Melody, periods(), Recording, say(), smoothed()

### Community 144 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 148 - "TeacherTest"
Cohesion: 0.21
Nodes (3): TeacherTest, Memory, EngineSettings

### Community 149 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 150 - "Company.kt"
Cohesion: 0.24
Nodes (4): Company(), reactionTo(), CompanyTest, asideContent()

### Community 152 - "Meaning"
Cohesion: 0.19
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 153 - ".`a backup brings everything to another device`"
Cohesion: 0.25
Nodes (3): BackupContents, BackupTest, Device

### Community 156 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 158 - "OpeningsViewModel.kt"
Cohesion: 0.24
Nodes (4): RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 161 - "Leanings.kt"
Cohesion: 0.34
Nodes (10): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+2 more)

### Community 164 - "Note"
Cohesion: 0.23
Nodes (3): NotesActions, Note, NotesActions

### Community 166 - "ColorTheme"
Cohesion: 0.16
Nodes (12): toColorTheme(), colors(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+4 more)

### Community 172 - "readMoves"
Cohesion: 0.30
Nodes (3): readMoves(), OpeningTree, OpeningTreeTest

### Community 173 - "StudyUi"
Cohesion: 0.24
Nodes (11): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), StudyState, Finished (+3 more)

### Community 174 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 178 - "TwinLab.kt"
Cohesion: 0.33
Nodes (9): check(), main(), readSamples(), Sample, Score, score(), strength(), Studied (+1 more)

### Community 179 - "README.md"
Cohesion: 0.22
Nodes (6): ChessForge, The knowledge base must always fit the code, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 184 - "EnginePanel"
Cohesion: 0.29
Nodes (8): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Panel()

### Community 185 - "GameText.kt"
Cohesion: 0.36
Nodes (11): notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName(), resultText() (+3 more)

### Community 186 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 189 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 192 - "PlayWindowsTest.kt"
Cohesion: 0.39
Nodes (6): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsReviewTest, WindowsTalkTest

### Community 193 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 194 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 195 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 196 - "EngineTransport.kt"
Cohesion: 0.27
Nodes (3): EngineLauncher, EngineTransport, ProcessTransport

### Community 201 - "PuzzleScore.kt"
Cohesion: 0.25
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 202 - ".run"
Cohesion: 0.20
Nodes (4): GameScreenState, Loading, Ready, Unavailable

### Community 212 - "ChessForge: assessment and plan"
Cohesion: 0.20
Nodes (10): 10. Testing strategy, 1. Repository assessment, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup, Chess Twin (+2 more)

### Community 213 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 214 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 219 - "SparringUi"
Cohesion: 0.42
Nodes (4): Choice, Known, Reply, SparringUi

### Community 221 - "CoachState"
Cohesion: 0.29
Nodes (6): CoachState, Failed, Silent, Talk, Thinking, Warning

### Community 224 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 227 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 228 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 229 - "Mark"
Cohesion: 0.25
Nodes (5): Mark, DANGER, FOCUS, GOOD, OWN

### Community 233 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 234 - "passages"
Cohesion: 0.33
Nodes (7): Origin, ENGINE, GAME, OWN, Passage, passages(), Token

### Community 237 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 238 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 241 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 247 - "Usual.kt"
Cohesion: 0.70
Nodes (3): chances(), normalise(), Usual

### Community 249 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 250 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 251 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 252 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 254 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **739 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+734 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1553 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **290 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `Move`, `AppContainer.kt`, `GamePanels.kt`, `Game`, `ChessForgeApp.kt`, `LabViewModel.kt`, `Components.kt`, `MoveReview`, `Step`, `Chessboard.kt`, `Art`, `NewGameScreen.kt`, `PracticeViewModelTest`, `AppTest`, `ImportViewModel.kt`, `getvalue`, `Reading.kt`, `Charts.kt`, `SettingsScreen.kt`, `Expressions.kt`, `CoachWriter.kt`, `ScreensTest.kt`, `.new`, `TiltedView`, `GameScreen`, `CoachWriter`, `.name`, `.runTest`, `AppTest.kt`, `Line`, `Chessboard`, `GameSession`, `BoardMarks`, `GameActions`, `CoachTest`, `JournalScreen.kt`, `SparringViewModel`, `ReviewEntities.kt`, `GameUiState`, `MoveSoundTest.kt`, `CaptureScene.kt`, `GameRepository`, `NotebookRepository`, `StudyViewModel.kt`, `BoardStyle.kt`, `.parse`, `.game`, `SparringViewModelTest`, `RemindersInAppTest.kt`, `LabViewModelTest`, `ChessboardTest.kt`, `BookMove`, `Coach`, `TeacherTest`, `EndReason`, `OpeningsViewModel.kt`, `TwinLab.kt`, `EnginePanel`, `GameText.kt`, `PlayWindowsTest.kt`, `StrategyTest`, `SparringUi`, `SideChoice`?**
  _High betweenness centrality (0.104) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _739 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.03247776652031971 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `AppContainer.kt`, `GamePanels.kt`, `Game`, `ChessForgeApp.kt`, `LabViewModel.kt`, `Side`, `Components.kt`, `Cause`, `MoveReview`, `Step`, `Chessboard.kt`, `Art`, `PracticeViewModelTest`, `ImportViewModel.kt`, `getvalue`, `SettingsScreen.kt`, `CoachWriter.kt`, `ScreensTest.kt`, `.new`, `.ui`, `CoachWriter`, `.name`, `Line`, `Chessboard`, `BoardMarks`, `CoachTest`, `JournalScreen.kt`, `SparringViewModel`, `GameUiState`, `MoveSoundTest.kt`, `CaptureScene.kt`, `JournalRepository`, `StudyViewModel.kt`, `Twin`, `BoardStyle.kt`, `RetoldTest.kt`, `BoardInput`, `CoachWriterTest`, `.parse`, `JournalEntry`, `.parse`, `ChessboardTest.kt`, `BookMove`, `BoardStyle`, `StockfishIntegrationTest`, `StyledCharacterTest`, `ReviewTest`, `Judge`, `readMoves`, `StudyUi`, `TwinLab.kt`, `AnswersTest`, `.lapse`, `PerftTest`, `.write`, `SparringUi`, `TrapsTest`, `BundledEngineTest.kt`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Should `AppContainer.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.03081416575392479 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `AppContainer.kt`, `GamePanels.kt`, `Game`, `ChessForgeApp.kt`, `LabViewModel.kt`, `Side`, `Components.kt`, `MoveReview`, `NoActions`, `Step`, `Chessboard.kt`, `NewGameScreen.kt`, `PracticeViewModelTest`, `ImportViewModel.kt`, `getvalue`, `Reading.kt`, `EndgameViewModel`, `CoachWriter.kt`, `.new`, `ReviewRepository`, `CoachWriter`, `TwinRepository.kt`, `.name`, `AppTest.kt`, `Line`, `Chessboard`, `GameSession`, `BoardMarks`, `JournalScreen.kt`, `SparringViewModel`, `GameUiState`, `MoveSoundTest.kt`, `CaptureScene.kt`, `NotebookRepository`, `StudyViewModel.kt`, `Twin`, `StudyActions`, `BoardStyle.kt`, `BoardInput`, `EndgameActions`, `GameViewModel`, `SparringViewModelTest`, `SparringActions`, `.parse`, `ChessboardTest.kt`, `BookMove`, `BoardStyle`, `Coach`, `Company.kt`, `Judge`, `OpeningsViewModel.kt`, `StudyWindowsTest.kt`, `readMoves`, `StudyUi`, `OwnMarks.kt`, `TwinLab.kt`, `EnginePanel`, `EndgameWindowsTest.kt`, `PuzzleScore.kt`, `.lapse`, `.parseUci`, `OpeningsActions`, `.write`, `SparringUi`, `Mark`, `BundledEngineTest.kt`, `passages`, `.goTo`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06476749057394218 - nodes in this community are weakly interconnected._