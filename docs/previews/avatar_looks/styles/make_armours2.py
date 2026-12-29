"""Six more wearable class armours: cleric, monk, bard, necromancer, warlock, artificer. Own designs, apart from the avatar outfits of the same classes. In the mod: bake_armours.py."""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_armours import *
def slab(w, h, d, m): return {f: [m * n] * h for f, n in (("front", w), ("back", w), ("left", d), ("right", d))} | {"top": [m * w] * d, "bottom": [m * w] * d}
def flower(a, bone, x, y, z):
    """five blocks: four petals round a lit heart"""
    a.box(bone, [x, y, z], [1, 1, 1], "g", .1, **J)
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): a.box(bone, [x + dx, y + dy, z], [1, 1, 1], "p", 0, **J)

def cleric(s):
    """Sunvow: a tall mitre helm over a white veil, a gold sun on the breastplate, prayer strips, two lit candles on one shoulder"""
    under(s); a = Armour({**s.mats, "i": ramp("#ece6d6", 1.1), "a": ramp("#d9a83c", 1.1), "m": ramp("#b8483c", 1.1), "o": ramp("#f6f1e2", .9), "x": ramp("#5a4030"), "g": glow("#b06a10", "#f0a82a", "#ffd86a", "#fff2b8", "#ffffff")}, 128)
    helm(a, [E8("i"), front8("iiiaaiii", "i"), E8("a"), front8("i......i", "i")] + [front8("o......o", "o")] * 4, .9)
    for y, w, h, rows in ((32.8, 8, 2, ["iiiaaiii", "aaaaaaaa"]), (34.8, 6, 2, ["iaggai", "iaggai"]), (36.8, 4, 1, ["iaai"]), (37.8, 2, 1, ["aa"])):
        a.box(H, [-w / 2, y, -3 if w > 4 else -2], [w, h, 6 if w > 4 else 4], {"front": rows, "back": rows} | {f: ["i" * (6 if w > 4 else 4)] * (h - 1) + ["a" * (6 if w > 4 else 4)] for f in ("left", "right")} | {"top": solid(w, 6 if w > 4 else 4, "i" if w > 2 else "a")}, 0, **J)
    sheetbox(a, H, [-4, 19.4, 5], [8, 10, 1], hem(8, 10, "o", "a"), [6, 0, 0], [0, 29, 5], False)
    chest(a, ["iiii|iiiiiiii|iiii|iiiiiiii", "iiii|iaiiiiai|iiii|iiiiiiii", "iiii|iiaggaii|iiii|iiiaaiii", "iiii|iigaagii|iiii|iiiaaiii", "iiii|aagaagaa|iiii|iaaaaaai", "iiii|iiaggaii|iiii|iiiaaiii", "iiii|iaiiiiai|iiii|iiiaaiii", "iiii|iiiaaiii|iiii|iiiaaiii", "aaaa|aaaaaaaa|aaaa|aaaaaaaa"], .8); belt(a, "m", "a")
    a.box(B, [-1.5, 18.7, -3.8], [3, 3, 1], {"front": ["aga", "ggg", "aga"], "back": ["aaa"] * 3, "left": ["a"] * 3, "right": ["a"] * 3, "top": ["aaa"], "bottom": ["aaa"]}, 0, **J)
    pad(a, "i", "a", r=3); upper(a, [FULL("o")] * 6 + [FULL("a")], .4); glove(a, [FULL("a"), FULL("i"), R4("iaai", "iaai", "iaai", "iaai"), FULL("i"), FULL("a")], .6, 12.4)
    for x, z, h in ((-8, -1.6, 3), (-6.4, .4, 2)):                                          # candles stand on the right shoulder and move with it
        a.box(RA, [x, 24.6, z], [1, h, 1], "o", .1, [0, 0, 3], [-5, 22, 0], **J); a.box(RA, [x, 24.8 + h, z], [1, 1, 1], "g", -.2, [0, 0, 3], [-5, 22, 0], **J)
    for x, h, m in ((-3.4, 9, "o"), (1.4, 9, "o")): a.box(B, [x, 12.2 - h, -3.6], [2, h, 1], {"front": [m * 2, "am", "ma"] * 2 + [m * 2, "aa", "mm"], "back": [m * 2] * h, "left": [m] * h, "right": [m] * h}, 0, [-6, 0, 0], [0, 12.4, -3], **J)
    thigh(a, [FULL("o"), FULL("i"), R4("iiii", "iaai", "iiii", "iiii"), FULL("a")], .5); boot(a, [FULL("a"), R4("iiii", "iaai", "iiii", "iiii"), FULL("i"), FULL("i"), FULL("a"), FULL("i")], .65, "a"); skirt(a, "o", "a", 8, 12.4, 9)
    return a

def monk(s):
    """Stillpeak: a stone temple guardian: carved plates with moss, a stone brow with a topknot, jade beads, an orange sash over one shoulder"""
    under(s); a = Armour({**s.mats, "i": ramp("#8c8f94", 1.25), "x": ramp("#54575e", 1.1), "l": ramp("#5f8f3e", 1.3), "m": ramp("#d9762a", 1.1), "w": ramp("#e6dcc6", 1.0), "r": ramp("#7a2f24", 1.1), "g": glow("#0a5a3a", "#1fa56a", "#58dc9c", "#b8ffdc", "#ffffff")}, 128)
    helm(a, [front8("iixiixii", "i"), front8("ixxiixxi", "i"), E8("x"), front8("i......i", "i"), front8("x......x", "x"), front8("i......i", "i")], .9, "i")
    a.box(H, [-1, 29.6, -5.6], [2, 2, 1], "g", 0, **J); both(a, H, 1, 28.9, -5.5, 4, 1, 1, "i")                       # the third eye and heavy stone brows
    a.box(H, [-2, 32.8, -2], [4, 2, 4], ring((4, 4, 4, 4), 2, "i", "x") | {"top": solid(4, 4, "l")}, 0, **J); a.box(H, [-1, 34.8, -1], [2, 2, 2], "i", 0, **J); both(a, H, 4.9, 26.4, -1.4, 1, 3, 3, "x")
    for x, z, w in ((-3.6, 1, 3), (1, 2, 2)): a.box(H, [x, 32.6, z], [w, 1, 2], "l", .15, **J)
    chest(a, ["iiii|iiiiiiii|iiii|iiiiiiii", "iixi|ixxiixxi|ixii|iixxxxii", "ixii|ixiiiixi|iixi|ixiiiixi", "iiii|iiixxiii|iiii|ixixxixi", "llii|iixiixii|iill|ixixxixi", "ilii|iixiixii|iili|ixiiiixi", "iiii|iiixxiii|iiii|iixxxxii", "xxxx|xxxxxxxx|xxxx|xxxxxxxx"], .8); belt(a, "r", "w")
    a.box(B, [-1.1, 11.6, -3.5], [2, 13, 1], {"front": ["mm"] * 12 + ["ww"], "back": ["mm"] * 13, "left": ["m"] * 13, "right": ["m"] * 13}, 0, [0, 0, 36], [0, 18.2, -3], **J); a.box(B, [-1.1, 11.6, 2.5], [2, 13, 1], "m", 0, [0, 0, 36], [0, 18.2, 3], **J)
    for k, (x, y) in enumerate(((-4, 22.6), (-3.2, 21), (-1.9, 19.8), (-.5, 19.4), (.9, 19.8), (2.2, 21), (3, 22.6))): a.box(B, [x, y, -4.2], [1, 1, 1], "g" if k == 3 else "r", .15, **J)
    A5 = {f: ["iiiii", "ixxxi", "iixii", "xxxxx"] for f in ("front", "back", "left", "right")} | {"top": ["illii", "lllii", "iliii", "iiiii", "iiiii"]}
    a.box(RA, [-8.7, 20.4, -2.5], [5, 4, 5], A5, 0, [0, 0, 3], [-5, 22, 0]); upper(a, [FULL("w")] * 7 + [FULL("r")], .3)
    glove(a, [FULL("r"), FULL("i"), R4("ixxi", "ixxi", "ixxi", "ixxi"), FULL("i"), FULL("x")], .7, 11.8)
    for z in (-2, -.5, 1): a.box(RA, [-9.1, 11.8, z], [1, 2, 1], "i", .1)                      # knuckles
    thigh(a, [FULL("m"), FULL("m"), FULL("m"), FULL("r")], .55); boot(a, [FULL("r")] + [FULL("w"), R4("wwww", "wrrw", "wwww", "wwww")] * 2 + [FULL("i")], .55, "i"); skirt(a, "m", "w", 5, 12.4, 10)
    a.box(B, [-1.5, 4.6, -3.7], [3, 8, 1], {"front": ["mmm", "mmm", "mwm", "www", "mwm", "mmm", "mmm", "www"], "back": ["mmm"] * 8, "left": ["m"] * 8, "right": ["m"] * 8}, 0, [-7, 0, 0], [0, 12.4, -3], **J)
    return a

def bard(s):
    """Larksong: a gold half mask with a fan of plumes, a violet tailcoat with a stave of notes on the back, pan pipes at the belt"""
    under(s); a = Armour({**s.mats, "m": ramp("#5a3a8c", 1.2), "a": ramp("#e8b84a", 1.1), "o": ramp("#f2ead8", 1.0), "t": ramp("#2a9a94", 1.1), "r": ramp("#d8466a", 1.1), "x": ramp("#231a30"), "g": glow("#7a4a08", "#e0a020", "#ffd860", "#fff4b8", "#ffffff")}, 128)
    helm(a, [E8("m"), front8("mmmmmmmm", "m"), E8("a")], .85)
    a.box(H, [-5, 26.4, -5.6], [10, 3, 1], {"front": ["aaa....aaa", "aa..aa..aa", "aaa.aa.aaa"], "back": ["aaa....aaa", "aa..aa..aa", "aaa.aa.aaa"], "left": ["a"] * 3, "right": ["a"] * 3, "top": ["a" * 10]}, 0, **J)
    for k, (h, m, r) in enumerate(((9, "t", 4), (10, "r", 22), (8, "a", 42))): a.box(H, [4.9 + k * .15, 28.8, -2.4 + k * 1.1], [1, h, 2], {f: ["m." if f == "left" else ".m"] + [m * 2] * (h - 3) + ["xx"] * 2 for f in ("left", "right")} | {"front": [m] * h, "back": [m] * h}, 0, [-r, 0, -12], [5.4, 28.8, -1], **J)
    a.box(H, [5.2, 28.4, -2], [1, 2, 2], "g", .1, **J)
    chest(a, ["mmmm|mmoooomm|mmmm|mmmmmmmm", "mmmm|mmoggomm|mmmm|mmmmaamm", "mmmm|maoooomm|mmmm|aaaaamaa", "mmmm|mmaooamm|mmmm|mmmmammm", "mmmm|mmattamm|mmmm|aaaaaaaa", "mmmm|mmattamm|mmmm|mammmmmm", "mmmm|mmattamm|mmmm|aaamaaaa", "mmmm|mmattamm|mmmm|mmaammmm", "mmmm|mmmttmmm|mmmm|mmmmmmmm"], .65); belt(a, "x", "a")
    both(a, B, 1.2, 14, -3.4, 1, 1, 1, "a", -.1); both(a, B, 1.2, 16.4, -3.4, 1, 1, 1, "a", -.1)
    for x in (1, -1): X = 2.2 if x > 0 else -5.2; a.box(B, [X, 21.6, -3.4], [3, 3, 1], {"front": ["mmm", "aam" if x < 0 else "maa", "a.." if x < 0 else "..a"], "back": ["mmm"] * 3, "top": ["mmm"], "left": ["m"] * 3, "right": ["m"] * 3}, 0, **J)
    a.box(B, [-4.6, 22, 2.4], [9, 4, 1], {"back": ["m" * 9] * 3 + ["a" * 9], "front": ["a" * 9] + ["t" * 9] * 3, "top": ["a" * 9], "left": ["m"] * 4, "right": ["m"] * 4}, 0, [-12, 0, 0], [0, 22, 3], **J)
    a.box(RA, [-8.6, 22, -2.5], [5, 2, 5], {f: ["aaaaa", "a.a.a"] for f in ("front", "back", "left", "right")} | {"top": solid(5, 5, "m")}, 0, [0, 0, 3], [-5, 22, 0]); upper(a, [FULL("m")] * 8, .4)
    a.box(RA, [-8.5, 13.4, -2.5], [5, 3, 5], ring((5, 5, 5, 5), 3, "m", "a"), 0); glove(a, [FULL("o")] * 2, .35, 11.9)
    for x, b in ((-4.6, RL), (.6, LL)): sheetbox(a, b, [x, 1.4, 2.2], [4, 11, 1], ["mmmm"] * 7 + (["mmma", "mmma", "mmaa", "aaa."] if x < 0 else ["ammm", "ammm", "aamm", ".aaa"]), [11, 0, 0], [x + 2, 12.4, 2], False)
    for k, h in enumerate((5, 4, 3)): a.box(LL, [4.6, 11.6 - h, -2 + k * 1.1], [1, h, 1], {f: ["o"] + ["a"] * (h - 1) for f in ("front", "back", "left", "right")}, 0, **J)
    a.box(LL, [4.7, 9.6, -2.2], [1, 1, 3], "r", .15, **J)
    thigh(a, [FULL("x")] * 4, .35); boot(a, [FULL("a"), FULL("t"), FULL("t"), R4("tttt", "taat", "tttt", "tttt"), FULL("t"), FULL("x")], .55, "t")
    return a

def necromancer(s):
    """Gravebloom: a stag skull worn over a hood, bone plates over black cloth, pale grave flowers on one shoulder and the brow"""
    under(s); a = Armour({**s.mats, "m": ramp("#2b2a33", 1.4), "w": ramp("#d9d2bc", 1.2), "x": ramp("#141218"), "o": ramp("#4a4456", 1.2), "p": ramp("#b9a6e6", 1.1), "l": ramp("#41604a", 1.2), "g": glow("#1a5a5a", "#2fb0a0", "#7af0d8", "#d0fff4", "#ffffff")}, 128)
    helm(a, [E8("m"), E8("m")] + [front8("m......m", "m")] * 6, .85)
    a.box(H, [-4, 29, -6], [8, 4, 3], {"front": ["wwwwwwww", "wwwwwwww", "xxxwwxxx", "xgxwwxgx"], "back": ["w" * 8] * 4, "left": ["www", "www", "xww", "xww"], "right": ["www", "www", "wwx", "wwx"], "top": ["w" * 8] * 3, "bottom": ["w" * 8] * 3}, .1, **J)
    a.box(H, [-1.5, 27.4, -7.4], [3, 3, 3], {"front": ["www", "wxw", "xwx"], "back": ["www"] * 3, "left": ["www"] * 3, "right": ["www"] * 3, "top": ["www"] * 3, "bottom": ["xxx"] * 3}, 0, [12, 0, 0], [0, 29, -6], **J)
    for x, y, w, h in ((2.6, 32.9, 1, 2), (3.6, 33.9, 2, 1), (5.6, 33.9, 1, 4), (6.6, 35.9, 2, 1), (7.6, 36.9, 1, 2), (4.6, 34.9, 1, 2)): both(a, H, x, y, -4.4, w, h, 1, "w")
    flower(a, H, 3.4, 32, -5.6)
    chest(a, ["mmmm|mmmmmmmm|mmmm|mmmmmmmm"] * 2 + ["mmmm|mmxggxmm|mmmm|mmmmmmmm", "mmmm|mmxggxmm|mmmm|mmmmmmmm"] + ["mmmm|mmmxxmmm|mmmm|mmmmmmmm"] * 3 + [BODY("o")] * 2, .55); belt(a, "x", "w")
    for y, w in ((21.4, 4), (19.4, 4), (17.4, 3), (15.6, 2)): both(a, B, 1, y, -3.4, w, 1, 1, "w", 0, (0, 0, 9), (0, y, -3))
    for y in (21, 18.8, 16.6, 14.4): a.box(B, [-1, y, 2.4], [2, 1, 1], "w", .1, **J)
    a.box(RA, [-8.6, 21, -2.5], [5, 3, 5], {f: ["wwwww", "wxwxw", "w.w.w"] for f in ("front", "back", "left", "right")} | {"top": solid(5, 5, "w")}, 0, [0, 0, 3], [-5, 22, 0]); upper(a, [FULL("m")] * 8, .35)
    a.box(LA, [4.6, 23.8, -2], [3, 1, 4], "l", .1, [0, 0, -3], [5, 22, 0], **J); flower(a, LA, 6, 24.2, -3); flower(a, LA, 7.6, 22.4, 2.2); a.box(LA, [5, 24.8, 0], [1, 1, 1], "p", .1, **J)
    a.box(RA, [-8.6, 12.8, -2.6], [5, 5, 5], {f: rag(5, 5, "m", 2, 4 + k) for k, f in enumerate(("front", "back", "left", "right"))}, 0); a.box(RA, [-8.9, 14, -1], [1, 5, 2], {"right": ["ww", "wx", "ww", "xw", "ww"], "left": ["ww"] * 5, "front": ["w"] * 5, "back": ["w"] * 5}, 0)
    thigh(a, [FULL("o"), FULL("m"), FULL("m"), FULL("m")], .4); boot(a, [R4("mmmm", "mwwm", "mmmm", "mmmm"), R4("mmmm", "wxxw", "mmmm", "mmmm"), R4("mmmm", "mwwm", "mmmm", "mmmm"), R4("mmmm", "mwwm", "mmmm", "mmmm"), FULL("m"), FULL("x")], .6, {"front": ["wmmw", "wxxw"], "top": ["wmmw"], "left": ["w", "w"], "right": ["w", "w"], "bottom": ["xxxx"]}); skirt(a, "m", "m", 9, 12.4, 9, n=3)
    sheetbox(a, B, [-5, 4, 2.9], [10, 19, 1], ["".join("o" if (x + y) % 7 == 0 and c == "m" else c for x, c in enumerate(r)) for y, r in enumerate(rag(10, 19, "m", 5, 6))], [8, 0, 0], [0, 23, 3], False)
    return a

def warlock(s):
    """Hexbound: black iron under chains and lit seals, a faceless helm with one upright slit, three shards over it, one hand grown into a claw"""
    under(s); a = Armour({**s.mats, "i": ramp("#33303c", 1.5), "x": ramp("#15121a"), "a": ramp("#8d8798", 1.2), "m": ramp("#5a1a3c", 1.2), "g": glow("#6a0a4a", "#c01a8a", "#ff4ac0", "#ffb0e6", "#ffffff")}, 128)
    helm(a, [E8("i"), front8("iiigiiii", "i"), front8("iiiggiii", "i"), front8("aiiggiia", "i"), front8("iiiggiii", "i"), front8("iiiggiii", "i"), front8("aiiigiia", "i"), front8("iiiiiiii", "i")], .95)
    a.box(H, [-5.2, 24.4, -5.4], [2, 8, 1], {"front": ["i.", "ii", "ii", "ia", "ia", "ii", "ii", "i."], "back": ["ii"] * 8, "left": ["i"] * 8, "right": ["i"] * 8}, 0, **J); a.box(H, [3.2, 24.4, -5.4], [2, 8, 1], {"front": [".i", "ii", "ii", "ai", "ai", "ii", "ii", ".i"], "back": ["ii"] * 8, "left": ["i"] * 8, "right": ["i"] * 8}, 0, **J)
    for x, h, r in ((-.5, 4, 0), (-4, 3, 20), (3, 3, -20)): a.box(H, [x, 34.4, -1], [1, h, 2], {f: ["x" * w, "g" * w] + ["x" * w] * (h - 2) for f, w in (("front", 1), ("back", 1), ("left", 2), ("right", 2))}, 0, [0, 0, r], [x + .5, 34.4, 0], **J)      # they hang above it
    chest(a, ["iiii|iiiiiiii|iiii|iiiiiiii", "iiii|iixiixii|iiii|iixggxii", "iiii|iixggxii|iiii|ixgiigxi", "iiii|ixgiigxi|iiii|igxggxgi", "iiii|igxggxgi|iiii|igxggxgi", "iiii|ixgiigxi|iiii|ixgiigxi", "iiii|iixggxii|iiii|iixggxii", "iiii|iiixxiii|iiii|iiiiiiii", "mmmm|mmmmmmmm|mmmm|mmmmmmmm"], .75); belt(a, "x", "g")
    for r in (40, -40):                                                                        # crossed chains: links stand and lie by turns
        for k in range(6): a.box(B, [-.5 if k % 2 else -1, 13.4 + k * 1.8, -3.9], [1 if k % 2 else 2, 2, 1], "a", -.15, [0, 0, r], [0, 18.6, -3], **J)
    a.box(B, [-5, 22, 2.4], [10, 6, 1], {"back": ["i...ii...i", "ii.iiii.ii"] + ["i" * 10] * 4, "front": ["m...mm...m", "mm.mmmm.mm"] + ["m" * 10] * 4, "left": ["i"] * 6, "right": ["i"] * 6}, 0, [-13, 0, 0], [0, 22, 3], **J)
    a.box(RA, [-8.7, 21, -2.5], [5, 3, 5], {f: ["iiiii", "iagai", "xxxxx"] for f in ("front", "back", "left", "right")} | {"top": solid(5, 5, "i")}, 0, [0, 0, 3], [-5, 22, 0], **J); upper(a, [FULL("m")] * 7, .35, RA, **J); glove(a, [FULL("a"), FULL("i"), R4("iggi", "iggi", "iggi", "iggi"), FULL("i"), FULL("a")], .55, 12.4, RA, **J)
    upper(a, [FULL("x"), FULL("x"), R4("xgxx", "xxgx", "xxxx", "gxxx"), FULL("x"), R4("xxgx", "xgxx", "gxxx", "xxxx"), FULL("x"), R4("xgxx", "xxxx", "xxgx", "xgxx")], .4, LA, **J); glove(a, [R4("xgxx", "xxgx", "xgxx", "xxgx"), FULL("x"), R4("xxgx", "xgxx", "xxgx", "xgxx"), FULL("x"), FULL("x")], .7, 12.4, LA, **J)
    for y, z, r in ((22, -3.2, -30), (18.6, -3.2, -30)): a.box(LA, [8.2, y, -.5], [1, 3, 1], "x", 0, [0, 0, r], [8.4, y, 0], **J)
    for z in (-2, -.5, 1): a.box(LA, [7.4, 9.4, z], [1, 3, 1], {f: ["x", "a", "a"] for f in ("front", "back", "left", "right")}, 0, [0, 0, 8], [8, 12, z], **J)
    thigh(a, [FULL("m"), FULL("i"), R4("iiii", "igxi", "iiii", "iiii"), FULL("i")], .5); boot(a, [FULL("a"), R4("iiii", "ixxi", "iiii", "iiii"), R4("iiii", "iggi", "iiii", "iiii"), FULL("i"), FULL("a"), FULL("x")], .65, "i"); skirt(a, "m", "x", 7, 12.4, 10, n=2)
    sheetbox(a, B, [-5, 3.6, 2.9], [10, 18, 1], [r if k < 14 else r.replace("m", "x") for k, r in enumerate(rag(10, 18, "m", 5, 11))], [9, 0, 0], [0, 22, 3], False)
    return a

def artificer(s):
    """Cogwright: a riveted brass helm with one round window, a lit pressure core, a cog on the shoulder, a piston arm, a wind-up key in the back"""
    under(s); a = Armour({**s.mats, "i": ramp("#c08a3c", 1.3), "o": ramp("#6a4a34", 1.2), "a": ramp("#aeb4c2", 1.2), "m": ramp("#3d5a66", 1.2), "x": ramp("#1c1a1a"), "g": glow("#8a3a08", "#e8701a", "#ffb04a", "#ffe6a0", "#ffffff"), "v": glow("#0f4a5a", "#1f8aa0", "#58d0e0", "#c0f8ff", "#ffffff")}, 128)
    helm(a, [front8("iiiiiiii", "i"), front8("aiiiiiia", "i"), front8("iiiiiiii", "i"), front8("iiiiiiii", "i"), front8("iiiiiiii", "i"), front8("ixixixxi", "i"), front8("ixixixxi", "i"), E8("a")], .95)
    a.box(H, [-3, 26.4, -6.4], [6, 6, 2], {"front": [".aaaa.", "avvvva", "avvvva", "avvvva", "avvvva", ".aaaa."], "back": ["aaaaaa"] * 6, "left": [".a"] + ["aa"] * 4 + [".a"], "right": ["a."] + ["aa"] * 4 + ["a."], "top": [".aaaa."] * 2, "bottom": [".aaaa."] * 2}, 0, **J)
    a.box(H, [-.5, 27.4, -6.7], [1, 4, 1], "a", -.15, **J); a.box(H, [-2, 27.4 + 1.5, -6.7], [4, 1, 1], "a", -.15, **J)
    a.box(H, [-1.5, 32.8, -1.5], [3, 2, 3], ring((3, 3, 3, 3), 2, "i", "a") | {"top": solid(3, 3, "a")}, 0, **J); a.box(H, [-.5, 34.8, -.5], [1, 2, 1], "g", 0, **J)
    both(a, H, 4.8, 27, -1.5, 1, 3, 3, {f: ["aaa", "axa", "aaa"] for f in ("left", "right")} | {"front": ["a"] * 3, "back": ["a"] * 3}); both(a, H, 4.9, 24.4, 1, 1, 3, 1, "o", 0, (18, 0, 0), (5, 27, 1))
    chest(a, ["iaia|iaiiiiai|aiai|iaiiiiai", "iiii|iiaaaaii|iiii|iiiiiiii", "iiii|iaggggai|iiii|iiaaaaii", "iiii|iaggggai|iiii|iiaxxaii", "iiii|iaggggai|iiii|iiaxxaii", "iiii|iiaaaaii|iiii|iiaaaaii", "iiii|iiiiiiii|iiii|iiiiiiii", "iaia|iaiiiiai|aiai|iaiiiiai", "oooo|oooooooo|oooo|oooooooo"], .85); belt(a, "o", "a")
    a.box(B, [-2, 18, -3.8], [4, 4, 1], {"front": [".aa.", "agga", "agga", ".aa."], "back": ["aaaa"] * 4, "left": ["a"] * 4, "right": ["a"] * 4, "top": [".aa."], "bottom": [".aa."]}, 0, **J)
    both(a, B, 2.6, 14.6, -3.5, 1, 5, 1, "o"); both(a, B, 2.6, 14.6, -3.5, 2, 1, 1, "o", .02)
    a.box(B, [-.5, 18.6, 2.6], [1, 1, 4], "a", 0, **J)                                         # the key: a stem and two rings
    for x in (.5, -4.5): a.box(B, [x, 17, 6], [4, 4, 1], {f: ["aaaa", "a..a", "a..a", "aaaa"] for f in ("front", "back")} | {"left": ["a"] * 4, "right": ["a"] * 4, "top": ["aaaa"], "bottom": ["aaaa"]}, 0, **J)
    a.box(B, [-1.5, 17.6, 2.8], [3, 3, 1], "i", 0, **J)
    a.box(RA, [-8.7, 20.6, -2.5], [5, 4, 5], ring((5, 5, 5, 5), 4, "i", "a") | {"top": solid(5, 5, "i")}, 0, [0, 0, 3], [-5, 22, 0]); upper(a, [FULL("m")] * 8, .35)
    a.box(LA, [8.4, 20.9, -1.5], [1, 3, 3], {f: ["aaa", "axa", "aaa"] for f in ("left", "right")} | {"front": ["a"] * 3, "back": ["a"] * 3}, 0, [0, 0, -3], [5, 22, 0], **J)
    for y, z in ((23.9, -.5), (19.9, -.5), (21.9, 1.5), (21.9, -2.5)): a.box(LA, [8.4, y, z], [1, 1, 1], "a", 0, [0, 0, -3], [5, 22, 0], **J)
    glove(a, [FULL("a"), FULL("i"), R4("iaia", "iaia", "iaia", "iaia"), FULL("i"), FULL("a"), FULL("o")], .65, 11.8); a.box(RA, [-9.4, 13.4, -.5], [1, 6, 1], {f: ["a", "a", "a", "i", "i", "i"] for f in ("front", "back", "left", "right")}, 0, mirror=False); a.box(RA, [-9.6, 15, -1], [1, 1, 2], "g", 0, **J)
    thigh(a, [FULL("m"), FULL("m"), R4("iiii", "iaai", "iiii", "iiii"), FULL("i")], .5); boot(a, [FULL("a"), R4("iiii", "iaai", "iiii", "iiii"), FULL("i"), FULL("o"), FULL("i"), FULL("a")], .7, "a"); skirt(a, "o", "a", 5, 12.4, 11)
    a.box(RL, [-5.8, 6.6, -1.5], [1, 4, 3], {f: ["ooo", "oao", "ooo", "ooo"] for f in ("left", "right")} | {"front": ["o"] * 4, "back": ["o"] * 4, "top": ["o"] * 3}, 0, **J)
    return a

SETS2 = [("Sunvow", cleric, "folgen", "#e8d8a8", "#c89020"), ("Stillpeak", monk, "hinata", "#2a2422", "#3a8a5a"), ("Larksong", bard, "asta", "#b85a2c", "#2a9a94"), ("Gravebloom", necromancer, "shizu", "#d8d4e0", "#2fa090"), ("Hexbound", warlock, "hinata", "#2b2a35", "#c01a8a"), ("Cogwright", artificer, "asta", "#8a5a34", "#1f9ab0")]
if __name__ == "__main__": sheet([(n, f, U, h, hair, iris) for n, f, h, hair, iris in SETS2], os.path.join(D, "sheet_armours3.png"))
