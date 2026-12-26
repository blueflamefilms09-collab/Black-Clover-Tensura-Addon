"""Shared by the Gale Lancer's effects: his colours and ONE solid, the wind blade (a swept body with a four-sided, sharp-edged section). Leaves, feathers, streams and crescents are all wind blades."""
from math import sin, cos, pi, tau
import numpy as np
HOT, PALE, MINT, JADE, DEEP, GOLD, GOLD_D = 0xFFF4FFF2, 0xFFC4F2CC, 0xFF86DDA0, 0xFF45B578, 0xFF1F7A50, 0xFFF0C95E, 0xFFB98A34
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float)
unit = lambda v: v / (np.linalg.norm(v) or 1)
clamp = lambda x: min(1., max(0., x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3
rush = lambda x: clamp(x) ** 2
def span(t, a, b): return clamp((t - a) / (b - a))

def sweep(m, pts, flat, half, thick, colour, lit=True):
    """solid along pts. flat = the direction it is thin in (a vector or one per point), half / thick = half sizes per point. 4 faces a piece, about 2 of them seen."""
    P = [V(p) for p in pts]; n = len(P); R = []
    for i, p in enumerate(P):
        d = unit(P[min(n - 1, i + 1)] - P[max(0, i - 1)]); f = V(flat[i] if hasattr(flat[0], "__len__") else flat); s = unit(np.cross(d, f)); f = np.cross(s, d); R.append((p + s * half[i], p + f * thick[i], p - s * half[i], p - f * thick[i]))
    for i in range(n - 1):
        mid = (P[i] + P[i + 1]) / 2
        for k in range(4):
            q = [R[i][k], R[i][(k + 1) % 4], R[i + 1][(k + 1) % 4], R[i + 1][k]]; c = sum(q) / 4; nr = np.cross(q[2] - q[0], q[3] - q[1])
            if nr @ nr > 1e-12: m.face(q, colour[i % len(colour)] if isinstance(colour, (list, tuple)) else colour, nr if nr @ (c - mid) > 0 else -nr, lit)

def leaf(m, root, d, length, flat, colour, wide=.24, lit=True):
    """one leaf blade: broad near the root, a long point"""
    root, d = V(root), unit(V(d)); sweep(m, [root, root + d * length * .34, root + d * length], flat, [length * .05, length * wide, 0], [length * .03, length * .07, 0], colour, lit)
def stream(m, fn, t0, t1, n, half, thick, colour, flat, lit=True):
    """a stream of wind along fn(s), thin at both ends"""
    S = [t0 + (t1 - t0) * i / n for i in range(n + 1)]; w = [sin(pi * (.04 + .92 * i / n)) for i in range(n + 1)]
    sweep(m, [fn(s) for s in S], [flat(s) for s in S], [half * x for x in w], [thick * x for x in w], colour, lit)

# ---- second version: real leaves and feathers, and Zephyr's Sigh itself
EARTH, EARTH_D, GRASS = 0xFF7A5C3E, 0xFF3A2C22, 0xFF5E9A48
def plate(m, pts, colour, lit=True):
    """a thin face seen from both sides, shaded by the side you look at"""
    P = [V(p) for p in pts]; n = np.cross(P[2] - P[0], P[3] - P[1]); mid = sum(P) / 4
    if n @ n > 1e-12: m.face(P, colour, n if n @ (m.eye - mid) > 0 else -n, lit)
def frond(m, root, d, length, flat, colour, rib, wide=.2, bend=.25, segs=2, fold=.35, bright=False):
    """one leaf or feather, folded along its midrib and bent along its length: two halves a piece in two tones, plus the rib (quill), which sticks out at the root. 2 * segs + 1 quads"""
    d = unit(V(d)); s = unit(np.cross(d, V(flat))); f = np.cross(s, d); U = (0, .34, 1.) if segs == 2 else (0, .2, .6, 1.); W = (.12, 1, 0) if segs == 2 else (.15, .95, .8, 0); root = V(root)
    C = [root + d * length * u + f * bend * length * u * u for u in U]; H = [(s * wide * length * w, f * fold * wide * length * w) for w in W]; tone = colour if isinstance(colour, tuple) else (colour, colour)
    for i in range(segs):
        for k, sg in enumerate((1, -1)): plate(m, [C[i], C[i] + H[i][0] * sg + H[i][1], C[i + 1] + H[i + 1][0] * sg + H[i + 1][1], C[i + 1]], tone[k], lit=not (bright and k))
    b = s * .022 * length; up = f * .02 * length; plate(m, [root - d * .16 * length - b + up, root - d * .16 * length + b + up, C[-2] + b * .8 + up, C[-2] - b * .8 + up], rib, lit=False)
LEAF, LEAF2, FEATHER = (MINT, JADE), (JADE, DEEP), (0xFFFFFFFF, 0xFFDDEBE0)

def sigh(m, tip, d, flat, k, wide=1., shaft=True, apart=0.):
    """Zephyr's Sigh with the measures of the reworked mesh (weapons/gear_lower_ranks/source/weapons.py): leaf blade, two lit lines, three fins a side, socket with gem, green shaft, gold rings, white grip, three white buds, gold butt.
    tip = the point, d = where it points, flat = the direction the blade is thin in, k = blocks per mesh unit, wide = how much thicker it has grown. apart 0..1 opens the fins"""
    d, f = unit(V(d)), unit(V(flat)); s = np.cross(d, f); at = lambda y: V(tip) - d * (115 - y) * k; w = k * wide
    prof = ((84, .9), (89, 3.6), (92, 4.0), (97, 3.55), (103, 2.6), (108, 1.6), (115, 0)); sweep(m, [at(y) for y, _ in prof], f, [h * w for _, h in prof], [min(1.0, h * .5) * w for _, h in prof], [JADE, MINT, MINT, PALE, PALE, PALE])
    side = f if f @ (m.eye - at(95)) > 0 else -f
    for sg in (1, -1): plate(m, [at(90) + side * 1.02 * w + s * sg * .7 * w, at(90) + side * .85 * w + s * sg * 1.4 * w, at(104) + side * .65 * w + s * sg * 1.2 * w, at(104) + side * .9 * w + s * sg * .6 * w], HOT, lit=False)
    for sg in (1, -1):
        for L, a, c in ((10.5, .6, GOLD), (7.6, .98, HOT), (5.2, 1.4, GOLD)): a += apart * .7; leaf(m, at(82.4) + s * sg * .8 * w, s * sg * sin(a) + d * cos(a), L * w * 1.1, f, c, .16)
    m.bar(at(80), at(86), 1.7 * w, GOLD); m.gem(at(83.2) + side * 1.9 * w, d, 1.2 * w, 3.4 * w, 0xFF4AFFA0, lit=False)
    if not shaft: return
    m.bar(at(40), at(80), .95 * w, DEEP); m.bar(at(27), at(39), 1.3 * w, HOT); m.bar(at(-1), at(27), .95 * w, DEEP); m.gem(at(-4.5), -d, 1.6 * w, 9 * w ** .5 * k ** .5, GOLD)
    for y in (26.6, 39.4, 52, 68): m.bar(at(y - .7 * wide), at(y + .7 * wide), 1.7 * w, GOLD)
    for y, sg in ((46, 1), (56, -1), (64, 1)): m.gem(at(y) + s * sg * 3.2 * w + d * 2 * w, d + s * sg * .7, .85 * w, 3 * w, HOT)
