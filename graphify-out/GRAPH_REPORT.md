# Graph Report - ChessForge (2027-01-01)

## Corpus Check
- 429 files · ~382,286 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 113 file(s) not represented in the graph (top: .xml 95, .ttf 5, .tsv 4)

## Summary
- 7246 nodes · 23567 edges · 417 communities (165 shown, 252 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1227 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `fccff0bf`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Position
- Game
- GamePanels.kt
- StudyViewModelTest.kt
- Coaching
- Components.kt
- Move
- assertthat
- GameActions
- Lesson
- getvalue
- MoveReview
- Cause
- ProgressScreen.kt
- Chessboard.kt
- PracticeViewModelTest
- Count
- ImportViewModel.kt
- UciEngine
- ReviewRepository
- Charts.kt
- GameViewModel
- AppContainer.kt
- ProgressViewModel.kt
- ChessForgeApp.kt
- BoardColors
- MainActivity.kt
- Style
- EndgameViewModel
- CoachCard.kt
- AppTest
- sounds.py
- PiecePainter.kt
- JournalEntry
- Art
- SettingsScreen.kt
- LabViewModelTest
- Cue
- Piece
- LabActions
- pieces.py
- ScreensTest.kt
- .ui
- TiltedView
- StyledCharacterTest
- SoundsInAppTest.kt
- GameUiState
- ListRow
- GameScreen
- Trait
- Sound
- Expressions.kt
- Screens
- TableArtist.kt
- Settings.kt
- CoachWriter
- GameRecord
- PlayWindowsTest.kt
- Line
- UpdaterTest
- Updater
- Take
- ComputerLevel
- GameSessionTest
- TwinRepository.kt
- .runTest
- StudyWindowsTest.kt
- Measure
- Installer.kt
- Updater.kt
- GameEntity.kt
- Deed
- PositionTest
- StudyRepository
- CoachTest
- SoundPlayer
- HootArtist
- EnglishTest.kt
- Reminders.kt
- LabViewModel
- StudyActions
- Rig
- Call
- ChessboardTest
- PieceShadows.kt
- Mood
- BoardStyle.kt
- UpdatesTest.kt
- HomeActions
- .parse
- BoardInput
- NotebookRepository
- boards.py
- TalkTest.kt
- AppTest.kt
- RemindersTest.kt
- EndgameActions
- MistakesScreen
- Strategy
- UpdateSettings
- UciEngineTest
- PlayerModel
- MoveSoundTest.kt
- CoachWriterTest
- .new
- LookBack.kt
- EndgameScreen.kt
- Version
- ReminderUi.kt
- ProgressActions
- ChessForgeApplication.kt
- RemindersInAppTest.kt
- .game
- RetoldTest.kt
- steps
- PracticeEntities.kt
- Chessboard
- PlayerModelTest
- PhoneReader.kt
- LibraryScreen.kt
- BoardSurface.kt
- TeachingRepository.kt
- Academy.kt
- steps
- SoundPlayerTest
- Reading.kt
- .parseUci
- .read
- checks.yml
- Storage
- HootAliveTest.kt
- .parse
- EnginePanel
- knowledge.yml
- release.yml
- BoardMarks
- NewGameTest.kt
- Benchmarks.kt
- UciMessage
- Twin
- .play
- Composable
- CaptureScene.kt
- Remark
- Aloud
- WindowsTest
- Phrasebook
- Journey.kt
- Throat.kt
- sample_people.py
- ReviewTest
- TwinState
- EndReason
- Reaction
- StudySoundsTest.kt
- JournalTheme
- Meaning
- SoundPlayer.kt
- .`a backup brings everything to another device`
- Step
- solve
- BoardSurfaceTest.kt
- TalkWriterTest
- Note
- RecordActions
- Look
- Reminders
- Ground
- UpdateJob.kt
- ColorThemesTest
- BoardFactsTest
- Leanings.kt
- StudyKind
- OwnMarks.kt
- ThroatTest
- README.md
- Haul
- .parse
- Example
- TwinStorageTest
- StockfishIntegrationTest
- ProfileTest
- StudyUi
- Opponent
- steps
- VoiceTest
- .leave
- OpeningsActions
- GameDrop.kt
- Question
- CarvedStyle
- PersistenceTest.kt
- TimeControl
- .layout
- .draw
- .lapse
- reactionTo
- TaskText.kt
- BoardPaletteTest.kt
- StorytellerTest
- Portrait.kt
- StrategyTest
- PerftTest
- Sight
- Studied
- ChessForge: assessment and plan
- Roadmap
- .reached
- Loudspeaker.kt
- Estimate
- Look
- The player model
- .of
- WarmUpTest
- CaptureAnimation
- .tasks
- TwoBoards
- EndgamesScreen
- include
- ChessForge
- Character
- LabPanel
- TaskTextTest.kt
- material
- hooks/knowledge.sh
- Degree
- CoachDetail
- Touch
- Situation
- Kind
- ReminderTime
- .game
- AmbushCardTest.kt
- UpdateActions
- PrivacyTest.kt
- Kind
- LabSource
- Temper
- Goal
- Question
- SideChoice
- MeasureText.kt
- Reader
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 304 edges
2. `Position` - 283 edges
3. `Side` - 271 edges
4. `Square` - 191 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 99 edges
8. `MoveReview` - 93 edges
9. `Art` - 91 edges
10. `EngineLine` - 89 edges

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

## Communities (417 total, 252 thin omitted)

### Community 0 - "Position"
Cohesion: 0.03
Nodes (72): Witness, captured(), Exchange, material(), findLapse(), Lapse, LapseFinder, isOpenFile() (+64 more)

### Community 1 - "Game"
Cohesion: 0.03
Nodes (46): ComputerOpponent, WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine (+38 more)

### Community 2 - "GamePanels.kt"
Cohesion: 0.08
Nodes (10): item(), LicencesScreen(), write(), rememberCoachWriter(), forge(), ForgeBackground(), AngleSheet(), canTiltBoard() (+2 more)

### Community 3 - "StudyViewModelTest.kt"
Cohesion: 0.04
Nodes (21): Analyst, Key, Effort, LIVE, REVIEW, THREAT, BackupException, Problem (+13 more)

### Community 4 - "Coaching"
Cohesion: 0.05
Nodes (39): Coach, Log, Hint, Talk, Warning, Memory, Fresh, Teacher (+31 more)

### Community 5 - "Components.kt"
Cohesion: 0.05
Nodes (48): JournalActions, PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), Fallen(), GameOver() (+40 more)

### Community 6 - "Move"
Cohesion: 0.04
Nodes (40): IllegalMoveException, Move, MoveTree, Branch, NotebookTest, Chased, Ambush, Entry (+32 more)

### Community 7 - "assertthat"
Cohesion: 0.04
Nodes (19): Random, Phase, ENDGAME, MIDDLEGAME, OPENING, Fen, San, readMoves() (+11 more)

### Community 8 - "GameActions"
Cohesion: 0.03
Nodes (8): GameActions, BrowseControls(), MoveRow(), StepBack(), StepForward(), MovesSheet(), GameActions, NoActions

### Community 9 - "Lesson"
Cohesion: 0.05
Nodes (45): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+37 more)

### Community 10 - "getvalue"
Cohesion: 0.06
Nodes (6): ThemeGalleryTest, ChartsTest, CapturePreviewTest, ComponentSoundsTest, WithSounds(), SoundsTest

### Community 11 - "MoveReview"
Cohesion: 0.05
Nodes (34): Advice, Alternative, Threat, captureBefore(), Quality, BEST, BLUNDER, GOOD (+26 more)

### Community 12 - "Cause"
Cohesion: 0.06
Nodes (35): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+27 more)

### Community 13 - "ProgressScreen.kt"
Cohesion: 0.07
Nodes (48): Strength(), CharacterCard(), tasteNumbers(), EvidenceScreen(), ExampleCard(), Pattern(), Abilities(), AdviceCard() (+40 more)

### Community 14 - "Chessboard.kt"
Cohesion: 0.04
Nodes (15): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), AngleSlider() (+7 more)

### Community 15 - "PracticeViewModelTest"
Cohesion: 0.06
Nodes (21): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+13 more)

### Community 16 - "Count"
Cohesion: 0.06
Nodes (42): Rating, Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown (+34 more)

### Community 17 - "ImportViewModel.kt"
Cohesion: 0.05
Nodes (10): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine, FetchNetwork (+2 more)

### Community 18 - "UciEngine"
Cohesion: 0.06
Nodes (15): BundledEngineTest, TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings (+7 more)

### Community 19 - "ReviewRepository"
Cohesion: 0.08
Nodes (17): CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+9 more)

### Community 20 - "Charts.kt"
Cohesion: 0.05
Nodes (20): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+12 more)

### Community 21 - "GameViewModel"
Cohesion: 0.05
Nodes (9): GameSession, GameStore, GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog (+1 more)

### Community 22 - "AppContainer.kt"
Cohesion: 0.05
Nodes (16): GameRepository, GameSummary, played(), RepertoireLine, StorageQueue, OpeningWords, daysInARow(), KeptLine (+8 more)

### Community 23 - "ProgressViewModel.kt"
Cohesion: 0.07
Nodes (31): Diary, Span, MONTH, WEEK, Stretch, Done, Drill, drill() (+23 more)

### Community 24 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 25 - "BoardColors"
Cohesion: 0.04
Nodes (58): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+50 more)

### Community 26 - "MainActivity.kt"
Cohesion: 0.06
Nodes (10): DragAndDropTarget, MainActivity, SoundMode, ALL, GAME, OFF, BoardTilt, tiltedByTwoFingers() (+2 more)

### Community 27 - "Style"
Cohesion: 0.07
Nodes (33): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+25 more)

### Community 28 - "EndgameViewModel"
Cohesion: 0.06
Nodes (14): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+6 more)

### Community 29 - "CoachCard.kt"
Cohesion: 0.07
Nodes (22): Company(), Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText() (+14 more)

### Community 31 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 32 - "PiecePainter.kt"
Cohesion: 0.07
Nodes (21): PieceMaterial, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+13 more)

### Community 33 - "JournalEntry"
Cohesion: 0.08
Nodes (16): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalDao (+8 more)

### Community 34 - "Art"
Cohesion: 0.04
Nodes (48): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+40 more)

### Community 35 - "SettingsScreen.kt"
Cohesion: 0.14
Nodes (30): Settings, Future(), Angle(), Boards(), BoardSection(), Captures(), Choices(), CoachSection() (+22 more)

### Community 36 - "LabViewModelTest"
Cohesion: 0.09
Nodes (4): readFile(), OpeningsTest, VariationsTest, LabViewModelTest

### Community 37 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 38 - "Piece"
Cohesion: 0.07
Nodes (28): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+20 more)

### Community 39 - "LabActions"
Cohesion: 0.07
Nodes (5): LabActions, LabHeader(), LabMenu(), LabScreen(), NoActions

### Community 40 - "pieces.py"
Cohesion: 0.08
Nodes (23): bishop(), box(), closed(), cut(), encoded(), foot(), king(), knight() (+15 more)

### Community 41 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 43 - "TiltedView"
Cohesion: 0.12
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 44 - "StyledCharacterTest"
Cohesion: 0.09
Nodes (4): Ambushes, AmbushTest, TrapsTest, StyledCharacterTest

### Community 45 - "SoundsInAppTest.kt"
Cohesion: 0.11
Nodes (10): SoundsInAppTest, HootStyle, EXCITED, HOOTING, TINY, WOBBLY, TalkingPace, QUICK (+2 more)

### Community 46 - "GameUiState"
Cohesion: 0.13
Nodes (32): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+24 more)

### Community 47 - "ListRow"
Cohesion: 0.10
Nodes (17): TrainActions, Working here, Language, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire() (+9 more)

### Community 48 - "GameScreen"
Cohesion: 0.15
Nodes (14): GameHeader(), GameMenu(), GameParts, GameScreen(), handleShortcut(), rememberResultShown(), settledOrientation(), chooseGameLayout() (+6 more)

### Community 49 - "Trait"
Cohesion: 0.07
Nodes (25): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+17 more)

### Community 50 - "Sound"
Cohesion: 0.06
Nodes (35): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+27 more)

### Community 52 - "Screens"
Cohesion: 0.11
Nodes (16): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+8 more)

### Community 53 - "TableArtist.kt"
Cohesion: 0.10
Nodes (4): ground(), rememberTableArtist(), TableArtist, Standing

### Community 54 - "Settings.kt"
Cohesion: 0.08
Nodes (11): Notation, FIGURINES, LETTERS, PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON (+3 more)

### Community 56 - "GameRecord"
Cohesion: 0.11
Nodes (3): GameFiles, Pgn, GameRecord

### Community 57 - "PlayWindowsTest.kt"
Cohesion: 0.14
Nodes (8): DrawOffer, PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 58 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 60 - "Updater"
Cohesion: 0.14
Nodes (9): Release, ReleaseFeed, Updater, Available, Downloading, Failed, Installing, None (+1 more)

### Community 61 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 62 - "ComputerLevel"
Cohesion: 0.12
Nodes (16): ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6 (+8 more)

### Community 63 - "GameSessionTest"
Cohesion: 0.24
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 64 - "TwinRepository.kt"
Cohesion: 0.14
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 67 - "Measure"
Cohesion: 0.06
Nodes (30): Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT, GETS_CLOSED (+22 more)

### Community 68 - "Installer.kt"
Cohesion: 0.09
Nodes (13): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, UpdateProblem (+5 more)

### Community 69 - "Updater.kt"
Cohesion: 0.10
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 70 - "GameEntity.kt"
Cohesion: 0.11
Nodes (10): GameDao, GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord() (+2 more)

### Community 71 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 73 - "StudyRepository"
Cohesion: 0.16
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 74 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 75 - "SoundPlayer"
Cohesion: 0.12
Nodes (10): 3. Technology and dependencies, Mouth, SoundPlayer, Press, Sounds, Throat, EXCITED, HOOTING (+2 more)

### Community 76 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 77 - "EnglishTest.kt"
Cohesion: 0.12
Nodes (3): Languages, EnglishTest, firstDayOfWeek()

### Community 78 - "Reminders.kt"
Cohesion: 0.13
Nodes (9): isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, usualTime() (+1 more)

### Community 82 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 84 - "PieceShadows.kt"
Cohesion: 0.13
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 85 - "Mood"
Cohesion: 0.07
Nodes (27): hintActs(), overviewActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 86 - "BoardStyle.kt"
Cohesion: 0.10
Nodes (19): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+11 more)

### Community 88 - "HomeActions"
Cohesion: 0.17
Nodes (12): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+4 more)

### Community 89 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 91 - "NotebookRepository"
Cohesion: 0.19
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 92 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 96 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 97 - "MistakesScreen"
Cohesion: 0.12
Nodes (6): GameRoute, PracticeRoute, MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 98 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 99 - "UpdateSettings"
Cohesion: 0.14
Nodes (18): UpdateMode, AUTOMATIC, OFF, TELL, UpdateState, Checking, Arrival, AFTER_PERMISSION (+10 more)

### Community 100 - "UciEngineTest"
Cohesion: 0.20
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 101 - "PlayerModel"
Cohesion: 0.20
Nodes (8): Baseline, Habit, PlayerModel, Skill, Trend, BETTER, WORSE, Weakness

### Community 104 - ".new"
Cohesion: 0.26
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 105 - "LookBack.kt"
Cohesion: 0.19
Nodes (3): change(), LookBack, LookBackTest

### Community 106 - "EndgameScreen.kt"
Cohesion: 0.17
Nodes (16): EditorScreen(), explanation(), Palette(), PaletteTile(), gameButtons(), buttons(), cardContent(), EndgameScreen() (+8 more)

### Community 107 - "Version"
Cohesion: 0.16
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 108 - "ReminderUi.kt"
Cohesion: 0.13
Nodes (5): playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write()

### Community 110 - "ChessForgeApplication.kt"
Cohesion: 0.14
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 113 - "RetoldTest.kt"
Cohesion: 0.17
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 114 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 115 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 116 - "Chessboard"
Cohesion: 0.18
Nodes (4): BoardStyle, Chessboard(), TiltedBoardTest, ChessForgeTheme()

### Community 118 - "PhoneReader.kt"
Cohesion: 0.16
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 119 - "LibraryScreen.kt"
Cohesion: 0.14
Nodes (8): title(), draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), resultText(), Unfinished()

### Community 120 - "BoardSurface.kt"
Cohesion: 0.17
Nodes (5): 4. Screens and navigation, BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 121 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 122 - "Academy.kt"
Cohesion: 0.20
Nodes (14): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+6 more)

### Community 123 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 126 - "Reading.kt"
Cohesion: 0.23
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 127 - ".parseUci"
Cohesion: 0.19
Nodes (6): Fault, KING_LEFT_IN_CHECK, KINGS, PAWN_ON_LAST_RANK, TOO_MANY, MoveTreeTest

### Community 129 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 133 - "EnginePanel"
Cohesion: 0.19
Nodes (16): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+8 more)

### Community 134 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 135 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 136 - "BoardMarks"
Cohesion: 0.16
Nodes (7): rings(), BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN

### Community 139 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 140 - "Twin"
Cohesion: 0.23
Nodes (3): Habits, Choice, Twin

### Community 142 - "Composable"
Cohesion: 0.22
Nodes (13): Captured(), ClockFace(), clockSound(), clockText(), FriendCard(), MoveCell(), Moves(), PlayerName() (+5 more)

### Community 143 - "CaptureScene.kt"
Cohesion: 0.40
Nodes (5): Actor, Capture, Scene, Circle, Spark

### Community 147 - "Phrasebook"
Cohesion: 0.20
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 148 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 149 - "Throat.kt"
Cohesion: 0.32
Nodes (7): evened(), hooting(), Melody, periods(), Recording, say(), smoothed()

### Community 150 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 153 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 154 - "Reaction"
Cohesion: 0.17
Nodes (17): 6. AI coaching architecture, Built, Prepared: language-model text, opening(), toOwnMove(), toTheirMove(), whileWaiting(), Milestone (+9 more)

### Community 157 - "Meaning"
Cohesion: 0.19
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 159 - ".`a backup brings everything to another device`"
Cohesion: 0.25
Nodes (3): BackupContents, BackupTest, Device

### Community 161 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 164 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 166 - "Look"
Cohesion: 0.13
Nodes (15): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+7 more)

### Community 168 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 172 - "Leanings.kt"
Cohesion: 0.36
Nodes (10): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+2 more)

### Community 173 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 176 - "README.md"
Cohesion: 0.22
Nodes (6): ChessForge, The knowledge base must always fit the code, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 177 - "Haul"
Cohesion: 0.23
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 179 - "Example"
Cohesion: 0.24
Nodes (3): ExampleRow, Example, EvidenceViewModel

### Community 183 - "StudyUi"
Cohesion: 0.26
Nodes (10): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), StudyState, Loading (+2 more)

### Community 184 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 185 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 189 - "GameDrop.kt"
Cohesion: 0.23
Nodes (3): GameDrop(), mayBeGames(), toIntent()

### Community 190 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 191 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 192 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 193 - "TimeControl"
Cohesion: 0.39
Nodes (10): TimeControl, coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName(), sideName() (+2 more)

### Community 198 - "TaskText.kt"
Cohesion: 0.24
Nodes (9): blindWords(), hint(), pieces(), placeWords(), taskWords(), toMoveNotation(), MoveNotation, FIGURINES (+1 more)

### Community 204 - "Sight"
Cohesion: 0.31
Nodes (6): Sight, Blind, Open, Still, Vision, VisionTask

### Community 205 - "Studied"
Cohesion: 0.31
Nodes (7): chances(), normalise(), Usual, check(), Score, score(), Studied

### Community 206 - "ChessForge: assessment and plan"
Cohesion: 0.20
Nodes (10): 10. Testing strategy, 1. Repository assessment, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup, Chess Twin (+2 more)

### Community 207 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 210 - "Estimate"
Cohesion: 0.33
Nodes (3): Estimate, Norm, fit()

### Community 212 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 215 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 218 - "EndgamesScreen"
Cohesion: 0.50
Nodes (6): AmbushesScreen(), art(), EndgamesScreen(), GreatGamesScreen(), ListPage(), status()

### Community 219 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 220 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 222 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 223 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 225 - "material"
Cohesion: 0.43
Nodes (6): glass(), material(), between(), math_of(), node(), steps()

### Community 226 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 227 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 228 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 229 - "Touch"
Cohesion: 0.33
Nodes (4): Find, Place, Task, Touch

### Community 230 - "Situation"
Cohesion: 0.33
Nodes (6): Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 231 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, LEARN, PLAY, PRACTISE, REVISE, SOLVE

### Community 232 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 238 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 239 - "LabSource"
Cohesion: 0.40
Nodes (4): LabSource, Played, Saved, Setup

### Community 240 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 241 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 242 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 243 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 246 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **737 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+732 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1520 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **252 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Position` to `Game`, `GamePanels.kt`, `StudyViewModelTest.kt`, `Coaching`, `Move`, `assertthat`, `getvalue`, `MoveReview`, `Chessboard.kt`, `PracticeViewModelTest`, `ImportViewModel.kt`, `UciEngine`, `Charts.kt`, `GameViewModel`, `AppContainer.kt`, `ChessForgeApp.kt`, `PiecePainter.kt`, `SettingsScreen.kt`, `LabViewModelTest`, `Piece`, `LabActions`, `ScreensTest.kt`, `.ui`, `TiltedView`, `GameUiState`, `GameScreen`, `Expressions.kt`, `CoachWriter`, `GameRecord`, `PlayWindowsTest.kt`, `Line`, `GameSessionTest`, `GameEntity.kt`, `CoachTest`, `LabViewModel`, `ChessboardTest`, `.parse`, `NotebookRepository`, `AppTest.kt`, `MoveSoundTest.kt`, `.new`, `EndgameScreen.kt`, `RemindersInAppTest.kt`, `.game`, `Chessboard`, `LibraryScreen.kt`, `Academy.kt`, `ChessboardTest.kt`, `Reading.kt`, `.parseUci`, `.read`, `Composable`, `CaptureScene.kt`, `Remark`, `EndReason`, `Step`, `Look`, `PersistenceTest.kt`, `TimeControl`, `TaskText.kt`, `StrategyTest`, `Sight`, `Look`, `Touch`, `SideChoice`?**
  _High betweenness centrality (0.109) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _737 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Position` be split into smaller, more focused modules?**
  _Cohesion score 0.029752684151487633 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `Game`, `GamePanels.kt`, `StudyViewModelTest.kt`, `Coaching`, `Move`, `assertthat`, `getvalue`, `MoveReview`, `Cause`, `Chessboard.kt`, `PracticeViewModelTest`, `ImportViewModel.kt`, `UciEngine`, `AppContainer.kt`, `ChessForgeApp.kt`, `JournalEntry`, `SettingsScreen.kt`, `Piece`, `ScreensTest.kt`, `.ui`, `StyledCharacterTest`, `GameUiState`, `CoachWriter`, `GameRecord`, `Line`, `GameEntity.kt`, `CoachTest`, `LabViewModel`, `ChessboardTest`, `.parse`, `BoardInput`, `MoveSoundTest.kt`, `CoachWriterTest`, `.new`, `EndgameScreen.kt`, `RetoldTest.kt`, `Chessboard`, `Academy.kt`, `ChessboardTest.kt`, `.parseUci`, `.parse`, `EnginePanel`, `Twin`, `CaptureScene.kt`, `ReviewTest`, `Step`, `StockfishIntegrationTest`, `StudyUi`, `.lapse`, `TaskText.kt`, `PerftTest`, `Sight`, `Touch`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.03454189122978932 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `Position`, `Game`, `GamePanels.kt`, `StudyViewModelTest.kt`, `Coaching`, `Components.kt`, `assertthat`, `GameActions`, `getvalue`, `MoveReview`, `Chessboard.kt`, `PracticeViewModelTest`, `ImportViewModel.kt`, `UciEngine`, `ReviewRepository`, `GameViewModel`, `AppContainer.kt`, `ChessForgeApp.kt`, `EndgameViewModel`, `GameUiState`, `CoachWriter`, `GameRecord`, `Line`, `TwinRepository.kt`, `StudyWindowsTest.kt`, `GameEntity.kt`, `LabViewModel`, `StudyActions`, `BoardInput`, `NotebookRepository`, `AppTest.kt`, `EndgameActions`, `MoveSoundTest.kt`, `.new`, `EndgameScreen.kt`, `Chessboard`, `Academy.kt`, `ChessboardTest.kt`, `Reading.kt`, `.parseUci`, `.parse`, `EnginePanel`, `BoardMarks`, `Twin`, `.play`, `CaptureScene.kt`, `Step`, `Look`, `OwnMarks.kt`, `StudyUi`, `OpeningsActions`, `PersistenceTest.kt`, `.lapse`, `reactionTo`, `TaskText.kt`, `Sight`, `TwoBoards`, `LabSource`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07803778445684843 - nodes in this community are weakly interconnected._