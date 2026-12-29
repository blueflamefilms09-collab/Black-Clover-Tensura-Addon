"""Emberwing Knight, new look (PREVIEW, not in the mod): skin, curls, flame wings, torn scarf, black plate, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/, groups.txt
The model faces -z, their right hand is -x, 1 texel = 1 unit."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); ID = "emberwing_knight"
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour
from heads import paint_head

MATS = {"s": ["#5e3026", "#804631", "#a05e3f", "#b9754d", "#d08f62"], "h": ["#8d82a6", "#b0a6c6", "#d2cadf", "#eae4f1", "#fbf8ff"], "k": ["#17111e", "#211a2b", "#2c2238", "#3a2d48", "#56456a"], "u": ["#150f1b", "#1b1422", "#251b2d", "#30243a", "#3b2e47"],
        "g": ["#5a2c16", "#8f4c1d", "#c67a2a", "#eda945", "#ffdf94"], "o": ["#8a2216", "#b8391a", "#de561e", "#f57c2c", "#ffa64a"], "r": ["#3d0f1c", "#5c1524", "#7e1e2a", "#a12c30", "#c4443a"], "b": ["#2e1712", "#47251a", "#643824", "#7e4a2e", "#9a603c"]}
FIRE = {"0": "#4a1019", "1": "#8c1a1e", "2": "#c9301c", "3": "#f0601e", "4": "#ff9428", "5": "#ffc648", "6": "#fff0a8", "7": "#ffca4e"}; HOT = ("6", "7")                     # flat colours; the glow masks take the two hottest and nothing else
CURL = {"A": "#a094bd", "B": "#c5bbdb", "C": "#e0d9ee", "D": "#f5f1fa", "E": "#ffffff", "G": "#f0b04c", "J": "#b06a28"}
MATS |= {l: [c] * 5 for l, c in (FIRE | CURL).items()}

# ------------------------------------------------------------------ skin (slim arms)
def skin():
    s = Skin(MATS, slim=True); paint_head(s, "folgen", "#c2500e", "#ffb52e", "#2a1218", "#cfc3cf"); F = lambda x, y, c, **k: s.px("head", "front", x, y, c, **k)
    # curls on the head: rings of light round a dark middle, clipped short at the neck and over their right ear
    ring = ["CDCB", "DBAC", "CADB", "BCBA"]
    for f in ("right", "left", "back", "top"):
        for y in range(8):
            for x in range(8):
                low = {"right": 5 if x < 4 else 4 if x < 6 else 3, "left": 6 if x > 3 else 5 if x > 1 else 4, "back": 7, "top": 9}[f]; c = ring[(y + (x // 4) * 2) % 4][x % 4]; hair = y < low
                s.px("head", f, x, y, (c, 2) if hair else ("s", 2 if f != "back" else 1)); s.px("head", f, x, y, (ring[(y + 1 + (x // 4) * 2) % 4][(x + 2) % 4], 2) if hair and (x * 3 + y * 5) % 7 < 4 and y < low - 1 else None, over=True)
    for y in range(8):
        for x in range(8):
            F(x, y, None, over=True)
            if y < 2: F(x, y, (ring[y][x % 4], 2))
            elif y in (2, 3) or y > 5: F(x, y, ("s", 2 if x in (0, 7) or y == 7 else 3))
            elif x in (0, 7, 3, 4): F(x, y, ("s", 2 if x in (0, 7) else 3))
    for x, y in ((0, 0), (2, 0), (3, 0), (5, 0), (6, 0), (7, 0), (4, 1), (5, 1), (6, 1), (7, 1), (7, 2), (5, 2), (0, 1)): F(x, y, ("D" if (x + y) % 2 else "C", 2), over=True)                        # the fringe falls to their left and stays above the brow
    for x in (1, 2, 5, 6): F(x, 3, "#2a1218")
    F(0, 2, ("h", 1)); F(1, 2, ("h", 2)); F(6, 2, ("h", 2)); F(7, 2, ("h", 1)); F(2, 3, "#3b1a1c"); F(5, 3, "#3b1a1c"); F(3, 6, "#7e3230"); F(4, 6, "#7e3230")                                         # pale brows drawn down, a firm mouth
    # body: a dark fitted suit under the plate, closed to the throat with a gold line
    U = "uuuu|uuuuuuuu|uuuu|uuuuuuuu"; K = "kkkk|kkkkkkkk|kkkk|kkkkkkkk"
    s.strip("body", [K, "kkkk|kkGkkGkk|kkkk|kkkkkkkk"] + [K] * 5 + [U] * 3 + ["bbbb|bbbbbbbb|bbbb|bbbbbbbb"] * 2, seed=11, folds=.12)
    s.cap("body", "top", ["kkkkkkkk"] * 4); s.cap("body", "bottom", ["uuuuuuuu"] * 4); N = "....|........|....|........"
    s.strip("body", ["GkkG|GkkkkkkG|GkkG|GkkkkkkG"] + [N] * 8 + ["bbbb|bbbbbbbb|bbbb|bbbbbbbb"] * 2 + [N], over=True, seed=9)
    # arms: a band of brown skin between shoulder plate and long black gauntlet, brown leather glove
    A = lambda m, w=None: "|".join((m * 4)[:4] if i % 2 == 0 else (w or m * 3)[:3] for i in range(4))
    s.strip("arm_r", [A("k"), A("k"), A("k"), A("s"), A("s"), A("b")] + [A("k")] * 4 + [A("b")] * 2, seed=5, folds=.12); s.cap("arm_r", "top", ["kkk"] * 4); s.cap("arm_r", "bottom", ["bbb"] * 4)
    s.strip("arm_r", ["....|...|....|..."] * 5 + ["b..b|b.b|b..b|b.b"] + ["....|...|....|..."] * 6, over=True, seed=4)
    # legs: fitted black cloth, gold points at the knee, plate boots
    s.strip("leg_r", ["uuuu|uuuu|uuuu|uuuu"] * 4 + ["kkkk|kkkk|kkkk|kkkk"] * 7 + ["JJJJ|JJJJ|JJJJ|JJJJ"], seed=6, folds=.12); s.cap("leg_r", "top", ["uuuu"] * 4); s.cap("leg_r", "bottom", ["bbbb"] * 4)
    s.strip("leg_r", ["....|kkkk|kk..|....", "k...|kkkk|kkkk|....", "k...|GkkG|kkkk|....", "J...|JGGJ|JJJJ|...."] + ["....|....|....|...."] * 8, over=True, seed=12, lift=1)
    s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q   (euler, frame and strap as in ../../heavenpiercer/source/build_look.py)
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]
def frame(down, front):
    y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
class Kit(Armour):
    def __init__(self, bones): super().__init__(MATS, 128); self.PIV = {b: (None, pv) for b, pv in bones.items()}; self.cubes = {b: [] for b in bones}; self.marks = {}; self.bones = bones
    def one(self, bone, *a, group=None, **k):
        if group: self.marks.setdefault((group, bone), []).append(len(self.cubes[bone]))
        self.box(bone, *a, mirror=False, **k)
    def strap(self, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, **k):
        p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); self.one(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), k.pop("inflate", 0), euler(frame(q - p, front)), list(p), **k)
    def save(self, kind):
        stem = os.path.join(OUT, f"{ID}_{kind}"); B = [{"name": b, "pivot": list(pv), "cubes": self.cubes[b]} for b, pv in self.bones.items() if self.cubes[b]]
        json.dump({"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": f"geometry.{ID}_{kind}", "texture_width": 128, "texture_height": 128, "visible_bounds_width": 4, "visible_bounds_height": 3.5, "visible_bounds_offset": [0, 1.25, 0]}, "bones": B}]}, open(stem + ".geo.json", "w"), indent=1)
        self.img.save(stem + ".png"); a = np.asarray(self.img); hot = np.zeros(a.shape[:2], bool)
        for l in HOT: hot |= (a[..., :3] == [int(FIRE[l][i:i + 2], 16) for i in (1, 3, 5)]).all(-1) & (a[..., 3] > 0)
        Image.fromarray(np.where(hot[..., None], a, 0).astype("uint8")).save(stem + "_glow.png"); return sum(map(len, self.cubes.values())), int(hot.sum()), int((a[..., 3] > 0).sum())

def sheet(rows, d, top=None):
    """a thin piece from its front picture: the back is the mirror image, each edge follows the first / last pixel of the row, so points are clean"""
    return {"front": rows, "back": [r[::-1] for r in rows], "right": [r[0] * d for r in rows], "left": [r[-1] * d for r in rows]} | ({"top": [top * len(rows[0])] * d, "bottom": [(rows[-1])] * d} if top else {})
def four(fn, w, h, d, cap=None): return {"front": fn(w, h), "back": fn(w, h), "left": fn(d, h), "right": fn(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
def curl(n, dark=False):
    """one curl: a bright rim that turns into a shaded middle"""
    P = {2: ["ED", "DC"], 3: ["DEE", "CDE", "ABD"]}
    def face(w, h): r = [(P[n][y % n] * 2)[:w] for y in range(h)]; return [q.translate(str.maketrans("BCDE", "ABCC")) for q in r] if dark else r
    return lambda w, h, d: four(face, w, h, d) | {"top": face(w, d), "bottom": ["B" * w] * d}
def plume(miss, flip=False, short=False):
    """one feather of living flame, root on top: pale fire at the root, orange, red, a charred end with a hot burning edge; a brighter quill down the middle. miss = pixels burnt away per column"""
    band = "654433" if short else "554332222111"
    def fn(a, b):
        R = [["."] * a for _ in range(b)]
        for x in range(a):
            m = miss[x % len(miss)]; end = b - m; edge = x in (0, a - 1)
            for y in range(end):
                t = (y + (1.6 if edge else 0) + (x % 2) * .7) / max(1, b - 1); l = int(band[min(len(band) - 1, int(t * len(band)))]); l = min(6, l + (not edge and x == a // 2 and t < .72))
                if not short: l = 0 if end - y in (2, 3) else 7 if end - y == 1 else l
                else: l = 2 if end - y == 1 else l
                R[y][x] = str(l)
        return ["".join(r[::-1] if flip else r) for r in R]
    def art(w, h, d):                                                                    # the edges close with the nearest pixel of the row: seen from the side the burnt end is solid, not an open frame
        f = sheet(fn(w, h), d, "5"); return f | {"right": [(r.lstrip(".") or ".")[0] * d for r in f["front"]], "left": [(r.rstrip(".") or ".")[-1] * d for r in f["front"]]}
    return art
def torn(m, inn, miss, holes=(), hem=True):
    """hanging cloth with a torn, still glowing end; the back (outside) in m, the inside in inn"""
    def fn(q):
        def f(a, b):
            R = [[q] * a for _ in range(b)]
            for x in range(a):
                e = b - miss[x % len(miss)]
                if hem: R[e - 1][x] = "4"
                for y in range(e, b): R[y][x] = "."
            for x, y in holes:
                if y < b and x < a: R[y][x] = "."
            return ["".join(r) for r in R]
        return f
    def art(w, h, d): A, B = fn(m)(w, h), fn(inn)(w, h); return {"front": B, "back": [r[::-1] for r in A], "left": [r[-1] * d for r in A], "right": [r[0] * d for r in A], "top": [m * w] * d}
    return art
def cloth(m, inn): return lambda w, h, d: {"front": [inn * w] * h, "back": [(m + "r" + m * 9)[:w] if y % 7 else m * w for y in range(h)], "left": [m * d] * h, "right": [m * d] * h, "top": [m * w] * d, "bottom": [m * w] * d}

def parts():
    a = Kit({"x_head": (0, 24, 0), "x_body": (0, 24, 0)}); H, B = "x_head", "x_body"
    a.one(H, [-4, 26, -4], [8, 2, 1], {"front": ["..3..3..", "..7..7.."]}, .04, seed=1)                                      # the ember light in the eyes: one thin plate, only the irises are painted
    # ---- short white curls: turned cubes, big ones on the crown, small loose ones at the rim; fuller on their left, never below the brow
    for x, y, z, n, r, dk in ((-2.9, 32.0, -3.0, 3, (20, 30, 25), 0), (-.4, 32.7, -3.5, 3, (-20, 20, -18), 0), (2.0, 32.5, -3.7, 3, (15, -25, 30), 0), (4.0, 31.4, -3.1, 3, (30, 20, 50), 0), (-2.7, 32.7, 0, 3, (25, 15, -30), 0), (.3, 33.6, -.7, 3, (-15, 40, 20), 0),
                              (-1.5, 32.9, 3.0, 3, (35, 30, 10), 0), (1.7, 32.8, 2.8, 3, (-30, 20, 35), 0), (4.7, 30.2, .6, 3, (15, 35, 20), 0), (4.2, 30.7, 3.8, 3, (40, -20, 25), 0), (-3.5, 30.8, 4.0, 3, (20, -25, 30), 1),
                              (.2, 30.4, 4.8, 3, (25, 20, 45), 0), (4.7, 28.3, -1.6, 2, (30, 20, 40), 0), (4.5, 30.0, -4.4, 2, (10, 20, 40), 0), (2.6, 27.9, 4.4, 3, (35, 25, 10), 1), (-1.9, 27.8, 4.4, 3, (-25, 15, 35), 1)):
        a.one(H, [x - n / 2, y - n / 2, z - n / 2], [n, n, n], curl(n, dk)(n, n, n), 0, r, [x, y, z], seed=2)
    # ---- the small gold wing over their right ear
    fe = lambda miss: lambda w, h, d: sheet([("GJ" if y < h - miss else "G.") for y in range(h)], d, "G")
    a.one(H, [-5.3, 26.4, -2.0], [1, 3, 3], {"right": ["JGJ", "G3G", "JGJ"], "front": ["G"] * 3, "back": ["J"] * 3, "top": ["G"] * 3, "bottom": ["J"] * 3}, 0, [45, 0, 0], [-4.8, 27.9, -.5], seed=5)
    for q, w, l in (((-6.3, 34.6, 1.0), 2, 1), ((-6.9, 32.9, 3.0), 2, 0), ((-6.8, 30.4, 4.0), 2, 0)): a.strap(H, (-5.0, 28.0, -.4), q, w, 1, fe(2), (-1, 0, -1.3), seed=6, lift=l)
    # ---- wings of flame: a raised arm, six long feathers that hang from it and burn down at their ends, two short ones over the roots
    for s, n in ((-1, "r"), (1, "l")):
        G = "wing_" + n; X = lambda p: (s * p[0], p[1], p[2]); fl = s < 0
        for i, (p, q, w, miss) in enumerate((((12.6, 32.6, 7.2), (22.4, 27.0, 9.4), 4, (3, 1, 0, 1)), ((12.4, 32.2, 7.5), (22.0, 20.0, 9.8), 4, (4, 1, 0, 2)), ((11.6, 31.6, 7.2), (19.4, 13.6, 9.6), 5, (3, 0, 1, 0, 3)), ((10.0, 30.8, 7.5), (15.6, 9.4, 9.8), 5, (2, 1, 0, 2, 4)),
                                             ((8.0, 29.0, 7.0), (11.4, 8.0, 9.2), 5, (3, 0, 2, 1, 4)), ((6.0, 26.4, 6.6), (7.6, 10.6, 8.6), 4, (2, 0, 1, 4)))): a.strap(B, X((*p[:2], 8.4 - .32 * i)), X((*q[:2], 10.4 - .32 * i)), w, 1, plume(miss, fl), (0, 0, -1), seed=20, group=G)      # each lies a third of a pixel before the next, so none cuts through another
        a.strap(B, X((3.2, 20.0, 3.4)), X((8.6, 30.4, 6.8)), 3, 2, lambda w, h, d: four(lambda a_, b_: ["343"[:a_] for y in range(b_)], w, h, d, "4"), seed=21, group=G)
        a.strap(B, X((7.6, 29.4, 6.8)), X((14.2, 33.6, 7.4)), 3, 2, lambda w, h, d: four(lambda a_, b_: ["454"[:a_] for y in range(b_)], w, h, d, "5"), seed=21, group=G)
        for p, q in (((12.0, 32.0, 6.1), (16.8, 24.4, 7.0)), ((8.4, 29.2, 5.8), (10.8, 20.6, 6.6))): a.strap(B, X(p), X(q), 4, 1, plume((2, 0, 1, 2), fl, True), (0, 0, -1), seed=22, group=G)
    return a, a.save("parts")

def armour():
    a = Kit({"armorBody": (0, 24, 0), "armorRightArm": (-5, 22, 0), "armorLeftArm": (5, 22, 0), "armorRightLeg": (-2, 12, 0), "armorLeftLeg": (2, 12, 0), "armorRightBoot": (-2, 12, 0), "armorLeftBoot": (2, 12, 0)}); T = "armorBody"
    # ---- black breastplate with gold lines that rise to points, a thin crack of ember in the middle
    fr = ["kkkkkkkk", "GGkkkkGG", "kGGkkGGk", "kkJGGJkk", "kkk77kkk", "kkk3kkkk", "Gkk32kkG", ".GGGGGG.", "........"]; bk = ["kkkkkkkk", "GGkkkkGG", "kGGkkGGk", "kkJGGJkk", "kkkkkkkk", "kkkkkkkk", "GkkkkkkG", ".GGkkGG.", "..JGGJ.."]; sd = ["kkkk", "GkkG", "kkkk", "kkkk", "kkkk", "kkkk", "GkkG", "JGGJ", "...."]
    a.one(T, [-4, 14.5, -2], [8, 9, 4], {"front": fr, "back": bk, "left": sd, "right": sd, "top": ["kkkkkkkk"] * 4}, .55, seed=4)
    # ---- the scarf: two thick folds held by gold brooches and a braided cord, a roll behind the neck, one long torn end and a short one
    fold = lambda w, h, d: four(lambda q, b: [("oooo" if y % 3 else "rooo")[:q] for y in range(b)], w, h, d, "o")
    for s in (-1, 1): a.strap(T, (s * 5.0, 24.7, .4), (s * .6, 21.6 - .5 * (s > 0), -3.6 - .3 * (s > 0)), 4, 2, fold, (0, 1, -1), seed=8, lift=int(s > 0))
    a.one(T, [-5, 21.6, 1.8], [10, 4, 2], {"back": ["oooooooooo", "rroorrooor", "oooooooooo", "roorroorro"], "front": ["o" * 10] * 4, "top": ["o" * 10] * 2, "left": ["oo"] * 4, "right": ["oo"] * 4, "bottom": ["r" * 10] * 2}, .15, [-14, 0, 0], [0, 23, 2.6], seed=9)
    for s in (-1, 1): a.one(T, [s * 3.9 - 1.5, 20.8, -4.9], [3, 3, 1], {"front": ["JGJ", "G7G", "JGJ"], "left": ["J"] * 3, "right": ["J"] * 3, "top": ["GGG"], "bottom": ["JJJ"]}, -.05, [0, 0, 45], [s * 3.9, 22.3, -4.4], seed=10, lift=1)
    a.one(T, [-3, 20.9, -4.5], [6, 1, 1], {"front": ["GrGrGr"], "top": ["GrGrGr"], "bottom": ["GrGrGr"], "back": ["GrGrGr"]}, .1, seed=11)
    P = [(1.4, 23.0, 3.8), (2.6, 15.6, 5.6), (4.8, 9.0, 7.4), (9.6, 3.8, 10.4)]
    a.strap(T, P[0], P[1], 5, 1, cloth("o", "r"), (0, 0, -1), seed=12, group="scarf_long"); a.strap(T, P[1], P[2], 5, 1, cloth("o", "r"), (0, 0, -1), seed=13, group="scarf_end"); a.strap(T, P[2], P[3], 5, 1, torn("o", "r", (3, 1, 2, 0, 1), ((1, 3), (3, 4))), (0, 0, -1), seed=14, group="scarf_end", lift=1)
    a.strap(T, (-2.4, 23.0, 3.6), (-4.0, 10.8, 5.6), 5, 1, torn("o", "r", (2, 4, 0, 1, 3), ((2, 9),)), (0, 0, -1), seed=15, group="scarf_short")
    # ---- belt with a square buckle, three hip plates on their left, one on their right, red sash in front
    a.one(T, [-2.5, 11.4, -3.6], [3, 3, 1], {"front": ["GGG", "GkJ", "GJJ"], "left": ["J"] * 3, "right": ["G"] * 3, "top": ["GGG"], "bottom": ["JJJ"]}, .05, seed=17, lift=1)
    a.strap(T, (.9, 11.8, -2.9), (1.8, 2.6, -4.0), 4, 1, lambda w, h, d: sheet(["rrrr", "rrrr", "rrrr", "rrrr"] + ["GrrG" if y == 1 else "rGGr" if y == 2 else "rrrr" for y in range(h - 7)] + ["rrrr", "GrrG", ".GG."], d, "r"), seed=18, group="sash")
    lame = lambda w, h, d: sheet(["k" * w] * (h - 2) + ["G" + "k" * (w - 2) + "G", "G" * w], d, "k")
    for i, (p, q, w) in enumerate((((4.4, 12.8, 0), (6.4, 8.4, 0), 5), ((5.4, 9.8, 0), (7.6, 5.0, 0), 6), ((6.4, 6.8, 0), (8.6, 2.0, 0), 6))): a.strap(T, p, q, w, 1, lame, (1, 0, 0), seed=19 + i, lift=1, group="hip_l")
    a.strap(T, (-4.4, 12.8, 0), (-6.6, 6.4, 0), 5, 1, lame, (-1, 0, 0), seed=22, lift=1, group="hip_r")
    # ---- right shoulder: two black plates with gold rims; left shoulder: the scarf falls over it
    cup = lambda w, h: ["k" * w, "k" * w, "G" + "k" * (w - 2) + "G", "G" * w]
    a.one("armorRightArm", [-8, 21.4, -2.5], [4, 4, 5], four(cup, 4, 4, 5, "k"), .5, [0, 0, 14], [-6, 23, 0], seed=24, lift=1); a.strap("armorRightArm", (-7.6, 22.4, 0), (-9.6, 17.6, 0), 5, 1, lame, (-1, .3, 0), seed=25, lift=1)
    def shawl(w, h): m = (0, 2, 1, 0, 2)[:w] if w == 5 else (1, 0, 2, 0); return ["".join("." if y >= h - m[x] else "4" if y == h - 1 - m[x] else "3" if x % 3 == 1 else "o" for x in range(w)) for y in range(h)]
    a.one("armorLeftArm", [4, 18.2, -2.5], [4, 6, 5], four(shawl, 4, 6, 5) | {"top": ["oooo"] * 5}, .45, [0, 0, -9], [4.5, 24, 0], seed=26, lift=2, group="drape")
    gl = lambda w, h: ["G" * w, "k" + "G" * (w - 2) + "k", "k" * w, "k" * w, "J" * w, "k" * w]
    for s, b in ((-1, "armorRightArm"), (1, "armorLeftArm")): a.one(b, [-7 if s < 0 else 4, 14, -2], [3, 6, 4], four(gl, 3, 6, 4), .4, seed=27)
    bt = lambda w, h: ["kkkk", "kkkk", "kGGk", "GGGG", "kkkk", "kkkk", "kkkk", "JJJJ"]
    for s, b in ((-1, "armorRightBoot"), (1, "armorLeftBoot")): a.one(b, [-4 if s < 0 else 0, 0, -2], [4, 8, 4], four(bt, 4, 8, 4) | {"bottom": ["bbbb"] * 4}, .38 if s < 0 else .4, seed=28)
    return a, a.save("armour")

# the moving groups: (name, file, what tools/followers/bake_looks.py's g() takes after the selection)
MOVE = {"wing_r": "(2, -6, 3), 84, pivot=(-3.2, 21, 3.4)", "wing_l": "(2, 6, -3), 84, pivot=(3.2, 21, 3.4)", "scarf_long": "(4, 0, 2), 58, out=1, pivot=(1.4, 23, 3.8), walk=(4, (14, 0, 0), 1)", "scarf_end": "(8, 0, 5), 58, 8, out=1, pivot=(2.6, 15.6, 5.6), parent={scarf_long}",
        "scarf_short": "(5, 0, -3), 50, 14, out=1, pivot=(-2.4, 23, 3.6), walk=(4, (14, 0, 0), 1)", "sash": "(-3, 0, 2), 46, out=1, pivot=(.9, 11.8, -2.9), walk=(2, (-1.15, 0, 0), 75)", "hip_l": "(0, 0, 3), 66, out=1, pivot=(4.4, 12.8, 0)", "hip_r": "(0, 0, -3), 66, 20, out=1, pivot=(-4.4, 12.8, 0)", "drape": "(0, 0, 3), 62, out=1, pivot=(4.5, 24, 0)"}
if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); p, np_ = parts(); q, nq = armour(); n = np_[0] + nq[0]; print("cubes", np_[0], "+", nq[0], "=", n, f" glow {(np_[1] + nq[1]) / (np_[2] + nq[2]):.1%} of the pieces' texels"); assert n <= 65, n
    sel = {g: (kind, bone, min(i), max(i)) for kind, k in (("parts", p), ("armour", q)) for (g, bone), i in k.marks.items()}; order = list(MOVE); short = {"x_body": "B", "x_head": "H", "armorBody": "AB", "armorLeftArm": "LA"}
    row = ", ".join(f'g("{g.split("_")[0]}", (*{short[sel[g][1]]}, {sel[g][2]}, {sel[g][3]}), {MOVE[g].format(**{o: i for i, o in enumerate(order)})})' for g in order)
    open(os.path.join(HERE, "groups.txt"), "w").write(f'    "{ID}": [{row}],\n# idle stance: sword low and out to their right, weight on the left leg; the wings breathe (up and out once in 84 ticks), every few breaths they snap open a hand wider and settle, and the head lifts with them\n')
