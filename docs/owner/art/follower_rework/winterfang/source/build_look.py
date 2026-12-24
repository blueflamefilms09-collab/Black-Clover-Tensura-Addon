"""Winterfang: skin 64x64 + body parts (ears, mane, braid on x_head; the tail alone on x_body, because the game sways that whole group) + armour. PREVIEW ONLY; writes ../model/. Needs pillow, numpy.
Script-made (npc_skin_guide/tools/skin_kit.py), NOT made in Blockbench or Blender. One texel = one model unit. No random noise: fur is drawn as strands with ragged ends.
Two faces: the approved human one (winterfang*) and the card's wolf face (winterfang_wolf*, same armour, 4 more cubes)."""
import math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(HERE, *[".."] * 6, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head
from PIL import Image

FUR = ["#7688b4", "#a3b5d6", "#cbd8ec", "#e6eef9", "#ffffff"]
M = {"s": ["#a47864", "#c79c82", "#e2bd9f", "#f2d3b6", "#ffe4cb"], "h": FUR, "w": ["#5c6ea0", "#8a9dc6", "#b2c3e0", "#d3dff0", "#eef4fd"], "n": ["#1a2a5e", "#254585", "#3560a4", "#4c84bf", "#6aa6d6"],
     "b": ["#183a8c", "#2458b8", "#3a78d8", "#62a0ee", "#a4d0ff"], "l": ["#2e2024", "#46322e", "#604638", "#7f6048", "#a5835f"], "p": ["#a04c62", "#c86c80", "#e48c9c", "#ffb4ba", "#ffd6d6"], "m": ["#4a5878", "#76879f", "#a3b4ca", "#cfdbe8", "#f4f9ff"], "e": ["#1c78c8", "#3ab4f0", "#6ee0ff", "#b4f4ff", "#f2feff"]}

# ---- patterns: f(i, j, w, h, face) -> (material, level 0..4) or None
def fur(seed=0, m="h", tip=2, along="y", lift=0):
    """strands of 1 px that run along the hair; each has its own break in tone and its own length"""
    def f(i, j, w, h, face):
        a, b, n = (i, j, h) if along == "y" and face not in ("top", "bottom") or along == "z" and face in ("top", "bottom") else (j, i if face == "right" else w - 1 - i, w) if along == "z" and face in ("left", "right") else (i, j, h)
        if along == "z" and face in ("top", "bottom"): b = j if face == "bottom" else j
        if tip and along == "y" and face not in ("top", "bottom") and b >= n - min(tip, (0, 1, 0, 2, 1)[(a + seed) % 5]): return None
        k = (a * 3 + seed) % 5; v = (4, 3, 4, 3, 3)[k]                       # one tone per strand; the root lies in shade, the last third steps down, each strand at its own height
        v -= (n > 3) * ((b >= n - max(1, n // 4) - k % 2) + (b >= n - 1)); v -= n > 6 and b == 0 and k % 2
        return m, max(0, min(4, v + lift))
    return f
def fleck(f):
    """the shipped pelt's blue-grey flecks"""
    def g(i, j, w, h, face): q = f(i, j, w, h, face); return ("w", 1) if q and face != "bottom" and (i * 2 + j * 5) % 11 == 3 else q
    return g
def flat(m, seed=0, trim=None, lift=0):
    def f(i, j, w, h, face):
        if trim and j in trim[1] and face not in ("top", "bottom"): return trim[0], 3 if j == trim[1][0] else 2
        v = 2 + (w > 3 and i in (w // 2, (w - 1) // 2)) - (w > 3 and i in (0, w - 1)) + (j == 0) - (j == h - 1) - ((i * 3 + j // 3 + seed) % 7 == 0)
        return m, max(0, min(4, v + lift))
    return f
def grid(rows, base, key): return lambda i, j, w, h, face: None if rows[j][i] == "." else key[rows[j][i]] if rows[j][i] in key else base(i, j, w, h, face)
def cloth(seed, m="b", runes=()):
    """a hanging strip: folds run down, silver hem line, torn teeth"""
    def f(i, j, w, h, face):
        if j >= h - (0, 2, 1, 0, 1)[(i + seed) % 5]: return None
        if (i, j) in runes and face == "front": return "e", 2
        return m, max(0, min(4, (2, 3, 1, 2)[(i + seed) % 4] - (j == 0) - (j > h - 4)))
    return f
ICE = lambda i, j, w, h, face: ("e", (4, 3, 2, 1, 1)[min(4, (j * 5) // h)] if i == 0 else (2, 2, 1, 0, 0)[min(4, (j * 5) // h)])
KEY = {"m": ("m", 3), "M": ("m", 4), "d": ("m", 1), "e": ("e", 2), "E": ("e", 4), "x": ("l", 0), "l": ("l", 2), "r": ("e", 1)}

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
    s = Skin(mats); paint_head(s, "folgen", "#6ee0ff" if wolf else "#1668c0", "#6ee0ff", "#4a5a86" if not wolf else "#2a3868", "#9fb2d2")
    for x, y in ((1, 2), (2, 2), (5, 2), (6, 2)): s.px("head", "front", x, y, ("h", 1) if not wolf else ("w", 1))                  # pale brows, as on the shipped face
    for x in range(8): s.px("head", "front", x, 2, None, True)
    for x, y in ((6, 6), (6, 2)): s.px("head", "front", x, y, "#d08a78")           # the card's scar runs over his left eye
    if not wolf:
        s.px("head", "front", 3, 7, "#a0604e"); s.px("head", "front", 4, 7, "#a0604e"); s.px("head", "front", 5, 7, "#ffffff")       # a small mouth, one fang showing
        s.px("head", "front", 0, 6, ("e", 1))         # rime mark on his right cheek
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
    """six overlapping blocks along an S: down from the belt, out, and up into a pale tip. Curve points in (y, z), widths; every block is turned to its piece of the curve and rolled a little."""
    pts = [(12.0, 2.6), (10.4, 4.6), (9.4, 7.0), (9.2, 9.6), (10.0, 12.2), (11.8, 14.4), (14.2, 16.0), (17.0, 16.8), (19.6, 16.6), (21.8, 15.6)]; wide = (3, 5, 6, 7, 7, 6, 5, 4, 2)
    for k, w in enumerate(wide):
        (y0, z0), (y1, z1) = pts[k], pts[k + 1]; n = round(math.hypot(y1 - y0, z1 - z0) + 1.8); cy, cz = (y0 + y1) / 2, (z0 + z1) / 2; ang = math.degrees(math.atan2(y1 - y0, z1 - z0))
        a.add("armorBody", (-w / 2, cy - w / 2, cz - n / 2), (w, w, n), fur(k * 3 + 1, "h", 0, "z", (-1, 0, 0, 0, 0, 0, 0, 1, 1)[k]), 0, (-ang, 0, (0, 3, -3, 3, -3, 3, -3, 3, 0)[k]), (0, cy, cz))
    for y, z, s, r in ((8.6, 13.4, 1, -10), (12.6, 17.0, -1, -50)): a.add("armorBody", (s * 1.6 - 1.5, y - 1, z - 2), (3, 2, 4), fur(int(z), "h", 0, "z"), 0, (r, s * 14, 0))      # loose tufts that break the outline

def parts(name, wolf):
    a = Pieces(); H = "armorHead"
    for s in (-1, 1):                                                              # ears: three steps to a point, dark inside, turned out and a little back
        r, pv = (-6, s * 14, s * -13), (s * 2.9, 31.4, -.4); inner = lambda rows: grid(rows, fur(1, tip=0), {"i": ("p", 2), "I": ("p", 1)})
        a.add(H, (s * 2.9 - 1.5, 32, -1.4), (3, 3, 2), {"*": fur(2, tip=0), "front": inner(["hhh", "hih", "hIh"])}, .1, r, pv); a.add(H, (s * 2.9 - 1, 35.1, -1.2), (2, 2, 2), {"*": fur(4, tip=0), "front": inner(["hh", "ih"] if s < 0 else ["hh", "hi"])}, 0, r, pv)
        a.add(H, (s * 2.9 - .5, 37.1, -.8), (1, 1, 1), fur(5, tip=0), 0, r, pv)
    # mane: rows of locks from the brow to between the shoulder blades, each at its own angle (+x = the tip goes back)
    for x, y, z, sz, r in ((-3.2, 32.9, -4.3, (3, 4, 1), (-6, 0, 12)), (-.9, 33.0, -4.7, (2, 3, 1), (-10, 0, 6)), (.9, 33.0, -4.5, (2, 4, 1), (-7, 0, -8)), (3.2, 32.9, -4.3, (3, 4, 1), (-6, 0, -16))): a.hang(H, (x, y, z), sz, fur(int(x * 3) + 9), r)
    for x, y, z, sz, r in ((-2.5, 32.6, -3.2, (4, 7, 3), (74, 0, 9)), (2.4, 32.9, -3.0, (4, 7, 3), (70, 0, -9)), (0, 33.6, -1.4, (4, 8, 3), (56, 0, 0))): a.hang(H, (x, y, z), sz, fur(int(x * 2) + 7), r)
    for x, y, z, sz, r in ((-4.4, 31.6, 1.6, (2, 9, 5), (16, 0, 4)), (4.4, 31.6, 1.6, (2, 9, 5), (16, 0, -4)), (-4.5, 29.8, -2.4, (1, 6, 3), (4, 0, 5)), (4.5, 29.8, -2.4, (1, 7, 3), (4, 0, -6))): a.hang(H, (x, y, z), sz, fur(int(x) + 11), r)
    for x, y, z, sz, r in ((-2.7, 30.4, 4.6, (5, 11, 2), (20, 0, 12)), (2.7, 30.4, 4.7, (5, 11, 2), (18, 0, -12)), (0, 30.0, 5.2, (5, 15, 2), (10, 0, 2))): a.hang(H, (x, y, z), sz, fur(int(x) + 5, tip=3), r)
    for k, (x, y, rz) in enumerate(((-5.0, 27.0, 6), (-5.3, 24.4, -8), (-5.1, 21.9, 5))): a.add(H, (x - 1, y - 3, -4.6), (2, 3, 2), grid(["hm", "mh", "hh"], None, {"m": ("w", 1), "h": ("h", 3)}) if k != 1 else grid(["mh", "hh", "hm"], None, {"m": ("w", 1), "h": ("h", 4)}), 0, (0, 0, rz))      # the braid, right side only
    a.add(H, (-5.7, 17.4, -4.2), (1, 2, 1), ICE, .2, (0, 45, 0))                    # its ice bead
    a.hang(H, (0, 15.3, 7.8), (2, 3, 2), {"*": flat("p", 1), "bottom": flat("p")}, (10, 0, 2))     # the pink tie at the end of the long hair tail, kept from the shipped version
    if wolf:
        fr = {"N": ("l", 0), "m": ("l", 1), "t": ("h", 4)}
        a.add(H, (-2, 25, -7), (4, 2, 3), {"*": fur(2, tip=0), "front": grid(["hNNh", "tmmt"], fur(2, tip=0), fr), "right": grid(["hhh", "tmt"], fur(2, tip=0), fr), "left": grid(["hhh", "tmt"], fur(2, tip=0), fr), "bottom": lambda *q: ("l", 0)}, 0, (-4, 0, 0))
        a.add(H, (-1.5, 24, -6.3), (3, 1, 3), {"*": fur(1, "w", 0), "top": lambda i, j, w, h, f: ("p", 1)}, 0, (14, 0, 0), (0, 24.5, -4))
    n = a.n; tail(a); a.save(os.path.join(OUT, name + "_parts"), kit=True); print(name, "mane", n, "tail", a.n - n); return a.n

def armour():
    a = Pieces(); R, L, B = "armorRightArm", "armorLeftArm", "armorBody"
    # his left shoulder: the great pelt, three layers of fur; the right one: a stepped steel plate with ice crystals
    a.add(L, (3.2, 20.2, -3.6), (6, 5, 7), fleck(fur(3)), .1, (0, 0, -12), (6, 22, 0)); a.add(L, (4.4, 17.4, -3.2), (5, 5, 6), fur(6, "w"), 0, (0, 0, -20), (7, 21, 0)); a.add(L, (2.6, 23.4, -2.6), (5, 2, 5), fleck(fur(1)), 0, (0, 8, -18), (5, 24, 0))
    a.add(L, (7.0, 24.0, -1.2), (1, 4, 1), ICE, .25, (0, 45, -26), (7.5, 24, -.7)); a.add(L, (8.2, 23.0, .8), (1, 3, 1), ICE, .15, (-10, 45, -42), (8.7, 23, 1.3))
    a.add(R, (-9.4, 17.2, -3), (6, 3, 6), fleck(fur(4)), 0, (0, 0, 14), (-6, 21, 0))
    a.add(B, (.4, 21.4, -3.4), (5, 3, 2), fur(8), .1, (0, 0, -18)); a.add(B, (-4.6, 21.8, 1.8), (10, 4, 2), fur(4), 0, (-12, 0, 0)); a.add(B, (.6, 11.4, 2.6), (5, 12, 1), fleck(fur(2, "w", 3)), 0, (-7, 0, -6), (3, 23, 3))
    plate = ["mMMMd", "mmmmd", "ddddd"]; rune = ["mmMmd", "mMeMd", "dmmmd"]
    a.add(R, (-9.2, 21.2, -3), (5, 3, 6), {"*": flat("m", 2), "front": grid(plate, None, KEY), "right": grid(["mMMMMd", "mmeemd", "dddddd"], None, KEY)}, .1, (0, 0, 12), (-6, 22, 0)); a.add(R, (-9.4, 18.8, -2.5), (4, 3, 5), {"*": flat("m", 5, lift=-1), "bottom": flat("l")}, .05, (0, 0, 18), (-6, 22, 0))
    a.add(R, (-8.9, 23.6, -1.4), (1, 4, 1), ICE, .25, (0, 45, 30), (-8.4, 23.6, -.9)); a.add(R, (-7.5, 24.0, .6), (1, 3, 1), ICE, .15, (-14, 45, 16), (-7, 24, 1)); a.add(R, (-9.4, 22.8, 1.0), (1, 3, 1), ICE, .1, (-12, 45, 48), (-9, 23, 1.5))
    for b, s in ((R, -1), (L, 1)):                                                   # bracers: fur roll, leather, one steel plate on the outside
        x = -8.5 if s < 0 else 3.5; out = "right" if s < 0 else "left"
        a.add(b, (x, 16.4, -2.5), (5, 2, 5), fur(5 + s, tip=1), .25); a.add(b, (x, 12.6, -2.5), (5, 4, 5), {"*": flat("l", 3, ("m", (3,))), "bottom": None, "top": None}, .02)
        a.add(b, ((-9.1 if s < 0 else 8.1), 12.4, -1.5), (1, 5, 3), {"*": flat("m", 1), out: grid(["mMm", "mem", "MEM", "mem", "dmd"], None, KEY)}, 0, (0, 0, s * 4))
    # belt, buckle star, cloth
    a.add(B, (-4.5, 11.6, -2.5), (9, 2, 5), {"*": flat("l", 2, ("m", (0,))), "top": None, "bottom": None}, .3); a.add(B, (-4.5, 10.6, -2.5), (9, 1, 5), {"*": lambda i, j, w, h, f: ("m", 3) if i % 3 == 0 else ("l", 2), "top": None, "bottom": None}, .42, (0, 0, -7), (0, 11, 0))
    a.add(B, (-1, 10.9, -4), (2, 2, 1), lambda i, j, w, h, f: ("e", 4 if (i + j) % 2 else 3), 0, (0, 0, 45)); a.add(B, (-2, 11.4, -3.6), (4, 1, 1), flat("m", lift=1), 0); a.add(B, (-.5, 9.9, -3.6), (1, 4, 1), flat("m", lift=1), 0)
    a.add(B, (-4.9, 11.4, 2.9), (4, 11, 1), cloth(1), 0, (-14, 0, 10), (-3, 22, 3))    # the torn blue streamer from the steel shoulder
    runes = {(2, 1), (3, 1), (2, 3), (3, 4), (2, 5), (3, 6)}
    G = "armorLeftLeg"; a.add(B, (-3, 2.6, -3.6), (6, 9, 1), cloth(3, runes=runes), .05, (-7, 0, 0), (0, 11.6, -3)); a.add(G, (.1, 6.6, 2.3), (4, 5, 1), cloth(2, "n"), .05, (6, 0, 0), (2, 11.6, 3)); a.add(G, (3.7, 5.4, -2), (1, 6, 4), cloth(4, "n"), .05, (0, 0, 7), (4, 11.6, 0))
    G = "armorRightLeg"; a.add(G, (-3.9, 6.6, -3.5), (3, 5, 1), cloth(0, "n"), .05, (-5, 0, 0), (-2, 11.6, -3)); a.add(G, (-4.1, 6.6, 2.3), (4, 5, 1), cloth(1, "n"), .05, (6, 0, 0), (-2, 11.6, 3)); a.add(G, (-4.7, 5.4, -2), (1, 6, 4), cloth(2, "n"), .05, (0, 0, -7), (-4, 11.6, 0))
    for side, x in (("Right", -4.4), ("Left", -.5)):
        T = f"armor{side}Boot"; a.add(T, (x, 5.4, -2.5), (5, 2, 5), fur(3, tip=1), .1 if side == "Left" else .16); a.add(T, (x + 1, 2.2, -3.1), (3, 4, 1), {"*": flat("m", 1), "front": grid(["mMm", "mem", "mMm", "dmd"], None, KEY)}, .05)
        a.add(T, (x, 0, -4.0), (5, 2, 3), {"*": fur(2, tip=0), "front": grid(["hhhhh", "nhnhn"], fur(2, tip=0), {"n": ("m", 0)})}, .05 if side == "Left" else .1)
    a.save(os.path.join(OUT, "winterfang_armour")); return a.n

if __name__ == "__main__":
    q = armour()
    for name, wolf in (("winterfang", False), ("winterfang_wolf", True)):
        skin(name, wolf); p = parts(name, wolf); print(f"{name}: {p} parts + {q} armour = {p + q} cubes"); assert p + q <= 80, "over the UR limit"
    solid = lit = 0
    for n in ("parts", "armour"): solid += sum(v > 25 for v in Image.open(os.path.join(OUT, f"winterfang_{n}.png")).getchannel("A").tobytes()); lit += sum(v > 25 for v in Image.open(os.path.join(OUT, f"winterfang_{n}_glow.png")).getchannel("A").tobytes())
    print(f"glow: {lit} of {solid} texels = {lit / solid:.1%}"); assert lit / solid < .05
