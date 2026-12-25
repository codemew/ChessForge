# ChessForge: assessment and plan

This is the assessment asked for before implementation. Phases 1 and 2 have since been built, and sections that describe
built parts say what exists today. Everything marked **planned** is design only.

1. [Repository assessment](#1-repository-assessment)
2. [Architecture](#2-application-architecture)
3. [Technology](#3-technology-and-dependencies)
4. [Screens and navigation](#4-screens-and-navigation)
5. [Chess engine](#5-chess-engine-integration)
6. [AI coaching](#6-ai-coaching-architecture)
7. [Player data model](#7-player-data-model)
8. [Responsive design](#8-responsive-design)
9. [Milestones](#9-development-milestones)
10. [Testing](#10-testing-strategy)

## 1. Repository assessment

The repository was empty: no code, build files, assets or commits. There was nothing to preserve and no constraint to
inherit. Every choice below is new.

## 2. Application architecture

Four ideas carry the design:

- **One truth.** An immutable `Game` holds the start position, the moves, and the moves taken back. Everything shown,
  stored or analysed is derived from it. No screen keeps its own copy of the board.
- **Rules without Android.** Chess rules, the engine protocol and the game flow are plain Kotlin modules. They cannot
  import Android, and they are tested in milliseconds.
- **Fairness by construction.** A two-player session is created without an engine and without a coach. Coaching cannot
  leak into it, because nothing in it could produce coaching.
- **Facts before words.** Stockfish calculates, Kotlin code selects and checks, and a language model may only phrase
  what it is given (section 6).

```mermaid
flowchart TD
    app[":app<br/>navigation, folds, sharing"]
    play[":feature:play"]
    library[":feature:library"]
    progress[":feature:progress"]
    settings[":feature:settings"]
    coach[":ui:coach<br/>the coach's words"]
    board[":ui:board<br/>chessboard"]
    design[":ui:design<br/>theme, components"]
    data[":core:data<br/>Room, DataStore"]
    analysis[":core:analysis<br/>tactics, review, coach"]
    game[":core:game<br/>session, levels"]
    engine[":core:engine<br/>UCI client"]
    chess[":core:chess<br/>rules, FEN, SAN, PGN"]
    stockfish[":engine:stockfish<br/>Android binary"]
    native[":engine:native<br/>Stockfish source"]

    app --> play & library & progress & settings & stockfish
    library --> play
    play & progress & settings --> coach
    coach --> board & analysis
    board --> design & chess
    play & library & progress & settings --> data
    data --> analysis --> game --> engine --> chess
    stockfish --> engine
    stockfish -.builds.-> native
```

| Module | Holds |
|---|---|
| `core/chess` | Positions, legal moves, draw rules, FEN, SAN, PGN writing |
| `core/engine` | `ChessEngine` interface, UCI client, process handling, variation checks |
| `core/game` | `Game`, `GameSession` (whose turn, take-back, computer replies), opponent levels |
| `core/analysis` | Tactics on the board, judging moves and finding the reason, hints, game review, the coach's manners, recurring mistakes |
| `core/data` | Stored games, reviews and settings |
| `engine/native` | Vendored Stockfish 19 and its build, for Android and for tests on the build machine |
| `engine/stockfish` | The Android package that carries the engine |
| `ui/design`, `ui/board` | Theme and components; the board with touch, mouse, keyboard and screen-reader input |
| `ui/coach` | Turns findings into sentences and marks, at four levels of detail |
| `feature/*` | Screens |
| `app` | Wiring |

Later phases add modules beside these: `core/player`, `feature/academy`, `feature/training`. They depend on
`core/analysis` and never the other way round.

Dependencies are wired by hand in `AppContainer`. It holds about ten objects; a framework would cost more than it saves.

## 3. Technology and dependencies

| Need | Choice | Why |
|---|---|---|
| UI | Kotlin, Jetpack Compose, Material 3 | One layout system for every window shape |
| Engine | Stockfish 19, built from source with the NDK | Strongest engine, open, measured by its own project |
| Storage | Room for games, DataStore for settings | Typed, migratable, observable |
| Navigation | Navigation Compose with typed routes | State survives process death |
| Folds | Jetpack WindowManager | Reports hinge position and posture |
| Tests | JUnit, Truth, Robolectric with native graphics | Real rendering without a device |

Minimum Android 8.0 (API 26), target API 37. Processors: 64-bit ARM, and x86-64 for emulators and ChromeOS.
A 32-bit-only device cannot install the app.

The rules are our own code instead of a library. The whole product stands on them, the design needs positions that
never change once made, and correctness can be checked from outside: the suite compares move counts with published
values, and legal moves with Stockfish's in thousands of random positions.

Analytics, ads, accounts and crash reporting are absent on purpose. The app requests no permissions.

## 4. Screens and navigation

**Built**

```mermaid
flowchart LR
    Play --> NewComputer[New game against Stockfish] --> Game
    Play --> NewTwo[New two-player game] --> Game
    Play -- Continue --> Game
    Games -- open --> Game
    Game -- finished --> Review[Review, on the same screen]
    Progress
    Settings --> Licences
```

- **Play**: the position you left, one button to continue, two ways to start.
- **Game**: board, players, moves, controls, and the coach when it has something to say. The same screen serves live
  play, looking back and going over a finished game with the coach.
- **Games**: every game, with sharing and deletion that can be undone.
- **Progress**: how many of your moves were sound, which kinds of mistake keep coming back and what helps against
  them, how the parts of the game compare. Plain sentences, each with the number of moves or games behind it.
- **Settings**: light or dark, colour theme, text size, board colours, pieces, notation, board behaviour, how much the
  coach's explanations take for granted, export.

Tabs sit at the bottom of narrow windows and at the side from 600 dp. The app shows only what works; there are no
"coming soon" entries.

**Planned.** Home becomes a dashboard once there is something true to put on it: today's plan, puzzles due, the weakest
theme. "Learn" (academy) and "Train" (puzzles, drills) become tabs in phases 4 and 6. In phase 7 a "You" tab gathers
progress, the journal and settings. That keeps it at five tabs, the most a phone can carry.

**Visual direction.** The interface is quiet and almost colourless, so the board is the largest coloured surface and
holds the eye. In every colour theme one colour marks what can be touched and another where you are in the game. The
coach marks the board in blue for "look here", red for danger and green for the better move, always with a different
shape as well as a different colour. The typeface is
Atkinson Hyperlegible Next, drawn to keep look-alike characters apart: `B` and `8`, `b` and `6`, `1` and `l` are what
chess notation is made of.

## 5. Chess engine integration

Stockfish runs as its own process and speaks UCI over standard input and output.

- **Isolation.** If the engine crashes, the game does not. The client notices, restarts it, and the player sees
  "Try again" with the position intact.
- **Packaging.** Android 10 and later only run programs from the native library directory, so the binary is packaged as
  `libstockfish.so` and extracted at install (`useLegacyPackaging`). Turning that off breaks the engine.
- **Network.** Stockfish 19 needs one 98.5 MB network. The build downloads it, checks its SHA-256 and embeds it. It is
  not in Git: it sits just under GitHub's 100 MB file limit, and history would keep every update for ever.
- **Queueing.** Searches run one at a time. Leaving the screen, taking back or resigning cancels the search with `stop`.
- **Battery.** At most two threads and a 32 MB hash. The engine stops when the app leaves the foreground.
- **Patience.** Starting reads the 100 MB network, so a start may take up to a minute before it counts as failed. Any
  other silence counts after 20 seconds.
- **Trust.** Moves and variations from the engine are replayed through our rules. Illegal output is cut at the first
  illegal move and never shown.

**Levels.** Weak play must look human, not random. Levels 1 to 4 take real Stockfish evaluations of every move at low
depth and choose among them with a bias to better moves; the bias and the largest allowed error change per level.
Levels 5 to 9 use Stockfish's own `UCI_Elo` limit with a depth cap. Level 10 is unrestricted, at 1.5 seconds a move.

Each level was played against the one below it. These are small samples, meant to show the order is right, not to rate
the levels:

| Level | Score against the level below | Games |
|---|---|---|
| 2 | 81% | 29 |
| 3 | 81% | 29 |
| 4 | 93% | 28 |
| 5 | 89% | 28 |
| 6 | 86% | 28 |
| 7 | 59% | 28 |
| 8 | 75% | 28 |
| 9 | 75% | 28 |

Repeat with `./gradlew :core:game:levelLadder --args="60 6-7"`. How the levels feel to human beginners has not been
tested and matters more than these numbers.

**Coaching** asks the same engine at full strength, whatever the opponent's level. While you think, it quietly looks at
the position (250,000 nodes, three lines, two seconds at most), so that a hint or a judgement is ready when needed. A
review looks at each position of the game with 300,000 nodes and two lines. Counting nodes instead of seconds gives
the same verdict on a fast and a slow device. Nothing runs while the app is out of sight; a review carries on later
from where it stopped.

## 6. AI coaching architecture

The coach is a pipeline. Stockfish calculates, Kotlin code finds the reasons and decides whether to speak, and
templates put them into words. A language model could come last, and only as an option.

```mermaid
flowchart LR
    G[Position and move] --> E[Stockfish: evaluations, lines]
    G --> D[Detectors: forks, pins, loose pieces, mates, structure]
    E --> F[Findings]
    D --> F
    F --> T[Manners: speak or stay silent, which step]
    T --> R[Templates]
    R --> S[Shown to the player]
    T -.planned.-> L[Language model] -.-> V{Validator} -.-> S
    V -.anything unsupported.-> R
```

### Built

**Judging a move.** Evaluations are turned into chances to win, and a move is judged by the chance it gives away: 5%
is an inaccuracy, 10% a mistake, 15% a serious mistake. A pawn lost in a won position therefore weighs less than one
lost in an equal one. The only legal move is never criticised, and checkmate is always the best move.

**Finding the reason.** The code plays out Stockfish's lines and asks what they win and how: a loose piece, a fork, a
pin, a skewer, a discovered attack, a removed defender, a trapped piece, a promotion, a mating pattern. A tactic is
only named if the line really wins material or mates through it. Each mistake gets one cause, such as "left a piece
unprotected" or "overlooked a threat", which also feeds the progress page.

**Agreement with labelled puzzles.** 60,000 Lichess puzzles that were not used while writing the detectors. "Agreement"
is how often the label confirms a tactic the coach names; "found" is how many of the labelled ones it sees.

| Tactic | Times named | Agreement | Found |
|---|---|---|---|
| Piece without protection | 1,846 | 77% | 63% |
| Fork | 6,364 | 85% | 71% |
| Pin | 1,317 | 76% | 28% |
| Skewer | 1,468 | 89% | 95% |
| Discovered attack | 2,456 | 98% | 80% |
| Double check | 269 | 99% | 83% |
| Removing the defender | 994 | 24% | 58% |
| Trapped piece | 721 | 88% | 97% |
| Promotion | 1,124 | 98% | 77% |
| Back-rank mate | 2,117 | 99.5% | 100% |
| Smothered mate | 247 | 99% | 100% |

The labels are a yardstick, not the truth: they were made by another program with its own definitions. "Removing the
defender" is the clearest case, where the label covers a narrower idea. The app avoids the risk by saying what happens
on the board ("The knight on c6 was protecting the pawn on e5") before naming anything, and a test checks each of
those claims against the position. When nothing concrete is found, the coach says only what changed and shows the line.

**Manners.** Silence is the default. The player chooses, for each game: silent until the end, hints when asked, also
stopped at mistakes, also at small slips. When stopped, the computer waits. The player can take the move back, ask what
is wrong, ask what is better, or play on, and the same move is never brought up twice.

**Steps.** A hint first asks a question that fits the position ("What is your opponent threatening?"). The second step
points at squares and names the threat. Only the third names the move, the line, the best reply and why other moves are
worse. Moves made after a hint are kept out of the progress figures.

**Detail.** Simple, standard, advanced and expert change what is said and how much, from "it attacks the rook and the
king" to whole variations with evaluations and pawn structure.

**Fairness.** The coach exists only in games against the computer. "Serious" games, without take-backs, keep it silent
until the game is over. Two-player games have neither coach nor review.

### Planned: language-model text

Templates are exact but plain. A language model could make the same findings read more naturally. It would never be
required, and never a source of facts.

**The validator** treats model output as untrusted. The model answers in a fixed JSON schema and may refer to moves and
lines only by their ids in the findings. Any move, square, evaluation or tactic in the prose that is not in the
findings rejects the answer, and the template text is shown instead. The player is never shown an unchecked claim.

**Providers** would sit behind one interface, beside today's `CoachWriter`: on-device models where the device offers
one, and cloud text through a ChessForge backend. Provider keys live only on that backend; the app holds a short-lived
token for it and nothing else. Cloud text is off until the player turns it on, and the setting says what is sent: the
position, the findings and the level, never the journal or a name.

**Needed from the owner first:** a decision on whether to run a backend at all, and which provider.

## 7. Player data model

### Stored today

| Table | Columns |
|---|---|
| `games` | id, mode, level, side, names, seating, coaching, start position, moves, thinking times, taken-back moves, result, times |
| `reviews` | game, the moves it covers, Stockfish's lines for every position |
| `findings` | game, move, quality, cause, phase, chance given away, whether the coach stopped it |
| `hints` | game, move, the furthest step seen |

Moves are stored in UCI with thinking times from the first version, because phase 3 needs both for games played now.
A review is only used while it covers exactly the moves of its game, so a game that goes on after a take-back is
reviewed again. Everything but the games themselves can be worked out again from them.

The progress page is the first, simple use of this: nothing is said before 30 of the player's own moves, a kind of
mistake counts as a habit only when it appears in at least two games, and moves made after a hint are left out.

### Chess Twin (planned)

The Twin is a statistical model in the database, computed by code. A language model may describe it but never writes to
it. Every statement it makes can be opened to show the games it came from.

```mermaid
erDiagram
    GAME ||--o{ DECISION : contains
    DECISION ||--o{ MISTAKE : "may show"
    THEME ||--o{ MISTAKE : classifies
    THEME ||--o| SKILL : "estimated by"
    THEME ||--o{ REVIEW_ITEM : trains
    DECISION ||--o{ REVIEW_ITEM : "can become"
    REVIEW_ITEM ||--o{ ATTEMPT : has
    TENDENCY ||--|{ EVIDENCE : "is shown by"
    DECISION ||--o{ EVIDENCE : supplies
    DECISION ||--o| CONFIDENCE : "may record"
```

| Table | Key fields | Purpose |
|---|---|---|
| `decision` | game, ply, position key, played, best, loss, depth, time spent, phase, was take-back, was hinted | One row for each of the player's moves, after analysis |
| `mistake` | decision, theme, severity, cause | Cause: missed threat, missed chance, miscalculation, plan, time |
| `theme` | id, parent, name | Fixed tree: tactics, endgames, openings, strategy, habits |
| `skill` | theme, rating, deviation, last seen | Estimate with uncertainty (Glicko-2 style) |
| `tendency` | kind, value, baseline, sample size, interval, trend | For example, captures toward the centre, or trades when ahead |
| `evidence` | tendency, decision | The positions behind a tendency |
| `review_item` | theme, position, source, due, stability, difficulty | Spaced repetition (FSRS style) |
| `attempt` | item, time, correct, hints used, seconds | Training outcomes |
| `confidence` | decision or attempt, stated, was right | Calibration: how sure, how often right |
| `mastery` | theme, state, since | New, learning, reliable, mastered, slipping |
| `plan_day` | date, blocks, done | The daily plan and what came of it |
| `journal` | date, text, mood | Private. Never analysed or sent anywhere without being asked |
| `model_version` | component, version | So estimates can be recomputed when methods improve |

Rules that keep it honest:

- **No claim without a sample.** A tendency is stated only when its interval excludes the baseline and it has at least
  20 occasions. Until then the app says it does not know yet.
- **Normalised.** Loss is judged against the position's difficulty and the player's level, not against perfection.
- **Fading.** Recent games weigh more. Mastery slips if it is not shown again.
- **Rebuildable.** Everything except games, attempts, stated confidence and the journal can be deleted and recomputed.
- **Yours.** It is stored on the device, can be exported and can be erased from Settings.

**Playing as the Twin** (phase 5): Stockfish proposes scored candidate moves; the Twin weighs them by the player's own
tendencies and error rates. The moves are always legal and the evaluation behind them is always real.

### Backup

Today: PGN export of every game, and direct transfer to a new device. Cloud backup is switched off in the manifest so
that games never leave the device unasked. Planned: one file with everything, and import, when the PGN reader arrives
in phase 6.

## 8. Responsive design

There are no device classes and no model names in the code. `chooseGameLayout(width, height, hinge)` works out the
largest board each arrangement would allow and takes the arrangement with the best one:

| Arrangement | Typical window |
|---|---|
| Stacked: board, then moves | Phones, tablets in portrait, narrow split screen |
| Side by side | Phones in landscape, small tablets, unfolded foldables |
| Three panes, board in the middle | Large tablets in landscape |
| Book: board on one half, moves on the other | Foldable half-opened with an upright fold |
| Tabletop: board above, controls below | Foldable half-opened on a table |
| Scrolling | Windows too small for anything else |

Rules every arrangement follows: the whole board is visible, no control overlaps it or the fold, every target is at
least 48 dp, and text can grow to 1.5 times.

Folding, rotating and resizing redraw the screen in place. The activity is not restarted, and if the system does restart
it, the game is reloaded from storage at the same move.

The coach speaks beside the board and never over it. Where there is room, its card shares the panel with the moves; in
tighter windows it takes their place; in the smallest it is one line that opens a sheet.

## 9. Development milestones

Each phase ends with working software, its tests and a review before the next begins. See [ROADMAP.md](ROADMAP.md) for
scope and exit criteria.

| Phase | Result | State |
|---|---|---|
| 1 | Board, rules, Stockfish, computer and two-player games, history, layouts | Built |
| 2 | Coach, game review, first progress page | Built |
| 3 | Player model and Chess Twin | Planned |
| 4 | Academy | Planned |
| 5 | Computer personalities, playing as the Twin | Planned |
| 6 | Training: puzzles, openings, endgames, PGN import | Planned |
| 7 | Daily plan, journal, calibration, progress | Planned |
| 8 | Stylus, performance, polish on real devices | Planned |

## 10. Testing strategy

| Layer | How | Coverage |
|---|---|---|
| Rules | Published move counts (perft); named cases; comparison with Stockfish | Castling, en passant, promotion, mate, stalemate, every draw rule |
| Engine | Scripted fake for failures; real Stockfish for behaviour | Crash, hang, cancel, illegal output, strength limits |
| Game flow | Virtual time | Turns, take-back, resign, draw claims, engine failure |
| Tactics | Named positions; a sample of labelled puzzles | Every pattern the coach names, and that its claims hold on the board |
| Judging | Real Stockfish on real games | Causes, forced moves, mates, interrupted reviews |
| The coach | Scripted engine | When it speaks, when it stays silent, take back, play on, failure |
| Its words | Every kind of remark at every level of detail | No gaps or leftovers in sentences, no answer given away in the first step |
| Storage | Real database under Robolectric | Round trip, damaged records, ordering, upgrade from the first version |
| Board | Real composable | Touch, drag, mouse, keyboard, screen reader |
| Layout | Real game screen in 23 windows, 17 situations, 2 text sizes | Whole board visible, no overlap, 48 dp targets, fold kept clear |
| App | Whole app with real storage and real Stockfish | Full games, hints, mistakes, review, progress, restart, folding, deletion, sharing, export |
| Device | Instrumented test, run on an emulator | Packaged engine starts and answers |

Layout tests save a screenshot of each window for review. They check geometry, not beauty: someone still has to look.

The shrunk release build was also run on an emulated Android 14 tablet:

- The packaged engine started, answered a dragged move, stopped when the app left the screen, and the game was still
  there after the app was killed.
- A game saved by the first version was still there, and could be continued, after the update to the version with the
  coach.
- The coach gave a hint in three steps, stopped a premature queen move, explained it, let it be taken back, and let it
  be played. The finished game was reviewed and counted on the progress page.

The emulator had no hardware acceleration. While its own system was still starting up, Android once closed the app as
"not responding"; the app's main thread was waiting for Android's keyboard service at that moment. It did not happen
again. Start-up on a real, slow device deserves a look.

**Not proven yet**

- No physical device has run the app. The ARM build of the engine compiles but has never been executed.
- Folding is tested by reporting a hinge to the app, not by folding a device.
- Frame rate, start-up time, battery and heat have not been measured.
- TalkBack users have not tried it. The board exposes every square and move to screen readers, and tests cover that.
- Nobody has learned from the coach yet. Whether its questions and explanations help beginners needs beginners.

Planned with their phases: validator tests that feed language-model text with false claims and expect rejection, and
simulated players with known weaknesses that the Twin must find.
