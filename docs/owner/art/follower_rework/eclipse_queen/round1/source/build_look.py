"""Eclipse Queen, PREVIEW ONLY: skin + geo pieces. Script-made (fallback, CLAUDE.md rule 15): written by this script, not modelled in Blender or Blockbench. The sceptre is Blender: build_sceptre.py.
python3 -B build_look.py -> ../model/eclipse_queen.png (+ _glow, eyes and brow mark), eclipse_queen_parts.*, eclipse_queen_armour.*, moving_groups.json"""
import json, math, os, sys
import numpy as np
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(D, *[".."] * 6, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import rot
out = lambda n: os.path.join(D, "..", "model", n)
MATS = {"s": ["#4a2820", "#653a2b", "#7d4a36", "#935b42", "#aa7050"], "h": ["#b7a6b3", "#d9ccd5", "#efe7ec", "#faf5f8", "#fffefd"], "k": ["#0d0a0f", "#17131a", "#221c25", "#2f2831", "#40373f"],
        "g": ["#7c4a16", "#b07622", "#d9a13a", "#f2c558", "#ffe594"], "c": ["#86d2e4", "#b6eef6", "#ffd2e8", "#ecfcff", "#ffffff"]}
# y = lit gold edge, d = dark crystal of the crown, n = the black sun, r = robe lining (warm bronze), m = moon, F = the burning rim, G = what gives light, q = quiet gold line on cloth
EXTRA = {"y": ["#e0a02c", "#efb23a", "#fbc64c", "#ffd766", "#ffe791"], "d": ["#2a2029", "#3a2e38", "#51424e", "#6e5b68", "#907b88"], "C": ["#4fb4cf", "#6cc9de", "#8cdcea", "#aeeaf3", "#d0f6fa"], "P": ["#e08fbb", "#eda6ca", "#f7bfd9", "#fdd5e6", "#ffe8f2"], "n": ["#050407", "#070509", "#0a070c", "#0e0a10", "#141016"], "r": ["#2c1c18", "#402a20", "#573a28", "#6f4c32", "#8a6240"],
         "m": ["#b7a49d", "#c2b0a9", "#ccbcb5", "#d6c8c2", "#e0d5cf"], "F": ["#b5450e", "#dc6a16", "#f59327", "#ffb845", "#ffd573"], "G": ["#ffdf8a", "#ffe9a8", "#fff1c4", "#fff8e0", "#fffdf4"], "M": ["#e9dbd6", "#f3e8e4", "#fbf3f0", "#fffaf8", "#ffffff"], "q": ["#5f3d18", "#7a511e", "#956626", "#ab7930", "#c08c3c"]}
FACES = ("front", "back", "left", "right")

def skin():
    s = Skin(MATS, slim=True); paint_head(s, "folgen", "#e6ecff", "#ffffff", "#1b1216", "#d5d9ec")
    s.px("head", "front", 3, 2, ("g", 3)); s.px("head", "front", 4, 2, ("g", 3)); s.px("head", "front", 2, 1, ("g", 2)); s.px("head", "front", 5, 1, ("g", 2))      # the crescent on the brow
    s.px("head", "front", 3, 6, "#a4524a"); s.px("head", "front", 4, 6, "#a4524a")      # the mouth
    for o, i, c in ((1, 2, 0), (6, 5, 7)): s.px("head", "front", o, 4, "#ffffff"); s.px("head", "front", i, 4, "#ffffff"); s.px("head", "front", i, 5, "#dfe4f6"); s.px("head", "front", o, 5, "#d99a45"); s.px("head", "front", c, 3, "#1b1216")      # white eyes without iris, wide to the outside, a gold line under them
    for x, y in ((2, 1), (3, 1), (4, 1), (5, 1), (2, 2), (3, 2), (4, 2), (5, 2), (2, 3)): s.px("head", "front", x, y, None, over=True)
    f = ["skkkkkks", "ssgkkgss", "ssssssss", "ssssssss", "gggggggg", "kkkkkkkk", "kkkkkkkk", "kkkkkkkk", "kkkkkkkk", "kkkkkkkk", "gggggggg", "kkkkkkkk"]
    b = ["skkkkkks", "ssgggggs", "ssssssss", "ssssssss", "gggggggg", "kkkkkkkk", "kkgkkgkk", "kkkggkkk", "kkkggkkk", "kkgkkgkk", "gggggggg", "kkkkkkkk"]
    s.strip("body", [f"{x[0] * 4}|{x}|{x[0] * 4}|{y}" for x, y in zip(f, b)], seed=3, folds=.16); s.cap("body", "top", ["ssssssss"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    row = lambda c: "|".join([c * 4, c * 3, c * 4, c * 3]); no = "....|...|....|..."
    s.strip("arm_r", [row(c) for c in "ssssssssssss"], seed=5, folds=.16); s.cap("arm_r", "top", ["sss"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    s.strip("arm_r", [no] * 11 + ["g.g.|g.g|.g.g|..."], over=True, seed=6)                                                                                # gold nails
    leg = lambda c: "|".join([c * 4] * 4); none = "....|....|....|...."
    s.strip("leg_r", [leg(c) for c in "kkkkkkkkgkkk"], seed=7, folds=.2); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", [none] * 9 + ["gggg|g..g|gggg|gggg", "....|.gg.|....|....", "....|g..g|....|...."], over=True, seed=8)
    im = s.save(out("eclipse_queen.png")); e = Image.new("RGBA", (64, 64))
    for x, y in ((9, 12), (10, 12), (13, 12), (14, 12), (10, 13), (13, 13), (11, 10), (12, 10), (10, 9), (13, 9)): e.putpixel((x, y), im.getpixel((x, y)))
    e.save(out("eclipse_queen_glow.png"))

def art(F, d=1, top=None, back=None, side=None):
    """a plate from its front rows: the edges take the colour of the outermost column, the back is the mirror image"""
    L = [side * d if side else r[-1] * d for r in F]; R = [side * d if side else r[0] * d for r in F]; t = next((c for c in F[0] if c != "."), F[0][0]); b = next((c for c in F[-1] if c != "."), ".")
    return {"front": F, "back": back or [r[::-1] for r in F], "left": L, "right": R, "top": [(top or F[0])] * d, "bottom": [F[-1]] * d}
def hang(a, bone, at, w, h, d, A, rx=0, ry=0, rz=0, seed=1, lift=0, inf=0):
    """a box that hangs from `at` and turns about it; returns where the next one hangs. rx > 0 leans its end backwards, rz > 0 to their right"""
    r, q = [rx, ry, rz], [round(float(v), 2) for v in at]
    a.box(bone, [round(q[0] - w / 2, 2), round(q[1] - h, 2), round(q[2] - d / 2, 2)], [w, h, d], A, inf, r, q, seed=seed, mirror=False, lift=lift); return np.array(at, float) + rot(r) @ np.array([0, -(h - .5), 0])
def lock(w, h, d, cut=0):
    """hair: a full strand, or one whose last `cut` rows run out to a point"""
    T = {2: ["h.", "h."], 3: [".hh", ".h.", ".h."], 4: ["hhh.", ".hh.", ".h.."]}.get(w, [])[:cut]; F = ["h" * w] * (h - len(T)) + T; S = ["h" * d] * (h - len(T)) + ["." * d] * len(T)
    return {"front": F, "back": [r[::-1] for r in F], "left": S, "right": S, "top": ["h" * w] * d} | ({} if T else {"bottom": ["h" * w] * d})

def glow(stem):
    a = np.asarray(Image.open(out(stem + ".png"))).copy(); lit = {(*hexrgb(c), 255) for c in EXTRA["G"] + EXTRA["M"][2:] + EXTRA["F"][2:] + EXTRA["m"]}; keep = np.array([[tuple(int(v) for v in q) in lit for q in r] for r in a]); a[~keep] = 0; Image.fromarray(a).save(out(stem + "_glow.png"))
    return keep.sum() / (np.asarray(Image.open(out(stem + ".png")))[..., 3] > 0).sum()

groups = {}
def grouped(a, name, make, about, move):
    n = lambda: {b: len(c) for b, c in a.cubes.items()}; i = n(); make(); j = n(); groups[name] = {"cubes": {b: [i[b], j[b] - 1] for b in i if j[b] > i[b]}, "turns about": about, "move": move}

def parts():
    a = Armour({**MATS, **EXTRA}, 128); H, B = "armorHead", "armorBody"
    def crown():
        a.box(H, [-4.5, 31.2, -4.5], [9, 2, 9], {"front": ["yyyycyyyy", "ggygGgygg"], "back": ["yyyyyyyyy", "ggyggyggy"], "left": ["yyyyyyyyy", "ggyggyggy"], "right": ["yyyyyyyyy", "yggyggygg"]}, .3, seed=2)
        for ang, n, m in ((17, 6, "d"), (-17, 6, "d"), (38, 9, "g"), (-38, 9, "g"), (57, 6, "d"), (-57, 6, "d"), (75, 11, "g"), (-75, 11, "g"), (96, 7, "d"), (-96, 7, "d")):      # thin sun rays, gold in front, dark crystal behind; each runs out to one pixel
            t = math.radians(ang); q = [round(float(v), 2) for v in (math.sin(t) * 4.9, 30.6 + math.cos(t) * 3.4, 3.4 if m == "g" else 4.3)]; e = 1 if ang > 0 else 0
            w = ("y", "C")[m == "d"]; F = [("." + w, w + ".")[e]] * (n // 2) + [(m + w, w + m)[e]] * (n - n // 2); F = F if m == "g" else F[:2] + [r.replace("C", "d") for r in F[2:]]; A = art(F); A["left"] = ["." if r[-1] == "." else r[-1] for r in F]; A["right"] = ["." if r[0] == "." else r[0] for r in F]
            a.box(H, [round(q[0] - 1, 2), q[1], round(q[2] - .5, 2)], [2, n, 1], A, 0, [0, 0, ang], q, seed=4, mirror=False)
        for s in (1, -1):                                             # a crescent moon at each temple: thick belly outside, two horns that close in over the brow
            C = np.array((-4.4 * s, 36.0, -3.0))
            for ang, w, h, F in ((22, 2, 3, ["Gy"] * 3), (66, 1, 4, ["y"] * 4), (-22, 2, 3, ["Gy"] * 3), (-66, 1, 4, ["G"] * 4)):
                F = F if s > 0 else [r[::-1] for r in F]; t = math.radians(ang); p = C + np.array((-math.cos(t) * 3.7 * s, -math.sin(t) * 3.7, 0)); q = [round(float(v), 2) for v in p]
                a.box(H, [round(q[0] - w / 2, 2), round(q[1] - h / 2, 2), q[2]], [w, h, 1], art(F), .35 if abs(ang) < 30 else .1, [0, 0, -ang * s], q, seed=5, mirror=False)
        G4 = lambda *r: {f: list(r) for f in FACES} | {"top": [r[0]] * len(r[0]), "bottom": [r[-1]] * len(r[0])}
        a.box(H, [-1, 33.2, -4.6], [2, 5, 2], G4("cC", "GC", "GP", "CP", "yg"), 0, [0, 45, 0], [0, 33, -3.6], seed=6, mirror=False, lift=1); a.box(H, [-.5, 38.2, -4.1], [1, 2, 1], G4("c", "C"), 0, [0, 45, 0], [0, 33, -3.6], seed=6, mirror=False, lift=1)      # the clear stone on top and its point
        a.box(H, [-3, 26, -4.03], [6, 2, 0], {"front": ["MM..MM", ".M..M."]}, 0, seed=1, mirror=False, lift=1)      # the light of the eyes: the loader's glow mask reaches pieces only, not the skin
    crown()
    def drops():
        for s in (1, -1): hang(a, H, (-4.9 * s, 26.4, -1.6), 1, 4, 1, {f: ["y", "G", "C", "P"] for f in FACES} | {"bottom": ["c"]}, 0, 45, 0, 7)
    grouped(a, "ear crystals", drops, "their upper end", "6 degrees sideways, 34 ticks")
    def fringe():
        for x, w, h, rz, rx in ((-1.6, 3, 5, 55, -9), (1.7, 3, 4, -50, -9)): hang(a, H, (x, 30.9, -4.15), w, h, 1, lock(w, h, 1, 2), rx, 0, rz, 3, 1)
    fringe()
    def locks():
        for s, h1, h2 in ((1, 9, 7), (-1, 8, 8)): p = hang(a, H, (-4.6 * s, 30.4, -3.2), 2, h1, 2, lock(2, h1, 2), -7, 0, 5 * s, 9); hang(a, H, p, 2, h2, 1, lock(2, h2, 1, 2), 5, 0, 11 * s, 10, 1)
    grouped(a, "front locks", locks, "head, y 30.4", "3 degrees, 66 ticks")
    def mane():
        hang(a, H, (0, 31.4, 4.4), 9, 10, 2, lock(9, 10, 2), 6, 0, 0, 11)
        for x, w, h1, h2, rz, r2 in ((-3.1, 4, 9, 8, 7, 15), (0, 4, 10, 8, 0, 3), (3.1, 4, 8, 8, -8, -18)):          # three broad strands to below the hips, each with a tip
            z = .4 if x else 0; p = hang(a, H, (x, 22.6, 5.1 + z), w, h1, 2, lock(w, h1, 2), 15, 0, rz, 12 + int(x)); hang(a, H, p + (0, .6, 0), w, h2, 1, lock(w, h2, 1, 3), 27, 0, r2, 13 + int(x), 1)
        for s in (1, -1):                                             # the wide sweep to both sides of the card: it opens in three soft bends
            p = hang(a, H, (-4.0 * s, 30.4, 2.4), 4, 10, 2, lock(4, 10, 2), 13, 0, 12 * s, 20 + s); p = hang(a, H, p + (0, .9, 0), 3, 8, 2, lock(3, 8, 2), 19, 0, 27 * s, 22 + s, 1); hang(a, H, p + (0, .9, 0), 2, 7, 1, lock(2, 7, 1, 2), 24, 0, 40 * s, 24 + s, 1)
    grouped(a, "mane", mane, "head, y 31.2, z 4.4", "4 degrees back and forth, the side sweeps 5 degrees half a beat later, 70 ticks")
    def sun():                                                        # the black sun behind the head: a black plate in a ring of burning bars; the fire is long above and short below, one bead is white
        N = 20; o = (N - 1) / 2; disc = lambda x, y: (x - o) ** 2 + (y - o) ** 2 < 100; F = ["".join("n" if disc(x, y) else "." for x in range(N)) for y in range(N)]; c = (0, 33.0, 7.9)
        K = ["".join("q" if m == "n" and (x - o) ** 2 + (y - o) ** 2 < 56 and (x - o - 2.4) ** 2 + (y - o + 1.2) ** 2 > 42 else m for x, m in enumerate(r)) for y, r in enumerate(F)]
        a.box(B, [-10, 23, 7.4], [N, N, 1], {"front": F, "back": K}, 0, seed=1, mirror=False)
        for k in range(8):
            T = ["...FG...F", "F.FGGF.FF", "FFGGGGFFF", "GGGGGGGGG"] if k == 1 else ["...F....F", "F.FF..F.F", "FFFFFFFFF", "GFGGFGGFG"] if k in (0, 7) else [".........", ".F..F...F", "FFF.FFFFF", "FGFFGGFFG"]
            a.box(B, [-4.5, 42.0, 7.4], [9, 4, 1], {"front": T, "back": [r[::-1] for r in T], "bottom": ["F" * 9], "left": [".", ".", "F", "F"], "right": [".", ".", "F", "F"]}, .2, [0, 0, 45 * k], list(c), seed=3 + k, mirror=False)
    grouped(a, "burning rim", sun, "0, 33, 7.9", "the eight rim bars turn as one, 45 degrees in 10 s; the black plate stands still")
    a.save(out("eclipse_queen_parts"), kit=True); return a

def gown():
    a = Armour({**MATS, **EXTRA}, 128); B, R, L = "armorBody", "armorRightArm", "armorRightLeg"
    stone = ["ynn", "nnn", "nnn"]                                   # a black sun with the last gold edge of light
    def brooch(x, y, z, ray): n = len(ray); a.box(B, [x - n / 2, y - n / 2, z], [n, n, 1], {"front": ray, "back": ray}, 0, seed=3, mirror=False); a.box(B, [x - 1.5, y - 1.5, z - .7], [3, 3, 1], art(stone, side="g"), 0, seed=4, mirror=False)
    a.box(B, [-4.5, 17.2, -2.5], [9, 3, 5], {"front": ["yyyyyyyyy", "cGccycccG"[:9], "c.c.c.c.c"], "back": ["yyyyyyyyy", "cccGccccc", "c.c.c.c.c"], "left": ["yyyyy", "ccccc", "c.c.c"], "right": ["yyyyy", "ccccc", "c.c.c"]}, .3, seed=2)      # the off-shoulder band with its crystals
    brooch(0, 21.3, -3.2, ["g.y.g", ".ggg.", "yg.gy", ".ggg.", "g.y.g"])
    a.box(B, [-4.5, 12.4, -2.5], [9, 2, 5], {"front": ["yyyyyyyyy", "gnggggngg"], "back": ["yyyyyyyyy", "ggngggngg"], "left": ["yyyyy", "ggngg"], "right": ["yyyyy", "ggngg"]}, .25, seed=5)
    brooch(0, 13.4, -4.0, ["...y...", ".g.g.g.", "..ggg..", "ygg.ggy", "..ggg..", ".g.g.g.", "...y..."])
    # sleeves: a band on the upper arm, a full sleeve, and a drape that falls open behind the forearm so the hand and its bracelets stay free
    a.box(R, [-7.5, 16.6, -2.5], [4, 3, 5], {f: ["y" * n, "ckckc"[:n], "k" * n] for f, n in (("front", 4), ("back", 4), ("left", 5), ("right", 5))} | {"top": ["kkkk"] * 5}, .22, seed=6)
    P = lambda F, S: {"front": F, "back": F, "left": S, "right": S, "top": ["k" * len(F[0])] * len(S[0]), "bottom": ["r" * len(F[0])] * len(S[0])}
    a.box(R, [-7.5, 12.6, -.6], [4, 5, 4], P(["kkkk"] * 4 + ["yyyy"], ["kkkk"] * 4 + ["yyyy"]), .12, [14, 0, 0], [-5.5, 17, 1], seed=7)
    a.box(R, [-8.0, 9.2, 1.2], [5, 6, 2], P(["kkkkk", "kkkkk", "kkqkk", "qkqkq", "yyyyy", "c.c.c"], ["kk"] * 4 + ["yy", "c."]), .05, [48, 0, 0], [-5.5, 15.2, 2.2], seed=8)
    a.box(R, [-7.5, 14.5, -2.5], [4, 1, 5], {f: ["y" * n] for f, n in (("front", 4), ("back", 4), ("left", 5), ("right", 5))} | {"top": ["gggg"] * 5, "bottom": ["gggg"] * 5}, .12, seed=9)
    # the gown: a front half on each leg that parts when they walk, side panels, the phases of the moon on the middle panel, a train
    mid = ["yyyy", "knyk", "knnk", "kkkk", "knyk", "knyk", "kkkk", "kyyk", "kyyk", "kkkk", "yyyy", ".cc."]
    a.box(B, [-2, .9, -3.7], [4, 12, 1], art(mid, side="y"), 0, [-6, 0, 0], [0, 12.6, -3.2], seed=10, mirror=False)
    fr = ["kkkkk", "kkkkk", "kkkkk", "kkkkq", "kkkqk", "kkqkk", "kkkkk", "kkkkk", "qkkkk", "cqkkk", "yyyyy"]
    a.box(L, [-5.2, .8, -3.0], [5, 11, 5], {"front": fr, "back": ["kkkkk"] * 10 + ["yyyyy"], "right": ["kkkkk"] * 7 + ["kkqkk", "qkqkq", "kgggk", "yyyyy"], "left": ["kkkkk"] * 10 + ["yyyyy"], "bottom": ["nnnnn"] * 5}, .1, [0, 0, 3], [-3, 12, 0], seed=11)
    def shards():                                                     # long clear shards on the hips, two on their left and one on their right
        for x, z, h, rz in ((4.7, -2.6, 7, -8), (5.2, .2, 5, -13), (-5.0, -2.2, 6, 10)):
            e = hang(a, B, (x, 12.6, z), 2, h, 2, {f: ["yg", "GC", "cC", "cP", "CP", "CP", "PC"][:h] for f in FACES} | {"top": ["yy"] * 2, "bottom": ["cc"] * 2}, -4, 45, rz, 12, 1)
            if h == 7: hang(a, B, e - (0, .4, 0), 1, 2, 1, {f: ["P", "c"] for f in FACES} | {"bottom": ["c"]}, -4, 45, rz, 12, 1)
    grouped(a, "hip shards", shards, "belt, y 12.8", "5 degrees, 40 ticks, one after the other")
    def train():
        U = ["kkkkkk"] * 9; W = ["kkqqkk", "qkqqkq", "kqggqk", "kggggk", "yyyyyy"]; J = lambda F: {"back": F, "front": ["r" * 6] * len(F), "left": [r[-1] for r in F], "right": [r[0] for r in F], "bottom": ["yyyyyy"]}
        p = hang(a, B, (0, 12.6, 3.2), 6, 9, 1, J(U), 20, 0, 0, 14); hang(a, B, p, 6, 5, 1, J(W), 38, 0, 0, 15)
        for s in (1, -1): F = ["kkkk"] * 10 + ["yyyy", "c.c."]; F = F if s > 0 else [r[::-1] for r in F]; hang(a, B, (-3.6 * s, 12.6, 2.9), 4, 12, 1, {**art(F), "front": ["rrrr"] * 12}, 17, 0, 13 * s, 16)
    grouped(a, "train", train, "belt, y 12.6, z 3", "4 degrees, 64 ticks; 18 more to the back when they run")
    def moon():                                                       # the small full moon over the open left hand: three crossed blocks make it round
        c = (5.6, 10.6, -5.6); O = ["MMmMM", "MmmMM", "MMMMM", "MMMmM", "MmMMM"]; hole = lambda F: [r if not 0 < n < 4 else r[0] + "..." + r[4] for n, r in enumerate(F)]      # where two blocks share a face only one of them paints it
        Q = lambda F: [r[:3] for r in F]; W = lambda F: F[:3]; gap = lambda F: [r if not 0 < n < 4 else "..." for n, r in enumerate(F)]; slot = lambda F: [r[0] + "..." + r[4] for r in F]
        for size, A in (([5, 5, 3], {"front": O, "back": O[::-1], "left": gap(Q(O)), "right": gap(Q(O)), "top": slot(W(O)), "bottom": slot(W(O))}), ([3, 5, 5], {"front": gap(Q(O)), "back": gap(Q(O)), "left": O, "right": O[::-1], "top": Q(O), "bottom": Q(O)}), ([5, 3, 5], {**{f: W(O) for f in FACES}, "top": hole(O), "bottom": hole(O)})):
            a.box("armorLeftArm", [round(c[i] - size[i] / 2, 2) for i in range(3)], size, A, 0, seed=17, mirror=False)
    grouped(a, "hand moon", moon, "5.6, 10.6, -5.6 (left arm)", "turns once in 8 s and bobs half a pixel")
    a.save(out("eclipse_queen_armour")); return a

if __name__ == "__main__":
    skin(); p, d = parts(), gown(); n = lambda a: sum(map(len, a.cubes.values())); print("cubes", n(p), "+", n(d), "=", n(p) + n(d)); json.dump(groups, open(out("moving_groups.json"), "w"), indent=1)
    print("lit pixels: parts %.1f%%, gown %.1f%%" % (100 * glow("eclipse_queen_parts"), 100 * glow("eclipse_queen_armour"))); assert n(p) + n(d) <= 80
