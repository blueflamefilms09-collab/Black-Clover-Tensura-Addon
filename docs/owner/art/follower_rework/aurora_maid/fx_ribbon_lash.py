"""Ribbon Lash: the ribbon cracks out 12 blocks, winds round the foe and pulls tight (line attack, slows)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from aurora_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 34, (7, 18, 27), 15.5, (0, 1.7, 5.9), -74

def pose(t): k = ease(t / 5); s = ease((t - 8) / 4); return {"arm_r": [30 - 60 * k + 100 * s, 16 + 20 * k * (1 - s), 0]}

def effect(m, t):
    coil, out_, tie, burst = ease(t / 8), ease((t - 8) / 6), ease((t - 14) / 5), ease((t - 23) / 11); S = V(-.55, 1.25, .35); reach = 11.4 * out_
    # gather: the ribbon rolls up beside her into a tight spool
    if t < 14:
        n = 16; pts = []
        for i in range(n + 1): a = i * .62 * coil + t * .35; r = (.2 + .035 * i) * coil * (1 - out_); pts.append(S + V(-.25 - .25 * coil, sin(a) * r + .25, cos(a) * r))
        out_ < .9 and strip(m, pts, V(1, 0, 0), .16, .03, lambda i: AURORA[(i // 4) % 4])
    # the lash: a wave that runs to the tip and flattens as it pulls tight; two threads, the thin one the other way round
    if out_ > .05:
        n = 26; q = 1 - burst ** 3
        for k in (0, 1):
            pts = [S + V(0, 0, reach * i / n) + V(cos(i * .5 - t * .8 + k * pi), sin(i * .5 - t * .8 + k * pi), 0) * (.5 - .34 * tie) * sin(pi * min(1, i / n * 1.02)) * (1 + .3 * k) for i in range(n + 1)]
            w = [V(cos(i * .28 + t * .2), sin(i * .28 + t * .2), 0) for i in range(n)]
            if burst <= 0: strip(m, pts, w, (.27, .07)[k], (.04, .035)[k], lambda i: GOLD if k else AURORA[(i // 3) % 4])
            else:
                for i in range(0, n, 1 + k): c = pts[i] + V(sin(i * 2.3), .7 + cos(i * 1.7), 0) * .7 * burst; m.box(c, V(0, 0, .24) * q, w[i] * .24 * q, V(-w[i][1], w[i][0], 0) * .03, GOLD if k else AURORA[(i // 3) % 4])
        # its head: a lily bud driven point first
        tip = S + V(0, 0, reach); burst < .9 and lily(m, tip + V(0, .5 * burst, 0), (0, 0, 1), .95 * (1 - burst ** 3), .75 * tie, LACE, 5, t * .3)
    # the bind: three loops closing on the foe at different heights, each at its own tilt
    if tie > 0:
        for k in range(3): m.ring((S[0], .55 + .55 * k, S[2] + 11.4), (.35 * sin(t * .2 + k * 2), 1, .35 * cos(t * .2 + k * 2)), 1.25 - .65 * tie + burst * (.5 + .25 * k), .1 * (1 - burst ** 3) + .001, (TEAL, VIOLET, PINK)[k], 12)
        m.glow(S + V(0, 0, 11.4), .7 * (1 - burst), 0xFF8FF5E0, .8 * (1 - burst))
