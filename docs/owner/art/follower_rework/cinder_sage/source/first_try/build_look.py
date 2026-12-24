"""Cinder Sage rework, PREVIEW ONLY: skin, hair and robe pieces, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (the rule 15 fallback, not Blockbench, not Blender).
Run: python3 -B build_look.py      writes ../model/. The head pixels (face, brow, moustache) are kept from the skin that is in the mod today."""
import json, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 6)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
from skin_kit import Skin, Armour, ramp, hexrgb
from PIL import Image

NOW = os.path.join(ROOT, "src/main/resources/assets/anime_multiverse/textures/entity/gacha/cinder_sage.png")
EMBER = ["#7a2412", "#c2431a", "#ff7a2a", "#ffa63e", "#ffd876"]
MATS = {"s": ["#9c6a58", "#b98a72", "#d6a98c", "#e6c0a2", "#f2d3b8"], "h": ["#7f7c8c", "#a3a0ae", "#c4c2cc", "#dddce2", "#f2f1f2"], "c": ramp("#48404e", 1.15), "p": ramp("#6e5768", 1.1),
        "r": ramp("#9c2c30", 1.15), "e": EMBER, "g": ramp("#b8894a", 1.1), "l": ramp("#6b3f2a", 1.1), "q": ramp("#dcc59a", .8), "k": ramp("#2a242c", 1.2)}

def skin():
    s = Skin(MATS)
    s.strip("body", ["cccc|crrssrrc|cccc|cccccccc", "cccc|ccrrrrcc|cccc|cccccccc", "cccc|pccrrccp|cccc|cccccccc", "cccc|ppccccpp|cccc|cccccccc", "cccc|pppccppp|cccc|cccccccc", "pccp|pppccppp|pccp|cccccccc", "pccp|pppccppp|pccp|cccccccc",
                      "rrrr|rrrrrrrr|rrrr|rrrrrrrr", "llll|llllllll|llll|llllllll", "cccc|cppppppc|cccc|cccccccc", "cccc|cppppppc|cccc|cccccccc", "cccc|cppppppc|cccc|cccccccc"], seed=4)
    s.cap("body", "top", ["cccccccc"] * 4); s.cap("body", "bottom", ["cccccccc"] * 4)
    N = "....|........|....|........"
    s.strip("body", [N, "....|c......c|....|........", "....|cc.....c|....|........", "....|.cc...cc|....|........", "....|..cc.cc.|....|........", N, N, "....|........|....|........", "l..l|l..gg..l|l..l|l..ll..l", "....|r.......|....|........", "....|r.......|....|........", N], over=True, seed=9, lift=1)
    s.strip("arm_r", ["cccc|cccc|cccc|cccc"] * 7 + ["pppp|pppp|pppp|pppp", "llll|llll|llll|llll", "lrlr|rlrl|lrlr|rlrl", "ssss|ssss|ssss|ssss", "ssss|ssss|ssss|ssss"], seed=5, folds=.2)
    s.cap("arm_r", "top", ["cccc"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    s.strip("arm_r", ["....|....|....|...."] * 8 + ["l..l|.ll.|l..l|.ll."] + ["....|....|....|...."] * 3, over=True, seed=7, lift=1)
    s.strip("leg_r", ["pppp|pppp|pppp|pppp"] * 6 + ["kkkk|kkkk|kkkk|kkkk"] * 5 + ["llll|llll|llll|llll"], seed=6); s.cap("leg_r", "top", ["pppp"] * 4); s.cap("leg_r", "bottom", ["kkkk"] * 4)
    s.strip("leg_r", ["....|....|....|...."] * 6 + ["llll|llll|llll|llll", "....|....|....|....", "l..l|l..l|l..l|l..l", ".ll.|.ll.|.ll.|.ll."] + ["....|....|....|...."] * 2, over=True, seed=2, lift=1)
    s.img.paste(Image.open(NOW).convert("RGBA").crop((0, 0, 64, 16)), (0, 0)); s.save(os.path.join(OUT, "cinder_sage.png"))

def burn(w, h, base, miss, trim=None):
    """a hanging cloth whose hem burns: miss[c] = pixels eaten away under column c. Above the edge: hot, ember, scorched cloth."""
    R = [list(base[i % len(base)] * w)[:w] if len(base[i % len(base)]) == 1 else list(base[i % len(base)]) for i in range(h)]
    for c in range(w):
        b = h - 1 - miss[c % len(miss)]
        for y in range(b + 1, h): R[y][c] = "."
        R[b][c] = "e" if miss[c % len(miss)] < 3 else "k"; R[b - 1][c] = "k"
    if trim is not None: R[trim] = ["g"] * w
    return ["".join(r) for r in R]
def cloth(w, h, d, base, miss, trim=None, inner=None, top=None):
    """all sides of a hanging piece from one burn pattern, so the torn edge runs round the corners. inner = the material seen from inside."""
    f = {"front": burn(w, h, base, miss, trim), "back": burn(w, h, base, miss[::-1], trim), "left": burn(d, h, base, miss[1:] + miss[:1], trim), "right": burn(d, h, base, miss[2:] + miss[:2], trim)}
    if top: f["top"] = [top * w] * d
    return f
def taper(w, h, m, cut=2):
    """a lock of hair: full width, then a point."""
    R = [m * w] * h
    for i in range(min(cut, h - 1)): n = min(w - 1, cut - i); R[h - 1 - i] = "." * (n // 2) + m * (w - n) + "." * (n - n // 2)
    return R
lock = lambda w, h, d, cut=2: {"front": taper(w, h, "h", cut), "back": taper(w, h, "h", cut), "left": taper(d, h, "h", min(cut, d)), "right": taper(d, h, "h", min(cut, d))}

GROUPS = {}                                                   # name of a moving group -> [bone, first cube, last cube]; the loader drops unknown bones, so the groups live in a side file
def group(a, name, bone, build):
    n = len(a.cubes[bone]); build(); GROUPS[name] = {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1]}

def parts():
    a = Armour(MATS); H = "armorHead"; B = "armorBody"; box = lambda *k, **q: a.box(*k, mirror=False, **q)
    # fringe swept to his left, two uneven side locks, three loose strands
    box(H, [-4.4, 30.2, -5.1], [3, 3, 1], lock(3, 3, 1), 0, [0, 0, 14], [-2.5, 33, -4.6], seed=2)
    box(H, [-1.2, 29.6, -5.3], [3, 4, 1], lock(3, 4, 1), 0, [0, 0, -16], [0, 33, -4.8], seed=3, lift=1)
    box(H, [2.0, 30, -5.1], [3, 4, 1], lock(3, 4, 1), 0, [0, 0, -30], [3, 33, -4.6], seed=4)
    box(H, [-5.6, 22.5, -3.6], [1, 9, 3], lock(1, 9, 3, 3), .1, [0, 0, 5], [-5, 31, -2], seed=5)
    box(H, [4.6, 24.5, -3.2], [1, 7, 2], lock(1, 7, 2, 2), .1, [0, 0, -8], [5, 31, -2], seed=6)
    # crown: combed back over a flat head top, so the head is no box
    box(H, [-4, 31.6, -3.8], [8, 1, 8], {f: ["h" * 8] for f in ("front", "back", "left", "right")} | {"top": ["hhhhhhhh"] * 8}, .15, [-3, 0, 0], [0, 32, 0], seed=7, lift=-1)
    box(H, [-3, 32.4, -1.5], [6, 1, 6], {f: ["h" * 6] for f in ("front", "back", "left", "right")} | {"top": ["hhhhhh"] * 6}, .1, [-5, 0, 0], [0, 32, 0], seed=8, lift=-1)
    # beard: jaw, middle, point, each tilted a little further
    box(H, [-3.5, 21.8, -4.9], [7, 3, 1], {"front": ["hh...hh", "hhhhhhh", ".hhhhh."], "left": ["h"] * 3, "right": ["h"] * 3, "bottom": ["hhhhhhh"]}, .15, seed=9)
    group(a, "beard", H, lambda: (box(H, [-2.5, 19.2, -5.1], [5, 3, 1], lock(5, 3, 1), .15, [-4, 0, 0], [0, 22, -4.6], seed=10), box(H, [-1.5, 16.4, -5.3], [3, 3, 1], lock(3, 3, 1), .1, [-9, 0, 5], [0, 20, -4.6], seed=11)))
    # the high tail: crimson cord, then three falling lengths, each at its own angle
    box(H, [-1.5, 30.6, 3.6], [3, 3, 2], {f: ["r" * w, "g" * w, "r" * w] for f, w in (("front", 3), ("back", 3), ("left", 2), ("right", 2))} | {"top": ["rrr"] * 2, "bottom": ["rrr"] * 2}, .1, [30, 0, 0], [0, 31, 4], seed=12)
    group(a, "tail", H, lambda: (box(H, [-2.5, 30.4, 5], [5, 4, 3], lock(5, 4, 3, 0) | {"bottom": ["hhhhh"] * 3}, .1, [28, 0, 0], [0, 32, 5], seed=13), box(H, [-2, 22.2, 7.0], [4, 9, 3], lock(4, 9, 3, 1), .2, [16, 0, 4], [0, 31, 8], seed=14),
                                         box(H, [-1.2, 15.6, 9.6], [3, 8, 2], lock(3, 8, 2, 3), .1, [30, 0, 10], [.4, 23.2, 10.4], seed=15), box(H, [1.0, 22.4, 7.6], [2, 8, 2], lock(2, 8, 2, 2), 0, [34, 0, -20], [1.6, 30, 7.6], seed=16)))
    # floating pages of the library, burning from one corner: they circle him slowly
    page = {"front": ["qqqq", "qllq", "qqqq", "qlqk", "qqke", "kke."], "back": ["qqqq", "qllq", "qqqq", "kqlq", "ekqq", ".ekk"], "left": ["q"] * 5 + ["."], "right": ["q"] * 4 + ["e", "."], "top": ["qqqq"]}
    group(a, "pages", B, lambda: [box(B, [x - 2, y, z], [4, 6, 1], page, 0, r, [x, y + 3, z], seed=20) for x, y, z, r in ((12, 25, -1, [12, 30, -14]), (13, 13, 6, [-18, -40, 20]), (-10.5, 25, 7, [10, 35, 16]))])
    a.save(os.path.join(OUT, "cinder_sage_parts"), kit=True); [g.update(file="cinder_sage_parts", bone=Armour.KIT[g["bone"]]) for g in GROUPS.values()]; return a

def armour():
    a = Armour(MATS); B, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"; one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # travelling mantle over chest and back, the hood lying down behind the neck with its crimson lining up
    one(B, [-4.5, 18.4, -2.5], [9, 6, 5], {"front": ["crr...rrc", "ccrr.rrcc", "cccrgrccc", "ccccrcccc", "gccccccgc", ".gg.c.gg."], "back": ["c" * 9] * 5 + ["g" * 9], "left": ["ccccc"] * 5 + ["ggggg"], "right": ["ccccc"] * 5 + ["ggggg"], "top": ["ccccccccc"] * 2 + ["cc.....cc"] * 3}, .45, seed=3, lift=1)
    one(B, [-5, 21.4, 2.2], [10, 4, 4], {"front": ["r" * 10] * 4, "back": ["c" * 10] * 3 + ["g" * 10], "left": ["cccc", "cccc", "cccc", ".ccc"], "right": ["cccc", "cccc", "cccc", ".ccc"], "top": ["cccccccccc", "crrrrrrrrc", "crrrrrrrrc", "rrrrrrrrrr"], "bottom": ["c" * 10] * 4}, .1, [14, 0, 0], [0, 23, 2], seed=5, lift=1)
    # belt, prayer cord with tassel
    one(B, [-4.5, 11.4, -2.5], [9, 2, 5], {"front": ["llllggglr"[:9], "llllglllr"[:9]], "back": ["l" * 9] * 2, "left": ["lllll"] * 2, "right": ["lllll"] * 2}, .35, seed=6)
    # the burning train: centre, his right, his left, and one torn crimson length on top
    m1, m2, m3 = [0, 1, 3, 2, 0, 1, 4, 2], [3, 1, 0, 2, 4, 1], [5, 3, 1, 0, 2, 3]
    group(a, "train_middle", B, lambda: one(B, [-3.5, 1.4, 3], [7, 19, 1], cloth(7, 19, 1, "c", m1), 0, [9, 0, 0], [0, 20.4, 3], seed=7))
    group(a, "train_right", B, lambda: one(B, [-6, 3, 2.8], [5, 17, 1], cloth(5, 17, 1, "p", m2, 11), 0, [14, 0, 9], [-3, 20, 3], seed=8))
    group(a, "train_left", B, lambda: one(B, [1.4, 2, 2.7], [5, 18, 1], cloth(5, 18, 1, "c", m3, 12), 0, [17, 0, -10], [3, 20, 3], seed=9))
    # shoulders: his right a layered charcoal cape, his left the long crimson half-cloak over the arm that casts
    cap = ["ccccc", "ccccc", "ccccc", "ggggg"]
    one(RA, [-8.6, 20.4, -2.5], [5, 4, 5], {f: cap for f in ("front", "back", "right")} | {"top": ["ccccc"] * 5}, .25, [0, 0, 7], [-5, 24, 0], seed=2, lift=1)
    one(RA, [-8.9, 17.6, -2.5], [5, 4, 5], {f: burn(5, 4, "p", q) for f, q in (("front", [1, 0, 1, 0, 0]), ("back", [0, 1, 0, 1, 0]), ("right", [0, 1, 1, 0, 1]))}, .05, [0, 0, 11], [-5, 24, 0], seed=4)
    one(LA, [3.6, 19.6, -3], [6, 5, 6], {f: ["rrrrrr"] * 4 + ["gggggg"] for f in ("front", "back", "left")} | {"top": ["rrrrrr"] * 6}, .2, [0, 0, -8], [5, 24, 0], seed=11, lift=1)
    group(a, "half_cloak", LA, lambda: (one(LA, [8.4, 9.4, -2.8], [1, 12, 6], cloth(1, 12, 6, "r", [2, 0, 1, 3, 1, 4]), .05, [0, 0, 13], [8.6, 21, 0], seed=12), one(LA, [3.8, 8.6, 2.6], [5, 13, 1], cloth(5, 13, 1, "r", [4, 2, 0, 1, 3]), .05, [16, 0, -6], [6, 21, 2.6], seed=13)))
    # wide sleeves: a bell round each wrist, open below, torn and glowing
    a.box(RA, [-8.4, 12.6, -2.6], [5, 5, 5], {"front": burn(5, 5, "c", [0, 1, 0, 0, 1]), "back": burn(5, 5, "c", [1, 0, 1, 0, 0]), "right": burn(5, 5, "c", [0, 1, 0, 1, 0]), "left": burn(5, 5, "p", [0, 0, 1, 0, 0]), "top": ["ccccc"] * 5}, .25, seed=14)
    # robe skirts: they walk with the legs; plum inside the opening, charcoal outside, dull gold line, burnt hem
    base = ["pcccc", "ppccc"] * 6
    for bone, x, sg, seed, ms in ((RL, -4.9, 1, 15, [0, 2, 1, 0, 3, 1]), (LL, -.1, -1, 16, [1, 3, 0, 1, 0, 2])):
        fr = burn(5, 11, ["cccpp"] if sg > 0 else ["ppccc"], ms, 6)
        one(bone, [x, 1.2, -3], [5, 11, 6], {"front": fr, "back": burn(5, 11, "c", ms[::-1], 6), "right": burn(6, 11, "c" if sg > 0 else "p", ms, 6), "left": burn(6, 11, "p" if sg > 0 else "c", ms[2:] + ms[:2], 6), "top": ["ccccc"] * 6}, .15, [0, 0, 7 * sg], [-2 * sg, 12, 0], seed=seed)
    # the last book of the library, strapped to his left thigh
    one(LL, [5.8, 5.2, -2.4], [2, 6, 5], {"left": ["ggllg", "lllll", "lgggl", "lgegl", "lgggl", "gllgg"], "right": ["lllll"] * 6, "front": ["ql"] * 6, "back": ["lq"] * 6, "top": ["qqlll"[:2]] * 5, "bottom": ["qq"] * 5}, .1, [0, 0, -12], [5, 12, 0], seed=17)
    # the censer on its chain at his right hip: chain, cage, coal inside
    group(a, "censer", RL, lambda: (one(RL, [-6.6, 8.6, -4], [1, 4, 1], {f: ["g", ".", "g", "g"] for f in ("front", "back", "left", "right")}, -.1, seed=18), one(RL, [-7.6, 5, -5], [3, 4, 3], {f: ["ggg", "g.g", "g.g", "ggg"] for f in ("front", "back", "left", "right")} | {"top": ["ggg"] * 3, "bottom": ["ggg"] * 3}, .1, seed=19), one(RL, [-7.1, 5.6, -4.5], [2, 2, 2], "e", .1, seed=20, lift=1)))
    a.box("armorRightBoot", [-3.9, 0, -2.5], [4, 3, 5], {"front": ["llll", "kkkk", "kkkk"], "back": ["llll", "kkkk", "kkkk"], "left": ["lllll", "kkkkk", "kkkkk"], "right": ["lllll", "kkkkk", "kkkkk"], "top": ["kkkk"] * 5, "bottom": ["kkkk"] * 5}, .3, seed=21)
    a.save(os.path.join(OUT, "cinder_sage_armour")); [g.setdefault("file", "cinder_sage_armour") for g in GROUPS.values()]; return a

def glow(a, name):
    """the light: only ember texels of the two bright steps."""
    hot = {hexrgb(c) for c in EMBER[1:]}; im = a.img; g = Image.new("RGBA", im.size); n = t = 0
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y)); t += p[3] > 0
            if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name + "_glow.png")); return n, t

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); p, q = parts(), armour(); n = [sum(len(c) for c in x.cubes.values()) for x in (p, q)]; g = [glow(p, "cinder_sage_parts"), glow(q, "cinder_sage_armour")]
    json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), "glow", [f"{a}/{b}" for a, b in g]); assert sum(n) <= 45, "SSR limit is 45 cubes"
