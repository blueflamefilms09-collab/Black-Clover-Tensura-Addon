"""Wavecaller Adept rework, PREVIEW ONLY: skin, hat, hair, coat, glow masks. Script-made with npc_skin_guide/tools/skin_kit.py (the rule 15 fallback, not Blockbench, not Blender).
Run: python3 -B build_look.py      writes ../model/. Colours are the shipped model's own (navy, gold, coral, teal, black boots, dark blue hair, cyan eyes) plus the card's pale hair, white silk and pearl."""
import json, math, os, sys
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, *[".."] * 7)); OUT = os.path.join(HERE, "..", "model")
sys.path.insert(0, os.path.join(ROOT, "npc_skin_guide", "tools"))
from skin_kit import Skin, Armour, ramp, hexrgb
from heads import paint_head
from PIL import Image

LIGHT = ["#1e7896", "#3cb0c8", "#6fe0ee", "#a8f4f8", "#e4ffff"]
MATS = {"s": ["#b98f86", "#d3b0a2", "#ecd0bf", "#f6e0d0", "#fdeee0"], "h": ["#6f9cc4", "#8fbcdc", "#b2d8ec", "#cfeaf5", "#ecf9fb"], "d": ["#20334e", "#2b4569", "#38597f", "#4a7299", "#6390b4"],
        "n": ["#0c162f", "#121f42", "#1b3163", "#26437c", "#345794"], "c": ["#a32a12", "#cc4426", "#f0673f", "#ff8a62", "#ffb08c"], "t": ["#104252", "#19667f", "#1e7f9c", "#2f9db8", "#55c0d2"],
        "g": ["#7d5218", "#b07c2a", "#dcae4c", "#f4ce72", "#fff0aa"], "w": ["#9fb0cc", "#c3d0e2", "#dfe8f1", "#f1f6f8", "#ffffff"], "b": ["#0e0e12", "#16161c", "#22222b", "#30303c", "#444452"], "p": ["#d2bfae", "#e4d3c0", "#f2e5d2", "#faf0e0", "#fff8ec"], "k": ["#c08c9c", "#d6a4ae", "#e8bcc2", "#f2d0d2", "#f8dfde"], "q": ["#88a4ca", "#a0bbda", "#b6cfe6", "#cadff0", "#deedf7"], "o": ["#fffdf6"] * 5,
        "f": ["#66b8da", "#86d2ec", "#a6e6f8", "#c8f4fd", "#ecffff"], "e": ["#c0ab6c", "#dccb8c", "#f0e4ae", "#fbf3c8", "#fffbe2"], "x": LIGHT}           # p k q o = a pearl's cream, pink, pale blue and its one highlight; e = the shipped cream cuff; f = foam, a pale aqua so that shade turns it to water and not to grey
SIDES = ("front", "back", "left", "right")

def skin():
    s = Skin(MATS)
    # body: navy coat open over the teal tabard with its cream-gold border; white silk crosses at the throat; a coral mantle yoke
    s.strip("body", ["cccc|ccwsswcc|cccc|cccccccc", "cccc|cgwwwwgc|cccc|cccccccc", "cccn|cgtwwtgc|nccc|cncccccn", "ncnn|ngttttgn|nncn|nncnncnn", "nnnn|ngttttgn|nnnn|nnnnnnnn", "nnnn|ngttttgn|nnnn|nnnnnnnn", "nnnn|ngttttgn|nnnn|nnnnnnnn",
                      "nnnn|ngttttgn|nnnn|nnnnnnnn", "gggg|gggggggg|gggg|gggggggg", "cccc|cccccccc|cccc|cccccccc", "nnnn|ngttttgn|nnnn|nnnnnnnn", "nnnn|ngttttgn|nnnn|nnnnnnnn"], seed=4)
    s.cap("body", "top", ["cccccccc"] * 4); s.cap("body", "bottom", ["nnnnnnnn"] * 4)
    N = "....|........|....|........"
    s.strip("body", [N, N, "....|........|....|........", "....|g......g|....|........", "....|.g....g.|....|........", N, N, N, "....|........|....|........", "....|........|....|........", N, N], over=True, seed=9, lift=1)
    s.strip("arm_r", ["cccc|cccc|cccc|cccc"] * 2 + ["cncc|ccnc|cccn|nccc"] + ["nnnn|nnnn|nnnn|nnnn"] * 5 + ["eeee|eeee|eeee|eeee", "gggg|gggg|gggg|gggg", "ssss|ssss|ssss|ssss", "ssss|ssss|ssss|ssss"], seed=5, folds=.24)
    s.cap("arm_r", "top", ["cccc"] * 4); s.cap("arm_r", "bottom", ["ssss"] * 4)
    E = "....|....|....|...."
    s.strip("arm_r", [E] * 4 + ["g..g|g..g|g..g|g..g", ".gg.|.gg.|.gg.|.gg."] + [E] * 6, over=True, seed=7, lift=0)
    # legs: charcoal trousers with the gold band, black boots
    s.strip("leg_r", ["tttt|tttt|tttt|tttt"] * 4 + ["gggg|gggg|gggg|gggg"] + ["bbbb|bbbb|bbbb|bbbb"] * 7, seed=6); s.cap("leg_r", "top", ["bbbb"] * 4); s.cap("leg_r", "bottom", ["bbbb"] * 4)
    s.strip("leg_r", [E] * 7 + ["....|g..g|....|....", "....|.gg.|....|...."] + [E] * 3, over=True, seed=2, lift=1)
    paint_head(s, "noelle", "#19667f", "#3cd0e0", "#20334e", shadow="#b1b9cc")
    # the face by hand: even skin between hair at both edges, both eyes clear, the gap between the brows closed by one hair tip, a small light smile
    for y in range(3, 8):
        for x in range(1, 7):
            s.px("head", "front", x, y, None, over=True)
            if not (y < 6 and x in (1, 2, 5, 6)): s.px("head", "front", x, y, ("s", 3 if y < 7 else 2))
        for x in (0, 7): s.px("head", "front", x, y, ("h", 1)); s.px("head", "front", x, y, ("h", 2 if y < 6 else 1), over=True)
    for x in (3, 4): s.px("head", "front", x, 3, ("h", 2))
    for x in (1, 6): s.px("head", "front", x, 6, "#f3cdbd")
    s.px("head", "front", 3, 7, "#dba497"); s.px("head", "front", 4, 7, "#e6b9aa")
    s.save(os.path.join(OUT, "wavecaller.png"))

def wave(w, h, base, cut, foam="f", line="g"):
    """a hanging cloth whose hem is a row of waves: cut[c] = pixels missing under column c; above the edge a foam pixel, then the gold line."""
    R = [list(base[i % len(base)]) if len(base[i % len(base)]) == w else [base[i % len(base)]] * w for i in range(h)]
    for c in range(w):
        b = h - 1 - cut[c % len(cut)]
        for y in range(b + 1, h): R[y][c] = "."
        R[b][c] = foam
        if b > 1: R[b - 1][c] = line
    return ["".join(r) for r in R]
def cloth(w, h, d, base, cut, foam="f", line="g", inner=None):
    return {"front": wave(w, h, inner or base, cut[::-1], foam, line), "back": wave(w, h, base, cut, foam, line), "left": wave(d, h, base, cut[-1:], foam, line), "right": wave(d, h, base, cut[:1], foam, line)}
def lock(w, h, d, cut=2, dark=2):
    """a strand: pale at the root, the shipped dark blue at the point."""
    def f(n):
        R = []
        for y in range(h):
            k = max(0, min(n - 1, cut - (h - 1 - y))); m = "d" if y >= h - dark else "h"; R.append("." * (k // 2) + m * (n - k) + "." * (k - k // 2))
        return R
    return {"front": f(w), "back": f(w), "left": f(d), "right": f(d), "top": ["h" * w] * d}
def wrap(w, h, d, rows, top=None, bottom=None):
    """the same rows round all four sides; a row is one letter or a pattern that repeats."""
    o = {f: [(r * 20)[:n] for r in rows] for f, n in zip(SIDES, (w, w, d, d))}
    if top: o["top"] = [(top * 20)[:w]] * d
    if bottom: o["bottom"] = [(bottom * 20)[:w]] * d
    return o

GROUPS = {}                                                   # moving group -> bone, first and last cube; the loader drops unknown bones, so the groups live in a side file
def group(a, name, bone, build): n = len(a.cubes[bone]); build(); GROUPS[name] = {"bone": bone, "cubes": [n, len(a.cubes[bone]) - 1]}

def parts():
    a = Armour(MATS); H, B = "armorHead", "armorBody"; box = lambda *k, **q: a.box(*k, mirror=False, **q)
    girdle = {"front": ["pop", "kpq"], "left": ["pkp", "qkp"], "right": ["ppk", "kqp"], "back": ["pkp", "qpk"], "top": ["ppp"] * 3, "bottom": ["qqq"] * 3}; poles = {f: ["pp", "pk", "qq"] for f in SIDES} | {"top": ["pp"] * 2, "bottom": ["qk"] * 2}
    def pearl(x, y, z, i, r): box(B, [x - 1.5, y - 1, z - 1.5], [3, 2, 3], girdle, i, r, [x, y, z], seed=20); box(B, [x - 1, y - 1.5, z - 1], [2, 3, 2], poles, i, r, [x, y, z], seed=21)      # a cross of two cubes: round outline from every side
    # --- the hat: a wide brim that dips in front and lifts at both sides, the crown with its gold marks, then a cone that rolls over like a breaking wave
    brim = ["g" * 14] + ["g" + "n" * 12 + "g"] * 12 + ["g" * 14]
    box(H, [-7, 30.6, -7], [14, 1, 14], {**{f: ["g" * 14] for f in SIDES}, "top": brim, "bottom": ["t" * 14] * 14}, 0, [-5, 0, 0], [0, 30.6, 0], seed=2)
    for x, sg in ((-10, 1), (7, -1)):
        side = ["ggg"] + [("gnn" if sg > 0 else "nng")] * 10 + ["ggg"]
        box(H, [x, 30.6, -6], [3, 1, 12], {"front": ["ggg"], "back": ["ggg"], "left": ["g" * 12], "right": ["g" * 12], "top": side, "bottom": ["ttt"] * 12}, 0, [-5, 0, 24 * sg], [-7 * sg, 30.6, 0], seed=3)
    crown = {"front": ["gnnngnnng", "gnnngnnng", "ngnngnngn", "ggggggggg"], "back": ["n" * 9] * 3 + ["g" * 9], "left": ["nnnnnnnng", "nnnnnnnng", "nnnnnnnnn", "g" * 9], "right": ["gnnnnnnnn", "gnnnnnnnn", "n" * 9, "g" * 9], "top": ["n" * 9] * 9}
    box(H, [-4.5, 31.4, -4.5], [9, 4, 9], crown, .1, [-5, 0, 0], [0, 30.6, 0], seed=4)
    def cone():
        # its spine in (height, depth): up, a little back, then over and down in front, the whole roll turned 28 degrees to his right so the curl shows from the front too. Every length is one cube turned along the spine
        spine, yaw = [(34.4, .3), (37.2, 1.9), (40.2, 1.9), (42.6, -.7), (42.8, -4), (40.8, -6.2), (39.4, -6.4)], 28; at = lambda z: (z * math.sin(math.radians(yaw)) + .9, z * math.cos(math.radians(yaw)))
        foam = ("nn", "fn", "nf", "ff", "ff", "ff")                                                              # left and right edge of the hollow side, one pair per length, broken on purpose
        for k, (w, h) in enumerate(((7, 4), (6, 4), (5, 4), (4, 4), (3, 3))):
            (y, z), (y2, z2) = spine[k], spine[k + 1]; x, zz = at(z); l = [foam[k][0], foam[k + 1][0], "n", foam[k][0]][:h]; r = [foam[k + 1][1], foam[k][1], foam[k][1], "n"][:h]
            art = {"front": [l[i] + "t" * (w - 2) + r[i] for i in range(h)], "right": ["n" * (w - 1) + l[i] for i in range(h)], "left": [r[i] + "n" * (w - 1) for i in range(h)], "back": [r[(i + 1) % h] + "n" * (w - 2) + ("f" if k in (1, 2) and (i + k) % 4 else "n") for i in range(h)], "top": ["n" * w] * (w - 1) + ["t" * w], "bottom": ["n" * w] * w}
            if k == 0: art = {f: q[:2] + (["n" * len(q[0]), "g" * len(q[0])] if f in SIDES else q[2:]) for f, q in art.items()}
            if k > 2: art["back"] = {3: ["nfnn", "nnnn", "nnnf", "nnnn"], 4: ["fff", "nff", "nnf"]}[k]                      # the crest whitens towards the lip
            box(H, [x - w / 2, y - .5, zz - w / 2], [w, h, w], art, -.05 * k, [math.degrees(math.atan2(z - z2, y2 - y)), yaw, 0], [x, y, zz], seed=5 + k)
        x, zz = at(-6.3); box(H, [x - 2, 38.6, zz - 1], [4, 3, 2], {"front": ["ffwf", "fw.f", "f..."], "back": ["fwff", "f.wf", "...f"], "left": ["ff", "ff", ".."], "right": ["ff", "ff", "ff"], "top": ["wffw", "fwwf"]}, 0, [8, yaw, 0], [x, 41, zz], seed=9)      # the lip breaks into foam
        x, zz = at(-4.4); box(H, [x - 1, 36.5, zz - 1], [2, 2, 2], {"front": ["op", "pk"], "left": ["pp", "kq"], "right": ["pp", "qk"], "back": ["pk", "qq"], "top": ["pp"] * 2, "bottom": ["qk", "kq"]}, -.25, [45, yaw, 35], [x, 37.5, zz], seed=9)      # the pearl the wave carries: one cube stood on its corner, six-sided from all round
    group(a, "hat_wave", H, cone)
    # coral sprig, scallop and a pearl string: on his left only
    sprig = ["c...c.", "cc..c.", ".c.cc.", ".ccc..", "wwwc..", "wcwc..", "www...", ".g...."]
    box(H, [2, 31, -6], [6, 8, 1], {"front": sprig, "back": [r[::-1] for r in sprig], "right": [r[0] for r in sprig]}, .1, [0, -14, -14], [4, 32, -5.5], seed=10, lift=1)
    group(a, "pearl_string", H, lambda: box(H, [8.8, 24.6, -3], [1, 8, 1], {f: ["g", "p", "g", "k", "g", "x", "c", "c"] for f in SIDES}, 0, seed=12))
    # --- hair: fringe, two uneven side locks, a long back that reaches the waist
    fr = ["hhhhhhhh"] * 3 + ["h..hh..h"]; box(H, [-4, 28, -5], [8, 4, 1], {"front": fr, "back": fr, "left": ["h"] * 4, "right": ["h"] * 4}, .12, seed=13)
    group(a, "side_locks", H, lambda: (box(H, [-5.5, 20.6, -4.2], [1, 11, 3], lock(1, 11, 3, 3, 6), .1, [2, 0, 5], [-5, 31, -3], seed=15), box(H, [4.5, 22.6, -4], [1, 9, 2], lock(1, 9, 2, 2, 5), .1, [2, 0, -7], [5, 31, -3], seed=16)))
    back = {f: [q if y < 7 else "".join("d" if (i * 5 + y * 3) % 7 < (y - 6) * 2 else c for i, c in enumerate(q)) for y, q in enumerate(rows)] if f != "top" else rows for f, rows in lock(8, 11, 2, 0, 0).items()}   # pale, breaking up into the shipped dark blue
    group(a, "back_hair", H, lambda: (box(H, [-4, 20, 3.4], [8, 11, 2], back, .1, [10, 0, 0], [0, 31, 4], seed=17), box(H, [-3.4, 12, 5.6], [4, 10, 1], lock(4, 10, 1, 3, 8), .1, [17, 0, 4], [-1, 21, 5.6], seed=18), box(H, [.2, 10, 5.5], [3, 12, 1], lock(3, 12, 1, 2, 9), .1, [14, 0, -7], [1, 21, 5.6], seed=19)))
    # --- two pearls that float round him, each in a curl of water
    group(a, "pearls", B, lambda: (pearl(-13, 18.5, 4, -.2, [0, 20, 12]), pearl(12.6, 12.5, 5, -.3, [0, -25, 12])))
    a.save(os.path.join(OUT, "wavecaller_parts"), kit=True); [g.update(file="wavecaller_parts", bone=Armour.KIT[g["bone"]]) for g in GROUPS.values()]; return a

def armour():
    a = Armour(MATS); B, RA, LA, RL, LL = "armorBody", "armorRightArm", "armorLeftArm", "armorRightLeg", "armorLeftLeg"; one = lambda *k, **q: a.box(*k, mirror=False, **q)
    # coral mantle over chest and back, its lower edge running down in drips as today
    one(B, [-4.5, 16.4, -2.5], [9, 8, 5], {"front": ["ccc...ccc", "cccc.cccc", "ccg...gcc", "cc.....cc", "gc.....cg", "c.......c", "c.......c", "........."], "back": ["c" * 9, "c" * 9, "ccccccccc", "cgcccccgc", "c.cc.cc.c", "g.cg.gc.g", "..c...c..", "..g...g.."],
        "left": ["ccccc", "ccccc", "ccccc", "gcccg", ".ccc.", ".gcg.", "..g..", "....."], "right": ["ccccc", "ccccc", "ccccc", "gcccg", ".ccc.", ".gcg.", "..g..", "....."], "top": ["ccccccccc"] * 2 + ["cc.....cc"] * 3}, .4, seed=3, lift=0)
    # the tabard: long teal silk with the cream-gold border and a white wave drawn on it, free below the belt
    tab = ["gttttg"] * 6 + ["gtttfg", "gfttfg", "gffffg", "gffffg", "gttttg", "gggggg"]
    group(a, "tabard", B, lambda: one(B, [-3, 1.2, -3.5], [6, 12, 1], {"front": tab, "back": ["t" * 6] * 11 + ["g" * 6], "left": ["g"] * 12, "right": ["g"] * 12}, 0, [-4, 0, 0], [0, 13, -3], seed=6, lift=1))
    # belt, scallop clasp, pearls looped to one side
    one(B, [-4.5, 11.6, -2.5], [9, 2, 5], wrap(9, 2, 5, ["g", "c"]), .45, seed=7)
    one(B, [-1.5, 11.2, -3.7], [3, 3, 1], {"front": ["www", "wxw", ".g."], "back": ["www"] * 3, "left": ["w", "w", "."], "right": ["w", "w", "."], "top": ["www"], "bottom": [".g."]}, .25, seed=8, lift=1)
    one(B, [3.1, 6.8, -3.5], [3, 6, 1], {"front": ["p.k", "g.g", "q.p", "g.g", "k.p", ".g."]}, .1, seed=9, lift=1)      # one bead, one gold link, all the way round the loop
    # the coat tails: middle, right, left; navy outside, coral lining inside, a hem of foam
    group(a, "coat_middle", B, lambda: one(B, [-3.5, 1.2, 2.7], [7, 12, 1], cloth(7, 12, 1, "n", [0, 1, 2, 2, 1, 0, 1], inner="c"), 0, [12, 0, 0], [0, 12.6, 2.8], seed=10))
    group(a, "coat_right", B, lambda: one(B, [-6, 1.6, 2.4], [4, 11, 1], cloth(4, 11, 1, "n", [2, 1, 0, 1], inner="c"), 0, [18, 0, 12], [-3, 12.6, 2.6], seed=11))
    group(a, "coat_left", B, lambda: one(B, [2, 1.6, 2.4], [4, 11, 1], cloth(4, 11, 1, "n", [1, 0, 1, 2], inner="c"), 0, [18, 0, -12], [3, 12.6, 2.6], seed=12))
    # coral shoulder wings as today, now three swept fins of one coral branch on a gold-edged plate
    a.box(RA, [-8.8, 21.4, -2.5], [5, 3, 5], {**{f: ["ccccc", "ccccc", "ggggg"] for f in ("front", "back", "right")}, "top": ["ccccc"] * 5}, .2, [0, 0, 6], [-5, 24, 0], seed=13)
    # coral as Minecraft grows it: two thin sprays that cross, one tall and forked twice, one short; no box ends, so nothing reads as a fist
    tall = ["c.....", "c..c..", "cc.c..", ".c.c.c", ".ccccc", "..ccc.", "...cc.", "...cc."]; low = ["c....", "cc.c.", ".c.c.", ".ccc.", "..ccc"]; both = lambda q: {"front": q, "back": [r[::-1] for r in q]}
    a.box(RA, [-12, 23.4, -.6], [6, 8, 0], both(tall), 0, [0, -28, -14], [-7.6, 24, -.6], seed=14, lift=1)
    a.box(RA, [-11.4, 23.4, .6], [5, 5, 0], both(low), 0, [0, 46, -34], [-7.4, 24, .6], seed=15, lift=1)
    # wide sleeves: navy bell with the gold band, white silk falling out of it
    a.box(RA, [-8.5, 14.2, -2.5], [5, 4, 5], {**{f: ["nnnnn", "nnnnn", "ggggg", "eeeee"] for f in SIDES}, "top": ["nnnnn"] * 5}, .3, seed=16)
    a.box(RA, [-8, 9.4, 2.4], [4, 7, 1], {"front": wave(4, 7, "w", [2, 1, 0, 1], "w", "w"), "back": ["nnnn"] * 2 + wave(4, 5, "w", [1, 0, 1, 2], "w", "w"), "left": ["w"] * 6 + ["."], "right": ["w"] * 5 + ["."] * 2}, .1, [8, 0, 0], [-6, 16, 2.4], seed=17)
    # skirts: they walk with the legs; navy outside, teal lining at the opening, gold line, foam hem
    for bone, x, sg, sd, q in ((RL, -4.7, 1, 18, [1, 0, 1, 2, 1, 0]), (LL, -.3, -1, 19, [0, 1, 2, 1, 0, 1])):
        fr = ["nnngt", "nnngt"] if sg > 0 else ["tgnnn", "tgnnn"]
        one(bone, [x, 2.4, -2.9], [5, 10, 6], {"front": wave(5, 10, fr, [4, 5, 6, 6, 6][::sg], "f", "g"), "back": wave(5, 10, "n", q, "f", "g"), "right": wave(6, 10, "n" if sg > 0 else "t", q, "f", "g"), "left": wave(6, 10, "t" if sg > 0 else "n", q, "f", "g")}, .1, [0, 0, 8 * sg], [-2 * sg, 12, 0], seed=sd)
    a.box("armorRightBoot", [-3.9, 0, -2.4], [4, 5, 5], {"front": ["g..g", "bggb", "bbbb", "bbbb", "bbbb"], "back": ["gggg"] + ["bbbb"] * 4, "left": ["ggggg"] + ["bbbbb"] * 4, "right": ["ggggg", "bbbbb", "bbxbb", "bbbbb", "bbbbb"], "top": ["bbbb"] * 5, "bottom": ["bbbb"] * 5}, .25, seed=21)
    a.save(os.path.join(OUT, "wavecaller_armour")); [g.setdefault("file", "wavecaller_armour") for g in GROUPS.values()]; return a

def glow(a, name):
    """light: the water texels and one highlight per pearl, so the pearls keep their shading."""
    hot = {hexrgb(c) for c in LIGHT[2:] + MATS["o"]}; im = a.img; g = Image.new("RGBA", im.size); n = t = 0
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y)); t += p[3] > 0
            if p[3] and p[:3] in hot: g.putpixel((x, y), p); n += 1
    g.save(os.path.join(OUT, name + "_glow.png")); return n, t

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True); skin(); p, q = parts(), armour(); n = [sum(len(c) for c in x.cubes.values()) for x in (p, q)]; g = [glow(p, "wavecaller_parts"), glow(q, "wavecaller_armour")]
    json.dump(GROUPS, open(os.path.join(OUT, "moving_groups.json"), "w"), indent=1); print("cubes", n, sum(n), "glow", g); assert sum(n) <= 45, "SR limit is 45 cubes"
