"""Fault Line (Canyon Heart, line move): the club opens a seam and the ground heaves open along it, plate by plate"""
import os, sys; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "source"))
from stonefx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 34, (7, 14, 26), 13.6, (0, .9, 6.4), -56
N, LEN, HALF = 8, 12., 1.8                                        # the real length and half width of the hit area
J = [(0 if k in (0,) else (.34 + .2 * rnd(k, 2)) * (-1) ** k, .8 + (LEN - .8) * k / N) for k in range(N + 1)]      # corners of the zigzag seam

def pose(t): k, d = out(t / 5), out((t - 5) / 3); return {"arm_r": [30 + 120 * k - 105 * d, 4, 0], "arm_l": [20, 20, 0], "body": [0, 0, 0]}

def effect(m, t):
    thin = clamp(t / 7) * N                                       # first a thin ember seam runs out: 8 ticks to step aside
    for k in range(N):
        (x0, z0), (x1, z1) = J[k], J[k + 1]; r = clamp(thin - k)
        if r <= 0: continue
        go = 8 + k * .7; up, dn = out((t - go) / 3), clamp((t - go - 9) / 8); w = (.045 + .15 * up) * (1 - dn)
        if w > .01: m.bar((x0, .03, z0), (x0 + (x1 - x0) * r, .03, z0 + (z1 - z0) * r), w, (HOT, WHITE)[0 < up < .9], lit=False)
        if up <= 0: continue
        cx, cz, L = (x0 + x1) / 2, (z0 + z1) / 2, (z1 - z0) / 2; lift = up * (1 - dn)
        for s in (-1, 1):                                         # two plates of crust per step, hinged at the outer edge, opening like a jaw; each side has its own size and beat
            wide = (HALF - .25) / 2 * (.8 + .2 * rnd(k, s + 3)); a = s * (.95 + .25 * rnd(k, s)) * lift; c, q = cos(a), sin(a); hinge = np.array((cx * .4 + s * (2 * wide + .22), .05 - .5 * dn, cz + s * .12))
            U = np.array((-s * c, abs(q), 0.)) * wide; V = np.array((s * abs(q), c, 0.)) * (.14 + .07 * rnd(k, 5)); T = (rnd(k, s + 8) - .5) * .7; W = np.array((sin(T), 0, cos(T))) * L * (.78 + .3 * rnd(k, s + 9)); m.box(hinge + U + V * .6, U, V, W, (ROCK, SHADE, CLAY, PALE)[(k + (s > 0) * 2) % 4]); e = hinge + U * 2.01 + V * .6; m.face([e - V - W, e + V - W, e + V + W, e - V + W], EMBER, U, False)      # the broken edge still glows
            h = (.55 + .75 * rnd(k, s + 12)) * up * (1 - dn); o = np.array((s * dn * 1.3, .5 * sin(pi * dn), 0.))      # a splinter stands on every second lip and breaks off when the plate sinks
            if (k + (s > 0)) % 2 and h > .1: m.gem(e + o - W * .3 * s, (-s * (.5 - 2.2 * dn), 1, (rnd(k, 13) - .5) * .9), .24 * (1 - dn), h * 1.5, (PALE, SHADE)[k & 1], k)
        x = (t - go) / 11                                         # clods thrown up out of the seam, falling back beside it
        if 0 < x < 1.05:
            for e in (k & 1,): v = .8 + .5 * rnd(k, e); y = 5.6 * v * x - 6.6 * x * x; h = .13 + .1 * rnd(k, e + 4); y > -.1 and block(m, (cx + (-1) ** (k + e) * 1.5 * x * v, max(h, y), cz + (rnd(k, e + 6) - .5) * 1.4 * x), (h, h, h * .8), (PALE, SHADE, DUST)[(k + e) % 3], k + t * .3, t * (.35, -.45)[e], 0)
    f = 8 + (N - 1) * .7                                          # the end stone: the seam stops at a jagged tooth that bursts up, so the reach is plain to see
    up, br = out((t - f) / 3), clamp((t - 23) / 9)
    if up > 0 and br < 1:
        for k in range(3): a = k * 2.1; m.gem((cos(a) * (.28 + br), .8 * up * (1 - br) - .1 + .25 * (k == 0), LEN + sin(a) * (.28 + br)), (cos(a) * (.3 + br), 1, sin(a) * (.3 + br)), .34 * (1 - br * .6), (1.9 + .7 * (k == 0)) * up * (1 - br * .8), STONES[k], a)
    if 7 < t < 22: h = min(N, (t - 7) / .7) / N; m.glow((0, .35, .8 + (LEN - .8) * h), 1.0 * (1 - clamp((t - 14) / 8)), EMBER, .7)
