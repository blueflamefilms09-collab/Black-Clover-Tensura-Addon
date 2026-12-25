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
SHEEN = [(24, 18, 38), (38, 29, 60), (54, 42, 86), (74, 58, 116), (98, 80, 150), (124, 104, 180)]
LEATHER = [(26, 18, 18), (44, 30, 26), (64, 44, 34), (88, 62, 44)]


def shaded(ramp, base, p, n, e, i, occ, hi=0.2):
    """Forged metal in clean steps: a light upper edge, an even face, a dark lower edge, dark creases and here and there one nick in the lit edge. No grain."""
    if K.THIN: return facet(ramp, base + (hi * .8 if n.y > .15 else 0), p, n, 0)      # a bevel is one clean line, not a row of steps
    v = base + 0.16 * n.y + 0.08 * n.z * (n.z > 0) - 0.5 * occ
    if e < 1.0:
        lit = K.UP >= 0
        v += hi if lit else -0.75 * hi
        s = math.floor((p.x * .8 + p.y) * D)
        if lit and s % 17 in (3, 4) and h(s // 17, p.x > 0, 3) > .6: v -= hi + .16
    elif i < 1.0: v -= 0.12
    return pick(ramp, v)


def facet(ramp, base, p, n, e, occ=0):
    """One tone a face, set by how the face looks at the light: for bands and stones too narrow for an edge line. A few two-pixel nicks on the front faces."""
    v = base + 0.26 * n.y - 0.10 * n.x + (0.16 * n.z if n.z > 0 else 0.06 * n.z) - (0.25 * occ if n.z > 0 else 0)
    q = (math.floor(p.x * D / 2), math.floor(p.y * D))
    if n.z > .3 and e > .5 and h(*q, 11) > .985: v -= .2
    return pick(ramp, v)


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


def cap(name, poly, z0, z1, z2, d, mat):
    """A cut stone or a clamp laid on the rim: thin edge from z0 to z1, slopes up to a smaller flat top at z2."""
    ring = lambda pts, z: [(*p, z) for p in pts]
    return loft(name, [ring(mitre(poly, .4), z0), ring(poly, z1), ring(mitre(poly, d), z2)], mat)


def strip(name, path, mat, low=.05):
    """A raised bevelled bar along [(x, y, top z, half width)], open underneath."""
    V = []
    for j, (x, y, z, w) in enumerate(path):
        a, b = path[max(j - 1, 0)], path[min(j + 1, len(path) - 1)]
        t = Vector((b[0] - a[0], b[1] - a[1])).normalized()
        V += [(x - t.y * w * u, y + t.x * w * u, v) for u, v in ((1, low), (.55, z), (-.55, z), (-1, low))]
    n = 4 * len(path)
    return obj(name, V, [(4 * j + i, 4 * j + i + 1, 4 * j + i + 5, 4 * j + i + 4) for j in range(len(path) - 1) for i in range(3)] + [(3, 2, 1, 0), (n - 4, n - 3, n - 2, n - 1)], mat)


def lap(x, y, a, w=1.3, l=2.6, z=-1.05):
    """The small claw of a cap on the back: from the rim's edge at (x, y), pointing inward (a: degrees)."""
    return turn(pyramid("lap", [(x, y - w, z + .5), (x, y + w, z + .5), (x, y + w * .8, z - .45), (x, y - w * .8, z - .45)], (x + l, y, z + .2), "claw"), a, "z", (x, y, 0))


def inside(poly, x, y):
    """How deep a point lies in a closed outline (negative: outside)."""
    best, odd = 1e9, False
    for a, b in zip(poly, poly[1:] + poly[:1]):
        t = max(0, min(1, ((x - a[0]) * (b[0] - a[0]) + (y - a[1]) * (b[1] - a[1])) / ((b[0] - a[0]) ** 2 + (b[1] - a[1]) ** 2)))
        best = min(best, math.hypot(x - a[0] - t * (b[0] - a[0]), y - a[1] - t * (b[1] - a[1])))
        if (a[1] > y) != (b[1] > y) and x < (b[0] - a[0]) * (y - a[1]) / (b[1] - a[1]) + a[0]: odd = not odd
    return best if odd else -best


def tilt(pre, top, c, w=15.0):
    """The face falls away to both sides, so the outer edges lie low and the depth stays in the middle. Linear in |x|: flat faces stay flat."""
    for ob, _ in K.OBJ:
        if ob.name.startswith(pre): warp(ob, lambda q: (q.x, q.y, q.z * top * (1 - c * abs(q.x) / w) if q.z > 0 else q.z))


def straps(y0, y1, z, mat="leather", hw=6):
    box("strap", (-1.3, y0, z - .7), (1.3, y1, z + .2), mat, open_faces=("+z",))      # the upright band of the shipped shield's straps
    box("strap", (-3.4, (y0 + y1) / 2 - .75, z - 2.6), (3.4, (y0 + y1) / 2 + .75, z - .5), mat, bevel=.3)      # the shipped shield's centre cross-bar: the grip, and its rearmost point
    for y in (y0, y1):
        box("strap", (-hw, y - 1.1, z - .9), (hw, y + 1.1, z + .2), mat, open_faces=("+z",))
        for s in (-1, 1): box("strap_end", (s * hw - .8, y - 1.5, z - 1.3), (s * hw + .8, y + 1.5, z + .2), "back_iron", open_faces=("+z",))


def widen(k):
    """The solid plate made wider, so it covers as much of the holder as the shipped shield; what orbits keeps its circle."""
    for ob, layer in K.OBJ:
        if layer == 0: warp(ob, lambda c: (c.x * k, c.y, c.z))


def aura(reach, a, b, core, box4, flame, peak, d=1.5, **o):
    """The light round the outline: one still card (layer 3) at the rim's mid depth."""
    x0, y0, x1, y1 = box4
    ramp = lambda k: tuple(np.array(a) * (1 - k) + np.array(b) * k)
    return (3, [[(x0, y0, .2), (x1, y0, .2), (x1, y1, .2), (x0, y1, .2)]], *K.halo(K.silhouette(), x0, y0, x1, y1, reach, ramp, core, d=d, flame=flame, peak=peak, **o))


# ================================================================ Aegis of the Abyss
def abyss():
    K.reset()
    M = (0, 13.2)                                                       # the middle of the maw
    half = [(0, 0), (5, 4.6), (10.2, 11.5), (13.6, 20.5), (15, 30), (14.2, 38), (8, 41)]
    outline = half + [(-x, y) for x, y in reversed(half[1:])]
    prism("plate", mitre(outline, 1.8), -.7, .3, "obsidian", back=True)
    rim("rim", outline, [(2.2, -.95), (1.0, -1.1), (0, -.1), (0, .7), (.6, 1.5), (1.4, 1.6), (2.1, .2)], "steel")
    rim("frame", outline, [(4.8, -.84), (4.1, -.84)], "claw")
    straps(12, 28, -.7)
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
    pair("cheek", [(8.6, 9.8), (12.4, 20.4), (13.4, 27.4), (9.8, 21.8), (4.8, 21.0), (9.0, 17.4), (10.0, 13.4)], .3, 2.9, "plate", bevel=.45, back=False)
    pair("socket", [(1.8, 20.6), (13.4, 24), (13.6, 32), (1.8, 27)], .3, 1.2, "void", back=False)
    pair("eye", [(3.0, 22.3), (8.4, 23.0), (12.4, 28.4), (3.2, 24.9)], 1.1, 2.4, "eye", bevel=.35, back=False)
    pair("pupil", [(6.0, 22.9), (7.3, 23.1), (8.1, 24.5), (7.9, 26.0), (6.9, 26.2), (5.9, 24.8)], 2.3, 2.9, "void", bevel=.2, back=False)
    pair("pupil_spark", [(6.8, 24.5), (7.5, 24.7), (7.4, 25.5), (6.8, 25.3)], 2.8, 3.1, "eye", back=False)
    pair("brow", [(1.4, 24.0), (5.4, 25.4), (13.8, 30.8), (14.2, 34.6), (8.0, 32.4), (1.8, 29.6)], .8, 5.0, "plate", bevel=.75, back=False)
    pair("brow_top", [(2.2, 30.6), (8.2, 33.4), (13.4, 35.6), (12.6, 37.0), (7.6, 39.0), (2.6, 36.0)], .3, 3.3, "plate", bevel=.55, back=False)
    pair("seam", [(2.6, 29.9), (8.0, 32.6), (13.6, 34.9), (13.4, 35.7), (8.0, 33.4), (2.4, 30.8)], .3, 2.3, "crack", back=False)
    prism("snout", [(-3.1, 20.6), (-1.2, 19.8), (1.2, 19.8), (3.1, 20.6), (1.5, 24.4), (1.2, 29.6), (-1.2, 29.6), (-1.5, 24.4)], .6, 5.4, "plate", bevel=.8, back=False)
    pair("nostril", [(.7, 20.7), (2.2, 21.1), (1.3, 22.4)], 5.0, 5.6, "eye", back=False)
    cap("chin", [(0, -1.6), (3.9, 2.6), (6.0, 5.6), (0, 4.6), (-6.0, 5.6), (-3.9, 2.6)], -.3, .9, 2.5, 1.0, "steel")
    prism("chin_in", [(0, .5), (2.5, 3.0), (0, 2.4), (-2.5, 3.0)], 2.3, 2.8, "crack", back=False)
    lap(0, .9, 90, 1.2, 3)
    # ---- the crest and its stone
    cap("crest", [(0, 28.4), (2.7, 32.4), (2.3, 40.2), (0, 46.2), (-2.3, 40.2), (-2.7, 32.4)], -.3, 1.6, 4.9, 1.0, "steel")
    prism("crest_gem", [(0, 31.0), (1.35, 34.2), (0, 40.4), (-1.35, 34.2)], 4.6, 5.75, "gem", bevel=.55, back=False)
    # ---- horns, spikes on the jaw
    for s in (-1, 1):
        P = [(7.0, 37.6, .5, 2.2), (10.6, 39.8, .5, 2.15), (13.8, 41.8, .4, 1.8), (15.7, 44.4, .3, 1.35), (15.9, 47.0, .2, .85), (15.0, 49.4, .2, .12)]
        tube("horn", [(s * x, y, z, r) for x, y, z, r in P], "horn")
        P = [(9.2, 38.95, .5, 2.5), (10.5, 39.75, .5, 2.45)]
        tube("horn_band", [(s * x, y, z, r) for x, y, z, r in P], "steel")
        for x, y, a in ((14.4, 25.2, 8), (12.6, 17.0, 22), (10.6, 12.2, 26)):
            c, d = math.cos(math.radians(a)), -math.sin(math.radians(a))
            b = [(x + d * 1.3, y - c * 1.3, -.7), (x + d * 1.3, y - c * 1.3, 1.1), (x - d * 1.3, y + c * 1.3, 1.1), (x - d * 1.3, y + c * 1.3, -.7)]
            b = [(s * p, q, r) for p, q, r in b]
            pyramid("spike", b if s < 0 else b[::-1], (s * (x + c * 3.4), y + d * 3.4 + 1.2, .4), "steel")
    tilt(("cheek", "socket", "eye", "pupil", "brow", "seam", "snout", "nostril"), .92, .58)
    for ob, _ in K.OBJ:                                                  # the crest leans back to a thin tip above the rim
        if ob.name.startswith("crest"): warp(ob, lambda q: (q.x, q.y, q.z * (1 - .04 * (q.y - 30)) if q.z > 0 else q.z))
    lap(0, 40.6, -90, 1.2, 3)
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
            k = .12 + .5 * a * max(0, 1 - r / 9) + .26 * max(0, 1 - r / 3.0)
            if h(*q, 4) > .97: k = .8
            c = pick(VIO, k)
            return c, tuple(x * (.35 + .65 * min(1, k)) for x in c)
        if mat in ("eye", "crack", "gem"):
            k = {"eye": .72, "crack": .5, "gem": .5}[mat] + .2 * n.y - .16 * n.x
            if mat == "eye" and e > 1.1: k = .95
            if mat == "gem": k = .62 + .3 * n.y - .24 * n.x
            c = pick(VIO, k)
            return c, c
        if mat == "bone": return (lambda c: (c, tuple(x * .55 for x in c)))(facet(BONE, .92, p, n, 0))
        if mat == "steel": return facet(STEEL, .56, p, n, e, occ), None
        if mat == "claw": return facet(STEEL, .5, p, n, e), None
        if mat == "obsidian" and n.z < -.5:                               # the back: the shipped violet sheen, and a thin silver frame line
            t = inside(outline, p.x / 1.18, p.y)
            v = .1 + .78 * math.exp(-((p.x - 4.5 + (p.y - 20) * .12) / 7.5) ** 2) + .1 * (p.y - 20) / 20 - .25 * (t < 3)
            return pick(SHEEN, v), None
        if mat == "horn":
            k = max(0, (p.y - 38.5) / 11)
            ring = -.16 if int(p.y * 1.0 + abs(p.x) * .55) % 3 == 0 else 0
            if k > .1 and abs(math.sin(p.y * 1.1 + p.z * .9) * 1.0 + p.z - 1.6) < .22:
                c = pick(VIO, .45 + .3 * k)
                return c, tuple(x * .8 for x in c)
            return shaded(OBS, .42 + .34 * k + ring, p, n, 9, i, occ), None
        if mat == "void": return pick(OBS, .1), None
        if mat == "lip": return shaded(OBS, .36, p, n, 9, i, occ, .22), None
        if mat == "leather": return shaded(LEATHER, .5, p, n, e, i, occ), None
        if mat == "back_iron": return shaded(STEEL, .35, p, n, e, i, occ), None
        base = {"obsidian": .28, "plate": .56 if name.startswith(("brow", "snout")) else .48}[mat]
        return shaded(OBS, base, p, n, 9, i, occ, .28), None

    disc = np.zeros((40, 40, 4), np.float32)                             # the turning arms of the galaxy, light only, inside the lips
    for b in range(40):
        for a in range(40):
            x, y = (a - 19.5) / 40 * 13, (19.5 - b) / 40 * 13
            r, s = math.hypot(x, y), 0
            t = math.atan2(y, x)
            s = .5 + .5 * math.cos(2 * t + r * .95)
            if r < 6.3 and s > .62: disc[b, a] = [*pick(VIO, .26 + .36 * (1 - r / 7)), 105 * (1 - r / 7.5)]
            if r < 6.0 and h(a, b, 9) > .99: disc[b, a] = [236, 206, 255, 200]
    cards = [aura(3.6, (26, 18, 160), (84, 60, 255), (84, 50, 214), (-24, -7, 24, 55), .20, 85, ring=.8),
             (4, [[(M[0] - 6.5, M[1] - 6.5, 1.3), (M[0] + 6.5, M[1] - 6.5, 1.3), (M[0] + 6.5, M[1] + 6.5, 1.3), (M[0] - 6.5, M[1] + 6.5, 1.3)]], disc)]
    quads, skin, glow = K.bake(paint, {"galaxy": (.45, .14, .8), "eye": (.5, .16, .85), "crack": (.3, .08, .55), "gem": (.4, .14, .7)}, cards)
    c = "%g %g" % M
    return K.write(OUT, "aegis_of_the_abyss", quads, skin, glow, "0.50000 0.00000 90.000 0.017500 -1.600",
                   ["orient manual", "glow FFFFFF 0.12 0.6 1.0", "orbit 3 0 24 0 0 0 1 0 0 1", "orbit 4 %s 1.3 0 0 1 2.4 0 1" % c, "orbit 5 %s 5.4 0 0 1 -1.1 0 1" % c])


# ================================================================ Hero's Shield
def hero():
    K.reset()
    C = (0, 27.4)
    half = [(0, 0), (9.6, 14.5), (14, 29), (13.6, 42.6), (0, 46)]
    outline = half + [(-x, y) for x, y in reversed(half[1:-1])]
    N = len(outline)
    ring = lambda d: mitre(outline, d)
    lerp = lambda a, b, t: (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t)
    prism("plate", ring(1.8), -.7, 0, "back", back=True)
    prism("floor", ring(1.8), 0, .3, "floor", back=False)
    rim("rim", outline, [(2.2, -.95), (1.0, -1.1), (0, -.1), (0, .5), (.5, 1.3), (1.6, 1.5), (2.1, 1.2), (2.25, .1)], "silver")
    rim("rim_line", ring(.75), [(0, 1.2), (.1, 1.6), (.6, 1.7), (.75, 1.3)], "gemline")
    rim("frame", outline, [(4.8, -.84), (4.1, -.84)], "claw")
    straps(16, 34, -.7)
    # ---- the maze, as on the shipped shield: three nested loops round the gem, each broken once, the tangles in the corners and the curls at the foot
    WALLS = []
    def wall(path, w=1.0, z=1.8):
        WALLS.append(path)
        P = [Vector((*p, 0)) for p in path]
        off = []
        for i, p in enumerate(P):
            d1, d2 = (p - P[i - 1]).normalized() if i else None, (P[i + 1] - p).normalized() if i + 1 < len(P) else None
            d1, d2 = d1 or d2, d2 or d1
            m = (Vector((-d1.y, d1.x, 0)) + Vector((-d2.y, d2.x, 0))).normalized()
            off.append(m * (w / 2 / max(.5, m.dot(Vector((-d1.y, d1.x, 0))))))
        poly = [(p - o)[:2] for p, o in zip(P, off)] + [(p + o)[:2] for p, o in reversed(list(zip(P, off)))]
        prism("wall", poly, .2, z, "wall", bevel=.25, back=False)
    pt = lambda r, ry, a: (C[0] + math.cos(math.radians(a)) * r, C[1] + math.sin(math.radians(a)) * ry)
    for r, ry, gap, half in ((4.9, 6.3, 292, 20), (6.9, 8.5, 68, 14), (8.9, 10.7, 202, 12)):
        # eight straight runs a loop; the gap is a corridor's width, its two ends stop on the run they belong to
        a0, a1 = gap + half, gap + 360 - half
        path = [cut(pt, r, ry, a0)] + [pt(r, ry, 22.5 + 45 * k) for k in range(20) if a0 + 4 < 22.5 + 45 * k < a1 - 4] + [cut(pt, r, ry, a1)]
        wall(path)
    for a, r0, r1 in ((68, (4.9, 6.3), (6.9, 8.5)), (180, (6.9, 8.5), (8.9, 10.7)), (0, (4.9, 6.3), (6.9, 8.5)), (292, (6.9, 8.5), (8.9, 10.7))): wall([cut(pt, *r0, a), cut(pt, *r1, a)], .8, 1.7)
    for path in ([(-10.4, 40.2), (-8.0, 41.4), (-5.6, 38.7), (-7.7, 36.5), (-5.9, 34.2)], [(-4.3, 42.2), (-2.1, 40.0), (-2.5, 37.4)],      # the corner tangle with all its bends, the short bar left of the middle
                 [(4.4, 39.6), (7.1, 41.4), (9.8, 39.6), (10.6, 35.8)], [(10.7, 33.6), (9.9, 29.2), (10.1, 24.2)],                     # the right corner, the side bar
                 [(-8.0, 19.0), (-5.6, 14.0), (-2.2, 14.6), (-1.9, 16.6)], [(1.0, 14.6), (5.2, 14.6), (7.9, 19.0)], [(-4.5, 12.3), (-3.0, 9.4), (-.8, 11.6), (-.4, 8.2)], [(4.0, 12.3), (1.7, 9.4), (1.2, 7.0)]): wall(path, 1.05, 1.75)      # the curls and bars at the foot
    # ---- the gem in its claws
    pol = lambda r, ry, z, n=8, st=.5: [(C[0] + math.cos(2 * math.pi * (j + st) / n) * r, C[1] + math.sin(2 * math.pi * (j + st) / n) * ry, z) for j in range(n)]
    loft("setting", [pol(3.9, 5.2, .2), pol(3.8, 5.1, 2.0), pol(3.4, 4.6, 2.5), pol(2.9, 4.0, 2.2), pol(2.8, 3.9, .4)], "silver", cap0=False, cap1=False)
    hexa = ((1, -.4), (1, .4), (0, 1), (-1, .4), (-1, -.4), (0, -1))
    loft("gem", [[(C[0] + x * a, C[1] + y * b, z) for x, y in hexa] for a, b, z in ((2.7, 3.9, .5), (2.7, 3.9, 2.5), (1.35, 2.1, 3.75))], "gem", cap0=False)
    for k in (1, -1):                                                    # two claws, top and foot, that stay on the setting and clear of the gem
        q = [(-.9, .55), (-.6, -.75), (.6, -.75), (.9, .55)]
        cap("claw", [(C[0] + a, C[1] + k * (4.8 + b)) for a, b in (q if k > 0 else q[::-1])], 1.4, 2.4, 3.0, .35, "silver")
    # ---- crown, shoulder caps, foot: silver, with real ice growing behind the shoulders
    cap("crown", [(-2.7, 44.0), (0, 42.2), (2.7, 44.0), (2.1, 47.0), (0, 50.6), (-2.1, 47.0)], -.3, 1.0, 2.3, .8, "silver")
    prism("crown_gem", [(0, 43.8), (1.0, 45.2), (0, 47.8), (-1.0, 45.2)], 2.1, 2.9, "gem", bevel=.4, back=False)
    cap("foot", [(0, -2.6), (2.7, 1.8), (2.2, 4.2), (0, 6.2), (-2.2, 4.2), (-2.7, 1.8)], -.3, .9, 2.2, .8, "silver")
    prism("foot_gem", [(0, .2), (.8, 2.2), (0, 4.0), (-.8, 2.2)], 2.0, 2.6, "gem", back=False)
    for s in (-1, 1):
        q = [(10.8, 44.2), (11.5, 41.2), (13.2, 38.0), (14.7, 40.6), (14.2, 43.6)]
        cap("shoulder", [(s * x, y) for x, y in (q if s > 0 else q[::-1])], -.3, .9, 2.0, .7, "silver")
        lap(s * 13.4, 42.4, 45 if s < 0 else 135, 1.2, 2.6)
    lap(0, 45.4, -90, 1.2, 2.6)
    lap(0, 1.0, 90, 1.0, 2.8)
    for s in (-1, 1):
        for x, y, a, l, r in ((12.2, 42, 16, 7.2, 1.25), (13.4, 40.2, 44, 5.4, 1.0), (9.8, 43, 2, 4.6, .9)):
            t = math.radians(a)
            d = Vector((s * math.sin(t), math.cos(t), 0))
            tube("ice", [(*(Vector((s * x, y, .2)) + d * u)[:3], v) for u, v in ((0, r * .9), (l * .68, r), (l, .08))], "ice", 5)
    SHARDS = [(-18.9, 31.5, .85, 1.7), (18.9, 28.0, .85, 1.7), (13.6, 12.5, .65, 1.3), (-14.4, 14.5, .65, 1.3)]
    for j, (x, y, r, l) in enumerate(SHARDS): octa("shard", (x + .6, y, .3), r * .8, l, "shard", 5 + j)      # four ice shards that hover at the rim, each turning on its own spot

    widen(1.14)

    def paint(mat, p, n, e, i, occ, name):
        x, y = p.x / 1.14, p.y
        if mat == "gem":                                                 # one flat tone a facet, one bright facet, a deep core
            if name != "gem": k = .66 + .34 * (-n.x * .6 + n.y * .8) * (n.z < .9)
            elif n.z < .1: k = .2
            elif n.z > .9: k = .2 if (p.x - C[0]) * 1.3 - (p.y - C[1]) > -.3 else .4
            else: k = .56 - .3 * n.x + .34 * n.y
            c = pick(GEM, max(.17, min(.99, k)))
            return c, tuple(v * .8 for v in c)
        if mat == "gemline":
            c = pick(GEM, .42 + .25 * n.y)
            return c, tuple(v * .5 for v in c)
        if mat == "shard":
            c = pick(ICE, .62 + .3 * n.y - .16 * n.x)
            return c, tuple(v * .8 for v in c)
        if mat == "floor":
            rho = math.hypot(x, (y - C[1]) * .8)
            k = 1.42 - .068 * rho                                          # pale by the gem, deeper toward the rim
            d = min(math.hypot(x - a[0] - t * (b[0] - a[0]), y - a[1] - t * (b[1] - a[1])) for w in WALLS for a, b in zip(w, w[1:])
                    for t in [max(0, min(1, ((x - a[0]) * (b[0] - a[0]) + (y - a[1]) * (b[1] - a[1])) / ((b[0] - a[0]) ** 2 + (b[1] - a[1]) ** 2)))]) - .5
            if d < .45: k -= .24                                          # the foot of a wall lies in its shade
            if inside(outline, x, y) < 2.9: k -= .2
            a = (math.degrees(math.atan2(y - C[1], x)) + 360) % 360         # the gem's light: strong in the inner corridor, then through each opening and round the bend
            o = lambda r, ry: inside([pt(r, ry, 22.5 + 45 * q) for q in range(8)], x, y)
            g = lambda gap: abs((a - gap + 180) % 360 - 180)
            lit = 0
            if o(4.9, 6.3) > 0: lit = 1
            elif o(6.9, 8.5) > 0: lit = .9 * max(0, 1 - g(292) / 150)
            elif o(8.9, 10.7) > 0: lit = .75 * max(0, 1 - g(68) / 110)
            lit = math.floor(lit * 6 + .5) / 6
            c = pick(PALE, k)
            if lit: c = tuple(np.array(c) * (1 - lit * .7) + np.array(GEM[3]) * lit * .7)
            g = math.floor(max(0, 1 - rho / 14.5) * 8 + .5) / 8                # the ice itself is palest round the gem and falls off in steps
            if not lit and not g: return c, None
            return c, np.array(c) * (.6 + .8 * g) * (1 - .5 * lit) + np.array((30, 170, 255)) * lit * .6
        if mat == "ice":
            k = .5 + .24 * n.y + .2 * n.x * -1 + .12 * n.z
            if e < .9: k += .2
            c = pick(ICE, k)
            return c, None
        if mat == "wall" and n.z > .9:                                    # the tops catch the gem's light
            c = SILVER[5]
            return c, tuple(v * (.6 + .35 * max(0, 1 - math.hypot(x, y - C[1]) / 16)) for v in c)
        if mat == "wall": return SILVER[5 if n.z > .9 else 4 if n.y > .5 else 3 if n.z > .3 else 1] if n.y > -.5 or n.z > .9 else SILVER[1 if n.z > .3 else 0], None      # bright tops, dark flanks
        if mat == "claw": return facet(SILVER, .5, p, n, e), None
        if mat == "back":                                                 # broad facets like the shipped back, a thin silver frame line
            t = inside(outline, x, y)
            v = .5 + (.16, -.04, .1, -.1)[min(3, int((p.x + 16) / 8.1))] + (.1 if p.y - 38 > abs(p.x) * .3 else 0) - .22 * (t < 3)
            return pick(PALE, v), None
        if mat == "leather": return shaded(LEATHER, .5, p, n, e, i, occ), None
        return facet(SILVER, .5, p, n, e, occ), None

    cards = [aura(3.8, (10, 64, 170), (60, 170, 255), (66, 158, 226), (-25, -8, 25, 56), .08, 85, ring=.8, spots=[(x, y, 3.2) for x, y, *_ in SHARDS])]
    quads, skin, glow = K.bake(paint, {"gem": (.05, .2, .34)}, cards)
    return K.write(OUT, "heros_shield", quads, skin, glow, "0.50000 0.00000 90.000 0.018000 -2.600",
                   ["orient manual", "glow FFFFFF 0.08 0.8 1.0", "orbit 3 0 24 0 0 0 1 0 0 1", *["orbit %d %g %g 0.3 0 1 0 %g %g 1" % (5 + j, x, y, 2.2 if j % 2 else -2.2, 90 * j + 20) for j, (x, y, *_) in enumerate(SHARDS)]])


# ================================================================ Thunder Shield
def thunder():
    K.reset()
    R, S = 22.0, 5                                                       # radius, storm plates
    at = lambda r, a: (math.cos(math.radians(a)) * r, math.sin(math.radians(a)) * r)
    poly = lambda r, n=12, st=.5: [at(r, 360 * (j + st) / n) for j in range(n)]
    dome = lambda r: 1.5 * (1 - (r / R) ** 2)                            # the face swells toward the boss
    obj("plate", [(*p, -.7) for p in poly(R - 1.9, 20)] + [(0, 0, -.7)], [((j + 2) % 20, j + 1, j, 20) for j in range(0, 20, 2)], "wood")
    obj("storm", [(*p, 1.25) for p in poly(R - 1.9, 20)] + [(0, 0, 1.25)], [(j, j + 1, (j + 2) % 20, 20) for j in range(0, 20, 2)], "storm")
    rim("rim", poly(R, 20), [(2.3, -.95), (1.0, -1.15), (0, -.1), (0, .7), (.6, 1.6), (1.8, 1.7), (2.6, 0)], "rim")
    rim("frame", poly(17.6, 10), [(.7, -.84), (0, -.84)], "claw")
    straps(-7, 7, -.7)
    # ---- five swept plates; the jagged gaps between them are the lightning
    rad = [7.6, 10.2, 12.6, 14.9, 17.2, 19.6]
    zig = [0, 9, -4, 7, -3, 2]
    SW = 5.0                                                            # degrees of swirl a unit: the shipped shield's arms
    edge = lambda k, gap: [at(r, 72 * k + 18 + (r - 7.6) * SW + z + gap * 57.3 / r) for r, z in zip(rad, zig)]
    for k in range(S):
        a, b = edge(k, .95), edge(k + 1, -.95)
        a0, b0 = [math.degrees(math.atan2(p[1], p[0])) for p in (a[-1], b[-1])]
        if b0 < a0: b0 += 360
        arc = [at(rad[-1], a0 + (b0 - a0) * t) for t in (.33, .67)]
        ob = prism("storm_plate%d" % k, a + arc + b[::-1], .05, .95, "steel", bevel=.35, back=False)
        warp(ob, lambda c: (c.x, c.y, c.z + dome(math.hypot(c.x, c.y)) if c.z > .3 else c.z))
        E = [at(6.9, 72 * k + 15)] + edge(k, 0) + [at(20.6, 72 * k + 81)]      # the arm itself: one raised bevelled strip that stands level with the plates, so no wall hides it from the side
        strip("arm", [(*q, 1.12 + dome(math.hypot(*q)) + (.7 if j == 7 else 0), (.62, .72, .74, .72, .7, .66, .6, .4)[j]) for j, q in enumerate(E)], "bolt")
        bend = lambda r: 72 * k + 54 + (r - 7.6) * SW
        u, v = [math.degrees(math.atan2(p[1], p[0])) for p in (a[3], b[3])]      # the shipped shield's inner ring, broken where the lightning runs through
        if v < u: v += 360
        strip("ridge", [(*at(14.9, u + 3 + (v - u - 6) * t), 1.45 + dome(14.9), .75) for t in (0, .25, .5, .75, 1)], "rim", .6 + dome(14.9))
        x, y = at(17.6, bend(17.6) - 8)                                   # one storm rune a plate, the shipped double bar with its slanted link, the link kept thin
        z = .95 + dome(17.6)
        for n, pts in enumerate(([(-1.8, .55), (1.8, .55), (1.8, 1.4), (-1.8, 1.4)], [(-1.8, -1.4), (1.8, -1.4), (1.8, -.55), (-1.8, -.55)], [(1.0, -.55), (1.3, -.55), (-1.0, .55), (-1.3, .55)])):
            ob = prism("rune_link" if n == 2 else "rune", [(x + p, y + q) for p, q in pts], z - .2, z + (.12 if n == 2 else .3), "dim", back=False)
            turn(ob, math.degrees(math.atan2(y, x)) - 90, "z", (x, y, 0))
        F = [at(r, 72 * k + 18 + (r - 7.6) * SW + d) for r, d in ((12.6, 0), (13.2, 9), (12.2, 15), (12.9, 23))]   # a forked branch off each seam
        wide = [.55, .5, .4, .1]
        fork = [at(math.hypot(*p) - w, math.degrees(math.atan2(p[1], p[0]))) for p, w in zip(F, wide)] + [at(math.hypot(*p) + w, math.degrees(math.atan2(p[1], p[0]))) for p, w in reversed(list(zip(F, wide)))]
        prism("fork", fork[::-1], .6 + dome(12), 1.2 + dome(12), "dim", back=False)
        for r, da in ((17.6, 14), (10.6, 0)):
            x, y = at(r, bend(r) + da)
            z = .9 + dome(r)
            turn(box("rivet", (x - .55, y - .55, z - .3), (x + .55, y + .55, z + .55), "rivet", open_faces=("-z",)), bend(r), "z", (x, y, 0))
    # ---- five small clamps on the rim where the arms end, and the shipped shield's eight rim studs between them
    for k in range(S):
        a = 72 * k + 18 + (19.6 - 7.6) * SW + 2
        def clamp(name, pts, z0, z1, mat, **o): turn(prism(name, pts, z0, z1, mat, **o), a, "z")
        turn(cap("clamp", [(18.8, -1.7), (22.2, -2.1), (22.5, 0), (22.2, 2.1), (18.8, 1.7), (17.6, 0)], .3, 1.5, 2.5, .75, "rim"), a)      # laid on the front of the rim
        turn(box("clamp_wrap", (21.5, -.8, -1.1), (22.35, .8, 1.3), "rim", open_faces=("-x",)), a)                                       # a narrow strip round its edge
        x, y = at(21.9, a)
        lap(x, y, a + 180, 1.0, 2.6)
        clamp("clamp_rune", [(18.5, -.35), (19.8, -.35), (19.6, -.95), (21.4, .35), (20.1, .35), (20.3, .95)], 2.3, 2.75, "dim", back=False)
    for k in range(8):
        a = 45 * k + 15
        if min(abs((a - (72 * j + 80) + 180) % 360 - 180) for j in range(S)) < 9: a += 11      # a stud never sits under a clamp
        x, y = at(20.75, a)
        turn(box("rim_stud", (x - .6, y - .6, 1.4), (x + .6, y + .6, 2.0), "rivet", open_faces=("-z",)), a, "z", (x, y, 0))
    # ---- the boss: two stepped rings round the storm face of the shipped shield, a small bolt on its brow
    r12 = lambda r, z, n=12: [(*p, z) for p in poly(r, n)]
    loft("boss", [r12(8.2, .4), r12(8.2, 3.2), r12(7.2, 4.2), r12(6.2, 4.2), r12(5.7, 3.3)], "rim", cap0=False, cap1=False)
    prism("boss_floor", poly(5.9), 1, 3.3, "storm_dark", back=False)
    pair("face_brow", [(.5, .9), (4.6, 2.5), (4.3, 4.0), (2.3, 4.7), (1.3, 2.7), (.5, 2.0)], 3.2, 5.4, "steel1", bevel=.4, back=False)
    pair("face_eye", [(1.1, -.1), (3.6, .2), (4.2, 1.9), (1.2, .9)], 3.2, 4.3, "bolt", back=False)
    pair("face_cheek", [(1.3, -.6), (1.3, -1.9), (2.6, -1.9), (3.9, -2.7), (4.4, -.6)], 3.2, 4.8, "steel2", bevel=.35, back=False)
    prism("face_nose", [(-1.0, -1.7), (1.0, -1.7), (.5, 1.9), (-.5, 1.9)], 3.2, 5.8, "steel1", bevel=.35, back=False)
    prism("face_mouth", [(-2.7, -2.7), (-2.3, -3.8), (2.3, -3.8), (2.7, -2.7), (1.2, -2.5), (-1.2, -2.5)], 3.2, 4.0, "bolt", back=False)
    for x in (-1.5, 0, 1.5): box("face_tooth", (x - .3, -4.0, 3.2), (x + .3, -2.4, 4.6), "steel1", open_faces=("-z",))
    prism("face_jaw", [(-2.9, -4.1), (-1.2, -5.3), (1.2, -5.3), (2.9, -4.1)], 3.2, 4.9, "steel2", bevel=.35, back=False)
    prism("thunderbolt", [(.9, 5.6), (-1.0, 3.6), (-.1, 3.6), (-.7, 1.9), (1.1, 4.1), (.2, 4.1)], 4.6, 6.0, "bolt", back=False)
    for j in range(6):
        x, y = at(6.7, 60 * j)
        turn(box("boss_stud", (x - .4, y - .4, 4.1), (x + .4, y + .4, 4.6), "rivet", open_faces=("-z",)), 60 * j, "z", (x, y, 0))

    for ob, _ in K.OBJ:                                                  # with the shield lowered the holder's shoulder reaches z 1.22: the face has to stand before it
        if ob.name.startswith(("storm_plate", "arm", "ridge", "rune", "fork", "rivet")): warp(ob, lambda q: (q.x, q.y, q.z + .25 if q.z > .3 else q.z))
    for ob, _ in K.OBJ:                                                  # the face keeps its height over the plates; only its seat came down
        if ob.name.startswith(("boss", "face", "thunderbolt")): warp(ob, lambda q: (q.x, q.y, .1 + (q.z - .1) * .86))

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
        if mat in ("bolt", "dim"):
            k = .62 + .25 * n.y - .18 * n.x + (.12 if n.z > .8 else -.1)
            if e < .9: k = .95
            # what leads: arms, eyes and mouth; then the brow bolt; the runes a mid blue; forks and clamp marks lowest
            if name.startswith("arm"):
                c = BOLT[5 if n.z > .8 else 3 if n.y > 0 else 2]
                return c, c
            f = {"rune": .85, "fork": .5, "clamp": .6}.get(name.split("_")[0].split(".")[0], 1)
            if name.startswith("rune_link"): return BOLT[0], None
            if f < 1:
                c = BOLT[2 if n.z > .8 else 1 if n.y > 0 else 0]
                return c, tuple(x * f for x in c)
            c = pick(BOLT, k)
            return c, c
        if mat == "storm":
            k = .34 - seam(p) * .12 if n.z > .5 else .1                     # the channel beside an arm: dark blue, so the arm stands out
            c = pick([NAVY[0], NAVY[1], (12, 50, 116), (16, 78, 160)], k * 2.6)
            return c, tuple(x * .3 for x in c)
        if mat == "storm_dark":
            return pick(NAVY, .3 - .02 * math.hypot(p.x, p.y)), None
        if mat in ("steel1", "steel2"): return shaded(RIMB, .52 if mat == "steel1" else .5, p, n, 9, i, occ * .6, .24), None
        if mat == "steel":
            v = {0: .54, 1: .44, 2: .50, 3: .42, 4: .52}[int(name[11])]
            if n.z > .7 and e > 1.2:                                       # beaten steel: short strokes along the sweep
                t = math.degrees(math.atan2(p.y, p.x)) - math.hypot(p.x, p.y) * SW
                v += .09 * ((math.floor(t / 7) % 2) - .5)
            return shaded(NAVY, v, p, n, 9, i, occ * .7, .32), None
        if mat == "rivet": return pick(RIMB, .7 + .2 * n.y - .15 * n.x), None
        if mat == "claw": return facet(RIMB, .5, p, n, e), None
        if mat == "wood":                                                 # the back: upright planks in a few even tones, a thin steel frame ring
            r, x = math.hypot(p.x, p.y), p.x + 24
            v = .5 + (.12, 0, .06, -.08, .02)[int(x / 4) % 5] - .2 * (x % 4 < .5) + .1 * (3.5 <= x % 4) - .2 * (r > 19.4)
            return pick(NAVY, v), None
        if mat == "leather": return shaded(LEATHER, .7, p, n, e, i, occ), None
        return facet(RIMB, .46, p, n, e, occ), None

    def arcs(seed, r0, n, lo):
        """Lightning that jumps round the rim: broken jagged pixel arcs, light only."""
        Z, im, body = 116, np.zeros((116, 116, 4), np.float32), np.zeros((116, 116, 4), np.float32)
        for k in range(n):
            a = 360 / n * k + 20 * h(k, seed)
            pts = []
            for s in range(9):
                pts.append(at(r0 + (h(k, s, seed) - .5) * 1.7 * (0 < s < 8), a + s * lo / 8))
            for u, v in zip(pts, pts[1:]):
                for s in range(24):
                    x, y = lerp2(u, v, s / 24)
                    i, j = int((x / 58 + .5) * Z), int((.5 - y / 58) * Z)
                    for dx, dy, al in ((0, 0, 110), (1, 0, 36), (-1, 0, 36), (0, 1, 36), (0, -1, 36)):
                        if im[j + dy, i + dx, 3] < al: im[j + dy, i + dx] = [*(BOLT[3] if al > 100 else BOLT[1]), al]
                    body[j, i] = [*(c * .75 for c in BOLT[3]), 255]          # the spark itself is a solid pixel, so it stays blue on gold
        return im, body
    sq = lambda z: [[(-29, -29, z), (29, -29, z), (29, 29, z), (-29, 29, z)]]
    cards = [aura(3.8, (8, 42, 170), (44, 130, 255), (34, 98, 214), (-28, -28, 28, 28), .16, 85, ring=.8), (4, sq(.4), *arcs(3, 23.4, 5, 17))]
    quads, skin, glow = K.bake(paint, {"bolt": (.12, .45, .75)}, cards)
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
