"""Stormcaller Regent (PREVIEW, not in the mod): skin, storm hair, cloud diadem, robes of state, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/        The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (groups.txt). The turned-cube method is heavenpiercer/source/build_look.py's."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); ID = "stormcaller_regent"
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

MATS = {"s": ["#5e3024", "#80462f", "#a0603f", "#bd7850", "#d39466"], "h": ["#857b9e", "#a89fbd", "#c9c1d8", "#e6e0ee", "#faf8fd"], "g": ["#6b3d17", "#a3681f", "#d29a34", "#efc65c", "#ffeaa0"],
        "k": ["#170d13", "#22141a", "#301e24", "#432b2f", "#5c3d3c"], "r": ["#43091a", "#6a0f22", "#94192b", "#b92a35", "#d84a44"], "v": ["#4b425e", "#675c7c", "#857a98", "#a398b2", "#c0b7cb"]}
FLAT = {"T": "#8e86ad", "D": "#aea6c8", "M": "#cbc4dc", "L": "#e6e1ef", "S": "#f8f6fb", "O": "#ffffff",                       # hair: the grey belly of the storm up to its lit top
        "1": "#6b3d17", "2": "#a3681f", "3": "#d29a34", "4": "#efc65c", "5": "#ffeaa0", "n": "#22141a", "N": "#301e24", "7": "#a81428", "8": "#ff4f48", "9": "#ffc9b8", "x": "#8fb8ff", "X": "#e4f0ff"}
MATS |= {k: [c] * 5 for k, c in FLAT.items()}
CALM = {"g": ["#a3681f", "#d29a34", "#d29a34", "#d29a34", "#efc65c"], "y": ["#efc65c", "#efc65c", "#efc65c", "#efc65c", "#ffeaa0"], "k": ["#170d13", "#22141a", "#22141a", "#22141a", "#301e24"], "R": ["#4a0b1c", "#5c0e20", "#5c0e20", "#5c0e20", "#6a0f22"], "r": ["#6a0f22", "#94192b", "#94192b", "#a8212f", "#b92a35"]}      # the pieces: large calm tones, no scattered shading
GLOW = {tuple(int(FLAT[k][i:i + 2], 16) for i in (1, 3, 5)) for k in "89xX"}                                                    # the ruby and the lightning in the hair, nothing else

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#a8620c", "#ffc83c", "#2a1518", "#d9cfd6"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(8):
        for x in range(8):
            F(x, y, ("s", 2 if x in (0, 7) or y == 7 else 3) if y > 1 or (y == 1 and x in (3, 4)) else "LSLLLLSL"[x] and ("LSLLLLSL"[x], 2))
            s.px("head", "front", x, y, None, over=True)
    rag = {"right": (7, 7, 6, 5, 4, 4, 3, 2), "left": (2, 3, 4, 4, 5, 6, 7, 7), "back": (7, 7, 8, 7, 7, 8, 7, 7)}
    for f, r in rag.items():
        for x in range(8):
            for y in range(8):
                c = "MLMDMLMD"[x]; hair = y < r[x]; s.px("head", f, x, y, (c, 2) if hair else ("s", 2)); s.px("head", f, x, y, ("LSLMLSLM"[x], 2) if hair and x % 2 and y < r[x] - 1 else None, over=True)
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, ("MLMLLMLM"[x], 2)); s.px("head", "top", x, y, None, over=True)
    # stern and old: grey brows drawn down to the middle, a dark lash line, amber eyes, a crease beside the mouth, a dark red mouth
    face = {(0, 2): "#d3cbe0", (1, 2): "#d3cbe0", (1, 3): "#2a1518", (2, 3): "#2a1518", (0, 4): ("s", 2), (1, 4): "#ffffff", (2, 4): "#ffb52e", (1, 6): ("s", 2)}
    for (x, y), c in face.items(): F(x, y, c); F(7 - x, y, c)
    F(3, 6, "#6e2a2c"); F(4, 6, "#6e2a2c"); F(3, 7, ("s", 2)); F(4, 7, ("s", 2))
    # under robe: dark cloth, grey-violet inner collar, red cord at the waist
    N = "....|........|....|........"; K = "kkkk|kkkkkkkk|kkkk|kkkkkkkk"
    s.strip("body", ["kkkk|kvssssvk|kkkk|kkkkkkkk", "kkkk|kkvssvkk|kkkk|kkkkkkkk", "kkkk|kkkvvkkk|kkkk|kkkkkkkk"] + [K] * 5 + ["rrrr|rrrrrrrr|rrrr|rrrrrrrr"] + [K] * 3, seed=11, folds=.12)
    s.strip("body", [N] * 7 + ["rrrr|rrrrrrrr|rrrr|rrrrrrrr"] + [N, N, "gggg|gggggggg|gggg|gggggggg", N], over=True, seed=9); s.cap("body", "top", ["kkkkkkkk"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    # arms: red sleeve, dark under-sleeve with gold lines, brown hands with a gold ring
    R, D, G, S = ("|".join([m * 4] * 4) for m in "rkgs"); E = "....|....|....|...."
    s.strip("arm_r", [R] * 9 + [S, S, S], seed=5, folds=.15); s.cap("arm_r", "top", ["rrrr"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("arm_r", [E] * 5 + [G] + [E] * 6, over=True, seed=4)
    for a in ("arm_r", "arm_l"):
        for f in ("front", "right", "left", "back"):
            for x in range(4): s.px(a, f, x, 10, ("s", 3)); s.px(a, f, x, 11, ("s", 2 - x % 2))
    # long dark skirt robe, gold bands, dark boots
    s.strip("leg_r", [D] * 7 + [G] + [D] * 3 + [G], seed=6, folds=.2); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", [E] * 5 + [G.replace("g", "r")] + [E] * 6, over=True, seed=12)
    s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]       # the inverse of skin_render.rot
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    def __init__(self, bones): super().__init__(MATS | CALM, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [round(p[0] - w / 2, 3), round(p[1] - n, 3), round(p[2] - d / 2, 3)], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), [round(float(v), 3) for v in p], mirror=False, **k)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); a = np.asarray(self.img).copy(); on = a[..., 3] > 0; hot = np.array([[tuple(p[:3]) in GLOW and p[3] > 0 for p in r] for r in a]); a[~hot] = 0; Image.fromarray(a).save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), int(hot.sum()), int(on.sum())

def sheet(rows, d, top=None, back=None):
    """a thin piece from its front picture; the edges follow the first / last pixel of each row, the back is the mirror image or a picture of its own (same outline)"""
    b = back or [r[::-1] for r in rows]; f = {"front": rows, "back": b, "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]}
    t = top or rows[0]; return f | {"top": [t if len(t) == len(rows[0]) else t * len(rows[0])] * d, "bottom": [rows[-1]] * d}
def four(fn, w, h, d, cap): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h), "top": [cap * w] * d, "bottom": [cap * w] * d}
TONE = {"storm": "MDLMDL", "mid": "MLSLMD", "light": "LSOSLM"}; UP = {"T": "D", "D": "M", "M": "L", "L": "S", "S": "O", "O": "O"}; THICK = {2: (1, 0), 3: (1, 0, 0), 4: (1, 0, 0, 1), 5: (1, 0, 0, 0, 1), 6: (1, 0, 0, 0, 0, 1)}; ENDS = {2: (2, 0), 3: (5, 2, 0), 4: (6, 4, 2, 0), 5: (7, 5, 3, 1, 0), 6: (8, 6, 4, 2, 1, 0)}
def lock(tone="mid", point=True, shine=(), bolt=(), flip=False):
    """one lock of hair: single strands side by side, each its own tone and its own length. shine = first row of the light arc over the bend, bolt = (row, column) pixels of lightning"""
    def fn(w, h, d):
        R = [[TONE[tone][x] for x in range(w)] for _ in range(h)]
        for y0 in shine:
            for x in range(w):
                for y in (y0 + (x + 1) % 3, y0 + (x + 1) % 3 + 1):
                    if y < h: R[y][x] = UP[R[y][x]]
        for y, x in bolt: R[y][x] = "X" if (y + x) % 3 else "x"
        for x in range(w):
            for y in range(max(1, h - (ENDS if d == 1 else THICK)[w][x]), h) if point else (): R[y][x] = "."
        return sheet(["".join(r[::-1] if flip else r) for r in R], d, TONE[tone][1] * w)
    return fn
HEM = {2: ["r3", "33", "44"], 3: ["r3r", "333", "444"], 4: ["r33r", "3333", "4444"], 5: ["rr3rr", "r333r", "33333", "44444"], 6: ["rr33rr", "r3333r", "333333", "444444"], 7: ["rr333rr", "r33333r", "3333333", "4444444"]}
def cloth(m="r", inn="R", miss=None, clouds=1, edge=""):
    """hanging cloth of state: a bank of gold cloud rising from the hem, a small one floating over it (clouds = 2), a gold hem cut on the slant (miss), another colour as lining; edge "l" / "r" = a gold line down that side"""
    def fn(w, h, d):
        ms = miss or [0] * w; R = [[m] * w for _ in range(h)]
        for i in range(clouds):
            for j, r in enumerate(HEM[w][:2 if i else 9]):
                for x, c in enumerate(r):
                    y = h - len(HEM[w]) - 4 * i + j - ms[x]
                    if 0 <= y < h: R[y][x] = (m if c == "r" else c)
        for x in range(w):
            for y in range(h - ms[x], h): R[y][x] = "."
        if "l" in edge:
            for y in range(h - ms[0]): R[y][0] = "3"
        if "r" in edge:
            for y in range(h - ms[-1]): R[y][-1] = "3"
        B = [["." if c == "." else "3" if y == h - 1 - ms[x] else inn for x, c in enumerate(r)][::-1] for y, r in enumerate(R)]
        return sheet(["".join(r) for r in R], d, m, ["".join(r) for r in B])
    return fn
def tassel(w, h, d): return four(lambda a, b: ["4" * a] + [("rr" if y % 2 else "rr")[:a] for y in range(b - 1)], w, h, d, "4")
def pic(*rows, d=1, back=None): return sheet(list(rows), d, None, back)

HP = [0, 24, 0]
def parts():
    a = Kit({"x_head": (None, HP), "sway_crown_r": ("x_head", [-3, 31.5, 3]), "sway_crown_l": ("x_head", [3, 31.5, 3]), "sway_crown_mid": ("x_head", [0, 32, 3]), "sway_locks": ("x_head", [0, 30, -4]), "sway_earrings": ("x_head", [0, 26, 0])}); H = "x_head"
    # ---- front hair: parted in the middle, swept past the brows to the cheeks; it never crosses the eyes
    for s in (-1, 1):
        a.strap(H, (s * 1.1, 32.8, -4.3), (s * 2.0, 30.6, -4.9), 2, 1, lock("light", True, (0,), flip=s < 0), (s * .1, .2, -1), seed=2)
        a.strap(H, (s * 2.8, 32.8, -4.2), (s * 4.2, 28.8 + .7 * (s > 0), -4.9), 2, 1, lock("light", True, (1,), flip=s < 0), (s * .3, 0, -1), seed=3)
        a.strap("sway_locks", (s * 4.4, 32.0, -3.4), (s * 5.4, 24.4 + (s > 0), -4.4), 2, 1, lock("mid", True, (1, 5), flip=s < 0), (s * .8, 0, -1), seed=4)
        a.strap(H, (s * 4.5, 31.0, -1.2), (s * 5.4, 25.0, -1.8), 3, 1, lock("mid", True, (2,), flip=s > 0), (s, 0, -.1), seed=6)
    # ---- the thunderhead: locks blown straight up, a grey belly behind, a lit crown in front, curled over at the top like an anvil cloud
    def up(b, w, tone, pts, d=3, bolt=(), flip=False):
        for i in range(len(pts) - 1): end = i == len(pts) - 2; k = np.array(pts[i], float) + (.45 * np.subtract(pts[i - 1], pts[i]) + (0, 0, 1.7) if end and tone == "storm" else 0); a.strap(b, k, pts[i + 1], w[i], 1 if end else d, lock(tone, end, (0, 4) if end else (len(pts) + 1,), bolt if i == 0 else (), flip), (0, .15, -1), over=1.3, seed=20 + i)
    R, L, C = "sway_crown_r", "sway_crown_l", "sway_crown_mid"
    up(R, (5, 5), "storm", [(-3.0, 28.2, 4.8), (-9.6, 33.4, 7.4), (-11.4, 40.0, 8.0)]); up(L, (5, 5), "storm", [(3.0, 28.2, 4.8), (10.0, 32.4, 7.4), (12.6, 38.6, 8.0)], flip=True)
    up(C, (5, 6), "storm", [(-.4, 29.6, 5.0), (-1.8, 37.4, 8.0), (1.0, 43.6, 8.4)])
    up(R, (5, 3), "mid", [(-3.0, 31.0, 2.4), (-7.8, 37.2, 3.0), (-6.8, 43.2, 1.2)], bolt=((2, 1), (3, 1), (3, 2), (4, 2), (5, 1))); up(L, (5, 3), "mid", [(3.0, 31.0, 2.4), (8.4, 36.4, 3.4), (8.6, 42.2, 4.6)], 3, ((3, 3), (4, 3), (4, 2), (5, 2), (6, 3)), True)
    up(C, (5, 4), "light", [(-1.6, 31.8, 2.4), (-3.4, 39.6, 4.6), (-.6, 46.0, 5.2)]); up(C, (5, 3), "light", [(1.8, 31.8, 1.0), (3.6, 38.6, .8), (4.2, 44.4, -1.0)], 2, flip=True)
    for b, s in ((R, -1), (L, 1)):                                                         # the wild curls of the card, out to the side and up again
        up(b, (3, 3, 2), "light", [(s * 4.4, 29.6, 2.6), (s * 9.4, 30.4 + s, 2.6), (s * 13.4, 33.4 + s, 2.0), (s * 11.6, 38.0 + s, 1.0)], 2, flip=s > 0)
    for s in (-1, 1): a.one("sway_earrings", [s * 4.9 - .5, 22.2, -1.2], [1, 4, 1], four(lambda w, h: ["g", "8", "g", "y"], 1, 4, 1, "g"), 0, seed=52)
    return a.save(ID + "_parts")

def armour():
    a = Kit({"armorHead": (None, HP), "sway_pendants": ("armorHead", [0, 32, 1]), "armorBody": (None, HP), "sway_cords": ("armorBody", [0, 12.5, -3]), "sway_front": ("armorBody", [0, 12, -3]), "sway_mantle": ("armorBody", [0, 23, 3]), "sway_train": ("sway_mantle", [0, 12, 6]),
             "armorRightArm": (None, [-5, 22, 0]), "sway_sleeve_r": ("armorRightArm", [-6, 15, 2]), "armorLeftArm": (None, [5, 22, 0]), "sway_sleeve_l": ("armorLeftArm", [6, 15, 2]), "armorRightBoot": (None, [-2, 12, 0]), "armorLeftBoot": (None, [2, 12, 0])}); T, H = "armorBody", "armorHead"
    # ---- the cloud diadem: black lacquer clouds with a gold rim, three lightning rods, a pair of gold pendants. Low and wide: a bank of cloud, not a tower
    a.strap(H, (0, 32.0, -3.6), (0, 38.0, -4.4), 10, 1, lambda w, h, d: pic("4444444444", "3nnn33nnn3", "34nn33nn43", ".3nn33nn3.", "..444444..", "....55...."), (0, .1, -1), over=0, seed=2)
    for s in (-1, 1):
        r = ("444444", "3nnnn3", "3nnn43", "344n3.", "..44.."); a.strap(H, (s * 6.4, 30.4, -1.6), (s * 7.2, 35.2, -2.0), 6, 1, lambda w, h, d, s=s: pic(*[q if s < 0 else q[::-1] for q in r]), (s * .75, .1, -1), over=0, seed=3)
        a.strap(H, (s * 3.0, 35.6, -4.7), (s * 4.6, 39.4, -5.2), 1, 1, lambda w, h, d: pic(*"34455"[:h]), (0, 0, -1), over=0, seed=5)
        a.strap("sway_pendants", (s * 9.4, 32.0, .3), (s * 9.7, 26.2, .3), 1, 1, lambda w, h, d: four(lambda q, b: ["2", "3", "2", "4", "4", "5"][:b], w, h, d, "3"), (0, 0, -1), over=0, seed=6)
    a.strap(H, (0, 35.8, -5.0), (0, 41.8, -5.5), 1, 1, lambda w, h, d: pic(*"344555"[:h]), (0, 0, -1), over=0, seed=7)
    # ---- the high collar: red outside, black and gold inside, open in front
    col = lambda w, h, d: pic(*["r" * w] * (h - 2), "r" + "g" * (w - 2) + "r", "y" * w, back=["k" * w] * (h - 2) + ["k" + "g" * (w - 2) + "k", "y" * w])
    a.strap(T, (0, 22.8, 3.6), (0, 28.6, 6.8), 9, 1, col, (0, 0, 1), over=0, seed=8)
    for s in (-1, 1):
        a.strap(T, (s * 4.6, 22.8, 1.0), (s * 8.0, 28.4, 2.0), 7, 1, col, (s, 0, .15), over=0, seed=9); a.strap(T, (s * 3.9, 22.6, -2.4), (s * 6.6, 25.0, -4.6), 4, 1, col, (s, 0, -.9), over=0, seed=10)
    # ---- breastplate: gold clouds cut through to the dark robe, the light of the ruby below
    f = ["........", "4......4", "344..443", "33444433", "n333333n", "44nnnn44", "33444433", "n333333n", "n44nn44n", ".334433.", "...33...", "........"]; b = ["........", "gggggggg", "gkkkkkkg", ".gkkkkg.", "..gggg.."] + ["........"] * 7
    a.one(T, [-4, 12, -2], [8, 12, 4], {"front": f, "back": b, "left": ["....", "gggg", "gkkg", ".gg."] + ["...."] * 8, "right": ["....", "gggg", "gkkg", ".gg."] + ["...."] * 8}, .45, seed=4, lift=1)
    for s in (-1, 1): a.strap(T, (s * 4.1, 23.8, -2.9), (s * 4.6, 13.0, -3.5), 2, 1, lambda w, h, d, s=s: pic(*[("3r" if s > 0 else "r3") for y in range(h)]), (s * .3, 0, -1), seed=12)
    # ---- belt, cloud buckle, the great ruby, the arrow plate
    belt = lambda w, h: ["y" * w, "k" * w, "g" * w]; a.one(T, [-4, 11, -2], [8, 3, 4], four(belt, 8, 3, 4, "k"), .75, seed=13)
    a.one(T, [-4.5, 10.6, -4.2], [9, 5, 1], pic("...444...", ".4433344.", "433nnn334", ".33nnn33.", "...333..."), .1, seed=14, lift=1)
    a.one(T, [-1, 12.1, -5.0], [2, 2, 1], pic("98", "87"), .2, [0, 0, 45], [0, 13.1, -4.5], seed=15)
    a.one(T, [-2.5, 5.8, -4.3], [5, 5, 1], pic("33.33", "43.34", ".343.", "..4..", "....."), 0, seed=16, lift=1)
    # ---- red cords with tassels, one long pair on their right, one on their left
    for x, x2, y0, y1 in ((-4.4, -5.0, 12.2, 5.0), (-2.9, -3.2, 11.6, 6.0), (4.0, 4.5, 12.0, 6.0)): a.strap("sway_cords", (x, y0, -4.3), (x2, y1, -4.9), 1, 1, tassel, inflate=.15, seed=17)
    # ---- robe: dark middle with gold bands, a red fall on each side, slanted side panels
    mid = lambda w, h, d: pic(*["3nnn3"] * (h - 4), "3n4n3", "3nnn3", "34443", ".444."); a.strap("sway_front", (0, 11.8, -3.1), (0, 1.0, -3.8), 5, 1, mid, seed=20)
    for s in (-1, 1):
        m = [3, 2, 1, 0]; a.strap("sway_front", (s * 3.9, 12.4, -2.9), (s * 6.6, 1.4, -5.2), 4, 1, cloth("r", "R", m if s > 0 else m[::-1], 2, "l" if s > 0 else "r"), (s * .4, 0, -1), seed=22 + s)
        a.strap("sway_front", (s * 4.7, 12.4, .4), (s * 8.0, 1.6, .8), 5, 1, cloth("r", "R", None, 1), (s, 0, 0), seed=26)
    # ---- the great mantle: three falls from the shoulders, each in two lengths, blown wide
    M, E = "sway_mantle", "sway_train"
    for i, (x0, x1, x2, w, n) in enumerate(((-4.6, -6.6, -10.2, 6, -.35), (4.6, 6.6, 10.2, 6, .35), (0, 0, 0, 7, 0))):
        z = .7 * (i == 2); p, q, e = (x0, 23.2, 3.2 + z), (x1, 11.6, 6.0 + z), (x2, 1.4, 9.8 + z)
        a.strap(M, p, q, w, 1, lambda w, h, d, i=i: pic(*["r" * w] * h, back=["k" * w] * h) if i < 2 else pic(*[("rrrrrrr", "rr333rr", "r3rrr3r", "3rr4rr3", "3r4r4r3", "r33333r", "rrr44rr", "rr44rrr", "rrr44rr", "rrr4rrr")[y - 1] if 0 < y < 11 else "r" * 7 for y in range(h)], back=["k" * w] * h), (n, 0, 1), seed=30 + i)
        a.strap(E, q, e, w, 1, cloth("r", "R", ([0, 0, 1, 1, 2, 3] if i == 1 else [3, 2, 1, 1, 0, 0]) if i < 2 else [2, 1, 0, 0, 0, 1, 2], 2), (n, 0, 1), over=1.2, seed=34 + i)
    # ---- arms: a two-layer gold cloud pauldron over a red shoulder cape, a dark cuff with gold lines, a wide hanging sleeve
    for s, arm, sl in ((-1, "armorRightArm", "sway_sleeve_r"), (1, "armorLeftArm", "sway_sleeve_l")):
        x = -8 if s < 0 else 4; a.one(arm, [x, 18, -2], [4, 6, 4], four(lambda w, h: ["rrrr", "rrrr", "rrrr", "rrrr", "r33r", "3333"], 4, 6, 4, "r"), 1.0, seed=40)
        a.strap(arm, (s * 5.4, 25.2, 0), (s * 10.2, 21.6, 0), 7, 1, lambda w, h, d: pic(*["4444444", "3nnnnn3", "3n333n3", "33nnn33", "4433344", ".44.44."][:h]), (s, 1.2, 0), over=.4, seed=41, lift=1)
        a.one(arm, [x, 15, -2], [4, 3, 4], four(lambda w, h: ["RRRR", "RRRR", "4444"], 4, 3, 4, "R"), .6, seed=42)
        a.strap(sl, (s * 6.2, 17.4, 2.6), (s * 6.6, 10.4, 9.0), 5, 1, cloth("r", "R", [0, 0, 1, 2, 3] if s < 0 else [3, 2, 1, 0, 0], 1), (0, -.6, 1), seed=44)
        c = "armorRightBoot" if s < 0 else "armorLeftBoot"; a.one(c, [-4 if s < 0 else 0, 0, -2], [4, 5, 4], four(lambda w, h: ["yggy", "kggk", "kkkk", "kkkk", "gggg"], 4, 5, 4, "k"), .4, seed=48)
    return a.save(ID + "_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"texels {g:.1%}"); assert n <= 75 and g < .05, (n, g)
