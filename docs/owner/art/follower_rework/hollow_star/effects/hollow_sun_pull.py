"""Hollow Sun Pull (Ultimate, reach 24, radius 12): a black sun opens, drags the field into itself, then falls in and breaks"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from star_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 96, (12, 50, 80), 30, (0, 5.4, 10), 122
C, R = (0, 6.2, 15), 12.
def pose(t): k = ease(t / 12); c = ease((t - 66) / 6); return {"arm_r": [30 + 60 * k + 40 * c, 12, 0], "arm_l": [10 + 70 * k, 16, 0]}
def effect(m, t):
    grow, shrink, burst = smooth(t / 26), fall((t - 62) / 10), ease((t - 72) / 18); r = 2.8 * grow * (1 - .93 * shrink); gone = clamp((t - 84) / 12)
    if burst <= 0: away = norm(add(C, tuple(m.eye), -1)); far = sqrt(sum((C[i] - m.eye[i]) ** 2 for i in range(3))); m.ball(add(C, away, r), r * (1.05 + r / far), LILAC, 1, 1, 1, 16); m.ball(C, r, VOID, 1, 1, 2, 16)      # the hole, and the thin hot edge a little behind it
    else: gold_star(m, C, 2.6 * (1 - burst), t * .1, PALE)                                           # what was inside: one last true star
    # the disc: three belts of slabs, inner ones faster, all in one leaning plane. It pulls tight with the sun and is thrown wide by the break, still in its plane
    x, y, z = axes(.5, .34); open_ = smooth((t - 5) / 19) * (1 - .8 * shrink) if burst <= 0 else .2 + 1.35 * burst; fat = open_ if burst <= 0 else (1 - gone)
    for b, (n, rad, w, h, col, sp) in enumerate(((6, 3.6, .36, .12, PALE, .13), (8, 4.5, .44, .17, VIOLET, .085), (9, 5.7, .50, .21, INDIGO, .05))):
        for k in range(n):
            q = tau * k / n + t * sp; e = tuple(x[i] * cos(q) + z[i] * sin(q) for i in range(3)); s = tuple(-x[i] * sin(q) + z[i] * cos(q) for i in range(3)); l = rad * pi / n * (.66 + .24 * rnd(k, b)) * min(open_, 1) * (1 if burst <= 0 else fat)
            if open_ > .05 and fat > .05: m.box(add(C, e, rad * open_), mul(e, w * min(1, fat)), mul(y, h * min(1, fat)), mul(s, l), col, b == 2)
    # her broken gold halo stands behind it and turns the other way. It is drawn on link by link, and at the break it snaps into its links, which tumble outward
    hx, hy, hz = axes(-1.35, -.12); hr = 6.9 * smooth(t / 18) * (1 - .22 * shrink) + 3.6 * burst; n = 11
    for k in range(n):
        a = tau * (k + .5) / 14 - t * .025; o = tuple(hx[i] * cos(a) + hy[i] * sin(a) for i in range(3)); d = tuple(-hx[i] * sin(a) + hy[i] * cos(a) for i in range(3)); c = add(C, o, hr); w = 2.2 * burst * (rnd(k, 4) - .5); d = tuple(d[i] * cos(w) + (o[i] * .7 + hz[i] * .7) * sin(w) for i in range(3)); half = hr * tau / 28 * (1 - .42 * burst) * (1 - gone); half = min(half, 1.5)
        c = (c[0], max(.4, c[1] - 1.4 * burst ** 2), c[2])
        if k < t * .75 and half > .05: m.bar(add(c, d, -half), add(c, d, half), (.17 + .12 * burst) * (1 - .6 * gone), GOLD, False)
        if k % 4 == 1 and k < t * .75: dead_star(m, add(add(C, o, hr + .5 * burst), (0, -1, 0), 1.2 * burst), .55 * min(1, hr / 5) * (1 - gone), t * .08 + k, False)
    # the pull: four curved streams from the 12-block edge into the disc, stones and light in turn, each block following the one before it
    draw = smooth((t - 13) / 20); stop = clamp((t - 56) / 14)
    for j in range(4 if burst <= 0 and draw > .02 else 0):
        N = 7
        def way(v): return polar((C[0], 0, C[2]), tau * j / 4 + .5 + 2.1 * v + .02 * t, R * .98 * (1 - v) + 4.6 * v, .35 + (C[1] - 1.1) * v ** 1.7)
        for k in range(N):
            v = (k + (t * .10) % 1.) / N
            if v > draw * 1.05 or v < stop: continue
            a, b = way(max(0, v - .062)), way(min(1, v + .062)); d = mul(add(b, a, -1), .5); w = norm(cross(d, (0, 1, 0))); u = norm(cross(w, d)); s = (1 - .55 * v) * clamp(v * 9) * clamp((1 - v) * 9 + .3)
            if (k + int(t * .10)) % 2: m.box(mix(a, b, .5), mul(d, .72), mul(w, .46 * s), mul(u, .40 * s), (DEAD, ASH)[j & 1])
            else: m.box(mix(a, b, .5), mul(d, .98), mul(w, .26 * s), mul(u, .20 * s), (LILAC, VIOLET)[j & 1], False)
    # where it reaches: nine dead stones on the 12-block circle; they lean in while it pulls and are thrown back at the end
    for k in range(9):
        a = tau * k / 9 + .2; lean = .75 * grow - 1.6 * burst; o = (-cos(a), 0, -sin(a)); u = add((0, cos(lean), 0), o, sin(lean)); s = ease((t - k * .6) / 9) * (1 - gone); base = polar((C[0], 0, C[2]), a, R + 1.0 * burst)
        if s > .05: h = .62 * s; m.box(add(base, u, h * .9), mul(add(mul(o, cos(lean)), (0, -sin(lean), 0)), .24 * s), mul(u, h), mul((-sin(a), 0, cos(a)), .34 * s), (INDIGO, GOLD, ASH)[k % 3])
    if burst > 0:                                                # the break: the ground wave is a raised ring of uneven blocks with a gap, the shell goes out in bent plates that are still lit inside
        broken_ring(m, (C[0], 0, C[2]), 1.5 + (R - 1.7) * burst, 13, 2, 1.1, .34 * (1 - gone), .75 * (1 - .4 * burst) * (1 - gone), VIOLET, alt=INDIGO)
        for k in range(8):
            h = 1 - 2 * (k + .5) / 8; a = k * 2.4 + t * .015; w = sqrt(1 - h * h); d = (cos(a) * w, h, sin(a) * w); s = (1 - gone) * 1.25; c = add(C, d, 1.6 + 4.6 * burst); c = (c[0], max(1., c[1] - 2.0 * burst ** 2), c[2])
            if s < .05: continue
            e = norm(cross(d, (0, 1, .01))); f = cross(e, d); far = tuple(-i for i in d)
            for g in (-1, 1):                                    # two panels that meet at an angle: outside night, inside lilac light, every edge violet
                p = [add(c, e, -s * .9), add(c, e, s * .9), add(add(add(c, e, s * .6), f, g * s), d, -.45 * s), add(add(add(c, e, -s * .6), f, g * s), d, -.45 * s)]; slab(m, p if g > 0 else p[::-1], norm(add(d, f, .42 * g)), .30 * s, NIGHT, VIOLET, LILAC)
    m.glow(C, (3.0 * grow * (1 - .5 * shrink)) if burst <= 0 else 3.4 * (1 - burst) + .1, 0xFF8A5AF0, .6 * grow * (1 - burst))
