"""Clockface Bulwark: twelve hour-plates lock round it one after the other, the hands close the clock (gather, hold, break)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 64, (7, 30, 55), 7.6, (0, 1.1, 0), -24
R, BREAK = 2.35, 50
def pose(t): k = ease(t / 8); return {"arm_l": [44 + 34 * k, 22 - 16 * k, 0], "arm_r": [14 - 20 * k, 10 + 16 * k, 0]}

def effect(m, t):
    fall = clamp((t - BREAK) / 12); O = (0, 0, 0)
    for k in range(12):                                        # the hours: plates of bronze with a cream face and a raised mark, knee to chest high so it can see out
        a = tau * k / 12; j = back((t - 1 - k * .9) / 5); q = (k * 5) % 12 / 12 * .35; f = clamp((fall - q) / .65)
        if t < 1 + k * .9 or f >= 1: continue
        big = k % 3 == 0; H = (.66 if big else .50) * (1 - .5 * f); lean = -.20 + 1.5 * f * f + .015 * sin(t * .5 + k); r = R + .8 * f; y = -1.2 * (1 - j) + H * cos(lean) + .05 - .3 * f
        out, side = (sin(a), 0, cos(a)), (cos(a), 0, -sin(a)); U = (out[0] * sin(lean), cos(lean), out[2] * sin(lean)); N = (out[0] * cos(lean), -sin(lean), out[2] * cos(lean)); c = polar(O, a, r + H * sin(lean), y)
        b = lambda o, x, u, hw, hh, d, col, lit=True: m.box([c[i] + N[i] * o + side[i] * x + U[i] * u for i in range(3)], [side[i] * hw for i in range(3)], [U[i] * hh for i in range(3)], [N[i] * d for i in range(3)], col, lit)
        s = 1 - .4 * f; b(0, 0, 0, .47 * s, H, .09, BRONZE); b(.10, 0, 0, .36 * s, H * .80, .05, CREAM); b(0, 0, H, .52 * s, .07, .14, GOLD)
        now = (int(t / 7) + 8) % 12 == k and 12 < t < BREAK; b(.17, 0, .1, .07 * (1.7 if big else 1), H * (.5 if big else .38), .05, AMBER if now else INK, not now)       # the mark of the current hour is lit
    # the two hands: solid pointers at knee height; the long one runs, the short one creeps the other way; both stop at twelve when the plates lock
    open_, sweep = ease(t / 8) * (1 - rise(fall * 1.6)), clamp((t - 2) / 11)
    if open_ > .05:
        for L, w, a, y, col in ((1.95, .10, tau * ease(sweep) + (0 if t < 13 else (t - 13) * .13), .42, GOLD), (1.35, .15, -tau * .5 * ease(sweep) + pi - (0 if t < 13 else (t - 13) * .02), .26, BRASS)):
            L *= open_; m.bar(polar(O, a, .35, y), polar(O, a, L * .72, y), w * .55, col); m.gem(polar(O, a, L * .84, y), (sin(a), 0, cos(a)), w * 1.7, L * .42, HOT if L > 1.4 * open_ else GOLD, pi / 4, lit=L <= 1.4 * open_)
    # three meshed cogs under the plates carry them; they turn against each other
    if t < BREAK + 9:
        g = ease(t / 6) * (1 - rise((t - BREAK) / 9))
        for k, a in enumerate((pi / 3, pi, -pi / 3)):
            if g > .05: cog(m, polar(O, a, 1.62, .10), .52 * g, .07, 6, (t if t < BREAK else BREAK) * (.10, -.10, .10)[k], BRASS, GOLD, INK, 8)
    # absorption: amber beads run from the plates into the lamp in its chest
    if 13 < t < BREAK:
        for k in range(5): s = ((t * .045 + k / 5) % 1); p = polar(O, k * tau / 5 + .5, 2.1 * (1 - s) + .35 * s, .9 + .55 * s + .4 * sin(pi * s)); m.cube(p, .05 + .04 * s, AMBER if k & 1 else HOT, lit=False)
        m.glow((0, 1.22, .36), .5 + .08 * sin(t * .4), 0xFFFFA030, .7)
    if t > BREAK: bits(m, (0, .8, 0), t - BREAK, 7, .26, (GOLD, INK, CREAM), .22, .08)
