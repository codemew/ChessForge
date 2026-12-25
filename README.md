# ChessForge

A chess trainer for Android tablets, foldables and phones. The board comes first, everything works offline, and nothing
on screen is made up: every move is checked by the rules and every evaluation comes from Stockfish.

<p>
  <img src="docs/screenshots/tablet-landscape.png" width="560" alt="A finished game on a tablet: the board on the left, moves and controls on the right">
  <img src="docs/screenshots/phone.png" width="165" alt="A game on a phone: the board above the move list">
  <img src="docs/screenshots/foldable-tabletop.png" width="310" alt="A half-folded phone on a table: the board on the upper half, controls on the lower half">
</p>

**Phase 1 is built:** play Stockfish at ten levels, or play another person on the same device. Take moves back, replay
them, look back through a game, keep and share games as PGN. The coach, player model, academy and training are planned,
not present. See the [assessment](docs/ASSESSMENT.md) for the design and the [roadmap](docs/ROADMAP.md) for the order.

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

## Test

| Command | What it covers |
|---|---|
| `./gradlew test` | Everything that runs without a device, including games against real Stockfish |
| `./gradlew :app:lintDebug` | Android lint; warnings are errors |
| `./gradlew :app:connectedDebugAndroidTest` | The packaged engine on a connected device |
| `./gradlew :core:game:levelLadder --args="60 3-4 4-5"` | Plays levels against each other for 60 seconds |

The layout tests save screenshots in `feature/play/build/screenshots` and `app/build/screenshots`.

## Layout

```
app/              navigation, folds, sharing
feature/          play, library, settings screens
ui/               design (theme), board (chessboard)
core/             chess (rules), engine (UCI), game (session, levels), data (storage)
engine/           native (vendored Stockfish), stockfish (Android package)
build-logic/      shared build settings
```

## Licences

Stockfish is GPL-3.0 and is part of the app, which affects how ChessForge can be distributed. Read
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) before publishing. ChessForge's own code has no licence yet.
