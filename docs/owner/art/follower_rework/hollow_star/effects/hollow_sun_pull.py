"""Hollow Sun Pull (Ultimate, reach 24, radius 12): a black sun opens, drags the field into itself, then falls in and breaks"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from star_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 96, (12, 50, 80), 30, (0, 5.2, 10), 122
C, R = (0, 6.2, 15), 12.
def pose(t): k = ease(t / 12); c = ease((t - 66) / 6); return {"arm_r": [30 + 60 * k + 40 * c, 10, 0], "arm_l": [10 + 70 * k, 16, 0]}
def effect(m, t):
    grow, shrink, burst = ease(t / 20), fall((t - 62) / 10), ease((t - 72) / 18); r = 2.7 * grow * (1 - .93 * shrink); gone = clamp((t - 84) / 12)
    if burst <= 0:                                               # the hole, the thin hot edge behind it, the seam of light that is left in it
        m.ball(C, r * 1.07, LILAC, 1, 1, 1, 18); m.ball(C, r, VOID, 1, 1, 3, 16)
    else: gold_star(m, C, 3.2 * (1 - burst), t * .1, PALE)      # what was inside: one last true star
    # the disc: three belts of slabs, inner ones faster, all in one leaning plane; it pulls tight with the sun
    x, y, z = axes(.5, .34); open_ = ease((t - 6) / 16) * (1 - .8 * shrink)
    if burst < .02:
        for b, (n, rad, w, h, col, sp, unlit) in enumerate(((8, 3.5, .34, .10, PALE, .13, 1), (10, 4.4, .42, .15, VIOLET, .085, 1), (12, 5.6, .46, .19, INDIGO, .05, 0))):
            for k in range(n):
                q = tau * k / n + t * sp; e = tuple(x[i] * cos(q) + z[i] * sin(q) for i in range(3)); s = tuple(-x[i] * sin(q) + z[i] * cos(q) for i in range(3)); l = rad * open_ * pi / n * (.62 + .25 * rnd(k, b))
                if open_ > .05: m.box(add(C, e, rad * open_), tuple(v * w * open_ for v in e), tuple(v * h for v in y), tuple(v * l for v in s), col, not unlit)
    # her broken gold halo stands behind it, and turns the other way; it breaks outward with the burst
    hx, hy, hz = axes(-1.35, -.12); hr = 6.7 * grow * (1 - .25 * shrink) + 4.5 * burst
    for k in range(11):
        a0 = tau * k / 14 - t * .03; P = lambda q: tuple(C[i] + (hx[i] * cos(q) + hy[i] * sin(q)) * hr for i in range(3)); p, q = P(a0), P(a0 + tau / 14); mid = mix(p, q, .5); s = (1 - .55 * burst) * (1 - gone)
        if s > .04 and grow > .1: m.bar(mix(mid, p, s), mix(mid, q, s), .12, GOLD, False)
        if k % 4 == 1: dead_star(m, p, (.45 * grow) * (1 - gone), t * .08 + k, 1)
    # the pull: stones and light torn from the ground circle, spiralling up and in, each on its own time
    for k in range(12):
        u = (t * (.024 + .008 * rnd(k)) + rnd(k, 3)) % 1.; v = fall(u); a = tau * k / 12 + 1.7 * v + .012 * t; p = lambda v, a: polar((C[0], 0, C[2]), a, R * (1 - v) + 2.4 * v, .15 + (C[1] - .15) * v ** 1.5)
        s = grow * (1 - clamp((t - 58) / 12)) * (1 - .6 * v) * clamp(u * 8)
        if s < .04: continue
        if k % 3: turned(m, p(v, a), .26 * s, t * .15 + k, .6, (ASH, DEAD)[k & 1])
        else: m.bar(p(v, a), p(min(1, v + .09 + .1 * v), a + .22), .07 * s, LILAC, False)
    # where it reaches: twelve dead stones on the 12-block circle; they lean in while it pulls and are thrown back at the end
    for k in range(12):
        a = tau * k / 12; lean = .75 * grow * (1 - burst) - .9 * burst; o = (-cos(a), 0, -sin(a)); u = add((0, cos(lean), 0), o, sin(lean)); s = ease((t - k * .5) / 8) * (1 - gone); base = polar((C[0], 0, C[2]), a, R + 1.2 * burst, .3)
        if s > .05: m.gem(add(base, u, .35 * s), u, .28 * s, 1.5 * s, (INDIGO, GOLD)[k % 3 == 0], a)
    if burst > 0:                                                # the break: the shell of the sun goes out in plates, a thick ring runs to the edge of the hit area
        m.ring((C[0], .5, C[2]), (0, 1, 0), 1 + (R - 1) * burst, .30 * (1 - gone), VIOLET, 20, False)
        for k in range(14): a = tau * k / 14 + .1; h = (2.6 + 1.6 * rnd(k)) * (1 - gone) * clamp(burst * 3); m.gem(polar((C[0], 0, C[2]), a, .6 + (R - .6) * burst, .35 * h), (cos(a) * .7, 1, sin(a) * .7), .24 * (1 - gone) + .01, h + .02, (GOLD, LILAC, INDIGO)[k % 3], a, k % 3 == 2)      # the ring wears a crown of light that leans outward
        for k in range(12):
            h = 1 - 2 * (k + .5) / 12; a = k * 2.4; w = sqrt(1 - h * h); d = (cos(a) * w, h, sin(a) * w); c = add(C, d, .8 + (5.5 + 2 * rnd(k)) * burst); s = (1 - gone) * (1 - .3 * burst); c = (c[0], max(.3, c[1] - 2.6 * burst ** 2), c[2])
            if s > .04: turned(m, c, (1.0 * s, 1.0 * s, .2 * s), a + t * .12, h + t * .05, VOID if k % 2 else NIGHT); turned(m, add(c, d, -.2 * s), (.8 * s, .8 * s, .16 * s), a + t * .12, h + t * .05, VIOLET, False)
    m.glow(C, (3.0 * grow * (1 - .5 * shrink)) if burst <= 0 else 3.4 * (1 - burst) + .1, 0xFF8A5AF0, .7 * grow * (1 - burst))
