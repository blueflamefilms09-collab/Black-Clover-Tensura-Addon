"""Aegis of Morning (guard): four plates of his own feathers swing out from the wings and close round him"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dawn_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 44, (6, 14, 38), 8.2, (0, 1.35, 0), -28

def pose(t): k, d = out(t / 7), out((t - 32) / 8); return {"arm_r": [30 + 68 * k - 50 * d, 6, 0], "arm_l": [30 + 30 * k - 40 * d, 24 - 30 * k + 30 * d, 0], "head": [6 * k, 0, 0]}

def effect(m, t):
    go, brk = smooth(t / 10), out((t - 31) / 13); turn = .085 * max(0, t - 5) + .25
    # 1 four shields: three feathers each, tip down, long one in the middle. They come from the wings (behind him) and take their quarter
    for k in range(4):
        home, back = tau * k / 4 + pi / 4 + turn, -pi / 2 + (k - 1.5) * .45; back += tau * round((home - back) / tau); a = back + (home - back) * go; o, s = V(cos(a), 0, sin(a)), V(-sin(a), 0, cos(a)); r = (.7 + .75 * go) * (1 + .5 * out((t - 10) / 3) * (1 - out((t - 13) / 5)))
        top = 2.05 + .5 * (1 - go) + .07 * sin(t * .2 + k * 1.6)
        for j in (-1, 0, 1):
            f = clamp((t - 31 - (k + j + 1) * .5) / 10)
            if f >= 1: continue
            fly = o * 1.5 * f + s * j * 1.1 * f + V(0, .9 * sin(pi * f * .8) - .9 * f * f, 0); L = (1.5 if j == 0 else 1.15) * (.4 + .6 * go) * (1 - .55 * f)
            feather(m, o * (r + (.07 if j == 0 else 0)) + V(0, top - (0 if j == 0 else .12), 0) + s * j * .23 + fly, V(0, -1, 0) + s * j * (.2 + 1.2 * f) + o * (-.10 + 1.6 * f), s + o * 1.2 * f, L, .5, .09)
        if go > .6 and brk < .7: p = o * (r + .17) + V(0, top - .28, 0); m.gem(p, o, .17 * (1 - brk), .30 * (1 - brk), SUN, pi / 4, lit=False)          # a sun stud holds the three together
    # 2 his halo lies at the waist and turns the other way
    halo(m, (0, 1.05, 0), (.10 * sin(t * .1), 1, .10 * cos(t * .1)), 1.05 * out((t - 4) / 6), .045, -t * .13, rays=8, ray=.34 * out((t - 5) / 5), brk=brk, segs=14)
    # 3 the shove: a low wave from him to the real radius of 5, with eight blunt rays that lean the way the foes are pushed
    x = clamp((t - 10) / 11)
    if 0 < x < 1:
        q = 1 + 4 * out(x); m.ring((0, .16, 0), (0, 1, 0), q, .15 * (1 - x), CREAM, 18, lit=False)
        for k in range(8): a = tau * k / 8 + .2; o = V(cos(a), 0, sin(a)); m.gem(o * (q - .15) + V(0, .22, 0), o + V(0, .55, 0), .13 * (1 - x), .75 * (1 - .6 * x), (GOLD, ORANGE)[k & 1], a)
    # 4 sparks: gathered from the wings, and the last ones when it opens
    for k in range(6): puff(m, k, V(0, 1.5, -.5), t - k * .5, 1.3, 11, .06, (SUN, WHITE)[k & 1]); puff(m, k + 9, V(0, 1.2, 0), t - 31, 2.4, 12, .07, (SUN, ORANGE)[k & 1])
    m.glow((0, 1.35, .25), .8 * go, 0xFFFFD070, .5 * (1 - brk) * (1 - .5 * go) + .6 * max(0, 1 - abs(t - 11) / 3))
