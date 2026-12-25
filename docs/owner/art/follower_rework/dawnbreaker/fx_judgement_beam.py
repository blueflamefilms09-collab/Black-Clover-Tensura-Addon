"""Judgement Beam (ultimate, Dawnlight Judgement): a Dawnlight of pure sun grows from his raised sword and falls along the lane"""
import os, sys; sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dawn_shapes import *
DURATION, MOMENTS, SIZE, CENTER, YAW = 56, (12, 24, 40), 26.5, (0, 4.6, 10.6), -60
LEN, HALF = 24., 3.5                                   # the real lane of the row
Z = (0, .06, .30, .55, .80, 1.); W = (.45, 1., .96, .92, .80, .02)

def fall(t): return smooth(((t - 13) / 7)) ** 1.5
def pose(t): u, d = out(t / 8), fall(t); return {"arm_r": [30 + 70 * u - 88 * d, 6 - 4 * d, 0], "arm_l": [20 + 78 * u - 86 * d, -10, 0], "leg_r": [-14 * d, 0, 0], "leg_l": [24 * d, 0, 0], "body": [0, 0, 0]}

def effect(m, t):
    up, d, brk = out(t / 11), fall(t), clamp((t - 30) / 22); el = pi / 2 * (1 - d); D, U, X = V(0, sin(el), cos(el)), V(0, cos(el), -sin(el)), V(1, 0, 0)
    B = V(0, 1.9 * (1 - d) + .42, .9 + .5 * d); L = (8.5 * up + (LEN - 1.4 - 8.5) * d); w = (.95 + (HALF - .95) * d) * up; th = .34 + .1 * d
    # 1 the blade: bevels, a groove of white light, sharp orange edges. Lying down, its edges are the edges of the hit area. It breaks from the tip back
    for i in range(5):
        b = out((brk * 1.9 - (4 - i) * .20)) if brk else 0.
        if b >= .97: continue
        lift = V(0, (1.6 + 2.2 * rnd(i, 4)) * b, 0); k = 1 - .75 * b; mid = B + D * L * (Z[i] + Z[i + 1]) / 2 + lift; roll = (.9 if i % 2 else -.9) * b; Xr, Ur = X * cos(roll) + U * sin(roll), U * cos(roll) - X * sin(roll)
        P = lambda z, x, y: mid + D * (L * (z - (Z[i] + Z[i + 1]) / 2)) * k + Xr * x * k + Ur * y * k; z0, z1, a, c = Z[i], Z[i + 1], w * W[i], w * W[i + 1]
        for sg in (1, -1):
            m.face([P(z0, -a * .24, th * sg), P(z0, a * .24, th * sg), P(z1, c * .24, th * sg), P(z1, -c * .24, th * sg)], WHITE, Ur * sg, lit=False)
            for s in (1, -1): m.face([P(z0, s * a * .24, th * sg), P(z0, s * a * .84, th * .45 * sg), P(z1, s * c * .84, th * .45 * sg), P(z1, s * c * .24, th * sg)], (CREAM, SUN)[i & 1], Ur * sg + Xr * s * .25); m.face([P(z0, s * a * .84, th * .45 * sg), P(z0, s * a, 0), P(z1, s * c, 0), P(z1, s * c * .84, th * .45 * sg)], ORANGE, Ur * sg + Xr * s * .4, lit=False)
        if b: 
            for z, sg in ((z0, -1), (z1, 1)): e = w * W[i + (sg > 0)]; m.face([P(z, -e * .84, -th * .45), P(z, e * .84, -th * .45), P(z, e * .84, th * .45), P(z, -e * .84, th * .45)], ORANGE, D * sg, lit=False)
    # 2 the guard: his halo as the sun hub, and three feathers to each side
    g = up * (1 - out((t - 38) / 12))
    if g > .03:
        halo(m, B, U, (.75 + .55 * d) * g, .12, t * .09, rays=8, ray=(.7 + .5 * d) * g, segs=12); m.gem(B, U, .5 * g, 1.1 * g, SUN, t * .1, lit=False)
        for s in (1, -1):
            for j in range(3): a = .10 + .30 * j + .10 * sin(t * .2 + j); feather(m, B + X * s * .7 * g, X * s * cos(a) + D * sin(a), D, (2.5 - .45 * j + 1.1 * d) * g, .55, .13, quill=False)
    # 3 where it lands: a crest of rays jumps up along both edges, from his feet to the end of the lane
    for i in range(8):
        x = (t - 19 - i * .6) / 10
        if 0 < x < 1:
            for s in (1, -1): h = (1.5 + 1.1 * rnd(i, s + 2)) * sin(pi * min(1, x * 1.3 + .15)) if x < .65 else (1.5 + 1.1 * rnd(i, s + 2)) * (1 - x) / .35 * .5; m.gem(V(s * (HALF + .15 + .5 * x), h * .35, 2.2 + i * 2.95), V(s * .5, 1, .3), .3, h * 1.9 + .1, (GOLD, ORANGE, SUN)[(i + (s > 0)) % 3], i)
    r = (t - 19) / 12                                     # the halo runs down the blade and shows which way the light goes
    if 0 < r < 1: halo(m, V(0, .6, 0) + V(0, 0, 2.5 + 20 * r), (0, 0, 1), (2.2 - .9 * r) * out(r * 5), .13 * (1 - r * .5), -t * .16, rays=8, ray=.9 * (1 - .6 * r), segs=14)
    # 4 light drawn into the raised blade; loose feathers and sparks when it breaks
    for k in range(8):
        x = clamp((t - k * .7) / 9)
        if 0 < x < 1: a = k * 2.4 + 2.5 * x; m.cube(B + V(cos(a) * 3.2 * (1 - x), 1 + 7 * rnd(k) * x, sin(a) * 3.2 * (1 - x)), .13 * sin(pi * x), SUN, lit=False)
    for k in range(7):
        x = clamp((t - 33 - (6 - k) * 1.4) / 15)
        if 0 < x < 1: a = k * 2.4 + 1.6 * x; feather(m, V((rnd(k) - .5) * 5, .6 + 3.6 * x - .8 * x * x, 3 + k * 3.1), V(cos(a), .5, sin(a)), V(-sin(a), .4 * sin(t * .3 + k), cos(a)), 1.25 * sin(pi * x) ** .5, .4, .08, quill=False)
    if t < 20: m.glow(B + D * L * .5, 2.2 * up, 0xFFFFC860, .7 * up)
    m.glow(B, 1.6 * g, 0xFFFFD070, .8 * g)
