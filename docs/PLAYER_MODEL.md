# The player model

What the Chess Twin counts, what it compares the counts with, and how far it can be trusted. The code is
[`core/player`](../core/player/src/main/kotlin/com/chessforge/player); it is plain Kotlin and knows nothing of
Android.

## The idea

A review gives Stockfish's evaluation of every position. From that, `readGame` notes **occasions**: moments that ask
something of the player, decided by the position alone. On each occasion the thing happens or it does not. "12 of 60"
means nothing by itself, so every count is compared with what is **usual at the player's own strength**. Something is
only said when the difference is unlikely to be chance.

Nothing is stored that cannot be worked out again. The same games always give the same model.

## What is counted

"Open" means the player's chance to win is between 10% and 90%, so that a mistake still costs something. A slip gives
away 5% or more, a mistake 10% or more. Forced moves are never counted, nor are moves made after a hint. A mistake
that the coach stopped and the player took back still counts.

| Skill | Occasion | Goes wrong when |
|---|---|---|
| Overall | Every open position | the move is a mistake |
| Opening | Open positions in the opening | the move is a slip |
| Tactics | There is something to win and only one move wins it; not a plain recapture | the move is a mistake |
| Meeting threats | Something is already attacked, and nothing better is to be had | the move is a slip that loses material or gets mated |
| Foresight | Nothing is attacked | the same |
| Endgame | Open positions in the endgame | the move is a slip |

| Habit | What it looks at |
|---|---|
| Early queen | The queen comes out in the first eight moves with three or more minor pieces at home, unless she takes back |
| King in the centre | No castling in twelve moves |
| Edge pawns | a- and h-pawn moves in quiet opening positions |
| King's shield | Moving a pawn in front of the castled king while the enemy queen is on the board |
| Trades | Taking or declining an even trade |
| Hasty checks | Checks that are slips |
| Wins that slip | A winning position that turns into a worse one |
| Mistake after mistake | A mistake on the move after a mistake |
| Quick mistakes | Mistakes after less than five seconds, once the opening is over |

**Left out after measuring:** quality of play in quiet middlegames. It goes wrong equally often at 800 and at 2200, so
it says nothing about anybody. Planning, visualising and memory for patterns are not judged at all: games alone do not
show them reliably, and the app says so.

## What is usual

Measured in 546 rated games of ten minutes and more from the Lichess database of November 2026 (CC0), between players
within 100 points of each other, spread evenly from 600 to 2400. Every position was evaluated by Stockfish 19 with
60,000 nodes. A logistic curve over the rating was fitted to each measure. How often it goes wrong:

| Rating | 700 | 1100 | 1500 | 1900 | 2300 | Occasions |
|---|---|---|---|---|---|---|
| Overall | 28% | 22% | 16% | 12% | 9% | 26,285 |
| Opening | 40% | 29% | 20% | 13% | 9% | 10,197 |
| Tactics | 47% | 43% | 40% | 36% | 33% | 1,386 |
| Meeting threats | 32% | 24% | 18% | 13% | 9% | 8,148 |
| Foresight | 16% | 12% | 9% | 7% | 5% | 16,628 |
| Endgame | 36% | 31% | 26% | 22% | 18% | 5,609 |
| Early queen | 23% | 18% | 14% | 10% | 8% | 1,092 |
| King in the centre | 65% | 54% | 44% | 34% | 25% | 964 |
| Edge pawns | 4% | 5% | 5% | 6% | 7% | 7,244 |
| King's shield | 7% | 7% | 7% | 7% | 7% | 2,770 |
| Trades taken | 33% | 31% | 28% | 26% | 24% | 3,238 |
| Hasty checks | 6% | 4% | 4% | 3% | 2% | 10,989 |
| Wins that slip | 73% | 63% | 52% | 42% | 31% | 753 |
| Mistake after mistake | 42% | 35% | 30% | 24% | 20% | 3,814 |
| Quick mistakes | 27% | 21% | 16% | 12% | 9% | 5,007 |

"Occasions" is what the curve rests on. Counts of single players vary more than chance explains, because people differ
and mistakes come in groups; each curve carries a factor for that, and every range and threshold is widened by it.

The app reviews with 300,000 nodes, not 60,000. 31 of the games were evaluated both ways to see whether that matters:
mistakes came to 13.9% and 14.0% of open positions. The largest differences were in meeting threats (14.7% and 17.7%
of about 455 occasions) and tactics (36% and 29% of 65), which is within chance for so few games.

## From counts to statements

- **Strength** is a range, not a number: which ratings explain the counts, starting from a vague guess (1300 ± 450).
  It is put into words (beginner, developing, intermediate, advanced, expert) once it covers no more than two of them.
- **Strongest and weakest skill:** 2.5 standard deviations from what is usual at the player's overall strength.
- **Habits:** 3 standard deviations, and at least one and a half times the usual odds. More is asked because more
  things are looked at.
- **Better or worse:** the last 10 games against the 30 before them, 2.5 standard deviations.
- **Recurring mistakes:** the causes the review names, in at least three games, ordered by what they cost.
- **Silence:** nothing before 30 moves of the player's own; nothing about a skill before 20 occasions; nothing about a
  habit that shows once a game before 10 games. Only the last 40 games count.

## Does it hold up?

**On games it had not seen.** The curves were fitted to half of the games. From the other half, players of similar
strength were put together, twenty games at a time, as if they were one person. Such a person is ordinary by
construction: their rating should be found, and nothing about them should stand out. 400 of them:

| | |
|---|---|
| Typical miss of the overall rating | 150 points |
| True rating within the stated range | 76% |
| The same, by single skills | 73% to 80% |
| A strength or weakness that is not there | 4% |
| A habit that is not there | 2% |
| A trend in a skill that is not there | 5% |

The ranges are meant to hold in 80% of cases, so they are slightly too narrow. Real people differ from an average of
twenty, and strong habits of one person are not in this test.

**On invented players** with known weaknesses (`PlayerModelTest`): a planted weakness in the opening, in defence or in
foresight is found in at least 80% of cases after 30 games, and another skill is blamed in at most 5%. Planted habits
are found in at least 80% after 40 games. An ordinary player is told about a habit or a weakness that is not there in
at most 10%.

## What to keep in mind

- **Strength against Stockfish's levels is not strength against people.** The curves come from people playing equals.
  Someone who mostly plays a much weaker level meets easier positions and will look stronger. The app says "about as
  often as people rated …", which is what was measured, and does not call it a rating.
- **Tactics and endgames say little about strength.** Harder positions come with stronger opponents, so the curves are
  nearly flat. Their ranges stay wide for a long time.
- **Below 600 and above 2400** there was too little data. The scale ends at 400 and 2600.
- Nobody has yet compared the Twin's statements with a chess teacher's opinion of the same player.

## Repeating the measurement

Rated games come from [database.lichess.org](https://database.lichess.org/#standard_games); the first 80 MB of a month
are enough.

```
python3 -I core/player/sample_games.py lichess_db_standard_rated_2026-11.pgn.zst sample.txt 150
shuf sample.txt > games.txt
./gradlew :core:player:baseline -Pstep=review -Pgames=$PWD/games.txt -Previews=$PWD/games.rev
./gradlew :core:player:baseline -Pstep=report -Previews=$PWD/games.rev
./gradlew :core:player:baseline -Pstep=check -Previews=$PWD/games.rev
```

The first Gradle step took 3 seconds a game on three cores and can be stopped and started again. The second prints the
values for `Baseline.kt`, the third the table above. Whoever changes what `readGame` counts has to raise
`READING_VERSION`, so that stored games are read again, and repeat the last two steps.
