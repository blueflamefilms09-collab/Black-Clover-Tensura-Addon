"""Heavenpiercer, new look (PREVIEW, not in the mod): skin, hair, feather mantle, clothes, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* and float_* are the moving groups (moving_groups.json)."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

LIGHT = ["#ffc14a", "#ffd970", "#ffeaa6", "#fff7da", "#ffffff"]                            # the warm light
CRYSTAL = ["#6fb4ee", "#8fd2f6", "#b4e8fc", "#d8f6ff", "#f2fdff"]                          # the cold light of the cut crystals; the glow mask takes these two rows and nothing else
FACE = "C"                                                                           # the chosen face, see FACES
MATS = {"s": ["#7a412f", "#995a3a", "#b87648", "#cf905c", "#e4ae78"], "h": ["#4c0f24", "#7d172c", "#ad2236", "#d13a44", "#ee6e60"], "g": ["#70401a", "#a96c22", "#d99e34", "#f3c85a", "#ffeb9e"],
        "b": ["#3a2016", "#5a3219", "#7e4a1e", "#a0652a", "#c08238"], "w": ["#8f86a8", "#b7afca", "#d9d3e4", "#efebf4", "#fbf8ff"], "k": ["#17121d", "#241b29", "#362a36", "#4b3b45", "#66525a"],
        "r": ["#3f0c1e", "#650f26", "#8e1a2f", "#b32b3a", "#d44c48"], "c": CRYSTAL, "x": LIGHT}

# ------------------------------------------------------------------ skin
BROW, LASH, WHITE = "#6b1122", "#22060f", "#fff4e2"
FACES = {                                                                             # one half of the face (x 0..3), mirrored; the comparison is face_variants.png (faces.py)
    "A": {(0, 3): BROW, (1, 3): BROW, (2, 3): LASH, (1, 4): LASH, (2, 4): "#ffb000", (1, 5): WHITE, (2, 5): "#ffd23c"},                     # big round eyes
    "B": {(1, 3): BROW, (2, 3): BROW, (1, 4): "#ffe27a", (2, 4): "#ffb000", (1, 5): ("s", 1), (2, 5): ("s", 1)},                            # slits of gold
    "C": {(0, 3): BROW, (1, 3): BROW, (2, 3): BROW, (0, 4): LASH, (1, 4): WHITE, (2, 4): "#ffb000"},   # narrow, a dark outer corner, white, gold
    "D": {(0, 3): BROW, (1, 3): BROW, (2, 3): BROW, (0, 4): LASH, (1, 4): WHITE, (2, 4): "#ffd23c", (2, 5): "#ffb000"}}      # as C, with a taller iris
EYES = {"A": [".o..o.", ".e..e."], "B": ["eo..oe", "......"], "C": ["vo..ov", "......"], "D": ["ve..ev", ".o..o."]}                       # the pixels of the eyes that glow
def skin(look=FACE, path=None):
    s = Skin(MATS); paint_head(s, "folgen", "#a8620c", "#ffc83c", "#3a0c1a", "#c9b7ae"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(8):                                                                 # a clean face: one light tone, shaded sides and jaw, a short firm mouth; the hair on the hat layer only frames it
        for x in range(8):
            if y > 1: F(x, y, ("s", 2 if x in (0, 7) or y == 7 else 3))
            if y > 0: s.px("head", "front", x, y, None, over=True)
    rag = {"right": (6, 7, 5, 4, 3, 2, 1, 0), "left": (0, 1, 2, 3, 4, 5, 7, 6), "back": (7, 6, 8, 7, 7, 8, 6, 7)}                                 # hair combed back in clean columns, longer towards the neck
    for f, r in rag.items():
        for x in range(8):
            for y in range(8):
                c = ("DMLMLMDM" if f == "back" else "MLMDMLMD")[x]; hair = y < max(r[x], 4) if f != "back" else y < r[x]
                s.px("head", f, x, y, (c, 2) if hair else ("s", 2)); s.px("head", f, x, y, (c, 2) if hair and x % 2 and y < r[x] - 1 else None, over=True)
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, ("MLMLLMLM"[x], 2)); s.px("head", "top", x, y, None, over=True)
    for (x, y), c in FACES[look].items(): F(x, y, c); F(7 - x, y, c)
    for x in (3, 4): F(x, 6, ("s", 1))
    # bare chest in few large tones: light chest, one shadow under it, a soft centre line, three rows of stomach muscles, the dark waist
    bare = "ssss|ssssssss|ssss|ssssssss"; s.strip("body", [bare] * 10 + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] * 2, seed=11, folds=0)
    for y in range(10):
        for x in range(8): s.px("body", "front", x, y, ("s", 3)); s.px("body", "back", x, y, ("s", 2))
    for x, y, l in ((3, 0, 2), (4, 0, 2), (1, 1, 4), (2, 1, 4), (5, 1, 4), (6, 1, 4), *[(x, 4, 1) for x in (0, 1, 2, 5, 6, 7)], *[(x, y, 2) for y in range(5, 10) for x in (0, 7)], *[(x, 7, 2) for x in (1, 2, 5, 6)], *[(x, y, 2) for y in range(1, 10) for x in (3, 4)]): s.px("body", "front", x, y, ("s", l))
    for y in range(2, 10):
        for x in (3, 4): s.px("body", "back", x, y, ("s", 1))
    s.cap("body", "top", ["ssssssss"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    N = "....|........|....|........"; s.strip("body", [N] * 10 + ["gggg|gggggggg|gggg|gggggggg"] + [N], over=True, seed=9)
    # arms: bare, one light on the muscle and one shadow under it; the bow hand (right) has a red wrap
    S, K, H = "ssss|ssss|ssss|ssss", "kkkk|kkkk|kkkk|kkkk", "hhhh|hhhh|hhhh|hhhh"
    for arm, wrap in (("arm_r", "rrrr|rrrr|rrrr|rrrr"), ("arm_l", S)): s.strip(arm, [S] * 6 + [K] * 3 + [wrap] + [S] * 2, seed=5, folds=0, mirror=False); s.cap(arm, "top", ["ssss"] * 4, mirror=False); s.cap(arm, "bottom", ["ssss"] * 4, mirror=False)
    for arm in ("arm_r", "arm_l"):
        for f in ("front", "right", "left", "back"):
            for y in range(6):
                for x in range(4): s.px(arm, f, x, y, ("s", 1 if y == 4 else 2 if x in (0, 3) else 3))
            for x in range(4): s.px(arm, f, x, 10, ("s", 3)); s.px(arm, f, x, 11, ("s", 2 - x % 2))
    s.strip("arm_r", ["....|....|....|...."] * 5 + ["gggg|gggg|gggg|gggg"] + ["....|....|....|...."] * 6, over=True, seed=4)          # a thin gold ring above each bracer
    # wide dark trousers, dark boots with a gold line
    s.strip("leg_r", [K] * 6 + ["gggg|gggg|gggg|gggg"] + [K] * 4 + ["bbbb|bbbb|bbbb|bbbb"], seed=6, folds=.15); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["bbbb"] * 4)
    M = "....|....|....|...."; s.strip("leg_r", [M] * 4 + ["k..k|k..k|k..k|kkkk", "kkkk|kkkk|kkkk|kkkk"] + [M] * 6, over=True, seed=12, lift=1)
    s.save(path or os.path.join(OUT, "heavenpiercer.png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]       # the inverse of skin_render.rot
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    def __init__(self, bones):
        """bones: {name: (parent, pivot, motion)}"""
        super().__init__(MATS, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
    def path(self, bones, pts, ws, d, art, last, front=(0, 0, -1), seed=1, **k):
        for i in range(len(pts) - 1): self.strap(bones if isinstance(bones, str) else bones[min(i, len(bones) - 1)], pts[i], pts[i + 1], ws[i], d, last if i == len(pts) - 2 else art, front, seed=seed + i, **k)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv, _) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); hot = {tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in LIGHT + CRYSTAL}; g = Image.new("RGBA", self.img.size); n = t = 0
        for y in range(128):
            for x in range(128):
                p = self.img.getpixel((x, y)); t += p[3] > 0
                if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
        g.save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), n, t

def four(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
def plain(m): return lambda w, h, d: four(lambda a, b: [m * a] * b, w, h, d, m)
def sheet(rows, d, top=None):
    """a thin piece from its front picture: the back is the mirror image, and each edge follows the first / last pixel of the row, so points are clean"""
    return {"front": rows, "back": [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * len(rows[0])] * d} if top else {})
HAIR = {"D": "#5c1022", "M": "#8c1a2c", "L": "#b8293a", "S": "#dd4a48", "O": "#f58a62"}; MATS |= {l: [c] * 5 for l, c in HAIR.items()}                      # hair: dark, middle, light, shine, the warm edge of the card. Flat: no shading noise
for l, c in {"1": "#70401a", "2": "#a96c22", "3": "#d99e34", "4": "#f3c85a", "5": "#ffeb9e", "6": "#fff6cf"}.items(): MATS[l] = [c] * 5             # feathers, flat as well
TONE = {"dark": "DMD", "mid": "MLM", "light": "LSL"}
def strand(tone="mid", shine=False, cut=0, flip=False):
    """one lock of hair as one clean shape: a lighter middle between two darker edges; shine = a short light band (only where the lock bends); cut = ends in a point, that many pixels long"""
    e, c, _ = TONE[tone]
    def fn(a, b):
        top = {"D": "M", "M": "L", "L": "S", "S": "O"}; R = [[(c if a < 3 and x == 0 or 0 < x < a - 1 else e) for x in range(a)] for y in range(b)]
        if shine:
            for x in range(a): R[1 + x % 2][x] = R[2 + x % 2][x] = top[R[1][x]]
        for x in range(a):
            for y in range(b - min(b - 1, round(cut * x / max(1, a - 1))), b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, e)
def feather(flip=False, low=False, calm=False):
    """one broad golden feather, calm: a pale leading edge, a smooth vane, a dark far edge, a leaf point with a light tip. low = the row that lies underneath, one step deeper; calm = no pale edge, for the shoulders, where many edges meet"""
    e, v, f = "321" if low else "332" if calm else "432"
    def fn(a, b):
        R = [[e if x == 0 else f if x == a - 1 else v for x in range(a)] for y in range(b)]; R[0] = ["2"] * a
        miss = {4: (1, 0, 2, 3), 5: (2, 1, 0, 2, 3)}[a]
        for x in range(a):
            end = b - 1 - miss[x]; R[end][x] = "4" if low or calm else "5"
            for y in range(end + 1, b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, "2")
for l, c in {"7": CRYSTAL[1], "8": CRYSTAL[3], "9": CRYSTAL[4]}.items(): MATS[l] = [c] * 5                                                        # cut faces of the crystals
MATS["v"] = [LIGHT[3]] * 5; MATS["n"] = ["#2c222f"] * 5; MATS["o"] = [LIGHT[0]] * 5; MATS["e"] = [LIGHT[1]] * 5; MATS["x"] = [LIGHT[2]] * 5
MATS["y"] = ["#a96c22", "#d99e34", "#f3c85a", "#ffeb9e", "#fff6cf"]
def tail(m, inn, miss, crack=()):
    """hanging coat cloth: gold hem cut on the slant, `inn` = lining, crack = the gold veins of the card"""
    def fn(q, side):
        def f(a, b):
            R = [[q] * a for _ in range(b)]
            for c in range(a):
                e = b - 1 - miss[c % len(miss)]; R[e][c] = "g"
                for y in range(e + 1, b): R[y][c] = "."
            for x, y in (crack if side else ()):
                if x < a and y < b and R[y][x] == q: R[y][x] = "g"
            return ["".join(r) for r in R]
        return f
    return lambda w, h, d: {"front": fn(inn, False)(w, h), "back": [r[::-1] for r in fn(m, True)(w, h)], "left": [m] * (h - 1 - miss[(w - 1) % len(miss)]) + ["g"] + ["."] * miss[(w - 1) % len(miss)], "right": [m] * (h - 1 - miss[0]) + ["g"] + ["."] * miss[0], "top": [m * w] * d}
def lapel(flip):
    def fn(a, b):
        R = ["ww" + "Lg"[y % 3 == 2] if y < b - 1 else "ggg" for y in range(b)]; return R if flip else [r[::-1] for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, "w")
def swap(fn): return lambda w, h, d: (lambda f: f | {"front": f["back"], "back": f["front"]})(fn(w, h, d))

def parts(look=FACE):
    HP = (0, 24, 0); a = Kit({"x_head": (None, HP, ""), "sway_tail_root": ("x_head", (0, 32.5, 5.5), "the whole ponytail: 4 degrees back and sideways, period 64"), "sway_tail_mid": ("sway_tail_root", (5, 33, 10), "its outer lengths: 7 degrees, 8 ticks later"),
             "sway_curls": ("x_head", (0, 33, 5.5), "the wild curl on top: 6 degrees, period 46"), "sway_braid": ("x_head", (4.6, 26, -4.4), "the red braid: 5 degrees, period 52"), "sway_earrings": ("x_head", (0, 26, 0), "swing 8 degrees, period 30"),
             "x_body": (None, HP, ""), "sway_mantle_low": ("x_body", (0, 23, 3), "the long back feathers lift 5 degrees like a breathing wing, period 90"), "sway_mantle_top": ("x_body", (0, 23.5, 3), "the short back feathers: 3 degrees, 10 ticks before the long ones"),
             "x_arm_r": (None, (-5, 22, 0), ""), "sway_wing_r": ("x_arm_r", (-6, 24, 0), "shoulder feathers rise 6 degrees, all the way up while the bow is drawn"), "x_arm_l": (None, (5, 22, 0), ""), "sway_wing_l": ("x_arm_l", (6, 24, 0), "the same, 12 ticks later"),
             **{f"float_shard_{i}": ("x_body", (0, 20, 0), "a crystal splinter, bobs 1 pixel and turns 2 degrees a tick, period %d" % (60 + 9 * i)) for i in range(3)}}); H = "x_head"
    # ---- the gold in the eyes gives light: one thin plate on the face, only the irises are painted
    a.one(H, [-3, 26, -4], [6, 2, 1], {"front": EYES[look]}, .04, seed=1)
    # ---- hair: a parted fringe that stops above the brows, a long lock beside each cheek, three locks combed back over the crown into a gold clasp
    for i, (p, q, w, t, c) in enumerate((((.7, 32.6, -4.3), (2.3, 29.4, -5.0), 2, "light", 2), ((2.6, 32.6, -4.2), (4.3, 28.6, -5.0), 2, "mid", 2), ((4.3, 32.0, -3.4), (5.2, 25.6, -4.0), 2, "dark", 3))):
        for s in (-1, 1): a.strap(H, (s * p[0], *p[1:]), (s * q[0], q[1] - (s > 0) * (0, .6, .8)[i], q[2]), w, 1, strand(t, i == 0, c, s > 0), (s * (0, .25, .7)[i], 0, -1), seed=i + 2)
    for i, (p, q, w, t) in enumerate((((-2.7, 32.5, -4.4), (-1.5, 33.3, 5.0), 3, "mid"), ((2.7, 32.5, -4.4), (1.5, 33.3, 5.0), 3, "mid"), ((0, 32.8, -4.5), (0, 34.0, 5.2), 3, "light"))): a.strap(H, p, q, w, 1, strand(t), (0, 1, 0), seed=i + 7)
    a.one(H, [-1, 28.9, -4.6], [2, 2, 1], {"front": ["xx", "xx"], "top": ["gg"], "bottom": ["gg"], "left": ["g", "g"], "right": ["g", "g"]}, -.3, [0, 0, 45], [0, 29.9, -4.1], seed=53)
    a.one(H, [-2, 31.2, 4.6], [4, 4, 3], four(lambda w, h: [("gyyg" if w > 3 else "gyg"), "g" * w, ("bggb" if w > 3 else "bgb"), "g" * w], 4, 4, 3, "g"), .15, [-32, 0, 0], [0, 33, 5.6], seed=3)
    R, M = "sway_tail_root", "sway_tail_mid"                                              # the ponytail: single locks of different length in one gust towards their left, away from the bow
    for i, (t, w, pts) in enumerate((("light", (3, 4, 4, 3, 2), [(.2, 33.4, 6.0), (2.0, 36.6, 8.4), (6.4, 36.4, 10.8), (10.2, 32.0, 12.0), (12.2, 26.6, 12.2), (15.8, 23.2, 12.6)]),
                                     ("mid", (3, 4, 3, 2), [(.2, 33.2, 6.2), (2.2, 34.4, 9.2), (6.0, 32.2, 11.2), (8.8, 26.2, 11.8), (11.8, 20.8, 12.2)]),
                                     ("dark", (3, 4, 3, 2), [(0, 32.8, 6.2), (1.4, 32.6, 9.0), (4.2, 28.8, 10.4), (6.0, 23.0, 10.6), (8.0, 17.6, 11.2)]),
                                     ("mid", (2, 3, 2), [(.4, 33.8, 6.0), (3.6, 38.0, 7.8), (9.2, 37.8, 9.8), (14.4, 34.4, 10.8)]))):
        for j in range(len(w)): end = j == len(w) - 1; a.strap(R if j < 2 else M, pts[j], pts[j + 1], w[j], 1 if end else 2, strand(t, j == 1, 4 if end else 0, True), (-.35, .6, 1), over=1.2, seed=20)
    for j, (p, q) in enumerate((((-.6, 33.8, 6.0), (-2.6, 37.4, 7.4)), ((-2.6, 37.4, 7.4), (-6.2, 38.0, 8.6)))): a.strap("sway_curls", p, q, 2, 1, strand("light", False, 3 * j), (0, .4, 1), seed=40)
    br = lambda w, h, d: four(lambda q, b: [("LM" if y // 2 % 2 else "ML")[:q] if y < b - 2 else "g" * q for y in range(b)], w, h, d, "g"); a.strap("sway_braid", (5.0, 26.4, -4.4), (5.2, 19.6, -5.0), 2, 1, br, seed=50)
    for s in (-1, 1): a.one("sway_earrings", [s * 4.6 - .5, 22.6, -.9], [1, 4, 1], four(lambda w, h: ["g", "y", "g", "c"], 1, 4, 1, "g"), -.15, seed=52)
    # ---- the mantle: two rows on each shoulder, two down the back, every feather pointing out and down in one flow. The shoulder rows ride on the arms, so they rise with the drawn bow
    for s, b in ((-1, "sway_wing_r"), (1, "sway_wing_l")):
        for i, (p, q, w, n) in enumerate((((5.8, 23.4, -2.6), (6.9, 16.8, -3.7), 4, (.15, .1, -1)), ((8.3, 23.4, -1.8), (10.6, 15.6, -3.2), 4, (1, .2, -.8)), ((8.3, 23.4, 1.8), (10.6, 15.6, 3.2), 4, (1, .2, .8)), ((5.8, 23.4, 2.6), (6.9, 16.8, 3.9), 4, (.15, .1, 1)))):
            a.strap(b, (s * p[0], *p[1:]), (s * q[0], *q[1:]), w, 1, feather(s < 0, True), (s * n[0], *n[1:]), seed=60)
        for i, (p, q, w, n) in enumerate((((4.8, 25.0, -2.0), (8.4, 19.2, -4.4), 4, (.35, .5, -1)), ((4.4, 25.5, 0), (10.8, 20.6, 0), 5, (1, 1, 0)), ((4.8, 25.0, 2.0), (8.4, 19.2, 4.4), 4, (.35, .5, 1)))):
            a.strap(b, (s * p[0], *p[1:]), (s * q[0], *q[1:]), w, 1, feather(s < 0, calm=True), (s * n[0], *n[1:]), seed=66)
        a.one("x_arm_r" if s < 0 else "x_arm_l", [-8 if s < 0 else 4, 22, -2], [4, 2, 4], "2", .55, seed=64)                                          # a plain gold pad under the feathers closes the gaps
        a.strap("sway_mantle_low", (s * 1.7, 20.4, 3.3), (s * 2.8, 8.6, 5.6), 4, 1, feather(s < 0, True), (0, 0, 1), seed=80); a.strap("sway_mantle_low", (s * 4.4, 20.8, 3.0), (s * 7.6, 10.4, 5.0), 4, 1, feather(s < 0, True), (s * .2, 0, 1), seed=82)
        a.strap("sway_mantle_top", (s * 1.7, 24.4, 3.4), (s * 2.2, 15.6, 5.2), 4, 1, feather(s < 0), (0, 0, 1), seed=85); a.strap("sway_mantle_top", (s * 4.4, 24.4, 2.9), (s * 6.4, 16.6, 4.7), 4, 1, feather(s < 0), (s * .2, 0, 1), seed=86)
    for i, (c, t) in enumerate((((-11.0, 27.6, 1.0), 0), ((12.4, 18.4, -6.4), 0), ((-13.0, 22.4, 6.6), 0))):                       # three crystal splinters of the card, close to the shoulders
        for k, n, dy in ((["98", "87"], 2, 0), (["8"], 1, -2.3)): a.one(f"float_shard_{i}", [c[0] - n / 2, c[1] + dy - n / 2, c[2] - .5], [n, n, 1], sheet(k, 1, "9"), -.1, [0, 0, 45 + t], [c[0], c[1] + dy, c[2]], seed=95)
    return a.save("heavenpiercer_parts")

def armour():
    B = (0, 24, 0); a = Kit({"armorBody": (None, B, ""), "sway_lapel": ("armorBody", (0, 23, -2.5), "white coat edges, 3 degrees, period 70"), "sway_front": ("armorBody", (0, 12, -3), "the three front cloths swing against each other, 4 degrees, periods 58 to 66"),
             "sway_coat": ("armorBody", (0, 12.5, 2.6), "upper lengths of the coat tails, 4 degrees out, period 76"), "sway_coat_end": ("sway_coat", (0, 7, 5), "lower lengths, 8 degrees, 8 ticks later"), "sway_chain": ("armorBody", (-4, 12, -3), "chain, crystal and gold weight swing 9 degrees, period 40"),
             "armorRightArm": (None, (-5, 22, 0), ""), "armorLeftArm": (None, (5, 22, 0), ""), "armorRightBoot": (None, (-2, 12, 0), ""), "armorLeftBoot": (None, (2, 12, 0), "")}); T = "armorBody"
    # ---- chest: one leather strap with a gold stud; the crack of light is a plate of its own so that it stands in the exact middle
    front = [".....nnn", "...nnn..", ".nnn....", "nn......"] + ["........"] * 8
    back = ["nn......", ".nn.....", "..nn....", "...nn...", "....nn..", ".....nn.", "......nn"] + ["........"] * 5; side = ["...."] * 3 + ["...n", ".nn.", "n..."] + ["...."] * 6
    a.one(T, [-4, 12, -2], [8, 12, 4], {"front": front, "back": back, "left": ["...."] * 12, "right": side}, .3, seed=4)
    a.one(T, [-2.5, 14.2, -2.5], [5, 7, 1], {"front": ["..o..", ".ox..", "..xo.", "oxxx.", ".oxxo", "..x..", "..o.."]}, 0, seed=5)
    # ---- white coat edges with a red braid inside, a crystal clasp where they meet the feathers
    for s in (-1, 1): a.strap("sway_lapel", (s * 4.7, 23.4, -2.8), (s * 5.7, 12.8, -3.6), 3, 1, lapel(s < 0), (s * .25, 0, -1), seed=8)
    for s in (-1, 1): a.one(T, [s * 4.6 - 1.5, 21.2, -4.5], [3, 3, 1], four(lambda w, h: [".g.", "gcg", ".g."] if w > 1 else [".", "g", "."], 3, 3, 1, "."), .1, [0, 0, 0], [s * 4.6, 22.7, -4], seed=9)
    # ---- belt, the gold star with its crystal, chain and crystal on their right
    belt = lambda w: ["g" * w, "k" * w, "g" * w]; a.one(T, [-4, 11, -2], [8, 3, 4], {f: belt(8 if f in ("front", "back") else 4) for f in ("front", "back", "left", "right")} | {"top": ["gkkkkkkg"] * 4, "bottom": ["kkkkkkkk"] * 4}, .7, seed=13)
    star = ["..y..", ".yyy.", "yyyyy", ".yyy.", "..y.."]; a.one(T, [-2.5, 9.8, -4.2], [5, 5, 1], {"front": star, "back": star, "left": [".", "g", "y", "g", "."], "right": [".", "g", "y", "g", "."], "top": ["..y.."], "bottom": ["..y.."]}, .1, seed=14)
    a.one(T, [-1, 11.3, -4.9], [2, 2, 1], "c", -.1, [0, 0, 45], [0, 12.3, -4.4], seed=15)
    a.strap("sway_chain", (-3.4, 11.4, -3.9), (-5.0, 5.0, -4.6), 1, 1, lambda w, h, d: four(lambda q, b: ["g" if y % 2 else "b" for y in range(b - 2)] + ["c"] * 2, 1, h, 1, "c"), seed=17, inflate=-.1, lift=1)
    # ---- cloth: red middle with the gold seam, two white fronts, and the coat tails in two lengths, white outside and red inside
    F = "sway_front"; seam = [(2, 6), (1, 7), (2, 7), (3, 7), (2, 8)]; star5 = ((2, 1), (1, 2), (2, 2), (3, 2), (2, 3))
    a.strap(F, (0, 12.0, -3.0), (0, 1.8, -3.7), 5, 1, swap(tail("r", "k", [2, 1, 0, 1, 2], seam)), seed=20)
    for s in (-1, 1): a.strap(F, (s * 3.3, 12.0, -2.7), (s * 5.2, 2.4, -4.0), 4, 1, swap(tail("w", "k", [3, 2, 1, 0] if s < 0 else [0, 1, 2, 3], ((1, 8) if s < 0 else (2, 8), (2, 8) if s < 0 else (1, 8), (1, 7) if s < 0 else (2, 7)))), (s * .35, 0, -1), seed=22 + s, lift=1)
    for i, (x0, x1, x2, w, m, z) in enumerate(((0, .4, 1.6, 6, "r", 0), (-3.6, -6.2, -8.8, 4, "w", -.4), (3.6, 6.4, 9.6, 4, "w", -.4))):
        fr = (x1 * .12, 0, 1); p, q, e = (x0, 12.2, 2.9 + z), (x1, 6.4, 5.2 + z), (x2, 1.6, 8.6 + z); a.strap("sway_coat", p, q, w, 1, lambda w, h, d, m=m: {"front": ["k" * w] * h, "back": [m * w] * h, "left": [m] * h, "right": [m] * h, "top": ["g" * w]}, (0, 0, -1), seed=30 + i, lift=int(m == "w"))
        a.strap("sway_coat_end", q, e, w, 1, tail(m, "r" if m == "w" else "k", [1, 0, 0, 1, 2, 3] if i == 0 else [2, 1, 0, 0] if x2 < 0 else [0, 0, 1, 2], star5 if m == "r" else ()), (0, 0, -1), seed=34 + i, lift=int(m == "w"))
    for s in (-1, 1): a.strap("sway_coat", (s * 4.6, 12.2, .4), (s * 6.6, 3.2, 1.6), 4, 1, tail("r", "k", [0, 1, 1, 0], ((1, 6), (2, 6), (1, 7), (2, 7))), (-s, 0, .1), seed=38)
    # ---- dark bracers with a gold star, boots with a folded gold top
    for s, b in ((-1, "armorRightArm"), (1, "armorLeftArm")):
        a.one(b, [-8 if s < 0 else 4, 14, -2], [4, 5, 4], four(lambda w, h: ["gggg", "kkkk", "kyyk", "kkkk", "gggg"], 4, 5, 4), .4, seed=40)
        c = "armorRightBoot" if s < 0 else "armorLeftBoot"; a.one(c, [-4 if s < 0 else 0, 0, -2], [4, 6, 4], four(lambda w, h: ["gggg", "kggk", "kkkk", "kkkk", "kkkk", "gggg"], 4, 6, 4) | {"bottom": ["bbbb"] * 4}, .4, seed=44)
    return a.save("heavenpiercer_armour"), a

if __name__ == "__main__":
    skin(); p = parts(); q, _ = armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"pixels, {g:.1%}")
    motion = {}
    for f in ("parts", "armour"):
        for b in json.load(open(os.path.join(OUT, f"heavenpiercer_{f}.geo.json")))["minecraft:geometry"][0]["bones"]:
            if b["name"].startswith(("sway_", "float_")): motion[b["name"]] = {"file": f, "cubes": len(b["cubes"])}
    json.dump(motion, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); assert n <= 95, "95 cubes were allowed for this look"; assert g < .05
