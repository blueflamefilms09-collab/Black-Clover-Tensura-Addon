"""Tidecaller's Dominion (the toggle wakes): a pearl moon rises and the sea stands up to it as five waves, one for each passive, then runs out"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from water import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 60, (9, 28, 47), (8.4, 8.4, 14.5), (0, 1.75, 0), -24
def pose(t): k = ease(t / 12) * (1 - ease((t - 40) / 6)); q = ease((t - 40) / 6) * (1 - ease((t - 52) / 8)); return {"arm_r": [40 + 62 * k + 15 * q, 10, 0], "arm_l": [20 + 125 * k + 30 * q, 16, 0]}

def effect(m, t):
    rise, out, gone = ease((t - 3) / 17), smooth((t - 38) / 9), ease((t - 44) / 16); moon = V(0, 1.2 + 2.5 * ease(t / 16), 0)
    # the moon: a great pearl with a gold ring, it pulls; at the end both thin out above her head, the ring opening like a last ripple
    dim = ease((t - 39) / 9); r = .42 * ease(t / 8) * (1 - .45 * dim)
    if dim < .97:
        pearl(m, moon, r, 5, 1 - dim); m.ring(moon, (sin(t * .05) * .5, 1, cos(t * .05) * .5), r * 1.55 + .5 * dim, .035 * (1 - .5 * dim), int(255 * (1 - dim)) << 24 | GOLD & 0xFFFFFF, 12); m.glow(moon, r * 2.2, 0xFFFFE9DC, .13 * (1 - dim))
    # five waves on a slowly turning circle: they grow, curl in under the moon, then stand up again and fall outwards. A gap stays open in front of her and the waves beside it are the lowest
    for k in range(5):
        lag = ease((t - 3 - k * 1.3) / 15); a = pi / 2 + tau * (k + .5) / 5 + .16 * sin(t * .06); o = V(cos(a), 0, sin(a)); low = 1 - .42 * max(0, o[2] + .35) / 1.35; h = (2.75 + .15 * sin(t * .25 + k * 2)) * low * lag * (1 - .8 * gone); rad = 2.35 + .25 * (1 - lag) + 2.6 * out
        if h < .15: continue
        turn = 1 - 2 * out; f = -o if turn > 0 else o
        crest(m, o * rad, f, h, 1.25 + .5 * out, (3.0 + .2 * sin(t * .18 + k)) * lag * max(.12, abs(turn)), [DEEP, DEEP, BODY, BODY, LIGHT, PALE], .34, 4, 1, .5, .13)
    # the sea at the feet, and the two foam pulses of today's effect: the last one stops at the aura's true reach of six blocks
    if gone < 1: foamline(m, .02, (2.35 + 2.6 * out) * ease(t / 6), .17 * (1 - gone) * ease(t / 4), (BODY, LIGHT), 15, 0, .4)
    for s, far, c in ((2, 3.6, LIGHT), (39, 6.0, FOAM)):
        p = clamp((t - s) / 18)
        if 0 < p < 1: m.ring((0, .07, 0), (0, 1, 0), .5 + (far - .5) * ease(p), .12 * (1 - p) ** .6, c, 16, lit=c != FOAM)
    # drops that climb to the moon, then rain
    for k in range(8):
        u = (t * .035 + k * .125) % 1; a = k * 2.4 - t * .05; w = 1.7 * (1 - u) + .55 * u
        if t < 40: drop(m, (cos(a) * w, .2 + u * (moon[1] - .3), sin(a) * w), (-cos(a) * .3, 1, -sin(a) * .3), .06 * ease(t / 6))
    if t >= 40: drops(m, moon, 8, t - 40, .13, .1, .07, 5)
