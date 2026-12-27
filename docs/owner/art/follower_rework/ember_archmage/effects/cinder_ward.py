"""Cinder Ward: her crown grows round her head, comes down with feathers of flame standing on it, then throws them outward"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from plumage import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 52, (7, 24, 43), 5.6, (0, 1.4, 0), -24
VIEWS = {7: (-24, 8, 3.6, (0, 1.6, 0)), 24: (-24, 14, 5.4, (0, 1.3, 0)), 43: (-24, 16, 8.4, (0, 1.0, 0))}
N, REACH, HEAD = 8, 3.0, 1.93
HIDE = lambda t: ("crown_flames",) if t > 1 else ()              # the five flames she wears are the ones that grow

def pose(t): k, b = ease(t / 9), ease((t - 37) / 5); return {"arm_r": [18 + 40 * k - 30 * b, 6 + 20 * b, -22], "arm_l": [20 + 60 * k - 50 * b, 10 + 40 * b, 0]}

def effect(m, t):
    # 0 to 9 at her real head height; 9 to 18 down to her knees; 38 out to the reach
    grow, fall, b = ease(t / 8), smooth((t - 9) / 9), ease((t - 38) / 12); live = 1 - clamp((t - 45) / 7); r = .36 + .22 * grow + 1.05 * fall + (REACH - 1.63) * b; y = HEAD + .12 * grow - 1.5 * fall + .03 * sin(t * .2) * (1 - b) + .35 * sin(b * pi); size = .3 + .25 * grow + .45 * fall; turn = -pi / 2 * 0 + t * .02
    if live <= .03: return
    # the circlet: a flat gold band, not a hoop, with stepped points like the ones she wears; the tall middle one carries the red gem and looks forward
    segs = 14; D = lambda a: V(sin(a), 0, cos(a)); h = .17 * size * (1 - .55 * b) * live ** .5
    for i in range(segs):
        a, z = i * tau / segs, tau / segs * (.5 - .2 * b); p, q = D(a - z), D(a + z); c = D(a); up = V(0, h, 0); o = r + .05 * size
        for n, k in ((c, o), (-c, r)): m.face([p * k + V(0, y - h, 0), q * k + V(0, y - h, 0), q * k + V(0, y + h, 0), p * k + V(0, y + h, 0)], TRIM, n)
        m.face([p * r + V(0, y + h, 0), q * r + V(0, y + h, 0), q * o + V(0, y + h, 0), p * o + V(0, y + h, 0)], GOLD, (0, 1, 0))
    for i in range(5):
        a = i * tau / 5; c, x = D(a), V(cos(a), 0, -sin(a)); tall = 1.5 if i == 0 else .9; hh = .26 * size * tall; at = c * (r + .06 * size) + V(0, y, 0)
        rock(m, at + V(0, hh * .5, 0), x * .13 * size * (1.3 if i == 0 else 1), V(0, hh, 0), c * .07 * size, TRIM, .5)
        if i == 0: m.gem(at + c * .1 * size, (0, 1, 0), .1 * size, .34 * size, GEM, lit=False)
    # eight feathers of flame stand on the band; the break lays them flat, all points outward, and drives them to the reach like one opening flower
    for i in range(N):
        k = back((t - 2 - i * .3) / 8) * (.42 + .58 * fall)
        if t < 2 + i * .3: continue
        a = (i + .5) * tau / N + turn * (1 - b); c = D(a); lean = .2 + .07 * sin(t * .22 + i * 1.3) * (1 - b) + .85 * b; up = c * sin(lean) + V(0, cos(lean), 0); L = (1.75 if i & 1 else 1.4) * k * (1 + .15 * b) * live ** .5
        quill(m, c * r + V(0, y + h * .5, 0), up, c * cos(lean) - V(0, sin(lean), 0), L, .5 * k * (1 + .3 * b) * live ** .5, (RED, FIRE)[i & 1], (AMBER, GOLD)[i & 1], .3 * (1 - .7 * b), TRIM)
    # short tongues inside the band go the other way and pull in when it breaks
    for i in range(6): a = i * tau / 6 - t * .07; c = D(a); s = fall * (1 - b); s > .05 and m.gem(c * (r - .24) + V(0, y + .2 * s, 0), V(0, 1, 0) - c * .25, .09 * s, (.5 + .1 * sin(t * .4 + i)) * s, AMBER, a, lit=False)
    # cinders: pulled in from the reach while she gathers, then riding under the band; the break blows them out
    for i in range(6):
        a = i * 2.4 - t * .1; R = REACH * (1 - .5 * ease(t / 14)) + 1.4 * b * (.7 + .3 * sin(i * 5)); z = .04 * live * (.8 + .4 * sin(i * 3.1)); m.cube((cos(a) * R, .25 + .5 * (.5 + .5 * sin(t * .17 + i * 1.7)) + .4 * b, sin(a) * R), z, GOLD if i % 3 == 0 else AMBER, lit=False)
    m.glow((0, y + .3, 0), (.5 + .5 * fall) * grow + 1.2 * b, 0xFFFF8A2A, .4 * (1 - b))
