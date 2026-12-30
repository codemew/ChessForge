# Third-party notices

The full licence texts ship inside the app (Settings, Open-source licences) from
[`notices.txt`](feature/settings/src/main/assets/licenses/notices.txt).

| Component | Where | Author | Licence |
|---|---|---|---|
| Stockfish 19 | `engine/native/stockfish` | The Stockfish developers | GPL-3.0 |
| Network `nn-1a298aa575a0.nnue` | downloaded at build time | The Stockfish developers | Distributed for use with Stockfish |
| Staunton pieces ("Celtic") | `ui/board` `piece_staunton_*` | Maurizio Monge | MIT |
| Classic pieces | `ui/board` `piece_classic_*` | Colin M.L. Burnett | BSD (the author also offers GPL and GFDL) |
| Print pieces ("Chessnut") | `ui/board` `piece_print_*` | Alexis Luengas | Apache-2.0 |
| Soft pieces | `ui/board` `piece_soft_*` | RhosGFX | CC0-1.0 |
| Figtree | `ui/design` `res/font` | The Figtree Project Authors | OFL-1.1 |
| Fluent Emoji (3D) | `ui/design` `art_*`, except `art_pawn` and `art_people` | Microsoft | MIT |
| Material Symbols and Material Icons | `ui/design` `ic_*`, except `ic_board` | Google | Apache-2.0 |
| Opening names | `core/knowledge` `names.tsv`, from lichess-org/chess-openings | Lichess | CC0-1.0 |
| Positions of the academy | `core/knowledge` `puzzles.tsv`, a selection from the Lichess puzzle database | Lichess | CC0-1.0 |
| Lichess puzzle sample | `core/analysis` `src/test/resources/puzzles.csv`, not part of the app | Lichess | CC0-1.0 |
| Lichess rated games, November 2026 | Measured to find what is usual at each strength (`core/player` `Baseline.kt`) and how people choose their moves (`core/opponent` `usual.tsv`); no games are included | Lichess | CC0-1.0 |
| AndroidX, Jetpack Compose, Kotlin, kotlinx | Gradle dependencies | Google, JetBrains and contributors | Apache-2.0 |

Vendored Stockfish is the `sf_19` tag (commit `edb0d9db6731067ec50ce619ff372b463bc4dd5d`), unmodified, without
`src/universal/`, which ChessForge does not use. The piece drawings were converted from SVG to Android vector drawables.
The Fluent Emoji pictures were made smaller and saved as WebP.

The carved pieces (`pieces_*`), the two pictures made from them and the surfaces of the boards (`board_*`) are
ChessForge's own work, modelled, rendered and computed for it.

## What Stockfish's licence means for ChessForge

Stockfish is GPL-3.0. ChessForge runs it as a separate program and talks to it over standard input and output, but
both are delivered in one app. Anyone who distributes the app must offer Stockfish's complete source under the GPL,
which this repository does. Whether the rest of the app must also be GPL when shipped in the same package is a legal
question this project has not settled. Get advice before distributing ChessForge as a closed-source product.
