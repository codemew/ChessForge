# Graph Report - ChessForge (2027-01-01)

## Corpus Check
- 445 files · ~400,075 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 114 file(s) not represented in the graph (top: .xml 95, .tsv 5, .ttf 5)

## Summary
- 7615 nodes · 25041 edges · 441 communities (177 shown, 264 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 1397 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `15f556dc`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GamePanels.kt
- AppContainer.kt
- Game
- Components.kt
- assertthat
- Move
- ComputerLevel
- UciEngine
- NoActions
- Count
- getvalue
- PracticeViewModelTest
- SparringViewModel
- Charts.kt
- ChessForgeApp.kt
- MoveReview
- AppTest
- Lesson
- Art
- Chessboard.kt
- Side
- GameUiState
- Square
- Reminders.kt
- sounds.py
- ProgressActions
- PieceType
- Measure
- Piece
- Step
- LabActions
- AppTest.kt
- pieces.py
- PgnGame
- ReviewDao
- Expressions.kt
- Delight.kt
- .ui
- EndgameViewModel
- Screens
- NamedOpening
- GameViewModel
- Updater
- SettingsScreen.kt
- CoachWriter
- Cue
- ScreensTest.kt
- BoardInput
- Chessboard
- planToday
- Endgame
- BoardStyle.kt
- Strategy
- TiltedView
- Sound
- .runTest
- StudyUi
- SoundsInAppTest.kt
- Mood
- GameSession
- Coach
- ReviewStorageTest
- ReviewRepository
- Take
- MainActivity.kt
- Settings.kt
- GameScreen
- .name
- .heading
- Appearance.kt
- TableArtist.kt
- TimeControl
- PlayWindowsTest.kt
- StudyRepository
- Progress
- EndgameScreen.kt
- LabViewModel
- UpdaterTest
- PiecePainter.kt
- ReminderUi.kt
- Deed
- PositionTest
- .read
- WindowsTest
- SoundPlayer
- Note
- HomeActions
- TrainActions
- CoachTest
- .new
- HootArtist
- BoardMarks
- EnglishTest.kt
- SoundPlayerTest.kt
- answers.py
- Merge
- NotebookRepository
- Trait
- Rig
- Call
- JournalRepository
- GameResult
- Installer.kt
- PieceShadowsTest.kt
- UpdatesTest.kt
- Meaning
- Look
- boards.py
- UpdateUi.kt
- EndgameActions
- JournalEntry
- Rating
- RemindersInAppTest.kt
- RetoldTest.kt
- TwinDao
- Version
- CoachWriterTest
- RemindersTest.kt
- .leave
- Updates.kt
- StyledCharacterTest
- Quality
- PracticeEntities.kt
- BoardColors
- SparringViewModelTest
- BoardTiltTest
- TalkTest.kt
- ChessForgeApplication.kt
- Company.kt
- ReminderMode
- TeachingRepository.kt
- LabUi
- .game
- steps
- PieceContrastTest.kt
- MoveTree
- MergeTest
- PlayerModelTest
- SparringActions
- JournalTheme
- BoardSurface.kt
- Throat.kt
- BuildHostEngine
- Reading.kt
- .parse
- LabViewModelTest
- steps
- MistakesScreen
- GameFiles
- Level
- checks.yml
- Capture
- abs
- UciMessage
- solve
- knowledge.yml
- release.yml
- Span
- Benchmarks.kt
- SettingsRepository
- .play
- Aloud
- Journey.kt
- sample_people.py
- BoardSurfaceTest.kt
- HootAliveTest.kt
- .parse
- Reminders
- Twin
- EndReason
- Habits
- PhoneReader
- EditorScreenTest.kt
- StudySoundsTest.kt
- CaptureSceneTest
- Storage
- SoundPlayer.kt
- TwinState
- TalkWriterTest
- TwinRepository.kt
- TeacherTest
- Kind
- .`a backup brings everything to another device`
- Ground
- ReviewTest
- StudyWindowsTest.kt
- .load
- StudyKind
- GameText.kt
- OwnMarks.kt
- ThroatTest
- Ambush
- README.md
- Trap
- LapseFinder
- BoardFactsTest
- .parse
- TwinStorageTest
- AnswersTest
- ProfileTest
- Opponent
- steps
- ColorThemesTest
- VoiceTest
- Question
- CarvedStyle
- OpeningsTest
- Studied
- reactionTo
- .layout
- .draw
- ColorThemes.kt
- .lapse
- MoveTreeTest
- .load
- Leanings.kt
- ChessForge: assessment and plan
- TiltedBoardTest
- StorytellerTest
- Milestone
- Roadmap
- LibraryViewModel
- .reached
- PerftTest
- .tasks
- .traits
- OpeningsViewModel
- WarmUpTest
- CaptureAnimation
- include
- ChessForge
- BundledEngineTest.kt
- .deeds
- Character
- LabPanel
- hooks/knowledge.sh
- Degree
- NotebookTest
- .weights
- ReminderTime
- .game
- Question
- UpdateActions
- PrivacyTest.kt
- Kind
- Arrival
- Temper
- GameDetails
- AmbushStage
- Work
- Reader
- LabDialog
- Claim

## God Nodes (most connected - your core abstractions)
1. `Move` - 337 edges
2. `Position` - 305 edges
3. `Side` - 293 edges
4. `Square` - 192 edges
5. `Game` - 171 edges
6. `GameMode` - 104 edges
7. `Quiet()` - 102 edges
8. `MoveReview` - 95 edges
9. `Art` - 94 edges
10. `Random` - 91 edges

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

## Communities (441 total, 264 thin omitted)

### Community 0 - "GamePanels.kt"
Cohesion: 0.06
Nodes (12): LicencesScreen(), line(), write(), forge(), ForgeBackground(), ScreenHeader(), call(), Heard (+4 more)

### Community 1 - "AppContainer.kt"
Cohesion: 0.04
Nodes (43): Cause, ALLOWED_MATE, ALLOWED_TACTIC, ENDGAME_CHOICE, LEFT_LOOSE, MIDDLEGAME_CHOICE, MISSED_MATE, MISSED_TACTIC (+35 more)

### Community 2 - "Game"
Cohesion: 0.04
Nodes (51): Threat, Analyst, Key, captureBefore(), Effort, LIVE, REVIEW, THREAT (+43 more)

### Community 3 - "Components.kt"
Cohesion: 0.05
Nodes (83): Row, OpeningsScreen(), Repertoire(), AcademyActions, AcademyScreen(), CourseCard(), Lessons(), Next() (+75 more)

### Community 4 - "assertthat"
Cohesion: 0.04
Nodes (17): Random, San, BackupContents, BackupException, Problem, NEWER, UNREADABLE, JournalTest (+9 more)

### Community 5 - "Move"
Cohesion: 0.04
Nodes (37): Witness, captured(), Exchange, Structure, IllegalMoveException, Move, Position, TerminalState (+29 more)

### Community 6 - "ComputerLevel"
Cohesion: 0.03
Nodes (63): GameSummary, ComputerLevel, LEVEL_1, LEVEL_10, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5 (+55 more)

### Community 7 - "UciEngine"
Cohesion: 0.04
Nodes (27): EngineLauncher, EngineTransport, ProcessLauncher, ProcessTransport, EngineSettings, UciEngine, StockfishIntegrationTest, UciEngineTest (+19 more)

### Community 9 - "Count"
Cohesion: 0.05
Nodes (37): Problems, Advice, LessHelp, LookAhead, LookTwice, Revise, SlowDown, Strengthen (+29 more)

### Community 10 - "getvalue"
Cohesion: 0.06
Nodes (9): GameDrop(), mayBeGames(), toIntent(), ThemeGalleryTest, ChartsTest, ArrowsTest, CapturePreviewTest, WithSounds() (+1 more)

### Community 11 - "PracticeViewModelTest"
Cohesion: 0.06
Nodes (21): buttons(), cardContent(), PracticeActions, PracticeHeader(), PracticeScreen(), remark(), PracticeState, Finished (+13 more)

### Community 12 - "SparringViewModel"
Cohesion: 0.07
Nodes (21): AnswerBook, Crossing, Answers, BookMove, Counter, Question, positionKey(), Choice (+13 more)

### Community 13 - "Charts.kt"
Cohesion: 0.05
Nodes (21): Bar, column(), curve(), Form, COLUMNS, LINE, RANGES, MonthChart() (+13 more)

### Community 14 - "ChessForgeApp.kt"
Cohesion: 0.05
Nodes (32): AmbushesRoute, EndgamesRoute, EntryRoute, follow(), GamesRoute, GreatGamesRoute, HomeRoute, ImportRoute (+24 more)

### Community 15 - "MoveReview"
Cohesion: 0.07
Nodes (24): Advice, Alternative, Lapse, Capture, MoveReview, Memory, Fresh, Teacher (+16 more)

### Community 17 - "Lesson"
Cohesion: 0.07
Nodes (38): AcademyActions, Course, Lesson, Ability, CALCULATION, DECISIONS, DEFENCE, ENDGAMES (+30 more)

### Community 18 - "Art"
Cohesion: 0.03
Nodes (49): outcomeArt(), View, FRIENDS, OPPONENTS, TODAY, Art, BACK, BOOKS (+41 more)

### Community 19 - "Chessboard.kt"
Cohesion: 0.05
Nodes (5): AngleSlider(), Gaze, Hoot(), isTested(), towards()

### Community 20 - "Side"
Cohesion: 0.06
Nodes (25): Phase, ENDGAME, MIDDLEGAME, OPENING, material(), findTips(), StrategyTest, CastlingRights (+17 more)

### Community 21 - "GameUiState"
Cohesion: 0.10
Nodes (46): CoachState, Failed, Silent, Thinking, ambushContent(), aside(), coachContent(), currentMarks() (+38 more)

### Community 22 - "Square"
Cohesion: 0.11
Nodes (33): between(), beyond(), checks(), discovery(), findIdeas(), fork(), Idea, BackRankMate (+25 more)

### Community 24 - "sounds.py"
Cohesion: 0.06
Nodes (37): answer(), back(), capture(), careful(), castle(), check(), choose(), drawn() (+29 more)

### Community 25 - "ProgressActions"
Cohesion: 0.08
Nodes (23): EvidenceRoute, ProgressActions, CharacterCard(), tasteNumbers(), Abilities(), AdviceCard(), Ahead(), evidence() (+15 more)

### Community 26 - "PieceType"
Cohesion: 0.06
Nodes (37): Haul, What, Exchange, Mixed, Nothing, Pawns, Piece, PieceAndPawns (+29 more)

### Community 27 - "Measure"
Cohesion: 0.07
Nodes (35): Baseline, Measure, DEFENCE, EARLY_ATTACK, EARLY_QUEEN, EDGE_PAWNS, ENDGAME, FORESIGHT (+27 more)

### Community 28 - "Piece"
Cohesion: 0.06
Nodes (26): Fen, Fault, KING_LEFT_IN_CHECK, KINGS, PAWN_ON_LAST_RANK, TOO_MANY, FenException, Piece (+18 more)

### Community 29 - "Step"
Cohesion: 0.09
Nodes (26): Pointers, readCourse(), readPointers(), readStep(), readSteps(), readTold(), Step, Ask (+18 more)

### Community 30 - "LabActions"
Cohesion: 0.06
Nodes (6): LabActions, LabHeader(), LabMenu(), LabScreen(), title(), NoActions

### Community 32 - "pieces.py"
Cohesion: 0.07
Nodes (29): bishop(), box(), closed(), cut(), encoded(), foot(), glass(), king() (+21 more)

### Community 33 - "PgnGame"
Cohesion: 0.09
Nodes (9): PgnGame, PgnProblem, PgnReader, Node, Reader, PgnReaderTest, ImportTest, ImportState (+1 more)

### Community 34 - "ReviewDao"
Cohesion: 0.10
Nodes (9): CountRow, FindingEntity, HintEntity, ObservationEntity, ReviewDao, ReviewEntity, StoppedRow, WarningEntity (+1 more)

### Community 35 - "Expressions.kt"
Cohesion: 0.08
Nodes (12): hintActs(), opening(), overviewActs(), resultActs(), reviewActs(), toOwnMove(), toTheirMove(), whileWaiting() (+4 more)

### Community 36 - "Delight.kt"
Cohesion: 0.08
Nodes (18): drawOffer(), Confetti(), isCalm(), Paper, Stars(), rememberSpeech(), Speech, SpokenText() (+10 more)

### Community 37 - ".ui"
Cohesion: 0.13
Nodes (5): clockSound(), GameSoundsTest, WindowsCoachTest, WindowsGameTest, TestGames

### Community 38 - "EndgameViewModel"
Cohesion: 0.09
Nodes (13): EndgameStage, Answering, Failed, Reached, Reason, NO_PROGRESS, STALEMATE, THROWN_AWAY (+5 more)

### Community 39 - "Screens"
Cohesion: 0.10
Nodes (17): AppContainer, Past, rememberSaveEverything(), actions(), BottomTabs(), ChessForgeApp(), EndgameDestination(), EndgameRoute (+9 more)

### Community 40 - "NamedOpening"
Cohesion: 0.10
Nodes (12): NamedOpening, OpeningTree, OpeningWords, NamedVariation, Variations, Famous, OpeningTreeTest, OwnOpenings (+4 more)

### Community 41 - "GameViewModel"
Cohesion: 0.07
Nodes (7): GameScreenState, Loading, Ready, Unavailable, GameViewModel, CoachLog, Viewing

### Community 42 - "Updater"
Cohesion: 0.10
Nodes (17): Release, ReleaseFeed, UpdateProblem, DAMAGED, NO_SPACE, OFFLINE, OTHER_KEY, REFUSED (+9 more)

### Community 43 - "SettingsScreen.kt"
Cohesion: 0.15
Nodes (27): Settings, Angle(), Boards(), BoardSection(), Captures(), Choices(), CoachSection(), ForgetPlayer() (+19 more)

### Community 45 - "Cue"
Cohesion: 0.05
Nodes (42): Cue, ACTIVATES, ASSAULTS, BACKWARDS, BEST_AT_A_GLANCE, BEST_DEEPER, BISHOP, CAPTURE (+34 more)

### Community 46 - "ScreensTest.kt"
Cohesion: 0.07
Nodes (13): ScreensTest, AppColors, INK, MONOCHROME, MOSS, PLUM, VERDIGRIS, VIOLET (+5 more)

### Community 47 - "BoardInput"
Cohesion: 0.11
Nodes (11): BoardChange, Travel, BoardInput, CaptureShow, ARROW, CARRIED_OFF, DUEL, LEAP (+3 more)

### Community 48 - "Chessboard"
Cohesion: 0.18
Nodes (4): BoardStyle, Chessboard(), ChessboardTest, ChessForgeTheme()

### Community 49 - "planToday"
Cohesion: 0.10
Nodes (25): Done, Drill, drill(), ENDGAMES, OPENINGS, PUZZLES, THINKING, Goal (+17 more)

### Community 50 - "Endgame"
Cohesion: 0.08
Nodes (9): Endgame, Goal, DRAW, MATE, QUEEN, EndgamesTest, Judge, RepertoireTest (+1 more)

### Community 51 - "BoardStyle.kt"
Cohesion: 0.07
Nodes (31): BoardPalette, BoardTexture, BOXWOOD, FROST, GLASS, GOLD, GRANITE, JADE (+23 more)

### Community 52 - "Strategy"
Cohesion: 0.07
Nodes (28): Strategy, BACK_RANK, BAD_BISHOP, BISHOP_PAIR, BRING_OUT_PIECES, CASTLE, DOUBLED_PAWNS, EARLY_QUEEN (+20 more)

### Community 53 - "TiltedView"
Cohesion: 0.13
Nodes (5): BoardGeometry, BoardView, FlatView, tallness(), TiltedView

### Community 54 - "Sound"
Cohesion: 0.06
Nodes (35): Sound, ANSWER, BACK, CAPTURE, CAREFUL, CASTLE, CHECK, CHOOSE (+27 more)

### Community 55 - ".runTest"
Cohesion: 0.25
Nodes (3): GameSessionTest, Negotiator, SlowOpponent

### Community 56 - "StudyUi"
Cohesion: 0.09
Nodes (9): buttons(), helpLabel(), marks(), StudyActions, StudyHeader(), studyName(), StudyScreen(), StudyUi (+1 more)

### Community 57 - "SoundsInAppTest.kt"
Cohesion: 0.12
Nodes (6): SoundsInAppTest, HootStyle, EXCITED, HOOTING, TINY, WOBBLY

### Community 58 - "Mood"
Cohesion: 0.06
Nodes (26): Mood, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 59 - "GameSession"
Cohesion: 0.12
Nodes (9): ComputerStatus, FAILED, IDLE, THINKING, DrawOffer, GameSession, GameStore, SessionState (+1 more)

### Community 60 - "Coach"
Cohesion: 0.11
Nodes (5): Coach, ComputerOpponent, Log, Hint, Talk

### Community 62 - "ReviewRepository"
Cohesion: 0.12
Nodes (11): ExampleRow, decodeLines(), encodeLines(), Example, movesText(), readable(), ReviewRepository, GameDecisions (+3 more)

### Community 63 - "Take"
Cohesion: 0.09
Nodes (3): main(), reminder(), Take

### Community 64 - "MainActivity.kt"
Cohesion: 0.09
Nodes (3): DragAndDropTarget, MainActivity, Talking

### Community 65 - "Settings.kt"
Cohesion: 0.06
Nodes (26): CoachDetail, ADVANCED, AUTOMATIC, EXPERT, SIMPLE, STANDARD, Notation, FIGURINES (+18 more)

### Community 66 - "GameScreen"
Cohesion: 0.18
Nodes (11): GameParts, GameScreen(), rememberResultShown(), settledOrientation(), chooseGameLayout(), GameLayout, Book, Scrolling (+3 more)

### Community 67 - ".name"
Cohesion: 0.08
Nodes (8): PonderTest, Counting, Indifferent, Counter, FakeEngine, FakeEngine, FakeEngine, FakeEngine

### Community 68 - ".heading"
Cohesion: 0.10
Nodes (22): color(), ContinuationRow(), EnginePanel(), EngineRow(), MovesPanel(), MoveToken(), OpeningPanel(), Origin (+14 more)

### Community 69 - "Appearance.kt"
Cohesion: 0.08
Nodes (32): palette(), toBoardStyle(), toCaptureStyle(), toColorTheme(), toDetail(), toMaterial(), toMoveNotation(), toPieceSet() (+24 more)

### Community 70 - "TableArtist.kt"
Cohesion: 0.11
Nodes (3): rememberTableArtist(), TableArtist, Standing

### Community 71 - "TimeControl"
Cohesion: 0.11
Nodes (12): GameDao, beginning(), GameEntity, mode(), PlayedMoves, result(), timeControl(), toEntity() (+4 more)

### Community 72 - "PlayWindowsTest.kt"
Cohesion: 0.13
Nodes (5): PlayWindowsTest, WindowsPracticeTest, WindowsResultTest, WindowsReviewTest, WindowsTalkTest

### Community 73 - "StudyRepository"
Cohesion: 0.15
Nodes (5): LessonEntity, Seen, StudyDao, StudyRepository, TryEntity

### Community 74 - "Progress"
Cohesion: 0.15
Nodes (7): Progress, afterExamination(), afterLesson(), nextLesson(), overall(), PracticeTest, StudyTest

### Community 75 - "EndgameScreen.kt"
Cohesion: 0.12
Nodes (19): Castling(), EditorScreen(), explanation(), Palette(), PaletteTile(), buttons(), cardContent(), EndgameScreen() (+11 more)

### Community 76 - "LabViewModel"
Cohesion: 0.11
Nodes (5): LabSource, Played, Saved, Setup, LabViewModel

### Community 78 - "PiecePainter.kt"
Cohesion: 0.14
Nodes (7): CarvedPieces, CarvedSet, CarvedView, MaterialSample(), PieceDrawings, piecePainter(), rememberCarvedPieces()

### Community 79 - "ReminderUi.kt"
Cohesion: 0.12
Nodes (16): item(), Choices(), ClockChoice(), CoachingChoice(), NameField(), NewComputerGameScreen(), NewTwoPlayerGameScreen(), OpeningChoice() (+8 more)

### Community 80 - "Deed"
Cohesion: 0.06
Nodes (31): Deed, ALMOST_A_QUEEN, ATTACK, CAPTURE, CASTLING, CENTRE, CHECK, DEVELOPMENT (+23 more)

### Community 82 - ".read"
Cohesion: 0.14
Nodes (12): Decision, readGame(), ReadingTest, Does it hold up?, From counts to statements, Repeating the measurement, The idea, The player model (+4 more)

### Community 83 - "WindowsTest"
Cohesion: 0.11
Nodes (3): EndgameWindowsTest, Window, WindowsTest

### Community 84 - "SoundPlayer"
Cohesion: 0.11
Nodes (10): Loudspeaker, PhoneLoudspeaker, Mouth, SoundPlayer, Sounds, Throat, EXCITED, HOOTING (+2 more)

### Community 85 - "Note"
Cohesion: 0.14
Nodes (10): EditorRoute, LabRoute, NotesActions, Note, item(), NotesActions, NotesScreen(), Page() (+2 more)

### Community 86 - "HomeActions"
Cohesion: 0.14
Nodes (14): NewTwoPlayerGameRoute, PracticeRoute, HomeActions, ChallengeCard(), Friends(), HomeActions, HomeScreen(), Opponents() (+6 more)

### Community 87 - "TrainActions"
Cohesion: 0.12
Nodes (9): TrainActions, InTheHead(), percent(), Themes(), Thinking(), TrainActions, TrainScreen(), ThemeUi (+1 more)

### Community 88 - "CoachTest"
Cohesion: 0.21
Nodes (5): CoachTest, FakeEngine, Log, Memory, game()

### Community 89 - ".new"
Cohesion: 0.19
Nodes (11): `a corrupted game fails to load without blocking the others`(), `games are still there after the database is reopened`(), `games survive a round trip, including moves taken back and declared results`(), memory(), played(), repository(), `summaries list the latest game first without replaying it`(), `the last of several quick saves wins and deleting removes the game`() (+3 more)

### Community 90 - "HootArtist"
Cohesion: 0.13
Nodes (7): scale(), HootArtist, aim(), fading(), hop(), Pose, wave()

### Community 91 - "BoardMarks"
Cohesion: 0.16
Nodes (9): rings(), BoardMarks, Mark, DANGER, FOCUS, GOOD, OWN, Remark (+1 more)

### Community 92 - "EnglishTest.kt"
Cohesion: 0.13
Nodes (3): Languages, EnglishTest, firstDayOfWeek()

### Community 95 - "answers.py"
Cohesion: 0.11
Nodes (11): chance(), Engine, key(), lines(), main(), work(), write(), number() (+3 more)

### Community 96 - "Merge"
Cohesion: 0.19
Nodes (6): long(), Merge, Mark, MergeResult, rows(), text()

### Community 97 - "NotebookRepository"
Cohesion: 0.17
Nodes (5): NotebookDao, NotebookRepository, NoteEntity, RepertoireEntity, RepertoireLine

### Community 98 - "Trait"
Cohesion: 0.08
Nodes (24): Persona, Trait, ACTIVE_KING, ACTIVITY, ASSAULT, BAIT, CASTLING, CHECK (+16 more)

### Community 100 - "Call"
Cohesion: 0.07
Nodes (26): Call, ALERT, ASLEEP, BREATHLESS, CELEBRATING, COMFORTING, CURIOUS, DELIGHTED (+18 more)

### Community 101 - "JournalRepository"
Cohesion: 0.18
Nodes (4): JournalDao, JournalEntity, JournalRepository, RatingEntity

### Community 102 - "GameResult"
Cohesion: 0.18
Nodes (9): GameResult, GameTest, play(), Ending, BLACK, DRAW, GOES_ON, NONE (+1 more)

### Community 103 - "Installer.kt"
Cohesion: 0.11
Nodes (7): AndroidInstaller, InstallAnswer, Confirm, Declined, Failed, Installer, InstallReceiver

### Community 104 - "PieceShadowsTest.kt"
Cohesion: 0.15
Nodes (4): Patch, PieceShadows, Slice, PieceShadowsTest

### Community 106 - "Meaning"
Cohesion: 0.12
Nodes (13): Working here, Language, spokenOpening(), ForgeColors, Meaning, CAREFUL, GOOD, LEARNED (+5 more)

### Community 107 - "Look"
Cohesion: 0.09
Nodes (20): Look, Asleep, Castling, Centre, Checks, Exchange, Forcing, Idle (+12 more)

### Community 108 - "boards.py"
Cohesion: 0.16
Nodes (15): brushed(), clouds(), coordinates(), encoded(), frosted(), granite(), jade(), linear() (+7 more)

### Community 109 - "UpdateUi.kt"
Cohesion: 0.16
Nodes (8): permissionScreen(), reason(), Update(), UpdateActions, UpdateNotice(), UpdateActions, UpdateQuestion(), UpdateSettings()

### Community 110 - "EndgameActions"
Cohesion: 0.13
Nodes (3): EndgameActions, EndgameActions, NoActions

### Community 111 - "JournalEntry"
Cohesion: 0.12
Nodes (12): EntryKind, CANDIDATES, IDEA, LESSON, MISTAKE, OBSERVATION, PLAN, JournalEntry (+4 more)

### Community 114 - "RetoldTest.kt"
Cohesion: 0.15
Nodes (8): RetoldTest, Storyteller, claims(), Findings, isFaithful(), retold(), Storyteller, tell()

### Community 115 - "TwinDao"
Cohesion: 0.15
Nodes (5): LooksEntity, SeenRow, TwinDao, TwinEntity, TwinRepository

### Community 116 - "Version"
Cohesion: 0.15
Nodes (5): objects(), readReleases(), textOrNull(), Version, ReleaseTest

### Community 119 - ".leave"
Cohesion: 0.12
Nodes (4): EntryActions, OpeningsActions, OpeningsActions, EntryActions

### Community 120 - "Updates.kt"
Cohesion: 0.13
Nodes (4): Updates, Device, Surroundings, FakeDevice

### Community 121 - "StyledCharacterTest"
Cohesion: 0.17
Nodes (3): AmbushTest, openingOf(), StyledCharacterTest

### Community 122 - "Quality"
Cohesion: 0.14
Nodes (19): Quality, BEST, BLUNDER, GOOD, INACCURACY, MISTAKE, check(), decisions() (+11 more)

### Community 123 - "PracticeEntities.kt"
Cohesion: 0.18
Nodes (4): AttemptEntity, ExerciseRow, PracticeDao, PracticeEntity

### Community 124 - "BoardColors"
Cohesion: 0.08
Nodes (24): BoardColors, BOXWOOD, CANDY, CUSTOM, DUNE, FROST, GLASS, GOLD (+16 more)

### Community 126 - "BoardTiltTest"
Cohesion: 0.20
Nodes (3): BoardTilt, tiltedByTwoFingers(), BoardTiltTest

### Community 128 - "ChessForgeApplication.kt"
Cohesion: 0.14
Nodes (5): ChessForgeApplication, DefaultLifecycleObserver, UpdatingApplication, ReminderOwner, UpdaterOwner

### Community 129 - "Company.kt"
Cohesion: 0.15
Nodes (5): Company(), Phrasebook, Deck, PhrasebookTest, asideContent()

### Community 130 - "ReminderMode"
Cohesion: 0.15
Nodes (11): daysInARow(), isLastReminder(), isStillTimely(), nextReminder(), ReminderMode, DAILY, NOW_AND_THEN, OFF (+3 more)

### Community 131 - "TeachingRepository.kt"
Cohesion: 0.18
Nodes (5): StorageQueue, TeachingRepository, Stored, TopicDao, TopicEntity

### Community 132 - "LabUi"
Cohesion: 0.16
Nodes (3): EngineUi, LabUi, LabWindowsTest

### Community 134 - "steps"
Cohesion: 0.10
Nodes (23): FOLDERS, TASK, jobs, map, tests, name, runs-on, steps (+15 more)

### Community 135 - "PieceContrastTest.kt"
Cohesion: 0.18
Nodes (3): BoardPaletteTest, PieceContrastTest, Edge

### Community 136 - "MoveTree"
Cohesion: 0.17
Nodes (3): MoveTree, Pgn, Branch

### Community 140 - "JournalTheme"
Cohesion: 0.13
Nodes (4): JournalActions, readFile(), JournalTheme, JournalActions

### Community 141 - "BoardSurface.kt"
Cohesion: 0.18
Nodes (4): BoardSample(), BoardSurface, rememberBoardSurface(), Sheets

### Community 142 - "Throat.kt"
Cohesion: 0.24
Nodes (7): evened(), hooting(), Melody, periods(), Recording, say(), smoothed()

### Community 144 - "Reading.kt"
Cohesion: 0.20
Nodes (15): isMated(), isMating(), Observation, advanced(), earlyQueen(), hasShieldedKing(), isForcing(), kingInCentre() (+7 more)

### Community 147 - "steps"
Cohesion: 0.10
Nodes (21): GH_REPO, GH_TOKEN, KEYSTORE_BASE64, KEYSTORE_PASSWORD, VERSION, jobs, release, env (+13 more)

### Community 148 - "MistakesScreen"
Cohesion: 0.17
Nodes (4): MistakesActions, EntryCard(), MistakesActions, MistakesScreen()

### Community 150 - "Level"
Cohesion: 0.13
Nodes (10): Estimate, Level, ADVANCED, BEGINNER, DEVELOPING, EXPERT, INTERMEDIATE, Norm (+2 more)

### Community 151 - "checks.yml"
Cohesion: 0.10
Nodes (15): concurrency, cancel-in-progress, group, defaults, run, name, on, pull_request (+7 more)

### Community 152 - "Capture"
Cohesion: 0.32
Nodes (6): Actor, Capture, Scene, Circle, Spark, Motion

### Community 153 - "abs"
Cohesion: 0.16
Nodes (7): WarmUp, Find, Answer, Right, Solved, Wrong, Problem

### Community 154 - "UciMessage"
Cohesion: 0.18
Nodes (8): UciMessage, BestMove, Info, Name, Other, ReadyOk, UciOk, UciMessageTest

### Community 155 - "solve"
Cohesion: 0.29
Nodes (18): StudyState, Loading, Ready, `a lesson goes on where it was left, and going back changes nothing`(), `a revision settles when the lesson comes back`(), `a wrong move is explained, a good one only turned down, and only the former counts`(), await(), `every lesson can be gone through from the first page to the last`() (+10 more)

### Community 156 - "knowledge.yml"
Cohesion: 0.12
Nodes (16): concurrency, cancel-in-progress, group, defaults, run, name, on, push (+8 more)

### Community 157 - "release.yml"
Cohesion: 0.12
Nodes (14): concurrency, defaults, run, version, name, on, workflow_dispatch, permissions (+6 more)

### Community 158 - "Span"
Cohesion: 0.12
Nodes (4): RecordActions, Span, MONTH, WEEK

### Community 160 - "SettingsRepository"
Cohesion: 0.17
Nodes (3): SettingsRepository, Keys, SettingsViewModel

### Community 163 - "Journey.kt"
Cohesion: 0.18
Nodes (5): playFirstMoves(), square(), tap(), visitTabs(), ProfileGenerator

### Community 164 - "sample_people.py"
Cohesion: 0.22
Nodes (5): games(), main(), main(), row(), seconds()

### Community 169 - "Twin"
Cohesion: 0.22
Nodes (4): Lesson, ratingOf(), Choice, Twin

### Community 170 - "EndReason"
Cohesion: 0.12
Nodes (16): DrawClaim, FIFTY_MOVES, THREEFOLD_REPETITION, EndReason, AGREEMENT, CHECKMATE, FIFTY_MOVES, FIVEFOLD_REPETITION (+8 more)

### Community 171 - "Habits"
Cohesion: 0.16
Nodes (7): Habits, Situation, EXCHANGE, PHASE, PLAN, POSITION, REPLY

### Community 172 - "PhoneReader"
Cohesion: 0.18
Nodes (3): PhoneReader, UtteranceProgressListener, Reader

### Community 180 - "TwinRepository.kt"
Cohesion: 0.18
Nodes (3): choices(), decisionsOf(), Look

### Community 182 - "Kind"
Cohesion: 0.19
Nodes (9): DeletionDao, DeletionEntity, Kind, ENTRY, GAME, LINE, NOTE, PLAYER (+1 more)

### Community 184 - "Ground"
Cohesion: 0.16
Nodes (11): Ground, BISHOP_PAIR, CASTLING_LOST, DEVELOPMENT, DOUBLED_PAWNS, KING_SHIELD, KING_UNDER_FIRE, LONELY_PAWN (+3 more)

### Community 188 - "StudyKind"
Cohesion: 0.14
Nodes (14): StudyKind, BLINDFOLD, CALCULATION, EXAMINATION, FOLLOWING, GAME, LESSON, PLACING (+6 more)

### Community 189 - "GameText.kt"
Cohesion: 0.37
Nodes (12): notice(), coachingText(), gameKind(), gameTitle(), levelDescription(), outcomeText(), playerName(), playersOf() (+4 more)

### Community 192 - "Ambush"
Cohesion: 0.22
Nodes (3): Ambush, Ambushes, Entry

### Community 193 - "README.md"
Cohesion: 0.22
Nodes (6): ChessForge, The knowledge base must always fit the code, On real devices, Things to try, Third-party notices, What Stockfish's licence means for ChessForge

### Community 194 - "Trap"
Cohesion: 0.23
Nodes (5): Warning, TrapAvoided, readTraps(), Trap, TrapStage

### Community 201 - "Opponent"
Cohesion: 0.17
Nodes (11): Opponent, ASH, BRAMBLE, CLOVER, MISO, PIP, REYNARD, SABER (+3 more)

### Community 202 - "steps"
Cohesion: 0.15
Nodes (13): if, runs-on, steps, timeout-minutes, GH_TOKEN, jobs, draw, env (+5 more)

### Community 205 - "Question"
Cohesion: 0.17
Nodes (12): Question, CASTLE, CENTRE, DEVELOP, FIND_THE_WIN, IN_CHECK, KING_ACTIVITY, KING_IN_DANGER (+4 more)

### Community 206 - "CarvedStyle"
Cohesion: 0.17
Nodes (12): CarvedStyle, CLUB, FROST, GLASS, GOLD, GRANITE, IVORY, JADE (+4 more)

### Community 208 - "Studied"
Cohesion: 0.33
Nodes (8): Studied, AmbushesScreen(), AmbushUi, art(), EndgamesScreen(), GreatGamesScreen(), ListPage(), status()

### Community 212 - "ColorThemes.kt"
Cohesion: 0.31
Nodes (4): colors(), ColorThemeSample(), Tint, turned()

### Community 216 - "Leanings.kt"
Cohesion: 0.45
Nodes (7): Evidence, leanings(), likeliest(), rootOf(), Slope, solve(), uncertainty()

### Community 217 - "ChessForge: assessment and plan"
Cohesion: 0.18
Nodes (11): 10. Testing strategy, 1. Repository assessment, 4. Screens and navigation, 5. Chess engine integration, 7. Player data model, 8. Responsive design, 9. Development milestones, Backup (+3 more)

### Community 220 - "Milestone"
Cohesion: 0.20
Nodes (10): 6. AI coaching architecture, Built, Prepared: language-model text, Milestone, ALL_OUT, COMEBACK, ENDGAME, FLYER (+2 more)

### Community 221 - "Roadmap"
Cohesion: 0.20
Nodes (10): Bengali (paused), Phase 1: play (built), Phase 2: the coach (built), Phase 3: the player model (built), Phase 4: academy (built), Phase 5: opponents with character (built), Phase 6: training (built), Phase 7: development (built) (+2 more)

### Community 222 - "LibraryViewModel"
Cohesion: 0.27
Nodes (4): LibraryState, Loading, Ready, LibraryViewModel

### Community 227 - "OpeningsViewModel"
Cohesion: 0.28
Nodes (3): KeptLine, OpeningsUi, OpeningsViewModel

### Community 229 - "CaptureAnimation"
Cohesion: 0.25
Nodes (8): CaptureAnimation, ARROW, AUTOMATIC, CARRIED_OFF, DUEL, LEAP, QUICK, SPOTLIGHT

### Community 230 - "include"
Cohesion: 0.25
Nodes (8): folders, key, part, task, include, fail-fast, matrix, strategy

### Community 231 - "ChessForge"
Cohesion: 0.25
Nodes (8): Build, ChessForge, Knowledge base, Languages, Layout, Licences, Release, Test

### Community 235 - "Character"
Cohesion: 0.29
Nodes (7): Character, FIGHTER, GUARDIAN, KEEPER, PATIENT, SPRINTER, TRADER

### Community 236 - "LabPanel"
Cohesion: 0.33
Nodes (4): LabPanel, ENGINE, MOVES, OPENING

### Community 237 - "hooks/knowledge.sh"
Cohesion: 0.67
Nodes (5): runs_git(), searches_code(), knowledge.sh script, tell(), update()

### Community 238 - "Degree"
Cohesion: 0.33
Nodes (6): Degree, CLEAR, EVEN, MATING, SLIGHT, WINNING

### Community 240 - ".weights"
Cohesion: 0.60
Nodes (3): chances(), normalise(), Usual

### Community 241 - "ReminderTime"
Cohesion: 0.33
Nodes (6): ReminderTime, AFTERNOON, EVENING, MORNING, NOON, USUAL

### Community 243 - "Question"
Cohesion: 0.33
Nodes (6): Question, COACHING, DETAILS, DRAW, FINISH, RESIGN

### Community 247 - "Kind"
Cohesion: 0.40
Nodes (5): Kind, HABIT, SKILL, TASTE, TERRAIN

### Community 248 - "Arrival"
Cohesion: 0.40
Nodes (4): Arrival, AFTER_PERMISSION, BY_ITSELF, WHEN_ASKED

### Community 249 - "Temper"
Cohesion: 0.40
Nodes (5): Temper, BOLD, BUILDING, CAREFUL, GREEDY

### Community 251 - "AmbushStage"
Cohesion: 0.50
Nodes (4): AmbushStage, AVOIDED, LURKING, SPRUNG

### Community 252 - "Work"
Cohesion: 0.50
Nodes (4): Work, Failed, None, Running

### Community 254 - "LabDialog"
Cohesion: 0.67
Nodes (3): LabDialog, COMMENT, SAVE

### Community 255 - "Claim"
Cohesion: 0.67
Nodes (3): Claim, Counted, Mistake

## Knowledge Gaps
- **752 isolated node(s):** `PLAY`, `LEARN`, `TRAIN`, `GAMES`, `YOU` (+747 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1577 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **264 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Side` connect `Side` to `GamePanels.kt`, `AppContainer.kt`, `Game`, `Components.kt`, `assertthat`, `Move`, `ComputerLevel`, `UciEngine`, `getvalue`, `PracticeViewModelTest`, `SparringViewModel`, `Charts.kt`, `ChessForgeApp.kt`, `MoveReview`, `Chessboard.kt`, `GameUiState`, `Square`, `Reminders.kt`, `PieceType`, `Piece`, `Step`, `LabActions`, `AppTest.kt`, `PgnGame`, `Expressions.kt`, `.ui`, `NamedOpening`, `SettingsScreen.kt`, `CoachWriter`, `ScreensTest.kt`, `BoardInput`, `Chessboard`, `Endgame`, `BoardStyle.kt`, `TiltedView`, `.runTest`, `GameSession`, `Coach`, `GameScreen`, `.heading`, `TimeControl`, `PlayWindowsTest.kt`, `EndgameScreen.kt`, `PiecePainter.kt`, `.read`, `CoachTest`, `BoardMarks`, `ChessboardTest.kt`, `NotebookRepository`, `GameResult`, `PieceShadowsTest.kt`, `Look`, `RemindersInAppTest.kt`, `Quality`, `SparringViewModelTest`, `LabUi`, `.game`, `Reading.kt`, `LabViewModelTest`, `GameFiles`, `abs`, `EndReason`, `TwinRepository.kt`, `TeacherTest`, `GameText.kt`, `Ambush`, `Trap`, `LapseFinder`, `OpeningsTest`, `TiltedBoardTest`, `OpeningsViewModel`, `GameDetails`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `PLAY`, `LEARN`, `TRAIN` to the rest of the system?**
  _752 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GamePanels.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0640861134873111 - nodes in this community are weakly interconnected._
- **Why does `Move` connect `Move` to `GamePanels.kt`, `AppContainer.kt`, `Game`, `Components.kt`, `assertthat`, `UciEngine`, `NoActions`, `getvalue`, `PracticeViewModelTest`, `SparringViewModel`, `ChessForgeApp.kt`, `MoveReview`, `Chessboard.kt`, `Side`, `GameUiState`, `Square`, `Reminders.kt`, `PieceType`, `Piece`, `Step`, `LabActions`, `AppTest.kt`, `PgnGame`, `EndgameViewModel`, `NamedOpening`, `GameViewModel`, `SettingsScreen.kt`, `CoachWriter`, `BoardInput`, `Chessboard`, `Endgame`, `BoardStyle.kt`, `StudyUi`, `GameSession`, `Coach`, `ReviewStorageTest`, `ReviewRepository`, `.name`, `.heading`, `TimeControl`, `EndgameScreen.kt`, `LabViewModel`, `WindowsTest`, `.new`, `BoardMarks`, `ChessboardTest.kt`, `NotebookRepository`, `Look`, `EndgameActions`, `.leave`, `StyledCharacterTest`, `Quality`, `SparringViewModelTest`, `LabUi`, `MoveTree`, `SparringActions`, `Reading.kt`, `.parse`, `abs`, `.play`, `Twin`, `Habits`, `TwinRepository.kt`, `StudyWindowsTest.kt`, `OwnMarks.kt`, `Ambush`, `Trap`, `reactionTo`, `.lapse`, `MoveTreeTest`, `BundledEngineTest.kt`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **Should `AppContainer.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.03776286353467562 - nodes in this community are weakly interconnected._
- **Why does `Position` connect `Move` to `GamePanels.kt`, `AppContainer.kt`, `Game`, `Components.kt`, `assertthat`, `ComputerLevel`, `UciEngine`, `getvalue`, `PracticeViewModelTest`, `SparringViewModel`, `ChessForgeApp.kt`, `MoveReview`, `Chessboard.kt`, `Side`, `GameUiState`, `Square`, `Reminders.kt`, `PieceType`, `Piece`, `Step`, `PgnGame`, `.ui`, `NamedOpening`, `GameViewModel`, `SettingsScreen.kt`, `CoachWriter`, `ScreensTest.kt`, `BoardInput`, `Chessboard`, `Endgame`, `BoardStyle.kt`, `StudyUi`, `ReviewStorageTest`, `TimeControl`, `EndgameScreen.kt`, `CoachTest`, `.new`, `ChessboardTest.kt`, `JournalRepository`, `Look`, `JournalEntry`, `RetoldTest.kt`, `CoachWriterTest`, `StyledCharacterTest`, `LabUi`, `MoveTree`, `.parse`, `abs`, `UciMessage`, `.parse`, `Twin`, `EditorScreenTest.kt`, `ReviewTest`, `Ambush`, `Trap`, `LapseFinder`, `AnswersTest`, `OpeningsTest`, `.lapse`, `.load`, `BundledEngineTest.kt`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **Should `Game` be split into smaller, more focused modules?**
  _Cohesion score 0.04366611509468652 - nodes in this community are weakly interconnected._