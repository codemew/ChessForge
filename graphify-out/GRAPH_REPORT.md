# Graph Report - ChessForge (2026-12-29)

## Corpus Check
- 416 files · ~399,698 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 126 file(s) not represented in the graph (top: .xml 108, .ttf 5, .tsv 4)

## Summary
- 6937 nodes · 22636 edges · 414 communities (164 shown, 250 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1178 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f959c055`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- GamePanels.kt
- Chessboard.kt
- MoveReview
- Random
- Components.kt
- LabViewModel.kt
- ComputerLevel
- EngineLine
- assertthat
- GameActions
- PracticeViewModel.kt
- ChessForgeApp.kt
- Quiet
- Ambush
- Charts.kt
- Measure
- AppTest.kt
- PersistenceTest.kt
- Twin
- Cause
- AppTest
- ProgressActions
- RecordViewModel.kt
- ReviewRepository
- sounds.py
- CoachCard.kt
- Storage
- .search
- Art
- Game
- ScreensTest.kt
- AppContainer.kt
- NewGameTest.kt
- ReviewDao
- OpeningsViewModel.kt
- Ability
- Cue
- ProgressViewModel.kt
- Chessboard
- AppContainer
- LabViewModelTest
- PiecePainter.kt
- Coach
- .describe
- planToday
- Piece
- Outcome
- StudyUi
- TiltedView
- Rig
- Benchmarks.kt
- SettingsScreen.kt
- Sound
- Expressions.kt
- GameEntity.kt
- RetoldTest.kt
- GameViewModel
- Trap
- .runTest
- Take
- RemindersTest.kt
- ChessForgeTheme
- PlayWindowsTest.kt
- GameScreen
- Line
- GameUiState
- Installer.kt
- UpdaterTest
- Strategy
- TrainScreen.kt
- GameSession
- TwinRepository.kt
- Deed
- GameRecord
- PositionTest
- BoardTiltTest.kt
- SoundsInAppTest.kt
- pieces.py
- CoachTest
- .parseUci
- .leave
- StudyViewModel.kt
- ChessForgeApplication.kt
- Step
- Appearance.kt
- Release
- Call
- .game
- Settings.kt
- ColorThemesTest
- Thought
- Mood
- Panels.kt
- BoardInput
- GameSoundsTest.kt
- StudyViewModelTest.kt
- UpdatesTest.kt
- RecordViewModel
- Updater
- CoachWriterTest
- EndgameActions
- HomeScreen
- Updates.kt
- Square
- .parse
- .parse
- .ui
- GameFiles.kt
- AppLanguage
- MainActivity.kt
- RemindersInAppTest.kt
- BuildHostEngine
- OpeningGuide
- PracticeEntities.kt
- TeachingRepository.kt
- Trait
- steps
- .new
- PlayerModelTest
- UpdateSettings
- Roadmap
- sample_people.py
- Reading.kt
- steps
- CaptureSceneTest.kt
- WithSounds
- Reminders.kt
- .read
- EndgameViewModel.kt
- JournalRepository.kt
- nextLesson
- Count
- NoActions
- mutablestateflow
- HootArtist
- EndgameViewModelTest
- knowledge.yml
- release.yml
- UciMessage
- LabWindowsTest
- CaptureScene.kt
- Phrasebook
- SoundPlayer.kt
- HootAliveTest.kt
- ReviewTest
- BoardColors
- ReminderMode
- AcademyScreen.kt
- Composable
- SoundPlayer
- SoundPlayerTest
- WindowsTest
- Coaching
- LanguagesTest.kt
- ImportViewModel.kt
- .`a backup brings everything to another device`
- EntryKind
- Choice
- StudySoundsTest.kt
- BoardDrawing.kt
- checks.yml
- BoardGalleryTest.kt
- TimeControl
- Look
- StudyKind
- JournalTheme
- Ground
- MistakesActions
- UpdateJob.kt
- .game
- TwinState
- OwnMarks.kt
- TiltedBoardTest.kt
- LapseFinder
- BoardFactsTest
- .parse
- TwinStorageTest
- Studied
- ProfileTest
- ChessForge: assessment and plan
- Company.kt
- Opponent
- EndgameWindowsTest.kt
- steps
- PuzzleScore.kt
- Question
- Haul
- Sight
- StudyWindowsTest.kt
- .layout
- JournalEntry
- JournalRepository
- findTips
- .lapse
- .read
- OpeningsTest
- reactionTo
- LabActions
- Stage
- OpeningsActions
- Portrait.kt
- Milestone
- ReleaseTest
- VoiceTest
- .write
- PerftTest
- .traits
- The player model
- EndgameStage
- .of
- WarmUpTest
- CaptureAnimation
- .import
- .tasks
- include
- ChessForge
- TranslationTest.kt
- Character
- LabPanel
- TaskTextTest.kt
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- .game
- UpdateActions
- Persona
- Temper
- BackupException
- Goal
- Question
- SideChoice
- LabDialog
- murmur
- row

## God Nodes (most connected - your core abstractions)
1. `Move` - 303 edges
2. `Position` - 283 edges
3. `Side` - 265 edges
4. `Square` - 184 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 92 edges
8. `Art` - 91 edges
9. `EngineLine` - 89 edges
10. `Sound` - 88 edges

## Surprising Connections (you probably didn't know these)
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Repeating the measurement` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `The idea` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `3. Technology and dependencies` --references--> `nextReminder()`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Reminder.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt

## Import Cycles
- None detected.

## Communities (414 total, 250 thin omitted)

### Community 0 - "Move"
Cohesion: 0.03
Nodes (69): Witness, captured(), Exchange, material(), isOpenFile(), isPassedPawn(), MoveFact, ActivatesKing (+61 more)

### Community 1 - "GamePanels.kt"
Cohesion: 0.06
Nodes (23): EditorScreen(), Palette(), PaletteTile(), gameButtons(), Step(), LicencesScreen(), buttons(), cardContent() (+15 more)

### Community 2 - "Chessboard.kt"
Cohesion: 0.03
Nodes (23): GameDrop(), mayBeGames(), toIntent(), title(), draggable(), GameCard(), LibraryScreen(), outcomeArt() (+15 more)

### Community 3 - "MoveReview"
Cohesion: 0.05
Nodes (21): MoveReview, BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, CoachWriter (+13 more)

### Community 4 - "Random"
Cohesion: 0.05
Nodes (40): Random, TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings (+32 more)

### Community 5 - "Components.kt"
Cohesion: 0.05
Nodes (48): PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), Fallen(), GameOver(), Numbers() (+40 more)

### Community 6 - "LabViewModel.kt"
Cohesion: 0.05
Nodes (26): IllegalMoveException, MoveTree, Branch, NamedOpening, positionKey(), Openings, Continuation, OpeningTree (+18 more)

### Community 7 - "ComputerLevel"
Cohesion: 0.05
Nodes (50): GameSummary, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5 (+42 more)

### Community 8 - "EngineLine"
Cohesion: 0.06
Nodes (22): BundledEngineTest, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength (+14 more)

### Community 9 - "assertthat"
Cohesion: 0.05
Nodes (22): Advice, Alternative, Threat, captureBefore(), Phase, ENDGAME, MIDDLEGAME, OPENING (+14 more)

### Community 10 - "GameActions"
Cohesion: 0.04
Nodes (8): GameActions, BrowseControls(), MoveRow(), StepBack(), StepForward(), MovesSheet(), GameActions, NoActions

### Community 11 - "PracticeViewModel.kt"
Cohesion: 0.05
Nodes (22): startOfDay(), buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState (+14 more)

### Community 12 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (42): actions(), AmbushesRoute, BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EndgamesRoute, EntryDestination() (+34 more)

### Community 13 - "Quiet"
Cohesion: 0.07
Nodes (33): RecordActions, Working here, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), EvidenceScreen() (+25 more)

### Community 14 - "Ambush"
Cohesion: 0.06
Nodes (11): Shelf, Ambush, Ambushes, Entry, AmbushTest, EndgamesTest, Judge, RepertoireTest (+3 more)

### Community 15 - "Charts.kt"
Cohesion: 0.05
Nodes (17): column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart(), slotAt() (+9 more)

### Community 16 - "Measure"
Cohesion: 0.06
Nodes (42): Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+34 more)

### Community 18 - "PersistenceTest.kt"
Cohesion: 0.07
Nodes (12): JournalTest, NotebookTest, `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository() (+4 more)

### Community 19 - "Twin"
Cohesion: 0.08
Nodes (21): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Evidence (+13 more)

### Community 20 - "Cause"
Cohesion: 0.08
Nodes (26): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+18 more)

### Community 22 - "ProgressActions"
Cohesion: 0.08
Nodes (25): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+17 more)

### Community 23 - "RecordViewModel.kt"
Cohesion: 0.08
Nodes (26): Problems, Entry, depth(), Try, accuracy(), calibration(), Confidence, CERTAIN (+18 more)

### Community 24 - "ReviewRepository"
Cohesion: 0.07
Nodes (18): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, GameReview, ExampleRow (+10 more)

### Community 25 - "sounds.py"
Cohesion: 0.06
Nodes (35): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+27 more)

### Community 26 - "CoachCard.kt"
Cohesion: 0.06
Nodes (12): rememberSpeech(), Speech, SpokenText(), style(), Aside(), asideSize(), CardChoice, CoachCard() (+4 more)

### Community 27 - "Storage"
Cohesion: 0.06
Nodes (6): ChessForgeDatabase, GameDao, GameRepository, Storage, StorageQueue, GameStarter

### Community 28 - ".search"
Cohesion: 0.09
Nodes (5): StockfishIntegrationTest, UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 29 - "Art"
Cohesion: 0.04
Nodes (49): resultArt(), View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS (+41 more)

### Community 30 - "Game"
Cohesion: 0.08
Nodes (15): ComputerDecision, ClaimDraw, Play, Resign, ComputerOpponent, Game, GameMode, Imported (+7 more)

### Community 31 - "ScreensTest.kt"
Cohesion: 0.06
Nodes (14): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+6 more)

### Community 32 - "AppContainer.kt"
Cohesion: 0.08
Nodes (8): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Endgame, ReminderJob

### Community 33 - "NewGameTest.kt"
Cohesion: 0.08
Nodes (5): PrivacyTest, NewGameTest, ThemeGalleryTest, Bar, ChartsTest

### Community 34 - "ReviewDao"
Cohesion: 0.11
Nodes (9): CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+1 more)

### Community 35 - "OpeningsViewModel.kt"
Cohesion: 0.11
Nodes (8): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 36 - "Ability"
Cohesion: 0.07
Nodes (30): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Norm (+22 more)

### Community 37 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 38 - "ProgressViewModel.kt"
Cohesion: 0.08
Nodes (9): rememberHinge(), SettingsRepository, Keys, ProgressViewModel, Work, Failed, None, Running (+1 more)

### Community 39 - "Chessboard"
Cohesion: 0.10
Nodes (8): arrows(), rings(), BoardDiagram(), boardView(), Chessboard(), rememberTableArtist(), TableArtist, Standing

### Community 40 - "AppContainer"
Cohesion: 0.09
Nodes (15): AppContainer, Past, rememberSaveEverything(), improve(), Curriculum, profile(), NextLesson, CatchUp (+7 more)

### Community 41 - "LabViewModelTest"
Cohesion: 0.10
Nodes (3): Translated, VariationsTest, LabViewModelTest

### Community 42 - "PiecePainter.kt"
Cohesion: 0.08
Nodes (12): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded(), CarvedPieces (+4 more)

### Community 43 - "Coach"
Cohesion: 0.10
Nodes (10): Coach, ComputerOpponent, Log, CoachState, Failed, Hint, Silent, Talk (+2 more)

### Community 44 - ".describe"
Cohesion: 0.11
Nodes (9): change(), Diary, LookBack, Span, MONTH, WEEK, Stretch, LookBackTest (+1 more)

### Community 45 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 46 - "Piece"
Cohesion: 0.07
Nodes (27): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+19 more)

### Community 47 - "Outcome"
Cohesion: 0.13
Nodes (12): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+4 more)

### Community 48 - "StudyUi"
Cohesion: 0.08
Nodes (12): buttons(), helpLabel(), marks(), StudyActions, StudyHeader(), studyName(), StudyScreen(), StudyState (+4 more)

### Community 49 - "TiltedView"
Cohesion: 0.12
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 50 - "Rig"
Cohesion: 0.12
Nodes (7): Rig, aim(), fading(), hop(), Pose, wave(), HootTest

### Community 51 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 52 - "SettingsScreen.kt"
Cohesion: 0.17
Nodes (28): Settings, CoachingChoice(), Angle(), BoardSection(), Captures(), Cell(), Choices(), CoachSection() (+20 more)

### Community 53 - "Sound"
Cohesion: 0.06
Nodes (35): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+27 more)

### Community 55 - "GameEntity.kt"
Cohesion: 0.08
Nodes (31): beginning(), GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord() (+23 more)

### Community 56 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 57 - "GameViewModel"
Cohesion: 0.09
Nodes (6): GameScreenState, Loading, Ready, Unavailable, GameViewModel, Viewing

### Community 58 - "Trap"
Cohesion: 0.13
Nodes (20): TrapSprung, Pointers, readPointers(), readStep(), readSteps(), readTold(), Show, Told (+12 more)

### Community 59 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 60 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 61 - "RemindersTest.kt"
Cohesion: 0.12
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 62 - "ChessForgeTheme"
Cohesion: 0.22
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 63 - "PlayWindowsTest.kt"
Cohesion: 0.13
Nodes (6): PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 64 - "GameScreen"
Cohesion: 0.18
Nodes (12): GameParts, GameScreen(), handleShortcut(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout, Book (+4 more)

### Community 65 - "Line"
Cohesion: 0.17
Nodes (30): between(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate, Discovery (+22 more)

### Community 66 - "GameUiState"
Cohesion: 0.16
Nodes (27): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+19 more)

### Community 67 - "Installer.kt"
Cohesion: 0.09
Nodes (9): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, Version (+1 more)

### Community 69 - "Strategy"
Cohesion: 0.07
Nodes (27): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+19 more)

### Community 70 - "TrainScreen.kt"
Cohesion: 0.15
Nodes (11): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+3 more)

### Community 71 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 72 - "TwinRepository.kt"
Cohesion: 0.15
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 73 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 76 - "BoardTiltTest.kt"
Cohesion: 0.14
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 78 - "pieces.py"
Cohesion: 0.13
Nodes (15): bishop(), box(), closed(), cut(), foot(), king(), knight(), lathe() (+7 more)

### Community 79 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 80 - ".parseUci"
Cohesion: 0.18
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 81 - ".leave"
Cohesion: 0.11
Nodes (6): EditorRoute, EntryActions, NotesActions, Note, NotesActions, EntryActions

### Community 82 - "StudyViewModel.kt"
Cohesion: 0.12
Nodes (9): AcademyActions, Academy, Course, Lesson, readCourse(), begin(), Page, Result (+1 more)

### Community 83 - "ChessForgeApplication.kt"
Cohesion: 0.11
Nodes (9): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner (+1 more)

### Community 84 - "Step"
Cohesion: 0.15
Nodes (11): Step, Made, blindWords(), hint(), pieces(), placeWords(), taskWords(), toMoveNotation() (+3 more)

### Community 85 - "Appearance.kt"
Cohesion: 0.09
Nodes (27): palette(), toBoardStyle(), toCaptureStyle(), toColorTheme(), toDetail(), toPieceSet(), CaptureStyle, ARROW (+19 more)

### Community 86 - "Release"
Cohesion: 0.12
Nodes (14): objects(), readReleases(), Release, textOrNull(), ReleaseFeed, UpdateProblem, DAMAGED, NO_SPACE (+6 more)

### Community 87 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 88 - ".game"
Cohesion: 0.17
Nodes (3): MilestonesTest, WindowsCoachTest, TestGames

### Community 89 - "Settings.kt"
Cohesion: 0.07
Nodes (18): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+10 more)

### Community 91 - "Thought"
Cohesion: 0.17
Nodes (13): Teacher, Thought, Advise, Moment, Nudge, OnYourOwn, Opening, Slip (+5 more)

### Community 92 - "Mood"
Cohesion: 0.07
Nodes (27): hintActs(), reviewActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 93 - "Panels.kt"
Cohesion: 0.17
Nodes (18): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+10 more)

### Community 96 - "StudyViewModelTest.kt"
Cohesion: 0.23
Nodes (18): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+10 more)

### Community 98 - "RecordViewModel"
Cohesion: 0.13
Nodes (3): RecordViewModel, Everything, RecordTest

### Community 99 - "Updater"
Cohesion: 0.16
Nodes (3): Updater, Available, None

### Community 101 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 102 - "HomeScreen"
Cohesion: 0.19
Nodes (12): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+4 more)

### Community 103 - "Updates.kt"
Cohesion: 0.13
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 104 - "Square"
Cohesion: 0.20
Nodes (3): beyond(), TipFinder, Square

### Community 109 - "AppLanguage"
Cohesion: 0.18
Nodes (5): Languages, AppLanguage, BENGALI, ENGLISH, SYSTEM

### Community 113 - "OpeningGuide"
Cohesion: 0.14
Nodes (6): Memory, Fresh, LessonMove, LessonOver, Offer, OpeningGuide

### Community 114 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 115 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 116 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 117 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 118 - ".new"
Cohesion: 0.29
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 120 - "UpdateSettings"
Cohesion: 0.17
Nodes (15): UpdateState, Checking, Installing, Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED, permissionScreen() (+7 more)

### Community 121 - "Roadmap"
Cohesion: 0.12
Nodes (14): ChessForge, The knowledge base must always fit the code, Bengali (built), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built) (+6 more)

### Community 122 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 123 - "Reading.kt"
Cohesion: 0.21
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 124 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 126 - "WithSounds"
Cohesion: 0.18
Nodes (3): CapturePreviewTest, WithSounds(), SoundsTest

### Community 127 - "Reminders.kt"
Cohesion: 0.18
Nodes (3): played(), usualTime(), Reminders

### Community 129 - "EndgameViewModel.kt"
Cohesion: 0.22
Nodes (3): Thinking, EndgameUi, EndgameViewModel

### Community 130 - "JournalRepository.kt"
Cohesion: 0.23
Nodes (3): JournalDao, JournalEntity, RatingEntity

### Community 131 - "nextLesson"
Cohesion: 0.19
Nodes (4): JournalThemesTest, nextLesson(), Revise, StudyTest

### Community 132 - "Count"
Cohesion: 0.24
Nodes (11): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+3 more)

### Community 134 - "mutablestateflow"
Cohesion: 0.15
Nodes (8): LibraryState, Loading, Ready, LibraryViewModel, Claim, Counted, Mistake, EvidenceViewModel

### Community 137 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 138 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 139 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 141 - "CaptureScene.kt"
Cohesion: 0.40
Nodes (5): Actor, Capture, Scene, Circle, Spark

### Community 142 - "Phrasebook"
Cohesion: 0.20
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 146 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 147 - "ReminderMode"
Cohesion: 0.21
Nodes (9): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+1 more)

### Community 148 - "AcademyScreen.kt"
Cohesion: 0.25
Nodes (7): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status()

### Community 149 - "Composable"
Cohesion: 0.24
Nodes (13): Captured(), ClockFace(), clockSound(), clockText(), FriendCard(), MoveCell(), Moves(), PlayerName() (+5 more)

### Community 150 - "SoundPlayer"
Cohesion: 0.21
Nodes (3): SoundPlayer, Press, Sounds

### Community 153 - "Coaching"
Cohesion: 0.15
Nodes (7): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, CoachLog

### Community 155 - "ImportViewModel.kt"
Cohesion: 0.25
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 156 - ".`a backup brings everything to another device`"
Cohesion: 0.25
Nodes (3): BackupContents, BackupTest, Device

### Community 157 - "EntryKind"
Cohesion: 0.21
Nodes (10): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalFilter (+2 more)

### Community 158 - "Choice"
Cohesion: 0.20
Nodes (5): Choice, choices(), decisionsOf(), Look, lookThrough()

### Community 160 - "BoardDrawing.kt"
Cohesion: 0.18
Nodes (10): checkGlow(), colorOf(), contrastTo(), coordinates(), ground(), outline(), piece(), squares() (+2 more)

### Community 161 - "checks.yml"
Cohesion: 0.12
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 163 - "TimeControl"
Cohesion: 0.28
Nodes (13): TimeControl, GameHeader(), GameMenu(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText() (+5 more)

### Community 164 - "Look"
Cohesion: 0.13
Nodes (15): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+7 more)

### Community 165 - "StudyKind"
Cohesion: 0.13
Nodes (15): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+7 more)

### Community 167 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 168 - "MistakesActions"
Cohesion: 0.20
Nodes (3): PracticeRoute, MistakesActions, MistakesActions

### Community 170 - ".game"
Cohesion: 0.26
Nodes (3): PgnReader, Node, Reader

### Community 174 - "LapseFinder"
Cohesion: 0.32
Nodes (3): findLapse(), Lapse, LapseFinder

### Community 178 - "Studied"
Cohesion: 0.31
Nodes (9): dueLessons(), Studied, AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage() (+1 more)

### Community 180 - "ChessForge: assessment and plan"
Cohesion: 0.15
Nodes (13): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+5 more)

### Community 181 - "Company.kt"
Cohesion: 0.31
Nodes (9): Company(), opening(), toOwnMove(), toTheirMove(), whileWaiting(), asideContent(), react(), Reaction (+1 more)

### Community 182 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 184 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 185 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 186 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 187 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 188 - "Sight"
Cohesion: 0.21
Nodes (6): Reach, Sight, Blind, Open, Vision, VisionTask

### Community 199 - "LabActions"
Cohesion: 0.31
Nodes (4): LabActions, LabHeader(), LabMenu(), LabScreen()

### Community 200 - "Stage"
Cohesion: 0.18
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 203 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 209 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 210 - "EndgameStage"
Cohesion: 0.25
Nodes (9): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+1 more)

### Community 213 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 216 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 217 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 219 - "TranslationTest.kt"
Cohesion: 0.57
Nodes (4): `a translated text names the same squares and moves, and none is left in English`(), lines(), parts(), `positions, moves and everything else that is no text are the same in every language`()

### Community 220 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 222 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 225 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 226 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 231 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 233 - "BackupException"
Cohesion: 0.50
Nodes (4): BackupException, Problem, NEWER, UNREADABLE

### Community 234 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 235 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 236 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 237 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **685 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+680 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1445 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **250 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Move` to `GamePanels.kt`, `Chessboard.kt`, `MoveReview`, `Random`, `LabViewModel.kt`, `EngineLine`, `assertthat`, `PracticeViewModel.kt`, `ChessForgeApp.kt`, `Ambush`, `AppTest.kt`, `PersistenceTest.kt`, `ReviewRepository`, `Storage`, `Game`, `ScreensTest.kt`, `AppContainer.kt`, `OpeningsViewModel.kt`, `Chessboard`, `LabViewModelTest`, `Coach`, `Piece`, `TiltedView`, `SettingsScreen.kt`, `Expressions.kt`, `GameEntity.kt`, `Trap`, `.runTest`, `ChessForgeTheme`, `PlayWindowsTest.kt`, `GameScreen`, `Line`, `GameUiState`, `GameSession`, `BoardTiltTest.kt`, `CoachTest`, `StudyViewModel.kt`, `Step`, `Thought`, `Mood`, `Panels.kt`, `GameSoundsTest.kt`, `Square`, `.parse`, `.ui`, `GameFiles.kt`, `RemindersInAppTest.kt`, `BuildHostEngine`, `OpeningGuide`, `.new`, `Reading.kt`, `CaptureSceneTest.kt`, `.read`, `CaptureScene.kt`, `Composable`, `ImportViewModel.kt`, `Choice`, `BoardDrawing.kt`, `BoardGalleryTest.kt`, `TimeControl`, `Look`, `TiltedBoardTest.kt`, `LapseFinder`, `findTips`, `.import`, `TranslationTest.kt`, `SideChoice`, `.keep`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _685 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.03257799259305756 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `Chessboard.kt`, `MoveReview`, `Random`, `Components.kt`, `LabViewModel.kt`, `EngineLine`, `assertthat`, `GameActions`, `PracticeViewModel.kt`, `ChessForgeApp.kt`, `Ambush`, `AppTest.kt`, `PersistenceTest.kt`, `Twin`, `ReviewRepository`, `.search`, `Game`, `AppContainer.kt`, `OpeningsViewModel.kt`, `Chessboard`, `Coach`, `StudyUi`, `GameEntity.kt`, `GameViewModel`, `Trap`, `Line`, `GameUiState`, `GameSession`, `TwinRepository.kt`, `BoardTiltTest.kt`, `.parseUci`, `StudyViewModel.kt`, `Step`, `.game`, `Panels.kt`, `BoardInput`, `StudyViewModelTest.kt`, `EndgameActions`, `Square`, `.parse`, `OpeningGuide`, `Reading.kt`, `CaptureSceneTest.kt`, `EndgameViewModel.kt`, `NoActions`, `LabWindowsTest`, `CaptureScene.kt`, `ImportViewModel.kt`, `Choice`, `BoardGalleryTest.kt`, `Look`, `.game`, `OwnMarks.kt`, `TiltedBoardTest.kt`, `EndgameWindowsTest.kt`, `PuzzleScore.kt`, `StudyWindowsTest.kt`, `findTips`, `.lapse`, `reactionTo`, `Stage`, `OpeningsActions`, `.write`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06398234969663541 - nodes in this community are weakly interconnected._
- **Why does `ChessForge: assessment and plan` connect `ChessForge: assessment and plan` to `Game`, `Roadmap`, `Milestone`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Should `Chessboard.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.027064538514920196 - nodes in this community are weakly interconnected._