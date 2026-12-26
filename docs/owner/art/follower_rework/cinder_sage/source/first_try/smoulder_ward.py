"""Cinder Sage, defence: Smoulder Ward. A ring of hearthstones, charred plates that guard him, a golden heart, then the stones shove outward"""
from math import sin, cos, pi, tau
DURATION, MOMENTS, SIZE, CENTER, YAW = 56, (7, 26, 47), 8.6, (0, 1.35, 0), -28
AREA = 3.5
HOT, GOLD, FIRE, RUST = 0xFFFFF1C0, 0xFFFFB23E, 0xFFFF7A2A, 0xFFC2431A; STONE, ASH, CHAR, HEART = 0xFF5A4E5C, 0xFF7C6F7A, 0xFF342A36, 0xFFFFC83C
clamp = lambda x: min(1., max(0., x)); ease = lambda x: 1 - (1 - clamp(x)) ** 3; back = lambda x: 1 + 2.2 * (clamp(x) - 1) ** 3 + 1.2 * (clamp(x) - 1) ** 2

def pose(t): k, b = ease(t / 8), ease((t - 40) / 5); return {"arm_r": [40 + 22 * k - 30 * b, 6 + 12 * k, 0], "arm_l": [22 + 40 * k + 20 * b, 14 + 24 * k, 0]}

def effect(m, t):
    b = ease((t - 40) / 14); q = max(0, t - 40); live = 1 - clamp((t - 46) / 10)
    # hearthstones: drawn round him one after the other, uneven like a real fire ring; they are what shoves
    for i in range(12):
        a = i * tau / 12 + pi / 2; s = back((t - i * .7) / 6)
        if t < i * .7: continue
        h, w, z = (.34, .46, .28, .4)[i % 4] * s, (.52, .44, .56)[i % 3], .3 * (1 - .4 * clamp((t - 48) / 8)); r = AREA - .35 + 1.5 * b; y = h * .9 + max(0, .16 * q - .017 * q * q); tip = min(.5, .07 * q) + .08 * sin(i * 3); x, d = (-sin(a), 0, cos(a)), (cos(a), 0, sin(a)); c = (cos(a) * r, y, sin(a) * r)
        up = (d[0] * sin(tip), cos(tip), d[2] * sin(tip)); out = (d[0] * cos(tip), -sin(tip), d[2] * cos(tip)); m.box(c, [v * w for v in x], [v * h for v in up], [v * z for v in out], (STONE, ASH, STONE)[i % 3])
        m.box([c[n] + up[n] * h for n in range(3)], [v * w * .6 for v in x], [v * .05 for v in up], [v * z * .55 for v in out], (FIRE, GOLD)[i & 1], lit=False)        # its glowing hollow
    # low flames in every second gap, licking inward at their own beat
    for i in range(6):
        a = (i + .25) * tau / 6 + pi / 2; f = ease((t - 6 - i) / 6) * (1 - b) * (.8 + .3 * sin(t * .8 + i * 2.1))
        if f > .05: m.gem((cos(a) * (AREA - .5), .3 * f, sin(a) * (AREA - .5)), (-cos(a) * .3, 1, -sin(a) * .3), .24 * f, 1.6 * f, (FIRE, RUST)[i & 1], a + t * .1); m.gem((cos(a) * (AREA - .55), .2 * f, sin(a) * (AREA - .55)), (0, 1, 0), .13 * f, .95 * f, HOT, a, lit=False)
    # charred plates at breast height, turning the other way: the cushion. On the break they split in two and fly
    for i in range(6):
        a = -i * tau / 6 - t * .055; k = ease((t - 9 - i * .6) / 7)
        if k <= .02 or live <= .05: continue
        r = 1.05 + .3 * k + 1.7 * b; y = 1.15 + .14 * sin(t * .16 + i * 1.9); d, x = (cos(a), 0, sin(a)), (-sin(a), 0, cos(a)); up = (d[0] * -.22, .975, d[2] * -.22); z = k * live
        for s in ((0,) if b <= 0 else (-1, 1)):
            c = [d[n] * r + x[n] * s * (.15 + .5 * b) + (0, y + s * .3 * b, 0)[n] for n in range(3)]; w = .3 if s == 0 else .14; m.box(c, [v * w * z for v in x], [v * .46 * z for v in up], [v * .06 * z for v in d], CHAR)
            m.box([c[n] - up[n] * .46 * z for n in range(3)], [v * w * z for v in x], [v * .05 for v in up], [v * .075 for v in d], FIRE, lit=False)
    # the golden heart: absorption, over whoever is helped
    k = back((t - 14) / 7) * live
    if t > 14 and k > .05:
        c = (0, 3.0 + .08 * sin(t * .2) + .5 * b, 0); a = .75 * sin(t * .13); x, z = (cos(a), 0, sin(a)), (-sin(a) * .13 * k, 0, cos(a) * .13 * k)
        for dx, dy, w, h in ((-.17, .16, .13, .1), (.17, .16, .13, .1), (0, 0, .3, .1), (0, -.17, .19, .09), (0, -.31, .08, .07)): m.box((c[0] + x[0] * dx * k, c[1] + dy * k, c[2] + x[2] * dx * k), [v * w * k for v in x], (0, h * k, 0), z, HEART if dy > -.1 else GOLD)
        m.glow(c, .55 * k, 0xFFFFB040, .7)
    # embers: drawn in along the ground while he draws the ring, then climbing
    for i in range(12):
        a = i * 2.4 + t * .04; g = (t * .05 + i * .29) % 1; r = AREA * (1.25 - .4 * ease(t / 10)) - 1.2 * g + 1.5 * b; z = .055 * (1 - g) * live + .01
        if live > .1: m.cube((cos(a) * r, .2 + 1.9 * g, sin(a) * r), z, (GOLD, HOT)[i & 1], lit=False)
