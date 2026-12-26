"""Wavecaller Staff rework, version 2 (the approved look; hand placement of the original, lighter aura), PREVIEW ONLY (nothing here is read by the mod).

Needs Blender as a Python module (pip install bpy pillow numpy). Run:  python -B build_staff.py
The geometry is scripted (sweeps, boxes, a cube-sphere, pixel plates), assembled as a Blender scene (staff.blend) and exported from
that scene to staff_mesh.txt in the format WeaponRenderer reads; the two skins are painted by this script, pixel by pixel.
1 unit = 1 texel = place scale 0.0152 block. y runs along the staff; the fork opens along x, the plane the
original's fork opens in (version 1 turned it a quarter; the frame, the ground and the hand then showed it edge-on or crosswise).
"""
import math, os, sys
import bpy
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6))
sys.path.insert(0, os.path.join(ROOT, "tools"))
sys.dont_write_bytecode = True
import gen_weapon_models as G  # noqa: E402  (plate() and Atlas are reused, nothing there is run)

SKIN = 256
G.TS = SKIN
SCALE, GRIP_Y, ORB = 0.0152, 51.0, np.array([0.0, 131.0, 0.0])
ORB_R = 9.5

# the Adept's own colours (textures/entity/gacha/wavecaller.png), dark to light
NAVY = [(10, 16, 40), (16, 27, 66), (23, 40, 92), (34, 58, 124), (58, 92, 168)]
GOLD = [(104, 60, 20), (168, 104, 30), (224, 156, 46), (255, 210, 96), (255, 246, 190)]
CORAL = [(122, 34, 22), (178, 50, 24), (232, 88, 52), (255, 134, 96), (255, 190, 156)]
WATER = [(10, 44, 96), (14, 78, 142), (22, 124, 184), (46, 178, 214), (124, 226, 240), (232, 254, 255)]


def c4(rgb, a=1.0): return (rgb[0] / 255, rgb[1] / 255, rgb[2] / 255, a)
def tone(ramp, k): return c4(ramp[int(max(0, min(len(ramp) - 1, k)))])
def h(*k): return G.hsh(*k)


class Rec:
    """Collects quads per layer: 0 body, 2 glow, 3.. orbit groups (the same numbers as in the mesh file)."""
    def __init__(self): self.q, self.layer, self.lit, self.parts = [], 0, False, {}
    def quad(self, _layer, pts, out):
        m = G.Mesh(); m.quad(0, pts, out)
        for (_, p, n) in m.quads:
            self.q.append((self.layer, p, n))
            if self.lit and self.layer == 0: self.q.append((2, p, n))          # glow pass on the same quad


R, A = Rec(), G.Atlas()


def basis(t, ref):
    n = np.cross(ref, t); n /= np.linalg.norm(n)
    return n, np.cross(t, n)


def sweep(path, half, paint, ref=(0, 0, 1), caps=True, inward=False, aura=False):
    """A square bar along a path. half[i] = (across, along ref). paint(side, i, w, j, len) -> (rgba, glow); j counts from the start of the path."""
    P = [np.array(p, float) for p in path]
    half = [(x, x) if np.isscalar(x) else x for x in half]
    ref = np.array(ref, float)
    rings, d = [], [0.0]
    for i, p in enumerate(P):
        t = P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]; t /= np.linalg.norm(t)
        n, b = basis(t, ref)
        a, c = half[i]
        rings.append([p + n * a * s + b * c * u for s, u in ((-1, -1), (1, -1), (1, 1), (-1, 1))])
        if i: d.append(d[-1] + np.linalg.norm(p - P[i - 1]))
    L = max(1, math.ceil(d[-1] / (3 if aura else 1)))                      # an aura shell needs few texels
    for k in range(4):
        w = 1 if aura else max(1, math.ceil(2 * max(x[k % 2] for x in half) - 0.01))
        u, v = A.alloc(w, L)
        A.paint(u, v, w, L, lambda x, y: paint(k, int(x), w, L - 1 - int(y), L))
        for i in range(len(P) - 1):
            a0, a1, b0, b1 = rings[i][k], rings[i][(k + 1) % 4], rings[i + 1][k], rings[i + 1][(k + 1) % 4]
            v0, v1 = v + L - d[i] / d[-1] * L, v + L - d[i + 1] / d[-1] * L
            out = (a0 + a1 + b0 + b1) / 4 - (P[i] + P[i + 1]) / 2
            R.quad(0, [tuple(a0) + (u, v0), tuple(a1) + (u + w, v0), tuple(b1) + (u + w, v1), tuple(b0) + (u, v1)], -out if inward else out)
    if caps:
        for i, s in ((0, -1), (-1, 1)):
            if min(half[i]) < 0.3: continue
            w = max(1, math.ceil(2 * max(half[i]) - 0.01)); u, v = A.alloc(w, w)
            A.paint(u, v, w, w, lambda x, y: paint(4, int(x), w, 0 if s < 0 else L - 1, L))
            uv = [(u, v + w), (u + w, v + w), (u + w, v), (u, v)]
            R.quad(0, [tuple(rings[i][k]) + uv[k] for k in range(4)], (P[1] - P[0]) * s if i == 0 else P[-1] - P[-2])


def bar(y0, y1, hw, paint, **kw):
    sweep([(0, y0, 0), (0, y1, 0)], [hw] * 2, paint, **kw)


# ---------------------------------------------------------------- paints
def gold(bands=0, salt=0):
    def f(side, i, w, j, L):
        k = (3.3 if i == 0 else 1.0 if i == w - 1 else 2.0) + (0.9 if h(j // 2, side, salt) > 0.86 else 0)      # polished: a lit edge, a flat, a shaded edge, a few glints
        if j == L - 1: k += 1.2
        if j == 0: k -= 1.1
        if bands and j % bands == 0: k -= 1.3
        if bands and j % bands == 1: k += 0.8
        if side == 4: k = 3
        k = round(k)
        return tone(GOLD, k), c4(GOLD[3], 0.26) if k >= 3 else c4(GOLD[2], 0.12)       # the orb's light on polished gold (only drawn where the part is lit)
    return f


def shaft_paint(y0):
    """Navy lacquer, a lit left edge, and a water rune-line that winds round the four sides (glows)."""
    def f(side, i, w, j, L):
        y = y0 + j
        k = 1.7 + (1.2 if i == 0 else -0.8 if i == w - 1 else 0.2) + (h(i, j // 3, side) - 0.5) * 0.9
        g = None
        turn = (y + side * 6 + i * 1.6) % 24
        if side < 4 and turn < 2.0:
            return tone(WATER, 4), c4(WATER[3], 0.95)
        if side < 4 and turn < 3.2:
            return tone(WATER, 1), c4(WATER[1], 0.5)
        return tone(NAVY, round(k)), g
    return f


def wrap(side, i, w, j, L):
    """Coral cloth: slanted turns, a dark line between them and gold-thread diamonds."""
    t = (j + (i if side % 2 else w - i)) % 5
    k = [0, 2, 3, 2, 1][t] + (0.6 if i == 0 else -0.6 if i == w - 1 else 0)
    if t == 2 and i == w // 2 and side < 4 and (j // 5) % 2 == 0: return tone(GOLD, 4), None
    return tone(CORAL, round(k)), None


def crystal(side, i, w, j, L):
    k = [3, 4, 2, 3, 3][side] + (1 if i == 0 else 0) + (h(i, j, side, 5) > 0.8) + (1.4 * j / L)
    c = WATER[int(min(5, k))]
    return c4(c), c4(c, 0.55)


def flat_glow(rgb, a0, a1=None, noise=0.0, salt=0):
    a1 = a0 if a1 is None else a1
    def f(side, i, w, j, L):
        a = a0 + (a1 - a0) * j / max(1, L - 1)
        return None, c4(rgb, max(0.0, a * (1 - noise * h(j // 3, side, salt))))
    return f


# ---------------------------------------------------------------- the orb (a cube blown up to a sphere: square texels, no poles)
def cube_sphere(r, n, tx, paint, inward=False, at=ORB):
    for ax in range(3):
        for s in (-1, 1):
            u, v = A.alloc(tx, tx)
            def pt(a, b):
                a, b = math.tan(a * math.pi / 4), math.tan(b * math.pi / 4)
                p = np.zeros(3); p[ax] = s; p[(ax + 1) % 3] = a; p[(ax + 2) % 3] = b
                return p / np.linalg.norm(p)
            A.paint(u, v, tx, tx, lambda x, y: paint(pt(2 * x / tx - 1, 2 * y / tx - 1)))
            for i in range(n):
                for j in range(n):
                    q = [(i, j), (i + 1, j), (i + 1, j + 1), (i, j + 1)]
                    pts = [tuple(at + r * pt(2 * a / n - 1, 2 * b / n - 1)) + (u + a * tx / n, v + b * tx / n) for a, b in q]
                    mid = pt(2 * (i + .5) / n - 1, 2 * (j + .5) / n - 1)
                    R.quad(0, pts, -mid if inward else mid)


def sea(p):
    """Rolling swell: bands that wind round the orb, foam on the crests, deep navy in the troughs."""
    a = math.atan2(p[2], p[0])
    f = math.sin(5.2 * p[1] + 1.5 * math.sin(2 * a + 2.2 * p[1]) + 0.7 * math.sin(3 * a - 3 * p[1]))
    k = 1.9 + 1.45 * f + 0.5 * p[1]
    k = 5 if abs(f - 0.62) < 0.07 else min(k, 4)                              # a thin line of foam along each crest
    k = int(max(0, min(5, round(k))))
    return c4(WATER[k]), c4(WATER[k], [0.34, 0.30, 0.28, 0.26, 0.22, 0.32][k])


def caustic(p):
    """The film of water over the orb: thin light lines only, the rest clear."""
    a = math.atan2(p[2], p[0])
    f = abs(math.sin(3 * a + 2.4 * math.sin(3.1 * p[1])) + math.sin(6 * p[1] + 2 * a))
    if f < 0.13: return None, c4(WATER[4], 0.42)
    if f < 0.26: return None, c4(WATER[3], 0.16)
    return None, None


# ---------------------------------------------------------------- water ribbons
def ribbon(path, axis_out, w, paint):
    """A two-sided strip along a path; axis_out(i) = the direction across the strip."""
    L = max(1, math.ceil(sum(np.linalg.norm(np.array(b) - a) for a, b in zip(path, path[1:]))))
    L = min(L, 120)
    u, v = A.alloc(L, w)
    A.paint(u, v, L, w, lambda x, y: (None, paint(x / L, int(y), w)))
    n = len(path) - 1
    for i in range(n):
        a, b = np.array(path[i]), np.array(path[i + 1])
        da, db = axis_out(i) * w / 2, axis_out(i + 1) * w / 2
        ua, ub = u + L * i / n, u + L * (i + 1) / n
        q = [tuple(a - da) + (ua, v + w), tuple(b - db) + (ub, v + w), tuple(b + db) + (ub, v), tuple(a + da) + (ua, v)]
        nn = np.cross(b - a, da)
        R.quad(0, q, nn); R.quad(0, q, -nn)


def stream(t, y, w):
    """Bright head, fading tail; foam on the leading edge and broken pixels toward the tail."""
    a = 0.25 + 0.75 * min(1.0, t * 1.4)
    if h(int(t * 60), y, 9) > 0.35 + t * 1.3: return c4(WATER[2], 0.10 * a)
    k = 5 if y == 0 else 4 if y < w - 1 else 3
    return c4(WATER[k], a * (0.95 if y == 0 else 0.62))


def drop(p, s):
    """A water droplet: a small bright cube (drawn solid, then lit)."""
    p = np.array(p, float)
    sweep([p - (0, s, 0), p + (0, s, 0)], [(s, s)] * 2, lambda side, i, w, j, L: (tone(WATER, 5 if i == 0 and j else 3), c4(WATER[3], 0.50)))


# ================================================================ the staff
def part(name, layer=0, lit=False):
    R.layer, R.lit = layer, lit
    R.parts.setdefault(name, len(R.q))


def tine_path(s):
    return [(s * x, y, 0) for x, y in ((1.5, 110.5), (6.5, 111.8), (11, 115), (14.2, 120), (15.8, 126), (15.8, 132), (14.6, 138), (13.2, 143.5))]


TINE_HALF = [2.3, 2.2, 2.0, 1.8, 1.6, 1.45, 1.3, 1.2]
CURL = G.ascii_mask(["..####...", ".######..", "##...###.", "##.#..##.", "##.##.###", ".####.###", "..##..###", ".....###.", "....###.."])
LEAF_SIDE = G.ascii_mask(["....#....", "....#....", "...##....", "...##....", "...###...", "..####...", "..####...", "..#####..", "..#####..", "..#####..", "..#####..", "...####..", "...####.#", "...######", "...#####.", "...####..", "...###..."])
LEAF_MID = G.ascii_mask(["....#....", "....#....", "...###...", "...###...", "...###...", "..#####..", "..#####..", "..#####..", ".#######.", ".#######.", ".#######.", ".#######.", "..#####..", "..#####..", "...###...", "#..###..#", "##.###.##", ".#######.", "..#####..", "...###..."])


def edge_dist(m, i, j):
    H, W = m.shape
    return min([abs(a - i) + abs(b - j) for b in range(-1, H + 1) for a in range(-1, W + 1) if not (0 <= a < W and 0 <= b < H and m[b, a])])


def blade_paint(m, s=1):
    """Gold rim, water-crystal heart with a white ridge."""
    def f(i, j, front):
        if m.shape[0] - 3 > j and edge_dist(m, i, j) >= 2:
            c = WATER[5 if i == m.shape[1] // 2 else 4 if (i < m.shape[1] // 2) else 3]
            return c4(c), c4(c, 0.45)
        lit = i <= m.shape[1] // 2
        return tone(GOLD, (3 if lit else 2) + (1 if j < 3 else 0) - (1 if j > m.shape[0] - 3 else 0)), c4(GOLD[3], 0.18 if lit else 0.08)
    return f


def build():
    # foot: a water crystal held by gold steps
    part("foot", lit=True)
    sweep([(0, 0, 0), (0, 4.5, 0), (0, 8, 0)], [0.25, 1.9, 1.3], crystal, caps=False)
    part("foot_gold")
    bar(7, 9, 2.7, gold(salt=1)); bar(9, 13, 2.2, gold(3, 2)); bar(13, 14.2, 2.8, gold(salt=3))
    # shaft: 3.2 units thick (0.049 block; the old one is 0.100, its grip 0.138)
    part("shaft", lit=True)
    bar(14.2, 41, 1.6, shaft_paint(14)); bar(61, 103, 1.6, shaft_paint(61))
    part("grip")
    bar(41, 61, 1.95, wrap)
    part("bands")
    for y in (40, 60.6): bar(y, y + 1.6, 2.5, gold(salt=int(y)))
    for y in (26, 82): bar(y, y + 1.2, 2.1, gold(salt=y)); bar(y + 2.4, y + 3.2, 1.9, gold(salt=y + 1))
    # collar: stepped, with a pearl-white water gem on the front and the back
    part("collar", lit=True)
    bar(101, 102.4, 2.5, gold(salt=20)); bar(102.4, 105.6, 2.0, gold(2, 21)); bar(105.6, 107, 3.0, gold(salt=22)); bar(107, 111.5, 2.5, gold(salt=23)); bar(111.5, 113, 3.3, gold(salt=24)); bar(113, 115, 2.2, gold(salt=25))
    part("collar_gems", lit=True)
    for s in (-1, 1): sweep([(0, 104, s * 1.9), (0, 104, s * 3.2)], [1.7, 1.1], crystal, ref=(0, 1, 0))
    # the open fork
    part("tines", lit=True)
    for s in (-1, 1): sweep(tine_path(s), TINE_HALF, gold(7, 30 + s), caps=False)
    part("cradle", lit=True)
    for s in (-1, 1): sweep([(0, 111, s * 1.5), (0, 113, s * 5), (0, 117, s * 8), (0, 121.5, s * 9.6)], [1.5, 1.3, 1.0, 0.5], gold(5, 40 + s), ref=(1, 0, 0), caps=False)
    part("curls", lit=True)
    for s in (-1, 1):
        m = CURL if s < 0 else CURL[:, ::-1]
        G.plate(R, A, m, -23.4 if s < 0 else 14.4, 114.2, 0.8, lambda i, j, fr, m=m: (tone(GOLD, 3 + (h(i, j) > 0.7) - (j > 6) ), c4(GOLD[3], 0.18)))
    part("side_blades", lit=True)
    for s in (-1, 1):
        m = LEAF_SIDE if s > 0 else LEAF_SIDE[:, ::-1]
        G.plate(R, A, m, 13.4 - 4.5 if s > 0 else -13.4 - 4.5, 142.2, 0.85, blade_paint(m))
    # the middle point floats over the orb
    part("mid_blade", lit=True)
    G.plate(R, A, LEAF_MID, -4.5, 144.0, 1.0, blade_paint(LEAF_MID))
    part("mid_spine", lit=True)
    sweep([(0, 146, 0), (0, 151, 0), (0, 160, 0)], [(0.7, 1.7), (0.8, 2.0), (0.3, 0.6)], crystal)
    # coral ribbons tied under the collar
    part("ribbons")
    for s, z in ((-1, 1.4), (1, -1.2)):
        sweep([(s * 2, 104, z), (s * 4.4, 101.5, z), (s * 5.2, 97, z), (s * 4.4, 92, z), (s * 5.6, 87, z), (s * 5.0, 83, z)], [(0.9, 0.35), (1.3, 0.35), (1.3, 0.35), (1.2, 0.35), (1.1, 0.35), (0.8, 0.35)], lambda side, i, w, j, L: (tone(GOLD, 3) if j > L - 3 else tone(CORAL, 3 - (i == w - 1) - (j % 6 == 0)), None))

    # orbit 3: the orb itself turns
    part("orb", 3); cube_sphere(ORB_R, 4, 14, sea)
    # orbit 4: the film turns the other way
    part("film", 4); cube_sphere(ORB_R + 0.7, 4, 18, caustic)
    # orbits 5, 6: two water streams round the orb
    for k, (lay, ax) in enumerate(((5, AX1), (6, AX2))):
        part("stream%d" % (k + 1), lay)
        n, b = basis(ax, np.array([0, 0, 1.0]))
        for start in ((0.0, math.pi) if k == 0 else (0.6,)):
            th = [start + (math.pi * 0.86 if k == 0 else math.pi * 1.5) * i / 14 for i in range(15)]
            if k: th.reverse()                                                # this one turns the other way: its bright head leads
            ribbon([tuple(ORB + 12.6 * (n * math.cos(t) + b * math.sin(t))) for t in th], lambda i: ax, 3 if k == 0 else 2, stream)
    # orbit 7: the current that climbs the shaft (a helix that turns looks as if it rises), with droplets
    part("current", 7)
    for ph in (0.0, math.pi):
        pts = [((3.6 + 3.2 * (i / 22) ** 2) * math.cos(ph + i * 0.42), 64 + 41 * i / 22, (3.6 + 3.2 * (i / 22) ** 2) * math.sin(ph + i * 0.42)) for i in range(23)]
        ribbon(pts, lambda i: np.array([0, 1.0, 0]), 3, stream)
    for i in range(1, 6, 2): drop((7.5 * math.cos(i * 2.4), 68 + 6.6 * i, 7.5 * math.sin(i * 2.4)), 0.55 + 0.25 * (i % 2))
    # orbit 8: droplets that circle the head outside the fork
    part("droplets", 8)
    for i in range(0, 9, 2): drop(((20 + i % 3 * 1.6) * math.cos(i * 2 * math.pi / 9), 118 + (i * 17) % 34, (20 + i % 3 * 1.6) * math.sin(i * 2 * math.pi / 9)), [0.65, 1.0, 0.8][i % 3])

    # aura: shells turned inside out, so only a rim of light shows round the part they wrap (the additive pass culls back faces)
    part("orb_aura", 2)
    for r, a in ((11.6, 0.33), (15.6, 0.17)): cube_sphere(r, 4, 4, lambda p, a=a: (None, c4(WATER[3], a)), inward=True)
    part("fork_aura", 2)
    for g, a in ((0.9, 0.18), (2.3, 0.09)):
        for s in (-1, 1): sweep(tine_path(s)[1:] + [(s * 13.6, 151, 0), (s * 13.9, 160 + g, 0)], [x + g for x in TINE_HALF[1:]] + [2.0 + g, 0.3], flat_glow(WATER[3], a * 0.8, a * 1.3), caps=False, inward=True, aura=True)
        sweep([(0, 143.5 - g, 0), (0, 153, 0), (0, 165 + g, 0)], [2.0 + g, 2.9 + g, 0.3], flat_glow(WATER[3], a * 1.3), caps=False, inward=True, aura=True)
    part("shaft_aura", 2)
    for g, a in ((1.0, 0.29), (2.4, 0.13)):
        bar(61, 114, 1.7 + g, flat_glow(WATER[2], a * 0.5, a * 1.9, 0.35, 1), caps=False, inward=True, aura=True); bar(4 - g, 61, 1.9 + g, flat_glow(WATER[2], a * 0.9, a * 0.5, 0.35, 2), caps=False, inward=True, aura=True)


def norm(v): v = np.array(v, float); return v / np.linalg.norm(v)
AX1, AX2 = norm((0.42, 1, 0.38)), norm((-0.62, 1, 0.55))
ORBITS = {3: (ORB, (0, 1, 0), 1.6), 4: (ORB, norm((0.3, -1, 0.2)), 2.2), 5: (ORB, AX1, 5.0), 6: (ORB, AX2, -4.0), 7: (np.zeros(3), (0, 1, 0), 4.0), 8: (np.zeros(3), (0, 1, 0), -1.5)}


# Hand placement: the middle of the red wrap lies where the middle of the original's wrap lies in the item's unit cube
# (cube y 3.5 on the staff axis, turned -45 degrees about 8,8 = 0.3011, 0.3011, 0.5).
WRAP = 0.5 - 4.5 / 16 * math.sqrt(0.5)
PLACE = WRAP - GRIP_Y * SCALE * math.sqrt(0.5)
# WeaponRenderer (GripMath) moves the point `gripxyz` onto H = handPoint(display). The middle of the original's wrap does not lie on H but
# 1.2 pixels further up the arm, at the front face of the fist: about half of the wrap is in the hand, half shows in front. So gripxyz names the mesh point that is on H once the wrap is right: the game's shift is then zero.
def grip_point(rz=55, t=(0, 4, 0.5), s=0.85):
    c, n = math.cos(math.radians(rz)), math.sin(math.radians(rz))          # H = 0.5 - R^-1 t / s with R = Ry(-90) Rz(rz)
    a, b = t[2] / 16 / s, t[1] / 16 / s                                    # Ry(90) t = (t.z, t.y, -t.x)
    hx, hy = 0.5 - (c * a + n * b), 0.5 - (-n * a + c * b)
    dx, dy = (hx - PLACE) / SCALE, (hy - PLACE) / SCALE
    return (dx - dy) * math.sqrt(0.5), (dx + dy) * math.sqrt(0.5), 0.0


def write(quads):
    F = lambda *v: " ".join("%.3f" % (x + 0.0) for x in v)
    lines = ["# PREVIEW: Wavecaller Staff rework, scripted geometry through Blender (docs/owner/art/follower_rework/weapons/wavecaller_staff_v2/build_staff.py)",
             "place %.5f %.5f 45.000 %.6f 0.000" % (PLACE, PLACE, SCALE), "orient manual", "gripxyz %.3f %.3f %.3f" % grip_point(), "glow FFFFFF 0.10 0.65 1.0"]
    for k, (p, ax, sp) in ORBITS.items():
        lines.append("orbit %d %s %s %.3f 0.000 1" % (k, F(*p), F(*ax), sp))
    for lay, pts, n in quads:
        lines.append("q %d %s %s" % (lay, " ".join(F(p[0], p[1], p[2], p[3] / 2, p[4] / 2) for p in pts), F(*n)))   # skin is 256 px, mesh UVs stay in 128 space
    open(os.path.join(HERE, "staff_mesh.txt"), "w").write("\n".join(lines) + "\n")


def to_blender(quads):
    """The staff as Blender objects, one per layer, then read back: what is exported is what is in staff.blend."""
    bpy.ops.wm.read_factory_settings(use_empty=True)
    out = []
    for lay in sorted({q[0] for q in quads}):
        qs = [q for q in quads if q[0] == lay]
        me = bpy.data.meshes.new({0: "body", 2: "glow"}.get(lay, "orbit_%d" % lay))
        me.from_pydata([tuple(p[:3]) for q in qs for p in q[1]], [], [tuple(range(i * 4, i * 4 + 4)) for i in range(len(qs))])
        uv = me.uv_layers.new(name="UVMap")
        for i, p in enumerate(p for q in qs for p in q[1]): uv.data[i].uv = (p[3] / SKIN, 1 - p[4] / SKIN)
        ob = bpy.data.objects.new(me.name, me); bpy.context.scene.collection.objects.link(ob)
        ob.rotation_euler = (math.radians(90), 0, 0)                          # stands upright in Blender's z-up view
        me.update()
        co = lambda i: tuple(me.vertices[i].co)
        for f in me.polygons:
            out.append((lay, [co(me.loops[l].vertex_index) + (uv.data[l].uv[0] * SKIN, (1 - uv.data[l].uv[1]) * SKIN) for l in f.loop_indices], tuple(f.normal)))
    return out


def main():
    build()
    quads = to_blender(R.q)
    skin, glow = np.clip(A.img, 0, 1), np.clip(A.glow, 0, 1)
    Image.fromarray((skin * 255 + .5).astype(np.uint8)).save(os.path.join(HERE, "staff_skin.png"), optimize=True)
    Image.fromarray((glow * 255 + .5).astype(np.uint8)).save(os.path.join(HERE, "staff_skin_glow.png"), optimize=True)
    write(quads)
    for n in ("staff_skin", "staff_skin_glow"):
        im = bpy.data.images.load(os.path.join(HERE, n + ".png")); im.pack()
        mat = bpy.data.materials.new(n); mat.use_nodes = True
        t = mat.node_tree.nodes.new("ShaderNodeTexImage"); t.image = im; t.interpolation = "Closest"
        b = mat.node_tree.nodes["Principled BSDF"]
        mat.node_tree.links.new(t.outputs[0], b.inputs["Emission Color" if "glow" in n else "Base Color"]); mat.node_tree.links.new(t.outputs[1], b.inputs["Alpha"])
        if "glow" in n: b.inputs["Emission Strength"].default_value = 1; b.inputs["Base Color"].default_value = (0, 0, 0, 1)
        for ob in bpy.data.objects:
            if (ob.name == "glow") == ("glow" in n): ob.data.materials.append(mat)
    bpy.ops.wm.save_as_mainfile(filepath=os.path.join(HERE, "staff.blend"), compress=True)
    names = list(R.parts.items()) + [("end", len(R.q))]
    for (a, i), (_, j) in zip(names, names[1:]): print("%-14s %d" % (a, j - i))
    per = {k: sum(q[0] == k for q in quads) for k in sorted({q[0] for q in quads})}
    ys = [p[1] for q in quads if q[0] == 0 for p in q[1]]
    drawn = sum(v * (2 if k > 2 else 1) for k, v in per.items())
    print("layers", per, "mesh quads", len(quads), "drawn per frame", drawn, "length blocks %.2f" % ((max(ys) - min(ys)) * SCALE))
    assert len(quads) <= 3000 and 2.0 <= (max(ys) - min(ys)) * SCALE <= 2.6, "over the renderer's quad cap or outside the staff size class"


if __name__ == "__main__":
    main()
