# ChessForge: assessment and plan

This is the assessment asked for before implementation. Phase 1 has since been built, and sections that describe
built parts say what exists today. Everything marked **planned** is design only.

1. [Repository assessment](#1-repository-assessment)
2. [Architecture](#2-application-architecture)
3. [Technology](#3-technology-and-dependencies)
4. [Screens and navigation](#4-screens-and-navigation)
5. [Chess engine](#5-chess-engine-integration)
6. [AI coaching](#6-ai-coaching-architecture-planned)
7. [Player data model](#7-player-data-model-planned)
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
- **Fairness by construction.** A two-player session is created without an engine. Coaching cannot leak into it,
  because nothing in it could produce coaching.
- **Facts before words.** Stockfish calculates, Kotlin code selects and checks, and a language model may only phrase
  what it is given (section 6).

```mermaid
flowchart TD
    app[":app<br/>navigation, folds, sharing"]
    play[":feature:play"]
    library[":feature:library"]
    settings[":feature:settings"]
    board[":ui:board<br/>chessboard"]
    design[":ui:design<br/>theme, components"]
    data[":core:data<br/>Room, DataStore"]
    game[":core:game<br/>session, levels"]
    engine[":core:engine<br/>UCI client"]
    chess[":core:chess<br/>rules, FEN, SAN, PGN"]
    stockfish[":engine:stockfish<br/>Android binary"]
    native[":engine:native<br/>Stockfish source"]

    app --> play & library & settings & stockfish
    library --> play
    play --> board & data
    settings --> board & data
    board --> design & chess
    data --> game --> engine --> chess
    stockfish --> engine
    stockfish -.builds.-> native
```

| Module | Holds |
|---|---|
| `core/chess` | Positions, legal moves, draw rules, FEN, SAN, PGN writing |
| `core/engine` | `ChessEngine` interface, UCI client, process handling, variation checks |
| `core/game` | `Game`, `GameSession` (whose turn, take-back, computer replies), opponent levels |
| `core/data` | Stored games and settings |
| `engine/native` | Vendored Stockfish 19 and its build, for Android and for tests on the build machine |
| `engine/stockfish` | The Android package that carries the engine |
| `ui/design`, `ui/board` | Theme and components; the board with touch, mouse, keyboard and screen-reader input |
| `feature/*` | Screens |
| `app` | Wiring |

Later phases add modules beside these: `core/analysis`, `core/player`, `core/coach`, `feature/academy`,
`feature/training`. They depend on `core/game` and never the other way round.

Dependencies are wired by hand in `AppContainer`. It holds seven objects; a framework would cost more than it saves.
Revisit this when the coach arrives.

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
    Settings --> Licences
```

- **Play**: the position you left, one button to continue, two ways to start.
- **Game**: board, players, moves, controls. The same screen serves live play, looking back and finished games.
- **Games**: every game, with sharing and deletion that can be undone.
- **Settings**: theme, text size, board colours, pieces, notation, board behaviour, export.

Tabs sit at the bottom of narrow windows and at the side from 600 dp. The app shows only what works; there are no
"coming soon" entries.

**Planned.** Home becomes a dashboard once there is something true to put on it: today's plan, puzzles due, the weakest
theme. "Learn" (academy) and "Train" (puzzles, drills) become tabs in phases 4 and 6. In phase 7 a "You" tab gathers
progress, the journal and settings. That makes five tabs, the most a phone can carry.

**Visual direction.** The interface is cool, quiet and almost colourless, so the board is the only large warm surface
and holds the eye. Verdigris marks what can be touched. Boxwood marks where you are in the game. The typeface is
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

**Planned, phase 2.** `core/analysis` adds MultiPV analysis with full strength on every position, cached by position
and depth, and separate from the opponent's search.

## 6. AI coaching architecture (planned)

The coach is a pipeline in which the language model comes last and is optional.

```mermaid
flowchart LR
    G[Position and move] --> E[Stockfish: evaluations, lines]
    G --> D[Detectors: pins, forks, hanging pieces, structure, king safety]
    E --> F[Evidence]
    D --> F
    P[Player model] --> T[Coach policy: speak or stay silent, which hint level]
    F --> T
    T --> R[Rule-based text]
    T --> L[Language model, optional]
    L --> V{Validator}
    V -- every claim backed --> S[Shown to the player]
    V -- anything unsupported --> R
    R --> S
```

**Evidence** is a structured record: the position, the candidate moves with engine scores and depth, the lines (already
replayed through the rules), and the themes the detectors found with the squares that prove them.

**Policy** decides in Kotlin, not in a prompt. Silence is the default. The coach speaks when the loss is large for this
player's level, when the theme is one they are working on, or when a good habit deserves naming. Hints climb a ladder:
a question, the area of the board, the theme, the piece, the move.

**Text** is produced by templates first. Coaching therefore works offline and is useful with no model at all.

**The validator** treats model output as untrusted. The model answers in a fixed JSON schema and may refer to moves and
lines only by the ids in the evidence. Any move, square, evaluation or theme in the prose that is not in the evidence
rejects the answer, and the template text is shown instead. The player is never shown an unchecked claim.

**Providers** sit behind one interface:

```kotlin
interface CoachWriter {
    /** Null when no text can be produced; the caller then uses the template. */
    suspend fun write(evidence: CoachEvidence, style: CoachStyle): CoachText?
}
```

Implementations: `TemplateWriter` (always present), `OnDeviceWriter` where the device offers a model, and `CloudWriter`,
which talks to a ChessForge backend. Provider keys live only on that backend. The app holds a short-lived token for the
backend and nothing else. Cloud text is off until the player turns it on, and the setting says what is sent: the
position, the evidence and the level, never the journal or a name.

**Fairness.** Coaching runs only in training mode against the computer and in review. Two-player sessions have no engine
to ask. "Serious" games hold all comments until the game is over.

**Needed from the owner before phase 2:** a decision on whether to run a backend at all, and which provider. Templates
and on-device text need neither.

## 7. Player data model (planned)

### Stored today

| Table | Columns |
|---|---|
| `games` | id, mode, level, side, names, seating, start position, moves, thinking times, taken-back moves, result, times |

Moves are stored in UCI with thinking times from the first version, because phase 3 needs both for games played now.

### Chess Twin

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

The third pane is quiet today. It is where the coach will speak in phase 2.

## 9. Development milestones

Each phase ends with working software, its tests and a review before the next begins. See [ROADMAP.md](ROADMAP.md) for
scope and exit criteria.

| Phase | Result | State |
|---|---|---|
| 1 | Board, rules, Stockfish, computer and two-player games, history, layouts | Built |
| 2 | Coach and game review | Planned |
| 3 | Player model and Chess Twin | Planned |
| 4 | Academy | Planned |
| 5 | Computer personalities, playing as the Twin | Planned |
| 6 | Training: puzzles, openings, endgames, PGN import | Planned |
| 7 | Daily plan, journal, calibration, progress | Planned |
| 8 | Stylus, performance, polish on real devices | Planned |

## 10. Testing strategy

| Layer | How | Phase 1 coverage |
|---|---|---|
| Rules | Published move counts (perft); named cases; comparison with Stockfish | Castling, en passant, promotion, mate, stalemate, every draw rule |
| Engine | Scripted fake for failures; real Stockfish for behaviour | Crash, hang, cancel, illegal output, strength limits |
| Game flow | Virtual time | Turns, take-back, resign, draw claims, engine failure |
| Storage | Real database under Robolectric | Round trip, damaged records, ordering |
| Board | Real composable | Touch, drag, mouse, keyboard, screen reader |
| Layout | Real game screen in 23 windows, 6 situations, 2 text sizes | Whole board visible, no overlap, 48 dp targets, fold kept clear |
| App | Whole app with real storage and real Stockfish | Full games, restart, folding, deletion, sharing, export |
| Device | Instrumented test, run on an emulator | Packaged engine starts and answers |

Layout tests save a screenshot of each window for review. They check geometry, not beauty: someone still has to look.

The app was also run on an emulated Android 14 tablet: the packaged engine started, answered a dragged move, stopped
when the app left the screen, and the game was still there after the app was killed.

**Not proven yet**

- No physical device has run the app. The ARM build of the engine compiles but has never been executed.
- Folding is tested by reporting a hinge to the app, not by folding a device.
- Frame rate, start-up time, battery and heat have not been measured.
- TalkBack users have not tried it. The board exposes every square and move to screen readers, and tests cover that.

Planned with their phases: agreement of tactical detectors with a labelled puzzle set, validator tests that feed the
coach false claims and expect rejection, and simulated players with known weaknesses that the Twin must find.
