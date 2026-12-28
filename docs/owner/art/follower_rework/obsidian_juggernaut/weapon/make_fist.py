"""The Kilnfist: the Obsidian Juggernaut's own right forearm and fist, a maul of black glass (PREVIEW, not in the mod).   <python with bpy> make_fist.py   -> obsidian_maulfist.blend, .txt, .png, _glow.png
Geometry: scripted in Blender's Python module (bevelled and hewn blocks, convex hulls) with the weapon lane's kit; pixels painted by script, one texel = one skin pixel.
1 unit = 1 model pixel. +y = from the elbow to the knuckles, +x = front (the back of the hand), +z = towards the body (the thumb's side). The middle of the arm is x 0, z 0; y 0 lies 12 pixels above the end of the arm."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "..", "..", "weapons", "gear_lower_ranks", "source"))
import bpy, bmesh, numpy as np
from mathutils import Matrix, Vector
from kit import Kit, Mat, noise, hexc
NAME, GLASS, LAVA = "obsidian_maulfist", "110c14 211924 372a3a 574557 8d7787 b9a3b0", ("c23a10", "f0641a", "ff9328", "ffc04a", "fff0a6")

class Glass(Mat):
    """volcanic glass: every facet is cut once by a slanted line, one half light, one dark; the rim is lit. cracks: polylines (points, reach along the normal axis) in the fist's own space that burn"""
    def __init__(self, base=.40, cracks=(), side=None): super().__init__(GLASS, base=base); self.cracks, self.side = cracks, side
    def paint(self, P, n, convex, concave, Q, m):
        ax = int(np.argmax(np.abs(n))); u, v = [k for k in range(3) if k != ax]; r = float(noise(np.array([np.round(m, 2) * 9.7 + np.round(Q.mean(0), 1)]), 1, 3)[0]); c = Q.mean(0); lean = 1 if r > .5 else -1
        half = ((Q[:, u] - c[u]) * lean + (Q[:, v] - c[v]) * (.6 + r * .8) + (r - .5) * 2) > 0
        w = np.full(len(P), self.base) + .10 * abs(n[0]) - .05 * abs(n[2]) - .10 * n[1] + (r - .5) * .16 + np.where(half, .10, -.09) + np.where(Q[:, 1] < c[1], .30, 0) * (convex < .8) - .12 * (convex < .8) * (Q[:, 1] >= c[1]) - .2 * (concave < .8)
        rgb = self.ramp[np.clip((w * 6).astype(int), 0, 5)].copy(); g = np.zeros((len(P), 4))
        for pts, front in self.cracks:
            if (n[2] * -1 if front == "out" else n[0] * front) < .35: continue
            d = np.full(len(P), 99.); q = P[:, [0 if front == "out" else 2, 1]]
            for a, b in zip(pts, pts[1:]):
                a, b = np.array(a, float), np.array(b, float); t = np.clip((q - a) @ (b - a) / max(1e-9, (b - a) @ (b - a)), 0, 1); d = np.minimum(d, np.linalg.norm(q - a - t[:, None] * (b - a), axis=1))
            hot = d < .62; heat = np.clip(4 - (d * 2.2 + noise(P, .5, 5) * 2.2).astype(int), 1, 4)
            for k in range(1, 5): s = hot & (heat == k); rgb[s] = hexc(LAVA[k]); g[s, :3], g[s, 3] = hexc("ff7a1e"), 26 + 12 * k
        return rgb, g
class Fire(Mat):
    """the melt inside, seen only through the gaps"""
    def __init__(self): super().__init__("c23a10 f0641a ff9328 ffc04a")
    def paint(self, P, n, convex, concave, Q, m):
        k = 1 + (noise(P, .45, 9) * 3).astype(int); rgb = np.array([hexc(c) for c in LAVA])[k]; return rgb, np.c_[np.tile(hexc("ff7a1e"), (len(P), 1)), np.full(len(P), 50.)]
class Gold(Mat):
    """clean bands: a lit upper edge, a dark lower one, a glint every few pixels"""
    def __init__(self): super().__init__("54280e 925216 cb8528 efb64a ffe394")
    def paint(self, P, n, convex, concave, Q, m):
        up = Q[:, 1] < Q[:, 1].mean(); v = 2 - (n[1] > .5) + (n[1] < -.5) + ((convex < .9) & up) - ((convex < .9) & ~up) - (concave < .8) + ((convex < .9) & up & (np.floor(P[:, 0] + P[:, 2]) % 5 == 0)); return self.ramp[np.clip(v.astype(int), 0, 4)].copy(), np.zeros((len(P), 4))
GOLD = Gold()

def hull(pts):
    bm = bmesh.new(); [bm.verts.new(p) for p in pts]; r = bmesh.ops.convex_hull(bm, input=bm.verts[:]); bmesh.ops.delete(bm, geom=[g for g in r["geom_interior"] if isinstance(g, bmesh.types.BMVert)], context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=.12, verts=bm.verts[:], edges=bm.edges[:]); return bm
def hewn(k, c, s, mat, name, rot=(0, 0, 0), cut=1.2, seed=0):
    """a block with its corners knocked off, each by a different amount"""
    q = np.random.default_rng(seed + 40); h = [v / 2 for v in s]; pts = []
    for x in (-1, 1):
        for y in (-1, 1):
            for z in (-1, 1):
                a = np.array([x * h[0], y * h[1], z * h[2]]); f = cut * q.choice([.25, .6, 1.5])
                for ax in range(3): b = a.copy(); b[ax] -= np.sign(b[ax]) * min(f, h[ax] * .8); pts.append(tuple(b))
    k.put(k.add(hull(pts), mat, name), c, rot)

def fist():
    k = Kit(NAME); Z, W, D = -2.8, 1.2, 1.12                                                                    # the fist sits off the arm to the outside, clear of leg and belt
    cr = [([(1.5, 5.5), (.4, 8.2), (-3.2, 9.6), (-6.3, 11.6), (-8.2, 11.2)], 1), ([(.4, 8.2), (2.6, 10.4)], 1), ([(-3.2, 9.6), (-2.6, 12.6)], 1), ([(-6, 5.6), (-4.6, 8), (-3.2, 9.6)], 1), ([(-5, 6), (-2.4, 9), (-3.4, 12), (-1, 14)], -1), ([(-2.4, 9), (2, 10)], -1), ([(-4.5, 7), (-1.5, 9.4), (1.2, 10.2), (4.5, 13.5)], "out"), ([(-1.5, 9.4), (-2.4, 13.4)], "out"), ([(1.2, 10.2), (3.6, 7.4)], "out")]
    cr = [([(x * (1 if f == "out" else W), y) for x, y in p], f) for p, f in cr]
    g, dark, pale = Glass(.40, cr), Glass(.30), Glass(.50)
    # ---- forearm: a core, four long panes laid over it, three shards that break out backwards past the elbow
    k.box((0, 0, 0), (7.6, 8, 7.6), dark, "forearm", bevel=1.1)
    for i, (c, s, r) in enumerate((((3.7, .4, -.6), (2.4, 9.4, 6.6), (4, 0, 7)), ((-3.6, .2, .4), (2.4, 8.6, 6.4), (0, 0, -7)), ((0, .2, -4.2), (6.4, 9.6, 2.4), (9, 0, 0)), ((.2, .8, 3.9), (6.0, 7.4, 2.0), (-6, 0, 0)))): hewn(k, c, s, (pale, g, g, dark)[i], f"pane{i}", r, .9, i)
    for i, (at, r, h, to) in enumerate((((-3.8, .6, -3.4), 1.9, 6.4, (-1, -.75, -.55)), ((-.6, .4, -4.6), 1.6, 5.6, (.1, -.55, -1)), ((-4.0, 1.2, 1.2), 1.5, 5.0, (-1, -.35, .15)))):
        def burn(P, n, a=np.array(at), d=np.array(to) / np.linalg.norm(to)): t = (P - a) @ d; yield t < 2.8, "7e1a16", 0; yield t < 1.7, "f0641a", .25
        turn = Vector((0, -1, 0)).rotation_difference(Vector(to)).to_euler("XYZ"); k.lathe([(-h, .1), (-h * .5, r * .75), (1.5, r)], Mat(GLASS, "calm", 0, .5, decal=burn), f"shard{i}", 4, at, tuple(math.degrees(v) for v in turn), phase=0, caps=(False, False))
    # ---- the gold band with raised rims and three clasps, a broken chain on the outer one
    y = 4.4; R = 6.8; sq = (1.0, 1.12); at = (0, 0, -1.2)
    k.lathe([(y - 1.5, R), (y + 1.5, R)], GOLD, "band", 8, at, (0, 0, 0), sq)
    for d in (-1.7, 1.7): k.lathe([(y + d - .45, R - .4), (y + d - .45, R + .45), (y + d + .45, R + .45), (y + d + .45, R - .4)], GOLD, f"rim{d}", 8, at, (0, 0, 0), sq, caps=(False, False))
    for i, (x, z, w) in enumerate(((R + .1, -2.4, "x"), (.4, -R - 1.9, "z"), (-R - .1, -.8, "x"))):
        s = (1.6, 5.2, 3.0) if w == "x" else (3.0, 5.2, 1.6); k.box((x, y, z), s, GOLD, f"clasp{i}", bevel=.45)
        k.box((x + (.9 if x > 1 else -.9 if x < -1 else 0), y, z - (.9 if w == "z" else 0)), (.6, 2.0, 1.4) if w == "x" else (1.4, 2.0, .6), Mat("54280e 925216 cb8528", "calm", 0, .4), f"lock{i}")
    def link(c, turned):
        for a, (p, s) in enumerate((((-1.05, 0), (.7, 4.0)), ((1.05, 0), (.7, 4.0)), ((0, -1.65), (2.8, .7)), ((0, 1.65), (2.8, .7)))): k.box((c[0] + (0 if turned else p[0]), c[1] + p[1], c[2] + (p[0] if turned else 0)), (.7 if turned else s[0], s[1], s[0] if turned else .7), GOLD, f"link{c[1]}{a}")
    for i in range(3): link((.4, y + 3.4 + i * 2.8, -R - 4.6 - i * .55), i % 2 == 0)
    first = len(k.parts)
    # ---- the melt, then the hand round it: back of the hand, four fingers in three blocks each, the thumb
    k.box((-.2, 11.0, Z), (8.4, 9.6, 11.0), Fire(), "melt", bevel=.8)
    hewn(k, (2.6, 8.8, Z - 3.2), (5.6, 6.2, 6.6), g, "back a", (0, 0, 6), 1.3, 11); hewn(k, (2.8, 8.6, Z + 3.4), (5.4, 5.6, 6.2), g, "back b", (0, 4, 9), 1.3, 12); hewn(k, (-.4, 9.6, Z - 5.9), (6.4, 7.6, 3.2), g, "edge", (0, 0, 8), 1.1, 14); hewn(k, (-3.0, 8.8, Z), (4.4, 6.0, 11.4), g, "palm", (0, 0, -4), 1.5, 13)
    for i, (w, dx, dy) in enumerate(((3.1, -.7, -.9), (3.4, .1, 0), (3.5, .3, .3), (3.3, -.3, -.5))):                              # from the little finger (outside) to the first finger (thumb's side)
        z = Z - 5.55 + sum((3.1, 3.4, 3.5, 3.3)[:i]) + w / 2 - 1.1 + i * .22
        hewn(k, (3.4 + dx, 14.0 + dy, z), (5.6, 6.4, w - .25), (g, pale, g, pale)[i], f"knuckle{i}", (0, 0, 14), .8, 20 + i)
        hewn(k, (-1.2 + dx, 15.6 + dy, z), (5.0, 4.2, w - .35), (dark, g, dark, g)[i], f"finger{i}", (0, 0, -6), .7, 30 + i)
        hewn(k, (-4.6 + dx * .5, 13.0 + dy, z), (2.8, 5.2, w - .4), dark, f"tip{i}", (0, 0, -8), .8, 35 + i)
    hewn(k, (-.6, 9.4, Z + 7.2), (4.6, 5.6, 2.8), pale, "thumb a", (12, 0, 14), 1.0, 41); hewn(k, (-2.2, 13.2, Z + 7.0), (3.6, 4.4, 2.6), g, "thumb b", (-6, 0, -16), .9, 42)
    for p in k.parts[first:]:                                                                  # the hand is broader than a hand: stretched before it is painted, so the pixels keep their size
        bmesh.ops.transform(p["bm"], matrix=Matrix.Translation((0, 0, Z * (1 - W))) @ Matrix.Diagonal((D, 1, W, 1)), verts=p["bm"].verts[:])
    return k

if __name__ == "__main__":
    k = fist(); bpy.ops.wm.read_factory_settings(use_empty=True)
    for p in k.parts: me = bpy.data.meshes.new(p["name"]); p["bm"].to_mesh(me); bpy.context.scene.collection.objects.link(bpy.data.objects.new(p["name"], me))
    bpy.context.preferences.filepaths.save_version = 0; bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, NAME + ".blend"))
    st = k.build(HERE, (.5, .5, 180, 1 / 16), 0, ("FFFFFF", .10, .55, 1.0)); assert st["quads"] <= 1500, st
    # where the arm's own axis lies in the way the looks place a weapon: the tool centres the mesh on its box round the grip height; print what after.json has to say
    rows = [l.split() for l in open(os.path.join(HERE, NAME + ".txt")) if l.startswith("q ")]; Q = np.array([[float(v) for v in r[2:22]] for r in rows if int(r[1]) < 2]).reshape(-1, 4, 5); ys = Q[..., 1]; lo, hi = ys.min(), ys.max(); grip = .5; at = lo + grip * (hi - lo)
    near = Q.reshape(-1, 5)[np.abs(ys.reshape(-1) - at) < .06 * (hi - lo)][:, [0, 2]]; cx, cz = (near.min(0) + near.max(0)) / 2
    print("length", round((hi - lo) / 16, 4), "grip", grip, "at", [round(-6 + cz, 3), round(18.0 - at, 3), round(cx, 3)])      # y 0 of the mesh = model height 18
