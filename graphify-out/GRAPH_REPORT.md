# Graph Report - ChessForge (2027-01-01)

## Corpus Check
- 460 files · ~411,043 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 116 file(s) not represented in the graph (top: .xml 97, .tsv 5, .ttf 5)

## Summary
- 8020 nodes · 25793 edges · 524 communities (165 shown, 359 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1393 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4c3b3b71`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- ChessForgeApp.kt
- Side
- SettingsScreen.kt
- GameMode
- Move
- Game
- LabViewModel.kt
- ProgressScreen.kt
- CoachWriter
- Square
- ComputerLevel
- AppContainer.kt
- GameUiState
- ProgressViewModel.kt
- NoActions
- StudyViewModel.kt
- Cause
- LocalSyncTest.kt
- Count
- Art
- Chessboard.kt
- PgnGame
- Mood
- Reading.kt
- AppTest
- Delight.kt
- Charts.kt
- AppTest.kt
- JournalEntry
- HomeScreen.kt
- sounds.py
- RecordViewModel.kt
- .parse
- MoveReview
- ReviewRepository
- Updater
- pieces.py
- SparringViewModel
- NoActions
- EndgameViewModel
- Reminders.kt
- Cue
- Updates.kt
- ChessForgeDatabase
- LabActions
- PlayWindowsTest.kt
- .ui
- planToday
- TwinRepository.kt
- ScreensTest.kt
- .call
- .parseUci
- Sound
- WithSounds
- TiltedView
- .runTest
- digits
- BoardGalleryTest.kt
- Measure
- TalkTest.kt
- RemindersTest.kt
- Chessboard
- ArrowsTest.kt
- Lists.kt
- Take
- PracticeViewModel.kt
- MainActivity.kt
- CoachTest
- GameRecord
- SettingsRepository
- EndgameScreen.kt
- Diary
- UpdaterTest
- Finder.kt
- Settings.kt
- Measuring.kt
- Deed
- PositionTest
- GameEntity.kt
- PracticeViewModelTest
- SoundsInAppTest.kt
- LocalSync.kt
- Appearance.kt
- HootArtist
- Call
- NotebookRepository
- PieceMaterial
- EnglishTest.kt
- answers.py
- Link
- Trait
- SoundPlayer
- WindowsTest
- .new
- ChessForgeApplication.kt
- StudyRepository
- boards.py
- BoardStyle.kt
- Capture
- UpdatesTest.kt
- UciEngine
- GameSession
- Strategy
- PracticeEntities.kt
- .search
- LabViewModelTest
- BoardInput
- CoachWriterTest
- Rig
- EndgameActions
- RemindersInAppTest.kt
- TableArtist
- BoardColors
- ExpressionsTest
- .load
- UpdateSettings
- GameViewModel
- BuildHostEngine
- TeachingRepository.kt
- Judge
- NoStudyActions
- SparringViewModelTest
- steps
- MergeTest
- PhoneReader.kt
- SparringActions
- Throat.kt
- StudyViewModelTest.kt
- steps
- Places.kt
- checks.yml
- BoardTiltTest
- Storyteller.kt
- .`a backup brings everything to another device`
- Kind
- RestingEngine
- Twin
- knowledge.yml
- release.yml
- SoundPlayerTest
- Coaching
- TrainActions
- PiecePainter.kt
- Benchmarks.kt
- UciMessage
- .play
- createcomposerule
- EditorScreenTest.kt
- HandshakeTest
- Aloud
- ReminderUi.kt
- Journey.kt
- sample_people.py
- BoardSurfaceTest.kt
- StyledCharacterTest
- HootAliveTest.kt
- ReviewTest
- TwinStorageTest
- StockfishIntegrationTest
- Level
- Installer.kt
- BoardSurface.kt
- CaptureSceneTest
- NewGameTest.kt
- TeacherTest
- SoundPlayer.kt
- OwnMarks.kt
- VoiceTest
- .load
- Backups.kt
- .run
- .parse
- StudyKind
- RetoldTest.kt
- SparringsScreen.kt
- PieceShadowsTest.kt
- Ground
- README.md
- BoardFactsTest
- Leanings.kt
- TiltedBoardTest
- Phrasebook
- ThroatTest
- UpdateJob.kt
- PieceContrastTest.kt
- .parse
- NoPracticeActions
- steps
- ColorThemesTest
- ReminderJob.kt
- Question
- CarvedStyle
- EngineTransport.kt
- TwinCardTest.kt
- .layout
- .lapse
- PersistenceTest.kt
- OpeningsTest
- ChessForge: assessment and plan
- .game
- Phone
- BoardPaletteTest.kt
- ColorThemes.kt
- StrategyTest
- PerftTest
- Milestone
- Roadmap
- Question
- SparringUi
- ReleaseTest
- ForgeColors.kt
- Look
- .traits
- Studied
- EndgameWindowsTest.kt
- DragAndDropTarget
- .of
- WarmUpTest
- CaptureAnimation
- .tasks
- TrapsTest
- VariationsTest
- PartnerStatus
- include
- ChessForge
- PromotionPicker
- hooks/knowledge.sh
- CoachDetail
- Situation
- .weights
- .game
- Ending
- PrivacyTest.kt
- HootStyle
- PieceStyle
- StudyViewModelTest
- Temper
- GameDetails
- UpdateMode
- Goal
- FakeEngine
- Answer
- FakeEngine
- LabDialog
- StudyState

## God Nodes (most connected - your core abstractions)
1. `Move` - 339 edges
2. `Position` - 306 edges
3. `Side` - 294 edges
4. `Square` - 192 edges
5. `Game` - 172 edges
6. `Quiet()` - 107 edges
7. `GameMode` - 105 edges
8. `MoveReview` - 95 edges
9. `Art` - 95 edges
10. `Random` - 93 edges

## Surprising Connections (you probably didn't know these)
- `5. Chess engine integration` --references--> `RestingEngine`  [INFERRED]
  docs/ASSESSMENT.md → core/engine/src/main/kotlin/com/chessforge/engine/RestingEngine.kt
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Prepared: language-model text` --references--> `Findings`  [INFERRED]
  docs/ASSESSMENT.md → ui/coach/src/main/kotlin/com/chessforge/coach/Storyteller.kt
- `2. Application architecture` --references--> `AppContainer`  [INFERRED]
  docs/ASSESSMENT.md → app/src/main/kotlin/com/chessforge/app/AppContainer.kt
- `Language` --references--> `Languages`  [INFERRED]
  docs/ASSESSMENT.md → app/src/main/kotlin/com/chessforge/app/Languages.kt

## Import Cycles
- None detected.

## Communities (524 total, 359 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.05
Nodes (18): GameDrop(), mayBeGames(), AngleSlider(), CapturePreview(), Shown, forge(), ForgeBackground(), sentences() (+10 more)

### Community 1 - "ChessForgeApp.kt"
Cohesion: 0.02
Nodes (78): rememberSaveEverything(), actions(), UpdateActions, AmbushesRoute, BottomTabs(), ChessForgeApp(), EditorRoute, EndgameDestination() (+70 more)

### Community 2 - "Side"
Cohesion: 0.03
Nodes (46): Random, CastlingRights, Fen, Fault, KING_LEFT_IN_CHECK, KINGS, PAWN_ON_LAST_RANK, TOO_MANY (+38 more)

### Community 3 - "SettingsScreen.kt"
Cohesion: 0.04
Nodes (81): RecordActions, PgnProblem, Rating, Row, Settings, Castling(), EditorScreen(), explanation() (+73 more)

### Community 4 - "GameMode"
Cohesion: 0.04
Nodes (41): BundledEngineTest, ComputerOpponent, captured(), PonderTest, Counting, ChessEngine, EngineException, EngineLine (+33 more)

### Community 5 - "Move"
Cohesion: 0.04
Nodes (46): Witness, Phase, ENDGAME, MIDDLEGAME, OPENING, Exchange, material(), Structure (+38 more)

### Community 6 - "Game"
Cohesion: 0.04
Nodes (39): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Coach, Log (+31 more)

### Community 7 - "LabViewModel.kt"
Cohesion: 0.04
Nodes (24): RepertoireLine, NamedOpening, OpeningNames, Continuation, OpeningTree, NamedVariation, Variations, Famous (+16 more)

### Community 8 - "ProgressScreen.kt"
Cohesion: 0.05
Nodes (51): EvidenceRoute, ProgressActions, Baseline, Estimate, Span, MONTH, WEEK, Character (+43 more)

### Community 9 - "CoachWriter"
Cohesion: 0.05
Nodes (28): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING, Haul (+20 more)

### Community 10 - "Square"
Cohesion: 0.05
Nodes (58): findLapse(), Lapse, LapseFinder, between(), beyond(), checks(), discovery(), findIdeas() (+50 more)

### Community 11 - "ComputerLevel"
Cohesion: 0.04
Nodes (62): TwinState, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5 (+54 more)

### Community 12 - "AppContainer.kt"
Cohesion: 0.04
Nodes (18): GameRepository, GameSummary, played(), Storage, StorageQueue, OpeningWords, KeptLine, OpeningsUi (+10 more)

### Community 13 - "GameUiState"
Cohesion: 0.06
Nodes (72): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+64 more)

### Community 14 - "ProgressViewModel.kt"
Cohesion: 0.05
Nodes (45): AppContainer, Past, AcademyActions, Academy, Course, Lesson, readCourse(), Ability (+37 more)

### Community 15 - "NoActions"
Cohesion: 0.03
Nodes (3): GameActions, AmbushCardTest, NoActions

### Community 16 - "StudyViewModel.kt"
Cohesion: 0.04
Nodes (55): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+47 more)

### Community 17 - "Cause"
Cohesion: 0.05
Nodes (36): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+28 more)

### Community 18 - "LocalSyncTest.kt"
Cohesion: 0.06
Nodes (8): JournalTest, NotebookTest, TeachingStorageTest, Endgame, TaskTextTest, LocalSyncTest, stop(), FakeEngine

### Community 19 - "Count"
Cohesion: 0.06
Nodes (36): Problems, Entry, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown (+28 more)

### Community 20 - "Art"
Cohesion: 0.04
Nodes (63): draggable(), GameCard(), LibraryScreen(), outcomeArt(), item(), View, FRIENDS, OPPONENTS (+55 more)

### Community 21 - "Chessboard.kt"
Cohesion: 0.04
Nodes (11): CoachingChoice(), Gaze, Hoot(), isTested(), towards(), style(), call(), Heard (+3 more)

### Community 22 - "PgnGame"
Cohesion: 0.05
Nodes (10): GameFiles, Pgn, PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest (+2 more)

### Community 23 - "Mood"
Cohesion: 0.05
Nodes (37): Company(), hintActs(), opening(), overviewActs(), toOwnMove(), toTheirMove(), whileWaiting(), Mood (+29 more)

### Community 24 - "Reading.kt"
Cohesion: 0.07
Nodes (29): isMated(), isMating(), Observation, GameCounts, advanced(), Decision, earlyQueen(), hasShieldedKing() (+21 more)

### Community 26 - "Delight.kt"
Cohesion: 0.06
Nodes (30): buttons(), helpLabel(), marks(), StudyActions, StudyHeader(), studyName(), StudyScreen(), StudyUi (+22 more)

### Community 27 - "Charts.kt"
Cohesion: 0.05
Nodes (20): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+12 more)

### Community 29 - "JournalEntry"
Cohesion: 0.07
Nodes (17): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+9 more)

### Community 30 - "HomeScreen.kt"
Cohesion: 0.09
Nodes (30): HomeActions, AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status() (+22 more)

### Community 31 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 32 - "RecordViewModel.kt"
Cohesion: 0.06
Nodes (8): readFile(), JournalTheme, JournalThemesTest, diary(), MonthPoint, RecordViewModel, Everything, RecordTest

### Community 34 - "MoveReview"
Cohesion: 0.09
Nodes (19): Advice, Alternative, Threat, captureBefore(), Quality, BEST, BLUNDER, GOOD (+11 more)

### Community 35 - "ReviewRepository"
Cohesion: 0.09
Nodes (10): ExampleRow, ReviewDao, StoppedRow, decodeLines(), encodeLines(), Example, movesText(), readable() (+2 more)

### Community 36 - "Updater"
Cohesion: 0.09
Nodes (14): objects(), readReleases(), Release, textOrNull(), ReleaseFeed, Updater, UpdateState, Available (+6 more)

### Community 37 - "pieces.py"
Cohesion: 0.07
Nodes (29): bishop(), box(), closed(), cut(), encoded(), foot(), glass(), king() (+21 more)

### Community 38 - "SparringViewModel"
Cohesion: 0.11
Nodes (16): AnswerBook, Crossing, Answers, BookMove, Counter, Question, positionKey(), main() (+8 more)

### Community 39 - "NoActions"
Cohesion: 0.04
Nodes (5): LabPanel, ENGINE, MOVES, OPENING, NoActions

### Community 40 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 41 - "Reminders.kt"
Cohesion: 0.09
Nodes (10): isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, usualTime() (+2 more)

### Community 42 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 43 - "Updates.kt"
Cohesion: 0.07
Nodes (13): Updates, Device, AndroidInstaller, Installer, Version, Surroundings, UpdateProblem, DAMAGED (+5 more)

### Community 44 - "ChessForgeDatabase"
Cohesion: 0.10
Nodes (9): ChessForgeDatabase, GameDao, GameEntity, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, WarningEntity (+1 more)

### Community 45 - "LabActions"
Cohesion: 0.09
Nodes (24): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), color(), EnginePanel(), EngineRow() (+16 more)

### Community 46 - "PlayWindowsTest.kt"
Cohesion: 0.11
Nodes (13): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, TimeControl, PlayWindowsTest, WindowsCoachTest (+5 more)

### Community 48 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 49 - "TwinRepository.kt"
Cohesion: 0.11
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 50 - "ScreensTest.kt"
Cohesion: 0.08
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 51 - ".call"
Cohesion: 0.14
Nodes (10): Call, Connection, Declined, Device, Handshake, Purpose, LOOK, PAIR (+2 more)

### Community 52 - ".parseUci"
Cohesion: 0.13
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 53 - "Sound"
Cohesion: 0.06
Nodes (35): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+27 more)

### Community 54 - "WithSounds"
Cohesion: 0.10
Nodes (7): ComponentSoundsTest, Press, SoundOf(), SoundOnce(), Sounds, WithSounds(), SoundsTest

### Community 55 - "TiltedView"
Cohesion: 0.13
Nodes (6): BoardGeometry, BoardView, FlatView, tallness(), TiltedView, boardView()

### Community 56 - ".runTest"
Cohesion: 0.25
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 57 - "digits"
Cohesion: 0.11
Nodes (14): MistakesActions, EntryCard(), MistakesActions, MistakesScreen(), InTheHead(), percent(), Puzzles(), Themes() (+6 more)

### Community 58 - "BoardGalleryTest.kt"
Cohesion: 0.10
Nodes (5): BoardGalleryTest, ChartsTest, Patch, PieceShadows, Slice

### Community 59 - "Measure"
Cohesion: 0.06
Nodes (33): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+25 more)

### Community 61 - "RemindersTest.kt"
Cohesion: 0.11
Nodes (9): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest (+1 more)

### Community 62 - "Chessboard"
Cohesion: 0.22
Nodes (4): BoardStyle, Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 63 - "ArrowsTest.kt"
Cohesion: 0.10
Nodes (3): ThemeGalleryTest, ArrowsTest, CapturePreviewTest

### Community 64 - "Lists.kt"
Cohesion: 0.17
Nodes (12): long(), Merge, Mark, rows(), text(), AmbushesScreen(), AmbushUi, art() (+4 more)

### Community 65 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 66 - "PracticeViewModel.kt"
Cohesion: 0.13
Nodes (13): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+5 more)

### Community 67 - "MainActivity.kt"
Cohesion: 0.08
Nodes (6): MainActivity, SoundMode, ALL, GAME, OFF, Talking

### Community 68 - "CoachTest"
Cohesion: 0.18
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 70 - "SettingsRepository"
Cohesion: 0.09
Nodes (5): PowerSaving, BroadcastReceiver, SettingsRepository, Keys, SettingsViewModel

### Community 71 - "EndgameScreen.kt"
Cohesion: 0.12
Nodes (22): buttons(), cardContent(), EndgameActions, EndgameScreen(), goalText(), marks(), SparringScreen(), Meaning (+14 more)

### Community 72 - "Diary"
Cohesion: 0.15
Nodes (7): change(), Diary, GameDecisions, LookBack, Stretch, Verdict, LookBackTest

### Community 74 - "Finder.kt"
Cohesion: 0.10
Nodes (6): Finder, NetworkFinder, ResolveListener, DiscoveryListener, RegistrationListener, Address

### Community 75 - "Settings.kt"
Cohesion: 0.09
Nodes (11): BatterySaving, OFF, ON, WITH_PHONE, TalkingPace, QUICK, SLOW, USUAL (+3 more)

### Community 76 - "Measuring.kt"
Cohesion: 0.12
Nodes (19): PuzzleAgreementTest, Agreement, main(), Puzzle, score(), Norm, check(), decisions() (+11 more)

### Community 77 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 79 - "GameEntity.kt"
Cohesion: 0.09
Nodes (25): beginning(), mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 82 - "LocalSync.kt"
Cohesion: 0.08
Nodes (12): cancel(), change(), decline(), forget(), PairingUi, SearchProblem, NO_PLACE, NOBODY (+4 more)

### Community 83 - "Appearance.kt"
Cohesion: 0.08
Nodes (29): Notation, FIGURINES, LETTERS, palette(), toBoardStyle(), toCaptureStyle(), toColorTheme(), toMaterial() (+21 more)

### Community 84 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 85 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 86 - "NotebookRepository"
Cohesion: 0.16
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 87 - "PieceMaterial"
Cohesion: 0.13
Nodes (16): PieceMaterial, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+8 more)

### Community 88 - "EnglishTest.kt"
Cohesion: 0.13
Nodes (3): Languages, EnglishTest, firstDayOfWeek()

### Community 89 - "answers.py"
Cohesion: 0.11
Nodes (11): chance(), Engine, key(), lines(), main(), work(), write(), number() (+3 more)

### Community 90 - "Link"
Cohesion: 0.12
Nodes (4): Link, Message, Pieces, NotTheSameSecret

### Community 91 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 92 - "SoundPlayer"
Cohesion: 0.12
Nodes (10): 3. Technology and dependencies, Loudspeaker, PhoneLoudspeaker, Mouth, SoundPlayer, Throat, EXCITED, HOOTING (+2 more)

### Community 93 - "WindowsTest"
Cohesion: 0.12
Nodes (3): StudyWindowsTest, Window, WindowsTest

### Community 94 - ".new"
Cohesion: 0.22
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 95 - "ChessForgeApplication.kt"
Cohesion: 0.12
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 96 - "StudyRepository"
Cohesion: 0.18
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 97 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 98 - "BoardStyle.kt"
Cohesion: 0.10
Nodes (19): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+11 more)

### Community 99 - "Capture"
Cohesion: 0.21
Nodes (12): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+4 more)

### Community 101 - "UciEngine"
Cohesion: 0.12
Nodes (3): EngineSettings, UciEngine, BundledStockfish

### Community 102 - "GameSession"
Cohesion: 0.17
Nodes (3): GameSession, GameStore, Turn

### Community 103 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 104 - "PracticeEntities.kt"
Cohesion: 0.17
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 105 - ".search"
Cohesion: 0.21
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 112 - "TableArtist"
Cohesion: 0.14
Nodes (4): ground(), rememberTableArtist(), TableArtist, Standing

### Community 113 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 116 - "UpdateSettings"
Cohesion: 0.14
Nodes (15): DateDialog(), DetailsSheet(), Words(), Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED, permissionScreen() (+7 more)

### Community 119 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 120 - "Judge"
Cohesion: 0.16
Nodes (3): EndgamesTest, Judge, RepertoireTest

### Community 123 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 125 - "PhoneReader.kt"
Cohesion: 0.16
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 127 - "Throat.kt"
Cohesion: 0.23
Nodes (8): evened(), hooting(), Melody, periods(), Recording, say(), smoothed(), Reader

### Community 128 - "StudyViewModelTest.kt"
Cohesion: 0.32
Nodes (17): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+9 more)

### Community 129 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 130 - "Places.kt"
Cohesion: 0.16
Nodes (4): choose(), Places, Username, PlacesTest

### Community 131 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 132 - "BoardTiltTest"
Cohesion: 0.27
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 133 - "Storyteller.kt"
Cohesion: 0.18
Nodes (8): claims(), Findings, isFaithful(), retold(), Storyteller, tell(), StorytellerTest, Storyteller

### Community 134 - ".`a backup brings everything to another device`"
Cohesion: 0.19
Nodes (3): BackupContents, BackupTest, Device

### Community 135 - "Kind"
Cohesion: 0.15
Nodes (9): DeletionDao, DeletionEntity, Kind, ENTRY, GAME, LINE, NOTE, PLAYER (+1 more)

### Community 136 - "RestingEngine"
Cohesion: 0.19
Nodes (4): RestingEngine, RestingEngineTest, Slow, ChessEngine

### Community 137 - "Twin"
Cohesion: 0.21
Nodes (3): Habits, Choice, Twin

### Community 138 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 139 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 141 - "Coaching"
Cohesion: 0.13
Nodes (11): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, TwoPlayers, Seating (+3 more)

### Community 143 - "PiecePainter.kt"
Cohesion: 0.16
Nodes (3): MaterialSample(), PieceDrawings, piecePainter()

### Community 145 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 151 - "ReminderUi.kt"
Cohesion: 0.19
Nodes (5): playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write()

### Community 152 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 153 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 160 - "Level"
Cohesion: 0.13
Nodes (14): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, habit(), MeasureText (+6 more)

### Community 161 - "Installer.kt"
Cohesion: 0.15
Nodes (5): InstallAnswer, Confirm, Declined, Failed, InstallReceiver

### Community 162 - "BoardSurface.kt"
Cohesion: 0.23
Nodes (4): BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 169 - ".load"
Cohesion: 0.22
Nodes (3): Ambushes, Entry, AmbushTest

### Community 170 - "Backups.kt"
Cohesion: 0.14
Nodes (4): BackupException, Problem, NEWER, UNREADABLE

### Community 171 - ".run"
Cohesion: 0.14
Nodes (5): GameScreenState, Loading, Ready, Unavailable, CoachLog

### Community 173 - "StudyKind"
Cohesion: 0.13
Nodes (15): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+7 more)

### Community 175 - "SparringsScreen.kt"
Cohesion: 0.29
Nodes (6): knownText(), orSpace(), SparringRow, SparringsScreen(), SparringsUi, SparringsViewModel

### Community 177 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 178 - "README.md"
Cohesion: 0.20
Nodes (7): ChessForge, The knowledge base must always fit the code, Working here, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 180 - "Leanings.kt"
Cohesion: 0.36
Nodes (10): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+2 more)

### Community 182 - "Phrasebook"
Cohesion: 0.26
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 186 - "PieceContrastTest.kt"
Cohesion: 0.23
Nodes (4): 4. Screens and navigation, Language, PieceContrastTest, Edge

### Community 189 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 192 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 193 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 194 - "EngineTransport.kt"
Cohesion: 0.27
Nodes (3): EngineLauncher, EngineTransport, ProcessTransport

### Community 198 - "PersistenceTest.kt"
Cohesion: 0.44
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 200 - "ChessForge: assessment and plan"
Cohesion: 0.18
Nodes (11): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+3 more)

### Community 202 - "Phone"
Cohesion: 0.44
Nodes (7): `another username is not even noticed, and a code that is refused shares nothing`(), becomePartners(), meet(), Phone, `two devices with the same username are confirmed once, and then share everything by themselves`(), waitFor(), waitUntilAlike()

### Community 204 - "ColorThemes.kt"
Cohesion: 0.36
Nodes (4): colors(), ColorThemeSample(), Tint, turned()

### Community 207 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 208 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 209 - "Question"
Cohesion: 0.18
Nodes (10): Question, COACHING, DETAILS, DRAW, FINISH, RESIGN, AmbushStage, AVOIDED (+2 more)

### Community 210 - "SparringUi"
Cohesion: 0.36
Nodes (5): Choice, Known, known(), Reply, SparringUi

### Community 215 - "Studied"
Cohesion: 0.36
Nodes (9): check(), look(), main(), readSamples(), Sample, Score, score(), Studied (+1 more)

### Community 220 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 224 - "PartnerStatus"
Cohesion: 0.25
Nodes (8): PartnerStatus, AWAY, FAILED, FORGOTTEN, NEAR, OLDER_HERE, OLDER_THERE, SYNCING

### Community 225 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 226 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 228 - "PromotionPicker"
Cohesion: 0.43
Nodes (4): pieceName(), PromotionPicker(), SquareNode(), SquareNodes()

### Community 229 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 230 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 231 - "Situation"
Cohesion: 0.33
Nodes (6): Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 232 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 234 - "Ending"
Cohesion: 0.33
Nodes (6): Ending, BLACK, DRAW, GOES_ON, NONE, WHITE

### Community 237 - "HootStyle"
Cohesion: 0.40
Nodes (5): HootStyle, EXCITED, HOOTING, TINY, WOBBLY

### Community 238 - "PieceStyle"
Cohesion: 0.40
Nodes (5): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON

### Community 240 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 242 - "UpdateMode"
Cohesion: 0.50
Nodes (4): UpdateMode, AUTOMATIC, OFF, TELL

### Community 243 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 245 - "Answer"
Cohesion: 0.50
Nodes (4): Answer, BUSY, HERE, STRANGER

### Community 247 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

### Community 248 - "StudyState"
Cohesion: 0.67
Nodes (3): StudyState, Loading, Ready

## Knowledge Gaps
- **771 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+766 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1752 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **359 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `GamePanels.kt`, `ChessForgeApp.kt`, `SettingsScreen.kt`, `GameMode`, `Move`, `Game`, `LabViewModel.kt`, `CoachWriter`, `Square`, `ComputerLevel`, `AppContainer.kt`, `GameUiState`, `StudyViewModel.kt`, `LocalSyncTest.kt`, `Chessboard.kt`, `PgnGame`, `Mood`, `Reading.kt`, `Charts.kt`, `AppTest.kt`, `HomeScreen.kt`, `.parse`, `MoveReview`, `SparringViewModel`, `NoActions`, `ChessForgeDatabase`, `LabActions`, `PlayWindowsTest.kt`, `ScreensTest.kt`, `TiltedView`, `.runTest`, `BoardGalleryTest.kt`, `Chessboard`, `ArrowsTest.kt`, `PracticeViewModel.kt`, `CoachTest`, `Measuring.kt`, `GameEntity.kt`, `PracticeViewModelTest`, `NotebookRepository`, `.new`, `BoardStyle.kt`, `GameSession`, `LabViewModelTest`, `RemindersInAppTest.kt`, `ExpressionsTest`, `Coaching`, `PiecePainter.kt`, `TeacherTest`, `.load`, `SparringsScreen.kt`, `PieceShadowsTest.kt`, `PersistenceTest.kt`, `StrategyTest`, `SparringUi`, `Look`, `Studied`, `PromotionPicker`, `GameDetails`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _771 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05109452736318408 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GamePanels.kt`, `ChessForgeApp.kt`, `Side`, `SettingsScreen.kt`, `GameMode`, `Game`, `LabViewModel.kt`, `CoachWriter`, `Square`, `AppContainer.kt`, `GameUiState`, `StudyViewModel.kt`, `Cause`, `LocalSyncTest.kt`, `Chessboard.kt`, `PgnGame`, `Delight.kt`, `AppTest.kt`, `JournalEntry`, `.parse`, `MoveReview`, `SparringViewModel`, `.ui`, `ScreensTest.kt`, `Chessboard`, `ArrowsTest.kt`, `PracticeViewModel.kt`, `CoachTest`, `GameEntity.kt`, `.new`, `BoardStyle.kt`, `BoardInput`, `CoachWriterTest`, `.load`, `Judge`, `StudyViewModelTest.kt`, `Storyteller.kt`, `Twin`, `EditorScreenTest.kt`, `StyledCharacterTest`, `ReviewTest`, `StockfishIntegrationTest`, `.load`, `.parse`, `SparringsScreen.kt`, `.lapse`, `PerftTest`, `SparringUi`, `TrapsTest`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Should `ChessForgeApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.024217406260749915 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `ChessForgeApp.kt`, `Side`, `GameMode`, `Game`, `LabViewModel.kt`, `CoachWriter`, `Square`, `AppContainer.kt`, `GameUiState`, `NoActions`, `StudyViewModel.kt`, `LocalSyncTest.kt`, `Chessboard.kt`, `PgnGame`, `Reading.kt`, `Delight.kt`, `AppTest.kt`, `.parse`, `MoveReview`, `SparringViewModel`, `NoActions`, `EndgameViewModel`, `LabActions`, `TwinRepository.kt`, `.parseUci`, `BoardGalleryTest.kt`, `Chessboard`, `ArrowsTest.kt`, `PracticeViewModel.kt`, `EndgameScreen.kt`, `Measuring.kt`, `GameEntity.kt`, `NotebookRepository`, `WindowsTest`, `.new`, `BoardStyle.kt`, `GameSession`, `BoardInput`, `EndgameActions`, `GameViewModel`, `Judge`, `NoStudyActions`, `SparringViewModelTest`, `SparringActions`, `StudyViewModelTest.kt`, `Twin`, `.play`, `OwnMarks.kt`, `SparringsScreen.kt`, `NoPracticeActions`, `.lapse`, `PersistenceTest.kt`, `SparringUi`, `EndgameWindowsTest.kt`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `Side` be split into smaller, more focused modules?**
  _Cohesion score 0.02929703049120293 - nodes in this community are weakly interconnected._