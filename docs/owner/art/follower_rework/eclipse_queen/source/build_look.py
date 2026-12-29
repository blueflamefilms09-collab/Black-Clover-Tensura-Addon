"""Eclipse Queen, PREVIEW ONLY: skin + geo pieces. Script-made (fallback, CLAUDE.md rule 15): written by this script, not modelled in Blender or Blockbench. The sceptre is Blender: build_sceptre.py.
python3 -B build_look.py -> ../model/eclipse_queen.png (+ _glow, eyes and brow mark), eclipse_queen_parts.*, eclipse_queen_armour.*, moving_groups.json"""
import json, math, os, sys
import numpy as np
from PIL import Image
D = os.path.dirname(os.path.abspath(__file__)); sys.dont_write_bytecode = True; sys.path.insert(0, os.path.join(D, *[".."] * 6, "npc_skin_guide", "tools"))
from skin_kit import *; from heads import paint_head; from skin_render import rot
out = lambda n: os.path.join(D, "..", "model", n)
MATS = {"s": ["#54301f", "#6c402c", "#845038", "#965e43", "#a86d4e"], "h": ["#c3b2c0", "#ded1db", "#f0e8ee", "#fbf6f9", "#fffefd"], "k": ["#0d0a0f", "#17131a", "#221c25", "#2f2831", "#40373f"],
        "g": ["#7c4a16", "#b07622", "#d9a13a", "#f2c558", "#ffe594"], "c": ["#94d3e6", "#b0e2f0", "#c8edf6", "#e2f7fb", "#ffffff"]}
# y = lit gold edge, d = dark crystal of the crown, n = the black sun, r = robe lining (warm bronze), m = moon, F = the burning rim, G = what gives light, q = quiet gold line on cloth
EXTRA = {"y": ["#e0a02c", "#efb23a", "#fbc64c", "#ffd766", "#ffe791"], "d": ["#2a2029", "#3a2e38", "#51424e", "#6e5b68", "#907b88"], "C": ["#4fb4cf", "#6cc9de", "#8cdcea", "#aeeaf3", "#d0f6fa"], "P": ["#e08fbb", "#eda6ca", "#f7bfd9", "#fdd5e6", "#ffe8f2"], "n": ["#050407", "#070509", "#0a070c", "#0e0a10", "#141016"], "r": ["#2c1c18", "#402a20", "#573a28", "#6f4c32", "#8a6240"],
         "m": ["#b7a49d", "#c2b0a9", "#ccbcb5", "#d6c8c2", "#e0d5cf"], "F": ["#b5450e", "#dc6a16", "#f59327", "#ffb845", "#ffd573"], "G": ["#ffdf8a", "#ffe9a8", "#fff1c4", "#fff8e0", "#fffdf4"], "M": ["#e9dbd6", "#f3e8e4", "#fbf3f0", "#fffaf8", "#ffffff"], "N": ["#dccfca", "#e0d4cf", "#e4d9d4", "#e8deda", "#ece3df"], "W": ["#ffffff"] * 5, "Y": ["#ffd868"] * 5, "E": ["#5f3d18", "#7a511e", "#956626", "#ab7930", "#c08c3c"], "q": ["#4c331f", "#5a3e26", "#684a2d", "#765635", "#84623d"]}
FACES = ("front", "back", "left", "right")

# rows 3-6 of the face; four tries, C was picked (FACE=A python3 build_look.py shows another). l lash, w white light, e gold edge of the iris, v pale shade, p and P lips, . skin
FACES4 = {"A": [".ll..ll.", "lww..wwl", ".we..ew.", "...pp..."], "B": ["l......l", ".ll..ll.", ".we..ew.", "...pp..."], "C": [".ll..ll.", "lww..wwl", ".ee..ee.", "...pp..."], "D": [".ll..ll.", "lww..wwl", ".ve..ev.", "...pp..."]}
FACE = FACES4[os.environ.get("FACE", "C")]
INK = {"l": "#1b1216", "w": "#ffffff", "e": "#e0ab55", "v": "#c9b3b0", "p": "#b4655a", "P": "#b5605a"}
def skin():
    s = Skin(MATS, slim=True); paint_head(s, "folgen", "#ffffff", "#ffffff", "#1b1216", "#ffffff")
    for y in range(2, 8):
        for x in range(8): s.px("head", "front", x, y, ("s", 2 if y == 7 or x in (0, 7) else 4 if y == 5 and 2 < x < 5 else 3))      # a calm face: one light plane, a darker edge
    for x in range(1, 7): s.px("head", "front", x, 1, ("s", 3))
    for y, r in enumerate(FACE):
        for x, c in enumerate(r):
            if c != ".": s.px("head", "front", x, 3 + y, INK[c])
    for x, y in ((2, 1), (5, 1), (3, 2), (4, 2)): s.px("head", "front", x, y, ("g", 4))      # the crescent on the brow, points up
    for y in range(8):
        for x in range(8): s.px("head", "front", x, y, None, over=True)      # the fringe is real cubes, nothing flat lies over the face
    f = ["sskkkkss", "sskggkss", "ssssssss", "ssssssss"] + ["kkkkkkkk"] * 8
    b = ["ssssssss"] * 4 + ["kkkkkkkk"] * 8
    s.strip("body", [f"{x[0] * 4}|{x}|{x[0] * 4}|{y}" for x, y in zip(f, b)], seed=3, folds=.12); s.cap("body", "top", ["ssssssss"] * 4); s.cap("body", "bottom", ["kkkkkkkk"] * 4)
    row = lambda c: "|".join([c * 4, c * 3, c * 4, c * 3]); no = "....|...|....|..."
    s.strip("arm_r", [row(c) for c in "ssssssssssss"], seed=5, folds=.08); s.cap("arm_r", "top", ["sss"] * 4); s.cap("arm_r", "bottom", ["sss"] * 4)
    s.strip("arm_r", [no] * 11 + ["g.g.|g.g|.g.g|..."], over=True, seed=6)                                                                                # gold nails
    leg = lambda c: "|".join([c * 4] * 4); none = "....|....|....|...."
    s.strip("leg_r", [leg(c) for c in "kkkkkkkkgkkk"], seed=7, folds=.2); s.cap("leg_r", "top", ["kkkk"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", [none] * 11 + ["gggg|gggg|gggg|gggg"], over=True, seed=8)
    im = s.save(out("eclipse_queen.png")); e = Image.new("RGBA", (64, 64))
    for y, r in enumerate(FACE):
        for x, c in enumerate(r):
            if c == "w": e.putpixel((8 + x, 11 + y), im.getpixel((8 + x, 11 + y)))
    for x, y in ((2, 1), (5, 1), (3, 2), (4, 2)): e.putpixel((8 + x, 8 + y), im.getpixel((8 + x, 8 + y)))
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
    a = np.asarray(Image.open(out(stem + ".png"))).copy(); lit = {(*hexrgb(c), 255) for c in EXTRA["G"] + EXTRA["W"] + EXTRA["Y"] + EXTRA["M"] + EXTRA["N"] + EXTRA["F"][2:] + EXTRA["m"]}; keep = np.array([[tuple(int(v) for v in q) in lit for q in r] for r in a]); a[~keep] = 0; Image.fromarray(a).save(out(stem + "_glow.png"))
    return keep.sum() / (np.asarray(Image.open(out(stem + ".png")))[..., 3] > 0).sum()

groups = {}
def grouped(a, name, make, about, move):
    n = lambda: {b: len(c) for b, c in a.cubes.items()}; i = n(); make(); j = n(); groups[name] = {"cubes": {b: [i[b], j[b] - 1] for b in i if j[b] > i[b]}, "turns about": about, "move": move}

def parts():
    a = Armour({**MATS, **EXTRA}, 128); H, B = "armorHead", "armorBody"
    solid = lambda F, d=1: {"front": F, "back": [r[::-1] for r in F], "left": [r[-1] * d for r in F], "right": [r[0] * d for r in F], "top": [F[0]] * d, "bottom": [F[-1]] * d}
    def crown():
        a.box(H, [-4.5, 31.1, -4.5], [9, 2, 9], {f: ["h" * 9] * 2 for f in FACES} | {"top": ["h" * 9] * 9}, .1, seed=2, lift=1)      # the hair on top of the head, full enough to carry the crown
        a.box(H, [-4.5, 32.3, -4.5], [9, 1, 9], {"front": ["yyGyyyGyy"], "back": ["y" * 9], "left": ["y" * 9], "right": ["y" * 9], "top": ["g" * 9] * 9}, .15, seed=2)      # a thin band
        def spike(ang, n, m, tip, z, r=5.0, up=2.4):                   # one unit thick, fanned out on the black sun
            t = math.radians(ang); q = [round(float(v), 2) for v in (math.sin(t) * r, 31.0 + math.cos(t) * up, z + .5)]
            a.box(H, [round(q[0] - .5, 2), q[1], z], [1, n, 1], solid([tip] * 2 + [m] * (n - 2)), 0, [0, 0, ang], q, seed=4, mirror=False)
        for s in (1, -1):
            for ang, n in ((24, 9), (46, 9), (68, 10), (90, 8)): spike(ang * s, n, "y", "G", 3.7)      # eight thin gold rays
            for ang, n in ((35, 7), (57, 7)): spike(ang * s, n, "d", "d", 2.9)      # dark crystals between them
            # as on the card: a thin gold crescent on each side, it rises from the temple, bulges outwards and bends its point back in over the head
            R, C = 4.0, (2.9 * s, 37.0)
            for k, (w, h) in enumerate(((1, 2), (1, 2), (2, 2), (1, 2), (1, 2), (1, 1))):
                t = math.radians(-64 + 27 * k); x, y = C[0] + s * R * math.cos(t), C[1] + R * math.sin(t); x -= s * (w - 1) * .5 * math.cos(t); y -= (w - 1) * .5 * math.sin(t); q = [round(x, 2), round(y, 2), -2.0]
                a.box(H, [round(q[0] - w / 2, 2), round(q[1] - h / 2, 2), -2.5], [w, h, 1], solid(["y" * w if w == 1 else ("gy" if s < 0 else "yg")] * h), .1, [0, 0, -s * math.degrees(t)], q, seed=5, mirror=False)
        # the clear crystal on top, over the parting
        a.box(H, [-1, 33.2, -4.6], [2, 2, 2], {f: ["yy", "gg"] for f in FACES} | {"top": ["yy"] * 2}, 0, [0, 45, 0], [0, 34, -3.6], seed=6, mirror=False)
        a.box(H, [-1, 35.2, -4.6], [2, 4, 2], {f: ["WM", "cM", "CP", "yy"] for f in FACES} | {"top": ["WW"] * 2}, -.15, [0, 45, 0], [0, 37, -3.6], seed=6, mirror=False)
        lit = [".Y..Y.", "..YY.."] + ["".join("W" if c == "w" else "." for c in r[1:7]) for r in FACE[:3]]
        a.box(H, [-3, 26, -4.03], [6, 5, 0], {"front": lit}, 0, seed=1, mirror=False, lift=1)      # the light of the eyes and of the brow mark: the loader's glow mask reaches pieces only, not the skin
    crown()
    def drops():
        for s in (1, -1): hang(a, H, (-4.7 * s, 26.4, -4.9), 1, 4, 1, {f: ["y", "W", "c", "P"] for f in FACES} | {"bottom": ["c"]}, 0, 45, 0, 7)
    grouped(a, "ear crystals", drops, "their upper end", "6 degrees sideways, 34 ticks")
    def fringe():                                                     # parted in the middle: two strands a side fall away from the brow
        for s in (1, -1):
            hang(a, H, (-.3 * s, 33.6, -4.6), 2, 6, 1, lock(2, 6, 1), 0, 0, 58 * s, 3)
            hang(a, H, (-4.2 * s, 31.2, -4.7), 2, 7, 1, lock(2, 7, 1, 2), 0, 0, 10 * s, 4)
    fringe()
    def locks():
        for s in (1, -1):                                             # they end above the shoulders: bare skin stays free and a lifted arm never cuts them
            hang(a, H, (-5.0 * s, 31.4, -3.2), 2, 9, 2, lock(2, 9, 2, 2), -4, 0, 5 * s, 9); hang(a, H, (-5.3 * s, 31.2, -.4), 2, 7, 3, lock(2, 7, 3, 1), 0, 0, 12 * s, 10)
    grouped(a, "front locks", locks, "head, y 30.4", "3 degrees, 66 ticks")
    def mane():
        hang(a, H, (0, 31.4, 4.4), 9, 10, 2, lock(9, 10, 2), 6, 0, 0, 11)
        for x, w, h1, h2, rz, r2 in ((-3.1, 4, 9, 8, 7, 15), (0, 4, 10, 8, 0, 3), (3.1, 4, 8, 8, -8, -18)):          # three broad strands to below the hips, each with a tip
            z = .4 if x else 0; p = hang(a, H, (x, 22.6, 5.1 + z), w, h1, 2, lock(w, h1, 2), 15, 0, rz, 12 + int(x)); hang(a, H, p + (0, .6, 0), w, h2, 1, lock(w, h2, 1, 3), 27, 0, r2, 13 + int(x), 1)
        for s in (1, -1):                                             # the wide sweep to both sides of the card: it opens in three soft bends
            for x, z, w, a1, a2, a3, h3 in ((-4.0, 2.2, 4, 17, 38, 54, 8), (-3.4, 3.9, 3, 10, 24, 38, 7)):      # two strands a side, one behind the other
                p = hang(a, H, (x * s, 30.4, z), w, 10, 2, lock(w, 10, 2), 13, 0, a1 * s, 20 + s); p = hang(a, H, p + (0, .9, 0), 3, 8, 2, lock(3, 8, 2), 20, 0, a2 * s, 22 + s); hang(a, H, p + (0, .9, 0), 2, h3, 1, lock(2, h3, 1, 2), 22, 0, a3 * s, 24 + s, 1)
    grouped(a, "mane", mane, "head, y 31.2, z 4.4", "4 degrees back and forth, the side sweeps 5 degrees half a beat later, 70 ticks")
    def sun():                                                        # the black sun behind the head: a black plate in a ring of burning bars; the fire is long above and short below, one bead is white
        N = 20; o = (N - 1) / 2; disc = lambda x, y: (x - o) ** 2 + (y - o) ** 2 < 100; F = ["".join("n" if disc(x, y) else "." for x in range(N)) for y in range(N)]; c = (0, 33.0, 7.9)
        K = ["".join("E" if m == "n" and (x - o) ** 2 + (y - o) ** 2 < 56 and (x - o - 2.4) ** 2 + (y - o + 1.2) ** 2 > 42 else m for x, m in enumerate(r)) for y, r in enumerate(F)]
        a.box(B, [-10, 23, 7.4], [N, N, 1], {"front": F, "back": K}, 0, seed=1, mirror=False)
        for k in range(8):
            T = ["...FG...F", "F.FGGF.FF", "FFGGGGFFF", "GGGGGGGGG"] if k == 1 else ["...F....F", "F.FF..F.F", "FFFFFFFFF", "GFGGFGGFG"] if k in (0, 7) else [".........", ".F..F...F", "FFF.FFFFF", "FGFFGGFFG"]
            a.box(B, [-4.5, 42.0, 7.4], [9, 4, 1], {"front": T, "back": [r[::-1] for r in T], "bottom": ["F" * 9], "left": [".", ".", "F", "F"], "right": [".", ".", "F", "F"]}, .2, [0, 0, 45 * k], list(c), seed=3 + k, mirror=False)
    grouped(a, "burning rim", sun, "0, 33, 7.9", "the eight rim bars turn as one, 45 degrees in 10 s; the black plate stands still")
    a.save(out("eclipse_queen_parts"), kit=True); return a

def gown():
    a = Armour({**MATS, **EXTRA}, 128); B, R, L = "armorBody", "armorRightArm", "armorRightLeg"
    def brooch(y, z, F):                                              # a black sun in a gold ring; its left edge still holds the last light
        n = len(F); a.box(B, [-n / 2, y - n / 2, z], [n, n, 1], {"front": F, "back": F, "left": [r[-1] for r in F], "right": [r[0] for r in F], "top": [F[0]], "bottom": [F[-1]]}, 0, seed=4, mirror=False)
    a.box(B, [-4.5, 17.2, -2.5], [9, 3, 5], {"front": ["yyyyyyyyy", "kkkkkkkkk", "kkkkkkkkk"], "back": ["yyyyyyyyy", "kkkkkkkkk", "kkkkkkkkk"], "left": ["yyyyy", "kkkkk", "kkkkk"], "right": ["yyyyy", "kkkkk", "kkkkk"]}, .3, seed=2)      # the off-shoulder band
    brooch(20.6, -3.4, [".yy.", "ynnG", "ynnG", ".GG."])
    a.box(B, [-4.5, 14.5, -2.5], [9, 1, 5], {f: ["y" * n] for f, n in (("front", 9), ("back", 9), ("left", 5), ("right", 5))}, .3, seed=5)
    brooch(15, -3.9, [".yyyy.", "ynnnnG", "ynnnnG", "ynnnnG", "ynnnnG", ".yGGG."])
    # sleeves: a band on the upper arm, a full sleeve, and a drape that falls open behind the forearm so the hand and its bracelets stay free
    a.box(R, [-7.5, 16.6, -2.5], [4, 3, 5], {f: ["y" * n, "kkkkk"[:n], "k" * n] for f, n in (("front", 4), ("back", 4), ("left", 5), ("right", 5))} | {"top": ["kkkk"] * 5}, .22, seed=6)
    P = lambda F, S: {"front": F, "back": F, "left": S, "right": S, "top": ["k" * len(F[0])] * len(S[0]), "bottom": ["r" * len(F[0])] * len(S[0])}
    a.box(R, [-7.5, 12.6, -.6], [4, 5, 4], P(["kkkk"] * 4 + ["yyyy"], ["kkkk"] * 4 + ["yyyy"]), .12, [14, 0, 0], [-5.5, 17, 1], seed=7)
    a.box(R, [-8.0, 9.2, 1.2], [5, 6, 2], P(["kkkkk"] * 5 + ["yyyyy"], ["kk"] * 5 + ["yy"]), .05, [48, 0, 0], [-5.5, 15.2, 2.2], seed=8)
    a.box(R, [-7.5, 14.5, -2.5], [4, 1, 5], {f: ["y" * n] for f, n in (("front", 4), ("back", 4), ("left", 5), ("right", 5))} | {"top": ["gggg"] * 5, "bottom": ["gggg"] * 5}, .16, seed=9)       # a hair wider than the sleeve, or both flicker
    # the gown: a front half on each leg that parts when they walk, side panels, the phases of the moon on the middle panel, a train
    mid = ["kGqqk", "kGqqk", "kGqqk", "kkkkk", "kGGGk", "kGGGk", "kGGGk", "kkkkk", "kqqGk", "kqqGk", "kqqGk", "yyyyy"]      # waxing, full, waning: the dark side stays bronze
    a.box(B, [-2.5, .4, -3.7], [5, 12, 1], art(mid, side="k"), 0, [-6, 0, 0], [0, 12.6, -3.2], seed=10, mirror=False)
    a.box(L, [-5.2, .8, -3.0], [5, 11, 5], {f: ["kkkkk"] * 10 + ["yyyyy"] for f in FACES} | {"bottom": ["nnnnn"] * 5}, .1, [0, 0, 3], [-3, 12, 0], seed=11)
    def shards():                                                     # long clear shards on the hips, two on their left and one on their right
        for x, z, h, rz in ((5.6, -2.4, 7, -8), (-5.6, -2.2, 6, 8)):
            e = hang(a, B, (x, 12.6, z), 2, h, 2, {f: ["yy", "MM", "MM", "cc", "cc", "CC", "PP"][:h] for f in FACES} | {"top": ["yy"] * 2, "bottom": ["cc"] * 2}, -4, 45, rz, 12, 1)
            if h == 7: hang(a, B, e - (0, .4, 0), 1, 2, 1, {f: ["P", "c"] for f in FACES} | {"bottom": ["c"]}, -4, 45, rz, 12, 1)
    grouped(a, "hip shards", shards, "belt, y 12.8", "5 degrees, 40 ticks, one after the other")
    def train():
        U = ["kkkkkk"] * 9; W = ["kkkkkk"] * 4 + ["yyyyyy"]; J = lambda F: {"back": F, "front": ["r" * 6] * len(F), "left": [r[-1] for r in F], "right": [r[0] for r in F], "bottom": ["yyyyyy"]}
        p = hang(a, B, (0, 12.6, 3.2), 6, 9, 1, J(U), 20, 0, 0, 14); hang(a, B, p, 6, 5, 1, J(W), 38, 0, 0, 15)
        for s in (1, -1): F = ["kkkk"] * 11 + ["yyyy"]; F = F if s > 0 else [r[::-1] for r in F]; hang(a, B, (-3.6 * s, 12.6, 2.9), 4, 12, 1, {**art(F), "front": ["rrrr"] * 12}, 17, 0, 13 * s, 16)
    grouped(a, "train", train, "belt, y 12.6, z 3", "4 degrees, 64 ticks; 18 more to the back when they run")
    def moon():                                                       # the small full moon over the open left palm: three crossed blocks, a cube without its corners
        c = (5.6, 11.8, -4.9); O = ["MMM", "MmM", "MMM"]; slot = lambda F: [F[0], F[1][0] + "." + F[1][2], F[2]]      # where two blocks share a face only one of them paints it
        for size, A in (([3, 3, 1], {"front": ["M.M", "...", "M.M"], "back": ["N.N", "...", "N.N"], "left": ["N"] * 3, "right": ["N"] * 3, "top": ["NNN"], "bottom": ["MmM"]}),      # lit from above: with the arm out, "front" is up
                        ([1, 3, 3], {"front": ["M", "m", "M"], "back": ["N"] * 3, "left": ["N.N", "...", "N.N"], "right": ["N.N", "...", "N.N"], "top": ["N", ".", "N"], "bottom": ["N", ".", "M"]}),
                        ([3, 1, 3], {"front": ["M.M"], "back": ["N.N"], "left": ["N.N"], "right": ["N.N"], "top": ["N.N", "...", "N.N"], "bottom": ["N.N", "...", "M.M"]})):
            a.box("armorLeftArm", [round(c[i] - size[i] / 2, 2) for i in range(3)], size, A, 0, seed=17, mirror=False)
    grouped(a, "hand moon", moon, "5.6, 11.8, -4.9 (left arm)", "turns once in 8 s and bobs half a pixel")
    a.save(out("eclipse_queen_armour")); return a

if __name__ == "__main__":
    skin(); p, d = parts(), gown(); n = lambda a: sum(map(len, a.cubes.values())); print("cubes", n(p), "+", n(d), "=", n(p) + n(d)); json.dump(groups, open(out("moving_groups.json"), "w"), indent=1)
    print("lit pixels: parts %.1f%%, gown %.1f%%" % (100 * glow("eclipse_queen_parts"), 100 * glow("eclipse_queen_armour"))); assert n(p) + n(d) <= 95
