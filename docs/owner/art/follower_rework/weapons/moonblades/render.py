"""Offline Blender (Cycles) renders of the old and the new Moonblades from their mod mesh files, for the owner's review. NOT in-game pictures.

    <python with bpy, numpy, pillow> render.py [shot ...]

The body skin is lit, the glow layer is added on top (emission + transparent = the game's additive blend, no bloom). The held shots use the item
model's own display entry, the mod's grip rule (visual/grip/GripMath) and vanilla's ItemInHandLayer order on a 64x64 player body with the dancer's skin."""
import math
import os
import sys

import bpy
import numpy as np
from mathutils import Euler, Matrix, Vector
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6))
A = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
NEW = os.path.join(HERE, "files")
YUP = Matrix(((1, 0, 0, 0), (0, 0, -1, 0), (0, 1, 0, 0), (0, 0, 0, 1)))          # game axes (y up) to Blender's (z up)


def scene(w, h, bg=(0.215, 0.23, 0.29), samples=16):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    sc = bpy.context.scene
    sc.render.engine, sc.cycles.device, sc.cycles.samples = "CYCLES", "CPU", samples
    sc.cycles.use_denoising = False
    sc.cycles.transparent_max_bounces = 64
    sc.render.resolution_x, sc.render.resolution_y = w, h
    sc.view_settings.view_transform = "Raw"          # the game lights and adds in display values, so nothing is converted (textures are Non-Color too)
    sc.render.filter_size = 0.8
    wd = bpy.data.worlds.new("w")
    sc.world = wd
    wd.use_nodes = True
    nt = wd.node_tree
    lp, mx = nt.nodes.new("ShaderNodeLightPath"), nt.nodes.new("ShaderNodeMixRGB")          # flat backdrop for the camera, soft fill for the surfaces
    mx.inputs[1].default_value, mx.inputs[2].default_value = (0.52, 0.52, 0.54, 1), (*bg, 1)
    nt.links.new(lp.outputs["Is Camera Ray"], mx.inputs[0])
    nt.links.new(mx.outputs[0], nt.nodes["Background"].inputs[0])
    for d, e in (((0.35, 0.6, -0.8), 1.15), ((-0.5, -0.5, -0.7), 0.95)):
        l = bpy.data.objects.new("sun", bpy.data.lights.new("sun", "SUN"))
        l.data.energy, l.data.angle, l.data.use_shadow = e, 0.05, False
        l.rotation_euler = Vector(d).to_track_quat("-Z", "Y").to_euler()
        sc.collection.objects.link(l)
    return sc


def material(path, kind, strength=1.0):
    mt = bpy.data.materials.new(kind)
    mt.use_nodes = True
    nt = mt.node_tree
    nt.nodes.clear()
    N = nt.nodes.new
    im, out, tr = N("ShaderNodeTexImage"), N("ShaderNodeOutputMaterial"), N("ShaderNodeBsdfTransparent")
    im.image, im.interpolation = bpy.data.images.load(path, check_existing=True), "Closest"
    im.image.alpha_mode, im.image.colorspace_settings.name = "CHANNEL_PACKED", "Non-Color"
    if kind == "glow":
        em, ad = N("ShaderNodeEmission"), N("ShaderNodeAddShader")
        mul = N("ShaderNodeMixRGB")
        mul.blend_type = "MULTIPLY"
        mul.inputs[0].default_value = 1
        nt.links.new(im.outputs[0], mul.inputs[1])
        nt.links.new(im.outputs[1], mul.inputs[2])
        em.inputs[1].default_value = strength
        nt.links.new(mul.outputs[0], em.inputs[0])
        nt.links.new(em.outputs[0], ad.inputs[0])
        nt.links.new(tr.outputs[0], ad.inputs[1])
        nt.links.new(ad.outputs[0], out.inputs[0])
    else:
        df, mx, gt = N("ShaderNodeBsdfDiffuse"), N("ShaderNodeMixShader"), N("ShaderNodeMath")
        gt.operation = "GREATER_THAN"
        gt.inputs[1].default_value = 0.1
        nt.links.new(im.outputs[0], df.inputs[0])
        nt.links.new(im.outputs[1], gt.inputs[0])
        nt.links.new(gt.outputs[0], mx.inputs[0])
        nt.links.new(tr.outputs[0], mx.inputs[1])
        nt.links.new(df.outputs[0], mx.inputs[2])
        nt.links.new(mx.outputs[0], out.inputs[0])
    return mt


def make(name, quads, mt, M):
    me = bpy.data.meshes.new(name)
    me.from_pydata([tuple(p[:3]) for q in quads for p in q], [], [tuple(range(4 * i, 4 * i + 4)) for i in range(len(quads))])
    uv = me.uv_layers.new(name="uv")
    for i, p in enumerate(p for q in quads for p in q):
        uv.data[i].uv = (p[3], 1 - p[4])
    me.materials.append(mt)
    ob = bpy.data.objects.new(name, me)
    ob.matrix_world = M
    bpy.context.scene.collection.objects.link(ob)
    return ob


def load(wid, old, time=8.0):
    """mesh text -> {'body': quads, 'glow': quads} in mesh units with 0..1 uv, plus the place line."""
    path = os.path.join(A, "weapon_meshes", wid + ".txt") if old else os.path.join(NEW, wid + ".txt")
    skin = os.path.join(A, "textures", "entity", "weapon", wid) if old else os.path.join(NEW, wid)
    out, orb, place, grip = {"body": [], "glow": []}, {}, None, None
    for line in open(path):
        v = line.split()
        if not v:
            continue
        if v[0] == "place":
            place = [float(x) for x in v[1:]]
        elif v[0] == "orbit":
            orb[int(v[1])] = [float(x) for x in v[2:]]
        elif v[0] in ("q", "qn"):
            st = 5 if v[0] == "q" else 8
            q = [[float(x) for x in v[2 + k * st:7 + k * st]] for k in range(4)]
            lay = int(v[1])
            if lay in orb:
                o = orb[lay]
                R = Matrix.Rotation(math.radians(o[7] + o[6] * time), 4, Vector(o[3:6]))
                pv = Vector(o[:3])
                q = [[*(R @ (Vector(p[:3]) - pv) + pv), *p[3:]] for p in q]
            q = [[*p[:3], p[3] / 128, p[4] / 128] for p in q]
            if lay != 2:
                out["body"].append(q)
            if lay >= 2:
                n = (Vector(q[1][:3]) - Vector(q[0][:3])).cross(Vector(q[2][:3]) - Vector(q[0][:3]))
                n = n.normalized() * 0.03 if n.length else n
                out["glow"].append([[p[0] + n.x, p[1] + n.y, p[2] + n.z, *p[3:]] for p in q])
    # one sided like the game: cards come as two coincident quads, so keep every second copy of an identical set
    seen, g = set(), []
    for q in out["glow"]:
        key = tuple(sorted(tuple(round(c, 1) for c in p[:3]) for p in q))
        if key not in seen:
            seen.add(key)
            g.append(q)
    out["glow"] = g
    return out, place, skin


def weapon(wid, old, M=Matrix(), item=False):
    parts, place, skin = load(wid, old)
    if item:                                                               # mesh space -> the item's unit cube, grip point on the hand point
        ox, oy, ang, sc, ymin = place
        P = Matrix.Translation((ox, oy, .5)) @ Matrix.Rotation(math.radians(ang - 90), 4, "Z") @ Matrix.Scale(sc, 4) @ Matrix.Translation((0, -ymin, 0))
        g = P @ Vector((0, 12.0 if old else 7.4, 0))
        M = M @ Matrix.Translation(item - g) @ P
    else:
        M = M @ Matrix.Scale(place[3], 4)
    for kind, tex in (("body", skin + ".png"), ("glow", skin + "_glow.png")):
        make(wid + kind, parts[kind], material(tex, kind), YUP @ M)


def shoot(name, target, yaw, pitch, dist, ortho=None, lens=70):
    sc = bpy.context.scene
    cam = bpy.data.objects.new("cam", bpy.data.cameras.new("cam"))
    y, p = math.radians(yaw), math.radians(pitch)
    d = Vector((math.sin(y) * math.cos(p), math.sin(p), math.cos(y) * math.cos(p)))
    pos = YUP @ (Vector(target) + d * dist)
    cam.location = pos
    cam.rotation_euler = (YUP @ Vector(target) - pos).to_track_quat("-Z", "Y").to_euler()
    if ortho:
        cam.data.type, cam.data.ortho_scale = "ORTHO", ortho
    cam.data.lens = lens
    sc.collection.objects.link(cam)
    sc.camera = cam
    sc.render.filepath = os.path.join(TMP, name + ".png")
    bpy.ops.render.render(write_still=True)
    return Image.open(sc.render.filepath).convert("RGB")


# ---------------------------------------------------------------- the player figure
def box(x, y, z, w, h, d, u, v, inf):
    """A vanilla cuboid (model space: y down, front -z, in sixteenths) with the vanilla unwrap."""
    x0, y0, z0, x1, y1, z1 = x - inf, y - inf, z - inf, x + w + inf, y + h + inf, z + d + inf
    f = lambda pts, a, b, c, e: [[*p, uu / 64, vv / 64] for p, (uu, vv) in zip(pts, ((a, b), (c, b), (c, e), (a, e)))]
    return [f([(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)], u + d, v + d, u + d + w, v + d + h),
            f([(x1, y0, z1), (x0, y0, z1), (x0, y1, z1), (x1, y1, z1)], u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h),
            f([(x0, y0, z1), (x0, y0, z0), (x0, y1, z0), (x0, y1, z1)], u, v + d, u + d, v + d + h),
            f([(x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0)], u + d + w, v + d, u + 2 * d + w, v + d + h),
            f([(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)], u + d, v, u + d + w, v + d),
            f([(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], u + d + w, v + d, u + d + 2 * w, v)]


def figure(old, pose, right="waxing_moonblade", left="waning_moonblade"):
    skin = os.path.join(A, "textures", "entity", "gacha", "moonblade_dancer.png")
    mt = material(skin, "body")
    S = Matrix.Scale(1 / 16, 4)
    root = Matrix.Diagonal((-1, -1, 1, 1)) @ Matrix.Translation((0, -1.501, 0))
    parts = {"head": ((0, 0, 0), [(-4, -8, -4, 8, 8, 8, 0, 0, 0), (-4, -8, -4, 8, 8, 8, 32, 0, .5)]),
             "body": ((0, 0, 0), [(-4, 0, -2, 8, 12, 4, 16, 16, 0), (-4, 0, -2, 8, 12, 4, 16, 32, .25)]),
             "ra": ((-5, 2, 0), [(-3, -2, -2, 4, 12, 4, 40, 16, 0), (-3, -2, -2, 4, 12, 4, 40, 32, .25)]),
             "la": ((5, 2, 0), [(-1, -2, -2, 4, 12, 4, 32, 48, 0), (-1, -2, -2, 4, 12, 4, 48, 48, .25)]),
             "rl": ((-1.9, 12, 0), [(-2, 0, -2, 4, 12, 4, 0, 16, 0), (-2, 0, -2, 4, 12, 4, 0, 32, .25)]),
             "ll": ((1.9, 12, 0), [(-2, 0, -2, 4, 12, 4, 16, 48, 0), (-2, 0, -2, 4, 12, 4, 0, 48, .25)])}
    for name, (pv, boxes) in parts.items():
        r = pose.get(name, (0, 0, 0))
        J = Matrix.Translation(Vector(pv) / 16) @ Euler([math.radians(a) for a in r], "XYZ").to_matrix().to_4x4()
        make(name, [q for b in boxes for q in box(*b)], mt, YUP @ root @ J @ S)
        if name in ("ra", "la"):
            lf = name == "la"
            s = -1 if lf else 1
            H = root @ J @ Matrix.Rotation(math.radians(-90), 4, "X") @ Matrix.Rotation(math.pi, 4, "Y") @ Matrix.Translation((s / 16, 0.125, -0.625))
            t = Vector((0, 4, .5)) / 16                                     # models/item/<id>.json thirdperson_*hand
            Rm = Matrix.Rotation(math.radians(-90), 4, "Y") @ Matrix.Rotation(math.radians(55), 4, "Z")          # the left entry (0 90 -55) is mirrored by vanilla to the same turn
            D = H @ Matrix.Translation(t) @ Rm @ Matrix.Scale(0.85, 4) @ Matrix.Translation((-.5, -.5, -.5))
            hand = Vector((.5, .5, .5)) - (Rm.inverted() @ t) / 0.85
            weapon(left if lf else right, old, D, hand)


# ---------------------------------------------------------------- sheets
def label(im, text, xy=(14, 10), size=22, fill=(225, 230, 245)):
    ImageDraw.Draw(im).text(xy, text, font=ImageFont.load_default(size), fill=fill)


def sheet(tiles, cols, title, name):
    w, h = tiles[0][0].size
    rows = -(-len(tiles) // cols)
    im = Image.new("RGB", (w * cols, h * rows + 78), (20, 22, 32))
    label(im, title, size=24)
    label(im, "Offline Blender render of the mesh files, not an in-game picture", (14, 44), 17, (150, 158, 180))
    for i, (t, cap) in enumerate(tiles):
        im.paste(t, (i % cols * w, 78 + i // cols * h))
        label(im, cap, (i % cols * w + 12, 78 + i // cols * h + 8), 19)
    im.save(os.path.join(HERE, name), optimize=True)
    print("wrote", name, flush=True)


IDS = ("waxing_moonblade", "waning_moonblade")
IDLE = {"ra": (-18, 0, 3), "la": (-18, 0, -3), "rl": (4, 0, 2), "ll": (-4, 0, -2)}
DANCE = {"ra": (-72, 24, 10), "la": (-48, -40, -46), "rl": (-24, 0, 4), "ll": (20, 0, -4), "head": (4, 14, 0)}


def studio(view):
    tiles = []
    yaw, pitch = {"front": (0, 0), "side": (90, 0), "three_quarter": (38, 12), "back": (180, 0)}[view]
    for wid in IDS:
        for old in (True, False):
            scene(330 if view != "side" else 240, 900)
            weapon(wid, old)
            tiles.append((shoot("s", (-.03 if old and wid[2] == "n" else .03, .68, 0) if view != "side" else (0, .68, 0), yaw, pitch, 6, ortho=1.72), "%s %s" % ("BEFORE" if old else "AFTER", wid[:6])))
    sheet(tiles, 4, "Moonblades, " + view.replace("_", " "), view + "_before_after.png")


def held(name, pose, views, title):
    tiles = []
    for vn, yaw, pitch in views:
        for old in (True, False):
            scene(640, 760)
            figure(old, pose)
            tiles.append((shoot("h", (0, .95, -.35 if vn == "side" else 0), yaw, pitch, 7.2, lens=82), "%s, %s" % ("BEFORE" if old else "AFTER", vn)))
    sheet(tiles, 2, title, name)


def closeup():
    tiles = []
    for wid in IDS:
        for old in (True, False):
            scene(620, 620)
            weapon(wid, old)
            tiles.append((shoot("c", (0, .42, 0), 24, 8, 6, ortho=.62), "%s %s" % ("BEFORE" if old else "AFTER", wid[:6])))
    sheet(tiles, 2, "Moonblades, guard close-up", "guard_closeup_before_after.png")


def pair():
    im = scene(1100, 1000, samples=48)
    for wid, s in zip(IDS, (1, -1)):
        weapon(wid, False, Matrix.Translation((-.33 * s, 0, 0.1 * s)) @ Matrix.Rotation(math.radians(-28 * s), 4, "Z") @ Matrix.Rotation(0 if s > 0 else math.pi, 4, "Y"))
    sheet([(shoot("p", (0, .56, 0), 14, 8, 6, ortho=1.62), "Waning and Waxing, crossed")], 1, "The remade pair", "pair.png")


SHOTS = {"quick": lambda: [studio("three_quarter"), closeup()], "front": lambda: studio("front"), "side": lambda: studio("side"), "three_quarter": lambda: studio("three_quarter"), "closeup": closeup, "pair": pair,
         "in_hand": lambda: held("in_hand_before_after.png", IDLE, (("front", 158, 4), ("side", 100, 4)), "In hand, vanilla idle arms, on the Moonblade Dancer's skin"),
         "in_hand_dance": lambda: held("in_hand_dance_before_after.png", DANCE, (("dance pose", 150, 6),), "In hand, a dance pose made for the picture")}

if __name__ == "__main__":
    import tempfile
    TMP = tempfile.mkdtemp(prefix="moonrender_", dir=os.environ.get("TMPDIR"))
    for n in sys.argv[1:] or list(SHOTS)[1:]:
        SHOTS[n]()
