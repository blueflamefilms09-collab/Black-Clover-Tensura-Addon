"""Wave Lash: a braided whip of water cracks out of the staff's orb and breaks over the foe as one great wave between two small ones"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from water import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 22, (3, 8, 13), 9.8, (0, 1.35, 3.15), -52
TARGET = V(0, 0, 5.2)                                                                                        # the preview's grey dummy; in the game: the point the server sends
def pose(t): k = ease((t - 2) / 4); return {"arm_r": [118 - 62 * k + 14 * ease((t - 12) / 9), 14 - 20 * k, 0], "arm_l": [-20 + 40 * k, 14, 0]}

def effect(m, t):
    a, hit = orb(pose(t)["arm_r"]), TARGET + (0, 1.15, -.2); L = np.linalg.norm(hit - a); d = (hit - a) / L; side = unit(np.cross((0, 1, 0), d))
    gather, run, land, gone = ease(t / 3), smooth((t - 2.5) / 4), clamp((t - 6.5) / 4), ease((t - 11) / 7)
    # gather: the water winds round the orb, three turns that tighten
    if t < 4.5:
        k = 1 - smooth((t - 2.5) / 2); tube(m, [a + V(cos(q), 0, sin(q)) * (.78 - .3 * gather) * k + V(0, (i - 6) * .075 * k, 0) for i in range(13) for q in [i * .95 + t * .9]], [.015 + .05 * sin(pi * i / 12) for i in range(13)], [mix(LIGHT, FOAM, i / 11) for i in range(12)])
    # the whip: two strands braided round one bowed spine, thin at the staff, heavy at the head; a wave runs along it
    if run > 0 and gone < 1:
        n = 10; lo = gone; bow = 1.15 * (1 - .75 * run)
        def spine(u): w = sin(u * 8 - t * 1.0) * .16 * sin(pi * u); return a + d * L * u + V(0, 1, 0) * (bow * sin(pi * u) + w) + side * w * 1.3
        us = [lo + (run - lo) * i / n for i in range(n + 1)]; k = (1 - gone) ** .5
        if run - lo > .04:
            tube(m, [spine(u) for u in us], [(.06 + .17 * u * (1.1 - .5 * land)) * k for u in us], [mix(BODY, PALE, .1 + .5 * i / n) for i in range(n)], roll=pi / 4)
            q = [u * 13 - t * .7 for u in us]; tube(m, [spine(u) + (side * cos(b) + V(0, 1, 0) * sin(b)) * (.09 + .2 * u) * k for u, b in zip(us, q)], [(.025 + .045 * u) * k for u in us], [FOAM if i % 3 else PALE for i in range(n)], sides=3)
    # the head: one great wave rears up out of the whip and rolls over the foe, a small one at each side
    if .15 < run and t < 12:
        fall = ease((t - 9.5) / 3); c = a + d * L * run * .9 + V(0, bow * sin(pi * run) - .1, 0); size = (.35 + .75 * run) * (1 - .8 * fall)
        crest(m, c + V(0, -.85 * size - .5 * fall, 0), d, 2.6 * size, 1.25 * size, 1.2 + 1.7 * land, [DEEP, BODY, BODY, LIGHT, PALE], .5 * size, 4, 1, .35, .15)
        for j in (-1, 1): crest(m, c + side * j * .85 * size + V(0, -.9 * size - .4 * fall, 0), d - side * j * .3, 1.35 * size, .55 * size, .9 + 1.3 * land, [BODY, LIGHT, PALE], .3 * size, 2, 0)
    # the break: a splash crown and two thick foam rings on the ground, drops on arcs
    if land > 0:
        s = t - 6.5; g = TARGET + (0, .06, 0); fade = ease((t - 15) / 7)
        for k in range(2):
            p = clamp((s - 1.5 * k) / 11)
            if 0 < p < 1: m.ring(g, (0, 1, 0), (.45 + 2.1 * ease(p)) * (1 - .25 * k), .1 * (1 - p) ** .7, (FOAM, LIGHT)[k], 9 if t < 12 else 13, lit=k)
        for k in range(5):                                                                                    # splash tongues: they shoot up from the impact, bend outwards and tear into foam
            q = tau * k / 5 + .5; up = sin(pi * clamp((s + .5) / 9.5)); o = V(cos(q), 0, sin(q)); h = (1.45, 1.0, 1.25, .85, 1.1)[k] * up
            if h > .08: crest(m, g + o * (.5 + .75 * ease(s / 9)), o, h, .5 * (.5 + .5 * up), .9 + 1.3 * ease(s / 8), [BODY, LIGHT] if t < 11.5 else [BODY, LIGHT, PALE], .16, 2, 0, .55, .24)
        drops(m, hit - (0, .2, 0), 5 if t < 11.5 else 9, s, .16, .24, .075, 3)                                    # and drops thrown out with them, stretched along their flight
        m.glow(hit, .9 * (1 - ease(s / 6)), 0xFF9FE8FF, .8)
