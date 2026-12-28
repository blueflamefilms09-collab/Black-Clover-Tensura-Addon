"""Numbers 169 to 174 and 176 (owner, 2026-12-27: "start on the maces", "if they have like chains, they actually have like physics ... the ball actually like hanging"): a PREVIEW until the owner's yes.
Look: python -B maces.py <model dir> <sheet.png> --next [--hand]. The morning star's chain lies the way it hangs in the hand; HangMath.java moves it in the game."""
from maces import *

DOWN = np.array((-.9886, -.1504, 0.0))                                          # "down" in mesh space while a weapon rests in the hand (vanilla, third person)
RUN = np.array((-.6, -.8, 0.0))                                           # what runs down a club that is sometimes up, sometimes level
nrm = lambda v: np.asarray(v, float) / np.linalg.norm(v)


class N(M):
    def rod(self, p, q, r0, r1, c, kind="steel", part="shaft", n=8, glow=0, caps=True):
        """An n-sided bar between any two points."""
        p, q = np.array(p, float), np.array(q, float); t = nrm(q - p); a = nrm(np.cross(t, (0, 0, 1) if abs(t[2]) < .9 else (1, 0, 0))); b = np.cross(t, a); e = [a * math.cos(k * 2 * math.pi / n + math.pi / n) + b * math.sin(k * 2 * math.pi / n + math.pi / n) for k in range(n)]
        ln, wd, sd = max(1, int(round(np.linalg.norm(q - p)))), max(1, int(round(max(r0, r1) * 2 * math.sin(math.pi / n)))), len(self.q)
        for k in range(n):
            u, v = e[k], e[(k + 1) % n]; self.face_([p + u * r0, p + v * r0, q + v * r1, q + u * r1], ln, wd, c, kind, nrm(u + v), part, glow, sd)
        if caps:
            for o, r, s in ((p, r0, -1), (q, r1, 1)):
                if r > .6:
                    for k in range(1, n - 1, 2): self.face_([o + e[0] * r, o + e[k] * r, o + e[k + 1] * r, o + e[(k + 2) % n] * r], max(2, wd), max(2, wd), c, "plain", t * s, part, glow, sd)

    def limb(self, P, r, c, kind, part="club"):
        """A crooked trunk without cracks: rings at the points (x, y) with radius r, joined."""
        for (a, u), (b, v) in zip(zip(P, r), zip(P[1:], r[1:])):
            for k in range(8):
                E = [np.array((math.cos(t), 0, math.sin(t))) for t in (math.pi * (k + .5) / 4, math.pi * (k + 1.5) / 4)]; A, B_ = np.array((*a, 0.0)), np.array((*b, 0.0))
                self.face_([A + E[0] * u, A + E[1] * u, B_ + E[1] * v, B_ + E[0] * v], max(1, int(round(b[1] - a[1]))), max(1, int(round(max(u, v) * .77))), c, kind, nrm(E[0] + E[1]), part, 0, k)

    def ball(self, at, r, c, kind="steel", part="ball", glow=0, rows=5, squash=1.0):
        at = np.array(at, float); a = [math.pi * (k / rows - .5) for k in range(rows + 1)]
        for u, v in zip(a, a[1:]): self.rod(at + (0, r * squash * math.sin(u), 0), at + (0, r * squash * math.sin(v), 0), r * max(.12, math.cos(u)), r * max(.12, math.cos(v)), c, kind, part, 8, glow, caps=u == a[0] or v == a[-1])

    def ring3(self, at, u, v, ru, rv, wire, c, part, n=6, kind="steel"):
        """A closed loop of n bars round `at`, in the plane of u and v."""
        P = [np.array(at) + np.array(u) * ru * math.cos(2 * math.pi * (k + .5) / n) + np.array(v) * rv * math.sin(2 * math.pi * (k + .5) / n) for k in range(n)]
        for a, b in zip(P, P[1:] + P[:1]): d = nrm(b - a) * wire * .4; self.rod(a - d, b + d, wire, wire, c, kind, part, 4, caps=False)

    def plate(self, rows, th, c, kind="steel", part="blade", glow=0, m=None, cols=4, tip=None):
        """A dished sheet: rows = (y, half width, middle z, how far the sides come forward); m = where to put it (a function of a point)."""
        m = m or (lambda v: v); T = [-1 + 2 * k / cols for k in range(cols + 1)]; V = lambda r, t, o: m(np.array((r[1] * t, r[0], r[2] + r[3] * t * t + o * th / 2)))
        for j, (a, b) in enumerate(zip(rows, rows[1:])):
            h = max(1, int(round(abs(b[0] - a[0])))); col = tip if tip and j == len(rows) - 2 else c
            for k in range(cols):
                for o in (1, -1): self.face_([V(a, T[k], o), V(a, T[k + 1], o), V(b, T[k + 1], o), V(b, T[k], o)], h, max(1, int(round(2 * max(a[1], b[1]) / cols))), col, kind, m(np.array((0, 0, o))) - m(np.zeros(3)), part, glow, k)
            for s in (-1, 1): self.face_([V(a, s, -1), V(a, s, 1), V(b, s, 1), V(b, s, -1)], h, max(1, int(round(th))), lt(col, .5), "plain", m(np.array((s, 0, 0))) - m(np.zeros(3)), part, 0, 0)
        for r, s in ((rows[0], -1), (rows[-1], 1)):
            if r[1] > .4: self.face_([V(r, -1, -1), V(r, 1, -1), V(r, 1, 1), V(r, -1, 1)], max(1, int(round(th))), max(1, int(round(2 * r[1]))), lt(c, .4), "plain", (0, s, 0), part, 0, 0)


def willbreaker():
    """169. The hammer that keeps the cries of its dead owners: a black iron block with a half-shut eye on its sides and a screaming mouth on both striking faces, a notch in the haft for every owner."""
    w = N(169); I, K, E, B = "4A4B55", "2C2D35", "B02A2A", "D8D2C0"
    w.tube("y", 0, 6, 104, 2.8, 3.1, "4A3A30", "wood"); w.hold(16, 48); w.tube("y", 0, 16, 48, 3.5, 3.5, "3A2420", "wrap", "grip"); w.bands((15, 49, 72, 96), 4.2, K, 2.6); w.rod((0, 0, 0), (0, 6, 0), 1.6, 4.4, K); w.tube("y", 0, 98, 106, 3.4, 7, K)
    for y in range(54, 70, 3): w.relief(2.8, [[(-1.5, y), (1.5, y + .7)]], .9, "D8C8A0", h=.5)
    w.box(-19, 19, 105, 137, 27, I); w.box(-20.5, 20.5, 136, 140, 21, K)
    for s in (-1, 1):
        w.box(s * 19, s * 23, 103, 139, 31, K); w.box(s * 23, s * 31, 104, 138, 30, I, h1=32, d1=28); x = s * 31.2; o = (s, 0, 0)
        P = lambda y0, y1, z0, z1, e=0: [(x + s * e, y0, z0), (x + s * e, y0, z1), (x + s * e, y1, z1), (x + s * e, y1, z0)]
        w.face_(P(109, 124, -8.5, 8.5), 15, 17, "120C10", "plain", o, "mouth", 0, 0)                  # the open mouth
        for a, b in ((107, 109), (124, 126)): w.beam("lip", (s * 31, (a + b) / 2), (s * 32.6, (a + b) / 2), 2.4, 20, K, "steel", -10)
        for z in (-9.7, 9.7): w.beam("lip", (s * 31, 116.5), (s * 32.6, 116.5), 17, 2.4, K, "steel", z - 1.2)
        for z in (-6.3, -2.1, 2.1, 6.3):
            for y, h in ((121.4, 4.6), (110.8, 3.4)): w.beam("tooth", (s * 31, y), (s * 32.2, y), h, 3, B, "plain", z - 1.5)
        for z in (-6.5, 6.5): w.face_(P(129, 133.4, z - 3.2, z + 3.2, .1), 4, 6, E, "plain", o, "eyes", 210, 0)                 # two small burning eyes over it
    e = [(-13, 120), (-6.5, 126), (0, 128), (6.5, 126), (13, 120), (6.5, 115), (0, 113.4), (-6.5, 115), (-13, 120)]
    w.relief(13.4, [e], 1.9, K, h=1.4); w.relief(13.4, [[(-4.4, 120.6), (4.4, 120.6)]], 9.2, E, 220, h=.7); w.relief(13.6, [[(0, 116), (0, 125.4)]], 2.2, "160A0C", h=1.1); w.relief(13.4, [[(-12, 129.5), (0, 132.2), (12, 129.5)]], 2.4, K, h=1.8)     # the old carved eye, with a heavy lid
    for y in (98, 73, 50):                                                    # the three red tassels
        for dx, l in ((3, 17), (4.4, 14), (2, 12)): w.strip([(-3.6, y, dx - 3), (-6 - dx, y - 4, dx - 3), (-7.4 - dx, y - l * .6, dx - 3), (-6.6 - dx * 1.5, y - l, dx - 3)], 2.2, E)
    return w, 140


def aurora_tonic_tray():
    """170. A silver serving tray, carried level: the round flask of northern lights, a small glass, a folded napkin."""
    w = N(170); S_, G, C = "C2CAD6", "D8A848", "8A5A34"
    disc = lambda y0, y1, r0, r1, c, part="tray": w.rod((0, y0, 0), (0, y1, 0), r0, r1, c, "steel", part, 12)
    disc(0, 1.6, 21, 25, S_); disc(1.6, 2.2, 25, 25, "E6ECF4"); 
    for k in range(12):                                                       # a raised, beaded rim
        a, b = (np.array((27 * math.cos(t), 3.2, 27 * math.sin(t))) for t in (2 * math.pi * k / 12, 2 * math.pi * (k + 1) / 12)); w.rod(a, b, 1.5, 1.5, G if k % 3 == 0 else S_, "steel", "rim", 4, caps=False); w.rod(a * (.93, .5, .93), a, 1.6, 1.6, S_, "steel", "rim", 4, caps=False)
    for s in (-1, 1):
        for a, b in (((s * 27, 3.5, -8), (s * 33, 5.5, -6)), ((s * 33, 5.5, -6), (s * 33, 5.5, 6)), ((s * 33, 5.5, 6), (s * 27, 3.5, 8))): w.rod(a, b, 1.5, 1.5, G, "steel", "handle", 4)
    cx = 5; F_ = ((2.4, 5, 7.5, "2A3FA8"), (5, 9, 11.4, "1F7FC0"), (9, 14, 12.8, "1FB08C"), (14, 18.5, 11.6, "4FC04A"), (18.5, 22, 8.2, "8048C8"))
    prev = 5.0
    for y0, y1, r, c in F_: w.rod((cx, y0, 0), (cx, y1, 0), prev, r, c, "plain", "flask", 8, 120, caps=y0 < 3); prev = r
    w.rod((cx, 22, 0), (cx, 25.5, 0), prev, 3.4, "CFEFF6", "plain", "flask", 8, 60); w.rod((cx, 25.5, 0), (cx, 33, 0), 3.4, 3.4, "CFEFF6", "plain", "neck", 8, 60); w.rod((cx, 26, 0), (cx, 28, 0), 4.3, 4.3, G); w.rod((cx, 32.4, 0), (cx, 34.6, 0), 4.7, 4.7, "E8F6FA"); w.rod((cx, 34.6, 0), (cx, 39.5, 0), 3, 3.6, C, "wood", "cork")
    w.rod((-13, 2.2, 7), (-13, 3.4, 7), 3.6, 3.6, "E8F6FA"); w.rod((-13, 3.4, 7), (-13, 10.5, 7), 3, 4.2, "CFEFF6", "plain", "cup", 8, 40); w.rod((-13, 6.6, 7), (-13, 8.6, 7), 3.9, 4.3, "1FB08C", "plain", "cup", 8, 120)
    w.box(-19, -7, 2.2, 3.6, 12, "F2F0E8", "plain", "napkin"); w.q[-6:] = [(*q[:3], [np.array(v) + (0, 0, -9) for v in q[3]], *q[4:]) for q in w.q[-6:]]
    w.box(-17.5, -8.5, 3.6, 4.9, 8, "F2F0E8", "plain", "napkin"); w.q[-6:] = [(*q[:3], [np.array(v) + (0, 0, -9) for v in q[3]], *q[4:]) for q in w.q[-6:]]
    up, side = -DOWN, np.array((-DOWN[1], DOWN[0], 0)); at = np.array((-3.0, 42.0, 0))         # level in the hand, the palm under its middle
    w.q = [(*q[:3], [at + side * v[0] + up * v[1] + np.array((0, 0, v[2])) for v in q[3]], *q[4:]) for q in w.q]; w.hold(16, 24)
    return w, 68


def axel_frontier_club():
    """171. A beginner's club from Axel: a knotty oak limb, cord round the handle, a handful of hammered-in nails and one that bent."""
    w = N(171); O, D, I = "8A5E34", "5C3C1E", "9AA0AC"
    P = [(0, 3), (0, 34), (.8, 46), (-.6, 60), (.8, 74), (0, 88), (-.4, 95)]; r = [3.6, 3.7, 5.6, 7.6, 9.6, 10.4, 7.2]
    w.limb(P, r, O, "bark")
    w.rod((0, 0, 0), (0, 3, 0), 3.6, 4.8, D, "wood"); w.rod((-.4, 95, 0), (-.4, 97, 0), 7.2, 5, D, "wood"); w.hold(8, 30); w.tube("y", 0, 8, 30, 4.4, 4.4, "C8B088", "cord", "grip"); w.rod((3.5, 11, 2), (8, 5, 3), 1, .5, "C8B088", "cord", n=4)
    for t, y, k in ((.6, 52, 2.6), (2.9, 66, 3.2), (4.6, 80, 2.8), (1.7, 85, 2.4)):                                  # knots of the wood
        e = np.array((math.cos(t), 0, math.sin(t))); R = float(np.interp(y, [p[1] for p in P], r)) * .93; c = np.array((0, y, 0)) + e * R; w.rod(c - e, c + e * 1.4, k + 1, k, D, "wood", "knot", 6); w.rod(c + e * 1.4, c + e * 1.6, k * .5, k * .5, "2E1C0E", "plain", "knot", 6)
    for n_, (t, y) in enumerate(((0, 82), (1.25, 76), (2.3, 89), (3.3, 78), (4.1, 90), (5.4, 84), (5.9, 72))):
        e = np.array((math.cos(t), 0, math.sin(t))); R = float(np.interp(y, [p[1] for p in P], r)) * .92; c = np.array((0, y, 0)) + e * R
        w.rod(c, c + e * 6, .95, .95, I, "steel", "nail", 4); h = c + e * 6
        if n_ == 3: w.rod(h, h + e + (0, 3.4, 0), .95, .95, I, "steel", "nail", 4); h = h + e + (0, 3.4, 0)
        w.rod(h, h + e * 1.2, 2.2, 2.2, "7E8490", "steel", "nail", 6)
    return w, 97


def club_of_rot():
    """172. A dead branch grown round a bone: shelf mushrooms, glowing boils, rot dripping off it."""
    w = N(172); B, D, Z, G, F1 = "8C8468", "5A5440", "E2D8BC", "8CF03C", "C8562C"
    w.rod((0, 6, 0), (0, 32, 0), 3.2, 3.2, Z, "stone", "bone"); w.hold(9, 30)
    for s in (-1, 1): w.ball((s * 3.2, 3.6, 0), 4.2, Z, "stone", "bone", rows=3)
    w.tube("y", 0, 9, 13, 4, 4, "6A5A3A", "cord", "grip"); w.tube("y", 0, 25, 30, 4, 4, "6A5A3A", "cord", "grip")
    P = [(0, 30), (1.6, 42), (-1, 55), (2.2, 68), (-.4, 81), (1.6, 90)]; r = [4.2, 7, 9.4, 11.6, 12, 7.4]; at = lambda y: np.array((np.interp(y, [p[1] for p in P], [p[0] for p in P]), y, 0)); R = lambda y: float(np.interp(y, [p[1] for p in P], r)) * .92
    w.limb(P, r, B, "bark"); w.rod((1.6, 90, 0), (1.8, 92.5, 0), 7.4, 5, D, "bark")
    for t in (0.3, 2.2, 4.4): e = np.array((math.cos(t), 0, math.sin(t))); w.rod(e * 3 + (0, 27, 0), at(42) + e * R(42), 1.2, 2.6, D, "wood", "root", 4)
    for t, y, k in ((2.9, 50, 7), (3.4, 60, 8.5), (2.7, 71, 7.5), (.2, 77, 7), (5.9, 62, 5.5)):                      # shelf mushrooms
        e = np.array((math.cos(t), 0, math.sin(t))); c = at(y) + e * (R(y) + k * .15); w.rod(c, c + (0, 1.8, 0), k, k * .86, F1, "plain", "cap", 8); w.rod(c + (0, 1.8, 0), c + (0, 3.2, 0), k * .86, k * .3, "E07A42", "plain", "cap", 8); w.rod(c + (0, -1, 0), c, k * .8, k * .95, "E8D8B0", "plain", "cap", 8, caps=False)
    for t, y, k in ((1.5, 54, 3.6), (4.7, 68, 4.2), (1.2, 73, 3), (4.4, 83, 3.4), (1.9, 84, 4), (4.9, 50, 2.6), (.9, 63, 2.4)):
        e = np.array((math.cos(t), 0, math.sin(t))); w.ball(at(y) + e * R(y), k, G, "plain", "boil", 215, 3)
        if k > 3.3:                                                       # it runs down, in the way it really falls while the club is held
            c = at(y) + e * (R(y) + k * .7); w.rod(c, c + RUN * 7, 1.1, .8, G, "plain", "drip", 4, 200); w.rod(c + RUN * 7, c + RUN * 10, 1.5, .5, G, "plain", "drip", 4, 215)
    for t, y in ((0, 46), (3.9, 77), (5.4, 88)): e = np.array((math.cos(t), .35, math.sin(t))); w.rod(at(y) + e * R(y) * .9, at(y) + e * (R(y) + 7), 1.7, .3, Z, "stone", "shard", 5)
    return w, 94


def demon_shovel():
    """173. A real spade in lavender steel: a dished blade with a rolled tread, two small horns, a grinning rune, a bone D-handle."""
    w = N(173); L_, H, K, Z, P_ = "B48CF0", "DCC4FF", "3A2A52", "E4DCCB", "7A3CD0"
    w.rod((0, 14, 0), (0, 76, 0), 2.6, 2.9, "7A4E2C", "wood"); w.hold(26, 60); w.tube("y", 0, 30, 54, 3.2, 3.2, "3A2A52", "wrap", "grip"); w.bands((29, 55), 3.9, H, 2)
    for a, b in (((0, 15), (0, 11)), ((0, 11), (-7, 7)), ((0, 11), (7, 7)), ((-7, 7), (-7, 0)), ((7, 7), (7, 0))): w.rod((*a, 0), (*b, 0), 2.1, 2.1, Z, "stone", "dhandle", 6)
    w.rod((-9, 0, 0), (9, 0, 0), 2.6, 2.6, Z, "stone", "dhandle", 6)
    w.rod((0, 70, 0), (0, 88, 1), 3.8, 3.4, K); w.rod((0, 88, 1), (0, 97, 2), 3.4, .8, K)
    rows = [(82, 14.5, -.5, 3), (90, 15.6, .4, 3.6), (100, 15.6, 1.2, 3.8), (110, 14.6, 1.4, 3.4), (118, 11.6, 1, 2.6), (125, 6.2, .2, 1.4), (129, .8, -.6, 0)]
    w.plate(rows, 1.8, L_, "sheet", "blade", cols=6, tip=H)
    for s in (-1, 1):
        w.rod((s * 4, 82, .4), (s * 14.8, 82, 2.4), 1.7, 1.9, H, "steel", "tread", 6)                                      # the rolled edge a boot pushes on
        w.rod((s * 14.6, 82, 2.4), (s * 19, 79.5, 3), 1.9, 1.5, K, "steel", "horn", 6); w.rod((s * 19, 79.5, 3), (s * 21, 73.5, 3), 1.5, .3, K, "steel", "horn", 6)
        for y, x in ((92, 15.9), (102, 15.7), (112, 13.9)): w.rod((s * x, y, 4.6), (s * (x + 2.6), y + 1.4, 4.8), 1.3, .3, K, "steel", "tooth", 4)
    for z, o in ((3.6, 1), (-1.6, -1)):                                      # eyes and a grin, burnt into the steel on both sides
        for l, wd in (([(-7.4, 113), (-2.6, 110)], 2.2), ([(7.4, 113), (2.6, 110)], 2.2), ([(-7.6, 105.4), (-3.8, 101.6), (0, 104), (3.8, 101.6), (7.6, 105.4)], 1.5)):
            for a, b in zip(l, l[1:]): w.beam("rune", a, b, wd, 1.2, P_, "plain", z - .6, glow=150)
    return w, 129


def lightworkers_scepter():
    """174. A kind light between two folded wings: broad soft feathers, a crystal in a halo, a vine climbing the gold."""
    w = N(174); G, H, W_, S_, C = "D9AE52", "F6DC92", "F4F8FC", "A8D8EC", "BFF4FF"
    w.tube("y", 0, 6, 106, 2, 2.3, G); w.hold(34, 62); w.tube("y", 0, 34, 62, 2.9, 2.9, "F0EAD8", "wrap", "grip"); w.bands((33, 63, 82), 3.6, H, 2); w.rod((0, 0, 0), (0, 5, 0), .3, 3, C, "plain", "gem", 6, 220); w.rod((0, 5, 0), (0, 9, 0), 3.6, 2.6, H)
    V_ = [np.array((3.4 * math.cos(k * .8), 65 + k * 2.6, 3.4 * math.sin(k * .8))) for k in range(16)]
    for k, (a, b) in enumerate(zip(V_, V_[1:])):
        w.rod(a, b, .75, .75, "5FB89A", "plain", "vine", 4, caps=False)
        if k % 4 == 1: e = nrm(b * (1, 0, 1)); w.plate([(0, .6, 0, 0), (2.6, 2, 0, 0), (6, .3, 0, 0)], .7, "8CE0BE", "plain", "leaf", m=lambda v, b=b, e=e: b + e * v[1] + np.array((0, 1, 0)) * v[1] * .5 + np.cross(e, (0, 1, 0)) * v[0] + np.array((0, 1, 0)) * v[2], cols=2)
    w.tube("y", 0, 100, 106, 2.6, 5, H); w.tube("y", 0, 106, 109, 5, 4, G)
    arm = [np.array(v, float) for v in ((3, 106), (11, 110), (18, 118), (22, 128), (23, 139))]
    for s in (-1, 1):                                                        # two spread wings: a gold arm, long flight feathers hanging outwards from it, a short row over their roots
        A_ = [np.array((s * x, y, 0)) for x, y in arm]
        for k, (a, b) in enumerate(zip(A_, A_[1:])): w.rod(a, b, 2.2 - k * .3, 1.9 - k * .3, H, "steel", "wing", 6)
        for row, (cnt, l0, l1, wd, z, col) in enumerate(((7, 15, 25, 3.5, 0, W_), (5, 8, 12, 3.2, 1, "DDEEF8"), (5, 8, 12, 3.2, -1, "DDEEF8"))):
            for k in range(cnt):
                u = k / (cnt - 1); o = np.array([np.interp(u * 4, range(5), [q[i] for q in A_]) for i in range(3)]); t = math.radians(128 - 112 * u) * s; l = l0 + (l1 - l0) * u
                d, q = np.array((math.sin(t), math.cos(t), 0)), np.array((math.cos(t), -math.sin(t), 0)); f = lambda v, d=d, q=q, o=o, zz=z * 1.5 + (k % 2) * .5 - .25: o + d * v[1] + q * v[0] + np.array((0, 0, v[2] + zz))
                w.plate([(0, 1.3, 0, 0), (l * .4, wd, 0, .3), (l * .82, wd * .9, 0, .3), (l, wd * .25, 0, 0)], 1.1, col, "plain", "feather", 0, f, 2, S_ if row == 0 else None)
    c = np.array((0, 122, 0)); w.rod(c - (0, 9, 0), c, 1, 4.8, C, "plain", "gem", 6, 230); w.rod(c, c + (0, 13, 0), 4.8, .4, C, "plain", "gem", 6, 230)
    w.ring3((0, 122, 0), (1, 0, 0), (0, 1, 0), 10, 10, 1, H, "halo", 12, "plain")
    return w, 165


LINKS, PITCH, BALL = 5, 5.2, 14.0


def rems_morning_star():
    """176. After the anime: a short haft and a dark chain, and a black iron ball as big as her head with short, thick spikes. The chain is separate links and hangs."""
    w = N(176); I, K, L_, B = "3E3A40", "2A282E", "6A6C78", "2E3C70"
    w.rod((0, 0, 0), (0, 5, 0), 3, 4.6, K); w.tube("y", 0, 5, 42, 2.9, 2.9, "4C4E5A"); w.hold(10, 32); w.tube("y", 0, 9, 33, 3.6, 3.6, B, "wrap", "grip"); w.bands((8, 34), 4.3, "C8CCD6", 2.2); w.tube("y", 0, 38, 44, 3.2, 4.6, K)
    root = np.array((0.0, 47.5, 0)); Z = np.array((0, 0, 1.0)); side = np.array((DOWN[1], -DOWN[0], 0)); w.ring3(root - (0, 1.2, 0), (0, 1, 0), (0, 0, 1), 3.4, 3.2, .9, L_, "shaft", 6)
    for k in range(LINKS): w.ring3(root + DOWN * PITCH * (k + .5), DOWN, side if k % 2 == 0 else Z, PITCH * .82, 2.3, .85, L_ if k % 2 == 0 else "565864", "link%d" % k, 6)
    c = root + DOWN * (LINKS * PITCH + BALL + 1.5); w.ball(c, BALL, I, "sheet", "ball", rows=6); w.ring3(c - DOWN * (BALL + .6), DOWN, side if LINKS % 2 == 0 else Z, 2.8, 2.4, .9, L_, "ball", 6)
    a = nrm(np.cross(DOWN, Z)); D3 = [(1, 0, 0)] + [(math.cos(p), math.sin(p) * math.cos(t), math.sin(p) * math.sin(t)) for p, m, o in ((math.radians(52), 5, 0), (math.radians(95), 7, .4), (math.radians(136), 5, 0)) for t in [2 * math.pi * j / m + o for j in range(m)]]
    for x, y, z in D3: d = DOWN * x + a * y + Z * z; w.rod(c + d * (BALL - 1.6), c + d * (BALL + 1), 3.7, 3.4, K, "steel", "ball", 6, caps=False); w.rod(c + d * (BALL + 1), c + d * (BALL + 7.5), 3.2, .3, "8C90A0", "steel", "ball", 5)
    w.rig = dict(root=root, step=DOWN * PITCH, links=LINKS, tip=c)
    ys = [v[1] for q in w.q for v in q[3]]
    return w, max(ys) - min(ys)


def hang_lines(w, tr, quads):
    """What SwingRig reads: a bone per link and one for the ball, whole links (no blending), the ball's centre and weight. tr = recipe to mesh units; quads as written, the chain last."""
    r = w.rig; bone = [int(q[0][4:]) if q[0].startswith("link") else r["links"] if q[0] == "ball" else -1 for q in quads]; first = next(n for n, b in enumerate(bone) if b >= 0)
    assert all(b >= 0 for b in bone[first:]) and all(q[1] == 0 for q in quads[first:]), "the chain must come last and does not glow"
    at = sum(q[1] == 0 for q in quads[:first]) * 4                    # the skin line counts the body layer only: glowing quads before the chain are not in it
    out = ["bone %d %d %.3f %.3f %.3f 0 0 1 1 0 0 1 13 0.22 5" % (k, k - 1, *tr(r["root"] + r["step"] * k)) for k in range(r["links"] + 1)]
    codes = [str(b * 64) for b in bone[first:] for _ in range(4)]
    return out + ["skin 0 %d %d %s" % (at, len(codes), " ".join(codes)), "hang %.3f %.3f %.3f 12" % tuple(tr(r["tip"]))]


R = dict(willbreaker=willbreaker, aurora_tonic_tray=aurora_tonic_tray, axel_frontier_club=axel_frontier_club, club_of_rot=club_of_rot, demon_shovel=demon_shovel, lightworkers_scepter=lightworkers_scepter, rems_morning_star=rems_morning_star)
LORE = dict(willbreaker=1.7, aurora_tonic_tray=.75, axel_frontier_club=1.05, club_of_rot=1.15, demon_shovel=1.5, lightworkers_scepter=1.7, rems_morning_star=.88)
NUMBER = dict(zip(R, (169, 170, 171, 172, 173, 174, 176)))
