"""TEMPEST IMPALE: Zephyr's Sigh, grown to a storm lance, falls out of the eye and pins the spot (gather, impale, burst into feathers)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wind import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 46, (10, 21, 37), 17.5, (0, 5.4, 3.4), -62
C = V(0, 0, 5.2); R = 4.5                                                   # the spot; R = the real hit radius of the kit row
LAND, SPLIT = 17, 31

def pose(t):
    k = ease(t / 7); down = ease((t - 12) / 4); return {"arm_r": [170 * k - 95 * down, 8, 0], "arm_l": [25 * k + 30 * down, 14, 0], "leg_l": [18 * down, 0, 0], "leg_r": [-14 * down, 0, 0]}

def lance(m, foot, k, turn, apart):
    """the big spear, point down: blade, ridge, two gold wings a side, socket, shaft. foot = where the point is. apart 0..1 pulls the pieces off each other"""
    X, Z = V(cos(turn), 0, sin(turn)), V(-sin(turn), 0, cos(turn)); U = V(0, 1, 0); at = lambda y: V(foot) + U * (y * k + apart * y * .35)
    sweep(m, [at(0), at(1.15), at(2.0), at(2.7)], Z, [0, .62 * k, .46 * k, .12 * k], [0, .17 * k, .17 * k, .12 * k], [PALE, MINT, JADE])
    for s in (1, -1): m.bar(at(.55) + Z * s * .13 * k, at(2.35) + Z * s * .17 * k, .045 * k, HOT, lit=False)            # the wind-lit vein
    for s in (1, -1):
        for j, (L, a) in enumerate(((1.35, .75), (.95, 1.2))): leaf(m, at(2.75) + X * s * (.1 + apart * .8), X * s * sin(a) - U * cos(a), L * k, Z, (GOLD, PALE)[j], .2)
    m.box(at(2.85), X * .24 * k, U * .16 * k, Z * .24 * k, GOLD); [m.bar(at(3.0 + j * 1.07) + X * apart * p, at(4.07 + j * 1.07) + X * apart * q, .13 * k, DEEP) for j, (p, q) in enumerate(((.5, .2), (-.6, -.2), (.4, 1.0)))]; m.box(at(4.6), X * .16 * k, U * .07 * k, Z * .16 * k, GOLD); m.gem(at(6.45), U, .17 * k, .7 * k, GOLD, turn)

def effect(m, t):
    grow, fall, hit, gone = ease(t / 9), rush((t - 11) / (LAND - 11)), ease((t - LAND) / 6), ease((t - SPLIT) / 13); live = 1 - gone
    # 1 the hit area: twelve leaf blades stand up out of the ground on the real radius and circle it; on the hit they are blown flat outwards
    for i in range(12):
        a = tau * i / 12 + t * .045; o = V(cos(a), 0, sin(a)); L = (.95 + .25 * (i & 1)) * grow * (1 + .35 * hit) * live
        if L > .06: leaf(m, C + o * R + V(0, .05, 0), V(0, 1, 0) * (1 - .55 * hit) + o * (.25 + .8 * hit) + V(-sin(a), 0, cos(a)) * .45, L, o, (JADE, MINT)[i & 1])
    # 2 the eye: two broken rings of wind overhead, against each other; they are pulled down after the lance
    y = 6.6 - .4 * hit + 1.0 * gone
    for j, (r, sp, n, c) in enumerate(((3.3, .13, 4, PALE), (2.0, -.19, 3, JADE))):
        rr = r * grow * (1 + .1 * hit) + gone * 1.2
        for i in range(n):
            b = tau * i / n + t * sp; stream(m, lambda s: C + V(cos(b + s) * rr, y + .35 * j + .22 * sin(3 * s + b), sin(b + s) * rr), 0, tau / n * .9 * live + .01, 5, .42 * grow * live ** .5 + .001, .26 * grow * live ** .5 + .001, c, lambda s: V(0, 1, 0))
    # 3 the lance: small and far up while he calls it, then down
    if t < SPLIT + 13:
        k = (.35 + .65 * grow) * (1 - rush((t - SPLIT) / 13) + .001); foot = C + V(0, 5.0 - 5.3 * fall + .8 * gone, 0); lance(m, foot, k, t * (.22 if t < LAND else .03) if t < LAND else LAND * .22 + (t - LAND) * .03, gone)
    # 4 the storm that comes down with it: three streams wind round the shaft, faster than anything else, wider at the foot
    if t > LAND - 4 and live > .03:
        up = ease((t - LAND + 4) / 6)
        for i in range(3):
            q = tau * i / 3 - t * .33; stream(m, lambda s: C + V(cos(q + s * 4.6) * (1.9 - 1.15 * s + gone * 1.2), .25 + 5.0 * (s * live + gone * i * .2) * up + gone, sin(q + s * 4.6) * (1.9 - 1.15 * s + gone * 1.2)), 0, .02 + .98 * live, 9, .24 * live ** .4, .11 * live ** .4, (HOT, MINT, PALE)[i], lambda s: V(cos(q + s * 4.6), 0, sin(q + s * 4.6)), lit=i > 0)
    # 5 the blow: a low wall of eight wide blades runs from the middle to the edge
    if LAND <= t < SPLIT:
        w = (t - LAND) / (SPLIT - LAND)
        for i in range(8):
            a = tau * i / 8 + .2; o = V(cos(a), 0, sin(a)); leaf(m, C + o * (.5 + 2.4 * ease(w * 1.4)), o + V(0, .5 - .4 * w, 0), 1.5 * (1 - rush(w)) + .02, V(0, 1, 0), (PALE, JADE)[i & 1], .2)
    # 6 it does not fade, it becomes feathers: they rise (the kit lifts the foes) and tumble
    if gone > 0:
        for i in range(18):
            a = i * 2.4 + t * .05; h = (i % 6) / 6; r = .7 + 3.0 * gone * (.4 + .6 * ((i * 7) % 5) / 4); L = 1.25 * (1 - rush((t - SPLIT) / 15)); spin = t * .25 + i
            leaf(m, C + V(cos(a) * r, .5 + 4.6 * h + 1.8 * gone, sin(a) * r), V(cos(spin), .8, sin(spin)), L, V(-sin(spin), .3, cos(spin)), (HOT, PALE, MINT)[i % 3], .17, lit=i % 3 > 0)
    m.glow(C + V(0, 1.6 if t >= LAND else 6.6 - 5 * fall, 0), (.8 + .2 * hit) * grow, 0xFF6CF0A4, live)
