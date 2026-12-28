"""Numbers 177, 182, 184 to 190, 192, 193 and 195 (owner, 2026-12-28: "start on the next weapons while we wait"): a PREVIEW until the owner's yes.
The first remake gave these one shaft and nearly one blade; here every one has its own head, shaft and end piece, and keeps what its original was known by.
Look: python -B maces.py <model dir> <sheet.png> --poles [--hand]"""
from maces2 import *

X_, Y_, Z_ = np.eye(3)


class S(N):
    def edge(self, rows, c, lip, part="blade", glow=0, th=1.0):
        """A ridged blade: rows = (y, middle x, half width, half depth), a light strip along both edges."""
        for (y0, x0, a0, d0), (y1, x1, a1, d1) in zip(rows, rows[1:]):
            h = max(1, int(round(abs(y1 - y0))))
            for s in (-1, 1):
                for o in (-1, 1):
                    V = lambda y, x, a, d, f: np.array((x + s * a * f, y, o * d * (1 - f)))
                    n = nrm((s * (d0 + d1 + .2), 0, o * (a0 + a1 + .2)))
                    for f0, f1, k in ((0, .68, c), (.68, 1, lip)): self.face_([V(y0, x0, a0, d0, f0), V(y0, x0, a0, d0, f1), V(y1, x1, a1, d1, f1), V(y1, x1, a1, d1, f0)], h, max(1, int(round(max(a0, a1) * (f1 - f0)))), k, "sheet" if k == c else "plain", n, part, glow if k == lip else 0, 0)
        y, x, a, d = rows[0]
        if a > .5: self.face_([(x - a, y, 0), (x, y, -d), (x + a, y, 0), (x, y, d)], 2, max(2, int(2 * a)), lip, "plain", (0, -1, 0), part, 0, 0)

    def path(self, P, r0, r1, c, kind="steel", part="shaft", n=6, glow=0):
        for k, (a, b) in enumerate(zip(P, P[1:])): m = len(P) - 1; self.rod(a, b, r0 + (r1 - r0) * k / m, r0 + (r1 - r0) * (k + 1) / m, c, kind, part, n, glow, caps=k in (0, m - 1))

    def coil(self, y0, y1, r, turns, wire, c, kind="plain", part="coil", glow=0, step=8):
        n = int(turns * step); self.path([np.array((r * math.cos(2 * math.pi * k / step), y0 + (y1 - y0) * k / n, r * math.sin(2 * math.pi * k / step))) for k in range(n + 1)], wire, wire, c, kind, part, 4, glow)

    def tuft(self, y, r, n, l, wd, cols, down=True, flare=.45):
        """Hair, reeds or feathers round the shaft."""
        for k in range(n):
            t = 2 * math.pi * k / n; e, q = np.array((math.cos(t), 0, math.sin(t))), np.array((-math.sin(t), 0, math.cos(t))); d = nrm(e * flare - Y_ if down else e * flare + Y_); g = l * (1, .78, .9)[k % 3]; o = Y_ * y + e * r
            self.plate([(0, wd * .7, 0, 0), (g * .55, wd, 0, 0), (g, wd * .15, 0, 0)], .7, cols[k % len(cols)], "plain", "tuft", 0, lambda v, d=d, q=q, e=e, o=o: o + d * v[1] + q * v[0] + e * v[2], 1)


def stick_of_youth():
    """177. To grown-ups a plain stick: a crooked branch with a fork, one broken twig and one with two young leaves; only the small carved marks shine."""
    w = S(177); B, D, L_, G = "8A5A30", "5E3A1E", "D8B07C", "7ED957"
    P = [(0, 2), (2, 16), (-.6, 32), (1.8, 48), (.4, 62), (3, 74)]; w.limb(P, [4.4, 3.8, 4, 4.3, 4.6, 4.2], B, "bark"); w.rod((0, 0, 0), (0, 2, 0), 3.4, 4.4, L_, "wood"); w.hold(10, 30)
    w.path([np.array(v, float) for v in ((3, 73, 0), (9, 82, 1), (10, 92, 2), (14, 101, 2))], 3.5, 1.8, B, "bark", "fork"); w.path([np.array(v, float) for v in ((2.6, 72, 0), (-3, 82, -1), (-4, 90, -1))], 3.3, 2.5, B, "bark", "fork"); w.rod((-4, 90, -1), (-4.3, 91.4, -1), 2.5, 2.1, L_, "wood", "fork", 6)
    w.rod((14, 101, 2), (14.4, 102, 2), 1.8, 1.4, L_, "wood", "fork", 6); w.rod((0, 40, 0), (-8, 45, 2), 2.2, 1.6, B, "bark", "twig", 6); w.rod((-8, 45, 2), (-9, 45.6, 2), 1.6, 1.3, L_, "wood", "twig", 6)
    w.path([np.array(v, float) for v in ((3, 56, 0), (10, 62, -2), (13, 70, -3))], 1.6, .8, D, "bark", "twig", 5)
    for o, d in (((13, 70, -3), (.35, .9, -.2)), ((11, 64.6, -2.4), (.95, .1, -.3))):
        o, d = np.array(o, float), nrm(d); q = nrm(np.cross(d, (0, 0, 1))); z = np.cross(q, d); w.plate([(0, .5, 0, 0), (4, 3.2, 0, .6), (8, 2.8, 0, .6), (12.5, .3, 0, 0)], .8, "5FA83C", "plain", "leaf", 0, lambda v, o=o, d=d, q=q, z=z: o + d * v[1] + q * v[0] + z * v[2], 2, "7CC850")
    for y, l in ((54, [(-1.6, 0), (0, 3.4), (1.6, 0)]), (60, [(-1.6, 0), (1.6, 3)]), (60, [(1.6, 0), (-1.6, 3)])): w.relief(4.2, [[(x + 1, y + v) for x, v in l]], 1, G, 200)
    return w, 102


def bone_lance():
    """182. A long, bare splinter of grave bone, split from one great bone and bound into a black shaft; vertebrae under it, a knuckle at the end."""
    w = S(182); Z, D, K, C = "DDD2B4", "A89870", "3C332C", "6E5A3E"
    for s in (-1, 1): w.ball((s * 2.6, 3.2, 0), 4, Z, "stone", "butt", rows=3)
    w.rod((0, 4, 0), (0, 14, 0), 2.3, 2.6, Z, "stone"); w.tube("y", 0, 13, 112, 2.3, 2.5, K, "wood"); w.hold(44, 76); w.tube("y", 0, 46, 74, 3, 3, C, "cord", "grip"); w.tube("y", 0, 14, 19, 3.2, 3.2, C, "cord", "band")
    for k in range(4):                                                        # vertebrae threaded on the shaft
        y = 90 + k * 7; w.rod((0, y, 0), (0, y + 4.6, 0), 4.6 - k * .2, 4.6 - k * .2, Z, "stone", "spine"); 
        for t in (0, 2.1, 4.2): e = np.array((math.cos(t), .35, math.sin(t))); w.rod(Y_ * (y + 2) + e * 3.6, Y_ * (y + 2) + e * 8, 1.4, .5, D, "stone", "spine", 4)
    w.edge([(116, 0, 5.4, 3.2), (124, -.8, 6.4, 3.4), (136, .6, 5.6, 3), (150, 1.6, 4.4, 2.4), (164, 1.2, 2.8, 1.5), (176, 2.4, .3, .2)], Z, "F4ECD2")
    w.edge([(128, -5, .4, .8), (136, -5.6, 1.8, 1.2), (146, -6.4, .2, .2)], D, Z)       # where it split
    for y in (117, 121.5): w.tube("y", 0, y, y + 3, 6.2, 6.2, C, "cord", "band")
    w.relief(1.6, [[(-1, 128), (.6, 137), (-.2, 143), (1.4, 152)]], .9, "7A6A48", h=1.6)
    return w, 176


def deepwatch_harpoon():
    """184. A whaler's harpoon: a heavy oak staff, a long bare iron, a two-winged head with real barbs, and a line of brine-silver coiled below it that ends in a float."""
    w = S(184); I, H, O, T, L_ = "5E8890", "C6ECEC", "4E4438", "2A5E68", "C8E6EA"
    w.tube("y", 0, 5, 92, 3.8, 3.4, O, "wood"); w.hold(34, 66); w.tube("y", 0, 36, 64, 4.2, 4.2, T, "cord", "grip"); w.tube("y", 0, 0, 6, 3, 4.6, I); w.ring3((0, -2.6, 0), X_, Y_, 3.4, 3.4, .9, H, "eye", 8)
    w.tube("y", 0, 86, 98, 4.6, 3, I); w.bands((86, 92), 5, H, 1.8); w.tube("y", 0, 98, 132, 1.7, 1.6, I)
    w.edge([(130, 0, 3, 2), (140, 0, 5, 2.4), (150, 0, 3.4, 1.8), (160, 0, .3, .2)], I, H, glow=90)
    for s in (-1, 1): w.edge([(120, s * 12, .3, .3), (126, s * 9.6, 2, 1.1), (134, s * 5.4, 3, 1.8), (141, s * 2.4, 2, 1.6)], I, H, "barb", 90)
    w.rod((0, 128, -3), (0, 128, 3), 1.4, 1.4, H, "steel", "pin", 6)
    w.coil(66, 84, 4.9, 5, .8, L_, part="line"); w.path([np.array(v, float) for v in ((4.9, 84, 0), (6.5, 96, 1), (4.5, 108, 2), (2, 118, 1.6))], .8, .8, L_, "plain", "line", 4)
    w.path([np.array(v, float) for v in ((4.9, 66, 0), (9.5, 60, 1), (10.5, 50, 2), (9, 41, 2))], .8, .8, L_, "plain", "line", 4); w.ball((9, 36, 2), 4.4, "3FA8A0", "plain", "float", 130, 4); w.ring3((9, 36, 2), X_, Z_, 4.7, 4.7, .7, I, "float", 6)
    for y in (26, 30): w.relief(3.5, [[(-1.8, y), (0, y + 1.6), (1.8, y)]], .9, "7FF0E4", 200)
    return w, 163


def direwolf_fang_spear():
    """185. One great curved fang, set in dark gum and sinew on a rough ash pole; a thick wolf ruff under it and two small teeth on a thong."""
    w = S(185); F_, D, W_, A_ = "F0E8D2", "BCAA84", "8A6A44", "6A6E78"
    P = [(0, 2), (.8, 26), (-.6, 58), (.6, 88), (0, 108)]; w.limb(P, [2.8, 2.7, 2.8, 2.7, 2.6], W_, "bark"); w.rod((0, 0, 0), (0, 2, 0), 2, 2.8, "D8B888", "wood"); w.hold(38, 70); w.tube("y", 0, 42, 68, 3.3, 3.3, "4E4A50", "cord", "grip")
    w.tube("y", 0, 102, 112, 3.4, 5.4, "4A3626", "bark", "socket"); w.tube("y", 0, 104, 108, 5.4, 5.4, "D8C8A0", "cord", "band")
    c = [(0, 110), (-1.4, 120), (-1.2, 131), (1.8, 142), (7, 152), (13.5, 159)]; r = [5.2, 5, 4.3, 3.3, 1.9, .3]                                        # a fang is round and bends one way
    for k, (a, b) in enumerate(zip(c, c[1:])): w.rod((*a, 0), (*b, 0), r[k], r[k + 1], F_ if k else D, "sheet", "fang", 8, caps=False)
    w.tuft(105, 4.6, 12, 17, 2.8, ("7C828E", "A4AAB4", "5A5E68")); w.tuft(110, 4.4, 9, 12, 2.6, ("C2C6CC", "9298A2", "7C828E"), flare=.8)
    w.path([np.array(v, float) for v in ((3, 90, 0), (8, 85, 1), (8.6, 78, 1))], .6, .6, "4A3626", "plain", "thong", 4); w.rod((8.6, 78, 1), (9.4, 69, 1), 1.9, .2, F_, "plain", "tooth", 6)
    w.path([np.array(v, float) for v in ((3, 90, 0), (5.4, 82, 3), (5.4, 73, 3))], .6, .6, "4A3626", "plain", "thong", 4); w.rod((5.4, 73, 3), (4.8, 65.5, 3), 1.7, .2, D, "plain", "tooth", 6)
    return w, 159


def elders_spear():
    """186. The scarred spearwoman's: a wide dark leaf with a crack of dull red in it and a notch in one edge, a mended shaft, a loop of chain, a torn ribbon."""
    w = S(186); K, H, R_, W_, L_ = "2E2C34", "787480", "D8402E", "3E2C26", "6A6670"
    w.tube("y", 0, 14, 108, 2.5, 2.6, W_, "wood"); w.tube("y", 0, 8, 16, 3.4, 3.4, K); w.rod((0, 0, 0), (0, 8, 0), .3, 3, K); w.hold(44, 78); w.tube("y", 0, 46, 76, 3.2, 3.2, "5A2A26", "wrap", "grip")
    for t in (0, 2.1, 4.2): e = np.array((math.cos(t), 0, math.sin(t))); w.rod(e * 3 + Y_ * 24, e * 3 + Y_ * 40, 1, 1, "7A5A3C", "wood", "splint", 4)             # splints over the old break
    for y in (26, 32, 38): w.tube("y", 0, y - 1.2, y + 1.2, 4.2, 4.2, "B8A888", "cord", "band")
    w.tube("y", 0, 100, 114, 3.2, 4.2, K); w.bands((101, 113), 4.6, L_, 2)
    w.edge([(113, 0, 3, 2.4), (120, 0, 8.2, 2.8), (128, 0, 9.4, 2.8), (134, .4, 8.6, 2.6), (137, 1.2, 7.4, 2.5), (140, .2, 7.8, 2.3), (152, 0, 4.6, 1.7), (164, 0, .3, .2)], K, H)
    w.relief(2.1, [[(0, 117), (-1.4, 125), (1.2, 132), (-.6, 140), (.6, 149), (0, 156)]], 1.5, R_, 215, h=1)
    p = [np.array((4 + 9 * math.sin(u), 103 - 22 * math.sin(u) ** 1.5 + 0 * u, 5.5 * math.cos(u))) for u in np.linspace(0, math.pi, 11)]
    for k, (a, b) in enumerate(zip(p, p[1:])): d = nrm(b - a); s = nrm(np.cross(d, Z_ if k % 2 else X_)); w.ring3((a + b) / 2, d, s, np.linalg.norm(b - a) * .7, 2.1, .6, "8C8894", "chain", 6)
    w.strip([(-3, 106, 2), (-9, 101, 3), (-10.5, 91, 3.6), (-15, 82, 3)], 4.4, "9A2A24"); w.strip([(-3, 103, 1), (-6.5, 95, .4), (-6, 84, -.6), (-9, 74, -1)], 3.6, "6E1C1C")
    return w, 164


def gae_bolg_heartseeker():
    """187. The sea beast's own bone, not a forged spear: a twisted, ridged crimson shaft that grows into one long needle, with rows of thorns lying backwards along it."""
    w = S(187); R_, D, H = "A81E34", "5C0E20", "FF5A6E"
    P = [np.array((.9 * math.sin(k * .9), 10 + k * 10, .9 * math.cos(k * .9))) for k in range(11)]; w.path(P, 2.4, 2.9, D, "bark", "shaft", 6); w.hold(42, 74)
    for t in (0, math.pi):                                                    # two strands wound round the core
        n = 44; w.path([np.array((2.9 * math.cos(t + k * .5), 8 + k * 2.35, 2.9 * math.sin(t + k * .5))) for k in range(n)], 1.2, 1.3, R_, "plain", "strand", 4)
    w.rod((0, 12, 0), (0, 0, 0), 3.4, .3, R_, "steel", "butt", 6)
    for t in (0, 2.1, 4.2): e = np.array((math.cos(t), 0, math.sin(t))); w.rod(e * 2 + Y_ * 8, e * 7 + Y_ * 15, 1.4, .2, D, "steel", "butt", 4)
    w.rod((0, 108, 0), (0, 122, 0), 3.6, 4.4, R_, "steel", "blade", 6); w.rod((0, 122, 0), (0, 150, 0), 4.4, 2.7, R_, "steel", "blade", 6, caps=False); w.rod((0, 150, 0), (0, 178, 0), 2.7, .2, R_, "steel", "blade", 6)
    for k in range(6):                                                        # thorns: in, and never out again
        for m in range(3):
            t = 2 * math.pi * m / 3 + k * math.pi / 3; e = np.array((math.cos(t), 0, math.sin(t))); y = 116 + k * 9; r = float(np.interp(y, (108, 122, 150, 178), (3.6, 4.4, 2.7, .2))); l = 9.5 - k * .9
            w.rod(e * r * .6 + Y_ * y, e * (r + l * .55) + Y_ * (y - l * .55), 1.7, 1.1, R_, "steel", "thorn", 4, caps=False); w.rod(e * (r + l * .55) + Y_ * (y - l * .55), e * (r + l * .62) + Y_ * (y - l * 1.35), 1.1, .15, H, "plain", "thorn", 4, 110, caps=False)
    for s in (1, -1): w.relief(3.4, [[(0, 124), (0, 142)]], 1, H, 220, h=1)
    return w, 178


def gungnir_the_unerring():
    """188. A king's Viking spear: a long pattern blade with the oath runes down its middle, two raven heads for wings, an ash shaft with a carved gold serpent."""
    w = S(188); T, H, G, A_, B = "8C98AC", "EAF2FC", "D8A43C", "6A5038", "8FE0FF"
    w.tube("y", 0, 10, 112, 2.6, 2.7, A_, "wood"); w.hold(46, 78); w.tube("y", 0, 48, 76, 3.2, 3.2, "2C3E6A", "cord", "grip"); w.bands((47, 77), 3.9, G, 2.2)
    w.tube("y", 0, 4, 11, 3.6, 3.4, G); w.tube("y", 0, 0, 4, 1.6, 3.6, G); w.coil(14, 44, 3.1, 2.5, 1, G, "steel", "serpent"); w.coil(80, 102, 3.1, 2, 1, G, "steel", "serpent")
    w.tube("y", 0, 104, 122, 3.3, 4.6, G); w.bands((105, 112, 121), 5, "8A6420", 1.8)
    for s in (-1, 1):                                                        # raven heads: brow, long beak, a lit eye
        w.beam("raven", (s * 3, 116), (s * 11, 119), 5, 4.4, "2E3444", "steel", -2.2, 7); w.beam("raven", (s * 11, 119.4), (s * 15, 118.6), 6.4, 4.4, "2E3444", "steel", -2.2, 4); w.beam("beak", (s * 15, 118.4), (s * 22, 114.6), 3.6, 2.6, G, "steel", -1.3, .5)
        w.relief(2.2, [[(s * 11.2, 120.2), (s * 12.8, 120.2)]], 1.6, B, 235, h=.7)
    w.edge([(121, 0, 4, 2.8), (127, 0, 8, 3), (134, 0, 8.6, 3), (152, 0, 6.4, 2.4), (168, 0, 3.6, 1.5), (180, 0, .3, .2)], T, H)
    for y, l in ((128, ((0, 0), (0, 6), (2.4, 4.2), (0, 2.6))), (136, ((-1.8, 0), (0, 3), (-1.8, 6))), (136, ((1.8, 0), (0, 3), (1.8, 6))), (144, ((0, 0), (0, 6))), (144, ((-1.8, 4), (0, 6), (1.8, 4))), (152, ((-1.4, 0), (1.4, 2.6), (-1.4, 5)))): w.relief(2.5 if y < 150 else 2, [[(x, y + v) for x, v in l]], .95, B, 235, h=.9)
    return w, 180


def legendary_spear():
    """189. A hero's partisan: a long silver blade between two ram's-horn curls, a blue star stone in its heart, a white and blue horse-hair plume."""
    w = S(189); T, H, B, O, G = "A8B4C8", "F2F8FF", "4A8CFF", "7A5636", "D8DEE8"
    w.tube("y", 0, 12, 110, 2.5, 2.6, O, "wood"); w.hold(46, 78); w.tube("y", 0, 48, 76, 3.2, 3.2, "2E4E8A", "wrap", "grip"); w.bands((47, 77), 4, G, 2.4); w.tube("y", 0, 6, 13, 3.8, 3.2, G); w.rod((0, 0, 0), (0, 6, 0), .4, 3.8, B, "plain", "gem", 6, 190)
    w.tube("y", 0, 104, 118, 3, 5, G); w.bands((105,), 4.2, B, 2)
    w.tuft(107, 3.6, 12, 21, 1.9, ("F4F6FA", "F4F6FA", "3A6AC8"), flare=.28)
    for s in (-1, 1):                                                        # the two curls of the old one
        P = [np.array((s * (4 + 7.5 - 7.5 * math.cos(u) * (1 - u / 9)), 118 + 7.5 * math.sin(u) * (1 - u / 9), 0)) for u in np.linspace(0, 5.0, 11)]; w.path(P, 2.3, .8, T, "steel", "curl", 6)
    w.edge([(117, 0, 5.4, 3), (126, 0, 6, 3), (133, 0, 8, 2.8), (150, 0, 5.4, 2.1), (166, 0, 2.8, 1.3), (178, 0, .3, .2)], T, H, glow=60)
    w.rod((0, 126, -3.9), (0, 126, 3.9), 3.6, 3.6, G, "steel", "seat", 8); w.rod((0, 126, -4.8), (0, 126, 4.8), 2.4, 2.4, B, "plain", "gem", 6, 235); w.relief(2.2, [[(0, 132), (0, 158)]], 1.1, "7FB4FF", 170, h=.9)
    return w, 178


def lizardman_scouts_spear():
    """190. What a marsh has to offer: a jointed bamboo pole, a chipped orange stone tip lashed on with reed, a skirt of rushes, a strip of scaled hide."""
    w = S(190); B, D, F_, R_ = "7E9A48", "56702E", "C87A3A", "C8B878"
    ys = [0, 19, 39, 58, 77, 95, 110]
    for k, (a, b) in enumerate(zip(ys, ys[1:])): r = 3.2 - k * .12; w.tube("y", 0, a + 1, b - 1, r, r, B if k % 2 else "8AA850", "wood"); w.tube("y", 0, b - 1.3, b + 1.3, r + .8, r + .8, D)
    w.tube("y", 0, 0, 1.4, 3, 3.2, "D8D09A", "wood"); w.hold(40, 74); w.tube("y", 0, 60, 75, 3.5, 3.5, "3E6A58", "sheet", "grip"); w.tube("y", 0, 41, 56, 3.5, 3.5, "3E6A58", "sheet", "grip")
    for y in (44, 49, 54, 63, 68, 73):
        for s in (1, -1): w.relief(3.4, [[(-1.8, y), (0, y - 2), (1.8, y)]], 1.1, "78B090", h=.7)      # scales
    w.path([np.array(v, float) for v in ((2, 86, 0), (9, 91, 2), (15, 98, 3))], .8, .5, D, "plain", "shoot", 4); w.plate([(0, .5, 0, 0), (6, 2, 0, 0), (13, .2, 0, 0)], .6, "9CC458", "plain", "shoot", 0, lambda v: np.array((13, 95, 3.)) + nrm((.5, .8, .1)) * v[1] + nrm((.8, -.5, 0)) * v[0] + Z_ * v[2], 2)
    w.tuft(109, 3.8, 11, 19, 1.7, ("A8B85A", "C8B878", "7E9A48"), flare=.34)
    w.edge([(110, 0, 3, 2.6), (116, .4, 6.6, 3), (120, -.5, 6.2, 2.8), (125, .7, 6.8, 2.7), (130, -.3, 5.4, 2.4), (136, .5, 4.6, 2), (142, -.2, 2.6, 1.4), (149, .4, .3, .2)], F_, "F0B070")
    for a, b in (((-4.6, 110), (4.6, 117)), ((4.6, 110), (-4.6, 117))): w.relief(2.9, [[a, b]], 1.9, R_, h=1, kind="cord")
    w.tube("y", 0, 106, 111, 4.2, 4.2, R_, "cord", "band")
    return w, 149


def rift_breaker():
    """192. The crystal never touches the shaft: a broken violet tip floats in an open claw of dark metal over a torn hole in the air, its splinters around it; a ring at the end."""
    w = S(192); C, H, K, P_ = "C04CF0", "F6C8FF", "3A2C52", "7A4AC0"
    w.tube("y", 0, 12, 106, 2.3, 2.5, K, "steel"); w.hold(46, 78); w.tube("y", 0, 48, 76, 3, 3, "4A3A78", "wrap", "grip"); w.bands((47, 77), 3.7, P_, 2); w.ring3((0, 5.4, 0), X_, Y_, 7, 7, 1.3, P_, "ring", 10); w.ring3((0, 5.4, 0), X_, Y_, 4.2, 4.2, .6, C, "ring", 8, "plain")
    for k, (y, t) in enumerate(((86, .5), (92, 1.6), (98, 2.7))): e = np.array((math.cos(t), 0, math.sin(t))); w.rod(e * 2 + Y_ * y, e * 5 + Y_ * (y + 6), 1.4, .3, C, "plain", "shard", 4, 180)
    w.tube("y", 0, 102, 110, 3, 5.4, K)
    for m in range(4):                                                        # the claw
        t = math.pi / 4 + m * math.pi / 2; e = np.array((math.cos(t), 0, math.sin(t))); w.path([e * r + Y_ * y for r, y in ((4, 107), (9.6, 113), (11, 122), (7.6, 131))], 2, .5, P_, "steel", "claw", 5)
    w.ring3((0, 113, 0), X_, Z_, 5.6, 5.6, .7, H, "rift", 8, "plain"); w.rod((0, 112.6, 0), (0, 113.4, 0), 5, 5, "12061E", "plain", "rift", 8)
    for p, q, u, v, c, g in (((0, 117, 0), (0, 127, 0), .4, 5.4, "7A2AB0", 90), ((0, 127, 0), (.6, 139, 0), 5.4, 4.6, "A03CD8", 80), ((2.2, 141.5, .4), (3.2, 149, .4), 4.2, 3, "A03CD8", 80), ((3.2, 149, .4), (4.4, 166, .4), 3, .2, "D88CF8", 110)): w.rod(p, q, u, v, c, "steel", "crystal", 6, g)       # snapped, and a step to the side
    for s in (1, -1): w.path([np.array((x, y, s * z)) for x, y, z in ((.4, 121, 3), (-1, 129, 5), (1.4, 138, 4.4))], .7, .5, H, "plain", "vein", 4, 235)
    for x, y, z, l in ((-9, 136, 2, 7), (10, 142, -3, 6), (-6, 149, -4, 5), (9, 129, 5, 4.5), (-3, 158, 3, 4)): c = np.array((x, y, z), float); d = nrm((x * .06, 1, 0)); w.rod(c, c + d * l * .4, .2, 1.5, H, "plain", "shard", 4, 225); w.rod(c + d * l * .4, c + d * l, 1.5, .1, H, "plain", "shard", 4, 225)
    return w, 166


def valkarins_stormlance():
    """193. A rider's lance: a long cone wound with lightning coils, swept fins at its root, a bell guard for the hand, a counterweight behind it."""
    w = S(193); T, N_, H, L_ = "6E80A8", "34446E", "D4E0F4", "9AE4FF"
    w.tube("y", 0, 0, 3, 2.6, 5, N_); w.tube("y", 0, 3, 9, 5, 5, T); w.tube("y", 0, 9, 14, 5, 2.8, N_); w.tube("y", 0, 14, 60, 2.8, 2.8, N_, "steel"); w.hold(26, 54); w.tube("y", 0, 26, 54, 3.4, 3.4, "50382E", "cord", "grip")
    w.tube("y", 0, 58, 62, 3.4, 13, H, part="guard"); w.tube("y", 0, 62, 64.5, 13, 12, T, part="guard"); w.tube("y", 0, 64.5, 74, 7, 8.2, N_)
    w.tube("y", 0, 74, 104, 8, 5.9, T, "sheet", caps=False, part="cone"); w.tube("y", 0, 104, 134, 5.9, 3.7, H, "sheet", caps=False, part="cone"); w.tube("y", 0, 134, 158, 3.7, 1.8, T, "sheet", caps=False, part="cone"); w.rod((0, 158, 0), (0, 174, 0), 2.4, .2, H, "steel", "tip", 8)
    n = 52; R = lambda y: float(np.interp(y, (74, 104, 134, 158), (8, 5.9, 3.7, 1.8))) + .7
    w.path([np.array((R(y) * math.cos(k * .7), y, R(y) * math.sin(k * .7))) for k, y in ((k, 78 + k * 1.45) for k in range(n))], .95, .7, L_, "plain", "coil", 4, 225)
    for m in range(3):
        t = 2 * math.pi * m / 3 + .5; e = np.array((math.cos(t), 0, math.sin(t))); q = np.cross(e, Y_)
        w.plate([(0, 1, 0, 0), (9, 3.6, 0, 0), (17, 3, 0, 0), (27, .3, 0, 0)], 1.6, H, "steel", "fin", 0, lambda v, e=e, q=q: Y_ * 92 + e * 6 + nrm(e * .62 - Y_) * v[1] + nrm(e + Y_ * .62) * v[0] + q * v[2], 2, L_)
    for y in (18, 21.5): w.tube("y", 0, y - .9, y + .9, 3.6, 3.6, L_, "plain", "band", 190)
    return w, 174


def zephyrs_sigh():
    """195. A blade that lets the wind through: two green leaf halves with a gap between them, a gold crescent, a breeze that winds up the white shaft, two long feathers."""
    w = S(195); G, D, L_, O, W_ = "6CC89C", "2E7A5C", "D8FFE8", "D8AC4A", "E6EADF"
    w.tube("y", 0, 10, 100, 2.4, 2.5, W_, "wood"); w.hold(42, 72); w.tube("y", 0, 44, 70, 3.1, 3.1, D, "wrap", "grip"); w.bands((43, 71), 3.8, O, 2)
    w.tube("y", 0, 6, 11, 3.4, 2.8, O); w.plate([(-9, .3, 0, 0), (-4, 3, 0, 0), (1, 3.6, 0, 0), (6, 1.4, 0, 0)], 1.8, G, "steel", "butt", cols=2)
    w.coil(74, 98, 4.6, 2.2, .7, L_, "plain", "breeze", 200); w.coil(14, 38, 4.4, 2, .6, L_, "plain", "breeze", 180)
    w.tube("y", 0, 94, 106, 3, 4.4, O)
    for s in (-1, 1):
        w.path([np.array((s * x, y, 0.)) for x, y in ((2, 104), (9, 105), (15, 110), (17, 118))], 2.2, .4, O, "steel", "crescent", 6)
        w.edge([(105, s * 2.8, 1.2, 1.2), (114, s * 5.6, 3.2, 1.7), (124, s * 6.8, 3.8, 1.8), (136, s * 5.4, 3.4, 1.5), (147, s * 3.2, 2.4, 1.1), (157, s * 1, .9, .6)], G, L_, glow=110)
    w.edge([(154, 0, 1.6, .9), (158, 0, 1.4, .8), (166, 0, .2, .2)], G, L_, glow=110); w.ball((0, 112, 0), 2.6, L_, "plain", "pearl", 230, 4); w.rod((0, 104, 0), (0, 110, 0), 1.5, 1.2, O, "steel", "stem", 6)
    for s, l, z in ((1, 24, 1.6), (-1, 18, -1.6)):
        d = nrm((s * .3, -1, z * .06)); q = nrm(np.cross(d, Z_)); o = np.array((s * 3.0, 99, z)); w.plate([(0, .5, 0, 0), (l * .35, 2.3, 0, .4), (l * .8, 2, 0, .4), (l, .2, 0, 0)], .7, "BFEFD6", "plain", "feather", 0, lambda v, o=o, d=d, q=q: o + d * v[1] + q * v[0] + Z_ * v[2], 2, G)
    return w, 175


R = dict(stick_of_youth=stick_of_youth, bone_lance=bone_lance, deepwatch_harpoon=deepwatch_harpoon, direwolf_fang_spear=direwolf_fang_spear, elders_spear=elders_spear, gae_bolg_heartseeker=gae_bolg_heartseeker, gungnir_the_unerring=gungnir_the_unerring, legendary_spear=legendary_spear, lizardman_scouts_spear=lizardman_scouts_spear, rift_breaker=rift_breaker, valkarins_stormlance=valkarins_stormlance, zephyrs_sigh=zephyrs_sigh)
# a real spear is 1.8 to 2.5 m, a harpoon about 2.4 m, a lance 3 m and more; a player is 1.8 blocks
LORE = dict(stick_of_youth=1.0, bone_lance=2.1, deepwatch_harpoon=2.2, direwolf_fang_spear=2.0, elders_spear=2.1, gae_bolg_heartseeker=2.3, gungnir_the_unerring=2.4, legendary_spear=2.2, lizardman_scouts_spear=2.1, rift_breaker=2.0, valkarins_stormlance=2.6, zephyrs_sigh=2.0)
NUMBER = dict(zip(R, (177, 182, 184, 185, 186, 187, 188, 189, 190, 192, 193, 195)))
