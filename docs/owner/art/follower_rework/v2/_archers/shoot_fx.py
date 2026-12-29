"""Only what the shot itself needs: light gathering on the arrow, the arrow in flight, one ring at the bow. The big magic is the effect scripts' work."""
import math
import numpy as np
V = lambda *a: np.array(a, float)
def effect(m, t, s, world):
    from shoot import NOCKED, DRAW, HOLD, LOOSE
    a, b, c = s.colours; ti = int(t); at = world(s, ti, s.at[ti][4])
    if NOCKED - 5 <= t < NOCKED + 1:                                          # sparks run together where the arrow appears
        q = (NOCKED + 1 - t) / 6
        for i in range(6): w = i * math.tau / 6 + t * .35; m.gem(at + V(math.cos(w), math.sin(w), .5 + .4 * math.sin(w * 2)) * .42 * q + V(0, 0, .15), V(0, 0, 1), .018, .05, b, 0., False)
        m.glow(at + V(0, 0, .2), .5 * (1 - q), a, .5)
    if DRAW <= t < LOOSE:                                                     # the head burns brighter while the string comes back
        f = s.at[ti][3]; d = world(s, ti, s.at[ti][7]); head = at + d * (47 * s.k / 16); m.glow(head, .18 + .2 * f + .04 * math.sin(t * 1.9), a, .35 + .4 * f)
        for i in range(5): w = i * math.tau / 5 + t * .4; r = .20 * (1 - .4 * f); m.gem(head + V(math.cos(w) * r, math.sin(w) * r, -.1 - .12 * i % .5), d, .014, .045, c, 0., False)
    if t >= LOOSE and t < LOOSE + 9:
        u = t - LOOSE; o = world(s, LOOSE - 1, s.at[LOOSE - 1][4]); z = o + V(0, 0, 1.0 + 1.9 * u); fade = 1 - u / 9
        m.bar(z - V(0, 0, .8), z, .022, c, False); m.gem(z + V(0, 0, .08), V(0, 0, 1), .06, .17, c, 0., False); m.glow(z, .7, a, .8); m.glow_line(o + V(0, 0, max(.6, 1.9 * u - 3.4)), z, .20 * fade + .04, b, .75 * fade); m.glow_line(o + V(0, 0, max(.6, 1.9 * u - 2.2)), z, .07, c, .9 * fade)
        if u < 5:
            m.ring(o + V(0, 0, .75 + .09 * u), V(0, 0, 1), .14 + .07 * u, .016 * (1 - u / 5) + .003, a & 0xFFFFFF | int(230 * (1 - u / 5)) << 24, 20, False)
            for i in range(8): w = i * math.tau / 8 + .3; m.gem(o + V(math.cos(w) * (.1 + .09 * u), math.sin(w) * (.1 + .09 * u), .7 + .16 * u), V(math.cos(w), math.sin(w), 1), .016 * (1 - u / 8), .05, b, 0., False)
