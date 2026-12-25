"""Clockface Bulwark: twelve numbered clock segments lock round it, two hands sweep above them, meshed cogs drive it at the foot (gather, hold, break)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 64, (8, 30, 56), 7.2, (0, 1.0, 0), 24
R, BREAK = 2.4, 50
def pose(t): k = ease(t / 8); return {"arm_r": [10 + 18 * k, 16, 0]}
I = lambda x: (x, -1, x, 1); VV = lambda x: ((x - .34, 1, x, -1), (x, -1, x + .34, 1)); X = lambda x: ((x - .34, 1, x + .34, -1), (x - .34, -1, x + .34, 1))
NUM = ((*X(-.5), I(.2), I(.62)), (I(0),), (I(-.25), I(.25)), (I(-.45), I(0), I(.45)), (I(-.6), *VV(.2)), VV(0), (*VV(-.25), I(.45)), (*VV(-.5), I(.15), I(.55)), (*VV(-.65), I(-.05), I(.3), I(.65)), (I(-.6), *X(.15)), X(0), (*X(-.25), I(.5)))      # XII I II ... XI as strokes

def effect(m, t):
    fall = clamp((t - BREAK) / 12); O = (0, 0, 0)
    for k in range(12):                                        # the hours: wide at the top, narrow at the foot, like the segments of a dial stood on end; waist to chest high, so it can see out
        a = tau * k / 12; j = back((t - 1 - k * .9) / 5); f = clamp((fall - (k * 5) % 12 / 12 * .35) / .65)
        if t < 1 + k * .9 or f >= 1: continue
        big = k % 3 == 0; H = (.72 if big else .56) * (1 - .4 * f); lean = -.12 + 1.6 * f * f; r = R + .7 * f; y = -1.4 * (1 - j) + H * cos(lean) + .04 - .25 * f
        out, S = V(sin(a), 0, cos(a)), V(cos(a), 0, -sin(a)); U = V(out[0] * sin(lean), cos(lean), out[2] * sin(lean)); N = V(out[0] * cos(lean), -sin(lean), out[2] * cos(lean)); c = V(*polar(O, a, r + H * sin(lean), y)); d = .09
        w = lambda u, g=1.: (.485 + .115 * u) * g; at = lambda x, u, o: c + S * x + U * u * H + N * o
        trap = lambda o, u0, u1, g: [at(-w(u0, g), u0, o), at(w(u0, g), u0, o), at(w(u1, g), u1, o), at(-w(u1, g), u1, o)]
        now = (int(t / 7) + 8) % 12 == k and 13 < t < BREAK
        for s in (1, -1):                                       # the same face outside and inside, so a player behind the wall can read it too
            on(m, c, 0, trap(s * d, -1, -.55, 1), UMBER, N * s); on(m, c, 0, trap(s * d, -.55, 1, 1), BRONZE, N * s); on(m, c, 1, trap(s * (d + .03), -.80, .76, .80), CREAM, N * s)
            for x0, u0, x1, u1 in NUM[k]:
                z = .5 if big else .42; p, q = V(x0 * .40 * s, u0 * z), V(x1 * .40 * s, u1 * z); e = V(.052 if big else .04, 0)
                on(m, c, 2, [at(*(p - e), s * (d + .07)), at(*(p + e), s * (d + .07)), at(*(q + e), s * (d + .07)), at(*(q - e), s * (d + .07))], EMBER if now else INK, N * s, lit=not now)
        for s in (1, -1): m.face([at(s * w(-1), -1, -d), at(s * w(-1), -1, d), at(s * w(1), 1, d), at(s * w(1), 1, -d)], UMBER, S * s)
        block(m, at(0, 1, 0), S * .64, U * .06, N * .14, GOLD if big else BRASS)
    # the two hands sweep ABOVE the plates and stay inside the ring; they pull in before the plates open
    open_, sweep = ease((t - 2) / 8) * (1 - rise((t - 44) / 6)), clamp((t - 2) / 11)
    if open_ > .05:
        for L, wd, a, y, col, tip in ((2.15, .07, tau * ease(sweep) + max(0, t - 13) * .13, 1.86, GOLD, HOT), (1.65, .10, 2.1 + tau * .5 * ease(sweep) + max(0, t - 13) * .012, 1.74, IRON, IRON)):
            L = .95 + (L - .95) * open_; m.bar(polar(O, a, .95, y), polar(O, a, L - .3, y), wd, col); m.gem(polar(O, a, L - .22, y), (sin(a), 0, cos(a)), wd * 2.4, .44, tip, pi / 4, lit=tip != HOT)
        m.ring((0, 1.8, 0), (0, 1, 0), .92, .05, BRASS, 8)
    # the drive at the foot: one gear round its feet, two smaller ones in front that really mesh with it, tooth in gap
    g = ease(t / 6) * (1 - rise((t - BREAK) / 9))
    if g > .05:
        turn = min(t, BREAK) * .05; gear(m, (0, .1, 0), .80 * g, .08, 12, turn, (BRASS, TAN), GOLD, None, .74, .16 * g)
        for a in (.62, -.95): gear(m, polar(O, a, 1.42 * g, .1), .50 * g, .08, 6, a + pi + pi / 6 - (turn - a) * 2, (TAN, BRONZE), BRASS, INK, .5, .16 * g)
    # absorption: amber beads run from the plates into the lamp in its chest
    if 13 < t < BREAK:
        for k in range(4): s = ((t * .045 + k / 4) % 1); p = polar(O, k * tau / 4 + .5, 2.1 * (1 - s) + .45 * s, .9 + .35 * s + .4 * sin(pi * s)); m.cube(p, .05 + .04 * s, AMBER if k & 1 else HOT, lit=False)
        m.glow((0, 1.22, .45), .5 + .08 * sin(t * .4), 0xFFFFA030, .7)
    if t > BREAK: bits(m, (0, .8, 0), t - BREAK, 7, .26, (GOLD, INK, CREAM), .22, .08)
