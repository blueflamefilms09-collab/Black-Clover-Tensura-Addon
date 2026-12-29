"""Ribbon Lash: the ribbon cracks out 12 blocks, winds round the foe and pulls tight (line attack, slows)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from aurora_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 34, (7, 18, 27), 14.6, (0, 1.6, 5.9), -58
FOE = V(-.7, 0, 11.2); DUMMIES = ((FOE, (150, 92, 88)),)

def pose(t): k = ease(t / 5); s = ease((t - 8) / 4); return {"arm_r": [34 + 66 * k - 6 * s, 38 - 26 * k, 0]}

def loop(m, c, r, tilt, half, colour, n=14):
    """a closed band of ribbon round the foe"""
    y = unit(tilt); a, b = m.across(y); p = [c + (a * cos(tau * i / n) + b * sin(tau * i / n)) * r for i in range(n + 1)]; sheet(m, [q - y * half for q in p], [q + y * half for q in p], .035, colour)

def effect(m, t):
    coil, out_, tie, burst = ease(t / 7), ease((t - 8) / 6), ease((t - 14) / 4), ease((t - 23) / 11); S = V(-.62, 1.52, .95); end = FOE + V(0, 1.15, -.5); reach = (end - S) * out_
    # gather: the ribbon winds into a big spool in front of the raised hand, a gold thread round its rim, the lily bud already lit in the middle. It is what the foe sees first.
    if out_ < .85:
        f = unit(V(.62, .12, .78)); x, y = m.across(f); q = coil * (1 - out_); C = S + f * .15; w = f * (.2 + .1 * coil)
        P = [C + (x * cos(a) + y * sin(a)) * (.24 + .72 * i / 24) * q for i in range(25) for a in [i * .56 - t * .4]]; strip(m, P, f, .2 + .06 * coil, .03, lambda i: AURORA[(i // 5) % 4])
        T = [C + f * .12 + (x * cos(a) + y * sin(a)) * 1.14 * q for i in range(17) for a in [tau * i / 16 + t * .25]]; strip(m, T, f, .045, .045, lambda i: GOLD, False)
        lily(m, C + f * .1, f, .62 * q, .12, 5, t * .2); m.glow(C + f * .3, .5 * q, 0xFF8FF5E0, 1.1 * q)
    # the lash: a wave that runs to the tip and flattens as it pulls tight; the gold thread runs the other way round
    if out_ > .05:
        n = 22; q = 1 - burst ** 3
        for k in (0, 1):
            pts = [S + reach * i / n + V(cos(i * .55 - t * .8 + k * pi), sin(i * .55 - t * .8 + k * pi), 0) * (.5 - .36 * tie) * sin(pi * min(1, i / n * 1.02)) * (1 + .3 * k) for i in range(n + 1)]; w = [V(cos(i * .3 + t * .2), sin(i * .3 + t * .2), 0) for i in range(n)]
            if burst <= 0: strip(m, pts, w, (.27, .07)[k], (.04, .035)[k], lambda i: GOLD if k else AURORA[(i // 3) % 4])
            else:
                for i in range(0, n, 1 + k): c = pts[i] + V(sin(i * 2.3), .5 + cos(i * 1.7) - .8 * burst, sin(i * 3.1) * .5) * .8 * burst; m.box(c, V(0, sin(i), cos(i)) * .24 * q, w[i] * .22 * q, V(-w[i][1], w[i][0], 0) * .03, GOLD if k else AURORA[(i // 3) % 4])
        if burst < .9: lily(m, end - reach / max(out_, .01) * (1 - out_) + V(0, .5 * burst, -.1), V(0, .15, -1) if tie > .3 else V(0, 0, 1), .7 * (1 - burst ** 3), .1 + .8 * tie, 5, t * .1)      # the bud flies ahead and opens as the knot on the foe's chest
    # the bind: three bands of ribbon close round the foe at knees, waist and chest
    if tie > 0:
        for k in range(3):
            if burst < .95: loop(m, FOE + V(0, .5 + .42 * k - .3 * burst * (2 - k), 0), .62 + .75 * (1 - tie) + burst * (.45 + .3 * k), V(.22 * sin(t * .15 + k * 2.1), 1, .22 * cos(t * .15 + k * 2.1)), .1 * (1 - burst ** 2) + .002, lambda i, k=k: (TEAL, VIOLET, PINK)[k] if i % 4 else AQUA)
        m.glow(end, .6 * (1 - burst), 0xFF8FF5E0, .7 * (1 - burst))
