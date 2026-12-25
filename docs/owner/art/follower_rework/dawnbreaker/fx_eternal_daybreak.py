"""Eternal Daybreak (domain of Oath of the First Light): a sun climbs the rim behind him and never reaches noon"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dawn_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 60, (9, 26, 49), 27.5, (0, 4.4, 0), -24
R, N = 12., 8                                          # R = the real radius of the row

def pose(t): k, d = out(t / 8), out((t - 44) / 8); return {"arm_r": [30 + 72 * k - 60 * d, 14, 0], "arm_l": [20 + 25 * k, 40 * k, 0], "head": [-8 * k, 0, 0]}

def effect(m, t):
    rise, brk = smooth((t - 3) / 17), out((t - 42) / 16); el = .02 + .86 * rise; S = V(0, sin(el) * 10.2 - .6 * (1 - rise), -cos(el) * 11.4)
    grow = out(t / 6); r = (1.5 + .35 * rise) * grow * (1 - brk) * (1 + .025 * sin(t * .45))
    # 1 the sun: red on the horizon, white-gold once it stands; his own halo turns round it, a second one against it
    m.ball(S, r, RED if t < 4 else ORANGE if t < 9 else SUN if t < 14 else WHITE, 1, 1, 3, 12); look = V(0, .25, 1)
    halo(m, S, look, 2.5 * grow, .13, t * .035, rays=8, ray=2.0 * grow, brk=brk, segs=14)
    # 2 eight great feathers stand up on the rim, one after the other, away from the sun: the real edge of the domain
    for k in range(N):
        a = -pi / 2 + (1 if k % 2 else -1) * ((k + 1) // 2) * tau / N; up = out((t - 1 - ((k + 1) // 2) * 2) / 7); o = V(cos(a), 0, sin(a)); f = clamp((t - 43 - k * .8) / 11)
        if up <= 0 or f >= 1: continue
        root = o * R + V(0, -.1, 0) + (V(cos(k * 2.) * 2.2, 0, sin(k * 2.) * 2.2) + V(0, 3.4 * (1 - f), 0)) * f; lean = o * (.32 + .06 * sin(t * .12 + k)) + V(0, 1 - 1.3 * f, 0) + V(sin(k), 0, cos(k)) * 1.2 * f
        feather(m, root, lean, V(-o[2], 0, o[0]), 3.7 * up * (1 - .5 * f), 1.5 * (1 - .4 * f), .2)
        # 3 a ray from the sun to each feather: it runs down, holds, and snaps in the middle at the end
        b = out((t - 15 - ((k + 1) // 2) * 1.6) / 6); top = o * (R + .7) + V(0, 3.0, 0); d = unit(top - S); p0 = S + d * 3.0; L = np.linalg.norm(top - p0); cut = brk * .5
        if b > 0 and brk < .8:
            w = .10 * (1 - brk)
            for u0, u1, col in ((0, .5 - cut, WHITE), (.5 + cut, 1, SUN)):
                q0, q1 = u0 * b, u1 * b; sag = lambda u: p0 + d * L * u + V(0, 1.5 * sin(pi * u), 0)
                if q1 - q0 > .02: m.bar(sag(q0), sag(q1), w, col, lit=False)
    # 4 the rim, and pulses that roll out from him: every pulse is one hit of the domain
    if brk < .7: m.ring((0, .06, 0), (0, 1, 0), R * out(t / 7), .11 * (1 - brk), GOLD, 20)
    for s in (18, 32):
        x = (t - s) / 12
        if 0 < x < 1: m.ring((0, .22, 0), (0, 1, 0), 1 + (R - 1.4) * out(x), .24 * (1 - x) + .04, CREAM, 14, lit=False)
    # 5 warm motes climb inside
    for k in range(5):
        x = ((t * .03 + rnd(k)) % 1); g = clamp((t - 12) / 8) * (1 - brk); a = k * 2.4 + t * .015; q = 3 + 7.5 * rnd(k, 3)
        if g > .05: m.cube((cos(a) * q, .3 + 5 * x, sin(a) * q), .11 * g * sin(pi * x), (SUN, ORANGE, WHITE)[k % 3], lit=False)
    # 6 the sun itself breaks: its shell falls away as shards, the heart goes out last
    for k in range(6):
        x = clamp((t - 45 - k * .5) / 12)
        if 0 < x < 1: d = unit(V(cos(k * 2.4), rnd(k) - .3, sin(k * 2.4))); m.gem(S + d * (1.4 + 3.2 * x) - V(0, 5 * x * x, 0), d, .34 * (1 - x), 1.5 * (1 - x), (SUN, ORANGE, WHITE)[k % 3], k, lit=False)
    m.glow(S, 3.2 * grow * (1 - .7 * brk), 0xFFFF9A3C if t < 12 else 0xFFFFD070, (1 - brk) * .9)
