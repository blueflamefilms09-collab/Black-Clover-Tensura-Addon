"""Self-check: no wing feather comes nearer than 0.5 pixels to the cape, at rest, at both ends of the swing and with the cape blown back 8 degrees as he runs. python3 -B check_clear.py"""
import json, math, os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, D)
import numpy as np
import render as r; from skin_render import rot
cubes = next(b for b in json.load(open(r.at("dawnbreaker_parts.geo.json")))["minecraft:geometry"][0]["bones"] if b["name"] == "x_body")["cubes"]
g = np.stack(np.meshgrid(*[np.linspace(0, 1, n) for n in (5, 21, 3)], indexing="ij"), -1).reshape(-1, 3)
def solid(c, extra, pv): o, s = np.array(c["origin"], float), np.array(c["size"], float); R, p, E = rot(c["rotation"]), np.array(c["pivot"], float), rot(extra); return lambda q: ((R @ (q - p).T).T + p - pv) @ E.T + pv, lambda q: (((q - pv) @ E + pv) - p) @ R + p, o, s
worst = 99
for t in (0, 15, 45):
    def group(n, w=None): _, a, b, pv, d, T, ph = r.SWAY[n]; k = math.sin(math.tau * t / T + ph) if w is None else w; return [(i, solid(cubes[i], [v * k for v in d], np.array(pv, float))) for i in range(a, b + 1)]
    for side in ("wing_r", "wing_l"):
        for i, (put, _, o, s) in group(side)[2:]:                      # the first two are the arm, which comes out of the cape at the shoulder
            q = put(o + g * s)
            for sway in (-1, 0, 1, 8 / 4, 12 / 4):
                for j, (_, back, co, cs) in group("cape", sway): l = back(q); d = np.linalg.norm(np.maximum(0, np.maximum(co - l, l - co - cs)), axis=1).min(); worst = min(worst, d); d < .5 and print("tick", t, side, i, "cape", j, "gap %.2f" % d)
print("smallest gap between a feather and the cape: %.2f pixels" % worst); assert worst >= .5
