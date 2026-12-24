"""Aurora Curtain: her ribbon coils down into a bell round her, closed by a lily, and bursts into petals (guard, 5 s Resistance)"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from aurora_fx import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 40, (6, 17, 33), 7.4, (0, 1.65, 0), -28

def pose(t): k = ease(t / 6) * (1 - ease((t - 28) / 8)); return {"arm_r": [30 + 10 * k, 16 + 22 * k, 0], "arm_l": [80, 22 + 12 * k, 0]}

def effect(m, t):
    fall, burst = ease(t / 14), ease((t - 28) / 12); top = 3.25 + .05 * sin(t * .3)
    # two ribbons wind down in opposite directions over the outline of a bell; aqua-teal outside, violet-pink inside
    for k, (way, off, cols) in enumerate(((1, 0, (AQUA, TEAL)), (-1, pi, (VIOLET, PINK)))):
        n = 21; pts = []
        for i in range(n + 1):
            u = i / n * fall; a = off + way * (u * tau * 1.75 + t * (.05, .07)[k]); r = (.32 + 1.35 * u ** .62 - .16 * k) * (1 + .5 * burst * (.6 + .4 * sin(i * 2.1))); pts.append(V(cos(a) * r, top - (top - .35) * u ** 1.25 + burst * .5 * sin(i * 1.3), sin(a) * r))
        if burst <= 0: strip(m, pts, V(0, 1, 0), .17, .035, lambda i: cols[(i // 3) % 2])
        else:                                                       # torn: every piece turns on its own and shrinks
            for i in range(n):
                c = (pts[i] + pts[i + 1]) / 2; a = i * 1.9 + burst * 3; q = 1 - burst ** 3; m.box(c, V(cos(a), .3, sin(a)) * .2 * q, V(-.3 * cos(a), 1, -.3 * sin(a)) * .16 * q, V(-sin(a), 0, cos(a)) * .035, cols[(i // 3) % 2])
    # lace hem: points hanging from a turning gold band at the edge of the shell
    if fall > .6:
        h = ease((t - 9) / 6); m.ring((0, .34, 0), (0, 1, 0), 1.72 * h + burst * .6, .045 * (1 - burst ** 3) + .001, GOLD, 18)
        for i in range(14):
            a = tau * i / 14 - t * .03; r = 1.72 * h + burst * (.9 + .3 * sin(i * 3)); o, q = V(cos(a), 0, sin(a)), 1 - burst ** 3; m.box(o * r + V(0, .19 + burst * .6 * abs(sin(i)), 0), V(-o[2], 0, o[0]) * (.27, .17)[i % 2] * q, V(0, (.15, .1)[i % 2] * q, 0), o * .04, LACE)
    # the push: when the bell lands (tick 14) a second gold hoop runs out to the full four blocks
    w = ease((t - 13) / 8); 0 < w < 1 and m.ring((0, .22, 0), (0, 1, 0), 1.7 + 2.3 * w, .07 * (1 - w), GOLD, 18)
    # the lily that holds it shut: opens as the bell closes, flies off as petals
    q = ease(t / 8) * (1 - burst ** 3); q > .03 and lily(m, V(0, top + .02 + burst * .5, 0), (0, 1, 0), .8 * q, .25 + .5 * fall, LACE, 6, t * .06)
    # sparks of light climbing between the two ribbons
    for i in range(6):
        u = (t * .028 + i / 6) % 1; a = i * 2.4 + t * .1; r = 1.45 - .9 * u + burst * .6; m.cube((cos(a) * r, .4 + 2.5 * u, sin(a) * r), .035 * (1 - burst ** 3) + .001, HOT if i % 2 else GOLD, lit=False)
    m.glow((0, top + .15, 0), .55 * q, 0xFF8FF5E0, .8 * q)
