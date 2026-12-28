"""The Titan's shield "The Ashen Keep": the curved front of a bronze tower, carried on one arm. PREVIEW ONLY.   <python with bpy> make_keep.py   -> ashen_keep.blend, .txt (mesh), .png, _glow.png, and its place in the fist in ../source/after.json
Geometry scripted in Blender's Python module (bpy) with the weapon lane's kit (../../weapons/gear_lower_ranks/source/kit.py, read, not changed); pixels painted by script from the rules below.
1 unit = SIZE body pixels. +y up, +z out of the shield, the drum's axis is x = z = 0; the fist closes round the bar at (GX, 0, GZ)."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"))
import bpy, bmesh, numpy as np
from mathutils import Vector
from kit import Kit, Mat, noise
D, GX, GZ, ID = 2., -2., -2.4, "ashen_keep"                                                            # texels a body pixel; the bar; file name
SIZE = .88
LEAN, OUTWARD, FACE = 22, 8, 30                                                                 # the left arm at rest (forward, out) and how far the keep looks to their left
N, HALF = 11, 84.; STEP = 2 * HALF / N; Y0, Y1 = -13.4, 8.6                                    # facets of the wall, half its arc, foot and walk of the tower
R = lambda y: 9.5 - 1.0 * (y - Y0) / (Y1 - Y0)
on = lambda deg, r, y: (r * math.sin(math.radians(deg)), y, r * math.cos(math.radians(deg)))
BR = "2a1a18 573a28 865d36 b4864c d8ae6a f5e0ae"
CRACK = [(38, 10.4), (43, 7.6), (35, 5.6), (42, 3), (33, .6), (39, -2.4), (31, -5.4), (36, -8)]                     # degrees, height

class Bronze(Mat):
    """polished metal on a drum: broad bands of light and shade that run up the wall, one value a facet"""
    def paint(self, P, n, cv, cc, Q, m): b = self.base; self.base = b - .13 + .11 * math.cos(3.6 * math.atan2(n[0], n[2]) + .5); q = super().paint(P, n, cv, cc, Q * 0, m); self.base = b; return q
def marks(joints, course=4., seam=0.):
    """what is painted on the wall: courses of plates (dark joint, light lip under it), and the crack that runs from the broken merlon down to the gate band"""
    def f(P, n):
        a = np.degrees(np.arctan2(P[:, 0], P[:, 2])); y = P[:, 1]; side = abs(n[1]) < .5; out = np.zeros(len(P), bool) + (side and n[0] * P[:, 0].mean() + n[2] * P[:, 2].mean() > 0)
        if joints:
            row = np.floor((y - Y0) / course); fy = (y - Y0) - row * course; fa = ((a + 200 + (row % 2) * STEP) % (2 * STEP)); yield out & ((fy < .5) | (fa < 3.4)), "573a28", 0; yield out & (fy >= .5) & (fy < 1.) & (fa >= 3.4), "d8ae6a", 0
            yield out & (((fa > 6.8) & (fa < 10.2)) | (fa > 2 * STEP - 3.4)) & (((fy > 1.) & (fy < 1.5)) | ((fy > course - 1.) & (fy < course - .5))), "f5e0ae", 0       # the rivets of each plate
        yield out & (noise(P, .55, 5) > .88) & (y < 0), "573a28", 0                              # soot and pits towards the foot
        d = np.full(len(P), 99.)
        for (a0, y0), (a1, y1) in zip(CRACK, CRACK[1:]):
            p, q = np.array([a0 * .157, y0]), np.array([a1 * .157, y1]); X = np.stack([a * .157, y], 1); t = np.clip((X - p) @ (q - p) / ((q - p) @ (q - p)), 0, 1); d = np.minimum(d, np.hypot(*(X - p - t[:, None] * (q - p)).T))
        yield out & (d < .85), "f5e0ae", 0; yield out & (d < .52), "1a1114", 0
    def g(P, n): return list(f(P, n))
    return g

def keep():
    k = Kit(ID); wall = Bronze(BR, "steel", .10, .47, decal=marks(True), contrast=1.5); plain = Bronze(BR, "steel", .10, .50, decal=marks(False), contrast=1.5); trim = Bronze(BR, "metal", .12, .56, contrast=1.4); dark = Mat("1d1416 33231c 4a3323 5d4128", "calm", .1, .5)
    light = Mat("eeb457 ffdc90 fff0c4", "calm", 0, .5, glow=("ffdc90", .55)); hide = Mat("2c1b18 45291f 633a29 81503a", "wrap", .1, .5, pitch=1.6); stone = Mat("3b3435 645a58 8b7f7a b0a49c d6ccc2", "stone", .16, .55)
    def arc(y0, y1, up, thick, mat, name, a0=-HALF, a1=HALF, caps=True):
        """a piece of the round wall: N facets, `up` proud of the wall, `thick` deep"""
        n = max(1, round((a1 - a0) / STEP)); bm = bmesh.new(); ring = [[bm.verts.new(on(a0 + (a1 - a0) * i / n, R(y) + up - t, y)) for y, t in ((y0, thick), (y0, 0), (y1, 0), (y1, thick))] for i in range(n + 1)]
        for p, q in zip(ring, ring[1:]):
            for j in (0, 1, 2, 3) if caps else (1, 3): bm.faces.new((p[j], p[(j + 1) % 4], q[(j + 1) % 4], q[j]))
        bm.faces.new(ring[0]); bm.faces.new(ring[-1]); return k.add(bm, mat, name, density=D)
    def box(deg, y, off, size, mat, name, roll=0, x=0, **kw): p = on(deg, R(y) + off, y); c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg)); return k.box((p[0] + x * c, y, p[2] - x * s), size, mat, name, (0, deg, roll), density=D, **kw)
    # ---- the wall: a flared foot, three courses between two riveted bands, a walk with merlons; one merlon has broken away where the crack begins
    arc(Y0, -11.4, 1.1, 2.4, trim, "foot"); arc(-11.4, -3.4, 0, 1.3, wall, "gate storey", caps=False); arc(-3.4, -1.9, .7, 1.9, trim, "band 1"); arc(-1.9, 4.4, 0, 1.3, plain, "hall storey", caps=False); arc(4.4, 5.9, .7, 1.9, trim, "band 2"); arc(5.9, 7.2, 0, 1.3, wall, "upper storey", caps=False); arc(7.2, Y1, 1.2, 2.6, trim, "walk")
    for i in range(N):
        a = -HALF + STEP * (i + .5)
        for y, up in ((-12.4, 1.2), (-2.65, .8), (5.15, .8), (7.9, 1.3)):
            if not (abs(a) < 20 and y < -5): box(a, y, up, (.95, .95, .7), trim, "rivet")
        if i % 2 == 0 and abs(a) < 90:
            broken = 30 < a < 50; h = 1.3 if broken else 3.3; p = on(a, R(Y1) + .1, 0); k.box((p[0], Y1 + h / 2, p[2]), (3.5, h, 2.1), wall if not broken else stone, "merlon", (0, a, 9 if broken else 0), density=D, bevel=.0)
            if not broken: k.box((p[0], Y1 + 3.6, p[2]), (4.0, .9, 2.6), trim, "merlon cap", (0, a, 0), density=D)
    for s in (-1, 1):                                                                           # a slim round turret closes the wall on either side
        x, _, z = on(s * (HALF + 3), R(0) - .3, 0); k.lathe([(Y0 - .4, 2.4), (-11.2, 2.4), (-11., 1.8), (8.4, 1.7), (8.8, 2.4), (11.2, 2.4), (11.4, 1.5), (12.2, 1.3)], plain, "turret", 6, (x, 0, z), density=D)
        for y in (-2.65, 5.15): k.lathe([(y - .85, 2.35), (y + .85, 2.35)], trim, "turret band", 6, (x, 0, z), density=D)
    # ---- the gate: a dark arch with a portcullis, warm light far behind it
    z = R(-7) + .1; w, h = 2.5, -6.2; arch = [(-w, -11.8), (w, -11.8), (w, h)] + [(w * math.cos(t), h + w * math.sin(t)) for t in (math.pi / 4, math.pi / 2, 3 * math.pi / 4)] + [(-w, h)]
    k.prism(arch, z, .25, dark, "gate dark", density=D)
    for x, y in ((-1.25, -9.8), (1.25, -9.8), (-1.25, -7.4), (1.25, -7.4)): k.box((x, y, z + .3), (.9, 1.1, .1), light, "gate light", density=D)
    for x in (-1.8, 0, 1.8): k.box((x, -8.5 + .3 * (x == 0), z + .65), (.55, 6.2 + .8 * (x == 0), .5), trim, "bar", density=D)
    for y in (-10.7, -8.5, -6.3): k.box((0, y, z + .5), (4.8, .55, .4), trim, "bar", density=D)
    for s in (-1, 1): k.box((s * 3.2, -9., z + .1), (1.4, 5.8, 2.2), stone, "jamb", density=D)
    for i, t in enumerate((22, 56, 90, 124, 158)): r = 3.35 + .3 * (i == 2); k.box((r * math.cos(math.radians(t)), h + .1 + r * math.sin(math.radians(t)), z + .1 + .25 * (i == 2)), (2.05, 1.5 + .7 * (i == 2), 2.2), stone, "arch stone", (0, 0, t - 90), density=D)
    # ---- the sun wheel of the brooches over the gate, two lit arrow slits beside it
    z = R(1) + .1; k.prism([(3.3 * math.cos(math.tau * (i + .5) / 10), 1.3 + 3.3 * math.sin(math.tau * (i + .5) / 10)) for i in range(10)], z + .1, .55, dark, "wheel", density=D); k.ring(2.95, .55, trim, "wheel rim", 10, 4, (0, 1.3, z + .7), a0=18, a1=378, density=D)
    for i in range(4): k.box((0, 1.3, z + .75), (5.4, .6, .5), trim, "spoke", (0, 0, 45 * i), density=D)
    k.lathe([(0, 1.25), (.5, 1.25), (1.1, .5)], trim, "hub", 6, (0, 1.3, z + .7), (90, 0, 0), density=D)
    for s in (-1, 1): a = s * 2 * STEP + s * 6; box(a, 1.3, .15, (2.3, 5.4, .9), trim, "slit frame"); box(a, 1.3, .55, (1.1, 4.2, .3), dark, "slit"); box(a, 1.3, .7, (.5, 3.4, .1), light, "slit light")
    # ---- behind: the bar in the fist on two iron arms, a hide strap for the forearm (it leans back as the arm does)
    k.box((GX, 0, GZ), (8.4, 1.5, 1.5), hide, "grip", density=D, bevel=.3); inner = lambda x: math.sqrt((R(0) - 1.) ** 2 - x * x)
    for d in (-4.5, 4.5): x = GX + d; z = inner(x); k.box((x, 0, (GZ - .9 + z) / 2), (1.1, 1.9, z - GZ + .9), trim, "arm of the grip", density=D); k.box((x, 0, z - .1), (2.4, 4.0, .9), dark, "grip plate", (0, math.degrees(math.asin(x / R(0))), 0), density=D)
    y, zb = 6.6, GZ - 6.6 * math.tan(math.radians(LEAN))
    for d in (-3.7, 3.7): z = inner(GX + d); k.box((GX + d, y, (zb - 3.0 + z) / 2), (.7, 2.4, z - zb + 3.0), hide, "strap side", density=D)
    k.box((GX, y, zb - 3.1), (8.1, 2.4, .7), hide, "strap", density=D); k.box((GX, y, zb - 3.5), (2.0, 1.9, .6), trim, "buckle", density=D)
    return k

def place():
    """the shared tool sets the middle of a slice of the mesh on "at"; this writes the "at" that brings the bar into the middle of the left fist"""
    Q = [np.array([float(x) for x in v[2:22]]).reshape(4, 5)[:, :3] for v in (l.split() for l in open(os.path.join(HERE, ID + ".txt"))) if v and v[0] == "q" and int(v[1]) < 3]; A = np.concatenate(Q); lo, hi = A[:, 1].min(), A[:, 1].max(); grip = -lo / (hi - lo); near = A[np.abs(A[:, 1]) < .06 * (hi - lo)]; c = (near.min(0) + near.max(0)) / 2
    a, t = math.radians(LEAN), math.radians(90 - FACE); tip, edge = np.array((0, math.cos(a), math.sin(a))), np.array((0, -math.sin(a), math.cos(a))); e = edge * math.cos(t) + np.cross(edge, tip) * math.sin(t); T = np.stack([-e, tip, np.cross(-e, tip)], 1); at = np.array((6, 13.4, .2)) - T @ np.array((GX - c[0], 0, GZ - c[2])) * SIZE
    f = os.path.join(HERE, "..", "source", "after.json"); s = json.load(open(f)); s["pose"]["arm_l"] = [LEAN, OUTWARD, 0]; s["weapons"] = [{"hand": "l", "mesh": f"../weapon/{ID}.txt", "tex": f"../weapon/{ID}.png", "glow": f"../weapon/{ID}_glow.png", "length": round(float(hi - lo) * SIZE / 16, 4), "grip": round(float(grip), 4), "tilt": LEAN, "twist": 90 - FACE, "at": [round(float(v), 2) for v in at]}]; json.dump(s, open(f, "w"), indent=1)

if __name__ == "__main__":
    k = keep(); bpy.ops.wm.read_factory_settings(use_empty=True)
    for p in k.parts: me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(p["name"], me))
    bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, ID + ".blend"))
    n = k.build(HERE, (.5, .5, 90, SIZE / 16), 0., ("FFDC90", .05, .5, .9))["quads"]; assert n <= 1500, n
    place()
