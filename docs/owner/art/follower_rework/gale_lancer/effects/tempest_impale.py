"""TEMPEST IMPALE: he hurls Zephyr's Sigh into the eye of a storm; it comes back seven blocks tall and nails the spot (throw, impale, feathers)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wind import *
DURATION, MOMENTS = 46, (9, 21, 37)
SIZE, CENTER, YAW, PITCH = [13, 13, 11.5], [(0, 4.5, 4.1), (0, 4.2, 4.1), (0, 3.4, 4.0)], 60, [6, 12, 10]
C = V(0, 0, 5.2); R = 4.5                                                   # the spot; R = the real hit radius of the kit row
FREE, LAND, SPLIT, K = 5, 17, 31, .058

def pose(t):
    draw, thr, down, up = ease(t / 3), ease((t - 3) / 3), ease((t - LAND + 2) / 3), ease((t - 38) / 6)     # draw back, throw upwards, brace when it lands, take the spear back
    return {"arm_r": [(22 - 45 * draw + 183 * thr - 95 * down) * (1 - up) + 22 * up, 10 * thr * (1 - up), 0], "arm_l": [(50 * draw - 85 * thr + 75 * down) * (1 - up), 16, 0], "leg_l": [30 * thr * (1 - up), 0, 0], "leg_r": [-24 * thr * (1 - up), 0, 0],
            "wrist": 100, "empty": FREE <= t < 42, "root": (-.07 * (thr + down) * (1 - up) / 2, 0, (-14 * draw + 6 * thr + 22 * down) * (1 - up), 0)}

def effect(m, t):
    grow, hit, gone = ease((t - 1) / 7), ease((t - LAND) / 5), ease((t - SPLIT) / 13); live = 1 - gone; eye = C + V(0, 7.4 + .8 * gone, 0); lean = V(-.10, 1, -.26)
    # 1 the hit area: twelve bent leaves stand on the real radius; the blow presses them flat, points outwards
    for i in range(12):
        a = tau * i / 12 + min(t, LAND) * .045; o = V(cos(a), 0, sin(a)); tang = V(-sin(a), 0, cos(a)); L = (.95 + .2 * (i & 1)) * grow * (1 - rush((t - SPLIT + 3) / 5))
        if L > .1: frond(m, C + o * (R - .1) + V(0, .06, 0), V(0, 1, 0) * (1 - .93 * hit) + o * (.15 + .9 * hit) + tang * .2, L, o * (1 - hit) + V(0, 1, 0) * hit - o * .01, (LEAF, LEAF2)[i & 1], HOT, .24, .3 * (1 - hit))
    # 2 his own spear on its way up, real size
    if FREE <= t < 12: h = (t - FREE) / 6; p = V(-.35, 2.2, .4) * (1 - h) + (eye - V(0, .4, 0)) * h + V(0, 1.6 * sin(pi * h), 0); d = V(0, 1.3 - .5 * h, .75); sigh(m, p + unit(d) * 1.6, d, (1, 0, 0), .025, 1.)
    # 3 the eye: a tilted funnel of cloud, three walls of wind that stand upright and narrow downwards, each at its own speed
    if t < SPLIT:
        e = grow * (1 - rush((t - SPLIT + 7) / 7)); X = unit(np.cross(lean, V(0, 0, 1))); U = unit(lean); Z = np.cross(X, U)
        for j, (r, y, h, sp, c) in enumerate(((2.9, .75, .46, .10, PALE), (2.05, .0, .40, -.15, MINT), (1.25, -.7, .34, .22, JADE))):
            n = 2
            for i in range(n):
                b = t * sp + tau * i / n; rr = r * (.4 + .6 * e); O = lambda s: X * cos(b + s) + Z * sin(b + s)
                stream(m, lambda s: eye + O(s) * rr * (1 + .10 * s) + U * (y + .28 * s * .5), 0, tau * .74, (7, 6, 5)[j], h * e + .001, .16 * e + .001, c, lambda s: O(s) - U * .55)
    # 4 Zephyr's Sigh again, out of the eye, grown to a storm lance. It ends with its blade a block deep in the ground
    fall = rush((t - 11) / (LAND - 11)); s = ease((t - 6) / 6) * (1 - rush((t - SPLIT) / 6))
    if t >= 7 and s > .04: turn = .5; foot = C + V(0, (5.2 - 5.9 * fall) + 1.0 * (1 - s) * (t > SPLIT), 0); sigh(m, foot, (0, -1, 0), (cos(turn), 0, sin(turn)), K * (.45 + .55 * s if t < SPLIT else s), 1.9, apart=.8 * gone, shaft=t > 12)
    # 5 the ground gives: slabs of turf tilt up round the blade, cracks run outwards
    if t >= LAND:
        e = hit * (1 - rush((t - SPLIT) / 13))
        for i in range(6):
            a = tau * i / 6 + .3 + .22 * sin(i * 5); o = V(cos(a), 0, sin(a)); g = V(-sin(a), 0, cos(a)); r = .95 + .22 * ((i * 2) % 3); z = (.2, .33, .25)[i % 3] * e; n = unit(V(0, 1, 0) - o * (.95 - .3 * (i % 2)) + g * .25 * sin(i * 3)); q = np.cross(g, n)
            if z > .03: c = C + o * r + V(0, .14 * e, 0); m.box(c, g * z, n * z * .62, q * z, EARTH); m.box(c + n * z * .72, g * z * 1.02, n * z * .13, q * z * 1.02, GRASS)
            L = (1.5 + .7 * (i % 3)) * e; b = a + .5; w = V(cos(b), 0, sin(b)); g = V(-sin(b), 0, cos(b))
            if L > .1: plate(m, [C + w * .5 + g * .13 + V(0, .03, 0), C + w * .5 - g * .13 + V(0, .03, 0), C + w * L + g * .16 + V(0, .03, 0), C + w * L + g * .16 + V(0, .03, 0)], EARTH_D)
    # 6 the wind that came down with it: two streams wind down the shaft and out over the ground
    if LAND - 3 < t < SPLIT:
        for i in range(2):
            q = pi * i - t * .3; th = (1 - rush((t - SPLIT + 5) / 5)); stream(m, lambda s: C + V(cos(q + s * 5) * (2.6 * (1 - s) ** 2 + .55), .35 + 4.8 * s, sin(q + s * 5) * (2.6 * (1 - s) ** 2 + .55)), 0, 1, 9, .17 * th + .001, .08 * th + .001, (HOT, PALE)[i], lambda s: V(cos(q + s * 5), .4, sin(q + s * 5)), lit=i > 0)
    # 7 the end is his alone: the lance becomes white quilled feathers that rise and rock (the kit lifts the foes)
    if gone > 0:
        for i in range(15):
            a = i * 2.4 + t * .04; u = (t - SPLIT) / 15; h = (i % 5) / 5; r = .3 + (1.0 + 1.5 * ((i * 7) % 5) / 4) * ease(u * 1.3); rock = .55 * sin(t * .35 + i); L = (.95 + .25 * (i % 3)) * (1 - rush(u)) * ease(u * 4 - .15 * (i % 4))
            if L > .05: frond(m, C + V(cos(a) * r, .5 + 4.2 * h + 2.2 * u, sin(a) * r), V(cos(a + 1.2) * .8, .75 + rock, sin(a + 1.2) * .8), L, V(cos(a), .5, sin(a)), FEATHER, DEEP, .17, .3, segs=3 if i % 3 == 0 else 2, bright=True)
    if t < SPLIT + 10: m.glow(C + V(0, 5.6 - 4.9 * fall, 0), .8 * grow, 0xFF6CF0A4, live)
