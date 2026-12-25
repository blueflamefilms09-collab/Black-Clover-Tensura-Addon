"""Avalanche Fall (Canyon Heart, strongest active): a canyon ledge locks together overhead, cracks, and comes down block by block"""
import os, sys; sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "source"))
from stonefx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 46, (11, 18, 32), 17.5, (0, 2.6, 5.2), -58
Z, R, TOP, HIT = 7.6, 6.0, 5.6, 16      # the spot (12 blocks away at most in the game), the real hit radius, height of the ledge, the tick the keystone lands = the damage tick
# the ledge: (ring radius, angle, half sizes, tick it starts to fall)
LEDGE = [(0, 0, (1.15, .75, 1.05), HIT - 5)] + [(2.15, k * tau / 6 + .2, (.95 + .2 * rnd(k), .5 + .22 * rnd(k, 1), .85 + .2 * rnd(k, 2)), 12 + k * .8) for k in range(6)] + [(4.0, k * tau / 9, (.8 + .25 * rnd(k, 3), .36 + .2 * rnd(k, 4), .7 + .3 * rnd(k, 5)), 14 + (k * 4 % 9) * .8) for k in range(9)]
SPIN = lambda k: ((rnd(k, 6) - .5) * 1.6, (rnd(k, 7) - .5) * 1.8, (rnd(k, 8) - .5) * 1.4)

def pose(t): k = out(t / 8); d = out((t - 12) / 4); return {"arm_r": [30 + 140 * k - 95 * d, 8, 0], "arm_l": [34, 20, 0]}

def effect(m, t):
    # 1 the warning: standing cobbles run round the true edge of the hit area, and sink again at the end
    end = clamp((t - 34) / 10)
    for k in range(20):
        a = k * tau / 20; h = (.20 + .16 * rnd(k)) * out((t - k * .3) / 4) * (1 - end); block(m, (cos(a) * R, h, Z + sin(a) * R), (.2, h, .15), STONES[k % 3], -a, 0, (rnd(k, 1) - .5) * .4)
    # 2 the ledge: blocks fly up out of the ground and lock into one shelf; ember shows in the joints; then each drops on its own tick
    for k, (r, a, h, go) in enumerate(LEDGE):
        up = out((t - k * .25) / 9); f = fall((t - go) / 5); p, q, w = SPIN(k); rise = TOP * up * (1 - f); rest = h[1] * .55 if k else h[1] * .7
        broke = clamp((t - 27 - rnd(k) * 5) / 11); y = rest + rise + (0 if k else .5 * up * (1 - f)); wide = r + (1 - up) * 1.2 + f * .5 * (r > 0)
        c = np.array((cos(a) * wide, y, Z + sin(a) * wide)); s = .35 + .65 * up
        if broke <= 0:
            block(m, c, [v * s for v in h], STONES[k % 3], a + p * f, q * f, w * f); b = axes(a + p * f, q * f, w * f)[1]; block(m, c + b * h[1] * s * (.3, -.2)[k & 1], (h[0] * s * 1.03, h[1] * s * .17, h[2] * s * 1.03), CLAY, a + p * f, q * f, w * f)
        else:                                                                     # 4 every block falls apart into two halves that slide off, shrink and sink
            for e in (-1, 1): block(m, c + np.array((cos(a + e * 1.4), -.3 * broke, sin(a + e * 1.4))) * (.35 + .8 * broke), [v * .58 * (1 - broke) for v in h], (PALE, SHADE)[e > 0], a + p + e * broke, q + e * broke * 1.5, w)
        if k < 7 and f <= 0 and up > .5: m.gem(c - (0, h[1] + .35, 0), (0, -1, 0), .42 * up, 1.5 * up, SHADE, a)          # teeth of rock under the ledge
        if 0 < k < 7 and up > .85 and t < 12:                                                              # joints
            j, g = (cos(a + .52), sin(a + .52)), out((t - 8) / 4); m.bar((j[0] * .9, TOP + .55, Z + j[1] * .9), (j[0] * (.9 + 3.4 * g), TOP + .40, Z + j[1] * (.9 + 3.4 * g)), .07, HOT if k & 1 else EMBER, lit=False)
    # 3 the hit: ember cracks run from the keystone to the edge, a low wall of rubble rolls outward, clods jump
    if t >= HIT:
        g, late = out((t - HIT) / 5), 1 - clamp((t - 28) / 9)
        for k in range(7):
            a = k * tau / 7 + .35; b = a + (.16, -.13)[k & 1]; w = .10 * late
            if w > .01: m.bar((cos(a) * .9, .04, Z + sin(a) * .9), (cos(b) * 3.2 * g, .05, Z + sin(b) * 3.2 * g), w, HOT, lit=False); m.bar((cos(b) * 3.2 * g, .05, Z + sin(b) * 3.2 * g), (cos(a) * 5.7 * g, .04, Z + sin(a) * 5.7 * g), w * .7, EMBER, lit=False)
        roll = out((t - HIT) / 12)
        for k in range(16):
            a = k * tau / 16 + .1; d = 1.6 + 4.1 * roll; s = (.26 + .2 * rnd(k, 9)) * (1 - clamp((t - 30) / 9)); block(m, (cos(a) * d, s * .8 + .25 * abs(sin(t * .7 + k)) * (1 - roll), Z + sin(a) * d), (s, s * .8, s), STONES[k % 4], a, t * .22 + k, 0)
        x = (t - HIT) / 14
        for k in range(12):
            a = k * 2.4; v = .7 + .5 * rnd(k, 3); y = 6.2 * v * x - 8.6 * x * x
            if y > 0: d = 1 + 4.2 * x * v; block(m, (cos(a) * d, y, Z + sin(a) * d), (.11 + .06 * rnd(k),) * 3, DUST if k % 3 else HOT, a + t * .5, t * (.4, -.3)[k & 1], 0, k % 3 != 0)
        if t < 26: m.glow((0, .15, Z), 1.3 * g * (1 - clamp((t - HIT) / 8)), EMBER, .45)
