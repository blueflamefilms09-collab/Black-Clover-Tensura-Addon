"""Meteor Constellation (ultimate, Eternal Constellation): seven stars light up as a great bow in the sky, it draws downwards, and five dark meteors break the ground it aims at"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from starlib import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 76, (20, 44, 63), 20.5, (0, 5.4, 8), 152
AIM, R = (0, 0, 11), 8.; ROCK = (0xFF4A3F5E, 0xFF372D4A, 0xFF5E5274)                  # its own second material: dark stone
FOES = [(-2.2, 0, 12.2), (2.6, 0, 9.6), (5.4, 0, 13.2), (-5.2, 0, 8.6), (.6, 0, 15.4)]
def pose(t): return {"arm_r": [128, 14, 0], "arm_l": [120, 0, 24]} if t < 24 else {"arm_r": [60, 8, 0], "arm_l": [-10, 8, 0]}
Y = 9.2                                                                           # the bow stands in the sky over the target and aims down: seven stars of the limb and the nock above them; she sees it as a bow
LIMB = [(-6.4, -1.2), (-5.2, 1.2), (-2.9, 2.7), (0, 3.2), (2.9, 2.7), (5.2, 1.2), (6.4, -1.2)]
def sky(p, t): return (p[0], Y - p[1] * .95 + .1 * sin(t * .15 + p[0]), AIM[2] + p[1] * .3)
DROPS = [(0, .2, 24, 3), (-4.8, 2.4, 29, 1), (4.4, -2.2, 34, 5), (-2.6, -4.6, 39, 0), (4.2, 4.4, 44, 6)]      # x, z from the middle, the tick it leaves, and the star it was
def effect(m, t):
    end = clamp((t - 55) / 18); pull = ease((t - 14) / 9) * (1 - .8 * ease((t - 24) / 3)); nock = (0, -1.2 - 2.6 * pull); gone = {s: t0 for _, _, t0, s in DROPS}
    P = [sky(p, t) for p in LIMB]; Q = sky(nock, t)
    for i, p in enumerate(P):                                                     # stars and limb. A star that has fallen leaves its dark heart on the thread
        k = ease((t - i * 1.3) / 5); f = clamp(end * 1.6 - i * .08); spent = ease((t - gone.get(i, 99)) / 3)
        if f <= 0:
            if spent < 1: star(m, p, (1.5 if i in (0, 3, 6) else 1.1) * k * (1 - spent), t * (.05 if i % 2 else -.06) + i, (0, .3, 1))
            if spent > 0: m.cube(p, .24, VOID)
            if i in (0, 3, 6) and t < 24: m.ring(p, (0, .3, 1), .5 * k, .07, GOLD, 6)
        elif f < 1: tumble(m, add(p, (0, -5 * f * f, 0)), .2 + .6 * f, 1, 1.1 * (1 - f * .7), i, ROCK, stone=True)
        if i < 6: h = .5 * (1 - ease((end - .02 * i) * 4)); c = mix(p, P[i + 1], .5); line(m, mix(c, p, h * 2), mix(c, P[i + 1], h * 2), .08, LIT, ease((t - i * 1.3 - 2) / 3)) if h > .01 else None
    s = 1 - ease((t - 30) / 5); g = ease((t - 9) / 4)
    if s > .02:                                                                   # string and the great arrow on it, loosed at tick 24; the slack string melts away
        line(m, P[0], mix(P[0], Q, s), .05, HOT, g); line(m, P[6], mix(P[6], Q, s), .05, HOT, g)
        if t < 24: arrow(m, sky((0, nock[1] + 7.), t), (0, -.95, .3), 7., g)
    for k in range(12):                                                           # the edge of the hit area: twelve equal thorns, as tall as a man
        a = tau * k / 12; q = ease((t - 6 - k * .4) / 6) * (1 - ease((t - 62 - k * .5) / 8))
        if q > .02: spike(m, (cos(a) * R, 0, AIM[2] + sin(a) * R), (cos(a) * .28, 1, sin(a) * .28), .3 * q, 1.9 * q, RAY, a + pi / 4)
    for i, (x, z, t0, src) in enumerate(DROPS):
        big = 1.25 if i == 0 else 1.; g0 = (x, 0, AIM[2] + z); a0 = sky(LIMB[src], 0); q = (t - t0) / 9; d = norm(sub(g0, a0))
        if 0 < q < 1:                                                             # a meteor: a lump of dark stone in a crust of slabs, three tongues of violet fire in four tones
            p = add(mix(a0, g0, q ** 1.5), (0, .4, 0)); r = .8 * big * ease(q * 4); x1, y1 = m.across(d); m.ball(p, r * .8, 0xFF2A2038, 1, 1, 2, 7)
            for k in range(3):
                b = t * .3 + k * tau / 3; o = add(x1 * cos(b) + y1 * sin(b), d, .5); u = norm(o); v, w = m.across(u); m.box(add(p, u, r * .72), tuple(e * r * .22 for e in u), v * r * .5, w * r * .42, ROCK[k])
                b = -t * .4 + k * tau / 3; spike(m, add(p, x1 * cos(b) + y1 * sin(b), r * .4), tuple(-e for e in d), r * .55, r * (3.4 + .7 * sin(t * 1.3 + k * 2)), FIRE, b)
            if q > .3: m.glow(p, 1.4 * big, VIO, .6)
        h = t - t0 - 9
        if h > 0:                                                                 # impact: the ground breaks into a crown of tilted slabs round tall thorns; it stands until the end, then falls in
            u = ease(h / 3); o = clamp((t - 58 - i * 1.6) / 9); up = u * (1 - ease(o * 1.3))
            if o < 1:
                for k in range(5): a = tau * k / 5 + i; c = (cos(a), 0, sin(a)); lean = .55 + o * .9; r = 1.25 * big * (.6 + .4 * u + .3 * o); m.box((g0[0] + c[0] * r, .22 * u - .25 * o, g0[2] + c[2] * r), (c[0] * .5 * u * cos(lean), .5 * u * sin(lean) * (1 - o), c[2] * .5 * u * cos(lean)), (-c[2] * .52 * big, 0, c[0] * .52 * big), (-c[0] * .16 * sin(lean), .16 * cos(lean), -c[2] * .16 * sin(lean)), ROCK[k % 3])
                if up > .03:
                    for k in range(3): a = tau * k / 3 + i * 1.7; spike(m, (g0[0] + cos(a) * .42 * big, 0, g0[2] + sin(a) * .42 * big), (cos(a) * .42, 1, sin(a) * .42), .36 * big * up, (2.7, 2.0, 1.5)[k] * big * up, (RAY, NIGHT, RAY)[k], a)
            if h < 8: tumble(m, add(g0, (0, .7, 0)), .8 + 1.9 * ease(h / 8), 3, .42 * (1 - h / 8), i, ROCK, fall=1.2 * (h / 8) ** 2, stone=True)
