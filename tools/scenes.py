#!/usr/bin/env python3
"""Renders boards as they look in photos, to teach the app how to read a position from one: other boards, other sets, other light each time.

    pip install bpy numpy scipy pillow
    tools/scenes.py build/scenes 0 2000        renders scenes 0 to 1999 that are missing there; each number always gives the same scene

Beside each picture NUMBER.jpg stands NUMBER.json with the pieces and where the corners of the board are. The pieces are those of
tools/pieces.py with their shapes changed at random, so this is ChessForge's own work too. tools/reader.py learns from it.
"""
import importlib.util
import json
import math
import os
import random
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont
from scipy import ndimage

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location('pieces', os.path.join(HERE, 'pieces.py'))
P = importlib.util.module_from_spec(spec)
spec.loader.exec_module(P)

KINDS = 'PNBRQK'
NAMES = dict(zip(KINDS, ('pawn', 'knight', 'bishop', 'rook', 'queen', 'king')))
FONTS = [os.path.join(d, f) for d, _, fs in os.walk('/usr/share/fonts') for f in fs if f.endswith('.ttf') and 'Emoji' not in f]

# --- Sets of pieces ---

# Another horse: upright, with a long neck that grows out of the foot, as in the plastic sets of clubs.
UPRIGHT = [
    (0.2, 0.25), (0.235, 0.36), (0.25, 0.5), (0.25, 0.65), (0.225, 0.82), (0.185, 0.97), (0.13, 1.08), (0.075, 1.14),
    (0.06, 1.2), (0.03, 1.235), (0.005, 1.16), (-0.04, 1.12), (-0.1, 1.075), (-0.15, 1.0), (-0.2, 0.9), (-0.255, 0.79),
    (-0.27, 0.72), (-0.24, 0.675), (-0.19, 0.68), (-0.15, 0.72), (-0.1, 0.77), (-0.045, 0.79), (-0.03, 0.74), (-0.06, 0.64),
    (-0.11, 0.53), (-0.17, 0.42), (-0.2, 0.33), (-0.2, 0.25),
]
STOUT = [
    (0.26, 0.27), (0.28, 0.45), (0.28, 0.62), (0.25, 0.8), (0.19, 0.93), (0.1, 1.0), (0.06, 1.07), (0.02, 1.02),
    (-0.05, 1.0), (-0.13, 0.95), (-0.21, 0.86), (-0.29, 0.75), (-0.34, 0.66), (-0.33, 0.58), (-0.27, 0.55), (-0.2, 0.58),
    (-0.13, 0.63), (-0.08, 0.61), (-0.09, 0.53), (-0.15, 0.44), (-0.2, 0.36), (-0.22, 0.27),
]


def wavy(rng, size, knots=6):
    """A smooth random curve over [0, 1], between -size and size."""
    values = [rng.uniform(-size, size) for _ in range(knots)]
    return lambda t: float(np.interp(t, np.linspace(0, 1, knots), values))


def reshaped(profile, rng, height, width, size):
    top = max(p[1] for p in profile)
    swell, stretch = wavy(rng, size), wavy(rng, size * 0.5)
    out = []
    for p in profile:
        t = p[1] / top
        out.append((p[0] * width * (1 + swell(t)), p[1] * height * (1 + stretch(t) * t * (1 - t) * 2), *p[2:]))
    for a in range(1, len(out)):
        if out[a][1] < out[a - 1][1] and profile[a][1] >= profile[a - 1][1]:
            out[a] = (out[a][0], out[a - 1][1] + 0.001, *out[a][2:])
    return out


def frozen(objects, name):
    """One plain mesh out of everything a piece is made of."""
    bpy = P.bpy
    graph = bpy.context.evaluated_depsgraph_get()
    import bmesh
    whole = bmesh.new()
    for obj in objects:
        mesh = bpy.data.meshes.new_from_object(obj.evaluated_get(graph))
        mesh.transform(obj.matrix_world)
        whole.from_mesh(mesh)
        bpy.data.meshes.remove(mesh)
    mesh = bpy.data.meshes.new(name)
    whole.to_mesh(mesh)
    whole.free()
    for polygon in mesh.polygons:
        polygon.use_smooth = True
    try:
        mesh.set_sharp_from_angle(angle=math.radians(40))
    except AttributeError:
        pass
    for obj in list(bpy.data.objects):
        bpy.data.objects.remove(obj, do_unlink=True)
    return mesh


def make_set(seed):
    """Six meshes of one style. Real sets differ in how tall, wide and ornate they are, and in the horse above all."""
    bpy = P.bpy
    rng = random.Random(seed)
    original, head = dict(P.PROFILES), list(P.HEAD)
    height, width, size = rng.uniform(0.88, 1.2), rng.uniform(0.86, 1.12), rng.choice((0.03, 0.08, 0.14))
    foot = {}
    for kind, name in NAMES.items():
        if name != 'knight':
            P.PROFILES[name] = reshaped(original[name], rng, height * rng.uniform(0.94, 1.06), width * rng.uniform(0.94, 1.06), size)
    outline = rng.choice((head, head, UPRIGHT, UPRIGHT, UPRIGHT, STOUT))
    bend, sway = rng.uniform(-0.1, 0.1), rng.uniform(0.88, 1.15)
    P.HEAD = [(x * sway + bend * (z - 0.3) + rng.uniform(-0.008, 0.008), z + rng.uniform(-0.008, 0.008)) for x, z in outline]
    meshes = {}
    try:
        for kind, name in NAMES.items():
            if kind == 'B' and rng.random() < 0.3:
                made = [P.lathe('bishop', P.PROFILES['bishop'])]  # without a slit
            elif kind == 'K':
                top = max(p[1] for p in P.PROFILES['king'])
                style = rng.random()
                made = [P.lathe('king', P.PROFILES['king'])]
                if style < 0.45:
                    made += [P.box((0.07, 0.06, 0.25), (0, 0, top + 0.1), 0.014), P.box((0.2, 0.054, 0.07), (0, 0, top + 0.13), 0.014)]
                elif style < 0.85:  # wide towards the ends
                    for turn in range(4):
                        bpy.ops.mesh.primitive_cone_add(vertices=4, radius1=0.075, radius2=0.018, depth=0.12, location=(0, 0, 0))
                        arm = bpy.context.object
                        arm.scale = (1, 0.5, 1)
                        a = turn * math.pi / 2
                        arm.rotation_euler = (0, a + math.pi, 0)
                        arm.location = (math.sin(a) * 0.06, 0, top + 0.13 + math.cos(a) * 0.06)
                    made += [o for o in bpy.data.objects if o.name.startswith('Cone')]
                else:
                    bpy.ops.mesh.primitive_uv_sphere_add(radius=0.07, location=(0, 0, top + 0.05))
                    made.append(bpy.context.object)
            else:
                made = P.PIECES[name]()
                if kind == 'N':
                    for obj in made:
                        obj.scale = tuple(s * k for s, k in zip(obj.scale, (width, width, height)))
            bpy.context.view_layer.update()
            meshes[kind] = frozen(made, f'set{seed}{kind}')
    finally:
        P.PROFILES.clear()
        P.PROFILES.update(original)
        P.HEAD = head
    return meshes


# --- Surfaces, painted ---

def noise(rng, size, scale, octaves=4):
    gen = np.random.default_rng(rng.getrandbits(32))
    out, weight = np.zeros((size, size), np.float32), 1.0
    for k in range(octaves):
        n = max(2, int(scale * 2 ** k))
        out += weight * np.asarray(Image.fromarray(gen.random((n, n)).astype(np.float32)).resize((size, size), Image.BICUBIC))
        weight *= 0.5
    out -= out.min()
    return out / (out.max() + 1e-6)


def grain(rng, size, along=True):
    base = noise(rng, size, 3, 5)
    lines = np.mgrid[0:size, 0:size][0 if along else 1] / size
    return 0.5 + 0.5 * np.sin((lines * rng.uniform(8, 40) + base * rng.uniform(1.5, 5)) * 2 * math.pi) * rng.uniform(0.3, 1)


def hsv(h, s, v):
    import colorsys
    return np.array(colorsys.hsv_to_rgb(h % 1, min(1, max(0, s)), min(1, max(0, v))), np.float32)


PAIRS = [  # hue, saturation, value: the light and the dark squares
    ((0.17, 0.08, 0.96), (0.33, 0.75, 0.42)), ((0.14, 0.1, 0.93), (0.35, 0.55, 0.33)), ((0.13, 0.25, 0.9), (0.07, 0.6, 0.35)),
    ((0.1, 0.4, 0.82), (0.05, 0.65, 0.28)), ((0.12, 0.3, 0.87), (0.02, 0.55, 0.2)), ((0.6, 0.03, 0.95), (0.6, 0.55, 0.5)),
    ((0.0, 0.0, 0.93), (0.0, 0.0, 0.12)), ((0.15, 0.15, 0.94), (0.0, 0.75, 0.5)), ((0.0, 0.0, 0.9), (0.0, 0.0, 0.45)), ((0.09, 0.5, 0.75), (0.06, 0.7, 0.42)),
]


def board_picture(rng, border):
    """The whole top of a board. a1 is at the lower left of the picture."""
    unit = 128
    edge = int(border * unit)
    size = unit * 8 + 2 * edge
    light, dark = PAIRS[0] if rng.random() < 0.25 else rng.choice(PAIRS)
    shift = rng.gauss(0, 0.02)
    light = hsv(light[0] + shift, light[1] * rng.uniform(0.5, 1.5), light[2] * rng.uniform(0.85, 1.05))
    dark = hsv(dark[0] + rng.gauss(0, 0.02), dark[1] * rng.uniform(0.7, 1.25), dark[2] * rng.uniform(0.75, 1.3))
    rim = rng.choice((light, light, dark, dark * 0.7, np.array(hsv(rng.random(), rng.random() * 0.6, rng.random()))))
    picture = np.tile(rim, (size, size, 1)).astype(np.float32)
    rows, cols = np.mgrid[0:8 * unit, 0:8 * unit] // unit
    is_dark = (rows + cols) % 2 == 1  # the lower left one, a1, is dark
    picture[edge:edge + 8 * unit, edge:edge + 8 * unit] = np.where(is_dark[..., None], dark, light)
    if rng.random() < 0.55:
        texture = grain(rng, size, rng.random() < 0.5) * rng.uniform(0.05, 0.35)
        picture *= (1 - texture)[..., None]
    picture *= (1 - noise(rng, size, 4) * rng.uniform(0, 0.12))[..., None]
    image = Image.fromarray((np.clip(picture, 0, 1) * 255).astype(np.uint8))
    draw = ImageDraw.Draw(image)
    ink = tuple(int(255 * c) for c in (dark if rim is light else light))
    if rng.random() < 0.3:
        for k in range(9):
            at = edge + k * unit
            draw.line((edge, at, edge + 8 * unit, at), ink, 2)
            draw.line((at, edge, at, edge + 8 * unit), ink, 2)
    if edge > 20 and rng.random() < 0.7:
        inset = int(edge * rng.uniform(0.1, 0.9))
        for k in range(rng.choice((1, 1, 2))):
            d = max(1, inset - 7 * k)
            draw.rectangle((d, d, size - d, size - d), outline=ink, width=rng.choice((2, 3, 5)))
    if edge > 30 and FONTS and rng.random() < 0.65:
        font = ImageFont.truetype(rng.choice(FONTS), int(edge * rng.uniform(0.35, 0.6)))
        layer = Image.new('L', (size, size))
        for turned in range(2):
            page = Image.new('L', (size, size))
            pen = ImageDraw.Draw(page)
            for k in range(8):
                at = edge + (k + 0.5) * unit
                names = ('abcdefgh'[k], str(8 - k)) if not turned else ('hgfedcba'[k], str(k + 1))
                pen.text((at, size - edge / 2), names[0], 255, font, 'mm')
                pen.text((edge / 2, at), names[1], 255, font, 'mm')
            layer = Image.fromarray(np.maximum(np.asarray(layer), np.asarray(page.rotate(180 * turned))))
        image.paste(Image.new('RGB', (size, size), ink), mask=layer)
    return image


def ground_picture(rng, size=1024):
    kind = rng.random()
    a, b = (hsv(rng.random(), rng.random() ** 1.5, rng.uniform(0.05, 1)) for _ in range(2))
    if kind < 0.35:  # wood
        a = hsv(rng.uniform(0.03, 0.12), rng.uniform(0.3, 0.8), rng.uniform(0.15, 0.85))
        mix, b = grain(rng, size), a * rng.uniform(0.5, 0.85)
    elif kind < 0.55:  # stone or plaster
        mix, b = noise(rng, size, rng.uniform(2, 8), 6), a * rng.uniform(0.6, 1.3)
    elif kind < 0.7:  # tiles
        rows, cols = np.mgrid[0:size, 0:size]
        step = rng.choice((128, 256, 341))
        mix, b = (((rows % step) < 5) | ((cols % step) < 5)).astype(np.float32), a * 0.5
    elif kind < 0.85:  # cloth with a pattern
        mix = (noise(rng, size, rng.uniform(6, 30), 3) > rng.uniform(0.4, 0.6)).astype(np.float32)
    else:
        mix = np.zeros((size, size), np.float32)
    picture = a * (1 - mix[..., None]) + b * mix[..., None]
    return Image.fromarray((np.clip(picture, 0, 1) * 255).astype(np.uint8))


# --- Scenes ---

def positions():
    """From real games: openings, and the positions the puzzles begin with."""
    folder = os.path.join(HERE, '../core/knowledge/src/main/resources/knowledge')
    found = set()
    for d, _, files in os.walk(folder):
        for f in files:
            if f.endswith(('.tsv', '.csv', '.txt')):
                with open(os.path.join(d, f), encoding='utf-8') as lines:
                    for line in lines:
                        for field in line.rstrip('\n').split('\t'):
                            board = field.split(' ')[0]
                            if board.count('/') == 7 and 'k' in board and 'K' in board:
                                found.add(board)
    return sorted(found)


def unfolded(board):
    out = {}
    for row, rank in enumerate(board.split('/')):
        col = 0
        for c in rank:
            if c.isdigit():
                col += int(c)
            else:
                out[col, 7 - row] = c
                col += 1
    return out


def arranged(rng, known):
    kind = rng.random()
    if kind < 0.12:
        return unfolded('rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR')
    if kind < 0.6:
        return unfolded(rng.choice(known))
    squares = [(c, r) for c in range(8) for r in range(8)]
    # So that the rare pieces are seen as often as pawns, and anywhere.
    return {s: rng.choice('PNBRQKpnbrqk') for s in rng.sample(squares, rng.randint(4, 32))}


def material(name, color, rough, shine=0.5, picture=None, grainy=None):
    bpy = P.bpy
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    shader = next(n for n in m.node_tree.nodes if n.type == 'BSDF_PRINCIPLED')
    shader.inputs['Roughness'].default_value = rough
    shader.inputs['Specular IOR Level'].default_value = shine
    if picture is not None:
        image = bpy.data.images.new(name, *picture.size)
        data = np.ones((picture.size[1], picture.size[0], 4), np.float32)
        data[..., :3] = np.asarray(picture, np.float32)[::-1] / 255
        image.pixels.foreach_set(data.ravel())
        node = m.node_tree.nodes.new('ShaderNodeTexImage')
        node.image = image
        m.node_tree.links.new(node.outputs['Color'], shader.inputs['Base Color'])
    else:
        linear = [c ** 2.2 for c in color]
        shader.inputs['Base Color'].default_value = (*linear, 1)
        if grainy:
            nodes, links = m.node_tree.nodes, m.node_tree.links
            wave, ramp, where = nodes.new('ShaderNodeTexNoise'), nodes.new('ShaderNodeMixRGB'), nodes.new('ShaderNodeTexCoord')
            stretch = nodes.new('ShaderNodeMapping')
            stretch.inputs['Scale'].default_value = (9, 9, 1.2)
            links.new(where.outputs['Object'], stretch.inputs['Vector'])
            links.new(stretch.outputs['Vector'], wave.inputs['Vector'])
            links.new(wave.outputs[0], ramp.inputs['Fac'])
            ramp.inputs['Color1'].default_value = (*linear, 1)
            ramp.inputs['Color2'].default_value = (*[c * grainy for c in linear], 1)
            links.new(ramp.outputs['Color'], shader.inputs['Base Color'])
    return m


def sheet(name, half, z, picture_material):
    bpy = P.bpy
    mesh = bpy.data.meshes.new(name)
    mesh.from_pydata([(-half, -half, z), (half, -half, z), (half, half, z), (-half, half, z)], [], [(0, 1, 2, 3)])
    uv = mesh.uv_layers.new()
    for loop, at in zip(uv.data, ((0, 0), (1, 0), (1, 1), (0, 1))):
        loop.uv = at
    obj = bpy.data.objects.new(name, mesh)
    bpy.context.collection.objects.link(obj)
    mesh.materials.append(picture_material)
    return obj


def placed(mesh, paint, at, turn, scale=1.0, tilt=(0, 0)):
    bpy = P.bpy
    obj = bpy.data.objects.new('piece', mesh)
    bpy.context.collection.objects.link(obj)
    obj.location = at
    obj.rotation_euler = (*tilt, turn)
    obj.scale = (scale,) * 3
    if not mesh.materials:
        mesh.materials.append(None)
    obj.material_slots[0].link = 'OBJECT'
    obj.material_slots[0].material = paint
    return obj


def piece_paints(rng):
    rough = rng.uniform(0.12, 0.6)
    style = rng.random()
    if style < 0.5:  # plastic
        white = hsv(rng.uniform(0.1, 0.17), rng.uniform(0.02, 0.28), rng.uniform(0.78, 0.97))
        black = hsv(rng.random(), rng.uniform(0, 0.25), rng.uniform(0.02, 0.14))
        grains = None, None
    elif style < 0.92:  # wood
        white = hsv(rng.uniform(0.08, 0.13), rng.uniform(0.25, 0.6), rng.uniform(0.65, 0.95))
        black = hsv(rng.uniform(0.0, 0.07), rng.uniform(0.3, 0.8), rng.uniform(0.04, 0.34)) if rng.random() < 0.6 else hsv(0, 0, rng.uniform(0.02, 0.1))
        grains = rng.uniform(0.5, 0.9), rng.uniform(0.4, 0.9)
    else:  # something unusual, such as red against white
        white = hsv(rng.random(), rng.uniform(0, 0.3), rng.uniform(0.8, 1))
        black = hsv(rng.random(), rng.uniform(0.4, 0.9), rng.uniform(0.15, 0.45))
        grains = None, None
    return material('white', white, rough, grainy=grains[0]), material('black', black, rough * rng.uniform(0.8, 1.2), grainy=grains[1])


def build(number, sets, known, size):
    """Sets everything up, and returns what is to be seen."""
    import bpy
    from bpy_extras.object_utils import world_to_camera_view
    from mathutils import Vector
    rng = random.Random(number * 7919 + 13)
    for kind in (bpy.data.objects, bpy.data.materials, bpy.data.images, bpy.data.lights, bpy.data.cameras):
        for item in list(kind):
            kind.remove(item, do_unlink=True)
    for mesh in list(bpy.data.meshes):
        if not mesh.name.startswith('set'):
            bpy.data.meshes.remove(mesh)

    border = rng.choice((0.02, rng.uniform(0.15, 0.5), rng.uniform(0.4, 1.0)))
    half, thick = 4 + border, rng.choice((0.01, 0.02, rng.uniform(0.1, 0.5)))
    sheet('board', half, 0, material('board', None, rng.uniform(0.15, 0.85), rng.uniform(0.2, 0.6), board_picture(rng, border)))
    bpy.ops.mesh.primitive_cube_add(size=1, location=(0, 0, -thick / 2 - 0.001))
    slab = bpy.context.object
    slab.scale = (2 * half, 2 * half, thick)
    slab.data.materials.append(material('slab', hsv(rng.random(), rng.random() * 0.5, rng.random()), 0.6))
    table = rng.uniform(7, 30)
    ground = sheet('ground', table, -thick - 0.002, material('ground', None, rng.uniform(0.1, 0.9), rng.uniform(0.2, 0.6), ground_picture(rng)))
    ground.rotation_euler = (0, 0, rng.uniform(0, 6.3))
    if table < 20:
        sheet('floor', 90, -thick - rng.uniform(6, 12), material('floor', None, 0.8, 0.3, ground_picture(rng)))

    pieces = arranged(rng, known)
    meshes = sets[rng.randrange(len(sets))]
    white, black = piece_paints(rng)
    scale, careless = rng.uniform(0.88, 1.12), rng.choice((0.04, 0.08, 0.14))
    facing = rng.choice((None, 0.0, math.pi / 2))
    for (col, row), c in pieces.items():
        at = (col - 3.5 + max(-0.24, min(0.24, rng.gauss(0, careless))), row - 3.5 + max(-0.24, min(0.24, rng.gauss(0, careless))), 0)
        turn = rng.uniform(0, 6.3) if facing is None else facing + (math.pi if c.islower() else 0) + rng.gauss(0, 0.3)
        placed(meshes[c.upper()], white if c.isupper() else black, at, turn, scale)
    # What has been taken stands or lies beside the board.
    for _ in range(rng.choice((0, 0, 3, 8, 14))):
        side, along = rng.choice((-1, 1)) * (half + rng.uniform(0.5, 2)), rng.uniform(-4, 4)
        at = (side, along) if rng.random() < 0.5 else (along, side)
        lies = rng.random() < 0.3
        placed(meshes[rng.choice('PPPNBRQ')], rng.choice((white, black)), (*at, -thick + (0.3 if lies else 0)), rng.uniform(0, 6.3), scale, (math.pi / 2, 0) if lies else (0, 0))
    for _ in range(rng.randint(0, 9)):  # cups, books, sleeves, whatever there is
        reach = half * 1.5 + rng.uniform(0.3, 9)
        a, big = rng.uniform(0, 6.3), rng.uniform(0.3, 2.5)
        where = (math.cos(a) * (reach + big), math.sin(a) * (reach + big), rng.uniform(-1, big * 0.8))
        make = rng.choice((bpy.ops.mesh.primitive_cube_add, bpy.ops.mesh.primitive_cylinder_add, bpy.ops.mesh.primitive_uv_sphere_add))
        make(location=where, rotation=[rng.uniform(0, 3) for _ in range(3)])
        thing = bpy.context.object
        thing.scale = [big * rng.uniform(0.4, 1.3) for _ in range(3)]
        thing.data.materials.append(material('thing', None, rng.uniform(0.3, 0.9), 0.4, ground_picture(rng, 256)))

    scene = bpy.context.scene
    world = bpy.data.worlds.get('World') or bpy.data.worlds.new('World')
    scene.world = world
    world.use_nodes = True
    back = next(n for n in world.node_tree.nodes if n.type == 'BACKGROUND')
    warm = rng.uniform(-0.12, 0.2)
    back.inputs[0].default_value = (1 + warm, 1, 1 - warm, 1)
    back.inputs[1].default_value = rng.uniform(0.15, 0.9)
    for _ in range(rng.randint(1, 3)):
        a, up, far = rng.uniform(0, 6.3), rng.uniform(0.35, 1.5), rng.uniform(8, 20)
        kind = rng.choice(('AREA', 'AREA', 'POINT', 'SUN'))
        lamp = bpy.data.lights.new('lamp', kind)
        lamp.energy = rng.uniform(0.6, 3) if kind == 'SUN' else rng.uniform(5, 22) * far * far
        warm = rng.uniform(-0.1, 0.35)
        lamp.color = (1, 1 - warm * 0.4, 1 - warm)
        if kind == 'AREA':
            lamp.size = rng.uniform(1, 8)
        obj = bpy.data.objects.new('lamp', lamp)
        bpy.context.collection.objects.link(obj)
        obj.location = (math.cos(a) * math.cos(up) * far, math.sin(a) * math.cos(up) * far, math.sin(up) * far)
        obj.rotation_euler = (-Vector(obj.location)).to_track_quat('-Z', 'Y').to_euler()

    camera = bpy.data.cameras.new('camera')
    eye = bpy.data.objects.new('camera', camera)
    bpy.context.collection.objects.link(eye)
    scene.camera = eye
    wide, tall = (size, size * 3 // 4) if rng.random() < 0.6 else (size * 3 // 4, size)
    scene.render.resolution_x, scene.render.resolution_y, scene.render.resolution_percentage = wide, tall, 100
    camera.sensor_fit, camera.angle = 'AUTO', math.radians(rng.uniform(42, 76))
    corners = [Vector((x * 4, y * 4, 0)) for x, y in ((-1, -1), (1, -1), (1, 1), (-1, 1))]  # a1, h1, h8, a8
    up = math.radians(rng.choice((rng.uniform(24, 45), rng.uniform(38, 65), rng.uniform(38, 65), rng.uniform(60, 89))))
    a = rng.choice((0, 1, 2, 3)) * math.pi / 2 + rng.gauss(0, 0.16) if rng.random() < 0.65 else rng.uniform(0, 6.3)
    way = Vector((math.cos(a) * math.cos(up), math.sin(a) * math.cos(up), math.sin(up)))
    aim = Vector((rng.uniform(-0.8, 0.8), rng.uniform(-0.8, 0.8), rng.uniform(0, 0.8)))
    roll = rng.gauss(0, 0.05)
    room = rng.uniform(0.0, 0.16)
    for step in range(60):  # back off until all of the board is in the picture
        eye.location = aim + way * (7 + step * 0.45)
        eye.rotation_euler = (aim - eye.location).to_track_quat('-Z', 'Y').to_euler()
        eye.rotation_euler.rotate_axis('Z', roll)
        bpy.context.view_layer.update()
        seen = [world_to_camera_view(scene, eye, c) for c in corners]
        if all(room * 0.5 < p.x < 1 - room * 0.5 and room * 0.5 < p.y < 1 - room and p.z > 0 for p in seen):
            break
    return {'pieces': {'abcdefgh'[c] + str(r + 1): p for (c, r), p in pieces.items()}, 'corners': [[p.x * wide, (1 - p.y) * tall] for p in seen], 'size': [wide, tall]}


def photographed(path, rng):
    """A phone's picture is not as clean as a rendered one."""
    picture = Image.open(path).convert('RGB')
    gen = np.random.default_rng(rng.getrandbits(32))
    data = np.asarray(picture, np.float32)
    data = ndimage.gaussian_filter(data, (rng.uniform(0, 0.7),) * 2 + (0,))
    data += gen.normal(0, rng.uniform(0, 5), data.shape)
    return Image.fromarray(np.clip(data, 0, 255).astype(np.uint8))


def main():
    global_out, first, last = sys.argv[1], int(sys.argv[2]), int(sys.argv[3])
    size = int(os.environ.get('SIZE', 960))
    import bpy
    P.bpy = bpy
    os.makedirs(global_out, exist_ok=True)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    known = positions()
    scene = bpy.context.scene
    scene.render.engine = 'CYCLES'
    scene.cycles.device, scene.cycles.samples = 'CPU', int(os.environ.get('SAMPLES', 16))
    scene.cycles.use_denoising, scene.cycles.denoiser = True, 'OPENIMAGEDENOISE'
    scene.cycles.max_bounces, scene.cycles.diffuse_bounces, scene.cycles.glossy_bounces = 4, 2, 2
    scene.cycles.use_adaptive_sampling = True
    scene.render.threads_mode, scene.render.threads = 'FIXED', int(os.environ.get('THREADS', 4))
    scene.render.use_persistent_data = False
    scene.render.image_settings.file_format = 'PNG'
    sets, batch = [], None
    for number in range(first, last):
        path = os.path.join(global_out, str(number))
        if os.path.exists(path + '.json'):
            continue
        if batch != number // 50:  # new sets now and then
            batch = number // 50
            for mesh in list(bpy.data.meshes):
                bpy.data.meshes.remove(mesh)
            sets = [make_set(batch * 10 + k) for k in range(3)]
        seen = build(number, sets, known, size)
        scene.view_settings.view_transform = random.Random(number).choice(('Standard', 'AgX', 'Filmic'))
        scene.view_settings.exposure = random.Random(number + 1).uniform(-0.6, 0.5)
        scene.render.filepath = path + '.png'
        bpy.ops.render.render(write_still=True)
        photographed(path + '.png', random.Random(number + 2)).save(path + '.jpg', quality=random.Random(number + 3).randint(70, 93))
        os.remove(path + '.png')
        with open(path + '.json', 'w', encoding='utf-8') as out:
            json.dump(seen, out)


if __name__ == '__main__':
    main()
