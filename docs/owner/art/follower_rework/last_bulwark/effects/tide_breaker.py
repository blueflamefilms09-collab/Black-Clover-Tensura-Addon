"""Tide-Breaker (Siege Warden, strongest strike, 8 blocks): every blow he held back hangs in the air, turns round and goes home"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwark_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 38, (9, 17, 27), 15.5, (0, 1.6, 0), -32
N = 14; WHITE = 0xFFD9DEE4

def pose(t): k = ease(t / 7); q = ease((t - 12) / 3); return {"arm_r": [18 + 36 * k + 22 * q, 0, 30 * (k - q * .6)], "arm_l": [-20 * k + 70 * q, 10, 0], "leg_l": [24 * k, 0, 0], "leg_r": [-22 * k, 0, 0]}

def arm(m, k, c, d, s, burn):
    """one caught weapon, point along d: spear, sword stub or arrow"""
    kind = k % 3; e = add(c, d, -s)
    if kind == 0: m.bar(e, c, .045, OLD); m.gem(add(c, d, .3), d, .13, .85, WHITE)                                         # a spear
    elif kind == 1: m.bar(add(c, d, -.5 * s), add(c, d, .55 * s), .085, STONE); m.gem(add(c, d, .75 * s), d, .12, .6, WHITE); m.gem(add(c, d, -.75 * s), d, .1, .5, GOLD)   # a sword without its lord
    else: m.bar(e, c, .035, BLOOD); m.gem(add(c, d, .18), d, .1, .45, WHITE); m.gem(e, d, .13, .4, RED)                    # an arrow, red fletching
    if burn: m.gem(add(c, d, -s * 1.5), tuple(-q for q in d), .09, 1.7 * burn, RUNE, lit=False)                             # the way it goes, in light

def effect(m, t):
    pull, turn, fly = ease(t / 8), ease((t - 9) / 4), clamp((t - 13) / 9)
    for k in range(N):                                                               # layer 1: the caught weapons. They come in point first, stop, turn round, and fly out to the true 8 blocks
        a = tau * k / N + .22; h = (.55, 1.5, 2.35)[k * 2 % 3]; end = 7.6 - (k * 5 % 4) * .35; r = 4.6 - 2.5 * pull + .06 * sin(t * 1.7 + k) * (t < 12) if fly <= 0 else 2.1 + (end - 2.1) * (1 - (1 - fly) ** 2); y = h if fly <= 0 else h * (1 - fly ** 2) + .25 * fly
        o = (sin(a), 0, cos(a)); th = pi * (1 - turn); d = (o[0] * cos(th), sin(th) * .9, o[2] * cos(th)); out = ease((t - 24 - k % 4) / 9)
        if fly > 0: d = (o[0] * .96, -.28 * fly, o[2] * .96)
        if out <= 0: arm(m, k, (o[0] * r, y, o[2] * r), d, .95 * max(.05, pull), clamp(fly * 4) * (1 - clamp((fly - .5) * 2.4)))
        elif out < .97:                                                               # layer 4: it snaps in two where it lands
            p = (o[0] * r, .25 + 1.3 * out * (1 - out), o[2] * r); s = .8 * (1 - out * .75); m.gem(add(p, o, .7 * out), (o[0], 1.2 - out, o[2]), .16 * (1 - .4 * out), s + .25, (GOLD, WHITE, RED)[k % 3], out * 4); m.bar(p, add(p, (o[2], .7 - out, -o[0]), s), .07, (OLD, STONE, BLOOD)[k % 3])
    for k in range(12):                                                              # layer 2: the wave itself, twelve wedges of paving that jump one after another as the blows pass
        for j, rr in enumerate((2.6, 4.7, 6.8)):
            q = (t - 13 - j * 3.2 - (k % 3) * .4) / 8
            if (k + j) % 2 or not 0 < q < 1: continue
            a = tau * (k + .5) / 12; f = turned(a, .5 * sin(pi * q)); slab(m, (sin(a) * rr, .05 + .5 * sin(pi * q), cos(a) * rr), f, .42 + .2 * j, .12, .42, (DARK, STONE)[j & 1])
    b = clamp(t / 9) * (1 - ease((t - 15) / 8)); c = (0, 1.25, 0)                       # layer 3: the seal that holds them: a rune ring round him, the other way, that breaks at tick 13
    if b > .04 and t < 14: m.ring(c, (sin(t * .12) * .2, 1, cos(t * .12) * .2), 1.75 - .25 * b, .05, GOLD, 16); m.glow((-.35, 1.25, .75), .7 * b, RUNE, b)
    if t >= 13:
        for k in range(6):
            q = ease((t - 13) / 10); a = tau * k / 6 - t * .03; f = turned(a, q * 2)
            if q < .97: slab(m, (sin(a) * (1.5 + 2.2 * q), 1.25 + .9 * q - 1.8 * q * q, cos(a) * (1.5 + 2.2 * q)), f, .5 * (1 - .6 * q), .05, .05, GOLD)
