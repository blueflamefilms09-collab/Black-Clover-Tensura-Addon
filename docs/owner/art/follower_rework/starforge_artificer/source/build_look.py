"""Starforge Artificer, new look (PREVIEW, not in the mod): skin, dreadlocks, armour, forge arm, star-anvil, coat, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (rule 15 fallback): not Blender, not Blockbench.
  python3 -B build_look.py   -> ../model/        The model faces -z, their right hand is -x, 1 texel = 1 unit."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model"); ID = "starforge_artificer"
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
import numpy as np
from PIL import Image
from skin_kit import Skin, Armour, hexrgb
from heads import paint_head

FIRE = ["#ff8a1e", "#ffb03a", "#ffcf5c", "#ffe79a", "#fff6d8"]                             # star light: the glow mask takes this row and nothing else
MATS = {"s": ["#5a2a1e", "#7a3c2a", "#965036", "#b06644", "#ca855c"], "h": ["#8f7f86", "#b3a3a6", "#d3c6c4", "#ebe2dc", "#fffaf2"], "r": ["#3c0c18", "#5e1220", "#84192a", "#a82734", "#cc4040"],
        "n": ["#14162a", "#1e2340", "#2b3358", "#3c4772", "#56648f"], "c": ["#431b14", "#71351c", "#a4562a", "#cc7c3c", "#efb06a"], "b": ["#1f1214", "#33201c", "#4c3024", "#694430", "#8a6142"],
        "k": ["#15131b", "#221f2a", "#34303d", "#4b4654", "#6a6472"], "w": ["#a08a78", "#c0ab94", "#dccab0", "#efe2ca", "#fdf6e4"], "x": FIRE}
FLAT = {"W": "#f6eee6", "V": "#e2d5ce", "U": "#c9b8b4", "Y": "#978589", "1": "#ff8a1e", "2": "#ffcf5c", "3": "#fff6d8", "R": "#8c1e2e", "S": "#6a1423", "T": "#a92d39", "B": "#5a3828", "E": "#3c261f", "G": "#3a3644", "J": "#565062", "O": "#ff7a2a", "Q": "#d9531c", "q": "#a83a18", "C": "#eab05e", "D": "#8a481f"}       # hair and its dyed ends: flat, no shading noise
MATS |= {k: [v] * 5 for k, v in FLAT.items()}

# ------------------------------------------------------------------ skin
class Paint(Skin):
    def px(self, part, face, x, y, col, over=False): super().px(part, face, x, y, FLAT.get(col, col) if isinstance(col, str) else col, over)
def skin():
    s = Paint(MATS); paint_head(s, "asta", "#c8641a", "#ffc24a", "#1c1024", "#d9c4b0"); F = lambda x, y, c, o=False: s.px("head", "front", x, y, c, over=o)
    for y in range(8):
        for x in range(8):
            F(x, y, None, True); F(x, y, ("s", 2 if x in (0, 7) or y == 7 else 3) if y > 0 else "V")
    # the laugh of the card: slanted dark brows, narrow golden eyes, raised cheeks, white teeth in an open mouth
    lash, brow = "#33161c", "#5e302a"
    for m in (lambda x: x, lambda x: 7 - x):
        for (x, y), c in {(1, 2): brow, (2, 3): lash, (1, 3): lash, (1, 4): "#fff6e6", (2, 4): "#ff9c1e", (1, 5): ("s", 4), (2, 5): ("s", 3)}.items(): F(m(x), y, c)
    for x in range(2, 6): F(x, 6, "#fffaf0"); F(x, 7, "#5a1420" if x in (2, 5) else "#b03a40")
    F(1, 5, "#6a2a24"); F(6, 5, "#6a2a24"); F(0, 6, "#ffb03a")                                            # the small gold star on one cheek
    F(3, 2, "#e0943e"); F(4, 2, "#e0943e")                       # the sun sign on the brow
    for x in (0, 1, 6, 7): F(x, 1, "V" if x in (1, 6) else "U")
    for x in (0, 7): F(x, 1, "W", True); F(x, 0, "W", True)
    for x in (1, 2, 5, 6): F(x, 0, "W" if x % 2 else "V", True)
    # hair pulled back in rows; short at the ear, down to the neck behind
    for f, rows in {"right": (8, 8, 7, 7, 6, 4, 4, 3), "left": (3, 4, 4, 6, 7, 7, 8, 8), "back": (8,) * 8}.items():
        for x in range(8):
            for y in range(8):
                on = y < rows[x]; c = "WVUV"[(x + y // 2) % 4]; s.px("head", f, x, y, c if on else ("s", 2)); s.px("head", f, x, y, ("U" if c == "W" else "W") if on and (x + y) % 2 and y < rows[x] - 1 else None, over=True)
    for x in range(8):
        for y in range(8): s.px("head", "top", x, y, "UVWV"[(x + y // 3) % 4]); s.px("head", "top", x, y, "W" if (x + y) % 3 == 0 else None, over=True)
    # dark blue vest, high cream shirt under it, copper lacing; leather waist
    B = ["nnnn|nnssssnn|nnnn|nnnnnnnn", "nnnn|nwwsswwn|nnnn|nnnnnnnn", "nnnn|nwwwwwwn|nnnn|nnnnnnnn", "nnnn|nnwccwnn|nnnn|nnnnnnnn", "nnnn|nncnncnn|nnnn|nnnnnnnn"] + ["nnnn|nnncwnnn|nnnn|nnnnnnnn", "nnnn|nnnwcnnn|nnnn|nnnnnnnn"] * 2 + ["bbbb|bbbbbbbb|bbbb|bbbbbbbb"] * 2 + ["nnnn|nnnnnnnn|nnnn|nnnnnnnn"]
    s.strip("body", B, seed=11, folds=.12); s.cap("body", "top", ["nnnnnnnn"] * 4); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    N = "....|........|....|........"; s.strip("body", [N] * 4 + ["cccc|cc....cc|cccc|cccccccc"] + [N] * 7, over=True, seed=9, lift=1)
    # right arm: red sleeve, forge glove; left arm: what shows of the machine
    R, K = "rrrr|rrrr|rrrr|rrrr", "kkkk|kkkk|kkkk|kkkk"; M = "....|....|....|...."
    s.strip("arm_r", [R] * 7 + ["cccc|cccc|cccc|cccc", K, "JJJJ|JJJJ|JJJJ|JJJJ", "JCJC|CJCJ|JCJC|GGGG", "GJGJ|JGJG|GJGJ|JGJG", "GGGG|GGGG|GGGG|GGGG"][:5], seed=5, mirror=False, folds=.2); s.cap("arm_r", "top", ["rrrr"] * 4, mirror=False); s.cap("arm_r", "bottom", ["GGGG", "JJJJ", "GGGG", "JJJJ"], mirror=False)
    s.strip("arm_r", [M] * 9 + [M, "JCJ.|.C.C|JCJ.|....", M], over=True, seed=3, lift=1, mirror=False)
    s.strip("arm_l", [R] * 4 + ["cccc|cccc|cccc|cccc"] + [K] * 4 + ["cccc|cccc|cccc|cccc"] + [K] * 2, seed=6, mirror=False, folds=.1); s.cap("arm_l", "top", ["rrrr"] * 4, mirror=False); s.cap("arm_l", "bottom", ["kkkk"] * 4, mirror=False)
    # dark trousers, tall leather boots
    n, b = "nnnn|nnnn|nnnn|nnnn", "bbbb|bbbb|bbbb|bbbb"; s.strip("leg_r", [n] * 6 + ["cccc|cccc|cccc|cccc"] + [b] * 4 + ["kkkk|kkkk|kkkk|kkkk"], seed=6, folds=.2); s.cap("leg_r", "top", ["nnnn"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", [M] * 8 + ["cccc|c..c|cccc|c..c"] + [M] * 3, over=True, seed=12, lift=0)
    s.save(os.path.join(OUT, ID + ".png"))

# ------------------------------------------------------------------ turned cubes: a strip from p (its root and pivot) to q
def euler(R): return [round(math.degrees(v), 2) + 0. for v in (-math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), -math.atan2(R[1, 0], R[0, 0]))]       # the inverse of skin_render.rot
def frame(down, front): y = -np.array(down, float); y /= np.linalg.norm(y); f = np.array(front, float); f -= y * (f @ y); z = -f / np.linalg.norm(f); return np.stack([np.cross(y, z), y, z], 1)
def strap(a, bone, p, q, w, d, art, front=(0, 0, -1), over=.6, inflate=0, **k):
    p, q = np.array(p, float), np.array(q, float); n = max(1, round(np.linalg.norm(q - p) + over)); a.box(bone, [p[0] - w / 2, p[1] - n, p[2] - d / 2], [w, n, d], art(w, n, d), inflate, euler(frame(q - p, front)), [round(v, 3) for v in p], mirror=False, **k)
def four(f, w, h, d, cap=None): return {"front": f(w, h), "back": f(w, h), "left": f(d, h), "right": f(d, h)} | ({"top": [cap * w] * d, "bottom": [cap * w] * d} if cap else {})
def plate(rows, d, edge=None, back=None):
    """a thin piece from its front picture; the edges follow the outer pixels of each row"""
    return {"front": rows, "back": back or [r[::-1] for r in rows], "right": [(r[0] if edge is None or r[0] == "." else edge) * d for r in rows], "left": [(r[-1] if edge is None or r[-1] == "." else edge) * d for r in rows], "top": [(edge or rows[0][0]) * len(rows[0])] * d, "bottom": ["".join(edge or c if c != "." else "." for c in rows[-1])] * d}
def rim(w, h, m, e="c", stud=""):
    """a plate of m with a border of e, studs in its corners"""
    return ["".join((stud or e) if x in (0, w - 1) and y in (0, h - 1) else e if x in (0, w - 1) or y in (0, h - 1) else m for x in range(w)) for y in range(h)]
def web(w, h, m, s=0, edge=""):
    """the red star cloth of the card: a net of darker seams with a gold knot where they cross"""
    def at(x, y):
        a, b = (x + y + s) % 7 == 0, (x - y + s) % 7 == 0; return "C" if a and b else "S" if a or b else "RRTRR"[(x + s) % 5]
    R = [[at(x, y) for x in range(w)] for y in range(h)]
    if edge: R[-1] = list(edge * w)
    return ["".join(r) for r in R]
def dread(dyed=False, clasp=False, s=0):
    """one lock: light, with the turns of the twist; the broad ones are two locks side by side with a dark groove; dyed = runs out into the orange end; clasp = a gold ring"""
    def fn(a, b):
        R = [["Y" if a > 2 and x == a // 2 - (a == 4) else "V" if (y + s + (x > a // 2) * 2) % 4 == 0 else "UW"[x < a - 1 or a < 3 and y % 2] for x in range(a)] for y in range(b)]
        if clasp: R[1] = ["C"] * a; R[2 if b > 4 else 1] = ["D" if x % 2 else "C" for x in range(a)]
        if dyed:
            for y in range(b):
                k = y - (b - 4)
                if k >= 0: R[y] = [("O" if k == 0 and (x + s) % 2 else "V") if k == 0 else ("Q" if (y + s - x) % 4 == 0 else "O") if k < 3 else "Q" for x in range(a)]
        return ["".join(r) for r in R]
    return lambda w, h, d: four(fn, w, h, d) | {"top": ["W" * w] * d, "bottom": [("q" if dyed else "U") * w] * d}

GROUPS = {}
def group(a, name, bone, build, motion): n = len(a.cubes[bone]); build(); GROUPS[name] = {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1], "motion": motion}

def parts():
    a = Armour(MATS); H, B = "armorHead", "armorBody"
    def lock(root, az, el1, l1, el2, l2, w1=2, w2=2, clasp=False, s=0, bend=0):
        """a dreadlock from its root: az 0 = to the front, 90 = their left, 180 = back; el = up from level; two lengths, the second hangs and curls"""
        def way(z, e): z, e = math.radians(z), math.radians(e); return np.array((math.sin(z) * math.cos(e), math.sin(e), -math.cos(z) * math.cos(e)))
        p = np.array(root, float); q = p + way(az, el1) * l1; r = q + way(az + bend, el2) * l2; f = (0, 1, .01)
        strap(a, H, p, q, w1, min(w1, 3) if w1 < 4 else 2, dread(False, clasp, s), f, .8, s % 3 * .04, seed=1); strap(a, H, q, r, w2, w2, dread(True, False, s + 1), f, .3, s % 2 * -.08, seed=1)
    # the crown: big locks that leap up and out from the parting like the rays of a star, all longer on their right as in the card
    group(a, "crown_right", H, lambda: [lock(*k, s=i) for i, k in enumerate((((-1.4, 31.6, -2.0), -72, 24, 6, -26, 5.5, 3), ((-1.4, 31.6, .6), -98, 30, 6.5, -4, 6, 4, 2, True), ((-1.4, 31.6, 2.4), -132, 19, 6, -28, 6, 4), ((-.2, 31.6, 3), -168, 10, 5.5, -44, 6, 4)))], "4 deg back, 3 deg sideways, period 70")
    group(a, "crown_left", H, lambda: [lock(*k, s=i + 4) for i, k in enumerate((((1.6, 31.6, -1.8), 74, 22, 5.5, -40, 5, 3), ((1.4, 31.6, .8), 104, 27, 5.5, -18, 5.5, 4), ((1.5, 31.6, 2.6), 140, 14, 5.5, -36, 5.5, 4, 2, True)))], "the same, 9 ticks later, period 66")
    # the middle: over the ears and round the back
    group(a, "mane_right", H, lambda: [lock(*k) for k in (((-3.4, 29.8, -1.8), -80, 0, 4.5, -52, 5, 3, 2, True, 2), ((-3.4, 29.6, 1.0), -104, -6, 5.5, -38, 5.5, 4, 2, False, 0), ((-3, 29.6, 3.4), -142, -20, 5, -58, 4.5, 4, 2, True, 1))], "5 deg, period 58")
    group(a, "mane_left", H, lambda: [lock(*k) for k in (((3.4, 29.6, -.8), 88, -8, 4.5, -60, 4.5, 3, 2, False, 1), ((3.4, 29.4, 2.2), 118, -14, 5, -52, 5, 4, 2, True, 0), ((1.0, 29.8, 3.6), 168, -26, 4.5, -62, 3.5, 4, 2, False, 2))], "5 deg, period 62")
    # the lowest row ends at the collar, one length each
    low = dread(True, False, 1); group(a, "nape", H, lambda: [strap(a, H, p, q, 2, 2, low, (0, 0, 1), .4, seed=1) for p, q in (((-4.4, 27.6, 1.0), (-7.0, 23.4, 1.6)), ((-2.6, 27.6, 4.2), (-4.6, 23.6, 6.4)), ((2.8, 27.6, 4.2), (4.8, 23.4, 6.2)), ((4.4, 27.6, 1.6), (6.6, 23.2, 3.0)))], "4 deg outward, period 54")
    # the fringe: it falls to the sides of the brow and leaves the face free
    group(a, "fringe", H, lambda: [strap(a, H, p, q, w, 1, dread(dy, cl, i), (0, 0, -1), .2, seed=1) for i, (p, q, w, dy, cl) in enumerate((((-1.0, 32.6, -4.5), (-4.4, 28.8, -5.1), 2, False, False), ((-4.7, 29.6, -4.4), (-6.2, 26.0, -4.6), 2, True, True), ((1.4, 32.6, -4.5), (4.4, 29.6, -5.0), 2, False, False), ((4.7, 30.2, -4.4), (6.0, 26.8, -4.5), 2, True, False)))], "2 deg, period 64")
    # ---- on the back: the star-anvil in its harness, and the young star that turns above it inside one gold ring
    one = lambda *k, **q: a.box(*k, mirror=False, **q)
    top = {"front": ["kkkkkkkk"] * 2, "back": ["cCkkkkCc", "kkkkkkkk"], "left": ["ckc", "kkk"], "right": ["ckc", "kkk"], "top": ["cccccccc", "ck1221kc", "cccccccc"], "bottom": ["k" * 8] * 3}
    one(B, [-4, 17, 4.6], [8, 2, 3], top, .15, seed=3, lift=1); one(B, [-7, 17.7, 5.1], [3, 1, 2], "k", .1, seed=4, lift=1)
    one(B, [-2, 14.6, 4.6], [4, 3, 3], {"back": ["kkkk", "k12k", "kkkk"], "left": ["kkk"] * 3, "right": ["kkk"] * 3}, 0, seed=5, lift=0); one(B, [-3.5, 12.6, 4.1], [7, 2, 4], four(lambda w, h: ["c" * w, "k" * w], 7, 2, 4, "k"), .05, seed=6, lift=1)
    group(a, "star", B, lambda: one(B, [-1.5, 20.2, 4.9], [3, 3, 3], four(lambda w, h: ["121", "232", "121"], 3, 3, 3) | {"top": ["121", "232", "121"], "bottom": ["121", "232", "121"]}, -.1, [45, 0, 45], [0, 21.7, 6.4], seed=7), "turns 1.5 deg a tick over the anvil and bobs half a pixel")
    ring = ["..CCC..", ".C...C.", "C.....C", "C.....C", "C.....C", ".C...C.", "..CCC.."]; group(a, "star_ring", B, lambda: one(B, [-3.5, 18.2, 5.9], [7, 7, 1], plate(ring, 1), -.25, [28, 0, 20], [0, 21.7, 6.4], seed=7), "turns the other way in its own plane, 0.75 deg a tick")
    # earrings: a gold hoop with a star needle, one a side
    hoop = ["CCC", "C.C", "CCC", ".D."]; group(a, "earrings", H, lambda: [one(H, [s * 4.9 - .5, 21.6, -2.6], [1, 4, 3], {f: hoop for f in ("left", "right")} | {f: ["C", ".", "C", "."] for f in ("front", "back")} | {"top": ["C"] * 3}, -.2, seed=2) for s in (-1, 1)], "8 deg, period 34")
    return a

def armour():
    a = Armour(MATS); B, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"; one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # ---- high open collar: dark blue, copper edge, red inside; it stands away from the jaw
    for s in (-1, 1): one(B, [s * 4.7 - .5, 22.6, -4.4], [1, 5, 7], {"right" if s < 0 else "left": rim(7, 5, "n", "c", "C"), "left" if s < 0 else "right": rim(7, 5, "r"), "front": list("Ccnnn"), "back": list("Ccnnn"), "top": ["c"] * 7}, 0, [0, s * -9, s * 13], [s * 4.7, 22.6, 1.5], seed=2, lift=1)
    one(B, [-5, 22.4, 2.6], [10, 4, 1], plate(["r" * 10] * 4, 1, "c", rim(10, 4, "n", "c", "C")), 0, [-16, 0, 0], [0, 22.4, 3], seed=3, lift=1)
    # ---- coat body: open in front, harness straps, the small sun-furnace where they cross
    front = ["nnc....cnn", "nnc....cnn", "nnnc..cnnn", "bnnccccnnb", ".bnc..cnb."] + [".nc....cn."] * 3 + [".n......n."]
    back = ["nbbnnnnbbn", "nnbbnnbbnn", "nnnbbbbnnn", "nnnbbbbnnn", "nnbbnnbbnn", "nbbnnnnbbn", "nbnnnnnnbn", "nnnnnnnnnn", "cccccccccc"]
    one(B, [-5, 14, -3], [10, 9, 6], {"front": front, "back": back, "left": ["nnnnnn"] * 8 + ["cccccc"], "right": ["nnnnnn"] * 8 + ["cccccc"], "top": ["nnnnnnnnnn"] * 4 + ["nnn....nnn"] * 2}, -.15, seed=8)
    one(B, [-2.5, 16.2, -4.0], [5, 5, 1], plate(["..c..", ".c2c.", "c232c", ".c2c.", "..c.."], 1), .1, seed=2, lift=1)
    # ---- waist: broad belt with the gear buckle, a second belt that hangs aslant
    one(B, [-5, 12, -3], [10, 2, 6], four(lambda w, h: ["b" * w, "bCbb"[:4] * 2 + "bb" if w == 10 else "bbCbbb"], 10, 2, 6, "b"), -.05, seed=13, lift=0)
    gear = ["C.C.C", ".CCC.", "CCECC", ".CCC.", "C.C.C"]; one(B, [-1.0, 10.6, -4.1], [5, 5, 1], plate(gear, 1), -.35, seed=5, lift=1)
    strap(a, B, (-5.4, 13.0, -3.6), (2.0, 10.6, -3.9), 2, 1, lambda w, h, d: {"front": ["bb", "bb", "cc", "bb", "Cb", "bb", "bb", "bb", "bb"][:h], "left": ["c"] * h, "right": ["c"] * h, "back": ["bb"] * h}, over=.4, inflate=-.1, seed=5)
    # ---- skirts of the coat: dark blue in front with the drawn sun, red star cloth behind and between
    sun = ["cnnnnn", "cnnnnn", "cnnCnn", "cCnCnC", "cnCDCn", "cCCDCC", "cnCDCn", "cCnCnC", "cnnCnn", "cnnnnn", "cccccc"]
    group(a, "skirt_front", B, lambda: (one(B, [-1.6, 2.6, -3.3], [4, 10, 1], plate(web(4, 9, "r", 1) + ["r.r."], 1), 0, [-4, 0, 0], [0, 12.6, -2.8], seed=8), one(B, [-6, 1.4, -4.0], [5, 11, 1], plate(["nnnnc"] * 10 + ["ccccc"], 1, "c", ["rrrrr"] * 11), 0, [-6, 0, 6], [-3, 12.4, -3.5], seed=9), one(B, [1, .6, -4.1], [6, 11, 1], plate(sun, 1, "c", ["rrrrrr"] * 11), 0, [-7, 0, -7], [3, 11.6, -3.6], seed=10)), "each panel 4 deg and with its own leg")
    fall = lambda w, h, s: {"back": web(w, h, "r", s, "c"), "front": ["n" * w] * h, "left": ["c"] * h, "right": ["c"] * h, "bottom": ["c" * w]}
    group(a, "coat_tails", B, lambda: (one(B, [-6.2, .8, 2.4], [5, 12, 1], fall(5, 12, 0), 0, [12, 0, 9], [-3, 12.8, 2.9], seed=6), one(B, [1.2, .8, 2.4], [5, 12, 1], fall(5, 12, 3), 0, [12, 0, -9], [3, 12.8, 2.9], seed=7), one(B, [-2.5, .2, 2.9], [5, 13, 1], fall(5, 13, 1), 0, [7, 0, 0], [0, 13.2, 3.2], seed=5)), "4 deg outward and with the stride, periods 72 to 84")
    for s in (-1, 1): one(B, [s * 5.2 - .5, 2.4, -2.6], [1, 10, 5], {("right" if s < 0 else "left"): rim(5, 10, "n"), ("left" if s < 0 else "right"): ["rrrrr"] * 10, "front": ["c"] * 10, "back": ["c"] * 10, "bottom": ["c"] * 5}, 0, [0, 0, -s * -14], [s * 4.9, 12.4, 0], seed=4)
    # ---- the smith's things: tool case with tongs and punch at the right hip, a little ringed star on a chain in front
    one(B, [-8.8, 6.4, -2.6], [3, 5, 4], four(lambda w, h: ["C" * w, "E" * w, "B" * w, "B" * w, "E" * w], 3, 5, 4, "E"), 0, [0, 0, 8], [-7, 11, 0], seed=3, lift=1)
    one(B, [-8.6, 9.0, -1.8], [2, 5, 2], four(lambda w, h: ["C" * w, "k" * w, "c" * w, "k" * w, "k" * w], 2, 5, 2, "c"), -.3, [0, 0, 8], [-7, 11, 0], seed=3, lift=1)
    ring = [".CCC.", "C...C", "C.2.C", "C...C", ".CCC."]
    group(a, "pendant", B, lambda: (one(B, [-4.0, 8.4, -5.2], [1, 3, 1], {f: ["C", "D", "C"] for f in ("front", "back", "left", "right")}, -.25, seed=1), one(B, [-6, 4.0, -5.2], [5, 5, 1], plate(ring, 1), -.1, [0, 0, 0], [-3.5, 6.5, -4.7], seed=1, lift=1), one(B, [-6, 4.0, -5.2], [5, 5, 1], plate(ring, 1), -.15, [0, 90, 0], [-3.5, 6.5, -4.7], seed=1, lift=1)), "8 deg on its chain, period 46")
    # ---- shoulders: two plates a side, copper-bound, the lower one red
    for s, X in ((-1, RA), (1, LA)):
        out = "right" if s < 0 else "left"
        one(X, [-10.8 if s < 0 else 4.8, 20.8, -3.5], [6, 4, 7] if 0 else [6, 3, 7], four(lambda w, h: ["n" * w, "n" * w, "C" + "c" * (w - 2) + "C"], 6, 3, 7) | {"top": rim(6, 7, "n", "c", "C")}, .1, [0, 0, s * -14], [s * 5, 23, 0], seed=2, lift=1)
        one(X, [-9.8 if s < 0 else 4.8, 18.4, -3.0], [5, 3, 6], four(lambda w, h: web(w, h, "r", 1), 5, 3, 6, "S"), .1, [0, 0, s * -7], [s * 6, 21, 0], seed=3)
    # ---- right arm: the full red sleeve with the star net, copper bracelet, forge glove
    one(RA, [-9.2, 15.7, -3.0], [6, 5, 6], four(lambda w, h: web(w, h, "r", 2), 6, 5, 6, "r"), .1, seed=9); one(RA, [-8.6, 14.7, -2.5], [5, 2, 5], four(lambda w, h: ["c" * w, "C" + "D" * (w - 2) + "C"], 5, 2, 5, "c"), .05, seed=5, lift=1)
    # ---- left arm: the mechanical forge arm. Elbow wheel, barrel with a furnace window, piston, wrist, plated fist with three fingers
    one(LA, [3.6, 15.6, -2.5], [5, 3, 5], four(lambda w, h: ["G" * w, "J" * w, "G" * w], 5, 3, 5, "G"), 0, seed=5, lift=1)
    wheel = ["ckkc", "kCCk", "kCCk", "ckkc"]; one(LA, [8.6, 15.0, -2.0], [1, 4, 4], {f: wheel for f in ("left", "right")} | {f: list("ckkc") for f in ("front", "back")} | {"top": ["c"] * 4, "bottom": ["c"] * 4}, -.05, seed=4, lift=1)
    win = ["cccccc", "GC11CG", "GC22CG", "GC11CG", "", "cccccc"]; vent = ["cccccc", "GGGGGG", "G1G1G1", "G2G2G2", "", "cccccc"]
    one(LA, [3.3, 10.8, -3.0], [6, 5, 6], {"front": [r for i, r in enumerate(vent) if i != 4], "left": [r for i, r in enumerate(win) if i != 4], "back": ["c" * 6] + ["GGGGGG", "GJJJJG", "GGGGGG"] + ["c" * 6], "right": ["c" * 6] + ["GGGGGG"] * 3 + ["c" * 6], "top": ["k" * 6] * 6, "bottom": ["k" * 6] * 6}, 0, seed=6, lift=1)
    one(LA, [8.7, 12.4, 1.2], [1, 6, 1], {f: list("CkkkkC") for f in ("front", "back", "left", "right")}, .1, seed=2, lift=1)
    one(LA, [3.5, 8.2, -2.6], [5, 3, 5], four(lambda w, h: ["J" * w, "JCJCJ", "G.G.G"], 5, 3, 5), .1, seed=8, lift=2)
    return a

def glow(a, name):
    hot = {hexrgb(c) for c in FIRE}; g = Image.new("RGBA", a.img.size); n = t = 0
    for y in range(128):
        for x in range(128):
            p = a.img.getpixel((x, y)); t += p[3] > 0
            if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name + "_glow.png")); return n, t

if __name__ == "__main__":
    skin(); p = parts(); n1 = ID + "_parts"; p.save(os.path.join(OUT, n1), kit=True); [g.update(file=n1, bone=Armour.KIT[g["bone"]]) for g in GROUPS.values()]
    q = armour(); n2 = ID + "_armour"; q.save(os.path.join(OUT, n2)); [g.setdefault("file", n2) for g in GROUPS.values()]
    json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); n = [sum(map(len, x.cubes.values())) for x in (p, q)]; g = [glow(p, n1), glow(q, n2)]; print("cubes", n, sum(n), "glow", g, "rows used", p.row, q.row)
    assert sum(x for x, _ in g) / sum(x for _, x in g) < .05, "glow over 5 %"
    if not os.environ.get("DRAFT"): assert sum(n) <= 75, "limit is 75 cubes"
