"""The Tempest Dancer's war fan (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module:  python -B make_fan.py   (interpreter with bpy, numpy, pillow)
Mesh helpers, flat pixel charts and export are those of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); the fan itself is new. Both hands hold the same mesh.
Mesh space: the open fan lies in the xy plane, the rivet is at 0 0 0, the leaf opens towards +y, the handle goes down -y. Output: tempest_fan.txt, .png, _glow.png, .blend, .glb"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py"))
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/tempest_dancer/weapon/make_fan.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); K["BUDGET"] = 750      # two fans in the hands: 1500
bl, np, material, tag, box, rect, octa, grade = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "grade"))

RIBS, SPREAD, LEAF, RIM, GRIP = 8, 66., 9., 24., -8.6             # number of ribs (guards included), half the opening angle, inner and outer radius of the silk, middle of the fist on the handle
A = [math.radians(-SPREAD + 2 * SPREAD * i / (RIBS - 1)) for i in range(RIBS)]; STEP = A[1] - A[0]
def fan():
    GOLD = ("6e3f16", "a86a20", "d99c32", "f4cc5e", "ffefa8")
    gold = material("gold", GOLD, lambda P, n, d, s: .7 * ((np.floor(np.hypot(P[..., 0], P[..., 1])) % 6) == 0))
    horn = material("horn", ("1a0e2c", "2a1745", "3d2362", "553583", "7a55ad"), grain=.3)
    wrap = material("wrap", ("1f1036", "331a55", "4a2878", "6a3fa3", "d99c32"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 0] + 40) % 4) < 1, 1.3, -.2), edge=0, grain=.3)
    steel = material("steel", ("8b86a6", "b9bcd2", "dfe6ee", "f6fbfc", "ffffff"), chart=lambda c, r: (r[np.clip(np.where(c["tt"] < .18, 0, np.where(c["d"] < 1.0, 3, 2)) + (c["tt"] > .7), 0, 4)], np.zeros(c["d"].shape)))
    edge = material("edge", ("2fd0c0", "6ff2e0", "d6fff8"), chart=lambda c, r: (r[np.where(c["tt"] > .55, 2, 1)], np.full(c["d"].shape, .55)))
    gem = material("gem", ("0f6e74", "22b3ac", "7af5e4", "e2fffa"), glow=.55, edge=0, grain=.2)
    hair = material("hair", ("0c4c54", "12686c", "1f8f8c", "3cb9ae", "7fe3d4"), lambda P, n, d, s: 1.1 * (np.floor(P[..., 0] * 1.01 + P[..., 2]) % 2) - .5, edge=0, grain=.3)
    def silk_chart(c, r):
        """teal silk with a gold band at both rims and one gold curl in every panel; the tone steps down towards the hand"""
        x, y = c["P"][..., 0], c["P"][..., 1]; R, a = np.hypot(x, y), np.arctan2(x, y); k = np.clip(np.floor((a - A[0]) / STEP), 0, RIBS - 2); u = ((a - A[0]) / STEP - k - .5) * STEP * R        # u: across the panel, in units
        i = np.where(R < 13, 0, np.where(R < 17.2, 1, 2)) + (np.abs(u) < .9) * (R > 17.2); g = (R < LEAF + 1.3) | (R > RIM - 2.6)
        q = np.hypot(u, R - 17.6); curl = ((np.abs(q - 1.9) < .55) & ~((u > .4) & (R < 17.4))) | ((np.abs(u - .1) < .55) & (R > 11.6) & (R < 15.2)); col = r[np.clip(i, 0, 3)]
        col = np.where(g[..., None], r[np.where((R > RIM - 1.1) | (R < LEAF + .6), 7, 6)], col); return np.where((curl & ~g)[..., None], r[6], col), np.zeros(R.shape)
    silk = material("silk", ("115c62", "1a7f80", "27a19c", "3dbdb0", "46c8ba", "a86a20", "d99c32", "f4cc5e"), chart=silk_chart)
    at = lambda a, R, side=0., z=0.: Vector((R * math.sin(a) + side * math.cos(a), R * math.cos(a) - side * math.sin(a), z)); zed = lambda i, R: (.05 if i % 2 else -.05) * R          # the silk is folded: every other rib stands forward
    # ---- the silk: seven folded panels, each a thin closed sheet
    for i in range(RIBS - 1):
        rings = [[at(A[j], R, 0, zed(j, R) + dz) for j, dz in ((i, -.25), (i, .25), (i + 1, .25), (i + 1, -.25))] for R in (LEAF, RIM)]; m = (A[i] + A[i + 1]) / 2; b = bl.loft("silk", rings, silk, part="silk"); bl.outward(b); tag(b, (math.sin(m), math.cos(m), 0))
    # ---- ribs, the two dark guards, gold shoes and the curved steel claws with their turquoise edge
    for i, a in enumerate(A):
        guard = i in (0, RIBS - 1); d = (math.sin(a), math.cos(a), 0); path = [at(a, R, 0, zed(i, R)) for R in (1.5, 12, RIM)]
        tag(bl.sweep("rib", path, octa(1, 1, .28) if guard else rect(1, 1), horn if guard else gold, scale=(lambda t: (2.0 + 1.3 * t, 2.4)) if guard else (lambda t: (.8 + .7 * t, 1.7)), part="rib"), d)
        z = zed(i, RIM); c = at(a, RIM - .2, 0, z); s = bl.loft("shoe", [[at(a, R, sx * w, z + sz * h) for sx, sz in ((-1, -1), (-1, 1), (1, 1), (1, -1))] for R, w, h in ((RIM - 4.4, .7, 1.0), (RIM - 1.6, 2.1, 1.35), (RIM + 1.6, 1.9, 1.2))], gold, part="shoe"); bl.outward(s); tag(s, d)
        curve = ((RIM + .6, 0, 1.7, .75), (RIM + 4.4, -.5, 2.1, .7), (RIM + 8.0, .5, 1.55, .5), (RIM + 11.0, 3.4, .12, .15))
        b = bl.loft("claw", [[at(a, R, o + sx * w, z + sz * h) for sx, sz in ((-1, 0), (0, 1), (1, 0), (0, -1))] for R, o, w, h in curve], steel, part="claw"); bl.outward(b); grade(b, lambda p: min(1, max(0, (math.hypot(p.x, p.y) - RIM) / 11.5))); tag(b, d)
        e = bl.sweep("edge", [at(a, R, o - w - .1, z) for R, o, w, h in curve], rect(1, 1), edge, scale=lambda t: (.75 - .35 * t, .8 - .45 * t), part="edge"); grade(e, lambda p: min(1, max(0, (math.hypot(p.x, p.y) - RIM) / 11.5))); tag(e, d)
    # ---- the rivet with its stone on both faces, the wrapped handle, the pommel ring and the tassel
    tag(bl.loft("rivet", [[Vector((x * 3.0 * s, y * 3.0 * s, z)) for x, y in ((math.cos(k * math.pi / 4 + math.pi / 8), math.sin(k * math.pi / 4 + math.pi / 8)) for k in range(8))] for z, s in ((-2.3, .72), (-1.5, 1), (1.5, 1), (2.3, .72))], gold, part="rivet"))
    for z in (1, -1): b = bl.loft("stone", [[Vector((x * r, y * r * 1.25, z * h)) for x, y in ((1, 0), (0, 1), (-1, 0), (0, -1))] for r, h in ((1.7, 2.2), (.7, 3.1))], gem, part="stone"); bl.outward(b); tag(b)
    b = bl.loft("beak", [[Vector((x * w, y, zz * t)) for x, zz in ((-1, -1), (-1, 1), (1, 1), (1, -1))] for y, w, t in ((-1.8, 2.6, 1.8), (-3.4, 1.9, 1.9))], gold, part="handle"); bl.outward(b); tag(b)
    tag(bl.sweep("handle", [Vector((0, y, 0)) for y in (-3.2, -14.2)], octa(3.3, 3.3, .28), wrap, part="handle")); box("ring", (0, -14.6, 0), (4.2, 1.5, 4.2), gold); box("pommel", (0, -16.0, 0), (2.8, 1.6, 2.8), horn); box("cap", (0, -17.2, 0), (1.8, 1.0, 1.8), gold)
    box("cord", (.3, -18.8, 0), (.8, 2.6, .8), gold, rot=(0, 0, 6)); box("bell", (.6, -20.6, 0), (2.2, 1.7, 2.2), gold, rot=(0, 0, 8))
    for x, z, lean, L in ((-.7, .3, -5, 6.4), (.6, -.5, 8, 7.4), (1.8, .4, 22, 6.2)): box("tassel", (.6 + x * .7 + math.sin(math.radians(lean)) * L / 2, -21.2 - L / 2 * math.cos(math.radians(lean)), z), (1.5, L, 1.5), hair, rot=(0, 0, lean))
    return dict(height=1.4, place="1 1 180.000", gripxyz=(0., GRIP, 0.), glow="BFFFF4 0.05 0.40 0.70", stages={}, grip=.2)

if __name__ == "__main__":
    W = "tempest_fan"; K["DESIGNS"][W] = fan; K["build"](W)
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(TMP, d)): shutil.copy(os.path.join(TMP, d, f), HERE)
    shutil.rmtree(TMP)
