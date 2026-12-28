"""The Stormcaller Regent's lightning-rod sceptre and the thundercloud over the other hand (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module:  python -B make_weapon.py [storm_rod|storm_cloud]
(interpreter with bpy, numpy, pillow). Mesh helpers, flat pixel charts and export are those of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); both models are new.
Mesh space: y up along the rod, +-x = the plane of the lightning fork. Output: storm_rod / storm_cloud .txt .png _glow.png .blend"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py"))
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/stormcaller_regent/weapon/make_weapon.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR"))
bl, np, material, tag, box, rect, octa, halo, aura_path = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "halo", "aura_path"))
K["AURA"]["bolt"] = (130, 170, 255)
V3 = lambda *p: Vector(p)
def bar(name, pts, w, t, m, part, taper=lambda i: 1., role="static"):
    """a straight-edged bar along corner points (no smoothing: lightning has corners)"""
    P = [Vector(p) for p in pts]; n = len(P) - 1; return tag(bl.sweep(name, P, rect(1, 1), m, scale=[(w * taper(i / n), t * taper(i / n)) for i in range(n + 1)], part=part), tuple((P[-1] - P[0]).normalized()), role)

def storm_rod():
    GOLD = ("6b3d17", "a3681f", "d29a34", "efc65c", "ffeaa0")
    gold = material("gold", GOLD, lambda P, n, d, s: .9 * ((np.floor(P[..., 1]) % 9) == 0), edge=.8, grain=.4)
    fork = material("fork", ("a3681f", "d29a34", "f0bc48", "ffd66a", "ffeeb0"), lambda P, n, d, s: 0 * d + (.1 if abs(n[2]) > .8 else -.5), edge=1.1, grain=.3)
    lacquer = material("lacquer", ("170d13", "22141a", "301e24", "432b2f", "6b3d17"), lambda P, n, d, s: 1.7 * ((np.floor(P[..., 1] + np.abs(P[..., 0]) * 2) % 8) == 0), edge=.5, grain=.4)
    wrap = material("wrap", ("43091a", "6a0f22", "94192b", "b92a35", "d29a34"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 0] + 40) % 5) < 1, 1.6, -.2), edge=0, grain=.4)
    glass = material("glass", ("4a68d8", "6f97ff", "9cc0ff", "c8dfff", "ffffff"), glow=.35, edge=1.4, grain=.6)
    shaft = lambda y0, y1, w, m, part: tag(bl.sweep(part, [V3(0, y0, 0), V3(0, y1, 0)], octa(w, w, .28), m, part=part))
    ring = lambda y, w, h: tag(bl.lathe("ring", [(w * .42, y - h / 2), (w * .5, y - h / 4), (w * .5, y + h / 4), (w * .42, y + h / 2)], gold, sides=8, part="ring"))
    # the rod: gold, black lacquer above and below the fist, a red grip; a long earthing spike at the foot
    shaft(7, 24, 2.3, gold, "shaft"); shaft(24, 31, 2.7, lacquer, "lacquer"); shaft(31, 42, 2.9, wrap, "grip"); shaft(42, 49, 2.7, lacquer, "lacquer"); shaft(49, 69, 2.3, gold, "shaft")
    tag(bl.loft("spike", [[V3(x, y, z) for x, z in rect(w, w)] for y, w in ((0, .25), (4.5, 2.6), (7.5, 1.5))], gold, part="spike"))
    for y, w, h in ((8, 3.8, 1.6), (24, 4.0, 1.6), (31, 4.2, 1.6), (42, 4.2, 1.6), (49, 4.0, 1.6), (59, 3.4, 1.2), (61.4, 3.4, 1.2)): ring(y, w, h)
    # copper-gold wire wound round the upper shaft, as on a conductor
    W = [V3(1.75 * math.cos(a), 50.4 + 7.4 * a / (6 * math.pi), 1.75 * math.sin(a)) for a in np.linspace(0, 6 * math.pi, 25)]; tag(bl.sweep("wire", W, rect(.7, .7), fork, part="wire"))
    # head: a cloud-scroll cup, two forks of lightning that lean apart, bend and close to a point round the storm glass, the short side prong of the card on one side
    for s in (-1, 1):
        for x, y, w, h, t in ((1.9, 68.2, 3.4, 3.0, 4.0), (4.6, 70.2, 3.2, 3.2, 3.2), (6.6, 72.6, 2.2, 2.4, 2.4)): box("cloud_cup", (s * x, y, 0), (w, h, t), gold)
        bar("fork", [(s * 1.6, 69, 0), (s * 6.6, 76, 0), (s * 4.0, 80.5, 0), (s * 8.2, 87.5, 0), (s * 3.6, 93.5, 0)] + ([(4.6, 97, 0), (.6, 105, 0)] if s > 0 else [(-1.4, 97.5, 0)]), 2.3, 2.5, fork, "fork", lambda t, s=s: 1. if t < .7 else 1.25 - .95 * (t - .7) / .3 if s < 0 else 1.05 - .85 * (t - .7) / .3)
    bar("prong", [(-5.8, 75.2, 0), (-10.8, 77.4, 0), (-10.2, 80.2, 0), (-14.6, 83.4, 0)], 1.8, 2.0, fork, "fork", lambda t: 1.1 - .85 * t); bar("prong", [(7.4, 86.4, 0), (11.4, 88.6, 0), (12.8, 93.0, 0)], 1.6, 1.8, fork, "fork", lambda t: 1.1 - .8 * t)
    tag(bl.loft("storm_glass", [[V3(x, y, z) for x, z in octa(w, w, .3)] for y, w in ((72.5, .8), (77, 5.0), (81, 5.2), (88.5, .6))], glass, part="storm_glass")); box("stem", (0, 71, 0), (2.4, 4, 2.4), gold)
    halo("glass_halo", (0, 79.5, 0), 8.5, "bolt", .38, planes="xz")
    return dict(height=1.8, place="0.92426 0.92426 225.000", gripxyz=(0., 36.5, 0.), glow="FFFFFF 0.08 0.45 0.85", stages={}, grip=.35)

def storm_cloud():
    """voxel thundercloud: every puff is three boxes crossing each other; white at the top, storm blue in the middle, indigo below, lit from inside; bolts with corners reach down to the fingers"""
    R = ("23206a", "35389c", "4c5cd8", "6f8cff", "a4c0ff", "dbe8ff", "ffffff")
    def chart(c, r):
        P, n = c["P"], c["n"]; y = P[..., 1]; blot = K["noise"](P + .5 * np.array(tuple(n)), 2.4, 5); i = 2.55 + y * .17 + 1.1 * n[1] + 1.3 * (blot - .5) + .35 * (abs(n[2]) > .8); i = np.where(c["d"] < .9, i + .5, i); return r[np.clip(np.round(i), 0, 6).astype(int)], np.zeros(y.shape)
    puff_m = material("puff", R, chart=chart); core = material("core", ("8fb8ff", "c4dcff", "f0f6ff", "ffffff"), glow=.3, edge=0, grain=1.2); bolt = material("bolt", ("c4dcff", "e9f3ff", "ffffff"), glow=.9, edge=0, grain=.3)
    def puff(x, y, z, r, orbit=0):
        for w, h, d in ((2 * r, 1.25 * r, 1.3 * r), (1.3 * r, 1.25 * r + .16, 2 * r), (1.42 * r, 1.9 * r, 1.42 * r)): box("puff", (x, y, z), (w, h, d), puff_m, orbit=orbit)
    box("core", (0, -.6, 0), (12, 6.6, 9), core)
    for p in ((-1.5, 6.2, .5, 5.2), (4.6, 4.2, -1.8, 4.2), (-6.8, 2.4, -1.5, 4.6), (2.2, 2.0, 5.2, 3.9), (-3.4, 1.0, -5.6, 4.1), (8.2, .6, 1.6, 3.7), (-4.6, -3.0, 3.8, 3.5), (3.8, -3.4, -3.6, 3.7), (.2, 10.6, -.8, 3.0)): puff(*p)
    # the outer wisps drift round the heart on their own
    for a, r, y, s in ((15, 13.2, -.6, 2.5), (62, 12.6, 1.8, 1.7), (140, 13.4, .2, 2.3), (185, 13.0, -1.6, 1.6), (255, 13.0, .8, 2.6), (305, 12.8, -1.2, 1.8)): puff(r * math.cos(math.radians(a)), y, r * math.sin(math.radians(a)), s, 3)
    K["ORBITS"].append((3, (0, 0, 0), (0, 1, 0), 1.2, 0.0))
    for pts, w in (([(-2, -3, 3), (-3.6, -8, 4), (-.6, -9.6, 3), (-2.6, -15.5, 2.4)], 1.5), ([(3, -4, -1), (6.4, -8.4, -.6), (4.0, -10.4, .4), (6.0, -14.0, 1.4)], 1.3), ([(6, 3, 3), (12.0, 6.0, 4), (11.0, 8.6, 3.6), (16.0, 12.4, 4.4)], 1.2), ([(-6, 2, 2), (-12.0, 4.2, 3), (-11.6, 7.0, 2.6), (-16.6, 8.6, 3)], 1.2), ([(-1, 3, 5), (-3, 5.6, 7.6), (1.4, 2.6, 9.0), (-1.0, -1.6, 8.0), (3.0, -4.0, 7.4)], 1.1)):
        bar("bolt", pts, w, w, bolt, "bolt", lambda t: 1.1 - .7 * t)
    halo("cloud_halo", (0, 0, 0), 21, "bolt", .30, planes="xz")
    return dict(height=.75, place="0.92426 0.92426 225.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.12 0.45 0.90", stages={}, grip=.5)

if __name__ == "__main__":
    K["DESIGNS"].update(storm_rod=storm_rod, storm_cloud=storm_cloud)
    for w in sys.argv[1:] or ("storm_rod", "storm_cloud"):
        K["build"](w)
        for d, e in (("mesh", ".txt"), ("mesh", ".png"), ("mesh", "_glow.png"), ("model", ".blend")): shutil.copyfile(os.path.join(TMP, d, w + e), os.path.join(HERE, w + e))
    shutil.rmtree(TMP)
