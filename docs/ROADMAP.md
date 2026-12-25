# Roadmap

One phase at a time. A phase is finished when its exit criteria hold, its tests pass and it has been reviewed. The
design behind these phases is in [ASSESSMENT.md](ASSESSMENT.md).

## Phase 1: play (built)

Board, complete rules, Stockfish 19, ten computer levels, two-player games, move history, take-back and replay,
layouts for phones, tablets and foldables, themes, storage, PGN sharing and export.

Left out on purpose: coaching arrows and threat highlights (they need the coach), clocks, PGN import, haptics beyond a
light tick on each move.

## Phase 2: the coach

- `core/analysis`: full-strength analysis with several lines, cached by position.
- Tactical and positional detectors: hanging pieces, forks, pins, skewers, discovered attacks, back rank, king safety,
  pawn structure, activity.
- Evidence records, coach policy, hint ladder, template text. All offline.
- Arrows and square highlights on the board.
- Game review: turning points, with the move played, the better move and the reason.
- Language-model text behind `CoachWriter` and the validator, if the owner decides to offer it.

**Exit:** detectors agree with a labelled puzzle set at a rate agreed beforehand; no unsupported claim passes the
validator in an adversarial test set; two-player games still contain no engine.

## Phase 3: the player model

- Tables from section 7 of the assessment, with a migration that analyses games already played.
- Skill estimates by theme, tendencies with samples and intervals, mistakes by cause.
- Chess Twin screen: each statement opens the games behind it.
- The coach adapts to level and focus themes.

**Exit:** simulated players with planted weaknesses are diagnosed correctly; nothing is claimed below the minimum
sample; deleting derived data and recomputing gives the same result.

## Phase 4: academy

- Curriculum from first moves to advanced play as data files, not code.
- Lessons that are played on the board: explain, show, try, find it in a new position.
- Mastery decided by results over time, not by finishing a page.

**Exit:** every position and answer in the content is checked by the rules and Stockfish in the build; a chess teacher
has reviewed the curriculum.

## Phase 5: opponents with character

- Personalities built from weights over real engine candidates: attacker, defender, trader, endgame player.
- Playing against your Twin.

**Exit:** in blind games, styles differ measurably (trades, pawn storms, king attacks); strength stays within its band.

## Phase 6: training

- Puzzles from a licensed set and from the player's own mistakes, scheduled by spaced repetition.
- Visualisation, calculation, defence and endgame drills against Stockfish.
- Opening repertoire; PGN reader; full backup and restore.

**Exit:** each puzzle has one solution, confirmed by the engine; export then import returns the same data.

## Phase 7: development

- Daily plan sized to the time available. Weekly and monthly reflection.
- Journal, confidence calibration, progress in plain statements instead of points and streaks.

**Exit:** every progress statement can be traced to its data; the journal never appears in a network request.

## Phase 8: devices

- Stylus hover and annotation, drag between windows, desktop windows.
- Baseline profiles, start-up time, battery measurements on real tablets, foldables and phones.
- TalkBack and Switch Access sessions with people who use them.

**Exit:** measured budgets for start-up, frame time and battery are met on the target devices.
