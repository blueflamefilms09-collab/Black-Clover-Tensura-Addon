"""Aurora Borealis Blessing: her lantern becomes the lamp of the sky, the aurora hangs round everyone it heals (10 blocks)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from aurora_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 52, (9, 28, 45), 24, (0, 3.9, 0), -28

def pose(t): k = ease(t / 8) * (1 - ease((t - 42) / 10)); return {"arm_r": [30 + 130 * k, 16, 0]}

def effect(m, t):
    rise, spread, gone = ease(t / 12), ease((t - 8) / 14), ease((t - 38) / 14); k = rise * (1 - gone); left = min(1, max(0, (DURATION - t) / 9))      # left: what is torn off shrinks to nothing in the last 9 ticks
    C = V(-.3 * (1 - rise), 2.1 + 2.7 * rise + .12 * sin(t * .15), .5 * (1 - rise))
    # the lamp: lit heart, six gold posts turning one way, roof and foot, eight-sided hoops the other way
    s = .25 + 1.0 * rise * (1 - .5 * gone); left > 0 and m.ball(C, s * .52 * (1 - gone) + .02, 0xFFFFF0C0, 1, 1, 2, 10)
    for i in range(6 if left > 0 else 0):
        a = t * .05 + tau * i / 6; o = V(cos(a), 0, sin(a)) * s * (.8 + 1.6 * gone); m.bar(C + o + V(0, -s * .8, 0), C + o * .92 + V(0, s * .8, 0), .07 * s * left * (1 - gone) + .004, GOLD)
    left > 0 and m.gem(C + V(0, s * (1.25 + gone), 0), (0, 1, 0), s * .95 * left * (1 - .7 * gone), s * 1.1 * left, GOLD, t * .05); left > 0 and m.ring(C + V(0, -s * .85, 0), (0, 1, 0), s * (.85 + gone), .09 * s * left, GOLD, 8)
    # the aurora: three long folded curtains, each its own radius and drift, let out from the lamp. Hot hem, aqua body, half-clear violet and pink crown. They tear fold by fold.
    if spread > 0 and left > 0:
        for b in range(3):
            P, n = [], 7
            for i in range(n + 1): a = tau * b / 3 + (.25 + 1.75 * spread) * i / n + t * (.012, -.009, .016)[b]; r = .9 + spread * (6.6 + 1.1 * b + (.75 if i % 2 else -.45) * (1 + .25 * sin(t * .2 + i))); P.append(V(cos(a) * r, 5.4 - .9 * spread + .55 * b * spread + .35 * sin(i * .9 + b - t * .17), sin(a) * r))
            for i in range(n):
                f = b * n + i; g = min(1, max(0, gone * 1.8 - .8 * ((f * 8) % 21) / 21)); o = unit((P[i] + P[i + 1]) / 2 * V(1, 0, 1)); c = (P[i] + P[i + 1]) / 2 + o * g * .9; d = (P[i + 1] - P[i]) / 2 * (1 - .6 * g) * left; up = V(0, 1, 0) + o * .16; nn = unit(np.cross(d, up)) * .1
                tall = (1.05 + .4 * sin(i * 1.9 + b + t * .19)) * (.35 + .65 * spread) * (1 - .55 * g) * left; crown = tall * (.62 + .3 * sin(i * 2.6 + t * .11))
                m.box(c + up * (tall - 1.6 * g), d, up * tall, nn, (TEAL, AQUA)[f % 2]); m.box(c + up * (2 * tall + crown + 1.5 * g), d * .97, up * crown, nn * .8, ((VIOLET, PINK)[(i // 2 + b) % 2] & 0xFFFFFF) | 0xC8000000)
                if g < .4: m.box(c - V(0, .09, 0), d * 1.01, V(0, .1, 0), nn * 1.4, HOT, lit=False)
    # who is helped: small lilies on the ground mark the ten blocks, drops of the draught fall inside them at their own pace
    if spread > .3:
        z = ease((t - 12) / 8) * (1 - gone)
        for i in range(8): a = tau * i / 8 - t * .01; z > .05 and m.gem((cos(a) * 10, .25 + .35 * z + gone, sin(a) * 10), (0, 1, 0), .24 * z, 1.0 * z, (LACE, AQUA)[i % 2], t * .08)
        for i in range(5):
            q = (t * .05 + i * .37) % 1; a, r = i * 2.6, 1.8 + (i * 1.9) % 5; z > .05 and q < .96 and m.gem((cos(a) * r, 4.4 - 4.1 * q, sin(a) * r), (0, 1, 0), .15 * z, .62 * z, AQUA if i % 3 else PINK, i, lit=False)
    m.glow(C, 1.9 * k + .2, 0xFFFFD890, .9 * k)
