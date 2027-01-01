# Graph Report - ChessForge (2027-01-01)

## Corpus Check
- 457 files · ~409,175 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 116 file(s) not represented in the graph (top: .xml 97, .tsv 5, .ttf 5)

## Summary
- 7946 nodes · 25685 edges · 549 communities (177 shown, 372 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1412 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `5e247bbe`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- Game
- Move
- UciEngine
- AppContainer.kt
- Components.kt
- EngineLine
- ChessForgeApp.kt
- Count
- GameActions
- ProgressScreen.kt
- ComputerLevel
- Chessboard.kt
- Piece
- LabViewModel.kt
- NewGameScreen.kt
- AppTest.kt
- Square
- MoveReview
- getvalue
- TrainScreen.kt
- Outcome
- Step
- AppTest
- LocalSync.kt
- Side
- CoachCard.kt
- Measure
- sounds.py
- StudyActions
- Chessboard
- BoardDrawing.kt
- PieceType
- Sound
- Expressions.kt
- Panels.kt
- Advice
- ImportViewModel.kt
- pieces.py
- Art
- Lesson
- ChessboardTest.kt
- Appearance.kt
- Trap
- LabActions
- EndgameViewModel
- Ability
- ReviewDao
- Cue
- ReviewRepository
- Reminders.kt
- SparringViewModel
- BoardStyle.kt
- MainActivity.kt
- GameViewModel
- .runTest
- RetoldTest.kt
- GameRecord
- GameEntity.kt
- Installer.kt
- Release
- Line
- Take
- HomeActions
- Throat.kt
- Settings.kt
- PiecePainter.kt
- StudyKind
- RemindersTest.kt
- planToday
- ScreensTest
- GameSession
- TwinRepository.kt
- GameUiState
- .leave
- GameRepository
- Deed
- Reading.kt
- Strategy
- PositionTest
- .end
- PracticeViewModel
- Random
- CoachTest
- UpdaterTest
- Call
- Finder.kt
- SettingsScreen.kt
- LabViewModel
- HootArtist
- .call
- assertthat
- TableArtist
- answers.py
- Link
- .ui
- Trait
- BoardTiltTest.kt
- Rig
- EnglishTest.kt
- SoundPlayerTest.kt
- BoardInput
- SoundPlayer
- PracticeUi
- PracticeViewModelTest
- Charts.kt
- NotebookRepository
- boards.py
- EndgameActions
- .new
- PracticeEntities.kt
- Updater
- CoachWriterTest
- Mood
- Note
- SoundsInAppTest
- PlayerModelTest
- TalkTest.kt
- BoardColors
- ExpressionsTest
- SparringViewModelTest
- BuildHostEngine
- steps
- WithSounds
- Cause
- MergeTest
- RecordTest
- SparringActions
- Secrets.kt
- GameFiles.kt
- BoardSurface.kt
- Twin
- Company.kt
- LabViewModelTest
- PlayerRow
- GameScreen
- steps
- RemindersInAppTest
- CaptureSceneTest.kt
- UpdateUi.kt
- Backups.kt
- .parseUci
- TeachingRepository.kt
- .read
- checks.yml
- Aloud
- ProgressActions
- ChessForgeApplication
- JournalRepository.kt
- Merge
- SettingsRepository
- UciMessage
- Places.kt
- HandshakeTest
- knowledge.yml
- release.yml
- PieceShadowsTest.kt
- JournalEntry
- Benchmarks.kt
- .parse
- .play
- LevelTest.kt
- PhoneReader
- Journey.kt
- sample_people.py
- BoardSurfaceTest.kt
- Challenge
- StudyScreen
- Capture
- TalkWriterTest.kt
- SoundPlayer.kt
- .of
- Updates.kt
- Storage
- Kind
- TwinState
- Judge
- PieceShadows.kt
- EditorScreenTest.kt
- StudySoundsTest
- JournalTheme
- UpdatesTest
- NewGameTest.kt
- StyledCharacterTest
- EntryKind
- .`a backup brings everything to another device`
- Style
- OwnMarks.kt
- Ground
- UpdateJob.kt
- ReviewTest
- TimeControl
- BoardGalleryTest.kt
- README.md
- PieceContrastTest.kt
- BoardFactsTest
- .parse
- TwinStorageTest
- AnswersTest
- Leanings.kt
- ProfileTest
- Opponent
- SparringUi
- steps
- ColorThemesTest
- VoiceTest
- Ambush
- OpeningsActions
- GameDrop.kt
- CarvedStyle
- NewGameViewModel.kt
- reactionTo
- .layout
- SparringsScreenTest.kt
- PersistenceTest.kt
- SparringWindowsTest
- OpeningsTest
- ChessForge: assessment and plan
- .game
- Phone
- BoardPaletteTest.kt
- Portrait.kt
- GameLayout
- .lapse
- .load
- Milestone
- Roadmap
- LibraryViewModel
- .load
- ForgeColors.kt
- PerftTest
- .traits
- SparringsViewModel
- .of
- WarmUpTest
- .load
- .tasks
- TrapsTest
- Situation
- ThemeGalleryTest.kt
- PartnerStatus
- include
- ChessForge
- Hinges.kt
- Character
- .game
- LabPanel
- hooks/knowledge.sh
- Degree
- CoachDetail
- NotebookTest
- RepertoireTest
- JournalThemesTest
- .weights
- Kind
- Ending
- Question
- FakeDevice
- UpdateActions
- .`entries are kept, changed and deleted by nobody but the player`
- choices
- Kind
- LabSource
- Arrival
- Temper
- GameDetails
- Reason
- AmbushStage
- Answer
- Reader
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 338 edges
2. `Position` - 305 edges
3. `Side` - 294 edges
4. `Square` - 192 edges
5. `Game` - 172 edges
6. `Quiet()` - 106 edges
7. `GameMode` - 105 edges
8. `MoveReview` - 95 edges
9. `Art` - 95 edges
10. `Random` - 93 edges

## Surprising Connections (you probably didn't know these)
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt
- `Prepared: language-model text` --references--> `Findings`  [INFERRED]
  docs/ASSESSMENT.md → ui/coach/src/main/kotlin/com/chessforge/coach/Storyteller.kt
- `2. Application architecture` --references--> `AppContainer`  [INFERRED]
  docs/ASSESSMENT.md → app/src/main/kotlin/com/chessforge/app/AppContainer.kt
- `Language` --references--> `Languages`  [INFERRED]
  docs/ASSESSMENT.md → app/src/main/kotlin/com/chessforge/app/Languages.kt

## Import Cycles
- None detected.

## Communities (549 total, 372 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.07
Nodes (25): LabHeader(), LabMenu(), LabScreen(), title(), LicencesScreen(), buttons(), cardContent(), EndgameScreen() (+17 more)

### Community 1 - "Game"
Cohesion: 0.03
Nodes (41): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Coach, ComputerOpponent (+33 more)

### Community 2 - "Move"
Cohesion: 0.04
Nodes (31): Witness, captured(), Exchange, Structure, WarmUp, IllegalMoveException, Move, MoveTree (+23 more)

### Community 3 - "UciEngine"
Cohesion: 0.04
Nodes (27): BundledEngineTest, TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings (+19 more)

### Community 4 - "AppContainer.kt"
Cohesion: 0.05
Nodes (36): GameSummary, PracticeRepository, UpdateMode, AUTOMATIC, OFF, TELL, StorageQueue, StudyRepository (+28 more)

### Community 5 - "Components.kt"
Cohesion: 0.05
Nodes (50): PgnProblem, Row, Next(), reason(), Found(), ImportScreen(), problem(), WhoAreYou() (+42 more)

### Community 6 - "EngineLine"
Cohesion: 0.05
Nodes (28): WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength (+20 more)

### Community 7 - "ChessForgeApp.kt"
Cohesion: 0.04
Nodes (52): AppContainer, Past, rememberSaveEverything(), actions(), AmbushesRoute, BottomTabs(), ChessForgeApp(), EndgameDestination() (+44 more)

### Community 8 - "Count"
Cohesion: 0.05
Nodes (42): Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen (+34 more)

### Community 9 - "GameActions"
Cohesion: 0.04
Nodes (10): GameActions, BrowseControls(), gameButtons(), MoveRow(), StepBack(), StepForward(), handleShortcut(), MovesSheet() (+2 more)

### Community 10 - "ProgressScreen.kt"
Cohesion: 0.07
Nodes (48): RecordActions, Rating, Span, MONTH, WEEK, CharacterCard(), tasteNumbers(), Abilities() (+40 more)

### Community 11 - "ComputerLevel"
Cohesion: 0.06
Nodes (20): StudyStorageTest, TeachingStorageTest, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4 (+12 more)

### Community 12 - "Chessboard.kt"
Cohesion: 0.03
Nodes (9): AngleSlider(), CapturePreview(), Shown, Motion, Gaze, Hoot(), isTested(), towards() (+1 more)

### Community 13 - "Piece"
Cohesion: 0.04
Nodes (30): CastlingRights, Fen, Fault, KING_LEFT_IN_CHECK, KINGS, PAWN_ON_LAST_RANK, TOO_MANY, FenException (+22 more)

### Community 14 - "LabViewModel.kt"
Cohesion: 0.05
Nodes (23): RepertoireLine, Crossing, readMoves(), NamedOpening, OpeningNames, positionKey(), Openings, Continuation (+15 more)

### Community 15 - "NewGameScreen.kt"
Cohesion: 0.06
Nodes (32): MergeResult, DateDialog(), DetailsSheet(), Words(), item(), Choices(), ClockChoice(), CoachingChoice() (+24 more)

### Community 17 - "Square"
Cohesion: 0.07
Nodes (13): findLapse(), Lapse, LapseFinder, findTips(), Tip, TipFinder, Square, BoardGeometry (+5 more)

### Community 18 - "MoveReview"
Cohesion: 0.10
Nodes (12): Evaluated, MoveReview, rings(), BoardMarks, Mark, DANGER, FOCUS, GOOD (+4 more)

### Community 19 - "getvalue"
Cohesion: 0.05
Nodes (7): StudyWindowsTest, EndgameWindowsTest, HootAliveTest, Press, Sounds, Window, WindowsTest

### Community 20 - "TrainScreen.kt"
Cohesion: 0.06
Nodes (30): TrainActions, Working here, Language, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire() (+22 more)

### Community 21 - "Outcome"
Cohesion: 0.07
Nodes (14): LessonEntity, StudyDao, TryEntity, Outcome, ALONE, SHOWN, WITH_HELP, Progress (+6 more)

### Community 22 - "Step"
Cohesion: 0.05
Nodes (40): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+32 more)

### Community 24 - "LocalSync.kt"
Cohesion: 0.04
Nodes (13): ReminderJob, cancel(), change(), decline(), forget(), PairingUi, SearchProblem, NO_PLACE (+5 more)

### Community 25 - "Side"
Cohesion: 0.06
Nodes (25): Phase, ENDGAME, MIDDLEGAME, OPENING, Standing, material(), StrategyTest, Side (+17 more)

### Community 26 - "CoachCard.kt"
Cohesion: 0.07
Nodes (29): Finished(), Confetti(), isCalm(), Stars(), Meaning, CAREFUL, GOOD, LEARNED (+21 more)

### Community 27 - "Measure"
Cohesion: 0.07
Nodes (37): Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+29 more)

### Community 28 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 29 - "StudyActions"
Cohesion: 0.07
Nodes (21): StudyActions, StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await() (+13 more)

### Community 30 - "Chessboard"
Cohesion: 0.12
Nodes (5): BoardStyle, Chessboard(), ChessboardTest, TiltedBoardTest, ChessForgeTheme()

### Community 31 - "BoardDrawing.kt"
Cohesion: 0.07
Nodes (11): arrows(), checkGlow(), colorOf(), contrastTo(), coordinates(), outline(), piece(), squares() (+3 more)

### Community 32 - "PieceType"
Cohesion: 0.07
Nodes (39): captureBefore(), Capture, Haul, What, Exchange, Mixed, Nothing, Pawns (+31 more)

### Community 33 - "Sound"
Cohesion: 0.05
Nodes (37): clockSound(), ComponentSoundsTest, Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE (+29 more)

### Community 34 - "Expressions.kt"
Cohesion: 0.08
Nodes (11): hintActs(), isHeard(), opening(), resultActs(), toOwnMove(), toTheirMove(), whileWaiting(), react() (+3 more)

### Community 35 - "Panels.kt"
Cohesion: 0.09
Nodes (26): Castling(), EditorScreen(), explanation(), Palette(), PaletteTile(), color(), ContinuationRow(), EnginePanel() (+18 more)

### Community 36 - "Advice"
Cohesion: 0.07
Nodes (31): Advice, Alternative, Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK (+23 more)

### Community 37 - "ImportViewModel.kt"
Cohesion: 0.09
Nodes (8): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, ImportState, ImportViewModel

### Community 38 - "pieces.py"
Cohesion: 0.07
Nodes (29): bishop(), box(), closed(), cut(), encoded(), foot(), glass(), king() (+21 more)

### Community 39 - "Art"
Cohesion: 0.04
Nodes (48): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+40 more)

### Community 40 - "Lesson"
Cohesion: 0.08
Nodes (23): AcademyActions, Course, Lesson, readCourse(), NextLesson, CatchUp, Continue, Helps (+15 more)

### Community 42 - "Appearance.kt"
Cohesion: 0.05
Nodes (45): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT (+37 more)

### Community 43 - "Trap"
Cohesion: 0.08
Nodes (24): TrapIdea, TrapNear, TerminalState, Checkmate, InsufficientMaterial, Stalemate, Pointers, readPointers() (+16 more)

### Community 45 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 46 - "Ability"
Cohesion: 0.08
Nodes (30): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Ability (+22 more)

### Community 47 - "ReviewDao"
Cohesion: 0.11
Nodes (9): CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+1 more)

### Community 48 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 49 - "ReviewRepository"
Cohesion: 0.11
Nodes (11): GameReview, ExampleRow, decodeLines(), encodeLines(), Example, movesText(), readable(), ReviewRepository (+3 more)

### Community 50 - "Reminders.kt"
Cohesion: 0.10
Nodes (11): played(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+3 more)

### Community 51 - "SparringViewModel"
Cohesion: 0.13
Nodes (9): AnswerBook, Answers, BookMove, Counter, Question, Asking, Over, Wrong (+1 more)

### Community 52 - "BoardStyle.kt"
Cohesion: 0.06
Nodes (31): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+23 more)

### Community 53 - "MainActivity.kt"
Cohesion: 0.07
Nodes (7): DragAndDropTarget, MainActivity, SoundMode, ALL, GAME, OFF, Talking

### Community 54 - "GameViewModel"
Cohesion: 0.08
Nodes (3): GameViewModel, CoachLog, Viewing

### Community 55 - ".runTest"
Cohesion: 0.25
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 56 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 58 - "GameEntity.kt"
Cohesion: 0.08
Nodes (30): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+22 more)

### Community 59 - "Installer.kt"
Cohesion: 0.08
Nodes (15): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdaterOwner (+7 more)

### Community 60 - "Release"
Cohesion: 0.12
Nodes (11): objects(), readReleases(), Release, textOrNull(), Version, ReleaseFeed, Downloading, Failed (+3 more)

### Community 61 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 62 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 63 - "HomeActions"
Cohesion: 0.13
Nodes (14): NewComputerGameRoute, NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+6 more)

### Community 64 - "Throat.kt"
Cohesion: 0.16
Nodes (8): evened(), hooting(), Melody, periods(), Recording, say(), smoothed(), ThroatTest

### Community 65 - "Settings.kt"
Cohesion: 0.09
Nodes (13): HootStyle, EXCITED, HOOTING, TINY, WOBBLY, TalkingPace, QUICK, SLOW (+5 more)

### Community 66 - "PiecePainter.kt"
Cohesion: 0.13
Nodes (7): CarvedPieces, CarvedSet, CarvedView, MaterialSample(), PieceDrawings, piecePainter(), rememberCarvedPieces()

### Community 67 - "StudyKind"
Cohesion: 0.07
Nodes (29): Sight, Blind, Open, Stage, AlmostRight, Checking, Done, NotYet (+21 more)

### Community 68 - "RemindersTest.kt"
Cohesion: 0.12
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 69 - "planToday"
Cohesion: 0.13
Nodes (19): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+11 more)

### Community 70 - "ScreensTest"
Cohesion: 0.09
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 71 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 72 - "TwinRepository.kt"
Cohesion: 0.14
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 73 - "GameUiState"
Cohesion: 0.16
Nodes (25): CoachState, Failed, Silent, Thinking, Warning, ambushContent(), aside(), coachContent() (+17 more)

### Community 74 - ".leave"
Cohesion: 0.09
Nodes (5): EntryActions, PracticeRoute, MistakesActions, EntryActions, MistakesActions

### Community 75 - "GameRepository"
Cohesion: 0.10
Nodes (3): GameDao, GameRepository, GameStarter

### Community 76 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 77 - "Reading.kt"
Cohesion: 0.12
Nodes (26): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+18 more)

### Community 78 - "Strategy"
Cohesion: 0.07
Nodes (26): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+18 more)

### Community 80 - ".end"
Cohesion: 0.14
Nodes (7): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 81 - "PracticeViewModel"
Cohesion: 0.11
Nodes (12): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+4 more)

### Community 82 - "Random"
Cohesion: 0.12
Nodes (15): Random, Norm, check(), decisions(), decode(), encode(), fit(), lapses() (+7 more)

### Community 83 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 85 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 86 - "Finder.kt"
Cohesion: 0.10
Nodes (5): Finder, NetworkFinder, ResolveListener, DiscoveryListener, RegistrationListener

### Community 87 - "SettingsScreen.kt"
Cohesion: 0.26
Nodes (24): Settings, Angle(), Boards(), BoardSection(), Captures(), Choices(), CoachSection(), ForgetPlayer() (+16 more)

### Community 88 - "LabViewModel"
Cohesion: 0.14
Nodes (3): EngineUi, LabUi, LabViewModel

### Community 89 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 90 - ".call"
Cohesion: 0.16
Nodes (9): Call, Connection, Declined, Device, Handshake, Purpose, LOOK, PAIR (+1 more)

### Community 91 - "assertthat"
Cohesion: 0.14
Nodes (5): PrivacyTest, San, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`()

### Community 92 - "TableArtist"
Cohesion: 0.13
Nodes (4): ground(), rememberTableArtist(), TableArtist, Standing

### Community 93 - "answers.py"
Cohesion: 0.11
Nodes (11): chance(), Engine, key(), lines(), main(), work(), write(), number() (+3 more)

### Community 94 - "Link"
Cohesion: 0.12
Nodes (4): Link, Message, Pieces, NotTheSameSecret

### Community 96 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 97 - "BoardTiltTest.kt"
Cohesion: 0.17
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 102 - "SoundPlayer"
Cohesion: 0.13
Nodes (10): 3. Technology and dependencies, Loudspeaker, PhoneLoudspeaker, Mouth, SoundPlayer, Throat, EXCITED, HOOTING (+2 more)

### Community 103 - "PracticeUi"
Cohesion: 0.14
Nodes (8): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeUi, NoPracticeActions

### Community 105 - "Charts.kt"
Cohesion: 0.12
Nodes (9): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+1 more)

### Community 106 - "NotebookRepository"
Cohesion: 0.18
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 107 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 108 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 109 - ".new"
Cohesion: 0.25
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 110 - "PracticeEntities.kt"
Cohesion: 0.17
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 111 - "Updater"
Cohesion: 0.16
Nodes (4): Surroundings, Updater, Available, None

### Community 113 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 114 - "Note"
Cohesion: 0.17
Nodes (6): EditorRoute, LabRoute, NotesActions, Note, NotesActions, SavedMenu()

### Community 118 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 119 - "ExpressionsTest"
Cohesion: 0.29
Nodes (3): Seen, reactionTo(), ExpressionsTest

### Community 122 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 123 - "WithSounds"
Cohesion: 0.18
Nodes (3): CapturePreviewTest, WithSounds(), SoundsTest

### Community 124 - "Cause"
Cohesion: 0.09
Nodes (20): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, Cause, ALLOWED_MATE (+12 more)

### Community 130 - "BoardSurface.kt"
Cohesion: 0.18
Nodes (4): BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 131 - "Twin"
Cohesion: 0.19
Nodes (3): Habits, Choice, Twin

### Community 132 - "Company.kt"
Cohesion: 0.17
Nodes (5): Company(), Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 134 - "PlayerRow"
Cohesion: 0.18
Nodes (14): Captured(), ClockFace(), clockText(), drawOffer(), FriendCard(), MoveCell(), Moves(), notice() (+6 more)

### Community 135 - "GameScreen"
Cohesion: 0.31
Nodes (6): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 136 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 139 - "UpdateUi.kt"
Cohesion: 0.23
Nodes (10): UpdateState, Checking, permissionScreen(), reason(), Update(), UpdateActions, UpdateNotice(), UpdateActions (+2 more)

### Community 140 - "Backups.kt"
Cohesion: 0.12
Nodes (6): BackupContents, BackupException, Problem, NEWER, UNREADABLE, rows()

### Community 141 - ".parseUci"
Cohesion: 0.29
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 142 - "TeachingRepository.kt"
Cohesion: 0.21
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 144 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 147 - "ChessForgeApplication"
Cohesion: 0.14
Nodes (4): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner

### Community 148 - "JournalRepository.kt"
Cohesion: 0.23
Nodes (3): JournalDao, JournalEntity, RatingEntity

### Community 149 - "Merge"
Cohesion: 0.33
Nodes (4): long(), Merge, Mark, text()

### Community 150 - "SettingsRepository"
Cohesion: 0.16
Nodes (3): SettingsRepository, Keys, SettingsViewModel

### Community 151 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 152 - "Places.kt"
Cohesion: 0.16
Nodes (4): choose(), Places, Username, PlacesTest

### Community 154 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 155 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 157 - "JournalEntry"
Cohesion: 0.20
Nodes (3): JournalEntry, JournalRepository, EntryViewModel

### Community 162 - "PhoneReader"
Cohesion: 0.17
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 163 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 164 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 166 - "Challenge"
Cohesion: 0.34
Nodes (5): beatenStyles(), Challenge, nextChallenge(), Played, ChallengeTest

### Community 167 - "StudyScreen"
Cohesion: 0.17
Nodes (10): Future(), SideBySide(), TwoBoards(), buttons(), helpLabel(), marks(), StudyHeader(), studyName() (+2 more)

### Community 168 - "Capture"
Cohesion: 0.41
Nodes (5): Actor, Capture, Scene, Circle, Spark

### Community 174 - "Kind"
Cohesion: 0.19
Nodes (9): DeletionDao, DeletionEntity, Kind, ENTRY, GAME, LINE, NOTE, PLAYER (+1 more)

### Community 177 - "PieceShadows.kt"
Cohesion: 0.24
Nodes (3): Patch, PieceShadows, Slice

### Community 184 - "EntryKind"
Cohesion: 0.17
Nodes (10): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalFilter (+2 more)

### Community 186 - "Style"
Cohesion: 0.13
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 188 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 191 - "TimeControl"
Cohesion: 0.34
Nodes (11): TimeControl, coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName(), playersOf() (+3 more)

### Community 193 - "README.md"
Cohesion: 0.22
Nodes (6): ChessForge, The knowledge base must always fit the code, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 199 - "Leanings.kt"
Cohesion: 0.40
Nodes (9): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+1 more)

### Community 201 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 202 - "SparringUi"
Cohesion: 0.26
Nodes (8): Choice, Known, Reply, SparringStage, Found, Judging, Waiting, SparringUi

### Community 203 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 206 - "Ambush"
Cohesion: 0.23
Nodes (3): Ambush, Ambushes, Entry

### Community 208 - "GameDrop.kt"
Cohesion: 0.23
Nodes (3): GameDrop(), mayBeGames(), toIntent()

### Community 209 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 210 - "NewGameViewModel.kt"
Cohesion: 0.27
Nodes (8): Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), NewGameState, NewGameViewModel

### Community 214 - "PersistenceTest.kt"
Cohesion: 0.44
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 217 - "ChessForge: assessment and plan"
Cohesion: 0.18
Nodes (11): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+3 more)

### Community 219 - "Phone"
Cohesion: 0.44
Nodes (7): `another username is not even noticed, and a code that is refused shares nothing`(), becomePartners(), meet(), Phone, `two devices with the same username are confirmed once, and then share everything by themselves`(), waitFor(), waitUntilAlike()

### Community 222 - "GameLayout"
Cohesion: 0.49
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 225 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 226 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 227 - "LibraryViewModel"
Cohesion: 0.27
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 228 - ".load"
Cohesion: 0.22
Nodes (4): Work, Failed, None, Running

### Community 232 - "SparringsViewModel"
Cohesion: 0.31
Nodes (3): SparringRow, SparringsUi, SparringsViewModel

### Community 238 - "Situation"
Cohesion: 0.29
Nodes (6): Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 240 - "PartnerStatus"
Cohesion: 0.25
Nodes (8): PartnerStatus, AWAY, FAILED, FORGOTTEN, NEAR, OLDER_HERE, OLDER_THERE, SYNCING

### Community 241 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 242 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 245 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 247 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 249 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 250 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 251 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 255 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 256 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, LEARN, PLAY, PRACTISE, REVISE, SOLVE

### Community 257 - "Ending"
Cohesion: 0.33
Nodes (6): Ending, BLACK, DRAW, GOES_ON, NONE, WHITE

### Community 258 - "Question"
Cohesion: 0.33
Nodes (6): Question, COACHING, DETAILS, DRAW, FINISH, RESIGN

### Community 264 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 265 - "LabSource"
Cohesion: 0.40
Nodes (4): LabSource, Played, Saved, Setup

### Community 266 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 267 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 269 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 270 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 271 - "Answer"
Cohesion: 0.50
Nodes (4): Answer, BUSY, HERE, STRANGER

### Community 273 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **768 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+763 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1723 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **372 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `GamePanels.kt`, `Game`, `Move`, `UciEngine`, `AppContainer.kt`, `Components.kt`, `EngineLine`, `ChessForgeApp.kt`, `ComputerLevel`, `Chessboard.kt`, `Piece`, `LabViewModel.kt`, `NewGameScreen.kt`, `AppTest.kt`, `Square`, `MoveReview`, `getvalue`, `TrainScreen.kt`, `Step`, `LocalSync.kt`, `Chessboard`, `BoardDrawing.kt`, `PieceType`, `Expressions.kt`, `Panels.kt`, `Advice`, `ImportViewModel.kt`, `ChessboardTest.kt`, `Trap`, `LabActions`, `ReviewRepository`, `SparringViewModel`, `BoardStyle.kt`, `.runTest`, `GameEntity.kt`, `Line`, `PiecePainter.kt`, `GameSession`, `GameUiState`, `GameRepository`, `Reading.kt`, `Random`, `CoachTest`, `SettingsScreen.kt`, `LabViewModel`, `assertthat`, `BoardTiltTest.kt`, `BoardInput`, `PracticeUi`, `PracticeViewModelTest`, `NotebookRepository`, `.new`, `ExpressionsTest`, `SparringViewModelTest`, `BuildHostEngine`, `Cause`, `GameFiles.kt`, `LabViewModelTest`, `PlayerRow`, `GameScreen`, `CaptureSceneTest.kt`, `.read`, `PieceShadowsTest.kt`, `StudyScreen`, `TalkWriterTest.kt`, `TimeControl`, `BoardGalleryTest.kt`, `SparringUi`, `Ambush`, `SparringsScreenTest.kt`, `PersistenceTest.kt`, `SparringsViewModel`, `.game`, `choices`, `GameDetails`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _768 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06783144912641316 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `Game`, `UciEngine`, `AppContainer.kt`, `EngineLine`, `ChessForgeApp.kt`, `GameActions`, `ComputerLevel`, `Chessboard.kt`, `Piece`, `LabViewModel.kt`, `NewGameScreen.kt`, `AppTest.kt`, `Square`, `MoveReview`, `getvalue`, `TrainScreen.kt`, `Step`, `LocalSync.kt`, `Side`, `StudyActions`, `Chessboard`, `PieceType`, `Panels.kt`, `Advice`, `ImportViewModel.kt`, `ChessboardTest.kt`, `Trap`, `LabActions`, `EndgameViewModel`, `ReviewRepository`, `SparringViewModel`, `BoardStyle.kt`, `GameViewModel`, `GameEntity.kt`, `Line`, `StudyKind`, `GameSession`, `TwinRepository.kt`, `GameUiState`, `Reading.kt`, `PracticeViewModel`, `Random`, `LabViewModel`, `assertthat`, `BoardTiltTest.kt`, `BoardInput`, `PracticeUi`, `NotebookRepository`, `EndgameActions`, `.new`, `SparringViewModelTest`, `SparringActions`, `Twin`, `PlayerRow`, `CaptureSceneTest.kt`, `.parseUci`, `PieceShadowsTest.kt`, `.play`, `StudyScreen`, `TalkWriterTest.kt`, `.of`, `Judge`, `StyledCharacterTest`, `OwnMarks.kt`, `BoardGalleryTest.kt`, `SparringUi`, `Ambush`, `OpeningsActions`, `reactionTo`, `PersistenceTest.kt`, `SparringsViewModel`, `Situation`, `LabSource`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.034859876965140126 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GamePanels.kt`, `Game`, `UciEngine`, `AppContainer.kt`, `Components.kt`, `EngineLine`, `ChessForgeApp.kt`, `ComputerLevel`, `Chessboard.kt`, `Piece`, `LabViewModel.kt`, `AppTest.kt`, `Square`, `MoveReview`, `getvalue`, `TrainScreen.kt`, `Step`, `LocalSync.kt`, `Side`, `Chessboard`, `PieceType`, `Panels.kt`, `Advice`, `ImportViewModel.kt`, `ChessboardTest.kt`, `Trap`, `SparringViewModel`, `BoardStyle.kt`, `RetoldTest.kt`, `GameRecord`, `GameEntity.kt`, `Line`, `StudyKind`, `GameUiState`, `GameRepository`, `CoachTest`, `SettingsScreen.kt`, `LabViewModel`, `assertthat`, `BoardTiltTest.kt`, `BoardInput`, `PracticeUi`, `.new`, `CoachWriterTest`, `Twin`, `PlayerRow`, `CaptureSceneTest.kt`, `JournalRepository.kt`, `UciMessage`, `PieceShadowsTest.kt`, `JournalEntry`, `.parse`, `.of`, `Judge`, `EditorScreenTest.kt`, `StyledCharacterTest`, `ReviewTest`, `AnswersTest`, `SparringUi`, `Ambush`, `TrapsTest`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.04281496062992126 - nodes in this community are weakly interconnected._