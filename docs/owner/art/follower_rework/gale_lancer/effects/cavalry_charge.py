"""CAVALRY CHARGE: the wind becomes a horse under him, Zephyr's Sigh couched (gather, gallop, the horse unravels). Drawn in his moving frame"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from wind import *
DURATION, MOMENTS = 34, (7, 16, 28)
SIZE, CENTER, YAW, PITCH = 5.6, (0, 1.35, .5), 64, 9
GO, END, SEAT = 9, 23, .66                                                   # SEAT = how far his drawn body is lifted onto the back

def pose(t):
    k, out = ease((t - 1) / 7), ease((t - END) / 6); s = k * (1 - out); g = t * .8; bob = .05 * sin(g * 2) * span(t, GO, GO + 3); lean = 14 * s * span(t, 5, GO + 3)
    return {"arm_r": [22 - 6 * s, 8, 0], "arm_l": [22 + 30 * s, -4 * s, 0], "leg_r": [48 * s, 34 * s, 0], "leg_l": [48 * s, 34 * s, 0], "wrist": 100 - 6 * s, "root": (SEAT * s + bob * s, 0, lean, 0)}

def effect(m, t):
    k, run, out = ease(t / 9), span(t, GO, GO + 3), ease((t - END) / 11); live = 1 - out; g = t * .8 * (.4 + .6 * run); up = V(0, .05 * sin(g * 2) * run, 0)
    def part(i, a, b, w, h, col, lit=True):
        """a block of the horse from a to b (half width w, half height h). It flies in from behind, and in the break it thins away while a ribbon is drawn out of it (below)"""
        far = 1 - ease((t - i * .3) / 7); s = 1 - rush((t - END) / 6)
        if far < .97 and s > .04: a, b = V(a), V(b); c = (a + b) / 2 + up + V(sin(i * 2.1) * .9, .4 + .4 * sin(i * 3.7), -1.5) * far; d = (b - a) / 2; n = unit(np.cross(V(1, 0, 0), d)); m.box(c, V(w * s, 0, 0), n * h * s, d * (1 - far) * (.4 + .6 * s), col, lit)
    # body, arched neck, long head, ears
    part(0, (0, 1.12, -.72), (0, 1.14, .5), .25, .25, PALE); part(1, (0, 1.16, .42), (0, 1.2, .84), .23, .3, MINT); part(2, (0, 1.14, -.95), (0, 1.12, -.6), .22, .28, MINT)
    part(3, (0, 1.24, .74), (0, 1.72, 1.02), .13, .21, PALE); part(4, (0, 1.64, 1.0), (0, 2.02, 1.12), .115, .17, PALE)
    part(5, (0, 2.06, 1.0), (0, 1.9, 1.42), .125, .15, PALE); part(6, (0, 1.92, 1.38), (0, 1.74, 1.68), .09, .1, MINT); part(7, (0, 2.0, 1.24), (0, 1.97, 1.31), .14, .165, GOLD); part(8, (0, 1.42, .78), (0, 1.36, .86), .245, .06, GOLD)
    for sg in (1, -1):
        if .3 < k and out < .3: m.gem(V(sg * .085, 2.3, 1.05) + up, (sg * .15, 1, .1), .05, .28, PALE)
        part(9, (sg * .132, 1.99, 1.36), (sg * .132, 1.99, 1.42), .012, .035, HOT, False)
        for j, (z, ph) in enumerate(((.62, 0), (-.74, pi))):                 # four long legs in two pieces with gold hoofs
            q = ph + (sg > 0) * .7; a = .85 * sin(g + q) * run + .08; b = a - (.35 + .65 * (1 + cos(g + q))) * run * (1 if j == 0 else .8); hip = V(sg * .16, 1.0, z); A = V(0, -cos(a), sin(a)); B = V(0, -cos(b), sin(b)); kn = hip + A * .5; ft = kn + B * .42; i = 10 + j
            part(i, hip, kn + A * .03, .085, .105, MINT); part(i + 1, kn, ft, .06, .065, JADE)
            if out <= 0: part(i + 2, ft, ft + B * .11, .08, .09, GOLD)
            else:                                                            # the four gold hoofs drop, bounce once and lie on the grass
                u = (t - END) / 9; y = max(.06, ft[1] + .5 * u - 2.6 * u * u) + .16 * abs(sin(4 * u)) * (u > .55) * max(0, 1 - u); r = u * 5 + sg + j; hs = .095 * (1 - rush((t - END - 7) / 4))
                if hs > .01: m.box(V(ft[0] * (1 + .9 * u), y, ft[2] - .5 * u), (hs, 0, 0), V(0, cos(r), sin(r)) * hs * .7, V(0, -sin(r), cos(r)) * hs, GOLD)
    # mane and tail: ribbons that whip, each a beat behind the one before
    ml = k * live
    if ml > .1:
        for i in range(4):
            a0 = V(0, 2.12 - .2 * i, .98 - .07 * i) + up; ph = t * .75 - i * .8; stream(m, lambda s: a0 + V((.06, -.06)[i & 1] + .12 * sin(ph - 3 * s) * s, .16 * sin(pi * s) - .22 * s, -.62 * s * k), 0, 1, 3, .11, .045, (PALE, HOT, JADE, PALE)[i], lambda s: V(1, 0, 0), lit=i != 1)
        for i in range(3):
            a0 = V((i - 1) * .07, 1.3 - .05 * i, -.92) + up; ph = t * .6 - i; stream(m, lambda s: a0 + V((i - 1) * .16 * s + .16 * sin(ph - 4 * s) * s, .28 * sin(pi * s * .8) - (.5 + .12 * i) * s * s, -1.25 * s * k), 0, 1, 5, .13, .06, (MINT, PALE, JADE)[i], lambda s: V(1, 0, 0))
    # air cut by the lance: two thin edges on each side of the point, no wedge. They mark the width of the trample (1.6) at their ends
    f = run * live; nose = V(-.36, 1.38, 2.42); f *= 1 - ease((t - END) / 3)
    if f > .05:
        for sx, sy, c in ((-1, .35, JADE), (1, .35, JADE), (-1, -.45, MINT), (1, -.45, MINT)):
            o = V(sx, sy, 0); w = .1 * sin(t * .6 + sx); sweep(m, [nose, nose + o * .4 * f - V(0, 0, .5), nose + o * (.85 + w) * f - V(0, 0, 1.05), nose + o * (1.25 + w) * f - V(0, 0, 1.6)], o, [0, .045, .04, 0], [0, .03, .03, 0], c)
    for i in range(4):                                                       # turf his hoofs throw up
        q = (t * .11 + i / 4) % 1; h = .08 * (1 - q) * f
        if h > .01: m.box(V((-.3, .3)[i & 1] * (1 + q), .08 + .4 * q, -.8 - 1.8 * q), (h, h * .3, 0), (-h * .3, h, 0), (0, 0, h), (JADE, EARTH)[i % 2])
    # break: every block of the horse is pulled out into a ribbon of its own mane and streams on ahead of him, longer and thinner
    if out > 0:
        for i, (x, y, z) in enumerate(((0, 1.2, -.6), (.18, 1.05, -.2), (-.18, 1.22, .3), (0, 1.3, .8), (.1, 1.7, 1.0), (-.08, 2.0, 1.2), (.2, .8, .6), (-.2, .8, -.7))):
            u = (t - END) / 11; w = .12 * (1 - u) ** .6; ph = i * 1.7 + t * .35
            if w > .01: stream(m, lambda s: V(x * (1 + 2.2 * u) + (.35 + 1.1 * u) * (-1) ** i * min(1, 3 * u) + .16 * sin(ph + 4 * s), y + .5 * u + .22 * sin(ph * .7 + 5 * s) * (.4 + u), z + 1.1 * u - (.5 + 2.4 * min(1, 2 * u)) * s), 0, 1, 6, w, w * .4, (HOT, MINT, JADE, PALE)[i % 4], lambda s: V(1, .3 * sin(5 * s), 0), lit=i % 4 > 0)
    if f > .05: m.glow_line(V(-.36, 1.42, .6), nose, .3, 0xFF7CF0AA, f); m.glow(nose - V(0, 0, .5), .22 * f, 0xFF8CF5B4, f)
