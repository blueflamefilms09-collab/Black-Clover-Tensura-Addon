"""Shared shapes of the Last Bulwark's effects: only OrderMesh calls (box, gem, ring, cube, bar, ball, glow), so the port is line by line. Forward = +z."""
from math import sin, cos, pi, tau, sqrt
STONE, PALE, DARK, JOINT = 0xFF99A0AB, 0xFFC3C8CF, 0xFF5E6570, 0xFF2F343C
GOLD, OLD, RED, BLOOD = 0xFFE0B048, 0xFF9A6E22, 0xFFA82438, 0xFF6E1424
RUNE, HOT, MOSS = 0xFF5FE4FF, 0xFFEAFCFF, 0xFF5F7A45
clamp = lambda x: min(1, max(0, x))
ease = lambda x: 1 - (1 - clamp(x)) ** 3
drop = lambda x: clamp(x) ** 2
def back(x): x = clamp(x) - 1; return 1 + 2.2 * x ** 3 + 1.2 * x ** 2                       # a small overshoot
add = lambda a, b, k=1: tuple(p + q * k for p, q in zip(a, b))
def turned(yaw, lean=0., roll=0.):
    """right, up, out for a piece that looks along yaw (0 = forward): lean tips its top outwards, roll tips it sideways"""
    o, r = (sin(yaw), 0, cos(yaw)), (cos(yaw), 0, -sin(yaw)); u = (o[0] * sin(lean), cos(lean), o[2] * sin(lean)); w = (o[0] * cos(lean), -sin(lean), o[2] * cos(lean)); c, s = cos(roll), sin(roll)
    return tuple(r[i] * c + u[i] * s for i in range(3)), tuple(u[i] * c - r[i] * s for i in range(3)), w
def slab(m, c, f, w, h, d, col, lit=True):
    """a box of half sizes w, h, d in the frame f = (right, up, out)"""
    m.box(c, *(tuple(q * k for q in v) for v, k in zip(f, (w, h, d))), col, lit)
def at(c, f, x=0., y=0., z=0.): return tuple(c[i] + f[0][i] * x + f[1][i] * y + f[2][i] * z for i in range(3))
def sword_sigil(m, c, f, r, turn, col, heart, segs=20, rays=8, long=1.9, ring=True, thick=.055):
    """the sign on his gate, as a solid thing: a ring, a long sword down the middle, a guard with two points, short rays that turn the other way"""
    if ring: m.ring(c, f[2], r, r * thick, col, segs)
    m.gem(at(c, f, 0, -r * .35), tuple(-q for q in f[1]), r * .13, r * 2 * long, heart, pi / 4, lit=False)
    slab(m, at(c, f, 0, r * .55), f, r * .42, r * .06, r * .09, col); slab(m, at(c, f, 0, r * 1.05), f, r * .07, r * .32, r * .07, col)
    for s in (-1, 1): m.gem(at(c, f, s * r * .52, r * .55), tuple(q * s for q in f[0]), r * .1, r * .42, col)
    for k in range(rays):
        a = tau * (k + .5) / rays + turn; d = tuple(f[0][i] * cos(a) + f[1][i] * sin(a) for i in range(3)); m.gem(add(c, d, r * 1.2), d, r * .055, r * .3, col)
