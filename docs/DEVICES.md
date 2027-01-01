# On real devices

Everything that can be tested without a device is tested in the build. This page is for the rest: what to try with a phone, a
foldable, a tablet and a pen in your hands, and which numbers to expect. **None of it has been done yet.** The app has run on an
emulator without hardware acceleration, whose numbers say nothing about a phone.

## Numbers

Connect a device with Android 9 or later and developer options switched on, then:

```
./gradlew :benchmark:connectedBenchmarkReleaseAndroidTest
```

It installs the shrunk app, starts it ten times with and ten times without the profile, plays six moves five times, and
writes the results to `benchmark/build/outputs`. The budgets are targets, not results:

| What | Budget | Where it comes from |
|---|---|---|
| Cold start until the first page is there, `timeToInitialDisplayMs`, median | 700 ms on a current flagship, 1,500 ms on a tablet with a slow processor | `Benchmarks.startWithProfile` |
| Frames that come too late while playing, `frameOverrunMs`, 95th percentile | below 0 | `Benchmarks.framesWhilePlaying` |
| Memory of the app without the engine | 250 MB | the same |
| Memory of Stockfish | 170 MB, and 0 when the app is not on the screen | `adb shell dumpsys meminfo` |
| Battery for an hour of play against the computer, screen excluded | 3% of 5,000 mAh | `adb shell dumpsys batterystats --reset`, an hour of play unplugged, then `adb bugreport` |

`startWithoutProfile` shows what the profile is worth. On the emulator it was worth nothing that could be told from chance. After larger changes write a new one:

```
./gradlew :app:generateReleaseBaselineProfile
```

**Professor Hoot** moves all the time he can be seen, about 12 pictures a second while he only watches. With animations switched off in the
system settings he keeps still and costs nothing: 0 of 2,000 ticks of processor time in 20 seconds on the emulator. With them on
he took a large part of an emulated core there, which without acceleration says nothing about a phone. **This has to be measured on one**:
compare the battery for an hour with animations on and off.

## Things to try

**Foldables** (Galaxy Z Fold and the like)

- [ ] Start a game folded, open the device in the middle of a move: same game, same move, board on the left.
- [ ] Half-open it like a laptop: board on the upper half, controls on the lower half, nothing in the fold.
- [ ] Half-open it like a book: board on one side only.
- [ ] Close it while the computer is thinking, and open it a minute later.

**Sounds**

- [ ] Listen to all four voices of Professor Hoot in the settings: every word can be understood, and he begins within a second.
- [ ] Read a lesson with him, and go on in the middle of a sentence: he stops without a crack and says the new card.
- [ ] Play a game on "lively": he is company and not a nuisance. If he is, say where.
- [ ] Play a game at your usual volume: the pieces lead, the buttons are quiet, and nothing is shrill or late.
- [ ] Capture, castle, give check: each can be told from the others with closed eyes.
- [ ] Set the phone to vibrate, then to silent: nothing is heard, and the settings say why.
- [ ] Play music while you play chess: it goes on, and is not turned down.
- [ ] Let a clock run down to nothing: one warning, and ten ticks.
- [ ] Play a whole game with the coach on "lively", and go through a lesson: Hoot is good company and not a nuisance, and his voice fits
  his face. Then turn his voice off in the settings: everything else can still be heard.
- [ ] With TalkBack on he is silent.

**Captures**

- [ ] Make a mistake, choose "Play on" and look up from the button: there is time to see which piece is being taken.
- [ ] Try all five ways in the settings, on both boards: they run smoothly, and the sounds fit.
- [ ] Touch the board in the middle of one: it is your move at once.

**Angle of the 3D board**

- [ ] Tilt the board with two fingers, slowly and quickly: it follows without jerking, and the pieces do not visibly jump between their pictures.
- [ ] Hold the tablet with a thumb on the board and play with the other hand: the board does not tilt by itself.
- [ ] Play some moves at the lowest angle: the squares at the far edge can still be hit.
- [ ] Look at the shadows in bright daylight and in the dark: pieces stand on the board, and no square looks chosen or dirty because of them.
- [ ] Play with each of the eleven sets of pieces, on a board of the same material and also in the sun: you see at a glance what stands where, and
  which side it belongs to. Look twice at clear glass.
- [ ] Tilt the board with pieces of glass on it: it is no slower than with the others.

**Reminders**

- [ ] Turn on "Every day" in the settings and stay away for a day: one pun, the owl's tune, no buzzing.
- [ ] With the phone on silent, and with "do not disturb": no sound.
- [ ] "Hear the tune" is as loud as other notifications.

**Pens** (S Pen and the like)

- [ ] Hold the pen over a piece: the squares it can go to appear, and go when the pen leaves.
- [ ] Tap and drag pieces with the tip.
- [ ] Hold the pen's button and draw an arrow, then a ring. Draw the arrow again: it is gone. Tap the board: everything is gone.
- [ ] If the button opens the system's own menu instead, note the device and its settings here.

**Tablets and desktop windows**

- [ ] Resize the window from the smallest to the largest: the board is always whole.
- [ ] Two apps side by side: drag a PGN file or a game's text onto ChessForge, and a game from the list "Games" out of it.
- [ ] Mouse: hover, drag, right button for arrows. Keyboard: a whole game without touching anything; Meta and / lists the keys.

**TalkBack and Switch Access**, best with people who use them every day

- [ ] Find and play a move. Is it quick enough to enjoy a game?
- [ ] Is what the coach says read out at the right moment, and not over the opponent's move?
- [ ] Set the largest font and display size in Android's settings: everything can still be read and reached.

**Battery and heat**

- [ ] Review ten games in a row. Is the device warm? Does it slow down?
- [ ] An hour against the computer with "Always save" and one with "Never save": compare the two in Android's battery page.
- [ ] Switch on battery saver: "What if?" stops thinking after a few seconds.
- [ ] Openings with Hoot, "Every opening": how long until he moves for the first time? Everything behind a move is counted then.
- [ ] Set up a position and ask Stockfish: how long until the first answer, and can the two small boards be read?

**Updates**

- [ ] Open the app after a release has been published: it asks, "Install now" installs, and the games are still there.
- [ ] Say "Later" and put the app away: on Android 12 or later it is installed after ten minutes without being asked once that has been allowed.
