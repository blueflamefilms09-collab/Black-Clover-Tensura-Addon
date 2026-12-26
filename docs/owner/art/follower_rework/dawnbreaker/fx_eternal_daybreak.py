"""Eternal Daybreak (domain of Oath of the First Light): a sun climbs behind him and holds the ground with eight beams of light"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dawn_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 60, (9, 26, 49), 27.5, (0, 4.4, 0), -24
R, N = 12., 8                                          # R = the real radius of the row

def pose(t): k, d = out(t / 8), out((t - 44) / 8); return {"arm_r": [30 + 72 * k - 60 * d, 14, 0], "arm_l": [20 + 25 * k, 40 * k, 0], "head": [-8 * k, 0, 0]}

def effect(m, t):
    rise, brk = smooth((t - 3) / 17), out((t - 42) / 16); el = .02 + .86 * rise; S = V(0, sin(el) * 10.2 - .6 * (1 - rise), -cos(el) * 11.4)
    grow = out(t / 6); r = (1.7 + .5 * rise) * grow * (1 - brk) * (1 + .025 * sin(t * .45))
    # 1 the sun: red on the horizon, white-gold once it stands; his own halo turns round it
    m.ball(S, r, RED if t < 4 else ORANGE if t < 9 else SUN if t < 14 else WHITE, 1, 1, 3, 10)
    halo(m, S, V(0, .25, 1), 2.9 * grow, .13, t * .035, rays=8, ray=2.2 * grow, brk=brk, segs=16)
    for k in range(N):
        i = (k + 1) // 2; a = -pi / 2 + (1 if k % 2 else -1) * i * tau / N; o = V(cos(a), 0, sin(a)); up = out((t - 1 - i * 2) / 7); f = clamp((t - 44 - k * .8) / 11); land = [t - w - i * .6 for w in (18, 32)]; hit = max([1 - abs(q - 5) / 3 for q in land] + [0])
        # 2 the edge: his emblem, half a sun of stone, stands up at eight places, away from the sun first; it flares when a pulse arrives and sinks back at the end
        if up > 0 and f < 1: halfsun(m, o * R, -o, .95, .5, (1.15 + .5 * hit) * up * (1 - f), sink=1.3 * (1 - up) + 1.3 * f)
        # 3 one straight beam from the sun to each stone, thick at the sun; it runs down, holds, and is drawn back up at the end
        b = out((t - 14 - i * 1.4) / 5); e = o * (R - .3) + V(0, .55, 0); d = unit(e - S); p0 = S + d * r * .9; cut = clamp((t - 42 - i * .6) / 5)
        if b > 0 and cut < 1:
            q = p0 + (e - p0) * b * (1 - cut); mid = p0 + (q - p0) * .45; taper(m, p0, mid, .42, .27, WHITE); taper(m, mid, q, .27, .13, mix(WHITE, SUN, .6))
            for w in land:                              # 4 a pulse of light slides down the beam: every pulse is one hit of the domain
                x = w / 5
                if 0 < x < 1: sunray(m, p0 + (e - p0) * x * .9, d, V(0, 1, 0), .62 - .25 * x, 2.0, .62 - .25 * x, ORANGE, lit=False, back=False)
        # 5 between two stones the edge is drawn by two short sunrays that lie on the ground, points outwards
        if up > .5 and f < 1:
            for j in (1, 2): c = a + tau / N * j / 3; u = V(cos(c), 0, sin(c)); sunray(m, u * (R - .55) + V(0, .02 - .3 * f, 0), u, V(0, 1, 0), .34, 1.3 * up * (1 - f), .22, GOLD, lit=False, back=False)
    # 6 warm motes climb inside
    for k in range(5):
        x = ((t * .03 + rnd(k)) % 1); g = clamp((t - 12) / 8) * (1 - brk); a = k * 2.4 + t * .015; q = 3 + 7.5 * rnd(k, 3)
        if g > .05: m.cube((cos(a) * q, .3 + 5 * x, sin(a) * q), .11 * g * sin(pi * x), (SUN, ORANGE, WHITE)[k % 3], lit=False)
    # 7 the sun itself breaks: its shell falls away as shards, the heart goes out last
    for k in range(6):
        x = clamp((t - 46 - k * .4) / 12)
        if 0 < x < 1: d = unit(V(cos(k * 2.4), rnd(k) - .3, sin(k * 2.4))); m.gem(S + d * (1.4 + 3.4 * x) - V(0, 5 * x * x, 0), d, .55 * (1 - x), 2.1 * (1 - x), (SUN, ORANGE, WHITE)[k % 3], k, lit=False)
    m.glow(S, 3.4 * grow * (1 - .7 * brk), 0xFFFF9A3C if t < 12 else 0xFFFFD070, (1 - brk) * .9)
