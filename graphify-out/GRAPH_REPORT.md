# Graph Report - ChessForge (2026-12-28)

## Corpus Check
- 406 files · ~362,595 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 6840 nodes · 22315 edges · 410 communities (155 shown, 255 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1162 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ce532f1b`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- EngineLine
- Game
- GamePanels.kt
- Components.kt
- GameScreen.kt
- Chessboard.kt
- MoveReview
- NoActions
- AppTest
- ProgressViewModel.kt
- StudyViewModel.kt
- UciEngine
- Outcome
- Quiet
- AppContainer.kt
- Lesson
- assertthat
- Sound
- ChessForgeApp.kt
- Art
- JournalEntry
- getvalue
- ProgressActions
- PracticeViewModel
- Charts.kt
- Measure
- Trap
- ComputerLevel
- sounds.py
- ReviewRepository
- Expressions.kt
- Backups.kt
- StudyActions
- EndgameViewModel
- CoachWriter
- Panels.kt
- Square
- Cue
- WindowsTest
- ScreensTest.kt
- TiltedView
- planToday
- Chessboard
- PiecePainter.kt
- RecordViewModel.kt
- GameViewModel
- Strategy
- GameRecord
- SoundPlayer.kt
- Screens
- ReminderUi.kt
- AppTest.kt
- GameScreen
- GameEntity.kt
- Installer.kt
- BoardMarks
- SettingsScreen.kt
- Take
- PlayWindowsTest.kt
- TwinRepository.kt
- Piece
- GameSessionTest
- GameUiState
- .parse
- Release
- ChessForgeTheme
- Speech.kt
- GameSession
- Deed
- SoundsInAppTest.kt
- pieces.py
- Reading.kt
- CoachTest
- LookBack.kt
- UpdaterTest
- LabActions
- AcademyScreen.kt
- HootArtist
- ColorThemesTest
- StudyRepository
- Trait
- Rig
- Call
- Style
- CaptureScene.kt
- UpdatesTest.kt
- Cause
- Settings.kt
- .parse
- BoardInput
- NotebookRepository
- UpdateSettings
- PracticeViewModelTest
- EndgameActions
- RemindersInAppTest.kt
- BoardDrawing.kt
- .ui
- GameSoundsTest.kt
- GameActions
- CoachWriterTest
- Mood
- TimeControl
- .new
- UciEngineTest
- Judge
- RetoldTest.kt
- BoardTiltTest
- MainActivity.kt
- BuildHostEngine
- Step
- PracticeEntities.kt
- ReminderMode
- Storage
- TeachingRepository.kt
- PlayerModelTest
- ChessForgeApplication.kt
- Reminders.kt
- sample_people.py
- checks.yml
- steps
- MoveTree
- NewGameTest.kt
- ChessForgeDatabase.kt
- Level
- .parseUci
- .parse
- ReviewEntities.kt
- .read
- LabViewModelTest
- Updater
- .leave
- Phrasebook
- Count
- Appearance.kt
- knowledge.yml
- release.yml
- BoardStyle
- Updates.kt
- Benchmarks.kt
- UciMessage
- MoveSoundTest
- RemindersTest.kt
- Journey.kt
- StyledCharacterTest
- HootAliveTest.kt
- ReviewTest
- BoardColors
- SettingsRepository
- Habits
- SoundPlayerTest
- Updater.kt
- TipFinder
- .`a backup brings everything to another device`
- Reminders
- StudySoundsTest.kt
- TalkWriterTest
- .load
- Note
- TestGames
- .game
- TwinState
- .load
- Look
- RemindersTest
- README.md
- LapseFinder
- GameText.kt
- steps
- OwnMarks.kt
- BoardFactsTest
- TwinStorageTest
- Twin
- ProfileTest
- LabWindowsTest
- steps
- TiltedBoardTest
- VoiceTest
- Coaching
- OpeningsActions
- PuzzleScore.kt
- Question
- Haul
- .line
- PersistenceTest.kt
- EngineTransport.kt
- Leanings.kt
- ChessForge: assessment and plan
- LabScreen
- TaskText.kt
- tests
- .layout
- Portrait.kt
- findTips
- .lapse
- PgnGame
- .read
- .load
- OpeningsTest
- .game
- StorytellerTest
- .draw
- Milestone
- reactionTo
- .write
- MoveTreeTest
- PerftTest
- Look
- .traits
- Roadmap
- ColorTheme
- CapturePreviewTest
- .of
- WarmUpTest
- CaptureAnimation
- .import
- .tasks
- TrapsTest
- Studied
- Hinges.kt
- Character
- LabPanel
- TaskTextTest.kt
- EvidenceViewModel.kt
- ChessForge
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- .weights
- .game
- UpdateActions
- PrivacyTest.kt
- Kind
- Temper
- Goal
- Reason
- SideChoice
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
- `3. Technology and dependencies` --references--> `nextReminder()`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Reminder.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt
- `Prepared: language-model text` --references--> `Findings`  [INFERRED]
  docs/ASSESSMENT.md → ui/coach/src/main/kotlin/com/chessforge/coach/Storyteller.kt

## Import Cycles
- None detected.

## Communities (410 total, 255 thin omitted)

### Community 0 - "Move"
Cohesion: 0.02
Nodes (91): Alternative, Threat, captureBefore(), Witness, Phase, ENDGAME, MIDDLEGAME, OPENING (+83 more)

### Community 1 - "EngineLine"
Cohesion: 0.04
Nodes (40): Analyst, Key, Effort, LIVE, REVIEW, THREAT, WinChance, PonderTest (+32 more)

### Community 2 - "Game"
Cohesion: 0.05
Nodes (26): Coach, ComputerOpponent, Log, Hint, Talk, ComputerDecision, ClaimDraw, Play (+18 more)

### Community 4 - "Components.kt"
Cohesion: 0.05
Nodes (40): MistakesActions, Example, Palette(), PaletteTile(), item(), NotesScreen(), OpeningsScreen(), Page() (+32 more)

### Community 5 - "GameScreen.kt"
Cohesion: 0.06
Nodes (34): Company(), EditorScreen(), LabDialog, COMMENT, SAVE, buttons(), helpLabel(), marks() (+26 more)

### Community 6 - "Chessboard.kt"
Cohesion: 0.04
Nodes (12): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished(), AngleSlider(), CapturePreview() (+4 more)

### Community 7 - "MoveReview"
Cohesion: 0.06
Nodes (28): Advice, GameReview, Evaluated, MoveReview, Memory, Fresh, Teacher, Thought (+20 more)

### Community 10 - "ProgressViewModel.kt"
Cohesion: 0.05
Nodes (21): GameRepository, GameSummary, RepertoireLine, startLevel(), KeptLine, OpeningsUi, OpeningsViewModel, ImportState (+13 more)

### Community 11 - "StudyViewModel.kt"
Cohesion: 0.05
Nodes (55): Problems, Sight, Blind, Open, VisionTask, Try, accuracy(), calibration() (+47 more)

### Community 12 - "UciEngine"
Cohesion: 0.06
Nodes (23): BundledEngineTest, TeacherTest, Memory, ProcessLauncher, EngineSettings, UciEngine, StockfishIntegrationTest, main() (+15 more)

### Community 13 - "Outcome"
Cohesion: 0.06
Nodes (28): PracticeRepository, StudyStorageTest, Diary, Attempt, Exercise, Mastery, LEARNING, MASTERED (+20 more)

### Community 14 - "Quiet"
Cohesion: 0.06
Nodes (33): RecordActions, TrainActions, Found(), ImportScreen(), problem(), WhoAreYou(), Practice(), Reviewing() (+25 more)

### Community 15 - "AppContainer.kt"
Cohesion: 0.06
Nodes (17): NamedOpening, Continuation, NamedVariation, Variations, Famous, OwnOpenings, Tally, EngineUi (+9 more)

### Community 16 - "Lesson"
Cohesion: 0.07
Nodes (40): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+32 more)

### Community 17 - "assertthat"
Cohesion: 0.07
Nodes (6): Random, Fen, San, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`()

### Community 18 - "Sound"
Cohesion: 0.05
Nodes (42): clockSound(), Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+34 more)

### Community 19 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 20 - "Art"
Cohesion: 0.04
Nodes (55): Fallen(), GameOver(), Numbers(), resultArt(), SaidByHoot(), View, FRIENDS, OPPONENTS (+47 more)

### Community 21 - "JournalEntry"
Cohesion: 0.07
Nodes (17): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalDao (+9 more)

### Community 22 - "getvalue"
Cohesion: 0.09
Nodes (5): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest

### Community 23 - "ProgressActions"
Cohesion: 0.08
Nodes (26): EvidenceRoute, ProgressActions, Span, MONTH, WEEK, CharacterCard(), tasteNumbers(), Abilities() (+18 more)

### Community 24 - "PracticeViewModel"
Cohesion: 0.07
Nodes (20): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+12 more)

### Community 25 - "Charts.kt"
Cohesion: 0.06
Nodes (18): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+10 more)

### Community 26 - "Measure"
Cohesion: 0.07
Nodes (36): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+28 more)

### Community 27 - "Trap"
Cohesion: 0.08
Nodes (24): Warning, Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show (+16 more)

### Community 28 - "ComputerLevel"
Cohesion: 0.08
Nodes (22): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+14 more)

### Community 29 - "sounds.py"
Cohesion: 0.06
Nodes (35): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+27 more)

### Community 30 - "ReviewRepository"
Cohesion: 0.10
Nodes (7): ExampleRow, ReviewDao, decodeLines(), movesText(), ReviewRepository, toEntity(), JudgedMove

### Community 31 - "Expressions.kt"
Cohesion: 0.09
Nodes (12): hintActs(), isHeard(), opening(), overviewActs(), resultActs(), toOwnMove(), toTheirMove(), whileWaiting() (+4 more)

### Community 32 - "Backups.kt"
Cohesion: 0.06
Nodes (5): BackupException, Problem, NEWER, UNREADABLE, ReminderJob

### Community 33 - "StudyActions"
Cohesion: 0.09
Nodes (17): StudyActions, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished() (+9 more)

### Community 34 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 36 - "Panels.kt"
Cohesion: 0.09
Nodes (19): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+11 more)

### Community 37 - "Square"
Cohesion: 0.14
Nodes (32): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+24 more)

### Community 38 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 39 - "WindowsTest"
Cohesion: 0.08
Nodes (4): StudyWindowsTest, EndgameWindowsTest, Window, WindowsTest

### Community 40 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 41 - "TiltedView"
Cohesion: 0.12
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 42 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 43 - "Chessboard"
Cohesion: 0.10
Nodes (8): arrows(), rings(), BoardDiagram(), boardView(), Chessboard(), rememberTableArtist(), TableArtist, Standing

### Community 44 - "PiecePainter.kt"
Cohesion: 0.08
Nodes (12): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded(), CarvedPieces (+4 more)

### Community 45 - "RecordViewModel.kt"
Cohesion: 0.10
Nodes (9): Rating, depth(), diary(), Knowledge, MonthPoint, RecordUi, RecordViewModel, Everything (+1 more)

### Community 46 - "GameViewModel"
Cohesion: 0.08
Nodes (7): GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 47 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 48 - "GameRecord"
Cohesion: 0.17
Nodes (4): encodeLines(), readable(), ReviewStorageTest, GameRecord

### Community 49 - "SoundPlayer.kt"
Cohesion: 0.08
Nodes (3): isPhoneHushed(), BroadcastReceiver, SoundPlayer

### Community 50 - "Screens"
Cohesion: 0.12
Nodes (17): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+9 more)

### Community 51 - "ReminderUi.kt"
Cohesion: 0.11
Nodes (16): item(), Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice() (+8 more)

### Community 53 - "GameScreen"
Cohesion: 0.16
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 54 - "GameEntity.kt"
Cohesion: 0.08
Nodes (30): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+22 more)

### Community 55 - "Installer.kt"
Cohesion: 0.08
Nodes (14): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+6 more)

### Community 56 - "BoardMarks"
Cohesion: 0.12
Nodes (15): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark, TalkWriter (+7 more)

### Community 57 - "SettingsScreen.kt"
Cohesion: 0.19
Nodes (24): Settings, Angle(), BoardSection(), Captures(), Cell(), Choices(), CoachSection(), ForgetPlayer() (+16 more)

### Community 58 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 59 - "PlayWindowsTest.kt"
Cohesion: 0.14
Nodes (7): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 60 - "TwinRepository.kt"
Cohesion: 0.14
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 61 - "Piece"
Cohesion: 0.09
Nodes (21): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+13 more)

### Community 62 - "GameSessionTest"
Cohesion: 0.24
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 63 - "GameUiState"
Cohesion: 0.17
Nodes (27): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+19 more)

### Community 65 - "Release"
Cohesion: 0.13
Nodes (9): objects(), readReleases(), Release, textOrNull(), Version, Downloading, Failed, Ready (+1 more)

### Community 67 - "Speech.kt"
Cohesion: 0.11
Nodes (11): isTested(), rememberSpeech(), Speech, SpokenText(), Aside(), asideSize(), CoachCard(), hootSize() (+3 more)

### Community 68 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 69 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 71 - "pieces.py"
Cohesion: 0.13
Nodes (15): bishop(), box(), closed(), cut(), foot(), king(), knight(), lathe() (+7 more)

### Community 72 - "Reading.kt"
Cohesion: 0.13
Nodes (26): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+18 more)

### Community 73 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 74 - "LookBack.kt"
Cohesion: 0.14
Nodes (6): change(), GameDecisions, LookBack, Stretch, Verdict, LookBackTest

### Community 77 - "AcademyScreen.kt"
Cohesion: 0.17
Nodes (17): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), TwinCard() (+9 more)

### Community 78 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 81 - "StudyRepository"
Cohesion: 0.18
Nodes (4): LessonEntity, StudyDao, StudyRepository, TryEntity

### Community 82 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 84 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 85 - "Style"
Cohesion: 0.08
Nodes (25): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+17 more)

### Community 86 - "CaptureScene.kt"
Cohesion: 0.21
Nodes (12): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+4 more)

### Community 88 - "Cause"
Cohesion: 0.09
Nodes (21): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+13 more)

### Community 89 - "Settings.kt"
Cohesion: 0.08
Nodes (18): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+10 more)

### Community 90 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 92 - "NotebookRepository"
Cohesion: 0.19
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 93 - "UpdateSettings"
Cohesion: 0.13
Nodes (19): UpdateMode, AUTOMATIC, OFF, TELL, UpdateState, Checking, Installing, Arrival (+11 more)

### Community 95 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 97 - "BoardDrawing.kt"
Cohesion: 0.13
Nodes (12): checkGlow(), colorOf(), contrastTo(), coordinates(), ground(), outline(), piece(), squares() (+4 more)

### Community 98 - ".ui"
Cohesion: 0.31
Nodes (3): Seen, reactionTo(), ExpressionsTest

### Community 100 - "GameActions"
Cohesion: 0.18
Nodes (20): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), MoveCell(), MoveRow() (+12 more)

### Community 102 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 103 - "TimeControl"
Cohesion: 0.19
Nodes (13): NewTwoPlayerGameRoute, HomeActions, TimeControl, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+5 more)

### Community 104 - ".new"
Cohesion: 0.26
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 105 - "UciEngineTest"
Cohesion: 0.21
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 106 - "Judge"
Cohesion: 0.15
Nodes (3): EndgamesTest, Judge, RepertoireTest

### Community 107 - "RetoldTest.kt"
Cohesion: 0.16
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 108 - "BoardTiltTest"
Cohesion: 0.20
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 112 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 113 - "ReminderMode"
Cohesion: 0.16
Nodes (10): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+2 more)

### Community 114 - "Storage"
Cohesion: 0.14
Nodes (3): ChessForgeDatabase, Storage, StorageQueue

### Community 115 - "TeachingRepository.kt"
Cohesion: 0.19
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 117 - "ChessForgeApplication.kt"
Cohesion: 0.15
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 119 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 120 - "checks.yml"
Cohesion: 0.10
Nodes (20): concurrency, cancel-in-progress, group, defaults, run, jobs, map, name (+12 more)

### Community 121 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 122 - "MoveTree"
Cohesion: 0.15
Nodes (3): MoveTree, Branch, NotebookTest

### Community 123 - "NewGameTest.kt"
Cohesion: 0.18
Nodes (6): Experience, NEW, OFTEN, RULES, SOMETIMES, NewGameTest

### Community 125 - "Level"
Cohesion: 0.13
Nodes (10): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Norm (+2 more)

### Community 126 - ".parseUci"
Cohesion: 0.29
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 128 - "ReviewEntities.kt"
Cohesion: 0.21
Nodes (6): FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity

### Community 131 - "Updater"
Cohesion: 0.22
Nodes (3): Updater, Available, None

### Community 132 - ".leave"
Cohesion: 0.14
Nodes (3): EntryActions, JournalActions, EntryActions

### Community 133 - "Phrasebook"
Cohesion: 0.18
Nodes (4): Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 134 - "Count"
Cohesion: 0.24
Nodes (11): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+3 more)

### Community 135 - "Appearance.kt"
Cohesion: 0.13
Nodes (18): palette(), toBoardStyle(), toCaptureStyle(), toDetail(), toPieceSet(), CaptureStyle, ARROW, AUTOMATIC (+10 more)

### Community 136 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 137 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 139 - "Updates.kt"
Cohesion: 0.17
Nodes (3): Updates, Device, ReleaseFeed

### Community 141 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 143 - "RemindersTest.kt"
Cohesion: 0.12
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 144 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 148 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 149 - "SettingsRepository"
Cohesion: 0.18
Nodes (3): SettingsRepository, Keys, SettingsViewModel

### Community 150 - "Habits"
Cohesion: 0.16
Nodes (7): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 154 - ".`a backup brings everything to another device`"
Cohesion: 0.25
Nodes (3): BackupContents, BackupTest, Device

### Community 159 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 161 - ".game"
Cohesion: 0.26
Nodes (4): PgnProblem, PgnReader, Node, Reader

### Community 164 - "Look"
Cohesion: 0.13
Nodes (15): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+7 more)

### Community 166 - "README.md"
Cohesion: 0.20
Nodes (7): ChessForge, The knowledge base must always fit the code, Working here, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 167 - "LapseFinder"
Cohesion: 0.30
Nodes (3): findLapse(), Lapse, LapseFinder

### Community 168 - "GameText.kt"
Cohesion: 0.30
Nodes (12): drawOffer(), notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+4 more)

### Community 169 - "steps"
Cohesion: 0.18
Nodes (14): FOLDERS, TASK, steps, env, if, name, run, uses (+6 more)

### Community 173 - "Twin"
Cohesion: 0.32
Nodes (4): Lesson, ratingOf(), Choice, Twin

### Community 176 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 179 - "Coaching"
Cohesion: 0.21
Nodes (6): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF

### Community 181 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 182 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 183 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 185 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 186 - "EngineTransport.kt"
Cohesion: 0.27
Nodes (3): EngineLauncher, EngineTransport, ProcessTransport

### Community 187 - "Leanings.kt"
Cohesion: 0.41
Nodes (8): Evidence, leanings(), likeliest(), rootOf(), Slope, solve(), uncertainty(), learn()

### Community 188 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 189 - "LabScreen"
Cohesion: 0.21
Nodes (4): LabHeader(), LabMenu(), LabScreen(), title()

### Community 190 - "TaskText.kt"
Cohesion: 0.21
Nodes (9): blindWords(), hint(), pieces(), placeWords(), taskWords(), toMoveNotation(), MoveNotation, FIGURINES (+1 more)

### Community 191 - "tests"
Cohesion: 0.17
Nodes (12): folders, key, part, task, tests, include, fail-fast, matrix (+4 more)

### Community 203 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 210 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 211 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 215 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 219 - "Studied"
Cohesion: 0.39
Nodes (8): check(), main(), readSamples(), Sample, Score, score(), Studied, study()

### Community 222 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 223 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 225 - "EvidenceViewModel.kt"
Cohesion: 0.38
Nodes (4): Claim, Counted, Mistake, EvidenceViewModel

### Community 226 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 228 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 229 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 230 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 235 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 236 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 237 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 238 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 239 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

## Knowledge Gaps
- **682 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+677 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1441 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **255 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Move` to `EngineLine`, `Game`, `GamePanels.kt`, `GameScreen.kt`, `Chessboard.kt`, `MoveReview`, `AppTest`, `ProgressViewModel.kt`, `StudyViewModel.kt`, `UciEngine`, `AppContainer.kt`, `assertthat`, `ChessForgeApp.kt`, `getvalue`, `PracticeViewModel`, `Trap`, `Expressions.kt`, `Backups.kt`, `CoachWriter`, `Panels.kt`, `Square`, `ScreensTest.kt`, `TiltedView`, `Chessboard`, `AppTest.kt`, `GameScreen`, `GameEntity.kt`, `BoardMarks`, `SettingsScreen.kt`, `PlayWindowsTest.kt`, `Piece`, `GameSessionTest`, `GameUiState`, `ChessForgeTheme`, `GameSession`, `Reading.kt`, `CoachTest`, `LabActions`, `ChessboardTest.kt`, `CaptureScene.kt`, `.parse`, `NotebookRepository`, `PracticeViewModelTest`, `RemindersInAppTest.kt`, `BoardDrawing.kt`, `.ui`, `GameSoundsTest.kt`, `GameActions`, `.new`, `BuildHostEngine`, `Step`, `ChessForgeDatabase.kt`, `.read`, `LabViewModelTest`, `TipFinder`, `Look`, `LapseFinder`, `GameText.kt`, `PersistenceTest.kt`, `TaskText.kt`, `findTips`, `PgnGame`, `Look`, `.import`, `Studied`, `SideChoice`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _682 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.024336553748318453 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `EngineLine`, `Game`, `GamePanels.kt`, `GameScreen.kt`, `Chessboard.kt`, `MoveReview`, `ProgressViewModel.kt`, `StudyViewModel.kt`, `UciEngine`, `Outcome`, `AppContainer.kt`, `assertthat`, `ChessForgeApp.kt`, `JournalEntry`, `getvalue`, `PracticeViewModel`, `Trap`, `Backups.kt`, `CoachWriter`, `Panels.kt`, `Square`, `ScreensTest.kt`, `Chessboard`, `GameEntity.kt`, `SettingsScreen.kt`, `Piece`, `GameUiState`, `ChessForgeTheme`, `CoachTest`, `ChessboardTest.kt`, `CaptureScene.kt`, `.parse`, `BoardInput`, `CoachWriterTest`, `.new`, `Judge`, `RetoldTest.kt`, `Step`, `MoveTree`, `.parse`, `MoveSoundTest`, `StyledCharacterTest`, `ReviewTest`, `TipFinder`, `TestGames`, `.game`, `LapseFinder`, `Twin`, `TaskText.kt`, `findTips`, `.lapse`, `PgnGame`, `.write`, `TrapsTest`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.03773584905660377 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `EngineLine`, `Game`, `GamePanels.kt`, `GameScreen.kt`, `Chessboard.kt`, `MoveReview`, `NoActions`, `ProgressViewModel.kt`, `StudyViewModel.kt`, `UciEngine`, `AppContainer.kt`, `assertthat`, `ChessForgeApp.kt`, `getvalue`, `PracticeViewModel`, `Trap`, `Backups.kt`, `StudyActions`, `EndgameViewModel`, `CoachWriter`, `Panels.kt`, `Square`, `WindowsTest`, `Chessboard`, `GameViewModel`, `ReminderUi.kt`, `AppTest.kt`, `GameEntity.kt`, `BoardMarks`, `TwinRepository.kt`, `GameUiState`, `GameSession`, `Reading.kt`, `LabActions`, `ChessboardTest.kt`, `CaptureScene.kt`, `BoardInput`, `NotebookRepository`, `EndgameActions`, `.new`, `Judge`, `Step`, `MoveTree`, `.parseUci`, `.parse`, `Habits`, `TipFinder`, `.game`, `Look`, `OwnMarks.kt`, `Twin`, `OpeningsActions`, `PuzzleScore.kt`, `PersistenceTest.kt`, `TaskText.kt`, `findTips`, `.lapse`, `PgnGame`, `reactionTo`, `.write`, `MoveTreeTest`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.04582210242587601 - nodes in this community are weakly interconnected._