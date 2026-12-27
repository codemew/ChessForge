# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 384 files · ~338,971 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6272 nodes · 20539 edges · 369 communities (147 shown, 222 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1073 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `40dff216`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ProgressScreen.kt
- AppContainer.kt
- Cause
- GameActions
- ProgressViewModel.kt
- Components.kt
- RecordTest.kt
- Move
- Style
- GameViewModel
- PgnGame
- Step
- .parse
- Art
- EngineLine
- Side
- Expressions.kt
- Count
- Game
- Quiet
- assertthat
- StudyViewModel.kt
- getvalue
- AppTest
- UciEngine
- PieceType
- ChessForgeApp.kt
- Square
- EditorScreen.kt
- Chessboard.kt
- NewGameScreen.kt
- Position
- MoveReview
- .format
- Delight.kt
- Cue
- Piece
- ReviewRepository
- TwinLab.kt
- LabActions
- GameUiState
- Coach
- CoachWriter
- TwinRepository.kt
- SettingsScreen.kt
- Panels.kt
- LabViewModel.kt
- GameScreen
- Line
- GameRecord
- Coaching
- .runTest
- LibraryScreen.kt
- Installer.kt
- ProgressActions
- ScreensTest
- Analyst
- Updater
- ChessForgeTheme
- Deed
- PositionTest
- StudyRepository
- GameEntity.kt
- CoachTest
- .name
- Measure
- NamedOpening
- TrainActions
- UpdaterTest
- PracticeViewModel.kt
- .end
- HootArtist
- TimeControl
- BoardInput
- StudyActions
- PracticeUi
- PracticeViewModelTest
- Rig
- .leave
- JournalEntry
- CoachWriter.kt
- RecordViewModel
- Mood
- EndgameViewModel.kt
- BoardMarks
- Reminders.kt
- .new
- NotebookRepository
- StudyViewModelTest.kt
- .ui
- RemindersTest.kt
- EndgameActions
- TableArtist.kt
- Strategy
- JournalRepository
- PlayerModel
- LevelTest.kt
- Version
- TiltedView
- CoachWriterTest
- Settings.kt
- .parse
- planToday
- AcademyScreen.kt
- BoardStyle
- Charts.kt
- Reading.kt
- ComputerLevel
- GameResult
- PracticeEntities.kt
- Trait
- steps
- Screens
- MainActivity.kt
- RemindersInAppTest.kt
- PlayerModelTest
- ProgressActions
- README.md
- sample_people.py
- GameReview
- TeachingRepository.kt
- Ambush
- Reminder.kt
- Chessboard
- ReviewEntities.kt
- .read
- LabViewModelTest
- BoardArtist
- TestGames
- Updates.kt
- HootAliveTest.kt
- UciMessage
- EndgameViewModelTest
- knowledge.yml
- release.yml
- ChessForgeApplication.kt
- GameFiles
- PiecePainter.kt
- Benchmarks.kt
- Storage
- Made
- LabWindowsTest
- steps
- WindowsTest
- Journey.kt
- BoardDrawing.kt
- StyledCharacterTest
- BoardColors
- EndReason
- Phrasebook
- Milestone
- MistakesActions
- Measuring.kt
- checks.yml
- OwnMarks.kt
- TalkWriterTest
- OpeningsViewModel.kt
- NewGameTest.kt
- Tip
- .`a backup brings everything to another device`
- TwinCardTest.kt
- BoardPaletteTest
- ReviewTest
- StudyKind
- RetoldTest.kt
- JournalTheme
- UpdateJob.kt
- BoardFactsTest
- .parse
- TwinStorageTest
- .load
- Level
- Opponent
- steps
- tune.py
- ColorThemesTest
- BundledEngineTest.kt
- UpdatesTest
- PersistenceTest.kt
- OpeningsTest
- ChessForge: assessment and plan
- EndgameWindowsTest.kt
- .layout
- Portrait.kt
- ColorThemes.kt
- .lapse
- readFile
- reactionTo
- StudyWindowsTest.kt
- GameUiState.kt
- .`pictures of the boards`
- StorytellerTest
- OpeningsActions
- DefaultLifecycleObserver
- .draw
- ForgeColors.kt
- PerftTest
- FakeDevice
- Tab
- MoveTreeTest
- .load
- .tasks
- .traits
- The player model
- Roadmap
- ColorTheme
- Storyteller.kt
- ReminderJob.kt
- Estimate
- WarmUpTest
- include
- Drill
- Character
- LabPanel
- DragAndDropTarget
- hooks/knowledge.sh
- ReminderTime
- UpdateActions
- PrivacyTest.kt
- choices
- Persona
- Kind
- Arrival
- Question
- MeasureText.kt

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
- `Repeating the measurement` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `The idea` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt

## Import Cycles
- None detected.

## Communities (369 total, 222 thin omitted)

### Community 0 - "ProgressScreen.kt"
Cohesion: 0.07
Nodes (12): greeting(), Puns, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN (+4 more)

### Community 1 - "AppContainer.kt"
Cohesion: 0.04
Nodes (49): AppContainer, Past, improve(), AcademyActions, Academy, Course, Lesson, Ability (+41 more)

### Community 2 - "Cause"
Cohesion: 0.04
Nodes (50): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+42 more)

### Community 3 - "GameActions"
Cohesion: 0.04
Nodes (17): GameActions, ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), openingLine(), overviewText() (+9 more)

### Community 4 - "ProgressViewModel.kt"
Cohesion: 0.04
Nodes (25): GameRepository, played(), Rating, Goal, Kind, LEARN, PLAY, PRACTISE (+17 more)

### Community 5 - "Components.kt"
Cohesion: 0.07
Nodes (32): NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Strength(), Welcome(), EntryCard(), EntryScreen() (+24 more)

### Community 6 - "RecordTest.kt"
Cohesion: 0.05
Nodes (7): BackupContents, BackupException, Problem, NEWER, UNREADABLE, JournalTest, NotebookTest

### Community 7 - "Move"
Cohesion: 0.05
Nodes (32): IllegalMoveException, Move, MoveTree, Branch, positionKey(), OpeningTree, Repertoire, Entry (+24 more)

### Community 8 - "Style"
Cohesion: 0.06
Nodes (38): GameSummary, TwinState, Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER (+30 more)

### Community 9 - "GameViewModel"
Cohesion: 0.05
Nodes (16): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+8 more)

### Community 10 - "PgnGame"
Cohesion: 0.05
Nodes (10): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine, FetchNetwork (+2 more)

### Community 11 - "Step"
Cohesion: 0.06
Nodes (47): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+39 more)

### Community 12 - ".parse"
Cohesion: 0.08
Nodes (17): DeedTest, Habits, Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf() (+9 more)

### Community 13 - "Art"
Cohesion: 0.04
Nodes (54): Fallen(), GameOver(), Numbers(), resultArt(), SaidByHoot(), View, FRIENDS, OPPONENTS (+46 more)

### Community 14 - "EngineLine"
Cohesion: 0.09
Nodes (20): ChessEngine, EngineException, EngineLine, EngineStrength, Full, Limited, Score, Centipawns (+12 more)

### Community 15 - "Side"
Cohesion: 0.06
Nodes (26): Phase, ENDGAME, MIDDLEGAME, OPENING, material(), Structure, CastlingRights, Side (+18 more)

### Community 16 - "Expressions.kt"
Cohesion: 0.06
Nodes (23): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, Company(), opening() (+15 more)

### Community 17 - "Count"
Cohesion: 0.08
Nodes (22): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+14 more)

### Community 18 - "Game"
Cohesion: 0.08
Nodes (19): ComputerDecision, ClaimDraw, Play, Resign, ComputerOpponent, StockfishOpponent, Game, GameMode (+11 more)

### Community 19 - "Quiet"
Cohesion: 0.09
Nodes (31): RecordActions, PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), TwinCard(), twinDetail() (+23 more)

### Community 20 - "assertthat"
Cohesion: 0.09
Nodes (13): Random, Threat, captureBefore(), Evaluated, Fen, San, OpeningNames, Openings (+5 more)

### Community 21 - "StudyViewModel.kt"
Cohesion: 0.07
Nodes (24): SettingsRepository, Keys, Problems, Try, accuracy(), calibration(), Confidence, CERTAIN (+16 more)

### Community 22 - "getvalue"
Cohesion: 0.09
Nodes (5): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest

### Community 25 - "UciEngine"
Cohesion: 0.09
Nodes (6): UciEngine, StockfishIntegrationTest, UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 26 - "PieceType"
Cohesion: 0.06
Nodes (38): Capture, Haul, What, Exchange, Mixed, Nothing, Pawns, Piece (+30 more)

### Community 27 - "ChessForgeApp.kt"
Cohesion: 0.06
Nodes (22): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+14 more)

### Community 28 - "Square"
Cohesion: 0.10
Nodes (7): Witness, findLapse(), LapseFinder, TipFinder, WarmUp, Square, Ply

### Community 29 - "EditorScreen.kt"
Cohesion: 0.09
Nodes (28): EditorScreen(), Palette(), PaletteTile(), item(), LabDialog, COMMENT, SAVE, LabHeader() (+20 more)

### Community 30 - "Chessboard.kt"
Cohesion: 0.05
Nodes (4): Gaze, Hoot(), isTested(), towards()

### Community 31 - "NewGameScreen.kt"
Cohesion: 0.09
Nodes (18): rememberSaveEverything(), item(), Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen() (+10 more)

### Community 32 - "Position"
Cohesion: 0.10
Nodes (7): captured(), Exchange, Position, TerminalState, Checkmate, InsufficientMaterial, Stalemate

### Community 33 - "MoveReview"
Cohesion: 0.10
Nodes (20): Advice, MoveReview, Teacher, Thought, Advise, BeenHere, Moment, Nudge (+12 more)

### Community 34 - ".format"
Cohesion: 0.08
Nodes (7): Pgn, EndgamesTest, Judge, RepertoireTest, TrapsTest, line(), taskWords()

### Community 35 - "Delight.kt"
Cohesion: 0.09
Nodes (15): Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText(), Aside() (+7 more)

### Community 36 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 37 - "Piece"
Cohesion: 0.07
Nodes (24): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+16 more)

### Community 38 - "ReviewRepository"
Cohesion: 0.12
Nodes (6): ExampleRow, ReviewDao, Example, ReviewRepository, GameDecisions, JudgedMove

### Community 39 - "TwinLab.kt"
Cohesion: 0.10
Nodes (19): EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, Finished, main(), playGame(), Tally (+11 more)

### Community 41 - "GameUiState"
Cohesion: 0.13
Nodes (31): BrowseControls(), Captured(), ClockFace(), clockText(), drawOffer(), FriendCard(), gameButtons(), MoveCell() (+23 more)

### Community 42 - "Coach"
Cohesion: 0.11
Nodes (10): Coach, ComputerOpponent, Log, CoachState, Failed, Hint, Silent, Talk (+2 more)

### Community 44 - "TwinRepository.kt"
Cohesion: 0.12
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 45 - "SettingsScreen.kt"
Cohesion: 0.14
Nodes (21): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+13 more)

### Community 46 - "Panels.kt"
Cohesion: 0.10
Nodes (18): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+10 more)

### Community 47 - "LabViewModel.kt"
Cohesion: 0.11
Nodes (7): EngineUi, LabSource, Played, Saved, Setup, LabUi, LabViewModel

### Community 48 - "GameScreen"
Cohesion: 0.16
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 49 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 51 - "Coaching"
Cohesion: 0.09
Nodes (12): Memory, Fresh, LessonMove, LessonOver, Offer, Coaching, EVERYTHING, HINTS (+4 more)

### Community 52 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 53 - "LibraryScreen.kt"
Cohesion: 0.10
Nodes (10): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished(), EvidenceScreen(), ExampleCard() (+2 more)

### Community 54 - "Installer.kt"
Cohesion: 0.09
Nodes (11): AndroidInstaller, Confirm, Installer, InstallReceiver, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE (+3 more)

### Community 55 - "ProgressActions"
Cohesion: 0.15
Nodes (20): CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence(), Habits(), numbers() (+12 more)

### Community 56 - "ScreensTest"
Cohesion: 0.08
Nodes (14): TestApplication, ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+6 more)

### Community 57 - "Analyst"
Cohesion: 0.11
Nodes (9): Analyst, Key, Effort, LIVE, REVIEW, THREAT, TeacherTest, Memory (+1 more)

### Community 58 - "Updater"
Cohesion: 0.14
Nodes (10): Surroundings, Updater, UpdateState, Available, Checking, Downloading, Failed, Installing (+2 more)

### Community 60 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 62 - "StudyRepository"
Cohesion: 0.16
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 63 - "GameEntity.kt"
Cohesion: 0.12
Nodes (10): GameDao, GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord() (+2 more)

### Community 64 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 65 - ".name"
Cohesion: 0.09
Nodes (7): PonderTest, Counting, Indifferent, Counter, FakeEngine, FakeEngine, FakeEngine

### Community 66 - "Measure"
Cohesion: 0.07
Nodes (28): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+20 more)

### Community 67 - "NamedOpening"
Cohesion: 0.15
Nodes (12): NamedOpening, Continuation, NamedVariation, Variations, Famous, OwnOpenings, Tally, OwnOpeningsTest (+4 more)

### Community 68 - "TrainActions"
Cohesion: 0.13
Nodes (10): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+2 more)

### Community 70 - "PracticeViewModel.kt"
Cohesion: 0.14
Nodes (13): startOfDay(), PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding (+5 more)

### Community 71 - ".end"
Cohesion: 0.13
Nodes (5): PlayWindowsTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 72 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 73 - "TimeControl"
Cohesion: 0.15
Nodes (14): NewTwoPlayerGameRoute, PracticeRoute, HomeActions, TimeControl, ChallengeCard(), Friends(), HomeActions, HomeScreen() (+6 more)

### Community 76 - "PracticeUi"
Cohesion: 0.13
Nodes (9): buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeUi (+1 more)

### Community 79 - ".leave"
Cohesion: 0.12
Nodes (6): EditorRoute, EntryActions, NotesActions, Note, NotesActions, EntryActions

### Community 80 - "JournalEntry"
Cohesion: 0.11
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 81 - "CoachWriter.kt"
Cohesion: 0.07
Nodes (21): Alternative, Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY (+13 more)

### Community 83 - "Mood"
Cohesion: 0.07
Nodes (27): hintActs(), resultActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 84 - "EndgameViewModel.kt"
Cohesion: 0.15
Nodes (12): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+4 more)

### Community 85 - "BoardMarks"
Cohesion: 0.17
Nodes (8): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark, TalkWriter

### Community 86 - "Reminders.kt"
Cohesion: 0.14
Nodes (6): isLastReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, Reminders

### Community 87 - ".new"
Cohesion: 0.22
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 88 - "NotebookRepository"
Cohesion: 0.19
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 89 - "StudyViewModelTest.kt"
Cohesion: 0.23
Nodes (18): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+10 more)

### Community 90 - ".ui"
Cohesion: 0.31
Nodes (3): reactionTo(), ExpressionsTest, WindowsGameTest

### Community 92 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 93 - "TableArtist.kt"
Cohesion: 0.13
Nodes (3): rememberTableArtist(), TableArtist, Standing

### Community 95 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 96 - "JournalRepository"
Cohesion: 0.20
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 97 - "PlayerModel"
Cohesion: 0.20
Nodes (8): Baseline, Habit, PlayerModel, Skill, Trend, BETTER, WORSE, Weakness

### Community 99 - "Version"
Cohesion: 0.17
Nodes (6): objects(), readReleases(), Release, textOrNull(), Version, ReleaseTest

### Community 100 - "TiltedView"
Cohesion: 0.19
Nodes (3): BoardView, FlatView, TiltedView

### Community 102 - "Settings.kt"
Cohesion: 0.08
Nodes (14): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+6 more)

### Community 103 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 104 - "planToday"
Cohesion: 0.20
Nodes (13): Done, drill(), planAhead(), planToday(), Task, Learn, Play, Practise (+5 more)

### Community 105 - "AcademyScreen.kt"
Cohesion: 0.22
Nodes (14): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), AmbushesScreen() (+6 more)

### Community 106 - "BoardStyle"
Cohesion: 0.14
Nodes (15): palette(), toBoardStyle(), toMoveNotation(), toPieceSet(), BoardPalette, BoardStyle, MoveNotation, FIGURINES (+7 more)

### Community 107 - "Charts.kt"
Cohesion: 0.13
Nodes (9): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+1 more)

### Community 108 - "Reading.kt"
Cohesion: 0.20
Nodes (18): WinChance, isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing() (+10 more)

### Community 109 - "ComputerLevel"
Cohesion: 0.10
Nodes (15): TeachingStorageTest, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5 (+7 more)

### Community 110 - "GameResult"
Cohesion: 0.25
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 111 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 112 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 113 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 114 - "Screens"
Cohesion: 0.20
Nodes (13): actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination(), GameDestination(), GameRoute (+5 more)

### Community 119 - "README.md"
Cohesion: 0.12
Nodes (14): ChessForge, The knowledge base must always fit the code, Working here, On real devices, Things to try, Build, ChessForge, Knowledge base (+6 more)

### Community 120 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 121 - "GameReview"
Cohesion: 0.15
Nodes (6): GameReview, decodeLines(), encodeLines(), movesText(), readable(), toEntity()

### Community 122 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 123 - "Ambush"
Cohesion: 0.15
Nodes (4): Ambush, Ambushes, Entry, AmbushCardTest

### Community 124 - "Reminder.kt"
Cohesion: 0.17
Nodes (5): daysInARow(), isStillTimely(), nextReminder(), usualTime(), ReminderTest

### Community 125 - "Chessboard"
Cohesion: 0.18
Nodes (7): BoardDiagram(), boardView(), Chessboard(), pieceName(), PromotionPicker(), SquareNode(), SquareNodes()

### Community 126 - "ReviewEntities.kt"
Cohesion: 0.22
Nodes (6): FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity

### Community 131 - "Updates.kt"
Cohesion: 0.16
Nodes (3): Updates, Device, ReleaseFeed

### Community 133 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 135 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 136 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 137 - "ChessForgeApplication.kt"
Cohesion: 0.16
Nodes (8): ChessForgeApplication, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner, UpdaterOwner

### Community 139 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 144 - "steps"
Cohesion: 0.11
Nodes (18): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+10 more)

### Community 146 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 149 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 150 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 151 - "Phrasebook"
Cohesion: 0.20
Nodes (6): 6. AI coaching architecture, Built, Prepared: language-model text, Phrasebook, Deck, PhrasebookTest

### Community 152 - "Milestone"
Cohesion: 0.21
Nodes (8): Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER, RECOVERED, STREAK, MilestonesTest

### Community 154 - "Measuring.kt"
Cohesion: 0.27
Nodes (13): check(), decisions(), decode(), encode(), fit(), lapses(), main(), RatedGame (+5 more)

### Community 155 - "checks.yml"
Cohesion: 0.12
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 158 - "OpeningsViewModel.kt"
Cohesion: 0.24
Nodes (4): RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 160 - "Tip"
Cohesion: 0.29
Nodes (3): findTips(), Tip, StrategyTest

### Community 165 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 173 - "Level"
Cohesion: 0.15
Nodes (12): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, toDetail(), Detail (+4 more)

### Community 174 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 175 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 176 - "tune.py"
Cohesion: 0.18
Nodes (3): add(), hoot(), wood()

### Community 178 - "BundledEngineTest.kt"
Cohesion: 0.26
Nodes (3): BundledEngineTest, EngineSettings, BundledStockfish

### Community 180 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 182 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 186 - "ColorThemes.kt"
Cohesion: 0.33
Nodes (5): colors(), ColorThemeSample(), forge(), Tint, turned()

### Community 191 - "GameUiState.kt"
Cohesion: 0.22
Nodes (6): variationActs(), AmbushStage, AVOIDED, LURKING, SPRUNG, Variation

### Community 199 - "FakeDevice"
Cohesion: 0.22
Nodes (4): InstallAnswer, Declined, Failed, FakeDevice

### Community 200 - "Tab"
Cohesion: 0.22
Nodes (7): open(), Tab, GAMES, LEARN, PLAY, TRAIN, YOU

### Community 205 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 206 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 207 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 208 - "Storyteller.kt"
Cohesion: 0.44
Nodes (6): claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 212 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 213 - "Drill"
Cohesion: 0.33
Nodes (5): Drill, ENDGAMES, OPENINGS, PUZZLES, THINKING

### Community 215 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 216 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 218 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 219 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 225 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 226 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 227 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

## Knowledge Gaps
- **600 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+595 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1278 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **222 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Position` connect `Position` to `AppContainer.kt`, `Cause`, `ProgressViewModel.kt`, `Components.kt`, `RecordTest.kt`, `Move`, `Style`, `PgnGame`, `Step`, `.parse`, `EngineLine`, `Side`, `Game`, `assertthat`, `StudyViewModel.kt`, `getvalue`, `AppTest.kt`, `UciEngine`, `PieceType`, `ChessForgeApp.kt`, `Square`, `EditorScreen.kt`, `Chessboard.kt`, `MoveReview`, `.format`, `Piece`, `TwinLab.kt`, `GameUiState`, `CoachWriter`, `SettingsScreen.kt`, `Panels.kt`, `LabViewModel.kt`, `Line`, `GameRecord`, `Coaching`, `Analyst`, `ChessForgeTheme`, `GameEntity.kt`, `CoachTest`, `NamedOpening`, `PracticeViewModel.kt`, `BoardInput`, `PracticeUi`, `JournalEntry`, `CoachWriter.kt`, `.new`, `StudyViewModelTest.kt`, `ChessboardTest.kt`, `JournalRepository`, `CoachWriterTest`, `.parse`, `GameResult`, `Ambush`, `Chessboard`, `TestGames`, `UciMessage`, `Made`, `LabWindowsTest`, `StyledCharacterTest`, `Tip`, `ReviewTest`, `BundledEngineTest.kt`, `OpeningsTest`, `.lapse`, `readFile`, `GameUiState.kt`, `PerftTest`, `Storyteller.kt`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _600 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ProgressScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07346534653465346 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `ProgressScreen.kt`, `GameActions`, `ProgressViewModel.kt`, `Components.kt`, `RecordTest.kt`, `Move`, `GameViewModel`, `PgnGame`, `Step`, `EngineLine`, `Expressions.kt`, `Game`, `assertthat`, `StudyViewModel.kt`, `getvalue`, `AppTest.kt`, `PieceType`, `ChessForgeApp.kt`, `Square`, `EditorScreen.kt`, `Chessboard.kt`, `NewGameScreen.kt`, `Position`, `MoveReview`, `Piece`, `TwinLab.kt`, `LabActions`, `GameUiState`, `Coach`, `CoachWriter`, `SettingsScreen.kt`, `Panels.kt`, `LabViewModel.kt`, `GameScreen`, `Line`, `Coaching`, `.runTest`, `LibraryScreen.kt`, `Analyst`, `ChessForgeTheme`, `GameEntity.kt`, `CoachTest`, `NamedOpening`, `PracticeViewModel.kt`, `TimeControl`, `BoardInput`, `PracticeUi`, `PracticeViewModelTest`, `CoachWriter.kt`, `Mood`, `BoardMarks`, `NotebookRepository`, `.ui`, `ChessboardTest.kt`, `TiltedView`, `Reading.kt`, `ComputerLevel`, `GameResult`, `RemindersInAppTest.kt`, `GameReview`, `Ambush`, `Chessboard`, `.read`, `LabViewModelTest`, `BoardArtist`, `GameFiles`, `Made`, `BoardDrawing.kt`, `EndReason`, `Measuring.kt`, `OpeningsViewModel.kt`, `Tip`, `PersistenceTest.kt`, `OpeningsTest`, `GameUiState.kt`, `choices`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `AppContainer.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.04329004329004329 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `ProgressScreen.kt`, `AppContainer.kt`, `GameActions`, `ProgressViewModel.kt`, `Components.kt`, `RecordTest.kt`, `GameViewModel`, `PgnGame`, `Step`, `.parse`, `EngineLine`, `Side`, `Game`, `assertthat`, `StudyViewModel.kt`, `getvalue`, `AppTest.kt`, `UciEngine`, `PieceType`, `ChessForgeApp.kt`, `Square`, `EditorScreen.kt`, `Chessboard.kt`, `NewGameScreen.kt`, `Position`, `MoveReview`, `.format`, `Piece`, `TwinLab.kt`, `LabActions`, `GameUiState`, `Coach`, `CoachWriter`, `TwinRepository.kt`, `Panels.kt`, `LabViewModel.kt`, `Line`, `Coaching`, `Analyst`, `GameEntity.kt`, `.name`, `NamedOpening`, `PracticeViewModel.kt`, `BoardInput`, `StudyActions`, `PracticeUi`, `CoachWriter.kt`, `EndgameViewModel.kt`, `BoardMarks`, `.new`, `NotebookRepository`, `StudyViewModelTest.kt`, `EndgameActions`, `ChessboardTest.kt`, `Reading.kt`, `GameResult`, `GameReview`, `Ambush`, `Chessboard`, `TestGames`, `Made`, `LabWindowsTest`, `Measuring.kt`, `OwnMarks.kt`, `OpeningsViewModel.kt`, `Tip`, `BundledEngineTest.kt`, `PersistenceTest.kt`, `EndgameWindowsTest.kt`, `.lapse`, `reactionTo`, `StudyWindowsTest.kt`, `GameUiState.kt`, `OpeningsActions`, `MoveTreeTest`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `Cause` be split into smaller, more focused modules?**
  _Cohesion score 0.04493918779633065 - nodes in this community are weakly interconnected._