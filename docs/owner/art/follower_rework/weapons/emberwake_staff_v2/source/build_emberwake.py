"""PREVIEW builder of the reworked Emberwake Staff (nothing here writes into src/).

    <venv with bpy, numpy, pillow>/bin/python -B build_emberwake.py

The mesh is built with Blender's Python module (bpy mesh datablocks), saved as emberwake_staff.blend and exported from those datablocks to the
mod's own weapon mesh text format. The skin and the glow map are painted by this script, pixel by pixel (not baked).
Units: 64 = 1 block in the hand; y up the staff, 0 = butt. 2 skin pixels per unit.
"""
import math
import os

import bpy
import numpy as np
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "model")
os.makedirs(OUT, exist_ok=True)
TS, DENS = 256, 2.0                       # the file's uv run 0..128 whatever the size of the skin
TAU = 2 * math.pi
ID = "emberwake_staff"

GOLD = [(66, 28, 16), (122, 60, 18), (184, 108, 26), (230, 164, 44), (255, 212, 92), (255, 246, 190)]
CRIM = [(50, 8, 18), (94, 12, 24), (148, 22, 30), (198, 44, 38), (238, 100, 62)]
WOOD = [(20, 13, 17), (34, 21, 24), (52, 32, 31), (78, 49, 41), (104, 68, 52)]
FIRE = [(110, 14, 8), (206, 48, 10), (255, 112, 18), (255, 182, 52), (255, 236, 160)]

img = np.zeros((TS, TS, 4), np.float32)
glo = np.zeros((TS, TS, 4), np.float32)
shelf = [0, 0, 0]
cache = {}
groups = {}                               # name -> list of (layer, 4 x (x y z u v), normal)


def h01(*k):
    h = 2166136261
    for v in k:
        h = ((h ^ (int(v * 131) & 0xFFFF)) * 16777619) & 0xFFFFFFFF
    h ^= h >> 13
    return ((h * 1274126177) & 0xFFFFFFFF) / 0xFFFFFFFF


def ramp(r, t):
    """A hard step of the ramp: pixel art, no smooth blends."""
    return r[max(0, min(len(r) - 1, int(t)))]


def region(w, h, key, paint):
    """A painted rectangle of the skin; the same key is painted once and shared."""
    if key is not None and key in cache:
        return cache[key]
    if shelf[0] + w > TS:
        shelf[0], shelf[1], shelf[2] = 0, shelf[1] + shelf[2] + 1, 0
    assert shelf[1] + h <= TS, "atlas full"
    u, v = shelf[0], shelf[1]
    shelf[0] += w + 1
    shelf[2] = max(shelf[2], h)
    lit = False
    for j in range(h):
        for i in range(w):
            c, g = paint(i, j, w, h)
            if c is not None:
                img[v + j, u + i] = (*c, 255)
            if g is not None and g[3] > 0.5:
                glo[v + j, u + i] = g
                lit = True
    r = (u, v, w, h, lit)
    if key is not None:
        cache[key] = r
    return r


def emit(group, layer, pts, uvs, out):
    P = [np.array(p, float) for p in pts]
    n = np.cross(P[2] - P[0], P[3] - P[1])
    if np.linalg.norm(n) < 1e-9:
        return
    if n @ np.array(out, float) < 0:
        P, uvs, n = [P[0], P[3], P[2], P[1]], [uvs[0], uvs[3], uvs[2], uvs[1]], -n
    n /= np.linalg.norm(n)
    groups.setdefault(group, []).append((layer, [tuple(p) + tuple(c * 128 / TS for c in uv) for p, uv in zip(P, uvs)], tuple(n)))


def face(group, pts, out, paint, key=None, layer=0, size=None):
    """pts: bottom left, bottom right, top right, top left as seen from outside; the skin's top row is the top edge."""
    P = [np.array(p, float) for p in pts]
    w = max(np.linalg.norm(P[1] - P[0]), np.linalg.norm(P[2] - P[3]))
    h = max(np.linalg.norm(P[3] - P[0]), np.linalg.norm(P[2] - P[1]))
    w, h = size or (max(1, round(w * DENS)), max(1, round(h * DENS)))
    u, v, w, h, lit = region(w, h, key, paint)
    e = 0.02
    uv = [(u + e, v + h - e), (u + w - e, v + h - e), (u + w - e, v + e), (u + e, v + e)]
    emit(group, layer, P, uv, out)
    if layer == 0 and lit:
        emit(group, 2, P, uv, out)


# ---------------------------------------------------------------- primitives
def lathe(group, st, sides, paint, sw=2, off=0.0, cap=(False, False), centre=(0, 0)):
    """Rings (y, r) turned round +y; one shared skin strip per band, so the pattern runs round the whole ring."""
    for b, ((y0, r0), (y1, r1)) in enumerate(zip(st, st[1:])):
        h = max(1, round(math.hypot(y1 - y0, r1 - r0) * DENS))
        u, v, w, h, lit = region(sides * sw, h, None, lambda i, j, w, h, b=b: paint(b, i, j, w, h))
        for k in range(sides):
            a, c = TAU * (k + off) / sides, TAU * (k + 1 + off) / sides
            p = lambda r, y, t: (centre[0] + r * math.sin(t), y, centre[1] + r * math.cos(t))
            m = (a + c) / 2
            uv = [(u + k * sw + .02, v + h - .02), (u + (k + 1) * sw - .02, v + h - .02), (u + (k + 1) * sw - .02, v + .02), (u + k * sw + .02, v + .02)]
            pts = [p(r0, y0, a), p(r0, y0, c), p(r1, y1, c), p(r1, y1, a)]
            o = (math.sin(m) * (y1 - y0 + 1e-6), (r0 - r1), math.cos(m) * (y1 - y0 + 1e-6))
            emit(group, 0, pts, uv, o)
            if lit:
                emit(group, 2, pts, uv, o)
    for on, (y, r), s in ((cap[0], st[0], -1), (cap[1], st[-1], 1)):
        if on:
            for k in range(sides // 2 - 1):          # a fan of quads
                q = [TAU * (t + off) / sides for t in (0, 2 * k + 1, 2 * k + 2, 2 * k + 3)]
                face(group, [(centre[0] + r * math.sin(t), y, centre[1] + r * math.cos(t)) for t in q], (0, s, 0), lambda i, j, w, h: (GOLD[3 if s > 0 else 1], None), key=("cap", s), size=(2, 2))


def tube(group, path, half, paint, key, tip=True):
    """A square, tapering bar along a 3D path (talons, wing spars)."""
    P = [np.array(p, float) for p in path]
    rings = []
    for i, p in enumerate(P):
        d = P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]
        d /= np.linalg.norm(d)
        ref = np.array([0, 0, 1.0]) if abs(d[2]) < .8 else np.array([1.0, 0, 0])
        a = np.cross(d, ref); a /= np.linalg.norm(a)
        b = np.cross(a, d)
        r = half[i]
        rings.append([p + (a * sx + b * sy) * r for sx, sy in ((-1, -1), (1, -1), (1, 1), (-1, 1))])
    for i in range(len(P) - 1):
        mid = (P[i] + P[i + 1]) / 2
        for k in range(4):
            q = [rings[i][k], rings[i][(k + 1) % 4], rings[i + 1][(k + 1) % 4], rings[i + 1][k]]
            face(group, q, sum(q) / 4 - mid, lambda x, y, w, h: paint(k, i, x, y, w, h), key=(key, i, k))


def box(group, c, half, paint, key, rot=0.0):
    cs, sn = math.cos(rot), math.sin(rot)
    hx, hy, hz = half
    def p(x, y, z):
        return (c[0] + (x * cs - y * sn), c[1] + (x * sn + y * cs), c[2] + z)
    V = [((-hx, -hy, hz), (hx, -hy, hz), (hx, hy, hz), (-hx, hy, hz)), ((hx, -hy, -hz), (-hx, -hy, -hz), (-hx, hy, -hz), (hx, hy, -hz)),
         ((hx, -hy, hz), (hx, -hy, -hz), (hx, hy, -hz), (hx, hy, hz)), ((-hx, -hy, -hz), (-hx, -hy, hz), (-hx, hy, hz), (-hx, hy, -hz)),
         ((-hx, hy, hz), (hx, hy, hz), (hx, hy, -hz), (-hx, hy, -hz)), ((-hx, -hy, -hz), (hx, -hy, -hz), (hx, -hy, hz), (-hx, -hy, hz))]
    for k, f in enumerate(V):
        q = [p(*a) for a in f]
        face(group, q, np.mean(q, axis=0) - np.array(c), lambda i, j, w, h: paint(k, i, j, w, h), key=(key, k))


# ---------------------------------------------------------------- painters
def wood(b, i, j, w, h):
    """Charred ash wood with ember veins that wind up it and are hotter toward the head."""
    y = h - j
    k = i % 3
    t = 1.2 + (0.9 if k == 1 else 0) + (h01(i, j // 5, 3) - .5) * 1.5 + (.8 if h01(i, j // 9, 8) > .86 else 0)
    c, g = ramp(WOOD, t), None
    per = 24
    for s in range(2):
        a = (y * per / 74 + s * per / 2 + 1.3 * math.sin(y * .31 + s)) % per
        d = min(abs(i + .5 - a), per - abs(i + .5 - a))
        if h01(j // 7, s, 5) < .24:
            continue
        if d < .62:
            hot = min(1, .35 + .65 * (y / h) + .2 * b)
            c, g = FIRE[2 if hot > .6 else 1], (*FIRE[3 if h01(j // 3, s) > .5 else 2], 235 * hot)
        elif d < 1.6 and g is None:
            c, g = WOOD[0], (255, 70, 12, 46)
    return c, g


def leather(b, i, j, w, h):
    """Crimson wrap: diagonal bands with a dark seam, and a gold thread that crosses them."""
    d = (i + j) % 6
    c = CRIM[[0, 3, 3, 2, 2, 1][d]]
    if h01(i, j, 2) > .9:
        c = CRIM[4] if d in (1, 2) else CRIM[1]
    if (j - i) % 24 == 0:
        c = GOLD[4 if d in (1, 2) else 3]
    return c, None


def gold_ring(b, i, j, w, h, warm=None):
    """Polished gold: light falls down the band in clean rows; one bright pixel column every third facet."""
    t = 3.0 if h < 3 else 4 if j == 0 else 1.6 if j == h - 1 else 3.2 if j < h * .55 else 2.4
    if i % 9 == 1 and j < h - 1:
        t += 1
    return ramp(GOLD, t), warm


def warm_gold(b, i, j, w, h):
    return gold_ring(b, i, j, w, h, (255, 84, 10, 58))       # the head's gold is lit by the orb


def gem_ring(b, i, j, w, h):
    c = ramp(FIRE, 2 + (i % 3 == 0) + (j < h / 2))
    return c, (*FIRE[2], 200)


def talon(k, seg, i, j, w, h):
    t = 3.1 + (.9 if i == 0 else 0) - (1.0 if i == w - 1 else 0) + (1 if k == 0 else 0) - (.8 if k == 2 else 0)
    if j == h - 1 and seg < 3:
        t = 1                                       # the joints of a claw
    if seg == 3:
        t += .8
    g = (255, 150, 40, 130) if seg == 3 and j < h // 2 else (255, 84, 10, 40 + 14 * seg)
    return ramp(GOLD, t), g


def spar(k, seg, i, j, w, h):
    t = 3 + (1 if i == 0 else 0) - (1 if i == w - 1 else 0) + (1 if h01(seg, j, k) > .8 else 0)
    if j == 0:
        t = 1
    return ramp(GOLD, t), None


# ---------------------------------------------------------------- the feather
def feather(group, root, ang, length, width, bend, zlean, zoff, kind, side, segs=4):
    """A gold feather: a raised quill, both vanes tapering to nothing at the rim (a closed diamond section), swept along a bend.
    kind 0 = long flight feather (its last third burns), 1 = short covert."""
    st = []
    p = np.array([root[0], root[1], root[2] + zoff], float)
    prof = [(0, .30), (.22, .82), (.50, 1.0), (.78, .74), (1, 0.0)] if segs == 4 else [(0, .4), (.45, 1.0), (1, 0.0)]
    last = 0
    for s, wd in prof:
        a = math.radians(ang + bend * s)
        d = np.array([math.cos(a), math.sin(a), 0])
        p = p + (d + np.array([0, 0, zlean])) * (s - last) * length
        last = s
        nrm = np.array([-d[1], d[0], 0])
        st.append((p.copy(), nrm, wd * width / 2, .75 * (1 - s * .75) if kind == 0 else .6 * (1 - s * .7)))
    H = round(length * DENS)

    def paint(sgn, s0, s1):
        def f(i, j, w, h):
            s = s0 + (s1 - s0) * (h - j - .5) / h         # 0 root .. 1 tip
            x = (i + .5) / w                               # 0 quill .. 1 rim
            y = int(s * H)
            barb = (y + int(x * 3.2)) % 4
            if kind == 0:
                if s > .80: pal, t = FIRE, 2.6 + (s > .92)
                elif s > .60: pal, t = FIRE, 1.6 + (x < .5)
                elif s > .44: pal, t = GOLD, 2.4
                else: pal, t = GOLD, 3.2
            else:
                pal, t = (GOLD, 3.3) if s < .55 else (CRIM, 2.7) if s < .85 else (GOLD, 4)
            t += (-1 if barb == 0 else .7 if barb == 2 else 0) - (.8 if sgn < 0 else 0)
            if i == 0 and s < .9:
                pal, t = GOLD, 4.6 if sgn > 0 else 3.4
            g = None
            if kind == 0:
                if s > .60: g = (*FIRE[2 if s < .8 else 3], 70 + 150 * (s - .6) / .4)
                if i == w - 1 and s > .3: g = (255, 128, 30, 215); pal, t = FIRE, 3
            elif s > .85: g = (255, 170, 60, 150)
            return ramp(pal, t), g
        return f
    for k in range(len(st) - 1):
        (a, na, wa, ta), (b, nb, wb, tb) = st[k], st[k + 1]
        for sgn in (1, -1):
            for f in (1, -1):
                z = np.array([0, 0, f])
                q = [a + z * ta, a + na * sgn * wa, b + nb * sgn * wb, b + z * tb]
                mid = (na * sgn * .3 + z)
                if side < 0:
                    q = [v * [-1, 1, 1] for v in q]
                    mid = mid * [-1, 1, 1]
                w = max(1, round(max(wa, wb) * DENS)); h = max(1, round(np.linalg.norm(b - a) * DENS))
                face(group, q, mid, paint(sgn, prof[k][0], prof[k + 1][0]), key=("f", kind, round(length), k, sgn), size=(w, h))


# ================================================================ the staff
ORB_Y, ORB_R = 121.0, 7.6

# butt: a gold thorn with an ember bead
lathe("staff", [(0, .15), (5, 1.3), (6.2, 2.0), (7.2, 1.2)], 8, gold_ring, sw=3)
lathe("staff", [(7.2, 1.2), (8.6, 2.1), (10, 1.2)], 8, gem_ring, sw=3)
lathe("staff", [(10, 1.4), (11, 2.5), (13, 2.5), (14.4, 1.7)], 8, gold_ring, sw=3)
# shaft: slim, 3 units (under a twentieth of a block) across
lathe("staff", [(14, 1.35), (43, 1.5)], 8, wood, sw=3)
lathe("staff", [(69, 1.5), (100, 1.7)], 8, wood, sw=3)
# grip
lathe("staff", [(42, 1.6), (42.6, 2.5), (44, 2.5), (44.6, 1.9)], 8, gold_ring, sw=3)
lathe("staff", [(44.4, 1.8), (56, 2.0), (67.6, 1.8)], 8, leather, sw=3)
lathe("staff", [(67.4, 1.9), (68, 2.5), (69.4, 2.5), (70, 1.6)], 8, gold_ring, sw=3)
for y in (28, 84):
    lathe("staff", [(y, 1.5), (y + .4, 2.05), (y + 1.4, 2.05), (y + 1.8, 1.5)], 8, gold_ring, sw=3)
# a gold vine that winds up the upper shaft: one and a half turns
N = 15
vine = [((2.15 + .1 * (i % 2)) * math.sin(i / N * TAU * 1.5), 71 + i / N * 26, (2.15 + .1 * (i % 2)) * math.cos(i / N * TAU * 1.5)) for i in range(N + 1)]
tube("staff", vine, [.42] * (N + 1), lambda k, s, i, j, w, h: (ramp(GOLD, 3 + (k % 2) + (j == 0)), None), "vine")
# neck: gold calyx, ember band, cup
lathe("staff", [(98, 1.7), (98.8, 2.7), (100.4, 2.7), (101, 2.0)], 8, gold_ring, sw=3)
lathe("staff", [(101, 2.0), (103.4, 2.2)], 8, gem_ring, sw=3)
lathe("staff", [(103.4, 2.2), (104, 3.2), (106, 3.6), (109, 5.0), (109.6, 4.4), (108.4, 2.4)], 8, warm_gold, sw=3)
for k in range(4):                                      # four leaves folded down over the neck
    a = TAU * k / 4
    o = np.array([math.sin(a), 0, math.cos(a)]); sd = np.array([math.cos(a), 0, -math.sin(a)])
    pts = [(3.0, 104.6, 1.5), (4.8, 101.6, 1.7), (4.6, 97.6, .9), (5.6, 94.4, 0)]
    for (r0, y0, w0), (r1, y1, w1) in zip(pts, pts[1:]):
        for s in (1, -1):
            q = [o * r1 - sd * w1, o * r1 + sd * w1, o * r0 + sd * w0, o * r0 - sd * w0]
            q = [v + [0, y, 0] + o * s * .05 for v, y in zip(q, (y1, y1, y0, y0))]     # the two sides never share a plane
            face("staff", q, (o + [0, .3, 0]) * s, lambda i, j, w, h: (ramp(GOLD, (3.6 if i in (0, w - 1) else 2.4 if i != w // 2 else 4.4) - (s < 0)), None), key=("leaf", round(y0), s))

# four talons that hold the orb from below, set on the diagonals so the front of the orb stays open
for k in range(4):
    a = TAU * (k + .5) / 4
    d = np.array([math.sin(a), 0, math.cos(a)])
    prof = [(3.6, 107), (8.4, 109.6), (10.3, 114), (9.4, 118.6), (7.0, 122.4)]
    tube("staff", [d * r + [0, y, 0] for r, y in prof], [1.0, 1.0, .85, .6, .08], talon, "talon")


# the orb: a molten core, white-hot in the middle of every plate
def orb(b, i, j, w, h):
    y = (b + 1 - (j + .5) / h) / 8
    n = math.sin(i * .42 + y * 9 + 2.2 * math.sin(y * 7 + i * .13)) + .7 * math.sin(i * .26 * 2 - y * 14)
    n += (h01(i // 2, (b * 9 + j) // 2, 4) - .5) * .7
    t = 0 if n < -1.6 else 1 if n < -1.1 else 2 if n < -.1 else 3 if n < .75 else 4
    # the glow map adds to the body: the dark seams stay dark, the plates burn
    return [(120, 16, 8), (196, 44, 10), (232, 96, 16), (250, 158, 40), (255, 226, 150)][t], (*FIRE[max(1, t)], [0, 60, 130, 180, 230][t])


lathe("staff", [(ORB_Y - ORB_R * math.cos(math.pi * k / 8), ORB_R * math.sin(math.pi * k / 8)) for k in range(9)], 12, orb, sw=4)

# wings: a phoenix opening round the orb
SPAR = [(2.6, 106.6, -.4), (6.6, 103.6, -1.0), (10.8, 104.4, -1.6), (14.0, 108.4, -2.0), (15.4, 114.6, -2.3)]
def on_spar(t):
    f = t * (len(SPAR) - 1); i = min(int(f), len(SPAR) - 2)
    return np.array(SPAR[i]) * (1 - f + i) + np.array(SPAR[i + 1]) * (f - i)
for side in (1, -1):
    tube("staff", [np.array(p) * [side, 1, 1] for p in SPAR], [1.0, 1.05, 1.0, .85, .5], spar, "spar")
    for n, (t, a, L, W, bend) in enumerate([(.34, -34, 8.5, 3.6, 26), (.48, -10, 12, 4.0, 32), (.62, 12, 15.5, 4.4, 36), (.75, 32, 19, 4.6, 38), (.87, 51, 22.5, 4.6, 37), (.98, 70, 26, 4.4, 32)]):
        feather("staff", on_spar(t), a, L, W, bend, -.16 + .03 * n, (-.5, .4)[n % 2], 0, side)
    for n, (t, a, L) in enumerate([(.40, -24, 5.5), (.54, 2, 6.6), (.68, 24, 7.6), (.81, 46, 8.4), (.94, 68, 9)]):
        for zo in (1.25, -1.25):
            feather("staff", on_spar(t), a, L, 3.4, 22, -.08, zo, 1, side, segs=2)

# the ribbon: two crimson tails with gold hems, tied under the grip's upper ring
for x0, z0, L in ((2.3, 1.2, 6), (2.0, -1.2, 4)):
    x, y = x0, 67.0
    for n in range(L):
        dx, dy = [1.5, .8, .1, .5, -.4, .3][n], [-2.2, -3.2, -3.4, -3.2, -3.4, -3.2][n]
        wv = [0, .5, -.4, .4, -.3, .2, -.2]
        for f in (1, -1):
            q = [(x + dx - 1, y + dy, z0 + wv[n + 1]), (x + dx + 1, y + dy, z0 + wv[n + 1]), (x + 1, y, z0 + wv[n]), (x - 1, y, z0 + wv[n])]
            q = [(X, Y, Z + f * .05) for X, Y, Z in q]
            last = n == L - 1
            face("staff", q, (0, 0, f), lambda i, j, w, h: (GOLD[4 if j == h - 2 else 3] if last and j >= h - 3 else GOLD[2] if i == 0 else CRIM[3 - (i == w - 1) - (h01(n, j) > .7) - (f < 0)], None), key=("rib", n % 2, last, f), size=(4, 7))
        x, y = x + dx, y + dy


# ================================================================ things that turn (orbit lines)
def rune_ring(b, i, j, w, h):
    return ramp(GOLD, 3 + (j == 0) - (j == h - 1)), ((255, 150, 40, 170) if i % 8 in (2, 3) else None)


RY, RR, TILT = 125.5, 12.2, math.radians(13)
def tilt(p):
    y, z = p[1] - RY, p[2]
    return (p[0], RY + y * math.cos(TILT) - z * math.sin(TILT), y * math.sin(TILT) + z * math.cos(TILT))
def ring_part():
    n = 16
    for k in range(n):
        a, c = TAU * k / n, TAU * (k + 1) / n
        P = lambda r, y, t: tilt((r * math.sin(t), y, r * math.cos(t)))
        m = (a + c) / 2
        o = np.array(tilt((math.sin(m), RY, math.cos(m)))) - [0, RY, 0]
        up = np.array(tilt((0, RY + 1, 0))) - [0, RY, 0]
        for (r0, y0, r1, y1, d) in ((RR, -.7, RR, .7, o), (RR - .8, .7, RR - .8, -.7, -o), (RR, .7, RR - .8, .7, up), (RR - .8, -.7, RR, -.7, -up)):
            face("ring", [P(r0, RY + y0, a), P(r0, RY + y0, c), P(r1, RY + y1, c), P(r1, RY + y1, a)], d,
                 lambda i, j, w, h: (ramp(GOLD, 3 + (j == 0) + (i == 0)), (255, 170, 60, 210) if k % 2 == 0 and h > 2 and 3 <= i <= 6 and 1 <= j <= h - 1 else (255, 84, 10, 56)), key=("ring", k % 2, round(abs(y1 - y0), 1), r0 == RR))
    for k in range(4):                                  # four ember lozenges set on the ring
        a = TAU * k / 4 + .2
        c = np.array(tilt((RR * math.sin(a), RY, RR * math.cos(a))))
        o = np.array([math.sin(a), 0, math.cos(a)]); s = np.array([math.cos(a), 0, -math.sin(a)]); u = np.array([0, 1.0, 0])
        v = [c + s * 1.3, c + u * 2.6, c - s * 1.3, c - u * 2.6]
        for tip in (c + o * 1.2, c - o * 1.2):
            for q in range(4):
                A, B = v[q], v[(q + 1) % 4]
                face("ring", [A, B, tip, tip], (A + B) / 2 + tip - 2 * c, lambda i, j, w, h: (FIRE[3 - (j == h - 1)], (*FIRE[3], 210)), key=("loz",), size=(3, 3))
ring_part()

MOTES = 10
for k in range(MOTES):
    a, r = TAU * k * .382, 13 + 9 * h01(k, 7)
    y = 101 + 46 * ((k * .618) % 1)
    s = (.55, .8, .45)[k % 3]
    c = np.array([r * math.sin(a), y, r * math.cos(a)])
    v = [c + [s, 0, 0], c + [0, 0, s], c - [s, 0, 0], c - [0, 0, s]]
    for tip in (c + [0, s * 1.9, 0], c - [0, s * 1.9, 0]):
        for q in range(4):
            face("motes", [v[q], v[(q + 1) % 4], tip, tip], (v[q] + v[(q + 1) % 4]) / 2 + tip - 2 * c, lambda i, j, w, h: (FIRE[4 if j else 3], (*FIRE[3], 230)), key=("mote",), size=(2, 2))


# ================================================================ the aura: glow only (no body pixels under it)
def card(group, layer, c, ux, uy, n, size, paint, key):
    c, ux, uy = np.array(c, float), np.array(ux, float), np.array(uy, float)
    for s in (1, -1):
        face(group, [c - ux - uy, c + ux - uy, c + ux + uy, c - ux + uy], np.array(n, float) * s, paint, key=key, layer=layer, size=size)


def halo(i, j, w, h):
    """Soft light in 7 flat steps: it stays pixel art."""
    d = math.hypot(i + .5 - w / 2, j + .5 - h / 2) / (w / 2)
    a = max(0, 1 - d) ** 1.45
    a = math.floor(a * 12 + ((i + j) % 2) * .5) / 12
    return None, (255, 84 + 96 * a, 14 + 60 * a, 225 * a)


for ux, uy, n in (((1, 0, 0), (0, 1, 0), (0, 0, 1)), ((0, 0, 1), (0, 1, 0), (1, 0, 0)), ((1, 0, 0), (0, 0, 1), (0, 1, 0))):
    card("staff", 2, (0, ORB_Y, 0), np.array(ux) * 25, np.array(uy) * 25, n, (50, 50), halo, "halo")


def flame(i, j, w, h):
    """Flames that lick up from the orb between the wings: one tall tongue, two short ones that lean away, loose sparks above."""
    x, y = (i + .5) / w * 2 - 1, 1 - (j + .5) / h
    best = 0
    for cx, top, wd, lean in ((0, .92, .34, .10), (-.42, .62, .26, -.22), (.44, .70, .26, .20), (-.74, .34, .18, -.1), (.76, .38, .18, .1)):
        if y < top:
            q = y / top
            c = cx + lean * q * q + .09 * math.sin(q * 7 + cx * 5) * q
            wid = wd * (1 - q) ** .75 * (1 + .5 * math.sin(q * math.pi))
            if wid > 0:
                best = max(best, (1 - abs(x - c) / wid) * (1 - .55 * q))
    if best <= 0:
        k = [(3, 9), (9, 4), (19, 7), (24, 12), (16, 1), (6, 17)]
        return None, ((*FIRE[2], 190) if (i, j) in k or (i, j + 1) in k else None)
    t = 1 if best < .16 else 2 if best < .55 else 3
    return None, (*[0, (235, 44, 4), (255, 98, 8), (255, 172, 34)][t], [0, 195, 220, 235][t] * min(1, y * 6 + .1))


for ux, n in (((1, 0, 0), (0, 0, 1)), ((0, 0, 1), (1, 0, 0))):
    card("staff", 2, np.array([0, ORB_Y + 16.5, 0]) + np.array(n) * .3, np.array(ux) * 8.5, (0, 14, 0), n, (28, 46), flame, "flame")


def veil(i, j, w, h):
    """The heat round the shaft: a thin, ragged light that is stronger toward the head."""
    y = 1 - (j + .5) / h
    x = abs(i + .5 - w / 2) / (w / 2)
    edge = .80 + .16 * math.sin(j * .33 + (2 if i < w / 2 else 0)) * math.sin(j * .12)
    a = max(0, 1 - x / edge) * (.30 + .70 * y) * min(1, y * 8) 
    a = math.floor(a * 6 + .5 * ((i + j) % 2)) / 6
    return None, (255, 80 + 60 * a, 14, 165 * a)


for ux, n in (((1, 0, 0), (0, 0, 1)), ((0, 0, 1), (1, 0, 0))):
    card("staff", 2, np.array([0, 56, 0]) + np.array(n) * .15, np.array(ux) * 7, (0, 48, 0), n, (14, 96), veil, "veil")


def circle(i, j, w, h):
    """The rune circle that turns behind the head: two rims, twelve runes, an a sunburst."""
    x, y = i + .5 - w / 2, j + .5 - h / 2
    r, a = math.hypot(x, y), math.atan2(y, x)
    R = w / 2
    on = abs(r - R + 1) < .62 or abs(r - R + 9) < .55
    if R - 7.4 < r < R - 2.4:
        s = (a / TAU * 12) % 1
        k = int((a / TAU * 12) % 12)
        gx, gy = int((s - .5) * r * TAU / 12 + 2.5), int(r - R + 7.4)
        if 0 <= gx < 5 and 0 <= gy < 5:
            on |= (["01110", "10001", "10101", "10001", "01110"], ["00100", "01110", "10101", "00100", "00100"], ["10001", "01010", "00100", "01010", "10001"], ["11111", "00001", "00111", "00100", "00100"])[k % 4][gy][gx] == "1"
    for k in range(8):                                        # eight solid rays inside the inner rim, long and short in turn
        t = TAU * k / 8
        along, across = x * math.cos(t) + y * math.sin(t), abs(-x * math.sin(t) + y * math.cos(t))
        base, tip = R - 9, R - (22 if k % 2 == 0 else 16)
        if tip < along < base:
            on |= across < 3.4 * (along - tip) / (base - tip)
    if on:
        return None, (255, 104, 20, 205)
    glow = max(0, 1 - abs(r - R + 5) / 5)                      # the band between the rims smoulders
    return None, (255, 70, 10, 60 * glow)


card("circle", 5, (0, ORB_Y, -7), (21, 0, 0), (0, 21, 0), (0, 0, 1), (84, 84), circle, "circle")

# ================================================================ into Blender, out of Blender
bpy.ops.wm.read_factory_settings(use_empty=True)
for name, a in ((ID, img), (ID + "_glow", glo)):
    Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, name + ".png"), optimize=True)
LAYER = {"ring": 3, "motes": 4, "circle": 5}
objs = []
for g, quads in groups.items():
    for glow in (False, True):
        qs = [q for q in quads if (q[0] in (2, 5)) == glow and not (g in ("ring", "motes") and q[0] == 2)]       # an orbit group is drawn with its glow by the renderer itself
        if not qs:
            continue
        me = bpy.data.meshes.new(g + ("_glow" if glow else ""))
        V, F, UV = [], [], []
        for (_, pts, _) in qs:
            uniq = []
            for p in pts:
                if not any(np.allclose(p[:3], u[:3], atol=1e-6) for u in uniq):
                    uniq.append(p)
            F.append(list(range(len(V), len(V) + len(uniq))))
            V += [(p[0], -p[2], p[1]) for p in uniq]           # Blender is z up
            UV += [(p[3] / 128, 1 - p[4] / 128) for p in uniq]
        me.from_pydata(V, [], F)
        uvl = me.uv_layers.new(name="skin")
        for i, uv in enumerate(UV):
            uvl.data[i].uv = uv
        mat = bpy.data.materials.new(me.name)
        mat.use_nodes = True
        nt = mat.node_tree
        tx = nt.nodes.new("ShaderNodeTexImage")
        tx.image = bpy.data.images.load(os.path.abspath(os.path.join(OUT, ID + ("_glow" if glow else "") + ".png")))
        tx.interpolation = "Closest"
        bs = nt.nodes["Principled BSDF"]
        nt.links.new(tx.outputs[0], bs.inputs["Emission Color" if glow else "Base Color"])
        nt.links.new(tx.outputs[1], bs.inputs["Alpha"])
        bs.inputs["Emission Strength"].default_value = 1.0 if glow else 0.0
        me.materials.append(mat)
        ob = bpy.data.objects.new(me.name, me)
        ob["layer"] = LAYER.get(g, 2 if glow else 0)
        bpy.context.scene.collection.objects.link(ob)
        objs.append(ob)
bpy.ops.file.pack_all()
bpy.ops.wm.save_as_mainfile(filepath=os.path.abspath(os.path.join(OUT, ID + ".blend")), compress=True)

LEN = 150.0
SC = 1 / 64 / 0.85                                             # the item model's third-person scale is 0.85
lines = ["# PREVIEW, not in the mod: docs/owner/art/follower_rework/weapons/emberwake_staff/source/build_emberwake.py",
         "place %.5f %.5f 45.000 %.6f 0.000" % (.5 - LEN * SC / 2 * math.cos(math.pi / 4), .5 - LEN * SC / 2 * math.sin(math.pi / 4), SC),
         "gripxyz 0 56 0", "orient manual", "glow FFFFFF 0.10 0.72 1.0",
         f"orbit 3 0 {RY} 0 0 1 0 2.000 0.000 1", f"orbit 4 0 {ORB_Y} 0 0 1 0 -3.000 0.000 1", f"orbit 5 0 {ORB_Y} 0 0 0 1 1.000 0.000 1"]
cnt = {}
for ob in objs:
    me, L = ob.data, int(ob["layer"])
    uv = me.uv_layers[0].data
    for f in me.polygons:
        v = []
        for li in f.loop_indices:
            c = me.vertices[me.loops[li].vertex_index].co
            v.append((c[0], c[2], -c[1], uv[li].uv[0] * 128, (1 - uv[li].uv[1]) * 128))
        while len(v) < 4:
            v.append(v[-1])
        n = f.normal
        lines.append("q %d %s %.4f %.4f %.4f" % (L, " ".join("%.3f %.3f %.3f %.3f %.3f" % p for p in v), n[0], n[2], -n[1]))
        cnt[L] = cnt.get(L, 0) + 1
tot = sum(cnt.values())
drawn = tot + sum(c for l, c in cnt.items() if l >= 3)        # an orbit group is drawn twice (body, glow)
lines[0] += f"; {tot} quads"
open(os.path.join(OUT, ID + ".txt"), "w", newline="\n").write("\n".join(lines) + "\n")
body = np.array([p[:3] for q in groups["staff"] if q[0] == 0 for p in q[1]])
print("quads per layer", cnt, "file", tot, "drawn", drawn, "skin used to row", shelf[1] + shelf[2], "body box", body.min(0).round(1), body.max(0).round(1))
assert tot <= 2800 and drawn <= 2800, "over the repo's budget"
