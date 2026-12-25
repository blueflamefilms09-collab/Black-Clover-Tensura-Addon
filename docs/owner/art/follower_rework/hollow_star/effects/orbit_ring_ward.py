"""Orbit Ring Ward (guard, reach 4): the ring of her hat comes down round her, six curved night plates stand up and four dead stars guard the gaps; when it ends all is flung out"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from star_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 48, (7, 26, 41), 8.0, (0, 1.35, 0), -30
SIGN = (((-.30, .38), (.05, .58), (.30, .42), (-.02, .80)), ((0, 1), (1, 2), (1, 3)))                    # the constellation on every plate: sideways, up; links
def pose(t): k = ease(t / 8); return {"arm_r": [30 + 50 * k, 8 + 6 * k, 0], "arm_l": [10 + 50 * k, 12 + 30 * k, 0]}
def effect(m, t):
    grow, end = ease(t / 10), ease((t - 34) / 12); drop = smooth(t / 12); gone = clamp((t - 42) / 6); turn = t * .02
    # two broken gold rings: the inner one comes down from the hat to her hips, the outer one rises from the ground and holds the plates; they turn against each other, clear of face, staff and hat
    for k in (0, 1):
        spin, lean = (.07, -.05)[k] * t + k * 2, (.10, -.05)[k]; r = (1.05 + .45 * grow, 1.4 + 1.25 * grow)[k] * (1 + (1.1, .42)[k] * end); c = (0, (2.55 - 1.65 * drop, .12 + .42 * grow)[k], 0); x, y, z = axes(spin, lean); n = (7, 9)[k]; full = n + 1.6
        for j in range(n):
            a = tau * j / full; P = lambda q: tuple(c[i] + (x[i] * cos(q) + z[i] * sin(q)) * r for i in range(3)); p, q = P(a), P(a + tau / full * .97); mid = mix(p, q, .5); s = 1 - gone
            if s > .05: p, q = (add(mix(mid, v, s * (1 - .45 * end)), (0, 1, 0), end * (rnd(j, k) - .5) * .8) for v in (p, q)); m.bar(p, q, (.065, .085)[k], GOLD, k == 1)
    # six night plates on one circle, chest high, each bent round her, with a gold foot and head and a constellation standing out of its front
    up = smooth((t - 3) / 11); rad = 2.15 + 1.75 * end
    for k in range(6):
        a = tau * k / 6 + turn; s = up * (1 - gone); lean = .05 + 1.05 * end
        if s < .05: continue
        h = 1.42 * s; o, w = (cos(a), 0, sin(a)), (-sin(a), 0, cos(a)); u = add((0, cos(lean), 0), o, sin(lean)); n = add((0, -sin(lean), 0), o, cos(lean)); foot = polar((0, .10 + .3 * sin(pi * end), 0), a, rad); at = lambda i, j, d=0.: tuple(foot[q] + w[q] * i * s + u[q] * j * h + n[q] * (d - .42 * abs(i) * s) for q in range(3))
        for g in (-1, 1): slab(m, [at(0, 0), at(g * .52, .04), at(g * .52, .90), at(0, 1)], norm(add(n, w, .42 * g)), .10, INDIGO, GOLD, NIGHT)
        if m.eye[0] * n[0] + m.eye[1] * n[1] + m.eye[2] * n[2] > sum(foot[i] * n[i] for i in range(3)):       # the relief only when its side can be seen
            q = [at(i, j, .15) for i, j in SIGN[0]]
            for i, c in enumerate(q): m.box(c, mul(norm(add(w, u)), .065 * s), mul(norm(add(u, w, -1)), .065 * s), mul(n, .09), PALE, False)
            for i, j in SIGN[1]: b = add(q[j], q[i], -1); m.face([add(q[i], cross(norm(b), n), .022), add(q[i], cross(norm(b), n), -.022), add(q[j], cross(norm(b), n), -.022), add(q[j], cross(norm(b), n), .022)], LILAC, n, False)
    # four dead stars in the gaps between the plates, each on its own height and beat; flung to the edge of the shove (4 blocks) at the end
    for k in range(4):
        a = tau * ((0, 1, 3, 4)[k] + .5) / 6 + turn; r = .75 + 1.45 * grow + 2.0 * end; y = 2.5 - 1.55 * drop + .16 * sin(t * .22 + k * 1.7) + .35 * sin(pi * end); dead_star(m, polar((0, 0, 0), a, r, y), (.15 + .10 * grow) * (1 - gone), t * (.12, -.16, .2, -.1)[k] + k, True)
        if gone < .9: turned(m, polar((0, 0, 0), a, r - .30 - .5 * end, y - .38), .06 * grow * (1 - gone), t * .3 + k, .6, LILAC, False)        # a chip that trails behind it
    m.glow((0, 1.2, 0), 1.1 * grow, 0xFF7A4CE0, .4 * grow * (1 - end))
