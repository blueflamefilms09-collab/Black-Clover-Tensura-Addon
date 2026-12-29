"""The staffs that shared one build, or showed a flat picture for a head, each with a shape of its own (PREVIEW). y 0..L, butt to tip.
python -B staffs.py <model dir> <sheet.jpg>     NOW next to NEW, named"""
import math, os, sys
from arms import *
from all_magic import two, st, CAT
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


def old_prongs(w, pts, k, c, glow, **kw):
    for s in (1, -1): curve(w, [(s * x, y) for x, y in pts], k, c, "taper", glow, 4, 12, **kw)


def cinder():                                                             # middle ground: the old black claws and floating orb, the open book under it, the old loose pages
    w = N(317); C_ = "3A2420"
    shaft(w, [(0, 3.6, 0), (2, 4.4, 0), (148, 4, 0)], C_, "bark")
    for y in (58, 96, 128): w.path([V3(x, y + d, 4.2) for x, d in ((-1.5, -7), (1, 0), (-.5, 4), (1.5, 9))], .5, .5, "FF7A28", "plain", "crack", 4, 230)
    for y in (4, 146): ring_(w, y, 5.2, "8A8A96", 1.6)
    w.rod(V3(0, 148), V3(0, 160), 4, 6.5, "6A6A78", "steel", "seat", 6)
    for s in (1, -1):
        for f in (1, -1):
            for d, k, c, up in ((1.6, 1, "5A1E18", 0), (3.2, .9, "E8D8B0", 1.5)):
                Q = [V3(s, 160 + up, f * d), V3(s * 24 * k, 167 + up, f * d), V3(s * 25 * k, 167 + 19 * k, f * d), V3(s, 179, f * d)]
                w.face_(Q if f == s else Q[::-1], 18, 24, c, "plain", (0, 0, f), "book", 0, 2)
            for y in (169, 173, 177): w.rod(V3(s * 5, y - 3, f * 4), V3(s * 19, y + 1, f * 4), .55, .55, "8A2A18", "plain", "script", 4, 200)
    old_prongs(w, ((3, 150), (31, 165), (33, 198), (9, 224)), 4.6, "3A2A28", "FF8A30", lore=spots("FF7A20", .06))
    orb(w, 201, 10.5, "FFC030")
    with turning(w, speed=.8, at=(0, 190, 0)):
        for x, y, a in ((-43, 204, .5), (42, 214, -.4), (46, 172, .9), (-44, 165, -.8)):
            u, v = V3(math.cos(a), math.sin(a)) * 5, V3(-math.sin(a), math.cos(a)) * 6.5
            for f in (1, -1):
                Q = [V3(x, y, f * .4) - u - v, V3(x, y, f * .4) + u - v, V3(x, y, f * .4) + u + v, V3(x, y, f * .4) - u + v]
                w.face_(Q if f > 0 else Q[::-1], 12, 10, "C8B48A", "plain", (0, 0, f), "page", 0, 1)
    about(w, 196, 30, 26, "flame", "FF9A30", 5, 1)
    wrap(w, 30, 62, "8A2A1C", 10)
    return w, 224


def emberwake():                                                          # middle ground: the new fire bowl, the old gold claws and floating orange orb over it, the old red ribbon
    w = N(319); D, G = "4A2A1C", GOLDC
    shaft(w, [(0, 3.4, 0), (6, 3, 0), (140, 3.8, 0)], D)
    w.ball((0, 3, 0), 5, G, "steel", "pommel")
    for y in (50, 112, 138): ring_(w, y, 4.6, G, 1.5)
    w.coil(70, 132, 4.6, 3, .8, G, "steel", "wire")
    w.rod(V3(0, 140), V3(0, 148), 4.5, 6.5, G, "steel", "cup", 8); w.rod(V3(0, 148), V3(0, 160), 8, 16, G, "steel", "cup", 8, caps=False); ring_(w, 160, 16, lt(G, .3), 1.8, "rim")
    w.ball((0, 160, 0), 9, "FF7A18", "steel", "ember", 235, rows=3)
    old_prongs(w, ((14, 160), (24, 176), (21, 196), (6, 209)), 3.2, G, None)
    orb(w, 184, 11.5, "F07018")
    for x, h in ((-10, 15), (-4, 9), (5, 11), (11, 16)): curve(w, [(x, 160), (x * 1.3, 160 + h * .6), (x * .8, 160 + h)], 4, "FF8A20", "horn", "FFD060", 2.2, 6)
    curve(w, [(0, 196), (3, 207), (-1, 218)], 4.4, "FF8A20", "horn", "FFD060", 2, 6)
    curve(w, [(3, 128), (16, 122), (22, 108), (16, 98)], 2.8, "B02028", "petal", None, .8, 8)
    wrap(w, 26, 50, "8A3A20", 9.5); about(w, 184, 33, 16, "spark", "FFA030", 6, .9)
    return w, 220


def skull3d(w, x, y, r, z=0, part="wisp"):                                # a little skull, the same face on both sides
    w.ball((x, y, z), r, "D8D0BC", "bark", part, rows=3); w.rod(V3(x, y - r * .7, z), V3(x, y - r * 1.35, z), r * .62, r * .45, "D8D0BC", "bark", part, 6)
    for f in (1, -1):
        for s in (1, -1): w.ball((x + s * r * .4, y - r * .05, z + f * r * .86), r * .28, "B050FF", "steel", part, 235, rows=2)


def dark_master():                                                        # the new cane, the old violet crystal floating in the hand, the old shards and skulls circling
    w = N(318); D, K = "2A2028", "16101A"
    w.limb([(0, 2), (-3, 40), (2.5, 74), (-2, 108), (2, 138), (0, 150)], [3.2, 4.6, 3.8, 4.8, 4.2, 6], D, "bark")
    for y, x in ((40, -3), (108, -2)): w.ball((x, y, 0), 5.6, D, "bark", "knot", rows=3)
    w.ball((0, 152, 0), 8, D, "bark", "palm", rows=3)
    for k in range(6):
        a = 2 * math.pi * k / 6 + .25; e = V3(math.cos(a), 0, math.sin(a)); P = [V3(0, 154) + e * r + V3(0, h) for r, h in ((5, 0), (17, 8), (20, 22), (16, 34))]
        for i, (p, q) in enumerate(zip(P, P[1:])): w.rod(p, q, 3.4 - i * .9, 2.7 - i * .9, K if i else D, "steel" if i else "bark", "claw", 6, caps=i == 2)
    blade(w, 164, 210, 8.5, "8A2AE0", "diamond", glow="E0A0FF", aura="5A10B0", th=5)
    with turning(w, speed=1.6, at=(0, 186, 0)):
        for q, y in ((-32, 162), (32, 168), (-28, 196), (29, 200)): blade(w, y, y + 13, 2.4, "C060FF", "spindle", x=q, glow="E0A0FF", seg=4)
    with turning(w, speed=-1.1, at=(0, 186, 0)):
        for x, y, z in ((30, 188, 8), (-24, 180, 20), (-8, 214, -24)): skull3d(w, x, y, 5.4, z)
    wrap(w, 48, 72, "3A1E4A", 10)
    return w, 218


def apprentice():                                                         # the new one, tidied: a straighter stick, wooden fingers gripping the crystals, clean cords, a stone in the foot
    w = N(334); B = "6A4A30"
    w.limb([(0, 6), (1, 52), (-1, 104), (0, 148)], [3.4, 3.8, 4.2, 5.4], B, "bark")
    w.ball((0, 4, 0), 4.6, "6A50E8", "steel", "stone", 170, rows=3); ring_(w, 8, 4.4, "C8B080", 1.2)
    for (x, y), (tx, ty), k, c in (((0, 150), (0, 214), 8.5, "7A68F8"), ((-4, 152), (-19, 193), 5.6, "4A78F0"), ((4, 153), (18, 189), 5.8, "9060E8"), ((-2, 150), (-8, 196), 4.6, "9A70F0"), ((3, 150), (9, 200), 4.4, "5A90FF")):
        shard(w, (x, y, 0), (tx, ty, 0), k, c, True)
    for k in range(5):
        a = 2 * math.pi * k / 5 + .9; e = V3(math.cos(a), 0, math.sin(a)); w.path([V3(0, y) + e * r for r, y in ((3, 140), (9, 150), (10.5, 160), (7.5, 169))], 2.7, .8, B, "bark", "root", 5)
    for y in (134, 138, 142): ring_(w, y, 5.8, "C8B080", 1.1, "cord")
    wrap(w, 24, 54, "3A3A7A", 9.5)
    with turning(w, speed=1, at=(0, 176, 0)):
        for x, y, z in ((-26, 172, 6), (27, 182, -6), (4, 160, 26)): shard(w, (x, y, z), (x, y + 13, z), 2.8, "8A78F8", True, "mote")
    return w, 214


def twist(w, y0, y1, r, k, c, turns=1.5, strands=2):                      # rope-like strands round the shaft
    for s in range(strands):
        o = 2 * math.pi * s / strands
        w.path([V3(r * math.cos(o + turns * 2 * math.pi * t / 30), y0 + (y1 - y0) * t / 30, r * math.sin(o + turns * 2 * math.pi * t / 30)) for t in range(31)], k, k, c, "wood", "twist", 6)


def slab(w, q, th, c, part="wing"):                                       # a flat four-cornered piece of wood; corners counter-clockwise seen from the front
    f = [V3(x, y, th) for x, y in q]; b = [V3(x, y, -th) for x, y in q]
    w.face_(f, 8, 16, c, "wood", (0, 0, 1), part, 0, 3); w.face_([b[1], b[0], b[3], b[2]], 8, 16, c, "wood", (0, 0, -1), part, 0, 3)
    for i in range(4):
        j = (i + 1) % 4; d = f[j] - f[i]; w.face_([b[i], b[j], f[j], f[i]], 2, 8, dk(c, .75), "wood", np.array((d[1], -d[0], 0)) / (np.linalg.norm(d) or 1), part, 0, 3)


def magi_a():                                                             # Aladdin's staff, the owner's first picture: orange-brown wood twisted like rope under a forked knot
    w = N(335); G, D = "B8622C", "6A2E14"
    w.limb([(0, 2), (0, 60), (0, 112), (0, 158)], [2.8, 3.6, 4.1, 4.6], G, "wood"); w.ball((0, 3, 0), 3.4, D, "wood", "foot", rows=3)
    twist(w, 112, 160, 3.4, 2.9, G, 1.4)
    for o in (.4, 2.5, 4.4): w.path([V3((3.1 + y / 120) * math.cos(o + y / 90), y, (3.1 + y / 120) * math.sin(o + y / 90)) for y in range(12, 113, 20)], .55, .55, D, "plain", "grain", 4)
    # the head, cut as one flat piece along the picture's outline (x is mirrored: the preview looks from the other side)
    def cut(q, th, c=G): slab(w, [(-x, y) for x, y in (q[1], q[0], q[3], q[2])], th, c, "knot")
    cut(((-5, 155), (5, 155), (10, 170), (-9, 170)), 4.6)
    cut(((-20, 158), (-5, 157), (-9, 170), (-24, 172)), 3.8); cut(((-27, 163), (-20, 158), (-24, 172), (-27, 168)), 2.6)        # the blunt foot, out to the left
    cut(((-9, 170), (11, 170), (11, 184), (-12, 184)), 5.4)
    cut(((-12, 184), (0, 184), (-4, 202), (-14, 196)), 4.6); cut(((0, 184), (11, 184), (6, 195), (-4, 202)), 4.6)
    low, up = ((11, 172), (15, 181), (27, 195), (38, 208)), ((0, 184), (7, 193), (21, 205), (33, 215))                       # the long point, up and right
    for k, th in enumerate((4.4, 3.4, 2.2)): cut((low[k], low[k + 1], up[k + 1], up[k]), th)
    for z in (1, -1):
        for P, d in ((((-1, 160), (-4, 176), (-8, 194)), 6), (((2, 164), (5, 178), (2, 190)), 5.8), (((8, 178), (18, 192), (32, 208)), 4.6), (((-4, 165), (-14, 163), (-23, 165)), 4.4)):
            w.path([V3(-x, y, z * d) for x, y in P], .9, .5, D, "plain", "grain", 4)
    w.hold(40, 70)
    return w, 214


def wing(w, side, th, c, edge):                                           # one carved wing: a curved top edge, three scallops underneath
    notch = ((4, 194.4), (10.5, 197), (17, 201.6), (26, 210.6)); xs, bot = [], []
    for (x0, y0), (x1, y1) in zip(notch, notch[1:]):
        for t in (0, .2, .4, .6, .8): xs.append(x0 + (x1 - x0) * t); bot.append(y0 + (y1 - y0) * t - 2.1 * math.sin(math.pi * t) ** .8)
    xs.append(26); bot.append(210.6)
    top = [max(b + .4, 206.4 + 4.2 * ((x - 4) / 22) + 1.3 * math.sin(math.pi * (x - 4) / 22)) for x, b in zip(xs, bot)]
    P = lambda i, y, z: V3(side * xs[i], y, z)
    for i in range(len(xs) - 1):
        j = i + 1
        for z in (th, -th):
            q = [P(i, bot[i], z), P(j, bot[j], z), P(j, top[j], z), P(i, top[i], z)]
            w.face_(q if side * z > 0 else q[::-1], 8, 4, c, "wood", (0, 0, 1 if z > 0 else -1), "wing", 0, 3)
        for line, out in ((bot, -1), (top, 1)):
            q = [P(i, line[i], -th), P(j, line[j], -th), P(j, line[j], th), P(i, line[i], th)]
            w.face_(q if side * out < 0 else q[::-1], 2, 4, dk(c, .75), "wood", (0, out, 0), "wing", 0, 3)
    for line in (top, bot):
        for z in (th, -th): w.path([P(i, line[i], z) for i in range(len(xs))], .55, .55, edge, "plain", "rim", 4)
    for z in (th + .2, -th - .2):                                          # the feather lines
        for pts_ in (((5, 202), (10, 202.4), (15, 204.4), (19, 207.4)), ((5, 198.4), (8, 198.8), (11.5, 200.6))): w.path([V3(side * x, y, z) for x, y in pts_], .5, .35, "6A2E14", "plain", "feather", 4)


def magi_a2():                                                            # the owner's pick: the second picture's winged head, in the first picture's orange-brown wood
    w = N(335); G, D, L_ = "B8622C", "6A2E14", "D8843C"
    w.limb([(0, 2), (0, 60), (0, 120), (0, 172)], [2.6, 3, 3.4, 3.7], G, "wood"); w.ball((0, 3, 0), 3.2, D, "wood", "foot", rows=3)
    for o in (.4, 2.5, 4.4): w.path([V3((2.4 + y / 150) * math.cos(o + y / 90), y, (2.4 + y / 150) * math.sin(o + y / 90)) for y in range(12, 169, 26)], .5, .5, D, "plain", "grain", 4)
    def rope(k, j):                                                       # one solid twisted column: two fat ridges winding up, dark in the grooves
        y = 170 + 22 * j / 16; a = 2 * math.pi * k / 16; r = 4.4 + 1.4 * math.cos(2 * a - 2 * math.pi * 1.25 * j / 16 * 2) * min(1, j / 2, (16 - j) / 2)
        return V3(r * math.cos(a), y, r * math.sin(a))
    for j in range(16):
        for k in range(16):
            q = [rope(k + 1, j), rope(k, j), rope(k, j + 1), rope(k + 1, j + 1)]; m = 2 * math.pi * (k + .5) / 16
            w.face_(q, 2, 3, dk(G, .8) if math.cos(2 * m - 5 * math.pi * (j + .5) / 16) < -.6 else G, "plain", V3(math.cos(m), 0, math.sin(m)), "twist", 0, 1)
    w.limb([(0, 189), (0, 193), (0, 198), (0, 204), (0, 208), (0, 210.8), (0, 212.6)], [4.4, 5.2, 6.2, 6.7, 6.2, 4.6, 2.2], G, "wood", "head")
    for side in (1, -1): wing(w, side, 2.4, G, L_)
    for f in (1, -1):
        w.path([V3(x, y, f * z) for x, y, z in ((-4.6, 207.6, 5.4), (-3.4, 205, 6.3), (-1.8, 203.4, 6.9), (0, 201.6, 6.9), (1.8, 203.4, 6.9), (3.4, 205, 6.3), (4.6, 207.6, 5.4))], .75, .75, "F4A640", "plain", "mark", 5, 130)      # a faint golden inlay (every weapon of this set has a soft glow)
    about(w, 197, 33, 22, "spark", "FFE07A", 6, .8)                          # a few golden rukh lights round the head, the light Aladdin's magic calls
    w.hold(40, 70)
    return w, 216


def magi_b():                                                             # the headmaster's staff Aladdin is later given: a flat spiral head with a thorn vine
    w = N(335); B, V_ = "7A5634", "4A6A2A"
    w.limb([(0, 4), (0, 80), (0, 128), (0, 162)], [2.8, 3.2, 3.6, 4], B, "wood")
    w.ball((0, 3, 0), 4, "C8A050", "steel", "foot", rows=3)
    for y, r in ((10, 4.2), (96, 4.4), (104, 4.4), (150, 5)): ring_(w, y, r, "C8A050", 1.5)
    n = 46; P = []
    for k in range(n + 1):
        t = k / n; a = -math.pi / 2 + t * 2 * math.pi * 2.25; r = 20 * (1 - .82 * t); P.append(V3(r * math.cos(a), 182 + r * math.sin(a)))
    w.path(P, 4, 2.2, B, "wood", "spiral", 6); w.ball(tuple(P[-1]), 3.4, "C8A050", "steel", "heart", 90, rows=3)
    vine = [V3(5.6 * math.cos(k * .8), 118 + k * 2.4, 5.6 * math.sin(k * .8)) for k in range(19)] + [V3(x, y, 3) for x, y in ((9, 164), (22, 172), (26, 188), (19, 204), (23, 216), (31, 220))]
    w.path(vine, 1.3, .5, V_, "bark", "vine", 5)
    for i in range(2, len(vine) - 1, 3):
        p = vine[i]; o = V3(p[0], 0, p[2]); o = o / (np.linalg.norm(o) or 1); w.rod(p, p + o * 4.5 + V3(0, 2), 1, .1, "D8C8A0", "plain", "thorn", 4)
    wrap(w, 40, 68, "5A3A22", 8)
    return w, 224


def paradox():                                                            # more of a staff: a straight violet shaft with a twisted ridge and gold collars; the thorn and clock dials stay on top
    w = N(336); V = "8A3AF0"
    shaft(w, [(0, 3, 0), (60, 3.6, 0), (150, 4.4, 0)], "3A1A70", "steel", 6)
    for o in (0, math.pi): w.path([V3((4.2 + y / 150) * math.cos(y / 11 + o), y, (4.2 + y / 150) * math.sin(y / 11 + o)) for y in range(66, 143, 5)], 1.1, 1.1, V, "steel", "ridge", 4, 110)
    shard(w, (0, 8, 0), (0, -16, 0), 4.6, V, True, "butt")
    for y in (10, 60, 146): ring_(w, y, 5.4, GOLDC, 1.8)
    w.rod(V3(0, 150), V3(0, 160), 4.4, 7, GOLDC, "steel", "seat", 6)
    w.path([V3(x, y, z) for x, y, z in ((0, 160, 0), (8, 174, 3), (0, 188, 5), (-8, 201, 1), (-2, 219, -2), (5, 236, 0))], 6, .3, V, "steel", "tip", 5, 140)
    for tilt, r in ((.45, 29), (-.6, 23)):
        u = V3(math.cos(tilt), math.sin(tilt))
        with turning(w, speed=1.2 if tilt > 0 else -.8, at=(0, 186, 0)):
            w.ring3((0, 186, 0), tuple(u), (0, 0, 1), r, r, 1.1, GOLDC, "dial", 14)
            for k in range(6):
                t = 2 * math.pi * k / 6; p = V3(0, 186) + u * r * math.cos(t) + V3(0, 0, r * math.sin(t)); w.ball(tuple(p), 1.8, "FFE8A0", "steel", "hour", 220, rows=2)
    for s in (1, -1): shard(w, (s * 4, 156, 0), (s * 14, 172, 0), 3, V, True, "barb")
    wrap(w, 24, 52, "2E1A50", 9)
    return w, 238


def greed_head(w):                                                        # another take on the old one: the black horns curl into a jaw round one greedy eye, with black splinters circling
    P = "FF5AA8"; w.__class__ = N
    for s in (1, -1):
        curve(w, [(s * 2, 150), (s * 22, 160), (s * 28, 184), (s * 17, 204), (s * 4, 207)], 5, "2A2030", "horn", P, 3.4, 14)
        curve(w, [(s * 2, 152), (s * 12, 160), (s * 17, 172), (s * 14, 182)], 3, "3A2A40", "horn", P, 2.4, 9)
    w.ball((0, 184, 0), 12, "F4E0EC", "steel", "eye", 110)
    for f in (1, -1):
        w.ball((0, 184, f * 9), 6.6, P, "steel", "iris", 235, rows=4); w.rod(V3(0, 179, f * 15.8), V3(0, 189, f * 15.8), 1.5, 1.5, "200812", "plain", "pupil", 6)
    two(w, 0, 150, "eye", P, 1.2, 200, 5.4)
    with turning(w, speed=1.3, at=(0, 184, 0)):
        for x, y in ((-37, 170), (37, 178), (-33, 204), (34, 208)): blade(w, y, y + 14, 2.6, "2A2030", "spindle", x=x, glow=P, seg=4)
    about(w, 184, 30, 24, "spark", P, 4, 1)


def cat_head(w):                                                          # the old catstaff, without the tail
    vox(w, CAT, {"b": "A8855A", "g": "8FFF60", "p": "E88A9A", "w": "F0E0C8"}, 158, 5, 20, glow="g"); w.gem(152, 6, "FFD040", "FFF4C0", x=0.1); coil(w, 96, 148, 6, "A8855A", 2, 1, 1.8)
    vox(w, [".b.b.", "bbbbb", ".bbb."], {"b": "A8855A"}, -6, 4, 12); about(w, 172, 32, 24, "paw", "FFD8A0", 4, 1.1)


def sovereign_head(w):                                                    # the old bone staff, chain and horns; the new 3D skull and crown on it
    B, P = "D8D0B8", "B060FF"; w.__class__ = N                        # the old staff is built plain; the round shapes need the bigger builder
    w.ball((0, 168, 0), 15, B, "bark", "skull"); w.rod(V3(0, 156), V3(0, 149), 9, 6, B, "bark", "jaw", 6)
    for s in (1, -1):
        for f in (1, -1):
            w.ball((s * 6, 168, f * 12.6), 5, "181020", "plain", "socket", rows=3); w.ball((s * 6, 168, f * 16), 2.6, P, "steel", "glare", 240, rows=3)
            for x in (1.8, 5): w.rod(V3(s * x, 157, f * 9), V3(s * x, 152.5, f * 9), 1.1, .7, "F4ECD8", "plain", "tooth", 4)
        curve(w, [(s * 15, 162), (s * 32, 168), (s * 32, 192)], 4.6, "C8BC98", "horn", None, 3, 9)
    for f in (1, -1): w.rod(V3(0, 164, f * 14.6), V3(0, 159.5, f * 14), .4, 1.8, "181020", "plain", "nose", 3)
    ring_(w, 179, 13.5, GOLDC, 2.6, "crown")
    for k in range(7):
        a = 2 * math.pi * k / 7 + math.pi / 2; w.rod(V3(13.5 * math.cos(a), 179, 13.5 * math.sin(a)), V3(17 * math.cos(a), 193, 17 * math.sin(a)), 2.6, .3, GOLDC, "steel", "point", 4)
    shard(w, (0, 198, 0), (0, 220, 0), 5.4, P, True); shard(w, (0, 204, 0), (0, 193, 0), 4.6, "7A30D0", True)
    chain(w, [(5, 144), (18, 132), (14, 112)], "8A8498", 5); about(w, 176, 40, 30, "flame", "D080FF", 6, 1.2)


def storm():                                                              # after the D&D staff of thunder and lightning: twisted storm-metal, jagged lightning branches round a charged orb
    w = N(337); M_, A_ = "C4D0E6", "5FD4FF"
    shaft(w, [(0, 2.6, 0), (90, 3, 0), (150, 3.8, 0)], "3A4258", "steel", 6)
    for o in (0, math.pi): w.path([V3((3.6 + y / 90) * math.cos(y / 9 + o), y, (3.6 + y / 90) * math.sin(y / 9 + o)) for y in range(62, 151, 4)], 1.3, 1.3, M_, "steel", "twist", 4)
    shard(w, (0, 6, 0), (0, -18, 0), 4, M_, False, "butt")
    for y in (8, 58, 150): ring_(w, y, 4.8, M_, 1.8)
    for k in range(4):
        a = math.pi / 2 * k + .35; e = V3(math.cos(a), 0, math.sin(a)); Q = lambda r, y: V3(0, y) + e * r
        w.path([Q(r, y) for r, y in ((3, 150), (17, 164), (13, 172), (23, 186), (17, 192), (21, 214 if k % 2 else 204))], 4.6, 1, M_, "steel", "branch", 5)
        w.path([Q(r, y) for r, y in ((23, 186), (31, 192), (29, 198), (35, 204))], 2.4, .5, M_, "steel", "twig", 4)
        w.path([Q(r, y) for r, y in ((19, 194), (11, 196), (15, 191), (8, 188))], 1.3, 1, A_, "plain", "arc", 4, 245)
    orb(w, 184, 12, "2A90FF", hi="E8FBFF")
    w.path([V3(x, y) for x, y in ((0, 194), (-3, 204), (3, 210), (-1, 222), (1, 232))], 2.4, .4, A_, "plain", "arc", 4, 245)
    wrap(w, 26, 54, "24345E", 9); about(w, 190, 36, 24, "bolt", A_, 5, 1)
    return w, 236


R = dict(apprentice_birch_wand=birch, hedge_wizards_oak_staff=oak, wisp_staff=wisp, cantors_cinderstaff=cinder, emberwake_staff=emberwake, dark_master_staff=dark_master, staff_of_the_apprentice=apprentice,
         staff_of_the_magi=magi_a2, paradox=paradox, black_sword_greed_staff=st(316, "221A28", "3A2A40", "6A2438", greed_head), catstaff=st(318, "A02A28", "D9A93F", "6A1A1A", cat_head, bands=(.55, .9)),
         nameless_sceptre=st(325, "C8BC98", "8A7444", "4A2A5A", sovereign_head), stormcaller_staff=storm)

if __name__ == "__main__":
    import json, all_run
    from PIL import Image, ImageDraw, ImageFont
    out, dst = sys.argv[1:3]; os.makedirs(out, exist_ok=True)
    lang = json.load(open(os.path.join(V.A, "lang/en_us.json")))
    W_, H = 240, 620; font = ImageFont.load_default(19); cols = 4
    jobs = [(i, lang.get("item.anime_multiverse." + i, i), R[i]) for i in ("cantors_cinderstaff", "emberwake_staff", "dark_master_staff", "staff_of_the_apprentice", "staff_of_the_magi")]
    jobs[-1] = ("staff_of_the_magi", "Magi: Aladdin's staff", magi_a2)
    jobs += [("staff_of_the_magi", "Magi B: headmaster's staff", magi_b)] + [(i, lang.get("item.anime_multiverse." + i, i), R[i]) for i in ("paradox", "black_sword_greed_staff", "catstaff", "nameless_sceptre", "stormcaller_staff")]
    sheet = Image.new("RGB", (cols * (2 * W_ + 12), (len(jobs) + cols - 1) // cols * (H + 36)), (60, 64, 80)); d = ImageDraw.Draw(sheet)

    def draw_(m, skin):
        ly, P = m["quads"][0], m["quads"][1]; q = P[ly != 2]
        return A.side(m, skin, .7, H, W_, max(np.ptp(q[..., 1]), np.ptp(q[..., 0]) * H / W_) * m["place"][3] * .7 * 1.06, bg=(.2, .22, .29)).rotate(90, expand=True).convert("RGB")

    for n, (i, name, f) in enumerate(jobs):
        all_run.RS[i] = f; o = out + ("_b" if f is magi_b else ""); os.makedirs(o, exist_ok=True)
        m, q = all_run.build(i, o); x, y = n % cols * (2 * W_ + 12), n // cols * (H + 36); print(i, q, "OVER" if q > 1500 else "")
        for k, (mesh, skin) in enumerate(((V.load(all_run.mesh_of(i)[0]), all_run.mesh_of(i)[1]), (m, os.path.join(o, i)))): sheet.paste(draw_(mesh, skin), (x + k * W_, y))
        d.text((x + 8, y + H + 6), name, fill="white", font=font); d.text((x + 8, y + 6), "NOW", fill=(200, 200, 200), font=font); d.text((x + W_ + 8, y + 6), "NEW", fill=(255, 214, 110), font=font)
    sheet.save(dst, quality=90)
