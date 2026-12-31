# Graph Report - ChessForge (2026-12-31)

## Corpus Check
- 420 files · ~372,471 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 110 file(s) not represented in the graph (top: .xml 92, .ttf 5, .tsv 4)

## Summary
- 7062 nodes · 22920 edges · 412 communities (161 shown, 251 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 1196 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `01e8f5e2`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- Components.kt
- Move
- Game
- ChessForgeApp.kt
- Charts.kt
- GameMode
- Count
- AppTest
- Side
- ProgressScreen.kt
- PracticeViewModel.kt
- Lesson
- Measure
- Chessboard.kt
- GameActions
- SearchRequest
- Cause
- Panels.kt
- UciEngine
- Step
- Piece
- sounds.py
- Appearance.kt
- Style
- Updater
- ReviewRepository
- Art
- Twin
- ReviewDao
- EndgameViewModel.kt
- ChessboardTest.kt
- Square
- CoachCard.kt
- AppContainer.kt
- pieces.py
- TiltedView
- Cue
- Backups.kt
- ProgressViewModel.kt
- GameViewModel
- Expressions.kt
- ChessEngine
- Chessboard
- planToday
- CoachWriter
- PiecePainter.kt
- TipFinder
- Endgame
- Sound
- Benchmarks.kt
- PieceType
- GameRecord
- TwinRepository.kt
- .describe
- ListRow
- RetoldTest.kt
- Trap
- PlayWindowsTest.kt
- Line
- GameSessionTest
- Take
- ComputerLevel
- SettingsScreen.kt
- MainActivity.kt
- ScreensTest
- Settings.kt
- TwinState
- RemindersTest.kt
- Deed
- Choice
- PositionTest
- GameEntity.kt
- StudyRepository
- UpdaterTest
- OpeningsViewModel.kt
- TwinLab.kt
- GameSession
- CoachTest
- BoardTiltTest.kt
- EnglishTest.kt
- GameRepository
- StyledCharacterTest
- LabViewModel
- HootArtist
- SoundPlayerTest.kt
- StudyActions
- Mood
- CaptureScene.kt
- Rig
- Call
- Advice
- NotebookRepository
- StudyViewModelTest.kt
- Version
- JournalEntry
- Reminders.kt
- CoachWriter.kt
- JournalRepository
- CoachPanel.kt
- GameUiState
- boards.py
- Variations
- HomeScreen
- Strategy
- Installer.kt
- CoachWriterTest
- ChessForgeApplication.kt
- GameFiles.kt
- .parse
- .new
- BoardColors
- GameSoundsTest.kt
- EndgameActions
- TableArtist
- BuildHostEngine
- MoveTree
- PracticeEntities.kt
- NamedOpening
- Trait
- .ui
- steps
- .read
- PlayerModelTest
- GameDrop.kt
- CaptureSceneTest.kt
- sample_people.py
- Reading.kt
- TeachingRepository.kt
- LabUi
- GameScreen
- RecordTest
- steps
- WithSounds
- ReminderUi.kt
- ProgressActions
- BoardSurface.kt
- Measuring.kt
- .parseUci
- LabViewModelTest
- SoundPlayer
- Remark
- SoundsInAppTest
- README.md
- UpdateUi.kt
- Example
- UciMessage
- LabWindowsTest
- knowledge.yml
- release.yml
- Coaching
- PieceShadows.kt
- WindowsTest
- HootAliveTest.kt
- MoveReview
- BoardSurfaceTest.kt
- TestGames
- MistakesActions
- NewGameTest.kt
- StudySoundsTest.kt
- checks.yml
- Updates.kt
- RemindersInAppTest
- BoardGalleryTest.kt
- Phrasebook
- Storage
- Meaning
- .game
- ImportViewModel.kt
- .`a backup brings everything to another device`
- Reminders
- TalkWriterTest
- PersistenceTest.kt
- Ground
- Note
- SoundPlayer.kt
- BoardPaletteTest.kt
- .parse
- ReviewTest
- GameText.kt
- OwnMarks.kt
- UpdatesTest
- UpdateJob.kt
- BoardFactsTest
- TwinStorageTest
- Level
- ProfileTest
- ChessForge: assessment and plan
- StudyWindowsTest.kt
- Opponent
- EndgameWindowsTest.kt
- steps
- ColorThemesTest
- VoiceTest
- .leave
- GameLayout
- PuzzleScore.kt
- AmbushCardTest.kt
- CarvedStyle
- PieceShadowsTest.kt
- .layout
- findTips
- .lapse
- .read
- OpeningsTest
- .game
- ChartsTest.kt
- TiltedBoardTest.kt
- JournalTheme
- JournalActions
- Portrait.kt
- .load
- Milestone
- Roadmap
- .of
- CastlingRights
- MoveTreeTest
- PerftTest
- .traits
- createcomposerule
- The player model
- WarmUpTest
- CaptureAnimation
- .import
- .tasks
- include
- LabPanel
- TaskTextTest.kt
- material
- DragAndDropTarget
- hooks/knowledge.sh
- CoachDetail
- JournalThemesTest
- FakeDevice
- PrivacyTest.kt
- Persona
- Temper
- Question
- AmbushStage
- LabDialog

## God Nodes (most connected - your core abstractions)
1. `Move` - 302 edges
2. `Position` - 283 edges
3. `Side` - 265 edges
4. `Square` - 188 edges
5. `Game` - 160 edges
6. `GameMode` - 101 edges
7. `Quiet()` - 92 edges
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
- `3. Technology and dependencies` --references--> `nextReminder()`  [INFERRED]
  docs/ASSESSMENT.md → core/player/src/main/kotlin/com/chessforge/player/Reminder.kt
- `Does it hold up?` --references--> `PlayerModelTest`  [INFERRED]
  docs/PLAYER_MODEL.md → core/player/src/test/kotlin/com/chessforge/player/PlayerModelTest.kt

## Import Cycles
- None detected.

## Communities (412 total, 251 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.08
Nodes (7): LicencesScreen(), AmbushUi, forge(), ForgeBackground(), AngleSheet(), canTiltBoard(), GameMetrics

### Community 1 - "Components.kt"
Cohesion: 0.05
Nodes (61): item(), NotesScreen(), OpeningsScreen(), Page(), Repertoire(), Found(), ImportScreen(), problem() (+53 more)

### Community 2 - "Move"
Cohesion: 0.05
Nodes (27): Witness, captured(), Exchange, Structure, IllegalMoveException, Move, Position, TerminalState (+19 more)

### Community 3 - "Game"
Cohesion: 0.04
Nodes (27): Analyst, Key, Effort, LIVE, REVIEW, THREAT, Coach, ComputerOpponent (+19 more)

### Community 4 - "ChessForgeApp.kt"
Cohesion: 0.04
Nodes (51): actions(), UpdateActions, AmbushesRoute, BottomTabs(), ChessForgeApp(), EditorRoute, EndgameDestination(), EndgameRoute (+43 more)

### Community 5 - "Charts.kt"
Cohesion: 0.04
Nodes (28): Working here, Language, Bar, column(), curve(), Form, COLUMNS, LINE (+20 more)

### Community 6 - "GameMode"
Cohesion: 0.06
Nodes (16): Evaluated, JournalTest, NotebookTest, StudyStorageTest, TeachingStorageTest, EngineLine, Score, Centipawns (+8 more)

### Community 7 - "Count"
Cohesion: 0.05
Nodes (52): Problems, Entry, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown (+44 more)

### Community 9 - "Side"
Cohesion: 0.05
Nodes (14): Random, Fen, Side, BLACK, WHITE, San, Imported, Repertoire (+6 more)

### Community 10 - "ProgressScreen.kt"
Cohesion: 0.07
Nodes (46): RecordActions, Rating, LookBack, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead() (+38 more)

### Community 11 - "PracticeViewModel.kt"
Cohesion: 0.06
Nodes (22): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+14 more)

### Community 12 - "Lesson"
Cohesion: 0.06
Nodes (43): AcademyActions, Academy, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE (+35 more)

### Community 13 - "Measure"
Cohesion: 0.04
Nodes (52): Baseline, Estimate, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME (+44 more)

### Community 14 - "Chessboard.kt"
Cohesion: 0.04
Nodes (8): Finished(), AngleSlider(), CapturePreview(), Shown, Gaze, Hoot(), towards(), call()

### Community 15 - "GameActions"
Cohesion: 0.04
Nodes (4): GameActions, handleShortcut(), GameActions, NoActions

### Community 16 - "SearchRequest"
Cohesion: 0.06
Nodes (21): BundledEngineTest, captureBefore(), WinChance, EngineException, EngineStrength, Full, Limited, SearchLimits (+13 more)

### Community 17 - "Cause"
Cohesion: 0.06
Nodes (37): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+29 more)

### Community 19 - "Panels.kt"
Cohesion: 0.07
Nodes (40): EditorScreen(), LabActions, LabHeader(), LabMenu(), LabScreen(), title(), color(), ContinuationRow() (+32 more)

### Community 20 - "UciEngine"
Cohesion: 0.08
Nodes (12): UciEngine, StockfishIntegrationTest, UciEngineTest, EngineTransport, Launcher, ScriptedEngine, main(), Finished (+4 more)

### Community 21 - "Step"
Cohesion: 0.05
Nodes (36): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+28 more)

### Community 22 - "Piece"
Cohesion: 0.05
Nodes (42): Piece, BLACK_BISHOP, BLACK_KING, BLACK_KNIGHT, BLACK_PAWN, BLACK_QUEEN, BLACK_ROOK, WHITE_BISHOP (+34 more)

### Community 23 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 24 - "Appearance.kt"
Cohesion: 0.05
Nodes (47): Notation, FIGURINES, LETTERS, palette(), toBoardStyle(), toCaptureStyle(), toMaterial(), toPieceSet() (+39 more)

### Community 25 - "Style"
Cohesion: 0.08
Nodes (27): Style, ATTACKER, COUNTERATTACKER, DEFENDER, ENDGAME, GAMBITEER, HUNTER, INITIATIVE (+19 more)

### Community 26 - "Updater"
Cohesion: 0.09
Nodes (18): Release, ReleaseFeed, Surroundings, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY (+10 more)

### Community 27 - "ReviewRepository"
Cohesion: 0.07
Nodes (20): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, GameReview, decodeLines() (+12 more)

### Community 28 - "Art"
Cohesion: 0.04
Nodes (48): View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS, BOX (+40 more)

### Community 29 - "Twin"
Cohesion: 0.12
Nodes (18): Phase, ENDGAME, MIDDLEGAME, OPENING, Evidence, leanings(), Lesson, likeliest() (+10 more)

### Community 30 - "ReviewDao"
Cohesion: 0.10
Nodes (9): CountRow, ExampleRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow (+1 more)

### Community 31 - "EndgameViewModel.kt"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 33 - "Square"
Cohesion: 0.11
Nodes (9): Square, BoardChange, Travel, BoardInput, pieceName(), rememberMotion(), SquareNode(), SquareNodes() (+1 more)

### Community 34 - "CoachCard.kt"
Cohesion: 0.08
Nodes (12): isTested(), rememberSpeech(), Speech, SpokenText(), Aside(), asideSize(), CardChoice, CoachCard() (+4 more)

### Community 35 - "AppContainer.kt"
Cohesion: 0.07
Nodes (13): AppContainer, Past, rememberSaveEverything(), Ambushes, Entry, Experience, NEW, OFTEN (+5 more)

### Community 36 - "pieces.py"
Cohesion: 0.08
Nodes (23): bishop(), box(), closed(), cut(), encoded(), foot(), king(), knight() (+15 more)

### Community 37 - "TiltedView"
Cohesion: 0.11
Nodes (6): BoardGeometry, BoardView, FlatView, tallness(), TiltedView, boardView()

### Community 38 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 39 - "Backups.kt"
Cohesion: 0.06
Nodes (7): BackupContents, BackupException, Problem, NEWER, UNREADABLE, runOut(), ReminderJob

### Community 40 - "ProgressViewModel.kt"
Cohesion: 0.08
Nodes (11): LibraryState, Loading, Ready, LibraryViewModel, Claim, Counted, Mistake, EvidenceViewModel (+3 more)

### Community 41 - "GameViewModel"
Cohesion: 0.08
Nodes (7): GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 42 - "Expressions.kt"
Cohesion: 0.10
Nodes (9): isHeard(), opening(), toOwnMove(), toTheirMove(), whileWaiting(), react(), Reaction, reactionTo() (+1 more)

### Community 43 - "ChessEngine"
Cohesion: 0.08
Nodes (10): PonderTest, Counting, Indifferent, ChessEngine, EngineSettings, Counter, BundledStockfish, FakeEngine (+2 more)

### Community 44 - "Chessboard"
Cohesion: 0.18
Nodes (4): BoardStyle, Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 45 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 47 - "PiecePainter.kt"
Cohesion: 0.12
Nodes (9): CarvedPieces, CarvedSet, CarvedView, MaterialSample(), PieceDrawings, piecePainter(), rememberCarvedPieces(), PieceContrastTest (+1 more)

### Community 48 - "TipFinder"
Cohesion: 0.12
Nodes (5): findLapse(), Lapse, LapseFinder, TipFinder, WarmUp

### Community 49 - "Endgame"
Cohesion: 0.09
Nodes (9): Endgame, Goal, DRAW, MATE, QUEEN, EndgamesTest, Judge, RepertoireTest (+1 more)

### Community 50 - "Sound"
Cohesion: 0.05
Nodes (36): clockSound(), Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK (+28 more)

### Community 51 - "Benchmarks.kt"
Cohesion: 0.08
Nodes (9): Benchmarks, playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator, Numbers, On real devices (+1 more)

### Community 52 - "PieceType"
Cohesion: 0.09
Nodes (32): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+24 more)

### Community 53 - "GameRecord"
Cohesion: 0.18
Nodes (3): encodeLines(), ReviewStorageTest, GameRecord

### Community 54 - "TwinRepository.kt"
Cohesion: 0.13
Nodes (6): StorageQueue, LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 55 - ".describe"
Cohesion: 0.12
Nodes (7): change(), Diary, Span, MONTH, WEEK, Stretch, LookBackTest

### Community 56 - "ListRow"
Cohesion: 0.11
Nodes (15): TrainActions, AcademyScreen(), CourseCard(), Lessons(), Next(), reason(), status(), InTheHead() (+7 more)

### Community 57 - "RetoldTest.kt"
Cohesion: 0.10
Nodes (10): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell() (+2 more)

### Community 58 - "Trap"
Cohesion: 0.13
Nodes (19): TrapAvoided, Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Show (+11 more)

### Community 59 - "PlayWindowsTest.kt"
Cohesion: 0.14
Nodes (8): TimeControl, PlayWindowsTest, WindowsCoachTest, WindowsGameTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 60 - "Line"
Cohesion: 0.16
Nodes (31): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+23 more)

### Community 61 - "GameSessionTest"
Cohesion: 0.23
Nodes (4): ComputerOpponent, GameSessionTest, Negotiator, SlowOpponent

### Community 62 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 63 - "ComputerLevel"
Cohesion: 0.09
Nodes (16): TeacherTest, Memory, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4 (+8 more)

### Community 64 - "SettingsScreen.kt"
Cohesion: 0.20
Nodes (25): Settings, Angle(), Boards(), BoardSection(), Captures(), Choices(), CoachSection(), ForgetPlayer() (+17 more)

### Community 65 - "MainActivity.kt"
Cohesion: 0.08
Nodes (10): MainActivity, toColorTheme(), ColorTheme, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS (+2 more)

### Community 66 - "ScreensTest"
Cohesion: 0.09
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 67 - "Settings.kt"
Cohesion: 0.08
Nodes (11): PieceStyle, CLASSIC, PRINT, SOFT, STAUNTON, SettingsRepository, Keys, SoundMode (+3 more)

### Community 68 - "TwinState"
Cohesion: 0.12
Nodes (3): TwinState, TwinCardTest, ComponentSoundsTest

### Community 69 - "RemindersTest.kt"
Cohesion: 0.13
Nodes (8): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL, OnTheTable, RemindersTest

### Community 70 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 71 - "Choice"
Cohesion: 0.10
Nodes (13): material(), Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY (+5 more)

### Community 73 - "GameEntity.kt"
Cohesion: 0.09
Nodes (25): GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity(), toRecord(), toSummary() (+17 more)

### Community 74 - "StudyRepository"
Cohesion: 0.16
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 76 - "OpeningsViewModel.kt"
Cohesion: 0.11
Nodes (7): OpeningsActions, RepertoireLine, OpeningWords, OpeningsActions, KeptLine, OpeningsUi, OpeningsViewModel

### Community 77 - "TwinLab.kt"
Cohesion: 0.14
Nodes (15): EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, check(), learn(), look(), main() (+7 more)

### Community 78 - "GameSession"
Cohesion: 0.14
Nodes (8): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, SessionState, Turn

### Community 79 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 80 - "BoardTiltTest.kt"
Cohesion: 0.15
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 81 - "EnglishTest.kt"
Cohesion: 0.12
Nodes (3): Languages, EnglishTest, firstDayOfWeek()

### Community 82 - "GameRepository"
Cohesion: 0.11
Nodes (4): GameDao, GameRepository, played(), GameStore

### Community 83 - "StyledCharacterTest"
Cohesion: 0.14
Nodes (3): AmbushTest, openingOf(), StyledCharacterTest

### Community 84 - "LabViewModel"
Cohesion: 0.12
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 85 - "HootArtist"
Cohesion: 0.14
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 88 - "Mood"
Cohesion: 0.07
Nodes (28): hintActs(), resultActs(), reviewActs(), Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING (+20 more)

### Community 89 - "CaptureScene.kt"
Cohesion: 0.20
Nodes (13): Actor, Capture, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP, SPOTLIGHT (+5 more)

### Community 91 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 92 - "Advice"
Cohesion: 0.18
Nodes (16): Advice, Alternative, Threat, Teacher, Thought, BeenHere, Moment, Nudge (+8 more)

### Community 93 - "NotebookRepository"
Cohesion: 0.18
Nodes (4): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity

### Community 94 - "StudyViewModelTest.kt"
Cohesion: 0.22
Nodes (19): Topic, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`(), `falling for a trap shows how it works, and any sound move walks past it`(), finished() (+11 more)

### Community 95 - "Version"
Cohesion: 0.14
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 96 - "JournalEntry"
Cohesion: 0.14
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 97 - "Reminders.kt"
Cohesion: 0.14
Nodes (9): isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF, usualTime() (+1 more)

### Community 98 - "CoachWriter.kt"
Cohesion: 0.08
Nodes (19): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+11 more)

### Community 99 - "JournalRepository"
Cohesion: 0.19
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 100 - "CoachPanel.kt"
Cohesion: 0.20
Nodes (18): ambushContent(), aside(), coachContent(), currentMarks(), currentRemark(), greeting(), openingLine(), overviewText() (+10 more)

### Community 101 - "GameUiState"
Cohesion: 0.20
Nodes (19): BrowseControls(), Captured(), ClockFace(), clockText(), FriendCard(), gameButtons(), MoveCell(), MoveRow() (+11 more)

### Community 102 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 103 - "Variations"
Cohesion: 0.16
Nodes (8): NamedVariation, Variations, Famous, OwnOpenings, Tally, OwnOpeningsTest, Lore, Noticed

### Community 104 - "HomeScreen"
Cohesion: 0.18
Nodes (12): NewTwoPlayerGameRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents(), Today() (+4 more)

### Community 105 - "Strategy"
Cohesion: 0.08
Nodes (25): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+17 more)

### Community 106 - "Installer.kt"
Cohesion: 0.11
Nodes (7): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver

### Community 108 - "ChessForgeApplication.kt"
Cohesion: 0.12
Nodes (9): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, UpdateMode, AUTOMATIC, OFF, TELL, ReminderOwner (+1 more)

### Community 111 - ".new"
Cohesion: 0.26
Nodes (5): beginning(), GameResult, toRecord(), GameTest, play()

### Community 112 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 114 - "EndgameActions"
Cohesion: 0.14
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 115 - "TableArtist"
Cohesion: 0.14
Nodes (4): ground(), rememberTableArtist(), TableArtist, Standing

### Community 117 - "MoveTree"
Cohesion: 0.17
Nodes (3): MoveTree, Pgn, Branch

### Community 118 - "PracticeEntities.kt"
Cohesion: 0.19
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 119 - "NamedOpening"
Cohesion: 0.17
Nodes (7): NamedOpening, OpeningNames, positionKey(), OpeningTree, TrapStage, main(), OpeningTreeTest

### Community 120 - "Trait"
Cohesion: 0.09
Nodes (23): Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK, COUNTER (+15 more)

### Community 122 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 125 - "GameDrop.kt"
Cohesion: 0.15
Nodes (7): GameDrop(), mayBeGames(), toIntent(), colors(), ColorThemeSample(), Tint, turned()

### Community 127 - "sample_people.py"
Cohesion: 0.16
Nodes (5): games(), main(), main(), row(), seconds()

### Community 128 - "Reading.kt"
Cohesion: 0.21
Nodes (17): isMated(), isMating(), Observation, advanced(), Decision, earlyQueen(), hasShieldedKing(), isForcing() (+9 more)

### Community 129 - "TeachingRepository.kt"
Cohesion: 0.20
Nodes (4): TeachingRepository, Stored, TopicDao, TopicEntity

### Community 130 - "LabUi"
Cohesion: 0.20
Nodes (6): Company(), reactionTo(), EngineUi, LabUi, CompanyTest, asideContent()

### Community 131 - "GameScreen"
Cohesion: 0.31
Nodes (6): GameHeader(), GameMenu(), GameParts, GameScreen(), rememberResultShown(), settledOrientation()

### Community 133 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 134 - "WithSounds"
Cohesion: 0.18
Nodes (3): CapturePreviewTest, WithSounds(), SoundsTest

### Community 135 - "ReminderUi.kt"
Cohesion: 0.15
Nodes (5): playTune(), rememberAsking(), ReminderQuestion(), ReminderSettings(), write()

### Community 137 - "BoardSurface.kt"
Cohesion: 0.18
Nodes (4): BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 138 - "Measuring.kt"
Cohesion: 0.18
Nodes (13): `every lesson explains, shows, lets the player try, warns, asks and comes back`(), `every revision has tasks the player has not seen`(), `the curriculum leaves nothing out`(), check(), decisions(), decode(), lapses(), main() (+5 more)

### Community 139 - ".parseUci"
Cohesion: 0.29
Nodes (3): StockfishOpponentTest, Fan, FixedEngine

### Community 141 - "SoundPlayer"
Cohesion: 0.16
Nodes (3): SoundPlayer, Press, Sounds

### Community 142 - "Remark"
Cohesion: 0.27
Nodes (3): Remark, Puns, TalkWriter

### Community 144 - "README.md"
Cohesion: 0.13
Nodes (12): ChessForge, The knowledge base must always fit the code, Build, ChessForge, Knowledge base, Languages, Layout, Licences (+4 more)

### Community 145 - "UpdateUi.kt"
Cohesion: 0.22
Nodes (8): permissionScreen(), reason(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateQuestion(), UpdateSettings()

### Community 146 - "Example"
Cohesion: 0.19
Nodes (13): GameSummary, Example, draggable(), GameCard(), LibraryScreen(), outcomeArt(), gameTitle(), Unfinished() (+5 more)

### Community 147 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 149 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 150 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 151 - "Coaching"
Cohesion: 0.13
Nodes (11): Coaching, EVERYTHING, HINTS, LIVELY, MISTAKES, OFF, TwoPlayers, Seating (+3 more)

### Community 152 - "PieceShadows.kt"
Cohesion: 0.22
Nodes (3): Patch, PieceShadows, Slice

### Community 155 - "MoveReview"
Cohesion: 0.17
Nodes (8): MoveReview, rings(), BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN

### Community 161 - "checks.yml"
Cohesion: 0.12
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 165 - "Phrasebook"
Cohesion: 0.24
Nodes (3): Phrasebook, Deck, PhrasebookTest

### Community 167 - "Meaning"
Cohesion: 0.21
Nodes (9): ForgeColors, Meaning, CAREFUL, GOOD, LEARNED, MISTAKE, PLAIN, TRAP (+1 more)

### Community 168 - ".game"
Cohesion: 0.26
Nodes (4): PgnProblem, PgnReader, Node, Reader

### Community 169 - "ImportViewModel.kt"
Cohesion: 0.28
Nodes (3): PgnGame, ImportState, ImportViewModel

### Community 173 - "PersistenceTest.kt"
Cohesion: 0.30
Nodes (8): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`()

### Community 174 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 175 - "Note"
Cohesion: 0.23
Nodes (3): NotesActions, Note, NotesActions

### Community 180 - "GameText.kt"
Cohesion: 0.32
Nodes (12): drawOffer(), notice(), coachingText(), gameKind(), levelDescription(), moveNumber(), outcomeText(), playerName() (+4 more)

### Community 186 - "Level"
Cohesion: 0.15
Nodes (12): Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, toDetail(), Detail (+4 more)

### Community 188 - "ChessForge: assessment and plan"
Cohesion: 0.15
Nodes (13): 10. Testing strategy, 1. Repository assessment, 2. Application architecture, 3. Technology and dependencies, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design (+5 more)

### Community 190 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 192 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 196 - "GameLayout"
Cohesion: 0.36
Nodes (7): chooseGameLayout(), GameLayout, Book, Scrolling, SideBySide, Stacked, Tabletop

### Community 197 - "PuzzleScore.kt"
Cohesion: 0.24
Nodes (5): PuzzleAgreementTest, Agreement, main(), Puzzle, score()

### Community 198 - "AmbushCardTest.kt"
Cohesion: 0.29
Nodes (3): Tip, Advise, AmbushCardTest

### Community 199 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 213 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 214 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 221 - "The player model"
Cohesion: 0.22
Nodes (9): Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model, The Twin as an opponent, What is counted, What is usual (+1 more)

### Community 223 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 226 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 228 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 230 - "material"
Cohesion: 0.43
Nodes (6): glass(), material(), between(), math_of(), node(), steps()

### Community 232 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 233 - "CoachDetail"
Cohesion: 0.33
Nodes (6): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD

### Community 239 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 241 - "Question"
Cohesion: 0.50
Nodes (4): Question, COACHING, DRAW, RESIGN

### Community 242 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 243 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

## Knowledge Gaps
- **722 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+717 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1490 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **251 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Position` connect `Move` to `GamePanels.kt`, `Game`, `ChessForgeApp.kt`, `GameMode`, `Side`, `PracticeViewModel.kt`, `Chessboard.kt`, `SearchRequest`, `Cause`, `AppTest.kt`, `Panels.kt`, `UciEngine`, `Step`, `Piece`, `ReviewRepository`, `ChessboardTest.kt`, `Square`, `AppContainer.kt`, `Backups.kt`, `ChessEngine`, `Chessboard`, `CoachWriter`, `TipFinder`, `Endgame`, `PieceType`, `RetoldTest.kt`, `Trap`, `Line`, `SettingsScreen.kt`, `Choice`, `GameEntity.kt`, `TwinLab.kt`, `CoachTest`, `BoardTiltTest.kt`, `GameRepository`, `StyledCharacterTest`, `CaptureScene.kt`, `Advice`, `StudyViewModelTest.kt`, `JournalEntry`, `CoachWriter.kt`, `JournalRepository`, `CoachPanel.kt`, `GameUiState`, `Variations`, `CoachWriterTest`, `.parse`, `.new`, `MoveTree`, `NamedOpening`, `CaptureSceneTest.kt`, `LabUi`, `Example`, `UciMessage`, `LabWindowsTest`, `MoveReview`, `TestGames`, `.game`, `ImportViewModel.kt`, `ReviewTest`, `findTips`, `.lapse`, `TiltedBoardTest.kt`, `.load`, `CastlingRights`?**
  _High betweenness centrality (0.093) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _722 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07750138197899392 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `Components.kt`, `Game`, `ChessForgeApp.kt`, `GameMode`, `AppTest`, `Side`, `PracticeViewModel.kt`, `Chessboard.kt`, `SearchRequest`, `AppTest.kt`, `Panels.kt`, `Step`, `Piece`, `Style`, `ReviewRepository`, `Twin`, `EndgameViewModel.kt`, `ChessboardTest.kt`, `Square`, `AppContainer.kt`, `Backups.kt`, `GameViewModel`, `ChessEngine`, `Chessboard`, `CoachWriter`, `TipFinder`, `Endgame`, `PieceType`, `TwinRepository.kt`, `Trap`, `Line`, `Choice`, `GameEntity.kt`, `OpeningsViewModel.kt`, `TwinLab.kt`, `GameSession`, `BoardTiltTest.kt`, `StyledCharacterTest`, `LabViewModel`, `StudyActions`, `CaptureScene.kt`, `Advice`, `NotebookRepository`, `StudyViewModelTest.kt`, `CoachWriter.kt`, `CoachPanel.kt`, `GameUiState`, `Variations`, `.new`, `EndgameActions`, `MoveTree`, `NamedOpening`, `.read`, `CaptureSceneTest.kt`, `Reading.kt`, `LabUi`, `Measuring.kt`, `.parseUci`, `LabWindowsTest`, `MoveReview`, `BoardGalleryTest.kt`, `.game`, `ImportViewModel.kt`, `PersistenceTest.kt`, `.parse`, `OwnMarks.kt`, `StudyWindowsTest.kt`, `EndgameWindowsTest.kt`, `PuzzleScore.kt`, `findTips`, `.lapse`, `TiltedBoardTest.kt`, `MoveTreeTest`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Should `Components.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.047136422136422135 - nodes in this community are weakly interconnected._
- **Why does `Side` connect `Side` to `GamePanels.kt`, `Move`, `Game`, `ChessForgeApp.kt`, `Charts.kt`, `GameMode`, `AppTest`, `PracticeViewModel.kt`, `Chessboard.kt`, `SearchRequest`, `AppTest.kt`, `Panels.kt`, `UciEngine`, `Step`, `Piece`, `ReviewRepository`, `ChessboardTest.kt`, `AppContainer.kt`, `TiltedView`, `Backups.kt`, `Expressions.kt`, `ChessEngine`, `Chessboard`, `CoachWriter`, `PiecePainter.kt`, `TipFinder`, `Endgame`, `PieceType`, `Trap`, `PlayWindowsTest.kt`, `Line`, `GameSessionTest`, `ComputerLevel`, `SettingsScreen.kt`, `Choice`, `GameEntity.kt`, `OpeningsViewModel.kt`, `TwinLab.kt`, `GameSession`, `CoachTest`, `BoardTiltTest.kt`, `GameRepository`, `Mood`, `CaptureScene.kt`, `Advice`, `NotebookRepository`, `CoachWriter.kt`, `CoachPanel.kt`, `GameUiState`, `Variations`, `GameFiles.kt`, `.parse`, `.new`, `GameSoundsTest.kt`, `BuildHostEngine`, `.ui`, `.read`, `CaptureSceneTest.kt`, `Reading.kt`, `LabUi`, `GameScreen`, `Measuring.kt`, `LabViewModelTest`, `Remark`, `Coaching`, `MoveReview`, `BoardGalleryTest.kt`, `ImportViewModel.kt`, `PersistenceTest.kt`, `GameText.kt`, `PieceShadowsTest.kt`, `findTips`, `TiltedBoardTest.kt`, `CastlingRights`, `.import`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `Move` be split into smaller, more focused modules?**
  _Cohesion score 0.05128205128205128 - nodes in this community are weakly interconnected._