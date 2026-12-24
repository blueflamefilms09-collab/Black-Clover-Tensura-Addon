"""Cosmic Barrage (strongest active of Starlit Quiver): eight dark-star arrows leave a constellation arc, two for each foe; the first hit nails a dark star to its chest, the second makes it grow"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from starlib import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 46, (11, 26, 39), 8.4, (-.2, 1.45, 2.4), 212
FOES = [(3.3, 0, 3.4), (1.2, 0, 5.6), (-1.3, 0, 5.4), (-3.9, 0, 4.4)]; N = 8; LINE = 0xFFDCD4FF         # its own second material: the pale thread of the constellations. It snaps into short pieces
def drawn(t): return t < 34                                                       # sheet.py: she stands with the bow drawn
def pose(t): return {}
def slot(i, t): a = pi * (i + .5) / N; return (cos(a) * 1.9, 1.75 + sin(a) * 1.5 + .05 * sin(t * .35 + i), -.55)
def shot(i): return 13 + ((i * 3) % N) * 1.6                                     # each leaves on its own tick
def chest(f): d = norm((-f[0], 0, -f[2])); return add((f[0], 1.2, f[2]), d, .2), d
def snapped(m, a, b, q, seed, half=.035):
    """a thread that broke: three short pieces with a bright end, falling and turning"""
    for j in range(3):
        c = mix(a, b, (j + .5) / 3); L = .2 * (1 - q); w = seed + j * 2 + q * 5; d = norm(add(norm(sub(b, a)), (sin(w), cos(w), 0), q * 1.2)); c = add(c, (0, -1.6 * q * q - .1 * j * q, .5 * q * sin(w)))
        if L > .02: m.bar(add(c, d, -L), add(c, d, L), half * (1 - q * .5), LINE, lit=False)
def effect(m, t):
    end = clamp((t - 36) / 10)
    for i in range(N):
        p0, face = chest(FOES[i % 4]); s = slot(i, t); go = shot(i); fly = (t - go) / 6; born = ease((t - i * .9) / 5)
        if fly < 0:                                                               # gather: arrows build themselves from the nock to the point, then lean towards their foe
            aim = norm(mix((s[0] * .5, 1, .1), sub(p0, s), ease((t - 6) / 6))); arrow(m, add(s, aim, .7 - .25 * clamp((t - go + 3) / 3)), aim, 1.5, born)
        elif fly < 1:                                                             # act: a low arc and a solid tail in four tones that narrows to nothing
            at = lambda q: add(mix(s, p0, q), (0, 1, 0), sin(pi * q) * .5); p, q = at(fly), at(max(0, fly - .06)); d = norm(sub(p, q) if fly > 0 else sub(p0, s)); arrow(m, p, d, 1.5, 1, TIP)
            spike(m, add(p, d, -1.3), tuple(-v for v in d), .085, 1.7 * min(1, fly * 3), FIRE, pi / 4)
        if i < N - 1:                                                             # the threads that join the arrows snap when either of them has gone
            cut = min(go, shot(i + 1)); b = slot(i + 1, t)
            if t < cut: line(m, s, b, .03, LINE, ease((t - i - 2) / 4))
            elif t < cut + 7: snapped(m, s, b, (t - cut) / 7, i)
    for j, f in enumerate(FOES):                                                  # the withering mark, one for each foe, flat on the chest: a dark star in a gold ring that turns the other way; it grows on the second hit
        t0, t1 = sorted((shot(j) + 6, shot(j + 4) + 6)); c, d = chest(f)
        if t <= t0: continue
        k = (.36 * ease((t - t0) / 3) + .26 * ease((t - t1) / 3)) * (1 - ease((t - 41) / 5)); beat = 1 + .25 * max(0, 1 - abs(t - t1 - 1) / 2)
        if k > .03: star(m, c, k * beat, t * .07 + j, d); m.ring(add(c, d, .03), d, k * .72, .025, GOLD, 8)
        if t0 < t < t0 + 6: snapped(m, add(c, (-.4, .3, 0)), add(c, (.5, -.2, 0)), (t - t0) / 6, j, .045)
        if j < 3:                                                                 # a thread joins the marked foes, then snaps with the stars
            a, b = c, chest(FOES[j + 1])[0]
            if end <= 0: line(m, a, b, .035, LINE, ease((t - 27 - j) / 4))
            else: snapped(m, a, b, end, j + 5, .05)
