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
    # the aurora: three long folded curtains, each its own radius and drift, let out from the lamp. Hot hem, aqua body, half-clear violet and pink crown in uneven peaks. They tear fold by fold.
    if spread > 0 and left > 0:
        for b in range(3):
            n, E = 11, ([], [], [], [], [])
            for i in range(n + 1):
                a = tau * b / 3 + .95 + (.2 + 1.7 * spread) * i / n + t * (.006, -.005, .008)[b]; r = .9 + spread * (6.6 + 1.0 * b + (.55 if i % 2 else -.45) * (1 + .3 * sin(t * .2 + i)))
                o, y = V(cos(a), 0, sin(a)), 5.6 - .8 * spread + .55 * b * spread + .4 * sin(i * .8 + b - t * .17); k3 = (.3 + .7 * spread) * left; end = .35 + .65 * sin(pi * i / n)
                h = [-.16, 0, 1.25 + .35 * sin(i * 1.7 + b + t * .19), 0, 0]; h[3] = h[2] + 1.05 * end + .3 * sin(i * 2.6 + t * .11); h[4] = h[3] + (1.25 * end + .55 * sin(i * 2.1 + 2 * b + t * .13)) * (1 if i % 2 else .55)
                for e, q in zip(E, h): e.append(o * (r + .12 * q * k3) + V(0, y + q * k3, 0))
            def torn(up): return lambda i: (lambda g: None if g <= 0 else (unit(E[1][i] * V(1, 0, 1)) * g * .9 + V(0, up * g, 0), (1 - .6 * g) * left))(min(1, max(0, gone * 1.8 - .8 * (((b * n + i) * 8) % 33) / 33)))
            c = lambda *two: lambda i: two[(i // 2 + b) % 2]
            sheet(m, E[1], E[2], .07, lambda i: (TEAL, AQUA)[(i + b) % 2], True, (False, False), torn(-1.4)); sheet(m, E[2], E[3], .06, c(0xE0A88CF0, 0xE08C7BE6), True, (False, False), torn(.6)); sheet(m, E[3], E[4], .05, c(0xA8EE9AD8, 0xA8C58CE8), True, (False, True), torn(1.6))
            if gone < .2: sheet(m, E[0], E[1], .1, lambda i: HOT, False, (True, False))
    # who is helped: small lilies on the ground mark the ten blocks, drops of the draught fall inside them at their own pace
    if spread > .3:
        z = ease((t - 12) / 8) * (1 - gone)
        for i in range(8): a = tau * i / 8 - t * .01; z > .05 and m.gem((cos(a) * 10, .25 + .35 * z + gone, sin(a) * 10), (0, 1, 0), .24 * z, 1.0 * z, (LACE, AQUA)[i % 2], t * .08)
        for i in range(5):
            q = (t * .05 + i * .37) % 1; a, r = i * 2.6, 1.8 + (i * 1.9) % 5; z > .05 and q < .96 and m.gem((cos(a) * r, 4.4 - 4.1 * q, sin(a) * r), (0, 1, 0), .15 * z, .62 * z, AQUA if i % 3 else PINK, i, lit=False)
    m.glow(C, 1.9 * k + .2, 0xFFFFD890, .9 * k)
