# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 396 files · ~346,220 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6556 nodes · 21371 edges · 377 communities (152 shown, 225 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1125 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `667b40ce`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- EngineLine
- Move
- Cause
- ComputerLevel
- Square
- GameScreen.kt
- ProgressViewModel.kt
- LabViewModel.kt
- GameActions
- AcademyScreen.kt
- Chessboard.kt
- Sound
- MoveReview
- Components.kt
- Art
- AppContainer.kt
- NotebookRepository
- getvalue
- Panels.kt
- Twin
- ReviewRepository
- ProgressScreen.kt
- Step
- assertthat
- SettingsScreen.kt
- AppTest.kt
- AppTest
- Measure
- sounds.py
- StudyViewModel.kt
- ChessboardTest.kt
- Count
- StudyViewModelTest.kt
- PieceType
- ChessForgeApp.kt
- RecordScreen.kt
- Game
- OpeningGuide
- EndgameViewModel
- CoachCard.kt
- Cue
- Expressions.kt
- .load
- Chessboard
- UciEngine
- GameViewModel
- WindowsTest
- BoardColors
- TwinRepository.kt
- Trap
- RecordViewModel.kt
- Updates.kt
- GamePanels.kt
- Outcome
- materialtheme
- Side
- Piece
- GameEntity.kt
- CoachPanel.kt
- .runTest
- HootAliveTest.kt
- Backups.kt
- GameSession
- Coach
- GameRecord
- Updater
- PracticeViewModel.kt
- UpdaterTest
- EndgameScreen.kt
- ScreensTest
- .parse
- SearchLimits
- OpeningsScreen.kt
- Deed
- Screens
- planToday
- .parse
- CoachTest
- StudyKind
- ProcessLauncher
- .parseUci
- HomeScreen.kt
- Take
- PracticeScreen.kt
- HootArtist
- Hoot
- ColorThemesTest
- JournalRepository
- PracticeViewModelTest
- BoardArtist
- PlayWindowsTest.kt
- Settings.kt
- RetoldTest.kt
- JournalScreen.kt
- Strategy
- BoardInput
- CoachWriterTest
- Mood
- BuildHostEngine
- .new
- TiltedView
- SoundsInAppTest.kt
- ReminderMode
- PracticeEntities.kt
- Trait
- .ui
- RemindersInAppTest.kt
- PlayerModelTest
- UpdatesTest.kt
- SoundPlayerTest.kt
- StyledCharacterTest
- Reminders.kt
- GameReview
- Reading.kt
- TeachingRepository.kt
- steps
- ProgressActions
- ChessForgeApplication.kt
- Updater.kt
- PiecePainter.kt
- SoundPlayer.kt
- Storage
- EntryKind
- .read
- LabViewModelTest
- checks.yml
- GameFiles
- release.yml
- BoardDiagram
- Coaching
- Benchmarks.kt
- Reminders
- SettingsRepository
- TwinState
- UciMessage
- MistakesScreen
- sample_people.py
- ReviewTest
- Measuring.kt
- EndReason
- Installer.kt
- tests
- HomeActions
- Random
- NewGameTest.kt
- StudySoundsTest.kt
- GameScreen
- ReleaseTest
- TalkWriterTest.kt
- JournalTheme
- Phrasebook
- .`a backup brings everything to another device`
- StockfishIntegrationTest
- RemindersTest
- BoardPalette
- .leave
- TiltedBoardTest.kt
- TwinLab.kt
- README.md
- Hinge
- steps
- knowledge.yml
- TestGames
- TwinStorageTest
- GameSoundsTest
- ChessForge: assessment and plan
- steps
- EngineTransport.kt
- Question
- .line
- PersistenceTest.kt
- GameText.kt
- .layout
- .lapse
- OpeningsTest
- .game
- StorytellerTest
- StrategyTest
- PerftTest
- Milestone
- reactionTo
- AmbushCardTest.kt
- Tab
- ProfileGenerator.kt
- PromotionPicker
- .write
- Example
- .traits
- The player model
- Roadmap
- Journey.kt
- ReminderJob.kt
- .of
- WarmUpTest
- .tasks
- VariationsTest
- OwnMarks
- Ambushes
- Character
- LabPanel
- ChessForge
- Meaning
- hooks/knowledge.sh
- Degree
- Kind
- ReminderTime
- .game
- UpdateActions
- .`entries are kept, changed and deleted by nobody but the player`
- Persona
- Kind
- Arrival
- knowledge.sh script
- Temper
- Goal
- Question
- AmbushStage
- SideChoice
- MeasureText.kt

## God Nodes (most connected - your core abstractions)
1. `Move` - 295 edges
2. `Position` - 276 edges
3. `Side` - 259 edges
4. `Square` - 179 edges
5. `Game` - 160 edges
6. `GameMode` - 99 edges
7. `Art` - 91 edges
8. `Quiet()` - 90 edges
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

## Communities (377 total, 225 thin omitted)

### Community 0 - "EngineLine"
Cohesion: 0.04
Nodes (34): Analyst, Key, Effort, LIVE, REVIEW, THREAT, WinChance, Evaluated (+26 more)

### Community 1 - "Move"
Cohesion: 0.05
Nodes (27): Exchange, Structure, IllegalMoveException, Move, MoveTree, Branch, Position, TerminalState (+19 more)

### Community 2 - "Cause"
Cohesion: 0.04
Nodes (44): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+36 more)

### Community 3 - "ComputerLevel"
Cohesion: 0.04
Nodes (58): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+50 more)

### Community 4 - "Square"
Cohesion: 0.06
Nodes (46): Advice, Alternative, Threat, captureBefore(), Witness, findLapse(), Lapse, LapseFinder (+38 more)

### Community 5 - "GameScreen.kt"
Cohesion: 0.04
Nodes (28): Company(), EditorScreen(), Palette(), PaletteTile(), LabDialog, COMMENT, SAVE, LabHeader() (+20 more)

### Community 6 - "ProgressViewModel.kt"
Cohesion: 0.05
Nodes (52): AcademyActions, Academy, Course, Lesson, Span, MONTH, WEEK, Goal (+44 more)

### Community 7 - "LabViewModel.kt"
Cohesion: 0.05
Nodes (23): readFile(), NamedOpening, OpeningNames, Openings, Continuation, OpeningTree, NamedVariation, Variations (+15 more)

### Community 8 - "GameActions"
Cohesion: 0.04
Nodes (4): GameActions, handleShortcut(), GameActions, NoActions

### Community 9 - "AcademyScreen.kt"
Cohesion: 0.06
Nodes (22): BoardGalleryTest, AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status() (+14 more)

### Community 10 - "Chessboard.kt"
Cohesion: 0.03
Nodes (6): rememberHinge(), Motion, rememberMotion(), isTested(), portrait(), style()

### Community 11 - "Sound"
Cohesion: 0.04
Nodes (43): ComponentSoundsTest, Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+35 more)

### Community 12 - "MoveReview"
Cohesion: 0.09
Nodes (13): Standing, MoveReview, NotYet, Predicted, BoardMarks, Mark, DANGER, FOCUS (+5 more)

### Community 13 - "Components.kt"
Cohesion: 0.07
Nodes (35): Found(), ImportScreen(), problem(), WhoAreYou(), ImportState, Fallen(), GameOver(), Numbers() (+27 more)

### Community 14 - "Art"
Cohesion: 0.04
Nodes (50): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Art, BACK, BOOKS (+42 more)

### Community 15 - "AppContainer.kt"
Cohesion: 0.06
Nodes (13): GameRepository, GameSummary, RepertoireLine, daysInARow(), KeptLine, OpeningsUi, OpeningsViewModel, LibraryState (+5 more)

### Community 16 - "NotebookRepository"
Cohesion: 0.06
Nodes (12): PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest, NotebookDao, NotebookRepository (+4 more)

### Community 17 - "getvalue"
Cohesion: 0.04
Nodes (11): rememberSaveEverything(), Bar, column(), curve(), Form, COLUMNS, LINE, RANGES (+3 more)

### Community 18 - "Panels.kt"
Cohesion: 0.06
Nodes (19): LabActions, color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken() (+11 more)

### Community 19 - "Twin"
Cohesion: 0.08
Nodes (22): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Evidence (+14 more)

### Community 20 - "ReviewRepository"
Cohesion: 0.09
Nodes (15): CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+7 more)

### Community 21 - "ProgressScreen.kt"
Cohesion: 0.11
Nodes (36): CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence(), Habits(), numbers() (+28 more)

### Community 22 - "Step"
Cohesion: 0.06
Nodes (35): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+27 more)

### Community 23 - "assertthat"
Cohesion: 0.07
Nodes (7): Fen, FenException, San, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`(), TaskTextTest

### Community 24 - "SettingsScreen.kt"
Cohesion: 0.09
Nodes (27): Settings, rememberAsking(), ReminderQuestion(), ReminderSettings(), write(), BoardSection(), Cell(), Choices() (+19 more)

### Community 27 - "Measure"
Cohesion: 0.07
Nodes (35): Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+27 more)

### Community 28 - "sounds.py"
Cohesion: 0.06
Nodes (36): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+28 more)

### Community 29 - "StudyViewModel.kt"
Cohesion: 0.08
Nodes (25): Problems, Diary, queue(), startOfDay(), Try, accuracy(), calibration(), Confidence (+17 more)

### Community 31 - "Count"
Cohesion: 0.08
Nodes (20): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+12 more)

### Community 32 - "StudyViewModelTest.kt"
Cohesion: 0.08
Nodes (22): StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`() (+14 more)

### Community 33 - "PieceType"
Cohesion: 0.07
Nodes (38): captured(), Haul, What, Exchange, Mixed, Nothing, Pawns, Piece (+30 more)

### Community 34 - "ChessForgeApp.kt"
Cohesion: 0.06
Nodes (24): AmbushesRoute, EditorRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute (+16 more)

### Community 35 - "RecordScreen.kt"
Cohesion: 0.10
Nodes (21): RecordActions, Rating, change(), LookBack, Stretch, Back(), Compared(), KnowledgeCard() (+13 more)

### Community 36 - "Game"
Cohesion: 0.10
Nodes (12): ComputerDecision, ClaimDraw, Play, Resign, Game, GameMode, Imported, Character (+4 more)

### Community 37 - "OpeningGuide"
Cohesion: 0.10
Nodes (19): Memory, Fresh, Teacher, Thought, Advise, LessonMove, LessonOver, Moment (+11 more)

### Community 38 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 39 - "CoachCard.kt"
Cohesion: 0.10
Nodes (15): Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText(), Aside() (+7 more)

### Community 40 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 41 - "Expressions.kt"
Cohesion: 0.09
Nodes (10): hintActs(), opening(), resultActs(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction (+2 more)

### Community 42 - ".load"
Cohesion: 0.09
Nodes (5): AmbushTest, EndgamesTest, Judge, RepertoireTest, TrapsTest

### Community 43 - "Chessboard"
Cohesion: 0.17
Nodes (4): BoardStyle, Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 44 - "UciEngine"
Cohesion: 0.13
Nodes (6): EngineLauncher, UciEngine, UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 45 - "GameViewModel"
Cohesion: 0.08
Nodes (7): GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 46 - "WindowsTest"
Cohesion: 0.08
Nodes (12): Stage, AlmostRight, Checking, Done, Predicting, Reading, Sure, Thinking (+4 more)

### Community 47 - "BoardColors"
Cohesion: 0.06
Nodes (36): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+28 more)

### Community 48 - "TwinRepository.kt"
Cohesion: 0.12
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 49 - "Trap"
Cohesion: 0.11
Nodes (21): Warning, TrapSprung, Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold() (+13 more)

### Community 50 - "RecordViewModel.kt"
Cohesion: 0.09
Nodes (7): depth(), diary(), Knowledge, MonthPoint, RecordViewModel, Everything, RecordTest

### Community 51 - "Updates.kt"
Cohesion: 0.09
Nodes (11): Updates, Device, AndroidInstaller, Installer, Version, UpdateProblem, DAMAGED, NO_SPACE (+3 more)

### Community 52 - "GamePanels.kt"
Cohesion: 0.16
Nodes (25): BrowseControls(), Captured(), ClockFace(), clockSound(), clockText(), drawOffer(), FriendCard(), gameButtons() (+17 more)

### Community 53 - "Outcome"
Cohesion: 0.13
Nodes (11): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+3 more)

### Community 54 - "materialtheme"
Cohesion: 0.09
Nodes (10): GameDrop(), mayBeGames(), toIntent(), colors(), ColorThemeSample(), forge(), Tint, turned() (+2 more)

### Community 55 - "Side"
Cohesion: 0.09
Nodes (16): Phase, ENDGAME, MIDDLEGAME, OPENING, material(), CastlingRights, Side, BLACK (+8 more)

### Community 56 - "Piece"
Cohesion: 0.08
Nodes (21): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+13 more)

### Community 57 - "GameEntity.kt"
Cohesion: 0.10
Nodes (10): GameDao, GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord() (+2 more)

### Community 58 - "CoachPanel.kt"
Cohesion: 0.14
Nodes (24): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+16 more)

### Community 59 - ".runTest"
Cohesion: 0.25
Nodes (4): ComputerOpponent, GameSessionTest, Negotiator, SlowOpponent

### Community 60 - "HootAliveTest.kt"
Cohesion: 0.09
Nodes (3): DragAndDropTarget, MainActivity, HootAliveTest

### Community 61 - "Backups.kt"
Cohesion: 0.07
Nodes (6): PrivacyTest, BackupContents, BackupException, Problem, NEWER, UNREADABLE

### Community 62 - "GameSession"
Cohesion: 0.12
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 63 - "Coach"
Cohesion: 0.12
Nodes (5): Coach, ComputerOpponent, Log, Hint, Talk

### Community 65 - "Updater"
Cohesion: 0.15
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 66 - "PracticeViewModel.kt"
Cohesion: 0.13
Nodes (13): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+5 more)

### Community 68 - "EndgameScreen.kt"
Cohesion: 0.11
Nodes (7): EndgameActions, buttons(), cardContent(), EndgameActions, EndgameScreen(), goalText(), NoActions

### Community 69 - "ScreensTest"
Cohesion: 0.08
Nodes (14): TestApplication, ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+6 more)

### Community 71 - "SearchLimits"
Cohesion: 0.11
Nodes (13): BundledEngineTest, SearchLimits, Play, Engine, Sampled, limited(), StockfishOpponent, main() (+5 more)

### Community 72 - "OpeningsScreen.kt"
Cohesion: 0.13
Nodes (10): NotesActions, OpeningsActions, Note, item(), NotesActions, NotesScreen(), OpeningsActions, OpeningsScreen() (+2 more)

### Community 74 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 75 - "Screens"
Cohesion: 0.14
Nodes (15): AppContainer, Past, actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+7 more)

### Community 76 - "planToday"
Cohesion: 0.14
Nodes (17): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, planToday() (+9 more)

### Community 77 - ".parse"
Cohesion: 0.16
Nodes (3): BoardFactsTest, NotationTest, Entry

### Community 78 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 79 - "StudyKind"
Cohesion: 0.07
Nodes (16): TrainActions, StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON (+8 more)

### Community 80 - "ProcessLauncher"
Cohesion: 0.13
Nodes (5): TeacherTest, Memory, ProcessLauncher, EngineSettings, BundledStockfish

### Community 81 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 82 - "HomeScreen.kt"
Cohesion: 0.18
Nodes (19): ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Strength(), Today(), Twin() (+11 more)

### Community 83 - "Take"
Cohesion: 0.10
Nodes (3): main(), reminder(), Take

### Community 84 - "PracticeScreen.kt"
Cohesion: 0.15
Nodes (9): buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), NoPracticeActions (+1 more)

### Community 85 - "HootArtist"
Cohesion: 0.15
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 86 - "Hoot"
Cohesion: 0.18
Nodes (5): Gaze, Hoot(), Rig, towards(), HootTest

### Community 88 - "JournalRepository"
Cohesion: 0.18
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 90 - "BoardArtist"
Cohesion: 0.13
Nodes (4): arrow(), BoardArtist, rememberBoardArtist(), BoardGeometry

### Community 91 - "PlayWindowsTest.kt"
Cohesion: 0.18
Nodes (7): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 92 - "Settings.kt"
Cohesion: 0.08
Nodes (18): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+10 more)

### Community 93 - "RetoldTest.kt"
Cohesion: 0.14
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 94 - "JournalScreen.kt"
Cohesion: 0.19
Nodes (11): JournalActions, JournalEntry, EntryCard(), EntryScreen(), JournalActions, JournalScreen(), Page(), Themes() (+3 more)

### Community 95 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 98 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 100 - ".new"
Cohesion: 0.26
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 101 - "TiltedView"
Cohesion: 0.21
Nodes (3): BoardView, FlatView, TiltedView

### Community 103 - "ReminderMode"
Cohesion: 0.15
Nodes (8): isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, ReminderTest

### Community 104 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 105 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 111 - "StyledCharacterTest"
Cohesion: 0.19
Nodes (3): Bait, openingOf(), StyledCharacterTest

### Community 113 - "GameReview"
Cohesion: 0.12
Nodes (10): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, GameReview, decodeLines() (+2 more)

### Community 114 - "Reading.kt"
Cohesion: 0.22
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 115 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 116 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 118 - "ChessForgeApplication.kt"
Cohesion: 0.16
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 119 - "Updater.kt"
Cohesion: 0.12
Nodes (6): UpdateMode, AUTOMATIC, OFF, TELL, Surroundings, FakeDevice

### Community 120 - "PiecePainter.kt"
Cohesion: 0.15
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 123 - "EntryKind"
Cohesion: 0.13
Nodes (10): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, EntryViewModel (+2 more)

### Community 126 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 128 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 129 - "BoardDiagram"
Cohesion: 0.19
Nodes (4): BoardDiagram(), rememberTableArtist(), TableArtist, Standing

### Community 130 - "Coaching"
Cohesion: 0.14
Nodes (13): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, TwoPlayers, VersusComputer (+5 more)

### Community 132 - "Reminders"
Cohesion: 0.20
Nodes (4): played(), usualTime(), Reminders, playTune()

### Community 133 - "SettingsRepository"
Cohesion: 0.15
Nodes (3): SettingsRepository, Keys, SettingsViewModel

### Community 135 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 136 - "MistakesScreen"
Cohesion: 0.20
Nodes (4): MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 137 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 139 - "Measuring.kt"
Cohesion: 0.24
Nodes (13): check(), decisions(), decode(), encode(), fit(), lapses(), main(), RatedGame (+5 more)

### Community 140 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 141 - "Installer.kt"
Cohesion: 0.15
Nodes (6): InstallAnswer, Confirm, Declined, Failed, InstallReceiver, BroadcastReceiver

### Community 142 - "tests"
Cohesion: 0.12
Nodes (17): folders, key, part, task, jobs, map, tests, name (+9 more)

### Community 143 - "HomeActions"
Cohesion: 0.12
Nodes (3): NewTwoPlayerGameRoute, PracticeRoute, HomeActions

### Community 147 - "GameScreen"
Cohesion: 0.47
Nodes (3): GameParts, GameScreen(), settledOrientation()

### Community 148 - "ReleaseTest"
Cohesion: 0.22
Nodes (4): objects(), readReleases(), textOrNull(), ReleaseTest

### Community 151 - "Phrasebook"
Cohesion: 0.24
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 155 - "BoardPalette"
Cohesion: 0.18
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 158 - "TwinLab.kt"
Cohesion: 0.35
Nodes (11): check(), learn(), look(), main(), readSamples(), Sample, Score, score() (+3 more)

### Community 159 - "README.md"
Cohesion: 0.20
Nodes (7): ChessForge, The knowledge base must always fit the code, Working here, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 160 - "Hinge"
Cohesion: 0.33
Nodes (9): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop, GameMetrics (+1 more)

### Community 161 - "steps"
Cohesion: 0.18
Nodes (14): FOLDERS, TASK, steps, env, if, name, run, uses (+6 more)

### Community 162 - "knowledge.yml"
Cohesion: 0.14
Nodes (13): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+5 more)

### Community 166 - "ChessForge: assessment and plan"
Cohesion: 0.15
Nodes (13): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design (+5 more)

### Community 167 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 169 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 171 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 172 - "GameText.kt"
Cohesion: 0.36
Nodes (10): coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName(), resultText(), sideName() (+2 more)

### Community 180 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 183 - "Tab"
Cohesion: 0.22
Nodes (7): open(), Tab, GAMES, LEARN, PLAY, TRAIN, YOU

### Community 185 - "PromotionPicker"
Cohesion: 0.31
Nodes (5): boardView(), pieceName(), PromotionPicker(), SquareNode(), SquareNodes()

### Community 189 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 190 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 191 - "Journey.kt"
Cohesion: 0.36
Nodes (4): playFirstMoves(), square(), tap(), visitTabs()

### Community 201 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 202 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 203 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 204 - "Meaning"
Cohesion: 0.29
Nodes (7): Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP

### Community 205 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 206 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 207 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, LEARN, PLAY, PRACTISE, REVISE, SOLVE

### Community 208 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 215 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 216 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 217 - "knowledge.sh script"
Cohesion: 0.70
Nodes (3): draw(), graphify(), knowledge.sh script

### Community 218 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 219 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 220 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 221 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 222 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

## Knowledge Gaps
- **639 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+634 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1360 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **225 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Position` connect `Move` to `EngineLine`, `Cause`, `Square`, `GameScreen.kt`, `LabViewModel.kt`, `Chessboard.kt`, `MoveReview`, `AppContainer.kt`, `NotebookRepository`, `Panels.kt`, `Twin`, `Step`, `assertthat`, `SettingsScreen.kt`, `AppTest.kt`, `StudyViewModel.kt`, `ChessboardTest.kt`, `StudyViewModelTest.kt`, `PieceType`, `ChessForgeApp.kt`, `Game`, `OpeningGuide`, `.load`, `Chessboard`, `UciEngine`, `Trap`, `GamePanels.kt`, `Side`, `Piece`, `GameEntity.kt`, `GameSession`, `PracticeViewModel.kt`, `SearchLimits`, `OpeningsScreen.kt`, `.parse`, `CoachTest`, `JournalRepository`, `RetoldTest.kt`, `JournalScreen.kt`, `BoardInput`, `CoachWriterTest`, `.new`, `StyledCharacterTest`, `BoardDiagram`, `ReviewTest`, `StockfishIntegrationTest`, `TiltedBoardTest.kt`, `TwinLab.kt`, `TestGames`, `.lapse`, `PerftTest`, `.write`, `Ambushes`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _639 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.03599015363721246 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `EngineLine`, `Move`, `Square`, `GameScreen.kt`, `LabViewModel.kt`, `AcademyScreen.kt`, `Chessboard.kt`, `MoveReview`, `Components.kt`, `Art`, `AppContainer.kt`, `NotebookRepository`, `getvalue`, `Panels.kt`, `Step`, `assertthat`, `SettingsScreen.kt`, `AppTest.kt`, `StudyViewModel.kt`, `ChessboardTest.kt`, `PieceType`, `ChessForgeApp.kt`, `Game`, `OpeningGuide`, `Expressions.kt`, `Chessboard`, `Trap`, `GamePanels.kt`, `Piece`, `GameEntity.kt`, `CoachPanel.kt`, `.runTest`, `GameSession`, `Coach`, `PracticeViewModel.kt`, `SearchLimits`, `OpeningsScreen.kt`, `TableArtist.kt`, `CoachTest`, `ProcessLauncher`, `HomeScreen.kt`, `PracticeViewModelTest`, `BoardArtist`, `PlayWindowsTest.kt`, `BuildHostEngine`, `.new`, `TiltedView`, `.ui`, `RemindersInAppTest.kt`, `GameReview`, `Reading.kt`, `.read`, `LabViewModelTest`, `GameFiles`, `BoardDiagram`, `Coaching`, `Measuring.kt`, `EndReason`, `GameScreen`, `TalkWriterTest.kt`, `TiltedBoardTest.kt`, `TwinLab.kt`, `PersistenceTest.kt`, `GameText.kt`, `StrategyTest`, `PromotionPicker`, `Ambushes`, `SideChoice`?**
  _High betweenness centrality (0.098) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.04601029601029601 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `EngineLine`, `Square`, `GameScreen.kt`, `LabViewModel.kt`, `GameActions`, `AcademyScreen.kt`, `Chessboard.kt`, `MoveReview`, `AppContainer.kt`, `NotebookRepository`, `getvalue`, `Panels.kt`, `Twin`, `ReviewRepository`, `Step`, `assertthat`, `AppTest.kt`, `StudyViewModel.kt`, `ChessboardTest.kt`, `StudyViewModelTest.kt`, `PieceType`, `ChessForgeApp.kt`, `Game`, `OpeningGuide`, `EndgameViewModel`, `.load`, `Chessboard`, `UciEngine`, `GameViewModel`, `WindowsTest`, `TwinRepository.kt`, `Trap`, `GamePanels.kt`, `Side`, `Piece`, `GameEntity.kt`, `GameSession`, `Coach`, `PracticeViewModel.kt`, `EndgameScreen.kt`, `SearchLimits`, `OpeningsScreen.kt`, `Screens`, `.parseUci`, `PracticeScreen.kt`, `BoardInput`, `.new`, `StyledCharacterTest`, `Reading.kt`, `Measuring.kt`, `TalkWriterTest.kt`, `TiltedBoardTest.kt`, `TwinLab.kt`, `PersistenceTest.kt`, `.lapse`, `reactionTo`, `.write`, `OwnMarks`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Should `Cause` be split into smaller, more focused modules?**
  _Cohesion score 0.039955190440627335 - nodes in this community are weakly interconnected._