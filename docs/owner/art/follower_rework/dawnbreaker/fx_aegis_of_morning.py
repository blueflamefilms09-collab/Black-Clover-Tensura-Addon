"""Aegis of Morning (guard): twelve feathers leave the wings and close round him as an overlapping shell of four shields"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dawn_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 44, (6, 14, 38), 7.6, (0, 1.05, 0), -28

def pose(t): k, d = out(t / 7), out((t - 32) / 8); return {"arm_r": [30 + 58 * k - 40 * d, 6, 0], "arm_l": [30 + 30 * k - 40 * d, 24 - 30 * k + 30 * d, 0], "head": [6 * k, 0, 0]}

def effect(m, t):
    go, brk = smooth(t / 10), out((t - 31) / 13); sway = .10 * sin(max(0, t - 10) * .16)
    # 1 four shields of three feathers, tip down, their tops at the chest so that his face stays free. One always stands in front; between two shields the gap is a few degrees
    for k in range(4):
        home, back = pi / 2 + (k - 1.5 + .5) * pi / 2 + sway, -pi / 2 + (k - 1) * .5; back += tau * round((home - back) / tau); push = .25 * out((t - 10) / 3) * (1 - out((t - 13) / 5))
        for j in (-1, 0, 1):
            f = clamp((t - 31 - (k + j + 1) * .5) / 11)
            if f >= 1: continue
            a = back + (home - back) * go + j * .50 * (.45 + .55 * go); o, s = V(cos(a), 0, sin(a)), V(-sin(a), 0, cos(a)); r = .75 + .42 * go + push + (.07 if j == 0 else 0)
            fly = o * 1.5 * f + V(0, .9 * sin(pi * f * .8) - .9 * f * f, 0); L = (1.55 if j == 0 else 1.08) * (.45 + .55 * go) * (1 - .55 * f)
            feather(m, o * r + V(0, 1.42 + .55 * (1 - go) - (-.10 if j == 0 else .08) + .03 * sin(t * .2 + k * 1.6), 0) + fly, V(0, -1, 0) - o * (.10 - 1.6 * f) + s * j * 1.0 * f, -s - o * 1.2 * f, L, .68, .10, .10, body=WHITE if j == 0 else CREAM, base=.66)
        if go > .6 and brk < .7: a = back + (home - back) * go; o = V(cos(a), 0, sin(a)); m.gem(o * (1.17 + push + .15) + V(0, 1.10, 0), V(0, 1, 0), .15 * (1 - brk), .34 * (1 - brk), SUN, pi / 4, lit=False)      # a sun stud on each
    # 2 a thin gold hoop holds the shell and turns the other way
    if t > 6 and brk < .75: m.ring((0, 1.10, 0), (.05 * sin(-t * .13), 1, .05 * cos(-t * .13)), (1.27 * out((t - 6) / 4) + .25 * out((t - 10) / 3) * (1 - out((t - 13) / 5))) * (1 + .5 * brk), .03 * (1 - brk), GOLD, 24)
    # 3 the shove: short gold sunrays run out along the ground to the real radius of 5, points outwards, the way the foes are pushed. They stay small, the shields are the picture
    x = clamp((t - 10) / 11)
    if 0 < x < 1:
        for k in range(16): a = tau * k / 16 + .1; o = V(cos(a), 0, sin(a)); q = 1.4 + 3.1 * out(x); sunray(m, o * q + V(0, .02, 0), o, V(0, 1, 0), .13 * (1 - .5 * x), (.60 if k & 1 else .42) * (1 - .4 * x), .07, (GOLD, SUN)[k & 1])
    # 4 sparks: gathered from the wings, and the last ones when it opens
    for k in range(6): puff(m, k, V(0, 1.5, -.5), t - k * .5, 1.3, 11, .06, (SUN, WHITE)[k & 1]); puff(m, k + 9, V(0, 1.2, 0), t - 31, 2.4, 12, .07, (SUN, ORANGE)[k & 1])
    m.glow((0, 1.35, .25), .8 * go, 0xFFFFD070, .4 * (1 - brk) * (1 - .5 * go) + .5 * max(0, 1 - abs(t - 11) / 3))
