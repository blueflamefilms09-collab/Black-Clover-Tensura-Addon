"""Orbit Ring Ward (guard, reach 4): the ring of her hat comes down round her with four dead stars; when it ends they are flung out"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from star_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 48, (7, 26, 41), 7.6, (0, 1.35, 0), -30
def pose(t): k = ease(t / 8); return {"arm_r": [30 + 50 * k, 8 + 14 * k, 0], "arm_l": [10 + 50 * k, 12 + 30 * k, 0]}
def effect(m, t):
    grow, end = ease(t / 10), ease((t - 34) / 12); drop = ease((t - 2) / 12); gone = clamp((t - 42) / 6)
    # two gold orbits with a gap, leaning on different axes and turning against each other; they start small at the hat and sink round her
    for k in (0, 1):
        spin, lean = (.09, -.065)[k] * t + k * 2, (.30, -.42)[k]; r = (.55 + (1.2 + .42 * k) * grow) * (1 + .75 * end); c = (0, 2.5 - (1.25 - .25 * k) * drop, 0); x, y, z = axes(spin, lean); n = 12
        for j in range(n):                                       # 12 bars of 15 places: the gap travels; at the end each bar flies off on its own
            a, b = tau * j / 15, tau * (j + 1) / 15; P = lambda q: tuple(c[i] + (x[i] * cos(q) + z[i] * sin(q)) * r for i in range(3)); p, q = P(a), P(b); mid = mix(p, q, .5); s = 1 - gone
            if s > .05: p, q = (add(mix(mid, v, s * (1 - .45 * end)), (0, 1, 0), end * (rnd(j, k) - .6) * .9) for v in (p, q)); m.bar(p, q, (.045, .032)[k], (GOLD, LILAC)[k])
    # four dead stars, each on its own height and beat; flung to the edge of the shove (4 blocks) at the end
    for k in range(4):
        a = tau * k / 4 + t * .115; r = .55 + 1.25 * grow + 2.2 * end; y = 2.75 - (1.45 + .35 * sin(k * 2.1)) * drop + .16 * sin(t * .22 + k * 1.7) - .5 * end; c = polar((0, 0, 0), a, r, y)
        dead_star(m, c, (.14 + .11 * grow) * (1 - gone), t * (.12, -.16, .2, -.1)[k] + k)
        for j in (1, 2):                                         # the trail: pale chips on the path behind it
            q = a - .2 * j - .06 * end; turned(m, polar((0, 0, 0), q, r - .3 * j * end, y), .055 * grow * (1 - gone) / j ** .5, t * .3 + j, .6, LILAC, False)
    # what a blow meets: eight thin night plates with a gold foot, standing on the circle between the stars; they tip outward when it ends
    up = ease((t - 6) / 8)
    for k in range(6):
        a = tau * k / 6 - t * .03; s = up * (1 - gone); o, w = (cos(a), 0, sin(a)), (-sin(a), 0, cos(a)); lean = .12 + 1.0 * end
        if s < .05: continue
        h = (.52, .36)[k & 1] * s; u = add((0, cos(lean), 0), o, sin(lean)); n = add((0, -sin(lean), 0), o, cos(lean)); foot = polar((0, .12, 0), a, 1.95 + 1.6 * end); c = add(foot, u, h); sc = lambda v, f: tuple(i * f for i in v)
        m.box(c, sc(w, .2), sc(u, h), sc(n, .035), INDIGO); m.box(foot, sc(w, .25), sc(u, .045), sc(n, .07), GOLD); m.gem(add(c, n, .05), u, .07, .26, PALE, 0, lit=False)
    m.glow((0, 1.4, 0), 1.1 * grow, 0xFF7A4CE0, .5 * grow * (1 - end))
