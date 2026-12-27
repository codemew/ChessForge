# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 374 files · ~333,267 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 107 file(s) not represented in the graph (top: .xml 89, .ttf 5, .tsv 4)

## Summary
- 6112 nodes · 20050 edges · 354 communities (151 shown, 203 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1056 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4b0d516f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- Game
- GamePanels.kt
- Charts.kt
- Quiet
- AppTest
- StudyViewModelTest.kt
- LabViewModel.kt
- UciEngine
- GameActions
- PracticeViewModelTest
- Chessboard.kt
- .parse
- ComputerLevel
- assertthat
- ProgressScreen.kt
- Outcome
- ProgressActions
- ImportViewModel.kt
- ChessForgeApp.kt
- ProgressViewModel.kt
- HomeViewModel.kt
- Measure
- Reading.kt
- ReviewRepository
- Trap
- RecordViewModel.kt
- LabActions
- Art
- .pieceAt
- Storage
- BoardStyle
- EndgameViewModel
- Cue
- Expressions.kt
- JournalEntry
- Lesson
- SettingsScreen.kt
- PlayWindowsTest.kt
- GameRecord
- TwinRepository.kt
- Piece
- TrainViewModel.kt
- Ability
- StyledCharacterTest
- RecordActions
- ScreensTest.kt
- Line
- .runTest
- CoachWriter
- Strategy
- .name
- Square
- .search
- Updater
- Settings.kt
- ChessForgeTheme
- Deed
- PositionTest
- RecordViewModel
- Coach
- CoachTest
- StudyRepository
- Panels.kt
- .parseUci
- GameEntity.kt
- UpdaterTest
- LabViewModelTest
- HootArtist
- AppContainer.kt
- Cause
- MainActivity.kt
- GameUiState
- Rig
- AppTest.kt
- HomeScreen
- ColorThemesTest
- GameSession
- CoachWriter.kt
- NotebookRepository
- Screens
- TiltedView
- BoardInput
- JournalRepository
- map
- GameViewModel
- .ui
- NewGameScreen.kt
- RetoldTest.kt
- CoachWriterTest
- Mood
- RecordScreen.kt
- EndgameActions
- .parse
- PracticeEntities.kt
- .new
- StudyActions
- UpdatesTest.kt
- Coaching
- Advice
- UciEngineTest
- Trait
- CoachPanel.kt
- Version
- PlayerModelTest
- LibraryScreen.kt
- README.md
- sample_people.py
- ReviewEntities.kt
- TeachingRepository.kt
- GameScreen
- PiecePainter.kt
- Benchmarks.kt
- Level
- Quality
- steps
- TwinState
- Count
- UpdateProblem
- knowledge.yml
- release.yml
- Phrasebook
- .`a backup brings everything to another device`
- HootAliveTest.kt
- UciMessage
- steps
- WindowsTest
- Journey.kt
- Installer.kt
- Meaning
- .of
- ReviewTest
- BoardColors
- Company.kt
- Updater.kt
- GameReview
- MoveReview
- solve
- OwnMarks.kt
- BoardMarks
- Chessboard
- Note
- NewGameTest.kt
- TipFinder
- Look
- Measuring.kt
- StudyScreen
- TalkWriterTest
- BackupFiles.kt
- .leave
- TestGames
- MistakesActions
- Updates.kt
- UpdateJob.kt
- BoardFactsTest
- StudyKind
- checks.yml
- OpeningsActions
- .parse
- TwinStorageTest
- ProfileTest
- Opponent
- steps
- GameLayout
- PuzzleScore.kt
- row
- Haul
- PersistenceTest.kt
- Studied
- ChessForge: assessment and plan
- GameViewModel.kt
- Stage
- .layout
- findTips
- .lapse
- OpeningsTest
- StudyWindowsTest.kt
- .game
- EndgameWindowsTest.kt
- StorytellerTest
- .draw
- CoachState
- Problems
- nextLesson
- PerftTest
- .tasks
- .traits
- TiltedBoardTest
- .of
- WarmUpTest
- AppColors
- Mark
- Hinges.kt
- TimeControl
- CoachLog
- Character
- TaskTextTest.kt
- include
- ChessForge
- hooks/knowledge.sh
- JournalThemesTest
- UpdateActions
- PrivacyTest.kt
- Persona
- Kind
- Arrival
- Temper
- ComputerStatus
- Goal
- Question
- AmbushStage
- SideChoice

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

## Communities (354 total, 203 thin omitted)

### Community 0 - "Move"
Cohesion: 0.03
Nodes (72): Exchange, CastlingRights, IllegalMoveException, Move, MoveTree, PieceType, BISHOP, KING (+64 more)

### Community 1 - "Game"
Cohesion: 0.04
Nodes (36): WinChance, captured(), ChessEngine, EngineException, EngineLine, EngineStrength, Full, Limited (+28 more)

### Community 2 - "GamePanels.kt"
Cohesion: 0.05
Nodes (25): EditorScreen(), Palette(), PaletteTile(), LabDialog, COMMENT, SAVE, item(), EntryCard() (+17 more)

### Community 3 - "Charts.kt"
Cohesion: 0.03
Nodes (16): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+8 more)

### Community 4 - "Quiet"
Cohesion: 0.06
Nodes (42): TrainActions, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Fallen(), GameOver() (+34 more)

### Community 5 - "AppTest"
Cohesion: 0.07
Nodes (4): GameFiles, AppTest, BuildHostEngine, FetchNetwork

### Community 6 - "StudyViewModelTest.kt"
Cohesion: 0.05
Nodes (10): BackupContents, JournalTest, NotebookTest, StudyStorageTest, TeachingStorageTest, runOut(), Topic, setUp() (+2 more)

### Community 7 - "LabViewModel.kt"
Cohesion: 0.05
Nodes (27): RepertoireLine, NamedOpening, OpeningNames, positionKey(), Continuation, OpeningTree, NamedVariation, Variations (+19 more)

### Community 8 - "UciEngine"
Cohesion: 0.05
Nodes (27): BundledEngineTest, TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings (+19 more)

### Community 9 - "GameActions"
Cohesion: 0.04
Nodes (4): GameActions, handleShortcut(), GameActions, NoActions

### Community 10 - "PracticeViewModelTest"
Cohesion: 0.05
Nodes (22): buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState (+14 more)

### Community 11 - "Chessboard.kt"
Cohesion: 0.04
Nodes (15): Gaze, Hoot(), isTested(), towards(), rememberSpeech(), Speech, SpokenText(), Aside() (+7 more)

### Community 12 - ".parse"
Cohesion: 0.07
Nodes (24): main(), Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY (+16 more)

### Community 13 - "ComputerLevel"
Cohesion: 0.05
Nodes (40): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+32 more)

### Community 14 - "assertthat"
Cohesion: 0.06
Nodes (11): Random, Phase, ENDGAME, MIDDLEGAME, OPENING, Evaluated, Fen, San (+3 more)

### Community 15 - "ProgressScreen.kt"
Cohesion: 0.08
Nodes (5): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest

### Community 16 - "Outcome"
Cohesion: 0.08
Nodes (23): PracticeRepository, Attempt, Exercise, Mastery, LEARNING, MASTERED, NEW, RELIABLE (+15 more)

### Community 17 - "ProgressActions"
Cohesion: 0.07
Nodes (25): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+17 more)

### Community 18 - "ImportViewModel.kt"
Cohesion: 0.08
Nodes (11): Pgn, Branch, PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest (+3 more)

### Community 19 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (29): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+21 more)

### Community 20 - "ProgressViewModel.kt"
Cohesion: 0.07
Nodes (29): Academy, Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING (+21 more)

### Community 21 - "HomeViewModel.kt"
Cohesion: 0.07
Nodes (18): Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), KeptLine, OpeningsUi (+10 more)

### Community 22 - "Measure"
Cohesion: 0.07
Nodes (36): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+28 more)

### Community 23 - "Reading.kt"
Cohesion: 0.08
Nodes (28): Capture, isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing() (+20 more)

### Community 24 - "ReviewRepository"
Cohesion: 0.09
Nodes (11): ExampleRow, ReviewDao, StoppedRow, decodeLines(), Example, movesText(), readable(), ReviewRepository (+3 more)

### Community 25 - "Trap"
Cohesion: 0.09
Nodes (17): captureBefore(), Memory, Fresh, Teacher, LessonMove, OnYourOwn, Opening, readBlocks() (+9 more)

### Community 26 - "RecordViewModel.kt"
Cohesion: 0.09
Nodes (12): change(), depth(), Diary, LookBack, Span, MONTH, WEEK, Stretch (+4 more)

### Community 27 - "LabActions"
Cohesion: 0.07
Nodes (6): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), NoActions

### Community 28 - "Art"
Cohesion: 0.04
Nodes (48): View, FRIENDS, OPPONENTS, TODAY, Step(), Art, BACK, BOOKS (+40 more)

### Community 29 - ".pieceAt"
Cohesion: 0.09
Nodes (6): Witness, findLapse(), LapseFinder, Structure, WarmUp, Scene

### Community 30 - "Storage"
Cohesion: 0.07
Nodes (5): ChessForgeDatabase, GameDao, GameRepository, played(), Storage

### Community 31 - "BoardStyle"
Cohesion: 0.07
Nodes (33): Notation, FIGURINES, LETTERS, palette(), toBoardStyle(), toColorTheme(), toDetail(), toMoveNotation() (+25 more)

### Community 32 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 33 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 34 - "Expressions.kt"
Cohesion: 0.09
Nodes (11): hintActs(), opening(), resultActs(), reviewActs(), toOwnMove(), toTheirMove(), whileWaiting(), react() (+3 more)

### Community 35 - "JournalEntry"
Cohesion: 0.08
Nodes (14): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+6 more)

### Community 36 - "Lesson"
Cohesion: 0.11
Nodes (21): AcademyActions, Course, Lesson, readCourse(), NextLesson, CatchUp, Continue, Helps (+13 more)

### Community 37 - "SettingsScreen.kt"
Cohesion: 0.13
Nodes (21): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+13 more)

### Community 38 - "PlayWindowsTest.kt"
Cohesion: 0.12
Nodes (6): PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 39 - "GameRecord"
Cohesion: 0.15
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 40 - "TwinRepository.kt"
Cohesion: 0.12
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 41 - "Piece"
Cohesion: 0.08
Nodes (22): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+14 more)

### Community 42 - "TrainViewModel.kt"
Cohesion: 0.12
Nodes (18): Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY, GUESSING, Judgement (+10 more)

### Community 43 - "Ability"
Cohesion: 0.10
Nodes (23): Ability, CALCULATION, DECISIONS, DEFENCE, ENDGAMES, OPENINGS, PATTERNS, PAWNS (+15 more)

### Community 44 - "StyledCharacterTest"
Cohesion: 0.11
Nodes (4): Ambushes, Entry, AmbushTest, StyledCharacterTest

### Community 45 - "RecordActions"
Cohesion: 0.12
Nodes (17): RecordActions, Rating, Back(), Compared(), Months(), more(), RatingDialog(), Ratings() (+9 more)

### Community 46 - "ScreensTest.kt"
Cohesion: 0.08
Nodes (5): ScreensTest, ThemeMode, DARK, LIGHT, SYSTEM

### Community 47 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 48 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 50 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 51 - ".name"
Cohesion: 0.08
Nodes (8): PonderTest, Counting, Indifferent, Counter, FakeEngine, FakeEngine, MateEngine, FakeEngine

### Community 52 - "Square"
Cohesion: 0.13
Nodes (4): Square, arrow(), BoardArtist, BoardGeometry

### Community 53 - ".search"
Cohesion: 0.11
Nodes (4): EndgamesTest, Judge, RepertoireTest, TrapsTest

### Community 54 - "Updater"
Cohesion: 0.15
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 55 - "Settings.kt"
Cohesion: 0.08
Nodes (13): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, PieceStyle, CLASSIC (+5 more)

### Community 57 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 59 - "RecordViewModel"
Cohesion: 0.11
Nodes (4): readFile(), RecordViewModel, Everything, RecordTest

### Community 60 - "Coach"
Cohesion: 0.12
Nodes (5): Coach, ComputerOpponent, Log, Talk, Warning

### Community 61 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 62 - "StudyRepository"
Cohesion: 0.16
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 63 - "Panels.kt"
Cohesion: 0.16
Nodes (22): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+14 more)

### Community 64 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 65 - "GameEntity.kt"
Cohesion: 0.09
Nodes (24): mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary(), words() (+16 more)

### Community 68 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 69 - "AppContainer.kt"
Cohesion: 0.12
Nodes (8): Threat, Analyst, Key, Effort, LIVE, REVIEW, THREAT, open()

### Community 70 - "Cause"
Cohesion: 0.09
Nodes (24): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+16 more)

### Community 72 - "GameUiState"
Cohesion: 0.19
Nodes (21): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), GameHeader(), MoveCell() (+13 more)

### Community 75 - "HomeScreen"
Cohesion: 0.17
Nodes (14): NewTwoPlayerGameRoute, PracticeRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+6 more)

### Community 77 - "GameSession"
Cohesion: 0.17
Nodes (5): DrawOffer, GameSession, GameStore, SessionState, Turn

### Community 78 - "CoachWriter.kt"
Cohesion: 0.07
Nodes (20): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+12 more)

### Community 79 - "NotebookRepository"
Cohesion: 0.18
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 80 - "Screens"
Cohesion: 0.18
Nodes (14): AppContainer, Past, actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+6 more)

### Community 81 - "TiltedView"
Cohesion: 0.18
Nodes (4): BoardView, FlatView, TiltedView, boardView()

### Community 83 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 84 - "map"
Cohesion: 0.12
Nodes (8): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, UpdaterOwner

### Community 88 - "NewGameScreen.kt"
Cohesion: 0.22
Nodes (15): Found(), ImportScreen(), problem(), WhoAreYou(), Choices(), ClockChoice(), CoachingChoice(), NameField() (+7 more)

### Community 89 - "RetoldTest.kt"
Cohesion: 0.15
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 91 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 92 - "RecordScreen.kt"
Cohesion: 0.17
Nodes (7): EntryCard(), EntryScreen(), JournalActions, JournalScreen(), Page(), Themes(), BoardDiagram()

### Community 93 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 95 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 96 - ".new"
Cohesion: 0.26
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 99 - "Coaching"
Cohesion: 0.15
Nodes (18): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, drawOffer(), notice() (+10 more)

### Community 100 - "Advice"
Cohesion: 0.17
Nodes (14): Advice, Thought, BeenHere, LessonOver, Moment, Nudge, Offer, Slip (+6 more)

### Community 101 - "UciEngineTest"
Cohesion: 0.22
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 102 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 103 - "CoachPanel.kt"
Cohesion: 0.24
Nodes (18): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+10 more)

### Community 104 - "Version"
Cohesion: 0.16
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 106 - "LibraryScreen.kt"
Cohesion: 0.17
Nodes (7): GameSummary, draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished()

### Community 107 - "README.md"
Cohesion: 0.12
Nodes (14): ChessForge, The knowledge base must always fit the code, Working here, Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built) (+6 more)

### Community 108 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 109 - "ReviewEntities.kt"
Cohesion: 0.23
Nodes (7): GameEntity, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, WarningEntity, toEntity()

### Community 110 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 111 - "GameScreen"
Cohesion: 0.30
Nodes (4): GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 112 - "PiecePainter.kt"
Cohesion: 0.15
Nodes (4): rememberBoardArtist(), CarvedPieces, PieceDrawings, piecePainter()

### Community 113 - "Benchmarks.kt"
Cohesion: 0.15
Nodes (4): Benchmarks, Numbers, On real devices, Things to try

### Community 114 - "Level"
Cohesion: 0.13
Nodes (11): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Norm (+3 more)

### Community 115 - "Quality"
Cohesion: 0.14
Nodes (18): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, material(), isThirdInARow() (+10 more)

### Community 116 - "steps"
Cohesion: 0.12
Nodes (20): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+12 more)

### Community 118 - "Count"
Cohesion: 0.24
Nodes (11): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+3 more)

### Community 119 - "UpdateProblem"
Cohesion: 0.15
Nodes (9): AndroidInstaller, Installer, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED (+1 more)

### Community 120 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 121 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 122 - "Phrasebook"
Cohesion: 0.18
Nodes (6): 6. AI coaching architecture, Built, Prepared: language-model text, Phrasebook, Deck, PhrasebookTest

### Community 125 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 126 - "steps"
Cohesion: 0.11
Nodes (18): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+10 more)

### Community 128 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 129 - "Installer.kt"
Cohesion: 0.15
Nodes (5): InstallAnswer, Confirm, Declined, Failed, InstallReceiver

### Community 130 - "Meaning"
Cohesion: 0.18
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 131 - ".of"
Cohesion: 0.20
Nodes (15): isOpenFile(), isPassedPawn(), MoveFact, ActivatesKing, Attacks, Castles, Develops, GivesCheck (+7 more)

### Community 133 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 134 - "Company.kt"
Cohesion: 0.25
Nodes (4): Company(), reactionTo(), CompanyTest, asideContent()

### Community 136 - "GameReview"
Cohesion: 0.17
Nodes (6): GameReview, overviewActs(), Work, Failed, None, Running

### Community 138 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 140 - "BoardMarks"
Cohesion: 0.40
Nodes (3): BoardMarks, Remark, TalkWriter

### Community 141 - "Chessboard"
Cohesion: 0.23
Nodes (3): Chessboard(), TableArtist, Standing

### Community 142 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 145 - "Look"
Cohesion: 0.13
Nodes (15): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+7 more)

### Community 146 - "Measuring.kt"
Cohesion: 0.28
Nodes (12): check(), decisions(), decode(), encode(), lapses(), main(), RatedGame, report() (+4 more)

### Community 147 - "StudyScreen"
Cohesion: 0.22
Nodes (12): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), Result, StudyState (+4 more)

### Community 149 - "BackupFiles.kt"
Cohesion: 0.16
Nodes (5): rememberSaveEverything(), BackupException, Problem, NEWER, UNREADABLE

### Community 156 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 157 - "checks.yml"
Cohesion: 0.14
Nodes (13): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+5 more)

### Community 158 - "OpeningsActions"
Cohesion: 0.22
Nodes (3): LabRoute, OpeningsActions, OpeningsActions

### Community 162 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 163 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 164 - "GameLayout"
Cohesion: 0.36
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 165 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 166 - "row"
Cohesion: 0.29
Nodes (5): colors(), ColorThemeSample(), forge(), Tint, turned()

### Community 167 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 168 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 169 - "Studied"
Cohesion: 0.33
Nodes (8): Studied, AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage(), status()

### Community 170 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 171 - "GameViewModel.kt"
Cohesion: 0.17
Nodes (4): GameScreenState, Loading, Ready, Unavailable

### Community 172 - "Stage"
Cohesion: 0.17
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 182 - "CoachState"
Cohesion: 0.31
Nodes (5): CoachState, Failed, Hint, Silent, Thinking

### Community 191 - "AppColors"
Cohesion: 0.25
Nodes (8): AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET, WALNUT

### Community 192 - "Mark"
Cohesion: 0.25
Nodes (5): Mark, DANGER, FOCUS, GOOD, OWN

### Community 195 - "TimeControl"
Cohesion: 0.33
Nodes (6): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS, TimeControl

### Community 197 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 199 - "include"
Cohesion: 0.29
Nodes (7): folders, part, task, include, fail-fast, matrix, strategy

### Community 200 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 201 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 207 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 208 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 209 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 210 - "ComputerStatus"
Cohesion: 0.50
Nodes (4): ComputerStatus, FAILED, IDLE, THINKING

### Community 211 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 212 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 213 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 214 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

## Knowledge Gaps
- **592 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+587 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1243 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **203 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Move` to `Game`, `GamePanels.kt`, `Charts.kt`, `Quiet`, `AppTest`, `StudyViewModelTest.kt`, `LabViewModel.kt`, `UciEngine`, `PracticeViewModelTest`, `Chessboard.kt`, `assertthat`, `ProgressScreen.kt`, `ImportViewModel.kt`, `ChessForgeApp.kt`, `HomeViewModel.kt`, `Reading.kt`, `Trap`, `LabActions`, `.pieceAt`, `Storage`, `Expressions.kt`, `SettingsScreen.kt`, `PlayWindowsTest.kt`, `GameRecord`, `Piece`, `StyledCharacterTest`, `ScreensTest.kt`, `Line`, `.runTest`, `CoachWriter`, `.name`, `Square`, `ChessForgeTheme`, `Coach`, `CoachTest`, `Panels.kt`, `GameEntity.kt`, `LabViewModelTest`, `AppContainer.kt`, `GameUiState`, `AppTest.kt`, `GameSession`, `CoachWriter.kt`, `NotebookRepository`, `TiltedView`, `ChessboardTest.kt`, `.ui`, `NewGameScreen.kt`, `RecordScreen.kt`, `.parse`, `.new`, `Coaching`, `Advice`, `CoachPanel.kt`, `LibraryScreen.kt`, `ReviewEntities.kt`, `GameScreen`, `Quality`, `.of`, `GameReview`, `BoardMarks`, `Chessboard`, `TipFinder`, `Look`, `Measuring.kt`, `PersistenceTest.kt`, `findTips`, `SideChoice`?**
  _High betweenness centrality (0.130) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _592 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.026547727151327385 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `Game`, `GamePanels.kt`, `Quiet`, `StudyViewModelTest.kt`, `LabViewModel.kt`, `UciEngine`, `GameActions`, `PracticeViewModelTest`, `Chessboard.kt`, `.parse`, `assertthat`, `ProgressScreen.kt`, `ImportViewModel.kt`, `ChessForgeApp.kt`, `Reading.kt`, `ReviewRepository`, `Trap`, `LabActions`, `.pieceAt`, `EndgameViewModel`, `TwinRepository.kt`, `StyledCharacterTest`, `Line`, `CoachWriter`, `.name`, `Square`, `.search`, `Coach`, `Panels.kt`, `.parseUci`, `GameEntity.kt`, `AppContainer.kt`, `GameUiState`, `AppTest.kt`, `GameSession`, `CoachWriter.kt`, `NotebookRepository`, `BoardInput`, `ChessboardTest.kt`, `GameViewModel`, `NewGameScreen.kt`, `EndgameActions`, `.new`, `StudyActions`, `Advice`, `CoachPanel.kt`, `.of`, `Company.kt`, `MoveReview`, `OwnMarks.kt`, `BoardMarks`, `Chessboard`, `TipFinder`, `Look`, `Measuring.kt`, `StudyScreen`, `OpeningsActions`, `PuzzleScore.kt`, `PersistenceTest.kt`, `GameViewModel.kt`, `Stage`, `findTips`, `.lapse`, `StudyWindowsTest.kt`, `EndgameWindowsTest.kt`, `Mark`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.044937015503875966 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `Game`, `GamePanels.kt`, `Quiet`, `StudyViewModelTest.kt`, `LabViewModel.kt`, `UciEngine`, `PracticeViewModelTest`, `Chessboard.kt`, `.parse`, `assertthat`, `ProgressScreen.kt`, `Outcome`, `ImportViewModel.kt`, `ChessForgeApp.kt`, `Trap`, `.pieceAt`, `Storage`, `JournalEntry`, `SettingsScreen.kt`, `Piece`, `StyledCharacterTest`, `ScreensTest.kt`, `Line`, `CoachWriter`, `.name`, `Square`, `.search`, `ChessForgeTheme`, `CoachTest`, `Panels.kt`, `GameEntity.kt`, `AppContainer.kt`, `GameUiState`, `CoachWriter.kt`, `BoardInput`, `JournalRepository`, `ChessboardTest.kt`, `RetoldTest.kt`, `CoachWriterTest`, `RecordScreen.kt`, `.parse`, `.new`, `Advice`, `CoachPanel.kt`, `LibraryScreen.kt`, `Quality`, `.of`, `ReviewTest`, `MoveReview`, `BoardMarks`, `Chessboard`, `TipFinder`, `StudyScreen`, `TestGames`, `findTips`, `.lapse`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05202547080341417 - nodes in this community are weakly interconnected._