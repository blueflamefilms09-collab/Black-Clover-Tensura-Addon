"""Blocky Djinn armour: cube-built pieces with 1-texel-per-pixel painted faces, written in the game's own piece format (djinn/<set>/<piece>.txt, `qn`) plus skin and glow PNG.

python tools/relics/djinn_blocky.py <djinn> <out dir>. A script-made model (rules 14/15: the fallback, not hand-modelled in Blender or Blockbench). Model space: pixels, y down, -z the front."""
import importlib
import math
import os
import sys

from PIL import Image

SIZE = 384 if sys.argv[1].endswith("2") else 256                              # the second looks carry more faces
PAL = {"navy": ("0b1230", "13204a", "1d3268", "294a8c", "3d66b4"), "iron": ("080a14", "10142a", "191f3a", "252d50", "38426c"), "gold": ("5a3a10", "8f621c", "c4922e", "e8c052", "fdeaa0"),
       "cloth": ("10256a", "18388e", "2350b6", "3370d8", "5a96f0"), "bolt": ("4f9cff", "8cc6ff", "c8e8ff", "ffffff", "ffffff"), "white": ("8fa4c8", "b4c6e2", "d4e2f4", "f0f6ff", "ffffff"),
       "sea": ("0a2c48", "0f4468", "17648f", "2b8cbc", "6cc4e6"), "silk": ("0c4a80", "1566a6", "2486cc", "4aa8e6", "9adcff"), "pearl": ("98a2b4", "c0c8d6", "e0e6ee", "f6f9fc", "ffffff"),
       "coral": ("b0584e", "d07a68", "eca48c", "f8c8b0", "ffe6d8"), "aqua": ("30c4ff", "7ae2ff", "c0f4ff", "ffffff", "ffffff"),
       "char": ("1c0e0c", "2e1814", "46241c", "643629", "8a5040"), "red": ("5a120a", "8a1e0e", "b8341a", "dc5a2c", "f49450"), "linen": ("a08e78", "c8b8a2", "e8ddcc", "f8f2e8", "ffffff"), "ram": ("3a2c24", "5e4a3c", "866c56", "b0947a", "d8c4a6"), "fire": ("e8400c", "ff7a1e", "ffb43c", "ffe28a", "ffffff"),
       "jade": ("0c3632", "17544c", "26766a", "42a792", "7cd8bc"), "mist": ("7ab4a6", "a6d6c8", "cdeee2", "ecfcf6", "ffffff"), "gale": ("3cc890", "7ceab8", "c4ffe4", "ffffff", "ffffff"),
       "bark": ("2a1c10", "44301c", "644a2c", "876640", "b09060"), "leaf": ("123a14", "1f5a20", "2f7d30", "4fa848", "8cd676"), "petal": ("a83a6a", "d05c8e", "ee8ab4", "fcc0d8", "fff0f6"), "life": ("58d24c", "96f070", "dcffa8", "ffffff", "ffffff"),
       "wine": ("2e0810", "4c0f1a", "76202a", "a23038", "cc5654"), "hide": ("1c0a14", "301020", "481a2c", "642840", "8a4058"), "bone": ("8a7a66", "b8a68c", "dccdb0", "f2e8d2", "ffffff"), "boom": ("ff2c3c", "ff6a5e", "ffb89c", "ffffff", "ffffff")}
PAL.update({"scale": ("0c2c5c", "15508c", "1f7cc0", "3caae4", "96e2ff"), "deep": ("0a1a44", "10306c", "1a4a96", "2a6cc0", "54a0e8"), "belly": ("3a7ea8", "62aecc", "92d4e6", "c4f0f8", "f2ffff"), "hair": ("0a1540", "12235c", "1c357e", "2b4ea6", "4a78d2"), "claw": ("7c98b4", "b2cade", "dcecf6", "ffffff", "ffffff"), "crim": ("5a0c14", "8c1620", "b82630", "dc4a48", "f48a78")})
PAL.update({"fur": ("a9a0c4", "cbc3de", "e3ddf0", "f4f1fb", "ffffff"), "dusk": ("3a2a7c", "5a44aa", "7e66d4", "a48cf0", "cfc0ff"), "violet": ("1c1038", "2e1a5a", "452a84", "6240ae", "8a68d6"), "silver": ("6c7488", "98a2b6", "c4ccda", "e8edf4", "ffffff"), "fox": ("8a5cff", "b492ff", "e0d0ff", "ffffff", "ffffff"),
            "teal": ("06363e", "0c5058", "14737a", "26a0a2", "62d2cc"), "rose": ("a85a78", "cc829c", "eaa8bc", "fad0dc", "fff0f4"), "night": ("0c0e2a", "151a40", "20285c", "303c80", "4a5cac"), "sash": ("06060a", "101018", "1c1c28", "2c2c3c", "44445a"),
            "ice": ("2a6a9c", "4a9ace", "82cbec", "bfeafb", "ffffff"), "steel": ("14304e", "1e4a74", "2e6a9c", "4c90c4", "84c0e6"), "mane": ("9a7430", "c49c4c", "e6c878", "f8e6ae", "fffbe4"), "pelt": ("9cb0c8", "c4d2e2", "e4ecf4", "f8fbff", "ffffff"),
            "dread": ("08060e", "120e1c", "1e182e", "302844", "4a4066"), "bat": ("1e1038", "301a56", "46287a", "6440a4", "8c68cc"), "knell": ("a040ff", "c88aff", "ecd0ff", "ffffff", "ffffff"),
            "raven": ("070a12", "0e1522", "182436", "28384e", "42586e"), "rust": ("4a140a", "70220e", "9a3616", "c65426", "ea844a")})
PAL.update({"plum": ("1c0f22", "2e1a36", "44284c", "5e3c66", "84588a"), "ochre": ("6a4410", "96661c", "c08a2c", "dcae4c", "f4d488"), "snow": ("8fb0c8", "b8d2e4", "dcecf6", "f6fcff", "ffffff"), "chrome": ("1c3a44", "3a6470", "6e9ca6", "a8ced2", "e4fafa"),
            "mulb": ("2a0a24", "45123a", "641c50", "862e6c", "b0548e"), "lilac": ("5a4e6e", "7c6e92", "a294b6", "c6bad4", "e6def0"), "jet": ("0a0a0e", "15151c", "24242e", "3a3a48", "5c5c70"), "sky": ("14606e", "2488a0", "4cb4c8", "8cdce4", "d0f8fa"),
            "moss": ("0e3a26", "1a5c3a", "2c8454", "4cb07a", "8ce0ac"), "glass": ("2a5874", "4a86a6", "82bcd4", "c2e8f4", "ffffff"), "skull": ("8a8074", "b4aa9a", "d8d0c0", "f0eade", "ffffff"), "azure": ("141c4c", "1e2c74", "2f45a8", "5470d8", "90a8f4"),
            "ember": ("ff7a18", "ffa838", "ffd878", "fff6d8", "ffffff"), "sun": ("ffb828", "ffd858", "fff0a8", "ffffff", "ffffff"), "swamp": ("18c888", "58ecb4", "b8ffe0", "ffffff", "ffffff"), "abyss": ("3c5cff", "7c98ff", "c4d2ff", "ffffff", "ffffff"),
            "gore": ("a80010", "d41020", "f83038", "ff6c64", "ffd0c8"), "lure": ("b070ff", "d8acff", "f4e4ff", "ffffff", "ffffff"), "hollow": ("2a88b0", "4ab4d8", "8cdcf4", "e0f8ff", "ffffff")})
PAL.update({"wolf": ("2a0c0a", "4a1812", "72281a", "9c3c24", "c86038"), "straw": ("8a6a24", "b8923a", "dcb858", "f4dc88", "fff6cc"), "volt": ("8f5cff", "bca0ff", "e6dcff", "ffffff", "ffffff"), "royal": ("4a0a10", "701018", "9c1a22", "c43030", "e86450"), "ermine": ("a8a090", "d0c8b8", "eee8dc", "ffffff", "ffffff"),
            "dove": ("6a6c84", "8e90a8", "b4b6ca", "d6d8e6", "f4f6ff"), "hush": ("a8a8e8", "ccccff", "ececff", "ffffff", "ffffff"), "herb": ("2a3c0c", "446014", "66881e", "90b434", "c4dc6c"), "peacock": ("04304a", "075070", "0c789a", "1ca4bc", "64dcdc"), "star": ("4c8cff", "90bcff", "d0e4ff", "ffffff", "ffffff"),
            "steed": ("160e1a", "261a2e", "3a2a44", "54405f", "7c6488"), "blush": ("ff4a78", "ff86a4", "ffc4d2", "ffffff", "ffffff"), "alicorn": ("8c5aa8", "b07ccc", "d0a2e6", "e8c8f6", "faeaff"), "crab": ("7a3410", "a85018", "d07a28", "eaa648", "fcd888"), "sand": ("9c8c64", "c4b488", "e2d6ac", "f6eed0", "ffffff"),
            "inquis": ("0e0e2c", "181848", "26266a", "3c3c94", "6464c4"), "copper": ("4a2210", "743818", "a45626", "cc7c3c", "f0b070"), "frost": ("5a7088", "8498ae", "acc0d2", "d2e2ee", "ffffff"), "crow": ("06080c", "0e141c", "1a222e", "2a3646", "465a72"), "dirge": ("20103a", "341a5c", "4e2a84", "7044b0", "9c74d8")})
PAL.update({k: tuple(tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) if isinstance(c, str) else c for c in v) for k, v in PAL.items()})
STRIPED = {"pelt": "steel"}                                                       # a tiger's stripes: broken bars of the second colour
LOCKS = {"wolf", "straw", "hair", "mane", "rust", "raven", "snow", "mulb"}                                  # painted as long strands
SCALY = {"scale", "deep", "belly"}                                               # painted as rows of overlapping scales, 4 by 3 pixels each
GLOWS = {"volt", "hush", "star", "blush", "ember", "sun", "swamp", "abyss", "gore", "lure", "hollow", "fox", "knell", "bolt", "aqua", "fire", "gale", "life", "boom"}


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
                if mat in SCALY:                                                 # dark under the row above, lit on the round of the scale, a dark seam between two
                    a, b = (i + (2 if j // 3 % 2 else 0)) % 4, j % 3
                    k = shade + ((2, 3, 3, 2), (2, 4, 3, 1), (1, 2, 2, 0))[b][a] - (1 if (self.seed >> 16) % 9 == 0 else 0)
                if mat in LOCKS: k = 2 + shade + (1, 0, -1, 0, 1, -1)[(i * 5 + (self.seed >> 18) % 2) % 6]
                c = pal[max(0, min(4, k))]
                if mat in STRIPED and j % 4 == 1 and (i * 3 + j) % 11 < 6: c = PAL[STRIPED[mat]][2]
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
            nn = (e1[1] * e2[2] - e1[2] * e2[1], e1[2] * e2[0] - e1[0] * e2[2], e1[0] * e2[1] - e1[1] * e2[0])                  # outward, with the winding: the game lights by it
            ln = math.sqrt(sum(q * q for q in nn)) or 1
            self.pieces.setdefault(piece, []).append((2 if glow else 0, [(*p, tu * 128 / SIZE, tv * 128 / SIZE, *(q / ln for q in nn)) for p, (tu, tv) in zip(pts, uv)]))

    def bolt(self, piece, pts, z, w=0.8, mat="bolt"):
        """A zigzag of square bars through the (x, y) points."""
        for (xa, ya), (xb, yb) in zip(pts, pts[1:]):
            ln, ang = math.hypot(xb - xa, yb - ya), math.degrees(math.atan2(yb - ya, xb - xa))
            self.box(piece, (xa - w / 3, ya - w / 2, z - w / 2), (xa + ln + w / 3, ya + w / 2, z + w / 2), mat, (("z", ang),), (xa, ya, z))

    def spire(self, piece, at, h, w, ang, mats, axis="z", bend=9, n=4):
        """A tongue that narrows in n steps and bends as it goes: a flame, a thorn, a horn tip. ang 0 points up; mats run from the root to the tip."""
        x, y, z = at
        for k in range(n):
            ln, ww = h / n, w * (1 - k / n) ** .8 / 2
            a = ang + bend * k * (1 if k % 2 else -.4)
            self.box(piece, (x - ww, y - ln - .25, z - ww * .8), (x + ww, y + .25, z + ww * .8), mats[min(len(mats) - 1, k * len(mats) // n)], ((axis, a),), (x, y, z))
            r = math.radians(a)
            if axis == "z": x, y = x + math.sin(r) * ln, y - math.cos(r) * ln
            else: z, y = z - math.sin(r) * ln, y - math.cos(r) * ln

    def fan(self, piece, at, angs, lens, bone, skins, w=.8, r0=1.5, tip=None):
        """Bones from one joint with a thin stepped skin between them (a bat wing, a leaf). The angles turn from +y (down) towards +x."""
        x, y, z = at
        for i, (a, ln) in enumerate(zip(angs, lens)):
            for k in range(3): self.box(piece, (x - w * (1 - k * .25) / 2, y + ln * k / 3 - .2, z - w * (1 - k * .25) / 2), (x + w * (1 - k * .25) / 2, y + ln * (k + 1) / 3, z + w * (1 - k * .25) / 2), bone, (("z", -a),), at)
            if tip: self.box(piece, (x - .35, y + ln - .3, z - .35), (x + .35, y + ln + 1.5, z + .35), tip, (("z", -a),), at)
            if i + 1 == len(angs): break
            m, half, L = (a + angs[i + 1]) / 2, math.radians(abs(angs[i + 1] - a) / 2), min(ln, lens[i + 1]) * .9
            n = max(3, round(L / 2.6))
            for k in range(n):
                b0, b1 = r0 + (L - r0) * k / n, r0 + (L - r0) * (k + 1) / n
                ww = (b0 + b1) / 2 * math.tan(half) + .12
                self.box(piece, (x - ww, y + b0, z - .13), (x + ww, y + b1 + .05, z + .13), skins[min(len(skins) - 1, k * len(skins) // n)], (("z", -m),), at)

    def limb(self, piece, pts, ws, mats, flat=1.0, glow=None):
        """Boxes end to end through the points, one per stretch: a tail, a horn, a lock of hair, an antler. ws: how wide each is; flat: its depth as a share of that."""
        for i, (a, b) in enumerate(zip(pts, pts[1:])):
            d = [b[k] - a[k] for k in range(3)]; ln = math.sqrt(sum(q * q for q in d)) or 1; w = ws[min(i, len(ws) - 1)] / 2
            r = (("x", math.degrees(math.asin(-d[2] / ln))), ("z", math.degrees(math.atan2(d[0], -d[1]))))
            self.box(piece, (a[0] - w, a[1] - ln - w * .3, a[2] - w * flat), (a[0] + w, a[1] + w * .3, a[2] + w * flat), mats[min(i, len(mats) - 1)], r, a, glow=glow)

    def sheet(self, piece, a, u, v, w, h, fn, lift=.12, r=(), pivot=None):
        """A picture of w by h pixels, seen from both sides: corner a, edges u and v (three numbers each); fn(i, j) -> (palette, shade 0..4), or None for a hole."""
        at = self.place(w, h); lit = None
        for j in range(h):
            for i in range(w):
                c = fn(i, j)
                if c: (self.glow if c[0] in GLOWS else self.skin).putpixel((at[0] + i, at[1] + j), (*PAL[c[0]][max(0, min(4, c[1]))], 255)); lit = lit or c[0] in GLOWS
        n = [u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]]; ln = math.sqrt(sum(q * q for q in n)); n = [q / ln for q in n]
        for s in (1, -1):
            c = [[a[k] + n[k] * lift * s + u[k] * x + v[k] * y for k in range(3)] for x, y in (((0, 0), (1, 0), (1, 1), (0, 1)) if s > 0 else ((1, 0), (0, 0), (0, 1), (1, 1)))]
            tu = ((0, 0), (1, 0), (1, 1), (0, 1)) if s > 0 else ((1, 0), (0, 0), (0, 1), (1, 1))
            q = [(*(rot(p, pivot or a, r) if r else p), (at[0] + x * w) * 128 / SIZE, (at[1] + y * h) * 128 / SIZE, *(k * s for k in n)) for p, (x, y) in zip(c, tu)]
            for layer in ((0, 2) if lit else (0,)): self.pieces.setdefault(piece, []).append((layer, q))

    def hang(self, piece, outer=False):
        """What was built in the space of the body moves into that of a wing piece, as the game holds it at rest (DjinnArmorLayer.wings: lift 36, sweep 20, bend 62)."""
        def f(p, turn=False):
            o = (0, 0, 0) if turn else (1.8, 3, 2.6); q = rot([p[k] - o[k] for k in range(3)], (0, 0, 0), (("y", 20), ("z", 36)))
            return rot((q[0] - (0 if turn else 11), q[1], q[2]), (0, 0, 0), (("z", -62),)) if outer else q
        self.pieces[piece] = [(g, [(*f(v[:3]), v[3], v[4], *f(v[5:], True)) for v in q]) for g, q in self.pieces[piece]]

    def slim(self, piece, x=None, y=None, z=None, k=.45):
        """Pulls everything that stands out from the limb box towards it: k is how much of the thickness stays (the layers keep their order)."""
        def pull(v, lim): return v if lim is None else lim[0] + (v - lim[0]) * k if v < lim[0] else lim[1] + (v - lim[1]) * k if v > lim[1] else v
        self.pieces[piece] = [(g, [(pull(v[0], x), pull(v[1], y), pull(v[2], z), *v[3:]) for v in q]) for g, q in self.pieces[piece]]

    def mirror(self, src, dst):
        self.pieces[dst] = [(k, [(-x, y, z, u, v, -nx, ny, nz) for x, y, z, u, v, nx, ny, nz in (q[1], q[0], q[3], q[2])]) for k, q in self.pieces[src]]

    def write(self, name, out, tag="n"):
        d = os.path.join(out, "djinn", tag + "_" + name)
        os.makedirs(d, exist_ok=True)
        for piece, quads in self.pieces.items():
            with open(os.path.join(d, piece + ".txt"), "w", encoding="utf8", newline="\n") as f:
                f.write(f"# {name} {tag} {piece}: generated by tools/relics/djinn_blocky.py; model space; UV space 128\n")
                for k, q in quads: f.write(f"qn {k} " + " ".join(" ".join(f"{c:.3f}" for c in vert) for vert in q) + "\n")
        self.skin.save(os.path.join(out, name + f"_{tag}_armor.png"))
        self.glow.save(os.path.join(out, name + f"_{tag}_armor_glow.png"))
        n = sum(map(len, self.pieces.values()))
        print(name, n, "quads,", "skin rows used", self.y + self.row)
        assert n <= (3600 if tag == "b" else 2600), "over today's quad count for one Djinn"

    def weapon(self, name, out, blocks, grip):
        """The one piece "weapon" (y down, the tip up) as djinn_weapon_<name>.txt with its two skins: blocks long in the hand, held at height grip."""
        q = [(k, [(x, -y, -z, u, v, a, -b, -c) for x, y, z, u, v, a, b, c in f]) for k, f in self.pieces["weapon"]]
        ys = [v[1] for _, f in q for v in f]; lo, hi = min(ys), max(ys); k = blocks / ((hi - lo) * .85); at = .5 - (hi - lo) * k / math.sqrt(8)      # as tools/blender/djinn/weapon_kit.py fit()
        os.makedirs(out, exist_ok=True)
        with open(os.path.join(out, f"djinn_weapon_{name}.txt"), "w", encoding="utf8", newline="\n") as f:
            f.write(f"# djinn_weapon_{name}: generated by tools/relics/djinn_blocky.py\nplace {at:.5f} {at:.5f} 45.000 {k:.6f} {lo:.3f}\ngripxyz 0.000 {-grip:.3f} 0.000\norient manual\nglow FFFFFF 0.1 0.7 1.0\n")
            for g, c in q:
                for layer in ((0, 2) if g else (0,)): f.write(f"qn {layer} " + " ".join(" ".join(f"{n:.3f}" for n in v) for v in c) + "\n")
        body = self.skin.copy(); body.alpha_composite(self.glow)
        body.save(os.path.join(out, f"djinn_weapon_{name}.png")); self.glow.save(os.path.join(out, f"djinn_weapon_{name}_glow.png"))
        print(name, "weapon", len(q), "quads")


if __name__ == "__main__":
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    s = Set()
    m = importlib.import_module("djinn_blocky_" + sys.argv[1]); m.build(s)
    # <djinn>2: the second look of a Djinn (owner, 2026-12-28), written as its b_ set
    if hasattr(m, "SLEEVE"):                                                        # under the plates, so no shirt shows at the armpit
        for p, x in (("vambrace_l", -1), ("vambrace_r", -3)): s.box(p, (x - .08, -2.08, -2.08), (x + 4.08, 7, 2.08), m.SLEEVE)
        s.box("chest", (-.45, .5, -2.2), (.45, 11, -2.02), m.SLEEVE)                      # and none in the seam between the breast plates
    if hasattr(m, "weapon") and len(sys.argv) > 3: w = Set(); m.weapon(w); w.weapon(sys.argv[1].rstrip("2"), sys.argv[3], *m.HELD)
    s.write(sys.argv[1].rstrip("2"), sys.argv[2], "b" if sys.argv[1].endswith("2") else "n")
