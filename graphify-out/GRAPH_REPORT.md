# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 369 files · ~329,505 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 107 file(s) not represented in the graph (top: .xml 89, .ttf 5, .tsv 4)

## Summary
- 5997 nodes · 19737 edges · 335 communities (141 shown, 194 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1029 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ffc03960`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ProgressScreen.kt
- assertthat
- EngineLine
- Art
- Lesson
- NoActions
- Count
- Components.kt
- Square
- LabViewModel.kt
- ChessForgeApp.kt
- ProgressViewModel.kt
- AppTest.kt
- AppTest
- UciEngine
- PgnGame
- Quiet
- LabViewModel
- Step
- Game
- Position
- LabActions
- TableArtist.kt
- Style
- Twin
- Cause
- Piece
- Chessboard.kt
- PracticeScreen.kt
- CoachCard.kt
- JournalEntry
- EndgameViewModel.kt
- Move
- Side
- Settings.kt
- .describe
- .load
- ReviewRepository
- Cue
- Expressions.kt
- Outcome
- EvidenceScreen.kt
- Updater
- Screens
- .new
- Storage
- CoachPanel.kt
- Strategy
- Appearance.kt
- Benchmarks.kt
- GameRecord
- TwinLab.kt
- ComputerLevel
- RetoldTest.kt
- Line
- GameEntity.kt
- Measure
- ProgressActions
- Coach
- CoachWriter
- .visit
- ChessForgeTheme
- GameScreen
- HomeScreen.kt
- ScreensTest
- TwinRepository.kt
- GameViewModel
- Deed
- UpdaterTest
- planToday
- GameSession
- CoachTest
- .parse
- Chessboard
- PracticeViewModel.kt
- MoveReview
- WindowsTest
- ProgressActions
- MainActivity.kt
- Installer.kt
- StudyActions
- Rig
- .runTest
- .parseUci
- BoardInput
- PracticeViewModelTest
- Updates.kt
- ColorThemesTest
- NotebookRepository
- RecordViewModel
- .leave
- OpeningsViewModel.kt
- UciEngine.kt
- CoachWriter.kt
- PlayerModel
- .ui
- GameUiState
- Version
- CoachWriterTest
- Mood
- EndgameActions
- Fen
- PracticeEntities.kt
- ReviewEntities.kt
- OpeningGuide
- Thought
- TeachingRepository.kt
- Trait
- HootArtist
- TiltedView
- .load
- Reading.kt
- PlayerModelTest
- Settings
- Random
- Roadmap
- .format
- ChartsTest.kt
- .read
- LabViewModelTest
- HootAliveTest.kt
- .parse
- UciMessage
- knowledge.yml
- release.yml
- ChessForgeApplication.kt
- PiecePainter.kt
- GameReview
- TestGames
- sample_people.py
- Meaning
- BoardColors
- steps
- Coaching
- MistakesActions
- .parse
- solve
- OwnMarks.kt
- TalkWriterTest
- Phrasebook
- TwinState
- .`a backup brings everything to another device`
- Measuring.kt
- Ground
- RecordActions
- UpdateJob.kt
- .of
- ReviewTest
- TimeControl
- StudyKind
- BoardGeometry
- Analyst
- BoardFactsTest
- ProfileTest
- AcademyScreen.kt
- StudyScreen
- Opponent
- MonthChart
- steps
- BundledEngineTest.kt
- UpdatesTest
- Haul
- .line
- OpeningsTest
- ChessForge: assessment and plan
- StudyWindowsTest.kt
- UpdateSettings
- .`pictures of the boards`
- .layout
- nextLesson
- Stage
- TableArtist
- .draw
- .lapse
- Example
- .traits
- Milestone
- .reached
- PerftTest
- VariationsTest
- The player model
- Estimate
- .of
- WarmUpTest
- .tasks
- Mark
- PuzzleScore.kt
- Character
- ChessForge
- hooks/knowledge.sh
- Degree
- Mood.kt
- UpdateActions
- Persona
- Arrival
- Temper
- Question
- MeasureText.kt
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 292 edges
2. `Position` - 270 edges
3. `Side` - 254 edges
4. `Square` - 176 edges
5. `Game` - 154 edges
6. `Art` - 90 edges
7. `GameMode` - 88 edges
8. `EngineLine` - 87 edges
9. `Quiet()` - 86 edges
10. `MoveReview` - 84 edges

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

## Communities (335 total, 194 thin omitted)

### Community 0 - "ProgressScreen.kt"
Cohesion: 0.06
Nodes (5): GameDrop(), mayBeGames(), toIntent(), forge(), GameMetrics

### Community 1 - "assertthat"
Cohesion: 0.05
Nodes (12): Evaluated, BackupContents, JournalTest, NotebookTest, StudyStorageTest, TeachingStorageTest, Score, Centipawns (+4 more)

### Community 2 - "EngineLine"
Cohesion: 0.05
Nodes (26): WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength (+18 more)

### Community 3 - "Art"
Cohesion: 0.04
Nodes (66): PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), Fallen(), GameOver(), Numbers() (+58 more)

### Community 4 - "Lesson"
Cohesion: 0.05
Nodes (45): AcademyActions, Academy, Course, Lesson, Level, ADVANCED, BEGINNER, DEVELOPING (+37 more)

### Community 6 - "Count"
Cohesion: 0.07
Nodes (42): Rating, Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown (+34 more)

### Community 7 - "Components.kt"
Cohesion: 0.06
Nodes (24): JournalActions, draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), EntryCard(), EntryScreen() (+16 more)

### Community 8 - "Square"
Cohesion: 0.06
Nodes (29): findLapse(), LapseFinder, beyond(), isOpenFile(), isPassedPawn(), MoveFact, ActivatesKing, Attacks (+21 more)

### Community 9 - "LabViewModel.kt"
Cohesion: 0.07
Nodes (26): Warning, readBlocks(), readFile(), NamedOpening, OpeningNames, positionKey(), Openings, Continuation (+18 more)

### Community 10 - "ChessForgeApp.kt"
Cohesion: 0.04
Nodes (33): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+25 more)

### Community 11 - "ProgressViewModel.kt"
Cohesion: 0.06
Nodes (12): GameRepository, LibraryState, Loading, Ready, LibraryViewModel, EvidenceViewModel, PracticeRecord, ProgressViewModel (+4 more)

### Community 14 - "UciEngine"
Cohesion: 0.07
Nodes (11): UciEngine, StockfishIntegrationTest, UciEngineTest, EngineTransport, Launcher, ScriptedEngine, main(), playGame() (+3 more)

### Community 15 - "PgnGame"
Cohesion: 0.05
Nodes (10): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine, FetchNetwork (+2 more)

### Community 16 - "Quiet"
Cohesion: 0.08
Nodes (34): TrainActions, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Practice(), Reviewing() (+26 more)

### Community 17 - "LabViewModel"
Cohesion: 0.06
Nodes (14): reactionTo(), EngineUi, LabPanel, ENGINE, MOVES, OPENING, LabSource, Played (+6 more)

### Community 18 - "Step"
Cohesion: 0.07
Nodes (24): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Step, Ask (+16 more)

### Community 19 - "Game"
Cohesion: 0.07
Nodes (16): ComputerDecision, ClaimDraw, Play, ComputerOpponent, StockfishOpponent, Game, GameMode, Imported (+8 more)

### Community 20 - "Position"
Cohesion: 0.08
Nodes (11): Witness, captured(), Exchange, Structure, Position, TerminalState, Checkmate, InsufficientMaterial (+3 more)

### Community 21 - "LabActions"
Cohesion: 0.06
Nodes (17): LabActions, color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel() (+9 more)

### Community 22 - "TableArtist.kt"
Cohesion: 0.06
Nodes (5): colors(), ColorThemeSample(), Tint, turned(), style()

### Community 23 - "Style"
Cohesion: 0.07
Nodes (31): GameSummary, played(), Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER (+23 more)

### Community 24 - "Twin"
Cohesion: 0.09
Nodes (16): Habits, Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope (+8 more)

### Community 25 - "Cause"
Cohesion: 0.08
Nodes (29): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+21 more)

### Community 26 - "Piece"
Cohesion: 0.05
Nodes (38): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+30 more)

### Community 27 - "Chessboard.kt"
Cohesion: 0.05
Nodes (6): Motion, rememberMotion(), Gaze, Hoot(), isTested(), towards()

### Community 28 - "PracticeScreen.kt"
Cohesion: 0.08
Nodes (28): EditorScreen(), Palette(), PaletteTile(), LabHeader(), LabMenu(), LabScreen(), title(), buttons() (+20 more)

### Community 29 - "CoachCard.kt"
Cohesion: 0.08
Nodes (16): Company(), Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText() (+8 more)

### Community 30 - "JournalEntry"
Cohesion: 0.08
Nodes (16): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalDao (+8 more)

### Community 31 - "EndgameViewModel.kt"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 32 - "Move"
Cohesion: 0.07
Nodes (16): IllegalMoveException, Move, MoveTree, Branch, Repertoire, Entry, Line, Situation (+8 more)

### Community 33 - "Side"
Cohesion: 0.07
Nodes (23): Phase, ENDGAME, MIDDLEGAME, OPENING, material(), CastlingRights, Side, BLACK (+15 more)

### Community 34 - "Settings.kt"
Cohesion: 0.05
Nodes (21): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+13 more)

### Community 35 - ".describe"
Cohesion: 0.11
Nodes (9): change(), Diary, LookBack, Span, MONTH, WEEK, Stretch, startOfDay() (+1 more)

### Community 36 - ".load"
Cohesion: 0.08
Nodes (7): `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`(), AmbushTest, EndgamesTest, Judge, TrapsTest

### Community 37 - "ReviewRepository"
Cohesion: 0.11
Nodes (9): ReviewDao, decodeLines(), encodeLines(), movesText(), readable(), ReviewRepository, GameDecisions, Verdict (+1 more)

### Community 38 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 39 - "Expressions.kt"
Cohesion: 0.09
Nodes (11): hintActs(), opening(), resultActs(), reviewActs(), toOwnMove(), toTheirMove(), whileWaiting(), react() (+3 more)

### Community 40 - "Outcome"
Cohesion: 0.12
Nodes (14): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+6 more)

### Community 41 - "EvidenceScreen.kt"
Cohesion: 0.11
Nodes (14): EvidenceScreen(), ExampleCard(), Pattern(), EntryCard(), MistakesScreen(), LicencesScreen(), AmbushesScreen(), AmbushUi (+6 more)

### Community 42 - "Updater"
Cohesion: 0.11
Nodes (17): Release, ReleaseFeed, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED (+9 more)

### Community 43 - "Screens"
Cohesion: 0.10
Nodes (18): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+10 more)

### Community 44 - ".new"
Cohesion: 0.15
Nodes (13): beginning(), `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`() (+5 more)

### Community 45 - "Storage"
Cohesion: 0.09
Nodes (3): ChessForgeDatabase, GameDao, Storage

### Community 46 - "CoachPanel.kt"
Cohesion: 0.12
Nodes (28): CoachState, Failed, Silent, Thinking, Ambush, ambushContent(), aside(), coachContent() (+20 more)

### Community 47 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 48 - "Appearance.kt"
Cohesion: 0.07
Nodes (29): palette(), toBoardStyle(), toColorTheme(), toDetail(), toMoveNotation(), toPieceSet(), BoardPalette, MoveNotation (+21 more)

### Community 49 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 51 - "TwinLab.kt"
Cohesion: 0.11
Nodes (15): EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, check(), learn(), look(), main() (+7 more)

### Community 52 - "ComputerLevel"
Cohesion: 0.08
Nodes (16): TeacherTest, Memory, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4 (+8 more)

### Community 53 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 54 - "Line"
Cohesion: 0.15
Nodes (30): between(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate, Discovery (+22 more)

### Community 55 - "GameEntity.kt"
Cohesion: 0.08
Nodes (29): GameEntity, mode(), PlayedMoves, result(), toEntity(), toRecord(), toSummary(), words() (+21 more)

### Community 56 - "Measure"
Cohesion: 0.06
Nodes (33): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+25 more)

### Community 57 - "ProgressActions"
Cohesion: 0.15
Nodes (21): CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence(), Habits(), numbers() (+13 more)

### Community 58 - "Coach"
Cohesion: 0.12
Nodes (4): Coach, Log, Hint, Talk

### Community 60 - ".visit"
Cohesion: 0.12
Nodes (6): PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 61 - "ChessForgeTheme"
Cohesion: 0.22
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 62 - "GameScreen"
Cohesion: 0.18
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 63 - "HomeScreen.kt"
Cohesion: 0.16
Nodes (23): ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Strength(), Today(), Twin() (+15 more)

### Community 64 - "ScreensTest"
Cohesion: 0.08
Nodes (14): TestApplication, ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+6 more)

### Community 65 - "TwinRepository.kt"
Cohesion: 0.14
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 66 - "GameViewModel"
Cohesion: 0.09
Nodes (6): GameScreenState, Loading, Ready, Unavailable, GameViewModel, Viewing

### Community 67 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 69 - "planToday"
Cohesion: 0.13
Nodes (20): Done, drill(), Goal, Kind, LEARN, PLAY, PRACTISE, REVISE (+12 more)

### Community 70 - "GameSession"
Cohesion: 0.14
Nodes (8): ComputerStatus, FAILED, IDLE, THINKING, GameSession, GameStore, SessionState, Turn

### Community 71 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 73 - "Chessboard"
Cohesion: 0.13
Nodes (11): arrow(), BoardArtist, rememberBoardArtist(), BoardDiagram(), boardView(), Chessboard(), pieceName(), PromotionPicker() (+3 more)

### Community 74 - "PracticeViewModel.kt"
Cohesion: 0.15
Nodes (13): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+5 more)

### Community 75 - "MoveReview"
Cohesion: 0.21
Nodes (4): MoveReview, BoardMarks, Remark, TalkWriter

### Community 76 - "WindowsTest"
Cohesion: 0.12
Nodes (3): EndgameWindowsTest, Window, WindowsTest

### Community 77 - "ProgressActions"
Cohesion: 0.08
Nodes (7): EvidenceRoute, ProgressActions, Drill, ENDGAMES, OPENINGS, PUZZLES, THINKING

### Community 79 - "Installer.kt"
Cohesion: 0.10
Nodes (7): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver

### Community 83 - ".parseUci"
Cohesion: 0.20
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 86 - "Updates.kt"
Cohesion: 0.12
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 88 - "NotebookRepository"
Cohesion: 0.19
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 90 - ".leave"
Cohesion: 0.13
Nodes (6): EditorRoute, EntryActions, NotesActions, Note, NotesActions, EntryActions

### Community 91 - "OpeningsViewModel.kt"
Cohesion: 0.13
Nodes (6): OpeningsActions, RepertoireLine, OpeningsActions, KeptLine, OpeningsUi, OpeningsViewModel

### Community 93 - "UciEngine.kt"
Cohesion: 0.09
Nodes (5): BackupException, Problem, NEWER, UNREADABLE, runOut()

### Community 94 - "CoachWriter.kt"
Cohesion: 0.09
Nodes (18): Advice, Alternative, Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK (+10 more)

### Community 95 - "PlayerModel"
Cohesion: 0.20
Nodes (8): Baseline, Habit, PlayerModel, Skill, Trend, BETTER, WORSE, Weakness

### Community 97 - "GameUiState"
Cohesion: 0.22
Nodes (21): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), MoveCell(), MoveRow() (+13 more)

### Community 98 - "Version"
Cohesion: 0.15
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 100 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 101 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 102 - "Fen"
Cohesion: 0.16
Nodes (4): findTips(), StrategyTest, Fen, FenException

### Community 103 - "PracticeEntities.kt"
Cohesion: 0.17
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 104 - "ReviewEntities.kt"
Cohesion: 0.18
Nodes (7): FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity, toEntity()

### Community 105 - "OpeningGuide"
Cohesion: 0.14
Nodes (6): Memory, Fresh, LessonMove, LessonOver, Offer, OpeningGuide

### Community 106 - "Thought"
Cohesion: 0.21
Nodes (14): Teacher, Thought, BeenHere, Moment, Nudge, OnYourOwn, Opening, Slip (+6 more)

### Community 107 - "TeachingRepository.kt"
Cohesion: 0.18
Nodes (5): StorageQueue, TeachingRepository, Stored, TopicDao, TopicEntity

### Community 108 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 109 - "HootArtist"
Cohesion: 0.17
Nodes (3): scale(), HootArtist, Pose

### Community 110 - "TiltedView"
Cohesion: 0.22
Nodes (3): BoardView, FlatView, TiltedView

### Community 111 - ".load"
Cohesion: 0.12
Nodes (3): JournalTheme, JournalThemesTest, TaskTextTest

### Community 112 - "Reading.kt"
Cohesion: 0.20
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 114 - "Settings"
Cohesion: 0.23
Nodes (15): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+7 more)

### Community 115 - "Random"
Cohesion: 0.20
Nodes (3): Random, openingOf(), StyledCharacterTest

### Community 116 - "Roadmap"
Cohesion: 0.12
Nodes (14): ChessForge, The knowledge base must always fit the code, Working here, Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built) (+6 more)

### Community 117 - ".format"
Cohesion: 0.17
Nodes (9): Pgn, line(), blindWords(), hint(), line(), pieces(), placeWords(), taskWords() (+1 more)

### Community 123 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 124 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 125 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 126 - "ChessForgeApplication.kt"
Cohesion: 0.18
Nodes (4): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdaterOwner

### Community 127 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 128 - "GameReview"
Cohesion: 0.13
Nodes (8): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, GameReview, overviewActs()

### Community 130 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 131 - "Meaning"
Cohesion: 0.18
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 132 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 133 - "steps"
Cohesion: 0.12
Nodes (17): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+9 more)

### Community 134 - "Coaching"
Cohesion: 0.15
Nodes (7): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, CoachLog

### Community 136 - ".parse"
Cohesion: 0.20
Nodes (3): San, main(), OwnOpeningsTest

### Community 137 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 140 - "Phrasebook"
Cohesion: 0.24
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 143 - "Measuring.kt"
Cohesion: 0.27
Nodes (12): check(), decisions(), decode(), encode(), fit(), lapses(), main(), RatedGame (+4 more)

### Community 144 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 149 - "TimeControl"
Cohesion: 0.31
Nodes (12): TimeControl, notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+4 more)

### Community 150 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 152 - "Analyst"
Cohesion: 0.28
Nodes (7): Analyst, Key, Effort, LIVE, REVIEW, THREAT, open()

### Community 155 - "AcademyScreen.kt"
Cohesion: 0.37
Nodes (7): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status()

### Community 156 - "StudyScreen"
Cohesion: 0.26
Nodes (10): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), StudyState, Loading (+2 more)

### Community 157 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 158 - "MonthChart"
Cohesion: 0.17
Nodes (9): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+1 more)

### Community 159 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 160 - "BundledEngineTest.kt"
Cohesion: 0.26
Nodes (3): BundledEngineTest, EngineSettings, BundledStockfish

### Community 162 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 165 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 167 - "UpdateSettings"
Cohesion: 0.30
Nodes (6): permissionScreen(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateSettings()

### Community 171 - "Stage"
Cohesion: 0.18
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 177 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 181 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 186 - "Mark"
Cohesion: 0.25
Nodes (5): Mark, DANGER, FOCUS, GOOD, OWN

### Community 188 - "PuzzleScore.kt"
Cohesion: 0.43
Nodes (4): Agreement, main(), Puzzle, score()

### Community 189 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 190 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 191 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 192 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 193 - "Mood.kt"
Cohesion: 0.60
Nodes (4): aim(), fading(), hop(), wave()

### Community 197 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 198 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 199 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 201 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **587 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+582 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1199 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **194 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `ProgressScreen.kt`, `assertthat`, `EngineLine`, `Art`, `NoActions`, `Count`, `Square`, `LabViewModel.kt`, `ChessForgeApp.kt`, `ProgressViewModel.kt`, `AppTest.kt`, `UciEngine`, `PgnGame`, `Quiet`, `LabViewModel`, `Step`, `Game`, `Position`, `LabActions`, `Twin`, `Piece`, `Chessboard.kt`, `PracticeScreen.kt`, `EndgameViewModel.kt`, `Side`, `.load`, `ReviewRepository`, `.new`, `CoachPanel.kt`, `TwinLab.kt`, `Line`, `GameEntity.kt`, `Coach`, `CoachWriter`, `TwinRepository.kt`, `GameViewModel`, `GameSession`, `Chessboard`, `PracticeViewModel.kt`, `MoveReview`, `WindowsTest`, `StudyActions`, `.parseUci`, `BoardInput`, `NotebookRepository`, `OpeningsViewModel.kt`, `ChessboardTest.kt`, `UciEngine.kt`, `CoachWriter.kt`, `GameUiState`, `EndgameActions`, `Fen`, `OpeningGuide`, `Thought`, `Reading.kt`, `Random`, `.format`, `.parse`, `OwnMarks.kt`, `Measuring.kt`, `.of`, `Analyst`, `StudyScreen`, `BundledEngineTest.kt`, `StudyWindowsTest.kt`, `Stage`, `Mark`, `PuzzleScore.kt`?**
  _High betweenness centrality (0.104) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _587 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ProgressScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06241830065359477 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `ProgressScreen.kt`, `assertthat`, `EngineLine`, `Count`, `Components.kt`, `Square`, `LabViewModel.kt`, `ChessForgeApp.kt`, `ProgressViewModel.kt`, `AppTest.kt`, `UciEngine`, `PgnGame`, `Quiet`, `LabViewModel`, `Step`, `Game`, `Position`, `LabActions`, `TableArtist.kt`, `Piece`, `Chessboard.kt`, `Move`, `Expressions.kt`, `Screens`, `.new`, `Storage`, `CoachPanel.kt`, `GameRecord`, `TwinLab.kt`, `ComputerLevel`, `Line`, `GameEntity.kt`, `Coach`, `CoachWriter`, `ChessForgeTheme`, `GameScreen`, `HomeScreen.kt`, `GameSession`, `CoachTest`, `Chessboard`, `PracticeViewModel.kt`, `MoveReview`, `.runTest`, `BoardInput`, `PracticeViewModelTest`, `NotebookRepository`, `OpeningsViewModel.kt`, `ChessboardTest.kt`, `UciEngine.kt`, `CoachWriter.kt`, `.ui`, `GameUiState`, `Fen`, `OpeningGuide`, `Thought`, `TiltedView`, `Reading.kt`, `Random`, `.format`, `.read`, `LabViewModelTest`, `GameReview`, `.parse`, `Measuring.kt`, `TimeControl`, `BoardGeometry`, `OpeningsTest`, `.`pictures of the boards``?**
  _High betweenness centrality (0.102) - this node is a cross-community bridge._
- **Should `assertthat` be split into smaller, more focused modules?**
  _Cohesion score 0.05007935108446482 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `ProgressScreen.kt`, `assertthat`, `EngineLine`, `Count`, `Square`, `LabViewModel.kt`, `ChessForgeApp.kt`, `ProgressViewModel.kt`, `AppTest.kt`, `UciEngine`, `PgnGame`, `Quiet`, `LabViewModel`, `Step`, `Game`, `Style`, `Twin`, `Cause`, `Piece`, `Chessboard.kt`, `PracticeScreen.kt`, `JournalEntry`, `Move`, `Side`, `.load`, `Screens`, `.new`, `CoachPanel.kt`, `GameRecord`, `TwinLab.kt`, `RetoldTest.kt`, `Line`, `GameEntity.kt`, `CoachWriter`, `ChessForgeTheme`, `GameViewModel`, `CoachTest`, `Chessboard`, `PracticeViewModel.kt`, `MoveReview`, `BoardInput`, `ChessboardTest.kt`, `UciEngine.kt`, `CoachWriter.kt`, `GameUiState`, `CoachWriterTest`, `Fen`, `OpeningGuide`, `Random`, `.format`, `.parse`, `UciMessage`, `TestGames`, `.parse`, `ReviewTest`, `Analyst`, `StudyScreen`, `BundledEngineTest.kt`, `OpeningsTest`, `VariationsTest`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.05446727185857621 - nodes in this community are weakly interconnected._