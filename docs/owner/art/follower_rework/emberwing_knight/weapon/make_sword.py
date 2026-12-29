"""The Emberwing Knight's sword, "Cinderflow" (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module: python -B make_sword.py  (interpreter with bpy, numpy, pillow)
The mesh helpers, the flat pixel charts and the export are the ones of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); the sword itself is new.
Mesh space: y along the sword (tip up), x = the two edges, z = thickness, the middle of the fist is 0 0 0. Output: cinderflow.txt, .png, _glow.png, .blend, .glb"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py"))
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/emberwing_knight/weapon/make_sword.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); K["BUDGET"] = 1500
bl, np, material, tag, box, rect, octa, grade, halo, aura_path, noise = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "grade", "halo", "aura_path", "noise"))
K["AURA"]["fire"] = (255, 122, 32)
FIRE = ("7e1420", "b8241c", "e6501c", "ff8a24", "ffc040", "ffe68a", "fffbe0")          # deep red -> near-white

GUARD, ROOT, TIP = 7.6, 9.5, 64.0
mid = lambda y: 1.5 * max(0, (y - 14) / 50) ** .8 * math.sin((y - 14) / 6.6)                                                     # the blade flows from side to side, more towards the point
def half(y): t = (y - ROOT) / (TIP - ROOT); return (2.7 - .9 * t + .35 * math.sin(y / 2.6)) * min(1, (1 - t) / .22) ** .8        # half width; the last fifth runs out into the point
def cinderflow():
    def flow(c, r):
        """fire that streams to the point: long slanted tongues of colour, hot along the middle, red along the edges"""
        P, d = c["P"], c["d"]; x, y = P[..., 0], P[..., 1]; m = np.vectorize(mid)(y); q = np.abs(x - m); s = np.floor(y - 1.6 * q)
        i = 5.2 - 1.45 * q + 1.1 * (noise(np.stack([np.floor(x * .7), s // 5, 0 * x], -1), 1, 3) - .5) + .9 * (s % 7 < 2) - .6 * (y > 55); i = np.clip(np.round(i), 1, 5).astype(int); return r[i], .16 + .07 * i
    def rim(c, r): y = c["P"][..., 1]; i = np.where(np.floor(y) % 6 < 2, 3, 2); i = np.where(np.floor(y) % 11 == 0, 4, i); return r[i], .22 + .06 * i
    def lick(c, r): t = c["tt"]; i = np.clip(np.round(4.6 - 4.2 * t), 0, 6).astype(int); return r[i], .40 - .22 * t
    def heart(c, r): y = c["P"][..., 1]; i = np.where(np.floor(y) % 9 < 2, 5, 6); i = np.where(y > 53, 5, i); return r[i], np.full(y.shape, .55)
    blade, edge, tongue, core = (material(n, FIRE, chart=f) for n, f in (("blade", flow), ("rim", rim), ("tongue", lick), ("core", heart)))
    iron = material("iron", ("120d18", "1f1726", "30243a", "473654", "6a5576"), lambda P, n, d, s: .7 * ((np.floor(P[..., 0] * .5 + P[..., 1]) % 7) == 0), edge=1.1, grain=.35)
    gold = material("gold", ("5a2c16", "8f4c1d", "c67a2a", "eda945", "ffdf94"), lambda P, n, d, s: .7 * ((np.floor(P[..., 0] + P[..., 1]) % 6) == 0), edge=.7, grain=.35)
    wrap = material("wrap", ("120d18", "1c1522", "2b2032", "3d2e45", "7e4a2a"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 0] * n[2] + 40) % 4) < 1, 2.4, -.2), edge=0, grain=.4)
    gem_m = material("gem", ("9a1c1c", "c8321a", "f0601e", "ff8a24", "ffb84a"), lambda P, n, d, s: 1. * (d > 1), glow=.3)

    # ---- the blade: one flat six-sided body, a hot ridge that swims against the body's curve on both faces, tongues of flame that leave the edges towards the point
    Y = [ROOT + (TIP - ROOT) * k / 15 for k in range(16)]; R = []
    for y in Y: w = max(.1, half(y)); z = .95 * min(1, w / 1.6) + .1; R.append([Vector((mid(y) + a * w, y, b * z)) for a, b in ((1, 0), (.62, 1), (-.62, 1), (-1, 0), (-.62, -1), (.62, -1))])
    body = tag(bl.loft("blade", R, blade, part="blade")); body.data.materials.append(edge)
    side = tag(bl.loft("rims", [[Vector((mid(y) + k * .98 * max(.1, half(y)), y, 0)) + Vector((0, 0, 0)) + Vector((k * a, 0, b)) for a, b in ((.55, 0), (-.5, .55), (-.5, -.55))] for k in (1,) for y in Y[:-1]], edge, part="rim")); 
    side2 = tag(bl.loft("rims2", [[Vector((mid(y) - .98 * max(.1, half(y)) - a, y, b)) for a, b in ((.55, 0), (-.5, -.55), (-.5, .55))] for y in Y[:-1]], edge, part="rim"))
    for s in (1, -1):
        L = [ROOT + 1 + 47 * k / 13 for k in range(14)]; rg = []
        for i, y in enumerate(L): w = (.95 if i % 2 else .6) * min(1, (59.5 - y) / 12); x = mid(y) + .55 * math.sin(y / 3.1); rg.append([Vector((x - w, y, s * .75)), Vector((x + w, y, s * .75)), Vector((x + .35 * w, y, s * 1.45)), Vector((x - .35 * w, y, s * 1.45))])
        o = bl.loft("core", rg, core, part="core"); bl.outward(o); tag(o)
    # tongues: (height on the edge, side, length, width, how far they bow out)
    for y, k, L, W, out in ((13, 1, 10, 2.2, 2.3), (17, -1, 12, 2.4, 2.8), (23, 1, 12.5, 2.4, 2.9), (28.5, -1, 9, 2.0, 1.9), (33, 1, 9.5, 2.1, 2.1), (37.5, -1, 12, 2.2, 2.6), (43, 1, 10, 1.9, 2.2), (49, -1, 8.5, 1.7, 1.7), (52.5, 1, 7, 1.4, 1.3)):
        e = lambda yy: mid(min(yy, 62)) + k * half(min(yy, 62)) * .8; rg = []
        for t, w, o in ((0, .5, -.45), (.32, 1, .3), (.68, .6, .85), (1, .06, .8)):
            yy = y + L * t; x = e(yy) + k * o * out; rg.append([Vector((x + a * w * W / 2, yy - k * a * 1.0, b * (.75 * w + .1))) for a, b in ((1, -1), (1, 1), (-1, 1), (-1, -1))])
        f = bl.loft("tongue", rg, tongue, part="tongue"); bl.outward(f); tag(grade(f, lambda p, y=y, L=L: min(1, max(0, (p.y - y) / L))))
    aura_path("aura", [Vector((mid(y), y, 0)) for y in (10, 21, 32, 43, 54, 63)], lambda t: 2.4 - 1.2 * t, 6.0, "fire", .34, sides=("+", "-"), fade=.15)
    # ---- the black hilt: a crescent guard of iron with a bright copper edge, two hooks that close round the root of the fire, an ember stone on both faces
    for k in (1, -1):
        horn = [(0, 6.6), (3.2, 7.2), (6.4, 6.6), (9.2, 4.6), (10.8, 1.6)]                                                       # sweeps out and back towards the hand, as on the card
        hw = (2.0, 1.75, 1.45, .95, .12); n = len(horn); rg, cu = [], []
        for i, (x, y) in enumerate(horn):
            a, b = horn[max(0, i - 1)], horn[min(n - 1, i + 1)]; t = Vector((b[0] - a[0], b[1] - a[1], 0)).normalized(); q = Vector((-t.y, t.x, 0)); c = Vector((x, y, 0)); w, z = hw[i], 1.5 - .28 * i
            rg.append([Vector((k * p.x, p.y, p.z)) for p in (c + q * w + Vector((0, 0, z * .7)), c - q * w + Vector((0, 0, z)), c - q * w - Vector((0, 0, z)), c + q * w - Vector((0, 0, z * .7)))])
            cu.append([Vector((k * p.x, p.y, p.z)) for p in (c + q * (w + .75 * (i < n - 1)) + Vector((0, 0, z * .35)), c + q * (w - .35) + Vector((0, 0, z + .12)), c + q * (w - .35) - Vector((0, 0, z + .12)), c + q * (w + .75 * (i < n - 1)) - Vector((0, 0, z * .35)))])
        for nme, g_, m in (("horn", rg, iron), ("horn_edge", cu, gold)): o = bl.loft(nme, g_, m, part="guard"); bl.outward(o); tag(o, (k, .3, 0))
        hook = [(2.0, 8.0), (4.6, 10.0), (5.6, 13.0), (4.2, 16.4)]; hh = (1.2, 1.05, .8, .1); rg = []
        for (x, y), w in zip(hook, hh): rg.append([Vector((k * (x + a * w), y - a * .5 * w, b * (.35 + .75 * w))) for a, b in ((1, -1), (1, 1), (-1, 1), (-1, -1))])
        o = bl.loft("hook", rg, gold, part="guard"); bl.outward(o); tag(o)
    box("block", (0, 7.2, 0), (5.2, 4.8, 3.6), iron); box("collar", (0, 4.4, 0), (4.0, 1.2, 3.8), gold)
    for s in (1, -1):
        rg = [[Vector((a * w, 8.2 + b * w * 1.45, s * z)) for a, b in ((1, 0), (0, 1), (-1, 0), (0, -1))] for w, z in ((2.5, 1.6), (2.5, 2.1), (1.9, 2.4))]; o = bl.loft("seat", rg, gold, part="gem"); bl.outward(o); tag(o)
        rg = [[Vector((a * w, 8.2 + b * w * 1.45, s * z)) for a, b in ((1, 0), (0, 1), (-1, 0), (0, -1))] for w, z in ((1.6, 2.3), (1.6, 2.7), (.6, 3.2))]; o = bl.loft("stone", rg, gem_m, part="gem"); bl.outward(o); tag(o)
    tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-7.4, -2.4, .6, 3.9)], octa(1, 1, .28), wrap, scale=[(2.7, 2.7), (3.2, 3.0), (3.2, 3.0), (2.9, 2.8)], part="grip"))
    box("ring", (0, -7.7, 0), (3.5, 1.1, 3.4), gold); p = bl.loft("pommel", [bl.ring(y, rect(w, d)) for y, w, d in ((-8.2, 2.4, 2.4), (-9.8, 4.2, 3.2), (-11.2, 3.2, 2.6), (-13.2, .5, .5))], iron, part="pommel"); bl.outward(p); tag(p)
    for s in (1, -1): o = bl.loft("spark", [[Vector((a * w, -9.9 + b * w, s * z)) for a, b in ((1, 0), (0, 1), (-1, 0), (0, -1))] for w, z in ((1., 1.3), (1., 1.8), (.3, 2.1))], gem_m, part="pommel"); bl.outward(o); tag(o)
    return dict(height=1.2, place="0.92426 0.92426 225.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.08 0.50 0.85", stages={}, grip=.171)

if __name__ == "__main__":
    W = "cinderflow"; K["DESIGNS"][W] = cinderflow; K["build"](W)
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(TMP, d)): shutil.copy(os.path.join(TMP, d, f), HERE)
    shutil.rmtree(TMP)
