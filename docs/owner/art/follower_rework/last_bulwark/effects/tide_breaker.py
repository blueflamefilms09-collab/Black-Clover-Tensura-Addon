"""Tide-Breaker (Siege Warden, strongest strike, 8 blocks): the blows he held back stick in a bulwark of nine shields; it bursts and carries them home"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwark_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW, PITCH = 42, (10, 18, 28), 16.5, (0, 1.0, 0), -32, 25
N = 9; WHITE = 0xFFD9DEE4

def pose(t): k = ease(t / 7); q = ease((t - 12) / 3); return {"arm_r": [18 + 36 * k + 22 * q, 0, 30 * (k - q * .6)], "arm_l": [-20 * k + 70 * q, 10, 0], "leg_l": [24 * k, 0, 0], "leg_r": [-22 * k, 0, 0]}

def arm(m, k, tip, d, side):
    """one caught weapon, its point at tip, flying along d; side = level, across it. Spear, great sword, ballista bolt"""
    kind = k % 3; p = lambda s: add(tip, d, -s); u = tuple(d[(i + 1) % 3] * side[(i + 2) % 3] - d[(i + 2) % 3] * side[(i + 1) % 3] for i in range(3))
    if kind == 0: m.gem(p(.5), d, .21, 1., WHITE); m.bar(p(3.), p(.8), .075, OLD); slab(m, p(1.1), (side, d, u), .16, .14, .13, RED)                                          # a spear with a crimson knot
    elif kind == 1: m.gem(p(.4), d, .24, .8, WHITE); slab(m, p(1.35), (side, d, u), .2, .85, .06, WHITE); slab(m, p(2.25), (side, d, u), .5, .09, .1, GOLD); m.bar(p(2.8), p(2.3), .075, BLOOD)      # a great sword
    else: m.gem(p(.35), d, .17, .7, WHITE); m.bar(p(2.5), p(.5), .085, OAK); slab(m, p(2.2), (side, d, u), .3, .3, .03, RED); slab(m, p(2.2), (u, d, side), .3, .3, .03, BLOOD)                      # a bolt, red fletching

def effect(m, t):
    pull, turn, fly = ease(t / 8), ease((t - 11) / 3), clamp((t - 14) / 8); burst = 1 - (1 - clamp((t - 14) / 10)) ** 2
    for k in range(N):
        a = tau * k / N + .12; o, side = (sin(a), 0, cos(a)), (cos(a), 0, -sin(a)); h = (.95, .6, 1.15)[k % 3]
        # layer 1: the bulwark, nine of his gate shields shoulder to shoulder, points in the ground: stone in gold, battlement top, a boss. At tick 14 they are thrown outwards, land flat and sink
        up = back((t - .4 * (k % 3)) / 6); q = burst
        if up > .03 and t < 26:
            lean = .12 + 1.35 * q; f = turned(a, lean); r = 1.75 + (3.4 + .5 * (k % 3)) * q; sink = clamp((t - 21) / 5); c = (o[0] * r, .6 * up * (1 - q) + 2.6 * q * (1 - q) + .1 * q - .4 * sink, o[2] * r)
            slab(m, c, f, .61, .62, .1, GOLD); slab(m, at(c, f, 0, .02, .05), f, .5, .5, .1, (STONE, STONE2)[k & 1])
            if q <= 0:
                slab(m, at(c, f, 0, .05, .17), f, .15, .15, .07, GOLD if t < 9 else RUNE, t < 9); slab(m, (o[0] * 1.72, .02, o[2] * 1.72), turned(a), .64, .1, .3, EARTH)
                for x in (-.42, .42): slab(m, at(c, f, x, .74), f, .17, .13, .1, PALE)
        # layer 2: the caught weapons. They come in point first, stop dead in the shields, turn round, fly to the true 8 blocks and stand in the ground
        end = 7.8 - (k * 5 % 4) * .3; out = clamp((t - 31 - k % 4) / 7)
        if fly <= 0: th = pi * (1 - turn); d = (o[0] * cos(th), .9 * sin(th), o[2] * cos(th)); r = 2. + 3.6 * (1 - pull) + 2.4 * turn; tip = (o[0] * r, h + .05 * sin(t * 1.9 + k) * (t > 8), o[2] * r)
        else:
            z = 1 - (1 - fly) ** 1.6; dip = .1 + 1.05 * z; d = (o[0] * cos(dip), -sin(dip), o[2] * cos(dip)); r = 4.4 + (end - 4.4) * z; tip = (o[0] * r, h * (1 - z) + 1.6 * z * (1 - z) - .45 * z, o[2] * r)
            if out > 0: d = (d[0] * (1 - out) + side[0] * out * .9, d[1] * (1 - .8 * out), d[2] * (1 - out) + side[2] * out * .9); s = sqrt(sum(v * v for v in d)); d = tuple(v / s for v in d); tip = add(tip, (0, .5 - 1.3 * out, 0), out)                    # layer 4: the ground lets go, they topple and are swallowed
        if t > 1 and out < 1:
            arm(m, k, tip, d, side)
            if fly >= 1 and out <= 0: slab(m, (o[0] * end, .02, o[2] * end), turned(a, .3, .2), .4, .13, .34, EARTH)
        if 0 < fly < .45: m.gem(add(tip, d, -3.4), tuple(-v for v in d), .12, 2.4 * (1 - fly), RUNE, lit=False)                                                                    # the way they go, in light
    # layer 3: the broken wave. Paving, stone beside stone, is thrust up out of the ground with its earth, tips outwards and goes down again as the blows pass; no two at the same moment
    for j, (rr, n) in enumerate(((3., 7), (4.9, 8), (6.8, 9))):
        for k in range(n):
            q = (t - 14.2 - j * 3.4 - .9 * (k * 5 % 4)) / 7
            if 0 < q < 1:
                a = tau * (k + .5 * (j & 1)) / n; up = sin(pi * clamp(q * 1.05)); f = turned(a, -.1 + 1.1 * q, .13 * (k % 3 - 1)); w = pi * rr / n * .9; y = (.42 + .2 * (k * 5 % 3)) * up - .32
                slab(m, (sin(a) * rr, y, cos(a) * rr), f, w, .52, .2, (STONE, STONE2, PALE)[k % 3]); slab(m, (sin(a) * (rr - .2), .05 - .3 * drop((q - .6) / .4), cos(a) * (rr - .2)), turned(a, .1), w * 1.05, .14, .6, EARTH)
