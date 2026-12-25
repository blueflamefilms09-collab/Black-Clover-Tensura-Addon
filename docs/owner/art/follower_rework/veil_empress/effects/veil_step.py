"""Veil Step (dash 8 blocks): she slips out of her own veil, which stays standing with her crown on it and sinks to a heap of silk; ribbons follow her and bind the feet at the exit"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from silk_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (7, 14, 29), 11.6, (0, 1.5, 4.4), -78
FOES = ((1.3, 9.1), (-.7, 9.6)); Z = lambda t: 8 * ease((t - 9) / 6)
# her outline in silk, from the hem up: (radius, height); and the same rings again as folds of a heap on the ground
SHAPE = ((.94, .04), (.74, .38), (.47, 1.00), (.50, 1.36), (.42, 1.62), (.37, 1.92), (.31, 2.10)); HEAP = ((.98, .03), (.92, .20), (.62, .16), (.74, .34), (.40, .30), (.48, .44), (.26, .46))
COLS = (ROSE, BLUSH, PEARL, PEARL, SILVER, PEARL)
def at(t): return (0, 0, Z(t))
def pose(t):
    k = ease(t / 6) * (1 - ease((t - 18) / 8)); return {"arm_r": [24 - 50 * k, 6 + 35 * k, 0], "arm_l": [6 - 40 * k, 8 + 45 * k, 0], "leg_r": [30 * k, 0, 0], "leg_l": [-30 * k, 0, 0]}
def effect(m, t):
    up, sink, gone, z = ease(t / 8), clamp((t - 18) / 9), clamp((t - 31) / 8), Z(t); sink = sink * sink * (3 - 2 * sink); s = 1 - fall(gone)
    if s > .04 and up > .05:                                    # the empty veil: it rises round her from the ground, holds her shape without her, then sinks in soft folds
        n = 10; ring = []
        for j, ((r0, h0), (r1, h1)) in enumerate(zip(SHAPE, HEAP)):
            r, h = (r0 + (r1 - r0) * sink) * (.4 + .6 * s), (h0 * min(1, up * (1.6 - .1 * j)) * (1 - sink) + h1 * sink) * s; ring.append([polar((0, 0, 0), tau * i / n, r * (1 + ((1 - sink) * (.14, .17, .15, .06, .03, 0, 0)[j] * (-1) ** i + .16 * sink * sin(3 * tau * i / n + j * 1.9) * (j < 5))), h + .05 * sink * sin(tau * 2 * i / n + j)) for i in range(n)])
        for j in range(6):
            for i in range(n):
                a, b, c, d = ring[j][i], ring[j][(i + 1) % n], ring[j + 1][(i + 1) % n], ring[j + 1][i]; q = norm(cross(sub(b, a), sub(d, a))); o = norm(add(mul(add(a, c), .5), (0, -.4 if sink < .5 else -.1, 0))); m.face([a, b, c, d], sheer(COLS[j], (.92, .72)[0 < j < 5] + .26 * sink), q if dot(q, o) > 0 else mul(q, -1))
        # her crown stays on top of it: the gold band and the five spikes, highest in front
        y = ring[6][0][1]; f = lambda a, r, h: (sin(a) * r, y + h, cos(a) * r); k6 = tau / 6
        for i in range(6): m.face([f(k6 * (i - .5), .34, -.05), f(k6 * (i + .5), .34, -.05), f(k6 * (i + .5), .37, .15), f(k6 * (i - .5), .37, .15)], GOLD, (sin(k6 * i), 0, cos(k6 * i)))
        for i in range(-2, 3): a = i * .55; leaf(m, f(a, .35, .12), f(a, .42, .62 - .13 * abs(i)), (.09 * cos(a), 0, -.09 * sin(a)), (sin(a), 0, cos(a)), (GOLD, OLD), .05, .2)
        for sd in (1, -1):                                      # and the two long veil tails behind
            P = [(sd * (.20 + .34 * sin(pi * x)) * (1 + .5 * sink), (2.05 - 1.45 * x) * min(1, up * 1.4) * (1 - sink) * s + (.42 - .36 * x) * sink * s, -.34 - (.62 * x ** .7 + .06 * sin(t * .3 + 4 * x)) * (1 + .9 * sink)) for x in (0, .25, .5, .75, 1)]; W = [(.14 + .035 * j, 0, -.05 * j * sd) for j in range(5)]
            panel(m, [add(p, w, -1) for p, w in zip(P, W)], [add(p, w) for p, w in zip(P, W)], [sheer(PEARL, .9), sheer(PEARL, .9), sheer(BLUSH, .9), ROSE])
    # two ribbons that draw the way she went, smooth waves with a gold thread; their tails catch up and pull straight
    if z > .2:
        tail = 8 * ease((t - 14) / 6)
        for k in (0, 1):
            if z - tail < .15: continue
            P, W = [], []; n = 12
            for j in range(n + 1): x = j / n; q = tail + (z - tail) * x; amp = .5 * sin(pi * x) * (1 - ease((t - 16) / 10) * .6); b = q * .95 + k * pi; P.append((amp * cos(b), 1.2 + amp * sin(b), q)); W.append((.10 * sin(b), .16 * (.2 + sin(pi * x)) * (1 - .25 * cos(b)), 0))
            A = [add(p, w) for p, w in zip(P, W)]; panel(m, A, [add(p, w, -1) for p, w in zip(P, W)], [sheer((ROSE, SILVER)[k], .92)]); rim(m, A, (GOLD, BLUSH)[k], .02)
    # the exit: ribbon loops leave her waist, widen, drop and pull tight round the feet of those near her
    o, end = ease((t - 16) / 7), clamp((t - 31) / 8)
    if o > .03 and end < 1:
        for i, (x, zz) in enumerate(FOES):
            c = mix((0, 1.1, 8), (x, .32, zz), o); r = .42 + .3 * sin(pi * o)
            for k in (0, 1): n = 8; P = [polar(c, tau * j / n + t * (.16, -.12)[k], r * (1 + .1 * k) + .9 * end * (1 + k * .4), .3 * k + .06 * sin(tau * 2 * j / n + t * .3) + .3 * end) for j in range(n + 1)]; h = (0, .09 * (1 - fall(end)), 0); panel(m, [add(p, h) for p in P], [add(p, h, -1) for p in P], [(ROSE, PEARL)[k]])
        m.glow((0, 1.1, 8), .7 * o * (1 - ease((t - 20) / 8)), 0xFFF49AB6, .6)
    for k in range(3):                                          # few petals: they mark the line and fall
        b = 10 + k * .8; q = clamp((t - b) / 20)
        if 0 < q < 1: petal(m, (.7 * sin(k * 2.4) * (1 + q), 1.7 - 1.6 * q + .3 * sin(k), 8 * (k + .5) / 3 + .4 * q), .28 * min(1, 6 * q, 5 * (1 - q)), t * .2 + k, t * .15 + k, (PINK, ROSE, BLUSH)[k % 3], False)
