"""Blocky Djinn armour: cube-built pieces with 1-texel-per-pixel painted faces, written in the game's own piece format (djinn/<set>/<piece>.txt, `qn`) plus skin and glow PNG.

python tools/relics/djinn_blocky.py <djinn> <out dir>. A script-made model (rules 14/15: the fallback, not hand-modelled in Blender or Blockbench). Model space: pixels, y down, -z the front."""
import importlib
import math
import os
import sys

from PIL import Image

SIZE = 256
PAL = {"navy": ("0b1230", "13204a", "1d3268", "294a8c", "3d66b4"), "iron": ("080a14", "10142a", "191f3a", "252d50", "38426c"), "gold": ("5a3a10", "8f621c", "c4922e", "e8c052", "fdeaa0"),
       "cloth": ("10256a", "18388e", "2350b6", "3370d8", "5a96f0"), "bolt": ("4f9cff", "8cc6ff", "c8e8ff", "ffffff", "ffffff"), "white": ("8fa4c8", "b4c6e2", "d4e2f4", "f0f6ff", "ffffff"),
       "sea": ("0a2c48", "0f4468", "17648f", "2b8cbc", "6cc4e6"), "silk": ("0c4a80", "1566a6", "2486cc", "4aa8e6", "9adcff"), "pearl": ("98a2b4", "c0c8d6", "e0e6ee", "f6f9fc", "ffffff"),
       "coral": ("b0584e", "d07a68", "eca48c", "f8c8b0", "ffe6d8"), "aqua": ("30c4ff", "7ae2ff", "c0f4ff", "ffffff", "ffffff")}
GLOWS = {"bolt", "aqua"}
PAL = {k: [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in v] for k, v in PAL.items()}


def rot(p, pivot, r):
    x, y, z = (p[i] - pivot[i] for i in range(3))
    for axis, deg in r:
        c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
        if axis == "x": y, z = y * c - z * s, y * s + z * c
        elif axis == "y": x, z = x * c + z * s, -x * s + z * c
        else: x, y = x * c - y * s, x * s + y * c
    return x + pivot[0], y + pivot[1], z + pivot[2]


class Set:
    def __init__(self):
        self.skin, self.glow = (Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0)) for _ in range(2))
        self.pieces, self.x, self.y, self.row, self.seed = {}, 1, 1, 0, 7

    def place(self, w, h):
        if self.x + w + 1 > SIZE: self.x, self.y, self.row = 1, self.y + self.row + 1, 0
        if self.y + h + 1 > SIZE: raise SystemExit("the skin is full")
        at = self.x, self.y
        self.x += w + 1
        self.row = max(self.row, h)
        return at

    def face(self, w, h, mat, trim, decal, glow, shade):
        u, v = self.place(w, h)
        img, pal = (self.glow if glow else self.skin), PAL[mat]
        for j in range(h):
            for i in range(w):
                self.seed = (self.seed * 1103515245 + 12345) & 0x7FFFFFFF
                k = 2 + shade + (1 if j == 0 or i == 0 else 0) - (1 if j == h - 1 or i == w - 1 else 0) + (-1 if (self.seed >> 16) % 7 == 0 else 0)
                c = pal[max(0, min(4, k))]
                if trim and w > 2 and h > 2 and j == h - 1: c = PAL[trim][max(0, min(4, k + 1))]
                img.putpixel((u + i, v + j), (*c, 255))
        if decal:
            ox, oy = (w - len(decal[0])) // 2, (h - len(decal)) // 2
            for j, line in enumerate(decal):
                for i, ch in enumerate(line):
                    if ch != "." and 0 <= ox + i < w and 0 <= oy + j < h: img.putpixel((u + ox + i, v + oy + j), (*{"g": PAL["gold"][3], "G": PAL["gold"][4], "d": PAL["gold"][1], "k": PAL["iron"][0], "b": PAL["cloth"][4], "w": PAL["white"][4]}[ch], 255))
        return u, v

    def box(self, piece, a, b, mat, r=(), pivot=None, trim=None, front=None, glow=None, back=None):
        glow = mat in GLOWS if glow is None else glow
        (x0, y0, z0), (x1, y1, z1) = a, b
        pivot = pivot or tuple((a[i] + b[i]) / 2 for i in range(3))
        n = lambda d: max(1, round(abs(d)))
        w, h, d = n(x1 - x0), n(y1 - y0), n(z1 - z0)
        for corners, fw, fh, dec, sh in (
                (((x1, y0, z0), (x0, y0, z0), (x0, y1, z0), (x1, y1, z0)), w, h, front, 0), (((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)), w, h, back, 0),
                (((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0)), d, h, None, 0), (((x1, y0, z1), (x1, y0, z0), (x1, y1, z0), (x1, y1, z1)), d, h, None, 0),
                (((x1, y0, z1), (x0, y0, z1), (x0, y0, z0), (x1, y0, z0)), w, d, None, 1), (((x1, y1, z0), (x0, y1, z0), (x0, y1, z1), (x1, y1, z1)), w, d, None, -1)):
            u, v = self.face(fw, fh, mat, trim, dec, glow, sh)
            pts = [rot(c, pivot, r) for c in corners]
            uv = ((u, v), (u + fw, v), (u + fw, v + fh), (u, v + fh))
            e1, e2 = ([pts[k][i] - pts[0][i] for i in range(3)] for k in (1, 3))
            nn = (e1[2] * e2[1] - e1[1] * e2[2], e1[0] * e2[2] - e1[2] * e2[0], e1[1] * e2[0] - e1[0] * e2[1])
            ln = math.sqrt(sum(q * q for q in nn)) or 1
            self.pieces.setdefault(piece, []).append((2 if glow else 0, [(*p, tu * 128 / SIZE, tv * 128 / SIZE, *(q / ln for q in nn)) for p, (tu, tv) in zip(pts, uv)]))

    def bolt(self, piece, pts, z, w=0.8, mat="bolt"):
        """A zigzag of square bars through the (x, y) points."""
        for (xa, ya), (xb, yb) in zip(pts, pts[1:]):
            ln, ang = math.hypot(xb - xa, yb - ya), math.degrees(math.atan2(yb - ya, xb - xa))
            self.box(piece, (xa - w / 3, ya - w / 2, z - w / 2), (xa + ln + w / 3, ya + w / 2, z + w / 2), mat, (("z", ang),), (xa, ya, z))

    def slim(self, piece, x=None, y=None, z=None, k=.45):
        """Pulls everything that stands out from the limb box towards it: k is how much of the thickness stays (the layers keep their order)."""
        def pull(v, lim): return v if lim is None else lim[0] + (v - lim[0]) * k if v < lim[0] else lim[1] + (v - lim[1]) * k if v > lim[1] else v
        self.pieces[piece] = [(g, [(pull(v[0], x), pull(v[1], y), pull(v[2], z), *v[3:]) for v in q]) for g, q in self.pieces[piece]]

    def mirror(self, src, dst):
        self.pieces[dst] = [(k, [(-x, y, z, u, v, -nx, ny, nz) for x, y, z, u, v, nx, ny, nz in (q[1], q[0], q[3], q[2])]) for k, q in self.pieces[src]]

    def write(self, name, out):
        d = os.path.join(out, "djinn", "n_" + name)
        os.makedirs(d, exist_ok=True)
        for piece, quads in self.pieces.items():
            with open(os.path.join(d, piece + ".txt"), "w", encoding="utf8", newline="\n") as f:
                f.write(f"# {name} n {piece}: generated by tools/relics/djinn_blocky.py; model space; UV space 128\n")
                for k, q in quads: f.write(f"qn {k} " + " ".join(" ".join(f"{c:.3f}" for c in vert) for vert in q) + "\n")
        self.skin.save(os.path.join(out, name + "_n_armor.png"))
        self.glow.save(os.path.join(out, name + "_n_armor_glow.png"))
        n = sum(map(len, self.pieces.values()))
        print(name, n, "quads,", "skin rows used", self.y + self.row)
        assert n <= 2600, "over today's quad count for one Djinn"


if __name__ == "__main__":
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    s = Set()
    importlib.import_module("djinn_blocky_" + sys.argv[1]).build(s)
    s.write(sys.argv[1], sys.argv[2])
