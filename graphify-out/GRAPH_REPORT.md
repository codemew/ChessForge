# Graph Report - ChessForge (2027-01-01)

## Corpus Check
- 428 files · ~380,042 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 113 file(s) not represented in the graph (top: .xml 95, .ttf 5, .tsv 4)

## Summary
- 7208 nodes · 23360 edges · 406 communities (161 shown, 245 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1218 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `5cd582e9`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- GamePanels.kt
- UciEngine
- EngineLine
- CoachWriter
- assertthat
- Components.kt
- CoachCard.kt
- Game
- GameActions
- Side
- AppContainer.kt
- SettingsScreen.kt
- ProgressScreen.kt
- Measure
- Style
- Trap
- Lesson
- ReviewRepository
- RecordViewModel.kt
- GameViewModel
- Chessboard.kt
- Outcome
- BoardDrawing.kt
- MainActivity.kt
- Deed
- AppTest
- sounds.py
- ChessForgeApp.kt
- getvalue
- Position
- Cause
- LabActions
- Art
- ChessboardTest.kt
- GameUiState
- Step
- PgnGame
- RetoldTest.kt
- TiltedView
- .ui
- pieces.py
- Cue
- AppTest.kt
- .new
- Square
- .parse
- UpdaterTest
- Chessboard
- StudyUi
- Updater
- PieceMaterial
- Benchmarks.kt
- GameRecord
- Trait
- ReminderUi.kt
- Expressions.kt
- Screens
- PlayWindowsTest.kt
- GameScreen
- OpeningsViewModel.kt
- StudyViewModel.kt
- ProgressActions
- .runTest
- Take
- Storage
- TwinRepository.kt
- Count
- Settings.kt
- Charts.kt
- SoundPlayer.kt
- planToday
- Installer.kt
- abs
- PositionTest
- .get
- ChessForge: assessment and plan
- Panels.kt
- CoachTest
- GameEntity.kt
- Call
- .parseUci
- Piece
- PieceShadows.kt
- Appearance.kt
- TrainScreen.kt
- SoundsInAppTest.kt
- ReminderMode
- TipFinder
- ReviewEntities.kt
- CaptureScene.kt
- Rig
- .load
- SoundPlayerTest.kt
- Reminders.kt
- BoardInput
- ReviewDao
- Mood
- EndgameViewModel.kt
- RemindersTest.kt
- UpdateUi.kt
- .format
- JournalRepository
- .game
- Endgame
- PracticeViewModelTest
- boards.py
- EndgameActions
- HomeScreen
- JournalEntry
- GameFiles.kt
- EnglishTest.kt
- Ground
- Strategy
- PracticeScreen
- Version
- CoachWriterTest
- Backups.kt
- Reading.kt
- Academy.kt
- PracticeEntities.kt
- BoardColors
- TalkTest.kt
- ScreensTest
- PlayerModelTest
- BuildHostEngine
- .parse
- HootArtist
- TimeControl
- Judge
- ChessForgeApplication.kt
- Throat.kt
- sample_people.py
- PhoneReader.kt
- TeachingRepository.kt
- StudyViewModelTest.kt
- checks.yml
- steps
- MistakesScreen
- RemindersInAppTest
- .read
- LabViewModelTest
- Aloud
- HootAliveTest.kt
- UciMessage
- EndgameViewModelTest
- knowledge.yml
- release.yml
- .play
- CaptureSceneTest
- WindowsTest
- ReminderJob.kt
- ReviewTest
- Habits
- StudySoundsTest.kt
- Note
- .of
- Updates.kt
- NewGameTest.kt
- .`a backup brings everything to another device`
- Measuring.kt
- StudyKind
- TwinCardTest.kt
- BoardSurfaceTest.kt
- .leave
- JournalTheme
- BoardPaletteTest.kt
- StyledCharacterTest
- steps
- Phrasebook
- ThroatTest
- UpdatesTest
- UpdateJob.kt
- TwinStorageTest
- Twin
- Company.kt
- Opponent
- steps
- ColorThemesTest
- VoiceTest
- OpeningsActions
- RecordActions
- PuzzleScore.kt
- Question
- findTips
- CarvedStyle
- Leanings.kt
- StudyWindowsTest.kt
- tests
- .layout
- Ambush
- DefaultLifecycleObserver
- .draw
- README.md
- .lapse
- .load
- OpeningsTest
- Portrait.kt
- Roadmap
- .reached
- EndgamesScreen
- TiltedBoardTest
- CastlingRights
- PerftTest
- VariationsTest
- gameTitle
- AmbushCardTest.kt
- AppColors
- CaptureAnimation
- The player model
- ThemeGalleryTest.kt
- ChessForge
- Hinges.kt
- .weights
- Character
- .game
- Throat
- TaskTextTest.kt
- material
- hooks/knowledge.sh
- Degree
- JournalThemesTest
- Mood.kt
- UpdateActions
- PrivacyTest.kt
- StudyViewModelTest
- Arrival
- Temper
- Question
- AmbushStage
- SideChoice
- LabDialog
- StudyState

## God Nodes (most connected - your core abstractions)
1. `Move` - 302 edges
2. `Position` - 283 edges
3. `Side` - 265 edges
4. `Square` - 188 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 94 edges
8. `Art` - 91 edges
9. `Sound` - 88 edges
10. `EngineLine` - 87 edges

## Surprising Connections (you probably didn't know these)
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Repeating the measurement` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `The idea` --references--> `readGame()`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/main/kotlin/com/chessforge/player/Reading.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt
- `Prepared: language-model text` --references--> `Findings`  [INFERRED]
  docs/ASSESSMENT.md → ui/coach/src/main/kotlin/com/chessforge/coach/Storyteller.kt

## Import Cycles
- None detected.

## Communities (406 total, 245 thin omitted)

### Community 0 - "Move"
Cohesion: 0.03
Nodes (44): IllegalMoveException, Move, MoveTree, Branch, NamedOpening, OpeningNames, positionKey(), Continuation (+36 more)

### Community 1 - "GamePanels.kt"
Cohesion: 0.07
Nodes (17): item(), Welcome(), LicencesScreen(), write(), BoardTouch, rememberCoachWriter(), Puns, ForgeBackground() (+9 more)

### Community 2 - "UciEngine"
Cohesion: 0.04
Nodes (27): TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine (+19 more)

### Community 3 - "EngineLine"
Cohesion: 0.04
Nodes (30): BundledEngineTest, captured(), PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine (+22 more)

### Community 4 - "CoachWriter"
Cohesion: 0.05
Nodes (22): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+14 more)

### Community 5 - "assertthat"
Cohesion: 0.04
Nodes (37): Random, Advice, Alternative, Threat, captureBefore(), Phase, ENDGAME, MIDDLEGAME (+29 more)

### Community 6 - "Components.kt"
Cohesion: 0.05
Nodes (47): TwinState, EditorScreen(), Found(), ImportScreen(), problem(), WhoAreYou(), Fallen(), GameOver() (+39 more)

### Community 7 - "CoachCard.kt"
Cohesion: 0.04
Nodes (40): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), Finished() (+32 more)

### Community 8 - "Game"
Cohesion: 0.05
Nodes (24): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Coach, ComputerOpponent (+16 more)

### Community 9 - "GameActions"
Cohesion: 0.03
Nodes (8): GameActions, BrowseControls(), MoveRow(), StepBack(), StepForward(), MovesSheet(), GameActions, NoActions

### Community 10 - "Side"
Cohesion: 0.05
Nodes (31): Side, BLACK, WHITE, JournalTest, NotebookTest, TeachingStorageTest, ComputerLevel, LEVEL_1 (+23 more)

### Community 11 - "AppContainer.kt"
Cohesion: 0.04
Nodes (19): GameRepository, played(), SettingsRepository, Keys, StorageQueue, LibraryState, Loading, Ready (+11 more)

### Community 12 - "SettingsScreen.kt"
Cohesion: 0.05
Nodes (64): Settings, Angle(), Boards(), BoardSection(), Captures(), Choices(), CoachSection(), ForgetPlayer() (+56 more)

### Community 13 - "ProgressScreen.kt"
Cohesion: 0.07
Nodes (54): Working here, Language, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), CharacterCard() (+46 more)

### Community 14 - "Measure"
Cohesion: 0.04
Nodes (51): Baseline, Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE (+43 more)

### Community 15 - "Style"
Cohesion: 0.06
Nodes (37): GameSummary, Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER (+29 more)

### Community 16 - "Trap"
Cohesion: 0.07
Nodes (32): Warning, Memory, Fresh, Teacher, Thought, BeenHere, LessonMove, LessonOver (+24 more)

### Community 17 - "Lesson"
Cohesion: 0.07
Nodes (40): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+32 more)

### Community 18 - "ReviewRepository"
Cohesion: 0.07
Nodes (27): PracticeRepository, Example, ReviewRepository, GameDecisions, Verdict, Exercise, Mastery, LEARNING (+19 more)

### Community 19 - "RecordViewModel.kt"
Cohesion: 0.07
Nodes (27): Rating, OpeningWords, change(), depth(), LookBack, Span, MONTH, WEEK (+19 more)

### Community 20 - "GameViewModel"
Cohesion: 0.05
Nodes (10): GameSession, GameStore, Turn, GameScreenState, Loading, Ready, Unavailable, GameViewModel (+2 more)

### Community 21 - "Chessboard.kt"
Cohesion: 0.04
Nodes (4): AngleSlider(), CapturePreview(), Shown, style()

### Community 22 - "Outcome"
Cohesion: 0.08
Nodes (16): LessonEntity, StudyDao, StudyRepository, TryEntity, StudyStorageTest, Outcome, ALONE, SHOWN (+8 more)

### Community 23 - "BoardDrawing.kt"
Cohesion: 0.06
Nodes (15): arrows(), checkGlow(), colorOf(), contrastTo(), coordinates(), ground(), outline(), piece() (+7 more)

### Community 24 - "MainActivity.kt"
Cohesion: 0.06
Nodes (10): DragAndDropTarget, MainActivity, SoundMode, ALL, GAME, OFF, BoardTilt, tiltedByTwoFingers() (+2 more)

### Community 25 - "Deed"
Cohesion: 0.05
Nodes (47): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+39 more)

### Community 27 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 28 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (26): AmbushesRoute, EndgamesRoute, EntryRoute, GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute, JournalRoute (+18 more)

### Community 29 - "getvalue"
Cohesion: 0.08
Nodes (5): GameDrop(), mayBeGames(), toIntent(), ChartsTest, CapturePreviewTest

### Community 30 - "Position"
Cohesion: 0.09
Nodes (8): Exchange, Position, Avoid, pressure(), Scene, lossMillis(), lossIn(), soundOf()

### Community 31 - "Cause"
Cohesion: 0.07
Nodes (21): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+13 more)

### Community 32 - "LabActions"
Cohesion: 0.06
Nodes (9): LabActions, LabHeader(), LabMenu(), LabScreen(), LabPanel, ENGINE, MOVES, OPENING (+1 more)

### Community 33 - "Art"
Cohesion: 0.04
Nodes (48): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+40 more)

### Community 35 - "GameUiState"
Cohesion: 0.11
Nodes (39): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+31 more)

### Community 36 - "Step"
Cohesion: 0.08
Nodes (23): Step, Ask, Place, Task, Touch, Made, Reach, Sight (+15 more)

### Community 37 - "PgnGame"
Cohesion: 0.09
Nodes (9): PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest, ImportTest, ImportState (+1 more)

### Community 38 - "RetoldTest.kt"
Cohesion: 0.08
Nodes (12): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+4 more)

### Community 39 - "TiltedView"
Cohesion: 0.10
Nodes (6): BoardGeometry, BoardView, FlatView, tallness(), TiltedView, boardView()

### Community 41 - "pieces.py"
Cohesion: 0.08
Nodes (23): bishop(), box(), closed(), cut(), encoded(), foot(), king(), knight() (+15 more)

### Community 42 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 44 - ".new"
Cohesion: 0.15
Nodes (13): beginning(), `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`() (+5 more)

### Community 45 - "Square"
Cohesion: 0.15
Nodes (32): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+24 more)

### Community 46 - ".parse"
Cohesion: 0.12
Nodes (4): BoardFactsTest, FenException, NotationTest, Entry

### Community 47 - "UpdaterTest"
Cohesion: 0.12
Nodes (3): UpdaterTest, FakeDevice, FakeInstaller

### Community 48 - "Chessboard"
Cohesion: 0.19
Nodes (4): BoardStyle, Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 49 - "StudyUi"
Cohesion: 0.08
Nodes (9): buttons(), helpLabel(), marks(), StudyActions, StudyHeader(), studyName(), StudyScreen(), StudyUi (+1 more)

### Community 50 - "Updater"
Cohesion: 0.12
Nodes (10): Release, ReleaseFeed, Surroundings, Updater, Available, Downloading, Failed, Installing (+2 more)

### Community 51 - "PieceMaterial"
Cohesion: 0.07
Nodes (31): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+23 more)

### Community 52 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 53 - "GameRecord"
Cohesion: 0.15
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 54 - "Trait"
Cohesion: 0.07
Nodes (25): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+17 more)

### Community 55 - "ReminderUi.kt"
Cohesion: 0.09
Nodes (9): Palette(), PaletteTile(), playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write(), MaterialSample() (+1 more)

### Community 58 - "Screens"
Cohesion: 0.12
Nodes (17): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+9 more)

### Community 59 - "PlayWindowsTest.kt"
Cohesion: 0.13
Nodes (7): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 60 - "GameScreen"
Cohesion: 0.17
Nodes (15): GameHeader(), GameMenu(), GameParts, GameScreen(), handleShortcut(), rememberResultShown(), settledOrientation(), chooseGameLayout() (+7 more)

### Community 61 - "OpeningsViewModel.kt"
Cohesion: 0.13
Nodes (8): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 62 - "StudyViewModel.kt"
Cohesion: 0.11
Nodes (13): Problems, Try, accuracy(), puzzleStrength(), puzzleTarget(), trainingLevel(), TrainingTest, begin() (+5 more)

### Community 63 - "ProgressActions"
Cohesion: 0.06
Nodes (10): EvidenceRoute, follow(), NewComputerGameRoute, ProgressActions, train(), Drill, ENDGAMES, OPENINGS (+2 more)

### Community 64 - ".runTest"
Cohesion: 0.25
Nodes (4): DrawOffer, GameSessionTest, Negotiator, SlowOpponent

### Community 65 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 66 - "Storage"
Cohesion: 0.10
Nodes (3): ChessForgeDatabase, GameDao, Storage

### Community 67 - "TwinRepository.kt"
Cohesion: 0.14
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 68 - "Count"
Cohesion: 0.15
Nodes (13): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+5 more)

### Community 69 - "Settings.kt"
Cohesion: 0.06
Nodes (23): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, HootStyle, EXCITED (+15 more)

### Community 70 - "Charts.kt"
Cohesion: 0.10
Nodes (14): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+6 more)

### Community 71 - "SoundPlayer.kt"
Cohesion: 0.11
Nodes (4): Mouth, isPhoneHushed(), BroadcastReceiver, SoundPlayer

### Community 72 - "planToday"
Cohesion: 0.13
Nodes (20): Done, drill(), Goal, Kind, LEARN, PLAY, PRACTISE, REVISE (+12 more)

### Community 73 - "Installer.kt"
Cohesion: 0.09
Nodes (13): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+5 more)

### Community 74 - "abs"
Cohesion: 0.08
Nodes (22): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+14 more)

### Community 76 - ".get"
Cohesion: 0.14
Nodes (7): CarvedPieces, CarvedSet, CarvedView, PieceDrawings, rememberCarvedPieces(), PieceContrastTest, Edge

### Community 77 - "ChessForge: assessment and plan"
Cohesion: 0.09
Nodes (15): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+7 more)

### Community 78 - "Panels.kt"
Cohesion: 0.14
Nodes (16): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+8 more)

### Community 79 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 80 - "GameEntity.kt"
Cohesion: 0.10
Nodes (25): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 81 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 82 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 83 - "Piece"
Cohesion: 0.10
Nodes (20): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+12 more)

### Community 84 - "PieceShadows.kt"
Cohesion: 0.12
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 85 - "Appearance.kt"
Cohesion: 0.09
Nodes (28): palette(), toBoardStyle(), toCaptureStyle(), toColorTheme(), toDetail(), toMaterial(), toPieceSet(), CaptureStyle (+20 more)

### Community 86 - "TrainScreen.kt"
Cohesion: 0.16
Nodes (9): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+1 more)

### Community 88 - "ReminderMode"
Cohesion: 0.12
Nodes (15): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+7 more)

### Community 89 - "TipFinder"
Cohesion: 0.16
Nodes (3): Witness, TipFinder, WarmUp

### Community 90 - "ReviewEntities.kt"
Cohesion: 0.14
Nodes (11): CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity, decodeLines() (+3 more)

### Community 91 - "CaptureScene.kt"
Cohesion: 0.20
Nodes (13): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+5 more)

### Community 98 - "Mood"
Cohesion: 0.07
Nodes (27): overviewActs(), resultActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 99 - "EndgameViewModel.kt"
Cohesion: 0.15
Nodes (12): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+4 more)

### Community 101 - "UpdateUi.kt"
Cohesion: 0.16
Nodes (10): UpdateState, Checking, permissionScreen(), reason(), Update(), UpdateActions, UpdateNotice(), UpdateActions (+2 more)

### Community 102 - ".format"
Cohesion: 0.15
Nodes (3): Pgn, MadeTest, TrapsTest

### Community 103 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 104 - ".game"
Cohesion: 0.27
Nodes (3): Seen, reactionTo(), ExpressionsTest

### Community 105 - "Endgame"
Cohesion: 0.10
Nodes (10): Endgame, Goal, DRAW, MATE, QUEEN, buttons(), cardContent(), EndgameScreen() (+2 more)

### Community 107 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 108 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 109 - "HomeScreen"
Cohesion: 0.18
Nodes (12): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+4 more)

### Community 110 - "JournalEntry"
Cohesion: 0.12
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 113 - "Ground"
Cohesion: 0.13
Nodes (14): findLapse(), Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE (+6 more)

### Community 114 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 115 - "PracticeScreen"
Cohesion: 0.14
Nodes (8): hintActs(), buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), NoPracticeActions

### Community 116 - "Version"
Cohesion: 0.15
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 118 - "Backups.kt"
Cohesion: 0.09
Nodes (5): BackupContents, BackupException, Problem, NEWER, UNREADABLE

### Community 119 - "Reading.kt"
Cohesion: 0.19
Nodes (20): WinChance, isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing() (+12 more)

### Community 120 - "Academy.kt"
Cohesion: 0.18
Nodes (15): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+7 more)

### Community 121 - "PracticeEntities.kt"
Cohesion: 0.17
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 122 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 124 - "ScreensTest"
Cohesion: 0.13
Nodes (5): ScreensTest, ThemeMode, DARK, LIGHT, SYSTEM

### Community 128 - "HootArtist"
Cohesion: 0.17
Nodes (3): scale(), HootArtist, Pose

### Community 129 - "TimeControl"
Cohesion: 0.16
Nodes (20): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS, ComputerStatus, FAILED, IDLE (+12 more)

### Community 130 - "Judge"
Cohesion: 0.16
Nodes (3): EndgamesTest, Judge, RepertoireTest

### Community 131 - "ChessForgeApplication.kt"
Cohesion: 0.14
Nodes (8): ChessForgeApplication, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner, UpdaterOwner

### Community 132 - "Throat.kt"
Cohesion: 0.23
Nodes (8): evened(), hooting(), Melody, periods(), Recording, say(), smoothed(), Reader

### Community 133 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 134 - "PhoneReader.kt"
Cohesion: 0.16
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 135 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 136 - "StudyViewModelTest.kt"
Cohesion: 0.32
Nodes (17): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+9 more)

### Community 137 - "checks.yml"
Cohesion: 0.10
Nodes (20): concurrency, cancel-in-progress, group, defaults, run, jobs, map, name (+12 more)

### Community 138 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 139 - "MistakesScreen"
Cohesion: 0.16
Nodes (5): PracticeRoute, MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 145 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 147 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 148 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 152 - "ReminderJob.kt"
Cohesion: 0.15
Nodes (3): ReminderJob, Loudspeaker, PhoneLoudspeaker

### Community 154 - "Habits"
Cohesion: 0.16
Nodes (7): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 156 - "Note"
Cohesion: 0.19
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 157 - ".of"
Cohesion: 0.20
Nodes (15): isOpenFile(), isPassedPawn(), MoveFact, ActivatesKing, Attacks, Castles, Develops, GivesCheck (+7 more)

### Community 161 - "Measuring.kt"
Cohesion: 0.27
Nodes (12): check(), decisions(), decode(), encode(), fit(), lapses(), main(), RatedGame (+4 more)

### Community 162 - "StudyKind"
Cohesion: 0.13
Nodes (15): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+7 more)

### Community 169 - "steps"
Cohesion: 0.18
Nodes (14): FOLDERS, TASK, steps, env, if, name, run, uses (+6 more)

### Community 170 - "Phrasebook"
Cohesion: 0.26
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 175 - "Twin"
Cohesion: 0.32
Nodes (4): Lesson, ratingOf(), Choice, Twin

### Community 176 - "Company.kt"
Cohesion: 0.31
Nodes (9): Company(), opening(), toOwnMove(), toTheirMove(), whileWaiting(), asideContent(), react(), Reaction (+1 more)

### Community 177 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 178 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 183 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 184 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 186 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 187 - "Leanings.kt"
Cohesion: 0.41
Nodes (8): Evidence, leanings(), likeliest(), rootOf(), Slope, solve(), uncertainty(), learn()

### Community 189 - "tests"
Cohesion: 0.17
Nodes (12): folders, key, part, task, tests, include, fail-fast, matrix (+4 more)

### Community 191 - "Ambush"
Cohesion: 0.25
Nodes (3): Ambush, Ambushes, Entry

### Community 194 - "README.md"
Cohesion: 0.27
Nodes (4): ChessForge, The knowledge base must always fit the code, Third-party notices, What Stockfish's licence means for ChessForge

### Community 199 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 201 - "EndgamesScreen"
Cohesion: 0.36
Nodes (7): AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage(), status()

### Community 206 - "gameTitle"
Cohesion: 0.36
Nodes (7): title(), draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished()

### Community 207 - "AmbushCardTest.kt"
Cohesion: 0.43
Nodes (3): Tip, Advise, AmbushCardTest

### Community 208 - "AppColors"
Cohesion: 0.25
Nodes (8): AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET, WALNUT

### Community 209 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 210 - "The player model"
Cohesion: 0.25
Nodes (8): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, What is counted, What is usual, What to keep in mind

### Community 212 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 215 - ".weights"
Cohesion: 0.48
Nodes (4): chances(), normalise(), Usual, The Twin as an opponent

### Community 216 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 218 - "Throat"
Cohesion: 0.29
Nodes (6): 3. Technology and dependencies, Throat, EXCITED, HOOTING, TINY, WOBBLY

### Community 220 - "material"
Cohesion: 0.43
Nodes (6): glass(), material(), between(), math_of(), node(), steps()

### Community 221 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 222 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 224 - "Mood.kt"
Cohesion: 0.60
Nodes (4): aim(), fading(), hop(), wave()

### Community 229 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 230 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 231 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 232 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 233 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 236 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

### Community 237 - "StudyState"
Cohesion: 0.67
Nodes (3): StudyState, Loading, Ready

## Knowledge Gaps
- **733 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+728 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1514 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **245 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `GamePanels.kt`, `UciEngine`, `EngineLine`, `CoachWriter`, `assertthat`, `Game`, `GameActions`, `Side`, `AppContainer.kt`, `Trap`, `ReviewRepository`, `GameViewModel`, `Chessboard.kt`, `Deed`, `ChessForgeApp.kt`, `getvalue`, `Position`, `LabActions`, `ChessboardTest.kt`, `GameUiState`, `Step`, `PgnGame`, `AppTest.kt`, `.new`, `Square`, `Chessboard`, `StudyUi`, `Screens`, `OpeningsViewModel.kt`, `StudyViewModel.kt`, `TwinRepository.kt`, `abs`, `Panels.kt`, `GameEntity.kt`, `.parseUci`, `TipFinder`, `CaptureScene.kt`, `Reminders.kt`, `BoardInput`, `EndgameViewModel.kt`, `.format`, `Endgame`, `EndgameActions`, `PracticeScreen`, `Reading.kt`, `Academy.kt`, `.parse`, `Judge`, `StudyViewModelTest.kt`, `.play`, `CaptureSceneTest`, `Habits`, `.of`, `Measuring.kt`, `Twin`, `OpeningsActions`, `PuzzleScore.kt`, `findTips`, `StudyWindowsTest.kt`, `Ambush`, `.lapse`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _733 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.03228732087792491 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `Move`, `GamePanels.kt`, `UciEngine`, `EngineLine`, `CoachWriter`, `assertthat`, `Components.kt`, `Game`, `AppContainer.kt`, `SettingsScreen.kt`, `Trap`, `ReviewRepository`, `GameViewModel`, `Chessboard.kt`, `BoardDrawing.kt`, `Deed`, `ChessForgeApp.kt`, `getvalue`, `Position`, `LabActions`, `ChessboardTest.kt`, `GameUiState`, `Step`, `PgnGame`, `TiltedView`, `.ui`, `AppTest.kt`, `.new`, `Square`, `.parse`, `Chessboard`, `ReminderUi.kt`, `ScreensTest.kt`, `Expressions.kt`, `PlayWindowsTest.kt`, `GameScreen`, `OpeningsViewModel.kt`, `StudyViewModel.kt`, `.runTest`, `Storage`, `abs`, `Panels.kt`, `CoachTest`, `GameEntity.kt`, `Piece`, `TipFinder`, `CaptureScene.kt`, `BoardInput`, `Mood`, `.game`, `Endgame`, `PracticeViewModelTest`, `GameFiles.kt`, `Ground`, `Reading.kt`, `Academy.kt`, `BuildHostEngine`, `TimeControl`, `.read`, `LabViewModelTest`, `Measuring.kt`, `findTips`, `Ambush`, `CastlingRights`, `.game`, `SideChoice`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07207695434223005 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `Move`, `GamePanels.kt`, `UciEngine`, `EngineLine`, `CoachWriter`, `assertthat`, `Components.kt`, `Game`, `Side`, `AppContainer.kt`, `SettingsScreen.kt`, `Style`, `Trap`, `ReviewRepository`, `Chessboard.kt`, `Outcome`, `Deed`, `ChessForgeApp.kt`, `getvalue`, `ChessboardTest.kt`, `GameUiState`, `Step`, `PgnGame`, `RetoldTest.kt`, `.ui`, `.new`, `Square`, `.parse`, `Chessboard`, `StudyUi`, `GameRecord`, `ScreensTest.kt`, `Screens`, `StudyViewModel.kt`, `Storage`, `abs`, `Panels.kt`, `CoachTest`, `GameEntity.kt`, `Piece`, `TipFinder`, `CaptureScene.kt`, `Reminders.kt`, `BoardInput`, `.format`, `JournalRepository`, `Endgame`, `JournalEntry`, `Ground`, `CoachWriterTest`, `Reading.kt`, `Academy.kt`, `Judge`, `StudyViewModelTest.kt`, `UciMessage`, `CaptureSceneTest`, `ReviewTest`, `.of`, `StyledCharacterTest`, `Twin`, `findTips`, `Ambush`, `.lapse`, `CastlingRights`, `VariationsTest`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `UciEngine` be split into smaller, more focused modules?**
  _Cohesion score 0.04440304300574445 - nodes in this community are weakly interconnected._