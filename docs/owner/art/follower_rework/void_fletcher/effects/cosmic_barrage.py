"""Cosmic Barrage (strongest active of Starlit Quiver): eight dark-star arrows leave a constellation arc, two for each foe, and every hit nails a dark star on it"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from starlib import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 46, (11, 26, 39), 8.2, (0, 1.75, 2.1), 52
FOES = [(-2.4, 0, 4.2), (-.9, 0, 5.8), (1.1, 0, 5.2), (2.6, 0, 3.8)]; N = 8
def pose(t): return {} if t < 34 else {"arm_l": [20, 6, 0], "arm_r": [60, 0, 0]}
def slot(i, t):
    a = pi * (i + .5) / N; return (cos(a) * 1.9, 1.7 + sin(a) * 1.55 + .05 * sin(t * .35 + i), -.55)
def shot(i): return 13 + ((i * 3) % N) * 1.6                                     # each leaves on its own tick
def effect(m, t):
    end = clamp((t - 35) / 11)
    for i in range(N):
        foe = add(FOES[i % 4], (0, 1.15 + .35 * (i // 4), 0)); s = slot(i, t); go = shot(i); fly = (t - go) / 6; born = ease((t - i * .9) / 5)
        if fly < 0:                                                               # gather: arrows build themselves from the nock to the point, then lean towards their foe
            aim = norm(mix((s[0] * .5, 1, .1), sub(foe, s), ease((t - 6) / 6))); arrow(m, add(s, aim, .7 - .25 * clamp((t - go + 3) / 3)), aim, 1.6, born)
        elif fly < 1:                                                             # act: a low arc and a tapering tail of night
            at = lambda q: add(mix(s, foe, q), (0, 1, 0), sin(pi * q) * .55); p, q = at(fly), at(max(0, fly - .06)); d = sub(p, q) if fly > 0 else sub(foe, s); arrow(m, p, d, 1.7, 1, HOT)
            spike(m, add(p, norm(d), -1.2), tuple(-v for v in d), .13, 2.2 * min(1, fly * 3), fade(VIO, .75), pi / 4, False)
        if i < N - 1:                                                             # the lines that join the arrows snap when either of them has gone
            snap = clamp((t - min(go, shot(i + 1))) / 3); a, b = s, slot(i + 1, t); c = mix(a, b, .5)
            if snap < 1: k = 1 - snap; line(m, mix(c, a, k), mix(c, b, k), .022 * k + .004, LIT, ease((t - i - 2) / 4))
    for j, f in enumerate(FOES):                                                  # the withering mark: a dark star with a gold ring that turns the other way, over each foe
        t0 = shot(j) + 6; hit = ease((t - t0) / 5); c = add(f, (0, 1.25, 0))
        if t <= t0: continue
        boom = (t - t0) / 8
        if boom < 1: shards(m, c, .35 + 1.1 * ease(boom), 6, .5 * (1 - boom), j)
        top = add(f, (0, 2.65 + .06 * sin(t * .3 + j), 0)); k = hit * (1 - end)
        if k > .03: star(m, top, .95 * k, t * .10, (-.6, 0, 1) if j % 2 else (-1, 0, .7)); m.ring(top, (-.8 + .25 * sin(t * .1), .2, 1), .46 * k, .04, GOLD, 8); m.glow(top, .7 * k, VIO, .3)
        if end > 0: shards(m, add(top, (0, -end * end * 1.8, 0)), .2 + end * .8, 7, .5 * (1 - end * .8), j + 7, up=-.1)
        if j < 3 and 0 < k: line(m, top, add(FOES[j + 1], (0, 2.65, 0)), .024, LIT, clamp((t - 27) / 3) * (1 - ease((t - 36) / 5)))
