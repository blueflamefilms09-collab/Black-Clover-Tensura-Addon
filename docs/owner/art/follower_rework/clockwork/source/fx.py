"""Shared bits of the golem's three effects: its ramp and three helpers that only place Fx / OrderMesh shapes."""
from math import sin, cos, pi, tau
INK, BRONZE, BRASS, GOLD, CREAM, HOT, AMBER, EMBER, CRIM = 0xFF3E2A2A, 0xFF7C4B30, 0xFFB07A34, 0xFFE8B850, 0xFFF0E4C2, 0xFFFFF4CC, 0xFFFFAE38, 0xFFE8761A, 0xFF9C2833
clamp = lambda x: min(1, max(0, x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; rise = lambda x: clamp(x) ** 2; back = lambda x: 1 + 2.7 * (clamp(x) - 1) ** 3 + 1.7 * (clamp(x) - 1) ** 2
polar = lambda c, a, r, y=0.: (c[0] + sin(a) * r, c[1] + y, c[2] + cos(a) * r)

def cog(m, c, r, thick, n, turn, col, teeth, hub=None, segs=None):
    """a lying gear: a thick rim, n square teeth, four spokes. About 2 x segs + 3 x n + 12 quads."""
    m.ring(c, (0, 1, 0), r * .82, r * .16, col, segs or 12)
    for k in range(n): a = turn + tau * k / n; m.box(polar(c, a, r * 1.08), (sin(a) * r * .14, 0, cos(a) * r * .14), (cos(a) * r * .15, 0, -sin(a) * r * .15), (0, thick, 0), teeth)
    for k in range(2): a = turn + pi / 2 * k; m.box(c, (sin(a) * r * .78, 0, cos(a) * r * .78), (cos(a) * r * .09, 0, -sin(a) * r * .09), (0, thick * .55, 0), hub or teeth)

def bits(m, c, t, n, speed, col, up=.3, half=.07, seed=0.):
    """debris that flies and falls: hexagon-nut sized cubes and small pins, t in ticks since the break"""
    for k in range(n):
        a, v = k * 2.4 + seed, speed * (.6 + .4 * sin(k * 5.1 + seed)); y = up * (.7 + .5 * sin(k * 3.3)) * t - .022 * t * t; s = half * clamp(1.6 - t / 11)
        if y + c[1] > 0 and s > .01: q = t * .5 + k; m.box(polar(c, a, .3 + v * t, y), (cos(q) * s * 1.6, sin(q) * s * 1.6, 0), (-sin(q) * s, cos(q) * s, 0), (0, 0, s), col[k % len(col)])
