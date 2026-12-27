# Graph Report - ChessForge (2026-12-27)

## Corpus Check
- 399 files · ~351,629 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6640 nodes · 21617 edges · 385 communities (153 shown, 232 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1135 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `21c51d77`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- EngineLine
- GamePanels.kt
- GameScreen.kt
- Move
- AppContainer.kt
- NoActions
- Side
- Step
- LabViewModel.kt
- AppTest
- Settings.kt
- PgnGame
- ProgressViewModel.kt
- AppTest.kt
- assertthat
- Lesson
- Game
- Sound
- Components.kt
- Coaching
- ChessForgeApp.kt
- Outcome
- ProgressScreen.kt
- LabActions
- Call
- Charts.kt
- Style
- ChessboardTest.kt
- sounds.py
- getvalue
- Cause
- PersistenceTest.kt
- Art
- Expressions.kt
- Coach
- Chessboard
- MoveReview
- EndgameViewModel.kt
- Reminders.kt
- Storage
- Cue
- ProgressActions
- Square
- OpeningsViewModel.kt
- JournalEntry
- CoachPanel.kt
- Piece
- EntryKind
- GameRecord
- NewGameScreen.kt
- ReviewDao
- Measure
- Updater
- Screens
- UciEngine
- SettingsScreen.kt
- TwinRepository.kt
- .runTest
- Take
- GameScreen
- Strategy
- .new
- GameUiState
- Installer.kt
- RemindersTest.kt
- Updater.kt
- Deed
- .parse
- UpdaterTest
- CoachTest
- Endgame
- .end
- HootArtist
- TrainActions
- .parseUci
- MoveSoundTest.kt
- BoardMarks
- .leave
- MainActivity.kt
- .parse
- PracticeViewModel.kt
- StudyActions
- Rig
- SoundPlayerTest.kt
- PracticeUi
- PracticeViewModelTest
- ReminderUi.kt
- SoundsInAppTest.kt
- ColorThemesTest
- BoardInput
- GameViewModel
- .ui
- PlayerModel
- HomeScreen
- PracticeEntities.kt
- .search
- StudyScreen
- CoachWriterTest
- Mood
- EndgameActions
- RetoldTest.kt
- GameSoundsTest.kt
- ChessForgeApplication.kt
- TableArtist.kt
- TeachingRepository.kt
- Trait
- steps
- TiltedView
- ScreensTest
- ChessForgeDatabase.kt
- LibraryScreen.kt
- Reading.kt
- PlayerModelTest
- MistakesScreen
- UpdateJob.kt
- .parse
- Count
- Version
- steps
- Benchmarks.kt
- GameSummary
- Leanings.kt
- .read
- LabViewModelTest
- checks.yml
- README.md
- Composable
- TeacherTest
- knowledge.yml
- release.yml
- .`a backup brings everything to another device`
- SettingsRepository
- UciMessage
- Twin
- LookBackTest
- WindowsTest
- OwnOpenings
- Phrasebook
- Journey.kt
- sample_people.py
- StyledCharacterTest
- ReviewTest
- ChessForgeDatabase
- EndReason
- GameSession
- Company.kt
- NewGameTest.kt
- Meaning
- TwinState
- StockfishIntegrationTest
- Measuring.kt
- StudySoundsTest.kt
- solve
- UpdateUi.kt
- OwnMarks.kt
- TalkWriterTest
- .load
- RemindersInAppTest
- TipFinder
- StudyKind
- RecordTest
- BoardPalette
- SoundPlayer.kt
- RecordActions
- GameSession.kt
- BoardFactsTest
- .store
- RecordViewModel
- GameText.kt
- TestGames
- TwinStorageTest
- ProfileTest
- AcademyScreen.kt
- Opponent
- steps
- OpeningsActions
- UpdatesTest
- Portrait.kt
- PuzzleScore.kt
- Question
- Haul
- .line
- .load
- ChessForge: assessment and plan
- StudyWindowsTest.kt
- .layout
- .run
- findTips
- .lapse
- Sight
- Level
- .game
- EndgameWindowsTest.kt
- .`pictures of the boards`
- StorytellerTest
- .draw
- PerftTest
- readFile
- Look
- Milestone
- VoiceTest
- .of
- .traits
- strength
- The player model
- Roadmap
- WarmUpTest
- .tasks
- TrapsTest
- include
- Hinges.kt
- CoachLog
- Character
- TaskTextTest.kt
- hooks/knowledge.sh
- Degree
- Situation
- Kind
- .game
- UpdateActions
- PrivacyTest.kt
- Persona
- Arrival
- Temper
- Question
- SideChoice
- LabDialog
- murmur
- row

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

## Communities (385 total, 232 thin omitted)

### Community 0 - "EngineLine"
Cohesion: 0.03
Nodes (47): BundledEngineTest, WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine (+39 more)

### Community 1 - "GamePanels.kt"
Cohesion: 0.07
Nodes (33): EditorScreen(), Palette(), PaletteTile(), LabHeader(), LabMenu(), LabScreen(), title(), LicencesScreen() (+25 more)

### Community 2 - "GameScreen.kt"
Cohesion: 0.03
Nodes (25): item(), Finished(), Motion, Confetti(), isCalm(), Paper, Stars(), Gaze (+17 more)

### Community 3 - "Move"
Cohesion: 0.04
Nodes (22): Witness, captured(), Exchange, LapseFinder, Structure, WarmUp, IllegalMoveException, Move (+14 more)

### Community 4 - "AppContainer.kt"
Cohesion: 0.05
Nodes (27): Problems, depth(), Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY (+19 more)

### Community 6 - "Side"
Cohesion: 0.04
Nodes (47): captureBefore(), Phase, ENDGAME, MIDDLEGAME, OPENING, Standing, material(), Capture (+39 more)

### Community 7 - "Step"
Cohesion: 0.04
Nodes (55): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+47 more)

### Community 8 - "LabViewModel.kt"
Cohesion: 0.05
Nodes (23): NamedOpening, OpeningNames, positionKey(), Continuation, OpeningTree, readTraps(), Traps, TrapStage (+15 more)

### Community 10 - "Settings.kt"
Cohesion: 0.03
Nodes (62): AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET, WALNUT (+54 more)

### Community 11 - "PgnGame"
Cohesion: 0.05
Nodes (11): Pgn, Branch, PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest (+3 more)

### Community 12 - "ProgressViewModel.kt"
Cohesion: 0.06
Nodes (32): Rating, change(), Diary, GameDecisions, LookBack, Span, MONTH, WEEK (+24 more)

### Community 14 - "assertthat"
Cohesion: 0.06
Nodes (7): Random, Evaluated, Fen, San, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`()

### Community 15 - "Lesson"
Cohesion: 0.06
Nodes (39): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+31 more)

### Community 16 - "Game"
Cohesion: 0.07
Nodes (28): ComputerOpponent, beginning(), mode(), result(), timeControl(), toRecord(), toSummary(), words() (+20 more)

### Community 17 - "Sound"
Cohesion: 0.05
Nodes (42): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+34 more)

### Community 18 - "Components.kt"
Cohesion: 0.07
Nodes (26): Fallen(), GameOver(), Numbers(), resultArt(), SaidByHoot(), Strength(), Welcome(), EntryCard() (+18 more)

### Community 19 - "Coaching"
Cohesion: 0.07
Nodes (31): Advice, Alternative, Threat, Memory, Fresh, Teacher, Thought, Advise (+23 more)

### Community 20 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (29): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+21 more)

### Community 21 - "Outcome"
Cohesion: 0.08
Nodes (23): PracticeRepository, Attempt, Exercise, Mastery, LEARNING, MASTERED, NEW, RELIABLE (+15 more)

### Community 22 - "ProgressScreen.kt"
Cohesion: 0.09
Nodes (37): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), CharacterCard(), tasteNumbers(), EvidenceScreen() (+29 more)

### Community 23 - "LabActions"
Cohesion: 0.06
Nodes (18): LabActions, color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken() (+10 more)

### Community 24 - "Call"
Cohesion: 0.06
Nodes (29): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+21 more)

### Community 25 - "Charts.kt"
Cohesion: 0.05
Nodes (10): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+2 more)

### Community 26 - "Style"
Cohesion: 0.07
Nodes (33): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+25 more)

### Community 27 - "ChessboardTest.kt"
Cohesion: 0.10
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 28 - "sounds.py"
Cohesion: 0.06
Nodes (35): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+27 more)

### Community 29 - "getvalue"
Cohesion: 0.09
Nodes (5): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest

### Community 30 - "Cause"
Cohesion: 0.06
Nodes (31): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+23 more)

### Community 31 - "PersistenceTest.kt"
Cohesion: 0.07
Nodes (8): BackupContents, BackupException, Problem, NEWER, UNREADABLE, JournalTest, StudyStorageTest, TeachingStorageTest

### Community 32 - "Art"
Cohesion: 0.04
Nodes (48): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+40 more)

### Community 33 - "Expressions.kt"
Cohesion: 0.08
Nodes (13): hintActs(), isHeard(), opening(), overviewActs(), resultActs(), reviewActs(), toOwnMove(), toTheirMove() (+5 more)

### Community 34 - "Coach"
Cohesion: 0.09
Nodes (10): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Coach, Log (+2 more)

### Community 35 - "Chessboard"
Cohesion: 0.09
Nodes (12): arrow(), BoardArtist, rememberBoardArtist(), BoardGeometry, BoardDiagram(), boardView(), Chessboard(), pieceName() (+4 more)

### Community 36 - "MoveReview"
Cohesion: 0.16
Nodes (4): findLapse(), Lapse, MoveReview, CoachWriter

### Community 37 - "EndgameViewModel.kt"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 38 - "Reminders.kt"
Cohesion: 0.09
Nodes (12): played(), daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN (+4 more)

### Community 39 - "Storage"
Cohesion: 0.10
Nodes (8): GameRepository, Storage, StorageQueue, LessonEntity, StudyDao, StudyRepository, TryEntity, GameStarter

### Community 40 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 41 - "ProgressActions"
Cohesion: 0.07
Nodes (11): EvidenceRoute, ProgressActions, Drill, ENDGAMES, OPENINGS, PUZZLES, THINKING, Habits() (+3 more)

### Community 42 - "Square"
Cohesion: 0.15
Nodes (32): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+24 more)

### Community 43 - "OpeningsViewModel.kt"
Cohesion: 0.12
Nodes (8): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 44 - "JournalEntry"
Cohesion: 0.11
Nodes (6): JournalDao, JournalEntity, JournalEntry, JournalRepository, RatingEntity, EntryViewModel

### Community 45 - "CoachPanel.kt"
Cohesion: 0.12
Nodes (29): CoachState, Failed, Silent, Thinking, Warning, Quality, BEST, BLUNDER (+21 more)

### Community 46 - "Piece"
Cohesion: 0.08
Nodes (18): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+10 more)

### Community 47 - "EntryKind"
Cohesion: 0.07
Nodes (13): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+5 more)

### Community 49 - "NewGameScreen.kt"
Cohesion: 0.13
Nodes (19): Found(), ImportScreen(), problem(), WhoAreYou(), Choices(), ClockChoice(), CoachingChoice(), NameField() (+11 more)

### Community 50 - "ReviewDao"
Cohesion: 0.12
Nodes (3): ExampleRow, ReviewDao, StoppedRow

### Community 51 - "Measure"
Cohesion: 0.06
Nodes (33): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+25 more)

### Community 52 - "Updater"
Cohesion: 0.14
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 53 - "Screens"
Cohesion: 0.13
Nodes (16): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+8 more)

### Community 54 - "UciEngine"
Cohesion: 0.12
Nodes (9): EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, UciEngine, main(), main(), look() (+1 more)

### Community 55 - "SettingsScreen.kt"
Cohesion: 0.17
Nodes (22): Settings, BoardSection(), Cell(), Choices(), CoachSection(), ForgetPlayer(), Look(), Options() (+14 more)

### Community 56 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 57 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 58 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 59 - "GameScreen"
Cohesion: 0.18
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 60 - "Strategy"
Cohesion: 0.07
Nodes (27): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+19 more)

### Community 61 - ".new"
Cohesion: 0.18
Nodes (12): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`() (+4 more)

### Community 62 - "GameUiState"
Cohesion: 0.16
Nodes (25): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), MoveCell(), MoveRow() (+17 more)

### Community 63 - "Installer.kt"
Cohesion: 0.09
Nodes (14): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+6 more)

### Community 64 - "RemindersTest.kt"
Cohesion: 0.13
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 65 - "Updater.kt"
Cohesion: 0.10
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 66 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 69 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 70 - "Endgame"
Cohesion: 0.11
Nodes (8): Endgame, Goal, DRAW, MATE, QUEEN, EndgamesTest, Judge, RepertoireTest

### Community 71 - ".end"
Cohesion: 0.14
Nodes (6): PlayWindowsTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 72 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 73 - "TrainActions"
Cohesion: 0.13
Nodes (10): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+2 more)

### Community 74 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 76 - "BoardMarks"
Cohesion: 0.16
Nodes (8): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark, TalkWriter

### Community 77 - ".leave"
Cohesion: 0.12
Nodes (7): EditorRoute, EntryActions, LabRoute, NotesActions, Note, NotesActions, EntryActions

### Community 79 - ".parse"
Cohesion: 0.14
Nodes (3): FenException, NotationTest, Entry

### Community 80 - "PracticeViewModel.kt"
Cohesion: 0.14
Nodes (13): startOfDay(), PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding (+5 more)

### Community 84 - "PracticeUi"
Cohesion: 0.14
Nodes (8): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeUi, NoPracticeActions

### Community 86 - "ReminderUi.kt"
Cohesion: 0.12
Nodes (5): playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write()

### Community 91 - ".ui"
Cohesion: 0.29
Nodes (3): Seen, reactionTo(), ExpressionsTest

### Community 92 - "PlayerModel"
Cohesion: 0.19
Nodes (9): Baseline, Habit, PlayerModel, Skill, Trend, BETTER, WORSE, Weakness (+1 more)

### Community 93 - "HomeScreen"
Cohesion: 0.18
Nodes (12): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+4 more)

### Community 94 - "PracticeEntities.kt"
Cohesion: 0.16
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 95 - ".search"
Cohesion: 0.21
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 96 - "StudyScreen"
Cohesion: 0.11
Nodes (21): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), Stage, AlmostRight (+13 more)

### Community 98 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 99 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 100 - "RetoldTest.kt"
Cohesion: 0.16
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 102 - "ChessForgeApplication.kt"
Cohesion: 0.13
Nodes (9): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner (+1 more)

### Community 103 - "TableArtist.kt"
Cohesion: 0.15
Nodes (3): rememberTableArtist(), TableArtist, Standing

### Community 104 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 105 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 106 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 107 - "TiltedView"
Cohesion: 0.22
Nodes (3): BoardView, FlatView, TiltedView

### Community 108 - "ScreensTest"
Cohesion: 0.13
Nodes (5): ScreensTest, ThemeMode, DARK, LIGHT, SYSTEM

### Community 110 - "LibraryScreen.kt"
Cohesion: 0.14
Nodes (6): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished()

### Community 111 - "Reading.kt"
Cohesion: 0.21
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 113 - "MistakesScreen"
Cohesion: 0.16
Nodes (5): PracticeRoute, MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 116 - "Count"
Cohesion: 0.20
Nodes (11): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+3 more)

### Community 117 - "Version"
Cohesion: 0.17
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 118 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 119 - "Benchmarks.kt"
Cohesion: 0.15
Nodes (4): Benchmarks, Numbers, On real devices, Things to try

### Community 120 - "GameSummary"
Cohesion: 0.14
Nodes (8): GameSummary, LibraryState, Loading, Ready, LibraryViewModel, Ready, HomeViewModel, Score

### Community 121 - "Leanings.kt"
Cohesion: 0.24
Nodes (13): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+5 more)

### Community 124 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 125 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Working here, Build, ChessForge, Knowledge base, Layout, Licences (+4 more)

### Community 126 - "Composable"
Cohesion: 0.18
Nodes (11): Estimate, Norm, AdviceCard(), Ahead(), Overall(), Range(), Statement(), strength() (+3 more)

### Community 127 - "TeacherTest"
Cohesion: 0.19
Nodes (3): TeacherTest, Memory, EngineSettings

### Community 128 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 129 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 131 - "SettingsRepository"
Cohesion: 0.18
Nodes (4): SettingsRepository, Keys, SettingsViewModel, TrainViewModel

### Community 132 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 133 - "Twin"
Cohesion: 0.23
Nodes (3): Habits, Choice, Twin

### Community 136 - "OwnOpenings"
Cohesion: 0.23
Nodes (7): NamedVariation, Variations, Famous, OwnOpenings, Lore, Noticed, WindowsCoachTest

### Community 137 - "Phrasebook"
Cohesion: 0.20
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 138 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 139 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 142 - "ChessForgeDatabase"
Cohesion: 0.27
Nodes (8): ChessForgeDatabase, GameEntity, toEntity(), FindingEntity, HintEntity, ObservationEntity, ReviewEntity, WarningEntity

### Community 143 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 145 - "Company.kt"
Cohesion: 0.25
Nodes (4): Company(), reactionTo(), CompanyTest, asideContent()

### Community 147 - "Meaning"
Cohesion: 0.19
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 150 - "Measuring.kt"
Cohesion: 0.27
Nodes (13): check(), decisions(), decode(), encode(), fit(), lapses(), main(), RatedGame (+5 more)

### Community 152 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 153 - "UpdateUi.kt"
Cohesion: 0.25
Nodes (6): permissionScreen(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateSettings()

### Community 156 - ".load"
Cohesion: 0.22
Nodes (3): Ambushes, Entry, AmbushTest

### Community 159 - "StudyKind"
Cohesion: 0.13
Nodes (15): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+7 more)

### Community 161 - "BoardPalette"
Cohesion: 0.18
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 164 - "GameSession.kt"
Cohesion: 0.19
Nodes (7): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, SessionState, Turn

### Community 166 - ".store"
Cohesion: 0.20
Nodes (5): decodeLines(), encodeLines(), movesText(), readable(), toEntity()

### Community 167 - "RecordViewModel"
Cohesion: 0.22
Nodes (3): diary(), RecordViewModel, Everything

### Community 168 - "GameText.kt"
Cohesion: 0.30
Nodes (12): drawOffer(), notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+4 more)

### Community 172 - "AcademyScreen.kt"
Cohesion: 0.38
Nodes (7): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status()

### Community 173 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 174 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 178 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 179 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 180 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 183 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 186 - ".run"
Cohesion: 0.20
Nodes (4): GameScreenState, Loading, Ready, Unavailable

### Community 189 - "Sight"
Cohesion: 0.27
Nodes (6): Sight, Blind, Open, Still, Vision, VisionTask

### Community 190 - "Level"
Cohesion: 0.22
Nodes (8): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, habit(), MeasureText

### Community 198 - "Look"
Cohesion: 0.29
Nodes (3): choices(), decisionsOf(), Look

### Community 199 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 203 - "strength"
Cohesion: 0.39
Nodes (9): check(), main(), readSamples(), Sample, Score, score(), strength(), Studied (+1 more)

### Community 204 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 205 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 210 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 214 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 216 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 217 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 218 - "Situation"
Cohesion: 0.33
Nodes (6): Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 219 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, LEARN, PLAY, PRACTISE, REVISE, SOLVE

### Community 225 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 226 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 227 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 228 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 229 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **663 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+658 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1389 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **232 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `EngineLine`, `GamePanels.kt`, `GameScreen.kt`, `Move`, `AppContainer.kt`, `Step`, `LabViewModel.kt`, `AppTest`, `PgnGame`, `AppTest.kt`, `assertthat`, `Game`, `Coaching`, `ChessForgeApp.kt`, `LabActions`, `Charts.kt`, `ChessboardTest.kt`, `getvalue`, `PersistenceTest.kt`, `Expressions.kt`, `Coach`, `Chessboard`, `MoveReview`, `Storage`, `Square`, `OpeningsViewModel.kt`, `CoachPanel.kt`, `Piece`, `NewGameScreen.kt`, `SettingsScreen.kt`, `.runTest`, `GameScreen`, `.new`, `GameUiState`, `CoachTest`, `Endgame`, `MoveSoundTest.kt`, `BoardMarks`, `.parse`, `PracticeViewModel.kt`, `PracticeUi`, `PracticeViewModelTest`, `.ui`, `GameSoundsTest.kt`, `TiltedView`, `ChessForgeDatabase.kt`, `LibraryScreen.kt`, `Reading.kt`, `.read`, `LabViewModelTest`, `TeacherTest`, `OwnOpenings`, `ChessForgeDatabase`, `EndReason`, `GameSession`, `Measuring.kt`, `.load`, `TipFinder`, `GameSession.kt`, `GameText.kt`, `findTips`, `Sight`, `Look`, `strength`, `SideChoice`?**
  _High betweenness centrality (0.126) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _663 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.033932135728542916 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `EngineLine`, `GamePanels.kt`, `GameScreen.kt`, `AppContainer.kt`, `Side`, `Step`, `LabViewModel.kt`, `PgnGame`, `AppTest.kt`, `assertthat`, `Game`, `Coaching`, `ChessForgeApp.kt`, `Outcome`, `LabActions`, `ChessboardTest.kt`, `getvalue`, `PersistenceTest.kt`, `Coach`, `Chessboard`, `MoveReview`, `Storage`, `Square`, `JournalEntry`, `CoachPanel.kt`, `Piece`, `GameRecord`, `SettingsScreen.kt`, `.new`, `GameUiState`, `CoachTest`, `Endgame`, `MoveSoundTest.kt`, `.parse`, `PracticeViewModel.kt`, `PracticeUi`, `BoardInput`, `StudyScreen`, `CoachWriterTest`, `RetoldTest.kt`, `.parse`, `GameSummary`, `Twin`, `OwnOpenings`, `StyledCharacterTest`, `ReviewTest`, `StockfishIntegrationTest`, `.load`, `TipFinder`, `TestGames`, `findTips`, `.lapse`, `Sight`, `PerftTest`, `TrapsTest`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07367568817950497 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `EngineLine`, `GamePanels.kt`, `GameScreen.kt`, `AppContainer.kt`, `NoActions`, `Side`, `Step`, `LabViewModel.kt`, `PgnGame`, `AppTest.kt`, `assertthat`, `Game`, `Coaching`, `ChessForgeApp.kt`, `LabActions`, `ChessboardTest.kt`, `getvalue`, `Cause`, `PersistenceTest.kt`, `Coach`, `Chessboard`, `MoveReview`, `EndgameViewModel.kt`, `Square`, `OpeningsViewModel.kt`, `CoachPanel.kt`, `TwinRepository.kt`, `.new`, `GameUiState`, `Endgame`, `.parseUci`, `MoveSoundTest.kt`, `BoardMarks`, `PracticeViewModel.kt`, `StudyActions`, `PracticeUi`, `ReminderUi.kt`, `BoardInput`, `GameViewModel`, `StudyScreen`, `EndgameActions`, `Reading.kt`, `.parse`, `Twin`, `OwnOpenings`, `GameSession`, `Company.kt`, `Measuring.kt`, `OwnMarks.kt`, `TipFinder`, `GameSession.kt`, `TestGames`, `OpeningsActions`, `PuzzleScore.kt`, `StudyWindowsTest.kt`, `findTips`, `.lapse`, `Sight`, `EndgameWindowsTest.kt`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `GameScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.028586912342501016 - nodes in this community are weakly interconnected._