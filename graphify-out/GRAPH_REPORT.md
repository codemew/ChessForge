# Graph Report - ChessForge (2026-12-30)

## Corpus Check
- 424 files · ~408,200 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 126 file(s) not represented in the graph (top: .xml 108, .ttf 5, .tsv 4)

## Summary
- 7109 nodes · 23081 edges · 416 communities (161 shown, 255 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1199 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `92b7c3fc`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Move
- EngineLine
- GamePanels.kt
- Random
- Game
- MoveReview
- Lesson
- AppContainer.kt
- Step
- ReviewRepository
- Cause
- Art
- NoActions
- Charts.kt
- ProgressScreen.kt
- Storage
- Measure
- PracticeViewModelTest
- AppTest.kt
- Reading.kt
- Style
- assertthat
- Sound
- Chessboard.kt
- Components.kt
- ChessForgeApp.kt
- AppTest
- sounds.py
- PracticeViewModel
- SoundsInAppTest.kt
- ChessForgeTheme
- LabActions
- GameUiState
- .describe
- JournalEntry
- Updater
- pieces.py
- Cue
- Expressions.kt
- PlayWindowsTest.kt
- Settings.kt
- GameRecord
- LanguagesTest.kt
- LabViewModel.kt
- Chessboard
- TiltedView
- PieceMaterial
- JournalRepository
- GameReview
- Outcome
- SettingsScreen.kt
- EvidenceScreen.kt
- Line
- .runTest
- Count
- RetoldTest.kt
- Take
- GameScreen
- Square
- Screens
- GameEntity.kt
- Appearance.kt
- ComputerLevel
- LabViewModel
- GameSession
- Deed
- PositionTest
- UpdaterTest
- MainActivity.kt
- Coaching
- PiecePainter.kt
- CoachTest
- .parseUci
- Piece
- HootArtist
- MoveSoundTest.kt
- EndgameActions
- TrainScreen.kt
- NotebookRepository
- Trait
- AcademyScreen.kt
- StudyActions
- Mood
- BoardTiltTest.kt
- Rig
- Call
- .leave
- ChessForgeApplication.kt
- PracticeRepository
- Installer.kt
- Version
- CaptureScene.kt
- .parse
- .new
- .ui
- TwinRepository
- GameSoundsTest.kt
- boards.py
- RemindersTest.kt
- Analyst
- Strategy
- NewGameScreen.kt
- BoardInput
- CoachWriterTest
- SoundPlayer.kt
- ProgressActions
- HomeScreen
- GameFiles.kt
- BoardColors
- Twin
- ChartsTest.kt
- ReminderMode
- SettingsRepository
- steps
- UpdatesTest.kt
- GameDrop.kt
- BoardSurface.kt
- BuildHostEngine
- Coach
- ChessForge: assessment and plan
- steps
- ReminderUi.kt
- .load
- CaptureSceneTest.kt
- Reminders.kt
- .parse
- LabViewModelTest
- GameViewModel
- checks.yml
- SoundsInAppTest
- LabWindowsTest
- solve
- knowledge.yml
- release.yml
- MistakesActions
- Benchmarks.kt
- BoardSurfaceTest.kt
- HootAliveTest.kt
- UciMessage
- StudyUi
- RecordTest
- UpdateUi.kt
- AmbushCardTest.kt
- Phrasebook
- Journey.kt
- bitmap
- sample_people.py
- StyledCharacterTest
- ReviewTest
- createcomposerule
- BoardDrawing.kt
- SoundPlayerTest
- WindowsTest
- TwinState
- OpeningsScreen.kt
- Updates.kt
- PieceContrastTest.kt
- .run
- .`a backup brings everything to another device`
- Leanings.kt
- StudyKind
- Reminders
- PersistenceTest.kt
- Ground
- TestGames
- BoardGalleryTest.kt
- BoardFactsTest
- LapseFinder
- .game
- OwnMarks.kt
- SoundPlayer
- TiltedBoardTest
- BackupFiles.kt
- RecordActions
- README.md
- .parse
- TwinStorageTest
- ProfileTest
- Opponent
- EndgameWindowsTest.kt
- steps
- PieceShadowsTest.kt
- ColorThemesTest
- VoiceTest
- OpeningsActions
- PuzzleScore.kt
- Question
- Quality
- Haul
- findTips
- reactionTo
- CapturePreviewTest.kt
- .layout
- .lapse
- .read
- OpeningsTest
- Stage
- .game
- BoardPaletteTest.kt
- JournalTheme
- Phase
- Portrait.kt
- CoachState
- Roadmap
- LibraryViewModel
- FakeDevice
- .lookAhead
- WarmUpTest
- .write
- PerftTest
- .traits
- ReminderJob.kt
- .of
- .import
- .load
- .tasks
- TrapsTest
- VariationsTest
- ThemeGalleryTest.kt
- include
- ChessForge
- Hinges.kt
- PgnGame
- NotebookTest.kt
- TranslationTest.kt
- LabPanel
- passages
- TaskTextTest.kt
- material
- UpdateActions
- hooks/knowledge.sh
- Degree
- JournalThemesTest
- Kind
- ReminderTime
- .game
- UpdateProblem
- PrivacyTest.kt
- Usual.kt
- Arrival
- Temper
- Goal
- Question
- AmbushStage
- SideChoice
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 303 edges
2. `Position` - 283 edges
3. `Side` - 267 edges
4. `Square` - 188 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 92 edges
8. `Art` - 91 edges
9. `EngineLine` - 89 edges
10. `Sound` - 88 edges

## Surprising Connections (you probably didn't know these)
- `Chess Twin` --references--> `Profile`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Profile.kt
- `Prepared: language-model text` --references--> `Findings`  [INFERRED]
  docs/ASSESSMENT.md → ui/coach/src/main/kotlin/com/chessforge/coach/Storyteller.kt
- `2. Application architecture` --references--> `AppContainer`  [INFERRED]
  docs/ASSESSMENT.md → app/src/main/kotlin/com/chessforge/app/AppContainer.kt
- `Languages` --references--> `AppContainer`  [INFERRED]
  docs/ASSESSMENT.md → app/src/main/kotlin/com/chessforge/app/AppContainer.kt
- `Working here` --references--> `Random`  [INFERRED]
  CLAUDE.md → app/src/test/kotlin/com/chessforge/app/AppTest.kt

## Import Cycles
- None detected.

## Communities (416 total, 255 thin omitted)

### Community 0 - "Move"
Cohesion: 0.03
Nodes (71): captureBefore(), Witness, Standing, captured(), Exchange, material(), Capture, isOpenFile() (+63 more)

### Community 1 - "EngineLine"
Cohesion: 0.03
Nodes (31): WinChance, PonderTest, Counting, BackupContents, JournalTest, Indifferent, ChessEngine, EngineException (+23 more)

### Community 2 - "GamePanels.kt"
Cohesion: 0.06
Nodes (29): LabHeader(), LabMenu(), LabScreen(), title(), buttons(), helpLabel(), marks(), StudyHeader() (+21 more)

### Community 3 - "Random"
Cohesion: 0.04
Nodes (35): BundledEngineTest, Random, SearchLimits, EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings (+27 more)

### Community 4 - "Game"
Cohesion: 0.04
Nodes (46): Advice, Alternative, Threat, Memory, Fresh, Teacher, Thought, BeenHere (+38 more)

### Community 5 - "MoveReview"
Cohesion: 0.05
Nodes (21): MoveReview, BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, CoachWriter (+13 more)

### Community 6 - "Lesson"
Cohesion: 0.05
Nodes (51): AcademyActions, StudyStorageTest, Academy, Course, Lesson, Level, ADVANCED, BEGINNER (+43 more)

### Community 7 - "AppContainer.kt"
Cohesion: 0.05
Nodes (33): RepertoireLine, OpeningWords, Problems, depth(), Try, accuracy(), calibration(), Confidence (+25 more)

### Community 8 - "Step"
Cohesion: 0.05
Nodes (49): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+41 more)

### Community 9 - "ReviewRepository"
Cohesion: 0.06
Nodes (18): CountRow, ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow (+10 more)

### Community 10 - "Cause"
Cohesion: 0.05
Nodes (44): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+36 more)

### Community 11 - "Art"
Cohesion: 0.03
Nodes (58): draggable(), GameCard(), LibraryScreen(), outcomeArt(), Fallen(), GameOver(), Numbers(), resultArt() (+50 more)

### Community 13 - "Charts.kt"
Cohesion: 0.05
Nodes (22): column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart(), slotAt() (+14 more)

### Community 14 - "ProgressScreen.kt"
Cohesion: 0.08
Nodes (44): Working here, Estimate, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+36 more)

### Community 15 - "Storage"
Cohesion: 0.05
Nodes (13): ChessForgeDatabase, GameDao, GameRepository, played(), Storage, StorageQueue, TeachingRepository, Stored (+5 more)

### Community 16 - "Measure"
Cohesion: 0.05
Nodes (52): Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+44 more)

### Community 17 - "PracticeViewModelTest"
Cohesion: 0.06
Nodes (14): PracticeViewModelTest, EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE (+6 more)

### Community 18 - "AppTest.kt"
Cohesion: 0.04
Nodes (15): TestApplication, ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+7 more)

### Community 19 - "Reading.kt"
Cohesion: 0.07
Nodes (29): isMated(), isMating(), Observation, GameCounts, advanced(), Decision, earlyQueen(), hasShieldedKing() (+21 more)

### Community 20 - "Style"
Cohesion: 0.06
Nodes (37): GameSummary, Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER (+29 more)

### Community 21 - "assertthat"
Cohesion: 0.06
Nodes (7): Evaluated, Fen, San, OpeningNames, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`()

### Community 22 - "Sound"
Cohesion: 0.05
Nodes (44): clockSound(), Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+36 more)

### Community 23 - "Chessboard.kt"
Cohesion: 0.04
Nodes (6): AngleSlider(), Gaze, Hoot(), isTested(), towards(), call()

### Community 24 - "Components.kt"
Cohesion: 0.07
Nodes (24): PgnProblem, EditorScreen(), Palette(), PaletteTile(), Found(), ImportScreen(), problem(), WhoAreYou() (+16 more)

### Community 25 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (29): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+21 more)

### Community 27 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 28 - "PracticeViewModel"
Cohesion: 0.07
Nodes (20): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+12 more)

### Community 29 - "SoundsInAppTest.kt"
Cohesion: 0.07
Nodes (6): RemindersInAppTest, SoundMode, ALL, GAME, OFF, NewGameTest

### Community 30 - "ChessForgeTheme"
Cohesion: 0.11
Nodes (3): BoardStyle, ChessboardTest, ChessForgeTheme()

### Community 31 - "LabActions"
Cohesion: 0.07
Nodes (10): LabActions, color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel() (+2 more)

### Community 32 - "GameUiState"
Cohesion: 0.13
Nodes (39): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+31 more)

### Community 33 - ".describe"
Cohesion: 0.09
Nodes (10): change(), Diary, LookBack, Span, MONTH, WEEK, Stretch, startOfDay() (+2 more)

### Community 34 - "JournalEntry"
Cohesion: 0.08
Nodes (19): JournalActions, EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+11 more)

### Community 35 - "Updater"
Cohesion: 0.11
Nodes (12): Release, ReleaseFeed, Surroundings, Updater, UpdateState, Available, Checking, Downloading (+4 more)

### Community 36 - "pieces.py"
Cohesion: 0.08
Nodes (23): bishop(), box(), closed(), cut(), encoded(), foot(), king(), knight() (+15 more)

### Community 37 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 38 - "Expressions.kt"
Cohesion: 0.10
Nodes (9): isHeard(), opening(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction, reactionTo() (+1 more)

### Community 39 - "PlayWindowsTest.kt"
Cohesion: 0.11
Nodes (13): TwoPlayers, Seating, FACE_TO_FACE, FIXED, TURNS, TimeControl, PlayWindowsTest, WindowsCoachTest (+5 more)

### Community 40 - "Settings.kt"
Cohesion: 0.05
Nodes (31): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT (+23 more)

### Community 41 - "GameRecord"
Cohesion: 0.14
Nodes (4): decodeLines(), encodeLines(), ReviewStorageTest, GameRecord

### Community 42 - "LanguagesTest.kt"
Cohesion: 0.11
Nodes (6): Languages, LanguagesTest, AppLanguage, BENGALI, ENGLISH, SYSTEM

### Community 43 - "LabViewModel.kt"
Cohesion: 0.12
Nodes (13): NamedOpening, positionKey(), Continuation, OpeningTree, NamedVariation, Variations, Famous, OpeningTreeTest (+5 more)

### Community 44 - "Chessboard"
Cohesion: 0.11
Nodes (8): arrows(), rings(), BoardDiagram(), boardView(), Chessboard(), rememberTableArtist(), TableArtist, Standing

### Community 45 - "TiltedView"
Cohesion: 0.13
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 46 - "PieceMaterial"
Cohesion: 0.07
Nodes (31): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+23 more)

### Community 47 - "JournalRepository"
Cohesion: 0.12
Nodes (8): JournalDao, JournalEntity, JournalRepository, Rating, RatingEntity, diary(), RecordViewModel, Everything

### Community 48 - "GameReview"
Cohesion: 0.09
Nodes (12): GameReview, main(), check(), decisions(), decode(), encode(), main(), RatedGame (+4 more)

### Community 49 - "Outcome"
Cohesion: 0.13
Nodes (10): LessonEntity, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN, WITH_HELP (+2 more)

### Community 50 - "SettingsScreen.kt"
Cohesion: 0.19
Nodes (21): Settings, Angle(), Boards(), BoardSection(), Captures(), Choices(), CoachSection(), ForgetPlayer() (+13 more)

### Community 51 - "EvidenceScreen.kt"
Cohesion: 0.09
Nodes (8): gameTitle(), Unfinished(), EvidenceScreen(), ExampleCard(), Pattern(), EntryCard(), MistakesScreen(), style()

### Community 52 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 53 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 54 - "Count"
Cohesion: 0.11
Nodes (20): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+12 more)

### Community 55 - "RetoldTest.kt"
Cohesion: 0.11
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 56 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 57 - "GameScreen"
Cohesion: 0.18
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 58 - "Square"
Cohesion: 0.15
Nodes (3): TipFinder, WarmUp, Square

### Community 59 - "Screens"
Cohesion: 0.14
Nodes (14): AppContainer, Past, BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, EntryDestination(), GameDestination() (+6 more)

### Community 60 - "GameEntity.kt"
Cohesion: 0.09
Nodes (25): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 61 - "Appearance.kt"
Cohesion: 0.08
Nodes (31): Notation, FIGURINES, LETTERS, palette(), toBoardStyle(), toCaptureStyle(), toColorTheme(), toDetail() (+23 more)

### Community 62 - "ComputerLevel"
Cohesion: 0.07
Nodes (18): TeachingStorageTest, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5 (+10 more)

### Community 63 - "LabViewModel"
Cohesion: 0.11
Nodes (7): EngineUi, LabSource, Played, Saved, Setup, LabUi, LabViewModel

### Community 64 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 65 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 69 - "Coaching"
Cohesion: 0.12
Nodes (19): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, resultActs(), drawOffer() (+11 more)

### Community 70 - "PiecePainter.kt"
Cohesion: 0.15
Nodes (7): CarvedPieces, CarvedSet, CarvedView, MaterialSample(), PieceDrawings, piecePainter(), rememberCarvedPieces()

### Community 71 - "CoachTest"
Cohesion: 0.22
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 72 - ".parseUci"
Cohesion: 0.19
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 73 - "Piece"
Cohesion: 0.10
Nodes (20): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+12 more)

### Community 74 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 76 - "EndgameActions"
Cohesion: 0.11
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 77 - "TrainScreen.kt"
Cohesion: 0.16
Nodes (9): TrainActions, InTheHead(), percent(), Puzzles(), Themes(), Thinking(), TrainActions, TrainScreen() (+1 more)

### Community 78 - "NotebookRepository"
Cohesion: 0.17
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 79 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 80 - "AcademyScreen.kt"
Cohesion: 0.17
Nodes (16): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), TwinCard() (+8 more)

### Community 82 - "Mood"
Cohesion: 0.07
Nodes (28): hintActs(), overviewActs(), reviewActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING (+20 more)

### Community 83 - "BoardTiltTest.kt"
Cohesion: 0.17
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 85 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 86 - ".leave"
Cohesion: 0.11
Nodes (6): EditorRoute, EntryActions, NotesActions, Note, NotesActions, EntryActions

### Community 87 - "ChessForgeApplication.kt"
Cohesion: 0.11
Nodes (9): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner (+1 more)

### Community 88 - "PracticeRepository"
Cohesion: 0.16
Nodes (5): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity, PracticeRepository

### Community 89 - "Installer.kt"
Cohesion: 0.11
Nodes (8): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver, BroadcastReceiver

### Community 90 - "Version"
Cohesion: 0.14
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 91 - "CaptureScene.kt"
Cohesion: 0.21
Nodes (12): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+4 more)

### Community 92 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 93 - ".new"
Cohesion: 0.23
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 94 - ".ui"
Cohesion: 0.29
Nodes (3): Seen, reactionTo(), ExpressionsTest

### Community 95 - "TwinRepository"
Cohesion: 0.16
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 97 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 99 - "Analyst"
Cohesion: 0.15
Nodes (8): Analyst, Key, Effort, LIVE, REVIEW, THREAT, TeacherTest, Memory

### Community 100 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 101 - "NewGameScreen.kt"
Cohesion: 0.21
Nodes (17): item(), Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice() (+9 more)

### Community 105 - "ProgressActions"
Cohesion: 0.09
Nodes (3): EvidenceRoute, PracticeRoute, ProgressActions

### Community 106 - "HomeScreen"
Cohesion: 0.19
Nodes (12): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+4 more)

### Community 108 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 109 - "Twin"
Cohesion: 0.14
Nodes (8): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Twin

### Community 110 - "ChartsTest.kt"
Cohesion: 0.13
Nodes (3): Bar, ChartsTest, ComponentSoundsTest

### Community 111 - "ReminderMode"
Cohesion: 0.15
Nodes (11): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+3 more)

### Community 112 - "SettingsRepository"
Cohesion: 0.13
Nodes (4): SettingsRepository, Keys, ProgressViewModel, SettingsViewModel

### Community 113 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 115 - "GameDrop.kt"
Cohesion: 0.14
Nodes (8): GameDrop(), mayBeGames(), toIntent(), colors(), ColorThemeSample(), forge(), Tint, turned()

### Community 116 - "BoardSurface.kt"
Cohesion: 0.16
Nodes (4): BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 118 - "Coach"
Cohesion: 0.16
Nodes (4): Coach, ComputerOpponent, Talk, Warning

### Community 119 - "ChessForge: assessment and plan"
Cohesion: 0.09
Nodes (22): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 6. AI coaching architecture, 7. Player data model, 8. Responsive design, 9. Development milestones (+14 more)

### Community 120 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 121 - "ReminderUi.kt"
Cohesion: 0.15
Nodes (5): playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write()

### Community 122 - ".load"
Cohesion: 0.16
Nodes (3): Shelf, Translated, readFile()

### Community 128 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 131 - "solve"
Cohesion: 0.29
Nodes (18): StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`() (+10 more)

### Community 132 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 133 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 134 - "MistakesActions"
Cohesion: 0.16
Nodes (3): GameRoute, MistakesActions, MistakesActions

### Community 138 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 139 - "StudyUi"
Cohesion: 0.16
Nodes (5): Sight, Blind, Open, StudyUi, StudyWindowsTest

### Community 141 - "UpdateUi.kt"
Cohesion: 0.24
Nodes (8): permissionScreen(), reason(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateQuestion(), UpdateSettings()

### Community 142 - "AmbushCardTest.kt"
Cohesion: 0.19
Nodes (5): Tip, Advise, Ambushes, Entry, AmbushCardTest

### Community 143 - "Phrasebook"
Cohesion: 0.20
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 144 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 145 - "bitmap"
Cohesion: 0.23
Nodes (3): Patch, PieceShadows, Slice

### Community 146 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 150 - "BoardDrawing.kt"
Cohesion: 0.17
Nodes (10): checkGlow(), colorOf(), contrastTo(), coordinates(), ground(), outline(), piece(), squares() (+2 more)

### Community 154 - "OpeningsScreen.kt"
Cohesion: 0.27
Nodes (7): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), spokenOpening(), ForgeIconButton()

### Community 157 - ".run"
Cohesion: 0.14
Nodes (5): GameScreenState, Loading, Ready, Unavailable, CoachLog

### Community 159 - "Leanings.kt"
Cohesion: 0.34
Nodes (10): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+2 more)

### Community 160 - "StudyKind"
Cohesion: 0.13
Nodes (15): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+7 more)

### Community 162 - "PersistenceTest.kt"
Cohesion: 0.30
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 163 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 167 - "LapseFinder"
Cohesion: 0.27
Nodes (4): findLapse(), Lapse, LapseFinder, lapses()

### Community 168 - ".game"
Cohesion: 0.26
Nodes (3): PgnReader, Node, Reader

### Community 172 - "BackupFiles.kt"
Cohesion: 0.18
Nodes (5): rememberSaveEverything(), BackupException, Problem, NEWER, UNREADABLE

### Community 174 - "README.md"
Cohesion: 0.22
Nodes (6): ChessForge, The knowledge base must always fit the code, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 178 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 180 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 185 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 186 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 187 - "Quality"
Cohesion: 0.21
Nodes (8): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, Company(), asideContent()

### Community 188 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 196 - "Stage"
Cohesion: 0.18
Nodes (11): Stage, AlmostRight, Checking, Done, NotYet, Predicted, Predicting, Reading (+3 more)

### Community 200 - "Phase"
Cohesion: 0.24
Nodes (4): Phase, ENDGAME, MIDDLEGAME, OPENING

### Community 202 - "CoachState"
Cohesion: 0.31
Nodes (5): CoachState, Failed, Hint, Silent, Thinking

### Community 203 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (built), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 204 - "LibraryViewModel"
Cohesion: 0.27
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 219 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 220 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 225 - "TranslationTest.kt"
Cohesion: 0.57
Nodes (4): `a translated text names the same squares and moves, and none is left in English`(), lines(), parts(), `positions, moves and everything else that is no text are the same in every language`()

### Community 226 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 227 - "passages"
Cohesion: 0.33
Nodes (7): Origin, ENGINE, GAME, OWN, Passage, passages(), Token

### Community 229 - "material"
Cohesion: 0.43
Nodes (6): glass(), material(), between(), math_of(), node(), steps()

### Community 231 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 232 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 234 - "Kind"
Cohesion: 0.33
Nodes (6): Kind, LEARN, PLAY, PRACTISE, REVISE, SOLVE

### Community 235 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 237 - "UpdateProblem"
Cohesion: 0.33
Nodes (6): UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED

### Community 240 - "Usual.kt"
Cohesion: 0.70
Nodes (3): chances(), normalise(), Usual

### Community 241 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 242 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 243 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 244 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 245 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 246 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 247 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **725 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+720 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1497 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **255 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Move` to `EngineLine`, `GamePanels.kt`, `Random`, `Game`, `MoveReview`, `AppContainer.kt`, `Step`, `Art`, `Storage`, `PracticeViewModelTest`, `AppTest.kt`, `Reading.kt`, `assertthat`, `Chessboard.kt`, `ChessForgeApp.kt`, `PracticeViewModel`, `SoundsInAppTest.kt`, `ChessForgeTheme`, `LabActions`, `GameUiState`, `Expressions.kt`, `PlayWindowsTest.kt`, `LabViewModel.kt`, `Chessboard`, `TiltedView`, `GameReview`, `SettingsScreen.kt`, `Line`, `.runTest`, `GameScreen`, `Square`, `GameEntity.kt`, `ComputerLevel`, `LabViewModel`, `GameSession`, `Coaching`, `PiecePainter.kt`, `CoachTest`, `Piece`, `MoveSoundTest.kt`, `NotebookRepository`, `Mood`, `BoardTiltTest.kt`, `CaptureScene.kt`, `.parse`, `.new`, `.ui`, `GameSoundsTest.kt`, `Analyst`, `NewGameScreen.kt`, `GameFiles.kt`, `Coach`, `CaptureSceneTest.kt`, `LabViewModelTest`, `AmbushCardTest.kt`, `BoardDrawing.kt`, `OpeningsScreen.kt`, `PersistenceTest.kt`, `BoardGalleryTest.kt`, `LapseFinder`, `PieceShadowsTest.kt`, `findTips`, `.import`, `PgnGame`, `NotebookTest.kt`, `TranslationTest.kt`, `SideChoice`?**
  _High betweenness centrality (0.107) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _725 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.02822191766915385 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `EngineLine`, `GamePanels.kt`, `Random`, `Game`, `MoveReview`, `AppContainer.kt`, `Step`, `ReviewRepository`, `Storage`, `AppTest.kt`, `Style`, `assertthat`, `Chessboard.kt`, `Components.kt`, `ChessForgeApp.kt`, `PracticeViewModel`, `ChessForgeTheme`, `GameUiState`, `JournalEntry`, `GameRecord`, `LabViewModel.kt`, `Chessboard`, `JournalRepository`, `GameReview`, `SettingsScreen.kt`, `Line`, `RetoldTest.kt`, `Square`, `GameEntity.kt`, `LabViewModel`, `CoachTest`, `Piece`, `MoveSoundTest.kt`, `BoardTiltTest.kt`, `PracticeRepository`, `CaptureScene.kt`, `.parse`, `.new`, `Analyst`, `BoardInput`, `CoachWriterTest`, `CaptureSceneTest.kt`, `.parse`, `LabWindowsTest`, `StudyUi`, `AmbushCardTest.kt`, `StyledCharacterTest`, `ReviewTest`, `OpeningsScreen.kt`, `TestGames`, `LapseFinder`, `.game`, `findTips`, `.lapse`, `Phase`, `.write`, `TrapsTest`, `PgnGame`, `NotebookTest.kt`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **Should `EngineLine` be split into smaller, more focused modules?**
  _Cohesion score 0.03442987500958516 - nodes in this community are weakly interconnected._
- **Why does `ChessForge: assessment and plan` connect `ChessForge: assessment and plan` to `Game`, `ReminderMode`, `README.md`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.061224489795918366 - nodes in this community are weakly interconnected._