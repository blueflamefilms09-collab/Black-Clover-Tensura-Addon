"""Rift Step (movement): the night tears open behind her, she drops back into it, an arrow runs eight blocks over panes of torn night, and a second tear lets her out"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from starlib import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 27, (7, 13, 18), 9.2, (.3, 1.4, 4.0), 36
FAR = 8.; CLOTH, INNER, SKYV = 0xFF2A1B4A, 0xFF6A35B8, 0xFF0C0618                     # its own second material: torn night, a black cloth with a violet inside
def place(t): return 0. if t < 9 else None if t < 14 else FAR                     # sheet.py: where she stands (None = inside the rift); the server does the real move
def pose(t): return {"arm_r": [30, 10, 0], "arm_l": [-25, 10, 0], "leg_r": [28, 0, 0], "leg_l": [-28, 0, 0]}
RIM = [(.16, 1.62), (.30, .98), (.10, .66), (.62, .22), (.26, -.18), (.56, -.62), (-.12, -1.34), (-.26, -.80), (-.56, -.52), (-.24, .02), (-.70, .40), (-.20, .86)]
def tear(m, z, k, t, seed):
    """a jagged split you look into: a thick torn lip, walls that run back into the dark, a black floor with stars at different depths, loose flaps, and one broken gold ring round it"""
    if k <= .03: return
    w, h = k * (.35 + .65 * k), min(1, k * 1.35); c = (.8, 1.8, z); D = .42 * k
    P = [add(c, (x * w * 1.25, y * h, 0)) for x, y in RIM]; I = [add(c, (x * w * 1.08, y * h * .9, -D)) for x, y in RIM]; n = len(P); b = add(c, (0, 0, -D))
    for i in range(n):
        j = (i + 1) % n; mid = mix(P[i], P[j], .5); inw = norm(sub(c, mid)); e = sub(P[j], P[i]); nr = norm((-e[1], e[0], 0)); nr = nr if nr[0] * inw[0] + nr[1] * inw[1] > 0 else tuple(-v for v in nr)
        m.face([P[i], P[j], I[j], I[i]], (0xFF2E1760, 0xFF1F0F44)[i % 2], nr, False); m.face([P[i], P[j], I[j], I[i]], CLOTH, tuple(-v for v in nr))                          # wall inside, hull outside
        o0, o1 = add(P[i], norm(sub(P[i], c)), .13 * k), add(P[j], norm(sub(P[j], c)), .13 * k); m.face([P[i], P[j], add(o1, (0, 0, .07)), add(o0, (0, 0, .07))], (LIT, INNER, VIO)[i % 3], (nr[0], nr[1], 2), False)      # lip: bright cut face ...
        m.face([add(o0, (0, 0, .07)), add(o1, (0, 0, .07)), add(o1, (0, 0, -.12)), add(o0, (0, 0, -.12))], CLOTH, tuple(-v for v in nr))                                                                         # ... and its thickness
        if i % 2 == 0: m.face([b, I[i], I[j], I[(i + 2) % n]], SKYV, (0, 0, 1), False)
        if i % 3 == 1: q = add(add(P[i], norm(sub(P[i], c)), .42 * k), (.05 * sin(t * .5 + i), .05 * cos(t * .4 + i), .30 * k)); m.face([P[i], mix(P[i], P[j], .8), q, q], INNER, (nr[0], nr[1], 1), False); m.face([P[i], mix(P[i], P[j], .8), q, q], CLOTH, (-nr[0], -nr[1], -1))      # flaps folded out
    for i, (x, y, q) in enumerate(((.1, 1.1, .8), (-.3, .4, .5), (.3, .2, .75), (0, -.2, .85), (.2, -.65, .45), (-.12, -.9, .6), (.0, .65, .9))): m.cube(add(c, (x * w, y * h, -D * q)), (.055, .038)[i % 2] * k, HOT if i % 2 else LIT, lit=False)
    for i in range(16):                                                           # one ring, broken at two places, turning as a whole
        if i in (4, 5): continue
        g = lambda q: add(c, (cos(q) * 1.18 * w, sin(q) * 1.74 * h, .22)); a = tau * i / 16 + t * .035 * seed; m.bar(g(a), g(a + tau / 16 * (.5 if i == 3 else 1.03)), .045, GOLD)
def effect(m, t):
    a = ease(t / 6) * (1 - ease((t - 11) / 6)); b = ease((t - 9) / 5) * (1 - ease((t - 19) / 7)); tear(m, -1.1, a, t, 1); tear(m, FAR - 1.2, b, t, -1)
    for i in range(6):                                                            # steps: panes of torn night, a lit cut edge on each; they tip over and fall behind her
        z = .7 + i * 1.02; t0 = 7 + i; k = ease((t - t0) / 3); drop = clamp((t - t0 - 6) / 7); s = 1 if i % 2 else -1; y = .5 + .6 * sin(pi * (i + .5) / 6) - drop * drop * 1.1
        if k > 0 and drop < 1 and y > .05: r = .34 * k * (1 - drop * .6); u = drop * 1.4 * s; x = (cos(u), sin(u), .25 * s); m.box((.26 * s, y, z), tuple(v * r for v in x), tuple(v * .035 for v in (-sin(u), cos(u), 0)), (-.25 * s * r * .8, 0, r * .8), CLOTH); m.box((.26 * s, y + .04, z), tuple(v * r * .7 for v in x), (0, .012, 0), (-.05 * s, 0, r * .16), LIT, lit=False)
    if 9 <= t < 15: p = .9 + (FAR - 2.2) * (t - 9) / 6; arrow(m, (.45, 1.44, p + .8), (0, 0, 1), 1.9, 1, TIP); spike(m, (.45, 1.44, p - .9), (0, 0, -1), .13, 2.2, FIRE, pi / 4)      # what is seen of her in between
    k = clamp((t - 14) / 12)
    if 0 < k < 1:                                                                 # the exit dazzles 1.5 blocks round her: short thorns stand up out of the ground at that distance, scraps of cloth fly
        q = ease(k * 4) * (1 - ease((k - .55) / .45))
        for i in range(9): e = tau * i / 9 + .3; L = (.72 if i % 3 == 0 else .42) * q; L > .03 and spike(m, (cos(e) * 1.5, 0, FAR + sin(e) * 1.5), (cos(e) * .45, 1, sin(e) * .45), .13 * q, L, RAY if i % 3 == 0 else NIGHT, e)
        tumble(m, (0, 1.1, FAR), .7 + 1. * ease(k), 7, .34 * (1 - k), 2, (CLOTH, INNER, CLOTH, LIT))
    if a > .05: m.glow((.8, 1.7, -1.5), 1. * a, VIO, .5)
    if b > .05: m.glow((.8, 1.7, FAR - 1.6), 1. * b, VIO, .5)
