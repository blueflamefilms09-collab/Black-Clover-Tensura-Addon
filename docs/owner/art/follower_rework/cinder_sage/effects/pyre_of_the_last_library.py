"""Cinder Sage, strongest active: Pyre of the Last Library. Five bookcases rise round the spot, fall inward, and the whole library burns"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from hearth import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 64, (11, 32, 48), 20.0, (0, 2.4, 9.4), -52
C, AREA = (0, 0, 11.0), 7.0                                        # the spot (reach 12) and the hit radius of the kit row
OAK, WINE, PLUM, KERB = 0xFF6B4632, 0xFF9C2C30, 0xFF6E5768, 0xFF463840

HIDE = (3, DURATION, ("pages",))                                  # the circling pages are among those that fly in the fire: his lifted cloak would sweep through them
def pose(t): k, s = ease(t / 9), fall((t - 18) / 5); return {"arm_r": [18 + 62 * k - 50 * s, 6 + 10 * k, 0], "arm_l": [10 + 100 * k - 35 * s, 14, 0]}

def shelf(m, i, t):
    a = i * tau / 5 - pi / 2 + tau / 10; up = ease((t - 1.2 * i) / 9); lean = 1.12 * fall((t - 19 - .8 * i) / 7); d0, w = (cos(a), 0, sin(a)), (-sin(a), 0, cos(a))
    u, d = (-d0[0] * sin(lean), cos(lean), -d0[2] * sin(lean)), (d0[0] * cos(lean), sin(lean), d0[2] * cos(lean)); base = add(C, mul(d0, 5.4), (0, -4.3 * (1 - up), 0)); at = lambda x, y, z=0: add(base, mul(w, x), mul(u, y), mul(d, z))
    if t < 38:
        burn = ease((t - 21 - i) / 9)
        for x, no in ((-1.6, "y"), (1.6, "y")): slab(m, at(x, 2.1), mul(w, .14), mul(u, 2.1), mul(d, .42), OAK, no + "Y")
        for y in (.25, 2.1, 4.1): slab(m, at(0, y), mul(w, 1.46 if y < 4 else 1.85), mul(u, .12), mul(d, .42 if y < 4 else .5), OAK, "xXy" if y < 4 else "y")
        for k in range(6):                                          # thick books, no two alike; one after the other they catch fire
            row, c = divmod(k, 3); h = (.62, .72, .52)[(k + i) % 3]; lit = burn > .25 + .11 * ((k * 5 + i) % 6); slab(m, at(-1.0 + c * .98, (.37, 2.22)[row] + h, 0), mul(w, (.44, .32, .4)[(k * 2 + i) % 3]), mul(u, h), mul(d, .3), ((WINE, PLUM, BRASS, CHAR)[(k + i) % 4] if not lit else (RUST, FIRE)[(k + i) & 1]), "xXyY" if lean > .04 else "yY", not lit)
        f = ease((t - 9) / 8) * (1 + .15 * sin(t * .9 + i))          # flames on the case: small while it stands, on boards and books while it lies in the great fire
        if f > .05: flame(m, at(-.9, 4.2 if lean < .5 else 3.2, 0 if lean < .5 else .4), .24 * f, 1.5 * f, i, (FIRE, RUST), t + i); flame(m, at(.75, 4.2 if lean < .5 else 1.2, 0 if lean < .5 else .4), .2 * f, 1.15 * f, i + 1, (GOLD, FIRE), t - i)
    else:                                                          # it breaks: charred boards thrown out over the edge of the circle, still glowing at one end
        q = t - 38; k = ease(q / 22)
        for j in range(3):
            b = a + (j - 1) * .42; r = 3.0 + (2.4 + j * .5) * k; y = max(.12, .5 + (.26 + .05 * j) * q - .013 * q * q); s = q * (.16 + .05 * j) * (1 if y > .13 else 0); z = 1 - .55 * clamp((q - 14) / 12); c = add(C, (cos(b) * r, y, sin(b) * r)); x = (cos(b + s) * .85 * z, sin(s) * .5 * z, sin(b + s) * .85 * z)
            m.box(c, x, (0, .1, 0), (-sin(b + s) * .24 * z, 0, cos(b + s) * .24 * z), CHAR); m.cube(add(c, x), .15 * z, FIRE, lit=False)

def effect(m, t):
    grow, burst = ease((t - 24) / 7), ease((t - 42) / 22); live = 1 - clamp((t - 54) / 10)
    for i in range(5): shelf(m, i, t)
    # the edge on the true hit radius: broken charred kerb stones, no two the same length, a live coal on each. It runs shut while the cases rise
    n = 13; k = ease(t / 10)
    for s in range(int(n * k)):
        a = tau * (s + .5) / n - pi / 2 + .06 * sin(s * 3.1); l, h = (.95, .7, 1.1, .82)[s % 4], (.2, .3, .16)[s % 3] * live; o, x = (cos(a), 0, sin(a)), (-sin(a), .06 * sin(s * 2), cos(a))
        if live > .1: p = add(C, mul(o, AREA)); slab(m, add(p, (0, h, 0)), mul(x, l), (0, h, 0), mul(o, .24), (KERB, CHAR)[s & 1], "y"); slab(m, add(p, (0, 2 * h + .03, 0), mul(x, .3 * sin(s))), mul(x, l * .42), (0, .05, 0), mul(o, .13), (FIRE, RUST, GOLD)[s % 3], "yxX", False)
    # the great fire: stepped tongues, dark ones outside, gold ones inside; the two rings turn against each other
    if grow > .02:
        g = grow * (1 - .8 * burst); no = 6; ni = 4
        if g > .05:
            for j in range(no): a = j * tau / no + t * .06; flame(m, add(C, (cos(a) * 1.55 * grow, 0, sin(a) * 1.55 * grow)), .8 * g, (4.7 + .9 * sin(t * .5 + j * 2.1)) * g, a, (FIRE, RUST, RUST, DEEP), t + j, (cos(a) * -.12, sin(a) * -.12))
            for j in range(ni): a = j * tau / ni - t * .1; flame(m, add(C, (cos(a) * .62, .2 * g, sin(a) * .62)), .62 * g, (6.6 + 1.1 * sin(t * .7 + j * 1.6)) * g, a, (HOT, GOLD, GOLD, FIRE), t - j)
        if live > .1: m.glow(add(C, (0, 2.2, 0)), 3.2 * (g + .15 * live), 0xFFFF8A30, .8 * live)
    # pages: torn loose as the shelves lean, carried up and round, each folding on its own beat
    q = t - 20
    if q > 0:
        for j in range(5 if t < 38 else 14):
            r = (3.4 + 1.2 * sin(j * 2.3)) * (.7 + .5 * ease(q / 25)); a = j * 2.4 + t * (.05 + .012 * (j % 3)); y = 1.6 + (j % 5) * .8 + q * .085; e = t * .3 + j; z = live * .9; f = .5 + .3 * sin(e)
            if z > .1: x, v = (cos(a) * .3 * z, 0, sin(a) * .3 * z), (-sin(a) * cos(f) * .38 * z, sin(f) * .38 * z, cos(a) * cos(f) * .38 * z); slab(m, add(C, (cos(a) * r, y, sin(a) * r)), x, v, mul((sin(a) * sin(f), cos(f), -cos(a) * sin(f)), .03), PAPER if j % 3 else FIRE, "xXy", j % 3 > 0)
