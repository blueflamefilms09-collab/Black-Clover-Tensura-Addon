"""Winterfang: skin 64x64 + body parts (ears, mane, braid on x_head; the tail alone on x_body, because the game sways that whole group) + armour. PREVIEW ONLY; writes ../model/. Needs pillow, numpy.
Script-made (npc_skin_guide/tools/skin_kit.py), NOT made in Blockbench or Blender. One texel = one model unit. No random noise: fur is drawn as strands with ragged ends.
v2: the wolf head of the card and a layered mane (mane_kit.py). The human face and the first wolf face stay in the older model files."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(HERE, *[".."] * 6, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head
from mane_kit import tuft, pair
from PIL import Image

FUR = ["#7688b4", "#a3b5d6", "#cbd8ec", "#e6eef9", "#ffffff"]
M = {"s": ["#a47864", "#c79c82", "#e2bd9f", "#f2d3b6", "#ffe4cb"], "h": FUR, "w": ["#5c6ea0", "#8a9dc6", "#b2c3e0", "#d3dff0", "#eef4fd"], "n": ["#1a2a5e", "#254585", "#3560a4", "#4c84bf", "#6aa6d6"],
     "b": ["#183a8c", "#2458b8", "#3a78d8", "#62a0ee", "#a4d0ff"], "l": ["#2e2024", "#46322e", "#604638", "#7f6048", "#a5835f"], "p": ["#a04c62", "#c86c80", "#e48c9c", "#ffb4ba", "#ffd6d6"], "m": ["#4a5878", "#76879f", "#a3b4ca", "#cfdbe8", "#f4f9ff"], "k": ["#29324c", "#3b4766", "#526184", "#7384a8", "#a9b8d4"], "c": ["#4b6796", "#5f7fb0", "#6f90c0", "#7da2d0", "#9dbde2"], "e": ["#1c78c8", "#3ab4f0", "#6ee0ff", "#b4f4ff", "#f2feff"]}

# ---- patterns: f(i, j, w, h, face) -> (material, level 0..4) or None
def strand(k, b, n, m, lift):
    """tone of one 1 px strand k at step b of n (root 0): two light tones side by side, then two blue-grey steps at the tip"""
    e = n - 1 - b - (k * 2) % 3 % 2; v = 1 if e <= 0 else 2 if e == 1 and n > 4 else (4, 3, 4, 3, 3)[k % 5] - (b == 0 and n > 4)
    return m, max(0, min(4, v + lift))
def lock(seed=0, cut=(0,), m="h", lift=0):
    """a hanging lock with a stepped point: cut[x] = how many pixels are missing at the bottom of column x. All four sides use the same cut, so nothing shows through."""
    def f(i, j, w, h, face):
        if face == "bottom" and cut[i % len(cut)]: return None
        if face in ("top", "bottom"): return m, max(0, 3 + lift - (face == "bottom") * 2)
        x = {"front": i, "back": w - 1 - i, "right": 0, "left": w - 1}[face]; c = cut[x % len(cut)]
        return None if j >= h - c else strand(x * 3 + seed + (i if face in ("right", "left") else 0), j, h - c, m, lift)
    return f
def roll(seed=0, m="h", lift=0, cut=False):
    """a closed band of fur: no holes in it. cut: a ragged last row, used only where a solid piece lies right behind that row"""
    def f(i, j, w, h, face):
        if face in ("top", "bottom"): return m, 3 + lift - (face == "bottom") * 2
        q = (i * 2 + seed) % 5
        if cut and j == h - 1 and q in (1, 4): return None
        return m, max(0, min(4, (4, 3, 4, 3, 2)[q] - (j >= h - 1 - (q in (0, 3))) * (h > 2) - (j == h - 1) + lift))
    return f
def back_fur(seed=0, lift=0):
    """fur that runs along z (the tail): strands on the four long sides, rows of tips on the face that looks back"""
    def f(i, j, w, h, face):
        if face in ("front", "back"): return "h", max(0, min(4, (3 if (i * 3 + j * 2 + seed) % 5 else 1) + (j % 3 == 0) - (j == h - 1) + lift))
        a, b, n = (i, j if face == "bottom" else h - 1 - j, h) if face in ("top", "bottom") else (j, i if face == "left" else w - 1 - i, w)
        return strand(a * 3 + seed, b, n, "h", lift + (face == "bottom"))
    return f
def fleck(f):
    """the shipped pelt's blue-grey flecks"""
    def g(i, j, w, h, face): q = f(i, j, w, h, face); return ("w", 1) if q and face != "bottom" and 0 < j < h - 1 and (i * 2 + j * 5) % 11 == 3 else q
    return g
def flat(m, seed=0, trim=None, lift=0):
    def f(i, j, w, h, face):
        if trim and j in trim[1] and face not in ("top", "bottom"): return trim[0], 3 if j == trim[1][0] else 2
        v = 2 + (w > 3 and i in (w // 2, (w - 1) // 2)) - (w > 3 and i in (0, w - 1)) + (j == 0) - (j == h - 1) - ((i * 3 + j // 3 + seed) % 7 == 0)
        return m, max(0, min(4, v + lift))
    return f
def grid(rows, base, key): return lambda i, j, w, h, face: None if rows[j][i] == "." else key[rows[j][i]] if rows[j][i] in key else base(i, j, w, h, face)
def cloth(seed, m="c", runes=(), cut=None, edge=()):
    """a hanging strip: folds run down, torn hem. edge = columns (front view) with the shipped pale border, which also follows the hem"""
    def f(i, j, w, h, face):
        x = {"front": i, "back": w - 1 - i, "right": 0, "left": w - 1}.get(face, i); c = cut[x] if cut else (0, 2, 1, 0, 1)[(i + seed) % 5]
        if face not in ("top", "bottom") and j >= h - c: return None
        if edge and (x in edge or j == h - 1 - c): return "w", 3 - (j % 3 == 2)
        if (x, j) in runes and face == "front": return "e", 2
        return m, max(0, min(4, (1, 2, 1, 2)[(x + seed) % 4] + (m != "c") - (j == 0) - (j > h - 4 and not edge)))
    return f
def shell(seed, m="n"):
    """cloth round the outside and the back of a thigh, one box for both; open to the front and the inside"""
    f = cloth(seed, m); return lambda side: {side: f, "back": f}
ICE = lambda i, j, w, h, face: ("e", (4, 3, 2, 1, 1)[min(4, (j * 5) // h)] if i == 0 else (2, 2, 1, 0, 0)[min(4, (j * 5) // h)])
KEY = {"m": ("m", 3), "M": ("m", 4), "d": ("m", 1), "e": ("e", 2), "E": ("e", 4), "x": ("l", 0), "l": ("l", 2), "r": ("e", 1), "k": ("k", 2), "K": ("k", 1), "g": ("k", 3)}

class Pieces(Armour):
    """skin_kit's Armour with a pixel painter; every 'e' pixel also goes on the glow mask"""
    def __init__(self): super().__init__(M, 128); self.glow = Image.new("RGBA", (128, 128)); self.n = 0
    def add(self, bone, o, size, art, inf=0, rot=None, pivot=None):
        w, h, d = size; W, H = 2 * (w + d), h + d; x, y, r = self.row
        if x + W > 128: x, y, r = 0, y + r, 0
        assert y + H <= 128, "sheet full"; self.row = [x + W, y, max(r, H)]; art = art if isinstance(art, dict) else {"*": art}
        for f, (a, b, fw, fh) in face_rects(x, y, size).items():
            fn = art.get(f, art.get("*"))
            for j in range(fh):
                for i in range(fw):
                    q = fn(i, j, fw, fh, f) if fn else None
                    if q is None: continue
                    v = q[1] if q[0] == "e" else max(0, min(4, q[1] + (f == "top") - (f == "bottom"))); c = (*self.mats[q[0]][v], 255); self.img.putpixel((a + i, b + j), c)
                    if q[0] == "e": self.glow.putpixel((a + i, b + j), c)
        c = {"origin": [round(v, 3) for v in o], "size": list(size), "uv": [x, y], "inflate": inf}
        if rot: c["rotation"], c["pivot"] = [round(v, 2) for v in rot], [round(v, 3) for v in pivot or [o[k] + size[k] / 2 for k in range(3)]]
        self.cubes[bone].append(c); self.n += 1
    def hang(self, bone, top, size, art, rot, inf=0):
        """a lock: the middle of its top face sits at `top` and it hangs down from there, turned by rot"""
        self.add(bone, (top[0] - size[0] / 2, top[1] - size[1], top[2] - size[2] / 2), size, art, inf, rot, top)
    def save(self, stem, kit=False): super().save(stem, kit); self.glow.save(stem + "_glow.png")

def skin(name, wolf):
    mats = dict(M, s=["#7688b4", "#9caed0", "#c2d0e6", "#dbe6f4", "#f4f9ff"]) if wolf else M
    s = Skin(mats); lash = "#343a58" if not wolf else "#2a3868"; paint_head(s, "folgen", "#2f7fcc", "#6cc6f2", lash, "#dfe8f4")
    clean = lambda x, y, v: s.px("head", "front", x, y, ("s", v))
    for x in range(8): s.px("head", "front", x, 2, None, True); s.px("head", "front", x, 3, None, True)                # nothing lies over the eyes
    for y in (2, 3, 4, 5, 6, 7):
        for x in range(8):
            if y in (2, 6, 7) or x in (0, 3, 4, 7): clean(x, y, (2 if x in (0, 7) else 3) - (y == 7) + (y == 5 and x in (3, 4)))      # calm skin: one tone, its edges and the chin a step darker
    for x in (0, 7): s.px("head", "front", x, 2, ("h", 1))
    s.px("head", "front", 6, 2, "#c98f78" if not wolf else "#a06a78"); s.px("head", "front", 6, 6, "#c98f78" if not wolf else "#a06a78")      # the card's scar runs over his left eye
    if not wolf:
        for x in (3, 4): s.px("head", "front", x, 7, "#b98570")        # a quiet mouth
        s.px("head", "front", 1, 6, "#8fd0e6")                         # rime mark on his right cheek
    else:
        for x in (1, 2, 5, 6): s.px("head", "front", x, 2, ("w", 0))   # the heavy wolf brow
        for x in (2, 5): s.px("head", "front", x, 4, "#4fb4f4"); s.px("head", "front", x, 5, "#1c58a8")
        for x in (1, 6): s.px("head", "front", x, 4, "#ffffff"); s.px("head", "front", x, 5, "#cfe6fa")
    # the wolf face: ice-grey mask that runs down to the ridge of the nose, black lids, white brow spots and cheeks, the card's scar over his left eye
    K = {"w": ("w", 1), "W": ("w", 2), "q": ("w", 0), "k": ("k", 0), "h": ("h", 3), "H": ("h", 4), "m": ("h", 2)}
    for f in ("right", "left", "back", "top"):
        for y in range(8):
            for x in range(8): s.px("head", f, x, y, ("w", (2, 1, 2, 3)[(x * 3 + y // 3) % 4])); s.px("head", f, x, y, None, True)
    for y, r in enumerate(("WwqqqqwW", "mWwqqwWm", "HHWqqWHH", "kkkqqkkk", "k..ww..k", "k..WW..k", "HHhWWhHH", "hHHhhHHh")):
        for x, c in enumerate(r):
            if c != ".": s.px("head", "front", x, y, K[c])
            s.px("head", "front", x, y, None, True)
    for x0, x1 in ((1, 2), (6, 5)): s.px("head", "front", x0, 4, "#f2feff"); s.px("head", "front", x1, 4, "#6ee0ff"); s.px("head", "front", x0, 5, ("k", 0)); s.px("head", "front", x1, 5, "#2458b8")
    for y in (2, 6): s.px("head", "front", 6, y, "#a06a78")
    s.px("head", "front", 5, 7, "#a06a78")
    for f in ("right", "left", "back"):
        for x in range(0, 8, 2): s.px("head", f, x, 7, ("h", 3), True); s.px("head", f, x, 6, ("h", 2), True); s.px("head", f, x + 1, 7, ("h", 4), True)
    g = Image.new("RGBA", (64, 64)); a, b, *_ = s.rect("head", "front", False)
    for x, y in ((1, 4), (2, 4), (2, 5), (5, 4), (6, 4), (5, 5)): g.putpixel((a + x, b + y), s.img.getpixel((a + x, b + y)))
    g.save(os.path.join(OUT, name + "_glow.png"))
    body = lambda f, b, sd: "|".join((sd * 4, f, sd * 4, b))
    s.strip("body", [body("ssssssss", "ssssssss", "s")] * 9 + [body("llllllll", "llllllll", "l")] + [body("nnnnnnnn", "nnnnnnnn", "n")] * 2, seed=3, folds=.12)
    s.cap("body", "top", ["ssssssss"] * 4); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    P = ["32222223", "33433433", "34433443", "13311331", "21133112", "33211233", "13311331", "33211233", "13311331"]                 # chest and six-pack, by hand
    for y, r in enumerate(P):
        for x, v in enumerate(r): s.px("body", "front", x, y, ("s", int(v)))
    for y in range(9):
        for x, v in enumerate("23311332" if y < 5 else "22311322"): s.px("body", "back", x, y, ("s", int(v) - (y == 4)))
    no = "....|........|....|........"
    s.strip("body", ["....|l......l|....|l......l", "....|ll....ll|....|ll....ll", "....|.ll..ll.|....|.ll..ll.", "....|..lmml..|....|..llll..", "....|...mm...|....|...ll...", "....|..l..l..|....|..l..l..", "....|.ll..ll.|....|.ll..ll.", "llll|ll....ll|llll|ll....ll", "l..l|l......l|l..l|l......l", no, no, no], over=True, seed=5, folds=0)     # crossed straps with a steel ring
    s.strip("arm_r", ["ssss|ssss|ssss|ssss"] * 6 + ["llll|llll|llll|llll"] * 4 + ["ssss|ssss|ssss|ssss"] * 2, seed=4, folds=.12); s.cap("arm_r", "top", ["ssss"] * 4); s.cap("arm_r", "bottom", ["llll"] * 4)
    for p in ("arm_r", "arm_l"):
        for x in (0, 2): s.px(p, "front", x, 11, ("w", 0)); s.px(p, "right" if p == "arm_r" else "left", x, 11, ("w", 0))             # claws
    for x, y, v in ((1, 2, 2), (2, 3, 1), (1, 4, 2), (0, 5, 1)): s.px("arm_r", "front", x, y, ("e", v))                           # the old skin's rime marks, right arm only
    for x, y, v in ((3, 2, 1), (2, 4, 2), (3, 5, 1), (1, 3, 1)): s.px("arm_r", "right", x, y, ("e", v))
    s.strip("arm_r", ["....|....|....|...."] * 5 + ["l..l|l..l|l..l|l..l"] + ["....|....|....|...."] * 6, over=True, seed=1)
    s.strip("leg_r", ["nnnn|nnnn|nnnn|nnnn"] * 6 + ["llll|llll|llll|llll"] * 4 + ["wwww|wwww|wwww|wwww"] * 2, seed=6); s.cap("leg_r", "top", ["nnnn"] * 4); s.cap("leg_r", "bottom", ["wwww"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 3 + ["l...|..ll|...l|ll.."] + ["....|....|....|...."] * 8, over=True, seed=2)
    for x, y, v in ((1, 3, 2), (2, 4, 1), (1, 5, 2)): s.px("leg_r", "front", x, y, ("e", v))       # the shipped skin's rime on the right leg
    s.save(os.path.join(OUT, name + ".png"))

def tail(a):
    """seven blocks on one even arc (the same turn between all neighbours, the same overlap), thick in the middle, a thin pale tip; two of the shipped tufts lie along its upper edge"""
    y, z, ang, step, L = 11.4, 2.2, -24., 13., 2.9
    for k, w in enumerate((4, 5, 6, 6, 5, 4, 3)):
        r = math.radians(ang); cy, cz = y + math.sin(r) * L / 2, z + math.cos(r) * L / 2; n = 4
        a.add("armorBody", (-w / 2, cy - w / 2, cz - n / 2), (w, w, n), back_fur(k * 2, (0, 0, 0, 0, 0, 0, 1)[k]), 0, (-ang, 0, 0), (0, cy, cz))
        if k in (2, 4): q = k - 3; a.add("armorBody", (q * (w / 2 - .3) - 1, cy + w / 2 - 1.3, cz - 1.5), (2, 2, 4), back_fur(k + 1), 0, (-ang - 9, 0, 0), (0, cy, cz))
        y, z, ang = y + math.sin(r) * L, z + math.cos(r) * L, ang + step

def parts(name, wolf):
    a = Pieces(); H = "armorHead"
    F = [("w", 0), ("w", 1), ("h", 2), ("h", 3), ("h", 4), ("h", 4), ("h", 4), ("b", 4), ("b", 3)]; WHITE = [("w", 1), ("h", 3), ("h", 4), ("h", 4), ("b", 4)]; f = roll(2, "w"); X = {"N": ("l", 0), "t": ("h", 4), "x": ("k", 0), "h": ("h", 3), "H": ("h", 4), "m": ("h", 2), "w": ("w", 1), "W": ("w", 2), "p": ("p", 2), "P": ("p", 1), "k": ("k", 1)}
    # 0-5 a long narrow muzzle, shut in a snarl: two long fangs before a dark mouth
    a.add(H, (-2, 24.6, -8.6), (4, 2, 5), {"*": lambda i, j, w, h, f: ("h", 2 + (i + j) % 2), "front": grid(["WhhW", "HmmH"], None, X), "right": grid(["wWhhh", "HxxxH"], None, X), "left": grid(["hhhWw", "HxxxH"], None, X)})
    a.add(H, (-1, 26.0, -8.4), (2, 1, 6), {"*": lambda i, j, w, h, f: ("w", 1), "top": lambda i, j, w, h, f: ("w", 0 if j < 4 else 1)}, .06, (-12, 0, 0), (0, 26, -8.4)); a.add(H, (-1, 25.7, -9.4), (2, 1, 1), {"*": lambda i, j, w, h, f: ("k", 1 if f == "top" else 0)}, .1)
    fang = grid(["t.t", "t.t"], None, X); side = grid(["t", "t"], None, X); a.add(H, (-1.5, 22.75, -8.45), (3, 2, 1), {"front": fang, "back": fang, "right": side, "left": side}, .1)
    a.add(H, (-1.5, 22.3, -7.7), (3, 1, 4), {"*": lambda i, j, w, h, f: ("w", 0), "front": grid(["qWq"], None, {**X, "q": ("w", 1)}), "top": lambda *q: ("p", 0)}, .1, (6, 0, 0), (0, 23, -4)); a.add(H, (-1.5, 23.2, -6.9), (3, 2, 3), {"*": lambda *q: ("k", 0)}, -.05)
    for s in (-1, 1): a.add(H, (s * 2.4 - 2, 28.6, -5.1), (4, 1, 2), {"*": lambda i, j, w, h, f: ("w", 1), "front": lambda i, j, w, h, f: ("k", 1 + (i in (0, 3)))}, .1, (0, 0, s * -20))      # 6-7 brows
    for w, y, d, rows in ((4, 31.2, 2, ("WpPm", "mPpW")), (3, 33.1, 2, ("mpm", "mpm")), (2, 35.0, 1, ("Hh",)), (1, 35.8, 1, ("H",))):       # 8-15 ears: white, pink inside
        for s in (-1, 1): a.add(H, (s * 2.7 - w / 2, y, -1.6 - d / 2), (w, len(rows), d), {"*": roll(3), "front": grid(rows, None, X)}, .1 if w > 2 else 0, (5, s * 14, s * 15), (s * 2.7, 31.4, 0))
    C = dict(bend=(0, -.3, .1))                                                      # 16-23 cheek fur
    pair(a, H, (2.8, 27.4, -4.1), (1, -.5, .05), (.25, .2, -1), ((3, 4, 2), (3, 5, 1)), WHITE, 1, **C); pair(a, H, (2.3, 25.3, -4.2), (.45, -1, 0), (.25, .1, -1), ((3, 3, 2), (3, 3, 1)), [("w", 0), ("w", 1), ("w", 2), ("h", 3), ("h", 4)], 3, **C)
    # 24- the mane: long and smooth, parted at the crown, swept back over the neck, ice blue at every tip
    ring = a.n; C = dict(bend=(0, -.2, .15)); LIT = F[1:-1] + [("b", 4), ("e", 3)]                                   # the ring round the face ends in lit frost
    for k, (o, d) in enumerate((((3.0, 30.8, -2.2), (.9, 1.05, .5)), ((3.4, 29.2, -2.0), (1, .3, .45)), ((3.4, 27.8, -1.6), (1, -.12, .55)))): pair(a, H, o, d, (.2, .3, -1), ((4, 4, 2), (4, 7 - (k == 0), 1)), LIT, k, **C)
    C["bend"] = (0, -.35, 0)
    crown = a.n; tuft(a, H, (0, 31.7, -3.6), (0, .35, 1), (0, 1, -.3), ((3, 5, 2), (4, 5, 2), (4, 6, 1)), F, 0, **C); pair(a, H, (2.4, 31.2, -.2), (.4, .3, 1), (.3, 1, 0), ((4, 5, 2), (4, 7, 1)), F, 2, **C)
    side = a.n; pair(a, H, (3.4, 29.0, 1.6), (.7, -.45, .9), (1, .4, -.3), ((4, 5, 2), (4, 7, 1)), F, 3, **C)
    nape = a.n; tuft(a, H, (0, 30.6, 3.2), (0, -.35, .9), (0, .8, .5), ((4, 6, 2), (4, 5, 2), (4, 7, 1)), F, 1, **C); pair(a, H, (2.7, 30.0, 3.2), (.35, -.5, .8), (.2, .8, .6), ((4, 6, 2), (4, 7, 1)), F, 4, **C)
    low = a.n; pair(a, H, (1.8, 27.0, 3.2), (.2, -1, .45), (0, .4, 1), ((4, 6, 2), (4, 6, 1)), F, 3, **C)
    braid = a.n; print("groups: ring", ring, "crown", crown, "side", side, "nape", nape, "low", low, "braid", braid)
    pl = (["mh", "hh", "hm", "dd"], ["hm", "hh", "dd"], ["mh", "hm", "dd"])
    for k, (x, y, rz, n) in ((1, (-4.0, 24.4, -32, 3)), (2, (-2.5, 21.7, -10, 3))): a.add(H, (x - 1, y - n, -5.6), (2, n, 2), grid(pl[k], None, {"m": ("w", 2), "h": ("h", 4), "d": ("w", 1) if k < 2 else ("p", 2)}), .05 * k, (0, 0, rz), (x, y, -4.3))      # the braid, right side only: from under the cheek fur, in under the chin, down the chest
    a.add(H, (-2.4, 15.7, -5.0), (1, 3, 1), ICE, .15, (0, 45, 0))                    # its ice bead
    n = a.n; tail(a); a.save(os.path.join(OUT, name + "_parts"), kit=True); print(name, "head", n, "tail", a.n - n); return a.n

def armour():
    a = Pieces(); R, L, B = "armorRightArm", "armorLeftArm", "armorBody"
    # his left shoulder: the great pelt, his mark. It hangs over the whole upper arm; the collar joins it over the collarbone
    a.add(L, (2.8, 18.4, -4.0), (8, 6, 7), fleck(roll(3)), .1, (0, 0, -13), (6, 22, 0)); a.add(L, (5.0, 14.4, -3.6), (7, 5, 6), fleck(roll(1, "w", 1)), .1, (0, 0, -18), (7, 20, 0)); a.add(L, (2.4, 22.9, -3), (6, 2, 6), fleck(roll(1)), 0, (0, 6, -16), (5, 24, 0))
    a.hang(L, (10.0, 16.6, -.4), (3, 6, 5), lock(6, (0, 1, 2)), (0, 0, -21))
    a.add(L, (6.8, 22.6, -1.4), (1, 5, 1), ICE, .25, (0, 45, -22), (7.3, 22.6, -.9)); a.add(L, (8.3, 21.8, .8), (1, 4, 1), ICE, .15, (-10, 45, -38), (8.8, 21.8, 1.3))
    a.add(B, (-.2, 18.6, -2.9), (6, 4, 1), fleck(lock(8, (3, 2, 1, 0, 0, 0))), .05, (0, 0, -12)); a.add(B, (-4.6, 21.4, 1.9), (10, 3, 1), roll(4), .1, (-6, 0, 0)); a.add(B, (.4, 9.4, 2.3), (5, 13, 1), fleck(lock(2, (3, 1, 0, 2, 4), "w", 1)), 0, (-5, 0, -7), (3, 23, 3))
    # his right shoulder: a dark steel plate in two steps with a pale edge, over a full roll of fur
    a.add(R, (-10.0, 16.4, -3.4), (6, 4, 7), fleck(roll(4)), 0, (0, 0, 13), (-6, 21, 0))
    a.add(R, (-9.7, 21.0, -3.5), (5, 3, 7), {"*": flat("k", 2), "front": grid(["ggggg", "kkkkk", "mmmmm"], None, KEY), "back": grid(["ggggg", "kkkkk", "mmmmm"], None, KEY), "bottom": lambda *q: ("m", 3), "right": grid(["ggggggg", "kkkekkk", "mmmmmmm"], None, KEY)}, .1, (0, 0, 13), (-6, 22, 0))
    a.add(R, (-9.8, 19.6, -3.0), (5, 2, 6), {"*": flat("k", 5, lift=-1), "bottom": lambda *q: ("m", 3), **{f: grid(["k" * n, "m" * n], None, KEY) for f, n in (("front", 5), ("back", 5), ("right", 6))}}, .1, (0, 0, 16), (-6, 22, 0))
    for x, y, z, n, r in ((-8.8, 22.9, -1.4, 5, (4, 45, 22)), (-7.1, 23.2, .3, 4, (-6, 45, 8)), (-9.2, 22.6, .9, 5, (-8, 45, 42))): a.add(R, (x, y, z), (1, n, 1), ICE, .15, r, (x + .5, y, z + .5))
    for b, s in ((R, -1), (L, 1)):                                                   # bracers: fur roll, leather, one steel plate on the outside
        x = -8.5 if s < 0 else 3.5; out = "right" if s < 0 else "left"
        a.add(b, (x, 15.6, -2.5), (5, 2, 5), roll(5 + s, cut=True), .25); a.add(b, (x, 12.6, -2.5), (5, 4, 5), {"*": flat("l", 3, ("m", (3,))), "bottom": flat("l"), "top": None}, .02)
        a.add(b, ((-9.1 if s < 0 else 8.1), 12.4, -1.5), (1, 4, 3), {"*": flat("k", 1), out: grid(["mMm", "mem", "mem", "dmd"], None, KEY)}, 0)
    # belt, the six-armed ice star, cloth
    a.add(B, (-4.5, 11.6, -2.5), (9, 2, 5), {"*": flat("l", 2, ("m", (0,))), "top": None, "bottom": None}, .3); a.add(B, (-4.5, 10.6, -2.5), (9, 1, 5), {"*": lambda i, j, w, h, f: ("m", 3) if i % 3 == 0 else ("l", 2), "top": None, "bottom": None}, .42, (0, 0, -7), (0, 11, 0))
    arm = grid(["E", "r", "E", "r", "E"], None, KEY)
    for k in range(3): a.add(B, (-.5, 9.2, -4.1), (1, 5, 1), {"*": arm, "top": flat("m"), "bottom": flat("m")}, .04 * k, (0, 0, 60 * k))
    a.add(B, (-4.9, 11.4, 2.9), (4, 11, 1), cloth(1, "b"), 0, (-14, 0, 10), (-3, 22, 3))    # the torn blue streamer from the steel shoulder
    # front cloth: two halves, each moves with its own leg; pale border outside and along the torn hem, as on the shipped cloth
    G = "armorRightLeg"; a.add(G, (-3.05, 3.6, -3.6), (3, 8, 1), cloth(3, runes={(2, 1), (2, 2), (2, 4), (1, 5), (2, 6)}, cut=(2, 0, 1), edge=(0,)), .02, (-6, 0, 0), (-2, 11.6, -3)); a.add(G, (-4.5, 5.6, -2.3), (4, 6, 5), shell(1)("right"), .1, (2, 0, -3), (-2, 11.6, 0))
    G = "armorLeftLeg"; a.add(G, (.05, 3.6, -3.6), (2, 8, 1), cloth(5, cut=(0, 1), edge=(1,)), .02, (-6, 0, 0), (2, 11.6, -3)); a.add(G, (.5, 5.6, -2.3), (4, 6, 5), shell(2)("left"), .1, (2, 0, 3), (2, 11.6, 0))
    for side, x in (("Right", -5.2), ("Left", .15)):
        T = f"armor{side}Boot"; a.add(T, (x, 4.8, -2.5), (5, 2, 5), roll(3), .1 if side == "Left" else .16); a.add(T, (x + (1.3 if side == "Right" else .7), 1.8, -3.1), (3, 4, 1), {"*": flat("k", 1), "front": grid(["mMm", "mem", "kmk", "dmd"], None, KEY)}, .05)
        a.add(T, (x, 0, -4.0), (5, 2, 3), {"*": roll(2), "front": grid(["hhhhh", "nhnhn"], roll(2), {"n": ("m", 0)})}, .05 if side == "Left" else .1)
    a.save(os.path.join(OUT, "winterfang_armour")); return a.n

if __name__ == "__main__":
    q = armour()
    for name, wolf in (("winterfang", True),):
        skin(name, wolf); p = parts(name, wolf); print(f"{name}: {p} parts + {q} armour = {p + q} cubes"); assert p + q <= 110, "more than the biggest look in the mod"
    skin("winterfang_tan_body", False)                     # the same head over the shipped tan body, if the owner prefers it: use it as "skin" in after.json
    solid = lit = 0
    for n in ("parts", "armour"): solid += sum(v > 25 for v in Image.open(os.path.join(OUT, f"winterfang_{n}.png")).getchannel("A").tobytes()); lit += sum(v > 25 for v in Image.open(os.path.join(OUT, f"winterfang_{n}_glow.png")).getchannel("A").tobytes())
    print(f"glow: {lit} of {solid} texels = {lit / solid:.1%}"); assert lit / solid < .05
