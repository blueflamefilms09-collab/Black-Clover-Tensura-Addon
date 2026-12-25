"""GALE SPIRAL: two great crescent blades, thrown off the turning spear, bore down the lane (wind up, bore, split)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wind import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 36, (7, 17, 30), 19, (0, 2.6, 8.9), -62
GO, END, R = 9, 25, 1.6                                                       # R = half width of the lane in the kit row

def pose(t): k, th = ease(t / 6), ease((t - GO) / 3); return {"arm_r": [100 * k - 18 * th, 34 * k * (1 - th), 0], "arm_l": [-28 * th + 40 * k, 10, 0], "leg_l": [26 * th, 0, 0], "leg_r": [-22 * th, 0, 0]}

def crescent(m, c, turn, r, arc, half, thick, col, lit=True, n=9, lean=.0):
    """a moon of wind across the lane: fat in the middle, sharp at both horns; the horns lean back"""
    A = [turn + arc * (i / n - .5) for i in range(n + 1)]; w = [sin(pi * i / n) for i in range(n + 1)]
    sweep(m, [c + V(cos(a) * r, sin(a) * r, -lean * (1 - q)) for a, q in zip(A, w)], V(0, 0, 1), [half * q for q in w], [thick * q for q in w], col, lit)

def effect(m, t):
    k, fly, out = ease(t / 8), span(t, GO, END), ease((t - END) / 11); live = 1 - out; z = 1.5 + 12.5 * fly; c = V(0, 1.55, z); spin = t * .42
    # the drill: big outer crescents one way, the bright inner pair the other way, a gold spike in front
    for i in range(2):
        a = spin + pi * i; o = V(cos(a), sin(a), 0) * out * 1.5; r = R * (.35 + .65 * k)
        if live > .05: crescent(m, c + o, a, r * .82, 3.0 * live, .5 * k * live ** .5, .3 * k * live ** .5, (MINT, JADE)[i], lean=1.3); crescent(m, c + o * 1.15 + V(0, 0, .06), a, r * 1.2, 2.5 * live, .09 * k * live ** .5, .09 * k * live ** .5, HOT, False, 7, lean=.9)
    for i in range(2):
        a = -spin * 1.5 + pi * i
        if live > .05: crescent(m, c + V(0, 0, .3 + out), a, .8 * k + out, 2.5 * live, .2 * k * live ** .5, .12 * live ** .5, HOT, False, 7, .5)
    if live > .05:
        leaf(m, c + V(0, 0, .2), (0, 0, 1), 1.7 * k * live + .01, V(cos(spin * .5), sin(spin * .5), 0), GOLD, .2); m.gem(c, (0, 0, 1), .22 * k * live + .001, .8 * k * live + .01, PALE, spin)
    # what it carves: two corkscrew streams back to the spear, slower than the drill, unwinding from his end
    back = 3.2 * span(t, GO, GO + 5) + 2.6 * span(t, GO + 5, END)
    if back > .1:
        for i in range(2):
            q = pi * i + t * .2; s1 = 1 - .97 * out; stream(m, lambda s: V(cos(q + s * back * 1.05) * R * (.8 - .3 * s) * (1 + .25 * out), 1.55 + sin(q + s * back * 1.05) * R * (.8 - .3 * s) * (1 + .25 * out), z - .5 - s * back), .0, s1, 16, .22 * live ** .5 + .001, .1 * live ** .5 + .001, (JADE, PALE)[i], lambda s: V(cos(q + s * back * 1.05), sin(q + s * back * 1.05), 0))
    # leaves torn off the ground on both sides of the lane: they show its width
    for i in range(12):
        zz = 1.2 + i * 1.1; seen = (z - zz) / 2.2
        if 0 < seen < 3:
            s = (-1, 1)[i & 1]; u = clamp(seen / 3); sp = t * .5 + i; leaf(m, V(s * (R + .15 + .5 * u), .15 + 1.5 * sin(pi * u * .8), zz + .6 * u), V(cos(sp) * .7, .8, sin(sp)), .8 * (1 - u * u), V(-sin(sp), .2, cos(sp)), (MINT, JADE, PALE)[i % 3])
    # wind up: six leaves are pulled into the spear head before it goes
    if t < GO + 1:
        for i in range(6):
            a = tau * i / 6 + t * .5; r = 1.9 * (1 - k) + .5; leaf(m, c + V(cos(a) * r, sin(a) * r, -.3), V(-sin(a), cos(a), .4), .55 * k + .01, V(cos(a), sin(a), 0), (HOT, MINT)[i & 1], lit=bool(i & 1))
    # split: the moons snap into shards that fly on
    if out > 0:
        for i in range(20):
            a = i * 2.4; r = R * (.5 + .9 * out) * (.5 + .5 * ((i * 7) % 6) / 5); L = 1.25 * (1 - rush((t - END) / 12)); sp = a + t * .3; leaf(m, c + V(cos(a) * r, sin(a) * r, out * (.3 + 2.4 * ((i * 3) % 7) / 6)), V(cos(a) * .7, sin(a) * .7, 1 + .5 * sin(sp)), L, V(-sin(sp), cos(sp), .1), (HOT, PALE, JADE, MINT)[i % 4], .2, lit=i % 4 > 0)
    m.glow(c, .75 * k, 0xFF7CF0AA, live)
