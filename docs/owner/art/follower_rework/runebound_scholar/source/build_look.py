"""Runebound Scholar, new look (PREVIEW, not in the mod): skin, hair, coat, rune band, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/
The model faces -z, their right hand is -x, 1 texel = 1 unit. Bones sway_* and float_* are the moving groups (groups.txt). The strap / frame / sheet helpers follow heavenpiercer/source/build_look.py."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); ID = "runebound_scholar"
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

LIGHT = ["#ffcf5c", "#ffe08a", "#fff0b8", "#fffbe6"]                                      # rune light: the glow mask takes these colours and nothing else
MATS = {"s": ["#7c4634", "#a0633f", "#c08254", "#d79c6c", "#eab888"], "h": ["#1b1b49", "#2a2c72", "#3b419b", "#5660c2", "#8890ea"],
        "p": ["#26103a", "#40205a", "#5c2f78", "#7a4296", "#9c62b4"], "k": ["#150c1e", "#20142c", "#2d1e3b", "#3e2b4c", "#543f62"], "g": ["#6a3c17", "#a36a23", "#d39b36", "#f0c65e", "#ffeaa0"],
        "w": ["#8d82ab", "#b3a9cb", "#d6cee4", "#ece7f3", "#fbf8ff"], "v": ["#3c2278", "#5a36a6", "#7d55cf", "#a582ea", "#d0b8fb"]}
flat = lambda c: [c] * 5
for l, c in {"D": "#1b1b49", "M": "#2a2c72", "L": "#3b419b", "S": "#5660c2", "O": "#8890ea", "1": "#6a3c17", "2": "#a36a23", "3": "#d39b36", "4": "#f0c65e", "5": "#ffeaa0",
             "x": LIGHT[2], "y": LIGHT[0], "z": LIGHT[3], "V": "#a582ea", "W": "#d0b8fb", "U": "#5a36a6", "P": "#5c2f78", "Q": "#40205a", "R": "#7a4296", "K": "#20142c", "N": "#d6cee4", "B": "#b3a9cb", "F": "#fbf8ff"}.items(): MATS[l] = flat(c)

# ------------------------------------------------------------------ skin
def skin():
    s = Skin(MATS); paint_head(s, "folgen", "#a8620c", "#ffc83c", "#15143a"); F = lambda x, y, c, o=False: s.px("head", "front", x, y, c, over=o)
    for y in range(8):
        for x in range(8): F(x, y, ("h", 1 + (x % 3 == 1)) if y < 2 or (x in (0, 7) and y < 4) else ("s", 2 if x in (0, 7) else 3)); F(x, y, None, True)
    for x in (0, 1, 2, 4, 5, 6, 7): F(x, 0, ("h", 2 + x % 2), True)
    for x in (0, 7): F(x, 1, ("h", 2), True); F(x, 2, ("h", 1), True)
    for a, b in ((1, 2), (6, 5)):                                                           # calm gold eyes under a dark lash, a friendly crooked smile
        F(a, 3, "#15143a"); F(b, 3, "#15143a"); F(a, 4, "#e8dfee"); F(b, 4, "#a8620c"); F(a, 5, "#fffaf0"); F(b, 5, "#ffc83c")
    for x, y, l in ((3, 7, 1), (4, 7, 1), (2, 6, 1), (5, 7, 2)): F(x, y, ("s", l))
    for f in ("right", "left", "back"):
        for x in range(8):
            for y in range(8):
                r = 8 if f == "back" else (8 if (x < 5 if f == "right" else x > 2) else 4); s.px("head", f, x, y, ("h", (1, 2, 1, 0)[x % 4]) if y < r else ("s", 2)); s.px("head", f, x, y, ("h", (2, 3, 2, 1)[(x + 1) % 4]) if y < r - 1 - (x * 5 % 3) and x % 4 != 3 else None, over=True)
    s.px("head", "right", 5, 5, ("s", 1)); s.px("head", "left", 2, 5, ("s", 1))                # ears
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, ("h", (2, 3, 2, 1)[x % 4])); s.px("head", "top", x, y, None, over=True)
    # body: white shirt front, plum waistcoat with gold buttons and piping, dark trousers under the belt
    s.strip("body", ["pppp|ppwwwwpp|pppp|pppppppp"] * 3 + ["pppp|pppwwppp|pppp|pppppppp"] + ["pppp|pppppppp|pppp|pppppppp"] * 6 + ["kkkk|kkkkkkkk|kkkk|kkkkkkkk"] * 2, seed=7, folds=.15)
    s.cap("body", "top", ["pppppppp"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    e = "...."; s.strip("body", ["....|p.....gp|....|........", "....|pg....gp|....|........", "....|ppg..gpp|....|........", "....|ppg..gpp|....|...gg...", "g...|.pg..gp.|...g|..g..g..", ".g..|.pg..gp.|..g.|.g.gg.g.", "..gg|.pg..gp.|gg..|..g..g..", "....|.pg..gp.|....|...gg...", "....|ppg..gpp|....|........", "....|ppg..gpp|....|........", "....|........|....|........", "....|........|....|........"], over=True, seed=9, lift=1)
    for y in (4, 6, 8): s.px("body", "front", 3, y, ("g", 3)); s.px("body", "front", 4, y, ("p", 1))
    # arms: plum sleeves with a gold seam, tan hands with one gold ring
    A = "pppp|pppp|pppp|pppp"; s.strip("arm_r", [A] * 9 + ["wwww|wwww|wwww|wwww"] + ["ssss|ssss|ssss|ssss"] * 2, seed=5, folds=.2); s.cap("arm_r", "top", ["pppp"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("arm_r", ["....|....|....|...."] * 4 + ["gggg|gggg|gggg|gggg", "p..p|p..p|p..p|p..p"] + ["....|....|....|...."] * 6, over=True, seed=4, lift=1)
    for f in ("front", "right"): s.px("arm_r", f, 1, 11, ("g", 3))
    # trousers with a gold side seam, high boots with a folded gold-edged top
    s.strip("leg_r", ["kkkk|kkkk|kkkk|kkkk"] * 6 + ["pppp|pppp|pppp|pppp"] * 5 + ["gggg|gggg|gggg|gggg"], seed=6, folds=.2); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", ["..g.|....|....|...."] * 5 + ["gggg|gggg|gggg|gggg", "pppp|pggp|pppp|pppp", "....|.gg.|....|...."] + ["....|....|....|...."] * 4, over=True, seed=12, lift=1)
    s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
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
        self.img.save(stem + ".png"); a = np.asarray(self.img).copy(); hot = np.zeros(a.shape[:2], bool)
        for c in LIGHT: hot |= (a[..., :3] == [int(c[i:i + 2], 16) for i in (1, 3, 5)]).all(-1) & (a[..., 3] > 0)
        n, t = int(hot.sum()), int((a[..., 3] > 0).sum()); a[~hot] = 0; Image.fromarray(a).save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), n, t

def sheet(rows, d, top=None):
    """a thin piece from its front picture: the back is the mirror image, each edge follows the first / last pixel of the row"""
    return {"front": rows, "back": [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * len(rows[0])] * d} if top else {})
def four(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
TONE = {"dark": "DM", "mid": "ML", "light": "LS"}; UP = {"D": "M", "M": "L", "L": "S", "S": "O"}
def strand(tone="mid", shine=0, cut=0, flip=False):
    """one lock of hair: a lighter middle between two darker edges; shine = row of a short light band (0 = none); cut = ends in a point, that many pixels long"""
    e, c = TONE[tone]
    def fn(a, b):
        R = [[(c if (a < 3 and x == 0) or 0 < x < a - 1 else e) for x in range(a)] for y in range(b)]
        if shine:
            for x in range(a):
                for y in (shine + x % 2, shine + 1 + x % 2):
                    if y < b: R[y][x] = UP[R[y][x]]
        for x in range(a):
            for y in range(b - min(b - 1, round(cut * x / max(1, a - 1))), b): R[y][x] = "."
        return ["".join(r[::-1] if flip else r) for r in R]
    return lambda w, h, d: sheet(fn(w, h), d, c)
def tail(m, inn, miss, vein=(), edge=""):
    """hanging cloth: gold hem cut on the slant (miss = pixels short per column), inn = lining, vein = gold runes near the hem, edge: 'l' / 'r' = gold piping down that side"""
    def fn(q, out):
        def f(a, b):
            R = [[q] * a for _ in range(b)]
            for y in range(b):
                if "l" in edge: R[y][0] = "3"
                if "r" in edge: R[y][a - 1] = "3"
            for c in range(a):
                e = b - 1 - miss[c]; R[e][c] = "4"
                for y in range(e + 1, b): R[y][c] = "."
            for x, y in (vein if out else ()):
                if R[b - 1 - y][x] == q: R[b - 1 - y][x] = "3"
            return ["".join(r) for r in R]
        return f
    return lambda w, h, d: (lambda o, i: {"front": o, "back": [r[::-1] for r in i], "left": [r[-1] * d for r in o], "right": [r[0] * d for r in o], "top": [m * w] * d})(fn(m, True)(w, h), fn(inn, False)(w, h))

def parts():
    HP = (0, 24, 0); HB = (0, 24, 0); H = "x_head"
    a = Kit({H: (None, HP), "sway_locks": (H, (0, 30, -4)), "sway_back": (H, (0, 31, 4)), "sway_bun": (H, (2.4, 27, 5)), "sway_monocle": (H, (4.6, 28, -5)),
             "x_body": (None, HB), "float_rune_high": ("x_body", (0, 17, 0)), "float_rune_mid": ("x_body", (0, 12, 0)), "float_rune_low": ("x_body", (0, 7, 0))})
    # ---- fringe parted a little to their left: five locks that end above the eyes
    for i, (p, q, w, t, c, fl) in enumerate((((-.1, 33.0, -4.1), (-2.0, 30.2, -5.3), 2, "light", 2, True), ((-1.8, 33.0, -4.0), (-4.5, 29.4, -5.2), 2, "mid", 2, True), ((-3.2, 32.6, -3.6), (-6.0, 27.6, -4.7), 2, "light", 3, True),
                                             ((1.2, 33.0, -4.1), (3.0, 30.5, -5.3), 2, "light", 2, False), ((2.8, 32.8, -3.9), (5.9, 29.2, -4.8), 2, "mid", 3, False))): a.strap(H, p, q, w, 1, strand(t, 1, c, fl), (q[0] * .08, .2, -1), seed=i)
    # ---- crown: two broad locks combed back from the parting
    for s, w, t in ((-1, 5, "mid"), (1, 4, "light")): a.strap(H, (s * 2.2 + .3, 32.6, -4.4), (s * 1.9, 33.6, 4.2), w, 1, strand(t, 3), (s * .16, 1, 0), seed=9)
    a.strap(H, (.3, 33.1, -4.2), (0, 34.5, 3.8), 3, 1, strand("light", 2), (0, 1, 0), seed=10)
    for s, y in ((-1, 30.6), (1, 31.4)): a.strap("sway_back", (s * 1.6, 33.8, 2.8), (s * 4.0, y, 7.6), 2, 1, strand("light", 1, 2, s < 0), (s * .3, 1, .3), seed=11)
    # ---- wild tips over the ears, long locks before the shoulders
    for s in (-1, 1): a.strap(H, (s * 4.3, 32.2, -1.2), (s * 6.8, 26.6, -.8), 3, 1, strand("light", 2, 3, s < 0), (s, .2, -.15), seed=12); a.strap(H, (s * 4.2, 32.4, 1.6), (s * 7.0, 24.4, 3.4), 3, 1, strand("mid", 3, 3, s > 0), (s, .2, .25), seed=13)
    for s, y in ((-1, 20.2), (1, 18.6)): a.strap("sway_locks", (s * 4.6, 30.6, -3.6), (s * 5.4, 25.4, -4.5), 2, 1, strand("mid", 3, 0), (s * .5, 0, -1), seed=14); a.strap("sway_locks", (s * 5.4, 25.6, -4.5), (s * 4.5, y, -5.1), 2, 1, strand("light", 1, 3, s < 0), (s * .5, 0, -1), seed=15)
    # ---- the back: three layered lengths that swing out at the ends, a flick at the crown, a low bun behind their left ear with an ivory pin, two loose ends
    for x, x1, y, z, t in ((-3.1, -5.4, 20.0, 7.6, "mid"), (-.6, -1.6, 17.4, 8.4, "light"), (2.4, 2.4, 21.5, 6.4, "mid")): a.strap("sway_back", (x, 32.4, 3.9), (x1, y, z), 3, 1, strand(t, 4, 3, x < 0), (0, 0, 1), seed=18)
    a.strap("sway_back", (-1.0, 34.6, 2.8), (-1.6, 28.6, 8.4), 3, 1, strand("light", 1, 2, True), (0, .5, 1), seed=19)
    knot = {"front": ["MLLM", "LSOL", "LOSL", "MLLM"], "back": ["MLLM", "LSOL", "LOSL", "MLLM"], "left": ["MLM", "LSL", "LSL", "MLM"], "right": ["MLM", "LSL", "LSL", "MLM"], "top": ["LSSL"] * 3, "bottom": ["DMMD"] * 3}
    B = "sway_bun"; a.one(B, [.8, 23.6, 5.4], [4, 4, 3], knot, .1, [0, 0, 40], [2.8, 25.6, 6.9], seed=20)
    a.strap(B, (2.8, 26.4, 4.7), (4.0, 24.6, 9.1), 3, 3, lambda w, h, d: {f: v for f, v in four(lambda q, b: ["vvv"[:q] if y == 0 else "MLM"[:q] if y % 2 else "LSL"[:q] for y in range(b)], w, h, d, "S").items()}, (0, 1, 0), over=-2, inflate=.1, seed=21)
    a.strap(B, (6.9, 29.4, 6.4), (-.9, 23.4, 8.0), 1, 1, lambda w, h, d: four(lambda q, b: ["4", "5"] + ["F"] * (b - 3) + ["N"], 1, h, 1, "4"), (0, 0, 1), over=0, seed=22)
    a.strap(B, (3.2, 24.2, 7.0), (6.0, 15.6, 7.8), 2, 1, strand("light", 2, 3), (0, 0, 1), seed=23); a.strap(B, (2.0, 24.0, 7.2), (1.8, 14.4, 7.6), 2, 1, strand("mid", 3, 3, True), (0, 0, 1), seed=24)
    # ---- the gold monocle on their left eye (half rim: the eye and its lash stay free), and its chain
    a.one(H, [0, 25, -5.2], [4, 4, 1], sheet(["....", "...5", "...4", ".54."], 1), -.3, seed=25)
    a.strap("sway_monocle", (3.9, 26.0, -4.8), (3.9, 22.2, -4.6), 1, 1, lambda w, h, d: four(lambda q, b: ["4" if y % 2 else "2" for y in range(b)], 1, h, 1, "4"), over=0, inflate=-.2, seed=26)
    # ---- the rune band: written by the quill, it leaves their right shoulder, goes round the back and once round the body
    n, step = 7, 45; Y = (21.6, 18.8, 15.9, 12.8, 10.3, 9.2, 9.0)      # the heights pass under the hand and the strap of the book; each cube is a diamond of rune light on its piece of the gold thread, so the thread has no gaps
    for i in range(n):
        f = math.radians(110 + step * i); r = 11.6; c = np.array([-r * math.sin(f), Y[i], -r * math.cos(f)]); d = r * math.radians(step); t = np.array([-math.cos(f) * d, (Y[min(n - 1, i + 1)] - Y[max(0, i - 1)]) / (min(n - 1, i + 1) - max(0, i - 1)), math.sin(f) * d]); o = np.array([-math.sin(f), 0, -math.cos(f)]); up = np.cross(t, o); up *= np.sign(up[1]) / np.linalg.norm(up)
        rows = ["....44....", "...4xy4...", "444x" + ("11", "1y", "y1")[i % 3] + "x444", "...3yx3...", "....33...."]; a.strap(("float_rune_high", "float_rune_mid", "float_rune_low")[min(2, i * 3 // n)], c + up * 2.5, c - up * 2.5, 10, 1, lambda w, hh, d, rows=rows: sheet(rows, d), o, over=0, inflate=-.05, seed=30)
    return a.save(ID + "_parts")

def armour():
    B = (0, 24, 0); T = "armorBody"
    a = Kit({T: (None, B), "sway_cape": (T, (0, 24, 3)), "sway_tails": (T, (0, 12.5, 2.6)), "sway_front": (T, (0, 12.5, -3)), "sway_sash": (T, (2.6, 12.2, -3.6)), "sway_sphere": (T, (-4.4, 11.4, -3.4)),
             "armorRightArm": (None, (-5, 22, 0)), "armorLeftArm": (None, (5, 22, 0))})
    # ---- standing collar, two layers of white jabot, the violet gem
    side = ["4444444", "QPPPPPQ", "QPPPPPQ"]; a.one(T, [-5, 22.7, -2.9], [10, 3, 7], {"front": ["44......44", "QP4....4PQ", "QPP4..4PPQ"], "back": ["4" * 10, "QPPPPPPPPQ", "QPPPPPPPPQ"], "left": side, "right": side}, 0, seed=1)
    a.strap(T, (0, 22.4, -2.8), (0, 17.0, -4.3), 5, 1, lambda w, h, d: sheet(["BFNFB"] * (h - 2) + ["FNFNF", "N.F.N"], d, "F"), seed=2); a.strap(T, (0, 22.6, -3.5), (0, 19.4, -4.6), 4, 1, lambda w, h, d: sheet(["NFFN"] * (h - 1) + ["F.NF"], d, "F"), seed=3)
    a.one(T, [-1, 21.4, -5.0], [2, 2, 1], sheet(["WV", "VU"], 1, "4") | {"right": ["4", "4"], "left": ["4", "4"], "bottom": ["33"]}, .25, [0, 0, 45], [0, 22.4, -4.5], seed=4)
    # ---- the big gold epaulettes: a pad with a raised rim and a thick fringe of cords, fixed to the shoulders so that the arms move under them
    for s in (-1, 1):
        o = -9.4 if s < 0 else 4.4; pv = [s * 4.4, 24.6, 0]; r = [0, 0, -s * 9]
        a.one(T, [o, 24.3, -3], [5, 1, 6], {f: ["5" + "4" * (w - 2) + "5"] for f, w in (("front", 5), ("back", 5), ("left", 6), ("right", 6))} | {"top": ["44444", "4PPP4", "4P5P4", "4P5P4", "4PPP4", "44444"], "bottom": ["22222"] * 6}, .5, r, pv, seed=5)
        cord = lambda w, h, sh: ["".join(("121" if (x + sh) % 2 else "545")[y % 3] if y < h - (x * 2 + sh) % 3 else "." for x in range(w)) for y in range(h)]
        a.one(T, [o, 20.1, -3], [5, 4, 6], {"front": cord(5, 4, 0), "back": cord(5, 4, 1), "left": cord(6, 4, 1), "right": cord(6, 4, 0)}, .3, r, pv, seed=6)
    # ---- short shoulder cape at the back, gold lined
    for s in (-1, 1): a.strap("sway_cape", (s * 2.5, 24.4, 2.9), (s * 4.4, 13.4, 5.4), 5, 1, tail("P", "3", [2, 1, 0, 0, 1] if s < 0 else [1, 0, 0, 1, 2], ((1, 3), (2, 3), (3, 3), (2, 4), (2, 2)), "l" if s > 0 else "r"), (s * .12, 0, 1), seed=8)
    # ---- sleeves: wide plum cuffs with gold edge over a white ruffle
    for s, b in ((-1, "armorRightArm"), (1, "armorLeftArm")):
        x = -8 if s < 0 else 4; a.one(b, [x, 14, -2], [4, 5, 4], four(lambda w, h: ["PRRP", "PRRP", "PPPP", "4PP4", "4444"], 4, 5, 4) | {"top": ["PPPP"] * 4}, .85, seed=10); a.one(b, [x, 12.6, -2], [4, 2, 4], four(lambda w, h: ["NFNF", "F.NF"], 4, 2, 4), .5, seed=11)
    # ---- belt with a square rune buckle
    belt = lambda w: ["2" * w, "1" * w, "2" * w]; a.one(T, [-4, 11, -2], [8, 3, 4], {f: belt(8 if f in ("front", "back") else 4) for f in ("front", "back", "left", "right")} | {"top": ["22222222"] * 4, "bottom": ["11111111"] * 4}, .6, seed=13)
    a.one(T, [-1.5, 11, -3.6], [3, 3, 1], sheet(["444", "4x4", "444"], 1, "4"), .1, seed=14)
    # ---- the long coat: two fronts, two sides, three tails behind, gold hems and runes in the cloth
    for s in (-1, 1):
        a.strap("sway_front", (s * 3.1, 12.4, -2.7), (s * 4.6, 1.4, -4.4), 4, 1, tail("P", "K", [3, 2, 1, 0] if s > 0 else [0, 1, 2, 3], ((1, 4), (2, 4), (2, 5), (1, 6)), "l" if s > 0 else "r"), (s * .2, 0, -1), seed=16)
        a.strap("sway_tails", (s * 4.5, 12.4, .2), (s * 7.4, 1.8, .9), 5, 1, tail("Q", "3", [0, 1, 1, 1, 0], ((2, 4), (1, 5), (3, 5), (2, 6))), (s, .2, 0), seed=18)
        a.strap("sway_tails", (s * 3.0, 12.4, 2.7), (s * 5.2, .9, 6.6), 5, 1, tail("P", "3", [3, 2, 1, 0, 0] if s < 0 else [0, 0, 1, 2, 3], ((2, 4), (1, 5), (3, 5), (2, 5), (2, 6), (2, 8))), (s * .25, 0, 1), seed=20)
    a.strap("sway_tails", (0, 12.4, 2.5), (0, 2.6, 5.0), 4, 1, tail("U", "K", [1, 0, 0, 1], ((1, 3), (2, 3), (1, 5), (2, 5))), (0, 0, 1), seed=22)
    # ---- on one side only: the violet sash; on the other the little star globe on its chain, with a tassel at the buckle
    a.strap("sway_sash", (2.4, 12.6, -3.9), (3.4, 3.4, -5.7), 3, 1, lambda w, h, d: sheet(["4V4"] + ["UVU"] * (h - 5) + ["4V4", "UVU", ".VU", "..U"], d, "V"), seed=24)
    a.strap("sway_sash", (0, 11.2, -4.0), (0, 4.2, -4.7), 1, 1, lambda w, h, d: four(lambda q, b: ["4", "5", "4"] + ["V"] * (b - 5) + ["U", "U"], 1, h, 1, "4"), inflate=.05, seed=25)
    S = "sway_sphere"; c = [-5.6, 5.4, -5.2]; a.strap(S, (-4.2, 11.6, -3.6), (-5.6, 8.2, -5.0), 1, 1, lambda w, h, d: four(lambda q, b: ["4" if y % 2 else "2" for y in range(b)], 1, h, 1, "4"), over=0, inflate=-.1, seed=27)
    orb = ["UVU", "VWV", "UVU"]; a.one(S, [c[0] - 1.5, c[1] - 1.5, c[2] - 1.5], [3, 3, 3], {f: orb for f in ("front", "back", "left", "right", "top", "bottom")}, -.15, [0, 45, 0], c, seed=28)
    ring = [".4444."] + ["4....4"] * 4 + [".3333."]
    for r in ([0, 20, 20], [0, 110, -20]): a.one(S, [c[0] - 3, c[1] - 3, c[2] - .5], [6, 6, 1], sheet(ring, 1), -.25, r, c, seed=29)
    return a.save(ID + "_armour")

if __name__ == "__main__":
    skin(); p, q = parts(), armour(); n = p[0] + q[0]; g = (p[1] + q[1]) / (p[2] + q[2]); print("cubes", p[0], "+", q[0], "=", n, " glow", p[1] + q[1], f"pixels, {g:.1%}"); assert n <= 65 and g < .07
