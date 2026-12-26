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

def prism(m, a, b, wa, wb, side, thick, colour, colour2=None, lit=True, cap=None):
    """one length of a blade: lozenge section, 4 faces. a, b = middle of each end, wa, wb = half widths there (0 = a point). cap = colour of the cut ends, for broken pieces."""
    a, b, s = V(a), V(b), unit(side); d = unit(b - a); f = np.cross(d, s); k = thick
    for sx, sf in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
        ta, tb = min(k, wa), min(k, wb); p = [a + s * sx * wa, b + s * sx * wb, b + f * sf * tb, a + f * sf * ta]
        m.face(p, colour if sx > 0 else colour2 or colour, s * sx * k + f * sf * max(wa, wb), lit)
    for e, w, q in ((a, wa, -1), (b, wb, 1)):
        if cap and w: h = min(k, w); m.face([e + s * w, e + f * h, e - s * w, e - f * h], cap, d * q, lit)

def inlay(m, a, b, side, w, k, u0, u1, colour, lit=False):
    """a line of colour let into both flats of a lozenge blade (half width w, half thickness k), between u0 and u1 across it. Lies a hair above the steel, so it never sorts through it."""
    a, b, s = V(a), V(b), unit(side); f = np.cross(unit(b - a), s); h = lambda u: k * (1 - abs(u) / w) + .012 * (1 + 6 * k)
    for q in (1, -1):
        e = max(h(u0), h(u1)) if u0 * u1 < 0 else None; p, r = (e or h(u0)), (e or h(u1)); m.face([a + s * u0 + f * q * p, b + s * u0 + f * q * p, b + s * u1 + f * q * r, a + s * u1 + f * q * r], colour, f * q, lit)

def sword(m, tip, up, side, length, colour=STEEL, pommel=True, wide=.062, flat=.45):
    """a throne sword: tip at `tip`, hilt towards `up`. At most 14 faces seen at once: blade 4, vein 1, guard 3, grip 3, pommel 3."""
    tip, u, s = V(tip), unit(up), unit(side); w = length * wide; g = tip + u * length * .74; q = tip + u * length * .16; k = w * flat
    prism(m, q, g, w, w, s, k, colour, PALE); prism(m, q, tip, w, 0, s, k, PALE, PALE); inlay(m, q + u * length * .03, g - u * length * .02, s, w, k, -w * .24, w * .24, VEIN)
    hilt(m, g, u, s, length, pommel, min(w, length * .062))
def hilt(m, g, u, s, length, pommel=False, w=None):
    """guard and grip alone, g = middle of the guard"""
    w = w or length * .062; f = np.cross(u, s); m.box(g, s * w * 2.6, u * w * .36, f * w * .62, GOLD); m.box(g + u * length * .13, u * length * .12, s * w * .42, f * w * .42, LEATHER)
    if pommel: m.box(g + u * length * .265, u * w * .5, s * w * .62, f * w * .62, GOLD)

def broken(m, foot, up, side, length, u, away, colour=STEEL, wide=.062):
    """the same sword breaking into its own parts: the lower blade stays in the ground, the upper blade falls to one side, the hilt to the other; then all sink. foot = where it stands in the ground, u = 0 to 1."""
    up, s, a = unit(up), unit(side), unit(away); w = length * wide; k = w * .45; sink = V(0, 1.6 * in2((u - .62) / .38), 0); fell = in2(u / .55)
    cut = foot + up * length * .30; prism(m, foot - sink, cut - sink, w, w * .96, s, k, colour, PALE, cap=PALE)
    lay = lambda way, h: (unit(up * cos(fell * 1.5) + a * way * sin(fell * 1.5)), V(foot + a * way * (.4 + .5 * fell) * min(1, u * 6) + (0, h * (1 - fell) + .16, 0)) - sink)
    d, o = lay(1, length * .32); s1 = unit(np.cross(np.cross(d, s), d)); prism(m, o, o + d * length * .36, w, w, s1, k, colour, PALE, cap=PALE); u < .6 and inlay(m, o, o + d * length * .36, s1, w, k, -w * .24, w * .24, VEIN)
    d, o = lay(-1, length * .70); hilt(m, o, d, unit(np.cross(np.cross(d, s), d)), length)

def band(m, c, r, h, th, colour, segs, only=None):
    """the band of his crown: a closed hoop with real height. r = middle radius, h, th = half height and half thickness"""
    for k in range(segs): a, b = tau * k / segs, tau * (k + 1) / segs; p, q = (V(cos(x) * r, 0, sin(x) * r) for x in (a, b)); o = unit(p + q); m.box(V(c) + (p + q) / 2, (q - p) * .52, (0, h, 0), o * th, colour)

def shard(m, c, d, size, colour, turn=0., lit=True): m.gem(c, d, size * .2, size, colour, turn, lit)
def drops(m, n, place, half, seed=0):
    """small cubes of blood. place(k) -> position or None"""
    for k in range(n):
        p = place(k + seed)
        if p is not None: m.cube(p, half, (VEIN, BLOOD)[k & 1], lit=k & 1)
