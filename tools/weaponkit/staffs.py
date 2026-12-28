"""The staffs that shared one build, or showed a flat picture for a head, each with a shape of its own (PREVIEW). y 0..L, butt to tip.
python -B staffs.py <model dir> <sheet.jpg>     NOW next to NEW, named"""
import math, os, sys
from arms import *
from all_magic import two
from poles2 import S as N

V3 = lambda x, y, z=0: np.array((x, y, z), float)


def shaft(w, P, c, kind="wood", n=8):                                     # a bar through (y, radius, x) points
    for (y0, r0, x0), (y1, r1, x1) in zip(P, P[1:]): w.rod(V3(x0, y0), V3(x1, y1), r0, r1, c, kind, "shaft", n)


def wrap(w, y0, y1, c, wide=8.5): w.grip(y0, y1, wide, (lt(c, .5), c), (dk(c, .5), c, lt(c, .35)))


def ring_(w, y, r, c, wire=1.3, part="band", x=0): w.ring3((x, y, 0), (1, 0, 0), (0, 0, 1), r, r, wire, c, part, 8)


def shard(w, at, to, k, c, glow=None, part="head"):                       # a faceted crystal from at to to
    a, b = V3(*at), V3(*to); m = a + (b - a) * .62
    w.rod(a, m, k * .55, k, c, "steel", part, 6, 150 if glow else 0); w.rod(m, b, k, .15, lt(c, .35), "steel", part, 6, 220 if glow else 0)


def birch():                                                              # a slim white birch stick the girl's teacher cut: bark flecks, a twig stump, one spark
    w = N(346); W_ = "E8E2D4"
    shaft(w, [(0, 4.4, 0), (50, 3.8, .6), (105, 3, -.5), (150, 1.7, .3)], W_)
    for y, h, r in ((8, 2, 4.6), (58, 1.4, 3.9), (66, 2.6, 3.8), (84, 1.2, 3.5), (108, 2, 3.2), (131, 1.4, 2.4)): w.rod(V3(0, y), V3(0, y + h), r, r, "3A3028", "bark", "fleck", 8)
    w.rod(V3(0, 92), V3(8, 101, 1), 1.9, 1.1, W_, "wood", "twig", 6); w.rod(V3(8, 101, 1), V3(8.8, 102, 1), 1.1, .8, "8A6A42", "wood", "twig", 6)
    wrap(w, 14, 40, "7A5A34", 9)
    spr(w, 0, 160, "star", "FFF2A0", 2.4, 230); about(w, 150, 13, 6, "spark", "FFF2A0", 3, .9)
    return w, 170


def oak():                                                                # a hedge branch: crooked, a fat burl on top, a river stone tied in the fork
    w = N(322); B = "7A5230"
    w.limb([(0, 2), (3, 34), (-2.5, 68), (2.5, 100), (-1, 130), (1, 150)], [4.4, 4.8, 4.2, 5.2, 5.6, 7], B, "bark")
    w.ball((2, 158, 0), 11, "8A5E38", "bark", "burl")
    for P in (((3, 160, 0), (15, 171, 1), (16, 186, 2), (9, 194, 1)), ((-3, 160, 0), (-15, 168, -1), (-18, 182, -1), (-13, 192, 0))): w.path([V3(*p) for p in P], 4.6, 1.4, B, "bark", "fork")
    w.ball((0, 180, 0), 6.5, "9AB8A0", "steel", "stone", 90)
    for y in (174, 186): w.path([V3(x, y + d, 0) for x, d in ((-14, -3), (0, 0), (14, -3))], .8, .8, "C8B080", "plain", "cord", 5)
    for x, y, s in ((14, 186, 1), (-17, 176, -1), (6, 112, 1)): curve(w, [(x, y), (x + 8 * s, y + 4), (x + 14 * s, y + 12)], 4.4, "5A8A3A", "petal", None, 1.2, 5)
    wrap(w, 46, 74, "4A6A34", 11)
    return w, 196


def wisp():                                                               # a living willow crook with a wisp's lantern swinging under the hook
    w = N(324); G = "5A6A2A"
    w.path([V3(x, y) for x, y in ((0, 0), (-2, 40), (1, 82), (-1, 120), (0, 150), (3, 172), (12, 188), (26, 191), (35, 182), (34, 170))], 4.4, 2, G, "bark", "shaft", 8)
    w.path([V3(x, y) for x, y in ((34, 170), (30, 165), (27, 169))], 2, 1, G, "bark", "curl", 6)
    w.coil(92, 150, 5.4, 2.4, 1.1, "7AB840", "bark", "vine")
    w.rod(V3(26, 189), V3(24, 170), .5, .5, "D8E0C0", "plain", "thread", 4)
    w.ball((24, 160, 0), 9, "6FF0D8", "steel", "lantern", 235)
    for y in (169.5, 151): ring_(w, y, 7, "3A4A1E", 1, "cage", 24)
    for x, y, s in ((10, 186, -1), (-2, 134, -1), (2, 70, 1), (30, 188, 1)): curve(w, [(x, y), (x + 6 * s, y - 2), (x + 11 * s, y - 10)], 3.4, "8AD050", "petal", "B8FF90", 1, 4)
    wrap(w, 34, 62, "4A5A2A", 10.5); about(w, 160, 17, 8, "dot", "9FFFE8", 4, 1.6)
    return w, 196


def cinder():                                                             # the chanter's staff: a charred pole holding an open book that burns, its pages drifting
    w = N(317); C_ = "3A2420"
    shaft(w, [(0, 3.6, 0), (2, 4.4, 0), (148, 4, 0)], C_, "bark")
    for y in (58, 96, 128): w.path([V3(x, y + d, 4.2) for x, d in ((-1.5, -7), (1, 0), (-.5, 4), (1.5, 9))], .5, .5, "FF7A28", "plain", "crack", 4, 230)
    for y in (4, 146): ring_(w, y, 5.2, "8A8A96", 1.6)
    w.rod(V3(0, 148), V3(0, 160), 4, 6.5, "6A6A78", "steel", "seat", 6)
    for s in (1, -1):
        for f in (1, -1):                                                   # both faces of the open book
            for d, k, c, up in ((1.6, 1, "5A1E18", 0), (3.2, .9, "E8D8B0", 2)):
                Q = [V3(s * 1, 160 + up, f * d), V3(s * 30 * k, 170 + up, f * d), V3(s * 31 * k, 170 + 27 * k, f * d), V3(s * 1, 184, f * d)]
                w.face_(Q if f == s else Q[::-1], 24, 30, c, "plain", (0, 0, f), "book", 0, 2)
            for y in (172, 177, 182, 187): w.rod(V3(s * 6, y - 4, f * 4), V3(s * 24, y + 1.5, f * 4), .6, .6, "8A2A18", "plain", "script", 4, 200)
    for x, y, a in ((-30, 205, .5), (24, 210, -.4), (36, 158, .9), (-36, 150, -.8)):
        u, v = V3(math.cos(a), math.sin(a)) * 5, V3(-math.sin(a), math.cos(a)) * 6.5
        w.face_([V3(x, y) - u - v, V3(x, y) + u - v, V3(x, y) + u + v, V3(x, y) - u + v], 12, 10, "C8B48A", "plain", (0, 0, 1), "page", 0, 1)
        spr(w, x, y - 8, "flame", "FF9A30", 1.2, 220)
    for x, h in ((-8, 20), (0, 30), (9, 18)): curve(w, [(x, 186), (x + 3, 186 + h * .5), (x - 1, 186 + h)], 3.6, "FF8A20", "horn", "FFC040", 2.4, 6)
    wrap(w, 30, 62, "8A2A1C", 10)
    return w, 214


def emberwake():                                                          # a brazier on a pole: a gold bowl, the ember burning in it, flames standing over it
    w = N(319); D, G = "4A2A1C", GOLDC
    shaft(w, [(0, 3.4, 0), (6, 3, 0), (140, 3.8, 0)], D)
    w.ball((0, 3, 0), 5, G, "steel", "pommel")
    for y in (50, 112, 138): ring_(w, y, 4.6, G, 1.5)
    w.coil(70, 132, 4.6, 3, .8, G, "steel", "wire")
    w.rod(V3(0, 140), V3(0, 150), 4.5, 7, G, "steel", "cup", 8); w.rod(V3(0, 150), V3(0, 166), 9, 20, G, "steel", "cup", 8, caps=False); ring_(w, 166, 20, lt(G, .3), 2.2, "rim")
    w.ball((0, 170, 0), 12, "FF7A18", "steel", "ember", 235)
    for x, h, c in ((-13, 20, "FF5A10"), (-6, 34, "FF8A20"), (2, 44, "FFB030"), (10, 30, "FF8A20"), (15, 16, "FF5A10")): curve(w, [(x, 172), (x * 1.25, 172 + h * .45), (x * .55, 172 + h)], 5, c, "horn", "FFD060", 2.6, 7)
    wrap(w, 26, 50, "8A3A20", 9.5); about(w, 184, 26, 12, "spark", "FFA030", 6, .9)
    return w, 218


def dark_master():                                                        # a gnarled black pole that ends in a dead hand: six clawed fingers round a soul crystal
    w = N(318); D, K = "2A2028", "16101A"
    w.limb([(0, 2), (-3, 40), (2.5, 74), (-2, 108), (2, 138), (0, 150)], [3.2, 4.6, 3.8, 4.8, 4.2, 6], D, "bark")
    for y, x in ((40, -3), (108, -2)): w.ball((x, y, 0), 5.6, D, "bark", "knot")
    w.ball((0, 152, 0), 8, D, "bark", "palm")
    for k in range(6):
        a = 2 * math.pi * k / 6 + .25; e = V3(math.cos(a), 0, math.sin(a)); P = [V3(0, 154) + e * r + V3(0, h) for r, h in ((5, 0), (19, 10), (21, 26), (13, 38), (5, 37))]
        for i, (p, q) in enumerate(zip(P, P[1:])):
            w.rod(p, q, 3.6 - i * .7, 3 - i * .7, K if i > 1 else D, "bark" if i < 2 else "steel", "claw", 6)
            if i < 2: w.ball(tuple(q), 3.4 - i * .6, D, "bark", "knuckle", rows=3)
    shard(w, (0, 164, 0), (0, 202, 0), 8.5, "9A40FF", True); shard(w, (0, 182, 0), (0, 160, 0), 7, "7A28D8", True)
    wrap(w, 48, 72, "3A1E4A", 10); about(w, 178, 27, 12, "skull", "B080FF", 3, .9)
    return w, 204


def apprentice():                                                         # a plain stick that crystals are growing out of
    w = N(334); B = "6A4A30"
    w.limb([(0, 2), (1.5, 52), (-1.5, 104), (0, 150)], [3.4, 3.8, 4.2, 6], B, "bark")
    for (x, y), (tx, ty), k, c in (((0, 146), (0, 204), 8, "6A50E8"), ((-3, 148), (-20, 188), 6, "4A78F0"), ((3, 150), (19, 184), 6.5, "9060E8"), ((-4, 142), (-22, 160), 4.4, "7A48D8"), ((4, 140), (20, 156), 4, "5A90FF"), ((1, 150), (9, 194), 5, "4A78F0")):
        shard(w, (x, y, 0), (tx, ty, 0), k, c, True)
    for s, y, k in ((1, 118, 3.4), (-1, 96, 2.8), (1, 72, 2.2)): shard(w, (s * 2, y, 2), (s * 13, y + 12, 4), k, "6A50E8", True, "sprout")
    for y in (138, 144): w.coil(y, y + 4, 6.4, 1.2, 1, "C8B080", "plain", "cord")
    wrap(w, 24, 52, "3A3A7A", 9.5); about(w, 178, 27, 14, "shard", "A890FF", 4, 1.2)
    return w, 208


def magi():                                                               # two violet woods twisted together, opening into a great curl that keeps a crystal afloat
    w = N(335); V, G = "5A2A9A", GOLDC
    for s, c in ((1, V), (-1, "7A3AB8")):
        w.path([V3(3.2 * s * math.cos(y / 13), y, 3.2 * s * math.sin(y / 13)) for y in range(4, 137, 6)], 2.7, 2.7, c, "wood", "strand", 6)
    w.path([V3(x, y) for x, y in ((0, 134), (-6, 154), (-22, 170), (-27, 192), (-16, 212), (6, 218), (24, 206), (28, 186), (17, 174), (7, 180), (10, 189))], 5.4, 1.6, V, "wood", "crook", 8)
    w.ball((0, 2, 0), 5.4, G, "steel", "pommel")
    for y, r in ((10, 6), (66, 6), (134, 6.8)): ring_(w, y, r, G, 2)
    shard(w, (0, 190, 0), (0, 208, 0), 7.5, "C890FF", True); shard(w, (0, 191, 0), (0, 172, 0), 7.5, "A060F0", True)
    for x, y in ((-24, 182), (22, 196)): w.gem(y, 6, "FFD060", "FFF4C0", x=x)
    wrap(w, 34, 62, "3A1A6A", 11); about(w, 190, 15, 7, "star", "E0B0FF", 4, .8)
    return w, 222


def paradox():                                                            # one twisted thorn of violet crystal, ringed like a clock that cannot agree
    w = N(336); V = "8A3AF0"
    P = [V3(x, y, z) for x, y, z in ((0, 0, 0), (2.5, 30, 1.5), (-2.5, 62, -1.5), (2.5, 94, 1.5), (-3, 126, -1.5), (1, 150, 0))]
    w.path(P, 1.2, 6.4, "4A1E8A", "steel", "thorn", 5)
    w.path([V3(1, 150), V3(9, 166, 3), V3(1, 182, 6), V3(-9, 196, 2), V3(-3, 216, -2), V3(6, 232, 0)], 6.4, .3, V, "steel", "tip", 5, 140)
    for y, x, L, k in ((44, 0, 13, 2.6), (78, -1, -15, 3), (112, 1, 17, 3.4), (144, -1, -20, 4), (172, 4, 18, 3.4)): shard(w, (x, y, 0), (x + L, y + 14, 0), k, V, True, "barb")
    for tilt, r in ((.45, 30), (-.6, 24)):
        u = V3(math.cos(tilt), math.sin(tilt)); w.ring3((0, 178, 0), tuple(u), (0, 0, 1), r, r, 1.1, GOLDC, "dial", 14)
        for k in range(8):
            t = 2 * math.pi * k / 8; p = V3(0, 178) + u * r * math.cos(t) + V3(0, 0, r * math.sin(t)); w.ball(tuple(p), 1.8, "FFE8A0", "steel", "hour", 220, rows=3)
    wrap(w, 26, 52, "2E1A50", 9)
    return w, 236


def greed():                                                              # the greed set's black sword, hilted on a pole, the watching eye in its guard
    w = N(316); K, P = "221A28", "FF5AA8"
    shaft(w, [(0, 3.2, 0), (150, 3.6, 0)], "2E2434", "steel")
    shard(w, (0, 8, 0), (0, -14, 0), 5, "3A2A40", False, "butt")
    for y in (60, 118, 136): ring_(w, y, 4.6, "6A5A78", 1.5)
    w.blade([(0, 156), (0, 186), (0, 214), (0, 240)], pts((0, 11), (.55, 9), (.8, 12), (1, 0)), pts((0, 11), (.55, 9), (.8, 12), (1, 0)), th=3.4, seg=14, pal=C(K), edge="ab", glow=P, hamon=1.4, lore=veins(P, n_=1), part="blade")
    for s in (1, -1):
        curve(w, [(0, 152), (s * 16, 150), (s * 30, 156), (s * 33, 172)], 5.4, "4A3A58", "taper", P, 5)
        w.gem(172, 5, P, "FFD0E8", x=s * 33)
    w.ball((0, 153, 0), 9.5, "4A3A58", "steel", "boss")
    two(w, 9, 153, "eye", P, 2, 235, 10)
    wrap(w, 28, 58, "4A1C28", 10); about(w, 196, 24, 26, "spark", P, 5, 1)
    return w, 244


def cats():                                                               # a carved cat's head, whiskers and all, and a tail that curls round the foot
    w = N(318 + 100); F, D, C_ = "B07838", "6A4420", "E8D0A8"
    shaft(w, [(0, 3.6, 0), (146, 4.2, 0)], "8A3A24")
    w.path([V3(x, y) for x, y in ((0, 12), (12, 6), (22, 14), (21, 28), (12, 30), (11, 22))], 3.6, 1.6, F, "bark", "tail", 8)
    for y in (58, 100, 138): ring_(w, y, 5, GOLDC, 1.5)
    ring_(w, 150, 7, "C03048", 2.4, "collar"); w.ball((0, 146, 8), 4, "FFD040", "steel", "bell", 120)
    w.ball((0, 170, 0), 19, F, "bark", "head")
    for s in (1, -1):
        base = V3(s * 11, 182, 0); tip = V3(s * 20, 204, 0)
        w.rod(base, tip, 8, .3, F, "bark", "ear", 4); w.rod(base + (0, 1, 3.6), tip + (-s * 2, -5, 2), 4.4, .2, "E89098", "plain", "ear", 4)
        for f in (1, -1):                                                   # a face on both sides, so it is a cat from anywhere
            w.ball((s * 7.6, 175, f * 16), 4.6, "8AFF50", "steel", "eye", 235); w.rod(V3(s * 7.6, 171.5, f * 20.2), V3(s * 7.6, 178.5, f * 20.2), .9, .9, "101808", "plain", "pupil", 5)
            w.ball((s * 4.4, 163, f * 17.5), 5, C_, "bark", "muzzle")
            for d in (-4, 0, 4): w.rod(V3(s * 7, 163 + d * .3, f * 21), V3(s * 29, 163 + d * 1.6, f * 17), .45, .2, "FFF8E8", "plain", "whisker", 4)
    for f in (1, -1): w.ball((0, 167, f * 21.5), 2.6, "D86070", "steel", "nose")
    for x in (-5, 0, 5): w.rod(V3(x, 186, 11), V3(x * 1.2, 190.5, 7), 1.2, .5, D, "plain", "stripe", 4)
    wrap(w, 34, 64, "6A2418", 10); about(w, 172, 30, 14, "paw", "FFD890", 4, 1)
    return w, 208


def sovereign():                                                          # the dead king's: a spine for a shaft, a crowned skull, the chain still on it
    w = N(326); B, D, P = "D8D0B8", "8A8068", "B060FF"
    shaft(w, [(0, 2.4, 0), (148, 2.4, 0)], D, "steel")
    for k, y in enumerate(range(6, 142, 10)):
        r = 3.6 + 1.4 * k / 13; w.rod(V3(0, y), V3(0, y + 6.5), r, r * .82, B, "bark", "vertebra", 8)
        for s in (1, -1): w.rod(V3(s * r * .7, y + 4), V3(s * (r + 4.5), y + 1), 1.5, .5, B, "bark", "process", 4)
    w.ball((0, 166, 0), 15, B, "bark", "skull")
    w.rod(V3(0, 154), V3(0, 147), 9, 6, B, "bark", "jaw", 6)
    for s in (1, -1):
        for f in (1, -1):
            w.ball((s * 6, 166, f * 12.6), 5, "181020", "plain", "socket"); w.ball((s * 6, 166, f * 16), 2.6, P, "steel", "glare", 240)
            for x in (1.8, 5): w.rod(V3(s * x, 155, f * 9), V3(s * x, 150.5, f * 9), 1.1, .7, "F4ECD8", "plain", "tooth", 4)
    for f in (1, -1): w.rod(V3(0, 162, f * 14.6), V3(0, 157.5, f * 14), .4, 1.8, "181020", "plain", "nose", 3)
    ring_(w, 177, 13.5, GOLDC, 2.6, "crown")
    for k in range(7):
        a = 2 * math.pi * k / 7 + math.pi / 2; w.rod(V3(13.5 * math.cos(a), 177, 13.5 * math.sin(a)), V3(17 * math.cos(a), 191, 17 * math.sin(a)), 2.6, .3, GOLDC, "steel", "point", 4)
    shard(w, (0, 196, 0), (0, 222, 0), 6, P, True); shard(w, (0, 204, 0), (0, 190, 0), 5, "7A30D0", True)
    for k in range(9):
        x, y = 16 + 5 * math.sin(k * .5), 152 - k * 6.4; w.ring3((x, y, 0), (1, 0, 0) if k % 2 else (0, 0, 1), (0, 1, 0), 2.8, 4.2, .9, "7A7A88", "chain", 6)
    w.rod(V3(10, 156), V3(16, 154), 1, 1, "7A7A88", "steel", "hook", 5)
    wrap(w, 34, 64, "3A2458", 10); about(w, 170, 28, 16, "dot", P, 5, 1.6)
    return w, 226


def storm():                                                              # a storm caught in a ring of lightning: three forked bolts round a dark cloud
    w = N(337); S_, Y = "8AA0C0", "FFE860"
    shaft(w, [(0, 3, 0), (6, 3.6, 0), (148, 3.6, 0)], "3A4A6A", "steel")
    shard(w, (0, 6, 0), (0, -18, 0), 4.6, S_, False, "butt")
    for y in (58, 110, 146): ring_(w, y, 4.8, S_, 1.6)
    w.path([V3(x, y, 4.2) for x, y in ((0, 70), (2.5, 84), (-2.5, 90), (2, 108))], .7, .7, Y, "plain", "vein", 4, 230)
    for c, r, x, y in (("4A5A7A", 13, 0, 172), ("5A6A8A", 9.5, -13, 167), ("5A6A8A", 9.5, 13, 168), ("6A7A9A", 8, 5, 183), ("3A4A68", 8, -7, 181)): w.ball((x, y, 0), r, c, "bark", "cloud")
    for P, k in ((((0, 150), (-22, 164), (-14, 170), (-34, 192), (-24, 194), (-33, 216)), 3.6), (((0, 150), (23, 161), (15, 168), (35, 188), (26, 191), (32, 212)), 3.6), (((2, 190), (-7, 206), (5, 208), (-3, 238)), 4.6)):
        w.path([V3(x, y) for x, y in P], k, .4, Y, "steel", "bolt", 4, 235)
    w.gem(172, 9, "BFE8FF", "FFFFFF", x=0)
    wrap(w, 26, 54, "24344E", 10); about(w, 180, 40, 20, "bolt", "FFF4A0", 4, 1.2)
    return w, 240


R = dict(apprentice_birch_wand=birch, hedge_wizards_oak_staff=oak, wisp_staff=wisp, cantors_cinderstaff=cinder, emberwake_staff=emberwake, dark_master_staff=dark_master, staff_of_the_apprentice=apprentice,
         staff_of_the_magi=magi, paradox=paradox, black_sword_greed_staff=greed, catstaff=cats, nameless_sceptre=sovereign, stormcaller_staff=storm)

if __name__ == "__main__":
    import json, all_run
    from PIL import Image, ImageDraw, ImageFont
    out, dst = sys.argv[1:3]; os.makedirs(out, exist_ok=True)
    lang = json.load(open(os.path.join(V.A, "lang/en_us.json")))
    W_, H = 240, 620; font = ImageFont.load_default(19); cols = 5; sheet = Image.new("RGB", (cols * (2 * W_ + 12), 3 * (H + 36)), (60, 64, 80)); d = ImageDraw.Draw(sheet)

    def draw_(m, skin):
        ly, P = m["quads"][0], m["quads"][1]; q = P[ly != 2]
        return A.side(m, skin, .7, H, W_, max(np.ptp(q[..., 1]), np.ptp(q[..., 0]) * H / W_) * m["place"][3] * .7 * 1.06, bg=(.2, .22, .29)).rotate(90, expand=True).convert("RGB")

    most = 0
    for n, (i, f) in enumerate(R.items()):
        all_run.RS[i] = f
        m, q = all_run.build(i, out); most = max(most, q); x, y = n % cols * (2 * W_ + 12), n // cols * (H + 36)
        for k, (mesh, skin) in enumerate(((V.load(all_run.mesh_of(i)[0]), all_run.mesh_of(i)[1]), (m, os.path.join(out, i)))): sheet.paste(draw_(mesh, skin), (x + k * W_, y))
        d.text((x + 8, y + H + 6), lang.get("item.anime_multiverse." + i, i), fill="white", font=font); d.text((x + 8, y + 6), "NOW", fill=(200, 200, 200), font=font); d.text((x + W_ + 8, y + 6), "NEW", fill=(255, 214, 110), font=font)
    sheet.save(dst, quality=90); print(len(R), "staffs, most quads", most)
