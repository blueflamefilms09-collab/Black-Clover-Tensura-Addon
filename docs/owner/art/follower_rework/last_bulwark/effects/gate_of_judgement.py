"""Gate of Judgement (Unbroken Gate, guard, 3 blocks): a gatehouse stands up, two leaves slam shut, the portcullis drops, oak bar, lock and his gold key"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwark_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW, PITCH = 46, (5, 25, 38), 6.6, (0, 1.35, 1.), -27, 14
Z = 1.9

def pose(t): k = ease(t / 5) * (1 - ease((t - 34) / 8)); return {"arm_r": [18 + 36 * k, 0, 30 * k], "arm_l": [80 * k, 6, 0], "leg_l": [20 * k, 0, 0], "leg_r": [-14 * k, 0, 0]}

def effect(m, t):
    f = turned(0); br, low = clamp((t - 31) / 13), ease((t - 20) / 5); fall = br ** 2; gone = clamp((br - .72) / .28)      # after tick 20 the planks sink to chest height; only the see-through portcullis stays tall
    up = back(t / 6); y0 = -(1 - up) * 3
    for s in (-1, 1): tower(m, (s * 1.78, 0, Z), 0, .36, .42, 2.55, up, clamp((t - 32) / 12), 1)
    if br < 1:                                                                       # the lintel: two beams of stone with a slot between them that carries the portcullis, two arch stones under it. Each half falls with its tower
        for s in (-1, 1) if br > 0 else (0,):                                          # one piece until it breaks
            g = turned(0, .9 * fall, -s * .7 * fall); c = (s * (.72 + .35 * fall), 2.42 * (1 - fall) + .2 * fall + y0 - .9 * gone, Z + .7 * fall)
            for z in (-.22, .22): slab(m, at(c, g, 0, 0, z), g, .72 if s else 1.44, .2, .12, (STONE, STONE2)[z > 0])
        for s in (-1, 1):
            g = turned(0, .9 * fall, -s * .7 * fall); c = (s * (.72 + .35 * fall), 2.42 * (1 - fall) + .2 * fall + y0 - .9 * gone, Z + .7 * fall)
            slab(m, at(c, turned(0, .9 * fall, s * .75 - s * .7 * fall), s * .28, -.36), turned(0, .9 * fall, s * .75 - s * .7 * fall), .3, .1, .3, PALE)
    q = clamp((t - 3) / 5) ** 2                                                          # the leaves: crimson planks on gold straps, hinge on the tower, meet flush in the middle at tick 8
    if t > 2 and br < 1:
        for s in (-1, 1):
            o = 1.5 * (1 - q); r = (cos(o), 0, s * sin(o)); n = (-r[2], 0, r[0]); lean = 1.35 * fall; u = tuple(n[i] * sin(lean) + (cos(lean) if i == 1 else 0) for i in range(3)); w = tuple(n[i] * cos(lean) - (sin(lean) if i == 1 else 0) for i in range(3)); e = (r, u, w); h = .98
            c = (s * 1.4, min(1, t / 6) * 2 * h - h - .78 * low * (1 - fall) - .85 * fall - .3 * gone, Z - .36 + .9 * fall)                       # c = the middle of the hinge
            for k, x in enumerate((.35, 1.05)): slab(m, at(c, e, -s * x, 0), e, .35, h, .06, (BLOOD, RED)[k])
            for y in ((.62,) if t > 17 else (-.36, .62)): slab(m, at(c, e, -s * .7, y), e, .69, .07, .1, GOLD)
    d = clamp((t - 9) / 4) ** 2; y = 1.75 * (1 - d) + y0                                  # the portcullis hangs in the slot from the start, drops at tick 9 to 13; at the end it falls forward and snaps: every bar goes its own way
    if t > 1 and br < 1:
        for k in range(4):
            x = (k - 1.5) * .68; a = 1.45 * fall * (1 + .08 * k); g = turned((k - 1.5) * .35 * fall, a, .2 * fall * (k % 2 - .5)); p = (x * (1 + .3 * fall), y + .08 * fall - .5 * gone, Z + .3 * fall)
            slab(m, at(p, g, 0, 1.2), g, .055, 1.02, .055, IRON)
            if br <= 0: m.gem(at(p, g, 0, .1), tuple(-v for v in g[1]), .1, .5, STONE)
        for k, yy in enumerate((.97, 1.7)):
            for s in ((0,) if br <= 0 else (-1, 1)): g = turned(s * .5 * fall, 1.4 * fall, s * .3 * fall); slab(m, (s * .62 * (1 + .4 * fall), (yy + y) * (1 - fall) + .12 * fall - .5 * gone, Z + yy * fall), g, 1.24 if s == 0 else .6, .05, .07, IRON)
    b = clamp((t - 13) / 3) ** 2; yb = .62 + 1.5 * (1 - b)                                # the bolt: an oak bar drops into sockets in both towers, the lock snaps on, the gold key goes in and turns
    if t > 13 and br < 1:
        for s in ((0,) if br <= 0 else (-1, 1)): g = turned(s * .4 * fall, .5 * fall, s * .9 * fall); slab(m, (s * .7 * (1 + .4 * fall), yb * (1 - fall) + .1 * fall - .4 * gone, Z + .2 + 1.3 * fall), g, 1.4 if s == 0 else .68, .1, .09, OAK)
    if t > 15 and br < 1:                                                            # the lock, and the key of the gate standing in it: bow, shank, two teeth. It comes down and turns once round
        k = ease((t - 15) / 3); c = (0, .62 * (1 - fall) + .15 * fall - .5 * gone, Z + .36 + 1.5 * fall); slab(m, c, turned(0, 1.2 * fall), .24 * k, .24 * k, .1, OLD)
        if t > 17: g = turned(pi * ease((t - 19) / 5), 1.45 * fall, .5 * fall); p = at(c, g, 0, .15 + .8 * (1 - ease((t - 17) / 2))); slab(m, at(p, g, 0, .38), g, .045, .36, .045, GOLD); m.ring(at(p, g, 0, .93), g[2], .2, .055, GOLD, 6); slab(m, at(p, g, .13, .3), g, .11, .045, .045, GOLD)
        if br <= 0: m.glow(c, .5 * k, RUNE, .5 + .5 * ease((t - 20) / 2) * (1 - ease((t - 24) / 6)))
    for k in range(5):                                                               # chips: first off the slam, then off the break
        q = (t - 8) / 5 if t < 20 else (t - 33 - k % 3) / 9; a = k * 2.4
        if 0 < q < 1 and (t > 20 or k < 3) and (t < 20 or k < 3): m.cube((cos(a) * (.4 + 1.5 * q), .3 + (k % 3) * .4 * (1 - q) + 2.4 * q * (1 - q) - .3 * q, Z + .5 + sin(a) * .4 * q + .7 * q), .08 * (1 - .4 * q), (PALE, GOLD, EARTH)[k % 3])
