"""Shadow Ronin, new look (PREVIEW, not in the mod): skin, hair, mask, shoulder guard, clothes, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (groups.txt). The method (turned strips of cloth and hair) is the Heavenpiercer's."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

EMBER = ["#b81420", "#e8262a", "#ff5a44", "#ff9a78", "#ffd8c0"]                             # the red moon of the card; the glow mask takes this row and nothing else
MATS = {"s": ["#8a5440", "#b07452", "#d89e76", "#efbd96", "#f9d4b2"], "h": ["#130e14", "#1f171e", "#2e222a", "#43323a", "#604648"], "k": ["#18131a", "#271e25", "#382c33", "#4d3e45", "#66545a"],
        "r": ["#3c0b15", "#61101d", "#8a1a26", "#b23030", "#d64c42"], "g": ["#5a391b", "#8c6128", "#bf8b3a", "#e2b85e", "#f8e09a"], "b": ["#8a7663", "#b09d86", "#d2c4aa", "#e9dfc8", "#faf5e6"],
        "w": ["#4b413e", "#6b5d57", "#8b7c72", "#aa9b8e", "#c8bbab"], "q": ["#17090d", "#260e13", "#3b1319", "#5b1c21", "#8c3030"], "e": EMBER}
for l, c in {"D": "#151016", "M": "#251b22", "L": "#3a2a31", "S": "#5a4143", "O": "#52383e",      # hair, flat: dark, middle, light, shine, the warm edge light of the card
             "1": "#8c6128", "2": "#bf8b3a", "3": "#e2b85e", "4": "#f8e09a",                       # flat gold
             "5": "#120a0d", "6": "#34121a", "7": "#5a1c22", "8": "#7a4c22",                       # flat red-black lacquer: gap, plate, shine; old bronze for the rims
             "R": "#a8242a", "P": "#d64c42", "Q": "#61101d",                                       # flat red cord
             "B": "#f4ead2", "C": "#d2c4a6", "N": "#8a7663", "W": "#faf5e6", "V": "#1a1014", "X": EMBER[1], "Y": EMBER[2], "T": "#5f524d", "t": "#8a6a40"}.items(): MATS[l] = [c] * 5       # flat bone, and the dark behind it

# ------------------------------------------------------------------ skin
BROW, LASH, WHITE, IRIS = "#1c1318", "#120b10", "#f4ece0", "#ffd25a"
def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#8a6a2c", IRIS, LASH, "#c9b7ae"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(8):
        for x in range(8):
            if y > 1: F(x, y, ("s", 2 if x in (0, 7) or y == 7 else 3))
            else: F(x, y, ("MLDMMDLM"[x], 2))
            s.px("head", "front", x, y, None, over=True)
    rag = {"right": (7, 8, 7, 6, 5, 5, 7, 8), "left": (8, 7, 5, 5, 6, 7, 8, 7), "back": (8, 8, 7, 8, 8, 7, 8, 8)}                              # hair combed back to the knot, ragged at the neck; the ear stays free
    for f, r in rag.items():
        for x in range(8):
            for y in range(8):
                c = ("MDLMMLDM" if f == "back" else "MLMDMLMD")[x]; hair = y < r[x]; s.px("head", f, x, y, (c, 2) if hair else ("s", 2)); s.px("head", f, x, y, ({"D": "M", "M": "L", "L": "S"}[c], 2) if hair and x % 2 and y < r[x] - 1 else None, over=True)
        if f != "back": ear = 3 if f == "right" else 4; s.px("head", f, ear, 5, ("s", 3)); s.px("head", f, ear, 6, ("s", 1)); s.px("head", f, ear, 5, None, over=True)
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, ("MLMDLMLM"[x], 2)); s.px("head", "top", x, y, None, over=True)
    for (x, y), c in {(0, 2): ("s", 2), (1, 2): ("s", 2), (0, 3): BROW, (1, 3): BROW, (2, 3): BROW, (0, 4): LASH, (1, 4): WHITE, (2, 4): IRIS}.items(): F(x, y, c); F(7 - x, y, c)
    for x in (3, 4): F(x, 6, "#9a5a48"); F(x, 5, ("s", 2 if x == 4 else 3))
    for y in range(3, 8):
        for x in (0, 7): F(x, y, ("M" if y < 7 else "D", 2))                               # hair frames the cheeks, so the jaw is six pixels wide
    F(5, 6, ("s", 1))                                                                   # one corner of the mouth is up: the half smile of the card
    # kimono: dark cloth, a narrow neck, the pale inner collar crossing left over right
    K, KK = "kkkk|kkkkkkkk|kkkk|kkkkkkkk", "kkkk|kkkk|kkkk|kkkk"
    s.strip("body", [K] * 12, seed=11, folds=.2); s.cap("body", "top", ["kkkkkkkk"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    for x, y, c in [(3, 0, ("s", 0)), (4, 0, ("s", 0)), (3, 1, ("s", 1)), (4, 1, ("s", 1)), (2, 0, "w"), (5, 0, "w"), (2, 1, "w"), (5, 1, "w"), (3, 2, "w"), (4, 2, "w"), (3, 3, "w")]: s.px("body", "front", x, y, (c, 3 + (x > 3)) if c == "w" else c)
    N = "....|........|....|........"; s.strip("body", [N] * 9 + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] * 3, over=True, seed=9, lift=1)
    # arms: dark sleeves, wound dark wraps below the elbow with a red cord, bare hands
    for arm, sd in (("arm_r", 5), ("arm_l", 8)):
        s.strip(arm, [KK] * 6 + ["kkkk|kkkk|kkkk|kkkk"] * 4 + ["ssss|ssss|ssss|ssss"] * 2, seed=sd, folds=.2, mirror=False); s.cap(arm, "top", ["kkkk"] * 4, mirror=False); s.cap(arm, "bottom", ["ssss"] * 4, mirror=False)
        for f in ("front", "right", "left", "back"):
            for x in range(4):
                for y in (6, 7, 8, 9): s.px(arm, f, x, y, ("k", 3 if (y + (x + (f in ("left", "back"))) // 2) % 2 else 1))
                s.px(arm, f, x, 10, ("s", 3)); s.px(arm, f, x, 11, ("s", 2 - x % 2))
        s.strip(arm, ["....|....|....|...."] * 6 + ["rrrr|rrrr|rrrr|rrrr"] + ["....|....|....|...."] * 2 + ["kkkk|kkkk|kkkk|kkkk"] + ["....|....|....|...."] * 2, over=True, seed=4, mirror=False, lift=1)
    # hakama legs, pale split-toe socks and straw sandals with red cords
    s.strip("leg_r", [KK] * 8 + ["kkkk|kkkk|kkkk|kkkk", "wwww|wwww|wwww|wwww", "wwww|wrrw|wwww|wwww", "tttt|tttt|tttt|tttt"], seed=6, folds=.3); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["tttt"] * 4)
    M = "....|....|....|...."; s.strip("leg_r", [M] * 9 + ["r..r|r..r|r..r|rrrr", M, "tttt|tttt|tttt|tttt"], over=True, seed=12)
    s.save(os.path.join(OUT, "shadow_ronin.png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]       # the inverse of skin_render.rot
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    def __init__(self, bones): super().__init__(MATS, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
    def set(self, bone, c, down, front):
        """several boxes in one turned frame round the point c (the mask): the returned function takes corner and size in that frame, front = -z"""
        R = euler(frame(down, front)); return lambda o, size, art, inflate=0, **k: self.box(bone, [c[i] + o[i] for i in range(3)], size, art, inflate, R, list(c), mirror=False, **k)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv, _) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); hot = {tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in EMBER}; g = Image.new("RGBA", self.img.size); n = t = 0
        for y in range(128):
            for x in range(128):
                p = self.img.getpixel((x, y)); t += p[3] > 0
                if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
        g.save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), n, t

def four(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
def sheet(rows, d, top=None, back=None):
    """a thin piece from its front picture: the back is the mirror image (or its own picture), each edge follows the first / last pixel of the row"""
    return {"front": rows, "back": back or [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": ["".join("." if c == "." else top for c in rows[0])] * d} if top else {})
TONE = {"dark": "DMD", "mid": "MLM", "light": "LSL"}
def strand(tone="mid", shine=False, cut=0, flip=False, rim=False):
    """one lock of hair: a lighter middle between darker edges; cut = ends in a point, that many pixels long; rim = the warm light on one edge"""
    e, c, _ = TONE[tone]
    def fn(a, b):
        R = [[(c if a < 3 and x == 0 or 0 < x < a - 1 else e) for x in range(a)] for y in range(b)]
        if shine:
            for x in range(a): R[1 + x % 2][x] = R[min(b - 1, 2 + x % 2)][x] = "S"
        if rim:
            for y in range(b * 2 // 3, b): R[y][0] = "O"
        for x in range(a):
            for y in range(b - min(b - 1, round(cut * x / max(1, a - 1))), b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, e)
def cloth(m, inn, miss=(0,), edge=None, marks=(), flip=False):
    """hanging cloth, seen side m, lining inn, torn hem: miss = how many pixels each column is short; edge = the last pixel; marks = (x, y from the hem, letter) on the seen side"""
    def fn(w, h, d):
        def f(q, side):
            R = [[q] * w for _ in range(h)]
            for x, y, l in (marks if side else ()):
                if x < w and 0 <= h - 1 - y: R[h - 1 - y][x] = l
            for x in range(w):
                z = h - 1 - miss[x % len(miss)]
                if edge: R[z][x] = edge
                for y in range(z + 1, h): R[y][x] = "."
            return ["".join(r) for r in R]
        out, lin = f(m, True), [r[::-1] for r in f(inn, False)]; a = sheet(out, d, m, lin); return a if not flip else a | {"front": [r[::-1] for r in lin], "back": [r[::-1] for r in out]}
    return fn
def cord(w, h, d): return four(lambda p, n: [("RR" if y % 3 else "QR")[:p] if p > 1 else "RRQ"[y % 3] for y in range(n)], w, h, d, "R")       # a twisted cord: one dark notch every third row
def tassel(w, h, d): return four(lambda p, n: (["RR"[:p], "42"[:p], "PR"[:p]] + ["RQ"[:p]] * n)[:n], w, h, d, "R")

def parts():
    HP = (0, 24, 0); H, R, E = "x_head", "sway_topknot", "sway_topknot_end"
    a = Kit({H: (None, HP, ""), R: (H, (0, 33.6, 4.2), ""), E: (R, (-1.6, 36.8, 9.4), ""), "sway_locks": (H, (0, 31, -4), ""), "sway_tassel": (H, (-5, 30, 2), ""), "x_body": (None, HP, "")})
    # ---- hair: combed back over the crown in three flat locks, a rough fringe that parts over the eyes, one thin strand on the nose line, long side locks
    for p, q, w, t in (((-2.7, 32.5, -4.4), (-1.3, 33.0, 3.6), 3, "mid"), ((2.7, 32.5, -4.4), (1.3, 33.0, 3.6), 3, "mid"), ((0, 32.8, -4.5), (0, 33.6, 3.8), 3, "light")): a.strap(H, p, q, w, 1, strand(t, t == "light"), (0, 1, 0), seed=7)
    a.strap(H, (.2, 32.7, -4.5), (.7, 29.9, -5.0), 1, 1, strand("mid"), seed=1)
    a.strap(H, (-1.3, 32.8, -4.3), (-3.0, 29.8, -5.0), 2, 1, strand("light", cut=2), (-.1, 0, -1), seed=2); a.strap(H, (-3.6, 32.4, -4.0), (-4.7, 27.4, -4.5), 2, 1, strand("mid", cut=2, rim=True), (-.5, 0, -1), seed=3)
    a.strap(H, (1.6, 32.8, -4.3), (2.6, 30.0, -5.0), 2, 1, strand("light", cut=2, flip=True), (.1, 0, -1), seed=4)
    a.strap("sway_locks", (-4.4, 30.6, -3.1), (-5.1, 23.6, -4.0), 2, 1, strand("dark", cut=4, rim=True), (-.8, 0, -1), seed=5); a.strap("sway_locks", (4.4, 28.4, -3.3), (4.9, 23.4, -4.0), 2, 1, strand("dark", cut=4, flip=True, rim=True), (.8, 0, -1), seed=6)
    for p, q, w, t in (((-2.6, 27.6, 4.3), (-3.6, 22.8, 5.6), 3, "mid"), ((2.6, 27.8, 4.3), (3.4, 23.2, 5.4), 3, "dark"), ((0, 28.2, 4.5), (-.4, 22.4, 5.6), 3, "dark")): a.strap(H, p, q, w, 1, strand(t, cut=4, flip=p[0] > 0), (0, 0, 1), seed=8)
    # ---- the red cord round the head and the wound tie that holds the knot
    ring = ["RRQRRQRRQ"]; a.one(H, [-4.5, 30.8, -4.5], [9, 1, 9], {f: ring for f in ("front", "back", "left", "right")} | {"top": ["Q" * 9] * 9, "bottom": ["Q" * 9] * 9}, .12, [-9, 0, 0], [0, 31, 0], seed=9)
    a.one(H, [-1.5, 32.6, 2.9], [3, 3, 3], {f: ["MLM", "RPR", "QRQ"] for f in ("front", "back", "left", "right")} | {"top": ["DMD"] * 3}, .35, [-32, 0, 0], [0, 33, 4.4], seed=10)
    # ---- the topknot: one rough tail out of the red tie. Four curved locks sweep the same way (up, back, to their right, as the wind on the card) and fall; two short ends stick up from the tie
    T0 = np.array((0, 34.2, 4.6)); L = lambda b, p, q, w, d, art, fr, sd: a.strap(b, T0 + p, T0 + q, w, d, art, fr, over=.8, seed=sd)
    L(R, (0, -.2, -.4), (-1.0, 2.6, 2.4), 4, 4, strand("mid"), (0, -.4, 1), 20)                 # the bound root
    for i, (p, m, q, w, t) in enumerate((((-.4, 1.8, .6), (-2.8, 4.8, 4.0), (-7.0, 4.2, 7.6), 4, "light"), ((-.8, .8, 1.0), (-3.6, 2.2, 5.0), (-7.4, -1.6, 8.0), 4, "mid"), ((.3, 1.2, 1.4), (-.6, 2.8, 5.8), (-2.8, -.6, 10.0), 4, "mid"), ((.7, .2, 1.4), (.9, .8, 4.8), (-.6, -3.4, 8.8), 4, "dark"))):
        L(R, p, m, w, 2, strand(t, i in (0, 2)), (-.2, 1, -.3), 21 + i); L(E, m, q, w, 1, strand(t, cut=5, flip=i == 3, rim=i in (0, 2)), (-.2, 1, .4), 31 + i)
    L(R, (-.6, 1.6, .2), (-1.6, 5.4, 1.4), 2, 1, strand("dark", cut=2), (0, -.4, 1), 40); L(R, (.9, 1.2, .4), (2.3, 4.2, 2.0), 2, 1, strand("mid", cut=2, flip=True), (0, -.4, 1), 41)
    # ---- the knot and tassel behind their right ear
    a.one("sway_tassel", [-6.1, 28.2, .8], [1, 3, 3], {f: ["R.R", ".3.", "R.R"] for f in ("left", "right")} | {f: ["R", "3", "R"] for f in ("front", "back")} | {"top": ["R"] * 3, "bottom": ["R"] * 3}, .1, seed=40)
    a.strap("sway_tassel", (-5.7, 28.6, 2.4), (-6.7, 21.4, 4.4), 2, 1, tassel, (-1, 0, .2), seed=41)
    # ---- the broken demon mask, pushed round to the left SIDE of the head, clear of the face: one half of a face with a horn stump, an angry brow, a dark eye, fangs, a red crack, and the outer half broken away
    m = a.set(H, (5.8, 31.9, -2.7), (.14, -1, .06), (.74, .14, -.67))
    m([-3, -4, -1], [6, 8, 1], sheet([".BRBB.", "BBRBBB", "BBRRBC", "BVVVBN", "BBVXV.", "CBBBC.", "BBBCBN", ".CBBN."], 1, "B", [".NNNN.", "NNNNNN", "NNNNNN", "NNNNNN", ".NNNNN", ".NNNNN", "NNNNNN", ".NNNN."]), .05, seed=50)
    m([-3.1, .7, -2], [5, 1, 1], sheet(["WBRBC"], 1, "B"), -.05, seed=51)                                       # brow
    m([-2.6, -5.6, -1.9], [5, 3, 1], sheet(["BBBBC", "WVWVW", "W.V.W"], 1, "B"), .05, seed=52)            # upper jaw with fangs
    m([-3, -3, 0], [1, 6, 3], {"right": ["BBC", "BCC", "BBC", "BCN", "BC.", "C.."], "left": ["NNN"] * 4 + ["NN.", "N.."], "top": ["B"] * 3, "back": ["N"] * 4 + ["."] * 2}, .05, seed=53)       # it wraps round the temple
    m([-1.9, 2.7, -2.1], [2, 2, 2], {f: ["BC", "BB"] for f in ("front", "left", "right", "back")} | {"top": ["CB"] * 2}, .1, seed=54); m([-.9, 4.2, -1.3], [1, 2, 1], {f: ["W", "B"] for f in ("front", "left", "right", "back")} | {"top": ["W"]}, .15, seed=55)      # horn stump
    return a.save("shadow_ronin_parts")

def lame(i):
    """one plate of the shoulder guard: black-red lacquer with a soft shine, red lacing above, a thin gold rim below; a gold flower runs over the middle plates"""
    flower = {1: ["........", "........", "...22...", "..2332.."], 2: ["..2332..", ".234432.", "..2332..", "........"]}.get(i, ["........"] * 4); rim = "3" if i == 3 else "2"
    def face(w):
        R = [["6"] * w, ["6"] * w, ["7" if x % 4 == 1 else "6" for x in range(w)], [rim] * w]
        if w == 8:
            for y in (0, 1): R[y][1] = R[y][6] = "R"
            for y in range(4):
                for x in range(8): R[y][x] = flower[y][x] if flower[y][x] != "." else R[y][x]
        else: R[1][1] = "R"
        return ["".join(r) for r in R]
    return {"left": face(8), "right": ["55555555"] * 4, "front": face(3), "back": face(3), "top": ["667"] * 8 if i else ["222"] + ["672"] * 6 + ["222"], "bottom": ["555"] * 8}

def armour():
    B = (0, 24, 0); T = "armorBody"
    a = Kit({T: (None, B, ""), "sway_chest_tassel": (T, (2.9, 18.4, -3.3), ""), "sway_obi": (T, (0, 11, -3.4), ""), "sway_coat": (T, (0, 13, 2.8), ""), "sway_coat_end": ("sway_coat", (0, 7.6, 5), ""),
             "sway_shadow": (T, (-3.2, 13, 2.8), ""), "sway_shadow_end": ("sway_shadow", (-7.4, 7.8, 9.8), ""), "sway_sageo": (T, (7.6, 11.6, .6), ""),
             "armorRightArm": (None, (-5, 22, 0), ""), "sway_sleeve_r": ("armorRightArm", (-6, 18, 0), ""), "armorLeftArm": (None, (5, 22, 0), ""), "armorRightLeg": (None, (-2, 12, 0), ""), "armorLeftLeg": (None, (2, 12, 0), "")})
    # ---- chest: the outer coat lies open over the kimono, the thick red cord runs from their left shoulder to the right hip, in front and over the back; on the back the red moon behind grass
    front = ["kQw..wQk", "kkQw.wQk", "kkQwwQkk", "kkQwQkkk", "kkQQkkkk", "kQQkkkkk"] + ["kQkkkkkk"] * 6
    back = ["k" * 8] * 3 + ["kkRRRRkk", "kRRRRR2k", "kRRR22Rk", "kRR2RRRk", "kR2RRRRk", "k2RRRRkk", "2kkkkkkk"] + ["k" * 8] * 2
    a.one(T, [-4, 12, -2], [8, 12, 4], {"front": front, "back": back, "left": ["kkkk"] * 12, "right": ["kkkk"] * 12, "top": ["kk....kk"] * 4}, .4, seed=4)
    a.strap(T, (4.6, 23.2, -2.7), (-4.6, 14.0, -3.0), 1, 1, cord, seed=3)
    a.one(T, [.4, 18.2, -3.6], [5, 5, 1], sheet([".PRP.", "R.R.R", "PR3RP", "R.R.R", ".PRP."], 1, "R"), .1, seed=5)
    a.strap("sway_chest_tassel", (2.9, 18.4, -3.3), (3.1, 14.4, -3.9), 2, 1, tassel, seed=6)
    # ---- sash: grey-brown linen in folds, its knot, and in front the netsuke of the red moon, the one thing on them that gives light
    a.one(T, [-4, 11, -2], [8, 3, 4], four(lambda p, n: ["w" * p, ("wwTT" * 2)[:p], ("Twww" * 2)[:p]], 8, 3, 4, "w"), .95, seed=13, lift=1)
    a.one(T, [-2.9, 10.6, -4.2], [5, 5, 1], sheet([".232.", "2XYX3", "3RXY2", "2RRX3", ".323."], 1, "2"), .1, seed=14)
    a.one(T, [1.9, 11.2, -4.2], [3, 3, 2], four(lambda p, n: ["w" * p, "wTw"[:p], "w" * p], 3, 3, 2, "w"), .1, [0, 0, 18], [3.4, 12.7, -3], seed=15, lift=1)
    for p, q, w, m, ms, f in (((2.2, 11.4, -3.7), (3.6, 1.8, -5.0), 3, "w", (0, 1, 3), .2), ((3.6, 11.4, -3.4), (6.0, 4.0, -4.6), 2, "w", (2, 0), .5), ((-.8, 11.0, -3.9), (-2.4, 2.2, -5.4), 3, "r", (3, 1, 0), -.2)): a.strap("sway_obi", p, q, w, 1, cloth(m, "k", ms, marks=((1, 2, "T"), (1, 3, "T"), (0, 5, "T")) if m == "w" else ()), (f, 0, -1), seed=16)
    # ---- the torn coat: three long tails at the back in two lengths, black outside, dark red inside, the pampas pattern of the card in dull gold near the hem
    G = ((1, 8, "2"), (1, 7, "1"), (1, 6, "1"), (2, 6, "1"), (2, 7, "2"))
    for i, (x0, x1, x2, w, ms) in enumerate(((0, .2, -.6, 6, (2, 0, 1, 4, 1, 3)), (-3.7, -5.6, -7.8, 4, (5, 2, 0, 1)), (3.7, 5.8, 7.4, 4, (1, 0, 3, 2)))):
        fr = (x1 * .12, 0, 1); z = .5 * (i == 0); p, q, e = (x0, 13.4, 3.0 + z), (x1, 7.4, 4.6 + z), (x2, .8, 7.4 + z)
        a.strap("sway_coat", p, q, w, 1, cloth("k", "r"), fr, seed=30 + i, over=.3); a.strap("sway_coat_end", q, e, w, 1, cloth("k", "r", ms, "r", G if i else ()), fr, seed=34 + i, over=1)
    # ---- the shadow: a long torn black-red scarf from the sash, that drifts by itself round their right side
    pts = [(-3.4, 13.2, 3.2), (-5.4, 10.0, 6.2), (-7.4, 7.8, 9.8), (-9.4, 5.2, 13.0), (-12.0, 4.2, 16.8)]
    def rag(i):                                                                      # black with one red border that is torn away in places
        def fn(w, h, d):
            R = [["k"] * (w - 1) + ["r"] for _ in range(h)]
            for y in range(h):
                if y % 4 == 2: R[y][-2] = "r"
            if i == 3:
                for x in range(w):
                    for y in range(h - (3, 0, 1, 3, 4)[x % 5], h): R[y][x] = "."
            R = ["".join(r) for r in R]; return sheet(R, d, "k")
        return fn
    for i, w in enumerate((3, 4, 3, 2)): a.strap("sway_shadow" if i < 2 else "sway_shadow_end", pts[i], pts[i + 1], w, 1, rag(i), (0, .5, 1), over=1.0, seed=50 + i)
    # ---- the sheath through the sash at the left hip, curved, black lacquer with gold mouth and tip; their left hand rests on it
    lac = lambda tip: lambda w, h, d: four(lambda p, n: ["67"] * (n - 2 * tip) + ["32"] * 2 * tip, w, h, d, "5" if not tip else "2")
    S = [np.array((6.5, 12.3, -6.6))]                                                       # five short pieces, each turned 4.5 degrees further: one clean, gentle curve; it runs through the left fist
    for i in range(5): t = math.radians(2 + 4.5 * i); S.append(S[-1] + 4.2 * np.array((.05, -math.sin(t), math.cos(t))))
    for i in range(5): a.strap(T, S[i], S[i + 1], 2, 2, lac(0) if i < 4 else lac(1), (0, 1, 0), over=.6, inflate=-.1, seed=60)
    a.strap(T, S[0] - (0, 0, .3), S[0] + (0, -.05, 1.6), 3, 3, lambda w, h, d: four(lambda p, n: ["232"] * n, w, h, d) | {"top": ["222", "252", "252"], "bottom": ["666"] * 3}, (0, 1, 0), over=0, inflate=-.28, seed=61)      # gold mouth with the slot for the blade
    a.strap("sway_sageo", (7.6, 11.6, .6), (8.2, 5.4, 2.0), 1, 1, cord, (1, 0, 0), seed=62)
    # ---- right arm: a wide torn sleeve, red inside, with the gold grass on its hem. left arm: four lacquer plates, each further out than the one above
    hem = lambda p, n: ["k" * p, "kk2kkk"[:p], "1k2k1k"[:p], "rrrrrr"[:p]]; pad = lambda p, n: ["k" * p] * n
    a.one("armorRightArm", [-8, 18, -2], [4, 6, 4], four(pad, 4, 6, 4, "k"), .5, seed=40)
    a.one("sway_sleeve_r", [-9.3, 15.6, -3], [6, 4, 6], four(hem, 6, 4, 6) | {"top": ["kkkkkk"] * 6, "bottom": ["rrrrrr"] * 6}, .1, seed=41)
    a.one("armorLeftArm", [3.3, 15.4, -3], [6, 4, 6], four(hem, 6, 4, 6) | {"top": ["kkkkkk"] * 6, "bottom": ["rrrrrr"] * 6}, .05, seed=42)
    for i in range(4): x = 5.4 + .6 * i; y = 24.4 - 3.05 * i; a.one("armorLeftArm", [x, y - 2, -4], [3, 4, 8], lame(i), .1, [0, 0, -20], [x + 1.5, y + 2, 0], seed=70 + i)          # each plate hangs out over the next, so every gold rim shows
    # ---- wide pleated hakama: they ride on the legs
    pl = lambda p, n: ["".join("kk5"[(x + 1) % 3] for x in range(p))] * n
    def low(p, n): R = [list(r) for r in pl(p, n)]; R[-1] = ["r" if x % 3 else "." for x in range(p)]; R[-2] = ["r" if x % 3 == 0 else c for x, c in enumerate(R[-2])]; return ["".join(r) for r in R]
    for s, b in ((-1, "armorRightLeg"), (1, "armorLeftLeg")):
        a.one(b, [-4.4 if s < 0 else .4, 4.6, -2.5], [4, 7, 5], four(pl, 4, 7, 5), .32, seed=80); a.one(b, [-5.3 if s < 0 else .3, 1.6, -3], [5, 5, 6], four(low, 5, 5, 6) | {"top": ["kkkkk"] * 6}, .12, seed=81)
    return a.save("shadow_ronin_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"pixels, {g:.1%}"); assert n <= 75, "75 cubes are allowed"; assert g < .05
