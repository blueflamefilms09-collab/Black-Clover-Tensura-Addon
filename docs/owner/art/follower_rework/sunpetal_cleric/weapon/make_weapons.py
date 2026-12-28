"""The Sunpetal Cleric's sunflower staff and watering jug (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module: python -B make_weapons.py  (interpreter with bpy, numpy, pillow)
Mesh helpers, flat pixel charts and export are the ones of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); both shapes are new.
Mesh space: y up along the weapon, -x = forward (away from the holder), the fist is at 0 0 0. Output per weapon: .txt, .png, _glow.png, .blend, .glb"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py"))
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/sunpetal_cleric/weapon/make_weapons.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR"))
bl, np, material, tag, box, rect, octa, grade, leaf, halo = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "grade", "leaf", "halo"))
K["AURA"]["sun"] = (255, 214, 120)
POUR = 26                                                 # degrees the jug leans forward in the hand: the water falls straight down at this angle (after.json uses it)
GOLD = ("7a431a", "b06f22", "dd9f36", "f6cb5e", "ffedaa")
C, S = math.cos, math.sin; D = math.radians

def mats():
    def petal(c, r):
        """one petal: orange root, clean yellow blade, a darker vein in the middle, a pale tip"""
        t = c["tt"] if c["tt"] is not None else np.full(c["d"].shape, .5); h, w = t.shape; i = np.full(t.shape, 3)
        if w > 3: i[:, w // 2] = 2; i[:, 0] = 4
        i = np.where(t < .16, 0, np.where(t < .36, np.minimum(i, 1 + (np.arange(w)[None] % 2)), np.where(t > .86, 4, i))); return r[i], np.zeros(t.shape)
    m = dict(gold=material("gold", GOLD, lambda P, n, d, s: .8 * ((np.floor(P[..., 0] + P[..., 1]) % 7) == 0)),
             petal=material("petal", ("b8561a", "e0821c", "f8b026", "ffd044", "ffeb96"), chart=petal), petal_low=material("petal_low", ("8a3f16", "b8621a", "de8c1e", "f2ae2c", "ffce4c"), chart=petal),
             sepal=material("sepal", ("5a3216", "8a541c", "b07a28", "cf9c3a", "eac468"), chart=petal),
             seed=material("seed", ("2c1510", "47241a", "6a3a20", "8f5628", "b9802f"), lambda P, n, d, s: 1.1 * ((np.floor(P[..., 1]) + np.floor(P[..., 2])) % 2) - .3, edge=.4, grain=.3),
             ember=material("ember", ("d0741c", "f0a02c", "ffc850", "ffe48c", "fff6cc"), lambda P, n, d, s: .8 * (d > .9), glow=.32, edge=0),
             light=material("light", ("ffd45c", "ffe488", "fff3b8", "fffbe2", "ffffff"), lambda P, n, d, s: .8 * (d > .9), glow=.55, edge=0),
             wrap=material("wrap", ("35122c", "4f1b3b", "6e284b", "8c3a5a", "dd9f36"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 0] + 40) % 5) < 1, 1.5, -.2), edge=0, grain=0))
    return m
def flower(at, turn, m, R, rows, part, disc=1.):
    """a real sunflower, built looking along +z and then turned: rows = (petal count, length, width, curl, material, phase, height)"""
    obs = []
    for n, L, W, curl, mt, ph, z, *lean in rows:
        for k in range(n):
            a = 360 / n * (k + ph); q = 1 - .10 * ((k * 5) % 3); o = leaf("petal", L * q, W, mt, part, curl=curl * (1 + .5 * (k % 3 == 1)), **(dict(rows=((0, .34), (.55, 1.0))) if lean else {})); bl.move(o, (0, R * .82, z)); bl.move(o, rot=(0, 0, a)); tag(o, (-S(D(a)), C(D(a)), 0)); obs.append(o)
    r = R * disc
    if r > 4:
        obs.append(tag(bl.lathe("disc", [(r * .72, -2.6), (r, -.6), (r, 1.4), (r * .84, 2.6), (r * .60, 2.0)], m["seed"], sides=12, part=part, axis="z")))
        for k in range(8): a = 45 * k + 22; o = box("seed", (0, 0, 0), (1.7, 1.7, 1.3), m["gold"] if k % 2 else m["sepal"]); bl.move(o, (0, r * .84, 2.7)); bl.move(o, rot=(0, 0, a)); o["part"] = part; obs.append(tag(o))
        obs.append(tag(bl.lathe("ember", [(r * .62, 1.6), (r * .58, 2.7), (r * .40, 3.1)], m["ember"], sides=12, part=part, axis="z"))); obs.append(tag(bl.lathe("heart", [(r * .40, 2.8), (r * .36, 4.0), (r * .18, 4.8)], m["light"], sides=8, part=part, axis="z")))
    else: obs.append(tag(bl.gem("seed_gem", r, m["ember"], (0, 0, .6), sides=6, depth=.8, part=part)))
    from mathutils import Euler; M = Euler([D(v) for v in turn], "XYZ").to_matrix()
    for o in obs: al = M @ Vector(o["along"]); bl.move(o, at, turn); o["along"] = tuple(al)
    return M @ Vector((0, 0, 1))

def staff():
    m = mats(); gold = m["gold"]
    ring = lambda y, w, h, mt=gold: tag(bl.sweep("ring", [Vector((0, y, 0)), Vector((0, y + h, 0))], octa(w, w), mt, part="rings"))
    tag(bl.sweep("shaft_low", [Vector((0, y, 0)) for y in (-31, -6.5)], octa(3.0, 3.0), gold, part="shaft")); tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-6.5, 0, 6.5)], octa(3.6, 3.6), m["wrap"], part="grip")); tag(bl.sweep("shaft", [Vector((0, y, 0)) for y in (6.5, 40)], octa(3.0, 3.0), gold, part="shaft"))
    for y, w, h in ((-7.4, 5.0, 1.6), (6.0, 5.0, 1.6), (-31.6, 4.6, 1.8), (36.5, 4.6, 1.4), (39.2, 5.4, 1.8)): ring(y, w, h)
    # the foot: a closed bud with a point
    tag(bl.sweep("bud", [Vector((0, y, 0)) for y in (-31.5, -34, -37, -41)], octa(1, 1), m["sepal"], scale=[(3.2, 3.2), (4.8, 4.8), (3.4, 3.4), (.4, .4)], part="foot"))
    # the stem bends back, then nods forward under the heavy head
    neck = bl.smooth_path([(0, 40.5, 0), (.9, 45, 0), (.8, 49.5, 0), (-1.6, 53.5, 0)], 1); tag(bl.sweep("neck", neck, octa(1, 1), m["sepal"], scale=lambda t: (3.2 + 1.8 * t, 3.2 + 1.8 * t), part="neck"))
    # one golden vine winds up the shaft, with leaves; it stays clear of the fist
    def vine(y0, y1, turns, ph, leaves):
        n = int(turns * 7); P = [Vector((2.3 * C(ph + 2 * math.pi * turns * i / n), y0 + (y1 - y0) * i / n, 2.3 * S(ph + 2 * math.pi * turns * i / n))) for i in range(n + 1)]
        tag(bl.sweep("vine", P, rect(1.1, 1.1), m["gold"], up=(0, 1, 0), part="vine"))
        for t, L in leaves: p = P[int(t * n)]; a = math.degrees(math.atan2(p.x, p.z)); o = leaf("vine_leaf", L, L * .5, m["petal"], "leaves", curl=.35); bl.move(o, rot=(48, 0, 0)); bl.move(o, (p.x, p.y, p.z), (0, a, 0)); tag(o, (S(D(a)) * .7, .7, C(D(a)) * .7))
    vine(9, 37, 2.6, .4, ((.12, 6.5), (.38, 7.5), (.62, 6.5), (.86, 7)))
    vine(-28, -9, 1.7, 1.6, ((.5, 6),))
    # the head: sepals behind, long petals that bend back, short ones that stand up round the seeds, and the small sun in the middle
    at = (-3.2, 57.0, 0); turn = (0, -90, -28)
    flower(at, turn, m, 8.6, ((6, 11, 7.4, -.55, m["sepal"], .25, -2.6), (12, 13.5, 6.8, -.26, m["petal_low"], 0, -1.2), (12, 11.5, 6.0, .10, m["petal"], .5, .2, 1)), "flower")
    # two ends of a plum ribbon tied under the head
    for sg, L in ((1, 17), (-1, 12)): tag(bl.sweep("ribbon", bl.smooth_path([(.5, 40.2, sg * 2.4), (1.2, 37, sg * 4.6), (1.0, 40.2 - L * .6, sg * 4.4), (2.0, 40.2 - L, sg * 5.8)], 1), rect(.8, 2.8), m["wrap"], up=(0, 0, 1), part="ribbon"))
    return dict(height=2.35, place="0.15000 0.15000 45.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.08 0.45 0.90", stages={}, grip=.4)

def jug():
    m = mats(); gold = m["gold"]; TOP = 0.
    def porcelain(P, n, d, s): return .75 + .5 * (n[1] > .4) - .6 * (n[1] < -.45)
    white = material("porcelain", ("a88f9c", "d0b6b4", "efdcc8", "fbeed8", "fff8e8"), porcelain, edge=.3, grain=0)
    inside = material("inside", ("5a2f38", "7c4a48", "9c6a5c"), edge=0, grain=.2); cy = -19.5
    # the round belly, foot and shoulder; a gold band under the neck and one above the foot
    tag(bl.lathe("belly", [(5.2, cy - 9.6), (8.6, cy - 6.6), (10.4, cy - 1.6), (10.2, cy + 2.4), (7.6, cy + 6.6), (4.6, cy + 8.6)], white, sides=10, part="jug")); tag(bl.lathe("foot", [(5.0, cy - 11), (6.2, cy - 10.6), (5.6, cy - 9.2)], gold, sides=10, part="jug")); tag(bl.lathe("shoulder", [(5.4, cy + 7.8), (5.6, cy + 9.2), (4.4, cy + 9.4)], gold, sides=10, part="jug"))
    # the neck leans forward and opens into a wide lip
    a = [(0, cy + 7.6, 4.7), (-1.6, cy + 11.0, 4.0), (-5.6, cy + 13.4, 3.7), (-10.0, cy + 14.9, 4.4), (-13.0, cy + 15.7, 5.7)]
    def rg(i, k=1., off=0.): p = Vector((a[i][0], a[i][1], 0)); q = Vector((a[min(4, i + 1)][0], a[min(4, i + 1)][1], 0)) - Vector((a[max(0, i - 1)][0], a[max(0, i - 1)][1], 0)); q.normalize(); u = Vector((-q.y, q.x, 0)); p = p + q * off; return [p + (u * C(t) + Vector((0, 0, 1)) * S(t)) * a[i][2] * k for t in np.arange(8) * math.pi / 4]
    al = Vector((-.8, .5, 0)); tag(bl.loft("neck", [rg(i) for i in range(5)], white, part="spout", caps=(False, False)), tuple(al)); tag(bl.loft("lip", [rg(4, 1.0, -.6), rg(4, 1.14, .1), rg(4, .84, .9)], gold, part="spout", caps=(False, False)), tuple(al))
    inn = bl.loft("inside", [rg(4, .86, .8), rg(3, .6, .4)], inside, part="spout", caps=(False, True)); inn.data.flip_normals(); tag(inn, tuple(al))
    # the handle: a high bow from the neck to the back of the belly; its flat top runs through the fist
    h = [(-3.4, cy + 14.4, 0), (-4.9, -2.6, 0), (-3.2, 0, 0), (3.2, 0, 0), (9.6, -4.2, 0), (11.4, -10.5, 0), (9.4, cy + 3.0, 0)]
    tag(bl.sweep("handle", [Vector(p) for p in h], rect(2.0, 2.4), white, part="handle"), (1, 0, 0))
    for p in (h[1], h[4]): box("clasp", p, (2.8, 1.4, 3.0), gold, rot=(0, 0, -35 if p[0] < 0 else -30))
    # a gold sunflower in relief on both sides, and two leaves on the shoulder beside it
    for sg in (1, -1):
        for k in range(9):                                 # each petal is a flat pyramid: four faces, no back
            t = D(40 * k); o = bl.obj("petal", [(0, 1.2, 0), (1.35, 3.9, .3), (0, 6.8, 0), (-1.35, 3.9, .3), (0, 3.8, .9)], [(0, 1, 4), (1, 2, 4), (2, 3, 4), (3, 0, 4)], m["petal_low"], "emblem"); grade(o, lambda p: min(1, max(0, (p.y - 1.2) / 5.6))); bl.move(o, rot=(-13, 0, 0)); bl.move(o, rot=(0, 0, 40 * k)); bl.move(o, (.4, cy - .8, 10.3)); tag(o, (-S(t), C(t), 0))
            sg > 0 or bl.move(o, scale=(1, 1, -1))
        o = box("amber", (.4, cy - .8, sg * 10.3), (2.8, 2.8, 1.8), m["ember"], rot=(0, 0, 45)); o["part"] = "emblem"
        for x, r in ((-6.6, 38), (7.4, -30)): o = leaf("spray", 4.6, 2.2, m["sepal"], "emblem", curl=-.05, rows=((0, .3), (.5, 1.))); bl.move(o, rot=(-32, 0, r)); bl.move(o, (x * .82, cy + 4.0, 6.6)); sg > 0 or bl.move(o, scale=(1, 1, -1)); tag(o)
    # the golden water: one thick stream with a bright heart, a thin one beside it, and three drops that have just left it
    dn = Vector((-S(D(POUR)), -C(D(POUR)), 0)); fw = Vector((-C(D(POUR)), S(D(POUR)), 0)); o0 = Vector((a[4][0], a[4][1], 0)) + dn * 3.6; W = lambda f, d, z=0.: o0 + fw * f + dn * d + Vector((0, 0, z))
    tag(bl.sweep("stream", bl.smooth_path([W(-2.5, -.6), W(1.4, 0), W(4.2, 4), W(5.4, 9), W(5.8, 14), W(5.6, 19)], 1), rect(1, 1), m["ember"], scale=lambda t: (2.7 - 1.7 * t, 3.4 - 2.2 * t), part="water"), tuple(dn)); tag(bl.sweep("stream_light", bl.smooth_path([W(-1, -.9, .6), W(2.4, .2, 1.), W(5.4, 5, 1.2), W(6.6, 9.5, .2), W(6.4, 14, -.9)], 1), rect(1, 1), m["light"], scale=lambda t: (1.4 - .7 * t, 1.6 - .8 * t), part="water"), tuple(dn))
    for f, d, z, s in ((5.4, 22, .2, 1.25), (4.4, 15, 2.2, .95), (7.4, 10, -2.2, .9)):
        q = W(f, d, z); g = bl.loft("drop", [[q + dn * y + Vector((fw.x * c * w, fw.y * c * w, e * w)) for c, e in ((1, 0), (0, 1), (-1, 0), (0, -1))] for y, w in ((-2.2 * s, .1), (0, s), (1.1 * s, .3))], m["ember"], part="water"); bl.outward(g); tag(g, tuple(dn))
    return dict(height=1., place="0.15000 0.15000 45.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.10 0.50 0.90", stages={}, grip=.8)

if __name__ == "__main__":
    K["DESIGNS"].update(sunflower_staff=staff, sun_jug=jug); K["BUDGET"] = 1200
    for w in sys.argv[1:] or list(K["DESIGNS"]):
        K["build"](w)
        for d in ("mesh", "model"):
            for f in os.listdir(os.path.join(TMP, d)): shutil.copy(os.path.join(TMP, d, f), HERE)
    shutil.rmtree(TMP)
