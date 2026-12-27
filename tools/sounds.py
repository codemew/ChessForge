#!/usr/bin/env python3
"""Composes every sound of the app: those of ui/sound/src/main/res/raw, Professor Hoot's calls among them, and the tune of the reminders
in feature/remind.

They are ChessForge's own, so they need no licence. Everything is computed, without anything to install; the only noise in it
comes from a generator with a fixed start, so the same program always gives the same files.

    tools/sounds.py            writes all of them
    tools/sounds.py move tap   writes only these; a mood stands for all of its calls
"""
import math
import pathlib
import random
import struct
import sys
import wave

RATE = 32_000

# There is hardly anything above 4,000 Hz in Hoot's voice, so half of that does, and he has a lot to say.
VOICE_RATE = 16_000
ROOT = pathlib.Path(__file__).parent.parent

G4, A4, B4, C5, D5, DIS5, E5, F5, G5, A5, B5 = 392.00, 440.00, 493.88, 523.25, 587.33, 622.25, 659.26, 698.46, 783.99, 880.00, 987.77
C6, D6, E6, G6, C7 = 1046.50, 1174.66, 1318.51, 1567.98, 2093.00


class Take:
    """A recording that instruments are added to."""

    def __init__(self, seconds, rate=RATE):
        self.rate = rate
        self.sound = [0.0] * int(rate * seconds)
        self.chance = random.Random(64)

    def add(self, start, seconds, wave_at):
        first = int(start * self.rate)
        for i in range(min(int(seconds * self.rate), len(self.sound) - first)):
            self.sound[first + i] += wave_at(i / self.rate)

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

    def hoo(self, start, seconds, begin, middle=None, end=None, loud=1.0, air=0.05, shake=0.0):
        """
        One syllable of Hoot's. Its pitch passes through three points, in semitones above his usual one. With [air] it becomes a breath,
        and with [shake] it trembles.
        """
        middle = begin if middle is None else middle
        end = middle if end is None else end
        bend = 2 * middle - (begin + end) / 2
        attack, release = min(0.035, seconds * 0.35), min(0.10, seconds * 0.45)
        phase = 0.0
        low = band = 0.0

        def at(t):
            nonlocal phase, low, band
            u = t / seconds
            tone = (1 - u) ** 2 * begin + 2 * u * (1 - u) * bend + u * u * end
            tone += -1.6 * math.exp(-t / 0.018) + 0.12 * math.sin(2 * math.pi * 5.6 * t) * min(max(t - 0.18, 0) / 0.2, 1) + shake * math.sin(2 * math.pi * 8.5 * t)
            pitch = VOICE * 2 ** (tone / 12)
            phase += 2 * math.pi * pitch / self.rate
            f = 2 * math.sin(math.pi * min(pitch * 1.9, self.rate / 7) / self.rate)
            low += f * band
            band += f * (self.chance.uniform(-1, 1) - low - 0.6 * band)
            swell = math.sin(math.pi / 2 * max(min(t / attack, (seconds - t) / release, 1), 0)) ** 2
            bright = 0.10 + 0.08 * max(tone, 0) / 12
            voice = math.sin(phase) + bright * math.sin(2 * phase) + 0.5 * bright * math.sin(3 * phase)
            return loud * swell * ((1 - air) * voice + 1.5 * air * band)

        self.add(start, seconds, at)

    def level(self, loudness):
        """Brings the loudest tenth of a second to [loudness], so that a sigh is not louder than a cheer only because it is longer."""
        span = self.rate // 10
        power = most = 0.0
        for i, value in enumerate(self.sound):
            power += value * value - (self.sound[i - span] ** 2 if i >= span else 0)
            most = max(most, power)
        return loudness * max(abs(value) for value in self.sound) / math.sqrt(most / span)

    def room(self):
        """A small wooden room: a few echoes, each quieter and duller than the one before."""
        for delay, share in ((0.031, 0.18), (0.053, 0.13), (0.089, 0.09), (0.137, 0.06)):
            step = int(delay * self.rate)
            dull = 0.0
            dry = self.sound[:]
            for i in range(step, len(self.sound)):
                dull += 0.35 * (dry[i - step] - dull)
                self.sound[i] += share * dull

    def save(self, path, loudness, fade):
        """The loudest moment of it is [loudness], 1 being all there is. The last [fade] seconds die away."""
        peak = max(abs(value) for value in self.sound)
        end = int(fade * self.rate)
        data = bytearray()
        for i, value in enumerate(self.sound):
            data += struct.pack("<h", round(value / peak * loudness * min((len(self.sound) - 1 - i) / end, 1) * 32_767))
        path.parent.mkdir(parents=True, exist_ok=True)
        with wave.open(str(path), "wb") as file:
            file.setnchannels(1)
            file.setsampwidth(2)
            file.setframerate(self.rate)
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


@sound(0.80, 0.20, room=True)
def careful(take):
    """A question that is left open."""
    take.wood(0, C5, 0.8)
    take.wood(0.15, F5, 0.9)


@sound(0.65, 0.30, room=True)
def trap(take):
    """On tiptoe."""
    for i, pitch in enumerate((E5, DIS5, D5)):
        take.knock(0.13 * i, pitch, 0.8, felt=0.45)
        take.pop(0.13 * i, pitch, pitch, 0.5, 0.05)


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


# --- Professor Hoot. Every mood has several calls, each a few syllables: when it begins, how long it takes, its pitch at the
# beginning, in the middle and at the end in semitones, and if need be how loud it is, how breathy, and how much it trembles.

VOICE = 500.0


def row(start, step, seconds, *pitches):
    """Quick syllables at an even pace."""
    return [(start + i * step, seconds, pitch) for i, pitch in enumerate(pitches)]


CALLS = {
    # mood: (loudness, calls)
    "waving": (0.095, [  # Hello!
        [(0, 0.16, 4, 4, 3), (0.21, 0.44, 0, 2, 0)],
        [(0, 0.14, 0), (0.18, 0.46, 5, 6, 2)],
        [(0, 0.12, 0), (0.15, 0.12, 0), (0.32, 0.50, 4, 5, 0)],
        [(0, 0.30, 7, 7, 6), (0.36, 0.40, 4, 4, 2)],
        [(0, 0.10, 2), (0.12, 0.10, 4), (0.26, 0.22, 7, 7, 6), (0.52, 0.34, 4, 4, 2)],
    ]),
    "curious": (0.085, [  # Hm?
        [(0, 0.32, 0, 1, 6)],
        [(0, 0.11, 0, 0, -1), (0.16, 0.30, 1, 2, 8)],
        [(0, 0.40, -2, -1, 5)],
        [(0, 0.10, 3, 3, 2), (0.13, 0.10, 1, 1, 0), (0.27, 0.32, 2, 3, 9)],
        [(0, 0.44, 5, 0, 6)],
        [(0, 0.20, -1, 0, 2), (0.27, 0.26, 2, 3, 7)],
    ]),
    "thinking": (0.090, [  # Hmmm.
        [(0, 0.55, -4, -4, -3)],
        [(0, 0.22, -3, -3, -4), (0.30, 0.50, -4, -5, -3)],
        [(0, 0.75, -5, -3, -5)],
        [(0, 0.40, -3, -4, -4), (0.52, 0.34, -4, -4, -1)],
    ]),
    "pointing": (0.095, [  # There!
        [(0, 0.12, 0), (0.17, 0.26, 5, 6, 5)],
        [(0, 0.10, 2), (0.13, 0.10, 2), (0.28, 0.28, 7, 8, 6)],
        [(0, 0.16, -2, -1, -2), (0.22, 0.30, 3, 5, 4)],
        [(0, 0.30, 2, 7, 7), (0.36, 0.14, 7, 7, 6)],
        [(0, 0.10, 4), (0.15, 0.10, 0), (0.29, 0.30, 7, 7, 5)],
    ]),
    "pleased": (0.090, [  # Mm-hoo.
        [(0, 0.14, 2, 3, 2), (0.19, 0.30, 5, 6, 4)],
        [(0, 0.34, 0, 4, 2)],
        [(0, 0.12, 4), (0.16, 0.12, 2), (0.32, 0.30, 5, 5, 4)],
        [(0, 0.18, 0, 1, 1), (0.22, 0.38, 4, 5, 2)],
        [(0, 0.12, 0), (0.15, 0.12, 2), (0.30, 0.34, 4, 5, 4)],
        [(0, 0.24, 5, 5, 4), (0.30, 0.30, 5, 7, 5)],
    ]),
    "delighted": (0.090, [  # Oh, hoo-hoo!
        [(0, 0.11, 2), (0.14, 0.11, 5), (0.28, 0.36, 9, 10, 9)],
        [(0, 0.10, 7, 8, 7), (0.14, 0.10, 7, 8, 7), (0.30, 0.40, 9, 12, 10)],
        [(0, 0.44, 0, 9, 11)],
        row(0, 0.070, 0.066, 7, 10, 7, 10, 7, 10) + [(0.44, 0.34, 12, 12, 10)],
        [(0, 0.26, 4, 9, 8), (0.32, 0.11, 7), (0.46, 0.34, 11, 12, 9)],
    ]),
    "proud": (0.100, [  # Hoooo.
        [(0, 0.16, 0), (0.20, 0.62, 5, 5, 4)],
        [(0, 0.75, -2, 3, 0)],
        [(0, 0.14, 0), (0.17, 0.14, 0), (0.36, 0.58, 7, 7, 5)],
        [(0, 0.30, 0, 2, 2), (0.36, 0.56, 4, 5, 2)],
    ]),
    "laughing": (0.095, [
        [(0, 0.13, 7, 7, 5), (0.16, 0.13, 5, 5, 3), (0.32, 0.13, 3, 3, 1), (0.48, 0.20, 1, 1, -2)],
        [(0, 0.10, 4, 5, 4), (0.12, 0.10, 4, 5, 4), (0.24, 0.10, 4, 5, 4), (0.40, 0.10, 7, 7, 5), (0.52, 0.22, 5, 5, 2)],
        [(0, 0.26, -1, 4, 2), (0.32, 0.11, 7, 7, 5), (0.45, 0.11, 5, 5, 4), (0.58, 0.11, 4, 4, 2), (0.71, 0.18, 2, 2, -1)],
        row(0, 0.088, 0.075, 9, 8, 9, 7, 8, 6) + [(0.54, 0.16, 4, 4, 1)],
        [(0, 0.12, 0, 1, 0), (0.15, 0.12, 0, 1, 0), (0.38, 0.12, 3, 4, 3), (0.53, 0.12, 3, 4, 3), (0.76, 0.24, 7, 6, 2)],
        row(0, 0.105, 0.085, 2, 4, 2, 4) + [(0.46, 0.30, 7, 5, -1)],
    ]),
    "alert": (0.092, [  # Hoo! Hoo!
        [(0, 0.12, 8, 9, 9), (0.18, 0.13, 8, 9, 9)],
        [(0, 0.10, 5), (0.13, 0.22, 10, 11, 10)],
        [(0, 0.09, 9), (0.12, 0.09, 9), (0.24, 0.17, 9, 10, 9)],
        [(0, 0.20, 5, 10, 10), (0.27, 0.12, 10)],
    ]),
    "sneaky": (0.105, [  # On the tips of his claws.
        row(0, 0.15, 0.085, -2, -3, -4) + [(0.45, 0.26, -5, -4, -5)],
        row(0, 0.14, 0.085, -4, -3, -4) + [(0.46, 0.34, -1, -2, -5)],
        [(0, 0.30, -5, -2, -5), (0.38, 0.09, -2), (0.51, 0.22, -4, -4, -5)],
        row(0, 0.13, 0.080, -5, -5, -2) + [(0.44, 0.30, -4, 0, -3)],
    ]),
    "worried": (0.085, [  # Oh dear.
        [(0, 0.50, 3, 2, -2, 0.9, 0.10, 0.45)],
        [(0, 0.16, 2, 2, 1), (0.22, 0.42, 3, 2, -1, 0.9, 0.10, 0.45)],
        [(0, 0.60, 0, 3, -3, 0.9, 0.10, 0.35)],
        [(0, 0.14, 4, 4, 3), (0.18, 0.14, 3, 3, 2), (0.38, 0.38, 1, 1, -2, 0.9, 0.10, 0.40)],
        [(0, 0.24, 1, 2, 4), (0.30, 0.44, 3, 1, -2, 0.9, 0.12, 0.40)],
    ]),
    "wincing": (0.095, [  # Ooh!
        [(0, 0.26, 8, 5, 1)],
        [(0, 0.12, 6, 7, 7), (0.14, 0.28, 5, 3, 0)],
        [(0, 0.34, 3, 9, 1)],
        [(0, 0.09, 9), (0.11, 0.30, 7, 4, 0, 0.9, 0.15)],
        [(0, 0.20, 6, 8, 4), (0.27, 0.24, 3, 2, -1, 0.8, 0.12)],
    ]),
    "shocked": (0.088, [  # A breath, and then: hoo?!
        [(0, 0.20, 4, 8, 12, 0.6, 0.9), (0.22, 0.24, 10, 12, 13)],
        [(0, 0.10, 3), (0.14, 0.42, 7, 14, 12)],
        [(0, 0.18, 0, 6, 12), (0.25, 0.17, 12, 12, 11)],
        [(0, 0.26, 12, 13, 6), (0.35, 0.13, 9, 9, 8)],
        [(0, 0.16, 5, 9, 12, 0.5, 0.9), (0.18, 0.10, 12), (0.31, 0.26, 13, 12, 7)],
    ]),
    "sad": (0.080, [
        [(0, 0.80, 2, 0, -5, 0.8, 0.15)],
        [(0, 0.36, 1, 1, 0), (0.42, 0.60, -1, -2, -5, 0.8, 0.15)],
        [(0, 0.24, 3, 2, 2), (0.30, 0.24, 1, 0, 0), (0.60, 0.56, -2, -3, -5, 0.75, 0.20)],
        [(0, 0.44, -1, 3, 1, 0.85, 0.10), (0.52, 0.56, 0, -3, -5, 0.8, 0.18)],
    ]),
    "comforting": (0.085, [  # There, there.
        [(0, 0.34, 0, 2, 0, 0.9, 0.10), (0.42, 0.50, -3, -1, -3, 0.8, 0.10)],
        [(0, 0.20, -1, 0, -1), (0.26, 0.20, -1, 0, -1), (0.54, 0.56, 2, 1, -3, 0.85, 0.08)],
        [(0, 0.70, -3, 1, -3, 0.9, 0.10)],
        [(0, 0.30, 2, 2, 1), (0.36, 0.30, 0, 0, -1), (0.74, 0.46, -3, -2, -3, 0.85, 0.08)],
        [(0, 0.26, -3, -1, 0), (0.32, 0.54, 2, 2, -1, 0.85, 0.08)],
    ]),
    "celebrating": (0.094, [
        [(0, 0.11, 0), (0.13, 0.11, 4), (0.26, 0.11, 7), (0.39, 0.16, 12), (0.60, 0.11, 7), (0.73, 0.46, 12, 13, 12)],
        [(0, 0.10, 7), (0.12, 0.10, 7), (0.24, 0.10, 7), (0.38, 0.44, 12, 14, 12), (0.90, 0.12, 9), (1.04, 0.32, 12, 12, 11)],
        [(0, 0.36, -2, 6, 12), (0.44, 0.38, 0, 8, 14), (0.90, 0.30, 12, 12, 9)],
        row(0, 0.066, 0.062, 0, 4, 2, 5, 4, 7, 5, 9, 7, 11) + [(0.68, 0.48, 12, 13, 12)],
        [(0, 0.14, 5), (0.17, 0.14, 9), (0.34, 0.26, 12, 12, 11), (0.66, 0.14, 9), (0.83, 0.42, 14, 14, 12)],
    ]),
    "skeptical": (0.090, [  # Really?
        [(0, 0.48, 2, -3, 3)],
        [(0, 0.14, -3), (0.24, 0.40, 0, -2, 3)],
        [(0, 0.56, -4, -5, 1)],
        [(0, 0.22, 1, 1, 0), (0.36, 0.34, -3, -4, 0)],
        [(0, 0.34, 3, 1, -3), (0.42, 0.26, -3, -2, 2)],
    ]),
    "breathless": (0.040, [
        [(0, 0.34, 2, 5, 9, 1, 0.80)],
        [(0, 0.26, 0, 4, 8, 1, 0.80), (0.42, 0.11, 8, 8, 8, 0.7, 0.25)],
        [(0, 0.14, 5, 6, 7, 0.8, 0.60), (0.22, 0.14, 6, 7, 8, 0.8, 0.60), (0.44, 0.26, 7, 8, 10, 1, 0.75)],
    ]),
    "relieved": (0.072, [  # Phew.
        [(0, 0.62, 9, 3, -3, 1, 0.45)],
        [(0, 0.22, 4, 6, 6, 0.7, 0.45), (0.28, 0.60, 5, 1, -4, 1, 0.45)],
        [(0, 0.50, 8, 2, -2, 1, 0.45), (0.62, 0.28, 0, 1, 0, 0.8)],
        [(0, 0.56, 6, 4, -4, 1, 0.40), (0.66, 0.11, 2), (0.80, 0.22, 4, 4, 2)],
    ]),
    "gleeful": (0.088, [  # He-he-he.
        row(0, 0.084, 0.072, 2, 4, 3, 5, 4, 7) + [(0.52, 0.24, 9, 10, 9)],
        [(0, 0.08, 5), (0.10, 0.08, 5), (0.22, 0.08, 7), (0.32, 0.08, 7), (0.44, 0.28, 10, 11, 9)],
        [(0, 0.30, -2, -1, 4), (0.36, 0.08, 7), (0.46, 0.08, 6), (0.56, 0.08, 7), (0.66, 0.18, 9, 9, 8)],
        row(0, 0.080, 0.070, 9, 7, 5, 4) + [(0.36, 0.34, 2, 5, 9)],
        row(0, 0.110, 0.080, -2, 0, -2, 0, 3) + [(0.57, 0.26, 7, 8, 7)],
    ]),
    "yawning": (0.075, [
        [(0, 1.50, -2, 8, -5, 1, 0.30)],
        [(0, 0.50, -1, 5, 6, 0.7, 0.55), (0.48, 1.20, 7, 4, -6, 1, 0.25)],
        [(0, 1.10, 0, 9, 1, 1, 0.35), (1.22, 0.30, -3, -3, -5, 0.6, 0.15)],
    ]),
    "asleep": (0.040, [
        [(0, 0.90, -7, -5, -6, 1, 0.45, 0.8), (1.10, 0.70, 3, 0, -4, 0.5, 0.75)],
        [(0, 0.80, -6, -7, -5, 1, 0.50, 0.9), (1.00, 0.34, 4, 5, 5, 0.4, 0.70), (1.36, 0.50, 2, -2, -5, 0.5, 0.70)],
    ]),
}


def murmur(number, count):
    """
    What it sounds like when he explains something: no words, but the melody of a sentence, with [count] syllables. They come in
    groups like words do, every group stresses one, and the whole falls towards the end, or rises when he asks something.
    """
    chance = random.Random(1000 * count + number)
    call = []
    start = 0.0
    left = count
    while left > 0:
        group = min(chance.choice((1, 2, 2, 3, 3, 4)), left)
        if left - group == 1:
            group = left if left <= 4 else group - 1 or 1
        stressed = chance.randrange(group)
        for i in range(group):
            done = (count - left + i) / max(count - 1, 1)
            pitch = 3.5 - 4.5 * done + chance.uniform(-1.3, 1.3) + (3.2 if i == stressed else 0)
            seconds = chance.uniform(0.070, 0.095) + (0.035 if i == stressed else 0)
            call.append([start, seconds, pitch, pitch + chance.uniform(0, 1.5), pitch - chance.uniform(0, 1.5), 1.0 if i == stressed else 0.8])
            start += seconds + chance.uniform(0.012, 0.028)
        left -= group
        start += chance.uniform(0.045, 0.085)
    last = call[-1]
    last[1] = 0.20
    last[2:5] = (last[2], last[2] + 1, last[2] + 5) if number % 4 == 3 else (last[2] + 1, last[2], -4)
    return [tuple(syllable) for syllable in call]


# As long as his beak moves, which depends on how much there is to say.
for name, count in (("saying", 4), ("telling", 9), ("explaining", 15)):
    CALLS[name] = (0.070, [murmur(number, count) for number in range(5)])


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
    unknown = [name for name in wanted if name not in SOUNDS and name not in CALLS and name != "reminder"]
    if unknown:
        sys.exit(f"There is no sound called {', '.join(unknown)}. There are: reminder, {', '.join(SOUNDS)}, {', '.join(CALLS)}")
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
    spoken = 0
    for name, (loudness, calls) in CALLS.items():
        if wanted and name not in wanted:
            continue
        for number, syllables in enumerate(calls, 1):
            take = Take(max(syllable[0] + syllable[1] for syllable in syllables) + 0.16, VOICE_RATE)
            for syllable in syllables:
                take.hoo(*syllable)
            take.room()
            path = ROOT / f"ui/sound/src/main/res/raw/hoot_{name}_{number}.wav"
            take.save(path, take.level(loudness), 0.08)
            spoken += path.stat().st_size
    if not wanted or "reminder" in wanted:
        reminder()
    print(f"ui/sound: {total // 1024} KB of sounds and {spoken // 1024} KB of calls, {sum(len(calls) for _, calls in CALLS.values())} in all")


if __name__ == "__main__":
    main(sys.argv[1:])
