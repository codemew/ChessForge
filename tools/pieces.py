#!/usr/bin/env python3
"""Models the carved pieces of the board on a table and renders them from every angle it can be seen from.

    pip install bpy numpy scipy pillow
    tools/pieces.py                      renders all of them into ui/board, which takes some minutes
    tools/pieces.py white_king,pawn 4    renders only some, and only the fourth angle

The pieces are ChessForge's own work. bpy is Blender as a Python module, https://pypi.org/project/bpy/.
"""
import math
import os
import sys
import tempfile

import bpy
import numpy as np
from mathutils import Vector
from PIL import Image, ImageDraw
from scipy import ndimage
from scipy.spatial import cKDTree

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../ui/board/src/main/res/drawable-nodpi')
ONLY = sys.argv[1].split(',') if len(sys.argv) > 1 else None

# How far above the table the eye is, in degrees, for each set of pictures. The same as in CarvedPieces. The board itself is seen
# from further above than its pieces, which would look squat otherwise.
ANGLES = (28, 31.5, 35, 38, 44.5, 51, 58)
SETS = [int(sys.argv[2])] if len(sys.argv) > 2 else range(1, len(ANGLES) + 1)
WIDTH, SAMPLES = 320, 40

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

PIECES = {'pawn': pawn, 'knight': knight, 'bishop': bishop, 'rook': rook, 'queen': queen, 'king': king}

# --- Rendering ---

def material(name, color, roughness, coat, specular=0.5, depth=0.0):
    """depth: how much darker it gets where little light finds its way in, such as in grooves and under collars."""
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    shader = m.node_tree.nodes['Principled BSDF']
    shader.inputs['Base Color'].default_value = (*color, 1)
    shader.inputs['Roughness'].default_value = roughness
    shader.inputs['Coat Weight'].default_value = coat
    shader.inputs['Coat Roughness'].default_value = 0.12
    shader.inputs['Specular IOR Level'].default_value = specular
    if depth:
        tree = m.node_tree
        around = tree.nodes.new('ShaderNodeAmbientOcclusion')
        around.samples = 24
        around.inputs['Distance'].default_value = REACH
        # The share of open sky, made steeper: open surfaces keep their colour, and only the hollows get deeper and warmer.
        steep = tree.nodes.new('ShaderNodeMath')
        steep.operation = 'POWER'
        steep.inputs[1].default_value = 1.7
        shade = tree.nodes.new('ShaderNodeMix')
        shade.data_type = 'RGBA'
        dark, light = [socket for socket in shade.inputs if socket.type == 'RGBA'][:2]
        dark.default_value = (*[channel * (1 - depth) ** power for channel, power in zip(color, (1, 1.24, 1.55))], 1)
        light.default_value = (*color, 1)
        tree.links.new(around.outputs['AO'], steep.inputs[0])
        tree.links.new(steep.outputs[0], shade.inputs[0])
        tree.links.new([socket for socket in shade.outputs if socket.type == 'RGBA'][0], shader.inputs['Base Color'])
        # Nothing bright is mirrored in a hollow either. On black that is most of what can be seen.
        for name, full in (('Coat Weight', coat), ('Specular IOR Level', specular)):
            less = tree.nodes.new('ShaderNodeMath')
            less.operation = 'MULTIPLY'
            less.inputs[1].default_value = full
            tree.links.new(steep.outputs[0], less.inputs[0])
            tree.links.new(less.outputs[0], shader.inputs[name])
    return m

REACH = 0.3   # how near something has to be to take light away, in squares
TALL = 1.9    # height of a picture for its width, which is that of a square
FOOT = 0.34   # height of the middle of the foot above the lower edge

def scene(angle):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    s = bpy.context.scene
    s.render.engine = 'CYCLES'
    s.cycles.samples, s.cycles.use_denoising, s.cycles.device = SAMPLES, True, 'CPU'
    s.render.film_transparent = True
    s.render.resolution_x, s.render.resolution_y = WIDTH, round(WIDTH * TALL)
    s.view_settings.view_transform = 'Standard'
    s.render.image_settings.file_format, s.render.image_settings.color_mode = 'PNG', 'RGBA'
    world = bpy.data.worlds.new('w')
    s.world = world
    world.use_nodes = True
    world.node_tree.nodes['Background'].inputs[0].default_value = (0.75, 0.8, 1.0, 1)
    world.node_tree.nodes['Background'].inputs[1].default_value = 0.36
    camera = bpy.data.objects.new('camera', bpy.data.cameras.new('camera'))
    s.collection.objects.link(camera)
    s.camera = camera
    camera.data.type, camera.data.ortho_scale = 'ORTHO', TALL
    up = TALL / 2 - FOOT
    look = np.array([0, up * math.sin(angle), up * math.cos(angle)])
    back = np.array([0, -math.cos(angle), math.sin(angle)]) * 6
    camera.location = tuple(look + back)
    camera.rotation_euler = (math.pi / 2 - angle, 0, 0)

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
    ground.data.materials.append(material('ground', (0.55, 0.42, 0.3), 0.8, 0))
    ground.visible_camera = False
    ground.location.z = -0.002

# Colour, roughness, coat, sheen and depth. Black has less colour to lose.
COLORS = {'white': ((0.9, 0.77, 0.57), 0.34, 0.4, 0.5, 0.62), 'black': ((0.036, 0.019, 0.013), 0.36, 0.35, 0.5, 0.7)}

with tempfile.TemporaryDirectory() as folder:
    for number in SETS:
        for name, build in PIECES.items():
            for side, look in COLORS.items():
                if ONLY and name not in ONLY and f'{side}_{name}' not in ONLY:
                    continue
                scene(math.radians(ANGLES[number - 1]))
                skin = material(side, *look)
                for obj in build():
                    obj.data.materials.clear()
                    obj.data.materials.append(skin)
                bpy.context.scene.render.filepath = picture = os.path.join(folder, 'piece.png')
                bpy.ops.render.render(write_still=True)
                Image.open(picture).save(os.path.join(OUT, f'piece_carved_{side}_{name}_{number}.webp'), quality=88, method=6)
