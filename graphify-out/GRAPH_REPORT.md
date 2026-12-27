# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 374 files · ~333,433 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 107 file(s) not represented in the graph (top: .xml 89, .ttf 5, .tsv 4)

## Summary
- 6118 nodes · 20052 edges · 357 communities (142 shown, 215 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1052 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `3ed1917e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- EngineLine
- Game
- ComputerLevel
- LabViewModel.kt
- Position
- .parse
- assertthat
- Cause
- Quiet
- NoActions
- StudyScreen.kt
- ChessForgeApp.kt
- StudyKind
- Step
- GamePanels.kt
- Art
- Measure
- GameViewModel
- Move
- ProgressViewModel.kt
- CoachTest
- ProgressActions
- AppTest
- CoachCard.kt
- AppContainer.kt
- RecordViewModel.kt
- JournalEntry
- TrainViewModel.kt
- Piece
- LabActions
- Lesson
- Chessboard
- Reading.kt
- BoardColors
- Charts.kt
- RetoldTest.kt
- GameScreen.kt
- EndgameViewModel
- ScreensTest.kt
- StudyRepository
- Cue
- Expressions.kt
- Screens
- .pieceAt
- .describe
- Square
- PlayWindowsTest.kt
- ChessForgeTheme
- .leave
- ReviewRepository
- BoardGeometry
- GameRecord
- SettingsScreen.kt
- GameSession
- TwinRepository.kt
- Updater
- Ability
- CoachWriter
- GameSessionTest
- PersistenceTest.kt
- PracticeViewModel
- Count
- Settings.kt
- HomeScreen.kt
- GameMode
- Deed
- JournalRepository
- PositionTest
- UpdaterTest
- TrainActions
- GameRepository
- .parseUci
- GameUiState
- Rig
- Panels.kt
- ColorThemesTest
- NotebookRepository
- NewGameScreen.kt
- OpeningsViewModel.kt
- Installer.kt
- .parse
- BoardInput
- ChessForgeApplication.kt
- Strategy
- ReviewEntities.kt
- CoachWriterTest
- Mood
- .new
- .search
- ScreensTest
- Storage
- BuildHostEngine
- ChartsTest.kt
- .name
- .parse
- PracticeEntities.kt
- Trait
- .ui
- PracticeViewModelTest
- HootArtist
- Version
- steps
- MainActivity.kt
- PlayerModelTest
- GameActions
- README.md
- sample_people.py
- TeachingRepository.kt
- .load
- ReviewRepository.kt
- UciEngine
- LabViewModelTest
- GameFiles.kt
- CoachWriter.kt
- GameScreen
- knowledge.yml
- release.yml
- Benchmarks.kt
- HootAliveTest.kt
- TeacherTest
- UciMessage
- steps
- WindowsTest
- NewGameTest.kt
- Journey.kt
- StyledCharacterTest
- .of
- EndReason
- LevelTest.kt
- Updater.kt
- TwinState
- StockfishIntegrationTest
- Challenge
- checks.yml
- OwnMarks.kt
- Phrasebook
- TalkWriterTest
- .game
- ImportViewModel.kt
- .`a backup brings everything to another device`
- Style
- Look
- Lists.kt
- BoardMarks
- Ground
- TestGames
- Note
- Updates.kt
- UpdateJob.kt
- LapseFinder
- NewGameViewModel.kt
- BoardPalette
- combine
- AmbushCardTest.kt
- BoardFactsTest
- HomeViewModel.kt
- TwinStorageTest
- .load
- ProfileTest
- Opponent
- steps
- Remark
- GameLayout
- PuzzleScore.kt
- Haul
- .write
- EngineTransport.kt
- ChessForge: assessment and plan
- GameText.kt
- .layout
- .lapse
- .read
- OpeningsTest
- StudyWindowsTest.kt
- .game
- EndgameWindowsTest.kt
- .draw
- Milestone
- reactionTo
- PerftTest
- .traits
- Roadmap
- .of
- WarmUpTest
- .import
- .tasks
- TrapsTest
- VariationsTest
- ThemeGalleryTest.kt
- include
- Character
- Mood.kt
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- UpdateProblem
- UpdateActions
- PrivacyTest.kt
- Persona
- Arrival
- Temper
- Goal
- Reason
- AmbushStage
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

## Communities (357 total, 215 thin omitted)

### Community 0 - "EngineLine"
Cohesion: 0.05
Nodes (34): BundledEngineTest, WinChance, PonderTest, Counting, ChessEngine, EngineException, EngineLine, EngineStrength (+26 more)

### Community 1 - "Game"
Cohesion: 0.04
Nodes (48): Advice, Alternative, Threat, captureBefore(), Warning, GameReview, Capture, MoveReview (+40 more)

### Community 2 - "ComputerLevel"
Cohesion: 0.04
Nodes (26): BackupContents, BackupException, Problem, NEWER, UNREADABLE, JournalTest, NotebookTest, StudyStorageTest (+18 more)

### Community 3 - "LabViewModel.kt"
Cohesion: 0.05
Nodes (24): NamedOpening, OpeningNames, positionKey(), Openings, Continuation, OpeningTree, NamedVariation, Variations (+16 more)

### Community 4 - "Position"
Cohesion: 0.05
Nodes (27): captured(), Exchange, material(), CastlingRights, PieceType, BISHOP, KING, KNIGHT (+19 more)

### Community 6 - ".parse"
Cohesion: 0.06
Nodes (33): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Evidence (+25 more)

### Community 7 - "assertthat"
Cohesion: 0.06
Nodes (15): Random, Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, Evaluated (+7 more)

### Community 8 - "Cause"
Cohesion: 0.05
Nodes (33): MistakesActions, Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE (+25 more)

### Community 9 - "Quiet"
Cohesion: 0.07
Nodes (36): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Found(), ImportScreen(), problem() (+28 more)

### Community 11 - "StudyScreen.kt"
Cohesion: 0.06
Nodes (33): EditorScreen(), Palette(), PaletteTile(), greeting(), buttons(), cardContent(), Finished(), PracticeActions (+25 more)

### Community 12 - "ChessForgeApp.kt"
Cohesion: 0.04
Nodes (34): AmbushesRoute, EditorRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute (+26 more)

### Community 13 - "StudyKind"
Cohesion: 0.05
Nodes (42): buttons(), helpLabel(), marks(), StudyActions, StudyHeader(), studyName(), StudyScreen(), StudyKind (+34 more)

### Community 14 - "Step"
Cohesion: 0.06
Nodes (35): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Step, Ask (+27 more)

### Community 15 - "GamePanels.kt"
Cohesion: 0.04
Nodes (5): GameDrop(), mayBeGames(), toIntent(), drawOffer(), style()

### Community 16 - "Art"
Cohesion: 0.04
Nodes (55): draggable(), GameCard(), LibraryScreen(), outcomeArt(), Fallen(), GameOver(), Numbers(), resultArt() (+47 more)

### Community 17 - "Measure"
Cohesion: 0.06
Nodes (43): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+35 more)

### Community 18 - "GameViewModel"
Cohesion: 0.06
Nodes (14): Coach, Log, CoachState, Failed, Hint, Silent, Talk, Thinking (+6 more)

### Community 19 - "Move"
Cohesion: 0.06
Nodes (27): IllegalMoveException, Move, MoveTree, Character, None, Ambush, Entry, Repertoire (+19 more)

### Community 20 - "ProgressViewModel.kt"
Cohesion: 0.06
Nodes (33): Span, MONTH, WEEK, Done, Drill, drill(), ENDGAMES, OPENINGS (+25 more)

### Community 21 - "CoachTest"
Cohesion: 0.09
Nodes (8): findTips(), CoachTest, FakeEngine, Log, Memory, game(), ReviewTest, StrategyTest

### Community 22 - "ProgressActions"
Cohesion: 0.08
Nodes (25): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+17 more)

### Community 24 - "CoachCard.kt"
Cohesion: 0.07
Nodes (17): Gaze, Hoot(), isTested(), towards(), rememberSpeech(), Speech, SpokenText(), Aside() (+9 more)

### Community 25 - "AppContainer.kt"
Cohesion: 0.07
Nodes (21): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Sight, Blind (+13 more)

### Community 26 - "RecordViewModel.kt"
Cohesion: 0.07
Nodes (23): RecordActions, Rating, depth(), Back(), Compared(), Months(), more(), RatingDialog() (+15 more)

### Community 27 - "JournalEntry"
Cohesion: 0.06
Nodes (15): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+7 more)

### Community 28 - "TrainViewModel.kt"
Cohesion: 0.08
Nodes (19): SettingsRepository, Keys, Problems, startOfDay(), Try, accuracy(), calibration(), Judgement (+11 more)

### Community 29 - "Piece"
Cohesion: 0.06
Nodes (25): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+17 more)

### Community 30 - "LabActions"
Cohesion: 0.06
Nodes (10): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), LabPanel, ENGINE, MOVES (+2 more)

### Community 31 - "Lesson"
Cohesion: 0.09
Nodes (24): AcademyActions, Academy, Course, Lesson, dueLessons(), NextLesson, nextLesson(), CatchUp (+16 more)

### Community 32 - "Chessboard"
Cohesion: 0.08
Nodes (7): arrow(), BoardArtist, BoardDiagram(), Chessboard(), rememberTableArtist(), TableArtist, Standing

### Community 33 - "Reading.kt"
Cohesion: 0.09
Nodes (27): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+19 more)

### Community 35 - "BoardColors"
Cohesion: 0.05
Nodes (45): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+37 more)

### Community 36 - "Charts.kt"
Cohesion: 0.08
Nodes (7): column(), curve(), rememberBoardArtist(), Confetti(), isCalm(), Paper, Stars()

### Community 37 - "RetoldTest.kt"
Cohesion: 0.08
Nodes (12): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+4 more)

### Community 38 - "GameScreen.kt"
Cohesion: 0.06
Nodes (6): Company(), item(), Question, COACHING, DRAW, RESIGN

### Community 39 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 41 - "StudyRepository"
Cohesion: 0.10
Nodes (11): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, afterExamination(), afterLesson(), Confidence (+3 more)

### Community 42 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 43 - "Expressions.kt"
Cohesion: 0.09
Nodes (10): hintActs(), opening(), resultActs(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction (+2 more)

### Community 44 - "Screens"
Cohesion: 0.10
Nodes (17): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+9 more)

### Community 45 - ".pieceAt"
Cohesion: 0.11
Nodes (5): Witness, Structure, TipFinder, WarmUp, Scene

### Community 46 - ".describe"
Cohesion: 0.11
Nodes (8): Estimate, change(), Diary, GameDecisions, LookBack, Stretch, Verdict, LookBackTest

### Community 47 - "Square"
Cohesion: 0.15
Nodes (32): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+24 more)

### Community 48 - "PlayWindowsTest.kt"
Cohesion: 0.11
Nodes (6): PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 49 - "ChessForgeTheme"
Cohesion: 0.17
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 50 - ".leave"
Cohesion: 0.08
Nodes (5): EndgameActions, EntryActions, EntryActions, EndgameActions, NoActions

### Community 51 - "ReviewRepository"
Cohesion: 0.12
Nodes (5): ExampleRow, ReviewDao, encodeLines(), ReviewRepository, CoachLog

### Community 52 - "BoardGeometry"
Cohesion: 0.13
Nodes (5): BoardGeometry, BoardView, FlatView, TiltedView, boardView()

### Community 54 - "SettingsScreen.kt"
Cohesion: 0.16
Nodes (21): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+13 more)

### Community 55 - "GameSession"
Cohesion: 0.12
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 56 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 57 - "Updater"
Cohesion: 0.15
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 58 - "Ability"
Cohesion: 0.11
Nodes (23): Ability, CALCULATION, DECISIONS, DEFENCE, ENDGAMES, OPENINGS, PATTERNS, PAWNS (+15 more)

### Community 60 - "GameSessionTest"
Cohesion: 0.24
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 61 - "PersistenceTest.kt"
Cohesion: 0.11
Nodes (22): mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary(), words() (+14 more)

### Community 62 - "PracticeViewModel"
Cohesion: 0.12
Nodes (13): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+5 more)

### Community 63 - "Count"
Cohesion: 0.13
Nodes (19): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+11 more)

### Community 64 - "Settings.kt"
Cohesion: 0.06
Nodes (22): AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET, WALNUT (+14 more)

### Community 65 - "HomeScreen.kt"
Cohesion: 0.17
Nodes (22): ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Strength(), Today(), Twin() (+14 more)

### Community 66 - "GameMode"
Cohesion: 0.09
Nodes (13): ComputerOpponent, Phase, ENDGAME, MIDDLEGAME, OPENING, ComputerDecision, ClaimDraw, Play (+5 more)

### Community 67 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 68 - "JournalRepository"
Cohesion: 0.14
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 71 - "TrainActions"
Cohesion: 0.13
Nodes (10): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+2 more)

### Community 72 - "GameRepository"
Cohesion: 0.11
Nodes (3): GameDao, GameRepository, played()

### Community 73 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 74 - "GameUiState"
Cohesion: 0.19
Nodes (21): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), GameHeader(), MoveCell() (+13 more)

### Community 76 - "Panels.kt"
Cohesion: 0.16
Nodes (17): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+9 more)

### Community 78 - "NotebookRepository"
Cohesion: 0.18
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 79 - "NewGameScreen.kt"
Cohesion: 0.19
Nodes (17): Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice(), OpponentPicker() (+9 more)

### Community 80 - "OpeningsViewModel.kt"
Cohesion: 0.13
Nodes (6): OpeningsActions, RepertoireLine, OpeningsActions, KeptLine, OpeningsUi, OpeningsViewModel

### Community 81 - "Installer.kt"
Cohesion: 0.11
Nodes (7): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver

### Community 82 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 84 - "ChessForgeApplication.kt"
Cohesion: 0.12
Nodes (8): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, UpdaterOwner

### Community 85 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 86 - "ReviewEntities.kt"
Cohesion: 0.18
Nodes (8): GameEntity, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity, toEntity()

### Community 88 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 89 - ".new"
Cohesion: 0.26
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 90 - ".search"
Cohesion: 0.22
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 91 - "ScreensTest"
Cohesion: 0.11
Nodes (6): TestApplication, ScreensTest, ThemeMode, DARK, LIGHT, SYSTEM

### Community 94 - "ChartsTest.kt"
Cohesion: 0.13
Nodes (8): Bar, Form, COLUMNS, LINE, RANGES, MonthChart(), slotAt(), ChartsTest

### Community 95 - ".name"
Cohesion: 0.09
Nodes (3): Indifferent, FakeEngine, MateEngine

### Community 97 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 98 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 101 - "HootArtist"
Cohesion: 0.17
Nodes (3): scale(), HootArtist, Pose

### Community 102 - "Version"
Cohesion: 0.15
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 103 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 106 - "GameActions"
Cohesion: 0.18
Nodes (18): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), openingLine(), overviewText(), reminder() (+10 more)

### Community 107 - "README.md"
Cohesion: 0.12
Nodes (14): ChessForge, The knowledge base must always fit the code, Working here, On real devices, Things to try, Build, ChessForge, Knowledge base (+6 more)

### Community 108 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 109 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 110 - ".load"
Cohesion: 0.15
Nodes (3): JournalThemesTest, StudyTest, TaskTextTest

### Community 111 - "ReviewRepository.kt"
Cohesion: 0.15
Nodes (5): decodeLines(), Example, movesText(), readable(), EvidenceViewModel

### Community 112 - "UciEngine"
Cohesion: 0.18
Nodes (7): EngineSettings, UciEngine, main(), main(), Tally, review(), BundledStockfish

### Community 115 - "CoachWriter.kt"
Cohesion: 0.11
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 116 - "GameScreen"
Cohesion: 0.36
Nodes (4): GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 117 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 118 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 122 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 123 - "steps"
Cohesion: 0.11
Nodes (18): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+10 more)

### Community 126 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 128 - ".of"
Cohesion: 0.20
Nodes (15): isOpenFile(), isPassedPawn(), MoveFact, ActivatesKing, Attacks, Castles, Develops, GivesCheck (+7 more)

### Community 129 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 134 - "Challenge"
Cohesion: 0.36
Nodes (4): Challenge, nextChallenge(), Played, ChallengeTest

### Community 135 - "checks.yml"
Cohesion: 0.12
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 137 - "Phrasebook"
Cohesion: 0.23
Nodes (4): Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 139 - ".game"
Cohesion: 0.26
Nodes (4): PgnProblem, PgnReader, Node, Reader

### Community 140 - "ImportViewModel.kt"
Cohesion: 0.28
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 142 - "Style"
Cohesion: 0.13
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 143 - "Look"
Cohesion: 0.13
Nodes (15): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+7 more)

### Community 144 - "Lists.kt"
Cohesion: 0.30
Nodes (9): LicencesScreen(), AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage(), status() (+1 more)

### Community 145 - "BoardMarks"
Cohesion: 0.17
Nodes (6): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN

### Community 146 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 148 - "Note"
Cohesion: 0.23
Nodes (3): NotesActions, Note, NotesActions

### Community 151 - "LapseFinder"
Cohesion: 0.27
Nodes (4): findLapse(), Lapse, LapseFinder, lapses()

### Community 152 - "NewGameViewModel.kt"
Cohesion: 0.24
Nodes (9): beatenStyles(), Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), NewGameState (+1 more)

### Community 153 - "BoardPalette"
Cohesion: 0.20
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 154 - "combine"
Cohesion: 0.23
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 155 - "AmbushCardTest.kt"
Cohesion: 0.28
Nodes (3): Tip, Advise, AmbushCardTest

### Community 157 - "HomeViewModel.kt"
Cohesion: 0.27
Nodes (4): GameSummary, Ready, HomeViewModel, Score

### Community 161 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 162 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 164 - "GameLayout"
Cohesion: 0.36
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 165 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 166 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 168 - "EngineTransport.kt"
Cohesion: 0.27
Nodes (3): EngineLauncher, EngineTransport, ProcessTransport

### Community 169 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 170 - "GameText.kt"
Cohesion: 0.36
Nodes (10): notice(), coachingText(), gameKind(), levelDescription(), outcomeText(), playerName(), resultText(), sideName() (+2 more)

### Community 179 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 183 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 193 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 195 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 196 - "Mood.kt"
Cohesion: 0.48
Nodes (4): aim(), fading(), hop(), wave()

### Community 198 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 199 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 200 - "UpdateProblem"
Cohesion: 0.33
Nodes (6): UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED

### Community 205 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 206 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 207 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 208 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 209 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 210 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 215 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **592 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+587 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1248 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **215 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Position` connect `Position` to `EngineLine`, `Game`, `ComputerLevel`, `LabViewModel.kt`, `ProgressScreen.kt`, `.parse`, `assertthat`, `Cause`, `Quiet`, `StudyScreen.kt`, `ChessForgeApp.kt`, `StudyKind`, `Step`, `GamePanels.kt`, `Move`, `CoachTest`, `AppContainer.kt`, `JournalEntry`, `Piece`, `Chessboard`, `AppTest.kt`, `RetoldTest.kt`, `ScreensTest.kt`, `.pieceAt`, `Square`, `ChessForgeTheme`, `SettingsScreen.kt`, `CoachWriter`, `PersistenceTest.kt`, `PracticeViewModel`, `GameMode`, `JournalRepository`, `GameRepository`, `GameUiState`, `Panels.kt`, `.parse`, `BoardInput`, `CoachWriterTest`, `.new`, `CoachWriter.kt`, `StyledCharacterTest`, `.of`, `StockfishIntegrationTest`, `.game`, `ImportViewModel.kt`, `TestGames`, `LapseFinder`, `HomeViewModel.kt`, `.write`, `.lapse`, `TrapsTest`?**
  _High betweenness centrality (0.112) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _592 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.0453168044077135 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `EngineLine`, `Game`, `ComputerLevel`, `LabViewModel.kt`, `Position`, `ProgressScreen.kt`, `.parse`, `assertthat`, `Quiet`, `NoActions`, `StudyScreen.kt`, `ChessForgeApp.kt`, `StudyKind`, `Step`, `GamePanels.kt`, `GameViewModel`, `CoachTest`, `AppContainer.kt`, `LabActions`, `Chessboard`, `Reading.kt`, `AppTest.kt`, `EndgameViewModel`, `.pieceAt`, `Square`, `.leave`, `GameSession`, `TwinRepository.kt`, `CoachWriter`, `PersistenceTest.kt`, `PracticeViewModel`, `GameMode`, `.parseUci`, `GameUiState`, `Panels.kt`, `NotebookRepository`, `OpeningsViewModel.kt`, `BoardInput`, `.new`, `ReviewRepository.kt`, `CoachWriter.kt`, `.of`, `OwnMarks.kt`, `.game`, `ImportViewModel.kt`, `Look`, `BoardMarks`, `PuzzleScore.kt`, `.write`, `.lapse`, `StudyWindowsTest.kt`, `EndgameWindowsTest.kt`, `reactionTo`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.03795518207282913 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Position` to `EngineLine`, `Game`, `ComputerLevel`, `LabViewModel.kt`, `ProgressScreen.kt`, `.parse`, `assertthat`, `Quiet`, `StudyScreen.kt`, `ChessForgeApp.kt`, `Step`, `GamePanels.kt`, `GameViewModel`, `Move`, `CoachTest`, `AppContainer.kt`, `Piece`, `LabActions`, `Chessboard`, `Reading.kt`, `AppTest.kt`, `Charts.kt`, `GameScreen.kt`, `ScreensTest.kt`, `Expressions.kt`, `.pieceAt`, `Square`, `PlayWindowsTest.kt`, `ChessForgeTheme`, `BoardGeometry`, `SettingsScreen.kt`, `GameSession`, `CoachWriter`, `GameSessionTest`, `PersistenceTest.kt`, `PracticeViewModel`, `HomeScreen.kt`, `GameMode`, `GameRepository`, `GameUiState`, `Panels.kt`, `NotebookRepository`, `NewGameScreen.kt`, `OpeningsViewModel.kt`, `.parse`, `ReviewEntities.kt`, `.new`, `BuildHostEngine`, `.ui`, `PracticeViewModelTest`, `GameActions`, `UciEngine`, `LabViewModelTest`, `CoachWriter.kt`, `GameScreen`, `TeacherTest`, `.of`, `EndReason`, `ImportViewModel.kt`, `Look`, `BoardMarks`, `LapseFinder`, `Remark`, `.write`, `GameText.kt`, `.import`, `SideChoice`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Should `ComputerLevel` be split into smaller, more focused modules?**
  _Cohesion score 0.04194139194139194 - nodes in this community are weakly interconnected._