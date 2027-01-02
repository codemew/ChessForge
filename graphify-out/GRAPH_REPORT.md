# Graph Report - ChessForge (2027-01-02)

## Corpus Check
- 479 files · ~426,478 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 119 file(s) not represented in the graph (top: .xml 99, .tsv 5, .ttf 5)

## Summary
- 8400 nodes · 26733 edges · 643 communities (179 shown, 464 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1434 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `2ca1adfc`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Position
- AppContainer.kt
- Game
- GamePanels.kt
- ChessForgeApp.kt
- LabViewModel.kt
- CoachCard.kt
- Quiet
- GameActions
- RecordViewModel.kt
- MoveReview
- Chessboard.kt
- Components.kt
- Lesson
- Style
- Art
- ReviewRepository
- AppTest.kt
- getvalue
- assertthat
- Step
- Outcome
- AppTest
- Cause
- PracticeViewModelTest
- Measure
- ProgressViewModel.kt
- Charts.kt
- Move
- LabActions
- SparringViewModel.kt
- TwinLab.kt
- sounds.py
- ProgressActions
- PiecePainter.kt
- Updater
- SettingsScreen.kt
- OpeningsViewModel.kt
- EndgameViewModel
- Reminders.kt
- Count
- CoachWriter
- JournalRepository
- .ui
- Cue
- Storage
- Expressions.kt
- Updates.kt
- PhotoPanel.kt
- Spot
- BoardSurface.kt
- SoundsInAppTest.kt
- Sound
- Benchmarks.kt
- pieces.py
- LabScreen.kt
- .runTest
- StudyUi
- NewGameTest.kt
- GameRecord
- PlayWindowsTest.kt
- TwinRepository.kt
- CastlingRights
- TiltedView
- RetoldTest.kt
- Take
- GameUiState
- Line
- CoachTest
- .new
- scenes.py
- TableArtist.kt
- GameSession
- UpdaterTest
- Rig
- RemindersTest.kt
- ChessForgeTheme
- StyledCharacterTest
- HomeActions
- GameScreen
- GameReview
- Deed
- Strategy
- .parse
- PositionTest
- TimeControl
- steps
- Call
- MainActivity.kt
- ScreensTest
- Finder.kt
- Roadmap
- .call
- SoundPlayer.kt
- EnglishTest.kt
- ChessboardTest.kt
- Trait
- Appearance.kt
- PhotoStore.kt
- boards.py
- PieceShadowsTest.kt
- SoundPlayerTest.kt
- JournalEntry
- Settings.kt
- Link
- NotebookRepository
- Network
- Mood
- SparringViewModelTest
- BoardTiltTest.kt
- CaptureScene.kt
- answers.py
- BoardFinder
- StudyViewModelTest.kt
- BoardStyle.kt
- EndgameActions
- GameFiles.kt
- Merge
- PracticeEntities.kt
- SparringActions
- BoardInput
- CoachWriterTest
- ChessForgeApplication.kt
- Coach
- Reading.kt
- BoardColors
- .game
- GameViewModel
- TalkTest.kt
- MistakesScreen
- Loudspeaker.kt
- BuildHostEngine
- .parse
- .parseUci
- TeachingRepository.kt
- PhoneReader.kt
- PhotoScore.kt
- RemindersInAppTest.kt
- MergeTest
- PlayerModelTest
- Secrets.kt
- Throat.kt
- Habits
- Step
- LabViewModelTest
- steps
- Note
- UpdatesTest
- UpdateJob.kt
- Piece
- .read
- Places.kt
- Version
- checks.yml
- Reading
- RestingEngine
- UciEngineTest
- PhotoViewModelTest
- PlayerRow
- HootArtist
- HandshakeTest
- knowledge.yml
- release.yml
- BoardStyle
- PowerSaving.kt
- .`a backup brings everything to another device`
- HootAliveTest.kt
- UciMessage
- .play
- createcomposerule
- Remark
- Aloud
- WindowsTest
- sample_people.py
- ReviewTest
- TwinState
- TwinStorageTest
- StockfishIntegrationTest
- Judge
- Installer.kt
- Meaning
- .traits
- WithSounds
- TalkWriterTest
- VoiceTest
- RecordActions
- Plane
- .game
- ImportViewModel.kt
- EditorScreenTest
- StudyKind
- GameText.kt
- SparringsScreen.kt
- Ground
- ChartsTest.kt
- BoardPaletteTest.kt
- BoardFactsTest
- .load
- Twin
- Projection
- SyncStore.kt
- TiltedBoardTest
- Phrasebook
- ThroatTest
- .askAbout
- .run
- .parse
- .read
- ProfileTest
- Opponent
- NoPracticeActions
- steps
- ComponentSoundsTest.kt
- ColorThemesTest
- .leave
- Question
- Haul
- CarvedStyle
- EngineTransport.kt
- Leanings.kt
- ChessForge: assessment and plan
- EndgameWindowsTest.kt
- .layout
- JournalTheme
- .lapse
- SparringWindowsTest
- OpeningsTest
- reactionTo
- Phone
- pi
- Portrait.kt
- StrategyTest
- PerftTest
- .load
- Sight
- Milestone
- .reached
- .write
- UciEngine
- Look
- ColorTheme
- .of
- WarmUpTest
- CaptureAnimation
- .import
- .tasks
- TrapsTest
- BoardFinderTest
- ReadingTest
- PartnerStatus
- ChessForge
- Mark
- Standing
- CoachLog
- .weights
- TaskTextTest.kt
- EvidenceViewModel.kt
- material
- DragAndDropTarget
- hooks/knowledge.sh
- CoachDetail
- JournalThemesTest
- .game
- Ending
- Question
- PrivacyTest.kt
- Kind
- StudyState
- Temper
- GameDetails
- EngineTransport
- Goal
- Origin
- FakeEngine
- FakeEngine
- SideChoice
- MeasureText.kt
- Answer

## God Nodes (most connected - your core abstractions)
1. `Move` - 339 edges
2. `Position` - 307 edges
3. `Side` - 296 edges
4. `Square` - 215 edges
5. `Game` - 172 edges
6. `Quiet()` - 110 edges
7. `Random` - 106 edges
8. `GameMode` - 105 edges
9. `Art` - 96 edges
10. `MoveReview` - 95 edges

## Surprising Connections (you probably didn't know these)
- `5. Chess engine integration` --references--> `RestingEngine`  [INFERRED]
  docs/ASSESSMENT.md → core/engine/src/main/kotlin/com/chessforge/engine/RestingEngine.kt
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

## Communities (643 total, 464 thin omitted)

### Community 0 - "Position"
Cohesion: 0.03
Nodes (77): captureBefore(), Witness, Phase, ENDGAME, MIDDLEGAME, OPENING, Quality, BEST (+69 more)

### Community 1 - "AppContainer.kt"
Cohesion: 0.03
Nodes (29): Analyst, Key, Effort, LIVE, REVIEW, THREAT, BackupContents, BackupException (+21 more)

### Community 2 - "Game"
Cohesion: 0.04
Nodes (49): PonderTest, Counting, ChessEngine, EngineException, EngineLine, EngineStrength, Full, Limited (+41 more)

### Community 3 - "GamePanels.kt"
Cohesion: 0.07
Nodes (17): hintActs(), item(), buttons(), cardContent(), Finished(), PracticeActions, PracticeHeader(), PracticeScreen() (+9 more)

### Community 4 - "ChessForgeApp.kt"
Cohesion: 0.03
Nodes (55): AppContainer, Past, rememberSaveEverything(), actions(), UpdateActions, AmbushesRoute, BottomTabs(), ChessForgeApp() (+47 more)

### Community 5 - "LabViewModel.kt"
Cohesion: 0.04
Nodes (22): NamedOpening, OpeningNames, Continuation, OpeningTree, OpeningWords, NamedVariation, Variations, Famous (+14 more)

### Community 6 - "CoachCard.kt"
Cohesion: 0.04
Nodes (36): GameDrop(), mayBeGames(), toIntent(), Company(), Next(), reason(), Fallen(), GameOver() (+28 more)

### Community 7 - "Quiet"
Cohesion: 0.05
Nodes (52): TrainActions, Working here, Row, Language, NotesScreen(), OpeningsScreen(), Page(), Repertoire() (+44 more)

### Community 8 - "GameActions"
Cohesion: 0.03
Nodes (10): GameActions, BrowseControls(), gameButtons(), MoveRow(), StepBack(), StepForward(), handleShortcut(), MovesSheet() (+2 more)

### Community 9 - "RecordViewModel.kt"
Cohesion: 0.04
Nodes (37): Rating, Problems, Entry, change(), depth(), LookBack, Span, MONTH (+29 more)

### Community 10 - "MoveReview"
Cohesion: 0.05
Nodes (43): Advice, Alternative, Threat, Warning, Evaluated, MoveReview, Memory, Fresh (+35 more)

### Community 11 - "Chessboard.kt"
Cohesion: 0.04
Nodes (29): Castling(), EditorScreen(), explanation(), Palette(), PaletteTile(), Tool, Look, Move (+21 more)

### Community 12 - "Components.kt"
Cohesion: 0.06
Nodes (40): JournalActions, PgnProblem, Found(), ImportScreen(), problem(), WhoAreYou(), Strength(), Welcome() (+32 more)

### Community 13 - "Lesson"
Cohesion: 0.05
Nodes (45): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+37 more)

### Community 14 - "Style"
Cohesion: 0.05
Nodes (37): played(), Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER (+29 more)

### Community 15 - "Art"
Cohesion: 0.03
Nodes (56): GameSummary, draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished(), View (+48 more)

### Community 16 - "ReviewRepository"
Cohesion: 0.07
Nodes (19): GameEntity, ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow (+11 more)

### Community 18 - "getvalue"
Cohesion: 0.06
Nodes (28): MergeResult, playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write(), PartnerUi, arrived() (+20 more)

### Community 19 - "assertthat"
Cohesion: 0.07
Nodes (6): Random, Fen, San, `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`()

### Community 20 - "Step"
Cohesion: 0.05
Nodes (50): Look, Asleep, Castling, Centre, Chased, Checks, Exchange, Forcing (+42 more)

### Community 21 - "Outcome"
Cohesion: 0.07
Nodes (23): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity, Outcome, ALONE, SHOWN (+15 more)

### Community 23 - "Cause"
Cohesion: 0.07
Nodes (27): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+19 more)

### Community 24 - "PracticeViewModelTest"
Cohesion: 0.07
Nodes (15): PracticeState, Finished, Loading, Ready, PracticeStep, Failed, Finding, Hint (+7 more)

### Community 25 - "Measure"
Cohesion: 0.06
Nodes (43): CountRow, Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+35 more)

### Community 26 - "ProgressViewModel.kt"
Cohesion: 0.06
Nodes (31): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+23 more)

### Community 27 - "Charts.kt"
Cohesion: 0.05
Nodes (18): column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart(), slotAt() (+10 more)

### Community 28 - "Move"
Cohesion: 0.05
Nodes (24): IllegalMoveException, Move, MoveTree, Branch, NotebookTest, Ambush, Entry, Repertoire (+16 more)

### Community 29 - "LabActions"
Cohesion: 0.05
Nodes (11): LabActions, LabPanel, ENGINE, MOVES, OPENING, color(), MovesPanel(), MoveToken() (+3 more)

### Community 30 - "SparringViewModel.kt"
Cohesion: 0.10
Nodes (21): AnswerBook, Crossing, Answers, BookMove, Counter, Question, positionKey(), main() (+13 more)

### Community 31 - "TwinLab.kt"
Cohesion: 0.07
Nodes (19): BundledEngineTest, TeacherTest, Memory, ProcessLauncher, EngineSettings, main(), main(), Tally (+11 more)

### Community 32 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 33 - "ProgressActions"
Cohesion: 0.08
Nodes (24): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+16 more)

### Community 34 - "PiecePainter.kt"
Cohesion: 0.07
Nodes (21): PieceMaterial, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+13 more)

### Community 35 - "Updater"
Cohesion: 0.10
Nodes (11): Release, ReleaseFeed, Updater, UpdateState, Available, Checking, Downloading, Failed (+3 more)

### Community 36 - "SettingsScreen.kt"
Cohesion: 0.13
Nodes (27): BoardGalleryTest, Settings, Angle(), BatterySection(), Boards(), BoardSection(), Captures(), Choices() (+19 more)

### Community 37 - "OpeningsViewModel.kt"
Cohesion: 0.07
Nodes (12): LabRoute, OpeningsActions, RepertoireLine, OpeningsActions, KeptLine, OpeningsUi, OpeningsViewModel, LibraryState (+4 more)

### Community 38 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 39 - "Reminders.kt"
Cohesion: 0.10
Nodes (11): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+3 more)

### Community 40 - "Count"
Cohesion: 0.11
Nodes (15): Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen, TrustYourself (+7 more)

### Community 42 - "JournalRepository"
Cohesion: 0.10
Nodes (13): DeletionDao, DeletionEntity, Kind, ENTRY, GAME, LINE, NOTE, PLAYER (+5 more)

### Community 44 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 45 - "Storage"
Cohesion: 0.08
Nodes (5): ChessForgeDatabase, GameDao, GameRepository, Storage, StorageQueue

### Community 46 - "Expressions.kt"
Cohesion: 0.10
Nodes (8): opening(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction, reactionTo(), say()

### Community 47 - "Updates.kt"
Cohesion: 0.08
Nodes (12): Updates, Device, AndroidInstaller, Installer, Surroundings, UpdateProblem, DAMAGED, NO_SPACE (+4 more)

### Community 48 - "PhotoPanel.kt"
Cohesion: 0.09
Nodes (11): CornersPage(), Handle(), isConvex(), Loupe(), outline(), PhotoCard(), SquareSheet(), within() (+3 more)

### Community 49 - "Spot"
Cohesion: 0.10
Nodes (11): Spot, Arrangement, PhotoActions, PhotoFiles, PhotoUi, None, Seen, Unreadable (+3 more)

### Community 50 - "BoardSurface.kt"
Cohesion: 0.11
Nodes (5): BoardSample(), BoardSurface, rememberBoardSurface(), Sheets, BoardSurfaceTest

### Community 51 - "SoundsInAppTest.kt"
Cohesion: 0.11
Nodes (10): SoundsInAppTest, HootStyle, EXCITED, HOOTING, TINY, WOBBLY, TalkingPace, QUICK (+2 more)

### Community 52 - "Sound"
Cohesion: 0.05
Nodes (36): clockSound(), Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+28 more)

### Community 53 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 54 - "pieces.py"
Cohesion: 0.09
Nodes (23): bishop(), box(), closed(), cut(), encoded(), foot(), king(), knight() (+15 more)

### Community 55 - "LabScreen.kt"
Cohesion: 0.12
Nodes (21): item(), LabDialog, COMMENT, SAVE, LabHeader(), LabMenu(), LabScreen(), title() (+13 more)

### Community 56 - ".runTest"
Cohesion: 0.25
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 57 - "StudyUi"
Cohesion: 0.09
Nodes (9): buttons(), helpLabel(), marks(), StudyActions, StudyHeader(), studyName(), StudyScreen(), StudyUi (+1 more)

### Community 58 - "NewGameTest.kt"
Cohesion: 0.10
Nodes (3): NewGameTest, ThemeGalleryTest, ArrowsTest

### Community 60 - "PlayWindowsTest.kt"
Cohesion: 0.14
Nodes (7): PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 61 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 62 - "CastlingRights"
Cohesion: 0.11
Nodes (7): CastlingRights, Fault, KING_LEFT_IN_CHECK, KINGS, PAWN_ON_LAST_RANK, TOO_MANY, MoveTreeTest

### Community 63 - "TiltedView"
Cohesion: 0.13
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 64 - "RetoldTest.kt"
Cohesion: 0.11
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 65 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 66 - "GameUiState"
Cohesion: 0.16
Nodes (29): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+21 more)

### Community 67 - "Line"
Cohesion: 0.17
Nodes (30): between(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate, Discovery (+22 more)

### Community 68 - "CoachTest"
Cohesion: 0.18
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 69 - ".new"
Cohesion: 0.18
Nodes (12): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`() (+4 more)

### Community 70 - "scenes.py"
Cohesion: 0.13
Nodes (19): arranged(), board_picture(), build(), frozen(), grain(), ground_picture(), hsv(), main() (+11 more)

### Community 71 - "TableArtist.kt"
Cohesion: 0.11
Nodes (3): rememberTableArtist(), TableArtist, Standing

### Community 72 - "GameSession"
Cohesion: 0.14
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 75 - "RemindersTest.kt"
Cohesion: 0.13
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 77 - "StyledCharacterTest"
Cohesion: 0.12
Nodes (3): Ambushes, AmbushTest, StyledCharacterTest

### Community 78 - "HomeActions"
Cohesion: 0.14
Nodes (14): EditorRoute, NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+6 more)

### Community 79 - "GameScreen"
Cohesion: 0.20
Nodes (13): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout (+5 more)

### Community 80 - "GameReview"
Cohesion: 0.11
Nodes (18): GameReview, PuzzleAgreementTest, Agreement, main(), Puzzle, score(), check(), decisions() (+10 more)

### Community 81 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 82 - "Strategy"
Cohesion: 0.07
Nodes (26): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+18 more)

### Community 85 - "TimeControl"
Cohesion: 0.09
Nodes (26): beginning(), mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+18 more)

### Community 86 - "steps"
Cohesion: 0.07
Nodes (31): FOLDERS, TASK, folders, key, part, task, jobs, map (+23 more)

### Community 87 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 88 - "MainActivity.kt"
Cohesion: 0.10
Nodes (3): MainActivity, Gaze, Talking

### Community 89 - "ScreensTest"
Cohesion: 0.10
Nodes (14): TestApplication, ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+6 more)

### Community 90 - "Finder.kt"
Cohesion: 0.10
Nodes (5): Finder, NetworkFinder, ResolveListener, DiscoveryListener, RegistrationListener

### Community 91 - "Roadmap"
Cohesion: 0.08
Nodes (22): ChessForge, The knowledge base must always fit the code, Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, What is counted (+14 more)

### Community 92 - ".call"
Cohesion: 0.16
Nodes (9): Call, Connection, Declined, Device, Handshake, Purpose, LOOK, PAIR (+1 more)

### Community 93 - "SoundPlayer.kt"
Cohesion: 0.12
Nodes (3): isPhoneHushed(), BroadcastReceiver, SoundPlayer

### Community 94 - "EnglishTest.kt"
Cohesion: 0.13
Nodes (3): Languages, EnglishTest, firstDayOfWeek()

### Community 96 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 97 - "Appearance.kt"
Cohesion: 0.09
Nodes (26): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, palette(), toBoardStyle() (+18 more)

### Community 98 - "PhotoStore.kt"
Cohesion: 0.12
Nodes (4): Photo, PhotoSources, PhotoStore, rememberPhotoSources()

### Community 99 - "boards.py"
Cohesion: 0.12
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 100 - "PieceShadowsTest.kt"
Cohesion: 0.14
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 102 - "JournalEntry"
Cohesion: 0.13
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 103 - "Settings.kt"
Cohesion: 0.09
Nodes (14): Notation, FIGURINES, LETTERS, PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON (+6 more)

### Community 104 - "Link"
Cohesion: 0.13
Nodes (4): Link, Message, Pieces, NotTheSameSecret

### Community 105 - "NotebookRepository"
Cohesion: 0.18
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 106 - "Network"
Cohesion: 0.17
Nodes (9): Network, Add, Filter, Keep, Layers, Mean, Step, Weigh (+1 more)

### Community 107 - "Mood"
Cohesion: 0.07
Nodes (27): overviewActs(), resultActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING (+19 more)

### Community 109 - "BoardTiltTest.kt"
Cohesion: 0.18
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 110 - "CaptureScene.kt"
Cohesion: 0.21
Nodes (12): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+4 more)

### Community 111 - "answers.py"
Cohesion: 0.12
Nodes (11): chance(), Engine, key(), lines(), main(), work(), write(), number() (+3 more)

### Community 112 - "BoardFinder"
Cohesion: 0.19
Nodes (9): BoardFinder, Cell, Colors, Placed, View, Crossing, crossingAt(), crossings() (+1 more)

### Community 113 - "StudyViewModelTest.kt"
Cohesion: 0.23
Nodes (18): `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished(), `help comes step by step and ends with the solution`() (+10 more)

### Community 114 - "BoardStyle.kt"
Cohesion: 0.10
Nodes (19): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+11 more)

### Community 115 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 117 - "Merge"
Cohesion: 0.22
Nodes (4): long(), Merge, Mark, text()

### Community 118 - "PracticeEntities.kt"
Cohesion: 0.17
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 122 - "ChessForgeApplication.kt"
Cohesion: 0.13
Nodes (8): ChessForgeApplication, DefaultLifecycleObserver, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner, UpdaterOwner

### Community 123 - "Coach"
Cohesion: 0.15
Nodes (3): Coach, ComputerOpponent, Talk

### Community 124 - "Reading.kt"
Cohesion: 0.19
Nodes (20): WinChance, isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing() (+12 more)

### Community 125 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 129 - "MistakesScreen"
Cohesion: 0.14
Nodes (5): PracticeRoute, MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 130 - "Loudspeaker.kt"
Cohesion: 0.10
Nodes (9): 3. Technology and dependencies, Loudspeaker, PhoneLoudspeaker, Mouth, Throat, EXCITED, HOOTING, TINY (+1 more)

### Community 133 - ".parseUci"
Cohesion: 0.23
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 134 - "TeachingRepository.kt"
Cohesion: 0.17
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 135 - "PhoneReader.kt"
Cohesion: 0.15
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 136 - "PhotoScore.kt"
Cohesion: 0.14
Nodes (11): FoundBoard, PhotoReader, differences(), main(), percent(), photo(), placed(), score() (+3 more)

### Community 141 - "Throat.kt"
Cohesion: 0.23
Nodes (8): evened(), hooting(), Melody, periods(), Recording, say(), smoothed(), Reader

### Community 142 - "Habits"
Cohesion: 0.13
Nodes (7): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 143 - "Step"
Cohesion: 0.21
Nodes (4): Made, Reach, hint(), Step()

### Community 145 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 146 - "Note"
Cohesion: 0.22
Nodes (4): NotesActions, Note, NotesActions, SavedMenu()

### Community 149 - "Piece"
Cohesion: 0.13
Nodes (15): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+7 more)

### Community 151 - "Places.kt"
Cohesion: 0.16
Nodes (4): choose(), Places, Username, PlacesTest

### Community 152 - "Version"
Cohesion: 0.17
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 153 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 155 - "RestingEngine"
Cohesion: 0.19
Nodes (4): RestingEngine, RestingEngineTest, Slow, ChessEngine

### Community 156 - "UciEngineTest"
Cohesion: 0.30
Nodes (3): UciEngineTest, Launcher, ScriptedEngine

### Community 158 - "PlayerRow"
Cohesion: 0.21
Nodes (13): Captured(), ClockFace(), clockText(), FriendCard(), MoveCell(), Moves(), PlayerName(), PlayerRow() (+5 more)

### Community 161 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 162 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 164 - "PowerSaving.kt"
Cohesion: 0.15
Nodes (6): PowerSaving, BroadcastReceiver, BatterySaving, OFF, ON, WITH_PHONE

### Community 167 - "UciMessage"
Cohesion: 0.19
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 173 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 179 - "Installer.kt"
Cohesion: 0.15
Nodes (5): InstallAnswer, Confirm, Declined, Failed, InstallReceiver

### Community 180 - "Meaning"
Cohesion: 0.19
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 181 - ".traits"
Cohesion: 0.23
Nodes (3): TraitTest, PhotoReaderTest, Scene

### Community 182 - "WithSounds"
Cohesion: 0.21
Nodes (4): Press, Sounds, WithSounds(), SoundsTest

### Community 186 - "Plane"
Cohesion: 0.19
Nodes (3): rows(), Cutter, Plane

### Community 187 - ".game"
Cohesion: 0.24
Nodes (3): PgnReader, Node, Reader

### Community 188 - "ImportViewModel.kt"
Cohesion: 0.28
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 190 - "StudyKind"
Cohesion: 0.13
Nodes (15): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+7 more)

### Community 191 - "GameText.kt"
Cohesion: 0.31
Nodes (13): drawOffer(), notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+5 more)

### Community 192 - "SparringsScreen.kt"
Cohesion: 0.29
Nodes (6): knownText(), orSpace(), SparringRow, SparringsScreen(), SparringsUi, SparringsViewModel

### Community 193 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 198 - "Twin"
Cohesion: 0.29
Nodes (4): Lesson, ratingOf(), Choice, Twin

### Community 200 - "SyncStore.kt"
Cohesion: 0.26
Nodes (4): Address, Known, Partner, SyncStore

### Community 202 - "Phrasebook"
Cohesion: 0.26
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 205 - ".run"
Cohesion: 0.17
Nodes (4): GameScreenState, Loading, Ready, Unavailable

### Community 209 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 211 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 215 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 216 - "Haul"
Cohesion: 0.26
Nodes (10): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+2 more)

### Community 217 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 218 - "EngineTransport.kt"
Cohesion: 0.27
Nodes (3): EngineLauncher, EngineTransport, ProcessTransport

### Community 219 - "Leanings.kt"
Cohesion: 0.41
Nodes (8): Evidence, leanings(), likeliest(), rootOf(), Slope, solve(), uncertainty(), learn()

### Community 220 - "ChessForge: assessment and plan"
Cohesion: 0.17
Nodes (12): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones (+4 more)

### Community 228 - "Phone"
Cohesion: 0.44
Nodes (7): `another username is not even noticed, and a code that is refused shares nothing`(), becomePartners(), meet(), Phone, `two devices with the same username are confirmed once, and then share everything by themselves`(), waitFor(), waitUntilAlike()

### Community 229 - "pi"
Cohesion: 0.31
Nodes (5): aim(), fading(), hop(), Pose, wave()

### Community 234 - "Sight"
Cohesion: 0.31
Nodes (6): Sight, Blind, Open, Still, Vision, VisionTask

### Community 235 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 240 - "ColorTheme"
Cohesion: 0.22
Nodes (9): toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+1 more)

### Community 243 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 249 - "PartnerStatus"
Cohesion: 0.25
Nodes (8): PartnerStatus, AWAY, FAILED, FORGOTTEN, NEAR, OLDER_HERE, OLDER_THERE, SYNCING

### Community 250 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 251 - "Mark"
Cohesion: 0.25
Nodes (5): Mark, DANGER, FOCUS, GOOD, OWN

### Community 253 - "Standing"
Cohesion: 0.29
Nodes (7): Standing, Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 255 - ".weights"
Cohesion: 0.48
Nodes (4): chances(), normalise(), Usual, The Twin as an opponent

### Community 257 - "EvidenceViewModel.kt"
Cohesion: 0.38
Nodes (4): Claim, Counted, Mistake, EvidenceViewModel

### Community 258 - "material"
Cohesion: 0.43
Nodes (6): glass(), material(), between(), math_of(), node(), steps()

### Community 260 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 261 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 264 - "Ending"
Cohesion: 0.33
Nodes (6): Ending, BLACK, DRAW, GOES_ON, NONE, WHITE

### Community 265 - "Question"
Cohesion: 0.33
Nodes (6): Question, COACHING, DETAILS, DRAW, FINISH, RESIGN

### Community 268 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 269 - "StudyState"
Cohesion: 0.40
Nodes (5): Result, StudyState, Finished, Loading, Ready

### Community 270 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 273 - "Goal"
Cohesion: 0.50
Nodes (4): Goal, DRAW, MATE, QUEEN

### Community 274 - "Origin"
Cohesion: 0.50
Nodes (4): Origin, ENGINE, GAME, OWN

### Community 277 - "SideChoice"
Cohesion: 0.50
Nodes (4): SideChoice, BLACK, RANDOM, WHITE

### Community 279 - "Answer"
Cohesion: 0.50
Nodes (4): Answer, BUSY, HERE, STRANGER

## Knowledge Gaps
- **776 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+771 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1867 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **464 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Move` connect `Move` to `Position`, `AppContainer.kt`, `Game`, `GamePanels.kt`, `ChessForgeApp.kt`, `LabViewModel.kt`, `Quiet`, `MoveReview`, `Chessboard.kt`, `Lesson`, `ReviewRepository`, `AppTest.kt`, `assertthat`, `Step`, `PracticeViewModelTest`, `LabActions`, `SparringViewModel.kt`, `TwinLab.kt`, `OpeningsViewModel.kt`, `EndgameViewModel`, `CoachWriter`, `LabScreen.kt`, `StudyUi`, `NewGameTest.kt`, `TwinRepository.kt`, `CastlingRights`, `GameUiState`, `Line`, `.new`, `GameSession`, `GameReview`, `.parse`, `TimeControl`, `ChessboardTest.kt`, `NotebookRepository`, `SparringViewModelTest`, `BoardTiltTest.kt`, `CaptureScene.kt`, `StudyViewModelTest.kt`, `BoardStyle.kt`, `EndgameActions`, `SparringActions`, `BoardInput`, `Coach`, `Reading.kt`, `GameViewModel`, `.parseUci`, `Habits`, `Step`, `.play`, `Judge`, `.game`, `ImportViewModel.kt`, `SparringsScreen.kt`, `Twin`, `NoPracticeActions`, `EndgameWindowsTest.kt`, `.lapse`, `reactionTo`, `Sight`, `.write`, `Mark`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _776 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Position` be split into smaller, more focused modules?**
  _Cohesion score 0.027297031096102434 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Position` to `AppContainer.kt`, `Game`, `GamePanels.kt`, `ChessForgeApp.kt`, `LabViewModel.kt`, `Quiet`, `MoveReview`, `Chessboard.kt`, `Components.kt`, `Art`, `ReviewRepository`, `AppTest.kt`, `assertthat`, `Step`, `PracticeViewModelTest`, `Charts.kt`, `Move`, `LabActions`, `SparringViewModel.kt`, `TwinLab.kt`, `PiecePainter.kt`, `SettingsScreen.kt`, `OpeningsViewModel.kt`, `CoachWriter`, `.ui`, `Storage`, `Expressions.kt`, `PhotoPanel.kt`, `LabScreen.kt`, `.runTest`, `NewGameTest.kt`, `PlayWindowsTest.kt`, `CastlingRights`, `TiltedView`, `GameUiState`, `Line`, `CoachTest`, `.new`, `GameSession`, `ChessForgeTheme`, `GameScreen`, `GameReview`, `.parse`, `TimeControl`, `ChessboardTest.kt`, `PieceShadowsTest.kt`, `NotebookRepository`, `Mood`, `BoardTiltTest.kt`, `CaptureScene.kt`, `BoardStyle.kt`, `GameFiles.kt`, `Coach`, `Reading.kt`, `.game`, `BuildHostEngine`, `.parse`, `RemindersInAppTest.kt`, `Step`, `LabViewModelTest`, `Piece`, `.read`, `Reading`, `PlayerRow`, `Remark`, `ImportViewModel.kt`, `GameText.kt`, `SparringsScreen.kt`, `StrategyTest`, `Sight`, `Look`, `.import`, `Standing`, `GameDetails`, `SideChoice`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Should `AppContainer.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.030372988961835365 - nodes in this community are weakly interconnected._
- **Why does `Square` connect `Position` to `AppContainer.kt`, `GamePanels.kt`, `ChessForgeApp.kt`, `MoveReview`, `Chessboard.kt`, `Lesson`, `AppTest.kt`, `assertthat`, `Step`, `Charts.kt`, `Move`, `CoachWriter`, `Cue`, `PhotoPanel.kt`, `Spot`, `BoardSurface.kt`, `StudyUi`, `CastlingRights`, `TiltedView`, `Line`, `TableArtist.kt`, `GameReview`, `.parse`, `ChessboardTest.kt`, `PieceShadowsTest.kt`, `CaptureScene.kt`, `BoardInput`, `Reading.kt`, `.parse`, `PhotoScore.kt`, `Step`, `Piece`, `Reading`, `createcomposerule`, `.traits`, `.parse`, `Sight`, `ReadingTest`, `Mark`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.03588366890380313 - nodes in this community are weakly interconnected._