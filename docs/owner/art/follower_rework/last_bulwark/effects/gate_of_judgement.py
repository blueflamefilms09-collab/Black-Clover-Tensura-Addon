"""Gate of Judgement (Unbroken Gate, guard, 3 blocks): two leaves slam shut in front of him, the portcullis drops, the sword bolts it"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwark_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 44, (4, 16, 36), 7.4, (0, 1.6, .9), -38
Z = 1.9

def pose(t): k = ease(t / 5) * (1 - ease((t - 32) / 8)); return {"arm_r": [18 + 36 * k, 0, 30 * k], "arm_l": [80 * k, 6, 0], "leg_l": [20 * k, 0, 0], "leg_r": [-14 * k, 0, 0]}

def effect(m, t):
    f = turned(0); br, low = ease((t - 30) / 12), ease((t - 19) / 5)                    # the planks sink to chest height after tick 19; only the see-through portcullis stays tall
    for s in (-1, 1):                                                                # frame: two short gate towers come up out of the ground
        up = back(t / 6) * (1 - drop((t - 32) / 10)); g = turned(0, .25 * br, -s * .5 * br); c = (s * 1.75, 0, Z)
        if up > .03:
            slab(m, add(c, g[1], 1.25 * up), g, .34, 1.25 * up, .36, STONE); slab(m, add(c, g[1], 2.55 * up), g, .43, .1, .45, GOLD); slab(m, at(c, g, 0, 1.45 * up, .38), g, .05, .42 * up, .03, RUNE, lit=False)
            for x in (-.25, .25): slab(m, at(c, g, x, 2.8 * up), g, .14, .16, .4, PALE)
        q = clamp((t - 3) / 5) ** 2; o = 1.75 * (1 - q) ; ang = s * o                       # body: a gate leaf of crimson planks swings shut on its hinge (tick 8) and breaks into its planks
        if t > 2 and br < .96:
            for k in range(3):
                x = 1.35 - .44 * k; dr = br * (1 + k * .5); hinge = (s * 1.4, 0, Z); d = (-s * cos(ang), 0, -sin(abs(ang)) ); p = (hinge[0] + d[0] * (1.4 - x + .2), 1.12 - .46 * low - .55 * dr * br, hinge[2] + d[2] * (1.4 - x + .2) + .8 * dr)
                r = (cos(ang), 0, s * sin(abs(ang))); n = (-r[2], 0, r[0]); h = 1.02 * min(1, t / 6) * (1 - .45 * low) * (1 - .55 * br); lean = 1.2 * br * (1 + .3 * k); u = (n[0] * sin(lean), cos(lean), n[2] * sin(lean)); w = (n[0] * cos(lean), -sin(lean), n[2] * cos(lean)); slab(m, p, (r, u, w), .2, h, .06, (RED, BLOOD)[k & 1])
            if br <= 0:
                for y in (.55 - .2 * low, 1.65 - .7 * low): slab(m, (hinge[0] + -s * cos(ang) * .68, y, Z - sin(abs(ang)) * .68), ((cos(ang), 0, s * sin(abs(ang))), (0, 1, 0), (-s * sin(abs(ang)), 0, cos(ang))), .66, .07, .1, GOLD)
    d = clamp((t - 8) / 4) ** 2; y = 2.6 * (1 - d) * (t < 13)                          # second layer: the portcullis drops in front, five iron teeth; it lifts away at the end
    if t > 6 and br < .9:
        rise = 1.6 * br
        for k in range(5): x = (k - 2) * .56; m.bar((x, .35 + y + rise, Z + .3), (x, 2.2 + y + rise, Z + .3), .045, JOINT); m.gem((x, .2 + y + rise, Z + .3), (0, -1, 0), .085, .42, STONE)
        for yy in (.85, 1.6): m.bar((-1.35, yy + y + rise, Z + .3), (1.35, yy + y + rise, Z + .3), .045, JOINT)
    b = back((t - 12) / 5) * (1 - ease((t - 29) / 5))                                  # heart: the sign of his gate comes out of the leaves and bolts them, its rays turn the other way
    if t > 12 and b > .04: c = (0, 1.5, Z + .5); sword_sigil(m, c, f, .55 * b, t * .07, GOLD, HOT, 11, 4, 1.5); m.glow(c, .62 * b, RUNE, b)
    for k in range(5):                                                               # chips: first off the slam, then off the break
        q = (t - 8) / 4.5 if t < 20 else (t - 31 - k % 3) / 10; a = k * 2.4
        if 0 < q < 1: m.cube((cos(a) * (.4 + 1.5 * q), .4 + (k % 4) * .5 + 1.5 * q * (1 - q) - q * .4 * (k % 4), Z + .3 + sin(a) * .5 * q + .7 * q), .07 * (1 - .5 * q), (PALE, GOLD, RUNE)[k % 3], lit=k % 3 != 2)
