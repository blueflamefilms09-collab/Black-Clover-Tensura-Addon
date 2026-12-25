"""Shared shapes of the Last Bulwark's effects: only OrderMesh calls (box, gem, ring, cube, bar, ball, glow), so the port is line by line. Forward = +z."""
from math import sin, cos, pi, tau, sqrt
STONE, PALE, DARK, JOINT = 0xFF99A0AB, 0xFFC3C8CF, 0xFF5E6570, 0xFF2F343C
GOLD, OLD, RED, BLOOD = 0xFFE0B048, 0xFF9A6E22, 0xFFA82438, 0xFF6E1424
RUNE, HOT = 0xFF5FE4FF, 0xFFEAFCFF
STONE2, EARTH, OAK, IRON = 0xFF858D99, 0xFF4A3D33, 0xFF6B4A2E, 0xFF454C57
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
def stack(m, foot, yaw, up, fall, rows):
    """masonry that rises out of the ground as a whole and comes down course by course. rows, from the ground up: (half width, height, half depth, colour, shift along the wall, distance out, lit). A course with height < 0 lies on the one before
    (merlons, slits, joints): its |height| counts, its start is that of the last real course's top (or, with "out", its middle). fall 0..1: each course slides out by its height, turns over, lands and sinks"""
    y = -(1 - up) * (sum(r[1] for r in rows if r[1] > 0) + .3); f0 = turned(yaw); land = fall ** 2; gone = clamp((fall - .72) / .28)
    for k, (w, h, d, col, dx, out, lit) in enumerate(rows):
        q = abs(h); c = y + q / 2 if h > 0 or not out else y - q * .5 - .12
        if h > 0: y += h
        if c + q / 2 < -.02: continue
        f = turned(yaw, land * (1.25 + .13 * (k % 3)), land * .25 * (k % 3 - 1)); yy = c * (1 - land) + .3 * land - 1.1 * gone; p = (foot[0] + f0[2][0] * land * (.35 + c * .75), yy, foot[2] + f0[2][2] * land * (.35 + c * .75)); slab(m, at(p, f, dx, 0, out), f, w, q / 2, d, col, lit)
def tower(m, foot, yaw, w, d, H, up, fall, side=-1, slit=True):
    """his shoulder tower: flared foot, three courses in two greys with dark joints cut in between, a gold string course, merlons, an arrow slit in a dark recess on the side the wall looks at (-1 = inwards)"""
    if up <= .03 or fall >= 1: return
    g = .055 * H ** .5; a, b, c = .3 * H, .32 * H, .26 * H
    rows = [(w * 1.16, a, d * 1.16, STONE2, .03 * w, 0, True), (w * .9, g, d * .9, JOINT, 0, 0, True), (w, b, d, STONE, -.05 * w, 0, True)]
    if slit: rows += [(w * .24, -b * .8, .02 * w, JOINT, 0, side * d * 1.02, True), (w * .09, -b * .62, .05 * w, RUNE, 0, side * d * 1.03, False)]
    rows += [(w * .9, g, d * .9, JOINT, 0, 0, True), (w * .95, c, d * .95, STONE2, .05 * w, 0, True), (w * 1.2, .09 * H ** .5, d * 1.2, GOLD, 0, 0, True)] + [(w * .33, -.16 * H ** .8, d * 1.15, PALE, s * w * .82, 0, True) for s in (-1, 1)]
    if fall > 0: rows = [r for r in rows if r[3] != JOINT]                          # joints and recess are gone once it breaks
    slab(m, (foot[0], .02 - .3 * fall, foot[2]), turned(yaw), w * 1.42, .12, d * 1.42, EARTH); stack(m, foot, yaw, up, fall, rows)
def sword_sigil(m, c, f, r, turn, col, heart, segs=16, rays=8, long=1.45, thick=.085):
    """the sign on his gate, as a solid thing (Sigil Shockwave only): a ring, a long sword down the middle, a guard with two points, short rays that sit in the ring and travel round it"""
    m.ring(c, f[2], r, r * thick, col, segs)
    m.gem(at(c, f, 0, -r * .35), tuple(-q for q in f[1]), r * .13, r * 2 * long, heart, pi / 4, lit=False)
    slab(m, at(c, f, 0, r * .55), f, r * .42, r * .06, r * .09, col); slab(m, at(c, f, 0, r * 1.05), f, r * .07, r * .32, r * .07, col)
    for s in (-1, 1): m.gem(at(c, f, s * r * .52, r * .55), tuple(q * s for q in f[0]), r * .1, r * .42, col)
    for k in range(rays):
        a = tau * (k + .5) / rays + turn; d = tuple(f[0][i] * cos(a) + f[1][i] * sin(a) for i in range(3)); m.gem(add(c, d, r * 1.16), d, r * .1, r * .5, col)
