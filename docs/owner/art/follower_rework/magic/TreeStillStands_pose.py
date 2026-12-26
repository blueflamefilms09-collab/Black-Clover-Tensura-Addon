"""The Tree Still Stands (ultimate, 12 blocks): the shield comes down, the ground becomes a slice of the World-Tree, and the tree grows over everyone inside"""
from math import sin, cos, pi, tau
import numpy as np
DURATION, MOMENTS, SIZE, CENTER, YAW = 80, (14, 40, 71), 25, (0, 4.4, 0), -30
EXTRA = [("the shield bites, the first ring opens, tick 9", 9, -40, 14, 9, (0, 1.4, 0)), ("under the tree: roots braid up behind them, tick 40", 40, -24, 5, 13, (0, 3.6, 0)), ("from above and behind, tick 44", 44, 160, 34, 30, (0, 3, 0))]
DARK, BARK, WOOD, PALE = 0xFF4A2F20, 0xFF6B4A2D, 0xFF93693A, 0xFFC79B5C
MOSS, LEAF, LIT, SUNL = 0xFF4C6622, 0xFF437A2D, 0xFF7FAE3E, 0xFFC6DA62
HONEY, GOLD, HOT = 0xFFC98A34, 0xFFF0C75C, 0xFFFFF0B4
DEEP, WATER, FOAM = 0xFF33B0B8, 0xFF7FE9E4, 0xFFE6FFFB
clamp = lambda x: min(1., max(0., x)); out = lambda x: 1 - (1 - clamp(x)) ** 3; fall = lambda x: clamp(x) ** 2; rnd = lambda k, s=0: (sin(k * 12.9898 + s * 78.233) * 43758.5453) % 1
def back(x): x = clamp(x); return 1 + 2.2 * (x - 1) ** 3 + 1.2 * (x - 1) ** 2          # overshoots a little, then settles
polar = lambda a, r, y=0.: np.array((sin(a) * r, y, cos(a) * r))
TREE = np.array((0, 0, -3.4))                                                         # it grows behind them
END = 62                                                                              # from here on it breaks

def ease(x): x = clamp(x); return x * x * (3 - 2 * x)

def pose(t):
    """0-5 the shield goes up and they lean back on one root, 8 it strikes the ground, 11-30 the open hand lifts the tree out of the earth, holds and breathes, 62 on it opens and lets go"""
    up = ease(t / 5); hit = fall((t - 5.5) / 2.5); rest = ease((t - 9) / 6); grow = ease((t - 12) / 16); go = ease((t - 63) / 12); br = sin(t * .16) * grow * (1 - go)
    shield = 12 + 72 * up - 80 * hit + 8 * rest + 1.5 * br
    hand = 30 - 34 * up + 20 * hit + 118 * grow + 3 * br - 100 * go
    step = 16 * up - 30 * hit + 6 * rest + 8 * go
    return {"arm_l": [shield, 17 + 4 * up * (1 - hit), 30 - 8 * up * (1 - hit)], "arm_r": [hand, 18 + 26 * grow * (1 - .6 * go), -30 + 14 * grow], "leg_r": [step, 6, 0], "leg_l": [-step, 6, 0]}

def strand(k, s):
    """where trunk root k stands at height share s: six roots start wide, braid tight, and open again as boughs"""
    a = k * tau / 6 + .2 + s * 2.3; r = (1.9 + .5 * (k % 2)) * (1 - s) ** 2.2 + .52 + 2.9 * clamp((s - .62) / .38) ** 1.5; return TREE + polar(a, r, 8.4 * s ** .92)

def slab(m, a0, a1, r0, r1, y, colour, hot=None, lift=0., turn=0.):
    """one block of a year ring: top, outer wall, inner wall. a hot ring has a lit top"""
    a0, a1 = a0 + turn, a1 + turn; P = lambda a, r, h: polar(a, r, h + lift); mid = (a0 + a1) / 2
    m.face([P(a0, r0, y), P(a1, r0, y), P(a1, r1, y), P(a0, r1, y)], hot or colour, (0, 1, 0), hot is None)
    m.face([P(a0, r1, 0), P(a1, r1, 0), P(a1, r1, y), P(a0, r1, y)], colour, polar(mid, 1))
    if y > .2: m.face([P(a0, r0, 0), P(a1, r0, 0), P(a1, r0, y), P(a0, r0, y)], colour, -polar(mid, 1))      # the inner wall shows only on the high bark rim

def effect(m, t):
    gone = clamp((t - END) / 16)
    # 1. the ground becomes the slice: rings run outward one after another, each a real low step of wood. The river's bed stays open through all of them
    for i, (r, w, c, hot) in enumerate(((2.1, .55, HONEY, GOLD), (4.5, .85, WOOD, None), (7.4, .60, HONEY, GOLD), (10.9, 1.1, BARK, None))):
        go = out((t - 6 - i * 3.2) / 6); br = clamp((t - END - 1 - (3 - i) * 1.6) / 9)
        if go <= 0 or br >= 1: continue
        n = (8, 8, 10, 10)[i]; rr = r * (.55 + .45 * go); y = (.10 + .02 * i + .34 * (i == 3)) * back((t - 6 - i * 3.2) / 8) * (1 - br)
        gap = .11 * 5 / rr + .02
        for s in range(n):
            a0, a1 = .46 + gap + (pi - 2 * gap) * (s % (n // 2)) / (n // 2) + pi * (s >= n // 2), .46 + gap + (pi - 2 * gap) * (s % (n // 2) + 1) / (n // 2) + pi * (s >= n // 2)
            cut = .02 + br * .09; slab(m, a0 + cut, a1 - cut, rr, rr + w * go, max(.02, y), c, hot, br * (.5 + rnd(s, i)) * 1.4 * (1 - br), (-1) ** i * br * .25)
    # 2. the river: it leaves the shield, runs both ways through the open bed, and climbs the trunk
    run = out((t - 9) / 14) * (1 - fall((t - END) / 12)); pts = [polar(.46 + .10 * sin(j * 2.1) * (j not in (0, 5)), -11.4 + 22.8 * j / 6, .09) for j in range(7)]
    if run > .02:
        for j in range(6):
            p, q = pts[j], pts[j + 1]; a, b = clamp(run * 3.4 - abs(j - 2.5) + .4), 1
            if a > 0: near, far = (q, p) if j < 3 else (p, q); m.bar(near, near + (far - near) * a, .13, (WATER, DEEP)[j % 2], lit=False)
        for j in range(3): u = ((t * .035 + j / 3) % 1) * 2 - 1; m.gem(polar(.46, u * 11 * run, .28), (0, 1, 0), .13, .34, FOAM, t * .2 + j, lit=False)
    # 3. the tree: six roots burst out, arch, braid into one trunk and open as boughs
    grow = out((t - 11) / 20)
    for k in range(6):
        o = clamp(gone * 1.7 - .1 * k); N = 6
        for j in range(N):
            s0, s1 = j / N, (j + 1) / N; g = clamp(grow * 1.08 * N - j)
            if g <= 0: break
            p, q = strand(k, s0), strand(k, s1); q = p + (q - p) * g; h = (.46 - .27 * s0) * (.55 + .45 * g) * (1 - o ** 3)
            if o > 0: drift = polar(k * tau / 6 + j, 1.6 * o * (1 + s0)) - np.array((0, 5.5 * s0 * o * o, 0)); mid = (p + q) / 2 + drift; half = (q - p) / 2 * (1 - .35 * o); p, q = mid - half, mid + half; p[1], q[1] = max(p[1], h), max(q[1], h)
            if h > .03: m.bar(p, q, h, (BARK, WOOD, DARK, WOOD, BARK, PALE)[k])
        w = out((t - 9 - k * .7) / 6) * (1 - o)                                         # and a side root that grips the ground
        if w > .05: a = k * tau / 6 + .5; c = TREE + polar(a, 2.3); m.bar(c + (0, .5 * w, 0), c + polar(a, 2.2 * w, -.42 * w + .5 * w - .1), .26 * w, (WOOD, BARK)[k % 2])
    # 4. the river inside the trunk: a line of sap light between the roots
    sap = clamp((t - 22) / 8) * (1 - clamp(gone * 3))
    if sap > .05: m.bar(TREE + (0, .4, .0), TREE + (0, .4 + 6.2 * sap, 0), .30, WATER, lit=False)
    # 5. the crown: clumps of leaves over everyone inside; they arrive one by one, breathe, and fall apart
    for k in range(11):
        ring = k > 0 and (k - 1) % 2; a = k * tau / 10 + .3; r = 0 if k == 0 else (5.6 if ring else 3.3); b = back((t - 23 - k * .7) / 7) if t > 23 + k * .7 else 0; o = clamp(gone * 1.5 - rnd(k, 3) * .4); b *= 1 - o ** 3
        if b < .05: continue
        c = TREE * .6 + polar(a, r, (10.0 if k == 0 else 8.1 if ring else 9.2) + .10 * sin(t * .11 + k) - 5 * o * o); s = (1.9, 1.35, 1.6)[k % 3] * b; y = a + .05 * sin(t * .09 + k)
        x, z = np.array((cos(y), 0, -sin(y))), np.array((sin(y), 0, cos(y))); m.box(c, x * s, (0, s * .46, 0), z * s, (LEAF, LIT, LEAF, MOSS)[k % 4]); u, v = x * cos(.6) + z * sin(.6), z * cos(.6) - x * sin(.6); m.box(c + (.12 * s, s * .60, 0), u * s * .66, (0, s * .24, 0), v * s * .66, (LIT, SUNL)[k % 2])
    # 6. leaves come down slowly, faster and more golden when it ends
    if t > 26:
        for k in range(6):
            u = ((t - 26) * (.013 + .012 * gone) + rnd(k)) % 1; a = k * 2.4 + t * .012; f = np.array((cos(t * .15 + k), .5 * sin(t * .2 + k), sin(t * .15 + k))) * .22; size = clamp(u * 6) * clamp((1 - u) * 6) * (1 - clamp((t - 76) / 4))
            if size > .05: m.box(polar(a, 1.6 + 5.2 * rnd(k, 5), 7.6 * (1 - u) + .15), f * size, np.cross(f, (0, 1, 0)) * .55 * size, (0, .035, 0), (LIT, GOLD, SUNL)[k % 3])
    # the bite of the shield
    bite = clamp((t - 6) / 2) * (1 - clamp((t - 13) / 6))
    if bite > 0:
        for k in range(6): a = k * tau / 6; e = out((t - 6) / 8); m.gem(np.array((.9, .12, .4)) + polar(a, .4 + 1.1 * e, .9 * e * (1 - e) * 2), polar(a, 1, .8), .12 * bite, .5 * bite, (GOLD, PALE)[k % 2], k, lit=k % 2 == 1)
    if sap > 0: m.glow(TREE + (0, 3.4, .4), 1.3 * sap, WATER, .35)
    if 7 < t < END: m.glow((.9, .8, .7), .9 * out((t - 7) / 4), GOLD, .5)
