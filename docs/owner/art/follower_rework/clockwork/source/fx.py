"""Shared bits of the golem's three effects: its ramp and helpers that only place Fx / OrderMesh shapes."""
from math import sin, cos, pi, tau
import numpy as np
INK, IRON, UMBER, BRONZE, TAN, BRASS, GOLD, CREAM, HOT, AMBER, EMBER, CRIM, COPPER, STEEL, STEAM = 0xFF33292E, 0xFF54454A, 0xFF5E3826, 0xFF8A5636, 0xFFA9744A, 0xFFB98336, 0xFFE8B850, 0xFFE8DDBE, 0xFFFFF4CC, 0xFFFFAE38, 0xFFE8761A, 0xFF9C2833, 0xFFB9572F, 0xFF7C8896, 0xFFE4DFDA
clamp = lambda x: min(1, max(0, x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; rise = lambda x: clamp(x) ** 2; back = lambda x: 1 + 2.7 * (clamp(x) - 1) ** 3 + 1.7 * (clamp(x) - 1) ** 2
polar = lambda c, a, r, y=0.: (c[0] + sin(a) * r, c[1] + y, c[2] + cos(a) * r)
V = lambda *a: np.array(a, float)

def spin(axis, a):
    """a turn by `a` round an axis, as a matrix for row vectors: p @ spin(...)"""
    x, y, z = np.array(axis, float) / np.linalg.norm(axis); c, s = cos(a), sin(a); K = np.array([[0, -z, y], [z, 0, -x], [-y, x, 0]]); return (np.eye(3) + s * K + (1 - c) * K @ K).T

def block(m, c, ax, ay, az, col, **face):
    """a box whose faces may differ: xp, xn, yp, yn, zp, zn = colour, or (colour,) for full bright"""
    c, A = np.array(c, float), [np.array(a, float) for a in (ax, ay, az)]
    for i in range(3):
        n, u, v = A[i], A[(i + 1) % 3], A[(i + 2) % 3]
        for s, k in ((1, "p"), (-1, "n")): f = face.get("xyz"[i] + k, col); m.face([c + s * n - u - v, c + s * n + u - v, c + s * n + u + v, c + s * n - u + v], f[0] if isinstance(f, tuple) else f, s * n, lit=not isinstance(f, tuple))

def on(m, c, rank, pts, col, n, lit=True):
    """a face that belongs to a plate with centre c: it is sorted with the plate, `rank` layers above it. Faces are sorted by their own middle otherwise, and a mark near the far edge would vanish behind its plate"""
    k = len(m.quads); m.face(pts, col, n, lit)
    if len(m.quads) > k: m.quads[-1] = (((m.eye - c) ** 2).sum() - .01 * rank, *m.quads[-1][1:])

def gear(m, c, r, h, n, turn, rim, teeth, hub, hole=.55, out=.22, hot=None):
    """a lying machine gear: an open rim of n flat pieces and one square tooth on the middle of every piece, square to it, all in one colour; four spokes. hot = full bright colour of the teeth's outer faces only."""
    w = r * pi / n; flat = r * cos(pi / n)
    for k in range(n):
        a0, a1, a = turn + tau * (k - .5) / n, turn + tau * (k + .5) / n, turn + tau * k / n; o, s = V(sin(a), 0, cos(a)), V(cos(a), 0, -sin(a)); u = V(0, h, 0)
        p, q, P, Q = (V(*polar(c, b, x)) for x in (r, r * hole) for b in (a0, a1))
        m.face([p + u, q + u, Q + u, P + u], rim[k % 2], (0, 1, 0)); m.face([p - u, q - u, q + u, p + u], rim[1], o); m.face([P - u, Q - u, Q + u, P + u], INK, -o)
        block(m, V(*polar(c, a, flat + out / 2)), o * out / 2, u * 1.02, s * w * .52, teeth, **({"xp": (hot,)} if hot else {}))
    if hub:
        for k in range(2): a = turn + pi / 2 * k; m.box((c[0], c[1], c[2]), (sin(a) * r * hole, 0, cos(a) * r * hole), (cos(a) * r * .09, 0, -sin(a) * r * .09), (0, h * .7, 0), hub)

def bits(m, c, t, n, speed, col, up=.3, half=.07, seed=0.):
    """debris that flies and falls: hexagon-nut sized cubes and small pins, t in ticks since the break"""
    for k in range(n):
        a, v = k * 2.4 + seed, speed * (.6 + .4 * sin(k * 5.1 + seed)); y = up * (.7 + .5 * sin(k * 3.3)) * t - .022 * t * t; s = half * clamp(1.6 - t / 11)
        if y + c[1] > 0 and s > .01: q = t * .5 + k; m.box(polar(c, a, .3 + v * t, y), (cos(q) * s * 1.6, sin(q) * s * 1.6, 0), (-sin(q) * s, cos(q) * s, 0), (0, 0, s), col[k % len(col)])

def steam(m, c, t, n, r, size=.28, life=14):
    """a few solid puffs that roll outwards, rise, swell and shrink: cubes, no smoke pictures"""
    p = t / life
    if 0 < p < 1:
        for k in range(n): a = tau * k / n + .4; s = size * sin(pi * p ** .6) * (.8 + .3 * sin(k * 2.3)); q = t * .12 + k; m.box(polar(c, a, r * (.35 + .65 * ease(p)), (1.3 + .5 * sin(k * 1.7)) * p), (cos(q) * s, 0, -sin(q) * s), (0, s, 0), (sin(q) * s, 0, cos(q) * s), STEAM)
