# Roadmap

One phase at a time. A phase is finished when its exit criteria hold, its tests pass and it has been reviewed. The
design behind these phases is in [ASSESSMENT.md](ASSESSMENT.md).

## Phase 1: play (built)

Board, complete rules, Stockfish 19, ten computer levels, two-player games, move history, take-back and replay,
layouts for phones, tablets and foldables, themes, storage, PGN sharing and export.

Added with the new look after phase 3: a board in perspective that can be laid flat, clocks for two players, and an animal
for each level.

Added after phase 8, when the app was searched for gaps: clocks against the computer, draw offers, and strong levels that resign what is
lost. The clock does not change how strong a level is, as none thinks for more than two seconds. A newcomer is asked how well they play, and
whoever only wins, or only loses, changes level faster. Then came reminders to play, with puns and a tune of their own, and a
sliding switch between the flat board and the one on a table. And as the app was too quiet: sounds for the pieces, for everything that
can be pressed, for right and wrong, and a voice for Professor Hoot, with calls for each of his moods.
What the opponent takes is played out in one of five scenes, so that nobody misses it.
The board on the table can be tilted with two fingers or a slider, and stays that way.

Left out on purpose: PGN import, haptics beyond a light tick on each move.

## Phase 2: the coach (built)

Hints in three steps, warnings at mistakes, reviews of finished games, explanations at four levels of detail, marks on
the board, and a progress page with recurring mistakes. All offline, with Stockfish as the only source of evaluations.

Added after phase 3: Hoot has a dial with five steps. From the fourth on he talks without being asked: about openings, traps,
plans and good finds, and he teaches openings during a game. Later he came to life: an animated owl with a look for every turn,
and then with a reaction for each kind of move, for named variations and for how the game has gone, also in the laboratory.

A check of this phase against the specification, after phase 8, found gaps, which are closed now: quiet mistakes were named but not
explained; there was no list of all mistakes with what has become of each, and no exercises like them; the second step of
a hint did not show who attacks and who protects; the coach did not recognise a position from an earlier game, say anything about
the opponent's style, or notice somebody who asks at every move.

Decided along the way:

- Two-player games get no review either. The specification forbids help during such a game; keeping the engine out of
  it altogether makes that easy to guarantee.
- Language-model text is not built. It needs a decision from the owner: whether to run a backend, and with whom.
  [Section 6](ASSESSMENT.md#6-ai-coaching-architecture) keeps the design and its safeguards.

**Exit:** the tactics it names agree with labelled puzzles at the rates in section 6 of the assessment, and a test
keeps them there; two-player games contain no engine. The validator for language-model text waits for that text.

## Phase 3: the player model (built)

- Five skills and twelve habits, counted in reviewed games and compared with what is usual at the player's strength,
  measured in rated games. See [PLAYER_MODEL.md](PLAYER_MODEL.md).
- Twelve abilities, each with its own estimate from games and from new tasks. The first version had only the five skills that games
  show, although twelve had been asked for.
- Chess Twin on the Progress page: each statement opens the moves behind it.
- Practice with the player's own mistakes, repeated at growing intervals.
- A plan for the day that fits the time available, and a suggested level.
- The coach adapts its detail to the player's strength and points out mistakes that keep coming back.

Decided along the way:

- Quiet middlegame play is not judged. Measured on real games it does not tell weak players from strong ones.
- The daily plan and practice moved here from phases 6 and 7, because the specification puts them in this phase.
- Confidence, intentions and opponents fitted to a weakness came with the phases that made them possible.

**Exit:** simulated players with planted weaknesses are diagnosed correctly; nothing is claimed below the minimum
sample; deleting derived data and recomputing gives the same result. All three are tests.

## Phase 4: academy (built)

- 90 lessons in 9 courses, from first moves to advanced play and traps, as text files, not code.
- Lessons that are played on the board: look, try, spot the mistake, find it in a new position, answer a question.
- Every lesson has all that was asked for: explanation, moves to watch, a guided exercise, one to do alone, a common mistake,
  a question, and something new for every revision.
- 6,549 positions from the Lichess puzzle database. Where no collection has any, tasks are made up by the rules: names of
  squares, written moves, stalemate, castling, and the first moves of a game.
- Lessons come back at growing intervals. Mastery is decided by results over time, not by finishing a page.
- Examinations, which also let experienced players skip what they know. The academy shows which have been passed.
- What to learn next follows from the player's own games, and is part of the plan for the day.

**Exit:** every position and answer in the content is checked by the rules and Stockfish in the build: done, in
`AcademyTest`. A chess teacher has reviewed the curriculum: **still open**. The tests prove that the moves are right, not
that they are explained well.

## Phase 5: opponents with character (built)

- Twelve playing styles at every level, built from preferences among real engine candidates, each with its own openings.
- A game with a chosen opening, for either side.
- Challenges through all styles, with the one that punishes the player's weakness put forward.
- Playing against your Twin. At first this was a level of Stockfish with some of the player's habits. Since December 2026 the Twin learns
  from the player's own moves, plays at their strength, and opens only once it knows enough.
- A course on 24 traps, and the lesson on a trap offered to whoever has just fallen for it.
- Ambushes: training games from 359 positions in which the natural move goes wrong, for 14 themes, and from the 24 traps. This was
  missing until a check against the specification. The page for a new game shows which styles have been beaten.

**Exit:** styles differ measurably (trades, king attacks, threats) and strength stays within its band: measured, see section 5
of the assessment. That people can tell the styles apart is not tested.

## Phase 6: training (built)

- 6,549 puzzles by theme, at the player's own strength.
- Seven questions to ask before a move; predicting the other side's answer; how sure are you? Four of the seven were missing at
  first: candidate moves, how an exchange ends, weak squares, and the piece that does nothing.
- Five trainings in the head, and any game blindfold. Setting up a position from words came later than the others.
- The laboratory: what if, any position, Stockfish on request, saved variations. Asking about a position in one step and moves side by
  side with Stockfish's came later.
- Openings: search, explanations, own results, a repertoire learned by heart, any line against the computer. Playing them with
  Hoot, with every good answer and every counter, came later.
- 16 endgames against Stockfish, 15 famous games to guess along with.
- PGN from files, the clipboard and other apps; the decisions of a game once more.

The puzzles have one solution each in the Lichess database, from which they were taken as they are; they have not been
checked again. Backup and restore moved to phase 7, where the journal joins what has to be kept.

**Exit:** every move asked for in endgames and famous games is confirmed by the engine; a game or a tree of variations that is
written and read again is the same. Both are tests.

## Phase 7: development (built)

- One file with everything, to be kept or moved to another device.
- Looking back at weeks and months; a year in four charts; what is solved alone and what has stayed.
- How sure you were, and how often you were right.
- A journal with positions, quoted in reviews; what you keep writing about, found by its words.
- Plans for the week and the month that change with what is remembered; advice with its numbers.
- Ratings from elsewhere, typed in by hand and never mixed with the app's own estimate.
- The player's character, the kinds of positions that suit them, habits that are gone, and how often a warning is heeded.
- What most mistakes of a kind have in common, with positions and a game about it, and a famous game for what is behind.

A plan stated during a game is quoted in the review but not judged. Judging it would take understanding free text, which is
left to the optional language model.

**Exit:** every progress statement shows the numbers it comes from, and those about mistakes open the moves; a test reads the
source code to make sure that only the updater goes online and that it knows neither games nor journal. What the player's own devices
tell each other stays in private networks.

## Bengali (paused)

Built for 0.9.0, then put aside by the owner. It waits in [`paused/bengali`](../paused/bengali/README.md), which says how to bring it back.

Added later: a backup can be added to what is there instead of replacing it, and devices with the same username share everything in a
private network, each confirmed once (see [ASSESSMENT.md](ASSESSMENT.md)). Games on a real board are written down and named, and
positions are saved with a name.

## Phase 8: devices (built, but not yet tried on any)

- A pen or a mouse held over a piece shows its moves; the pen's button or the right mouse button draws arrows and rings.
- Games dragged between windows, sizes for desktop windows, a list of keys for Android's own help.
- Buttons and cards show where the keyboard is. Tests play a game with the keyboard alone, and look for names and headings on
  every page.
- A profile of the code that is needed first, and benchmarks for start-up, frames and memory.
- Long searches end early when battery saver is on or the device is hot.
- Later: a choice when to save battery, and less to draw and nothing to calculate while nobody looks.

**Exit:** measured budgets for start-up, frame time and battery are met on the target devices. **This is open.** It takes devices,
and people who use TalkBack and Switch Access. [DEVICES.md](DEVICES.md) has the budgets, the commands and a list of things to try.
