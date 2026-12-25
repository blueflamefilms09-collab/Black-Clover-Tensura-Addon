"""Galaxy Rain (Ultimate, reach 22, radius 12): a galaxy cracks in two over the field and its stars fall out"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from star_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 92, (14, 46, 71), 29, (0, 6.6, 10), 152
C, R = (0, 11.0, 15), 12.
def pose(t): k = ease(t / 12); return {"arm_r": [30 + 120 * k, 20, 0], "arm_l": [10 + 130 * k, 22, 0]}
def effect(m, t):
    grow, crack, end = smooth(t / 17), ease((t - 20) / 6), smooth((t - 62) / 24); x, y, z = axes(0, .80); keep = 1 - clamp((t - 78) / 13)      # it leans, so she and her foes look into its face
    turn = .035 * min(t, 21) + .006 * max(0, t - 21); cut = turn - .14; along, away = (cos(cut), sin(cut)), (-sin(cut), cos(cut))                  # it stops spinning when it cracks; the crack runs between the two arms
    def place(a, r, side=0, h=0.):
        """a point of the disc: angle, radius; side = the half it belongs to. Each half stays one rigid piece: it slides off along the crack's normal, tips and sinks."""
        g = side * (.55 * crack + 2.6 * end); px, pz = cos(a) * r + away[0] * g + along[0] * side * 1.2 * end, sin(a) * r + away[1] * g + along[1] * side * 1.2 * end
        return tuple(C[i] + x[i] * px + z[i] * pz + y[i] * (h + side * .22 * end * r * sin(a - cut)) - (4.2 * fall(end) if i == 1 else 0) for i in range(3))
    # two halves, each with one long arm and a short spur: separate thick blocks, pale at the heart, violet, night at the tips; the tips let go first
    for s in (1, -1):
        base = turn + (0 if s > 0 else pi)
        for n, r0, r1, a0, sweep, w0 in ((9, 2.1, 8.6, 0, 2.75, 1.0), (3, 2.5, 5.2, 1.55, .95, .62)):
            for k in range(n):
                q = (k + .5) / n; e = .40 / n; f = lambda q: place(base + a0 + sweep * q ** .8, (r0 + (r1 - r0) * q) * grow, s); a, b = f(max(0, q - e)), f(q + e); d = mul(add(b, a, -1), .5); size = grow * clamp(keep * 1.8 - q * .8)
                if size < .05: continue
                w = mul(norm(cross(d, y)), w0 * (1 - .72 * q) * size); m.box(mix(a, b, .5), mul(d, min(1, size * 1.2)), w, mul(y, (.42 - .22 * q) * size), (PALE, LILAC, VIOLET, VIOLET, INDIGO, INDIGO)[min(5, int(q * 6 + (n == 3)))], q > .55)
        if crack > 0: c = place(cut + s * pi / 2, .75, s); m.ball(c, 1.45 * keep, 0xFFF0E6FF, 1, 1, 2, 8); m.glow(c, 2.9 * keep + .05, 0xFFC4AEFF, keep)                                                           # after the crack each half keeps its own half of the heart
    if crack <= 0: m.ball(C, 1.9 * grow, 0xFFF0E6FF, 1, 1, 3, 11); m.glow(C, 3.6 * grow + .05, 0xFFC4AEFF, grow)
    # the break: a jagged gold edge with thickness; when the halves part, every second piece goes with the other half
    if crack > .02 and keep > .05:
        P = ((-7.6, .1), (-5.9, .55), (-4.9, -.35), (-2.9, .30), (-1.2, -.45), (.9, .40), (2.6, -.50), (4.3, .45), (7.4, -.1))
        for i in range(8):
            s = (1 if i % 2 else -1) * clamp(end * 6); a, b = (place(cut + atan2(o, p), sqrt(p * p + o * o) * min(1, crack * 1.2), s, .25) for p, o in (P[i], P[i + 1])); m.bar(mix(a, b, .04), mix(a, b, .96), (.25 - .025 * abs(i - 3.5)) * crack * keep, GOLD, False)
    # five dead stars circle the rim against the spin, as on her hat
    for k in range(5): dead_star(m, place(tau * k / 5 - t * .03, 9.8 * grow), .55 * grow * keep, t * .1 + k, False)
    # the rain: nine gold stars come out of the crack with a tapering tail, throw up a broken ring and shards where they land
    for k in range(9):
        u = t - 23 - 4.6 * k
        if not 0 < u < 26: continue
        spot = polar((C[0], .3, C[2]), k * 2.4 + .6, R * sqrt((k + .6) / 9) * .9); src = place(cut, (k % 5 - 2) * 1.5); f = lambda u: mix(src, spot, clamp(u / 17) ** 1.5); b = clamp((u - 17) / 9)
        if u < 17: c = f(u); back = norm(add(src, spot, -1)); l = 3.6 * clamp(u / 5); gold_star(m, c, 1.05, t * .2 + k, PALE if k % 3 == 0 else GOLD); m.gem(add(c, back, l * .42), back, .27, l, LILAC, k, lit=False)
        else:
            broken_ring(m, (spot[0], 0, spot[2]), .7 + 1.5 * ease(b), 4, 1, k, .16, .42 * (1 - b) + .02, VIOLET, lit=False)
            for j in range(2): m.gem(polar(spot, tau * j / 2 + k, .3 + 1.5 * ease(b), 1.8 * sin(pi * b * .9)), (cos(j * pi + k), 1.2, sin(j * pi + k)), .24 * (1 - b) + .02, 1.1 * (1 - b) + .05, GOLD, j)
    # the edge of the hit area: a low gold ring with a gap, as on her hat, closes on the 12-block circle
    if t < 88: broken_ring(m, (C[0], 0, C[2]), R, 10, 2, -.6, .20, .30 * (1 - clamp((t - 80) / 8)), GOLD, t / 13, False)
