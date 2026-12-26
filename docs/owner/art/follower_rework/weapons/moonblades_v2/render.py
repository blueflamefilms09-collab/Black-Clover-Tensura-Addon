"""Offline Blender (Cycles) renders of the first draft (../moonblades) and the fixed Moonblades, for the owner's review. NOT in-game pictures.

    <python with bpy, numpy, pillow> render.py [shot ...]

The body skin is lit, the glow layer is added on top (emission + transparent = the game's additive blend, no bloom). The held shots use the item
model's own display entry, the mod's grip rule (visual/grip/GripMath) and vanilla's ItemInHandLayer order on the Moonblade Dancer of ../../moonblade (after.json, read through ../../_tool/preview.py)."""
import math
import os
import sys

import bpy
import numpy as np
from mathutils import Euler, Matrix, Vector
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
NEW = os.path.join(HERE, "files")
DRAFT = os.path.join(HERE, "..", "moonblades", "files")
FIG = os.path.join(HERE, "..", "..")
YUP = Matrix(((1, 0, 0, 0), (0, 0, -1, 0), (0, 1, 0, 0), (0, 0, 0, 1)))          # game axes (y up) to Blender's (z up)


def scene(w, h, bg=(0.040, 0.046, 0.072), samples=16):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    sc = bpy.context.scene
    sc.render.engine, sc.cycles.device, sc.cycles.samples = "CYCLES", "CPU", samples
    sc.cycles.use_denoising = False
    sc.cycles.transparent_max_bounces = 64
    sc.render.resolution_x, sc.render.resolution_y = w, h
    sc.view_settings.view_transform = "Standard"
    sc.render.filter_size = 0.8
    wd = bpy.data.worlds.new("w")
    sc.world = wd
    wd.use_nodes = True
    nt = wd.node_tree
    lp, mx = nt.nodes.new("ShaderNodeLightPath"), nt.nodes.new("ShaderNodeMixRGB")          # flat backdrop for the camera, soft fill for the surfaces
    mx.inputs[1].default_value, mx.inputs[2].default_value = (0.55, 0.57, 0.62, 1), (*bg, 1)
    nt.links.new(lp.outputs["Is Camera Ray"], mx.inputs[0])
    nt.links.new(mx.outputs[0], nt.nodes["Background"].inputs[0])
    for d, e in (((0.35, 0.6, -0.8), 1.5), ((-0.5, -0.5, -0.7), 1.1)):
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
    im.image.alpha_mode = "CHANNEL_PACKED"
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
    path = os.path.join(DRAFT, wid + ".txt") if old else os.path.join(NEW, wid + ".txt")
    skin = os.path.join(DRAFT, wid) if old else os.path.join(NEW, wid)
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
                n = n.normalized() * 0.006 if n.length else n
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
        g = P @ Vector((0, 7.4, 0))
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
def figure(pose):
    sys.dont_write_bytecode = True
    sys.path.insert(0, os.path.join(FIG, "_tool"))
    import json
    import preview
    spec = json.load(open(os.path.join(FIG, "moonblade", "after.json")))
    base = os.path.join(FIG, "moonblade")
    spec["weapons"] = []
    spec["skin"] = os.path.join(base, spec["skin"])
    for p in spec["pieces"]:
        p.update({k: os.path.join(base, v) for k, v in p.items()})
    f = os.path.join(TMP, "figure.json")
    json.dump(spec, open(f, "w"))
    root = Matrix.Diagonal((-1, -1, 1, 1)) @ Matrix.Translation((0, -1.501, 0))
    turn = Matrix.Rotation(math.pi, 4, "Y")                                  # the preview figure looks along +z, the game's model along -z
    pivots = {"head": (0, 0, 0), "body": (0, 0, 0), "arm_r": (-5, 2, 0), "arm_l": (5, 2, 0), "leg_r": (-1.9, 12, 0), "leg_l": (1.9, 12, 0)}
    J = {n: Matrix.Translation(Vector(p) / 16) @ Euler([math.radians(a) for a in pose.get(n, (0, 0, 0))], "XYZ").to_matrix().to_4x4() for n, p in pivots.items()}
    groups = {}
    for name, pts, uv, tex, mode in preview.Follower(f).parts:
        g = groups.setdefault((name, tex.tobytes()[:4096] + bytes(str(tex.shape), "ascii") + bytes(str(tex.sum()), "ascii"), mode), (tex, []))
        g[1].append([[*p, u / tex.shape[1], v / tex.shape[0]] for p, (u, v) in zip(pts, uv)])
    for i, ((name, _, mode), (tex, quads)) in enumerate(groups.items()):
        path = os.path.join(TMP, "fig%d.png" % i)
        Image.fromarray(tex.astype("uint8")).save(path)
        M = root @ J[name] @ Matrix.Translation(-Vector(pivots[name]) / 16) @ root.inverted() @ turn
        make(name, quads, material(path, "glow" if mode == "glow" else "body", .5), YUP @ M)
    for name, wid, s in (("arm_r", "waxing_moonblade", 1), ("arm_l", "waning_moonblade", -1)):
        H = root @ J[name] @ Matrix.Rotation(math.radians(-90), 4, "X") @ Matrix.Rotation(math.pi, 4, "Y") @ Matrix.Translation((s / 16, 0.125, -0.625))
        t = Vector((0, 4, .5)) / 16                                          # models/item/<id>.json thirdperson_*hand
        Rm = Matrix.Rotation(math.radians(-90), 4, "Y") @ Matrix.Rotation(math.radians(55), 4, "Z")          # the left entry (0 90 -55) is mirrored by vanilla to the same turn
        D = H @ Matrix.Translation(t) @ Rm @ Matrix.Scale(0.85, 4) @ Matrix.Translation((-.5, -.5, -.5))
        weapon(wid, False, D, Vector((.5, .5, .5)) - (Rm.inverted() @ t) / 0.85)
        e = (D.to_3x3() @ Matrix.Rotation(math.radians(-45), 3, "Z") @ Vector((-1, 0, 0))).normalized()
        assert e.y < 0.35 and e.dot(Vector((0, -.6, -1))) > 0, "the edge faces the holder"
        print(wid, "edge points forward %.2f, down %.2f, sideways %.2f" % (-e.z, -e.y, e.x), flush=True)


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
IDLE = {"arm_r": (-18, 0, 3), "arm_l": (-18, 0, -3), "leg_r": (4, 0, 2), "leg_l": (-4, 0, -2)}
GUARD = {"arm_r": (-62, -14, 0), "arm_l": (-62, 14, 0), "leg_r": (12, 0, 3), "leg_l": (-14, 0, -3)}
INK = (255, 120, 96)


def before_after():
    tiles = []
    W, H, SPAN = 330, 860, 1.70
    for wid in IDS:
        for old in (True, False):
            body, place, _ = load(wid, old)
            edge = min(p[0] for q in body["body"] for p in q if 44 < p[1] < 52)
            for vn, yaw in (("front", 0), ("side", -90)):
                scene(W, H)
                weapon(wid, old)
                im = shoot("s", (0, .70, 0), yaw, 0, 6, ortho=SPAN)
                d, k = ImageDraw.Draw(im), H / SPAN
                y = H / 2 - (48 * place[3] - .70) * k
                if vn == "front":                                            # the arrow's head touches the cutting edge
                    x = W / 2 + edge * place[3] * k - 4
                    d.line((x - 62, y, x - 12, y), fill=INK, width=4)
                    d.polygon(((x, y), (x - 15, y - 9), (x - 15, y + 9)), fill=INK)
                    label(im, "edge", (x - 64, y - 28), 18, INK)
                else:                                                        # seen from the edge side: it points at the viewer
                    x = W / 2 + 26
                    d.ellipse((x, y - 10, x + 20, y + 10), outline=INK, width=3)
                    d.ellipse((x + 7, y - 3, x + 13, y + 3), fill=INK)
                    label(im, "edge\nfaces you", (x + 26, y - 20), 17, INK)
                tiles.append((im, "%s %s, %s" % ("DRAFT" if old else "FIXED", wid[:6], vn)))
    sheet(tiles, 4, "Waxing and Waning Moonblade: draft and fixed", "before_after.png")


def in_hand():
    tiles = []
    for pn, pose in (("idle arms", IDLE), ("arms raised", GUARD)):
        for vn, yaw, pitch in (("front", 180, 4), ("three-quarter", 142, 8), ("side", 90, 2)):
            scene(560, 660)
            figure(pose)
            tiles.append((shoot("h", (0, 1.02, -.3 if vn != "front" else 0), yaw, pitch, 7.4, lens=94), "%s, %s" % (vn, pn)))
    sheet(tiles, 3, "Held by the Moonblade Dancer: Waxing in the main hand, Waning in the off hand", "in_hand.png")


SHOTS = {"before_after": before_after, "in_hand": in_hand}

if __name__ == "__main__":
    import tempfile
    TMP = tempfile.mkdtemp(prefix="moonrender_", dir=os.environ.get("TMPDIR"))
    for n in sys.argv[1:] or SHOTS:
        SHOTS[n]()
