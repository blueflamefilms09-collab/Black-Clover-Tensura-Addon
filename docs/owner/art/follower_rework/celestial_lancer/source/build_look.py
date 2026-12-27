"""Celestial Lancer, new look (PREVIEW, not in the mod): skin, hair, ear wings, armour, skirt, ribbons, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (groups.txt, ../model/moving_groups.json). The turned-cube helpers follow ../../heavenpiercer/source/build_look.py."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

GEM = ["#4f6ee0", "#7f9cf4", "#a9c2ff", "#dce8ff", "#ffffff"]                            # the sapphires: the glow mask takes GEM[1:4] and nothing else
MATS = {"s": ["#c98f7c", "#e2b09a", "#f4cdb6", "#fbdfcb", "#fff0e0"], "h": ["#9c3f58", "#c65a70", "#e67e8c", "#f7a2a6", "#ffcdc6"], "w": ["#a598b8", "#cbc0d8", "#e8e1ec", "#f8f5f8", "#ffffff"],
        "l": ["#bfaebb", "#dccfd6", "#eee5e8", "#f8f3f3", "#fffdfb"], "g": ["#7c4a1c", "#b57a28", "#e0a93e", "#f8d470", "#fff3bd"], "b": ["#171d52", "#222e7c", "#2f42a8", "#4560cc", "#6a86e6"], "k": ["#241a2c", "#372a3c", "#4c3b4e", "#665062", "#83697a"], "c": GEM}
FLAT = {"1": "#9c3f58", "2": "#c65a70", "3": "#e67e8c", "4": "#f7a2a6", "5": "#ffcdc6",                     # hair, dark to shine
        "V": "#ffffff", "v": "#eef0fb", "u": "#cdd2f0", "r": "#f6d3e2", "q": "#c4e6f4",                     # crystal feather: edge, body, vein, the rose and water-blue sheen of the card
        "W": "#ffffff", "x": "#f8f5f8", "y": "#e8e1ec", "z": "#cbc0d8", "o": "#a598b8",                     # white cloth and plate, flat
        "G": "#f8d470", "H": "#e0a93e", "I": "#b57a28", "B": "#2f42a8", "N": "#222e7c", "M": "#4560cc", "D": "#171d52", "C": GEM[2], "E": GEM[3], "F": GEM[1]}
MATS |= {k: [c] * 5 for k, c in FLAT.items()}

# ------------------------------------------------------------------ skin
EYE = {(1, 3): "L", (2, 3): "L", (1, 4): "#ffffff", (2, 4): "#cf5748", (1, 5): "#ffffff", (2, 5): "#ffa868", (1, 6): "#ffb9aa"}
FACES = {                                                                             # what lies on the clean face; one half of the eyes, mirrored; compared in faces.py
    "A": (EYE, {(2, 6): "#a83a48", (3, 7): "#a83a48", (3, 6): "#ffffff"}),                 # a wide laugh with teeth
    "B": (EYE, {(2, 6): "#c06a66", (3, 7): "#a83a48"}),                                    # a smiling line
    "C": (EYE, {(2, 6): "#a83a48", (3, 7): "#a83a48", (3, 6): "#e8808a"}),                 # an open laugh, the tongue in it
    "D": (EYE, {(3, 6): "#a83a48", (3, 7): "#f08a86"})}                                    # a small open mouth
FACE = "B"
def skin(look=FACE):
    s = Skin(MATS, slim=True); paint_head(s, "noelle", "#b8584a", "#ffb27c", "#5a1f34", "#d8c6d2"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(8):                                                                   # clean open face; the hat layer keeps only a short fringe and the temples
        for x in range(8):
            if y > 2: s.px("head", "front", x, y, None, over=True)
            if y > 1: F(x, y, ("s", 2 if x in (0, 7) or y == 2 else 3))
    for x, y in ((0, 3), (7, 3), (0, 4), (7, 4)): s.px("head", "front", x, y, ("h", 1), over=True); F(x, y, ("h", 1))
    for half in FACES[look]:                                                             # wide, happy eyes, a blush, a laughing mouth
        for (x, y), c in half.items(): c = "#5a1f34" if c == "L" else c; F(x, y, c); F(7 - x, y, c)
    # body: white bodice, gold seams, a dark band at the neck; the armour lies over it
    s.strip("body", ["kkkk|kkkwwkkk|kkkk|kkkkkkkk"] + ["wwww|wwwwwwww|wwww|wwwwwwww"] * 8 + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] + ["wwww|wwwwwwww|wwww|wwwwwwww"] * 2, seed=11, folds=.12); s.cap("body", "top", ["kkkkkkkk"] * 4); s.cap("body", "bottom", ["wwwwwwww"] * 4)
    s.strip("body", ["....|gg....gg|....|gg....gg", "....|.gg..gg.|....|.g....g."] + ["g...|...gg...|...g|...gg..."] * 2 + ["....|........|....|........"] * 8, over=True, seed=9)
    # arms: white sleeve of cloth, white glove; legs: white leggings, a gold garter with a dark strap on their right thigh only, white boots with a gold sole
    s.strip("arm_r", ["wwww|www|wwww|www"] * 5 + ["kkkk|kkk|kkkk|kkk"] + ["wwww|www|wwww|www"] * 4 + ["llll|lll|llll|lll"] * 2, seed=5, folds=.12); s.cap("arm_r", "top", ["www"] * 4); s.cap("arm_r", "bottom", ["lll"] * 4)
    s.strip("arm_r", ["....|...|....|..."] * 9 + ["gggg|ggg|gggg|ggg"] + ["....|...|....|..."] * 2, over=True, seed=4)
    s.strip("leg_r", ["llll|llll|llll|llll"] * 6 + ["wwww|wwww|wwww|wwww"] * 5 + ["gggg|gggg|gggg|gggg"], seed=6, folds=.10); s.cap("leg_r", "top", ["llll"] * 4); s.cap("leg_r", "bottom", ["gggg"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 3 + ["kkkk|kggk|kkkk|kkkk"] + ["....|....|....|...."] * 8, over=True, seed=12, mirror=False)
    s.save(os.path.join(OUT, "celestial_lancer.png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]       # the inverse of skin_render.rot
def frame(down, front): y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    def __init__(self, bones): super().__init__(MATS, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, inflate=0, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), inflate, euler(frame(q - p, front)), list(p), mirror=False, **k)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); hot = {tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in GEM[1:4]}; g = Image.new("RGBA", self.img.size); n = t = 0
        for y in range(128):
            for x in range(128):
                p = self.img.getpixel((x, y)); t += p[3] > 0
                if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
        g.save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), n, t
def sheet(rows, d, top=None, back=None):
    """a thin piece from its front picture: the back is the mirror image (or its own picture), each edge follows the first / last pixel of the row, so points are clean"""
    return {"front": rows, "back": [r[::-1] for r in (back or rows)], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * len(rows[0])] * d, "bottom": ["".join("." if c == "." else top for c in rows[-1])] * d} if top else {})
def ring4(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})

TONE = {"dark": "121", "mid": "232", "light": "343"}
def lock(tone="mid", shine=False, cut=0, flip=False):
    """one lock of hair: a lighter middle between two darker edges; shine = a short light band where the lock bends; cut = pixels of the slanted tip"""
    e, c, _ = TONE[tone]
    def fn(a, b):
        R = [[(c if a < 3 and x == 0 or 0 < x < a - 1 else e) for x in range(a)] for _ in range(b)]
        if shine:
            for x in range(a):
                for y in (1 + x % 2, 2 + x % 2): R[min(b - 1, y)][x] = str(min(5, int(R[min(b - 1, y)][x]) + 1))
        for x in range(a):
            for y in range(b - min(b - 1, round(cut * x / max(1, a - 1))), b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, e)
def plume(flip=False, tint="r"):
    """a crystal feather: gold root, bright leading edge, a lilac vein, a sheen of rose or water blue, a leaf point"""
    def fn(a, b):
        R = [["V" if x == 0 else "u" if x == a - 1 else ("v" if (y + x) % 5 else tint) for x in range(a)] for y in range(b)]; R[0] = ["G"] * a; miss = {2: (0, 3), 3: (0, 2, 5)}[a]
        for x in range(a):
            for y in range(b - miss[x], b): R[y][x] = "."
            R[b - 1 - miss[x]][x] = tint
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, "G")
def parts():
    HP = (0, 24, 0); a = Kit({"x_head": (None, HP), "sway_back": ("x_head", (0, 31, 4.4)), "sway_wind": ("x_head", (-4.6, 29.5, 1.5)), "sway_ahoge": ("x_head", (.4, 33, -1)), "sway_wing_r": ("x_head", (-5.6, 30, -1)), "sway_wing_l": ("x_head", (5.6, 30, -1))}); H = "x_head"
    # ---- crown: three broad locks combed back; a fringe parted over their left eye that ends above the lashes
    for i, (x, y, t) in enumerate(((-2.9, 32.6, "mid"), (0, 33.0, "light"), (2.9, 32.6, "mid"))): a.strap(H, (x, y, -4.8), (x * 1.05, y + .1, 4.9), 3, 1, lock(t, True), (x * .12, 1, 0), seed=i)
    for i, (p, q, w, t, c, f) in enumerate((((-.6, 32.9, -4.7), (-1.7, 29.1, -5.0), 2, "light", 2, False), ((1.4, 32.9, -4.7), (1.9, 29.4, -5.0), 2, "mid", 2, True), ((-2.6, 32.7, -4.6), (-3.8, 28.4, -4.9), 2, "mid", 2, False), ((3.0, 32.7, -4.6), (3.9, 28.4, -4.9), 2, "light", 2, True))): a.strap(H, p, q, w, 1, lock(t, False, c, f), (0, 0, -1), seed=i + 4)
    # ---- the bob: cheek locks, two falls over each ear and three behind, every end flicks outward at the jaw
    for s in (-1, 1):
        f = s > 0; a.strap(H, (s * 4.5, 31.8, -3.7), (s * 4.9, 24.4, -4.5), 2, 1, lock("light", True, 3, f), (s * .5, 0, -1), seed=9)
        a.strap(H, (s * 4.5, 32.6, -1.7), (s * 6.0, 26.4, -2.2), 3, 1, lock("light", True), (s, .2, 0), seed=10); a.strap(H, (s * 5.9, 27.0, -2.3), (s * 8.4, 24.9, -3.0), 3, 1, lock("light", False, 2, f), (s, 1.4, 0), seed=11)
        a.strap(H, (s * 4.5, 32.6, 1.8), (s * 6.0, 26.0, 2.0), 4, 1, lock("mid", True), (s, .2, 0), seed=12); a.strap(H, (s * 5.9, 26.6, 2.2), (s * 8.0, 24.4, 3.4), 4, 1, lock("light", False, 2, not f), (s, 1.4, 0), seed=13)
        a.strap("sway_back", (s * 2.9, 32.6, 4.5), (s * 3.4, 25.6, 6.0), 4, 1, lock("mid", True), (0, .1, 1), seed=14); a.strap("sway_back", (s * 3.3, 26.2, 5.8), (s * 4.6, 23.0, 8.4), 4, 1, lock("light", False, 3, f), (0, 1, 1), seed=15)
    a.strap("sway_back", (0, 32.9, 4.8), (0, 23.4, 6.8), 3, 1, lock("light", True, 2), (0, .1, 1), seed=16)
    # ---- wind: loose locks blown out to their right, as on the card, and one curl on top
    for p, q, w, t, c in (((-4.8, 30.0, 2.4), (-9.6, 27.8, 4.0), 3, "mid", 0), ((-9.2, 27.8, 4.0), (-14.0, 29.4, 5.0), 2, "light", 3), ((-5.6, 27.2, 3.4), (-11.4, 25.4, 6.0), 2, "light", 3)): a.strap("sway_wind", p, q, w, 1, lock(t, c == 0, c), (0, .5, -1), seed=20, over=1)
    for p, q, c in (((.4, 32.8, -1.6), (-1.6, 35.8, -2.2), 0), ((-1.4, 35.6, -2.2), (-4.8, 35.4, -2.8), 0)): a.strap("sway_ahoge", p, q, 1, 1, lock("light"), (0, .3, -1), seed=24)
    # ---- the gold diadem over the hair, a sapphire kite in the middle
    for s in (-1, 1): a.strap(H, (0, 30.6, -5.7), (s * 5.7, 31.5, -4.2), 1, 1, lambda w, h, d: ring4(lambda q, b: [("G" if y % 2 else "H") * q for y in range(b)], w, h, d, "G"), (0, 0, -1), seed=26)
    a.one(H, [-1.5, 29.4, -6.3], [3, 4, 1], sheet([".G.", "GEG", "GFG", ".H."], 1), 0, seed=27)
    # ---- wings of cut crystal at the temples: a gold sun with a sapphire, three feathers up and back
    for s, b in ((-1, "sway_wing_r"), (1, "sway_wing_l")):
        for i, (o, q, w, t) in enumerate((((5.6, 31.4, -1.8), (8.0, 42.0, 1.4), 3, "r"), ((6.3, 31.0, -1.4), (11.2, 40.0, 2.2), 3, "q"), ((6.7, 30.4, -1.0), (13.0, 36.6, 2.8), 3, "r"), ((6.6, 29.8, -.6), (11.6, 32.8, 2.6), 2, "q"))): a.strap(b, (s * o[0], *o[1:]), (s * q[0], *q[1:]), w, 1, plume(s > 0, t), (s * .3, 0, -1), seed=30)
        a.one(b, [s * 6.1 - 1.5, 28.6, -2.8], [3, 3, 1], sheet([".G.", "GEG", ".H."], 1), .1, [0, s * -20, 0], [s * 6.1, 30, -2.3], seed=31)
    return a.save("celestial_lancer_parts")

def hem(m, miss, line="G", under=None, vein=()):
    """hanging cloth: folds in three flat tones, a gold hem that follows the cut of the edge; vein = pixels of gold drawing; under = the lining"""
    folds = {"w": "xyWxzyxW", "b": "BNBMBNBB"}
    def fn(a, b, q, v):
        R = [[folds[q][x % 8] for x in range(a)] for _ in range(b)]
        for x in range(a):
            e = b - 1 - miss[x % len(miss)]; R[e][x] = line
            for y in range(e + 1, b): R[y][x] = "."
        for x, y in v:
            if x < a and 0 <= b + y < b and R[b + y][x] not in ".": R[b + y][x] = "G"
        return ["".join(r) for r in R]
    return lambda w, h, d: sheet(fn(w, h, m, vein), d, line if m == "w" else "N", fn(w, h, under or m, ()))
def plate(rows): return lambda w, h, d: sheet(rows, d, "G")
def armour():
    B = (0, 24, 0); a = Kit({"armorBody": (None, B), "sway_skirt": ("armorBody", (0, 12, 0)), "sway_charm": ("armorBody", (-1.5, 11.4, -4.3)), "sway_ribbon_l": ("armorBody", (3.8, 22.6, 3)), "sway_ribbon_l_end": ("sway_ribbon_l", (13.4, 20.6, 7.6)), "sway_ribbon_r": ("armorBody", (-3, 13.2, 3.6)), "sway_ribbon_r_end": ("sway_ribbon_r", (-12.6, 13.6, 8.4)),
             "armorRightArm": (None, (-5, 22, 0)), "armorLeftArm": (None, (5, 22, 0)), "armorRightLeg": (None, (-2, 12, 0)), "armorLeftLeg": (None, (2, 12, 0)), "armorRightBoot": (None, (-2, 12, 0)), "armorLeftBoot": (None, (2, 12, 0))}); T = "armorBody"
    # ---- cuirass: a white shell with gold seams; over the chest a raised plate with the gold V of the card, blue cloth showing at the sides
    front = ["xG....Gx", "xxG..Gxx", "BxxGGxxB", "BxxxxxxB", "yxxxxxxy", "yxxxxxxy", "yGxxxxGy", "yxGxxGxy", "yxyGGyxy", "yxyBByxy", "yxyBByxy", "........"]; back = ["GGGGGGGG", "BxxxxxxB", "BxxxxxxB", "yGxxxxGy", "yxGxxGxy", "yxyGGyxy", "yxyBByxy", "yxyBByxy", "yxyBByxy", "yxyBByxy", "yxyBByxy", "........"]
    side = ["....", "....", "BNNB", "yxxy", "yzzy", "GGGG", "yxxy", "yxxy", "yxxy", "yxxy", "yxxy", "...."]; a.one(T, [-4, 12, -2], [8, 12, 4], {"front": front, "back": back, "left": side, "right": side}, .42, seed=1)
    a.one(T, [-3.5, 17.4, -3.2], [7, 5, 1], {"front": [".......", "xxG.Gxx", "xWxGxWx", "xWxGxWx", "GGG.GGG"], "left": [".", "x", "y", "z", "G"], "right": [".", "x", "y", "z", "G"], "bottom": ["HHHHHHH"]}, .15, seed=2)
    a.one(T, [-4, 22, -2], [8, 2, 4], ring4(lambda w, h: ["G" * w, "kBBkkBBk"[:w]], 8, 2, 4), .75, seed=3)
    # ---- the sapphire sun that holds the long ribbon on their left shoulder; its twin is on the lance
    a.one(T, [1.6, 18.9, -4.6], [5, 5, 1], sheet(["..G..", ".GFG.", "GFECG", ".GCG.", "..G.."], 1), .1, seed=4)
    # ---- belt, a gold star on a chain at their right hip
    a.one(T, [-4, 11.3, -2], [8, 2, 4], ring4(lambda w, h: ["k" * w, "G" * w], 8, 2, 4), .8, seed=5)
    a.strap("sway_charm", (-1.5, 11.4, -4.3), (-1.8, 5.6, -7.2), 3, 1, plate([".H.", ".G.", ".H.", ".G.", "GGG", "GCG", ".G."]), over=.5, seed=6)
    # ---- skirt: a short white tier of ten flared panels on the belt ...
    for i, (ang, w, miss) in enumerate(((40, 4, (1, 0, 1, 0)), (74, 4, (1, 0, 0, 1)), (110, 4, (0, 1, 1, 0)), (152, 4, (1, 0, 1, 0)))):
        for s in (-1, 1):
            t = math.radians(ang); n = (s * math.sin(t), 0, -math.cos(t)); x, z = s * 4.6 * math.sin(t), -3.3 * math.cos(t); a.strap("sway_skirt", (x, 11.3, z), (x + n[0] * 3.3, 6.2 if i < 2 else 5.0, z + n[2] * 3.0), w, 1, hem("w", miss, under="w"), n, seed=10 + i)
    # ---- ... over long royal blue panels with gold star veins and white trains, which go with each leg
    vein = ((1, -4), (2, -4), (1, -5), (2, -3), (2, -6)); 
    for s, b in ((-1, "armorRightLeg"), (1, "armorLeftLeg")):
        a.strap(b, (s * 2.0, 11.4, -2.7), (s * 2.4, 4.4, -4.8), 4, 1, hem("b", (2, 1, 0, 1), under="w", vein=vein), (s * .15, 0, -1), seed=20); a.strap(b, (s * 4.3, 11.4, .2), (s * 6.8, 3.4, .8), 4, 1, hem("w", (0, 1, 2, 1)), (s, 0, .1), seed=21)
        a.strap(b, (s * 2.2, 11.4, 2.7), (s * 3.6, 1.8, 6.0), 4, 1, hem("b" , (1, 0, 1, 2), under="w", vein=vein), (s * .2, 0, 1), seed=22)
    # ---- shoulders: three layered white plates with gold rims on their left, two on their right (the lance arm)
    pl = lambda w, h, d: sheet(["G" + "x" + "W" * (w - 3) + "G"] * (h - 1) + ["G" * w], d, "G")
    for s, b, n in ((-1, "armorRightArm", 2), (1, "armorLeftArm", 3)):
        for p, q, w in (((3.8, 24.4, 0), (8.8, 23.6, 0), 6), ((7.0, 23.0, 0), (9.8, 19.6, 0), 6), ((6.8, 20.8, 0), (8.8, 17.4, 0), 5))[:n]: a.strap(b, (s * p[0], *p[1:]), (s * q[0], *q[1:]), w, 1, pl, (s * .5, 1, 0) if q[1] > 23 else (s, .4, 0), seed=30)
        # ---- gauntlets: fluted white with a flared gold cuff
        a.one(b, [-7 if s < 0 else 4, 14, -2], [3, 4, 4], ring4(lambda w, h: ["x" * w, "xWy"[:w] + "x" * (w - 3), "xWz"[:w] + "x" * (w - 3), "G" * w], 3, 4, 4), .4, seed=32); a.one(b, [-7 if s < 0 else 4, 17, -2], [3, 2, 4], ring4(lambda w, h: ["G" * w, "x" * w], 3, 2, 4, "G"), .95, seed=33)
        # ---- greaves with a crown of gold at the knee and a sapphire
        c = "armorRightBoot" if s < 0 else "armorLeftBoot"; a.one(c, [-4 if s < 0 else 0, 0, -2], [4, 5, 4], ring4(lambda w, h: ["GxxG", "xWWx", "yxxy", "zyyz", "HHHH"], 4, 5, 4) | {"bottom": ["HHHH"] * 4}, .45, seed=34)
        a.one(c, [s * 2 - 2, 1.8, -3.5], [4, 4, 1], sheet(["G..G", "GEFG", "GCFG", ".HH."], 1), .1, [-6, 0, 0], [s * 2, 2.4, -3], seed=35)
    # ---- the two long royal blue ribbons: gold edges, a gold vein near the ends
    def band(k):
        """k = lengths still to come: the last ends in a slanted point, the one before carries the gold vein of the card"""
        def fn(a_, b):
            R = [["G"] + ["B" if (y + k) % 5 else "M"] + ["B"] * (a_ - 4) + ["N", "G"] for y in range(b)]
            for x, y in ((2, 1), (2, 3), (2, 4), (2, 5), (2, 7)) if k == 1 else (): R[min(y, b - 1)][x] = "G"
            for x in range(a_ if k == 0 else 0): R[b - 1 - x][x] = "G"; [R[y].__setitem__(x, ".") for y in range(b - x, b)]
            return ["".join(r) for r in R]
        return lambda w, h, d: sheet(fn(w, h), d, "N")
    def curve(P, n):
        """n even lengths along a smooth line through the points"""
        P = [np.array(p, float) for p in P]; P = [2 * P[0] - P[1], *P, 2 * P[-1] - P[-2]]; C = [.5 * (2 * P[i] + (P[i + 1] - P[i - 1]) * t + (2 * P[i - 1] - 5 * P[i] + 4 * P[i + 1] - P[i + 2]) * t * t + (3 * P[i] - P[i - 1] - 3 * P[i + 1] + P[i + 2]) * t ** 3) for i in range(1, len(P) - 2) for t in np.linspace(0, 1, 40)]
        L = np.r_[0, np.cumsum(np.linalg.norm(np.diff(C, axis=0), axis=1))]; return [C[int(np.searchsorted(L, L[-1] * k / n))] if k < n else C[-1] for k in range(n + 1)]
    for pts, b in (([(3.8, 22.6, 3.0), (9.4, 20.8, 5.8), (15.0, 19.4, 8.4), (18.0, 13.0, 9.0), (22.6, 6.2, 8.2)], "sway_ribbon_l"), ([(-2.6, 12.8, 3.6), (-8.0, 11.0, 6.6), (-13.4, 13.8, 8.6), (-18.0, 18.6, 9.0), (-24.8, 18.4, 8.0)], "sway_ribbon_r")):
        C = curve(pts, 6); a.bones[b + "_end"] = (b, tuple(round(float(v), 2) for v in C[3]))
        for j in range(6): a.strap(b if j < 3 else b + "_end", C[j], C[j + 1], 5, 1, band(5 - j), (0, .3, -1), over=1.4, seed=40)
    return a.save("celestial_lancer_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, " glow", f"{p[1] + q[1]} pixels, {g:.1%}"); motion = {}
    for f in ("parts", "armour"):
        for b in json.load(open(os.path.join(OUT, f"celestial_lancer_{f}.geo.json")))["minecraft:geometry"][0]["bones"]:
            if b["name"].startswith("sway_"): motion[b["name"]] = {"file": f, "cubes": len(b["cubes"])}
    json.dump(motion, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); assert n <= 85, n; assert g < .05
