"""Shared by the three Aurora Maid effects: her colours, the easing, and the aurora ribbon as a thick strip of boxes. Only shapes of OrderMesh (box) and the two (*) shapes of the preview tool (gem, unlit)."""
from math import sin, cos, pi, tau
import numpy as np
HOT, AQUA, TEAL, DEEP, VIOLET, PINK, GOLD, LACE = 0xFFEFFFFA, 0xFF7FF0DC, 0xFF35BFAE, 0xFF1F7F78, 0xFFA88CF0, 0xFFEE9AD8, 0xFFE3B65E, 0xFFF3F1FA
AURORA = (TEAL, AQUA, VIOLET, PINK)
ease = lambda x: 1 - (1 - min(1, max(0, x))) ** 3
V = lambda *a: np.array(a, float)
unit = lambda v: v / (np.linalg.norm(v) or 1)

def strip(m, pts, wide, half, thick, colour, lit=True):
    """a ribbon with thickness: one box per step; wide = the direction of its breadth (one for all, or one per step); colour = f(step)."""
    for i in range(len(pts) - 1):
        d = (pts[i + 1] - pts[i]) / 2; w = wide[i] if isinstance(wide, list) else wide; w = unit(w - unit(d) * (w @ unit(d))); n = np.cross(unit(d), w)
        m.box((pts[i] + pts[i + 1]) / 2, d * 1.04, w * half, n * thick, colour(i), lit)

def lily(m, c, up, size, open_, colour=LACE, n=6, turn=0.):
    """her flower: n thick petals round an axis (open_ 0 = bud, 1 = flat) and a gold heart."""
    up = unit(up); x, y = m.across(up)
    for k in range(n):
        a = turn + tau * k / n; out = x * cos(a) + y * sin(a); lean = .25 + 1.15 * open_; d = up * cos(lean) + out * sin(lean); m.gem(c + d * size * .55, d, size * .2, size, colour, pi / 4)
    m.cube(c + up * size * .12, size * .1, GOLD, lit=False)
