"""Monolith Stance (his extra, the defensive move): the shield bites the ground and a rampart of standing stones answers"""
import os, sys; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "source"))
from stonefx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (8, 15, 30), 7.2, (0, 1.05, .5), -38
# five standing stones in an arc before him: angle from straight ahead, half width, full height
WALL = [(0, .52, 1.75), (-.62, .40, 1.35), (.62, .40, 1.45), (-1.2, .33, .95), (1.2, .33, 1.0)]

def pose(t): k = out(t / 6); return {"arm_l": [70 - 25 * k, 8, 0], "arm_r": [-12, 18, 0], "leg_r": [-18 * k, 6, 0], "leg_l": [18 * k, 6, 0]}

def effect(m, t):
    for k, (a, w, tall) in enumerate(WALL):
        go = 5 + abs(a) * 3.2; up = out((t - go) / 4); low = .62 + .38 * (1 - clamp((t - 14) / 6)); br = clamp((t - 27 - abs(a) * 2) / 10); H = tall * up * low; x, z = sin(a), cos(a); f = axes(a, .16); n, u, s = f[2], f[1], f[0]      # it leans out, away from him; it settles to chest height so nobody's sight is blocked
        base = np.array((x * 1.9, 0, z * 1.9))
        if up <= 0:                                                               # the ground shows where they will come
            q = out((t - 1) / 4); m.bar(base - s * w * q, base + s * w * q, .05, EMBER, lit=False); continue
        if br <= 0:
            m.box(base + u * H * .42, s * w, u * H * .42, n * .17, STONES[k % 3]); m.box(base + u * (H * .84 + .10), s * w * .72, u * .11, n * .14, (PALE, CLAY)[k in (0, 3, 4)]); m.box(base + u * .09, s * (w + .10), u * .10, n * .27, SHADE)     # slab, crown, foot
            if k < 3:                                                             # the shield's rune, thrown a hand's width in front of the three middle stones (so the painter's order never swallows it)
                g = out((t - 9) / 5); d, c = w * .5 * g, base + u * H * .46 + n * .42
                if g > .05:
                    P = [c + u * d * 1.25, c + s * d, c - u * d * 1.25, c - s * d]
                    for i in range(4): m.bar(P[i], P[(i + 1) % 4], .035, HOT if k == 0 else EMBER, lit=False)
        else:                                                                     # it breaks into its courses, which topple outward
            for i in range(4): m.box(base + u * H * (.12 + .24 * i) * (1 - br * .9) + n * br * (.25 + .4 * i) + s * br * (.3, -.25, .2, -.35)[i], (s * cos(br * i) + n * sin(br * i)) * w * (1 - br) * .9, (0, H * .11 * (1 - br), 0), (n * cos(br * i) - s * sin(br * i)) * .16 * (1 - br * .5), STONES[(k + i) % 3])
    # the shove: a low roll of rubble leaves the wall and dies at the true 3.5 blocks
    g = out((t - 7) / 9)
    if g > 0 and t < 24:
        for k in range(12): a = k * tau / 12; r = 1.2 + 2.3 * g; h = .17 * (1 - clamp((t - 14) / 9)) * (.7 + .6 * rnd(k)); block(m, (sin(a) * r, h, cos(a) * r), (h * 1.3, h, h), STONES[k % 4], a, t * .5 + k, 0)
    # the absorption: plates of hide circle him the other way, slowly; they leave him one by one
    for k in range(6):
        s = out((t - 9 - k) / 4) * (1 - clamp((t - 30 - k) / 5)); a = k * tau / 6 - t * .055; r = .98 + .25 * (1 - s); y = 1.05 + .28 * sin(k * 2.1) + .05 * sin(t * .2 + k)
        if s > .05: block(m, (sin(a) * r, y, cos(a) * r), (.17 * s, .22 * s, .05), (PALE, ROCK)[k & 1], a, 0, .3 * (-1) ** k); block(m, (sin(a) * (r + .05), y, cos(a) * (r + .05)), (.05 * s, .10 * s, .02), EMBER, a, 0, .3 * (-1) ** k, False)
    if 6 < t < 27: m.glow((0, .75, 2.05), .5 * out((t - 9) / 5), EMBER, .6)
