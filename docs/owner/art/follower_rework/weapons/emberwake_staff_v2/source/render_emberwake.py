"""Offline previews of the Emberwake Staff: ORIGINAL (the mesh in src/, read only), FIRST DRAFT (../../emberwake_staff) and NEW (../model). NOT the game.

    <venv with bpy, numpy, pillow>/bin/python -B render_emberwake.py <temp dir> views|hand|gif [--fast]

Both mesh files are read as client/WeaponRenderer reads them and drawn with Blender's Cycles as unlit surfaces that repeat the game's maths: vanilla's two
item lights per face, cutout body, back faces culled, alpha-weighted additive glow at the pulse's peak, nearest pixels, no bloom. The figure is posed as
vanilla's player with an item in the right hand (GripMath's hand point, the item's own display block).
"""
import json
import math
import os
import sys

import bpy
import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 7))
A = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse")
OUT = os.path.join(HERE, "..")
TMP = sys.argv[1]
FAST = "--fast" in sys.argv
ID = "emberwake_staff"
SETS = {"before": (f"{A}/weapon_meshes/{ID}.txt", f"{A}/textures/entity/weapon/{ID}.png", f"{A}/textures/entity/weapon/{ID}_glow.png"),
        "draft": tuple(f"{OUT}/../emberwake_staff/model/{ID}{s}" for s in (".txt", ".png", "_glow.png")),
        "after": tuple(f"{OUT}/model/{ID}{s}" for s in (".txt", ".png", "_glow.png"))}
DISP = json.load(open(f"{A}/models/item/{ID}.json"))["display"]["thirdperson_righthand"]


def T(x, y, z): m = np.eye(4); m[:3, 3] = x, y, z; return m
def S(x, y=None, z=None): return np.diag([x, x if y is None else y, x if z is None else z, 1.0])
def Rax(ax, deg):
    n = np.array(ax, float); n /= np.linalg.norm(n); a = math.radians(deg); K = np.array([[0, -n[2], n[1]], [n[2], 0, -n[0]], [-n[1], n[0], 0]])
    m = np.eye(4); m[:3, :3] = np.eye(3) + math.sin(a) * K + (1 - math.cos(a)) * K @ K; return m


def load(path, time):
    place, grip, gripf, orb, q = None, None, .4, {}, {}
    for line in open(path):
        v = line.split()
        if v[0] == "place": place = [float(x) for x in v[1:]]
        elif v[0] == "grip": gripf = float(v[1])
        elif v[0] == "gripxyz": grip = [float(x) for x in v[1:]]
        elif v[0] == "orbit": orb[int(v[1])] = [float(x) for x in v[2:]]
        elif v[0] == "q": q.setdefault(int(v[1]), []).append(np.array(v[2:], float))
    out = []
    for L, rows in q.items():
        rows = np.array(rows); P = rows[:, :20].reshape(-1, 4, 5).copy(); N = rows[:, 20:23]
        if L in orb:
            p, ax, sp, ph = np.array(orb[L][:3]), orb[L][3:6], orb[L][6], orb[L][7]
            M = Rax(ax, ph + sp * time)[:3, :3]
            P[..., :3] = (P[..., :3] - p) @ M.T + p; N = N @ M.T
        if L != 2: out.append(("body", P, N))
        if L == 2 or (L in orb and orb[L][8] == 1): out.append(("glow", P, N))
    b = np.concatenate([P[..., :3].reshape(-1, 3) for k, P, _ in out if k == "body"])
    if grip is None:                                       # GripFinder: the fraction of the length; the point read from tools/weapon_grip/grip_golden.json
        g = json.load(open(f"{ROOT}/tools/weapon_grip/grip_golden.json")); g = g.get(ID) or g["meshes"][ID]; grip = [g["x"], g["y"], g["z"]]
    return out, place, np.array(grip)


def place_m(p):
    return T(p[0], p[1], .5) @ Rax((0, 0, 1), p[2] - 90) @ S(p[3]) @ T(0, -p[4], 0)


# ---------------------------------------------------------------- drawing
def reset():
    bpy.ops.wm.read_factory_settings(use_empty=True)
    sc = bpy.context.scene
    sc.render.engine = "CYCLES"; sc.cycles.device = "CPU"; sc.cycles.samples = 6 if FAST else 24; sc.cycles.use_denoising = False
    sc.cycles.max_bounces = 0; sc.cycles.transparent_max_bounces = 128; sc.cycles.pixel_filter_type = "BOX"; sc.cycles.filter_width = 1.0
    sc.view_settings.view_transform = "Raw"; sc.display_settings.display_device = "sRGB"; sc.render.image_settings.file_format = "PNG"
    w = bpy.data.worlds.new("w"); sc.world = w; w.use_nodes = True
    w.node_tree.nodes["Background"].inputs[0].default_value = (*BG, 1)


BG = (.13, .14, .18)
L1 = np.array([.2, 1, -.7]); L1 /= np.linalg.norm(L1)
L2 = np.array([-.2, 1, .7]); L2 /= np.linalg.norm(L2)


def material(kind, path):
    m = bpy.data.materials.new(kind); m.use_nodes = True; nt = m.node_tree; nt.nodes.clear(); N, K = nt.nodes.new, nt.links.new
    tx = N("ShaderNodeTexImage"); tx.image = bpy.data.images.load(os.path.abspath(path)); tx.image.colorspace_settings.name = "Non-Color"; tx.interpolation = "Closest"; tx.image.alpha_mode = "CHANNEL_PACKED"
    at = N("ShaderNodeVertexColor"); at.layer_name = "shade"
    mul = N("ShaderNodeMix"); mul.data_type = "RGBA"; mul.blend_type = "MULTIPLY"; mul.inputs[0].default_value = 1
    K(tx.outputs[0], mul.inputs[6]); K(at.outputs[0], mul.inputs[7])
    em, tr, o, geo = N("ShaderNodeEmission"), N("ShaderNodeBsdfTransparent"), N("ShaderNodeOutputMaterial"), N("ShaderNodeNewGeometry")
    K(mul.outputs[2], em.inputs[0])
    front = N("ShaderNodeMath"); front.operation = "SUBTRACT"; front.inputs[0].default_value = 1; K(geo.outputs["Backfacing"], front.inputs[1])
    a = N("ShaderNodeMath"); a.operation = "MULTIPLY"
    if kind == "glow":
        K(front.outputs[0], a.inputs[0]); K(tx.outputs[1], a.inputs[1]); K(a.outputs[0], em.inputs[1])
        mix = N("ShaderNodeAddShader"); K(tr.outputs[0], mix.inputs[0]); K(em.outputs[0], mix.inputs[1])
    else:
        gt = N("ShaderNodeMath"); gt.operation = "GREATER_THAN"; gt.inputs[1].default_value = .1; K(tx.outputs[1], gt.inputs[0]); K(front.outputs[0], a.inputs[0]); K(gt.outputs[0], a.inputs[1])
        mix = N("ShaderNodeMixShader"); K(a.outputs[0], mix.inputs[0]); K(tr.outputs[0], mix.inputs[1]); K(em.outputs[0], mix.inputs[2])
    K(mix.outputs[0], o.inputs[0]); return m


def add(kind, P, N, M, mat, uvn=128.0, lift=0.0):
    X = P[..., :3] @ M[:3, :3].T + M[:3, 3]
    n = N @ np.linalg.inv(M[:3, :3]); n /= np.linalg.norm(n, axis=1, keepdims=True) + 1e-12
    X = X + n[:, None] * lift
    sh = np.minimum(1, .4 + .6 * (np.maximum(0, n @ L1) + np.maximum(0, n @ L2))) if kind == "body" else np.ones(len(n))
    V, F, UV, C = [], [], [], []
    for x, p, nn, s in zip(X, P, n, sh):
        keep = [k for k in range(4) if k == 0 or np.linalg.norm(x[k] - x[k - 1]) > 1e-7]
        if len(keep) > 3 and np.linalg.norm(x[keep[-1]] - x[keep[0]]) < 1e-7: keep.pop()
        if len(keep) < 3: continue
        if np.cross(x[keep[1]] - x[keep[0]], x[keep[2]] - x[keep[0]]) @ nn < 0: keep = keep[::-1]
        F.append(list(range(len(V), len(V) + len(keep))))
        for k in keep: V.append((x[k][0], -x[k][2], x[k][1])); UV.append((p[k][3] / uvn, 1 - p[k][4] / uvn)); C.append(s)
    me = bpy.data.meshes.new(kind); me.from_pydata(V, [], F)
    u = me.uv_layers.new(name="uv"); u.data.foreach_set("uv", np.array(UV).ravel())
    c = me.color_attributes.new("shade", "FLOAT_COLOR", "CORNER"); c.data.foreach_set("color", np.repeat(np.array(C)[:, None], 4, 1).ravel())
    me.materials.append(mat); ob = bpy.data.objects.new(kind, me); bpy.context.scene.collection.objects.link(ob); return X


def weapon(which, M_of, time=0.0, glow=True):
    path, skin, gtex = SETS[which]
    parts, place, grip = load(path, time)
    M = M_of(place_m(place), grip)
    mats = {"body": material("body", skin), "glow": material("glow", gtex)}
    box = []
    for kind, P, N in parts:
        if kind == "glow" and not glow: continue
        X = add(kind, P, N, M, mats[kind], lift=.0009 if kind == "glow" else .0003)
        if kind == "body": box.append(X.reshape(-1, 3))
    if which == "after": fire(M, time)
    return np.concatenate(box)


def fire(M, time):
    """fire_quads.txt with one frame of our stand-in for the game's fire sprite (3 ticks a frame), full bright, cutout."""
    rows = [l.split() for l in open(f"{OUT}/model/fire_quads.txt") if l.startswith("fire")]
    for sp in (0, 1):
        im = Image.open(f"{OUT}/model/standin_fire_{sp}.png"); n = im.height // 16; f = int(time / 3) % n
        p = os.path.join(TMP, f"fire_{sp}_{f}.png"); im.crop((0, f * 16, 16, f * 16 + 16)).save(p)
        v = np.array([r[2:] for r in rows if int(r[1]) == sp], float)
        add("fire", v[:, :20].reshape(-1, 4, 5), v[:, 20:], M, material("fire", p), 16.0, .0003)


def shoot(name, eye, target, height, w, h, persp=None):
    from mathutils import Vector
    sc = bpy.context.scene
    b = lambda p: Vector((p[0], -p[2], p[1]))
    cam = bpy.data.cameras.new("c"); ob = bpy.data.objects.new("c", cam); sc.collection.objects.link(ob); sc.camera = ob
    ob.location = b(eye); ob.rotation_euler = (b(target) - b(eye)).to_track_quat("-Z", "Y").to_euler()
    if persp: cam.sensor_fit = "VERTICAL"; cam.angle = math.radians(persp); cam.clip_start = .02
    else: cam.type = "ORTHO"; cam.ortho_scale = height * max(1, w / h)
    k = .5 if FAST else 1
    sc.render.resolution_x, sc.render.resolution_y = int(w * k), int(h * k)
    p = os.path.join(TMP, name + ".png"); sc.render.filepath = p; bpy.ops.render.render(write_still=True)
    bpy.data.objects.remove(ob); return Image.open(p).convert("RGB")


# ---------------------------------------------------------------- the figure
SKIN = f"{A}/textures/entity/gacha/ember_archmage.png"
def cube(u, v, x, y, z, w, h, d, g=0.0):
    x0, y0, z0, x1, y1, z1 = x - g, y - g, z - g, x + w + g, y + h + g, z + d + g
    f = [((-1, 0, 0), [(x0, y1, z1), (x0, y1, z0), (x0, y0, z0), (x0, y0, z1)], (u, v + d, d, h)), ((0, 0, -1), [(x0, y1, z0), (x1, y1, z0), (x1, y0, z0), (x0, y0, z0)], (u + d, v + d, w, h)),
         ((1, 0, 0), [(x1, y1, z0), (x1, y1, z1), (x1, y0, z1), (x1, y0, z0)], (u + d + w, v + d, d, h)), ((0, 0, 1), [(x1, y1, z1), (x0, y1, z1), (x0, y0, z1), (x1, y0, z1)], (u + 2 * d + w, v + d, w, h)),
         ((0, -1, 0), [(x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1)], (u + d, v, w, d)), ((0, 1, 0), [(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], (u + d + w, v, w, d))]
    P, N = [], []
    for n, q, (a, b, ww, hh) in f:
        P.append([(*p, *t) for p, t in zip(q, ((a, b + hh), (a + ww, b + hh), (a + ww, b), (a, b)))]); N.append(n)
    return np.array(P, float), np.array(N, float)


ENT = S(-1, -1, 1) @ T(0, -1.501, 0)                        # LivingEntityRenderer: model space (y down, sixteenths) to the world, the feet on y = 0
ARM = Rax((1, 0, 0), -18)                                   # HumanoidModel's ITEM pose
def figure():
    m = material("body", SKIN)
    limbs = [((0, 0, 0), np.eye(4), (0, 0, -4, -8, -4, 8, 8, 8), (32, 0)), ((0, 0, 0), np.eye(4), (16, 16, -4, 0, -2, 8, 12, 4), (16, 32)), ((-5, 2, 0), ARM, (40, 16, -3, -2, -2, 4, 12, 4), (40, 32)),
             ((5, 2, 0), Rax((1, 0, 0), 4), (32, 48, -1, -2, -2, 4, 12, 4), (48, 48)), ((-1.9, 12, 0), Rax((1, 0, 0), 6), (0, 16, -2, 0, -2, 4, 12, 4), (0, 32)), ((1.9, 12, 0), Rax((1, 0, 0), -6), (16, 48, -2, 0, -2, 4, 12, 4), (0, 48))]
    for piv, R, c, over in limbs:
        M = ENT @ S(1 / 16) @ T(*piv) @ R
        for (u, v), g in ((c[:2], 0), (over, .5 if c[0] == 0 and c[1] == 0 else .25)):
            P, N = cube(u, v, *c[2:], g); add("body", P, N, M, m, 64.0)


def in_hand(pm, grip, d=DISP):
    R = Rax((1, 0, 0), d["rotation"][0]) @ Rax((0, 1, 0), d["rotation"][1]) @ Rax((0, 0, 1), d["rotation"][2])
    D = T(*[t / 16 for t in d["translation"]]) @ R @ S(d["scale"][0]) @ T(-.5, -.5, -.5)
    hand = np.linalg.inv(D)[:3, 3]                          # GripMath.handPoint: the point of the unit cube at the hand
    g = (pm @ np.array([*grip, 1]))[:3]
    H = ENT @ S(1 / 16) @ T(-5, 2, 0) @ ARM @ S(16) @ Rax((1, 0, 0), -90) @ Rax((0, 1, 0), 180) @ T(1 / 16, .125, -.625)
    return H @ D @ T(*(hand - g)) @ pm


FP = json.load(open(f"{A}/models/item/{ID}.json"))["display"]["firstperson_righthand"]
def first_person(pm, grip, box, d=FP):
    """GripState / GripMath.firstPersonTarget, firstPersonShare and OversizeGuard for the right hand; camera space (x right, y up, -z ahead)."""
    R = Rax((1, 0, 0), d["rotation"][0]) @ Rax((0, 1, 0), d["rotation"][1]) @ Rax((0, 0, 1), d["rotation"][2])
    D = T(.56, -.52, -.72) @ T(*[t / 16 for t in d["translation"]]) @ R @ S(d["scale"][0]) @ T(-.5, -.5, -.5)
    anchor = (T(.56, -.52, -.72) @ T(1.13 / 16, .2, 1.13 / 16) @ R @ S(.68) @ T(-.5, -.5, -.5) @ np.array([.25, .25, .5, 1]))
    g = (pm @ np.array([*grip, 1]))[:3]
    delta = (np.linalg.inv(D) @ anchor)[:3] - g
    lo, hi = box.min(0), box.max(0)
    cs = np.array([[(lo, hi)[i >> k & 1][k] for k in range(3)] + [1] for i in range(8)]); tip = np.array([(lo[0] + hi[0]) / 2, hi[1], (lo[2] + hi[2]) / 2, 1])
    def ok(s):
        M = D @ T(*(delta * s)) @ pm; t = M @ tip
        return (cs @ M.T)[:, 2].max() <= -.16 and -t[2] >= .16 and abs(t[1]) <= .92 * math.tan(math.radians(35)) * -t[2] and abs(t[0]) <= 1.32 * -t[2]
    k = 1.0 if ok(1) else next((s / 200 for s in range(200, -1, -1) if ok(s / 200)), 0.0) if ok(0) else 0.0
    app = (hi[1] - lo[1]) * np.linalg.norm(pm[:3, 0]) * d["scale"][0]; f = max(.4, min(1, 1.725 / app)) if app > 1.725 else 1
    at = g + delta * k
    print("first person: share of the grip shift", k, "oversize factor", round(f, 3), "tip in view", ok(k))
    return D @ T(*at) @ S(f) @ T(*-at) @ T(*(delta * k)) @ pm


def upright(pm, grip):                                     # apparent size: 1 unit = 1 block in the hand
    s = np.linalg.norm(pm[:3, 0]) * DISP["scale"][0]
    return S(s) @ T(*-grip)


F = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 15) if os.path.exists("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf") else ImageFont.load_default(15)
def sheet(rows, path, titles):
    W = max(sum(i.width for _, i in r) + 6 * (len(r) - 1) for r in rows); H = sum(r[0][1].height + 30 for r in rows)
    out = Image.new("RGB", (W, H), (8, 8, 12)); d = ImageDraw.Draw(out); y = 0
    for r, t in zip(rows, titles):
        d.text((8, y + 6), t, fill=(240, 226, 200), font=F); y += 30; x = 0
        for lab, i in r:
            out.paste(i, (x, y)); d.text((x + 8, y + 6), lab, fill=(230, 230, 235), font=F); x += i.width + 6
        y += r[0][1].height
    out.save(path, optimize=True)


if __name__ == "__main__":
    note = "offline Blender render of the mesh file, not the game"
    NAMES = (("before", "ORIGINAL: the staff now in the mod"), ("draft", "FIRST DRAFT: emberwake_staff"), ("after", "NEW: emberwake_staff_v2; stand-in fire"))
    if "views" in sys.argv:                                   # upright, all three at one scale, lined up on the point the hand holds
        rows = []; NAMES = NAMES[2:] if "new" in sys.argv else NAMES
        for w, _ in NAMES:
            reset(); weapon(w, upright, 11); r = []
            for lab, yaw, pit in (("front", 0, 0), ("three-quarter", 38, 12), ("side", 90, 0)):
                a, p = math.radians(yaw), math.radians(pit); d = np.array([math.sin(a) * math.cos(p), math.sin(p), math.cos(a) * math.cos(p)])
                c = np.array([0, .39, 0]); r.append((lab, shoot(f"{w}_{lab}", c + d * 6, c, 2.7, 330, 900)))
            c = np.array([0, 1.16, 0]); r.append(("head, close", shoot(w + "_head", c + np.array([.42, .2, .88]) * 6, c, .88, 900, 900))); rows.append(r)
        sheet(rows, f"{TMP}/new.png" if "new" in sys.argv else f"{OUT}/before_after.png", [f"{t} ({note})" for _, t in NAMES])
    if "hand" in sys.argv:
        rows = []
        for w, _ in NAMES[::2]:
            reset(); figure(); weapon(w, in_hand, 11); r = []
            for lab, d in (("in hand, front", (0, .08, -1)), ("in hand, three-quarter", (-.65, .15, -.75)), ("in hand, side", (-1, .06, 0.0001)), ("in hand, back", (.5, .2, .85))):
                c = np.array([0, 1.12, 0 if "front" in lab else -.55]); r.append((lab, shoot(f"{w}_{lab[9:]}", c + np.array(d) * 7, c, 2.3, 600, 600)))
            c = np.array([.37, .82, -.3])
            for lab, d in (("the hand, close, from outside", (.85, .3, -.45)), ("the hand, close, from behind", (.5, .35, .8))): r.append((lab, shoot(w + "_hand", c + np.array(d) * 6, c, .8, 600, 600)))
            rows.append(r)
        fp = []
        for w, lab in (("before", "ORIGINAL, first person"), ("after", "NEW, first person, item model unchanged")):
            parts, _, _ = load(SETS[w][0], 0); b = np.concatenate([P[..., :3].reshape(-1, 3) for k, P, _ in parts[:1]])
            reset(); weapon(w, lambda pm, g: first_person(pm, g, b), 11)
            fp.append((lab, shoot("fp_" + w, np.array([0, 0, 0.]), np.array([0, 0, -1.]), 0, 1066, 600, persp=70)))
        sheet(rows + [fp], f"{OUT}/in_hand.png", [f"{t}; same figure, same pose, same scale ({note})" for _, t in NAMES[::2]] + [f"First person, vanilla 70 degree view, arm and hand sway not drawn ({note})"])
    if "gif" in sys.argv:                                     # 12 s = 240 ticks: one full turn of the runes, ten rounds of the fire, so it loops cleanly
        fr = []; N = 80
        for k in range(N):
            reset(); weapon("after", upright, k * 3); c = np.array([0, 1.15, 0]); im = shoot("g", c + np.array([.42, .2, .88]) * 6, c, .92, 720 if FAST else 360, 720 if FAST else 360)
            d = ImageDraw.Draw(im); d.text((6, im.height - 20), "offline render, stand-in fire", fill=(170, 170, 180), font=F)
            fr.append(im)
        pal = fr[0].quantize(96); fr = [i.quantize(palette=pal, dither=0) for i in fr]
        fr[0].save(f"{OUT}/moving.gif", save_all=True, append_images=fr[1:], duration=150, loop=0)
