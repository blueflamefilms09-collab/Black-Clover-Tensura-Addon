"""Aurora Curtain: her ribbons fall round her like a drawn curtain, held by her lily, and burst into scraps (guard, 5 s Resistance)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from aurora_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (7, 18, 33), 8.9, (0, 1.6, .1), -20

def pose(t): k = ease(t / 6) * (1 - ease((t - 28) / 8)); return {"arm_r": [34, 38 + 14 * k, 0], "arm_l": [88, 52 + 6 * k, 0]}

def around(a, r, y): return V(sin(a) * r, y, cos(a) * r)                     # angle from her front (+z)

def effect(m, t):
    fall, burst = ease(t / 14), ease((t - 28) / 12); top = 3.05 + .05 * sin(t * .3); keep = 1 - burst ** 3
    # two ribbons swing down from the lily, one to each side, and cross only behind her: from the front she stays free to be seen
    for k, (way, cols) in enumerate(((1, (AQUA, TEAL)), (-1, (VIOLET, PINK)))):
        n = 22; pts = []
        for i in range(n + 1): u = i / n * fall; pts.append(around(pi + way * 1.95 * sin(u * pi * 2.5 + .12 * sin(t * .2)), (.3 + 1.4 * u ** .6 - .16 * k) * (1 + .5 * burst * (.6 + .4 * sin(i * 2.1))), top - (top - .5) * u ** 1.15 + burst * .5 * sin(i * 1.3)))
        if burst <= 0: strip(m, pts, V(0, 1, 0), .2, .035, lambda i: cols[(i // 3) % 2])
        else:                                                       # torn: every piece turns on its own and shrinks
            for i in range(n): c = (pts[i] + pts[i + 1]) / 2; a = i * 1.9 + burst * 3; m.box(c, V(cos(a), .3, sin(a)) * .2 * keep, V(-.3 * cos(a), 1, -.3 * sin(a)) * .17 * keep, V(-sin(a), 0, cos(a)) * .035, cols[(i // 3) % 2])
    # the hem: one closed lace ruffle in uneven folds, hanging from a gold band
    if fall > .6:
        h = ease((t - 9) / 5); n = 30; q = [(tau * i / n - t * .03) for i in range(n + 1)]; w = lambda i: 1.62 * h + burst * .75
        if burst < .97:
            sheet(m, [around(a, w(i) + (.24 if i % 2 else 0) + .05 * sin((i % n) * 2.2), .04 + (.05 if i % 3 else .14) * keep + burst * .3) for i, a in enumerate(q)], [around(a, w(i) + (.07 if i % 2 else 0), .06 + .42 * keep + burst * .3) for i, a in enumerate(q)], .025, lambda i: LACE if i % 5 else 0xFFFFFFFF, caps=(False, False))
            b = [around(tau * i / 20 - t * .03, w(0) + .04, .5 * keep + .06 + burst * .3) for i in range(21)]; strip(m, b, V(0, 1, 0), .05 * keep, .05 * keep, lambda i: GOLD)
    # the push: when the bell lands a standing band of lace with a gold rim and small lilies runs out to the full four blocks
    p = ease((t - 13) / 9)
    if 0 < t - 13 < 14:
        r, z = 1.8 + 2.2 * p, min(1, (27 - t) / 5); n = 16; ring = lambda y: [around(tau * i / n + t * .02, r, y * z) for i in range(n + 1)]
        sheet(m, ring(.03), ring(.2), .03, lambda i: LACE if i % 2 else AQUA, caps=(False, False)); sheet(m, ring(.2), ring(.32), .05, lambda i: GOLD, caps=(False, True))
        for i in range(5): lily(m, around(tau * i / 5 + t * .02 + .3, r, .3 * z), V(0, 1, 0), .5 * z, .7, 4, i, caps=False, heart=False)
    # the lily that holds it shut: opens as the curtain closes
    q = ease(t / 8) * keep; q > .03 and lily(m, V(0, top + .1 + burst * .5, .05), (.12, .62, .78), 1.0 * q, .15 + .65 * fall, 6, t * .05)
    # sparks of light climbing at her back and sides
    for i in range(5): u = (t * .028 + i / 5) % 1; m.cube(around(pi + 1.9 * sin(i * 2.4 + t * .1), 1.45 - .9 * u + burst * .6, .4 + 2.4 * u), .035 * keep + .001, HOT if i % 2 else GOLD, lit=False)
    m.glow((0, top + .2, 0), .5 * q, 0xFF8FF5E0, .7 * q)
