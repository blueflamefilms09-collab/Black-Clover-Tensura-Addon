"""Wyrmspine, the greatsword of the Dragonbane Templar (PREVIEW, not in the mod). Made in Blender 5.3 as a Python module (bpy, no window): the script lays out the faces, Blender holds mesh, UVs and normals,
saves the .blend, and the game file is exported from that mesh. Skins are painted here pixel by pixel; nothing is sculpted by hand.
  <python with bpy, numpy, pillow> -B make_sword.py     -> dragonbane_templar_sword.{blend,txt,png}, _glow.png
Atlas, prism, plate, ring, grip, gem and export come from the approved greatswords (../../weapons/greatswords/tools). 200 units long, butt at y = 0, mesh -x = forward edge."""
import json, math, os, sys, tempfile
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, "../../weapons/greatswords/tools"))
import build_greatswords as bg
import numpy as np
from build_greatswords import rgb, mix, lin, relief
ID, HAND, Y0 = "dragonbane_templar_sword", 29.0, 54.0
BONE = ("5f4a38", "9a8062", "cdb896", "eadcc0", "fff8e6"); GOLD = ("6b4312", "a8721f", "d9a53a", "f2cb62", "fff0b0"); SCALE = ("0c2419", "17402b", "24603d", "3c8354", "7fb06a"); STEEL = ("4a5260", "7d8896", "aeb8c2", "d8dee2", "ffffff")
E = lin([(54, 8), (60, 12.6), (64, 13), (150, 11), (172, 11.5), (182, 9), (192, 4.4), (200, 0)])              # half width of the steel
C = lin([(54, 9.4), (150, 6.8), (170, 5.4), (184, .4)])                                            # half width of the scaled spine

class Spine(bg.Great):
    def core(self):
        """the dragon's back: overlapping collars of green scales, each one a real step over the next"""
        n, H = 132, 22; a, g = np.zeros((H, n, 4)), np.zeros((H, n, 4)); a[..., 3] = 255; r = [rgb(c) for c in SCALE]; q = 8
        for c in range(n):
            for y in range(H):
                u, v = y - 11 + .5, c * .72; p, m = (v + u) / q, (v - u) / q; lp, lm = p % 1, m % 1; i, j = math.floor(p), math.floor(m)
                k = 0 if min(lp, lm) < .17 else 4 if max(lp, lm) > .86 and lp + lm > 1.5 else 3 if lp + lm > 1.15 else 2 if lp + lm > .6 else 1
                a[y, c, :3] = r[k]
                if (i * 5 + j * 3) % 11 == 0 and k >= 3: a[y, c, :3] = rgb(GOLD[2 if k == 3 else 3]); g[y, c] = [*rgb("ffd070"), 60]      # the gilded scales of the card
        at = self.alloc(a, g); ys = list(np.linspace(Y0 + 2, 172, 13)) + [184.]
        uv = lambda x, y: (at[0] + min(n - .1, max(.1, y - Y0)), at[1] + min(H - .1, max(.1, x + 11)))
        def sec(y, f): w, t = C(y) * f, 1 + 2.7 * min(1, C(y) / 6) * f; return [(-w, 1.), (-w * .52, t), (w * .52, t), (w, 1.)]
        for i, (ya, yb) in enumerate(zip(ys, ys[1:])):
            A, B = sec(ya, .90), sec(yb, 1.09 if i < 12 else 1); nx = sec(yb, .90)
            for s in (1, -1):
                for k in range(3):
                    P = [(A[k][0], ya, s * A[k][1]), (A[k + 1][0], ya, s * A[k + 1][1]), (B[k + 1][0], yb, s * B[k + 1][1]), (B[k][0], yb, s * B[k][1])]; U = [uv(v[0], v[1]) for v in P]
                    self.quad("spine", P, U, (k - 1, 0, s), 0)
                    if k == 1: self.quad("spine_light", [(x, y, z + s * .06) for x, y, z in P], U, (0, 0, s), 2)
                    if i < 12:                                                                            # the lip of the collar
                        P = [(B[k][0], yb, s * B[k][1]), (B[k + 1][0], yb, s * B[k + 1][1]), (nx[k + 1][0], yb, s * nx[k + 1][1]), (nx[k][0], yb, s * nx[k][1])]; self.quad("lip", P, [self.dark] * 4, (0, 1, 0), 0)
    def steel(self):
        n, H = 146, 28; a = np.zeros((H, n, 4)); a[..., 3] = 255; r = [rgb(c) for c in STEEL]
        for c in range(n):
            y = Y0 + c + .5; e = E(y)
            for x in range(H):
                d = e - abs(x + .5 - H / 2); k = 4 if d < 1.2 else 3 if d < 2.4 else 1 if d < 3.2 else 2 if (c + x * 2) % 31 > 5 else 3
                if y > 178 and abs(x + .5 - H / 2) < 1: k = 4                                               # the ridge of the point
                a[x, c, :3] = r[k]
        at = self.alloc(a); uv = lambda x, y: (at[0] + min(n - .1, max(.1, y - Y0)), at[1] + min(H - .1, max(.1, x + H / 2))); ys = [54, 60, 64, 90, 120, 150, 172, 182, 187, 192, 196, 200]; t = lin([(54, 1.7), (172, 1.5), (184, 1.7), (200, .05)])
        for ya, yb in zip(ys, ys[1:]):
            for s in (1, -1):
                for o in (1, -1): self.quad("steel", [(o * E(ya), ya, 0), (0, ya, s * t(ya)), (0, yb, s * t(yb)), (o * E(yb), yb, 0)], [uv(*v) for v in ((o * E(ya), ya), (0, ya), (0, yb), (o * E(yb), yb))], (o * .1, 0, s), 0, "s%d%d" % (s, o))
    def loft(self, part, R, tex):
        """rings of 4 or 6 points; tex = (rows, along, 4): one row of pixels a side, along the piece"""
        at = self.alloc(tex); h, w = tex.shape[:2]; m = len(R[0]); k = h / m
        for i, (A, B) in enumerate(zip(R, R[1:])):
            u0, u1 = at[0] + w * i / (len(R) - 1) + .1, at[0] + w * (i + 1) / (len(R) - 1) - .1; mid = (sum(A) + sum(B)) / (2 * m)
            for j in range(m):
                p = [A[j], A[(j + 1) % m], B[(j + 1) % m], B[j]]; self.quad(part, p, [(u0, at[1] + j * k + .1), (u0, at[1] + (j + 1) * k - .1), (u1, at[1] + (j + 1) * k - .1), (u1, at[1] + j * k + .1)], sum(p) / 4 - mid)
    def fang(self, sd, y, base, reach, lean):
        """one tooth of the dragon, set into the steel: broad gilded root, bent towards the point of the sword"""
        x0 = E(y) - 3.2; R = []
        for t, w, th in ((0, 1, 2.5), (.22, .92, 2.4), (.6, .45, 1.5), (1, .02, .1)):
            c = np.array((sd * (x0 + (reach + 3.2) * t), y + lean * t ** 1.7, 0)); R.append([c + v for v in (np.array((0, base / 2 * w, 0)), np.array((0, 0, th)), np.array((0, -base / 2 * w, 0)), np.array((0, 0, -th)))])
        if not hasattr(self, "_f"):
            a = np.zeros((8, 15, 4)); a[..., 3] = 255; self._f = a
            for r in range(8):
                for c in range(15): k = (3, 2, 1, 2)[r // 2] + (r in (0, 7)) + (c > 10) - (c in (5, 9) and r % 2); a[r, c, :3] = rgb(GOLD[2 + (r // 2 in (0, 3))]) if c == 3 else rgb(GOLD[1]) if c < 3 else rgb(BONE[max(0, min(4, k))])
            self._fa = self.alloc(a)
        keep = self.alloc; self.alloc = lambda *_: self._fa; self.loft("fang", R, self._f); self.alloc = keep
    def horn(self, sd, pts, w, tex):
        P = [np.array((sd * x, y, z), float) for x, y, z in pts]; R = []
        for i, p in enumerate(P):
            d = P[min(i + 1, len(P) - 1)] - P[max(0, i - 1)]; d /= np.linalg.norm(d); u = np.array((-d[1], d[0], 0)) * sd; R.append([p + w[i] * v for v in (u, u * .4 + (0, 0, .8), -u * .5 + (0, 0, .8), -u, -u * .5 - (0, 0, .8), u * .4 - (0, 0, .8))])
        self.loft("horn", R, tex)
    def make(self):
        d = np.zeros((3, 3, 4)); d[...] = [*rgb("081a12"), 255]; at = self.alloc(d); self.dark = (at[0] + 1.5, at[1] + 1.5)
        self.steel(); self.core()
        for i in range(8):                                                                               # the saw: eight teeth a side, the two sides half a tooth apart, smaller towards the point
            for sd in (-1, 1): y = 71 + 13.2 * i + (sd > 0) * 5; f = 1 - .055 * i; self.fang(sd, y, 13.5 * f, 10.5 * f, 8.5 * f)
        def hornskin(n, gold=0):
            a = np.zeros((12, n, 4)); a[..., 3] = 255
            for r in range(12):
                for c in range(n): k = (4, 3, 2, 1, 2, 3)[r // 2] - (c % 5 == 0); a[r, c, :3] = rgb(GOLD[max(0, min(4, k))]) if c < gold or c > n - 6 else rgb(BONE[max(0, min(4, k))])
            return a
        big, small, cap = hornskin(38, 5), hornskin(20, 4), hornskin(24, 24)
        for sd in (-1, 1):
            self.horn(sd, [(4, 50, 0), (12, 47.5, 0), (21, 49, 0), (28.5, 55, 0), (32, 64, 0), (31, 72, 0)], [4.2, 4.0, 3.4, 2.7, 1.7, .1], big)               # the great horns of the guard, hooked towards the point
            self.horn(sd, [(14, 49, 0), (19, 55, 0), (20.5, 61, 0), (19, 68, 0)], [2.4, 2.2, 1.4, .1], small); self.horn(sd, [(19, 48, 0), (24, 44, 0), (30, 43, 0)], [2.2, 1.5, .1], small)
        shield = [(9, 0), (13, 3), (18, 2), (16, 9), (17, 15), (13, 20), (9, 30), (5, 20), (1, 15), (2, 9), (0, 2), (5, 3)]
        self.flat("guard", relief([shield], 18, 30, GOLD), 0, 53, 10.4); inner = [(5, 0), (10, 5), (9, 11), (5, 18), (1, 11), (0, 5)]; self.flat("guard", relief([inner], 10, 18, BONE), 0, 53.5, 11.6)
        self.gem(0, 55, 6.5, 9, 5.7, 1.5, ("7a2a06", "c25a0c", "f49a22", "ffd060", "fff6c8"))                          # the eye of the dragon
        s = np.zeros((1, 1, 4)); s[...] = [*rgb("2a0c04"), 255]
        for z in (1, -1): self.plate("pupil", np.repeat(np.repeat(s, 5, 0), 1, 1), .5, lambda p, z=z: np.array([p[0], 55 + p[1], z * 7.25 + p[2]]))
        self.ring(44, 47.5, 10.8, 9.4, GOLD, rivet=4); self.ring(8, 10.5, 10.2, 8.8, GOLD); self.grip(8, 7, ("1c120e", "33221a"), ("3b2418", "5e3b26", "8a5c3a"), 8, 3.0)
        self.ring(3, 8, 12, 10, GOLD, rivet=3); self.ring(0, 3, 6, 5, GOLD, w1=11, d1=9)
        for sd in (-1, 1): self.horn(sd, [(3.5, 5.5, 0), (8, 3, 0), (9, -.0, 0)], [2.2, 1.5, .1], cap)                       # two claws at the pommel
        self.glow[self.glow[..., 3] == 0] = 0; return self

if __name__ == "__main__":
    with tempfile.TemporaryDirectory(dir=os.environ.get("TMPDIR")) as tmp:                              # the exporter asks the item's display file for a scale; this preview has none yet
        os.makedirs(os.path.join(tmp, "models/item")); json.dump({"display": {"thirdperson_righthand": {"scale": [1.2] * 3}}}, open(os.path.join(tmp, "models/item", ID + ".json"), "w"))
        bg.OUT, bg.MOD, bg.BUDGET = HERE, tmp, 1500; sw = Spine(dict(id=ID, blocks=2.6, seed=1, hand=HAND, pulse="0.08 0.35 0.8")).make(); sw.row = max(sw.row, 129 - sw.y); bg.export(sw)          # a square skin: the preview and the baker read u and v at one scale
    f = os.path.join(HERE, ID + ".txt"); s = open(f).read().replace("weapons/greatswords/tools/build_greatswords.py", "dragonbane_templar/weapon/make_sword.py"); open(f, "w").write(s)
