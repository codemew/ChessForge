# Graph Report - ChessForge (2026-12-30)

## Corpus Check
- 418 files · ~401,982 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 126 file(s) not represented in the graph (top: .xml 108, .ttf 5, .tsv 4)

## Summary
- 6964 nodes · 22727 edges · 410 communities (162 shown, 248 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1180 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `11e9dfe7`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- GameMode
- Move
- Chessboard.kt
- UciEngine
- Square
- Piece
- GameActions
- PracticeViewModelTest
- assertthat
- Count
- ImportViewModel.kt
- Reading.kt
- Components.kt
- getvalue
- Charts.kt
- Coaching
- Measure
- Side
- Call
- ChessForgeApp.kt
- Quiet
- CoachCard.kt
- Lesson
- Art
- AppContainer.kt
- AppTest
- sounds.py
- ProgressActions
- GameRecord
- Analyst
- Progress
- NewGameScreen.kt
- ReviewRepository
- Game
- BoardColors
- LabActions
- Screens
- ScreensTest.kt
- Cue
- SectionCard
- LanguagesTest.kt
- Ability
- Coach
- SettingsScreen.kt
- .describe
- LabViewModel.kt
- Outcome
- planToday
- Settings.kt
- Openings
- TimeControl
- Sound
- AppTest.kt
- Span
- PlayWindowsTest.kt
- GameViewModel
- CoachWriter
- Strategy
- Backups.kt
- TwinRepository.kt
- .runTest
- Take
- Expressions.kt
- Chessboard
- Storage
- GameScreen
- GameUiState
- GameText.kt
- Updater
- RemindersTest.kt
- NotebookRepository
- Reminders.kt
- pieces.py
- Deed
- PositionTest
- Installer.kt
- UpdaterTest
- BoardGeometry
- UpdateUi.kt
- EntryScreen
- TableArtist.kt
- CoachTest
- .name
- .parseUci
- JournalTheme
- Updates.kt
- SoundsInAppTest.kt
- Academy.kt
- MoveSoundTest.kt
- Cause
- JournalRepository
- Release
- BoardMarks
- Rig
- JournalEntry
- GameReview
- GameSoundsTest.kt
- Mood
- UpdatesTest.kt
- .load
- ColorThemesTest
- CoachWriterTest
- MoveTree
- .ui
- StudyActions
- HomeScreen
- GameFiles.kt
- RetoldTest.kt
- BoardInput
- EndgameActions
- ChessForgeApplication.kt
- PiecePainter.kt
- .parse
- PracticeEntities.kt
- UciEngineTest
- BoardTiltTest
- NamedOpening
- MainActivity.kt
- TeachingRepository.kt
- .new
- Trait
- ProfileTest
- HootArtist
- steps
- .`a backup brings everything to another device`
- EndgameViewModel
- ReminderUi.kt
- RemindersInAppTest.kt
- .game
- .parse
- steps
- BoardStyle
- LabWindowsTest.kt
- LabViewModelTest
- checks.yml
- ComputerLevel
- GameSession
- EndgameViewModelTest
- knowledge.yml
- release.yml
- Benchmarks.kt
- HootAliveTest.kt
- UciMessage
- LevelTest.kt
- solve
- TiltedView
- CaptureScene.kt
- WindowsTest
- NewGameTest.kt
- Journey.kt
- sample_people.py
- StyledCharacterTest
- ReviewTest
- CaptureSceneTest
- SoundPlayer.kt
- Reminders
- TwinState
- Challenge
- StudySoundsTest.kt
- TalkWriterTest
- MistakesActions
- Meaning
- Habits
- OwnMarks.kt
- .of
- Note
- Style
- NewGameViewModel.kt
- ChessForge: assessment and plan
- StudyKind
- Phrasebook
- README.md
- LapseFinder
- BoardFactsTest
- .parse
- TwinStorageTest
- Leanings.kt
- StudyWindowsTest.kt
- Opponent
- steps
- PieceShadowsTest
- VoiceTest
- PieceShadows.kt
- UpdateJob.kt
- Question
- Haul
- GameRepository
- EndgameWindowsTest.kt
- .layout
- findTips
- .lapse
- .teacher
- OpeningsTest
- StudyUi
- Stage
- StorytellerTest
- OpeningsActions
- .draw
- Reaction
- Portrait.kt
- MoveReview
- Roadmap
- .write
- PerftTest
- Example
- .traits
- ColorTheme
- .`an explanation keeps squares and moves as they are, and writes other numbers in Bengali`
- .of
- WarmUpTest
- .tasks
- TrapsTest
- VariationsTest
- include
- ChessForge
- CoachLog
- Twin
- Character
- Milestone
- Mood.kt
- UpdateActions
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- CoachDetail
- .weights
- .game
- CaptureShow
- PrivacyTest.kt
- Persona
- Arrival
- Temper
- Goal
- Reason
- Question
- SideChoice
- Reason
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

## Communities (410 total, 248 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.07
Nodes (18): item(), LicencesScreen(), buttons(), cardContent(), EndgameScreen(), goalText(), Puns, forge() (+10 more)

### Community 1 - "GameMode"
Cohesion: 0.05
Nodes (25): JournalTest, StudyStorageTest, TeachingStorageTest, ChessEngine, EngineException, EngineLine, EngineStrength, Full (+17 more)

### Community 2 - "Move"
Cohesion: 0.05
Nodes (25): Witness, captured(), Exchange, Structure, WarmUp, IllegalMoveException, Move, Position (+17 more)

### Community 3 - "Chessboard.kt"
Cohesion: 0.03
Nodes (26): GameSummary, draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished(), arrows() (+18 more)

### Community 4 - "UciEngine"
Cohesion: 0.04
Nodes (37): BundledEngineTest, TeacherTest, SearchLimits, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, UciEngine (+29 more)

### Community 5 - "Square"
Cohesion: 0.05
Nodes (66): Advice, Alternative, Threat, captureBefore(), between(), beyond(), checks(), discovery() (+58 more)

### Community 6 - "Piece"
Cohesion: 0.04
Nodes (53): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+45 more)

### Community 7 - "GameActions"
Cohesion: 0.04
Nodes (9): GameActions, BrowseControls(), gameButtons(), MoveRow(), StepBack(), StepForward(), MovesSheet(), GameActions (+1 more)

### Community 8 - "PracticeViewModelTest"
Cohesion: 0.05
Nodes (23): hintActs(), buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState (+15 more)

### Community 9 - "assertthat"
Cohesion: 0.05
Nodes (13): Random, Evaluated, Fen, San, EngineSettings, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`() (+5 more)

### Community 10 - "Count"
Cohesion: 0.06
Nodes (38): Problems, Entry, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown (+30 more)

### Community 11 - "ImportViewModel.kt"
Cohesion: 0.05
Nodes (10): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine, FetchNetwork (+2 more)

### Community 12 - "Reading.kt"
Cohesion: 0.07
Nodes (29): isMated(), isMating(), Observation, GameCounts, advanced(), Decision, earlyQueen(), hasShieldedKing() (+21 more)

### Community 13 - "Components.kt"
Cohesion: 0.06
Nodes (32): EditorScreen(), Palette(), PaletteTile(), AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next() (+24 more)

### Community 14 - "getvalue"
Cohesion: 0.08
Nodes (6): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest, CapturePreviewTest

### Community 15 - "Charts.kt"
Cohesion: 0.05
Nodes (20): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+12 more)

### Community 16 - "Coaching"
Cohesion: 0.07
Nodes (29): Memory, Fresh, Teacher, Thought, LessonMove, LessonOver, Moment, Nudge (+21 more)

### Community 17 - "Measure"
Cohesion: 0.06
Nodes (42): Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+34 more)

### Community 18 - "Side"
Cohesion: 0.05
Nodes (26): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, Standing, WinChance (+18 more)

### Community 19 - "Call"
Cohesion: 0.05
Nodes (28): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+20 more)

### Community 20 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (29): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+21 more)

### Community 21 - "Quiet"
Cohesion: 0.07
Nodes (36): Working here, PgnProblem, title(), color(), ContinuationRow(), EnginePanel(), EngineRow(), line() (+28 more)

### Community 22 - "CoachCard.kt"
Cohesion: 0.06
Nodes (15): Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText(), Aside() (+7 more)

### Community 23 - "Lesson"
Cohesion: 0.07
Nodes (28): AcademyActions, Course, Lesson, dueLessons(), NextLesson, nextLesson(), CatchUp, Continue (+20 more)

### Community 24 - "Art"
Cohesion: 0.04
Nodes (50): View, FRIENDS, OPPONENTS, TODAY, Step(), Art, BACK, BOOKS (+42 more)

### Community 25 - "AppContainer.kt"
Cohesion: 0.06
Nodes (11): Academy, Curriculum, LibraryState, Loading, Ready, LibraryViewModel, HomeViewModel, EvidenceViewModel (+3 more)

### Community 27 - "sounds.py"
Cohesion: 0.06
Nodes (36): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+28 more)

### Community 28 - "ProgressActions"
Cohesion: 0.08
Nodes (23): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+15 more)

### Community 29 - "GameRecord"
Cohesion: 0.10
Nodes (12): decodeLines(), encodeLines(), `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository() (+4 more)

### Community 30 - "Analyst"
Cohesion: 0.07
Nodes (14): Analyst, Key, Effort, LIVE, REVIEW, THREAT, ComputerStatus, FAILED (+6 more)

### Community 31 - "Progress"
Cohesion: 0.09
Nodes (16): PracticeRepository, Attempt, Exercise, Mastery, LEARNING, MASTERED, NEW, RELIABLE (+8 more)

### Community 32 - "NewGameScreen.kt"
Cohesion: 0.11
Nodes (25): Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice(), OpponentPicker() (+17 more)

### Community 33 - "ReviewRepository"
Cohesion: 0.11
Nodes (10): CountRow, ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow (+2 more)

### Community 34 - "Game"
Cohesion: 0.07
Nodes (14): BeenHere, ComputerDecision, ClaimDraw, Play, Resign, Game, Character, None (+6 more)

### Community 35 - "BoardColors"
Cohesion: 0.05
Nodes (43): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+35 more)

### Community 36 - "LabActions"
Cohesion: 0.07
Nodes (5): LabActions, LabHeader(), LabMenu(), LabScreen(), NoActions

### Community 37 - "Screens"
Cohesion: 0.10
Nodes (17): AppContainer, Past, rememberSaveEverything(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+9 more)

### Community 38 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (14): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+6 more)

### Community 39 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 40 - "SectionCard"
Cohesion: 0.11
Nodes (19): TrainActions, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Practice(), InTheHead() (+11 more)

### Community 41 - "LanguagesTest.kt"
Cohesion: 0.10
Nodes (3): Languages, TestApplication, LanguagesTest

### Community 42 - "Ability"
Cohesion: 0.08
Nodes (29): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Ability (+21 more)

### Community 43 - "Coach"
Cohesion: 0.10
Nodes (10): Coach, ComputerOpponent, Log, CoachState, Failed, Hint, Silent, Talk (+2 more)

### Community 44 - "SettingsScreen.kt"
Cohesion: 0.15
Nodes (28): AppLanguage, BENGALI, ENGLISH, SYSTEM, Settings, Angle(), BoardSection(), Captures() (+20 more)

### Community 45 - ".describe"
Cohesion: 0.11
Nodes (9): change(), Diary, GameDecisions, LookBack, Stretch, Verdict, startOfDay(), LookBackTest (+1 more)

### Community 46 - "LabViewModel.kt"
Cohesion: 0.10
Nodes (11): EngineUi, LabPanel, ENGINE, MOVES, OPENING, LabSource, Played, Saved (+3 more)

### Community 47 - "Outcome"
Cohesion: 0.12
Nodes (12): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+4 more)

### Community 48 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 49 - "Settings.kt"
Cohesion: 0.06
Nodes (18): Notation, FIGURINES, LETTERS, PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON (+10 more)

### Community 50 - "Openings"
Cohesion: 0.11
Nodes (11): OpeningNames, positionKey(), Openings, OpeningTree, OpeningWords, Repertoire, OpeningTreeTest, Library (+3 more)

### Community 51 - "TimeControl"
Cohesion: 0.08
Nodes (32): beginning(), GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord() (+24 more)

### Community 52 - "Sound"
Cohesion: 0.06
Nodes (35): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+27 more)

### Community 54 - "Span"
Cohesion: 0.10
Nodes (16): RecordActions, Rating, Span, MONTH, WEEK, Back(), Compared(), Months() (+8 more)

### Community 55 - "PlayWindowsTest.kt"
Cohesion: 0.13
Nodes (8): DrawOffer, PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 56 - "GameViewModel"
Cohesion: 0.09
Nodes (6): GameScreenState, Loading, Ready, Unavailable, GameViewModel, Viewing

### Community 58 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 59 - "Backups.kt"
Cohesion: 0.07
Nodes (9): Phase, ENDGAME, MIDDLEGAME, OPENING, BackupContents, BackupException, Problem, NEWER (+1 more)

### Community 60 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 61 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 62 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 64 - "Chessboard"
Cohesion: 0.22
Nodes (4): BoardTouch, Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 65 - "Storage"
Cohesion: 0.10
Nodes (3): ChessForgeDatabase, GameDao, Storage

### Community 66 - "GameScreen"
Cohesion: 0.18
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 67 - "GameUiState"
Cohesion: 0.16
Nodes (26): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+18 more)

### Community 68 - "GameText.kt"
Cohesion: 0.14
Nodes (25): Captured(), ClockFace(), clockSound(), clockText(), drawOffer(), FriendCard(), MoveCell(), Moves() (+17 more)

### Community 69 - "Updater"
Cohesion: 0.13
Nodes (9): Updater, UpdateState, Available, Checking, Downloading, Failed, Installing, None (+1 more)

### Community 70 - "RemindersTest.kt"
Cohesion: 0.13
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 71 - "NotebookRepository"
Cohesion: 0.14
Nodes (5): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine

### Community 72 - "Reminders.kt"
Cohesion: 0.11
Nodes (11): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+3 more)

### Community 73 - "pieces.py"
Cohesion: 0.12
Nodes (15): bishop(), box(), closed(), cut(), foot(), king(), knight(), lathe() (+7 more)

### Community 74 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 76 - "Installer.kt"
Cohesion: 0.09
Nodes (13): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+5 more)

### Community 78 - "BoardGeometry"
Cohesion: 0.15
Nodes (4): BoardGeometry, BoardView, FlatView, tallness()

### Community 79 - "UpdateUi.kt"
Cohesion: 0.12
Nodes (11): Reviewing(), KnowledgeCard(), permissionScreen(), reason(), Update(), UpdateActions, UpdateNotice(), UpdateActions (+3 more)

### Community 80 - "EntryScreen"
Cohesion: 0.12
Nodes (9): EntryActions, JournalActions, EntryActions, EntryCard(), EntryScreen(), JournalActions, JournalScreen(), Page() (+1 more)

### Community 81 - "TableArtist.kt"
Cohesion: 0.12
Nodes (3): rememberTableArtist(), TableArtist, Standing

### Community 82 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 83 - ".name"
Cohesion: 0.08
Nodes (6): PonderTest, Counting, Indifferent, Counter, FakeEngine, FakeEngine

### Community 84 - ".parseUci"
Cohesion: 0.18
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 85 - "JournalTheme"
Cohesion: 0.09
Nodes (3): JournalTheme, JournalThemesTest, RecordTest

### Community 86 - "Updates.kt"
Cohesion: 0.11
Nodes (5): Updates, Device, ReleaseFeed, Surroundings, FakeDevice

### Community 88 - "Academy.kt"
Cohesion: 0.14
Nodes (16): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+8 more)

### Community 90 - "Cause"
Cohesion: 0.09
Nodes (24): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+16 more)

### Community 91 - "JournalRepository"
Cohesion: 0.17
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 92 - "Release"
Cohesion: 0.15
Nodes (6): objects(), readReleases(), Release, textOrNull(), Version, ReleaseTest

### Community 93 - "BoardMarks"
Cohesion: 0.16
Nodes (8): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark, TalkWriter

### Community 95 - "JournalEntry"
Cohesion: 0.13
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 96 - "GameReview"
Cohesion: 0.11
Nodes (9): GameReview, movesText(), readable(), toEntity(), overviewActs(), Work, Failed, None (+1 more)

### Community 98 - "Mood"
Cohesion: 0.07
Nodes (27): resultActs(), reviewActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 100 - ".load"
Cohesion: 0.14
Nodes (7): Shelf, Translated, readFile(), `a translated text names the same squares and moves, and none is left in English`(), lines(), parts(), `positions, moves and everything else that is no text are the same in every language`()

### Community 103 - "MoveTree"
Cohesion: 0.15
Nodes (5): MoveTree, Branch, Company(), reactionTo(), CompanyTest

### Community 106 - "HomeScreen"
Cohesion: 0.18
Nodes (12): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+4 more)

### Community 108 - "RetoldTest.kt"
Cohesion: 0.15
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 110 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 111 - "ChessForgeApplication.kt"
Cohesion: 0.13
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 112 - "PiecePainter.kt"
Cohesion: 0.14
Nodes (5): CarvedPieces, CarvedSet, PieceDrawings, piecePainter(), rememberCarvedPieces()

### Community 114 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 115 - "UciEngineTest"
Cohesion: 0.21
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 116 - "BoardTiltTest"
Cohesion: 0.20
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 117 - "NamedOpening"
Cohesion: 0.18
Nodes (11): NamedOpening, Continuation, NamedVariation, Variations, Famous, OwnOpenings, Tally, Built (+3 more)

### Community 119 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (5): StorageQueue, TeachingRepository, Stored, TopicDao, TopicEntity

### Community 120 - ".new"
Cohesion: 0.28
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 121 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 122 - "ProfileTest"
Cohesion: 0.19
Nodes (9): Norm, JudgedMove, check(), fit(), main(), report(), Sample, samples() (+1 more)

### Community 123 - "HootArtist"
Cohesion: 0.17
Nodes (3): scale(), HootArtist, Pose

### Community 124 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 125 - ".`a backup brings everything to another device`"
Cohesion: 0.16
Nodes (3): BackupTest, Device, NotebookTest

### Community 126 - "EndgameViewModel"
Cohesion: 0.18
Nodes (8): EndgameStage, Answering, Failed, Reached, Slipped, Thinking, EndgameUi, EndgameViewModel

### Community 127 - "ReminderUi.kt"
Cohesion: 0.15
Nodes (5): playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write()

### Community 131 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 132 - "BoardStyle"
Cohesion: 0.14
Nodes (8): BoardPalette, BoardStyle, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 135 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 136 - "ComputerLevel"
Cohesion: 0.12
Nodes (15): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+7 more)

### Community 139 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 140 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 143 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 145 - "solve"
Cohesion: 0.31
Nodes (17): StudyState, Loading, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`() (+9 more)

### Community 147 - "CaptureScene.kt"
Cohesion: 0.40
Nodes (5): Actor, Capture, Scene, Circle, Spark

### Community 151 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 152 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 159 - "Challenge"
Cohesion: 0.36
Nodes (4): Challenge, nextChallenge(), Played, ChallengeTest

### Community 162 - "MistakesActions"
Cohesion: 0.19
Nodes (3): PracticeRoute, MistakesActions, MistakesActions

### Community 163 - "Meaning"
Cohesion: 0.21
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 164 - "Habits"
Cohesion: 0.17
Nodes (7): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 166 - ".of"
Cohesion: 0.23
Nodes (3): Ambushes, Entry, AmbushTest

### Community 167 - "Note"
Cohesion: 0.23
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 168 - "Style"
Cohesion: 0.14
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 169 - "NewGameViewModel.kt"
Cohesion: 0.23
Nodes (9): beatenStyles(), Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), NewGameState (+1 more)

### Community 170 - "ChessForge: assessment and plan"
Cohesion: 0.14
Nodes (14): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 6. AI coaching architecture, 7. Player data model, 8. Responsive design, 9. Development milestones (+6 more)

### Community 171 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 172 - "Phrasebook"
Cohesion: 0.26
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 173 - "README.md"
Cohesion: 0.22
Nodes (6): ChessForge, The knowledge base must always fit the code, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 174 - "LapseFinder"
Cohesion: 0.32
Nodes (3): findLapse(), Lapse, LapseFinder

### Community 178 - "Leanings.kt"
Cohesion: 0.40
Nodes (9): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+1 more)

### Community 180 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 181 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 186 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 187 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 188 - "GameRepository"
Cohesion: 0.24
Nodes (3): GameRepository, GameStore, GameStarter

### Community 195 - "StudyUi"
Cohesion: 0.31
Nodes (8): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), Ready, StudyUi

### Community 196 - "Stage"
Cohesion: 0.18
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 200 - "Reaction"
Cohesion: 0.36
Nodes (7): opening(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction, reactionTo()

### Community 203 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (built), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 208 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 215 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 216 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 220 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 221 - "Milestone"
Cohesion: 0.29
Nodes (7): Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER, RECOVERED, STREAK

### Community 222 - "Mood.kt"
Cohesion: 0.48
Nodes (4): aim(), fading(), hop(), wave()

### Community 225 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 226 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 227 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 228 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 230 - "CaptureShow"
Cohesion: 0.33
Nodes (6): CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT

### Community 234 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 235 - "Temper"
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

### Community 240 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY

### Community 241 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **685 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+680 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1447 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **248 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `GamePanels.kt`, `GameMode`, `Chessboard.kt`, `UciEngine`, `Square`, `Piece`, `GameActions`, `PracticeViewModelTest`, `assertthat`, `ImportViewModel.kt`, `Reading.kt`, `getvalue`, `Coaching`, `Side`, `ChessForgeApp.kt`, `Quiet`, `AppContainer.kt`, `GameRecord`, `Analyst`, `NewGameScreen.kt`, `Game`, `LabActions`, `Coach`, `LabViewModel.kt`, `Openings`, `TimeControl`, `AppTest.kt`, `GameViewModel`, `CoachWriter`, `Backups.kt`, `TwinRepository.kt`, `Chessboard`, `GameUiState`, `NotebookRepository`, `.name`, `.parseUci`, `Academy.kt`, `MoveSoundTest.kt`, `BoardMarks`, `GameReview`, `MoveTree`, `StudyActions`, `BoardInput`, `EndgameActions`, `NamedOpening`, `.new`, `.`a backup brings everything to another device``, `EndgameViewModel`, `.parse`, `LabWindowsTest.kt`, `GameSession`, `CaptureScene.kt`, `ChessboardTest.kt`, `Habits`, `OwnMarks.kt`, `StudyWindowsTest.kt`, `EndgameWindowsTest.kt`, `findTips`, `.lapse`, `StudyUi`, `Stage`, `OpeningsActions`, `MoveReview`, `.write`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _685 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0726952436876101 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GamePanels.kt`, `GameMode`, `Chessboard.kt`, `UciEngine`, `Square`, `Piece`, `PracticeViewModelTest`, `assertthat`, `ImportViewModel.kt`, `Components.kt`, `getvalue`, `Coaching`, `Side`, `ChessForgeApp.kt`, `Quiet`, `AppContainer.kt`, `GameRecord`, `Analyst`, `Progress`, `Game`, `ScreensTest.kt`, `SettingsScreen.kt`, `LabViewModel.kt`, `Openings`, `TimeControl`, `CoachWriter`, `Backups.kt`, `Chessboard`, `GameUiState`, `CoachTest`, `.name`, `Academy.kt`, `MoveSoundTest.kt`, `JournalRepository`, `JournalEntry`, `CoachWriterTest`, `MoveTree`, `RetoldTest.kt`, `BoardInput`, `.parse`, `NamedOpening`, `.new`, `.`a backup brings everything to another device``, `.game`, `.parse`, `LabWindowsTest.kt`, `CaptureScene.kt`, `ChessboardTest.kt`, `StyledCharacterTest`, `ReviewTest`, `.of`, `LapseFinder`, `GameRepository`, `findTips`, `.lapse`, `StudyUi`, `MoveReview`, `.write`, `TrapsTest`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `GameMode` be split into smaller, more focused modules?**
  _Cohesion score 0.05316129032258064 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `GamePanels.kt`, `GameMode`, `Move`, `Chessboard.kt`, `UciEngine`, `Square`, `Piece`, `PracticeViewModelTest`, `assertthat`, `ImportViewModel.kt`, `Reading.kt`, `getvalue`, `Charts.kt`, `Coaching`, `ChessForgeApp.kt`, `Quiet`, `GameRecord`, `Analyst`, `NewGameScreen.kt`, `Game`, `LabActions`, `ScreensTest.kt`, `Coach`, `SettingsScreen.kt`, `LabViewModel.kt`, `Openings`, `TimeControl`, `AppTest.kt`, `PlayWindowsTest.kt`, `CoachWriter`, `.runTest`, `Expressions.kt`, `Chessboard`, `Storage`, `GameScreen`, `GameUiState`, `GameText.kt`, `NotebookRepository`, `BoardGeometry`, `CoachTest`, `.name`, `Academy.kt`, `MoveSoundTest.kt`, `BoardMarks`, `GameReview`, `GameSoundsTest.kt`, `Mood`, `.load`, `.ui`, `GameFiles.kt`, `.parse`, `NamedOpening`, `.new`, `RemindersInAppTest.kt`, `LabWindowsTest.kt`, `LabViewModelTest`, `GameSession`, `TiltedView`, `CaptureScene.kt`, `ChessboardTest.kt`, `.of`, `LapseFinder`, `GameRepository`, `findTips`, `.teacher`, `SideChoice`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.04951370468611848 - nodes in this community are weakly interconnected._