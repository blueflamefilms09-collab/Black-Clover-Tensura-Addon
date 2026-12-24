"""The nine remade weapons of the lower-rank followers. PREVIEW ONLY.   <python with bpy> weapons.py [id ...]   -> ../meshes/"""
import json
import math
import os
import sys

import bpy  # noqa: F401  (first: it provides bmesh and mathutils)
import numpy as np
from mathutils import Vector

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kit import Kit, Mat, noise  # noqa: E402

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "meshes")
sin, cos, pi, rad = math.sin, math.cos, math.pi, math.radians

GOLD = "4a2a12 7d4a1a b0741f d9a231 f3cb58 fff0a8"
BRASS = "3a2412 653f1c 936028 bd8538 dcab55 f6d58e"
STEEL = "3b4254 5d677d 8792a8 b0bacb d5dce6 ffffff"
WHITE = "8b8fa6 b0b4c8 d0d3e0 e8e9f1 f7f7fb ffffff"
BLACK = "0e0b12 1a151e 28202a 3a2f38 52434a 756067"
CRIM = "2f0a12 551019 80182a a82a33 cf4a40 f07a58"
NAVY = "12143a 1f2560 2e3b8c 4458b4 6a83d6 9db4f0"


def bend(p, q, n):
    return [p + (q - p) * i / n for i in range(n + 1)]


# ------------------------------------------------------------------------------------------------ staffs
def cantors_cinderstaff():
    """Cinder Sage: a charred, slightly crooked branch, a second root wound round it, five claws closed on a burning coal."""
    k = Kit("cantors_cinderstaff")

    def cracks(P, n):
        a = np.abs(((P[:, 1] * .16 + np.arctan2(P[:, 2], P[:, 0] + .01) / 2 + .8 * noise(P * [.3, .25, .3], 1, 9)) % 1) - .5)
        yield (a < .06) & (P[:, 1] > 40), "ff7a1c", .95
        yield (a < .022) & (P[:, 1] > 40), "ffd76a", 1
    BARK = Mat("120b0f 21151a 35232a 4c343a 6a4b4c 93705f", "wood", .22, .50, decal=cracks)
    BARK2 = Mat("1a0f10 301b1b 4a2b26 6b4032 8f5b42 b98560", "wood", .2, .5)
    au, cr = Mat(GOLD), Mat(CRIM, "wrap", .12)
    path = [(1.0 * sin(y * .125), y, .7 * sin(y * .09 + 1)) for y in range(-1, 62, 4)]
    axis = lambda y: Vector((1.0 * sin(y * .125), y, .7 * sin(y * .09 + 1)))
    k.tube(path, lambda t: 1.18 - .22 * sin(pi * t) + (.55 * max(0, t - .86) / .14), BARK, "shaft", 6)
    k.tube([axis(y) + Vector((cos(y * .30) * 1.35, 0, sin(y * .30) * 1.35)) for y in np.arange(42, 62.1, 1.5)], lambda t: .30 + .30 * t, BARK2, "root", 4)
    for i, (y, a) in enumerate(((13, 40), (20, 200), (45.5, 300), (52, 110))):                           # snapped twigs
        c = axis(y)
        d = Vector((cos(rad(a)), .9, sin(rad(a))))
        k.tube([c, c + d * 1.7, c + d * 2.9 + Vector((0, .9, 0))], [.62, .42, .08], BARK2, f"twig{i}", 4)
    k.lathe([(-6.5, .05), (-4.4, .75), (-3.6, 1.5), (-1.2, 1.7), (.4, 1.35)], au, "ferrule", 6, axis(0) * 1)
    c = axis(31)
    k.tube([axis(y) for y in bend(25, 37, 4)], 1.55, cr, "grip", 6)
    for y in (24.6, 37.4):
        k.lathe([(-.7, 1.5), (-.7, 2.05), (.7, 2.05), (.7, 1.5)], au, f"ring{y}", 6, axis(y), caps=(False, False))
    top = axis(61)
    k.lathe([(-2.2, 1.5), (-1.6, 2.3), (.2, 2.6), (1.0, 2.1)], au, "collar", 8, top)
    for i in range(6):                                                                                   # collar teeth
        a = 2 * pi * i / 6
        k.shard(top + Vector((cos(a) * 2.35, -2.4, sin(a) * 2.35)), .55, 1.5, au, f"tooth{i}", rot=(180, 0, 0))
    O = Vector((top.x, 72.5, top.z))
    for i in range(5):                                                                                   # claws
        a = 2 * pi * i / 5 + .3
        big = 1.0 if i % 2 == 0 else .84
        prof = [(1.5, 0), (3.4, 2.0), (5.9, 5.2), (6.9, 9.4), (6.2, 13.6), (4.3, 17.0), (3.3, 19.6)]
        tw = lambda y: a + .035 * y
        P = [top + Vector((r * cos(tw(y)), y * big, r * sin(tw(y)))) for r, y in prof]
        k.tube(P, [1.15, 1.05, .95, .85, .68, .44, .06], BARK if i % 2 else BARK2, f"claw{i}", 5)
        o = Vector((cos(tw(9)), 0, sin(tw(9))))
        k.tube([P[3], P[3] + o * 1.5 + Vector((0, 1.0, 0)), P[3] + o * 1.9 + Vector((0, 2.7, 0))], [.55, .38, .05], BARK, f"thorn{i}", 4)

    def lava(P, n):
        q = noise((P - np.array(O)) * [1, 1, 1], .75, 21)
        r = noise(P, 1.0, 22)
        yield q < 2, "ff8a1e", .85
        yield q > .62, "ffc23c", 1
        yield (q > .62) & (r > .45), "fff3b0", 1
        yield q < .20, "e2431a", .6
    k.gem(O, 4.5, Mat("e2431a ff8a1e ffc23c", "metal", glow=("ff8a1e", 1), decal=lava), "coal", 2)
    k.lathe([(3.9, 1.9), (6.0, 1.2), (8.6, .05)], Mat("ff8a1e ffc23c fff3b0", glow=("ffb030", 1)), "flame", 5, O, caps=(False, False))
    for i, (a, h) in enumerate(((20, 4.6), (140, 5.4), (255, 4.1))):                                     # licking flames off the coal
        k.shard(O + Vector((cos(rad(a)) * 2.6, 4.6, sin(rad(a)) * 2.6)), .8, h * .8, Mat("ff6a14 ff9a2c ffd45c", glow=("ff9428", 1)), f"lick{i}", rot=(sin(rad(a)) * 12, 0, -cos(rad(a)) * 12))
    # tassel: cord, bead, cloth
    s = top + Vector((2.4, -1.4, 0))
    k.tube([s, s + Vector((1.4, -2.6, 0)), s + Vector((1.3, -5.2, 0))], .28, cr, "cord", 4)
    k.gem(s + Vector((1.3, -5.7, 0)), .85, au, "bead", 1)
    k.lathe([(0, .35), (-1.2, .95), (-5.6, 1.25)], cr, "tassel", 6, s + Vector((1.3, -6.2, 0)))
    # orbiting: the broken gold halo and six embers
    k.ring(8.8, .42, au, "halo", 26, 4, O, (74, 0, 14), a0=20, a1=340, layer=3)
    for i in range(4):
        a = rad(60 + i * 80)
        p = Vector((cos(a) * 8.8, sin(a) * 8.8, 0))
        k.box(p, (1.5, 1.5, 1.5), Mat("d9a231 ffe28a", glow=("ffb030", .9)), f"rune{i}", (0, 0, math.degrees(a) + 45), layer=3)
        k.xf(k.parts[-1]["bm"], O, (74, 0, 14))
    for i in range(6):
        a = 2 * pi * i / 6
        k.shard(O + Vector((cos(a) * (7.6 + i % 3 * 1.7), -5 + i * 3.1, sin(a) * (7.6 + i % 3 * 1.7))), .55, 1.1, Mat("ff7a1c ffd76a", glow=("ff9a2c", 1)), f"ember{i}", layer=4)
    k.orbit(3, O, (0, 1, 0), 1.6); k.orbit(4, O, (0, 1, 0), -2.4)
    k.halo(O + Vector((0, 1, 0)), 16, "ff5a10", "ffc860", strength=.50, squash=1.1)
    k.sheath(38, 64, 3.6, "ff5a10", strength=.42, tip="ffa030", fade=(1.6, .4))
    return k, 31, ("FFFFFF", .11, .62, 1.0), {}


def aurora_crook():
    """Aurora Maid (NEW item: her two hand props stay): a silver shepherd's crook; the ward lantern hangs in the bend with an aurora burning in it."""
    k = Kit("aurora_crook")
    band = lambda P, n: iter([((np.floor(P[:, 1]) % 9 == 0), "e7bd55", 0)])
    si, au = Mat("4a5a72 6f86a0 9ab4c8 c4d8e2 e6f2f4 ffffff", "wood", .10, .56, decal=band), Mat(GOLD)
    te, wh = Mat("0b2f38 10505a 187880 27a0a0 55c8bd 9cecdc", "wrap", .10), Mat("c4cfe8 dfe6f6 f3f6fd ffffff", base=.62)
    k.lathe([(-6, .05), (-3.8, .7), (-3, 1.35), (-1.4, 1.5), (0, 1.0)], au, "ferrule", 6)
    pts = [(0, y, 0) for y in (0, 12, 24, 36, 48, 58)]
    hook = [(0 + 8.2 - 8.2 * cos(rad(a)) - (1.6 * sin(rad(a))), 67 + 11.5 * sin(rad(a)), 0) for a in range(0, 196, 15)]
    end = [(16.2, 62.2, 0), (14.6, 60.6, 0), (13.0, 61.2, 0), (12.6, 62.9, 0)]
    k.tube(pts + hook + end, lambda t: 1.02 if t < .3 else 1.02 - .62 * (t - .3) / .7, si, "crook", 6)
    k.tube([(cos(y * .42) * 1.35, y, sin(y * .42) * 1.35) for y in np.arange(42, 60.1, 1.5)], .3, au, "vine", 4)
    k.tube([(0, y, 0) for y in bend(24, 35, 2)], 1.42, te, "grip", 6)
    for y in (23.6, 35.4, 41, 59.5):
        k.lathe([(-.55, 1.2), (-.55, 1.85), (.55, 1.85), (.55, 1.2)], au, f"ring{y}", 6, (0, y, 0), caps=(False, False))
    for i, a in enumerate(range(20, 176, 31)):                                                           # gold leaves along the outside of the crook
        c = Vector((8.2 - 8.2 * cos(rad(a)) - 1.6 * sin(rad(a)), 67 + 11.5 * sin(rad(a)), 0))
        o = Vector((-cos(rad(a)), sin(rad(a)) * .9, 0)).normalized()
        k.prism([(0, -.3), (1.1, .9), (.7, 2.4), (0, 3.9), (-.7, 2.4), (-1.1, .9)], 0, .35, au, f"leaf{i}", .2, c, (0, 0, math.degrees(math.atan2(-o.x, o.y)) - 28))
    # the lily and the bow where the crook starts
    for f in (1, -1):
        for i in range(6):
            a = i * 60 + (0 if f > 0 else 30)
            k.prism([(0, .4), (1.25, 1.8), (1.0, 3.3), (0, 4.8), (-1.0, 3.3), (-1.25, 1.8)], 1.55 * f, .32, wh, f"petal{f}{i}", .18, (0, 62.5, 0), (0, 0, a))
        k.gem((0, 62.5, 2.1 * f), 1.25, Mat("f3cb58 fff0a8", glow=("ffd970", .8)), f"lilyheart{f}", 1)
    for s in (1, -1):
        k.prism([(0, 0), (3.6 * s, 2.0), (4.4 * s, -.1), (3.4 * s, -1.9)], 0, .5, te, f"bow{s}", .25, (0, 57, 1.2))
        k.prism([(0, 0), (1.0 * s, -.3), (3.0 * s, -7.6), (2.0 * s, -6.9), (1.2 * s, -8.2)], 0, .3, te, f"tail{s}", .15, (0, 56.8, 1.3))
    k.box((0, 57, 1.5), (1.5, 1.7, 1.5), au, "knot", bevel=.3)
    # the lantern
    X, Y = 7.4, 66.5
    L = Vector((X, Y, 0))
    k.tube([(X, 78.1, 0), (X, 76.6, 0)], .3, au, "link", 4)
    k.ring(.95, .26, au, "loop", 8, 4, (X, 76.1, 0))
    k.lathe([(8.9, .3), (8.2, .8), (6.9, 1.2), (6.4, 2.2), (4.6, 4.6), (3.9, 4.8), (3.9, 3.6)], au, "roof", 6, L, caps=(True, False))
    k.lathe([(-6.4, .1), (-5.4, .9), (-4.9, 1.7), (-4.5, 4.4), (-3.5, 4.4), (-3.1, 3.6)], au, "base", 6, L)
    for i in range(6):
        a = rad(60 * i + 30)
        k.box(L + Vector((cos(a) * 3.9, .4, sin(a) * 3.9)), (.75, 7.4, .75), au, f"post{i}", (0, -60 * i - 30, 0))
        k.shard(L + Vector((cos(a) * 4.7, 4.9, sin(a) * 4.7)), .45, 1.5, au, f"finial{i}")

    def aurora(P, n):
        t = np.clip((P[:, 1] - Y + 3.4) / 7.2 + .12 * np.sin(P[:, 0] * 1.4 + P[:, 2]), 0, .999)
        for i, c in enumerate(("6ff5cf", "7fe3f7", "a9b8ff", "e29cff", "ff9ed8")):
            yield (t * 5).astype(int) == i, c, .62
    k.lathe([(-3.1, 3.3), (3.9, 3.3)], Mat("80f0d8 a0f0f0", glow=("80f0d8", .5), decal=aurora), "glass", 6, L, caps=(False, False))
    k.halo(L, 15, "4ff0c8", "e8fff6", strength=.46)
    for j, (c, ph, r) in enumerate(((("38f0b8", "58d8ff", "a88cff", "ff86dc"), 0, 7.6), (("ff86dc", "a88cff", "58d8ff", "38f0b8"), pi, 9.0))):       # two aurora bands round the lantern
        k.ribbon([L + Vector((cos(ph + t * 4.4) * r, -7 + 15 * t, sin(ph + t * 4.4) * r)) for t in np.linspace(0, 1, 11)], 1.9, c, layer=3 + j, strength=.85)
    for i in range(6):
        a = 2 * pi * i / 6
        k.shard(L + Vector((cos(a) * (6.3 + i % 2 * 2.4), -5 + 2.1 * i, sin(a) * (6.3 + i % 2 * 2.4))), .5, 1.25, Mat("a8ffe6 ffffff", glow=("c8fff0", 1)), f"star{i}", layer=3)
    k.orbit(3, L, (0, 1, 0), 1.3); k.orbit(4, L, (0, 1, 0), -.9)
    k.sheath(38, 60, 3.0, "38f0b8", strength=.36, tip="a88cff", fade=(1.5, .8))
    return k, 29.5, ("FFFFFF", .07, .68, 1.0), {}


# ------------------------------------------------------------------------------------------------ polearms
def zephyrs_sigh():
    """Gale Lancer: a slim jade lance, a long leaf blade with a wind-lit vein, two swept wings, one green ribbon."""
    k = Kit("zephyrs_sigh")
    ja = Mat("06281f 0d4433 176349 25875f 46b07c 90dfb0", "wood", .13, .5)
    au, wh, sk = Mat(GOLD), Mat(WHITE, "wrap", .1), Mat("2f7a4d 4aa568 74cf87 a8ecb0", "wrap", .12)
    k.lathe([(-9, .05), (-5.2, 1.15), (-4.2, 1.5), (-2.2, 1.5), (-1.2, 1.0), (0, 1.0)], au, "butt", 6)
    k.lathe([(0, .92), (30, 1.02), (84, .92)], ja, "shaft", 8, caps=(False, False))
    k.lathe([(27, 1.3), (39, 1.3)], wh, "grip", 8)
    for y in (6, 26.6, 39.4, 52, 68, 79):
        big = 1.75 if y in (26.6, 39.4, 79) else 1.4
        k.lathe([(-.6, 1.0), (-.35, big), (.35, big), (.6, 1.0)], au, f"ring{y}", 8, (0, y, 0), caps=(False, False))
    k.tube([(cos(y * .36) * 1.2, y, sin(y * .36) * 1.2) for y in np.arange(68, 80, 1.4)], .24, au, "vine", 4)
    k.lathe([(80, 1.3), (82, 1.9), (84.5, 1.7), (87, .9)], au, "socket", 8)

    def vein(P, n):
        e = np.abs(P[:, 0])
        yield (e < .55) & (P[:, 1] < 110), "c8ffd8", 1
        for s in range(5):                                                                              # leaf veins running out from the middle
            yield (np.abs(P[:, 1] - 90 - s * 3.6 - e * 1.1) < .5) & (e < 2.4) & (e > .5), "8ff0b4", .55
    bl = Mat("2a7a60 4aa884 7fd0a8 b4ecca e2fbe8 ffffff", "steel", .14, .56, decal=vein)
    hw = [(84, .9), (86, 2.2), (89, 3.6), (92, 4.0), (97, 3.55), (103, 2.6), (108, 1.6), (112.5, .5), (115, .02)]
    k.blade([(y, -w, w) for y, w in hw], .14, .85, bl, "blade", .36)
    for s in (1, -1):                                                                                    # swept wings: three feathers a side
        for j, (h, w, a) in enumerate(((10.5, 1.5, 34), (7.6, 1.25, 56), (5.2, 1.0, 80))):
            k.prism([(0, 0), (w * s, h * .25), (w * .95 * s, h * .62), (.1 * s, h), (-.45 * s, h * .5)], 0, .48 - j * .08, au if j != 1 else Mat("7fae92 b9dcc2 e2f4e4 ffffff", base=.6), f"fin{s}{j}", .22, (.8 * s, 82.4 - j * .7, 0), (0, 0, -a * s))
    k.gem((0, 83.2, 1.75), 1.0, Mat("4affa0 d8ffe8", glow=("7affb4", 1)), "gem", 1, (1, 1.3, .7)); k.gem((0, 83.2, -1.75), 1.0, Mat("4affa0 d8ffe8", glow=("7affb4", 1)), "gem2", 1, (1, 1.3, .7))
    R = [Vector((1.4 + t * 6.0, 79 - 17 * t + 1.6 * sin(t * 7), 1.0 * sin(t * 6))) for t in np.linspace(0, 1, 8)]   # the ribbon
    for i in range(7):
        k.loft([[R[i + q] + Vector((.9, .45, .14)) * f for f in (1, -1)] + [R[i + q] - Vector((.9, .45, .14)) * f + Vector((0, 0, .3)) for f in (1, -1)] for q in (0, 1)], sk, f"ribbon{i}", caps=(i == 0, i == 6))
    C = Vector((0, 95, 0))
    for j in range(2):                                                                                   # two streams of wind round the head
        k.ribbon([Vector((cos(j * pi + t * 6.6) * (3.0 + 4.6 * sin(pi * t)), 72 + 41 * t, sin(j * pi + t * 6.6) * (3.0 + 4.6 * sin(pi * t)))) for t in np.linspace(0, 1, 15)], 1.15, ("2fe08a", "9dffc8", "f0fff4"), layer=3, strength=.9)
    for i in range(5):
        a = 2 * pi * i / 5
        k.shard((cos(a) * 6.4, 78 + 6 * i, sin(a) * 6.4), .75, 1.5, Mat("46b07c a8ecb0", glow=("7affb4", .7)), f"leaf{i}", rot=(40, i * 50, 30), sides=3, layer=4)
    k.orbit(3, C, (0, 1, 0), 3.2); k.orbit(4, C, (0, 1, 0), 1.7)
    k.sheath(82, 121, 7.4, "1fd07a", strength=.36, tip="b0ffd0", fade=(.8, 1))
    return k, 33, ("FFFFFF", .10, .62, 1.0), {}


def seraph_wing_halberd():
    """War-Doll Seraph: porcelain and gold, a tall leaf blade between two crescents, small steel wings and a turning halo."""
    k = Kit("seraph_wing_halberd")
    au, po, na, wh = Mat(GOLD), Mat(WHITE, "wood", .07, .58), Mat(NAVY, "wrap", .12), Mat("9aa6d0 c2cbe6 e4e8f6 ffffff", "wood", .1, .58)
    k.gem((0, -4.2, 0), 1.7, au, "ball", 1)
    k.lathe([(-3.2, 1.0), (-1.8, 1.7), (-.6, 1.0)], au, "butt", 8)
    k.lathe([(-.6, 1.0), (84, 1.0)], po, "shaft", 8, caps=(False, False))
    k.lathe([(26, 1.35), (40, 1.35)], na, "grip", 8)
    for y in (12, 25.6, 40.4, 58, 74):
        b = 1.95 if y in (25.6, 40.4) else 1.6
        k.lathe([(-1.1, 1.0), (-.55, b), (.55, b), (1.1, 1.0)], au, f"joint{y}", 8, (0, y, 0), caps=(False, False))
    k.lathe([(78, 1.1), (80, 2.1), (83, 2.3), (85, 1.5), (88, 1.1)], au, "socket", 8)
    for f in (1, -1):
        k.gem((0, 82.2, 2.1 * f), 1.35, Mat("3f7cff 8fc4ff f0f8ff", glow=("6fb0ff", 1)), f"gem{f}", 1, (1, 1.35, .7))

    def inlay(P, n):
        x, y = np.abs(P[:, 0]), P[:, 1]
        yield (np.abs(x - (1.5 - (y - 88) * .045)) < .42) & (y < 107), "e0ab3c", 0
        yield (x < .5) & (y < 109) & (y > 90), "bfe0ff", 1
    k.blade([(y, -w, w) for y, w in ((85, .9), (87.5, 2.5), (91, 3.7), (95, 3.5), (101, 2.8), (107, 1.9), (113, .8), (117, .02))], .14, .95, Mat(STEEL, "steel", .13, .60, decal=inlay), "leaf", .34)
    for s in (1, -1):                                                                                    # crescents: open outward, gold spine inside
        O = Vector((8.6 * s, 95, 0))
        arc, spine = [], []
        for i in range(13):
            a = rad(112 + 136 * i / 12)
            w = 2.9 * sin(pi * i / 12) ** .75 + .04
            e = Vector((cos(a) * s, sin(a), 0))
            r0, r1 = 8.0 + .9, 8.0 - w + .9
            c0, c1, m = O + e * r1, O + e * r0, O + e * (r1 * .45 + r0 * .55)
            t = .75 * sin(pi * i / 12) ** .6 + .03
            arc.append([Vector((c0.x, c0.y, 0)), Vector((m.x, m.y, t)), Vector((c1.x, c1.y, .22 * t + .05)), Vector((c1.x, c1.y, -.22 * t - .05)), Vector((m.x, m.y, -t))])
            spine.append(O + e * (r0 + .25))
        # turned so the horns point outward: the hollow side faces away from the leaf blade
        k.loft(arc, Mat(STEEL, "steel", .13, .62), f"crescent{s}")
        k.tube(spine[1:-1], lambda t: .22 + .42 * sin(pi * t), au, f"spine{s}", 4)
        k.tube([(1.0 * s, 87.4, 0), (1.9 * s, 90.5, 0), (1.3 * s, 93.8, 0)], [.85, .7, .5], au, f"arm{s}", 4)
        for j, (h, a, w) in enumerate(((12.5, 62, 1.35), (10.4, 84, 1.3), (8.2, 106, 1.2), (6.0, 128, 1.05))):      # wing feathers under the head
            k.prism([(-w * .5, 0), (w * .8, h * .3), (w, h * .7), (.2, h), (-w * .7, h * .72), (-w * .8, h * .3)], 0, .34, wh, f"feather{s}{j}", .16, (1.3 * s, 80.8 - j * .7, (.25 + .22 * j) * (1 if j % 2 else -1)), (0, 0, -a * s))
            k.box((1.3 * s + sin(rad(a)) * h * .27 * s, 80.8 - j * .7 + cos(rad(a)) * h * .27, 0), (.55, h * .5, 1.5), au, f"quill{s}{j}", (0, 0, -a * s))
    H = Vector((0, 96, 0))
    k.ring(13.2, .42, Mat("f3cb58 fff0a8 ffffff", glow=("ffd860", .8)), "halo", 28, 4, H, layer=3)
    for i in range(8):
        a = rad(45 * i)
        k.shard(H + Vector((cos(a) * 13.2, sin(a) * 13.2, 0)), .85, 2.6 if i % 2 == 0 else 1.5, Mat("ffe28a ffffff", glow=("fff0b0", 1)), f"ray{i}", (0, 0, 45 * i - 90), layer=3)
    k.orbit(3, H, (0, 0, 1), 1.2)
    k.sheath(84, 121, 5.8, "5fa0ff", strength=.34, tip="ffffff", fade=(.8, 1))
    k.halo(H, 17, "4f8cff", "fff2c0", strength=.27, planes=1, flat=False)
    return k, 33, ("FFFFFF", .08, .66, 1.0), {}


# ------------------------------------------------------------------------------------------------ the greatsword
def sunbrand():
    """Dawnbreaker Knight: a long white blade with a burning fuller, a winged guard round a sun."""
    k = Kit("sunbrand")
    au, wh = Mat(GOLD), Mat("b8a890 d8ccb4 efe8d8 ffffff", "wood", .1, .6)

    def rays(cx, cy):
        def f(P, n):
            r, a = np.hypot(P[:, 0] - cx, P[:, 1] - cy), np.degrees(np.arctan2(P[:, 1] - cy, P[:, 0] - cx))
            yield (r < 4.6) & (r > 2.2) & (np.abs((a % 45) - 22.5) > 14), "ffe27a", .5
        return f
    k.gem((0, -19.6, 0), 2.1, Mat("ff7a1c ffb04a ffe0a0", glow=("ff9a30", .8)), "pommelgem", 1)
    k.ring(2.7, .65, au, "pommelring", 12, 4, (0, -19.6, 0))
    for i in range(5):
        a = rad(180 + 45 * i)
        k.shard((cos(a) * 3.6, -19.6 + sin(a) * 3.6, 0), .6, 1.7, au, f"pray{i}", (0, 0, math.degrees(a) - 90))
    k.lathe([(-17, 1.15), (-3.4, 1.4)], Mat("5c2415 8a3a1e b65a2c dd8848 f6b878", "wrap", .1), "grip", 8, sq=(1, .82))
    for y in (-16.8, -10.2, -3.6):
        k.lathe([(-.7, 1.2), (-.4, 1.95), (.4, 1.95), (.7, 1.2)], au, f"gring{y}", 8, (0, y, 0), sq=(1, .85), caps=(False, False))
    # guard: sun disc, twelve rays, three feathers a side
    k.prism([(5.0 * cos(rad(30 * i + 15)), 5.0 * sin(rad(30 * i + 15))) for i in range(12)], 0, 1.75, Mat(GOLD, decal=rays(0, 0)), "sun", .5)
    for i in range(12):
        if 30 * i not in (0, 180, 90):
            a = rad(30 * i)
            k.shard((cos(a) * 5.4, sin(a) * 5.4, 0), .95, 3.0 if i % 2 else 2.3, au, f"ray{i}", (0, 0, 30 * i - 90))
    for f in (1, -1):
        k.gem((0, 0, 1.8 * f), 2.2, Mat("ff9428 ffd060 fff6d8", glow=("ffc050", 1)), f"sunheart{f}", 2, (1, 1, .6))
    for s in (1, -1):
        for j, (h, a, w) in enumerate(((17.5, 74, 2.0), (13.6, 90, 1.85), (9.6, 107, 1.6))):
            y0 = 1.3 - j * 1.6
            k.prism([(0, -w * .5), (h * .4 * s, -w * .62), (h * .8 * s, -w * .1), (h * s, w * .95), (h * .62 * s, w * .8), (h * .3 * s, w * .62), (0, w * .5)], 0, .95 - j * .18, wh if j == 1 else au, f"wing{s}{j}", .3, (3.6 * s, y0, 0), (0, 0, (90 - a) * s))
            k.box((3.6 * s + cos(rad(90 - a)) * h * .36 * s, y0 + sin(rad(90 - a)) * h * .36, 0), (h * .56, .6, 2.1 - j * .36), au if j == 1 else Mat("ffd060 fff0a8", glow=("ffc050", .5)), f"vein{s}{j}", (0, 0, (90 - a) * s))
    # ricasso collar and blade
    k.prism([(-4.4, 4.0), (4.4, 4.0), (5.0, 7.0), (2.6, 8.8), (0, 12.2), (-2.6, 8.8), (-5.0, 7.0)], 0, 1.45, au, "collar", .4)

    def fuller(P, n):
        x, y = np.abs(P[:, 0]), P[:, 1]
        yield (x < 1.25) & (y < 57), "ffb038", .85
        yield (x < .5) & (y < 59), "fff6d0", 1
        zig = np.abs(P[:, 0] - 2.0 * np.sign(P[:, 0]) * (1 - .25 * ((np.floor(y / 1.0) % 7) > 3))) < .42
        yield zig & (y < 47) & (y > 13) & (np.floor(y) % 10 < 7), "e6b04a", .35
    k.blade([(y, -w, w) for y, w in ((5, 4.0), (12, 4.0), (24, 3.75), (40, 3.55), (54, 3.45), (60, 2.7), (66, .9), (68.5, .02))], .2, 1.25, Mat("8e8a96 b9b6bf dcd9dc f4f0ec fffaf0 ffffff", "steel", .11, .62, decal=fuller), "blade", .24)
    k.sheath(3, 76, 9.2, "ff8a20", strength=.44, tip="ffe08a", fade=(.5, 1))
    k.halo((0, 0, 0), 11, "ff9a30", "fff0c0", strength=.42, planes=1, flat=False)
    for i in range(7):
        a = 2.4 * i
        k.shard((cos(a) * (5.6 + i % 2), 12 + 8 * i, sin(a) * (4.4 + i % 2)), .42, 1.3, Mat("ffd060 ffffff", glow=("ffe08a", 1)), f"mote{i}", layer=3)
    k.orbit(3, (0, 0, 0), (0, 1, 0), 1.8)
    return k, -10, ("FFFFFF", .09, .66, 1.0), {}


# ------------------------------------------------------------------------------------------------ the bow
def nightfalls_reach():
    """Void Fletcher: a tall black recurve with gold backs and a star in the riser. Belly to -z, like the mod's other bows; three draw stages."""
    k = Kit("nightfalls_reach")

    def stars(P, n):
        q = noise(P, 1, 31)
        yield q > .93, "c98cff", .8
        yield q > .975, "ffffff", 1
    bk = Mat("120c20 1f1436 2f1e52 452c74 6242a0 8f6ad0", "wood", .16, .46, decal=stars)
    au, vi = Mat(GOLD), Mat("7a34d8 b06cff ecc8ff", glow=("a860ff", 1))
    limb = [(0, 5, .4), (0, 9, .55), (0, 14, -.4), (0, 19, -2.8), (0, 23.5, -6.0), (0, 27, -8.7), (0, 29.6, -9.6), (0, 32, -8.8), (0, 33.6, -6.9)]
    NOCK = Vector((0, 30.2, -9.9))
    k.lathe([(-5.5, 1.35), (-2, 1.15), (2, 1.15), (5.5, 1.35)], Mat("1c0f16 3a1a2c 5a2a48 7c4066", "wrap", .12), "grip", 6, (0, 0, .3), sq=(.9, 1.1))
    for s in (1, -1):
        L = [Vector((0, y * s, z)) for _, y, z in limb]
        k.tube(L, [1.45, 1.35, 1.2, 1.08, .95, .8, .66, .5, .1], bk, f"limb{s}", 4, up=(1, 0, 0), flat=1.0)
        k.tube([p + Vector((0, .35 * s, .95 - .055 * i)) for i, p in enumerate(L[:-1])], [.7, .72, .66, .6, .52, .46, .4, .3], au, f"back{s}", 4, up=(1, 0, 0))
        k.box((0, 5.6 * s, .4), (3.3, 1.5, 3.5), au, f"cap{s}", bevel=.4)
        # a gold fin and a violet crystal at the shoulder of each limb, a crescent at the tip
        for j, (y, z, h) in enumerate(((9.5, 1.2, 6.2), (15.5, .2, 4.6))):
            k.prism([(0, 0), (1.3, 0), (1.9, h * .55), (3.4, h), (.7, h * .72)], 0, .38, au, f"fin{s}{j}", .18, (0, y * s, z), (0, -90, 0))
            k.parts[-1]["bm"].verts.ensure_lookup_table()
            if s < 0:
                for v in k.parts[-1]["bm"].verts:
                    v.co.y = 2 * y * s - v.co.y
        k.shard((0, 12.4 * s, 1.5), .8, 2.0, vi, f"crystal{s}")
        k.gem(NOCK * 1 if s > 0 else Vector((0, -NOCK.y, NOCK.z)), .8, au, f"nock{s}", 1)
    # riser: an eight-pointed star round a dark gem, seen from the front and the sides
    for f in (90, 0):
        k.prism([((4.6 if i % 4 == 0 else 2.6 if i % 2 == 0 else 1.15) * cos(rad(22.5 * i)), (4.6 if i % 4 == 0 else 2.6 if i % 2 == 0 else 1.15) * sin(rad(22.5 * i))) for i in range(16)], 0, .42, au, f"star{f}", .2, (0, 0, 2.9), (0, f, 0))
    k.gem((0, 0, 3.0), 1.65, vi, "heart", 2)
    k.tube([(0, NOCK.y * t, NOCK.z) for t in np.linspace(-1, 1, 9)], .17, Mat("d8a8ff ffffff", glow=("d8a8ff", 1)), "string", 4)
    k.card([(-.0, -NOCK.y, NOCK.z - 1.1), (0, -NOCK.y, NOCK.z + 1.1), (0, NOCK.y, NOCK.z + 1.1), (0, NOCK.y, NOCK.z - 1.1)], "sheath", col="9040ff", tip="9040ff", s=.55, fade=(1, 1), seed=0)
    k.halo((0, 0, 2.6), 10.5, "7a28e0", "e8b8ff", strength=.55)
    for s in (1, -1):                                                                                    # violet light along the limbs
        P = [Vector((0, y * s, z + 1.3)) for _, y, z in limb[1:]]
        k.ribbon(P, 2.4, ("9a48ff", "6a20d0", "d08cff"), strength=.55, across=(0, 0, 1))
        k.ribbon([p - Vector((0, 0, 1.2)) for p in P], 2.4, ("9a48ff", "6a20d0", "d08cff"), strength=.45, across=(1, 0, 0))
    for i in range(8):
        a = 2 * pi * i / 8
        k.shard((cos(a) * 6.8, sin(a) * 6.8, 2.8), .55 if i % 2 else .8, 1.4 if i % 2 else 2.1, Mat("9a48ff f0d8ff", glow=("c080ff", 1)), f"orb{i}", (0, 0, 45 * i - 90), layer=3)
    k.orbit(3, (0, 0, 2.8), (0, 0, 1), -1.5)

    def draw(d):
        """limbs bend toward the archer, the string becomes a V; d = 0..1"""
        def f(v):
            x, y, z = v
            t = max(0.0, (abs(y) - 6) / 26)
            sg = 1 if y > 0 else -1
            ny, nz = NOCK.y - 3.4 * d, NOCK.z - 5.6 * d
            if abs(x) < 1.3 and abs(z - NOCK.z) < 1.2 and abs(y) <= NOCK.y + .1 and not (abs(y) > 25 and z > NOCK.z + .25):       # the string and its light
                q = abs(y) / NOCK.y
                return np.array((x, q * ny * sg, (nz - 15.5 * d) * (1 - q) + nz * q + (z - NOCK.z)))
            return np.array((x, y - sg * 3.4 * d * t ** 1.6, z - 5.6 * d * t ** 1.5))
        return f
    return k, 0, ("FFFFFF", .08, .62, 1.0), {"_pull1": draw(.35), "_pull2": draw(.7), "_pull3": draw(1.0)}


# ------------------------------------------------------------------------------------------------ Stonehide
def _hull(pts):
    import bmesh
    bm = bmesh.new()
    for p in pts:
        bm.verts.new(p)
    r = bmesh.ops.convex_hull(bm, input=bm.verts[:])
    bmesh.ops.delete(bm, geom=[g for g in r["geom_interior"] if isinstance(g, bmesh.types.BMVert)], context="VERTS")
    bmesh.ops.dissolve_limit(bm, angle_limit=.09, verts=bm.verts[:], edges=bm.edges[:])
    return bm


STONE = "2c2622 463c34 655749 867462 a8937b ccb89a"


def cairnbreaker_maul():
    """Stonehide Brute: a boulder in an iron cage on a thick wrapped haft, the cracks still hot."""
    import bmesh
    k = Kit("cairnbreaker_maul")
    ir, au = Mat("17161b 2a282f 413e48 5e5a66 837e8a b4aeb8"), Mat(BRASS)

    def heat(P, n):
        a = P[:, 0] * .55 + 1.7 * np.sin(P[:, 1] * .55) + 1.3 * np.sin(P[:, 2] * .7 + P[:, 1] * .2)
        c = np.abs((a / 4.2 % 1) - .5)
        yield c < .055, "ff7a2a", .85
        yield c < .018, "ffd890", 1
    st = Mat(STONE, "stone", .22, .52, decal=heat)
    k.lathe([(-3.4, 1.0), (-2.6, 2.1), (-.6, 2.1), (0, 1.5)], ir, "pommel", 6)
    k.lathe([(0, 1.45), (20, 1.25), (46, 1.5)], Mat("2a160d 45260f 663a18 875227 aa7340 cf9d62", "wood", .24), "haft", 6, caps=(False, False))
    k.lathe([(4, 1.85), (17, 1.7)], Mat("321a10 52301c 734830 96664a b88a6a", "wrap", .12), "grip", 6)
    for y in (3.4, 17.6, 27, 39):
        k.lathe([(-.7, 2.15), (.7, 2.15)], ir if y > 20 else au, f"band{y}", 6, (0, y, 0))
    r = np.random.default_rng(5)
    C = Vector((0, 50, 0))
    pts = []
    for sx in (-1, 1):                                                                                   # the boulder: a rough drum, both faces hammered flat
        for i in range(8):
            a = rad(45 * i + 22.5)
            pts += [(sx * (9.6 + r.uniform(-.3, .3)), C.y + 5.7 * sin(a), 5.7 * cos(a)), (sx * (6.6 + r.uniform(-.8, .8)), C.y + (7.2 + r.uniform(-.7, .7)) * sin(a), (6.9 + r.uniform(-.7, .7)) * cos(a)), (sx * 2.4, C.y + (7.7 + r.uniform(-.5, .5)) * sin(a), (7.2 + r.uniform(-.5, .5)) * cos(a))]
    bm = _hull(pts)
    k.add(bm, st, "boulder")
    for sx in (-1, 1):                                                                                   # iron tyres with studs
        k.lathe([(-1.0, 6.9), (-.7, 7.8), (.7, 7.8), (1.0, 6.9)], ir, f"tyre{sx}", 8, (sx * 6.6, C.y, 0), (0, 0, 90), caps=(False, False))
        for i in range(8):
            a = rad(45 * i)
            k.box((sx * 6.6, C.y + 7.6 * sin(a), 7.6 * cos(a)), (1.1, 1.1, 1.1), au, f"stud{sx}{i}", (45 * i * -1, 0, 0), .2)
    for z in (-1, 1):                                                                                    # straps from the haft over the stone
        k.box((0, 48.5, 7.6 * z), (3.2, 15.4, 1.0), ir, f"strap{z}", bevel=.25)
        k.gem((0, 50, 8.1 * z), 1.9, Mat("ff5a18 ffae48 fff0c0", glow=("ff8428", 1)), f"rune{z}", 1, (1, 1.3, .55))
        for y in (43.4, 56):
            k.box((0, y, 8.2 * z), (1.2, 1.2, .8), au, f"rivet{z}{y}", bevel=.2)
    k.lathe([(40.5, 2.0), (42, 3.1), (43.6, 3.1), (44.4, 2.4)], ir, "collar", 6)
    k.lathe([(56.8, 2.2), (58.6, 2.4), (62.8, .1)], ir, "spike", 4, phase=.5)
    for i, (x, y, z, s) in enumerate(((3.6, 57.0, 3.4, 2.4), (-3.6, 57.2, -2.8, 2.7), (-4.2, 43.2, 3.4, 2.1), (3.9, 43.4, -3.4, 2.3))):       # broken corners
        k.box((x, y, z), (s, s * .9, s), st, f"chip{i}", (20 * i, 34 + 25 * i, 15), jitter=.35, seed=i)
    for i in range(5):                                                                                   # pebbles that never fall
        a = 2 * pi * i / 5
        k.box((cos(a) * 12.4, 47 + 3.1 * (i % 3), sin(a) * 12.4), (1.3 + .3 * (i % 2),) * 3, st, f"pebble{i}", (30 * i, 40, 20), jitter=.2, seed=20 + i, layer=3)
    k.orbit(3, C, (0, 1, 0), .9)
    k.halo(C, 13.5, "e04a10", "ffb060", strength=.30, planes=2, flat=False)
    return k, 10.5, ("FFFFFF", .06, .55, 1.0), {}


def monolith_shield():
    """Stonehide Brute: one standing stone, hewn border blocks, an ember-lit rune, rope and iron to hold it."""
    k = Kit("monolith_shield")
    ir, au = Mat("17161b 2a282f 413e48 5e5a66 837e8a b4aeb8"), Mat(BRASS)
    le = Mat("2c160e 4a2817 6b3d24 8e5a38 b27f56", "wrap", .1)

    def face(P, n):
        x, y, z = P[:, 0], P[:, 1], P[:, 2]
        front = (z > 1.0) & (n[2] > .6)
        ax, dy = np.abs(x), y - 1.0
        rune = ((np.abs(ax + np.abs(dy) * .62 - 7.2) < .75) & (np.abs(dy) < 11)) | ((ax < .7) & (np.abs(dy) < 7.4)) | ((np.abs(dy - 2.6 + ax * .0) < .7) & (ax < 3.2)) | ((np.abs(dy + 2.6 - ax * .8) < .7) & (ax < 3.0))
        yield front & rune, "ff7a2a", .95
        yield front & rune & (noise(P, 1, 41) > .45), "ffc878", 1
        halo = (np.abs(ax + np.abs(dy) * .62 - 7.2) < 1.8) & (np.abs(dy) < 12.4)
        yield front & halo & ~rune & (noise(P, 1, 42) > .4), "8a4a2c", .16
        yield (noise(P * [.5, .5, .5], 1, 43) > .86) & (y < -8) & (noise(P, 1, 44) > .35), "5c6b3a", 0            # moss low down
        yield (noise(P * [.5, .5, .5], 1, 45) > .90) & (y > 9) & (noise(P, 1, 44) > .4), "76804a", 0
    st = Mat(STONE, "stone", .24, .50, decal=face)
    hw = Mat("3a312a 56493d 776653 9a866c bda687 dec9a8", "stone", .16, .54)
    k.prism([(-11.5, -21), (-9.0, -23.6), (8.6, -23.2), (11.6, -20.4), (12.0, 14), (8.0, 20.2), (2.4, 22.8), (-3.2, 21.6), (-9.4, 18.2), (-12.0, 12.6)], 0, 2.0, st, "slab", .7)
    r = np.random.default_rng(9)
    edge = [((-11.6, -17), 88, 8.4), ((-11.9, -8.0), 91, 8.4), ((-12.0, 1.2), 90, 8.6), ((-11.9, 10.0), 89, 7.6), ((-9.6, 17.0), 54, 7.6), ((-3.6, 21.0), 22, 7.4), ((3.6, 21.6), -20, 7.6), ((9.6, 17.2), -50, 8.2), ((11.9, 9.4), 90, 8.4), ((12.0, .4), 91, 8.4), ((11.8, -8.6), 89, 8.2), ((11.4, -17.2), 92, 7.8), ((-6.4, -22.6), 2, 9.4), ((3.6, -22.8), -2, 9.2)]
    for i, ((x, y), a, L) in enumerate(edge):                                                            # hewn border blocks, each a little different
        k.box((x, y, .3), (L, 3.6 + r.uniform(-.3, .5), 6.0 + r.uniform(-.4, .6)), hw, f"block{i}", (0, 0, a + r.uniform(-3, 3)), .55, .28, i)
    for y in (-14.2, 14.6):                                                                              # bronze-studded straps across the face
        k.box((0, y, 2.5), (26.6, 2.6, 1.1), le, f"strap{y}", bevel=.2)
        for x in (-12.4, -6.2, 0, 6.2, 12.4):
            k.box((x, y, 3.5 if abs(x) < 12 else 4.0), (1.7, 1.7, 1.3), au, f"stud{y}{x}", (0, 0, 45), .3)
    for i, (x, y, h) in enumerate(((-7.5, 21.4, 3.6), (7.0, 21.8, 4.2), (0.2, 24.2, 3.4))):                # crown shards
        k.lathe([(-1.6, 1.7), (.6, 1.5), (h, .15)], hw, f"crown{i}", 5, (x, y, 0), (0, 40 * i, (-x) * 2.2))
    k.box((0, 0, -3.2), (3.0, 13, 1.4), le, "handle", bevel=.35)                                         # the back: grip, two arm loops, iron plates
    for y in (-6.8, 6.8):
        k.box((0, y, -2.7), (6.4, 2.2, 1.6), ir, f"plate{y}", bevel=.3)
        k.box((0, y * 2.0, -2.5), (22, 2.4, .9), le, f"loop{y}", bevel=.2)
        for x in (-2.2, 2.2):
            k.box((x, y, -3.7), (.9, .9, .7), au, f"nail{y}{x}")
    c = Vector((0, 1.0, 3.6))
    for z, r_, s in ((3.9, 15, .42), (5.4, 11, .30)):                                                    # rune light standing off the face
        k.card([(-r_, 1 - r_, z), (r_, 1 - r_, z), (r_, 1 + r_, z), (-r_, 1 + r_, z)], "radial", col="ff5a18", core="ffb870", s=s)
    for i in range(5):
        a = 2 * pi * i / 5 + .4
        k.box((cos(a) * 17, 1 + sin(a) * 22, 1.5), (1.7, 1.5, 1.5), hw, f"rock{i}", (30 * i, 20, 40 * i), jitter=.25, seed=40 + i)
    return k, 0, ("FFFFFF", .05, .55, 1.0), {}


# ------------------------------------------------------------------------------------------------ Clockwork Golem
def timekeepers_bulwark():
    """Clockwork Golem: a tower clock's face on a cog, brass rings, open wheels in the corners, two hands that really turn."""
    k = Kit("timekeepers_bulwark")
    br, au, ir = Mat(BRASS, amp=.14), Mat(GOLD), Mat("201a1c 362d2e 524643 72625a 988578 c2ad9a")
    N = 20
    cog = []
    for i in range(N):
        a = 2 * pi * i / N
        for d, rr in ((-.62, 20.4), (-.40, 23.4), (.40, 23.4), (.62, 20.4)):
            cog.append((rr * cos(a + d * pi / N), rr * sin(a + d * pi / N)))
    k.prism(cog, -.4, 1.5, br, "cog", .4)

    def dial(P, n):
        x, y = P[:, 0], P[:, 1]
        r, a = np.hypot(x, y), np.degrees(np.arctan2(x, y)) % 360
        m = (a + 3) % 6 < 1.9 + 60 / np.maximum(r, 1) * .3
        h = np.abs((a + 15) % 30 - 15)
        front = P[:, 2] > .5
        yield front & (np.abs(r - 15.6) < .55), "8a5a2a", 0
        yield front & (r > 14.0) & (r < 15.0) & m, "7a4a26", 0
        w = np.where((a + 45) % 90 < 0, 0, h * np.pi / 180 * r)
        q = np.abs((a + 45) % 90 - 45)
        yield front & (r > 9.6) & (r < 13.6) & (w < np.where(q < 12, 1.05, .55)), "33202a", 0                         # hour marks, the four quarters heavier
        yield front & (np.abs(r - 8.2) < .45), "c08a3c", 0
        yield front & (r < 7.8), "e0c48c", 0
        yield front & (r < 7.8) & (np.abs((a % 60) - 30) < 9) & (r > 3), "c79a4e", 0                                    # a six-ray rosette
    k.lathe([(0, 16.4), (1.9, 16.4)], Mat("b09a72 cdb88e e4d3ad f3e8ca fbf5e2", "stone", .10, .62, decal=dial), "dial", 24, rot=(90, 0, 0), phase=0, caps=(False, True))
    k.ring(17.6, 1.55, au, "rim", 28, 6, (0, 0, 1.2))
    k.ring(20.2, .75, br, "rim2", 28, 4, (0, 0, 1.4))
    for i in range(12):                                                                                  # rivets on the rim, big studs at the quarters
        a = rad(30 * i)
        s = 1.9 if i % 3 == 0 else 1.15
        k.box((17.6 * cos(a), 17.6 * sin(a), 2.8), (s, s, 1.2), ir if i % 3 else Mat("ff9a2c ffd98a", glow=("ffa838", .8)), f"rivet{i}", (0, 0, 30 * i + 45), .25)
    for i, (a, rr, sp) in enumerate(((45, 5.0, 1), (135, 4.3, 1), (225, 5.0, 1), (315, 4.3, 1))):       # four small open wheels let into the rim
        c = Vector((21.4 * cos(rad(a)), 21.4 * sin(rad(a)), 1.9))
        teeth = []
        for j in range(8):
            b = 2 * pi * j / 8
            for d, q in ((-.6, rr * .78), (-.36, rr), (.36, rr), (.6, rr * .78)):
                teeth.append((q * cos(b + d * pi / 8), q * sin(b + d * pi / 8)))

        def hub(P, n, c=c, rr=rr):
            r = np.hypot(P[:, 0] - c.x, P[:, 1] - c.y)
            yield (r < rr * .52) & (r > rr * .24) & (n[2] > .5), "2a1a14", 0
        k.prism(teeth, 0, .85, Mat(GOLD if i % 2 else BRASS, decal=hub), f"wheel{i}", .22, c)
        k.gem(c + Vector((0, 0, .9)), .95, Mat("ff9a2c ffd98a", glow=("ffa838", .9)), f"axle{i}", 1)

    def hand(L, w, name, layer, a, z):
        bl = Mat("2a1a30 46304c 6a4a6a 9a7494", "steel", .1)
        k.prism([(-w * .5, -3.2), (w * .5, -3.2), (w * .42, L * .45), (w * 1.5, L * .62), (0, L), (-w * 1.5, L * .62), (-w * .42, L * .45)], z, .32, bl, name, .14, layer=layer)
        k.prism([(-w * .16, 1), (w * .16, 1), (w * .16, L * .5), (0, L * .9), (-w * .16, L * .5)], z + .38, .12, Mat("ffb030 fff0b0", glow=("ffb030", 1)), name + "core", layer=layer)
        k.orbit(layer, (0, 0, 0), (0, 0, 1), a[0], a[1])
    hand(8.6, 1.9, "hour", 3, (-.10, 58), 2.7)
    hand(13.0, 1.35, "minute", 4, (-1.2, -50), 3.6)
    k.lathe([(1.9, 3.0), (4.0, 2.7), (4.8, 1.9)], au, "hub", 10, rot=(90, 0, 0))
    k.gem((0, 0, 4.9), 1.9, Mat("ff8a1e ffc04a fff2c0", glow=("ffb030", 1)), "core", 2, (1, 1, .75))
    # the back: an iron cross, leather, a grip
    for a in (0, 90):
        k.box((0, 0, -2.4), (38, 4.0, 1.5), ir, f"brace{a}", (0, 0, a), .35)
    k.box((0, 0, -4.4), (2.2, 12.5, 2.0), Mat("2c160e 4a2817 6b3d24 8e5a38 b27f56", "wrap", .1), "grip", bevel=.4)
    for y in (-7, 7):
        k.box((0, y, -3.8), (4.0, 2.0, 2.8), au, f"mount{y}", bevel=.4)
    for i in range(6):
        a = rad(60 * i + 30)
        k.box((14.2 * cos(a), 14.2 * sin(a), -2.1), (1.6, 1.6, .9), au, f"bolt{i}", (0, 0, 60 * i), .25)
    for z, r_, s in ((3.2, 19, .30), (5.4, 9.5, .50)):
        k.card([(-r_, -r_, z), (r_, -r_, z), (r_, r_, z), (-r_, r_, z)], "radial", col="ff8a1e", core="ffe0a0", s=s)
    return k, 0, ("FFFFFF", .05, .62, 1.0), {}


# id -> builder, apparent length target is the model's own (1 unit = 1/40 block); place angle, display scale of the item's model json
ITEMS = dict(cantors_cinderstaff=(cantors_cinderstaff, 45, .85), aurora_crook=(aurora_crook, 45, .85), zephyrs_sigh=(zephyrs_sigh, 45, .85), seraph_wing_halberd=(seraph_wing_halberd, 45, .85),
             sunbrand=(sunbrand, 45, .85), nightfalls_reach=(nightfalls_reach, 225, .9), cairnbreaker_maul=(cairnbreaker_maul, 45, .85), monolith_shield=(monolith_shield, 90, 1.0), timekeepers_bulwark=(timekeepers_bulwark, 90, 1.0))

if __name__ == "__main__":
    path = os.path.join(OUT, "stats.json")
    stats = json.load(open(path)) if os.path.exists(path) else {}
    for i in sys.argv[1:] or ITEMS:
        fn, ang, ds = ITEMS[i]
        k, grip, glow, deform = fn()
        sc = 1 / 40 / ds
        ys = [v.co.y for p in k.parts for v in p["bm"].verts if p["layer"] < 3]
        # placed so the grip lies on the item's middle, where the hand holds it
        d = (grip - min(ys)) * sc
        o = (.5 - d * cos(rad(ang)), .5 - d * sin(rad(ang)))
        stats[i] = k.build(OUT, (*o, ang, sc), grip, glow, deform)
    json.dump(stats, open(path, "w"), indent=1)
