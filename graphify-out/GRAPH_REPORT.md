# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 384 files · ~339,012 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6275 nodes · 20542 edges · 350 communities (149 shown, 201 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1073 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c9dc2906`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- assertthat
- ChessForgeApp.kt
- GameScreen.kt
- ComputerLevel
- Count
- Lesson
- LabViewModel.kt
- Side
- EngineLine
- Position
- ProgressScreen.kt
- NoActions
- ReviewRepository
- ImportViewModel.kt
- JournalEntry
- Trap
- LabViewModelTest
- ProgressViewModel.kt
- .parse
- Art
- Game
- Move
- PracticeViewModel.kt
- Charts.kt
- AppTest
- ProgressActions
- Square
- OpeningsViewModel.kt
- LabActions
- Components.kt
- PieceType
- Chessboard.kt
- SettingsScreen.kt
- CoachCard.kt
- .format
- UciEngine
- .pieceAt
- Cause
- CoachWriter
- Outcome
- Cue
- SectionCard
- GameRepository
- ScreensTest.kt
- .search
- ReminderUi.kt
- Piece
- GameViewModel.kt
- Benchmarks.kt
- Diary
- planToday
- NewGameScreen.kt
- Quiet
- Coach
- Updater
- TwinRepository.kt
- .runTest
- RecordActions
- PlayWindowsTest.kt
- ChessForgeTheme
- MoveReview
- GameRecord
- Measure
- RemindersTest.kt
- GameUiState
- Level
- TiltedBoardTest.kt
- GameScreen
- Deed
- PositionTest
- MainActivity.kt
- Installer.kt
- CoachTest
- .parseUci
- GameEntity.kt
- Expressions.kt
- Coaching
- Updates.kt
- StudyRepository
- Appearance.kt
- Settings.kt
- GameSession
- BoardInput
- UpdaterTest
- BoardMarks
- Rig
- abs
- .leave
- .new
- Mood
- HomeScreen.kt
- Chessboard
- ColorThemesTest
- Reading.kt
- JournalRepository
- StudyActions
- StudyViewModelTest.kt
- HootArtist
- BoardGeometry
- GameViewModel
- CoachPanel.kt
- Strategy
- PlayerModel
- .ui
- Version
- CoachWriterTest
- EndgameActions
- TableArtist.kt
- Reminders.kt
- PracticeEntities.kt
- RemindersInAppTest.kt
- ReminderMode
- GamePanels.kt
- Trait
- EndgameViewModel
- TeachingRepository.kt
- PlayerModelTest
- ChartsTest.kt
- UpdatesTest.kt
- TeacherTest.kt
- Storyteller.kt
- sample_people.py
- steps
- ChessForgeApplication.kt
- Storage
- .read
- HootAliveTest.kt
- UciMessage
- EndgameViewModelTest
- knowledge.yml
- release.yml
- PiecePainter.kt
- NewGameTest.kt
- .parse
- WindowsTest
- Meaning
- CoachState
- BoardColors
- TwinState
- Measuring.kt
- tests
- TalkWriterTest.kt
- TestGames
- Random
- RetoldTest.kt
- checks.yml
- OwnMarks.kt
- Look.kt
- GameReview
- .`a backup brings everything to another device`
- BoardGalleryTest.kt
- ReviewTest
- Endgame
- StudyScreen
- StudyKind
- steps
- Phrasebook
- combine
- LapseFinder
- BoardFactsTest
- .parse
- TwinStorageTest
- EndgameWindowsTest.kt
- ChessForge: assessment and plan
- Opponent
- steps
- tune.py
- README.md
- Question
- findTips
- PersistenceTest.kt
- StudyWindowsTest.kt
- .layout
- .lapse
- OpeningsTest
- reactionTo
- Stage
- Reaction
- PromotionPicker
- PerftTest
- Milestone
- .reached
- Example
- .tasks
- .traits
- Roadmap
- .of
- WarmUpTest
- UpdateJob
- CoachLog
- Character
- TaskTextTest.kt
- ChessForge
- PracticeRoute
- hooks/knowledge.sh
- Degree
- CoachDetail
- Company.kt
- Detail
- Mood.kt
- Persona
- Kind
- Temper
- ComputerStatus
- AmbushStage
- GameScreenState

## God Nodes (most connected - your core abstractions)
1. `Move` - 292 edges
2. `Position` - 271 edges
3. `Side` - 255 edges
4. `Square` - 176 edges
5. `Game` - 160 edges
6. `GameMode` - 99 edges
7. `Art` - 90 edges
8. `Quiet()` - 89 edges
9. `EngineLine` - 87 edges
10. `ComputerLevel` - 87 edges

## Surprising Connections (you probably didn't know these)
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt
- `5. Chess engine integration` --references--> `Scene`  [INFERRED]
  docs/ASSESSMENT.md → core/opponent/src/main/kotlin/com/chessforge/opponent/Trait.kt
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `3. Technology and dependencies` --references--> `nextReminder()`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Reminder.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt

## Import Cycles
- None detected.

## Communities (350 total, 201 thin omitted)

### Community 0 - "assertthat"
Cohesion: 0.04
Nodes (11): BackupContents, BackupException, Problem, NEWER, UNREADABLE, JournalTest, NotebookTest, StudyStorageTest (+3 more)

### Community 1 - "ChessForgeApp.kt"
Cohesion: 0.03
Nodes (50): AppContainer, Past, rememberSaveEverything(), actions(), UpdateActions, AmbushesRoute, BottomTabs(), ChessForgeApp() (+42 more)

### Community 2 - "GameScreen.kt"
Cohesion: 0.05
Nodes (31): EditorScreen(), Palette(), PaletteTile(), LabDialog, COMMENT, SAVE, hintActs(), item() (+23 more)

### Community 3 - "ComputerLevel"
Cohesion: 0.04
Nodes (46): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+38 more)

### Community 4 - "Count"
Cohesion: 0.06
Nodes (39): Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen (+31 more)

### Community 5 - "Lesson"
Cohesion: 0.05
Nodes (47): AcademyActions, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE, ENDGAMES (+39 more)

### Community 6 - "LabViewModel.kt"
Cohesion: 0.06
Nodes (23): readMoves(), NamedOpening, OpeningNames, positionKey(), Continuation, OpeningTree, NamedVariation, Variations (+15 more)

### Community 7 - "Side"
Cohesion: 0.05
Nodes (50): Side, BLACK, WHITE, Look, Asleep, Castling, Centre, Chased (+42 more)

### Community 8 - "EngineLine"
Cohesion: 0.06
Nodes (20): BundledEngineTest, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength (+12 more)

### Community 9 - "Position"
Cohesion: 0.05
Nodes (12): CastlingRights, Fen, FenException, Position, TerminalState, Checkmate, InsufficientMaterial, Stalemate (+4 more)

### Community 10 - "ProgressScreen.kt"
Cohesion: 0.11
Nodes (4): Practice(), Reviewing(), LicencesScreen(), ForgeBackground()

### Community 12 - "ReviewRepository"
Cohesion: 0.07
Nodes (17): ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+9 more)

### Community 13 - "ImportViewModel.kt"
Cohesion: 0.05
Nodes (10): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine, FetchNetwork (+2 more)

### Community 14 - "JournalEntry"
Cohesion: 0.05
Nodes (19): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+11 more)

### Community 15 - "Trap"
Cohesion: 0.07
Nodes (29): Memory, Fresh, Teacher, Thought, BeenHere, LessonMove, LessonOver, Moment (+21 more)

### Community 16 - "LabViewModelTest"
Cohesion: 0.06
Nodes (8): Ambushes, Entry, readFile(), AmbushTest, VariationsTest, openingOf(), StyledCharacterTest, LabViewModelTest

### Community 17 - "ProgressViewModel.kt"
Cohesion: 0.07
Nodes (26): PracticeRepository, Academy, Attempt, Exercise, Mastery, LEARNING, MASTERED, NEW (+18 more)

### Community 18 - ".parse"
Cohesion: 0.08
Nodes (18): Habits, Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope (+10 more)

### Community 19 - "Art"
Cohesion: 0.04
Nodes (54): Fallen(), GameOver(), Numbers(), resultArt(), SaidByHoot(), View, FRIENDS, OPPONENTS (+46 more)

### Community 20 - "Game"
Cohesion: 0.08
Nodes (18): ComputerDecision, ClaimDraw, Play, Resign, StockfishOpponent, Game, GameMode, Imported (+10 more)

### Community 21 - "Move"
Cohesion: 0.06
Nodes (12): IllegalMoveException, Move, MoveTree, Branch, Ambush, Repertoire, Entry, Line (+4 more)

### Community 22 - "PracticeViewModel.kt"
Cohesion: 0.09
Nodes (15): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+7 more)

### Community 23 - "Charts.kt"
Cohesion: 0.05
Nodes (3): column(), curve(), style()

### Community 26 - "ProgressActions"
Cohesion: 0.08
Nodes (23): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+15 more)

### Community 27 - "Square"
Cohesion: 0.11
Nodes (33): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+25 more)

### Community 28 - "OpeningsViewModel.kt"
Cohesion: 0.08
Nodes (10): OpeningsActions, NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine, OpeningsActions, KeptLine (+2 more)

### Community 29 - "LabActions"
Cohesion: 0.06
Nodes (10): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), LabPanel, ENGINE, MOVES (+2 more)

### Community 30 - "Components.kt"
Cohesion: 0.10
Nodes (20): EntryCard(), EntryScreen(), JournalScreen(), Page(), Themes(), ButtonText(), ForgeCard(), ForgeIconButton() (+12 more)

### Community 31 - "PieceType"
Cohesion: 0.07
Nodes (37): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+29 more)

### Community 32 - "Chessboard.kt"
Cohesion: 0.06
Nodes (8): GameSummary, draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Motion, rememberMotion()

### Community 33 - "SettingsScreen.kt"
Cohesion: 0.11
Nodes (26): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+18 more)

### Community 34 - "CoachCard.kt"
Cohesion: 0.08
Nodes (14): Confetti(), isCalm(), Paper, rememberSpeech(), Speech, SpokenText(), Aside(), asideSize() (+6 more)

### Community 35 - ".format"
Cohesion: 0.07
Nodes (9): Pgn, EndgamesTest, Judge, RepertoireTest, TrapsTest, line(), line(), taskWords() (+1 more)

### Community 36 - "UciEngine"
Cohesion: 0.10
Nodes (20): EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine, main(), playGame() (+12 more)

### Community 37 - ".pieceAt"
Cohesion: 0.09
Nodes (7): Witness, captured(), Exchange, Structure, WarmUp, pressure(), Scene

### Community 38 - "Cause"
Cohesion: 0.06
Nodes (25): MistakesActions, Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE (+17 more)

### Community 40 - "Outcome"
Cohesion: 0.10
Nodes (13): Today, Outcome, ALONE, SHOWN, WITH_HELP, Progress, afterExamination(), afterLesson() (+5 more)

### Community 41 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 42 - "SectionCard"
Cohesion: 0.12
Nodes (18): TrainActions, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), KnowledgeCard(), InTheHead() (+10 more)

### Community 43 - "GameRepository"
Cohesion: 0.08
Nodes (3): GameFiles, GameDao, GameRepository

### Community 44 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 45 - ".search"
Cohesion: 0.13
Nodes (5): StockfishIntegrationTest, UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 46 - "ReminderUi.kt"
Cohesion: 0.09
Nodes (8): GameDrop(), mayBeGames(), toIntent(), playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write()

### Community 47 - "Piece"
Cohesion: 0.07
Nodes (22): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+14 more)

### Community 48 - "GameViewModel.kt"
Cohesion: 0.08
Nodes (13): Analyst, Key, Effort, LIVE, REVIEW, THREAT, WinChance, played() (+5 more)

### Community 49 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 50 - "Diary"
Cohesion: 0.11
Nodes (9): change(), Diary, LookBack, Span, MONTH, WEEK, Stretch, LookBackTest (+1 more)

### Community 51 - "planToday"
Cohesion: 0.10
Nodes (24): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+16 more)

### Community 52 - "NewGameScreen.kt"
Cohesion: 0.12
Nodes (14): Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice(), OpponentPicker() (+6 more)

### Community 53 - "Quiet"
Cohesion: 0.12
Nodes (24): PgnProblem, color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel() (+16 more)

### Community 54 - "Coach"
Cohesion: 0.11
Nodes (5): Coach, ComputerOpponent, Log, Hint, Talk

### Community 55 - "Updater"
Cohesion: 0.12
Nodes (15): UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED, Updater, UpdateState (+7 more)

### Community 56 - "TwinRepository.kt"
Cohesion: 0.12
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 57 - ".runTest"
Cohesion: 0.25
Nodes (4): ComputerOpponent, GameSessionTest, Negotiator, SlowOpponent

### Community 58 - "RecordActions"
Cohesion: 0.11
Nodes (15): RecordActions, Rating, Back(), Compared(), Months(), more(), RatingDialog(), Ratings() (+7 more)

### Community 59 - "PlayWindowsTest.kt"
Cohesion: 0.14
Nodes (7): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 60 - "ChessForgeTheme"
Cohesion: 0.22
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 61 - "MoveReview"
Cohesion: 0.12
Nodes (16): Advice, Alternative, Threat, captureBefore(), Lapse, Capture, Evaluated, isMated() (+8 more)

### Community 63 - "Measure"
Cohesion: 0.06
Nodes (31): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+23 more)

### Community 64 - "RemindersTest.kt"
Cohesion: 0.12
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 65 - "GameUiState"
Cohesion: 0.16
Nodes (25): resultActs(), BrowseControls(), Captured(), ClockFace(), clockText(), drawOffer(), FriendCard(), GameHeader() (+17 more)

### Community 66 - "Level"
Cohesion: 0.08
Nodes (14): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Norm (+6 more)

### Community 67 - "TiltedBoardTest.kt"
Cohesion: 0.11
Nodes (3): PrivacyTest, ThemeGalleryTest, TiltedBoardTest

### Community 68 - "GameScreen"
Cohesion: 0.20
Nodes (11): GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout, Book, Scrolling (+3 more)

### Community 69 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 71 - "MainActivity.kt"
Cohesion: 0.10
Nodes (3): DragAndDropTarget, MainActivity, Gaze

### Community 72 - "Installer.kt"
Cohesion: 0.10
Nodes (8): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, FakeInstaller

### Community 73 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 74 - ".parseUci"
Cohesion: 0.18
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 75 - "GameEntity.kt"
Cohesion: 0.10
Nodes (25): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 77 - "Coaching"
Cohesion: 0.12
Nodes (23): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, TwoPlayers, VersusComputer (+15 more)

### Community 78 - "Updates.kt"
Cohesion: 0.11
Nodes (5): Updates, Device, ReleaseFeed, Surroundings, FakeDevice

### Community 79 - "StudyRepository"
Cohesion: 0.17
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 80 - "Appearance.kt"
Cohesion: 0.10
Nodes (20): palette(), toBoardStyle(), toColorTheme(), toMoveNotation(), toPieceSet(), BoardPalette, PieceSet, CLASSIC (+12 more)

### Community 81 - "Settings.kt"
Cohesion: 0.09
Nodes (10): Notation, FIGURINES, LETTERS, PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON (+2 more)

### Community 82 - "GameSession"
Cohesion: 0.16
Nodes (5): DrawOffer, GameSession, GameStore, SessionState, Turn

### Community 85 - "BoardMarks"
Cohesion: 0.17
Nodes (8): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark, TalkWriter

### Community 87 - "abs"
Cohesion: 0.11
Nodes (16): Phase, ENDGAME, MIDDLEGAME, OPENING, material(), Ply, Situation, EXCHANGE (+8 more)

### Community 88 - ".leave"
Cohesion: 0.12
Nodes (6): EditorRoute, EntryActions, NotesActions, Note, NotesActions, EntryActions

### Community 89 - ".new"
Cohesion: 0.22
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 90 - "Mood"
Cohesion: 0.07
Nodes (27): overviewActs(), reviewActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 91 - "HomeScreen.kt"
Cohesion: 0.22
Nodes (17): ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Strength(), Today(), Twin() (+9 more)

### Community 92 - "Chessboard"
Cohesion: 0.15
Nodes (5): arrow(), BoardArtist, rememberBoardArtist(), BoardDiagram(), Chessboard()

### Community 94 - "Reading.kt"
Cohesion: 0.15
Nodes (23): Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing(), kingInCentre(), readGame() (+15 more)

### Community 95 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 97 - "StudyViewModelTest.kt"
Cohesion: 0.23
Nodes (18): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+10 more)

### Community 98 - "HootArtist"
Cohesion: 0.15
Nodes (4): scale(), HootArtist, Pose, portrait()

### Community 99 - "BoardGeometry"
Cohesion: 0.18
Nodes (5): BoardGeometry, BoardView, FlatView, TiltedView, boardView()

### Community 101 - "CoachPanel.kt"
Cohesion: 0.20
Nodes (18): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+10 more)

### Community 102 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 103 - "PlayerModel"
Cohesion: 0.20
Nodes (8): Baseline, Habit, PlayerModel, Skill, Trend, BETTER, WORSE, Weakness

### Community 105 - "Version"
Cohesion: 0.17
Nodes (6): objects(), readReleases(), Release, textOrNull(), Version, ReleaseTest

### Community 107 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 108 - "TableArtist.kt"
Cohesion: 0.14
Nodes (3): rememberTableArtist(), TableArtist, Standing

### Community 109 - "Reminders.kt"
Cohesion: 0.16
Nodes (3): isLastReminder(), usualTime(), Reminders

### Community 110 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 112 - "ReminderMode"
Cohesion: 0.15
Nodes (8): daysInARow(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, ReminderTest

### Community 113 - "GamePanels.kt"
Cohesion: 0.13
Nodes (6): gameButtons(), colors(), ColorThemeSample(), forge(), Tint, turned()

### Community 114 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 115 - "EndgameViewModel"
Cohesion: 0.16
Nodes (11): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+3 more)

### Community 116 - "TeachingRepository.kt"
Cohesion: 0.19
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 118 - "ChartsTest.kt"
Cohesion: 0.13
Nodes (8): Bar, Form, COLUMNS, LINE, RANGES, MonthChart(), slotAt(), ChartsTest

### Community 121 - "Storyteller.kt"
Cohesion: 0.17
Nodes (8): claims(), Findings, isFaithful(), retold(), Storyteller, tell(), StorytellerTest, Storyteller

### Community 122 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 123 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 124 - "ChessForgeApplication.kt"
Cohesion: 0.16
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 125 - "Storage"
Cohesion: 0.16
Nodes (3): ChessForgeDatabase, Storage, StorageQueue

### Community 128 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 130 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 131 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 132 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 136 - "Meaning"
Cohesion: 0.18
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 137 - "CoachState"
Cohesion: 0.18
Nodes (8): CoachState, Failed, Silent, Thinking, Warning, Tip, Advise, AmbushCardTest

### Community 138 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 140 - "Measuring.kt"
Cohesion: 0.24
Nodes (13): check(), decisions(), decode(), encode(), fit(), lapses(), main(), RatedGame (+5 more)

### Community 141 - "tests"
Cohesion: 0.12
Nodes (17): folders, key, part, task, jobs, map, tests, name (+9 more)

### Community 147 - "checks.yml"
Cohesion: 0.12
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 149 - "Look.kt"
Cohesion: 0.22
Nodes (4): choices(), decisionsOf(), Look, lookThrough()

### Community 150 - "GameReview"
Cohesion: 0.15
Nodes (7): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, GameReview

### Community 154 - "Endgame"
Cohesion: 0.21
Nodes (10): Endgame, Goal, DRAW, MATE, QUEEN, buttons(), cardContent(), EndgameScreen() (+2 more)

### Community 155 - "StudyScreen"
Cohesion: 0.23
Nodes (10): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), StudyState, Loading (+2 more)

### Community 156 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 157 - "steps"
Cohesion: 0.18
Nodes (14): FOLDERS, TASK, steps, env, if, name, run, uses (+6 more)

### Community 158 - "Phrasebook"
Cohesion: 0.26
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 159 - "combine"
Cohesion: 0.23
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 165 - "ChessForge: assessment and plan"
Cohesion: 0.15
Nodes (13): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design (+5 more)

### Community 166 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 167 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 168 - "tune.py"
Cohesion: 0.18
Nodes (3): add(), hoot(), wood()

### Community 169 - "README.md"
Cohesion: 0.24
Nodes (5): ChessForge, The knowledge base must always fit the code, Working here, Third-party notices, What Stockfish's licence means for ChessForge

### Community 170 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 172 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 178 - "Stage"
Cohesion: 0.18
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 179 - "Reaction"
Cohesion: 0.36
Nodes (7): opening(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction, reactionTo()

### Community 180 - "PromotionPicker"
Cohesion: 0.29
Nodes (4): pieceName(), PromotionPicker(), SquareNode(), SquareNodes()

### Community 182 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 187 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 193 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 195 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 197 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 198 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 199 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 201 - "Detail"
Cohesion: 0.33
Nodes (6): toDetail(), Detail, ADVANCED, EXPERT, SIMPLE, STANDARD

### Community 202 - "Mood.kt"
Cohesion: 0.60
Nodes (4): aim(), fading(), hop(), wave()

### Community 205 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 206 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 207 - "ComputerStatus"
Cohesion: 0.50
Nodes (4): ComputerStatus, FAILED, IDLE, THINKING

### Community 208 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 209 - "GameScreenState"
Cohesion: 0.50
Nodes (4): GameScreenState, Loading, Ready, Unavailable

## Knowledge Gaps
- **600 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+595 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1281 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **201 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `assertthat`, `ChessForgeApp.kt`, `GameScreen.kt`, `ComputerLevel`, `Count`, `LabViewModel.kt`, `Side`, `EngineLine`, `Position`, `ProgressScreen.kt`, `NoActions`, `ReviewRepository`, `ImportViewModel.kt`, `Trap`, `LabViewModelTest`, `.parse`, `Game`, `PracticeViewModel.kt`, `AppTest.kt`, `Square`, `OpeningsViewModel.kt`, `PieceType`, `Chessboard.kt`, `.format`, `UciEngine`, `.pieceAt`, `CoachWriter`, `Piece`, `GameViewModel.kt`, `NewGameScreen.kt`, `Quiet`, `Coach`, `TwinRepository.kt`, `MoveReview`, `GameUiState`, `TiltedBoardTest.kt`, `.parseUci`, `GameEntity.kt`, `GameSession`, `BoardInput`, `BoardMarks`, `abs`, `.new`, `Chessboard`, `Reading.kt`, `StudyActions`, `StudyViewModelTest.kt`, `GameViewModel`, `EndgameActions`, `EndgameViewModel`, `Measuring.kt`, `TalkWriterTest.kt`, `OwnMarks.kt`, `Look.kt`, `BoardGalleryTest.kt`, `Endgame`, `StudyScreen`, `EndgameWindowsTest.kt`, `findTips`, `PersistenceTest.kt`, `StudyWindowsTest.kt`, `.lapse`, `reactionTo`, `Stage`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _600 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `assertthat` be split into smaller, more focused modules?**
  _Cohesion score 0.038166814028882994 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `assertthat`, `ChessForgeApp.kt`, `GameScreen.kt`, `ComputerLevel`, `Count`, `LabViewModel.kt`, `Side`, `EngineLine`, `ProgressScreen.kt`, `ImportViewModel.kt`, `JournalEntry`, `Trap`, `LabViewModelTest`, `ProgressViewModel.kt`, `.parse`, `Game`, `Move`, `PracticeViewModel.kt`, `AppTest.kt`, `Square`, `PieceType`, `Chessboard.kt`, `SettingsScreen.kt`, `.format`, `UciEngine`, `.pieceAt`, `CoachWriter`, `ScreensTest.kt`, `.search`, `Piece`, `GameViewModel.kt`, `Quiet`, `ChessForgeTheme`, `MoveReview`, `GameRecord`, `GameUiState`, `TiltedBoardTest.kt`, `CoachTest`, `GameEntity.kt`, `BoardInput`, `abs`, `.new`, `Chessboard`, `JournalRepository`, `StudyViewModelTest.kt`, `CoachWriterTest`, `Storyteller.kt`, `UciMessage`, `.parse`, `TestGames`, `Look.kt`, `ReviewTest`, `Endgame`, `StudyScreen`, `LapseFinder`, `findTips`, `.lapse`, `PerftTest`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `ChessForgeApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.032758888371370906 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `assertthat`, `ChessForgeApp.kt`, `GameScreen.kt`, `Count`, `LabViewModel.kt`, `EngineLine`, `Position`, `ProgressScreen.kt`, `ImportViewModel.kt`, `Trap`, `LabViewModelTest`, `.parse`, `Game`, `Move`, `PracticeViewModel.kt`, `Charts.kt`, `AppTest.kt`, `Square`, `OpeningsViewModel.kt`, `LabActions`, `PieceType`, `Chessboard.kt`, `SettingsScreen.kt`, `UciEngine`, `.pieceAt`, `CoachWriter`, `GameRepository`, `ScreensTest.kt`, `Piece`, `GameViewModel.kt`, `NewGameScreen.kt`, `Quiet`, `Coach`, `.runTest`, `PlayWindowsTest.kt`, `ChessForgeTheme`, `MoveReview`, `GameUiState`, `TiltedBoardTest.kt`, `GameScreen`, `CoachTest`, `GameEntity.kt`, `Expressions.kt`, `Coaching`, `GameSession`, `BoardInput`, `BoardMarks`, `abs`, `.new`, `Mood`, `HomeScreen.kt`, `Chessboard`, `Reading.kt`, `BoardGeometry`, `CoachPanel.kt`, `.ui`, `RemindersInAppTest.kt`, `GamePanels.kt`, `TeacherTest.kt`, `.read`, `Measuring.kt`, `TalkWriterTest.kt`, `Look.kt`, `GameReview`, `BoardGalleryTest.kt`, `Endgame`, `LapseFinder`, `findTips`, `PersistenceTest.kt`, `PromotionPicker`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Should `GameScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.046360582306830905 - nodes in this community are weakly interconnected._