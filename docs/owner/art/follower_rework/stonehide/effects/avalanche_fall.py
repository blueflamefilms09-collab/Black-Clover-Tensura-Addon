"""Avalanche Fall (Canyon Heart, strongest active): a canyon ledge locks together overhead, cracks, and comes down block by block"""
import os, sys; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "source"))
from stonefx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 46, (11, 18, 32), 17.5, (0, 2.9, 5.2), -58
EXTRA = [("the ledge from below, where the foe stands, tick 11", 11, -20, -24, 9.5, (0, 5.2, 7.6)), ("the ledge from the front, tick 11", 11, 0, 4, 10, (0, 5.0, 7.6)), ("the landing from above, tick 21", 21, -40, 42, 13, (0, .6, 7.6))]
Z, R, TOP, HIT = 7.6, 6.0, 5.4, 16      # the spot (12 blocks away at most in the game), the real hit radius, height of the ledge, the tick the keystone lands = the damage tick
# the ledge. (radius in the air, radius on the ground, angle, half sizes radial / up / across, height offset, tick it starts to fall): one keystone, five mixed blocks, five chips in the gaps between them
LEDGE = [(0, 0, .3, (2.05, 1.55, 1.9), .1, HIT - 5)] \
      + [(3.1 + .1 * k % .3, 4.15, k * tau / 5 + .1, h, o, 12.2 + 1.1 * (k * 2 % 5)) for k, (h, o) in enumerate((((.95, .8, 1.3), .1), ((.75, .42, .8), -.25), ((.9, .55, 1.05), .3), ((.72, .95, .7), -.1), ((.85, .5, 1.25), .2)))] \
      + [(4.5, 5.2, (k + .5) * tau / 5 + .1, h, o, 13.4 + 1.1 * (k * 3 % 5)) for k, (h, o) in enumerate((((.6, .3, .8), .1), ((.78, .5, .55), -.2), ((.42, .26, .5), .25), ((.7, .36, .9), 0), ((.5, .55, .42), -.15)))]
TINT = (ROCK, PALE, SHADE, ROCK, SHADE, PALE, SHADE, ROCK, PALE, SHADE, ROCK)
EDGE = [(k * tau / 20 + (rnd(k, 21) - .5) * .24, (.12, .44, .2, .3, .58)[k * 7 % 5] * (.8 + .5 * rnd(k, 22)), (rnd(k, 23) - .5) * 1.1, (rnd(k, 24) - .5) * .9) for k in range(20)]

def pose(t): k = out(t / 8); d = out((t - 12) / 4); return {"arm_r": [20 + 95 * k - 85 * d, 14, 0], "arm_l": [20, 12, 0]}

def effect(m, t):
    # 1 the warning: cobbles break up along the true edge of the hit area, each its own height, lean and gap, and sink again at the end
    end = clamp((t - 34) / 10)
    for k, (a, tall, lean, tip) in enumerate(EDGE):
        h = tall * out((t - k * .3) / 4) * (1 - end); w = .13 + .2 * rnd(k, 25)
        if h > .02: hewn(m, (cos(a) * R, h * .8, Z + sin(a) * R), (w, h, w * 1.3), STONES[k * 3 % 4], (-a, tip * .6, lean * .6), k, None, .55)
    # 2 the ledge: blocks fly up out of the ground and lock into one shelf, one clay layer running through all of them; ember burns in the joints; then each drops on its own tick to its own place
    for k, (r, ground, a, h, off, go) in enumerate(LEDGE):
        up = out((t - k * .3) / 9); f = fall((t - go) / 5); s = .35 + .65 * up; air = TOP + off * 2; wide = r * (1 + (1 - up) * .5) * (1 - f) + ground * f
        turn = (-a + (rnd(k, 6) - .5) * f, (rnd(k, 7) - .5) * .5 * f, (rnd(k, 8) - .5) * .5 * f); broke = clamp((t - 27 - rnd(k) * 5) / 11); c = np.array((cos(a) * wide, h[1] * .8 + (air - h[1] * .8) * up * (1 - f), Z + sin(a) * wide))
        line = (TOP - .16 + .05 * cos(a) * r - (air - h[1])) / (2 * h[1]); band = (line - .19 / h[1] * .5, line + .19 / h[1] * .5) if 0 < line < 1 else None      # the stratum: one height in the shelf, so a different height in every block
        if broke <= 0:
            hewn(m, c, [v * s for v in h], TINT[k], turn, k, band, .84)
            if k in (0, 1, 3): b = axes(*turn); hewn(m, c + b[1] * h[1] * 1.12 * s + b[0] * h[0] * (.3, .25, 0, -.2)[k] * s, (h[0] * .5 * s, h[1] * .26 * s, h[2] * .55 * s), PALE if TINT[k] != PALE else ROCK, turn, k + 30)      # a step on top
        else:                                                                     # 4 every block falls apart into two unequal halves that slide off, shrink and sink
            for e in (-1, 1): hewn(m, c + np.array((cos(a + e * 1.4), -.3 * broke, sin(a + e * 1.4))) * (.35 + .8 * broke) * h[2] ** .5, [v * (.62, .46)[e > 0] * (1 - broke) for v in h], (PALE, SHADE)[e > 0], (turn[0] + e * broke, turn[1] + e * broke * 1.5, turn[2]), k + 5 * e)
        if k in (0, 1, 3, 4) and f <= 0 and up > .5: m.gem(c - (0, h[1] + .45, 0), (.2 * cos(a), -1, .2 * sin(a)), h[0] * .42 * up, 2.0 * h[1] * up, SHADE, a)          # teeth of rock under the ledge
    if 6 < t < 15:                                                                # the joints: ember lines round the keystone and out between the blocks, along the underside and up the front
        g = out((t - 6) / 4) * (1 - clamp((t - 12) / 3)); w = .10 * g
        for k in range(5):
            a, b = (k + .5) * tau / 5 + .1, k * tau / 5 + .1; d, e = np.array((cos(a), 0, sin(a))), np.array((cos(a + tau / 5), 0, sin(a + tau / 5))); o = np.array((0, TOP, Z))
            if w > .02:
                m.bar(o + d * 2.15 - (0, .95, 0), o + e * 2.15 - (0, .95, 0), w * 1.2, HOT, lit=False); m.bar(o + d * 2.1 - (0, .95, 0), o + d * (1.8 + 2.0 * g) - (0, .45, 0), w, EMBER, lit=False); m.bar(o + d * 2.75 - (0, .55, 0), o + d * 2.75 + (0, .55, 0), w * .8, HOT if k & 1 else EMBER, lit=False)
        m.glow((0, TOP - 1.3, Z), 1.6 * g, EMBER, .5)
    # 3 the hit: ember cracks run from the keystone to the edge between the landed blocks, rubble rolls outward, clods jump
    if t >= HIT:
        g, late = out((t - HIT) / 5), 1 - clamp((t - 28) / 9)
        for k in range(5):
            a = (k + .5) * tau / 5 + .1; b = a + (.14, -.12)[k & 1]; w = .11 * late
            if w > .01: m.bar((cos(a) * 1.9, .04, Z + sin(a) * 1.9), (cos(b) * (1.9 + 1.6 * g), .05, Z + sin(b) * (1.9 + 1.6 * g)), w, HOT, lit=False); m.bar((cos(b) * (1.9 + 1.6 * g), .05, Z + sin(b) * (1.9 + 1.6 * g)), (cos(a) * (1.9 + 3.9 * g), .04, Z + sin(a) * (1.9 + 3.9 * g)), w * .7, EMBER, lit=False)
        roll = out((t - HIT) / 12)
        for k in range(12):
            a = k * tau / 12 + .5 * rnd(k, 11); d = 2.4 + (2.9 + .6 * rnd(k, 12)) * roll; s = (.14 + .24 * rnd(k, 9)) * (1 - clamp((t - 30) / 9)); hewn(m, (cos(a) * d, s * .8 + .25 * abs(sin(t * .7 + k)) * (1 - roll), Z + sin(a) * d), (s, s * .8, s * 1.2), STONES[k % 4], (a, t * .22 * (1 - roll) + k, 0), k + 50)
        x = (t - HIT) / 14
        for k in range(10):
            a = k * 2.4; v = .7 + .5 * rnd(k, 3); y = 6.2 * v * x - 8.6 * x * x
            if y > 0: d = 2 + 3.4 * x * v; block(m, (cos(a) * d, y, Z + sin(a) * d), (.09 + .1 * rnd(k),) * 3, DUST if k % 3 else HOT, a + t * .5, t * (.4, -.3)[k & 1], 0, k % 3 != 0)
        if t < 26: m.glow((0, .15, Z), 1.6 * g * (1 - clamp((t - HIT) / 8)), EMBER, .45)
