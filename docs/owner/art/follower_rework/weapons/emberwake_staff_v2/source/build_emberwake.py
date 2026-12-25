"""PREVIEW builder of the Emberwake Staff, version 2 (nothing here writes into src/).

    <venv with bpy, numpy, pillow>/bin/python -B build_emberwake.py

The mesh is built with Blender's Python module (bpy mesh datablocks), saved as emberwake_staff.blend and exported from those datablocks to the
mod's own weapon mesh text format. The skin and the glow map are painted by this script, pixel by pixel (not baked).
Units: 64 = 1 block in the hand; y up the staff, 0 = butt. 2 skin pixels per unit.
"""
import math
import os
import sys

import bpy
import numpy as np
from PIL import Image

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "_runes"))
sys.dont_write_bytecode = True
import runes as R

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "model")
os.makedirs(OUT, exist_ok=True)
TS, DENS = 256, 2.0                       # the file's uv run 0..128 whatever the size of the skin
TAU = 2 * math.pi
ID = "emberwake_staff"

GOLD = [(66, 28, 16), (122, 60, 18), (184, 108, 26), (230, 164, 44), (255, 212, 92), (255, 246, 190)]
CRIM = [(50, 8, 18), (94, 12, 24), (148, 22, 30), (198, 44, 38), (238, 100, 62)]
WOOD = [(20, 13, 17), (34, 21, 24), (52, 32, 31), (78, 49, 41), (104, 68, 52)]
BROWN = [(60, 34, 34), (104, 62, 54), (160, 104, 84)]      # the shipped staff's own wood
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
def grain(i, y, char):
    """The shipped staff's warm brown in long grain streaks, burnt black in patches; char 0 bare .. 1 burnt."""
    k = i % 3
    if h01(i, int(y + 5 * h01(i, 1)) // 6, 3) < char:
        return WOOD[1 if k == 1 else 0]
    return BROWN[2 if k == 1 and h01(i, y // 7, 8) > .8 else 1 if k < 2 or h01(i, y // 5, 6) > .7 else 0]


def wood(b, i, j, w, h):
    """Charred ash wood with ember veins that wind up it and are hotter toward the head."""
    y = h - j
    c, g = grain(i, y, .1 + .3 * y / h), None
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
    prof = [(0, .34), (.34, .95), (.68, .92), (1, 0.0)] if segs == 4 else [(0, .4), (.5, 1.0), (1, 0.0)]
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
                if s > .68: g = (*FIRE[2 if s < .84 else 3], 60 + 130 * (s - .6) / .4)
                if i == w - 1 and s > .3: pal, t = FIRE, 3; g = (255, 128, 30, 190) if s > .68 else None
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
# The shipped staff measured in this file's units (its mesh unit x 0.005167 x 0.85 x 64 = 0.2811): the hold, the butt and the orb stay where they were.
K0 = .005167 * .85 * 64
GRIP = round(37.08 * K0, 3)
ORB_Y, ORB_R = 292 * K0, 6.0
Z = ORB_Y - 82                                          # the head below is drawn for an orb at 82


def wood2(b, i, j, w, h):
    """The charred wood of the first draft; the ember veins only show above the hand."""
    c, g = wood(b, i, j, w, h)
    return (c, g if g and g[3] > 100 else None) if (h - j) / h > .25 else (grain(i, h - j, .1), None)


S6 = dict(sides=6, sw=4)
# tail: the shipped staff's gold bell over a point, with an ember bead between them
lathe("staff", [(0, .15), (4.6, 1.05)], 6, gold_ring, sw=3)
lathe("staff", [(4.4, 2.2), (7.2, 1.45)], 6, gold_ring, sw=4, cap=(True, False))
# the pole, one straight line through the fist
lathe("staff", [(7, 1.25), (31.6, 1.3)], 6, lambda *a: (wood2(*a)[0], None), sw=3)
lathe("staff", [(45.4, 1.3), (64, 1.4)], 6, wood2, sw=3)
# the crimson wrap between three gold bands, and the band under the head, all at the shipped heights
lathe("staff", [(32.4, 1.65), (45, 1.65)], 6, leather, sw=4)
for y in (31.3, 38.0, 44.8, 58.4):
    lathe("staff", [(y, 1.55), (y + .25, 2.15), (y + 1.55, 2.15), (y + 1.8, 1.55)], 6, gold_ring, sw=4)
# the crimson tassel that hangs from the lowest band, gold knots between its links
tube("staff", [(1.9, 31.6, 0), (2.7, 28.6, .2), (3.3, 25.6, -.1), (4.0, 22.4, .1)], [.55, .75, .7, .45],
     lambda k, s, i, j, w, h: (ramp(GOLD, 3.4 + (i == 0)) if j == 0 else CRIM[3 - (k % 2) - (h01(s, j, k) > .7)], None), "tassel")
# the gold socket, an ember band, the cup
lathe("staff", [(63, 2.1), (68.0, 1.75)], 6, gold_ring, sw=4, cap=(True, False))
lathe("staff", [(68.0, 1.9), (69.4, 1.9)], 6, gem_ring, sw=4)
lathe("staff", [(69.4, 2.1), (70.2, 2.9), (72.4, 3.5), (72.0, .2)], 6, gold_ring, sw=4)
# four prongs that hold the orb from below; they end under its middle, inside the turning ring
for k in range(4):
    a = TAU * (k + .5) / 4
    d = np.array([math.sin(a), 0, math.cos(a)])
    tube("staff", [d * r + [0, y + Z, 0] for r, y in ((2.6, 71.2), (7.3, 73.6), (8.0, 77.6), (6.0, 81.6))], [.85, .9, .75, .1],
         lambda k, seg, i, j, w, h: (talon(k, seg, i, j, w, h)[0], None), "talon")


def orb(b, i, j, w, h):
    """The blazing orb of the first draft: dark seams, burning plates."""
    y = (b + 1 - (j + .5) / h) / 7
    n = math.sin(i * .42 + y * 9 + 2.2 * math.sin(y * 7 + i * .13)) + .7 * math.sin(i * .26 * 2 - y * 14)
    n += (h01(i // 2, (b * 9 + j) // 2, 4) - .5) * .7
    t = 0 if n < -1.6 else 1 if n < -1.1 else 2 if n < -.1 else 3 if n < .75 else 4
    return [(120, 16, 8), (196, 44, 10), (232, 96, 16), (250, 158, 40), (255, 226, 150)][t], (*FIRE[max(1, t)], [0, 60, 120, 165, 210][t])


lathe("staff", [(ORB_Y - ORB_R * math.cos(math.pi * k / 7), ORB_R * math.sin(math.pi * k / 7)) for k in range(8)], 10, orb, sw=4)

# the flame wings of the first draft, a fifth smaller, five long feathers and three short ones on each side
SPAR = [(2.4, 70.6, -.3), (7.2, 68.6, -.9), (11.6, 70.2, -1.3), (14.4, 75.4, -1.6)]
def on_spar(t):
    f = t * (len(SPAR) - 1); i = min(int(f), len(SPAR) - 2)
    return (np.array(SPAR[i]) * (1 - f + i) + np.array(SPAR[i + 1]) * (f - i)) + [0, Z, 0]
for side in (1, -1):
    tube("staff", [(np.array(p) + [0, Z, 0]) * [side, 1, 1] for p in SPAR], [.7, .75, .7, .45], spar, "spar")
    for n, (t, a, L, W, bend) in enumerate([(.46, -22, 8.5, 3.3, 30), (.62, 2, 11, 3.6, 34), (.76, 24, 13.8, 3.8, 37), (.88, 45, 16.8, 3.9, 37), (.99, 66, 20, 3.8, 33)]):
        feather("staff", on_spar(t), a, L, W, bend, -.16 + .03 * n, (-.45, .35)[n % 2], 0, side)
    for n, (t, a, L) in enumerate([(.54, -8, 5.2), (.74, 22, 6.2), (.93, 56, 7.2)]):
        feather("staff", on_spar(t), a, L, 3.0, 22, -.08, 1.0, 1, side, segs=2)

# ================================================================ the magic: rune ring, sparks, light, fire
glyphs = [np.asarray(Image.open(os.path.join(os.path.dirname(R.__file__), "textures", f"fire_glyphs{s}.png")).convert("RGBA")) for s in ("", "_glow")]
GH, GW = glyphs[0].shape[:2]
def smoke():
    """Smoke: three plumes that sway up from a bed of coals, the middle one highest."""
    on = {(x, y) for y in (19, 20) for x in range(3, 21)}
    for x0, top in ((4, 8), (11, 3), (18, 8)):
        for y in range(top, 17):
            x = x0 + round(1.3 * math.sin((y - 16) * .62))
            on |= {(x, y), (x + 1, y)}
    rim = {(x + a, y + b) for x, y in on for a in (-1, 0, 1) for b in (-1, 0, 1)}
    return ["".join("#" if (x, y) in on else "o" if (x, y) in rim else "." for x in range(24)) for y in range(24)]
SMOKE = smoke()
def glyph_paint(i, j, w, h):
    if i // 24 == 3 and j // 24 == 1:                             # the shared smoke rune reads as a letter S: this staff has its own
        m = SMOKE[j - 24][i - 72]
        return (tuple(np.array((255, 226, 140)) - np.array((20, 58, 24)) * (j - 24) / 23), (255, 190, 90, 190)) if m == "#" else ((58, 14, 8), None) if m == "o" else (None, None)
    b, g = glyphs[0][j, i], glyphs[1][j, i]
    if b[3] <= 25: return None, (tuple(g) if g[3] else None)
    if max(b[:3]) < 110: return (58, 14, 8), None                # the dark outline cuts the rune out of the orb behind it
    return tuple(b[:3] * .45 + np.array((255, 238, 176)) * .55), (255, 190, 90, 190)
gu, gv, *_ = region(GW, GH, "fire_glyphs", glyph_paint)
RR, TILT, YAW, SPEED = 10.4, 24, 28, 1.5
nrm, ax, bx = (np.array(v) for v in R.frame(TILT, YAW))
RAIL = -1.6                                              # the rail lies this far under the orb's middle, the runes stand on it
rune_part, = R.ring("fire", RR, 4.4, n=10, c=tuple(np.array([0, ORB_Y, 0]) + nrm * (RAIL + 2.9)), tilt=TILT, yaw=YAW, speed=SPEED)
for tex, P, (u0, v0, u1, v1) in rune_part.quads:
    (bl, br, tr, tl), U, V = P, (lambda u: gu + u * GW), (lambda v: gv + v * GH)
    emit("runes", 4, P, [(U(u0), V(v1)), (U(u1), V(v1)), (U(u1), V(v0)), (U(u0), V(v0))], R.cross(R.add(br, R.mul(bl, -1)), R.add(tl, R.mul(bl, -1))))

# the shipped staff's gold ring with its four studs: now the rail that carries the runes
def on_ring(r, y, t): return np.array([0, ORB_Y, 0]) + (ax * math.cos(t) + bx * math.sin(t)) * r + nrm * (y + RAIL)
for k in range(20):
    a, c = TAU * k / 20, TAU * (k + 1) / 20
    o = on_ring(1, -RAIL, (a + c) / 2) - [0, ORB_Y, 0]
    for r0, y0, r1, y1, d in ((RR, -.4, RR, .4, o), (RR - .6, .4, RR - .6, -.4, -o)):
        face("ring", [on_ring(r0, y0, a), on_ring(r0, y0, c), on_ring(r1, y1, c), on_ring(r1, y1, a)], d, lambda i, j, w, h: (ramp(GOLD, 3.4 + (j == 0) - (d is not o)), None), key=("ring", r0 == RR), size=(6, 2))
for k in range(4):
    t = TAU * (k + .5 / 10 * 4 / 4) / 4
    c, o = on_ring(RR - .3, 0, t), on_ring(1, -RAIL, t) - [0, ORB_Y, 0]
    s = np.cross(nrm, o)
    for d, u, v in ((o, s, nrm), (-o, s, nrm), (s, o, nrm), (-s, o, nrm)):
        face("ring", [c + d * .75 - u * .75 - v * .95, c + d * .75 + u * .75 - v * .95, c + d * .75 + u * .75 + v * .95, c + d * .75 - u * .75 + v * .95], d,
             lambda i, j, w, h: (GOLD[4 if j == 0 else 3 if j < h - 1 else 2], None), key="stud")


def spark(i, j, w, h):
    """A four-pointed ember."""
    d = abs(i - 2) + abs(j - 3) * .7
    return (None, None) if d > 2.2 else (FIRE[4 if d < 1.2 else 3], (*FIRE[3], 210))


for x, y, z, s in ((-8.2, 95.5, 3.0, 1.0), (7.0, 99.0, -2.5, .85), (2.6, 104.5, 2.0, .7), (-3.6, 101.0, -4.0, .75), (12.5, 102.0, .5, .8), (-14.5, 98.5, -6.0, .75)):
    c = np.array([x, y + Z, z])
    for u, n in (((1, 0, 0), (0, 0, 1)), ((0, 0, 1), (1, 0, 0))):
        u, n = np.array(u, float), np.array(n, float)
        for f in (1, -1):
            face("sparks", [c - u * s - [0, 1.5 * s, 0], c + u * s - [0, 1.5 * s, 0], c + u * s + [0, 1.5 * s, 0], c - u * s + [0, 1.5 * s, 0]], n * f, spark, key="spark", size=(5, 7))


def halo(i, j, w, h):
    """Thin light: smooth, weak, gone well before the edge."""
    a = max(0, 1 - math.hypot(i + .5 - w / 2, j + .5 - h / 2) / (w / 2)) ** 1.7
    return None, (255, 96 + 60 * a, 20 + 40 * a, 95 * a)


for ux, uy, n in (((1, 0, 0), (0, 1, 0), (0, 0, 1)), ((0, 0, 1), (0, 1, 0), (1, 0, 0)), ((1, 0, 0), (0, 0, 1), (0, 1, 0))):
    ux, uy = np.array(ux) * 17., np.array(uy) * 17.
    for f in (1, -1):
        c = np.array([0, ORB_Y, 0])
        face("halo", [c - ux - uy, c + ux - uy, c + ux + uy, c - ux + uy], np.array(n) * f, halo, key="halo", layer=2, size=(68, 68))

# the fire on the orb: two crossed planes, seen from both sides. Its own file, because the picture is the game's own block sprite and not the staff's skin
fire = []
for k, a in enumerate((45, 135)):
    d = np.array([math.cos(math.radians(a)), 0, math.sin(math.radians(a))]) * 5.4
    b, t = np.array([0, ORB_Y + 2.6, 0]), np.array([0, ORB_Y + 15, 0])
    for P in ([b - d, b + d, t + d, t - d], [b + d, b - d, t - d, t + d]):
        n = np.cross(P[1] - P[0], P[3] - P[0]); n /= np.linalg.norm(n)
        fire.append("fire %d " % k + " ".join("%.3f %.3f %.3f %d %d" % (*p, *uv) for p, uv in zip(P, ((0, 16), (16, 16), (16, 0), (0, 0)))) + " %.4f %.4f %.4f" % tuple(n))

FRAMES = 8
def fire_standin():
    """OFFLINE STAND-IN for the game's animated fire sprite: our own drawing, 8 frames that loop, used only by the preview pictures."""
    out = np.zeros((2, FRAMES * 16, 16, 4), np.uint8)
    pal = [(196, 52, 6), (228, 98, 12), (246, 154, 30), (255, 208, 84), (255, 244, 188)]
    for sp in range(2):
        for f in range(FRAMES):
            p = TAU * f / FRAMES
            for i in range(16):
                x = i + 7 * sp
                top = 10.2 + 3.2 * math.sin(x * 1.15 + p) + 2.2 * math.sin(x * 2.3 - p + sp) + 1.6 * math.sin(x * .55 - 2 * p)
                top *= .55 + .5 * math.sin(math.pi * (i + .5) / 16)
                for y in range(16):
                    k = (top - y) / max(top, 1)
                    if k <= 0: continue
                    hot = k * 3.6 + .9 * math.sin(x * .9 + y * .8 - p) + .5 * math.sin(x * 2.1 - y * .7 - 2 * p)
                    if y > 7 and hot < .1: continue                     # gaps, so the tongues come loose
                    out[sp, f * 16 + 15 - y, i] = (*pal[max(0, min(4, int(hot)))], 255)
                fly = 8 + (f * .85 + h01(i, sp) * 7) % 7                  # a pixel that rises off the tongues
                if h01(i, sp, 3) > .74: out[sp, f * 16 + 15 - int(fly), i] = (*pal[1], 255)
    for sp in range(2): Image.fromarray(out[sp], "RGBA").save(os.path.join(OUT, f"standin_fire_{sp}.png"), optimize=True)
fire_standin()

# ================================================================ into Blender, out of Blender
bpy.ops.wm.read_factory_settings(use_empty=True)
for name, a in ((ID, img), (ID + "_glow", glo)):
    Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(OUT, name + ".png"), optimize=True)
LAYER = {"ring": 3, "runes": 4, "sparks": 5}
objs = []
for g, quads in groups.items():
    for glow in (False, True):
        qs = [q for q in quads if (q[0] == 2) == glow and not (g in LAYER and q[0] == 2)]       # an orbit group is drawn with its glow by the renderer itself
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

SC = 1 / 64 / 0.85                                             # the item model's third-person scale is 0.85
# the hold point lands exactly where the shipped mesh puts its own (place 0.15 0.13 45 0.005167, grip x -6.968, y 37.08)
c45 = math.sqrt(.5)
gx, gy = .15 + (-6.968 + 37.08) * c45 * .005167, .13 + (6.968 + 37.08) * c45 * .005167
orbit = "%.3f %.3f %.3f %.5f %.5f %.5f %.3f 0.000" % (*rune_part.pivot, *rune_part.axis, rune_part.speed)
lines = ["# PREVIEW, not in the mod: docs/owner/art/follower_rework/weapons/emberwake_staff_v2/source/build_emberwake.py",
         "place %.5f %.5f 45.000 %.6f 0.000" % (gx - GRIP * SC * c45, gy - GRIP * SC * c45, SC),
         f"gripxyz 0 {GRIP} 0", "orient manual", "glow FFFFFF 0.10 0.72 1.0", f"orbit 3 {orbit} 0", f"orbit 4 {orbit} 1", f"orbit 5 0 {ORB_Y:.3f} 0 0 1 0 0.000 0.000 1"]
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
drawn = tot + cnt[4] + cnt[5] + len(fire)                     # runes and sparks are drawn twice (body, glow); the fire has its own file
magic = {"runes": cnt[4], "sparks": len([1 for q in groups["sparks"] if q[0] == 0]), "halo": len(groups["halo"]), "fire": len(fire)}
assert sum(magic.values()) <= R.BUDGET, magic
lines[0] += f"; {tot} quads"
def shift(line):
    """Moves everything to the depth the shipped staff has in the hand (its grip z -9.832)."""
    v = line.split()
    if v[0] in ("q", "fire"):
        for k in range(4, 22, 5): v[k] = "%.3f" % (float(v[k]) + DZ)
    elif v[0] in ("gripxyz", "orbit"):
        k = 3 if v[0] == "gripxyz" else 4
        v[k] = "%.3f" % (float(v[k]) + DZ)
    else: return line
    return " ".join(v)


DZ = -9.832 * .005167 / SC
lines, fire = [shift(l) for l in lines], [shift(l) for l in fire]
open(os.path.join(OUT, "fire_quads.txt"), "w", newline="\n").write("# four quads for minecraft:block/fire_0 and fire_1 (sprite uv 0..16), full bright, still\n" + "\n".join(fire) + "\n")
open(os.path.join(OUT, ID + ".txt"), "w", newline="\n").write("\n".join(lines) + "\n")
body = np.array([p[:3] for q in groups["staff"] if q[0] == 0 for p in q[1]])
print("magic", magic, "=", sum(magic.values()), "quads per layer", cnt, "file", tot, "drawn", drawn, "skin used to row", shelf[1] + shelf[2], "body box", body.min(0).round(1), body.max(0).round(1))
assert tot <= 2800 and drawn <= 2800, "over the repo's budget"
