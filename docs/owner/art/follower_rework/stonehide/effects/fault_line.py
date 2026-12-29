"""Fault Line (Canyon Heart, line move): the club opens a seam, the ground splits along it and the split grows until it ends in a jagged tooth"""
import os, sys; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "source"))
from stonefx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 34, (7, 15, 25), 13.0, (0, .9, 6.4), -48
EXTRA = [("the gather close up, tick 7", 7, 200, 20, 4.5, (0, .3, 4)), ("looking down the split at a player's height, tick 15", 15, 180, 14, 4.2, (0, .5, 9.6)), ("from the side, tick 15", 15, -88, 10, 12.5, (0, .8, 6.6))]
N, LEN, HALF = 8, 12., 1.8                                        # the real length and half width of the hit area
J = [(0 if k in (0,) else (.30 + .16 * rnd(k, 2)) * (-1) ** k, .8 + (LEN - .8) * k / N) for k in range(N + 1)]      # corners of the zigzag seam

def pose(t): k, d = out(t / 5), out((t - 5) / 3); return {"arm_r": [20 + 95 * k - 80 * d, 14, 0], "arm_l": [16, 12, 0]}

def effect(m, t):
    thin = clamp(t / 7) * N                                       # first a thin seam runs out: 8 ticks to step aside
    for k in range(N):
        (x0, z0), (x1, z1) = J[k], J[k + 1]; r = clamp(thin - k); grow = .22 + .78 * k / (N - 1)
        if r <= 0: continue
        go = 8 + k * .7; up, dn = out((t - go) / 3), clamp((t - go - 9) / 8); p, q = np.array((x0, 0, z0)), np.array((x0 + (x1 - x0) * r, 0, z0 + (z1 - z0) * r)); d = (q - p) / max(.01, np.linalg.norm(q - p)); s1 = np.array((d[2], 0, -d[0]))
        w = (.05 + .42 * grow * up) * (1 - dn)                    # the open bed: a white-hot middle between two ember edges, it widens with the split
        if w > .012:
            lay = np.array((0, .03, 0)); m.face([p + lay - s1 * w * .45, q + lay - s1 * w * .45, q + lay + s1 * w * .45, p + lay + s1 * w * .45], HOT if up < .1 or up > .95 else WHITE, None, False)
            for s in (-1, 1): m.face([p + lay + s1 * s * w * .45, q + lay + s1 * s * w * .45, q + lay * 2 + s1 * s * w, p + lay * 2 + s1 * s * w], EMBER if up < .5 else RUST, None, False)
        if up <= 0:                                               # the gather: dark broken lips on both sides, with small pebbles already lifting off them
            for s in (-1, 1): e = s1 * s * (.13 + .05 * rnd(k, s + 30)); hewn(m, p + (q - p) * (.35 + .3 * rnd(k, s + 31)) + e * 1.5 + (0, .05, 0), (.08 + .05 * rnd(k, s + 35), .07 + .10 * rnd(k, s + 32), (z1 - z0) * (.18 + .16 * rnd(k, s + 36)) * r), (DARK, SHADE)[s > 0], (np.arctan2(d[0], d[2]) + (rnd(k, s + 37) - .5) * .4, 0, -s * .35), k * 2 + s, None, .5, .35)
            hop = .10 + .35 * abs(sin(t * .55 + k * 1.7)) * r; s = .07 + .07 * rnd(k, 33); hewn(m, p + (q - p) * .6 + s1 * (-1) ** k * (.35 + .3 * rnd(k, 34)) + (0, hop, 0), (s, s * .8, s * 1.2), STONES[k % 4], (k, t * .3, k), k); continue
        for s in (-1, 1):                                         # crust stands up on both sides and leans AWAY from the seam, so you look into the glowing split and not at a wall; no two plates alike
            i = k * 2 + (s > 0); L = (z1 - z0) * (.24 + .26 * rnd(i, 1)); tall = (.2 + 1.35 * grow * (.45 + .75 * rnd(i, 2))) * up * (1 - dn); thick = .10 + .16 * rnd(i, 3); lean = s * (.30 + .5 * rnd(i, 4)) * (.4 + .6 * up) + s * dn * .5; spot = p + (q - p) * (.30 + .4 * rnd(i, 5))
            foot = spot + s1 * s * (w + .10 + thick); along = np.arctan2(d[0], d[2]) + (rnd(i, 6) - .5) * .5; c = foot + s1 * s * sin(abs(lean)) * tall * .5 + np.array((0, tall * .5 * cos(lean) - .1 - .3 * dn, 0))
            if tall > .05: hewn(m, c, (thick, tall * .58, L), (ROCK, SHADE, PALE, ROCK, DARK)[i * 3 % 5], (along, 0, -lean), i, (.52, .70) if i % 3 and tall > .55 else None, .6 + .3 * rnd(i, 7), .3)
        x = (t - go) / 11                                         # clods thrown up out of the seam, falling back beside it
        if 0 < x < 1.05: v = .8 + .5 * rnd(k, 0); y = 5.6 * v * x - 6.6 * x * x; h = .08 + .13 * rnd(k, 4); y > -.1 and hewn(m, ((x0 + x1) / 2 + (-1) ** k * 1.5 * x * v, max(h, y), (z0 + z1) / 2 + (rnd(k, 6) - .5) * 1.4 * x), (h, h, h * .8), (PALE, SHADE, DUST)[k % 3], (k + t * .3, t * .35, 0), k)
    f = 8 + (N - 1) * .7                                          # the end stone: the seam stops at a jagged tooth that bursts up, so the reach is plain to see
    up, br = out((t - f) / 3), clamp((t - 23) / 9)
    if up > 0 and br < 1:
        for k in range(3): a = k * 2.1; m.gem((cos(a) * (.34 + br), .8 * up * (1 - br) - .1 + .25 * (k == 0), LEN + sin(a) * (.34 + br)), (cos(a) * (.3 + br), 1, sin(a) * (.3 + br)), .38 * (1 - br * .6), (1.9 + .9 * (k == 0)) * up * (1 - br * .8), STONES[k], a)
    if 7 < t < 22: h = min(N, (t - 7) / .7) / N; m.glow((0, .3, .8 + (LEN - .8) * h), 1.1 * (1 - clamp((t - 14) / 8)), EMBER, .7)
