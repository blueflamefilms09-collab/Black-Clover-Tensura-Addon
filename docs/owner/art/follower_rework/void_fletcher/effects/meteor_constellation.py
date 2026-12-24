"""Meteor Constellation (ultimate, Eternal Constellation): seven stars light up as a great bow in the sky, it draws downwards, and dark meteors rain on the ground it aims at"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from starlib import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 76, (20, 40, 62), 20.5, (0, 5.7, 8), 152
AIM, R = (0, 0, 11), 8.
def pose(t): return {"arm_r": [140, 0, 0], "arm_l": [132, 0, -30]} if t < 24 else {"arm_r": [100, 6, 0], "arm_l": [-10, 8, 0]}
Y = 9.2                                                                           # the bow stands in the sky over the target and aims down: seven stars of the limb and the nock above them; she sees it as a bow
LIMB = [(-6.4, -1.2), (-5.2, 1.2), (-2.9, 2.7), (0, 3.2), (2.9, 2.7), (5.2, 1.2), (6.4, -1.2)]
def sky(p, t): return (p[0], Y - p[1] * .95 + .1 * sin(t * .15 + p[0]), AIM[2] + p[1] * .3)
DROPS = [(0, .3, 24), (-4.6, 2.6, 28), (4.2, -2.4, 32), (-2.4, -4.8, 36), (5.2, 3.4, 40), (-6., -1.4, 44), (1.4, 5.8, 48)]
def effect(m, t):
    end = clamp((t - 56) / 18); pull = ease((t - 14) / 9) * (1 - .8 * ease((t - 24) / 3)); nock = (0, -1.2 - 2.6 * pull)
    P = [sky(p, t) for p in LIMB]; Q = sky(nock, t)
    for i, p in enumerate(P):                                                     # stars and limb
        k = ease((t - i * 1.3) / 5); f = clamp(end * 1.6 - i * .08)
        if f <= 0: star(m, p, (1.5 if i in (0, 3, 6) else 1.1) * k, t * (.05 if i % 2 else -.06) + i, (0, .3, 1)); i % 3 == 0 and m.ring(p, (0, .3, 1), .5 * k, .07, GOLD, 6)
        elif f < 1: shards(m, add(p, (0, -4.5 * f * f, 0)), .2 + 1.2 * f, 3, 1.3 * (1 - f), i)
        if i < 6: h = .5 * (1 - ease((end - .02 * i) * 4)); c = mix(p, P[i + 1], .5); line(m, mix(c, p, h * 2), mix(c, P[i + 1], h * 2), .08, LIT, ease((t - i * 1.3 - 2) / 3))
    s = 1 - ease((t - 30) / 5); g = ease((t - 9) / 4)
    if s > .02:                                                                   # string and the great arrow on it, loosed at tick 24; the slack string melts away
        line(m, P[0], mix(P[0], Q, s), .05, HOT, g); line(m, P[6], mix(P[6], Q, s), .05, HOT, g)
        if t < 24: arrow(m, sky((0, nock[1] + 7.), t), (0, -.95, .3), 7., g)
    for k in range(10):                                                           # the edge of the hit area: thorns of night glass that stand up out of the ground
        a = tau * k / 10; q = ease((t - 6 - k * .5) / 6) * (1 - ease((t - 58 - k * .4) / 7)); spike(m, (cos(a) * R, 0, AIM[2] + sin(a) * R), (cos(a) * .35, 1, sin(a) * .35), .2 * q, (1.25 if k % 5 == 0 else .75) * q + .01, LIT if k % 5 == 0 else VIO, a, k % 5 != 0) if q > .02 else None
    for i, (x, z, t0) in enumerate(DROPS):
        g0 = (x, .35, AIM[2] + z); a0 = add(sky(LIMB[(i * 3 + 3) % 7], 0), (0, -.6, 0)); q = (t - t0) / 9; d = norm(sub(g0, a0)); big = 1.25 if i == 0 else 1.
        if 0 < q < 1:                                                             # a meteor: black stone, a crust of crystal turning on it, three tongues of violet fire
            p = mix(a0, g0, q ** 1.5); r = .62 * big * ease(q * 4); m.ball(p, r, VOID, 1, 1, 2, 8); x1, y1 = m.across(d)
            for k in range(4): b = t * .35 + k * tau / 4; m.gem(add(p, x1 * cos(b) + y1 * sin(b), r * .85), add(x1 * cos(b) + y1 * sin(b), d, .6), r * .3, r * 1.2, (LIT, VIO)[k % 2], b, k % 2 == 1)
            for k in range(3): b = -t * .5 + k * tau / 3; spike(m, add(p, x1 * cos(b) + y1 * sin(b), r * .35), tuple(-v for v in d), r * .55, r * (3.2 + .8 * sin(t * 1.3 + k * 2)), fade((VIO, DEEP, LIT)[k], .85), b, False)
            if q > .3 and i % 3 == 0: m.glow(p, 1.5 * big, VIO, .8)
        h = (t - t0 - 9) / 9.5
        if 0 < h < 1:                                                             # impact: a crown of thorns breaks out, splinters fly
            u = ease(h * 3) * (1 - rush((h - .35) / .65))
            for k in range(4): a = k * tau / 4 + i; spike(m, (g0[0] + cos(a) * .55 * big, 0, g0[2] + sin(a) * .55 * big), (cos(a) * .8, 1, sin(a) * .8), .24 * u * big, (1.7 if k % 2 else 1.15) * u * big + .01, (LIT, VIO, VOID)[k % 3], a, k % 3 != 0)
            shards(m, g0, .5 + 2. * ease(h), 3, .5 * (1 - h), i, (VOID, VIO, HOT))
