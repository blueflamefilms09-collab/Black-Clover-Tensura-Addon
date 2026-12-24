"""Veil of Light (she and her allies take almost no damage): folded veils rise out of a rose calyx, close like a bud, open round her as a flower, and in the end unravel into long ribbons"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from silk_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 70, (10, 34, 61), 7.6, (1.4, 1.45, .2), -28                                # held 120 ticks in the game
ALLY = (3.4, 0, .4); FOES = ((3.4, .4),)                                                                            # the stand-in is an ALLY here
def pose(t): a, b = ease(t / 9), ease((t - 13) / 10); c = ease((t - 52) / 12); return {"arm_r": [24 + 126 * a - 80 * b - 46 * c, 6 + 20 * a + 40 * b * (1 - c), 0], "arm_l": [6 + 140 * a - 80 * b - 60 * c, 8 + 18 * a + 40 * b * (1 - c), 0]}
# one ring of veils: count, height, lengths, radius closed and open (as functions of the height 0..1), half width, colours from the foot up
VEILS = 6, 2.9, 5, lambda y: .42 + .62 * sin(pi * min(1, .12 + .88 * y)) + .04 * max(0, y - .8) / .2, lambda y: .80 + .35 * y + 1.0 * y ** 2.6, .60, (sheer(ROSE, .85), sheer(PINK, .72), sheer(BLUSH, .62), sheer(PEARL, .62), sheer(BLUSH, .75))
CALYX = 6, 1.15, 3, lambda y: .62 + .50 * sin(pi * .62 * y), lambda y: .92 + .25 * y + .62 * y ** 2, .56, (sheer(WINE, .95), sheer(ROSE, .92), sheer(PINK, .92))
SMALL = 6, 1.75, 3, lambda y: .30 + .42 * sin(pi * min(1, .15 + .85 * y)), lambda y: .55 + .20 * y + .34 * y ** 2, .40, (sheer(ROSE, .85), sheer(BLUSH, .70), sheer(PEARL, .66))
def flower(m, t, c, ring, t0, turn=0., thread=GOLD, drift=.012):
    n, H, L, shut, wide, half, cols = ring; up, op, end = ease((t - t0) / 10), ease((t - t0 - 13) / 10), clamp((t - 54) / 15)
    if up < .02 or end >= 1: return
    L = L if end <= 0 else 2 * L - 1 if L < 5 else 9            # finer lengths once the ribbons curl
    for k in range(n):
        a0 = tau * (k + turn) / n + drift * t; A, B, C = [], [], []; g = ease(end * 1.35 - .12 * (k % 3))
        for j in range(L + 1):
            y = j / L; r = shut(y) * (1 - op) + wide(y) * op; h = H * up * (y - .18 * op * y ** 3) + .04; a = a0 + .55 * (1 - op) * y; w = half * sin(pi * (.24 + .73 * y)) ** .7 * (1 - .15 * (1 - op)) * (1 + .06 * sin(t * .13 + k * 2 + 3 * y))
            o, s = (cos(a), 0, sin(a)), (-sin(a), 0, cos(a)); P = polar(c, a, r + .05 * sin(t * .16 + k * 1.7 + 4 * y) * op, h)
            if g <= 0: A.append(add(P, s, w)); C.append(add(P, o, -.24 * w)); B.append(add(P, s, -w))              # the fold runs inwards down the middle, so each veil is two slanted halves of cloth
            else:                                               # the end: each veil parts along its fold into two long ribbons that stay whole, curl, and are drawn up and away
                for q, E in ((1, A), (-1, B)):
                    ph = 6.0 * y * g + t * .16 * q + k; cu = .34 * g * (.3 + .7 * y); p = add(add(add(P, s, q * w * (.55 + .8 * g)), o, g * (.35 + .75 * y) + cu * cos(ph)), (0, g * (.25 + .75 * y) + cu * sin(ph), 0)); wd = (w * .45 * (1 - g) + .15 * g * min(1, 3.2 - 3 * y)) * (1 - fall(end)); E.append((add(p, s, wd), add(p, s, -wd)))
        if g <= 0: panel(m, A, C, cols); panel(m, C, B, cols); thread and [rim(m, e, thread, .014, L - 2) for e in (A, B)]
        else: [panel(m, [e[0] for e in E], [e[1] for e in E], [cols[min(len(cols) - 1, i * len(cols) // L)] for i in range(L)]) for E in (A, B)]
def effect(m, t):
    flower(m, t, (0, 0, 0), VEILS, 0); flower(m, t, (0, 0, 0), CALYX, 1, .5, None, .012); flower(m, t, ALLY, SMALL, 9)
    up, end = ease((t - 12) / 12), clamp((t - 54) / 14)
    for k in range(6):                                          # a pearl on the tip of every calyx leaf; at the end they drop and roll away
        op = ease((t - 14) / 10); a = tau * (k + .5) / 6 + .012 * t + .55 * (1 - op); r = CALYX[3](1) * (1 - op) + CALYX[4](1) * op + .06 + 1.1 * end; h = CALYX[1] * ease((t - 1) / 10) * (1 - .18 * op) + .08 - 1.0 * fall(end); s = .075 * up * (1 - fall(end)); s > .01 and m.cube(polar((0, 0, 0), a, r, h), s, WHITE, False)
    # one ribbon leaves her flower, runs to the ally and lies round the rim of the ally's flower: the same veil covers both
    q = ease((t - 6) / 12) * (1 - fall(end * 1.4))
    if q > .05:
        op = ease((t - 22) / 10); rr = SMALL[3](.62) * (1 - op) + SMALL[4](.62) * op + .10; a1 = pi + .12; S = (.95, .95, .12); E0 = polar(ALLY, a1, rr, 1.0); n = 6; k_ = ease((t - 13) / 9)
        P = [add(mix(S, E0, j / n * min(1, q * 1.3)), (0, .38 * sin(pi * j / n) + .04 * sin(t * .3 + j), 0)) for j in range(n + 1)]; W = [(0, .10, 0)] * (n + 1)
        P += [polar(ALLY, a1 + tau * j / 12 * k_, rr, 1.0 + .05 * sin(tau * j / 4 + t * .2)) for j in range(1, 13)] if k_ > .05 else []; W += [(0, .10, 0)] * (len(P) - n - 1)
        panel(m, [add(p, w, q) for p, w in zip(P, W)], [add(p, w, -q) for p, w in zip(P, W)], [ROSE])
    m.glow((0, 1.2, 0), 1.1 * up, 0xFFF8D8F0, .3 * (1 - end))
