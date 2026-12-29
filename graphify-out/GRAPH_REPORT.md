# Graph Report - ChessForge (2026-12-29)

## Corpus Check
- 416 files · ~400,017 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 126 file(s) not represented in the graph (top: .xml 108, .ttf 5, .tsv 4)

## Summary
- 6939 nodes · 22644 edges · 391 communities (150 shown, 241 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1178 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `69fc8223`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Side
- Game
- Move
- GamePanels.kt
- ComputerLevel
- CoachWriter
- EngineLine
- Style
- CoachCard.kt
- MoveReview
- NoActions
- UciEngine
- PracticeViewModelTest
- ProgressScreen.kt
- Count
- Components.kt
- ImportViewModel.kt
- Measure
- Chessboard.kt
- ProgressViewModel.kt
- Sound
- Art
- Cause
- GameScreen.kt
- GameViewModel
- AppTest
- ChessForgeTheme
- ChessForgeApp.kt
- LabActions
- sounds.py
- Lesson
- ChessboardTest.kt
- BoardDrawing.kt
- Expressions.kt
- Academy.kt
- AppTest.kt
- ReviewRepository
- Cue
- EndgameViewModel
- Updater
- NewGameScreen.kt
- LabViewModel.kt
- Square
- LookBack.kt
- LanguagesTest.kt
- ScreensTest.kt
- Screens
- TrainScreen.kt
- SettingsScreen.kt
- TerminalState
- Outcome
- JournalEntry
- TiltedView
- EntryKind
- RecordViewModel.kt
- Storage
- Benchmarks.kt
- PiecePainter.kt
- Settings.kt
- TipFinder
- GameRecord
- planToday
- RetoldTest.kt
- TwinRepository.kt
- PlayWindowsTest.kt
- GameScreen
- .runTest
- Take
- Strategy
- StyledCharacterTest
- Piece
- Deed
- PositionTest
- UpdaterTest
- SoundsInAppTest.kt
- pieces.py
- CoachTest
- PersistenceTest.kt
- PracticeRepository
- GameUiState
- BoardTiltTest.kt
- .parseUci
- LabViewModel
- HootArtist
- MoveSoundTest.kt
- SoundPlayerTest.kt
- SoundPlayer.kt
- Chessboard
- MoveTree
- BoardInput
- Twin
- Trait
- Rig
- Call
- ColorThemesTest
- Version
- CaptureScene.kt
- UpdatesTest.kt
- .new
- NotebookRepository
- GameSoundsTest.kt
- StudyActions
- WindowsTest.kt
- RemindersTest.kt
- HomeScreen
- GameFiles.kt
- MainActivity.kt
- Reminders.kt
- .parse
- UpdateSettings
- CoachPanel.kt
- Installer.kt
- CoachWriterTest
- Mood
- EndgameActions
- .ui
- UciEngineTest
- BoardStyle
- RemindersInAppTest.kt
- Company.kt
- ProgressActions
- ReviewEntities.kt
- TeachingRepository.kt
- Appearance.kt
- PlayerModelTest
- ChessForge: assessment and plan
- TestGames
- MistakesScreen
- sample_people.py
- checks.yml
- steps
- UpdateJob.kt
- Reading.kt
- .parse
- ProfileTest
- .read
- EnginePanel
- LabViewModelTest
- README.md
- knowledge.yml
- release.yml
- ChessForgeApplication.kt
- UciMessage
- solve
- BackupFiles.kt
- NewGameTest.kt
- .of
- ReviewTest
- BoardColors
- EndReason
- HootAliveTest.kt
- Example
- Step
- StudyKind
- StudySoundsTest.kt
- Note
- OpeningsViewModel.kt
- Updates.kt
- DefaultLifecycleObserver
- OpeningWords
- TwinState
- .`a backup brings everything to another device`
- Studied
- Look
- Leanings.kt
- LabUi
- Reminders
- Ground
- RecordActions
- GameText.kt
- steps
- OwnMarks.kt
- BoardFactsTest
- .parse
- TwinStorageTest
- StudyWindowsTest.kt
- Opponent
- steps
- .leave
- PuzzleScore.kt
- Question
- Haul
- Theme.kt
- EndgameWindowsTest.kt
- tests
- .layout
- GameDrop.kt
- .lapse
- OpeningsTest
- StudyUi
- TaskText.kt
- .game
- OpeningsActions
- Portrait.kt
- StrategyTest
- PerftTest
- Roadmap
- VoiceTest
- .traits
- The player model
- Stage
- ColorTheme
- ForgeColors.kt
- .of
- WarmUpTest
- CaptureAnimation
- .tasks
- VariationsTest
- Studied
- LabPanel
- TaskTextTest.kt
- DragAndDropTarget
- hooks/knowledge.sh
- ReminderTime
- .game
- UpdateActions
- Usual.kt
- Temper
- Goal
- SideChoice
- murmur
- row

## God Nodes (most connected - your core abstractions)
1. `Move` - 303 edges
2. `Position` - 283 edges
3. `Side` - 265 edges
4. `Square` - 184 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 92 edges
8. `Art` - 91 edges
9. `EngineLine` - 89 edges
10. `Sound` - 88 edges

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

## Communities (391 total, 241 thin omitted)

### Community 0 - "Side"
Cohesion: 0.03
Nodes (48): Random, Phase, ENDGAME, MIDDLEGAME, OPENING, Quality, BEST, BLUNDER (+40 more)

### Community 1 - "Game"
Cohesion: 0.03
Nodes (35): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Coach, ComputerOpponent (+27 more)

### Community 2 - "Move"
Cohesion: 0.05
Nodes (35): Witness, captured(), Exchange, Structure, CastlingRights, IllegalMoveException, Move, Position (+27 more)

### Community 3 - "GamePanels.kt"
Cohesion: 0.09
Nodes (6): LicencesScreen(), write(), rememberCoachWriter(), forge(), ForgeBackground(), GameMetrics

### Community 4 - "ComputerLevel"
Cohesion: 0.04
Nodes (20): JournalTest, StudyStorageTest, TeachingStorageTest, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3 (+12 more)

### Community 5 - "CoachWriter"
Cohesion: 0.06
Nodes (18): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING, BoardMarks (+10 more)

### Community 6 - "EngineLine"
Cohesion: 0.05
Nodes (26): BundledEngineTest, WinChance, PonderTest, Counting, Indifferent, ChessEngine, EngineException, EngineLine (+18 more)

### Community 7 - "Style"
Cohesion: 0.05
Nodes (45): GameRepository, GameSummary, played(), GameStore, Style, ATTACKER, COUNTERATTACKER, DEFENDER (+37 more)

### Community 8 - "CoachCard.kt"
Cohesion: 0.04
Nodes (32): Finished(), Confetti(), isCalm(), Paper, Stars(), Meaning, CAREFUL, GOOD (+24 more)

### Community 9 - "MoveReview"
Cohesion: 0.05
Nodes (42): Advice, Alternative, Threat, captureBefore(), Capture, MoveReview, Memory, Fresh (+34 more)

### Community 11 - "UciEngine"
Cohesion: 0.06
Nodes (19): TeacherTest, Memory, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine (+11 more)

### Community 12 - "PracticeViewModelTest"
Cohesion: 0.06
Nodes (22): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+14 more)

### Community 13 - "ProgressScreen.kt"
Cohesion: 0.08
Nodes (48): Working here, CharacterCard(), tasteNumbers(), EvidenceScreen(), ExampleCard(), Pattern(), Abilities(), AdviceCard() (+40 more)

### Community 14 - "Count"
Cohesion: 0.05
Nodes (42): Problems, Entry, Sight, Blind, Open, Vision, VisionTask, Advice (+34 more)

### Community 15 - "Components.kt"
Cohesion: 0.06
Nodes (39): PgnProblem, EditorScreen(), Palette(), PaletteTile(), Next(), reason(), Found(), ImportScreen() (+31 more)

### Community 16 - "ImportViewModel.kt"
Cohesion: 0.05
Nodes (10): PgnGame, PgnReader, Node, Reader, PgnReaderTest, ImportTest, BuildHostEngine, FetchNetwork (+2 more)

### Community 17 - "Measure"
Cohesion: 0.05
Nodes (49): Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+41 more)

### Community 18 - "Chessboard.kt"
Cohesion: 0.04
Nodes (12): column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart(), slotAt() (+4 more)

### Community 19 - "ProgressViewModel.kt"
Cohesion: 0.05
Nodes (37): Academy, Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE (+29 more)

### Community 20 - "Sound"
Cohesion: 0.05
Nodes (44): clockSound(), Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+36 more)

### Community 21 - "Art"
Cohesion: 0.04
Nodes (55): draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished(), View, FRIENDS (+47 more)

### Community 22 - "Cause"
Cohesion: 0.07
Nodes (28): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+20 more)

### Community 23 - "GameScreen.kt"
Cohesion: 0.06
Nodes (25): LabDialog, COMMENT, SAVE, LabHeader(), LabMenu(), LabScreen(), title(), item() (+17 more)

### Community 24 - "GameViewModel"
Cohesion: 0.06
Nodes (8): GameSession, GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 26 - "ChessForgeTheme"
Cohesion: 0.07
Nodes (7): PrivacyTest, ThemeGalleryTest, Bar, ChartsTest, CapturePreviewTest, TiltedBoardTest, ChessForgeTheme()

### Community 27 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (30): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+22 more)

### Community 28 - "LabActions"
Cohesion: 0.06
Nodes (3): LabActions, LabWindowsTest, NoActions

### Community 29 - "sounds.py"
Cohesion: 0.06
Nodes (35): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+27 more)

### Community 30 - "Lesson"
Cohesion: 0.09
Nodes (21): AcademyActions, Course, Lesson, readCourse(), NextLesson, nextLesson(), CatchUp, Continue (+13 more)

### Community 32 - "BoardDrawing.kt"
Cohesion: 0.06
Nodes (10): checkGlow(), colorOf(), contrastTo(), coordinates(), ground(), outline(), piece(), squares() (+2 more)

### Community 33 - "Expressions.kt"
Cohesion: 0.08
Nodes (12): hintActs(), isHeard(), opening(), overviewActs(), resultActs(), toOwnMove(), toTheirMove(), whileWaiting() (+4 more)

### Community 34 - "Academy.kt"
Cohesion: 0.08
Nodes (23): Shelf, Pointers, readPointers(), readStep(), readSteps(), readTold(), Find, Show (+15 more)

### Community 36 - "ReviewRepository"
Cohesion: 0.11
Nodes (10): ReviewDao, decodeLines(), encodeLines(), movesText(), readable(), ReviewRepository, toEntity(), GameDecisions (+2 more)

### Community 37 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 38 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 39 - "Updater"
Cohesion: 0.10
Nodes (16): Release, ReleaseFeed, Surroundings, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY (+8 more)

### Community 40 - "NewGameScreen.kt"
Cohesion: 0.11
Nodes (18): WhoAreYou(), Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice() (+10 more)

### Community 41 - "LabViewModel.kt"
Cohesion: 0.11
Nodes (13): NamedOpening, OpeningNames, Continuation, OpeningTree, NamedVariation, Variations, Famous, OpeningTreeTest (+5 more)

### Community 42 - "Square"
Cohesion: 0.14
Nodes (32): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+24 more)

### Community 43 - "LookBack.kt"
Cohesion: 0.10
Nodes (8): change(), LookBack, Span, MONTH, WEEK, Stretch, LookBackTest, firstDayOfWeek()

### Community 44 - "LanguagesTest.kt"
Cohesion: 0.11
Nodes (3): Languages, TestApplication, LanguagesTest

### Community 45 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 46 - "Screens"
Cohesion: 0.11
Nodes (16): AppContainer, Past, actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination() (+8 more)

### Community 47 - "TrainScreen.kt"
Cohesion: 0.11
Nodes (16): TrainActions, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), InTheHead(), percent() (+8 more)

### Community 48 - "SettingsScreen.kt"
Cohesion: 0.16
Nodes (28): AppLanguage, BENGALI, ENGLISH, SYSTEM, Settings, Angle(), BoardSection(), Captures() (+20 more)

### Community 49 - "TerminalState"
Cohesion: 0.08
Nodes (10): TerminalState, Checkmate, InsufficientMaterial, Stalemate, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`(), EndgamesTest (+2 more)

### Community 50 - "Outcome"
Cohesion: 0.13
Nodes (12): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+4 more)

### Community 51 - "JournalEntry"
Cohesion: 0.12
Nodes (6): JournalDao, JournalEntity, JournalEntry, JournalRepository, RatingEntity, EntryViewModel

### Community 52 - "TiltedView"
Cohesion: 0.12
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 53 - "EntryKind"
Cohesion: 0.08
Nodes (13): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+5 more)

### Community 54 - "RecordViewModel.kt"
Cohesion: 0.10
Nodes (8): Rating, diary(), Knowledge, MonthPoint, RecordUi, RecordViewModel, Everything, RecordTest

### Community 55 - "Storage"
Cohesion: 0.09
Nodes (3): ChessForgeDatabase, GameDao, Storage

### Community 56 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 57 - "PiecePainter.kt"
Cohesion: 0.09
Nodes (12): BoardPalette, PieceSet, CLASSIC, PRINT, SOFT, STAUNTON, shaded(), CarvedPieces (+4 more)

### Community 58 - "Settings.kt"
Cohesion: 0.07
Nodes (17): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, PieceStyle, CLASSIC (+9 more)

### Community 59 - "TipFinder"
Cohesion: 0.13
Nodes (3): LapseFinder, TipFinder, WarmUp

### Community 61 - "planToday"
Cohesion: 0.10
Nodes (24): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+16 more)

### Community 62 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 63 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 64 - "PlayWindowsTest.kt"
Cohesion: 0.14
Nodes (8): DrawOffer, PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 65 - "GameScreen"
Cohesion: 0.17
Nodes (14): GameHeader(), GameMenu(), GameParts, GameScreen(), handleShortcut(), rememberResultShown(), settledOrientation(), chooseGameLayout() (+6 more)

### Community 66 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 67 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 68 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 69 - "StyledCharacterTest"
Cohesion: 0.12
Nodes (4): Ambushes, Entry, AmbushTest, StyledCharacterTest

### Community 70 - "Piece"
Cohesion: 0.09
Nodes (21): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+13 more)

### Community 71 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 75 - "pieces.py"
Cohesion: 0.13
Nodes (15): bishop(), box(), closed(), cut(), foot(), king(), knight(), lathe() (+7 more)

### Community 76 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 77 - "PersistenceTest.kt"
Cohesion: 0.12
Nodes (22): mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary(), words() (+14 more)

### Community 78 - "PracticeRepository"
Cohesion: 0.14
Nodes (5): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity, PracticeRepository

### Community 79 - "GameUiState"
Cohesion: 0.16
Nodes (23): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), MoveCell(), MoveRow() (+15 more)

### Community 80 - "BoardTiltTest.kt"
Cohesion: 0.16
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 81 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 82 - "LabViewModel"
Cohesion: 0.12
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 83 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 86 - "SoundPlayer.kt"
Cohesion: 0.11
Nodes (3): isPhoneHushed(), BroadcastReceiver, SoundPlayer

### Community 87 - "Chessboard"
Cohesion: 0.16
Nodes (8): arrows(), rings(), BoardDiagram(), boardView(), Chessboard(), rememberTableArtist(), TableArtist, Standing

### Community 88 - "MoveTree"
Cohesion: 0.13
Nodes (4): MoveTree, Pgn, Branch, NotebookTest

### Community 90 - "Twin"
Cohesion: 0.13
Nodes (9): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Choice (+1 more)

### Community 91 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 93 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 95 - "Version"
Cohesion: 0.14
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 96 - "CaptureScene.kt"
Cohesion: 0.21
Nodes (12): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+4 more)

### Community 98 - ".new"
Cohesion: 0.23
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 99 - "NotebookRepository"
Cohesion: 0.19
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 102 - "WindowsTest.kt"
Cohesion: 0.14
Nodes (3): untranslated(), Window, WindowsTest

### Community 104 - "HomeScreen"
Cohesion: 0.18
Nodes (12): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+4 more)

### Community 107 - "Reminders.kt"
Cohesion: 0.13
Nodes (11): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+3 more)

### Community 109 - "UpdateSettings"
Cohesion: 0.14
Nodes (18): UpdateMode, AUTOMATIC, OFF, TELL, UpdateState, Checking, Arrival, AFTER_PERMISSION (+10 more)

### Community 110 - "CoachPanel.kt"
Cohesion: 0.22
Nodes (19): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+11 more)

### Community 111 - "Installer.kt"
Cohesion: 0.11
Nodes (7): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver

### Community 113 - "Mood"
Cohesion: 0.08
Nodes (25): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+17 more)

### Community 114 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 116 - "UciEngineTest"
Cohesion: 0.21
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 119 - "Company.kt"
Cohesion: 0.15
Nodes (5): Company(), Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 121 - "ReviewEntities.kt"
Cohesion: 0.20
Nodes (8): GameEntity, CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity

### Community 122 - "TeachingRepository.kt"
Cohesion: 0.19
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 123 - "Appearance.kt"
Cohesion: 0.11
Nodes (21): Notation, FIGURINES, LETTERS, palette(), toBoardStyle(), toCaptureStyle(), toDetail(), toPieceSet() (+13 more)

### Community 125 - "ChessForge: assessment and plan"
Cohesion: 0.09
Nodes (22): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 6. AI coaching architecture, 7. Player data model, 8. Responsive design, 9. Development milestones (+14 more)

### Community 127 - "MistakesScreen"
Cohesion: 0.16
Nodes (5): PracticeRoute, MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 128 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 129 - "checks.yml"
Cohesion: 0.10
Nodes (20): concurrency, cancel-in-progress, group, defaults, run, jobs, map, name (+12 more)

### Community 130 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 132 - "Reading.kt"
Cohesion: 0.23
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 134 - "ProfileTest"
Cohesion: 0.25
Nodes (5): `a translated text names the same squares and moves, and none is left in English`(), lines(), parts(), `positions, moves and everything else that is no text are the same in every language`(), ProfileTest

### Community 136 - "EnginePanel"
Cohesion: 0.18
Nodes (16): color(), ContinuationRow(), EnginePanel(), EngineRow(), line(), MovesPanel(), MoveToken(), OpeningPanel() (+8 more)

### Community 138 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Build, ChessForge, Knowledge base, Languages, Layout, Licences (+4 more)

### Community 139 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 140 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 141 - "ChessForgeApplication.kt"
Cohesion: 0.17
Nodes (4): ChessForgeApplication, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 142 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 143 - "solve"
Cohesion: 0.31
Nodes (17): StudyState, Loading, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`() (+9 more)

### Community 144 - "BackupFiles.kt"
Cohesion: 0.13
Nodes (6): rememberSaveEverything(), BackupContents, BackupException, Problem, NEWER, UNREADABLE

### Community 146 - ".of"
Cohesion: 0.20
Nodes (15): isOpenFile(), isPassedPawn(), MoveFact, ActivatesKing, Attacks, Castles, Develops, GivesCheck (+7 more)

### Community 148 - "BoardColors"
Cohesion: 0.12
Nodes (17): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, HEATHER, HIGH_CONTRAST, MARBLE (+9 more)

### Community 149 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 151 - "Example"
Cohesion: 0.18
Nodes (6): ExampleRow, Example, Claim, Counted, Mistake, EvidenceViewModel

### Community 153 - "StudyKind"
Cohesion: 0.12
Nodes (16): Result, StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON (+8 more)

### Community 155 - "Note"
Cohesion: 0.21
Nodes (4): EditorRoute, NotesActions, Note, NotesActions

### Community 156 - "OpeningsViewModel.kt"
Cohesion: 0.24
Nodes (4): RepertoireLine, KeptLine, OpeningsUi, OpeningsViewModel

### Community 162 - "Studied"
Cohesion: 0.25
Nodes (9): dueLessons(), Studied, AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage() (+1 more)

### Community 163 - "Look"
Cohesion: 0.13
Nodes (15): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+7 more)

### Community 164 - "Leanings.kt"
Cohesion: 0.34
Nodes (10): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+2 more)

### Community 165 - "LabUi"
Cohesion: 0.30
Nodes (4): reactionTo(), EngineUi, LabUi, CompanyTest

### Community 167 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 169 - "GameText.kt"
Cohesion: 0.32
Nodes (12): drawOffer(), notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+4 more)

### Community 170 - "steps"
Cohesion: 0.18
Nodes (14): FOLDERS, TASK, steps, env, if, name, run, uses (+6 more)

### Community 176 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 177 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 179 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 180 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 181 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 184 - "tests"
Cohesion: 0.17
Nodes (12): folders, key, part, task, tests, include, fail-fast, matrix (+4 more)

### Community 186 - "GameDrop.kt"
Cohesion: 0.25
Nodes (3): GameDrop(), mayBeGames(), toIntent()

### Community 189 - "StudyUi"
Cohesion: 0.31
Nodes (8): buttons(), helpLabel(), marks(), StudyHeader(), studyName(), StudyScreen(), Ready, StudyUi

### Community 190 - "TaskText.kt"
Cohesion: 0.24
Nodes (9): blindWords(), hint(), pieces(), placeWords(), taskWords(), toMoveNotation(), MoveNotation, FIGURINES (+1 more)

### Community 196 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (built), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 199 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 200 - "Stage"
Cohesion: 0.22
Nodes (9): Stage, AlmostRight, Checking, Done, Predicting, Reading, Sure, Thinking (+1 more)

### Community 201 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 205 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 208 - "Studied"
Cohesion: 0.39
Nodes (8): check(), main(), readSamples(), Sample, Score, score(), Studied, study()

### Community 210 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 213 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 214 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 218 - "Usual.kt"
Cohesion: 0.70
Nodes (3): chances(), normalise(), Usual

### Community 219 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 220 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 221 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

## Knowledge Gaps
- **685 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+680 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1446 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **241 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `Game`, `Move`, `GamePanels.kt`, `ComputerLevel`, `CoachWriter`, `EngineLine`, `Style`, `MoveReview`, `UciEngine`, `PracticeViewModelTest`, `Count`, `ImportViewModel.kt`, `Chessboard.kt`, `GameScreen.kt`, `GameViewModel`, `ChessForgeTheme`, `ChessForgeApp.kt`, `LabActions`, `ChessboardTest.kt`, `BoardDrawing.kt`, `Expressions.kt`, `Academy.kt`, `AppTest.kt`, `NewGameScreen.kt`, `LabViewModel.kt`, `Square`, `ScreensTest.kt`, `SettingsScreen.kt`, `TerminalState`, `TiltedView`, `Storage`, `TipFinder`, `PlayWindowsTest.kt`, `GameScreen`, `.runTest`, `StyledCharacterTest`, `Piece`, `CoachTest`, `PersistenceTest.kt`, `GameUiState`, `BoardTiltTest.kt`, `MoveSoundTest.kt`, `Chessboard`, `CaptureScene.kt`, `.new`, `NotebookRepository`, `GameSoundsTest.kt`, `GameFiles.kt`, `.parse`, `CoachPanel.kt`, `.ui`, `BoardStyle`, `RemindersInAppTest.kt`, `ReviewEntities.kt`, `Reading.kt`, `ProfileTest`, `.read`, `LabViewModelTest`, `.of`, `EndReason`, `Step`, `OpeningsViewModel.kt`, `Look`, `LabUi`, `GameText.kt`, `TaskText.kt`, `StrategyTest`, `Studied`, `SideChoice`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _685 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Side` be split into smaller, more focused modules?**
  _Cohesion score 0.03283148920732813 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `Side`, `Game`, `GamePanels.kt`, `ComputerLevel`, `CoachWriter`, `EngineLine`, `MoveReview`, `NoActions`, `UciEngine`, `PracticeViewModelTest`, `Count`, `ImportViewModel.kt`, `Chessboard.kt`, `GameScreen.kt`, `GameViewModel`, `ChessForgeTheme`, `ChessForgeApp.kt`, `LabActions`, `ChessboardTest.kt`, `Academy.kt`, `AppTest.kt`, `ReviewRepository`, `EndgameViewModel`, `NewGameScreen.kt`, `LabViewModel.kt`, `Square`, `TerminalState`, `TipFinder`, `TwinRepository.kt`, `StyledCharacterTest`, `PersistenceTest.kt`, `GameUiState`, `BoardTiltTest.kt`, `.parseUci`, `LabViewModel`, `MoveSoundTest.kt`, `Chessboard`, `MoveTree`, `BoardInput`, `Twin`, `CaptureScene.kt`, `.new`, `NotebookRepository`, `StudyActions`, `EndgameActions`, `BoardStyle`, `Reading.kt`, `.parse`, `EnginePanel`, `.of`, `Step`, `OpeningsViewModel.kt`, `Look`, `LabUi`, `OwnMarks.kt`, `StudyWindowsTest.kt`, `PuzzleScore.kt`, `EndgameWindowsTest.kt`, `.lapse`, `StudyUi`, `TaskText.kt`, `OpeningsActions`, `Stage`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.03446630888491354 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `Side`, `Game`, `GamePanels.kt`, `ComputerLevel`, `CoachWriter`, `EngineLine`, `Style`, `MoveReview`, `UciEngine`, `PracticeViewModelTest`, `Count`, `Components.kt`, `ImportViewModel.kt`, `Chessboard.kt`, `ChessForgeTheme`, `ChessForgeApp.kt`, `LabActions`, `ChessboardTest.kt`, `Academy.kt`, `LabViewModel.kt`, `Square`, `ScreensTest.kt`, `SettingsScreen.kt`, `TerminalState`, `JournalEntry`, `TipFinder`, `GameRecord`, `RetoldTest.kt`, `StyledCharacterTest`, `Piece`, `CoachTest`, `PersistenceTest.kt`, `PracticeRepository`, `GameUiState`, `BoardTiltTest.kt`, `MoveSoundTest.kt`, `Chessboard`, `MoveTree`, `BoardInput`, `Twin`, `CaptureScene.kt`, `.new`, `.parse`, `CoachWriterTest`, `BoardStyle`, `TestGames`, `.parse`, `EnginePanel`, `.of`, `ReviewTest`, `Step`, `LabUi`, `.lapse`, `StudyUi`, `TaskText.kt`, `PerftTest`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.04657661853749418 - nodes in this community are weakly interconnected._