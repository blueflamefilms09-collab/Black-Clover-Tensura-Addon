"""Three greatswords as pixel-textured low-poly models: Severing Greatsword, Thundercleave, Demon-Destroyer Sword. PREVIEW: writes only into ../models.

    <venv with bpy, numpy, pillow>/bin/python -B build_greatswords.py [severing_greatsword|thundercleave|demon_destroyer_sword ...]

Scripted through Blender's Python module (bpy, headless): the script lays out the quads, Blender holds the mesh / UVs / smoothing and saves <id>.blend, and the game
file is exported from that Blender mesh. The skins are painted by this script, pixel by pixel; nothing is baked or modelled by hand. The atlas, box and sprite-plate
helpers come from the katana preview's builder (../../katanas/tools/build_katanas.py, class Sword).

Units: 1 unit = 1 skin pixel. Every sword is 200 long, butt at y = 0, blade from Y0. Mesh -x = forward.
"""
import json, math, os, random, sys
import numpy as np
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
sys.dont_write_bytecode = True
sys.path.insert(0, os.path.join(HERE, "../../katanas/tools"))
import build_katanas as bk
from build_katanas import AT, bpy, mix, rgb

OUT = os.path.join(os.path.dirname(HERE), "models")
MOD = os.path.abspath(os.path.join(HERE, *[".."] * 7, "src/main/resources/assets/anime_multiverse"))
L, Y0, GRIP, BUDGET = 200.0, 54.0, (9.0, 45.0), 1900                 # the rework standard allows 2000


def h(*k):
    """Deterministic 0..1 hash."""
    x = 2166136261
    for v in k: x = ((x ^ (int(v) & 0xFFFF)) * 16777619) & 0xFFFFFFFF; x ^= x >> 15
    x = (x * 2246822519) & 0xFFFFFFFF
    return ((x ^ x >> 13) & 0xFFFF) / 65535


def lin(pts):
    """Piecewise-linear function through (y, value)."""
    a = np.array(pts, float)
    return lambda y: float(np.interp(y, a[:, 0], a[:, 1]))


def relief(polys, w, hh, ramp, holes=(), line=None):
    """A pixel sprite from outlines (sprite pixels, y down), shaded like pixel art: lit upper-left rim, dark lower-right rim, the body in three steps from light to dark, no speckle; an optional inlaid line."""
    k = 8; im = Image.new("L", (w * k, hh * k)); d = ImageDraw.Draw(im)
    for p in polys: d.polygon([(x * k, y * k) for x, y in p], fill=255)
    for p in holes: d.polygon([(x * k, y * k) for x, y in p], fill=0)
    m = np.asarray(im, float).reshape(hh, k, w, k).mean((1, 3)) > 127
    on = lambda x, y: 0 <= x < w and 0 <= y < hh and m[y, x]
    r = [rgb(c) for c in ramp]; a = np.zeros((hh, w, 4))
    for x in range(w):
        for y in range(hh):
            if not m[y, x]: continue
            u = next(k for k in range(hh + 1) if not on(x, y - 1 - k)); d = next(k for k in range(hh + 1) if not on(x, y + 1 + k)); f = u / max(1, u + d)      # place between the upper and the lower rim
            c = r[4] if u == 0 else r[0] if d == 0 else r[3] if f < .3 or not on(x - 1, y) else r[1] if f > .7 or not on(x + 1, y) else r[2]
            a[y, x] = [*c, 255]
    if line:
        for x, y, c in line:
            if on(x, y): a[y, x, :3] = rgb(c)
    return a


class Great(bk.Sword):
    # ================================================================ the blade
    def section(self, y):
        """The front half of the cut at height y: seven strips between eight points (x, z). The two middle points are the lips of the slot (or meet in the fuller)."""
        S = self.S; a, b, s, g, t = S["xl"](y), S["xr"](y), S["mid"](y), S["gap"](y), S["t"](y); bb = S.get("base_r", S["xr"])(y)      # base_r: the edge without its barbs, so the bevel line stays straight
        w = b - a; bv = min(S["bevel"], .3 * w); f = min(S["fuller"], .16 * w)
        s = min(max(s, a + bv + f + g / 2), bb - bv - f - g / 2) if w > 1 else (a + b) / 2
        lip = t * (.8 if g > 0 else .55)
        return [(a, 0.), (a + bv, t), (max(a + bv, s - g / 2 - f), t), (s - g / 2, lip), (s + g / 2, lip), (min(bb - bv, s + g / 2 + f), t), (bb - bv, t), (b, 0.)]

    def blade(self):
        S = self.S; ys = S["ys"]; n = int(L - Y0); xs = [v[0] for y in ys for v in self.section(y)]
        x0, x1 = math.floor(min(xs)), math.ceil(max(xs)); H = x1 - x0
        a, g = np.zeros((H, n, 4)), np.zeros((H, n, 4)); a[..., 3] = 255
        for c in range(n):
            y = Y0 + c + .5; sec = self.section(y); X = [v[0] for v in sec]
            for r in range(H):
                x = min(max(x0 + r + .5, X[0] + .01), X[7] - .01)
                k = max(0, min(6, sum(x >= v for v in X) - 1))
                if k == 3 and S["gap"](y) > 0: k = 2 if x < (X[3] + X[4]) / 2 else 4           # inside the slot: the lip's colour, so nothing foreign bleeds in
                col, gl = S["paint"](c, x, y, k, X)
                a[r, c, :3] = np.clip(col, 0, 255)
                if gl is not None: g[r, c] = gl
        at = self.alloc(a, g)
        uv = lambda x, y: (at[0] + min(n - .02, max(.02, y - Y0)), at[1] + min(H - .02, max(.02, x - x0)))
        for ya, yb in zip(ys, ys[1:]):
            A, B = self.section(ya), self.section(yb); open_ = S["gap"]((ya + yb) / 2) > 0
            for s in (1, -1):
                for k in range(7):
                    if k == 3 and open_: continue
                    q = [(*A[k], ya), (*A[k + 1], ya), (*B[k + 1], yb), (*B[k], yb)]
                    if sum(abs(q[i][0] - q[j][0]) + abs(q[i][1] - q[j][1]) for i, j in ((0, 1), (3, 2))) < .02: continue
                    out = (-.4 if k == 0 else .4 if k == 6 else 0, 0, s); uu = [uv(v[0], v[2]) for v in q]
                    self.quad("blade", [(v[0], v[2], s * v[1]) for v in q], uu, out, 0, "b%d%d" % (k, s))
                    if S["lit"](k, ya, yb): self.quad("blade_light", [(v[0], v[2], s * (v[1] + .07)) for v in q], uu, out, 2, "l%d%d" % (k, s))
            if open_:
                for k, o in ((3, 1), (4, -1)):                                            # the inner walls of the slot
                    p = [(A[k][0], ya, A[k][1]), (B[k][0], yb, B[k][1]), (B[k][0], yb, -B[k][1]), (A[k][0], ya, -A[k][1])]
                    e = -.6 if k == 3 else .6
                    self.quad("slot", p, [uv(A[k][0] + e, ya), uv(B[k][0] + e, yb), uv(B[k][0] + e, yb), uv(A[k][0] + e, ya)], (o, 0, 0), 0)
                    if S.get("core") == "rod": self.quad("slot_light", [np.array(v) + (o * .06, 0, 0) for v in p], [self.lamp(1)] * 4, (o, 0, 0), 2)
                if S.get("core") == "void":                                              # the renderer's crimson dimensional void, seen through the holes
                    for s in (1, -1):
                        self.quad("void", [(A[3][0], ya, s * .05), (A[4][0], ya, s * .05), (B[4][0], yb, s * .05), (B[3][0], yb, s * .05)], [(0, 0)] * 4, (0, 0, s), 1)

    def lamp(self, k):
        """The middle of a flat colour cell: 0 white-hot, 1 the glow colour, 2 the aura colour."""
        if not hasattr(self, "_lamp"):
            c = np.zeros((3, 9, 4)); g = np.zeros((3, 9, 4)); S = self.S
            for i, (body, gl, al) in enumerate(((S["hot"], S["hot"], 150), (S["glow"], S["glow"], 190), (S["aura"], S["aura"], 150))):
                c[:, i * 3:i * 3 + 3] = [*rgb(body), 255]; g[:, i * 3:i * 3 + 3] = [*rgb(gl), al]
            self._lamp = self.alloc(c, g)
        return self._lamp[0] + 1.5 + 3 * k, self._lamp[1] + 1.5

    def tube(self, part, pts, w, k=0, halo=0.0):
        """A solid diamond-section rod of light through pts [(x, y, z)]; widths w (one per point). halo: a wider see-through one in the glow layer only."""
        pts = [np.array(p, float) for p in pts]; R = []
        for i, p in enumerate(pts):
            d = pts[min(i + 1, len(pts) - 1)] - pts[max(i - 1, 0)]; d /= np.linalg.norm(d)
            u = np.cross(d, (0, 0, 1.)); u /= max(1e-6, np.linalg.norm(u)); v = np.cross(d, u); R.append((p, u, v, w[i]))
        for layer, f, kk in ((0, 1, k), (2, halo or 1.12, 2 if halo else k)):
            for (p, u, v, a), (q, uu, vv, b) in zip(R, R[1:]):
                for i in range(4):
                    e = lambda P, U, V, r, j: P + (U, V, -U, -V)[j % 4] * r * f
                    if max(a, b) < .02: continue
                    self.quad(part + ("_light" if layer else ""), [e(p, u, v, a, i), e(p, u, v, a, i + 1), e(q, uu, vv, b, i + 1), e(q, uu, vv, b, i)], [self.lamp(kk)] * 4,
                              (u, v, -u, -v)[i] + (u, v, -u, -v)[(i + 1) % 4], layer)

    # ================================================================ hilt pieces
    def metal(self, hh, w, ramp, rivet=0):
        r = [rgb(c) for c in ramp]; a = np.zeros((hh, w, 4)); a[..., 3] = 255
        for y in range(hh):
            for x in range(w):
                c = r[4] if y == 0 else r[0] if y == hh - 1 and hh > 2 else r[3] if y == 1 and hh > 4 else r[1] if y >= hh * .66 and hh > 3 else r[2]
                if rivet and x % rivet == rivet // 2 and y == hh // 2: c = r[4]
                a[y, x, :3] = c
        return a

    def ring(self, y0, y1, w, d, ramp, c=1.2, w1=None, d1=None, rivet=0, part="fitting"):
        self.prism(part, y0, y1, w, d, c, self.metal(max(1, round(y1 - y0)), round(max(w, w1 or w)), ramp, rivet), self.metal(5, 9, ramp), w1=w1, d1=d1)

    def grip(self, w, d, core, wrap, turns, bh, lift=.7, step=0.0):
        """An eight-sided handle with a raised band wound round it."""
        y0, y1 = GRIP; H = int(y1 - y0); c = 1.6
        t = np.zeros((H, 9, 4)); t[..., 3] = 255
        for y in range(H):
            for x in range(9): t[y, x, :3] = rgb(core[1 if h(x, y // 2, 9) > .25 else 0])
        self.prism("grip", y0, y1, w, d, c, t, t[:4])
        b = np.zeros((3, 24, 4)); b[..., 3] = 255
        for x in range(24): b[0, x, :3], b[1, x, :3], b[2, x, :3] = rgb(wrap[2]), rgb(wrap[1] if x % 4 else wrap[0]), rgb(wrap[0])
        at = self.alloc(b)
        rg = lambda e: [((w / 2 + e) * sx, (d / 2 + e) * sz) if False else (sx * (w / 2 + e) - (c if k else 0) * sx, sz * (d / 2 + e) - (0 if k else c) * sz)
                        for sx, sz, k in ((1, 1, 0), (1, 1, 1), (-1, 1, 1), (-1, 1, 0), (-1, -1, 0), (-1, -1, 1), (1, -1, 1), (1, -1, 0))]
        I, O = rg(0), rg(lift); pitch = (y1 - y0 - bh) / turns
        for i in range(turns * 8):
            ya, yb = (y0 + pitch * (i + e) / 8 for e in (0, 1)); j, k = i % 8, (i + 1) % 8; P = lambda R, m, y: (R[m][0], y, R[m][1]); out = (O[j][0] + O[k][0], 0, O[j][1] + O[k][1])
            u = at[0] + j * 3; R = lambda v0, v1: [(u + .1, at[1] + v0), (u + 2.9, at[1] + v0), (u + 2.9, at[1] + v1), (u + .1, at[1] + v1)]
            self.quad("wrap", [P(O, j, ya + bh), P(O, k, yb + bh), P(O, k, yb), P(O, j, ya)], R(.1, 2.9), out)
            self.quad("wrap", [P(O, j, ya + bh), P(O, k, yb + bh), P(I, k, yb + bh), P(I, j, ya + bh)], R(.1, .9), (0, 1, 0))
            self.quad("wrap", [P(O, j, ya), P(O, k, yb), P(I, k, yb), P(I, j, ya)], R(2.1, 2.9), (0, -1, 0))

    def gem(self, cx, cy, w, hh, z, dz, ramp, both=True):
        """A cut stone: a table and eight facets, body plus light."""
        r = [rgb(c) for c in ramp]; a = np.zeros((3, 15, 4)); a[..., 3] = 255; g = np.zeros((3, 15, 4))
        for i, c in enumerate((r[4], r[3], r[2], r[1], r[0])): a[:, i * 3:i * 3 + 3, :3] = c; g[:, i * 3:i * 3 + 3] = [*c, (80, 90, 80, 65, 50)[i]]
        a[0, 0, :3] = 255
        at = self.alloc(a, g); cell = lambda i: [(at[0] + i * 3 + x, at[1] + y) for x, y in ((.1, .1), (2.9, .1), (2.9, 2.9), (.1, 2.9))]
        o = [(cx + w / 2 * x, cy + hh / 2 * y) for x, y in ((-.5, 1), (.5, 1), (1, .5), (1, -.5), (.5, -1), (-.5, -1), (-1, -.5), (-1, .5))]
        t = [(cx + (x - cx) * .55, cy + (y - cy) * .55) for x, y in o]
        for s in (1, -1) if both else (1,):
            for ly, e in ((0, 0), (2, .05)):
                p = "gem_light" if ly else "gem"
                for i, sh in zip(range(8), (1, 1, 2, 3, 4, 3, 2, 1)):
                    j = (i + 1) % 8
                    self.quad(p, [(*o[i], s * (z + e)), (*o[j], s * (z + e)), (*t[j], s * (z + dz + e)), (*t[i], s * (z + dz + e))], cell(sh), (o[i][0] - cx, o[i][1] - cy, s * 2), ly)
                for ix in ((0, 1, 2, 7), (7, 2, 3, 6), (6, 3, 4, 5)):
                    self.quad(p, [(*t[k], s * (z + dz + e)) for k in ix], cell(0 if ix[0] < 7 else 1 if ix[0] == 7 else 2), (0, 0, s), ly)

    def flat(self, part, img, cx, cy, thick, glow=None, z=0.0):
        """A sprite plate standing in the sword's plane (sprite up = toward the point)."""
        self.plate(part, img, thick, lambda p: np.array([cx + p[0], cy + p[1], z + p[2]]), glow)

    # ================================================================ light round the blade
    def aura_fins(self, wd=8.0, depth=6.0):
        """Light that stands off the blade on all four sides: a skirt that follows the outline in the sword's plane, and a fin on each flat, fading in whole pixels with teeth."""
        S = self.S; Hf = 8
        side = {}
        for nm, f in (("l", S["hull_l"]), ("r", S["hull_r"])):
            yy = [Y0 + 5 + (L - Y0 - 5) * i / 14 for i in range(15)] + [y for y in S["ys"] if y > L - 32 or S.get("hug") and y > Y0 + 5]
            side[nm] = [np.array((f(y), y)) for y in sorted(set(yy))]
        tip = np.array(((S["hull_l"](L) + S["hull_r"](L)) / 2, L))
        n = 0
        for nm, sg in (("l", -1), ("r", 1)):
            P = [p for p in side[nm] if np.linalg.norm(p - tip) > .5] + [tip]; N = []
            for i in range(len(P)):
                d = P[min(i + 1, len(P) - 1)] - P[max(0, i - 1)]; nn = np.array((d[1], -d[0])) * sg; nn = nn / np.linalg.norm(nn); N.append(np.array((sg, .15)) if S.get("hug") and P[i][1] < 182 else nn)
            N[-1] = np.array((0, 1.))
            s = np.concatenate([[0], np.cumsum([np.linalg.norm(b - a) for a, b in zip(P, P[1:])])]); side[nm] = (P, N, s); n = max(n, math.ceil(s[-1]))
        a, g = np.zeros((Hf, n, 4)), np.zeros((Hf, n, 4)); col, core = rgb(S["aura"]), rgb(S.get("aura_core", S["glow"]))
        top = [max(1.6, S["flame"](c)) for c in range(n)]; hi = S.get("aura_max", 140)         # never below 1.6 pixels, or the line at the edge breaks up
        for c in range(n):
            for r in range(Hf):
                t = top[max(0, c - r)]
                if r < t: k = 1 - r / t; g[r, c] = [*mix(col, core, k * 1.2 - .35), round((.17 * hi + .83 * hi * k ** 1.6) * min(1, c / 9))]
        at = self.alloc(a, g)
        for P, N, s in side.values():
            sc = (n - .04) / s[-1]
            for i in range(len(P) - 1):
                p = [(*P[i], 0), (*P[i + 1], 0), (*(P[i + 1] + N[i + 1] * wd), 0), (*(P[i] + N[i] * wd), 0)]
                uv = [(at[0] + .02 + s[i + e] * sc, at[1] + v) for e, v in ((0, .02), (1, .02), (1, 7.98), (0, 7.98))]
                for o in (1, -1): self.quad("aura", p, uv, (0, 0, o), 2)
        yy = [Y0 + 8 + (L - Y0 - 14) * i / 8 for i in range(9)]
        for sz in (1, -1):
            for ya, yb in zip(yy, yy[1:]):
                p, uv = [], []
                for y, o in ((ya, 0), (yb, 0), (yb, 1), (ya, 1)):
                    p.append((S["mid"](y), y, sz * (S["t"](y) * .6 + depth * o))); uv.append((at[0] + min(n - .02, y - Y0), at[1] + .02 + 7.96 * o))
                for o in (1, -1): self.quad("aura", p, uv, (o, 0, 0), 2)

    def rivet(self, x, y, thick, ramp, s=3):
        """A real rivet: a small block that goes through the guard and stands proud on both faces."""
        a = np.zeros((s, s, 4)); a[..., 3] = 255; a[..., :3] = rgb(ramp[3]); a[0, :, :3] = rgb(ramp[4]); a[-1, :, :3] = rgb(ramp[1])
        self.flat("rivet", a, x, y, thick)

    def cross(self, img, x, y, z, k, tilt=0.0):
        """A small light standing free: two crossed pixel cards, leaning by tilt degrees in the sword's plane."""
        key = id(img)
        if not hasattr(self, "_c"): self._c = {}
        if key not in self._c: self._c[key] = self.alloc(np.zeros_like(img), img)
        at = self._c[key]; hh, w = img.shape[:2]
        t = math.radians(tilt); up = np.array((math.sin(t), math.cos(t), 0))
        for ax in (np.array((math.cos(t), -math.sin(t), 0)), np.array((0, 0, 1.))):
            p = [np.array((x, y, z)) + ax * w / 2 * k * sx + up * hh / 2 * k * sy for sx, sy in ((-1, 1), (1, 1), (1, -1), (-1, -1))]
            nn = np.cross(ax, up)
            for o in (nn, -nn): self.quad("motes", p, self.rect(at, w, hh), o, 2)

    def build(self):
        self.lamp(0); self.blade(); self.S["hilt"](self); self.aura_fins(*self.S.get("fins", ())); self.S["air"](self)
        self.glow[self.glow[..., 3] == 0] = 0
        return self


def steel(r, c, x, y, k, X, seed, light=0):
    """The shared metal: a bright cutting line, two tones on the bevels, a hard line where the bevel meets the flat, long grain and slanted sheens on the flat. Returns a ramp step."""
    e = min(x - X[0], X[7] - x)
    if e < 1: v = 5
    elif k == 0: v = 4 if x < X[1] - 1 else 2
    elif k == 6: v = 3 if x > X[6] + 1 else 4
    elif k in (1, 5):
        d = min(x - X[1], X[6] - x); sh = (c + int(x) * 2 + seed * 17) % 47
        v = 1 if d < 1 else 3 if sh < 7 or sh in (10, 11) else 2
        if h(int(x), (c + int(x) * 5) // 9, seed) < .13: v -= 1
    else: v = 1 if k == 2 else 0 if k == 3 else 2
    if y < Y0 + 7: v -= 1
    return max(0, min(5, v + light))


# ================================================================ the three swords
GOLD, OLDGOLD = ("6B4312", "A8721F", "D9A53A", "F2CB62", "FFF0B0"), ("5E3F10", "9A6C1E", "CEA03C", "E8C25E", "FFEDAA")


def severing():
    """A blade that has been cut in two and still holds: a long open slot on the centre line with a rod of light in it (three bright beads, as on the old strip), a spear point, eight blades engraved, four in the air."""
    R = [rgb(c) for c in ("56658C", "8595BA", "BCC8DE", "D6DFEE", "EEF3FB", "FFFFFF")]; blue = "56B8FF"
    xr = lin([(54, 12.5), (61, 16.5), (68, 14.6), (174, 14.2), (200, 0)]); xl = lambda y: -xr(y)
    gap = lin([(74, 0), (80, 4.2), (160, 4.2), (168, 0)])
    glyph = {(0, 0), (1, 0), (2, 0), (3, -1), (3, 0), (3, 1), (3, -2), (3, 2), (2, -2), (2, 2), *[(i, 0) for i in range(4, 14)], *[(i, 1) for i in range(4, 11)]}           # a sword along the blade: grip, guard, blade
    def paint(c, x, y, k, X):
        col = R[steel(R, c, x, y, k, X, 1)]; g = None
        if x < X[0] + 1 or x > X[7] - 1: g = [*rgb(blue), 90]
        if k in (2, 3, 4) and y > 60: g = [*rgb(blue), 110 if gap(y) > 0 else 40]; col = mix(col, rgb(blue), .28)
        if k in (1, 5) and 66 < y < 172: col = R[3 if (c + int(x) * 2) % 46 < 6 else 2]           # calm steel under the engraving, so the cuts read
        for i in range(8):                                                                       # Sword Rain's eight blades, four on each side of the slot: a shallow cut, fading toward the point
            sd = -1 if i % 2 else 1; gy, gx = c - (26 + i // 2 * 23 + (i % 2) * 8), sd * (math.floor(x) + .5 - sd * 6.5)
            f = 1 - .2 * (i // 2)
            if (gy, round(gx)) in glyph and k in (1, 5): col = mix(R[2], rgb("3E62A8"), .85 * f); g = [*rgb(blue), round(34 * f)]
        return col, g
    def hilt(sw):
        n, m = 63, 27; f = lambda p: [(n - x, y) for x, y in p]
        wing = [(31.5, 14), (19, 12), (8, 6), (2, 0), (3, 9), (10, 17), (21, 22), (31.5, 23)]; low = [(31.5, 14), (24, 15), (20, 19), (24, 23), (31.5, 25)]
        sw.flat("guard", relief([wing, f(wing)], n, m, GOLD), 0, 51.5, 4.6)
        sw.flat("guard", relief([low, f(low)], n, m, GOLD), 0, 51.5, 6.4)
        for sx, sy in ((19.5, 17.5), (13, 14.5), (7.5, 9.5)):                                    # the studs of the old crossbar
            for sg in (1, -1): sw.rivet(sg * (n / 2 - sx), 51.5 + m / 2 - sy, 5.8, GOLD)
        lan = [(6, 28), (1, 24), (0, 14), (4, 10), (6, 0), (8, 0), (10, 10), (14, 14), (13, 24), (8, 28)]                     # langets: gold tongues that clamp the blade
        sw.flat("langet", relief([lan], 14, 28, GOLD), 0, 59, 7.8)
        sw.gem(0, 56, 9, 11, 3.9, 1.9, ("0E3A8C", "1C62C8", "3C96F2", "86CCFF", "DDF4FF"))
        sw.ring(45, 48.5, 10.5, 9, GOLD); sw.ring(6.5, 9, 10, 8.6, GOLD); sw.ring(0, 6.5, 6, 5, GOLD, w1=12, d1=9, c=1.4)
        sw.gem(0, 4.6, 5, 5, 3.7, 1.3, ("0E3A8C", "1C62C8", "3C96F2", "86CCFF", "DDF4FF"))
        sw.grip(8, 7, ("2B1A12", "4A2E1C"), ("5E3A20", "8A5A32", "C08A50"), 7, 3.0)
        sw.tube("rod", [(0, y, 0) for y in (75, 82, 120, 158, 167)], [0, .7, .7, .7, 0], 1, 1.9)
        for y in (88, 120, 151): sw.tube("rod_bead", [(0, y + e, 0) for e in (-11, -7, 7, 11)], [.3, 1.25, 1.25, .3], 0, 1.7)            # the three bright segments of the old strip
    img = bk.sprite(["...W...", "..cWc..", "..cWc..", "..cWc..", "..cWc..", "..cWc..", "..cWc..", "..cWc..", "..cWc..", "..cWc..", "cWWWWWc", "c..W..c", "...c...", "...W..."], {"c": "2F7FE0", "W": "CDEBFF"})
    def air(sw):                                                                                 # Sword Rain: four swords of light keep pace with the blade
        for y, x, z, k, a in ((90, 27, 3, 1.0, 9), (108, -25, -4, 1.25, -5), (139, 24, -3, 1.35, 4), (160, -26, 4, .95, -11)): sw.cross(img, x, y, z, k, a)
    S = dict(id="severing_greatsword", blocks=3.0, seed=1, xl=xl, xr=xr, hull_l=xl, hull_r=xr, mid=lambda y: 0.0, gap=gap, t=lin([(54, 2.6), (166, 2.0), (190, 1.5), (200, .1)]),
             bevel=5.5, fuller=1.6, ys=[54, 61, 68, 74, 77, 80, 100, 120, 140, 160, 164, 168, 174, 182, 191, 200], paint=paint, lit=lambda k, a, b: k in (0, 1, 2, 4, 5, 6) or k == 3 and a >= 66,
             core="rod", hot="E8F8FF", glow=blue, aura="2A6CFF", hilt=hilt, air=air, flame=lambda c: 4.6 + 1.6 * math.sin(c * .16) + 1.0 * math.sin(c * .41), pulse="0.10 0.5 1.0")
    return S


def thunder():
    """Storm-black steel split by a lightning-shaped crack with the bolt still in it; low back-swept barbs, gold inlays along both edges, a block-ended gold crossbar with a bolt on each end, and two stones for its two charges."""
    R = [rgb(c) for c in ("0C1722", "162838", "22394C", "35566C", "6FA3B8", "E8FFFF")]; cy = "7FF0FF"
    zig = [(92, 2.5), (104, 4.5), (108, -1), (122, -5.5), (127, 1), (142, 5.5), (147, -1), (160, -4.5), (165, 1), (178, 3.5), (182, 0), (194, -1)]
    vein = [(58, 0), (64, 2.5), (70, 0), (76, -2.5), (83, 0)]                                    # the bolt starts at the guard stone and runs behind the two ricasso stones
    mid = lin([(54, 0), *vein, *zig, (200, -1)]); gap = lin([(88, 0), (104, 3.4), (165, 3.2), (186, 0)])
    hl = lin([(54, -12), (70, -11), (150, -15), (172, -15.5), (200, -1)]); hr = lin([(54, 12), (70, 11), (150, 14), (176, 14), (200, -1)])
    barb = []
    for y in (92, 114, 136, 158): barb += [(y - 1, hr(y - 1)), (y, hr(y) + 2.8), (y + 13, hr(y + 13))]                                  # four low barbs: steep toward the guard, a long clean slope toward the point
    xr = lin([(54, 12), (70, 11), *barb, (176, 14), (200, -1)])
    ys = sorted({54., *[float(p[0]) for p in vein + zig + barb], 88., 186., 200.})
    veins = {}
    for i, (y0_, x_, d) in enumerate(((101, 4, 1), (112, -4, -1), (125, -4, -1), (134, 4, 1), (145, 5, 1), (155, -4, -1), (167, 0, 1))):       # thin forks running from the crack into the flats
        x, y = float(x_), y0_
        for j in range(9):
            veins[(int(y - Y0), math.floor(x))] = j; y += 1; x += d * (1 if (j + i) % 3 else 0)
    def paint(c, x, y, k, X):
        v = steel(R, c, x, y, k, X, 2); col = R[v]; g = None
        near = min(abs(x - X[3]), abs(x - X[4])); f = min(1, max(0, (y - 56) / 34)) * min(1, max(0, (198 - y) / 26))                     # the light in the steel grows from the guard and dies toward the point
        if near < 6 and k in (1, 5): col = mix(col, rgb("2C86A8"), .2 * f * math.ceil(3 * (1 - near / 6)))
        if k in (2, 3, 4) and 57 < y < 195: a = near < 1; col = mix(col, rgb("9DEBFF" if a else "3AA9CC"), .55 + .45 * f if a else .3 + .7 * f); g = [*rgb(cy), (110 + 90 * f) if a else 30 + 60 * f]
        elif (c, math.floor(x)) in veins and k in (1, 5): j = veins[(c, math.floor(x))]; col = rgb("B8F6FF" if j < 4 else "5CC9E4"); g = [*rgb(cy), 210 - 16 * j]
        elif x < X[0] + 1 or x > X[7] - 1: g = [*rgb(cy), 100 * min(1, (y - 54) / 30)]
        e = min(x - hl(y), hr(y) - x); j = (c - 6) % 14                                          # the gold inlays of the old blade, along both bevels up to the shoulder
        if 6 <= c < 118 and 1.4 < e <= 5.4 and j < 7:
            col = rgb("0A131C") if j in (0, 6) or e > 4.6 else rgb(OLDGOLD[3 if e < 2.4 else 2 if j < 4 else 1]); g = None
        return col, g
    def hilt(sw):
        n, m = 65, 40; f = lambda p: [(n - x, y) for x, y in p]; G = OLDGOLD
        bar = [(32.5, 20), (10, 20), (10, 28), (32.5, 28)]; tine = [(10, 20), (4.5, 20), (6.5, 11), (3, 11), (9.5, 0), (8.5, 7.5), (12.5, 7.5)]      # the old crossbar, and a lightning bolt that stands on each end block
        sw.flat("guard", relief([bar, f(bar)], n, m, G), 0, 55, 4.6); sw.flat("guard", relief([tine, f(tine)], n, m, G), 0, 55, 3.4)
        blk = relief([[(0, 0), (11, 0), (11, 13), (0, 13)]], 11, 13, G)
        for sg in (1, -1):
            sw.flat("guard", blk, sg * 25, 51, 7.6)
            for x in (12, 16.5): sw.rivet(sg * x, 51, 5.8, G)
        hub = [(9, 0), (15, 4), (18, 11), (15, 18), (9, 22), (3, 18), (0, 11), (3, 4)]
        sw.flat("guard", relief([hub], 18, 22, G), 0, 51, 7.4)
        st = ("0B4A66", "1484A8", "35C6E8", "9CF2FF", "F0FFFF")
        sw.gem(0, 51, 9, 11, 3.7, 1.9, st)
        for y in (70, 83):                                                                      # the two charges
            sw.flat("setting", relief([[(5, 0), (10, 5), (5, 10), (0, 5)]], 10, 10, G), 0, y, 6.4); sw.gem(0, y, 6, 6, 3.2, 1.6, st)
        sw.ring(43.5, 46, 10.5, 9, G); sw.ring(7.5, 10, 10, 8.6, G); sw.ring(1.8, 7.5, 13, 10, G, rivet=3); sw.ring(0, 1.8, 9, 7, G, w1=12, d1=9)
        sw.gem(0, 4.7, 5, 5, 5, 1.0, st)
        turns, bh = 5, 3.0; sw.grip(8, 7, ("0D1420", "18243A"), ("1C2C4A", "2E4870", "5C86B8"), turns, bh); p = (GRIP[1] - GRIP[0] - bh) / turns
        t = np.zeros((2, 8, 4)); t[..., 3] = 255
        for i, c in enumerate((G[4], G[3], G[2], G[1])): t[:, i * 2:i * 2 + 2, :3] = rgb(c)
        at = sw.alloc(t)
        for j, (ox, oz) in ((1, (0, 1)), (3, (-1, 0)), (5, (0, -1)), (7, (1, 0))):                  # gold diamond studs between the cord bands, on all four sides
            for i in range(turns):
                y = GRIP[0] + p * (i + (j + .5) / 8) + bh / 2 + p / 2
                if not GRIP[0] + 2 < y < GRIP[1] - 3: continue
                o = np.array((ox, 0, oz), float); s_ = np.array((oz, 0, -ox), float); c_ = o * (4.05 if ox else 3.55) + (0, y, 0); E = [c_ + s_ * 2 * a + np.array((0, 2 * b, 0)) for a, b in ((0, 1), (1, 0), (0, -1), (-1, 0))]; top = c_ + o * 1.2
                for q in range(4):
                    u = at[0] + (0, 3, 2, 1)[q] * 2; sw.quad("stud", [E[q], E[(q + 1) % 4], top, top], [(u + .2, at[1] + .2), (u + 1.8, at[1] + .2), (u + 1.8, at[1] + 1.8), (u + 1.8, at[1] + 1.8)], (E[q] + E[(q + 1) % 4]) / 2 - c_ + o)
        by = sorted({88., 96., 186., *[float(p_[0]) for p_ in zig if 90 < p_[0] < 186]})
        sw.tube("bolt", [(mid(y), y, 0) for y in by], [gap(y) * (.29 if 100 < y < 170 else .46) for y in by], 0, 2.0)
    def air(sw):                                                                                 # three arcs that leap off the steel and strike it again; both feet stand inside the edge
        for i, (y, sd, z) in enumerate(((100, -1, 1), (134, 1, -1), (166, -1, 1))):
            f = hl if sd < 0 else hr; pts = []
            for j, (u, b) in enumerate(((0, -3), (.16, 3), (.4, 7.5), (.52, 5), (.8, 8.5), (.9, 3), (1, -3))):
                yy = y + 23 * u; pts.append((f(yy) + sd * b, yy, z * max(0, b) * .3))
            sw.tube("arc", pts, [.75, .85, .9, .9, .85, .8, .75], 0, 2.0)
        spark = bk.sprite(["..W", ".Wc", "WWW", "cW.", "W.."], {"c": "39A9E0", "W": "E8FFFF"})      # a chip of lightning, not a plus sign
        for y, x, z, k, a in ((92, 22, 3, 1.0, 0), (118, -25, -3, 1.5, 15), (160, 25, 4, 1.25, -20), (184, 17, -2, .8, 10)): sw.cross(spark, x, y, z, k, a)
    return dict(id="thundercleave", blocks=2.52, seed=2, xl=hl, xr=xr, hull_l=hl, hull_r=hr, base_r=hr, mid=mid, gap=gap, t=lin([(54, 2.6), (170, 2.1), (188, 1.5), (200, .1)]), bevel=4.5, fuller=1.5, ys=ys,
                paint=paint, lit=lambda k, a, b: True, core="rod", hot="EFFFFF", glow=cy, aura="2F8CFF", hilt=hilt, air=air,
                flame=lambda c: 4.0 + 2.2 * (1 - (c % 24) / 24) + .8 * math.sin(c * .4), fins=(7.0, 5.5), pulse="0.20 0.45 1.0")


def destroyer():
    """A worn slab of black iron that widens to a broken point: bites out of the edge, three staggered holes that show the void, a dim red crack from hole to hole, a big four-leaf clover, black shards of anti magic."""
    R = [rgb(c) for c in ("0B090E", "17131B", "241E2A", "352D3D", "5E5468", "A79FB2")]; red = "FF2A3C"
    hl = lin([(54, -11), (62, -12), (160, -15.5), (182, -16), (196, -4), (200, 5)]); hr = lin([(54, 11), (62, 12), (160, 14.5), (186, 14.5), (200, 5)])
    nl = [(116, 0), (119, 3.6), (122, 2.2), (126, 0), (178, 0), (181, 2.6), (183, 0)]; nr = [(95, 0), (98, 3), (101, 3.4), (104, 0), (157, 0), (160, 4), (165, 1.4), (168, 0)]
    dl, dr = lin([(54, 0), *nl, (200, 0)]), lin([(54, 0), *nr, (200, 0)])
    xl, xr = lambda y: hl(y) + dl(y), lambda y: hr(y) - dr(y)
    holes = [(91, 0), (93, 4.5), (98, 7.4), (103, 5.5), (106, 0), (118, 0), (120, 5), (126, 8.2), (131, 5.2), (134, 0), (146, 0), (149, 6), (155, 11.5), (160, 9.5), (165, 12), (170, 6), (174, 0)]
    gap, mid = lin([(54, 0), *holes, (200, 0)]), lin([(54, 0), (84, 0), (92, -4), (105, -4), (119, 4.4), (133, 4.4), (147, -3.5), (173, -3.5), (188, 0), (200, 5)])
    rims = [(91, 106), (118, 134), (146, 174)]
    ys = sorted({54., 62., 76., 84., 112., 140., 186., 188., 191., 196., 200., *[float(p[0]) for p in nl + nr + holes]})
    def paint(c, x, y, k, X):
        v = steel(R, c, x, y, k, X, 3); col = R[v]; g = None
        if (k in (0, 6)) and h(c // 2, int(x), 4) < .12: col = R[max(1, v - 2)]                       # a chipped, unpolished edge
        if k in (1, 5):
            f = h(c // 5, int(x) // 3, 11)
            if f < .10 and h(c, int(x), 6) < .7: col = rgb(("4A2018", "6B2E1C", "3A1614")[int(h(c, int(x), 8) * 3)])                    # rust
            if (c + int(x) * 3) % 61 == 0 or (c - int(x) * 2) % 53 == 0: col = R[4]                       # old cuts
        hole = gap(y) > 0
        if k in (2, 3, 4):
            if hole: col = rgb("8E1626"); g = [*rgb(red), 170]
            elif 82 < y < 187:                                                                    # an uneven crack, one pixel wide: bright where it leaves a hole, almost out between them
                d = min(min(abs(y - a), abs(y - b)) for a, b in rims); f = max(.16, 1 - d / 7); a = abs(x - (X[3] + X[4]) / 2 - (1 if h(c // 3, 31) > .6 else -1 if h(c // 3, 31) < .3 else 0)) < .55
                if a and (f > .4 or h(c // 2, 33) > .25): col = mix(rgb("4A0D18"), rgb("E0283A"), f); g = [*rgb(red), 40 + 170 * f]
        elif k in (1, 5) and y > 66:
            d = min(abs(x - X[2]), abs(x - X[5]))
            if hole and (d < 1 or h(c // 3, int(x), 21) < .5 * max(0, 1 - d / 3.5)): col = mix(col, rgb("7A1424"), .7); g = [*rgb(red), 50]            # the vein bleeds into the iron
        return col, g
    def hilt(sw):
        n, cy = 48, 61; c0 = n / 2                                                              # the old clover: four heart-shaped leaves on the diagonals, half again as wide as the blade
        def leaf(x, y):
            for q in range(4):
                a = math.pi / 4 + q * math.pi / 2; u = (x - c0) * math.cos(a) + (y - c0) * math.sin(a); v = abs((y - c0) * math.cos(a) - (x - c0) * math.sin(a))
                if (math.hypot(u - 17.3, v - 5.2) < 7.8 or 1 < u < 17 and v < u * .82) and not (u > 21 and v < (u - 21) * .7): return True
            return False
        on = np.array([[leaf(x + .5, y + .5) for x in range(n)] for y in range(n)]); I = [rgb(c) for c in ("0D0A10", "1C1721", "2B2433", "5A5068", "A096AE")]
        img, g = np.zeros((n, n, 4)), np.zeros((n, n, 4)); off = [(x, y) for y in range(-1, n + 1) for x in range(-1, n + 1) if not (0 <= x < n and 0 <= y < n and on[y, x])]; O = np.array(off, float)
        for y in range(n):
            for x in range(n):
                if not on[y, x]: continue
                D = O - (x, y); q = np.hypot(D[:, 0], D[:, 1]); d = q.min(); w = D[q.argmin()]; lit = -(w[0] + 1.4 * w[1]) < 0                 # which way the nearest edge lies: rims that face down are darker
                img[y, x] = [*(I[4 if not lit else 3] if d < 1.2 else I[2] if d < 3 else I[1]), 255]
                if 4 <= d < 4.9: img[y, x, :3] = rgb("64131F"); g[y, x] = [*rgb(red), 34]                                                # a thin dark-red line inside each leaf
        sw.flat("clover", img, 0, cy, 4.8, g)
        IRON = ("0D0A10", "1C1721", "30283A", "5A5068", "A096AE")
        star = np.zeros((21, 21, 4)); sg = np.zeros((21, 21, 4))                                    # the red four-point star of the old hub
        for y in range(21):
            for x in range(21):
                u, v = sorted((abs(x - 10), abs(y - 10))); e = v + 1.5 * u
                if e <= 10.4: star[y, x] = [*rgb("E0283A" if e < 5 else "B0182A" if e < 8.2 else "7A101E"), 255]; sg[y, x] = [*rgb(red), 90 if e < 8 else 50]
        sw.flat("star", star, 0, cy, 6.4, sg)
        sw.gem(0, cy, 7, 7, 3.2, 2.0, ("3A0610", "7E0E1E", "C81A2E", "FF4A54", "FFC0B8"))
        sw.ring(43, 45.5, 10, 9, IRON); sw.ring(45.5, 58, 7.4, 6, IRON); sw.ring(7, 9.5, 10, 9, IRON); sw.ring(2.5, 7, 12.5, 10.5, IRON, rivet=4); sw.ring(0, 2.5, 5, 4, IRON, w1=11.5, d1=9.5)
        sw.gem(0, 4.8, 4, 4, 5.2, .9, ("3A0610", "7E0E1E", "C81A2E", "FF4A54", "FFC0B8"))
        sw.grip(8, 7, ("0D0A10", "17121A"), ("17131B", "2E2734", "5E5468"), 8, 3.2)                              # black, as it was
    def air(sw):                                                                                 # black shards torn from the bites, each with a red heart line
        a = np.zeros((8, 8, 4)); a[..., 3] = 255; g = np.zeros((8, 8, 4))
        a[:, :4, :3] = rgb("1E1724"); a[:, 4:, :3] = rgb("5E5068"); a[0, :, :3] = rgb("8A1626"); g[0, :] = [*rgb(red), 150]
        at = sw.alloc(a, g)
        for i, (y, sd, r) in enumerate(((101, 1, 2.7), (121, -1, 3.3), (143, 1, 2.3), (163, 1, 3.6), (181, -1, 2.6))):
            x = (hr(y) + 7 if sd > 0 else hl(y) - 7) + sd * 4 * h(i, 3); z = (h(i, 9) - .5) * 7; t = np.array((x + sd * r, y + r * 2.6, z)); b = np.array((x - sd * r * .4, y - r * 1.7, z))
            E = [np.array((x + r * u, y, z + r * v)) for u, v in ((1, 0), (0, 1), (-1, 0), (0, -1))]
            for j in range(4):
                u0 = at[0] + (4 if (j in (1, 2)) == (sd > 0) else 0); uv = [(u0 + .1, at[1] + .4), (u0 + 3.9, at[1] + .4), (u0 + 3.9, at[1] + 7.9), (u0 + .1, at[1] + 7.9)]       # two dark and two lighter facets, a red waist
                o = (E[j] + E[(j + 1) % 4]) / 2 - (x, y, z)
                for ap in (t, b):
                    for ly, e in ((0, 1), (2, 1.04)):
                        cc = np.array((x, y, z)); q = [cc + (p - cc) * e for p in (E[j], E[(j + 1) % 4], ap, ap)]
                        sw.quad("shard" + ("_light" if ly else ""), q, uv, o + (0, (1 if ap is t else -1) * .3, 0), ly)
        ember = bk.sprite(["..c", ".cW", "cWW", "cWc", ".c."], {"c": "6E0812", "W": "CC2620"})        # a lick of flame
        for y, x, z, k, a in ((92, -21, 3, 1.0, -8), (133, 25, -3, 1.5, 12), (150, -26, 4, 1.2, -15), (190, 13, 2, .8, 0)): sw.cross(ember, x, y, z, k, a)
    return dict(id="demon_destroyer_sword", blocks=2.98, hand=24, seed=3, xl=xl, xr=xr, hull_l=xl, hull_r=xr, hug=True, mid=mid, gap=gap, t=lin([(54, 2.9), (180, 2.5), (196, 1.5), (200, .1)]), bevel=4.0, fuller=1.2, ys=ys,
                paint=paint, lit=lambda k, a, b: k in (1, 2, 3, 4, 5) and a >= 62, core="void", hot="FFD0C0", glow=red, aura="5A000C", aura_core="98000F", aura_max=88, hilt=hilt, air=air,
                flame=lambda c: 3.6 + 2.4 * math.sin(c * .31) + 2.2 * math.sin(c * .77 + 1) * (c % 3 > 0), fins=(8.5, 6.0), pulse="0.09 0.5 1.0")


# ================================================================ Blender: mesh, save, export
def export(sw):
    S = sw.S; idn = S["id"]; q0 = len(sw.q)

    assert q0 <= BUDGET, "%s: %d quads, over the budget" % (idn, q0)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    rows = 128 if sw.y + sw.row <= 128 else AT                                    # half a skin when it fits
    path = {}
    for nm, arr in (("", sw.skin), ("_glow", sw.glow)):
        path[nm] = os.path.join(OUT, idn + nm + ".png"); Image.fromarray(np.clip(arr[:rows], 0, 255).round().astype(np.uint8), "RGBA").save(path[nm], optimize=True)
    mats = {}
    for ly, nm in ((0, ""), (1, None), (2, "_glow")):
        m = mats[ly] = bpy.data.materials.new(("skin", "void", "glow")[ly]); m.use_nodes = True; nt = m.node_tree; b = nt.nodes["Principled BSDF"]
        if nm is None: b.inputs["Base Color"].default_value = (.12, 0, .02, 1); continue
        im = nt.nodes.new("ShaderNodeTexImage"); im.image = bpy.data.images.load(path[nm]); im.image.pack(); im.interpolation = "Closest"
        nt.links.new(im.outputs["Color"], b.inputs["Emission Color" if ly else "Base Color"]); nt.links.new(im.outputs["Alpha"], b.inputs["Alpha"])
        if ly: b.inputs["Emission Strength"].default_value = 1.0; b.inputs["Base Color"].default_value = (0, 0, 0, 1)
    groups = {}
    for part, ly, strip, p, uv in sw.q: groups.setdefault((part, ly), []).append((strip, p, uv))
    lines, info = [], []
    for (part, ly), qs in groups.items():
        Vv, F, U, ix = [], [], [], {}
        for strip, p, uv in qs:
            f = []
            for v, t in zip(p, uv):
                key = (strip, *np.round(v, 4)) if strip else (len(Vv), )
                if not strip:                                                 # a triangle is a quad with a doubled corner
                    same = [i for i in f if np.allclose(Vv[i], v, atol=1e-5)]
                    if same: f.append(same[0]); U.append(t); continue
                if key not in ix: ix[key] = len(Vv); Vv.append(v)
                f.append(ix[key]); U.append(t)
            F.append(f)
        me = bpy.data.meshes.new(part); me.from_pydata([tuple(v) for v in Vv], [], [[*dict.fromkeys(f)] for f in F])
        ob = bpy.data.objects.new(part, me); bpy.context.collection.objects.link(ob); me.materials.append(mats[ly])
        me.polygons.foreach_set("use_smooth", [True] * len(me.polygons)); ul = me.uv_layers.new(name="UVMap"); li = 0; corner = []
        for fi, f in enumerate(F):
            seen = {}
            for j, vi in enumerate(f):
                if vi not in seen: ul.data[li].uv = (U[fi * 4 + j][0] / AT, 1 - U[fi * 4 + j][1] / rows); seen[vi] = li; li += 1
                corner.append(seen[vi])
        me.update(); assert li == len(me.loops); info.append((part, len(lines), len(F)))
        for fi in range(len(F)):                                                  # the export reads the Blender mesh
            o = ["qn", str(ly)]
            for l_ in corner[fi * 4:fi * 4 + 4]:
                co, uvv, n = me.vertices[me.loops[l_].vertex_index].co, ul.data[l_].uv, me.corner_normals[l_].vector
                assert -1e-6 <= uvv.x <= 1 and -1e-6 <= uvv.y <= 1 + 1e-6 and abs(n.length - 1) < 1e-3, (part, fi, uvv, n)
                o.append("%.3f %.3f %.3f %.3f %.3f %.4f %.4f %.4f" % (*co, uvv.x * 128, (1 - uvv.y) * 128, *n))
            lines.append(" ".join(o))
    bpy.context.preferences.filepaths.save_version = 0
    bpy.ops.wm.save_as_mainfile(filepath=os.path.join(OUT, idn + ".blend"), compress=True)
    ds = json.load(open(os.path.join(MOD, "models/item", idn + ".json")))["display"]["thirdperson_righthand"]["scale"][0]
    sc = S["blocks"] / (L * ds); o_ = .5 - L * sc / 2 * math.cos(math.pi / 4)                # the sword's middle on the item's middle
    head = ["# PREVIEW, not in the mod: docs/owner/art/follower_rework/weapons/greatswords/tools/build_greatswords.py (scripted bpy %s)" % bpy.app.version_string,
            "place %.5f %.5f 45.000 %.6f 0.000" % (o_, o_, sc), "grip %.3f" % (S.get("hand", 33) / L), "orient manual", "gripxyz 0.000 %.3f 0.000" % S.get("hand", 33), "glow FFFFFF " + S["pulse"]] + ["# part %s %d %d" % i for i in info]
    open(os.path.join(OUT, idn + ".txt"), "w").write("\n".join(head + lines) + "\n")
    print(idn, "quads", q0, {k: sum(q[1] == k for q in sw.q) for k in (0, 1, 2)}, "skin", AT, "x", rows, "rows used", sw.y + sw.row)


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    A = {"severing_greatsword": severing, "thundercleave": thunder, "demon_destroyer_sword": destroyer}
    for k in sys.argv[1:] or A: export(Great(A[k]()).build())
