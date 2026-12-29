"""Sigil Shockwave (Ultimate: The Wall That Does Not Fall, 12 blocks): the colossal gate sigil rises, falls sword-first, and one wave of broken wall rolls out"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwark_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW, PITCH = 52, (15, 28, 37), 25, (0, 1.8, 0), -26, 25

def pose(t): k = ease(t / 10); q = ease((t - 19) / 3); return {"arm_r": [18 + 36 * k, 0, 30 * k], "arm_l": [150 * k - 110 * q, 12, 0], "leg_l": [24 * k, 0, 0], "leg_r": [-22 * k, 0, 0]}

def effect(m, t):
    g, d, br = ease(t / 13), clamp((t - 18) / 4) ** 2, ease((t - 30) / 13); f = turned(0); R = 2.6
    c = (0, 1.5 + 5.6 * g - 2.85 * d, -2.); beat = 1 + .03 * sin(t * .5)
    if br <= 0: sword_sigil(m, c, f, R * g * beat, -t * .05, GOLD, HOT)
    elif br < .97:                                                                   # it breaks: the ring into ten bars, the sword into three lengths; all of it drops into the ground
        for k in range(10): a = tau * k / 10; o = tuple(f[0][i] * cos(a) + f[1][i] * sin(a) for i in range(3)); s = tuple(-f[0][i] * sin(a) + f[1][i] * cos(a) for i in range(3)); p = add(add(c, o, R * (1 + .5 * br)), (0, -7.5 * br * br, .6 * br * (k % 3 - 1))); m.bar(add(p, s, -.75 * (1 - .5 * br)), add(p, s, .75 * (1 - .5 * br)), .2 * (1 - .4 * br), (GOLD, OLD)[k & 1])
        for k in range(3): m.gem((c[0] + (k - 1) * .9 * br, c[1] + (1 - k) * 1.9 - 5 * br * br, c[2]), (.6 * br * (k - 1), 1, 0), .34 * (1 - .4 * br), 2.3 * (1 - .55 * br), HOT, lit=False)
    if t < 34: m.glow(add(c, (0, 1.4, 0)), 2.2 * g, RUNE, .8 * g); m.glow((0, .3, c[2]), 2.4 * d, RUNE, d * (1 - clamp((t - 24) / 9)))
    for j, (n, rr) in enumerate(((5, 3.), (6, 5.2), (7, 7.4), (8, 9.5), (9, 11.2))):    # the ground answers: one wave that travels to the true 12 blocks. Each length of wall bursts up out of torn earth, leans over like a breaker, throws its merlons ahead and is swallowed again
        for k in range(n):
            q = (t - 22 - 3.2 * j - 1.7 * sin(2 * tau * k / n + .7 * j)) / 8.5
            if not 0 < q < 1: continue
            a = tau * (k + .5 * (j & 1)) / n + .1; h = (.62 + .13 * j) * (1 + .22 * sin(k * 1.9 + j)); up = back(q * 3) - 1.25 * drop((q - .55) / .45); lean = -.15 + 1.35 * clamp((q - .2) / .6); w = pi * rr / n * (.8 if j < 2 else .66); e = turned(a, lean, .1 * (k % 3 - 1)); foot = (sin(a) * rr, h * 1.5 * (up - 1), cos(a) * rr)
            slab(m, (foot[0], .04 - .4 * drop((q - .55) / .45), foot[2]), turned(a, .06), w * 1.15, .18, .7, EARTH)
            slab(m, at(foot, e, 0, h * .55), e, w, h * .55, .34, (STONE2, STONE)[k & 1]); slab(m, at(foot, e, .12 * w, h * 1.52), e, w * .84, h * .36, .3, (STONE, PALE)[k & 1])
            if q < .3: slab(m, at(foot, e, 0, h * 1.1, .02), e, w * .8, .06, .35, RUNE, lit=False)                                                                       # the joint glows while it rises
            elif q < .85 and k % 2 == 0: slab(m, add(at(foot, e, (.45 if k & 1 else -.4) * w, h * 2.1), (sin(a), .4 - 1.2 * q, cos(a)), 1.6 * clamp((q - .4) * 2)), turned(a, lean * 1.6, q * 3), w * .22, .22, .26, GOLD if k % 3 == 0 else PALE)
    for k in range(6):                                                               # torn crimson in the air, slower than the wave
        q = (t - 23 - k % 4) / 22; a = k * 2.4
        if 0 < q < 1: rr = 2 + 8.5 * q; e = turned(a + t * .15, sin(t * .3 + k), .5 * sin(t * .23)); slab(m, (sin(a) * rr, .1 + (6 + k % 3) * q * (1 - q), cos(a) * rr), e, .3, .42, .05, (RED, BLOOD)[k & 1])
    for k in range(10):                                                              # gather: ten cut stones are drawn up from the ground into the ring
        q = clamp((t - 1 - k * .7) / 9)
        if 0 < q < 1: a = tau * k / 10; m.cube((cos(a) * (4.2 - 1.8 * q), q * (5 + 2 * sin(a)), -2 + sin(a) * 1.4 * (1 - q)), .28 * (1 - .4 * q), (PALE, STONE)[k & 1])
