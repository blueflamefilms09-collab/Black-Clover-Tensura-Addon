"""Galaxy Rain (Ultimate, reach 22, radius 12): a galaxy cracks in two over the field and its stars fall out"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from star_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 92, (14, 46, 76), 29, (0, 7.0, 10), 152
C, R = (0, 11.0, 15), 12.
def pose(t): k = ease(t / 12); return {"arm_r": [30 + 125 * k, 12, 0], "arm_l": [10 + 130 * k, 22, 0]}
def effect(m, t):
    grow, crack, end = ease(t / 18), ease((t - 20) / 6), ease((t - 66) / 22); x, y, z = axes(0, .80)      # it leans, so she and her foes look into its face
    # it breaks along one line: every part sits on one of two halves that slide apart and tip
    def place(px, pz, h=0.):
        side = 1 if px > .55 * sin(pz * 1.1) else -1; g = side * (.75 * crack + 3.0 * end); d = -abs(px) * .10 * crack - 5.5 * fall(end) * (.6 + .4 * rnd(int(px * 3), int(pz * 3)))
        return tuple(C[i] + x[i] * (px + g) + z[i] * (pz + .5 * g) + y[i] * h + (d if i == 1 else 0) for i in range(3))
    keep = 1 - clamp((t - 74) / 16)
    # two arms of star cubes: pale near the heart, violet, then night at the ends; the inner part turns faster
    for arm in (0, 1):
        for k in range(14):
            q = k / 13; W = lambda q: ((1.7 + 6.2 * q) * grow, pi * arm + 4.3 * q + t * (.030 - .012 * q)); (r0, a0), (r1, a1) = W(q - .036), W(q + .036); p0, p1 = place(cos(a0) * r0, sin(a0) * r0), place(cos(a1) * r1, sin(a1) * r1)
            if (cos(a0) * r0 > .55 * sin(sin(a0) * r0 * 1.1)) != (cos(a1) * r1 > .55 * sin(sin(a1) * r1 * 1.1)): p1 = add(p0, x, .3)       # a slab on the crack stays on its own half
            d = add(p1, p0, -1); n = y; l = sqrt(sum(v * v for v in d)) or 1; w = (d[1] * n[2] - d[2] * n[1], d[2] * n[0] - d[0] * n[2], d[0] * n[1] - d[1] * n[0]); wide = (.95 - .72 * q) * grow * keep; col = (PALE, LILAC, VIOLET, VIOLET, INDIGO, INDIGO)[min(5, int(q * 6))]
            if keep > .04 and grow > .05: m.box(mix(p0, p1, .5), tuple(v * .5 * keep for v in d), tuple(v / l * wide for v in w), tuple(v * .16 for v in n), col, k >= 10)
    for k in range(5): a = k * 2.4 + t * .02; r = (2.4 + 5.2 * rnd(k, 2)) * grow; turned(m, place(cos(a) * r, sin(a) * r, .5 * (rnd(k, 7) - .5)), .15 * grow * keep + .001, k + t * .1, .6, (GOLD, PALE)[k & 1], False)       # loose stars between the arms
    # the heart: two half shells round a pale core, and the hot edge of the crack
    for sgn in (1, -1):
        for j in range(3): turned(m, place(sgn * .62 * grow, (j - 1) * .95 * grow, .1), (.55 * grow * keep, (.62, .85, .62)[j] * grow * keep, .5 * grow * keep), 0, .80, (LILAC, PALE, LILAC)[j], False)
    if crack > .02 and end < .9:
        zz = [(.55 * sin(p * 1.1), p) for p in (-7.4, -4.4, -2.0, 0, 2.2, 4.8, 7.6)]; w = crack * (1 - end)
        for p, q in zip(zz, zz[1:]): a, b = (tuple(C[i] + x[i] * v[0] + z[i] * v[1] - y[i] * .15 for i in range(3)) for v in (p, q)); m.bar(a, b, .15 * w, GOLD, False)
    # five dead stars circle the rim against the spin, as on her hat
    for k in range(5): a = tau * k / 5 - t * .035; dead_star(m, place(cos(a) * 9.0 * grow, sin(a) * 9.0 * grow, .3), .45 * grow * keep, t * .1 + k)
    # the rain: gold stars come out of the crack, fall with a short tail, and split on the ground
    for k in range(9):
        u = t - 24 - 5.0 * k
        if 0 < u < 24:
            a, d = k * 2.4 + .6, R * sqrt((k + .6) / 9) * .92; spot = polar((C[0], .3, C[2]), a, d); f = clamp(u / 13); s = (.55 * sin(pzz(k)), pzz(k)); src = tuple(C[i] + x[i] * s[0] + z[i] * s[1] for i in range(3)); c = mix(src, spot, f ** 1.7)
            if u < 13: b = mix(src, spot, max(0, f - .14) ** 1.7); gold_star(m, c, .9, t * .2 + k, PALE if k % 3 == 0 else GOLD); link(m, c, b, 1, .07, LILAC, False)
            else:
                e = ease((u - 13) / 11); m.ring((spot[0], .15, spot[2]), (0, 1, 0), .4 + 1.5 * e, .11 * (1 - e) + .01, VIOLET, 7, False)
                for j in range(2): m.gem(polar(spot, tau * j / 2 + k, .3 + 1.2 * e, 1.1 * sin(pi * e * .9)), (cos(j * 2.1), 1, sin(j * 2.1)), .14 * (1 - e) + .02, .7 * (1 - e) + .05, GOLD, j)
    # the edge of the hit area: eight small gold points on the 12-block circle, lit one after the other
    for k in range(8): s = ease((t - k) / 6) * (1 - clamp((t - 78) / 10)); m.gem(polar((C[0], 0, C[2]), tau * k / 8, R, .5), (0, 1, 0), .16 * s + .001, 1.0 * s + .002, (GOLD, LILAC)[k & 1], 0, lit=False)
    m.glow(C, 2.6 * grow, 0xFF8A5AF0, .6 * grow * (1 - end))
def pzz(k): return (k % 5 - 2) * 1.5
