"""Hollow Firmament (domain, radius 12): she closes the sky. A dome of dead stars, gold links and night plates; dead stars drop inside it"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from star_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 80, (12, 38, 67), 27, (0, 4.9, 0), -30
R, H, N = 12., 9.5, 7
def pose(t): k = ease(t / 14); return {"arm_r": [30 + 120 * k, 12, 0], "arm_l": [10 + 90 * k, 30 * k, 0]}
def node(ring, k, t):
    """0 = on the ground circle, 1 = shoulder of the dome, 2 = crown. The rows turn against each other, slowly."""
    a = tau * k / N + (0, pi / N, 0)[ring] + t * (.004, -.006, .012)[ring]; return polar((0, 0, 0), a, (R, R * .80, R * .36)[ring], (.45, H * .60, H * .95)[ring])
def effect(m, t):
    end = clamp((t - 58) / 20); rise = [ease((t - s) / 12) for s in (0, 6, 12)]; P = []
    for ring in range(3):                                        # the stars climb out of the ground circle into their places, and drop when it ends
        for k in range(N):
            q = node(ring, k, t); s = polar((0, 0, 0), atan2(q[2], q[0]), R, .3); p = mix(s, q, rise[ring]); f = clamp(end * 1.5 - .4 * rnd(k, ring)); P.append((p[0], max(.25, p[1] * (1 - fall(f))), p[2]))
    at = lambda ring, k: P[ring * N + k % N]; size = lambda ring: (.42, .36, .27)[ring] * rise[ring] * (1 - clamp((t - 72) / 8))
    for ring in range(3):
        for k in range(N):
            s = size(ring)
            if ring == 1 and k % 2: gold_star(m, at(1, k), s * 1.6, t * .05 + k)
            else: dead_star(m, at(ring, k), s, t * (.05, -.07)[k & 1] + k, ring < 2)
    dead_star(m, (0, H * 1.04 - 9 * fall(end * 1.3), 0), .85 * ease((t - 16) / 10) * (1 - clamp((t - 72) / 8)), t * .04)                   # the hollow star that closes the crown
    # links: ground to shoulder in zigzag, shoulder to crown; at the end each is reeled in to its lower star
    snap = ease((t - 56) / 9); draw = [ease((t - 10) / 9), ease((t - 16) / 9)]
    def tie(a, b, k, half, col):
        if snap >= .97: return
        if snap <= 0: link(m, a, b, k, half, col, False)
        else: link(m, a, b, 1 - snap, half, col, False)
    for k in range(N):
        tie(at(0, k), at(1, k), draw[0], .06, GOLD); tie(at(0, k + 1), at(1, k), draw[0], .06, GOLD); tie(at(1, k), at(2, k), draw[1], .045, LILAC); tie(at(1, k), at(2, k + 1), draw[1], .045, LILAC); tie(at(2, k), at(2, k + 1), draw[1], .06, GOLD)
    # the void between them: slabs of dark night glass with stars in it, one in every field. You see through them, so nobody is hidden. They sink and tip out at the end
    close = ease((t - 14) / 12); tip = ease((t - 60) / 18); s = .90 * close * (1 - clamp((t - 61) / 13))
    for k in range(N if s > .05 else 0):
        for low, (a, b, c) in enumerate(((at(1, k), at(1, k + 1), at(2, k + 1)), (at(0, k), at(0, k + 1), at(1, k)))):
            mid = tuple(sum(v) / 3 for v in zip(a, b, c)); o = (mid[0] / R, .35, mid[2] / R); mid = add(add(mid, o, 2.2 * tip), (0, -1, 0), 1.2 * tip); q = [add(mid, add(v, tuple(sum(w) / 3 for w in zip(a, b, c)), -1), s) for v in (a, b, c)]
            if low: q[2] = add(q[2], o, 1.2 * tip)
            back = [add(v, o, .25) for v in q]; col = (0xA80A0624, 0x9A1A1442)[low]
            for f, n in ((q, tuple(-i for i in o)), (back, o)): m.face([f[0], f[1], f[2], f[2]], col, n)
            u, v = q[0], q[1]; m.face([u, v, back[1], back[0]], VIOLET, add(mix(u, v, .5), q[2], -1), False)                                 # the lit lower edge of the slab
            if low and k % 3 == 0: p = add(mix(mix(q[0], q[1], .25 + .5 * rnd(k)), q[2], .25 + .3 * rnd(k, 4)), o, .12); m.gem(p, (0, 1, 0), .13, .7, PALE, 0, lit=False)
    # the pulses: a dead star drops from the crown every twenty ticks and cracks open on the ground
    for i in range(3):
        u = t - 24 - 13 * i
        if 0 < u < 19:
            a = 2.1 + i * 2.4; spot = polar((0, 0, 0), a, 4.6 + 1.6 * i, .35); f = fall(u / 9)
            if u < 10: c = (spot[0], H * .9 * (1 - f) + .4, spot[2]); dead_star(m, c, .5, u * .3); link(m, add(c, (0, .5, 0)), add(c, (0, .5 + 2.2 * f, 0)), 1, .06, LILAC, False)
            else:
                b = ease((u - 10) / 9); m.ring((spot[0], .12, spot[2]), (0, 1, 0), .5 + 1.5 * b, .10 * (1 - b) + .02, VIOLET, 10, False)
                for j in range(4): turned(m, polar(spot, tau * j / 4 + i, .3 + 1.3 * b, .9 * sin(pi * b)), .2 * (1 - b) + .03, j + u * .2, .6, DEAD)
