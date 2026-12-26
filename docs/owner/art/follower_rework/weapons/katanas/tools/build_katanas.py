"""Three TRUE katanas as pixel-textured low-poly models: White Tiger, Siderite, Void Origin. PREVIEW: writes only into ../models.

    <venv with bpy, numpy, pillow>/bin/python -B build_katanas.py [white_tiger|siderite|void_origin ...]

Scripted through Blender's Python module (bpy, headless): the script lays out the quads, Blender holds the mesh / UVs / smoothing and saves <id>.blend, and the
game file is exported from that Blender mesh. The skins are painted by this script, pixel by pixel; nothing is baked or drawn by hand.

Units: 1 unit = 1 skin pixel. The sword is 200 long, butt at y = 0. Mesh -x = the cutting EDGE = forward (the mod's convention); +x = the spine (mune).
The sori goes the real way: the tip leans to the spine (+x), so the edge is the convex side.
"""
import math, os, random, sys
import bpy
import numpy as np
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "models")
AT = 256                                    # atlas size; the mesh file's UVs are in 128 space
L, Y_TSUKA, Y_FUCHI, Y_TSUBA, Y_HAB, Y0 = 200, 4, 46, 49, 52, 54
BL, W0, WK, KIS, SORI = L - Y0, 7.4, 5.8, 11.0, 0.024
RIDGE = 0.36                                # shinogi: share of the width, measured from the spine
TW, TD = 8.6, 6.0                           # tsuka: width (x), depth (z)


def rgb(h):
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], float)


def mix(a, b, t):
    return a + (b - a) * min(1, max(0, t))


# ---------------------------------------------------------------- the blade's curves
def u_(y): return max(0.0, (y - Y0) / BL)
def spine(y): return 4 * SORI * BL * u_(y) ** 2 + W0 / 2 - 0.15
def base_w(y): return W0 + (WK - W0) * min(1, (y - Y0) / (BL - KIS))
def kis(y): return max(0.0, (y - (L - KIS)) / KIS)                   # 0 below the yokote, 1 at the point
def width(y): return base_w(y) * (1 - kis(y) ** 2.1)                 # the fukura: the edge sweeps up to the spine
def ridge(y): return RIDGE * base_w(y) * (1 - kis(y) ** 1.3)
def thick(y): return (1.2 - 0.25 * u_(y)) * (1 - 0.92 * kis(y) ** 2)


class Sword:
    def __init__(self, S):
        self.S, self.q, self.skin, self.glow = S, [], np.zeros((AT, AT, 4)), np.zeros((AT, AT, 4))
        self.x = self.y = self.row = 0
        self.rnd = random.Random(S["seed"])

    # ---- skin
    def alloc(self, a, g=None):
        h, w = a.shape[:2]
        if self.x + w > AT:
            self.x, self.y, self.row = 0, self.y + self.row + 1, 0
        assert self.y + h <= AT, "atlas full"
        at = (self.x, self.y)
        self.skin[at[1]:at[1] + h, at[0]:at[0] + w] = a
        if g is not None:
            self.glow[at[1]:at[1] + h, at[0]:at[0] + w] = g
        self.x += w + 1; self.row = max(self.row, h)
        return at

    # ---- geometry
    def quad(self, part, p, uv, out, layer=0, strip=None):
        p = [np.array(v, float) for v in p]
        n = np.cross(p[1] - p[0], p[2] - p[0]) + np.cross(p[2] - p[0], p[3] - p[0])
        if n @ np.asarray(out, float) < 0:
            p, uv = p[::-1], uv[::-1]
        self.q.append((part, layer, strip, p, uv))

    def rect(self, at, w, h, i=0.02):
        x, y = at
        return [(x + i, y + i), (x + w - i, y + i), (x + w - i, y + h - i), (x + i, y + h - i)]

    def prism(self, part, y0, y1, w, d, c, tex_side, tex_cap, w1=None, d1=None, cx=0.0, cx1=None):
        """A box along y with chamfered corners (8 sides), optionally tapering to w1 x d1."""
        w1, d1, cx1 = w1 or w, d1 or d, cx if cx1 is None else cx1
        ring = lambda w, d, cx, y: [np.array((cx + sx, y, sz)) for sx, sz in ((w / 2 - c, -d / 2), (w / 2, -d / 2 + c), (w / 2, d / 2 - c), (w / 2 - c, d / 2), (-w / 2 + c, d / 2), (-w / 2, d / 2 - c), (-w / 2, -d / 2 + c), (-w / 2 + c, -d / 2))]
        a, b = ring(w, d, cx, y0), ring(w1, d1, cx1, y1)
        th, tw = tex_side.shape[:2]; at = self.alloc(tex_side)
        for i in range(8):
            j = (i + 1) % 8
            seg = np.linalg.norm(a[j] - a[i]); ww = min(tw, max(1, round(seg)))
            off = (tw - ww) // 2
            out = (a[i] + a[j]) / 2 - (cx, y0, 0)
            r = self.rect((at[0] + off, at[1]), ww, th)
            self.quad(part, [b[i], b[j], a[j], a[i]], r, out)
        ch, cw = tex_cap.shape[:2]; at = self.alloc(tex_cap)
        for R, y, cxx, o in ((a, y0, cx, -1), (b, y1, cx1, 1)):
            ww, dd = (w, d) if o < 0 else (w1, d1)
            uv = lambda v: (at[0] + min(cw - .02, max(.02, ((v[0] - cxx) / ww + .5) * cw)), at[1] + min(ch - .02, max(.02, (v[2] / dd + .5) * ch)))
            for ix in ((0, 1, 2, 3), (0, 3, 4, 7), (4, 5, 6, 7)):
                self.quad(part, [R[k] for k in ix], [uv(R[k]) for k in ix], (0, o, 0))

    def plate(self, part, img, t, T, glow=None, layer=0, px=1.0):
        """An extruded pixel sprite: two cut-out faces and a wall round every outline (the holes too). T maps (sprite x, sprite y, depth) to the mesh."""
        h, w = img.shape[:2]; at = self.alloc(img, glow)
        a = img[..., 3] > 0
        P = lambda x, y, z: T(np.array([(x - w / 2) * px, (h / 2 - y) * px, z]))
        O = P(w / 2, h / 2, 0)
        for s in (1, -1):
            self.quad(part, [P(0, 0, s * t / 2), P(w, 0, s * t / 2), P(w, h, s * t / 2), P(0, h, s * t / 2)], self.rect(at, w, h), P(w / 2, h / 2, s) - O, layer)
            if glow is not None:
                e = t / 2 + 0.06
                self.quad(part + "_glow", [P(0, 0, s * e), P(w, 0, s * e), P(w, h, s * e), P(0, h, s * e)], self.rect(at, w, h), P(w / 2, h / 2, s) - O, 2)
        def walls(get, n, m, mk):
            for i in range(n + 1):
                for s in (0, 1):                                     # s = 0: the pixel lies after the line, 1: before it
                    j = 0
                    while j < m:
                        on = lambda k: get(i - s, k) and not get(i - 1 + s, k)
                        if not on(j): j += 1; continue
                        k = j
                        while k < m and on(k): k += 1
                        mk(i, i - s, j, k, 1 if s else -1); j = k
        ina = lambda x, y: 0 <= x < w and 0 <= y < h and a[y, x]
        walls(lambda i, k: ina(i, k), w, h, lambda i, c, j, k, o: self.quad(part, [P(i, j, -t / 2), P(i, j, t / 2), P(i, k, t / 2), P(i, k, -t / 2)],
              [(at[0] + c + .3, at[1] + j + .02), (at[0] + c + .7, at[1] + j + .02), (at[0] + c + .7, at[1] + k - .02), (at[0] + c + .3, at[1] + k - .02)], P(w / 2 + o, h / 2, 0) - O, layer))
        walls(lambda i, k: ina(k, i), h, w, lambda i, c, j, k, o: self.quad(part, [P(j, i, -t / 2), P(j, i, t / 2), P(k, i, t / 2), P(k, i, -t / 2)],
              [(at[0] + j + .02, at[1] + c + .3), (at[0] + j + .02, at[1] + c + .7), (at[0] + k - .02, at[1] + c + .7), (at[0] + k - .02, at[1] + c + .3)], P(w / 2, h / 2 + o, 0) - O, layer))

    # ================================================================ the katana
    def blade(self):
        S, R = self.S, self.rnd
        n, rows = BL, 9                                               # row 0 = the mune, rows 1..8 = spine -> edge
        a, g = np.zeros((rows, n, 4)), np.zeros((rows, n, 4))
        a[..., 3] = 255
        pal = {k: rgb(v) for k, v in S["steel"].items()}
        ham = S["hamon"]
        for c in range(n):
            y = Y0 + c + 0.5; k = kis(y); wpx = 8 * (1 - k ** 2.1); rpx = 8 * RIDGE * (1 - k ** 1.3)
            hh = ham(c, R) if k == 0 else min(ham(int(BL - KIS), R), 2.0) + 0.6 * k
            a[0, c, :3] = pal["mune"] if c % 9 else mix(pal["mune"], pal["dark"], .4)
            for r in range(8):
                e = wpx - (r + 0.5)                                    # pixels from the edge
                if k and r + 0.5 >= rpx:                               # the kissaki: one clean cutting line along the fukura, no wave
                    col = pal["edge"] if e < 1.5 else pal["yaki"] if e < 2.6 else pal["ji"]
                elif r + 0.5 < rpx:                                      # shinogi-ji: burnished, darker, a light line on the ridge
                    col = pal["ji2"] if r else mix(pal["ji2"], pal["mune"], .45)
                    if r + 1.5 >= rpx: col = pal["ridge"]
                elif e < hh:                                           # inside the temper line
                    col = pal["edge"] if e < 1 else pal["yaki"]
                elif e < hh + 1:
                    col = pal["nioi"]                                  # the misty bright border of the hamon
                else:
                    col = mix(pal["ji"], pal["dark"], .28 * ((c * 7 + r * 13 + (c // 5) * 3) % 5 == 0))
                    if r + 0.5 < rpx + 1: col = mix(col, pal["dark"], .35)
                if 0 < k and abs(y - (L - KIS) - 0.5) < 0.6 and e >= 1 and r + 0.5 >= rpx: col = pal["nioi"]      # the yokote
                a[r + 1, c, :3] = col
                if k:
                    if e < 1.5: g[r + 1, c] = [*rgb(S["glow"]), 110]
                elif hh <= e < hh + 1 and r + 0.5 >= rpx or e < 1:
                    g[r + 1, c] = [*rgb(S["glow"]), 235 if e >= 1 else 120]
                elif e < hh and r + 0.5 >= rpx:
                    g[r + 1, c] = [*rgb(S["glow"]), 70]
        S["lore"](a, g, R)
        at = self.alloc(a, g)
        ys = [Y0 + (BL - KIS) * i / 13 for i in range(14)] + [L - KIS + KIS * v for v in (.22, .45, .65, .82, .94, 1)]
        X = lambda y, d: spine(y) - d
        def uv(y, d): return at[0] + min(n - .02, max(.02, y - Y0)), at[1] + 1 + min(7.98, max(0.02, d / base_w(y) * 8))
        for s in (1, -1):
            for ya, yb in zip(ys, ys[1:]):
                E = [(y, width(y), 0.0) for y in (ya, yb)]; G = [(y, ridge(y), thick(y)) for y in (ya, yb)]; M = [(y, 0.0, thick(y) * .78) for y in (ya, yb)]
                pt = lambda v, dz=0: (X(v[0], v[1]), v[0], s * (v[2] + dz))
                for nm, A_, B_ in (("hira", E, G), ("shinogi", G, M)):
                    q = [A_[0], B_[0], B_[1], A_[1]]
                    out = (-0.3 if nm == "hira" else 0.1, 0, s)
                    self.quad("blade", [pt(v) for v in q], [uv(v[0], v[1]) for v in q], out, 0, nm + str(s))
                    if nm == "hira" or S.get("groove"):
                        self.quad("blade_glow", [pt(v, .05) for v in q], [uv(v[0], v[1]) for v in q], out, 2, "g" + nm + str(s))
                q = [M[0], M[1]]
                m = lambda y: at[0] + min(n - .02, max(.02, y - Y0))
                self.quad("blade", [pt(q[0]), (X(ya, -.5), ya, 0), (X(yb, -.5) - .5 * kis(yb), yb, 0), pt(q[1])], [(m(ya), at[1] + .9), (m(ya), at[1] + .1), (m(yb), at[1] + .1), (m(yb), at[1] + .9)], (1, 0, s), 0, "mune" + str(s))

    def metal(self, h, w, base, hi, lo, period=0):
        a = np.zeros((h, w, 4)); a[..., 3] = 255
        for y in range(h):
            for x in range(w):
                c = mix(rgb(lo), rgb(base), (h - y) / h * 1.3)
                if y == 0 or (period and (x + y) % period == 0): c = rgb(hi)
                if y == h - 1: c = rgb(lo)
                a[y, x, :3] = c
        return a

    def fittings(self):
        S = self.S; m, d = S["metal"], S["fit"]
        cx = spine(Y0) - W0 / 2
        self.prism("habaki", Y_HAB, Y0 + 5, W0 + 1.7, 3.9, .7, self.metal(7, 10, *m, period=4), self.metal(4, 10, *m), cx=cx, cx1=spine(Y0 + 5) - width(Y0 + 5) / 2)
        self.prism("habaki", Y0 + 5, Y0 + 6.4, W0 + .9, 3.1, .5, self.metal(2, 9, *m), self.metal(3, 9, *m), cx=spine(Y0 + 5) - width(Y0 + 5) / 2)
        for y0, y1 in ((Y_TSUBA, Y_TSUBA + .7), (Y_HAB - .7, Y_HAB)):
            self.prism("seppa", y0, y1, 10.0, 6.4, 1.3, self.metal(1, 8, *m), self.metal(6, 10, *m))
        self.prism("fuchi", Y_FUCHI, Y_TSUBA, TW + 1.2, TD + 1.1, 1.1, self.metal(3, 10, *d), self.metal(7, 10, *d))
        self.prism("kashira", 1.3, Y_TSUKA + .6, TW + 1.0, TD + 1.0, 1.1, self.metal(4, 10, *d), self.metal(7, 10, *d))
        self.prism("kashira", 0, 1.3, TW - 1.6, TD - 1.4, .9, self.metal(1, 8, *m), self.metal(6, 8, *m), w1=TW + .6, d1=TD + .6)
        img, gl = S["tsuba"]()
        self.plate("tsuba", img, 1.6, lambda p: np.array([p[0], (Y_TSUBA + Y_HAB) / 2 + p[2], p[1]]), gl)      # 17 across: 1/12 of the length, 2.3 blade widths

    def tsuka(self):
        S = self.S; same, ito = [rgb(c) for c in S["same"]], [rgb(c) for c in S["ito"]]
        H = Y_FUCHI - Y_TSUKA
        t = np.zeros((H, 9, 4)); t[..., 3] = 255
        for y in range(H):
            for x in range(9):
                t[y, x, :3] = same[0] if (x + y) % 2 == 0 else same[1] if (x + 2 * y) % 5 else same[2]
        self.prism("grip", Y_TSUKA, Y_FUCHI, TW - .8, TD - .8, .8, t, t[:5])
        r = np.zeros((3, 11, 4)); r[..., 3] = 255                      # one ribbon: a lit upper edge, the cloth, a dark lower edge, a woven tick
        for x in range(11):
            r[0, x, :3], r[1, x, :3], r[2, x, :3] = ito[2], ito[1] if x % 3 else mix(ito[1], ito[0], .5), ito[0]
        at = self.alloc(r); R3 = self.rect(at, 11, 3); LO, HI = [(at[0] + .1, at[1] + 2.5), (at[0] + 10.9, at[1] + 2.5)], [(at[0] + .1, at[1] + .5), (at[0] + 10.9, at[1] + .5)]
        n = 8; pitch = H / n; h = 2.7; bx, bz = TW / 2 - .4, TD / 2 - .4
        for i in range(n):
            for s in (1, -1):
                for k, dirn in enumerate((1, -1)):
                    lift = .75 if (i + k) % 2 else .5                    # over and under, alternating like real hishi-maki
                    ya, yb = Y_TSUKA + pitch * i, Y_TSUKA + pitch * (i + 1)
                    x0, x1 = -bx * dirn, bx * dirn
                    lo0, lo1 = max(Y_TSUKA, ya - h / 2), min(Y_FUCHI, yb - h / 2)
                    hi0, hi1 = max(Y_TSUKA, ya + h / 2), min(Y_FUCHI, yb + h / 2)
                    z = lambda e: s * (bz + e)
                    self.quad("ito", [(x0, hi0, z(lift)), (x1, hi1, z(lift)), (x1, lo1, z(lift)), (x0, lo0, z(lift))], R3, (0, 0, s))
                    self.quad("ito", [(x0, hi0, z(lift)), (x1, hi1, z(lift)), (x1, hi1, z(0)), (x0, hi0, z(0))], HI + HI[::-1], (0, 1, 0))
                    self.quad("ito", [(x0, lo0, z(lift)), (x1, lo1, z(lift)), (x1, lo1, z(0)), (x0, lo0, z(0))], LO + LO[::-1], (0, -1, 0))
        for i in range(n + 1):                                           # the turns round the narrow sides
            y = Y_TSUKA + pitch * i; a, b = max(Y_TSUKA, y - h / 2), min(Y_FUCHI, y + h / 2)
            for s in (1, -1):
                x = s * (bx + .65); f = s * bx; z = bz + .77
                R5 = self.rect(at, 7, 3)
                self.quad("ito", [(x, b, -bz), (x, b, bz), (x, a, bz), (x, a, -bz)], R5, (s, 0, 0))
                for e in (1, -1):
                    self.quad("ito", [(x, b, e * bz), (f, b, e * z), (f, a, e * z), (x, a, e * bz)], self.rect(at, 1, 3), (s, 0, e))
                    c = b if e > 0 else a
                    self.quad("ito", [(x, c, -bz), (x, c, bz), (f, c, z), (f, c, -z)], (HI if e > 0 else LO) + (HI if e > 0 else LO)[::-1], (0, e, 0))
        img, gl = S["menuki"]()
        for s, yy in ((1, 27.6), (-1, 22.4)):
            self.plate("menuki", img, 1.0, lambda p, s=s, yy=yy: np.array([p[1] * s, yy + p[0], s * (bz + .85 + p[2])]), gl)

    def aura(self):
        """Four fins of light along the blade (edge, spine, both flats): a stepped, flame-toothed fade in whole pixels, drawn additive by the renderer's glow layer."""
        S, R = self.S, self.rnd; Hf, n = 8, BL + 6
        g = np.zeros((Hf, n, 4)); a = np.zeros((Hf, n, 4)); col, core = rgb(S["aura"]), rgb(S["glow"])
        top = [S["flame"](c) for c in range(n)]
        for c in range(n):
            fade = min(1, c / 10) * (1 if c < n - 10 else (n - c) / 10)
            for r in range(Hf):
                t = top[max(0, min(n - 1, c - r))]                        # the teeth lean to the tip
                if r < t:
                    k = 1 - r / t
                    g[r, c] = [*mix(col, core, k * 1.2 - .35), round((26 + 112 * k ** 1.6) * fade)]
        at = self.alloc(a, g)
        ys = [Y0 + 4 + (BL - KIS - 4) * i / 10 for i in range(11)] + [L - KIS + KIS * v for v in (.4, .7, .9, 1)] + [L + 5.9]
        for nm, base, out, wd in (("e", lambda y: (spine(min(y, L)) - width(min(y, L)), 0), (-1, 0), 6.5), ("s", lambda y: (spine(min(y, L)) + .4 * (y < L), 0), (1, 0), 5.0),
                                  ("f", lambda y: (spine(min(y, L)) - ridge(min(y, L)), thick(min(y, L))), (0, 1), 5.0), ("b", lambda y: (spine(min(y, L)) - ridge(min(y, L)), -thick(min(y, L))), (0, -1), 5.0)):
            for ya, yb in zip(ys, ys[1:]):
                p, uv = [], []
                for y, o in ((ya, 0), (yb, 0), (yb, 1), (ya, 1)):
                    b = base(y); p.append((b[0] + out[0] * wd * o, y, b[1] + out[1] * wd * o)); uv.append((at[0] + min(n - .02, y - Y0), at[1] + .02 + 7.96 * o))
                side = (0, 0, 1) if out[1] == 0 else (1, 0, 0)
                self.quad("aura", p, uv, side, 2); self.quad("aura", p, uv, -np.array(side), 2)

    def motes(self):
        S, R = self.S, self.rnd
        img = S["mote"]; z = np.zeros_like(img); at = self.alloc(z, img); h, w = img.shape[:2]
        for i in range(S.get("motes", 9)):
            y = Y0 + 14 + (BL - 14) * (i + R.random() * .7) / S.get("motes", 9)
            sd = -1 if i % 2 else 1; k = .55 + .5 * R.random()
            x = spine(y) - W0 / 2 + sd * (7.5 + 3 * R.random()); zz = (R.random() - .5) * 6
            for ax in (np.array((1, 0, 0)), np.array((0, 0, 1))):
                p = [np.array((x, y, zz)) + ax * w / 2 * k * sx + np.array((0, h / 2 * k * sy, 0)) for sx, sy in ((-1, 1), (1, 1), (1, -1), (-1, -1))]
                nn = np.cross(ax, (0, 1, 0))
                for o in (nn, -nn): self.quad("motes", p, self.rect(at, w, h), o, 2)

    def build(self):
        self.blade(); self.fittings(); self.tsuka(); self.aura(); self.motes()
        self.glow[self.glow[..., 3] == 0] = 0
        return self


# ================================================================ sprites
def tsuba_of(hole, rim, plate, plate2, accent, lobes=0.0):
    """A 17 px tsuba: hole(i, j) on whole pixels from the middle; the rim, a dark plate, and an accent colour round the cut-outs."""
    n = 17; a = np.zeros((n, n, 4)); inside = lambda i, j: math.hypot(i, j) < 8.6 - lobes + lobes * math.cos(4 * math.atan2(j, i))
    for y in range(n):
        for x in range(n):
            i, j = x - 8, y - 8
            if not inside(i, j) or hole(i, j): continue
            nb = [(i + 1, j), (i - 1, j), (i, j + 1), (i, j - 1)]
            c = rim if any(not inside(*p) for p in nb) else accent if any(hole(*p) for p in nb) else plate2 if (i * 3 + j * 5) % 7 == 0 else plate
            a[y, x] = [*rgb(c), 255]
    return a


def glow_of(a, pick, colour, alpha):
    g = np.zeros_like(a); m = pick(a) & (a[..., 3] > 0)
    g[m] = [*rgb(colour), alpha]
    return g


def is_(h): return lambda a: (np.abs(a[..., :3] - rgb(h)).sum(-1) < 2)


def sprite(rows, pal):
    return np.array([[[*rgb(pal[c]), 255] if c in pal else [0, 0, 0, 0] for c in r] for r in rows], float)


# ================================================================ the three swords
def tiger():
    def lore(a, g, R):                                                 # tiger stripes: tapering slanted wedges from the spine toward the edge
        c = 9
        while c < BL - 14:
            ln = R.choice((4, 5, 6)); wd = R.choice((2, 3))
            for r in range(ln):
                for k in range(max(1, wd - r // 2)):
                    x = c + r + k
                    a[r + (0 if r == 0 else 0), x, :3] = rgb("20222B") if k or r > 2 else rgb("3A3D49")
                    g[r, x] = 0
            c += R.choice((9, 11, 13))
    def tsuba():                                                       # three claw marks cut through on either flat
        a = tsuba_of(lambda i, j: 4 <= abs(j) <= 6 and (i * (1 if j > 0 else -1) + abs(j)) in (2, 5, 8), "F1D27A", "2B2D38", "3A3D4B", "B98A2E")
        return a, glow_of(a, is_("B98A2E"), "8FE4FF", 90)
    menuki = sprite([".oo..o..", "ogGoogo.", "oGWGGGgo", "ogGGGgo.", ".oo.oo.."], {"o": "7A5418", "g": "C8942F", "G": "F1D27A", "W": "FFF6D0"})   # a crouching gold tiger
    return dict(id="vassal_katana__white_tiger_katana", seed=7, place=(-0.05744, -0.05744, 45.0), blocks=1.80, scale=0.018269, pulse="0.12 0.45 1.0", glow="BDF1FF", aura="3FA9FF",
                steel=dict(mune="8B94A6", dark="A3AEC0", ji2="C3CBD8", ridge="FFFFFF", ji="D5DCE7", nioi="A9E6FF", yaki="F2F8FF", edge="FFFFFF"),
                hamon=lambda c, R: 2.5 + 1.0 * math.sin(c * .33) + .45 * math.sin(c * .9 + 1), lore=lore, flame=lambda c: 3.4 + 2.6 * abs(math.sin(c * .29)) ** 3 + 1.8 * (c % 17 < 4),
                metal=("D9A93F", "FFE9A0", "8A5F1C"), fit=("2E303B", "E8EAF0", "17181F"), same=("F4F1E6", "D9D4C4", "A9A392"), ito=("15161D", "2C2E3A", "565A6C"),
                tsuba=tsuba, menuki=lambda: (menuki, None), motes=9, mote=sprite([".c.", "cWc", "cWc", ".c.", ".c."], {"c": "3F8FCF", "W": "E8FBFF"}))


def siderite():
    def lore(a, g, R):                                                 # Widmanstaetten figures of meteoric iron: crossing lamellae, and star flecks
        for c in range(2, int(BL - KIS)):
            for r in range(1, 9):
                v = a[r, c, :3]
                if v.mean() > 150: continue
                if (c + r * 2) % 11 == 0 or (c - r * 2) % 13 == 0: a[r, c, :3] = rgb("8392AE")
                elif (c + r * 2) % 11 == 1: a[r, c, :3] = rgb("323B50")
        for c in range(12, int(BL - 16), 19):
            r = 2 + (c // 19) % 2
            for dx, dr in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
                a[r + dr, c + dx, :3] = rgb("FFFFFF" if dx == dr == 0 else "8FD8FF"); g[r + dr, c + dx] = [*rgb("BFEFFF"), 230 if dx == dr == 0 else 120]
    def tsuba():                                                       # mokko (four lobes), a four-point star cut into each
        a = tsuba_of(lambda i, j: abs(i) + abs(abs(j) - 5) <= 1 or abs(j) == 0 and abs(i) == 6, "C9D6EA", "3D4760", "566281", "7FCBFF", lobes=0.45)
        return a, glow_of(a, is_("7FCBFF"), "9FE3FF", 170)
    star = sprite(["...s...", "...s...", "..sWs..", "ssWWWss", "..sWs..", "...s...", "...s..."], {"s": "A9BEDD", "W": "FFFFFF"})
    return dict(id="vassal_katana__siderite_katana", seed=11, place=(-0.05744, -0.05744, 45.0), blocks=1.80, scale=0.018269, pulse="0.12 0.45 1.0", glow="BFEFFF", aura="4A6CFF",
                steel=dict(mune="2A3042", dark="39435A", ji2="3B455E", ridge="A9BAD6", ji="56637F", nioi="DDF6FF", yaki="A6BEDC", edge="FFFFFF"),
                hamon=lambda c, R: 2.0 + (.9 if c % 14 in (3, 4, 5, 6) else 0) + (.5 if c % 14 in (4, 5) else 0), lore=lore, flame=lambda c: 3.2 + 1.2 * math.sin(c * .17) + 3.0 * (c % 23 in (0, 1)) + 1.4 * (c % 9 == 4),
                metal=("9FB0CC", "F2F8FF", "5A6884"), fit=("2B3246", "9FB4D6", "171B28"), same=("B9C8DE", "8FA0BC", "5F6E8C"), ito=("121831", "24305C", "4C62A6"),
                tsuba=tsuba, menuki=lambda: (star, glow_of(star, is_("FFFFFF"), "BFEFFF", 200)), motes=8,
                mote=sprite(["..c..", "..c..", "ccWcc", "..c..", "..c.."], {"c": "4F8FE0", "W": "FFFFFF"}))


def void():
    def lore(a, g, R):                                                 # a bo-hi (groove) that holds a line of light, and stars deep in the steel
        for c in range(7, int(BL - KIS) - 3):
            a[1, c, :3], a[2, c, :3] = rgb("05060C"), rgb("38D8FF" if c % 7 else "BFF6FF")
            g[2, c] = [*rgb("38C8FF"), 235]
            if c == 7: a[2, c, :3] = rgb("05060C"); g[2, c] = 0
        for _ in range(26):
            c, r = R.randrange(4, int(BL - KIS)), R.choice((4, 5))
            if a[r, c, :3].mean() < 60: a[r, c, :3] = rgb(R.choice(("7C6BFF", "9FEFFF", "4A5AC8"))); g[r, c] = [*rgb("8F8BFF"), 150]
    def tsuba():                                                       # an outer ring held by four thin spokes round an absence
        a = tsuba_of(lambda i, j: 4.7 <= math.hypot(i, j) < 6.6 and abs(abs(i) - abs(j)) > 1, "8FA2D8", "141A30", "232C4E", "6FE6FF")
        return a, glow_of(a, is_("6FE6FF"), "38C8FF", 200)
    moon = sprite(["..mmm..", ".mWWWm.", "mWW.WWm", "mW...Wm", "mWW.WWm", ".mWWWm.", "..mmm.."], {"m": "2FA8D8", "W": "D8FBFF"})
    return dict(id="void_origin_katana", seed=5, place=(-0.10872, -0.13203, 44.75), blocks=1.72, scale=0.015007, pulse="0.17 0.45 1.0", glow="7FE9FF", aura="5A3CFF", groove=True,
                steel=dict(mune="161C34", dark="070912", ji2="121730", ridge="5B78C8", ji="0D1122", nioi="8FF0FF", yaki="1C6E9E", edge="D8FBFF"),
                hamon=lambda c, R: 2.0 + .8 * math.sin(c * .21) + .5 * math.sin(c * .57), lore=lore, flame=lambda c: 4.0 + 2.2 * math.sin(c * .13) + 1.8 * (c % 11 < 3),
                metal=("3FB4DC", "C8F8FF", "1B5E86"), fit=("151A30", "6F86D0", "090B16"), same=("2A7FA8", "1C5578", "123650"), ito=("06070E", "141930", "35427A"),
                tsuba=tsuba, menuki=lambda: (moon, glow_of(moon, is_("D8FBFF"), "8FF0FF", 220)), motes=8, mote=sprite(["cW", "Wc"], {"c": "5A3CFF", "W": "A8F2FF"}))


# ================================================================ Blender: mesh, save, export
def to_blender(sw):
    S = sw.S; idn = S["id"]
    bpy.ops.wm.read_factory_settings(use_empty=True)
    paths = {}
    for nm, arr in (("", sw.skin), ("_glow", sw.glow)):
        p = paths[nm] = os.path.join(OUT, idn + nm + ".png")
        Image.fromarray(np.clip(arr, 0, 255).round().astype(np.uint8), "RGBA").save(p, optimize=True)
    mats = {}
    for ly, nm in ((0, ""), (2, "_glow")):
        m = mats[ly] = bpy.data.materials.new("skin" + nm); m.use_nodes = True; nt = m.node_tree
        im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(paths[nm]); im.image.pack(); im.interpolation = "Closest"
        b = nt.nodes["Principled BSDF"]; nt.links.new(im.outputs["Color"], b.inputs["Emission Color" if ly else "Base Color"]); nt.links.new(im.outputs["Alpha"], b.inputs["Alpha"])
        if ly: b.inputs["Emission Strength"].default_value = 1.0; b.inputs["Base Color"].default_value = (0, 0, 0, 1)
    groups = {}
    for part, ly, strip, p, uv in sw.q: groups.setdefault((part, ly), []).append((strip, p, uv))
    f_ = S["blocks"] / (L * 0.85) / S["scale"]                          # pixels -> the old file's mesh units, so its place line stays as it is (0.85 = the item's third-person display scale)
    lines, info = [], []
    for (part, ly), qs in groups.items():
        V, F, U, ix = [], [], [], {}
        for strip, p, uv in qs:
            f = []
            for v, t in zip(p, uv):
                key = (strip, *np.round(v, 4)) if strip else (len(V),)     # quads of one strip share corners, so Blender smooths along the blade and keeps its ridges sharp
                if key not in ix: ix[key] = len(V); V.append(v)
                f.append(ix[key]); U.append(t)
            F.append(f)
        me = bpy.data.meshes.new(part); me.from_pydata([tuple(v) for v in V], [], [[*dict.fromkeys(f)] for f in F])
        ob = bpy.data.objects.new(part, me); bpy.context.collection.objects.link(ob); me.materials.append(mats[ly])
        me.polygons.foreach_set("use_smooth", [True] * len(me.polygons))
        ul = me.uv_layers.new(name="UVMap"); li = 0; corner = []
        for f, base in zip(F, range(0, len(U), 4)):
            seen = {}
            for j, vi in enumerate(f):
                if vi in seen: corner.append(seen[vi]); continue
                ul.data[li].uv = (U[base + j][0] / AT, 1 - U[base + j][1] / AT); seen[vi] = li; corner.append(li); li += 1
        me.update()
        info.append((part, len(lines), len(F)))
        for fi in range(len(F)):                                         # ---- the export reads the Blender mesh (positions, UVs, corner normals)
            o = ["qn", str(ly)]
            for li in corner[fi * 4:fi * 4 + 4]:
                co = me.vertices[me.loops[li].vertex_index].co; uvv = ul.data[li].uv; n = me.corner_normals[li].vector
                o.append("%.3f %.3f %.3f %.3f %.3f %.4f %.4f %.4f" % (co.x * f_, co.y * f_, co.z * f_, uvv.x * 128, (1 - uvv.y) * 128, n.x, n.y, n.z))
            lines.append(" ".join(o))
    bpy.context.preferences.filepaths.save_version = 0
    bpy.ops.wm.save_as_mainfile(filepath=os.path.join(OUT, idn + ".blend"), compress=True)
    ox, oy, ang = S["place"]
    gy = (Y_TSUKA + Y_FUCHI) / 2
    head = ["# PREVIEW, not in the mod: docs/owner/art/follower_rework/weapons/katanas/tools/build_katanas.py (scripted bpy %s)" % bpy.app.version_string,
            "place %.5f %.5f %.3f %.6f 0.000" % (ox, oy, ang, S["scale"]), "grip %.3f" % (gy / L), "orient manual", "gripxyz 0.000 %.3f 0.000" % (gy * f_), "glow FFFFFF " + S["pulse"]]
    head += ["# part %s %d %d" % i for i in info]
    open(os.path.join(OUT, idn + ".txt"), "w").write("\n".join(head + lines) + "\n")
    body = sum(1 for q in sw.q if q[1] == 0)
    assert len(sw.q) <= 1500, "over the quad budget"
    assert spine(L) > spine(Y0), "sori must lean to the spine"
    print(idn, "body", body, "glow", len(sw.q) - body, "atlas rows", sw.y + sw.row)


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    A = {"white_tiger": tiger, "siderite": siderite, "void_origin": void}
    for k in sys.argv[1:] or A:
        to_blender(Sword(A[k]()).build())
