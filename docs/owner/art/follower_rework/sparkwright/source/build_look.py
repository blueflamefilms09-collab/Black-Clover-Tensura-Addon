"""Sparkwright Apprentice, new look (PREVIEW, not in the mod): skin, hair, goggles, coat, apron, coil, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/          (the gauntlets: make_gauntlets.py)
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* are the moving groups (groups.txt)."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); ID = "sparkwright"
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

HAIR = {"D": "#6e2416", "M": "#a03a1a", "L": "#cf5a22", "S": "#ee7f34", "O": "#ffb066"}                     # flat tones, no shading noise
COIL = {"Q": "#f0a868", "q": "#a85a2c"}                                                                     # bright copper wire and the groove between two windings
GLASS = {"1": "#1c4fa8", "2": "#3f8fe6", "3": "#a8e0ff"}                                                    # goggle glass; only the glint (3) gives light
MATS = {"s": ["#a8604c", "#cc8464", "#e8a884", "#f6c4a0", "#ffdcc0"], "h": ["#6e2416", "#a03a1a", "#cf5a22", "#ee7f34", "#ffb066"],
        "b": ["#161d4c", "#212e76", "#2f449f", "#4662c0", "#6d8cdc"], "n": ["#0f1230", "#171c44", "#20285a", "#2c3670", "#3d4a88"],          # coat, its lining
        "c": ["#6a3018", "#9c5028", "#cc7c40", "#eba264", "#ffd29e"], "a": ["#664a34", "#8f6c4c", "#b8926a", "#d6b388", "#edd3a8"],          # copper piping, canvas apron
        "l": ["#2a1914", "#43291e", "#664029", "#8a5a3a", "#ae7e54"], "w": ["#8c88a8", "#b6b2ca", "#d9d6e6", "#f0eef7", "#ffffff"],          # leather, shirt
        "k": ["#17161f", "#22212d", "#302f3e", "#424152", "#59586c"], "i": ["#4c5164", "#737a90", "#a0a8bc", "#cbd2e0", "#f2f6ff"],          # trousers, steel
        **{l: [c] * 5 for l, c in {**HAIR, **GLASS, **COIL}.items()}}

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#8c3a12", "#e88a30", "#4a1a14", "#c9bcc4"); F = lambda x, y, c: s.px("head", "front", x, y, c)
    for y in range(2, 8):
        for x in range(8): F(x, y, ("s", 2 if x in (0, 7) or y == 7 else 3))
    for x in range(8): F(x, 2, ("s", 2)); [s.px("head", "front", x, y, None, over=True) for y in range(2, 8)]
    # eyes: brown lash that dips towards the nose (the card's sly brows), white, amber iris; a wide grin with a dark corner on either side; soot on their left cheek
    for x, y, c in ((0, 2, "#8a3018"), (1, 2, "#8a3018"), (0, 3, "#4a1a14"), (1, 3, "#4a1a14"), (2, 3, "#4a1a14"), (1, 4, "#ffffff"), (2, 4, "#a8480f"), (1, 5, ("s", 4)), (2, 5, "#f09a38")): F(x, y, c); F(7 - x, y, c)
    for x in (2, 3, 4, 5): F(x, 6, "#fffaf0"); F(x, 7, ("s", 1 if x in (3, 4) else 2))
    F(1, 6, "#7c3428"); F(6, 6, "#7c3428"); F(7, 4, "#6e5a58"); F(7, 5, "#4a3e42"); F(7, 6, "#a08078")
    for x, y in ((3, 2), (4, 2), (4, 3), (7, 2)): s.px("head", "front", x, y, ("L" if x == 4 else "M", 2), over=True)                       # the card's loose strand between the brows
    # torso: shirt with an open collar at the neck, the coat under the arms; the overlay carries the leather straps
    s.strip("body", ["nnnn|wwsssswn|nnnn|bbbbbbbb", "nnnn|wwwsswwn|nnnn|bbbbbbbb"] + ["nnnn|nwwwwwwn|nnnn|bbbbbbbb"] * 7 + ["nnnn|nwwwwwwn|nnnn|bbbbbbbb"] * 1 + ["llll|llllllll|llll|llllllll"] * 2, seed=7, folds=.15)
    s.cap("body", "top", ["bbbbbbbb"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    N = "....|........|....|........"; s.strip("body", ["....|l......l|....|........"] * 2 + [N] * 8 + ["llll|llllllll|llll|llllllll"] + [N], over=True, seed=9)
    # arms: coat sleeve, copper hem, rolled shirt; under the gauntlet a dark leather liner
    B, C, W, L = ("|".join([m * 4] * 4) for m in "bcwl")
    s.strip("arm_r", [B] * 3 + [C] + [W] * 2 + ["ssss|ssss|ssss|ssss"] + [L] * 5, seed=5, folds=.2); s.cap("arm_r", "top", ["bbbb"] * 4); s.cap("arm_r", "bottom", ["llll"] * 4)
    M = "....|....|....|...."; s.strip("arm_r", [M] * 4 + [W, "w..w|.ww.|w..w|.ww."] + [M] * 6, over=True, seed=4, lift=1)
    # dark work trousers, a leather knee patch, tall laced boots with copper buckles
    K = "kkkk|kkkk|kkkk|kkkk"; s.strip("leg_r", [K] * 4 + ["kkkk|kaak|kkkk|kkkk"] * 2 + [K] + [L] * 5, seed=6, folds=.2); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["llll"] * 4)
    s.strip("leg_r", [M] * 7 + [L, M, "cccc|cllc|cccc|cccc", M, "llll|llll|llll|llll"], over=True, seed=12, lift=1)
    s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q, as in heavenpiercer/source/build_look.py
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    def __init__(self, bones): super().__init__(MATS, 128); self.bones = bones; self.PIV = {b: (None, v[1]) for b, v in bones.items()}; self.cubes = {b: [] for b in bones}
    def one(self, *a, **k): self.box(*a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), mirror=False, **k)
    def save(self, name):
        stem = os.path.join(OUT, name); B = [{"name": b, **({"parent": p} if p else {}), "pivot": list(pv), "cubes": self.cubes[b]} for b, (p, pv) in self.bones.items()]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": "geometry." + name, "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); px = np.asarray(self.img); hot = (px[..., 3] > 0) & (px[..., :3] == [int(GLASS["3"][i:i + 2], 16) for i in (1, 3, 5)]).all(-1); Image.fromarray(px * hot[..., None].astype("uint8")).save(stem + "_glow.png")
        return sum(map(len, self.cubes.values())), int(hot.sum()), int((px[..., 3] > 0).sum())
def four(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
def plain(m): return lambda w, h, d: four(lambda a, b: [m * a] * b, w, h, d, m)
def sheet(rows, d, top=None, bottom=None):
    """a thin piece from its front picture: the back is the mirror image, each edge follows the first / last pixel of the row"""
    w = len(rows[0]); return {"front": rows, "back": [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * w] * d} if top else {}) | ({"bottom": [bottom * w] * d} if bottom else {})
TONE = {"dark": "DM", "mid": "ML", "light": "LS"}
def lock(tone="mid", shine=0, cut=0, flip=False):
    """one lock of hair: a darker edge, a lighter middle; shine = row of a short light band; cut = the end is sliced to a point over that many rows, on the side `flip` says"""
    e, c = TONE[tone]; up = {"D": "M", "M": "L", "L": "S", "S": "O"}
    def fn(a, b):
        R = [[c if 0 < x < a - 1 or a == 2 and x == 0 else e for x in range(a)] for _ in range(b)]
        for x in range(a):
            if shine:
                for y in (shine + x % 2, shine + 1 + x % 2): R[min(y, b - 1)][x] = up[R[min(y, b - 1)][x]]
            miss = min(b - 1, round(cut * x / max(1, a - 1)))
            for y in range(b - miss, b): R[y][x] = "."
        return ["".join(q[::-1] if flip else q) for q in R]
    return lambda w, h, d: (lambda f: f | {"bottom": ["".join("." if q == "." else e for q in f["front"][-1])] * d})(sheet(fn(w, h), d, e))

def parts():
    HP = (0, 24, 0); a = Kit({"x_head": (None, HP), "sway_crown": ("x_head", (0, 32, 1)), "sway_mane_r": ("x_head", (-4, 28, 1)), "sway_mane_l": ("x_head", (4, 28, 1)), "sway_nape": ("x_head", (0, 28, 4)), "sway_tail": ("x_head", (4.8, 25.6, 3.4))}); H = "x_head"
    # ---- goggles pushed up on the forehead: strap, two brass cups with blue glass (one sits higher, as on the card), nose bridge
    a.one(H, [-4, 30.4, -4], [8, 2, 8], four(lambda w, h: ["l" * w] * h, 8, 2, 8), .75, [0, 0, -3], [0, 31, 0], seed=3)
    cup = lambda f: {"front": f, "back": ["llll"] * 4, "left": ["cl"] * 4, "right": ["lc"] * 4, "top": ["llll", "cccc"], "bottom": ["llll", "cccc"]}
    glass = ["c22c", "2331", "2211", "c11c"]
    a.one(H, [-4.7, 30.4, -5.9], [4, 4, 2], cup(glass), 0, [-38, 10, -8], [-2.7, 32.2, -4.6], seed=4, lift=1); a.one(H, [.7, 30.9, -5.9], [4, 4, 2], cup(glass), 0, [-38, -10, 8], [2.7, 32.7, -4.6], seed=5, lift=1)
    a.one(H, [-1, 32.0, -5.6], [2, 1, 1], "l", .1, [-38, 0, 6], [0, 32.4, -4.6], seed=6)
    # ---- a lock before each ear, short of the jaw
    a.strap(H, (-4.2, 31, -3.4), (-5.2, 25.6, -4.0), 2, 1, lock("mid", 2, 2, True), (-.5, 0, -1), seed=2); a.strap(H, (4.2, 31, -3.4), (5.4, 26.4, -4.0), 2, 1, lock("light", 1, 2), (.5, 0, -1), seed=3)
    # ---- the mane, a wild wreath of thick overlapping locks seen from the front: a short row before a long one whose ends hook round; angle 0 = up, + = their left
    def on(t, rad, z): q = math.radians(t); return np.array((rad * math.sin(q), 28.6 + rad * math.cos(q), z))
    bone = lambda t: "sway_crown" if abs(t) < 45 else "sway_mane_l" if t > 0 else "sway_mane_r"
    for t, R, bend, tone, w in ((-88, 9.0, -14, "mid", 4), (-54, 9.4, 12, "light", 4), (-17, 10.4, -12, "light", 5), (20, 9.6, 14, "mid", 4), (55, 9.6, -12, "light", 4), (90, 9.2, 14, "light", 4)):
        a.strap(bone(t), on(t, 3.0, -1.0), on(t + bend, R, -1.4), w, 4, lock(tone, 4, 3, bend < 0), (0, .15, -1), seed=7)
    for t, R, bend, tone, z in ((-40, 8.6, 16, "mid", 4.6), (0, 9.8, 20, "light", 3.2), (38, 8.8, -14, "mid", 4.8)):          # they sweep up and back unevenly; the sides stay free for the two coil towers
        a.strap(bone(t), on(t, 3.0, 1.0), on(t, R, z), 5, 3, lock(tone, 0), (0, 0, -1), over=.4, seed=8); a.strap(bone(t), on(t, R - .4, z), on(t + bend, R + 3.6, z + 2.4), 4, 2, lock("mid", 0, 3), (0, 0, -1), over=.4, seed=9)
    for x, p, tone in ((-2.2, (-4.6, 33.6, 10.6), "mid"), (2.0, (4.2, 35.2, 11.0), "light")): a.strap("sway_crown", (x, 31.0, 1.6), p, 5, 3, lock(tone, 3, 3, x > 0), (0, 1, -.3), seed=10)
    for s in (-1, 1): a.strap("sway_mane_r" if s < 0 else "sway_mane_l", on(s * 80, 3.0, 2.4), on(s * 96, 7.6, 4.2), 5, 4, lock("mid", 0, 3, s < 0), (0, 0, -1), seed=11)
    # ---- the nape: uneven ends over the collar
    N = "sway_nape"
    for p, q, w, t in (((-2.2, 30.4, 3.8), (-3.0, 22.8, 6.4), 5, "mid"), ((2.2, 30.8, 4.2), (2.6, 21.6, 6.8), 5, "light")): a.strap(N, p, q, w, 2, lock(t, 2, 2), (0, 0, 1), seed=11)
    # ---- the tied tail over their left shoulder, dark blue ribbon
    T = "sway_tail"; a.strap(T, (4.4, 26.2, 3.2), (7.4, 23.6, 3.4), 2, 2, lock("dark"), (0, .3, -1), seed=12)
    a.one(T, [6.3, 21.9, 2.0], [3, 2, 3], "n", .1, [0, 0, 42], [7.8, 22.9, 3.4], seed=13, lift=1)
    a.strap(T, (8.0, 22.8, 3.4), (10.4, 18.6, 3.6), 3, 2, lock("light", 1), (0, 0, -1), seed=15); a.strap(T, (10.4, 18.8, 3.6), (10.0, 14.6, 4.0), 2, 1, lock("mid", 0, 2), (0, 0, -1), seed=16)
    return a.save(ID + "_parts")

def cloth(w, h, m, edges, miss=(0,)):
    """coat cloth with copper piping on the named edges (l r b t), the hem cut by miss"""
    R = [[m] * w for _ in range(h)]
    for x in range(w):
        e = h - 1 - miss[x % len(miss)]
        for y in range(h):
            if y > e: R[y][x] = "."
            elif ("b" in edges and y == e) or ("t" in edges and y == 0) or ("l" in edges and x == 0) or ("r" in edges and x == w - 1): R[y][x] = "c"
    return ["".join(r) for r in R]
def flap(w, h, edges, miss=(0,), d=1):
    """hanging coat: piped outside, dark lining"""
    f = cloth(w, h, "b", edges, miss); return {"back": [r[::-1] for r in f], "front": [r.replace("b", "n") for r in f], "right": [r[0] * d for r in f], "left": [r[-1] * d for r in f], "bottom": ["".join("." if q == "." else "c" for q in f[-1])] * d}
def armour():
    BP = (0, 24, 0); a = Kit({"armorBody": (None, BP), "armorRightArm": (None, (-5, 22, 0)), "armorLeftArm": (None, (5, 22, 0)), "armorRightLeg": (None, (-2, 12, 0)), "armorLeftLeg": (None, (2, 12, 0)),
                              "sway_apron": ("armorBody", (0, 12.4, -3)), "sway_coat_r": ("armorBody", (-2.6, 12.6, 3)), "sway_coat_l": ("armorBody", (2.6, 12.6, 3)), "sway_side_r": ("armorBody", (-4.6, 12.6, 0)), "sway_side_l": ("armorBody", (4.6, 12.6, 0))}); B, one = "armorBody", a.one
    # ---- coat body, open in front over the apron: piped edges, three copper clasps on their left lapel
    fr = ["bbnn..nnbb" if y % 2 else "bbnn..nncc" for y in range(11)]; fr[8] = fr[10] = fr[0] = fr[1]
    one(B, [-5, 13, -2.6], [10, 11, 5], {"front": fr, "back": ["bbbbbbbbbb"] * 4 + ["cccccccccc"] + ["bbbbnnbbbb"] * 2 + ["bcllllllcb"] + ["bbbbnnbbbb"] * 3, "left": ["bbbbb"] * 11, "right": ["bbbbb"] * 11}, .2, seed=8)
    # ---- the tall collar, standing open: two wings (behind the neck the mane and the pack cover it)
    wing = lambda f: {"front": f, "back": [r[::-1].replace("n", "b") for r in f], "left": ["c"] * 4, "right": ["c"] * 4, "top": ["cccc"]}
    one(B, [-6.4, 22.0, -3.6], [4, 4, 1], wing(["cccc", "cnnn", "cnnn", "cnnn"]), 0, [22, 30, -24], [-3.6, 22.0, -3.1], seed=9); one(B, [2.4, 22.0, -3.6], [4, 4, 1], wing(["cccc", "nnnc", "nnnc", "nnnc"]), 0, [22, -30, 24], [3.6, 22.0, -3.1], seed=10)
    # ---- canvas apron: bib with copper rivets, a brass buckle on the strap, burn marks; the skirt hangs from the belt
    bib = ["caaaac", "laaaal", "aaaaaa", "aaakka", "aaakaa", "aaaaaa", "aaaaaa", "akaaaa", "aaaaaa"]
    one(B, [-3, 12.8, -3.3], [6, 9, 1], {"front": bib, "left": ["l"] * 9, "right": ["l"] * 9, "top": ["a" * 6]}, -.05, seed=12)
    one(B, [1.6, 20.4, -3.7], [2, 4, 1], {"front": ["ll", "cc", "cc", "ll"], "left": ["l"] * 4, "right": ["l"] * 4, "top": ["ll"], "bottom": ["ll"]}, .1, seed=13, lift=1); one(B, [-3.6, 20.4, -3.7], [2, 4, 1], {"front": ["ll", "ll", "cc", "ll"], "left": ["l"] * 4, "right": ["l"] * 4, "top": ["ll"], "bottom": ["ll"]}, .1, seed=14, lift=1)
    one(B, [-5, 11.6, -3], [10, 2, 6], {"front": ["llccccllll", "llcllcllll"], "back": ["l" * 10] * 2, "left": ["l" * 6] * 2, "right": ["l" * 6] * 2, "top": ["l" * 10] * 6, "bottom": ["l" * 10] * 6}, .45, seed=15, lift=1)
    A = "sway_apron"; sk = ["aaaaaaaa"] * 9 + ["laaaaaal", ".llllll."]; sk[4] = "aaaaaaka"; sk[5] = "akaaaakk"; sk[6] = "akkaaaaa"
    one(A, [-4, 1.6, -4.0], [8, 11, 1], {"front": sk, "back": ["a" * 8] * 10 + [".aaaaaa."], "left": ["l"] * 10 + ["."], "right": ["l"] * 10 + ["."]}, 0, [-5, 0, 0], [0, 12.4, -3.4], seed=16)
    pocket = ["cllllc", "llllll", "llllll", "clllll"]; one(A, [-1.6, 5.6, -5.3], [5, 4, 2], {"front": [r[:5] for r in pocket], "left": ["ll"] * 4, "right": ["ll"] * 4, "bottom": ["l" * 5] * 2, "top": ["k" * 5] * 2}, .1, [-5, 0, 0], [0, 12.4, -3.4], seed=17, lift=-1)
    # tools in the pocket: steel dividers and two brass tubes
    one(A, [-1.4, 6.6, -5.6], [3, 6, 1], {"front": [".c.", ".i.", ".i.", "i.i", "i.i", "i.i"], "back": [".c.", ".i.", ".i.", "i.i", "i.i", "i.i"]}, 0, [-5, 0, 8], [0, 12.4, -3.4], seed=18, lift=-1)
    one(A, [1.6, 8.6, -4.9], [2, 3, 1], {"front": ["c.", "cc", "ic"], "back": [".c", "cc", "ci"], "left": [".", "c", "c"], "right": ["c", "c", "i"], "top": ["c."]}, 0, [-5, 0, 0], [0, 12.4, -3.4], seed=19, lift=1)
    # ---- long coat tails: two behind, one at each side, copper hems
    one("sway_coat_r", [-5.2, .6, 2.6], [5, 12, 1], flap(5, 12, "lb", (0, 0, 0, 1, 2)[::-1]), 0, [9, 0, 5], [-2.6, 12.6, 3], seed=20); one("sway_coat_l", [.2, .6, 2.6], [5, 12, 1], flap(5, 12, "rb", (0, 0, 0, 1, 2)), 0, [9, 0, -5], [2.6, 12.6, 3], seed=21)
    side = lambda flip: (lambda f: {"left": f if flip else [r.replace("b", "n") for r in f], "right": [r.replace("b", "n") for r in f] if flip else f, "front": ["c"] * 11, "back": ["b"] * 10 + ["c"], "bottom": ["c"] * 5})(cloth(5, 11, "b", ("l" if flip else "r") + "b", (0,)))
    one("sway_side_r", [-5.6, 1.8, -2.4], [1, 11, 5], side(False), 0, [0, 0, 11], [-5, 12.6, 0], seed=22); one("sway_side_l", [4.6, 1.8, -2.4], [1, 11, 5], side(True), 0, [0, 0, -11], [5, 12.6, 0], seed=23)
    # ---- short shoulder capes with a piped hem, over the rolled shirt sleeves
    cape = {f: cloth(5, 4, "b", "b") for f in ("front", "back", "left", "right")} | {"top": ["bbbbb"] * 5}
    one("armorRightArm", [-8.7, 20.6, -2.5], [5, 4, 5], cape, .25, [0, 0, 9], [-5, 24, 0], seed=24); one("armorLeftArm", [3.7, 20.6, -2.5], [5, 4, 5], cape, .25, [0, 0, -9], [5, 24, 0], seed=25)
    # ---- the copper coil on their right hip, with its bent pipe into the belt
    coil = four(lambda w, h: ["q" * w if y % 2 else "Q" * w for y in range(h)], 3, 5, 3, "c"); P = [-6.6, 12, 2.6]; R = [0, 0, 6]
    one(B, [-7.9, 6.4, 1.2], [3, 5, 3], coil, .3, R, P, seed=26); one(B, [-8.4, 11.0, .7], [4, 1, 4], "i", .05, R, P, seed=27, lift=-1); a.strap(B, (-6.4, 11.6, 2.6), (-4.6, 14.6, 2.6), 1, 1, plain("i"), over=0, seed=28, inflate=.15)
    # ---- the pack of two coil towers: a riveted copper box on the back, a wound copper core, a wide brass ring and a steel ball on each. They lean out past the mane, so they are part of the outline
    box = ["ccccccccc", "cllllllic", "clkkkkklc", "clllllllc", "clkkkkklc", "clllllllc", "cilllllic", "ccccccccc"]                  # a vent with two slots, steel rivets
    one(B, [-4.5, 13.6, 3.2], [9, 8, 3], {"back": box, "front": ["l" * 9] * 8, "left": ["ccc"] + ["clc"] * 6 + ["ccc"], "right": ["ccc"] + ["clc"] * 6 + ["ccc"], "top": ["c" * 9] * 3, "bottom": ["l" * 9] * 3}, .1, seed=30)
    wound = lambda w, h, d: four(lambda p, q: ["q" * p if y % 2 else "Q" * p for y in range(q)], w, h, d, "c"); ring = lambda w, h, d: four(lambda p, q: ["O" * p, "c" * p], w, h, d, "c")
    for s in (-1, 1):
        top, foot = np.array((s * 11.6, 32.0, 7.2)), np.array((s * 4.4, 17.6, 4.3)); up = (top - foot) / np.linalg.norm(top - foot)
        a.strap(B, top, foot, 4, 4, wound, over=0, seed=31); a.strap(B, top + up * 1.2, top - up * .8, 7, 7, ring, over=0, inflate=.1, seed=32); a.strap(B, top + up * 2.6, top + up * 1.6, 3, 3, plain("i"), over=0, inflate=.3, seed=33, lift=1)
    return a.save(ID + "_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); print("cubes", p[0], q[0], p[0] + q[0], "glow", p[1:], q[1:]); assert p[0] + q[0] <= 55, "SR here: 55 cubes"; assert (p[1] + q[1]) / (p[2] + q[2]) < .05, "glow over 5 %"
