"""Cinder Sage, volley: Burning Pages. The last book opens over his left hand, four pages fold themselves into birds of fire and each finds its foe"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from hearth import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 44, (9, 20, 32), 8.6, (0, 1.5, 3.0), -48
VIEWS = {9: (14, 10, 4.2, (.2, 1.3, .5)), 20: (-62, 14, 7.4, (.1, 1.4, 3.0)), 32: (-62, 16, 8.6, (.1, 1.3, 3.4))}
COVER = 0xFF7A3A2C; BOOK = (1.08, 1.42, .74); FOES = ((-2.9, .95, 5.0), (-.9, .95, 6.6), (1.3, .95, 6.1), (3.1, .95, 4.6))      # shown: four foes in a fan, the game gives the real places

def HIDE(t): return [g for g, a, b in (("grimoire", 2, 40), ("pages", 9, 38)) if a <= t <= b]      # the book that floats beside him is the one that opens, his circling pages are the ones that fly
def pose(t): k, b = ease(t / 7), ease((t - 34) / 8); return {"arm_l": [6 + 66 * k * (1 - b), 6 + 18 * k * (1 - b), 0], "arm_r": [18 + 8 * k, 6, 0]}
def path(i, k): p = FOES[i]; h = .75 + .35 * (i & 1); return tuple(BOOK[n] + (p[n] - BOOK[n]) * k + (0, h * 4 * k * (1 - k), 0)[n] for n in range(3))

def book(m, t):
    k, shut = ease((t - 1) / 7), ease((t - 34) / 7); z = k * (1 - shut); o = 1.25 * (1 - z) + .25 + .05 * sin(t * .3); c = add(BOOK, (0, .04 * sin(t * .2), 0)); s0 = .56 * min(1, .3 + k) * (1 - ease((t - 38) / 6))
    if s0 < .03: return
    u, f = (0, .5, .866), (0, .866, -.5)                           # the book lies tilted, open towards him; u = up the page, f = out of the page
    slab(m, c, (.07 * s0, 0, 0), mul(u, .5 * s0), mul(f, .06 * s0), BRASS, "xXZ")
    for s in (-1, 1):
        w = (s * cos(o), f[1] * sin(o), f[2] * sin(o)); n = add(mul(f, cos(o)), (-s * sin(o), 0, 0)); slab(m, add(c, mul(w, .42 * s0)), mul(w, .42 * s0), mul(u, .52 * s0), mul(n, .04 * s0), COVER, "x"); slab(m, add(c, mul(w, .39 * s0), mul(n, .11 * s0)), mul(w, .35 * s0), mul(u, .45 * s0), mul(n, .08 * s0), PAPER, "xz")
        for j in (-1, 1): slab(m, add(c, mul(w, .4 * s0), mul(u, .2 * j * s0), mul(n, .2 * s0)), mul(w, .22 * s0), mul(u, .05 * s0), mul(n, .01), RUST, "xXyYz")
    if 6 < t < 34:                                                 # one page turns by itself, its edge alight
        a = ((t * .13) % 1) * pi; w = (cos(a), f[1] * sin(a), f[2] * sin(a)); n = (-sin(a), f[1] * cos(a), f[2] * cos(a)); p = add(c, mul(f, .16 * s0)); slab(m, add(p, mul(w, .33 * s0)), mul(w, .32 * s0), mul(u, .43 * s0), mul(n, .012), PAPER, "xyY"); slab(m, add(p, mul(w, .69 * s0)), mul(w, .05 * s0), mul(u, .43 * s0), mul(n, .02), FIRE, "xyY", False)
    m.glow(add(c, mul(f, .2)), .3 * z, 0xFFFF9A3C, .5 * z)

def bird(m, i, t):
    q = t - 9 - 2 * i; k = clamp(q / 13)
    if q <= 0 or k >= 1: return
    k = k ** 1.25; p, e = path(i, k), path(i, min(1, k + .03)); d = [e[n] - p[n] for n in range(3)]; l = sum(v * v for v in d) ** .5 or 1; d = mul(d, 1 / l); h = (d[0] ** 2 + d[2] ** 2) ** .5 or 1; x = (d[2] / h, 0, -d[0] / h); u = (-d[1] * d[0] / h, h, -d[1] * d[2] / h); z = .6 + .7 * ease(q / 4); beat = .5 * sin(t * .9 + i * 1.7)
    at = lambda a, b, c=0.: add(p, mul(d, a * z), mul(u, b * z), mul(x, c * z)); tilt = lambda s, a: (add(mul(x, s * cos(a)), mul(u, sin(a))), add(mul(u, cos(a)), mul(x, -s * sin(a))))
    slab(m, at(0, 0), mul(x, .075 * z), mul(u, .07 * z), mul(d, .3 * z), EDGE, "z")                                   # folded body
    slab(m, at(.36, .1), mul(x, .07 * z), mul(u, .075 * z), mul(d, .1 * z), HOT, "z", False); slab(m, at(.52, .08), mul(x, .03 * z), mul(u, .03 * z), mul(d, .07 * z), RUST, "zy", False)     # head and beak
    for s in (-1, 1):                                              # two joints to a wing, the outer one burns; a forked tail
        w, n = tilt(s, .3 + beat); r, v = tilt(s, -.15 + 1.5 * beat);
        a = add(at(.04, .05), mul(w, .3 * z)); slab(m, a, mul(w, .28 * z), mul(d, .17 * z), mul(n, .028 * z), PAPER, "xXy"); g = add(at(-.08, .05), mul(w, .58 * z), mul(r, .2 * z)); slab(m, g, add(mul(r, .22 * z), mul(d, -.09 * z)), mul(d, .1 * z), mul(v, .03 * z), FIRE, "xXy", False)
        y = add(mul(d, -1), mul(x, .4 * s)); slab(m, add(at(-.3, .02), mul(y, .17 * z)), mul(y, .18 * z), mul(add(x, mul(d, .4 * s)), .06 * z), mul(u, .025 * z), RUST, "xyY", False)
    for j in range(2): b = clamp((q - 1.6 * (j + 1.2)) / 13) ** 1.25; m.cube(add(path(i, b), (0, .06 * sin(t + j), 0)), (.075 - .025 * j) * z, (GOLD, FIRE)[j], lit=False) if b > .01 else None

def catch(m, i, t):
    q = t - 22 - 2 * i
    if q <= 0 or q > 15: return
    g, b = ease(q / 4), ease((q - 6) / 9); p = FOES[i]; s = g * (1 - b); foot = (p[0], .02, p[2])
    if s > .05:                                                    # stepped fire round the feet and up the back of the mark
        for j, (r, w, h, c) in enumerate(((.42, .26, 2.3, (FIRE, RUST, DEEP)), (.45, .22, 1.7, (GOLD, FIRE, RUST)), (.5, .17, 1.1, (GOLD, FIRE)))): a = i + j * tau / 3 + t * .07; flame(m, add(foot, (cos(a) * r, 0, sin(a) * r)), w * s, h * s * (1 + .12 * sin(t * .7 + j * 2)), a, c, t + j)
    for j in range(3):                                             # the page has torn into strips: each is bent, burns at its end and closes round the mark, then flies off as ash
        a = j * tau / 3 + t * .16 + i; r = 1.0 - .4 * g + .9 * b; d, x = (cos(a), 0, sin(a)), (-sin(a), 0, cos(a)); z = 1 - .7 * b; c = add(p, mul(d, r), (0, .3 * sin(j * 2) + .6 * b, 0)); v = add((0, .3, 0), mul(x, .12)); w = add(mul(x, .85), mul(d, -.5)); n = add(mul(d, .85), mul(x, .5)); slab(m, c, mul(x, .2 * z), mul(v, .45 * z), mul(d, .025), PAPER, "xXy"); slab(m, add(c, mul(x, .2 * z), mul(w, .17 * z)), mul(w, .17 * z), mul(v, .4 * z), mul(n, .025), (RUST, FIRE)[j & 1], "xXy", False)
    m.cube(add(p, (cos(i) * (.4 + b), .3 + 1.4 * b, sin(i) * (.4 + b))), .07 * (1.1 - b), GOLD, lit=False)

def effect(m, t):
    book(m, t)
    for i in range(4): bird(m, i, t); catch(m, i, t)
