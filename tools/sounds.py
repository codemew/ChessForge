#!/usr/bin/env python3
"""Composes every sound of the app: those of ui/sound/src/main/res/raw, and the tune of the reminders in feature/remind.

They are ChessForge's own, so they need no licence. Everything is computed, without anything to install; the only noise in it
comes from a generator with a fixed start, so the same program always gives the same files.

    tools/sounds.py            writes all of them
    tools/sounds.py move tap   writes only these
"""
import math
import pathlib
import random
import struct
import sys
import wave

RATE = 32_000
ROOT = pathlib.Path(__file__).parent.parent

G4, A4, B4, C5, D5, DIS5, E5, F5, G5, A5, B5 = 392.00, 440.00, 493.88, 523.25, 587.33, 622.25, 659.26, 698.46, 783.99, 880.00, 987.77
C6, D6, E6, G6, C7 = 1046.50, 1174.66, 1318.51, 1567.98, 2093.00


class Take:
    """A recording that instruments are added to."""

    def __init__(self, seconds):
        self.sound = [0.0] * int(RATE * seconds)
        self.chance = random.Random(64)

    def add(self, start, seconds, wave_at):
        first = int(start * RATE)
        for i in range(min(int(seconds * RATE), len(self.sound) - first)):
            self.sound[first + i] += wave_at(i / RATE)

    def wood(self, start, pitch, strength):
        """A bar of a marimba: a soft tone, and a bright knock that is gone at once."""

        def at(t):
            attack = min(t / 0.003, 1)
            tone = math.sin(2 * math.pi * pitch * t) * math.exp(-t / 0.16)
            knock = 0.28 * math.sin(2 * math.pi * pitch * 3.93 * t) * math.exp(-t / 0.035)
            return strength * attack * (tone + knock)

        self.add(start, 0.9, at)

    def bell(self, start, pitch, strength, ring=0.28):
        """A bar of a glockenspiel, struck softly."""

        def at(t):
            attack = min(t / 0.002, 1)
            tone = math.sin(2 * math.pi * pitch * t) * math.exp(-t / ring)
            over = 0.22 * math.sin(2 * math.pi * pitch * 2.756 * t) * math.exp(-t / (ring * 0.3))
            return strength * attack * (tone + over)

        self.add(start, ring * 6, at)

    def knock(self, start, pitch, strength, felt=0.0):
        """A chess piece on a wooden board. The more felt there is under it, the duller it sounds."""
        parts = [(1.0, 1.0, 0.040), (1.83, 0.7, 0.024), (2.71, 0.5, 0.015), (4.30, 0.34, 0.008), (6.90, 0.2, 0.005)]
        dull = 0.0

        def at(t):
            nonlocal dull
            attack = min(t / (0.0006 + 0.003 * felt), 1)
            body = sum(share * (1 - felt) ** i * math.sin(2 * math.pi * pitch * ratio * t) * math.exp(-t / decay) for i, (ratio, share, decay) in enumerate(parts))
            dull += (0.75 - 0.6 * felt) * (self.chance.uniform(-1, 1) - dull)
            return strength * attack * (body + 0.7 * dull * math.exp(-t / 0.0035))

        self.add(start, 0.26, at)

    def pop(self, start, pitch, to, strength, seconds=0.07):
        """A bubble: a note that slides from one pitch to another and is gone."""
        phase = 0.0

        def at(t):
            nonlocal phase
            phase += 2 * math.pi * pitch * (to / pitch) ** min(t / seconds, 1) / RATE
            return strength * math.sin(math.pi / 2 * min(t / 0.004, 1)) ** 2 * math.exp(-t / (seconds * 0.45)) * (math.sin(phase) + 0.12 * math.sin(2 * phase))

        self.add(start, seconds * 3.2, at)

    def swish(self, start, seconds, pitch, to, strength, grain=0.0):
        """Air, paper or chalk: noise around a pitch that moves. With grain it scratches."""
        low = band = 0.0
        rough = 1.0

        def at(t):
            nonlocal low, band, rough
            share = t / seconds
            f = 2 * math.sin(math.pi * min(pitch * (to / pitch) ** share, RATE / 7) / RATE)
            low += f * band
            band += f * (self.chance.uniform(-1, 1) - low - 0.55 * band)
            if grain and int(t * RATE) % 90 == 0:
                rough += 0.6 * (1 - grain * self.chance.random() * 1.4 - rough)
            return strength * band * math.sin(math.pi * min(share, 1)) ** 1.5 * max(rough, 0)

        self.add(start, seconds, at)

    def hoot(self, start, seconds, pitch, strength, rise=0.0):
        """An owl, or an ocarina: slides into the note, trembles a little when it is held, and lets it fall at the end, or [rise]s as if asking."""
        phase = 0.0
        last = 0.0

        def at(t):
            nonlocal phase, last
            rest = seconds - t
            cents = -90 * math.exp(-t / 0.035) + 9 * math.sin(2 * math.pi * 5.6 * t) * min(max(t - 0.15, 0) / 0.2, 1) - 70 * max(1 - rest / 0.12, 0) ** 2
            if rise:
                cents += rise * (t / seconds) ** 2
            phase += 2 * math.pi * pitch * 2 ** (cents / 1200) * (t - last)
            last = t
            loud = min(t / 0.035, 1) * min(rest / 0.11, 1)
            return strength * math.sin(math.pi / 2 * loud) ** 2 * (math.sin(phase) + 0.10 * math.sin(2 * phase) + 0.05 * math.sin(3 * phase))

        self.add(start, seconds, at)

    def room(self):
        """A small wooden room: a few echoes, each quieter and duller than the one before."""
        for delay, share in ((0.031, 0.18), (0.053, 0.13), (0.089, 0.09), (0.137, 0.06)):
            step = int(delay * RATE)
            dull = 0.0
            dry = self.sound[:]
            for i in range(step, len(self.sound)):
                dull += 0.35 * (dry[i - step] - dull)
                self.sound[i] += share * dull

    def save(self, path, loudness, fade):
        """The loudest moment of it is [loudness], 1 being all there is. The last [fade] seconds die away."""
        peak = max(abs(value) for value in self.sound)
        end = int(fade * RATE)
        data = bytearray()
        for i, value in enumerate(self.sound):
            data += struct.pack("<h", round(value / peak * loudness * min((len(self.sound) - 1 - i) / end, 1) * 32_767))
        path.parent.mkdir(parents=True, exist_ok=True)
        with wave.open(str(path), "wb") as file:
            file.setnchannels(1)
            file.setsampwidth(2)
            file.setframerate(RATE)
            file.writeframes(bytes(data))


SOUNDS = {}


def sound(seconds, loudness, room=False):
    """What follows is one sound of ui/sound, so long and at most so loud. In a [room], it echoes a little."""

    def keep(compose):
        SOUNDS[compose.__name__] = (seconds, loudness, room, compose)
        return compose

    return keep


# --- What is touched: short, soft and far quieter than the pieces.

@sound(0.07, 0.18)
def tap(take):
    take.knock(0, 1250, 1, felt=0.25)


@sound(0.12, 0.22)
def tab(take):
    take.pop(0, 500, 690, 1, 0.045)


@sound(0.10, 0.20)
def choose(take):
    take.pop(0, 720, 1090, 1, 0.032)


@sound(0.40, 0.15)
def go(take):
    take.wood(0, G5, 0.7)
    take.wood(0.055, C6, 1)


@sound(0.17, 0.19)
def back(take):
    take.pop(0, 760, 450, 1, 0.060)


@sound(0.20, 0.16)
def page(take):
    """A leaf is turned."""
    take.swish(0, 0.15, 700, 2300, 1)
    take.knock(0.125, 1100, 0.45, felt=0.5)


@sound(0.12, 0.17)
def on(take):
    take.knock(0, 980, 0.7, felt=0.2)
    take.knock(0.045, 1560, 1, felt=0.1)


@sound(0.12, 0.17)
def off(take):
    take.knock(0, 1560, 0.8, felt=0.1)
    take.knock(0.045, 980, 1, felt=0.2)


@sound(0.30, 0.24)
def remove(take):
    """A sheet of paper is crumpled and dropped."""
    take.swish(0, 0.10, 3600, 2200, 1, grain=1)
    take.swish(0.07, 0.14, 2800, 1200, 0.8, grain=1)
    take.knock(0.215, 520, 0.8, felt=0.5)


@sound(0.13, 0.12)
def mark(take):
    """Chalk on a slate."""
    take.knock(0, 1900, 0.5, felt=0.3)
    take.swish(0.004, 0.11, 3000, 3600, 1, grain=0.8)


# --- The pieces. Wood on wood; what matters more is harder.

@sound(0.09, 0.17)
def lift(take):
    take.knock(0, 860, 1, felt=0.55)


@sound(0.20, 0.78)
def move(take):
    take.knock(0, 640, 1, felt=0.12)


@sound(0.20, 0.76)
def answer(take):
    """The other side moves: the same wood, a little deeper."""
    take.knock(0, 505, 1, felt=0.22)


@sound(0.24, 0.80)
def capture(take):
    """One piece strikes another, which is put down beside the board."""
    take.knock(0, 930, 1)
    take.knock(0.014, 610, 0.8)
    take.knock(0.105, 460, 0.42, felt=0.35)


@sound(0.32, 0.78)
def castle(take):
    take.knock(0, 640, 1, felt=0.12)
    take.knock(0.125, 520, 0.95, felt=0.12)


@sound(1.00, 0.56, room=True)
def promote(take):
    take.knock(0, 640, 1.2, felt=0.12)
    for i, pitch in enumerate((C6, E6, G6, C7)):
        take.bell(0.07 + 0.06 * i, pitch, 0.42 + 0.06 * i, ring=0.16)


@sound(0.60, 0.70, room=True)
def check(take):
    take.knock(0, 640, 1.2, felt=0.05)
    take.bell(0.045, A5, 0.50, ring=0.09)
    take.bell(0.135, D6, 0.62, ring=0.13)


@sound(0.95, 0.80, room=True)
def mate(take):
    """The last move, and the king falls over and rolls to a stop."""
    take.knock(0, 640, 1, felt=0.05)
    for start, pitch, strength in ((0.30, 430, 0.95), (0.42, 520, 0.42), (0.50, 480, 0.28), (0.555, 540, 0.19), (0.595, 500, 0.12), (0.625, 550, 0.08)):
        take.knock(start, pitch, strength, felt=0.15)


@sound(0.20, 0.34)
def impossible(take):
    """There is no such move: a dull bump, and another."""
    take.pop(0, 540, 430, 1, 0.045)
    take.pop(0.075, 470, 370, 0.9, 0.050)


@sound(0.26, 0.42)
def undo(take):
    """A piece slides back over the wood."""
    take.swish(0, 0.15, 2100, 800, 0.8, grain=0.3)
    take.knock(0.135, 560, 0.9, felt=0.35)


@sound(0.36, 0.46)
def setup(take):
    """Pieces are put on the board, one after the other."""
    for start, pitch, strength in ((0, 600, 0.7), (0.065, 690, 0.55), (0.118, 540, 0.85), (0.185, 640, 1)):
        take.knock(start, pitch, strength, felt=0.3)


# --- The game.

@sound(0.95, 0.32, room=True)
def start(take):
    for i, pitch in enumerate((C5, E5, G5)):
        take.wood(0.10 * i, pitch, 0.6 + 0.1 * i)
    take.wood(0.36, G5, 0.62)
    take.wood(0.36, C6, 0.5)


@sound(2.10, 0.46, room=True)
def won(take):
    for start_at, pitch, strength in ((0, G4, 0.6), (0.12, C5, 0.65), (0.24, E5, 0.7), (0.36, G5, 0.9), (0.60, E5, 0.6), (0.72, G5, 0.7), (0.86, C6, 1), (0.86, E5, 0.5)):
        take.wood(start_at, pitch, strength)
    for i, pitch in enumerate((C6, E6, G6, C7)):
        take.bell(0.98 + 0.075 * i, pitch, 0.30, ring=0.24)


@sound(1.50, 0.36, room=True)
def lost(take):
    """Calm, and not the end of the world: it comes to rest on a warm chord."""
    for start_at, pitch, strength in ((0, E5, 0.8), (0.22, D5, 0.75), (0.46, C5, 0.6), (0.46, G4, 0.6)):
        take.wood(start_at, pitch, strength)


@sound(1.30, 0.36, room=True)
def drawn(take):
    """Two voices meet halfway and go back: neither has got anywhere."""
    for start_at, pitch, strength in ((0, C5, 0.6), (0, G5, 0.6), (0.22, D5, 0.6), (0.22, F5, 0.6), (0.44, C5, 0.7), (0.44, G5, 0.6)):
        take.wood(start_at, pitch, strength)


@sound(0.45, 0.24)
def hurry(take):
    """The clock is running out."""
    take.bell(0, B5, 1, ring=0.05)
    take.bell(0.13, B5, 1, ring=0.07)


@sound(0.06, 0.20)
def tick(take):
    take.knock(0, 1750, 1, felt=0.15)


# --- Learning. Bells for what went well, wood for what did not. Nothing here scolds.

@sound(0.85, 0.25, room=True)
def right(take):
    take.bell(0, G5, 0.8, ring=0.11)
    take.bell(0.085, C6, 1, ring=0.17)


@sound(0.75, 0.27, room=True)
def wrong(take):
    """Not yet."""
    take.wood(0, D5, 0.9)
    take.wood(0.14, B4, 0.8)


@sound(0.42, 0.17)
def careful(take):
    """Hm?"""
    take.hoot(0, 0.32, A4 * 1.12, 1, rise=260)


@sound(0.75, 0.30, room=True)
def trap(take):
    """On tiptoe."""
    for i, pitch in enumerate((E5, DIS5, D5)):
        take.knock(0.13 * i, pitch, 0.8, felt=0.45)
        take.pop(0.13 * i, pitch, pitch, 0.5, 0.05)
    take.hoot(0.40, 0.17, B4, 0.62)


@sound(1.15, 0.28, room=True)
def learned(take):
    for i, pitch in enumerate((C6, E6, G6)):
        take.bell(0.075 * i, pitch, 0.7 + 0.12 * i, ring=0.19)


@sound(1.90, 0.38, room=True)
def finished(take):
    for start_at, pitch, strength in ((0, C5, 0.6), (0.13, E5, 0.65), (0.26, D5, 0.6), (0.39, G5, 0.85), (0.39, B4, 0.4)):
        take.wood(start_at, pitch, strength)
    take.wood(0.68, C5, 0.6)
    take.wood(0.68, E5, 0.6)
    take.bell(0.68, C6, 0.55, ring=0.30)


@sound(0.95, 0.16, room=True)
def hint(take):
    """A light goes on."""
    take.bell(0, E6, 1, ring=0.20)
    take.bell(0.035, E6 * 1.5, 0.35, ring=0.16)


# --- Professor Hoot.

@sound(0.80, 0.24, room=True)
def laugh(take):
    for i, pitch in enumerate((E5, D5, C5)):
        take.hoot(0.17 * i, 0.15, pitch, 1 - 0.12 * i)


def reminder():
    """Four quick wooden notes run up like a hopping knight, and the owl answers: hoo, hooo. No louder than a voice in the room."""
    take = Take(1.9)
    take.wood(0.00, G4, 0.55)
    take.wood(0.12, C5, 0.62)
    take.wood(0.24, E5, 0.70)
    take.wood(0.36, G5, 0.85)
    take.hoot(0.66, 0.20, E5, 0.60)
    take.hoot(0.92, 0.58, C5, 0.66)
    take.room()
    take.save(ROOT / "feature/remind/src/main/res/raw/hoot_tune.wav", 0.5, 0.12)


def main(wanted):
    unknown = [name for name in wanted if name not in SOUNDS and name != "reminder"]
    if unknown:
        sys.exit(f"There is no sound called {', '.join(unknown)}. There are: reminder, {', '.join(SOUNDS)}")
    total = 0
    for name, (seconds, loudness, has_room, compose) in SOUNDS.items():
        if wanted and name not in wanted:
            continue
        take = Take(seconds)
        compose(take)
        if has_room:
            take.room()
        path = ROOT / f"ui/sound/src/main/res/raw/sound_{name}.wav"
        take.save(path, loudness, min(0.12, seconds * 0.3))
        total += path.stat().st_size
    if not wanted or "reminder" in wanted:
        reminder()
    print(f"{len(wanted) or len(SOUNDS) + 1} written; those of ui/sound have {total // 1024} KB")


if __name__ == "__main__":
    main(sys.argv[1:])
