# ChessForge: assessment and plan

This is the assessment asked for before implementation. Phases 1 to 3 have since been built, and sections that describe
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
    learn[":feature:learn"]
    train[":feature:train"]
    lab[":feature:lab"]
    library[":feature:library"]
    progress[":feature:progress"]
    settings[":feature:settings"]
    sync[":feature:sync<br/>the player's other devices"]
    study[":ui:study<br/>board, card, buttons"]
    coach[":ui:coach<br/>the coach's words"]
    board[":ui:board<br/>chessboard"]
    design[":ui:design<br/>theme, components"]
    data[":core:data<br/>Room, DataStore"]
    player[":core:player<br/>player model, practice, plan"]
    opponent[":core:opponent<br/>playing styles"]
    analysis[":core:analysis<br/>tactics, review, coach"]
    knowledge[":core:knowledge<br/>openings, traps, academy"]
    game[":core:game<br/>session, levels"]
    engine[":core:engine<br/>UCI client"]
    chess[":core:chess<br/>rules, FEN, SAN, PGN"]
    stockfish[":engine:stockfish<br/>Android binary"]
    native[":engine:native<br/>Stockfish source"]

    app --> play & learn & train & lab & library & progress & settings & sync & stockfish
    library & progress & lab --> play --> learn --> study --> coach
    train --> learn
    settings --> coach
    coach --> board & analysis
    board --> design & chess
    learn & library & settings & sync --> data
    progress --> board
    data --> player --> opponent --> analysis --> game --> engine --> chess
    analysis --> knowledge --> chess
    stockfish --> engine
    stockfish -.builds.-> native
```

| Module | Holds |
|---|---|
| `core/chess` | Positions, legal moves, draw rules, FEN, SAN, PGN reading and writing, trees of variations |
| `core/engine` | `ChessEngine` interface, UCI client, process handling, variation checks |
| `core/game` | `Game`, `GameSession` (whose turn, take-back, computer replies), opponent levels |
| `core/analysis` | Tactics on the board, judging moves and finding the reason, hints, game review, the coach's manners |
| `core/knowledge` | What a teacher knows by heart: opening names, 33 openings with their reasons and plans, 24 traps, what the computer plays by heart, 8,000 opening positions with all their good answers, the academy's 90 lessons, 6,549 positions, 16 endgames, 15 famous games |
| `core/opponent` | What a move is like (a trade, a threat, a sacrifice), which kinds each playing style prefers, and the Twin, who learns to choose like the player |
| `core/player` | What a player's games say about them, compared with what is usual; repetition of their own mistakes and of lessons; what to learn next, and whom to play; how strong they are at puzzles, and how good their judgement is; the plan for the day |
| `core/data` | Stored games, reviews, everything counted from them, practice, lessons, training, saved variations, the repertoire and settings |
| `engine/native` | Vendored Stockfish 19 and its build, for Android and for tests on the build machine |
| `engine/stockfish` | The Android package that carries the engine |
| `ui/design`, `ui/board` | Theme and components; the board with touch, mouse, pen, keyboard and screen-reader input |
| `benchmark` | Drives the finished app on a device: start-up, frames, memory, and the profile of what is needed first |
| `ui/coach` | Turns findings into sentences and marks, at four levels of detail |
| `ui/study` | The page everything at the board shares: board, card, buttons, and where they go in each window |
| `ui/testing` | Windows and checks for layout tests; not part of the app |
| `feature/*` | Screens |
| `app` | Wiring |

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

Analytics, ads, accounts and crash reporting are absent on purpose. The app goes online for one thing: updates. Apart from
that it talks only to the player's own devices.

**Other devices** (`:feature:sync`). Devices with the same username keep each other alike while the app is open on both, without a server.
They find each other through Android's service discovery, which only says that somebody has ChessForge, or by looking through one
network of 254 addresses, for VPNs and routers that do not pass such things on. Nobody outside private networks is ever called or
answered; a test holds the code to that.

- A username is no secret: anybody in the same Wi-Fi could type it. So two devices are confirmed once. Both show six digits, worked out from
  their keys for that conversation (P-256), and the one that is called commits to its key first, so somebody in between would have one guess in a
  million. From then on they share a secret, and everything is encrypted with new keys each time (AES-256-GCM). It is our own protocol made of
  the usual parts, and nobody outside has examined it.
- Both send each other a whole backup, and each takes what it lacks (`Merge`). That is simple, and thousands of games are a few
  megabytes. If nothing is new, only a fingerprint is exchanged.
- The later version of a game, a position or an entry counts. Deletions are remembered, or what is deleted here would come back from there.
  Every attempt at an exercise is kept, and whoever tried last knows when it comes back. Which device begins makes no difference: a test
  has three devices do and exchange things at random, and they agree in the end.
- Times are those of each device. One whose clock is wrong by hours can win with an older version of a game that both have changed.
- While a game is open, nothing is taken over, as it would change underneath. Settings belong to each device.
- It does not run in the background: that would cost battery and a permanent notification. Both devices have to have the app open.

**Updates** (`:feature:update`) come from the releases page of this repository. Whenever the app is opened, but not twice in five
minutes, and otherwise once a day, it reads the public list of releases. The request is the same from every copy: nothing about the
player, their games or the device is sent. A newer version is downloaded over Wi-Fi and compared with the SHA-256 that
GitHub announces and the key the installed app is signed with. Then the first page asks whether to install it. Whoever says later is not
asked about this version again until the next day, and it is installed once the app has been put away for ten minutes.
Android checks the key again, so a file from anyone else cannot replace the app. Nobody is asked during a game.

| | |
| --- | --- |
| Permissions | internet, network state, start after a reboot, install packages, update without asking |
| Asked of the player | once, on Android's own page: that ChessForge may install apps. Without it, Android asks at every update |
| Android 8 to 11 | always asks before installing |
| Settings | install by themselves (the default), tell me first, or never look: then the app never goes online |
| Builds from source | do not update themselves, as their key is another one |

Google Play does not allow apps to update themselves this way. A version for Play has to leave this module out.

**Reminders** (`:feature:remind`) are off until the player says yes. After three finished games Professor Hoot asks once, and only a yes
leads to Android's own question. `nextReminder` in `core:player` decides when: never on a day on which the app has been open, never two
on one day, and with longer and longer pauses while nobody comes. "Every day" gives up after seven reminders in thirty days, "now and
then" after four in twenty-seven. The time of day is a quarter of an hour before the player usually plays, between 8:00 and 20:30, or
one they choose. A reminder that Android could not deliver within two hours, because the phone slept, waits for the next day.

It has a channel of its own: a sound, but no vibration, no badge, and nothing that covers the screen. The sound is ChessForge's own tune of
1.9 seconds, composed by `tools/sounds.py`; it follows the volume for notifications and is silent when they are. Under the pun stands only what is
true: a game that is waiting, positions and lessons that are due, days played in a row. All of it is worked out on the device.

**Sounds** (`:ui:sound`) are composed by `tools/sounds.py` as well: 34 short files of 1.2 MB together, computed and not recorded, so there is
nothing to license. Touching something was made about 9 dB softer than moving a piece, the main button 6 dB, measured the way an ear hears it
through a phone's small loudspeaker. Compose asks one place for a click whenever anything is pressed; that place plays ours, so no button can
be forgotten, and `Sounding(...)` gives a part of a page another one. What a card means decides how it sounds, and on the board the kind of
move does.

| Question | Answer |
|---|---|
| Two at once | only the one that says more, by its place in `Sound`: a button that leads back is one sound and not two |
| When | a piece is heard when it lands, and what Hoot thinks of it a moment later |
| What it must not tell | an examination has the same sound for every answer, and a board that is not seen only wood on wood |
| How loud | as loud as games and music, beside whatever is playing. Nothing while the phone is silent or only vibrates; the settings say so |
| Turning the phone | plays nothing again |

**Hoot's voice** goes with his face: `HootsVoice` in `:ui:design` follows the same moods at the same times. 22 moods have a call, in two to six
versions each, and talking has three lengths, as long as his beak moves: 115 calls of 3.5 MB, which the phone reads when they are wanted
for the first time. All versions have their turn before one comes again, never twice in a row, and each at a slightly different pitch.

| Where | When he is heard |
|---|---|
| A word in passing, coach on "lively" | at every move of the player's own; at the other side's only when it moves him, such as a check, a capture or a surprise |
| Coach on "everything", "mistakes", "hints", off | at every move; only strong feelings; only when asked; never |
| Hints, warnings, lessons, exercises, reviews | whenever he has something new to say, after the sound of the card |
| Serious games and games between two people | never, as he is not there |
| After a mistake | he does not laugh aloud, even if there is a joke on the card |
| An examination | never, as his face says nothing either |
| With a screen reader | never: two voices at once are one too many |

What the player hears says no more than what the player sees. He never talks over himself, fades out when somebody leaves the page, and has
a switch of his own in the settings.

**Hoot talks**, too: he reads his cards aloud in lessons, exercises, games and reviews, greets the player, tells his jokes and says how a game
has ended. `Sounds.say` takes the words, a call before them and one after; `CardContent.aloud` decides what of a card is said.

- **Where the voice comes from.** `PhoneReader` has the phone's own speech engine write each sentence into a file. It only takes voices that need
  no internet, so nothing about a game leaves the phone, and it adds nothing to the size of the app. Without such a voice he hoots, and the
  settings say where to get one. A speech engine in the app would sound the same on every phone, but the ones that were looked at take
  about 63 MB for each language and are under the GPL.
- **What makes it his.** `Throat` measures the pitch every 5 ms, cuts the voice into its periods and sets them down again closer together (PSOLA).
  So he talks at 255 to 330 Hz, whoever lends him a voice, and his melody swings up to twice as far, while the vowels stay clear. Only 10 to 24%
  come from playing it faster, which makes his head smaller. There are four of him; one hoots along with his own words.
- **Can he be understood?** The four voices were made from a synthetic man's voice reading four of his cards, and a speech recogniser (Whisper, base.en)
  wrote down what it heard. It got every sentence; the only words it mixed up were "locks" for "looks" and "in" for "and". Played faster alone,
  the same voice became "a porn in the night" for "a pawn and a knight".
- **The signs of chess.** `Aloud` turns "Nxd5+" into "knight takes D5, check" before anybody reads it.
- **Words or hoots** is a switch in the settings and an entry in the menu of a game, which also ends what he is saying. The voice and the pace that
  were chosen are kept for when he may talk again.
- **When not.** The table above holds for words as well. A card in a lesson that has the same title as the one before is read without it, and
  whatever is new, or leaving the page, ends what he is saying.

**What the opponent takes** used to be gone in a third of a second, often before the player had looked up from the button for playing on. `CaptureScene`
in `:ui:board` now plays it out in a second and a half, on both boards, and nothing disappears in the first 0.7 seconds of it. There are five
scenes. Which one is up to the player, or to the board:

| Automatically | When |
|---|---|
| Carried off | a queen or a rook is lost |
| Leap | a knight takes something else |
| Duel | the two stand next to each other |
| Arrow | the attacker comes from four squares away or more |
| Spotlight | otherwise |

Only the computer's captures are played out, in games and endgames. Not with a clock, which would go on running, not in lessons, where the
moves have their own pace, and not without animations. A touch on the board ends the scene. The sounds are in time with it, and Hoot's
comment and the end of a game wait until the piece is gone.

## 4. Screens and navigation

**Built**

```mermaid
flowchart LR
    Play --> NewComputer[New game against Stockfish] --> Game
    Play --> NewTwo[New two-player game] --> Game
    Play -- Continue --> Game
    Games -- open --> Game
    Game -- finished --> Review[Review, on the same screen]
    Play -- your mistakes --> Practice
    Play -- next lesson --> Lesson
    Learn --> Lesson & Revision & Examination
    Lesson -- finished --> Next[Next lesson]
    Train --> Puzzles & Thinking[Questions, looking ahead] & Head[In your head] & Endgames & Famous[Famous games] & Practice
    Train --> Openings & Lab[What if?]
    Play & Train & Lab --> Sparring[Openings with Hoot]
    Sparring --> Lab & NewComputer
    Openings --> Lab --> NewComputer
    Lab --> SetUp[Set up a position] --> Lab
    Play --> SetUp
    Review --> Lab
    Review --> Again[Decide again]
    Games --> Import
    Progress -- today's plan --> Practice & NewComputer & Lesson & Revision
    Progress -- any statement --> Evidence[The moves behind it] --> Review
    Practice -- solved --> Review
    Progress --> LookBack[Look back] --> Journal & Evidence
    Progress --> Journal --> Entry --> Lab
    Computer & Lab --> Entry
    Progress --> Settings --> Licences
```

- **Play**: how strong you play and what to work on, the game you left, today's exercises, the next challenge, ten opponents, the Twin, and
  a friend on the same device with or without clocks.
- **Game**: board, players, moves, controls, and the coach when it has something to say. The same screen serves live
  play, looking back and going over a finished game with the coach.
- **Learn**: what to learn next and why, then nine courses with their lessons and an examination each. Nothing is locked.
- **Lesson**, **revision**, **examination**: one page after the other on the same kind of page as a game.
- **Train**: puzzles by theme, the questions to ask before a move, looking ahead, four ways of doing without the board,
  endgames against Stockfish, famous games, openings and the laboratory.
- **Openings with Hoot**: 33 openings or all of them, from either side. Hoot answers with every move the books know, those with most
  behind them first and most often, until each has been on the board. A new position is taught: all good answers, why they are played,
  what is played against them, how much of what follows has been seen. A known one is asked from memory, and comes back after a day,
  three days, a week, a month. Any good answer will do; the others are shown afterwards. A weak move meets its counter.
- **Games**: every game, with sharing, deletion that can be undone, and games from elsewhere.
- **What if?** A tree of variations beside a copy of the game. The game's moves, the player's ideas and Stockfish's have
  colours of their own, and Stockfish says nothing until it is asked. Then it names the best move and why, and every move that is tried
  stands beside it: two boards, two evaluations, and both go on in step. On a phone Hoot's card makes room for them.
- **Set up a position**, from the first page, the laboratory or the menu of a game: pieces anywhere, either side to move, and one
  button to ask Stockfish. Whether a side may still castle cannot be seen on a board, so there is a switch for each. Coming from a game
  they stand as the game has left them. What no game can bring about is refused with the reason, because Stockfish 19 ends when it is given
  more than eight pawns, or more pieces than pawns could have become.
- **You**: the Chess Twin. A plan for today, the week and the month, how strong you play, what to work on, how your skills compare, what you do
  more often than others, and what has stayed with you from practice. Plain sentences with their numbers. Each one
  opens the moves it is based on, and each move opens its game.
- **Look back**: any week or month in sentences, a year in charts, what you solve alone and what has stayed, how sure you were,
  what you have learned, and ratings from elsewhere.
- **Journal**: your own words, with the position they are about. Games and the laboratory open it with the position on the
  board, and it saves itself however you leave it.
- **Practice**: positions from your own games in which you went wrong. Find something better, with hints if you want them.
- **Settings**: language, light or dark, colour theme, text size, board on a table or flat, its colours, pieces, notation, how much the
  coach's explanations take for granted, export, backup, and making the coach forget you.

Tabs sit at the bottom of narrow windows and at the side from 600 dp. The app shows only what works; there are no
"coming soon" entries.

**Visual direction.** A friendly chess school: playful, but tidy.

- **Board.** It leans back like one on a table, with carved pieces standing on it, and a sliding switch lays it flat. The perspective
  is real: touches, drags, arrows and marks all go through the same projection (`TiltedView`), and the flat board is the
  same code without it. Each game gets one of five boards, always the same one for the same game. Face to face the board
  is always flat, because one of the two would see a leaning one from behind.
- **Angle.** The board on the table can be seen from 40 to 75 degrees above it, 57 unless changed. The projection, the edge of the board
  and the room it takes follow from that angle. The pieces are pictures, so `tools/pieces.py` renders them from seven angles; between those
  they are drawn a little shorter or taller. They are always seen from further down than the board, or they would look squat and alike. While
  the board is being tilted (`BoardTilt`) only boards follow; the setting changes when the fingers let go, since that draws the page anew.
- **Light.** One lamp, high up in front on the left, for the pictures of the pieces and for the board. Each piece throws a shadow with its own
  outline, sharp at the foot and softer the higher the part that throws it, and it is darker close to a foot, where little light gets in. A
  piece in the air loses that dark ring at once, which shows that it has left the board. The shadows (`PieceShadows`) are worked out once and
  in small, and they are a deeper tone of the board and not black. On the computer that runs the tests, drawing those of 32 pieces takes 6 ms,
  besides 10 ms for the pieces; the plain round patches before them took 3 ms. On a phone's graphics chip this has not been measured. The squares
  lie a little lower than the frame.
  In the pictures of the pieces, grooves and collars are darker because `tools/pieces.py` asks how much of the sky each point can see.
- **Materials.** The pieces on the table come in eleven: ivory and ebony, maple and walnut, silver and steel, gold and bronze, marble, granite,
  jade, porcelain, clear glass, frosted glass, and the matt plastic of a club. Metal mirrors a room with bright windows, since an even sky
  would leave it grey. Glass is transparent in its picture too: the squares behind it show through, and it throws a weaker shadow. They do
  not bend behind it, as each piece is one picture for every square. The pictures of a set lie on one sheet for each angle, 10 MB for all
  sets together, and the app reads a sheet no larger than it is drawn (`Sheets`), which on a phone takes a quarter of the memory.
- **Boards** are painted in ten ways, or of three woods, marble, granite, jade, porcelain, silver, gold, clear or frosted glass. `tools/boards.py` computes
  a picture for each of the 64 squares, all cut from different places, and a strip for the frame. A board of glass is a picture as well and
  hides the page behind it, because the pieces have to stand out on any page.
- **Outlines.** Every piece must be seen at a glance on every square. Before, on the light squares of an average board, less than half of the
  outline of an ivory piece had a contrast of 1.5 to 1 with the square, and on the worst a fifth. Now `tools/pieces.py` darkens the edges in a
  tone of the piece itself. `PieceContrastTest` looks at every piece of every material, from all seven angles, on both squares of all 21
  boards, and wants 95% of each outline to have that contrast. For boards that are not painted it takes their average colours, and
  `BoardSurfaceTest` checks that these are right and that no grain or vein makes a dark square look light. Glass pieces also get a tint, or
  nobody could tell white from black.
- **Colour.** Backgrounds are quiet, pale lavender or deep navy. Purple marks the main button. The others mean something:
  green is good, amber careful, red a mistake, magenta a trap, gold something learned. On the board each comes with its own
  shape, so no meaning rests on colour alone. The other colour themes turn the quiet colours and leave the meanings.
- **Voice.** Professor Hoot says one or two plain sentences on a card. What would give too much away waits behind "Show me"
  or "Tell me more". The ten levels are animals from Pip the chick to Stockfish itself, each with a playing
  style of its own unless another is asked for.
- **Movement.** Pieces lift and glide, captured ones tip over, stars fly when something has been learned. With animations
  switched off in Android everything simply appears.
- **Play with a friend** shows the board, clocks, captured pieces and a draw button. No teacher, no hints, no engine.

The typeface is Figtree. The pieces and the surfaces of the boards were made for ChessForge (`tools/pieces.py`, `tools/boards.py`); the animals and signs are Microsoft's Fluent
Emoji.

### Language

The app is in English, on every phone: `Languages` gives its pages, its notifications and its dates British English, or the English of the
device. Versions 0.9.0 and 0.10.0 also spoke Bengali. The owner has put that aside; the translation and what belongs to it wait in
[`paused/bengali`](../paused/bengali/README.md). A number is still shown with `digits()` or a `%d` in a resource, and the name of an opening
with `spokenOpening()`, so that another language would only take its texts.

## 5. Chess engine integration

Stockfish runs as its own process and speaks UCI over standard input and output.

- **Isolation.** If the engine crashes, the game does not. The client notices, restarts it, and the player sees
  "Try again" with the position intact.
- **Packaging.** Android 10 and later only run programs from the native library directory, so the binary is packaged as
  `libstockfish.so` and extracted at install (`useLegacyPackaging`). Turning that off breaks the engine.
- **Network.** Stockfish 19 needs one 98.5 MB network. The build downloads it, checks its SHA-256 and embeds it. It is
  not in Git: it sits just under GitHub's 100 MB file limit, and history would keep every update for ever.
- **Queueing.** Searches run one at a time. Leaving the screen, taking back or resigning cancels the search with `stop`.
- **Battery.** At most two threads and a 32 MB hash. The engine stops when the app leaves the foreground. `RestingEngine` sees to that in one
  place: a search that is under way stops, and begins again when the app is back, so no page can forget it. In the background only two small
  jobs are left, a look for updates once a day and the reminder, both planned by Android for when it suits.
  Hoot is drawn 15 times a second while he only breathes, and after 40 seconds without news he only moves to blink. In the third minute of
  thinking that is about 720 pictures instead of some 5,050 in most of his moods, the average of 40 tries in a test for a screen with 120 a second. A clock is
  drawn once a second and not ten times. Devices nearby are asked for in the first minute only, as that keeps the radio awake.
- **Saving battery.** With the phone's battery saver, always or never, as the player likes. Then the screen may turn off, Hoot, captures and
  confetti keep still, the window asks for 60 pictures a second, "What if?" ends after two steps, the Twin learns only while the phone is charging, devices
  sync when the app is opened or when asked, and "same as device" means dark. What is said about chess stays as exact and opponents as strong. How
  much longer a battery lasts has not been measured: that takes a phone.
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

**Clocks, draws and giving up.** With a clock nothing can be taken back, so such a game has no coach either. The computer's time is measured
like the player's. Every level judges a draw offer at depth 12: it agrees when the player stands better by a pawn or more, or when the game
is even and either thirty moves old or down to four pieces. From level 6 on it resigns once it is lost by ten pawns and has been a queen
behind for three moves. Weaker levels and the Twin play on, because winning a won game has to be learned.

**Styles.** A style never makes a move better or worse; the level has already decided that. Once the level has settled on a
move, Stockfish is asked for the alternatives, and those that are about as good (within 140 centipawns for the weakest
level, 15 for the strongest) are compared by what they are like. `Scene` reads that off the board: does it trade, offer
something, aim at the king, take away moves, answer a threat with a threat? Each style likes some of these and dislikes others. A
Trickster also has Stockfish look at the answers, and prefers moves after which the natural ones are mistakes. In the
opening each style plays its own lines, 164 in all, for as many moves as fit the level. Stockfish has checked each of them.

Played against the neutral style at level 6, every ten moves. Differences between styles are large; those in strength are
small, with an error of about 4% where 145 games were played and 8 to 11% elsewhere:

| Style | Score | What shows |
|---|---|---|
| Neutral | | queens gone by move 20 in 15% of games, 0.32 more aimed at the king, 1.6 threats |
| Attacker | 41% (145 games) | 0.57 more aimed at the king, twice as many checks and sacrifices |
| Counterpuncher | 42% (145) | a threat answered with a threat half again as often |
| Builder | 47% (145) | healthier pawns, more active pieces |
| Finisher | 41% (37) | twice as many trades, queens gone in 59% |
| Hunter | 42% (38) | 2.8 threats |
| Squeezer | 45% (37) | half again as much space, fewest checks |
| Defender | 46% (38) | fewest sacrifices and pawn storms |

`./gradlew :core:opponent:styleLadder` repeats the measurement. What nobody has measured is whether people notice.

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
unprotected" or "overlooked a threat", which also feeds the player model.

**The answers in the openings.** `tools/answers.py` has the vendored Stockfish look at each of the 8,295 positions that the named
openings and the lines known by heart go through: 600,000 nodes, the six best moves. A move from the books is a good answer if it
costs less than 5%, any other if it costs less than 2%. What the books play beyond that is kept with what it is worth, so that Hoot
can play it and show its counter. The result is `answers.tsv`; the program gives the same file each time. Of the 220 moves that the
guides teach to the side that chooses them, 219 are good answers; the other one is the King's Gambit itself. A test has Stockfish judge
40 of the positions afresh.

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

**Manners.** A dial with five steps says how much the coach talks. It can be turned at any time, and the last choice is kept
for the next game.

| Step | Says |
|---|---|
| Asleep | nothing until the game is over |
| On call | hints when asked |
| Watchful | also stops mistakes |
| Lively (at first) | also has a word now and then: on about three moves in ten |
| Chatty | something about every move and a question before every move; also stops small slips |

When a move is stopped, the computer waits. The player can take the move back, ask what
is wrong, ask what is better, or play on, and the same move is never brought up twice.

**Talking without being asked** (`Teacher`). The coach names the opening and its idea, says when the known moves end and what
to aim for then, notices traps before and after they work, praises a move that was hard to find, comments small slips
without stopping the game, and gives general advice where the board plainly shows it: 24 kinds, from "your king is shut
in" to "your pawns point to this side", each with the squares that prove it. At most twice a game it says that the
moment matters, without saying for whom. It never names the move to play, except in a lesson. Whatever is a help with a
move is noted like a hint, so that it does not count as the player's own find. What the player has heard least often comes
first.

**Lessons in a game.** Every third game, or every second at the highest step, the coach offers an opening that fits the
player's side and level. The computer plays along; each move is shown and explained. When the opening comes round again,
the player is asked for the moves first. Leaving the line ends the lesson without a word of blame.

**What the coach knows by heart** is written in text files, one set for each language, not in code. Tests play through every
line: each move must be legal, Stockfish must find each opening playable for both sides, and each trap must be a real
mistake that the given line punishes. Where setting a trap costs something against good play, the text has to say so.

**Jokes** are kept apart from what is said about chess, in small italics, and never hint at the answer.

**Steps.** A hint first asks a question that fits the position ("What is your opponent threatening?"). The second step
points at squares and names the threat. Only the third names the move, the line, the best reply and why other moves are
worse. Moves made after a hint are kept out of the progress figures, and so is the next move of whoever goes to the laboratory
during a game.

**Detail.** Simple, standard, advanced and expert change what is said and how much, from "it attacks the rook and the
king" to whole variations with evaluations and pawn structure. Unless the player chooses one, it follows the strength
their games show.

**Memory.** When the coach stops a mistake of a kind that keeps coming back, it says so. When the player is in a position in which
they went wrong in another game, by whatever order of moves, it says that too, with the move that went wrong.

**Quiet mistakes.** Where nothing is lost at once, `Ground` compares what the move and the better move did to the lasting things:
castling, the pawns before the king, pieces aiming at the king, lonely and doubled pawns, passed pawns, squares no pawn can guard,
the pair of bishops, development, and how much of the board the pieces see. Each reason was tried on 2,763 quiet mistakes and 7,354
other quiet moves of rated games. Those kept fit mistakes 1.5 to 2.7 times as often. Four that had seemed just as sensible fitted
good moves as often as bad ones ("castling was better" among them) and were dropped. About a third of quiet mistakes get a
reason; for the rest the coach says what changed, and does not pretend to know why.

**Expressions.** Professor Hoot is drawn in code: 22 joints, each on a spring, and 24 moods that say where they should be. One mood
flows into the next, which pictures could not do. He breathes, blinks, and looks at the last move or the piece in the
player's hand. `reactionTo` decides what he feels at each turn from two things only: what everybody can see on the board, and what he
thinks of a move of the player that is over. A test makes sure that a mistake of the other side changes nothing in his
face, because that would be a hint. With animations switched off he changes his expression and keeps still.

`Deed` names what a move does from the board alone, in 30 kinds from a double check to a knight on the rim. Three of them (a fork, an
attack, a piece offered) are telling: the player may have overlooked them, so he shows them only when the coach has judged the move, and
never for the other side. How good the move was colours the reaction: a brave move that fails looks different from a greedy or a
careful one. `Milestone` looks at the whole game instead of the last move, and `Lore` knows the names of variations and the player's own earlier
games. `Phrasebook` lets him say nothing twice before he has said everything else there is for the occasion.

Measured on 96 real games with 6,602 turns, at the fourth step of the dial: 77% of the player's own moves get a reaction of their own before
they are judged and 83% after, against 32% before there were kinds of moves. The sentence he says most often in a game comes 1.5 to
1.6 times on average and at most 4 times; it used to be 3.9 and 8. Only the opening of a game and the player's own games can
surprise him; that a move is new is said from those games, and never of chess as a whole.

**An aim.** The coach greets the player with what to pay attention to in this game: the remedy for the kind of mistake that costs them
most. How the opponent likes to play waits behind "Tell me more".

**Leaning on hints.** Whoever has asked at three of their last four moves is encouraged to try the next one alone.

**Fairness.** The coach exists only in games against the computer. "Serious" games, without take-backs, keep it silent
until the game is over. Two-player games have neither coach nor review.

### Prepared: language-model text

Templates are exact but plain. A language model could make the same findings read more naturally. It would never be
required, and never a source of facts.

**The validator** treats model output as untrusted. The model answers in a fixed JSON schema and may refer to moves and
lines only by their ids in the findings. Any move, square, evaluation or tactic in the prose that is not in the
findings rejects the answer, and the template text is shown instead. The player is never shown an unchecked claim.

**Built so far:** the interface (`Storyteller`), what it gets to know (`Findings`: the position and the coach's own sentences), and
a first validator. It turns down any move, square, number or chess word that the coach did not use, anything too long, and
anything that takes more than four seconds. The app comes without a storyteller, so nothing of this is active.

**Providers** would sit behind that interface: on-device models where the device offers
one, and cloud text through a ChessForge backend. Provider keys live only on that backend; the app holds a short-lived
token for it and nothing else. Cloud text is off until the player turns it on, and the setting says what is sent: the
position, the findings and the level, never the journal or a name.

**Needed from the owner first:** a decision on whether to run a backend at all, and which provider.

## 7. Player data model

### Stored

| Table | Columns |
|---|---|
| `games` | id, mode, level, style, opening asked for, side, names, seating, clocks, coaching, start position, moves, thinking times, taken-back moves, result, times |
| `reviews` | game, the moves it covers, Stockfish's lines for every position, the version of the counting rules it was read with |
| `hints` | game, move, the furthest step seen |
| `warnings` | game, move, position, the move the coach stopped and the reply to it |
| `findings` | game, move, position, quality, cause, chance given away, whether the coach stopped it |
| `observations` | game, move, what was counted, whether it happened |
| `practice` | game, move, stage, when it is due |
| `attempts` | game, move, when, how it went |
| `lessons` | lesson, the page reached, when learned, when last revised, stage, when it is due |
| `tries` | which task, its topic, when, how it went, how long it took, how sure the player was |
| `notes` | saved variations as PGN, with the game they came from |
| `repertoire` | side, line, name, when it was added |
| `journal` | kind, the player's words, when, and the game, move and position they are about |
| `ratings` | from where, how much, when |
| `topics` | what the coach has already told the player, how often and when last |
| `looks` | game, the moves it covers, what Stockfish makes of every legal move the player had, how many moves they found without help |
| `twin` | what the Twin has learned, and from which games |

Moves are stored in UCI. A review is only used while it covers exactly the moves of its game, so a game that goes on
after a take-back is reviewed again. `findings` and `observations` can be worked out again from the rest, and are, whenever
the rules for counting change.

### Chess Twin

The Twin is a statistical model computed by code. Nothing about the player is stored as a conclusion: strengths, habits
and trends are worked out from the counts each time, so they cannot drift away from the games. How it counts, what it
compares with and how well that holds up is in [PLAYER_MODEL.md](PLAYER_MODEL.md). The rules that keep it honest:

- **No claim without a sample.** Something is said only when chance is an unlikely explanation. Until then the app says that
  it does not know yet, and how much more it needs.
- **Compared with equals.** A count is held against what is usual at the player's own strength, not against perfection.
- **Recent.** Only the last 40 games count.
- **Open to checking.** Every statement opens the moves behind it.
- **Yours.** It stays on the player's own devices, and Settings can erase it without touching the games.

**Practice.** Every mistake can come back as an exercise. Solved alone, it returns after 1, 3, 7, 30 and 90 days; solved with
help it steps back; shown the answer, it starts again. At most five new ones a day, those of the current focus first.
"Reliable" means solved alone after a week, "mastered" after a month.

**Twelve abilities** (`Profile`). Openings, tactics, position, calculation, defence, endgames, pawn structure, planning, patterns,
visualisation, time and a cool head. Each is judged by what belongs to it: counts from games where games say something, and
tasks from the collection, from revisions and from examinations. A task counts only the first time, only without having been learned
on the same day, and weighs by its difficulty. The level shown is one the player has reached with a probability of nine in ten, and nothing above
"intermediate" is said until it has been shown both in games and with new tasks, where both are possible. Ratings of puzzles are taken as
200 points higher than those of games; that is a rule of thumb and has not been measured. The ability that lies clearly
behind the others decides the next lessons, the training in the daily plan and the famous game to look at.

**Character.** Taste is told apart from faults. Whoever takes the forcing one of two equally good moves is a Fighter, whoever trades
at every chance a Trader, and so on, but only if it stands out from others of the same strength. How well the player does in
open and closed positions, with kings on opposite wings and without queens is compared in the same way. A bad habit that stood out in
the 30 games before the last ten and is gone counts as put right.

**The academy.** The curriculum is text, in `academy/` of `core/knowledge/src/main/resources/knowledge/en` and `bn`, one file for each course.
A lesson is a list of pages: `show` (look, with a line to play through), `try` (guided), `slip` (a mistake and its
punishment), `find` (alone), `touch` (point at squares) and `ask` (a question). Every trap makes a lesson too, with one more kind of page: play any sound
move but the one that falls for it. It closes with two positions from the
collection the player has not met, so nobody passes by remembering the page. Finishing a lesson proves little, so it
comes back like a practice position: 1, 3, 7, 30 and 90 days later, with fresh positions. A revision solved without help
moves it on, one mostly shown sends the player back to the lesson. What to learn next is, in this order: what is due,
what was begun, what helps against the current focus, what comes next for somebody of the player's strength.

A move that is not the answer goes to Stockfish. If it is as good, the lesson says so and asks for the other; if not, the
coach explains what is wrong with it. An examination gives no help and no second try. Lessons passed in it count as
learned.

No collection has positions about names of squares, written moves, stalemate, castling, sleeping pieces, the centre or winning time.
Tasks about these are made up by the rules, from openings people have really played, so that there is always another one.

A check against the specification found that the first version of the academy never taught how moves are written, had no lesson
on overworked defenders, on opening and closing lines, on combinations, on famous mates or on pieces working together, and that
14 lessons had no exercise of their own to do alone. The test had let that pass, because any theme of the collection counted as
one. It now asks every lesson for every part, and the curriculum for every topic.

The collection of 6,549 positions is a selection from the Lichess puzzle database, chosen by theme, rating, popularity and length, and
packed as text. Every puzzle has one solution there. The tests replay all lines by the rules, and let Stockfish check every
answer, mistake and claim of the lessons.

**Training.** The strength at puzzles is worked out like a rating in games: each puzzle is an opponent, and only the first try at
it counts. The next ones lie a little below, so that about two of three are solved. Trainings that grow step by step (the
questions before a move, everything in the head) go up after three successes and down after two failures. Predictions of the
other side's answer are counted apart from the player's own moves. An answer that holds as well as the best one counts as
foreseen. Confidence is asked before anything is told; somebody who is certain and right less than 70% of the time is told so.

**Imported games** count for the player model and for practice only if the player says which side was theirs. An imported game
is always over, whether or not its record says how it ended.

**Endgames.** After each move Stockfish says whether the win or the draw is still there. The limits are chances to win of
0.58 and 0.28, because the hardest win (bishop and knight) begins at about 0.7. Holding a draw for 20 moves counts.

**The plan** fits the minutes the player has: what is due from the academy first, then exercises, a new lesson, and the rest for a
game at the level at which they neither win nor lose nearly everything. From 20 minutes on, five of them go to a training: own
openings and endgames that are due, otherwise what the weakest skill asks for, otherwise puzzles. Goals for a week count on five
days, those for a month on twenty. They come from what will be due by then and from the time there is. When less than 60% of
what was learned is still there a week later, there are half as many new lessons.

**Looking back.** Everything about a week or a month is counted when it is looked at; nothing is stored about it. "Better than the
week before" is said only when chance is an unlikely explanation (two standard deviations, with the spread between games taken
into account). The strength of a past month is worked out from the 40 games before its end, in the same way as today's. What
the engine says about moves in games and what the player solves alone are shown apart, because a good move can also be luck.
Six days are enough for "a week later", since nobody comes back at the same hour.

**Advice** needs at least ten cases of whatever it is about, brings its numbers, and leads to the training that helps.

**The journal** is read by three things only: its own pages, the review of the game it was written in, and a backup the player asks
for. What somebody keeps writing about is found by a list of words that anyone can read, in `journal.txt` of each language, and
each theme opens its entries. Erasing what the coach knows does not touch the journal.

**Planned**

| What | Phase | Why not now |
|---|---|---|
| Judging the plan somebody wrote down during a game | With the language model | It is quoted in the review. Judging it takes understanding free text |

**The Twin as an opponent** is not a level with a style on top. For every legal move it works out how likely the player is to
play it, and draws one by these chances, mistakes included. It learns that from the player's latest 60 finished games: how
strong they are, what counts more or less for them than for others, and what they keep doing. Moves made after a hint are
left out, and where the coach stopped a mistake, the mistake is what counts. Games between two people are never looked at.

While the first page is open, Stockfish looks through finished games in the background, a few seconds for each. The Twin can be
chosen once it knows 10 games and 250 of the player's moves. Until then the app shows how far it has come. It learns again
after every game. [PLAYER_MODEL.md](PLAYER_MODEL.md#the-twin-as-an-opponent) says how it works and how well.

An earlier version was a level of Stockfish with six habits and the player's openings, open after about two games. A check in
December 2026 found that this was not what a Twin should be, and it was replaced.

**The level** begins where the player's imported games or their own words put it, or at 2. As long as they have only won, or only lost,
nobody knows where they belong, so every game counts: one level after the first, two after each that follows. After that it takes
three games. In a simulation with the spacing of the ladder above, a player of 1,700 was within one level of an even opponent after 2.5 games
instead of 9, and at once if they had said that they play a lot; one of 2,300 after 4 instead of 15. Real beginners have not tried it.

**Challenges** lead through all styles, the plainest first, at the level that makes for even games. A style that punishes the
player's current weakness is put forward; one that keeps winning is left for later. After all twelve the next level begins.

### Backup

Today: PGN export of every game, and direct transfer to a new device. Cloud backup is switched off in the manifest so
that games never leave the player's devices unasked. PGN files can be imported.

"Save everything" writes one ZIP with a database in the app's own format, the settings as text, and what is in it. A backup from
an earlier version is therefore brought up to date by the same migrations as the app. A file that is to be restored comes from
outside: it is unpacked under names of our own and only up to 300 MB, read from beginning to end, and compared with its own
summary. Then the app says what is in it and asks. Either it is added to what is there, as between two devices (see section 4), or rows are copied in one
transaction, so that it replaces everything or nothing. The file
is not encrypted, and the settings page says that whoever has it can read the journal.

## 8. Responsive design

There are no device classes and no model names in the code. `chooseGameLayout(width, height, hinge, aspect)` works out the
largest board each arrangement would allow and takes the arrangement with the best one:

| Arrangement | Typical window |
|---|---|
| Stacked: opponent, board, you, moves, teacher, buttons | Phones, tablets in portrait, narrow split screen |
| Side by side: board on the left, the rest beside it | Anything wide, from phones in landscape to large tablets |
| Book: board on one half, moves on the other | Foldable half-opened with an upright fold |
| Tabletop: board above, controls below | Foldable half-opened on a table |
| Scrolling | Windows too small for anything else |

Rules every arrangement follows: the whole board is visible, no control overlaps it or the fold, every target is at
least 48 dp, and text can grow to 1.5 times.

Folding, rotating and resizing redraw the screen in place. The activity is not restarted, and if the system does restart
it, the game is reloaded from storage at the same move.

The main buttons stay at the bottom, within reach of a thumb. The coach speaks beside the board and never over it. Where
there is room, its card shares the panel with the moves; in tighter windows it takes their place; in the smallest it is one
line that opens a sheet.

## 9. Development milestones

Each phase ends with working software, its tests and a review before the next begins. See [ROADMAP.md](ROADMAP.md) for
scope and exit criteria.

| Phase | Result | State |
|---|---|---|
| 1 | Board, rules, Stockfish, computer and two-player games, history, layouts | Built |
| 2 | Coach, game review, first progress page | Built |
| 3 | Player model, Chess Twin, practice | Built |
| 4 | Academy | Built; not yet reviewed by a chess teacher |
| 5 | Computer personalities, traps, playing the Twin | Built |
| 6 | Training: puzzles, thinking, blindfold, laboratory, openings, endgames, famous games, PGN import | Built |
| 7 | Plans, looking back, calibration, journal, backup | Built |
| 8 | Pen, windows, keyboard, start-up profile, benchmarks | Built; nothing measured on a real device yet, see [DEVICES.md](DEVICES.md) |

## 10. Testing strategy

| Layer | How | Coverage |
|---|---|---|
| Rules | Published move counts (perft); named cases; comparison with Stockfish | Castling, en passant, promotion, mate, stalemate, every draw rule |
| Engine | Scripted fake for failures; real Stockfish for behaviour | Crash, hang, cancel, illegal output, strength limits |
| Game flow | Virtual time | Turns, take-back, resign, draw claims, engine failure |
| Tactics | Named positions; a sample of labelled puzzles | Every pattern the coach names, and that its claims hold on the board |
| Judging | Real Stockfish on real games | Causes, forced moves, mates, interrupted reviews |
| Player model | Named positions; invented players with known weaknesses; rated games it has not seen | What is counted, planted weaknesses found, false alarms, silence without a sample |
| Styles | Named positions; the plain engine as opponent; whole games | What a move is like, no strength lost, no illegal move, every line playable |
| Practice and plan | Fixed days; scripted engine | Intervals, order, daily limit, wrong tries, help, engine failure |
| The coach | Scripted engine | When it speaks, when it stays silent, take back, play on, failure |
| What it knows by heart | Real Stockfish on every opening and trap | Legal moves, playable openings, mistakes that are mistakes, honest risks |
| Academy | The rules and real Stockfish on every page; every lesson, a revision and an examination gone through | Answers that are best, mistakes that are mistakes, no page without a way on |
| Training | Scripted engine; invented players of known strength | Levels, predictions, hidden boards, strength found within 220 points |
| Famous games and endgames | Real Stockfish on every move asked for; both sides of every endgame | Best moves that are best, goals that can be reached |
| PGN | Files with comments, variations, mistakes and rubbish | What is read, where it breaks off, writing and reading back |
| Looking back and planning | Made-up weeks and months; the calendar in another time zone | What belongs to a week, changes that are none, goals that hold still while they are reached |
| Backup | Two devices with every table filled; ten kinds of damaged files | The same rows on both; nothing changed by a file that is no good |
| Privacy | Reads the source code | Only the updater goes online, and it knows neither games nor journal |
| How much it talks | Real Stockfish on whole games between weak players | Share of moves with a word at each step, at most two calls for attention |
| Its words | Every kind of remark at every level of detail | No gaps or leftovers in sentences, no answer given away in the first step |
| Storage | Real database under Robolectric | Round trip, damaged records, ordering, upgrades from every earlier version, forgetting |
| Board | Real composable, with Android's own events for the pen | Touch, drag, mouse, pen, arrows of one's own, keyboard, screen reader |
| Sounds and voice | Android's own player, a lent voice and loudspeaker, imitated; the files themselves; a voice that is computed | Which sound for which move, button and answer, one at a time, silence on a silent phone, nothing given away, no clicks; pitch, melody, vowels and length of all four voices |
| Every page | Six windows from a folded phone to a large tablet | Nothing outside the window, 48 dp targets, a name for every control, headings, a game with the keyboard alone |
| Language | The whole app on a phone in another language | Texts, numbers and dates in English |
| Layout | Real game, practice, lesson, training, laboratory and endgame screens in 23 windows, 63 situations, 2 text sizes, leaning and flat board | Whole board visible, no overlap, 48 dp targets, fold kept clear |
| App | Whole app with real storage and real Stockfish | Full games, hints, mistakes, review, progress, practice, forgetting, restart, folding, deletion, sharing, export |
| Device | Instrumented test, run on an emulator | Packaged engine starts and answers |

Layout tests save a screenshot of each window for review. They check geometry, not beauty: someone still has to look.

The shrunk release build was also run on an emulated Android 14 tablet:

- The packaged engine started, answered a dragged move, stopped when the app left the screen, and the game was still
  there after the app was killed.
- A game saved by the first version was still there, and could be continued, after the update to the version with the
  coach.
- After an update to the last phase, the first page came up, an entry was written into the journal and kept when the page was
  left with the back key, and Stockfish answered in an endgame.
- The coach gave a hint in three steps, stopped a premature queen move, explained it, let it be taken back, and let it
  be played. The finished game was reviewed and counted on the progress page.

The emulator had no hardware acceleration. While its own system was still starting up, Android once closed the app as
"not responding"; the app's main thread was waiting for Android's keyboard service at that moment. It did not happen
again. Start-up on a real, slow device deserves a look.

**Not proven yet**

- No physical device has run the app. The ARM build of the engine compiles but has never been executed.
- Folding is tested by reporting a hinge to the app, not by folding a device.
- Frame rate, battery and heat have not been measured, and start-up only on that emulator, where 20 seconds from the start on
  now cost 15 seconds of processor time instead of 32: a trace had shown that all lessons were set up before the first page
  asked for the name of one. The start-up profile made no difference there that could be told from chance (4.0 seconds with it, 3.9
  without). What it does on a phone is open.
- TalkBack users have not tried it. The board exposes every square and move to screen readers, and tests cover that.
- Nobody has learned from the coach yet. Whether its questions and explanations help beginners needs beginners.

- Nobody has compared what the Twin says about a player with a teacher's opinion of the same player.

Planned with its phase: validator tests that feed language-model text with false claims and expect rejection.
