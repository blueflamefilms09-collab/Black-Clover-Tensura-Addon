"""Harpy wings: feathers in layers on the same arm, elbow and wrist as the daemon's wings, moved by the same five numbers. For the owner's yes, not in the mod yet. Drawn by script, not in Blockbench.
Long outer feathers on the hand, a second row on the forearm, short ones to the back, and small covering feathers over their roots. A folded wing lays them on each other, pointing down."""
import math, os, sys
from multiprocessing import Pool
import numpy as np
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_styles import *; from skin_render import faces
from make_wings import rz, ry, flap, mix, ease, shifted
HUM, FORE, HAND, WIDE = 6, 8, 5, 3
WHITE = ramp("#d9d3cc", 1.1)
# (length, along the bone, angle when folded, angle when open): angles are measured from the bone, downwards
PRIM = [(17, 5, 2, 4), (18, 4.2, 4, 13), (17, 3.4, 6, 23), (16, 2.6, 8, 33), (14, 1.7, 10, 44), (13, .8, 12, 55), (12, 0, 14, 66)]
SECO = [(12, 7.4, 152, 72), (11.5, 6, 154, 77), (11, 4.5, 156, 81), (10.5, 3, 158, 85), (10, 1.5, 160, 89), (10, 0, 162, 93)]
TERT = [(9, 4.4, 62, 88), (8, 2.6, 66, 92), (7, .8, 70, 96)]

def sheet(col):
    """rows of 3 pixels: long feather, middle feather, covering feather (white), and the down on the bones"""
    P, img, at, y0 = ramp(col, 1.3), Image.new("RGBA", (64, 32)), {}, 0
    dark = [tuple(int(c * .52) for c in q) for q in P]
    for n, L, m, tip in (("long", 18, P, dark), ("mid", 12, P, dark), ("cover", 7, WHITE, [WHITE[max(0, i - 1)] for i in range(5)])):
        for x in range(L):
            for y in range(WIDE):
                if x == L - 1 and y != 1: continue                             # rounded end
                t = tip if x >= L - (6 if n == "long" else 3 if n == "mid" else 2) + (y == 1) else m
                img.putpixel((x, y0 + y), (*t[3 if y == 1 else 2 if (x + y) % 4 else 1], 255))
        at[n] = (0, y0, L, WIDE); y0 += WIDE
    for x in range(16):
        for y in range(4): img.putpixel((x, y0 + y), (*WHITE[3 if (x * 3 + y * 5) % 7 < 4 else 2], 255))
    at["down"] = (0, y0, 16, 4); return img, at

def wing(raise_, sweep, elbow, wrist, spread, tex, at):
    out, F = [], np.diag([-1., 1, 1])
    def put(M, o, lo, sz, n, skip=()):
        x, y, w, h = at[n]
        for f, (P, U, V, N) in faces(lo, sz, 0).items():
            if f in skip: continue
            if n == "down": lu = (x, y, min(w, max(1, round(np.abs(U).max()))), min(h, max(1, round(np.abs(V).max()))))
            else: L = min(w, sz[0]); lu = {"front": (x + w - L, y, L, h), "back": (x + w, y, -L, h), "top": (x + w - L, y, L - 1, 1), "bottom": (x + w - L, y, L - 1, 1), "left": (x + w - 1, y + 1, 1, 1), "right": (x, y, 1, 1)}[f]
            if n != "down" and f in ("top", "bottom"): U = U * (L - 1) / L        # the end is rounded: no edge past it
            for S in (np.eye(3), F): out.append((S @ (M @ P + o), S @ M @ U, S @ M @ V, S @ M @ N, tex, lu))
    A = ry(sweep) @ rz(raise_); s0 = np.array([1.2, 20.5, 2.8]); B = A @ rz(elbow); e = s0 + A @ np.array([HUM, 0, 0.]); w = e + B @ np.array([FORE, 0, 0.]); C = B @ rz(wrist)
    put(A, s0, (-.5, -1.2, -.5), (HUM + 1, 2.4, 1), "down"); put(B, e, (-.5, -1, -.5), (FORE + 1, 2, 1), "down"); put(C, w, (-.4, -.8, -.5), (HAND, 1.6, 1), "down")
    for M, o, row, n in ((C, w, PRIM, "long"), (B, e, SECO, "mid"), (A, s0, TERT, "mid")):
        for k, (L, a, shut, open_) in enumerate(row):
            G = M @ rz(-(shut + (open_ - shut) * spread)); p = o + M @ np.array([a, 0, .055 * k - .2])
            put(G, p, (0, -WIDE / 2, -.2), (L, WIDE, .4), n, ("right",))
            if k % 2 == 0 or n == "mid": put(G, p, (-.4, -WIDE / 2, -.62), (6.5 if n == "long" else 5, WIDE, 1.24), "cover", ("right",))
    return out

FOLD, OPEN, GLIDE = (-24, -56, 104, -152, 0), (34, -22, -20, 10, 1), (24, -20, -14, 8, 1)
UP = (64, -36, -16, 10, .95)
B = os.path.join(D, "..", "bodies"); VIEW = dict(size=(76, 56), center=(0, 24, 0))
def dressed():
    return skin_quads(Image.open(os.path.join(B, "harpy.png")), False) + geo_quads(os.path.join(B, "pmx_harpy.geo.json"), Image.open(os.path.join(B, "pmx_harpy.png")))
PINK = "#c05a90"
def look(job):
    pose, dy, scale, col = job; img, at = sheet(col); q = dressed() + (wing(*pose, np.asarray(img), at) if pose else []); q = shifted(q, dy)
    a, b = draw(q, 25, 6, scale, **VIEW), draw(q, 180, 6, scale, **VIEW); o = Image.new("RGB", (a.width * 2, a.height)); o.paste(a, (0, 0)); o.paste(b, (a.width, 0)); return o
if __name__ == "__main__":
    img, at = sheet(PINK); img.save(os.path.join(D, "harpy_wings.png")); print("quads", len(wing(*OPEN, np.asarray(img), at)))
    seq = [(mix(FOLD, (-21, -53, 101, -149, .05), math.sin(2 * math.pi * k / 10) * .5 + .5), 0) for k in range(10)]
    seq += [(mix(FOLD, UP, ease(k / 6)), 0) for k in range(1, 7)] + [flap(k / 12) for k in range(36)]
    seq += [(mix(UP, GLIDE, ease(k / 5)), 0) for k in range(1, 6)] + [(mix(GLIDE, OPEN, .25 * math.sin(2 * math.pi * k / 12)), .4 * math.sin(2 * math.pi * k / 12)) for k in range(12)] + [(mix(GLIDE, FOLD, ease(k / 9)), 0) for k in range(1, 10)]
    stills = [("NOW (no wings)", None), ("Wings open", OPEN), ("Folded (standing)", FOLD), ("Wings up", UP), ("Pulled down", flap(.38)[0]), ("Glide", GLIDE)]
    with Pool() as pool:
        s = pool.map_async(look, [(p, 0, 11, PINK) for _, p in stills]); fr = pool.map(look, [(p, dy, 6, PINK) for p, dy in seq], 4); s = s.get()
    grid([(n, i) for (n, _), i in zip(stills, s)], 2, os.path.join(D, "sheet_harpy_wings.png"))
    fr = [f.quantize(64) for f in fr]; fr[0].save(os.path.join(D, "harpy_wings.gif"), save_all=True, append_images=fr[1:], duration=60, loop=0); print(len(fr), "frames")
