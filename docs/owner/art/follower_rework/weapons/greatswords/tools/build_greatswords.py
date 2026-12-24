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
    """A pixel sprite from outlines (sprite pixels, y down), shaded like pixel art: lit upper-left rim, dark lower-right rim, body in two steps, an optional inlaid line."""
    k = 8; im = Image.new("L", (w * k, hh * k)); d = ImageDraw.Draw(im)
    for p in polys: d.polygon([(x * k, y * k) for x, y in p], fill=255)
    for p in holes: d.polygon([(x * k, y * k) for x, y in p], fill=0)
    m = np.asarray(im, float).reshape(hh, k, w, k).mean((1, 3)) > 127
    on = lambda x, y: 0 <= x < w and 0 <= y < hh and m[y, x]
    r = [rgb(c) for c in ramp]; a = np.zeros((hh, w, 4))
    for y in range(hh):
        for x in range(w):
            if not m[y, x]: continue
            if not on(x, y - 1): c = r[4]
            elif not on(x, y + 1): c = r[0]
            elif not on(x - 1, y): c = r[3]
            elif not on(x + 1, y): c = r[1]
            elif not on(x, y - 2) or not on(x - 1, y - 1): c = r[3]
            elif not on(x, y + 2): c = r[1]
            else: c = r[2] if h(x, y, 3) > .18 else r[1]
            a[y, x] = [*c, 255]
    if line:
        for x, y, c in line:
            if on(x, y): a[y, x, :3] = rgb(c)
    return a


class Great(bk.Sword):
    # ================================================================ the blade
    def section(self, y):
        """The front half of the cut at height y: seven strips between eight points (x, z). The two middle points are the lips of the slot (or meet in the fuller)."""
        S = self.S; a, b, s, g, t = S["xl"](y), S["xr"](y), S["mid"](y), S["gap"](y), S["t"](y)
        w = b - a; bv = min(S["bevel"], .3 * w); f = min(S["fuller"], .16 * w)
        s = min(max(s, a + bv + f + g / 2), b - bv - f - g / 2) if w > 1 else (a + b) / 2
        lip = t * (.8 if g > 0 else .55)
        return [(a, 0.), (a + bv, t), (max(a + bv, s - g / 2 - f), t), (s - g / 2, lip), (s + g / 2, lip), (min(b - bv, s + g / 2 + f), t), (b - bv, t), (b, 0.)]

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
                c = r[4] if y == 0 else r[0] if y == hh - 1 and hh > 2 else r[3] if y == 1 and hh > 4 else r[1] if h(x, y, hh) < .16 else r[2]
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
        a, g = np.zeros((Hf, n, 4)), np.zeros((Hf, n, 4)); col, core = rgb(S["aura"]), rgb(S["glow"])
        top = [S["flame"](c) for c in range(n)]
        for c in range(n):
            for r in range(Hf):
                t = top[max(0, c - r)]
                if r < t: k = 1 - r / t; g[r, c] = [*mix(col, core, k * 1.2 - .35), round((24 + 116 * k ** 1.6) * min(1, c / 9))]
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

    def cross(self, img, x, y, z, k, body=None):
        """A small light standing free: two crossed pixel cards."""
        key = id(img)
        if not hasattr(self, "_c"): self._c = {}
        if key not in self._c: self._c[key] = self.alloc(np.zeros_like(img), img)
        at = self._c[key]; hh, w = img.shape[:2]
        for ax in (np.array((1., 0, 0)), np.array((0, 0, 1.))):
            p = [np.array((x, y, z)) + ax * w / 2 * k * sx + np.array((0, hh / 2 * k * sy, 0)) for sx, sy in ((-1, 1), (1, 1), (1, -1), (-1, -1))]
            nn = np.cross(ax, (0, 1, 0))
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
GOLD, BRONZE = ("6B4312", "A8721F", "D9A53A", "F2CB62", "FFF0B0"), ("4A2C14", "7E5020", "B47B2E", "DDA548", "FFE2A0")


def severing():
    """A blade that has been cut in two and still holds: a long open slot with a rod of light in it, a single clipped point, eight small swords for Sword Rain."""
    R = [rgb(c) for c in ("56658C", "8595BA", "BCC8DE", "D6DFEE", "EEF3FB", "FFFFFF")]; blue = "56B8FF"
    xl = lin([(54, -12), (61, -15), (68, -13), (168, -13), (200, 7)]); xr = lin([(54, 12), (61, 15), (68, 13), (186, 13), (200, 7)])
    gap = lin([(74, 0), (80, 4.2), (158, 4.2), (166, 0)])
    glyph = {(0, 2), (1, 1), (1, 2), (1, 3), (2, 2), (3, 2), (4, 2), (5, 2), (6, 2)}                          # a sword: pommel, guard, blade
    def paint(c, x, y, k, X):
        col = R[steel(R, c, x, y, k, X, 1)]; g = None
        if k == 0 and x < X[0] + 1: g = [*rgb(blue), 90]
        if k in (2, 3, 4): g = [*rgb(blue), 110 if gap(y) > 0 else 40]; col = mix(col, rgb(blue), .28)
        for i in range(8):                                                                       # the eight blades engraved in the wide flat
            gy, gx = c - (24 + i * 11), int(math.floor(x + 7.5))
            if (gy, gx) in glyph: col = rgb("DDF4FF"); g = [*rgb(blue), 235]
            elif (gy - 1, gx - 1) in glyph and k == 1: col = R[1]
        return col, g
    def hilt(sw):
        n, m = 57, 27; f = lambda p: [(n - x, y) for x, y in p]
        wing = [(28.5, 15), (17, 12), (7, 6), (2, 0), (3, 9), (10, 17), (20, 21), (28.5, 22)]; low = [(28.5, 14), (21, 15), (17, 19), (21, 23), (28.5, 25)]
        sw.flat("guard", relief([wing, f(wing)], n, m, GOLD), 0, 51.5, 4.6)
        sw.flat("guard", relief([low, f(low)], n, m, GOLD), 0, 51.5, 6.4)
        lan = [(6, 28), (1, 24), (0, 14), (4, 10), (6, 0), (8, 0), (10, 10), (14, 14), (13, 24), (8, 28)]                     # langets: gold tongues that clamp the blade
        sw.flat("langet", relief([lan], 14, 28, GOLD), 0, 59, 7.8)
        sw.gem(0, 56, 9, 11, 3.9, 1.9, ("0E3A8C", "1C62C8", "3C96F2", "86CCFF", "DDF4FF"))
        sw.ring(45, 48.5, 10.5, 9, GOLD); sw.ring(6.5, 9, 10, 8.6, GOLD); sw.ring(0, 6.5, 6, 5, GOLD, w1=12, d1=9, c=1.4)
        sw.gem(0, 4.6, 5, 5, 3.7, 1.3, ("0E3A8C", "1C62C8", "3C96F2", "86CCFF", "DDF4FF"))
        sw.grip(8, 7, ("2B1A12", "4A2E1C"), ("5E3A20", "8A5A32", "C08A50"), 7, 3.0)
        s = lambda y: S["mid"](y)
        sw.tube("rod", [(s(y), y, 0) for y in (75.5, 82, 120, 156, 164.5)], [0, .8, .8, .8, 0], 0, 2.0)
    img = bk.sprite(["..W..", "..W..", ".cWc.", ".cWc.", ".cWc.", ".cWc.", "cWWWc", "..c..", "..c.."], {"c": "2F7FE0", "W": "CDEBFF"})
    def air(sw):                                                                                 # Sword Rain: eight small swords of light keep pace with the blade
        for i in range(8):
            y = 78 + i * 14.5; sd = -1 if i % 2 else 1
            sw.cross(img, (S["hull_r"](y) + 11 if sd > 0 else S["hull_l"](y) - 11) + 2 * h(i, 5), y, (h(i, 7) - .5) * 9, .85)
    S = dict(id="severing_greatsword", blocks=2.75, seed=1, xl=xl, xr=xr, hull_l=xl, hull_r=xr, mid=lin([(54, 0), (70, 4), (166, 4), (200, 7)]), gap=gap, t=lin([(54, 2.6), (166, 2.0), (190, 1.5), (200, .1)]),
             bevel=5.5, fuller=1.6, ys=[54, 61, 68, 74, 77, 80, 100, 120, 140, 158, 162, 166, 168, 178, 186, 193, 200], paint=paint, lit=lambda k, a, b: k in (0, 1, 2, 4) or k == 3 and a >= 66,
             core="rod", hot="E8F8FF", glow=blue, aura="2A6CFF", hilt=hilt, air=air, flame=lambda c: 4.6 + 1.6 * math.sin(c * .16) + 1.0 * math.sin(c * .41), pulse="0.10 0.5 1.0")
    return S


def thunder():
    """Storm-black steel split by a lightning-shaped crack with the bolt still in it; back-swept barbs, bolt quillons, and two stones for its two charges."""
    R = [rgb(c) for c in ("0C1722", "162838", "22394C", "35566C", "6FA3B8", "E8FFFF")]; cy = "7FF0FF"
    zig = [(94, 0), (104, 4.5), (108, -1), (122, -5.5), (127, 1), (142, 5.5), (147, -1), (160, -4.5), (165, 1), (178, 3)]
    mid = lin([(54, 0), *zig, (200, -1)]); gap = lin([(94, 0), (99, 3), (108, 3.6), (165, 3.2), (178, 0)])
    hl = lin([(54, -12), (70, -11), (150, -15), (172, -15.5), (200, -1)]); hr = lin([(54, 12), (70, 11), (150, 14), (176, 14), (200, -1)])
    barb = []
    for y in (84, 108, 132, 156): b = hr(y); barb += [(y, b - 1.5), (y + 13, hr(y + 13) + 4.5), (y + 14, hr(y + 14) - 1.5)]        # four barbs that point up the blade
    xr = lin([(54, 12), (70, 11), *barb, (176, 14), (200, -1)])
    ys = sorted({54., 62., 70., 78., *[p[0] for p in zig], 99., *[p[0] for p in barb], 172., 176., 188., 200.})
    veins = {}
    for i, (y0_, x_, d) in enumerate(((101, 4, 1), (112, -4, -1), (125, -4, -1), (134, 4, 1), (145, 5, 1), (155, -4, -1), (167, 0, 1))):       # thin forks running from the crack into the flats
        x, y = float(x_), y0_
        for j in range(9):
            veins[(int(y - Y0), math.floor(x))] = j; y += 1; x += d * (1 if (j + i) % 3 else 0)
    def paint(c, x, y, k, X):
        v = steel(R, c, x, y, k, X, 2); col = R[v]; g = None
        near = min(abs(x - X[3]), abs(x - X[4])) if 93 < y < 179 else 99
        if near < 6 and k in (1, 5): col = mix(col, rgb("2C86A8"), .2 * math.ceil(3 * (1 - near / 6)))
        if k in (2, 3, 4) and near < 9: col = rgb("9DEBFF") if near < 1 else rgb("3AA9CC"); g = [*rgb(cy), 200 if near < 1 else 90]
        elif (c, math.floor(x)) in veins and k in (1, 5): j = veins[(c, math.floor(x))]; col = rgb("B8F6FF" if j < 4 else "5CC9E4"); g = [*rgb(cy), 210 - 16 * j]
        elif x < X[0] + 1 or x > X[7] - 1: g = [*rgb(cy), 100]
        if y < 92 and k in (1, 5) and c % 4 == 1 and abs(abs(x) - 7) < .6: col = rgb("DDA548")                                  # bronze studs down the ricasso
        return col, g
    def hilt(sw):
        n, m = 61, 34; f = lambda p: [(n - x, y) for x, y in p]
        bolt = [(30.5, 14), (19, 15), (22, 7), (9, 9), (1, 0), (5, 17), (14, 15), (11, 24), (30.5, 24)]       # each quillon is a lightning bolt that turns up the blade
        sw.flat("guard", relief([bolt, f(bolt)], n, m, BRONZE), 0, 53, 4.6)
        hub = [(9, 0), (15, 4), (18, 11), (15, 18), (9, 22), (3, 18), (0, 11), (3, 4)]
        sw.flat("guard", relief([hub], 18, 22, BRONZE), 0, 51, 7.4)
        sw.gem(0, 51, 9, 11, 3.7, 1.9, ("0B4A66", "1484A8", "35C6E8", "9CF2FF", "F0FFFF"))
        for y in (70, 83):                                                                      # the two charges
            sw.flat("setting", relief([[(6, 0), (12, 6), (6, 12), (0, 6)]], 12, 12, BRONZE), 0, y, 6.4); sw.gem(0, y, 6.5, 6.5, 3.2, 1.6, ("0B4A66", "1484A8", "35C6E8", "9CF2FF", "F0FFFF"))
        sw.ring(43.5, 46, 10.5, 9, BRONZE); sw.ring(39.5, 41, 9.6, 8.6, BRONZE); sw.ring(7.5, 10, 10, 8.6, BRONZE); sw.ring(1.8, 7.5, 13, 10, BRONZE, rivet=3); sw.ring(0, 1.8, 9, 7, BRONZE, w1=12, d1=9)
        sw.gem(0, 4.7, 5, 5, 5, 1.0, ("0B4A66", "1484A8", "35C6E8", "9CF2FF", "F0FFFF"))
        sw.grip(8, 7, ("0D1420", "18243A"), ("1C2C4A", "2E4870", "5C86B8"), 7, 2.8)
        sw.tube("bolt", [(mid(y), y, 0) for y in [95.5, 99] + [p[0] for p in zig[1:-1]] + [176.5]], [0, .7] + [.95] * (len(zig) - 2) + [0], 0, 2.1)
    def air(sw):                                                                                 # arcs that leap off the steel and strike it again
        for i, (y, sd, z) in enumerate(((98, -1, 1), (118, 1, -1), (139, -1, -1), (160, 1, 1), (180, -1, 1))):
            f = hl if sd < 0 else hr; pts = []
            for j in range(6):
                u = j / 5; b = math.sin(math.pi * u) * 7.5 + (1.6 if j % 2 else -1.2) * (0 < j < 5)
                yy = min(199, y + 17 * u); pts.append((f(yy) - sd * 1.5 + sd * b, yy, z * math.sin(math.pi * u) * 4 + (h(i, j) - .5) * 1.5))
            sw.tube("arc", pts, [.1, .5, .6, .6, .45, 0], 0, 2.2)
        spark = bk.sprite([".c.", "cWc", ".c."], {"c": "39A9E0", "W": "E8FFFF"})
        for i in range(6): y = 90 + i * 18; sd = 1 if i % 2 else -1; sw.cross(spark, (hr(y) + 8 if sd > 0 else hl(y) - 8) + 3 * h(i, 1), y, (h(i, 2) - .5) * 10, .8)
    return dict(id="thundercleave", blocks=2.52, seed=2, xl=hl, xr=xr, hull_l=hl, hull_r=lambda y: hr(y) - 1.5 * (70 < y < 171), mid=mid, gap=gap, t=lin([(54, 2.6), (170, 2.1), (188, 1.5), (200, .1)]), bevel=4.5, fuller=1.5, ys=ys,
                paint=paint, lit=lambda k, a, b: k in (0, 1, 5, 6) and b > 90 or k in (2, 3, 4) and a >= 94, core="rod", hot="EFFFFF", glow=cy, aura="2F8CFF", hilt=hilt, air=air,
                flame=lambda c: 3.4 + 4.2 * (c % 16 < 4) + 1.2 * math.sin(c * .4), fins=(7.0, 5.5), pulse="0.20 0.45 1.0")


def destroyer():
    """A worn slab of black iron that widens to a broken point: bites out of the edge, holes that show the void, a red vein, a four-leaf guard, black shards of anti magic."""
    R = [rgb(c) for c in ("0B090E", "17131B", "241E2A", "352D3D", "5E5468", "A79FB2")]; red = "FF2A3C"
    hl = lin([(54, -10), (62, -11), (160, -15.5), (182, -16), (196, -4), (200, 5)]); hr = lin([(54, 10), (62, 11), (160, 14), (186, 14.5), (200, 5)])
    nl = [(92, 0), (95, 3.4), (98, 2.2), (101, 0), (139, 0), (142, 4.4), (147, 1.6), (150, 0), (170, 0), (173, 3), (175, 0)]; nr = [(112, 0), (114, 3), (117, 3.6), (120, 0), (160, 0), (163, 2.6), (166, 0)]
    dl, dr = lin([(54, 0), *nl, (200, 0)]), lin([(54, 0), *nr, (200, 0)])
    xl, xr = lambda y: hl(y) + dl(y), lambda y: hr(y) - dr(y)
    holes = [(100, 0), (102, 3.4), (106, 5.2), (109, 3.0), (112, 0), (150, 0), (152, 4.2), (156, 9.5), (160, 7.5), (164, 10.5), (168, 5), (171, 0)]
    gap, mid = lin([(54, 0), *holes, (200, 0)]), lin([(54, 0), (98, 0), (106, -1.5), (114, 0), (148, 0), (158, 1.5), (172, 0), (190, 0), (200, 5)])
    ys = sorted({54., 62., 76., 88., 128., 182., 186., 191., 196., 200., *[float(p[0]) for p in nl + nr + holes]})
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
            elif y > 66: a = abs(x - (X[3] + X[4]) / 2) < 1.0; col = rgb("E0283A" if a else "5A0F1C"); g = [*rgb(red), 215 if a else 70]
        elif k in (1, 5) and y > 66:
            d = min(abs(x - X[2]), abs(x - X[5]))
            if hole and d < 2.5 or h(c // 3, int(x), 21) < .5 * max(0, 1 - d / 3.5): col = mix(col, rgb("7A1424"), .7); g = [*rgb(red), 60]            # the vein bleeds into the iron
        return col, g
    def hilt(sw):
        n = 41; c0 = n / 2; polys = []; holes_ = []
        for q in range(4):
            a = math.pi / 4 + q * math.pi / 2; ca, sa = math.cos(a), math.sin(a)
            loc = [(2, 0), (6, 5.4), (11, 8.8), (16, 8.4), (18.6, 4.6), (16.2, 0), (18.6, -4.6), (16, -8.4), (11, -8.8), (6, -5.4)]                                 # a heart-shaped leaf
            polys.append([(c0 + ca * u - sa * v, c0 + sa * u + ca * v) for u, v in loc])
            holes_.append([(c0 + ca * u - sa * v, c0 + sa * u + ca * v) for u, v in ((8, 0), (11, 2.4), (13.6, 0), (11, -2.4))])
        IRON = ("0D0A10", "1C1721", "30283A", "4C4259", "8E839C")
        img = relief(polys, n, n, IRON, holes_); g = np.zeros_like(img)
        on = img[..., 3] > 0
        for y in range(1, n - 1):                                                                # a red light round the cut in each leaf
            for x in range(1, n - 1):
                if on[y, x] and any(math.hypot(x + .5 - c0 - 11 * math.cos(math.pi / 4 + q * math.pi / 2), y + .5 - c0 - 11 * math.sin(math.pi / 4 + q * math.pi / 2)) < 3.6 for q in range(4)):
                    img[y, x, :3] = rgb("8A1626"); g[y, x] = [*rgb(red), 120]
        sw.flat("clover", img, 0, 53, 4.8, g)
        sw.flat("hub", relief([[(8, 0), (14, 2), (16, 8), (14, 14), (8, 16), (2, 14), (0, 8), (2, 2)]], 16, 16, IRON), 0, 53, 7.6)
        sw.gem(0, 53, 8, 8, 3.8, 1.8, ("3A0610", "7E0E1E", "C81A2E", "FF4A54", "FFC0B8"))
        sw.ring(43, 45.5, 10, 9, IRON); sw.ring(7, 9.5, 10, 9, IRON); sw.ring(2.5, 7, 12.5, 10.5, IRON, rivet=4); sw.ring(0, 2.5, 5, 4, IRON, w1=11.5, d1=9.5)
        sw.gem(0, 4.8, 4, 4, 5.2, .9, ("3A0610", "7E0E1E", "C81A2E", "FF4A54", "FFC0B8"))
        sw.grip(8, 7, ("1A1418", "2A2026"), ("8B8078", "B9AEA2", "E4DACB"), 8, 3.2)                              # an old bandage
    def air(sw):                                                                                 # black shards torn from the bites, each with a red heart line
        a = np.zeros((4, 4, 4)); a[..., 3] = 255; g = np.zeros((4, 4, 4))
        for y in range(4):
            for x in range(4): a[y, x, :3] = rgb("1C141F" if x < 2 else "3A2C3E")
        a[:, 0, :3] = rgb("C81A2E"); g[:, 0] = [*rgb(red), 230]
        at = sw.alloc(a, g); uv = [(at[0] + .1, at[1] + .1), (at[0] + 3.9, at[1] + .1), (at[0] + 3.9, at[1] + 3.9), (at[0] + .1, at[1] + 3.9)]
        for i, (y, sd, r) in enumerate(((96, -1, 1.7), (108, -1, 1.1), (118, 1, 1.6), (131, 1, 1.0), (146, -1, 2.1), (155, -1, 1.2), (165, 1, 1.5), (176, -1, 1.7), (184, 1, 1.1))):
            x = (hr(y) + 4.5 if sd > 0 else hl(y) - 4.5) + sd * 4 * h(i, 3); z = (h(i, 9) - .5) * 7; t = np.array((x + sd * r, y + r * 2.6, z)); b = np.array((x - sd * r * .4, y - r * 1.7, z))
            E = [np.array((x + r * u, y, z + r * v)) for u, v in ((1, 0), (0, 1), (-1, 0), (0, -1))]
            for j in range(4):
                o = (E[j] + E[(j + 1) % 4]) / 2 - (x, y, z)
                for ap in (t, b):
                    for ly, e in ((0, 1), (2, 1.04)):
                        cc = np.array((x, y, z)); q = [cc + (p - cc) * e for p in (E[j], E[(j + 1) % 4], ap, ap)]
                        sw.quad("shard" + ("_light" if ly else ""), q, uv, o + (0, (1 if ap is t else -1) * .3, 0), ly)
        ember = bk.sprite(["c.", "Wc", "c."], {"c": "C01428", "W": "FF8A70"})
        for i in range(7): y = 76 + i * 17; sd = -1 if i % 2 else 1; sw.cross(ember, (hr(y) + 7 if sd > 0 else hl(y) - 7) + sd * 4 * h(i, 13), y, (h(i, 14) - .5) * 9, .8)
    return dict(id="demon_destroyer_sword", blocks=2.75, seed=3, xl=xl, xr=xr, hull_l=xl, hull_r=xr, hug=True, mid=mid, gap=gap, t=lin([(54, 2.9), (180, 2.5), (196, 1.5), (200, .1)]), bevel=4.6, fuller=1.7, ys=ys,
                paint=paint, lit=lambda k, a, b: k in (1, 2, 3, 4, 5) and a >= 62, core="void", hot="FFD0C0", glow=red, aura="B00A2A", hilt=hilt, air=air,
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
            "place %.5f %.5f 45.000 %.6f 0.000" % (o_, o_, sc), "grip %.3f" % (33 / L), "orient manual", "gripxyz 0.000 33.000 0.000", "glow FFFFFF " + S["pulse"]] + ["# part %s %d %d" % i for i in info]
    open(os.path.join(OUT, idn + ".txt"), "w").write("\n".join(head + lines) + "\n")
    print(idn, "quads", q0, {k: sum(q[1] == k for q in sw.q) for k in (0, 1, 2)}, "skin", AT, "x", rows, "rows used", sw.y + sw.row)


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    A = {"severing_greatsword": severing, "thundercleave": thunder, "demon_destroyer_sword": destroyer}
    for k in sys.argv[1:] or A: export(Great(A[k]()).build())
