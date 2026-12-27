# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 399 files · ~351,683 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6641 nodes · 21618 edges · 377 communities (135 shown, 242 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1136 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0c89e257`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- Square
- Move
- EngineLine
- assertthat
- CoachWriter
- ComputerLevel
- Game
- GameActions
- AppContainer.kt
- UciEngine
- Cause
- Step
- Coaching
- Components.kt
- getvalue
- ProgressScreen.kt
- Lesson
- SettingsScreen.kt
- Hoot.kt
- Count
- Sound
- TwinLab.kt
- ChessForgeApp.kt
- Outcome
- sounds.py
- AppTest
- Storage
- NewGameScreen.kt
- RecordViewModel.kt
- ReviewDao
- Art
- EndgameViewModel.kt
- Side
- PgnGame
- LabUi
- LibraryScreen.kt
- Chessboard.kt
- GameRecord
- LabViewModel.kt
- ScreensTest.kt
- Expressions.kt
- Screens
- Piece
- Cue
- Deed
- planToday
- GameUiState
- JournalEntry
- Benchmarks.kt
- TestGames
- .runTest
- .parseUci
- BoardStyle
- TwinRepository.kt
- BoardGeometry
- AppTest.kt
- Updater
- UpdaterTest
- Take
- ChessForgeTheme
- GameScreen
- TableArtist.kt
- GameSession
- Installer.kt
- Strategy
- PositionTest
- Exercise
- CoachTest
- GameEntity.kt
- Measure
- LabViewModel
- HootArtist
- SoundPlayer.kt
- TrainActions
- EntryKind
- SoundPlayerTest.kt
- Settings.kt
- StudyActions
- Rig
- Call
- SoundsInAppTest.kt
- ColorThemesTest
- AcademyScreen.kt
- GameText.kt
- PracticeViewModel.kt
- PracticeViewModelTest
- MoveSoundTest.kt
- .new
- .ui
- Twin
- StudyViewModelTest.kt
- PracticeUi
- RemindersTest.kt
- EndgameActions
- HomeScreen
- ReminderMode
- RetoldTest.kt
- StyledCharacterTest
- GameViewModel
- PracticeEntities.kt
- PlayerModel
- BoardInput
- CoachWriterTest
- Mood
- GameFiles.kt
- RemindersInAppTest.kt
- Backups.kt
- .parse
- ProgressActions
- ChessForgeDatabase
- BuildHostEngine
- Trait
- StudyScreen
- Version
- steps
- UpdatesTest.kt
- MainActivity.kt
- TeachingRepository.kt
- PlayerModelTest
- ChessForgeApplication.kt
- Reading.kt
- steps
- Chessboard
- .read
- LabViewModelTest
- checks.yml
- README.md
- TeacherTest
- Leanings.kt
- EnginePanel
- knowledge.yml
- release.yml
- SoundPlayerTest
- PiecePainter.kt
- .`a backup brings everything to another device`
- Reminders.kt
- LabWindowsTest
- .play
- RecordTest
- WindowsTest
- Phrasebook
- NewGameTest.kt
- sample_people.py
- ReviewTest
- BoardColors
- Company.kt
- Updater.kt
- Reminders
- StudySoundsTest.kt
- Note
- RecordActions
- Updates.kt
- TwinState
- StudyKind
- .leave
- ColorTheme
- BoardFactsTest
- .end
- BoardArtist
- PlayWindowsTest.kt
- .parse
- PersistenceTest.kt
- TwinStorageTest
- ProfileTest
- steps
- VoiceTest
- OpeningsActions
- Question
- Haul
- ChessForge: assessment and plan
- StudyWindowsTest.kt
- .layout
- Portrait.kt
- OpeningsTest
- EndgameWindowsTest.kt
- .`pictures of the boards`
- StorytellerTest
- .draw
- .lapse
- StrategyTest
- PerftTest
- .reached
- ForgeColors.kt
- CastlingRights
- .write
- .tasks
- VariationsTest
- Look
- .traits
- The player model
- Roadmap
- ReminderJob.kt
- .of
- WarmUpTest
- TrapsTest
- include
- Hinges.kt
- PromotionPicker
- Character
- LabPanel
- DragAndDropTarget
- hooks/knowledge.sh
- JournalThemesTest
- ReminderTime
- .game
- UpdateActions
- PrivacyTest.kt
- Persona
- Kind
- CoachLog
- Arrival
- Temper
- Goal
- Question
- AmbushStage
- SideChoice
- MeasureText.kt
- LabDialog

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

## Communities (377 total, 242 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.06
Nodes (29): Moves(), ScoreRow, scoreRows(), ScoreSheet(), MovesSheet(), Welcome(), buttons(), cardContent() (+21 more)

### Community 1 - "Square"
Cohesion: 0.04
Nodes (69): Witness, findLapse(), Lapse, LapseFinder, between(), beyond(), checks(), discovery() (+61 more)

### Community 2 - "Move"
Cohesion: 0.04
Nodes (32): captured(), Exchange, Structure, IllegalMoveException, Move, MoveTree, Branch, Position (+24 more)

### Community 3 - "EngineLine"
Cohesion: 0.04
Nodes (30): WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength (+22 more)

### Community 4 - "assertthat"
Cohesion: 0.05
Nodes (10): Random, Evaluated, Fen, San, JournalTest, TeachingStorageTest, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`() (+2 more)

### Community 5 - "CoachWriter"
Cohesion: 0.05
Nodes (19): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING, BoardMarks (+11 more)

### Community 6 - "ComputerLevel"
Cohesion: 0.04
Nodes (60): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+52 more)

### Community 7 - "Game"
Cohesion: 0.04
Nodes (30): Analyst, Key, captureBefore(), Effort, LIVE, REVIEW, THREAT, Coach (+22 more)

### Community 8 - "GameActions"
Cohesion: 0.03
Nodes (8): GameActions, BrowseControls(), MoveRow(), StepBack(), StepForward(), handleShortcut(), GameActions, NoActions

### Community 9 - "AppContainer.kt"
Cohesion: 0.05
Nodes (18): GameRepository, GameSummary, SettingsRepository, Keys, LibraryState, Loading, Ready, LibraryViewModel (+10 more)

### Community 10 - "UciEngine"
Cohesion: 0.06
Nodes (17): EngineLauncher, EngineTransport, ProcessTransport, UciEngine, UciMessage, BestMove, Info, Name (+9 more)

### Community 11 - "Cause"
Cohesion: 0.04
Nodes (40): MistakesActions, Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE (+32 more)

### Community 12 - "Step"
Cohesion: 0.05
Nodes (45): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+37 more)

### Community 13 - "Coaching"
Cohesion: 0.06
Nodes (35): Advice, Alternative, Threat, Memory, Fresh, Teacher, Thought, BeenHere (+27 more)

### Community 14 - "Components.kt"
Cohesion: 0.07
Nodes (30): EditorScreen(), Palette(), PaletteTile(), item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire() (+22 more)

### Community 15 - "getvalue"
Cohesion: 0.06
Nodes (14): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, Bar, column(), curve(), Form (+6 more)

### Community 16 - "ProgressScreen.kt"
Cohesion: 0.10
Nodes (43): Strength(), CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence(), Habits() (+35 more)

### Community 17 - "Lesson"
Cohesion: 0.07
Nodes (40): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+32 more)

### Community 18 - "SettingsScreen.kt"
Cohesion: 0.07
Nodes (29): Settings, playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write(), BoardSection(), Cell() (+21 more)

### Community 19 - "Hoot.kt"
Cohesion: 0.05
Nodes (18): Finished(), Confetti(), isCalm(), Paper, Stars(), Gaze, Hoot(), isTested() (+10 more)

### Community 20 - "Count"
Cohesion: 0.07
Nodes (33): Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen (+25 more)

### Community 21 - "Sound"
Cohesion: 0.05
Nodes (44): clockSound(), Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+36 more)

### Community 22 - "TwinLab.kt"
Cohesion: 0.06
Nodes (32): BundledEngineTest, ProcessLauncher, EngineSettings, main(), Finished, main(), playGame(), Tally (+24 more)

### Community 23 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (29): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+21 more)

### Community 24 - "Outcome"
Cohesion: 0.08
Nodes (17): LessonEntity, StudyDao, StudyRepository, TryEntity, StudyStorageTest, Outcome, ALONE, SHOWN (+9 more)

### Community 25 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 27 - "Storage"
Cohesion: 0.08
Nodes (11): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine, PracticeRepository, Storage, StorageQueue (+3 more)

### Community 28 - "NewGameScreen.kt"
Cohesion: 0.08
Nodes (30): PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), Fallen(), GameOver(), Numbers() (+22 more)

### Community 29 - "RecordViewModel.kt"
Cohesion: 0.09
Nodes (15): Rating, change(), depth(), LookBack, Span, MONTH, WEEK, Stretch (+7 more)

### Community 30 - "ReviewDao"
Cohesion: 0.10
Nodes (10): ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+2 more)

### Community 31 - "Art"
Cohesion: 0.04
Nodes (48): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+40 more)

### Community 32 - "EndgameViewModel.kt"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 33 - "Side"
Cohesion: 0.07
Nodes (26): Phase, ENDGAME, MIDDLEGAME, OPENING, Quality, BEST, BLUNDER, GOOD (+18 more)

### Community 34 - "PgnGame"
Cohesion: 0.09
Nodes (8): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, ImportState, ImportViewModel

### Community 35 - "LabUi"
Cohesion: 0.07
Nodes (7): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), LabUi, NoActions

### Community 36 - "LibraryScreen.kt"
Cohesion: 0.08
Nodes (11): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished(), EvidenceScreen(), ExampleCard() (+3 more)

### Community 37 - "Chessboard.kt"
Cohesion: 0.05
Nodes (4): BoardTouch, Motion, rememberMotion(), style()

### Community 38 - "GameRecord"
Cohesion: 0.12
Nodes (5): decodeLines(), encodeLines(), readable(), ReviewStorageTest, GameRecord

### Community 39 - "LabViewModel.kt"
Cohesion: 0.11
Nodes (15): NamedOpening, OpeningNames, positionKey(), Continuation, OpeningTree, NamedVariation, Variations, Famous (+7 more)

### Community 40 - "ScreensTest.kt"
Cohesion: 0.06
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 41 - "Expressions.kt"
Cohesion: 0.09
Nodes (11): hintActs(), opening(), overviewActs(), resultActs(), toOwnMove(), toTheirMove(), whileWaiting(), react() (+3 more)

### Community 42 - "Screens"
Cohesion: 0.10
Nodes (19): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+11 more)

### Community 43 - "Piece"
Cohesion: 0.07
Nodes (26): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+18 more)

### Community 44 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 45 - "Deed"
Cohesion: 0.05
Nodes (41): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+33 more)

### Community 46 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 47 - "GameUiState"
Cohesion: 0.14
Nodes (25): CoachState, Failed, Silent, Thinking, GameReview, ambushContent(), aside(), coachContent() (+17 more)

### Community 48 - "JournalEntry"
Cohesion: 0.12
Nodes (6): JournalDao, JournalEntity, JournalEntry, JournalRepository, RatingEntity, EntryViewModel

### Community 49 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 51 - ".runTest"
Cohesion: 0.24
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 52 - ".parseUci"
Cohesion: 0.14
Nodes (5): MoveTreeTest, NotebookTest, StockfishOpponentTest, Fan, FixedEngine

### Community 53 - "BoardStyle"
Cohesion: 0.09
Nodes (27): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, palette(), toBoardStyle() (+19 more)

### Community 54 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 55 - "BoardGeometry"
Cohesion: 0.13
Nodes (5): BoardGeometry, BoardView, FlatView, TiltedView, boardView()

### Community 57 - "Updater"
Cohesion: 0.15
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 59 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 61 - "GameScreen"
Cohesion: 0.18
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 63 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 64 - "Installer.kt"
Cohesion: 0.09
Nodes (13): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+5 more)

### Community 65 - "Strategy"
Cohesion: 0.07
Nodes (26): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+18 more)

### Community 67 - "Exercise"
Cohesion: 0.15
Nodes (7): Diary, Attempt, Exercise, queue(), retention(), startOfDay(), PracticeTest

### Community 68 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 69 - "GameEntity.kt"
Cohesion: 0.10
Nodes (25): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 70 - "Measure"
Cohesion: 0.07
Nodes (28): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+20 more)

### Community 71 - "LabViewModel"
Cohesion: 0.11
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 72 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 73 - "SoundPlayer.kt"
Cohesion: 0.11
Nodes (3): isPhoneHushed(), BroadcastReceiver, SoundPlayer

### Community 74 - "TrainActions"
Cohesion: 0.13
Nodes (10): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+2 more)

### Community 75 - "EntryKind"
Cohesion: 0.09
Nodes (12): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+4 more)

### Community 77 - "Settings.kt"
Cohesion: 0.07
Nodes (18): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+10 more)

### Community 80 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 83 - "AcademyScreen.kt"
Cohesion: 0.19
Nodes (15): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), AmbushesScreen() (+7 more)

### Community 84 - "GameText.kt"
Cohesion: 0.16
Nodes (21): Captured(), ClockFace(), clockText(), drawOffer(), FriendCard(), gameButtons(), MoveCell(), notice() (+13 more)

### Community 85 - "PracticeViewModel.kt"
Cohesion: 0.15
Nodes (12): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+4 more)

### Community 88 - ".new"
Cohesion: 0.23
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 89 - ".ui"
Cohesion: 0.31
Nodes (3): Seen, reactionTo(), ExpressionsTest

### Community 90 - "Twin"
Cohesion: 0.14
Nodes (9): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Choice (+1 more)

### Community 91 - "StudyViewModelTest.kt"
Cohesion: 0.23
Nodes (18): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+10 more)

### Community 92 - "PracticeUi"
Cohesion: 0.14
Nodes (8): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeUi, NoPracticeActions

### Community 94 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 95 - "HomeScreen"
Cohesion: 0.18
Nodes (12): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+4 more)

### Community 96 - "ReminderMode"
Cohesion: 0.15
Nodes (10): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+2 more)

### Community 97 - "RetoldTest.kt"
Cohesion: 0.15
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 99 - "GameViewModel"
Cohesion: 0.11
Nodes (6): GameScreenState, Loading, Ready, Unavailable, GameViewModel, Viewing

### Community 100 - "PracticeEntities.kt"
Cohesion: 0.16
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 101 - "PlayerModel"
Cohesion: 0.20
Nodes (8): Baseline, Habit, PlayerModel, Skill, Trend, BETTER, WORSE, Weakness

### Community 104 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 107 - "Backups.kt"
Cohesion: 0.09
Nodes (5): BackupContents, BackupException, Problem, NEWER, UNREADABLE

### Community 108 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 109 - "ProgressActions"
Cohesion: 0.09
Nodes (3): EvidenceRoute, PracticeRoute, ProgressActions

### Community 112 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 113 - "StudyScreen"
Cohesion: 0.12
Nodes (19): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), Stage, AlmostRight (+11 more)

### Community 114 - "Version"
Cohesion: 0.16
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 115 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 118 - "TeachingRepository.kt"
Cohesion: 0.19
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 120 - "ChessForgeApplication.kt"
Cohesion: 0.14
Nodes (9): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner (+1 more)

### Community 122 - "Reading.kt"
Cohesion: 0.22
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 123 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 124 - "Chessboard"
Cohesion: 0.20
Nodes (5): rememberBoardArtist(), BoardDiagram(), Chessboard(), TableArtist, Standing

### Community 127 - "checks.yml"
Cohesion: 0.11
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 128 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Working here, Build, ChessForge, Knowledge base, Layout, Licences (+4 more)

### Community 130 - "Leanings.kt"
Cohesion: 0.25
Nodes (12): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+4 more)

### Community 131 - "EnginePanel"
Cohesion: 0.19
Nodes (16): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+8 more)

### Community 132 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 133 - "release.yml"
Cohesion: 0.11
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 135 - "PiecePainter.kt"
Cohesion: 0.17
Nodes (3): CarvedPieces, PieceDrawings, piecePainter()

### Community 142 - "Phrasebook"
Cohesion: 0.20
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 144 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 146 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 147 - "Company.kt"
Cohesion: 0.25
Nodes (4): Company(), reactionTo(), CompanyTest, asideContent()

### Community 151 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 155 - "StudyKind"
Cohesion: 0.13
Nodes (15): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+7 more)

### Community 157 - "ColorTheme"
Cohesion: 0.16
Nodes (12): toColorTheme(), colors(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+4 more)

### Community 161 - "PlayWindowsTest.kt"
Cohesion: 0.35
Nodes (6): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsReviewTest, WindowsTalkTest

### Community 163 - "PersistenceTest.kt"
Cohesion: 0.35
Nodes (9): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`() (+1 more)

### Community 166 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 169 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 170 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 171 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 191 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 192 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 199 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 202 - "PromotionPicker"
Cohesion: 0.43
Nodes (4): pieceName(), PromotionPicker(), SquareNode(), SquareNodes()

### Community 203 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 204 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 206 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 208 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 214 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 216 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 217 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 218 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 219 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 220 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 221 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 223 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **663 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+658 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1390 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **242 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `GamePanels.kt`, `Square`, `Move`, `EngineLine`, `assertthat`, `CoachWriter`, `Game`, `AppContainer.kt`, `Step`, `Coaching`, `Components.kt`, `getvalue`, `SettingsScreen.kt`, `TwinLab.kt`, `ChessForgeApp.kt`, `Storage`, `NewGameScreen.kt`, `PgnGame`, `LabUi`, `LibraryScreen.kt`, `Chessboard.kt`, `LabViewModel.kt`, `ScreensTest.kt`, `Expressions.kt`, `Screens`, `Piece`, `GameUiState`, `TestGames`, `.runTest`, `BoardGeometry`, `AppTest.kt`, `ChessForgeTheme`, `GameScreen`, `TableArtist.kt`, `GameSession`, `CoachTest`, `GameEntity.kt`, `GameText.kt`, `PracticeViewModel.kt`, `PracticeViewModelTest`, `MoveSoundTest.kt`, `.new`, `.ui`, `PracticeUi`, `GameFiles.kt`, `RemindersInAppTest.kt`, `ChessForgeDatabase`, `BuildHostEngine`, `ChessboardTest.kt`, `Reading.kt`, `Chessboard`, `.read`, `LabViewModelTest`, `TeacherTest`, `PlayWindowsTest.kt`, `PersistenceTest.kt`, `StrategyTest`, `CastlingRights`, `Look`, `PromotionPicker`, `SideChoice`?**
  _High betweenness centrality (0.126) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _663 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06376981796829125 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GamePanels.kt`, `Square`, `EngineLine`, `assertthat`, `CoachWriter`, `Game`, `AppContainer.kt`, `UciEngine`, `Step`, `Coaching`, `Components.kt`, `getvalue`, `SettingsScreen.kt`, `TwinLab.kt`, `ChessForgeApp.kt`, `Storage`, `Side`, `PgnGame`, `LabUi`, `Chessboard.kt`, `GameRecord`, `LabViewModel.kt`, `ScreensTest.kt`, `Screens`, `Piece`, `GameUiState`, `JournalEntry`, `TestGames`, `.parseUci`, `ChessForgeTheme`, `CoachTest`, `GameEntity.kt`, `PracticeViewModel.kt`, `MoveSoundTest.kt`, `.new`, `Twin`, `StudyViewModelTest.kt`, `PracticeUi`, `RetoldTest.kt`, `StyledCharacterTest`, `BoardInput`, `CoachWriterTest`, `.parse`, `StudyScreen`, `ChessboardTest.kt`, `Chessboard`, `EnginePanel`, `LabWindowsTest`, `ReviewTest`, `PerftTest`, `CastlingRights`, `.write`, `TrapsTest`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Should `Square` be split into smaller, more focused modules?**
  _Cohesion score 0.04304761904761905 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `Square`, `EngineLine`, `assertthat`, `CoachWriter`, `Game`, `GameActions`, `AppContainer.kt`, `UciEngine`, `Cause`, `Step`, `Coaching`, `Components.kt`, `getvalue`, `TwinLab.kt`, `ChessForgeApp.kt`, `Storage`, `NewGameScreen.kt`, `EndgameViewModel.kt`, `Side`, `PgnGame`, `LabUi`, `Chessboard.kt`, `GameRecord`, `LabViewModel.kt`, `Piece`, `GameUiState`, `.parseUci`, `TwinRepository.kt`, `AppTest.kt`, `GameSession`, `GameEntity.kt`, `LabViewModel`, `StudyActions`, `PracticeViewModel.kt`, `MoveSoundTest.kt`, `.new`, `Twin`, `StudyViewModelTest.kt`, `PracticeUi`, `EndgameActions`, `BoardInput`, `StudyScreen`, `ChessboardTest.kt`, `Reading.kt`, `Chessboard`, `EnginePanel`, `LabWindowsTest`, `.play`, `Company.kt`, `PersistenceTest.kt`, `OpeningsActions`, `StudyWindowsTest.kt`, `EndgameWindowsTest.kt`, `.write`, `.act`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.04132231404958678 - nodes in this community are weakly interconnected._