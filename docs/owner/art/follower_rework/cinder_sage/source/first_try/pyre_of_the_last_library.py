"""Cinder Sage, strongest active: Pyre of the Last Library. Five bookcases rise round the spot, fall inward, and the whole library burns"""
from math import sin, cos, pi, tau
DURATION, MOMENTS, SIZE, CENTER, YAW = 64, (11, 32, 48), 18.5, (0, 2.7, 7.4), -60
C, AREA = (0, 0, 9.0), 7.0                                         # the spot (reach 12) and the hit radius of the kit row
HOT, GOLD, FIRE, RUST = 0xFFFFF1C0, 0xFFFFB23E, 0xFFFF7A2A, 0xFFC2431A; OAK, CHAR, WINE, PLUM, PAPER, BRASS = 0xFF6B4632, 0xFF2E2530, 0xFF9C2C30, 0xFF6E5768, 0xFFE6D2A6, 0xFFB8894A
clamp = lambda x: min(1., max(0., x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; fall = lambda x: clamp(x) ** 2.2
add = lambda *v: tuple(map(sum, zip(*v))); mul = lambda v, k: tuple(q * k for q in v)

def pose(t): k, s = ease(t / 9), fall((t - 18) / 5); return {"arm_r": [40 + 45 * k - 60 * s, 6, 0], "arm_l": [22 + 95 * k - 35 * s, 14, 0]}

def shelf(m, i, t):
    a = i * tau / 5 - pi / 2 + tau / 10; up = ease((t - 1.2 * i) / 9); lean = 1.12 * fall((t - 19 - .8 * i) / 7); d0, w = (cos(a), 0, sin(a)), (-sin(a), 0, cos(a))
    u, d = (-d0[0] * sin(lean), cos(lean), -d0[2] * sin(lean)), (d0[0] * cos(lean), sin(lean), d0[2] * cos(lean)); base = add(C, mul(d0, 5.9), (0, -4.3 * (1 - up), 0)); at = lambda x, y, z=0: add(base, mul(w, x), mul(u, y), mul(d, z))
    if t < 38:
        for x in (-1.6, 1.6): m.box(at(x, 2.1), mul(w, .14), mul(u, 2.1), mul(d, .42), OAK)
        for y in (.25, 2.1, 4.1): m.box(at(0, y), mul(w, 1.46 if y < 4 else 1.85), mul(u, .12), mul(d, .42 if y < 4 else .5), OAK)
        for k in range(6):                                          # thick books, no two alike, one slipping out
            row, c = divmod(k, 3); h = (.62, .72, .52)[(k + i) % 3]; out = -.22 if (k + 2 * i) % 6 == 0 else 0
            m.box(at(-1.0 + c * .98, (.37, 2.22)[row] + h, out), mul(w, (.42, .3, .38)[(k * 2 + i) % 3]), mul(u, h), mul(d, .3), (WINE, PLUM, BRASS, CHAR)[(k + i) % 4])
        f = ease((t - 9) / 8) * (1 + .18 * sin(t * .9 + i)) * (1 - ease((t - 20) / 6))       # goes out as the great fire takes over: keeps the peak under 300
        if f > .05:
            for x in (-.9, .8): m.gem(at(x, 4.2 + .36 * f), (0, 1, 0), .38 * f, 1.9 * f, (FIRE, RUST)[x > 0], i + t * .1)
    else:                                                          # it breaks: charred boards thrown out over the edge of the circle, still glowing at one end
        q = t - 38; k = ease(q / 22)
        for j in range(3):
            b = a + (j - 1) * .42; r = 3.2 + (2.6 + j * .5) * k; y = max(.12, .5 + (.26 + .05 * j) * q - .013 * q * q); s = q * (.16 + .05 * j) * (1 if y > .13 else 0); z = 1 - .55 * clamp((q - 14) / 12); c = add(C, (cos(b) * r, y, sin(b) * r)); x, v = (cos(b + s) * .85 * z, sin(s) * .5 * z, sin(b + s) * .85 * z), (0, .1, 0)
            m.box(c, x, v, (-sin(b + s) * .24 * z, 0, cos(b + s) * .24 * z), CHAR); m.cube(add(c, x), .15 * z, FIRE, lit=False)

def effect(m, t):
    grow, burst = ease((t - 24) / 7), ease((t - 42) / 22); live = 1 - clamp((t - 54) / 10)
    for i in range(5): shelf(m, i, t)
    # the edge: a kerb of embers, true hit radius, runs shut while the shelves rise and thins out at the end
    n = 16; k = ease(t / 10); segs = int(n * k)
    for s in range(segs):
        a, b = (tau * (s + .12) / n - pi / 2, tau * (s + .88) / n - pi / 2); p = lambda q: add(C, (cos(q) * AREA, .1, sin(q) * AREA))
        if live > .1: m.bar(p(a), p(b), .1 * live, (FIRE, GOLD)[s & 1], lit=False)
    # the great fire: heart, leaning tongues in two rings that turn against each other
    if grow > .02:
        g = grow * (1 - .8 * burst)
        if g > .05: m.ball(add(C, (0, 1.2 * g * (1 - burst), 0)), 1.25 * g * (1 - burst), HOT, 1, 1, 2, 9)
        for j in range(8):
            a = j * tau / 8 + t * .07; h = (4.6 + 1.1 * sin(t * .55 + j * 2.1)) * g; m.gem(add(C, (cos(a) * 1.5 * grow, h * .42, sin(a) * 1.5 * grow)), (cos(a + 1) * .3, 1, sin(a + 1) * .3), .62 * g, h, (RUST, FIRE)[j & 1], a) if h > .2 else None
        for j in range(4):
            a = j * tau / 4 - t * .12; h = (6.6 + 1.2 * sin(t * .7 + j * 1.6)) * g; m.gem(add(C, (cos(a) * .55, h * .45, sin(a) * .55)), (cos(a) * .12, 1, sin(a) * .12), .55 * g, h, GOLD, a, lit=False) if h > .2 else None
        if live > .1: m.glow(add(C, (0, 2.2, 0)), 3.4 * (g + .15 * live), 0xFFFF8A30, .9 * live)
    # pages: torn loose as the shelves lean, carried up and round, each folding on its own beat
    q = t - 20
    if q > 0:
        for j in range(7 if t < 38 else 14):
            r = (3.4 + 1.2 * sin(j * 2.3)) * (.7 + .5 * ease(q / 25)); a = j * 2.4 + t * (.05 + .012 * (j % 3)); y = 1.2 + (j % 5) * .7 + q * .085; e = t * .3 + j; z = live * .9; f = .5 + .3 * sin(e)
            if z > .1: x, v = (cos(a) * .26 * z, 0, sin(a) * .26 * z), (-sin(a) * cos(f) * .34 * z, sin(f) * .34 * z, cos(a) * cos(f) * .34 * z); m.box(add(C, (cos(a) * r, y, sin(a) * r)), x, v, mul((sin(a) * sin(f), cos(f), -cos(a) * sin(f)), .03), PAPER if j % 3 else FIRE)
