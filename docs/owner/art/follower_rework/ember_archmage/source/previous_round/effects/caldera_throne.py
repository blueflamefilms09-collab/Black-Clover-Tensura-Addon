"""Caldera Throne, the domain: a crater rim heaves up at the true reach, lava cracks run out from a throne of black rock"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from plumage import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 100, (9, 52, 87), 30, (0, 1.2, 0), -24
R, RIM, CRACKS = 12., 20, 7

def pose(t): k, b = ease(t / 8), ease((t - 78) / 8); return {"arm_r": [18 + 74 * k - 60 * b, 6 + 10 * k, 0], "arm_l": [10 + 60 * k - 50 * b, 14 + 24 * k, 0]}
def crack(i):
    a = i * tau / CRACKS + .35; return [V(cos(a + w) * r, .04, sin(a + w) * r) for r, w in ((1.7, 0), (4.6, .16 * (-1) ** i), (7.6, -.08 * (-1) ** i), (11.2, .1 * (-1) ** i))]

def effect(m, t):
    b = t - 80; live = 1 - clamp((t - 92) / 8)
    # the rim: twenty blocks of basalt on the real edge of the domain, molten on the inner lip; they rise from behind her round to the front
    for i in range(RIM):
        a = i * tau / RIM - pi / 2; late = min(i, RIM - i) * .95; k = back((t - 1 - late) / 7)
        if t < 1 + late or live < .03: continue
        d, x = V(cos(a), 0, sin(a)), V(-sin(a), 0, cos(a)); h = (.7, 1.3, .9, 1.9, 1.1)[i * 3 % 5]; lean = .28 + .06 * sin(i * 2.1); s = ease((b - i % 4) / 14); up = d * sin(lean + .5 * s) + V(0, cos(lean + .5 * s), 0); out = np.cross(x, up); c = d * (R + .35 + .6 * s) + up * h * (.8 * k - .3) - V(0, 1.3 * s * h, 0)
        sk = .22 * sin(i * 2.3); rock(m, c, x * (1.6 + .35 * (i % 3 == 0)), up * h, out * .8, (ROCK, ROCK2)[i & 1], .62, sk)
        if i % 2 == 0: T = c + up * (h + .03) + x * 1.6 * sk; m.face([T - x * .75 - out * .36, T + x * .75 - out * .36, T + x * .75 + out * .36, T - x * .75 + out * .36], mix((FIRE, AMBER)[i % 4 == 0], COAL, s * 1.4), up, lit=False)
    # lava cracks: three thick pieces each, bent; they open from the throne outward and cool from the rim inward. A bead of white heat runs down each one with every pulse (20 ticks)
    for i in range(CRACKS):
        P = crack(i)
        for j in range(3):
            k = ease((t - 6 - j * 4) / 5); cool = clamp((b + 2 - (2 - j) * 4) / 6)
            if k <= .02 or live < .05: continue
            p, q = P[j], P[j] + (P[j + 1] - P[j]) * k; w = (.34, .27, .18)[j] * (1 + .12 * sin(t * .3 + i + j)) * live; dd = unit(q - p); s = V(-dd[2], 0, dd[0]); mid = (p + q) / 2; L = (q - p) / 2
            m.box(mid, L, s * w, (0, .07, 0), mix((FIRE, RED)[j == 2], COAL, cool), lit=False)
            if j < 2 and cool < .6: C = mid + V(0, .085, 0); z = s * w * .45; m.face([C - L * .96 - z, C + L * .96 - z, C + L * .96 + z, C - L * .96 + z], GOLD if j == 0 else AMBER, (0, 1, 0), lit=False)
        g = ((t - 20) % 20) / 14
        if 20 <= t < 82 and g < 1: j = min(2, int(g * 3)); f = g * 3 - j; p = P[j] + (P[j + 1] - P[j]) * f; m.gem(p + V(0, .4, 0), (0, 1, 0), .36, 1.5, WHITE, i, lit=False)
    # three vents between the cracks spit on their own beat: a small cone and a tongue with two drops
    for i in range(3):
        a = i * tau / 3 + 1.0; r = 6.4 + .9 * (i & 1); c = V(cos(a) * r, 0, sin(a) * r); k = back((t - 14 - i * 2) / 6) * live
        if t < 14 + i * 2 or k < .05: continue
        m.gem(c + V(0, .18 * k, 0), (0, 1, 0), .95 * k, 1.5 * k, ROCK, i); g = ((t * (1.1 - .1 * i) + i * 9) % 26) / 26; h = sin(g * pi) * (1 - clamp(b / 6))
        if h > .08:
            m.gem(c + V(0, .8 + .9 * h, 0), (.1 * sin(t * .4 + i), 1, 0), .5 * h, 3.4 * h, FIRE, t * .2, lit=False); m.gem(c + V(.0, .8 + 3.1 * h, 0), (0, 1, 0), .2 * h, .9 * h, WHITE, -t * .3, lit=False)
            for z in (0, 1): f = (g * 1.6 + z * .4) % 1; e = a + z * 2.6 + i; m.cube(c + V(cos(e) * 1.4 * f, .8 + 6 * f * (1 - f) + .3, sin(e) * 1.4 * f), .13, AMBER, lit=False)
    # the throne: black seat and arms, a back like an opened tail of five stone feathers with fire in them
    k = back((t - 4) / 10); s = ease((b - 2) / 12)
    if t > 4 and live > .03:
        z = -1.15; sink = V(0, -2.2 * (1 - k) - .9 * s, 0); m.box(V(0, .1, z + .1) + sink, (1.5, 0, 0), (0, .16, 0), (0, 0, 1.0), ROCK2); m.box(V(0, .62, z - .05) + sink, (.72, 0, 0), (0, .4, 0), (0, 0, .5), ROCK)
        for x in (-1, 1): m.box(V(x * .88, .85, z) + sink, (.17, 0, 0), (0, .7, 0), (0, 0, .55), ROCK2); m.gem(V(x * .88, 1.72 + .05 * sin(t * .3 + x), z + .3) + sink, (0, 1, 0), .13, .5, AMBER, t * .1, lit=False)
        for i, (w, L) in enumerate(((0, 3.9), (-.36, 3.4), (.36, 3.4), (-.74, 2.7), (.74, 2.7))):
            o = open_ = ease((t - 9 - i) / 7); u = V(sin(w * o + .5 * s * (i % 2 * 2 - 1) * (i > 0)), cos(w * o), -.16 - .5 * s); feather(m, V(w * .9, .5, z - .55 - .05 * i) + sink, u, (0, .1, 1), L * k, 1.05, (ROCK2, ROCK)[i & 1], mix((FIRE, RED, RED, FIRE, FIRE)[i], COAL, s * 1.3), .13, .62)
        m.gem(V(0, 4.75 + .1 * sin(t * .15), z - .95) + sink * 1.5, (0, 1, 0), .3 * k, .95 * k, GEM if s < .4 else COAL, t * .09, lit=False)
        if s < .5: m.glow(V(0, 2.6, z - .5) + sink, 2.2 * k, 0xFFFF7A2A, .5 * (1 - 2 * s))
    # ash and embers climb over the whole crater, slow
    for i in range(8):
        a = i * 2.4 + t * .012; r = 2.5 + 8 * (i * .37 % 1); g = (t * .02 + i * .31) % 1; z = .11 * sin(g * pi) * live
        if z > .02: m.cube((cos(a) * r, .3 + 4.2 * g, sin(a) * r), z, (AMBER, GOLD, ROCK)[i % 3], lit=False)
