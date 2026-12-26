# ChessForge

A chess trainer for Android tablets, foldables and phones. The board comes first, everything works offline, and nothing
on screen is made up: every move is checked by the rules and every evaluation comes from Stockfish.

<p>
  <img src="docs/screenshots/tablet-landscape.png" width="560" alt="A hint on a tablet: an arrow on the board shows the move, the coach explains the fork beside it">
  <img src="docs/screenshots/phone.png" width="165" alt="Reviewing a mistake on a phone: the better move in green, the reply that punishes the mistake in red">
  <img src="docs/screenshots/foldable-tabletop.png" width="310" alt="A half-folded phone on a table: the board on the upper half, controls on the lower half">
</p>

**Phases 1 to 3 of 8 are built.**

- **Play** Stockfish at ten levels, or another person on the same device. Take moves back, replay them, look back
  through a game, keep and share games as PGN.
- **A coach** that is quiet until you ask or make a real mistake. A hint starts with a question, then shows where to
  look, and explains the move last. After a mistake you can take the move back, ask why, or play on.
- **Game review** finds the moves that decided the game, says why in plain words, and lets you play through the better
  line on the board.
- **Chess Twin**: what your games say about you, compared with people of your strength: how well you play, what to work
  on, which habits stand out. It opens the moves behind every statement, and stays silent until there are enough of them.
- **Practice** brings your own mistakes back until you solve them, after a day, three days, a week, a month.
- **A plan for today** that fits the time you have.
- **Your look**: 6 colour themes in light and dark, 12 boards and your own colours, 4 sets of pieces.

Two people playing each other get none of the coach: a two-player game has no engine to ask. The academy,
computer personalities and training are planned, not present. See the [assessment](docs/ASSESSMENT.md) for the design, the
[player model](docs/PLAYER_MODEL.md) for what the Twin counts, and the [roadmap](docs/ROADMAP.md) for the order.

## Build

You need JDK 21 and the Android SDK with platform 37.2, NDK 30.0.16248370 and CMake 4.1.2. The tests also compile
Stockfish for your computer, which takes CMake and a C++17 compiler on the `PATH`.

```
./gradlew :app:assembleDebug
```

The first build downloads Stockfish's 98.5 MB network and checks it. APKs land in `app/build/outputs/apk/debug`, one
for each processor type. Install `arm64-v8a` on a phone or tablet:

```
adb install app/build/outputs/apk/debug/app-arm64-v8a-debug.apk
```

## Release

The [Release workflow](.github/workflows/release.yml) tests and builds `main`, signs the APKs and attaches them to a draft
release. Nothing is public until someone opens the draft and publishes it.

It needs a signing key, made once and kept for good: Android only installs an update signed with the same key.

```
keytool -genkeypair -keystore chessforge-release.keystore -storetype PKCS12 -alias chessforge \
  -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=ChessForge"
```

Add two repository secrets under Settings, Secrets and variables, Actions:

| Secret | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | The keystore file as text: `base64 -w0 chessforge-release.keystore` (macOS: `base64 -i`) |
| `ANDROID_KEYSTORE_PASSWORD` | The password you chose |

Then run Actions, Release, Run workflow on `main` with a version higher than the last, such as `0.2.0`. To build a version
yourself, pass `-PappVersion=0.2.0` to Gradle.

## Test

| Command | What it covers |
|---|---|
| `./gradlew test` | Everything that runs without a device, including games against real Stockfish |
| `./gradlew :app:lintDebug` | Android lint; warnings are errors |
| `./gradlew :app:connectedDebugAndroidTest` | The packaged engine on a connected device |
| `./gradlew :core:analysis:puzzleScore -Ppuzzles=/path/lichess_db_puzzle.csv` | Compares the tactics the coach names with the themes of Lichess puzzles |
| `./gradlew :core:player:baseline -Pstep=check -Previews=/path/games.rev` | Tests the player model on rated games; [how to make the file](docs/PLAYER_MODEL.md#repeating-the-measurement) |
| `./gradlew :core:game:levelLadder --args="60 3-4 4-5"` | Plays levels against each other for 60 seconds |

The layout tests save screenshots in `feature/play/build/screenshots` and `app/build/screenshots`.

## Layout

```
app/              navigation, folds, sharing
feature/          play, library, progress, settings screens
ui/               design (theme), board (chessboard), coach (its words)
core/             chess (rules), engine (UCI), game (session, levels), analysis (coach, review),
                  player (Chess Twin, practice), data (storage)
engine/           native (vendored Stockfish), stockfish (Android package)
build-logic/      shared build settings
```

## Licences

Stockfish is GPL-3.0 and is part of the app, which affects how ChessForge can be distributed. Read
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) before publishing. ChessForge's own code has no licence yet.
