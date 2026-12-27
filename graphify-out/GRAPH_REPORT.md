# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 374 files · ~333,294 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 107 file(s) not represented in the graph (top: .xml 89, .ttf 5, .tsv 4)

## Summary
- 6112 nodes · 20049 edges · 349 communities (151 shown, 198 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1056 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b79cd7d7`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- Move
- Side
- EngineLine
- Quiet
- Piece
- AppTest
- GameActions
- PracticeViewModelTest
- UciEngine
- assertthat
- Lesson
- Charts.kt
- ComputerLevel
- .parse
- ImportViewModel.kt
- Measure
- ProgressActions
- ChessForgeApp.kt
- OpeningGuide
- Art
- MoveReview
- Reading.kt
- LabUi
- ProgressViewModel.kt
- getvalue
- Chessboard.kt
- Outcome
- Game
- RecordViewModel.kt
- CoachCard.kt
- ReviewRepository
- Square
- ChessForgeDatabase
- EndgameViewModel
- Chessboard
- Cue
- Expressions.kt
- Mastery
- PlayWindowsTest.kt
- Benchmarks.kt
- BoardGeometry
- GameRecord
- NewGameScreen.kt
- Appearance.kt
- Ambush
- ChessForgeTheme
- Settings.kt
- ProgressScreen.kt
- TrainViewModel.kt
- RecordActions
- Storage
- TwinRepository.kt
- .runTest
- MoveTree
- GameRepository
- SettingsScreen.kt
- Line
- Strategy
- Updater
- Phase
- LabViewModel.kt
- ScreensTest
- Deed
- PositionTest
- Judge
- BoardMarks
- Coach
- CoachTest
- NotebookRepository
- StudyRepository
- .parseUci
- GameEntity.kt
- UpdaterTest
- .leave
- Cause
- JournalEntry
- Studied
- GameUiState
- Rig
- MainActivity.kt
- ColorThemesTest
- GameSession
- .load
- Screens
- BoardInput
- JournalRepository
- StudyActions
- Trap
- map
- GameViewModel
- .ui
- LabViewModel
- CoachWriterTest
- Mood
- JournalTheme
- OwnOpenings
- EndgameActions
- .parse
- .new
- Count
- Coaching
- Quality
- PracticeEntities.kt
- UciEngineTest
- Trait
- HomeScreen.kt
- RetoldTest.kt
- HootArtist
- Version
- MistakesActions
- LibraryScreen.kt
- PlayerModelTest
- Company.kt
- GameScreen
- NewGameTest.kt
- LabViewModelTest
- Composable
- steps
- HootAliveTest.kt
- UpdateProblem
- checks.yml
- knowledge.yml
- PiecePainter.kt
- .`a backup brings everything to another device`
- UciMessage
- steps
- WindowsTest
- Installer.kt
- Meaning
- ReviewTest
- BoardColors
- Updater.kt
- sample_people.py
- StudyScreen
- solve
- OwnMarks.kt
- TalkWriterTest
- Measuring.kt
- BackupFiles.kt
- TestGames
- Updates.kt
- UpdateJob.kt
- BoardFactsTest
- LookBackTest
- StudyKind
- .parse
- TwinStorageTest
- ProfileTest
- Opponent
- steps
- OpeningsActions
- UpdatesTest
- README.md
- GameLayout
- PuzzleScore.kt
- Question
- Haul
- PersistenceTest.kt
- ChessForge: assessment and plan
- GameViewModel.kt
- release.yml
- .layout
- findTips
- .lapse
- OpeningsTest
- Level
- reactionTo
- Stage
- StudyWindowsTest.kt
- .game
- EndgameWindowsTest.kt
- .`pictures of the boards`
- StorytellerTest
- .draw
- CoachState
- TwinState
- Problems
- PerftTest
- VariationsTest
- .traits
- Roadmap
- .of
- WarmUpTest
- .tasks
- Hinges.kt
- TimeControl
- CoachLog
- Character
- TaskTextTest.kt
- include
- version
- Mood.kt
- ChessForge
- hooks/knowledge.sh
- Degree
- UpdateActions
- PrivacyTest.kt
- Persona
- Temper
- ComputerStatus
- Goal
- Reason
- Question
- SideChoice
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 292 edges
2. `Position` - 271 edges
3. `Side` - 254 edges
4. `Square` - 176 edges
5. `Game` - 159 edges
6. `GameMode` - 98 edges
7. `Art` - 90 edges
8. `EngineLine` - 87 edges
9. `ComputerLevel` - 86 edges
10. `Quiet()` - 86 edges

## Surprising Connections (you probably didn't know these)
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt
- `5. Chess engine integration` --references--> `Scene`  [INFERRED]
  docs/ASSESSMENT.md → core/opponent/src/main/kotlin/com/chessforge/opponent/Trait.kt
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt
- `4. Screens and navigation` --references--> `TiltedView`  [INFERRED]
  docs/ASSESSMENT.md → ui/board/src/main/kotlin/com/chessforge/board/BoardView.kt

## Import Cycles
- None detected.

## Communities (349 total, 198 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.07
Nodes (22): EditorScreen(), Palette(), PaletteTile(), item(), EntryCard(), MistakesScreen(), LicencesScreen(), buttons() (+14 more)

### Community 1 - "Move"
Cohesion: 0.05
Nodes (28): Witness, captured(), Exchange, findLapse(), LapseFinder, Structure, WarmUp, IllegalMoveException (+20 more)

### Community 2 - "Side"
Cohesion: 0.04
Nodes (18): CastlingRights, Side, BLACK, WHITE, BackupContents, JournalTest, StudyStorageTest, TeachingStorageTest (+10 more)

### Community 3 - "EngineLine"
Cohesion: 0.04
Nodes (35): BundledEngineTest, WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine (+27 more)

### Community 4 - "Quiet"
Cohesion: 0.05
Nodes (52): TrainActions, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Found(), ImportScreen() (+44 more)

### Community 5 - "Piece"
Cohesion: 0.03
Nodes (63): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+55 more)

### Community 6 - "AppTest"
Cohesion: 0.07
Nodes (4): GameFiles, AppTest, BuildHostEngine, FetchNetwork

### Community 7 - "GameActions"
Cohesion: 0.04
Nodes (9): GameActions, BrowseControls(), MoveRow(), StepBack(), StepForward(), handleShortcut(), MovesSheet(), GameActions (+1 more)

### Community 8 - "PracticeViewModelTest"
Cohesion: 0.05
Nodes (22): buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState (+14 more)

### Community 9 - "UciEngine"
Cohesion: 0.05
Nodes (24): TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine (+16 more)

### Community 10 - "assertthat"
Cohesion: 0.06
Nodes (19): Random, Threat, captureBefore(), Evaluated, Fen, PieceType, BISHOP, KING (+11 more)

### Community 11 - "Lesson"
Cohesion: 0.06
Nodes (45): AcademyActions, Academy, Course, Lesson, readCourse(), Ability, CALCULATION, DECISIONS (+37 more)

### Community 12 - "Charts.kt"
Cohesion: 0.04
Nodes (10): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+2 more)

### Community 13 - "ComputerLevel"
Cohesion: 0.06
Nodes (37): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+29 more)

### Community 14 - ".parse"
Cohesion: 0.08
Nodes (23): main(), Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY (+15 more)

### Community 15 - "ImportViewModel.kt"
Cohesion: 0.07
Nodes (11): Pgn, Branch, PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest (+3 more)

### Community 17 - "Measure"
Cohesion: 0.06
Nodes (41): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+33 more)

### Community 18 - "ProgressActions"
Cohesion: 0.07
Nodes (25): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+17 more)

### Community 19 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 20 - "OpeningGuide"
Cohesion: 0.08
Nodes (23): Memory, Fresh, Teacher, Thought, BeenHere, LessonMove, LessonOver, Moment (+15 more)

### Community 21 - "Art"
Cohesion: 0.04
Nodes (48): resultArt(), View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS (+40 more)

### Community 22 - "MoveReview"
Cohesion: 0.13
Nodes (6): Advice, Alternative, Standing, Lapse, MoveReview, CoachWriter

### Community 23 - "Reading.kt"
Cohesion: 0.08
Nodes (28): Capture, isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing() (+20 more)

### Community 24 - "LabUi"
Cohesion: 0.06
Nodes (11): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), LabPanel, ENGINE, MOVES (+3 more)

### Community 25 - "ProgressViewModel.kt"
Cohesion: 0.08
Nodes (26): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+18 more)

### Community 26 - "getvalue"
Cohesion: 0.09
Nodes (5): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest

### Community 27 - "Chessboard.kt"
Cohesion: 0.05
Nodes (5): Motion, Gaze, Hoot(), isTested(), towards()

### Community 28 - "Outcome"
Cohesion: 0.10
Nodes (16): PracticeRepository, Attempt, Exercise, Outcome, ALONE, SHOWN, WITH_HELP, Progress (+8 more)

### Community 29 - "Game"
Cohesion: 0.07
Nodes (12): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Game, Character (+4 more)

### Community 30 - "RecordViewModel.kt"
Cohesion: 0.08
Nodes (17): Estimate, change(), depth(), Diary, LookBack, Span, MONTH, WEEK (+9 more)

### Community 31 - "CoachCard.kt"
Cohesion: 0.09
Nodes (16): Confetti(), isCalm(), Paper, ProgressLine(), Stars(), rememberSpeech(), Speech, SpokenText() (+8 more)

### Community 32 - "ReviewRepository"
Cohesion: 0.09
Nodes (12): GameReview, decodeLines(), Example, movesText(), readable(), ReviewRepository, toEntity(), overviewActs() (+4 more)

### Community 33 - "Square"
Cohesion: 0.10
Nodes (21): beyond(), isOpenFile(), isPassedPawn(), MoveFact, ActivatesKing, Attacks, Castles, Develops (+13 more)

### Community 34 - "ChessForgeDatabase"
Cohesion: 0.12
Nodes (13): ChessForgeDatabase, GameEntity, ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity (+5 more)

### Community 35 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 36 - "Chessboard"
Cohesion: 0.10
Nodes (12): arrow(), BoardArtist, rememberBoardArtist(), BoardDiagram(), Chessboard(), pieceName(), PromotionPicker(), SquareNode() (+4 more)

### Community 37 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 38 - "Expressions.kt"
Cohesion: 0.09
Nodes (11): hintActs(), opening(), resultActs(), reviewActs(), toOwnMove(), toTheirMove(), whileWaiting(), react() (+3 more)

### Community 39 - "Mastery"
Cohesion: 0.08
Nodes (14): Mastery, LEARNING, MASTERED, NEW, RELIABLE, LibraryState, Loading, Ready (+6 more)

### Community 40 - "PlayWindowsTest.kt"
Cohesion: 0.12
Nodes (6): PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 41 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 42 - "BoardGeometry"
Cohesion: 0.13
Nodes (5): BoardGeometry, BoardView, FlatView, TiltedView, boardView()

### Community 43 - "GameRecord"
Cohesion: 0.15
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 44 - "NewGameScreen.kt"
Cohesion: 0.13
Nodes (20): Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice(), Section() (+12 more)

### Community 45 - "Appearance.kt"
Cohesion: 0.08
Nodes (29): palette(), toBoardStyle(), toColorTheme(), toDetail(), toMoveNotation(), toPieceSet(), BoardPalette, MoveNotation (+21 more)

### Community 46 - "Ambush"
Cohesion: 0.10
Nodes (5): Ambush, Ambushes, Entry, AmbushTest, StyledCharacterTest

### Community 47 - "ChessForgeTheme"
Cohesion: 0.19
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 48 - "Settings.kt"
Cohesion: 0.07
Nodes (16): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+8 more)

### Community 49 - "ProgressScreen.kt"
Cohesion: 0.12
Nodes (19): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+11 more)

### Community 50 - "TrainViewModel.kt"
Cohesion: 0.12
Nodes (18): Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY, GUESSING, Judgement (+10 more)

### Community 51 - "RecordActions"
Cohesion: 0.11
Nodes (14): RecordActions, Rating, Back(), Months(), more(), RatingDialog(), Ratings(), RecordActions (+6 more)

### Community 52 - "Storage"
Cohesion: 0.11
Nodes (6): Storage, StorageQueue, TeachingRepository, Stored, TopicDao, TopicEntity

### Community 53 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 54 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 55 - "MoveTree"
Cohesion: 0.09
Nodes (3): MoveTree, NotebookTest, LabWindowsTest

### Community 56 - "GameRepository"
Cohesion: 0.09
Nodes (3): GameDao, GameRepository, played()

### Community 57 - "SettingsScreen.kt"
Cohesion: 0.16
Nodes (19): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+11 more)

### Community 58 - "Line"
Cohesion: 0.17
Nodes (30): between(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate, Discovery (+22 more)

### Community 59 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 60 - "Updater"
Cohesion: 0.15
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 61 - "Phase"
Cohesion: 0.07
Nodes (5): Phase, ENDGAME, MIDDLEGAME, OPENING, runOut()

### Community 62 - "LabViewModel.kt"
Cohesion: 0.14
Nodes (9): NamedOpening, OpeningNames, positionKey(), Openings, Continuation, OpeningTree, OpeningTreeTest, EngineUi (+1 more)

### Community 63 - "ScreensTest"
Cohesion: 0.08
Nodes (14): TestApplication, ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+6 more)

### Community 64 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 66 - "Judge"
Cohesion: 0.11
Nodes (4): EndgamesTest, Judge, RepertoireTest, TrapsTest

### Community 67 - "BoardMarks"
Cohesion: 0.15
Nodes (9): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark, Puns (+1 more)

### Community 68 - "Coach"
Cohesion: 0.12
Nodes (5): Coach, ComputerOpponent, Log, Talk, Warning

### Community 69 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 70 - "NotebookRepository"
Cohesion: 0.16
Nodes (5): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine

### Community 71 - "StudyRepository"
Cohesion: 0.16
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 72 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 73 - "GameEntity.kt"
Cohesion: 0.09
Nodes (24): mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary(), words() (+16 more)

### Community 75 - ".leave"
Cohesion: 0.12
Nodes (7): EditorRoute, EntryActions, LabRoute, NotesActions, Note, NotesActions, EntryActions

### Community 76 - "Cause"
Cohesion: 0.08
Nodes (25): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+17 more)

### Community 77 - "JournalEntry"
Cohesion: 0.12
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 78 - "Studied"
Cohesion: 0.15
Nodes (14): afterExamination(), afterLesson(), dueLessons(), nextLesson(), overall(), Studied, StudyTest, AmbushesScreen() (+6 more)

### Community 79 - "GameUiState"
Cohesion: 0.21
Nodes (23): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+15 more)

### Community 83 - "GameSession"
Cohesion: 0.17
Nodes (5): DrawOffer, GameSession, GameStore, SessionState, Turn

### Community 84 - ".load"
Cohesion: 0.12
Nodes (3): readFile(), JournalThemesTest, RecordTest

### Community 85 - "Screens"
Cohesion: 0.18
Nodes (14): AppContainer, Past, actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+6 more)

### Community 87 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 89 - "Trap"
Cohesion: 0.15
Nodes (9): readBlocks(), endsInMate(), trapCourse(), trapLesson(), trapSteps(), readTraps(), Trap, Traps (+1 more)

### Community 90 - "map"
Cohesion: 0.12
Nodes (8): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, UpdaterOwner

### Community 94 - "LabViewModel"
Cohesion: 0.14
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 96 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 97 - "JournalTheme"
Cohesion: 0.13
Nodes (6): JournalActions, JournalTheme, JournalActions, JournalScreen(), Page(), Themes()

### Community 98 - "OwnOpenings"
Cohesion: 0.16
Nodes (8): NamedVariation, Variations, Famous, OwnOpenings, Tally, OwnOpeningsTest, Lore, Noticed

### Community 99 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 101 - ".new"
Cohesion: 0.26
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 102 - "Count"
Cohesion: 0.18
Nodes (13): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+5 more)

### Community 103 - "Coaching"
Cohesion: 0.15
Nodes (18): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, drawOffer(), notice() (+10 more)

### Community 104 - "Quality"
Cohesion: 0.11
Nodes (21): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, material(), 6. AI coaching architecture (+13 more)

### Community 105 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (3): AttemptEntity, PracticeDao, PracticeEntity

### Community 106 - "UciEngineTest"
Cohesion: 0.22
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 107 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 108 - "HomeScreen.kt"
Cohesion: 0.25
Nodes (13): ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Strength(), Today(), Twin() (+5 more)

### Community 109 - "RetoldTest.kt"
Cohesion: 0.17
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 110 - "HootArtist"
Cohesion: 0.17
Nodes (3): scale(), HootArtist, Pose

### Community 111 - "Version"
Cohesion: 0.16
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 112 - "MistakesActions"
Cohesion: 0.12
Nodes (4): PracticeRoute, HomeActions, MistakesActions, MistakesActions

### Community 113 - "LibraryScreen.kt"
Cohesion: 0.15
Nodes (6): GameSummary, draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle()

### Community 115 - "Company.kt"
Cohesion: 0.17
Nodes (5): Company(), Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 116 - "GameScreen"
Cohesion: 0.31
Nodes (6): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 117 - "NewGameTest.kt"
Cohesion: 0.18
Nodes (6): Experience, NEW, OFTEN, RULES, SOMETIMES, NewGameTest

### Community 119 - "Composable"
Cohesion: 0.19
Nodes (13): Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), MoveCell(), Moves(), PlayerName() (+5 more)

### Community 120 - "steps"
Cohesion: 0.12
Nodes (20): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+12 more)

### Community 122 - "UpdateProblem"
Cohesion: 0.15
Nodes (9): AndroidInstaller, Installer, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED (+1 more)

### Community 123 - "checks.yml"
Cohesion: 0.11
Nodes (13): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+5 more)

### Community 124 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 125 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 127 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 128 - "steps"
Cohesion: 0.11
Nodes (18): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+10 more)

### Community 130 - "Installer.kt"
Cohesion: 0.15
Nodes (5): InstallAnswer, Confirm, Declined, Failed, InstallReceiver

### Community 131 - "Meaning"
Cohesion: 0.18
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 133 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 135 - "sample_people.py"
Cohesion: 0.23
Nodes (5): games(), main(), main(), row(), seconds()

### Community 136 - "StudyScreen"
Cohesion: 0.20
Nodes (12): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), Result, StudyState (+4 more)

### Community 137 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 140 - "Measuring.kt"
Cohesion: 0.28
Nodes (12): check(), decisions(), decode(), encode(), lapses(), main(), RatedGame, report() (+4 more)

### Community 141 - "BackupFiles.kt"
Cohesion: 0.16
Nodes (5): rememberSaveEverything(), BackupException, Problem, NEWER, UNREADABLE

### Community 147 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 151 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 152 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 155 - "README.md"
Cohesion: 0.24
Nodes (5): ChessForge, The knowledge base must always fit the code, Working here, Third-party notices, What Stockfish's licence means for ChessForge

### Community 156 - "GameLayout"
Cohesion: 0.36
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 157 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 158 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 159 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 160 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 161 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 162 - "GameViewModel.kt"
Cohesion: 0.17
Nodes (4): GameScreenState, Loading, Ready, Unavailable

### Community 163 - "release.yml"
Cohesion: 0.20
Nodes (7): concurrency, defaults, run, name, permissions, contents, shell

### Community 168 - "Level"
Cohesion: 0.22
Nodes (8): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, habit(), MeasureText

### Community 170 - "Stage"
Cohesion: 0.18
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 177 - "CoachState"
Cohesion: 0.31
Nodes (5): CoachState, Failed, Hint, Silent, Thinking

### Community 183 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 189 - "TimeControl"
Cohesion: 0.33
Nodes (6): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS, TimeControl

### Community 191 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 193 - "include"
Cohesion: 0.29
Nodes (7): folders, part, task, include, fail-fast, matrix, strategy

### Community 194 - "version"
Cohesion: 0.29
Nodes (7): version, on, workflow_dispatch, description, required, type, inputs

### Community 195 - "Mood.kt"
Cohesion: 0.48
Nodes (4): aim(), fading(), hop(), wave()

### Community 196 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 197 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 198 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 203 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 204 - "ComputerStatus"
Cohesion: 0.50
Nodes (4): ComputerStatus, FAILED, IDLE, THINKING

### Community 205 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 206 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 207 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 208 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 209 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **592 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+587 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1243 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **198 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `GamePanels.kt`, `Move`, `EngineLine`, `Piece`, `AppTest`, `PracticeViewModelTest`, `UciEngine`, `assertthat`, `Charts.kt`, `ImportViewModel.kt`, `AppTest.kt`, `ChessForgeApp.kt`, `OpeningGuide`, `MoveReview`, `Reading.kt`, `LabUi`, `getvalue`, `Chessboard.kt`, `Game`, `ReviewRepository`, `Square`, `ChessForgeDatabase`, `Chessboard`, `Expressions.kt`, `PlayWindowsTest.kt`, `BoardGeometry`, `GameRecord`, `NewGameScreen.kt`, `Ambush`, `ChessForgeTheme`, `ProgressScreen.kt`, `.runTest`, `MoveTree`, `GameRepository`, `SettingsScreen.kt`, `Line`, `Phase`, `LabViewModel.kt`, `BoardMarks`, `Coach`, `CoachTest`, `NotebookRepository`, `GameEntity.kt`, `GameUiState`, `GameSession`, `Trap`, `ChessboardTest.kt`, `.ui`, `OwnOpenings`, `.parse`, `.new`, `Coaching`, `Quality`, `HomeScreen.kt`, `LibraryScreen.kt`, `GameScreen`, `LabViewModelTest`, `Composable`, `Measuring.kt`, `PersistenceTest.kt`, `findTips`, `SideChoice`?**
  _High betweenness centrality (0.130) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _592 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06699346405228758 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `Side`, `EngineLine`, `Quiet`, `Piece`, `GameActions`, `PracticeViewModelTest`, `UciEngine`, `assertthat`, `.parse`, `ImportViewModel.kt`, `AppTest.kt`, `ChessForgeApp.kt`, `OpeningGuide`, `MoveReview`, `Reading.kt`, `LabUi`, `getvalue`, `Chessboard.kt`, `Game`, `ReviewRepository`, `Square`, `EndgameViewModel`, `Chessboard`, `Ambush`, `ProgressScreen.kt`, `TwinRepository.kt`, `MoveTree`, `Line`, `Phase`, `LabViewModel.kt`, `Judge`, `BoardMarks`, `Coach`, `NotebookRepository`, `.parseUci`, `GameEntity.kt`, `GameUiState`, `GameSession`, `BoardInput`, `StudyActions`, `Trap`, `ChessboardTest.kt`, `GameViewModel`, `LabViewModel`, `OwnOpenings`, `EndgameActions`, `.new`, `Composable`, `StudyScreen`, `OwnMarks.kt`, `Measuring.kt`, `OpeningsActions`, `PuzzleScore.kt`, `PersistenceTest.kt`, `GameViewModel.kt`, `findTips`, `.lapse`, `reactionTo`, `Stage`, `StudyWindowsTest.kt`, `EndgameWindowsTest.kt`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.04649859943977591 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GamePanels.kt`, `Side`, `EngineLine`, `Piece`, `PracticeViewModelTest`, `UciEngine`, `assertthat`, `.parse`, `ImportViewModel.kt`, `AppTest.kt`, `ChessForgeApp.kt`, `OpeningGuide`, `MoveReview`, `LabUi`, `getvalue`, `Chessboard.kt`, `Outcome`, `Game`, `Square`, `Chessboard`, `Ambush`, `ChessForgeTheme`, `ProgressScreen.kt`, `MoveTree`, `GameRepository`, `SettingsScreen.kt`, `Line`, `Phase`, `LabViewModel.kt`, `Judge`, `CoachTest`, `GameEntity.kt`, `JournalEntry`, `GameUiState`, `BoardInput`, `JournalRepository`, `Trap`, `ChessboardTest.kt`, `CoachWriterTest`, `OwnOpenings`, `.parse`, `.new`, `Quality`, `RetoldTest.kt`, `LibraryScreen.kt`, `Composable`, `ReviewTest`, `StudyScreen`, `TestGames`, `findTips`, `.lapse`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Should `Side` be split into smaller, more focused modules?**
  _Cohesion score 0.04439775910364146 - nodes in this community are weakly interconnected._