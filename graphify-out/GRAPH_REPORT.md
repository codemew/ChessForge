# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 403 files · ~357,572 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6754 nodes · 22013 edges · 402 communities (159 shown, 243 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1144 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `5c319b35`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- Move
- Components.kt
- Sound
- ProgressViewModel.kt
- EngineLine
- GameActions
- Cause
- RecordTest.kt
- Charts.kt
- Quiet
- Count
- ChessForgeApp.kt
- Random
- Step
- PgnGame
- Chessboard.kt
- EndgameViewModel.kt
- Art
- Style
- AppContainer.kt
- MoveReview
- Measure
- ScreenHeader
- AppTest
- CoachWriter.kt
- sounds.py
- ProgressActions
- Game
- Expressions.kt
- ChessForgeTheme
- .search
- Scene
- Side
- Square
- GameUiState
- JournalEntry
- Cue
- OpeningsViewModel.kt
- ScreensTest.kt
- Coach
- Deed
- PieceType
- assertthat
- OpeningTree
- Piece
- JournalRepository
- Chessboard
- GameViewModel
- Trait
- LabActions
- RetoldTest.kt
- GameRecord
- TwinRepository.kt
- BoardGeometry
- SettingsScreen.kt
- RemindersTest.kt
- .runTest
- GameText.kt
- Take
- PracticeViewModel.kt
- GameScreen
- PlayWindowsTest.kt
- Installer.kt
- UpdaterTest
- planToday
- Updater
- GameSession
- .parse
- PositionTest
- Screens
- OpeningGuide
- Reading.kt
- CoachTest
- CardContent
- SoundsInAppTest.kt
- Reminders.kt
- ChessForgeDatabase
- .parseUci
- LabViewModel
- StudyViewModelTest.kt
- WindowsTest
- StudyKind
- StudyRepository
- StudyActions
- Mood
- Rig
- Call
- BoardInput
- PracticeViewModelTest
- .new
- ReviewRepository
- Release
- HootArtist
- UpdatesTest.kt
- AppTest.kt
- Fen
- Strategy
- PracticeEntities.kt
- ReviewDao
- .ui
- CoachWriterTest
- EndgameActions
- StyledCharacterTest
- GameSoundsTest.kt
- ReviewEntities.kt
- LookBack.kt
- steps
- .leave
- MainActivity.kt
- RemindersInAppTest.kt
- LibraryScreen.kt
- Thought
- TeachingRepository.kt
- PlayerModelTest
- Trap
- TwinLab.kt
- GameSummary
- Judge
- steps
- NamedOpening
- Updates.kt
- Benchmarks.kt
- Level
- .read
- LabViewModelTest
- checks.yml
- Updater.kt
- Settings.kt
- README.md
- HootAliveTest.kt
- UciMessage
- EnginePanel
- HomeScreen
- knowledge.yml
- release.yml
- RecordTest
- Ambush
- PiecePainter.kt
- Twin
- .play
- TiltedBoardTest
- Ground
- ChessForgeApplication.kt
- NewGameTest.kt
- Journey.kt
- sample_people.py
- .parse
- BoardColors
- EndReason
- LabWindowsTest
- BoardStyle
- Capture
- CaptureSceneTest
- SoundPlayerTest
- GameFiles
- .`a backup brings everything to another device`
- TwinState
- StudySoundsTest.kt
- OwnMarks.kt
- Meaning
- Phrasebook
- Appearance.kt
- ComputerLevel
- Reminders
- MistakesActions
- ColorTheme
- Analyst
- ReviewTest
- SettingsRepository
- Measuring.kt
- reactionTo
- AcademyScreen.kt
- BoardPaletteTest
- SoundPlayer.kt
- TestGames
- BoardFactsTest
- .parse
- GameEntity.kt
- TwinStorageTest
- .load
- Leanings.kt
- ProfileTest
- Opponent
- steps
- ColorThemesTest
- SoundPlayer
- Coaching
- OpeningsActions
- UpdateJob.kt
- PersistenceTest.kt
- OpeningsTest
- ChessForge: assessment and plan
- .layout
- Portrait.kt
- .lapse
- readFile
- .game
- HomeActions
- .draw
- LabUi
- VoiceTest
- Tab
- PerftTest
- .tasks
- Roadmap
- ReminderJob.kt
- WarmUpTest
- CaptureAnimation
- TrapsTest
- include
- CaptureStyle
- BundledEngineTest.kt
- Hinges.kt
- .deeds
- Character
- .game
- LabPanel
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- CoachDetail
- Seating
- .weights
- Kind
- UpdateActions
- Kind
- Question
- LabDialog
- murmur
- row

## God Nodes (most connected - your core abstractions)
1. `Move` - 301 edges
2. `Position` - 282 edges
3. `Side` - 262 edges
4. `Square` - 184 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Art` - 91 edges
8. `Quiet()` - 91 edges
9. `Sound` - 88 edges
10. `EngineLine` - 87 edges

## Surprising Connections (you probably didn't know these)
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `3. Technology and dependencies` --references--> `nextReminder()`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Reminder.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt
- `4. Screens and navigation` --references--> `TiltedView`  [INFERRED]
  docs/ASSESSMENT.md → ui/board/src/main/kotlin/com/chessforge/board/BoardView.kt

## Import Cycles
- None detected.

## Communities (402 total, 243 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.07
Nodes (7): item(), LicencesScreen(), forge(), ForgeBackground(), ViewSwitch(), CardChoice, GameMetrics

### Community 1 - "Move"
Cohesion: 0.04
Nodes (34): Witness, Exchange, IllegalMoveException, Move, MoveTree, Pgn, Branch, Position (+26 more)

### Community 2 - "Components.kt"
Cohesion: 0.06
Nodes (59): item(), NotesActions, NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Found(), ImportScreen() (+51 more)

### Community 3 - "Sound"
Cohesion: 0.03
Nodes (44): clockSound(), ThemeGalleryTest, ChartsTest, ComponentSoundsTest, Sound, ANSWER, BACK, CAPTURE (+36 more)

### Community 4 - "ProgressViewModel.kt"
Cohesion: 0.04
Nodes (55): improve(), AcademyActions, Academy, Course, Lesson, change(), Diary, LookBack (+47 more)

### Community 5 - "EngineLine"
Cohesion: 0.05
Nodes (29): WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength (+21 more)

### Community 6 - "GameActions"
Cohesion: 0.03
Nodes (10): GameActions, BrowseControls(), gameButtons(), MoveRow(), StepBack(), StepForward(), handleShortcut(), MovesSheet() (+2 more)

### Community 7 - "Cause"
Cohesion: 0.05
Nodes (36): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+28 more)

### Community 8 - "RecordTest.kt"
Cohesion: 0.05
Nodes (8): BackupException, Problem, NEWER, UNREADABLE, JournalTest, NotebookTest, TeachingStorageTest, runOut()

### Community 9 - "Charts.kt"
Cohesion: 0.04
Nodes (19): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+11 more)

### Community 10 - "Quiet"
Cohesion: 0.06
Nodes (44): RecordActions, Span, MONTH, WEEK, EvidenceScreen(), ExampleCard(), Pattern(), EntryCard() (+36 more)

### Community 11 - "Count"
Cohesion: 0.06
Nodes (38): Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen (+30 more)

### Community 12 - "ChessForgeApp.kt"
Cohesion: 0.04
Nodes (29): AmbushesRoute, EditorRoute, EndgamesRoute, GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute, JournalRoute (+21 more)

### Community 13 - "Random"
Cohesion: 0.06
Nodes (17): Random, TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings (+9 more)

### Community 14 - "Step"
Cohesion: 0.05
Nodes (41): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+33 more)

### Community 15 - "PgnGame"
Cohesion: 0.05
Nodes (10): PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine (+2 more)

### Community 16 - "Chessboard.kt"
Cohesion: 0.04
Nodes (9): GameDrop(), mayBeGames(), toIntent(), CapturePreview(), Shown, Motion, Gaze, Hoot() (+1 more)

### Community 17 - "EndgameViewModel.kt"
Cohesion: 0.06
Nodes (19): Endgame, Goal, DRAW, MATE, QUEEN, EndgameStage, Answering, Failed (+11 more)

### Community 18 - "Art"
Cohesion: 0.03
Nodes (49): View, FRIENDS, OPPONENTS, TODAY, Step(), Art, BACK, BOOKS (+41 more)

### Community 19 - "Style"
Cohesion: 0.07
Nodes (34): NewComputerGameRoute, Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER (+26 more)

### Community 20 - "AppContainer.kt"
Cohesion: 0.06
Nodes (11): GameRepository, played(), Storage, StorageQueue, ImportState, GameStarter, Claim, Counted (+3 more)

### Community 21 - "MoveReview"
Cohesion: 0.13
Nodes (5): Standing, MoveReview, CoachWriter, Remark, TalkWriter

### Community 22 - "Measure"
Cohesion: 0.07
Nodes (36): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+28 more)

### Community 23 - "ScreenHeader"
Cohesion: 0.07
Nodes (30): EditorScreen(), Palette(), PaletteTile(), buttons(), helpLabel(), marks(), StudyHeader(), studyName() (+22 more)

### Community 25 - "CoachWriter.kt"
Cohesion: 0.07
Nodes (25): Advice, Alternative, Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK (+17 more)

### Community 26 - "sounds.py"
Cohesion: 0.06
Nodes (35): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+27 more)

### Community 27 - "ProgressActions"
Cohesion: 0.08
Nodes (22): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+14 more)

### Community 28 - "Game"
Cohesion: 0.09
Nodes (14): ComputerDecision, ClaimDraw, Play, Resign, ComputerOpponent, StockfishOpponent, Game, GameMode (+6 more)

### Community 29 - "Expressions.kt"
Cohesion: 0.07
Nodes (13): opening(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction, reactionTo(), say() (+5 more)

### Community 31 - ".search"
Cohesion: 0.10
Nodes (5): StockfishIntegrationTest, UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 32 - "Scene"
Cohesion: 0.10
Nodes (7): findLapse(), Lapse, LapseFinder, TipFinder, WarmUp, pressure(), Scene

### Community 33 - "Side"
Cohesion: 0.08
Nodes (22): Phase, ENDGAME, MIDDLEGAME, OPENING, material(), findTips(), StrategyTest, CastlingRights (+14 more)

### Community 34 - "Square"
Cohesion: 0.12
Nodes (37): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+29 more)

### Community 35 - "GameUiState"
Cohesion: 0.10
Nodes (31): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, GameReview, ambushContent() (+23 more)

### Community 36 - "JournalEntry"
Cohesion: 0.07
Nodes (17): EntryRoute, JournalActions, write(), EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE (+9 more)

### Community 37 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 38 - "OpeningsViewModel.kt"
Cohesion: 0.11
Nodes (8): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 39 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 40 - "Coach"
Cohesion: 0.10
Nodes (10): Coach, ComputerOpponent, Log, CoachState, Failed, Hint, Silent, Talk (+2 more)

### Community 41 - "Deed"
Cohesion: 0.05
Nodes (41): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+33 more)

### Community 42 - "PieceType"
Cohesion: 0.09
Nodes (34): captured(), Haul, What, Exchange, Mixed, Nothing, Pawns, Piece (+26 more)

### Community 43 - "assertthat"
Cohesion: 0.08
Nodes (4): PrivacyTest, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`()

### Community 44 - "OpeningTree"
Cohesion: 0.08
Nodes (22): OpeningNames, positionKey(), OpeningTree, Sight, Blind, Open, Vision, VisionTask (+14 more)

### Community 45 - "Piece"
Cohesion: 0.07
Nodes (27): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+19 more)

### Community 46 - "JournalRepository"
Cohesion: 0.11
Nodes (8): JournalDao, JournalEntity, JournalRepository, Rating, RatingEntity, diary(), RecordViewModel, Everything

### Community 47 - "Chessboard"
Cohesion: 0.10
Nodes (14): scale(), arrows(), rings(), BoardMarks, Mark, DANGER, FOCUS, GOOD (+6 more)

### Community 48 - "GameViewModel"
Cohesion: 0.08
Nodes (7): GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 49 - "Trait"
Cohesion: 0.07
Nodes (25): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+17 more)

### Community 51 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 52 - "GameRecord"
Cohesion: 0.16
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 53 - "TwinRepository.kt"
Cohesion: 0.12
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 54 - "BoardGeometry"
Cohesion: 0.14
Nodes (5): BoardGeometry, BoardView, FlatView, TiltedView, boardView()

### Community 55 - "SettingsScreen.kt"
Cohesion: 0.17
Nodes (23): Settings, BoardSection(), Captures(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look() (+15 more)

### Community 56 - "RemindersTest.kt"
Cohesion: 0.11
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 57 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 58 - "GameText.kt"
Cohesion: 0.12
Nodes (25): Captured(), ClockFace(), clockText(), FriendCard(), GameHeader(), MoveCell(), Moves(), notice() (+17 more)

### Community 59 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 60 - "PracticeViewModel.kt"
Cohesion: 0.12
Nodes (14): startOfDay(), PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding (+6 more)

### Community 61 - "GameScreen"
Cohesion: 0.18
Nodes (11): GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout, Book, Scrolling (+3 more)

### Community 62 - "PlayWindowsTest.kt"
Cohesion: 0.13
Nodes (8): NewTwoPlayerGameRoute, TimeControl, PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 63 - "Installer.kt"
Cohesion: 0.09
Nodes (13): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+5 more)

### Community 65 - "planToday"
Cohesion: 0.12
Nodes (20): follow(), train(), Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES (+12 more)

### Community 66 - "Updater"
Cohesion: 0.15
Nodes (9): Updater, UpdateState, Available, Checking, Downloading, Failed, Installing, None (+1 more)

### Community 67 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 70 - "Screens"
Cohesion: 0.14
Nodes (16): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+8 more)

### Community 71 - "OpeningGuide"
Cohesion: 0.11
Nodes (8): Memory, Fresh, LessonMove, LessonOver, Offer, OpeningGuide, Openings, OpeningUi

### Community 72 - "Reading.kt"
Cohesion: 0.13
Nodes (26): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+18 more)

### Community 73 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 74 - "CardContent"
Cohesion: 0.12
Nodes (13): drawOffer(), isTested(), rememberSpeech(), Speech, SpokenText(), Aside(), asideSize(), CardContent (+5 more)

### Community 76 - "Reminders.kt"
Cohesion: 0.12
Nodes (9): isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, usualTime() (+1 more)

### Community 78 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 79 - "LabViewModel"
Cohesion: 0.12
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 80 - "StudyViewModelTest.kt"
Cohesion: 0.19
Nodes (21): StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`() (+13 more)

### Community 81 - "WindowsTest"
Cohesion: 0.12
Nodes (3): StudyWindowsTest, Window, WindowsTest

### Community 82 - "StudyKind"
Cohesion: 0.07
Nodes (15): TrainActions, StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON (+7 more)

### Community 83 - "StudyRepository"
Cohesion: 0.18
Nodes (4): LessonEntity, StudyDao, StudyRepository, TryEntity

### Community 85 - "Mood"
Cohesion: 0.07
Nodes (28): hintActs(), resultActs(), reviewActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING (+20 more)

### Community 87 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 90 - ".new"
Cohesion: 0.23
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 91 - "ReviewRepository"
Cohesion: 0.15
Nodes (5): decodeLines(), Example, movesText(), readable(), ReviewRepository

### Community 92 - "Release"
Cohesion: 0.16
Nodes (6): objects(), readReleases(), Release, textOrNull(), Version, ReleaseTest

### Community 93 - "HootArtist"
Cohesion: 0.15
Nodes (6): HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 96 - "Fen"
Cohesion: 0.12
Nodes (7): PuzzleAgreementTest, Agreement, main(), Puzzle, score(), Fen, FenException

### Community 97 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 98 - "PracticeEntities.kt"
Cohesion: 0.16
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 100 - ".ui"
Cohesion: 0.31
Nodes (3): Seen, reactionTo(), ExpressionsTest

### Community 102 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 103 - "StyledCharacterTest"
Cohesion: 0.17
Nodes (3): AmbushTest, openingOf(), StyledCharacterTest

### Community 105 - "ReviewEntities.kt"
Cohesion: 0.19
Nodes (7): FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity, toEntity()

### Community 106 - "LookBack.kt"
Cohesion: 0.20
Nodes (3): GameDecisions, Verdict, LookBackTest

### Community 107 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 108 - ".leave"
Cohesion: 0.13
Nodes (4): EntryActions, NotesActions, Note, EntryActions

### Community 111 - "LibraryScreen.kt"
Cohesion: 0.14
Nodes (6): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished()

### Community 112 - "Thought"
Cohesion: 0.20
Nodes (14): Teacher, Thought, Advise, Moment, Nudge, OnYourOwn, Opening, Slip (+6 more)

### Community 113 - "TeachingRepository.kt"
Cohesion: 0.19
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 115 - "Trap"
Cohesion: 0.20
Nodes (9): readBlocks(), endsInMate(), trapCourse(), trapLesson(), trapSteps(), readTraps(), Trap, Traps (+1 more)

### Community 116 - "TwinLab.kt"
Cohesion: 0.19
Nodes (11): check(), learn(), look(), main(), readSamples(), Sample, Score, score() (+3 more)

### Community 117 - "GameSummary"
Cohesion: 0.15
Nodes (8): GameSummary, LibraryState, Loading, Ready, LibraryViewModel, Ready, HomeViewModel, Score

### Community 118 - "Judge"
Cohesion: 0.15
Nodes (3): EndgamesTest, Judge, RepertoireTest

### Community 119 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 120 - "NamedOpening"
Cohesion: 0.21
Nodes (9): NamedOpening, NamedVariation, Variations, Famous, OwnOpenings, Tally, Lore, Noticed (+1 more)

### Community 121 - "Updates.kt"
Cohesion: 0.15
Nodes (3): Updates, Device, ReleaseFeed

### Community 122 - "Benchmarks.kt"
Cohesion: 0.15
Nodes (4): Benchmarks, Numbers, On real devices, Things to try

### Community 123 - "Level"
Cohesion: 0.13
Nodes (11): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Norm (+3 more)

### Community 126 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 127 - "Updater.kt"
Cohesion: 0.13
Nodes (6): UpdateMode, AUTOMATIC, OFF, TELL, Surroundings, FakeDevice

### Community 128 - "Settings.kt"
Cohesion: 0.11
Nodes (9): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON, SoundMode, ALL, GAME (+1 more)

### Community 129 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Working here, Build, ChessForge, Knowledge base, Layout, Licences (+4 more)

### Community 131 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 132 - "EnginePanel"
Cohesion: 0.19
Nodes (15): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin (+7 more)

### Community 133 - "HomeScreen"
Cohesion: 0.27
Nodes (12): ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Strength(), Today(), Twin() (+4 more)

### Community 134 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 135 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 137 - "Ambush"
Cohesion: 0.18
Nodes (4): Ambush, Ambushes, Entry, AmbushCardTest

### Community 138 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 139 - "Twin"
Cohesion: 0.23
Nodes (3): Habits, Choice, Twin

### Community 142 - "Ground"
Cohesion: 0.14
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 143 - "ChessForgeApplication.kt"
Cohesion: 0.19
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 145 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 146 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 148 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 149 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 151 - "BoardStyle"
Cohesion: 0.18
Nodes (8): BoardPalette, BoardStyle, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 152 - "Capture"
Cohesion: 0.41
Nodes (5): Actor, Capture, Scene, Circle, Spark

### Community 156 - ".`a backup brings everything to another device`"
Cohesion: 0.25
Nodes (3): BackupContents, BackupTest, Device

### Community 160 - "Meaning"
Cohesion: 0.19
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 161 - "Phrasebook"
Cohesion: 0.23
Nodes (4): Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 162 - "Appearance.kt"
Cohesion: 0.17
Nodes (14): Notation, FIGURINES, LETTERS, palette(), toBoardStyle(), toCaptureStyle(), toDetail(), toMoveNotation() (+6 more)

### Community 163 - "ComputerLevel"
Cohesion: 0.13
Nodes (14): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+6 more)

### Community 166 - "ColorTheme"
Cohesion: 0.16
Nodes (12): toColorTheme(), colors(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+4 more)

### Community 167 - "Analyst"
Cohesion: 0.25
Nodes (7): Analyst, Key, Effort, LIVE, REVIEW, THREAT, open()

### Community 169 - "SettingsRepository"
Cohesion: 0.24
Nodes (3): SettingsRepository, Keys, SettingsViewModel

### Community 170 - "Measuring.kt"
Cohesion: 0.27
Nodes (11): check(), decisions(), decode(), encode(), lapses(), main(), RatedGame, report() (+3 more)

### Community 171 - "reactionTo"
Cohesion: 0.30
Nodes (3): Company(), reactionTo(), CompanyTest

### Community 172 - "AcademyScreen.kt"
Cohesion: 0.34
Nodes (7): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status()

### Community 178 - "GameEntity.kt"
Cohesion: 0.29
Nodes (9): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+1 more)

### Community 181 - "Leanings.kt"
Cohesion: 0.40
Nodes (9): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+1 more)

### Community 183 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 184 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 188 - "Coaching"
Cohesion: 0.21
Nodes (6): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF

### Community 191 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 193 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 201 - "LabUi"
Cohesion: 0.36
Nodes (6): LabHeader(), LabMenu(), LabScreen(), title(), EngineUi, LabUi

### Community 203 - "Tab"
Cohesion: 0.22
Nodes (7): open(), Tab, GAMES, LEARN, PLAY, TRAIN, YOU

### Community 206 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 209 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 212 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 213 - "CaptureStyle"
Cohesion: 0.25
Nodes (8): CaptureStyle, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 218 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 220 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 222 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 223 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 224 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 225 - "Seating"
Cohesion: 0.33
Nodes (5): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS

### Community 226 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 227 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, LEARN, PLAY, PRACTISE, REVISE, SOLVE

### Community 230 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 231 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 232 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **682 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+677 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1424 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **243 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `GamePanels.kt`, `Move`, `Components.kt`, `Sound`, `EngineLine`, `RecordTest.kt`, `Charts.kt`, `Count`, `ChessForgeApp.kt`, `Random`, `Step`, `PgnGame`, `Chessboard.kt`, `EndgameViewModel.kt`, `AppContainer.kt`, `MoveReview`, `CoachWriter.kt`, `Game`, `Expressions.kt`, `ChessForgeTheme`, `Scene`, `Square`, `GameUiState`, `OpeningsViewModel.kt`, `ScreensTest.kt`, `Coach`, `PieceType`, `assertthat`, `OpeningTree`, `Piece`, `Chessboard`, `LabActions`, `BoardGeometry`, `SettingsScreen.kt`, `.runTest`, `GameText.kt`, `PracticeViewModel.kt`, `GameScreen`, `PlayWindowsTest.kt`, `GameSession`, `.parse`, `OpeningGuide`, `Reading.kt`, `CoachTest`, `ChessForgeDatabase`, `Mood`, `BoardInput`, `PracticeViewModelTest`, `.new`, `AppTest.kt`, `Fen`, `.ui`, `GameSoundsTest.kt`, `RemindersInAppTest.kt`, `LibraryScreen.kt`, `Thought`, `Trap`, `TwinLab.kt`, `NamedOpening`, `.read`, `LabViewModelTest`, `Ambush`, `EndReason`, `GameFiles`, `ComputerLevel`, `Measuring.kt`, `GameEntity.kt`, `PersistenceTest.kt`, `OpeningsTest`, `LabUi`, `.game`, `Seating`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _682 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07178649237472767 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GamePanels.kt`, `Sound`, `EngineLine`, `Cause`, `RecordTest.kt`, `Count`, `ChessForgeApp.kt`, `Random`, `Step`, `PgnGame`, `Chessboard.kt`, `EndgameViewModel.kt`, `AppContainer.kt`, `MoveReview`, `ScreenHeader`, `CoachWriter.kt`, `Game`, `ChessForgeTheme`, `.search`, `Scene`, `Side`, `Square`, `GameUiState`, `JournalEntry`, `ScreensTest.kt`, `PieceType`, `assertthat`, `OpeningTree`, `Piece`, `JournalRepository`, `Chessboard`, `GameViewModel`, `RetoldTest.kt`, `GameRecord`, `SettingsScreen.kt`, `GameText.kt`, `PracticeViewModel.kt`, `.parse`, `OpeningGuide`, `CoachTest`, `StudyViewModelTest.kt`, `BoardInput`, `.new`, `Fen`, `CoachWriterTest`, `StyledCharacterTest`, `Trap`, `TwinLab.kt`, `GameSummary`, `Judge`, `NamedOpening`, `UciMessage`, `Ambush`, `Twin`, `.parse`, `LabWindowsTest`, `Analyst`, `ReviewTest`, `TestGames`, `GameEntity.kt`, `OpeningsTest`, `.lapse`, `readFile`, `LabUi`, `TrapsTest`, `BundledEngineTest.kt`?**
  _High betweenness centrality (0.105) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.03905285602064864 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `Components.kt`, `Sound`, `EngineLine`, `GameActions`, `RecordTest.kt`, `Count`, `ChessForgeApp.kt`, `Step`, `PgnGame`, `Chessboard.kt`, `EndgameViewModel.kt`, `AppContainer.kt`, `MoveReview`, `ScreenHeader`, `CoachWriter.kt`, `Game`, `ChessForgeTheme`, `.search`, `Scene`, `Side`, `Square`, `GameUiState`, `OpeningsViewModel.kt`, `Coach`, `PieceType`, `assertthat`, `OpeningTree`, `Chessboard`, `GameViewModel`, `TwinRepository.kt`, `GameText.kt`, `PracticeViewModel.kt`, `GameSession`, `.parse`, `OpeningGuide`, `Reading.kt`, `.parseUci`, `LabViewModel`, `StudyViewModelTest.kt`, `WindowsTest`, `StudyActions`, `BoardInput`, `.new`, `ReviewRepository`, `AppTest.kt`, `Fen`, `EndgameActions`, `StyledCharacterTest`, `Trap`, `TwinLab.kt`, `Judge`, `NamedOpening`, `EnginePanel`, `Ambush`, `Twin`, `.play`, `LabWindowsTest`, `OwnMarks.kt`, `Analyst`, `Measuring.kt`, `reactionTo`, `TestGames`, `GameEntity.kt`, `OpeningsActions`, `PersistenceTest.kt`, `.lapse`, `LabUi`, `BundledEngineTest.kt`?**
  _High betweenness centrality (0.097) - this node is a cross-community bridge._
- **Should `Components.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.055270920664493094 - nodes in this community are weakly interconnected._