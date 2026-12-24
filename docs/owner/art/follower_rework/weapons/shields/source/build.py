"""Builds the three remade shields:  <python with bpy 5.3> build.py [id ...]   -> ../model/
Geometry is Blender meshes (bmesh), written by script; the pixel skins are baked by kit.py (a copy of ../../aegis_regalia/source/kit.py). Units: x right, y up, z out of the face."""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
import kit as K
from kit import *
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "model")
OBS = [(12, 9, 20), (24, 18, 36), (38, 30, 54), (56, 46, 76), (80, 68, 104), (118, 104, 144)]
STEEL = [(26, 26, 40), (50, 52, 70), (82, 86, 106), (122, 126, 146), (166, 170, 186), (214, 216, 226)]
BONE = [(84, 80, 92), (124, 120, 130), (168, 164, 168), (206, 202, 200), (240, 236, 228)]
VIO = [(36, 6, 78), (74, 18, 140), (122, 40, 204), (172, 84, 246), (218, 160, 255), (250, 232, 255)]
SILVER = [(58, 74, 104), (92, 112, 144), (134, 154, 182), (178, 196, 216), (216, 228, 240), (248, 252, 255)]
ICE = [(18, 70, 118), (30, 108, 160), (56, 150, 196), (104, 192, 224), (164, 224, 242), (222, 248, 255)]
PALE = [(40, 118, 158), (66, 154, 190), (94, 184, 214), (122, 206, 232), (152, 222, 244), (200, 240, 252)]
GEM = [(6, 60, 150), (10, 100, 204), (28, 150, 244), (96, 208, 255), (190, 242, 255), (244, 254, 255)]
NAVY = [(12, 18, 38), (20, 32, 60), (32, 48, 86), (48, 70, 116), (72, 98, 148), (110, 140, 186)]
RIMB = [(34, 44, 74), (56, 72, 110), (84, 104, 146), (120, 142, 182), (164, 184, 214), (214, 228, 244)]
BOLT = [(10, 62, 140), (20, 110, 206), (50, 170, 250), (124, 220, 255), (206, 246, 255), (250, 255, 255)]
LEATHER = [(26, 18, 18), (44, 30, 26), (64, 44, 34), (88, 62, 44)]


def shaded(ramp, base, p, n, e, i, occ, noise=0.10, hi=0.2):
    """Base value, light from above, a one-pixel lit rim on convex edges, dark creases, grain."""
    v = base + 0.12 * n.y - 0.7 * occ
    if e < 1.0: v += hi
    if i < 1.0: v -= 0.12
    q = [math.floor(c * D) for c in p]
    return pick(ramp, v + (h(*q) - 0.5) * noise + (h(q[0] // 3, q[1] // 2, q[2] // 3, 5) - 0.5) * noise)


def cut(pt, r, ry, a):
    """The point at angle a on the straight run of an eight-sided loop."""
    k = math.floor((a - 22.5) / 45)
    p, q, t = pt(r, ry, 22.5 + 45 * k), pt(r, ry, 67.5 + 45 * k), (a - 22.5) / 45 - k
    return (p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t)


mirror = lambda poly: [(-x, y) for x, y in reversed(poly)]


def pair(name, poly, z0, z1, mat, **k):
    """The same plate on both sides."""
    prism(name + "_r", poly, z0, z1, mat, **k)
    prism(name + "_l", mirror(poly), z0, z1, mat, **k)


def mitre(poly, d):
    """A closed outline moved in by d, corner for corner."""
    out, n = [], len(poly)
    for i, p in enumerate(poly):
        a, b = poly[i - 1], poly[(i + 1) % n]
        d1, d2 = Vector((p[0] - a[0], p[1] - a[1])).normalized(), Vector((b[0] - p[0], b[1] - p[1])).normalized()
        m = Vector((d1.y + d2.y, -(d1.x + d2.x))).normalized()
        k = d / max(0.5, m.dot(Vector((d1.y, -d1.x))))
        out.append((p[0] - m.x * k, p[1] - m.y * k))
    return out


def rim(name, outline, prof, mat):
    """A moulded section [(inset, z)] swept round the outline."""
    rings = [[(*p, z) for p in mitre(outline, o)] for o, z in prof]
    return loft(name, rings, mat, cap0=False, cap1=False)


def pyramid(name, base, tip, mat, layer=0):
    n = len(base)
    return obj(name, [*base, tip], [(i, (i + 1) % n, n) for i in range(n)], mat, layer)


def tube(name, path, mat, sides=6):
    """path: [(x, y, z, radius)]: rings square to the path."""
    rings = []
    for i, p in enumerate(path):
        a, b = Vector(path[max(0, i - 1)][:3]), Vector(path[min(len(path) - 1, i + 1)][:3])
        t = (b - a).normalized()
        u = Vector((0, 0, 1)).cross(t).normalized()
        w = t.cross(u)
        rings.append([tuple(Vector(p[:3]) + (u * math.cos(2 * math.pi * j / sides) + w * math.sin(2 * math.pi * j / sides)) * p[3]) for j in range(sides)])
    return loft(name, rings, mat)


def octa(name, c, r, l, mat, layer):
    """A small double pyramid: a shard or a spark."""
    x, y, z = c
    V = [(x + r, y, z), (x, y, z + r), (x - r, y, z), (x, y, z - r), (x, y + l, z), (x, y - l, z)]
    return obj(name, V, [f for i in range(4) for f in (((i + 1) % 4, i, 4), (i, (i + 1) % 4, 5))], mat, layer)


def straps(y0, y1, z, mat="leather", hw=6):
    box("strap", (-1.3, y0, z - .8), (1.3, y1, z + .2), mat, open_faces=("+z",))      # the upright band of the shipped shield's straps
    for y in (y0, y1):
        box("strap", (-hw, y - 1.1, z - 1.1), (hw, y + 1.1, z + .2), mat, open_faces=("+z",))
        for s in (-1, 1): box("strap_end", (s * hw - .8, y - 1.5, z - 1.6), (s * hw + .8, y + 1.5, z + .2), "back_iron", open_faces=("+z",))


def widen(k):
    """The solid plate made wider, so it covers as much of the holder as the shipped shield; what orbits keeps its circle."""
    for ob, layer in K.OBJ:
        if layer == 0: warp(ob, lambda c: (c.x * k, c.y, c.z))


def aura(reach, a, b, x0, y0, x1, y1, z, flame, peak, d=1.5):
    """The soft light behind the outline: one still card (layer 3)."""
    ramp = lambda k: tuple(np.array(a) * (1 - k) + np.array(b) * k)
    return (3, [[(x0, y0, z), (x1, y0, z), (x1, y1, z), (x0, y1, z)]], K.halo(K.silhouette(), x0, y0, x1, y1, reach, ramp, d=d, flame=flame, peak=peak))


# ================================================================ Aegis of the Abyss
def abyss():
    K.reset()
    M = (0, 13.2)                                                       # the middle of the maw
    half = [(0, 0), (5, 4.6), (10.2, 11.5), (13.6, 20.5), (15, 30), (14.2, 38), (8, 41)]
    outline = half + [(-x, y) for x, y in reversed(half[1:])]
    prism("plate", mitre(outline, .8), -1.4, .3, "obsidian", back=True)
    rim("rim", outline, [(0, -1.8), (-.2, .8), (.5, 2.2), (1.4, 2.2), (2.1, .2)], "steel")
    straps(12, 28, -1.4)
    # ---- the maw: a recessed galaxy, a ring of lips round it, fangs in front
    ell = lambda rx, ry, z, n=14: [(M[0] + math.cos(2 * math.pi * (j + .5) / n) * rx, M[1] + math.sin(2 * math.pi * (j + .5) / n) * ry, z) for j in range(n)]
    prism("galaxy", [p[:2] for p in ell(7.6, 6.7, 0)], .2, .5, "galaxy", back=False)
    loft("lips", [ell(9.4, 8.3, .3), ell(9.1, 8.0, 3.0), ell(8.0, 7.0, 4.0), ell(7.2, 6.3, 3.4), ell(7.4, 6.5, .4)], "lip", cap0=False, cap1=False)
    def fang(x, y, w, l, up):
        s = 1 if up else -1
        b = [(x - w, y, 2.6), (x + w, y, 2.6), (x + w * .7, y, 4.7), (x - w * .7, y, 4.7)]
        pyramid("fang", b if up else b[::-1], (x * .93, y + s * l, 4.0), "bone")
    for s in (-1, 1):
        for x, y, w, l in ((4.9, 18.9, 1.05, 6.2), (2.6, 19.9, .75, 3.6), (.85, 20.2, .6, 2.6)): fang(s * x, y, w, l, False)
        for x, y, w, l in ((3.7, 7.1, .95, 5.0), (1.5, 6.5, .65, 2.9), (5.7, 8.6, .6, 2.6)): fang(s * x, y, w, l, True)
    # ---- the face: layered plates that all point down to the nose
    pair("cheek", [(9.8, 8.6), (12.7, 20.4), (13.6, 27.4), (9.8, 21.8), (4.8, 21.0), (9.0, 17.4), (10.0, 13.4)], .3, 2.9, "plate", bevel=.45, back=False)
    pair("socket", [(1.8, 20.6), (13.4, 24), (13.6, 32), (1.8, 27)], .3, 1.2, "void", back=False)
    pair("eye", [(3.0, 22.3), (8.4, 23.0), (12.4, 28.4), (3.2, 24.9)], 1.1, 2.4, "eye", bevel=.35, back=False)
    pair("pupil", [(6.0, 22.9), (7.3, 23.1), (8.1, 24.5), (7.9, 26.0), (6.9, 26.2), (5.9, 24.8)], 2.3, 2.9, "void", bevel=.2, back=False)
    pair("pupil_spark", [(6.8, 24.5), (7.5, 24.7), (7.4, 25.5), (6.8, 25.3)], 2.8, 3.1, "eye", back=False)
    pair("brow", [(1.4, 24.0), (5.4, 25.4), (13.8, 30.8), (14.2, 34.6), (8.0, 32.4), (1.8, 29.6)], .8, 5.0, "plate", bevel=.75, back=False)
    pair("brow_top", [(2.2, 30.6), (8.2, 33.4), (13.4, 35.6), (12.6, 37.0), (7.6, 39.0), (2.6, 36.0)], .3, 3.3, "plate", bevel=.55, back=False)
    pair("seam", [(2.6, 29.9), (8.0, 32.6), (13.6, 34.9), (13.4, 35.7), (8.0, 33.4), (2.4, 30.8)], .3, 2.3, "crack", back=False)
    prism("snout", [(-3.1, 20.6), (-1.2, 19.8), (1.2, 19.8), (3.1, 20.6), (1.5, 24.4), (1.2, 29.6), (-1.2, 29.6), (-1.5, 24.4)], .6, 5.4, "plate", bevel=.8, back=False)
    pair("nostril", [(.7, 20.7), (2.2, 21.1), (1.3, 22.4)], 5.0, 5.6, "eye", back=False)
    prism("chin", [(0, -1.6), (3.6, 2.4), (5.8, 5.4), (0, 3.6), (-5.8, 5.4), (-3.6, 2.4)], -.4, 3.5, "steel", bevel=.5)
    prism("chin_in", [(0, .6), (2.4, 2.9), (0, 2.1), (-2.4, 2.9)], 3.4, 3.8, "crack", back=False)
    # ---- the crest and its stone
    prism("crest", [(0, 28.4), (2.7, 32.4), (2.3, 40.2), (0, 46.2), (-2.3, 40.2), (-2.7, 32.4)], -.6, 4.6, "steel", bevel=.8)
    prism("crest_gem", [(0, 31.0), (1.35, 34.2), (0, 40.4), (-1.35, 34.2)], 4.5, 5.9, "gem", bevel=.6, back=False)
    # ---- horns, spikes on the jaw
    for s in (-1, 1):
        P = [(7.0, 37.6, .6, 2.6), (10.6, 39.8, 1.0, 2.5), (13.8, 41.8, 1.5, 2.0), (15.7, 44.4, 2.0, 1.45), (15.9, 47.0, 2.3, .9), (15.0, 49.4, 2.4, .12)]
        tube("horn", [(s * x, y, z, r) for x, y, z, r in P], "horn")
        P = [(9.2, 38.95, .85, 2.85), (10.5, 39.75, 1.0, 2.8)]
        tube("horn_band", [(s * x, y, z, r) for x, y, z, r in P], "steel")
        for x, y, a in ((14.4, 25.2, 8), (12.6, 17.0, 22), (8.9, 9.4, 38)):
            c, d = math.cos(math.radians(a)), -math.sin(math.radians(a))
            b = [(x + d * 1.3, y - c * 1.3, -1.2), (x + d * 1.3, y - c * 1.3, 1.6), (x - d * 1.3, y + c * 1.3, 1.6), (x - d * 1.3, y + c * 1.3, -1.2)]
            b = [(s * p, q, r) for p, q, r in b]
            pyramid("spike", b if s < 0 else b[::-1], (s * (x + c * 3.4), y + d * 3.4 + 1.2, .4), "steel")
    # ---- what the maw draws in: five small motes turning on the lip
    for j in range(5):
        t = 2 * math.pi * j / 5
        octa("mote", (M[0] + math.cos(t) * 8.3, M[1] + math.sin(t) * 8.3, 5.6), .5, .9, "gem", 5)

    widen(1.18)

    def spiral(x, y):
        r, t = math.hypot(x, y * 1.12), math.atan2(y * 1.12, x)
        return r, .5 + .5 * math.cos(2 * t + r * .95)

    def paint(mat, p, n, e, i, occ, name):
        q = [math.floor(c * D) for c in p]
        if mat == "galaxy":
            r, a = spiral(p.x - M[0], p.y - M[1])
            k = .12 + .5 * a * max(0, 1 - r / 9) + .75 * max(0, 1 - r / 3.0)
            if h(*q, 4) > .955: k = .95
            c = pick(VIO, k)
            return c, tuple(x * (.35 + .65 * min(1, k)) for x in c)
        if mat in ("eye", "crack", "gem"):
            k = {"eye": .72, "crack": .5, "gem": .5}[mat] + .2 * n.y - .16 * n.x
            if mat == "eye" and e > 1.1: k = .95
            if e < .9 and mat == "gem": k = .85
            c = pick(VIO, k)
            return c, c
        if mat == "bone": return shaded(BONE, .8, p, n, e, i, occ * .35, .08, .1), None
        if mat == "steel": return shaded(STEEL, .5, p, n, e, i, occ, .08, .3), None
        if mat == "horn":
            k = max(0, (p.y - 38.5) / 11)
            ring = -.16 if int(p.y * 1.0 + abs(p.x) * .55) % 3 == 0 else 0
            if k > .1 and abs(math.sin(p.y * 1.1 + p.z * .9) * 1.0 + p.z - 1.6) < .22:
                c = pick(VIO, .45 + .3 * k)
                return c, tuple(x * .8 for x in c)
            return shaded(OBS, .42 + .34 * k + ring, p, n, 9, i, occ, .08), None
        if mat == "void": return pick(OBS, .1), None
        if mat == "lip": return shaded(OBS, .36, p, n, e, i, occ, .1, .22), None
        if mat == "leather": return shaded(LEATHER, .5, p, n, e, i, occ), None
        if mat == "back_iron": return shaded(STEEL, .35, p, n, e, i, occ), None
        base = {"obsidian": .28, "plate": .56 if name.startswith(("brow", "snout")) else .48}[mat]
        return shaded(OBS, base, p, n, e, i, occ, .09, .28), None

    disc = np.zeros((40, 40, 4), np.float32)                             # the turning arms of the galaxy, light only, inside the lips
    for b in range(40):
        for a in range(40):
            x, y = (a - 19.5) / 40 * 13, (19.5 - b) / 40 * 13
            r, s = math.hypot(x, y), 0
            t = math.atan2(y, x)
            s = .5 + .5 * math.cos(2 * t + r * .95)
            if r < 6.3 and s > .62: disc[b, a] = [*pick(VIO, .35 + .6 * (1 - r / 7)), 150 * (1 - r / 7.5)]
            if r < 6.0 and h(a, b, 9) > .985: disc[b, a] = [255, 240, 255, 220]
    cards = [aura(5.0, (70, 10, 150), (186, 96, 255), -27, -8, 27, 56, -1, .20, 100),
             (4, [[(M[0] - 6.5, M[1] - 6.5, 1.3), (M[0] + 6.5, M[1] - 6.5, 1.3), (M[0] + 6.5, M[1] + 6.5, 1.3), (M[0] - 6.5, M[1] + 6.5, 1.3)]], disc)]
    quads, skin, glow = K.bake(paint, {"galaxy": (.45, .14, .8), "eye": (.5, .16, .85), "crack": (.3, .08, .55), "gem": (.4, .14, .7)}, cards)
    c = "%g %g" % M
    return K.write(OUT, "aegis_of_the_abyss", quads, skin, glow, "0.50000 0.00000 90.000 0.017500 -1.600",
                   ["orient manual", "glow FFFFFF 0.12 0.6 1.0", "orbit 3 0 24 0 0 0 1 0 0 1", "orbit 4 %s 1.3 0 0 1 2.4 0 1" % c, "orbit 5 %s 5.4 0 0 1 -1.1 0 1" % c])


# ================================================================ Hero's Shield
def hero():
    K.reset()
    C = (0, 28.0)
    half = [(0, 0), (9.6, 14.5), (14, 29), (13.6, 42.6), (0, 46)]
    outline = half + [(-x, y) for x, y in reversed(half[1:-1])]
    N = len(outline)
    ring = lambda d: mitre(outline, d)
    lerp = lambda a, b, t: (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t)
    prism("plate", ring(.8), -1.4, 0, "back", back=True)
    prism("floor", ring(2.2), 0, .5, "floor", back=False)
    rim("rim", outline, [(0, -1.8), (-.25, .6), (.35, 2.0), (1.5, 2.3), (2.3, 1.9), (2.6, .4)], "silver")
    rim("rim_line", ring(.95), [(0, 2.05), (.1, 2.5), (.7, 2.6), (.75, 2.1)], "gemline")
    straps(16, 34, -1.4)
    # ---- the maze, as on the shipped shield: three nested loops round the gem, each broken once, the tangles in the corners and the curls at the foot
    def wall(path, w=1.0, z=2.7):
        P = [Vector((*p, 0)) for p in path]
        off = []
        for i, p in enumerate(P):
            d1, d2 = (p - P[i - 1]).normalized() if i else None, (P[i + 1] - p).normalized() if i + 1 < len(P) else None
            d1, d2 = d1 or d2, d2 or d1
            m = (Vector((-d1.y, d1.x, 0)) + Vector((-d2.y, d2.x, 0))).normalized()
            off.append(m * (w / 2 / max(.5, m.dot(Vector((-d1.y, d1.x, 0))))))
        poly = [(p - o)[:2] for p, o in zip(P, off)] + [(p + o)[:2] for p, o in reversed(list(zip(P, off)))]
        prism("wall", poly, .4, z, "wall", bevel=.25, back=False)
    pt = lambda r, ry, a: (C[0] + math.cos(math.radians(a)) * r, C[1] + math.sin(math.radians(a)) * ry)
    for r, ry, gap, half in ((5.1, 6.5, 292, 20), (7.3, 8.9, 68, 14), (9.5, 11.3, 202, 12)):
        # eight straight runs a loop; the gap is a corridor's width, its two ends stop on the run they belong to
        a0, a1 = gap + half, gap + 360 - half
        path = [cut(pt, r, ry, a0)] + [pt(r, ry, 22.5 + 45 * k) for k in range(20) if a0 + 4 < 22.5 + 45 * k < a1 - 4] + [cut(pt, r, ry, a1)]
        wall(path)
    for a, r0, r1 in ((68, (5.1, 6.5), (7.3, 8.9)), (180, (7.3, 8.9), (9.5, 11.3)), (0, (5.1, 6.5), (7.3, 8.9)), (292, (7.3, 8.9), (9.5, 11.3))): wall([cut(pt, *r0, a), cut(pt, *r1, a)], .8, 2.5)
    for path in ([(-10.2, 35.2), (-10.4, 39.4), (-7.4, 40.6), (-6.4, 38.4)], [(4.9, 40.7), (7.8, 40.9), (10.4, 39.4), (10.3, 35.6)], [(10.1, 32.2), (10.0, 27.4)],
                 [(-7.3, 19.4), (-5.4, 15.2), (-2.4, 14.4), (-2.3, 16.0)], [(1.4, 13.6), (4.8, 15.0), (6.9, 18.8)], [(-4.8, 12.4), (-2.6, 9.6), (-.6, 11.8)], [(3.9, 12.0), (1.6, 9.0)]): wall(path, .95, 2.5)
    # ---- the gem in its claws
    pol = lambda r, ry, z, n=8, st=.5: [(C[0] + math.cos(2 * math.pi * (j + st) / n) * r, C[1] + math.sin(2 * math.pi * (j + st) / n) * ry, z) for j in range(n)]
    loft("setting", [pol(4.0, 5.3, .4), pol(3.9, 5.2, 3.0), pol(3.4, 4.6, 3.6), pol(2.8, 3.9, 3.2), pol(2.7, 3.8, .6)], "silver", cap0=False, cap1=False)
    hexa = ((1, -.4), (1, .4), (0, 1), (-1, .4), (-1, -.4), (0, -1))
    loft("gem", [[(C[0] + x * a, C[1] + y * b, z) for x, y in hexa] for a, b, z in ((2.75, 4.1, .8), (2.75, 4.1, 3.7), (1.35, 2.2, 5.4))], "gem", cap0=False)
    for x, y, w, l in ((0, 4.9, .8, 1.5), (0, -4.9, .8, -1.5)):               # two claws, top and foot; the gem's face stays clear
        P = [(x - w, y, 3.2), (x + w, y, 3.2), (x + w * .5, y - l, 4.9), (x - w * .5, y - l, 4.9)]
        V = [(C[0] + a, C[1] + b, z + d) for d in (0, 1.0) for a, b, z in P]
        F = ((4, 5, 6, 7), (0, 1, 5, 4), (1, 2, 6, 5), (2, 3, 7, 6), (3, 0, 4, 7))
        obj("claw", V, [f[::-1] for f in F] if l > 0 else F, "silver")
    # ---- crown, shoulder caps, foot: silver, with real ice growing behind the shoulders
    prism("crown", [(-3.4, 42.4), (0, 40.2), (3.4, 42.4), (2.6, 46.6), (0, 50.6), (-2.6, 46.6)], -1.9, 3.5, "silver", bevel=.65)
    prism("crown_gem", [(0, 42.4), (1.2, 44.8), (0, 48), (-1.2, 44.8)], 3.4, 4.4, "gem", bevel=.45, back=False)
    prism("foot", [(0, -2.6), (2.9, 2.6), (2.4, 5.2), (0, 7.6), (-2.4, 5.2), (-2.9, 2.6)], -1.9, 3.4, "silver", bevel=.6)
    prism("foot_gem", [(0, .4), (.9, 2.9), (0, 5.2), (-.9, 2.9)], 3.3, 3.9, "gem", back=False)
    pair("shoulder", [(10.2, 44.4), (10.6, 40.2), (14.0, 37.4), (15.2, 40.6), (14.4, 44.0)], -1.9, 3.2, "silver", bevel=.55)
    for s in (-1, 1):
        for x, y, a, l, r in ((12.2, 42, 16, 7.2, 1.45), (13.6, 39.8, 44, 5.4, 1.15), (9.8, 43, 2, 4.6, 1.0)):
            t = math.radians(a)
            d = Vector((s * math.sin(t), math.cos(t), 0))
            tube("ice", [(*(Vector((s * x, y, -.4)) + d * u)[:3], v) for u, v in ((0, r * .9), (l * .68, r), (l, .08))], "ice", 5)
    for j in range(4):                                                    # four ice shards that circle the shield, each a solid
        t = 2 * math.pi * (j + .5) / 4
        octa("shard", (C[0] + math.cos(t) * 21, 24 + math.sin(t) * 21, .5 + (j % 2)), .8, 2.3 if j % 2 else 1.6, "gem", 5)

    widen(1.14)

    def paint(mat, p, n, e, i, occ, name):
        near = max(0, 1 - math.hypot(p.x - C[0], (p.y - C[1]) * .75) / 19)      # the gem's light runs down the corridors
        if mat in ("gem", "gemline"):
            k = .42 + .3 * n.y - .24 * n.x + .12 * n.z
            if name == "gem": k += (p.y - C[1]) / 24
            if mat == "gem": k = max(k, .42)
            if e < .9 and mat == "gem" and name != "gem": k = .88
            if name == "gem": k = min(k, .82) + .08 * (e < .9)
            if mat == "gemline": k = .42 + .25 * n.y
            c = pick(GEM, k)
            return c, tuple(x * (.85 if mat == "gem" else .45) for x in c)
        if mat == "floor":
            q = [math.floor(c * D) for c in p]
            a = (math.degrees(math.atan2(p.y - C[1], p.x)) + 360) % 360           # pale cut ice: broad facets that run out from the gem
            k = .78 + .16 * (h(math.floor(a / 30), 3) - .5) + .30 * near ** 2 + .05 * (h(q[0] // 3, q[1] // 2, 7) - .5) - .3 * occ
            if a % 30 < 28 / max(2, math.hypot(p.x, p.y - C[1])) and near < .7: k += .1
            c = pick(PALE, k)
            return c, None                                                 # the gem's own light on the floor comes from the bake
        if mat == "ice":
            k = .5 + .24 * n.y + .2 * n.x * -1 + .12 * n.z
            if e < .9: k += .2
            c = pick(ICE, k)
            return c, None
        if mat == "wall": return shaded(SILVER, .64, p, n, e, i, occ * .6, .06, .2), None
        if mat == "back": return shaded(PALE, .5, p, n, e, i, occ, .1, .2), None
        if mat == "leather": return shaded(LEATHER, .5, p, n, e, i, occ), None
        return shaded(SILVER, .56, p, n, e, i, occ, .06, .26), None

    cards = [aura(5.5, (24, 110, 190), (170, 236, 255), -26, -10, 26, 58, -1, .10, 105)]
    quads, skin, glow = K.bake(paint, {"gem": (.12, .45, .75), "gemline": (.04, .15, .25)}, cards)
    return K.write(OUT, "heros_shield", quads, skin, glow, "0.50000 0.00000 90.000 0.018000 -2.600",
                   ["orient manual", "glow FFFFFF 0.08 0.6 1.0", "orbit 3 0 24 0 0 0 1 0 0 1", "orbit 5 0 24 0.5 0 0 1 0.8 0 1"])


# ================================================================ Thunder Shield
def thunder():
    K.reset()
    R, S = 22.0, 5                                                       # radius, storm plates
    at = lambda r, a: (math.cos(math.radians(a)) * r, math.sin(math.radians(a)) * r)
    poly = lambda r, n=12, st=.5: [at(r, 360 * (j + st) / n) for j in range(n)]
    dome = lambda r: 1.7 * (1 - (r / R) ** 2)                            # the face swells toward the boss
    prism("plate", poly(R - .6, 20), -1.6, -.2, "wood", back=True)
    prism("storm", poly(R - 1.6, 20), -.2, .5, "storm", back=False)
    rim("rim", poly(R, 20), [(0, -2.0), (-.25, .8), (.5, 2.3), (1.9, 2.5), (2.6, 1.7), (2.7, .3)], "rim")
    straps(-7, 7, -1.6)
    # ---- five swept plates; the jagged gaps between them are the lightning
    rad = [7.6, 10.2, 12.6, 14.9, 17.2, 19.6]
    zig = [0, 9, -4, 7, -3, 2]
    SW = 5.0                                                            # degrees of swirl a unit: the shipped shield's arms
    edge = lambda k, gap: [at(r, 72 * k + 18 + (r - 7.6) * SW + z + gap * 57.3 / r) for r, z in zip(rad, zig)]
    for k in range(S):
        a, b = edge(k, .62), edge(k + 1, -.62)
        a0, b0 = [math.degrees(math.atan2(p[1], p[0])) for p in (a[-1], b[-1])]
        if b0 < a0: b0 += 360
        arc = [at(rad[-1], a0 + (b0 - a0) * t) for t in (.33, .67)]
        ob = prism("storm_plate%d" % k, a + arc + b[::-1], .3, 1.6, "steel", bevel=.42, back=False)
        warp(ob, lambda c: (c.x, c.y, c.z + dome(math.hypot(c.x, c.y)) if c.z > .5 else c.z))
        bend = lambda r: 72 * k + 54 + (r - 7.6) * SW
        def ridge(r):                                                    # the shipped shield's inner ring, broken where the lightning runs through
            u, v = [math.degrees(math.atan2(p[1], p[0])) for p in (a[3], b[3])]
            if v < u: v += 360
            A = [u + 3 + (v - u - 6) * t for t in (0, .25, .5, .75, 1)]
            return [at(r + .55, t) for t in A] + [at(r - .55, t) for t in reversed(A)]
        prism("ridge", ridge(14.9), 1.4 + dome(14.9), 2.4 + dome(14.9), "rim", bevel=.25, back=False)
        x, y = at(17.6, bend(17.6) - 8)                                   # one storm rune a plate, the shipped double bar with a stave through it
        z = 1.6 + dome(17.6)
        for n, pts in enumerate(([(-1.7, .7), (1.7, .7), (1.7, 1.3), (-1.7, 1.3)], [(-1.7, -1.3), (1.7, -1.3), (1.7, -.7), (-1.7, -.7)], [(-.35, -2.2), (.35, -2.2), (.35, 2.2), (-.35, 2.2)])):
            ob = prism("rune", [(x + p, y + q) for p, q in pts], z - .2, z + .35, "bolt", back=False)
            turn(ob, math.degrees(math.atan2(y, x)) - 90, "z", (x, y, 0))
        F = [at(r, 72 * k + 18 + (r - 7.6) * SW + d) for r, d in ((12.6, 0), (13.2, 9), (12.2, 15), (12.9, 23))]   # a forked branch off each seam
        wide = [.55, .5, .4, .1]
        fork = [at(math.hypot(*p) - w, math.degrees(math.atan2(p[1], p[0]))) for p, w in zip(F, wide)] + [at(math.hypot(*p) + w, math.degrees(math.atan2(p[1], p[0]))) for p, w in reversed(list(zip(F, wide)))]
        prism("fork", fork[::-1], 1.3 + dome(12), 1.95 + dome(12), "bolt", back=False)
        for r, da in ((17.6, 14), (10.6, 0)):
            x, y = at(r, bend(r) + da)
            z = 1.55 + dome(r)
            turn(box("rivet", (x - .55, y - .55, z - .3), (x + .55, y + .55, z + .55), "rivet", open_faces=("-z",)), bend(r), "z", (x, y, 0))
    # ---- five small clamps on the rim where the arms end, and the shipped shield's eight rim studs between them
    for k in range(S):
        a = 72 * k + 18 + (19.6 - 7.6) * SW + 2
        def clamp(name, pts, z0, z1, mat, **o): turn(prism(name, pts, z0, z1, mat, **o), a, "z")
        clamp("clamp", [(18.6, -1.8), (22.4, -2.3), (23.1, -1.2), (23.1, 1.2), (22.4, 2.3), (18.6, 1.8), (17.4, 0)], -2.4, 3.3, "rim", bevel=.5)
        clamp("clamp_rune", [(18.4, -.5), (20.2, -.5), (20.0, -1.4), (22.6, .5), (20.8, .5), (21.0, 1.4)], 3.2, 3.7, "bolt", back=False)
    for k in range(8):
        a = 45 * k + 15
        if min(abs((a - (72 * j + 80) + 180) % 360 - 180) for j in range(S)) < 9: a += 11      # a stud never sits under a clamp
        x, y = at(20.75, a)
        turn(box("rim_stud", (x - .6, y - .6, 2.2), (x + .6, y + .6, 3.0), "rivet", open_faces=("-z",)), a, "z", (x, y, 0))
    # ---- the boss: two stepped rings round the storm face of the shipped shield, a small bolt on its brow
    r12 = lambda r, z, n=12: [(*p, z) for p in poly(r, n)]
    loft("boss", [r12(8.2, .4), r12(8.2, 3.2), r12(7.2, 4.2), r12(6.2, 4.2), r12(5.7, 3.3)], "rim", cap0=False, cap1=False)
    prism("boss_floor", poly(5.9), 1, 3.3, "storm_dark", back=False)
    pair("face_brow", [(.5, .9), (4.6, 2.5), (4.3, 4.0), (2.3, 4.7), (1.3, 2.7), (.5, 2.0)], 3.2, 5.4, "steel1", bevel=.4, back=False)
    pair("face_eye", [(1.1, -.1), (3.6, .2), (4.2, 1.9), (1.2, .9)], 3.2, 4.3, "bolt", back=False)
    pair("face_cheek", [(1.3, -.6), (4.4, -.6), (3.9, -2.7), (2.6, -1.9), (1.3, -1.9)], 3.2, 4.8, "steel2", bevel=.35, back=False)
    prism("face_nose", [(-1.0, -1.7), (1.0, -1.7), (.5, 1.9), (-.5, 1.9)], 3.2, 5.8, "steel1", bevel=.35, back=False)
    prism("face_mouth", [(-2.7, -2.7), (-2.3, -3.8), (2.3, -3.8), (2.7, -2.7), (1.2, -2.5), (-1.2, -2.5)], 3.2, 4.0, "bolt", back=False)
    for x in (-1.5, 0, 1.5): box("face_tooth", (x - .3, -4.0, 3.2), (x + .3, -2.4, 4.6), "steel1", open_faces=("-z",))
    prism("face_jaw", [(-2.9, -4.1), (-1.2, -5.3), (1.2, -5.3), (2.9, -4.1)], 3.2, 4.9, "steel2", bevel=.35, back=False)
    prism("thunderbolt", [(.9, 5.6), (-1.0, 3.6), (-.1, 3.6), (-.7, 1.9), (1.1, 4.1), (.2, 4.1)], 4.6, 6.2, "bolt", back=False)
    for j in range(6):
        x, y = at(6.7, 60 * j)
        turn(box("boss_stud", (x - .4, y - .4, 4.1), (x + .4, y + .4, 4.6), "rivet", open_faces=("-z",)), 60 * j, "z", (x, y, 0))

    def seam(p):                                                         # distance to the nearest lightning seam
        r = math.hypot(p.x, p.y)
        best = 99
        for k in range(S):
            E = edge(k, 0)
            for a, b in zip(E, E[1:]):
                L = math.dist(a, b) ** 2
                t = max(0, min(1, ((p.x - a[0]) * (b[0] - a[0]) + (p.y - a[1]) * (b[1] - a[1])) / L))
                best = min(best, math.dist((p.x, p.y), lerp2(a, b, t)))
        return best
    lerp2 = lambda a, b, t: (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t)

    def paint(mat, p, n, e, i, occ, name):
        q = [math.floor(c * D) for c in p]
        if mat == "bolt":
            k = .62 + .25 * n.y - .18 * n.x + (.12 if n.z > .8 else -.1)
            if e < .9: k = .95
            c = pick(BOLT, k)
            return c, c
        if mat == "storm":
            d = seam(p) if n.z > .5 else 9
            k = .92 - d * .42
            if math.hypot(p.x, p.y) > 19.4: k = .28 + .25 * h(q[0] // 2, q[1] // 2, 3)
            c = pick(BOLT, k)
            return c, tuple(x * max(.25, min(1, k + .1)) for x in c)
        if mat == "storm_dark":
            k = .1 + .3 * h(q[0] // 2, q[1] // 2, 8)
            return pick(NAVY, k), None
        if mat in ("steel1", "steel2"): return shaded(RIMB, .52 if mat == "steel1" else .38, p, n, e, i, occ * .8, .05, .24), None
        if mat == "steel":
            v = {0: .54, 1: .44, 2: .50, 3: .42, 4: .52}[int(name[11])]
            if n.z > .7 and e > 1.2:                                       # beaten steel: short strokes along the sweep
                t = math.degrees(math.atan2(p.y, p.x)) - math.hypot(p.x, p.y) * SW
                v += .12 * (h(math.floor(math.hypot(p.x, p.y) * 1.0), math.floor(t / 9), 2) - .5)
            return shaded(NAVY, v, p, n, e, i, occ, .06, .32), None
        if mat == "rivet": return pick(RIMB, .7 + .2 * n.y - .15 * n.x), None
        if mat == "wood": return pick(NAVY, .62 + .3 * (h(q[0] // 7, 2) - .5) + .2 * (h(q[0], q[1] // 8) - .5) - .4 * occ), None
        if mat == "leather": return shaded(LEATHER, .7, p, n, e, i, occ), None
        return shaded(RIMB, .5, p, n, e, i, occ, .07, .26), None

    def arcs(seed, r0, n, lo):
        """Lightning that jumps round the rim: broken jagged pixel arcs, light only."""
        Z, im = 116, np.zeros((116, 116, 4), np.float32)
        for k in range(n):
            a = 360 / n * k + 20 * h(k, seed)
            pts = []
            for s in range(9):
                pts.append(at(r0 + (h(k, s, seed) - .5) * 2.8 * (0 < s < 8), a + s * lo / 8))
            for u, v in zip(pts, pts[1:]):
                for s in range(24):
                    x, y = lerp2(u, v, s / 24)
                    i, j = int((x / 58 + .5) * Z), int((.5 - y / 58) * Z)
                    for dx, dy, al in ((0, 0, 235), (1, 0, 85), (-1, 0, 85), (0, 1, 85), (0, -1, 85)):
                        if im[j + dy, i + dx, 3] < al: im[j + dy, i + dx] = [*(BOLT[4] if al > 200 else BOLT[2]), al]
        return im
    sq = lambda z: [[(-29, -29, z), (29, -29, z), (29, 29, z), (-29, 29, z)]]
    cards = [aura(5.0, (16, 70, 190), (110, 206, 255), -31, -31, 31, 31, -1, .16, 105, 1.25), (4, sq(1.0), arcs(3, 23.6, 5, 26))]
    quads, skin, glow = K.bake(paint, {"storm": (.10, .4, .75), "bolt": (.12, .45, .75)}, cards)
    return K.write(OUT, "thunder_shield", quads, skin, glow, "0.50000 0.00000 90.000 0.019000 -26.600",
                   ["orient manual", "glow FFFFFF 0.2 0.55 1.0", "orbit 3 0 0 0 0 0 1 0 0 1", "orbit 4 0 0 0 0 0 1 3.2 0 1"])


def save_blend(item):
    """The editable source: named Blender objects, z up, plain colours."""
    from mathutils import Matrix
    for ob, _ in K.OBJ:
        m = bpy.data.materials.get(ob["mat"]) or bpy.data.materials.new(ob["mat"])
        g = h(sum(map(ord, ob["mat"])), 1)
        m.diffuse_color = (.2 + .5 * g, .3 + .3 * g, .5 + .3 * g, 1)
        ob.data.materials.append(m)
        ob.data.transform(Matrix.Rotation(math.pi / 2, 4, "X") @ Matrix.Scale(0.02, 4))
    bpy.context.preferences.filepaths.save_version = 0
    bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(os.path.join(OUT, item + ".blend")), compress=True)


if __name__ == "__main__":
    for name, fn in (("aegis_of_the_abyss", abyss), ("heros_shield", hero), ("thunder_shield", thunder)):
        if len(sys.argv) > 1 and name not in sys.argv[1:]: continue
        n = fn()
        assert n[0] <= 1200 and sum(n.values()) <= 2000, n                 # the budget of DESIGN.md
        save_blend(name)
