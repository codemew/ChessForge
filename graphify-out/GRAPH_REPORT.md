# Graph Report - ChessForge (2026-12-30)

## Corpus Check
- 424 files · ~408,084 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 126 file(s) not represented in the graph (top: .xml 108, .ttf 5, .tsv 4)

## Summary
- 7107 nodes · 23070 edges · 424 communities (166 shown, 258 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1199 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `233a8ed7`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- EngineLine
- GameScreen.kt
- Sound
- UciEngine
- .ui
- Chessboard.kt
- Art
- Components.kt
- Game
- assertthat
- NoActions
- Coaching
- RecordScreen.kt
- Panels.kt
- PracticeViewModelTest
- Reading.kt
- Lesson
- Measure
- ReviewStorageTest.kt
- ProgressScreen.kt
- ProgressViewModel.kt
- Twin
- ChessForgeApp.kt
- sounds.py
- AppTest
- CoachCard.kt
- SettingsScreen.kt
- Progress
- Expressions.kt
- ChessForgeTheme
- Academy.kt
- StudyViewModel.kt
- Ambush
- BoardDrawing.kt
- pieces.py
- Outcome
- Cue
- Coach
- TiltedView
- LanguagesTest.kt
- PiecePainter.kt
- ReviewRepository
- ScreensTest.kt
- Updater
- TrainScreen.kt
- Screens
- RetoldTest.kt
- GameRecord
- Strategy
- .new
- LabViewModel.kt
- TrainActions
- GamePanels.kt
- Line
- .runTest
- Take
- GameDrop.kt
- SoundsInAppTest.kt
- CoachWriter.kt
- CoachWriter
- .parse
- Appearance.kt
- .read
- PracticeUi
- AppTest.kt
- Reminders.kt
- Deed
- Piece
- PositionTest
- NotebookRepository
- GameViewModel
- CoachTest
- Size
- EndgameScreen.kt
- UpdaterTest
- GameEntity.kt
- RemindersTest.kt
- JournalEntry
- Settings.kt
- Square
- Trait
- LabViewModel
- Call
- MainActivity.kt
- NewGameTest.kt
- GameSession
- JournalRepository
- BoardStyle.kt
- UpdatesTest.kt
- EndgameActions
- Cause
- GameRepository
- Chessboard
- .parse
- Step
- HootArtist
- Version
- boards.py
- BoardSurface.kt
- Count
- GameUiState
- EndgameViewModel
- BoardInput
- CoachWriterTest
- Mood
- BuildHostEngine
- BoardColors
- ReviewEntities.kt
- PracticeEntities.kt
- ReviewDao
- .load
- NoStudyActions
- JournalTheme
- ChessForgeApplication.kt
- RemindersInAppTest.kt
- Measuring.kt
- .answers
- TeachingRepository.kt
- Rig
- .leave
- GameFiles.kt
- sample_people.py
- checks.yml
- steps
- ProgressActions
- .parseUci
- CarvedStyle
- ChessForge: assessment and plan
- LabViewModelTest
- BoardTiltTest
- viewmodelscope
- StudyUi
- solve
- EndgameViewModelTest
- UpdateProblem
- knowledge.yml
- release.yml
- OpeningsViewModel.kt
- Benchmarks.kt
- Challenge
- UciMessage
- GameScreen
- CaptureScene.kt
- Phrasebook
- Journey.kt
- ReviewTest
- LabWindowsTest
- MonthChart
- Installer.kt
- SoundPlayerTest
- WindowsTest
- ReminderUi.kt
- DefaultLifecycleObserver
- Storage
- HootAliveTest.kt
- MoveReview
- Lists.kt
- Reminders
- BoardSurfaceTest.kt
- Updates.kt
- .of
- ImportViewModel.kt
- .`a backup brings everything to another device`
- Look
- SoundPlayer
- TalkWriterTest
- UpdateJob.kt
- README.md
- Hinge
- BoardPaletteTest.kt
- .game
- Style
- Choice
- LookBackTest
- StudyKind
- TwinCardTest.kt
- UpdateSettings
- steps
- CaptureSceneTest
- TiltedBoardTest
- Remark
- Translated.kt
- BoardFactsTest
- .parse
- TwinStorageTest
- Level
- NewGameViewModel.kt
- ProfileTest
- GameText.kt
- Opponent
- steps
- PieceContrastTest.kt
- ColorThemesTest
- Question
- Haul
- reactionTo
- StudySoundsTest
- tests
- .layout
- .lapse
- .read
- OpeningsTest
- nextLesson
- StrategyTest
- suggestLevel
- Roadmap
- Stage
- VoiceTest
- .write
- MoveTreeTest
- PerftTest
- .traits
- TaskText.kt
- .`an explanation keeps squares and moves as they are, and writes other numbers in Bengali`
- Hinges.kt
- .of
- Quality
- WarmUpTest
- .of
- .import
- .tasks
- TrapsTest
- ChessForge
- OwnMarks
- TranslationTest.kt
- LabPanel
- TaskTextTest.kt
- EvidenceViewModel.kt
- Mood.kt
- material
- DragAndDropTarget
- hooks/knowledge.sh
- CoachLog
- ReminderTime
- .game
- UpdateActions
- PrivacyTest.kt
- LabSource
- Arrival
- semanticsproperties
- Temper
- ComputerStatus
- Goal
- Reason
- Question
- AmbushStage
- SideChoice
- Work
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 303 edges
2. `Position` - 283 edges
3. `Side` - 267 edges
4. `Square` - 188 edges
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

## Communities (424 total, 258 thin omitted)

### Community 0 - "Move"
Cohesion: 0.03
Nodes (64): captureBefore(), Witness, Phase, ENDGAME, MIDDLEGAME, OPENING, captured(), Exchange (+56 more)

### Community 1 - "EngineLine"
Cohesion: 0.04
Nodes (31): BundledEngineTest, Analyst, Key, Effort, LIVE, REVIEW, THREAT, WinChance (+23 more)

### Community 2 - "GameScreen.kt"
Cohesion: 0.07
Nodes (6): item(), LicencesScreen(), ForgeBackground(), AngleSheet(), canTiltBoard(), ViewSwitch()

### Community 3 - "Sound"
Cohesion: 0.03
Nodes (44): Company(), ChartsTest, EndgameWindowsTest, CapturePreviewTest, Sound, ANSWER, BACK, CAPTURE (+36 more)

### Community 4 - "UciEngine"
Cohesion: 0.04
Nodes (27): TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine (+19 more)

### Community 5 - ".ui"
Cohesion: 0.06
Nodes (12): reactionTo(), ExpressionsTest, GameSoundsTest, MilestonesTest, PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest (+4 more)

### Community 6 - "Chessboard.kt"
Cohesion: 0.03
Nodes (12): AngleSlider(), CapturePreview(), Shown, boardView(), pieceName(), PromotionPicker(), SquareNode(), SquareNodes() (+4 more)

### Community 7 - "Art"
Cohesion: 0.04
Nodes (77): GameSummary, draggable(), GameCard(), LibraryScreen(), outcomeArt(), Fallen(), GameOver(), Numbers() (+69 more)

### Community 8 - "Components.kt"
Cohesion: 0.05
Nodes (45): PgnProblem, TwinState, AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason() (+37 more)

### Community 9 - "Game"
Cohesion: 0.05
Nodes (38): JournalTest, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5 (+30 more)

### Community 10 - "assertthat"
Cohesion: 0.05
Nodes (14): Random, Advice, Alternative, Threat, Evaluated, Fen, San, Score (+6 more)

### Community 12 - "Coaching"
Cohesion: 0.06
Nodes (33): Memory, Fresh, Teacher, Thought, BeenHere, LessonMove, LessonOver, Moment (+25 more)

### Community 13 - "RecordScreen.kt"
Cohesion: 0.06
Nodes (30): RecordActions, Rating, change(), depth(), LookBack, Span, MONTH, WEEK (+22 more)

### Community 14 - "Panels.kt"
Cohesion: 0.05
Nodes (24): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), color(), ContinuationRow(), EnginePanel() (+16 more)

### Community 15 - "PracticeViewModelTest"
Cohesion: 0.05
Nodes (13): Indifferent, FakeEngine, Finished, PracticeStep, Failed, Finding, Hint, NotYet (+5 more)

### Community 16 - "Reading.kt"
Cohesion: 0.07
Nodes (29): isMated(), isMating(), Observation, GameCounts, advanced(), Decision, earlyQueen(), hasShieldedKing() (+21 more)

### Community 17 - "Lesson"
Cohesion: 0.06
Nodes (35): AcademyActions, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE, ENDGAMES (+27 more)

### Community 18 - "Measure"
Cohesion: 0.05
Nodes (49): Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+41 more)

### Community 19 - "ReviewStorageTest.kt"
Cohesion: 0.04
Nodes (9): BackupContents, BackupException, Problem, NEWER, UNREADABLE, StudyStorageTest, TeachingStorageTest, main() (+1 more)

### Community 20 - "ProgressScreen.kt"
Cohesion: 0.09
Nodes (38): Estimate, Source, GAMES, TASKS, Standing, CharacterCard(), tasteNumbers(), EvidenceScreen() (+30 more)

### Community 21 - "ProgressViewModel.kt"
Cohesion: 0.06
Nodes (29): Academy, Diary, Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES (+21 more)

### Community 22 - "Twin"
Cohesion: 0.08
Nodes (21): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Evidence (+13 more)

### Community 23 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (31): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+23 more)

### Community 24 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 26 - "CoachCard.kt"
Cohesion: 0.08
Nodes (21): ForgeIconButton(), Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText() (+13 more)

### Community 27 - "SettingsScreen.kt"
Cohesion: 0.10
Nodes (27): BoardGalleryTest, AppLanguage, BENGALI, ENGLISH, SYSTEM, Settings, Angle(), Boards() (+19 more)

### Community 28 - "Progress"
Cohesion: 0.09
Nodes (17): PracticeRepository, Today, Attempt, Exercise, Mastery, LEARNING, MASTERED, NEW (+9 more)

### Community 29 - "Expressions.kt"
Cohesion: 0.07
Nodes (13): hintActs(), isHeard(), opening(), overviewActs(), resultActs(), reviewActs(), toOwnMove(), toTheirMove() (+5 more)

### Community 30 - "ChessForgeTheme"
Cohesion: 0.11
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 31 - "Academy.kt"
Cohesion: 0.08
Nodes (19): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+11 more)

### Community 32 - "StudyViewModel.kt"
Cohesion: 0.09
Nodes (23): Problems, startOfDay(), Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY (+15 more)

### Community 33 - "Ambush"
Cohesion: 0.08
Nodes (9): Shelf, Ambush, Ambushes, Entry, AmbushTest, openingOf(), StyledCharacterTest, main() (+1 more)

### Community 34 - "BoardDrawing.kt"
Cohesion: 0.07
Nodes (9): checkGlow(), colorOf(), contrastTo(), coordinates(), outline(), piece(), squares(), tint() (+1 more)

### Community 35 - "pieces.py"
Cohesion: 0.08
Nodes (23): bishop(), box(), closed(), cut(), encoded(), foot(), king(), knight() (+15 more)

### Community 36 - "Outcome"
Cohesion: 0.11
Nodes (15): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+7 more)

### Community 37 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 38 - "Coach"
Cohesion: 0.10
Nodes (10): Coach, ComputerOpponent, Log, CoachState, Failed, Hint, Silent, Talk (+2 more)

### Community 39 - "TiltedView"
Cohesion: 0.12
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 40 - "LanguagesTest.kt"
Cohesion: 0.11
Nodes (3): Languages, TestApplication, LanguagesTest

### Community 41 - "PiecePainter.kt"
Cohesion: 0.09
Nodes (19): PieceMaterial, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+11 more)

### Community 42 - "ReviewRepository"
Cohesion: 0.10
Nodes (11): GameReview, ExampleRow, decodeLines(), Example, movesText(), readable(), ReviewRepository, toEntity() (+3 more)

### Community 43 - "ScreensTest.kt"
Cohesion: 0.08
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 44 - "Updater"
Cohesion: 0.12
Nodes (11): Release, ReleaseFeed, Surroundings, Updater, UpdateState, Available, Checking, Downloading (+3 more)

### Community 45 - "TrainScreen.kt"
Cohesion: 0.12
Nodes (19): OpeningsActions, item(), NotesActions, NotesScreen(), OpeningsActions, OpeningsScreen(), Page(), Repertoire() (+11 more)

### Community 46 - "Screens"
Cohesion: 0.11
Nodes (16): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+8 more)

### Community 47 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 48 - "GameRecord"
Cohesion: 0.15
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 49 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 50 - ".new"
Cohesion: 0.16
Nodes (14): beginning(), `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`() (+6 more)

### Community 51 - "LabViewModel.kt"
Cohesion: 0.13
Nodes (13): NamedOpening, positionKey(), Continuation, OpeningTree, NamedVariation, Variations, Famous, OpeningTreeTest (+5 more)

### Community 52 - "TrainActions"
Cohesion: 0.06
Nodes (4): PracticeRoute, HomeActions, MistakesActions, TrainActions

### Community 53 - "GamePanels.kt"
Cohesion: 0.16
Nodes (24): BrowseControls(), Captured(), ClockFace(), clockSound(), clockText(), drawOffer(), FriendCard(), gameButtons() (+16 more)

### Community 54 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 55 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 56 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 57 - "GameDrop.kt"
Cohesion: 0.10
Nodes (10): GameDrop(), mayBeGames(), toIntent(), colors(), ColorThemeSample(), forge(), Tint, turned() (+2 more)

### Community 58 - "SoundsInAppTest.kt"
Cohesion: 0.14
Nodes (5): SoundsInAppTest, SoundMode, ALL, GAME, OFF

### Community 59 - "CoachWriter.kt"
Cohesion: 0.07
Nodes (21): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING, Lapse (+13 more)

### Community 62 - "Appearance.kt"
Cohesion: 0.07
Nodes (32): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON, taskWords(), palette(), toBoardStyle() (+24 more)

### Community 63 - ".read"
Cohesion: 0.12
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 64 - "PracticeUi"
Cohesion: 0.11
Nodes (13): buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState (+5 more)

### Community 66 - "Reminders.kt"
Cohesion: 0.11
Nodes (11): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+3 more)

### Community 67 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 68 - "Piece"
Cohesion: 0.08
Nodes (23): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+15 more)

### Community 70 - "NotebookRepository"
Cohesion: 0.16
Nodes (5): Note, NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 71 - "GameViewModel"
Cohesion: 0.10
Nodes (6): GameScreenState, Loading, Ready, Unavailable, GameViewModel, Viewing

### Community 72 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 73 - "Size"
Cohesion: 0.13
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 74 - "EndgameScreen.kt"
Cohesion: 0.13
Nodes (20): EditorScreen(), Palette(), PaletteTile(), buttons(), helpLabel(), marks(), StudyActions, StudyHeader() (+12 more)

### Community 76 - "GameEntity.kt"
Cohesion: 0.09
Nodes (24): mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary(), words() (+16 more)

### Community 78 - "JournalEntry"
Cohesion: 0.12
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 79 - "Settings.kt"
Cohesion: 0.09
Nodes (11): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+3 more)

### Community 80 - "Square"
Cohesion: 0.16
Nodes (3): TipFinder, PuzzleAgreementTest, Square

### Community 81 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 82 - "LabViewModel"
Cohesion: 0.14
Nodes (3): EngineUi, LabUi, LabViewModel

### Community 83 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 86 - "GameSession"
Cohesion: 0.17
Nodes (5): DrawOffer, GameSession, GameStore, SessionState, Turn

### Community 87 - "JournalRepository"
Cohesion: 0.18
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 88 - "BoardStyle.kt"
Cohesion: 0.10
Nodes (19): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+11 more)

### Community 91 - "Cause"
Cohesion: 0.09
Nodes (21): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+13 more)

### Community 93 - "Chessboard"
Cohesion: 0.17
Nodes (9): arrows(), ground(), rings(), target(), BoardDiagram(), Chessboard(), rememberTableArtist(), TableArtist (+1 more)

### Community 94 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 95 - "Step"
Cohesion: 0.16
Nodes (5): Step, Made, Reach, Vision, VisionTask

### Community 96 - "HootArtist"
Cohesion: 0.15
Nodes (4): scale(), HootArtist, Pose, portrait()

### Community 97 - "Version"
Cohesion: 0.14
Nodes (6): objects(), readReleases(), textOrNull(), Version, Ready, ReleaseTest

### Community 98 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 99 - "BoardSurface.kt"
Cohesion: 0.13
Nodes (6): 4. Screens and navigation, Languages, BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 100 - "Count"
Cohesion: 0.17
Nodes (13): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+5 more)

### Community 101 - "GameUiState"
Cohesion: 0.24
Nodes (19): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+11 more)

### Community 102 - "EndgameViewModel"
Cohesion: 0.15
Nodes (12): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+4 more)

### Community 105 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 107 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 108 - "ReviewEntities.kt"
Cohesion: 0.19
Nodes (8): GameEntity, CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity

### Community 109 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 113 - "JournalTheme"
Cohesion: 0.11
Nodes (3): JournalActions, JournalTheme, JournalThemesTest

### Community 114 - "ChessForgeApplication.kt"
Cohesion: 0.13
Nodes (8): ChessForgeApplication, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner, UpdaterOwner

### Community 116 - "Measuring.kt"
Cohesion: 0.17
Nodes (16): Agreement, main(), Puzzle, score(), check(), decisions(), decode(), encode() (+8 more)

### Community 117 - ".answers"
Cohesion: 0.18
Nodes (3): findLapse(), LapseFinder, WarmUp

### Community 118 - "TeachingRepository.kt"
Cohesion: 0.19
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 120 - ".leave"
Cohesion: 0.13
Nodes (4): EditorRoute, EntryActions, NotesActions, EntryActions

### Community 122 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 123 - "checks.yml"
Cohesion: 0.10
Nodes (20): concurrency, cancel-in-progress, group, defaults, run, jobs, map, name (+12 more)

### Community 124 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 126 - ".parseUci"
Cohesion: 0.29
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 127 - "CarvedStyle"
Cohesion: 0.09
Nodes (20): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT (+12 more)

### Community 128 - "ChessForge: assessment and plan"
Cohesion: 0.10
Nodes (20): 10. Testing strategy, 1. Repository assessment, 5. Chess engine integration, 6. AI coaching architecture, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+12 more)

### Community 130 - "BoardTiltTest"
Cohesion: 0.27
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 131 - "viewmodelscope"
Cohesion: 0.16
Nodes (5): LibraryState, Loading, Ready, LibraryViewModel, SettingsViewModel

### Community 132 - "StudyUi"
Cohesion: 0.15
Nodes (5): Sight, Blind, Open, StudyUi, StudyWindowsTest

### Community 133 - "solve"
Cohesion: 0.29
Nodes (18): StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`() (+10 more)

### Community 135 - "UpdateProblem"
Cohesion: 0.15
Nodes (9): AndroidInstaller, Installer, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED (+1 more)

### Community 136 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 137 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 138 - "OpeningsViewModel.kt"
Cohesion: 0.19
Nodes (5): RepertoireLine, OpeningWords, KeptLine, OpeningsUi, OpeningsViewModel

### Community 140 - "Challenge"
Cohesion: 0.31
Nodes (6): played(), beatenStyles(), Challenge, nextChallenge(), Played, ChallengeTest

### Community 141 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 142 - "GameScreen"
Cohesion: 0.39
Nodes (5): GameParts, GameScreen(), handleShortcut(), rememberResultShown(), settledOrientation()

### Community 143 - "CaptureScene.kt"
Cohesion: 0.40
Nodes (5): Actor, Capture, Scene, Circle, Spark

### Community 144 - "Phrasebook"
Cohesion: 0.21
Nodes (4): Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 145 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 148 - "MonthChart"
Cohesion: 0.15
Nodes (9): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+1 more)

### Community 149 - "Installer.kt"
Cohesion: 0.15
Nodes (5): InstallAnswer, Confirm, Declined, Failed, InstallReceiver

### Community 152 - "ReminderUi.kt"
Cohesion: 0.20
Nodes (4): rememberAsking(), ReminderQuestion(), ReminderSettings(), write()

### Community 157 - "Lists.kt"
Cohesion: 0.30
Nodes (8): Studied, AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage(), status()

### Community 161 - ".of"
Cohesion: 0.22
Nodes (14): isOpenFile(), MoveFact, ActivatesKing, Attacks, Castles, Develops, GivesCheck, OpenFile (+6 more)

### Community 162 - "ImportViewModel.kt"
Cohesion: 0.28
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 164 - "Look"
Cohesion: 0.13
Nodes (15): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+7 more)

### Community 168 - "README.md"
Cohesion: 0.20
Nodes (7): ChessForge, The knowledge base must always fit the code, Working here, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 169 - "Hinge"
Cohesion: 0.33
Nodes (9): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop, GameMetrics (+1 more)

### Community 171 - ".game"
Cohesion: 0.26
Nodes (3): PgnReader, Node, Reader

### Community 172 - "Style"
Cohesion: 0.14
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 173 - "Choice"
Cohesion: 0.20
Nodes (4): Choice, choices(), decisionsOf(), Look

### Community 175 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 177 - "UpdateSettings"
Cohesion: 0.27
Nodes (8): permissionScreen(), reason(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateQuestion(), UpdateSettings()

### Community 178 - "steps"
Cohesion: 0.18
Nodes (14): FOLDERS, TASK, steps, env, if, name, run, uses (+6 more)

### Community 186 - "Level"
Cohesion: 0.15
Nodes (12): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, toDetail(), Detail (+4 more)

### Community 187 - "NewGameViewModel.kt"
Cohesion: 0.24
Nodes (8): Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), NewGameState, NewGameViewModel

### Community 189 - "GameText.kt"
Cohesion: 0.37
Nodes (11): coachingText(), gameKind(), gameTitle(), levelDescription(), moveNumber(), outcomeText(), playerName(), resultText() (+3 more)

### Community 190 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 191 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 195 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 196 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 199 - "tests"
Cohesion: 0.17
Nodes (12): folders, key, part, task, tests, include, fail-fast, matrix (+4 more)

### Community 207 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (built), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 208 - "Stage"
Cohesion: 0.20
Nodes (10): Stage, AlmostRight, Checking, NotYet, Predicted, Predicting, Reading, Sure (+2 more)

### Community 214 - "TaskText.kt"
Cohesion: 0.28
Nodes (4): blindWords(), hint(), pieces(), placeWords()

### Community 218 - "Quality"
Cohesion: 0.25
Nodes (6): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE

### Community 224 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 227 - "TranslationTest.kt"
Cohesion: 0.57
Nodes (4): `a translated text names the same squares and moves, and none is left in English`(), lines(), parts(), `positions, moves and everything else that is no text are the same in every language`()

### Community 228 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 230 - "EvidenceViewModel.kt"
Cohesion: 0.38
Nodes (4): Claim, Counted, Mistake, EvidenceViewModel

### Community 231 - "Mood.kt"
Cohesion: 0.48
Nodes (4): aim(), fading(), hop(), wave()

### Community 232 - "material"
Cohesion: 0.43
Nodes (6): glass(), material(), between(), math_of(), node(), steps()

### Community 234 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 236 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 241 - "LabSource"
Cohesion: 0.40
Nodes (4): LabSource, Played, Saved, Setup

### Community 242 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 244 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 245 - "ComputerStatus"
Cohesion: 0.50
Nodes (4): ComputerStatus, FAILED, IDLE, THINKING

### Community 246 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 247 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 248 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 249 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 250 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 251 - "Work"
Cohesion: 0.50
Nodes (4): Work, Failed, None, Running

### Community 255 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **725 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+720 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1497 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **258 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Move` to `EngineLine`, `GameScreen.kt`, `Sound`, `UciEngine`, `.ui`, `Chessboard.kt`, `Art`, `Components.kt`, `Game`, `assertthat`, `Coaching`, `Panels.kt`, `PracticeViewModelTest`, `Reading.kt`, `ReviewStorageTest.kt`, `ChessForgeApp.kt`, `SettingsScreen.kt`, `Expressions.kt`, `ChessForgeTheme`, `Academy.kt`, `StudyViewModel.kt`, `Ambush`, `BoardDrawing.kt`, `Coach`, `TiltedView`, `PiecePainter.kt`, `ReviewRepository`, `ScreensTest.kt`, `.new`, `LabViewModel.kt`, `GamePanels.kt`, `Line`, `.runTest`, `CoachWriter.kt`, `CoachWriter`, `.parse`, `PracticeUi`, `AppTest.kt`, `Piece`, `NotebookRepository`, `CoachTest`, `Size`, `GameEntity.kt`, `Square`, `LabViewModel`, `GameSession`, `GameRepository`, `Chessboard`, `.parse`, `Step`, `GameUiState`, `BuildHostEngine`, `ReviewEntities.kt`, `RemindersInAppTest.kt`, `Measuring.kt`, `.answers`, `GameFiles.kt`, `LabViewModelTest`, `OpeningsViewModel.kt`, `GameScreen`, `CaptureScene.kt`, `ImportViewModel.kt`, `Look`, `Choice`, `Remark`, `GameText.kt`, `StrategyTest`, `TaskText.kt`, `Quality`, `.import`, `TranslationTest.kt`, `SideChoice`?**
  _High betweenness centrality (0.102) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _725 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.031184775936157153 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `EngineLine`, `GameScreen.kt`, `Sound`, `UciEngine`, `.ui`, `Chessboard.kt`, `Art`, `Game`, `assertthat`, `Coaching`, `Panels.kt`, `ReviewStorageTest.kt`, `ChessForgeApp.kt`, `SettingsScreen.kt`, `Progress`, `ChessForgeTheme`, `Academy.kt`, `StudyViewModel.kt`, `Ambush`, `ScreensTest.kt`, `RetoldTest.kt`, `GameRecord`, `.new`, `LabViewModel.kt`, `Line`, `CoachWriter.kt`, `CoachWriter`, `.parse`, `PracticeUi`, `Piece`, `CoachTest`, `EndgameScreen.kt`, `GameEntity.kt`, `JournalEntry`, `Square`, `LabViewModel`, `JournalRepository`, `Chessboard`, `.parse`, `Step`, `GameUiState`, `BoardInput`, `CoachWriterTest`, `.answers`, `StudyUi`, `CaptureScene.kt`, `ReviewTest`, `LabWindowsTest`, `MoveReview`, `.of`, `ImportViewModel.kt`, `.game`, `Choice`, `Remark`, `.lapse`, `.write`, `TaskText.kt`, `.of`, `TrapsTest`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.04495927218872316 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `EngineLine`, `GameScreen.kt`, `Sound`, `UciEngine`, `.ui`, `Chessboard.kt`, `Game`, `assertthat`, `NoActions`, `Coaching`, `Panels.kt`, `PracticeViewModelTest`, `Reading.kt`, `ReviewStorageTest.kt`, `Twin`, `ChessForgeApp.kt`, `SettingsScreen.kt`, `ChessForgeTheme`, `Academy.kt`, `StudyViewModel.kt`, `Ambush`, `Outcome`, `Coach`, `ReviewRepository`, `Screens`, `.new`, `LabViewModel.kt`, `Line`, `CoachWriter.kt`, `CoachWriter`, `.parse`, `PracticeUi`, `AppTest.kt`, `NotebookRepository`, `GameViewModel`, `EndgameScreen.kt`, `GameEntity.kt`, `Square`, `LabViewModel`, `GameSession`, `EndgameActions`, `Chessboard`, `Step`, `GameUiState`, `EndgameViewModel`, `BoardInput`, `NoStudyActions`, `Measuring.kt`, `.parseUci`, `StudyUi`, `OpeningsViewModel.kt`, `CaptureScene.kt`, `LabWindowsTest`, `MoveReview`, `.of`, `ImportViewModel.kt`, `Look`, `.game`, `Choice`, `Remark`, `reactionTo`, `.lapse`, `Stage`, `.write`, `MoveTreeTest`, `TaskText.kt`, `.of`, `OwnMarks`, `LabSource`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **Should `GameScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06896084541390056 - nodes in this community are weakly interconnected._