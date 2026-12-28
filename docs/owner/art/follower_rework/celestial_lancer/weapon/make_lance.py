"""The Celestial Lancer's lance, "First Light" (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module: python -B make_lance.py  (interpreter with bpy, numpy, pillow)
Mesh helpers, flat pixel charts and the export are the ones of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); the lance is new.
Mesh space: y along the lance, tip up, the middle of the grip is at 0 0 0. Output: first_light.txt, .png, _glow.png, .blend"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
W = "first_light"; HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py")); code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/celestial_lancer/weapon/make_lance.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); K["BUDGET"] = 1500
bl, np, material, tag, box, octa, grade, halo = (K[n] for n in ("bl", "np", "material", "tag", "box", "octa", "grade", "halo")); K["AURA"]["dawn"] = (255, 232, 190)

BODY = [(13, 2.9), (24, 3.1), (36, 3.7), (48, 4.6), (57, 5.7), (62, 6.3)]            # the crystal shaft swells towards the shoulder ...
TIP = [(60.5, 5.0), (74, 4.3), (90, 2.9), (104, 1.5), (114, .12)]                    # ... and out of it comes the long cone
def radius(y): P = BODY[:-1] + TIP; return float(np.interp(y, [p[0] for p in P], [p[1] for p in P]))
def lance():
    def facet(glow):
        """a cut face is one flat tone by the way it looks, a bright ridge on its left edge, now and then a slanted glint: white, rose, lilac and water blue as on the card"""
        def fn(c, r):
            n, h, w = c["n"], c["h"], c["w"]; k = int(round(math.degrees(math.atan2(n.x, n.z)) / 45)) % 8; band = int(c["ob"].data.polygons[c["poly"]].center.y > 60); i = np.full((h, w), [4, 2, 5, 3, 4, 1, 5, 2][(k + 3 * band) % 8])
            y, x = np.mgrid[0:h, 0:w]; i = np.where((y + 2 * x + 7 * k) % 29 < 2, 6, i); i[:, 0] = 6
            return r[i], glow * (i >= 5)
        return fn
    ICE = ("a9a4dc", "c0c2ee", "f3cfe0", "bfe4f4", "e6ecfb", "f6f6ff", "ffffff"); crystal = material("crystal", ICE, chart=facet(.22)); point = material("point", ICE, chart=facet(.42))
    G = ("7c4a1c", "b57a28", "e0a93e", "f8d470", "fff3bd"); gold = material("gold", G, lambda P, n, d, s: .8 * ((np.floor(P[..., 0] + P[..., 1] + P[..., 2]) % 9) == 0), grain=.3)
    def band(c, r):
        i = np.full((c["h"], c["w"]), 3 if c["w"] > 1 and c["h"] > 1 else 4)
        if c["n"].dot(Vector((c["ob"].data.polygons[c["poly"]].center.x, 0, c["ob"].data.polygons[c["poly"]].center.z))) < 0: i = np.maximum(0, i - 2)                  # the inner side of the ribbon is in its own shadow
        return r[i], np.zeros(i.shape)
    ribbon = material("ribbon", G, chart=band)
    white = material("white", ("a99bb8", "cdc2d6", "ece5ee", "fbf8fa", "ffffff"), grain=0, edge=0); blue = material("blue", ("171d52", "222e7c", "2f42a8", "4560cc", "7f9cf4"), grain=.2)
    gemm = material("sapphire", ("2f42a8", "4f6ee0", "8fb0ff", "dce8ff"), glow=.35, edge=.6, grain=.2)
    wrap = material("wrap", ("171d52", "222e7c", "2f42a8", "4560cc", "f8d470"), lambda P, n, d, s: np.where(np.floor(P[..., 1] + .7 * (P[..., 0] + P[..., 2]) + 40) % 6 < 1, 9, -.2), edge=0, grain=.5)

    # ---- behind the hand: grip bound in blue leather with gold thread, a gold pommel that holds one long sapphire
    tag(bl.loft("grip", [bl.ring(y, octa(w, w, .29)) for y, w in ((-13, 3.6), (-6, 4.1), (3, 4.1), (10, 3.6))], wrap, part="grip"))
    bl.lathe("collar", [(2.0, -16.4), (3.1, -16), (3.1, -14.2), (2.2, -13)], gold, 8, part="pommel"); bl.lathe("butt", [(.1, -30), (1.9, -24), (2.3, -19.5), (1.6, -16)], gemm, 4, part="pommel")
    for a in range(4): t = math.radians(45 + 90 * a); bl.move(bl.loft("claw", [bl.ring(-23.5, octa(.5, .5)), bl.ring(-19, octa(1.1, 1.1)), bl.ring(-15.5, octa(1.3, 1.3))], gold, part="pommel"), (2.1 * math.sin(t), 0, 2.1 * math.cos(t)))
    # ---- in front of the hand: the lance's own hand guard, a white bell with gold rims that opens towards the hand
    bl.lathe("guard_ring", [(2.6, 8.6), (3.5, 9), (3.5, 10.6), (2.6, 11)], gold, 8, part="guard")
    N = 8; ring = lambda r, y: [Vector((r * math.cos(math.pi / 8 + k * math.pi / 4), y, r * math.sin(math.pi / 8 + k * math.pi / 4))) for k in range(N)]
    bl.loft("bell", [ring(8.4, 8.2), ring(7.0, 11.5), ring(4.2, 15), ring(3.3, 18.5), ring(3.1, 18.4), ring(3.9, 14.4), ring(6.2, 10.8), ring(7.6, 8.2)], white, caps=(False, False), part="guard"); 
    bl.loft("rim", [ring(9.0, 7.4), ring(9.0, 8.9), ring(7.4, 8.9), ring(7.4, 7.4), ring(9.0, 7.4)], gold, caps=(False, False), part="guard")
    bl.lathe("neck", [(3.2, 18), (4.1, 18.4), (4.1, 20.2), (3.2, 20.6)], gold, 8, part="guard")
    # ---- the crystal: eight cut faces, a broken-edged shoulder, the long cone
    bl.loft("crystal", [ring(r, y) for y, r in BODY], crystal, part="crystal"); bl.loft("cone", [ring(r, y) for y, r in TIP], point, part="crystal")
    for k in range(8):                                                                 # splinters of the shoulder lie round the root of the cone, uneven like a real crystal
        a = math.pi / 8 + k * math.pi / 4 + math.pi / 8; L = (13, 8, 11, 7)[k % 4]; s = grade(bl.loft("splinter", [bl.ring(0, bl.lozenge(2.5, 1.2)), bl.ring(L * .55, bl.lozenge(1.9, 1.0)), bl.ring(L, bl.lozenge(.12, .12))], crystal, part="crystal"), lambda p: 0)
        bl.move(s, rot=(-7, 0, 0)); bl.move(s, rot=(0, 90 - math.degrees(a), 0)); bl.move(s, (5.1 * math.cos(a), 59, 5.1 * math.sin(a)))
    # ---- two gold ribbons wind up the shaft, swing wide round the shoulder and run out in points on the cone
    def wind(start, y0, y1, turns, wide, n):
        R = []
        for i in range(n + 1):
            t = i / n; y = y0 + (y1 - y0) * t; a = start + 2 * math.pi * turns * t; swell = math.exp(-((y - 58) / 11) ** 2); r = radius(y) + .9 + wide * swell; w = (1.0 + 1.5 * swell) * min(1, .15 + 6 * t, .02 + 5 * (1 - t))
            out = Vector((math.cos(a), 0, math.sin(a))); run = Vector((-math.sin(a) * 2 * math.pi * turns * r, y1 - y0, math.cos(a) * 2 * math.pi * turns * r)).normalized(); up = out.cross(run).normalized(); c = out * r + Vector((0, y, 0)); R.append([c - up * w - out * .35, c + up * w - out * .35, c + up * w + out * .35, c - up * w + out * .35])
        return tag(bl.loft("ribbon", R, ribbon, part="ribbon"), (0, 1, 0))
    wind(.4, 21, 92, 3.1, 2.9, 50); wind(.4 + math.pi, 26, 80, 2.2, 2.0, 36)
    # ---- the sun with the sapphire, on both faces of the guard: the centrepiece, the sign they also wear on the shoulder
    for z in (1, -1):
        star = [(( 4.6 if i % 2 == 0 else 2.2) * math.sin(i * math.pi / 8), (4.6 if i % 2 == 0 else 2.2) * math.cos(i * math.pi / 8)) for i in range(16)]
        s = bl.plate("sun", star, -.5, .5, gold, part="guard"); bl.move(s, rot=(-36 * z, 0, 0)); bl.move(s, (0, 13.2, z * 5.9)); bl.outward(s)
        g = bl.gem("sun_gem", 1.9, gemm, (0, 0, 0), sides=6, axis="z", part="guard"); bl.move(g, (0, 0, .2)); bl.move(g, rot=(0, 0 if z > 0 else 180, 0)); bl.move(g, rot=(-36 * z, 0, 0)); bl.move(g, (0, 13.4, z * 6.2))
    halo("tip_halo", (0, 108, 0), 6, "dawn", .35); halo("shoulder_halo", (0, 62, 0), 13, "dawn", .16)
    for o in K["bpy"].data.objects:
        if "along" not in o: tag(o)
    return dict(height=1.2, place="0.92426 0.92426 225.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.08 0.45 0.80", stages={}, grip=.21)
if __name__ == "__main__":
    K["DESIGNS"][W] = lance; K["build"](W)
    for f in ("mesh/%s.txt", "mesh/%s.png", "mesh/%s_glow.png", "model/%s.blend"): shutil.copy(os.path.join(TMP, f % W), HERE)
    shutil.rmtree(TMP)
