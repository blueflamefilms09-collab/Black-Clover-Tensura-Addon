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


def halberd_head(w, y, c, lip, sock, big=1.0, hook=True):
    """A real halberd head round height y: socket and langets, a top spike, a flared crescent axe to the cutting side, a beak behind."""
    w.tube("y", 0, y - 22, y - 8, 3, 4.8, sock); w.tube("y", 0, y - 8, y + 12, 4.8, 4.2, sock)
    for z in (2.6, -2.6): w.beam("langet", (0, y - 42), (0, y - 20), 3, 1, sock, "steel", z - .5)
    w.edge([(y + 11, 0, 3.6, 2.6), (y + 20, 0, 5.4, 2.6), (y + 38, 0, 3.8, 2), (y + 54, 0, .3, .2)], c, lip)
    P = lambda L: [(x * big if x < -3 else x, y + v * big) for x, v in L]
    w.web(P([(-20, -27), (-11, -15), (-3, -10), (-3, 0), (-3, 9), (-11, 13), (-19, 23)]), P([(-22, -29), (-28, -21), (-32, -11), (-33, 0), (-32, 10), (-28, 19), (-21, 27)]), 3.6, c, lip, "blade", f=.76, thin=.3)
    if hook: w.web([(3, y - 4), (13, y - 3), (22, y - 13)], [(3, y + 8), (15, y + 7), (23, y - 12)], 3, c, lip, "hook", f=.6, thin=.5)


def glaive_blade(w, y, l, wd, c, lip, back):
    """One long single-edged blade, the belly to the cutting side and the point swept back."""
    w.web([(3, y), (3, y + l * .3), (4, y + l * .55), (7, y + l * .8), (12, y + l)], [(-wd * .55, y + 1), (-wd * .85, y + l * .25), (-wd, y + l * .52), (-wd * .6, y + l * .8), (12, y + l)], 3.4, c, lip, "blade", f=.72, back=back, thin=.25)


def scythe_blade(w, y, l, wd, c, lip, back, rise=14, drop=36, x0=4):
    """A scythe: one smooth arc out from the top of the shaft, widest at the root, the point hanging."""
    U = np.linspace(0, 1, 10); A = [(x0 - l * u, y + rise * math.sin(math.pi * u * .8) - drop * u * u) for u in U]; B = [(a, b - wd * (1 - u ** 1.5)) for (a, b), u in zip(A, U)]
    w.web(A, B, 3.6, c, lip, "blade", f=.68, back=back, thin=.25); w.path([np.array((a, b, 0.)) for a, b in A], 2.2, .5, back, "steel", "spine", 6)
    return A, B


def tall(w): ys = [v[1] for q in w.q for v in q[3]]; return w, max(ys) - min(ys)


def aurliels_seraph_halberd():
    """196. A true halberd in white and gold, a pair of wings under the head, a crescent guard and the halo round its spike."""
    w = H(196); W_, B, G, A_, L_ = "F2F1EA", "C9D8F0", "D9AE52", "E3DCC8", "FFF3C0"
    w.shaft(8, 110, 2.4, A_, "wood", (48, 74), "8A6A2E", "cord"); w.bands((46, 76), 3.8, G, 2.2); w.rod((0, 0, 0), (0, 5, 0), .3, 3, L_, "plain", "gem", 6, 190); w.rod((0, 5, 0), (0, 9, 0), 3.4, 2.6, G)
    halberd_head(w, 126, W_, L_, G)
    for s in (-1, 1):
        for k, (ang, l) in enumerate(((112, 21), (130, 19), (148, 15))):
            for z in (2.4, -2.4): w.quill((s * 3, 101), s * ang, l, 3.2, W_ if k != 1 else B, L_, 1, z + (k % 2) * .3 * np.sign(z), "wing")
    w.path([np.array((x, v, 0.)) for x, v in ((-10, 115), (-5, 108), (0, 106), (5, 108), (10, 115))], 2.2, .9, G, "steel", "guard", 6)
    w.ring3((0, 158, 0), X_, nrm((0, .5, .86)), 11, 11, 1.1, L_, "halo", 14, "plain"); w.rod((0, 126, -5.2), (0, 126, 5.2), 3, 3, L_, "plain", "gem", 6, 220)
    w.relief(1.9, [[(-24, 108), (-28, 117), (-29, 126), (-28, 135), (-24, 143)]], 1.4, L_, 210, h=.6)
    return tall(w)


def dead_blade():
    """197. A true glaive: a great curved black blade edged in bone, the dead piled in its flat."""
    w = H(197); P_, Z, E, K = "5A1A52", "E0D3C4", "FF5AE0", "2A1C2C"
    w.shaft(6, 108, 2.5, K, "steel", (40, 68), "5A2A50"); w.skull(0, 4, 4, Z, E)
    for k in range(4): y = 78 + k * 6; w.tube("y", 0, y, y + 3.4, 3.8, 3.8, Z, "stone", "spine")
    w.tube("y", 0, 102, 110, 3.4, 6, Z, "stone", "band"); glaive_blade(w, 108, 74, 22, P_, Z, K)
    for x, y, s in ((-7, 119, 5), (-9, 134, 5.6), (-8.5, 149, 4.6), (-3, 162, 3.6)): w.skull(x, y, s, Z, E)
    w.web([(3, 112), (11, 112), (17, 105)], [(3, 122), (12, 119), (17.5, 106)], 2.6, Z, Z, "hook", f=.6, thin=.6)
    return tall(w)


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
    """200. A heavy Vasteel halberd: a great crescent in front, a second one behind it for a guard, the knight's crest and long red ribbons."""
    w = H(200); T, H_, R_, G = "8C96A8", "E6EDF6", "C0202E", "D0A850"
    w.shaft(6, 114, 2.6, "5A3A2C", "wood", (44, 72), "7A1820"); w.bands((42, 74), 3.8, T, 2.2); w.tube("y", 0, 0, 7, 3, 4, T)
    halberd_head(w, 130, T, H_, "6A7488", 1.12, False)
    w.web([(3, 122), (8, 115), (16, 112)], [(3, 140), (13, 144), (17, 148)], 3, T, H_, "back", f=.7, thin=.4)
    w.web([(16, 112), (17, 130), (17, 148)], [(21, 114), (26, 130), (22, 146)], 3, T, H_, "back", f=.5, thin=.3)
    w.relief(1.9, [[(-17, 119), (-17, 141)]], 2.4, R_, h=1); w.relief(1.9, [[(-23, 133), (-11, 133)]], 2.2, R_, h=1); w.relief(1.9, [[(-20, 133), (-17, 136.5), (-14, 133), (-17, 129.5), (-20, 133)]], 1.6, G, h=1.8)
    w.strip([(3, 108, 3), (9, 102, 4), (10, 91, 4.4), (15, 80, 3.6), (14, 68, 3)], 4, R_); w.strip([(3, 106, -2), (6, 97, -3), (4, 86, -4), (8, 74, -3), (6, 60, -3)], 3.6, "8E1420")
    return tall(w)


def phoenix_flame():
    """201. A halberd that is the bird: its wing is the axe, its neck and beak are the hook behind, its tail streams down the pole."""
    w = H(201); R_, O, Y, G, W_ = "D8401E", "F0801E", "FFD24A", "C8902E", "7A3220"
    w.shaft(8, 110, 2.5, W_, "wood", (44, 72), "4A1E16"); w.bands((42, 74), 3.8, G, 2.4); w.rod((0, 0, 0), (0, 8, 0), .3, 3.6, O, "plain", "ember", 6, 150)
    halberd_head(w, 128, R_, Y, G, 1.08, False)
    for k, (x, y, ang, l) in enumerate(((-6, 122, -105, 21), (-6, 128, -92, 23), (-6, 134, -79, 21), (-6, 139, -64, 17))):
        for z in (2.2, -2.2): w.quill((x, y), ang, l, 2.8, (O, Y)[k % 2], "FFF0A8", .8, z, "feather", 90)
    w.path([np.array((x, v, 0.)) for x, v in ((3, 126), (10, 134), (17, 134), (20, 128))], 3.6, 2.6, R_, "sheet", "neck", 8); w.ball((20.5, 126, 0), 4.2, O, "sheet", "head", rows=4)
    w.rod((22, 124, 0), (25, 114, 0), 2, .2, Y, "steel", "beak", 5)
    for s in (1, -1): w.face_([(19.4, 126, s * 4.3), (22, 126, s * 4.3), (22, 128.6, s * 4.3), (19.4, 128.6, s * 4.3)], 2, 2, "FFF6C8", "plain", (0, 0, s), "eye", 235, 0)
    for k, (ang, l) in enumerate(((48, 13), (68, 14))): w.quill((21, 129), ang, l, 1.6, (Y, O)[k], "FFF0A8", 1, 0, "crest", 170)
    for x, l, z, a in ((-3, 32, 2, -172), (3.4, 40, 1, 171), (1, 26, -3, 178)): w.quill((x, 106), a, l, 2.6, O if x < 0 else R_, Y, .9, z, "tail", 90)
    return tall(w)


def ravens_wing():
    """202. A true glaive in black steel, a few flight feathers lying flat along its back, the raven's skull at its root and the bell."""
    w = H(202); K, V_, T, L_ = "23262E", "6E86B8", "A9B4C4", "8FB4FF"
    w.shaft(6, 106, 2.4, "34333C", "steel", (44, 72), "1E2230", "cord"); w.bands((42, 74), 3.6, T, 1.8); w.rod((0, 0, 0), (0, 6, 0), .3, 3, T, "steel", "spike", 6)
    w.tube("y", 0, 100, 110, 3, 4.6, T); glaive_blade(w, 110, 68, 19, "39435C", "D6E0F4", K)
    for k, (x, y) in enumerate(((3, 128), (3.6, 139), (4.6, 150), (6, 160))):      # flight feathers standing off the back, longest at the root
        for z in (.9, -.9): w.quill((x, y + 6), 146 + k * 3, 27 - k * 3, 3.6, "2A3048" if k % 2 else "55699C", "AFC4F0", .7, z)
    w.ball((-1.5, 110, 0), 5, "D9D4C8", "stone", "skull", rows=4); w.rod((-5.5, 109.5, 0), (-16, 104.6, 0), 2.6, .3, "3A3C44", "steel", "beak", 6)
    for s in (1, -1): w.face_([(-5, 110, s * 4.4), (-2.4, 110, s * 4.9), (-2.4, 112.6, s * 4.9), (-5, 112.6, s * 4.4)], 2, 2, L_, "plain", (0, 0, s), "eye", 235, 0)
    w.path([np.array(v, float) for v in ((3, 101, 0), (10, 99, 1), (10.5, 92, 1))], .6, .6, T, "steel", "thong", 4); w.rod((10.5, 91, 1), (10.5, 82, 1), 2, 4.6, "DDE6F2", "steel", "bell", 8); w.ball((10.5, 81, 1), 1.4, T, "steel", "bell", rows=3)
    return tall(w)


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
    """204. A giant's double glaive: the same long dark blade at both ends, silver edged, feathered in its flat, on a red pole."""
    w = H(204); T, L_, D, R_ = "4A5468", "E6F0FF", "2E3446", "8E2A26"
    w.shaft(46, 134, 3, R_, "wood", (74, 106), "3A3E4C"); w.bands((56, 72, 108, 124), 4.2, "A6B4C6", 2.4)
    for s in (1, -1):
        a = len(w.q); w.tube("y", 0, 130, 142, 3.6, 5.6, "A6B4C6"); glaive_blade(w, 141, 62, 20, T, L_, D)
        for k in range(5): y = 150 + k * 7; w.relief(1.9, [[(-8, y + 5), (-2, y), (2, y + 3)]], 1, "A6B4C6", h=.6)
        w.web([(3, 142), (11, 142), (16, 135)], [(3, 151), (12, 149), (16.5, 136)], 2.6, T, L_, "hook", f=.6, thin=.6)
        if s < 0: w.q[a:] = [(*q[:3], [np.array((-v[0], 180 - v[1], v[2])) for v in q[3]], *(tuple(np.array(k) * (-1, -1, 1) if isinstance(k, np.ndarray) and k.shape == (3,) else k for k in q[4:]))) for q in w.q[a:]]
    return tall(w)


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
    """211. A short sickle on its grip with small flames off its back, and the chain with its burning coal. The chain hangs."""
    w = H(211); O, Y, R_, K, B = "E8641E", "FFD050", "B02A18", "2E2A30", "C89038"
    w.shaft(4, 72, 3.2, "6A2A1C", "wood", (14, 44), "3A1A14", "cord"); w.bands((12, 46), 4.5, B, 2.4); w.tube("y", 0, 0, 5, 2.8, 4.4, B); w.tube("y", 0, 60, 74, 3.8, 5.4, K); w.knob(76, 5.4, B, 6)
    A, E = scythe_blade(w, 76, 46, 14, O, Y, R_, rise=8, drop=26)
    for k in (2, 4, 6):
        (x, y), d = A[k], nrm((-.15, 1, 0)); q = np.array((d[1], -d[0], 0)); o = np.array((x, y, 0.)); w.plate([(0, 2.6, 0, 0), (4, 1.6, 0, 0), (9 - k * .5, .1, 0, 0)], 1.4, O, "plain", "flame", 140, lambda v, o=o, d=d, q=q: o + d * v[1] + q * v[0] + Z_ * v[2], 1, Y)
    root = np.array((0.0, -3.4, 0)); side = np.array((DOWN[1], -DOWN[0], 0)); w.ring3(root + (0, 1.6, 0), Y_, Z_, 3, 2.8, .8, K, "shaft", 6); n, p = 9, 4.8
    for k in range(n): w.ring3(root + DOWN * p * (k + .5), DOWN, side if k % 2 == 0 else Z_, p * .82, 2, .75, "6A6470" if k % 2 else "565060", "link%d" % k, 6)
    c = root + DOWN * (n * p + 7); w.ball(c, 5, O, "plain", "ball", rows=4)
    a = nrm(np.cross(DOWN, Z_))
    for t in (0, math.pi / 3, 2 * math.pi / 3): w.ring3(c, DOWN, a * math.cos(t) + Z_ * math.sin(t), 6.6, 6.6, .8, K, "ball", 8)
    w.rig = dict(root=root, step=DOWN * p, links=n, tip=c)
    return tall(w)


def nekrathuls_pact_scythe():
    """212. A clean black scythe blade with one violet crack of void in it, a horned skull for a joint, the contracts nailed to the shaft."""
    w = H(212); K, V_, L_, Z, P_ = "1C1824", "8A3CE8", "C8B0FF", "CFC2B0", "E2D2A8"
    w.shaft(8, 168, 2.6, "2A2036", "steel", (58, 88), "4A2A66"); w.bands((56, 90), 3.9, "6A5A88", 2.4); w.rod((0, 0, 0), (0, 8, 0), .3, 3.4, V_, "plain", "gem", 6, 150)
    A, E = scythe_blade(w, 176, 82, 22, K, L_, "4A3A66")
    w.relief(1.9, [[(a[0], a[1] * .62 + b[1] * .38 + (.8 if n % 2 else -.8)) for n, (a, b) in enumerate(list(zip(A, E))[1:8])]], 1.4, V_, 220, h=.7)
    w.beam("skull", (-5, 167), (5, 167), 14, 12, Z, "stone", -6); w.beam("skull", (-4, 157), (3, 157), 7, 9, "B0A290", "stone", -4.5)
    for s in (1, -1):
        for x in (-3, 2): w.face_([(x - 1.5, 166, s * 6.1), (x + 1.5, 166, s * 6.1), (x + 1.5, 169.6, s * 6.1), (x - 1.5, 168.6, s * 6.1)], 3, 3, V_, "plain", (0, 0, s), "eye", 235, 0)
        w.path([np.array(v, float) for v in ((4, 171, s * 4), (10, 176, s * 6), (17, 175, s * 7), (21, 168, s * 6))], 2.4, .3, "3A3040", "stone", "horn", 6)
    for y, z, t, h in ((132, 1, .16, 15), (118, -1, -.12, 13), (106, 1, -.2, 12)):
        o = np.array((3.4 if z > 0 else -3.2, y, z * 3.2)); q = np.array((math.cos(t), math.sin(t), 0)); d = np.array((-math.sin(t), math.cos(t), 0)); f = lambda a, b, e=0: o + q * a + d * b + Z_ * (e * z)
        for e in (1, -1): w.face_([f(-5, -h / 2), f(5, -h / 2 + 3), f(5, h / 2), f(-5, h / 2)], int(h), 10, P_, "plain", (0, 0, e), "pact", 0, 0)
        for l in range(3): w.face_([f(-3.4, h / 2 - 3.6 - l * 2.6, .1), f(3.4, h / 2 - 3.6 - l * 2.6, .1), f(3.4, h / 2 - 2.6 - l * 2.6, .1), f(-3.4, h / 2 - 2.6 - l * 2.6, .1)], 1, 6, "5A4632", "plain", (0, 0, z), "pact", 0, 0)
        w.rod(f(0, h / 2 - 1.4, -.6), f(0, h / 2 - 1.4, 1), 1, 1, V_, "plain", "nail", 4, 200)
    return tall(w)


def the_last_horseman():
    """213. A clean dark scythe blade with violet fire along its back, a pale horse skull holding it, a bone shaft with gold rings."""
    w = H(213); Z, V_, L_, G, D = "DCD4C4", "6A2AB0", "D8A8FF", "C89A3E", "3A1C5C"
    w.shaft(8, 160, 2.6, Z, "stone", (56, 86), "3A2450"); w.bands((54, 88, 112, 116), 4, G, 2.2); w.knob(102, 5, G, 9); w.rod((0, 0, 0), (0, 8, 0), .3, 3.4, V_, "steel", "spike", 6)
    A, E = scythe_blade(w, 174, 80, 21, D, L_, V_)
    w.relief(1.9, [[(a[0], a[1] * .55 + b[1] * .45) for a, b in list(zip(A, E))[1:7]]], 1.1, G, h=.7)
    for k in (2, 3, 4, 5, 6):
        (x, y), d = A[k], nrm((.5, .85, 0)); l = 13 - k; q = np.array((d[1], -d[0], 0)); o = np.array((x, y, 0.)); w.plate([(0, 3, 0, 0), (l * .5, 2, 0, 0), (l, .1, 0, 0)], 1.4, V_, "plain", "fire", 170, lambda v, o=o, d=d, q=q: o + d * v[1] + q * v[0] + Z_ * v[2], 1, L_)
    for (x0, y0, a), (x1, y1, b), c in (((10, 172, 6.4), (1, 170, 7), Z), ((1, 170, 7), (-8, 162, 4.6), Z), ((-8, 162, 4.6), (-14, 154, 3.4), Z), ((0, 162, 3), (-10, 151, 2), "B8AE9C")): w.rod((x0, y0, 0), (x1, y1, 0), a, b, c, "stone", "skull", 8)
    for s in (1, -1):
        w.rod((-1, 171, s * 5.6), (-1, 171, s * 7.4), 2.3, 2.1, "1C1026", "plain", "eye", 6); w.rod((-1, 171, s * 7.2), (-1, 171, s * 7.7), 1.1, 1.1, L_, "plain", "eye", 6, 235); w.rod((8, 176, s * 3), (11.4, 183, s * 4), 1.8, .4, Z, "stone", "ear", 5)
    return tall(w)


def vassal_scythe():
    """214. The vassal weapon: one clean silver blade with its gold back and violet rune band, the eight-sided gear and jewel, a long sash."""
    w = H(214); W_, G, J, R_ = "DDE0E8", "D8A840", "F060FF", "7A2438"
    w.shaft(10, 150, 2.9, "302E3E", "steel", (54, 86), R_); w.bands((52, 88, 120), 4.2, G, 2.6); w.tube("y", 0, 0, 10, .4, 4.2, G); [w.rod((s * 3, 9, 0), (s * 11, 7, 0), 2, .4, G, "steel", "cross", 5) for s in (-1, 1)]
    c = 164; w.tube("y", 0, 146, 156, 3.4, 6, G)
    A, E = scythe_blade(w, c + 11, 84, 22, W_, "FFFFFF", G, x0=-2)
    mid = [(a[0], a[1] * .6 + b[1] * .4) for a, b in list(zip(A, E))[1:8]]
    w.relief(1.9, [mid], 3, "2E2A5A", h=.6); w.relief(2.5, [mid], 1, J, 215, h=.5)
    w.rod((0, c, -5.4), (0, c, 5.4), 11, 11, G, "steel", "hub", 8); w.rod((0, c, -6.2), (0, c, 6.2), 7.6, 7.6, "2E2A5A", "steel", "hub", 8); w.rod((0, c, -8), (0, c, 8), 4.4, 4.4, J, "plain", "jewel", 6, 220)
    for k in range(8): t = math.pi / 4 * k; e = np.array((math.cos(t), math.sin(t), 0)); w.rod(np.array((0, c, 0)) + e * 9.6, np.array((0, c, 0)) + e * 13.4, 2.4, 1.7, "A87A24", "steel", "tooth", 4)
    w.strip([(3, 150, 3.4), (9, 144, 4.4), (9.5, 132, 5), (14, 120, 4), (13, 107, 3)], 4.4, "5A3AA0"); w.strip([(-3, 148, 3.4), (-7, 140, 4), (-6, 129, 4.6), (-10, 118, 4)], 3.6, "42287C")
    return tall(w)


R = dict(aurliels_seraph_halberd=aurliels_seraph_halberd, dead_blade=dead_blade, dragoons_halberd=dragoons_halberd, overprotective_halberd=overprotective_halberd, phoenix_flame=phoenix_flame, ravens_wing=ravens_wing, seraph_wing_halberd=seraph_wing_halberd, silver_wind_mountain_glaive=silver_wind_mountain_glaive, sun_gift=sun_gift, leviathans_crown_trident=leviathans_crown_trident, otherworld_trident=otherworld_trident, efreetis_kusarigama=efreetis_kusarigama, nekrathuls_pact_scythe=nekrathuls_pact_scythe, the_last_horseman=the_last_horseman, vassal_scythe=vassal_scythe)
# a real halberd is 1.8 to 2.2 m, a glaive about 2.2 m, a war scythe 2 m; the cloud giant's glaive is nearly 12 feet (its card)
LORE = dict(aurliels_seraph_halberd=2.2, dead_blade=2.3, dragoons_halberd=2.3, overprotective_halberd=2.1, phoenix_flame=2.1, ravens_wing=2.2, seraph_wing_halberd=2.2, silver_wind_mountain_glaive=3.2, sun_gift=2.6, leviathans_crown_trident=2.2, otherworld_trident=2.0, efreetis_kusarigama=1.0, nekrathuls_pact_scythe=2.4, the_last_horseman=2.3, vassal_scythe=2.2)
NUMBER = dict(zip(R, (196, 197, 198, 200, 201, 202, 203, 204, 205, 206, 207, 211, 212, 213, 214)))
