# Graph Report - ChessForge (2027-01-01)

## Corpus Check
- 460 files · ~411,090 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 116 file(s) not represented in the graph (top: .xml 97, .tsv 5, .ttf 5)

## Summary
- 8020 nodes · 25803 edges · 534 communities (165 shown, 369 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1393 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `32e5cae9`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GameScreen.kt
- ChessForgeApp.kt
- Game
- Move
- assertthat
- Square
- Components.kt
- Chessboard.kt
- SearchRequest
- CoachWriter
- dispatchers
- ProgressScreen.kt
- Cause
- LabViewModel.kt
- ComputerLevel
- Side
- GamePanels.kt
- StudyViewModel.kt
- AppContainer.kt
- NoActions
- PracticeViewModel.kt
- PgnGame
- AppTest.kt
- Mood
- Reading.kt
- JournalEntry
- MoveReview
- Outcome
- AppTest
- SettingsScreen.kt
- OpeningsViewModel.kt
- Quiet
- sounds.py
- Reminders.kt
- .parse
- Updater
- pieces.py
- Sounding
- Art
- SparringViewModel
- Note
- Updates.kt
- NotebookRepository
- ReviewDao
- ReminderUi.kt
- BoardDrawing.kt
- Cue
- planToday
- LabActions
- Sound
- PlayWindowsTest.kt
- TiltedView
- .runTest
- NewGameTest.kt
- Measure
- TalkTest.kt
- Chessboard
- TwinRepository.kt
- .parseUci
- Take
- MainActivity.kt
- CoachTest
- GameRecord
- UpdaterTest
- StudyUi
- Count
- RemindersTest.kt
- Finder.kt
- Settings.kt
- Deed
- Strategy
- PositionTest
- GameEntity.kt
- LocalSync.kt
- Appearance.kt
- HootArtist
- SoundsInAppTest.kt
- PieceMaterial
- answers.py
- ReviewRepository
- Trait
- SoundPlayer
- .call
- Call
- Secrets.kt
- EnglishTest.kt
- Link
- .new
- ChessForgeApplication.kt
- ScreensTest
- Charts.kt
- Measuring.kt
- boards.py
- BoardStyle.kt
- Capture
- UpdatesTest.kt
- ChessForgeDatabase
- GameSession
- PracticeEntities.kt
- Merge
- .search
- .ui
- LabViewModelTest
- BoardInput
- CoachWriterTest
- Rig
- EndgameActions
- BoardColors
- ExpressionsTest
- .load
- UpdateSettings
- GameViewModel
- EndgameViewModel
- BuildHostEngine
- TeachingRepository.kt
- NoStudyActions
- SparringViewModelTest
- steps
- RemindersInAppTest.kt
- MergeTest
- SparringActions
- Throat.kt
- UpdateJob.kt
- ArrowsTest.kt
- StudyViewModelTest.kt
- steps
- TableArtist
- TestGames
- Panels.kt
- PhoneReader.kt
- GameText.kt
- Places.kt
- checks.yml
- BoardTiltTest
- Storyteller.kt
- Aloud
- .`a backup brings everything to another device`
- TeacherTest
- RestingEngine
- EndgameScreen.kt
- EndgameViewModelTest
- knowledge.yml
- release.yml
- SoundPlayerTest
- SettingsRepository
- Coaching
- TrainActions
- PiecePainter.kt
- Benchmarks.kt
- Installer.kt
- UciMessage
- Judge
- .play
- createcomposerule
- HandshakeTest
- UciEngine
- EditorScreenTest.kt
- Journey.kt
- sample_people.py
- BoardSurfaceTest.kt
- StyledCharacterTest
- HootAliveTest.kt
- ReviewTest
- .parse
- TwinStorageTest
- StockfishIntegrationTest
- Level
- LookBackTest
- BoardSurface.kt
- CaptureSceneTest
- WindowsTest
- RetoldTest.kt
- Backups.kt
- Twin
- OwnMarks.kt
- VoiceTest
- .load
- .run
- Habits
- StudyKind
- SparringsScreen.kt
- PieceShadowsTest.kt
- Ground
- PowerSaving.kt
- README.md
- Hinge
- BoardFactsTest
- Leanings.kt
- TwinCardTest.kt
- TiltedBoardTest
- Phrasebook
- ThroatTest
- PieceContrastTest.kt
- .parse
- steps
- ColorThemesTest
- Question
- CarvedStyle
- EngineTransport.kt
- LabScreen
- .layout
- .lapse
- PersistenceTest.kt
- OpeningsTest
- ChessForge: assessment and plan
- Next
- StudyWindowsTest.kt
- .game
- Phone
- BoardPaletteTest.kt
- StrategyTest
- Milestone
- Roadmap
- SparringUi
- ReleaseTest
- PieceShadows
- ForgeColors.kt
- PerftTest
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
- LabPanel
- hooks/knowledge.sh
- CoachDetail
- .weights
- .game
- Ending
- Question
- ChartsTest.kt
- PrivacyTest.kt
- HootStyle
- PieceStyle
- StudyViewModelTest
- Temper
- GameDetails
- UpdateMode
- ComputerStatus
- FakeEngine
- AmbushStage
- SideChoice
- FakeEngine
- Reader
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
8. `Random` - 103 edges
9. `MoveReview` - 95 edges
10. `Art` - 95 edges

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

## Communities (534 total, 369 thin omitted)

### Community 0 - "GameScreen.kt"
Cohesion: 0.05
Nodes (22): GameDrop(), mayBeGames(), marks(), SparringScreen(), AngleSlider(), forge(), ForgeBackground(), call() (+14 more)

### Community 1 - "ChessForgeApp.kt"
Cohesion: 0.02
Nodes (65): rememberSaveEverything(), actions(), UpdateActions, AmbushesRoute, BottomTabs(), ChessForgeApp(), EditorRoute, EndgameDestination() (+57 more)

### Community 2 - "Game"
Cohesion: 0.03
Nodes (41): Advice, Coach, ComputerOpponent, Log, Hint, Talk, Warning, Memory (+33 more)

### Community 3 - "Move"
Cohesion: 0.03
Nodes (41): Witness, captured(), Exchange, Structure, IllegalMoveException, Move, MoveTree, Branch (+33 more)

### Community 4 - "assertthat"
Cohesion: 0.04
Nodes (12): Random, San, JournalTest, NotebookTest, TeachingStorageTest, Score, Centipawns, Mate (+4 more)

### Community 5 - "Square"
Cohesion: 0.04
Nodes (70): findLapse(), Lapse, LapseFinder, between(), beyond(), checks(), discovery(), findIdeas() (+62 more)

### Community 6 - "Components.kt"
Cohesion: 0.05
Nodes (66): PgnProblem, Row, Found(), ImportScreen(), problem(), WhoAreYou(), resultActs(), Fallen() (+58 more)

### Community 7 - "Chessboard.kt"
Cohesion: 0.03
Nodes (22): CapturePreview(), Shown, Confetti(), isCalm(), Paper, ProgressLine(), Stars(), staysOn() (+14 more)

### Community 8 - "SearchRequest"
Cohesion: 0.04
Nodes (32): BundledEngineTest, WinChance, PonderTest, Counting, ChessEngine, EngineException, EngineStrength, Full (+24 more)

### Community 9 - "CoachWriter"
Cohesion: 0.05
Nodes (28): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING, Haul (+20 more)

### Community 10 - "dispatchers"
Cohesion: 0.04
Nodes (29): GameRepository, GameSummary, played(), Problems, depth(), Try, accuracy(), calibration() (+21 more)

### Community 11 - "ProgressScreen.kt"
Cohesion: 0.05
Nodes (48): EvidenceRoute, ProgressActions, Baseline, Estimate, Character, FIGHTER, GUARDIAN, KEEPER (+40 more)

### Community 12 - "Cause"
Cohesion: 0.04
Nodes (42): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+34 more)

### Community 13 - "LabViewModel.kt"
Cohesion: 0.04
Nodes (26): Opening, RepertoireLine, readMoves(), NamedOpening, OpeningNames, Continuation, OpeningTree, NamedVariation (+18 more)

### Community 14 - "ComputerLevel"
Cohesion: 0.04
Nodes (61): TwinState, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5 (+53 more)

### Community 15 - "Side"
Cohesion: 0.04
Nodes (45): Phase, ENDGAME, MIDDLEGAME, OPENING, Quality, BEST, BLUNDER, GOOD (+37 more)

### Community 16 - "GamePanels.kt"
Cohesion: 0.07
Nodes (62): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+54 more)

### Community 17 - "StudyViewModel.kt"
Cohesion: 0.04
Nodes (53): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+45 more)

### Community 18 - "AppContainer.kt"
Cohesion: 0.05
Nodes (40): AppContainer, Past, AcademyActions, Academy, Course, Lesson, readCourse(), Ability (+32 more)

### Community 20 - "PracticeViewModel.kt"
Cohesion: 0.06
Nodes (16): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+8 more)

### Community 21 - "PgnGame"
Cohesion: 0.05
Nodes (10): GameFiles, Pgn, PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest (+2 more)

### Community 22 - "AppTest.kt"
Cohesion: 0.04
Nodes (5): ThemeMode, DARK, LIGHT, SYSTEM, SparringsScreenTest

### Community 23 - "Mood"
Cohesion: 0.05
Nodes (37): Company(), hintActs(), isHeard(), opening(), overviewActs(), toOwnMove(), toTheirMove(), whileWaiting() (+29 more)

### Community 24 - "Reading.kt"
Cohesion: 0.07
Nodes (29): isMated(), isMating(), Observation, GameCounts, advanced(), Decision, earlyQueen(), hasShieldedKing() (+21 more)

### Community 25 - "JournalEntry"
Cohesion: 0.05
Nodes (18): EntryActions, JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION (+10 more)

### Community 26 - "MoveReview"
Cohesion: 0.06
Nodes (15): Alternative, Threat, Analyst, Key, captureBefore(), Effort, LIVE, REVIEW (+7 more)

### Community 27 - "Outcome"
Cohesion: 0.06
Nodes (19): Storage, StorageQueue, LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, StudyStorageTest (+11 more)

### Community 29 - "SettingsScreen.kt"
Cohesion: 0.08
Nodes (30): BoardGalleryTest, Settings, Angle(), BatterySection(), Boards(), BoardSection(), Captures(), Choices() (+22 more)

### Community 30 - "OpeningsViewModel.kt"
Cohesion: 0.05
Nodes (11): readFile(), JournalTheme, OpeningWords, JournalThemesTest, KeptLine, OpeningsUi, OpeningsViewModel, diary() (+3 more)

### Community 31 - "Quiet"
Cohesion: 0.09
Nodes (27): RecordActions, Rating, Span, MONTH, WEEK, EvidenceScreen(), ExampleCard(), Pattern() (+19 more)

### Community 32 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 33 - "Reminders.kt"
Cohesion: 0.08
Nodes (11): isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, usualTime() (+3 more)

### Community 35 - "Updater"
Cohesion: 0.09
Nodes (14): objects(), readReleases(), Release, textOrNull(), ReleaseFeed, Updater, UpdateState, Available (+6 more)

### Community 36 - "pieces.py"
Cohesion: 0.07
Nodes (29): bishop(), box(), closed(), cut(), encoded(), foot(), glass(), king() (+21 more)

### Community 37 - "Sounding"
Cohesion: 0.08
Nodes (15): Castling(), EditorScreen(), explanation(), Palette(), PaletteTile(), BoardTouch, ComponentSoundsTest, Press (+7 more)

### Community 38 - "Art"
Cohesion: 0.04
Nodes (48): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+40 more)

### Community 39 - "SparringViewModel"
Cohesion: 0.11
Nodes (16): AnswerBook, Crossing, Answers, BookMove, Counter, Question, positionKey(), main() (+8 more)

### Community 40 - "Note"
Cohesion: 0.09
Nodes (14): LabRoute, NotesActions, OpeningsActions, Note, item(), NotesActions, NotesScreen(), OpeningsActions (+6 more)

### Community 41 - "Updates.kt"
Cohesion: 0.07
Nodes (13): Updates, Device, AndroidInstaller, Installer, Version, Surroundings, UpdateProblem, DAMAGED (+5 more)

### Community 42 - "NotebookRepository"
Cohesion: 0.10
Nodes (13): DeletionDao, DeletionEntity, Kind, ENTRY, GAME, LINE, NOTE, PLAYER (+5 more)

### Community 43 - "ReviewDao"
Cohesion: 0.11
Nodes (10): ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+2 more)

### Community 44 - "ReminderUi.kt"
Cohesion: 0.09
Nodes (21): EntryActions, EntryScreen(), JournalActions, JournalScreen(), Page(), Themes(), playTune(), rememberAsking() (+13 more)

### Community 45 - "BoardDrawing.kt"
Cohesion: 0.07
Nodes (13): arrows(), checkGlow(), colorOf(), contrastTo(), coordinates(), outline(), piece(), rings() (+5 more)

### Community 46 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 47 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 49 - "Sound"
Cohesion: 0.06
Nodes (35): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+27 more)

### Community 50 - "PlayWindowsTest.kt"
Cohesion: 0.13
Nodes (9): DrawOffer, TimeControl, PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest (+1 more)

### Community 51 - "TiltedView"
Cohesion: 0.13
Nodes (6): BoardGeometry, BoardView, FlatView, tallness(), TiltedView, boardView()

### Community 52 - ".runTest"
Cohesion: 0.25
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 54 - "Measure"
Cohesion: 0.06
Nodes (33): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+25 more)

### Community 56 - "Chessboard"
Cohesion: 0.22
Nodes (4): BoardStyle, Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 57 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 58 - ".parseUci"
Cohesion: 0.15
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 59 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 60 - "MainActivity.kt"
Cohesion: 0.08
Nodes (6): MainActivity, SoundMode, ALL, GAME, OFF, Talking

### Community 61 - "CoachTest"
Cohesion: 0.18
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 64 - "StudyUi"
Cohesion: 0.11
Nodes (19): Future(), SideBySide(), TwoBoards(), buttons(), helpLabel(), marks(), StudyActions, StudyHeader() (+11 more)

### Community 65 - "Count"
Cohesion: 0.16
Nodes (12): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+4 more)

### Community 66 - "RemindersTest.kt"
Cohesion: 0.13
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 67 - "Finder.kt"
Cohesion: 0.10
Nodes (6): Finder, NetworkFinder, ResolveListener, DiscoveryListener, RegistrationListener, Address

### Community 68 - "Settings.kt"
Cohesion: 0.09
Nodes (11): BatterySaving, OFF, ON, WITH_PHONE, TalkingPace, QUICK, SLOW, USUAL (+3 more)

### Community 69 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 70 - "Strategy"
Cohesion: 0.07
Nodes (26): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+18 more)

### Community 72 - "GameEntity.kt"
Cohesion: 0.10
Nodes (26): beginning(), GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord() (+18 more)

### Community 73 - "LocalSync.kt"
Cohesion: 0.08
Nodes (12): cancel(), change(), decline(), forget(), PairingUi, SearchProblem, NO_PLACE, NOBODY (+4 more)

### Community 74 - "Appearance.kt"
Cohesion: 0.08
Nodes (29): Notation, FIGURINES, LETTERS, palette(), toBoardStyle(), toCaptureStyle(), toColorTheme(), toMaterial() (+21 more)

### Community 75 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 77 - "PieceMaterial"
Cohesion: 0.13
Nodes (16): PieceMaterial, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+8 more)

### Community 78 - "answers.py"
Cohesion: 0.11
Nodes (11): chance(), Engine, key(), lines(), main(), work(), write(), number() (+3 more)

### Community 79 - "ReviewRepository"
Cohesion: 0.15
Nodes (6): decodeLines(), encodeLines(), Example, movesText(), readable(), ReviewRepository

### Community 80 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 81 - "SoundPlayer"
Cohesion: 0.12
Nodes (8): 3. Technology and dependencies, Mouth, SoundPlayer, Throat, EXCITED, HOOTING, TINY, WOBBLY

### Community 82 - ".call"
Cohesion: 0.16
Nodes (13): Answer, BUSY, HERE, STRANGER, Call, Connection, Declined, Device (+5 more)

### Community 83 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 85 - "EnglishTest.kt"
Cohesion: 0.14
Nodes (3): Languages, EnglishTest, firstDayOfWeek()

### Community 86 - "Link"
Cohesion: 0.13
Nodes (4): Link, Message, Pieces, NotTheSameSecret

### Community 87 - ".new"
Cohesion: 0.22
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 88 - "ChessForgeApplication.kt"
Cohesion: 0.12
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 89 - "ScreensTest"
Cohesion: 0.11
Nodes (10): TestApplication, ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+2 more)

### Community 90 - "Charts.kt"
Cohesion: 0.12
Nodes (9): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+1 more)

### Community 91 - "Measuring.kt"
Cohesion: 0.14
Nodes (16): `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`(), Norm, check(), decisions(), decode(), encode() (+8 more)

### Community 92 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 93 - "BoardStyle.kt"
Cohesion: 0.10
Nodes (19): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+11 more)

### Community 94 - "Capture"
Cohesion: 0.21
Nodes (12): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+4 more)

### Community 97 - "GameSession"
Cohesion: 0.17
Nodes (3): GameSession, GameStore, Turn

### Community 98 - "PracticeEntities.kt"
Cohesion: 0.17
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 99 - "Merge"
Cohesion: 0.23
Nodes (7): long(), Merge, Mark, MergeResult, rows(), text(), PartnerUi

### Community 100 - ".search"
Cohesion: 0.21
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 107 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 110 - "UpdateSettings"
Cohesion: 0.14
Nodes (15): DateDialog(), DetailsSheet(), Words(), Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED, permissionScreen() (+7 more)

### Community 112 - "EndgameViewModel"
Cohesion: 0.15
Nodes (11): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+3 more)

### Community 114 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 117 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 121 - "Throat.kt"
Cohesion: 0.24
Nodes (9): Loudspeaker, PhoneLoudspeaker, evened(), hooting(), Melody, periods(), Recording, say() (+1 more)

### Community 124 - "StudyViewModelTest.kt"
Cohesion: 0.32
Nodes (17): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+9 more)

### Community 125 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 126 - "TableArtist"
Cohesion: 0.16
Nodes (3): ground(), TableArtist, Standing

### Community 128 - "Panels.kt"
Cohesion: 0.24
Nodes (15): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin (+7 more)

### Community 129 - "PhoneReader.kt"
Cohesion: 0.17
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 130 - "GameText.kt"
Cohesion: 0.25
Nodes (16): draggable(), GameCard(), LibraryScreen(), outcomeArt(), coachingText(), gameKind(), gameTitle(), levelDescription() (+8 more)

### Community 131 - "Places.kt"
Cohesion: 0.16
Nodes (4): choose(), Places, Username, PlacesTest

### Community 132 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 133 - "BoardTiltTest"
Cohesion: 0.27
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 134 - "Storyteller.kt"
Cohesion: 0.18
Nodes (8): claims(), Findings, isFaithful(), retold(), Storyteller, tell(), StorytellerTest, Storyteller

### Community 136 - ".`a backup brings everything to another device`"
Cohesion: 0.19
Nodes (3): BackupContents, BackupTest, Device

### Community 138 - "RestingEngine"
Cohesion: 0.19
Nodes (4): RestingEngine, RestingEngineTest, Slow, ChessEngine

### Community 139 - "EndgameScreen.kt"
Cohesion: 0.19
Nodes (11): Endgame, Goal, DRAW, MATE, QUEEN, buttons(), cardContent(), EndgameActions (+3 more)

### Community 141 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 142 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 144 - "SettingsRepository"
Cohesion: 0.18
Nodes (4): SettingsRepository, Keys, SettingsViewModel, TrainViewModel

### Community 145 - "Coaching"
Cohesion: 0.13
Nodes (11): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, TwoPlayers, Seating (+3 more)

### Community 147 - "PiecePainter.kt"
Cohesion: 0.16
Nodes (3): MaterialSample(), PieceDrawings, piecePainter()

### Community 149 - "Installer.kt"
Cohesion: 0.14
Nodes (5): InstallAnswer, Confirm, Declined, Failed, InstallReceiver

### Community 150 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 155 - "UciEngine"
Cohesion: 0.21
Nodes (3): EngineSettings, UciEngine, BundledStockfish

### Community 157 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 158 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 166 - "Level"
Cohesion: 0.13
Nodes (14): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, habit(), MeasureText (+6 more)

### Community 168 - "BoardSurface.kt"
Cohesion: 0.23
Nodes (4): BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 172 - "Backups.kt"
Cohesion: 0.13
Nodes (4): BackupException, Problem, NEWER, UNREADABLE

### Community 176 - ".load"
Cohesion: 0.22
Nodes (3): Ambushes, Entry, AmbushTest

### Community 177 - ".run"
Cohesion: 0.14
Nodes (5): GameScreenState, Loading, Ready, Unavailable, CoachLog

### Community 178 - "Habits"
Cohesion: 0.17
Nodes (7): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 179 - "StudyKind"
Cohesion: 0.13
Nodes (15): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+7 more)

### Community 180 - "SparringsScreen.kt"
Cohesion: 0.29
Nodes (6): knownText(), orSpace(), SparringRow, SparringsScreen(), SparringsUi, SparringsViewModel

### Community 182 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 184 - "README.md"
Cohesion: 0.20
Nodes (7): ChessForge, The knowledge base must always fit the code, Working here, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 185 - "Hinge"
Cohesion: 0.33
Nodes (9): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop, GameMetrics (+1 more)

### Community 187 - "Leanings.kt"
Cohesion: 0.36
Nodes (10): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+2 more)

### Community 190 - "Phrasebook"
Cohesion: 0.26
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 192 - "PieceContrastTest.kt"
Cohesion: 0.23
Nodes (4): 4. Screens and navigation, Language, PieceContrastTest, Edge

### Community 194 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 196 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 197 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 198 - "EngineTransport.kt"
Cohesion: 0.27
Nodes (3): EngineLauncher, EngineTransport, ProcessTransport

### Community 199 - "LabScreen"
Cohesion: 0.21
Nodes (4): LabHeader(), LabMenu(), LabScreen(), title()

### Community 202 - "PersistenceTest.kt"
Cohesion: 0.44
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 204 - "ChessForge: assessment and plan"
Cohesion: 0.18
Nodes (11): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+3 more)

### Community 205 - "Next"
Cohesion: 0.36
Nodes (7): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status()

### Community 208 - "Phone"
Cohesion: 0.44
Nodes (7): `another username is not even noticed, and a code that is refused shares nothing`(), becomePartners(), meet(), Phone, `two devices with the same username are confirmed once, and then share everything by themselves`(), waitFor(), waitUntilAlike()

### Community 211 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 212 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 213 - "SparringUi"
Cohesion: 0.36
Nodes (5): Choice, Known, known(), Reply, SparringUi

### Community 215 - "PieceShadows"
Cohesion: 0.40
Nodes (3): Patch, PieceShadows, Slice

### Community 220 - "Studied"
Cohesion: 0.36
Nodes (9): check(), look(), main(), readSamples(), Sample, Score, score(), Studied (+1 more)

### Community 225 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 229 - "PartnerStatus"
Cohesion: 0.25
Nodes (8): PartnerStatus, AWAY, FAILED, FORGOTTEN, NEAR, OLDER_HERE, OLDER_THERE, SYNCING

### Community 230 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 231 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 233 - "PromotionPicker"
Cohesion: 0.43
Nodes (4): pieceName(), PromotionPicker(), SquareNode(), SquareNodes()

### Community 234 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 235 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 236 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 237 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 239 - "Ending"
Cohesion: 0.33
Nodes (6): Ending, BLACK, DRAW, GOES_ON, NONE, WHITE

### Community 240 - "Question"
Cohesion: 0.33
Nodes (6): Question, COACHING, DETAILS, DRAW, FINISH, RESIGN

### Community 244 - "HootStyle"
Cohesion: 0.40
Nodes (5): HootStyle, EXCITED, HOOTING, TINY, WOBBLY

### Community 245 - "PieceStyle"
Cohesion: 0.40
Nodes (5): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON

### Community 247 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 249 - "UpdateMode"
Cohesion: 0.50
Nodes (4): UpdateMode, AUTOMATIC, OFF, TELL

### Community 250 - "ComputerStatus"
Cohesion: 0.50
Nodes (4): ComputerStatus, FAILED, IDLE, THINKING

### Community 252 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 253 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 256 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

### Community 257 - "StudyState"
Cohesion: 0.67
Nodes (3): StudyState, Loading, Ready

## Knowledge Gaps
- **771 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+766 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1752 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **369 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `GameScreen.kt`, `ChessForgeApp.kt`, `Game`, `Move`, `assertthat`, `Square`, `Components.kt`, `Chessboard.kt`, `SearchRequest`, `CoachWriter`, `dispatchers`, `LabViewModel.kt`, `ComputerLevel`, `GamePanels.kt`, `StudyViewModel.kt`, `PracticeViewModel.kt`, `PgnGame`, `AppTest.kt`, `Mood`, `Reading.kt`, `MoveReview`, `SettingsScreen.kt`, `OpeningsViewModel.kt`, `.parse`, `Sounding`, `SparringViewModel`, `NotebookRepository`, `BoardDrawing.kt`, `PlayWindowsTest.kt`, `TiltedView`, `.runTest`, `Chessboard`, `CoachTest`, `StudyUi`, `GameEntity.kt`, `.new`, `Measuring.kt`, `BoardStyle.kt`, `ChessForgeDatabase`, `GameSession`, `LabViewModelTest`, `ExpressionsTest`, `RemindersInAppTest.kt`, `ArrowsTest.kt`, `Panels.kt`, `GameText.kt`, `TeacherTest`, `EndgameScreen.kt`, `Coaching`, `PiecePainter.kt`, `.load`, `SparringsScreen.kt`, `PieceShadowsTest.kt`, `PersistenceTest.kt`, `StrategyTest`, `SparringUi`, `Look`, `Studied`, `PromotionPicker`, `GameDetails`, `SideChoice`, `.keep`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _771 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GameScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.052083333333333336 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GameScreen.kt`, `ChessForgeApp.kt`, `Game`, `assertthat`, `Square`, `Chessboard.kt`, `SearchRequest`, `CoachWriter`, `dispatchers`, `Cause`, `LabViewModel.kt`, `Side`, `GamePanels.kt`, `StudyViewModel.kt`, `AppContainer.kt`, `PracticeViewModel.kt`, `PgnGame`, `AppTest.kt`, `JournalEntry`, `MoveReview`, `SettingsScreen.kt`, `.parse`, `Sounding`, `SparringViewModel`, `Chessboard`, `CoachTest`, `StudyUi`, `GameEntity.kt`, `.new`, `BoardStyle.kt`, `BoardInput`, `CoachWriterTest`, `.load`, `ArrowsTest.kt`, `StudyViewModelTest.kt`, `TestGames`, `Panels.kt`, `Storyteller.kt`, `EndgameScreen.kt`, `Judge`, `EditorScreenTest.kt`, `StyledCharacterTest`, `ReviewTest`, `.parse`, `StockfishIntegrationTest`, `Twin`, `.load`, `SparringsScreen.kt`, `.lapse`, `SparringUi`, `TrapsTest`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Should `ChessForgeApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.024105960264900663 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GameScreen.kt`, `ChessForgeApp.kt`, `Game`, `assertthat`, `Square`, `Chessboard.kt`, `SearchRequest`, `CoachWriter`, `dispatchers`, `Cause`, `LabViewModel.kt`, `Side`, `GamePanels.kt`, `StudyViewModel.kt`, `AppContainer.kt`, `PracticeViewModel.kt`, `PgnGame`, `AppTest.kt`, `Reading.kt`, `MoveReview`, `SettingsScreen.kt`, `.parse`, `SparringViewModel`, `Note`, `NotebookRepository`, `LabActions`, `Chessboard`, `TwinRepository.kt`, `.parseUci`, `StudyUi`, `GameEntity.kt`, `.new`, `Measuring.kt`, `BoardStyle.kt`, `GameSession`, `BoardInput`, `EndgameActions`, `GameViewModel`, `EndgameViewModel`, `NoStudyActions`, `SparringViewModelTest`, `SparringActions`, `ArrowsTest.kt`, `StudyViewModelTest.kt`, `TestGames`, `Panels.kt`, `EndgameScreen.kt`, `Judge`, `.play`, `Twin`, `OwnMarks.kt`, `Habits`, `SparringsScreen.kt`, `.lapse`, `PersistenceTest.kt`, `StudyWindowsTest.kt`, `SparringUi`, `EndgameWindowsTest.kt`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.03466955579631636 - nodes in this community are weakly interconnected._