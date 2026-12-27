# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 402 files · ~357,238 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6741 nodes · 21968 edges · 408 communities (157 shown, 251 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1141 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `50321def`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- Components.kt
- Chessboard.kt
- Move
- assertthat
- Random
- AppContainer.kt
- ProgressScreen.kt
- MoveReview
- GameActions
- PracticeViewModel.kt
- Charts.kt
- LabUi
- Coaching
- PieceType
- Sound
- Step
- ChessForgeApp.kt
- Side
- Measure
- Art
- sounds.py
- ReviewRepository
- Coach
- Game
- AppTest
- Piece
- LabActions
- Reading.kt
- Lesson
- Backups.kt
- UciEngineTest
- Expressions.kt
- getvalue
- PgnGame
- TwinRepository.kt
- Square
- BoardColors
- ScreensTest.kt
- GameViewModel
- Cue
- Style
- Screens
- planToday
- GameRecord
- Outcome
- TrainViewModel.kt
- Trait
- Benchmarks.kt
- Count
- Updater
- AppTest.kt
- PlayWindowsTest.kt
- Settings.kt
- Try
- HomeViewModel.kt
- Example
- Line
- .runTest
- Take
- Cause
- SoundsInAppTest.kt
- Storage
- SettingsScreen.kt
- StudyActions
- GameSession
- ChessForgeTheme
- Measuring.kt
- Deed
- PositionTest
- GameEntity.kt
- ComputerLevel
- UpdaterTest
- steps
- CoachTest
- Progress
- TipFinder
- Academy.kt
- HootArtist
- MoveSoundTest.kt
- NewComputerGameScreen
- GameUiState
- Rig
- Call
- Chessboard
- BoardInput
- JournalRepository
- .ui
- RemindersTest.kt
- ColorThemesTest
- Judge
- Reminders.kt
- .new
- LabViewModel
- checks.yml
- UpdatesTest.kt
- Panels.kt
- Fen
- Strategy
- NotebookRepository
- CoachWriterTest
- Mood
- Updates.kt
- RemindersInAppTest.kt
- .name
- CoachPanel.kt
- GameReview
- PracticeEntities.kt
- TeachingRepository.kt
- UpdateSettings
- ExpressionsTest
- ProgressActions
- AcademyViewModel.kt
- MainActivity.kt
- PlayerModelTest
- StudyKind
- ReleaseTest
- Note
- EndgameActions
- ChessForgeApplication.kt
- BuildHostEngine
- EntryKind
- GameScreen
- steps
- BoardStyle
- GameFiles
- LabViewModelTest
- Version
- Capture
- JournalEntry
- Phrasebook
- README.md
- UciMessage
- EndgameScreen.kt
- EndgameViewModelTest
- knowledge.yml
- PiecePainter.kt
- HootAliveTest.kt
- Ply
- Twin
- .play
- WindowsTest
- sample_people.py
- Meaning
- Reminders
- RecordViewModel
- StudySoundsTest.kt
- SoundPlayerTest
- JournalTheme
- TwinState
- Experience
- solve
- EndgameViewModel
- Installer.kt
- OwnMarks.kt
- OpeningsViewModel.kt
- StyledCharacterTest
- .parse
- .`a backup brings everything to another device`
- RetoldTest.kt
- BoardPalette
- NewGameTest.kt
- UpdateJob.kt
- LapseFinder
- ReviewTest
- GameText.kt
- SoundPlayer.kt
- BoardFactsTest
- .parse
- TwinStorageTest
- Leanings.kt
- Studied
- ProfileTest
- Opponent
- steps
- VoiceTest
- OwnOpenings
- Ambush
- .leave
- GameLayout
- PersistenceTest.kt
- OpeningsTest
- StudyWindowsTest.kt
- AmbushCardTest.kt
- SoundPlayer
- .layout
- Portrait.kt
- Variations
- ChessForge: assessment and plan
- Stage
- .game
- EndgameWindowsTest.kt
- StorytellerTest
- OpeningsActions
- .draw
- Storyteller.kt
- .lapse
- .parseUci
- nextLesson
- Milestone
- LibraryViewModel
- TestGames
- PerftTest
- .tasks
- VariationsTest
- Roadmap
- ColorTheme
- EndgameStage
- TiltedBoardTest
- WarmUpTest
- CaptureAnimation
- Session
- .load
- TrapsTest
- Look
- TeachingStorageTest.kt
- Level
- Character
- version
- PracticeRoute
- DragAndDropTarget
- hooks/knowledge.sh
- JournalThemesTest
- .weights
- ReminderTime
- TaskTextTest
- on
- UpdateActions
- Kind
- LabSource
- Temper
- Question
- AmbushStage
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 301 edges
2. `Position` - 282 edges
3. `Side` - 262 edges
4. `Square` - 184 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Art` - 91 edges
8. `Quiet()` - 91 edges
9. `EngineLine` - 87 edges
10. `ComputerLevel` - 87 edges

## Surprising Connections (you probably didn't know these)
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt
- `4. Screens and navigation` --references--> `TiltedView`  [INFERRED]
  docs/ASSESSMENT.md → ui/board/src/main/kotlin/com/chessforge/board/BoardView.kt
- `Prepared: language-model text` --references--> `Findings`  [INFERRED]
  docs/ASSESSMENT.md → ui/coach/src/main/kotlin/com/chessforge/coach/Storyteller.kt

## Import Cycles
- None detected.

## Communities (408 total, 251 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.06
Nodes (7): item(), LicencesScreen(), forge(), ForgeBackground(), GameButton, ViewSwitch(), GameMetrics

### Community 1 - "Components.kt"
Cohesion: 0.04
Nodes (53): TrainActions, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Next(), reason() (+45 more)

### Community 2 - "Chessboard.kt"
Cohesion: 0.03
Nodes (28): Company(), Finished(), CapturePreview(), Confetti(), isCalm(), Paper, ProgressLine(), Stars() (+20 more)

### Community 3 - "Move"
Cohesion: 0.04
Nodes (35): captured(), Exchange, IllegalMoveException, Move, Position, TerminalState, Checkmate, InsufficientMaterial (+27 more)

### Community 4 - "assertthat"
Cohesion: 0.06
Nodes (20): WinChance, Evaluated, JournalTest, StudyStorageTest, ChessEngine, EngineException, EngineLine, EngineStrength (+12 more)

### Community 5 - "Random"
Cohesion: 0.05
Nodes (34): BundledEngineTest, Random, TeacherTest, Memory, SearchLimits, EngineLauncher, EngineTransport, ProcessLauncher (+26 more)

### Community 6 - "AppContainer.kt"
Cohesion: 0.05
Nodes (18): GameRepository, Academy, Endgame, Goal, DRAW, MATE, QUEEN, OpeningNames (+10 more)

### Community 7 - "ProgressScreen.kt"
Cohesion: 0.06
Nodes (49): RecordActions, Rating, Span, MONTH, WEEK, CharacterCard(), tasteNumbers(), EvidenceScreen() (+41 more)

### Community 8 - "MoveReview"
Cohesion: 0.08
Nodes (11): MoveReview, BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, CoachWriter (+3 more)

### Community 9 - "GameActions"
Cohesion: 0.04
Nodes (4): GameActions, handleShortcut(), GameActions, NoActions

### Community 10 - "PracticeViewModel.kt"
Cohesion: 0.06
Nodes (22): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+14 more)

### Community 11 - "Charts.kt"
Cohesion: 0.04
Nodes (14): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+6 more)

### Community 12 - "LabUi"
Cohesion: 0.06
Nodes (12): MoveTree, Pgn, Branch, NamedOpening, OpeningTree, OpeningTreeTest, reactionTo(), EngineUi (+4 more)

### Community 13 - "Coaching"
Cohesion: 0.07
Nodes (32): Memory, Fresh, Teacher, Thought, Advise, LessonMove, LessonOver, Moment (+24 more)

### Community 14 - "PieceType"
Cohesion: 0.05
Nodes (50): Advice, Alternative, Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK (+42 more)

### Community 15 - "Sound"
Cohesion: 0.05
Nodes (42): clockSound(), Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+34 more)

### Community 16 - "Step"
Cohesion: 0.06
Nodes (33): WarmUp, Look, Asleep, Castling, Centre, Checks, Exchange, Forcing (+25 more)

### Community 17 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 18 - "Side"
Cohesion: 0.06
Nodes (29): Phase, ENDGAME, MIDDLEGAME, OPENING, Standing, Degree, CLEAR, EVEN (+21 more)

### Community 19 - "Measure"
Cohesion: 0.07
Nodes (37): Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+29 more)

### Community 20 - "Art"
Cohesion: 0.04
Nodes (53): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), View, FRIENDS, OPPONENTS (+45 more)

### Community 21 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 22 - "ReviewRepository"
Cohesion: 0.09
Nodes (19): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, CountRow, ExampleRow (+11 more)

### Community 23 - "Coach"
Cohesion: 0.07
Nodes (18): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Coach, Log (+10 more)

### Community 24 - "Game"
Cohesion: 0.09
Nodes (14): ComputerOpponent, ComputerDecision, ClaimDraw, Play, Resign, ComputerOpponent, StockfishOpponent, Game (+6 more)

### Community 26 - "Piece"
Cohesion: 0.05
Nodes (33): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+25 more)

### Community 27 - "LabActions"
Cohesion: 0.06
Nodes (10): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), LabPanel, ENGINE, MOVES (+2 more)

### Community 28 - "Reading.kt"
Cohesion: 0.09
Nodes (27): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+19 more)

### Community 29 - "Lesson"
Cohesion: 0.08
Nodes (33): Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE, ENDGAMES, OPENINGS (+25 more)

### Community 30 - "Backups.kt"
Cohesion: 0.05
Nodes (8): PrivacyTest, BackupContents, BackupException, Problem, NEWER, UNREADABLE, runOut(), ReminderJob

### Community 31 - "UciEngineTest"
Cohesion: 0.09
Nodes (5): StockfishIntegrationTest, UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 32 - "Expressions.kt"
Cohesion: 0.08
Nodes (13): hintActs(), isHeard(), opening(), overviewActs(), resultActs(), reviewActs(), toOwnMove(), toTheirMove() (+5 more)

### Community 33 - "getvalue"
Cohesion: 0.11
Nodes (5): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest

### Community 34 - "PgnGame"
Cohesion: 0.09
Nodes (7): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, ImportViewModel

### Community 35 - "TwinRepository.kt"
Cohesion: 0.10
Nodes (8): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository, choices(), decisionsOf()

### Community 36 - "Square"
Cohesion: 0.12
Nodes (10): Square, contrastTo(), coordinates(), outline(), squares(), tint(), BoardGeometry, BoardView (+2 more)

### Community 37 - "BoardColors"
Cohesion: 0.05
Nodes (42): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+34 more)

### Community 38 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 39 - "GameViewModel"
Cohesion: 0.07
Nodes (7): GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 40 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 41 - "Style"
Cohesion: 0.10
Nodes (25): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+17 more)

### Community 42 - "Screens"
Cohesion: 0.10
Nodes (17): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+9 more)

### Community 43 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 44 - "GameRecord"
Cohesion: 0.14
Nodes (4): decodeLines(), encodeLines(), ReviewStorageTest, GameRecord

### Community 45 - "Outcome"
Cohesion: 0.12
Nodes (12): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+4 more)

### Community 46 - "TrainViewModel.kt"
Cohesion: 0.10
Nodes (16): Problems, Entry, startOfDay(), Judgement, judgement(), HESITANT, OVERCONFIDENT, SOUND (+8 more)

### Community 47 - "Trait"
Cohesion: 0.07
Nodes (25): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+17 more)

### Community 48 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 49 - "Count"
Cohesion: 0.11
Nodes (22): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+14 more)

### Community 50 - "Updater"
Cohesion: 0.13
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 52 - "PlayWindowsTest.kt"
Cohesion: 0.11
Nodes (13): NewTwoPlayerGameRoute, TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS, TimeControl, PlayWindowsTest (+5 more)

### Community 53 - "Settings.kt"
Cohesion: 0.07
Nodes (14): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, PieceStyle, CLASSIC (+6 more)

### Community 54 - "Try"
Cohesion: 0.12
Nodes (7): Estimate, Diary, Stretch, Norm, Try, LookBackTest, title()

### Community 55 - "HomeViewModel.kt"
Cohesion: 0.13
Nodes (16): HomeActions, GameSummary, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+8 more)

### Community 56 - "Example"
Cohesion: 0.10
Nodes (13): MistakesActions, Example, Mastery, LEARNING, MASTERED, NEW, RELIABLE, EntryCard() (+5 more)

### Community 57 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 58 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 59 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 60 - "Cause"
Cohesion: 0.08
Nodes (25): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+17 more)

### Community 61 - "SoundsInAppTest.kt"
Cohesion: 0.13
Nodes (5): SoundsInAppTest, SoundMode, ALL, GAME, OFF

### Community 62 - "Storage"
Cohesion: 0.10
Nodes (3): ChessForgeDatabase, GameDao, Storage

### Community 63 - "SettingsScreen.kt"
Cohesion: 0.18
Nodes (21): Settings, BoardSection(), Captures(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look() (+13 more)

### Community 64 - "StudyActions"
Cohesion: 0.09
Nodes (7): buttons(), helpLabel(), StudyActions, StudyHeader(), studyName(), StudyScreen(), NoStudyActions

### Community 65 - "GameSession"
Cohesion: 0.13
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 67 - "Measuring.kt"
Cohesion: 0.10
Nodes (12): check(), decisions(), decode(), encode(), fit(), lapses(), main(), RatedGame (+4 more)

### Community 68 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 70 - "GameEntity.kt"
Cohesion: 0.09
Nodes (25): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 71 - "ComputerLevel"
Cohesion: 0.13
Nodes (14): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+6 more)

### Community 73 - "steps"
Cohesion: 0.07
Nodes (31): FOLDERS, TASK, folders, key, part, task, jobs, map (+23 more)

### Community 74 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 75 - "Progress"
Cohesion: 0.18
Nodes (8): PracticeRepository, Attempt, Exercise, Progress, queue(), retention(), PracticeTest, MistakesTest

### Community 76 - "TipFinder"
Cohesion: 0.17
Nodes (4): findTips(), Tip, TipFinder, StrategyTest

### Community 77 - "Academy.kt"
Cohesion: 0.15
Nodes (16): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+8 more)

### Community 78 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 80 - "NewComputerGameScreen"
Cohesion: 0.15
Nodes (19): PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), Choices(), ClockChoice(), CoachingChoice() (+11 more)

### Community 81 - "GameUiState"
Cohesion: 0.19
Nodes (21): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), GameHeader(), MoveCell() (+13 more)

### Community 83 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 84 - "Chessboard"
Cohesion: 0.16
Nodes (8): arrows(), ground(), rings(), BoardDiagram(), Chessboard(), rememberTableArtist(), TableArtist, Standing

### Community 86 - "JournalRepository"
Cohesion: 0.18
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 90 - "Judge"
Cohesion: 0.14
Nodes (5): `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`(), EndgamesTest, Judge

### Community 91 - "Reminders.kt"
Cohesion: 0.13
Nodes (11): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+3 more)

### Community 92 - ".new"
Cohesion: 0.23
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 94 - "checks.yml"
Cohesion: 0.09
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, permissions, contents (+8 more)

### Community 96 - "Panels.kt"
Cohesion: 0.17
Nodes (16): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin (+8 more)

### Community 97 - "Fen"
Cohesion: 0.12
Nodes (7): PuzzleAgreementTest, Agreement, main(), Puzzle, score(), Fen, FenException

### Community 98 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 99 - "NotebookRepository"
Cohesion: 0.19
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 101 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 102 - "Updates.kt"
Cohesion: 0.13
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 104 - ".name"
Cohesion: 0.09
Nodes (4): Indifferent, Counter, FakeEngine, FakeEngine

### Community 105 - "CoachPanel.kt"
Cohesion: 0.22
Nodes (18): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+10 more)

### Community 106 - "GameReview"
Cohesion: 0.13
Nodes (4): GameReview, movesText(), readable(), toEntity()

### Community 107 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 108 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 109 - "UpdateSettings"
Cohesion: 0.14
Nodes (16): UpdateMode, AUTOMATIC, OFF, TELL, Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED (+8 more)

### Community 112 - "AcademyViewModel.kt"
Cohesion: 0.19
Nodes (10): AcademyActions, AcademyActions, AcademyScreen(), CourseCard(), Lessons(), status(), AcademyUi, AcademyViewModel (+2 more)

### Community 115 - "StudyKind"
Cohesion: 0.10
Nodes (20): marks(), StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON (+12 more)

### Community 116 - "ReleaseTest"
Cohesion: 0.16
Nodes (4): objects(), readReleases(), textOrNull(), ReleaseTest

### Community 117 - "Note"
Cohesion: 0.14
Nodes (5): EditorRoute, NotesActions, Note, NotebookTest, NotesActions

### Community 118 - "EndgameActions"
Cohesion: 0.15
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 119 - "ChessForgeApplication.kt"
Cohesion: 0.15
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 121 - "EntryKind"
Cohesion: 0.13
Nodes (11): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, EntryViewModel (+3 more)

### Community 122 - "GameScreen"
Cohesion: 0.30
Nodes (4): GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 123 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 128 - "Version"
Cohesion: 0.14
Nodes (9): AndroidInstaller, Installer, Version, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY (+1 more)

### Community 129 - "Capture"
Cohesion: 0.32
Nodes (6): Actor, Capture, Scene, Circle, Spark, Motion

### Community 131 - "Phrasebook"
Cohesion: 0.18
Nodes (4): Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 132 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Working here, Build, ChessForge, Knowledge base, Layout, Licences (+4 more)

### Community 133 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 134 - "EndgameScreen.kt"
Cohesion: 0.20
Nodes (12): EditorScreen(), Palette(), PaletteTile(), buttons(), cardContent(), EndgameScreen(), goalText(), BoardTouch (+4 more)

### Community 136 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 137 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 139 - "Ply"
Cohesion: 0.22
Nodes (3): Witness, DeedTest, Ply

### Community 140 - "Twin"
Cohesion: 0.23
Nodes (3): Habits, Choice, Twin

### Community 143 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 144 - "Meaning"
Cohesion: 0.18
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 145 - "Reminders"
Cohesion: 0.22
Nodes (3): played(), Reminders, playTune()

### Community 146 - "RecordViewModel"
Cohesion: 0.18
Nodes (3): readFile(), RecordViewModel, Everything

### Community 151 - "Experience"
Cohesion: 0.22
Nodes (8): Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), suggestLevel(), LevelTest

### Community 152 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 153 - "EndgameViewModel"
Cohesion: 0.27
Nodes (3): Thinking, EndgameUi, EndgameViewModel

### Community 154 - "Installer.kt"
Cohesion: 0.16
Nodes (5): InstallAnswer, Confirm, Declined, Failed, InstallReceiver

### Community 156 - "OpeningsViewModel.kt"
Cohesion: 0.24
Nodes (4): RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 161 - "BoardPalette"
Cohesion: 0.18
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 164 - "LapseFinder"
Cohesion: 0.30
Nodes (3): findLapse(), Lapse, LapseFinder

### Community 166 - "GameText.kt"
Cohesion: 0.30
Nodes (12): drawOffer(), notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+4 more)

### Community 171 - "Leanings.kt"
Cohesion: 0.40
Nodes (9): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+1 more)

### Community 172 - "Studied"
Cohesion: 0.31
Nodes (9): dueLessons(), Studied, AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage() (+1 more)

### Community 174 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 175 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 178 - "OwnOpenings"
Cohesion: 0.32
Nodes (3): OwnOpenings, OwnOpeningsTest, Lore

### Community 179 - "Ambush"
Cohesion: 0.23
Nodes (3): Ambush, Ambushes, Entry

### Community 181 - "GameLayout"
Cohesion: 0.36
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 182 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 189 - "Variations"
Cohesion: 0.33
Nodes (5): NamedVariation, Variations, Famous, Noticed, WindowsCoachTest

### Community 190 - "ChessForge: assessment and plan"
Cohesion: 0.18
Nodes (11): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+3 more)

### Community 191 - "Stage"
Cohesion: 0.18
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 197 - "Storyteller.kt"
Cohesion: 0.38
Nodes (6): claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 201 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 202 - "LibraryViewModel"
Cohesion: 0.27
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 207 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 208 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 209 - "EndgameStage"
Cohesion: 0.25
Nodes (9): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+1 more)

### Community 212 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 221 - "Level"
Cohesion: 0.29
Nodes (6): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE

### Community 222 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 223 - "version"
Cohesion: 0.29
Nodes (7): version, on, workflow_dispatch, description, required, type, inputs

### Community 226 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 228 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 229 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 231 - "on"
Cohesion: 0.33
Nodes (6): on, pull_request, push, workflow_dispatch, branches, branches

### Community 234 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 235 - "LabSource"
Cohesion: 0.40
Nodes (4): LabSource, Played, Saved, Setup

### Community 236 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 237 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 238 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 240 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **682 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+677 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1423 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **251 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Position` connect `Move` to `GamePanels.kt`, `Chessboard.kt`, `assertthat`, `Random`, `AppContainer.kt`, `MoveReview`, `PracticeViewModel.kt`, `LabUi`, `Coaching`, `PieceType`, `Step`, `ChessForgeApp.kt`, `Side`, `Coach`, `Game`, `Piece`, `Backups.kt`, `UciEngineTest`, `getvalue`, `PgnGame`, `Square`, `ScreensTest.kt`, `GameRecord`, `HomeViewModel.kt`, `Line`, `SettingsScreen.kt`, `ChessForgeTheme`, `GameEntity.kt`, `CoachTest`, `Progress`, `TipFinder`, `Academy.kt`, `MoveSoundTest.kt`, `GameUiState`, `Chessboard`, `BoardInput`, `JournalRepository`, `Judge`, `.new`, `Panels.kt`, `Fen`, `CoachWriterTest`, `StudyKind`, `ChessboardTest.kt`, `JournalEntry`, `UciMessage`, `EndgameScreen.kt`, `Ply`, `Twin`, `StyledCharacterTest`, `.parse`, `LapseFinder`, `ReviewTest`, `OwnOpenings`, `Ambush`, `OpeningsTest`, `Variations`, `Storyteller.kt`, `TestGames`, `VariationsTest`, `Session`, `TrapsTest`, `Look`?**
  _High betweenness centrality (0.116) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _682 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0644307982994804 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `GamePanels.kt`, `Chessboard.kt`, `Move`, `assertthat`, `Random`, `AppContainer.kt`, `MoveReview`, `PracticeViewModel.kt`, `Charts.kt`, `LabUi`, `Coaching`, `PieceType`, `Step`, `ChessForgeApp.kt`, `Coach`, `Game`, `Piece`, `LabActions`, `Reading.kt`, `Backups.kt`, `Expressions.kt`, `getvalue`, `PgnGame`, `TwinRepository.kt`, `Square`, `ScreensTest.kt`, `AppTest.kt`, `PlayWindowsTest.kt`, `Line`, `.runTest`, `Storage`, `SettingsScreen.kt`, `GameSession`, `ChessForgeTheme`, `Measuring.kt`, `GameEntity.kt`, `CoachTest`, `TipFinder`, `Academy.kt`, `MoveSoundTest.kt`, `GameUiState`, `Chessboard`, `BoardInput`, `.ui`, `.new`, `Panels.kt`, `Fen`, `NotebookRepository`, `RemindersInAppTest.kt`, `CoachPanel.kt`, `GameReview`, `ExpressionsTest`, `GameScreen`, `GameFiles`, `ChessboardTest.kt`, `LabViewModelTest`, `Ply`, `OpeningsViewModel.kt`, `LapseFinder`, `GameText.kt`, `OwnOpenings`, `Ambush`, `PersistenceTest.kt`, `OpeningsTest`, `Variations`, `Look`, `TeachingStorageTest.kt`?**
  _High betweenness centrality (0.104) - this node is a cross-community bridge._
- **Should `Components.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.04198320671731307 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `Chessboard.kt`, `assertthat`, `Random`, `AppContainer.kt`, `MoveReview`, `GameActions`, `PracticeViewModel.kt`, `LabUi`, `Coaching`, `PieceType`, `Step`, `ChessForgeApp.kt`, `Side`, `Coach`, `Game`, `Piece`, `LabActions`, `Reading.kt`, `Backups.kt`, `UciEngineTest`, `getvalue`, `PgnGame`, `TwinRepository.kt`, `Square`, `GameViewModel`, `GameRecord`, `AppTest.kt`, `Line`, `StudyActions`, `GameSession`, `Measuring.kt`, `GameEntity.kt`, `TipFinder`, `Academy.kt`, `MoveSoundTest.kt`, `NewComputerGameScreen`, `GameUiState`, `Chessboard`, `BoardInput`, `Judge`, `.new`, `LabViewModel`, `Panels.kt`, `Fen`, `NotebookRepository`, `.name`, `StudyKind`, `EndgameActions`, `ChessboardTest.kt`, `EndgameScreen.kt`, `Ply`, `Twin`, `.play`, `EndgameViewModel`, `OwnMarks.kt`, `OpeningsViewModel.kt`, `StyledCharacterTest`, `Ambush`, `PersistenceTest.kt`, `StudyWindowsTest.kt`, `Stage`, `EndgameWindowsTest.kt`, `OpeningsActions`, `.parseUci`, `Session`, `Look`, `LabSource`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Should `Chessboard.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.032646834477498096 - nodes in this community are weakly interconnected._