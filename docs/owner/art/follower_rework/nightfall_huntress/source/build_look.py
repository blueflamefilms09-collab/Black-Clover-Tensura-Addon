"""Nightfall Huntress, new look (PREVIEW, not in the mod): skin, hair, wolf-ear hood, eclipse ring, leather and cloth, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* and float_* are the moving groups (groups.txt). Kit, strap and strand are the method of heavenpiercer/source/build_look.py."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); ID = "nightfall_huntress"
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

LIGHT = ["#ffdf8a", "#ffeeb8", "#fffbe6"]                                             # eclipse light: the glow mask takes these three and nothing else
MATS = {"s": ["#a5695a", "#cf9480", "#eebb9f", "#fcd9bf", "#ffeedd"], "h": ["#15111d", "#211a2c", "#32283f", "#4a3d5a", "#71618a"],
        "v": ["#120e20", "#1c1631", "#2a2149", "#3c3166", "#584a88"], "l": ["#17121b", "#251d2b", "#362b3d", "#4d3f53", "#6d5c72"], "g": ["#7a4a18", "#b4782a", "#e4a83e", "#ffcf68", "#fff0b4"],
        "m": ["#4b4660", "#6d6784", "#918ba8", "#b8b2c9", "#e2deec"], "f": ["#6d6478", "#8f8698", "#b5adbd", "#d6d0da", "#f0ecf2"], "k": ["#0f0c15", "#17131f", "#201a2a", "#2d2539", "#3f344e"]}
for l, c in {"D": "#17131f", "M": "#251e30", "L": "#362b45", "S": "#54466c", "O": "#7d6c9a", "x": LIGHT[0], "y": LIGHT[1], "z": LIGHT[2], "e": "#51436a", "q": "#33283b", "Q": "#211a28", "u": "#2f2552", "U": "#1f1838", "w": "#d3963a"}.items(): MATS[l] = [c] * 5      # flat: hair from dark to shine, light, torn edges

# ------------------------------------------------------------------ skin
LASH, BROW, WHITE = "#1b1526", "#2a2236", "#f6f0f4"
def skin():
    s = Skin(MATS, slim=True); paint_head(s, "shizu", "#c07a14", "#ffc93c", LASH); F = lambda x, y, c, **k: s.px("head", "front", x, y, c, **k)
    for y in range(8):                                                                 # a clean face: light middle, shaded cheeks and jaw
        for x in range(8):
            F(x, y, ("h", 1 + (x % 3 == 1)) if y < 2 else ("s", 2 if x in (0, 7) or y == 7 or y == 2 else 3)); F(x, y, None, over=True)
    for (x, y), c in {(5, 3): LASH, (6, 3): LASH, (5, 4): "#b8700e", (6, 4): "#c9bfd0", (5, 5): "#ffc93c", (6, 5): WHITE, (3, 6): ("s", 1), (4, 6): ("s", 1)}.items(): F(x, y, c)     # their left eye: dark lash, gold, white; a short firm mouth
    for x, y in ((0, 3), (1, 3), (2, 3), (3, 3), (0, 4), (1, 4), (2, 4), (0, 5), (1, 5), (2, 5), (4, 2), (5, 2), (6, 1)): F(x, y, ("k", 2 if y < 4 else 1))      # the eye patch, its strap goes up over the brow
    F(1, 4, "#e0ac4c")                                               # its small gold star
    for x, y in ((1, 0), (2, 0), (3, 0), (4, 0), (5, 0), (6, 0), (0, 1), (2, 1), (5, 1), (7, 1), (0, 2), (7, 2), (7, 3)): F(x, y, ("h", 3 if y == 0 else 2), over=True)
    # body: a silver mail shirt, violet cowl on top, two belts, dark trousers
    M = "mmmm|mmmmmmmm|mmmm|mmmmmmmm"; s.strip("body", ["vvvv|vvvvvvvv|vvvv|vvvvvvvv"] * 2 + [M] * 7 + ["llll|llllllll|llll|llllllll"] * 3, seed=3, folds=0); s.cap("body", "top", ["vvvvvvvv"] * 4); s.cap("body", "bottom", ["llllllll"] * 4)
    for f, w in (("front", 8), ("back", 8), ("right", 4), ("left", 4)):
        for y in range(2, 9):
            for x in range(w): s.px("body", f, x, y, ("m", 1 + (x % 2) + (y % 2 == 0) - (x in (0, w - 1) and w > 4)))      # rings: light and dark by turns
    N = "....|........|....|........"; s.strip("body", ["vvvv|vvv..vvv|vvvv|vvvvvvvv", "..v.|vv....vv|.v..|.vvvvvv.", "....|........|....|..vvvv..", "....|........|....|...vv..."] + [N] * 4 + ["llll|llllllll|llll|llllllll"] + [N] * 3, over=True, seed=9, lift=1)
    # arms: a bare upper arm with one strap, long bracers, fingerless gloves
    S, G = "ssss|sss|ssss|sss", "llll|lll|llll|lll"; s.strip("arm_r", [S] * 3 + ["kkkk|kkk|kkkk|kkk"] + [S] * 2 + [G] * 5 + [S], seed=5, folds=0); s.cap("arm_r", "top", ["sss"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    for a in ("arm_r", "arm_l"):
        for f, w in (("front", 3), ("back", 3), ("right", 4), ("left", 4)):
            for x in range(w):
                for y, l in ((0, 3), (1, 3), (2, 2), (4, 3), (5, 2)): s.px(a, f, x, y, ("s", l - (x == w - 1)))
        s.px(a, "front", 1, 3, ("g", 3))
    for f, w in (("front", 3), ("back", 3), ("right", 4), ("left", 4)):
        for x in range(w):
            for y in range(6): s.px("arm_l", f, x, y, ("l", 2 - (y > 3)))                    # their left arm is sleeved under the mantle
    s.cap("arm_l", "top", ["lll"] * 4)
    E = "....|...|....|..."; s.strip("arm_r", [E] * 6 + ["gggg|ggg|gggg|ggg"] + [E] * 3 + ["llll|lll|llll|lll"] + [E], over=True, seed=4)
    # legs: fitted dark cloth, a thigh strap on their right only, high boots
    K = "kkkk|kkkk|kkkk|kkkk"; L = "llll|llll|llll|llll"; s.strip("leg_r", [K] * 6 + [L] * 6, seed=6, folds=.2, lift=1); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["llll"] * 4)
    E = "....|....|....|...."; s.strip("leg_r", [E] * 3 + ["llll|lggl|llll|llll"] + [E] * 8, over=True, seed=12, lift=1, mirror=False); s.strip("leg_l", [E] * 5 + ["l..l|l..l|l..l|llll"] + [E] * 6, over=True, seed=12, lift=1, mirror=False)
    s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    def __init__(self, bones):
        """bones: {name: (parent, pivot)}"""
        super().__init__(MATS, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); a = np.asarray(self.img).copy(); hot = np.zeros(a.shape[:2], bool)
        for c in LIGHT: hot |= (a[..., :3] == [int(c[i:i + 2], 16) for i in (1, 3, 5)]).all(-1) & (a[..., 3] > 0)
        solid = int((a[..., 3] > 0).sum()); a[~hot] = 0; Image.fromarray(a).save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), int(hot.sum()), solid

def four(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
def plain(m, cap=None): return lambda w, h, d: four(lambda a, b: [m * a] * b, w, h, d, cap or m)
def sheet(rows, d, top=None, back=None):
    """a thin piece from its front picture: the back is the mirror image, each edge follows the first / last pixel of the row, so points are clean"""
    return {"front": rows, "back": [r[::-1] for r in back or rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * len(rows[0])] * d} if top else {})
TONE = {"dark": "DM", "mid": "ML", "light": "LS"}
def strand(tone="mid", shine=False, cut=0, flip=False):
    """one lock of hair: a lighter middle between two darker edges; shine = a short light band where the lock bends; cut = ends in a point, that many pixels long"""
    e, c = TONE[tone]
    def fn(a, b):
        up = {"D": "L", "M": "S", "L": "S", "S": "O"}; R = [[(c if a < 3 and x == 0 or 0 < x < a - 1 else e) for x in range(a)] for y in range(b)]
        if shine:
            for x in range(a): R[1 + x % 2][x] = R[2 + x % 2][x] = up[R[1][x]]
        for x in range(a):
            for y in range(b - min(b - 1, round(cut * x / max(1, a - 1))), b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, e)
def rag(m, miss=(0, 2, 1, 3), hem="e", edge=None):
    """a strip of leather (q) or violet cloth (u) with a torn end: miss = missing pixels per column, hem = the worn edge, edge = another colour for the two long sides; the lining is black"""
    lo = edge or {"q": "Q", "u": "U"}[m]
    def fn(mid, side, end):
        def f(a, b): return ["".join("." if y > b - 1 - miss[c % len(miss)] else end if y == b - 1 - miss[c % len(miss)] else side if c in (0, a - 1) or y == 0 else mid for c in range(a)) for y in range(b)]
        return f
    return lambda w, h, d: sheet(fn(m, lo, hem)(w, h), d, lo, fn("Q", "Q", lo)(w, h))
def outside(fn): return lambda w, h, d: (lambda f: f | {"front": f["back"], "back": f["front"]})(fn(w, h, d))       # for pieces on the back: the painted side looks backwards

def parts():
    HP = (0, 24, 0); a = Kit({"x_head": (None, HP), "sway_ear_r": ("x_head", (-3.6, 32.6, -.5)), "sway_ear_l": ("x_head", (3.6, 32.6, -.5)), "sway_locks_r": ("x_head", (-4.6, 27.5, -4.6)), "sway_locks_l": ("x_head", (4.6, 27.5, -4.6)),
             "sway_hair_r": ("x_head", (-3, 26, 4.4)), "sway_hair_l": ("x_head", (3, 26, 4.4)), "x_body": (None, HP), "float_eclipse": ("x_body", (0, 25, 8.4))}); H = "x_head"
    # ---- the hood: cloth shell, a pointed gable of two roof plates, a gold-edged brim that frames the face
    side = lambda flip: [r[::-1] if flip else r for r in ("vvvvvvvv", "vvvvvvvv", "vvgvvvvv", "vggvvvvv", "vvgvvvvv", "vvvvvvvv", "vvvvvvv.", "v.vv.v..")]
    a.one(H, [-4, 24, -4], [8, 8, 8], {"back": ["vvvvvvvv"] * 6 + ["v.vvvv.v", "..v..v.."], "right": side(True), "left": side(False), "top": ["vvvvvvvv"] * 8}, .8, seed=3)
    roof = lambda flip: {"top": [r[::-1] if flip else r for r in ["vvvvvv"] * 6 + ["vvgvvv", "vgggvv", "vvgvvg", "gggggg"]], "front": ["gggggg"], "back": ["vvvvvv"], "left": ["v" * 10], "right": ["v" * 10], "bottom": ["kkkkkk"] * 10}
    for s in (-1, 1): a.one(H, [-6 if s < 0 else 0, 34.0, -5.6], [6, 1, 10], roof(s > 0), 0, [0, 0, s * 21], [0, 34.6, 0], seed=5)
    brim = lambda s: lambda w, h, d: {"front": ["wv" if s > 0 else "vw"] * h, "back": ["vv"] * h, "left": ["vv" if s > 0 else "ww"] * h, "right": ["ww" if s > 0 else "vv"] * h, "top": ["ww"] * 2, "bottom": ["ww"] * 2}
    for s in (-1, 1): a.strap(H, (s * 5.2, 33.0, -4.9), (s * 6.0, 28.4, -5.1), 2, 2, brim(s), over=.8, seed=7); a.strap(H, (s * 6.0, 28.8, -5.0), (s * 4.9, 23.6, -4.2), 2, 2, brim(s), seed=8)
    a.strap(H, (0, 34.4, 4.0), (0, 27.0, 7.4), 6, 3, lambda w, h, d: four(lambda q, b: ["v" * q] * (b - 1) + [("v.vv.v" if q > 3 else "vv.")[:q]], w, h, d, "v"), (0, 0, -1), seed=9)       # the empty point of the hood hangs behind the head
    # ---- wolf ears: three steps to a dark tip, pale fur inside
    for s, b in ((-1, "sway_ear_r"), (1, "sway_ear_l")):
        r, pv = [-6, s * 8, s * 13], [s * 3.8, 33, -.6]; X = lambda x, w: s * x - w / 2
        fur = lambda w, h, d: four(lambda q, b: ["".join("MLMDML"[x] if y else "L" for x in range(q)) for y in range(b)], w, h, d, "M")
        for x, y, w, h, d in ((3.9, 32.6, 6, 3, 3), (4.1, 35.4, 5, 3, 2), (4.5, 38.2, 3, 2, 2)): a.one(b, [X(x, w), y, -1.6], [w, h, d], fur(w, h, d), 0, r, pv)
        a.one(b, [X(5.0, 2), 40, -1.1], [2, 2, 1], sheet(["MD", "MD"] if s > 0 else ["DM", "DM"], 1, "M"), -.1, r, pv, seed=10)
        a.one(b, [X(4.0, 4), 33.4, -2.1], [4, 6, 1], sheet([".f..", ".ff.", ".ff.", "ffff", "ffff", "f.ff"] if s < 0 else ["..f.", ".ff.", ".ff.", "ffff", "ffff", "ff.f"], 1), -.05, r, pv, seed=11)
    # ---- hair: a swept fringe that stays above the brows, two locks out of the hood over the shoulders
    for p, q, w, t, c, fl in (((-1.6, 32.8, -4.6), (-3.6, 28.6, -5.2), 3, "light", 2, False), ((.8, 32.8, -4.7), (-1.2, 29.6, -5.3), 2, "mid", 2, False), ((1.8, 32.8, -4.6), (4.2, 28.4, -5.1), 3, "light", 3, True)): a.strap(H, p, q, w, 1, strand(t, True, c, fl), seed=2)
    for s, b, low in ((-1, "sway_locks_r", 0), (1, "sway_locks_l", 2.2)):
        a.strap(b, (s * 4.1, 29.6, -4.7), (s * 4.7, 22.8, -5.2), 2, 1, strand("mid", True, 0, s > 0), (s * .3, 0, -1), seed=4); a.strap(b, (s * 4.7, 23.0, -5.2), (s * 3.9, 15.4 - low, -4.6), 2, 1, strand("light", False, 3, s > 0), (s * .3, 0, -1), over=1, seed=5)
    a.one("sway_locks_r", [-5.6, 20.2, -6.0], [2, 1, 2], "g", .1, seed=6)                                       # one gold ring round the right lock
    # ---- the long wild hair: single locks from under the hood, fanned out by the wind
    for s, b in ((-1, "sway_hair_r"), (1, "sway_hair_l")):
        k = 0 if s < 0 else 1
        for t, w, pts in (("mid", (4, 4, 3), [(1.7, 26.6, 5.0), (2.4, 18.6, 6.2), (3.6 + k, 11.6, 6.4), (3.0 + 2 * k, 6.0 + k, 6.0)]), ("light", (3, 3), [(4.2, 26.4, 4.2), (7.6, 18.8, 5.8), (9.6 + k, 12.0 - 1.5 * k, 6.2)]), ("dark", (3, 2), [(5.0, 26.0, 2.8), (8.8, 20.4, 4.6), (12.0 + k, 15.4 + 1.6 * k, 5.6)])):
            for j in range(len(w)): a.strap(b, (s * pts[j][0], *pts[j][1:]), (s * pts[j + 1][0], *pts[j + 1][1:]), w[j], 2 if j == 0 else 1, strand(t, j == 0, 4 if j == len(w) - 1 else 0, s > 0), (s * .25, .2, 1), over=1.2, seed=20 + j)
    # ---- the eclipse: a thin ring behind the shoulders, one half in full light, with the bead of the diamond ring where the sun comes back
    n, R, C = 14, 13.0, (0, 25.4, 8.4); L = 2 * R * math.tan(math.pi / n)
    for i in range(n):
        t = 360 / n * i + 128.5; c = [C[0] + R * math.sin(math.radians(t)), C[1] + R * math.cos(math.radians(t)), C[2]]; lit = abs(i - 7) <= 2; ln = round(L); m = "x" if lit else "g"
        a.one("float_eclipse", [c[0] - ln / 2, c[1] - .5, c[2] - .5], [ln, 1, 1], {"front": [m * ln], "back": [m * ln], "top": ["g" * ln], "bottom": ["g" * ln], "left": ["g"], "right": ["g"]}, 0, [0, 0, round(t, 3)], c, seed=30)
    t = math.radians(308.5); c = [C[0] + R * math.sin(t), C[1] + R * math.cos(t), C[2]]; a.one("float_eclipse", [c[0] - 1, c[1] - 1, c[2] - 1], [2, 2, 2], "z", .2, [0, 0, 45 - 51.5 + 45], c, seed=31)
    return a.save(ID + "_parts")

def armour():
    B = (0, 24, 0); a = Kit({"armorBody": (None, B), "sway_mantle": ("armorBody", (4, 23.5, 0)), "sway_cape": ("armorBody", (0, 22.6, 3)), "sway_charm": ("armorBody", (-3, 11.4, -3.4)), "sway_skirt_front": ("armorBody", (0, 12, -3)), "sway_skirt_back": ("armorBody", (0, 12, 3)),
             "armorRightArm": (None, (-5, 22, 0)), "sway_sleeve": ("armorRightArm", (-6.4, 16, 1.8)), "armorLeftArm": (None, (5, 22, 0)), "sway_shoulder": ("armorLeftArm", (5, 24, 0)), "armorRightLeg": (None, (-2, 12, 0)), "armorLeftLeg": (None, (2, 12, 0)), "armorRightBoot": (None, (-2, 12, 0)), "armorLeftBoot": (None, (2, 12, 0))}); T = "armorBody"
    # ---- cowl round the neck, leather harness over the mail, two belts, a gold moon for a buckle
    a.one(T, [-5, 21.6, -3], [10, 3, 6], {"front": ["vvvvvvvvvv", "gvvvvvvvvg", ".gvvggvvg."], "back": ["vvvvvvvvvv", "vvvvvvvvvv", "v.vv.v.vv."], "left": ["vvvvvv"] * 2 + ["vvv.vv"], "right": ["vvvvvv"] * 2 + ["vv.vvv"], "top": ["vvvvvvvvvv"] * 6}, .1, [4, 0, 0], [0, 23, 0], seed=2, lift=1)
    har = ["Q......Q", "QQ....QQ", ".qw..wq.", "..qwwq..", "...qq...", "........", "qqqqqqqq", "QwQQQQwQ", "qqqqqqqq", "........", "........", "........"]
    a.one(T, [-4, 12, -2], [8, 12, 4], {"front": har, "back": ["llllllll"] * 2 + ["l......l", ".l....l.", "..l..l..", "...ll...", "qqqqqqqq", "QQQQQQQQ", "qqqqqqqq"] + ["........"] * 3, "left": ["...."] * 6 + ["qqqq", "QQQQ", "qqqq"] + ["...."] * 3, "right": ["...."] * 6 + ["qqqq", "QQQQ", "qqqq"] + ["...."] * 3}, .4, seed=4, lift=1)
    belt = lambda w: ["Q" * w, "q" * w, "Q" * w]; a.one(T, [-4, 10.6, -2], [8, 3, 4], {f: belt(8 if f in ("front", "back") else 4) for f in ("front", "back", "left", "right")} | {"top": ["llllllll"] * 4, "bottom": ["llllllll"] * 4}, .75, [0, 0, -5], [0, 12, 0], seed=13)
    a.one(T, [-2.5, 9.4, -4.1], [5, 5, 1], sheet(["g...g", "g...g", "g.y.g", "gg.gg", ".ggg."], 1), .1, [0, 0, 0], [0, 11.9, -3.6], seed=14, lift=1)
    a.strap("sway_charm", (-3.6, 10.6, -3.7), (-4.4, 5.6, -4.3), 1, 1, lambda w, h, d: four(lambda q, b: ["g" if y % 2 else "l" for y in range(b - 2)] + ["g", "x"], 1, h, 1, "x"), inflate=-.12, seed=17, lift=1)
    # ---- their left shoulder: a mantle of torn leather in two rows, held by a gold clasp; their right shoulder: one plain cap
    for i, (p, q, w, n, ms) in enumerate((((5.4, 23.2, -2.6), (7.0, 15.4, -4.2), 4, (.2, .1, -1), (2, 0, 1, 3)), ((7.6, 23.2, 0), (10.6, 14.6, -.4), 5, (1, .25, 0), (3, 1, 0, 2, 1)), ((5.4, 23.2, 2.6), (7.2, 14.8, 4.2), 4, (.2, .1, 1), (0, 2, 1, 3)))): a.strap("sway_shoulder", p, q, w, 1, rag("q", ms), n, seed=60 + i)
    for i, (p, q, w, n, ms) in enumerate((((4.6, 24.8, -1.8), (7.4, 19.2, -4.2), 4, (.35, .5, -1), (1, 0, 2, 3)), ((4.4, 25.2, 0), (10.0, 20.0, 0), 5, (1, 1, 0), (2, 0, 1, 0, 2)), ((4.6, 24.8, 1.8), (7.4, 19.2, 4.2), 4, (.35, .5, 1), (3, 1, 0, 2)))): a.strap("sway_shoulder", p, q, w, 1, rag("u", ms), n, seed=66 + i)
    a.one(T, [2.6, 20.8, -4.3], [3, 3, 1], {"front": [".g.", "gyg", ".g."], "back": [".g.", "ggg", ".g."]}, .1, [0, 0, 0], [4, 22, -3.8], seed=9, lift=1)
    cap = lambda w, h: ["l" * w, "l" * w, "g" * w]; a.one("armorRightArm", [-8, 21.2, -2], [4, 3, 4], four(cap, 4, 3, 4, "l"), .45, [0, 0, 8], [-6, 23, 0], seed=64, lift=1)
    # ---- cape: four long torn strips under the hair
    for i, (x0, x1, y1, w, m, ms) in enumerate(((-3.4, -5.6, 4.4, 4, "u", (3, 1, 2, 0)), (-1.2, -1.8, 1.8, 4, "q", (1, 0, 2, 1)), (1.4, 2.0, 2.6, 4, "u", (0, 2, 1, 3)), (3.8, 6.4, 5.0, 5, "q", (0, 1, 3, 1, 4)))): a.strap("sway_cape", (x0, 22.8, 2.9 + .3 * (i % 2)), (x1, y1, 5.8 - .5 * abs(i - 1.5)), w, 1, outside(rag(m, ms)), (x1 * .05, 0, -1), seed=70 + i)
    # ---- skirt: a gold-cut middle strip and torn sides, open over the legs
    a.strap("sway_skirt_front", (.4, 11.4, -3.2), (.9, 2.8, -4.2), 4, 1, rag("u", (2, 0, 1, 3), "w"), seed=20)
    for i, (b, p, q, w, n, m, ms) in enumerate((("sway_skirt_front", (-3.4, 11.4, -2.9), (-5.2, 5.2, -4.2), 4, (-.35, 0, -1), "q", (3, 1, 0, 2)), ("sway_skirt_front", (3.8, 11.4, -2.8), (5.8, 4.0, -4.2), 4, (.35, 0, -1), "q", (0, 2, 1, 3)),
          ("sway_skirt_back", (-4.9, 11.6, .4), (-7.2, 3.4, .9), 5, (-1, 0, .1), "u", (2, 0, 1, 3, 1)), ("sway_skirt_back", (4.9, 11.6, .4), (7.4, 4.4, .9), 5, (1, 0, .1), "u", (1, 3, 0, 1, 2)))): a.strap(b, p, q, w, 1, rag(m, ms), n, seed=22 + i)
    # ---- bracers with a gold star, violet cloth that hangs from the right one, thigh plate, boots
    for s, b in ((-1, "armorRightArm"), (1, "armorLeftArm")): a.one(b, [-7 if s < 0 else 4, 13.2, -2], [3, 5, 4], four(lambda w, h: ["g" * w, "l" * w, "lgl" if w < 4 else "lggl", "l" * w, "g" * w], 3, 5, 4, "l"), .45, seed=40, lift=1)
    a.strap("sway_sleeve", (-6.0, 16.6, 2.6), (-6.4, 10.2, 5.4), 3, 1, rag("u", (2, 0, 1)), (0, 0, 1), seed=43)
    a.strap("armorLeftLeg", (3.6, 11.0, -2.3), (4.0, 6.6, -2.7), 3, 1, lambda w, h, d: sheet((["ggg", "glg", "lyl", "glg", ".g."] + ["..."] * h)[:h], d, "g"), (.3, 0, -1), seed=45, lift=1)
    for s, c in ((-1, "armorRightBoot"), (1, "armorLeftBoot")): a.one(c, [-4 if s < 0 else 0, 0, -2], [4, 6, 4], {"front": ["gllg", "lggl", "llll", "lggl", "llll", "llll"], "back": ["gggg"] + ["llll"] * 5, "left": ["gggg"] + ["llll"] * 5, "right": ["gggg"] + ["llll"] * 5, "bottom": ["llll"] * 4}, .4, seed=44, lift=1)
    return a.save(ID + "_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, f" glow {g:.1%}"); assert n <= 85 and g < .05
