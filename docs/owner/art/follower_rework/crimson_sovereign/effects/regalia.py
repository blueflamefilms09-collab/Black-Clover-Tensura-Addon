"""Shared shapes of the Crimson Sovereign's effects: his throne sword (steel, crimson vein, gold guard), thorns, drops. All solids, only calls of the tool's Fx (OrderMesh names)."""
from math import sin, cos, pi, tau
import numpy as np
V = lambda *a: np.array(a[0] if len(a) == 1 else a, float)
unit = lambda v: V(v) / (np.linalg.norm(v) or 1)
STEEL, PALE, DARK, BLOOD, VEIN, HOT, GOLD, LEATHER = 0xFFADB2C4, 0xFFECEFF5, 0xFF5F0C22, 0xFFB81E38, 0xFFE8303C, 0xFFFFE4DC, 0xFFE0B050, 0xFF1C1620
clamp = lambda x: min(1., max(0., x))
out3 = lambda x: 1 - (1 - clamp(x)) ** 3                        # fast, then settles
in2 = lambda x: clamp(x) ** 2                                   # falls faster and faster
def back(x): x = clamp(x) - 1; return 1 + 2.2 * x ** 3 + 1.2 * x * x      # a little too far, then home

def prism(m, a, b, wa, wb, side, thick, colour, colour2=None, lit=True):
    """one length of a blade: lozenge section, 4 faces. a, b = middle of each end, wa, wb = half widths there (0 = a point)."""
    a, b, s = V(a), V(b), unit(side); d = unit(b - a); f = np.cross(d, s); k = thick
    for sx, sf in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
        ta, tb = min(k, wa), min(k, wb); p = [a + s * sx * wa, b + s * sx * wb, b + f * sf * tb, a + f * sf * ta]
        m.face(p, colour if sx > 0 else colour2 or colour, s * sx * k + f * sf * max(wa, wb), lit)

def inlay(m, a, b, side, w, k, u0, u1, colour, lit=False):
    """a line of colour let into both flats of a lozenge blade (half width w, half thickness k), between u0 and u1 across it. Lies a hair above the steel, so it never sorts through it."""
    a, b, s = V(a), V(b), unit(side); f = np.cross(unit(b - a), s); h = lambda u: k * (1 - abs(u) / w) + .012 * (1 + 6 * k)
    for q in (1, -1):
        e = max(h(u0), h(u1)) if u0 * u1 < 0 else None; p, r = (e or h(u0)), (e or h(u1)); m.face([a + s * u0 + f * q * p, b + s * u0 + f * q * p, b + s * u1 + f * q * r, a + s * u1 + f * q * r], colour, f * q, lit)

def sword(m, tip, up, side, length, vein=1., colour=STEEL, hilt=True, pommel=True, wide=.062):
    """a throne sword: tip at `tip`, hilt towards `up`. At most 14 faces seen at once: blade 4, vein 1, guard 3, grip 3, pommel 3."""
    tip, u, s = V(tip), unit(up), unit(side); f = np.cross(u, s); w = length * wide; g = tip + u * length * .74; q = tip + u * length * .16
    prism(m, q, g, w, w, s, w * .45, colour, PALE); prism(m, q, tip, w, 0, s, w * .45, PALE, PALE)
    if vein > .05: inlay(m, q + u * length * .03, g - u * length * .02, s, w, w * .45, -w * .24, w * .24, VEIN)
    if hilt: m.box(g, s * w * 2.9, u * w * .42, f * w * .9, GOLD); m.box(g + u * length * .13, u * length * .12, s * w * .42, f * w * .42, LEATHER)
    if hilt and pommel: m.box(g + u * length * .265, u * w * .5, s * w * .62, f * w * .62, GOLD)

def shard(m, c, d, size, colour, turn=0., lit=True): m.gem(c, d, size * .2, size, colour, turn, lit)
def drops(m, n, place, half, seed=0):
    """small cubes of blood. place(k) -> position or None"""
    for k in range(n):
        p = place(k + seed)
        if p is not None: m.cube(p, half, (VEIN, BLOOD)[k & 1], lit=k & 1)
