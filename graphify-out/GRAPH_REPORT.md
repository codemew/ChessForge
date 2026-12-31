# Graph Report - ChessForge (2026-12-31)

## Corpus Check
- 428 files · ~379,701 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 112 file(s) not represented in the graph (top: .xml 94, .ttf 5, .tsv 4)

## Summary
- 7205 nodes · 23331 edges · 432 communities (174 shown, 258 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1218 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `20b37788`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- SearchRequest
- AppContainer.kt
- Game
- Move
- EngineLine
- Side
- GameActions
- Components.kt
- LabViewModel.kt
- getvalue
- PracticeViewModelTest
- Sound
- Quiet
- Chessboard.kt
- Art
- Step
- CoachCard.kt
- BoardDrawing.kt
- ChessForgeApp.kt
- GameViewModel
- sounds.py
- AppTest
- LabActions
- Ability
- PgnGame
- Progress
- EndgameViewModel
- Storage
- Cue
- SettingsScreen.kt
- Scene
- ReviewDao
- .leave
- ScreensTest.kt
- pieces.py
- PieceType
- OpeningGuide
- Screens
- JournalEntry
- TiltedView
- CoachWriter
- Square
- planToday
- GameRecord
- Measure
- .describe
- Lesson
- Expressions.kt
- PlayWindowsTest.kt
- ReviewRepository
- ProgressActions
- BackupFiles.kt
- HomeScreen
- .runTest
- RecordViewModel
- Take
- Strategy
- Piece
- StudyRepository
- TrainScreen.kt
- Updater
- GameFiles.kt
- Reminders.kt
- .new
- SettingsRepository
- Installer.kt
- UpdaterTest
- PiecePainter.kt
- Deed
- PositionTest
- CoachTest
- TimeControl
- GameUiState
- CaptureScene.kt
- Call
- SoundsInAppTest.kt
- Analyst
- .parseUci
- Twin
- PieceShadows.kt
- ChessboardTest
- EnglishTest.kt
- JournalRepository
- Outcome
- TwinRepository
- Trait
- BoardStyle.kt
- Rig
- AppTest.kt
- SoundPlayerTest.kt
- BoardInput
- UpdateSettings
- Style
- Try
- Mood
- Release
- UpdatesTest.kt
- RemindersTest.kt
- GameSoundsTest.kt
- StudyActions
- boards.py
- Updates.kt
- .`a backup brings everything to another device`
- LibraryScreen.kt
- PlayerModel
- CoachWriterTest
- EndgameActions
- Cause
- MainActivity.kt
- Throat.kt
- RetoldTest.kt
- Charts.kt
- Phase
- .parse
- BoardColors
- .ui
- CoachPanel.kt
- BoardTiltTest
- GameDrop.kt
- TalkTest.kt
- Chessboard
- TeachingRepository.kt
- UciEngineTest
- HootArtist
- steps
- ProgressActions
- ChessForgeApplication.kt
- RemindersInAppTest.kt
- Settings.kt
- BuildHostEngine
- Reading.kt
- PlayerModelTest
- SoundPlayer
- MistakesScreen
- BoardSurface.kt
- GameScreen
- steps
- .parse
- LabWindowsTest
- Study.kt
- .read
- LabViewModelTest
- checks.yml
- Phrasebook
- PhoneReader.kt
- Count
- CoachWriter.kt
- knowledge.yml
- release.yml
- NewGameTest.kt
- Benchmarks.kt
- HootAliveTest.kt
- NotebookRepository.kt
- UciMessage
- CaptureSceneTest
- MoveSoundTest
- Remark
- Aloud
- WindowsTest
- .of
- Journey.kt
- sample_people.py
- BoardSurfaceTest.kt
- StyledCharacterTest
- ReviewTest
- LevelTest.kt
- Appearance.kt
- StudySoundsTest.kt
- Meaning
- TwinState
- StockfishIntegrationTest
- Challenge
- solve
- TalkWriterTest
- SoundPlayer.kt
- .load
- Look
- StudyUi
- UpdateJob.kt
- Reaction
- BoardFactsTest
- .parse
- Reminders
- StudyWindowsTest.kt
- Look.kt
- NewGameViewModel.kt
- StudyKind
- OwnMarks.kt
- ThroatTest
- README.md
- LapseFinder
- TwinStorageTest
- Made
- Studied
- ProfileTest
- EndgameWindowsTest.kt
- steps
- ColorThemesTest
- VoiceTest
- PuzzleScore.kt
- Question
- CarvedStyle
- EngineTransport.kt
- reactionTo
- PieceMaterial
- .layout
- .draw
- .lapse
- OpeningsTest
- ChessForge: assessment and plan
- GameText.kt
- .game
- BoardPaletteTest.kt
- StorytellerTest
- Portrait.kt
- GameLayout
- PieceContrastTest.kt
- StrategyTest
- PerftTest
- .load
- Milestone
- Roadmap
- LibraryViewModel
- Loudspeaker.kt
- .tasks
- .traits
- The player model
- ColorTheme
- .of
- WarmUpTest
- CaptureAnimation
- TrapsTest
- include
- ChessForge
- CaptureStyle
- HootStyle
- Character
- LabPanel
- passages
- TaskTextTest.kt
- sin
- material
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- ReminderTime
- .game
- UpdateActions
- PrivacyTest.kt
- PieceStyle
- Temper
- TalkingPace
- Goal
- Reason
- Question
- AmbushStage
- SideChoice
- MeasureText.kt
- Reader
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

## Communities (432 total, 258 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.06
Nodes (20): LabScreen(), LicencesScreen(), buttons(), cardContent(), EndgameScreen(), goalText(), write(), rememberCoachWriter() (+12 more)

### Community 1 - "SearchRequest"
Cohesion: 0.03
Nodes (48): BundledEngineTest, WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineStrength (+40 more)

### Community 2 - "AppContainer.kt"
Cohesion: 0.04
Nodes (16): GameRepository, NotebookRepository, RepertoireLine, GameStore, Turn, Academy, Endgame, startOfDay() (+8 more)

### Community 3 - "Game"
Cohesion: 0.04
Nodes (31): Coach, ComputerOpponent, Log, CoachState, Failed, Hint, Silent, Talk (+23 more)

### Community 4 - "Move"
Cohesion: 0.04
Nodes (38): Exchange, findTips(), IllegalMoveException, Move, MoveTree, Branch, Position, Ply (+30 more)

### Community 5 - "EngineLine"
Cohesion: 0.04
Nodes (55): Advice, Alternative, Threat, captureBefore(), Quality, BEST, BLUNDER, GOOD (+47 more)

### Community 6 - "Side"
Cohesion: 0.05
Nodes (15): Random, CastlingRights, Fen, Side, BLACK, WHITE, TerminalState, Checkmate (+7 more)

### Community 7 - "GameActions"
Cohesion: 0.04
Nodes (4): GameActions, handleShortcut(), GameActions, NoActions

### Community 8 - "Components.kt"
Cohesion: 0.05
Nodes (46): PgnProblem, EditorScreen(), Palette(), PaletteTile(), Next(), reason(), Found(), ImportScreen() (+38 more)

### Community 9 - "LabViewModel.kt"
Cohesion: 0.05
Nodes (27): NamedOpening, OpeningNames, positionKey(), Openings, Continuation, OpeningTree, OpeningWords, readTraps() (+19 more)

### Community 10 - "getvalue"
Cohesion: 0.06
Nodes (5): ThemeGalleryTest, ChartsTest, CapturePreview(), Shown, CapturePreviewTest

### Community 11 - "PracticeViewModelTest"
Cohesion: 0.05
Nodes (22): hintActs(), buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState (+14 more)

### Community 12 - "Sound"
Cohesion: 0.04
Nodes (43): clockSound(), Finished(), ComponentSoundsTest, Sound, ANSWER, BACK, CAPTURE, CAREFUL (+35 more)

### Community 13 - "Quiet"
Cohesion: 0.07
Nodes (38): RecordActions, Working here, Rating, Language, item(), LabHeader(), LabMenu(), title() (+30 more)

### Community 14 - "Chessboard.kt"
Cohesion: 0.04
Nodes (6): AngleSlider(), Gaze, Hoot(), isTested(), towards(), style()

### Community 15 - "Art"
Cohesion: 0.04
Nodes (55): Fallen(), GameOver(), Numbers(), pun(), resultArt(), View, FRIENDS, OPPONENTS (+47 more)

### Community 16 - "Step"
Cohesion: 0.06
Nodes (36): TrapIdea, TrapNear, TrapSprung, Pointers, readCourse(), readPointers(), readStep(), readSteps() (+28 more)

### Community 17 - "CoachCard.kt"
Cohesion: 0.07
Nodes (22): Company(), Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText() (+14 more)

### Community 18 - "BoardDrawing.kt"
Cohesion: 0.06
Nodes (15): arrows(), checkGlow(), colorOf(), contrastTo(), coordinates(), ground(), outline(), piece() (+7 more)

### Community 19 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (29): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+21 more)

### Community 20 - "GameViewModel"
Cohesion: 0.06
Nodes (8): GameSession, GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 21 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 23 - "LabActions"
Cohesion: 0.07
Nodes (11): LabActions, color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken() (+3 more)

### Community 24 - "Ability"
Cohesion: 0.07
Nodes (32): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Norm (+24 more)

### Community 25 - "PgnGame"
Cohesion: 0.09
Nodes (8): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, ImportState, ImportViewModel

### Community 26 - "Progress"
Cohesion: 0.11
Nodes (16): PracticeRepository, Attempt, Exercise, Mastery, LEARNING, MASTERED, NEW, RELIABLE (+8 more)

### Community 27 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 28 - "Storage"
Cohesion: 0.07
Nodes (4): ChessForgeDatabase, GameDao, GameEntity, Storage

### Community 29 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 30 - "SettingsScreen.kt"
Cohesion: 0.14
Nodes (26): Settings, playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write(), Angle(), Boards() (+18 more)

### Community 31 - "Scene"
Cohesion: 0.10
Nodes (6): Witness, Structure, TipFinder, WarmUp, pressure(), Scene

### Community 32 - "ReviewDao"
Cohesion: 0.12
Nodes (8): ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity

### Community 33 - ".leave"
Cohesion: 0.07
Nodes (9): EditorRoute, EntryActions, LabRoute, NotesActions, OpeningsActions, Note, NotesActions, OpeningsActions (+1 more)

### Community 34 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 35 - "pieces.py"
Cohesion: 0.08
Nodes (23): bishop(), box(), closed(), cut(), encoded(), foot(), king(), knight() (+15 more)

### Community 36 - "PieceType"
Cohesion: 0.09
Nodes (34): captured(), Capture, Haul, What, Exchange, Mixed, Nothing, Pawns (+26 more)

### Community 37 - "OpeningGuide"
Cohesion: 0.11
Nodes (17): Memory, Fresh, Teacher, Thought, BeenHere, LessonMove, LessonOver, Moment (+9 more)

### Community 38 - "Screens"
Cohesion: 0.11
Nodes (16): AppContainer, Past, actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+8 more)

### Community 39 - "JournalEntry"
Cohesion: 0.07
Nodes (14): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+6 more)

### Community 40 - "TiltedView"
Cohesion: 0.12
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 42 - "Square"
Cohesion: 0.15
Nodes (32): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+24 more)

### Community 43 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 44 - "GameRecord"
Cohesion: 0.15
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 45 - "Measure"
Cohesion: 0.05
Nodes (36): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+28 more)

### Community 46 - ".describe"
Cohesion: 0.12
Nodes (9): change(), depth(), Diary, LookBack, Span, MONTH, WEEK, Stretch (+1 more)

### Community 47 - "Lesson"
Cohesion: 0.12
Nodes (18): AcademyActions, Course, Lesson, NextLesson, CatchUp, Continue, Helps, Learn (+10 more)

### Community 49 - "PlayWindowsTest.kt"
Cohesion: 0.13
Nodes (8): DrawOffer, PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 50 - "ReviewRepository"
Cohesion: 0.12
Nodes (11): decodeLines(), Example, movesText(), readable(), ReviewRepository, toEntity(), StorageQueue, GameDecisions (+3 more)

### Community 51 - "ProgressActions"
Cohesion: 0.15
Nodes (23): CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence(), Habits(), numbers() (+15 more)

### Community 52 - "BackupFiles.kt"
Cohesion: 0.07
Nodes (6): rememberSaveEverything(), BackupContents, BackupException, Problem, NEWER, UNREADABLE

### Community 53 - "HomeScreen"
Cohesion: 0.12
Nodes (15): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+7 more)

### Community 54 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 55 - "RecordViewModel"
Cohesion: 0.09
Nodes (7): readFile(), diary(), Knowledge, MonthPoint, RecordViewModel, Everything, RecordTest

### Community 56 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 57 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 58 - "Piece"
Cohesion: 0.08
Nodes (20): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+12 more)

### Community 59 - "StudyRepository"
Cohesion: 0.14
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 60 - "TrainScreen.kt"
Cohesion: 0.14
Nodes (12): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+4 more)

### Community 61 - "Updater"
Cohesion: 0.13
Nodes (5): ReleaseFeed, Updater, Available, Failed, None

### Community 63 - "Reminders.kt"
Cohesion: 0.12
Nodes (10): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+2 more)

### Community 64 - ".new"
Cohesion: 0.18
Nodes (12): beginning(), `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`() (+4 more)

### Community 65 - "SettingsRepository"
Cohesion: 0.09
Nodes (9): SettingsRepository, Keys, ProgressViewModel, Work, Failed, None, Running, SettingsViewModel (+1 more)

### Community 66 - "Installer.kt"
Cohesion: 0.09
Nodes (14): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+6 more)

### Community 68 - "PiecePainter.kt"
Cohesion: 0.14
Nodes (7): CarvedPieces, CarvedSet, CarvedView, MaterialSample(), PieceDrawings, piecePainter(), rememberCarvedPieces()

### Community 69 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 71 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 72 - "TimeControl"
Cohesion: 0.09
Nodes (25): mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary(), words() (+17 more)

### Community 73 - "GameUiState"
Cohesion: 0.17
Nodes (23): BrowseControls(), Captured(), ClockFace(), clockText(), drawOffer(), FriendCard(), gameButtons(), GameHeader() (+15 more)

### Community 74 - "CaptureScene.kt"
Cohesion: 0.18
Nodes (14): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+6 more)

### Community 75 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 77 - "Analyst"
Cohesion: 0.12
Nodes (9): Analyst, Key, Effort, LIVE, REVIEW, THREAT, TeacherTest, Memory (+1 more)

### Community 78 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 79 - "Twin"
Cohesion: 0.13
Nodes (9): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Choice (+1 more)

### Community 80 - "PieceShadows.kt"
Cohesion: 0.12
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 82 - "EnglishTest.kt"
Cohesion: 0.13
Nodes (3): Languages, EnglishTest, firstDayOfWeek()

### Community 83 - "JournalRepository"
Cohesion: 0.17
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 84 - "Outcome"
Cohesion: 0.15
Nodes (8): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity, Outcome, ALONE, SHOWN, WITH_HELP

### Community 85 - "TwinRepository"
Cohesion: 0.15
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 86 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 87 - "BoardStyle.kt"
Cohesion: 0.09
Nodes (19): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+11 more)

### Community 92 - "UpdateSettings"
Cohesion: 0.13
Nodes (20): UpdateMode, AUTOMATIC, OFF, TELL, UpdateState, Checking, Downloading, Installing (+12 more)

### Community 93 - "Style"
Cohesion: 0.08
Nodes (25): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+17 more)

### Community 94 - "Try"
Cohesion: 0.15
Nodes (19): Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY, GUESSING, Judgement (+11 more)

### Community 95 - "Mood"
Cohesion: 0.07
Nodes (27): overviewActs(), resultActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 96 - "Release"
Cohesion: 0.15
Nodes (7): objects(), readReleases(), Release, textOrNull(), Version, Ready, ReleaseTest

### Community 101 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 102 - "Updates.kt"
Cohesion: 0.13
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 103 - ".`a backup brings everything to another device`"
Cohesion: 0.13
Nodes (3): BackupTest, Device, NotebookTest

### Community 104 - "LibraryScreen.kt"
Cohesion: 0.15
Nodes (12): GameSummary, draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), resultText(), Unfinished() (+4 more)

### Community 105 - "PlayerModel"
Cohesion: 0.20
Nodes (8): Baseline, Habit, PlayerModel, Skill, Trend, BETTER, WORSE, Weakness

### Community 107 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 108 - "Cause"
Cohesion: 0.10
Nodes (21): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+13 more)

### Community 110 - "Throat.kt"
Cohesion: 0.19
Nodes (7): evened(), hooting(), Melody, periods(), Recording, say(), smoothed()

### Community 111 - "RetoldTest.kt"
Cohesion: 0.16
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 112 - "Charts.kt"
Cohesion: 0.13
Nodes (9): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+1 more)

### Community 113 - "Phase"
Cohesion: 0.19
Nodes (17): Phase, ENDGAME, MIDDLEGAME, OPENING, Evidence, leanings(), Lesson, likeliest() (+9 more)

### Community 115 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 117 - "CoachPanel.kt"
Cohesion: 0.22
Nodes (18): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+10 more)

### Community 118 - "BoardTiltTest"
Cohesion: 0.20
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 119 - "GameDrop.kt"
Cohesion: 0.13
Nodes (7): GameDrop(), mayBeGames(), toIntent(), colors(), ColorThemeSample(), Tint, turned()

### Community 121 - "Chessboard"
Cohesion: 0.17
Nodes (5): BoardStyle, boardView(), Chessboard(), TiltedBoardTest, ChessForgeTheme()

### Community 122 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 123 - "UciEngineTest"
Cohesion: 0.23
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 124 - "HootArtist"
Cohesion: 0.17
Nodes (3): scale(), HootArtist, Pose

### Community 125 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 127 - "ChessForgeApplication.kt"
Cohesion: 0.14
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 129 - "Settings.kt"
Cohesion: 0.09
Nodes (13): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+5 more)

### Community 131 - "Reading.kt"
Cohesion: 0.20
Nodes (19): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isEvenTrade() (+11 more)

### Community 133 - "SoundPlayer"
Cohesion: 0.16
Nodes (8): 3. Technology and dependencies, Mouth, SoundPlayer, Throat, EXCITED, HOOTING, TINY, WOBBLY

### Community 134 - "MistakesScreen"
Cohesion: 0.16
Nodes (5): PracticeRoute, MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 135 - "BoardSurface.kt"
Cohesion: 0.18
Nodes (4): BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 136 - "GameScreen"
Cohesion: 0.30
Nodes (4): GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 137 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 140 - "Study.kt"
Cohesion: 0.19
Nodes (6): JournalThemesTest, afterExamination(), afterLesson(), nextLesson(), overall(), StudyTest

### Community 143 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 144 - "Phrasebook"
Cohesion: 0.18
Nodes (4): Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 145 - "PhoneReader.kt"
Cohesion: 0.18
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 146 - "Count"
Cohesion: 0.24
Nodes (11): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+3 more)

### Community 147 - "CoachWriter.kt"
Cohesion: 0.13
Nodes (6): BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN

### Community 148 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 149 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 153 - "NotebookRepository.kt"
Cohesion: 0.24
Nodes (3): NotebookDao, NoteEntity, RepertoireEntity

### Community 154 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 161 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 162 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 167 - "Appearance.kt"
Cohesion: 0.16
Nodes (16): taskWords(), palette(), toBoardStyle(), toCaptureStyle(), toDetail(), toMaterial(), toMoveNotation(), toPieceSet() (+8 more)

### Community 169 - "Meaning"
Cohesion: 0.19
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 172 - "Challenge"
Cohesion: 0.36
Nodes (4): Challenge, nextChallenge(), Played, ChallengeTest

### Community 173 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 177 - "Look"
Cohesion: 0.13
Nodes (15): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+7 more)

### Community 178 - "StudyUi"
Cohesion: 0.22
Nodes (12): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), Result, StudyState (+4 more)

### Community 180 - "Reaction"
Cohesion: 0.31
Nodes (12): material(), opening(), toOwnMove(), toTheirMove(), whileWaiting(), isThirdInARow(), milestoneAt(), minors() (+4 more)

### Community 185 - "Look.kt"
Cohesion: 0.24
Nodes (4): choices(), decisionsOf(), Look, lookThrough()

### Community 186 - "NewGameViewModel.kt"
Cohesion: 0.24
Nodes (9): beatenStyles(), Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), NewGameState (+1 more)

### Community 187 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 190 - "README.md"
Cohesion: 0.22
Nodes (6): ChessForge, The knowledge base must always fit the code, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 191 - "LapseFinder"
Cohesion: 0.32
Nodes (3): findLapse(), Lapse, LapseFinder

### Community 194 - "Studied"
Cohesion: 0.31
Nodes (9): dueLessons(), Studied, AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage() (+1 more)

### Community 197 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 200 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 201 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 202 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 203 - "EngineTransport.kt"
Cohesion: 0.27
Nodes (3): EngineLauncher, EngineTransport, ProcessTransport

### Community 205 - "PieceMaterial"
Cohesion: 0.17
Nodes (12): PieceMaterial, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 210 - "ChessForge: assessment and plan"
Cohesion: 0.18
Nodes (11): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+3 more)

### Community 211 - "GameText.kt"
Cohesion: 0.44
Nodes (9): coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName(), sideName(), statusText() (+1 more)

### Community 216 - "GameLayout"
Cohesion: 0.49
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 221 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 222 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 223 - "LibraryViewModel"
Cohesion: 0.27
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 227 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 228 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 231 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 233 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 234 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 235 - "CaptureStyle"
Cohesion: 0.25
Nodes (8): CaptureStyle, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 237 - "HootStyle"
Cohesion: 0.29
Nodes (7): HootStyle, EXCITED, HOOTING, HOOTS, SILENT, TINY, WOBBLY

### Community 238 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 239 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 240 - "passages"
Cohesion: 0.33
Nodes (7): Origin, ENGINE, GAME, OWN, Passage, passages(), Token

### Community 242 - "sin"
Cohesion: 0.48
Nodes (4): aim(), fading(), hop(), wave()

### Community 243 - "material"
Cohesion: 0.43
Nodes (6): glass(), material(), between(), math_of(), node(), steps()

### Community 245 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 246 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 247 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 252 - "PieceStyle"
Cohesion: 0.40
Nodes (5): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON

### Community 253 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 254 - "TalkingPace"
Cohesion: 0.50
Nodes (4): TalkingPace, QUICK, SLOW, USUAL

### Community 255 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 256 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 257 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 258 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 259 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 262 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **735 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+730 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1516 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **258 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `GamePanels.kt`, `SearchRequest`, `AppContainer.kt`, `Game`, `EngineLine`, `Side`, `GameActions`, `Components.kt`, `LabViewModel.kt`, `getvalue`, `PracticeViewModelTest`, `Chessboard.kt`, `Step`, `ChessForgeApp.kt`, `GameViewModel`, `LabActions`, `PgnGame`, `EndgameViewModel`, `Scene`, `.leave`, `PieceType`, `OpeningGuide`, `CoachWriter`, `Square`, `ReviewRepository`, `GameFiles.kt`, `.new`, `TimeControl`, `GameUiState`, `CaptureScene.kt`, `Analyst`, `.parseUci`, `Twin`, `AppTest.kt`, `BoardInput`, `StudyActions`, `.`a backup brings everything to another device``, `EndgameActions`, `Chessboard`, `Reading.kt`, `.parse`, `LabWindowsTest`, `CoachWriter.kt`, `NotebookRepository.kt`, `CaptureSceneTest`, `.of`, `Look`, `StudyUi`, `.parse`, `StudyWindowsTest.kt`, `Look.kt`, `OwnMarks.kt`, `Made`, `EndgameWindowsTest.kt`, `PuzzleScore.kt`, `reactionTo`, `.lapse`, `passages`?**
  _High betweenness centrality (0.093) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _735 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06102484472049689 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `GamePanels.kt`, `SearchRequest`, `AppContainer.kt`, `Game`, `Move`, `EngineLine`, `LabViewModel.kt`, `getvalue`, `PracticeViewModelTest`, `Chessboard.kt`, `Step`, `BoardDrawing.kt`, `ChessForgeApp.kt`, `GameViewModel`, `LabActions`, `PgnGame`, `Storage`, `SettingsScreen.kt`, `Scene`, `ScreensTest.kt`, `PieceType`, `OpeningGuide`, `TiltedView`, `CoachWriter`, `Square`, `Expressions.kt`, `PlayWindowsTest.kt`, `.runTest`, `Piece`, `GameFiles.kt`, `.new`, `PiecePainter.kt`, `CoachTest`, `TimeControl`, `GameUiState`, `CaptureScene.kt`, `Analyst`, `ChessboardTest`, `AppTest.kt`, `Mood`, `GameSoundsTest.kt`, `LibraryScreen.kt`, `.parse`, `.ui`, `CoachPanel.kt`, `Chessboard`, `RemindersInAppTest.kt`, `Reading.kt`, `GameScreen`, `.read`, `LabViewModelTest`, `CoachWriter.kt`, `NotebookRepository.kt`, `Remark`, `Look`, `Reaction`, `Look.kt`, `LapseFinder`, `Made`, `GameText.kt`, `StrategyTest`, `SideChoice`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Should `SearchRequest` be split into smaller, more focused modules?**
  _Cohesion score 0.0342911877394636 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GamePanels.kt`, `SearchRequest`, `AppContainer.kt`, `Game`, `EngineLine`, `Side`, `Components.kt`, `LabViewModel.kt`, `getvalue`, `PracticeViewModelTest`, `Chessboard.kt`, `Step`, `ChessForgeApp.kt`, `LabActions`, `PgnGame`, `Progress`, `SettingsScreen.kt`, `Scene`, `ScreensTest.kt`, `PieceType`, `OpeningGuide`, `JournalEntry`, `CoachWriter`, `Square`, `GameRecord`, `Piece`, `GameFiles.kt`, `.new`, `CoachTest`, `TimeControl`, `GameUiState`, `CaptureScene.kt`, `Analyst`, `Twin`, `ChessboardTest`, `JournalRepository`, `BoardInput`, `.`a backup brings everything to another device``, `LibraryScreen.kt`, `CoachWriterTest`, `RetoldTest.kt`, `.parse`, `Chessboard`, `.parse`, `LabWindowsTest`, `CoachWriter.kt`, `CaptureSceneTest`, `MoveSoundTest`, `.of`, `StyledCharacterTest`, `ReviewTest`, `StockfishIntegrationTest`, `StudyUi`, `Reaction`, `Look.kt`, `LapseFinder`, `Made`, `.lapse`, `PerftTest`, `TrapsTest`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Should `AppContainer.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.04286553141514973 - nodes in this community are weakly interconnected._