"""Numbers 215 to 222, the whips and chains (owner, 2026-12-28: "start on the next weapons"): a PREVIEW until the owner's yes.
A real whip or chain first (its own grip and guard, a tapering lash or true links, a proper tip), the theme built round it.
Look: python -B maces.py <model dir> <sheet.png> --whips [--hand]"""
from poles3 import *


def spline(P, n=40):
    """A smooth line through the points (Catmull-Rom), n steps, evenly spaced."""
    P = [np.array((*p, 0.0)[:3], float) for p in P]; P = [2 * P[0] - P[1], *P, 2 * P[-1] - P[-2]]; fine = []
    for a, b, c, d in zip(P, P[1:], P[2:], P[3:]):
        for t in np.linspace(0, 1, 12, endpoint=False): fine.append(.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t ** 3))
    fine.append(P[-2]); fine = np.array(fine); s = np.r_[0, np.cumsum(np.linalg.norm(np.diff(fine, axis=0), axis=1))]
    return [np.array([np.interp(u, s, fine[:, k]) for k in range(3)]) for u in np.linspace(0, s[-1], n + 1)]


def lash(w, P, r0, r1, cols, kind="cord", part="lash", glow=0, sides=7):
    m = len(P) - 1
    for k, (a, b) in enumerate(zip(P, P[1:])): w.rod(a, b, r0 + (r1 - r0) * k / m, r0 + (r1 - r0) * (k + 1) / m, cols[k % len(cols)], kind, part, sides, glow, caps=k in (0, m - 1))


def along(P, k): d = nrm(P[min(k + 1, len(P) - 1)] - P[max(k - 1, 0)]); return d, np.array((-d[1], d[0], 0.0))


def links(w, P, r, wire, cols, part="chain"):
    """Real links: closed rings one through the next, turned a quarter each time."""
    s = np.r_[0, np.cumsum([np.linalg.norm(b - a) for a, b in zip(P, P[1:])])]; step = r * 1.5
    for i, u in enumerate(np.arange(step / 2, s[-1], step)):
        at = np.array([np.interp(u, s, [p[k] for p in P]) for k in range(3)]); d, q = along(P, int(np.searchsorted(s, u)))
        u, v = d, q if i % 2 == 0 else Z_; side = nrm(np.cross(u, v)); ang = [2 * math.pi * (k + .5) / 6 for k in range(6)]
        C = [at + u * r * 1.1 * math.cos(a) + v * r * .68 * math.sin(a) for a in ang]; out = [nrm(u * math.cos(a) / 1.1 + v * math.sin(a) / .68) for a in ang]
        V = [[p + o * wire, p + side * wire, p - o * wire, p - side * wire] for p, o in zip(C, out)]     # shared corners: a link is one piece, so the chain rig can bend between links
        for j in range(6):
            for m, n in enumerate((out[j] + side, side - out[j], -out[j] - side, out[j] - side)):
                w.face_([V[j][m], V[j][(m + 1) % 4], V[(j + 1) % 6][(m + 1) % 4], V[(j + 1) % 6][m]], max(1, int(round(r))), 1, cols[i % len(cols)], "steel", nrm(n), part, 0, i)


def star(w, p, r, c, glow=220):
    for u in (X_, Y_): w.rod(p - u * r, p, .2, r * .26, c, "plain", "sprite", 4, glow); w.rod(p, p + u * r, r * .26, .2, c, "plain", "sprite", 4, glow)


def disc(w, p, r, th, c, part="head", glow=0, n=10): w.rod(p - Z_ * th, p + Z_ * th, r, r, c, "steel", part, n, glow)


def junglethorn_whip():
    """215. A living vine: a gnarled root for a handle, a collar of leaves, a thorned stem that ends in a curling tendril, the druid's feathers at the butt."""
    w = H(215); V_, V2, B, T, L_ = "3E7A2C", "2E5E22", "6A4424", "E0C870", "7FCB4A"
    w.path(spline([(0, 0), (1.4, 14), (-1.2, 28), (1, 40), (0, 50)], 12), 3.8, 3.4, B, "bark", "shaft", 8); w.hold(8, 36); w.tube("y", 0, 10, 34, 4.3, 4.3, "4E6A2A", "wrap", "grip"); w.bands((10, 34), 4.9, "8A6A3A", 2)
    for k, (s, ang, l) in enumerate(((-1, 62, 17), (1, 58, 16), (-1, 112, 11), (1, 108, 12))): w.quill((s * 2, 49), s * ang, l, 4.4, L_ if k < 2 else V_, "B8F070", .9, (k % 2) * 1.4 - .7, "leaf")
    for x, l, z, a, c in ((-2, 17, 1.6, -163, "E0502A"), (2, 19, 0, 164, "F09A30"), (0, 15, -1.8, 180, "B04AC0")): w.quill((x, 1), a, l, 2.4, c, "FFD080", .7, z, "tuft")
    P = spline([(0, 50), (1, 70), (13, 88), (15, 108), (1, 121), (-17, 132), (-19, 153), (-4, 167), (15, 167), (23, 154), (16, 145), (8, 150)], 44); lash(w, P, 3.6, .8, (V_, V_, V2), "bark")
    for n, k in enumerate(range(3, 38, 3)):
        d, q = along(P, k); s = 1 if n % 2 else -1; o = P[k] + q * s * 2; w.rod(o, o + q * s * (6.5 - n * .2) + d * 2.6, 1.7 - n * .05, .15, T, "plain", "thorn", 4)
    for n, k in enumerate((8, 17, 27, 35)): d, q = along(P, k); s = -1 if n % 2 else 1; e = q * s; w.quill((P[k][0], P[k][1]), math.degrees(math.atan2(e[0], e[1])), 11 - n, 3, L_, "B8F070", .7, .8, "leaf")
    return tall(w)


def vassal_whip():
    """216. The Vassal set's whip: a red grip with gold, the eight-sided gear for a guard, a braided violet lash banded in gold, a jewelled blade at its end."""
    w = H(216); V_, G, J, R_, W_, D = "46346E", "D8A840", "F060FF", "7A2438", "DDE0E8", "2E2A5A"
    w.tube("y", 0, 8, 42, 3, 3, "302E3E", "steel", "shaft"); w.hold(10, 34); w.tube("y", 0, 11, 34, 3.7, 3.7, R_, "wrap", "grip"); w.bands((10, 35), 4.4, G, 2.4)
    w.tube("y", 0, 2, 8, 2.4, 4.4, G); w.ring3((0, -2, 0), X_, Y_, 4.4, 4.4, 1, G, "hub", 8)
    w.strip([(2, 6, 3), (8, 2, 4), (8, -7, 4.6), (13, -15, 3.6), (12, -23, 3)], 3.8, "5A3AA0")
    c = np.array((0, 47, 0.0)); disc(w, c, 8.4, 3.4, G, "hub", 0, 8); disc(w, c, 5.6, 4.2, D, "hub", 0, 8); disc(w, c, 3.2, 5.4, J, "gem", 220, 6)
    for k in range(8): t = math.pi / 4 * k; e = np.array((math.cos(t), math.sin(t), 0)); w.rod(c + e * 7.6, c + e * 10.6, 1.9, 1.3, "A87A24", "steel", "hub", 4)
    P = spline([(0, 56), (0, 72), (14, 90), (24, 112), (14, 134), (-8, 138), (-22, 130), (-26, 148), (-18, 164), (-2, 172)], 44); lash(w, P, 3.3, 1.5, (V_, "3A2A5C"))
    for k in range(5, 42, 6): d, q = along(P, k); w.rod(P[k] - d * 1.3, P[k] + d * 1.3, 3.9 - k * .04, 3.9 - k * .04, G, "steel", "band", 8)
    d, q = along(P, len(P) - 1); b = P[-1]; disc(w, b + d * 2, 3.4, 2.6, G, "head", 0, 6); disc(w, b + d * 2, 1.8, 3.2, J, "gem", 220, 6)
    w.plate([(0, 3, 0, 0), (7, 6, 0, 0), (13, 4, 0, 0), (21, .2, 0, 0)], 1.8, W_, "steel", "head", 0, lambda v: b + d * (v[1] + 4) + q * v[0] + Z_ * v[2], 2, "FFFFFF")
    for s in (-1, 1): w.rod(b + d * 3 + q * s * 2, b + d * 8 + q * s * 9, 1.8, .2, G, "steel", "head", 4)
    return tall(w)


def viper_whip():
    """217. A snakeskin whip coiling on itself, banded scales, ending in the viper's own head with open jaws, fangs and a forked tongue."""
    w = H(217); G1, G2, G3, L_, B, BR = "4A8A30", "336A22", "B9CF6A", "5A3E26", "E8E0C8", "8A6A30"
    w.tube("y", 0, 6, 46, 3.2, 3.2, L_, "wood", "shaft"); w.hold(10, 36); w.tube("y", 0, 9, 38, 3.9, 3.9, L_, "cord", "grip"); w.bands((8, 39, 45), 4.6, BR, 2.4)
    w.rod((0, 7, 0), (0, 1, 0), 3.6, 2.6, BR, "steel", "hub", 8); w.rod((0, 1, 0), (-3, -9, 0), 2.2, .2, B, "stone", "hub", 6)
    P = spline([(0, 47), (1, 66), (12, 84), (24, 104), (23, 130), (7, 148), (-17, 147), (-30, 129), (-27, 108), (-12, 97), (4, 101), (9, 114), (2, 124), (-9, 122)], 56); lash(w, P, 3.8, 2.4, (G1, G1, G2), "cord", sides=8)
    for k in range(2, 54, 3): d, q = along(P, k); w.rod(P[k] - d * .7, P[k] + d * .7, 3.9 - k * .025, 3.9 - k * .025, G3, "plain", "band", 8)
    d, q = along(P, len(P) - 1); b = P[-1]
    if q[1] < 0: q = -q                                                    # up = over the skull
    at = lambda a, u, z=0: b + d * a + q * u + Z_ * z
    w.rod(at(-1, .6), at(6, 1.6), 3, 6, G1, "cord", "head", 8); w.rod(at(6, 1.6), at(12, 1.2), 6, 4, G1, "cord", "head", 8); w.rod(at(12, 1.2), at(18, .6), 4, 1.6, G2, "cord", "head", 8)
    w.rod(at(5, -2.2), at(16, -8.4), 3, 1, G3, "cord", "head", 6); w.rod(at(6, -1.4), at(13, -4), 2.4, 1, "8A1E2A", "plain", "head", 6)
    for z in (2.2, -2.2):
        w.rod(at(14.5, -.4, z), at(15.2, -6, z * .8), 1, .12, "FFFFF0", "plain", "fang", 4); w.rod(at(13.5, -7.4, z * .6), at(13, -3.8, z * .6), .7, .1, "FFFFF0", "plain", "fang", 4)
        e = np.sign(z); w.rod(at(9, 3, e * 4.6), at(9, 3, e * 5.8), 1.7, 1.5, "FFE040", "plain", "eye", 6, 210); w.rod(at(9, 3, e * 5.6), at(9, 3, e * 6.1), .6, .6, "1A1008", "plain", "eye", 4)
    w.rod(at(11, -4), at(21, -5), .7, .6, "E03040", "plain", "tongue", 4)
    for s in (1, -1): w.rod(at(21, -5), at(25.5, -5 + s * 3.2), .6, .2, "E03040", "plain", "tongue", 4)
    return tall(w)


def anheteps_sunscourge():
    """218. A pharaoh's flail: a handle striped in gold and lapis with a winged collar, three strands of light strung with sun discs."""
    w = H(218); G, L_, B, Y, D = "E0AC34", "FFF2B0", "24509A", "FFD24A", "9A6A14"
    for k in range(10): y = 2 + k * 5.4; w.tube("y", 0, y, y + 5.4, 3.4, 3.4, G if k % 2 == 0 else B, "steel", "grip" if 1 < k < 7 else "shaft")
    w.hold(14, 36); w.tube("y", 0, -3, 2, 4.8, 4.4, G); w.ring3((0, -7, 0), X_, Y_, 4, 4, 1, G, "hub", 8); w.tube("y", 0, 56, 62, 3.6, 5.6, G)
    for s in (-1, 1):
        for k, (ang, l) in enumerate(((70, 15), (90, 13), (108, 10))): w.quill((s * 3, 58), s * ang, l, 2.4, B if k % 2 else G, L_, 1, k * .2 - .2, "wing")
    disc(w, np.array((0, 65, 0.0)), 4.6, 3.4, Y, "gem", 200, 8); n = 0
    for pts, z, big in (([(-2, 68), (-15, 86), (-30, 100), (-38, 118), (-37, 134)], 1.5, 8), ([(0, 68), (2, 92), (-4, 116), (2, 140), (-2, 162)], -1.5, 10), ([(2, 68), (16, 84), (32, 94), (40, 112), (34, 128)], .0, 8)):
        P = [p + Z_ * z for p in spline(pts, 18)]; lash(w, P, 1.5, 1, (Y,), "plain", glow=170, sides=4)
        for k in (4, 9, 13): disc(w, P[k], 4.6, 1.5, G, "bob%d" % n, 0, 6); disc(w, P[k], 2.2, 2, L_, "bob%d" % n, 210, 4); n += 1
        c = P[-1] + along(P, len(P) - 1)[0] * big * .6; disc(w, c, big * .78, 1.8, G, "bob%d" % n, 0, 10); disc(w, c, big * .42, 2.6, Y, "bob%d" % n, 220, 8)
        for k in range(8): t = 2 * math.pi * k / 8; e = np.array((math.cos(t), math.sin(t), 0)); w.rod(c + e * big * .7, c + e * big * (1.28 if k % 2 == 0 else 1.05), 1.5, .15, Y, "steel", "bob%d" % n, 4)
        n += 1
    return tall(w)


def brokenbond():
    """219. A burst shackle for a guard, a gold chain and an iron chain wound about each other, and a fang of frost at the end."""
    w = H(219); G, I, N, F, L_ = "D8A840", "6E7688", "26345E", "5AB0DC", "E4FAFF"
    w.tube("y", 0, 6, 44, 3, 3, "2A2E3A", "steel", "shaft"); w.hold(10, 36); w.tube("y", 0, 9, 38, 3.7, 3.7, N, "wrap", "grip"); w.bands((8, 39), 4.5, G, 2.4)
    w.ring3((0, -1, 0), X_, Y_, 6, 6, 1.5, G, "hub", 10)
    arc = [np.array((11 * math.cos(t), 56 + 11 * math.sin(t), 0)) for t in np.radians(np.linspace(130, 410, 16))]
    w.path(arc, 3, 3, I, "steel", "shackle", 8); w.tube("y", 0, 43, 47, 3.4, 4.6, I)
    for p in (arc[0], arc[-1]): disc(w, p, 3.8, 3.2, G, "shackle", 0, 8)
    links(w, spline([(10, 52), (19, 44), (20, 32)], 8), 3.2, .9, (I,), "stub")
    mid = spline([(0, 68), (10, 84), (8, 104), (-8, 118), (-10, 136), (2, 148)], 48)
    for ph, col in ((0, G), (math.pi, I)):
        P = [p + along(mid, k)[1] * 3.4 * math.sin(k / 48 * 4 * math.pi + ph) + Z_ * 3.4 * math.cos(k / 48 * 4 * math.pi + ph) for k, p in enumerate(mid)]; links(w, P, 3.4, .95, (col,))
    disc(w, mid[-1] + Y_ * 3, 5, 3.6, G, "head", 0, 8); disc(w, mid[-1] + Y_ * 3, 2.6, 4.4, "BFF4FF", "gem", 220, 6)
    A = [(4, 153), (9, 167), (4, 180), (-10, 187), (-25, 182), (-35, 168), (-37, 152)]; E = [(-2, 154), (-3, 164), (-8, 172), (-16, 176), (-26, 173), (-33, 164), (-37, 152)]
    w.web(A, E, 3.6, F, L_, "head", 150, f=.66, back="2A6A9A", thin=.3)
    return tall(w)


def starlight_whip():
    """220. A golden key is the handle, its teeth the guard; from it unspools a braid of light with stars caught along it."""
    w = H(220); G, D, W_, C, Y = "E0AC34", "9A6A14", "F4F8FF", "BFD4FF", "FFE890"
    w.ring3((0, 2, 0), X_, Y_, 9.5, 9.5, 2, G, "hub", 14); w.ring3((0, 2, 0), X_, Y_, 5, 5, .9, D, "hub", 10); disc(w, np.array((0, 2, 0.0)), 2.4, 2.6, C, "gem", 220, 6)
    for t in (.5, 2.6, 3.7): p = np.array((12.5 * math.cos(t * 1.0 + 1.2), 2 + 12.5 * math.sin(t * 1.0 + 1.2), 0)); disc(w, p, 2.2, 1.4, G, "hub", 0, 8)
    w.tube("y", 0, 11, 56, 2.6, 2.6, G, "steel", "shaft"); w.hold(16, 38); w.tube("y", 0, 15, 39, 3.5, 3.5, "E8EAF4", "wrap", "grip"); w.bands((14, 40, 46), 4.2, G, 2.2)
    for y, l, h in ((52, 11, 3.4), (45.6, 7, 2.6)): w.beam("tooth", (-l, y), (-1, y), h, 3, G, "steel", -1.5)
    w.beam("tooth", (-11, 47.6), (-8.4, 47.6), 3, 3, G, "steel", -1.5); w.tube("y", 0, 56, 61, 3.4, 4, D)
    P = spline([(0, 61), (-2, 76), (-17, 92), (-15, 112), (6, 121), (23, 134), (19, 156), (0, 164), (-16, 155), (-14, 141), (-2, 140)], 48); lash(w, P, 2.7, 1.1, (W_, C), "plain", glow=170, sides=6)
    T = [p + along(P, k)[1] * 3.4 * math.sin(k * .8) * (1 - k / 56) + Z_ * 3.4 * math.cos(k * .8) * (1 - k / 56) for k, p in enumerate(P)]; lash(w, T[::1][:40], .65, .45, (Y,), "plain", "thread", 180, 4)
    for k, r, z in ((9, 5, 5), (19, 4, -5), (29, 5.6, 5), (39, 4, -5)): d, q = along(P, k); star(w, P[k] + q * (7 if k % 2 else -7) + Z_ * z * .4, r, C)
    d, q = along(P, len(P) - 1); c = P[-1] + d * 5; star(w, c, 13, Y, 235); disc(w, c, 3, 2.4, "FFFFFF", "gem", 235, 8)
    for a, b in ((1, 1), (-1, 1), (1, -1), (-1, -1)): w.rod(c, c + np.array((a * 6, b * 6, 0.0)), 1.2, .15, W_, "plain", "sprite", 4, 200)
    return tall(w)


def vassal_chain():
    """221. The Vassal set's chain flail: a black and gold grip with its sea-blue stone, true links, and a heavy banded ball with spikes and the paw."""
    w = H(221); K, G, C, S_, I = "24202E", "D8A840", "4FF4FF", "AAB2C4", "3A3E50"
    w.tube("y", 0, 6, 44, 3, 3, K, "steel", "shaft"); w.hold(10, 34); w.tube("y", 0, 9, 35, 3.7, 3.7, "3A2A24", "cord", "grip"); w.bands((8, 36), 4.5, G, 2.4); w.tube("y", 0, 0, 7, 3, 4.6, K); w.ring3((0, -4, 0), X_, Y_, 4, 4, 1, G, "hub", 8)
    w.path([np.array(v, float) for v in ((3.4, 8, 0), (10, 12, 0), (11, 26, 0), (8, 36, 0), (3.6, 38, 0))], 1, 1, K, "steel", "guard", 5)
    w.tube("y", 0, 38, 52, 4.6, 5.4, K); w.bands((39, 51), 6, G, 2); disc(w, np.array((0, 45, 0.0)), 2.6, 6.4, C, "gem", 210, 6)
    P = spline([(0, 55), (8, 74), (7, 92), (-6, 106), (-22, 112), (-32, 124)], 30); w.ring3((0, 54, 0), Y_, X_, 3.4, 2.6, 1, G, "shaft", 8); links(w, P, 4, 1.15, (S_, "7E869A"))
    d = along(P, len(P) - 1)[0]; c = P[-1] + d * 17; w.ring3(P[-1] + d * 2.4, d, Z_, 3.4, 2.8, 1.1, G, "ball", 8)
    w.ball(c, 14, I, "steel", "ball", rows=6)
    for u, v in ((X_, Z_), (X_, Y_)): w.ring3(c, u, v, 14.4, 14.4, 1.5, G, "ball", 14)
    for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (.7, .7, 0), (-.7, .7, 0), (.7, -.7, 0), (0, 0, 1), (0, 0, -1), (0, .7, .7), (0, .7, -.7), (-.7, -.7, 0)):
        e = nrm((dx, dy, dz))
        if np.dot(e, -d) < .8: w.rod(c + e * 12.6, c + e * 22, 3.2, .15, S_, "steel", "ball", 6)
    for s in (1, -1):                                                      # the paw
        def dot(a, b, r): w.rod(c + (a, b, s * 13.2), c + (a, b, s * 14.9), r, r * .9, C, "plain", "ball", 8, 220)
        dot(-1, -5.6, 3.4); [dot(a, b, 1.7) for a, b in ((-7.6, -1.6), (-4.6, 3.4), (2, 3.8), (5.6, -.8))]
    return tall(w)


def white_whip_of_welting():
    """222. A towel, twisted the way you snap one: a broad hem in the fist, the flat cloth winding thinner to the corner that stings, red and blue stripes."""
    w = H(222); A, B, R_, U, S_ = "F4F1EA", "D4CEC4", "D04A5A", "4A76C8", "B4AEA4"
    mid = spline([(0, 30), (2, 52), (-6, 74), (-4, 96), (10, 112), (14, 132), (2, 150)], 34); m = len(mid) - 1; w.hold(10, 36)
    def edge(k, o):
        d, q = along(mid, k); phi = k * .42; e, n = q * math.cos(phi) + Z_ * math.sin(phi), Z_ * math.cos(phi) - q * math.sin(phi)
        wd = 8.4 - 7.4 * (k / m) ** .8; return e * wd, n * (1.9 - 1.2 * k / m) * o
    for k in range(m):
        col = R_ if k == 29 else U if k == 31 else A if k % 4 < 2 else B
        for o in (1, -1):
            (e0, n0), (e1, n1) = edge(k, o), edge(k + 1, o); a, b = mid[k], mid[k + 1]
            w.face_([a - e0, a + n0, b + n1, b - e1], 4, 4, col, "plain", n0 - e0 * .3, "towel", 0, 0); w.face_([a + n0, a + e0, b + e1, b + n1], 4, 4, col if col != A else B, "plain", n0 + e0 * .3, "towel", 0, 0)
    # the loose end below the fist: the flat hem, its stripes and fringe
    for y0, y1, c, w0, w1 in ((30, 16, A, 8.4, 9.5), (16, 12, R_, 9.5, 9.8), (12, 9, A, 9.8, 10), (9, 6, U, 10, 10.2), (6, 0, A, 10.2, 11)):
        for o in (1, -1): w.face_([(-w0, y0, o * 1.6), (w0, y0, o * 1.6), (w1, y1, o * 1.2), (-w1, y1, o * 1.2)], 4, 8, c, "plain", (0, 0, o), "towel", 0, 0)
        for s in (1, -1): w.face_([(s * w0, y0, -1.6), (s * w0, y0, 1.6), (s * w1, y1, 1.2), (s * w1, y1, -1.2)], 4, 2, c, "plain", (s, 0, 0), "towel", 0, 0)
    for k in range(-5, 6): w.rod((k * 2.05, 0, 0), (k * 2.2, -7 - (k % 2) * 1.5, 0), .75, .25, A if k % 2 else S_, "plain", "fringe", 4)
    w.tube("y", 0, 30, 34, 6.4, 6, B, "wrap", "knot")
    for k in (-1, 0, 1): d = nrm(along(mid, m)[0] + X_ * k * .5); w.rod(mid[-1], mid[-1] + d * 8, .7, .15, A if k else S_, "plain", "fringe", 4)
    return tall(w)


R = dict(junglethorn_whip=junglethorn_whip, vassal_whip=vassal_whip, viper_whip=viper_whip, anheteps_sunscourge=anheteps_sunscourge, brokenbond=brokenbond, starlight_whip=starlight_whip, vassal_chain=vassal_chain, white_whip_of_welting=white_whip_of_welting)
LORE = dict(junglethorn_whip=2.3, vassal_whip=2.3, viper_whip=2.1, anheteps_sunscourge=1.7, brokenbond=2.0, starlight_whip=2.3, vassal_chain=1.9, white_whip_of_welting=1.4)
NUMBER = dict(zip(R, range(215, 223)))
