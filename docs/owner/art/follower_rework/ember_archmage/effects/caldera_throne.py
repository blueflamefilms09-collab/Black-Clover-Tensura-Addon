"""Caldera Throne, the domain: a crown of basalt feathers heaves up at the true reach, lava breaks out from a throne of black rock"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from plumage import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 100, (9, 52, 87), 30, (0, 1.2, 0), -24
VIEWS = {9: (-24, 20, 29, (0, .6, 0)), 52: (-24, 20, 29, (0, .6, 0)), 87: (-24, 20, 29, (0, .6, 0))}; CLOSE = {52: (-16, 13, 10, (0, 1.9, .6))}
R, RIM, CRACKS = 12., 14, 7

def pose(t): k, b = ease(t / 8), ease((t - 78) / 8); return {"arm_r": [18 + 74 * k - 60 * b, 6 + 10 * k, -14], "arm_l": [10 + 60 * k - 50 * b, 14 + 24 * k, 0]}
def crack(i):
    """five points: middle, and half width; uneven on purpose"""
    a = i * tau / CRACKS + .35; g = (-1) ** i; return [(V(cos(a + w) * r, 0, sin(a + w) * r), z * (1 + .25 * sin(i * 3.7 + r))) for r, w, z in ((1.5, 0, .34), (4.1, .17 * g, .44), (6.3, -.03 * g, .2), (8.6, .13 * g, .3), (11.1, -.02 * g, .05))]

def effect(m, t):
    b = t - 80; live = 1 - clamp((t - 92) / 8); burnt = clamp(b / 10)
    if live < .03: return
    # the rim: fourteen jagged basalt feathers on the real edge, leaning outward like the points of her crown, tall and short by turns; each has a glowing shaft up its inner side
    for i in range(RIM):
        a = i * tau / RIM - pi / 2; late = min(i, RIM - i) * 1.15; k = back((t - 1 - late) / 7)
        if t < 1 + late: continue
        d, x = V(cos(a), 0, sin(a)), V(-sin(a), 0, cos(a)); H = (4.9, 2.7, 4.0, 2.3)[i % 4] * (1 + .12 * sin(i * 2.7)); s = ease((b - i % 4) / 14); lean = .3 + .09 * sin(i * 2.1) + .75 * s; up = d * sin(lean) + V(0, cos(lean), 0) + x * .14 * sin(i * 1.7); inn = unit(np.cross(x, up)); inn = inn if inn @ d < 0 else -inn; root = d * (R + .1) + V(0, -.3 - H * (1 - k) * .9 - 1.2 * s, 0); w = 1.3 + .25 * (i % 4 == 0)
        # outline of a broken feather: wide root, a shoulder with a step, a tip that is off the middle
        L = [root - x * w * .95, root + up * H * .42 - x * w, root + up * H * .52 - x * w * .55, root + up * H + x * w * .2, root + up * H * .66 + x * w * .7, root + up * H * .3 + x * w * .85, root + x * w * .95]; ridge = [root + inn * .55, root + up * H * .72 + x * w * .1 + inn * .5]
        lit, dark = mix(0xFF634049, COAL, s * .5), ROCK2
        for q, e, c in (((L[0], L[1], ridge[1], ridge[0]), -x, dark), ((L[1], L[2], L[3], ridge[1]), -x + up * .4, dark), ((L[3], L[4], ridge[1], ridge[1]), x + up * .4, lit), ((L[4], L[5], ridge[0], ridge[1]), x, lit), ((L[5], L[6], ridge[0], ridge[0]), x, lit)): m.face(q, c, unit(inn + .5 * unit(e)))
        foot = (L[0] + L[6]) / 2; m.face([L[0], L[1], L[3], foot], ROCK, -inn); m.face([foot, L[3], L[4], L[6]], COAL, -inn)
        # the shaft of the feather glows: one thin vein up the ridge
        v = lambda h, z: root + up * H * h + x * w * z + inn * .62; hot = mix((AMBER, FIRE)[i & 1], COAL, s * 1.4); m.face([v(.12, -.06), v(.44, .0), v(.74, .1), v(.4, .13)], hot, inn, lit=False)
        # a broken side shard at its foot, leaning away from it: the rim is a row of clumps, not of single stones
        z = 1 if i % 3 else -1; r0 = root + x * w * z * .7 - d * .12; r1 = root + x * w * z * 1.75 - d * .1; tip = root + x * w * z * 1.95 + up * H * (.38 + .1 * sin(i * 3))
        m.face([r0, r1, tip, tip], lit if z > 0 else dark, inn); m.face([r0, r1, tip, tip], ROCK2, -inn)
    # lava cracks: one connected, uneven line of glowing rock per crack, sunk between two broken dark lips; it opens from the throne outward and goes dark from the rim inward
    for i in range(CRACKS):
        P = crack(i)
        for j in range(4):
            k = ease((t - 6 - j * 3) / 5); cool = clamp((b + 2 - (3 - j) * 3) / 6)
            if k <= .02 or live < .05: continue
            (p, w0), (q, w1) = P[j], P[j + 1]; q = p + (q - p) * k; dd = unit(q - p); s = V(-dd[2], 0, dd[0]); y = V(0, .03, 0); w0, w1 = w0 * live, w1 * live
            m.face([p - s * w0 + y, q - s * w1 + y, q + s * w1 + y, p + s * w0 + y], mix((FIRE, FIRE, RED, RED)[j], COAL, cool), (0, 1, 0), lit=False)
            if j < 2 and cool < .6: c0, c1 = p + (q - p) * .05, p + (q - p) * .95; m.face([c0 - s * w0 * .4 + y * 2, c1 - s * w1 * .3 + y * 2, c1 + s * w1 * .3 + y * 2, c0 + s * w0 * .4 + y * 2], (GOLD, AMBER)[j], (0, 1, 0), lit=False)
            for x in (-1, 1):                                     # the lip: a broken ridge, higher in the middle than at its ends
                e0, e1 = p + s * x * w0, q + s * x * w1; o0, o1 = p + s * x * (w0 + .3) + dd * .15, q + s * x * (w1 + .16) - dd * .25 * (j < 3); top = (e0 + e1) / 2 + s * x * .12 + dd * .5 * sin(i * 2 + j * 3 + x) + V(0, (.2 + .1 * sin(i + j * 2 + x)) * live, 0)
                m.face([e0, e1, top, top], ROCK2, -s * x + V(0, .6, 0)); j < 2 and m.face([o0, top, o1, (o0 + o1) / 2], ROCK, s * x + V(0, .8, 0))
        # with every pulse (20 ticks) a molten drop runs outward along the crack: orange body, a small hot spot on its back
        g = ((t - 20) % 20) / 14
        if 20 <= t < 82 and g < 1: j = min(3, int(g * 4)); f = g * 4 - j; (p, _), (q, _) = P[j], P[j + 1]; dd = unit(q - p); c = p + (q - p) * f + V(0, .2, 0); m.gem(c, dd + V(0, .25, 0), .27, 1.25, FIRE, pi / 4, lit=False); z = V(-dd[2], 0, dd[0]) * .11; e = c + V(0, .24, 0); m.face([e - dd * .3 - z, e + dd * .1 - z, e + dd * .1 + z, e - dd * .3 + z], GOLD, (0, 1, 0), lit=False)
    # three vents between the cracks spit on their own beat: a small cone of rock, a tongue of fire, a round drop with an orange body above it
    for i in range(3):
        a = i * tau / 3 + 1.0; r = 6.4 + .9 * (i & 1); c = V(cos(a) * r, 0, sin(a) * r); k = back((t - 14 - i * 2) / 6) * live
        if t < 14 + i * 2 or k < .05: continue
        rock(m, c + V(0, .3 * k, 0), (.85 * k, 0, .1), (0, .42 * k, 0), (-.1, 0, .8 * k), (ROCK, ROCK2)[i & 1], .42, .1, cap=False); g = ((t * (1.1 - .1 * i) + i * 9) % 26) / 26; h = sin(g * pi) * (1 - clamp(b / 6))
        if h > .08: m.gem(c + V(0, .7 + .8 * h, 0), (.12 * sin(t * .4 + i), 1, 0), .34 * h, 2.6 * h, FIRE, t * .2, lit=False); m.gem(c + V(.1, 1.3 + 2.2 * h, 0), (.2, -1, 0), .2 * h, .6 * h, AMBER, -t * .3, lit=False)
    # the throne: black seat and arms, a back like an opened tail of five stone quills with fire in them; the red gem sits in a socket in the middle quill
    k = back((t - 4) / 10); s = ease((b - 2) / 12)
    if t > 4:
        z = -1.15; sink = V(0, -2.2 * (1 - k) - .9 * s, 0); m.box(V(0, .1, z + .1) + sink, (1.5, 0, 0), (0, .16, 0), (0, 0, 1.0), ROCK2); m.box(V(0, .62, z - .05) + sink, (.72, 0, 0), (0, .4, 0), (0, 0, .5), ROCK)
        for x in (-1, 1): rock(m, V(x * .88, .85, z) + sink, (.19, 0, 0), (0, .7, 0), (0, 0, .6), ROCK2, .8); m.cube(V(x * .88, 1.52, z + .3) + sink, .13, AMBER, lit=False)
        for i, (w, L) in enumerate(((0, 4.1), (-.36, 3.4), (.36, 3.4), (-.74, 2.7), (.74, 2.7))):
            o = ease((t - 9 - i) / 7); u = V(sin(w * o + .5 * s * (i % 2 * 2 - 1) * (i > 0)), cos(w * o), -.16 - .5 * s); feather(m, V(w * .9, .5, z - .55 - .05 * i) + sink, u, (0, .1, 1), L * k, 1.05, (ROCK2, ROCK)[i & 1], mix((FIRE, RED, RED, FIRE, FIRE)[i], COAL, s * 1.3), .13, .62)
        u = unit(V(0, 1, -.16 - .5 * s)); n = unit(np.cross((1, 0, 0), u)); n = n if n[2] > 0 else -n; g = V(0, .5, z - .55) + sink + u * 3.0 * k + n * .2; m.face([g + u * .62, g - V(.36, 0, 0), g - u * .62, g + V(.36, 0, 0)], COAL, n); m.gem(g + n * .03, u, .2 * k, .8 * k, GEM if s < .4 else WINE, pi / 4, lit=False)
        if s < .5: m.glow(V(0, 2.6, z - .5) + sink, 2.0 * k, 0xFFFF7A2A, .45 * (1 - 2 * s))
    # ash and embers climb over the whole crater, slow
    for i in range(5):
        a = i * 2.4 + t * .012; r = 2.5 + 8 * (i * .37 % 1); g = (t * .02 + i * .31) % 1; z = .11 * sin(g * pi) * live
        if z > .02: m.cube((cos(a) * r, .3 + 4.2 * g, sin(a) * r), z, (AMBER, GOLD, ROCK)[i % 3], lit=False)
