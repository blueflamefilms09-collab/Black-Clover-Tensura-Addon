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

def tint(c, d, k): return sum(int((c >> s & 255) * (1 - k) + (d >> s & 255) * k) << s for s in (0, 8, 16, 24))
def blend(m, p, colours, n):
    """one face whose four corners have their own colour (OrderMesh does this inside `ball`; `face` needs the same four colours): soft steps between two bands without more quads."""
    p = np.stack(p); mid = p.mean(0); n = unit(n)
    if n @ (m.eye - mid) > 0: k = .62 + .38 * max(0, n @ unit(V(.35, .85, .40))); m.quads.append((((mid - m.eye) ** 2).sum(), p, np.stack([m.rgba(c, k) for c in colours])))

def lily(m, c, up, size, open_, n=6, turn=0., thick=.018, caps=True, heart=True):
    """her flower: n petals in two parts that curl outwards (open_ 0 = bud, 1 = wide open), gold at the root, white at the tip, and a gold heart."""
    up = unit(up); x, y = m.across(up)
    for k in range(n):
        a = turn + tau * k / n; out = x * cos(a) + y * sin(a); side = -x * sin(a) + y * cos(a); l1, l2 = .15 + .75 * open_, .15 + 1.75 * open_
        root = c + out * size * .07; mid = root + (up * cos(l1) + out * sin(l1)) * size * .55; tip = mid + (up * cos(l2) + out * sin(l2)) * size * .5; w = (.06, .21, .05)
        if caps: sheet(m, [q - side * size * e for q, e in zip((root, mid, tip), w)], [q + side * size * e for q, e in zip((root, mid, tip), w)], thick, lambda i: (LACE, 0xFFFFFFFF)[i])
        else:
            for (p, e, c0), (q, f, c1) in (((root, w[0], GOLD), (mid, w[1], LACE)), ((mid, w[1], LACE), (tip, w[2], 0xFFFFFFFF))):
                nn = np.cross(side, q - p)
                for g in (1, -1): blend(m, [p - side * size * e, p + side * size * e, q + side * size * f, q - side * size * f], (c0, c0, c1, c1), nn * g)
    if heart: m.cube(c + up * size * .24, size * .1, GOLD, lit=False)
