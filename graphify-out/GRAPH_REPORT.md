# Graph Report - ChessForge (2026-12-31)

## Corpus Check
- 428 files · ~379,425 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 112 file(s) not represented in the graph (top: .xml 94, .ttf 5, .tsv 4)

## Summary
- 7195 nodes · 23313 edges · 426 communities (172 shown, 254 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1218 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c812f523`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- GamePanels.kt
- EngineLine
- AppTest.kt
- AppContainer.kt
- assertthat
- AppTest
- ComputerLevel
- GameActions
- LabViewModel.kt
- Components.kt
- ProgressScreen.kt
- PracticeViewModelTest
- CoachCard.kt
- Trap
- Art
- UciEngine
- Chessboard.kt
- Game
- ChessForgeApp.kt
- Piece
- sounds.py
- WindowsTest
- ReviewDao
- JournalEntry
- SettingsScreen.kt
- Settings.kt
- PieceType
- Sound
- Coach
- Progress
- Cue
- EndgameViewModel
- ListRow
- pieces.py
- CoachWriter
- ChessForgeTheme
- BoardDrawing.kt
- GameSession
- Ability
- Try
- Screens
- PieceMaterial
- ReviewRepository
- Updater
- Expressions.kt
- Example
- Lesson
- RetoldTest.kt
- Measure
- Installer.kt
- GameSummary
- Storage
- GameUiState
- Line
- GameSessionTest
- Take
- planToday
- GameScreen
- Square
- .new
- EntryScreen
- .runTest
- Step
- .end
- Deed
- PositionTest
- StudyRepository
- .read
- GameEntity.kt
- Appearance.kt
- CoachTest
- RecordViewModel
- UpdaterTest
- TalkTest.kt
- .get
- .parseUci
- TiltedView
- HootArtist
- Trait
- LabActions
- StudyKind
- CaptureScene.kt
- Call
- NotebookRepository
- GameSoundsTest.kt
- SoundPlayer
- Mood
- Rig
- Charts.kt
- .parse
- BoardInput
- PracticeRepository
- .ui
- StudyActions
- boards.py
- ReminderUi.kt
- RemindersTest.kt
- ProgressActions
- Updates.kt
- Strategy
- Twin
- PlayerModel
- Version
- CoachWriterTest
- Cause
- MainActivity.kt
- SoundsInAppTest
- PlayerModelTest
- ReminderMode
- Level
- GameViewModel
- Reading.kt
- .parse
- BoardColors
- BoardTiltTest
- GameFiles.kt
- ScreensTest
- TeachingRepository.kt
- TaskText.kt
- Judge
- steps
- BoardMarks
- CoachWriter.kt
- BoardSurface.kt
- BuildHostEngine
- Reminders.kt
- PhoneReader.kt
- UpdateSettings
- steps
- SettingsRepository
- Leanings.kt
- .read
- LabViewModelTest
- checks.yml
- StudyWindowsTest.kt
- Count
- Composable
- knowledge.yml
- release.yml
- SoundPlayerTest
- RemindersInAppTest
- ReleaseFeed.kt
- Benchmarks.kt
- .play
- LevelTest.kt
- Span
- CaptureSceneTest
- Aloud
- Phrasebook
- Journey.kt
- Throat.kt
- sample_people.py
- BoardSurfaceTest.kt
- StyledCharacterTest
- .of
- ReviewTest
- Reminders
- StudySoundsTest.kt
- Challenge
- .describe
- Study.kt
- Measuring.kt
- solve
- Note
- TestGames
- Meaning
- SoundPlayer.kt
- Made
- TwinState
- .`a backup brings everything to another device`
- Studied
- Problem
- GameText.kt
- TalkWriterTest
- ColorTheme
- Reaction
- .parse
- .game
- Style
- ProfileTest
- OwnMarks.kt
- TiltedBoardTest
- ThroatTest
- .load
- GameDrop.kt
- README.md
- LapseFinder
- BoardFactsTest
- PgnGame
- TwinStorageTest
- EnginePanel
- Opponent
- steps
- ColorThemesTest
- VoiceTest
- OpeningsActions
- PuzzleScore.kt
- Question
- .load
- LabScreen
- NewGameTest
- .layout
- .draw
- findTips
- .lapse
- .read
- OpeningsTest
- ChessForge: assessment and plan
- .game
- BoardPaletteTest.kt
- HootAliveTest
- JournalTheme
- Portrait.kt
- PerftTest
- Experience
- Milestone
- Roadmap
- LibraryViewModel
- .write
- .traits
- The player model
- ProgressViewModel
- Quality
- WarmUpTest
- AppColors
- CaptureAnimation
- .import
- .tasks
- TrapsTest
- include
- ChessForge
- .deeds
- Character
- LabPanel
- passages
- TaskTextTest.kt
- material
- DragAndDropTarget
- hooks/knowledge.sh
- Kind
- ReminderTime
- .game
- UpdateActions
- DefaultLifecycleObserver
- PrivacyTest.kt
- Temper
- .note
- Goal
- Reason
- Question
- GameScreenState
- SideChoice
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 302 edges
2. `Position` - 283 edges
3. `Side` - 265 edges
4. `Square` - 188 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 93 edges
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

## Communities (426 total, 254 thin omitted)

### Community 0 - "Move"
Cohesion: 0.04
Nodes (44): Witness, captured(), Exchange, Structure, WarmUp, CastlingRights, IllegalMoveException, Move (+36 more)

### Community 1 - "GamePanels.kt"
Cohesion: 0.07
Nodes (19): item(), LicencesScreen(), buttons(), cardContent(), EndgameScreen(), goalText(), rememberCoachWriter(), forge() (+11 more)

### Community 2 - "EngineLine"
Cohesion: 0.04
Nodes (32): BundledEngineTest, WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine (+24 more)

### Community 4 - "AppContainer.kt"
Cohesion: 0.04
Nodes (24): Past, GameRepository, GameRecord, toRecord(), Endgame, Sight, Blind, Open (+16 more)

### Community 5 - "assertthat"
Cohesion: 0.04
Nodes (30): Random, Phase, ENDGAME, MIDDLEGAME, OPENING, TeacherTest, Fen, San (+22 more)

### Community 6 - "AppTest"
Cohesion: 0.06
Nodes (10): ChessForgeApplication, Languages, AppTest, TestApplication, EnglishTest, UpdatesTest, UpdatingApplication, firstDayOfWeek() (+2 more)

### Community 7 - "ComputerLevel"
Cohesion: 0.04
Nodes (41): Advice, Alternative, Threat, captureBefore(), Capture, Evaluated, MoveReview, BackupContents (+33 more)

### Community 8 - "GameActions"
Cohesion: 0.03
Nodes (11): GameActions, BrowseControls(), gameButtons(), MoveRow(), StepBack(), StepForward(), handleShortcut(), MovesSheet() (+3 more)

### Community 9 - "LabViewModel.kt"
Cohesion: 0.04
Nodes (24): MoveTree, Branch, RepertoireLine, NamedOpening, Continuation, OpeningWords, NamedVariation, Variations (+16 more)

### Community 10 - "Components.kt"
Cohesion: 0.05
Nodes (43): PgnProblem, EditorScreen(), Next(), reason(), Found(), ImportScreen(), problem(), WhoAreYou() (+35 more)

### Community 11 - "ProgressScreen.kt"
Cohesion: 0.07
Nodes (47): RecordActions, Rating, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+39 more)

### Community 12 - "PracticeViewModelTest"
Cohesion: 0.05
Nodes (23): hintActs(), buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen(), remark() (+15 more)

### Community 13 - "CoachCard.kt"
Cohesion: 0.04
Nodes (24): Company(), Confetti(), isCalm(), Paper, Stars(), isTested(), rememberSpeech(), Speech (+16 more)

### Community 14 - "Trap"
Cohesion: 0.06
Nodes (30): Warning, Memory, Fresh, Teacher, Thought, BeenHere, LessonMove, LessonOver (+22 more)

### Community 15 - "Art"
Cohesion: 0.03
Nodes (58): draggable(), GameCard(), LibraryScreen(), outcomeArt(), Fallen(), GameOver(), Numbers(), pun() (+50 more)

### Community 16 - "UciEngine"
Cohesion: 0.06
Nodes (17): EngineLauncher, EngineTransport, ProcessTransport, UciEngine, UciMessage, BestMove, Info, Name (+9 more)

### Community 17 - "Chessboard.kt"
Cohesion: 0.04
Nodes (7): AngleSlider(), CapturePreview(), Shown, BoardTouch, Gaze, Hoot(), towards()

### Community 18 - "Game"
Cohesion: 0.07
Nodes (20): ComputerOpponent, ComputerDecision, ClaimDraw, Play, Resign, ComputerOpponent, StockfishOpponent, Game (+12 more)

### Community 19 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 20 - "Piece"
Cohesion: 0.07
Nodes (30): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+22 more)

### Community 21 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 22 - "WindowsTest"
Cohesion: 0.06
Nodes (6): EndgameActions, EndgameActions, EndgameWindowsTest, NoActions, Window, WindowsTest

### Community 23 - "ReviewDao"
Cohesion: 0.09
Nodes (9): ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+1 more)

### Community 24 - "JournalEntry"
Cohesion: 0.09
Nodes (16): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalDao (+8 more)

### Community 25 - "SettingsScreen.kt"
Cohesion: 0.11
Nodes (24): Settings, Angle(), Boards(), BoardSection(), Captures(), Choices(), CoachSection(), ForgetPlayer() (+16 more)

### Community 26 - "Settings.kt"
Cohesion: 0.04
Nodes (39): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+31 more)

### Community 27 - "PieceType"
Cohesion: 0.07
Nodes (21): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+13 more)

### Community 28 - "Sound"
Cohesion: 0.05
Nodes (37): clockSound(), CapturePreviewTest, Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE (+29 more)

### Community 29 - "Coach"
Cohesion: 0.09
Nodes (11): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Coach, Log (+3 more)

### Community 30 - "Progress"
Cohesion: 0.10
Nodes (15): Attempt, Exercise, Mastery, LEARNING, MASTERED, NEW, RELIABLE, Progress (+7 more)

### Community 31 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 32 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 33 - "ListRow"
Cohesion: 0.09
Nodes (18): TrainActions, Working here, Language, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire() (+10 more)

### Community 34 - "pieces.py"
Cohesion: 0.08
Nodes (23): bishop(), box(), closed(), cut(), encoded(), foot(), king(), knight() (+15 more)

### Community 36 - "ChessForgeTheme"
Cohesion: 0.15
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 37 - "BoardDrawing.kt"
Cohesion: 0.08
Nodes (10): checkGlow(), colorOf(), contrastTo(), coordinates(), ground(), outline(), piece(), squares() (+2 more)

### Community 38 - "GameSession"
Cohesion: 0.09
Nodes (8): ComputerStatus, FAILED, IDLE, THINKING, GameSession, GameStore, SessionState, Turn

### Community 39 - "Ability"
Cohesion: 0.10
Nodes (27): Ability, CALCULATION, DECISIONS, DEFENCE, ENDGAMES, OPENINGS, PATTERNS, PAWNS (+19 more)

### Community 40 - "Try"
Cohesion: 0.10
Nodes (24): depth(), Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY, GUESSING (+16 more)

### Community 41 - "Screens"
Cohesion: 0.12
Nodes (15): AppContainer, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+7 more)

### Community 42 - "PieceMaterial"
Cohesion: 0.07
Nodes (31): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+23 more)

### Community 43 - "ReviewRepository"
Cohesion: 0.11
Nodes (14): GameReview, decodeLines(), encodeLines(), movesText(), readable(), ReviewRepository, GameDecisions, Verdict (+6 more)

### Community 44 - "Updater"
Cohesion: 0.12
Nodes (9): Release, ReleaseFeed, Updater, Available, Downloading, Failed, Installing, None (+1 more)

### Community 46 - "Example"
Cohesion: 0.10
Nodes (13): GameRoute, MistakesActions, Example, EvidenceScreen(), ExampleCard(), Pattern(), Claim, Counted (+5 more)

### Community 47 - "Lesson"
Cohesion: 0.11
Nodes (15): AcademyActions, Academy, Course, Lesson, NextLesson, CatchUp, Continue, Helps (+7 more)

### Community 48 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 49 - "Measure"
Cohesion: 0.06
Nodes (33): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+25 more)

### Community 50 - "Installer.kt"
Cohesion: 0.08
Nodes (14): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+6 more)

### Community 51 - "GameSummary"
Cohesion: 0.13
Nodes (18): NewTwoPlayerGameRoute, HomeActions, GameSummary, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+10 more)

### Community 52 - "Storage"
Cohesion: 0.09
Nodes (4): ChessForgeDatabase, GameDao, Storage, StorageQueue

### Community 53 - "GameUiState"
Cohesion: 0.15
Nodes (28): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+20 more)

### Community 54 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 55 - "GameSessionTest"
Cohesion: 0.23
Nodes (4): DrawOffer, GameSessionTest, Negotiator, SlowOpponent

### Community 56 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 57 - "planToday"
Cohesion: 0.13
Nodes (19): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+11 more)

### Community 58 - "GameScreen"
Cohesion: 0.18
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 59 - "Square"
Cohesion: 0.15
Nodes (5): Tip, TipFinder, Advise, Square, BoardGeometry

### Community 60 - ".new"
Cohesion: 0.17
Nodes (11): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`() (+3 more)

### Community 61 - "EntryScreen"
Cohesion: 0.11
Nodes (9): EntryActions, JournalActions, EntryActions, EntryCard(), EntryScreen(), JournalActions, JournalScreen(), Page() (+1 more)

### Community 63 - "Step"
Cohesion: 0.13
Nodes (20): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Step, Find (+12 more)

### Community 64 - ".end"
Cohesion: 0.14
Nodes (7): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 65 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 67 - "StudyRepository"
Cohesion: 0.15
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 68 - ".read"
Cohesion: 0.12
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 69 - "GameEntity.kt"
Cohesion: 0.10
Nodes (26): beginning(), GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord() (+18 more)

### Community 70 - "Appearance.kt"
Cohesion: 0.08
Nodes (30): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, taskWords(), palette() (+22 more)

### Community 71 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 72 - "RecordViewModel"
Cohesion: 0.11
Nodes (4): diary(), RecordViewModel, Everything, RecordTest

### Community 75 - ".get"
Cohesion: 0.16
Nodes (6): CarvedPieces, CarvedSet, CarvedView, rememberCarvedPieces(), PieceContrastTest, Edge

### Community 76 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 77 - "TiltedView"
Cohesion: 0.16
Nodes (4): BoardView, FlatView, tallness(), TiltedView

### Community 78 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 79 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 81 - "StudyKind"
Cohesion: 0.10
Nodes (25): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), StudyKind, BLINDFOLD (+17 more)

### Community 82 - "CaptureScene.kt"
Cohesion: 0.20
Nodes (13): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+5 more)

### Community 83 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 84 - "NotebookRepository"
Cohesion: 0.18
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 86 - "SoundPlayer"
Cohesion: 0.13
Nodes (9): 3. Technology and dependencies, SoundPlayer, Press, Sounds, Throat, EXCITED, HOOTING, TINY (+1 more)

### Community 87 - "Mood"
Cohesion: 0.07
Nodes (27): overviewActs(), resultActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 89 - "Charts.kt"
Cohesion: 0.12
Nodes (9): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+1 more)

### Community 90 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 92 - "PracticeRepository"
Cohesion: 0.17
Nodes (5): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity, PracticeRepository

### Community 95 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 96 - "ReminderUi.kt"
Cohesion: 0.11
Nodes (4): rememberAsking(), ReminderQuestion(), ReminderSettings(), write()

### Community 98 - "ProgressActions"
Cohesion: 0.08
Nodes (3): EvidenceRoute, PracticeRoute, ProgressActions

### Community 99 - "Updates.kt"
Cohesion: 0.13
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 100 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 101 - "Twin"
Cohesion: 0.15
Nodes (9): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Choice (+1 more)

### Community 102 - "PlayerModel"
Cohesion: 0.20
Nodes (8): Baseline, Habit, PlayerModel, Skill, Trend, BETTER, WORSE, Weakness

### Community 103 - "Version"
Cohesion: 0.15
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 105 - "Cause"
Cohesion: 0.10
Nodes (21): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+13 more)

### Community 109 - "ReminderMode"
Cohesion: 0.15
Nodes (10): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+2 more)

### Community 110 - "Level"
Cohesion: 0.11
Nodes (10): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Norm (+2 more)

### Community 112 - "Reading.kt"
Cohesion: 0.18
Nodes (19): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isEvenTrade() (+11 more)

### Community 114 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 115 - "BoardTiltTest"
Cohesion: 0.20
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 117 - "ScreensTest"
Cohesion: 0.13
Nodes (5): ScreensTest, ThemeMode, DARK, LIGHT, SYSTEM

### Community 118 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 119 - "TaskText.kt"
Cohesion: 0.10
Nodes (21): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+13 more)

### Community 120 - "Judge"
Cohesion: 0.16
Nodes (3): EndgamesTest, Judge, RepertoireTest

### Community 121 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 122 - "BoardMarks"
Cohesion: 0.23
Nodes (4): BoardMarks, Remark, Puns, TalkWriter

### Community 123 - "CoachWriter.kt"
Cohesion: 0.09
Nodes (12): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING, Mark (+4 more)

### Community 124 - "BoardSurface.kt"
Cohesion: 0.17
Nodes (4): BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 127 - "PhoneReader.kt"
Cohesion: 0.16
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 128 - "UpdateSettings"
Cohesion: 0.18
Nodes (14): UpdateState, Checking, Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED, permissionScreen(), reason() (+6 more)

### Community 129 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 130 - "SettingsRepository"
Cohesion: 0.15
Nodes (4): SettingsRepository, Keys, SettingsViewModel, TrainViewModel

### Community 131 - "Leanings.kt"
Cohesion: 0.24
Nodes (13): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+5 more)

### Community 134 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 136 - "Count"
Cohesion: 0.24
Nodes (11): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+3 more)

### Community 137 - "Composable"
Cohesion: 0.20
Nodes (12): Captured(), ClockFace(), clockText(), FriendCard(), MoveCell(), Moves(), PlayerName(), PlayerRow() (+4 more)

### Community 138 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 139 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 142 - "ReleaseFeed.kt"
Cohesion: 0.13
Nodes (3): Loudspeaker, PhoneLoudspeaker, Mouth

### Community 145 - "LevelTest.kt"
Cohesion: 0.18
Nodes (3): suggestLevel(), Played, LevelTest

### Community 146 - "Span"
Cohesion: 0.27
Nodes (4): Span, MONTH, WEEK, LookBackTest

### Community 149 - "Phrasebook"
Cohesion: 0.21
Nodes (4): Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 150 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 151 - "Throat.kt"
Cohesion: 0.32
Nodes (7): evened(), hooting(), Melody, periods(), Recording, say(), smoothed()

### Community 152 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 155 - ".of"
Cohesion: 0.20
Nodes (15): isOpenFile(), isPassedPawn(), MoveFact, ActivatesKing, Attacks, Castles, Develops, GivesCheck (+7 more)

### Community 157 - "Reminders"
Cohesion: 0.22
Nodes (3): played(), Reminders, playTune()

### Community 159 - "Challenge"
Cohesion: 0.35
Nodes (4): beatenStyles(), Challenge, nextChallenge(), ChallengeTest

### Community 160 - ".describe"
Cohesion: 0.23
Nodes (4): change(), Diary, LookBack, Stretch

### Community 161 - "Study.kt"
Cohesion: 0.26
Nodes (5): afterExamination(), afterLesson(), nextLesson(), overall(), StudyTest

### Community 162 - "Measuring.kt"
Cohesion: 0.27
Nodes (13): check(), decisions(), decode(), encode(), fit(), lapses(), main(), RatedGame (+5 more)

### Community 163 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 164 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 166 - "Meaning"
Cohesion: 0.21
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 171 - "Studied"
Cohesion: 0.25
Nodes (9): dueLessons(), Studied, AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage() (+1 more)

### Community 172 - "Problem"
Cohesion: 0.16
Nodes (6): Answer, Right, Solved, Wrong, Problem, Problems

### Community 173 - "GameText.kt"
Cohesion: 0.30
Nodes (13): drawOffer(), notice(), coachingText(), gameKind(), gameTitle(), levelDescription(), moveNumber(), outcomeText() (+5 more)

### Community 175 - "ColorTheme"
Cohesion: 0.16
Nodes (12): toColorTheme(), colors(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+4 more)

### Community 176 - "Reaction"
Cohesion: 0.31
Nodes (12): material(), opening(), toOwnMove(), toTheirMove(), whileWaiting(), isThirdInARow(), milestoneAt(), minors() (+4 more)

### Community 178 - ".game"
Cohesion: 0.26
Nodes (3): PgnReader, Node, Reader

### Community 179 - "Style"
Cohesion: 0.14
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 185 - "GameDrop.kt"
Cohesion: 0.21
Nodes (3): GameDrop(), mayBeGames(), toIntent()

### Community 186 - "README.md"
Cohesion: 0.22
Nodes (6): ChessForge, The knowledge base must always fit the code, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 187 - "LapseFinder"
Cohesion: 0.32
Nodes (3): findLapse(), Lapse, LapseFinder

### Community 189 - "PgnGame"
Cohesion: 0.28
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 191 - "EnginePanel"
Cohesion: 0.32
Nodes (9): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+1 more)

### Community 192 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 193 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 197 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 198 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 200 - "LabScreen"
Cohesion: 0.21
Nodes (4): LabHeader(), LabMenu(), LabScreen(), title()

### Community 208 - "ChessForge: assessment and plan"
Cohesion: 0.18
Nodes (11): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+3 more)

### Community 215 - "Experience"
Cohesion: 0.20
Nodes (7): Experience, NEW, OFTEN, RULES, SOMETIMES, NewGameState, NewGameViewModel

### Community 216 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 217 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 218 - "LibraryViewModel"
Cohesion: 0.27
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 221 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 223 - "Quality"
Cohesion: 0.25
Nodes (6): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE

### Community 225 - "AppColors"
Cohesion: 0.25
Nodes (8): AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET, WALNUT

### Community 226 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 230 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 231 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 234 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 235 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 236 - "passages"
Cohesion: 0.33
Nodes (7): Origin, ENGINE, GAME, OWN, Passage, passages(), Token

### Community 238 - "material"
Cohesion: 0.43
Nodes (6): glass(), material(), between(), math_of(), node(), steps()

### Community 240 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 241 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, LEARN, PLAY, PRACTISE, REVISE, SOLVE

### Community 242 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 248 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 250 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 251 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 252 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 253 - "GameScreenState"
Cohesion: 0.50
Nodes (4): GameScreenState, Loading, Ready, Unavailable

### Community 254 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 255 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **735 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+730 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1512 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **254 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `GamePanels.kt`, `EngineLine`, `AppTest.kt`, `AppContainer.kt`, `assertthat`, `ComputerLevel`, `GameActions`, `LabViewModel.kt`, `PracticeViewModelTest`, `Trap`, `Chessboard.kt`, `Game`, `ChessForgeApp.kt`, `Piece`, `WindowsTest`, `PieceType`, `Coach`, `EndgameViewModel`, `CoachWriter`, `GameSession`, `ReviewRepository`, `GameUiState`, `Line`, `Square`, `.new`, `Step`, `GameEntity.kt`, `.parseUci`, `StudyKind`, `CaptureScene.kt`, `NotebookRepository`, `BoardInput`, `StudyActions`, `Twin`, `GameViewModel`, `Reading.kt`, `.parse`, `TaskText.kt`, `Judge`, `BoardMarks`, `CoachWriter.kt`, `StudyWindowsTest.kt`, `Composable`, `.play`, `CaptureSceneTest`, `.of`, `Measuring.kt`, `Made`, `Problem`, `.parse`, `.game`, `OwnMarks.kt`, `PgnGame`, `EnginePanel`, `OpeningsActions`, `PuzzleScore.kt`, `findTips`, `.lapse`, `.write`, `passages`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _735 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.03740492170022371 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Move` to `GamePanels.kt`, `EngineLine`, `AppTest.kt`, `AppContainer.kt`, `assertthat`, `ComputerLevel`, `LabViewModel.kt`, `PracticeViewModelTest`, `Trap`, `Art`, `Chessboard.kt`, `Game`, `ChessForgeApp.kt`, `Piece`, `SettingsScreen.kt`, `PieceType`, `Coach`, `CoachWriter`, `ChessForgeTheme`, `BoardDrawing.kt`, `GameSession`, `Expressions.kt`, `Storage`, `GameUiState`, `Line`, `GameSessionTest`, `GameScreen`, `Square`, `.new`, `Step`, `GameEntity.kt`, `CoachTest`, `TiltedView`, `CaptureScene.kt`, `NotebookRepository`, `GameSoundsTest.kt`, `Mood`, `.parse`, `.ui`, `Reading.kt`, `TaskText.kt`, `BoardMarks`, `CoachWriter.kt`, `.read`, `LabViewModelTest`, `Composable`, `.of`, `Measuring.kt`, `Made`, `Problem`, `GameText.kt`, `Reaction`, `LapseFinder`, `PgnGame`, `findTips`, `Quality`, `.import`, `SideChoice`, `.keep`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07019771449301651 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GamePanels.kt`, `EngineLine`, `AppTest.kt`, `AppContainer.kt`, `assertthat`, `ComputerLevel`, `LabViewModel.kt`, `Components.kt`, `PracticeViewModelTest`, `Trap`, `UciEngine`, `Chessboard.kt`, `Game`, `ChessForgeApp.kt`, `Piece`, `JournalEntry`, `SettingsScreen.kt`, `Coach`, `Progress`, `CoachWriter`, `ChessForgeTheme`, `RetoldTest.kt`, `GameSummary`, `GameUiState`, `Line`, `Square`, `.new`, `Step`, `GameEntity.kt`, `CoachTest`, `StudyKind`, `CaptureScene.kt`, `.parse`, `BoardInput`, `Twin`, `CoachWriterTest`, `.parse`, `TaskText.kt`, `Judge`, `CoachWriter.kt`, `Composable`, `CaptureSceneTest`, `StyledCharacterTest`, `.of`, `ReviewTest`, `TestGames`, `Made`, `Problem`, `Reaction`, `.game`, `LapseFinder`, `PgnGame`, `EnginePanel`, `findTips`, `.lapse`, `PerftTest`, `.write`, `TrapsTest`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.03943355119825708 - nodes in this community are weakly interconnected._