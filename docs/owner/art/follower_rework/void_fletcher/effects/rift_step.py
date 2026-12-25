"""Rift Step (movement): she folds into a tear in the night, a chain of star steps runs eight blocks ahead, and a second tear lets her out in a burst"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from starlib import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 27, (7, 13, 18), 9.4, (0, 1.5, 4.2), 42
FAR = 8.
def place(t): return 0. if t < 9 else None if t < 14 else FAR                     # sheet.py: where she stands (None = inside the rift); the server does the real move
def pose(t): return {"arm_r": [30, 10, 0], "arm_l": [-25, 10, 0], "leg_r": [28, 0, 0], "leg_l": [-28, 0, 0]}
def tear(m, z, k, t, out):
    """an upright split: a black lens you could walk round, thorns of glass along both lips (they lean with the pull), a gold hoop broken in four"""
    if k <= .02: return
    c = (0, 1.25, z); h, w = 1.7 * min(1, k * 1.4), .85 * k; P = [(cos(a) * w * (1 if abs(sin(a)) < .5 else .8), sin(a) * h) for a in (tau * i / 8 for i in range(8))]
    for s in (1, -1):                                                             # the lens: two shallow eight-sided cones back to back
        for i in range(8):
            (x0, y0), (x1, y1) = P[i], P[(i + 1) % 8]; m.face([add(c, (x0, y0, 0)), add(c, (x1, y1, 0)), add(c, (0, 0, s * .26 * k))] * 1 + [add(c, (0, 0, s * .26 * k))], VOID if i % 2 else 0xFF1E1038, ((x0 + x1) / 2 / max(w, .05) * .3, (y0 + y1) / 2 / h * .2, s))
    for i in range(10):                                                           # lips
        a = tau * i / 10 + .16; p = add(c, (cos(a) * w, sin(a) * h, 0)); L = (.42 if i % 2 else .62) * k * (1 + .12 * sin(t * .7 + i * 2)); spike(m, p, (cos(a) * 1.3, sin(a) * .8, -.8 * out), .1 * k, L, (LIT, VIO, HOT)[i % 3], pi / 4, False)
    for i in range(4):                                                            # hoop pieces, turning round the tear
        a = t * .13 * out + i * pi / 2; q = [add(c, (cos(b) * (w + .5 * k), sin(b) * (h + .28 * k), 0)) for b in (a, a + .45, a + .9)]; m.bar(q[0], q[1], .05, GOLD); m.bar(q[1], q[2], .05, GOLD)
    for i in range(5): b = t * .09 + i * 1.7; m.cube(add(c, (cos(b) * w * .5, sin(b * 1.3) * h * .55, -out * (.24 * k + .03))), .035, HOT, lit=False)      # stars in the lens
def effect(m, t):
    a = ease(t / 7) * (1 - ease((t - 10) / 6)); b = ease((t - 9) / 5) * (1 - ease((t - 19) / 7))
    tear(m, .75, a, t, 1); tear(m, FAR - .75, b, t, -1)
    for i in range(6):                                                            # star steps: five-sided-looking plates of dark glass, each lights as she passes under it and then drops
        z = 1.7 + i * .92; t0 = 7 + i * 1.0; k = ease((t - t0) / 3); drop = clamp((t - t0 - 7) / 7); x = .28 * (1 if i % 2 else -1); y = .55 + .75 * sin(pi * (i + .5) / 6) - drop * drop * .9
        if k > 0 and drop < 1:
            q = (x, y, z); star(m, q, .6 * k * (1 - drop), t * .12 * (1 if i % 2 else -1) + i, (-.35, 1, .3))
            if i < 5 and drop == 0: n = .28 * (-1 if i % 2 else 1); line(m, q, (n, .55 + .75 * sin(pi * (i + 1.5) / 6), z + .92), .03, LIT, ease((t - t0 - 1) / 2))
    if 9 <= t < 15: p = 1.2 + (FAR - 2.2) * (t - 9) / 6; arrow(m, (0, 1.35, p + .8), (0, .02, 1), 1.9, 1, HOT); spike(m, (0, 1.35, p - .9), (0, 0, -1), .16, 2.2, fade(VIO, .7), pi / 4, False)      # what is seen of her in between
    k = clamp((t - 14) / 12)
    if 0 < k < 1:                                                                 # the exit dazzles 1.5 blocks round her
        shards(m, (0, 1.1, FAR), .6 + 1.1 * ease(k), 14, .75 * (1 - k), 2, (VOID, LIT, HOT)); m.ring((0, .12, FAR), (0, 1, 0), .3 + 1.2 * ease(k), .1 * (1 - k), LIT, 12, lit=False)
    if a > .05: m.glow((0, 1.25, .75), 1.1 * a, VIO, .8)
    if b > .05: m.glow((0, 1.25, FAR - .75), 1.1 * b, VIO, .8)
