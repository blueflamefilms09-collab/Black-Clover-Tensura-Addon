"""Twelve wearable class armours (helmet, chest, leggings, boots), own designs apart from the avatar outfits. Every part is a cube on a bone, so a player, an avatar and an armour stand wear the same thing.
Leg cubes that end at y 6 or lower are the boots. For the owner's yes, not in the mod yet."""
import os, sys
D = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, D)
from make_classes2 import *
def under(s):
    torso(s, [BODY("c")] * 9 + [BODY("n")] * 3, ["....|........|....|........"] * 12); arms(s, [FULL("c")] * 11 + [FULL("s")], [NL] * 12); legs(s, [FULL("n")] * 12, [NL] * 12)
def wrap(a, bone, o, sz, rows, inf, top=None, **k):
    """a cube round a limb; rows are right|front|left|back, like the skin strips"""
    q = [r.split("|") for r in rows]; f = {n: [r[i] for r in q] for i, n in enumerate(("right", "front", "left", "back"))}
    w, h, d = sz; a.box(bone, o, sz, f | {"top": solid(w, d, top or q[0][1][0]), "bottom": solid(w, d, q[-1][1][0])}, inf, **k)
def chest(a, rows, inf=.75): wrap(a, B, [-4, 24 - len(rows), -2], [8, len(rows), 4], rows, inf, **J)
def belt(a, m="b", c="a", y=12): wrap(a, B, [-4, y, -2], [8, 2, 4], [f"{m*4}|{m*3}{c*2}{m*3}|{m*4}|{m*8}", f"{m*4}|{m*3}{c*2}{m*3}|{m*4}|{m*8}"], .9, **J)
def upper(a, rows, inf=.6, bone=RA, **k): wrap(a, bone, [-8 if bone == RA else 4, 24 - len(rows), -2], [4, len(rows), 4], rows, inf, **k)
def glove(a, rows, inf=.6, y=13, bone=RA, **k): wrap(a, bone, [-8 if bone == RA else 4, y, -2], [4, len(rows), 4], rows, inf, **k)
def thigh(a, rows, inf=.5): wrap(a, RL, [-4, 12 - len(rows), -2], [4, len(rows), 4], rows, inf)
def boot(a, rows, inf=.7, toe=None):
    wrap(a, RL, [-4, 0, -2], [4, len(rows), 4], rows, inf)
    if toe: a.box(RL, [-3.9, -.5, -3.7], [4, 2, 1], toe)
def pad(a, m, t, o=(-8.7, 20.8, -2.5), sz=(5, 4, 5), r=3, **k): a.box(RA, list(o), list(sz), ring((sz[0], sz[0], sz[2], sz[2]), sz[1], m, t) | {"top": solid(sz[0], sz[2], m)}, 0, [0, 0, r], [-5, 22, 0], **k)
def helm(a, rows, inf=1.0, top=None): wrap(a, H, [-4, 32 - len(rows), -4], [8, len(rows), 8], rows, inf, top, **J)
E8 = lambda m: "|".join([m * 8] * 4)
def front8(f, m): return "|".join((m * 8, f, m * 8, m * 8))
def both(a, bone, x, y, z, w, h, d, art, inf=0, rot=(0, 0, 0), piv=None):
    """the same cube left and right of the middle"""
    for s in (1, -1): a.box(bone, [x if s > 0 else -x - w, y, z], [w, h, d], art, inf, [rot[0], rot[1] * s, rot[2] * s] if piv else None, None if piv is None else [piv[0] * s, piv[1], piv[2]], **J)

def paladin(s):
    """Dawnward plate: closed great helm with a cross slit, sunburst behind the head, blue surcoat"""
    under(s); a = Armour({**s.mats, "i": ramp("#c9d2e4", 1.2), "a": ramp("#e0b040", 1.1), "m": ramp("#2c4f8f"), "x": ramp("#14161f"), "g": glow("#8a5a12", "#d9a93c", "#ffe58a", "#fff6c8", "#ffffff")}, 128)
    helm(a, [E8("i"), front8("iiiaaiii", "i"), front8("iiiaaiii", "i"), front8("axxaaxxa", "i"), front8("aaaaaaaa", "i"), front8("iiiaaiii", "i"), front8("ixiaaixi", "i"), front8("iiiaaiii", "i"), E8("a")]); a.box(H, [-.5, 33, -5], [1, 2, 10], "a", 0, **J)
    a.box(H, [-2, 26.5, 5.2], [4, 4, 1], "g", 0, **J)
    for k in range(8): a.box(H, [-.5, 31, 5.4], [1, 5 if k % 2 else 4, 1], "a", 0, [0, 0, k * 45 + 22.5], [0, 28.5, 6], **J)
    chest(a, ["iiii|iiiiiiii|iiii|iiiiiiii", "iiii|iimmmmii|iiii|iimmmmii", "iiii|immaammi|iiii|immaammi", "iiii|immaammi|iiii|immaammi", "iiii|maaaaaam|iiii|maaaaaam", "iiii|immaammi|iiii|immaammi", "iiii|immaammi|iiii|immaammi", "aiia|iimaamii|aiia|iimaamii", "iiii|iimmmmii|iiii|iimmmmii", "iiii|iimmmmii|iiii|iimmmmii"]); belt(a, "b", "a")
    pad(a, "i", "a"); a.box(RA, [-9.4, 22.6, -2], [1, 3, 4], {f: ["a" * 4, "iiii", "iiii"] for f in ("left", "right")} | {"front": ["a", "i", "i"], "back": ["a", "i", "i"]}, 0, [0, 0, -8], [-9, 22, 0]); upper(a, [FULL("i")] * 5 + [FULL("a")], .4); glove(a, [FULL("a"), FULL("i"), R4("iaai", "iaai", "iaai", "iaai"), FULL("i"), FULL("a")], .7, 12.4)
    thigh(a, [FULL("i"), R4("iiii", "iaai", "iiii", "iiii"), FULL("i"), FULL("a")], .5); boot(a, [R4("iaai", "iaai", "iaai", "iaai"), FULL("i"), FULL("i"), FULL("a"), FULL("i"), FULL("i")], .7, "a")
    a.box(B, [-3, 4.6, -3.4], [6, 8, 1], {f: ["mmmmmm"] * 2 + ["mmaamm", "maaaam", "mmaamm", "mmmmmm", "mmmmmm", "aaaaaa"] for f in ("front", "back")} | {"left": ["m"] * 8, "right": ["m"] * 8}, 0, [-5, 0, 0], [0, 12.6, -3], **J); sheetbox(a, B, [-4, 3.6, 2.7], [8, 9, 1], hem(8, 9, "m", "a"), [7, 0, 0], [0, 12.6, 3], False)
    return a

def assassin(s):
    """Nightfang: scales, a cowl with a metal lower mask, long fangs on both forearms"""
    under(s); a = Armour({**s.mats, "m": ramp("#3a3348"), "i": ramp("#5b6078", 1.3), "a": ramp("#7a3fb0", 1.2), "x": ramp("#17141f"), "t": ramp("#c8cede", 1.2)}, 128)
    sc = lambda k: ["mimi|mimimimi|mimi|mimimimi", "xmxm|xmxmxmxm|xmxm|xmxmxmxm"][k % 2]
    open_ = lambda n: ["|".join(("m" * 8, "mm....mm", "m" * 8, "m" * 8))] * n
    helm(a, [E8("m"), front8("mmmmmmmm", "m"), front8("m......m", "m")] + open_(0) + [front8("x......x", "m")] * 2 + [front8("iiiaaiii", "m"), front8("itititit", "m"), front8("iiiiiiii", "m")], .9); a.box(H, [-.5, 32.6, -5.6], [1, 1, 9], "a", 0, [-6, 0, 0], [0, 32, 0], **J); both(a, H, 3.2, 31.2, -4.4, 1, 4, 3, "m", 0, (-24, 0, -10), (3.6, 31.6, -3)); sheetbox(a, H, [-3, 21, 4.6], [6, 9, 1], rag(6, 9, "a", 3, 4), [10, 0, 0], [0, 30, 5], False)
    chest(a, ["mmmm|mmaaaamm|mmmm|mmmmmmmm"] + [sc(k) for k in range(7)] + ["xxxx|xxxxxxxx|xxxx|xxxxxxxx"]); belt(a, "x", "a"); a.box(B, [-.7, 12.6, -3.5], [1, 12, 1], "a", 0, [0, 0, 38], [0, 18.4, -3], **J)
    a.box(RA, [-8.8, 20.6, -2.5], [5, 4, 5], {f: ["iiiii", "mimim", "ximix", ".x.x."] for f in ("front", "back", "left", "right")} | {"top": solid(5, 5, "i")}, 0, [0, 0, 4], [-5, 22, 0]); upper(a, [FULL("m")] * 3 + [R4("mimi", "mimi", "mimi", "mimi"), R4("xmxm", "xmxm", "xmxm", "xmxm")], .35); glove(a, [FULL("a"), FULL("i"), FULL("x"), FULL("i"), FULL("a")], .6, 12.6)
    a.box(RA, [-9.4, 13.6, 1], [1, 7, 2], {f: [".t", "tt", "tt", "ti", "ii", "ii", "aa"] for f in ("right",)} | {"left": ["t.", "tt", "tt", "it", "ii", "ii", "aa"], "front": ["t"] * 7, "back": [".", "t", "t", "i", "i", "i", "a"]}, 0, [-22, 0, 0], [-9, 14, 2])
    thigh(a, [FULL("x"), R4("mimi", "mimi", "mimi", "mimi"), R4("xmxm", "xmxm", "xmxm", "xmxm"), FULL("a"), FULL("m")], .4); boot(a, [FULL("a"), FULL("x"), R4("xxxx", "xiix", "xxxx", "xxxx"), R4("xxxx", "xiix", "xxxx", "xxxx"), FULL("x"), FULL("m")], .55)
    for x, b in ((-4.4, RL), (.4, LL)): sheetbox(a, b, [x, 4, 2.4], [4, 8, 1], rag(4, 8, "m", 3, 5 if x < 0 else 8), [12, 0, 0], [x + 2, 12, 2], False)
    return a

def berserker(s):
    """Bloodtusk: a tusked iron jaw helm, a rib cage worn over red iron, chains"""
    under(s); a = Armour({**s.mats, "m": ramp("#7e2a24", 1.2), "i": ramp("#4c4a52", 1.4), "t": ramp("#e4dcc4", 1.2), "x": ramp("#1c1718"), "g": glow("#7a1208", "#d8381a", "#ff7a2a", "#ffc85a", "#fff4c0")}, 128)
    helm(a, [E8("i"), front8("immiimmi", "i"), front8("iimmmmii", "i"), front8("xggxxggx", "i"), front8("iiixxiii", "i"), front8("i......i", "i"), front8("ii....ii", "i"), front8("iiiiiiii", "i")]); a.box(H, [-5.5, 23.4, -5.8], [11, 3, 3], ring((11, 11, 3, 3), 3, "i", "m") | {"top": solid(11, 3, "i")}, 0, **J)
    both(a, H, 3.2, 25.4, -6.2, 2, 3, 2, "t", 0, (0, 0, -10), (4, 25.6, -5)); both(a, H, 4.1, 28, -6, 1, 3, 1, "t", 0, (0, 0, 8), (4.5, 28, -5.5))
    for z, h in ((-4, 3), (-1.4, 4), (1.2, 4), (3.6, 3)): a.box(H, [-.5, 32.8, z], [1, h, 2], "m", 0, [-14, 0, 0], [0, 33, z], **J)
    chest(a, ["mmmm|mmmmmmmm|mmmm|mmmmmmmm"] * 8 + [BODY("x")] * 2, .6); belt(a, "b", "t")
    a.box(B, [-.5, 15.4, -3.5], [1, 8, 1], "t", 0, **J)
    for y, w in ((21.6, 4), (19.6, 4), (17.6, 3)): both(a, B, .5, y, -3.4, w, 1, 1, "t", 0, (0, 0, 7), (0, y, -3)); both(a, B, w, y + .4, -2.4, 1, 1, 4, "t", 0, (0, 0, 7), (0, y, -3))
    a.box(B, [-.5, 14, 2.5], [1, 9, 1], "t", 0, **J)
    pad(a, "i", "m", o=(-9, 20.6, -2.7), sz=(5, 4, 5), r=4)
    for z in (-2, 1): a.box(RA, [-9.6, 23.6, z], [1, 3, 1], "t", 0, [0, 0, 34], [-9, 23.6, z])
    glove(a, [R4("iiii", "iiii", "iiii", "iiii"), R4("xixi", "xixi", "xixi", "xixi"), FULL("i"), FULL("m"), FULL("i")], .75, 12.4); a.box(RA, [-9.4, 14, -.5], [1, 1, 1], "t", 0)
    thigh(a, [FULL("x"), FULL("m"), R4("mmmm", "mttm", "mmmm", "mmmm"), FULL("i")], .5); boot(a, [FULL("m"), FULL("i"), R4("iiii", "itti", "iiii", "iiii"), FULL("i"), FULL("x"), FULL("x")], .75, "t"); skirt(a, "m", "x", 6, 12.4, 12, n=3)
    both(a, B, 4.7, 7.4, -1, 1, 5, 1, {f: ["i", "x", "i", "x", "i"] for f in ("front", "back", "left", "right")})
    return a

def mage(s):
    """Tidewarden robes: a crystal crown, a cloth mantle, a teal coat with plates; an open book floats at the hip"""
    under(s); a = Armour({**s.mats, "m": ramp("#1f6a72"), "o": ramp("#e6e2d4"), "a": ramp("#d8a84a", 1.1), "i": ramp("#8fb4c0", 1.2), "g": glow("#0f5a7a", "#2aa0c8", "#6ae0f0", "#c0fbff", "#ffffff")}, 128)
    wrap(a, H, [-4, 29.6, -4], [8, 2, 8], [E8("a"), front8("aaaggaaa", "a")], .75, **J)
    y = 31.6; a.box(H, [-1, y, -5.2], [2, 5, 1], "g", 0, [6, 0, 0], [0, y, -5], **J); both(a, H, 2, y, -5.2, 1, 3, 1, "g", 0, (6, 0, -8), (2.5, y, -5)); both(a, H, 4.3, y, -2, 1, 2, 2, "g", 0, (0, 0, -10), (4.6, y, -1))
    chest(a, ["mmmm|mmoooomm|mmmm|mmmmmmmm", "mmmm|mmoggomm|mmmm|mmmmmmmm", "mmmm|mmoggomm|mmmm|mmmggmmm", "mmmm|amooooma|mmmm|mmggggmm", "mmmm|mamooamm|mmmm|mmgmmgmm", "mmmm|mmaooamm|mmmm|mmggggmm", "mmmm|mmaooamm|mmmm|mmmggmmm", "mmmm|mmaooamm|mmmm|mmmmmmmm", "mmmm|mmaooamm|mmmm|mmmmmmmm", "mmmm|mmaooamm|mmmm|mmmmmmmm"], .6); belt(a, "o", "a")
    a.box(B, [-5.5, 21.4, -3.3], [11, 3, 7], ring((11, 11, 7, 7), 3, "o", "a") | {"top": solid(11, 7, "o")}, 0, **J); a.box(RA, [-8.8, 19.4, -2.6], [5, 5, 5], ring((5, 5, 5, 5), 5, "o", "a") | {"top": solid(5, 5, "o")}, 0, [0, 0, 4], [-5, 22, 0])
    upper(a, [FULL("m")] * 8, .35); a.box(RA, [-8.6, 13.4, -2.6], [5, 5, 6], ring((5, 5, 6, 6), 5, "m", "a"), 0)
    thigh(a, [FULL("m")] * 4, .4); boot(a, [FULL("a"), R4("iiii", "igii", "iiii", "iiii"), FULL("i"), FULL("i"), FULL("o")], .55); skirt(a, "m", "a", 9, 12.4, 8)
    P = [8.6, 13.5, -1]
    for sx in (1, -1): a.box(B, [8.6 if sx > 0 else 5.6, 12, -1.5], [3, 4, 1], {"front": ["aaa", "aga", "aga", "aaa"], "back": ["ooo", "oio", "oio", "ooo"], "left": ["o"] * 4, "right": ["o"] * 4, "top": ["ooo"], "bottom": ["ooo"]}, 0, [20, 24 * sx, 0], P, **J)
    return a

def samurai(s):
    """Oni guard: a horned demon mask under a round helmet, one-piece breastplate, sun crest, teal laces"""
    under(s); a = Armour({**s.mats, "m": ramp("#1f6a5e", 1.1), "i": ramp("#26262e", 1.5), "a": ramp("#c8a05a", 1.1), "r": ramp("#b03028", 1.2), "t": ramp("#eee4c8"), "x": ramp("#120f12")}, 128); a.mats["g"] = glow("#7a4a08", "#d99a1c", "#ffd84a", "#fff3a8", "#ffffff")
    helm(a, [E8("i"), front8("iaiaaiai", "i"), E8("a"), front8("rrrrrrrr", "i"), front8("rggrrggr", "i"), front8("rrrxxrrr", "i"), front8("rtxxxxtr", "i"), front8("rrtrrtrr", "i")]); a.box(H, [-3, 33, -3], [6, 1, 6], "i", 0, **J); both(a, H, 2.6, 30.6, -6, 2, 2, 2, "t", 0, (0, 0, -40), (3.6, 30.8, -5)); both(a, H, 4.6, 31.6, -5.5, 1, 4, 1, "t", 0, (0, 0, -12), (5, 31.6, -5))
    a.box(H, [-2, 31.2, -5.8], [4, 3, 1], {"front": [".aa.", "aaaa", ".aa."], "back": [".aa.", "aaaa", ".aa."]}, 0, **J)
    for k, (w, y) in enumerate(((12, 26.6), (13, 24.4))): wrap(a, H, [-w / 2, y, -1.5], [w, 2, 8], ["|".join((m * 8, "." * w, m * 8, m * w)) for m in ("i", "m")], 0, **J)
    chest(a, ["iiii|iiiiiiii|iiii|iiiiiiii", "iiii|iiiaaiii|iiii|iiiiiiii", "iiii|iiarraii|iiii|iimmmmii", "iiii|iarrrrai|iiii|iimiimii", "iiii|iarrrrai|iiii|iimiimii", "iiii|iiarraii|iiii|iimmmmii", "iiii|iiiaaiii|iiii|iiiiiiii", "iiii|iiiiiiii|iiii|iiiiiiii", "mmmm|mmmmmmmm|mmmm|mmmmmmmm"], .85); wrap(a, B, [-4, 12, -2], [8, 3, 4], ["mmmm|mmmmmmmm|mmmm|mmmmmmmm", "tttt|tttttttt|tttt|tttttttt", "mmmm|mmmmmmmm|mmmm|mmmmmmmm"], .7, **J)
    a.box(B, [-3, 11, 2.8], [6, 5, 2], {"back": ["tt..tt", "tttttt", "..tt..", ".t..t.", "tt..tt"]}, 0, **J)
    for k in range(3): a.box(RA, [-8.9 + k * .3, 21.6 - k * 2.2, -2.7 + k * .1], [5, 2, 5], {f: ["iiiii", "mmmmm"] for f in ("front", "back", "left", "right")} | {"top": solid(5, 5, "i")}, 0, [0, 0, 4 - k], [-5, 22, 0])
    glove(a, [FULL("m"), FULL("i"), R4("iiii", "iaai", "iiii", "iiii"), FULL("i"), FULL("m")], .55, 12.6)
    thigh(a, [FULL("m")] * 5 + [FULL("t")], .5); boot(a, [FULL("m"), R4("iaia", "iaia", "iaia", "iaia"), R4("iaia", "iaia", "iaia", "iaia"), R4("iaia", "iaia", "iaia", "iaia"), FULL("i"), FULL("t")], .6)
    plate = ["iiii", "mmmm", "iiii", "mmmm", "iiii", "aaaa"]; a.box(RL, [-4.3, 5.8, -3.2], [4, 6, 1], {"front": plate, "back": plate, "left": [r[0] for r in plate], "right": [r[0] for r in plate]}, 0, [-9, 0, 0], [-2, 12, -2]); a.box(RL, [-5.2, 5.8, -2], [1, 6, 4], {"left": plate, "right": plate, "front": [r[0] for r in plate], "back": [r[0] for r in plate]}, 0, [0, 0, 12], [-4, 12, 0])
    return a

def druid(s):
    """Heartwood: bark plates, a carved wooden mask with leaves, mushrooms on one shoulder, amber heart"""
    under(s); a = Armour({**s.mats, "o": ramp("#6b4a2e", 1.4), "w": ramp("#a87c4c", 1.2), "l": ramp("#4f8a35", 1.4), "x": ramp("#20160e"), "r": ramp("#c0392b", 1.1), "t": ramp("#efe6d2"), "g": glow("#8a4a08", "#d98a1c", "#ffc24a", "#ffeaa0", "#ffffff")}, 128)
    bark = ["owoo", "ooxo", "woow", "oxoo", "oowo", "ooox"]; bk = lambda n, w: "".join(bark[n % 6][(x + n) % 4] for x in range(w))
    helm(a, [E8("o"), front8("oowwwwoo", "o"), front8("owwwwwwo", "o"), front8("wxxwwxxw", "o"), front8("wxxwwxxw", "o"), front8("wwwoowww", "o"), front8("owwwwwwo", "o"), front8("oowxxwoo", "o")], .95); a.box(H, [-4.5, 32.6, -4.5], [9, 1, 9], {f: rag(9, 1, "l", 0) for f in ("front", "back", "left", "right")} | {"top": ["lllllllll"] * 9}, .4, **J)
    both(a, H, 3.4, 33, -1, 1, 4, 1, "o", 0, (0, 0, -26), (4, 33, -.5)); both(a, H, 5, 35.6, -1.5, 3, 2, 2, "l", 0, (0, 0, -20), (4, 33, -.5)); both(a, H, 5, 29, -3, 1, 2, 3, "l", 0, (0, 20, -20), (5, 30, -2)); a.box(H, [-1, 33.6, -2], [2, 3, 1], "l", 0, [0, 0, 12], [0, 33, -2], **J)
    chest(a, ["|".join((bk(k, 4), bk(k + 1, 8), bk(k + 2, 4), bk(k + 3, 8))) for k in range(9)], .75); belt(a, "l", "w"); a.box(B, [-1.5, 17.6, -3.6], [3, 3, 1], {"front": ["ogo", "ggg", "ogo"]}, 0, **J)
    for x, y, r in ((-3.4, 15.4, 30), (2.2, 14.6, -26), (1.6, 21.6, 40)): a.box(B, [x, y, -3.3], [2, 1, 1], "l", 0, [0, 0, r], [x + 1, y, -3], **J)
    a.box(B, [-4.6, 14, 2.7], [9, 9, 1], {"back": rag(9, 9, "l", 3, 4), "front": rag(9, 9, "l", 3, 4), "top": ["l" * 9]}, 0, [5, 0, 0], [0, 23, 3], **J)
    A5 = {f: [bk(k + n, 5) for k in range(4)] for n, f in enumerate(("front", "back", "left", "right"))} | {"top": solid(5, 5, "l")}
    a.box(RA, [-8.8, 20.6, -2.5], [5, 4, 5], A5, 0, [0, 0, 4], [-5, 22, 0])
    for x, y, z, h in ((-8.4, 24.4, -1.6, 2), (-6.6, 24.6, .4, 1), (-8, 24.2, 1.2, 1)): a.box(RA, [x, y, z], [1, h, 1], "t", 0, **J); a.box(RA, [x - .5, y + h, z - .5], [2, 1, 2], {f: ["rt" if k % 2 else "tr"] for k, f in enumerate(("front", "back", "left", "right"))} | {"top": ["rt", "rr"]}, 0, **J)
    a.box(LA, [6, 24.2, -1.5], [3, 1, 3], "l", 0, [0, 0, -8], [6, 24, 0], **J); glove(a, ["|".join([bk(k, 4)] * 4) for k in range(5)], .6, 12.6); a.box(RA, [-8.8, 16.6, -2.6], [5, 1, 5], "l", 0)
    thigh(a, ["|".join([bk(k + 2, 4)] * 4) for k in range(4)], .5); boot(a, [FULL("l")] + ["|".join([bk(k, 4)] * 4) for k in range(5)], .7, "o"); skirt(a, "l", "l", 5, 12.4, 12, n=3)
    return a

def archer(s):
    """Skyfletch: pale leather and sky blue cloth, a winged cap, feathered shoulder; the drawing arm is bare"""
    under(s); a = Armour({**s.mats, "m": ramp("#4a8fc8", 1.1), "o": ramp("#d8c4a0", 1.2), "a": ramp("#e8e8f0"), "t": ramp("#f4f4fa", 1.0), "b": ramp("#8a6440", 1.2), "g": glow("#0f6a8a", "#2ab0d8", "#7ae4ff", "#d0fbff", "#ffffff")}, 128)
    helm(a, [E8("m"), front8("mmmoommm", "m"), E8("o")], .85); a.box(H, [-1, 28.6, -5.4], [2, 3, 1], "g", 0, **J)
    for k, (h, y) in enumerate(((7, 29), (5, 28), (3, 27.4))): both(a, H, 4.9 + k * .3, y, -1 + k * 1.6, 1, h, 2, "t" if k != 1 else "a", 0, (-34 - k * 14, 0, -8), (5, y, 0))
    chest(a, ["mmmm|oommmmoo|mmmm|mmmmmmmm", "oooo|ooommooo|oooo|oommmmoo", "oooo|oooooooo|oooo|ooommooo", "oooo|oboooobo|oooo|oooooooo", "oooo|oooooooo|oooo|oooooooo", "oooo|oboooobo|oooo|oooooooo", "bbbb|bbbbbbbb|bbbb|bbbbbbbb", "mmmm|mmmmmmmm|mmmm|mmmmmmmm", "mmmm|mmmmmmmm|mmmm|mmmmmmmm"], .6); belt(a, "b", "a"); a.box(B, [-.5, 12.6, -3.2], [1, 12, 1], "b", 0, [0, 0, -38], [0, 18.4, -3], **J)
    for k in range(3): a.box(LA, [3.8 + k * .3, 21.8 - k * 2, -2.6 + k * .1], [5, 3 if k == 0 else 2, 5], {f: r for f, r in (("front", ["ttttt"] * (2 if k == 0 else 1) + ["t.t.t"]), ("back", ["ttttt"] * (2 if k == 0 else 1) + ["t.t.t"]), ("left", ["ttttt"] * (2 if k == 0 else 1) + [".t.t."]), ("right", ["ttttt"] * (2 if k == 0 else 1) + [".t.t."]))} | {"top": solid(5, 5, "t" if k != 1 else "m")}, 0, [0, 0, -4], [5, 22, 0], **J)
    upper(a, [FULL("m")] * 4 + [FULL("a")], .4, LA, **J); glove(a, [FULL("a"), FULL("o"), R4("oooo", "obbo", "oooo", "oooo"), FULL("o"), R4("oooo", "obbo", "oooo", "oooo"), FULL("a")], .6, 12.4, LA, **J); glove(a, [FULL("b"), FULL("o"), FULL("b")], .45, 12.4, RA, **J); upper(a, [FULL("m"), FULL("m"), FULL("a")], .45, RA, **J)
    thigh(a, [FULL("m")] * 3 + [FULL("b")], .4); boot(a, [FULL("t"), FULL("o"), R4("oooo", "obbo", "oooo", "oooo"), FULL("o"), FULL("o"), FULL("b")], .55); a.box(RL, [-5.6, 3.6, .4], [1, 4, 3], {f: ["ttt", "ttt", "tt.", "t.."] for f in ("left", "right")} | {f: ["t", "t", "t", "."] for f in ("front", "back")} | {"top": ["t"] * 3}, 0, [-24, 0, 14], [-5, 4, 1])
    for x, b in ((-4.6, RL), (.6, LL)): sheetbox(a, b, [x, 3, 2.3], [4, 9, 1], ["mmmm"] * 6 + ["tttt", "tttt", "t.t."], [10, 0, 0], [x + 2, 12, 2], False)
    return a

def ranger(s):
    """Wildstalker: an owl hood, scaled hide, feather mantle, belts and pouches"""
    under(s); a = Armour({**s.mats, "m": ramp("#6a5a44", 1.3), "f": ramp("#b8a684", 1.3), "o": ramp("#4e5a36", 1.3), "b": ramp("#4a3222", 1.2), "a": ramp("#c08a3a", 1.1), "x": ramp("#16120e"), "g": glow("#8a5a08", "#e0a01c", "#ffd24a", "#fff0a0", "#ffffff")}, 128)
    fe = lambda k, w: "".join("f" if (x + k * 2) % 4 < 1 + k % 2 else "m" for x in range(w))
    helm(a, ["|".join((fe(0, 8), "mffmmffm", fe(1, 8), fe(2, 8))), "|".join((fe(1, 8), "fggffggf", fe(2, 8), fe(3, 8))), "|".join((fe(2, 8), "fgxffxgf", fe(3, 8), fe(1, 8))), "|".join((fe(3, 8), "mffaaffm", fe(0, 8), fe(2, 8))), "|".join((fe(1, 8), "m......m", fe(1, 8), fe(0, 8))), "|".join((fe(2, 8), "m......m", fe(2, 8), fe(1, 8))), "|".join((fe(3, 8), "m......m", fe(0, 8), fe(2, 8)))], .95, "m")
    a.box(H, [-1, 28, -6.2], [2, 2, 1], "a", 0, [10, 0, 0], [0, 29, -5], **J); both(a, H, 2.6, 32, -4.6, 2, 4, 1, {f: ["m.", "mm", "fm", "mm"] for f in ("front", "back")}, 0, (0, 0, -20), (3.4, 32, -4))
    chest(a, ["|".join((("oxox" if k % 2 else "xoxo"), ("oxoxoxox" if k % 2 else "xoxoxoxo"), ("oxox" if k % 2 else "xoxo"), ("oxoxoxox" if k % 2 else "xoxoxoxo"))).replace("x", "o" if k % 3 else "m") for k in range(9)], .6); belt(a, "b", "a"); a.box(B, [-.7, 12.8, -3.3], [1, 12, 1], "b", 0, [0, 0, 38], [0, 18.4, -3], **J); a.box(B, [-.5, 17.6, -3.7], [2, 2, 1], "a", 0, **J)
    for k in range(2): a.box(B, [-5.2 + k * .2, 21 - k * 2.4 + .6, -3.2 + k * .2], [10, 3, 6], {f: [fe(k, w), fe(k + 1, w), rag(w, 1, "f", 1, 4 + k)[0]] for f, w in (("front", 10), ("back", 10), ("left", 6), ("right", 6))} | {"top": ["m" * 10] * 6}, 0, **J)
    a.box(RA, [-8.8, 18.6, -2.6], [5, 6, 5], {f: [fe(n + k, 5) for k in range(5)] + ["f.m.f"] for n, f in enumerate(("front", "back", "left", "right"))} | {"top": solid(5, 5, "m")}, 0, [0, 0, 4], [-5, 22, 0]); glove(a, [FULL("a"), FULL("b"), R4("bbbb", "baab", "bbbb", "bbbb"), FULL("b"), FULL("o")], .55, 12.6)
    thigh(a, [FULL("b"), FULL("o"), FULL("o"), FULL("b")], .45); boot(a, [FULL("f"), FULL("b"), R4("bbbb", "baab", "bbbb", "bbbb"), FULL("b"), FULL("b"), FULL("x")], .6); a.box(RL, [-5.8, 7, -1.5], [1, 3, 3], {f: ["bbb", "bab", "bbb"] for f in ("left", "right")} | {"front": ["b"] * 3, "back": ["b"] * 3}, .1); skirt(a, "o", "o", 5, 12.4, 10, n=2)
    return a

def warrior(s):
    """Ironbreaker: a bronze legion helm with a red crest, muscled cuirass, plated strips; the shield arm is armoured"""
    under(s); a = Armour({**s.mats, "i": ramp("#b07c3c", 1.3), "m": ramp("#a82a24", 1.2), "o": ramp("#4a4e5c", 1.3), "a": ramp("#e8c878", 1.0), "b": ramp("#5a3a24", 1.2), "x": ramp("#1a1410")}, 128)
    helm(a, [E8("i"), front8("iiiaaiii", "i"), front8("aaaaaaaa", "i"), front8("i..ii..i", "i"), front8("i..ii..i", "i"), front8("iii..iii", "i"), front8("iii..iii", "i"), front8("aia..aia", "i")]); a.box(H, [-1, 33, -5.6], [2, 2, 11], "o", 0, **J)
    for k, (z, h) in enumerate(((-6.4, 3), (-3.8, 4), (-1.2, 4), (1.4, 4), (4, 3))): a.box(H, [-1, 34.6, z], [2, h, 3], "m", .1 if k % 2 else 0, [10 - k * 7, 0, 0], [0, 34.6, z + 1.5], **J)
    sheetbox(a, H, [-1, 24.6, 6], [2, 10, 1], ["mm"] * 10, [8, 0, 0], [0, 34, 6], False)
    chest(a, ["iiii|iiiiiiii|iiii|iiiiiiii", "iiii|iiiaaiii|iiii|iiiiiiii", "iiii|iaaiiaai|iiii|iiaiiaii", "iiii|iiiiiiii|iiii|iiaiiaii", "iiii|oiiooiio|iiii|iiiaaiii", "iiii|iiiooiii|iiii|iiiaaiii", "iiii|ioiooioi|iiii|iiiiiiii", "aaaa|aaaaaaaa|aaaa|aaaaaaaa"], .85); wrap(a, B, [-4, 13, -2], [8, 3, 4], [BODY("b"), BODY("m"), BODY("b")], .6, **J); belt(a, "b", "a")
    for k in range(4): a.box(LA, [3.8 + k * .15, 21.8 - k * 2.1, -2.7 + k * .1], [5, 2, 5], {f: ["ooooo", "aoaoa"] for f in ("front", "back", "left", "right")} | {"top": solid(5, 5, "o")}, 0, [0, 0, -4 + k], [5, 22, 0], **J)
    a.box(RA, [-8.7, 20.6, -2.6], [5, 4, 5], ring((5, 5, 5, 5), 4, "i", "a") | {"top": solid(5, 5, "i")}, 0, [0, 0, 4], [-5, 22, 0], **J); upper(a, [FULL("m")] * 5, .35, RA, **J); glove(a, [FULL("a"), FULL("i"), FULL("i"), FULL("a")], .6, 13, RA, **J); glove(a, [FULL("a"), FULL("o"), FULL("o"), FULL("o"), FULL("a")], .6, 12.4, LA, **J)
    for x in (-3.8, -1.9): a.box(RL, [x, 6, -3.1], [2, 6, 1], {f: ["bb", "aa", "bb", "bb", "aa", "bb"] for f in ("front", "back")}, 0, [-9, 0, 0], [x, 12, -2]); a.box(RL, [x, 6, 2.1], [2, 6, 1], {f: ["bb", "aa", "bb", "bb", "aa", "bb"] for f in ("front", "back")}, 0, [9, 0, 0], [x, 12, 2])
    a.box(RL, [-5.1, 6, -2], [1, 6, 4], {f: ["bbbb", "aaaa", "bbbb", "bbbb", "aaaa", "bbbb"] for f in ("left", "right")} | {"front": ["b"] * 6, "back": ["b"] * 6}, 0, [0, 0, 11], [-4, 12, 0]); thigh(a, [FULL("m")] * 5, .35); boot(a, [R4("iaai", "iaai", "iaai", "iaai"), R4("iiii", "iaai", "iiii", "iiii"), FULL("i"), FULL("i"), FULL("a"), FULL("b")], .65)
    sheetbox(a, B, [-5, 4.6, 2.9], [10, 19, 1], hem(10, 19, "m", "a", 2), [8, 0, 0], [0, 23.5, 3], False); return a

def sorcerer(s):
    """Voidrune: a black half-coat, one arm bare but for ringed bands, a broken halo of rune shards behind the head"""
    under(s); a = Armour({**s.mats, "m": ramp("#241f33", 1.5), "o": ramp("#57487a", 1.2), "a": ramp("#b8bccc", 1.1), "x": ramp("#0e0c14"), "g": glow("#7a0f3a", "#d82a6a", "#ff6a9a", "#ffc0d4", "#ffffff")}, 128)
    wrap(a, H, [-4, 29.4, -4], [8, 1, 8], [front8("aaaggaaa", "a")], .7, **J); both(a, H, 4.2, 27.6, -3, 1, 6, 2, {f: ["a.", "aa", "aa", "aa", "aa", "aa"] for f in ("left", "right")} | {"front": ["a"] * 6}, 0, (-14, 0, -10), (4.6, 28, -2))
    for k in range(7):
        if k == 3: continue
        a.box(H, [-1, 34.4, 5.4], [2, 3 if k % 2 else 4, 1], {f: ["xx", "xg", "gx", "xx"][:3 if k % 2 else 4] for f in ("front", "back")} | {f: ["x"] * (3 if k % 2 else 4) for f in ("left", "right")}, 0, [0, 0, (k - 3) * 33 + 8], [0, 28.4, 6], **J)
    chest(a, ["mmmm|mm....mm|mmmm|mmmmmmmm", "mmmm|mmg...mm|mmmm|mmmggmmm", "mmmm|mmmg.mmm|mmmm|mmgmmgmm", "mmmm|mmmmgmmm|mmmm|mgmggmgm", "mmmm|ommgmmmo|mmmm|mgmggmgm", "mmmm|omgmmmmo|mmmm|mmgmmgmm", "mmmm|ommgmmmo|mmmm|mmmggmmm", "mmmm|oommmmoo|mmmm|mmmmmmmm", "oooo|oooooooo|oooo|oooooooo"], .65); belt(a, "x", "g")
    a.box(B, [-5, 21.8, 2.2], [10, 6, 1], {"front": ["oo......oo", "ooo....ooo", "oooooooooo", "oooooooooo", "oooooooooo", "oooooooooo"], "back": ["mm......mm", "mmm....mmm", "mmmggggmmm", "mmgmmmmgmm", "mmmmmmmmmm", "mmmmmmmmmm"], "left": ["m"] * 6, "right": ["m"] * 6}, 0, [-12, 0, 0], [0, 22, 3], **J); both(a, B, 4.4, 21.8, -2.6, 1, 4, 5, {f: ["....m", "..mmm", "mmmmm", "mmmmm"] for f in ("right",)} | {"left": ["m....", "mmm..", "mmmmm", "mmmmm"], "front": [".", ".", "m", "m"], "back": ["m"] * 4}, 0, (0, 0, -8), (4.6, 22, 0))
    a.box(LA, [3.8, 20.4, -2.6], [5, 4, 5], ring((5, 5, 5, 5), 4, "m", "g") | {"top": solid(5, 5, "o")}, 0, [0, 0, -4], [5, 22, 0], **J); upper(a, [FULL("m")] * 8, .4, LA, **J); glove(a, [FULL("a"), R4("xgxx", "xxgx", "xgxx", "xxgx"), R4("xxgx", "xgxx", "xxgx", "xgxx"), FULL("x"), FULL("a")], .65, 12.4, LA, **J)
    for y in (21, 17.6, 14.2): a.box(RA, [-8, y, -2], [4, 1, 4], {f: ["xgxx"] if f in ("front", "left") else ["xxgx"] for f in ("front", "back", "left", "right")}, .5, **J)
    thigh(a, [FULL("m")] * 5, .4); boot(a, [FULL("a"), R4("xxxx", "xggx", "xxxx", "xxxx"), FULL("x"), FULL("x"), FULL("m")], .55); a.box(RL, [-4.7, 2.4, 1.8], [5, 10, 1], {f: rag(5, 10, "m", 3, 3) for f in ("front", "back")} | {"left": ["m"] * 10, "right": ["o"] * 10}, 0, [10, 0, 0], [-2, 12, 2]); a.box(LL, [4.1, 2.4, -2.5], [1, 10, 5], {f: hem(5, 10, "m", "g") for f in ("left", "right")} | {"front": ["g"] * 10, "back": ["m"] * 10}, 0, [0, 0, -9], [4, 12, 0], **J)
    return a

def ninja(s):
    """Lotus shade: a fox mask pushed up on a wrapped head, grey layered cloth, a teal scarf, claws, a big throwing star on the back"""
    under(s); a = Armour({**s.mats, "m": ramp("#3c424e", 1.3), "x": ramp("#1c1f27", 1.3), "a": ramp("#2a9a8a", 1.1), "t": ramp("#f0ece2"), "r": ramp("#c0322c", 1.1), "i": ramp("#a8b0c0", 1.2)}, 128)
    helm(a, [E8("x"), front8("xxxxxxxx", "x"), front8("xx....xx", "x"), front8("x......x", "x"), front8("x......x", "x"), front8("aaaaaaaa", "x"), front8("aaaaaaaa", "x"), front8("aaaaaaaa", "a")], .75)
    a.box(H, [-3.4, 29.8, -6.2], [7, 5, 1], {"front": ["tr...rt", "ttttttt", "txxtxxt", "rtttttr", "..txt.."], "back": ["tt...tt"] + ["ttttttt"] * 3 + ["..ttt.."], "top": ["ttttttt"]}, 0, [-24, 0, 6], [0, 31, -5], **J)
    for x, r in ((.4, -14), (2, -26)): sheetbox(a, H, [x, 18.6, 4.8], [2, 8, 1], rag(2, 8, "a", 2, int(x * 5)), [16, 0, r], [x + 1, 26, 5], False)
    a.box(B, [-5, 22, -3.4], [10, 3, 7], {f: ["a" * w] * 3 for f, w in (("front", 10), ("back", 10), ("left", 7), ("right", 7))} | {"top": solid(10, 7, "a")}, 0, **J)
    chest(a, ["mmmm|mmm..mmm|mmmm|mmmmmmmm", "mmmm|xmmm.mmm|mmmm|mmmmmmmm", "mmmm|mxmmmmmm|mmmm|mmmmmmmm", "mmmm|mmxmmmmm|mmmm|mmmmmmmm", "mmmm|mmmxmmmm|mmmm|mmmmmmmm", "mmmm|mmmmxmmm|mmmm|mmmmmmmm", "xxxx|xxxxxxxx|xxxx|xxxxxxxx", "aaaa|aaaaaaaa|aaaa|aaaaaaaa", "xxxx|xxxxxxxx|xxxx|xxxxxxxx"], .55); belt(a, "x", "i")
    for r in (0, 45, 90, 135): a.box(B, [-1, 12, 3.6], [2, 11, 1], {f: [".i", "ii", "xx", "ii", "ii", "xx", "ii", "ii", "xx", "ii", "i."] for f in ("front", "back")} | {"left": ["i"] * 11, "right": ["i"] * 11}, 0 if r % 90 else .05, [0, 0, r], [0, 17.5, 4], **J)
    a.box(RA, [-8.6, 20.8, -2.5], [5, 4, 5], ring((5, 5, 5, 5), 4, "m", "x") | {"top": solid(5, 5, "m")}, 0, [0, 0, 3], [-5, 22, 0]); upper(a, [FULL("m")] * 6 + [FULL("x")], .3); glove(a, [FULL("x"), FULL("i"), FULL("x"), FULL("i"), FULL("x")], .5, 12.6)
    for z in (-1.6, 0, 1.4): a.box(RA, [-8.6, 9.4, z], [1, 3, 1], "i", -.1, [0, 0, -8], [-8, 12, z])
    thigh(a, [FULL("m")] * 5, .45); boot(a, [FULL("x"), R4("txtx", "txtx", "txtx", "txtx"), R4("xtxt", "xtxt", "xtxt", "xtxt"), FULL("x"), FULL("x"), FULL("x")], .5); a.box(RL, [-5.6, 7.4, -1.5], [1, 3, 3], "x", 0); skirt(a, "m", "a", 4, 12.4, 12)
    return a

def thief(s):
    """Coinveil: a deep hood with goggles, a long patched coat, chains of coins, many buckles"""
    under(s); a = Armour({**s.mats, "m": ramp("#3f5a4a", 1.2), "o": ramp("#7a5434", 1.3), "a": ramp("#e8b83c", 1.1), "x": ramp("#1c1a18"), "i": ramp("#8a8f9c", 1.2), "r": ramp("#a84a2c", 1.1), "g": glow("#0f6a4a", "#2ac088", "#7af0c0", "#d0ffe8", "#ffffff")}, 128)
    helm(a, [E8("m"), front8("mmmmmmmm", "m")] + [front8("m......m", "m")] * 5 + [front8("mm....mm", "m")], .95); a.box(H, [-4, 31.6, -6], [8, 1, 2], "m", 0, [-10, 0, 0], [0, 32, -5], **J); a.box(H, [-3, 31.6, 4], [6, 3, 3], "m", 0, [-30, 0, 0], [0, 32, 4], **J)
    both(a, H, .5, 28.9, -5.8, 3, 3, 1, {f: ["aaa", "aga", "aaa"] for f in ("front", "back")}); a.box(H, [-.5, 29.9, -5.6], [1, 1, 1], "x", 0, **J); both(a, H, 3.5, 29.9, -5.3, 1, 1, 1, "x")
    chest(a, ["mmmm|mm.oo.mm|mmmm|mmmmmmmm", "mmmm|mmoooomm|mmmm|mmmmmmmm", "mmmm|mmaooamm|mmmm|mmrrmmmm", "mmmm|mmoooomm|mmmm|mmrrmmmm", "mmmm|mmaooamm|mmmm|mmmmmmmm", "mmmm|mmoooomm|mmmm|mmmmmmmm", "mmmm|mmaooamm|mmmm|mmmmmmmm", "mmmm|mmoooomm|mmmm|mmmmoomm", "mmmm|mmoooomm|mmmm|mmmmoomm"], .6); belt(a, "o", "a", 12.4)
    for k, (x, y) in enumerate(((-3.4, 11.4), (-1.8, 10.4), (0, 10), (1.8, 10.4), (3, 11.4))): a.box(B, [x - .5, y, -3.6], [1, 2, 1], "a", -.1 if k % 2 else 0, **J)
    a.box(B, [-.6, 13.4, -3.2], [1, 11, 1], "o", 0, [0, 0, 38], [0, 18.4, -3], **J)
    for x, y in ((-2.6, 21), (0, 17.8)): a.box(B, [x, y, -3.7], [2, 2, 1], "i", 0, [0, 0, 38], [x + 1, y + 1, -3], **J)
    a.box(RA, [-8.7, 20.4, -2.5], [5, 4, 5], {f: ["mmmmm", "mmmmm", "ooooo", "mmmmm"] for f in ("front", "back", "left", "right")} | {"top": solid(5, 5, "m")}, 0, [0, 0, 3], [-5, 22, 0]); upper(a, [FULL("m")] * 7 + [FULL("o")], .35); a.box(LA, [6.6, 17.6, -1.5], [2, 2, 3], {f: ["rrr", "rrr"] for f in ("left", "right")} | {"front": ["rr"] * 2, "back": ["rr"] * 2}, .1, **J)
    glove(a, [FULL("o"), R4("xxxx", "xiix", "xxxx", "xxxx"), FULL("x"), FULL("o")], .5, 12.6)
    thigh(a, [FULL("x"), FULL("x"), FULL("o"), FULL("x")], .4); boot(a, [FULL("r"), FULL("o"), R4("oooo", "oiio", "oooo", "oooo"), FULL("o"), R4("oooo", "oiio", "oooo", "oooo"), FULL("x")], .65)
    a.box(RL, [-4.7, 2.2, 1.8], [5, 10, 1], {f: rag(5, 10, "m", 2, 3) for f in ("front", "back")} | {"left": ["m"] * 10, "right": ["m"] * 10}, 0, [10, 0, 0], [-2, 12, 2])
    a.box(RL, [-5.2, 3.2, -2.4], [1, 9, 5], {f: ["mmmmm"] * 3 + ["mrrmm", "mrrmm"] + ["mmmmm"] * 3 + ["m.mm."] for f in ("left", "right")} | {"front": ["m"] * 9, "back": ["m"] * 9}, 0, [0, 0, 9], [-4, 12, 0]); a.box(LL, [4.7, 7.6, -1.5], [2, 3, 3], {f: ["ooo", "oao", "ooo"] for f in ("left", "right")} | {"front": ["oo"] * 3, "back": ["oo"] * 3, "top": ["oo"] * 3}, 0, **J)
    return a
def glow(*c): return [hexrgb(x) for x in c]
U = ("#2f3038", "#2b2c34", "#8a8a92", "#26272e", "#2a2620")
SETS = [("Dawnward", paladin, "folgen", "#d9bb6a", "#4a7ac0"), ("Nightfang", assassin, "hinata", "#2b2a35", "#9a5ad0"), ("Bloodtusk", berserker, "asta", "#6b3a22", "#c8642c"), ("Tidewarden", mage, "noelle", "#d8d6de", "#2aa0c8"), ("Oni Guard", samurai, "hinata", "#1f1c22", "#7a4a2a"), ("Heartwood", druid, "shizu", "#8a5a34", "#5a8a3a"),
        ("Skyfletch", archer, "folgen", "#e0c070", "#2a8ac0"), ("Wildstalker", ranger, "hinata", "#5a3a24", "#8a6a2a"), ("Ironbreaker", warrior, "asta", "#2f2622", "#6a4a2a"), ("Voidrune", sorcerer, "folgen", "#e8e4ec", "#d82a6a"), ("Lotus Shade", ninja, "hinata", "#1f1f28", "#2a9a8a"), ("Coinveil", thief, "asta", "#a8602c", "#2a9a6a")]
if __name__ == "__main__":
    for k in (0, 1): sheet([(n, f, U, h, hair, iris) for n, f, h, hair, iris in SETS[k * 6:k * 6 + 6]], os.path.join(D, f"sheet_armours{k + 1}.png"))
