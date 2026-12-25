"""Shared by the three Aurora Maid effects: her colours, the easing, and the aurora ribbon as a thick strip of boxes. Shapes of OrderMesh plus the (*) shapes of the preview tool (face, gem, unlit)."""
from math import sin, cos, pi, tau
import numpy as np
HOT, AQUA, TEAL, DEEP, VIOLET, PINK, GOLD, LACE = 0xFFEFFFFA, 0xFF7FF0DC, 0xFF35BFAE, 0xFF1F7F78, 0xFFA88CF0, 0xFFEE9AD8, 0xFFE3B65E, 0xFFF3F1FA
AURORA = (TEAL, AQUA, VIOLET, PINK)
ease = lambda x: 1 - (1 - min(1, max(0, x))) ** 3
V = lambda *a: np.array(a, float)
unit = lambda v: v / (np.linalg.norm(v) or 1)

def strip(m, pts, wide, half, thick, colour, lit=True):
    """a ribbon along pts; wide = the direction of its breadth (one for all, or one per point); colour = f(step)."""
    low, high = [], []
    for i, p in enumerate(pts):
        d = unit(pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]); w = wide[min(i, len(wide) - 1)] if isinstance(wide, list) else wide; w = unit(w - d * (w @ d)) * half; low.append(p - w); high.append(p + w)
    sheet(m, low, high, thick, colour, lit)

def sheet(m, low, high, thick, colour, lit=True, caps=(True, True), torn=None):
    """cloth with thickness between two edges (lists of points): neighbours share their corners, so folds have no gaps. colour = f(step);
    caps = draw the lower / upper rim; torn = f(step) -> None or (move, shrink) for a piece that has come loose."""
    n = len(low) - 1; N = []
    for i in range(n): N.append(unit(np.cross(low[i + 1] - low[i], (high[i] + high[i + 1] - low[i] - low[i + 1]) / 2)))
    at = [unit(N[max(0, i - 1)] + N[min(n - 1, i)]) * thick for i in range(n + 1)]
    for i in range(n):
        P = np.stack([low[i], low[i + 1], high[i + 1], high[i]]); O = np.stack([at[i], at[i + 1], at[i + 1], at[i]]); g = torn(i) if torn else None
        if g: c = P.mean(0); P = c + (P - c) * g[1] + g[0]; O = O * g[1]
        up = P[2] + P[3] - P[0] - P[1]; F, B = P + O, P - O; m.face(F, colour(i), N[i], lit); m.face(B, colour(i), -N[i], lit)
        if caps[0]: m.face((F[0], F[1], B[1], B[0]), colour(i), -up, lit)
        if caps[1]: m.face((F[3], F[2], B[2], B[3]), colour(i), up, lit)

def lily(m, c, up, size, open_, colour=LACE, n=6, turn=0.):
    """her flower: n thick petals round an axis (open_ 0 = bud, 1 = flat) and a gold heart."""
    up = unit(up); x, y = m.across(up)
    for k in range(n):
        a = turn + tau * k / n; out = x * cos(a) + y * sin(a); lean = .25 + 1.15 * open_; d = up * cos(lean) + out * sin(lean); m.gem(c + d * size * .55, d, size * .2, size, colour, pi / 4)
    m.cube(c + up * size * .12, size * .1, GOLD, lit=False)
