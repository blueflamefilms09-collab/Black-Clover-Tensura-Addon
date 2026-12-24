"""The Fortress Stands (Unbroken Gate, domain, 12 blocks): his lost fortress stands up round him, stone by stone"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwark_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 64, (11, 25, 56), 27, (0, 2.2, 0), -24
R, N = 11.4, 12                                                                       # wall middle line; outer face = the true 12 blocks

def pose(t): k = ease(t / 8) * (1 - ease((t - 50) / 10)); return {"arm_r": [18 + 36 * k, 0, 30 * k], "arm_l": [70 * k, 14, 0], "leg_l": [26 * k, 0, 0], "leg_r": [-20 * k, 0, 0]}

def effect(m, t):
    fall = lambda k: drop((t - 48 - (k * 5 % 7) * .7) / 10)
    for k in range(N):                                                               # twelve lengths of curtain wall: even = wall, every third = a gate tower
        a = tau * (k + .5) / N; tower = k % 3 == 1; up = back((t - 8 - min(k, N - 1 - k) * 1.3) / 8); d = fall(k); seam = clamp((t - 1 - min(k, N - 1 - k)) / 4)
        f = turned(a, .55 * d * (1 if k % 2 else .7)); foot = (sin(a) * R, 0, cos(a) * R)
        if seam > 0 and up < .3 and t < 30: m.box(add(foot, (0, .05, 0)), tuple(q * 2.7 * seam for q in f[0]), (0, .05, 0), (sin(a) * .1, 0, cos(a) * .1), RUNE, lit=False)   # the ground plan is drawn first
        if up <= .02 or d >= 1: continue
        h = (2.3 if tower else 1.35 - .5 * ease((t - 26) / 6)) * up * (1 - .92 * d); w = 1.15 if tower else 2.0; c = add(foot, f[1], h)
        slab(m, c, f, w, h, .75 if tower else .5, STONE if k % 2 else 0xFF8A919C)
        if not tower: slab(m, at(foot, f, 0, .22 * up), f, w + .1, .22 * up * (1 - d), .62, DARK)      # curtain walls sink to chest height after tick 26: nobody's sight stays blocked
        top = add(foot, f[1], 2 * h)
        if tower:
            slab(m, add(top, f[1], .12), f, w * 1.16, .14, .9, GOLD)
            for x in (-.95, .95): slab(m, at(top, f, x, .52), f, .32, .3, .85, PALE)
            slab(m, at(c, f, 0, h * .25, -.77), f, .14, .55 * up, .05, HOT, lit=False)      # the arrow slit is lit, towards him
            if d < .3:                                                                # a torn banner on its pole
                s = sin(t * .16 + k); m.bar(at(top, f, 0, .2), at(top, f, 0, 2.6), .07, OLD)
                for j in (0, 1): slab(m, at(top, f, .55 + .95 * j, 2.05 - .1 * j, .16 * s * (j + 1)), f, .48, (.5, .32)[j], .05, (RED, BLOOD)[j])
        else:
            for x in (-1.35, 0, 1.35): slab(m, at(top, f, x, .26), f, .36, .28, .5, PALE)
    r = turned(0)                                                                      # heart: his sigil stands behind him, turns up out of the ground and holds the ring together
    g = ease((t - 12) / 9) * (1 - ease((t - 48) / 7))
    if g > .03: c = (0, 1.2 + 2.6 * g, -2.4); sword_sigil(m, c, r, 1.15 * g, -t * .04, GOLD, HOT, 10, 4); m.glow(c, 1.3 * g, RUNE, .8 * g)
    for k in range(8):                                                               # rubble: thrown up when a wall lands, again when it falls
        a, q = tau * k / 8 + .2, (t - 11 - k % 5) / 9; p = (t - 50 - k % 4) / 10; z = q if q < 1 else p
        if 0 < z < 1: rr = R - .9 - 1.6 * z; m.cube((sin(a) * rr, .1 + 4.6 * z * (1 - z) * (1 + k % 3 * .3), cos(a) * rr), .17 * (1 - .5 * z), (DARK, STONE, PALE)[k % 3])
