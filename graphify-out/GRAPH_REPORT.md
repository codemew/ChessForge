# Graph Report - ChessForge (2027-01-01)

## Corpus Check
- 438 files · ~391,007 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 114 file(s) not represented in the graph (top: .xml 95, .tsv 5, .ttf 5)

## Summary
- 7467 nodes · 24364 edges · 453 communities (170 shown, 283 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1271 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c5950237`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Position
- MoveReview
- GamePanels.kt
- AppContainer.kt
- EngineLine
- Side
- Components.kt
- Chessboard.kt
- CoachWriter
- assertthat
- Quiet
- GameActions
- Cause
- Game
- Charts.kt
- Lesson
- Move
- Sound
- AppTest
- getvalue
- ProgressActions
- sounds.py
- Outcome
- AppTest.kt
- ChessForgeApp.kt
- ProgressViewModel.kt
- SparringViewModel
- LabActions
- UpdateUi.kt
- pieces.py
- Art
- Updater
- ReviewRepository
- RecordViewModel.kt
- BoardInput
- EndgameViewModel
- Settings.kt
- Cue
- .describe
- ScreensTest.kt
- TiltedView
- Appearance.kt
- CardContent
- TwinRepository.kt
- .ui
- TrainViewModel.kt
- BoardStyle.kt
- SettingsScreen.kt
- GameRecord
- StudyActions
- PlayWindowsTest.kt
- .runTest
- GameText.kt
- Take
- Expressions.kt
- AcademyScreen.kt
- Line
- StudyWindowsTest.kt
- UpdaterTest
- Screens
- TableArtist.kt
- GameScreen
- GameSession
- Deed
- PositionTest
- GameEntity.kt
- LabViewModel
- SoundPlayer.kt
- .leave
- JournalEntry
- MainActivity.kt
- Count
- .get
- CoachTest
- .parseUci
- Measure
- WindowsTest
- Call
- HomeActions
- GameRepository
- SoundsInAppTest.kt
- HootArtist
- Installer.kt
- EnglishTest.kt
- Panels.kt
- answers.py
- Trait
- PieceShadows.kt
- GameUiState
- ChessboardTest
- Academy.kt
- NotebookRepository
- PracticeUi
- Mood
- CaptureScene.kt
- Rig
- UpdatesTest.kt
- RemindersTest.kt
- .name
- PracticeViewModel
- boards.py
- EndgameActions
- ReminderMode
- ChessForgeApplication.kt
- RemindersInAppTest.kt
- Reminders.kt
- Strategy
- TeachingRepository.kt
- .new
- PlayerModel
- SoundPlayer
- SparringActions
- Version
- CoachWriterTest
- RetoldTest.kt
- .parse
- BoardColors
- .game
- BoardTiltTest
- EntryKind
- Throat.kt
- BuildHostEngine
- Quality
- PracticeEntities.kt
- UciEngineTest
- LabUi
- PracticeViewModelTest
- SparringViewModelTest
- PlayerModelTest
- PhoneReader.kt
- .parse
- ReviewEntities.kt
- Style
- Chessboard
- LabViewModelTest
- steps
- Span
- GameFiles.kt
- BoardSample
- Benchmarks.kt
- Coach
- Reading.kt
- .read
- GameViewModel
- checks.yml
- knowledge.yml
- release.yml
- SoundPlayerTest
- TwinState
- StockfishIntegrationTest
- UciMessage
- Choice
- MoveSoundTest
- Aloud
- TimeControl
- Phrasebook
- Journey.kt
- HomeViewModel.kt
- Storage
- sample_people.py
- BoardSurfaceTest.kt
- StyledCharacterTest
- HootAliveTest.kt
- ReviewTest
- TeacherTest
- MoveTree
- Experience
- StudySoundsTest.kt
- tests
- CaptureSceneTest
- Meaning
- .run
- ImportViewModel.kt
- Leanings.kt
- Studied
- solve
- SparringUi
- VoiceTest
- Updates.kt
- .game
- .`a backup brings everything to another device`
- Challenge
- Reminders
- TalkTest
- RecordActions
- BoardFactsTest
- SettingsRepository
- .load
- StudyKind
- steps
- ThroatTest
- JournalTheme
- .parse
- TwinStorageTest
- UciEngine
- Opponent
- steps
- ColorThemesTest
- OpeningsActions
- Question
- Haul
- .read
- CarvedStyle
- PersistenceTest.kt
- EngineTransport.kt
- reactionTo
- .draw
- README.md
- PuzzleScore.kt
- .lapse
- OpeningsTest
- LibraryViewModel.kt
- AmbushCardTest.kt
- BoardPaletteTest.kt
- StorytellerTest
- Portrait.kt
- .lookAhead
- StrategyTest
- .write
- .load
- ChessForge: assessment and plan
- Milestone
- Roadmap
- .reached
- SparringWindowsTest
- Tab
- PerftTest
- .load
- .traits
- The player model
- CapturePreviewTest
- map
- .of
- WarmUpTest
- .import
- .tasks
- TrapsTest
- StudyUi
- ChessForge
- OwnMarks
- FakeDevice
- CoachState
- Character
- LabPanel
- TaskTextTest.kt
- UpdateActions
- DragAndDropTarget
- hooks/knowledge.sh
- ReminderTime
- .game
- .lendVoice
- PrivacyTest.kt
- .accept
- Counting
- Kind
- Arrival
- Temper
- Goal
- Reason
- Question
- SideChoice
- MeasureText.kt
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 335 edges
2. `Position` - 301 edges
3. `Side` - 287 edges
4. `Square` - 191 edges
5. `Game` - 169 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 100 edges
8. `MoveReview` - 95 edges
9. `Art` - 93 edges
10. `EngineLine` - 91 edges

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

## Communities (453 total, 283 thin omitted)

### Community 0 - "Position"
Cohesion: 0.04
Nodes (50): Witness, captured(), Exchange, material(), findLapse(), Lapse, LapseFinder, beyond() (+42 more)

### Community 1 - "MoveReview"
Cohesion: 0.03
Nodes (55): Advice, captureBefore(), Evaluated, MoveReview, Memory, Fresh, Teacher, Thought (+47 more)

### Community 2 - "GamePanels.kt"
Cohesion: 0.07
Nodes (21): EditorScreen(), explanation(), Palette(), PaletteTile(), LicencesScreen(), line(), write(), BoardTouch (+13 more)

### Community 3 - "AppContainer.kt"
Cohesion: 0.04
Nodes (23): Threat, Analyst, Key, Effort, LIVE, REVIEW, THREAT, BackupContents (+15 more)

### Community 4 - "EngineLine"
Cohesion: 0.04
Nodes (45): Alternative, WinChance, ChessEngine, EngineException, EngineLine, EngineStrength, Full, Limited (+37 more)

### Community 5 - "Side"
Cohesion: 0.03
Nodes (62): CastlingRights, Fault, KING_LEFT_IN_CHECK, KINGS, PAWN_ON_LAST_RANK, TOO_MANY, Piece, BLACK_BISHOP (+54 more)

### Community 6 - "Components.kt"
Cohesion: 0.05
Nodes (50): Found(), ImportScreen(), problem(), WhoAreYou(), Fallen(), GameOver(), Numbers(), pun() (+42 more)

### Community 7 - "Chessboard.kt"
Cohesion: 0.03
Nodes (15): title(), draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished(), AngleSlider() (+7 more)

### Community 8 - "CoachWriter"
Cohesion: 0.06
Nodes (18): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING, rings() (+10 more)

### Community 9 - "assertthat"
Cohesion: 0.05
Nodes (14): BundledEngineTest, Random, Phase, ENDGAME, MIDDLEGAME, OPENING, Fen, San (+6 more)

### Community 10 - "Quiet"
Cohesion: 0.06
Nodes (46): TrainActions, Working here, Language, item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire() (+38 more)

### Community 11 - "GameActions"
Cohesion: 0.04
Nodes (9): GameActions, BrowseControls(), MoveRow(), StepBack(), StepForward(), handleShortcut(), MovesSheet(), GameActions (+1 more)

### Community 12 - "Cause"
Cohesion: 0.04
Nodes (41): MistakesActions, Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE (+33 more)

### Community 13 - "Game"
Cohesion: 0.05
Nodes (30): GameReview, ComputerDecision, ClaimDraw, Play, Resign, Game, GameMode, TwoPlayers (+22 more)

### Community 14 - "Charts.kt"
Cohesion: 0.04
Nodes (25): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+17 more)

### Community 15 - "Lesson"
Cohesion: 0.06
Nodes (45): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+37 more)

### Community 16 - "Move"
Cohesion: 0.04
Nodes (34): IllegalMoveException, Move, TerminalState, Checkmate, InsufficientMaterial, Stalemate, Ply, Find (+26 more)

### Community 17 - "Sound"
Cohesion: 0.05
Nodes (43): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+35 more)

### Community 19 - "getvalue"
Cohesion: 0.10
Nodes (5): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest

### Community 20 - "ProgressActions"
Cohesion: 0.07
Nodes (26): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+18 more)

### Community 21 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 22 - "Outcome"
Cohesion: 0.09
Nodes (15): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+7 more)

### Community 24 - "ChessForgeApp.kt"
Cohesion: 0.06
Nodes (26): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+18 more)

### Community 25 - "ProgressViewModel.kt"
Cohesion: 0.07
Nodes (29): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+21 more)

### Community 26 - "SparringViewModel"
Cohesion: 0.10
Nodes (15): AnswerBook, Crossing, Answers, BookMove, Counter, Question, positionKey(), SparringStage (+7 more)

### Community 27 - "LabActions"
Cohesion: 0.06
Nodes (5): LabActions, LabHeader(), LabMenu(), LabScreen(), NoActions

### Community 28 - "UpdateUi.kt"
Cohesion: 0.07
Nodes (13): playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write(), permissionScreen(), reason(), Update() (+5 more)

### Community 29 - "pieces.py"
Cohesion: 0.07
Nodes (29): bishop(), box(), closed(), cut(), encoded(), foot(), glass(), king() (+21 more)

### Community 30 - "Art"
Cohesion: 0.04
Nodes (48): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+40 more)

### Community 31 - "Updater"
Cohesion: 0.10
Nodes (15): InstallAnswer, Declined, Failed, Release, ReleaseFeed, Surroundings, Updater, UpdateState (+7 more)

### Community 32 - "ReviewRepository"
Cohesion: 0.10
Nodes (10): ExampleRow, ReviewDao, encodeLines(), movesText(), readable(), ReviewRepository, toEntity(), GameDecisions (+2 more)

### Community 33 - "RecordViewModel.kt"
Cohesion: 0.08
Nodes (10): Rating, depth(), diary(), Knowledge, MonthPoint, RecordUi, RecordViewModel, Everything (+2 more)

### Community 34 - "BoardInput"
Cohesion: 0.10
Nodes (7): BoardInput, pieceName(), PromotionPicker(), SquareNode(), SquareNodes(), BoardLogicTest, GameLayoutTest

### Community 35 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 36 - "Settings.kt"
Cohesion: 0.05
Nodes (35): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT (+27 more)

### Community 37 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 38 - ".describe"
Cohesion: 0.10
Nodes (10): change(), Diary, LookBack, Stretch, Today, Attempt, queue(), retention() (+2 more)

### Community 39 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 40 - "TiltedView"
Cohesion: 0.12
Nodes (6): BoardGeometry, BoardView, FlatView, tallness(), TiltedView, boardView()

### Community 41 - "Appearance.kt"
Cohesion: 0.06
Nodes (38): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, palette(), toBoardStyle() (+30 more)

### Community 42 - "CardContent"
Cohesion: 0.09
Nodes (18): buttons(), cardContent(), EndgameScreen(), goalText(), marks(), SparringScreen(), rememberSpeech(), Speech (+10 more)

### Community 43 - "TwinRepository.kt"
Cohesion: 0.11
Nodes (6): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository, Twin

### Community 45 - "TrainViewModel.kt"
Cohesion: 0.11
Nodes (20): Problems, Try, accuracy(), calibration(), Confidence, CERTAIN, FAIRLY, GUESSING (+12 more)

### Community 46 - "BoardStyle.kt"
Cohesion: 0.07
Nodes (31): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+23 more)

### Community 47 - "SettingsScreen.kt"
Cohesion: 0.18
Nodes (26): Settings, Angle(), Boards(), BoardSection(), Captures(), Choices(), CoachSection(), ForgetPlayer() (+18 more)

### Community 48 - "GameRecord"
Cohesion: 0.15
Nodes (3): decodeLines(), ReviewStorageTest, GameRecord

### Community 49 - "StudyActions"
Cohesion: 0.09
Nodes (7): buttons(), helpLabel(), StudyActions, StudyHeader(), studyName(), StudyScreen(), NoStudyActions

### Community 50 - "PlayWindowsTest.kt"
Cohesion: 0.14
Nodes (7): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 51 - ".runTest"
Cohesion: 0.26
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 52 - "GameText.kt"
Cohesion: 0.12
Nodes (26): Captured(), ClockFace(), clockSound(), clockText(), drawOffer(), FriendCard(), gameButtons(), MoveCell() (+18 more)

### Community 53 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 55 - "AcademyScreen.kt"
Cohesion: 0.11
Nodes (11): AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), Hoot() (+3 more)

### Community 56 - "Line"
Cohesion: 0.17
Nodes (30): between(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate, Discovery (+22 more)

### Community 57 - "StudyWindowsTest.kt"
Cohesion: 0.12
Nodes (3): JournalThemesTest, ProfileTest, StudyWindowsTest

### Community 59 - "Screens"
Cohesion: 0.14
Nodes (14): AppContainer, Past, rememberSaveEverything(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute, GameDestination() (+6 more)

### Community 60 - "TableArtist.kt"
Cohesion: 0.12
Nodes (3): rememberTableArtist(), TableArtist, Standing

### Community 61 - "GameScreen"
Cohesion: 0.20
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 62 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 63 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 65 - "GameEntity.kt"
Cohesion: 0.10
Nodes (26): beginning(), GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord() (+18 more)

### Community 66 - "LabViewModel"
Cohesion: 0.11
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 68 - ".leave"
Cohesion: 0.11
Nodes (7): EditorRoute, EntryActions, LabRoute, NotesActions, Note, NotesActions, EntryActions

### Community 69 - "JournalEntry"
Cohesion: 0.16
Nodes (5): JournalDao, JournalEntity, JournalEntry, JournalRepository, RatingEntity

### Community 70 - "MainActivity.kt"
Cohesion: 0.10
Nodes (3): MainActivity, Gaze, Talking

### Community 71 - "Count"
Cohesion: 0.13
Nodes (15): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+7 more)

### Community 72 - ".get"
Cohesion: 0.15
Nodes (6): CarvedPieces, CarvedSet, CarvedView, rememberCarvedPieces(), PieceContrastTest, Edge

### Community 73 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 74 - ".parseUci"
Cohesion: 0.18
Nodes (4): MoveTreeTest, StockfishOpponentTest, Fan, FixedEngine

### Community 75 - "Measure"
Cohesion: 0.07
Nodes (28): CountRow, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+20 more)

### Community 76 - "WindowsTest"
Cohesion: 0.11
Nodes (3): EndgameWindowsTest, Window, WindowsTest

### Community 77 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 78 - "HomeActions"
Cohesion: 0.16
Nodes (12): HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Professor(), Today() (+4 more)

### Community 79 - "GameRepository"
Cohesion: 0.11
Nodes (3): GameDao, GameRepository, played()

### Community 81 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 82 - "Installer.kt"
Cohesion: 0.10
Nodes (10): AndroidInstaller, Confirm, Installer, InstallReceiver, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE (+2 more)

### Community 83 - "EnglishTest.kt"
Cohesion: 0.13
Nodes (3): Languages, EnglishTest, firstDayOfWeek()

### Community 85 - "Panels.kt"
Cohesion: 0.15
Nodes (19): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin (+11 more)

### Community 86 - "answers.py"
Cohesion: 0.11
Nodes (11): chance(), Engine, key(), lines(), main(), work(), write(), number() (+3 more)

### Community 87 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 88 - "PieceShadows.kt"
Cohesion: 0.12
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 89 - "GameUiState"
Cohesion: 0.19
Nodes (22): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+14 more)

### Community 91 - "Academy.kt"
Cohesion: 0.15
Nodes (15): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show, Told (+7 more)

### Community 92 - "NotebookRepository"
Cohesion: 0.18
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 93 - "PracticeUi"
Cohesion: 0.13
Nodes (9): hintActs(), buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeUi (+1 more)

### Community 94 - "Mood"
Cohesion: 0.07
Nodes (27): overviewActs(), resultActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 95 - "CaptureScene.kt"
Cohesion: 0.21
Nodes (12): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+4 more)

### Community 99 - ".name"
Cohesion: 0.09
Nodes (4): Indifferent, FakeEngine, MateEngine, FakeEngine

### Community 100 - "PracticeViewModel"
Cohesion: 0.14
Nodes (12): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+4 more)

### Community 101 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 102 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 103 - "ReminderMode"
Cohesion: 0.14
Nodes (10): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+2 more)

### Community 104 - "ChessForgeApplication.kt"
Cohesion: 0.12
Nodes (9): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner (+1 more)

### Community 107 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 108 - "TeachingRepository.kt"
Cohesion: 0.16
Nodes (5): StorageQueue, TeachingRepository, Stored, TopicDao, TopicEntity

### Community 109 - ".new"
Cohesion: 0.24
Nodes (4): GameResult, toRecord(), GameTest, play()

### Community 110 - "PlayerModel"
Cohesion: 0.20
Nodes (8): Baseline, Habit, PlayerModel, Skill, Trend, BETTER, WORSE, Weakness

### Community 111 - "SoundPlayer"
Cohesion: 0.13
Nodes (8): 3. Technology and dependencies, Mouth, SoundPlayer, Throat, EXCITED, HOOTING, TINY, WOBBLY

### Community 113 - "Version"
Cohesion: 0.15
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 115 - "RetoldTest.kt"
Cohesion: 0.16
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 116 - ".parse"
Cohesion: 0.16
Nodes (3): FenException, NotationTest, Entry

### Community 117 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 119 - "BoardTiltTest"
Cohesion: 0.20
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 120 - "EntryKind"
Cohesion: 0.12
Nodes (12): EntryDestination(), EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN (+4 more)

### Community 121 - "Throat.kt"
Cohesion: 0.21
Nodes (9): Loudspeaker, PhoneLoudspeaker, evened(), hooting(), Melody, periods(), Recording, say() (+1 more)

### Community 123 - "Quality"
Cohesion: 0.17
Nodes (18): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, Company(), opening() (+10 more)

### Community 124 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 125 - "UciEngineTest"
Cohesion: 0.23
Nodes (4): UciEngineTest, EngineTransport, Launcher, ScriptedEngine

### Community 126 - "LabUi"
Cohesion: 0.16
Nodes (3): EngineUi, LabUi, LabWindowsTest

### Community 130 - "PhoneReader.kt"
Cohesion: 0.16
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 132 - "ReviewEntities.kt"
Cohesion: 0.20
Nodes (6): FindingEntity, HintEntity, ObservationEntity, ReviewEntity, StoppedRow, WarningEntity

### Community 133 - "Style"
Cohesion: 0.13
Nodes (17): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+9 more)

### Community 134 - "Chessboard"
Cohesion: 0.19
Nodes (4): BoardStyle, Chessboard(), TiltedBoardTest, ChessForgeTheme()

### Community 136 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 137 - "Span"
Cohesion: 0.24
Nodes (4): Span, MONTH, WEEK, LookBackTest

### Community 139 - "BoardSample"
Cohesion: 0.15
Nodes (5): 4. Screens and navigation, BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 140 - "Benchmarks.kt"
Cohesion: 0.15
Nodes (4): Benchmarks, Numbers, On real devices, Things to try

### Community 142 - "Reading.kt"
Cohesion: 0.23
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 145 - "checks.yml"
Cohesion: 0.11
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 146 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 147 - "release.yml"
Cohesion: 0.11
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 151 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 152 - "Choice"
Cohesion: 0.16
Nodes (8): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY, Choice

### Community 156 - "Phrasebook"
Cohesion: 0.20
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 157 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 158 - "HomeViewModel.kt"
Cohesion: 0.18
Nodes (4): GameSummary, Ready, HomeViewModel, Score

### Community 160 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 167 - "Experience"
Cohesion: 0.21
Nodes (9): Experience, NEW, OFTEN, RULES, SOMETIMES, startLevel(), suggestLevel(), Played (+1 more)

### Community 169 - "tests"
Cohesion: 0.12
Nodes (17): folders, key, part, task, jobs, map, tests, name (+9 more)

### Community 171 - "Meaning"
Cohesion: 0.19
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 172 - ".run"
Cohesion: 0.13
Nodes (5): GameScreenState, Loading, Ready, Unavailable, CoachLog

### Community 173 - "ImportViewModel.kt"
Cohesion: 0.25
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 174 - "Leanings.kt"
Cohesion: 0.33
Nodes (9): Evidence, leanings(), Lesson, likeliest(), ratingOf(), rootOf(), Slope, solve() (+1 more)

### Community 175 - "Studied"
Cohesion: 0.22
Nodes (13): chances(), normalise(), Usual, check(), learn(), look(), main(), readSamples() (+5 more)

### Community 176 - "solve"
Cohesion: 0.38
Nodes (15): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+7 more)

### Community 177 - "SparringUi"
Cohesion: 0.21
Nodes (8): SparringRow, SparringsUi, SparringsViewModel, Choice, Known, known(), Reply, SparringUi

### Community 180 - ".game"
Cohesion: 0.26
Nodes (4): PgnProblem, PgnReader, Node, Reader

### Community 182 - "Challenge"
Cohesion: 0.38
Nodes (3): Challenge, nextChallenge(), ChallengeTest

### Community 189 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 190 - "steps"
Cohesion: 0.18
Nodes (14): FOLDERS, TASK, steps, env, if, name, run, uses (+6 more)

### Community 195 - "UciEngine"
Cohesion: 0.33
Nodes (4): UciEngine, main(), main(), review()

### Community 196 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 197 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 200 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 201 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 203 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 204 - "PersistenceTest.kt"
Cohesion: 0.38
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 205 - "EngineTransport.kt"
Cohesion: 0.27
Nodes (3): EngineLauncher, EngineTransport, ProcessTransport

### Community 208 - "README.md"
Cohesion: 0.27
Nodes (4): ChessForge, The knowledge base must always fit the code, Third-party notices, What Stockfish's licence means for ChessForge

### Community 209 - "PuzzleScore.kt"
Cohesion: 0.27
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 212 - "LibraryViewModel.kt"
Cohesion: 0.29
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 221 - "ChessForge: assessment and plan"
Cohesion: 0.20
Nodes (10): 10. Testing strategy, 1. Repository assessment, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup, Chess Twin (+2 more)

### Community 222 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 223 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 226 - "Tab"
Cohesion: 0.22
Nodes (7): open(), Tab, GAMES, LEARN, PLAY, TRAIN, YOU

### Community 230 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 239 - "StudyUi"
Cohesion: 0.25
Nodes (7): marks(), Result, StudyState, Finished, Loading, Ready, StudyUi

### Community 240 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 244 - "CoachState"
Cohesion: 0.33
Nodes (6): CoachState, Failed, Silent, Talk, Thinking, Warning

### Community 245 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 246 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 250 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 251 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 258 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 259 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 260 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 262 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 263 - "Reason"
Cohesion: 0.50
Nodes (4): Reason, NEXT, STRONGER, WEAKNESS

### Community 264 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 265 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 267 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **739 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+734 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1552 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **283 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `Position`, `MoveReview`, `GamePanels.kt`, `AppContainer.kt`, `EngineLine`, `Components.kt`, `Chessboard.kt`, `CoachWriter`, `assertthat`, `Quiet`, `Game`, `Charts.kt`, `Move`, `getvalue`, `AppTest.kt`, `ChessForgeApp.kt`, `SparringViewModel`, `LabActions`, `BoardInput`, `ScreensTest.kt`, `TiltedView`, `BoardStyle.kt`, `SettingsScreen.kt`, `PlayWindowsTest.kt`, `.runTest`, `GameText.kt`, `Expressions.kt`, `Line`, `GameScreen`, `GameSession`, `GameEntity.kt`, `CoachTest`, `GameRepository`, `ChessboardTest.kt`, `Panels.kt`, `GameUiState`, `ChessboardTest`, `Academy.kt`, `NotebookRepository`, `PracticeUi`, `Mood`, `CaptureScene.kt`, `RemindersInAppTest.kt`, `.new`, `.game`, `BuildHostEngine`, `Quality`, `LabUi`, `PracticeViewModelTest`, `Chessboard`, `LabViewModelTest`, `GameFiles.kt`, `Coach`, `Reading.kt`, `.read`, `TeacherTest`, `ImportViewModel.kt`, `Studied`, `SparringUi`, `PersistenceTest.kt`, `StrategyTest`, `.import`, `SideChoice`?**
  _High betweenness centrality (0.099) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _739 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Position` be split into smaller, more focused modules?**
  _Cohesion score 0.03749701456890375 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `Position`, `MoveReview`, `GamePanels.kt`, `AppContainer.kt`, `EngineLine`, `Side`, `Components.kt`, `Chessboard.kt`, `CoachWriter`, `assertthat`, `Quiet`, `Game`, `getvalue`, `AppTest.kt`, `ChessForgeApp.kt`, `SparringViewModel`, `LabActions`, `ReviewRepository`, `BoardInput`, `EndgameViewModel`, `TwinRepository.kt`, `BoardStyle.kt`, `GameRecord`, `StudyActions`, `Line`, `StudyWindowsTest.kt`, `GameSession`, `GameEntity.kt`, `LabViewModel`, `.parseUci`, `WindowsTest`, `ChessboardTest.kt`, `Panels.kt`, `GameUiState`, `Academy.kt`, `NotebookRepository`, `PracticeUi`, `CaptureScene.kt`, `PracticeViewModel`, `EndgameActions`, `.new`, `SparringActions`, `LabUi`, `SparringViewModelTest`, `.parse`, `Chessboard`, `Coach`, `Reading.kt`, `GameViewModel`, `Choice`, `MoveTree`, `ImportViewModel.kt`, `SparringUi`, `.game`, `OpeningsActions`, `PersistenceTest.kt`, `reactionTo`, `PuzzleScore.kt`, `.lapse`, `.write`, `UciEngineTest.kt`, `StudyUi`, `OwnMarks`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Should `MoveReview` be split into smaller, more focused modules?**
  _Cohesion score 0.034613686534216336 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Position` to `MoveReview`, `GamePanels.kt`, `AppContainer.kt`, `EngineLine`, `Side`, `Chessboard.kt`, `CoachWriter`, `assertthat`, `Quiet`, `Cause`, `Game`, `Move`, `getvalue`, `ChessForgeApp.kt`, `SparringViewModel`, `BoardInput`, `ScreensTest.kt`, `.ui`, `BoardStyle.kt`, `SettingsScreen.kt`, `GameRecord`, `Line`, `GameEntity.kt`, `JournalEntry`, `CoachTest`, `GameRepository`, `ChessboardTest.kt`, `Panels.kt`, `GameUiState`, `ChessboardTest`, `Academy.kt`, `PracticeUi`, `CaptureScene.kt`, `.new`, `CoachWriterTest`, `RetoldTest.kt`, `.parse`, `Quality`, `LabUi`, `.parse`, `Chessboard`, `StockfishIntegrationTest`, `Choice`, `MoveSoundTest`, `HomeViewModel.kt`, `StyledCharacterTest`, `ReviewTest`, `MoveTree`, `ImportViewModel.kt`, `SparringUi`, `.game`, `.load`, `.lapse`, `.write`, `UciEngineTest.kt`, `TrapsTest`, `StudyUi`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06942363400259714 - nodes in this community are weakly interconnected._