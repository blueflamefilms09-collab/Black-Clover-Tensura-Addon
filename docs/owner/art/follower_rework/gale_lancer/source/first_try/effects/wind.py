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
