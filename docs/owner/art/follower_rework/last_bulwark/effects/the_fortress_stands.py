"""The Fortress Stands (Unbroken Gate, domain, 12 blocks): his lost fortress stands up round him, stone by stone"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwark_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW, PITCH = 64, (12, 25, 55), 27, (0, 1.2, 0), -20, 27

def pose(t): k = ease(t / 8) * (1 - ease((t - 50) / 10)); return {"arm_r": [18 + 36 * k, 0, 30 * k], "arm_l": [70 * k, 14, 0], "leg_l": [26 * k, 0, 0], "leg_r": [-20 * k, 0, 0]}

def effect(m, t):
    fall = lambda k: clamp((t - 48 - (k * 5 % 7) * .6) / 11)
    for k in range(8):                                                               # four gate towers and four long curtain walls between them, back to front. Outer face = the true 12 blocks
        a = tau * (k + .5) / 8; late = min(k, 7 - k) * 1.8; up, d, seam = back((t - 8 - late) / 9), fall(k), clamp((t - 1 - late) / 4); f = turned(a); R = 11 if k % 2 else 10.5; foot = (sin(a) * R, 0, cos(a) * R)
        if seam > 0 and t < 9 + late: m.box(add(foot, (0, .05, 0)), tuple(q * 4 * seam for q in f[0]), (0, .05, 0), (sin(a) * .12, 0, cos(a) * .12), RUNE, lit=False)       # the ground plan is drawn first
        if k % 2: tower(m, foot, a, 1.05, .85, 4.4, up, d)
        elif up > .03 and d < 1:                                                      # a wall: flared foot, a dark joint, an upper course set off sideways, merlons. It sinks to chest height after tick 26: nobody's sight stays blocked
            low = .62 * ease((t - 26) / 6); slab(m, (foot[0], .02 - .3 * d, foot[2]), f, 5.1, .12, .95, EARTH)
            stack(m, (foot[0], 0, foot[2]), a, up - low / 3 if d <= 0 else 1 - .62 / 3, d, [(4.7, .95, .62, STONE2, 0, 0, True), (4.4, .1, .45, JOINT, 0, 0, True), (4.5, .85, .5, STONE, .15, 0, True)] + [(.55, -.5, .52, PALE, x, 0, True) for x in (-3.5, -1.2, 1.2, 3.5)])
    g, d = back((t - 12) / 9), clamp((t - 50) / 11); z = -4.6                            # heart: the keep stands behind him, a lit window, his crimson banner with the gold lily hung down its front
    tower(m, (0, 0, z), 0, 1.7, 1.2, 5.2, g, d, 1, False)
    if g > .5 and d < .9:
        y = 5.2 * g * .985 - 5.2; f = turned(0, .5 * d); o = (0, y - 2.6 * d * d, z + 1.6 + 2.2 * d); s = .05 * sin(t * .18)
        slab(m, at(o, f, 0, 4.15), f, .95, .07, .1, GOLD); slab(m, at(o, f, 0, 3.2), f, .8, .9, .05, RED); slab(m, at(o, f, .42, 2.05, s), f, .36, .28, .05, BLOOD); slab(m, at(o, f, -.42, 1.95, -s), f, .36, .38, .05, RED)
        slab(m, at(o, f, 0, 3.35, .08), f, .09, .55, .03, GOLD); slab(m, at(o, f, 0, 3.1, .1), f, .46, .08, .03, GOLD)
        for x in (-.36, .36): slab(m, at(o, f, x, 3.42, .08), f, .08, .26, .03, GOLD)
        if d <= 0: m.glow((0, y + 4.2, z + 1.5), .9 * clamp(g), RUNE, .5)
    for k in range(5):                                                               # rubble: thrown up when a wall lands, again when it falls
        a, q = tau * k / 5 + .2, (t - 13 - k % 4) / 9; p = (t - 51 - k % 4) / 9; e = q if q < 1 else p
        if 0 < e < 1: rr = 9.4 - 1.6 * e; m.cube((sin(a) * rr, 4.6 * e * (1 - e) * (1 + k % 3 * .3) - .1, cos(a) * rr), .22 * (1 - .4 * e), (EARTH, STONE, PALE)[k % 3])
