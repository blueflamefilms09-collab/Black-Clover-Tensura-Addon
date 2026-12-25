"""Equip and dismiss film of one Djinn set: blender -b -P film.py -- <djinn> <old|new> <new set dir> <out dir> [frame ...]. Offline preview, not the game.

old = DjinnArmorLayer.assembled and part() as they are in 7.44.0 (pieces only: the game also sends a burst and particles). new = the proposal. Time is in game ticks (20 a second)."""
import math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bpy
import stage as s
from mathutils import Vector

did, mode, newdir, out, *only = sys.argv[sys.argv.index("--") + 1:]
NEW = mode == "new"
HALF, FULL, OFF, END = 10, 46, 134, 176
FPT = 1.5                                                                        # 30 frames a second
sc = s.reset(640, 720)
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

# ---------------------------------------------------------------- the pieces
P = {}
def get(piece, tag=""):
    P[piece + tag] = s.load_piece(pre + did, piece, body, glow, root)
for p in list(s.PLACE) + ["wing_in_l", "wing_in_r", "wing_out_l", "wing_out_r", "backdrop"]: get(p)
if NEW:
    for k in range(8): get("drum", str(k))


def draw(piece, m, f, scale=1., alpha=1., heat=0., gl=1.):
    for o in P[piece]:
        add = o.name.split(".")[0].endswith("_2")
        s.put(o, m, f, scale, (alpha * gl if add else alpha) if scale > .01 else 0, (heat * .55, heat * .8, heat), add)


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
        draw(p, s.pose(limb, t, up(t)) @ s.T(*(c * off for c in d)) @ s.S(max(k, 1e-4)), f, 1 if k else 0, al, gl=gl)
    a = assembled(3, 8, t)
    al, o, on = (a if a > 0 else 1 + a), ((1 - a) ** 2 if a > 0 else a * a * 1.4), a != 0
    beat = math.sin(t * .12) * 7
    for side, c in ((1, "l"), (-1, "r")):
        m1, m2 = wing(side, 36 + beat, 20 - beat * .35, 62 - beat * .6, o)
        draw("wing_in_" + c, m1, f, on, al, gl=gl); draw("wing_out_" + c, m2, f, on, al, gl=gl)
    draw("backdrop", s.T(0, -2 - .5 * math.sin(t * .08), 5.5 + o * 12) @ s.R("Z", t * .6), f, on, al, gl=gl)


# ---------------------------------------------------------------- the new one
STRIKE = FULL + 7                                                                # the bolt lands on the raised fist
ON = {"pauldron_r": HALF + 3, "vambrace_r": HALF + 6, "gauntlet_r": HALF + 9, "crest": HALF + 12, "chest": STRIKE + 2, "pauldron_l": STRIKE + 4, "vambrace_l": STRIKE + 6, "gauntlet_l": STRIKE + 8, "belt": STRIKE + 5,
      "greave_r": STRIKE + 8, "greave_l": STRIKE + 10, "helm": STRIKE + 11, "ears": STRIKE + 13, "horn_l": STRIKE + 15, "horn_r": STRIKE + 15}
WINGS, WHEEL, DRUMS = STRIKE + 13, STRIKE + 11, STRIKE + 16
# off: from the edge of the body to the fist, the arm that holds the vessel last
GO = {"horn_l": 7, "horn_r": 7, "ears": 8, "greave_l": 8, "greave_r": 10, "helm": 11, "gauntlet_l": 10, "vambrace_l": 12, "pauldron_l": 14, "belt": 14, "chest": 17, "crest": 18, "pauldron_r": 20, "vambrace_r": 22, "gauntlet_r": 24}


def fist(t): return s.pose("armR", t, up(t)) @ s.T(-1, 11, 0)


def new(t, f):
    gl = .85 + .15 * math.sin(t * .12)
    hand = fist(t).translation
    for p, (limb, *_r) in s.PLACE.items():
        base = s.pose(limb, t, up(t))
        k, heat, m = 1., 0., base
        x = (t - ON[p]) / 6
        if x <= 0: k = 0.
        elif x < 2.2:
            heat = clamp(1.25 - x * .6) ** 2                                             # it arrives white-hot and cools into metal
            if x < 1: k = 1.45 - .45 * back(x)                                       # clamps on from outside, bounces once
        y = (t - OFF - GO[p]) / 6
        if y > -.7: heat = max(heat, clamp(y + .7) * 1.2)
        if y > 0:
            e = clamp(y) ** 2                                                    # it turns to light and is pulled into the fist
            k = (1 - e) if y < 1 else 0.
            loc = base.translation.lerp(hand, e) + Vector((0, -7 * math.sin(math.pi * e), 0))
            m = s.Matrix.Translation(loc) @ base.to_3x3().to_4x4() @ s.R("Y", 200 * e)
        draw(p, m @ s.S(max(k, 1e-4)), f, 1 if k > .01 else 0, 1, heat, gl)
    o, c = back(clamp((t - WINGS) / 14)), clamp((t - OFF) / 9) ** 2                 # wings: furled behind the back, thrown open; furl again
    op, on = o * (1 - c), t > WINGS and t < OFF + 11
    heat = clamp(1 - (t - WINGS) / 14) ** 2 + c
    beat = math.sin(t * .12) * 7 * clamp((t - WINGS - 14) / 10)
    for side, ch in ((1, "l"), (-1, "r")):
        m1, m2 = wing(side, -62 + 98 * op + beat, 74 - 54 * op, 150 - 88 * op - beat * .6)
        k = min(1, (t - WINGS) / 4) * (1 - clamp((t - OFF - 7) / 4)) if on else 0
        draw("wing_in_" + ch, m1 @ s.S(max(k, 1e-4)), f, on, 1, heat, gl); draw("wing_out_" + ch, m2 @ s.S(max(k, 1e-4)), f, on, 1, heat, gl)
    x, y = clamp((t - WHEEL) / 9), clamp((t - OFF - 10) / 8)
    turn = 22.5 + 300 * (1 - ease(x)) + max(0, t - WHEEL) * .6 - 260 * y * y
    k = back(x) * (1 - y * y) if t > WHEEL and y < 1 else 0
    wheel = s.T(0, -3 - .5 * math.sin(t * .08), 6.5) @ s.R("Z", turn) @ s.S(max(k, 1e-4))
    draw("backdrop", wheel, f, k > .01, 1, clamp(1 - (t - WHEEL) / 12) ** 2 + y, gl)
    for i in range(8):
        x, y = (t - DRUMS - i * 1.6) / 5, (t - OFF - (7 - i) * 1.1) / 4              # the drums are struck round the wheel, and go out the other way round
        k = 0 if x <= 0 or y >= 1 else (1.7 - .7 * back(clamp(x))) * (1 - clamp(y))
        hit = clamp(1 - ((t - DRUMS - i * 1.6) % 48) / 7) if x > 0 else 0          # afterwards a beat walks round them
        draw("drum" + str(i), wheel @ s.R("Z", i * 45) @ s.T(0, -14.6, 0) @ s.S(max(k, 1e-4)) @ s.T(0, 14.6, 0), f, k > .01, 1, hit ** 2 + clamp(y), .35 + .75 * hit)


# ---------------------------------------------------------------- the lightning, all solid 3D
hot, blue = s.material("hot", rgb=(.8, .92, 1), additive=True, strength=1.5), s.material("blue", rgb=(.12, .38, 1), additive=True, strength=.9)
rnd = random.Random(4)


def zig(name, a, b, n, amp, w, mat):
    a, b = Vector(a), Vector(b)
    pts = [a.lerp(b, i / n) + (Vector((rnd.uniform(-amp, amp), rnd.uniform(-amp, amp) * .3, rnd.uniform(-amp, amp))) if 0 < i < n else Vector()) for i in range(n + 1)]
    qs = []
    for p, q in zip(pts, pts[1:]):
        d = (q - p).normalized()
        u = d.cross(Vector((0, 0, 1)) if abs(d.z) < .9 else Vector((1, 0, 0))).normalized() * w
        v = d.cross(u).normalized() * w
        r = [(p + x * u + y * v, q + x * u + y * v) for x, y in ((-1, -1), (1, -1), (1, 1), (-1, 1))]
        qs += [[(*r[i][0], 0, 0), (*r[(i + 1) % 4][0], 0, 0), (*r[(i + 1) % 4][1], 0, 0), (*r[i][1], 0, 0)] for i in range(4)]
    return s.quad_object(name, qs, mat)


FX = []                                                                          # (object, t -> (matrix, scale, alpha))
def flash(o, spans, m=lambda t: s.T(0, 0, 0)): FX.append((o, lambda t: (m(t), 1, next((1 - .55 * (t - a) / (b - a) for a, b in spans if a <= t < b), 0))))


def effects():
    top = fist(STRIKE).translation
    for i, (t0, t1) in enumerate(((0, 1.4), (1.4, 2.6), (3.2, 4.6), (4.6, 6))):         # four bolts in a row: the same strike flickering
        sky = (top.x + rnd.uniform(-16, 16), -130, top.z + rnd.uniform(-10, 10))
        for w, mt in ((.55, hot), (1.5, blue)):
            st = rnd.getstate(); o = zig("sky", sky, top, 16, 4.5, w * (1 if i < 2 else .7), mt)
            if mt is hot: rnd.setstate(st)
            flash(o, [(STRIKE + t0, STRIKE + t1)])
        mid = Vector(sky).lerp(top, .55)
        flash(zig("branch", mid, mid + Vector((rnd.choice((-1, 1)) * 26, 24, 8)), 5, 4, .4, hot), [(STRIKE + t0, STRIKE + t1)])
    for t0, t1, n in ((HALF + 1, HALF + 14, 9), (STRIKE + 1, STRIKE + 32, 30), (OFF + 2, OFF + 28, 20)):     # short arcs crawling over the body
        for i in range(n):
            a = t0 + (t1 - t0) * i / n
            if t0 == HALF + 1: A = s.pose("armR", a, up(a)) @ Vector((-3.6, rnd.uniform(-3, 9), -3)); B = A + Vector((rnd.uniform(-2, 3), 6, rnd.uniform(-1, 4)))
            else:
                th, y = rnd.uniform(0, 6.28), rnd.uniform(-9, 20)
                A = Vector((math.cos(th) * 7, y, math.sin(th) * 5)); B = Vector((math.cos(th + .8) * 7.5, y + rnd.uniform(-7, 7), math.sin(th + .8) * 5.5))
            flash(zig("arc", A, B, 4, 1.4, .22, hot), [(a, a + 1.7)])
    ring = lambda n, r0, r1, h: [(s.R("Y", k * 360 / n), r0, r1, h) for k in range(n)]
    star = []                                                                    # the sigil: an eight-point star and two rings of bars on the ground
    for k in range(8): star.append((s.R("Y", k * 45 + 22.5) @ s.T(9.2, 0, 0) @ s.R("Y", 34), (-7.5, -.25, -.35, 7.5, .25, .35))); star.append((s.R("Y", k * 45 + 22.5) @ s.T(9.2, 0, 0) @ s.R("Y", -34), (-7.5, -.25, -.35, 7.5, .25, .35)))
    for r in (17, 20):
        for k in range(24): star.append((s.R("Y", k * 15) @ s.T(0, 0, r), (-r * .125, -.25, -.3, r * .125, .25, .3)))
    def bars(name, items, mat):
        o = None; objs = []
        for m, b in items:
            q = boxes(name, [b], mat); q.data.transform(m); objs.append(q)
        me = objs[0].data
        import bmesh
        bm = bmesh.new()
        for q in objs: bm.from_mesh(q.data)
        for q in objs[1:]: bpy.data.objects.remove(q)
        bm.to_mesh(me); bm.free()
        return objs[0]
    sig = bars("sigil", star, blue)
    def sigil(t):
        a = max(clamp((t - FULL) / 5) * (1 - clamp((t - STRIKE - 24) / 10)), clamp((t - OFF) / 4) * (1 - clamp((t - OFF - 28) / 5)) * .8)
        return s.T(0, 23.4, 0) @ s.R("Y", t * 3), .4 + .6 * back(clamp((t - FULL) / 6)) if t < OFF else 1 - .85 * clamp((t - OFF - 22) / 8), a * 1.6
    FX.append((sig, sigil))
    shock = bars("shock", [(s.R("Y", k * 15) @ s.T(0, 0, 10), (-1.32, -.3, -.3, 1.32, .3, .3)) for k in range(24)], hot)
    FX.append((shock, lambda t: (s.T(0, 22.8, 0), .4 + 4.2 * ease(clamp((t - STRIKE) / 12)), (1 - clamp((t - STRIKE) / 12)) * (t >= STRIKE))))
    for i in range(46):                                                          # square sparks thrown by the strike; and by the last one in the fist
        late = i >= 34
        t0, o0 = (OFF + 30, None) if late else (STRIKE, (top.x * .4, 2, 0))
        v = Vector((rnd.uniform(-1, 1), rnd.uniform(-1.5, -.2), rnd.uniform(-1, 1))) * (1.3 if late else 2.4)
        z = rnd.uniform(.25, .7)
        o = boxes("spark", [(-z, -z, -z, z, z, z)], hot if i % 2 else blue)
        def spark(t, v=v, t0=t0, o0=o0):
            a = t - t0; p = Vector(o0 if o0 else fist(t0).translation) + v * a + Vector((0, .09 * a * a, 0))
            p.y = min(p.y, 23.6)
            return s.T(*p) @ s.R("Y", a * 25), 1 - clamp(a / 16), 1. if 0 <= a < 16 else 0.
        FX.append((o, spark))
    ball = boxes("ball", [(-1.6, -1.6, -1.6, 1.6, 1.6, 1.6)], hot)
    FX.append((ball, lambda t: (fist(t) @ s.R("Z", t * 23) @ s.R("X", t * 17), clamp((t - OFF - 6) / 14) * 1.5 * (1 - clamp((t - OFF - 28) / 3)) + .8 * clamp((t - FULL - 1) / 5) * (t < STRIKE), 1.)))


if NEW: effects()
cam = s.camera(yaw=28, dist=126, height=16, target_z=-5)
aim = Vector((0, 0, -5))
last = int(END * FPT)
frames = [int(x) for x in only] or range(last)
for f in frames:
    t = f / FPT
    for limb, o in who: s.put(o, s.pose(limb, t, up(t)), f)
    (new if NEW else old)(t, f)
    for o, fn in FX:
        m, k, a = fn(t)
        s.put(o, m, f, k if a > .01 else 0, a, additive=True)
    turn = clamp((t - FULL - 42) / 40)
    yaw = math.radians(28 + 360 * (turn * turn * (3 - 2 * turn)))
    shake = (lambda q: Vector((math.sin(t * 9) * q, 0, math.cos(t * 11) * q)))(1.1 * clamp(1 - (t - STRIKE) / 7) if NEW and t >= STRIKE else 0)
    cam.location = Vector((-math.sin(yaw) * 126, -math.cos(yaw) * 126, 11)) + shake
    cam.rotation_euler = (aim - cam.location + shake).to_track_quat("-Z", "Y").to_euler()
    cam.keyframe_insert("location", frame=f); cam.keyframe_insert("rotation_euler", frame=f)
os.makedirs(out, exist_ok=True)
for f in frames:
    sc.frame_set(f)
    sc.render.filepath = os.path.join(out, f"{mode}_{f:04d}.png")
    bpy.ops.render.render(write_still=True)
