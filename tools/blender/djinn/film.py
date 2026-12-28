"""Equip and dismiss film of one Djinn set: blender -b -P film.py -- <djinn> <old|new> <new set dir> <out dir> [frame ...]. Offline preview, not the game.

old = DjinnArmorLayer.assembled and part() as they are in 7.44.0 (pieces only: the game also sends a burst and particles). new = the proposal. Time is in game ticks (20 a second)."""
import math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bpy
import stage as s
from mathutils import Vector

did, mode, newdir, out, *only = sys.argv[sys.argv.index("--") + 1:]
NEW = mode == "new"
LATER = did not in ("baal", "vinea")                                             # from Amon on: a flight between the turn and the dismissal, remade weapons
HALF, FULL, OFF, END = (62, 142, 390, 432) if LATER else (10, 46, 134, 176)      # from Amon on all four stages of the mod: the little Djinn, the weapon and the Half Equip, the Full Equip, the Extreme Magic
TINY_IN, TINY_CAST, FLY, CHARGE, BLAST = 6, 32, (228, 290), 300, 338
HEAT = (.55, .8, 1)                                                              # the colour of a piece that has just arrived
FPT = 1 if LATER else 1.5                                                                        # 30 frames a second
sc = s.reset(*((540, 600) if LATER else (640, 720)))
if LATER: sc.eevee.taa_render_samples, sc.eevee.use_shadows = 4, False
tx = os.path.join(s.ASSETS, "textures", "entity", "djinn")
root, pre, a, g = (newdir, "n_", os.path.join(newdir, did + "_n_armor.png"), os.path.join(newdir, did + "_n_armor_glow.png")) if NEW else (s.ASSETS, "u_", os.path.join(tx, did + "_u_armor.png"), os.path.join(tx, did + "_u_armor_glow.png"))
body, glow = s.material("b", bpy.data.images.load(a)), s.material("g", bpy.data.images.load(g), additive=True, strength=.95)
ease = lambda x: 1 - (1 - x) ** 3
clamp = lambda x: max(0., min(1., x))
back = lambda x: 1 + 2.7 * (x - 1) ** 3 + 1.7 * (x - 1) ** 2                        # overshoots, then settles


def boxes(name, bs, mat):
    qs = []
    for x0, y0, z0, x1, y1, z1 in bs:
        P = lambda *i: [((x0, x1)[i[k]], (y0, y1)[i[k + 1]], (z0, z1)[i[k + 2]], 0, 0) for k in range(0, 12, 3)]
        qs += [P(0,0,0, 1,0,0, 1,1,0, 0,1,0), P(1,0,1, 0,0,1, 0,1,1, 1,1,1), P(0,0,1, 0,0,0, 0,1,0, 0,1,1), P(1,0,0, 1,0,1, 1,1,1, 1,1,0), P(0,0,1, 1,0,1, 1,0,0, 0,0,0), P(0,1,0, 1,1,0, 1,1,1, 0,1,1)]
    return s.quad_object(name, qs, mat)


# ---------------------------------------------------------------- the body, the ground
def up(t):
    r = lambda t0, i, h, o: ease(clamp((t - t0) / i)) * (1 - ease(clamp((t - t0 - i - h) / o)))
    return max(r(HALF - 2, 5, 3, 8) * .55, r(FULL - 2, 6, 8, 12), (r(OFF - 1, 6, 22, 9) * .9) if NEW else 0)
skin, hair, eye, cloth, floor = (s.material(n, rgb=c) for n, c in (("skin", (.38, .2, .12)), ("hair", (.045, .03, .05)), ("eye", (.5, .7, .9)), ("cloth", (.075, .075, .1)), ("floor", (.055, .06, .075))))
who = [(l, boxes(l, [b], skin if l == "head" else cloth)) for l, b in s.LIMBS.items()]
who += [("head", boxes("hair", [(-4.2, -8.3, -4.2, 4.2, -6, 4.2), (-4.2, -6, .5, 4.2, -.6, 4.2)], hair)), ("head", boxes("eyes", [(-3, -4.4, -4.15, -1, -3.2, -4), (1, -4.4, -4.15, 3, -3.2, -4)], eye)),
        ("armR", boxes("hr", [(-3.02, 7, -2.02, 1.02, 10.05, 2.02)], skin)), ("armL", boxes("hl", [(-1.02, 7, -2.02, 3.02, 10.05, 2.02)], skin))]
s.put(boxes("floor", [(-400, 24.1, -400, 400, 25, 400)], floor), s.T(0, 0, 0), 0)

def pose(limb, t): return s.pose(limb, t, up(t))


# ---------------------------------------------------------------- the pieces
P = {}
def get(piece, tag=""):
    P[piece + tag] = s.load_piece(pre + did, piece, body, glow, root)
for p in list(s.PLACE) + ["wing_in_l", "wing_in_r", "wing_out_l", "wing_out_r", "backdrop"]: get(p)
if NEW:
    if os.path.exists(os.path.join(root, "djinn", pre + did, "drum.txt")):
        for k in range(8): get("drum", str(k))
if LATER:
    for n in os.listdir(os.path.join(root, "djinn", pre + did)):                  # pieces of its own: a cloak, a tail, a gong
        if n[:-4] not in (*P, "feather", "petal"): get(n[:-4])     # those two are drawn many times: their act loads them
P["weapon"] = s.load_weapon(did, 1.03, os.path.join(newdir, "weapons") if LATER and NEW else None)


def draw(piece, m, f, scale=1., alpha=1., heat=0., gl=1.):
    for o in P[piece]:
        add = o.name.split(".")[0].endswith("_2")
        s.put(o, m, f, scale, (alpha * gl if add else alpha) if scale > .01 else 0, tuple(heat * c for c in HEAT), add)


def assembled(minp, delay, t):
    """DjinnArmorLayer.assembled, with the phases of this film (off, half, full, off)."""
    ph, prev, since = (0, 3, OFF) if t >= OFF else (3, 2, FULL) if t >= FULL else (2, 0, HALF) if t >= HALF else (0, 0, 0)
    if ph >= minp: return 1. if prev >= minp else clamp((t - since - delay) / 8)
    if prev >= minp:
        p = (t - since - delay * .5) / 12
        return 0. if p >= 1 else -max(.001, clamp(p))
    return 0.


def wing(side, lift, sweep, bend, out=0.):
    m = s.T(side * 1.8, 3, 2.6 + out * 10) @ s.R("Y", -side * sweep) @ s.R("Z", -side * lift)
    return m, m @ s.T(side * 11, 0, 0) @ s.R("Z", side * bend)


def old(t, f):
    gl = .85 + .15 * math.sin(t * .12)
    for p, (limb, minp, delay, d) in s.PLACE.items():
        a = assembled(minp, delay, t)
        if a > 0: off, al, k = (1 - a) ** 2, a, .85 + .15 * a
        elif a < 0: off, al, k = a * a * 1.4, 1 + a, 1 - .25 * a
        else: off, al, k = 0, 0, 0
        draw(p, pose(limb, t) @ s.T(*(c * off for c in d)) @ s.S(max(k, 1e-4)), f, 1 if k else 0, al, gl=gl)
    a = assembled(2, 0, t)
    draw("weapon", weapon(t) @ s.S(max(.85 + .15 * a if a > 0 else 1 - .25 * a, 1e-4)), f, a != 0, a if a > 0 else 1 + a, gl=gl)
    a = assembled(3, 8, t)
    al, o, on = (a if a > 0 else 1 + a), ((1 - a) ** 2 if a > 0 else a * a * 1.4), a != 0
    beat = math.sin(t * .12) * 7
    for side, c in ((1, "l"), (-1, "r")):
        m1, m2 = wing(side, 36 + beat, 20 - beat * .35, 62 - beat * .6, o)
        draw("wing_in_" + c, m1, f, on, al, gl=gl); draw("wing_out_" + c, m2, f, on, al, gl=gl)
    draw("backdrop", s.T(0, -2 - .5 * math.sin(t * .08), 5.5 + o * 12) @ s.R("Z", t * .6), f, on, al, gl=gl)


def weapon(t):
    """Held upright in the fist, whatever the arm does: the butt on the ground, the tip to the sky when it is raised."""
    return s.Matrix.Translation((pose("armR", t) @ s.T(-1, 10.5, -1)).translation) @ s.R("X", 4) @ s.R("Z", 180)


FX = []                                                                          # (object, t -> (matrix, scale, alpha))
if NEW: exec(compile("\n".join(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), n + ".py"), encoding="utf8").read() for n in (["act_kit", "tiny"] if LATER else []) + ["act_" + did]), "act_" + did, "exec"))      # the act: ON, new(t, f), effects(), and pose / weapon if it moves its own way


if NEW and LATER:
    for i, p in enumerate(("gauntlet_r", "vambrace_r", "pauldron_r", "crest")): ON[p] = HALF + (14 if did == "focalor" else 22) + i * 3          # the Half Equip: the weapon arm and the brow, long before the rest
if NEW: effects()
cam = s.camera(yaw=16, dist=160, height=16, target_z=-5)
aim = Vector((0, 0, 5 if LATER else 11)); DIST = 138 if LATER else 160
last = int(END * FPT)
frames = [int(x) for x in only] or range(last)
for f in frames:
    t = f / FPT
    for limb, o in who: s.put(o, pose(limb, t), f)
    (new if NEW else old)(t, f)
    if NEW and LATER: tiny(t, f)
    for o, fn in FX:
        m, k, a = fn(t)
        s.put(o, m, f, k if a > .01 else 0, a, additive="plain" not in o)
    turn = clamp((t - FULL - 42) / 40)
    up_, = (lift(t) * .8,) if LATER and NEW else (0,)
    near, far = (1 - smooth((t - HALF + 14) / 16), window(t, CHARGE, OFF - 10, 24, 16)) if NEW and LATER else (0, 0)    # close on the little Djinn, far back for the Extreme Magic
    dist, look = DIST - 78 * near + 120 * far, Vector((-7 * near, 0, 9 * near + 16 * far))
    yaw = math.radians(16 + (38 * math.sin(math.pi * clamp((t - FLY[0] - 8) / (FLY[1] - FLY[0] - 8))) if LATER else 0) + 360 * (turn * turn * (3 - 2 * turn)))
    shake = (lambda q: Vector((math.sin(t * 9) * q, 0, math.cos(t * 11) * q)))(1.1 * clamp(1 - (t - STRIKE) / 7) if NEW and t >= STRIKE else 0) + (Vector((math.sin(t * 9), 0, math.cos(t * 11))) * 2.6 * clamp(1 - (t - BLAST) / 14) if NEW and LATER and t >= BLAST else Vector())
    cam.location = Vector((-math.sin(yaw) * dist, -math.cos(yaw) * dist, 20 + up_ + 26 * far)) + look + shake
    cam.rotation_euler = (aim + look + Vector((0, 0, up_)) - cam.location + shake).to_track_quat("-Z", "Y").to_euler()
    cam.keyframe_insert("location", frame=f); cam.keyframe_insert("rotation_euler", frame=f)
os.makedirs(out, exist_ok=True)
for f in frames[int(os.environ.get("PART", 0))::int(os.environ.get("PARTS", 1))]:              # PART of PARTS: several processes share the pictures
    sc.frame_set(f)
    sc.render.filepath = os.path.join(out, f"{mode}_{f:04d}.png")
    bpy.ops.render.render(write_still=True)
