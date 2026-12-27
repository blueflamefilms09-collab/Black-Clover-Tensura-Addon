"""The three archers' bows, rebuilt (PREVIEW, nothing goes into src/). Modelled in Blender as a Python module (bpy), not by hand in the Blender window.
  <python with bpy, numpy, pillow> -B make_bows.py <out folder> [nightfalls_reach|first_feather|veilbow ...]
Mesh helpers, one-chart-per-face pixel skins and the export are those of weapons/veilbow_brokenbond/src_tools/build.py (read, not changed). The look rules are the weapon maker's: a wavy temper line, a lit edge,
a soft outline of light, a few sparks that circle, at most 1500 quads.
Mesh space (all three): y along the bow, +x = AWAY from the archer (back of the limbs), -x = string and archer, the middle of the grip at 0 0 0.  <id>.txt = strung, _pull1..3.txt = drawing with the arrow on the string."""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); ART = os.environ.get("ART") or os.path.abspath(os.path.join(HERE, "..", "..")); SRC = os.path.join(ART, "weapons", "veilbow_brokenbond", "src_tools", "build.py")
code = open(SRC, encoding="utf8").read(); old = '{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()'; assert old in code; code = code.replace(old, "DESIGNS[wid]()").replace("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/v2/_archers/make_bows.py")
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(); K["BUDGET"] = 1500
bl, np, material, tag, box, rect, octa, grade, halo, aura_path, leaf, noise, ramp_chart = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "grade", "halo", "aura_path", "leaf", "noise", "ramp_chart"))
K["AURA"].update(dawn=(255, 214, 130), void=(150, 80, 255), star=(214, 180, 255))

STRING, NOCK, REST, SIDE, FULL = -8.0, 27.0, 6.6, -2.6, 28.0      # x of the string at rest; height of its ends; height of the arrow (it lies on the fist) and how far beside the riser it passes; grip to string at full draw
LIMB = [(1.6, 6.4), (5.0, 11.0), (5.6, 16.5), (2.8, 21.8), (-2.6, 25.2), (-7.2, 27.2)]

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
        q = [Vector((STRING, NOCK * s, 0)), Vector((STRING, REST, 0))]; tag(bl.sweep("string", q, rect(.75, .75), light, part="string"), (0, 1, 0), "string")
        aura_path("string_aura", [q[0].lerp(q[1], x) for x in (0, .5, 1.)], .3, lambda t: 1.7, aura, .5, sides=("+", "-"), fade=.1, open_end=True, role="string")
    was = set(bpy.data.objects); a, b = STRING, STRING + 42
    tag(bl.sweep("arrow", [Vector((a, REST, 0)), Vector((b, REST, 0))], rect(1.25, 1.25), shaft or light, part="arrow"), (1, 0, 0), "arrow")
    R = lambda x, w: [Vector((x, REST + w, 0)), Vector((x, REST, w)), Vector((x, REST - w, 0)), Vector((x, REST, -w))]
    tag(bl.loft("arrow_head", [R(b - 1, .5), R(b + 1.6, 2.9), R(b + 9.5, .08)], head, part="arrow"), (1, 0, 0), "arrow")
    for k in range(4): f = feather(8, 2.4, tail, "fletching"); bl.move(f, (0, 0, 0), (0, 0, 90 - 16)); bl.move(f, (0, -.2, 0)); bl.move(f, (a + 7.5, REST, 0), (90 * k + 45, 0, 0)); tag(f, (1, 0, 0), "arrow")
    aura_path("arrow_aura", [Vector((a + x * (b - a), REST, 0)) for x in (0, .3, .7, 1)], .6, 2.0, aura, .5, role="arrow", open_end=True); halo("head_halo", (b + 3, REST, 0), 6, aura, .35, role="arrow")
    for o in set(bpy.data.objects) - was: o["pull_only"] = True
def pull(f, flex=5.6, tip=27.0):
    """f = 0..1: the limbs bend toward the archer, the string runs straight from the bent tips to the fingers, the arrow slides back with it"""
    back = f * (FULL + STRING)
    def bent(x, y): t = min(1.25, abs(y) / tip); return x - f * flex * t ** 1.9, y * (1 - .06 * f * t)
    def fn(p, role):
        if role == "limb": return (*bent(p[0], p[1]), p[2])
        if role == "string": e = math.copysign(NOCK, p[1] - REST); k = min(1., abs((p[1] - REST) / (e - REST))); X, Y = bent(STRING, e); return (X * k + (STRING - back) * (1 - k) + p[0] - STRING, Y * k + REST * (1 - k), p[2])
        if role == "arrow": return (p[0] - back, p[1], p[2] + SIDE * (p[0] - STRING) / (back - STRING))
        return p
    return fn
def done(glow, blocks): return dict(height=1.2, place="0.92426 0.92426 225.000", gripxyz=(0., 0., 0.), glow=glow, stages={"_nock": pull(.02), "_pull1": pull(.34), "_pull2": pull(.68), "_pull3": pull(1.)}, grip=.5)
def grip(m, band, w=4.0): tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-5.6, 0, 5.6)], octa(w, w, .28), m, part="grip")); [box("band", (.3, 5.7 * s, 0), (5.6, 1.7, 5.4), band) for s in (1, -1)]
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
        box("horn", (2.4, 7.6 * s, 0), (4.4, 2.6, 4.2), night_flat := material("shade%d" % s, ("0d0817", "1a1030", "2b1a52", "3f2a78"), grain=.4))
    grip(wrap, gold)
    box("mount", (4.6, 0, 0), (5.0, 3.4, 2.4), gold)
    P = [(9.4 + r * math.sin(a), r * math.cos(a)) for a, r in ((math.pi / 4 * i, (8.4, 2.3, 5.4, 2.3)[i % 4]) for i in range(8))]; tag(bl.plate("star", P, -1.0, 1.0, gold, part="star"), (0, 1, 0))
    P = [(9.4 + r * math.sin(a), r * math.cos(a)) for a, r in ((math.pi / 4 * i, (6.4, 1.7, 3.9, 1.7)[i % 4]) for i in range(8))]; tag(bl.plate("star2", P, -1.5, 1.5, lit, part="star"), (0, 1, 0)); stone("heart", (9.4, 0, 0), 2.3, 2.6, crystal, axis=(0, 0, 1)); halo("star_halo", (9.4, 0, 0), 9, "void", .55, planes="zx")
    string_and_arrow(lit, crystal, tail, "star"); return done("FFFFFF 0.05 0.45 0.85", 1.5)

def first_feather():
    """Heavenpiercer: an eagle with its wings spread is the bow. The head looks at the foe over the fist, each limb is one wing"""
    def plume(c, r):
        t = c["tt"]; h, w = t.shape; i = np.where(t < .14, 0, np.where(t < .36, 1, np.where(t < .64, 2, np.where(t < .82, 3, 4))))
        if w > 2: i[:, w // 2] = np.maximum(0, i[:, w // 2] - 1); i[:, 0] = np.minimum(4, i[:, 0] + 1); i[:, -1] = np.maximum(0, i[:, -1] - 2)
        return r[i], .55 * (t > .84)
    limb = temper("gilt", ("5a2c10", "8f5a1c", "c88a2e", "fff6d0", "f0c050", "ffffff"), .75); plumes = material("plume", ("8f5a1c", "c88a2e", "f0c050", "ffe08a", "fffbe6"), chart=plume); red = material("covert", ("4a0d1e", "7c1629", "a82436", "c8323e", "f3c85a"), chart=lambda c, r: (r[np.where((c["tt"] < .2) | ((np.arange(c["tt"].shape[1]) == c["tt"].shape[1] - 1)[None] & (c["tt"] < .8)), 0, np.where(c["tt"] < .45, 1, np.where(c["tt"] < .66, 2, np.where(c["tt"] < .8, 3, 4))))], np.zeros(c["tt"].shape)))
    gold = metal("gold", ("70401a", "a96c22", "d99e34", "f3c85a", "ffeb9e")); bone = material("bone", ("a96c22", "e0c890", "fff0c8", "fffbe6", "ffffff"), edge=.6, grain=.3); eye = material("eye", ("bfe6ff", "e8f8ff", "ffffff"), glow=1., edge=0)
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
        up(box("nock", (STRING + .4, NOCK + .1, 0), (2.8, 1.7, 2.8), gold), s); up(stone("nock_gem", (STRING - .2, NOCK + 2.4, 0), 1.3, 2.4, crystal), s); box("horn", (2.4, 7.6 * s, 0), (4.6, 2.6, 4.4), gold)
        aura_path("wing_aura", [Vector((p.x, p.y * s, 0)) for p in ends], 0, 5.5, "dawn", .5, sides=("-",) if s > 0 else ("+",), role="limb"); orbit(3 if s > 0 else 4, s, (-6.0, 33.5), lit, r=5.5, size=.7)
    grip(wrap, gold)
    sec = lambda x, y, h, w: [Vector((x, y + b * h, a * w)) for a, b in ((-1, -.5), (-.5, -1), (.5, -1), (1, -.5), (1, .5), (.5, 1), (-.5, 1), (-1, .5))]
    tag(bl.loft("skull", [sec(2.0, 0, 2.6, 2.0), sec(5.0, .6, 3.6, 2.7), sec(9.0, .8, 3.7, 2.9), sec(11.6, .5, 2.6, 2.2)], gold, part="head"), (1, 0, 0))
    bk = [[Vector((x, y + dy, dz)) for dy, dz in ((-h, -w), (h, -w), (h, w), (-h, w))] for x, y, h, w in ((11.2, .3, 2.1, 1.7), (13.8, 0., 1.6, 1.3), (15.6, -1.6, 1.3, .9), (15.9, -4.0, .5, .5))]; b = bl.loft("beak", bk, bone, part="head"); bl.outward(b); tag(b, (1, 0, 0))
    for z in (1, -1): box("eye", (9.2, 1.3, z * 2.75), (2.0, 1.5, .6), eye, rot=(0, 0, -14)); box("brow", (8.6, 2.9, z * 1.9), (5.4, 1.1, 2.2), bone, rot=(0, 0, -14)); [lay(feather(L, 2.6, m_, "crest"), 1, a, (6.2, y, z * 1.6)) for L, a, y, m_ in ((6.5, -58, 2.6, plumes), (5.6, -100, .4, red), (5.2, -140, -1.8, plumes))]
    halo("eye_halo", (9.4, 1.0, 0), 7.5, "dawn", .4, planes="z")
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
        tag(ob, (0, 1, 0), "limb"); aura_path("back_aura", [Vector((p.x + 3.0, p.y * s, 0)) for p in path[2:11:2]], .8, 5.0, "rose", .45, sides=("-",) if s > 0 else ("+",), role="limb"); orbit(3 if s > 0 else 4, s, (-5.0, 33.0), petal, r=5.5, size=.9); box("horn", (2.4, 7.6 * s, 0), (4.4, 2.6, 4.2), gold)
    grip(wrap, gold); box("mount", (4.6, 0, 0), (5.0, 3.4, 2.4), gold)
    for z in (1, -1):
        for k in range(5): a = 72 * k; pp = leaf("blossom", 6.2, 5.0, petal, "blossom", notch=True, curl=.05, rows=((0, .35), (.55, 1.0))); z < 0 and bl.move(pp, rot=(0, 180, 0)); bl.move(pp, (8.8, 0, 1.0 * z), (12 * z, 0, a)); tag(pp, (-math.sin(math.radians(a)), math.cos(math.radians(a)), 0))
        stone("heart", (8.8, 0, 1.6 * z), 1.7, 1.6, lit, axis=(0, 0, 1))
    halo("heart_halo", (8.8, 0, 0), 9, "rose", .5, planes="zx")
    string_and_arrow(lit, lit, petal, "rose"); return done("FFFFFF 0.08 0.45 0.80", 1.5)

if __name__ == "__main__":
    out = os.path.abspath(sys.argv[1]); os.makedirs(out, exist_ok=True); K["DESIGNS"].update(nightfalls_reach=nightfalls_reach, first_feather=first_feather, veilbow=veilbow)
    for w in sys.argv[2:] or K["DESIGNS"]:
        K["build"](w)
        for d in ("mesh", "model"):
            for f in os.listdir(os.path.join(TMP, d)): shutil.move(os.path.join(TMP, d, f), os.path.join(out, f))
    shutil.rmtree(TMP)
