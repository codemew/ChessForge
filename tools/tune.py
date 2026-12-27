#!/usr/bin/env python3
"""Composes the tune of the reminders and writes it to feature/remind/src/main/res/raw/hoot_tune.wav.

Four quick wooden notes run up like a hopping knight, and an owl answers: hoo, hooo. It is ChessForge's own, so it needs no licence.
Everything is computed, without chance or anything to install, so the same program always gives the same file.
"""
import math
import pathlib
import struct
import wave

RATE = 32_000
LENGTH = 1.9
OUT = pathlib.Path(__file__).parent.parent / "feature/remind/src/main/res/raw/hoot_tune.wav"
G4, C5, E5, G5 = 392.00, 523.25, 659.26, 783.99

sound = [0.0] * int(RATE * LENGTH)


def add(start, seconds, wave_at):
    first = int(start * RATE)
    for i in range(min(int(seconds * RATE), len(sound) - first)):
        sound[first + i] += wave_at(i / RATE)


def wood(start, pitch, strength):
    """A bar of a marimba: a soft tone, and a bright knock that is gone at once."""

    def at(t):
        attack = min(t / 0.003, 1)
        tone = math.sin(2 * math.pi * pitch * t) * math.exp(-t / 0.16)
        knock = 0.28 * math.sin(2 * math.pi * pitch * 3.93 * t) * math.exp(-t / 0.035)
        return strength * attack * (tone + knock)

    add(start, 0.9, at)


def hoot(start, seconds, pitch, strength):
    """An owl, or an ocarina: slides into the note, trembles a little when it is held, and lets it fall at the end."""
    phase = 0.0
    last = 0.0

    def at(t):
        nonlocal phase, last
        rest = seconds - t
        cents = -90 * math.exp(-t / 0.035) + 9 * math.sin(2 * math.pi * 5.6 * t) * min(max(t - 0.15, 0) / 0.2, 1) - 70 * max(1 - rest / 0.12, 0) ** 2
        phase += 2 * math.pi * pitch * 2 ** (cents / 1200) * (t - last)
        last = t
        loud = min(t / 0.035, 1) * min(rest / 0.11, 1)
        return strength * math.sin(math.pi / 2 * loud) ** 2 * (math.sin(phase) + 0.10 * math.sin(2 * phase) + 0.05 * math.sin(3 * phase))

    add(start, seconds, at)


wood(0.00, G4, 0.55)
wood(0.12, C5, 0.62)
wood(0.24, E5, 0.70)
wood(0.36, G5, 0.85)
hoot(0.66, 0.20, E5, 0.60)
hoot(0.92, 0.58, C5, 0.66)

# A small wooden room: a few echoes, each quieter and duller than the one before.
for delay, share in ((0.031, 0.18), (0.053, 0.13), (0.089, 0.09), (0.137, 0.06)):
    step = int(delay * RATE)
    dull = 0.0
    dry = sound[:]
    for i in range(step, len(sound)):
        dull += 0.35 * (dry[i - step] - dull)
        sound[i] += share * dull

# No louder than a voice in the room, and silent at both ends.
peak = max(abs(value) for value in sound)
fade = int(0.12 * RATE)
data = bytearray()
for i, value in enumerate(sound):
    end = min((len(sound) - 1 - i) / fade, 1)
    data += struct.pack("<h", round(value / peak * 0.5 * end * 32_767))

OUT.parent.mkdir(parents=True, exist_ok=True)
with wave.open(str(OUT), "wb") as file:
    file.setnchannels(1)
    file.setsampwidth(2)
    file.setframerate(RATE)
    file.writeframes(bytes(data))
print(f"{OUT.name}: {LENGTH} s, {OUT.stat().st_size // 1024} KB")
