"""Cinder Sage, volley: Burning Pages. The last book opens, four pages fold themselves into birds of fire and each finds its foe"""
from math import sin, cos, pi, tau
DURATION, MOMENTS, SIZE, CENTER, YAW = 44, (9, 20, 33), 9.2, (0, 1.75, 3.0), -48
HOT, GOLD, FIRE, RUST = 0xFFFFF1C0, 0xFFFFB23E, 0xFFFF7A2A, 0xFFC2431A; COVER, CHAR, PAPER, EDGE = 0xFF8A3530, 0xFF2E2530, 0xFFEBD9B0, 0xFFC4A878
BOOK = (.25, 1.75, 1.25); FOES = ((-3.1, 1.0, 5.6), (-.9, 1.2, 7.0), (1.3, 1.0, 6.3), (3.2, 1.2, 4.8))                    # shown: four foes in a fan, the game gives the real places
clamp = lambda x: min(1., max(0., x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; add = lambda *v: tuple(map(sum, zip(*v))); mul = lambda v, k: tuple(q * k for q in v)

def pose(t): k, b = ease(t / 7), ease((t - 34) / 8); return {"arm_l": [22 + 66 * k * (1 - b), 14 - 6 * k, 0], "arm_r": [40 + 10 * k, 6, 0]}
def path(i, k): p = FOES[i]; h = 1.1 + .5 * (i & 1); return tuple(BOOK[n] + (p[n] - BOOK[n]) * k + (0, h * 4 * k * (1 - k), 0)[n] for n in range(3))

def book(m, t):
    k, shut = ease((t - 1) / 7), ease((t - 34) / 7); z = k * (1 - shut); o = 1.25 * (1 - z) + .22 + .05 * sin(t * .3); c = add(BOOK, (0, .07 * sin(t * .2), 0)); s0 = min(1, .3 + k) * (1 - ease((t - 38) / 6))
    if s0 < .05: return
    u, f = (0, .5, .866), (0, .866, -.5)                           # the book lies tilted, open towards him; u = up the page, f = out of the page
    m.box(c, (.07 * s0, 0, 0), mul(u, .5 * s0), mul(f, .06 * s0), CHAR)
    for s in (-1, 1):
        w = (s * cos(o), f[1] * sin(o), f[2] * sin(o)); n = add(mul(f, cos(o)), (-s * sin(o), 0, 0)); m.box(add(c, mul(w, .42 * s0)), mul(w, .4 * s0), mul(u, .5 * s0), mul(n, .035 * s0), COVER); m.box(add(c, mul(w, .39 * s0), mul(n, .1 * s0)), mul(w, .35 * s0), mul(u, .45 * s0), mul(n, .07 * s0), PAPER)
        m.box(add(c, mul(w, .39 * s0), mul(n, .18 * s0)), mul(w, .22 * s0), mul(u, .04 * s0), mul(n, .012), RUST); m.gem(add(c, mul(w, .8 * s0), mul(u, .42 * s0)), (0, 1, 0), .08 * s0, .42 * s0 * (1 + .25 * sin(t * .8 + s)), FIRE, t * .1, lit=False)
    if 6 < t < 34:                                                 # pages turning by themselves
        for j in range(2): a = ((t * .13 + j * .5) % 1) * pi; w = (cos(a), f[1] * sin(a), f[2] * sin(a)); m.box(add(c, mul(f, .16), mul(w, .33)), mul(w, .32), mul(u, .43), mul((-sin(a), f[1] * cos(a), f[2] * cos(a)), .012), EDGE if j else PAPER)
    m.glow(add(c, mul(f, .3)), .5 * z, 0xFFFF9A3C, .6 * z)

def bird(m, i, t):
    q = t - 9 - 2 * i; k = clamp(q / 13)
    if q <= 0 or k >= 1: return
    k = k ** 1.25; p, e = path(i, k), path(i, min(1, k + .03)); d = [e[n] - p[n] for n in range(3)]; l = sum(v * v for v in d) ** .5 or 1; d = mul(d, 1 / l); h = (d[0] ** 2 + d[2] ** 2) ** .5 or 1; x = (d[2] / h, 0, -d[0] / h); u = (-d[1] * d[0] / h, h, -d[1] * d[2] / h); z = .6 + .4 * ease(q / 4); beat = .55 * sin(t * 1.0 + i * 1.7)
    for s in (-1, 1):                                              # two folded wings with burning tips, a keel, a head
        a = .35 + beat; w = add(mul(x, s * cos(a)), mul(u, sin(a))); n = add(mul(u, cos(a)), mul(x, -s * sin(a))); m.box(add(p, mul(w, .36 * z)), mul(w, .34 * z), add(mul(d, .24 * z), mul(w, -.1)), mul(n, .025), PAPER); m.box(add(p, mul(w, .76 * z), mul(d, -.1)), mul(w, .1 * z), mul(d, .2 * z), mul(n, .045), FIRE, lit=False)
    m.gem(add(p, mul(d, .12)), d, .1 * z, .8 * z, HOT, 0, lit=False)
    for j in range(3):                                             # its burning wake
        b = clamp((q - 1.1 * (j + 1)) / 13) ** 1.25; c = path(i, b); m.gem(add(c, (0, .06 * sin(t + j), 0)), mul(d, -1), (.17 - .03 * j) * z, (.62 - .09 * j) * z, (GOLD, FIRE, RUST)[j], t * .3 + j, lit=j > 0) if b > .01 else None

def catch(m, i, t):
    q = t - 22 - 2 * i
    if q <= 0 or q > 15: return
    g, b = ease(q / 4), ease((q - 6) / 9); p = FOES[i]; s = g * (1 - b)
    for j in range(4):                                             # the page wraps its mark: four burning strips close round it, then fly off as ash
        a = j * tau / 4 + t * .16 + i; r = .95 - .45 * g + 1.0 * b; d, x = (cos(a), 0, sin(a)), (-sin(a), 0, cos(a)); z = 1 - .75 * b; m.box(add(p, mul(d, r), (0, .25 * sin(j * 2) + .5 * b, 0)), mul(x, .26 * z), add((0, .36 * z, 0), mul(d, .12 * z)), mul(d, .03), PAPER if (j + i) % 2 else RUST)
    if s > .05: m.gem(add(p, (0, .45 * s - 1, 0)), (0, 1, 0), .42 * s, 2.7 * s, FIRE, t * .2); m.gem(add(p, (0, .36 * s - 1, 0)), (0, 1, 0), .22 * s, 1.9 * s, HOT, -t * .2, lit=False)
    for j in range(3): a = j * 2.1 + i; m.cube(add(p, (cos(a) * (.4 + b), -.3 + 1.5 * b + .3 * j, sin(a) * (.4 + b))), .06 * (1.1 - b), GOLD, lit=False)

def effect(m, t):
    book(m, t)
    for i in range(4): bird(m, i, t); catch(m, i, t)
