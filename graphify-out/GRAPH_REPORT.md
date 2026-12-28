# Graph Report - ChessForge (2026-12-28)

## Corpus Check
- 406 files · ~362,426 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6838 nodes · 22308 edges · 416 communities (150 shown, 266 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1162 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `d1589347`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- GameMode
- GamePanels.kt
- Components.kt
- Piece
- LabViewModel.kt
- AppContainer.kt
- Game
- UciEngine
- NoActions
- assertthat
- Measure
- Charts.kt
- Outcome
- getvalue
- Sound
- Art
- Chessboard.kt
- ReviewRepository
- PracticeScreen.kt
- ChessForgeApp.kt
- PracticeViewModelTest
- ProgressViewModel.kt
- Lesson
- ProgressActions
- AppTest
- Cause
- sounds.py
- LabActions
- RecordViewModel.kt
- Chessboard
- StudyActions
- ChessboardTest.kt
- EndgameViewModel
- Delight.kt
- GameUiState
- Cue
- Screens
- GameViewModel
- ScreensTest.kt
- GameRecord
- Span
- planToday
- Strategy
- Expressions.kt
- Benchmarks.kt
- .runTest
- .new
- Updater
- Count
- PlayWindowsTest.kt
- SettingsScreen.kt
- Line
- CaptureScene.kt
- Take
- ChessForgeTheme
- TwinRepository.kt
- CoachWriter
- GameScreen
- Deed
- PositionTest
- StudyKind
- TiltedView
- NotebookRepository
- pieces.py
- CoachTest
- GameEntity.kt
- LabViewModel
- UpdaterTest
- BoardGeometry
- TrainActions
- SoundsInAppTest.kt
- Reminders.kt
- .parseUci
- HootArtist
- GameFiles
- GameRepository
- Trait
- .describe
- Mood
- Rig
- Call
- UpdatesTest.kt
- ColorThemesTest
- GameSoundsTest.kt
- AppTest.kt
- RemindersTest.kt
- HomeScreen
- PiecePainter.kt
- StyledCharacterTest
- BoardInput
- JournalRepository
- RecordViewModel
- NewGameScreen.kt
- EndgameActions
- EntryKind
- .ui
- CoachPanel.kt
- CoachWriterTest
- MainActivity.kt
- GameSession
- .parse
- UciEngineTest
- RetoldTest.kt
- Version
- .leave
- PracticeEntities.kt
- TeachingRepository.kt
- steps
- BoardTiltTest
- RemindersInAppTest.kt
- Settings.kt
- BuildHostEngine
- PlayerModelTest
- sample_people.py
- Reading.kt
- .parse
- LabUi
- steps
- Updater.kt
- UpdateUi.kt
- .read
- LabViewModelTest
- Appearance.kt
- ChessForgeApplication.kt
- README.md
- Habits
- UpdateProblem
- knowledge.yml
- release.yml
- HootAliveTest.kt
- TwinState
- UciMessage
- LevelTest.kt
- WindowsTest
- TestGames
- Storage
- ReviewTest
- BoardColors
- LabWindowsTest
- CaptureSceneTest
- SoundPlayerTest
- AcademyScreen
- Meaning
- StockfishIntegrationTest
- StudySoundsTest.kt
- Installer.kt
- checks.yml
- Remark
- TalkWriterTest
- OpeningsViewModel.kt
- Updates.kt
- SoundPlayer.kt
- .game
- .`a backup brings everything to another device`
- Challenge
- NewGameViewModel.kt
- Reminders
- Ground
- MistakesActions
- NewGameTest.kt
- Style
- Leanings.kt
- OwnMarks.kt
- BoardStyle.kt
- Phrasebook
- BackupFiles.kt
- JournalTheme
- UpdateJob.kt
- BoardFactsTest
- .parse
- PgnGame
- TwinStorageTest
- Studied
- ProfileTest
- Opponent
- steps
- BoardMarks
- PuzzleScore.kt
- Question
- Haul
- ChessForge: assessment and plan
- StudyWindowsTest.kt
- SoundPlayer
- .layout
- Reaction
- Portrait.kt
- findTips
- .lapse
- MoveTree
- .read
- OpeningsTest
- Twin
- EndgameWindowsTest.kt
- StorytellerTest
- OpeningsActions
- .draw
- MoveReview
- .write
- Example
- Milestone
- .reached
- VoiceTest
- CastlingRights
- PerftTest
- VariationsTest
- Look
- .traits
- The player model
- Roadmap
- JournalEntry
- ReminderJob.kt
- .of
- WarmUpTest
- CaptureAnimation
- .import
- .tasks
- TrapsTest
- include
- CaptureStyle
- JournalActions
- Character
- LabPanel
- passages
- EvidenceViewModel.kt
- Ambushes
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- CoachDetail
- ReminderTime
- .game
- TaskTextTest
- UpdateActions
- PrivacyTest.kt
- Arrival
- Temper
- Goal
- Reason
- Question
- AmbushStage
- SideChoice
- Problem
- LabDialog
- murmur
- row

## God Nodes (most connected - your core abstractions)
1. `Move` - 302 edges
2. `Position` - 283 edges
3. `Side` - 263 edges
4. `Square` - 184 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 92 edges
8. `Art` - 91 edges
9. `Sound` - 88 edges
10. `EngineLine` - 87 edges

## Surprising Connections (you probably didn't know these)
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt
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

## Communities (416 total, 266 thin omitted)

### Community 0 - "Move"
Cohesion: 0.03
Nodes (73): Advice, Alternative, Threat, Witness, Phase, ENDGAME, MIDDLEGAME, OPENING (+65 more)

### Community 1 - "GameMode"
Cohesion: 0.03
Nodes (59): Analyst, WinChance, PonderTest, Counting, JournalTest, TeachingStorageTest, Indifferent, ChessEngine (+51 more)

### Community 2 - "GamePanels.kt"
Cohesion: 0.06
Nodes (6): KnowledgeCard(), forge(), AngleSheet(), canTiltBoard(), CardChoice, GameMetrics

### Community 3 - "Components.kt"
Cohesion: 0.05
Nodes (55): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Found(), ImportScreen(), problem() (+47 more)

### Community 4 - "Piece"
Cohesion: 0.03
Nodes (67): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+59 more)

### Community 5 - "LabViewModel.kt"
Cohesion: 0.05
Nodes (40): Memory, Fresh, Teacher, Thought, LessonMove, LessonOver, Moment, Nudge (+32 more)

### Community 6 - "AppContainer.kt"
Cohesion: 0.03
Nodes (14): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, BackupException, Ambush (+6 more)

### Community 7 - "Game"
Cohesion: 0.04
Nodes (37): Key, captureBefore(), Effort, LIVE, REVIEW, THREAT, Coach, Log (+29 more)

### Community 8 - "UciEngine"
Cohesion: 0.05
Nodes (17): BundledEngineTest, TeacherTest, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine (+9 more)

### Community 10 - "assertthat"
Cohesion: 0.06
Nodes (14): Random, Evaluated, Fen, San, StudyStorageTest, Academy, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`() (+6 more)

### Community 11 - "Measure"
Cohesion: 0.05
Nodes (51): Baseline, Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE (+43 more)

### Community 12 - "Charts.kt"
Cohesion: 0.05
Nodes (20): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+12 more)

### Community 13 - "Outcome"
Cohesion: 0.07
Nodes (26): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+18 more)

### Community 14 - "getvalue"
Cohesion: 0.08
Nodes (6): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest, ComponentSoundsTest

### Community 15 - "Sound"
Cohesion: 0.05
Nodes (44): clockSound(), Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+36 more)

### Community 16 - "Art"
Cohesion: 0.04
Nodes (56): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished(), View, FRIENDS (+48 more)

### Community 17 - "Chessboard.kt"
Cohesion: 0.04
Nodes (6): AngleSlider(), CapturePreview(), Shown, Gaze, Hoot(), towards()

### Community 18 - "ReviewRepository"
Cohesion: 0.08
Nodes (15): CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+7 more)

### Community 19 - "PracticeScreen.kt"
Cohesion: 0.07
Nodes (31): EditorScreen(), Palette(), PaletteTile(), buttons(), helpLabel(), marks(), StudyHeader(), studyName() (+23 more)

### Community 20 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 21 - "PracticeViewModelTest"
Cohesion: 0.08
Nodes (14): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+6 more)

### Community 22 - "ProgressViewModel.kt"
Cohesion: 0.06
Nodes (16): GameSummary, SettingsRepository, Keys, LibraryState, Loading, Ready, LibraryViewModel, Ready (+8 more)

### Community 23 - "Lesson"
Cohesion: 0.07
Nodes (34): Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE, ENDGAMES, OPENINGS (+26 more)

### Community 24 - "ProgressActions"
Cohesion: 0.08
Nodes (25): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+17 more)

### Community 26 - "Cause"
Cohesion: 0.08
Nodes (26): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+18 more)

### Community 27 - "sounds.py"
Cohesion: 0.06
Nodes (35): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+27 more)

### Community 28 - "LabActions"
Cohesion: 0.07
Nodes (10): LabActions, color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel() (+2 more)

### Community 29 - "RecordViewModel.kt"
Cohesion: 0.08
Nodes (25): Problems, Entry, depth(), startOfDay(), Try, accuracy(), calibration(), Confidence (+17 more)

### Community 30 - "Chessboard"
Cohesion: 0.08
Nodes (12): arrows(), rings(), BoardDiagram(), boardView(), Chessboard(), pieceName(), PromotionPicker(), SquareNode() (+4 more)

### Community 31 - "StudyActions"
Cohesion: 0.09
Nodes (20): StudyActions, StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await() (+12 more)

### Community 33 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 34 - "Delight.kt"
Cohesion: 0.08
Nodes (18): TwinCard(), twinDetail(), Confetti(), isCalm(), Paper, ProgressLine(), Stars(), isTested() (+10 more)

### Community 35 - "GameUiState"
Cohesion: 0.12
Nodes (35): BrowseControls(), Captured(), ClockFace(), clockText(), drawOffer(), FriendCard(), gameButtons(), GameHeader() (+27 more)

### Community 36 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 37 - "Screens"
Cohesion: 0.10
Nodes (18): AppContainer, Past, actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+10 more)

### Community 38 - "GameViewModel"
Cohesion: 0.08
Nodes (9): GameReview, overviewActs(), GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog (+1 more)

### Community 39 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 40 - "GameRecord"
Cohesion: 0.14
Nodes (4): decodeLines(), encodeLines(), ReviewStorageTest, GameRecord

### Community 41 - "Span"
Cohesion: 0.10
Nodes (20): RecordActions, Rating, Span, MONTH, WEEK, Back(), Compared(), Months() (+12 more)

### Community 42 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 43 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 45 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 46 - ".runTest"
Cohesion: 0.23
Nodes (5): ComputerOpponent, ComputerOpponent, GameSessionTest, Negotiator, SlowOpponent

### Community 47 - ".new"
Cohesion: 0.16
Nodes (14): beginning(), `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`() (+6 more)

### Community 48 - "Updater"
Cohesion: 0.14
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 49 - "Count"
Cohesion: 0.11
Nodes (19): Memory, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen (+11 more)

### Community 50 - "PlayWindowsTest.kt"
Cohesion: 0.13
Nodes (8): DrawOffer, PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 51 - "SettingsScreen.kt"
Cohesion: 0.17
Nodes (22): Settings, Angle(), BoardSection(), Captures(), Cell(), Choices(), CoachSection(), ForgetPlayer() (+14 more)

### Community 52 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 53 - "CaptureScene.kt"
Cohesion: 0.16
Nodes (15): BoardChange, Travel, Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL (+7 more)

### Community 54 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 55 - "ChessForgeTheme"
Cohesion: 0.22
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 56 - "TwinRepository.kt"
Cohesion: 0.14
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 58 - "GameScreen"
Cohesion: 0.20
Nodes (11): GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout, Book, Scrolling (+3 more)

### Community 59 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 61 - "StudyKind"
Cohesion: 0.07
Nodes (29): Sight, Blind, Open, Stage, AlmostRight, Checking, Done, NotYet (+21 more)

### Community 62 - "TiltedView"
Cohesion: 0.12
Nodes (3): TiltedView, CapturePreviewTest, TiltedBoardTest

### Community 63 - "NotebookRepository"
Cohesion: 0.16
Nodes (5): Note, NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 64 - "pieces.py"
Cohesion: 0.13
Nodes (15): bishop(), box(), closed(), cut(), foot(), king(), knight(), lathe() (+7 more)

### Community 65 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 66 - "GameEntity.kt"
Cohesion: 0.10
Nodes (25): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 67 - "LabViewModel"
Cohesion: 0.11
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 69 - "BoardGeometry"
Cohesion: 0.15
Nodes (4): BoardGeometry, BoardView, FlatView, tallness()

### Community 70 - "TrainActions"
Cohesion: 0.13
Nodes (10): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+2 more)

### Community 72 - "Reminders.kt"
Cohesion: 0.12
Nodes (10): isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, usualTime() (+2 more)

### Community 73 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 74 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 76 - "GameRepository"
Cohesion: 0.12
Nodes (4): GameDao, GameRepository, played(), GameStore

### Community 77 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 78 - ".describe"
Cohesion: 0.17
Nodes (5): change(), Diary, LookBack, Stretch, LookBackTest

### Community 79 - "Mood"
Cohesion: 0.07
Nodes (28): hintActs(), resultActs(), reviewActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING (+20 more)

### Community 81 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 87 - "HomeScreen"
Cohesion: 0.17
Nodes (13): NewTwoPlayerGameRoute, PracticeRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+5 more)

### Community 88 - "PiecePainter.kt"
Cohesion: 0.13
Nodes (5): CarvedPieces, CarvedSet, PieceDrawings, piecePainter(), rememberCarvedPieces()

### Community 91 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 92 - "RecordViewModel"
Cohesion: 0.11
Nodes (4): readFile(), RecordViewModel, Everything, RecordTest

### Community 93 - "NewGameScreen.kt"
Cohesion: 0.20
Nodes (17): item(), Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice() (+9 more)

### Community 94 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 95 - "EntryKind"
Cohesion: 0.13
Nodes (11): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, EntryViewModel (+3 more)

### Community 97 - "CoachPanel.kt"
Cohesion: 0.21
Nodes (19): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+11 more)

### Community 102 - "UciEngineTest"
Cohesion: 0.21
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 103 - "RetoldTest.kt"
Cohesion: 0.16
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 104 - "Version"
Cohesion: 0.16
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 105 - ".leave"
Cohesion: 0.13
Nodes (5): EditorRoute, EntryActions, NotesActions, NotesActions, EntryActions

### Community 106 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 107 - "TeachingRepository.kt"
Cohesion: 0.18
Nodes (5): StorageQueue, TeachingRepository, Stored, TopicDao, TopicEntity

### Community 108 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 109 - "BoardTiltTest"
Cohesion: 0.20
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 111 - "Settings.kt"
Cohesion: 0.09
Nodes (12): Notation, FIGURINES, LETTERS, PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON (+4 more)

### Community 114 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 115 - "Reading.kt"
Cohesion: 0.21
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 117 - "LabUi"
Cohesion: 0.20
Nodes (8): Company(), reactionTo(), LabHeader(), LabMenu(), LabScreen(), title(), LabUi, CompanyTest

### Community 118 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 119 - "Updater.kt"
Cohesion: 0.12
Nodes (6): UpdateMode, AUTOMATIC, OFF, TELL, Surroundings, FakeDevice

### Community 120 - "UpdateUi.kt"
Cohesion: 0.21
Nodes (8): permissionScreen(), reason(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateQuestion(), UpdateSettings()

### Community 123 - "Appearance.kt"
Cohesion: 0.13
Nodes (19): palette(), toBoardStyle(), toCaptureStyle(), toColorTheme(), toDetail(), toPieceSet(), Detail, ADVANCED (+11 more)

### Community 124 - "ChessForgeApplication.kt"
Cohesion: 0.17
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 125 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Working here, Build, ChessForge, Knowledge base, Layout, Licences (+4 more)

### Community 126 - "Habits"
Cohesion: 0.14
Nodes (7): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 127 - "UpdateProblem"
Cohesion: 0.15
Nodes (9): AndroidInstaller, Installer, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED (+1 more)

### Community 128 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 129 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 132 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 133 - "LevelTest.kt"
Cohesion: 0.18
Nodes (3): suggestLevel(), Played, LevelTest

### Community 138 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 142 - "AcademyScreen"
Cohesion: 0.23
Nodes (8): AcademyActions, AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status()

### Community 143 - "Meaning"
Cohesion: 0.19
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 146 - "Installer.kt"
Cohesion: 0.16
Nodes (5): InstallAnswer, Confirm, Declined, Failed, InstallReceiver

### Community 147 - "checks.yml"
Cohesion: 0.12
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 150 - "OpeningsViewModel.kt"
Cohesion: 0.24
Nodes (4): RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 153 - ".game"
Cohesion: 0.26
Nodes (4): PgnProblem, PgnReader, Node, Reader

### Community 155 - "Challenge"
Cohesion: 0.38
Nodes (3): Challenge, nextChallenge(), ChallengeTest

### Community 156 - "NewGameViewModel.kt"
Cohesion: 0.22
Nodes (9): beatenStyles(), Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), NewGameState (+1 more)

### Community 158 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 161 - "Style"
Cohesion: 0.14
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 162 - "Leanings.kt"
Cohesion: 0.36
Nodes (10): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+2 more)

### Community 164 - "BoardStyle.kt"
Cohesion: 0.20
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 165 - "Phrasebook"
Cohesion: 0.26
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 173 - "Studied"
Cohesion: 0.24
Nodes (10): chances(), normalise(), Usual, check(), main(), Sample, Score, score() (+2 more)

### Community 175 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 176 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 177 - "BoardMarks"
Cohesion: 0.19
Nodes (6): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN

### Community 178 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 179 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 180 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 181 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 186 - "Reaction"
Cohesion: 0.31
Nodes (8): isHeard(), opening(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction, reactionTo()

### Community 201 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 209 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 210 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 215 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 219 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 220 - "CaptureStyle"
Cohesion: 0.25
Nodes (8): CaptureStyle, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 223 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 224 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 225 - "passages"
Cohesion: 0.33
Nodes (7): Origin, ENGINE, GAME, OWN, Passage, passages(), Token

### Community 226 - "EvidenceViewModel.kt"
Cohesion: 0.38
Nodes (4): Claim, Counted, Mistake, EvidenceViewModel

### Community 229 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 230 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 231 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 232 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 238 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 239 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 240 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 241 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 242 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 243 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 244 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 245 - "Problem"
Cohesion: 0.67
Nodes (3): Problem, NEWER, UNREADABLE

### Community 246 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **682 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+677 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1440 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **266 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Move` to `GameMode`, `GamePanels.kt`, `Components.kt`, `Piece`, `LabViewModel.kt`, `AppContainer.kt`, `Game`, `UciEngine`, `assertthat`, `Charts.kt`, `getvalue`, `Chessboard.kt`, `ChessForgeApp.kt`, `PracticeViewModelTest`, `LabActions`, `Chessboard`, `ChessboardTest.kt`, `GameUiState`, `GameViewModel`, `ScreensTest.kt`, `Expressions.kt`, `.runTest`, `.new`, `PlayWindowsTest.kt`, `SettingsScreen.kt`, `Line`, `CaptureScene.kt`, `ChessForgeTheme`, `CoachWriter`, `GameScreen`, `TiltedView`, `NotebookRepository`, `CoachTest`, `GameEntity.kt`, `BoardGeometry`, `GameFiles`, `GameRepository`, `Mood`, `GameSoundsTest.kt`, `AppTest.kt`, `NewGameScreen.kt`, `.ui`, `CoachPanel.kt`, `GameSession`, `.parse`, `RemindersInAppTest.kt`, `Reading.kt`, `LabUi`, `.read`, `LabViewModelTest`, `Remark`, `OpeningsViewModel.kt`, `PgnGame`, `Studied`, `BoardMarks`, `findTips`, `CastlingRights`, `Look`, `.import`, `Ambushes`, `SideChoice`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _682 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.03380539058931019 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GameMode`, `GamePanels.kt`, `Components.kt`, `Piece`, `LabViewModel.kt`, `AppContainer.kt`, `Game`, `UciEngine`, `assertthat`, `getvalue`, `Chessboard.kt`, `PracticeScreen.kt`, `ChessForgeApp.kt`, `PracticeViewModelTest`, `ProgressViewModel.kt`, `Cause`, `Chessboard`, `ChessboardTest.kt`, `GameUiState`, `Screens`, `ScreensTest.kt`, `GameRecord`, `.new`, `SettingsScreen.kt`, `Line`, `CaptureScene.kt`, `ChessForgeTheme`, `CoachWriter`, `StudyKind`, `CoachTest`, `GameEntity.kt`, `GameFiles`, `GameRepository`, `StyledCharacterTest`, `BoardInput`, `JournalRepository`, `CoachWriterTest`, `.parse`, `RetoldTest.kt`, `.parse`, `LabUi`, `TestGames`, `ReviewTest`, `LabWindowsTest`, `StockfishIntegrationTest`, `.game`, `PgnGame`, `findTips`, `.lapse`, `MoveTree`, `Twin`, `MoveReview`, `.write`, `CastlingRights`, `JournalEntry`, `TrapsTest`, `Ambushes`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **Should `GameMode` be split into smaller, more focused modules?**
  _Cohesion score 0.030508650160571842 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GameMode`, `GamePanels.kt`, `Components.kt`, `Piece`, `LabViewModel.kt`, `AppContainer.kt`, `Game`, `UciEngine`, `NoActions`, `assertthat`, `getvalue`, `Chessboard.kt`, `ReviewRepository`, `PracticeScreen.kt`, `ChessForgeApp.kt`, `PracticeViewModelTest`, `LabActions`, `Chessboard`, `StudyActions`, `ChessboardTest.kt`, `EndgameViewModel`, `GameUiState`, `GameViewModel`, `GameRecord`, `.new`, `Line`, `CaptureScene.kt`, `TwinRepository.kt`, `CoachWriter`, `StudyKind`, `NotebookRepository`, `GameEntity.kt`, `LabViewModel`, `.parseUci`, `GameFiles`, `AppTest.kt`, `BoardInput`, `EndgameActions`, `GameSession`, `Reading.kt`, `.parse`, `LabUi`, `Habits`, `LabWindowsTest`, `OpeningsViewModel.kt`, `.game`, `OwnMarks.kt`, `PgnGame`, `BoardMarks`, `PuzzleScore.kt`, `StudyWindowsTest.kt`, `findTips`, `.lapse`, `MoveTree`, `Twin`, `EndgameWindowsTest.kt`, `OpeningsActions`, `MoveReview`, `.write`, `passages`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06293706293706294 - nodes in this community are weakly interconnected._