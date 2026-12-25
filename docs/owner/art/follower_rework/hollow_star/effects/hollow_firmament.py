"""Hollow Firmament (domain, radius 12): she closes the sky. Four constellations and four night plates over a broken gold ring; dead stars drop inside it"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from star_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 80, (12, 40, 67), 27, (0, 4.7, 0), -30
R, H, GAP = 12., 9.8, 60
def pose(t): k = ease(t / 14); return {"arm_r": [30 + 120 * k, 20, 0], "arm_l": [10 + 90 * k, 30 * k, 0]}
def sky(az, el, r=R): a, e = az * pi / 180, el * pi / 180; return (cos(a) * cos(e) * r, sin(e) * r * H / R, sin(a) * cos(e) * r)
# stars as (degrees sideways, degrees up), the first one is the brightest; links between them. The wide opening towards 60 degrees is the gap, as in her halo
SIGNS = ((((0, 47), (-24, 50), (-13, 24), (10, 18), (25, 44)), ((1, 2), (2, 0), (0, 3), (3, 4))),
         (((-18, 58), (-7, 45), (-3, 29), (6, 16), (19, 13), (24, 26)), ((0, 1), (1, 2), (2, 3), (3, 4), (4, 5))),
         (((-20, 13), (-24, 32), (-11, 38), (0, 46), (7, 33), (24, 39), (22, 57)), ((0, 1), (1, 2), (2, 3), (3, 4), (4, 5), (5, 6), (6, 3))),
         (((0, 60), (1, 42), (0, 12), (-22, 35), (21, 47)), ((0, 1), (1, 2), (3, 1), (1, 4))))   # the crooked W, the hook, the ladle, the swan
def effect(m, t):
    end = clamp((t - 58) / 21); drift = t * .12; last = 1 - clamp((t - 71) / 9)
    # the closing circle: a raised gold ring with one gap, already on the ground while the stars climb out of it
    broken_ring(m, (0, 0, 0), R, 12, 2, (GAP + 28) * pi / 180, .24, .34 * last, GOLD, t / 13, False, DEEP)
    top = (0, H * 1.03 - 8.6 * fall(end * 1.35), 0); snap = smooth((t - 56) / 9)
    for s, (stars, ties) in enumerate(SIGNS):
        mid = GAP + 53 + 72 * s + drift; rise = [ease((t - 1.2 * s - .8 * i) / 15) for i in range(len(stars))]; P = []
        for i, (a, e) in enumerate(stars): q = sky(mid + a, e * rise[i] + 2); f = fall(clamp(end * 1.5 - .45 * rnd(i, s))); P.append((q[0], max(.35, q[1] * (1 - f)), q[2]))
        for i, p in enumerate(P): (gold_star(m, p, 1.15 * rise[i] * last, t * .05 + s, PALE) if i == 0 else spark(m, p, (.27, .22, .30)[i % 3] * rise[i] * last, t * (.05, -.07)[i & 1] + i))
        draw = [ease((t - 7 - 2.2 * n) / 9) * (1 - snap) for n in range(len(ties))]
        for (a, b), k in zip(ties, draw): link(m, P[a], P[b], k, .10, GOLD, False)
        high = max(range(len(P)), key=lambda i: stars[i][1]); link(m, P[high], mix(P[high], top, .84), ease((t - 18) / 9) * (1 - snap), .06, LILAC, False)                 # its highest star holds the crown
    dead_star(m, top, 1.35 * ease((t - 13) / 11) * last, t * .04)
    # the night between them: four solid plates with a lit violet edge and stars standing out of them; at the end each breaks into three thick pieces
    close = ease((t - 13) / 12) * last; br = smooth((t - 59) / 16)
    for k in range(4 if close > .05 else 0):
        a = GAP + 89 + 72 * k + drift; lo, hi = (17, 44) if k % 2 else (24, 52); o = norm(sky(a, (lo + hi) / 2 * .9)); q = [sky(a + u, e, R - .3) for u, e in ((-10, lo), (9, lo + 3), (11, hi - 4), (-8, hi))]; mid = mul(tuple(sum(v[i] for v in q) for i in range(3)), .25)
        if br <= 0:
            slab(m, [add(mid, add(v, mid, -1), close) for v in q], o, .42, 0xE01A1442, VIOLET, 0xE0140E34, True)
            near = .36 if sum((m.eye[i] - mid[i]) * o[i] for i in range(3)) > 0 else -.36                # the stars stand out on the side that is looked at
            for j in range(2): spark(m, add(mix(mix(q[0], q[1], .27 + .46 * j), mix(q[3], q[2], .27 + .46 * j), .42 + .16 * ((j + k) % 2)), o, near), .26 * close, j + k, (PALE, LILAC)[j])
        else:
            hub = mix(mid, q[k % 4], .15)
            for j, piece in enumerate(([hub, q[0], q[1]], [hub, q[1], q[2]], [hub, q[2], q[3], q[0]])):
                pm = mul(tuple(sum(v[i] for v in piece) for i in range(3)), 1 / len(piece)); go = add(mul(add(pm, mid, -1), .9 * br), o, 1.3 * br * rnd(j, k)); y = max(.5, pm[1] * (1 - fall(clamp(br * 1.1 - .2 * rnd(k, j))))); c = (pm[0] + go[0], y, pm[2] + go[2]); lean = add(o, (0, 1, 0), 1.6 * br * (rnd(j, k + 3) - .2))
                slab(m, [add(c, add(v, pm, -1), .93 * close) for v in piece], norm(lean), .42, 0xE01A1442, VIOLET, 0xE0140E34)
    # the pulses: a dead star drops from the crown every eight ticks and breaks open on the ground
    for i in range(3):
        u = t - 24 - 8 * i
        if 0 < u < 22:
            a = (1.75, .35, 3.6)[i]; spot = polar((0, 0, 0), a, 5.4 + 1.2 * i); f = clamp(u / 11) ** 1.6; b = ease((u - 11) / 11)
            if u < 11: c = (spot[0], H * .85 * (1 - f) + .8, spot[2]); dead_star(m, c, 1.1, u * .25 + i, False); l = 1.0 + 3.2 * f; m.gem(add(c, (0, .8 + l * .4, 0)), (0, 1, 0), .34, l, LILAC, u * .2, lit=False)
            else:
                broken_ring(m, spot, .9 + 2.0 * b, 5, 1, i, .24, .75 * (1 - b) + .02, VIOLET, lit=False)
                for j in range(3): turned(m, polar(spot, tau * j / 3 + i, .5 + 1.9 * b, 2.0 * sin(pi * b * .95) + .2), .50 * (1 - b) + .04, j + u * .2, .6, (DEAD, ASH, VIOLET)[j], j < 2)
