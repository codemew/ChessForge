#!/usr/bin/env python3
"""Models the carved pieces of the board on a table and renders them in every material, from every angle they can be seen from.

    pip install bpy numpy scipy pillow
    tools/pieces.py                          renders everything that is missing, and packs it into ui/board
    tools/pieces.py wood,gold king,pawn 4    renders only some: materials, pieces and an angle, or "all"
    tools/pieces.py pack                     only packs what has been rendered

What is rendered stays in build/pieces, so that the outlines can be changed without rendering again. All of it takes about an hour.
The pieces are ChessForge's own work. bpy is Blender as a Python module, https://pypi.org/project/bpy/.
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage
from scipy.spatial import cKDTree

HOME = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
OUT = os.path.join(HOME, 'ui/board/src/main/res/drawable-nodpi')
RAW = os.path.join(HOME, 'build/pieces')

# How far above the table the eye is, in degrees, for each set of pictures. The same as in CarvedPieces. The board itself is seen
# from further above than its pieces, which would look squat otherwise.
ANGLES = (28, 31.5, 35, 38, 44.5, 51, 58)
WIDTH, SAMPLES = 320, 28

# --- Turned pieces: radius and height, in units of one square ---

def smooth(points, corner=()):
    """A Catmull-Rom curve through the points, except where one is marked as a sharp corner."""
    out = []
    n = len(points)
    for i in range(n - 1):
        p1, p2 = np.array(points[i][:2]), np.array(points[i + 1][:2])
        p0 = np.array(points[i - 1][:2]) if i > 0 and len(points[i]) == 2 else p1
        p3 = np.array(points[i + 2][:2]) if i + 2 < n and len(points[i + 1]) == 2 else p2
        for t in np.linspace(0, 1, 9)[:-1]:
            out.append(0.5 * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (-p0 + 3 * p1 - 3 * p2 + p3) * t ** 3))
    out.append(np.array(points[-1][:2]))
    return [(max(0.0, float(r)), float(z)) for r, z in out]

S = 's'  # sharp

def foot(r, scale=1.0):
    """The foot all pieces share, from the felt up to where the body begins."""
    return [(0, 0, S), (r * 0.97, 0, S), (r, 0.02), (r, 0.075), (r * 0.96, 0.105, S), (r * 0.86, 0.115, S), (r * 0.9, 0.15), (r * 0.8, 0.2), (r * 0.66, 0.235, S), (r * 0.68, 0.262), (r * 0.6, 0.285, S)]

PROFILES = {
    'pawn': foot(0.31) + [(0.155, 0.36), (0.115, 0.5), (0.105, 0.6, S), (0.185, 0.615), (0.19, 0.645), (0.12, 0.675, S), (0.135, 0.69), (0.178, 0.765), (0.176, 0.85), (0.125, 0.93), (0, 0.965)],
    'rook': foot(0.35) + [(0.205, 0.37), (0.175, 0.55), (0.178, 0.72), (0.19, 0.78, S), (0.255, 0.8), (0.26, 0.835), (0.225, 0.86, S), (0.255, 0.9), (0.265, 0.94, S), (0.265, 1.1, S), (0.19, 1.1, S), (0.185, 1.0, S), (0, 0.985)],
    'bishop': foot(0.34) + [(0.18, 0.38), (0.125, 0.56), (0.112, 0.74, S), (0.215, 0.76), (0.22, 0.785), (0.15, 0.815, S), (0.17, 0.835), (0.165, 0.855), (0.12, 0.875, S), (0.165, 0.94), (0.185, 1.03), (0.16, 1.14), (0.1, 1.235), (0.052, 1.28, S), (0.068, 1.31), (0.05, 1.355), (0, 1.372)],
    'queen': foot(0.37) + [(0.21, 0.39), (0.145, 0.6), (0.125, 0.86, S), (0.235, 0.88), (0.24, 0.91), (0.17, 0.94, S), (0.195, 0.96), (0.19, 0.985), (0.135, 1.005, S), (0.15, 1.1), (0.2, 1.23), (0.25, 1.33, S), (0.225, 1.345, S), (0.19, 1.31), (0.14, 1.335), (0.075, 1.385, S), (0.082, 1.42), (0.05, 1.462), (0, 1.475)],
    'king': foot(0.37) + [(0.215, 0.4), (0.15, 0.62), (0.13, 0.9, S), (0.24, 0.92), (0.245, 0.95), (0.175, 0.98, S), (0.2, 1.0), (0.195, 1.025), (0.14, 1.045, S), (0.16, 1.13), (0.205, 1.27), (0.232, 1.37, S), (0.215, 1.395), (0.13, 1.44), (0.06, 1.465, S), (0.055, 1.48, S), (0, 1.48)],
}

def mesh_object(name, verts, faces):
    mesh = bpy.data.meshes.new(name)
    mesh.from_pydata(verts, [], faces)
    mesh.validate()
    mesh.update()
    obj = bpy.data.objects.new(name, mesh)
    bpy.context.collection.objects.link(obj)
    for polygon in mesh.polygons:
        polygon.use_smooth = True
    return obj

def lathe(name, points, segments=96):
    curve = smooth(points)
    verts, faces = [], []
    for r, z in curve:
        for k in range(segments):
            a = 2 * math.pi * k / segments
            verts.append((r * math.cos(a), r * math.sin(a), z))
    for i in range(len(curve) - 1):
        for k in range(segments):
            a, b = i * segments + k, i * segments + (k + 1) % segments
            faces.append((a, b, b + segments, a + segments))
    return mesh_object(name, verts, faces)

def box(size, location, bevel=0.012, rotation=(0, 0, 0)):
    bpy.ops.mesh.primitive_cube_add(size=1, location=location, rotation=rotation)
    obj = bpy.context.object
    obj.scale = size
    bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)
    modifier = obj.modifiers.new('bevel', 'BEVEL')
    modifier.width, modifier.segments = bevel, 4
    return obj

def cut(obj, cutter):
    modifier = obj.modifiers.new('cut', 'BOOLEAN')
    modifier.operation, modifier.object = 'DIFFERENCE', cutter
    cutter.hide_render = True

def pawn():
    return [lathe('pawn', PROFILES['pawn'])]

def rook():
    body = lathe('rook', PROFILES['rook'])
    for k in range(3):
        cut(body, box((0.7, 0.085, 0.16), (0, 0, 1.09), 0.004, (0, 0, math.pi * k / 3 + math.pi / 6)))
    return [body]

def bishop():
    body = lathe('bishop', PROFILES['bishop'])
    cut(body, box((0.3, 0.6, 0.035), (0.12, 0, 1.12), 0.002, (0, math.radians(-52), 0)))
    return [body]

def queen():
    body = lathe('queen', PROFILES['queen'])
    for k in range(9):
        a = 2 * math.pi * k / 9
        bpy.ops.mesh.primitive_uv_sphere_add(segments=24, ring_count=16, radius=0.052, location=(0.255 * math.cos(a), 0.255 * math.sin(a), 1.36))
        cut(body, bpy.context.object)
    return [body]

def king():
    return [
        lathe('king', PROFILES['king']),
        box((0.07, 0.06, 0.25), (0, 0, 1.585), 0.014),
        box((0.2, 0.054, 0.07), (0, 0, 1.615), 0.014),
    ]

# --- The knight: a drawn outline, given depth ---

# Outline of a horse's head seen from its left side, looking left. x to the right, z up, in squares.
HEAD = [
    (0.235, 0.27), (0.245, 0.42), (0.262, 0.58), (0.258, 0.74), (0.225, 0.9), (0.165, 1.02), (0.085, 1.1), (0.04, 1.135),
    (0.03, 1.2), (0.0, 1.235), (-0.03, 1.165), (-0.075, 1.12), (-0.13, 1.06), (-0.175, 0.985), (-0.235, 0.9), (-0.305, 0.815),
    (-0.335, 0.755), (-0.33, 0.7), (-0.29, 0.665), (-0.245, 0.665), (-0.215, 0.69), (-0.165, 0.705), (-0.11, 0.735), (-0.05, 0.75),
    (-0.055, 0.69), (-0.1, 0.6), (-0.165, 0.5), (-0.215, 0.4), (-0.235, 0.27),
]

def closed(points, steps=10):
    n = len(points)
    out = []
    for i in range(n):
        p0, p1, p2, p3 = (np.array(points[(i + k) % n]) for k in (-1, 0, 1, 2))
        for t in np.linspace(0, 1, steps + 1)[:-1]:
            out.append(0.5 * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (-p0 + 3 * p1 - 3 * p2 + p3) * t ** 3))
    return np.array(out)

def knight():
    unit = 420  # pixels per square
    x0, z0, w, h = -0.42, 0.2, 0.78, 1.1
    size = (int(w * unit), int(h * unit))
    image = Image.new('L', (size[0] * 3, size[1] * 3))
    ImageDraw.Draw(image).polygon([((x - x0) * unit * 3, (z - z0) * unit * 3) for x, z in closed(HEAD)], fill=255)
    inside = np.array(image.resize(size, Image.LANCZOS)) / 255.0
    distance = ndimage.distance_transform_edt(inside > 0.5) / unit
    zs, xs = np.mgrid[0:size[1], 0:size[0]] / unit
    xs, zs = xs + x0, zs + z0
    # Round towards the edge, flat in the middle; thick at the shoulders, narrow at the muzzle.
    full = np.interp(zs, [0.25, 0.45, 0.7, 0.95, 1.2], [0.225, 0.2, 0.17, 0.135, 0.075])
    full = full * np.interp(xs, [-0.34, -0.2, -0.05, 0.1], [0.62, 0.72, 0.95, 1.0])
    round_ = np.clip(distance / 0.15, 0, 1)
    depth = full * np.sqrt(1 - (1 - round_) ** 2)

    def dent(cx, cz, rx, rz, amount, angle=0.0):
        a = math.radians(angle)
        dx, dz = xs - cx, zs - cz
        u, v = dx * math.cos(a) + dz * math.sin(a), -dx * math.sin(a) + dz * math.cos(a)
        return amount * np.exp(-((u / rx) ** 2 + (v / rz) ** 2))

    # Cheek, eye socket and eye, nostril, mouth, the hollow behind the jaw.
    depth += dent(-0.05, 0.85, 0.1, 0.075, 0.03)
    depth -= dent(-0.115, 0.955, 0.05, 0.03, 0.035, 35)
    depth += dent(-0.112, 0.95, 0.02, 0.02, 0.04)
    depth -= dent(-0.29, 0.765, 0.018, 0.014, 0.03, 40)
    depth -= dent(-0.265, 0.705, 0.06, 0.009, 0.03, 12)
    depth -= dent(0.045, 0.76, 0.03, 0.12, 0.03, -20)
    # Mane: grooves that follow the back of the neck.
    back = closed(HEAD)
    crest = np.array([p for p in back if p[0] > 0.02 and p[1] > 0.32])
    gap, nearest = cKDTree(crest).query(np.stack([xs.ravel(), zs.ravel()], 1))
    gap, along = gap.reshape(xs.shape), nearest.reshape(xs.shape) / len(crest)
    mane = np.clip((0.115 - gap) / 0.02, 0, 1) * (zs > 0.36)
    depth += mane * 0.016
    depth -= mane * 0.018 * (0.5 + 0.5 * np.cos((along * 13 + gap * 9) * 2 * math.pi)) ** 3
    depth = np.where(inside > 0.5, np.maximum(depth, 0.0), 0.0)
    depth = ndimage.gaussian_filter(depth, 1.6) * (inside > 0.5)

    step = 2
    rows, cols = range(0, size[1], step), range(0, size[0], step)
    index, verts, faces = {}, [], []
    for side in (-1, 1):
        for r in rows:
            for c in cols:
                if inside[r, c] > 0.5:
                    index[side, r, c] = len(verts)
                    verts.append((xs[r, c], side * depth[r, c], zs[r, c]))
        for r in rows:
            for c in cols:
                corners = [index.get((side, a, b)) for a, b in ((r, c), (r, c + step), (r + step, c + step), (r + step, c))]
                if None not in corners:
                    faces.append(corners if side < 0 else corners[::-1])
    # Join the two halves along the rim: every edge used by only one face.
    edges = {}
    for f in faces:
        for a, b in zip(f, f[1:] + f[:1]):
            edges[a, b] = edges.get((a, b), 0) + 1
    count = len(verts) // 2
    for a, b in list(edges):
        if a < count and b < count and (b, a) not in edges:
            faces.append([b, a, a + count, b + count])
    head = mesh_object('knight', verts, faces)
    remesh = head.modifiers.new('remesh', 'REMESH')
    remesh.mode, remesh.voxel_size, remesh.use_smooth_shade = 'VOXEL', 0.0065, True
    soften = head.modifiers.new('soften', 'SMOOTH')
    soften.factor, soften.iterations = 0.5, 3
    head.location.z = -0.03
    head.scale = (1.08, 1.0, 1.12)
    base = lathe('base', foot(0.35) + [(0.235, 0.3), (0.225, 0.33, S), (0, 0.33)])
    return [base, head]

# In the order of PieceType.
PIECES = {'pawn': pawn, 'knight': knight, 'bishop': bishop, 'rook': rook, 'queen': queen, 'king': king}

# --- Materials ---

class Look:
    """What one side of a set is made of. Colours are linear. grain and vein are patterns with a second colour, crystals are a dark and a
    light one strewn over the first, and glass says how much of the light the inside keeps on its way through one square."""
    def __init__(self, color, rough, coat=0.0, shine=0.5, depth=0.62, metal=0.0, grain=None, vein=None, glow=0.0, glass=None, crystals=None):
        self.color, self.rough, self.coat, self.shine, self.depth = color, rough, coat, shine, depth
        self.metal, self.grain, self.vein, self.glow, self.glass, self.crystals = metal, grain, vein, glow, glass, crystals

# Light and dark of every set are far apart in brightness, and never only in colour.
LOOKS = {
    'ivory': (Look((0.9, 0.77, 0.57), 0.34, 0.4), Look((0.036, 0.019, 0.013), 0.36, 0.35, depth=0.7)),
    'wood': (Look((0.93, 0.68, 0.38), 0.42, 0.25, grain=(0.72, 0.42, 0.17)), Look((0.085, 0.032, 0.013), 0.4, 0.3, depth=0.7, grain=(0.028, 0.009, 0.004))),
    'silver': (Look((0.9, 0.91, 0.94), 0.2, metal=1.0), Look((0.11, 0.115, 0.135), 0.3, metal=1.0)),
    'gold': (Look((1.0, 0.72, 0.27), 0.2, metal=1.0), Look((0.17, 0.075, 0.04), 0.3, metal=1.0)),
    'marble': (Look((0.86, 0.86, 0.85), 0.16, 0.6, vein=(0.3, 0.31, 0.34)), Look((0.016, 0.017, 0.02), 0.14, 0.6, depth=0.6, vein=(0.42, 0.42, 0.4))),
    'granite': (Look((0.62, 0.6, 0.575), 0.24, 0.5, crystals=((0.13, 0.13, 0.14), (0.9, 0.89, 0.87))), Look((0.03, 0.03, 0.033), 0.2, 0.5, crystals=((0.006, 0.006, 0.007), (0.17, 0.165, 0.16)))),
    'jade': (Look((0.55, 0.78, 0.58), 0.22, 0.6, vein=(0.78, 0.9, 0.78), glow=0.25), Look((0.008, 0.075, 0.045), 0.2, 0.6, vein=(0.002, 0.025, 0.018), glow=0.1)),
    'porcelain': (Look((0.88, 0.89, 0.92), 0.1, 1.0), Look((0.006, 0.022, 0.17), 0.1, 1.0)),
    'club': (Look((0.87, 0.86, 0.83), 0.5), Look((0.02, 0.02, 0.022), 0.46, depth=0.7)),
    'glass': (Look((0.8, 0.93, 1.0), 0.0, glass=0.5), Look((0.12, 0.12, 0.14), 0.0, glass=2.4)),
    'frost': (Look((0.86, 0.95, 1.0), 0.42, glass=1.6), Look((0.012, 0.07, 0.36), 0.42, glass=4.6)),
}
SIDES = ('white', 'black')
REACH = 0.3   # how near something has to be to take light away, in squares

def glass(look):
    """Clear or frosted. Its colour comes from what is lost on the way through, so thick parts are deeper than thin ones."""
    m = bpy.data.materials.new('glass')
    m.use_nodes = True
    tree, shader = m.node_tree, m.node_tree.nodes['Principled BSDF']
    shader.inputs['Base Color'].default_value = (1, 1, 1, 1)
    shader.inputs['Roughness'].default_value = look.rough
    shader.inputs['IOR'].default_value = 1.46
    shader.inputs['Transmission Weight'].default_value = 1.0
    inside = tree.nodes.new('ShaderNodeVolumeAbsorption')
    inside.inputs['Color'].default_value = (*look.color, 1)
    inside.inputs['Density'].default_value = look.glass
    tree.links.new(inside.outputs[0], tree.nodes['Material Output'].inputs['Volume'])
    return m

def material(look):
    if look.glass:
        return glass(look)
    m = bpy.data.materials.new('look')
    m.use_nodes = True
    tree, shader = m.node_tree, m.node_tree.nodes['Principled BSDF']

    def node(kind, inputs=(), **settings):
        n = tree.nodes.new(kind)
        for name, value in settings.items():
            setattr(n, name, value)
        for socket, value in dict(inputs).items():
            if hasattr(value, 'is_output'):
                tree.links.new(value, n.inputs[socket])
            else:
                n.inputs[socket].default_value = value
        return n

    def math_of(operation, a, b):
        return node('ShaderNodeMath', {0: a, 1: b}, operation=operation).outputs[0]

    def between(share, low, high):
        """low where the share is 0, and high where it is 1."""
        n = node('ShaderNodeMix', data_type='RGBA')
        sockets = [socket for socket in n.inputs if socket.type == 'RGBA'][:2]
        for socket, value in zip(sockets, (low, high)):
            if hasattr(value, 'is_output'):
                tree.links.new(value, socket)
            else:
                socket.default_value = (*value, 1)
        if hasattr(share, 'is_output'):
            tree.links.new(share, n.inputs[0])
        else:
            n.inputs[0].default_value = share
        return [socket for socket in n.outputs if socket.type == 'RGBA'][0]

    def steps(value, low, high):
        return node('ShaderNodeMapRange', {'Value': value, 'From Min': low, 'From Max': high}, interpolation_type='SMOOTHSTEP').outputs[0]

    place = node('ShaderNodeTexCoord').outputs['Object']
    color = look.color
    if look.grain:
        # Fibres run up the piece, and the rings of the tree lie beside its middle.
        fibres = node('ShaderNodeMapping', {'Vector': place, 'Scale': (34, 34, 2.2)}).outputs[0]
        fine = node('ShaderNodeTexNoise', {'Vector': fibres, 'Scale': 1.0, 'Detail': 4.0, 'Roughness': 0.6}).outputs[0]
        moved = node('ShaderNodeMapping', {'Vector': place, 'Location': (0.9, 0.35, 0), 'Scale': (1, 1, 0.16)}).outputs[0]
        rings = node('ShaderNodeTexWave', {'Vector': moved, 'Scale': 5.2, 'Distortion': 2.6, 'Detail': 2.0, 'Detail Scale': 1.2}, wave_type='RINGS', rings_direction='Z').outputs[1]
        share = math_of('ADD', math_of('MULTIPLY', steps(rings, 0.35, 0.95), 0.62), math_of('MULTIPLY', steps(fine, 0.42, 0.72), 0.45))
        color = between(node('ShaderNodeClamp', {'Value': share}).outputs[0], look.color, look.grain)
    if look.vein:
        bent = node('ShaderNodeTexNoise', {'Vector': place, 'Scale': 2.4, 'Detail': 5.0, 'Roughness': 0.62, 'Distortion': 1.1}).outputs[0]
        # A vein is where the noise passes its middle.
        near = math_of('ABSOLUTE', math_of('SUBTRACT', bent, 0.5), 0)
        thin = math_of('SUBTRACT', 1.0, steps(near, 0.001, 0.017))
        cloud = steps(node('ShaderNodeTexNoise', {'Vector': place, 'Scale': 3.1, 'Detail': 3.0}).outputs[0], 0.4, 0.75)
        color = between(math_of('MULTIPLY', thin, math_of('ADD', math_of('MULTIPLY', cloud, 0.75), 0.1)), color, look.vein)

    if look.crystals:
        # Grains of two sizes. Each has a shade of its own, and only the darkest and the lightest stand out.
        for scale, dark, light in ((44, 0.13, 0.8), (90, 0.17, 0.86)):
            grains = node('ShaderNodeTexVoronoi', {'Vector': place, 'Scale': scale}, feature='F1').outputs['Color']
            shade = node('ShaderNodeSeparateColor', {'Color': grains}).outputs[0]
            color = between(math_of('MULTIPLY', math_of('LESS_THAN', shade, dark), 0.85), color, look.crystals[0])
            color = between(math_of('MULTIPLY', math_of('GREATER_THAN', shade, light), 0.8), color, look.crystals[1])

    # The share of open sky, made steeper: open surfaces keep their colour, and only the hollows get deeper and warmer.
    sky = node('ShaderNodeAmbientOcclusion', {'Distance': REACH}, samples=8).outputs['AO']
    steep = math_of('POWER', sky, 1.7)
    kept = 1 - look.depth
    darker = node('ShaderNodeMix', data_type='RGBA', blend_type='MULTIPLY')
    parts = [socket for socket in darker.inputs if socket.type == 'RGBA'][:2]
    darker.inputs[0].default_value = 1.0
    if hasattr(color, 'is_output'):
        tree.links.new(color, parts[0])
    else:
        parts[0].default_value = (*color, 1)
    parts[1].default_value = (*(kept ** power for power in (1, 1.24, 1.55)), 1)
    deep = [socket for socket in darker.outputs if socket.type == 'RGBA'][0]
    tree.links.new(between(steep, deep, color), shader.inputs['Base Color'])
    # Nothing bright is mirrored in a hollow either. On black that is most of what can be seen.
    for name, full in (('Coat Weight', look.coat), ('Specular IOR Level', look.shine)):
        tree.links.new(math_of('MULTIPLY', steep, full), shader.inputs[name])
    shader.inputs['Roughness'].default_value = look.rough
    shader.inputs['Coat Roughness'].default_value = 0.12
    shader.inputs['Metallic'].default_value = look.metal
    if look.glow:
        shader.inputs['Subsurface Weight'].default_value = look.glow
        shader.inputs['Subsurface Radius'].default_value = (0.1, 0.16, 0.1)
        shader.inputs['Subsurface Scale'].default_value = 0.4
    return m

# --- Rendering ---

TALL = 1.9    # height of a picture for its width, which is that of a square
FOOT = 0.34   # height of the middle of the foot above the lower edge

def scene():
    bpy.ops.wm.read_factory_settings(use_empty=True)
    s = bpy.context.scene
    s.render.engine = 'CYCLES'
    s.cycles.samples, s.cycles.use_denoising, s.cycles.device = SAMPLES, True, 'CPU'
    s.render.film_transparent = True
    s.render.use_persistent_data = True
    s.render.resolution_x, s.render.resolution_y = WIDTH, round(WIDTH * TALL)
    s.view_settings.view_transform = 'Standard'
    s.render.image_settings.file_format, s.render.image_settings.color_mode = 'PNG', 'RGBA'
    camera = bpy.data.objects.new('camera', bpy.data.cameras.new('camera'))
    s.collection.objects.link(camera)
    s.camera = camera
    camera.data.type, camera.data.ortho_scale = 'ORTHO', TALL

    def light(name, energy, size, location, color=(1, 1, 1)):
        data = bpy.data.lights.new(name, 'AREA')
        data.energy, data.size, data.color = energy, size, color
        obj = bpy.data.objects.new(name, data)
        s.collection.objects.link(obj)
        obj.location = location
        direction = np.array([0, 0, 0.6]) - np.array(location)
        obj.rotation_euler = Vector(direction).to_track_quat('-Z', 'Y').to_euler()
    light('key', 165, 1.6, (-2.6, -2.2, 3.6), (1, 0.96, 0.9))
    light('fill', 26, 3, (3.0, -2.4, 1.6), (0.85, 0.9, 1))
    light('rim', 90, 1.4, (1.6, 2.8, 2.8), (0.95, 0.95, 1))
    # The board, which only throws light back up at the piece.
    bpy.ops.mesh.primitive_plane_add(size=8)
    ground = bpy.context.object
    table = bpy.data.materials.new('table')
    table.use_nodes = True
    table.node_tree.nodes['Principled BSDF'].inputs['Roughness'].default_value = 0.8
    ground.data.materials.append(table)
    ground.name = 'table'
    ground.visible_camera = False
    ground.location.z = -0.002
    return s, camera

def sky(metal, grey):
    """An even sky, or for metal, which shows nothing but its surroundings, a room with bright windows and dark walls."""
    # Metal mirrors the table as well. Silver must not look as if every board were brown, but gold turns green over grey.
    table = bpy.data.materials['table'].node_tree.nodes['Principled BSDF']
    table.inputs['Base Color'].default_value = (0.42, 0.41, 0.4, 1) if grey else (0.55, 0.42, 0.3, 1)
    world = bpy.data.worlds.new('sky')
    bpy.context.scene.world = world
    world.use_nodes = True
    tree = world.node_tree
    background = tree.nodes['Background']
    if not metal:
        background.inputs[0].default_value, background.inputs[1].default_value = (0.75, 0.8, 1.0, 1), 0.36
        return
    direction = tree.nodes.new('ShaderNodeTexCoord').outputs['Generated']
    wave = tree.nodes.new('ShaderNodeTexWave')
    wave.wave_type, wave.bands_direction = 'BANDS', 'X'
    wave.inputs['Scale'].default_value, wave.inputs['Distortion'].default_value = 0.62, 1.4
    wave.inputs['Phase Offset'].default_value = 0.6
    tree.links.new(direction, wave.inputs['Vector'])
    ramp = tree.nodes.new('ShaderNodeValToRGB')
    ramp.color_ramp.elements[0].position, ramp.color_ramp.elements[0].color = 0.3, (0.05, 0.055, 0.07, 1)
    ramp.color_ramp.elements[1].position, ramp.color_ramp.elements[1].color = 0.72, (1, 0.98, 0.95, 1)
    tree.links.new(wave.outputs[1], ramp.inputs[0])
    tree.links.new(ramp.outputs[0], background.inputs[0])
    background.inputs[1].default_value = 1.05

def look_from(camera, angle):
    up = TALL / 2 - FOOT
    look = np.array([0, up * math.sin(angle), up * math.cos(angle)])
    back = np.array([0, -math.cos(angle), math.sin(angle)]) * 6
    camera.location = tuple(look + back)
    camera.rotation_euler = (math.pi / 2 - angle, 0, 0)

def raw(kind, side, piece, number):
    return os.path.join(RAW, f'{kind}_{side}_{piece}_{number}.png')

def render(kinds, pieces, numbers):
    os.makedirs(RAW, exist_ok=True)
    for piece in pieces:
        wanted = [(kind, side, number) for kind in kinds for side in SIDES for number in numbers if not os.path.exists(raw(kind, side, piece, number))]
        if not wanted:
            continue
        s, camera = scene()
        parts = PIECES[piece]()
        for kind, side in dict.fromkeys((kind, side) for kind, side, _ in wanted):
            look = LOOKS[kind][SIDES.index(side)]
            sky(look.metal or look.glass, grey=kind != 'gold' and bool(look.metal or look.glass))
            # Through glass the board of the app is to be seen, and not the table here.
            bpy.data.objects['table'].visible_transmission = not look.glass
            s.cycles.film_transparent_glass, s.cycles.film_transparent_roughness = bool(look.glass), 1.0
            s.cycles.samples = SAMPLES * 3 if look.glass else SAMPLES
            s.cycles.max_bounces = s.cycles.transmission_bounces = 16
            skin = material(look)
            for obj in parts:
                obj.data.materials.clear()
                obj.data.materials.append(skin)
            for number in [n for k, d, n in wanted if (k, d) == (kind, side)]:
                look_from(camera, math.radians(ANGLES[number - 1]))
                s.render.filepath = raw(kind, side, piece, number)
                bpy.ops.render.render(write_still=True)

# --- Outlines and sheets ---

# How bright the edge of a piece is, how much of it is covered there, and how wide the edge is as a share of the picture. Without dark
# edges, light pieces are lost on light squares, and what dark ones mirror at their edges is lost on dark squares.
EDGES = {'white': (0.025, 0.96, 0.012), 'black': (0.006, 0.85, 0.01)}
LUMINANCE = np.array([0.2126, 0.7152, 0.0722])
VEILS = {
    ('glass', 'white'): ((0.86, 0.95, 1.0), 0.3, 0), ('glass', 'black'): ((0.01, 0.011, 0.016), 0.55, 0),
    ('frost', 'white'): ((0.86, 0.95, 1.0), 0.48, 2), ('frost', 'black'): ((0.003, 0.014, 0.075), 0.72, 2),
}

def linear(color):
    return np.where(color <= 0.04045, color / 12.92, ((color + 0.055) / 1.055) ** 2.4)

def encoded(color):
    return np.where(color <= 0.0031308, color * 12.92, 1.055 * np.maximum(color, 1e-9) ** (1 / 2.4) - 0.055)

def outlined(picture, side, veil=None):
    """
    Draws the edge in a tone of the piece itself, softly, as if it turned away from the light there.

    veil: for glass, a colour, how much of it lies behind what the glass mirrors, and how far to smooth its transparency, which is
    grainy in frosted glass. Without the colour a clear piece could be of either side.
    """
    pixels = np.asarray(picture, float) / 255
    alpha, color = pixels[..., 3], linear(pixels[..., :3])
    solid = ndimage.binary_fill_holes(alpha > (0.04 if veil else 0.5))
    if veil:
        tint, amount, smooth = veil
        if smooth:
            shape = solid.astype(float)
            alpha = ndimage.gaussian_filter(alpha * shape, smooth) / np.maximum(ndimage.gaussian_filter(shape, smooth), 1e-6) * shape
        # The same as solid, with a smooth edge.
        whole = np.clip(ndimage.gaussian_filter(solid.astype(float), 0.7) * 2 - 0.5, 0, 1)
        behind = amount * whole * (1 - alpha)
        own, color = np.array(tint), color * alpha[..., None] + np.array(tint) * behind[..., None]
        alpha = alpha + behind
        color = color / np.maximum(alpha, 1e-6)[..., None]
    else:
        own = np.median(color[solid], 0)
    bright, cover, width = EDGES[side]
    tone = np.clip(own / (own @ LUMINANCE) * bright, 0, 1)
    inwards = ndimage.distance_transform_edt(solid)
    share = cover * np.exp(-(np.maximum(inwards - 1, 0) / (width * WIDTH)) ** 2) * solid
    if veil:
        # The edge covers what can be seen through the piece as well.
        share = share * whole
        total = share + alpha * (1 - share)
        color = (tone * share[..., None] + color * (alpha * (1 - share))[..., None]) / np.maximum(total, 1e-6)[..., None]
        alpha = total
    else:
        color = color * (1 - share[..., None]) + tone * share[..., None]
    return Image.fromarray((np.dstack([encoded(color), alpha]).clip(0, 1) * 255).round().astype('uint8'), 'RGBA')

def pack(kinds, numbers):
    """One sheet for each material and angle: white above, black below, in the order of PieceType."""
    height = round(WIDTH * TALL)
    for kind in kinds:
        for number in numbers:
            names = [(row, column, raw(kind, side, piece, number)) for row, side in enumerate(SIDES) for column, piece in enumerate(PIECES)]
            if not all(os.path.exists(name) for _, _, name in names):
                print('not complete:', kind, number)
                continue
            sheet = Image.new('RGBA', (WIDTH * len(PIECES), height * len(SIDES)))
            for row, column, name in names:
                sheet.paste(outlined(Image.open(name).convert('RGBA'), SIDES[row], VEILS.get((kind, SIDES[row]))), (column * WIDTH, row * height))
            # Transparency is stored without loss otherwise, which is most of a sheet of glass.
            kept = 60 if LOOKS[kind][0].glass else 100
            sheet.save(os.path.join(OUT, f'pieces_{kind}_{number}.webp'), quality=82, alpha_quality=kept, method=6)

def chosen(position, everything):
    return [each for each in everything if len(sys.argv) <= position or sys.argv[position] == 'all' or str(each) in sys.argv[position].split(',')]

if __name__ == '__main__':
    numbers = range(1, len(ANGLES) + 1)
    if sys.argv[1:] == ['pack']:
        pack(LOOKS, numbers)
    else:
        import bpy
        from mathutils import Vector
        kinds = chosen(1, LOOKS)
        render(kinds, chosen(2, PIECES), chosen(3, numbers))
        if len(sys.argv) <= 2:
            pack(kinds, numbers)
