"""Numbers 196 to 198, 200 to 207 and 211 to 214 (owner, 2026-12-28: "start on the next weapons while we wait"): a PREVIEW until the owner's yes.
Every one has its own blade, shaft and end piece and keeps what its original was known by. The cutting side is -x.
Look: python -B maces.py <model dir> <sheet.png> --poles3 [--hand]"""
from poles2 import *


class H(S):
    def web(self, A, B, th, c, lip, part="blade", glow=0, f=.74, kind="sheet", z=0.0, back=None, thin=.25):
        """A curved blade between its back A and its edge B (equal lists of points), thinning to a light lip along B."""
        A, B = [np.array((*p, z), float) for p in A], [np.array((*p, z), float) for p in B]; O = lambda o, t: np.array((0, 0, o * t / 2))
        for a0, a1, b0, b1 in zip(A, A[1:], B, B[1:]):
            m0, m1 = a0 + (b0 - a0) * f, a1 + (b1 - a1) * f; h = max(1, int(round(np.linalg.norm(a1 - a0) + np.linalg.norm(b1 - b0)) / 2)); w = max(1, int(round((np.linalg.norm(b0 - a0) + np.linalg.norm(b1 - a1)) / 2)))
            for o in (1, -1):
                self.face_([a0 + O(o, th), m0 + O(o, th), m1 + O(o, th), a1 + O(o, th)], h, max(1, int(w * f)), c, kind, (0, 0, o), part, 0, 0)
                self.face_([m0 + O(o, th), b0 + O(o, thin), b1 + O(o, thin), m1 + O(o, th)], h, max(1, int(w * (1 - f))), lip, "plain", (0, 0, o), part, glow, 0)
            for p, q, t, s, k in ((a0, a1, th, 1, back or lt(c, .3)), (b0, b1, thin, -1, lip)): self.face_([p - O(1, t), p + O(1, t), q + O(1, t), q - O(1, t)], h, max(1, int(round(t))), k, "plain", (p - (m0 if s > 0 else p * 2 - m0)), part, 0, 0)
        for p, q in ((A[0], B[0]), (A[-1], B[-1])):
            if np.linalg.norm(p - q) > 1.5: self.face_([p - O(1, th), p + O(1, th), q + O(1, thin), q - O(1, thin)], max(1, int(round(th))), 4, lip, "plain", p - (A[1] if p is A[0] else A[-2]), part, 0, 0)

    def quill(self, o, ang, l, wd, c, tip, th=1.1, z=0.0, part="feather", glow=0):
        """A broad flat feather from o, ang degrees from straight up (minus = to the cutting side)."""
        t = math.radians(ang); d, q = np.array((math.sin(t), math.cos(t), 0)), np.array((math.cos(t), -math.sin(t), 0)); o = np.array((*o, z), float)
        self.plate([(0, wd * .45, 0, 0), (l * .4, wd, 0, .3), (l * .8, wd * .85, 0, .3), (l, wd * .15, 0, 0)], th, c, "plain", part, glow, lambda v: o + d * v[1] + q * v[0] + Z_ * v[2], 2, tip)

    def skull(self, x, y, s, c, eye, z=0.0, glow=220):
        """A round cranium, two dark sockets with a spark in each, a nose and a narrow jaw with teeth."""
        self.rod((x, y + s * .1, z - s * .85), (x, y + s * .1, z + s * .85), s * 1.12, s * 1.12, c, "stone", "skull", 8); self.beam("skull", (x - s * .55, y - s * 1.15), (x + s * .55, y - s * 1.15), s * .6, s * 1.3, dk(c, .18), "stone", z - s * .65)
        for o in (1, -1):
            def flat(u, v, ru, rv, col, g, e, part="eye"):
                cx, cy, zz = x + u * s, y + v * s, z + o * (s * .86 + e); self.face_([(cx - ru * s, cy, zz), (cx, cy - rv * s, zz), (cx + ru * s, cy, zz), (cx, cy + rv * s, zz)], 2, 2, col, "plain", (0, 0, o), part, g, 0)
            for u in (-.46, .46): flat(u, .02, .42, .4, "160A18", 0, .06); flat(u, 0, .16, .16, eye, glow, .12)
            flat(0, -.52, .13, .2, "160A18", 0, .06)
            flat(0, -1.16, .42, .14, "2A1C2C", 0, -.14, "tooth")

    def shaft(self, y0, y1, r, c, kind="wood", grip=None, gc="4A3A2E", gk="wrap"):
        self.tube("y", 0, y0, y1, r, r, c, kind)
        if grip: a, b = grip; self.hold(a - 2, b + 2); self.tube("y", 0, a, b, r + .6, r + .6, gc, gk, "grip")

    def knob(self, y, r, c, h=None, part="hub"): h = h or r * 1.5; self.tube("y", 0, y - h / 2, y, r * .7, r, c, part=part); self.tube("y", 0, y, y + h / 2, r, r * .7, c, part=part)


def aurliels_seraph_halberd():
    """196. The seraph's sword stands in a level halo; one great folded wing is the axe blade, a small open one is the beak behind it."""
    w = H(196); W_, B, G, A_, L_ = "F2F1EA", "C9D8F0", "D9AE52", "E3DCC8", "FFF3C0"
    w.shaft(8, 112, 2.4, A_, "wood", (48, 74), "8A6A2E", "cord"); w.bands((46, 76, 94), 3.8, G, 2.2); w.rod((0, 0, 0), (0, 5, 0), .3, 3, L_, "plain", "gem", 6, 190); w.rod((0, 5, 0), (0, 9, 0), 3.4, 2.6, G)
    w.tube("y", 0, 106, 122, 3, 5, G); w.edge([(121, 0, 3.4, 2.4), (130, 0, 4.6, 2.5), (152, 0, 3.6, 2), (166, 0, .3, .2)], W_, L_, glow=120)
    w.ring3((0, 141, 0), X_, Z_, 12, 12, .9, L_, "halo", 12, "plain"); a = len(w.q)
    w.ring3((0, 141, 0), X_, Z_, 12, 12, 1.0, L_, "halo", 12, "plain")
    w.q[a:] = [(q[0] + "_glow", 2, *q[2:]) for q in w.q[a:]]
    A = [(-3, 111), (-8, 119), (-16, 126), (-27, 130)]; E = [(-6, 88), (-17, 94), (-27, 105), (-33, 120)]; w.web(A, E, 3.4, B, W_, "wing", f=.5, thin=.3)      # the cutting edge
    for k, (ang, l, x, y) in enumerate(((-176, 21, -4, 112), (-164, 24, -7.5, 117), (-151, 25, -12, 121), (-138, 24, -17, 125), (-124, 20, -22, 128))):
        for z in (2.2, -2.2): w.quill((x, y), ang, l, 3.5, W_ if k % 2 == 0 else "DCE6F6", L_, 1, z + (k % 2) * .3 * np.sign(z))
    for z in (0,): w.path([np.array((*p, z), float) for p in ((-3, 112), (-9, 121), (-17, 127.5), (-28, 131))], 2.8, 1, G, "steel", "arm", 6)
    for k, (ang, l) in enumerate(((60, 23), (82, 20), (104, 16), (126, 12))): w.quill((3, 116), ang, l, 3.1, W_ if k % 2 else B, L_, 1.2, (k % 2) * .5 - .25)
    w.rod((0, 114, -4.6), (0, 114, 4.6), 3, 3, L_, "plain", "gem", 6, 220)
    return w, 166


def dead_blade():
    """197. The blade is a heap of the dead: a tall cleaver of piled skulls held by a spine, its edge chipped bone, their eyes still burning."""
    w = H(197); P_, Z, E, K = "6A1A5C", "E0D3C4", "FF5AE0", "2A1C2C"
    w.shaft(6, 170, 2.5, K, "steel", (40, 68), "5A2A50"); w.skull(0, 4, 4, Z, E)
    for k in range(7): y = 76 + k * 5; w.tube("y", 0, y, y + 3, 3.8, 3.8, Z, "stone", "spine")
    top, bot = 168, 106
    A = [(-2, bot), (-2, 122), (-2, 138), (-2, 154), (-2, top)]; B = [(-9, bot + 1), (-27, 121), (-36, 138), (-36, 154), (-24, 166)]; w.web(A, B, 5, P_, Z, f=.88, back=K, thin=.4)
    for x, y, s in ((-7.5, 114, 4.2), (-9, 125, 5.2), (-20, 124, 4.6), (-8.5, 137, 5), (-19.5, 137, 5.6), (-30, 137.5, 4), (-9, 149, 5.4), (-21, 150, 5.2), (-31, 149, 3.8), (-9, 161, 4.6), (-19.5, 161, 4.4)): w.skull(x, y, s, Z if (x + y) % 2 else "D0BFB4", E)
    w.rod((0, 170, 0), (0, 178, 0), 2.6, .3, Z, "stone", "tip", 6)
    for y in (108, 172): w.tube("y", 0, y - 1.5, y + 1.5, 4, 4, Z, "stone", "band")
    for a, b in (((3, 150), (11, 156)), ((3, 134), (12, 138)), ((3, 118), (10, 120))): w.rod((*a, 0), (*b, 0), 1.7, .3, Z, "stone", "rib", 5)
    return w, 178


def dragoons_halberd():
    """198. A jumping knight's weapon: a long blue lance tip to come down with, a gold dragon wing for an axe, the claw behind it, a tail fin at the end."""
    w = H(198); B, D, G, Y, K = "2E5CB8", "1C2E5C", "D9A63A", "F6DC8A", "2C2E3C"
    w.shaft(10, 112, 2.5, D, "steel", (46, 74), "7A2A2E"); w.bands((44, 76), 3.9, G, 2.4)
    w.tube("y", 0, 5, 11, 2.6, 3.6, G); [w.plate([(0, .5, 0, 0), (7, 5, 0, 0), (13, 3.4, 0, 0), (17, .3, 0, 0)], 1.4, B, "steel", "fin", 0, lambda v, s=s: np.array((s * v[0] * .9 + s * 2, 16 - v[1], v[2])), 2, G) for s in (-1, 1)]
    w.tube("y", 0, 106, 120, 3, 5.4, G); w.tube("y", 0, 120, 128, 5.4, 4.6, B, caps=False, part="lance")
    w.edge([(127, 0, 4.4, 4.4), (134, 0, 7, 3.6), (142, 0, 5, 3), (164, 0, 2.8, 1.8), (180, 0, .3, .2)], B, "A8D0FF")
    J = (-4, 117); T = [(-14, 138), (-30, 128), (-36, 110), (-30, 92), (-13, 86)]                                    # the finger ends of the wing
    mid = lambda a, b: ((a[0] + b[0]) / 2 * .84 + J[0] * .16, (a[1] + b[1]) / 2 * .84 + J[1] * .16)
    E = [T[0]] + [p for a, b in zip(T, T[1:]) for p in (mid(a, b), b)]; w.web([J] * len(E), E, 2.8, G, Y, "wing", f=.86, thin=.3)
    for t in T: d = nrm(np.array(t) - J); w.rod((*J, 0), (*(np.array(t) + d * 2.5), 0), 2.3, .7, "9A6A1E", "steel", "finger", 5)
    for (x0, y0, a), (x1, y1, b) in (((4, 117, 4.2), (14, 121, 3.4)), ((14, 121, 3.4), (22, 117, 2.2)), ((22, 117, 2.2), (26, 108, .3))): w.rod((x0, y0, 0), (x1, y1, 0), a, b, G, "steel", "claw", 6)
    w.rod((0, 114, -5.4), (0, 114, 5.4), 2.6, 2.6, "8AD0FF", "plain", "gem", 6, 200)
    return w, 180


def overprotective_halberd():
    """200. It would rather be a shield: the axe blade is a Vasteel kite shield with a sharpened rim and the knight's crest, a catching hook behind, long red ribbons."""
    w = H(200); T, D, H_, R_, G = "8C96A8", "4A5264", "E6EDF6", "C0202E", "D0A850"
    w.shaft(6, 116, 2.6, "5A3A2C", "wood", (44, 72), "7A1820"); w.bands((42, 74), 3.8, T, 2.2); w.tube("y", 0, 0, 7, 3, 4, T)
    for z in (2.7, -2.7): w.beam("langet", (0, 88), (0, 112), 3, 1, T, "steel", z - .5)
    w.tube("y", 0, 108, 122, 3.4, 5, T); w.edge([(121, 0, 3.2, 2.4), (130, 0, 5, 2.6), (150, 0, 3.2, 1.9), (166, 0, .3, .2)], T, H_)
    A = [(-3, 96), (-3, 104), (-3, 114), (-3, 124), (-3, 131)]; E = [(-10, 82), (-25, 96), (-31, 112), (-30, 126), (-22, 136)]; w.web(A, E, 3.6, T, H_, "shield", f=.84, thin=.3)
    I = [(-7, 98), (-11, 92), (-22, 102), (-26.5, 114), (-25.5, 125), (-20, 129.5), (-7, 127.5), (-7, 98)]; w.relief(1.8, [I], 1.3, G, h=.9)
    w.relief(1.8, [[(-17, 104), (-17, 124)], [(-22.5, 116), (-11.5, 116)]], 2.2, R_, h=1); w.relief(1.8, [[(-19, 116), (-17, 119.4), (-15, 116), (-17, 112.6), (-19, 116)]], 1.6, G, h=1.8)      # the crest
    for (x0, y0, a), (x1, y1, b) in (((4, 112, 3.6), (15, 112, 3.2)), ((15, 112, 3.2), (22, 119, 2.6)), ((22, 119, 2.6), (22, 130, 1.8)), ((22, 130, 1.8), (17, 138, .3))): w.rod((x0, y0, 0), (x1, y1, 0), a, b, T, "steel", "hook", 6)
    w.strip([(3, 108, 3), (9, 102, 4), (10, 91, 4.4), (15, 80, 3.6), (14, 68, 3)], 4, R_); w.strip([(3, 106, -2), (6, 97, -3), (4, 86, -4), (8, 74, -3), (6, 60, -3)], 3.6, "8E1420"); w.strip([(-3, 94, 3), (-8, 88, 4), (-8, 78, 4), (-12, 69, 3)], 3.4, R_)
    return w, 166


def phoenix_flame():
    """201. The bird itself sits on the pole: head and crest on top, one great swept wing for the blade, its tail streaming down the shaft."""
    w = H(201); R_, O, Y, G, W_ = "D8401E", "F0801E", "FFD24A", "C8902E", "7A3220"
    w.shaft(8, 108, 2.5, W_, "wood", (44, 72), "4A1E16"); w.bands((42, 74, 90), 3.8, G, 2.4); w.rod((0, 0, 0), (0, 8, 0), .3, 3.6, O, "plain", "ember", 6, 150)
    w.ball((0, 118, 0), 7, R_, "sheet", "body", rows=5, squash=1.7); w.path([np.array((*p, 0), float) for p in ((0, 126), (2.6, 134), (1, 142), (-3, 146))], 4.6, 3.4, R_, "sheet", "neck", 8); w.ball((-3.6, 147, 0), 4.6, O, "sheet", "head", rows=4)
    w.rod((-7, 147, 0), (-14.5, 143.6, 0), 2, .2, Y, "steel", "beak", 5)
    for s in (1, -1): w.relief(4.1, [[(-5.6, 148.2), (-4, 148.2)]], 1.6, "FFF6C8", 235, h=.6)
    for k, (ang, l) in enumerate(((20, 14), (42, 17), (64, 14))): w.quill((-1.5, 149), ang, l, 1.8, (Y, O, Y)[k], "FFF0A8", 1, 0, "crest", 170)
    A = [(-3, 124), (-12, 131), (-23, 133), (-35, 130)]; E = [(-5, 101), (-17, 103), (-30, 109), (-43, 120)]; w.web(A, E, 3.2, R_, Y, "wing", 170, f=.72, thin=.3)
    w.path([np.array((*p, 0), float) for p in ((-3, 124), (-12, 131.6), (-23, 134), (-38, 130.5))], 3, 1.2, G, "steel", "arm", 6)
    for row, (n, l0, l1, wd, cs, z) in enumerate(((6, 23, 31, 3.7, (O, R_), 2.1), (5, 12, 16, 3.3, (Y, O), 3.1))):
        for k in range(n):
            u = k / (n - 1); x, y = np.interp(u, (0, .33, .66, 1), (-4, -12, -23, -35)), np.interp(u, (0, .33, .66, 1), (123, 130, 132, 129))
            for s in (1, -1): w.quill((x, y), -178 + 62 * u, l0 + (l1 - l0) * u, wd, cs[k % 2], Y, .9, s * (z + (k % 2) * .3), glow=60 if row else 0)
    for k, (ang, l) in enumerate(((58, 24), (80, 20), (102, 15))): w.quill((4, 119), ang, l, 3.4, (O, R_, O)[k], Y, 1.2, (k % 2) * .5)
    for (x, l, z, a) in ((-3, 30, 2, -174), (3.4, 38, 1, 172), (1, 26, -3, 177)): w.quill((x, 108), a, l, 2.6, O if x < 0 else R_, Y, .9, z, "tail", 90)
    return w, 164


def ravens_wing():
    """202. One long black wing sharpened along its feathers, a raven's skull at its root, and the silver bell that tolls for the dead."""
    w = H(202); K, B, V_, T, L_ = "23262E", "3A4660", "6E86B8", "A9B4C4", "8FB4FF"
    w.shaft(6, 108, 2.4, "34333C", "steel", (44, 72), "1E2230", "cord"); w.bands((42, 74), 3.6, T, 1.8); w.rod((0, 0, 0), (0, 6, 0), .3, 3, T, "steel", "spike", 6)
    A = [(1, 108), (2.6, 122), (2, 138), (-3, 154), (-12, 168)]; E = [(-9, 110), (-13, 124), (-15, 140), (-18, 156), (-22, 172)]; w.web(A, E, 3, B, "D6E0F4", "blade", 90, f=.82, thin=.25)
    w.path([np.array((*p, 0), float) for p in ((0, 106), (2.8, 122), (2.2, 138), (-2.8, 154.5), (-13, 170))], 2.6, .6, K, "steel", "arm", 6)
    for k in range(8):                                                       # layered flight feathers, all lying towards the edge
        u = k / 7; y = 112 + 47 * u; x = np.interp(y, (108, 122, 138, 154, 168), (1, 2.6, 2, -3, -12))
        for s in (1, -1): w.quill((x, y), -58 + 14 * u, 17 - 3 * u, 3.6, K if k % 2 else "2E3440", V_, .8, s * (1.9 + (k % 2) * .35))
        w.quill((x + 1, y - 2), 38 - 16 * u, 13 - 4 * u, 2.4, K if k % 2 else "2E3440", V_, .9, (k % 2) * .5 - .25)
    w.tube("y", 0, 100, 108, 3, 4.6, T); w.ball((-1.5, 109.5, 0), 5, "D9D4C8", "stone", "skull", rows=4); w.rod((-5.5, 109, 0), (-16, 104.6, 0), 2.6, .3, "3A3C44", "steel", "beak", 6)
    for s in (1, -1): w.face_([(-5, 109.4, s * 4.4), (-2.4, 109.4, s * 4.9), (-2.4, 112, s * 4.9), (-5, 112, s * 4.4)], 2, 2, L_, "plain", (0, 0, s), "eye", 235, 0)
    w.path([np.array(v, float) for v in ((3, 101, 0), (10, 99, 1), (10.5, 92, 1))], .6, .6, T, "steel", "thong", 4); w.rod((10.5, 91, 1), (10.5, 88, 1), 1.6, 3, "DDE6F2", "steel", "bell", 8, caps=False); w.rod((10.5, 88, 1), (10.5, 82, 1), 3, 4.6, "DDE6F2", "steel", "bell", 8); w.ball((10.5, 81, 1), 1.4, T, "steel", "bell", rows=3)
    w.quill((-2.4, 100), -168, 17, 2.2, K, V_, .8, 2.4); w.quill((1, 100), 176, 20, 2.2, "2E3440", V_, .8, 3)
    return w, 176


def seraph_wing_halberd():
    """203. The whole head is a fan of seraph feathers round a gold sword, blue ones behind white ones, under a great halo with four stars."""
    w = H(203); W_, B, G, L_ = "F6F4EC", "9AAEEA", "D9AE52", "FFF6CC"
    w.shaft(8, 108, 2.6, "EDEAE0", "wood", (44, 72), "34489A"); w.bands((42, 74, 84), 4, G, 2.6); w.knob(5, 4.4, G); w.tube("y", 0, 100, 112, 3, 6.6, G); w.knob(113, 7, G, 8)
    for s in (-1, 1):
        for k in range(6): w.quill((s * 2.5, 113), s * (24 + 19 * k), 36 - k * 2.4, 4.8, B, "D0DAFF", 1.2, (k % 2) * .5 - .25, "back")
        for k in range(5):
            for z in (1.6, -1.6): w.quill((s * 2.5, 113), s * (18 + 20 * k), 27 - k * 2.2, 4.4, W_, L_, 1, z + (k % 2) * .4 * np.sign(z), "front", 40)
        for z in (2.9, -2.9): w.relief(3, [[(s * 3, 117), (s * 9, 132)], [(s * 4, 116), (s * 15, 124)]], .8, G, h=.5)
    w.edge([(116, 0, 2.8, 4), (126, 0, 4.2, 3.6), (146, 0, 3, 2.4), (160, 0, .3, .2)], G, L_, glow=120)
    c = (0, 164, 0); w.ring3(c, X_, Y_, 17, 17, 1.2, L_, "halo", 16, "plain"); a = len(w.q); w.ring3(c, X_, Y_, 17, 17, 1.3, L_, "halo", 16, "plain"); w.q[a:] = [(q[0] + "_glow", 2, *q[2:]) for q in w.q[a:]]
    for t in (.25, .75, 1.25, 1.75):
        p = np.array((17 * math.cos(t * math.pi), 164 + 17 * math.sin(t * math.pi), 0)); w.rod(p - Y_ * 4, p, .2, 2, L_, "plain", "star", 4, 220); w.rod(p, p + Y_ * 4, 2, .2, L_, "plain", "star", 4, 220)
    w.rod((0, 113, -7.6), (0, 113, 7.6), 2.6, 2.6, "8AA8FF", "plain", "gem", 6, 220)
    return w, 183


def silver_wind_mountain_glaive():
    """204. A cloud giant's: two swept silver blades set like the vanes of a windmill, a rolled cloud under each, a white streamer, a red lacquer pole."""
    w = H(204); T, L_, D, R_, C = "A6B4C6", "F0F8FF", "4A5466", "8E2A26", "E8EEF6"
    w.shaft(46, 134, 3, R_, "wood", (74, 106), "3A3E4C"); w.bands((56, 72, 108, 124), 4.2, D, 2.4)
    for s in (1, -1):                                                        # the second head is the first one turned half round
        a = len(w.q); w.tube("y", 0, 130, 142, 3.6, 5, D)
        A = [(3, 140), (5.6, 150), (4, 164), (-3, 178), (-15, 190)]; E = [(-6, 141), (-10, 151), (-13.5, 164), (-17, 176), (-21, 188)]; w.web(A, E, 3.4, T, L_, "blade", 70, f=.76, thin=.25)
        w.relief(1.7, [[(-1, 146), (1, 156), (-2, 168), (-8, 179)]], 1.2, D, h=.7)
        for m, r, x0 in ((1, 4.6, 6.5), (-1, 3.4, -8)):                       # rolled clouds
            P = [np.array((x0 + r * (1 - u / 9) * math.cos(u) * m, 138 + r * (1 - u / 9) * math.sin(u), 0)) for u in np.linspace(math.pi, math.pi - 5.4, 11)]; w.path(P, 2, .9, C, "plain", "cloud", 6)
        w.strip([(4, 134, 3), (10, 130, 4), (10.5, 121, 4.4), (15, 113, 3.6), (14, 104, 3)], 2.6, C)
        if s < 0: w.q[a:] = [(*q[:3], [np.array((-v[0], 180 - v[1], v[2])) for v in q[3]], *(tuple(np.array(k) * (-1, -1, 1) if isinstance(k, np.ndarray) and k.shape == (3,) else k for k in q[4:]))) for q in w.q[a:]]
    return w, 200


def sun_gift():
    """205. A sun at both ends: a gold disc with short rays that drinks the light, a leaf blade standing in it, gold wire over a red pole."""
    w = H(205); T, L_, G, Y, R_ = "C8CCD0", "FFF2C0", "D9A238", "FFD860", "7A2620"
    w.shaft(40, 140, 2.8, G, "steel", (74, 106), R_, "cord"); w.bands((72, 108), 4, G, 2.4); w.coil(110, 128, 3.4, 3, .9, "F6DC8A", "steel", "wire"); w.coil(52, 70, 3.4, 3, .9, "F6DC8A", "steel", "wire")
    for s in (1, -1):
        a = len(w.q); c = np.array((0, 140, 0.0)); w.rod(c - Z_ * 1.8, c + Z_ * 1.8, 8.5, 8.5, G, "steel", "sun", 12); w.rod(c - Z_ * 2.4, c + Z_ * 2.4, 5.4, 5.4, Y, "plain", "sun", 10, 210)
        for k in range(12):
            t = 2 * math.pi * k / 12 + math.pi / 12; e = np.array((math.cos(t), math.sin(t), 0))
            if abs(math.cos(t)) > .4: w.rod(c + e * 7.8, c + e * (14.5 if k % 2 else 11.5), 1.9, .2, G if k % 2 else Y, "steel", "ray", 4)
        w.edge([(147, 0, 3, 2.2), (155, 0, 6.8, 2.6), (166, 0, 6, 2.2), (178, 0, 3.6, 1.6), (190, 0, .3, .2)], T, L_, glow=130); w.relief(2.2, [[(0, 151), (0, 172)]], 1.3, Y, 210, h=.8)
        if s < 0: w.q[a:] = [(*q[:3], [np.array((-v[0], 180 - v[1], v[2])) for v in q[3]], *(tuple(np.array(k) * (-1, -1, 1) if isinstance(k, np.ndarray) and k.shape == (3,) else k for k in q[4:]))) for q in w.q[a:]]
    return w, 200


def leviathans_crown_trident():
    """206. A crown the sea beast grew: two curved horns of deep-blue steel round a barbed middle prong, living coral at the root, a pearl, scales down the shaft."""
    w = H(206); B, D, L_, C, P_ = "3FA0C8", "1E5A78", "D0F6FF", "F0785A", "F6F2FF"
    w.shaft(8, 110, 2.6, D, "steel", (46, 74), "1C3E50", "cord"); w.bands((44, 76), 3.8, "7FD0B8", 2.2)
    for k in range(5):
        for s in (1, -1): w.relief(2.6, [[(-1.8, 82 + k * 4.4), (0, 80 + k * 4.4), (1.8, 82 + k * 4.4)]], 1, "7FD0B8", h=.6)
    [w.plate([(0, 1, 0, 0), (6, 3.8, 0, 0), (11, 5.6, 0, 0), (13, 2.4, 0, 0)], 1.2, B, "sheet", "tail", 0, lambda v, s=s: np.array((s * (v[1] * .55) + v[0] * .84, 9 - v[1] * .84 + s * v[0] * .5, v[2])), 2, L_) for s in (-1, 1)]
    w.tube("y", 0, 102, 114, 3.2, 6.4, "4FA08C")
    for s in (-1, 1):
        w.edge([(112, s * 5, 2.6, 2.2), (122, s * 14, 3.6, 2.4), (134, s * 18.5, 3.4, 2.2), (148, s * 17, 2.6, 1.8), (160, s * 12.6, .3, .2)], B, L_, glow=80)
        for y, x in ((126, 19.6), (136, 21.6)): w.rod((s * x, y, 0), (s * (x + 5), y + 4.4, 0), 1.6, .2, D, "steel", "fin", 4)
    w.edge([(112, 0, 3.6, 2.8), (124, 0, 3, 2.4), (150, 0, 2.8, 2), (156, 0, 5, 2), (170, 0, .3, .2)], B, L_, glow=80)
    for y in (132, 141):
        for s in (-1, 1): w.rod((s * 2, y, 0), (s * 7, y - 5.4, 0), 1.5, .2, L_, "steel", "barb", 4)
    for t, l in ((.4, 12), (1.5, 15), (2.6, 11), (3.6, 13), (4.7, 14.5), (5.7, 10)):      # coral
        e = np.array((math.cos(t), 0, math.sin(t))); b = e * 5 + Y_ * 110; m = b + e * 3 + Y_ * l * .55; w.rod(b, m, 1.8, 1.4, C, "stone", "coral", 5); w.rod(m, m + e * 1.4 + Y_ * l * .5, 1.4, .8, C, "stone", "coral", 5); w.rod(m, m + e * 4.6 + Y_ * l * .25, 1.1, .6, "FFA184", "stone", "coral", 5)
    w.ball((0, 118, 0), 4.6, P_, "plain", "pearl", 150, 5)
    return w, 174


def otherworld_trident():
    """207. A word made solid: the fork is spoken into being and does not quite touch itself, three void spikes float over broken black stone, a ring of letters round them."""
    w = H(207); V_, D, L_, S_ = "7A48E0", "221A34", "D8B8FF", "9890A8"
    for a, b in ((0, 34), (36, 78), (80, 106)): w.box(-3, 3, a, b, 6, D, "stone", "shaft")
    w.hold(40, 74); w.box(-3.6, 3.6, 42, 72, 7.2, "3A2C5C", "wrap", "grip")
    for y in (35, 79): w.box(-2, 2, y - 1.4, y + 1.4, 4, V_, "plain", "word", glow=200)
    w.rod((0, -9, 0), (0, -2, 0), .3, 3.6, V_, "plain", "crystal", 4, 170)
    w.box(-19, -7, 108, 115, 8, D, "stone"); w.box(-5.5, 5.5, 107, 114, 9, D, "stone"); w.box(7, 19, 108, 115, 8, D, "stone"); w.box(-19, -12, 116, 124, 8, D, "stone"); w.box(12, 19, 116, 124, 8, D, "stone"); w.box(-4.4, 4.4, 116, 121, 7, S_, "stone")
    for x, y, l in ((-15.5, 127, 30), (0, 124, 48), (15.5, 127, 30)):
        w.rod((x, y, 0), (x, y + l * .16, 0), .4, 3.6, V_, "steel", "spike", 4, 90); w.rod((x, y + l * .16, 0), (x, y + l * .6, 0), 3.6, 3, V_, "steel", "spike", 4, 90, caps=False); w.rod((x, y + l * .62, 0), (x, y + l * .68, 0), 3, 6.2, V_, "steel", "spike", 4, 110); w.rod((x, y + l * .68, 0), (x, y + l, 0), 6.2, .2, L_, "steel", "spike", 4, 120, caps=False)
    for k in range(8):                                                       # letters nobody can read
        t = 2 * math.pi * k / 8; e, q = np.array((math.cos(t), 0, math.sin(t))), np.array((-math.sin(t), 0, math.cos(t))); o = e * 13 + Y_ * 97
        for a, b in (((-1.6, -2), (-1.6, 2)), ((-1.6, 2 if k % 2 else 0), (1.6, 2 if k % 3 else -2)), ((1.6, -2 if k % 2 else 1), (1.6, 2))): w.rod(o + q * a[0] + Y_ * a[1], o + q * b[0] + Y_ * b[1], .5, .5, L_, "plain", "letter", 4, 225, caps=False)
    for x, y, z in ((-9, 131, 4), (8.4, 136, -4), (-8, 146, -3), (9, 124, 5)): w.box(x - 1.2, x + 1.2, y - 1.2, y + 1.2, 2.4, D, "stone", "bit")
    return w, 181


def efreetis_kusarigama():
    """211. A short sickle with a blade like a tongue of fire, and from its end a chain of separate links with a burning coal in an iron cage. The chain hangs."""
    w = H(211); O, Y, R_, K, B = "E8641E", "FFD050", "B02A18", "2E2A30", "C89038"
    w.shaft(4, 62, 3.2, "6A2A1C", "wood", (14, 44), "3A1A14", "cord"); w.bands((12, 46), 4.5, B, 2.4); w.tube("y", 0, 0, 5, 2.8, 4.4, B); w.tube("y", 0, 56, 70, 3.8, 6, K); w.knob(70, 6.2, B, 7)
    A = [(3, 66), (4, 76), (-2, 86), (-13, 91), (-26, 89), (-37, 80), (-43, 68)]; E = [(-6, 66), (-7, 73), (-12, 78.5), (-19, 80), (-27, 77.5), (-35, 71), (-43, 66)]; w.web(A, E, 3.6, O, Y, "blade", 170, f=.66, back=R_, thin=.3)
    for (x, y), (u, v), l in (((3.6, 78), (.7, .8), 10), ((-3, 87), (.45, .95), 13), ((-14, 91), (.2, 1), 14), ((-26, 89), (-.1, 1), 11), ((-36, 81), (-.5, .9), 8)):     # flames licking off its back
        d = nrm((u, v, 0)); q = np.array((d[1], -d[0], 0)); o = np.array((x, y - 2, 0.)); w.plate([(0, 3.6, 0, 0), (l * .45, 2.6, 0, 0), (l, .2, 0, 0)], 1.6, O, "plain", "flame", 120, lambda v, o=o, d=d, q=q: o + d * v[1] + q * v[0] + Z_ * v[2], 1, Y)
    root = np.array((0.0, -3.4, 0)); side = np.array((DOWN[1], -DOWN[0], 0)); w.ring3(root + (0, 1.6, 0), Y_, Z_, 3, 2.8, .8, K, "shaft", 6); n, p = 9, 4.8
    for k in range(n): w.ring3(root + DOWN * p * (k + .5), DOWN, side if k % 2 == 0 else Z_, p * .82, 2, .75, "6A6470" if k % 2 else "565060", "link%d" % k, 6)
    c = root + DOWN * (n * p + 7); w.ball(c, 5, O, "plain", "ball", rows=4)
    a = nrm(np.cross(DOWN, Z_))
    for t in (0, math.pi / 3, 2 * math.pi / 3): w.ring3(c, DOWN, a * math.cos(t) + Z_ * math.sin(t), 6.6, 6.6, .8, K, "ball", 8)
    w.rig = dict(root=root, step=DOWN * p, links=n, tip=c)
    ys = [v[1] for q in w.q for v in q[3]]; return w, max(ys) - min(ys)


def scythe(w, A, E, th, c, lip, **k): w.web(A, E, th, c, lip, "blade", **k)


def nekrathuls_pact_scythe():
    """212. A black blade torn along its whole length with the void showing through, a horned devil's skull for a joint, and the cut contracts still nailed to the shaft."""
    w = H(212); K, V_, L_, Z, P_ = "1C1824", "8A3CE8", "C8B0FF", "CFC2B0", "E2D2A8"
    w.shaft(8, 168, 2.6, "2A2036", "steel", (58, 88), "4A2A66"); w.bands((56, 90), 3.9, "6A5A88", 2.4); w.rod((0, 0, 0), (0, 8, 0), .3, 3.4, V_, "plain", "gem", 6, 150)
    U = np.linspace(0, 1, 9); top = [(-4 - 74 * u, 170 + 21 * math.sin(math.pi * min(1, u * 1.12 + .1)) - 44 * u ** 2.4) for u in U]; low = [(-4 - 72 * u, 148 + 31 * math.sin(math.pi * .5 * min(1, u * 1.35)) - 53 * u ** 2.1) for u in U]; low[-1] = (top[-1][0], top[-1][1] - 1.5)
    m = lambda f: [(a[0] + (b[0] - a[0]) * f, a[1] + (b[1] - a[1]) * f + (1.2 if n % 2 else -1.2) * (0 < n < 8)) for n, (a, b) in enumerate(zip(top, low))]
    w.web(m(.42), top, 3.4, K, "4A4260", f=.8, back=V_, thin=1); w.web(m(.56), low, 3.4, K, L_, f=.62, glow=120, back=V_, thin=.25)                        # two halves; the tear between them
    w.web(m(.40), m(.58), .8, V_, V_, "void", 190, f=.5, thin=.8)
    w.beam("skull", (-6, 164), (6, 164), 13, 12, Z, "stone", -6); w.beam("skull", (-5, 154), (4, 154), 8, 9, "B0A290", "stone", -4.5)
    for s in (1, -1):
        for x in (-3.4, 2.4): w.face_([(x - 1.6, 163, s * 6.1), (x + 1.6, 163, s * 6.1), (x + 1.6, 166.6, s * 6.1), (x - 1.6, 165.6, s * 6.1)], 3, 3, V_, "plain", (0, 0, s), "eye", 235, 0)
        w.path([np.array(v, float) for v in ((4, 169, s * 4), (10, 176, s * 7), (18, 178, s * 8), (24, 173, s * 7))], 2.4, .3, "3A3040", "stone", "horn", 6)
    for y, z, t, h in ((132, 1, .16, 15), (118, -1, -.12, 13), (106, 1, -.2, 12)):       # contracts, one side cut
        o = np.array((3.4 if z > 0 else -3.2, y, z * 3.2)); q = np.array((math.cos(t), math.sin(t), 0)); d = np.array((-math.sin(t), math.cos(t), 0)); f = lambda a, b, e=0: o + q * a + d * b + Z_ * (e * z)
        for e in (1, -1): w.face_([f(-5, -h / 2), f(5, -h / 2 + 3), f(5, h / 2), f(-5, h / 2)], int(h), 10, P_, "plain", (0, 0, e), "pact", 0, 0)
        for l in range(3): w.face_([f(-3.4, h / 2 - 3.6 - l * 2.6, .1), f(3.4, h / 2 - 3.6 - l * 2.6, .1), f(3.4, h / 2 - 2.6 - l * 2.6, .1), f(-3.4, h / 2 - 2.6 - l * 2.6, .1)], 1, 6, "5A4632", "plain", (0, 0, z), "pact", 0, 0)
        w.rod(f(0, h / 2 - 1.4, -.6), f(0, h / 2 - 1.4, 1), 1, 1, V_, "plain", "nail", 4, 200)
    return w, 191


def the_last_horseman():
    """213. Death's own: a pale horse skull bites the blade, violet fire burns along its back like a mane, a bone shaft with gold rings."""
    w = H(213); Z, V_, L_, G, D = "DCD4C4", "6A2AB0", "D8A8FF", "C89A3E", "3A1C5C"
    w.shaft(8, 156, 2.6, Z, "stone", (56, 86), "3A2450"); w.bands((54, 88, 112, 116), 4, G, 2.2); w.knob(102, 5, G, 9); w.rod((0, 0, 0), (0, 8, 0), .3, 3.4, V_, "steel", "spike", 6)
    U = np.linspace(0, 1, 9); top = [(-16 - 58 * u, 165 + 15 * math.sin(math.pi * min(1, u * .95 + .16)) - 38 * u ** 2.2) for u in U]; low = [(-16 - 58 * u, 149 + 25 * math.sin(math.pi * .5 * min(1, u * 1.5)) - 48 * u ** 1.9) for u in U]; low[-1] = (top[-1][0], top[-1][1] - 1)
    w.web(top, low, 3.4, D, L_, glow=110, f=.76, back=V_, thin=.25); w.relief(1.7, [[(a[0] * .55 + b[0] * .45, a[1] * .55 + b[1] * .45) for a, b in list(zip(top, low))[:7]]], 1.1, G, h=.7)
    for k in range(8):                                                       # the mane of fire
        (x, y), l = top[k], (17, 13, 19, 14, 17, 12, 13, 8)[k]; d = nrm((.62 - k * .02, .85, 0)); q = np.array((d[1], -d[0], 0)); o = np.array((x, y - 1.5, 0.)); w.plate([(0, 4.4, 0, 0), (l * .4, 3.4, 0, 0), (l * .75, 1.4, 0, 0), (l, .1, 0, 0)], 1.4, V_, "plain", "fire", 170, lambda v, o=o, d=d, q=q: o + d * v[1] + q * v[0] + Z_ * v[2], 1, L_)
    for (x0, y0, a), (x1, y1, b), c in (((8, 168, 7), (-2, 166, 7.6), Z), ((-2, 166, 7.6), (-13, 160, 5), Z), ((-13, 160, 5), (-23, 154, 3.8), Z), ((-2, 159, 3.6), (-20, 149.6, 2.4), "B8AE9C")): w.rod((x0, y0, 0), (x1, y1, 0), a, b, c, "stone", "skull", 8)     # long face, open jaw
    for s in (1, -1):
        w.rod((-3, 167.6, s * 6), (-3, 167.6, s * 7.8), 2.5, 2.3, "1C1026", "plain", "eye", 6); w.rod((-3, 167.6, s * 7.6), (-3, 167.6, s * 8.1), 1.2, 1.2, L_, "plain", "eye", 6, 235); w.rod((6, 173, s * 3), (9.4, 180, s * 4), 1.8, .4, Z, "stone", "ear", 5)
    for k, (ang, l) in enumerate(((52, 17), (76, 20), (102, 16))): w.quill((7, 169), ang, l, 3.4, V_, L_, 1.3, (k % 2) * .6, "fire", 170)
    return w, 182


def vassal_scythe():
    """214. The vassal weapon: a white cutting plate and a dark inlaid one held by gold, a big eight-sided gear with the vassal jewel, a broken ring of light, a long sash."""
    w = H(214); W_, D, G, J, R_ = "DDE0E8", "2E2A5A", "D8A840", "F060FF", "7A2438"
    w.shaft(10, 150, 2.9, "302E3E", "steel", (54, 86), R_); w.bands((52, 88, 120), 4.2, G, 2.6); w.tube("y", 0, 0, 10, .4, 4.2, G); [w.rod((s * 3, 9, 0), (s * 11, 7, 0), 2, .4, G, "steel", "cross", 5) for s in (-1, 1)]
    c = 160; w.tube("y", 0, 142, 152, 3.4, 6, G)
    w.rod((0, c, -5.4), (0, c, 5.4), 11.5, 11.5, G, "steel", "hub", 8); w.rod((0, c, -6.2), (0, c, 6.2), 8, 8, D, "steel", "hub", 8); w.rod((0, c, -8), (0, c, 8), 4.6, 4.6, J, "plain", "jewel", 6, 220)
    for k in range(8): t = math.pi / 4 * k; e = np.array((math.cos(t), math.sin(t), 0)); w.rod(np.array((0, c, 0)) + e * 10, np.array((0, c, 0)) + e * 14, 2.4, 1.7, "A87A24", "steel", "tooth", 4)
    U = np.linspace(0, 1, 9); top = [(-9 - 74 * u, 170 + 14 * math.sin(math.pi * min(1, u * .9 + .12)) - 46 * u ** 2.2) for u in U]; low = [(-9 - 73 * u, 150 + 22 * math.sin(math.pi * .5 * min(1, u * 1.5)) - 51 * u ** 1.9) for u in U]; low[-1] = (top[-1][0], top[-1][1] - 1); m = [((a[0] + b[0]) / 2, (a[1] + b[1]) / 2 + 1) for a, b in zip(top, low)]
    w.web(top, m, 4.6, D, G, f=.84, back=G, thin=3.6); w.web(m, low, 2.6, W_, "FFFFFF", f=.6, back=W_, thin=.25); w.relief(2.3, [[(a[0] * .62 + b[0] * .38, a[1] * .62 + b[1] * .38) for a, b in list(zip(top, m))[:7]]], 1, J, 215, h=.7)
    for k in (2, 4, 6): x, y = top[k]; w.rod((x, y - 1, 0), (x + 3.4, y + 7.5 - k * .5, 0), 2.2, .2, W_, "steel", "spur", 5)
    P = [np.array((19 * math.cos(t), c + 19 * math.sin(t), 0)) for t in np.linspace(-2.2, 1.2, 12)]; w.path(P, .9, .9, "FFC0FF", "plain", "ring", 4, 220)
    w.rod((11, c, 0), (24, c + 6, 0), 3.6, .3, W_, "steel", "beak", 5)
    w.strip([(3, 146, 3.4), (9, 140, 4.4), (9.5, 128, 5), (14, 116, 4), (13, 103, 3)], 4.4, "5A3AA0"); w.strip([(-3, 144, 3.4), (-7, 136, 4), (-6, 125, 4.6), (-10, 114, 4)], 3.6, "42287C")
    return w, 186


R = dict(aurliels_seraph_halberd=aurliels_seraph_halberd, dead_blade=dead_blade, dragoons_halberd=dragoons_halberd, overprotective_halberd=overprotective_halberd, phoenix_flame=phoenix_flame, ravens_wing=ravens_wing, seraph_wing_halberd=seraph_wing_halberd, silver_wind_mountain_glaive=silver_wind_mountain_glaive, sun_gift=sun_gift, leviathans_crown_trident=leviathans_crown_trident, otherworld_trident=otherworld_trident, efreetis_kusarigama=efreetis_kusarigama, nekrathuls_pact_scythe=nekrathuls_pact_scythe, the_last_horseman=the_last_horseman, vassal_scythe=vassal_scythe)
# a real halberd is 1.8 to 2.2 m, a glaive about 2.2 m, a war scythe 2 m; the cloud giant's glaive is nearly 12 feet (its card)
LORE = dict(aurliels_seraph_halberd=2.2, dead_blade=2.3, dragoons_halberd=2.3, overprotective_halberd=2.1, phoenix_flame=2.1, ravens_wing=2.2, seraph_wing_halberd=2.2, silver_wind_mountain_glaive=3.2, sun_gift=2.6, leviathans_crown_trident=2.2, otherworld_trident=2.0, efreetis_kusarigama=1.0, nekrathuls_pact_scythe=2.4, the_last_horseman=2.3, vassal_scythe=2.2)
NUMBER = dict(zip(R, (196, 197, 198, 200, 201, 202, 203, 204, 205, 206, 207, 211, 212, 213, 214)))
