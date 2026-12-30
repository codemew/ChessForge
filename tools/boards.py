#!/usr/bin/env python3
"""Makes the surfaces of the boards that are of wood, stone, metal or glass.

    pip install numpy scipy pillow
    tools/boards.py [granite,gold]

Each picture holds 32 light squares above 32 dark ones, all cut from different places, and below them a strip for the frame. The colours
are those of the board in BoardPalette, around which wood and stone vary a little. Everything is computed, so it is ChessForge's own work,
and the same every time.
"""
import os
import sys
import zlib

import numpy as np
from PIL import Image
from scipy import ndimage
from scipy.spatial import cKDTree

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'ui/board/src/main/res/drawable-nodpi')
CELL = 160
COLUMNS, ROWS = 8, 4

def linear(color):
    color = np.asarray(color, float)
    return np.where(color <= 0.04045, color / 12.92, ((color + 0.055) / 1.055) ** 2.4)

def encoded(color):
    return np.where(color <= 0.0031308, color * 12.92, 1.055 * np.maximum(color, 1e-9) ** (1 / 2.4) - 0.055)

def rgb(text):
    return linear([int(text[at:at + 2], 16) / 255 for at in (0, 2, 4)])

def clouds(random, shape, size, octaves=4, rough=0.5):
    """Soft noise around 0 with a spread of 1. size is that of the largest clouds in pixels, (down, across)."""
    whole, weight = np.zeros(shape), 1.0
    for octave in range(octaves):
        sigma = [max(s / 2 ** octave / 2.5, 0.01) for s in size]
        layer = ndimage.gaussian_filter(random.standard_normal(shape), sigma, mode='wrap')
        whole += layer / layer.std() * weight
        weight *= rough
    return whole / whole.std()

def steps(value, low, high):
    share = np.clip((value - low) / (high - low), 0, 1)
    return share * share * (3 - 2 * share)

def coordinates(shape):
    return np.mgrid[0:shape[0], 0:shape[1]].astype(float)

# Each of these gives the brightness of every pixel of a slab for that of its colour, around 1.

def wood(random, shape, strength):
    """Boards are sawn along the tree, so the rings are long lines that bend a little."""
    down, _ = coordinates(shape)
    bend = clouds(random, shape, (160, 700), 2) * 26
    rings = np.sin((down + bend) * 2 * np.pi / 27 + clouds(random, shape, (30, 400), 2) * 0.8)
    fibres = clouds(random, shape, (2.2, 90), 2)
    pores = steps(clouds(random, shape, (1.6, 34), 1), 1.5, 2.6)
    return 1 + strength * (0.075 * rings + 0.05 * fibres + 0.06 * clouds(random, shape, (110, 500), 2) - 0.12 * pores)

def marble(random, shape, strength):
    """A vein is where bent noise passes its middle."""
    value = clouds(random, shape, (190, 260), 6, 0.55)
    thick = steps(clouds(random, shape, (120, 120), 2), -0.4, 1.6)
    veins = 1 - steps(np.abs(value), 0.0, 0.03 + 0.13 * thick)
    fine = 1 - steps(np.abs(clouds(random, shape, (110, 150), 6, 0.55)), 0.0, 0.05)
    return 1 + strength * (0.06 * clouds(random, shape, (120, 160), 4) - 0.4 * veins * (0.35 + 0.65 * thick) - 0.2 * fine)

def granite(random, shape, strength):
    """Grains of two sizes, each with a shade of its own."""
    points = coordinates(shape).reshape(2, -1).T
    whole = np.zeros(shape)
    for size, weight in ((6.5, 1.0), (3.2, 0.55)):
        seeds = random.uniform(-size, np.array(shape) + size, (int((shape[0] + 2 * size) * (shape[1] + 2 * size) / size ** 2), 2))
        shade = random.standard_normal(len(seeds))
        shade = np.where(shade > 1.0, 0.9, np.where(shade < -1.05, -1.5, shade * 0.22))
        whole += weight * shade[cKDTree(seeds).query(points)[1]].reshape(shape)
    return 1 + strength * 0.24 * ndimage.gaussian_filter(whole, 0.5)

def jade(random, shape, strength):
    milk = clouds(random, shape, (80, 130), 4, 0.6)
    veins = 1 - steps(np.abs(clouds(random, shape, (110, 170), 4)), 0.0, 0.16)
    return 1 + strength * (0.08 * milk + 0.16 * veins)

def brushed(random, shape, strength, upright):
    """Metal brushed in one direction shines across it, and somewhere else on each square."""
    down, across = coordinates(shape)
    # Fine lines only: with coarse ones gold would look like oak.
    size = (110, 0.6) if upright else (0.6, 110)
    lines = clouds(random, shape, size, 1)
    along = (across / shape[1] if upright else down / shape[0]) + (down / shape[0] if upright else across / shape[1]) * 0.18 - random.uniform(0.35, 0.85)
    glare = 0.3 * np.exp(-(along / 0.34) ** 2) + 0.2 * np.exp(-(along / 0.09) ** 2)
    value = 1 + strength * (0.014 * lines + glare)
    return value / value.mean()

def polished(random, shape, strength, _):
    """Nothing but a mirrored window, slanted, and at another place on each square."""
    down, across = coordinates(shape)
    place = (across + down * 0.6) / shape[1] - random.uniform(0.35, 1.2)
    band = steps(place, -0.2, -0.12) - steps(place, 0.06, 0.1) + 0.6 * (steps(place, 0.16, 0.2) - steps(place, 0.24, 0.28))
    value = 1 + strength * (0.13 * band + 0.02 * clouds(random, shape, (120, 160), 2))
    return value / value.mean()

def frosted(random, shape, strength):
    return 1 + strength * (0.05 * clouds(random, shape, (1.6, 1.6), 1) + 0.05 * clouds(random, shape, (90, 120), 3))

# Light squares, dark ones and the frame as in BoardPalette, then what they are made of.
BOARDS = {
    'boxwood': ('F1E1C1', 'B7875B', 'E6CD9D', wood, 1.0, 1.35),
    'walnut': ('E3CBA6', '8F6246', 'CAAB89', wood, 1.1, 1.6),
    'rosewood': ('EDD7C9', 'A9685A', 'D9B6A8', wood, 1.0, 1.7),
    'marble': ('EFEDE9', 'A3A09B', 'D8D6D2', marble, 0.9, -1.0),
    'granite': ('DAD8D4', '84827F', 'B2B0AC', granite, 0.75, 1.0),
    'jade': ('DCEBDD', '6A9F82', '8FB89E', jade, 0.7, 1.1),
    'porcelain': ('F3F5F9', '6F8FC6', 'E4E9F2', polished, 0.45, 1.3),
    'silver': ('E1E4E8', '8E959F', 'C3C8CE', brushed, 0.8, 1.5),
    'gold': ('F8E19A', 'C39330', 'E2B94C', brushed, 1.0, 1.5),
    'glass': ('DDF0EE', '74A8AC', 'BFE0DD', polished, 0.8, 1.6),
    'frost': ('E8F0F6', '8FA9C4', 'CFDDE9', frosted, 0.8, 1.3),
}

def surface(kind):
    light, dark, frame, make, *strengths = BOARDS[kind]
    random = np.random.default_rng(zlib.crc32(kind.encode()))

    def colored(value, color):
        # The whole must have the colour it is said to have.
        value = np.clip(value / value.mean(), 0.45, 1.7)[..., None]
        base = rgb(color)
        # Brighter means nearer to white, not beyond it.
        return np.where(value > 1, 1 - (1 - base) * np.exp(-(value - 1) * base / (1 - base + 0.02)), base * value)

    def cut(slab):
        """The squares of a slab in another order, so that no line runs on from one square into the next."""
        cells = [slab[row * CELL:(row + 1) * CELL, column * CELL:(column + 1) * CELL] for row in range(ROWS) for column in range(COLUMNS)]
        cells = [cells[at] for at in random.permutation(len(cells))]
        return np.vstack([np.hstack(cells[row * COLUMNS:(row + 1) * COLUMNS]) for row in range(ROWS)])

    halves = []
    for color, strength, upright in ((light, strengths[0], False), (dark, strengths[1], True)):
        if make in (brushed, polished):
            one = lambda: make(random, (CELL, CELL), strength, upright)
            value = np.vstack([np.hstack([one() for _ in range(COLUMNS)]) for _ in range(ROWS)])
        else:
            value = cut(make(random, (CELL * ROWS, CELL * COLUMNS), strength))
        halves.append(colored(value, color))
    strip = (CELL * ROWS, CELL * COLUMNS)
    border = make(random, strip, strengths[1] * 0.6, False) if make in (brushed, polished) else make(random, strip, strengths[1] * 0.7)
    sheet = np.vstack(halves + [colored(border[:CELL], frame)])
    return Image.fromarray((encoded(sheet).clip(0, 1) * 255).round().astype('uint8'))

if __name__ == '__main__':
    for kind in BOARDS if len(sys.argv) < 2 else sys.argv[1].split(','):
        surface(kind).save(os.path.join(OUT, f'board_{kind}.webp'), quality=80, method=6)
