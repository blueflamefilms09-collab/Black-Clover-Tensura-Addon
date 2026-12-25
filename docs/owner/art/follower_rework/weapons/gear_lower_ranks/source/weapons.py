"""The nine remade weapons of the lower-rank followers. PREVIEW ONLY.   <python with bpy> weapons.py [id ...]   -> ../meshes/"""
import json
import math
import os
import sys

import bpy  # noqa: F401  (first: it provides bmesh and mathutils)
import numpy as np
from mathutils import Matrix, Vector

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from kit import Kit, Mat, noise  # noqa: E402

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "meshes")
sin, cos, pi, rad = math.sin, math.cos, math.pi, math.radians

GOLD = "3a200d 684420 966a2c b98938 d8a84f f3d078"          # the shipped gold, not lemon
BRASS = "2f1c0f 573819 82572a a8763a c99a52 e6c37e"
STEEL = "3b4254 5d677d 8792a8 b0bacb d5dce6 ffffff"
WHITE = "8b8696 b3aeba d2cdd2 e8e4e2 f7f4ee ffffff"
LEATHER = "1c0e09 2f190f 482818 5f3820 7a4c2c 9a6a42"
CRIM = "2f0a12 551019 80182a a82a33 c43f3c e0694e"
DOWN = Vector((-.985, -.17, 0))                             # where "down" is in mesh space while the weapon is held (it lies forward in the fist, -x below)


def flame_steps(o, *cs):
    """aura steps: o apart, each (colour, strength)"""
    return [(o * (i + 1), c, s) for i, (c, s) in enumerate(cs)]


def bend(p, q, n):
    return [p + (q - p) * i / n for i in range(n + 1)]


# ------------------------------------------------------------------------------------------------ staffs
def cantors_cinderstaff():
    """Cinder Sage: a charred, slightly crooked branch that splits into a thorned hoop; a flame floats in it, ringed by three singed hymn pages and a garland of small fires."""
    k = Kit("cantors_cinderstaff")
    axis = lambda y: Vector((1.0 * sin(y * .125), y, .7 * sin(y * .09 + 1)))
    axz = lambda y: (axis(y).x, axis(y).z)

    def cracks(P, n):
        a = np.abs(((P[:, 1] * .16 + np.arctan2(P[:, 2], P[:, 0] + .01) / 2 + .8 * noise(P * [.3, .25, .3], 1, 9)) % 1) - .5)
        yield (a < .034) & (P[:, 1] > 40), "f0641a", .8
    BARK = Mat("0f0b0e 1c161a 2b2329 3d3236 54464a 78625e", "wood", .20, .48, decal=cracks)
    BARK2 = Mat("170f11 2a1c1d 412b29 5a3c33 7a5542 a07a58", "wood", .2, .48)
    au, cr = Mat(GOLD), Mat(CRIM, "wrap", ax=axz, pitch=3.0, base=.46)
    k.tube([axis(y) for y in range(-1, 62, 4)], lambda t: 1.18 - .22 * sin(pi * t) + (.55 * max(0, t - .86) / .14), BARK, "shaft", 6)
    k.tube([axis(y) + Vector((cos(y * .30) * 1.35, 0, sin(y * .30) * 1.35)) for y in np.arange(42, 62.1, 1.5)], lambda t: .30 + .30 * t, BARK2, "root", 4)
    for y in (45, 53.5):                                                                                 # the two burl knots of the old staff
        k.lathe([(-1.1, 1.2), (-.6, 1.95), (.6, 1.95), (1.1, 1.2)], BARK, f"knot{y}", 6, axis(y))
    for i, (y, a) in enumerate(((13, 40), (20, 200), (49, 300))):                           # snapped twigs
        c = axis(y)
        d = Vector((cos(rad(a)), .9, sin(rad(a))))
        k.tube([c, c + d * 1.7, c + d * 2.9 + Vector((0, .9, 0))], [.62, .42, .08], BARK2, f"twig{i}", 4)
    k.lathe([(-6.5, .05), (-4.4, .75), (-3.6, 1.5), (-1.2, 1.7), (.4, 1.35)], au, "ferrule", 6, axis(0) * 1)
    k.tube([axis(y) for y in bend(25, 37, 4)], 1.55, cr, "grip", 6, density=2)
    for y in (24.6, 37.4):
        k.lathe([(-.7, 1.5), (-.7, 2.05), (.7, 2.05), (.7, 1.5)], au, f"ring{y}", 6, axis(y), caps=(False, False))
    top = axis(61)
    k.lathe([(-2.2, 1.5), (-1.6, 2.3), (.2, 2.6), (1.0, 2.1)], au, "collar", 8, top)
    for i in range(6):                                                                                   # collar teeth
        a = 2 * pi * i / 6
        k.shard(top + Vector((cos(a) * 2.35, -2.4, sin(a) * 2.35)), .55, 1.5, au, f"tooth{i}", rot=(180, 0, 0))
    O = Vector((top.x, 75.5, top.z))
    for s in (1, -1):                                                                                    # the hoop: two branches that meet over the flame
        P = [top + Vector((0, .5, 0))] + [O + Vector((s * 10.6 * cos(rad(a)), 10.6 * sin(rad(a)), .5 * s * sin(rad(a * 2)))) for a in (-62, -38, -14, 10, 34, 58, 80, 92)]
        k.tube(P, [1.25, 1.2, 1.1, 1.05, 1.0, .95, .85, .7, .3], BARK, f"hoop{s}", 6)
        k.aura(k.parts[-1:], flame_steps(.8, ("ff6a14", .27), ("ff5210", .16), ("e83a08", .08)))
        k.tube([O + Vector((s * 10.4, -1, 0)), O + Vector((s * 12.4, -.6, 0)), O + Vector((s * 14.6, .7, 0))], [.95, .6, .05], BARK, f"thorn{s}", 5)
        k.tube([O + Vector((s * 8.0, -7, 0)), O + Vector((s * 9.9, -8.4, .3)), O + Vector((s * 11.2, -8.2, .5))], [.7, .45, .05], BARK2, f"spur{s}", 4)
    k.tube([O + Vector((0, 10.2, 0)), O + Vector((.3, 12.4, 0)), O + Vector((0, 15, 0))], [1.05, .65, .05], BARK, "crown", 5)
    # the flame: a white-hot drop low in the middle, licked by tongues that cool from yellow to red toward their tips
    B = O + Vector((0, -4.6, 0))

    def heat(P, n):
        h, r = P[:, 1] - B.y, np.hypot(P[:, 0] - B.x, P[:, 2] - B.z)
        t = h / 9 + r * .06 + .10 * np.sin(np.arctan2(P[:, 2] - B.z, P[:, 0] - B.x) * 3 + h * .8)
        for lim, c in ((9, "d8330c"), (.88, "ee4f10"), (.74, "ff7418"), (.60, "ff9a28"), (.46, "ffbe44"), (.33, "ffe07a"), (.21, "fff6cc")):
            yield t < lim, c, 1
        yield h < -.55, "ff7a1c", 1
    hot = Mat("ff9a28 ffbe44", glow=("ff9a28", 1), decal=heat)
    k.lathe([(-1.3, .05), (-.6, 1.3), (.8, 2.25), (2.6, 2.35), (4.4, 1.6), (6.0, .75), (7.6, .05)], hot, "flame", 7, B, caps=(False, False), density=2)
    for i, (a, h, r, tw) in enumerate(((20, 6.8, 1.7, 50), (140, 8.4, 1.6, 60), (255, 7.4, 1.7, 55))):       # tongues curl off it
        q = [B + Vector((cos(rad(a + tw * t)) * r * (1 + .55 * sin(pi * t)) * (1 - .35 * t), .4 + h * t, sin(rad(a + tw * t)) * r * (1 + .55 * sin(pi * t)) * (1 - .35 * t))) for t in (0, .3, .6, .85, 1)]
        k.tube(q, [.5, .95, .7, .35, .03], hot, f"lick{i}", 4, density=2)
    k.lathe([(-1.3, .05), (.8, 2.7), (2.8, 2.7), (5.4, 1.5), (8.4, .05)], hot, "fire", 7, B, caps=(False, False))
    k.aura([k.ghost()], flame_steps(.7, ("ff8a1c", .40), ("ff6a12", .26), ("f04a0a", .14)))

    def page(Q, m):                                                                                      # clean sheets: parchment, a singed rim, three lines, one lit note
        u, v, f = Q[:, 0], Q[:, 1], np.abs(m[2]) > .5
        yield np.full(len(Q), not f), "5a3820", 0
        if f:
            yield (np.abs(u) > 2.5) | (np.abs(v) > 2.0), "7a4c28", 0
            for y in (1.25, .25, -.75):
                yield (np.abs(v - y) < .24) & (np.abs(u) < 2.0), "4a2c1c", 0
            yield (np.abs(u - .5) < .5) & (np.abs(v + 1.25) < .5) | (np.abs(u - .75) < .25) & (v > -1.5) & (v < .5) | (np.abs(u - 1.25) < .25) & (np.abs(v) < .5), "ff8a22", .9
    for i, (x, y, t) in enumerate(((0, 7.0, 4), (-6.3, -2.2, -14), (6.3, -2.2, 16))):
        k.box(O + Vector((x, y, -.5)), (6.0, 5.0, .4), Mat("c9a877 e2c899 f0dcb2 f6e8c6", "metal", .0, .62, decal=page, local=True), f"page{i}", (0, 0, t), density=2)
    for s in (1, -1):                                                                                    # the garland of small fires, strung along the inside of the hoop between the pages
        arc = [O + Vector((s * 8.9 * cos(rad(a)), 8.9 * sin(rad(a)) - .9 * sin(pi * (a - 12) / 54), .5)) for a in (12, 25, 39, 53, 66)]
        k.tube(arc, .15, Mat("7a3414 a84a1a", glow=("d85010", .5)), f"string{s}", 3)
        for i in (1, 2, 3):
            k.shard(arc[i] + Vector((0, -.1, .1)), .42, .95, Mat("e85a12 ff8a2a", glow=("f06a18", .9)), f"garland{s}{i}")
    # tassel: cord, bead, cloth, hanging down while the staff is held
    q = top + Vector((-2.4, -1.0, 0))
    b = q + Vector((-3.6, -1.0, 0))
    k.tube([q, q + Vector((-1.2, -.75, 0)), q + Vector((-2.4, -1.0, 0)), b], .28, cr, "cord", 4)
    k.gem(b, .85, au, "bead", 1)
    k.lathe([(0, .35), (-1.2, .95), (-5.6, 1.25)], Mat(CRIM, "cloth", .14, .5), "tassel", 6, b + DOWN * .5, (0, 0, -80))
    for i in range(5):                                                                                   # five embers, no more
        a = 2 * pi * i / 5
        k.shard(O + Vector((cos(a) * (9.5 + i % 2 * 2.5), 1 + i * 3.4, sin(a) * (6 + i % 2 * 2))), .45, .9, Mat("f06010 ff9a3c", glow=("ff7a1c", 1)), f"ember{i}", layer=3)
    k.orbit(3, O, (0, 1, 0), -1.6)
    return k, 31, ("FFFFFF", .11, .62, 1.0), {}


def aurora_crook():
    """Aurora Maid (NEW item: her two hand props stay): a silver shepherd's crook; the ward lantern hangs down off the bend with an aurora burning in it.
    Built with the bend toward +x and turned 180 degrees at the end, so here +x is down in the hand."""
    k = Kit("aurora_crook")
    band = lambda P, n: iter([((np.floor(P[:, 1]) % 9 == 0) & (np.abs(P[:, 0]) < 1.6), "c99a45", 0)])
    si, au = Mat("4a5a72 6f86a0 9ab4c8 c4d8e2 e6f2f4 ffffff", "wood", .10, .56, decal=band), Mat(GOLD)
    te, bo, wh = Mat("0b2f38 10505a 187880 27a0a0 55c8bd 9cecdc", "wrap", pitch=2.8, base=.46), Mat("0b2f38 10505a 187880 27a0a0 55c8bd 9cecdc", "cloth", .16, .5), Mat("c4cfe8 dfe6f6 f3f6fd ffffff", "feather", base=.70)
    k.lathe([(-6, .05), (-3.8, .7), (-3, 1.35), (-1.4, 1.5), (0, 1.0)], au, "ferrule", 6)
    hk = lambda a: Vector((9.7 - 9.7 * cos(rad(a)) - 1.6 * sin(rad(a)), 67 + 12 * sin(rad(a)), 0))
    hook = [hk(a) for a in range(0, 196, 15)]
    end = [(18.9, 61.8, 0), (17.2, 60.2, 0), (15.6, 60.8, 0), (15.2, 62.5, 0)]
    k.tube([(0, y, 0) for y in (0, 12, 24, 36, 48, 58)] + hook + end, lambda t: 1.02 if t < .3 else 1.02 - .62 * (t - .3) / .7, si, "crook", 6)
    k.tube(hook + end, lambda t: .95 - .5 * t, si, "bend", 6)
    k.aura([k.ghost()], flame_steps(.75, ("4ce8c8", .26), ("48b8f0", .16), ("8a78f0", .08)), fade=lambda P: np.where(P[:, 0] > 3, 1, (P[:, 1] - 63) / 9))
    k.tube([(cos(y * .42) * 1.35, y, sin(y * .42) * 1.35) for y in np.arange(40, 49.1, 1.3)], .3, au, "vine", 4)
    k.tube([(0, y, 0) for y in bend(24, 35, 2)], 1.42, te, "grip", 6, density=2)
    for y in (23.6, 35.4, 40, 63.2):
        k.lathe([(-.55, 1.2), (-.55, 1.85), (.55, 1.85), (.55, 1.2)], au, f"ring{y}", 6, (0, y, 0), caps=(False, False))
    for i, a in enumerate(range(20, 176, 31)):                                                           # gold leaves along the outside of the crook
        o = Vector((-cos(rad(a)), sin(rad(a)) * .9, 0)).normalized()
        k.prism([(0, -.3), (1.1, .9), (.7, 2.4), (0, 3.9), (-.7, 2.4), (-1.1, .9)], 0, .35, au, f"leaf{i}", .2, hk(a), (0, 0, math.degrees(math.atan2(-o.x, o.y)) - 28))
    # the lily and the bow, below the bend and clear of the lantern; the bow's tails hang down
    for f in (1, -1):
        for i in range(6):
            a = i * 60 + (0 if f > 0 else 30)
            k.prism([(0, .3), (1.0, 1.45), (.8, 2.65), (0, 3.85), (-.8, 2.65), (-1.0, 1.45)], 1.5 * f, .28, wh, f"petal{f}{i}", .15, (0, 58.4, 0), (0, 0, a), density=2)
        k.gem((0, 58.4, 1.9 * f), 1.0, Mat("f3cb58 fff0a8", glow=("ffd970", .8)), f"lilyheart{f}", 1)
    for s in (1, -1):
        for t in (1, -1):                                                                                # built hanging down -y, then laid over so the tails fall toward the ground
            q = Vector((.6, 50.6, 1.35 * t))
            k.prism([(0, 0), (3.6 * s, 2.0), (4.4 * s, -.1), (3.4 * s, -1.9)], 0, .3, bo, f"bow{s}{t}", .2, q, (0, 0, 90), density=2)
            k.prism([(0, 0), (1.0 * s, -.3), (3.0 * s, -7.6), (2.0 * s, -6.9), (1.2 * s, -8.2)], 0, .14, bo, f"tail{s}{t}", 0, q + Vector((0, 0, .1 * t)), (4 * t, 0, 80), density=2)
    k.box((.5, 50.6, 0), (2.7, 1.8, 3.6), au, "knot", bevel=.4)
    # the lantern: built upright, then hung off the bend along the pull of the held angle
    i0, j0 = len(k.parts), len(k.cards)
    g = Vector((.985, -.17, 0))
    A = hk(33) + Vector((.5, 0, 0))
    q, L = .86, Vector((0, 0, 0))
    k.ring(1.15, .26, au, "loop", 8, 4, (0, 10.0, 0), (0, 90, 0))
    k.lathe([(9.2, .3), (8.2, .8), (6.9, 1.2), (6.4, 2.2), (4.6, 4.6), (3.9, 4.8), (3.9, 3.6)], au, "roof", 6, L, caps=(True, False))
    k.lathe([(-6.4, .1), (-5.4, .9), (-4.9, 1.7), (-4.5, 4.4), (-3.5, 4.4), (-3.1, 3.6)], au, "base", 6, L)
    for i in range(6):
        a = rad(60 * i + 30)
        k.box(L + Vector((cos(a) * 3.9, .4, sin(a) * 3.9)), (.75, 7.4, .75), au, f"post{i}", (0, -60 * i - 30, 0))
        k.shard(L + Vector((cos(a) * 4.7, 4.9, sin(a) * 4.7)), .45, 1.5, au, f"finial{i}")

    def aurora(Q, m):
        t = np.clip((Q[:, 1] + 3.4) / 7.2 + .10 * np.sin(Q[:, 0] * 1.1 + Q[:, 2] * 1.3), 0, .999)
        for i, c in enumerate(("3ff0bc", "48cdf0", "7f94ff", "c874ff", "ff78c8")):
            yield (t * 5).astype(int) == i, c, .55
    k.lathe([(-3.1, 3.3), (3.9, 3.3)], Mat("80f0d8 a0f0f0", decal=aurora, local=True), "glass", 6, L, caps=(False, False))
    for y in (-2.2, .4, 3.0):                                                                            # the lantern's three hoops of light
        k.ring(4.75, .2, Mat("c8fff0 ffffff", glow=("d8fff4", .8)), f"hoop{y}", 12, 4, L + Vector((0, y, 0)), (90, 0, 0))
    k.lathe([(-6.4, .5), (-4.4, 4.9), (4.0, 5.1), (7.0, 1.6), (9, .6)], au, "bulb", 8, L)
    k.aura([k.ghost()], flame_steps(.8, ("30e8b8", .17), ("30a0f8", .11), ("8060ff", .06)))
    for j, (c, ph, r) in enumerate(((("1ff0a8", "30c8ff", "8f6cff", "ff5cd0"), 0, 7.4), (("ff5cd0", "8f6cff", "30c8ff", "1ff0a8"), pi, 8.8))):       # two aurora bands round the lantern
        k.ribbon([L + Vector((cos(ph + t * 4.4) * r, -7 + 15 * t, sin(ph + t * 4.4) * r)) for t in np.linspace(0, 1, 11)], 1.7, c, layer=3 + j, strength=.42, solid=.6)
    for i in range(4):
        a = 2 * pi * i / 4
        k.shard(L + Vector((cos(a) * (6.3 + i % 2 * 2.4), -5 + 2.1 * i, sin(a) * (6.3 + i % 2 * 2.4))), .5, 1.25, Mat("a8ffe6 ffffff", glow=("a0ffe4", 1)), f"star{i}", layer=3)
    C = A + g * 11.2 * q
    k.move(i0, j0, Matrix.Translation(C) @ Vector((0, 1, 0)).rotation_difference(-g).to_matrix().to_4x4() @ Matrix.Scale(q, 4))
    k.orbit(3, C, -g, 1.3); k.orbit(4, C, -g, -.9)
    return k, 29.5, ("FFFFFF", .07, .68, 1.0), {}


# ------------------------------------------------------------------------------------------------ polearms
def zephyrs_sigh():
    """Gale Lancer: a slim jade lance, a long leaf blade with a wind-lit vein, two swept wings, one green ribbon."""
    k = Kit("zephyrs_sigh")
    ja = Mat("06281f 0d4433 176349 25875f 46b07c 90dfb0", "wood", .15, .46)
    au, wh, sk = Mat(GOLD), Mat(WHITE, "wrap", base=.52, pitch=2.8), Mat("1d5a38 2f7a4d 4aa568 74cf87 a8ecb0", "cloth", .2, .5)
    bud = Mat("7fae92 b9dcc2 e2f4e4 ffffff", base=.6)
    k.lathe([(-9, .05), (-5.2, 1.15), (-4.2, 1.5), (-2.2, 1.5), (-1.2, 1.0), (0, 1.0)], au, "butt", 6)
    k.lathe([(0, .92), (30, 1.02), (84, .92)], ja, "shaft", 8, caps=(False, False))
    k.lathe([(27, 1.3), (39, 1.3)], wh, "grip", 8, density=2)
    for y in (6, 26.6, 33, 39.4, 52, 68, 79):                                                            # 26.6, 33 and 39.4: the shipped grip's three gold rings
        big = 1.75 if y in (26.6, 33, 39.4, 79) else 1.4
        k.lathe([(-.6, 1.0), (-.35, big), (.35, big), (.6, 1.0)], au, f"ring{y}", 8, (0, y, 0), caps=(False, False))
    k.tube([(cos(y * .36) * 1.2, y, sin(y * .36) * 1.2) for y in np.arange(68, 80, 1.4)], .24, au, "vine", 4)
    for y, a in ((46, 200), (56, 20), (64, 160)):                                                        # the old vine: three tendrils, a white bud on each
        d = Vector((cos(rad(a)), 0, .5 * sin(rad(a)) + .3))
        q = Vector((0, y, 0))
        k.tube([q + d * .7, q + d * 1.7 + Vector((0, 1.5, 0)), q + d * 3.0 + Vector((0, 2.0, 0))], [.42, .34, .2], ja, f"tendril{y}", 4)
        k.shard(q + d * 3.5 + Vector((0, 2.4, 0)), .85, 1.6, bud, f"bud{y}", rot=(0, 0, -d.x * 50))
    k.lathe([(80, 1.3), (82, 1.9), (84.5, 1.7), (87, .9)], au, "socket", 8)

    def vein(P, n):
        e = np.abs(P[:, 0])
        yield (np.abs(e - 1.0) < .3) & (P[:, 1] < 104) & (P[:, 1] > 90), "5cf5d8", .8
    bl = Mat("1f5c48 2f7d60 4a9c78 6cbc92 9ad8b4 d8f6e4", "steel", .10, .46, decal=vein)
    hw = [(84, .9), (86, 2.2), (89, 3.6), (92, 4.0), (97, 3.55), (103, 2.6), (108, 1.6), (112.5, .5), (115, .02)]
    k.blade([(y, -w, w) for y, w in hw], .14, .85, bl, "blade", .36, density=2)
    k.blade([(y, -w, w) for y, w in hw[1::2] + hw[-1:]], .14, .85, bl, "bladelight", .36)
    k.aura([k.ghost()], flame_steps(.65, ("38f090", .28), ("1fd880", .17), ("10a868", .09)))
    for s in (1, -1):                                                                                    # swept wings: three feathers a side
        for j, (h, w, a) in enumerate(((10.5, 1.5, 34), (7.6, 1.25, 56), (5.2, 1.0, 80))):
            k.prism([(0, 0), (w * s, h * .25), (w * .95 * s, h * .62), (.1 * s, h), (-.45 * s, h * .5)], 0, .48 - j * .08, au if j != 1 else bud, f"fin{s}{j}", .22, (.8 * s, 82.4 - j * .7, 0), (0, 0, -a * s))
    k.gem((0, 83.2, 1.75), 1.0, Mat("4affa0 d8ffe8", glow=("7affb4", 1)), "gem", 1, (1, 1.3, .7)); k.gem((0, 83.2, -1.75), 1.0, Mat("4affa0 d8ffe8", glow=("7affb4", 1)), "gem2", 1, (1, 1.3, .7))
    # the ribbon: thin folded cloth that falls from the socket and trails back along the shaft; the feather hangs from its end
    t = np.linspace(0, 1, 9)
    R = [Vector((-1.0 - 11.5 * u ** .8, 78.6 - 1.5 * u - 9.0 * u ** 2.2, 1.0 * sin(u * 9))) for u in t]
    k.cloth(R, [(.15 * sin(i * 2.1), 1, .9 * (-1) ** i * .8) for i in range(9)], sk, "ribbon", [.8, 1.0, 1.15, 1.2, 1.2, 1.15, 1.1, 1.0, .5], .07)
    k.gem(R[-1], .8, au, "charmcap", 1)
    k.prism([(0, 0), (1.5, -1.8), (1.35, -4.4), (0, -7.0), (-1.35, -4.4), (-1.5, -1.8)], 0, .22, Mat("8fa89a c2d6c8 e8f2ea ffffff", "feather", base=.86), "feather", .1, R[-1] + DOWN * .4, (0, 0, -72), density=2)
    k.box(R[-1] + Vector((sin(rad(-72)), -cos(rad(-72)), 0)) * 3.4, (.3, 6.0, .7), au, "featherquill", (0, 0, -72))
    C = Vector((0, 95, 0))
    for j in range(2):                                                                                   # two streams of wind round the head
        k.ribbon([Vector((cos(j * pi + t * 6.6) * (3.0 + 4.6 * sin(pi * t)), 72 + 41 * t, sin(j * pi + t * 6.6) * (3.0 + 4.6 * sin(pi * t)))) for t in np.linspace(0, 1, 15)], .95, ("18e088", "48f0a8", "a0ffd0"), layer=3, strength=.6)
    for i in range(4):
        a = 2 * pi * i / 4
        k.shard((cos(a) * 6.4, 78 + 6 * i, sin(a) * 6.4), .75, 1.5, Mat("46b07c a8ecb0", glow=("7affb4", .7)), f"leaf{i}", rot=(40, i * 50, 30), sides=3, layer=4)
    k.orbit(3, C, (0, 1, 0), 3.2); k.orbit(4, C, (0, 1, 0), 1.7)
    return k, 33, ("FFFFFF", .10, .62, 1.0), {}


def seraph_wing_halberd():
    """War-Doll Seraph: porcelain and gold; the forward wing carries a crescent steel edge (the axe), the rear one narrows to a point (the fluke), a spear blade between them, a halo over the tip."""
    k = Kit("seraph_wing_halberd")
    au, po = Mat(GOLD), Mat(WHITE, "wood", .08, .56)
    na, ns = Mat("0c0e30 161a4e 20286e 2e3a8e 4452aa", "wrap", base=.46, pitch=2.8), Mat("0c0e30 161a4e 20286e 2e3a8e 4452aa", "cloth", .2, .46)
    k.lathe([(-5.2, 2.3), (-4.4, 2.2), (-2.2, 1.35), (-1.0, 1.0), (-.4, 1.0)], au, "bell", 8)
    k.lathe([(-.6, 1.0), (84, 1.0)], po, "shaft", 8, caps=(False, False))
    k.lathe([(26, 1.35), (40, 1.35)], na, "grip", 8, density=2)
    for y in (12, 25.6, 30.4, 35.6, 40.4):                                                               # the grip's four gold rings, two at the ends and two inside
        b = 1.5 if y == 12 else 1.95 if y in (25.6, 40.4) else 1.75
        k.lathe([(-.8, 1.0), (-.45, b), (.45, b), (.8, 1.0)], au, f"joint{y}", 8, (0, y, 0), caps=(False, False))
    for y in (50, 70):                                                                                   # the two gold balls of the shaft
        k.lathe([(-1.7, 1.0), (-1.0, 1.65), (1.0, 1.65), (1.7, 1.0)], au, f"ball{y}", 8, (0, y, 0), caps=(False, False))
    k.lathe([(78, 1.1), (80, 2.1), (83, 2.3), (85, 1.5), (88, 1.1)], au, "socket", 8)
    for f in (1, -1):
        k.gem((0, 82.2, 2.1 * f), 1.35, Mat("3f7cff 8fc4ff f0f8ff", glow=("6fb0ff", 1)), f"gem{f}", 1, (1, 1.35, .7))

    def inlay(P, n):
        x, y = np.abs(P[:, 0]), P[:, 1]
        yield (x < .85) & (y < 110), "b98938", 0
        yield (x < .3) & (y < 106) & (y > 88), "ffd98a", .6
    sp = [(85, .9), (87.5, 2.2), (91, 3.0), (96, 2.8), (102, 2.2), (108, 1.4), (113, .6), (116, .02)]
    k.blade([(y, -w, w) for y, w in sp], .14, .95, Mat(STEEL, "steel", .10, .56, decal=inlay), "leaf", .34, density=2)
    ice = flame_steps(.7, ("8fc8ff", .30), ("5a9cff", .20), ("3a68f0", .11))
    k.blade([(y, -w, w) for y, w in sp[2::2] + sp[-1:]], .14, .95, au, "leaflight", .34)
    k.aura([k.ghost()], ice, fade=lambda P: (P[:, 1] - 90) / 9)
    lav = Mat("4a4f96 6268b4 8088d0 a2aae6 c4caf4", "feather", base=.70)
    wh = Mat("a88a62 ceb78e ebdcb8 fbf3dc fffef8", "feather", base=.66, glow=("fff0d8", .17))
    lit = Mat("ffe9a8 ffffff", glow=("ffeaa8", .85))
    fe = lambda h, w: [(-w * .35, 0), (w * .35, 0), (w * .85, h * .42), (w, h * .74), (w * .55, h * .93), (0, h), (-w * .7, h * .9), (-w, h * .7), (-w * .8, h * .4)]
    ptd = lambda h, w: [(-w * .35, 0), (w * .35, 0), (w * .9, h * .4), (w * .75, h * .72), (0, h), (-w * .75, h * .72), (-w * .9, h * .4)]
    AXE = ((44, 13.6), (63, 15.2), (82, 15.8), (101, 15.2), (120, 13.6))
    FLUKE = ((62, 11.0), (74, 14.5), (86, 18.5), (98, 14.5), (110, 11.0))
    for s, fan, fn, w in ((-1, AXE, fe, 2.6), (1, FLUKE, ptd, 1.75)):                                     # five white feathers over five lavender ones, a wing
        for j, (a, h) in enumerate(fan):
            o = Vector((1.0 * s, 82, 0))
            e = Vector((sin(rad(a)) * s, cos(rad(a)), 0))
            k.prism(fn(h + 2.2, w), 0, .10, lav, f"under{s}{j}", 0, o + Vector((0, 0, (j - 2) * .12)), (0, 0, -a * s), density=2)
            k.box(o + e * (h + .6), (.45, 2.6, .5), au, f"spine{s}{j}", (0, 0, -a * s))
            for f in (1, -1):                                                                            # white on both faces, leaning 7 degrees out and twisted 12, so the wing is a cupped fan and not a sheet
                R = (7 * f, 13 * s * f, -a * s)
                m = Matrix.Rotation(rad(R[2]), 3, "Z") @ Matrix.Rotation(rad(R[1]), 3, "Y") @ Matrix.Rotation(rad(R[0]), 3, "X")
                q = o + Vector((0, 0, f * .5))
                k.prism(fn(h, w * .94), 0, .16, wh, f"feather{s}{j}{f}", 0, q, R, density=2)
                k.box(q + m @ Vector((0, h * .46, .24 * f)), (.5, h * .66, .22), lit, f"quill{s}{j}{f}", R)
    # the axe edge: a steel crescent along the rim of the forward wing, ground to a bright bevel
    O = Vector((-1.0, 82, 0))
    ring = []
    N = 14
    for i in range(N + 1):
        t = i / N
        a = rad(24 + 116 * t)
        u = Vector((-sin(a), cos(a), 0))
        full = sin(pi * t) ** .55 if 0 < t < 1 else 0
        r = 19.6 + 1.0 * (1 - full)
        ring.append([O + u * (r - 5.4 * full - .02) + Vector((0, 0, -.42 * full - .01)), O + u * (r - 1.9 * full - .01) + Vector((0, 0, -.85 * full - .01)), O + u * r,
                     O + u * (r - 1.9 * full - .01) + Vector((0, 0, .85 * full + .01)), O + u * (r - 5.4 * full - .02) + Vector((0, 0, .42 * full + .01))])

    def edge(P, n):                                                                                      # the ground bevel is its own facet: bright, with a hair of light
        yield np.full(len(P), .3 < abs(n[2]) < .95), "f4f8ff", .10
    k.loft(ring, Mat("4a5468 667189 8792a8 a9b4c6 c6cfdc", "steel", .06, .44, decal=edge), "axe", density=2)
    k.aura(k.parts[-1:], ice)
    # sash: two tails of folded cloth under the grip
    for j, (l, z) in enumerate(((11.0, .45), (8.5, -.45))):
        k.cloth([Vector((-1.2, 25.6, z)) + DOWN * l * t + Vector((0, (1.1, -2.6)[j] * t, .35 * sin(t * 7 + j))) for t in np.linspace(0, 1, 5)], [(0, 1, .22 * (-1) ** i) for i in range(5)], ns, f"sash{j}", [.45, .85, 1.1, 1.25, 1.35], .08)
    H = Vector((0, 121, 0))
    k.ring(8.6, .4, Mat("f3cb58 fff0a8 ffffff", glow=("ffd860", .8)), "halo", 24, 4, H, layer=3)
    k.ring(8.6, .4, au, "halolight", 24, 4, H, layer=3)
    k.aura([k.ghost()], flame_steps(.42, ("ffcc48", .36), ("ffb428", .18)))
    for i in range(4):
        a = rad(45 + 90 * i)
        k.shard(H + Vector((cos(a) * 8.6, sin(a) * 8.6, 0)), .85, 1.7, Mat("ffe28a ffffff", glow=("fff0b0", 1)), f"ray{i}", (0, 0, 45 + 90 * i - 90), layer=3)
    k.orbit(3, H, (0, 0, 1), 1.2)
    return k, 33, ("FFFFFF", .08, .66, 1.0), {}


# ------------------------------------------------------------------------------------------------ the greatsword
def sunbrand():
    """Dawnbreaker Knight: a long bevelled blade with a burning core sunk in its fuller, a sun for a guard and two curved quillons with lit tips."""
    k = Kit("sunbrand")
    au, wh = Mat(GOLD), Mat("b8a890 d8ccb4 efe8d8 ffffff", "wood", .1, .6)
    k.lathe([(-22.4, 1.3), (-21.6, 2.5), (-19.4, 2.9), (-17.6, 2.2), (-17.0, 1.3)], au, "pommel", 8, sq=(1, .8))
    for f in (1, -1):
        k.shard((0, -19.7, 2.1 * f), 1.35, 1.7, Mat("ffe9a8 fffaf0", glow=("ffd880", 1)), f"pommelgem{f}")
    k.lathe([(-17, 1.15), (-3.4, 1.4)], Mat(LEATHER, "wrap", base=.46, pitch=2.8), "grip", 8, sq=(1, .82), density=2)
    for y in (-16.8, -10.2, -3.6):
        k.lathe([(-.7, 1.2), (-.4, 1.95), (.4, 1.95), (.7, 1.2)], au, f"gring{y}", 8, (0, y, 0), sq=(1, .85), caps=(False, False))
    # guard: sun disc with a ring of twelve lit rays, spikes, a burning heart, two quillons
    k.prism([(5.0 * cos(rad(30 * i + 15)), 5.0 * sin(rad(30 * i + 15))) for i in range(12)], 0, 1.75, Mat(GOLD, base=.44), "sun", .5)
    k.lathe([(-1.4, 5.2), (1.4, 5.2)], au, "sunlight", 12, rot=(90, 0, 0))
    k.aura([k.ghost()], flame_steps(.9, ("ffb030", .42), ("ff8a14", .28), ("ff6a08", .15)))
    for f in (1, -1):
        for i in range(12):
            a = rad(30 * i + 15)
            k.box((cos(a) * 3.65, sin(a) * 3.65, 1.75 * f), (.62, 1.5, .4), Mat("ffb43c ffe08a", glow=("ffb43c", .95)), f"sunray{f}{i}", (0, 0, 30 * i - 75))
        k.gem((0, 0, 1.75 * f), 2.0, Mat("ff9428 ffc850 fff0c0", glow=("ffb848", 1)), f"sunheart{f}", 2, (1, 1, .6))
    for i in range(12):
        if 30 * i not in (0, 180, 90):
            a = rad(30 * i)
            k.shard((cos(a) * 5.4, sin(a) * 5.4, 0), .95, 4.4 if i % 2 else 3.0, au, f"ray{i}", (0, 0, 30 * i - 90))
    for s in (1, -1):
        Q = [Vector((x * s, y, 0)) for x, y in ((4.2, .2), (7.4, -1.3), (10.6, -1.7), (13.6, -.5), (16.0, 2.0))]
        k.tube(Q, [1.75, 1.6, 1.35, 1.0, .65], au, f"quillon{s}", 6, flat=.8)
        k.tube([q + Vector((0, 1.0 - .13 * i, 0)) for i, q in enumerate(Q[:4])], .42, wh, f"inlay{s}", 4)
        k.shard((16.7 * s, 3.1, 0), 1.25, 2.3, Mat("ffe9a8 fffaf0", glow=("ffd880", 1)), f"tip{s}", (0, 0, -28 * s))
        k.aura(k.parts[-1:], flame_steps(.7, ("ffa020", .36), ("ff7a10", .20)))
        k.shard((3.6 * s, 8.2, 0), .9, 3.4, au, f"claw{s}", (0, 0, -8 * s))
    # the collar is split down the middle, so the light runs from the sun into the blade
    for s in (1, -1):
        k.prism([(1.05 * s, 4.0), (4.4 * s, 4.0), (5.0 * s, 7.0), (2.6 * s, 8.8), (1.05 * s, 11.4)], 0, 1.5, au, f"collar{s}", .35)
    k.box((0, 6.4, 0), (2.2, 5.4, 1.1), Mat("56310e 7a4412"), "channel")
    # blade: thin edges, a bright ground bevel, darker flats, a sunk fuller with the core lying in it
    st = [(5, 4.0, 1.75), (14, 4.0, 1.75), (28, 3.8, 1.6), (42, 3.55, 1.25), (52, 3.35, .8), (59, 2.7, .3), (65, 1.2, .04), (68.8, .02, .01)]
    rings = []
    for y, w_, f in st:
        b = min(1.35, w_ * .42)
        tm = 1.2 * min(1, w_ / 2.6)
        d = min(.62, f * .9)
        half = [(-w_, .16), (-w_ + b, tm), (-f - .01, tm + .05), (-f * .72, tm - d), (f * .72, tm - d), (f + .01, tm + .05), (w_ - b, tm), (w_, .16)]
        rings.append([Vector((x, y, z)) for x, z in half] + [Vector((x, y, -z)) for x, z in half[::-1]])

    def grind(P, n):
        nx = np.abs(n[0])
        yield np.full(len(P), (nx > .3) & (np.abs(P[:, 0]) > 1.9)), "fffaf0", .16
        yield np.full(len(P), (nx > .3) & (np.abs(P[:, 0]) < 1.9) & (np.abs(P[:, 0]) > -1) & (P[:, 1] < 58).all()), "b8621c", .55
    k.loft(rings, Mat("56535e 6e6b76 88858e a5a1a6 c6c0ba fbf6ea", "steel", .05, .40, decal=grind), "blade", density=2)
    for f in (1, -1):
        for nm, m, q0, dz in (("core", Mat("ff9a28 ffb040", glow=("ff9620", .9)), .74, .10), ("heart", Mat("ffe490 fffbe6", glow=("ffe9a0", 1)), .40, .20)):
            k.loft([[Vector((s * max(.02, r_ * q0), y, f * (z + e))) for s, e in ((-1, 0), (1, 0), (1, -.08), (-1, -.08))] for y, r_, z in
                    ((4.4, 1.35, 1.02 + dz), (12, 1.5, .62 + dz), (28, 1.6, .60 + dz), (42, 1.25, .60 + dz), (52, .8, .55 + dz + .04), (59.5, .02, .92 + dz))], m, f"{nm}{f}", caps=(False, False))
    k.blade([(y, -w_, w_) for y, w_, _ in st], .16, 1.2, au, "bladelight", .3)
    k.aura([k.ghost()], flame_steps(.75, ("ffb030", .50), ("ff9018", .36), ("ff7208", .24), ("f85a00", .13)))
    for i in range(5):
        a = 2.4 * i
        k.shard((cos(a) * (5.6 + i % 2), 12 + 11 * i, sin(a) * (4.4 + i % 2)), .42, 1.3, Mat("ffd060 ffffff", glow=("ffc850", 1)), f"mote{i}", layer=3)
    k.orbit(3, (0, 0, 0), (0, 1, 0), 1.8)
    return k, -10, ("FFFFFF", .09, .72, 1.0), {}


# ------------------------------------------------------------------------------------------------ the bow
def nightfalls_reach():
    """Void Fletcher: a tall black recurve with gold backs and a star in the riser. Belly to -z, like the mod's other bows; three draw stages."""
    k = Kit("nightfalls_reach")

    bk = Mat("130e1d 211a31 322847 443760 574773 6f5c92", "wood", .14, .42)
    au, vi = Mat(GOLD), Mat("7a34d8 b06cff ecc8ff", glow=("a860ff", 1))
    limb = [(0, 5, .4), (0, 9, .55), (0, 14, -.4), (0, 19, -2.8), (0, 23.5, -6.0), (0, 27, -8.7), (0, 29.6, -9.6), (0, 32, -8.8), (0, 33.6, -6.9)]
    NOCK = Vector((0, 30.2, -9.9))
    k.lathe([(-5.5, 1.35), (-2, 1.15), (2, 1.15), (5.5, 1.35)], Mat("1c0f16 3a1a2c 5a2a48 7c4066", "wrap", base=.48, pitch=2.6), "grip", 6, (0, 0, .3), sq=(.9, 1.1), density=2)
    for s in (1, -1):
        L = [Vector((0, y * s, z)) for _, y, z in limb]
        k.tube(L, [1.45, 1.35, 1.2, 1.08, .95, .8, .66, .5, .1], bk, f"limb{s}", 4, up=(1, 0, 0), flat=1.0)
        k.tube([p + Vector((0, .35 * s, .95 - .055 * i)) for i, p in enumerate(L[:-1])], [.7, .72, .66, .6, .52, .46, .4, .3], au, f"back{s}", 4, up=(1, 0, 0))
        k.tube([p + (Vector((0, 0, 0))) for p in L[5:9]], [1.0, .95, .8, .12], au, f"goldtip{s}", 4, up=(1, 0, 0))
        k.box((0, 5.6 * s, .4), (3.3, 1.5, 3.5), au, f"cap{s}", bevel=.4)
        # a gold fin and a violet crystal at the shoulder of each limb, a crescent at the tip
        for j, (y, z, h) in enumerate(((9.5, 1.2, 5.4),)):
            k.prism([(0, 0), (1.3, 0), (1.9, h * .55), (3.4, h), (.7, h * .72)], 0, .38, au, f"fin{s}{j}", .18, (0, y * s, z), (0, -90, 0))
            k.parts[-1]["bm"].verts.ensure_lookup_table()
            if s < 0:
                for v in k.parts[-1]["bm"].verts:
                    v.co.y = 2 * y * s - v.co.y
                import bmesh
                bmesh.ops.reverse_faces(k.parts[-1]["bm"], faces=k.parts[-1]["bm"].faces[:])
        k.shard((0, 12.4 * s, 1.5), .8, 2.0, vi, f"crystal{s}")
        k.gem(NOCK * 1 if s > 0 else Vector((0, -NOCK.y, NOCK.z)), .8, au, f"nock{s}", 1)
    # riser: an eight-pointed star round a dark gem, seen from the front and the sides
    for f in (90, 0):
        k.prism([((4.6 if i % 4 == 0 else 2.6 if i % 2 == 0 else 1.15) * cos(rad(22.5 * i)), (4.6 if i % 4 == 0 else 2.6 if i % 2 == 0 else 1.15) * sin(rad(22.5 * i))) for i in range(16)], 0, .42, au, f"star{f}", .2, (0, 0, 2.9), (0, f, 0))
    k.box((0, 0, 1.5), (2.5, 8.6, 1.5), au, "riser", bevel=.4)
    k.gem((0, 0, 3.0), 1.65, vi, "heart", 2)
    k.gem((0, 0, NOCK.z), .75, Mat("d8a8ff ffffff", glow=("e8c8ff", 1)), "bead", 1)
    k.tube([(0, NOCK.y * t, NOCK.z) for t in np.linspace(-1, 1, 9)], .17, Mat("d8a8ff ffffff", glow=("d8a8ff", 1)), "string", 4)
    for s in (1, -1):
        L = [Vector((0, y * s, z)) for _, y, z in limb]
        k.tube(L[1:7], [1.45, 1.3, 1.16, 1.02, .9, .8], bk, "limblight", 4, up=(1, 0, 0))                # a thin violet rim that dies before the gold tip
        k.aura([k.ghost()], flame_steps(.55, ("9a50ff", .36), ("7a30e8", .20)), fade=lambda P: np.minimum((26 - np.abs(P[:, 1])) / 11, (np.abs(P[:, 1]) - 7.5) / 4))
        for x in (1, -1):                                                                                # one small constellation on each side of the limb: four stars on a thread
            S = [Vector((x * w, y * s, z)) for w, y, z in ((1.02, 10.5, .55), (.94, 14.2, -.2), (.86, 17.6, -2.2), (.76, 21.4, -4.4))]
            k.tube([p + Vector((x * .04, 0, 0)) for p in S], .09, Mat("8a6cc8", glow=("8a5cf0", .6)), f"thread{s}{x}", 3, caps=(False, False))
            for i, p in enumerate(S):
                k.shard(p, (.42, .3, .36, .26)[i], (.8, .5, .65, .45)[i], Mat("d8c0ff ffffff", glow=("d0b0ff", 1)), f"dot{s}{x}{i}")
    k.lathe([(-2, .3), (-1.3, 1.5), (0, 2.0), (1.3, 1.5), (2, .3)], vi, "heartlight", 12, (0, 0, 3.0), (90, 0, 0))
    k.aura([k.ghost()], flame_steps(.8, ("b060ff", .30), ("8a38f0", .19), ("6a20d8", .10)))
    k.tube([(0, NOCK.y * t, NOCK.z) for t in np.linspace(-1, 1, 9)], .17, vi, "stringlight", 4, caps=(False, False))
    k.aura([k.ghost()], flame_steps(.3, ("a860ff", .40), ("8038f0", .22)))
    for i in range(0, 8, 2):
        a = 2 * pi * i / 8 + pi / 4
        k.shard((cos(a) * 6.8, sin(a) * 6.8, 2.8), .55 if i % 2 else .8, 1.4 if i % 2 else 2.1, Mat("9a48ff f0d8ff", glow=("c080ff", 1)), f"orb{i}", (0, 0, 45 * i - 45), layer=3)
    k.orbit(3, (0, 0, 2.8), (0, 0, 1), -1.5)

    def draw(d):
        """limbs bend toward the archer, the string becomes a V; d = 0..1"""
        def f(v):
            x, y, z = v
            t = max(0.0, (abs(y) - 6) / 26)
            sg = 1 if y > 0 else -1
            ny, nz = NOCK.y - 3.4 * d, NOCK.z - 5.6 * d
            if abs(x) < 1.3 and abs(z - NOCK.z) < 1.0 and abs(y) <= NOCK.y + .1 and not (abs(y) > 25 and z > NOCK.z + .25):       # the string and its light
                q = abs(y) / NOCK.y
                return np.array((x, q * ny * sg, (nz - 15.5 * d) * (1 - q) + nz * q + (z - NOCK.z)))
            return np.array((x, y - sg * 3.4 * d * t ** 1.6, z - 5.6 * d * t ** 1.5))
        return f
    return k, 0, ("FFFFFF", .08, .62, 1.0), {"_pull1": draw(.35), "_pull2": draw(.7), "_pull3": draw(1.0)}


# ------------------------------------------------------------------------------------------------ Stonehide
STONE = "2a2420 40372f 5c5044 7a6c59 988a72 b8a68a"
HEWN = "4a4036 6a5d4c 8a7b64 a8977b c4b293 e0d0b0"


def cairnbreaker_maul():
    """Stonehide Brute: a cross of hewn stones, two hammer heads and a standing stone on top, embers alive in the joints, on a wrapped haft with gold bands."""
    k = Kit("cairnbreaker_maul")
    ir, au = Mat("17161b 2a282f 413e48 5e5a66 837e8a b4aeb8", base=.44), Mat(GOLD)
    C = Vector((0, 51, 0))

    def scorch(P, n):                                                                                    # the stone is burnt dark next to a joint, and the ember light spills on it
        x, y = np.abs(P[:, 0]), P[:, 1] - C.y - .3
        near = np.abs(x - 5.35)
        yield near < 2.0, "3a2c23", 0
        yield near < 1.25, "2a1b14", .0
        yield near < .85, "6e2a10", .24
        if abs(n[2]) > .6:
            q = (x < 4.0) & (np.abs(y) < 4.1) & (np.abs(P[:, 2]) < 5.3)
            yield q, "2e221b", 0
            yield q & (np.abs(x - 2.95) < .75), "6e2a10", .20
    st, hw = Mat(STONE, "stone", .24, .46, decal=scorch), Mat(HEWN, "stone", .24, .48, decal=scorch)
    dk = Mat("120d0b 1d1512 2a1f1a 3a2c25 4c3b31", "stone", .14, .45, decal=scorch)
    k.lathe([(-3.6, 1.2), (-2.8, 2.4), (-.7, 2.4), (0, 1.6)], au, "pommel", 6)
    k.lathe([(0, 1.45), (20, 1.25), (46, 1.5)], Mat("24130b 3c2114 543020 6b4028 845236 a06c4a", "wood", .2, .46), "haft", 6, caps=(False, False))
    k.lathe([(4, 1.75), (17, 1.65)], Mat(LEATHER, "wrap", base=.40), "grip", 6, density=2)
    for i in range(5):                                                                                   # the five raised leather ridges of the shipped grip
        k.lathe([(-.95, 1.7), (-.65, 2.2), (.65, 2.2), (.95, 1.7)], Mat("24110a 3d2015 58301f 70422c 8a5840 a87458", "cloth", .06, .44), f"ridge{i}", 6, (0, 5.3 + 2.6 * i, 0), caps=(False, False))
    for y in (3.4, 17.6, 27, 39):
        k.lathe([(-.7, 2.15), (.7, 2.15)], ir if y > 20 else au, f"bandy{y}", 6, (0, y, 0))
    k.box(C, (10.0, 12.6, 10.2), st, "core", bevel=1.0)
    k.box(C + Vector((0, 7.0, 0)), (7.6, 2.8, 7.6), hw, "shoulder", (0, 1.5, 0), bevel=.6)
    k.box(C + Vector((0, 11.4, 0)), (5.2, 7.2, 5.4), hw, "topstone", (0, -3, 1), bevel=.8)       # the tall stone that makes the head a cross
    k.box(C - Vector((0, 6.9, 0)), (7.4, 2.2, 7.4), hw, "chin", bevel=.5)
    seam = Mat("ff7a1c ffb048", glow=("ff8a22", 1))
    for sx in (-1, 1):
        k.box(C + Vector((6.6 * sx, 0, 0)), (1.8, 10.2, 9.0), dk, f"band{sx}", bevel=.4)
        k.box(C + Vector((5.35 * sx, 0, 0)), (.55, 10.5, 9.3), seam, f"seam{sx}")
        k.box(C + Vector((9.5 * sx, 0, 0)), (4.4, 9.6, 9.6), hw, f"hammer{sx}", (1.5 * sx, 0, 1.2), bevel=1.0)
        k.prism([(4.8 * cos(rad(45 * i + 22.5)), 4.8 * sin(rad(45 * i + 22.5))) for i in range(8)], 0, .6, ir, f"face{sx}", .3, C + Vector((11.8 * sx, 0, 0)), (0, 90, 0))
        for i in range(4):                                                                               # studs on the iron striking plates
            a = rad(90 * i + 45)
            k.box(C + Vector((12.3 * sx, 3.0 * sin(a), 3.0 * cos(a))), (.9, 1.2, 1.2), au, f"stud{sx}{i}", bevel=.25)
        k.box(C + Vector((5.35 * sx, 0, 0)), (.3, 12.2, 9.8), au, "seamlight")
        k.aura([k.ghost()], flame_steps(.42, ("ff8a22", .32), ("ff6a12", .17), ("f04e08", .08)))
    for z in (-1, 1):                                                                                    # the raised panel with a lit seam on each side
        k.box(C + Vector((0, .3, 5.5 * z)), (4.7, 6.0, 1.5), hw, f"panel{z}", bevel=.4, jitter=.1, seed=12 + z)
        for sx in (-1, 1):
            k.box(C + Vector((2.95 * sx, .3, 5.0 * z)), (.45, 6.0, .5), seam, f"line{z}{sx}")
    k.lathe([(38.6, 1.6), (39.0, 2.5), (40.8, 2.5), (41.2, 1.7)], au, "neck1", 6)
    k.lathe([(41.6, 1.8), (42.0, 2.8), (43.4, 2.8), (43.8, 2.2)], au, "neck2", 6)
    return k, 10.5, ("FFFFFF", .06, .60, 1.0), {}


def monolith_shield():
    """Stonehide Brute: one standing stone in a dark channel, ringed with hewn blocks, a lit diamond with a rune cut into it, straps and iron to hold it."""
    k = Kit("monolith_shield")
    ir, au = Mat("17161b 2a282f 413e48 5e5a66 837e8a b4aeb8", base=.44), Mat(GOLD)
    le = Mat("24110a 3d2015 54301f 683c28 7e4e36 9a6a4c", "wood", .10, .46)

    def moss(P):                                                                                         # three corners only, in clumps
        for cx, cy, r in ((-13.5, -21.0, 6.6), (12.5, -21, 4.6), (11.0, 16, 4.4)):
            d = np.hypot(P[:, 0] - cx, P[:, 1] - cy) + 2.2 * noise(P * .5, 1, 43)
            yield d < r, "4d5b30", 0
            yield d < r - 2.4, "6c7c40", 0

    def face(P, n):
        yield from moss(P)
        if n[2] > .6:                                                                                    # ember light on the stone, close round the diamond only
            d = np.abs(P[:, 0]) / 7.6 + np.abs(P[:, 1] - 1.0) / 9.2
            for lim, c, s in ((1.44, "7a5038", .10), (1.31, "9a5a30", .24), (1.18, "c06a28", .42)):
                yield d < lim, c, s
    base = Mat("1a1413 261e1c 332a28 433836 564a46", "stone", .10, .42)
    out = [(-11.0, -21), (-9.0, -23), (8.6, -22.6), (11.0, -20.4), (11.2, 14), (8.0, 19.4), (2.4, 21.8), (-3.2, 20.8), (-9.2, 17.6), (-11.2, 12.6)]
    k.prism(out, 0, .9, base, "frame")                                                                   # the shipped dark frame: a sunk channel, also seen in the joints between the blocks
    k.prism([(-8.4, -19.6), (8.4, -19.6), (8.4, 12.6), (5.6, 16.6), (1.8, 18.4), (-2.4, 17.6), (-6.4, 15.0), (-8.4, 11.6)], 0, 1.5, Mat(STONE, "stone", .13, .48, decal=face), "slab", .5)
    r = np.random.default_rng(9)
    edge = [((-11.6, -17), 90, 7.6), ((-11.8, -8.6), 91, 7.9), ((-11.9, .1), 90, 8.1), ((-11.8, 8.7), 89, 7.8), ((-9.7, 15.9), 55, 6.8), ((-4.4, 19.9), 24, 5.6), ((4.2, 20.6), -20, 6.0), ((9.4, 16.6), -52, 7.0), ((11.8, 8.9), 90, 7.6), ((11.9, .4), 91, 8.0), ((11.8, -8.3), 89, 7.9), ((11.5, -16.8), 91, 7.6)]
    for i, ((x, y), a, L) in enumerate(edge):                                                            # hewn border blocks, lighter, each its own shade
        k.box((x, y, .2), (L, 3.1 + r.uniform(-.1, .3), 4.4 + r.uniform(-.3, .3)), Mat(HEWN, "stone", .10, .47 + .05 * (i % 3), decal=lambda P, n: moss(P)), f"block{i}", (0, 0, a + r.uniform(-1.5, 1.5)), .55, .14, i)
    for y in (-14.2, 14.2):                                                                              # gold-studded straps across the face
        k.box((0, y, 2.35), (2.5, 27.0, 1.5), le, f"strap{y}", (0, 0, 90), .25)
        for x in (-12.4, -6.2, 0, 6.2, 12.4):
            k.box((x, y, 3.25), (1.7, 1.7, .9), au, f"stud{y}{x}", (0, 0, 45), .3)
    for i, (x, y, h) in enumerate(((-7.3, 20.0, 3.6), (7.0, 20.6, 4.2), (0.2, 23.6, 3.4))):              # crown shards
        k.lathe([(-1.6, 1.6), (.6, 1.4), (h, .15)], Mat(HEWN, "stone", .10, .5), f"crown{i}", 5, (x, y, 0), (0, 40 * i, (-x) * 2.2))
    # the lit diamond, solid as shipped, in a dark bezel; the rune is cut into it: a stem with raised and lowered arms
    dia = lambda a, b: [(a, 0), (0, b), (-a, 0), (0, -b)]
    k.prism(dia(8.2, 9.9), 1.55, .3, base, "bezel", at=(0, 1.0, 0))

    def hot(Q, m):
        d = np.abs(Q[:, 0]) / 7.2 + np.abs(Q[:, 1]) / 8.7
        yield d > .86, "ffb440", .95
        yield d <= .86, "ffe08a", 1
        yield d < .60, "fff6d0", 1
    k.prism(dia(7.2, 8.7), 1.85, .3, Mat("ffe08a fff6d0", glow=("ffe08a", 1), decal=hot, local=True), "diamond", at=(0, 1.0, 0), density=2)
    cutm = Mat("2a0e06 3c1408 52200c", "metal", .0, .5)
    for i, (x, y, l, a) in enumerate(((0, 0, 10.4, 0), (1.55, 2.5, 4.4, 45), (-1.55, 2.5, 4.4, -45), (1.35, -2.5, 3.8, -45), (-1.35, -2.5, 3.8, 45))):
        k.box((x, 1.0 + y, 2.12), (1.15, l, .16), cutm, f"rune{i}", (0, 0, a))
    # the back: grip, two arm loops, iron plates. The grip stands as far behind the front as before, so the fist closes on the same spot
    k.box((0, 0, -4.1), (3.0, 13, 1.4), Mat(LEATHER, "wrap", base=.44), "handle", bevel=.35, density=2)
    for y in (-6.8, 6.8):
        k.box((0, y, -2.9), (6.4, 2.2, 2.6), ir, f"plate{y}", bevel=.3)
        k.box((0, y * 2.0, -2.2), (2.4, 22, .9), le, f"loop{y}", (0, 0, 90), .2)
        for x in (-2.2, 2.2):
            k.box((x, y, -4.3), (.9, .9, .6), au, f"nail{y}{x}")
    for y, w in ((-22.5, 25.4), (21.6, 13.0)):                                                           # the gold foot rail and head plate of the old shield
        k.box((0, y, .2), (w, 3.0, 5.4), au, f"rail{y}", bevel=.5)
        for x in (-w * .36, w * .36):
            k.box((x, y, 3.0), (1.5, 1.5, .8), ir, f"railnail{y}{x}", (0, 0, 45), .2)
    return k, 0, ("FFFFFF", .05, .60, 1.0), {}


# ------------------------------------------------------------------------------------------------ Clockwork Golem
def timekeepers_bulwark():
    """Clockwork Golem: a tower clock's face on a cog, iron slats behind the dial, brass rings, open wheels in the corners, two hands that really turn."""
    k = Kit("timekeepers_bulwark")
    br, au, ir = Mat(BRASS, base=.46), Mat(GOLD), Mat("201a1c 362d2e 524643 72625a 988578 c2ad9a", base=.44)
    N = 20
    cog = []
    for i in range(N):
        a = 2 * pi * i / N
        for d, rr in ((-.62, 20.4), (-.40, 23.4), (.40, 23.4), (.62, 20.4)):
            cog.append((rr * cos(a + d * pi / N), rr * sin(a + d * pi / N)))
    k.prism(cog, -.4, 1.5, br, "cog", .4)
    # the dial: dark behind, seven iron slats across the middle, a cream hour ring round them
    k.lathe([(1.0, 12.6), (1.2, 12.6)], Mat("17110f 211917 2c2220"), "well", 24, rot=(90, 0, 0), caps=(False, True))
    for i in range(7):
        y = -10.05 + 3.35 * i
        a, b = [(11.9 ** 2 - (y + q) ** 2) ** .5 for q in (-1.4, 1.4)]
        k.prism([(-1.4, -a), (1.4, -b), (1.4, b), (-1.4, a)], 1.6, .4, Mat("5a554e 7e786a a0977f bcb298 d6ccb0", "wood", .16, .42 + .05 * (i % 2)), f"slat{i}", 0, (0, y, 0), (0, 0, 90))
    k.lathe([(1.1, 12.0), (2.0, 12.0), (2.0, 16.6), (1.1, 16.6), (1.1, 12.0)], Mat("b8a27a d2c29c e6dabb f3ebd2", "metal", .04, .58, glow=("ffd89a", .20)), "chapter", 24, rot=(90, 0, 0), caps=(False, False))
    k.ring(12.0, .5, au, "inner", 24, 4, (0, 0, 2.0))
    bk = Mat("120d15 1c1520 2a2130 3a3042", "metal", .06, .42)
    for i in range(12):                                                                                  # twelve straight marks, four long and eight short, each its own bar
        l, w_ = (3.7, 1.9) if i % 3 == 0 else (2.5, 1.05)
        a = rad(30 * i)
        k.box((14.35 * sin(a), 14.35 * cos(a), 2.15), (w_, l, .6), bk, f"mark{i}", (0, 0, -30 * i))

    def ticks(P, n):
        a = np.degrees(np.arctan2(P[:, 1], P[:, 0])) % 18
        yield np.full(len(P), 6 < a.mean() < 12), "2a1a14", 0
    k.ring(17.6, 1.5, au, "rim", 28, 6, (0, 0, 1.2))
    k.ring(20.0, 1.0, Mat(GOLD, decal=ticks), "rim2", 60, 4, (0, 0, 1.5), angles=[18 * i + q for i in range(20) for q in (0, 6, 12)])
    for i in range(12):                                                                                  # rivets on the rim, big studs at the quarters
        a = rad(30 * i)
        s = 1.9 if i % 3 == 0 else 1.1
        k.box((17.6 * cos(a), 17.6 * sin(a), 2.75), (s, s, 1.2), ir if i % 3 else Mat("ff9a2c ffc868", glow=("ffa030", .8)), f"rivet{i}", (0, 0, 30 * i + 45), 0 if i % 3 else .25)
    for i, (a, rr, sp) in enumerate(((45, 5.0, 1), (135, 4.3, 1), (225, 5.0, 1), (315, 4.3, 1))):       # four small wheels let into the rim: the copper corners
        c = Vector((21.4 * cos(rad(a)), 21.4 * sin(rad(a)), 1.9))
        teeth = []
        for j in range(8):
            b = 2 * pi * j / 8
            for d, q in ((-.6, rr * .78), (-.36, rr), (.36, rr), (.6, rr * .78)):
                teeth.append((q * cos(b + d * pi / 8), q * sin(b + d * pi / 8)))
        k.prism(teeth, 0, .85, Mat("3a1a10 5e3120 844a30 a06844 bc8258 dca880", base=.46), f"wheel{i}", .22, c)
        k.lathe([(0, rr * .54), (.95, rr * .54)], bk, f"hole{i}", 8, c, (90, 0, 0), caps=(False, True))
        k.gem(c + Vector((0, 0, .9)), .95, Mat("ff9a2c ffc868", glow=("ffa030", .9)), f"axle{i}", 1)

    def hand(L, w, name, layer, a, z):
        shape = lambda e: [(-w * .5 - e, -3.2 - e), (w * .5 + e, -3.2 - e), (w * .42 + e, L * .45), (w * 1.5 + e * 1.6, L * .62 - e * .4), (0, L + e * 2), (-w * 1.5 - e * 1.6, L * .62 - e * .4), (-w * .42 - e, L * .45)]
        if name == "hour":                                                                               # near black in a gold edge; the minute hand is gold, as shipped
            k.prism(shape(.45), z - .22, .16, au, "houredge", layer=layer)
        k.prism(shape(0), z, .3, bk if name == "hour" else au, name, .14, layer=layer)
        k.prism([(-w * .13, 2.6), (w * .13, 2.6), (w * .13, L * .5), (0, L * .84), (-w * .13, L * .5)], z + .34, .10, Mat("ff9a24 ffd070", glow=("ffa030", .9)), name + "core", layer=layer)
        k.orbit(layer, (0, 0, 0), (0, 0, 1), a[0], a[1])
    hand(9.4, 1.9, "hour", 3, (-.10, 58), 2.9)
    hand(14.0, 1.35, "minute", 4, (-1.2, -50), 3.7)
    k.lathe([(1.9, 2.7), (4.0, 2.4), (4.7, 1.7)], au, "hub", 10, rot=(90, 0, 0))
    k.gem((0, 0, 4.8), 1.5, Mat("ff8a1e ffb440 ffe8b0", glow=("ffa82c", .9)), "core", 1, (1, 1, .75))
    for i in range(7):                                                                                   # the back: the same planks, an iron cross, leather, a grip
        x = -15.6 + 5.2 * i
        h = 2 * (17.6 ** 2 - (abs(x) if abs(x) < 15 else 15.0) ** 2) ** .5
        k.box((x, 0, -1.95), (4.8, h, .9), Mat("4a4a52 6a6a72 8c8c92 aeaeb0 cfcdc8", "wood", .16, .42), f"plank{i}")
    for a in (0, 90):
        k.box((0, 0, -2.9), (4.0, 38, 1.5), ir, f"brace{a}", (0, 0, a), .35)
    k.box((0, 0, -4.4), (2.2, 12.5, 2.0), Mat(LEATHER, "wrap", base=.44), "grip", bevel=.4, density=2)
    for y in (-7, 7):
        k.box((0, y, -3.8), (4.0, 2.0, 2.8), au, f"mount{y}", bevel=.4)
    for i in range(6):
        a = rad(60 * i + 30)
        k.box((14.2 * cos(a), 14.2 * sin(a), -2.6), (1.6, 1.6, .9), au, f"bolt{i}", (0, 0, 60 * i))
    q = 7.5                                                                                              # the hub's light lies on the slats, under both hands
    k.card([(-q, -q, 2.12), (q, -q, 2.12), (q, q, 2.12), (-q, q, 2.12)], "radial", col="ff8410", core="ffb040", s=.42)
    return k, 0, ("FFFFFF", .05, .62, 1.0), {}


# id -> builder, apparent length target is the model's own (1 unit = 1/40 block); place angle, display scale of the item's model json
ITEMS = dict(cantors_cinderstaff=(cantors_cinderstaff, 45, .85), aurora_crook=(aurora_crook, 45, .85), zephyrs_sigh=(zephyrs_sigh, 45, .85), seraph_wing_halberd=(seraph_wing_halberd, 45, .85),
             sunbrand=(sunbrand, 45, .85), nightfalls_reach=(nightfalls_reach, 225, .9), cairnbreaker_maul=(cairnbreaker_maul, 45, .85), monolith_shield=(monolith_shield, 90, 1.0), timekeepers_bulwark=(timekeepers_bulwark, 90, 1.0))

FIT = dict(sunbrand=.76, nightfalls_reach=.94, monolith_shield=.91)      # brings them inside the mod's own size classes (weapon_classes.json, hold_audit)
TURN = dict(aurora_crook=180, nightfalls_reach=90)       # mesh -x is forward: the lantern hangs under the shaft, the bow string faces the archer

if __name__ == "__main__":
    path = os.path.join(OUT, "stats.json")
    stats = json.load(open(path)) if os.path.exists(path) else {}
    for i in sys.argv[1:] or ITEMS:
        fn, ang, ds = ITEMS[i]
        k, grip, glow, deform = fn()
        if i in TURN:
            m = np.array(k.turn(TURN[i]))
            deform = {s: (lambda v, f=f: m @ f(m.T @ np.array(v))) for s, f in deform.items()}
        fit = FIT.get(i, 1)
        sc = fit / 40 / ds
        ys = [v.co.y for p in k.parts for v in p["bm"].verts if p["layer"] < 3]
        # placed so the grip lies on the item's middle, where the hand holds it
        d = (grip - min(ys)) * sc
        o = (.5 - d * cos(rad(ang)), .5 - d * sin(rad(ang)))
        stats[i] = k.build(OUT, (*o, ang, sc), grip, glow, deform)
        stats[i]["length_blocks"] = round(stats[i]["length_blocks"] * fit, 2)
    json.dump(stats, open(path, "w"), indent=1)
