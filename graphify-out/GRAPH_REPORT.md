# Graph Report - ChessForge (2026-12-29)

## Corpus Check
- 414 files · ~398,034 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 126 file(s) not represented in the graph (top: .xml 108, .ttf 5, .tsv 4)

## Summary
- 6917 nodes · 22551 edges · 405 communities (168 shown, 237 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1167 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f632377a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- Lesson
- Move
- GameActions
- Chessboard.kt
- Components.kt
- UciEngine
- EngineLine
- ProgressScreen.kt
- AppContainer.kt
- StudyScreen.kt
- Measure
- JournalEntry
- RecordTest.kt
- MoveReview
- AppTest.kt
- PgnGame
- Art
- Position
- Outcome
- CoachWriter
- Count
- Charts.kt
- Square
- CoachCard.kt
- Step
- AppTest
- Cause
- Openings
- EndgameViewModel
- Side
- ChessForgeApp.kt
- sounds.py
- BoardGalleryTest.kt
- assertthat
- Piece
- ChessboardTest.kt
- ReviewDao
- Game
- Cue
- ReviewStorageTest.kt
- ReviewRepository
- Reminders
- TiltedView
- LabActions
- planToday
- Expressions.kt
- Settings.kt
- PieceType
- Updater
- Chessboard
- TwinRepository.kt
- Lists.kt
- Benchmarks.kt
- Sound
- GameRepository
- BoardColors
- RetoldTest.kt
- Coach
- GameViewModel
- WithSounds
- PlayWindowsTest.kt
- Take
- RemindersInAppTest.kt
- TableArtist.kt
- SettingsScreen.kt
- BackupTest.kt
- GameScreen
- GameUiState
- .runTest
- GameEntity.kt
- PracticeViewModel
- SoundsInAppTest.kt
- GameRecord
- NotebookRepository
- GameSession
- Deed
- PositionTest
- StudyRepository
- LabViewModel
- UpdaterTest
- pieces.py
- Trap
- CoachTest
- HootArtist
- Screens
- UciEngineTest
- Languages.kt
- Thought
- .format
- StudyWindowsTest.kt
- Trait
- StudyActions
- Rig
- Call
- .parse
- BoardInput
- PracticeViewModelTest
- Installer.kt
- CaptureScene.kt
- UpdatesTest.kt
- UpdateUi.kt
- GameSoundsTest.kt
- Version
- EndgameActions
- HomeScreen
- Panels.kt
- Strategy
- .describe
- LabViewModelTest
- CoachWriterTest
- Mood
- MainActivity.kt
- Updates.kt
- PlayerModelTest
- PiecePainter.kt
- .ui
- OpeningGuide
- Random
- PracticeEntities.kt
- steps
- Ambush
- ProgressActions
- ReminderMode
- VoiceTest.kt
- .new
- GameResult
- SettingsRepository
- Company.kt
- README.md
- CaptureSceneTest.kt
- TeachingRepository.kt
- StudyViewModelTest.kt
- steps
- Storage
- .parse
- Twin
- .read
- checks.yml
- UciMessage
- knowledge.yml
- release.yml
- BoardTiltTest
- LanguagesTest.kt
- TwinLab.kt
- TwinState
- StockfishIntegrationTest
- Composable
- Coaching
- JournalScreen
- NewGameTest.kt
- sample_people.py
- HootAliveTest.kt
- PersistenceTest.kt
- SoundPlayerTest
- WindowsTest
- OwnOpenings
- TrainActions
- ChessForgeApplication
- Meaning
- StudySoundsTest.kt
- TalkWriterTest
- Style
- TimeControl
- Challenge
- StudyKind
- BoardStyle.kt
- SoundPlayer
- Ground
- RecordActions
- ColorTheme
- BoardPaletteTest
- LapseFinder
- .parse
- ReviewTest
- TwinStorageTest.kt
- ComputerLevel
- NewGameViewModel.kt
- ProfileTest
- OwnMarks.kt
- NotesActions
- Look.kt
- TestGames
- BoardFactsTest
- Opponent
- steps
- ColorThemesTest
- .leave
- OpeningsActions
- PuzzleScore.kt
- Analyst
- Variations
- .layout
- .lapse
- Leanings.kt
- ChessForge: assessment and plan
- reactionTo
- AmbushCardTest.kt
- Portrait.kt
- Played
- Milestone
- LibraryViewModel
- .reached
- Tab
- .of
- MoveTreeTest
- PerftTest
- VariationsTest
- .traits
- Roadmap
- OpeningsViewModel
- WarmUpTest
- include
- Hinges.kt
- Character
- ChessForge
- DragAndDropTarget
- hooks/knowledge.sh
- Degree
- .weights
- LabPanel
- UpdateProblem
- UpdateActions
- StudyViewModelTest
- Arrival
- BoardTilt
- Goal
- Reason
- Question
- Work
- LabDialog
- StudyState
- murmur
- row

## God Nodes (most connected - your core abstractions)
1. `Move` - 302 edges
2. `Position` - 283 edges
3. `Side` - 264 edges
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

## Communities (405 total, 237 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.07
Nodes (9): drawOffer(), item(), EvidenceScreen(), Pattern(), LicencesScreen(), forge(), AngleSheet(), ButtonRow() (+1 more)

### Community 1 - "Lesson"
Cohesion: 0.05
Nodes (48): AcademyActions, Academy, Course, Lesson, Level, ADVANCED, BEGINNER, DEVELOPING (+40 more)

### Community 2 - "Move"
Cohesion: 0.04
Nodes (33): IllegalMoveException, Move, MoveTree, Branch, NamedOpening, OpeningNames, positionKey(), Continuation (+25 more)

### Community 3 - "GameActions"
Cohesion: 0.04
Nodes (10): GameActions, BrowseControls(), gameButtons(), MoveRow(), StepBack(), StepForward(), handleShortcut(), MovesSheet() (+2 more)

### Community 4 - "Chessboard.kt"
Cohesion: 0.04
Nodes (11): GameDrop(), mayBeGames(), toIntent(), AngleSlider(), CapturePreview(), Shown, Gaze, Hoot() (+3 more)

### Community 5 - "Components.kt"
Cohesion: 0.06
Nodes (35): Found(), ImportScreen(), problem(), WhoAreYou(), Choices(), ClockChoice(), CoachingChoice(), NameField() (+27 more)

### Community 6 - "UciEngine"
Cohesion: 0.05
Nodes (20): BundledEngineTest, TeacherTest, Memory, SearchLimits, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport (+12 more)

### Community 7 - "EngineLine"
Cohesion: 0.06
Nodes (22): PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine, EngineStrength, Full (+14 more)

### Community 8 - "ProgressScreen.kt"
Cohesion: 0.08
Nodes (51): Rating, LookBack, Strength(), CharacterCard(), tasteNumbers(), ExampleCard(), Abilities(), AdviceCard() (+43 more)

### Community 9 - "AppContainer.kt"
Cohesion: 0.06
Nodes (9): UpdateMode, AUTOMATIC, OFF, TELL, Endgame, Topic, JournalFilter, JournalUi (+1 more)

### Community 10 - "StudyScreen.kt"
Cohesion: 0.07
Nodes (43): EditorScreen(), Palette(), PaletteTile(), LabHeader(), LabMenu(), LabScreen(), title(), buttons() (+35 more)

### Community 11 - "Measure"
Cohesion: 0.05
Nodes (46): Baseline, Estimate, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+38 more)

### Community 12 - "JournalEntry"
Cohesion: 0.06
Nodes (17): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalDao (+9 more)

### Community 13 - "RecordTest.kt"
Cohesion: 0.05
Nodes (3): ReminderJob, UpdateJob, isPhoneHushed()

### Community 14 - "MoveReview"
Cohesion: 0.06
Nodes (44): Advice, Alternative, Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK (+36 more)

### Community 15 - "AppTest.kt"
Cohesion: 0.05
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 16 - "PgnGame"
Cohesion: 0.05
Nodes (11): PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine (+3 more)

### Community 17 - "Art"
Cohesion: 0.04
Nodes (58): GameSummary, draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished(), View (+50 more)

### Community 18 - "Position"
Cohesion: 0.07
Nodes (13): Witness, captured(), Exchange, Structure, Position, TerminalState, Checkmate, InsufficientMaterial (+5 more)

### Community 19 - "Outcome"
Cohesion: 0.07
Nodes (24): PracticeRepository, StudyStorageTest, Today, Attempt, Exercise, Outcome, ALONE, SHOWN (+16 more)

### Community 20 - "CoachWriter"
Cohesion: 0.11
Nodes (5): rings(), BoardMarks, CoachWriter, Remark, TalkWriter

### Community 21 - "Count"
Cohesion: 0.07
Nodes (35): Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen (+27 more)

### Community 22 - "Charts.kt"
Cohesion: 0.05
Nodes (19): column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart(), slotAt() (+11 more)

### Community 23 - "Square"
Cohesion: 0.09
Nodes (36): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+28 more)

### Community 24 - "CoachCard.kt"
Cohesion: 0.06
Nodes (22): Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText(), call() (+14 more)

### Community 25 - "Step"
Cohesion: 0.05
Nodes (38): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+30 more)

### Community 27 - "Cause"
Cohesion: 0.06
Nodes (28): MistakesActions, Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE (+20 more)

### Community 28 - "Openings"
Cohesion: 0.07
Nodes (11): Shelf, Translated, readBlocks(), readFile(), JournalTheme, Openings, Repertoire, Traps (+3 more)

### Community 29 - "EndgameViewModel"
Cohesion: 0.06
Nodes (14): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+6 more)

### Community 30 - "Side"
Cohesion: 0.07
Nodes (23): Phase, ENDGAME, MIDDLEGAME, OPENING, Standing, material(), StrategyTest, CastlingRights (+15 more)

### Community 31 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (23): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+15 more)

### Community 32 - "sounds.py"
Cohesion: 0.06
Nodes (35): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+27 more)

### Community 33 - "BoardGalleryTest.kt"
Cohesion: 0.07
Nodes (5): BoardGalleryTest, ThemeGalleryTest, Bar, ChartsTest, TiltedBoardTest

### Community 34 - "assertthat"
Cohesion: 0.08
Nodes (11): Fen, San, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`(), OpeningsTest, `a translated text names the same squares and moves, and none is left in English`(), lines() (+3 more)

### Community 35 - "Piece"
Cohesion: 0.06
Nodes (28): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+20 more)

### Community 37 - "ReviewDao"
Cohesion: 0.11
Nodes (9): CountRow, ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow (+1 more)

### Community 38 - "Game"
Cohesion: 0.09
Nodes (12): ComputerDecision, ClaimDraw, Play, Resign, Game, GameMode, Character, None (+4 more)

### Community 39 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 40 - "ReviewStorageTest.kt"
Cohesion: 0.08
Nodes (4): JournalTest, NotebookTest, TeachingStorageTest, TaskTextTest

### Community 41 - "ReviewRepository"
Cohesion: 0.09
Nodes (16): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, GameReview, decodeLines() (+8 more)

### Community 42 - "Reminders"
Cohesion: 0.10
Nodes (6): DefaultLifecycleObserver, played(), usualTime(), OnTheTable, Reminders, RemindersTest

### Community 43 - "TiltedView"
Cohesion: 0.11
Nodes (6): BoardGeometry, BoardView, FlatView, tallness(), TiltedView, boardView()

### Community 45 - "planToday"
Cohesion: 0.09
Nodes (27): Span, MONTH, WEEK, Done, Drill, drill(), ENDGAMES, OPENINGS (+19 more)

### Community 46 - "Expressions.kt"
Cohesion: 0.09
Nodes (17): hintActs(), opening(), overviewActs(), resultActs(), reviewActs(), toOwnMove(), toTheirMove(), whileWaiting() (+9 more)

### Community 47 - "Settings.kt"
Cohesion: 0.05
Nodes (32): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT (+24 more)

### Community 48 - "PieceType"
Cohesion: 0.09
Nodes (33): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+25 more)

### Community 49 - "Updater"
Cohesion: 0.12
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 50 - "Chessboard"
Cohesion: 0.19
Nodes (4): BoardStyle, Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 51 - "TwinRepository.kt"
Cohesion: 0.12
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 52 - "Lists.kt"
Cohesion: 0.13
Nodes (27): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), AcademyScreen(), CourseCard(), Lessons() (+19 more)

### Community 53 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 54 - "Sound"
Cohesion: 0.06
Nodes (35): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+27 more)

### Community 55 - "GameRepository"
Cohesion: 0.09
Nodes (3): GameFiles, GameDao, GameRepository

### Community 56 - "BoardColors"
Cohesion: 0.07
Nodes (35): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+27 more)

### Community 57 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 58 - "Coach"
Cohesion: 0.11
Nodes (5): Coach, ComputerOpponent, Log, Hint, Talk

### Community 59 - "GameViewModel"
Cohesion: 0.09
Nodes (6): GameScreenState, Loading, Ready, Unavailable, GameViewModel, Viewing

### Community 60 - "WithSounds"
Cohesion: 0.10
Nodes (4): CapturePreviewTest, ComponentSoundsTest, WithSounds(), SoundsTest

### Community 61 - "PlayWindowsTest.kt"
Cohesion: 0.14
Nodes (7): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 62 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 64 - "TableArtist.kt"
Cohesion: 0.10
Nodes (4): ground(), rememberTableArtist(), TableArtist, Standing

### Community 65 - "SettingsScreen.kt"
Cohesion: 0.20
Nodes (22): Settings, Angle(), BoardSection(), Captures(), Cell(), Choices(), CoachSection(), ForgetPlayer() (+14 more)

### Community 66 - "BackupTest.kt"
Cohesion: 0.10
Nodes (7): BackupContents, BackupException, Problem, NEWER, UNREADABLE, BackupTest, Device

### Community 67 - "GameScreen"
Cohesion: 0.18
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 68 - "GameUiState"
Cohesion: 0.16
Nodes (27): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+19 more)

### Community 69 - ".runTest"
Cohesion: 0.28
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 70 - "GameEntity.kt"
Cohesion: 0.09
Nodes (26): beginning(), GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord() (+18 more)

### Community 71 - "PracticeViewModel"
Cohesion: 0.12
Nodes (13): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+5 more)

### Community 74 - "NotebookRepository"
Cohesion: 0.15
Nodes (6): Note, NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine

### Community 75 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 76 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 78 - "StudyRepository"
Cohesion: 0.16
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 79 - "LabViewModel"
Cohesion: 0.13
Nodes (4): EngineUi, LabUi, LabViewModel, OpeningUi

### Community 81 - "pieces.py"
Cohesion: 0.13
Nodes (15): bishop(), box(), closed(), cut(), foot(), king(), knight(), lathe() (+7 more)

### Community 82 - "Trap"
Cohesion: 0.14
Nodes (17): Warning, Pointers, readPointers(), readStep(), readSteps(), readTold(), Show, Told (+9 more)

### Community 83 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 84 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 85 - "Screens"
Cohesion: 0.15
Nodes (16): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+8 more)

### Community 86 - "UciEngineTest"
Cohesion: 0.16
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 87 - "Languages.kt"
Cohesion: 0.13
Nodes (6): Languages, AppLanguage, BENGALI, ENGLISH, SYSTEM, firstDayOfWeek()

### Community 88 - "Thought"
Cohesion: 0.16
Nodes (15): Teacher, Thought, Advise, BeenHere, Moment, Nudge, OnYourOwn, Opening (+7 more)

### Community 89 - ".format"
Cohesion: 0.13
Nodes (6): Pgn, MadeTest, RepertoireTest, line(), line(), write()

### Community 90 - "StudyWindowsTest.kt"
Cohesion: 0.11
Nodes (4): readCourse(), JournalThemesTest, StudyTest, StudyWindowsTest

### Community 91 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 94 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 95 - ".parse"
Cohesion: 0.15
Nodes (3): FenException, NotationTest, Entry

### Community 98 - "Installer.kt"
Cohesion: 0.11
Nodes (9): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdaterOwner (+1 more)

### Community 99 - "CaptureScene.kt"
Cohesion: 0.21
Nodes (12): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+4 more)

### Community 101 - "UpdateUi.kt"
Cohesion: 0.14
Nodes (8): permissionScreen(), reason(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateQuestion(), UpdateSettings()

### Community 103 - "Version"
Cohesion: 0.14
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 104 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 105 - "HomeScreen"
Cohesion: 0.18
Nodes (12): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+4 more)

### Community 106 - "Panels.kt"
Cohesion: 0.18
Nodes (16): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin (+8 more)

### Community 107 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 108 - ".describe"
Cohesion: 0.20
Nodes (3): Diary, Stretch, LookBackTest

### Community 109 - "LabViewModelTest"
Cohesion: 0.16
Nodes (5): LabSource, Played, Saved, Setup, LabViewModelTest

### Community 111 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 113 - "Updates.kt"
Cohesion: 0.13
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 115 - "PiecePainter.kt"
Cohesion: 0.14
Nodes (5): CarvedPieces, CarvedSet, PieceDrawings, piecePainter(), rememberCarvedPieces()

### Community 117 - "OpeningGuide"
Cohesion: 0.14
Nodes (6): Memory, Fresh, LessonMove, LessonOver, Offer, OpeningGuide

### Community 118 - "Random"
Cohesion: 0.15
Nodes (13): Random, EndgamesTest, check(), decisions(), decode(), encode(), lapses(), main() (+5 more)

### Community 119 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 120 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 121 - "Ambush"
Cohesion: 0.15
Nodes (4): Ambush, Ambushes, Entry, AmbushTest

### Community 122 - "ProgressActions"
Cohesion: 0.10
Nodes (3): EvidenceRoute, PracticeRoute, ProgressActions

### Community 123 - "ReminderMode"
Cohesion: 0.16
Nodes (10): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+2 more)

### Community 125 - ".new"
Cohesion: 0.29
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 126 - "GameResult"
Cohesion: 0.26
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 127 - "SettingsRepository"
Cohesion: 0.12
Nodes (3): SettingsRepository, Keys, SettingsViewModel

### Community 128 - "Company.kt"
Cohesion: 0.17
Nodes (5): Company(), Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 129 - "README.md"
Cohesion: 0.12
Nodes (14): ChessForge, The knowledge base must always fit the code, Working here, Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model (+6 more)

### Community 131 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 132 - "StudyViewModelTest.kt"
Cohesion: 0.32
Nodes (17): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+9 more)

### Community 133 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 136 - "Twin"
Cohesion: 0.21
Nodes (5): Habits, Lesson, ratingOf(), Choice, Twin

### Community 138 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 139 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 140 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 141 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 144 - "TwinLab.kt"
Cohesion: 0.22
Nodes (10): check(), learn(), look(), main(), readSamples(), Sample, Score, score() (+2 more)

### Community 147 - "Composable"
Cohesion: 0.22
Nodes (13): Captured(), ClockFace(), clockSound(), clockText(), FriendCard(), MoveCell(), Moves(), PlayerName() (+5 more)

### Community 148 - "Coaching"
Cohesion: 0.14
Nodes (8): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, VersusComputer, CoachLog

### Community 149 - "JournalScreen"
Cohesion: 0.21
Nodes (6): JournalActions, EntryCard(), JournalActions, JournalScreen(), Page(), Themes()

### Community 151 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 153 - "PersistenceTest.kt"
Cohesion: 0.22
Nodes (13): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`() (+5 more)

### Community 156 - "OwnOpenings"
Cohesion: 0.23
Nodes (4): OwnOpenings, Tally, OwnOpeningsTest, Lore

### Community 158 - "ChessForgeApplication"
Cohesion: 0.17
Nodes (3): ChessForgeApplication, UpdatingApplication, ReminderOwner

### Community 159 - "Meaning"
Cohesion: 0.19
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 162 - "Style"
Cohesion: 0.13
Nodes (14): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+6 more)

### Community 163 - "TimeControl"
Cohesion: 0.28
Nodes (12): TimeControl, notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+4 more)

### Community 164 - "Challenge"
Cohesion: 0.38
Nodes (3): Challenge, nextChallenge(), ChallengeTest

### Community 165 - "StudyKind"
Cohesion: 0.13
Nodes (15): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+7 more)

### Community 166 - "BoardStyle.kt"
Cohesion: 0.18
Nodes (7): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded()

### Community 168 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 170 - "ColorTheme"
Cohesion: 0.16
Nodes (12): toColorTheme(), colors(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+4 more)

### Community 172 - "LapseFinder"
Cohesion: 0.30
Nodes (3): findLapse(), Lapse, LapseFinder

### Community 176 - "ComputerLevel"
Cohesion: 0.14
Nodes (13): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+5 more)

### Community 177 - "NewGameViewModel.kt"
Cohesion: 0.24
Nodes (9): beatenStyles(), Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), NewGameState (+1 more)

### Community 180 - "NotesActions"
Cohesion: 0.22
Nodes (3): EditorRoute, NotesActions, NotesActions

### Community 181 - "Look.kt"
Cohesion: 0.24
Nodes (5): WinChance, choices(), decisionsOf(), Look, lookThrough()

### Community 184 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 185 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 189 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 190 - "Analyst"
Cohesion: 0.32
Nodes (6): Analyst, Key, Effort, LIVE, REVIEW, THREAT

### Community 191 - "Variations"
Cohesion: 0.29
Nodes (5): OpeningWords, NamedVariation, Variations, Famous, Noticed

### Community 195 - "Leanings.kt"
Cohesion: 0.45
Nodes (7): Evidence, leanings(), likeliest(), rootOf(), Slope, solve(), uncertainty()

### Community 196 - "ChessForge: assessment and plan"
Cohesion: 0.18
Nodes (11): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+3 more)

### Community 200 - "Played"
Cohesion: 0.42
Nodes (3): suggestLevel(), Played, LevelTest

### Community 201 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 202 - "LibraryViewModel"
Cohesion: 0.27
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 204 - "Tab"
Cohesion: 0.22
Nodes (7): open(), Tab, GAMES, LEARN, PLAY, TRAIN, YOU

### Community 210 - "Roadmap"
Cohesion: 0.22
Nodes (9): Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built), Phase 8: devices (built, but not yet tried on any) (+1 more)

### Community 211 - "OpeningsViewModel"
Cohesion: 0.28
Nodes (3): KeptLine, OpeningsUi, OpeningsViewModel

### Community 214 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 217 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 218 - "ChessForge"
Cohesion: 0.29
Nodes (7): Build, ChessForge, Knowledge base, Layout, Licences, Release, Test

### Community 220 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 221 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 222 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 223 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 224 - "UpdateProblem"
Cohesion: 0.33
Nodes (6): UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED

### Community 228 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 230 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 231 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 232 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 233 - "Work"
Cohesion: 0.50
Nodes (4): Work, Failed, None, Running

### Community 234 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

### Community 235 - "StudyState"
Cohesion: 0.67
Nodes (3): StudyState, Loading, Ready

## Knowledge Gaps
- **685 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+680 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1443 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **237 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `GamePanels.kt`, `GameActions`, `Chessboard.kt`, `Components.kt`, `UciEngine`, `EngineLine`, `AppContainer.kt`, `StudyScreen.kt`, `RecordTest.kt`, `MoveReview`, `AppTest.kt`, `PgnGame`, `Position`, `CoachWriter`, `Square`, `Step`, `Openings`, `EndgameViewModel`, `Side`, `ChessForgeApp.kt`, `BoardGalleryTest.kt`, `assertthat`, `Piece`, `ChessboardTest.kt`, `Game`, `ReviewStorageTest.kt`, `ReviewRepository`, `LabActions`, `PieceType`, `Chessboard`, `TwinRepository.kt`, `Coach`, `GameViewModel`, `BackupTest.kt`, `GameUiState`, `GameEntity.kt`, `PracticeViewModel`, `NotebookRepository`, `GameSession`, `LabViewModel`, `Trap`, `UciEngineTest`, `Thought`, `.format`, `StudyWindowsTest.kt`, `StudyActions`, `BoardInput`, `CaptureScene.kt`, `EndgameActions`, `Panels.kt`, `LabViewModelTest`, `OpeningGuide`, `Random`, `Ambush`, `.new`, `GameResult`, `CaptureSceneTest.kt`, `StudyViewModelTest.kt`, `.parse`, `Twin`, `TwinLab.kt`, `PersistenceTest.kt`, `OwnOpenings`, `.parse`, `TwinStorageTest.kt`, `OwnMarks.kt`, `Look.kt`, `TestGames`, `OpeningsActions`, `PuzzleScore.kt`, `Analyst`, `.lapse`, `reactionTo`, `MoveTreeTest`, `LabPanel`?**
  _High betweenness centrality (0.102) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _685 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06706408345752608 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `GamePanels.kt`, `Move`, `Chessboard.kt`, `Components.kt`, `UciEngine`, `EngineLine`, `AppContainer.kt`, `StudyScreen.kt`, `RecordTest.kt`, `MoveReview`, `AppTest.kt`, `PgnGame`, `Position`, `CoachWriter`, `Charts.kt`, `Square`, `Step`, `Openings`, `ChessForgeApp.kt`, `BoardGalleryTest.kt`, `assertthat`, `Piece`, `ChessboardTest.kt`, `Game`, `ReviewStorageTest.kt`, `ReviewRepository`, `TiltedView`, `LabActions`, `Expressions.kt`, `PieceType`, `Chessboard`, `GameRepository`, `Coach`, `PlayWindowsTest.kt`, `RemindersInAppTest.kt`, `SettingsScreen.kt`, `BackupTest.kt`, `GameScreen`, `GameUiState`, `.runTest`, `GameEntity.kt`, `PracticeViewModel`, `NotebookRepository`, `GameSession`, `LabViewModel`, `Trap`, `CoachTest`, `Thought`, `.parse`, `BoardInput`, `PracticeViewModelTest`, `CaptureScene.kt`, `GameSoundsTest.kt`, `Panels.kt`, `LabViewModelTest`, `.ui`, `OpeningGuide`, `Random`, `Ambush`, `GameResult`, `CaptureSceneTest.kt`, `Storage`, `.read`, `TwinLab.kt`, `Composable`, `Coaching`, `PersistenceTest.kt`, `OwnOpenings`, `TimeControl`, `LapseFinder`, `TwinStorageTest.kt`, `Look.kt`, `Variations`, `OpeningsViewModel`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `Lesson` be split into smaller, more focused modules?**
  _Cohesion score 0.04706163401815576 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `GamePanels.kt`, `Move`, `Chessboard.kt`, `UciEngine`, `EngineLine`, `AppContainer.kt`, `StudyScreen.kt`, `JournalEntry`, `RecordTest.kt`, `MoveReview`, `AppTest.kt`, `PgnGame`, `Art`, `Outcome`, `CoachWriter`, `Square`, `Step`, `Openings`, `Side`, `ChessForgeApp.kt`, `BoardGalleryTest.kt`, `assertthat`, `Piece`, `ChessboardTest.kt`, `Game`, `ReviewStorageTest.kt`, `PieceType`, `Chessboard`, `RetoldTest.kt`, `GameViewModel`, `SettingsScreen.kt`, `BackupTest.kt`, `GameUiState`, `GameEntity.kt`, `PracticeViewModel`, `GameRecord`, `LabViewModel`, `Trap`, `CoachTest`, `UciEngineTest`, `Thought`, `.format`, `.parse`, `BoardInput`, `CaptureScene.kt`, `Panels.kt`, `CoachWriterTest`, `OpeningGuide`, `Random`, `Ambush`, `.new`, `GameResult`, `CaptureSceneTest.kt`, `StudyViewModelTest.kt`, `.parse`, `Twin`, `UciMessage`, `TwinLab.kt`, `StockfishIntegrationTest`, `OwnOpenings`, `LapseFinder`, `ReviewTest`, `TwinStorageTest.kt`, `Look.kt`, `TestGames`, `Analyst`, `Variations`, `.lapse`, `VariationsTest`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.04126984126984127 - nodes in this community are weakly interconnected._