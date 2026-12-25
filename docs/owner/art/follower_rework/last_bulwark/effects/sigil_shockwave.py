"""Sigil Shockwave (Ultimate: The Wall That Does Not Fall, 12 blocks): the colossal gate sigil rises, falls sword-first, and the ground answers"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bulwark_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 56, (15, 28, 43), 25, (0, 3.6, 0), -26

def pose(t): k = ease(t / 10); q = ease((t - 19) / 3); return {"arm_r": [18 + 36 * k, 0, 30 * k], "arm_l": [150 * k - 110 * q, 12, 0], "leg_l": [24 * k, 0, 0], "leg_r": [-22 * k, 0, 0]}

def effect(m, t):
    g, d, br = ease(t / 13), clamp((t - 18) / 4) ** 2, ease((t - 34) / 14); f = turned(0); R = 2.6
    c = (0, 1.5 + 5.6 * g - 2.75 * d, -1.6 - .4); beat = 1 + .03 * sin(t * .5)
    if br <= 0: sword_sigil(m, c, f, R * g * beat, -t * .05, GOLD, HOT, 16, 8, 1.45, thick=.07)
    elif br < .97:                                                                   # it breaks: the ring into twelve bars, the sword into three lengths
        for k in range(12): a = tau * k / 12; o = tuple(f[0][i] * cos(a) + f[1][i] * sin(a) for i in range(3)); s = tuple(-f[0][i] * sin(a) + f[1][i] * cos(a) for i in range(3)); p = add(add(c, o, R * (1 + .5 * br)), (0, -4.2 * br * br, .6 * br * (k % 3 - 1))); m.bar(add(p, s, -.6 * (1 - .7 * br)), add(p, s, .6 * (1 - .7 * br)), .17 * (1 - .5 * br), (GOLD, OLD)[k & 1])
        for k in range(3): m.gem((c[0] + (k - 1) * .9 * br, c[1] + (1 - k) * 1.9 - 2.6 * br * br, c[2]), (.6 * br * (k - 1), 1, 0), .34 * (1 - .4 * br), 2.3 * (1 - .55 * br), HOT, lit=False)
    if t < 34: m.glow(add(c, (0, 1.4, 0)), 2.2 * g, RUNE, .8 * g); m.glow((0, .3, c[2]), 2.4 * d, RUNE, d * (1 - clamp((t - 24) / 9)))
    for j in range(4):                                                               # the ground answers: three ranks of cut stone jump up, then ten great gate shields, his own, stand in a ring at the true 12 blocks and fall outwards
        n = (6, 7, 8, 10)[j]; rr = (3., 5.6, 8.2, 11.1)[j]; last = j == 3; q = (t - 22 - 3.2 * j) / (16 if last else 10)
        if not 0 < q < 1: continue
        up = back(q * (3.4 if last else 2.6)); sink = drop((q - .5) / .5); h = (.4 + .15 * j) * (1.75 if last else 1) * up * (1 - .92 * sink); w = 1.5 if last else .7 + .32 * j
        for k in range(n):
            a = tau * (k + .5 * (j & 1)) / n + .1; e = turned(a, (.1 if last else .4) + .9 * sink, 0 if last else .1 * (k % 3 - 1)); foot = (sin(a) * rr, 0, cos(a) * rr); hot = q < .3
            slab(m, add(foot, e[1], h), e, w, max(.05, h), .2 if last else .3, (STONE, PALE, DARK)[(k + j) % 3] if not last else (STONE, 0xFF8A919C)[k & 1])
            if last:
                slab(m, add(foot, e[1], h * .98), e, w * .74, h * .8, .27, RED if k & 1 else BLOOD); slab(m, add(foot, e[1], 2 * h), e, w * 1.12, .16, .32, GOLD)
            elif k % 2 == 0: slab(m, add(foot, e[1], 2 * h + .02), e, w + .03, .07, .33, RUNE if hot else GOLD, lit=not hot)
    for k in range(12):                                                              # torn cloth and stone in the air, slower than the wave
        q = (t - 23 - k % 4) / 22; a = k * 2.4
        if 0 < q < 1: rr = 2 + 8.5 * q; m.gem((sin(a) * rr, .3 + (6 + k % 3) * q * (1 - q), cos(a) * rr), (sin(a + t * .2), .6, cos(t * .23 + k)), .2 * (1 - .4 * q), .7 * (1 - .4 * q), (RED, STONE, BLOOD, PALE)[k % 4], t * .1)
    for k in range(10):                                                              # gather: ten cut stones are drawn up from the ground into the ring
        q = clamp((t - 1 - k * .7) / 9)
        if 0 < q < 1: a = tau * k / 10; m.cube((cos(a) * (4.2 - 1.8 * q), q * (5 + 2 * sin(a)), -2 + sin(a) * 1.4 * (1 - q)), .22 * (1 - .4 * q), (PALE, STONE)[k & 1])
