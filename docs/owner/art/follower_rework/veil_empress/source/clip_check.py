"""Which cubes of one limb go through cubes of another limb at rest and at 45 degree swings. Samples points inside every cube. python3 -B clip_check.py"""
import itertools, json, math, os, sys
sys.dont_write_bytecode = True; H = os.path.dirname(os.path.abspath(__file__)); sys.path[:0] = [os.path.join(H, "..", "..", "_tool")]
import numpy as np, preview as P
rot = P.sr.rot
C = []
for f in ("parts", "armour"):
    g = json.load(open(os.path.join(H, "..", "model", "veil_empress_%s.geo.json" % f)))["minecraft:geometry"][0]; B = {b["name"]: b for b in g["bones"]}
    for b in g["bones"]:
        for i, c in enumerate(b.get("cubes", [])): C.append((P.limb(B, b["name"]), b["name"], i, c))
for n, o in (("leg_r", (-4, 0, -2)), ("leg_l", (0, 0, -2))): C.append((n, "skin " + n, 0, {"origin": o, "size": (4, 12, 4)}))
def points(c):
    o, s, k = np.array(c["origin"], float), np.array(c["size"], float), c.get("inflate", 0); m = o + s / 2; h = s / 2 + k; n = [max(2, int(v * 1.5) + 1) for v in s]
    p = np.stack(np.meshgrid(*[np.linspace(-.97 * a, .97 * a, q) for a, q in zip(h, n)], indexing="ij"), -1).reshape(-1, 3) + m; return p, m, h
def place(c, l, k):                                          # -> points in the world and the function world -> cube
    p, m, h = points(c); R, pv = (rot(c["rotation"]), np.array(c["pivot"], float)) if "rotation" in c else (np.eye(3), np.zeros(3)); F = np.array((1, 1, -1.)); a = math.radians({"arm_r": 45, "arm_l": -45, "leg_r": -45, "leg_l": 45}.get(l, 0) * k)
    X = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]]); q = np.array(P.PIVOT.get(l, (0, 0, 0)), float) * (1, 1, 1)      # model front is -z: forward = towards -z
    return ((p - pv) @ R.T + pv - q) @ X.T + q, lambda w: (np.abs((((w - q) @ X + q) - pv) @ R + pv - m) < h - .05).all(1)
if __name__ == "__main__":
    for k in (0, 1, -1):
        print("swing", 45 * k); D = [(l, n, i, *place(c, l, k)) for l, n, i, c in C]
        for (l, n, i, p, f), (l2, n2, i2, p2, f2) in itertools.combinations(D, 2):
            if l == l2: continue
            a, b = f2(p), f(p2)
            if a.sum() + b.sum() == 0: continue
            hit = np.concatenate([p[a], p2[b]])
            if a.mean() > .06 or b.mean() > .06: print("  %-14s %2d x %-14s %2d  %3d%% / %3d%%  y %.1f..%.1f z %.1f..%.1f x %.1f..%.1f" % (n, i, n2, i2, a.mean() * 100, b.mean() * 100, hit[:, 1].min(), hit[:, 1].max(), hit[:, 2].min(), hit[:, 2].max(), hit[:, 0].min(), hit[:, 0].max()))
