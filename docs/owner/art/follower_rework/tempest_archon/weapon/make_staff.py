"""The Tempest Archon's staff, "Eye of the First Storm" (PREVIEW, nothing goes into src/). Modelled in Blender 5.3 as a Python module:  python -B make_staff.py  (interpreter with bpy, numpy, pillow)
The mesh helpers, flat pixel charts and export are the ones of ../../weapons/veilbow_brokenbond/src_tools/build.py (read, not changed); the staff itself is new.
Mesh space: y along the staff, 0 0 0 = the middle of the grip, the head lies in the xy plane. Output: storm_eye_staff.txt, .png, _glow.png, .blend, .glb"""
import math, os, shutil, sys, tempfile
sys.dont_write_bytecode = True
import bpy  # first: it brings mathutils
from mathutils import Vector
HERE = os.path.dirname(os.path.abspath(__file__)); SRC = os.path.abspath(os.path.join(HERE, "..", "..", "weapons", "veilbow_brokenbond", "src_tools", "build.py"))
code = open(SRC, encoding="utf8").read()
for a, b in (('{"veilbow": veilbow, "brokenbond": brokenbond}[wid]()', "DESIGNS[wid]()"), ("docs/owner/art/follower_rework/weapons/veilbow_brokenbond/src_tools/build.py", "docs/owner/art/follower_rework/tempest_archon/weapon/make_staff.py")): assert a in code; code = code.replace(a, b)
K = {"__name__": "kit", "__file__": SRC, "DESIGNS": {}}; exec(compile(code, SRC, "exec"), K); TMP = K["OUT"] = tempfile.mkdtemp(dir=os.environ.get("TMPDIR")); K["BUDGET"] = 1500
bl, np, material, tag, box, rect, octa, grade, halo = (K[n] for n in ("bl", "np", "material", "tag", "box", "rect", "octa", "grade", "halo"))
K["AURA"]["storm"] = (90, 150, 255)
C = Vector((0, 87, 0))                                       # the middle of the eye
polar = lambda deg, r, z=0.: C + Vector((r * math.cos(math.radians(deg)), r * math.sin(math.radians(deg)), z))

def staff():
    gold = material("gold", ("5a3312", "9a611c", "d2922c", "f2c24e", "ffeaa0"), lambda P, n, d, s: (n[2] ** 2 > .8) * (.65 + .9 * (np.abs(np.hypot(P[..., 0] - C.x, P[..., 1] - C.y) - 18.2) < .8) - 1.1 * (np.abs(np.hypot(P[..., 0] - C.x, P[..., 1] - C.y) - 16.2) < .8)), edge=0, grain=0)      # polished: on the storm arms one engraved line and one pale line that follow the curve
    deep = material("deep", ("5a3312", "7d4c18", "a96f22", "d2922c", "f2c24e"), edge=.8, grain=0)
    dark = material("dark", ("0c0e22", "141836", "1f2550", "2e3670", "4a549a"), edge=.7, grain=.35)
    wrap = material("wrap", ("131640", "1e2466", "2c3693", "3f4dbb", "f2c24e"), lambda P, n, d, s: np.where((np.floor(P[..., 1] + P[..., 0] + 60) % 6) < 1, 2.4, -.4), edge=0, grain=.4)
    cloud = material("cloud", ("9a9ccb", "c3c6e6", "e4e7f7", "f8f9ff", "ffffff"), lambda P, n, d, s: np.full(d.shape, .7), grain=0, edge=.3, glow=.15)
    light = material("light", ("8fc0ff", "cfe6ff", "ffffff"), glow=.7, edge=0, grain=0)
    # the eye: rings of one storm, a white-hot middle, a pale ring, blue, a navy rim; a few forks of lightning cross the blue
    def iris(c, r):
        t = c["tt"]; x, y = c["P"][..., 0] - C.x, c["P"][..., 1] - C.y; a = np.arctan2(y, x); i = np.select([t < .22, t < .36, t < .60, t < .82], [5, 4, 3, 2], 1)
        fork = np.abs(((a * 5 / math.tau + .16 * np.sin(t * 17)) % 1) - .5) < .085; i = np.where(fork & (t > .22) & (t < .90), 5, i); return r[i], np.select([i == 5, i == 4, i == 3], [.85, .55, .35], .10)
    eye = material("eye", ("0d1440", "1b2f9c", "2f62e6", "63a4ff", "bfe0ff", "ffffff"), chart=iris)

    # ---- the shaft: dark storm-wood, a square gold thread winding up it, foot spike, rings
    tag(bl.sweep("shaft", [Vector((0, y, 0)) for y in (-60, -20, 20, 62)], octa(4.2, 4.2, .28), dark, part="shaft"))
    for y0, y1, turns in ((13, 60, 3.25), (-50, -14, 2.5)):
        n = round(turns * 8); path = [Vector((2.35 * math.cos(math.tau * turns * i / n), y0 + (y1 - y0) * i / n, 2.35 * math.sin(math.tau * turns * i / n))) for i in range(n + 1)]
        tag(bl.sweep("spiral", path, rect(1, 1), gold, scale=lambda t: (1.7, 1.5), up=(0, 1, 0), part="spiral"))
    tag(bl.sweep("grip", [Vector((0, y, 0)) for y in (-12, 0, 12)], octa(4.8, 4.8, .28), wrap, part="grip"))
    lat = lambda name, prof, m=gold, sides=8: tag(bl.lathe(name, prof, m, sides=sides, part="ring"))
    for y in (-13.5, 13.5): lat("ring", [(2.6, y - 1.4), (3.7, y - .8), (3.7, y + .8), (2.6, y + 1.4)])
    lat("foot", [(2.4, -52), (3.8, -53.5), (3.8, -56), (2.6, -57.5), (3.0, -60), (.2, -72)])
    # ---- the neck: three gold steps, each a little wider, four thorns that bend outward
    lat("neck", [(2.4, 57), (4.0, 58.5), (4.0, 60.5), (2.9, 61.5), (3.2, 64), (5.0, 66), (5.0, 68), (3.4, 70)])
    for k in range(4):
        a = math.radians(90 * k); u = Vector((math.cos(a), 0, math.sin(a)))
        tag(bl.sweep("thorn", [Vector((0, y, 0)) + u * r for y, r in ((59, 3.2), (61.5, 5.6), (65.5, 7.0))], rect(1, 1), deep, scale=[(1.8, 1.8), (1.4, 1.4), (.2, .2)], up=(-math.sin(a), 0, math.cos(a)), part="thorn"))
    # ---- the head: two gold storm arms rise from the neck round the eye. One climbs over the top, one stops short; between their points the ring is open
    def arm(a0, a1, r0, r1, n, w0, m=gold):
        pts = []
        for i in range(n + 1): t = i / n; pts.append(polar(a0 + (a1 - a0) * t, r0 + (r1 - r0) * max(0, (t - .55) / .45) ** 1.7 + (0 if t > .12 else (1 - t / .12) * 1.5)))
        tag(bl.sweep("arm", pts, rect(1, 1), m, scale=lambda t: (w0 * (1.0 - .92 * max(0, (t - .45) / .55) ** 1.3), 5.0 - 3.8 * t), part="arm")); return pts
    A = arm(-90, -318, 16.5, 25, 18, 5.4); B = arm(-90, -8, 16.5, 25, 9, 5.4)
    # an inner rail of darker gold makes the arm two-stepped; thorns on the outside, all swept the way the storm turns
    tag(bl.sweep("rail", [polar(a, 13.4) for a in range(-104, -288, -20)], rect(1, 1), deep, scale=lambda t: (1.6, 6.2 - 3.0 * t), part="rail")); tag(bl.sweep("rail", [polar(a, 13.4) for a in range(-76, -20, 18)], rect(1, 1), deep, scale=lambda t: (1.6, 6.2 - 2.4 * t), part="rail"))
    for a, L, way in ((-148, 8.5, -1), (-196, 10.5, -1), (-244, 9.5, -1), (-50, 8.0, 1)):
        tag(bl.sweep("spike", [polar(a, 17.6), polar(a + way * 9, 17.6 + L * .55), polar(a + way * 24, 17.6 + L)], rect(1, 1), gold, scale=[(4.6, 3.0), (2.9, 2.2), (.2, .4)], part="spike"))
    # ---- the eye, a thick lens that looks to both sides
    prof = [(.01, -4.6), (2.4, -4.6), (5.6, -3.6), (7.8, -1.5), (7.8, 1.5), (5.6, 3.6), (2.4, 4.6), (.01, 4.6)]; e = bl.lathe("eye", prof, eye, sides=12, part="eye", origin=tuple(C), axis="z")
    grade(e, lambda p: min(1, math.hypot(p.x - C.x, p.y - C.y) / 7.8)); tag(e, (0, 1, 0))
    # ---- the turning cloud: two arms of cloud blocks that wind out of the eye (orbit 3 turns them about the line of sight)
    for arm_ in (0, 180):
        for i, (r, s, z) in enumerate(((8.0, 4.6, 3.4), (8.8, 5.8, 5.6), (9.4, 5.0, 7.0), (9.7, 5.4, 5.0), (10.2, 4.0, 6.0), (10.7, 3.2, 3.6), (11.3, 2.0, 2.4))):
            box("cloud", polar(arm_ - i * 23, r), (s, s, z), cloud, orbit=3)["part"] = "cloud"
    K["ORBITS"].append((3, tuple(C), (0, 0, 1), -2.2, 0))
    # ---- small lightning: three short forks from the rim of the eye to the gold
    for a, d in ((68, 1), (-168, -1), (-30, 1)):
        z = [polar(a, 7.4), polar(a + 9 * d, 9.6), polar(a - 5 * d, 11.2), polar(a + 7 * d, 13.6), polar(a + 1 * d, 16.4)]
        tag(bl.sweep("bolt", [p + Vector((0, 0, 3.4)) for p in z], rect(1, 1), light, scale=[(1.1, .9), (1.3, .9), (1.1, .9), (1.0, .8), (.3, .4)], part="bolt")); tag(bl.sweep("bolt", [p - Vector((0, 0, 3.4)) for p in z], rect(1, 1), light, scale=[(1.1, .9), (1.3, .9), (1.1, .9), (1.0, .8), (.3, .4)], part="bolt"))
    halo("eye_halo", C, 13, "storm", .42)
    return dict(height=2.75, place="0.30000 0.30000 45.000", gripxyz=(0., 0., 0.), glow="FFFFFF 0.12 0.50 0.95", stages={}, grip=.4)

if __name__ == "__main__":
    W = "storm_eye_staff"
    K["DESIGNS"][W] = staff; K["build"](W)
    for d in ("mesh", "model"):
        for f in os.listdir(os.path.join(TMP, d)): shutil.copy(os.path.join(TMP, d, f), HERE)
    shutil.rmtree(TMP)
