# Graph Report - ChessForge (2026-12-26)

## Corpus Check
- 355 files · ~319,917 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 106 file(s) not represented in the graph (top: .xml 88, .ttf 5, .tsv 4)

## Summary
- 5788 nodes · 19044 edges · 329 communities (134 shown, 195 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 977 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b17df089`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- ProgressScreen.kt
- Components.kt
- NoActions
- EngineLine
- assertthat
- AppContainer.kt
- PracticeViewModel.kt
- MoveReview
- Game
- GameScreen.kt
- Position
- Square
- Step
- ChessForgeApp.kt
- Chessboard.kt
- Side
- Expressions.kt
- ProgressViewModel.kt
- Measure
- AppTest
- UciEngine
- Outcome
- ProgressActions
- Charts.kt
- CoachCard.kt
- Ambush
- Trap
- PlayWindowsTest.kt
- Art
- LabActions
- Lesson
- ScreensTest.kt
- Twin
- ReviewRepository
- GameRecord
- EndgameViewModel
- GameUiState
- Style
- TrainViewModel.kt
- getvalue
- Settings.kt
- Cue
- StudyKind
- Updater
- .describe
- Span
- HomeViewModel.kt
- TwinRepository.kt
- ReviewRepository.kt
- TipFinder
- BoardStyle
- Benchmarks.kt
- PieceType
- Screens
- Piece
- StudyActions
- RecordViewModel.kt
- SettingsScreen.kt
- Installer.kt
- GameScreen
- Coach
- Cause
- Quiet
- StudyViewModel.kt
- PositionTest
- StudyRepository
- ChessForgeTheme
- GameSession
- Analyst
- UpdaterTest
- CoachTest
- .parseUci
- BoardInput
- HomeScreen
- Updates.kt
- TwinLab.kt
- ColorThemesTest
- NotebookRepository
- OpeningsViewModel.kt
- Version
- JournalEntry
- GameEntity.kt
- Chessboard
- GameViewModel
- Thought
- NewGameScreen.kt
- JournalRepository
- GameSessionTest
- Rig
- GameFiles.kt
- TableArtist.kt
- RetoldTest.kt
- Strategy
- GameActions
- CoachWriterTest
- UpdatesTest.kt
- EndgameActions
- Coaching
- MainActivity.kt
- OpeningGuide
- BuildHostEngine
- Choice
- .new
- Trait
- TiltedView
- JournalTheme
- PracticeEntities.kt
- PlayerModelTest
- Count
- Reading.kt
- TeachingRepository.kt
- Mood
- Level
- TwinState
- .load
- .read
- LabViewModelTest
- HootArtist
- SectionCard
- UciMessage
- solve
- release.yml
- PiecePainter.kt
- HootAliveTest.kt
- Diary
- WindowsTest
- .parse
- BoardColors
- EndReason
- steps
- sample_people.py
- Mastery
- OwnMarks.kt
- Note
- Storage
- ImportViewModel.kt
- .`a backup brings everything to another device`
- PersistenceTest.kt
- ChessForge: assessment and plan
- MistakesActions
- UpdateJob.kt
- ReviewTest
- .game
- LookBackTest
- Measuring.kt
- BoardFactsTest
- .parse
- TwinStorageTest
- Opponent
- BundledEngineTest.kt
- .leave
- OpeningsActions
- README.md
- PuzzleScore.kt
- EndgameWindowsTest.kt
- .layout
- .read
- OpeningsTest
- StudyWindowsTest.kt
- BoardGeometry
- .`pictures of the boards`
- StorytellerTest
- .draw
- ForgeColors.kt
- .lapse
- .traits
- Mood.kt
- .write
- PerftTest
- Roadmap
- WarmUpTest
- .import
- MadeTest
- TrapsTest
- The player model
- Character
- ChessForge
- DefaultLifecycleObserver
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- AcademyTest.kt
- UpdateActions
- PrivacyTest.kt
- choices
- Persona
- Kind
- Arrival
- tools/knowledge.sh
- Question
- GameScreenState
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 286 edges
2. `Position` - 260 edges
3. `Side` - 239 edges
4. `Square` - 172 edges
5. `Game` - 141 edges
6. `Art` - 90 edges
7. `Quiet()` - 86 edges
8. `EngineLine` - 85 edges
9. `GameMode` - 85 edges
10. `MoveReview` - 81 edges

## Surprising Connections (you probably didn't know these)
- `5. Chess engine integration` --references--> `Scene`  [INFERRED]
  docs/ASSESSMENT.md → core/opponent/src/main/kotlin/com/chessforge/opponent/Trait.kt
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Repeating the measurement` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `The idea` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt

## Import Cycles
- None detected.

## Communities (329 total, 195 thin omitted)

### Community 0 - "Move"
Cohesion: 0.05
Nodes (29): Move, MoveTree, Branch, RepertoireLine, NamedOpening, OpeningNames, positionKey(), Continuation (+21 more)

### Community 2 - "Components.kt"
Cohesion: 0.05
Nodes (45): draggable(), GameCard(), LibraryScreen(), outcomeArt(), Fallen(), GameOver(), Numbers(), resultArt() (+37 more)

### Community 3 - "NoActions"
Cohesion: 0.03
Nodes (5): GameActions, Tip, Advise, AmbushCardTest, NoActions

### Community 4 - "EngineLine"
Cohesion: 0.05
Nodes (24): WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength (+16 more)

### Community 5 - "assertthat"
Cohesion: 0.05
Nodes (10): Evaluated, BackupContents, JournalTest, NotebookTest, StudyStorageTest, TeachingStorageTest, Score, Centipawns (+2 more)

### Community 6 - "AppContainer.kt"
Cohesion: 0.05
Nodes (13): BackupException, Problem, NEWER, UNREADABLE, ComputerOpponent, Endgame, Goal, DRAW (+5 more)

### Community 7 - "PracticeViewModel.kt"
Cohesion: 0.05
Nodes (23): buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState (+15 more)

### Community 8 - "MoveReview"
Cohesion: 0.08
Nodes (7): MoveReview, BoardMarks, CoachWriter, Remark, Puns, TalkWriter, TalkWriterTest

### Community 9 - "Game"
Cohesion: 0.06
Nodes (32): captureBefore(), ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5 (+24 more)

### Community 10 - "GameScreen.kt"
Cohesion: 0.06
Nodes (29): EditorScreen(), Palette(), PaletteTile(), item(), buttons(), cardContent(), EndgameScreen(), goalText() (+21 more)

### Community 11 - "Position"
Cohesion: 0.06
Nodes (13): captured(), Exchange, Structure, IllegalMoveException, Position, TerminalState, Checkmate, InsufficientMaterial (+5 more)

### Community 12 - "Square"
Cohesion: 0.08
Nodes (49): Advice, Alternative, Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK (+41 more)

### Community 13 - "Step"
Cohesion: 0.06
Nodes (37): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+29 more)

### Community 14 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (29): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+21 more)

### Community 15 - "Chessboard.kt"
Cohesion: 0.04
Nodes (8): GameDrop(), mayBeGames(), toIntent(), Motion, rememberMotion(), Hoot(), isTested(), towards()

### Community 16 - "Side"
Cohesion: 0.06
Nodes (16): Standing, material(), findTips(), StrategyTest, CastlingRights, Fen, FenException, Side (+8 more)

### Community 17 - "Expressions.kt"
Cohesion: 0.08
Nodes (11): hintActs(), isCastling(), plain(), Reaction, reactionTo(), reviewActs(), toOwnMove(), toTheirMove() (+3 more)

### Community 18 - "ProgressViewModel.kt"
Cohesion: 0.07
Nodes (30): improve(), Ability, CALCULATION, DECISIONS, DEFENCE, ENDGAMES, OPENINGS, PATTERNS (+22 more)

### Community 19 - "Measure"
Cohesion: 0.07
Nodes (36): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+28 more)

### Community 21 - "UciEngine"
Cohesion: 0.10
Nodes (9): UciEngine, StockfishIntegrationTest, UciEngineTest, EngineTransport, Launcher, ScriptedEngine, main(), playGame() (+1 more)

### Community 22 - "Outcome"
Cohesion: 0.09
Nodes (18): PracticeRepository, Attempt, Exercise, Outcome, ALONE, SHOWN, WITH_HELP, Progress (+10 more)

### Community 23 - "ProgressActions"
Cohesion: 0.09
Nodes (23): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+15 more)

### Community 24 - "Charts.kt"
Cohesion: 0.06
Nodes (10): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+2 more)

### Community 25 - "CoachCard.kt"
Cohesion: 0.08
Nodes (16): KnowledgeCard(), Confetti(), isCalm(), Paper, ProgressLine(), rememberSpeech(), Speech, SpokenText() (+8 more)

### Community 27 - "Ambush"
Cohesion: 0.07
Nodes (8): Ambush, Ambushes, Entry, readFile(), AmbushTest, EndgamesTest, openingOf(), StyledCharacterTest

### Community 28 - "Trap"
Cohesion: 0.09
Nodes (21): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+13 more)

### Community 29 - "PlayWindowsTest.kt"
Cohesion: 0.08
Nodes (12): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS, TimeControl, PlayWindowsTest, WindowsGameTest (+4 more)

### Community 30 - "Art"
Cohesion: 0.04
Nodes (47): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+39 more)

### Community 31 - "LabActions"
Cohesion: 0.07
Nodes (6): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), NoActions

### Community 32 - "Lesson"
Cohesion: 0.10
Nodes (22): AcademyActions, Course, Lesson, dueLessons(), NextLesson, nextLesson(), CatchUp, Continue (+14 more)

### Community 33 - "ScreensTest.kt"
Cohesion: 0.06
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 34 - "Twin"
Cohesion: 0.12
Nodes (16): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+8 more)

### Community 35 - "ReviewRepository"
Cohesion: 0.11
Nodes (5): ExampleRow, ReviewDao, Example, readable(), ReviewRepository

### Community 36 - "GameRecord"
Cohesion: 0.14
Nodes (4): decodeLines(), encodeLines(), ReviewStorageTest, GameRecord

### Community 37 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 38 - "GameUiState"
Cohesion: 0.12
Nodes (29): CoachState, Failed, Silent, Thinking, Warning, GameReview, ambushContent(), aside() (+21 more)

### Community 39 - "Style"
Cohesion: 0.10
Nodes (26): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+18 more)

### Community 40 - "TrainViewModel.kt"
Cohesion: 0.10
Nodes (23): Problems, depth(), Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY (+15 more)

### Community 42 - "Settings.kt"
Cohesion: 0.06
Nodes (20): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+12 more)

### Community 43 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 44 - "StudyKind"
Cohesion: 0.08
Nodes (23): TrainActions, StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON (+15 more)

### Community 45 - "Updater"
Cohesion: 0.11
Nodes (14): ChessForgeApplication, TestApplication, UpdaterOwner, Release, ReleaseFeed, Updater, UpdateState, Available (+6 more)

### Community 46 - ".describe"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 47 - "Span"
Cohesion: 0.10
Nodes (20): RecordActions, Rating, Span, MONTH, WEEK, Back(), Compared(), Months() (+12 more)

### Community 48 - "HomeViewModel.kt"
Cohesion: 0.09
Nodes (12): GameRepository, GameSummary, played(), startOfDay(), LibraryState, Loading, Ready, LibraryViewModel (+4 more)

### Community 49 - "TwinRepository.kt"
Cohesion: 0.11
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 50 - "ReviewRepository.kt"
Cohesion: 0.09
Nodes (17): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, FindingEntity, HintEntity (+9 more)

### Community 51 - "TipFinder"
Cohesion: 0.11
Nodes (6): findLapse(), Lapse, LapseFinder, TipFinder, WarmUp, lineOf()

### Community 52 - "BoardStyle"
Cohesion: 0.08
Nodes (30): palette(), toBoardStyle(), toColorTheme(), toDetail(), toMoveNotation(), toPieceSet(), BoardPalette, BoardStyle (+22 more)

### Community 53 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 54 - "PieceType"
Cohesion: 0.09
Nodes (32): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+24 more)

### Community 55 - "Screens"
Cohesion: 0.11
Nodes (17): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+9 more)

### Community 56 - "Piece"
Cohesion: 0.08
Nodes (20): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+12 more)

### Community 57 - "StudyActions"
Cohesion: 0.09
Nodes (8): buttons(), helpLabel(), marks(), StudyActions, StudyHeader(), studyName(), StudyScreen(), NoActions

### Community 58 - "RecordViewModel.kt"
Cohesion: 0.10
Nodes (6): diary(), Knowledge, MonthPoint, RecordViewModel, Everything, RecordTest

### Community 59 - "SettingsScreen.kt"
Cohesion: 0.16
Nodes (19): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+11 more)

### Community 60 - "Installer.kt"
Cohesion: 0.08
Nodes (13): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+5 more)

### Community 61 - "GameScreen"
Cohesion: 0.18
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 62 - "Coach"
Cohesion: 0.12
Nodes (4): Coach, Log, Hint, Talk

### Community 63 - "Cause"
Cohesion: 0.08
Nodes (25): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+17 more)

### Community 64 - "Quiet"
Cohesion: 0.16
Nodes (24): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), color(), ContinuationRow(), EnginePanel() (+16 more)

### Community 65 - "StudyViewModel.kt"
Cohesion: 0.09
Nodes (20): Sight, Blind, Open, Still, Vision, VisionTask, begin(), Page (+12 more)

### Community 67 - "StudyRepository"
Cohesion: 0.16
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 69 - "GameSession"
Cohesion: 0.14
Nodes (8): ComputerStatus, FAILED, IDLE, THINKING, GameSession, GameStore, SessionState, Turn

### Community 70 - "Analyst"
Cohesion: 0.12
Nodes (8): Analyst, Key, Effort, LIVE, REVIEW, THREAT, TeacherTest, Memory

### Community 72 - "CoachTest"
Cohesion: 0.22
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 73 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 75 - "HomeScreen"
Cohesion: 0.17
Nodes (14): NewTwoPlayerGameRoute, PracticeRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+6 more)

### Community 76 - "Updates.kt"
Cohesion: 0.11
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 77 - "TwinLab.kt"
Cohesion: 0.15
Nodes (14): EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, check(), look(), main(), readSamples() (+6 more)

### Community 79 - "NotebookRepository"
Cohesion: 0.18
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 80 - "OpeningsViewModel.kt"
Cohesion: 0.13
Nodes (11): Studied, KeptLine, OpeningsUi, OpeningsViewModel, AmbushesScreen(), AmbushUi, art(), EndgamesScreen() (+3 more)

### Community 81 - "Version"
Cohesion: 0.13
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 82 - "JournalEntry"
Cohesion: 0.14
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 83 - "GameEntity.kt"
Cohesion: 0.14
Nodes (8): GameDao, GameEntity, mode(), result(), toEntity(), toRecord(), toSummary(), words()

### Community 84 - "Chessboard"
Cohesion: 0.14
Nodes (6): arrow(), BoardArtist, rememberBoardArtist(), BoardDiagram(), boardView(), Chessboard()

### Community 85 - "GameViewModel"
Cohesion: 0.10
Nodes (3): GameViewModel, CoachLog, Viewing

### Community 86 - "Thought"
Cohesion: 0.17
Nodes (13): Teacher, Thought, Moment, Nudge, OnYourOwn, Opening, Slip, Sound (+5 more)

### Community 87 - "NewGameScreen.kt"
Cohesion: 0.20
Nodes (15): PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), Choices(), CoachingChoice(), NameField() (+7 more)

### Community 88 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 92 - "TableArtist.kt"
Cohesion: 0.13
Nodes (3): rememberTableArtist(), TableArtist, Standing

### Community 93 - "RetoldTest.kt"
Cohesion: 0.15
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 94 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 95 - "GameActions"
Cohesion: 0.17
Nodes (20): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), MoveCell(), MoveRow() (+12 more)

### Community 98 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 99 - "Coaching"
Cohesion: 0.15
Nodes (17): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, notice(), coachingText() (+9 more)

### Community 101 - "OpeningGuide"
Cohesion: 0.13
Nodes (6): Memory, Fresh, LessonMove, LessonOver, Offer, OpeningGuide

### Community 103 - "Choice"
Cohesion: 0.13
Nodes (12): Phase, ENDGAME, MIDDLEGAME, OPENING, Habits, Situation, EXCHANGE, PHASE (+4 more)

### Community 104 - ".new"
Cohesion: 0.28
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 105 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 106 - "TiltedView"
Cohesion: 0.22
Nodes (3): BoardView, FlatView, TiltedView

### Community 107 - "JournalTheme"
Cohesion: 0.11
Nodes (3): JournalActions, JournalTheme, JournalThemesTest

### Community 108 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 110 - "Count"
Cohesion: 0.21
Nodes (11): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+3 more)

### Community 111 - "Reading.kt"
Cohesion: 0.21
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 112 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 113 - "Mood"
Cohesion: 0.10
Nodes (21): resultActs(), Mood, ALERT, ASLEEP, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+13 more)

### Community 114 - "Level"
Cohesion: 0.13
Nodes (11): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Norm (+3 more)

### Community 119 - "HootArtist"
Cohesion: 0.21
Nodes (3): scale(), HootArtist, Pose

### Community 120 - "SectionCard"
Cohesion: 0.19
Nodes (7): permissionScreen(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateSettings(), SectionCard()

### Community 121 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 122 - "solve"
Cohesion: 0.29
Nodes (18): StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`() (+10 more)

### Community 123 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 124 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 126 - "Diary"
Cohesion: 0.18
Nodes (4): change(), Diary, LookBack, Stretch

### Community 129 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 130 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 131 - "steps"
Cohesion: 0.12
Nodes (17): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+9 more)

### Community 132 - "sample_people.py"
Cohesion: 0.24
Nodes (5): games(), main(), main(), row(), seconds()

### Community 133 - "Mastery"
Cohesion: 0.20
Nodes (8): Mastery, LEARNING, MASTERED, NEW, RELIABLE, Entry, MistakesUi, MistakesViewModel

### Community 135 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 137 - "ImportViewModel.kt"
Cohesion: 0.28
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 139 - "PersistenceTest.kt"
Cohesion: 0.29
Nodes (9): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), PersistenceTest, played(), repository(), `summaries list the latest game first without replaying it`() (+1 more)

### Community 140 - "ChessForge: assessment and plan"
Cohesion: 0.13
Nodes (15): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 6. AI coaching architecture, 7. Player data model, 8. Responsive design (+7 more)

### Community 144 - ".game"
Cohesion: 0.26
Nodes (3): PgnReader, Node, Reader

### Community 146 - "Measuring.kt"
Cohesion: 0.27
Nodes (11): check(), decisions(), decode(), encode(), lapses(), main(), RatedGame, report() (+3 more)

### Community 150 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 151 - "BundledEngineTest.kt"
Cohesion: 0.26
Nodes (3): BundledEngineTest, EngineSettings, BundledStockfish

### Community 154 - "README.md"
Cohesion: 0.24
Nodes (5): ChessForge, The knowledge base must always fit the code, Working here, Third-party notices, What Stockfish's licence means for ChessForge

### Community 155 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 168 - "Mood.kt"
Cohesion: 0.29
Nodes (4): aim(), fading(), hop(), wave()

### Community 171 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 176 - "The player model"
Cohesion: 0.25
Nodes (8): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, What is counted, What is usual, What to keep in mind

### Community 178 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 179 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 182 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 183 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 184 - "AcademyTest.kt"
Cohesion: 0.53
Nodes (3): `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`()

### Community 190 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 191 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 192 - "tools/knowledge.sh"
Cohesion: 0.70
Nodes (3): draw(), graphify(), knowledge.sh script

### Community 193 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 194 - "GameScreenState"
Cohesion: 0.50
Nodes (4): GameScreenState, Loading, Ready, Unavailable

### Community 195 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **542 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+537 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1144 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **195 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `Move`, `ProgressScreen.kt`, `Components.kt`, `EngineLine`, `assertthat`, `AppContainer.kt`, `PracticeViewModel.kt`, `MoveReview`, `Game`, `GameScreen.kt`, `Position`, `Square`, `Step`, `ChessForgeApp.kt`, `Chessboard.kt`, `Expressions.kt`, `UciEngine`, `Charts.kt`, `AppTest.kt`, `Ambush`, `Trap`, `PlayWindowsTest.kt`, `LabActions`, `ScreensTest.kt`, `GameUiState`, `getvalue`, `ReviewRepository.kt`, `TipFinder`, `PieceType`, `Piece`, `SettingsScreen.kt`, `GameScreen`, `Coach`, `Quiet`, `StudyViewModel.kt`, `ChessForgeTheme`, `GameSession`, `Analyst`, `CoachTest`, `BoardInput`, `TwinLab.kt`, `NotebookRepository`, `OpeningsViewModel.kt`, `GameEntity.kt`, `Chessboard`, `Thought`, `NewGameScreen.kt`, `GameSessionTest`, `GameFiles.kt`, `GameActions`, `Coaching`, `OpeningGuide`, `BuildHostEngine`, `.new`, `TiltedView`, `Reading.kt`, `Mood`, `.read`, `LabViewModelTest`, `EndReason`, `ImportViewModel.kt`, `PersistenceTest.kt`, `Measuring.kt`, `BoardGeometry`, `.import`, `choices`?**
  _High betweenness centrality (0.125) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _542 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.046981168705105804 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `ProgressScreen.kt`, `NoActions`, `EngineLine`, `assertthat`, `AppContainer.kt`, `PracticeViewModel.kt`, `MoveReview`, `Game`, `GameScreen.kt`, `Position`, `Square`, `Step`, `ChessForgeApp.kt`, `Chessboard.kt`, `Side`, `AppTest.kt`, `Ambush`, `Trap`, `LabActions`, `Twin`, `GameRecord`, `EndgameViewModel`, `GameUiState`, `getvalue`, `TwinRepository.kt`, `ReviewRepository.kt`, `TipFinder`, `PieceType`, `Piece`, `StudyActions`, `Coach`, `Quiet`, `StudyViewModel.kt`, `GameSession`, `Analyst`, `.parseUci`, `BoardInput`, `TwinLab.kt`, `NotebookRepository`, `GameEntity.kt`, `Chessboard`, `GameViewModel`, `NewGameScreen.kt`, `EndgameActions`, `OpeningGuide`, `Choice`, `.new`, `Reading.kt`, `OwnMarks.kt`, `ImportViewModel.kt`, `PersistenceTest.kt`, `.game`, `Measuring.kt`, `BundledEngineTest.kt`, `OpeningsActions`, `PuzzleScore.kt`, `EndgameWindowsTest.kt`, `StudyWindowsTest.kt`, `.write`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Should `ProgressScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08247422680412371 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `Move`, `ProgressScreen.kt`, `EngineLine`, `assertthat`, `AppContainer.kt`, `PracticeViewModel.kt`, `MoveReview`, `Game`, `GameScreen.kt`, `Square`, `Step`, `ChessForgeApp.kt`, `Chessboard.kt`, `Side`, `Expressions.kt`, `UciEngine`, `Outcome`, `AppTest.kt`, `Ambush`, `Trap`, `ScreensTest.kt`, `GameRecord`, `GameUiState`, `getvalue`, `HomeViewModel.kt`, `TipFinder`, `PieceType`, `Screens`, `Piece`, `SettingsScreen.kt`, `Quiet`, `StudyViewModel.kt`, `ChessForgeTheme`, `Analyst`, `CoachTest`, `BoardInput`, `TwinLab.kt`, `JournalEntry`, `Chessboard`, `JournalRepository`, `RetoldTest.kt`, `CoachWriterTest`, `OpeningGuide`, `Choice`, `.new`, `UciMessage`, `.parse`, `ImportViewModel.kt`, `ReviewTest`, `.game`, `BundledEngineTest.kt`, `.write`, `TrapsTest`?**
  _High betweenness centrality (0.097) - this node is a cross-community bridge._
- **Should `Components.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.04956140350877193 - nodes in this community are weakly interconnected._