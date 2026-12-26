"""The three archers' bows, rebuilt (PREVIEW, nothing goes into src/). Modelled in Blender as a Python module (bpy), not by hand in the Blender window.
  <python with bpy, numpy, pillow> -B make_bows.py <out folder> [nightfalls_reach|first_feather|veilbow ...]
Mesh helpers, one-chart-per-face pixel skins and the export are those of weapons/veilbow_brokenbond/src_tools/build.py (read, not changed). The look rules are the weapon maker's: a wavy temper line, a lit edge,
a soft outline of light, a few sparks that circle, at most 1500 quads.
Mesh space (all three): y along the bow, +x = AWAY from the archer (back of the limbs), -x = string and archer. Everything meets in 0 0 0: the middle of the bow, of the grip (so of the fist) and the line of the arrow, which runs along x through
the emblem in front of the knuckles.  <id>.txt = strung, without the arrow; _nock.txt = the same with the arrow on the string; _full.txt = fully drawn. Every corner goes in a straight line from _nock to _full."""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); ART = os.environ.get("ART") or os.path.abspath(os.path.join(HERE, "..")); SRC = os.path.join(ART, "weapons", "veilbow_brokenbond", "src_tools", "build.py")
code = open(SRC, encoding="utf8").read(); old = '{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()'; assert old in code; code = code.replace(old, "DESIGNS[wid]()").replace("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/_archers/make_bows.py")
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(); K["BUDGET"] = 1500
bl, np, material, tag, box, rect, octa, grade, halo, aura_path, leaf, noise, ramp_chart = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "grade", "halo", "aura_path", "leaf", "noise", "ramp_chart"))
K["AURA"].update(dawn=(255, 214, 130), void=(150, 80, 255), star=(214, 180, 255))

STRING, NOCK, FULL, HORN, EYE = -8.0, 27.0, 30.0, 8.9, 11.4      # x of the string at rest; height of its ends; grip to string at full draw; height of the horns over and under the fist (it is 6.8 half high); x of the emblem the arrow comes out of
LIMB = [(1.6, 8.4), (4.8, 12.0), (5.6, 16.5), (2.8, 21.8), (-2.6, 25.2), (-7.2, 27.2)]

def up(ob, s, role="limb"):
    """everything is built for the upper limb; the lower one is its mirror image"""
    if s < 0: bl.move(ob, scale=(1, -1, 1)); bl.outward(ob)
    a = ob["along"]; tag(ob, (a[0], a[1] * s, a[2]), role); return ob
def temper(name, cols, glow, line=.60, wave=.09, grain=.5):
    """cols: night, dark, body, line, steel, edge. tt runs from the belly (0) to the lit edge (1); the wavy temper line and the edge give light"""
    def chart(c, r):
        t, P = c["tt"], c["P"]; y = np.abs(P[..., 1]); q = line + wave * np.sin(y * .62) + wave * .5 * np.sin(y * 1.37 + 1); st = max(.02, np.abs(np.diff(t, axis=1)).max() if t.shape[1] > 1 else 0, np.abs(np.diff(t, axis=0)).max() if t.shape[0] > 1 else 0)
        i = np.where(t < .16, 0, np.where(noise(P * [1, .4, 1], 1.0, 5) > .7, 1, 2)); i = np.where(t > q, 4, i); lit = np.abs(t - q) <= st * .5; i = np.where(lit, 3, i); e = t > 1 - st * 1.02; i = np.where(e, 5, i)
        flat = t.max() - t.min() < .05
        if flat: i = np.full(t.shape, 0 if t.mean() < .5 else 5); lit = lit & False; e = i == 5
        return r[i], glow * np.where(e, 1., np.where(lit, .75, 0))
    return material(name, cols, chart=chart)
def edge(name, path, m, w, z, flip=False, part="limb"):
    """a blade carried along a path: thick at the belly, thin and lit at the back (flip: the other way round)"""
    f = -1 if flip else 1; sec = [(.5 * f, -.36), (.5 * f, .36), (.02 * f, .5), (-.5 * f, .07), (-.5 * f, -.07), (.02 * f, -.5)]
    if flip: sec = sec[::-1]
    ob = bl.sweep(name, path, sec, m, scale=lambda t: (w(t), z(t)), part=part); a = ob.data.attributes.new("tt", "FLOAT", "POINT"); T = [0, 0, .5, 1, 1, .5][::-1 if flip else 1]
    for v in ob.data.vertices: a.data[v.index].value = T[v.index % 6]
    K["CURVE"][ob.name] = [Vector(p) for p in path]; ob["dens"] = 1.5; return tag(ob, (0, 1, 0))
def mirrored(ob, path, s):
    if s < 0: K["CURVE"][ob.name] = [Vector((p[0], -p[1], p[2])) for p in path]
    return up(ob, s)
def stone(name, c, r, l, m, axis=(0, 1, 0), **kw):
    """a small double pyramid"""
    d = Vector(axis).normalized(); a = d.orthogonal().normalized(); b = d.cross(a); c = Vector(c); R = lambda k, w: [c + d * k + a * w, c + d * k + b * w, c + d * k - a * w, c + d * k - b * w]
    return tag(grade(bl.loft(name, [R(-l, .06), R(0, r), R(l, .06)], m, caps=(False, False), part=name), lambda p: min(1, max(0, (p - c).dot(d) / l / 2 + .5))), tuple(d), **kw)
def feather(L, W, m, part):
    R = [bl.ring(y * L, rect(w * W, th), ox=o * W) for y, w, th, o in ((0, .8, .9, 0), (.3, 1., .8, 0), (.80, .96, .6, .02), (1., .16, .4, .40))]
    return grade(bl.loft(part, R, m, part=part), lambda p: min(1, max(0, p.y / L)))
def lay(ob, s, ang, at, tilt=0.):
    """ang = degrees the piece leans from +y towards +x"""
    bl.move(ob, rot=(0, tilt, 0)); bl.move(ob, tuple(at), (0, 0, -ang)); a = math.radians(ang); return up(tag(ob, (math.sin(a), math.cos(a), 0)), s)
def along(path, t):
    n = len(path) - 1; i = min(n - 1, int(t * n)); p = path[i].lerp(path[i + 1], t * n - i); d = path[min(n, i + 1)] - path[max(0, i)]; return p, math.degrees(math.atan2(d.x, d.y))
def orbit(gid, s, at, m, r=5.0, n=3, speed=2.2, size=.8):
    """sparks that circle the tip"""
    K["ORBITS"].append((gid, (at[0], at[1] * s, 0), (0, 1, 0), speed * s, 0.0))
    for k in range(n): a = 2 * math.pi * k / n + .5; stone("spark", (at[0] + r * math.cos(a), (at[1] + 1.8 * (k - 1)) * s, r * math.sin(a)), size, size * 1.7, m, orbit=gid, role="limb")
def string_and_arrow(light, head, tail, aura, shaft=None):
    for s in (1, -1):
        q = [Vector((STRING, NOCK * s, 0)), Vector((STRING, 0, 0))]; tag(bl.sweep("string", q, rect(.75, .75), light, part="string"), (0, 1, 0), "string")
        aura_path("string_aura", [q[0].lerp(q[1], x) for x in (0, .5, 1.)], .3, lambda t: 1.7, aura, .5, sides=("+", "-"), fade=.1, open_end=True, role="string")
    was = set(bpy.data.objects); a, b = STRING, STRING + 45
    tag(bl.sweep("arrow", [Vector((a, 0, 0)), Vector((b, 0, 0))], rect(1.25, 1.25), shaft or light, part="arrow"), (1, 0, 0), "arrow")
    R = lambda x, w: [Vector((x, w, 0)), Vector((x, 0, w)), Vector((x, -w, 0)), Vector((x, 0, -w))]
    tag(bl.loft("arrow_head", [R(b - 1, .5), R(b + 1.6, 2.9), R(b + 9.5, .08)], head, part="arrow"), (1, 0, 0), "arrow")
    for k in range(4): f = feather(8, 2.4, tail, "fletching"); bl.move(f, (0, 0, 0), (0, 0, 90 - 16)); bl.move(f, (0, -.2, 0)); bl.move(f, (a + 7.5, 0, 0), (90 * k + 45, 0, 0)); tag(f, (1, 0, 0), "arrow")
    aura_path("arrow_aura", [Vector((a + x * (b - a), 0, 0)) for x in (0, .3, .7, 1)], .6, 2.0, aura, .5, role="arrow", open_end=True); halo("head_halo", (b + 3, 0, 0), 6, aura, .35, role="arrow")
    for o in set(bpy.data.objects) - was: o["pull_only"] = True
def pull(f, flex=5.6, tip=27.0):
    """f = 0..1: the limbs bend toward the archer, the string runs straight from the bent tips to the fingers, the arrow slides back with it"""
    back = f * (FULL + STRING)
    def bent(x, y): t = min(1.25, abs(y) / tip); return x - f * flex * t ** 1.9, y * (1 - .06 * f * t)
    def fn(p, role):
        if role == "limb": return (*bent(p[0], p[1]), p[2])
        if role == "string": e = math.copysign(NOCK, p[1]); k = min(1., abs(p[1] / e)); X, Y = bent(STRING, e); return (X * k + (STRING - back) * (1 - k) + p[0] - STRING, Y * k, p[2])
        if role == "arrow": return (p[0] - back, p[1], p[2])
        return p
    return fn
def done(glow, blocks): return dict(height=1.2, place="0.92426 0.92426 225.000", gripxyz=(0., 0., 0.), glow=glow, stages={"_nock": pull(0.), "_full": pull(1.)}, grip=.5)
def grip(m, band, w=4.0): tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-HORN, 0, HORN)], octa(w, w, .28), m, part="grip")); [box("band", (.2, (HORN - 1.1) * s, 0), (5.2, 1.0, 5.2), band) for s in (1, -1)]
def guard(m, w=1.5, r=3.4):
    """from the horns forward round the knuckles to the eye the arrow comes out of; r = where it meets the emblem"""
    for s in (1, -1): p = bl.smooth_path([(2.6, (HORN - .2) * s, 0), (7.4, (HORN - .8) * s, 0), (EYE - .4, (r + 1.6) * s, 0), (EYE, r * s, 0)], 2); tag(bl.sweep("guard", p, rect(w, w * 1.3), m, part="guard"), (0, 1, 0))
def spike(name, at, d, L, w, t, m, x=0.):
    """a flat pyramid from `at` along d; w = half width across the arrow, t = half thickness along it"""
    d = Vector(d).normalized(); X = Vector((1, 0, 0)); W = d.cross(X); at = Vector(at); F = lambda k, q: [at + d * k + X * t * q, at + d * k + W * w * q, at + d * k - X * t * q, at + d * k - W * w * q]
    return tag(bl.loft(name, [F(0, 1.), F(L, .06)], m, caps=(False, False), part=name), tuple(d))
def eye(m, r, w, t, n=8):
    """a ring round the arrow"""
    P = [Vector((EYE, r * math.cos(math.tau * (i + .5) / n), r * math.sin(math.tau * (i + .5) / n))) for i in range(n)]
    for i in range(n): a, b = P[i], P[(i + 1) % n]; c = (a + b) / 2; box("eye", tuple(c), (t, w, (b - a).length * 1.06 + w * .35), m, rot=(math.degrees(math.atan2(c.z, c.y)), 0, 0))
metal = lambda n, c: material(n, c, lambda P, n_, d, s: .8 * ((np.floor(P[..., 0] + P[..., 1]) % 6) == 0))

def nightfalls_reach():
    """Void Fletcher: a night-black recurve with a violet second blade on its back, gold clasps, the dark star of her hood on the riser"""
    night = temper("night", ("0d0817", "1a1030", "2b1a52", "9a5cf0", "43288a", "8a5ad8"), .45); wing = temper("wing", ("2a1458", "43208a", "6a35c4", "e2c4ff", "8447e0", "d2a8ff"), .5, line=.55)
    gold = metal("gold", ("5e3a14", "9a6a24", "d8a850", "f2d07a", "fff0b8")); lit = material("lit", ("a14df0", "cc84ff", "e8c2ff", "fff4ff", "ffffff"), lambda P, n, d, s: .8 * (d > .9), glow=.85, edge=0)
    crystal = material("crystal", ("5a24a8", "8a45e0", "b478ff", "dcb8ff", "ffffff"), glow=.35); wrap = material("wrap", ("1c0f36", "2f1a5a", "4b2b8a", "6b45b8", "d8a850"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 2] + 20) % 5) < 1, 1.5, -.3), edge=0, grain=.5)
    tail = material("tail", ("2a1458", "6a35c4", "b478ff", "f3e4ff"), chart=ramp_chart((.2, .5, .8), glow=.4))
    path = bl.smooth_path([(x, y, 0) for x, y in LIMB + [(-8.0, 30.6), (-5.4, 33.6)]], 2); back = bl.smooth_path([(x, y, 0) for x, y in ((5.0, 7.4), (10.2, 11.4), (12.6, 18.0), (10.2, 24.8), (4.4, 30.0), (1.8, 35.0))], 2)
    for s in (1, -1):
        mirrored(edge("limb", path, night, lambda t: 5.2 - 3.4 * t, lambda t: 4.2 - 2.6 * t), path, s); mirrored(edge("wing", back, wing, lambda t: .4 + 3.7 * math.sin(math.pi * min(1, .12 + t * .88)) ** .8, lambda t: 2.4 - 1.7 * t), back, s)
        for t, w in ((.26, 9.6), (.47, 9.0)): p, a = along(path, t); lay(box("clasp", (0, 0, 0), (w, 1.7, 4.8 - 2 * t), gold), s, a, (p.x + 2.9, p.y + .6, 0))
        p, a = along(path, .70); lay(box("clasp", (0, 0, 0), (4.4, 1.5, 3.4), gold), s, a, p)
        for x, y, r in ((9.4, 18.0, 1.0), (6.4, 25.0, .8)): up(stone("node", (x, y, 0), r, r * 2.6, lit), s)
        up(stone("tip", (-4.6, 35.0, 0), 1.7, 4.2, crystal, axis=(.62, .78, 0)), s); up(box("nock", (STRING + .2, NOCK + .2, 0), (2.4, 1.6, 2.6), gold), s)
        aura_path("back_aura", [Vector((p.x, p.y * s, 0)) for p in back[1::2]], lambda t: 1.6 - t, 4.6, "void", .42, sides=("-",) if s > 0 else ("+",), role="limb"); orbit(3 if s > 0 else 4, s, (-3.0, 31.5), lit)
        box("horn", (2.0, HORN * s, 0), (4.4, 2.0, 4.2), night_flat := material("shade%d" % s, ("0d0817", "1a1030", "2b1a52", "3f2a78"), grain=.4))
    grip(wrap, gold)
    guard(gold); eye(gold, 3.5, 1.3, 2.4); eye(lit, 2.6, .5, 1.2)
    for a, L, w in ((0, 8.0, 2.1), (90, 5.0, 1.9), (180, 8.0, 2.1), (270, 5.0, 1.9)): c, n = math.cos(math.radians(a)), math.sin(math.radians(a)); spike("star", (EYE, 3.7 * c, 3.7 * n), (0, c, n), L, w, 1.9, gold); spike("star", (EYE + 1.0, 3.4 * c, 3.4 * n), (0, c, n), L * .8, w * .62, 1.7, lit)
    for a in (45, 135, 225, 315): c, n = math.cos(math.radians(a)), math.sin(math.radians(a)); stone("star_gem", (EYE + .2, 4.3 * c, 4.3 * n), .9, 1.6, crystal, axis=(.3, c, n))
    halo("star_halo", (EYE, 0, 0), 8.5, "void", .5, planes="zx")
    string_and_arrow(lit, crystal, tail, "star"); return done("FFFFFF 0.05 0.45 0.85", 1.5)

def first_feather():
    """Heavenpiercer: an eagle with its wings spread is the bow. The head looks at the foe over the fist, each limb is one wing"""
    def plume(c, r):
        t = c["tt"]; h, w = t.shape; i = np.where(t < .14, 0, np.where(t < .36, 1, np.where(t < .64, 2, np.where(t < .82, 3, 4))))
        if w > 2: i[:, w // 2] = np.maximum(0, i[:, w // 2] - 1); i[:, 0] = np.minimum(4, i[:, 0] + 1); i[:, -1] = np.maximum(0, i[:, -1] - 2)
        return r[i], .55 * (t > .84)
    limb = temper("gilt", ("5a2c10", "8f5a1c", "c88a2e", "fff6d0", "f0c050", "ffffff"), .75); plumes = material("plume", ("8f5a1c", "c88a2e", "f0c050", "ffe08a", "fffbe6"), chart=plume); red = material("covert", ("4a0d1e", "7c1629", "a82436", "c8323e", "f3c85a"), chart=lambda c, r: (r[np.where((c["tt"] < .2) | ((np.arange(c["tt"].shape[1]) == c["tt"].shape[1] - 1)[None] & (c["tt"] < .8)), 0, np.where(c["tt"] < .45, 1, np.where(c["tt"] < .66, 2, np.where(c["tt"] < .8, 3, 4))))], np.zeros(c["tt"].shape)))
    gold = metal("gold", ("70401a", "a96c22", "d99e34", "f3c85a", "ffeb9e")); bone = material("bone", ("a96c22", "e0c890", "fff0c8", "fffbe6", "ffffff"), edge=.6, grain=.3); eye_ = material("eye", ("bfe6ff", "e8f8ff", "ffffff"), glow=1., edge=0)
    crystal = material("crystal", ("7f9ed4", "a9cbea", "cfe8f6", "effaff", "ffffff"), glow=.45); lit = material("lit", ("ffd970", "ffeaa6", "fff7da", "ffffff", "ffffff"), lambda P, n, d, s: .8 * (d > .9), glow=.8, edge=0)
    wrap = material("wrap", ("3f0c1e", "650f26", "8e1a2f", "b32b3a", "f3c85a"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 2] + 20) % 5) < 1, 1.6, -.3), edge=0, grain=.5)
    path = bl.smooth_path([(x, y, 0) for x, y in LIMB], 2)
    for s in (1, -1):
        mirrored(edge("limb", path, limb, lambda t: 5.8 - 3.4 * t, lambda t: 4.4 - 2.4 * t), path, s)
        ends = []
        for i, (t, L, w, a) in enumerate(((.05, 9.0, 5.4, 48), (.20, 11.5, 6.0, 34), (.36, 13.5, 6.4, 19), (.52, 15.0, 6.6, 3), (.68, 16.0, 6.4, -14), (.84, 16.5, 6.0, -31), (.98, 16.5, 5.2, -47))):      # a = the feather's own direction, from forward and up round to back over the archer
            p, _ = along(path, t); lay(feather(L, w, plumes, "primary"), s, a, (p.x + .4, p.y, (.5, -.5)[i % 2])); d = Vector((math.sin(math.radians(a)), math.cos(math.radians(a)), 0)); ends.append(p + d * L * .8)
        for z in (1, -1):
            for t, L, w, a in ((.04, 5.6, 4.4, 50), (.18, 6.6, 5.0, 36), (.34, 7.4, 5.2, 21), (.50, 7.8, 5.2, 5), (.66, 7.8, 5.0, -12), (.82, 7.4, 4.6, -29), (.96, 6.6, 4.0, -45)): p, _ = along(path, t); lay(feather(L, w, red, "covert"), s, a, (p.x + .2, p.y, z * (1.9 - .9 * t + .25 * (int(t * 7) % 2))))
        up(box("nock", (STRING + .4, NOCK + .1, 0), (2.8, 1.7, 2.8), gold), s); up(stone("nock_gem", (STRING - .2, NOCK + 2.4, 0), 1.3, 2.4, crystal), s); box("horn", (2.0, HORN * s, 0), (4.6, 2.0, 4.4), gold)
        aura_path("wing_aura", [Vector((p.x, p.y * s, 0)) for p in ends], 0, 5.5, "dawn", .5, sides=("-",) if s > 0 else ("+",), role="limb"); orbit(3 if s > 0 else 4, s, (-6.0, 33.5), lit, r=5.5, size=.7)
    grip(wrap, gold)
    sec = lambda x, y, h, w: [Vector((x, y + b * h, a * w)) for a, b in ((-1, -.5), (-.5, -1), (.5, -1), (1, -.5), (1, .5), (.5, 1), (-.5, 1), (-1, .5))]
    guard(gold, 1.3, 4.0)
    tag(bl.loft("skull", [sec(6.9, 2.7, 1.2, 2.0), sec(8.6, 3.9, 2.4, 2.9), sec(11.6, 4.0, 2.4, 2.9), sec(14.0, 3.5, 1.7, 2.2)], gold, part="head"), (1, 0, 0))
    bk = [[Vector((x, y + dy, dz)) for dy, dz in ((-h, -w), (h, -w), (h, w), (-h, w))] for x, y, h, w in ((13.7, 3.3, 1.5, 1.7), (16.4, 3.0, 1.3, 1.3), (18.4, 2.0, 1.1, .8), (18.9, .9, .3, .3))]; b = bl.loft("beak", bk, bone, part="head"); bl.outward(b); tag(b, (1, 0, 0))
    tag(bl.loft("jaw", [sec(6.9, -2.7, 1.0, 2.0), sec(9.6, -3.4, 1.3, 2.4), sec(12.4, -3.9, 1.0, 1.9)], gold, part="head"), (1, 0, 0))
    bk = [[Vector((x, y + dy, dz)) for dy, dz in ((-h, -w), (h, -w), (h, w), (-h, w))] for x, y, h, w in ((12.2, -3.9, .8, 1.5), (14.8, -4.0, .7, 1.1), (16.4, -3.5, .3, .4))]; b = bl.loft("beak", bk, bone, part="head"); bl.outward(b); tag(b, (1, 0, 0))
    for z in (1, -1): box("cheek", (8.0, 0, z * 2.4), (2.2, 4.4, 1.0), bone); box("eye", (11.8, 4.5, z * 2.8), (2.0, 1.5, .6), eye_, rot=(0, 0, -14)); box("brow", (11.0, 6.0, z * 1.9), (5.4, 1.1, 2.2), bone, rot=(0, 0, -14)); [lay(feather(L, 2.6, m_, "crest"), 1, a, (8.6, y, z * 1.6)) for L, a, y, m_ in ((6.0, -52, 5.4, plumes), (4.6, -88, 4.0, red))]
    halo("eye_halo", (12.0, 2.0, 0), 7.5, "dawn", .4, planes="z")
    string_and_arrow(lit, crystal, plumes, "dawn"); return done("FFFFFF 0.05 0.45 0.80", 1.6)

def veilbow():
    """Veil-Dancer Empress: the Veilbow's own parts (pearl limb, petal vanes, half-open buds, blossom on the riser, silk) at half the quads, with a rose temper line"""
    pearl = temper("pearl", ("7a6a9a", "b8aed0", "e6dcec", "ff6aa8", "fff4f8", "ffffff"), .6, line=.52); PINK = ("a02468", "e0508f", "ff8abf", "ffbcdc", "fff2f8"); petal = material("petal", PINK, chart=ramp_chart((.12, .28, .55, .80), glow=.25, tip=.55)); silk = material("silk", ("e0407f", "f56aa4", "ff93c2", "ffbfdb", "ffe4ef"), chart=ramp_chart((.1, .3, .55, .8)))
    gold = metal("gold", ("6b3d17", "a5661f", "d99a34", "f6ca5c", "fff0a8")); lit = material("lit", ("ff8cc4", "ffaad4", "ffc8e4", "ffe2f2", "ffffff"), lambda P, n, d, s: .8 * (d > .9), glow=.8, edge=0); wrap = material("wrap", ("30173a", "472253", "66306f", "8d4690", "f6ca5c"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 2] + 20) % 5) < 1, 1.6, -.4), edge=0, grain=.5)
    path = bl.smooth_path([(x, y, 0) for x, y in LIMB + [(-8.2, 30.0), (-6.4, 32.6)]], 2)
    for s in (1, -1):
        mirrored(edge("limb", path, pearl, lambda t: 5.2 - 3.2 * t, lambda t: 4.0 - 2.4 * t), path, s)
        for t, L, out in ((.12, 9.5, 42), (.26, 9.0, 38), (.40, 8.2, 36), (.53, 7.2, 34), (.66, 6.0, 32)): p, a = along(path, t); lay(leaf("vane", L, L * .46, petal, "vane", rows=((0, .45), (.45, 1.0)), ridge=.17, thick=.24), s, a + out, (p.x + .9, p.y, 0), 20)
        for t, w in ((.20, 7.0), (.47, 5.8), (.74, 4.4)): p, a = along(path, t); lay(box("clasp", (0, 0, 0), (w, 1.4, 4.6 - 1.8 * t), gold), s, a, p)
        d = Vector((.57, .82, 0)); tip = path[-1]
        for az, L, w, tilt in ((90, 6.4, 4.0, 32), (270, 6.4, 4.0, 32), (0, 5.0, 4.0, 26), (180, 5.0, 4.0, 26)): pp = leaf("bud", L, w, petal, "bud", curl=-.2); bl.move(pp, (0, 0, .5), (tilt, 0, 0)); bl.move(pp, rot=(0, az, 0)); bl.move(pp, tuple(tip), (0, 0, -34.8)); up(tag(pp, tuple(d)), s)
        g = tip + d * 4.0; up(stone("bud_light", tuple(g), 1.3, 2.0, lit, axis=tuple(d)), s); halo("bud_halo", (g.x, g.y * s, 0), 4.6, "rose", .5, planes="zx", role="limb"); up(box("nock", (STRING + .4, NOCK + .1, 0), (2.4, 1.5, 2.6), gold), s)
        # silk from the nock: hangs down in the hand, short above, long below
        rb = [(-8, 26, 1.8), (-10.2, 23, 2.6), (-11.2, 18.5, 2.4), (-10.0, 14.5, 2.0)] if s > 0 else [(-8, -28, 1.8), (-10.4, -31, 2.6), (-11.6, -35.5, 2.2), (-10.0, -40, 1.6), (-11.8, -44, 1.4)]
        rb = bl.smooth_path(rb, 2); n = len(rb) - 1; ob = bl.sweep("silk", rb, rect(1, .35), silk, scale=lambda t: (2.6 + .8 * math.sin(t * 5), 1), part="silk"); a = ob.data.attributes.new("tt", "FLOAT", "POINT")
        for v in ob.data.vertices: a.data[v.index].value = (v.index // 4) / n
        tag(ob, (0, 1, 0), "limb"); aura_path("back_aura", [Vector((p.x + 3.0, p.y * s, 0)) for p in path[2:11:2]], .8, 5.0, "rose", .45, sides=("-",) if s > 0 else ("+",), role="limb"); orbit(3 if s > 0 else 4, s, (-5.0, 33.0), petal, r=5.5, size=.9); box("horn", (2.0, HORN * s, 0), (4.4, 2.0, 4.2), gold)
    grip(wrap, gold); guard(gold, 1.3); eye(gold, 2.9, 1.1, 2.0); eye(lit, 2.2, .5, 1.0)
    for row, (L, W, tilt, at, off) in enumerate(((7.4, 5.8, 16, 0., 0), (5.0, 4.0, 40, .7, 36))):      # five wide petals and five small ones that stand up round the arrow
        for k in range(5): a = 72 * k + off; pp = leaf("blossom", L, W, petal, "blossom", notch=not row, curl=.05, rows=((0, .45), (.55, 1.0))); bl.move(pp, (0, 2.0, 0)); bl.move(pp, rot=(0, 90, 0)); bl.move(pp, rot=(0, 0, -tilt)); bl.move(pp, (EYE + at, 0, 0), (a, 0, 0)); tag(pp, (0, math.cos(math.radians(a)), math.sin(math.radians(a))))
    halo("heart_halo", (EYE, 0, 0), 8.5, "rose", .5, planes="zx")
    string_and_arrow(lit, lit, petal, "rose"); return done("FFFFFF 0.08 0.45 0.80", 1.5)

if __name__ == "__main__":
    out = os.path.abspath(sys.argv[1]); os.makedirs(out, exist_ok=True); K["DESIGNS"].update(nightfalls_reach=nightfalls_reach, first_feather=first_feather, veilbow=veilbow)
    for w in sys.argv[2:] or K["DESIGNS"]:
        K["build"](w)
        for d in ("mesh", "model"):
            for f in os.listdir(os.path.join(TMP, d)): shutil.move(os.path.join(TMP, d, f), os.path.join(out, f))
    shutil.rmtree(TMP)
