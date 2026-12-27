"""Cinder Sage, defence: Smoulder Ward. Broken hearths light up round him, charred book covers guard him, a heart of coal warms, then the hearths shove outward"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__))); from hearth import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 56, (7, 26, 47), 8.6, (0, 1.35, 0), -28
AREA = 3.5; BRICK, SOOT, MORTAR, LEATHER = 0xFF7E4238, 0xFF54343A, 0xFF8E8088, 0xFF7A3A2C

HIDE = (3, DURATION, ("pages",))                                  # the circling pages join the covers: his lifted cloak would sweep through them
def pose(t): k, b = ease(t / 8), ease((t - 40) / 5); return {"arm_r": [18 + 30 * k - 24 * b, 6 + 12 * k, 0], "arm_l": [22 + 40 * k + 20 * b, 14 + 24 * k, 0]}

def effect(m, t):
    b = ease((t - 40) / 14); q = max(0, t - 40); live = 1 - clamp((t - 46) / 10)
    # ten little hearths of broken brick, open to the inside: a sill, two uneven cheeks, a coal in the hollow. They are what shoves
    for i in range(10):
        a = i * tau / 10 + pi / 2; s = back((t - i * .8) / 6)
        if t < i * .8: continue
        r = AREA - .3 + 1.5 * b; tip = min(.55, .07 * q); y = max(0, .16 * q - .017 * q * q); x, d = (-sin(a), 0, cos(a)), (cos(a), 0, sin(a)); up = (d[0] * sin(tip), cos(tip), d[2] * sin(tip)); out = (d[0] * cos(tip), -sin(tip), d[2] * cos(tip)); base = (d[0] * r, y, d[2] * r)
        at = lambda u, v, w: add(base, mul(x, u * s), mul(up, v * s), mul(out, w * s)); hs = lambda w, h, e: (mul(x, w * s), mul(up, h * s), mul(out, e * s)); l, g = (.42, .62, .5)[i % 3], (.7, .36, .5, .28)[i % 4]
        slab(m, at(0, .1, 0), *hs(.56, .1, .32), SOOT, "y"); slab(m, at(-.42, .2 + l / 2, 0), *hs(.13, l / 2, .28), BRICK, "y", top=MORTAR); slab(m, at(.42, .2 + g / 2, 0), *hs(.13, g / 2, .28), (BRICK, SOOT)[i & 1], "y"); slab(m, at(0, .3, .2), *hs(.3, .12, .09), BRICK, "yxX")
        z = s * live * (1 + .1 * sin(t * .5 + i)); slab(m, at(0, .3, -.03), mul(add(x, mul(out, .5)), .17 * z), mul(up, .13 * z), mul(add(out, mul(x, -.5)), .15 * z), RUST, "y", False, GOLD)
    # low stepped flames in every second hearth
    for i in range(5):
        a = i * tau / 5 + pi / 2; f = ease((t - 6 - i) / 6) * (1 - b) * (.85 + .2 * sin(t * .8 + i * 2.1))
        if f > .05: flame(m, (cos(a) * (AREA - .33), .4, sin(a) * (AREA - .33)), .2 * f, 1.15 * f, a, (GOLD, FIRE, RUST), t + i)
    # six charred book covers at hip height, turning the other way: the cushion. Face and chest stay free. On the break each splits at its spine
    for i in range(6):
        a = -i * tau / 6 - t * .05; k = ease((t - 9 - i * .6) / 7) * live
        if k <= .05: continue
        r = 1.35 + .35 * k + 1.5 * b; y = .72 + .1 * sin(t * .16 + i * 1.9) + .25 * b; d, x = (cos(a), 0, sin(a)), (-sin(a), 0, cos(a)); c = add(mul(d, r), (0, y, 0))
        slab(m, c, mul(x, .055 * k), (0, .42 * k, 0), mul(d, .075 * k), LEATHER, "yY")
        for s in (-1, 1):
            w = add(mul(x, s * .9), mul(d, -.43)); n = add(mul(d, .9), mul(x, s * .43)); p = add(c, mul(w, .28 * k + .5 * b), (0, .22 * s * b, 0)); slab(m, p, mul(w, .24 * k), (0, .4 * k, 0), mul(n, .04 * k), CHAR, "y", top=EDGE)
            slab(m, add(p, mul(w, .19 * k), (0, .33 * k, 0)), mul(w, .07 * k), (0, .08 * k, 0), mul(n, .055 * k), BRASS, "xXyY"); slab(m, add(p, (0, -.4 * k, 0)), mul(w, .24 * k), (0, .035 * k, 0), mul(n, .045 * k), FIRE, "xXyY", False)
    # the heart: a coal in the shape of a heart, dark crust, gold inside, a small hearth flame on it. Whoever is helped has one
    k = 1.25 * back((t - 14) / 7) * live
    if t > 14 and k > .05:
        c = (0, 2.78 + .06 * sin(t * .2) + .4 * b, 0); a = .55 * sin(t * .1) - .2; x, z = (cos(a), 0, sin(a)), (-sin(a), 0, cos(a)); beat = 1 + .07 * max(0, sin(t * .55))
        k *= beat; parts = ((-.17, .16, .15, .08, -.16, .145, .115, .065), (.17, .16, .15, .08, .16, .145, .115, .065), (0, -.02, .32, .1, 0, -.02, .275, .1), (0, -.185, .21, .065, 0, -.185, .165, .065), (0, -.305, .1, .055, 0, -.29, .055, .04))
        for j, (dx, dy, w, h, lx, ly, lw, lh) in enumerate(parts):         # crust and light in the same storeys, so neither can be sorted over the other
            slab(m, add(c, mul(x, dx * k), (0, dy * k, 0)), mul(x, w * k), (0, h * k, 0), mul(z, .1 * k), CHAR, "y" if j < 2 else "yY"); slab(m, add(c, mul(x, lx * k), (0, ly * k, 0)), mul(x, lw * k), (0, lh * k, 0), mul(z, .115 * k), GOLD if j < 3 else FIRE, "xXyY", False)
        flame(m, add(c, (0, .25 * k, 0)), .06 * k, .3 * k, a, (GOLD, FIRE), t); m.glow(c, .5 * k, 0xFFFFB040, .6)
    # a few embers climb from the coals
    for i in range(8 if b <= 0 else 5):
        a = i * 2.4 + t * .04; g = (t * .05 + i * .29) % 1; r = AREA - .4 - 1.0 * g + 1.5 * b; z = .055 * (1 - g) * live + .01
        if live > .1: m.cube((cos(a) * r, .4 + 1.6 * g, sin(a) * r), z, (GOLD, HOT)[i & 1], lit=False)
